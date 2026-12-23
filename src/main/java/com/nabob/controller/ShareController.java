package com.nabob.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.nabob.controller.req.ShareCancelReq;
import com.nabob.controller.req.ShareCreateReq;
import com.nabob.dto.ShareDTO;
import com.nabob.interceptor.LoginInterceptor;
import com.nabob.service.ShareService;
import com.nabob.utils.JsonData;

@RestController
@RequestMapping("/api/share/v1")
public class ShareController {
    @Autowired
    private ShareService shareService;

    /**
     * 我的分享列表
     * @return
     */
    @RequestMapping("/list")
    public JsonData list() {
        List<ShareDTO> list = shareService.listShare();
        return JsonData.buildSuccess(list);
    }

    /**
     * 创建分享
     * @param req
     * @return
     */
    @RequestMapping("/create")
    public JsonData create(@RequestBody ShareCreateReq req) {
        req.setAccountId(LoginInterceptor.threadLocal.get().getId());
        ShareDTO shareDTO = shareService.createShare(req);
        return JsonData.buildSuccess(shareDTO);
    }

    /**
     * 取消分享
     * @param shareId
     * @return
     */
    @RequestMapping("/cancel")
    public JsonData cancel(@RequestBody ShareCancelReq req) {
        req.setAccountId(LoginInterceptor.threadLocal.get().getId());
        shareService.cancelShare(req);
        return JsonData.buildSuccess();
    }
}
