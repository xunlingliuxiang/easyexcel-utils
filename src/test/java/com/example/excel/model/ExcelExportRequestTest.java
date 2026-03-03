package com.example.excel.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * ExcelExportRequest 测试
 */
class ExcelExportRequestTest {

    @Test
    void testNoArgsConstructor() {
        ExcelExportRequest request = new ExcelExportRequest();
        assertNull(request.getFileName());
        assertNull(request.getSheetName());
        assertNull(request.getData());
        assertNull(request.getDataClass());
        assertEquals(Boolean.TRUE, request.getIncludeHeader());
        assertEquals(Boolean.TRUE, request.getAutoColumnWidth());
    }

    @Test
    void testSettersAndGetters() {
        ExcelExportRequest request = new ExcelExportRequest();

        request.setFileName("test.xlsx");
        assertEquals("test.xlsx", request.getFileName());

        request.setSheetName("Sheet1");
        assertEquals("Sheet1", request.getSheetName());

        request.setData("[{\"id\":1,\"name\":\"test\"}]");
        assertEquals("[{\"id\":1,\"name\":\"test\"}]", request.getData());

        request.setDataClass("com.example.excel.model.UserVO");
        assertEquals("com.example.excel.model.UserVO", request.getDataClass());

        request.setIncludeHeader(true);
        assertTrue(request.getIncludeHeader());

        request.setAutoColumnWidth(true);
        assertTrue(request.getAutoColumnWidth());

        request.setStreamMode(true);
        assertTrue(request.getStreamMode());

        request.setBatchSize(1000);
        assertEquals(1000, request.getBatchSize());

        request.setTemplatePath("classpath:templates/test.xlsx");
        assertEquals("classpath:templates/test.xlsx", request.getTemplatePath());

        request.setMultiSheet(true);
        assertTrue(request.getMultiSheet());

        request.setSheetDataList("[{\"sheetName\":\"Sheet1\"}]");
        assertEquals("[{\"sheetName\":\"Sheet1\"}]", request.getSheetDataList());
    }

    @Test
    void testCanEqual() {
        ExcelExportRequest request1 = new ExcelExportRequest();
        ExcelExportRequest request2 = new ExcelExportRequest();
        ExcelExportRequest request3 = new ExcelExportRequest();

        request1.setFileName("test.xlsx");
        request2.setFileName("test.xlsx");
        request3.setFileName("other.xlsx");

        assertTrue(request1.canEqual(request2));
        assertFalse(request1.canEqual(null));
        assertFalse(request1.canEqual("string"));

        // 相同对象应该相等
        assertEquals(request1, request1);
        assertEquals(request1, request2);

        // 不同对象不应该相等
        assertNotEquals(request1, request3);
    }

    @Test
    void testHashCode() {
        ExcelExportRequest request1 = new ExcelExportRequest();
        ExcelExportRequest request2 = new ExcelExportRequest();

        request1.setFileName("test.xlsx");
        request2.setFileName("test.xlsx");

        assertEquals(request1.hashCode(), request2.hashCode());

        request2.setFileName("other.xlsx");
        assertNotEquals(request1.hashCode(), request2.hashCode());
    }

    @Test
    void testToString() {
        ExcelExportRequest request = new ExcelExportRequest();
        request.setFileName("test.xlsx");
        request.setSheetName("Sheet1");

        String toString = request.toString();
        assertTrue(toString.contains("test.xlsx"));
        assertTrue(toString.contains("Sheet1"));
    }
}