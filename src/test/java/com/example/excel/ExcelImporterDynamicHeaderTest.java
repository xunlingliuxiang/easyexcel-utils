package com.example.excel;

import com.example.excel.config.ExcelExportConfig;
import com.example.excel.config.ExcelImportConfig;
import com.example.excel.exception.ExcelImportException;
import com.example.excel.model.ExcelError;
import com.example.excel.model.ExcelImportResult;
import com.example.excel.model.TestDynamicItem;
import com.example.excel.model.TestDynamicVO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ExcelImporter 动态表头导入测试类
 * 测试使用 @DynamicHeaderMapping 注解的动态表头导入功能
 * 按照 TDD 方式编写：先写测试，再实现功能
 */
@DisplayName("ExcelImporter 动态表头导入测试")
class ExcelImporterDynamicHeaderTest {

    private static final String TEST_OUTPUT_DIR = "test-output-dynamic-import";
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

    /**
     * 创建测试数据
     */
    private List<TestDynamicVO> createTestData() {
        List<TestDynamicVO> data = new ArrayList<>();

        // 第一条数据
        List<TestDynamicItem> items1 = new ArrayList<>();
        items1.add(TestDynamicItem.builder()
                .name("项目A")
                .value(100)
                .remark("正常")
                .build());
        items1.add(TestDynamicItem.builder()
                .name("项目B")
                .value(200)
                .remark("优秀")
                .build());

        data.add(TestDynamicVO.builder()
                .id(1L)
                .name("张三")
                .department("技术部")
                .position("开发工程师")
                .items(items1)
                .build());

        // 第二条数据
        List<TestDynamicItem> items2 = new ArrayList<>();
        items2.add(TestDynamicItem.builder()
                .name("项目C")
                .value(150)
                .remark("良好")
                .build());
        items2.add(TestDynamicItem.builder()
                .name("项目D")
                .value(180)
                .remark("优秀")
                .build());
        items2.add(TestDynamicItem.builder()
                .name("项目E")
                .value(120)
                .remark("正常")
                .build());

        data.add(TestDynamicVO.builder()
                .id(2L)
                .name("李四")
                .department("产品部")
                .position("产品经理")
                .items(items2)
                .build());

        // 第三条数据
        List<TestDynamicItem> items3 = new ArrayList<>();
        items3.add(TestDynamicItem.builder()
                .name("项目F")
                .value(300)
                .remark("卓越")
                .build());

        data.add(TestDynamicVO.builder()
                .id(3L)
                .name("王五")
                .department("运营部")
                .position("运营专员")
                .items(items3)
                .build());

        return data;
    }

    @Test
    @DisplayName("测试动态表头导入 - 基本功能（导出后导入验证）")
    void testImportWithDynamicHeaders_Basic() throws Exception {
        // 1. 先导出测试数据
        List<TestDynamicVO> originalData = createTestData();
        String testFileName = TEST_OUTPUT_DIR + "/dynamic_import_basic.xlsx";

        ExcelExportConfig exportConfig = ExcelExportConfig.builder()
                .fileName(testFileName)
                .sheetName("动态表头测试")
                .includeHeader(true)
                .build();

        excelExporter.exportWithDynamicHeaders(originalData, TestDynamicVO.class, exportConfig);

        // 验证导出文件存在
        File file = new File(testFileName);
        assertTrue(file.exists(), "导出文件应该存在");

        // 2. 导入数据
        ExcelImportConfig importConfig = ExcelImportConfig.builder()
                .sheetNo(0)
                .headRowNumber(2) // 二级表头，所以是2行
                .build();

        ExcelImportResult<TestDynamicVO> result = excelImporter.importWithDynamicHeaders(
                testFileName, TestDynamicVO.class, importConfig);

        // 3. 验证导入结果
        assertNotNull(result, "导入结果不应该为 null");
        assertEquals(originalData.size(), result.getTotalCount(), "总数据量应该一致");
        assertEquals(originalData.size(), result.getSuccessCount(), "成功数量应该一致");
        assertEquals(0, result.getErrorCount(), "错误数量应该为 0");
        assertFalse(result.hasErrors(), "不应该有错误");
        assertTrue(result.isAllSuccess(), "应该全部成功");

        // 4. 验证导入的数据
        List<TestDynamicVO> importedData = result.getSuccessData();
        assertEquals(originalData.size(), importedData.size(), "导入数据数量应该一致");

        for (int i = 0; i < originalData.size(); i++) {
            TestDynamicVO original = originalData.get(i);
            TestDynamicVO imported = importedData.get(i);

            // 验证固定列
            assertEquals(original.getId(), imported.getId(), "ID应该一致");
            assertEquals(original.getName(), imported.getName(), "姓名应该一致");
            assertEquals(original.getDepartment(), imported.getDepartment(), "部门应该一致");
            assertEquals(original.getPosition(), imported.getPosition(), "职位应该一致");

            // 验证动态列
            assertNotNull(imported.getItems(), "动态列不应该为 null");
            assertEquals(original.getItems().size(), imported.getItems().size(),
                    "动态列数量应该一致（第" + (i + 1) + "条数据）");

            for (int j = 0; j < original.getItems().size(); j++) {
                TestDynamicItem originalItem = original.getItems().get(j);
                TestDynamicItem importedItem = imported.getItems().get(j);

                assertEquals(originalItem.getName(), importedItem.getName(), "项目名称应该一致");
                assertEquals(originalItem.getValue(), importedItem.getValue(), "项目数值应该一致");
                assertEquals(originalItem.getRemark(), importedItem.getRemark(), "项目备注应该一致");
            }
        }
    }

