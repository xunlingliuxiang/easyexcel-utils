package com.example.excel.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 动态表头导入请求模型
 */
@Data
@Schema(description = "动态表头导入请求")
public class DynamicHeaderImportRequest {

    @Schema(description = "数据类型（全限定类名）", required = true, example = "com.example.excel.model.ProductSalesVO")
    private String dataClass;

    @Schema(description = "Sheet 名称（可选，默认读取第一个 Sheet）", example = "销售数据")
    private String sheetName;

    @Schema(description = "Sheet 索引（可选，默认为 0）", example = "0")
    private Integer sheetNo = 0;

    @Schema(description = "表头行数（二级表头时设置为2）", example = "2")
    private Integer headRowNumber = 2;

    @Schema(description = "是否跳过空行", example = "true")
    private Boolean skipEmptyRows = true;

    @Schema(description = "是否严格类型校验", example = "false")
    private Boolean strictTypeCheck = false;

    @Schema(description = "是否严格校验模式", example = "false")
    private Boolean strictValidation = false;
}