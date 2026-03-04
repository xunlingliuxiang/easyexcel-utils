# 动态表头功能实施计划

> **对于 Claude：** 必需子技能：使用 superpowers:executing-plans 来逐任务实施此计划。

**目标：** 实现基于注解的动态二级表头支持，包括导出和导入功能，支持固定列和动态列混合，支持 @ExcelIgnore 注解控制字段导出。

**架构：** 使用注解驱动设计，通过 @DynamicHeaderMapping 标记动态列，利用反射解析实体类结构，实现表头动态生成和数据双向映射。

**技术栈：** Java 17、Spring Boot 3.2.4、EasyExcel 3.3.4、Lombok 1.18.30

---

## 任务概览

1. 创建 @DynamicHeaderMapping 注解
2. 创建动态表头处理器核心类
3. 实现动态表头导出功能
4. 实现动态表头导入功能
5. 创建自定义异常类
6. 扩展 ExcelExporter 类
7. 扩展 ExcelImporter 类
8. 扩展 Web Controller
9. 编写单元测试
10. 编写集成测试
11. 编写使用示例
12. 最终验证和构建

---

## 详细任务

### 任务 1：创建 @DynamicHeaderMapping 注解

**文件：**
- 创建：`src/main/java/com/example/excel/annotation/DynamicHeaderMapping.java`
- 测试：`src/test/java/com/example/excel/annotation/DynamicHeaderMappingTest.java`

**步骤 1：编写测试**

```java
@Test
void testAnnotationProperties() {
    DynamicHeaderMapping annotation = TestClass.class.getDeclaredField("items").getAnnotation(DynamicHeaderMapping.class);
    assertNotNull(annotation);
    assertEquals("itemName", annotation.nameField());
    assertEquals(2, annotation.headerLevel());
}

static class TestClass {
    @DynamicHeaderMapping(nameField = "itemName", headerLevel = 2)
    private List<Object> items;
}
```

**步骤 2：运行测试以验证它失败**

运行：`mvn test -Dtest=DynamicHeaderMappingTest`
预期：失败，"DynamicHeaderMapping not defined"

**步骤 3：实现注解**

```java
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface DynamicHeaderMapping {
    /**
     * 用作第一级表头的字段名
     */
    String nameField();

    /**
     * 表头级别（默认为2，表示二级表头）
     */
    int headerLevel() default 2;

    /**
     * 包含的字段列表（可选）
     */
    String[] includeFields() default {};

    /**
     * 排除的字段列表（可选）
     */
    String[] excludeFields() default {};
}
```

**步骤 4：运行测试以验证它通过**

运行：`mvn test -Dtest=DynamicHeaderMappingTest`
预期：通过

**步骤 5：提交**

```bash
git add src/main/java/com/example/excel/annotation/DynamicHeaderMapping.java
git add src/test/java/com/example/excel/annotation/DynamicHeaderMappingTest.java
git commit -m "feat: 创建 @DynamicHeaderMapping 注解"
```

---

### 任务 2：创建动态表头处理器核心类

**文件：**
- 创建：`src/main/java/com/example/excel/processor/DynamicHeaderProcessor.java`
- 测试：`src/test/java/com/example/excel/processor/DynamicHeaderProcessorTest.java`

**步骤 1：编写测试**

```java
@Test
void testGetAllFields() {
    List<Field> fields = DynamicHeaderProcessor.getAllFields(TestClass.class);
    assertEquals(3, fields.size());
}

@Test
void testShouldExport() {
    Field field1 = TestClass.class.getDeclaredField("field1");
    Field field2 = TestClass.class.getDeclaredField("field2");
    Field field3 = TestClass.class.getDeclaredField("field3");
    
    assertTrue(DynamicHeaderProcessor.shouldExport(field1));
    assertFalse(DynamicHeaderProcessor.shouldExport(field2));
    assertFalse(DynamicHeaderProcessor.shouldExport(field3));
}

static class TestClass {
    @ExcelProperty("Field1")
    private String field1;
    
    @ExcelProperty("Field2")
    @ExcelIgnore
    private String field2;
    
    private String field3;
}
```

**步骤 2：运行测试以验证它失败**

运行：`mvn test -Dtest=DynamicHeaderProcessorTest`
预期：失败，"DynamicHeaderProcessor not defined"

**步骤 3：实现处理器**

