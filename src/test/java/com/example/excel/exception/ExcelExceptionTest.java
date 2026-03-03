package com.example.excel.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ExcelExceptionTest {

    @Test
    void testCreateExceptionWithFullContext() {
        ExcelException exception = new ExcelException(
            3, 2, "username", "abc", "Invalid format"
        );

        assertEquals(3, exception.getRowIndex());
        assertEquals(2, exception.getColumnIndex());
        assertEquals("username", exception.getFieldName());
        assertEquals("abc", exception.getErrorValue());
        assertEquals("Invalid format", exception.getMessage());

        String detailedMessage = exception.getDetailedMessage();
        assertTrue(detailedMessage.contains("第3行"));
        assertTrue(detailedMessage.contains("第2列"));
        assertTrue(detailedMessage.contains("username"));
    }

    @Test
    void testCreateExceptionWithMessageOnly() {
        ExcelException exception = new ExcelException("Test error");
        assertEquals("Test error", exception.getMessage());
    }
}