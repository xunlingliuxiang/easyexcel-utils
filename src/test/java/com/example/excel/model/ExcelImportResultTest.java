package com.example.excel.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ExcelImportResult 测试类
 */
class ExcelImportResultTest {

    @Test
    void testConstructorAndGetters() {
        List<String> successData = new ArrayList<>();
        successData.add("data1");
        successData.add("data2");

        List<ExcelError> errors = new ArrayList<>();
        errors.add(new ExcelError(1, 0, "name", "", "Name cannot be empty"));

        ExcelImportResult<String> result = new ExcelImportResult<>(successData, errors);

        assertEquals(2, result.getSuccessData().size());
        assertEquals(1, result.getErrors().size());
        assertEquals(3, result.getTotalCount());
        assertEquals(2, result.getSuccessCount());
        assertEquals(1, result.getErrorCount());
    }

    @Test
    void testConstructorWithEmptyLists() {
        List<String> successData = new ArrayList<>();
        List<ExcelError> errors = new ArrayList<>();

        ExcelImportResult<String> result = new ExcelImportResult<>(successData, errors);

        assertTrue(result.getSuccessData().isEmpty());
        assertTrue(result.getErrors().isEmpty());
        assertEquals(0, result.getTotalCount());
        assertEquals(0, result.getSuccessCount());
        assertEquals(0, result.getErrorCount());
    }

    @Test
    void testHasErrors() {
        List<String> successData = new ArrayList<>();
        List<ExcelError> errors = new ArrayList<>();
        errors.add(new ExcelError(1, 0, "name", "", "error"));

        ExcelImportResult<String> result = new ExcelImportResult<>(successData, errors);

        assertTrue(result.hasErrors());
    }

    @Test
    void testHasErrorsWhenNoErrors() {
        List<String> successData = new ArrayList<>();
        successData.add("data1");

        List<ExcelError> errors = new ArrayList<>();

        ExcelImportResult<String> result = new ExcelImportResult<>(successData, errors);

        assertFalse(result.hasErrors());
    }

    @Test
    void testIsAllSuccess() {
        List<String> successData = new ArrayList<>();
        successData.add("data1");
        successData.add("data2");

        List<ExcelError> errors = new ArrayList<>();

        ExcelImportResult<String> result = new ExcelImportResult<>(successData, errors);

        assertTrue(result.isAllSuccess());
    }

    @Test
    void testIsAllSuccessWhenHasErrors() {
        List<String> successData = new ArrayList<>();
        successData.add("data1");

        List<ExcelError> errors = new ArrayList<>();
        errors.add(new ExcelError(1, 0, "name", "", "error"));

        ExcelImportResult<String> result = new ExcelImportResult<>(successData, errors);

        assertFalse(result.isAllSuccess());
    }

    @Test
    void testIsAllSuccessWhenEmpty() {
        List<String> successData = new ArrayList<>();
        List<ExcelError> errors = new ArrayList<>();

        ExcelImportResult<String> result = new ExcelImportResult<>(successData, errors);

        assertTrue(result.isAllSuccess());
    }

    @Test
    void testSetters() {
        ExcelImportResult<String> result = new ExcelImportResult<>();

        List<String> successData = new ArrayList<>();
        successData.add("data1");

        List<ExcelError> errors = new ArrayList<>();
        errors.add(new ExcelError(1, 0, "name", "", "error"));

        result.setSuccessData(successData);
        result.setErrors(errors);

        assertEquals(1, result.getSuccessData().size());
        assertEquals(1, result.getErrors().size());
    }

    @Test
    void testMultipleErrors() {
        List<String> successData = new ArrayList<>();
        successData.add("data1");

        List<ExcelError> errors = new ArrayList<>();
        errors.add(new ExcelError(1, 0, "name", "", "Name cannot be empty"));
        errors.add(new ExcelError(2, 1, "age", "-1", "Age must be positive"));
        errors.add(new ExcelError(3, 2, "email", "invalid", "Invalid email"));

        ExcelImportResult<String> result = new ExcelImportResult<>(successData, errors);

        assertEquals(1, result.getSuccessCount());
        assertEquals(3, result.getErrorCount());
        assertEquals(4, result.getTotalCount());
        assertTrue(result.hasErrors());
        assertFalse(result.isAllSuccess());
    }

    @Test
    void testSuccessDataModification() {
        List<String> successData = new ArrayList<>();
        successData.add("data1");

        List<ExcelError> errors = new ArrayList<>();

        ExcelImportResult<String> result = new ExcelImportResult<>(successData, errors);

        // 修改原始列表不应该影响结果
        successData.add("data2");

        assertEquals(1, result.getSuccessData().size());
    }

    @Test
    void testErrorsModification() {
        List<String> successData = new ArrayList<>();

        List<ExcelError> errors = new ArrayList<>();
        errors.add(new ExcelError(1, 0, "name", "", "error"));

        ExcelImportResult<String> result = new ExcelImportResult<>(successData, errors);

        // 修改原始列表不应该影响结果
        errors.add(new ExcelError(2, 0, "age", "invalid", "error"));

        assertEquals(1, result.getErrors().size());
    }
}