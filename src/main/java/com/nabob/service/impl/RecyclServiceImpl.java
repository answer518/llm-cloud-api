package com.nabob.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.nabob.controller.req.RecycleDelReq;
import com.nabob.controller.req.RecycleRestoreReq;
import com.nabob.dto.AccountFileDTO;
import com.nabob.entity.AccountFileDO;
import com.nabob.enums.BizCodeEnum;
import com.nabob.enums.FolderFlagEnum;
import com.nabob.exception.BizException;
import com.nabob.mapper.AccountFileMapper;
import com.nabob.service.AccountFileService;
import com.nabob.service.RecyclService;
import com.nabob.utils.SpringBeanUtil;

import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class RecyclServiceImpl implements RecyclService {

    @Autowired
    private AccountFileMapper accountFileMapper;

    @Autowired
    private AccountFileService accountFileService;

    @Override
    public List<AccountFileDTO> listCycleFiles(Long accountId) {
        List<AccountFileDO> recycleFileDOList = accountFileMapper.selectRecycleFiles(accountId, null);
        // 如果是文件夹，就只显示文件夹，不显示里面的其它子文件
        List<Long> fileIdList = recycleFileDOList.stream().map(AccountFileDO::getId).toList();
        List<AccountFileDO> accountFileDOList = recycleFileDOList.stream()
            .filter(accountFileDO -> !fileIdList.contains(accountFileDO.getParentId()))
            .collect(Collectors.toList());
        
        return SpringBeanUtil.copyProperties(accountFileDOList, AccountFileDTO.class); 
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCycleFiles(RecycleDelReq req) {
        List<AccountFileDO> records = accountFileMapper.selectRecycleFiles(req.getAccountId(), req.getFileIds());
        if (req.getFileIds().size() != records.size()) {
            throw new BizException(BizCodeEnum.FILE_DEL_BATCH_ILLEGAL);
        }
        List<AccountFileDO> allRecords = new ArrayList<>();
        findAllAccountDOWithRecur(allRecords, records, false);
        List<Long> recycleFileIds = allRecords.stream().map(AccountFileDO::getId).collect(Collectors.toList());
        // 批量删除文件
        accountFileMapper.deleteRecycleFiles(recycleFileIds);
    }

    private void findAllAccountDOWithRecur(List<AccountFileDO> allRecords, List<AccountFileDO> records, boolean onlyFolder) {
        for(AccountFileDO accountFileDO : records) {
            if (Objects.equals(accountFileDO.getIsDir(), FolderFlagEnum.YES.getCode())) {
                // 递归查找
                List<AccountFileDO> childAccountFileDOList = accountFileMapper.selectRecycleChildFiles(accountFileDO.getId(), accountFileDO.getAccountId());
                findAllAccountDOWithRecur(allRecords, childAccountFileDOList, onlyFolder);
            }
            if (!onlyFolder || Objects.equals(accountFileDO.getIsDir(), FolderFlagEnum.YES.getCode())) {
                allRecords.add(accountFileDO);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restoreFiles(RecycleRestoreReq req) {
        // 文件ID数量是否合法
        List<AccountFileDO> accountFileDOList = accountFileMapper.selectRecycleFiles(req.getAccountId(), req.getFileIds());
        if (req.getFileIds().size() != accountFileDOList.size()) {
            throw new BizException(BizCodeEnum.FILE_RESTORE_ILLEGAL);
        } 
        // 还原前检查是否有重名的文件
        accountFileDOList.forEach(accountFileDO -> {
            Long selectCount = accountFileService.processFileNameDuplicate(accountFileDO);
            if (selectCount > 0){
                accountFileMapper.updateRecycleFileNameById(accountFileDO.getId(), accountFileDO.getFileName());
            }
        });
        List<AccountFileDO> allRecords = new ArrayList<>();
        findAllAccountDOWithRecur(allRecords, accountFileDOList, false);
        List<Long> allFileIds = allRecords.stream().map(AccountFileDO::getId).collect(Collectors.toList());
        // 检查空间是否足够
        if (!accountFileService.checkAndUpdateCapacity(req.getAccountId(), allRecords.stream()
            .map(accountFileDO -> accountFileDO.getFileSize() == null ? 0L : accountFileDO.getFileSize()).mapToLong(Long::valueOf).sum())){
            throw new BizException(BizCodeEnum.FILE_STORAGE_NOT_ENOUGH);
        }
        // 批量还原文件
        accountFileMapper.restoreFiles(allFileIds);
    } 
}