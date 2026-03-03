package com.example.excel.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ExcelExportExceptionTest {

    @Test
    void testCreateExportException() {
        ExcelExportException exception = new ExcelExportException(
            ExcelExportException.ExportType.TEMPLATE, "Template not found"
        );

        assertEquals(ExcelExportException.ExportType.TEMPLATE, exception.getExportType());
        assertEquals("Template not found", exception.getMessage());
    }

    @Test
    void testCreateExportExceptionWithCause() {
        Throwable cause = new RuntimeException("File not found");
        ExcelExportException exception = new ExcelExportException(
            ExcelExportException.ExportType.SIMPLE, "Export failed", cause
        );

        assertEquals(ExcelExportException.ExportType.SIMPLE, exception.getExportType());
        assertEquals("Export failed", exception.getMessage());
        assertEquals(cause, exception.getCause());
    }

    @Test
    void testExportTypeEnumValues() {
        assertEquals(3, ExcelExportException.ExportType.values().length);
        assertEquals("SIMPLE", ExcelExportException.ExportType.SIMPLE.name());
        assertEquals("TEMPLATE", ExcelExportException.ExportType.TEMPLATE.name());
        assertEquals("MULTI_SHEET", ExcelExportException.ExportType.MULTI_SHEET.name());
    }
}