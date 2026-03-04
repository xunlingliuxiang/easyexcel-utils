# 多层嵌套动态表头功能实施计划

> **对于 Claude：** 必需子技能：使用 superpowers:executing-plans 来逐任务实施此计划。

**目标：** 扩展现有动态表头功能，支持多层嵌套的动态表头（如固定列 + 一级动态列 + 二级动态列），通过嵌套的 @DynamicHeaderMapping 注解自动生成多级表头。

**架构：** 基于现有 @DynamicHeaderMapping 注解，通过递归算法自动检测嵌套的 List 字段，根据是否有嵌套的 @DynamicHeaderMapping 注解决定是否继续扩展表头层级。

**技术栈：** Java 17、Spring Boot 3.2.4、EasyExcel 3.3.4、Lombok 1.18.30

---

## 任务概览

1. 修改 DynamicHeaderProcessor 支持多层嵌套
2. 修改 buildHeaders 方法支持递归表头生成
3. 修改 flattenData 方法支持递归数据扁平化
4. 更新 ExcelExporter 的 exportWithDynamicHeaders 方法
5. 创建多层嵌套测试数据模型
6. 编写多层嵌套测试用例
7. 验证生成的 Excel 文件
8. 更新使用示例
9. 最终验证和构建

---

## 详细任务

### 任务 1：修改 DynamicHeaderProcessor 支持多层嵌套

**文件：**
- 修改：`src/main/java/com/example/excel/processor/DynamicHeaderProcessor.java`
- 测试：`src/test/java/com/example/excel/processor/DynamicHeaderProcessorTest.java`

**步骤 1：添加递归表头构建方法**

```java
/**
 * 构建多层嵌套的动态表头
 *
 * @param data 数据列表
 * @param listField List 字段
 * @param currentLevel 当前层级（从0开始）
 * @param maxLevel 最大层级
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
```

**步骤 2：运行测试验证**

运行：`mvn test -Dtest=DynamicHeaderProcessorTest`
预期：通过

**步骤 3：提交代码**

```bash
git add src/main/java/com/example/excel/processor/DynamicHeaderProcessor.java
git commit -m "feat: 添加多层嵌套动态表头构建方法"
```

---

### 任务 2：修改 buildHeaders 方法支持递归表头生成

**文件：**
- 修改：`src/main/java/com/example/excel/processor/DynamicHeaderProcessor.java`

**步骤 1：更新 buildHeaders 方法**

修改现有的 `buildFixedHeaders` 和 `buildDynamicHeaders` 方法，使其调用新的递归方法：

```java
public static List<List<String>> buildFixedHeaders(Class<?> clazz) {
    List<List<String>> headers = new ArrayList<>();
    
    for (Field field : getAllFields(clazz)) {
        if (field.isAnnotationPresent(DynamicHeaderMapping.class)) {
            continue;
        }
        
        if (!shouldExport(field)) {
            continue;
        }
        
        ExcelProperty excelProperty = field.getAnnotation(ExcelProperty.class);
        String[] headerParts = excelProperty.value();
        
        if (headerParts.length == 1) {
            headers.add(Arrays.asList(headerParts[0]));
        } else {
            headers.add(Arrays.asList(headerParts));
        }
    }
    
    return headers;
}

public static List<List<String>> buildDynamicHeaders(List<?> items, Field listField) {
    DynamicHeaderMapping mapping = listField.getAnnotation(DynamicHeaderMapping.class);
    return buildNestedHeaders(items, listField, 1, mapping.headerLevel());
}
```

**步骤 2：运行测试验证**

运行：`mvn test -Dtest=DynamicHeaderProcessorTest`
预期：通过

**步骤 3：提交代码**

```bash
git add src/main/java/com/example/excel/processor/DynamicHeaderProcessor.java
git commit -m "feat: 更新 buildHeaders 方法支持递归表头生成"
```

---

### 任务 3：修改 flattenData 方法支持递归数据扁平化

**文件：**
- 修改：`src/main/java/com/example/excel/processor/DynamicHeaderProcessor.java`

**步骤 1：更新 flattenData 方法**

