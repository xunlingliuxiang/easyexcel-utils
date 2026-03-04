package com.example.excel.processor;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.example.excel.annotation.DynamicHeaderMapping;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * DynamicHeaderProcessor 测试类
 */
@DisplayName("DynamicHeaderProcessor 测试")
public class DynamicHeaderProcessorTest {

    @Test
    @DisplayName("测试 getAllFields 方法 - 获取所有字段（包括父类）")
    public void testGetAllFields() {
        List<Field> fields = DynamicHeaderProcessor.getAllFields(ChildTestClass.class);

        assertNotNull(fields, "字段列表不应为 null");
        assertTrue(fields.size() >= 5, "应包含至少 5 个字段（包括父类字段）");

        // 验证是否包含子类字段
        boolean hasChildField1 = fields.stream()
                .anyMatch(f -> f.getName().equals("childField1"));
        assertTrue(hasChildField1, "应包含子类字段 childField1");

        boolean hasChildField2 = fields.stream()
                .anyMatch(f -> f.getName().equals("childField2"));
        assertTrue(hasChildField2, "应包含子类字段 childField2");

        // 验证是否包含父类字段
        boolean hasParentField = fields.stream()
                .anyMatch(f -> f.getName().equals("parentField"));
        assertTrue(hasParentField, "应包含父类字段 parentField");
    }

    @Test
    @DisplayName("测试 getAllFields 方法 - 简单类")
    public void testGetAllFieldsSimpleClass() {
        List<Field> fields = DynamicHeaderProcessor.getAllFields(SimpleTestClass.class);

        assertNotNull(fields, "字段列表不应为 null");
        assertEquals(4, fields.size(), "应包含 4 个字段");
    }

    @Test
    @DisplayName("测试 shouldExport 方法 - 有 @ExcelProperty 注解")
    public void testShouldExportWithExcelProperty() throws NoSuchFieldException {
        Field field = SimpleTestClass.class.getDeclaredField("exportedField");
        assertTrue(DynamicHeaderProcessor.shouldExport(field),
                "有 @ExcelProperty 注解的字段应该导出");
    }

    @Test
    @DisplayName("测试 shouldExport 方法 - 有 @ExcelIgnore 注解")
    public void testShouldExportWithExcelIgnore() throws NoSuchFieldException {
        Field field = SimpleTestClass.class.getDeclaredField("ignoredField");
        assertFalse(DynamicHeaderProcessor.shouldExport(field),
                "有 @ExcelIgnore 注解的字段不应该导出");
    }

    @Test
    @DisplayName("测试 shouldExport 方法 - 无注解")
    public void testShouldExportWithoutAnnotation() throws NoSuchFieldException {
        Field field = SimpleTestClass.class.getDeclaredField("plainField");
        assertFalse(DynamicHeaderProcessor.shouldExport(field),
                "无注解的字段不应该导出");
    }

    @Test
    @DisplayName("测试 shouldExport 方法 - 同时有 @ExcelProperty 和 @ExcelIgnore")
    public void testShouldExportWithBothAnnotations() throws NoSuchFieldException {
        Field field = SimpleTestClass.class.getDeclaredField("conflictField");
        assertFalse(DynamicHeaderProcessor.shouldExport(field),
                "同时有 @ExcelProperty 和 @ExcelIgnore 的字段不应该导出");
    }

    @Test
    @DisplayName("测试 buildFixedHeaders 方法 - 简单类")
    public void testBuildFixedHeadersSimpleClass() {
        List<List<String>> headers = DynamicHeaderProcessor.buildFixedHeaders(SimpleTestClass.class);

        assertNotNull(headers, "表头列表不应为 null");
        assertFalse(headers.isEmpty(), "表头列表不应为空");

        // 验证表头结构
        boolean hasExportedHeader = headers.stream()
                .anyMatch(h -> h.contains("导出字段"));
        assertTrue(hasExportedHeader, "应包含 '导出字段' 表头");
    }

