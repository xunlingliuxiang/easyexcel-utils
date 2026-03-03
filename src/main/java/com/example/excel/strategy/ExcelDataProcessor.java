package com.example.excel.strategy;

import java.util.List;

/**
 * Excel 数据处理策略接口
 * 用于在导出前或导入后处理数据
 *
 * @param <T> 数据类型
 */
public interface ExcelDataProcessor<T> {

    /**
     * 导出前处理数据
     * 可以用于数据转换、过滤、排序等操作
     *
     * @param dataList 原始数据列表
     * @return 处理后的数据列表
     */
    List<T> processBeforeExport(List<T> dataList);

    /**
     * 导入后处理数据
     * 可以用于数据验证、转换、补充等操作
     *
     * @param dataList 导入的数据列表
     * @return 处理后的数据列表
     */
    List<T> processAfterImport(List<T> dataList);

    /**
     * 是否启用数据处理
     *
     * @return true 表示启用数据处理，false 表示跳过处理
     */
    default boolean isEnabled() {
        return true;
    }
}