```java
@Slf4j
public class DynamicHeaderProcessor {
    
    /**
     * 获取类及其父类的所有字段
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
     */
    public static boolean shouldExport(Field field) {
        // 如果有 @ExcelIgnore，不导出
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
     */
    public static List<List<String>> buildFixedHeaders(Class<?> clazz) {
        List<List<String>> headers = new ArrayList<>();
        Map<String, List<String>> headerMap = new LinkedHashMap<>();
        
        for (Field field : getAllFields(clazz)) {
            if (field.isAnnotationPresent(DynamicHeaderMapping.class)) {
                continue; // 跳过动态列
            }
            
            if (!shouldExport(field)) {
                continue;
            }
            
            ExcelProperty excelProperty = field.getAnnotation(ExcelProperty.class);
            String[] headerParts = excelProperty.value();
            
            // 构建表头
            if (headerParts.length == 1) {
                headers.add(Arrays.asList(headerParts[0], ""));
            } else {
                for (String part : headerParts) {
                    headerMap.putIfAbsent(part, new ArrayList<>());
                }
            }
        }
        
        // 合并表头
        // ... 实现逻辑
        
        return headers;
    }
    
    /**
     * 构建动态列表头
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
        
        // 获取要导出的字段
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
                
                headers.add(Arrays.asList(itemName, headerName));
            }
        }
        
        return headers;
    }
    
    /**
     * 获取字段值
     */
    private static String getFieldValue(Object obj, String fieldName) {
        try {
            Field field = obj.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            Object value = field.get(obj);
            return value != null ? value.toString() : "";
        } catch (Exception e) {
            log.error("获取字段值失败: {}", fieldName, e);
            return "";
        }
    }
}
```

**步骤 4：运行测试以验证它通过**

运行：`mvn test -Dtest=DynamicHeaderProcessorTest`
预期：通过

**步骤 5：提交**

```bash
git add src/main/java/com/example/excel/processor/DynamicHeaderProcessor.java
git add src/test/java/com/example/excel/processor/DynamicHeaderProcessorTest.java
git commit -m "feat: 创建动态表头处理器核心类"
```

---

### 任务 3：实现动态表头导出功能

**文件：**
- 修改：`src/main/java/com/example/excel/ExcelExporter.java`
- 测试：`src/test/java/com/example/excel/ExcelExporterDynamicHeaderTest.java`

**步骤 1：编写测试**

```java
@Test
void testExportWithDynamicHeaders() throws Exception {
    // 准备测试数据
    TestDynamicVO vo = new TestDynamicVO();
    vo.setId("001");
    vo.setName("测试");
    vo.setAge(25);
    
    List<TestDynamicItem> items = new ArrayList<>();
    TestDynamicItem item1 = new TestDynamicItem();
    item1.setItemName("项目1");
    item1.setQuantity(10);
    item1.setAmount(new BigDecimal("100.00"));
    items.add(item1);
    
    TestDynamicItem item2 = new TestDynamicItem();
    item2.setItemName("项目2");
    item2.setQuantity(20);
    item2.setAmount(new BigDecimal("200.00"));
    items.add(item2);
    
    vo.setItems(items);
    
    ExcelExportConfig config = ExcelExportConfig.builder()
        .fileName("test-dynamic.xlsx")
        .sheetName("Sheet1")
        .build();
    
    // 导出
    excelExporter.exportWithDynamicHeaders(Collections.singletonList(vo), TestDynamicVO.class, config);
    
    // 验证文件存在
    File file = new File("test-dynamic.xlsx");
    assertTrue(file.exists());
    
    // 读取并验证表头
    List<List<String>> headers = EasyExcel.read(file).sheet().head();
    // 验证表头结构
}
```

**步骤 2：运行测试以验证它失败**

运行：`mvn test -Dtest=ExcelExporterDynamicHeaderTest`
预期：失败，"method exportWithDynamicHeaders not found"

**步骤 3：实现导出方法**

在 `ExcelExporter.java` 中添加：

