package com.nabob.utils;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.BeanUtils;

public class SpringBeanUtil {

    /**
     * 复制属性
     * @param source
     * @param targetClazz
     * @return
     */
    public static <T> T copyProperties(Object source, Class<T> target) {
        try {
            T t = target.getConstructor().newInstance();
            BeanUtils.copyProperties(source, t);
            return t;
        } catch (Exception e) {
           throw new RuntimeException("复制属性失败", e);
        }
    }

    /**
     * 复制一份相同的属性列表
     * @param source
     * @param targetClazz
     * @return
     */
    public static <S, T> List<T> copyProperties(List<S> sourceList, Class<T> target) {
        ArrayList<T> targetList = new ArrayList<>();
        sourceList.forEach(source -> {
            T t = copyProperties(source, target);
            targetList.add(t);
        });
        return targetList;
    }
}
