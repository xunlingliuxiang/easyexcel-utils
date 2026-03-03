package com.example.excel.config;

import lombok.Builder;
import lombok.Data;

/**
 * Excel 导入配置
 */
@Data
@Builder
public class ExcelImportConfig {

    /**
     * Sheet 索引（从0开始）
     */
    @Builder.Default
    private int sheetIndex = 0;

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
}