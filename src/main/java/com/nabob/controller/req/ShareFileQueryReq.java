package com.nabob.controller.req;

/**
 * ShareFileQueryReq
 */
import lombok.Data;

@Data
public class ShareFileQueryReq {
    private Long shareId;
    private Long parentId;
}
