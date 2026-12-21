package com.nabob.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.nabob.controller.req.FileUpdateReq;
import com.nabob.controller.req.FolderCreatReq;
import com.nabob.dto.AccountFileDTO;
import com.nabob.dto.FolderTreeNodeDTO;
import com.nabob.interceptor.LoginInterceptor;
import com.nabob.service.AccountFileService;
import com.nabob.utils.JsonData;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/file/v1")
@Tag(name = "文件管理", description = "文件和文件夹的管理接口")
public class AccountFileController {
    @Autowired
    private AccountFileService accountFileService;

    /**
     * 获取文件列表
     *
     * @param parentId 父文件夹ID
     * @return 包含文件列表的JsonData对象
     */
    @Operation(summary = "获取文件列表", description = "根据父文件夹ID获取文件列表")
    @ApiResponse(responseCode = "200", description = "成功获取文件列表",
            content = @Content(schema = @Schema(implementation = JsonData.class)))
    @GetMapping("/list")
    public JsonData list(@Parameter(description = "父文件夹ID", required = true) @RequestParam(value = "parent_id") Long parentId) {
        Long accountId = LoginInterceptor.threadLocal.get().getId();
        List<AccountFileDTO> list = accountFileService.listFile(accountId, parentId);
        return JsonData.buildSuccess(list);
    }

    /**
     * 创建文件夹
     *
     * @param req 包含文件夹创建信息的请求对象
     * @return 包含新文件夹ID的JsonData对象
     */
    @Operation(summary = "创建文件夹", description = "在指定父文件夹下创建新文件夹")
    @ApiResponse(responseCode = "200", description = "成功创建文件夹",
            content = @Content(schema = @Schema(implementation = JsonData.class)))
    @PostMapping("/create_folder")
    public JsonData createFolder(@Parameter(description = "文件夹创建请求对象", required = true) @RequestBody FolderCreatReq req) {
        Long accountId = LoginInterceptor.threadLocal.get().getId();
        req.setAccountId(accountId);
        Long folderId = accountFileService.createFolder(req);
        return JsonData.buildSuccess(folderId);
    }

    /**
     * 文件重命名
     *
     * @param req 包含文件重命名信息的请求对象
     * @return 成功重命名文件的JsonData对象
     */
    @Operation(summary = "文件重命名", description = "重命名指定的文件")
    @ApiResponse(responseCode = "200", description = "成功重命名文件",
            content = @Content(schema = @Schema(implementation = JsonData.class)))
    @PostMapping("/rename_file")
    public JsonData renameFile(@Parameter(description = "文件重命名请求对象", required = true) @RequestBody FileUpdateReq req) {
        Long accountId = LoginInterceptor.threadLocal.get().getId();
        req.setAccountId(accountId);
        accountFileService.renameFile(req);
        return JsonData.buildSuccess();
    }

    /**
     * 查询文件树接口
     *
     * @return 包含文件树结构的JsonData对象
     */
    @Operation(summary = "查询文件树", description = "获取文件树结构")
    @ApiResponse(responseCode = "200", description = "成功获取文件树结构",
            content = @Content(schema = @Schema(implementation = JsonData.class)))
    @GetMapping("/folder_tree")
    public JsonData fileTree() {
        Long accountId = LoginInterceptor.threadLocal.get().getId();
        List<FolderTreeNodeDTO> list = accountFileService.folderTree(accountId);
        return JsonData.buildSuccess(list);
    }
}
