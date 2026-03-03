# EasyExcel 工具类实施计划

> **对于 Claude：** 必需子技能：使用 superpowers:executing-plans 来逐任务实施此计划。

**目标：** 创建一个高度可定制的 EasyExcel 工具类，简化 Excel 导出/导入操作，支持模板导出、大数据量处理、自定义样式和完整的数据校验。

**架构：** 采用三层架构：配置层（Config 对象）、执行层（Exporter/Importer）、扩展层（策略接口），基于 Builder 模式和策略模式实现高度可定制化。

**技术栈：** Java 22、Spring Boot 3.2.4、EasyExcel 3.3+、Lombok 1.18.30、JUnit 5、Mockito、SLF4J + Logback

---

## 任务 1：创建项目基础结构和依赖配置

**文件：**
- 创建：`pom.xml`
- 创建：`src/main/java/com/example/excel/ExcelUtilsApplication.java`
- 创建：`src/main/resources/application.yml`
- 创建：`src/test/java/com/example/excel/ExcelUtilsApplicationTests.java`

**步骤 1：创建 pom.xml 文件**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.4</version>
        <relativePath/>
    </parent>

    <groupId>com.example</groupId>
    <artifactId>easyexcel-utils</artifactId>
    <version>1.0.0</version>
    <name>easyexcel-utils</name>
    <description>EasyExcel 工具类</description>

    <properties>
        <java.version>22</java.version>
        <easyexcel.version>3.3.4</easyexcel.version>
        <lombok.version>1.18.30</lombok.version>
    </properties>

    <dependencies>
        <!-- Spring Boot Web -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>

        <!-- Spring Boot Validation -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>

        <!-- Spring Boot Configuration Processor -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-configuration-processor</artifactId>
            <optional>true</optional>
        </dependency>

        <!-- EasyExcel -->
        <dependency>
            <groupId>com.alibaba</groupId>
            <artifactId>easyexcel</artifactId>
            <version>${easyexcel.version}</version>
        </dependency>

        <!-- Lombok -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <version>${lombok.version}</version>
            <scope>provided</scope>
        </dependency>

        <!-- SLF4J API -->
        <dependency>
            <groupId>org.slf4j</groupId>
            <artifactId>slf4j-api</artifactId>
        </dependency>

        <!-- Test Dependencies -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>

        <dependency>
            <groupId>org.mockito</groupId>
            <artifactId>mockito-core</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

**步骤 2：创建主应用类**

```java
package com.example.excel;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ExcelUtilsApplication {

    public static void main(String[] args) {
        SpringApplication.run(ExcelUtilsApplication.class, args);
    }
}
```

**步骤 3：创建 application.yml 配置文件**

```yaml
server:
  port: 8080

spring:
  application:
    name: easyexcel-utils

excel:
  template-path: classpath:templates/
  stream-mode: true
  batch-size: 1000
  write-buffer-size: 8192
  read-buffer-size: 8192

logging:
  level:
    com.example.excel: DEBUG
```

**步骤 4：创建基础测试类**

```java
package com.example.excel;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class ExcelUtilsApplicationTests {

    @Test
    void contextLoads() {
        assertNotNull(this);
    }
}
```

**步骤 5：运行测试验证项目结构**

运行：`mvn clean test`
预期：测试通过，项目结构正确

**步骤 6：提交**

```bash
git add pom.xml src/
git commit -m "feat: 初始化项目结构和依赖配置"
```

---

## 任务 2：创建异常体系

**文件：**
- 创建：`src/main/java/com/example/excel/exception/ExcelException.java`
- 创建：`src/main/java/com/example/excel/exception/ExcelExportException.java`
- 创建：`src/main/java/com/example/excel/exception/ExcelImportException.java`
- 创建：`src/test/java/com/example/excel/exception/ExcelExceptionTest.java`

**步骤 1：编写 ExcelException 基类测试**

```java
package com.example.excel.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ExcelExceptionTest {

    @Test
    void testCreateExceptionWithFullContext() {
        ExcelException exception = new ExcelException(
            3, 2, "username", "abc", "Invalid format"
        );

        assertEquals(3, exception.getRowIndex());
        assertEquals(2, exception.getColumnIndex());
        assertEquals("username", exception.getFieldName());
        assertEquals("abc", exception.getErrorValue());
        assertEquals("Invalid format", exception.getMessage());

        String detailedMessage = exception.getDetailedMessage();
        assertTrue(detailedMessage.contains("第3行"));
        assertTrue(detailedMessage.contains("第2列"));
        assertTrue(detailedMessage.contains("username"));
    }

    @Test
    void testCreateExceptionWithMessageOnly() {
        ExcelException exception = new ExcelException("Test error");
        assertEquals("Test error", exception.getMessage());
    }
}
```

**步骤 2：运行测试验证失败**

运行：`mvn test -Dtest=ExcelExceptionTest`
预期：失败，"ExcelException not found"

**步骤 3：实现 ExcelException 基类**

```java
package com.example.excel.exception;

import lombok.Getter;

/**
 * Excel 异常基类
 */
@Getter
public class ExcelException extends RuntimeException {

    private final Integer rowIndex;
    private final Integer columnIndex;
    private final String fieldName;
    private final String errorValue;

    public ExcelException(String message) {
        super(message);
        this.rowIndex = null;
        this.columnIndex = null;
        this.fieldName = null;
        this.errorValue = null;
    }

    public ExcelException(String message, Throwable cause) {
        super(message, cause);
        this.rowIndex = null;
        this.columnIndex = null;
        this.fieldName = null;
        this.errorValue = null;
    }

    public ExcelException(Integer rowIndex, Integer columnIndex,
                          String fieldName, String errorValue, String message) {
        super(message);
        this.rowIndex = rowIndex;
        this.columnIndex = columnIndex;
        this.fieldName = fieldName;
        this.errorValue = errorValue;
    }

    /**
     * 获取详细的错误信息
     */
    public String getDetailedMessage() {
        StringBuilder sb = new StringBuilder();
        if (rowIndex != null) {
            sb.append("第").append(rowIndex).append("行");
        }
        if (columnIndex != null) {
            sb.append("第").append(columnIndex).append("列");
        }
        if (fieldName != null) {
            sb.append("[").append(fieldName).append("]");
        }
        sb.append("：").append(getMessage());
        if (errorValue != null) {
            sb.append("（错误值：").append(errorValue).append("）");
        }
        return sb.toString();
    }
}
```

**步骤 4：运行测试验证通过**

运行：`mvn test -Dtest=ExcelExceptionTest`
预期：通过

**步骤 5：编写 ExcelExportException 测试**

```java
package com.example.excel.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ExcelExportExceptionTest {

    @Test
    void testCreateExportException() {
        ExcelExportException exception = new ExcelExportException(
            ExcelExportException.ExportType.TEMPLATE, "Template not found"
        );

        assertEquals(ExcelExportException.ExportType.TEMPLATE, exception.getExportType());
        assertEquals("Template not found", exception.getMessage());
    }
}
```

**步骤 6：运行测试验证失败**

运行：`mvn test -Dtest=ExcelExportExceptionTest`
预期：失败

**步骤 7：实现 ExcelExportException**

