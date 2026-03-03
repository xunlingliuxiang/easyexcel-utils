package com.example.excel.config;

import com.example.excel.ExcelExporter;
import com.example.excel.ExcelImporter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * ExcelAutoConfiguration 测试类
 *
 * @author ExcelUtils
 * @since 1.0.0
 */
@SpringBootTest
class ExcelAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ExcelAutoConfiguration.class));

    @Test
    void testAutoConfigurationLoadsWhenEnabled() {
        // 测试默认情况下自动配置加载
        contextRunner
                .run(context -> {
                    assertThat(context).hasSingleBean(ExcelProperties.class);
                    assertThat(context).hasSingleBean(ExcelExporter.class);
                    assertThat(context).hasSingleBean(ExcelImporter.class);
                });
    }

    @Test
    void testAutoConfigurationLoadsWhenExplicitlyEnabled() {
        // 测试显式启用时自动配置加载
        contextRunner
                .withPropertyValues("excel.enabled=true")
                .run(context -> {
                    assertThat(context).hasSingleBean(ExcelProperties.class);
                    assertThat(context).hasSingleBean(ExcelExporter.class);
                    assertThat(context).hasSingleBean(ExcelImporter.class);
                });
    }

    @Test
    void testAutoConfigurationNotLoadWhenDisabled() {
        // 测试禁用时自动配置不加载
        contextRunner
                .withPropertyValues("excel.enabled=false")
                .run(context -> {
                    assertThat(context).doesNotHaveBean(ExcelProperties.class);
                    assertThat(context).doesNotHaveBean(ExcelExporter.class);
                    assertThat(context).doesNotHaveBean(ExcelImporter.class);
                });
    }

    @Test
    void testExcelPropertiesWithCustomValues() {
        // 测试自定义配置值
        contextRunner
                .withPropertyValues(
                        "excel.template-path=custom/templates/",
                        "excel.stream-mode=false",
                        "excel.batch-size=500",
                        "excel.write-buffer-size=4096",
                        "excel.read-buffer-size=4096",
                        "excel.auto-column-width=false",
                        "excel.include-header=false",
                        "excel.default-sheet-name=MySheet"
                )
                .run(context -> {
                    ExcelProperties properties = context.getBean(ExcelProperties.class);
                    assertThat(properties.getTemplatePath()).isEqualTo("custom/templates/");
                    assertThat(properties.isStreamMode()).isFalse();
                    assertThat(properties.getBatchSize()).isEqualTo(500);
                    assertThat(properties.getWriteBufferSize()).isEqualTo(4096);
                    assertThat(properties.getReadBufferSize()).isEqualTo(4096);
                    assertThat(properties.isAutoColumnWidth()).isFalse();
                    assertThat(properties.isIncludeHeader()).isFalse();
                    assertThat(properties.getDefaultSheetName()).isEqualTo("MySheet");
                });
    }

    @Test
    void testDefaultExportConfigBeanWhenEnabled() {
        // 测试启用默认导出配置时创建 Bean
        contextRunner
                .withPropertyValues("excel.default-export-config=true")
                .run(context -> {
                    assertThat(context).hasBean("defaultExportConfig");
                    ExcelExportConfig config = context.getBean(ExcelExportConfig.class);
                    assertThat(config.isStreamMode()).isTrue();
                    assertThat(config.getBatchSize()).isEqualTo(1000);
                    assertThat(config.isAutoColumnWidth()).isTrue();
                    assertThat(config.isIncludeHeader()).isTrue();
                    assertThat(config.getSheetName()).isEqualTo("Sheet1");
                });
    }

    @Test
    void testDefaultExportConfigBeanNotCreatedWhenDisabled() {
        // 测试禁用默认导出配置时不创建 Bean
        contextRunner
                .withPropertyValues("excel.default-export-config=false")
                .run(context -> {
                    assertThat(context).doesNotHaveBean("defaultExportConfig");
                });
    }

    @Test
    void testDefaultImportConfigBeanWhenEnabled() {
        // 测试启用默认导入配置时创建 Bean
        contextRunner
                .withPropertyValues("excel.default-import-config=true")
                .run(context -> {
                    assertThat(context).hasBean("defaultImportConfig");
                    ExcelImportConfig config = context.getBean(ExcelImportConfig.class);
                    assertThat(config.getReadBufferSize()).isEqualTo(8192);
                });
    }

    @Test
    void testDefaultImportConfigBeanNotCreatedWhenDisabled() {
        // 测试禁用默认导入配置时不创建 Bean
        contextRunner
                .withPropertyValues("excel.default-import-config=false")
                .run(context -> {
                    assertThat(context).doesNotHaveBean("defaultImportConfig");
                });
    }

    @Test
    void testCustomBeansOverrideAutoConfiguration() {
        // 测试自定义 Bean 覆盖自动配置
        contextRunner
                .withUserConfiguration(CustomBeanConfiguration.class)
                .run(context -> {
                    ExcelExporter exporter = context.getBean(ExcelExporter.class);
                    ExcelImporter importer = context.getBean(ExcelImporter.class);

                    // 验证使用的是自定义 Bean
                    assertThat(exporter.getClass().getSimpleName()).isEqualTo("CustomExcelExporter");
                    assertThat(importer.getClass().getSimpleName()).isEqualTo("CustomExcelImporter");
                });
    }

    @Test
    void testDefaultExportConfigWithCustomProperties() {
        // 测试使用自定义属性的默认导出配置
        contextRunner
                .withPropertyValues(
                        "excel.default-export-config=true",
                        "excel.stream-mode=false",
                        "excel.batch-size=2000",
                        "excel.auto-column-width=false",
                        "excel.include-header=false",
                        "excel.default-sheet-name=CustomSheet"
                )
                .run(context -> {
                    ExcelExportConfig config = context.getBean(ExcelExportConfig.class);
                    assertThat(config.isStreamMode()).isFalse();
                    assertThat(config.getBatchSize()).isEqualTo(2000);
                    assertThat(config.isAutoColumnWidth()).isFalse();
                    assertThat(config.isIncludeHeader()).isFalse();
                    assertThat(config.getSheetName()).isEqualTo("CustomSheet");
                });
    }

    @Test
    void testDefaultImportConfigWithCustomProperties() {
        // 测试使用自定义属性的默认导入配置
        contextRunner
                .withPropertyValues(
                        "excel.default-import-config=true",
                        "excel.read-buffer-size=16384"
                )
                .run(context -> {
                    ExcelImportConfig config = context.getBean(ExcelImportConfig.class);
                    assertThat(config.getReadBufferSize()).isEqualTo(16384);
                });
    }

    /**
     * 自定义 Bean 配置类
     */
    @Configuration
    static class CustomBeanConfiguration {

        @Bean
        public ExcelExporter customExcelExporter() {
            return new CustomExcelExporter();
        }

        @Bean
        public ExcelImporter customExcelImporter() {
            return new CustomExcelImporter();
        }
    }

    /**
     * 自定义 ExcelExporter
     */
    static class CustomExcelExporter extends ExcelExporter {
    }

    /**
     * 自定义 ExcelImporter
     */
    static class CustomExcelImporter extends ExcelImporter {
    }
}