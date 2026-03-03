package com.example.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.metadata.style.WriteFont;
import com.example.excel.config.ExcelExportConfig;
import com.example.excel.config.ExcelImportConfig;
import com.example.excel.model.ExcelError;
import com.example.excel.model.ExcelImportResult;
import com.example.excel.model.SheetData;
import com.example.excel.model.ValidationResult;
import com.example.excel.strategy.ExcelDataProcessor;
import com.example.excel.strategy.ExcelStyleStrategy;
import com.example.excel.strategy.ExcelValidationStrategy;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ExcelUtils 使用示例
 * 演示如何使用 ExcelUtils 工具类进行 Excel 导入导出操作
 *
 * @author ExcelUtils
 * @since 1.0.0
 */
public class ExcelUsageExample {

    public static void main(String[] args) {
        System.out.println("=== ExcelUtils 使用示例 ===\n");

        // 示例 1：简单导出
        example1_SimpleExport();

        // 示例 2：模板导出
        example2_TemplateExport();

        // 示例 3：多 Sheet 导出
        example3_MultiSheetExport();

        // 示例 4：简单导入
        example4_SimpleImport();

        // 示例 5：自定义校验导入
        example5_CustomValidationImport();

        // 示例 6：自定义样式导出
        example6_CustomStyleExport();

        System.out.println("\n=== 所有示例执行完成 ===");
    }

