package com.example.excel.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * ExcelImportRequest 测试
 */
class ExcelImportRequestTest {

    @Test
    void testNoArgsConstructor() {
        ExcelImportRequest request = new ExcelImportRequest();
        assertNull(request.getDataClass());
        assertNull(request.getSheetName());
        assertEquals(Integer.valueOf(0), request.getSheetNo());
        assertEquals(Integer.valueOf(0), request.getHeadRowNumber());
        assertEquals(Boolean.TRUE, request.getSkipEmptyRows());
        assertEquals(Boolean.FALSE, request.getStrictTypeCheck());
        assertEquals("BASIC", request.getValidationStrategy());
    }

    @Test
    void testSettersAndGetters() {
        ExcelImportRequest request = new ExcelImportRequest();

        request.setDataClass("com.example.excel.model.UserVO");
        assertEquals("com.example.excel.model.UserVO", request.getDataClass());

        request.setSheetName("Sheet1");
        assertEquals("Sheet1", request.getSheetName());

        request.setSheetNo(0);
        assertEquals(0, request.getSheetNo());

        request.setHeadRowNumber(1);
        assertEquals(1, request.getHeadRowNumber());

        request.setSkipEmptyRows(true);
        assertTrue(request.getSkipEmptyRows());

        request.setStrictTypeCheck(true);
        assertTrue(request.getStrictTypeCheck());

        request.setValidationStrategy("BASIC");
        assertEquals("BASIC", request.getValidationStrategy());
    }

    @Test
    void testCanEqual() {
        ExcelImportRequest request1 = new ExcelImportRequest();
        ExcelImportRequest request2 = new ExcelImportRequest();
        ExcelImportRequest request3 = new ExcelImportRequest();

        request1.setDataClass("com.example.excel.model.UserVO");
        request2.setDataClass("com.example.excel.model.UserVO");
        request3.setDataClass("com.example.excel.model.Other");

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
        ExcelImportRequest request1 = new ExcelImportRequest();
        ExcelImportRequest request2 = new ExcelImportRequest();

        request1.setDataClass("com.example.excel.model.UserVO");
        request2.setDataClass("com.example.excel.model.UserVO");

        assertEquals(request1.hashCode(), request2.hashCode());

        request2.setDataClass("com.example.excel.model.Other");
        assertNotEquals(request1.hashCode(), request2.hashCode());
    }

    @Test
    void testToString() {
        ExcelImportRequest request = new ExcelImportRequest();
        request.setDataClass("com.example.excel.model.UserVO");
        request.setSheetName("Sheet1");

        String toString = request.toString();
        assertTrue(toString.contains("com.example.excel.model.UserVO"));
        assertTrue(toString.contains("Sheet1"));
    }
}