    @Test
    @DisplayName("测试 buildFixedHeaders 方法 - 跳过动态列字段")
    public void testBuildFixedHeadersSkipDynamicField() {
        List<List<String>> headers = DynamicHeaderProcessor.buildFixedHeaders(DynamicTestClass.class);

        assertNotNull(headers, "表头列表不应为 null");

        // 验证不包含动态列字段
        boolean hasDynamicField = headers.stream()
                .anyMatch(h -> h.contains("dynamicItems"));
        assertFalse(hasDynamicField, "不应包含动态列字段");

        // 验证包含固定列字段
        boolean hasFixedField = headers.stream()
                .anyMatch(h -> h.contains("固定字段"));
        assertTrue(hasFixedField, "应包含固定列字段");
    }

    @Test
    @DisplayName("测试 buildDynamicHeaders 方法 - 空列表")
    public void testBuildDynamicHeadersEmptyList() throws NoSuchFieldException {
        Field field = DynamicTestClass.class.getDeclaredField("dynamicItems");
        List<List<String>> headers = DynamicHeaderProcessor.buildDynamicHeaders(List.of(), field);

        assertNotNull(headers, "表头列表不应为 null");
        assertTrue(headers.isEmpty(), "空数据应返回空表头列表");
    }

    @Test
    @DisplayName("测试 buildDynamicHeaders 方法 - 有数据")
    public void testBuildDynamicHeadersWithData() throws NoSuchFieldException {
        Field field = DynamicTestClass.class.getDeclaredField("dynamicItems");

        // 创建测试数据
        DynamicItem item1 = new DynamicItem();
        item1.setItemName("项目1");
        item1.setItemValue("值1");

        DynamicItem item2 = new DynamicItem();
        item2.setItemName("项目2");
        item2.setItemValue("值2");

        List<List<String>> headers = DynamicHeaderProcessor.buildDynamicHeaders(
                List.of(item1, item2), field);

        assertNotNull(headers, "表头列表不应为 null");
        assertFalse(headers.isEmpty(), "表头列表不应为空");

        // 验证表头结构（二级表头）
        // 期望格式：[项目1, 字段值], [项目2, 字段值]
        boolean hasItem1Header = headers.stream()
                .anyMatch(h -> h.contains("项目1") && h.contains("字段值"));
        assertTrue(hasItem1Header, "应包含项目1的表头");

        boolean hasItem2Header = headers.stream()
                .anyMatch(h -> h.contains("项目2") && h.contains("字段值"));
        assertTrue(hasItem2Header, "应包含项目2的表头");
    }

    @Test
    @DisplayName("测试 buildDynamicHeaders 方法 - 使用自定义 nameField")
    public void testBuildDynamicHeadersCustomNameField() throws NoSuchFieldException {
        Field field = CustomDynamicTestClass.class.getDeclaredField("items");

        DynamicItemWithName item = new DynamicItemWithName();
        item.setName("自定义名称");
        item.setValue("值");

        List<List<String>> headers = DynamicHeaderProcessor.buildDynamicHeaders(
                List.of(item), field);

        assertNotNull(headers, "表头列表不应为 null");

        // 验证使用自定义名称字段
        boolean hasCustomName = headers.stream()
                .anyMatch(h -> h.contains("自定义名称"));
        assertTrue(hasCustomName, "应使用自定义名称字段");
    }

    @Test
    @DisplayName("测试 flattenData 方法 - 简单数据")
    public void testFlattenDataSimple() {
        SimpleTestClass data = new SimpleTestClass();
        data.setExportedField("测试值");

        List<List<Object>> flatData = DynamicHeaderProcessor.flattenData(
                List.of(data), SimpleTestClass.class);

        assertNotNull(flatData, "扁平化数据不应为 null");
        assertEquals(1, flatData.size(), "应有 1 行数据");
        assertFalse(flatData.get(0).isEmpty(), "数据行不应为空");
    }

    @Test
    @DisplayName("测试 flattenData 方法 - 包含动态列")
    public void testFlattenDataWithDynamicField() {
        DynamicTestClass data = new DynamicTestClass();
        data.setFixedField("固定值");

        DynamicItem item = new DynamicItem();
        item.setItemName("项目1");
        item.setItemValue("值1");
        data.setDynamicItems(List.of(item));

        List<List<Object>> flatData = DynamicHeaderProcessor.flattenData(
                List.of(data), DynamicTestClass.class);

        assertNotNull(flatData, "扁平化数据不应为 null");
        assertEquals(1, flatData.size(), "应有 1 行数据");
        assertTrue(flatData.get(0).size() > 1, "应包含固定列和动态列数据");
    }