```java
package com.example.excel.exception;

import lombok.Getter;

/**
 * Excel 导出异常
 */
@Getter
public class ExcelExportException extends ExcelException {

    private final ExportType exportType;

    public ExcelExportException(ExportType exportType, String message) {
        super(message);
        this.exportType = exportType;
    }

    public ExcelExportException(ExportType exportType, String message, Throwable cause) {
        super(message, cause);
        this.exportType = exportType;
    }

    public enum ExportType {
        SIMPLE,      // 简单导出
        TEMPLATE,    // 模板导出
        MULTI_SHEET  // 多 Sheet 导出
    }
}
```

**步骤 8：运行测试验证通过**

运行：`mvn test -Dtest=ExcelExportExceptionTest`
预期：通过

**步骤 9：编写 ExcelImportException 测试**

```java
package com.example.excel.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ExcelImportExceptionTest {

    @Test
    void testCreateImportException() {
        ExcelImportException exception = new ExcelImportException(
            ExcelImportException.ImportType.SINGLE_SHEET,
            ExcelImportException.ValidationErrorType.REQUIRED,
            "Field is required"
        );

        assertEquals(ExcelImportException.ImportType.SINGLE_SHEET, exception.getImportType());
        assertEquals(ExcelImportException.ValidationErrorType.REQUIRED, exception.getValidationErrorType());
    }
}
```

**步骤 10：运行测试验证失败**

运行：`mvn test -Dtest=ExcelImportExceptionTest`
预期：失败

**步骤 11：实现 ExcelImportException**

```java
package com.example.excel.exception;

import lombok.Getter;

/**
 * Excel 导入异常
 */
@Getter
public class ExcelImportException extends ExcelException {

    private final ImportType importType;
    private final ValidationErrorType validationErrorType;

    public ExcelImportException(ImportType importType,
                                ValidationErrorType validationErrorType,
                                String message) {
        super(message);
        this.importType = importType;
        this.validationErrorType = validationErrorType;
    }

    public enum ImportType {
        SINGLE_SHEET,  // 单 Sheet 导入
        MULTI_SHEET    // 多 Sheet 导入
    }

    public enum ValidationErrorType {
        REQUIRED,  // 必填校验
        FORMAT,    // 格式校验
        CUSTOM     // 自定义校验
    }
}
```

**步骤 12：运行测试验证通过**

运行：`mvn test -Dtest=ExcelImportExceptionTest`
预期：通过

**步骤 13：提交**

```bash
git add src/
git commit -m "feat: 实现异常体系"
```

---

## 任务 3：创建配置对象

**文件：**
- 创建：`src/main/java/com/example/excel/config/ExcelExportConfig.java`
- 创建：`src/main/java/com/example/excel/config/ExcelImportConfig.java`
- 创建：`src/test/java/com/example/excel/config/ExcelExportConfigTest.java`
- 创建：`src/test/java/com/example/excel/config/ExcelImportConfigTest.java`

**步骤 1：编写 ExcelExportConfig 测试**

```java
package com.example.excel.config;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ExcelExportConfigTest {

    @Test
    void testBuilderPattern() {
        ExcelExportConfig config = ExcelExportConfig.builder()
            .fileName("test.xlsx")
            .sheetName("Sheet1")
            .streamMode(true)
            .build();

        assertEquals("test.xlsx", config.getFileName());
        assertEquals("Sheet1", config.getSheetName());
        assertTrue(config.isStreamMode());
    }

    @Test
    void testBuilderWithTemplate() {
        ExcelExportConfig config = ExcelExportConfig.builder()
            .templatePath("classpath:templates/test.xlsx")
            .fileName("output.xlsx")
            .build();

        assertEquals("classpath:templates/test.xlsx", config.getTemplatePath());
        assertNotNull(config.getTemplatePath());
    }
}
```

**步骤 2：运行测试验证失败**

运行：`mvn test -Dtest=ExcelExportConfigTest`
预期：失败

**步骤 3：实现 ExcelExportConfig**

```java
package com.example.excel.config;

import lombok.Builder;
import lombok.Data;
import lombok.experimental.SuperBuilder;

/**
 * Excel 导出配置
 */
@Data
@SuperBuilder
public class ExcelExportConfig {

    /**
     * 文件名
     */
    private String fileName;

    /**
     * Sheet 名称
     */
    private String sheetName;

    /**
     * 模板路径
     */
    private String templatePath;

    /**
     * 是否使用流式模式
     */
    @Builder.Default
    private boolean streamMode = true;

    /**
     * 批次大小（流式模式下每次写入的记录数）
     */
    @Builder.Default
    private int batchSize = 1000;

    /**
     * 写入缓冲区大小
     */
    @Builder.Default
    private int writeBufferSize = 8192;

    /**
     * 是否包含表头
     */
    @Builder.Default
    private boolean includeHeader = true;

    /**
     * 是否自动列宽
     */
    @Builder.Default
    private boolean autoColumnWidth = true;
}
```

**步骤 4：运行测试验证通过**

运行：`mvn test -Dtest=ExcelExportConfigTest`
预期：通过

**步骤 5：编写 ExcelImportConfig 测试**

```java
package com.example.excel.config;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ExcelImportConfigTest {

    @Test
    void testBuilderPattern() {
        ExcelImportConfig config = ExcelImportConfig.builder()
            .sheetIndex(0)
            .headRowNumber(1)
            .build();

        assertEquals(0, config.getSheetIndex());
        assertEquals(1, config.getHeadRowNumber());
    }

    @Test
    void testBuilderWithValidation() {
        ExcelImportConfig config = ExcelImportConfig.builder()
            .sheetIndex(0)
            .strictValidation(true)
            .build();

        assertTrue(config.isStrictValidation());
    }
}
```

**步骤 6：运行测试验证失败**

运行：`mvn test -Dtest=ExcelImportConfigTest`
预期：失败

**步骤 7：实现 ExcelImportConfig**

```java
package com.example.excel.config;

import lombok.Data;
import lombok.experimental.SuperBuilder;

/**
 * Excel 导入配置
 */
@Data
@SuperBuilder
public class ExcelImportConfig {

    /**
     * Sheet 索引（从0开始）
     */
    @Builder.Default
    private int sheetIndex = 0;

    /**
     * 表头行数
     */
    @Builder.Default
    private int headRowNumber = 1;

    /**
     * 是否严格校验（遇到错误立即停止）
     */
    @Builder.Default
    private boolean strictValidation = false;

    /**
     * 是否读取所有数据（包括空行）
     */
    @Builder.Default
    private boolean readAll = false;

    /**
     * 读取缓冲区大小
     */
    @Builder.Default
    private int readBufferSize = 8192;
}
```

**步骤 8：运行测试验证通过**

运行：`mvn test -Dtest=ExcelImportConfigTest`
预期：通过

**步骤 9：提交**

```bash
git add src/
git commit -m "feat: 实现配置对象"
```

---

## 任务 4：创建策略接口

**文件：**
- 创建：`src/main/java/com/example/excel/strategy/ExcelStyleStrategy.java`
- 创建：`src/main/java/com/example/excel/strategy/ExcelValidationStrategy.java`
- 创建：`src/main/java/com/example/excel/strategy/ExcelDataProcessor.java`
- 创建：`src/main/java/com/example/excel/model/ValidationResult.java`
- 创建：`src/test/java/com/example/excel/strategy/ExcelStyleStrategyTest.java`
- 创建：`src/test/java/com/example/excel/strategy/ExcelValidationStrategyTest.java`

