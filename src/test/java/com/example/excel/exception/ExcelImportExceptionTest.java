package com.example.excel.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ExcelImportExceptionTest {

    @Test
    void testCreateImportException() {
        ExcelImportException exception = new ExcelImportException(
            ExcelImportException.ImportType.SINGLE_SHEET,
            ExcelImportException.ValidationErrorType.REQUIRED,
            "Field is required"
        );

        assertEquals(ExcelImportException.ImportType.SINGLE_SHEET, exception.getImportType());
        assertEquals(ExcelImportException.ValidationErrorType.REQUIRED, exception.getValidationErrorType());
        assertEquals("Field is required", exception.getMessage());
    }

    @Test
    void testCreateImportExceptionWithFullContext() {
        ExcelImportException exception = new ExcelImportException(
            5, 3, "email", "invalid-email",
            ExcelImportException.ImportType.MULTI_SHEET,
            ExcelImportException.ValidationErrorType.FORMAT,
            "Invalid email format"
        );

        assertEquals(5, exception.getRowIndex());
        assertEquals(3, exception.getColumnIndex());
        assertEquals("email", exception.getFieldName());
        assertEquals("invalid-email", exception.getErrorValue());
        assertEquals(ExcelImportException.ImportType.MULTI_SHEET, exception.getImportType());
        assertEquals(ExcelImportException.ValidationErrorType.FORMAT, exception.getValidationErrorType());

        String detailedMessage = exception.getDetailedMessage();
        assertTrue(detailedMessage.contains("第5行"));
        assertTrue(detailedMessage.contains("第3列"));
        assertTrue(detailedMessage.contains("email"));
        assertTrue(detailedMessage.contains("invalid-email"));
    }

    @Test
    void testImportTypeEnumValues() {
        assertEquals(4, ExcelImportException.ImportType.values().length);
        assertEquals("SINGLE_SHEET", ExcelImportException.ImportType.SINGLE_SHEET.name());
        assertEquals("MULTI_SHEET", ExcelImportException.ImportType.MULTI_SHEET.name());
        assertEquals("SIMPLE", ExcelImportException.ImportType.SIMPLE.name());
        assertEquals("DYNAMIC_HEADER", ExcelImportException.ImportType.DYNAMIC_HEADER.name());
    }

    @Test
    void testValidationErrorTypeEnumValues() {
        assertEquals(3, ExcelImportException.ValidationErrorType.values().length);
        assertEquals("REQUIRED", ExcelImportException.ValidationErrorType.REQUIRED.name());
        assertEquals("FORMAT", ExcelImportException.ValidationErrorType.FORMAT.name());
        assertEquals("CUSTOM", ExcelImportException.ValidationErrorType.CUSTOM.name());
    }
}