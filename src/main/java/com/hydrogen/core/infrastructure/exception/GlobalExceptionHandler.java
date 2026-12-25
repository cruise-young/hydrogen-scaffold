package com.hydrogen.core.infrastructure.exception;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import com.hydrogen.core.infrastructure.api.ErrorCode;
import com.hydrogen.core.infrastructure.api.IError;
import com.hydrogen.core.infrastructure.api.R;
import com.hydrogen.core.infrastructure.monitoring.SystemMetrics;
import com.hydrogen.core.system.service.AuditService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final SystemMetrics systemMetrics;
    private final AuditService auditService;

    @ExceptionHandler(CommonException.class)
    public R<Void> handleBusiness(CommonException exception) {
        IError errorCode = exception.getErrorCode();
        return R.fail(errorCode.code(), exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public R<Map<String, String>> handleValidation(MethodArgumentNotValidException exception) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fieldError : exception.getBindingResult().getFieldErrors()) {
            errors.putIfAbsent(fieldError.getField(), fieldError.getDefaultMessage());
        }
        ErrorCode errorCode = ErrorCode.PARAM_INVALID;
        return R.fail(errorCode.code(), "请求参数校验失败", errors);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public R<Void> handleMissingParameter(MissingServletRequestParameterException exception) {
        return R.fail(ErrorCode.PARAM_INVALID.code(), "缺少请求参数：" + exception.getParameterName());
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, HttpMessageNotReadableException.class})
    public R<Void> handleMalformedRequest(Exception exception) {
        return R.fail(ErrorCode.PARAM_INVALID.code(), ErrorCode.PARAM_INVALID.message());
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public R<Void> handleConstraintViolation(ConstraintViolationException exception) {
        String message = exception.getConstraintViolations().stream()
                .findFirst()
                .map(violation -> violation.getMessage())
                .orElse(ErrorCode.PARAM_INVALID.message());
        return R.fail(ErrorCode.PARAM_INVALID.code(), message);
    }

    @ExceptionHandler(NotLoginException.class)
    public R<Void> handleNotLogin(NotLoginException exception) {
        ErrorCode errorCode = ErrorCode.UNAUTHORIZED;
        return R.fail(errorCode.code(), errorCode.message());
    }

    @ExceptionHandler({NotPermissionException.class, NotRoleException.class})
    public R<Void> handleForbidden(RuntimeException exception, HttpServletRequest request) {
        systemMetrics.recordPermissionDenial();
        auditService.recordSecurity(null, "权限校验失败", false, request);
        ErrorCode errorCode = ErrorCode.FORBIDDEN;
        return R.fail(errorCode.code(), errorCode.message());
    }

    @ExceptionHandler(Exception.class)
    public R<Void> handleUnknown(Exception exception) {
        log.error("Unhandled request exception", exception);
        ErrorCode errorCode = ErrorCode.INTERNAL_ERROR;
        return R.fail(errorCode.code(), errorCode.message());
    }
}
