package com.example.excel.config;

import com.alibaba.excel.support.ExcelTypeEnum;
import com.example.excel.ExcelExporter;
import com.example.excel.ExcelImporter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * Excel 工具类自动配置
 *
 * @author ExcelUtils
 * @since 1.0.0
 */
@Slf4j
@AutoConfiguration
@EnableConfigurationProperties(ExcelProperties.class)
@ConditionalOnProperty(
        prefix = "excel",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class ExcelAutoConfiguration {

    /**
     * 创建 ExcelExporter Bean
     *
     * @param properties 配置属性
     * @return ExcelExporter
     */
    @Bean
    @ConditionalOnMissingBean
    public ExcelExporter excelExporter(ExcelProperties properties) {
        log.info("初始化 ExcelExporter");
        return new ExcelExporter();
    }

    /**
     * 创建 ExcelImporter Bean
     *
     * @param properties 配置属性
     * @return ExcelImporter
     */
    @Bean
    @ConditionalOnMissingBean
    public ExcelImporter excelImporter(ExcelProperties properties) {
        log.info("初始化 ExcelImporter");
        return new ExcelImporter();
    }

    /**
     * 创建默认导出配置 Bean
     *
     * @param properties 配置属性
     * @return ExcelExportConfig
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(
            prefix = "excel",
            name = "default-export-config",
            havingValue = "true",
            matchIfMissing = false
    )
    public ExcelExportConfig defaultExportConfig(ExcelProperties properties) {
        log.info("初始化默认导出配置");
        return ExcelExportConfig.builder()
                .sheetName(properties.getDefaultSheetName())
                .streamMode(properties.isStreamMode())
                .batchSize(properties.getBatchSize())
                .writeBufferSize(properties.getWriteBufferSize())
                .autoColumnWidth(properties.isAutoColumnWidth())
                .includeHeader(properties.isIncludeHeader())
                .build();
    }

    /**
     * 创建默认导入配置 Bean
     *
     * @param properties 配置属性
     * @return ExcelImportConfig
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(
            prefix = "excel",
            name = "default-import-config",
            havingValue = "true",
            matchIfMissing = false
    )
    public ExcelImportConfig defaultImportConfig(ExcelProperties properties) {
        log.info("初始化默认导入配置");
        return ExcelImportConfig.builder()
                .readBufferSize(properties.getReadBufferSize())
                .build();
    }
}