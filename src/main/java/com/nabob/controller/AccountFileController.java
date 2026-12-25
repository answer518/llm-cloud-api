package com.nabob.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
     * 文件上传
     * @param req
     * @return
     */
    @Operation(summary = "文件上传", description = "上传文件到指定文件夹")
    @ApiResponse(responseCode = "200", description = "成功上传文件",
            content = @Content(schema = @Schema(implementation = JsonData.class)))
    @PostMapping("/upload")
    public JsonData upload(FileUploadReq req) {
        Long accountId = LoginInterceptor.threadLocal.get().getId();
        req.setAccountId(accountId);
        accountFileService.fileUpload(req);
        return JsonData.buildSuccess();
    }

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

    /**
     * 移动文件或文件夹
     * 
     * @param req 包含移动或复制文件或文件夹信息的请求对象
     * @return 成功移动或复制文件或文件夹的JsonData对象
     */
    @Operation(summary = "移动文件或文件夹", description = "将文件或文件夹移动到指定目标")
    @ApiResponse(responseCode = "200", description = "成功移动或复制文件或文件夹",
            content = @Content(schema = @Schema(implementation = JsonData.class)))
    @PostMapping("/move_batch")
    public JsonData moveFileBatch(@Parameter(description = "移动文件或文件夹请求对象", required = true) @RequestBody FileBatchReq req) {
        Long accountId = LoginInterceptor.threadLocal.get().getId();
        req.setAccountId(accountId); 
        accountFileService.moveBatch(req);
        return JsonData.buildSuccess();
    }

    /**
     * 批量删除文件或文件夹
     * 
     * @param req 包含删除文件或文件夹信息的请求对象
     * @return 成功删除文件或文件夹的JsonData对象
     */
    @Operation(summary = "批量删除文件或文件夹", description = "删除指定的文件或文件夹")
    @ApiResponse(responseCode = "200", description = "成功删除文件或文件夹",
            content = @Content(schema = @Schema(implementation = JsonData.class)))
    @PostMapping("/del_batch")
    public JsonData delFileBatch(@Parameter(description = "删除文件或文件夹请求对象", required = true) @RequestBody FileDelReq req) {
        Long accountId = LoginInterceptor.threadLocal.get().getId();
        req.setAccountId(accountId);
        accountFileService.delBatch(req);
        return JsonData.buildSuccess();
    }

    /**
     * 文件复制
     * 
     * @param req 包含复制文件或文件夹信息的请求对象
     * @return 成功复制文件或文件夹的JsonData对象
     */
    @Operation(summary = "文件复制", description = "复制指定的文件或文件夹")
    @ApiResponse(responseCode = "200", description = "成功复制文件或文件夹",
            content = @Content(schema = @Schema(implementation = JsonData.class)))
    @PostMapping("/copy_batch")
    public JsonData copyFileBatch(@Parameter(description = "复制文件或文件夹请求对象", required = true) @RequestBody FileBatchReq req) {
        Long accountId = LoginInterceptor.threadLocal.get().getId();
        req.setAccountId(accountId); 
        accountFileService.copyBatch(req);
        return JsonData.buildSuccess();
    }

    /**
     * 文件秒传
     * 
     * @param req 包含文件秒传信息的请求对象
     * @return 成功上传文件的JsonData对象
     */
    @Operation(summary = "文件秒传", description = "将文件上传到指定的存储桶")
    @ApiResponse(responseCode = "200", description = "成功上传文件",
            content = @Content(schema = @Schema(implementation = JsonData.class)))
    @PostMapping("/fast_upload")
    public JsonData fastUpload(@Parameter(description = "文件秒传请求对象", required = true) @RequestBody FileFastUploadReq req) {
        Long accountId = LoginInterceptor.threadLocal.get().getId();
        req.setAccountId(accountId);
        Boolean flag = accountFileService.fastUpload(req);
        return JsonData.buildSuccess(flag); 
    }

    /**
     * 搜索文件或文件夹
     * 
     * @param req 包含搜索文件或文件夹信息的请求对象
     * @return 成功搜索文件或文件夹的JsonData对象
     */
    @Operation(summary = "搜索文件或文件夹", description = "根据指定条件搜索文件或文件夹")
    @ApiResponse(responseCode = "200", description = "成功搜索文件或文件夹",
            content = @Content(schema = @Schema(implementation = JsonData.class)))
    @PostMapping("/search")
    public JsonData searchFile(@RequestParam("search") String search) {
        Long accountId = LoginInterceptor.threadLocal.get().getId();

        List<AccountFileDTO> list = accountFileService.searchFile(accountId, search);
        return JsonData.buildSuccess(list);
    }

    // 多文件下载
    @Operation(summary = "多文件下载", description = "根据指定文件ID列表下载文件")
    @ApiResponse(responseCode = "200", description = "成功下载文件",
            content = @Content(schema = @Schema(implementation = JsonData.class)))
    @PostMapping("/batch_download")
    public JsonData downloadFileBatch(@Parameter(description = "多文件下载请求对象", required = true) @RequestBody FileDownloadReq req) {
        Long accountId = LoginInterceptor.threadLocal.get().getId();
        req.setAccountId(accountId);
        List<FileDownloadDTO> list = accountFileService.batchDownloadUrl(req);
        return JsonData.buildSuccess(list);
    }
}