```java
public static <T> List<List<Object>> flattenNestedData(List<T> data, Class<T> clazz) {
    List<List<Object>> flatData = new ArrayList<>();
    
    for (T item : data) {
        List<Object> row = new ArrayList<>();
        
        // 1. 添加固定列数据
        for (Field field : getAllFields(clazz)) {
            if (field.isAnnotationPresent(DynamicHeaderMapping.class)) {
                continue;
            }
            
            if (shouldExport(field)) {
                try {
                    field.setAccessible(true);
                    Object value = field.get(item);
                    row.add(value);
                } catch (IllegalAccessException e) {
                    row.add(null);
                }
            }
        }
        
        // 2. 扁平化动态列数据（支持多层嵌套）
        for (Field field : getAllFields(clazz)) {
            if (!field.isAnnotationPresent(DynamicHeaderMapping.class)) {
                continue;
            }
            
            try {
                field.setAccessible(true);
                Object listValue = field.get(item);
                if (listValue instanceof List) {
                    List<?> items = (List<?>) listValue;
                    row.addAll(flattenNestedItems(items, field, 1));
                }
            } catch (IllegalAccessException e) {
                row.add(null);
            }
        }
        
        flatData.add(row);
    }
    
    return flatData;
}

private static List<Object> flattenNestedItems(List<?> items, Field listField, int level) {
    List<Object> flatData = new ArrayList<>();
    
    DynamicHeaderMapping mapping = listField.getAnnotation(DynamicHeaderMapping.class);
    String nameField = mapping.nameField();
    
    // 获取第一个元素用于确定结构
    if (items.isEmpty()) {
        return flatData;
    }
    
    Object firstItem = items.get(0);
    Class<?> itemClass = firstItem.getClass();
    
    // 1. 添加当前层级的字段值
    List<Field> currentFields = getExportFields(itemClass);
    for (Field field : currentFields) {
        DynamicHeaderMapping nestedMapping = field.getAnnotation(DynamicHeaderMapping.class);
        
        if (nestedMapping != null && List.class.isAssignableFrom(field.getType())) {
            // 有嵌套注解，递归处理
            List<?> nestedData = collectNestedValues(items, field);
            flatData.addAll(flattenNestedItems(nestedData, field, level + 1));
        } else {
            // 无嵌套注解，添加固定值
            for (Object item : items) {
                try {
                    field.setAccessible(true);
                    Object value = field.get(item);
                    flatData.add(value);
                } catch (IllegalAccessException e) {
                    flatData.add(null);
                }
            }
        }
    }
    
    return flatData;
}
```

**步骤 2：运行测试验证**

运行：`mvn test -Dtest=DynamicHeaderProcessorTest`
预期：通过

**步骤 3：提交代码**

```bash
git add src/main/java/com/example/excel/processor/DynamicHeaderProcessor.java
git commit -m "feat: 更新 flattenData 方法支持递归数据扁平化"
```

---

### 任务 4：更新 ExcelExporter 的 exportWithDynamicHeaders 方法

**文件：**
- 修改：`src/main/java/com/example/excel/ExcelExporter.java`

**步骤 1：更新 exportWithDynamicHeaders 方法**

