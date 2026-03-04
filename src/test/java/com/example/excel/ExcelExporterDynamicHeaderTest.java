package com.example.excel;

import com.alibaba.excel.EasyExcel;
import com.example.excel.config.ExcelExportConfig;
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
 * ExcelExporter 动态表头导出测试类
 * 测试使用 @DynamicHeaderMapping 注解的动态表头导出功能
 */
@DisplayName("ExcelExporter 动态表头导出测试")
class ExcelExporterDynamicHeaderTest {

    private static final String TEST_OUTPUT_DIR = "test-output-dynamic";
    private ExcelExporter excelExporter;

    @BeforeEach
    void setUp() {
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
    @DisplayName("测试动态表头导出 - 基本功能")
    void testExportWithDynamicHeaders_Basic() throws Exception {
        // 准备测试数据
        List<TestDynamicVO> data = createTestData();

        // 准备配置
        ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName(TEST_OUTPUT_DIR + "/dynamic_header_basic.xlsx")
                .sheetName("动态表头测试")
                .includeHeader(true)
                .autoColumnWidth(true)
                .build();

        // 执行导出
        excelExporter.exportWithDynamicHeaders(data, TestDynamicVO.class, config);

        // 验证文件存在
        File file = new File(config.getFileName());
        assertTrue(file.exists(), "导出文件应该存在");
        assertTrue(file.length() > 0, "导出文件不应该为空");
    }

    @Test
    @DisplayName("测试动态表头导出 - 空数据")
    void testExportWithDynamicHeaders_EmptyData() throws Exception {
        // 准备空数据
        List<TestDynamicVO> data = new ArrayList<>();

        // 准备配置
        ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName(TEST_OUTPUT_DIR + "/dynamic_header_empty.xlsx")
                .sheetName("动态表头测试")
                .includeHeader(true)
                .build();

        // 执行导出
        excelExporter.exportWithDynamicHeaders(data, TestDynamicVO.class, config);

        // 验证文件存在
        File file = new File(config.getFileName());
        assertTrue(file.exists(), "导出文件应该存在");
    }

    @Test
    @DisplayName("测试动态表头导出 - null 数据")
    void testExportWithDynamicHeaders_NullData() {
        // 准备配置
        ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName(TEST_OUTPUT_DIR + "/dynamic_header_null.xlsx")
                .sheetName("动态表头测试")
                .includeHeader(true)
                .build();

        // 执行导出 - 应该抛出异常
        assertThrows(IllegalArgumentException.class, () -> {
            excelExporter.exportWithDynamicHeaders(null, TestDynamicVO.class, config);
        }, "应该抛出 IllegalArgumentException");
    }

    @Test
    @DisplayName("测试动态表头导出 - null 配置")
    void testExportWithDynamicHeaders_NullConfig() {
        // 准备测试数据
        List<TestDynamicVO> data = createTestData();

        // 执行导出 - 应该抛出异常
        assertThrows(IllegalArgumentException.class, () -> {
            excelExporter.exportWithDynamicHeaders(data, TestDynamicVO.class, null);
        }, "应该抛出 IllegalArgumentException");
    }

    @Test
    @DisplayName("测试动态表头导出 - 动态列为空")
    void testExportWithDynamicHeaders_EmptyDynamicList() throws Exception {
        // 准备测试数据 - 动态列为空
        List<TestDynamicVO> data = new ArrayList<>();
        data.add(TestDynamicVO.builder()
                .id(1L)
                .name("张三")
                .department("技术部")
                .position("开发工程师")
                .items(new ArrayList<>())
                .build());

        // 准备配置
        ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName(TEST_OUTPUT_DIR + "/dynamic_header_empty_list.xlsx")
                .sheetName("动态表头测试")
                .includeHeader(true)
                .build();

        // 执行导出
        excelExporter.exportWithDynamicHeaders(data, TestDynamicVO.class, config);

        // 验证文件存在
        File file = new File(config.getFileName());
        assertTrue(file.exists(), "导出文件应该存在");
    }

    @Test
    @DisplayName("测试动态表头导出 - 动态列为null")
    void testExportWithDynamicHeaders_NullDynamicList() throws Exception {
        // 准备测试数据 - 动态列为null
        List<TestDynamicVO> data = new ArrayList<>();
        data.add(TestDynamicVO.builder()
                .id(1L)
                .name("张三")
                .department("技术部")
                .position("开发工程师")
                .items(null)
                .build());

        // 准备配置
        ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName(TEST_OUTPUT_DIR + "/dynamic_header_null_list.xlsx")
                .sheetName("动态表头测试")
                .includeHeader(true)
                .build();

        // 执行导出
        excelExporter.exportWithDynamicHeaders(data, TestDynamicVO.class, config);

        // 验证文件存在
        File file = new File(config.getFileName());
        assertTrue(file.exists(), "导出文件应该存在");
    }

    @Test
    @DisplayName("测试动态表头导出 - 大量数据")
    void testExportWithDynamicHeaders_LargeData() throws Exception {
        // 准备大量测试数据
        List<TestDynamicVO> data = new ArrayList<>();
        for (int i = 1; i <= 100; i++) {
            List<TestDynamicItem> items = new ArrayList<>();
            for (int j = 1; j <= 3; j++) {
                items.add(TestDynamicItem.builder()
                        .name("项目" + j)
                        .value(i * j * 10)
                        .remark(i % 3 == 0 ? "优秀" : "正常")
                        .build());
            }

            data.add(TestDynamicVO.builder()
                    .id((long) i)
                    .name("用户" + i)
                    .department(i % 2 == 0 ? "技术部" : "产品部")
                    .position(i % 2 == 0 ? "开发工程师" : "产品经理")
                    .items(items)
                    .build());
        }

        // 准备配置
        ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName(TEST_OUTPUT_DIR + "/dynamic_header_large.xlsx")
                .sheetName("动态表头测试")
                .includeHeader(true)
                .autoColumnWidth(false)
                .build();

        // 执行导出
        excelExporter.exportWithDynamicHeaders(data, TestDynamicVO.class, config);

        // 验证文件存在
        File file = new File(config.getFileName());
        assertTrue(file.exists(), "导出文件应该存在");
        assertTrue(file.length() > 0, "导出文件不应该为空");
    }

    @Test
    @DisplayName("测试动态表头导出 - 不包含表头")
    void testExportWithDynamicHeaders_WithoutHeader() throws Exception {
        // 准备测试数据
        List<TestDynamicVO> data = createTestData();

        // 准备配置 - 不包含表头
        ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName(TEST_OUTPUT_DIR + "/dynamic_header_no_header.xlsx")
                .sheetName("动态表头测试")
                .includeHeader(false)
                .build();

        // 执行导出
        excelExporter.exportWithDynamicHeaders(data, TestDynamicVO.class, config);

        // 验证文件存在
        File file = new File(config.getFileName());
        assertTrue(file.exists(), "导出文件应该存在");
    }

    @Test
    @DisplayName("测试动态表头导出 - 文件路径异常")
    void testExportWithDynamicHeaders_InvalidPath() {
        // 准备测试数据
        List<TestDynamicVO> data = createTestData();

        // 准备配置 - 无效路径
        String invalidFileName = "invalid<>path?.xlsx";
        ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName(invalidFileName)
                .sheetName("动态表头测试")
                .includeHeader(true)
                .build();

        // 执行导出 - 应该抛出异常
        assertThrows(Exception.class, () -> {
            excelExporter.exportWithDynamicHeaders(data, TestDynamicVO.class, config);
        }, "应该抛出异常");
    }
}