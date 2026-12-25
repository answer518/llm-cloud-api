package com.nabob.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.nabob.component.StoreEngine;
import com.nabob.config.StorageProperties;
import com.nabob.controller.req.FileBatchReq;
import com.nabob.controller.req.FileDelReq;
import com.nabob.controller.req.FileDownloadReq;
import com.nabob.controller.req.FileFastUploadReq;
import com.nabob.controller.req.FileUpdateReq;
import com.nabob.controller.req.FileUploadReq;
import com.nabob.controller.req.FolderCreatReq;
import com.nabob.dto.AccountFileDTO;
import com.nabob.dto.FileDownloadDTO;
import com.nabob.dto.FolderTreeNodeDTO;
import com.nabob.entity.AccountFileDO;
import com.nabob.entity.FileDO;
import com.nabob.entity.StorageDO;
import com.nabob.enums.BizCodeEnum;
import com.nabob.enums.FileTypeEnum;
import com.nabob.enums.FolderFlagEnum;
import com.nabob.exception.BizException;
import com.nabob.mapper.AccountFileMapper;
import com.nabob.mapper.FileMapper;
import com.nabob.mapper.StorageMapper;
import com.nabob.service.AccountFileService;
import com.nabob.utils.CommonUtil;
import com.nabob.utils.SpringBeanUtil;

