package com.example.excel.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

/**
 * Excel 导入错误信息
 * 用于记录 Excel 导入过程中的错误详情
 *
 * @author ExcelUtils
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExcelError {

    /**
     * 行索引（从0开始）
     */
    private Integer rowIndex;

    /**
     * 列索引（从0开始）
     */
    private Integer columnIndex;

    /**
     * 字段名称
     */
    private String fieldName;

    /**
     * 错误的值
     */
    private String errorValue;

    /**
     * 错误信息
     */
    private String message;

    /**
     * 将错误信息转换为 Map
     *
     * @return 包含错误信息的 Map
     */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("rowIndex", rowIndex);
        map.put("columnIndex", columnIndex);
        map.put("fieldName", fieldName);
        map.put("errorValue", errorValue);
        map.put("message", message);
        return map;
    }
}