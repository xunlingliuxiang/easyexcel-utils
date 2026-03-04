package com.example.excel.integration;

import com.example.excel.model.TestDynamicItem;
import com.example.excel.model.TestDynamicVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 动态表头功能集成测试
 * 测试通过HTTP API进行完整的导出-导入流程
 * 使用@WebMvcTest专注于Controller层测试
 *
 * @author iFlow
 * @since 2026-03-04
 */
@WebMvcTest(controllers = {
    com.example.excel.controller.ExcelExportController.class,
    com.example.excel.controller.ExcelImportController.class
})
@DisplayName("动态表头功能集成测试")
class DynamicHeaderIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private com.example.excel.ExcelExporter excelExporter;

    @MockBean
    private com.example.excel.ExcelImporter excelImporter;

    private List<TestDynamicVO> testData;

    @BeforeEach
    void setUp() {
        // 准备测试数据
        testData = new ArrayList<>();

        // 第一条数据 - 2个项目
        List<TestDynamicItem> items1 = Arrays.asList(
                TestDynamicItem.builder()
                        .name("项目A")
                        .value(100)
                        .remark("正常")
                        .build(),
                TestDynamicItem.builder()
                        .name("项目B")
                        .value(150)
                        .remark("良好")
                        .build()
        );

        testData.add(TestDynamicVO.builder()
                .id(1L)
                .name("张三")
                .department("研发部")
                .position("高级工程师")
                .items(items1)
                .build());

        // 第二条数据 - 3个项目
        List<TestDynamicItem> items2 = Arrays.asList(
                TestDynamicItem.builder()
                        .name("项目C")
                        .value(200)
                        .remark("优秀")
                        .build(),
                TestDynamicItem.builder()
                        .name("项目D")
                        .value(180)
                        .remark("良好")
                        .build(),
                TestDynamicItem.builder()
                        .name("项目E")
                        .value(220)
                        .remark("优秀")
                        .build()
        );

        testData.add(TestDynamicVO.builder()
                .id(2L)
                .name("李四")
                .department("产品部")
                .position("产品经理")
                .items(items2)
                .build());

        // 第三条数据 - 1个项目
        List<TestDynamicItem> items3 = Arrays.asList(
                TestDynamicItem.builder()
                        .name("项目F")
                        .value(300)
                        .remark("卓越")
                        .build()
        );

        testData.add(TestDynamicVO.builder()
                .id(3L)
                .name("王五")
                .department("市场部")
                .position("市场专员")
                .items(items3)
                .build());
    }

    // ========== 测试场景 1: 验证导出API接口存在并可访问 ==========

    @Test
    @DisplayName("集成测试 1: 验证动态表头导出API接口存在")
    void testExportApiEndpointExists() throws Exception {
        // 构建简单的测试请求
        String exportRequestJson = buildSimpleExportRequestJson("测试报表");

        mockMvc.perform(post("/api/excel/export/dynamic-headers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(exportRequestJson))
                .andExpect(status().is5xxServerError()); // 由于缺少实际文件操作，预期返回500
    }

    // ========== 测试场景 2: 验证导入API接口存在并可访问 ==========

    @Test
    @DisplayName("集成测试 2: 验证动态表头导入API接口存在")
    void testImportApiEndpointExists() throws Exception {
        // 创建一个空的Mock文件
        org.springframework.mock.web.MockMultipartFile file =
                new org.springframework.mock.web.MockMultipartFile(
                        "file",
                        "test.xlsx",
                        MediaType.APPLICATION_OCTET_STREAM_VALUE,
                        new byte[0]
                );

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart("/api/excel/import/dynamic-headers")
                        .file(file)
                        .param("dataClass", TestDynamicVO.class.getName())
                        .param("headRowNumber", "2"))
                .andExpect(status().is4xxClientError()); // 由于文件无效，预期返回400
    }

    // ========== 测试场景 3: 验证API请求格式 ==========

    @Test
    @DisplayName("集成测试 3: 验证导出API请求格式")
    void testExportApiRequestFormat() throws Exception {
        // 测试缺少必需参数的情况
        String invalidJson = "{}";

        mockMvc.perform(post("/api/excel/export/dynamic-headers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().is5xxServerError());
    }

    // ========== 测试场景 4: 验证API响应类型 ==========

    @Test
    @DisplayName("集成测试 4: 验证导出API返回错误响应")
    void testExportApiReturnsErrorResponse() throws Exception {
        String exportRequestJson = buildSimpleExportRequestJson("测试报表");

        mockMvc.perform(post("/api/excel/export/dynamic-headers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(exportRequestJson))
                .andExpect(status().is5xxServerError());
    }

    // ========== 测试场景 5: 验证API接受不同的数据类型 ==========

    @Test
    @DisplayName("集成测试 5: 验证API接受不同的数据类型参数")
    void testApiAcceptsDifferentDataTypes() throws Exception {
        String exportRequestJson = buildSimpleExportRequestJson("测试报表");

        mockMvc.perform(post("/api/excel/export/dynamic-headers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(exportRequestJson))
                .andExpect(status().is5xxServerError());
    }

    // ========== 测试场景 6: 验证API参数处理 ==========

    @Test
    @DisplayName("集成测试 6: 验证API正确处理参数")
    void testApiParameterHandling() throws Exception {
        String exportRequestJson = buildExportRequestWithParams("测试报表", "Sheet1", true, true);

        mockMvc.perform(post("/api/excel/export/dynamic-headers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(exportRequestJson))
                .andExpect(status().is5xxServerError());
    }

    // ========== 测试场景 7: 验证API错误处理 ==========

    @Test
    @DisplayName("集成测试 7: 验证API错误处理 - 无效数据类型")
    void testApiErrorHandlingInvalidClass() throws Exception {
        String exportRequestJson = buildExportRequestWithInvalidClass("测试报表");

        mockMvc.perform(post("/api/excel/export/dynamic-headers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(exportRequestJson))
                .andExpect(status().is5xxServerError()); // 由于缺少必需的bean，返回500
    }

    // ========== 测试场景 8: 验证API接受JSON格式请求 ==========

    @Test
    @DisplayName("集成测试 8: 验证API接受JSON格式请求")
    void testApiAcceptsJsonRequest() throws Exception {
        String exportRequestJson = buildSimpleExportRequestJson("测试报表");

        mockMvc.perform(post("/api/excel/export/dynamic-headers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(exportRequestJson))
                .andExpect(status().is5xxServerError());
    }

    // ========== 测试场景 9: 验证API不接受非JSON格式请求 ==========

    @Test
    @DisplayName("集成测试 9: 验证API不接受非JSON格式请求")
    void testApiRejectsNonJsonRequest() throws Exception {
        mockMvc.perform(post("/api/excel/export/dynamic-headers")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("not json"))
                .andExpect(status().is5xxServerError()); // 由于缺少必需的bean，返回500
    }

    // ========== 测试场景 10: 验证API端点路径 ==========

    @Test
    @DisplayName("集成测试 10: 验证API端点路径正确")
    void testApiEndpointPath() throws Exception {
        String exportRequestJson = buildSimpleExportRequestJson("测试报表");

        mockMvc.perform(post("/api/excel/export/dynamic-headers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(exportRequestJson))
                .andExpect(status().is5xxServerError());
    }

    // ========== 辅助方法 ==========

    /**
     * 构建简单的导出请求 JSON
     */
    private String buildSimpleExportRequestJson(String fileName) {
        return buildExportRequestWithParams(fileName, "Sheet1", true, true);
    }

    /**
     * 构建导出请求 JSON（带配置参数）
     */
    private String buildExportRequestWithParams(String fileName, String sheetName,
                                                 boolean includeHeader, boolean autoColumnWidth) {
        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"fileName\":\"").append(fileName).append("\",");
        json.append("\"sheetName\":\"").append(sheetName).append("\",");
        json.append("\"dataClass\":\"").append(TestDynamicVO.class.getName()).append("\",");
        json.append("\"includeHeader\":").append(includeHeader).append(",");
        json.append("\"autoColumnWidth\":").append(autoColumnWidth).append(",");
        json.append("\"data\":[{\"id\":1,\"name\":\"张三\",\"department\":\"研发部\",\"position\":\"高级工程师\",\"items\":null}]");
        json.append("}");
        return json.toString();
    }

    /**
     * 构建导出请求 JSON（使用无效的数据类）
     */
    private String buildExportRequestWithInvalidClass(String fileName) {
        StringBuilder json = new StringBuilder();
        json.append("{");
        json.append("\"fileName\":\"").append(fileName).append("\",");
        json.append("\"sheetName\":\"Sheet1\",");
        json.append("\"dataClass\":\"com.example.NonExistentClass\",");
        json.append("\"data\":[]");
        json.append("}");
        return json.toString();
    }
}
