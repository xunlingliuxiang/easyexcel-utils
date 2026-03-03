package com.example.excel.config;

import lombok.Builder;
import lombok.Data;

/**
 * Excel 导出配置
 */
@Data
@Builder
public class ExcelExportConfig {

    /**
     * 文件名
     */
    private String fileName;

    /**
     * Sheet 名称
     */
    private String sheetName;

    /**
     * 模板路径
     */
    private String templatePath;

    /**
     * 是否使用流式模式
     */
    @Builder.Default
    private boolean streamMode = true;

    /**
     * 批次大小（流式模式下每次写入的记录数）
     */
    @Builder.Default
    private int batchSize = 1000;

    /**
     * 写入缓冲区大小
     */
    @Builder.Default
    private int writeBufferSize = 8192;

    /**
     * 是否包含表头
     */
    @Builder.Default
    private boolean includeHeader = true;

    /**
     * 是否自动列宽
     */
    @Builder.Default
    private boolean autoColumnWidth = true;
}