package com.example.excel.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * 动态表头异常测试类
 */
class DynamicHeaderExceptionTest {

    // ==================== DynamicHeaderParseException 测试 ====================

    @Test
    void testDynamicHeaderParseExceptionWithFullContext() {
        DynamicHeaderParseException exception = new DynamicHeaderParseException(
            "员工姓名",
            "Employee Name",
            1,
            "无法映射到字段"
        );

        assertEquals("员工姓名", exception.getHeaderName());
        assertEquals("Employee Name", exception.getHeaderAlias());
        assertEquals(1, exception.getColumnIndex());
        assertEquals("无法映射到字段", exception.getMessage());
    }

    @Test
    void testDynamicHeaderParseExceptionWithMessageOnly() {
        DynamicHeaderParseException exception = new DynamicHeaderParseException("表头解析失败");
        assertEquals("表头解析失败", exception.getMessage());
    }

    @Test
    void testDynamicHeaderParseExceptionWithCause() {
        Throwable cause = new RuntimeException("底层错误");
        DynamicHeaderParseException exception = new DynamicHeaderParseException("表头解析失败", cause);
        
        assertEquals("表头解析失败", exception.getMessage());
        assertEquals(cause, exception.getCause());
    }

    @Test
    void testDynamicHeaderParseExceptionGetDetailedMessage() {
        DynamicHeaderParseException exception = new DynamicHeaderParseException(
            "员工姓名",
            "Employee Name",
            1,
            "无法映射到字段"
        );

        String detailedMessage = exception.getDetailedMessage();
        assertTrue(detailedMessage.contains("第2列")); // columnIndex + 1
        assertTrue(detailedMessage.contains("员工姓名"));
        assertTrue(detailedMessage.contains("Employee Name"));
        assertTrue(detailedMessage.contains("无法映射到字段"));
    }

    // ==================== FieldMappingException 测试 ====================

    @Test
    void testFieldMappingExceptionWithFullContext() {
        FieldMappingException exception = new FieldMappingException(
            "employeeName",
            "员工姓名",
            3,
            "张三",
            "字段类型不匹配"
        );

        assertEquals("employeeName", exception.getFieldName());
        assertEquals("员工姓名", exception.getHeaderName());
        assertEquals(3, exception.getRowIndex());
        assertEquals("张三", exception.getErrorValue());
        assertEquals("字段类型不匹配", exception.getMessage());
    }

    @Test
    void testFieldMappingExceptionWithMessageOnly() {
        FieldMappingException exception = new FieldMappingException("字段映射失败");
        assertEquals("字段映射失败", exception.getMessage());
    }

    @Test
    void testFieldMappingExceptionWithCause() {
        Throwable cause = new IllegalArgumentException("类型转换错误");
        FieldMappingException exception = new FieldMappingException("字段映射失败", cause);
        
        assertEquals("字段映射失败", exception.getMessage());
        assertEquals(cause, exception.getCause());
    }

    @Test
    void testFieldMappingExceptionGetDetailedMessage() {
        FieldMappingException exception = new FieldMappingException(
            "employeeName",
            "员工姓名",
            3,
            "张三",
            "字段类型不匹配"
        );

        String detailedMessage = exception.getDetailedMessage();
        assertTrue(detailedMessage.contains("第4行")); // rowIndex + 1
        assertTrue(detailedMessage.contains("employeeName"));
        assertTrue(detailedMessage.contains("员工姓名"));
        assertTrue(detailedMessage.contains("字段类型不匹配"));
    }

    // ==================== DynamicDataValidationException 测试 ====================

    @Test
    void testDynamicDataValidationExceptionWithFullContext() {
        DynamicDataValidationException exception = new DynamicDataValidationException(
            "salary",
            "薪资",
            5,
            "-1000",
            "薪资不能为负数"
        );

        assertEquals("salary", exception.getFieldName());
        assertEquals("薪资", exception.getHeaderName());
        assertEquals(5, exception.getRowIndex());
        assertEquals("-1000", exception.getErrorValue());
        assertEquals("薪资不能为负数", exception.getMessage());
    }

    @Test
    void testDynamicDataValidationExceptionWithMessageOnly() {
        DynamicDataValidationException exception = new DynamicDataValidationException("数据校验失败");
        assertEquals("数据校验失败", exception.getMessage());
    }

    @Test
    void testDynamicDataValidationExceptionWithCause() {
        Throwable cause = new IllegalStateException("校验规则错误");
        DynamicDataValidationException exception = new DynamicDataValidationException("数据校验失败", cause);
        
        assertEquals("数据校验失败", exception.getMessage());
        assertEquals(cause, exception.getCause());
    }

    @Test
    void testDynamicDataValidationExceptionGetDetailedMessage() {
        DynamicDataValidationException exception = new DynamicDataValidationException(
            "salary",
            "薪资",
            5,
            "-1000",
            "薪资不能为负数"
        );

        String detailedMessage = exception.getDetailedMessage();
        assertTrue(detailedMessage.contains("第6行")); // rowIndex + 1
        assertTrue(detailedMessage.contains("salary"));
        assertTrue(detailedMessage.contains("薪资"));
        assertTrue(detailedMessage.contains("薪资不能为负数"));
    }

    // ==================== 继承性测试 ====================

    @Test
    void testDynamicHeaderParseExceptionExtendsExcelException() {
        DynamicHeaderParseException exception = new DynamicHeaderParseException("测试");
        assertTrue(exception instanceof ExcelException);
    }

    @Test
    void testFieldMappingExceptionExtendsExcelException() {
        FieldMappingException exception = new FieldMappingException("测试");
        assertTrue(exception instanceof ExcelException);
    }

    @Test
    void testDynamicDataValidationExceptionExtendsExcelException() {
        DynamicDataValidationException exception = new DynamicDataValidationException("测试");
        assertTrue(exception instanceof ExcelException);
    }

    // ==================== 边界条件测试 ====================

    @Test
    void testDynamicHeaderParseExceptionWithNullHeaderName() {
        DynamicHeaderParseException exception = new DynamicHeaderParseException(
            null,
            "Employee Name",
            1,
            "无法映射到字段"
        );
        assertNull(exception.getHeaderName());
    }

    @Test
    void testFieldMappingExceptionWithNullRowIndex() {
        FieldMappingException exception = new FieldMappingException(
            "employeeName",
            "员工姓名",
            null,
            "张三",
            "字段类型不匹配"
        );
        assertNull(exception.getRowIndex());
    }

    @Test
    void testDynamicDataValidationExceptionWithNullErrorValue() {
        DynamicDataValidationException exception = new DynamicDataValidationException(
            "salary",
            "薪资",
            5,
            null,
            "薪资不能为负数"
        );
        assertNull(exception.getErrorValue());
    }
}