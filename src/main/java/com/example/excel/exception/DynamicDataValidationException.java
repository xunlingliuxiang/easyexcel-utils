package com.example.excel.exception;

import lombok.Getter;

/**
 * 动态数据校验异常
 * 用于处理动态表头导入时的数据校验错误
 */
@Getter
public class DynamicDataValidationException extends ExcelException {

    /**
     * 字段名（实体类属性名）
     */
    private final String fieldName;

    /**
     * 表头名称（Excel中显示的列名）
     */
    private final String headerName;

    /**
     * 行索引（从0开始）
     */
    private final Integer rowIndex;

    /**
     * 错误值（导致校验失败的原始值）
     */
    private final String errorValue;

    /**
     * 构造函数：仅包含错误消息
     *
     * @param message 错误消息
     */
    public DynamicDataValidationException(String message) {
        super(message);
        this.fieldName = null;
        this.headerName = null;
        this.rowIndex = null;
        this.errorValue = null;
    }

    /**
     * 构造函数：包含错误消息和原因
     *
     * @param message 错误消息
     * @param cause   异常原因
     */
    public DynamicDataValidationException(String message, Throwable cause) {
        super(message, cause);
        this.fieldName = null;
        this.headerName = null;
        this.rowIndex = null;
        this.errorValue = null;
    }

    /**
     * 构造函数：包含完整的上下文信息
     *
     * @param fieldName  字段名
     * @param headerName 表头名称
     * @param rowIndex   行索引
     * @param errorValue 错误值
     * @param message    错误消息
     */
    public DynamicDataValidationException(String fieldName, String headerName,
                                           Integer rowIndex, String errorValue, String message) {
        super(message);
        this.fieldName = fieldName;
        this.headerName = headerName;
        this.rowIndex = rowIndex;
        this.errorValue = errorValue;
    }

    /**
     * 获取详细的错误信息
     *
     * @return 详细错误信息
     */
    @Override
    public String getDetailedMessage() {
        StringBuilder sb = new StringBuilder();
        
        if (rowIndex != null) {
            sb.append("第").append(rowIndex + 1).append("行");
        }
        
        if (fieldName != null) {
            sb.append("[").append(fieldName).append("]");
        }
        
        if (headerName != null && !headerName.equals(fieldName)) {
            sb.append("（").append(headerName).append("）");
        }
        
        sb.append("：").append(getMessage());
        
        if (errorValue != null) {
            sb.append("（错误值：").append(errorValue).append("）");
        }
        
        return sb.toString();
    }
}