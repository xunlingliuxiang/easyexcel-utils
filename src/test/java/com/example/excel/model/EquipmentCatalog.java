package com.example.excel.model;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ContentFontStyle;
import com.alibaba.excel.annotation.write.style.ContentStyle;
import com.alibaba.excel.annotation.write.style.HeadFontStyle;
import com.alibaba.excel.annotation.write.style.HeadStyle;
import com.alibaba.excel.enums.poi.FillPatternTypeEnum;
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
    @ExcelProperty(value={"设备ID","111"})
    private String equipmentId;

    /**
     * 设备名称
     */
    @HeadStyle(fillPatternType = FillPatternTypeEnum.SOLID_FOREGROUND, fillForegroundColor = 14)
    // 字符串的头字体设置成20
    @HeadFontStyle(fontHeightInPoints = 30)
    // 字符串的内容的背景设置成天蓝 IndexedColors.SKY_BLUE.getIndex()
    @ContentStyle(fillPatternType = FillPatternTypeEnum.SOLID_FOREGROUND, fillForegroundColor = 40)
    // 字符串的内容字体设置成20
    @ContentFontStyle(fontHeightInPoints = 30)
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
    @ExcelProperty("设备属性1")
    private List<EquipmentAttribute> attributes;
}