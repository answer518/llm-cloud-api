package com.nabob.service;

import java.util.List;

import com.nabob.controller.req.FileUpdateReq;
import com.nabob.controller.req.FolderCreatReq;
import com.nabob.dto.AccountFileDTO;
import com.nabob.dto.FolderTreeNodeDTO;

public interface AccountFileService {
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
}
