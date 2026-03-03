package com.example.excel.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * Excel 导出请求模型
 */
@Data
@Schema(description = "Excel 导出请求")
public class ExcelExportRequest {

    @Schema(description = "导出的文件名（不包含扩展名）", required = true, example = "用户列表")
    private String fileName;

    @Schema(description = "Sheet 名称", example = "用户数据")
    private String sheetName;

    @Schema(description = "数据类型（全限定类名）", required = true, example = "com.example.excel.model.UserVO")
    private String dataClass;

    @Schema(description = "导出数据（JSON 字符串）", required = true)
    private String data;

    @Schema(description = "是否包含表头", example = "true")
    private Boolean includeHeader = true;

    @Schema(description = "是否自动调整列宽", example = "true")
    private Boolean autoColumnWidth = true;

    @Schema(description = "是否流式模式（大数据量时使用）", example = "false")
    private Boolean streamMode = false;

    @Schema(description = "批量大小（流式模式时有效）", example = "1000")
    private Integer batchSize = 1000;

    @Schema(description = "模板路径（基于模板导出时使用）", example = "/templates/user_template.xlsx")
    private String templatePath;

    @Schema(description = "是否多 Sheet 导出", example = "false")
    private Boolean multiSheet = false;

    @Schema(description = "多 Sheet 数据（JSON 字符串）", example = "[{\"sheetName\":\"用户\",\"dataClass\":\"com.example.excel.model.UserVO\",\"data\":\"[...]\"}]")
    private String sheetDataList;
}