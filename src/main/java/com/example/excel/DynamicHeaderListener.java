package com.example.excel;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.metadata.data.ReadCellData;
import com.example.excel.annotation.DynamicHeaderMapping;
import com.example.excel.config.ExcelImportConfig;
import com.example.excel.model.ExcelError;
import com.example.excel.model.ExcelImportResult;
import com.example.excel.processor.DynamicHeaderProcessor;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Field;
import java.util.*;

/**
 * 动态表头导入监听器
 * <p>
 * 用于监听动态表头 Excel 数据的读取过程，收集成功数据和错误信息。
 * 支持固定列和动态列混合的二级表头结构的数据解析。
 * </p>
 *
 * @param <T> 数据类型
 * @author easyexcel-utils
 * @since 1.0.0
 */
@Slf4j
public class DynamicHeaderListener<T> extends AnalysisEventListener<Map<Integer, String>> {

    /**
     * 成功数据列表
     */
    private final List<T> successData;

    /**
     * 错误信息列表
     */
    private final List<ExcelError> errors;

    /**
     * 导入配置
     */
    private final ExcelImportConfig config;

    /**
     * 数据类型
     */
    private final Class<T> clazz;

    /**
     * 固定列字段列表
     */
    private final List<Field> fixedFields;

    /**
     * 动态列字段
     */
    private Field dynamicField;

    /**
     * 动态列项类型
     */
    private Class<?> dynamicItemType;

    /**
     * 动态列项字段列表
     */
    private final List<Field> dynamicItemFields;

    /**
     * 动态列名称字段
     */
    private String dynamicNameField;

    /**
     * 表头映射：列索引 -> 字段
     */
    private final Map<Integer, Field> columnFieldMap;

    /**
     * 动态列表头映射：列索引 -> (动态列名称, 字段)
     */
    private final Map<Integer, Map.Entry<String, Field>> dynamicColumnMap;

    /**
     * 第一级表头缓存
     */
    private final Map<Integer, String> firstLevelHeaders;

    /**
     * 第二级表头缓存
     */
    private final Map<Integer, String> secondLevelHeaders;

    /**
     * 是否遇到错误
     */
    private boolean hasError = false;

    /**
     * 构造函数
     *
     * @param clazz  数据类型
     * @param config 导入配置
     */
    public DynamicHeaderListener(Class<T> clazz, ExcelImportConfig config) {
        this.clazz = clazz;
        this.config = config;
        this.successData = new ArrayList<>();
        this.errors = new ArrayList<>();
        this.fixedFields = new ArrayList<>();
        this.dynamicItemFields = new ArrayList<>();
        this.columnFieldMap = new LinkedHashMap<>();
        this.dynamicColumnMap = new LinkedHashMap<>();
        this.firstLevelHeaders = new LinkedHashMap<>();
        this.secondLevelHeaders = new LinkedHashMap<>();

        // 初始化字段信息
        initializeFields();

        // 预先构建映射关系（基于 @ExcelProperty 的 index 属性）
        buildColumnMappings();
    }

    /**
     * 初始化字段信息
     */
    private void initializeFields() {
        List<Field> allFields = DynamicHeaderProcessor.getAllFields(clazz);

        // 分类字段：固定列和动态列
        for (Field field : allFields) {
            if (field.isAnnotationPresent(DynamicHeaderMapping.class)) {
                dynamicField = field;
                DynamicHeaderMapping mapping = field.getAnnotation(DynamicHeaderMapping.class);
                dynamicNameField = mapping.nameField();

                // 获取动态列项的字段
                if (List.class.isAssignableFrom(field.getType())) {
                    // 尝试获取泛型类型
                    try {
                        java.lang.reflect.ParameterizedType genericType =
                                (java.lang.reflect.ParameterizedType) field.getGenericType();
                        Class<?> itemType = (Class<?>) genericType.getActualTypeArguments()[0];
                        dynamicItemType = itemType;

                        // 获取动态列项的字段（排除 nameField）
                        List<Field> itemFields = DynamicHeaderProcessor.getAllFields(itemType);
                        for (Field itemField : itemFields) {
                            if (DynamicHeaderProcessor.shouldExport(itemField) &&
                                    !itemField.getName().equals(dynamicNameField)) {
                                dynamicItemFields.add(itemField);
                            }
                        }

                        // 按照 @ExcelProperty 的 index 属性排序
                        dynamicItemFields.sort((f1, f2) -> {
                            int index1 = f1.getAnnotation(com.alibaba.excel.annotation.ExcelProperty.class).index();
                            int index2 = f2.getAnnotation(com.alibaba.excel.annotation.ExcelProperty.class).index();
                            return Integer.compare(index1, index2);
                        });
                    } catch (Exception e) {
                        log.error("获取动态列项类型失败", e);
                    }
                }
            } else if (DynamicHeaderProcessor.shouldExport(field)) {
                fixedFields.add(field);
            }
        }

        // 按照 @ExcelProperty 的 index 属性排序固定列字段
        fixedFields.sort((f1, f2) -> {
            int index1 = f1.getAnnotation(com.alibaba.excel.annotation.ExcelProperty.class).index();
            int index2 = f2.getAnnotation(com.alibaba.excel.annotation.ExcelProperty.class).index();
            return Integer.compare(index1, index2);
        });
    }

