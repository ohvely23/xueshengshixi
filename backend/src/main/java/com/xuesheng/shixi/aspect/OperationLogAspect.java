package com.xuesheng.shixi.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.xuesheng.shixi.annotation.OperationLog;
import com.xuesheng.shixi.entity.User;
import com.xuesheng.shixi.mapper.UserMapper;
import com.xuesheng.shixi.service.OperationLogService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.time.LocalDateTime;

/**
 * 操作日志切面
 */
@Aspect
@Component
public class OperationLogAspect {
    
    private static final Logger log = LoggerFactory.getLogger(OperationLogAspect.class);
    
    @Autowired
    private OperationLogService operationLogService;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Pointcut("@annotation(com.xuesheng.shixi.annotation.OperationLog)")
    public void operationLogPointcut() {
    }
    
    @Around("operationLogPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        com.xuesheng.shixi.entity.OperationLog operationLog = new com.xuesheng.shixi.entity.OperationLog();
        
        // 获取请求信息
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes != null ? attributes.getRequest() : null;
        
        // 获取注解信息
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        OperationLog annotation = method.getAnnotation(OperationLog.class);
        
        if (annotation != null) {
            operationLog.setModule(annotation.module());
            operationLog.setOperationType(annotation.operationType());
            operationLog.setDescription(annotation.description());
        }
        
        // 获取方法信息
        String className = joinPoint.getTarget().getClass().getName();
        String methodName = signature.getName();
        operationLog.setMethod(className + "." + methodName);
        
        // 获取请求参数
        try {
            Object[] args = joinPoint.getArgs();
            if (args != null && args.length > 0) {
                // 过滤掉 HttpServletRequest 等不需要序列化的参数
                StringBuilder params = new StringBuilder();
                for (Object arg : args) {
                    if (arg != null && !(arg instanceof HttpServletRequest)) {
                        if (params.length() > 0) {
                            params.append(", ");
                        }
                        params.append(objectMapper.writeValueAsString(arg));
                    }
                }
                operationLog.setParams(params.toString());
            }
        } catch (Exception e) {
            log.warn("记录操作参数失败", e);
        }
        
        // 获取IP地址
        if (request != null) {
            operationLog.setIpAddress(getIpAddress(request));
            
            // 获取操作人信息
            Long userId = (Long) request.getAttribute("userId");
            log.info("OperationLog - 从request获取userId: {}", userId);
            if (userId != null) {
                operationLog.setOperatorId(userId);
                User user = userMapper.selectById(userId);
                if (user != null) {
                    operationLog.setOperatorName(user.getRealName());
                    log.info("OperationLog - 设置操作人: {} (ID: {})", user.getRealName(), userId);
                }
            } else {
                log.warn("OperationLog - 无法获取userId，操作人信息将为空");
            }
        }
        
        // 执行方法
        Object result = null;
        try {
            result = joinPoint.proceed();
            operationLog.setStatus(1); // 成功
            
            // 对于登录操作，如果之前没有获取到操作人信息，从返回结果中获取
            if (operationLog.getOperatorId() == null && "登录".equals(operationLog.getOperationType())) {
                try {
                    // 从Result中提取LoginResponse
                    if (result != null) {
                        java.lang.reflect.Method getDataMethod = result.getClass().getMethod("getData");
                        Object data = getDataMethod.invoke(result);
                        if (data != null) {
                            // 从LoginResponse中获取userId和realName
                            java.lang.reflect.Method getUserIdMethod = data.getClass().getMethod("getUserId");
                            java.lang.reflect.Method getRealNameMethod = data.getClass().getMethod("getRealName");
                            Long userId = (Long) getUserIdMethod.invoke(data);
                            String realName = (String) getRealNameMethod.invoke(data);
                            operationLog.setOperatorId(userId);
                            operationLog.setOperatorName(realName);
                            log.info("OperationLog - 从登录响应获取操作人: {} (ID: {})", realName, userId);
                        }
                    }
                } catch (Exception e) {
                    log.warn("从登录响应中获取用户信息失败", e);
                }
            }
        } catch (Exception e) {
            operationLog.setStatus(0); // 失败
            operationLog.setErrorMsg(e.getMessage());
            throw e;
        } finally {
            // 异步记录日志
            try {
                operationLog.setCreateTime(LocalDateTime.now());
                log.info("OperationLog - 准备记录日志: module={}, type={}, desc={}, operator={}", 
                    operationLog.getModule(), operationLog.getOperationType(), 
                    operationLog.getDescription(), operationLog.getOperatorName());
                operationLogService.recordLog(operationLog);
                log.info("OperationLog - 日志记录成功");
            } catch (Exception e) {
                log.error("记录操作日志失败", e);
            }
        }
        
        return result;
    }
    
    /**
     * 获取真实IP地址
     */
    private String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}

