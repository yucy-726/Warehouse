package com.coop.aspect;

import com.coop.pojo.OperationLog;
import com.coop.service.OperationLogService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;

/**
 * 操作日志 AOP 切面（改进版）
 * - 成功和失败都记录
 * - 提取 POJO 的 id/name 作为描述
 * - 支持 @PathVariable 参数提取
 */
@Aspect
@Component
public class OperationLogAspect {

    private static final Logger log = LoggerFactory.getLogger(OperationLogAspect.class);

    @Autowired
    private OperationLogService operationLogService;

    @Pointcut("execution(* com.coop.controller.*.*(..)) && " +
              "(@annotation(org.springframework.web.bind.annotation.PostMapping) || " +
              "@annotation(org.springframework.web.bind.annotation.PutMapping) || " +
              "@annotation(org.springframework.web.bind.annotation.DeleteMapping))")
    public void logPointcut() {}

    @Around("logPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        String module = getModule(joinPoint);
        String action = getAction(joinPoint);
        boolean success = true;
        String errorMsg = null;
        Object result = null;

        try {
            result = joinPoint.proceed();
        } catch (Throwable e) {
            success = false;
            errorMsg = e.getMessage();
            throw e;
        } finally {
            try {
                logOperation(joinPoint, module, action, success, errorMsg);
            } catch (Exception e) {
                log.warn("操作日志记录失败: {}", e.getMessage());
            }
        }
        return result;
    }

    private void logOperation(ProceedingJoinPoint joinPoint, String module, String action, boolean success, String errorMsg) {
        // 获取当前用户
        String memberName = "系统";
        Integer memberId = null;
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof Integer) {
            memberId = (Integer) auth.getPrincipal();
            memberName = "用户#" + memberId;
        }

        // 获取 IP
        String ip = "";
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null) {
            HttpServletRequest request = attrs.getRequest();
            ip = request.getHeader("X-Forwarded-For");
            if (ip == null || ip.isEmpty()) ip = request.getRemoteAddr();
        }

        // 提取目标描述
        String targetDesc = extractTargetDesc(joinPoint);
        Integer targetId = extractTargetId(joinPoint);

        String detail = success ? targetDesc : ("失败: " + errorMsg);

        OperationLog operationLog = new OperationLog();
        operationLog.setMemberId(memberId);
        operationLog.setMemberName(memberName);
        operationLog.setModule(module);
        operationLog.setAction(action + (success ? "" : "_FAIL"));
        operationLog.setTargetId(targetId);
        operationLog.setTargetDesc(targetDesc);
        operationLog.setDetail(detail);
        operationLog.setIp(ip);
        operationLogService.log(memberId, memberName, module, operationLog.getAction(), targetId, targetDesc, detail, ip);
    }

    private String getModule(ProceedingJoinPoint joinPoint) {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        return className.replace("Controller", "").toLowerCase();
    }

    private String getAction(ProceedingJoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        if (methodName.startsWith("insert") || methodName.startsWith("add") || methodName.startsWith("create")) return "INSERT";
        if (methodName.startsWith("update") || methodName.startsWith("edit") || methodName.startsWith("modify")) return "UPDATE";
        if (methodName.startsWith("delete") || methodName.startsWith("remove")) return "DELETE";
        if (methodName.startsWith("approve") || methodName.startsWith("confirm")) return "APPROVE";
        if (methodName.startsWith("cancel")) return "CANCEL";
        if (methodName.startsWith("login")) return "LOGIN";
        if (methodName.startsWith("logout")) return "LOGOUT";
        return "OTHER";
    }

    private String extractTargetDesc(ProceedingJoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        for (Object arg : args) {
            if (arg == null) continue;
            // 尝试提取 id 和 name/orderNo 等描述字段
            try {
                Method getId = arg.getClass().getMethod("getId");
                Object id = getId.invoke(arg);
                Method getName = null;
                try { getName = arg.getClass().getMethod("getName"); } catch (NoSuchMethodException e) {}
                if (getName == null) {
                    try { getName = arg.getClass().getMethod("getOrderNo"); } catch (NoSuchMethodException e) {}
                }
                if (getName == null) {
                    try { getName = arg.getClass().getMethod("getUsername"); } catch (NoSuchMethodException e) {}
                }
                String name = getName != null ? String.valueOf(getName.invoke(arg)) : "";
                return "id=" + id + (name.isEmpty() ? "" : ", name=" + name);
            } catch (Exception ignored) {}
        }
        return joinPoint.getSignature().getName();
    }

    private Integer extractTargetId(ProceedingJoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        for (Object arg : args) {
            if (arg instanceof Integer) return (Integer) arg;
            if (arg == null) continue;
            try {
                Method getId = arg.getClass().getMethod("getId");
                Object id = getId.invoke(arg);
                if (id instanceof Integer) return (Integer) id;
            } catch (Exception ignored) {}
        }
        return null;
    }
}
