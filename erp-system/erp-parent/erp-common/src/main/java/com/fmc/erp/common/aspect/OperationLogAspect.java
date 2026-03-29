package com.fmc.erp.common.aspect;

import com.fmc.erp.common.annotation.OperationLog;
import com.fmc.erp.common.util.SecurityUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Objects;

/**
 * 操作日志切面
 * <p>
 * 拦截带有@OperationLog注解的方法，记录操作日志。
 * 记录内容包括：操作模块、操作描述、请求参数、操作人、操作时间、执行耗时、操作结果等。
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Aspect
@Component
public class OperationLogAspect {

    /**
     * 定义切点：所有带有@OperationLog注解的方法
     */
    @Pointcut("@annotation(com.fmc.erp.common.annotation.OperationLog)")
    public void operationLogPointcut() {
    }

    /**
     * 环绕通知：记录操作日志
     *
     * @param joinPoint 连接点
     * @return 方法执行结果
     * @throws Throwable 异常
     */
    @Around("operationLogPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        // 获取方法签名
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        OperationLog operationLog = signature.getMethod().getAnnotation(OperationLog.class);

        // 获取请求信息
        HttpServletRequest request = getRequest();
        String requestURI = request != null ? request.getRequestURI() : "";
        String requestMethod = request != null ? request.getMethod() : "";

        // 获取当前用户信息
        Long userId = SecurityUtil.getCurrentUserId();
        String username = SecurityUtil.getCurrentUsername();

        // 记录开始时间
        long startTime = System.currentTimeMillis();
        LocalDateTime operationTime = LocalDateTime.now();

        // 获取请求参数
        String params = "";
        if (operationLog.logParams()) {
            Object[] args = joinPoint.getArgs();
            params = Arrays.toString(args);
            // 限制参数长度
            if (params.length() > 1000) {
                params = params.substring(0, 1000) + "...";
            }
        }

        // 执行目标方法
        Object result;
        boolean success = false;
        String errorMsg = null;
        try {
            result = joinPoint.proceed();
            success = true;
        } catch (Exception e) {
            success = false;
            errorMsg = e.getMessage();
            throw e;
        } finally {
            // 计算执行耗时
            long costTime = System.currentTimeMillis() - startTime;

            // 构建日志信息
            StringBuilder logBuilder = new StringBuilder();
            logBuilder.append("\n========== 操作日志 ==========\n");
            logBuilder.append("模块名称: ").append(operationLog.module()).append("\n");
            logBuilder.append("操作描述: ").append(operationLog.operation()).append("\n");
            logBuilder.append("请求URI: ").append(requestURI).append("\n");
            logBuilder.append("请求方法: ").append(requestMethod).append("\n");
            logBuilder.append("方法签名: ").append(signature.getDeclaringTypeName()).append(".").append(signature.getName()).append("\n");
            logBuilder.append("操作用户: ").append(username).append("(").append(userId).append(")").append("\n");
            logBuilder.append("操作时间: ").append(operationTime).append("\n");
            logBuilder.append("执行耗时: ").append(costTime).append("ms").append("\n");
            logBuilder.append("操作结果: ").append(success ? "成功" : "失败").append("\n");

            if (operationLog.logParams() && !params.isEmpty()) {
                logBuilder.append("请求参数: ").append(params).append("\n");
            }

            if (!success && errorMsg != null) {
                logBuilder.append("错误信息: ").append(errorMsg).append("\n");
            }

            logBuilder.append("==============================");

            // 打印日志
            if (success) {
                log.info(logBuilder.toString());
            } else {
                log.error(logBuilder.toString());
            }

            // TODO: 后续可接入数据库，将操作日志持久化到数据库
        }

        return result;
    }

    /**
     * 获取当前请求
     *
     * @return HttpServletRequest
     */
    private HttpServletRequest getRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return Objects.nonNull(attributes) ? attributes.getRequest() : null;
    }
}
