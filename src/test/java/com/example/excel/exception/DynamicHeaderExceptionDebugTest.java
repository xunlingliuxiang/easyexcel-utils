package com.example.excel.exception;

import org.junit.jupiter.api.Test;

/**
 * 动态表头异常调试测试
 */
class DynamicHeaderExceptionDebugTest {

    @Test
    void debugDynamicHeaderParseException() {
        DynamicHeaderParseException exception = new DynamicHeaderParseException(
            "员工姓名",
            "Employee Name",
            1,
            "无法映射到字段"
        );

        System.out.println("Header Name: " + exception.getHeaderName());
        System.out.println("Header Alias: " + exception.getHeaderAlias());
        System.out.println("Column Index: " + exception.getColumnIndex());
        System.out.println("Message: " + exception.getMessage());
        System.out.println("Detailed Message: " + exception.getDetailedMessage());
    }

    @Test
    void debugFieldMappingException() {
        FieldMappingException exception = new FieldMappingException(
            "employeeName",
            "员工姓名",
            3,
            "张三",
            "字段类型不匹配"
        );

        System.out.println("Field Name: " + exception.getFieldName());
        System.out.println("Header Name: " + exception.getHeaderName());
        System.out.println("Row Index: " + exception.getRowIndex());
        System.out.println("Error Value: " + exception.getErrorValue());
        System.out.println("Message: " + exception.getMessage());
        System.out.println("Detailed Message: " + exception.getDetailedMessage());
    }

    @Test
    void debugDynamicDataValidationException() {
        DynamicDataValidationException exception = new DynamicDataValidationException(
            "salary",
            "薪资",
            5,
            "-1000",
            "薪资不能为负数"
        );

        System.out.println("Field Name: " + exception.getFieldName());
        System.out.println("Header Name: " + exception.getHeaderName());
        System.out.println("Row Index: " + exception.getRowIndex());
        System.out.println("Error Value: " + exception.getErrorValue());
        System.out.println("Message: " + exception.getMessage());
        System.out.println("Detailed Message: " + exception.getDetailedMessage());
    }
}