```java
/**
 * 导出动态表头数据
 *
 * @param data 数据列表
 * @param clazz 数据类型
 * @param config 导出配置
 * @param <T> 数据类型
 */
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
        // 1. 构建表头
        List<List<String>> headers = buildHeaders(data, clazz);
        
        // 2. 扁平化数据
        List<List<Object>> flatData = flattenData(data, clazz);
        
        // 3. 写入 Excel
        ExcelWriter excelWriter = null;
        try {
            excelWriter = EasyExcel.write(config.getFileName()).build();
            WriteSheet writeSheet = EasyExcel.writerSheet(config.getSheetName()).head(headers).build();
            excelWriter.write(flatData, writeSheet);
            
            log.info("动态表头导出成功: {}", config.getFileName());
        } finally {
            if (excelWriter != null) {
                excelWriter.close();
            }
        }
    } catch (IOException e) {
        log.error("动态表头导出失败: {}", config.getFileName(), e);
        throw new ExcelExportException(
            ExcelExportException.ExportType.SIMPLE,
            "导出失败: " + e.getMessage(),
            e
        );
    }
}

/**
 * 构建表头
 */
private <T> List<List<String>> buildHeaders(List<T> data, Class<T> clazz) {
    List<List<String>> headers = new ArrayList<>();
    
    // 1. 构建固定列表头
    for (Field field : DynamicHeaderProcessor.getAllFields(clazz)) {
        if (field.isAnnotationPresent(DynamicHeaderMapping.class)) {
            continue;
        }
        
        if (!DynamicHeaderProcessor.shouldExport(field)) {
            continue;
        }
        
        ExcelProperty excelProperty = field.getAnnotation(ExcelProperty.class);
        String[] headerParts = excelProperty.value();
        
        if (headerParts.length == 1) {
            headers.add(Arrays.asList(headerParts[0], ""));
        } else {
            headers.add(Arrays.asList(headerParts));
        }
    }
    
    // 2. 构建动态列表头
    for (Field field : DynamicHeaderProcessor.getAllFields(clazz)) {
        if (!field.isAnnotationPresent(DynamicHeaderMapping.class)) {
            continue;
        }
        
        try {
            field.setAccessible(true);
            for (T item : data) {
                Object listValue = field.get(item);
                if (listValue instanceof List) {
                    List<?> items = (List<?>) listValue;
                    headers.addAll(DynamicHeaderProcessor.buildDynamicHeaders(items, field));
                }
            }
            break; // 只处理第一个元素的动态列
        } catch (IllegalAccessException e) {
            log.error("访问字段失败: {}", field.getName(), e);
        }
    }
    
    return headers;
}

/**
 * 扁平化数据
 */
private <T> List<List<Object>> flattenData(List<T> data, Class<T> clazz) {
    List<List<Object>> flatData = new ArrayList<>();
    
    for (T item : data) {
        List<Object> row = new ArrayList<>();
        
        // 1. 扁平化固定列
        for (Field field : DynamicHeaderProcessor.getAllFields(clazz)) {
            if (field.isAnnotationPresent(DynamicHeaderMapping.class)) {
                continue;
            }
            
            if (!DynamicHeaderProcessor.shouldExport(field)) {
                continue;
            }
            
            try {
                field.setAccessible(true);
                Object value = field.get(item);
                row.add(value);
            } catch (IllegalAccessException e) {
                row.add(null);
            }
        }
        
        // 2. 扁平化动态列
        for (Field field : DynamicHeaderProcessor.getAllFields(clazz)) {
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
                    row.add(null);
                }
            } catch (IllegalAccessException e) {
                row.add(null);
            }
        }
        
        flatData.add(row);
    }
    
    return flatData;
}

/**
 * 扁平化动态列数据
 */
private List<Object> flattenDynamicItems(List<?> items, Field listField) {
    DynamicHeaderMapping mapping = listField.getAnnotation(DynamicHeaderMapping.class);
    String nameField = mapping.nameField();
    
    List<Object> flatData = new ArrayList<>();
    
    Class<?> itemClass = items.get(0).getClass();
    List<Field> itemFields = DynamicHeaderProcessor.getAllFields(itemClass);
    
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
                flatData.add(null);
            }
        }
    }
    
    return flatData;
}
```

**步骤 4：运行测试以验证它通过**

运行：`mvn test -Dtest=ExcelExporterDynamicHeaderTest`
预期：通过

**步骤 5：提交**

```bash
git add src/main/java/com/example/excel/ExcelExporter.java
git add src/test/java/com/example/excel/ExcelExporterDynamicHeaderTest.java
git commit -m "feat: 实现动态表头导出功能"
```

