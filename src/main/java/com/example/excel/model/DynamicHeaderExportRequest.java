package com.example.excel.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 动态表头导出请求模型
 */
@Data
@Schema(description = "动态表头导出请求")
public class DynamicHeaderExportRequest {

    @Schema(description = "导出的文件名（不包含扩展名）", required = true, example = "产品销售报表")
    private String fileName;

    @Schema(description = "Sheet 名称", example = "销售数据")
    private String sheetName;

    @Schema(description = "数据类型（全限定类名）", required = true, example = "com.example.excel.model.ProductSalesVO")
    private String dataClass;

    @Schema(description = "导出数据（JSON 字符串）", required = true)
    private String data;

    @Schema(description = "是否包含表头", example = "true")
    private Boolean includeHeader = true;

    @Schema(description = "是否自动调整列宽", example = "true")
    private Boolean autoColumnWidth = true;
}