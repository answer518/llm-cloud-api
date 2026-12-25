package com.nabob.service.impl;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;
import org.springframework.web.multipart.MultipartFile;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.nabob.component.StoreEngine;
import com.nabob.config.AccountConfig;
import com.nabob.config.StorageProperties;
import com.nabob.controller.req.AccountLoginReq;
import com.nabob.controller.req.AccountRegisterReq;
import com.nabob.controller.req.FolderCreatReq;
import com.nabob.dto.AccountDTO;
import com.nabob.dto.StorageDTO;
import com.nabob.enums.AcountRoleEnum;
import com.nabob.enums.BizCodeEnum;
import com.nabob.exception.BizException;
import com.nabob.mapper.AccountFileMapper;
import com.nabob.mapper.AccountMapper;
import com.nabob.mapper.StorageMapper;
import com.nabob.entity.AccountDO;
import com.nabob.entity.AccountFileDO;
import com.nabob.entity.StorageDO;
import com.nabob.service.AccountFileService;
import com.nabob.service.AccountService;
import com.nabob.utils.CommonUtil;
import com.nabob.utils.SpringBeanUtil;

import cn.hutool.core.util.IdUtil;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class AccountServiceImpl implements AccountService {

    @Autowired
    private AccountMapper mapper;

    @Autowired
    @Qualifier("restStoreEngine")
    private StoreEngine storeEngine;

    @Autowired
    private StorageProperties storageProperties;

    @Autowired
    private StorageMapper storageMapper;

    @Autowired
    private AccountFileMapper fileInfoMapper;

    @Autowired
    private AccountFileService accountFileService;

    /**
     * 用户注册
     * 1、查询手机号是否重复
     * 2、加密密码
     * 3、插入数据库
     * 4、其他相关初始化操作
     * @param req
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(AccountRegisterReq req) {
        //查询手机号是否重复
        List<AccountDO> accountDOList = mapper.selectList(new QueryWrapper<AccountDO>().eq("phone", req.getPhone()));
        if (!accountDOList.isEmpty()) {
            throw new BizException(BizCodeEnum.ACCOUNT_REPEAT);
        }

        AccountDO accountDO = SpringBeanUtil.copyProperties(req, AccountDO.class);

        //加密密码
        String digestAsHex = DigestUtils.md5DigestAsHex((AccountConfig.ACCOUNT_SALT + req.getPassword()).getBytes());
        accountDO.setPassword(digestAsHex);
        accountDO.setRole(AcountRoleEnum.NORMAL.name());

        // 用户表插入一条记录
        mapper.insert(accountDO);

        // 创建存储默认空间
        StorageDO storageDO = new StorageDO();
        storageDO.setAccountId(accountDO.getId());
        storageDO.setUsedSize(0L);
        storageDO.setTotalSize(AccountConfig.DEFAULT_STORAGE_SIZE);
        storageMapper.insert(storageDO);
        //初始化根目录
        FolderCreatReq rootFolderReq = FolderCreatReq.builder()
                                            .accountId(accountDO.getId())
                                            .folderName(AccountConfig.ROOT_FOLDER_NAME)
                                            .parentId(AccountConfig.ROOT_PARENT_ID)
                .build();

        accountFileService.createFolder(rootFolderReq);
    }

    /**
     * 文件上传
     * @param file
     * @return
     */
    @Override
    public String uploadAvatar(MultipartFile file) {
        String suffix = CommonUtil.getFileSuffix(file.getOriginalFilename());
        String objectKey = "avatars/" +
                IdUtil.randomUUID() +
                "." +
                suffix;
        String bucketName = storageProperties.getRest().getBucketName();
        try {
            boolean uploaded =
                    storeEngine.upload(bucketName, objectKey, file);
            if (!uploaded) {
                throw new BizException(BizCodeEnum.FILE_UPLOAD_FAILED);
            }
            String url = storeEngine.getDownloadUrl(
                    bucketName,
                    objectKey,
                    10L,
                    TimeUnit.MINUTES);
            if (url == null || url.isBlank()) {
                throw new BizException(BizCodeEnum.FILE_UPLOAD_FAILED);
            }
            return url;
        } catch (BizException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            log.error(
                    "Avatar upload failed for key {} with {}",
                    objectKey,
                    exception.getClass().getSimpleName());
            throw new BizException(BizCodeEnum.FILE_UPLOAD_FAILED);
        }
    }

    @Override
    public AccountDTO login(AccountLoginReq req) {
        //处理密码
        String digest = DigestUtils.md5DigestAsHex((AccountConfig.ACCOUNT_SALT + req.getPassword()).getBytes(StandardCharsets.UTF_8));
        //查询用户
        AccountDO accountDO = mapper.selectOne(new QueryWrapper<AccountDO>().eq("phone", req.getPhone()).eq("password", digest));

        if (accountDO == null) {
            throw new BizException(BizCodeEnum.ACCOUNT_PWD_ERROR);
        }

        AccountDTO accountDTO = SpringBeanUtil.copyProperties(accountDO, AccountDTO.class);
        return accountDTO;
    }

    @Override
    public AccountDTO queryDetail(Long id) {
        //账号详情
        AccountDO accountDO = mapper.selectById(id);
        AccountDTO accountDTO = SpringBeanUtil.copyProperties(accountDO, AccountDTO.class);

        //存储信息
        StorageDO storageDO = storageMapper.selectOne(new QueryWrapper<StorageDO>().eq("account_id", id));
        StorageDTO storageDTO = SpringBeanUtil.copyProperties(storageDO, StorageDTO.class);
        accountDTO.setStorageDTO(storageDTO);

        //根文件相关信息
        AccountFileDO accountFileDO = fileInfoMapper.selectOne(new QueryWrapper<AccountFileDO>()
                .eq("account_id", id)
                .eq("parent_id", AccountConfig.ROOT_PARENT_ID));
        accountDTO.setRootFileId(accountFileDO.getId());
        accountDTO.setRootFileName(accountFileDO.getFileName());

        return accountDTO;
    }
}