**步骤 1：编写 ValidationResult 测试**

```java
package com.example.excel.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ValidationResultTest {

    @Test
    void testSuccessResult() {
        ValidationResult result = ValidationResult.success();
        assertTrue(result.isValid());
        assertNull(result.getErrorMessage());
    }

    @Test
    void testFailureResult() {
        ValidationResult result = ValidationResult.failure("Invalid value");
        assertFalse(result.isValid());
        assertEquals("Invalid value", result.getErrorMessage());
    }
}
```

**步骤 2：运行测试验证失败**

运行：`mvn test -Dtest=ValidationResultTest`
预期：失败

**步骤 3：实现 ValidationResult**

```java
package com.example.excel.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 校验结果
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ValidationResult {

    /**
     * 是否校验通过
     */
    private boolean valid;

    /**
     * 错误消息
     */
    private String errorMessage;

    /**
     * 创建成功结果
     */
    public static ValidationResult success() {
        return new ValidationResult(true, null);
    }

    /**
     * 创建失败结果
     */
    public static ValidationResult failure(String errorMessage) {
        return new ValidationResult(false, errorMessage);
    }
}
```

**步骤 4：运行测试验证通过**

运行：`mvn test -Dtest=ValidationResultTest`
预期：通过

**步骤 5：编写 ExcelStyleStrategy 接口**

```java
package com.example.excel.strategy;

import com.alibaba.excel.enums.CellDataTypeEnum;
import org.apache.poi.ss.usermodel.Cell;

/**
 * Excel 样式策略接口
 */
public interface ExcelStyleStrategy {

    /**
     * 应用样式
     *
     * @param cell 单元格
     * @param dataType 数据类型
     * @param value 单元格值
     * @param rowIndex 行索引
     * @param columnIndex 列索引
     */
    void applyStyle(Cell cell, CellDataTypeEnum dataType, Object value,
                    int rowIndex, int columnIndex);
}
```

**步骤 6：编写 ExcelValidationStrategy 接口**

```java
package com.example.excel.strategy;

import com.example.excel.model.ValidationResult;

/**
 * Excel 校验策略接口
 */
public interface ExcelValidationStrategy {

    /**
     * 校验字段值
     *
     * @param fieldName 字段名
     * @param value 字段值
     * @param rowIndex 行索引
     * @param columnIndex 列索引
     * @return 校验结果
     */
    ValidationResult validate(String fieldName, Object value,
                              int rowIndex, int columnIndex);
}
```

**步骤 7：编写 ExcelDataProcessor 接口**

```java
package com.example.excel.strategy;

import java.util.List;

/**
 * Excel 数据处理器接口
 */
public interface ExcelDataProcessor<T> {

    /**
     * 导出前数据处理
     *
     * @param data 原始数据
     * @return 处理后的数据
     */
    List<T> processBeforeExport(List<T> data);

    /**
     * 导入后数据处理
     *
     * @param data 导入的数据
     * @return 处理后的数据
     */
    List<T> processAfterImport(List<T> data);
}
```

**步骤 8：编写简单实现测试**

```java
package com.example.excel.strategy;

import com.example.excel.model.ValidationResult;
import org.junit.jupiter.api.Test;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import com.alibaba.excel.enums.CellDataTypeEnum;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ExcelValidationStrategyTest {

    @Test
    void testCustomValidationStrategy() {
        ExcelValidationStrategy strategy = new ExcelValidationStrategy() {
            @Override
            public ValidationResult validate(String fieldName, Object value,
                                              int rowIndex, int columnIndex) {
                if (value == null || value.toString().isEmpty()) {
                    return ValidationResult.failure(fieldName + " 不能为空");
                }
                return ValidationResult.success();
            }
        };

        ValidationResult result1 = strategy.validate("name", null, 1, 1);
        assertFalse(result1.isValid());
        assertTrue(result1.getErrorMessage().contains("不能为空"));

        ValidationResult result2 = strategy.validate("name", "John", 1, 1);
        assertTrue(result2.isValid());
    }
}
```

**步骤 9：运行测试验证通过**

运行：`mvn test -Dtest=ExcelValidationStrategyTest`
预期：通过

**步骤 10：提交**

```bash
git add src/
git commit -m "feat: 实现策略接口"
```

---

## 任务 5：创建导入结果和错误模型

**文件：**
- 创建：`src/main/java/com/example/excel/model/ExcelError.java`
- 创建：`src/main/java/com/example/excel/model/ExcelImportResult.java`
- 创建：`src/test/java/com/example/excel/model/ExcelImportResultTest.java`

**步骤 1：编写 ExcelError 测试**

```java
package com.example.excel.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ExcelErrorTest {

    @Test
    void testCreateError() {
        ExcelError error = new ExcelError(1, 2, "username", "abc", "Invalid format");

        assertEquals(1, error.getRowIndex());
        assertEquals(2, error.getColumnIndex());
        assertEquals("username", error.getFieldName());
        assertEquals("abc", error.getErrorValue());
        assertEquals("Invalid format", error.getMessage());
    }

    @Test
    void testToMap() {
        ExcelError error = new ExcelError(1, 2, "username", "abc", "Invalid format");
        var map = error.toMap();

        assertEquals(1, map.get("rowIndex"));
        assertEquals(2, map.get("columnIndex"));
        assertEquals("username", map.get("fieldName"));
    }
}
```

**步骤 2：运行测试验证失败**

运行：`mvn test -Dtest=ExcelErrorTest`
预期：失败

**步骤 3：实现 ExcelError**

```java
package com.example.excel.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

/**
 * Excel 错误信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExcelError {

    /**
     * 行索引（从1开始）
     */
    private int rowIndex;

    /**
     * 列索引（从1开始）
     */
    private int columnIndex;

    /**
     * 字段名
     */
    private String fieldName;

    /**
     * 错误值
     */
    private String errorValue;

    /**
     * 错误消息
     */
    private String message;

    /**
     * 转换为 Map
     */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("rowIndex", rowIndex);
        map.put("columnIndex", columnIndex);
        map.put("fieldName", fieldName);
        map.put("errorValue", errorValue);
        map.put("message", message);
        return map;
    }
}
```

**步骤 4：运行测试验证通过**

运行：`mvn test -Dtest=ExcelErrorTest`
预期：通过

**步骤 5：编写 ExcelImportResult 测试**

```java
package com.example.excel.model;

import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;

class ExcelImportResultTest {

    @Test
    void testCreateResult() {
        List<String> successData = List.of("data1", "data2");
        List<ExcelError> errors = new ArrayList<>();

        ExcelImportResult<String> result = new ExcelImportResult<>(
            successData, errors, 3, 2, 1
        );

        assertEquals(2, result.getSuccessData().size());
        assertEquals(0, result.getErrors().size());
        assertEquals(3, result.getTotalCount());
        assertEquals(2, result.getSuccessCount());
        assertEquals(1, result.getErrorCount());
    }

    @Test
    void testHasErrors() {
        ExcelImportResult<String> result1 = new ExcelImportResult<>(
            List.of("data1"), new ArrayList<>(), 1, 1, 0
        );
        assertFalse(result1.hasErrors());

        List<ExcelError> errors = List.of(new ExcelError(1, 1, "field", "val", "error"));
        ExcelImportResult<String> result2 = new ExcelImportResult<>(
            List.of(), errors, 1, 0, 1
        );
        assertTrue(result2.hasErrors());
    }
}
```

