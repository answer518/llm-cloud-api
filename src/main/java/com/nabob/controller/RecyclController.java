package com.nabob.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.nabob.controller.req.RecycleDelReq;
import com.nabob.controller.req.RecycleRestoreReq;
import com.nabob.dto.AccountFileDTO;
import com.nabob.interceptor.LoginInterceptor;
import com.nabob.service.RecyclService;
import com.nabob.utils.JsonData;

import io.swagger.v3.oas.annotations.media.Schema;

@RestController
@RequestMapping("/api/recycl/v1")
@Schema(description = "回收站接口")
public class RecyclController {

    @Autowired
    private RecyclService recyclService;

    /**
     * 获取回收站下的文件列表
     */
    @GetMapping("/list")
    @Schema(description = "获取回收站下的文件列表")
    public JsonData list() {
        Long accountId = LoginInterceptor.threadLocal.get().getId();
        List<AccountFileDTO> accountFileDTOList = recyclService.listCycleFiles(accountId);
        return JsonData.buildSuccess(accountFileDTOList); 
    }

    /**
     * 彻底删除回收站下的文件
     */
    @GetMapping("/delete")
    @Schema(description = "彻底删除回收站下的文件")
    public JsonData delete(@RequestBody RecycleDelReq req) {
        Long accountId = LoginInterceptor.threadLocal.get().getId();
        req.setAccountId(accountId);
        recyclService.deleteCycleFiles(req);
        return JsonData.buildSuccess();
    }

    /**
     * 恢复回收站下的文件
     */
    @PostMapping("/restore")
    @Schema(description = "恢复回收站下的文件")
    public JsonData restore(@RequestBody RecycleRestoreReq req) {
        Long accountId = LoginInterceptor.threadLocal.get().getId();
        req.setAccountId(accountId);
        recyclService.restoreFiles(req);
        return JsonData.buildSuccess();
    }
}
