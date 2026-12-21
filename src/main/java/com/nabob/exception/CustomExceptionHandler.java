package com.nabob.exception;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

import com.nabob.utils.JsonData;
import lombok.extern.slf4j.Slf4j;

@ControllerAdvice
@Slf4j
public class CustomExceptionHandler {

    @ExceptionHandler
    @ResponseBody
    public JsonData handler(Exception e) {
        log.error("异常信息:{}", e.getMessage());

        if (e instanceof BizException bizException) {
            return JsonData.buildCodeAndMsg(bizException.getCode(), bizException.getMessage());
        }
        return JsonData.buildError("服务器异常"); 
    } 
}
