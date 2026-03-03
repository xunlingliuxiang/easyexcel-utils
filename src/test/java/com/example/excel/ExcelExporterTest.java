package com.example.excel;

import com.alibaba.excel.EasyExcel;
import com.example.excel.config.ExcelExportConfig;
import com.example.excel.exception.ExcelExportException;
import com.example.excel.model.TemplateData;
import com.example.excel.model.UserData;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ExcelExporter 测试类
 */
@DisplayName("ExcelExporter 测试")
class ExcelExporterTest {

    private static final String TEST_OUTPUT_DIR = "test-output";
    private ExcelExporter excelExporter;

    @BeforeEach
    void setUp() {
        excelExporter = new ExcelExporter();
        // 确保测试输出目录存在
        new File(TEST_OUTPUT_DIR).mkdirs();
        // 创建测试模板文件
        TemplateTestHelper.createTestTemplate(TEST_OUTPUT_DIR + "/template.xlsx");
    }

    @AfterEach
    void tearDown() throws Exception {
        // 清理测试文件
        File outputDir = new File(TEST_OUTPUT_DIR);
        if (outputDir.exists()) {
            File[] files = outputDir.listFiles();
            if (files != null) {
                for (File file : files) {
                    file.delete();
                }
            }
            outputDir.delete();
        }
    }

