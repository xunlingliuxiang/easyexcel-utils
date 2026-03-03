package com.example.excel.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ExcelProperties 测试类
 *
 * @author ExcelUtils
 * @since 1.0.0
 */
class ExcelPropertiesTest {

    private ExcelProperties properties;

    @BeforeEach
    void setUp() {
        properties = new ExcelProperties();
    }

    @Test
    void testDefaultValues() {
        // 验证默认值
        assertEquals("classpath:templates/", properties.getTemplatePath());
        assertTrue(properties.isStreamMode());
        assertEquals(1000, properties.getBatchSize());
        assertEquals(8192, properties.getWriteBufferSize());
        assertEquals(8192, properties.getReadBufferSize());
        assertTrue(properties.isAutoColumnWidth());
        assertTrue(properties.isIncludeHeader());
        assertEquals("Sheet1", properties.getDefaultSheetName());
    }

    @Test
    void testSettersAndGetters() {
        // 测试所有 setter 和 getter
        properties.setTemplatePath("custom/path/");
        assertEquals("custom/path/", properties.getTemplatePath());

        properties.setStreamMode(false);
        assertFalse(properties.isStreamMode());

        properties.setBatchSize(500);
        assertEquals(500, properties.getBatchSize());

        properties.setWriteBufferSize(4096);
        assertEquals(4096, properties.getWriteBufferSize());

        properties.setReadBufferSize(4096);
        assertEquals(4096, properties.getReadBufferSize());

        properties.setAutoColumnWidth(false);
        assertFalse(properties.isAutoColumnWidth());

        properties.setIncludeHeader(false);
        assertFalse(properties.isIncludeHeader());

        properties.setDefaultSheetName("CustomSheet");
        assertEquals("CustomSheet", properties.getDefaultSheetName());
    }

    @Test
    void testConfigurationPropertiesAnnotation() {
        // 验证 @ConfigurationProperties 注解
        ConfigurationProperties annotation = properties.getClass()
                .getAnnotation(ConfigurationProperties.class);

        assertNotNull(annotation);
        assertEquals("excel", annotation.prefix());
    }

    @Test
    void testBatchSizeValidation() {
        // 测试批量大小边界值
        properties.setBatchSize(0);
        assertEquals(0, properties.getBatchSize());

        properties.setBatchSize(-1);
        assertEquals(-1, properties.getBatchSize());

        properties.setBatchSize(100000);
        assertEquals(100000, properties.getBatchSize());
    }

    @Test
    void testBufferSizeValidation() {
        // 测试缓冲区大小边界值
        properties.setWriteBufferSize(1024);
        assertEquals(1024, properties.getWriteBufferSize());

        properties.setReadBufferSize(1024);
        assertEquals(1024, properties.getReadBufferSize());

        properties.setWriteBufferSize(65536);
        assertEquals(65536, properties.getWriteBufferSize());

        properties.setReadBufferSize(65536);
        assertEquals(65536, properties.getReadBufferSize());
    }
}