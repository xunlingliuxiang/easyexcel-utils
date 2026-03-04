package com.example.excel.model;

import com.alibaba.excel.annotation.ExcelProperty;
import com.example.excel.annotation.DynamicHeaderMapping;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 设备目录 - 多层嵌套动态表头测试数据模型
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
public class EquipmentCatalog {

    /**
     * 设备ID
     */
    @ExcelProperty("设备ID")
    private String equipmentId;

    /**
     * 设备名称
     */
    @ExcelProperty("设备名称")
    private String equipmentName;

    /**
     * 设备类型
     */
    @ExcelProperty("设备类型")
    private String equipmentType;

    /**
     * 设备属性列表（第一级动态列）
     * <p>
     * 使用 @DynamicHeaderMapping 注解标记为动态列。
     * nameField 指定使用 attributeName 字段作为表头。
     * headerLevel = 2 表示生成二级表头。
     * </p>
     */
    @DynamicHeaderMapping(nameField = "attributeName", headerLevel = 2)
    private List<EquipmentAttribute> attributes;
}