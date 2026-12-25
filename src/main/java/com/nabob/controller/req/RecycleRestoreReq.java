package com.nabob.controller.req;

import java.util.List;

/**
 * RecycleRestoreReq
 */
import lombok.Data;

@Data
public class RecycleRestoreReq {

    private List<Long> fileIds;
    private Long accountId;
}
