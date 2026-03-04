package com.example.excel.processor;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.example.excel.annotation.DynamicHeaderMapping;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 动态表头处理器
 * <p>
 * 负责处理动态表头的生成、解析和数据扁平化等核心功能。
 * 支持固定列和动态列混合的二级表头结构。
 * </p>
 *
 * @author easyexcel-utils
 * @since 1.0.0
 */
@Slf4j
public class DynamicHeaderProcessor {

    /**
     * 获取类及其父类的所有字段
     *
     * @param clazz 要获取字段的类
     * @return 包含类及其父类所有字段的列表
     */
    public static List<Field> getAllFields(Class<?> clazz) {
        List<Field> fields = new ArrayList<>();
        Class<?> currentClass = clazz;

        while (currentClass != null && currentClass != Object.class) {
            fields.addAll(Arrays.asList(currentClass.getDeclaredFields()));
            currentClass = currentClass.getSuperclass();
        }

        return fields;
    }

    /**
     * 判断字段是否应该导出
     * <p>
     * 规则：
     * 1. 如果有 @ExcelIgnore 注解，不导出
     * 2. 如果有 @ExcelProperty 注解，导出
     * 3. 否则不导出
     * </p>
     *
     * @param field 要判断的字段
     * @return true 表示应该导出，false 表示不应该导出
     */
    public static boolean shouldExport(Field field) {
        // 如果有 @ExcelIgnore，不导出（优先级最高）
        if (field.isAnnotationPresent(ExcelIgnore.class)) {
            return false;
        }

        // 如果有 @ExcelProperty，导出
        if (field.isAnnotationPresent(ExcelProperty.class)) {
            return true;
        }

        // 否则不导出
        return false;
    }

    /**
     * 构建固定列表头
     * <p>
     * 跳过标记为 @DynamicHeaderMapping 的字段，只构建普通字段的表头。
     * 支持多级表头（@ExcelProperty 的 value 数组）。
     * 对于动态表头模式，固定列使用 "固定信息" 作为第一级表头。
     * </p>
     *
     * @param clazz 数据类
     * @return 固定列的表头列表，每个表头是一个多级表头的列表
     */
    public static List<List<String>> buildFixedHeaders(Class<?> clazz) {
        List<List<String>> headers = new ArrayList<>();

        // 检查是否有动态列
        boolean hasDynamicColumn = false;
        for (Field field : getAllFields(clazz)) {
            if (field.isAnnotationPresent(DynamicHeaderMapping.class)) {
                hasDynamicColumn = true;
                break;
            }
        }

        for (Field field : getAllFields(clazz)) {
            // 跳过动态列字段
            if (field.isAnnotationPresent(DynamicHeaderMapping.class)) {
                continue;
            }

            // 跳过不应该导出的字段
            if (!shouldExport(field)) {
                continue;
            }

            ExcelProperty excelProperty = field.getAnnotation(ExcelProperty.class);
            String[] headerParts = excelProperty.value();

            // 构建表头列表
            List<String> headerList = new ArrayList<>();

            // 如果有动态列，固定列需要第一级表头
            if (hasDynamicColumn && headerParts.length == 1) {
                headerList.add("基本信息");
                headerList.add(headerParts[0]);
            } else {
                for (String part : headerParts) {
                    headerList.add(part);
                }
            }

            headers.add(headerList);
        }

        return headers;
    }

    /**
     * 构建动态列表头
     * <p>
     * 根据动态列的数据生成二级表头结构。
     * 第一级表头使用 nameField 指定的字段值，第二级表头使用 @ExcelProperty 的值。
     * </p>
     *
     * @param items    动态列数据列表
     * @param listField 标记为 @DynamicHeaderMapping 的字段
     * @return 动态列的表头列表
     */
    public static List<List<String>> buildDynamicHeaders(List<?> items, Field listField) {
        DynamicHeaderMapping mapping = listField.getAnnotation(DynamicHeaderMapping.class);
        String nameField = mapping.nameField();

        List<List<String>> headers = new ArrayList<>();

        if (items == null || items.isEmpty()) {
            return headers;
        }

        Class<?> itemClass = items.get(0).getClass();
        List<Field> itemFields = getAllFields(itemClass);

        // 获取要导出的字段（排除 nameField）
        List<Field> exportFields = itemFields.stream()
                .filter(DynamicHeaderProcessor::shouldExport)
                .filter(f -> !f.getName().equals(nameField))
                .collect(Collectors.toList());

        // 为每个 item 构建表头
        for (Object item : items) {
            String itemName = getFieldValue(item, nameField);

            for (Field field : exportFields) {
                ExcelProperty excelProperty = field.getAnnotation(ExcelProperty.class);
                String headerName = excelProperty.value()[0];

                // 构建二级表头
                List<String> headerList = new ArrayList<>();
                headerList.add(itemName);
                headerList.add(headerName);

                headers.add(headerList);
            }
        }

        return headers;
    }

