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
     * 层级结构，记录每个 sortKey 对应的子级 sortKey 列表
     * Key: 父级的 sortKey，Value: 子级的 sortKey 列表（按顺序）
     */
    private static final Map<String, List<String>> HIERARCHY_CACHE = new ConcurrentHashMap<>();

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
     * 递归收集所有层级的 nameField 值到排序模板
     * 基于第一行数据构建完整的排序模板
     */
    private static void collectAllNameFieldValuesRecursively(List<?> items, Field listField, 
            LinkedHashMap<String, Integer> sortTemplate, int currentLevel, int maxLevel) {
        // 清空层级缓存，确保每次导出都是全新的
        HIERARCHY_CACHE.clear();
        collectAllNameFieldValuesRecursivelyInternal(items, listField, sortTemplate, currentLevel, maxLevel, null);
    }

    /**
     * 递归收集所有层级的 nameField 值到排序模板（内部方法，带父级 sortKey）
     */
    private static void collectAllNameFieldValuesRecursivelyInternal(List<?> items, Field listField, 
            LinkedHashMap<String, Integer> sortTemplate, int currentLevel, int maxLevel, String parentSortKey) {
        if (items == null || items.isEmpty()) {
            return;
        }

        DynamicHeaderMapping mapping = listField.getAnnotation(DynamicHeaderMapping.class);
        String nameFieldName = mapping.nameField();
        int headerLevel = mapping.headerLevel();

        Class<?> itemClass = items.get(0).getClass();
        List<Field> exportFields = getExportFields(itemClass).stream()
                .filter(f -> !f.getName().equals(nameFieldName))
                .toList();

        // 获取并缓存 nameField
        Field nameField = getCachedNameField(itemClass, nameFieldName);
        nameField.setAccessible(true);

        // 收集当前层级的 nameField 值，并记录层级关系
        List<String> currentLevelKeys = new ArrayList<>();
        for (Object item : items) {
            try {
                Object nameValue = nameField.get(item);
                String sortKey = buildSortKey(nameValue, headerLevel);
                // 只添加不存在的值到 sortTemplate
                if (!sortTemplate.containsKey(sortKey)) {
                    sortTemplate.put(sortKey, sortTemplate.size());
                    log.debug("添加当前层级 key: {} (headerLevel={}, parent={})", sortKey, headerLevel, parentSortKey);
                }
                // 无论是否已存在于 sortTemplate，都添加到 currentLevelKeys 以记录层级关系
                currentLevelKeys.add(sortKey);
            } catch (IllegalAccessException e) {
                log.error("获取 nameField 值失败", e);
            }
        }

        // 记录层级关系：parentSortKey -> 当前层级的所有 key
        if (parentSortKey != null && !currentLevelKeys.isEmpty()) {
            HIERARCHY_CACHE.put(parentSortKey, currentLevelKeys);
        }

        // 递归处理嵌套列表
        if (currentLevel < maxLevel) {
            for (Field field : exportFields) {
                DynamicHeaderMapping nestedMapping = field.getAnnotation(DynamicHeaderMapping.class);

                if (nestedMapping != null && List.class.isAssignableFrom(field.getType())) {
                    // 对于每个 item，收集其嵌套列表的 nameField 值
                    for (Object item : items) {
                        try {
                            field.setAccessible(true);
                            Object listValue = field.get(item);

                            if (listValue instanceof List && !((List<?>) listValue).isEmpty()) {
                                List<?> nestedData = (List<?>) listValue;
                                
                                // 获取当前 item 的 sortKey
                                Object nameValue = nameField.get(item);
                                String currentSortKey = buildSortKey(nameValue, headerLevel);
                                
                                log.debug("递归处理嵌套列表: field={}, nestedData.size={}, parentKey={}", 
                                        field.getName(), nestedData.size(), currentSortKey);
                                collectAllNameFieldValuesRecursivelyInternal(
                                        nestedData,
                                        field,
                                        sortTemplate,
                                        currentLevel + 1,
                                        nestedMapping.headerLevel(),
                                        currentSortKey
                                );
                            }
                        } catch (IllegalAccessException e) {
                            log.error("访问嵌套字段失败: {}", field.getName(), e);
                        }
                    }
                }
            }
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
                    log.debug("处理空列表: field={}", field.getName());
                    return Collections.emptyList();
                }
                
                // 第一次遇到时，递归收集所有层级的 nameField 值到排序模板
                if (sortTemplate.isEmpty()) {
                    log.debug("开始收集完整的排序模板，基于第一行数据");
                    collectAllNameFieldValuesRecursively(items, field, sortTemplate, 1, mapping.headerLevel());
                    log.debug("完整的排序模板构建完成，包含 {} 个 key: {}", sortTemplate.size(), sortTemplate.keySet());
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
        return flattenNestedItemsInternal(items, listField, currentLevel, maxLevel, sortTemplate, null, null);
    }

    /**
     * 递归扁平化嵌套的动态列数据（内部方法）
     *
     * @param items            动态列数据列表
     * @param listField        动态列字段
     * @param currentLevel     当前层级
     * @param maxLevel         最大层级
     * @param sortTemplate     排序模板
     * @param parentSortKey    父级的 sortKey（用于过滤）
     * @param allowedNextKeys  允许处理的下一层级 key 列表（从排序模板收集）
     * @return 扁平化后的动态列数据
     */
    private static List<Object> flattenNestedItemsInternal(List<?> items, Field listField, 
            int currentLevel, int maxLevel, LinkedHashMap<String, Integer> sortTemplate, 
            String parentSortKey, List<String> allowedNextKeys) {
        List<Object> flatData = new ArrayList<>();

        if (items == null || items.isEmpty()) {
            return flatData;
        }

        DynamicHeaderMapping mapping = listField.getAnnotation(DynamicHeaderMapping.class);
        String nameFieldName = mapping.nameField();
        int headerLevel = mapping.headerLevel();

        Class<?> itemClass = items.get(0).getClass();
        List<Field> exportFields = getExportFields(itemClass).stream()
                .filter(f -> !f.getName().equals(nameFieldName))
                .toList();

        // 获取并缓存 nameField
        Field nameField = getCachedNameField(itemClass, nameFieldName);
        nameField.setAccessible(true);

        // 将当前行的 items 转换为 Map，方便查找
        Map<String, Object> itemMap = new LinkedHashMap<>();
        try {
            for (Object item : items) {
                Object nameValue = nameField.get(item);
                String sortKey = buildSortKey(nameValue, headerLevel);
                itemMap.put(sortKey, item);
            }
        } catch (IllegalAccessException e) {
            log.error("构建 itemMap 失败", e);
            throw new RuntimeException(e);
        }

        // 构建当前层级应该处理的 sortKey 列表
        String currentLevelSuffix = "0xjava" + headerLevel;
        List<String> keysToProcess;
        
        if (allowedNextKeys != null && !allowedNextKeys.isEmpty()) {
            // 有指定的 key 列表，只处理这些 key
            keysToProcess = allowedNextKeys;
        } else {
            // 没有指定的 key 列表，处理所有当前层级的 key
            keysToProcess = new ArrayList<>();
            for (Map.Entry<String, Integer> entry : sortTemplate.entrySet()) {
                String sortKey = entry.getKey();
                if (sortKey.endsWith(currentLevelSuffix)) {
                    keysToProcess.add(sortKey);
                }
            }
        }

        // 按照排序模板的顺序遍历，确保缺失的列填充 null
        for (String sortKey : keysToProcess) {
            Object item = itemMap.get(sortKey);

            if (item == null) {
                // 当前行缺失这个 nameField 值，填充 null
                addNullsForMissingItem(exportFields, currentLevel, maxLevel, flatData, sortTemplate, sortKey);
            } else {
                // 当前行存在这个 nameField 值，填充其数据
                addItemDataInternal(item, exportFields, currentLevel, maxLevel, listField, sortTemplate, flatData, sortKey);
            }
        }

        return flatData;
    }

    /**
     * 为缺失的列填充 null
     */
    private static void addNullsForMissingItem(List<Field> exportFields, int currentLevel, 
            int maxLevel, List<Object> flatData, LinkedHashMap<String, Integer> sortTemplate, String parentSortKey) {
        for (Field field : exportFields) {
            DynamicHeaderMapping nestedMapping = field.getAnnotation(DynamicHeaderMapping.class);

            if (nestedMapping != null && List.class.isAssignableFrom(field.getType()) 
                    && currentLevel < maxLevel) {
                // 有嵌套列表，递归处理：当前行缺失，所以所有子级都填充 null
                log.debug("缺失的列有嵌套列表，递归填充 null");
                fillNullsForNestedFields(field, currentLevel, maxLevel, sortTemplate, flatData, parentSortKey);
            } else {
                // 无嵌套列表，直接填充 null
                flatData.add(null);
                log.debug("填充 null");
            }
        }
    }

    /**
     * 为现有列填充数据
     */
    private static void addItemData(Object item, List<Field> exportFields, int currentLevel, 
            int maxLevel, Field listField, LinkedHashMap<String, Integer> sortTemplate, 
            List<Object> flatData) {
        addItemDataInternal(item, exportFields, currentLevel, maxLevel, listField, sortTemplate, flatData, null);
    }

    /**
     * 为现有列填充数据（内部方法）
     */
    private static void addItemDataInternal(Object item, List<Field> exportFields, int currentLevel, 
            int maxLevel, Field listField, LinkedHashMap<String, Integer> sortTemplate, 
            List<Object> flatData, String parentSortKey) {
        for (Field field : exportFields) {
            DynamicHeaderMapping nestedMapping = field.getAnnotation(DynamicHeaderMapping.class);

            if (nestedMapping != null && List.class.isAssignableFrom(field.getType()) 
                    && currentLevel < maxLevel) {
                // 有嵌套列表，递归处理
                log.debug("处理嵌套列表字段: {}", field.getName());
                processNestedFieldInternal(item, field, nestedMapping, currentLevel, sortTemplate, flatData, parentSortKey);
            } else {
                // 无嵌套列表，添加固定值
                Object value = getFieldValueSafely(field, item);
                flatData.add(value);
                log.debug("添加字段值: {} = {}", field.getName(), value);
            }
        }
    }

    /**
     * 为嵌套列表字段填充 null
     */
    private static void fillNullsForNestedFields(Field field, int currentLevel, 
            int maxLevel, LinkedHashMap<String, Integer> sortTemplate, List<Object> flatData, String parentSortKey) {
        DynamicHeaderMapping nestedMapping = field.getAnnotation(DynamicHeaderMapping.class);

        // 从 HIERARCHY_CACHE 中获取属于当前父级的子级 key 列表
        List<String> nextLevelKeys = HIERARCHY_CACHE.getOrDefault(parentSortKey, Collections.emptyList());

        // 获取嵌套对象的导出字段（不包括 nameField）
        String nameFieldName = nestedMapping.nameField();
        Class<?> nestedClass = getNestedItemClass(field);
        if (nestedClass != null) {
            List<Field> nestedExportFields = getExportFields(nestedClass).stream()
                    .filter(f -> !f.getName().equals(nameFieldName))
                    .toList();

            // 对于每个下一层级的 key，为每个字段填充 null
            for (String key : nextLevelKeys) {
                for (Field nestedField : nestedExportFields) {
                    DynamicHeaderMapping deeperMapping = nestedField.getAnnotation(DynamicHeaderMapping.class);

                    if (deeperMapping != null && List.class.isAssignableFrom(nestedField.getType()) 
                            && currentLevel + 1 < maxLevel) {
                        // 还有更深的嵌套，继续递归填充 null
                        fillNullsForNestedFields(nestedField, currentLevel + 1, maxLevel, sortTemplate, flatData, key);
                    } else {
                        // 没有更深的嵌套，填充 null
                        flatData.add(null);
                    }
                }
            }
        }
    }

    /**
     * 获取嵌套列表中元素的类类型
     */
    private static Class<?> getNestedItemClass(Field field) {
        try {
            java.lang.reflect.ParameterizedType genericType = (java.lang.reflect.ParameterizedType) field.getGenericType();
            java.lang.reflect.Type[] typeArguments = genericType.getActualTypeArguments();
            if (typeArguments.length > 0 && typeArguments[0] instanceof Class) {
                return (Class<?>) typeArguments[0];
            }
        } catch (Exception e) {
            log.error("获取嵌套元素类类型失败: {}", field.getName(), e);
        }
        return null;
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
        processNestedFieldInternal(item, field, nestedMapping, currentLevel, sortTemplate, flatData, null);
    }

    /**
     * 处理嵌套字段（内部方法，带父级路径）
     */
    private static void processNestedFieldInternal(Object item, Field field, 
            DynamicHeaderMapping nestedMapping, int currentLevel, 
            LinkedHashMap<String, Integer> sortTemplate, List<Object> flatData, String parentSortKey) {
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

                // 从 HIERARCHY_CACHE 中获取属于当前父级的子级 key 列表
                List<String> allowedNextKeys = HIERARCHY_CACHE.getOrDefault(parentSortKey, Collections.emptyList());

                // 递归处理嵌套数据
                flatData.addAll(flattenNestedItemsInternal(
                        nestedData,
                        field,
                        currentLevel + 1,
                        nestedMapping.headerLevel(),
                        sortTemplate,
                        parentSortKey,
                        allowedNextKeys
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