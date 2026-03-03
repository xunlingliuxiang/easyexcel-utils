package com.example.excel.strategy;

import com.example.excel.model.ValidationResult;

/**
 * Excel 数据校验策略接口
 * 用于自定义数据校验逻辑
 *
 * @param <T> 数据类型
 */
public interface ExcelValidationStrategy<T> {

    /**
     * 校验单个数据对象
     *
     * @param data    待校验的数据
     * @param rowIndex 行索引
     * @return 校验结果
     */
    ValidationResult validate(T data, int rowIndex);

    /**
     * 校验单个字段值
     *
     * @param value     字段值
     * @param fieldName 字段名称
     * @param rowIndex  行索引
     * @return 校验结果
     */
    default ValidationResult validateField(Object value, String fieldName, int rowIndex) {
        return ValidationResult.success();
    }

    /**
     * 是否启用校验
     *
     * @return true 表示启用校验，false 表示跳过校验
     */
    default boolean isEnabled() {
        return true;
    }
}