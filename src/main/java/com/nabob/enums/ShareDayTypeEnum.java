package com.nabob.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ShareDayTypeEnum {

    PERMANENT(0, 0),
    SERVE_DAYS(1, 7),
    THIRTY_DAYS(2, 30);

    private Integer dayType;
    private Integer days;

    /**
     * 根据类型获取对应的天数
     */
    public static Integer getDaysByType(Integer dayType) {
        for (ShareDayTypeEnum type : values()) {
            if (type.getDayType().equals(dayType)) {
                return type.getDays();
            }
        }
        return SERVE_DAYS.getDays();
    }
}
