package com.nabob.controller.req;

import java.util.List;

import lombok.Data;

@Data
public class FileUploadReq {
    /**
     * 文件大小（字节）
     */
    private Long fileSize;

    /**
     * 账号id
     */
    private Long accountId;
}
