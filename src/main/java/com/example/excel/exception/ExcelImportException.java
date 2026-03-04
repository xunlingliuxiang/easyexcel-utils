package com.example.excel.exception;

import lombok.Getter;

/**
 * Excel 导入异常
 */
@Getter
public class ExcelImportException extends ExcelException {

    private final ImportType importType;
    private final ValidationErrorType validationErrorType;

    public ExcelImportException(ImportType importType,
                                ValidationErrorType validationErrorType,
                                String message) {
        super(message);
        this.importType = importType;
        this.validationErrorType = validationErrorType;
    }

    public ExcelImportException(ImportType importType, String message) {
        super(message);
        this.importType = importType;
        this.validationErrorType = null;
    }

    public ExcelImportException(Integer rowIndex, Integer columnIndex,
                                String fieldName, String errorValue,
                                ImportType importType,
                                ValidationErrorType validationErrorType,
                                String message) {
        super(rowIndex, columnIndex, fieldName, errorValue, message);
        this.importType = importType;
        this.validationErrorType = validationErrorType;
    }

    public ExcelImportException(ImportType importType, String message, Throwable cause) {
        super(message, cause);
        this.importType = importType;
        this.validationErrorType = null;
    }

    public enum ImportType {
        SINGLE_SHEET,      // 单 Sheet 导入
        MULTI_SHEET,       // 多 Sheet 导入
        SIMPLE,            // 简单导入
        DYNAMIC_HEADER     // 动态表头导入
    }

    public enum ValidationErrorType {
        REQUIRED,  // 必填校验
        FORMAT,    // 格式校验
        CUSTOM     // 自定义校验
    }
}