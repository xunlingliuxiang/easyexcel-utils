# EasyExcel Utils

一个功能强大、易于使用的 EasyExcel 工具类库，简化 Excel 导出/导入操作，支持模板导出、大数据量处理、自定义样式和完整的数据校验。

## 项目简介

EasyExcel Utils 是基于阿里巴巴 EasyExcel 框架封装的工具类库，提供了简洁易用的 API 来处理 Excel 文件的导入和导出。该工具类库采用分层架构设计，支持高度可定制化的配置，适用于各种业务场景。

### 主要特点

- **简单易用**：提供简洁的 API，几行代码即可完成 Excel 导入导出
- **高性能**：支持流式处理，轻松处理百万级数据
- **灵活配置**：支持多种导出方式（简单导出、模板导出、多 Sheet 导出）
- **数据校验**：内置完整的数据校验机制，支持自定义校验策略
- **异常处理**：完善的异常体系，提供详细的错误信息
- **Spring Boot 集成**：开箱即用的 Spring Boot 自动配置
- **REST API**：提供完整的 RESTful API 接口
- **Swagger 文档**：集成 SpringDoc OpenAPI，自动生成 API 文档

## 技术栈

- **Java**: 17+
- **Spring Boot**: 3.2.4
- **EasyExcel**: 3.3.4
- **Lombok**: 1.18.30
- **SpringDoc OpenAPI**: 2.3.0

## 快速开始

### 1. 添加依赖

```xml
<dependency>
    <groupId>com.example</groupId>
    <artifactId>easyexcel-utils</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 2. 配置 application.yml

```yaml
excel:
  template-path: classpath:templates/
  stream-mode: true
  batch-size: 1000
  write-buffer-size: 8192
  read-buffer-size: 8192
```

### 3. 创建数据模型

```java
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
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

### 4. 导出 Excel

```java
@RestController
@RequiredArgsConstructor
public class UserController {

    private final ExcelExporter excelExporter;

    @GetMapping("/export")
    public void exportUsers(HttpServletResponse response) throws IOException {
        // 准备数据
        List<UserData> data = userService.getAllUsers();

        // 配置导出参数
        ExcelExportConfig config = ExcelExportConfig.builder()
            .fileName("用户列表.xlsx")
            .sheetName("用户信息")
            .streamMode(true)
            .autoColumnWidth(true)
            .build();

        // 执行导出
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=users.xlsx");
        
        excelExporter.exportSimple(data, UserData.class, config);
    }
}
```

### 5. 导入 Excel

```java
@RestController
@RequiredArgsConstructor
public class UserController {

    private final ExcelImporter excelImporter;

    @PostMapping("/import")
    public ResponseEntity<String> importUsers(@RequestParam("file") MultipartFile file) {
        // 配置导入参数
        ExcelImportConfig config = ExcelImportConfig.builder()
            .sheetNo(0)
            .headRowNumber(1)
            .skipEmptyRows(true)
            .validationLevel(ValidationLevel.BASIC)
            .build();

        // 执行导入
        ExcelImportResult<UserData> result = excelImporter.importExcel(
            file.getOriginalFilename(), 
            UserData.class, 
            config
        );

        // 处理结果
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body("导入失败，共有 " + result.getErrorCount() + " 条错误");
        }
        
        userService.saveUsers(result.getSuccessData());
        return ResponseEntity.ok("成功导入 " + result.getSuccessCount() + " 条数据");
    }
}
```

## 使用示例

### 简单导出

```java
List<UserData> data = List.of(
    new UserData(1L, "张三", "zhangsan@example.com", 25),
    new UserData(2L, "李四", "lisi@example.com", 30)
);

ExcelExportConfig config = ExcelExportConfig.builder()
    .fileName("用户列表.xlsx")
    .sheetName("用户信息")
    .streamMode(true)
    .batchSize(1000)
    .build();

excelExporter.exportSimple(data, UserData.class, config);
```

### 基于模板导出

