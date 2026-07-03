package com.example.zzwms.handler;

import com.example.zzwms.vo.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import javax.servlet.http.HttpServletRequest;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public R<Void> handleBusinessException(BusinessException e, HttpServletRequest request) {
        log.warn("业务异常 [{}] {} | URI: {}", e.getCode(), e.getMessage(), request.getRequestURI());
        return R.error(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public R<Void> handleValidation(MethodArgumentNotValidException e) {
        BindingResult binding = e.getBindingResult();
        FieldError fieldError = binding.getFieldError();
        String msg = (fieldError != null) ? fieldError.getDefaultMessage() : "参数校验失败";
        return R.error(400, msg);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public R<Void> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        log.warn("参数类型错误: {} 期望 {} 但传入值: {}", e.getName(), e.getRequiredType() != null ? e.getRequiredType().getSimpleName() : "?", e.getValue());
        return R.error(400, "参数格式错误: " + e.getName());
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public R<Void> handleMissingParam(MissingServletRequestParameterException e) {
        return R.error(400, "缺少必要参数: " + e.getParameterName());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public R<Void> handleHttpMessageNotReadable(HttpMessageNotReadableException e) {
        return R.error(400, "请求体格式错误");
    }

    @ExceptionHandler(AccessDeniedException.class)
    public R<Void> handleAccessDenied() {
        return R.forbidden();
    }

    @ExceptionHandler(Exception.class)
    public R<Void> handleException(Exception e, HttpServletRequest request) {
        log.error("系统异常 URI: {}", request.getRequestURI(), e);
        return R.error(500, "服务器内部错误");
    }
}
