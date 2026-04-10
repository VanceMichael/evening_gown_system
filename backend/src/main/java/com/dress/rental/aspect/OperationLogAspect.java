package com.dress.rental.aspect;

import com.dress.rental.annotation.OperationLog;
import com.dress.rental.interceptor.AuthInterceptor;
import com.dress.rental.mapper.OperationLogMapper;
import com.dress.rental.util.UserContext;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;

/**
 * 操作日志切面
 */
@Slf4j
@Aspect
@Component
public class OperationLogAspect {

    @Resource
    private OperationLogMapper operationLogMapper;

    @Resource
    private ObjectMapper objectMapper;

    @Resource
    private AuthInterceptor authInterceptor;

    @Around("@annotation(operationLog)")
    public Object around(ProceedingJoinPoint point, OperationLog operationLog) throws Throwable {
        long startTime = System.currentTimeMillis();
        
        com.dress.rental.entity.OperationLog logEntity = new com.dress.rental.entity.OperationLog();
        logEntity.setModule(operationLog.module());
        logEntity.setOperation(operationLog.operation());
        
        // 获取请求信息
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            logEntity.setMethod(request.getMethod() + " " + request.getRequestURI());
            logEntity.setIp(getClientIp(request));
            
            // 如果用户上下文为空，尝试从 token 解析（处理被排除路径的情况）
            if (UserContext.getUserId() == null) {
                authInterceptor.tryParseToken(request);
            }
        }

        // 获取方法参数
        try {
            MethodSignature signature = (MethodSignature) point.getSignature();
            String[] paramNames = signature.getParameterNames();
            Object[] args = point.getArgs();
            StringBuilder params = new StringBuilder();
            for (int i = 0; i < paramNames.length; i++) {
                if (args[i] != null && !args[i].getClass().getName().contains("Request")) {
                    params.append(paramNames[i]).append("=").append(objectMapper.writeValueAsString(args[i])).append("; ");
                }
            }
            String paramStr = params.toString();
            if (paramStr.length() > 2000) {
                paramStr = paramStr.substring(0, 2000);
            }
            logEntity.setParams(paramStr);
        } catch (Exception e) {
            log.warn("获取方法参数失败", e);
        }

        // 获取用户信息
        logEntity.setUserId(UserContext.getUserId());
        logEntity.setUsername(UserContext.getUsername());

        Object result = null;
        try {
            result = point.proceed();
            logEntity.setStatus(1);
        } catch (Exception e) {
            logEntity.setStatus(0);
            String errorMsg = e.getMessage();
            if (errorMsg != null && errorMsg.length() > 500) {
                errorMsg = errorMsg.substring(0, 500);
            }
            logEntity.setErrorMsg(errorMsg);
            throw e;
        } finally {
            long costTime = System.currentTimeMillis() - startTime;
            logEntity.setCostTime(costTime);
            logEntity.setCreateTime(LocalDateTime.now());

            // 异步保存日志
            try {
                operationLogMapper.insert(logEntity);
            } catch (Exception e) {
                log.error("保存操作日志失败", e);
            }
        }

        return result;
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多个代理时，第一个 IP 为真实 IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        // 处理 IPv6 本地回环地址，转换为 IPv4 格式
        if ("0:0:0:0:0:0:0:1".equals(ip) || "::1".equals(ip)) {
            ip = "127.0.0.1";
        }
        return ip;
    }
}