    @Test
    @DisplayName("测试动态表头导入 - 空数据")
    void testImportWithDynamicHeaders_EmptyData() throws Exception {
        // 1. 导出空数据
        List<TestDynamicVO> originalData = new ArrayList<>();
        String testFileName = TEST_OUTPUT_DIR + "/dynamic_import_empty.xlsx";

        ExcelExportConfig exportConfig = ExcelExportConfig.builder()
                .fileName(testFileName)
                .sheetName("动态表头测试")
                .includeHeader(true)
                .build();

        excelExporter.exportWithDynamicHeaders(originalData, TestDynamicVO.class, exportConfig);

        // 2. 导入数据
        ExcelImportConfig importConfig = ExcelImportConfig.builder()
                .sheetNo(0)
                .headRowNumber(2)
                .build();

        ExcelImportResult<TestDynamicVO> result = excelImporter.importWithDynamicHeaders(
                testFileName, TestDynamicVO.class, importConfig);

        // 3. 验证导入结果
        assertNotNull(result, "导入结果不应该为 null");
        assertEquals(0, result.getTotalCount(), "总数据量应该为 0");
        assertEquals(0, result.getSuccessCount(), "成功数量应该为 0");
        assertEquals(0, result.getErrorCount(), "错误数量应该为 0");
        assertFalse(result.hasErrors(), "不应该有错误");
        assertTrue(result.isAllSuccess(), "应该全部成功");
    }

    @Test
    @DisplayName("测试动态表头导入 - null 数据类型")
    void testImportWithDynamicHeaders_NullClass() {
        String testFileName = TEST_OUTPUT_DIR + "/dynamic_import_null_class.xlsx";

        ExcelImportConfig importConfig = ExcelImportConfig.builder()
                .sheetNo(0)
                .headRowNumber(2)
                .build();

        // 应该抛出异常
        assertThrows(IllegalArgumentException.class, () -> {
            excelImporter.importWithDynamicHeaders(testFileName, null, importConfig);
        }, "应该抛出 IllegalArgumentException");
    }

    @Test
    @DisplayName("测试动态表头导入 - null 配置")
    void testImportWithDynamicHeaders_NullConfig() {
        String testFileName = TEST_OUTPUT_DIR + "/dynamic_import_null_config.xlsx";

        // 应该抛出异常
        assertThrows(IllegalArgumentException.class, () -> {
            excelImporter.importWithDynamicHeaders(testFileName, TestDynamicVO.class, null);
        }, "应该抛出 IllegalArgumentException");
    }

    @Test
    @DisplayName("测试动态表头导入 - null 文件名")
    void testImportWithDynamicHeaders_NullFileName() {
        ExcelImportConfig importConfig = ExcelImportConfig.builder()
                .sheetNo(0)
                .headRowNumber(2)
                .build();

        // 应该抛出异常
        assertThrows(IllegalArgumentException.class, () -> {
            excelImporter.importWithDynamicHeaders(null, TestDynamicVO.class, importConfig);
        }, "应该抛出 IllegalArgumentException");
    }

    @Test
    @DisplayName("测试动态表头导入 - 文件不存在")
    void testImportWithDynamicHeaders_FileNotFound() {
        String testFileName = TEST_OUTPUT_DIR + "/nonexistent_file.xlsx";

        ExcelImportConfig importConfig = ExcelImportConfig.builder()
                .sheetNo(0)
                .headRowNumber(2)
                .build();

        // 应该抛出异常
        assertThrows(ExcelImportException.class, () -> {
            excelImporter.importWithDynamicHeaders(testFileName, TestDynamicVO.class, importConfig);
        }, "应该抛出 ExcelImportException");
    }