    /**
     * 构建列映射关系
     * <p>
     * 基于 @ExcelProperty 的 index 属性构建列索引与字段的映射关系。
     * </p>
     */
    private void buildColumnMappings() {
        System.out.println("构建列映射关系");
        System.out.println("固定列字段数量: " + fixedFields.size());

        // 固定列映射 - 按照 @ExcelProperty 的 index 属性映射
        for (Field field : fixedFields) {
            com.alibaba.excel.annotation.ExcelProperty excelProperty =
                    field.getAnnotation(com.alibaba.excel.annotation.ExcelProperty.class);
            int index = excelProperty.index();
            columnFieldMap.put(index, field);
            System.out.println("固定列映射: 列" + index + " -> 字段" + field.getName());
        }

        // 动态列映射 - 在实际读取数据时，动态列从固定列之后开始
        // 这里不需要预先构建，因为在读取数据时需要根据表头来确定动态列的名称
        System.out.println("列映射构建完成");
    }

    /**
     * 解析表头
     * <p>
     * 根据二级表头结构，建立列索引与字段的映射关系。
     * </p>
     *
     * @param headMap 表头映射
     * @param context 上下文
     */
    @Override
    public void invokeHead(Map<Integer, ReadCellData<?>> headMap, AnalysisContext context) {
        int rowIndex = context.readRowHolder().getRowIndex();
        System.out.println("=== invokeHead called, rowIndex: " + rowIndex + ", headMap size: " + headMap.size() + " ===");
        headMap.forEach((k, v) -> System.out.println("  Header[" + k + "]: '" + v.getStringValue() + "'"));

        // 根据配置中的表头行数判断是否为二级表头
        int headRowNumber = config.getHeadRowNumber();
        System.out.println("headRowNumber: " + headRowNumber);

        if (headRowNumber >= 2) {
            System.out.println("进入二级表头逻辑");
            // 二级表头
            if (rowIndex == 0) {
                System.out.println("处理第一级表头");
                // 第一级表头 - 累积所有列
                headMap.forEach((k, v) -> {
                    if (v.getStringValue() != null) {
                        firstLevelHeaders.put(k, v.getStringValue());
                    }
                });
                System.out.println("第一级表头: " + firstLevelHeaders);
            } else if (rowIndex == 1) {
                System.out.println("处理第二级表头");
                // 第二级表头 - 累积所有列
                headMap.forEach((k, v) -> {
                    if (v.getStringValue() != null) {
                        secondLevelHeaders.put(k, v.getStringValue());
                    }
                });
                System.out.println("第二级表头: " + secondLevelHeaders);
                // 解析两级表头并建立映射
                parseTwoLevelHeaders();
            } else {
                System.out.println(" rowIndex >= 2，跳过");
            }
        } else {
            System.out.println("进入单级表头逻辑");
            // 单级表头，按固定列处理
            columnFieldMap.clear();
            dynamicColumnMap.clear();
            parseSingleLevelHeaders(headMap);
        }
    }

