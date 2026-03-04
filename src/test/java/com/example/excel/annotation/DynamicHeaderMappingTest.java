package com.example.excel.annotation;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.annotation.Annotation;

import static org.junit.jupiter.api.Assertions.*;

/**
 * DynamicHeaderMapping 注解测试
 */
@DisplayName("DynamicHeaderMapping 注解测试")
public class DynamicHeaderMappingTest {

    @Test
    @DisplayName("测试注解可被应用于类上")
    public void testAnnotationTargetType() throws NoSuchMethodException {
        DynamicHeaderMapping annotation = TestModel.class.getAnnotation(DynamicHeaderMapping.class);
        assertNotNull(annotation, "注解应该存在于类上");
    }

    @Test
    @DisplayName("测试注解的运行时保留策略")
    public void testAnnotationRetention() throws NoSuchMethodException {
        DynamicHeaderMapping annotation = TestModel.class.getAnnotation(DynamicHeaderMapping.class);
        assertNotNull(annotation, "注解应该在运行时可用");
    }

    @Test
    @DisplayName("测试 nameField 属性默认值")
    public void testNameFieldDefaultValue() throws NoSuchMethodException {
        DynamicHeaderMapping annotation = TestModel.class.getAnnotation(DynamicHeaderMapping.class);
        assertEquals("name", annotation.nameField(), "nameField 默认值应为 'name'");
    }

    @Test
    @DisplayName("测试 nameField 属性自定义值")
    public void testNameFieldCustomValue() throws NoSuchMethodException {
        DynamicHeaderMapping annotation = TestModelWithCustomNameField.class.getAnnotation(DynamicHeaderMapping.class);
        assertEquals("displayName", annotation.nameField(), "nameField 应为自定义值 'displayName'");
    }

    @Test
    @DisplayName("测试 headerLevel 属性默认值")
    public void testHeaderLevelDefaultValue() throws NoSuchMethodException {
        DynamicHeaderMapping annotation = TestModel.class.getAnnotation(DynamicHeaderMapping.class);
        assertEquals(1, annotation.headerLevel(), "headerLevel 默认值应为 1");
    }

    @Test
    @DisplayName("测试 headerLevel 属性自定义值")
    public void testHeaderLevelCustomValue() throws NoSuchMethodException {
        DynamicHeaderMapping annotation = TestModelWithCustomHeaderLevel.class.getAnnotation(DynamicHeaderMapping.class);
        assertEquals(3, annotation.headerLevel(), "headerLevel 应为自定义值 3");
    }

    @Test
    @DisplayName("测试 headerLevel 属性边界值")
    public void testHeaderLevelBoundaryValues() throws NoSuchMethodException {
        DynamicHeaderMapping annotation1 = TestModelWithMinHeaderLevel.class.getAnnotation(DynamicHeaderMapping.class);
        assertEquals(1, annotation1.headerLevel(), "headerLevel 最小值应为 1");

        DynamicHeaderMapping annotation2 = TestModelWithMaxHeaderLevel.class.getAnnotation(DynamicHeaderMapping.class);
        assertEquals(10, annotation2.headerLevel(), "headerLevel 最大值应为 10");
    }

    @Test
    @DisplayName("测试 includeFields 属性默认值")
    public void testIncludeFieldsDefaultValue() throws NoSuchMethodException {
        DynamicHeaderMapping annotation = TestModel.class.getAnnotation(DynamicHeaderMapping.class);
        assertArrayEquals(new String[0], annotation.includeFields(), "includeFields 默认值应为空数组");
    }

    @Test
    @DisplayName("测试 includeFields 属性自定义值")
    public void testIncludeFieldsCustomValue() throws NoSuchMethodException {
        DynamicHeaderMapping annotation = TestModelWithIncludeFields.class.getAnnotation(DynamicHeaderMapping.class);
        assertArrayEquals(new String[]{"field1", "field2", "field3"}, annotation.includeFields(),
                "includeFields 应包含指定的字段");
    }