    /**
     * 扁平化数据
     * <p>
     * 将包含动态列的数据对象扁平化为单行数据。
     * 固定列数据在前，动态列数据在后。
     * </p>
     *
     * @param data  数据列表
     * @param clazz 数据类
     * @param <T>   数据类型
     * @return 扁平化后的数据列表
     */
    public static <T> List<List<Object>> flattenData(List<T> data, Class<T> clazz) {
        List<List<Object>> flatData = new ArrayList<>();

        if (data == null || data.isEmpty()) {
            return flatData;
        }

        // 获取第一个元素以确定动态列结构
        T firstElement = data.get(0);

        for (T item : data) {
            List<Object> row = new ArrayList<>();

            // 1. 扁平化固定列
            for (Field field : getAllFields(clazz)) {
                if (field.isAnnotationPresent(DynamicHeaderMapping.class)) {
                    continue;
                }

                if (!shouldExport(field)) {
                    continue;
                }

                try {
                    field.setAccessible(true);
                    Object value = field.get(item);
                    row.add(value);
                } catch (IllegalAccessException e) {
                    log.error("访问字段失败: {}", field.getName(), e);
                    row.add(null);
                }
            }

            // 2. 扁平化动态列
            for (Field field : getAllFields(clazz)) {
                if (!field.isAnnotationPresent(DynamicHeaderMapping.class)) {
                    continue;
                }

                try {
                    field.setAccessible(true);
                    Object listValue = field.get(item);

                    if (listValue instanceof List) {
                        List<?> items = (List<?>) listValue;
                        row.addAll(flattenDynamicItems(items, field));
                    } else {
                        // 如果不是列表，根据第一个元素的结构添加 null
                        Object firstListValue = field.get(firstElement);
                        if (firstListValue instanceof List) {
                            List<?> firstItems = (List<?>) firstListValue;
                            if (!firstItems.isEmpty()) {
                                // 计算需要添加的 null 数量
                                int nullCount = calculateDynamicFieldCount(firstItems, field);
                                for (int i = 0; i < nullCount; i++) {
                                    row.add(null);
                                }
                            }
                        } else {
                            row.add(null);
                        }
                    }
                } catch (IllegalAccessException e) {
                    log.error("访问动态列字段失败: {}", field.getName(), e);
                    row.add(null);
                }
            }

            flatData.add(row);
        }

        return flatData;
    }

    /**
     * 扁平化动态列数据
     *
     * @param items     动态列数据列表
     * @param listField 动态列字段
     * @return 扁平化后的动态列数据
     */
    private static List<Object> flattenDynamicItems(List<?> items, Field listField) {
        DynamicHeaderMapping mapping = listField.getAnnotation(DynamicHeaderMapping.class);
        String nameField = mapping.nameField();

        List<Object> flatData = new ArrayList<>();

        if (items == null || items.isEmpty()) {
            return flatData;
        }

        Class<?> itemClass = items.get(0).getClass();
        List<Field> itemFields = getAllFields(itemClass);

        // 获取要导出的字段（排除 nameField）
        List<Field> exportFields = itemFields.stream()
                .filter(DynamicHeaderProcessor::shouldExport)
                .filter(f -> !f.getName().equals(nameField))
                .collect(Collectors.toList());

        for (Object item : items) {
            for (Field field : exportFields) {
                try {
                    field.setAccessible(true);
                    Object value = field.get(item);
                    flatData.add(value);
                } catch (IllegalAccessException e) {
                    log.error("访问动态项字段失败: {}", field.getName(), e);
                    flatData.add(null);
                }
            }
        }

        return flatData;
    }

    /**
     * 计算动态列的字段数量
     *
     * @param items     动态列数据列表
     * @param listField 动态列字段
     * @return 字段数量
     */
    private static int calculateDynamicFieldCount(List<?> items, Field listField) {
        if (items == null || items.isEmpty()) {
            return 0;
        }

        DynamicHeaderMapping mapping = listField.getAnnotation(DynamicHeaderMapping.class);
        String nameField = mapping.nameField();

        Class<?> itemClass = items.get(0).getClass();
        List<Field> itemFields = getAllFields(itemClass);

        // 计算每个 item 的字段数（排除 nameField）
        long fieldCount = itemFields.stream()
                .filter(DynamicHeaderProcessor::shouldExport)
                .filter(f -> !f.getName().equals(nameField))
                .count();

        return (int) (fieldCount * items.size());
    }