    /**
     * 解析二级表头
     */
    private void parseTwoLevelHeaders() {
        System.out.println("开始解析二级表头");
        System.out.println("第一级表头: " + firstLevelHeaders);
        System.out.println("第二级表头: " + secondLevelHeaders);

        // 动态列映射
        if (dynamicField != null && dynamicItemFields != null) {
            int dynamicColumnCount = dynamicItemFields.size();
            System.out.println("动态列字段数量: " + dynamicColumnCount);

            // 从固定列之后开始，每 dynamicColumnCount 列对应一个动态项
            int currentColumn = fixedFields.size();
            while (currentColumn < firstLevelHeaders.size()) {
                // 获取第一级表头（动态列名称）
                String dynamicColumnName = firstLevelHeaders.get(currentColumn);
                if (dynamicColumnName != null && !dynamicColumnName.trim().isEmpty()) {
                    System.out.println("发现动态列名称: '" + dynamicColumnName + "', 起始列: " + currentColumn);

                    // 为该动态列的每个字段建立映射
                    for (int j = 0; j < dynamicColumnCount && (currentColumn + j) < firstLevelHeaders.size(); j++) {
                        if (j < dynamicItemFields.size()) {
                            Field field = dynamicItemFields.get(j);
                            Map.Entry<String, Field> entry =
                                    new AbstractMap.SimpleEntry<>(dynamicColumnName, field);
                            dynamicColumnMap.put(currentColumn + j, entry);
                            System.out.println("动态列映射: 列" + (currentColumn + j) + " -> ('" +
                                    dynamicColumnName + "', " + field.getName() +
                                    ") (二级表头: '" + secondLevelHeaders.get(currentColumn + j) + "')");
                        }
                    }
                }

                currentColumn += dynamicColumnCount;
            }
        }

        System.out.println("表头解析完成，固定列映射数: " + columnFieldMap.size() +
                ", 动态列映射数: " + dynamicColumnMap.size());
    }

    /**
     * 解析单级表头
     *
     * @param headMap 表头映射
     */
    private void parseSingleLevelHeaders(Map<Integer, ReadCellData<?>> headMap) {
        // 单级表头，只处理固定列
        for (int i = 0; i < fixedFields.size() && i < headMap.size(); i++) {
            columnFieldMap.put(i, fixedFields.get(i));
        }
    }

    /**
     * 每一条数据解析都会调用
     *
     * @param data    一行数据（Map形式）
     * @param context 上下文
     */
    @Override
    public void invoke(Map<Integer, String> data, AnalysisContext context) {
        try {
            int rowIndex = context.readRowHolder().getRowIndex();
            int headRowNumber = config.getHeadRowNumber();

            System.out.println("=== invoke called, rowIndex: " + rowIndex + ", headRowNumber: " + headRowNumber + " ===");
            data.forEach((k, v) -> System.out.println("  Data[" + k + "]: " + v));

            // 收集表头信息（表头行也会触发 invoke）
            if (rowIndex < headRowNumber) {
                System.out.println("  收集表头信息");
                if (rowIndex == 0) {
                    // 第一级表头
                    data.forEach((k, v) -> {
                        if (v != null && !v.trim().isEmpty()) {
                            firstLevelHeaders.put(k, v);
                        }
                    });
                    System.out.println("  第一级表头: " + firstLevelHeaders);
                } else if (rowIndex == 1) {
                    // 第二级表头
                    data.forEach((k, v) -> {
                        if (v != null && !v.trim().isEmpty()) {
                            secondLevelHeaders.put(k, v);
                        }
                    });
                    System.out.println("  第二级表头: " + secondLevelHeaders);
                    // 解析两级表头并建立映射
                    parseTwoLevelHeaders();
                }
                return;
            }

            // 跳过空行
            if (isEmptyRow(data)) {
                log.debug("跳过空行，行索引: {}", rowIndex);
                return;
            }

            // 解析数据
            T entity = parseRowData(data, rowIndex);

            if (entity != null) {
                successData.add(entity);
                log.debug("读取数据成功，行索引: {}", rowIndex);
            }

        } catch (Exception e) {
            int rowIndex = context.readRowHolder().getRowIndex();
            log.error("读取数据失败，行索引: {}", rowIndex, e);

            // 如果严格校验模式，抛出异常
            if (config.isStrictValidation()) {
                throw new RuntimeException("读取数据失败，行索引: " + rowIndex, e);
            }

            // 记录错误
            ExcelError error = new ExcelError();
            error.setRowIndex(rowIndex);
            error.setMessage("读取数据失败: " + e.getMessage());
            errors.add(error);
            hasError = true;
        }
    }

