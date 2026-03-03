package com.example.excel.config;

import com.example.excel.strategy.ValidationLevel;
import lombok.Builder;
import lombok.Data;

/**
 * Excel 导入配置
 */
@Data
@Builder
public class ExcelImportConfig {

    /**
     * Sheet 名称
     */
    private String sheetName;

    /**
     * Sheet 索引（从0开始）
     */
    @Builder.Default
    private int sheetNo = 0;

    /**
     * 表头行数
     */
    @Builder.Default
    private int headRowNumber = 1;

    /**
     * 是否严格校验（遇到错误立即停止）
     */
    @Builder.Default
    private boolean strictValidation = false;

    /**
     * 是否读取所有数据（包括空行）
     */
    @Builder.Default
    private boolean readAll = false;

    /**
     * 读取缓冲区大小
     */
    @Builder.Default
    private int readBufferSize = 8192;

    /**
     * 是否跳过空行
     */
    @Builder.Default
    private boolean skipEmptyRows = true;

    /**
     * 是否严格类型校验
     */
    @Builder.Default
    private boolean strictTypeCheck = false;

    /**
     * 校验级别
     */
    @Builder.Default
    private ValidationLevel validationLevel = ValidationLevel.BASIC;
}