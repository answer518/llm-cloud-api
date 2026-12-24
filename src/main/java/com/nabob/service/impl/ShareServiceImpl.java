package com.nabob.service.impl;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.nabob.config.AccountConfig;
import com.nabob.controller.req.ShareCancelReq;
import com.nabob.controller.req.ShareCheckReq;
import com.nabob.controller.req.ShareCreateReq;
import com.nabob.controller.req.ShareFileQueryReq;
import com.nabob.dto.AccountDTO;
import com.nabob.dto.AccountFileDTO;
import com.nabob.dto.ShareAccountDTO;
import com.nabob.dto.ShareDTO;
import com.nabob.dto.ShareDetailDTO;
import com.nabob.dto.ShareSimpleDTO;
import com.nabob.entity.AccountDO;
import com.nabob.entity.AccountFileDO;
import com.nabob.entity.ShareDO;
import com.nabob.entity.ShareFileDO;
import com.nabob.enums.BizCodeEnum;
import com.nabob.enums.ShareDayTypeEnum;
import com.nabob.enums.ShareStatusEnum;
import com.nabob.enums.ShareTypeEnum;
import com.nabob.exception.BizException;
import com.nabob.interceptor.LoginInterceptor;
import com.nabob.mapper.AccountFileMapper;
import com.nabob.mapper.AccountMapper;
import com.nabob.mapper.ShareFileMapper;
import com.nabob.mapper.ShareMapper;
import com.nabob.service.AccountFileService;
import com.nabob.service.ShareService;
import com.nabob.utils.JwtUtil;
import com.nabob.utils.SpringBeanUtil;

