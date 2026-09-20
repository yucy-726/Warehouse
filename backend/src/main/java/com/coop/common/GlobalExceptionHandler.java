package com.coop.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * 全局异常处理器：统一将各类异常转换为 Result<T>，向前端返回友好提示。
 * 无论何种异常都不会把原始的堆栈抛给前端，避免泄露细节。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** 业务异常：直接返回其中的提示信息 */
    @ExceptionHandler(BizException.class)
    public Result<Void> handleBizException(BizException e) {
        return Result.error(e.getMessage());
    }

    /** Bean 校验失败(@Valid + @NotBlank/@NotNull/@DecimalMin 等)，拼接第一个字段错误提示 */
    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public Result<Void> handleValidException(BindException e) {
        FieldError error = e.getBindingResult().getFieldError();
        String msg = (error != null && error.getDefaultMessage() != null)
                ? error.getDefaultMessage() : "请求参数校验失败";
        return Result.error(400, msg);
    }

    /** 请求体缺失或 JSON 无法解析 */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<Void> handleNotReadable(HttpMessageNotReadableException e) {
        String msg = e.getMessage();
        if (msg != null && msg.contains("Cannot deserialize")) {
            return Result.error(400, "请求体类型不正确，请检查参数格式");
        }
        return Result.error(400, "请求体缺失或格式错误");
    }

    /** 缺少必需请求参数 */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public Result<Void> handleMissingParam(MissingServletRequestParameterException e) {
        return Result.error(400, "缺少必要参数: " + e.getParameterName());
    }

    /** 路径/参数类型不匹配（如传了非数字的 id） */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public Result<Void> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        return Result.error(400, "参数 " + e.getName() + " 类型不正确");
    }

    /** 数据库约束冲突：外键引用、唯一键冲突、非空约束等 */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public Result<Void> handleDataIntegrity(DataIntegrityViolationException e) {
        log.warn("数据约束冲突: {}", e.getMessage());
        String raw = e.getMessage() == null ? "" : e.getMessage();
        if (raw.contains("Duplicate entry")) {
            return Result.error("数据已存在，请勿重复提交");
        }
        return Result.error("该记录被其他数据引用或违反约束，无法执行该操作");
    }

    /** 兜底：所有未捕获异常 */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        log.error("系统异常", e);
        return Result.error("系统繁忙，请稍后重试");
    }
}