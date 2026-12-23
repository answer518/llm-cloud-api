package com.nabob.controller.req;

import java.util.List;

import lombok.Data;

@Data
public class ShareCreateReq {

    /**
     * 分享名称
     */
    private String name;
    /**
     * 分享类型，是否需要分享码
     */
    private String shareType;

    /**
     * 分享有效天数：0表示永久有效
     */
    private Integer shareDayType;

    /**
     * 分享文件ID列表
     */ 
    private List<Long> fileIds;

    /**
     * 分享人ID
     */
    private Long accountId;
}