import cn.hutool.core.util.IdUtil;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class AccountFileServiceImpl implements AccountFileService {
    @Autowired
    private AccountFileMapper accountMapper;

    @Autowired
    private StorageMapper storageMapper;

    @Autowired
    private FileMapper fileMapper;

    @Autowired
    @Qualifier("restStoreEngine")
    private StoreEngine storeFileEngine;

    @Autowired
    private StorageProperties storageProperties;

    /**
     * 获取文件列表接口
     * @param accountId
     * @param parentId
     * @return
     */
    @Override
    public List<AccountFileDTO> listFile(Long accountId, Long parentId) {
        List<AccountFileDO> accountFileDOS = accountMapper.selectList(new QueryWrapper<AccountFileDO>()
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
        AccountFileDO accountFileDO = accountMapper.selectOne(new QueryWrapper<AccountFileDO>().eq("id", req.getFileId()).eq("account_id", req.getAccountId()));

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
            Long count = accountMapper.selectCount(new QueryWrapper<AccountFileDO>().eq("file_name", req.getNewFileName()).eq("account_id", req.getAccountId())
                    .eq("parent_id", accountFileDO.getParentId()));

            if(count > 0) {
                log.error("文件重命名失败，{}", req);
                throw new BizException(BizCodeEnum.FILE_RENAME_REPEAT);
            } else {
                accountFileDO.setFileName(req.getNewFileName());
                accountMapper.updateById(accountFileDO);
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
        processFileNameDuplicate(accountFileDO);
        //保存相关文件关系
        accountMapper.insert(accountFileDO);
        return accountFileDO.getId();
    }

    /**
     * 检查父文件是否存在
     * @param accountFileDTO
     */
    private void checkParentFileId(AccountFileDTO accountFileDTO) {

        if (accountFileDTO.getParentId() != 0){
            AccountFileDO accountFileDO = accountMapper.selectOne(new QueryWrapper<AccountFileDO>()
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
    public Long processFileNameDuplicate(AccountFileDO accountFileDTO) {
        Long selectCount = accountMapper.selectCount(new QueryWrapper<AccountFileDO>()
            .eq("account_id", accountFileDTO.getAccountId())
            .eq("parent_id", accountFileDTO.getParentId())
            .eq("is_dir", accountFileDTO.getIsDir())
            .eq("file_name", accountFileDTO.getFileName()));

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
        return selectCount;
    }

    /**
     * 文件树接口
     * @param accountId
     * @return
     */
    @Override
    public List<FolderTreeNodeDTO> folderTree(Long accountId) {
        List<AccountFileDO> folderList = accountMapper.selectList(new QueryWrapper<AccountFileDO>().eq("account_id", accountId)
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

    /**
     * 批量移动文件或文件夹
     * @param req
     */
    @Override
    public void moveBatch(FileBatchReq req) {
        List<AccountFileDO> accountFileDOList = checkFileIdLegal(req.getFileIds(), req.getAccountId());
        // 检查目标文件夹ID及子文件夹是否合法
        checkTargetParentIdLegal(req);

        accountFileDOList.forEach(accountFileDO -> accountFileDO.setParentId(req.getTargetParentId()));

        // 批量移动文件到目标文件夹：重复文件名处理
        // accountFileDOList.forEach(this::processFileNameDuplicate);
        // 更新文件或文件夹的父目录ID
        // for(AccountFileDO accountFileDO : accountFileDOList) {
        //     if (accountMapper.updateById(accountFileDO) < 0) {
        //         throw new BizException(BizCodeEnum.FILE_BATCH_UPDATE_FAILED);
        //     }
        // }
        accountFileDOList.forEach(accountFileDO -> {
            // 检查文件名是否重复
            Long selectCount = processFileNameDuplicate(accountFileDO);
            if (selectCount > 0) {
                accountMapper.updateById(accountFileDO);
            }
        });
    }

    private void  checkTargetParentIdLegal(FileBatchReq req) {
        // 目标文件ID不能是文件
        AccountFileDO targetAccountFileDO = accountMapper.selectOne(new QueryWrapper<AccountFileDO>()
                .eq("id", req.getTargetParentId())
                .eq("is_dir", FolderFlagEnum.YES.getCode())
                .eq("account_id", req.getAccountId()));
        if (targetAccountFileDO == null) {
            log.error("目标文件ID不是文件，targetParentId:{}", req.getTargetParentId());
            throw new BizException(BizCodeEnum.FILE_TARGET_PARENT_ILLEGAL);
        }

        // 要操作的文件列表不能包括目标文件ID
        List<AccountFileDO> preparAccountFileDOList = accountMapper.selectList(new QueryWrapper<AccountFileDO>()
                .in("id", req.getFileIds())
                .eq("account_id", req.getAccountId()));
        List<AccountFileDO> allAccountFileDOList = new ArrayList<>();
        findAllAccountFileDOWithRecure(allAccountFileDOList, preparAccountFileDOList, false);
        
        if(allAccountFileDOList.stream().anyMatch(accountFileDO -> Objects.equals(accountFileDO.getId(), req.getTargetParentId()))){
            throw new BizException(BizCodeEnum.FILE_TARGET_PARENT_ILLEGAL);
        }
    }

    /**
     * 递归查询所有子文件夹
     * @param allAccountFileDOList
     * @param preparAccountFileDOList
     * @param onlyFolder 是否只查询文件夹
     */
    public void findAllAccountFileDOWithRecure(List<AccountFileDO> allAccountFileDOList,
            List<AccountFileDO> preparAccountFileDOList, boolean onlyFolder) {
        for(AccountFileDO accountFileDO : preparAccountFileDOList) {
            if (Objects.equals(accountFileDO.getIsDir(), FolderFlagEnum.YES.getCode())) {
                // 递归查找
                List<AccountFileDO> childAccountFileDOList = accountMapper.selectList(new QueryWrapper<AccountFileDO>()
                        .eq("parent_id", accountFileDO.getId()));
                findAllAccountFileDOWithRecure(allAccountFileDOList, childAccountFileDOList, onlyFolder);
            }
            if (!onlyFolder || Objects.equals(accountFileDO.getIsDir(), FolderFlagEnum.YES.getCode())) {
                allAccountFileDOList.add(accountFileDO);
            }
        }
    }

    public List<AccountFileDO> checkFileIdLegal(List<Long> fileIds, Long accountId) {
        List<AccountFileDO> accountFileDOList = accountMapper.selectList(new QueryWrapper<AccountFileDO>()
                .in("id", fileIds)
                .eq("account_id", accountId));
        if (accountFileDOList.size() != fileIds.size()) {
            log.error("文件不存在，fileIds:{}", fileIds);
            throw new BizException(BizCodeEnum.FILE_NOT_EXISTS);
        }
        return accountFileDOList;
    }

    /**
     * 批量删除文件或文件夹
     * @param req
     */
    @SuppressWarnings("null")
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delBatch(FileDelReq req) {
        // 1. 检查文件ID数量是否合法，是否属于当前用户
        List<AccountFileDO> accountFileDOList = checkFileIdLegal(req.getFileIds(), req.getAccountId());
        // 2. 判断文件是否属于文件夹，如果是文件夹，需要递归删除所有子文件，并进行删除
        List<AccountFileDO> storeAccountFileDOList = new ArrayList<>();
        findAllAccountFileDOWithRecure(storeAccountFileDOList, accountFileDOList, false);
        List<Long> allFileIdList = storeAccountFileDOList.stream().map(AccountFileDO::getId).collect(Collectors.toList());
        // 3. 更新存储信息 TODO: 考虑加个分布式锁，防止并发更新导致的错误结果, 按 account_id 锁粒度
        long allFileSize = storeAccountFileDOList.stream()
                .filter(accountFileDO -> accountFileDO.getIsDir() == FolderFlagEnum.NO.getCode())
                .mapToLong(AccountFileDO::getFileSize).sum();
        
        StorageDO storageDO = storageMapper.selectOne(new QueryWrapper<StorageDO>()
                .eq("account_id", req.getAccountId()));
        storageDO.setUsedSize(storageDO.getUsedSize() - allFileSize);
        storageMapper.updateById(storageDO); 

        // 4. 批量删除文件或文件夹
        accountMapper.deleteBatchIds(allFileIdList);
    }

    /**
     * 上传文件
     * @param req
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void fileUpload(FileUploadReq req) {
        // 检查账号存储容量是否足够
        boolean isEnough = checkAndUpdateCapacity(req.getAccountId(), req.getFileSize());
        if (!isEnough) {
            throw new BizException(BizCodeEnum.FILE_STORAGE_NOT_ENOUGH);
        }
        // 上传到存储引擎
        String storeFileObjectKey = storeFile(req);
        // 存储文件关系 + 账号与文件关系
        saveFileAndAccountFile(req, storeFileObjectKey);
    }

    /**
     * 检查账号存储容量是否足够
     * @param accountId 账号id
     * @param fileSize 文件大小（字节）
     * @return 是否足够
     */
    public boolean checkAndUpdateCapacity(Long accountId, Long fileSize) {
        StorageDO storageDO = storageMapper.selectOne(new QueryWrapper<StorageDO>()
                .eq("account_id", accountId));
        if (storageDO.getUsedSize() + fileSize > storageDO.getTotalSize()) {
            return false;
        }
        storageDO.setUsedSize(storageDO.getUsedSize() + fileSize);
        storageMapper.updateById(storageDO);
        return true;
    }

    /**
     * 上传文件到存储引擎
     * @param req
     * @return 存储引擎文件对象key
     */
    String storeFile(FileUploadReq req) {
        String objectKey = "files/" + CommonUtil.getFilePath(req.getFileName());
        String bucketName = storageProperties.getRest().getBucketName();
        if (req.getFile() == null) {
            log.warn(
                    "File upload rejected for key {}: multipart field 'file' is missing",
                    objectKey);
            throw new BizException(BizCodeEnum.FILE_UPLOAD_FAILED);
        }
        try {
            boolean uploaded =
                    storeFileEngine.upload(bucketName, objectKey, req.getFile());
            if (!uploaded) {
                throw new BizException(BizCodeEnum.FILE_UPLOAD_FAILED);
            }
            return objectKey;
        } catch (BizException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            log.error(
                    "Object upload failed for key {} with {}",
                    objectKey,
                    exception.getClass().getSimpleName());
            throw new BizException(BizCodeEnum.FILE_UPLOAD_FAILED);
        }
    }

    /**
     * 存储文件关系 + 账号与文件关系
     * @param req
     * @param storeFileObjectKey 存储引擎文件对象key
     */
    private void saveFileAndAccountFile(FileUploadReq req, String storeFileObjectKey) {
        // 保存文件
        FileDO fileDO = saveFile(req, storeFileObjectKey);
        // 保存文件账号关系
        AccountFileDTO accountFileDTO = AccountFileDTO.builder()
                .accountId(req.getAccountId())
                .parentId(req.getParentId())
                .fileId(fileDO.getId())
                .fileName(fileDO.getFileName())
                .isDir(FolderFlagEnum.NO.getCode()) 
                .fileSize(fileDO.getFileSize())
                .fileSuffix(fileDO.getFileSuffix())
                .fileType(FileTypeEnum.fromExtension(fileDO.getFileSuffix()).name()) 
                .build();
        saveAccountFile(accountFileDTO);
    }

    private FileDO saveFile(FileUploadReq req, String storeFileObjectKey) {
        FileDO fileDO = new FileDO();
        fileDO.setAccountId(req.getAccountId());
        fileDO.setFileName(req.getFileName());
        fileDO.setFileSize(req.getFile() != null ? req.getFileSize() : req.getFileSize());
        fileDO.setFileSuffix(CommonUtil.getFileSuffix(req.getFileName()));
        fileDO.setObjectKey(storeFileObjectKey);
        fileDO.setIdentifier(req.getIdentifier());

        fileMapper.insert(fileDO);
        return fileDO;
    }

    /**
     * 批量复制文件或文件夹
     * @param req
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void copyBatch(FileBatchReq req) {
        // 1. 检查文件ID数量是否合法，是否属于当前用户
        List<AccountFileDO> accountFileDOList = checkFileIdLegal(req.getFileIds(), req.getAccountId());
        // 2. 检查目标父目录是否合法
        checkTargetParentIdLegal(req);
        // 3. 执行拷贝，递归处理
        List<AccountFileDO> copyAccountFileDOList = findBatchCopyFileWithRecure(accountFileDOList, req.getTargetParentId());
        
        // 4. 计算存储空间
        long totalFileSize = copyAccountFileDOList.stream()
                .filter(accountFileDO -> accountFileDO.getIsDir() == FolderFlagEnum.NO.getCode())
                .mapToLong(AccountFileDO::getFileSize).sum();
        if (!checkAndUpdateCapacity(req.getAccountId(), totalFileSize)) {
            throw new BizException(BizCodeEnum.FILE_STORAGE_NOT_ENOUGH);
        }
        // 5. 保存
        accountMapper.insertFileBatch(copyAccountFileDOList);
    }

    /**
     * 递归复制文件或文件夹
     * @param accountFileDOList 要复制的文件或文件夹列表
     * @param targetParentId 目标父目录id
     * @return 复制后的文件或文件夹列表
     */
    private List<AccountFileDO> findBatchCopyFileWithRecure(List<AccountFileDO> accountFileDOList,
            Long targetParentId) {
        List<AccountFileDO> newAccountFileDOList = new ArrayList<>();
        newAccountFileDOList.forEach(accountFileDO -> doCopyChildFile(newAccountFileDOList, accountFileDO, targetParentId));
        return newAccountFileDOList;
    }

     /**
      * 复制子文件或文件夹
      * @param newAccountFileDOList 新的文件或文件夹列表
      * @param accountFileDO 要复制的文件或文件夹
      * @param targetParentId 目标父目录id
      */
    private void doCopyChildFile(List<AccountFileDO> newAccountFileDOList, AccountFileDO accountFileDO,
            Long targetParentId) {
        Long oldAccountFileId = accountFileDO.getId();
        accountFileDO.setId(IdUtil.getSnowflakeNextId());
        accountFileDO.setParentId(targetParentId);
        accountFileDO.setGmtCreate(null);
        accountFileDO.setGmtModified(null);

        // 处理文件名重复问题
        processFileNameDuplicate(accountFileDO);
        // 放入容器新列表
        newAccountFileDOList.add(accountFileDO);
        // 递归处理子文件或文件夹
        if (accountFileDO.getIsDir() == FolderFlagEnum.YES.getCode()) {
            List<AccountFileDO> childAccountFileDOList = findChildFileAccountFile(accountFileDO.getAccountId(), oldAccountFileId);
            if (CollectionUtils.isEmpty(childAccountFileDOList)) {
                return;
            }
            // 递归处理
            childAccountFileDOList.forEach(childAccountFileDO -> doCopyChildFile(newAccountFileDOList, childAccountFileDO, accountFileDO.getId()));
        }
    }

     /**
      * 查找子文件或文件夹
      * @param accountId 账号id
      * @param oldAccountFileId 旧文件或文件夹id
      * @return 子文件或文件夹列表
      */
     private List<AccountFileDO> findChildFileAccountFile(Long accountId, Long oldAccountFileId) {
        return accountMapper.selectList(new QueryWrapper<AccountFileDO>()
                .eq("account_id", accountId)
                .eq("parent_id", oldAccountFileId)
                .orderByDesc("is_dir")
            );
     }

     /**
      * 简易搜索文件或文件夹
      * @param accountId 账号id
      * @param search 搜索关键词
      * @return 搜索到的文件或文件夹列表
      */
     @Override
     public List<AccountFileDTO> searchFile(Long accountId, String search) {
        List<AccountFileDO> accountFileDOList = accountMapper.selectList(new QueryWrapper<AccountFileDO>()
                .eq("account_id", accountId)
                .like("file_name", search)
                .orderByDesc("is_dir")
                .orderByDesc("gmt_create").last("limit 30")
            );
        return SpringBeanUtil.copyProperties(accountFileDOList, AccountFileDTO.class);
     }

     /**
      * 文件秒传
      * @param req
      */
     @Override
     @Transactional(rollbackFor = Exception.class)
     public Boolean fastUpload(FileFastUploadReq req) {
        // 检查文件是否存在
        FileDO fileDO = fileMapper.selectOne(new QueryWrapper<FileDO>()
                .eq("identifier", req.getIdentifier()));
        // 检查空间是否足够
        if (fileDO != null && checkAndUpdateCapacity(req.getAccountId(), fileDO.getFileSize())) {
            // 处理文件秒传逻辑
            AccountFileDTO accountFileDTO = new AccountFileDTO();
            accountFileDTO.setAccountId(req.getAccountId());
            accountFileDTO.setFileId(fileDO.getId());
            accountFileDTO.setParentId(req.getParentId());
            accountFileDTO.setFileName(fileDO.getFileName());
            accountFileDTO.setFileSize(fileDO.getFileSize());
            accountFileDTO.setDel(false);
            accountFileDTO.setIsDir(FolderFlagEnum.NO.getCode());
            saveAccountFile(accountFileDTO);
            return true;
        }
        return false;
     }

     /**
      * 批量下载文件
      * @param req
      * @return
      */
     @Override
     public List<FileDownloadDTO> batchDownloadUrl(FileDownloadReq req) {
        List<AccountFileDO> accountFileDOList = accountMapper.selectList(new QueryWrapper<AccountFileDO>()
            .eq("account_id", req.getAccountId())
            .eq("is_dir", FolderFlagEnum.NO.getCode())
            .in("id", req.getFileIds())
        );
        List<FileDownloadDTO> list = new ArrayList<>();

        String bucketName = storageProperties.getRest().getBucketName();
        for(AccountFileDO accountFileDO : accountFileDOList){
            String objectKey = fileMapper.selectOne(new QueryWrapper<FileDO>()
            .eq("id", accountFileDO.getFileId())).getObjectKey();
            // 获取下载url
            String downloadUrl = storeFileEngine.getDownloadUrl(bucketName, objectKey, 10L, TimeUnit.MINUTES);
            FileDownloadDTO downloadDTO = new FileDownloadDTO(accountFileDO.getFileName(), downloadUrl);
            
            list.add(downloadDTO);
        } 
        return list;
     }
}