    @Test
    @DisplayName("测试 flattenData 方法 - 空数据列表")
    public void testFlattenDataEmptyList() {
        List<List<Object>> flatData = DynamicHeaderProcessor.flattenData(
                List.of(), SimpleTestClass.class);

        assertNotNull(flatData, "扁平化数据不应为 null");
        assertTrue(flatData.isEmpty(), "空数据列表应返回空结果");
    }

    // ========== 测试用的模型类 ==========

    /**
     * 简单测试类
     */
    static class SimpleTestClass {
        @ExcelProperty("导出字段")
        private String exportedField;

        @ExcelProperty("冲突字段")
        @ExcelIgnore
        private String conflictField;

        @ExcelIgnore
        private String ignoredField;

        private String plainField;

        public String getExportedField() {
            return exportedField;
        }

        public void setExportedField(String exportedField) {
            this.exportedField = exportedField;
        }

        public String getConflictField() {
            return conflictField;
        }

        public void setConflictField(String conflictField) {
            this.conflictField = conflictField;
        }

        public String getIgnoredField() {
            return ignoredField;
        }

        public void setIgnoredField(String ignoredField) {
            this.ignoredField = ignoredField;
        }

        public String getPlainField() {
            return plainField;
        }

        public void setPlainField(String plainField) {
            this.plainField = plainField;
        }
    }

    /**
     * 动态测试类
     */
    static class DynamicTestClass {
        @ExcelProperty("固定字段")
        private String fixedField;

        @DynamicHeaderMapping(nameField = "itemName", headerLevel = 2)
        private List<DynamicItem> dynamicItems;

        public String getFixedField() {
            return fixedField;
        }

        public void setFixedField(String fixedField) {
            this.fixedField = fixedField;
        }

        public List<DynamicItem> getDynamicItems() {
            return dynamicItems;
        }

        public void setDynamicItems(List<DynamicItem> dynamicItems) {
            this.dynamicItems = dynamicItems;
        }
    }

    /**
     * 自定义动态测试类
     */
    static class CustomDynamicTestClass {
        @ExcelProperty("固定字段")
        private String fixedField;

        @DynamicHeaderMapping(nameField = "name", headerLevel = 2)
        private List<DynamicItemWithName> items;

        public String getFixedField() {
            return fixedField;
        }

        public void setFixedField(String fixedField) {
            this.fixedField = fixedField;
        }

        public List<DynamicItemWithName> getItems() {
            return items;
        }

        public void setItems(List<DynamicItemWithName> items) {
            this.items = items;
        }
    }

    /**
     * 父类测试类
     */
    static class ParentTestClass {
        @ExcelProperty("父类字段")
        private String parentField;

        private String parentPrivateField;

        public String getParentField() {
            return parentField;
        }

        public void setParentField(String parentField) {
            this.parentField = parentField;
        }

        public String getParentPrivateField() {
            return parentPrivateField;
        }

        public void setParentPrivateField(String parentPrivateField) {
            this.parentPrivateField = parentPrivateField;
        }
    }

    /**
     * 子类测试类
     */
    static class ChildTestClass extends ParentTestClass {
        @ExcelProperty("子类字段1")
        private String childField1;

        @ExcelProperty("子类字段2")
        private String childField2;

        private String childPrivateField;

        public String getChildField1() {
            return childField1;
        }

        public void setChildField1(String childField1) {
            this.childField1 = childField1;
        }

        public String getChildField2() {
            return childField2;
        }

        public void setChildField2(String childField2) {
            this.childField2 = childField2;
        }

        public String getChildPrivateField() {
            return childPrivateField;
        }

        public void setChildPrivateField(String childPrivateField) {
            this.childPrivateField = childPrivateField;
        }
    }

    /**
     * 动态项
     */
    static class DynamicItem {
        private String itemName;

        @ExcelProperty("字段值")
        private String itemValue;

        public String getItemName() {
            return itemName;
        }

        public void setItemName(String itemName) {
            this.itemName = itemName;
        }

        public String getItemValue() {
            return itemValue;
        }

        public void setItemValue(String itemValue) {
            this.itemValue = itemValue;
        }
    }

    /**
     * 带名称的动态项
     */
    static class DynamicItemWithName {
        @ExcelProperty("名称")
        private String name;

        @ExcelProperty("值")
        private String value;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }
    }
}