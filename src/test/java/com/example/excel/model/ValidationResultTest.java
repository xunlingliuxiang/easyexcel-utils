package com.example.excel.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * ValidationResult 测试类
 */
class ValidationResultTest {

    @Test
    void testSuccess() {
        ValidationResult result = ValidationResult.success();
        
        assertTrue(result.isValid());
        assertNull(result.getErrorMessage());
    }

    @Test
    void testFailure() {
        String errorMessage = "年龄不能小于0";
        ValidationResult result = ValidationResult.failure(errorMessage);
        
        assertFalse(result.isValid());
        assertEquals(errorMessage, result.getErrorMessage());
    }

    @Test
    void testFailureWithNullMessage() {
        ValidationResult result = ValidationResult.failure(null);
        
        assertFalse(result.isValid());
        assertNull(result.getErrorMessage());
    }

    @Test
    void testFailureWithEmptyMessage() {
        ValidationResult result = ValidationResult.failure("");
        
        assertFalse(result.isValid());
        assertEquals("", result.getErrorMessage());
    }
}