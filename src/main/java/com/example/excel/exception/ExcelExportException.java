package com.example.excel.exception;

import lombok.Getter;

/**
 * Excel 导出异常
 */
@Getter
public class ExcelExportException extends ExcelException {

    private final ExportType exportType;

    public ExcelExportException(ExportType exportType, String message) {
        super(message);
        this.exportType = exportType;
    }

    public ExcelExportException(ExportType exportType, String message, Throwable cause) {
        super(message, cause);
        this.exportType = exportType;
    }

    public enum ExportType {
        SIMPLE,      // 简单导出
        TEMPLATE,    // 模板导出
        MULTI_SHEET  // 多 Sheet 导出
    }
}