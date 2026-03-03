package com.example.excel.strategy;

import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.metadata.style.WriteFont;

/**
 * Excel 样式策略接口
 * 用于自定义 Excel 导出时的样式
 */
public interface ExcelStyleStrategy {

    /**
     * 应用样式到单元格
     *
     * @param rowIndex    行索引
     * @param columnIndex 列索引
     * @param value       单元格值
     * @return 单元格样式，返回 null 表示使用默认样式
     */
    WriteCellStyle applyStyle(int rowIndex, int columnIndex, Object value);

    /**
     * 获取字体样式
     *
     * @param rowIndex    行索引
     * @param columnIndex 列索引
     * @return 字体样式，返回 null 表示使用默认字体
     */
    default WriteFont getFontStyle(int rowIndex, int columnIndex) {
        return null;
    }

    /**
     * 是否应用样式
     *
     * @param rowIndex    行索引
     * @param columnIndex 列索引
     * @return true 表示应用自定义样式，false 表示使用默认样式
     */
    default boolean shouldApplyStyle(int rowIndex, int columnIndex) {
        return true;
    }
}