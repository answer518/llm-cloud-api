package com.nabob.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * FileDownloadDTO
 */
@Data
@AllArgsConstructor
public class FileDownloadDTO {
    private String fileName;
    private String downloadUrl;
}