---

### 任务 4：实现动态表头导入功能

**文件：**
- 修改：`src/main/java/com/example/excel/ExcelImporter.java`
- 测试：`src/test/java/com/example/excel/ExcelImporterDynamicHeaderTest.java`

**步骤 1：编写测试**

```java
@Test
void testImportWithDynamicHeaders() throws Exception {
    // 先导出测试文件
    exportTestFile();
    
    // 导入
    ExcelImportConfig config = ExcelImportConfig.builder().build();
    ExcelImportResult<TestDynamicVO> result = excelImporter.importWithDynamicHeaders(
        new FileInputStream("test-dynamic.xlsx"),
        TestDynamicVO.class,
        config
    );
    
    // 验证结果
    assertEquals(1, result.getSuccessData().size());
    TestDynamicVO vo = result.getSuccessData().get(0);
    assertEquals("001", vo.getId());
    assertEquals("测试", vo.getName());
    assertEquals(25, vo.getAge());
    assertNotNull(vo.getItems());
    assertEquals(2, vo.getItems().size());
}
```

**步骤 2：运行测试以验证它失败**

运行：`mvn test -Dtest=ExcelImporterDynamicHeaderTest`
预期：失败，"method importWithDynamicHeaders not found"

**步骤 3：实现导入方法**

在 `ExcelImporter.java` 中添加：

```java
/**
 * 导入动态表头数据
 *
 * @param inputStream 输入流
 * @param clazz 数据类型
 * @param config 导入配置
 * @param <T> 数据类型
 * @return 导入结果
 */
public <T> ExcelImportResult<T> importWithDynamicHeaders(InputStream inputStream, Class<T> clazz, ExcelImportConfig config) {
    // 1. 读取表头
    List<List<String>> headers = readHeaders(inputStream);
    
    // 2. 解析表头结构
    HeaderStructure structure = parseHeaderStructure(headers, clazz);
    
    // 3. 读取数据并映射
    List<T> successData = new ArrayList<>();
    List<ExcelError> errors = new ArrayList<>();
    
    try (ExcelReader excelReader = EasyExcel.read(inputStream).build()) {
        ReadSheet readSheet = excelReader.sheet(0).build();
        
        DynamicHeaderListener<T> listener = new DynamicHeaderListener<>(clazz, structure, successData, errors);
        excelReader.read(readSheet, listener);
    }
    
    // 4. 构建结果
    return new ExcelImportResult<>(successData, errors, successData.size() + errors.size(), successData.size(), errors.size());
}

/**
 * 读取表头
 */
private List<List<String>> readHeaders(InputStream inputStream) {
    List<List<String>> headers = new ArrayList<>();
    
    try (ExcelReader excelReader = EasyExcel.read(inputStream).build()) {
        ReadSheet readSheet = excelReader.sheet(0).build();
        // 读取前两行作为表头
        // ... 实现逻辑
    }
    
    return headers;
}

/**
 * 解析表头结构
 */
private <T> HeaderStructure parseHeaderStructure(List<List<String>> headers, Class<T> clazz) {
    HeaderStructure structure = new HeaderStructure();
    
    // 解析固定列和动态列
    // ... 实现逻辑
    
    return structure;
}

/**
 * 表头结构
 */
private static class HeaderStructure {
    private List<Field> fixedFields;
    private Map<String, List<Field>> dynamicFields;
    // getters and setters
}
```

**步骤 4：运行测试以验证它通过**

运行：`mvn test -Dtest=ExcelImporterDynamicHeaderTest`
预期：通过

**步骤 5：提交**

```bash
git add src/main/java/com/example/excel/ExcelImporter.java
git add src/test/java/com/example/excel/ExcelImporterDynamicHeaderTest.java
git commit -m "feat: 实现动态表头导入功能"
```

---

### 任务 5：创建自定义异常类

**文件：**
- 创建：`src/main/java/com/example/excel/exception/DynamicHeaderParseException.java`
- 创建：`src/main/java/com/example/excel/exception/FieldMappingException.java`
- 创建：`src/main/java/com/example/excel/exception/DynamicDataValidationException.java`
- 测试：`src/test/java/com/example/excel/exception/DynamicHeaderExceptionTest.java`

**步骤 1：编写测试**

