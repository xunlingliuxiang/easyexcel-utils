package com.example.excel.processor;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.example.excel.annotation.DynamicHeaderMapping;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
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
     * </p>
     *
     * @param clazz 数据类
     * @return 固定列的表头列表，每个表头是一个多级表头的列表
     */
    public static List<List<String>> buildFixedHeaders(Class<?> clazz) {
        List<List<String>> headers = new ArrayList<>();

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
            for (String part : headerParts) {
                headerList.add(part);
            }

            headers.add(headerList);
        }

        return headers;
    }

    /**
     * 构建动态列表头
     * <p>
     * 根据动态列的数据生成多级表头结构。
     * 支持多层嵌套的动态表头，通过递归调用 buildNestedHeaders 实现。
     * </p>
     *
     * @param items    动态列数据列表
     * @param listField 标记为 @DynamicHeaderMapping 的字段
     * @return 动态列的表头列表
     */
    public static List<List<String>> buildDynamicHeaders(List<?> items, Field listField) {
        DynamicHeaderMapping mapping = listField.getAnnotation(DynamicHeaderMapping.class);
        return buildNestedHeaders(items, listField, 1, mapping.headerLevel());
    }

    /**
     * 字段缓存，避免重复查找
     */
    private static final Map<String, Field> FIELD_CACHE = new ConcurrentHashMap<>();

    /**
     * 获取并缓存 nameField
     */
    private static Field getCachedNameField(Class<?> clazz, String nameFieldName) {
        String cacheKey = clazz.getName() + "." + nameFieldName;
        return FIELD_CACHE.computeIfAbsent(cacheKey, k -> {
            List<Field> fields = getAllFields(clazz);
            return fields.stream()
                    .filter(f -> f.getName().equals(nameFieldName))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException(
                            "未找到 nameField: " + nameFieldName + " 在类: " + clazz.getName()));
        });
    }

    /**
     * 构建排序 key
     */
    private static String buildSortKey(Object nameValue, int headerLevel) {
        return nameValue.toString() + "0xjava" + headerLevel;
    }

    /**
     * 收集 nameField 值到排序模板（带去重）
     */
    private static void collectNameFieldValues(List<?> items, Field nameField, 
            LinkedHashMap<String, Integer> sortTemplate, int headerLevel) {
        try {
            nameField.setAccessible(true);
            for (Object item : items) {
                Object nameValue = nameField.get(item);
                String sortKey = buildSortKey(nameValue, headerLevel);
                // 只添加不存在的值
                if (!sortTemplate.containsKey(sortKey)) {
                    sortTemplate.put(sortKey, sortTemplate.size());
                }
            }
        } catch (IllegalAccessException e) {
            log.error("收集 nameField 值失败", e);
            throw new RuntimeException(e);
        }
    }

    /**
     * 扁平化数据
     * <p>
     * 将包含动态列的数据对象扁平化为单行数据。
     * 固定列数据在前，动态列数据在后。
     * 支持多层嵌套的动态列数据。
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
        // 使用 LinkedHashMap 保证顺序，同时提供 O(1) 查找
        LinkedHashMap<String, Integer> sortTemplate = new LinkedHashMap<>();

        for (T item : data) {
            List<Object> row = new ArrayList<>();

            // 1. 扁平化固定列和动态列（合并处理）
            for (Field field : getAllFields(clazz)) {
                if (field.isAnnotationPresent(DynamicHeaderMapping.class)) {
                    // 处理动态列
                    row.addAll(processDynamicField(item, field, firstElement, sortTemplate));
                    continue;
                }

                // 处理固定列
                if (shouldExport(field)) {
                    row.add(getFieldValueSafely(field, item));
                }
            }

            flatData.add(row);
        }

        return flatData;
    }

    /**
     * 处理动态列字段
     */
    private static List<Object> processDynamicField(Object item, Field field, 
            Object firstElement, LinkedHashMap<String, Integer> sortTemplate) {
        try {
            field.setAccessible(true);
            Object listValue = field.get(item);
            DynamicHeaderMapping mapping = field.getAnnotation(DynamicHeaderMapping.class);

            if (listValue instanceof List) {
                List<?> items = (List<?>) listValue;
                
                // 处理空列表
                if (items.isEmpty()) {
                    return Collections.emptyList();
                }
                
                // 第一次遇到时，收集排序模板
                if (sortTemplate.isEmpty()) {
                    Field nameField = getCachedNameField(items.get(0).getClass(), mapping.nameField());
                    collectNameFieldValues(items, nameField, sortTemplate, mapping.headerLevel());
                }

                return flattenNestedItems(items, field, 1, mapping.headerLevel(), sortTemplate);
            } else {
                // 如果不是列表，根据第一个元素的结构添加 null
                return createNullPlaceholders(firstElement, field);
            }
        } catch (IllegalAccessException e) {
            log.error("访问动态列字段失败: {}", field.getName(), e);
            return Collections.singletonList(null);
        }
    }

    /**
     * 创建 null 占位符
     */
    private static List<Object> createNullPlaceholders(Object firstElement, Field field) {
        Object firstListValue;
        try {
            field.setAccessible(true);
            firstListValue = field.get(firstElement);
        } catch (IllegalAccessException e) {
            log.error("访问第一个元素失败: {}", field.getName(), e);
            return Collections.singletonList(null);
        }

        if (firstListValue instanceof List) {
            List<?> firstItems = (List<?>) firstListValue;
            if (!firstItems.isEmpty()) {
                int nullCount = calculateDynamicFieldCount(firstItems, field);
                return Collections.nCopies(nullCount, null);
            }
        }
        return Collections.singletonList(null);
    }

    /**
     * 安全地获取字段值
     */
    private static Object getFieldValueSafely(Field field, Object item) {
        try {
            field.setAccessible(true);
            return field.get(item);
        } catch (IllegalAccessException e) {
            log.error("访问字段失败: {}", field.getName(), e);
            return null;
        }
    }

