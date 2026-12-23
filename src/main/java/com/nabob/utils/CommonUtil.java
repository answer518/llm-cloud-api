package com.nabob.utils;

import java.io.IOException;
import java.io.PrintWriter;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j 
public class CommonUtil {

    /**
     * 响应json数据给前端
     * @param response
     * @param obj
     */
    public static void sendJsonMessage(HttpServletResponse response, Object obj) {
        response.setContentType("application/json;charset=utf-8");
        try(PrintWriter writer = response.getWriter()) {
            writer.println(JsonUtil.obj2Json(obj));
            response.flushBuffer();
        } catch (IOException e) {
            log.error("响应json数据给前端失败", e);
        }
    }

    /**
     * 根据文件名获取文件后缀
     * @param fileName
     * @return
     */
    public static String getFileSuffix(String fileName) {
        return fileName.substring(fileName.lastIndexOf(".") + 1);
    }

    /**
     * 根据文件后缀，生成文件路径：年/月/日/uuid.suffix格式
     */
    public static String getFilePath(String fileName) {
        String suffix = getFileSuffix(fileName);
        return StrUtil.format("{}/{}/{}/{}.{}", DateUtil.thisYear(), DateUtil.thisMonth(), DateUtil.thisDayOfMonth(), IdUtil.randomUUID(), suffix);
    }
}