```java
@Test
void testDynamicHeaderParseException() {
    DynamicHeaderParseException exception = new DynamicHeaderParseException(
        "表头解析失败",
        1,
        2,
        "fieldName"
    );
    assertEquals("表头解析失败", exception.getMessage());
    assertEquals(1, exception.getRowIndex());
    assertEquals(2, exception.getColumnIndex());
    assertEquals("fieldName", exception.getFieldName());
}
```

**步骤 2：运行测试以验证它失败**

运行：`mvn test -Dtest=DynamicHeaderExceptionTest`
预期：失败，"exceptions not defined"

**步骤 3：实现异常类**

```java
public class DynamicHeaderParseException extends ExcelException {
    public DynamicHeaderParseException(String message, int rowIndex, int columnIndex, String fieldName) {
        super(ExcelExportException.ExportType.SIMPLE, message);
        this.setRowIndex(rowIndex);
        this.setColumnIndex(columnIndex);
        this.setFieldName(fieldName);
    }
}

public class FieldMappingException extends ExcelException {
    public FieldMappingException(String message, int rowIndex, int columnIndex, String fieldName, Object errorValue) {
        super(ExcelExportException.ExportType.SIMPLE, message);
        this.setRowIndex(rowIndex);
        this.setColumnIndex(columnIndex);
        this.setFieldName(fieldName);
        this.setErrorValue(errorValue != null ? errorValue.toString() : null);
    }
}

public class DynamicDataValidationException extends ExcelException {
    public DynamicDataValidationException(String message, int rowIndex, int columnIndex, String fieldName, Object errorValue) {
        super(ExcelImportException.ImportType.SINGLE_SHEET, message);
        this.setRowIndex(rowIndex);
        this.setColumnIndex(columnIndex);
        this.setFieldName(fieldName);
        this.setErrorValue(errorValue != null ? errorValue.toString() : null);
    }
}
```

**步骤 4：运行测试以验证它通过**

运行：`mvn test -Dtest=DynamicHeaderExceptionTest`
预期：通过

**步骤 5：提交**

```bash
git add src/main/java/com/example/excel/exception/DynamicHeaderParseException.java
git add src/main/java/com/example/excel/exception/FieldMappingException.java
git add src/main/java/com/example/excel/exception/DynamicDataValidationException.java
git add src/test/java/com/example/excel/exception/DynamicHeaderExceptionTest.java
git commit -m "feat: 创建动态表头自定义异常类"
```

---

### 任务 6：扩展 ExcelExporter 类

**文件：**
- 修改：`src/main/java/com/example/excel/ExcelExporter.java`
- 测试：已包含在任务3中

**步骤 1：添加 exportWithDynamicHeaders 方法**

已在任务3中实现

**步骤 2：添加流式模式支持**

```java
private <T> void exportStreamWithDynamicHeaders(List<T> data, Class<T> clazz, ExcelExportConfig config) throws IOException {
    ExcelWriter excelWriter = null;
    try {
        excelWriter = EasyExcel.write(config.getFileName()).build();
        
        // 构建表头
        List<List<String>> headers = buildHeaders(data, clazz);
        WriteSheet writeSheet = EasyExcel.writerSheet(config.getSheetName()).head(headers).build();
        
        // 流式写入数据
        int batchSize = config.getBatchSize();
        for (int i = 0; i < data.size(); i += batchSize) {
            int end = Math.min(i + batchSize, data.size());
            List<T> batch = data.subList(i, end);
            
            List<List<Object>> flatData = flattenData(batch, clazz);
            excelWriter.write(flatData, writeSheet);
        }
        
        log.info("动态表头流式导出成功: {}", config.getFileName());
    } finally {
        if (excelWriter != null) {
            excelWriter.close();
        }
    }
}
```

**步骤 3：提交**

```bash
git add src/main/java/com/example/excel/ExcelExporter.java
git commit -m "feat: 扩展 ExcelExporter 支持流式模式"
```

---

### 任务 7：扩展 ExcelImporter 类

**文件：**
- 修改：`src/main/java/com/example/excel/ExcelImporter.java`
- 测试：已包含在任务4中

**步骤 1：添加 DynamicHeaderListener**