**步骤 6：运行测试验证失败**

运行：`mvn test -Dtest=ExcelImportResultTest`
预期：失败

**步骤 7：实现 ExcelImportResult**

```java
package com.example.excel.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Excel 导入结果
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExcelImportResult<T> {

    /**
     * 成功解析的数据列表
     */
    private List<T> successData;

    /**
     * 错误信息列表
     */
    private List<ExcelError> errors;

    /**
     * 总行数
     */
    private int totalCount;

    /**
     * 成功数量
     */
    private int successCount;

    /**
     * 错误数量
     */
    private int errorCount;

    /**
     * 是否有错误
     */
    public boolean hasErrors() {
        return errors != null && !errors.isEmpty();
    }

    /**
     * 是否全部成功
     */
    public boolean isAllSuccess() {
        return !hasErrors() && successCount == totalCount;
    }
}
```

**步骤 8：运行测试验证通过**

运行：`mvn test -Dtest=ExcelImportResultTest`
预期：通过

**步骤 9：提交**

```bash
git add src/
git commit -m "feat: 实现导入结果和错误模型"
```

---

## 任务 6：实现 ExcelExporter 核心功能

**文件：**
- 创建：`src/main/java/com/example/excel/core/ExcelExporter.java`
- 创建：`src/test/java/com/example/excel/core/ExcelExporterTest.java`
- 创建：`src/test/java/com/example/excel/model/UserData.java`（测试用数据模型）

**步骤 1：创建测试数据模型**

```java
package com.example.excel.model;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

@Data
@ColumnWidth(20)
public class UserData {

    @ExcelProperty("用户ID")
    private Long id;

    @ExcelProperty("用户名")
    private String username;

    @ExcelProperty("邮箱")
    private String email;

    @ExcelProperty("年龄")
    private Integer age;
}
```

**步骤 2：编写简单导出测试**

```java
package com.example.excel.core;

import com.example.excel.config.ExcelExportConfig;
import com.example.excel.model.UserData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ExcelExporterTest {

    @TempDir
    Path tempDir;

    @Test
    void testExportSimple() throws IOException {
        List<UserData> data = List.of(
            new UserData(1L, "user1", "user1@example.com", 25),
            new UserData(2L, "user2", "user2@example.com", 30)
        );

        ExcelExportConfig config = ExcelExportConfig.builder()
            .fileName("test_export.xlsx")
            .sheetName("用户列表")
            .streamMode(true)
            .build();

        File outputFile = tempDir.resolve(config.getFileName()).toFile();

        ExcelExporter exporter = new ExcelExporter();
        exporter.exportSimple(data, config, new FileOutputStream(outputFile));

        assertTrue(outputFile.exists());
        assertTrue(outputFile.length() > 0);
    }
}
```

**步骤 3：运行测试验证失败**

运行：`mvn test -Dtest=ExcelExporterTest`
预期：失败

**步骤 4：实现 ExcelExporter 基础功能**

```java
package com.example.excel.core;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.metadata.WriteTable;
import com.example.excel.config.ExcelExportConfig;
import com.example.excel.exception.ExcelExportException;
import lombok.extern.slf4j.Slf4j;

import java.io.OutputStream;
import java.util.List;

/**
 * Excel 导出器
 */
@Slf4j
public class ExcelExporter {

    /**
     * 简单导出
     *
     * @param data 数据列表
     * @param config 导出配置
     * @param outputStream 输出流
     * @param <T> 数据类型
     */
    public <T> void exportSimple(List<T> data, ExcelExportConfig config,
                                  OutputStream outputStream) {
        if (data == null || data.isEmpty()) {
            log.warn("导出数据为空");
            return;
        }

        try {
            ExcelWriter excelWriter = null;
            try {
                excelWriter = EasyExcel.write(outputStream)
                    .excelType(com.alibaba.excel.enums.ExcelTypeEnum.XLSX)
                    .build();

                WriteSheet writeSheet = EasyExcel.writerSheet(config.getSheetName())
                    .head(data.get(0).getClass())
                    .includeHeaderFiled(config.isIncludeHeader())
                    .autoColumnWidth(config.isAutoColumnWidth())
                    .build();

                if (config.isStreamMode()) {
                    // 流式模式：分批写入
                    int batchSize = config.getBatchSize();
                    for (int i = 0; i < data.size(); i += batchSize) {
                        int end = Math.min(i + batchSize, data.size());
                        List<T> batch = data.subList(i, end);
                        excelWriter.write(batch, writeSheet);
                    }
                } else {
                    // 批量模式：一次性写入
                    excelWriter.write(data, writeSheet);
                }

                log.info("Excel 导出成功，文件名：{}，数据量：{}",
                    config.getFileName(), data.size());
            } finally {
                if (excelWriter != null) {
                    excelWriter.finish();
                }
            }
        } catch (Exception e) {
            log.error("Excel 导出失败", e);
            throw new ExcelExportException(
                ExcelExportException.ExportType.SIMPLE,
                "Excel 导出失败：" + e.getMessage(),
                e
            );
        }
    }
}
```

**步骤 5：运行测试验证通过**

运行：`mvn test -Dtest=ExcelExporterTest::testExportSimple`
预期：通过

**步骤 6：提交**

```bash
git add src/
git commit -m "feat: 实现简单导出功能"
```

---

## 任务 7：实现模板导出功能

**文件：**
- 修改：`src/main/java/com/example/excel/core/ExcelExporter.java`
- 修改：`src/test/java/com/example/excel/core/ExcelExporterTest.java`
- 创建：`src/test/resources/templates/test_template.xlsx`

**步骤 1：创建测试模板**

创建测试模板文件（使用 EasyExcel 创建模板），包含占位符。

**步骤 2：编写模板导出测试**

```java
@Test
void testExportTemplate() throws IOException {
    List<UserData> data = List.of(
        new UserData(1L, "user1", "user1@example.com", 25)
    );

    ExcelExportConfig config = ExcelExportConfig.builder()
        .templatePath("classpath:templates/test_template.xlsx")
        .fileName("test_template_export.xlsx")
        .sheetName("用户列表")
        .build();

    File outputFile = tempDir.resolve(config.getFileName()).toFile();

    ExcelExporter exporter = new ExcelExporter();
    exporter.exportTemplate(data, config, new FileOutputStream(outputFile));

    assertTrue(outputFile.exists());
    assertTrue(outputFile.length() > 0);
}
```

**步骤 3：运行测试验证失败**

运行：`mvn test -Dtest=ExcelExporterTest::testExportTemplate`
预期：失败

**步骤 4：实现模板导出功能**

在 ExcelExporter 类中添加：