    @Test
    @DisplayName("测试动态表头导入 - 动态列为空列表")
    void testImportWithDynamicHeaders_EmptyDynamicList() throws Exception {
        // 1. 导出数据（动态列为空列表）
        List<TestDynamicVO> originalData = new ArrayList<>();
        originalData.add(TestDynamicVO.builder()
                .id(1L)
                .name("张三")
                .department("技术部")
                .position("开发工程师")
                .items(new ArrayList<>())
                .build());

        String testFileName = TEST_OUTPUT_DIR + "/dynamic_import_empty_list.xlsx";

        ExcelExportConfig exportConfig = ExcelExportConfig.builder()
                .fileName(testFileName)
                .sheetName("动态表头测试")
                .includeHeader(true)
                .build();

        excelExporter.exportWithDynamicHeaders(originalData, TestDynamicVO.class, exportConfig);

        // 2. 导入数据
        ExcelImportConfig importConfig = ExcelImportConfig.builder()
                .sheetNo(0)
                .headRowNumber(2)
                .build();

        ExcelImportResult<TestDynamicVO> result = excelImporter.importWithDynamicHeaders(
                testFileName, TestDynamicVO.class, importConfig);

        // 3. 验证导入结果
        assertNotNull(result, "导入结果不应该为 null");
        assertEquals(1, result.getTotalCount(), "总数据量应该为 1");
        assertEquals(1, result.getSuccessCount(), "成功数量应该为 1");
        assertEquals(0, result.getErrorCount(), "错误数量应该为 0");
        assertFalse(result.hasErrors(), "不应该有错误");

        // 4. 验证导入的数据
        List<TestDynamicVO> importedData = result.getSuccessData();
        assertNotNull(importedData, "导入数据不应该为 null");
        assertEquals(1, importedData.size(), "导入数据数量应该为 1");

        TestDynamicVO imported = importedData.get(0);
        assertNotNull(imported.getItems(), "动态列不应该为 null");
        assertTrue(imported.getItems().isEmpty(), "动态列应该为空列表");
    }

    @Test
    @DisplayName("测试动态表头导入 - 动态列为null")
    void testImportWithDynamicHeaders_NullDynamicList() throws Exception {
        // 1. 导出数据（动态列为null）
        List<TestDynamicVO> originalData = new ArrayList<>();
        originalData.add(TestDynamicVO.builder()
                .id(1L)
                .name("张三")
                .department("技术部")
                .position("开发工程师")
                .items(null)
                .build());

        String testFileName = TEST_OUTPUT_DIR + "/dynamic_import_null_list.xlsx";

        ExcelExportConfig exportConfig = ExcelExportConfig.builder()
                .fileName(testFileName)
                .sheetName("动态表头测试")
                .includeHeader(true)
                .build();

        excelExporter.exportWithDynamicHeaders(originalData, TestDynamicVO.class, exportConfig);

        // 2. 导入数据
        ExcelImportConfig importConfig = ExcelImportConfig.builder()
                .sheetNo(0)
                .headRowNumber(2)
                .build();

        ExcelImportResult<TestDynamicVO> result = excelImporter.importWithDynamicHeaders(
                testFileName, TestDynamicVO.class, importConfig);

        // 3. 验证导入结果
        assertNotNull(result, "导入结果不应该为 null");
        assertEquals(1, result.getTotalCount(), "总数据量应该为 1");
        assertEquals(1, result.getSuccessCount(), "成功数量应该为 1");
        assertEquals(0, result.getErrorCount(), "错误数量应该为 0");
        assertFalse(result.hasErrors(), "不应该有错误");

        // 4. 验证导入的数据
        List<TestDynamicVO> importedData = result.getSuccessData();
        assertNotNull(importedData, "导入数据不应该为 null");
        assertEquals(1, importedData.size(), "导入数据数量应该为 1");

        TestDynamicVO imported = importedData.get(0);
        assertNull(imported.getItems(), "动态列应该为 null");
    }