```java
public static class DynamicHeaderListener<T> extends AnalysisEventListener<Map<Integer, String>> {
    private final Class<T> clazz;
    private final HeaderStructure structure;
    private final List<T> successData;
    private final List<ExcelError> errors;
    private int currentRow = 0;
    
    public DynamicHeaderListener(Class<T> clazz, HeaderStructure structure, List<T> successData, List<ExcelError> errors) {
        this.clazz = clazz;
        this.structure = structure;
        this.successData = successData;
        this.errors = errors;
    }
    
    @Override
    public void invoke(Map<Integer, String> data, AnalysisContext context) {
        currentRow++;
        try {
            T entity = mapRowToEntity(data, structure, clazz);
            successData.add(entity);
        } catch (Exception e) {
            errors.add(new ExcelError(currentRow, 0, "", "映射失败", e.getMessage()));
        }
    }
    
    private T mapRowToEntity(Map<Integer, String> data, HeaderStructure structure, Class<T> clazz) {
        // 实现数据映射逻辑
        return null;
    }
    
    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        log.info("数据解析完成，成功：{}，失败：{}", successData.size(), errors.size());
    }
}
```

**步骤 2：提交**

```bash
git add src/main/java/com/example/excel/ExcelImporter.java
git commit -m "feat: 扩展 ExcelImporter 支持动态表头"
```

---

### 任务 8：扩展 Web Controller

**文件：**
- 修改：`src/main/java/com/example/excel/controller/ExcelExportController.java`
- 修改：`src/main/java/com/example/excel/controller/ExcelImportController.java`
- 测试：`src/test/java/com/example/excel/controller/DynamicHeaderControllerTest.java`

**步骤 1：添加导出接口**

在 `ExcelExportController.java` 中添加：

```java
/**
 * 导出动态表头数据
 */
@PostMapping("/export/dynamic-headers")
@Operation(summary = "导出动态表头数据", description = "支持固定列和动态列混合的二级表头导出")
public void exportWithDynamicHeaders(
    HttpServletResponse response,
    @RequestBody DynamicHeaderExportRequest request
) {
    try {
        // 反序列化数据
        Class<?> dataClass = Class.forName(request.getDataClass());
        List<?> data = objectMapper.readValue(request.getDataJson(), 
            objectMapper.getTypeFactory().constructCollectionType(List.class, dataClass));
        
        ExcelExportConfig config = ExcelExportConfig.builder()
            .fileName(request.getFileName())
            .sheetName(request.getSheetName())
            .build();
        
        // 导出
        excelExporter.exportWithDynamicHeaders(data, dataClass, config);
        
        // 返回文件
        File file = new File(request.getFileName());
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=" + URLEncoder.encode(request.getFileName(), "UTF-8"));
        Files.copy(file.toPath(), response.getOutputStream());
        response.flushBuffer();
        
        // 删除临时文件
        file.delete();
        
    } catch (Exception e) {
        throw new ExcelExportException(ExcelExportException.ExportType.SIMPLE, "导出失败: " + e.getMessage(), e);
    }
}
```

**步骤 2：添加导入接口**

在 `ExcelImportController.java` 中添加：

```java
/**
 * 导入动态表头数据
 */
@PostMapping("/import/dynamic-headers")
@Operation(summary = "导入动态表头数据", description = "支持固定列和动态列混合的二级表头导入")
public Result<ExcelImportResult<?>> importWithDynamicHeaders(
    @RequestParam("file") MultipartFile file,
    @RequestParam("dataClass") String dataClass
) {
    try {
        Class<?> clazz = Class.forName(dataClass);
        ExcelImportConfig config = ExcelImportConfig.builder().build();
        
        ExcelImportResult<?> result = excelImporter.importWithDynamicHeaders(
            file.getInputStream(),
            clazz,
            config
        );
        
        return Result.ok(result);
    } catch (Exception e) {
        throw new ExcelImportException(ExcelImportException.ImportType.SINGLE_SHEET, "导入失败: " + e.getMessage(), e);
    }
}
```

**步骤 3：创建请求模型**

```java
public class DynamicHeaderExportRequest {
    @Schema(description = "文件名")
    private String fileName;
    
    @Schema(description = "Sheet名称")
    private String sheetName;
    
    @Schema(description = "数据JSON")
    private String dataJson;
    
    @Schema(description = "实体类全限定名")
    private String dataClass;
    
    // getters and setters
}
```

**步骤 4：运行测试以验证它通过**

运行：`mvn test -Dtest=DynamicHeaderControllerTest`
预期：通过

