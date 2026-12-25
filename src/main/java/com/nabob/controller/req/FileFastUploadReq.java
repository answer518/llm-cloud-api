package com.nabob.controller.req;

import org.springframework.web.multipart.MultipartFile;

import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
public class FileFastUploadReq {
    /**
     * 文件名
     */
    private String fileName;

    /**
     * 文件唯一标识符
     */
    private String identifier;

    /**
     * 账号id
     */ 
    private Long accountId;
    /**
     * 父文件id
     */
    private Long parentId;
    /**
     * 文件大小（字节）
     */
    private Long fileSize;
    /**
     * 文件内容
     */
    private MultipartFile file;
}