```java
List<UserData> data = userService.getAllUsers();

ExcelExportConfig config = ExcelExportConfig.builder()
    .fileName("用户报表.xlsx")
    .sheetName("数据")
    .build();

excelExporter.exportTemplate(
    "classpath:templates/user_template.xlsx",
    data,
    UserData.class,
    config
);
```

### 多 Sheet 导出

```java
List<SheetData<?>> sheetDataList = List.of(
    new SheetData<>("用户信息", userList, UserData.class),
    new SheetData<>("订单信息", orderList, OrderData.class),
    new SheetData<>("产品信息", productList, ProductData.class)
);

ExcelExportConfig config = ExcelExportConfig.builder()
    .fileName("综合报表.xlsx")
    .autoColumnWidth(true)
    .build();

excelExporter.exportMultiSheet(sheetDataList, config);
```

### 简单导入

```java
ExcelImportConfig config = ExcelImportConfig.builder()
    .sheetNo(0)
    .headRowNumber(1)
    .skipEmptyRows(true)
    .strictTypeCheck(false)
    .validationLevel(ValidationLevel.STRICT)
    .build();

ExcelImportResult<UserData> result = excelImporter.importExcel(
    "users.xlsx",
    UserData.class,
    config
);

// 检查结果
if (result.hasErrors()) {
    result.getErrors().forEach(error -> {
        System.err.println(error.getDetailedMessage());
    });
} else {
    userService.saveUsers(result.getSuccessData());
}
```

## 配置说明

### ExcelExportConfig

| 参数 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| fileName | String | - | 输出文件名 |
| sheetName | String | "Sheet1" | Sheet 名称 |
| templatePath | String | - | 模板文件路径 |
| streamMode | boolean | true | 是否使用流式模式 |
| batchSize | int | 1000 | 批次大小 |
| writeBufferSize | int | 8192 | 写入缓冲区大小 |
| includeHeader | boolean | true | 是否包含表头 |
| autoColumnWidth | boolean | true | 是否自动列宽 |

### ExcelImportConfig

| 参数 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| sheetName | String | - | Sheet 名称 |
| sheetNo | int | 0 | Sheet 索引 |
| headRowNumber | int | 1 | 表头行数 |
| skipEmptyRows | boolean | true | 是否跳过空行 |
| strictTypeCheck | boolean | false | 是否严格类型校验 |
| validationLevel | ValidationLevel | BASIC | 校验级别 |
| readBufferSize | int | 8192 | 读取缓冲区大小 |

### ValidationLevel

- **BASIC**: 基础校验（必填、格式）
- **STRICT**: 严格校验（包括数据范围、业务规则）
- **CUSTOM**: 自定义校验

## REST API

项目提供了完整的 RESTful API 接口，可通过 Swagger UI 查看详细文档。

### 启动应用

```bash
mvn spring-boot:run
```

### 访问 Swagger UI

打开浏览器访问：`http://localhost:8080/swagger-ui.html`

### 导出接口

#### 简单导出

```
POST /api/excel/export/simple
Content-Type: application/json

{
  "fileName": "users.xlsx",
  "sheetName": "用户信息",
  "dataClass": "com.example.excel.model.UserData",
  "data": "[{\"id\":1,\"username\":\"张三\",\"email\":\"zhangsan@example.com\",\"age\":25}]"
}
```

#### 模板导出

```
POST /api/excel/export/template
Content-Type: application/json

{
  "fileName": "report.xlsx",
  "templatePath": "classpath:templates/template.xlsx",
  "sheetName": "数据",
  "dataClass": "com.example.excel.model.UserData",
  "data": "[{\"id\":1,\"username\":\"张三\"}]"
}
```

#### 多 Sheet 导出

```
POST /api/excel/export/multi-sheet
Content-Type: application/json

{
  "fileName": "report.xlsx",
  "sheetDataList": [
    {
      "sheetName": "用户",
      "dataClass": "com.example.excel.model.UserData",
      "dataJson": "[{\"id\":1,\"username\":\"张三\"}]"
    },
    {
      "sheetName": "订单",
      "dataClass": "com.example.excel.model.OrderData",
      "dataJson": "[{\"id\":1,\"orderNo\":\"ORD001\"}]"
    }
  ]
}
```

