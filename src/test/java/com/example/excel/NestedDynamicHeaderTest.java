package com.example.excel;

import com.alibaba.excel.EasyExcel;
import com.example.excel.config.ExcelExportConfig;
import com.example.excel.model.EquipmentAttr;
import com.example.excel.model.EquipmentAttribute;
import com.example.excel.model.EquipmentCatalog;
import com.example.excel.model.EquipmentThirdAttr;
import org.apache.commons.compress.utils.Lists;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 多层嵌套动态表头测试类
 * <p>
 * 测试多层嵌套的动态表头功能，包括三级/四级表头结构。
 * </p>
 *
 * @author easyexcel-utils
 * @since 1.0.0
 */
@DisplayName("多层嵌套动态表头测试")
class NestedDynamicHeaderTest {

    /**
     * Excel 导出器
     */
    private final ExcelExporter exporter = new ExcelExporter();

    /**
     * 测试导出多层嵌套动态表头 - 基本场景
     */
    @Test
    @DisplayName("测试导出多层嵌套动态表头 - 基本场景")
    void testExportNestedDynamicHeaders_Basic() throws Exception {
        // 1. 创建测试数据
        List<EquipmentCatalog> data = createTestData();

        // 2. 导出
        ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName("test-nested-dynamic-headers-v7.xlsx")
                .sheetName("Sheet1")
                .build();

        exporter.exportWithDynamicHeaders(data, EquipmentCatalog.class, config);

        // 3. 验证文件存在
        File file = new File("test-nested-dynamic-headers-v5.xlsx");
        assertTrue(file.exists(), "导出文件应该存在");

        // 4. 清理
//        file.delete();
    }

    /**
     * 测试导出多层嵌套动态表头 - 空嵌套列表
     */
    @Test
    @DisplayName("测试导出多层嵌套动态表头 - 空嵌套列表")
    void testExportNestedDynamicHeaders_EmptyNestedList() throws Exception {
        List<EquipmentCatalog> data = new ArrayList<>();
        EquipmentCatalog catalog = EquipmentCatalog.builder()
                .equipmentId("EQ001")
                .equipmentName("测试设备")
                .equipmentType("测试类型")
                .attributes(new ArrayList<>())
                .build();
        data.add(catalog);

        ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName("test-empty-nested.xlsx")
                .sheetName("Sheet1")
                .build();

        exporter.exportWithDynamicHeaders(data, EquipmentCatalog.class, config);

        File file = new File("test-empty-nested.xlsx");
        assertTrue(file.exists(), "导出文件应该存在");

        // 清理
//        file.delete();
    }

    /**
     * 测试导出多层嵌套动态表头 - 变量嵌套列数
     */
    @Test
    @DisplayName("测试导出多层嵌套动态表头 - 变量嵌套列数")
    void testExportNestedDynamicHeaders_VariableNestedColumns() throws Exception {
        List<EquipmentCatalog> data = new ArrayList<>();

        // 设备1：功率有2个嵌套属性，转速有1个嵌套属性
        List<EquipmentAttribute> attrs1 = new ArrayList<>();
        attrs1.add(EquipmentAttribute.builder()
                .attributeName("功率")
                .attributeValue("100W")
                .unit("瓦特")
                .attrs(Arrays.asList(
                        EquipmentAttr.builder()
                                .attributeName("111")
                                .attributeValue("200W")
                                .unit("瓦特")
                                .build(),
                        EquipmentAttr.builder()
                                .attributeName("222")
                                .attributeValue("300W")
                                .unit("瓦特")
                                .build()
                ))
                .build());

        attrs1.add(EquipmentAttribute.builder()
                .attributeName("转速")
                .attributeValue("1200rpm")
                .unit("转/分钟")
                .attrs(Arrays.asList(
                        EquipmentAttr.builder()
                                .attributeName("111")
                                .attributeValue("1300rpm")
                                .unit("转/分钟")
                                .build()
                ))
                .build());

        data.add(EquipmentCatalog.builder()
                .equipmentId("EQ001")
                .equipmentName("电风扇")
                .equipmentType("家用电器")
                .attributes(attrs1)
                .build());

        ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName("test-variable-nested.xlsx")
                .sheetName("设备清单")
                .build();

        exporter.exportWithDynamicHeaders(data, EquipmentCatalog.class, config);

        File file = new File("test-variable-nested.xlsx");
        assertTrue(file.exists(), "导出文件应该存在");

        // 清理
//        file.delete();
    }

