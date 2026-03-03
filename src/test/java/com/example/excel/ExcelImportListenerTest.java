package com.example.excel;

import com.example.excel.config.ExcelImportConfig;
import com.example.excel.model.ExcelImportResult;
import com.example.excel.model.UserVO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ExcelImportListener 测试
 */
class ExcelImportListenerTest {

    private ExcelImportConfig config;
    private ExcelImportListener<UserVO> listener;

    @BeforeEach
    void setUp() {
        config = ExcelImportConfig.builder()
                .sheetNo(0)
                .headRowNumber(1)
                .build();
        listener = new ExcelImportListener<>(config);
    }

    @Test
    void testConstructor() {
        ExcelImportListener<UserVO> newListener = new ExcelImportListener<>(config);
        assertNotNull(newListener);
        assertEquals(0, newListener.getSuccessData().size());
        assertEquals(0, newListener.getErrors().size());
        assertFalse(newListener.hasError());
    }

    @Test
    void testGetImportResultWithNoData() {
        ExcelImportResult<UserVO> result = listener.getImportResult();

        assertNotNull(result);
        assertEquals(0, result.getSuccessCount());
        assertEquals(0, result.getErrorCount());
        assertEquals(0, result.getTotalCount());
        assertFalse(result.hasErrors());
        assertTrue(result.isAllSuccess());
    }

    @Test
    void testHasErrorInitial() {
        assertFalse(listener.hasError());
    }

    @Test
    void testGetSuccessDataReturnsCopy() {
        ExcelImportListener<UserVO> newListener = new ExcelImportListener<>(config);

        List<UserVO> successData1 = newListener.getSuccessData();
        List<UserVO> successData2 = newListener.getSuccessData();

        // 验证返回的是副本
        assertNotSame(successData1, successData2);
        assertEquals(successData1.size(), successData2.size());
    }

    @Test
    void testGetErrorsReturnsCopy() {
        ExcelImportListener<UserVO> newListener = new ExcelImportListener<>(config);

        java.util.List<com.example.excel.model.ExcelError> errors1 = newListener.getErrors();
        java.util.List<com.example.excel.model.ExcelError> errors2 = newListener.getErrors();

        // 验证返回的是副本
        assertNotSame(errors1, errors2);
        assertEquals(errors1.size(), errors2.size());
    }

    @Test
    void testConfigIsReadAll() {
        config = ExcelImportConfig.builder()
                .sheetNo(0)
                .headRowNumber(1)
                .readAll(true)
                .build();

        ExcelImportListener<UserVO> newListener = new ExcelImportListener<>(config);
        assertNotNull(newListener);
    }

    @Test
    void testConfigIsStrictValidation() {
        config = ExcelImportConfig.builder()
                .sheetNo(0)
                .headRowNumber(1)
                .strictValidation(true)
                .build();

        ExcelImportListener<UserVO> newListener = new ExcelImportListener<>(config);
        assertNotNull(newListener);
    }
}