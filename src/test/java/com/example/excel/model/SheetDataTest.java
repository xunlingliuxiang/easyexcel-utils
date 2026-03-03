package com.example.excel.model;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

/**
 * SheetData 测试
 */
class SheetDataTest {

    @Test
    void testBuilder() {
        SheetData<String> sheetData = SheetData.<String>builder()
                .sheetName("测试Sheet")
                .data(List.of("data1", "data2"))
                .dataClass("java.lang.String")
                .build();

        assertEquals("测试Sheet", sheetData.getSheetName());
        assertEquals(2, sheetData.getData().size());
        assertEquals("java.lang.String", sheetData.getDataClass());
    }

    @Test
    void testOfMethod() {
        List<String> data = List.of("item1", "item2");
        SheetData<String> sheetData = SheetData.of("Sheet1", data, String.class);

        assertEquals("Sheet1", sheetData.getSheetName());
        assertEquals(data, sheetData.getData());
        assertEquals(String.class, sheetData.getDataType());
        assertEquals(String.class.getName(), sheetData.getDataClass());
    }

    @Test
    void testNoArgsConstructor() {
        SheetData<String> sheetData = new SheetData<>();
        assertNull(sheetData.getSheetName());
        assertNull(sheetData.getData());
        assertNull(sheetData.getDataClass());
        assertNull(sheetData.getDataType());
    }

    @Test
    void testAllArgsConstructor() {
        List<String> data = List.of("test");
        SheetData<String> sheetData = new SheetData<>("Sheet", data, "java.lang.String", String.class, null);

        assertEquals("Sheet", sheetData.getSheetName());
        assertEquals(data, sheetData.getData());
        assertEquals("java.lang.String", sheetData.getDataClass());
        assertEquals(String.class, sheetData.getDataType());
    }

    @Test
    void testSettersAndGetters() {
        SheetData<String> sheetData = new SheetData<>();

        sheetData.setSheetName("TestSheet");
        assertEquals("TestSheet", sheetData.getSheetName());

        sheetData.setData(List.of("data"));
        assertEquals(1, sheetData.getData().size());

        sheetData.setDataClass("java.lang.String");
        assertEquals("java.lang.String", sheetData.getDataClass());

        sheetData.setDataType(String.class);
        assertEquals(String.class, sheetData.getDataType());

        sheetData.setDataJson("[{\"value\":\"test\"}]");
        assertEquals("[{\"value\":\"test\"}]", sheetData.getDataJson());
    }
}