```java
/**
 * 模板导出
 *
 * @param data 数据列表
 * @param config 导出配置
 * @param outputStream 输出流
 * @param <T> 数据类型
 */
public <T> void exportTemplate(List<T> data, ExcelExportConfig config,
                                OutputStream outputStream) {
    if (config.getTemplatePath() == null || config.getTemplatePath().isEmpty()) {
        throw new ExcelExportException(
            ExcelExportException.ExportType.TEMPLATE,
            "模板路径不能为空"
        );
    }

    if (data == null || data.isEmpty()) {
        log.warn("导出数据为空");
        return;
    }

    try {
        ExcelWriter excelWriter = null;
        try {
            excelWriter = EasyExcel.write(outputStream)
                .withTemplate(config.getTemplatePath())
                .excelType(com.alibaba.excel.enums.ExcelTypeEnum.XLSX)
                .build();

            WriteSheet writeSheet = EasyExcel.writerSheet()
                .sheetName(config.getSheetName())
                .build();

            if (config.isStreamMode()) {
                int batchSize = config.getBatchSize();
                for (int i = 0; i < data.size(); i += batchSize) {
                    int end = Math.min(i + batchSize, data.size());
                    List<T> batch = data.subList(i, end);
                    excelWriter.fill(batch, writeSheet);
                }
            } else {
                excelWriter.fill(data, writeSheet);
            }

            log.info("Excel 模板导出成功，文件名：{}，数据量：{}",
                config.getFileName(), data.size());
        } finally {
            if (excelWriter != null) {
                excelWriter.finish();
            }
        }
    } catch (Exception e) {
        log.error("Excel 模板导出失败", e);
        throw new ExcelExportException(
            ExcelExportException.ExportType.TEMPLATE,
            "Excel 模板导出失败：" + e.getMessage(),
            e
        );
    }
}
```

**步骤 5：运行测试验证通过**

运行：`mvn test -Dtest=ExcelExporterTest::testExportTemplate`
预期：通过

**步骤 6：提交**

```bash
git add src/
git commit -m "feat: 实现模板导出功能"
```

---

## 任务 8：实现多 Sheet 导出功能

**文件：**
- 修改：`src/main/java/com/example/excel/core/ExcelExporter.java`
- 修改：`src/test/java/com/example/excel/core/ExcelExporterTest.java`
- 创建：`src/main/java/com/example/excel/model/SheetData.java`

**步骤 1：创建 SheetData 模型**

```java
package com.example.excel.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Sheet 数据
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SheetData<T> {

    /**
     * Sheet 名称
     */
    private String sheetName;

    /**
     * 数据列表
     */
    private List<T> data;

    /**
     * 数据类型
     */
    private Class<T> dataType;
}
```

**步骤 2：编写多 Sheet 导出测试**

```java
@Test
void testExportMultiSheet() throws IOException {
    List<SheetData<UserData>> sheets = List.of(
        new SheetData<>("用户1", List.of(
            new UserData(1L, "user1", "user1@example.com", 25)
        ), UserData.class),
        new SheetData<>("用户2", List.of(
            new UserData(2L, "user2", "user2@example.com", 30)
        ), UserData.class)
    );

    ExcelExportConfig config = ExcelExportConfig.builder()
        .fileName("test_multi_sheet.xlsx")
        .streamMode(true)
        .build();

    File outputFile = tempDir.resolve(config.getFileName()).toFile();

    ExcelExporter exporter = new ExcelExporter();
    exporter.exportMultiSheet(sheets, config, new FileOutputStream(outputFile));

    assertTrue(outputFile.exists());
    assertTrue(outputFile.length() > 0);
}
```

**步骤 3：运行测试验证失败**

运行：`mvn test -Dtest=ExcelExporterTest::testExportMultiSheet`
预期：失败

**步骤 4：实现多 Sheet 导出功能**

在 ExcelExporter 类中添加：

```java
/**
 * 多 Sheet 导出
 *
 * @param sheets Sheet 数据列表
 * @param config 导出配置
 * @param outputStream 输出流
 * @param <T> 数据类型
 */
public <T> void exportMultiSheet(List<SheetData<T>> sheets, ExcelExportConfig config,
                                  OutputStream outputStream) {
    if (sheets == null || sheets.isEmpty()) {
        log.warn("Sheet 数据为空");
        return;
    }

    try {
        ExcelWriter excelWriter = null;
        try {
            excelWriter = EasyExcel.write(outputStream)
                .excelType(com.alibaba.excel.enums.ExcelTypeEnum.XLSX)
                .build();

            for (SheetData<T> sheet : sheets) {
                if (sheet.getData() == null || sheet.getData().isEmpty()) {
                    log.warn("Sheet {} 数据为空，跳过", sheet.getSheetName());
                    continue;
                }

                WriteSheet writeSheet = EasyExcel.writerSheet(sheet.getSheetName())
                    .head(sheet.getDataType())
                    .includeHeaderFiled(config.isIncludeHeader())
                    .autoColumnWidth(config.isAutoColumnWidth())
                    .build();

                if (config.isStreamMode()) {
                    int batchSize = config.getBatchSize();
                    for (int i = 0; i < sheet.getData().size(); i += batchSize) {
                        int end = Math.min(i + batchSize, sheet.getData().size());
                        List<T> batch = sheet.getData().subList(i, end);
                        excelWriter.write(batch, writeSheet);
                    }
                } else {
                    excelWriter.write(sheet.getData(), writeSheet);
                }
            }

            log.info("Excel 多 Sheet 导出成功，文件名：{}，Sheet 数量：{}",
                config.getFileName(), sheets.size());
        } finally {
            if (excelWriter != null) {
                excelWriter.finish();
            }
        }
    } catch (Exception e) {
        log.error("Excel 多 Sheet 导出失败", e);
        throw new ExcelExportException(
            ExcelExportException.ExportType.MULTI_SHEET,
            "Excel 多 Sheet 导出失败：" + e.getMessage(),
            e
        );
    }
}
```

**步骤 5：运行测试验证通过**

运行：`mvn test -Dtest=ExcelExporterTest::testExportMultiSheet`
预期：通过

**步骤 6：提交**

```bash
git add src/
git commit -m "feat: 实现多 Sheet 导出功能"
```

---

## 任务 9：实现 ExcelImporter 核心功能

**文件：**
- 创建：`src/main/java/com/example/excel/core/ExcelImporter.java`
- 创建：`src/main/java/com/example/excel/core/ExcelImportListener.java`
- 创建：`src/test/java/com/example/excel/core/ExcelImporterTest.java`

**步骤 1：创建导入监听器**

```java
package com.example.excel.core;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.example.excel.config.ExcelImportConfig;
import com.example.excel.exception.ExcelImportException;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

/**
 * Excel 导入监听器
 */
@Slf4j
public class ExcelImportListener<T> extends AnalysisEventListener<T> {

    private final ExcelImportConfig config;
    private final List<T> dataList = new ArrayList<>();
    private final List<com.example.excel.model.ExcelError> errors = new ArrayList<>();
    private int rowIndex = 0;

    public ExcelImportListener(ExcelImportConfig config) {
        this.config = config;
    }

    @Override
    public void invoke(T data, AnalysisContext context) {
        rowIndex = context.readRowHolder().getRowIndex() + 1;

        try {
            dataList.add(data);
        } catch (Exception e) {
            handleError(rowIndex, 0, "解析数据", e.getMessage());
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        log.info("Excel 导入完成，总行数：{}，成功：{}，错误：{}",
            rowIndex, dataList.size(), errors.size());
    }

    @Override
    public void onException(Exception exception, AnalysisContext context) {
        handleError(rowIndex, 0, "读取数据", exception.getMessage());

        if (config.isStrictValidation()) {
            throw new ExcelImportException(
                ExcelImportException.ImportType.SINGLE_SHEET,
                ExcelImportException.ValidationErrorType.FORMAT,
                exception.getMessage()
            );
        }
    }

    private void handleError(int row, int column, String field, String message) {
        com.example.excel.model.ExcelError error = new com.example.excel.model.ExcelError(
            row, column, field, null, message
        );
        errors.add(error);
        log.error("导入错误：{}", error);
    }

    public List<T> getDataList() {
        return dataList;
    }

    public List<com.example.excel.model.ExcelError> getErrors() {
        return errors;
    }

    public int getRowIndex() {
        return rowIndex;
    }
}
```

