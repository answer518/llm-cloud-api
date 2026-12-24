package com.nabob.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.nabob.anotation.ShareCodeCheck;
import com.nabob.aspect.ShareCodeAspect;
import com.nabob.controller.req.ShareCancelReq;
import com.nabob.controller.req.ShareCheckReq;
import com.nabob.controller.req.ShareCreateReq;
import com.nabob.controller.req.ShareFileQueryReq;
import com.nabob.dto.AccountFileDTO;
import com.nabob.dto.ShareDTO;
import com.nabob.dto.ShareDetailDTO;
import com.nabob.dto.ShareSimpleDTO;
import com.nabob.enums.BizCodeEnum;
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

    /**
     * 访问分享接口
     * @param shareId
     * @return
     */
    @RequestMapping("/visit")
    public JsonData visit(@RequestParam(value="shareId") Long shareId) {
        ShareSimpleDTO shareSimpleDTO = shareService.simpleDetail(shareId);
        return JsonData.buildSuccess(shareSimpleDTO);
    } 

    /**
     * 校验分享码
     * @param shareCode
     * @return
     */
    @RequestMapping("/check_share_code")
    public JsonData checkShareCode(@RequestBody ShareCheckReq req) {
        String shareToken = shareService.checkShareCode(req);
        if (shareToken == null) {
            return JsonData.buildResult(BizCodeEnum.SHARE_NOT_EXIST);
        }
        return JsonData.buildSuccess(shareToken);
    }

    /**
     * 查看分享详情
     * @param shareId
     * @return
     */
    @RequestMapping("/detail")
    @ShareCodeCheck
    public JsonData detail() {
        Long shareId = ShareCodeAspect.getShareId();
        ShareDetailDTO shareDetailDTO = shareService.detail(shareId);
        return JsonData.buildSuccess(shareDetailDTO);
    }

    /**
     * 查看某个分享文件夹下的文件列表
     * @param shareId
     * @return
     */
    @RequestMapping("/list_share_file")
    @ShareCodeCheck
    public JsonData listShareFile(@RequestBody ShareFileQueryReq req) {
        Long shareId = ShareCodeAspect.getShareId();
        req.setShareId(shareId);
        List<AccountFileDTO > list = shareService.listShareFile(req);
        return JsonData.buildSuccess(list);
    }
}
