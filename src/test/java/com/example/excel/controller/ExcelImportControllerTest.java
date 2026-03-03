package com.example.excel.controller;

import com.alibaba.excel.EasyExcel;
import com.example.excel.model.UserVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * ExcelImportController 测试
 */
@SpringBootTest
@AutoConfigureMockMvc
class ExcelImportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private List<UserVO> testData;
    private File testExcelFile;

    @BeforeEach
    void setUp() throws IOException {
        // 准备测试数据
        testData = Arrays.asList(
                UserVO.builder()
                        .id(1L)
                        .username("张三")
                        .email("zhangsan@example.com")
                        .age(25)
                        .status("启用")
                        .build(),
                UserVO.builder()
                        .id(2L)
                        .username("李四")
                        .email("lisi@example.com")
                        .age(30)
                        .status("启用")
                        .build(),
                UserVO.builder()
                        .id(3L)
                        .username("王五")
                        .email("wangwu@example.com")
                        .age(28)
                        .status("禁用")
                        .build()
        );

        // 创建测试 Excel 文件
        testExcelFile = new File(System.getProperty("java.io.tmpdir"), "test_import_" + System.currentTimeMillis() + ".xlsx");
        EasyExcel.write(testExcelFile, UserVO.class)
                .sheet("用户数据")
                .doWrite(testData);
    }

    @Test
    void testImportSimple_Success() throws Exception {
        // 读取测试文件
        MockMultipartFile file = new MockMultipartFile(
                "file",
                testExcelFile.getName(),
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                new FileInputStream(testExcelFile)
        );

        // 执行请求
        MvcResult result = mockMvc.perform(multipart("/api/excel/import/simple")
                        .file(file)
                        .param("dataClass", UserVO.class.getName())
                        .param("headRowNumber", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCount").exists())
                .andExpect(jsonPath("$.successCount").exists())
                .andExpect(jsonPath("$.failureCount").exists())
                .andReturn();

        // 验证结果
        String response = result.getResponse().getContentAsString();
        assertNotNull(response);
    }

    @Test
    void testImportSimple_WithSheetName() throws Exception {
        // 读取测试文件
        MockMultipartFile file = new MockMultipartFile(
                "file",
                testExcelFile.getName(),
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                new FileInputStream(testExcelFile)
        );

        // 执行请求（指定 Sheet 名称）
        mockMvc.perform(multipart("/api/excel/import/simple")
                        .file(file)
                        .param("dataClass", UserVO.class.getName())
                        .param("sheetName", "用户数据")
                        .param("headRowNumber", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCount").value(3));
    }

    @Test
    void testImportSimple_WithSheetNo() throws Exception {
        // 读取测试文件
        MockMultipartFile file = new MockMultipartFile(
                "file",
                testExcelFile.getName(),
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                new FileInputStream(testExcelFile)
        );

        // 执行请求（指定 Sheet 索引）
        mockMvc.perform(multipart("/api/excel/import/simple")
                        .file(file)
                        .param("dataClass", UserVO.class.getName())
                        .param("sheetNo", "0")
                        .param("headRowNumber", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCount").value(3));
    }

    @Test
    void testImportSimple_InvalidDataClass() throws Exception {
        // 读取测试文件
        MockMultipartFile file = new MockMultipartFile(
                "file",
                testExcelFile.getName(),
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                new FileInputStream(testExcelFile)
        );

        // 执行请求（使用不存在的类）
        mockMvc.perform(multipart("/api/excel/import/simple")
                        .file(file)
                        .param("dataClass", "com.example.NonExistentClass"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testImportSimple_MissingFile() throws Exception {
        // 不上传文件
        mockMvc.perform(multipart("/api/excel/import/simple")
                        .param("dataClass", UserVO.class.getName()))
                .andExpect(status().is5xxServerError());
    }

    @Test
    void testImportSimple_InvalidValidationStrategy() throws Exception {
        // 读取测试文件
        MockMultipartFile file = new MockMultipartFile(
                "file",
                testExcelFile.getName(),
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                new FileInputStream(testExcelFile)
        );

        // 执行请求（使用不存在的校验策略）
        mockMvc.perform(multipart("/api/excel/import/simple")
                        .file(file)
                        .param("dataClass", UserVO.class.getName())
                        .param("validationStrategy", "INVALID"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testImportBatch_Success() throws Exception {
        // 读取测试文件
        MockMultipartFile file1 = new MockMultipartFile(
                "files",
                testExcelFile.getName(),
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                new FileInputStream(testExcelFile)
        );

        MockMultipartFile file2 = new MockMultipartFile(
                "files",
                "test2.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                new FileInputStream(testExcelFile)
        );

        // 执行批量导入请求
        mockMvc.perform(multipart("/api/excel/import/batch")
                        .file(file1)
                        .file(file2)
                        .param("dataClass", UserVO.class.getName())
                        .param("headRowNumber", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void testImportSimple_WithCustomHeadRowNumber() throws Exception {
        // 创建带两行表头的 Excel 文件
        File multiHeaderFile = new File(System.getProperty("java.io.tmpdir"), "test_multi_header_" + System.currentTimeMillis() + ".xlsx");
        EasyExcel.write(multiHeaderFile, UserVO.class)
                .sheet("用户数据")
                .doWrite(testData);

        // 读取测试文件
        MockMultipartFile file = new MockMultipartFile(
                "file",
                multiHeaderFile.getName(),
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                new FileInputStream(multiHeaderFile)
        );

        // 执行请求
        mockMvc.perform(multipart("/api/excel/import/simple")
                        .file(file)
                        .param("dataClass", UserVO.class.getName())
                        .param("headRowNumber", "2"))
                .andExpect(status().isOk());

        // 清理
        Files.deleteIfExists(multiHeaderFile.toPath());
    }

    @Test
    void testImportSimple_WithStrictTypeCheck() throws Exception {
        // 读取测试文件
        MockMultipartFile file = new MockMultipartFile(
                "file",
                testExcelFile.getName(),
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                new FileInputStream(testExcelFile)
        );

        // 执行请求（启用严格类型检查）
        mockMvc.perform(multipart("/api/excel/import/simple")
                        .file(file)
                        .param("dataClass", UserVO.class.getName())
                        .param("strictTypeCheck", "true"))
                .andExpect(status().isOk());
    }
}