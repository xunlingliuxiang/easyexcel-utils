package com.example.excel;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.example.excel.annotation.DynamicHeaderMapping;
import com.example.excel.config.ExcelExportConfig;
import com.example.excel.config.ExcelImportConfig;
import com.example.excel.model.ExcelImportResult;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 动态表头功能使用示例
 * <p>
 * 本类演示了如何使用 @DynamicHeaderMapping 注解实现动态二级表头的导出和导入功能。
 * </p>
 *
 * <h2>主要功能：</h2>
 * <ul>
 *   <li>设备目录清单导出（固定列 + 动态列）</li>
 *   <li>使用 @ExcelIgnore 控制字段导出</li>
 *   <li>动态列数量可变</li>
 *   <li>完整的导出-导入循环</li>
 * </ul>
 *
 * @author easyexcel-utils
 * @since 1.0.0
 */
@Slf4j
public class DynamicHeaderUsageExample {

    /**
     * 示例1：设备目录清单导出
     * <p>
     * 演示如何导出包含固定列（设备基本信息）和动态列（设备属性）的设备目录清单。
     * </p>
     */
    public static void example1_EquipmentCatalogExport() {
        log.info("========== 示例1：设备目录清单导出 ==========");

        // 1. 创建测试数据
        List<EquipmentCatalog> data = createEquipmentCatalogData();

        // 2. 创建导出器
        ExcelExporter exporter = new ExcelExporter();

        // 3. 准备导出配置
        ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName("equipment_catalog1.xlsx")
                .sheetName("设备目录清单")
                .includeHeader(true)
                .autoColumnWidth(true)
                .build();

        try {
            // 4. 执行导出
            exporter.exportWithDynamicHeaders(data, EquipmentCatalog.class, config);

            log.info("✓ 导出成功！文件路径: {}", config.getFileName());

            // 5. 验证文件
            File file = new File(config.getFileName());
            if (file.exists()) {
                log.info("✓ 文件大小: {} 字节", file.length());
            }

        } catch (Exception e) {
            log.error("✗ 导出失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 示例2：使用 @ExcelIgnore 控制字段导出
     * <p>
     * 演示如何使用 @ExcelIgnore 注解来排除不需要导出的字段。
     * </p>
     */
    public static void example2_ExcelIgnoreField() {
        log.info("========== 示例2：使用 @ExcelIgnore 控制字段导出 ==========");

        // 1. 创建测试数据（包含内部字段）
        List<EmployeeWithInternalField> data = new ArrayList<>();
        data.add(EmployeeWithInternalField.builder()
                .id(1L)
                .name("张三")
                .department("技术部")
                .position("开发工程师")
                .internalCode("INTERNAL001") // 这个字段会被忽略
                .items(createEmployeeItems())
                .build());

        data.add(EmployeeWithInternalField.builder()
                .id(2L)
                .name("李四")
                .department("产品部")
                .position("产品经理")
                .internalCode("INTERNAL002") // 这个字段会被忽略
                .items(createEmployeeItems())
                .build());

        // 2. 创建导出器
        ExcelExporter exporter = new ExcelExporter();

        // 3. 准备导出配置
        ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName("employee_with_ignore.xlsx")
                .sheetName("员工信息")
                .includeHeader(true)
                .autoColumnWidth(true)
                .build();

        try {
            // 4. 执行导出
            exporter.exportWithDynamicHeaders(data, EmployeeWithInternalField.class, config);

            log.info("✓ 导出成功！文件路径: {}", config.getFileName());
            log.info("✓ 注意：internalCode 字段已被忽略，不会出现在 Excel 中");

            // 5. 验证文件
            File file = new File(config.getFileName());
            if (file.exists()) {
                log.info("✓ 文件大小: {} 字节", file.length());
            }

        } catch (Exception e) {
            log.error("✗ 导出失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 示例3：变量数量动态列导出
     * <p>
     * 演示如何处理不同行具有不同数量动态列的情况。
     * </p>
     */
    public static void example3_VariableDynamicColumns() {
        log.info("========== 示例3：变量数量动态列导出 ==========");

        // 1. 创建测试数据（不同数量的动态列）
        List<EquipmentCatalog> data = new ArrayList<>();

        // 第一条数据 - 1个属性
        List<EquipmentAttribute> attrs1 = new ArrayList<>();
        attrs1.add(EquipmentAttribute.builder()
                .attributeName("功率")
                .attributeValue("100W")
                .unit("瓦特")
                .build());

        data.add(EquipmentCatalog.builder()
                .equipmentId("EQ001")
                .equipmentName("电风扇")
                .equipmentType("家用电器")
                .manufacturer("美的")
                .attributes(attrs1)
                .build());

        // 第二条数据 - 3个属性
        List<EquipmentAttribute> attrs2 = new ArrayList<>();
        attrs2.add(EquipmentAttribute.builder()
                .attributeName("功率")
                .attributeValue("1500W")
                .unit("瓦特")
                .build());
        attrs2.add(EquipmentAttribute.builder()
                .attributeName("容量")
                .attributeValue("5.0L")
                .unit("升")
                .build());
        attrs2.add(EquipmentAttribute.builder()
                .attributeName("电压")
                .attributeValue("220V")
                .unit("伏特")
                .build());

        data.add(EquipmentCatalog.builder()
                .equipmentId("EQ002")
                .equipmentName("电饭煲")
                .equipmentType("厨房电器")
                .manufacturer("苏泊尔")
                .attributes(attrs2)
                .build());

        // 第三条数据 - 2个属性
        List<EquipmentAttribute> attrs3 = new ArrayList<>();
        attrs3.add(EquipmentAttribute.builder()
                .attributeName("制冷量")
                .attributeValue("3500W")
                .unit("瓦特")
                .build());
        attrs3.add(EquipmentAttribute.builder()
                .attributeName("能效等级")
                .attributeValue("一级")
                .unit("")
                .build());

        data.add(EquipmentCatalog.builder()
                .equipmentId("EQ003")
                .equipmentName("空调")
                .equipmentType("制冷设备")
                .manufacturer("格力")
                .attributes(attrs3)
                .build());

        // 2. 创建导出器
        ExcelExporter exporter = new ExcelExporter();

        // 3. 准备导出配置
        ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName("variable_dynamic_columns.xlsx")
                .sheetName("设备目录")
                .includeHeader(true)
                .autoColumnWidth(true)
                .build();

        try {
            // 4. 执行导出
            exporter.exportWithDynamicHeaders(data, EquipmentCatalog.class, config);

            log.info("✓ 导出成功！文件路径: {}", config.getFileName());
            log.info("✓ 注意：不同行的动态列数量可以不同");

            // 5. 验证文件
            File file = new File(config.getFileName());
            if (file.exists()) {
                log.info("✓ 文件大小: {} 字节", file.length());
            }

        } catch (Exception e) {
            log.error("✗ 导出失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 示例4：完整的导出-导入循环
     * <p>
     * 演示如何先导出数据，然后再导入回来，验证数据的完整性。
     * </p>
     */
    public static void example4_ExportImportCycle() {
        log.info("========== 示例4：完整的导出-导入循环 ==========");

        // 1. 创建原始数据
        List<EquipmentCatalog> originalData = createEquipmentCatalogData();
        log.info("原始数据数量: {}", originalData.size());

        // 2. 导出数据
        ExcelExporter exporter = new ExcelExporter();
        String fileName = "equipment_cycle.xlsx";

        ExcelExportConfig exportConfig = ExcelExportConfig.builder()
                .fileName(fileName)
                .sheetName("设备目录")
                .includeHeader(true)
                .autoColumnWidth(true)
                .build();

        try {
            exporter.exportWithDynamicHeaders(originalData, EquipmentCatalog.class, exportConfig);
            log.info("✓ 导出成功！文件路径: {}", fileName);

            // 3. 导入数据
            ExcelImporter importer = new ExcelImporter();

            ExcelImportConfig importConfig = ExcelImportConfig.builder()
                    .sheetNo(0)
                    .headRowNumber(2)
                    .build();

            ExcelImportResult<EquipmentCatalog> result = importer.importWithDynamicHeaders(
                    fileName, EquipmentCatalog.class, importConfig);

            // 4. 验证导入结果
            log.info("✓ 导入完成！");
            log.info("  - 总数据量: {}", result.getTotalCount());
            log.info("  - 成功数量: {}", result.getSuccessCount());
            log.info("  - 失败数量: {}", result.getErrorCount());
            log.info("  - 是否全部成功: {}", result.isAllSuccess());

            if (result.hasErrors()) {
                log.warn("导入过程中发现错误：");
                result.getErrors().forEach(error ->
                        log.warn("  - 行 {}: {}", error.getRowIndex(), error.getMessage()));
            }

            // 5. 比较数据
            List<EquipmentCatalog> importedData = result.getSuccessData();
            if (importedData.size() == originalData.size()) {
                log.info("✓ 数据数量一致: {} 条", importedData.size());
            } else {
                log.warn("✗ 数据数量不一致: 原始 {} 条, 导入 {} 条",
                        originalData.size(), importedData.size());
            }

        } catch (Exception e) {
            log.error("✗ 导出-导入循环失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 示例5：空数据处理
     * <p>
     * 演示如何处理空列表、null 值等边界情况。
     * </p>
     */
    public static void example5_EmptyDataHandling() {
        log.info("========== 示例5：空数据处理 ==========");

        ExcelExporter exporter = new ExcelExporter();

        // 5.1 空列表导出
        try {
            ExcelExportConfig config1 = ExcelExportConfig.builder()
                    .fileName("empty_list.xlsx")
                    .sheetName("空数据")
                    .includeHeader(true)
                    .build();

            exporter.exportWithDynamicHeaders(new ArrayList<>(), EquipmentCatalog.class, config1);
            log.info("✓ 空列表导出成功: {}", config1.getFileName());
        } catch (Exception e) {
            log.error("✗ 空列表导出失败: {}", e.getMessage(), e);
        }

        // 5.2 动态列为空的数据导出
        try {
            List<EquipmentCatalog> data = new ArrayList<>();
            data.add(EquipmentCatalog.builder()
                    .equipmentId("EQ001")
                    .equipmentName("测试设备")
                    .equipmentType("测试类型")
                    .manufacturer("测试厂商")
                    .attributes(new ArrayList<>()) // 空动态列
                    .build());

            ExcelExportConfig config2 = ExcelExportConfig.builder()
                    .fileName("empty_dynamic_list.xlsx")
                    .sheetName("空动态列")
                    .includeHeader(true)
                    .build();

            exporter.exportWithDynamicHeaders(data, EquipmentCatalog.class, config2);
            log.info("✓ 空动态列导出成功: {}", config2.getFileName());
        } catch (Exception e) {
            log.error("✗ 空动态列导出失败: {}", e.getMessage(), e);
        }

        // 5.3 动态列为null的数据导出
        try {
            List<EquipmentCatalog> data = new ArrayList<>();
            data.add(EquipmentCatalog.builder()
                    .equipmentId("EQ002")
                    .equipmentName("测试设备2")
                    .equipmentType("测试类型")
                    .manufacturer("测试厂商")
                    .attributes(null) // null 动态列
                    .build());

            ExcelExportConfig config3 = ExcelExportConfig.builder()
                    .fileName("null_dynamic_list.xlsx")
                    .sheetName("Null动态列")
                    .includeHeader(true)
                    .build();

            exporter.exportWithDynamicHeaders(data, EquipmentCatalog.class, config3);
            log.info("✓ Null动态列导出成功: {}", config3.getFileName());
        } catch (Exception e) {
            log.error("✗ Null动态列导出失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 主方法 - 运行所有示例
     */
    public static void main(String[] args) {
        log.info("========================================");
        log.info("动态表头功能使用示例");
        log.info("========================================");

        // 运行所有示例
        example1_EquipmentCatalogExport();
        System.out.println();

//        example2_ExcelIgnoreField();
//        System.out.println();
//
//        example3_VariableDynamicColumns();
//        System.out.println();
//
//        example4_ExportImportCycle();
//        System.out.println();
//
//        example5_EmptyDataHandling();

        log.info("========================================");
        log.info("所有示例运行完成！");
        log.info("========================================");
    }

    // ========== 辅助方法 ==========

    /**
     * 创建设备目录清单测试数据
     */
    private static List<EquipmentCatalog> createEquipmentCatalogData() {
        List<EquipmentCatalog> data = new ArrayList<>();

        // 设备1
        List<EquipmentAttr> attrList = new ArrayList<>();
        attrList.add(EquipmentAttr.builder()
                .attributeName("111")
                .attributeValue("数值1")
                .unit("单位1").build());
        attrList.add(EquipmentAttr.builder()
                .attributeName("222")
                .attributeValue("数值2")
                .unit("单位2").build());
        List<EquipmentAttribute> attrs1 = new ArrayList<>();
        attrs1.add(EquipmentAttribute.builder()
                .attributeName("功率")
                .attributeValue("100W")
                .unit("瓦特")
                .attrs(attrList)
                .build());
        attrs1.add(EquipmentAttribute.builder()
                .attributeName("转速")
                .attributeValue("1200rpm")
                .unit("转/分钟")
                .attrs(attrList)
                .build());

        data.add(EquipmentCatalog.builder()
                .equipmentId("EQ001")
                .equipmentName("电风扇")
                .equipmentType("家用电器")
                .manufacturer("美的")
                .attributes(attrs1)
                .build());

        // 设备2
        List<EquipmentAttribute> attrs2 = new ArrayList<>();
        attrs2.add(EquipmentAttribute.builder()
                .attributeName("功率")
                .attributeValue("1500W")
                .unit("瓦特")
                .attrs(attrList)
                .build());
        attrs2.add(EquipmentAttribute.builder()
                .attributeName("转速")
                .attributeValue("1300rpm")
                .unit("转/分钟")
                .attrs(attrList)
                .build());

        data.add(EquipmentCatalog.builder()
                .equipmentId("EQ002")
                .equipmentName("电饭煲")
                .equipmentType("厨房电器")
                .manufacturer("苏泊尔")
                .attributes(attrs2)
                .build());

        // 设备3
        List<EquipmentAttribute> attrs3 = new ArrayList<>();
        attrs3.add(EquipmentAttribute.builder()
                .attributeName("功率")
                .attributeValue("1100W")
                .unit("瓦特")
                .attrs(attrList)
                .build());
        attrs3.add(EquipmentAttribute.builder()
                .attributeName("转速")
                .attributeValue("1800rpm")
                .unit("转/分钟")
                .attrs(attrList)
                .build());

        data.add(EquipmentCatalog.builder()
                .equipmentId("EQ003")
                .equipmentName("空调")
                .equipmentType("制冷设备")
                .manufacturer("格力")
                .attributes(attrs3)
                .build());

        return data;
    }

    /**
     * 创建员工项目数据
     */
    private static List<EmployeeItem> createEmployeeItems() {
        List<EmployeeItem> items = new ArrayList<>();
        items.add(EmployeeItem.builder()
                .itemName("项目A")
                .itemValue(100)
                .itemRemark("正常")
                .build());
        items.add(EmployeeItem.builder()
                .itemName("项目B")
                .itemValue(200)
                .itemRemark("优秀")
                .build());
        return items;
    }

    // ========== 数据模型类 ==========

    /**
     * 设备目录清单模型
     * <p>
     * 包含固定列（设备基本信息）和动态列（设备属性）
     * </p>
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @HeadRowHeight(20)
    @ContentRowHeight(18)
    public static class EquipmentCatalog {

        @ExcelProperty(value = {"111", "222", "设备编号"}, index = 0)
        @ColumnWidth(15)
        private String equipmentId;

        @ExcelProperty(value = {"111", "222", "设备名称"}, index = 1)
        @ColumnWidth(20)
        private String equipmentName;

        @ExcelProperty(value = {"111", "333", "设备类型"}, index = 2)
        @ColumnWidth(15)
        private String equipmentType;

        @ExcelProperty(value = {"111", "333", "制造商"}, index = 3)
        @ColumnWidth(15)
        private String manufacturer;

        @ExcelProperty(value = "设备属性", index = 4)
        @DynamicHeaderMapping(nameField = "attributeName", headerLevel = 2)
        private List<EquipmentAttribute> attributes;
    }

    /**
     * 设备属性模型
     * <p>
     * 用作动态列的数据模型
     * </p>
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EquipmentAttribute {

        @ExcelProperty(value = "名称", index = 0)
        @ColumnWidth(15)
        private String attributeName;

        @DynamicHeaderMapping(nameField = "attributeName", headerLevel = 3)
        private List<EquipmentAttr> attrs;

        @ExcelProperty(value = "数值", index = 1)
        @ColumnWidth(15)
        private String attributeValue;

        @ExcelProperty(value = "单位", index = 2)
        @ColumnWidth(10)
        private String unit;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EquipmentAttr {
        @ExcelProperty(value = "名称", index = 0)
        @ColumnWidth(15)
        private String attributeName;

        @ExcelProperty(value = "数值1", index = 1)
        @ColumnWidth(15)
        private String attributeValue;

        @ExcelProperty(value = "单位1", index = 2)
        @ColumnWidth(10)
        private String unit;
    }

    /**
     * 员工信息模型（包含内部字段）
     * <p>
     * 演示如何使用 @ExcelIgnore 排除不需要导出的字段
     * </p>
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EmployeeWithInternalField {

        @ExcelProperty(value = "ID", index = 0)
        @ColumnWidth(10)
        private Long id;

        @ExcelProperty(value = "姓名", index = 1)
        @ColumnWidth(15)
        private String name;

        @ExcelProperty(value = "部门", index = 2)
        @ColumnWidth(15)
        private String department;

        @ExcelProperty(value = "职位", index = 3)
        @ColumnWidth(15)
        private String position;

        @ExcelIgnore  // 这个字段不会被导出
        private String internalCode;

        @DynamicHeaderMapping(nameField = "itemName", headerLevel = 2)
        @ExcelProperty(value = "项目明细", index = 4)
        private List<EmployeeItem> items;
    }

    /**
     * 员工项目模型
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EmployeeItem {

        @ExcelProperty(value = "名称", index = 0)
        @ColumnWidth(15)
        private String itemName;

        @ExcelProperty(value = "数值", index = 1)
        @ColumnWidth(12)
        private Integer itemValue;

        @ExcelProperty(value = "备注", index = 2)
        @ColumnWidth(20)
        private String itemRemark;
    }

    /**
     * 示例6：多层嵌套动态表头导出
     * <p>
     * 演示如何使用嵌套的 @DynamicHeaderMapping 注解实现三级/四级动态表头。
     * 支持固定列和多层嵌套的动态列混合使用。
     * </p>
     */
    public static void example6_NestedDynamicHeaders() {
        log.info("========== 示例6：多层嵌套动态表头导出 ==========");

        // 1. 创建测试数据（多层嵌套）
        List<NestedEquipmentCatalog> data = createNestedTestData();

        // 2. 创建导出器
        ExcelExporter exporter = new ExcelExporter();

        // 3. 准备导出配置
        ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName("nested_headers.xlsx")
                .sheetName("设备清单")
                .includeHeader(true)
                .autoColumnWidth(true)
                .build();

        try {
            // 4. 执行导出
            exporter.exportWithDynamicHeaders(data, NestedEquipmentCatalog.class, config);

            log.info("✓ 导出成功！文件路径: {}", config.getFileName());

            // 5. 验证文件
            File file = new File(config.getFileName());
            if (file.exists()) {
                log.info("✓ 文件大小: {} 字节", file.length());
            }

        } catch (Exception e) {
            log.error("✗ 导出失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 创建多层嵌套测试数据
     */
    private static List<NestedEquipmentCatalog> createNestedTestData() {
        List<NestedEquipmentCatalog> data = new ArrayList<>();

        // 设备1：功率和转速，每个有嵌套的 111、222 属性
        List<NestedEquipmentAttribute> attrs1 = new ArrayList<>();
        attrs1.add(NestedEquipmentAttribute.builder()
                .attributeName("功率")
                .attributeValue("100W")
                .unit("瓦特")
                .attrs(Arrays.asList(
                        NestedEquipmentAttr.builder()
                                .attributeName("111")
                                .attributeValue("200W")
                                .unit("瓦特")
                                .build(),
                        NestedEquipmentAttr.builder()
                                .attributeName("222")
                                .attributeValue("300W")
                                .unit("瓦特")
                                .build()
                ))
                .build());

        attrs1.add(NestedEquipmentAttribute.builder()
                .attributeName("转速")
                .attributeValue("1200rpm")
                .unit("转/分钟")
                .attrs(Arrays.asList(
                        NestedEquipmentAttr.builder()
                                .attributeName("111")
                                .attributeValue("1300rpm")
                                .unit("转/分钟")
                                .build(),
                        NestedEquipmentAttr.builder()
                                .attributeName("222")
                                .attributeValue("1400rpm")
                                .unit("转/分钟")
                                .build()
                ))
                .build());

        data.add(NestedEquipmentCatalog.builder()
                .equipmentId("EQ001")
                .equipmentName("电风扇")
                .equipmentType("家用电器")
                .attributes(attrs1)
                .build());

        return data;
    }

    /**
     * 多层嵌套设备目录模型
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @HeadRowHeight(20)
    @ContentRowHeight(18)
    public static class NestedEquipmentCatalog {

        @ExcelProperty(value = "设备ID", index = 0)
        @ColumnWidth(15)
        private String equipmentId;

        @ExcelProperty(value = "设备名称", index = 1)
        @ColumnWidth(20)
        private String equipmentName;

        @ExcelProperty(value = "设备类型", index = 2)
        @ColumnWidth(15)
        private String equipmentType;

        @DynamicHeaderMapping(nameField = "attributeName", headerLevel = 2)
        @ExcelProperty(value = "设备属性", index = 3)
        private List<NestedEquipmentAttribute> attributes;
    }

    /**
     * 多层嵌套设备属性模型
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NestedEquipmentAttribute {

        private String attributeName;

        @ExcelProperty(value = "数值")
        private String attributeValue;

        @ExcelProperty(value = "单位")
        private String unit;

        @DynamicHeaderMapping(nameField = "attributeName", headerLevel = 3)
        private List<NestedEquipmentAttr> attrs;
    }

    /**
     * 多层嵌套设备属性详情模型
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NestedEquipmentAttr {

        private String attributeName;

        @ExcelProperty(value = "数值1")
        private String attributeValue;

        @ExcelProperty(value = "单位1")
        private String unit;
    }
}