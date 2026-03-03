package com.example.excel.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ErrorCode 错误码枚举测试
 */
@DisplayName("ErrorCode 错误码枚举测试")
public class ErrorCodeTest {

    @Test
    @DisplayName("测试获取错误码和消息")
    public void testGetCodeAndMessage() {
        // 测试 SUCCESS
        assertEquals(1000, ErrorCode.SUCCESS.getCode());
        assertEquals("操作成功", ErrorCode.SUCCESS.getMessage());

        // 测试 IMPORT_ERROR
        assertEquals(2001, ErrorCode.IMPORT_ERROR.getCode());
        assertEquals("Excel 导入失败", ErrorCode.IMPORT_ERROR.getMessage());

        // 测试 EXPORT_ERROR
        assertEquals(3001, ErrorCode.EXPORT_ERROR.getCode());
        assertEquals("Excel 导出失败", ErrorCode.EXPORT_ERROR.getMessage());

        // 测试 FILE_NOT_FOUND
        assertEquals(4001, ErrorCode.FILE_NOT_FOUND.getCode());
        assertEquals("文件不存在", ErrorCode.FILE_NOT_FOUND.getMessage());
    }

    @Test
    @DisplayName("测试通过代码获取枚举")
    public void testGetByCode() {
        // 测试已知错误码
        assertEquals(ErrorCode.SUCCESS, ErrorCode.getByCode(1000));
        assertEquals(ErrorCode.SYSTEM_ERROR, ErrorCode.getByCode(1001));
        assertEquals(ErrorCode.PARAM_ERROR, ErrorCode.getByCode(1002));
        assertEquals(ErrorCode.IMPORT_ERROR, ErrorCode.getByCode(2001));
        assertEquals(ErrorCode.EXPORT_ERROR, ErrorCode.getByCode(3001));
        assertEquals(ErrorCode.FILE_NOT_FOUND, ErrorCode.getByCode(4001));

        // 测试未知错误码，应返回 SYSTEM_ERROR
        assertEquals(ErrorCode.SYSTEM_ERROR, ErrorCode.getByCode(9999));
        assertEquals(ErrorCode.SYSTEM_ERROR, ErrorCode.getByCode(-1));
    }

    @Test
    @DisplayName("测试错误码范围分类")
    public void testErrorCodeRanges() {
        // 通用错误码 1xxx
        assertTrue(ErrorCode.SUCCESS.getCode() >= 1000 && ErrorCode.SUCCESS.getCode() < 2000);
        assertTrue(ErrorCode.SYSTEM_ERROR.getCode() >= 1000 && ErrorCode.SYSTEM_ERROR.getCode() < 2000);
        assertTrue(ErrorCode.PARAM_ERROR.getCode() >= 1000 && ErrorCode.PARAM_ERROR.getCode() < 2000);

        // Excel 导入错误码 2xxx
        assertTrue(ErrorCode.IMPORT_ERROR.getCode() >= 2000 && ErrorCode.IMPORT_ERROR.getCode() < 3000);
        assertTrue(ErrorCode.IMPORT_TEMPLATE_ERROR.getCode() >= 2000 && ErrorCode.IMPORT_TEMPLATE_ERROR.getCode() < 3000);
        assertTrue(ErrorCode.IMPORT_DATA_ERROR.getCode() >= 2000 && ErrorCode.IMPORT_DATA_ERROR.getCode() < 3000);

        // Excel 导出错误码 3xxx
        assertTrue(ErrorCode.EXPORT_ERROR.getCode() >= 3000 && ErrorCode.EXPORT_ERROR.getCode() < 4000);
        assertTrue(ErrorCode.EXPORT_TEMPLATE_ERROR.getCode() >= 3000 && ErrorCode.EXPORT_TEMPLATE_ERROR.getCode() < 4000);

        // Excel 文件错误码 4xxx
        assertTrue(ErrorCode.FILE_NOT_FOUND.getCode() >= 4000 && ErrorCode.FILE_NOT_FOUND.getCode() < 5000);
        assertTrue(ErrorCode.FILE_READ_ERROR.getCode() >= 4000 && ErrorCode.FILE_READ_ERROR.getCode() < 5000);

        // 数据错误码 5xxx
        assertTrue(ErrorCode.DATA_PARSE_ERROR.getCode() >= 5000 && ErrorCode.DATA_PARSE_ERROR.getCode() < 6000);
        assertTrue(ErrorCode.DATA_CONVERT_ERROR.getCode() >= 5000 && ErrorCode.DATA_CONVERT_ERROR.getCode() < 6000);

        // 业务错误码 6xxx
        assertTrue(ErrorCode.BUSINESS_ERROR.getCode() >= 6000 && ErrorCode.BUSINESS_ERROR.getCode() < 7000);
        assertTrue(ErrorCode.OPERATION_NOT_SUPPORTED.getCode() >= 6000 && ErrorCode.OPERATION_NOT_SUPPORTED.getCode() < 7000);
    }