import cn.hutool.core.util.IdUtil;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ShareServiceImpl  implements ShareService  {

    @Autowired
    private ShareMapper shareMapper;

    @Autowired
    private ShareFileMapper shareFileMapper;

    @Autowired
    private AccountMapper accountMapper;

    @Autowired
    private AccountFileMapper accountFileMapper;

    @Autowired
    private AccountFileService accountFileService;

    /**
     * 列表分享
     * @return
     */
    @Override
    public List<ShareDTO> listShare() {
        AccountDTO accountDTO = LoginInterceptor.threadLocal.get();
        List<ShareDO> list = shareMapper.selectList(new QueryWrapper<ShareDO>()
                .eq("account_id", accountDTO.getId())
                .orderByDesc("gmt_create"));
        return SpringBeanUtil.copyProperties(list, ShareDTO.class); 
    }

    /**
     * 创建分享
     * @param req
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ShareDTO createShare(ShareCreateReq req) {
        List<Long> fileIds = req.getFileIds(); 
        accountFileService.checkFileIdLegal(fileIds, req.getAccountId());
        
        // 生成分享链接和持久化数据库
        Integer dayType = req.getShareDayType();
        Integer shareDays = ShareDayTypeEnum.getDaysByType(dayType);

        Long shareId = IdUtil.getSnowflakeNextId();
        // 生成分享链接
        String shareUrl = AccountConfig .PAN_FRONT_DOMAIN_SHARE + "/" + shareId;
        log.info("shareUrl: {}", shareUrl);

        ShareDO shareDO = ShareDO.builder()
            .id(shareId)
            .shareName(req.getName())
            .shareType(req.getShareType())
            .shareDayType(dayType)
            .shareDay(shareDays)
            .shareUrl(shareUrl)
            .shareStatus(ShareStatusEnum.USED.name())
            .accountId(req.getAccountId())
            .build();

        if (ShareDayTypeEnum.PERMANENT.getDayType().equals(dayType)) {
            shareDO.setShareEndTime(Date.from(LocalDate.of(9999, 12, 31)
                .atStartOfDay(ZoneId.systemDefault()).toInstant()));
        } else {
            shareDO.setShareEndTime(new Date(System.currentTimeMillis() + shareDays * 24 * 60 * 60 * 1000));
        }
        if (ShareTypeEnum.NEED_CODE.name().equalsIgnoreCase(req.getShareType())) {
            // 生成提取码
            String shareCode = RandomStringUtils.randomAlphabetic(6).toUpperCase();
            shareDO.setShareCode(shareCode); 
        }
        shareMapper.insert(shareDO);

        List<ShareFileDO> shareFileDOList = new ArrayList<>();
        fileIds.forEach(fileId -> {
            ShareFileDO shareFileDO = ShareFileDO.builder()
                .shareId(shareId)
                .accountFileId(fileId)
                .accountId(req.getAccountId())
                .build();
            shareFileDOList.add(shareFileDO);
        });

        shareFileMapper.insertBatch(shareFileDOList); 
        return SpringBeanUtil.copyProperties(shareDO, ShareDTO.class);
    }

    @Override
    public void cancelShare(ShareCancelReq req) {
        List<ShareDO> shareDOList = shareMapper.selectList(new QueryWrapper<ShareDO>()
                .in("id", req.getShareIds())
                .eq("account_id", req.getAccountId()));
        if (shareDOList.size() != req.getShareIds().size()) {
            log.error("分享不存在: {}", req.getShareIds());
            throw new BizException(BizCodeEnum.SHARE_CANCEL_ILLEGAL);
        }
        // 删除分享链接
        shareMapper.deleteBatchIds(req.getShareIds());
        // 删除分享详情
        shareFileMapper.delete(new QueryWrapper<ShareFileDO>()
                .in("share_id", req.getShareIds()));
    }

    @Override
    public ShareSimpleDTO simpleDetail(Long shareId) {
        ShareDO shareDO = checkShareStatus(shareId);
        ShareSimpleDTO shareSimpleDTO = SpringBeanUtil.copyProperties(shareDO, ShareSimpleDTO.class);
        
        // 查询分享者信息
        ShareAccountDTO shareAccountDTO = getShareAccount(shareDO.getAccountId());
        shareSimpleDTO.setShareAccountDTO(shareAccountDTO);

        // 判断是否需要校验码
        if (ShareTypeEnum.NEED_CODE.name().equalsIgnoreCase(shareDO.getShareType())) {
            String shreToken = JwtUtil.geneShareJWT(shareDO.getId());
            shareSimpleDTO.setShareToken(shreToken);
        }

        return shareSimpleDTO;
    }

    /**
     * 获取分享者信息
     * @param accountId
     * @return
     */
    private ShareAccountDTO getShareAccount(Long accountId) {
        AccountDO accountDO = accountMapper.selectById(accountId);
        if (accountDO != null) {
            return SpringBeanUtil.copyProperties(accountDO, ShareAccountDTO.class);
        }
        return null;
    }

    /**
     * 校验分享状态
     * @param shareId
     * @return
     */
    private ShareDO checkShareStatus(Long shareId) {
        ShareDO shareDO = shareMapper.selectById(shareId);
        if (shareDO == null) {
            log.error("分享不存在: {}", shareId);
            throw new BizException(BizCodeEnum.SHARE_NOT_EXIST);
        }
        if (ShareStatusEnum.EXPIRED.name().equalsIgnoreCase(shareDO.getShareStatus())) {
            log.error("分享已过期: {}", shareId);
            throw new BizException(BizCodeEnum.SHARE_EXPIRED);
        }
        if (ShareStatusEnum.CANCELLED.name().equalsIgnoreCase(shareDO.getShareStatus())) {
            log.error("分享已取消: {}", shareId);
            throw new BizException(BizCodeEnum.SHARE_CANCEL);
        }
        return shareDO;
    }

    @Override
    public String checkShareCode(ShareCheckReq req) {
        ShareDO shareDO = shareMapper.selectOne(new QueryWrapper<ShareDO>()
                .eq("id", req.getShareId())
                .eq("share_code", req.getShareCode())
                .eq("share_status", ShareStatusEnum.USED.name()));
        if (shareDO == null) {
            return null;
        }
        // 校验分享码是否过期
        if (shareDO.getShareEndTime().getTime() > System.currentTimeMillis()) {
            // 生成分享token
            return JwtUtil.geneShareJWT(shareDO.getId());
        } else {
            log.error("分享过期: {}", shareDO.getId());
            throw new BizException(BizCodeEnum.SHARE_EXPIRED);
        }
    }

    @Override
    public ShareDetailDTO detail(Long shareId) {
        // 查询分享记录实体
        ShareDO shareDO = checkShareStatus(shareId);
        ShareDetailDTO shareDetailDTO = SpringBeanUtil.copyProperties(shareDO, ShareDetailDTO.class);

        // 查询分享文件信息
        List<AccountFileDO> accountFileDOList = getShareFileInfo(shareId);

        // 转换为DTO
        List<AccountFileDTO> accountFileDTOList = SpringBeanUtil.copyProperties(accountFileDOList, AccountFileDTO.class);
        shareDetailDTO.setAccountFileDTOList(accountFileDTOList);

        // 查询分享创建人
        ShareAccountDTO accountDTO = getShareAccount(shareId);
        shareDetailDTO.setShareAccountDTO(accountDTO);

        return shareDetailDTO;
    }

    private List<AccountFileDO> getShareFileInfo(Long shareId) {
        // 查找分享文件列表
        List<ShareFileDO> shareFileDOList = shareFileMapper.selectList(new QueryWrapper<ShareFileDO>()
                .select("account_file_id")
                .eq("share_id", shareId));
        List<Long> shareFileIds = shareFileDOList.stream().map(ShareFileDO::getAccountFileId).toList();
        
        return accountFileMapper.selectBatchIds(shareFileIds);
    }

    /**
     * 获取某个分享文件夹下的文件列表
     * @param req
     * @return
     */
    @Override
    public List<AccountFileDTO> listShareFile(ShareFileQueryReq req) {
        // 校验分享状态
        ShareDO shareDO = checkShareStatus(req.getShareId()); 

        // 校验分享ID是否在分享列表中是否存在
        List<AccountFileDO> accountFileDOList = checkShareFileIdOnState(shareDO.getId(), List.of(req.getParentId()));
        List<AccountFileDTO> accountFileDTOList = SpringBeanUtil.copyProperties(accountFileDOList, AccountFileDTO.class);
        // 分组后返回文件夹和文件
        Map<Long, List<AccountFileDTO>> fileListMap = accountFileDTOList.stream().collect(Collectors.groupingBy(AccountFileDTO::getParentId));
        // 根据父文件夹ID获取子文件列表
        List<AccountFileDTO> childFileList = fileListMap.get(req.getParentId());
        if (CollectionUtils.isEmpty(childFileList)) {
            return List.of();
        }
        return childFileList;
    }

    /**
     * 校验分享文件夹下的文件列表
     * @param id
     * @param of
     * @return
     */
    private List<AccountFileDO> checkShareFileIdOnState(Long shareId, List<Long> fileIdList) {
        // 获取分享列表的全部文件夹
        List<AccountFileDO> shareFileInfoList = getShareFileInfo(shareId);
        List<AccountFileDO> allAccountFileDOList = new ArrayList<>();
        // 递归查询所有子文件夹
        accountFileService.findAllAccountFileDOWithRecure(allAccountFileDOList, shareFileInfoList, false);
        
        if (CollectionUtils.isEmpty(allAccountFileDOList)) {
            return List.of();
        }

        // 校验文件ID是否合法
        Set<Long> allFileIds = allAccountFileDOList.stream().map(AccountFileDO::getId).collect(Collectors.toSet());
        if (!allFileIds.containsAll(fileIdList)) {
            log.error("分享文件ID不在分享列表中: {}", fileIdList);
            throw new BizException(BizCodeEnum.SHARE_FILE_ILLEGAL);
        }
        return allAccountFileDOList;
    }

}
