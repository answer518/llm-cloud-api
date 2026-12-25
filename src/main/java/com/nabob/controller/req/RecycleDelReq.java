package com.nabob.controller.req;

import java.util.List;

/**
 * RecycleDelReq
 */
import lombok.Data;

@Data
public class RecycleDelReq {

    private List<Long> fileIds;
    private Long accountId;
}
