package com.example.excel.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Sheet 数据 DTO（用于多 Sheet 导出请求）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SheetDataDTO {

    /**
     * Sheet 名称
     */
    private String sheetName;

    /**
     * 数据类型（全限定类名）
     */
    private String dataClass;

    /**
     * 数据 JSON 字符串
     */
    private String dataJson;

    /**
     * 数据列表（运行时使用）
     */
    private transient List<?> data;

    /**
     * 数据类型 Class（运行时使用）
     */
    private transient Class<?> dataType;
}