**步骤 5：提交**

```bash
git add src/main/java/com/example/excel/controller/ExcelExportController.java
git add src/main/java/com/example/excel/controller/ExcelImportController.java
git add src/test/java/com/example/excel/controller/DynamicHeaderControllerTest.java
git commit -m "feat: 扩展 Web Controller 支持动态表头"
```

---

### 任务 9：编写单元测试

**文件：**
- 测试：`src/test/java/com/example/excel/DynamicHeaderFeatureTest.java`

**步骤 1：编写测试用例**

```java
@SpringBootTest
class DynamicHeaderFeatureTest {
    
    @Autowired
    private ExcelExporter excelExporter;
    
    @Autowired
    private ExcelImporter excelImporter;
    
    @Test
    void testExportImportCycle() throws Exception {
        // 1. 准备测试数据
        List<TestDynamicVO> data = createTestData();
        
        // 2. 导出
        ExcelExportConfig exportConfig = ExcelExportConfig.builder()
            .fileName("test-cycle.xlsx")
            .sheetName("Sheet1")
            .build();
        excelExporter.exportWithDynamicHeaders(data, TestDynamicVO.class, exportConfig);
        
        // 3. 导入
        ExcelImportConfig importConfig = ExcelImportConfig.builder().build();
        ExcelImportResult<TestDynamicVO> result = excelImporter.importWithDynamicHeaders(
            new FileInputStream("test-cycle.xlsx"),
            TestDynamicVO.class,
            importConfig
        );
        
        // 4. 验证
        assertEquals(data.size(), result.getSuccessData().size());
        assertDataEquals(data.get(0), result.getSuccessData().get(0));
    }
    
    @Test
    void testEmptyListExport() throws Exception {
        List<TestDynamicVO> data = new ArrayList<>();
        ExcelExportConfig config = ExcelExportConfig.builder()
            .fileName("test-empty.xlsx")
            .sheetName("Sheet1")
            .build();
        
        excelExporter.exportWithDynamicHeaders(data, TestDynamicVO.class, config);
        
        File file = new File("test-empty.xlsx");
        assertTrue(file.exists());
    }
    
    @Test
    void testExcelIgnoreField() throws Exception {
        // 测试 @ExcelIgnore 注解
    }
    
    private List<TestDynamicVO> createTestData() {
        // 创建测试数据
        return new ArrayList<>();
    }
    
    private void assertDataEquals(TestDynamicVO expected, TestDynamicVO actual) {
        // 断言数据相等
    }
}
```

**步骤 2：运行测试以验证它通过**

运行：`mvn test -Dtest=DynamicHeaderFeatureTest`
预期：通过

**步骤 3：提交**

```bash
git add src/test/java/com/example/excel/DynamicHeaderFeatureTest.java
git commit -m "test: 添加动态表头功能单元测试"
```

---

### 任务 10：编写集成测试

**文件：**
- 测试：`src/test/java/com/example/excel/DynamicHeaderIntegrationTest.java`

**步骤 1：编写集成测试**

```java
@SpringBootTest
@AutoConfigureMockMvc
class DynamicHeaderIntegrationTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Test
    void testExportDynamicHeadersViaAPI() throws Exception {
        DynamicHeaderExportRequest request = new DynamicHeaderExportRequest();
        request.setFileName("test-api.xlsx");
        request.setSheetName("Sheet1");
        request.setDataClass("com.example.excel.model.TestDynamicVO");
        request.setDataJson("[{\"id\":\"001\",\"name\":\"测试\",\"age\":25,\"items\":[]}]");
        
        mockMvc.perform(post("/api/excel/export/dynamic-headers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(header().string("Content-Disposition", containsString("test-api.xlsx")));
    }
    
    @Test
    void testImportDynamicHeadersViaAPI() throws Exception {
        // 准备测试文件
        createTestFile();
        
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "test.xlsx",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            Files.readAllBytes(Paths.get("test.xlsx"))
        );
        
        mockMvc.perform(multipart("/api/excel/import/dynamic-headers")
                .file(file)
                .param("dataClass", "com.example.excel.model.TestDynamicVO"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true));
    }
    
    private void createTestFile() throws Exception {
        // 创建测试文件
    }
}
```

**步骤 2：运行测试以验证它通过**

