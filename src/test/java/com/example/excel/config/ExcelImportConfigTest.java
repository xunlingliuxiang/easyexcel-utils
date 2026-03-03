package com.example.excel.config;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ExcelImportConfigTest {

    @Test
    void testBuilderPattern() {
        ExcelImportConfig config = ExcelImportConfig.builder()
            .sheetNo(0)
            .headRowNumber(1)
            .build();

        assertEquals(0, config.getSheetNo());
        assertEquals(1, config.getHeadRowNumber());
    }

    @Test
    void testBuilderWithValidation() {
        ExcelImportConfig config = ExcelImportConfig.builder()
            .sheetNo(0)
            .strictValidation(true)
            .build();

        assertTrue(config.isStrictValidation());
    }

    @Test
    void testDefaultValues() {
        ExcelImportConfig config = ExcelImportConfig.builder()
            .build();

        // 验证默认值
        assertEquals(0, config.getSheetNo());
        assertEquals(1, config.getHeadRowNumber());
        assertFalse(config.isStrictValidation());
        assertFalse(config.isReadAll());
        assertEquals(8192, config.getReadBufferSize());
    }

    @Test
    void testCustomSheetNo() {
        ExcelImportConfig config = ExcelImportConfig.builder()
            .sheetNo(2)
            .build();

        assertEquals(2, config.getSheetNo());
    }

    @Test
    void testCustomHeadRowNumber() {
        ExcelImportConfig config = ExcelImportConfig.builder()
            .headRowNumber(2)
            .build();

        assertEquals(2, config.getHeadRowNumber());
    }

    @Test
    void testReadAllEnabled() {
        ExcelImportConfig config = ExcelImportConfig.builder()
            .readAll(true)
            .build();

        assertTrue(config.isReadAll());
    }

    @Test
    void testCustomBufferSize() {
        ExcelImportConfig config = ExcelImportConfig.builder()
            .readBufferSize(16384)
            .build();

        assertEquals(16384, config.getReadBufferSize());
    }
}