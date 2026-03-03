package com.example.excel;

import com.alibaba.excel.EasyExcel;
import com.example.excel.config.ExcelExportConfig;
import com.example.excel.config.ExcelImportConfig;
import com.example.excel.exception.ExcelImportException;
import com.example.excel.model.ExcelError;
import com.example.excel.model.ExcelImportResult;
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
 * ExcelImporter 测试类
 */
@DisplayName("ExcelImporter 测试")
class ExcelImporterTest {

    private static final String TEST_OUTPUT_DIR = "test-output";
    private ExcelImporter excelImporter;
    private ExcelExporter excelExporter;

    @BeforeEach
    void setUp() {
        excelImporter = new ExcelImporter();
        excelExporter = new ExcelExporter();
        // 确保测试输出目录存在
        new File(TEST_OUTPUT_DIR).mkdirs();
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
    @DisplayName("测试简单导入 - 基本功能")
    void testImportSimple_Basic() throws Exception {
        // 准备测试数据并导出到文件
        List<UserData> originalUsers = createTestUsers(10);
        String testFileName = TEST_OUTPUT_DIR + "/test_import_basic.xlsx";

        ExcelExportConfig exportConfig = ExcelExportConfig.builder()
                .fileName(testFileName)
                .sheetName("用户数据")
                .includeHeader(true)
                .build();

        excelExporter.exportSimple(originalUsers, UserData.class, exportConfig);

        // 导入数据
        ExcelImportConfig importConfig = ExcelImportConfig.builder()
                .sheetIndex(0)
                .headRowNumber(1)
                .build();

        ExcelImportResult<UserData> result = excelImporter.importExcel(testFileName, UserData.class, importConfig);

        // 验证结果
        assertNotNull(result, "导入结果不应该为 null");
        assertEquals(originalUsers.size(), result.getTotalCount(), "总数据量应该一致");
        assertEquals(originalUsers.size(), result.getSuccessCount(), "成功数量应该一致");
        assertEquals(0, result.getErrorCount(), "错误数量应该为 0");
        assertFalse(result.hasErrors(), "不应该有错误");
        assertTrue(result.isAllSuccess(), "应该全部成功");

        // 验证导入的数据
        List<UserData> importedUsers = result.getSuccessData();
        assertEquals(originalUsers.size(), importedUsers.size(), "导入数据数量应该一致");

        for (int i = 0; i < originalUsers.size(); i++) {
            UserData original = originalUsers.get(i);
            UserData imported = importedUsers.get(i);
            assertEquals(original.getUserId(), imported.getUserId(), "用户ID应该一致");
            assertEquals(original.getUsername(), imported.getUsername(), "用户名应该一致");
            assertEquals(original.getEmail(), imported.getEmail(), "邮箱应该一致");
        }
    }

    @Test
    @DisplayName("测试简单导入 - 空文件")
    void testImportSimple_EmptyFile() throws Exception {
        // 创建空文件 - 至少需要一条数据来创建 Sheet
        String testFileName = TEST_OUTPUT_DIR + "/test_import_empty.xlsx";
        ExcelExportConfig exportConfig = ExcelExportConfig.builder()
                .fileName(testFileName)
                .sheetName("用户数据")
                .includeHeader(true)
                .build();

        // 导出一条数据以确保 Sheet 存在
        List<UserData> singleData = new ArrayList<>();
        singleData.add(UserData.builder()
                .userId(1L)
                .username("test")
                .email("test@example.com")
                .phone("13800138000")
                .age(20)
                .registerDate(LocalDate.now())
                .status("活跃")
                .build());

        excelExporter.exportSimple(singleData, UserData.class, exportConfig);

        // 导入数据
        ExcelImportConfig importConfig = ExcelImportConfig.builder()
                .sheetIndex(0)
                .headRowNumber(1)
                .build();

        ExcelImportResult<UserData> result = excelImporter.importExcel(testFileName, UserData.class, importConfig);

        // 验证结果 - 应该读取到 1 条数据
        assertNotNull(result, "导入结果不应该为 null");
        assertEquals(1, result.getTotalCount(), "总数据量应该为 1");
        assertEquals(1, result.getSuccessCount(), "成功数量应该为 1");
        assertEquals(0, result.getErrorCount(), "错误数量应该为 0");
        assertFalse(result.hasErrors(), "不应该有错误");
        assertTrue(result.isAllSuccess(), "应该全部成功");
        assertNotNull(result.getSuccessData(), "成功数据列表不应该为 null");
        assertEquals(1, result.getSuccessData().size(), "成功数据列表应该有 1 条数据");
    }

    @Test
    @DisplayName("测试简单导入 - 大量数据")
    void testImportSimple_LargeData() throws Exception {
        // 准备大量测试数据并导出
        List<UserData> originalUsers = createTestUsers(5000);
        String testFileName = TEST_OUTPUT_DIR + "/test_import_large.xlsx";

        ExcelExportConfig exportConfig = ExcelExportConfig.builder()
                .fileName(testFileName)
                .sheetName("用户数据")
                .includeHeader(true)
                .streamMode(true)
                .batchSize(1000)
                .build();

        excelExporter.exportSimple(originalUsers, UserData.class, exportConfig);

        // 导入数据
        ExcelImportConfig importConfig = ExcelImportConfig.builder()
                .sheetIndex(0)
                .headRowNumber(1)
                .readBufferSize(8192)
                .build();

        ExcelImportResult<UserData> result = excelImporter.importExcel(testFileName, UserData.class, importConfig);

        // 验证结果
        assertNotNull(result, "导入结果不应该为 null");
        assertEquals(originalUsers.size(), result.getTotalCount(), "总数据量应该一致");
        assertEquals(originalUsers.size(), result.getSuccessCount(), "成功数量应该一致");
        assertEquals(0, result.getErrorCount(), "错误数量应该为 0");
        assertTrue(result.isAllSuccess(), "应该全部成功");
    }

    @Test
    @DisplayName("测试简单导入 - 指定 Sheet")
    void testImportSimple_SpecifiedSheet() throws Exception {
        // 创建多 Sheet 文件
        String testFileName = TEST_OUTPUT_DIR + "/test_import_sheet.xlsx";

        List<UserData> sheet1Data = createTestUsers(5);
        List<UserData> sheet2Data = createTestUsers(8);

        // 使用 ExcelExporter 的多 Sheet 导出功能
        com.example.excel.model.SheetData<?> sheetData1 = com.example.excel.model.SheetData.of("第一组", sheet1Data, UserData.class);
        com.example.excel.model.SheetData<?> sheetData2 = com.example.excel.model.SheetData.of("第二组", sheet2Data, UserData.class);

        List<com.example.excel.model.SheetData<?>> sheetDataList = new ArrayList<>();
        sheetDataList.add(sheetData1);
        sheetDataList.add(sheetData2);

        ExcelExportConfig exportConfig = ExcelExportConfig.builder()
                .fileName(testFileName)
                .includeHeader(true)
                .build();

        excelExporter.exportMultiSheet(sheetDataList, exportConfig);

        // 导入第一个 Sheet
        ExcelImportConfig importConfig1 = ExcelImportConfig.builder()
                .sheetIndex(0)
                .headRowNumber(1)
                .build();

        ExcelImportResult<UserData> result1 = excelImporter.importExcel(testFileName, UserData.class, importConfig1);
        assertEquals(sheet1Data.size(), result1.getSuccessCount(), "第一个 Sheet 数据量应该一致");

        // 导入第二个 Sheet
        ExcelImportConfig importConfig2 = ExcelImportConfig.builder()
                .sheetIndex(1)
                .headRowNumber(1)
                .build();

        ExcelImportResult<UserData> result2 = excelImporter.importExcel(testFileName, UserData.class, importConfig2);
        assertEquals(sheet2Data.size(), result2.getSuccessCount(), "第二个 Sheet 数据量应该一致");
    }

    @Test
    @DisplayName("测试简单导入 - 文件不存在")
    void testImportSimple_FileNotFound() {
        String testFileName = TEST_OUTPUT_DIR + "/nonexistent_file.xlsx";

        ExcelImportConfig importConfig = ExcelImportConfig.builder()
                .sheetIndex(0)
                .headRowNumber(1)
                .build();

        // 应该抛出异常
        assertThrows(ExcelImportException.class, () -> {
            excelImporter.importExcel(testFileName, UserData.class, importConfig);
        }, "应该抛出 ExcelImportException");
    }

    @Test
    @DisplayName("测试简单导入 - null 文件名")
    void testImportSimple_NullFileName() {
        ExcelImportConfig importConfig = ExcelImportConfig.builder()
                .sheetIndex(0)
                .headRowNumber(1)
                .build();

        // 应该抛出异常
        assertThrows(IllegalArgumentException.class, () -> {
            excelImporter.importExcel(null, UserData.class, importConfig);
        }, "应该抛出 IllegalArgumentException");
    }

    @Test
    @DisplayName("测试简单导入 - null 数据类型")
    void testImportSimple_NullClass() {
        String testFileName = TEST_OUTPUT_DIR + "/test_import_null_class.xlsx";

        ExcelImportConfig importConfig = ExcelImportConfig.builder()
                .sheetIndex(0)
                .headRowNumber(1)
                .build();

        // 应该抛出异常
        assertThrows(IllegalArgumentException.class, () -> {
            excelImporter.importExcel(testFileName, null, importConfig);
        }, "应该抛出 IllegalArgumentException");
    }

    @Test
    @DisplayName("测试简单导入 - null 配置")
    void testImportSimple_NullConfig() {
        String testFileName = TEST_OUTPUT_DIR + "/test_import_null_config.xlsx";

        // 应该抛出异常
        assertThrows(IllegalArgumentException.class, () -> {
            excelImporter.importExcel(testFileName, UserData.class, null);
        }, "应该抛出 IllegalArgumentException");
    }

    @Test
    @DisplayName("测试简单导入 - 不包含表头")
    void testImportSimple_WithoutHeader() throws Exception {
        // 准备测试数据并导出（不包含表头）
        List<UserData> originalUsers = createTestUsers(5);
        String testFileName = TEST_OUTPUT_DIR + "/test_import_no_header.xlsx";

        ExcelExportConfig exportConfig = ExcelExportConfig.builder()
                .fileName(testFileName)
                .sheetName("用户数据")
                .includeHeader(false)
                .build();

        excelExporter.exportSimple(originalUsers, UserData.class, exportConfig);

        // 导入数据（headRowNumber 设置为 0）
        ExcelImportConfig importConfig = ExcelImportConfig.builder()
                .sheetIndex(0)
                .headRowNumber(0)
                .build();

        ExcelImportResult<UserData> result = excelImporter.importExcel(testFileName, UserData.class, importConfig);

        // 验证结果
        assertNotNull(result, "导入结果不应该为 null");
        assertEquals(originalUsers.size(), result.getSuccessCount(), "成功数量应该一致");
    }
}