    /**
     * 解析行数据
     *
     * @param data     行数据
     * @param rowIndex 行索引
     * @return 解析后的实体对象
     */
    private T parseRowData(Map<Integer, String> data, int rowIndex) throws Exception {
        // 创建实体对象
        T entity = clazz.getDeclaredConstructor().newInstance();

        // 解析固定列
        for (Map.Entry<Integer, Field> entry : columnFieldMap.entrySet()) {
            Integer columnIndex = entry.getKey();
            Field field = entry.getValue();

            if (data.containsKey(columnIndex)) {
                String value = data.get(columnIndex);
                setFieldValue(entity, field, value);
            }
        }

        // 解析动态列
        if (dynamicField != null && dynamicItemFields != null) {
            // 如果动态列映射为空，尝试从数据中推断
            if (dynamicColumnMap.isEmpty()) {
                buildDynamicColumnMappingFromData(data);
            }

            if (!dynamicColumnMap.isEmpty()) {
                List<Object> dynamicItems = parseDynamicColumns(data);
                dynamicField.setAccessible(true);
                dynamicField.set(entity, dynamicItems);
            }
        }

        return entity;
    }

    /**
     * 从数据行构建动态列映射
     *
     * @param data 数据行
     */
    private void buildDynamicColumnMappingFromData(Map<Integer, String> data) {
        if (dynamicItemFields.isEmpty()) {
            return;
        }

        int dynamicColumnCount = dynamicItemFields.size();
        int currentColumn = fixedFields.size();
        int dynamicItemIndex = 0;

        while (currentColumn < data.size()) {
            // 获取第一级表头（动态列名称）- 这里我们使用索引作为名称
            String dynamicColumnName = "动态列" + (dynamicItemIndex + 1);

            // 为该动态列的每个字段建立映射
            for (int j = 0; j < dynamicColumnCount && (currentColumn + j) < data.size(); j++) {
                if (j < dynamicItemFields.size()) {
                    Field field = dynamicItemFields.get(j);
                    Map.Entry<String, Field> entry =
                            new AbstractMap.SimpleEntry<>(dynamicColumnName, field);
                    dynamicColumnMap.put(currentColumn + j, entry);
                }
            }

            currentColumn += dynamicColumnCount;
            dynamicItemIndex++;
        }

        System.out.println("从数据构建动态列映射: " + dynamicColumnMap.size() + " 列");
    }

    /**
     * 解析动态列数据
     *
     * @param data 行数据
     * @return 动态列数据列表
     */
    private List<Object> parseDynamicColumns(Map<Integer, String> data) throws Exception {
        if (dynamicItemType == null || dynamicColumnMap.isEmpty()) {
            return new ArrayList<>();
        }

        // 按动态列名称分组
        Map<String, Map<Field, String>> dynamicDataMap = new LinkedHashMap<>();

        for (Map.Entry<Integer, Map.Entry<String, Field>> entry : dynamicColumnMap.entrySet()) {
            Integer columnIndex = entry.getKey();
            Map.Entry<String, Field> columnInfo = entry.getValue();
            String dynamicColumnName = columnInfo.getKey();
            Field field = columnInfo.getValue();

            if (data.containsKey(columnIndex)) {
                String value = data.get(columnIndex);

                dynamicDataMap.computeIfAbsent(dynamicColumnName, k -> new LinkedHashMap<>());
                dynamicDataMap.get(dynamicColumnName).put(field, value);
            }
        }

        // 构建动态列项列表
        List<Object> dynamicItems = new ArrayList<>();
        for (Map.Entry<String, Map<Field, String>> entry : dynamicDataMap.entrySet()) {
            String dynamicColumnName = entry.getKey();
            Map<Field, String> fieldValues = entry.getValue();

            Object item = dynamicItemType.getDeclaredConstructor().newInstance();

            // 设置 nameField - 如果动态列名称是自动生成的（如"动态列1"），则设置为空字符串
            if (dynamicColumnName.startsWith("动态列")) {
                // 尝试从firstLevelHeaders获取实际的名称
                String actualName = firstLevelHeaders.values().stream()
                        .skip(dynamicItems.size())
                        .findFirst()
                        .orElse("");
                Field nameField = dynamicItemType.getDeclaredField(dynamicNameField);
                nameField.setAccessible(true);
                nameField.set(item, actualName);
            } else {
                Field nameField = dynamicItemType.getDeclaredField(dynamicNameField);
                nameField.setAccessible(true);
                nameField.set(item, dynamicColumnName);
            }

            // 设置其他字段
            for (Map.Entry<Field, String> fieldValue : fieldValues.entrySet()) {
                Field field = fieldValue.getKey();
                String value = fieldValue.getValue();
                setFieldValue(item, field, value);
            }

            dynamicItems.add(item);
        }

        return dynamicItems;
    }

