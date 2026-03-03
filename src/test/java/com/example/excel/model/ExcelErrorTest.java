package com.example.excel.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ExcelError 测试类
 */
class ExcelErrorTest {

    @Test
    void testConstructorAndGetters() {
        ExcelError error = new ExcelError(1, 2, "name", "Invalid Value", "Name cannot be empty");

        assertEquals(1, error.getRowIndex());
        assertEquals(2, error.getColumnIndex());
        assertEquals("name", error.getFieldName());
        assertEquals("Invalid Value", error.getErrorValue());
        assertEquals("Name cannot be empty", error.getMessage());
    }

    @Test
    void testConstructorWithZeroIndex() {
        ExcelError error = new ExcelError(0, 0, "age", null, "Age must be positive");

        assertEquals(0, error.getRowIndex());
        assertEquals(0, error.getColumnIndex());
        assertEquals("age", error.getFieldName());
        assertNull(error.getErrorValue());
        assertEquals("Age must be positive", error.getMessage());
    }

    @Test
    void testToMap() {
        ExcelError error = new ExcelError(3, 4, "email", "invalid-email", "Invalid email format");

        var map = error.toMap();

        assertNotNull(map);
        assertEquals(5, map.size());
        assertEquals(3, map.get("rowIndex"));
        assertEquals(4, map.get("columnIndex"));
        assertEquals("email", map.get("fieldName"));
        assertEquals("invalid-email", map.get("errorValue"));
        assertEquals("Invalid email format", map.get("message"));
    }

    @Test
    void testToMapWithNullValue() {
        ExcelError error = new ExcelError(5, 6, "phone", null, "Phone number is required");

        var map = error.toMap();

        assertNotNull(map);
        assertNull(map.get("errorValue"));
    }

    @Test
    void testSetters() {
        ExcelError error = new ExcelError();
        error.setRowIndex(10);
        error.setColumnIndex(20);
        error.setFieldName("address");
        error.setErrorValue("Too long address");
        error.setMessage("Address exceeds maximum length");

        assertEquals(10, error.getRowIndex());
        assertEquals(20, error.getColumnIndex());
        assertEquals("address", error.getFieldName());
        assertEquals("Too long address", error.getErrorValue());
        assertEquals("Address exceeds maximum length", error.getMessage());
    }

    @Test
    void testEqualsAndHashCode() {
        ExcelError error1 = new ExcelError(1, 2, "name", "test", "error");
        ExcelError error2 = new ExcelError(1, 2, "name", "test", "error");
        ExcelError error3 = new ExcelError(1, 2, "name", "test2", "error");

        assertEquals(error1, error2);
        assertEquals(error1.hashCode(), error2.hashCode());
        assertNotEquals(error1, error3);
    }

    @Test
    void testToString() {
        ExcelError error = new ExcelError(1, 2, "name", "test", "error message");

        String str = error.toString();
        assertNotNull(str);
        assertTrue(str.contains("rowIndex=1"));
        assertTrue(str.contains("columnIndex=2"));
        assertTrue(str.contains("fieldName=name"));
    }
}