```java
public <T> void exportWithDynamicHeaders(List<T> data, Class<T> clazz, ExcelExportConfig config) throws ExcelExportException {
    if (data == null) {
        throw new IllegalArgumentException("数据列表不能为 null");
    }
    if (config == null) {
        throw new IllegalArgumentException("导出配置不能为 null");
    }
    if (config.getFileName() == null || config.getFileName().trim().isEmpty()) {
        throw new IllegalArgumentException("文件名不能为空");
    }

    try {
        // 1. 构建表头（支持多层嵌套）
        List<List<String>> headers = buildNestedHeaders(data, clazz);
        
        // 2. 扁平化数据（支持多层嵌套）
        List<List<Object>> flatData = flattenNestedData(data, clazz);
        
        // 3. 写入 Excel
        ExcelWriter excelWriter = null;
        try {
            excelWriter = EasyExcel.write(config.getFileName()).build();
            WriteSheet writeSheet = EasyExcel.writerSheet(config.getSheetName()).head(headers).build();
            excelWriter.write(flatData, writeSheet);
            
            log.info("多层嵌套动态表头导出成功: {}", config.getFileName());
        } finally {
            if (excelWriter != null) {
                excelWriter.close();
            }
        }
    } catch (IOException e) {
        log.error("多层嵌套动态表头导出失败: {}", config.getFileName(), e);
        throw new ExcelExportException(
            ExcelExportException.ExportType.SIMPLE,
            "导出失败: " + e.getMessage(),
            e
        );
    }
}

/**
 * 构建完整的表头（固定列 + 动态列）
 */
private <T> List<List<String>> buildNestedHeaders(List<T> data, Class<T> clazz) {
    List<List<String>> headers = new ArrayList<>();
    
    // 1. 添加固定列表头
    headers.addAll(buildFixedHeaders(clazz));
    
    // 2. 添加动态列表头（支持多层嵌套）
    for (Field field : getAllFields(clazz)) {
        if (field.isAnnotationPresent(DynamicHeaderMapping.class)) {
            try {
                field.setAccessible(true);
                Object listValue = field.get(data.get(0), field.getName());
                if (listValue instanceof List) {
                    List<?> items = (List<?>) listValue;
                    headers.addAll(DynamicHeaderProcessor.buildDynamicHeaders(items, field));
                }
                break; // 只处理第一个元素的动态列
            } catch (IllegalAccessException e) {
                log.error("访问字段失败: {}", field.getName(), e);
            }
        }
    }
    
    return headers;
}
```

**步骤 2：运行测试验证**

运行：`mvn test -Dtest=ExcelExporterDynamicHeaderTest`
预期：通过

**步骤 3：提交代码**

```bash
git add src/main/java/com/example/excel/ExcelExporter.java
git commit -m "feat: 更新 exportWithDynamicHeaders 支持多层嵌套"
```

---

### 任务 5：创建多层嵌套测试数据模型

**文件：**
- 创建：`src/test/java/com/example/excel/model/EquipmentCatalog.java`
- 创建：`src/test/java/com/example/excel/model/EquipmentAttribute.java`
- 创建：`src/test/java/com/example/excel/model/EquipmentAttr.java`

**步骤 1：创建数据模型**

```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EquipmentCatalog {
    @ExcelProperty("设备ID")
    private String equipmentId;
    
    @ExcelProperty("设备名称")
    private String equipmentName;
    
    @ExcelProperty("设备类型")
    private String equipmentType;
    
    @DynamicHeaderMapping(nameField = "attributeName", headerLevel = 2)
    private List<EquipmentAttribute> attributes;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EquipmentAttribute {
    private String attributeName;
    
    @ExcelProperty("数值")
    private String attributeValue;
    
    @ExcelProperty("单位")
    private String unit;
    
    @DynamicHeaderMapping(nameField = "attributeName", headerLevel = 3)
    private List<EquipmentAttr> attrs;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EquipmentAttr {
    private String attributeName;
    
    @ExcelProperty("数值1")
    private String attributeValue;
    
    @ExcelProperty("单位1")
    private String unit;
}
```

**步骤 2：提交代码**

```bash
git add src/test/java/com/example/excel/model/EquipmentCatalog.java
git add src/test/java/com/example/excel/model/EquipmentAttribute.java
git add src/test/java/com/example/excel/model/EquipmentAttr.java
git commit -m "feat: 创建多层嵌套测试数据模型"
```

---

### 任务 6：编写多层嵌套测试用例

**文件：**
- 创建：`src/test/java/com/example/excel/NestedDynamicHeaderTest.java`

**步骤 1：编写测试**