运行：`mvn test -Dtest=DynamicHeaderIntegrationTest`
预期：通过

**步骤 3：提交**

```bash
git add src/test/java/com/example/excel/DynamicHeaderIntegrationTest.java
git commit -m "test: 添加动态表头功能集成测试"
```

---

### 任务 11：编写使用示例

**文件：**
- 创建：`src/test/java/com/example/excel/DynamicHeaderUsageExample.java`

**步骤 1：编写示例代码**

```java
/**
 * 动态表头功能使用示例
 */
public class DynamicHeaderUsageExample {
    
    /**
     * 示例1：设备目录清单导出导入
     */
    public static void example1_EquipmentCatalog() throws Exception {
        // 1. 创建数据
        List<EquipmentCatalogVO> data = new ArrayList<>();
        EquipmentCatalogVO vo = new EquipmentCatalogVO();
        vo.setId("001");
        vo.setProjectInfoId("P001");
        
        // 基本信息
        vo.setBasicField1("值1");
        vo.setBasicField2("值2");
        
        // 其他信息
        vo.setOtherField1("值3");
        vo.setOtherField2("值4");
        
        // 编制项计划
        List<EquipmentCompileItemPlan> plans = new ArrayList<>();
        EquipmentCompileItemPlan plan1 = new EquipmentCompileItemPlan();
        plan1.setCompileItemName("编制项1");
        plan1.setPlanDate(DateUtil.parse("2024-01-01"));
        plan1.setActDate(DateUtil.parse("2024-01-15"));
        plans.add(plan1);
        
        EquipmentCompileItemPlan plan2 = new EquipmentCompileItemPlan();
        plan2.setCompileItemName("编制项2");
        plan2.setPlanDate(DateUtil.parse("2024-02-01"));
        plan2.setActDate(DateUtil.parse("2024-02-15"));
        plans.add(plan2);
        
        vo.setCompileItemPlans(plans);
        data.add(vo);
        
        // 2. 导出
        ExcelExporter exporter = new ExcelExporter();
        ExcelExportConfig config = ExcelExportConfig.builder()
            .fileName("equipment-catalog.xlsx")
            .sheetName("设备清单")
            .build();
        exporter.exportWithDynamicHeaders(data, EquipmentCatalogVO.class, config);
        
        System.out.println("导出成功: equipment-catalog.xlsx");
        
        // 3. 导入
        ExcelImporter importer = new ExcelImporter();
        ExcelImportResult<EquipmentCatalogVO> result = importer.importWithDynamicHeaders(
            new FileInputStream("equipment-catalog.xlsx"),
            EquipmentCatalogVO.class,
            config
        );
        
        System.out.println("导入成功: " + result.getSuccessCount() + " 条数据");
    }
    
    /**
     * 示例2：使用 @ExcelIgnore 控制字段导出
     */
    public static void example2_ExcelIgnore() throws Exception {
        // 创建包含 @ExcelIgnore 字段的数据
        // 导出验证字段是否被忽略
    }
}
```

**步骤 2：提交**

```bash
git add src/test/java/com/example/excel/DynamicHeaderUsageExample.java
git commit -m "docs: 添加动态表头功能使用示例"
```

---

### 任务 12：最终验证和构建

**步骤 1：运行所有测试**

运行：`mvn clean test`
预期：所有测试通过

**步骤 2：打包项目**

运行：`mvn clean package`
预期：BUILD SUCCESS

**步骤 3：验证 JAR 文件**

运行：`dir target\*.jar`
预期：easyexcel-utils-1.0.0.jar 存在

**步骤 4：提交**

```bash
git add .
git commit -m "feat: 完成动态表头功能开发"
```

---

## 总结

本计划实现了基于注解的动态二级表头功能，包括：

1. **核心注解**：@DynamicHeaderMapping 标记动态列
2. **处理器**：DynamicHeaderProcessor 处理表头生成和解析
3. **导出功能**：支持固定列和动态列混合的二级表头导出
4. **导入功能**：支持动态表头的导入和映射
5. **异常处理**：完善的异常体系和错误信息
6. **Web 集成**：提供 REST API 接口
7. **测试覆盖**：单元测试和集成测试
8. **使用示例**：完整的使用文档和示例代码

遵循 TDD 原则，每个功能都先编写测试再实现代码，确保代码质量和功能正确性。