    /**
     * 测试导出多层嵌套动态表头 - 多个设备
     */
    @Test
    @DisplayName("测试导出多层嵌套动态表头 - 多个设备")
    void testExportNestedDynamicHeaders_MultipleEquipment() throws Exception {
        List<EquipmentCatalog> data = new ArrayList<>();

        // 设备1
        List<EquipmentAttribute> attrs1 = new ArrayList<>();
        attrs1.add(EquipmentAttribute.builder()
                .attributeName("功率")
                .attributeValue("100W")
                .unit("瓦特")
                .attrs(Arrays.asList(
                        EquipmentAttr.builder()
                                .attributeName("111")
                                .attributeValue("200W")
                                .unit("瓦特")
                                .build(),
                        EquipmentAttr.builder()
                                .attributeName("222")
                                .attributeValue("300W")
                                .unit("瓦特")
                                .build()
                ))
                .build());

        data.add(EquipmentCatalog.builder()
                .equipmentId("EQ001")
                .equipmentName("电风扇")
                .equipmentType("家用电器")
                .attributes(attrs1)
                .build());

        // 设备2
        List<EquipmentAttribute> attrs2 = new ArrayList<>();
        attrs2.add(EquipmentAttribute.builder()
                .attributeName("功率")
                .attributeValue("150W")
                .unit("瓦特")
                .attrs(Arrays.asList(
                        EquipmentAttr.builder()
                                .attributeName("111")
                                .attributeValue("250W")
                                .unit("瓦特")
                                .build()
                ))
                .build());

        data.add(EquipmentCatalog.builder()
                .equipmentId("EQ002")
                .equipmentName("空调")
                .equipmentType("家用电器")
                .attributes(attrs2)
                .build());

        ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName("test-multiple-equipment.xlsx")
                .sheetName("设备清单")
                .build();

        exporter.exportWithDynamicHeaders(data, EquipmentCatalog.class, config);

        File file = new File("test-multiple-equipment.xlsx");
        assertTrue(file.exists(), "导出文件应该存在");

        // 读取并打印 Excel 内容
        List<Map<Integer, String>> excelData = EasyExcel.read(file)
                .sheet(0)
                .doReadSync();

        System.out.println("\n\n=== Excel 文件内容 ===");
        System.out.println("共 " + excelData.size() + " 行数据（包含表头）");

        for (int i = 0; i < excelData.size(); i++) {
            Map<Integer, String> row = excelData.get(i);
            System.out.println("\n=== 第 " + (i + 1) + " 行 ===");
            for (Map.Entry<Integer, String> entry : row.entrySet()) {
                System.out.println("列 " + entry.getKey() + ": " + entry.getValue());
            }
        }

        // 清理
//        file.delete();
    }

    /**
     * 测试导出多层嵌套动态表头 - null 嵌套列表
     */
    @Test
    @DisplayName("测试导出多层嵌套动态表头 - null 嵌套列表")
    void testExportNestedDynamicHeaders_NullNestedList() throws Exception {
        List<EquipmentCatalog> data = new ArrayList<>();
        EquipmentCatalog catalog = EquipmentCatalog.builder()
                .equipmentId("EQ001")
                .equipmentName("测试设备")
                .equipmentType("测试类型")
                .attributes(null)
                .build();
        data.add(catalog);

        ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName("test-null-nested.xlsx")
                .sheetName("Sheet1")
                .build();

        exporter.exportWithDynamicHeaders(data, EquipmentCatalog.class, config);

        File file = new File("test-null-nested.xlsx");
        assertTrue(file.exists(), "导出文件应该存在");

        // 清理
//        file.delete();
    }

    /**
     * 创建测试数据
     *
     * @return 测试数据列表
     */