### 导入接口

#### 简单导入

```
POST /api/excel/import/simple
Content-Type: multipart/form-data

file: <Excel 文件>
dataClass: com.example.excel.model.UserData
sheetNo: 0
headRowNumber: 1
skipEmptyRows: true
strictTypeCheck: false
validationStrategy: BASIC
```

#### 批量导入

```
POST /api/excel/import/batch
Content-Type: multipart/form-data

files: <多个 Excel 文件>
dataClass: com.example.excel.model.UserData
sheetNo: 0
headRowNumber: 1
skipEmptyRows: true
validationStrategy: BASIC
```

## 异常处理

项目提供了完善的异常体系，包含以下异常类：

### ExcelException

所有 Excel 异常的基类，包含详细的错误信息：

- **rowIndex**: 行索引
- **columnIndex**: 列索引
- **fieldName**: 字段名
- **errorValue**: 错误值

### ExcelExportException

Excel 导出异常，包含导出类型：

- **SIMPLE**: 简单导出
- **TEMPLATE**: 模板导出
- **MULTI_SHEET**: 多 Sheet 导出

### ExcelImportException

Excel 导入异常，包含导入类型和校验错误类型：

- **ImportType**: SINGLE_SHEET, MULTI_SHEET
- **ValidationErrorType**: REQUIRED, FORMAT, CUSTOM

## 全局异常处理

项目集成了全局异常处理器，统一处理所有异常并返回友好的错误信息：

```java
@RestControllerAdvice
public class ExcelGlobalExceptionHandler {

    @ExceptionHandler(ExcelExportException.class)
    public ResponseEntity<Result<String>> handleExportException(ExcelExportException e) {
        log.error("Excel 导出异常", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(Result.error("导出失败：" + e.getMessage()));
    }

    @ExceptionHandler(ExcelImportException.class)
    public ResponseEntity<Result<String>> handleImportException(ExcelImportException e) {
        log.error("Excel 导入异常", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(Result.error("导入失败：" + e.getMessage()));
    }
}
```

## 常见问题

### 1. 如何处理大数据量导出？

使用流式模式（streamMode = true），系统会自动分批写入数据，避免内存溢出：

```java
ExcelExportConfig config = ExcelExportConfig.builder()
    .streamMode(true)
    .batchSize(1000)
    .build();
```

### 2. 如何自定义样式？

可以通过实现 `ExcelStyleStrategy` 接口来自定义样式：

```java
public class CustomStyleStrategy implements ExcelStyleStrategy {
    @Override
    public void applyStyle(Cell cell, CellDataTypeEnum dataType, Object value,
                          int rowIndex, int columnIndex) {
        // 自定义样式逻辑
    }
}
```

### 3. 如何自定义数据校验？

实现 `ExcelValidationStrategy` 接口：

```java
public class CustomValidationStrategy implements ExcelValidationStrategy {
    @Override
    public ValidationResult validate(String fieldName, Object value,
                                      int rowIndex, int columnIndex) {
        if (value == null || value.toString().isEmpty()) {
            return ValidationResult.failure(fieldName + " 不能为空");
        }
        return ValidationResult.success();
    }
}
```

### 4. 如何处理导入错误？

导入结果中包含详细的错误信息：

```java
ExcelImportResult<UserData> result = excelImporter.importExcel(...);

if (result.hasErrors()) {
    for (ExcelError error : result.getErrors()) {
        System.err.println(error.getDetailedMessage());
        // 输出示例：第3行第2列[username]：用户名不能为空（错误值：null）
    }
}
```

### 5. 如何使用模板导出？

准备一个 Excel 模板文件，使用占位符标记需要填充的数据位置，然后调用模板导出方法：

```java
excelExporter.exportTemplate(
    "classpath:templates/template.xlsx",
    data,
    UserData.class,
    config
);
```

