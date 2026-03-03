package com.example.excel.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Excel 配置属性类
 * 用于读取 application.yml 中的 excel 配置
 *
 * @author ExcelUtils
 * @since 1.0.0
 */
@Data
@ConfigurationProperties(prefix = "excel")
public class ExcelProperties {

    /**
     * 模板文件路径
     */
    private String templatePath = "classpath:templates/";

    /**
     * 是否启用流式模式
     */
    private boolean streamMode = true;

    /**
     * 批量大小
     */
    private int batchSize = 1000;

    /**
     * 写入缓冲区大小（字节）
     */
    private int writeBufferSize = 8192;

    /**
     * 读取缓冲区大小（字节）
     */
    private int readBufferSize = 8192;

    /**
     * 是否启用自动列宽
     */
    private boolean autoColumnWidth = true;

    /**
     * 是否包含表头
     */
    private boolean includeHeader = true;

    /**
     * 默认 Sheet 名称
     */
    private String defaultSheetName = "Sheet1";
}