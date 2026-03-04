package com.example.excel.model;

import com.alibaba.excel.annotation.ExcelProperty;
import com.example.excel.annotation.DynamicHeaderMapping;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 设备属性 - 多层嵌套动态表头测试数据模型
 * <p>
 * 演示如何使用嵌套的 @DynamicHeaderMapping 注解实现多层动态表头。
 * </p>
 *
 * @author easyexcel-utils
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EquipmentAttribute {

    /**
     * 属性名称（第一级表头）
     * <p>
     * 这个字段用于生成第一级动态表头（如"功率"、"转速"）。
     * </p>
     */
    private String attributeName;

    /**
     * 属性值（第二级表头 - 固定列）
     */
    @ExcelProperty("数值")
    private String attributeValue;

    /**
     * 单位（第二级表头 - 固定列）
     */
    @ExcelProperty("单位")
    private String unit;

    /**
     * 属性详情列表（第二级动态列）
     * <p>
     * 使用 @DynamicHeaderMapping 注解标记为嵌套的动态列。
     * nameField 指定使用 attributeName 字段作为表头。
     * headerLevel = 3 表示生成三级表头。
     * </p>
     */
    @DynamicHeaderMapping(nameField = "attributeName", headerLevel = 3)
    @ExcelProperty("设备属性2")
    private List<EquipmentAttr> attrs;
}