//    /**
//     * 扁平化动态列数据
//     * <p>
//     * 用于向后兼容，调用 flattenNestedItems 方法。
//     * </p>
//     *
//     * @param items     动态列数据列表
//     * @param listField 动态列字段
//     * @return 扁平化后的动态列数据
//     */
//    private static List<Object> flattenDynamicItems(List<?> items, Field listField) {
//        DynamicHeaderMapping mapping = listField.getAnnotation(DynamicHeaderMapping.class);
//        return flattenNestedItems(items, listField, 1, mapping.headerLevel());
//    }

    /**
     * 递归扁平化嵌套的动态列数据
     *
     * @param items         动态列数据列表
     * @param listField     动态列字段
     * @param currentLevel  当前层级
     * @param maxLevel      最大层级
     * @param sortTemplate  排序模板
     * @return 扁平化后的动态列数据
     */
    private static List<Object> flattenNestedItems(List<?> items, Field listField, 
            int currentLevel, int maxLevel, LinkedHashMap<String, Integer> sortTemplate) {
        List<Object> flatData = new ArrayList<>();

        if (items == null || items.isEmpty()) {
            return flatData;
        }

        DynamicHeaderMapping mapping = listField.getAnnotation(DynamicHeaderMapping.class);
        String nameFieldName = mapping.nameField();

        Class<?> itemClass = items.get(0).getClass();
        List<Field> exportFields = getExportFields(itemClass).stream()
                .filter(f -> !f.getName().equals(nameFieldName))
                .toList();

        // 获取并缓存 nameField
        Field nameField = getCachedNameField(itemClass, nameFieldName);
        nameField.setAccessible(true);

        // 按照排序模板对 items 进行排序
        List<?> sortedItems = sortItemsByTemplate(items, nameField, mapping.headerLevel(), sortTemplate);

        // 处理每个 item
        for (Object item : sortedItems) {
            for (Field field : exportFields) {
                DynamicHeaderMapping nestedMapping = field.getAnnotation(DynamicHeaderMapping.class);

                if (nestedMapping != null && List.class.isAssignableFrom(field.getType()) 
                        && currentLevel < maxLevel) {
                    // 有嵌套注解，递归处理
                    processNestedField(item, field, nestedMapping, currentLevel, sortTemplate, flatData);
                } else {
                    // 无嵌套注解，添加固定值
                    flatData.add(getFieldValueSafely(field, item));
                }
            }
        }

        return flatData;
    }

    /**
     * 按照排序模板对 items 进行排序
     */
    private static List<?> sortItemsByTemplate(List<?> items, Field nameField, 
            int headerLevel, LinkedHashMap<String, Integer> sortTemplate) {
        try {
            // 预计算排序索引，避免重复计算
            List<IndexedItem> indexedItems = new ArrayList<>(items.size());
            for (Object item : items) {
                Object nameValue = nameField.get(item);
                String sortKey = buildSortKey(nameValue, headerLevel);
                Integer index = sortTemplate.get(sortKey);
                indexedItems.add(new IndexedItem(item, index != null ? index : sortTemplate.size()));
            }

            // 按索引排序
            indexedItems.sort(Comparator.comparingInt(IndexedItem::index));

            // 提取排序后的 items
            return indexedItems.stream()
                    .map(IndexedItem::item)
                    .collect(Collectors.toList());
        } catch (IllegalAccessException e) {
            log.error("排序 items 失败", e);
            throw new RuntimeException(e);
        }
    }

    /**
     * 处理嵌套字段
     */
    private static void processNestedField(Object item, Field field, 
            DynamicHeaderMapping nestedMapping, int currentLevel, 
            LinkedHashMap<String, Integer> sortTemplate, List<Object> flatData) {
        try {
            field.setAccessible(true);
            Object listValue = field.get(item);

            if (listValue instanceof List) {
                List<?> nestedData = (List<?>) listValue;
                
                // 处理空列表
                if (nestedData.isEmpty()) {
                    return;
                }
                
                // 收集嵌套数据的 nameField 值到排序模板
                Field nestedNameField = getCachedNameField(
                        nestedData.get(0).getClass(), nestedMapping.nameField());
                collectNameFieldValues(nestedData, nestedNameField, 
                        sortTemplate, nestedMapping.headerLevel());

                // 递归处理嵌套数据
                flatData.addAll(flattenNestedItems(
                        nestedData,
                        field,
                        currentLevel + 1,
                        nestedMapping.headerLevel(),
                        sortTemplate
                ));
            }
        } catch (IllegalAccessException e) {
            log.error("访问嵌套字段失败: {}", field.getName(), e);
        }
    }

    /**
     * 带索引的包装类，用于排序
     */
    private static record IndexedItem(Object item, int index) {}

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
     * 对于无嵌套注解的字段，生成固定表头。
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

        // 获取要导出的字段（排除 nameField）
        List<Field> exportFields = getExportFields(itemClass);
        List<Field> fieldsWithoutNameField = exportFields.stream()
                .filter(f -> !f.getName().equals(nameField))
                .collect(Collectors.toList());

        // 为每个 item 构建表头
        for (Object item : data) {
            String itemName = getFieldValue(item, nameField);

            for (Field field : fieldsWithoutNameField) {
                ExcelProperty excelProperty = field.getAnnotation(ExcelProperty.class);
                String headerName = excelProperty.value()[0];

                // 检查是否有嵌套的 @DynamicHeaderMapping 注解
                DynamicHeaderMapping nestedMapping = field.getAnnotation(DynamicHeaderMapping.class);

                if (nestedMapping != null && List.class.isAssignableFrom(field.getType()) && currentLevel < maxLevel) {
                    // 有嵌套注解，递归生成嵌套表头
                    try {
                        field.setAccessible(true);
                        Object listValue = field.get(item);
                        if (listValue instanceof List) {
                            List<?> nestedData = (List<?>) listValue;
                            List<List<String>> nestedHeaders = buildNestedHeaders(
                                    nestedData,
                                    field,
                                    currentLevel + 1,
                                    nestedMapping.headerLevel()
                            );
                            // 为嵌套表头添加前缀
                            for (List<String> nestedHeader : nestedHeaders) {
                                List<String> prefixedHeader = new ArrayList<>();
                                prefixedHeader.add(itemName);
                                prefixedHeader.addAll(nestedHeader);
                                headers.add(prefixedHeader);
                            }
                        }
                    } catch (IllegalAccessException e) {
                        log.warn("无法访问字段: {}", field.getName(), e);
                    }
                } else {
                    // 无嵌套注解，生成固定表头
                    List<String> headerList = new ArrayList<>();
                    headerList.add(itemName);
                    headerList.add(headerName);
                    headers.add(headerList);
                }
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