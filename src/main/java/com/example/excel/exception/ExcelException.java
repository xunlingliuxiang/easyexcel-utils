package com.example.excel.exception;

import lombok.Getter;

/**
 * Excel 异常基类
 */
@Getter
public class ExcelException extends RuntimeException {

    private final Integer rowIndex;
    private final Integer columnIndex;
    private final String fieldName;
    private final String errorValue;

    public ExcelException(String message) {
        super(message);
        this.rowIndex = null;
        this.columnIndex = null;
        this.fieldName = null;
        this.errorValue = null;
    }

    public ExcelException(String message, Throwable cause) {
        super(message, cause);
        this.rowIndex = null;
        this.columnIndex = null;
        this.fieldName = null;
        this.errorValue = null;
    }

    public ExcelException(Integer rowIndex, Integer columnIndex,
                          String fieldName, String errorValue, String message) {
        super(message);
        this.rowIndex = rowIndex;
        this.columnIndex = columnIndex;
        this.fieldName = fieldName;
        this.errorValue = errorValue;
    }

    /**
     * 获取详细的错误信息
     */
    public String getDetailedMessage() {
        StringBuilder sb = new StringBuilder();
        if (rowIndex != null) {
            sb.append("第").append(rowIndex).append("行");
        }
        if (columnIndex != null) {
            sb.append("第").append(columnIndex).append("列");
        }
        if (fieldName != null) {
            sb.append("[").append(fieldName).append("]");
        }
        sb.append("：").append(getMessage());
        if (errorValue != null) {
            sb.append("（错误值：").append(errorValue).append("）");
        }
        return sb.toString();
    }
}