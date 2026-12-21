package com.nabob.controller.req;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "文件夹创建请求参数")
public class FolderCreatReq {

    /**
     * 文件夹名称
     */
    @Schema(description = "文件夹名称", required = true)
    private String folderName;

    /**
     * 父文件id
     */
    @Schema(description = "父文件夹ID")
    private Long parentId;

    /**
     * 用户ID
     */
    @Schema(description = "用户ID", required = true)
    private Long accountId;

}
