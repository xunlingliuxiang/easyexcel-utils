package com.example.excel.config;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ExcelExportConfigTest {

    @Test
    void testBuilderPattern() {
        ExcelExportConfig config = ExcelExportConfig.builder()
            .fileName("test.xlsx")
            .sheetName("Sheet1")
            .streamMode(true)
            .build();

        assertEquals("test.xlsx", config.getFileName());
        assertEquals("Sheet1", config.getSheetName());
        assertTrue(config.isStreamMode());
    }

    @Test
    void testBuilderWithTemplate() {
        ExcelExportConfig config = ExcelExportConfig.builder()
            .templatePath("classpath:templates/test.xlsx")
            .fileName("output.xlsx")
            .build();

        assertEquals("classpath:templates/test.xlsx", config.getTemplatePath());
        assertNotNull(config.getTemplatePath());
    }

    @Test
    void testDefaultValues() {
        ExcelExportConfig config = ExcelExportConfig.builder()
            .fileName("test.xlsx")
            .sheetName("Sheet1")
            .build();

        // 验证默认值
        assertTrue(config.isStreamMode());
        assertEquals(1000, config.getBatchSize());
        assertEquals(8192, config.getWriteBufferSize());
        assertTrue(config.isIncludeHeader());
        assertTrue(config.isAutoColumnWidth());
    }

    @Test
    void testCustomBatchSize() {
        ExcelExportConfig config = ExcelExportConfig.builder()
            .fileName("test.xlsx")
            .sheetName("Sheet1")
            .batchSize(500)
            .build();

        assertEquals(500, config.getBatchSize());
    }

    @Test
    void testDisableHeaderAndAutoWidth() {
        ExcelExportConfig config = ExcelExportConfig.builder()
            .fileName("test.xlsx")
            .sheetName("Sheet1")
            .includeHeader(false)
            .autoColumnWidth(false)
            .build();

        assertFalse(config.isIncludeHeader());
        assertFalse(config.isAutoColumnWidth());
    }
}