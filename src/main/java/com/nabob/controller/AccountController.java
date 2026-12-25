package com.nabob.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.nabob.controller.req.AccountLoginReq;
import com.nabob.controller.req.AccountRegisterReq;
import com.nabob.dto.AccountDTO;
import com.nabob.interceptor.LoginInterceptor;
import com.nabob.service.AccountService;
import com.nabob.utils.JsonData;
import com.nabob.utils.JwtUtil;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/account/v1")
@Tag(name = "用户模块", description = "用户模块接口")
public class AccountController {

    @Autowired
    private AccountService accountService;

    /**
     * 注册接口
     */
    @PostMapping("/register")
    public JsonData register(@RequestBody AccountRegisterReq req){
        accountService.register(req);
        return JsonData.buildSuccess();
    }

    /**
     * 登录模块
     */
    @PostMapping("login")
    @Operation(summary = "用户登录接口", description = "用于用户登录")
    public JsonData login(@RequestBody @Parameter(description = "登录请求参数") AccountLoginReq req) {
        AccountDTO accountDTO = accountService.login(req);
        //生成token jwt
        String token = JwtUtil.geneLoginJWT(accountDTO);
        return JsonData.buildSuccess(token);
    }

    /**
     * 头像上传接口
     */
    @PostMapping("/upload_avatar")
    @Operation(summary = "上传用户头像接口", description = "用于上传用户头像")
    public JsonData uploadAvatar(@RequestParam("file") MultipartFile file){
        String url = accountService.uploadAvatar(file);
        return JsonData.buildSuccess(url);
    }

    /**
     * 获取用户详情
     */
    @GetMapping("detail")
    @Operation(summary = "获取用户详情接口", description = "用于获取用户详情")
    public JsonData findAccount() {
        AccountDTO dto = accountService.queryDetail(LoginInterceptor.threadLocal.get().getId());
        return JsonData.buildSuccess(dto);
    }
}
