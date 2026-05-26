package com.nuaa.uav.fpm.aspect;

import com.nuaa.uav.fpm.annotation.OperationLogRecord;
import com.nuaa.uav.fpm.common.Result;
import com.nuaa.uav.fpm.dto.LoginResponse;
import com.nuaa.uav.fpm.entity.OperationLog;
import com.nuaa.uav.fpm.entity.User;
import com.nuaa.uav.fpm.mapper.UserMapper;
import com.nuaa.uav.fpm.security.AuthenticatedUser;
import com.nuaa.uav.fpm.mapper.OperationLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.ParameterNameDiscoverer;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Aspect
@Component
public class OperationLogAspect {

    private final OperationLogMapper operationLogMapper;
    private final UserMapper userMapper;
    private final ParameterNameDiscoverer parameterNameDiscoverer = new DefaultParameterNameDiscoverer();

    public OperationLogAspect(OperationLogMapper operationLogMapper, UserMapper userMapper) {
        this.operationLogMapper = operationLogMapper;
        this.userMapper = userMapper;
    }

    @Around("@annotation(operationLogRecord)")
    public Object around(ProceedingJoinPoint joinPoint, OperationLogRecord operationLogRecord) throws Throwable {
        long startTime = System.currentTimeMillis();
        HttpServletRequest request = getCurrentRequest();
        Object result = null;
        String status = "SUCCESS";
        Long userId = extractUserId(joinPoint.getArgs(), null);

        try {
            result = joinPoint.proceed();
            userId = extractUserId(joinPoint.getArgs(), result);
            if (result instanceof Result<?> response && (response.getCode() == null || response.getCode() != 200)) {
                status = "FAIL";
            }
            return result;
        } catch (Throwable throwable) {
            status = "FAIL";
            throw throwable;
        } finally {
            writeLog(joinPoint, operationLogRecord, request, userId, status, startTime);
        }
    }

    private void writeLog(ProceedingJoinPoint joinPoint,
                          OperationLogRecord operationLogRecord,
                          HttpServletRequest request,
                          Long userId,
                          String status,
                          long startTime) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        String methodName = operationLogRecord.method();
        if (methodName == null || methodName.isBlank()) {
            methodName = method.getDeclaringClass().getName() + "." + method.getName();
        }
        String params = operationLogRecord.logArgs() ? buildParams(joinPoint) : "{}";
        String ip = resolveClientIp(request);
        OperationLog operationLog = new OperationLog();
        operationLog.setUserId(userId);
        operationLog.setOperation(operationLogRecord.operation());
        operationLog.setMethod(methodName);
        operationLog.setParams(params);
        operationLog.setIp(ip);
        operationLog.setResult(status);
        operationLog.setDurationMs((int) Math.max(0, System.currentTimeMillis() - startTime));
        // 使用东八区时间（Asia/Shanghai）记录操作时间
        operationLog.setCreateTime(LocalDateTime.now(ZoneId.of("Asia/Shanghai")));
        operationLogMapper.insert(operationLog);
    }

    private String buildParams(ProceedingJoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        String[] parameterNames = method == null ? null : parameterNameDiscoverer.getParameterNames(method);
        Object[] args = joinPoint.getArgs();
        if (parameterNames == null || parameterNames.length == 0 || args == null || args.length == 0) {
            return "{}";
        }
        Map<String, Object> params = new LinkedHashMap<>();
        for (int i = 0; i < Math.min(parameterNames.length, args.length); i++) {
            Object arg = args[i];
            if (arg instanceof HttpServletRequest || arg instanceof org.springframework.security.core.Authentication) {
                continue;
            }
            params.put(parameterNames[i], arg == null ? null : String.valueOf(arg));
        }
        return params.isEmpty() ? "{}" : params.toString();
    }

    private Long extractUserId(Object[] args, Object result) {
        if (result instanceof LoginResponse loginResponse) {
            return loginResponse.getUserId();
        }
        if (result instanceof Result<?> response && response.getData() instanceof LoginResponse loginResponse) {
            return loginResponse.getUserId();
        }
        if (args != null) {
            for (Object arg : args) {
                if (arg instanceof org.springframework.security.core.Authentication authentication) {
                    Object principal = authentication.getPrincipal();
                    if (principal instanceof User user) {
                        return user.getUserId();
                    }
                    if (principal instanceof AuthenticatedUser au) {
                        return au.getUserId();
                    }
                    if (principal instanceof String username) {
                        if (userMapper != null) {
                            User u = userMapper.findByUsername(username);
                            if (u != null) return u.getUserId();
                        }
                    }
                }
                // 支持 @AuthenticationPrincipal 直接注入 principal
                if (arg instanceof User userArg) {
                    return userArg.getUserId();
                }
                if (arg instanceof AuthenticatedUser auArg) {
                    return auArg.getUserId();
                }
                if (arg instanceof String usernameArg) {
                    if (userMapper != null) {
                        User u = userMapper.findByUsername(usernameArg);
                        if (u != null) return u.getUserId();
                    }
                }
            }
        }
        return null;
    }

    private HttpServletRequest getCurrentRequest() {
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        if (attributes instanceof ServletRequestAttributes servletRequestAttributes) {
            return servletRequestAttributes.getRequest();
        }
        return null;
    }

    private String resolveClientIp(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        String forwardedFor = firstNonBlank(request.getHeader("X-Forwarded-For"));
        if (forwardedFor != null) {
            String firstForwardedIp = forwardedFor.split(",")[0].trim();
            String normalizedForwardedIp = normalizeLoopback(firstForwardedIp);
            if (normalizedForwardedIp != null) {
                return normalizedForwardedIp;
            }
        }

        String realIp = firstNonBlank(request.getHeader("X-Real-IP"));
        if (realIp != null) {
            String normalizedRealIp = normalizeLoopback(realIp);
            if (normalizedRealIp != null) {
                return normalizedRealIp;
            }
        }

        String forwarded = firstNonBlank(request.getHeader("Forwarded"));
        if (forwarded != null) {
            String forwardedIp = extractForwardedIp(forwarded);
            if (forwardedIp != null) {
                String normalizedForwardedIp = normalizeLoopback(forwardedIp);
                if (normalizedForwardedIp != null) {
                    return normalizedForwardedIp;
                }
            }
        }

        return normalizeLoopback(request.getRemoteAddr());
    }

    private String firstNonBlank(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private String extractForwardedIp(String forwardedHeader) {
        String[] parts = forwardedHeader.split(";");
        for (String part : parts) {
            String trimmed = part.trim();
            if (trimmed.regionMatches(true, 0, "for=", 0, 4)) {
                String ip = trimmed.substring(4).trim();
                if (ip.startsWith("\"") && ip.endsWith("\"") && ip.length() > 1) {
                    ip = ip.substring(1, ip.length() - 1);
                }
                if (ip.startsWith("[") && ip.contains("]")) {
                    ip = ip.substring(1, ip.indexOf(']'));
                }
                return ip;
            }
        }
        return null;
    }

    private String normalizeLoopback(String ip) {
        if (ip == null || ip.isBlank()) {
            return null;
        }
        String normalized = ip.trim();
        if ("0:0:0:0:0:0:0:1".equals(normalized) || "::1".equals(normalized) || "localhost".equalsIgnoreCase(normalized)) {
            return "127.0.0.1";
        }
        return normalized;
    }
}