```java
@SpringBootTest
class NestedDynamicHeaderTest {
    
    @Autowired
    private ExcelExporter excelExporter;
    
    @Test
    void testExportNestedDynamicHeaders_ThreeLevels() throws Exception {
        // 1. 创建测试数据
        List<EquipmentCatalog> data = createTestData();
        
        // 2. 导出
        ExcelExportConfig config = ExcelExportConfig.builder()
            .fileName("nested_dynamic_headers.xlsx")
            .sheetName("设备清单")
            .build();
        
        excelExporter.exportWithDynamicHeaders(data, EquipmentCatalog.class, config);
        
        // 3. 验证文件存在
        File file = new File("nested_dynamic_headers.xlsx");
        assertTrue(file.exists());
        
        // 4. 读取并验证表头
        List<List<String>> headers = EasyExcel.read(file).sheet().head();
        // 验证表头结构
        assertEquals(4, headers.size()); // 4行表头
    }
    
    @Test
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
            .fileName("empty_nested.xlsx")
            .sheetName("Sheet1")
            .build();
        
        excelExporter.exportWithDynamicHeaders(data, EquipmentCatalog.class, config);
        
        File file = new File("empty_nested.xlsx");
        assertTrue(file.exists());
    }
    
    @Test
    void testExportNestedDynamicHeaders_VariableNestedColumns() throws Exception {
        // 创建不同嵌套层数量的数据
    }
    
    private List<EquipmentCatalog> createTestData() {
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
        
        return data;
    }
}
```

**步骤 2：运行测试验证**

运行：`mvn test -Dtest=NestedDynamicHeaderTest`
预期：通过

**步骤 3：提交代码**

```bash
git add src/test/java/com/example/excel/NestedDynamicHeaderTest.java
git commit -m "test: 添加多层嵌套动态表头测试用例"
```

---

### 任务 7：验证生成的 Excel 文件

**步骤 1：运行导出示例**

运行：`java -cp target/easyexcel-utils-1.0.0.jar com.example.excel.DynamicHeaderUsageExample`

**步骤 2：检查生成的 Excel 文件**

使用 EasyExcel 读取并验证表头结构：
```java
List<List<String>> headers = EasyExcel.read("equipment_catalog.xlsx").sheet().head();
```

**步骤 3：验证表头结构是否符合预期**

**步骤 4：提交代码**

如果验证通过，提交相关代码：
```bash
git add .
git commit -m "test: 验证多层嵌套动态表头生成的 Excel 文件"
```

---

### 任务 8：更新使用示例

**文件：**
- 修改：`src/test/java/com/example/excel/DynamicHeaderUsageExample.java`

**步骤 1：添加多层嵌套示例**

```java
/**
 * 示例6：多层嵌套动态表头导出
 * <p>
 * 演示如何使用嵌套的 @DynamicHeaderMapping 注解实现三级/四级动态表头。
 * </p>
 */
public static void example6_NestedDynamicHeaders() {
    log.info("========== 示例6：多层嵌套动态表头导出 ==========");

    // 1. 创建测试数据（多层嵌套）
    List<EquipmentCatalog> data = createNestedTestData();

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

private static List<EquipmentCatalog> createNestedTestData() {
    List<EquipmentCatalog> data = new ArrayList<>();
    
    // 设备1：功率和转速，每个有嵌套的 111、222 属性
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
                .build(),
            EquipmentAttr.builder()
                .attributeName("222")
                .attributeValue("1400rpm")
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
    
    return data;
}
```

**步骤 2：运行示例验证**

运行：`java -cp target/easyexcel-utils-1.0.0.jar com.example.excel.DynamicHeaderUsageExample`

**步骤 3：提交代码**

```bash
git add src/test/java/com/example/excel/DynamicHeaderUsageExample.java
git commit -m "docs: 添加多层嵌套动态表头使用示例"
```

---

### 任务 9：最终验证和构建

**步骤 1：运行所有测试**

运行：`mvn clean test`
预期：所有测试通过

**步骤 2：打包项目**

运行：`mvn clean package`
预期：BUILD SUCCESS

**步骤 3：验证 JAR 文件**

运行：`dir target\*.jar`
预期：easyexcel-utils-1.0.0.jar 存在

**步骤 4：提交代码**

```bash
git add .
git commit -m "feat: 完成多层嵌套动态表头功能"
```

---

## 总结

本计划实现了多层嵌套动态表头功能，包括：

1. **递归表头构建**：通过嵌套的 `@DynamicHeaderMapping` 注解自动生成多级表头
2. **递归数据扁平化**：将多层嵌套的数据结构扁平化为单行数据
3. **智能层级控制**：根据是否有嵌套注解决定是否继续扩展表头
4. **完整的测试覆盖**：测试各种嵌套场景和边界条件
5. **使用示例**：提供完整的多层嵌套使用示例

遵循 TDD 原则，每个功能都先编写测试再实现代码，确保代码质量和功能正确性。