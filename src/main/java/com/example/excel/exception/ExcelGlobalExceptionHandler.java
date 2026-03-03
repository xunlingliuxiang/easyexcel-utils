package com.example.excel.exception;

import com.example.excel.model.Result;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.stream.Collectors;

/**
 * Excel 全局异常处理器
 */
@Slf4j
@RestControllerAdvice
@Hidden
public class ExcelGlobalExceptionHandler {

    /**
     * 处理 Excel 导入异常
     */
    @ExceptionHandler(ExcelImportException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleExcelImportException(ExcelImportException e, HttpServletRequest request) {
        log.error("Excel 导入异常: URI={}, Message={}", request.getRequestURI(), e.getMessage(), e);

        String message = e.getDetailedMessage();
        if (message == null || message.isEmpty()) {
            message = e.getMessage();
        }

        return Result.fail(ErrorCode.IMPORT_ERROR, message);
    }

    /**
     * 处理 Excel 导出异常
     */
    @ExceptionHandler(ExcelExportException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleExcelExportException(ExcelExportException e, HttpServletRequest request) {
        log.error("Excel 导出异常: URI={}, Message={}", request.getRequestURI(), e.getMessage(), e);

        String message = e.getMessage();
        if (e.getCause() != null) {
            message = message + ": " + e.getCause().getMessage();
        }

        return Result.fail(ErrorCode.EXPORT_ERROR, message);
    }

    /**
     * 处理 Excel 通用异常
     */
    @ExceptionHandler(ExcelException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleExcelException(ExcelException e, HttpServletRequest request) {
        log.error("Excel 异常: URI={}, Message={}", request.getRequestURI(), e.getMessage(), e);

        String message = e.getDetailedMessage();
        if (message == null || message.isEmpty()) {
            message = e.getMessage();
        }

        return Result.fail(ErrorCode.SYSTEM_ERROR, message);
    }

    /**
     * 处理参数校验异常（@Valid）
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleMethodArgumentNotValidException(MethodArgumentNotValidException e, HttpServletRequest request) {
        log.error("参数校验异常: URI={}", request.getRequestURI());

        String message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));

        return Result.fail(ErrorCode.PARAM_ERROR, message);
    }

    /**
     * 处理绑定异常
     */
    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleBindException(BindException e, HttpServletRequest request) {
        log.error("绑定异常: URI={}", request.getRequestURI());

        String message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));

        return Result.fail(ErrorCode.PARAM_ERROR, message);
    }

    /**
     * 处理参数类型不匹配异常
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException e, HttpServletRequest request) {
        log.error("参数类型不匹配: URI={}, Parameter={}, RequiredType={}",
                request.getRequestURI(),
                e.getName(),
                e.getRequiredType() != null ? e.getRequiredType().getSimpleName() : "unknown");

        String message = String.format("参数 '%s' 类型错误，期望类型: %s",
                e.getName(),
                e.getRequiredType() != null ? e.getRequiredType().getSimpleName() : "unknown");

        return Result.fail(ErrorCode.PARAM_ERROR, message);
    }

    /**
     * 处理非法参数异常
     */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleIllegalArgumentException(IllegalArgumentException e, HttpServletRequest request) {
        log.error("非法参数异常: URI={}, Message={}", request.getRequestURI(), e.getMessage());
        return Result.fail(ErrorCode.PARAM_ERROR, e.getMessage());
    }

    /**
     * 处理上传文件大小超限异常
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleMaxUploadSizeExceededException(MaxUploadSizeExceededException e, HttpServletRequest request) {
        log.error("上传文件大小超限: URI={}", request.getRequestURI());
        return Result.fail(ErrorCode.FILE_FORMAT_ERROR, "上传文件大小超过限制");
    }

    /**
     * 处理运行时异常
     */
    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleRuntimeException(RuntimeException e, HttpServletRequest request) {
        log.error("运行时异常: URI={}, Message={}", request.getRequestURI(), e.getMessage(), e);
        return Result.fail(ErrorCode.SYSTEM_ERROR, "系统错误: " + e.getMessage());
    }

    /**
     * 处理其他异常
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleException(Exception e, HttpServletRequest request) {
        log.error("系统异常: URI={}, Message={}", request.getRequestURI(), e.getMessage(), e);
        return Result.fail(ErrorCode.SYSTEM_ERROR, "系统错误，请联系管理员");
    }
}