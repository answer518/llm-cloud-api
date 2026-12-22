package com.nabob.controller.req;

import java.util.List;

import lombok.Data;

@Data
public class FileBatchReq {
    /**
     * 文件id列表
     */
    private List<Long> fileIds;

    /**
     * 目标父目录id 
     */
    private Long targetParentId;

    /**
     * 账号id
     */
    private Long accountId;
}
