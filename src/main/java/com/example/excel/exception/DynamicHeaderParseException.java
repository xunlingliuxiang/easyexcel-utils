package com.example.excel.exception;

import lombok.Getter;

/**
 * 动态表头解析异常
 * 用于处理动态表头映射过程中出现的解析错误
 */
@Getter
public class DynamicHeaderParseException extends ExcelException {

    /**
     * 表头名称（中文或默认名称）
     */
    private final String headerName;

    /**
     * 表头别名（用于映射的字段名）
     */
    private final String headerAlias;

    /**
     * 列索引（从0开始）
     */
    private final Integer columnIndex;

    /**
     * 构造函数：仅包含错误消息
     *
     * @param message 错误消息
     */
    public DynamicHeaderParseException(String message) {
        super(message);
        this.headerName = null;
        this.headerAlias = null;
        this.columnIndex = null;
    }

    /**
     * 构造函数：包含错误消息和原因
     *
     * @param message 错误消息
     * @param cause   异常原因
     */
    public DynamicHeaderParseException(String message, Throwable cause) {
        super(message, cause);
        this.headerName = null;
        this.headerAlias = null;
        this.columnIndex = null;
    }

    /**
     * 构造函数：包含完整的上下文信息
     *
     * @param headerName  表头名称
     * @param headerAlias 表头别名
     * @param columnIndex 列索引
     * @param message     错误消息
     */
    public DynamicHeaderParseException(String headerName, String headerAlias,
                                       Integer columnIndex, String message) {
        super(message);
        this.headerName = headerName;
        this.headerAlias = headerAlias;
        this.columnIndex = columnIndex;
    }

    /**
     * 获取详细的错误信息
     *
     * @return 详细错误信息
     */
    @Override
    public String getDetailedMessage() {
        StringBuilder sb = new StringBuilder();
        
        if (columnIndex != null) {
            sb.append("第").append(columnIndex + 1).append("列");
        }
        
        if (headerName != null) {
            sb.append("[").append(headerName).append("]");
        }
        
        if (headerAlias != null && !headerAlias.equals(headerName)) {
            sb.append("（").append(headerAlias).append("）");
        }
        
        sb.append("：").append(getMessage());
        
        return sb.toString();
    }
}