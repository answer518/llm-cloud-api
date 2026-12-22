package com.nabob.controller.req;

import java.util.List;

import lombok.Data;

@Data
public class FileDelReq {
    /**
     * 文件id列表
     */
    private List<Long> fileIds;

    /**
     * 账号id
     */
    private Long accountId;
}