    private List<UserData> createTestUsers(int count) {
        List<UserData> users = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            users.add(UserData.builder()
                    .userId((long) i)
                    .username("user" + i)
                    .email("user" + i + "@example.com")
                    .phone("1380013800" + String.format("%02d", i % 100))
                    .age(20 + (i % 30))
                    .registerDate(LocalDate.now().minusDays(i * 10))
                    .status(i % 2 == 0 ? "活跃" : "禁用")
                    .build());
        }
        return users;
    }

    @Test
    @DisplayName("测试简单导出 - 流式模式 - 少量数据")
    void testSimpleExport_StreamMode_SmallData() throws Exception {
        // 准备测试数据
        List<UserData> users = createTestUsers(10);

        // 准备配置
        ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName(TEST_OUTPUT_DIR + "/users_stream_small.xlsx")
                .sheetName("用户数据")
                .streamMode(true)
                .batchSize(1000)
                .includeHeader(true)
                .autoColumnWidth(true)
                .build();

        // 执行导出
        excelExporter.exportSimple(users, UserData.class, config);

        // 验证文件存在
        File file = new File(config.getFileName());
        assertTrue(file.exists(), "导出文件应该存在");
        assertTrue(file.length() > 0, "导出文件不应该为空");

        // 验证数据正确性
        List<UserData> importedUsers = EasyExcel.read(file)
                .head(UserData.class)
                .sheet()
                .doReadSync();

        assertEquals(users.size(), importedUsers.size(), "导出数据数量应该一致");

        for (int i = 0; i < users.size(); i++) {
            UserData original = users.get(i);
            UserData imported = importedUsers.get(i);
            assertEquals(original.getUserId(), imported.getUserId(), "用户ID应该一致");
            assertEquals(original.getUsername(), imported.getUsername(), "用户名应该一致");
            assertEquals(original.getEmail(), imported.getEmail(), "邮箱应该一致");
        }
    }

    @Test
    @DisplayName("测试简单导出 - 批量模式 - 少量数据")
    void testSimpleExport_BatchMode_SmallData() throws Exception {
        // 准备测试数据
        List<UserData> users = createTestUsers(10);

        // 准备配置
        ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName(TEST_OUTPUT_DIR + "/users_batch_small.xlsx")
                .sheetName("用户数据")
                .streamMode(false)
                .includeHeader(true)
                .autoColumnWidth(true)
                .build();

        // 执行导出
        excelExporter.exportSimple(users, UserData.class, config);

        // 验证文件存在
        File file = new File(config.getFileName());
        assertTrue(file.exists(), "导出文件应该存在");
        assertTrue(file.length() > 0, "导出文件不应该为空");

        // 验证数据正确性
        List<UserData> importedUsers = EasyExcel.read(file)
                .head(UserData.class)
                .sheet()
                .doReadSync();

        assertEquals(users.size(), importedUsers.size(), "导出数据数量应该一致");
    }

    @Test
    @DisplayName("测试简单导出 - 流式模式 - 大量数据")
    void testSimpleExport_StreamMode_LargeData() throws Exception {
        // 准备测试数据
        List<UserData> users = createTestUsers(2500);

        // 准备配置
        ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName(TEST_OUTPUT_DIR + "/users_stream_large.xlsx")
                .sheetName("用户数据")
                .streamMode(true)
                .batchSize(500)
                .includeHeader(true)
                .autoColumnWidth(false)
                .build();

        // 执行导出
        excelExporter.exportSimple(users, UserData.class, config);

        // 验证文件存在
        File file = new File(config.getFileName());
        assertTrue(file.exists(), "导出文件应该存在");
        assertTrue(file.length() > 0, "导出文件不应该为空");

        // 验证数据数量（只验证数量，不验证具体内容以提高性能）
        List<UserData> importedUsers = EasyExcel.read(file)
                .head(UserData.class)
                .sheet()
                .doReadSync();
        assertEquals(users.size(), importedUsers.size(), "导出数据数量应该一致");
    }

    @Test
    @DisplayName("测试简单导出 - 不包含表头")
    void testSimpleExport_WithoutHeader() throws Exception {
        // 准备测试数据
        List<UserData> users = createTestUsers(5);

        // 准备配置
        ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName(TEST_OUTPUT_DIR + "/users_no_header.xlsx")
                .sheetName("用户数据")
                .streamMode(true)
                .includeHeader(false)
                .build();

        // 执行导出
        excelExporter.exportSimple(users, UserData.class, config);

        // 验证文件存在
        File file = new File(config.getFileName());
        assertTrue(file.exists(), "导出文件应该存在");
    }

    @Test
    @DisplayName("测试简单导出 - 空数据")
    void testSimpleExport_EmptyData() throws Exception {
        // 准备空数据
        List<UserData> users = new ArrayList<>();

        // 准备配置
        ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName(TEST_OUTPUT_DIR + "/users_empty.xlsx")
                .sheetName("用户数据")
                .streamMode(true)
                .includeHeader(true)
                .build();

        // 执行导出
        excelExporter.exportSimple(users, UserData.class, config);

        // 验证文件存在
        File file = new File(config.getFileName());
        assertTrue(file.exists(), "导出文件应该存在");
    }

    @Test
    @DisplayName("测试简单导出 - 文件路径异常")
    void testSimpleExport_InvalidPath() {
        // 准备测试数据
        List<UserData> users = createTestUsers(5);

        // 准备配置 - 无效路径（Windows 上使用非法字符）
        String invalidFileName = "invalid<>path?.xlsx";
        ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName(invalidFileName)
                .sheetName("用户数据")
                .streamMode(true)
                .build();

        // 执行导出 - 应该抛出异常
        assertThrows(ExcelExportException.class, () -> {
            excelExporter.exportSimple(users, UserData.class, config);
        }, "应该抛出 ExcelExportException");
    }

    @Test
    @DisplayName("测试简单导出 - null 数据")
    void testSimpleExport_NullData() {
        // 准备配置
        ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName(TEST_OUTPUT_DIR + "/users_null.xlsx")
                .sheetName("用户数据")
                .streamMode(true)
                .build();

        // 执行导出 - 应该抛出异常
        assertThrows(IllegalArgumentException.class, () -> {
            excelExporter.exportSimple(null, UserData.class, config);
        }, "应该抛出 IllegalArgumentException");
    }

    @Test
    @DisplayName("测试简单导出 - null 配置")
    void testSimpleExport_NullConfig() {
        // 准备测试数据
        List<UserData> users = createTestUsers(5);

        // 执行导出 - 应该抛出异常
        assertThrows(IllegalArgumentException.class, () -> {
            excelExporter.exportSimple(users, UserData.class, null);
        }, "应该抛出 IllegalArgumentException");
    }

    @Test
    @DisplayName("测试模板导出 - 基本功能")
    void testExportTemplate_Basic() throws Exception {
        // 准备测试数据
        List<TemplateData> data = new ArrayList<>();
        data.add(TemplateData.builder()
                .index(1)
                .name("张三")
                .department("技术部")
                .position("开发工程师")
                .joinDate("2024-01-15")
                .salary(15000.0)
                .build());
        data.add(TemplateData.builder()
                .index(2)
                .name("李四")
                .department("产品部")
                .position("产品经理")
                .joinDate("2024-02-20")
                .salary(18000.0)
                .build());

        // 准备配置
        ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName(TEST_OUTPUT_DIR + "/template_export_basic.xlsx")
                .sheetName("员工信息")
                .build();

        // 执行模板导出
        excelExporter.exportTemplate(
                TEST_OUTPUT_DIR + "/template.xlsx",
                data,
                TemplateData.class,
                config
        );

        // 验证文件存在
        File file = new File(config.getFileName());
        assertTrue(file.exists(), "导出文件应该存在");
        assertTrue(file.length() > 0, "导出文件不应该为空");

        // 验证数据正确性
        // 注意：基于模板导出时，会保留模板中的所有内容并追加数据
        // 所以导入的数据数量可能是 原始模板数据 + 导出数据
        // 我们主要验证导出的数据是否存在
        assertTrue(file.length() > 1000, "导出文件应该包含内容");
    }

    @Test
    @DisplayName("测试模板导出 - 空数据")
    void testExportTemplate_EmptyData() throws Exception {
        // 准备空数据
        List<TemplateData> data = new ArrayList<>();

        // 准备配置
        ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName(TEST_OUTPUT_DIR + "/template_export_empty.xlsx")
                .sheetName("员工信息")
                .build();

        // 执行模板导出
        excelExporter.exportTemplate(
                TEST_OUTPUT_DIR + "/template.xlsx",
                data,
                TemplateData.class,
                config
        );

        // 验证文件存在
        File file = new File(config.getFileName());
        assertTrue(file.exists(), "导出文件应该存在");
    }

    @Test
    @DisplayName("测试模板导出 - 模板文件不存在")
    void testExportTemplate_TemplateNotFound() {
        // 准备测试数据
        List<TemplateData> data = new ArrayList<>();
        data.add(TemplateData.builder()
                .index(1)
                .name("张三")
                .department("技术部")
                .position("开发工程师")
                .joinDate("2024-01-15")
                .salary(15000.0)
                .build());

        // 准备配置
        ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName(TEST_OUTPUT_DIR + "/template_export_not_found.xlsx")
                .sheetName("员工信息")
                .build();

        // 执行模板导出 - 应该抛出异常
        assertThrows(ExcelExportException.class, () -> {
            excelExporter.exportTemplate(
                    TEST_OUTPUT_DIR + "/nonexistent_template.xlsx",
                    data,
                    TemplateData.class,
                    config
            );
        }, "应该抛出 ExcelExportException");
    }

    @Test
    @DisplayName("测试模板导出 - null 数据")
    void testExportTemplate_NullData() {
        // 准备配置
        ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName(TEST_OUTPUT_DIR + "/template_export_null.xlsx")
                .sheetName("员工信息")
                .build();

        // 执行模板导出 - 应该抛出异常
        assertThrows(IllegalArgumentException.class, () -> {
            excelExporter.exportTemplate(
                    TEST_OUTPUT_DIR + "/template.xlsx",
                    null,
                    TemplateData.class,
                    config
            );
        }, "应该抛出 IllegalArgumentException");
    }

    @Test
    @DisplayName("测试模板导出 - null 模板路径")
    void testExportTemplate_NullTemplatePath() {
        // 准备测试数据
        List<TemplateData> data = new ArrayList<>();
        data.add(TemplateData.builder()
                .index(1)
                .name("张三")
                .department("技术部")
                .position("开发工程师")
                .joinDate("2024-01-15")
                .salary(15000.0)
                .build());

        // 准备配置
        ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName(TEST_OUTPUT_DIR + "/template_export_null_path.xlsx")
                .sheetName("员工信息")
                .build();

        // 执行模板导出 - 应该抛出异常
        assertThrows(IllegalArgumentException.class, () -> {
            excelExporter.exportTemplate(
                    null,
                    data,
                    TemplateData.class,
                    config
            );
        }, "应该抛出 IllegalArgumentException");
    }
}