package com.example.excel.exception;

import lombok.Getter;

/**
 * 错误码枚举
 */
@Getter
public enum ErrorCode {

    // 通用错误码 1xxx
    SUCCESS(1000, "操作成功"),
    SYSTEM_ERROR(1001, "系统错误"),
    PARAM_ERROR(1002, "参数错误"),
    REQUEST_ERROR(1003, "请求错误"),
    UNAUTHORIZED(1004, "未授权"),
    FORBIDDEN(1005, "禁止访问"),
    NOT_FOUND(1006, "资源不存在"),

    // Excel 导入错误码 2xxx
    IMPORT_ERROR(2001, "Excel 导入失败"),
    IMPORT_TEMPLATE_ERROR(2002, "导入模板错误"),
    IMPORT_DATA_ERROR(2003, "导入数据错误"),
    IMPORT_VALIDATION_ERROR(2004, "导入数据校验失败"),
    IMPORT_FILE_ERROR(2005, "导入文件错误"),
    IMPORT_SHEET_ERROR(2006, "导入 Sheet 错误"),

    // Excel 导出错误码 3xxx
    EXPORT_ERROR(3001, "Excel 导出失败"),
    EXPORT_TEMPLATE_ERROR(3002, "导出模板错误"),
    EXPORT_DATA_ERROR(3003, "导出数据错误"),
    EXPORT_FILE_ERROR(3004, "导出文件错误"),

    // Excel 文件错误码 4xxx
    FILE_NOT_FOUND(4001, "文件不存在"),
    FILE_READ_ERROR(4002, "文件读取失败"),
    FILE_WRITE_ERROR(4003, "文件写入失败"),
    FILE_FORMAT_ERROR(4004, "文件格式错误"),
    FILE_EMPTY(4005, "文件为空"),

    // 数据错误码 5xxx
    DATA_PARSE_ERROR(5001, "数据解析失败"),
    DATA_CONVERT_ERROR(5002, "数据转换失败"),
    DATA_VALIDATION_ERROR(5003, "数据校验失败"),
    DATA_TYPE_ERROR(5004, "数据类型错误"),
    DATA_NULL_ERROR(5005, "数据为空"),

    // 业务错误码 6xxx
    BUSINESS_ERROR(6001, "业务处理失败"),
    OPERATION_NOT_SUPPORTED(6002, "不支持的操作"),
    STATE_ERROR(6003, "状态错误"),
    DUPLICATE_ERROR(6004, "数据重复");

    private final Integer code;
    private final String message;

    ErrorCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    /**
     * 根据错误码获取枚举
     */
    public static ErrorCode getByCode(Integer code) {
        for (ErrorCode errorCode : values()) {
            if (errorCode.getCode().equals(code)) {
                return errorCode;
            }
        }
        return SYSTEM_ERROR;
    }
}