**步骤 2：编写简单导入测试**

```java
package com.example.excel.core;

import com.example.excel.config.ExcelImportConfig;
import com.example.excel.model.ExcelImportResult;
import com.example.excel.model.UserData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.File;
import java.io.FileInputStream;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ExcelImporterTest {

    @TempDir
    Path tempDir;

    @Test
    void testImportSimple() throws Exception {
        // 先创建测试文件
        List<UserData> data = List.of(
            new UserData(1L, "user1", "user1@example.com", 25),
            new UserData(2L, "user2", "user2@example.com", 30)
        );

        File testFile = tempDir.resolve("test_import.xlsx").toFile();

        // 使用导出器创建测试文件
        com.example.excel.config.ExcelExportConfig exportConfig =
            com.example.excel.config.ExcelExportConfig.builder()
                .sheetName("用户列表")
                .build();

        ExcelExporter exporter = new ExcelExporter();
        exporter.exportSimple(data, exportConfig, new java.io.FileOutputStream(testFile));

        // 导入测试
        ExcelImportConfig config = ExcelImportConfig.builder()
            .sheetIndex(0)
            .headRowNumber(1)
            .build();

        ExcelImporter importer = new ExcelImporter();
        ExcelImportResult<UserData> result = importer.importExcel(
            new FileInputStream(testFile), UserData.class, config
        );

        assertNotNull(result);
        assertEquals(2, result.getSuccessCount());
        assertFalse(result.hasErrors());
    }
}
```

**步骤 3：运行测试验证失败**

运行：`mvn test -Dtest=ExcelImporterTest`
预期：失败

**步骤 4：实现 ExcelImporter**

```java
package com.example.excel.core;

import com.alibaba.excel.EasyExcel;
import com.example.excel.config.ExcelImportConfig;
import com.example.excel.exception.ExcelImportException;
import com.example.excel.model.ExcelError;
import com.example.excel.model.ExcelImportResult;
import lombok.extern.slf4j.Slf4j;

import java.io.InputStream;
import java.util.List;

/**
 * Excel 导入器
 */
@Slf4j
public class ExcelImporter {

    /**
     * 导入 Excel
     *
     * @param inputStream 输入流
     * @param clazz 数据类型
     * @param config 导入配置
     * @param <T> 数据类型
     * @return 导入结果
     */
    public <T> ExcelImportResult<T> importExcel(InputStream inputStream,
                                                  Class<T> clazz,
                                                  ExcelImportConfig config) {
        if (inputStream == null) {
            throw new ExcelImportException(
                ExcelImportException.ImportType.SINGLE_SHEET,
                ExcelImportException.ValidationErrorType.FORMAT,
                "输入流不能为空"
            );
        }

        try {
            ExcelImportListener<T> listener = new ExcelImportListener<>(config);

            EasyExcel.read(inputStream, clazz, listener)
                .sheet(config.getSheetIndex())
                .headRowNumber(config.getHeadRowNumber())
                .doRead();

            List<T> successData = listener.getDataList();
            List<ExcelError> errors = listener.getErrors();
            int totalCount = listener.getRowIndex();
            int successCount = successData.size();
            int errorCount = errors.size();

            log.info("Excel 导入完成，总数：{}，成功：{}，失败：{}",
                totalCount, successCount, errorCount);

            return new ExcelImportResult<>(
                successData, errors, totalCount, successCount, errorCount
            );
        } catch (Exception e) {
            log.error("Excel 导入失败", e);
            throw new ExcelImportException(
                ExcelImportException.ImportType.SINGLE_SHEET,
                ExcelImportException.ValidationErrorType.FORMAT,
                "Excel 导入失败：" + e.getMessage(),
                e
            );
        }
    }
}
```

**步骤 5：运行测试验证通过**

运行：`mvn test -Dtest=ExcelImporterTest::testImportSimple`
预期：通过

**步骤 6：提交**

```bash
git add src/
git commit -m "feat: 实现简单导入功能"
```

---

## 任务 10：实现 Spring Boot 自动配置

**文件：**
- 创建：`src/main/java/com/example/excel/config/ExcelProperties.java`
- 创建：`src/main/java/com/example/excel/config/ExcelAutoConfiguration.java`
- 创建：`src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`

**步骤 1：创建 ExcelProperties**

```java
package com.example.excel.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Excel 配置属性
 */
@Data
@ConfigurationProperties(prefix = "excel")
public class ExcelProperties {

    /**
     * 模板路径
     */
    private String templatePath = "classpath:templates/";

    /**
     * 默认流式模式
     */
    private boolean streamMode = true;

    /**
     * 默认批次大小
     */
    private int batchSize = 1000;

    /**
     * 写入缓冲区大小
     */
    private int writeBufferSize = 8192;

    /**
     * 读取缓冲区大小
     */
    private int readBufferSize = 8192;
}
```

**步骤 2：创建自动配置类**

```java
package com.example.excel.config;

import com.example.excel.core.ExcelExporter;
import com.example.excel.core.ExcelImporter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * Excel 自动配置
 */
@Slf4j
@AutoConfiguration
@EnableConfigurationProperties(ExcelProperties.class)
public class ExcelAutoConfiguration {

    public ExcelAutoConfiguration(ExcelProperties properties) {
        log.info("初始化 Excel 工具类配置");
        log.info("模板路径：{}", properties.getTemplatePath());
        log.info("流式模式：{}", properties.isStreamMode());
        log.info("批次大小：{}", properties.getBatchSize());
    }

    @Bean
    public ExcelExporter excelExporter(ExcelProperties properties) {
        return new ExcelExporter();
    }

    @Bean
    public ExcelImporter excelImporter() {
        return new ExcelImporter();
    }
}
```

**步骤 3：创建自动配置导入文件**

创建文件：`src/main/resources/META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports`

内容：
```
com.example.excel.config.ExcelAutoConfiguration
```

**步骤 4：提交**

```bash
git add src/
git commit -m "feat: 实现 Spring Boot 自动配置"
```

---

## 任务 11：创建 Web Controller 支持

**文件：**
- 创建：`src/main/java/com/example/excel/controller/ExcelExportController.java`
- 创建：`src/main/java/com/example/excel/controller/ExcelImportController.java`
- 创建：`src/main/java/com/example/excel/model/ExcelExportRequest.java`
- 创建：`src/main/java/com/example/excel/model/ExcelImportRequest.java`
- 创建：`src/test/java/com/example/excel/controller/ExcelControllerTest.java`

**步骤 1：创建导出请求模型**

```java
package com.example.excel.model;

import lombok.Data;

@Data
public class ExcelExportRequest {

    /**
     * 文件名
     */
    private String fileName;

    /**
     * Sheet 名称
     */
    private String sheetName;

    /**
     * 是否使用流式模式
     */
    private Boolean streamMode;
}
```

**步骤 2：创建导入请求模型**

