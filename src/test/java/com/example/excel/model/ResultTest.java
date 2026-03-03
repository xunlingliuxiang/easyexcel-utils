package com.example.excel.model;

import com.example.excel.exception.ErrorCode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Result 统一返回结果类测试
 */
@DisplayName("Result 统一返回结果类测试")
public class ResultTest {

    @Test
    @DisplayName("测试成功返回（无数据）")
    public void testOkWithoutData() {
        Result<Void> result = Result.ok();

        assertNotNull(result);
        assertEquals(ErrorCode.SUCCESS.getCode(), result.getCode());
        assertEquals(ErrorCode.SUCCESS.getMessage(), result.getMessage());
        assertNull(result.getData());
        assertNotNull(result.getTimestamp());
        assertTrue(result.isSuccess());
    }

    @Test
    @DisplayName("测试成功返回（带数据）")
    public void testOkWithData() {
        String testData = "Test Data";
        Result<String> result = Result.ok(testData);

        assertNotNull(result);
        assertEquals(ErrorCode.SUCCESS.getCode(), result.getCode());
        assertEquals(ErrorCode.SUCCESS.getMessage(), result.getMessage());
        assertEquals(testData, result.getData());
        assertNotNull(result.getTimestamp());
        assertTrue(result.isSuccess());
    }

    @Test
    @DisplayName("测试成功返回（带消息和数据）")
    public void testOkWithMessageAndData() {
        String testMessage = "操作成功";
        String testData = "Test Data";
        Result<String> result = Result.ok(testMessage, testData);

        assertNotNull(result);
        assertEquals(ErrorCode.SUCCESS.getCode(), result.getCode());
        assertEquals(testMessage, result.getMessage());
        assertEquals(testData, result.getData());
        assertNotNull(result.getTimestamp());
        assertTrue(result.isSuccess());
    }

    @Test
    @DisplayName("测试失败返回（仅消息）")
    public void testFailWithMessage() {
        String errorMessage = "操作失败";
        Result<Void> result = Result.fail(errorMessage);

        assertNotNull(result);
        assertEquals(ErrorCode.SYSTEM_ERROR.getCode(), result.getCode());
        assertEquals(errorMessage, result.getMessage());
        assertNull(result.getData());
        assertNotNull(result.getTimestamp());
        assertFalse(result.isSuccess());
    }

    @Test
    @DisplayName("测试失败返回（带错误码）")
    public void testFailWithCodeAndMessage() {
        Integer errorCode = 2001;
        String errorMessage = "导入失败";
        Result<Void> result = Result.fail(errorCode, errorMessage);

        assertNotNull(result);
        assertEquals(errorCode, result.getCode());
        assertEquals(errorMessage, result.getMessage());
        assertNull(result.getData());
        assertNotNull(result.getTimestamp());
        assertFalse(result.isSuccess());
    }

    @Test
    @DisplayName("测试失败返回（带错误码枚举）")
    public void testFailWithErrorCode() {
        Result<Void> result = Result.fail(ErrorCode.IMPORT_ERROR);

        assertNotNull(result);
        assertEquals(ErrorCode.IMPORT_ERROR.getCode(), result.getCode());
        assertEquals(ErrorCode.IMPORT_ERROR.getMessage(), result.getMessage());
        assertNull(result.getData());
        assertNotNull(result.getTimestamp());
        assertFalse(result.isSuccess());
    }

    @Test
    @DisplayName("测试失败返回（带错误码枚举和自定义消息）")
    public void testFailWithErrorCodeAndCustomMessage() {
        String customMessage = "导入文件格式错误";
        Result<Void> result = Result.fail(ErrorCode.IMPORT_ERROR, customMessage);

        assertNotNull(result);
        assertEquals(ErrorCode.IMPORT_ERROR.getCode(), result.getCode());
        assertEquals(customMessage, result.getMessage());
        assertNull(result.getData());
        assertNotNull(result.getTimestamp());
        assertFalse(result.isSuccess());
    }

    @Test
    @DisplayName("测试构建器模式")
    public void testBuilderPattern() {
        Result<String> result = Result.<String>builder()
                .code(1000)
                .message("测试消息")
                .data("测试数据")
                .timestamp("2026-03-03T10:00:00")
                .build();

        assertNotNull(result);
        assertEquals(1000, result.getCode());
        assertEquals("测试消息", result.getMessage());
        assertEquals("测试数据", result.getData());
        assertEquals("2026-03-03T10:00:00", result.getTimestamp());
    }

    @Test
    @DisplayName("测试 isSuccess 方法")
    public void testIsSuccess() {
        // 成功的情况
        Result<String> successResult = Result.ok("data");
        assertTrue(successResult.isSuccess());

        // 失败的情况
        Result<Void> failResult = Result.fail("error");
        assertFalse(failResult.isSuccess());

        // 自定义成功码
        Result<?> customSuccessResult = Result.builder()
                .code(ErrorCode.SUCCESS.getCode())
                .message("成功")
                .build();
        assertTrue(customSuccessResult.isSuccess());

        // 自定义失败码
        Result<?> customFailResult = Result.builder()
                .code(ErrorCode.IMPORT_ERROR.getCode())
                .message("失败")
                .build();
        assertFalse(customFailResult.isSuccess());
    }

    @Test
    @DisplayName("测试不同的数据类型")
    public void testDifferentDataTypes() {
        // String 类型
        Result<String> stringResult = Result.ok("string");
        assertEquals("string", stringResult.getData());

        // Integer 类型
        Result<Integer> integerResult = Result.ok(123);
        assertEquals(123, integerResult.getData());

        // 自定义对象类型
        TestDataObject testObject = new TestDataObject("name", 25);
        Result<TestDataObject> objectResult = Result.ok(testObject);
        assertEquals(testObject, objectResult.getData());
    }

    @Test
    @DisplayName("测试时间戳格式")
    public void testTimestampFormat() {
        Result<String> result = Result.ok("data");

        assertNotNull(result.getTimestamp());
        // 验证时间戳格式为 ISO_LOCAL_DATE_TIME (yyyy-MM-ddTHH:mm:ss)
        assertTrue(result.getTimestamp().matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}.*"));
    }

    /**
     * 测试用数据对象
     */
    private static class TestDataObject {
        private String name;
        private Integer age;

        public TestDataObject(String name, Integer age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            TestDataObject that = (TestDataObject) obj;
            return age.equals(that.age) && name.equals(that.name);
        }
    }
}