    private List<EquipmentCatalog> createTestData() {

        List<EquipmentCatalog> data = new ArrayList<>();


        // 设备1：功率和转速，每个有嵌套的 111、222 属性
        List<EquipmentAttribute> attrs1 = new ArrayList<>();
        attrs1.add(EquipmentAttribute.builder()
                .attributeName("功率")
                .attributeValue("100W")
                .unit("瓦特")
                .attrs(Arrays.asList(
                        EquipmentAttr.builder()
                                .attributeName("bbb")
                                .attributeValue("b")
                                .unit("瓦特b1")
                                .attrs(Arrays.asList(EquipmentThirdAttr.builder()
                                                .attrName("kkk")
                                                .attrValue("k")
                                                .unit("瓦特23k")
                                                .build(),
                                        EquipmentThirdAttr.builder()
                                                .attrName("kkk1")
                                                .attrValue("k1")
                                                .unit("瓦特23k1")
                                                .build()))
                                .build(),

                        EquipmentAttr.builder()
                                .attributeName("ccc")
                                .attributeValue("c")
                                .unit("瓦特2")
                                .attrs(Arrays.asList(EquipmentThirdAttr.builder()
                                                .attrName("fff")
                                                .attrValue("f")
                                                .unit("瓦特23").build(),
                                        EquipmentThirdAttr.builder()
                                                .attrName("fff1")
                                                .attrValue("f1")
                                                .unit("瓦特23f1").build()))
                                .build()
                ))
                .build());
        attrs1.add(EquipmentAttribute.builder()
                .attributeName("转速")
                .attributeValue("1200rpm")
                .unit("转/分钟")
                .attrs(Arrays.asList(
                        EquipmentAttr.builder()
                                .attributeName("ddd")
                                .attributeValue("d")
                                .unit("转/分钟1")
                                .attrs(Arrays.asList(EquipmentThirdAttr.builder()
                                        .attrName("jjj")
                                        .attrValue("1300rpm3")
                                        .unit("转/分钟3")
                                        .build()))
                                .build(),

                        EquipmentAttr.builder()
                                .attributeName("eee")
                                .attributeValue("e")
                                .unit("转/分钟1")
                                .attrs(Arrays.asList(EquipmentThirdAttr.builder()
                                        .attrName("zzz")
                                        .attrValue("z")
                                        .unit("转/分钟4")
                                        .build()))
                                .build()
                ))
                .build());
        data.add(EquipmentCatalog.builder()
                .equipmentId("EQ001")
                .equipmentName("电风扇")
                .equipmentType("家用电器")
                .attributes(attrs1)
                .build());

        // 设备1：功率和转速，每个有嵌套的 111、222 属性

        List<EquipmentAttribute> attrs2 = new ArrayList<>();

        attrs2.add(EquipmentAttribute.builder()
                .attributeName("功率")
                .attributeValue("100W2")
                .unit("瓦特2")
                .attrs(Arrays.asList(
                        EquipmentAttr.builder()
                                .attributeName("ccc")
                                .attributeValue("c")
                                .unit("瓦特1")
                                .attrs(Arrays.asList(EquipmentThirdAttr.builder()
                                        .attrName("fff1")
                                        .attrValue("f1")
                                        .unit("瓦特23f1")
                                        .build()))
                                .build(),

                        EquipmentAttr.builder()
                                .attributeName("bbb")
                                .attributeValue("b")
                                .unit("瓦特2")
                                .attrs(Arrays.asList(EquipmentThirdAttr.builder()
                                        .attrName("kkk1")
                                        .attrValue("k1")
                                        .unit("瓦特23k1").build(),
                                        EquipmentThirdAttr.builder()
                                                .attrName("kkk")
                                                .attrValue("k")
                                                .unit("瓦特23k").build()))
                                .build()
                ))
                .build());
        attrs2.add(EquipmentAttribute.builder()
                .attributeName("转速")
                .attributeValue("1200rpm")
                .unit("转/分钟")
                .attrs(Arrays.asList(
                        EquipmentAttr.builder()
                                .attributeName("eee")
                                .attributeValue("e")
                                .unit("转/分钟1")
                                .attrs(Arrays.asList(EquipmentThirdAttr.builder()
                                        .attrName("zzz")
                                        .attrValue("z")
                                        .unit("转/分钟3")
                                        .build()))
                                .build(),

                        EquipmentAttr.builder()
                                .attributeName("ddd")
                                .attributeValue("d")
                                .unit("转/分钟1")
                                .attrs(Arrays.asList(EquipmentThirdAttr.builder()
                                        .attrName("jjj")
                                        .attrValue("j")
                                        .unit("转/分钟4")
                                        .build()))
                                .build()
                ))
                .build());
        data.add(EquipmentCatalog.builder()
                .equipmentId("EQ002")
                .equipmentName("电风扇2")
                .equipmentType("家用电器2")
                .attributes(attrs2)
                .build());

        return data;

    }

}