    /**
     * 示例 1：简单导出
     * 演示如何使用 ExcelExporter 简单地导出数据到 Excel 文件
     */
    private static void example1_SimpleExport() {
        System.out.println("--- 示例 1：简单导出 ---");

        // 创建导出器
        ExcelExporter exporter = new ExcelExporter();

        // 准备测试数据
        List<Product> products = createProductList(100);

        // 配置导出参数
        ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName("output/products_simple.xlsx")
                .sheetName("产品列表")
                .streamMode(true)           // 使用流式模式（适合大数据量）
                .batchSize(500)             // 每批次写入 500 条记录
                .includeHeader(true)        // 包含表头
                .autoColumnWidth(true)      // 自动调整列宽
                .build();

        try {
            // 执行导出
            exporter.exportSimple(products, Product.class, config);
            System.out.println("✓ 简单导出成功，文件: " + config.getFileName());
            System.out.println("  - 导出数据量: " + products.size());
            System.out.println("  - Sheet 名称: " + config.getSheetName());

        } catch (Exception e) {
            System.err.println("✗ 简单导出失败: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println();
    }

    /**
     * 示例 2：模板导出
     * 演示如何基于模板文件导出数据，保持模板的格式和样式
     */
    private static void example2_TemplateExport() {
        System.out.println("--- 示例 2：模板导出 ---");

        // 创建导出器
        ExcelExporter exporter = new ExcelExporter();

        // 准备测试数据
        List<Order> orders = createOrderList(50);

        // 配置导出参数
        ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName("output/orders_template.xlsx")
                .sheetName("订单数据")
                .includeHeader(true)
                .build();

        try {
            // 基于模板导出（模板路径需要根据实际情况修改）
            String templatePath = "src/test/resources/test_template.xlsx";

            // 检查模板文件是否存在
            java.io.File templateFile = new java.io.File(templatePath);
            if (!templateFile.exists()) {
                System.out.println("⚠ 模板文件不存在，跳过模板导出示例");
                System.out.println("  请将模板文件放置在: " + templatePath);
                return;
            }

            exporter.exportTemplate(templatePath, orders, Order.class, config);
            System.out.println("✓ 模板导出成功，文件: " + config.getFileName());
            System.out.println("  - 模板路径: " + templatePath);
            System.out.println("  - 导出数据量: " + orders.size());

        } catch (Exception e) {
            System.err.println("✗ 模板导出失败: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println();
    }

    /**
     * 示例 3：多 Sheet 导出
     * 演示如何在一个 Excel 文件中导出多个 Sheet
     */
    private static void example3_MultiSheetExport() {
        System.out.println("--- 示例 3：多 Sheet 导出 ---");

        // 创建导出器
        ExcelExporter exporter = new ExcelExporter();

        // 准备多个 Sheet 的数据
        List<SheetData<?>> sheetDataList = new ArrayList<>();

        // Sheet 1: 部门信息
        List<Department> departments = createDepartmentList(5);
        sheetDataList.add(SheetData.of("部门信息", departments, Department.class));

        // Sheet 2: 员工信息
        List<Employee> employees = createEmployeeList(50);
        sheetDataList.add(SheetData.of("员工信息", employees, Employee.class));

        // Sheet 3: 薪资信息
        List<Salary> salaries = createSalaryList(50);
        sheetDataList.add(SheetData.of("薪资信息", salaries, Salary.class));

        // 配置导出参数
        ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName("output/company_data_multi_sheet.xlsx")
                .autoColumnWidth(true)
                .includeHeader(true)
                .build();

        try {
            exporter.exportMultiSheet(sheetDataList, config);
            System.out.println("✓ 多 Sheet 导出成功，文件: " + config.getFileName());
            System.out.println("  - Sheet 数量: " + sheetDataList.size());
            sheetDataList.forEach(sheet ->
                    System.out.println("    - " + sheet.getSheetName() + ": " + sheet.getData().size() + " 条记录")
            );

        } catch (Exception e) {
            System.err.println("✗ 多 Sheet 导出失败: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println();
    }

    /**
     * 示例 4：简单导入
     * 演示如何使用 ExcelImporter 从 Excel 文件导入数据
     */
    private static void example4_SimpleImport() {
        System.out.println("--- 示例 4：简单导入 ---");

        // 先导出一个文件用于导入测试
        ExcelExporter exporter = new ExcelExporter();
        ExcelImporter importer = new ExcelImporter();

        List<Product> products = createProductList(20);

        ExcelExportConfig exportConfig = ExcelExportConfig.builder()
                .fileName("output/products_for_import.xlsx")
                .sheetName("产品列表")
                .includeHeader(true)
                .build();

        try {
            // 先导出数据
            exporter.exportSimple(products, Product.class, exportConfig);
            System.out.println("✓ 准备导入测试文件: " + exportConfig.getFileName());

            // 配置导入参数
            ExcelImportConfig importConfig = ExcelImportConfig.builder()
                    .sheetNo(0)                    // 读取第一个 Sheet
                    .headRowNumber(1)             // 表头在第 1 行
                    .strictValidation(false)      // 非严格校验（遇到错误继续）
                    .skipEmptyRows(true)          // 跳过空行
                    .readAll(false)               // 不读取所有数据（读取到空行结束）
                    .build();

            // 执行导入
            ExcelImportResult<Product> result = importer.importExcel(
                    exportConfig.getFileName(),
                    Product.class,
                    importConfig
            );

            // 处理导入结果
            System.out.println("✓ 简单导入完成");
            System.out.println("  - 总数据量: " + result.getTotalCount());
            System.out.println("  - 成功数量: " + result.getSuccessCount());
            System.out.println("  - 失败数量: " + result.getErrorCount());
            System.out.println("  - 是否全部成功: " + result.isAllSuccess());

            // 显示前 3 条数据
            if (!result.getSuccessData().isEmpty()) {
                System.out.println("\n前 3 条导入数据:");
                result.getSuccessData().stream()
                        .limit(3)
                        .forEach(p -> System.out.println("  " + p.getProductId() + " - " + p.getProductName()));
            }

            // 显示错误信息
            if (result.hasErrors()) {
                System.out.println("\n错误信息:");
                result.getErrors().forEach(error ->
                        System.out.println("  行 " + error.getRowIndex() + ": " + error.getMessage())
                );
            }

        } catch (Exception e) {
            System.err.println("✗ 简单导入失败: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println();
    }

    /**
     * 示例 5：自定义校验导入
     * 演示如何使用自定义校验策略进行数据导入
     */
    private static void example5_CustomValidationImport() {
        System.out.println("--- 示例 5：自定义校验导入 ---");

        // 创建导入器和导出器
        ExcelExporter exporter = new ExcelExporter();
        ExcelImporter importer = new ExcelImporter();

        // 创建包含一些错误数据的测试数据
        List<Student> students = createStudentListWithErrors(15);

        // 先导出数据
        String fileName = "output/students_for_validation.xlsx";
        ExcelExportConfig exportConfig = ExcelExportConfig.builder()
                .fileName(fileName)
                .sheetName("学生信息")
                .includeHeader(true)
                .build();

        try {
            exporter.exportSimple(students, Student.class, exportConfig);
            System.out.println("✓ 准备校验测试文件: " + fileName);

            // 创建自定义校验策略
            StudentValidationStrategy validationStrategy = new StudentValidationStrategy();

            // 配置导入参数
            ExcelImportConfig importConfig = ExcelImportConfig.builder()
                    .sheetNo(0)
                    .headRowNumber(1)
                    .strictValidation(false)  // 允许部分数据错误
                    .skipEmptyRows(true)
                    .validationLevel(com.example.excel.strategy.ValidationLevel.STRICT)  // 严格校验级别
                    .build();

            // 执行导入（这里需要配合使用自定义的 Listener）
            // 注意：当前 ExcelImporter 还不支持直接传入校验策略
            // 这里演示如何处理导入结果中的错误
            ExcelImportResult<Student> result = importer.importExcel(fileName, Student.class, importConfig);

            System.out.println("✓ 自定义校验导入完成");
            System.out.println("  - 总数据量: " + result.getTotalCount());
            System.out.println("  - 成功数量: " + result.getSuccessCount());
            System.out.println("  - 失败数量: " + result.getErrorCount());

            // 应用自定义校验
            List<Student> validatedStudents = new ArrayList<>();
            List<ExcelError> validationErrors = new ArrayList<>();

            for (int i = 0; i < result.getSuccessData().size(); i++) {
                Student student = result.getSuccessData().get(i);
                ValidationResult validationResult = validationStrategy.validate(student, i + 2); // +2 因为表头占 1 行

                if (validationResult.isValid()) {
                    validatedStudents.add(student);
                } else {
                    validationErrors.add(new ExcelError(i + 2, null, null, null, validationResult.getErrorMessage()));
                }
            }

            // 添加原有的错误
            validationErrors.addAll(result.getErrors());

            System.out.println("\n自定义校验结果:");
            System.out.println("  - 校验通过: " + validatedStudents.size());
            System.out.println("  - 校验失败: " + validationErrors.size());

            if (!validationErrors.isEmpty()) {
                System.out.println("\n校验失败详情:");
                validationErrors.forEach(error ->
                        System.out.println("  行 " + error.getRowIndex() + ": " + error.getMessage())
                );
            }

        } catch (Exception e) {
            System.err.println("✗ 自定义校验导入失败: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println();
    }

    /**
     * 示例 6：自定义样式导出
     * 演示如何使用自定义样式策略进行数据导出
     */
    private static void example6_CustomStyleExport() {
        System.out.println("--- 示例 6：自定义样式导出 ---");

        // 创建导出器
        ExcelExporter exporter = new ExcelExporter();

        // 准备测试数据
        List<SalesRecord> salesRecords = createSalesRecords(30);

        // 配置导出参数
        ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName("output/sales_records_custom_style.xlsx")
                .sheetName("销售记录")
                .autoColumnWidth(false)  // 关闭自动列宽，使用自定义样式
                .includeHeader(true)
                .build();

        try {
            // 注意：当前 ExcelExporter 还不支持直接传入样式策略
            // 这里演示如何配置和使用基本导出功能
            exporter.exportSimple(salesRecords, SalesRecord.class, config);
            System.out.println("✓ 自定义样式导出成功，文件: " + config.getFileName());
            System.out.println("  - 导出数据量: " + salesRecords.size());

            // 如果需要自定义样式，可以通过实现 ExcelStyleStrategy 接口
            // 并在 ExcelExporter 中添加样式策略支持

        } catch (Exception e) {
            System.err.println("✗ 自定义样式导出失败: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println();
    }

    // ==================== 数据创建方法 ====================

    /**
     * 创建产品列表
     */
    private static List<Product> createProductList(int count) {
        List<Product> products = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            products.add(Product.builder()
                    .productId((long) i)
                    .productName("产品-" + String.format("%04d", i))
                    .category("电子产品")
                    .price(100.0 + (i % 50) * 10)
                    .stock(i * 10)
                    .createTime(LocalDateTime.now().minusDays(i))
                    .build());
        }
        return products;
    }

    /**
     * 创建订单列表
     */
    private static List<Order> createOrderList(int count) {
        List<Order> orders = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            orders.add(Order.builder()
                    .orderId("ORD-" + String.format("%06d", i))
                    .productName("产品-" + String.format("%04d", i % 20 + 1))
                    .quantity(i % 10 + 1)
                    .unitPrice(100.0 + (i % 30) * 10)
                    .totalAmount((i % 10 + 1) * (100.0 + (i % 30) * 10))
                    .orderDate(LocalDate.now().minusDays(i))
                    .status(i % 3 == 0 ? "已完成" : (i % 2 == 0 ? "处理中" : "待付款"))
                    .build());
        }
        return orders;
    }

    /**
     * 创建部门列表
     */
    private static List<Department> createDepartmentList(int count) {
        List<Department> departments = new ArrayList<>();
        String[] deptNames = {"技术部", "市场部", "人事部", "财务部", "运营部"};
        for (int i = 1; i <= count; i++) {
            departments.add(Department.builder()
                    .deptId((long) i)
                    .deptName(deptNames[(i - 1) % deptNames.length])
                    .manager("经理" + i)
                    .employeeCount(i * 5 + 10)
                    .establishDate(LocalDate.of(2020, 1, 1).plusMonths(i))
                    .build());
        }
        return departments;
    }

    /**
     * 创建员工列表
     */
    private static List<Employee> createEmployeeList(int count) {
        List<Employee> employees = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            employees.add(Employee.builder()
                    .employeeId((long) i)
                    .employeeName("员工" + i)
                    .deptId((long) (i % 5 + 1))
                    .position("工程师" + (i % 3 + 1))
                    .salary(8000 + (i % 5) * 2000)
                    .joinDate(LocalDate.of(2023, 1, 1).plusDays(i * 7))
                    .status("在职")
                    .build());
        }
        return employees;
    }

    /**
     * 创建薪资列表
     */
    private static List<Salary> createSalaryList(int count) {
        List<Salary> salaries = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            salaries.add(Salary.builder()
                    .employeeId((long) i)
                    .employeeName("员工" + i)
                    .baseSalary(8000 + (i % 5) * 2000)
                    .bonus(1000 + (i % 3) * 500)
                    .deduction(500 + (i % 2) * 200)
                    .actualSalary(8500 + (i % 5) * 2000 + (i % 3) * 500 - (500 + (i % 2) * 200))
                    .payDate(LocalDate.of(2024, 3, 1))
                    .build());
        }
        return salaries;
    }

    /**
     * 创建包含错误数据的学生列表
     */
    private static List<Student> createStudentListWithErrors(int count) {
        List<Student> students = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            Student.StudentBuilder builder = Student.builder()
                    .studentId((long) i);

            // 模拟一些错误数据
            if (i % 5 == 0) {
                // 年龄不合法
                builder.studentName("学生" + i)
                        .age(-5)
                        .grade(i % 6 + 1)
                        .score(85.0);
            } else if (i % 7 == 0) {
                // 分数不合法
                builder.studentName("学生" + i)
                        .age(15 + (i % 5))
                        .grade(i % 6 + 1)
                        .score(150.0);
            } else if (i % 11 == 0) {
                // 姓名为空
                builder.studentName("")
                        .age(15 + (i % 5))
                        .grade(i % 6 + 1)
                        .score(85.0);
            } else {
                // 正常数据
                builder.studentName("学生" + i)
                        .age(15 + (i % 5))
                        .grade(i % 6 + 1)
                        .score(60.0 + (i % 40));
            }

            students.add(builder.build());
        }
        return students;
    }

    /**
     * 创建销售记录
     */
    private static List<SalesRecord> createSalesRecords(int count) {
        List<SalesRecord> records = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            records.add(SalesRecord.builder()
                    .recordId((long) i)
                    .productName("产品-" + String.format("%04d", i % 10 + 1))
                    .salesPerson("销售员" + (i % 5 + 1))
                    .quantity(i % 20 + 1)
                    .amount(1000.0 * (i % 20 + 1))
                    .salesDate(LocalDate.now().minusDays(i))
                    .region("区域" + (i % 4 + 1))
                    .build());
        }
        return records;
    }

    // ==================== 自定义校验策略 ====================

    /**
     * 学生数据校验策略
     */
    private static class StudentValidationStrategy implements ExcelValidationStrategy<Student> {

        @Override
        public ValidationResult validate(Student data, int rowIndex) {
            // 校验姓名
            if (data.getStudentName() == null || data.getStudentName().trim().isEmpty()) {
                return ValidationResult.failure("学生姓名不能为空");
            }

            // 校验年龄
            if (data.getAge() == null || data.getAge() < 6 || data.getAge() > 25) {
                return ValidationResult.failure("学生年龄必须在 6-25 岁之间，当前值: " + data.getAge());
            }

            // 校验年级
            if (data.getGrade() == null || data.getGrade() < 1 || data.getGrade() > 6) {
                return ValidationResult.failure("年级必须在 1-6 之间，当前值: " + data.getGrade());
            }

            // 校验分数
            if (data.getScore() == null || data.getScore() < 0 || data.getScore() > 100) {
                return ValidationResult.failure("分数必须在 0-100 之间，当前值: " + data.getScore());
            }

            return ValidationResult.success();
        }

        @Override
        public boolean isEnabled() {
            return true;
        }
    }

    // ==================== 数据模型类 ====================

    /**
     * 产品数据模型
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @HeadRowHeight(20)
    @ContentRowHeight(18)
    public static class Product {

        @ExcelProperty(value = "产品ID", index = 0)
        @ColumnWidth(15)
        private Long productId;

        @ExcelProperty(value = "产品名称", index = 1)
        @ColumnWidth(25)
        private String productName;

        @ExcelProperty(value = "分类", index = 2)
        @ColumnWidth(15)
        private String category;

        @ExcelProperty(value = "价格", index = 3)
        @ColumnWidth(12)
        private Double price;

        @ExcelProperty(value = "库存", index = 4)
        @ColumnWidth(10)
        private Integer stock;

        @ExcelProperty(value = "创建时间", index = 5)
        @ColumnWidth(20)
        private LocalDateTime createTime;
    }

    /**
     * 订单数据模型
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @HeadRowHeight(20)
    @ContentRowHeight(18)
    public static class Order {

        @ExcelProperty(value = "订单号", index = 0)
        @ColumnWidth(18)
        private String orderId;

        @ExcelProperty(value = "产品名称", index = 1)
        @ColumnWidth(25)
        private String productName;

        @ExcelProperty(value = "数量", index = 2)
        @ColumnWidth(10)
        private Integer quantity;

        @ExcelProperty(value = "单价", index = 3)
        @ColumnWidth(12)
        private Double unitPrice;

        @ExcelProperty(value = "总金额", index = 4)
        @ColumnWidth(15)
        private Double totalAmount;

        @ExcelProperty(value = "订单日期", index = 5)
        @ColumnWidth(15)
        private LocalDate orderDate;

        @ExcelProperty(value = "状态", index = 6)
        @ColumnWidth(12)
        private String status;
    }

    /**
     * 部门数据模型
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @HeadRowHeight(20)
    @ContentRowHeight(18)
    public static class Department {

        @ExcelProperty(value = "部门ID", index = 0)
        @ColumnWidth(12)
        private Long deptId;

        @ExcelProperty(value = "部门名称", index = 1)
        @ColumnWidth(20)
        private String deptName;

        @ExcelProperty(value = "负责人", index = 2)
        @ColumnWidth(15)
        private String manager;

        @ExcelProperty(value = "员工人数", index = 3)
        @ColumnWidth(12)
        private Integer employeeCount;

        @ExcelProperty(value = "成立日期", index = 4)
        @ColumnWidth(15)
        private LocalDate establishDate;
    }

    /**
     * 员工数据模型
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @HeadRowHeight(20)
    @ContentRowHeight(18)
    public static class Employee {

        @ExcelProperty(value = "员工ID", index = 0)
        @ColumnWidth(12)
        private Long employeeId;

        @ExcelProperty(value = "员工姓名", index = 1)
        @ColumnWidth(15)
        private String employeeName;

        @ExcelProperty(value = "部门ID", index = 2)
        @ColumnWidth(12)
        private Long deptId;

        @ExcelProperty(value = "职位", index = 3)
        @ColumnWidth(18)
        private String position;

        @ExcelProperty(value = "薪资", index = 4)
        @ColumnWidth(12)
        private Integer salary;

        @ExcelProperty(value = "入职日期", index = 5)
        @ColumnWidth(15)
        private LocalDate joinDate;

        @ExcelProperty(value = "状态", index = 6)
        @ColumnWidth(10)
        private String status;
    }

    /**
     * 薪资数据模型
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @HeadRowHeight(20)
    @ContentRowHeight(18)
    public static class Salary {

        @ExcelProperty(value = "员工ID", index = 0)
        @ColumnWidth(12)
        private Long employeeId;

        @ExcelProperty(value = "员工姓名", index = 1)
        @ColumnWidth(15)
        private String employeeName;

        @ExcelProperty(value = "基本工资", index = 2)
        @ColumnWidth(12)
        private Integer baseSalary;

        @ExcelProperty(value = "奖金", index = 3)
        @ColumnWidth(10)
        private Integer bonus;

        @ExcelProperty(value = "扣除", index = 4)
        @ColumnWidth(10)
        private Integer deduction;

        @ExcelProperty(value = "实发工资", index = 5)
        @ColumnWidth(12)
        private Integer actualSalary;

        @ExcelProperty(value = "发放日期", index = 6)
        @ColumnWidth(15)
        private LocalDate payDate;
    }

    /**
     * 学生数据模型
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @HeadRowHeight(20)
    @ContentRowHeight(18)
    public static class Student {

        @ExcelProperty(value = "学生ID", index = 0)
        @ColumnWidth(12)
        private Long studentId;

        @ExcelProperty(value = "学生姓名", index = 1)
        @ColumnWidth(15)
        private String studentName;

        @ExcelProperty(value = "年龄", index = 2)
        @ColumnWidth(10)
        private Integer age;

        @ExcelProperty(value = "年级", index = 3)
        @ColumnWidth(10)
        private Integer grade;

        @ExcelProperty(value = "分数", index = 4)
        @ColumnWidth(10)
        private Double score;
    }

    /**
     * 销售记录数据模型
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @HeadRowHeight(20)
    @ContentRowHeight(18)
    public static class SalesRecord {

        @ExcelProperty(value = "记录ID", index = 0)
        @ColumnWidth(12)
        private Long recordId;

        @ExcelProperty(value = "产品名称", index = 1)
        @ColumnWidth(25)
        private String productName;

        @ExcelProperty(value = "销售员", index = 2)
        @ColumnWidth(15)
        private String salesPerson;

        @ExcelProperty(value = "销售数量", index = 3)
        @ColumnWidth(12)
        private Integer quantity;

        @ExcelProperty(value = "销售金额", index = 4)
        @ColumnWidth(15)
        private Double amount;

        @ExcelProperty(value = "销售日期", index = 5)
        @ColumnWidth(15)
        private LocalDate salesDate;

        @ExcelProperty(value = "区域", index = 6)
        @ColumnWidth(12)
        private String region;
    }
}
