package com.nabob.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum FolderFlagEnum {
/**
     * 是否是文件夹 0不是 1是
     */
    NO(0),

    YES(1);

    private final Integer code;
}