    /**
     * 设置字段值
     *
     * @param obj   对象
     * @param field 字段
     * @param value 值（字符串形式）
     */
    private void setFieldValue(Object obj, Field field, String value) {
        try {
            field.setAccessible(true);

            if (value == null || value.trim().isEmpty()) {
                field.set(obj, null);
                return;
            }

            Class<?> fieldType = field.getType();

            if (fieldType == String.class) {
                field.set(obj, value);
            } else if (fieldType == Integer.class || fieldType == int.class) {
                field.set(obj, Integer.parseInt(value));
            } else if (fieldType == Long.class || fieldType == long.class) {
                field.set(obj, Long.parseLong(value));
            } else if (fieldType == Double.class || fieldType == double.class) {
                field.set(obj, Double.parseDouble(value));
            } else if (fieldType == Float.class || fieldType == float.class) {
                field.set(obj, Float.parseFloat(value));
            } else if (fieldType == Boolean.class || fieldType == boolean.class) {
                field.set(obj, Boolean.parseBoolean(value));
            } else {
                // 其他类型，尝试直接设置
                field.set(obj, value);
            }
        } catch (Exception e) {
            log.error("设置字段值失败: {} = {}", field.getName(), value, e);
        }
    }

    /**
     * 判断行是否为空
     *
     * @param data 行数据
     * @return 如果为空返回 true，否则返回 false
     */
    private boolean isEmptyRow(Map<Integer, String> data) {
        if (data == null || data.isEmpty()) {
            return true;
        }

        for (String value : data.values()) {
            if (value != null && !value.trim().isEmpty()) {
                return false;
            }
        }

        return true;
    }

    /**
     * 所有数据解析完成调用
     *
     * @param context 上下文
     */
    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        log.info("所有数据解析完成，成功: {}, 失败: {}", successData.size(), errors.size());
    }

    /**
     * 异常处理
     *
     * @param exception 异常
     * @param context   上下文
     */
    @Override
    public void onException(Exception exception, AnalysisContext context) {
        int rowIndex = context.readRowHolder().getRowIndex();
        log.error("解析异常，行索引: {}", rowIndex, exception);

        // 如果严格校验模式，抛出异常
        if (config.isStrictValidation()) {
            throw new RuntimeException("解析异常，行索引: " + rowIndex, exception);
        }

        // 记录错误
        ExcelError error = new ExcelError();
        error.setRowIndex(rowIndex);
        error.setMessage("解析异常: " + exception.getMessage());
        errors.add(error);
        hasError = true;
    }

    /**
     * 获取成功数据列表
     *
     * @return 成功数据列表
     */
    public List<T> getSuccessData() {
        return new ArrayList<>(successData);
    }

    /**
     * 获取错误信息列表
     *
     * @return 错误信息列表
     */
    public List<ExcelError> getErrors() {
        return new ArrayList<>(errors);
    }

    /**
     * 是否有错误
     *
     * @return 如果有错误返回 true，否则返回 false
     */
    public boolean hasError() {
        return hasError;
    }

    /**
     * 获取导入结果
     *
     * @return 导入结果
     */
    public ExcelImportResult<T> getImportResult() {
        return new ExcelImportResult<>(successData, errors);
    }
}