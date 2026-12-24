package com.nabob.service;

import java.util.List;

import com.nabob.controller.req.FileBatchReq;
import com.nabob.controller.req.FileDelReq;
import com.nabob.controller.req.FileUpdateReq;
import com.nabob.controller.req.FileUploadReq;
import com.nabob.controller.req.FolderCreatReq;
import com.nabob.dto.AccountFileDTO;
import com.nabob.dto.FolderTreeNodeDTO;
import com.nabob.entity.AccountFileDO;

public interface AccountFileService {
    /**
     * 上传文件
     * @param req
     */
    void fileUpload(FileUploadReq req);
    /**
     * 创建文件夹
     * @param req
     */
    Long createFolder(FolderCreatReq req);
    /**
     * 列出指定文件夹下的所有文件列表
     * @param accountId
     * @param parentId
     * @return
     */
    List<AccountFileDTO> listFile(Long accountId, Long parentId);
    /**
     * 重命名文件
     * @param req
     */
    void renameFile(FileUpdateReq req);
    /**
     * 生成文件夹树结构
     * @param accountId
     * @return
     */
    List<FolderTreeNodeDTO> folderTree(Long accountId);
    /**
     * 批量移动文件或文件夹
     * @param req
     */
    void moveBatch(FileBatchReq req);
    /**
     * 批量删除文件或文件夹
     * @param req
     */
    void delBatch(FileDelReq req);
    /**
     * 批量复制文件或文件夹
     * @param req
     */
    void copyBatch(FileBatchReq req);
    /**
     * 检查文件ID是否合法
     * @param fileIds
     * @param accountId
     * @return
     */
    List<AccountFileDO> checkFileIdLegal(List<Long> fileIds, Long accountId);
    /**
     * 递归查询所有子文件夹
     * @param allAccountFileDOList
     * @param preparAccountFileDOList
     * @param onlyFolder 是否只查询文件夹
     */
    void findAllAccountFileDOWithRecure(List<AccountFileDO> allAccountFileDOList,
            List<AccountFileDO> preparAccountFileDOList, boolean onlyFolder);
}
