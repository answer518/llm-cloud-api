package com.nabob.controller.req;

import java.util.List;

import lombok.Data;

@Data
public class ShareCancelReq {
    /**
     * 分享ID列表
     */
    private List<Long> shareIds;
    /**
     * 账户ID
     */
    private Long accountId;
}
