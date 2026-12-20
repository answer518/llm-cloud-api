package com.nabob.utils;

import com.alibaba.fastjson.JSON;
import com.nabob.enums.BizCodeEnum;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@AllArgsConstructor
@NoArgsConstructor
public class JsonData {

    /**
     * 状态码: 0 成功, 其他失败码
     */
    private Integer code;
    /**
     * 状态描述
     */
    private String msg;
    /**
     * 数据
     */
    private Object data;

    /**
     * 获取远程数据
     * @param <T>
     * @param typeReference
     * @return
     */
    public <T> T getData(Class<T> typeReference) {
        return JSON.parseObject(JSON.toJSONString(data), typeReference);
    }

    /**
     * 成功
     * @param data
     * @return
     */
    public static JsonData buildSuccess() {
        return new JsonData(0, null, null);
    }

    /**
     * 成功
     * @param data
     * @return
     */
    public static JsonData buildSuccess(Object data) {
        return new JsonData(0, "success", data);
    }
    /**
     * 失败，传入失败描述
     * @param code
     * @param msg
     * @return
     */
    public static JsonData buildError(String msg) {
        return new JsonData(-1, msg, null);
    }

    /**
     * 自定义状态码和错误信息
     * @param code
     * @param msg
     * @return
     */
    public static JsonData buildCodeAndMsg(Integer code, String msg) {
        return new JsonData(code, msg, null);
    }

    /**
     * 自定义状态码和错误信息
     * @param code
     * @param msg
     * @return
     */
    public static JsonData buildResult(BizCodeEnum bizCodeEnum) {
        return buildCodeAndMsg(bizCodeEnum.getCode(), bizCodeEnum.getMessage());
    }

    public boolean isSuccess() {
        return code == 0;
    }
}