    @Test
    @DisplayName("测试动态表头导入 - 大量数据")
    void testImportWithDynamicHeaders_LargeData() throws Exception {
        // 1. 导出大量数据
        List<TestDynamicVO> originalData = new ArrayList<>();
        for (int i = 1; i <= 100; i++) {
            List<TestDynamicItem> items = new ArrayList<>();
            for (int j = 1; j <= 3; j++) {
                items.add(TestDynamicItem.builder()
                        .name("项目" + j)
                        .value(i * j * 10)
                        .remark(i % 3 == 0 ? "优秀" : "正常")
                        .build());
            }

            originalData.add(TestDynamicVO.builder()
                    .id((long) i)
                    .name("用户" + i)
                    .department(i % 2 == 0 ? "技术部" : "产品部")
                    .position(i % 2 == 0 ? "开发工程师" : "产品经理")
                    .items(items)
                    .build());
        }

        String testFileName = TEST_OUTPUT_DIR + "/dynamic_import_large.xlsx";

        ExcelExportConfig exportConfig = ExcelExportConfig.builder()
                .fileName(testFileName)
                .sheetName("动态表头测试")
                .includeHeader(true)
                .build();

        excelExporter.exportWithDynamicHeaders(originalData, TestDynamicVO.class, exportConfig);

        // 2. 导入数据
        ExcelImportConfig importConfig = ExcelImportConfig.builder()
                .sheetNo(0)
                .headRowNumber(2)
                .build();

        ExcelImportResult<TestDynamicVO> result = excelImporter.importWithDynamicHeaders(
                testFileName, TestDynamicVO.class, importConfig);

        // 3. 验证导入结果
        assertNotNull(result, "导入结果不应该为 null");
        assertEquals(originalData.size(), result.getTotalCount(), "总数据量应该一致");
        assertEquals(originalData.size(), result.getSuccessCount(), "成功数量应该一致");
        assertEquals(0, result.getErrorCount(), "错误数量应该为 0");
        assertTrue(result.isAllSuccess(), "应该全部成功");

        // 4. 验证部分数据
        List<TestDynamicVO> importedData = result.getSuccessData();
        assertEquals(originalData.size(), importedData.size(), "导入数据数量应该一致");
    }

    @Test
    @DisplayName("测试动态表头导入 - 不同数量的动态列")
    void testImportWithDynamicHeaders_VariableDynamicColumns() throws Exception {
        // 1. 导出数据（不同数量的动态列）
        List<TestDynamicVO> originalData = new ArrayList<>();

        // 第一条数据 - 1个动态列
        List<TestDynamicItem> items1 = new ArrayList<>();
        items1.add(TestDynamicItem.builder()
                .name("项目A")
                .value(100)
                .remark("正常")
                .build());
        originalData.add(TestDynamicVO.builder()
                .id(1L)
                .name("张三")
                .department("技术部")
                .position("开发工程师")
                .items(items1)
                .build());

        // 第二条数据 - 3个动态列
        List<TestDynamicItem> items2 = new ArrayList<>();
        items2.add(TestDynamicItem.builder()
                .name("项目B")
                .value(150)
                .remark("良好")
                .build());
        items2.add(TestDynamicItem.builder()
                .name("项目C")
                .value(200)
                .remark("优秀")
                .build());
        items2.add(TestDynamicItem.builder()
                .name("项目D")
                .value(250)
                .remark("卓越")
                .build());
        originalData.add(TestDynamicVO.builder()
                .id(2L)
                .name("李四")
                .department("产品部")
                .position("产品经理")
                .items(items2)
                .build());

        // 第三条数据 - 2个动态列
        List<TestDynamicItem> items3 = new ArrayList<>();
        items3.add(TestDynamicItem.builder()
                .name("项目E")
                .value(180)
                .remark("良好")
                .build());
        items3.add(TestDynamicItem.builder()
                .name("项目F")
                .value(220)
                .remark("优秀")
                .build());
        originalData.add(TestDynamicVO.builder()
                .id(3L)
                .name("王五")
                .department("运营部")
                .position("运营专员")
                .items(items3)
                .build());

        String testFileName = TEST_OUTPUT_DIR + "/dynamic_import_variable.xlsx";

        ExcelExportConfig exportConfig = ExcelExportConfig.builder()
                .fileName(testFileName)
                .sheetName("动态表头测试")
                .includeHeader(true)
                .build();

        excelExporter.exportWithDynamicHeaders(originalData, TestDynamicVO.class, exportConfig);

        // 2. 导入数据
        ExcelImportConfig importConfig = ExcelImportConfig.builder()
                .sheetNo(0)
                .headRowNumber(2)
                .build();

        ExcelImportResult<TestDynamicVO> result = excelImporter.importWithDynamicHeaders(
                testFileName, TestDynamicVO.class, importConfig);

        // 3. 验证导入结果
        assertNotNull(result, "导入结果不应该为 null");
        assertEquals(originalData.size(), result.getTotalCount(), "总数据量应该一致");
        assertEquals(originalData.size(), result.getSuccessCount(), "成功数量应该一致");
        assertEquals(0, result.getErrorCount(), "错误数量应该为 0");
        assertTrue(result.isAllSuccess(), "应该全部成功");

        // 4. 验证导入的数据
        List<TestDynamicVO> importedData = result.getSuccessData();
        for (int i = 0; i < originalData.size(); i++) {
            TestDynamicVO original = originalData.get(i);
            TestDynamicVO imported = importedData.get(i);

            assertEquals(original.getItems().size(), imported.getItems().size(),
                    "动态列数量应该一致（第" + (i + 1) + "条数据）");
        }
    }
}