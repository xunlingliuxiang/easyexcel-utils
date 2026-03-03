package com.example.excel.strategy;

/**
 * Excel 校验级别枚举
 */
public enum ValidationLevel {
    /**
     * 基础校验（仅校验必填字段）
     */
    BASIC,

    /**
     * 严格校验（校验所有字段）
     */
    STRICT,

    /**
     * 自定义校验（使用自定义校验器）
     */
    CUSTOM
}