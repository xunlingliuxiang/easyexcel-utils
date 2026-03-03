package com.example.excel.exception;

import com.example.excel.model.Result;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Excel 全局异常处理器测试
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DisplayName("全局异常处理器测试")
public class ExcelGlobalExceptionHandlerTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @LocalServerPort
    private int port;

    private String getBaseUrl() {
        return "http://localhost:" + port;
    }

    @Test
    @DisplayName("测试处理 ExcelImportException")
    public void testHandleExcelImportException() {
        // 创建一个无效的 Excel 文件（实际上是文本文件）
        String invalidContent = "This is not a valid Excel file";
        Resource resource = new ByteArrayResource(invalidContent.getBytes(StandardCharsets.UTF_8)) {
            @Override
            public String getFilename() {
                return "invalid.xlsx";
            }
        };

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", resource);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        ResponseEntity<Result> response = restTemplate.postForEntity(
                getBaseUrl() + "/api/excel/import/simple?dataClass=java.lang.String",
                requestEntity,
                Result.class
        );

        // 验证响应
        assertNotNull(response);
        assertNotNull(response.getBody());
        assertFalse(response.getBody().isSuccess());
        assertNotNull(response.getBody().getCode());
        assertNotNull(response.getBody().getMessage());
        assertNotNull(response.getBody().getTimestamp());
    }

    @Test
    @DisplayName("测试处理 IllegalArgumentException")
    public void testHandleIllegalArgumentException() {
        // 发送无效的数据类型
        String requestBody = """
                {
                    "fileName": "test",
                    "dataClass": "com.example.NonExistentClass",
                    "data": "[]"
                }
                """;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> requestEntity = new HttpEntity<>(requestBody, headers);

        ResponseEntity<Result> response = restTemplate.postForEntity(
                getBaseUrl() + "/api/excel/export/simple",
                requestEntity,
                Result.class
        );

        // 验证响应
        assertNotNull(response);
        assertNotNull(response.getBody());
        assertFalse(response.getBody().isSuccess());
        assertNotNull(response.getBody().getCode());
        assertNotNull(response.getBody().getMessage());
    }

    @Test
    @DisplayName("测试处理文件格式错误")
    public void testHandleFileFormatError() throws IOException {
        // 创建一个临时文本文件
        Path tempFile = Files.createTempFile("test", ".txt");
        Files.writeString(tempFile, "This is a text file, not Excel");

        Resource resource = new FileSystemResource(tempFile.toFile());

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", resource);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        ResponseEntity<Result> response = restTemplate.postForEntity(
                getBaseUrl() + "/api/excel/import/simple?dataClass=java.lang.String",
                requestEntity,
                Result.class
        );

        // 验证响应
        assertNotNull(response);
        assertNotNull(response.getBody());
        assertFalse(response.getBody().isSuccess());
        assertNotNull(response.getBody().getCode());
        assertNotNull(response.getBody().getMessage());

        // 清理临时文件
        Files.deleteIfExists(tempFile);
    }

    @Test
    @DisplayName("测试处理空文件")
    public void testHandleEmptyFile() throws IOException {
        // 创建一个空文件
        Path tempFile = Files.createTempFile("empty", ".xlsx");

        Resource resource = new FileSystemResource(tempFile.toFile());

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", resource);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        ResponseEntity<Result> response = restTemplate.postForEntity(
                getBaseUrl() + "/api/excel/import/simple?dataClass=java.lang.String",
                requestEntity,
                Result.class
        );

        // 验证响应
        assertNotNull(response);
        assertNotNull(response.getBody());
        assertFalse(response.getBody().isSuccess());
        assertNotNull(response.getBody().getCode());
        assertNotNull(response.getBody().getMessage());

        // 清理临时文件
        Files.deleteIfExists(tempFile);
    }

    @Test
    @DisplayName("测试处理参数错误")
    public void testHandleParameterError() {
        // 发送缺少必需参数的请求
        String requestBody = """
                {
                    "fileName": "test"
                }
                """;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<String> requestEntity = new HttpEntity<>(requestBody, headers);

        ResponseEntity<Result> response = restTemplate.postForEntity(
                getBaseUrl() + "/api/excel/export/simple",
                requestEntity,
                Result.class
        );

        // 验证响应
        assertNotNull(response);
        assertNotNull(response.getBody());
        assertFalse(response.getBody().isSuccess());
        assertNotNull(response.getBody().getCode());
        assertNotNull(response.getBody().getMessage());
    }

    @Test
    @DisplayName("测试处理不存在的资源")
    public void testHandleNotFound() {
        // 访问不存在的接口
        ResponseEntity<Result> response = restTemplate.getForEntity(
                getBaseUrl() + "/api/excel/non-existent",
                Result.class
        );

        // 验证响应
        assertNotNull(response);
        assertNotNull(response.getBody());
        assertFalse(response.getBody().isSuccess());
        assertNotNull(response.getBody().getCode());
        assertNotNull(response.getBody().getMessage());
    }

    /**
     * 自定义 FileSystemResource 实现
     */
    private static class FileSystemResource extends org.springframework.core.io.FileSystemResource {
        public FileSystemResource(java.io.File file) {
            super(file);
        }

        @Override
        public String getFilename() {
            return getFile().getName();
        }
    }
}