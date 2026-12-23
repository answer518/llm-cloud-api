package com.nabob.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
public enum ShareTypeEnum {
    NO_CODE("no_code"),
    NEED_CODE("need_code");
    
    /**
     * 分享类型
     */
    private final String type;

    ShareTypeEnum(String type) {
        this.type = type;
    }
}