### 6. 如何设置响应头以便浏览器下载文件？

```java
response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
response.setCharacterEncoding("UTF-8");

String encodedFileName = URLEncoder.encode("用户列表.xlsx", "UTF-8")
    .replaceAll("\\+", "%20");

response.setHeader("Content-Disposition",
    "attachment; filename*=UTF-8''" + encodedFileName);
```

## 项目结构

```
easyexcel-utils/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── example/
│   │   │           └── excel/
│   │   │               ├── config/           # 配置类
│   │   │               │   ├── ExcelAutoConfiguration.java
│   │   │               │   ├── ExcelExportConfig.java
│   │   │               │   ├── ExcelImportConfig.java
│   │   │               │   └── ExcelProperties.java
│   │   │               ├── controller/       # 控制器
│   │   │               │   ├── ExcelExportController.java
│   │   │               │   └── ExcelImportController.java
│   │   │               ├── core/             # 核心类
│   │   │               │   ├── ExcelExporter.java
│   │   │               │   ├── ExcelImporter.java
│   │   │               │   └── ExcelImportListener.java
│   │   │               ├── exception/        # 异常类
│   │   │               │   ├── ExcelException.java
│   │   │               │   ├── ExcelExportException.java
│   │   │               │   ├── ExcelImportException.java
│   │   │               │   └── ExcelGlobalExceptionHandler.java
│   │   │               ├── model/            # 模型类
│   │   │               │   ├── ExcelError.java
│   │   │               │   ├── ExcelExportRequest.java
│   │   │               │   ├── ExcelImportRequest.java
│   │   │               │   ├── ExcelImportResult.java
│   │   │               │   ├── Result.java
│   │   │               │   ├── SheetData.java
│   │   │               │   ├── SheetDataDTO.java
│   │   │               │   ├── TemplateData.java
│   │   │               │   └── ValidationResult.java
│   │   │               ├── strategy/         # 策略接口
│   │   │               │   ├── ExcelStyleStrategy.java
│   │   │               │   ├── ExcelValidationStrategy.java
│   │   │               │   ├── ExcelDataProcessor.java
│   │   │               │   └── ValidationLevel.java
│   │   │               └── ExcelUtilsApplication.java
│   │   └── resources/
│   │       ├── application.yml
│   │       └── META-INF/
│   │           └── spring/
│   │               └── org.springframework.boot.autoconfigure.AutoConfiguration.imports
│   └── test/                        # 测试代码
│       ├── java/
│       └── resources/
├── docs/                           # 文档
│   └── plans/
│       └── 2026-03-03-easyexcel-utils-implementation-plan.md
├── pom.xml
└── README.md
```

## 运行测试

```bash
# 运行所有测试
mvn test

# 运行特定测试类
mvn test -Dtest=ExcelExporterTest

# 运行特定测试方法
mvn test -Dtest=ExcelExporterTest#testExportSimple
```

## 构建

```bash
# 打包
mvn clean package

# 跳过测试打包
mvn clean package -DskipTests

# 安装到本地仓库
mvn clean install
```

## 许可证

本项目采用 MIT 许可证。

## 贡献

欢迎提交 Issue 和 Pull Request！

## 联系方式

如有问题或建议，请通过以下方式联系：

- 提交 Issue
- 发送邮件

## 更新日志

### v1.0.0 (2026-03-03)

- 初始版本发布
- 实现简单导出功能
- 实现模板导出功能
- 实现多 Sheet 导出功能
- 实现简单导入功能
- 实现批量导入功能
- 完善异常体系
- 集成 Swagger 文档
- 提供完整的 REST API
- 添加单元测试

## 致谢

- [EasyExcel](https://github.com/alibaba/easyexcel) - 阿里巴巴开源的 Excel 处理框架
- [Spring Boot](https://spring.io/projects/spring-boot) - Spring Boot 框架
- [Lombok](https://projectlombok.org/) - 简化 Java 代码