```java
package com.example.excel.model;

import lombok.Data;

@Data
public class ExcelImportRequest {

    /**
     * Sheet 索引
     */
    private Integer sheetIndex;

    /**
     * 表头行数
     */
    private Integer headRowNumber;
}
```

**步骤 3：创建导出 Controller**

```java
package com.example.excel.controller;

import com.example.excel.config.ExcelExportConfig;
import com.example.excel.core.ExcelExporter;
import com.example.excel.model.ExcelExportRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Excel 导出 Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/excel/export")
@RequiredArgsConstructor
public class ExcelExportController {

    private final ExcelExporter excelExporter;

    /**
     * 导出 Excel（简单示例）
     *
     * @param response HTTP 响应
     * @param request 导出请求
     */
    @PostMapping
    public void exportExcel(HttpServletResponse response,
                            @RequestBody ExcelExportRequest request) {
        try {
            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");

            String fileName = request.getFileName() != null ? request.getFileName() : "export.xlsx";
            fileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8)
                .replaceAll("\\+", "%20");
            response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName);

            // 构建配置
            ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName(fileName)
                .sheetName(request.getSheetName() != null ? request.getSheetName() : "Sheet1")
                .streamMode(request.getStreamMode() != null ? request.getStreamMode() : true)
                .build();

            // 导出数据（这里返回空列表作为示例）
            List<?> data = List.of();
            excelExporter.exportSimple(data, config, response.getOutputStream());

            log.info("Excel 导出成功，文件名：{}", fileName);
        } catch (Exception e) {
            log.error("Excel 导出失败", e);
            throw new RuntimeException("导出失败：" + e.getMessage());
        }
    }
}
```

**步骤 4：创建导入 Controller**

```java
package com.example.excel.controller;

import com.example.excel.config.ExcelImportConfig;
import com.example.excel.core.ExcelImporter;
import com.example.excel.model.ExcelImportRequest;
import com.example.excel.model.ExcelImportResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * Excel 导入 Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/excel/import")
@RequiredArgsConstructor
public class ExcelImportController {

    private final ExcelImporter excelImporter;

    /**
     * 导入 Excel
     *
     * @param file Excel 文件
     * @param request 导入请求
     * @return 导入结果
     */
    @PostMapping
    public ExcelImportResult<?> importExcel(
            @RequestParam("file") MultipartFile file,
            ExcelImportRequest request) {
        try {
            // 构建配置
            ExcelImportConfig config = ExcelImportConfig.builder()
                .sheetIndex(request.getSheetIndex() != null ? request.getSheetIndex() : 0)
                .headRowNumber(request.getHeadRowNumber() != null ? request.getHeadRowNumber() : 1)
                .build();

            // 导入数据（这里使用 Object 作为示例）
            ExcelImportResult<?> result = excelImporter.importExcel(
                file.getInputStream(), Object.class, config
            );

            log.info("Excel 导入完成，总数：{}，成功：{}，失败：{}",
                result.getTotalCount(), result.getSuccessCount(), result.getErrorCount());

            return result;
        } catch (Exception e) {
            log.error("Excel 导入失败", e);
            throw new RuntimeException("导入失败：" + e.getMessage());
        }
    }
}
```

**步骤 5：提交**

```bash
git add src/
git commit -m "feat: 创建 Web Controller 支持"
```

---

## 任务 12：创建全局异常处理器

**文件：**
- 创建：`src/main/java/com/example/excel/exception/ExcelGlobalExceptionHandler.java`
- 创建：`src/main/java/com/example/excel/model/Result.java`
- 创建：`src/main/java/com/example/excel/model/ErrorCode.java`

**步骤 1：创建错误码枚举**

```java
package com.example.excel.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 错误码
 */
@Getter
@AllArgsConstructor
public enum ErrorCode {

    SUCCESS(200, "成功"),
    EXCEL_EXPORT_FAILED(4001, "Excel 导出失败"),
    EXCEL_IMPORT_FAILED(4002, "Excel 导入失败"),
    EXCEL_IMPORT_VALIDATION_ERROR(4003, "Excel 导入校验错误"),
    INTERNAL_ERROR(5000, "内部错误");

    private final int code;
    private final String message;
}
```

**步骤 2：创建统一返回结果**

```java
package com.example.excel.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一返回结果
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {

    private int code;
    private String message;
    private T data;

    public static <T> Result<T> ok(T data) {
        return new Result<>(ErrorCode.SUCCESS.getCode(), ErrorCode.SUCCESS.getMessage(), data);
    }

    public static <T> Result<T> error(ErrorCode errorCode) {
        return new Result<>(errorCode.getCode(), errorCode.getMessage(), null);
    }

    public static <T> Result<T> error(int code, String message) {
        return new Result<>(code, message, null);
    }
}
```

**步骤 3：创建全局异常处理器**

```java
package com.example.excel.exception;

import com.example.excel.model.ErrorCode;
import com.example.excel.model.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Excel 全局异常处理器
 */
@Slf4j
@RestControllerAdvice
public class ExcelGlobalExceptionHandler {

    @ExceptionHandler(ExcelExportException.class)
    public Result<Void> handleExcelExportException(ExcelExportException e) {
        log.error("Excel 导出异常", e);
        return Result.error(ErrorCode.EXCEL_EXPORT_FAILED.getCode(), e.getDetailedMessage());
    }

    @ExceptionHandler(ExcelImportException.class)
    public Result<Void> handleExcelImportException(ExcelImportException e) {
        log.error("Excel 导入异常", e);
        return Result.error(ErrorCode.EXCEL_IMPORT_VALIDATION_ERROR.getCode(), e.getDetailedMessage());
    }

    @ExceptionHandler(ExcelException.class)
    public Result<Void> handleExcelException(ExcelException e) {
        log.error("Excel 异常", e);
        return Result.error(ErrorCode.INTERNAL_ERROR.getCode(), e.getDetailedMessage());
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        log.error("系统异常", e);
        return Result.error(ErrorCode.INTERNAL_ERROR.getCode(), "系统错误：" + e.getMessage());
    }
}
```

**步骤 4：提交**

```bash
git add src/
git commit -m "feat: 创建全局异常处理器"
```

---

## 任务 13：创建使用示例

**文件：**
- 创建：`src/main/java/com/example/excel/example/ExcelUsageExample.java`
- 创建：`src/test/java/com/example/excel/example/ExcelUsageExampleTest.java`

**步骤 1：创建使用示例类**