    /**
     * 获取字段值
     *
     * @param obj       对象
     * @param fieldName 字段名
     * @return 字段值（字符串形式）
     */
    private static String getFieldValue(Object obj, String fieldName) {
        try {
            Field field = obj.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            Object value = field.get(obj);
            return value != null ? value.toString() : "";
        } catch (NoSuchFieldException e) {
            log.warn("字段不存在: {}", fieldName, e);
            return "";
        } catch (IllegalAccessException e) {
            log.error("访问字段失败: {}", fieldName, e);
            return "";
        }
    }

    /**
     * 构建多层嵌套的动态表头
     * <p>
     * 递归生成多层嵌套的动态表头结构。
     * 对于有嵌套 @DynamicHeaderMapping 注解的字段，继续生成下一级表头。
     * 对于无嵌套注解的字段，生成固定表头（后面填空）。
     * </p>
     *
     * @param data        数据列表
     * @param listField   List 字段
     * @param currentLevel 当前层级（从0开始）
     * @param maxLevel    最大层级
     * @return 表头列表
     */
    public static List<List<String>> buildNestedHeaders(List<?> data, Field listField, int currentLevel, int maxLevel) {
        List<List<String>> headers = new ArrayList<>();

        if (data == null || data.isEmpty()) {
            return headers;
        }

        DynamicHeaderMapping mapping = listField.getAnnotation(DynamicHeaderMapping.class);
        String nameField = mapping.nameField();

        // 获取第一个元素用于确定结构
        Object firstItem = data.get(0);
        Class<?> itemClass = firstItem.getClass();

        // 1. 为每个动态项生成第一级表头
        for (Object item : data) {
            String nameValue = getFieldValue(item, nameField);
            List<String> headerRow = new ArrayList<>();

            // 添加固定列的空占位
            for (int i = 0; i < currentLevel; i++) {
                headerRow.add("");
            }

            headerRow.add(nameValue);
            headers.add(headerRow);
        }

        // 2. 获取当前层级的字段
        List<Field> currentFields = getExportFields(itemClass);

        // 3. 为每个字段生成第二级表头
        for (Field field : currentFields) {
            ExcelProperty excelProperty = field.getAnnotation(ExcelProperty.class);
            if (excelProperty == null) {
                continue;
            }

            String[] headerParts = excelProperty.value();
            String headerName = headerParts[headerParts.length - 1];

            // 检查是否有嵌套的 @DynamicHeaderMapping 注解
            DynamicHeaderMapping nestedMapping = field.getAnnotation(DynamicHeaderMapping.class);

            if (nestedMapping != null && List.class.isAssignableFrom(field.getType())) {
                // 有嵌套注解，递归生成嵌套表头
                List<?> nestedData = collectNestedValues(data, field);
                List<List<String>> nestedHeaders = buildNestedHeaders(
                        nestedData,
                        field,
                        currentLevel + 1,
                        nestedMapping.headerLevel()
                );
                headers.addAll(nestedHeaders);
            } else {
                // 无嵌套注解，生成固定表头（后面填空）
                List<String> headerRow = new ArrayList<>();
                for (int i = 0; i < currentLevel + 1; i++) {
                    headerRow.add("");
                }
                headerRow.add(headerName);
                headers.add(headerRow);
            }
        }

        return headers;
    }

    /**
     * 收集嵌套的动态列数据
     *
     * @param data  数据列表
     * @param field 要收集的字段
     * @return 嵌套数据列表
     */
    private static List<?> collectNestedValues(List<?> data, Field field) {
        List<Object> nestedValues = new ArrayList<>();

        for (Object item : data) {
            try {
                field.setAccessible(true);
                Object listValue = field.get(item);
                if (listValue instanceof List) {
                    nestedValues.addAll((List<?>) listValue);
                }
            } catch (IllegalAccessException e) {
                log.warn("无法访问字段: {}", field.getName(), e);
            }
        }

        return nestedValues;
    }

    /**
     * 获取要导出的字段列表
     *
     * @param clazz 类
     * @return 要导出的字段列表
     */
    private static List<Field> getExportFields(Class<?> clazz) {
        List<Field> fields = getAllFields(clazz);
        return fields.stream()
                .filter(DynamicHeaderProcessor::shouldExport)
                .collect(Collectors.toList());
    }
}