    @Test
    @DisplayName("测试 excludeFields 属性默认值")
    public void testExcludeFieldsDefaultValue() throws NoSuchMethodException {
        DynamicHeaderMapping annotation = TestModel.class.getAnnotation(DynamicHeaderMapping.class);
        assertArrayEquals(new String[0], annotation.excludeFields(), "excludeFields 默认值应为空数组");
    }

    @Test
    @DisplayName("测试 excludeFields 属性自定义值")
    public void testExcludeFieldsCustomValue() throws NoSuchMethodException {
        DynamicHeaderMapping annotation = TestModelWithExcludeFields.class.getAnnotation(DynamicHeaderMapping.class);
        assertArrayEquals(new String[]{"internalId", "createDate"}, annotation.excludeFields(),
                "excludeFields 应包含指定的字段");
    }

    @Test
    @DisplayName("测试所有属性同时自定义")
    public void testAllPropertiesCustom() throws NoSuchMethodException {
        DynamicHeaderMapping annotation = TestModelWithAllProperties.class.getAnnotation(DynamicHeaderMapping.class);

        assertEquals("label", annotation.nameField(), "nameField 应为 'label'");
        assertEquals(2, annotation.headerLevel(), "headerLevel 应为 2");
        assertArrayEquals(new String[]{"code", "value"}, annotation.includeFields(),
                "includeFields 应包含指定字段");
        assertArrayEquals(new String[]{"id", "timestamp"}, annotation.excludeFields(),
                "excludeFields 应包含指定字段");
    }

    @Test
    @DisplayName("测试注解的属性类型")
    public void testAnnotationPropertyTypes() throws NoSuchMethodException {
        DynamicHeaderMapping annotation = TestModel.class.getAnnotation(DynamicHeaderMapping.class);

        assertTrue(annotation.nameField() instanceof String, "nameField 应为 String 类型");
        assertEquals(1, annotation.headerLevel(), "headerLevel 应为 int 类型");
        assertTrue(annotation.includeFields() instanceof String[], "includeFields 应为 String[] 类型");
        assertTrue(annotation.excludeFields() instanceof String[], "excludeFields 应为 String[] 类型");
    }

    @Test
    @DisplayName("测试注解可以多次应用于不同的类")
    public void testAnnotationOnMultipleClasses() throws NoSuchMethodException {
        DynamicHeaderMapping annotation1 = TestModel.class.getAnnotation(DynamicHeaderMapping.class);
        DynamicHeaderMapping annotation2 = TestModelWithCustomNameField.class.getAnnotation(DynamicHeaderMapping.class);

        assertNotNull(annotation1, "注解应存在于 TestModel 上");
        assertNotNull(annotation2, "注解应存在于 TestModelWithCustomNameField 上");
        assertNotEquals(annotation1.nameField(), annotation2.nameField(),
                "不同类上的注解属性值可以不同");
    }

    // 测试用的模型类
    @DynamicHeaderMapping
    static class TestModel {
        private String name;
        private String value;
    }

    @DynamicHeaderMapping(nameField = "displayName")
    static class TestModelWithCustomNameField {
        private String displayName;
        private String value;
    }

    @DynamicHeaderMapping(headerLevel = 3)
    static class TestModelWithCustomHeaderLevel {
        private String name;
        private String value;
    }

    @DynamicHeaderMapping(headerLevel = 1)
    static class TestModelWithMinHeaderLevel {
        private String name;
    }

    @DynamicHeaderMapping(headerLevel = 10)
    static class TestModelWithMaxHeaderLevel {
        private String name;
    }

    @DynamicHeaderMapping(includeFields = {"field1", "field2", "field3"})
    static class TestModelWithIncludeFields {
        private String field1;
        private String field2;
        private String field3;
        private String field4;
    }

    @DynamicHeaderMapping(excludeFields = {"internalId", "createDate"})
    static class TestModelWithExcludeFields {
        private String internalId;
        private String createDate;
        private String name;
    }

    @DynamicHeaderMapping(
            nameField = "label",
            headerLevel = 2,
            includeFields = {"code", "value"},
            excludeFields = {"id", "timestamp"}
    )
    static class TestModelWithAllProperties {
        private String id;
        private String code;
        private String label;
        private String value;
        private String timestamp;
    }
}