    @Test
    @DisplayName("测试错误码唯一性")
    public void testErrorCodeUniqueness() {
        ErrorCode[] values = ErrorCode.values();

        for (int i = 0; i < values.length; i++) {
            for (int j = i + 1; j < values.length; j++) {
                assertNotEquals(values[i].getCode(), values[j].getCode(),
                        "错误码 " + values[i].getCode() + " 重复");
            }
        }
    }

    @Test
    @DisplayName("测试错误消息不为空")
    public void testErrorCodeMessageNotEmpty() {
        for (ErrorCode errorCode : ErrorCode.values()) {
            assertNotNull(errorCode.getMessage());
            assertFalse(errorCode.getMessage().isEmpty(),
                    errorCode.name() + " 的消息为空");
        }
    }

    @Test
    @DisplayName("测试错误码连续性")
    public void testErrorCodeContinuity() {
        // 检查通用错误码区域（1000-1099）
        boolean found1000 = false;
        boolean found1001 = false;
        boolean found1002 = false;
        boolean found1003 = false;

        for (ErrorCode errorCode : ErrorCode.values()) {
            if (errorCode.getCode() == 1000) found1000 = true;
            if (errorCode.getCode() == 1001) found1001 = true;
            if (errorCode.getCode() == 1002) found1002 = true;
            if (errorCode.getCode() == 1003) found1003 = true;
        }

        assertTrue(found1000, "未找到错误码 1000");
        assertTrue(found1001, "未找到错误码 1001");
        assertTrue(found1002, "未找到错误码 1002");
        assertTrue(found1003, "未找到错误码 1003");
    }

    @Test
    @DisplayName("测试枚举数量")
    public void testEnumCount() {
        // 确保至少有一定数量的错误码定义
        ErrorCode[] values = ErrorCode.values();
        assertTrue(values.length >= 20, "错误码数量应至少为 20 个，当前为: " + values.length);
    }

    @Test
    @DisplayName("测试错误码的可读性")
    public void testErrorCodeReadability() {
        // 验证消息都是中文且有意义
        for (ErrorCode errorCode : ErrorCode.values()) {
            String message = errorCode.getMessage();
            assertNotNull(message);
            assertFalse(message.isEmpty());

            // 验证消息包含中文字符
            assertTrue(message.matches(".*[\u4e00-\u9fa5]+.*"),
                    errorCode.name() + " 的消息不包含中文字符: " + message);
        }
    }

    @Test
    @DisplayName("测试不同类型错误码的区分")
    public void testErrorCodeTypeDifferentiation() {
        // 验证不同类型的错误码在不同的范围内
        for (ErrorCode errorCode : ErrorCode.values()) {
            int code = errorCode.getCode();

            if (code >= 1000 && code < 2000) {
                // 通用错误码
                assertTrue(
                    errorCode == ErrorCode.SUCCESS ||
                    errorCode == ErrorCode.SYSTEM_ERROR ||
                    errorCode == ErrorCode.PARAM_ERROR ||
                    errorCode == ErrorCode.REQUEST_ERROR ||
                    errorCode == ErrorCode.UNAUTHORIZED ||
                    errorCode == ErrorCode.FORBIDDEN ||
                    errorCode == ErrorCode.NOT_FOUND,
                    "错误码 " + code + " 不属于通用错误码"
                );
            } else if (code >= 2000 && code < 3000) {
                // 导入错误码
                assertTrue(
                    errorCode.name().startsWith("IMPORT"),
                    "错误码 " + code + " 不属于导入错误码: " + errorCode.name()
                );
            } else if (code >= 3000 && code < 4000) {
                // 导出错误码
                assertTrue(
                    errorCode.name().startsWith("EXPORT"),
                    "错误码 " + code + " 不属于导出错误码: " + errorCode.name()
                );
            } else if (code >= 4000 && code < 5000) {
                // 文件错误码
                assertTrue(
                    errorCode.name().startsWith("FILE"),
                    "错误码 " + code + " 不属于文件错误码: " + errorCode.name()
                );
            } else if (code >= 5000 && code < 6000) {
                // 数据错误码
                assertTrue(
                    errorCode.name().startsWith("DATA"),
                    "错误码 " + code + " 不属于数据错误码: " + errorCode.name()
                );
            } else if (code >= 6000 && code < 7000) {
                // 业务错误码
                // 不强制前缀，因为业务错误可能有多种情况
            }
        }
    }
}