```java
package com.example.excel.example;

import com.example.excel.config.ExcelExportConfig;
import com.example.excel.config.ExcelImportConfig;
import com.example.excel.core.ExcelExporter;
import com.example.excel.core.ExcelImporter;
import com.example.excel.model.ExcelImportResult;
import com.example.excel.model.SheetData;
import com.example.excel.model.UserData;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.List;

/**
 * Excel 工具类使用示例
 */
public class ExcelUsageExample {

    /**
     * 示例 1：简单导出
     */
    public void example1_SimpleExport() throws Exception {
        // 准备数据
        List<UserData> users = List.of(
            new UserData(1L, "张三", "zhangsan@example.com", 25),
            new UserData(2L, "李四", "lisi@example.com", 30),
            new UserData(3L, "王五", "wangwu@example.com", 28)
        );

        // 构建配置
        ExcelExportConfig config = ExcelExportConfig.builder()
            .fileName("用户列表.xlsx")
            .sheetName("用户信息")
            .streamMode(true)
            .batchSize(1000)
            .build();

        // 导出
        ExcelExporter exporter = new ExcelExporter();
        exporter.exportSimple(users, config, new FileOutputStream("用户列表.xlsx"));

        System.out.println("简单导出完成！");
    }

    /**
     * 示例 2：模板导出
     */
    public void example2_TemplateExport() throws Exception {
        List<UserData> users = List.of(
            new UserData(1L, "张三", "zhangsan@example.com", 25)
        );

        ExcelExportConfig config = ExcelExportConfig.builder()
            .templatePath("classpath:templates/user_template.xlsx")
            .fileName("用户模板导出.xlsx")
            .sheetName("用户信息")
            .build();

        ExcelExporter exporter = new ExcelExporter();
        exporter.exportTemplate(users, config, new FileOutputStream("用户模板导出.xlsx"));

        System.out.println("模板导出完成！");
    }

    /**
     * 示例 3：多 Sheet 导出
     */
    public void example3_MultiSheetExport() throws Exception {
        List<SheetData<UserData>> sheets = List.of(
            new SheetData<>("部门A", List.of(
                new UserData(1L, "张三", "zhangsan@example.com", 25)
            ), UserData.class),
            new SheetData<>("部门B", List.of(
                new UserData(2L, "李四", "lisi@example.com", 30)
            ), UserData.class)
        );

        ExcelExportConfig config = ExcelExportConfig.builder()
            .fileName("多部门用户.xlsx")
            .streamMode(true)
            .build();

        ExcelExporter exporter = new ExcelExporter();
        exporter.exportMultiSheet(sheets, config, new FileOutputStream("多部门用户.xlsx"));

        System.out.println("多 Sheet 导出完成！");
    }

    /**
     * 示例 4：简单导入
     */
    public void example4_SimpleImport() throws Exception {
        ExcelImportConfig config = ExcelImportConfig.builder()
            .sheetIndex(0)
            .headRowNumber(1)
            .build();

        ExcelImporter importer = new ExcelImporter();
        ExcelImportResult<UserData> result = importer.importExcel(
            new FileInputStream("用户列表.xlsx"),
            UserData.class,
            config
        );

        System.out.println("导入完成！");
        System.out.println("总数：" + result.getTotalCount());
        System.out.println("成功：" + result.getSuccessCount());
        System.out.println("失败：" + result.getErrorCount());

        if (result.hasErrors()) {
            result.getErrors().forEach(error ->
                System.out.println("错误：" + error.getDetailedMessage())
            );
        }
    }
}
```

**步骤 2：提交**

```bash
git add src/
git commit -m "feat: 创建使用示例"
```

---

## 任务 14：完善测试覆盖

**文件：**
- 修改：`src/test/java/com/example/excel/core/ExcelExporterTest.java`
- 修改：`src/test/java/com/example/excel/core/ExcelImporterTest.java`
- 创建：`src/test/java/com/example/excel/controller/ExcelControllerTest.java`

**步骤 1：完善导出器测试**

添加更多测试用例：
- 测试空数据导出
- 测试大数据量导出
- 测试异常情况

**步骤 2：完善导入器测试**

添加更多测试用例：
- 测试空文件导入
- 测试格式错误文件
- 测试必填校验

**步骤 3：创建 Controller 集成测试**

```java
package com.example.excel.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ExcelControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testExportEndpoint() throws Exception {
        mockMvc.perform(post("/api/excel/export")
                .contentType("application/json")
                .content("{\"fileName\":\"test.xlsx\",\"sheetName\":\"Sheet1\"}"))
            .andExpect(status().isOk());
    }
}
```

**步骤 4：运行所有测试**

运行：`mvn clean test`
预期：所有测试通过

**步骤 5：提交**

```bash
git add src/
git commit -m "feat: 完善测试覆盖"
```

---

## 任务 15：创建 README 文档

**文件：**
- 创建：`README.md`

**步骤 1：创建 README**

```markdown
# EasyExcel 工具类

一个高度可定制的 EasyExcel 工具类，简化 Excel 导出/导入操作。

## 特性

- ✅ 简单易用的 API
- ✅ 支持简单导出、模板导出、多 Sheet 导出
- ✅ 支持流式模式和批量模式
- ✅ 完整的数据校验和错误处理
- ✅ 支持自定义样式和校验策略
- ✅ Spring Boot 自动配置
- ✅ Web 接口支持

## 快速开始

### 添加依赖

```xml
<dependency>
    <groupId>com.example</groupId>
    <artifactId>easyexcel-utils</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 简单导出

```java
List<UserData> users = List.of(
    new UserData(1L, "张三", "zhangsan@example.com", 25)
);

ExcelExportConfig config = ExcelExportConfig.builder()
    .fileName("用户列表.xlsx")
    .sheetName("用户信息")
    .build();

ExcelExporter exporter = new ExcelExporter();
exporter.exportSimple(users, config, new FileOutputStream("用户列表.xlsx"));
```

### 简单导入

```java
ExcelImportConfig config = ExcelImportConfig.builder()
    .sheetIndex(0)
    .headRowNumber(1)
    .build();

ExcelImporter importer = new ExcelImporter();
ExcelImportResult<UserData> result = importer.importExcel(
    new FileInputStream("用户列表.xlsx"),
    UserData.class,
    config
);
```

## 配置

在 `application.yml` 中配置：

```yaml
excel:
  template-path: classpath:templates/
  stream-mode: true
  batch-size: 1000
```

## Web 接口

### 导出接口

```
POST /api/excel/export
Content-Type: application/json

{
  "fileName": "export.xlsx",
  "sheetName": "Sheet1",
  "streamMode": true
}
```

### 导入接口

```
POST /api/excel/import
Content-Type: multipart/form-data

file: <Excel 文件>
```

## 更多示例

查看 `ExcelUsageExample` 类获取更多使用示例。
```

**步骤 2：提交**

```bash
git add README.md
git commit -m "docs: 添加 README 文档"
```

---

## 任务 16：最终验证和构建

**文件：**
- 运行完整构建和测试

**步骤 1：清理并运行完整测试**

运行：`mvn clean test`
预期：所有测试通过

**步骤 2：打包项目**

运行：`mvn clean package`
预期：构建成功，生成 JAR 文件

**步骤 3：验证 JAR 文件**

运行：`ls -lh target/*.jar`
预期：看到生成的 JAR 文件

**步骤 4：提交**

```bash
git add .
git commit -m "chore: 完成项目构建和验证"
```

---

## 总结

本实施计划包含 16 个任务，涵盖了 EasyExcel 工具类的完整实现：

1. ✅ 项目基础结构和依赖配置
2. ✅ 异常体系
3. ✅ 配置对象
4. ✅ 策略接口
5. ✅ 导入结果和错误模型
6. ✅ ExcelExporter 核心功能（简单导出）
7. ✅ 模板导出功能
8. ✅ 多 Sheet 导出功能
9. ✅ ExcelImporter 核心功能
10. ✅ Spring Boot 自动配置
11. ✅ Web Controller 支持
12. ✅ 全局异常处理器
13. ✅ 使用示例
14. ✅ 测试覆盖
15. ✅ README 文档
16. ✅ 最终验证和构建

每个任务都遵循 TDD 原则，先编写测试，再实现功能，最后提交代码。