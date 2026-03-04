package com.example.excel.model;

import com.alibaba.excel.annotation.ExcelProperty;
import com.example.excel.annotation.DynamicHeaderMapping;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 设备属性详情 - 多层嵌套动态表头测试数据模型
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
public class EquipmentAttr {

    /**
     * 属性名称（第三级表头）
     * <p>
     * 这个字段用于生成第三级动态表头（如"111"、"222"）。
     * </p>
     */
    private String attributeName;


    /**
     * 属性值（第四级表头）
     */
    @ExcelProperty("数值1")
    private String attributeValue;

    /**
     * 单位（第四级表头）
     */
    @ExcelProperty("单位1")
    private String unit;


    @DynamicHeaderMapping(nameField = "attrName",headerLevel = 4)
    @ExcelProperty("设备第三属性")
    private List<EquipmentThirdAttr> attrs;
}