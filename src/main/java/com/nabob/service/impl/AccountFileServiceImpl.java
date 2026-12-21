package com.nabob.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.nabob.component.StoreEngine;
import com.nabob.config.MinioConfig;
import com.nabob.controller.req.FileUpdateReq;
import com.nabob.controller.req.FolderCreatReq;
import com.nabob.dto.AccountFileDTO;
import com.nabob.dto.FolderTreeNodeDTO;
import com.nabob.entity.AccountFileDO;
import com.nabob.enums.BizCodeEnum;
import com.nabob.enums.FolderFlagEnum;
import com.nabob.exception.BizException;
import com.nabob.mapper.AccountFileMapper;
import com.nabob.mapper.FileMapper;
import com.nabob.service.AccountFileService;
import com.nabob.utils.SpringBeanUtil;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class AccountFileServiceImpl implements AccountFileService {
    @Autowired
    private AccountFileMapper mapper;

    @Autowired
    private FileMapper fileMapper;

    @Autowired
    private StoreEngine storeEngine;

    @Autowired
    private MinioConfig minioConfig;

    /**
     * 获取文件列表接口
     * @param accountId
     * @param parentId
     * @return
     */
    @Override
    public List<AccountFileDTO> listFile(Long accountId, Long parentId) {
        List<AccountFileDO> accountFileDOS = mapper.selectList(new QueryWrapper<AccountFileDO>()
                .eq("account_id", accountId).eq("parent_id", parentId).orderByDesc("is_dir")
                .orderByDesc("gmt_create"));

        List<AccountFileDTO> accountFileDTOS = SpringBeanUtil.copyProperties(accountFileDOS, AccountFileDTO.class);
        return accountFileDTOS;
    }

    /**
     * 创建文件夹
     * @param req
     */
    @Override
    public Long createFolder(FolderCreatReq req) {

        AccountFileDTO accountFileDTO = AccountFileDTO.builder()
                .accountId(req.getAccountId())
                .fileName(req.getFolderName())
                .isDir(FolderFlagEnum.YES.getCode())
                .parentId(req.getParentId())
                .build();

        return saveAccountFile(accountFileDTO);
    }

    /**
     * 重命名文件
     * @param req
     */
    @Override
    public void renameFile(FileUpdateReq req) {
        AccountFileDO accountFileDO = mapper.selectOne(new QueryWrapper<AccountFileDO>().eq("id", req.getFileId()).eq("account_id", req.getAccountId()));

        if (accountFileDO == null) {
            log.error("文件不存在，{}", req);
            throw new BizException(BizCodeEnum.FILE_NOT_EXISTS);
        }else {
            // 新旧文件名称不能一样
            if (Objects.equals(accountFileDO.getFileName(), req.getNewFileName())){
                log.error("新旧文件名称不能一样，{}", req);
                throw new BizException(BizCodeEnum.FILE_RENAME_REPEAT);
            }
            // 文件同层名字不能一样
            Long count = mapper.selectCount(new QueryWrapper<AccountFileDO>().eq("file_name", req.getNewFileName()).eq("account_id", req.getAccountId())
                    .eq("parent_id", accountFileDO.getParentId()));

            if(count > 0) {
                log.error("文件重命名失败，{}", req);
                throw new BizException(BizCodeEnum.FILE_RENAME_REPEAT);
            } else {
                accountFileDO.setFileName(req.getNewFileName());
                mapper.updateById(accountFileDO);
            }
        }
    }

    /**
     * 处理用户和文件的关联关系
     * @param accountFileDTO
     * @return
     */
    private Long saveAccountFile(AccountFileDTO accountFileDTO) {
        //检查父文件是否存在
        checkParentFileId(accountFileDTO);

        AccountFileDO accountFileDO = SpringBeanUtil.copyProperties(accountFileDTO, AccountFileDO.class);
        //检查文件是否重复
        ProcessFileNameDuplicate(accountFileDO);
        //保存相关文件关系
        mapper.insert(accountFileDO);
        return accountFileDO.getId();
    }

    /**
     * 检查父文件是否存在
     * @param accountFileDTO
     */
    private void checkParentFileId(AccountFileDTO accountFileDTO) {

        if (accountFileDTO.getParentId() != 0){
            AccountFileDO accountFileDO = mapper.selectOne(new QueryWrapper<AccountFileDO>()
                    .eq("id", accountFileDTO.getParentId())
                    .eq("account_id", accountFileDTO.getAccountId()));
        }

        if (accountFileDTO.getParentId() == null){
            throw new BizException(BizCodeEnum.FILE_NOT_EXISTS);
        }
    }

    /**
     * 检查文件名是否重复
     * @param accountFileDTO
     */
    private void ProcessFileNameDuplicate(AccountFileDO accountFileDTO) {

        Long selectCount = mapper.selectCount(new QueryWrapper<AccountFileDO>().eq("account_id", accountFileDTO.getAccountId()).eq("parent_id", accountFileDTO.getParentId())
                .eq("is_dir", accountFileDTO.getIsDir()).eq("file_name", accountFileDTO.getFileName()));

        if (selectCount > 0){
            //处理重复文件夹
            if(Objects.equals(accountFileDTO.getIsDir(), FolderFlagEnum.YES.getCode())){
                accountFileDTO.setFileName(accountFileDTO.getFileName() + "_"+ System.currentTimeMillis());
            }else{
                //处理重复文件名,提取文件拓展名
                String[] split = accountFileDTO.getFileName().split("\\.");
                accountFileDTO.setFileName(split[0] +"_"+ System.currentTimeMillis()+"." + split[1]);
            }
        }
    }

    /**
     * 文件树接口
     * @param accountId
     * @return
     */
    @Override
    public List<FolderTreeNodeDTO> folderTree(Long accountId) {
        List<AccountFileDO> folderList = mapper.selectList(new QueryWrapper<AccountFileDO>().eq("account_id", accountId)
                .eq("is_dir", FolderFlagEnum.YES.getCode()));

        if (CollectionUtils.isEmpty(folderList)) {
            return List.of();
        }

        Map<Long, FolderTreeNodeDTO> folderMap = folderList.stream().collect(Collectors.toMap(AccountFileDO::getId, accountFileDO -> FolderTreeNodeDTO.builder()
                .id(accountFileDO.getId())
                .parentId(accountFileDO.getParentId())
                .label(accountFileDO.getFileName())
                .children(new ArrayList<>())
                .build()));

        //构建文件树，便利数据源
        for (FolderTreeNodeDTO node : folderMap.values()) {
            Long parentId = node.getParentId();

            if(parentId!=null && folderMap.containsKey(parentId)) {
                //获取父文件夹
                FolderTreeNodeDTO parentNode = folderMap.get(parentId);
                //获取父文件夹的子文件集合
                List<FolderTreeNodeDTO> children = parentNode.getChildren();
                children.add(node);
            }
        }

        //过滤根节点，即parentId为null的节点
        List<FolderTreeNodeDTO> collect = folderMap.values().stream().filter(node -> Objects.equals(node.getParentId(), 0L)).collect(Collectors.toList());
        return collect;

    }
}
