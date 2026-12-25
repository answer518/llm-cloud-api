package com.nabob.controller.req;

import java.io.Serializable;
import java.util.List;

/**
 * FileDownloadReq
 */
import lombok.Data;

/**
 * FileDownloadReq
 */
@Data 
public class FileDownloadReq implements Serializable {
    private Long accountId;
    private List<Long> fileIds;
}
