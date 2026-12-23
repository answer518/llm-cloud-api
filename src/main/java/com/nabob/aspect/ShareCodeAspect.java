package com.nabob.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.nabob.anotation.ShareCodeCheck;
import com.nabob.enums.BizCodeEnum;
import com.nabob.exception.BizException;
import com.nabob.utils.JwtUtil;

import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@Aspect 
@Component
@Slf4j
public class ShareCodeAspect {

    private static final ThreadLocal<Long> threadLocal = new ThreadLocal<>();

    /**
     * 当前线程设置分享id
     * @param shareId
     */
    public static void setShareId(Long shareId) {
        threadLocal.set(shareId);
    }

    /**
     * 当前线程获取分享id
     * @return
     */
    public static Long getShareId() {
        return threadLocal.get();
    }

    /**
     * 定义@Pointcut注解表达式
     * @param shareCodeCheck
     */
    @Pointcut("@annotation(shareCodeCheck)")
    public void pointCutShareCodeCheck(ShareCodeCheck shareCodeCheck) {
        
    }

    /**
     * 配置环绕通知
     */
    @Around("pointCutShareCodeCheck(shareCodeCheck)")
    public Object aroundShareCodeCheck(ProceedingJoinPoint joinPoint, ShareCodeCheck shareCodeCheck) throws Throwable {
        HttpServletRequest request = ((ServletRequestAttributes) (RequestContextHolder.getRequestAttributes())).getRequest();
        String shareToken = request.getHeader("share-token");
        if (StringUtils.isBlank(shareToken)) {
            log.error("分享token为空");
            throw new BizException(BizCodeEnum.SHARE_CODE_INVALID);
        }

        Claims claims = JwtUtil.checkShareJWT(shareToken);
        if (claims == null) {
            log.error("分享token解析失败");
            throw new BizException(BizCodeEnum.SHARE_CODE_INVALID);
        }
        Long shareId = Long.valueOf(claims.get(JwtUtil.CLAIM_SHARE_KEY) + "");
        setShareId(shareId);

        log.info("环绕通知执行前, 分享id: {}", shareId);
        Object obj = joinPoint.proceed();
        log.info("环绕通知执行后, 分享id: {}", shareId);
        return obj;
    }
}
