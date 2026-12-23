package com.nabob.controller.req;

import lombok.Data;

@Data
public class ShareCheckReq {
    /**
     * 分享ID
     */
    private Long shareId;
    /**
     * 分享码
     */
    private String shareCode;
}
