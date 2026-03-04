package com.example.excel;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.metadata.WriteTable;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import com.example.excel.config.ExcelExportConfig;
import com.example.excel.exception.ExcelExportException;
import com.example.excel.model.SheetData;
import com.example.excel.processor.DynamicHeaderProcessor;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * Excel 导出工具类
 */
@Slf4j
public class ExcelExporter {

    /**
     * 简单导出
     *
     * @param data    数据列表
     * @param clazz   数据类型
     * @param config  导出配置
     * @param <T>     数据类型
     * @throws ExcelExportException 导出异常
     */
    public <T> void exportSimple(List<T> data, Class<T> clazz, ExcelExportConfig config) throws ExcelExportException {
        // 参数校验
        if (data == null) {
            throw new IllegalArgumentException("数据列表不能为 null");
        }
        if (config == null) {
            throw new IllegalArgumentException("导出配置不能为 null");
        }
        if (config.getFileName() == null || config.getFileName().trim().isEmpty()) {
            throw new IllegalArgumentException("文件名不能为空");
        }

        try {
            File file = new File(config.getFileName());
            File parentDir = file.getParentFile();

            // 如果父目录不存在，创建父目录
            if (parentDir != null && !parentDir.exists()) {
                boolean created = parentDir.mkdirs();
                if (!created) {
                    log.warn("创建父目录失败: {}", parentDir.getAbsolutePath());
                }
            }

            // 根据流式模式选择导出方式
            if (config.isStreamMode()) {
                exportStream(data, clazz, config);
            } else {
                exportBatch(data, clazz, config);
            }

            log.info("Excel 导出成功: {}", config.getFileName());

        } catch (IOException e) {
            log.error("Excel 导出失败: {}", config.getFileName(), e);
            throw new ExcelExportException(
                    ExcelExportException.ExportType.SIMPLE,
                    "导出失败: " + e.getMessage(),
                    e
            );
        } catch (Exception e) {
            log.error("Excel 导出异常: {}", config.getFileName(), e);
            throw new ExcelExportException(
                    ExcelExportException.ExportType.SIMPLE,
                    "导出异常: " + e.getMessage(),
                    e
            );
        }
    }

    /**
     * 流式导出
     *
     * @param data    数据列表
     * @param clazz   数据类型
     * @param config  导出配置
     * @param <T>     数据类型
     * @throws IOException IO异常
     */
    private <T> void exportStream(List<T> data, Class<T> clazz, ExcelExportConfig config) throws IOException {
        ExcelWriter excelWriter = null;
        try {
            // 创建 ExcelWriter
            var excelWriterBuilder = EasyExcel.write(config.getFileName(), clazz);
            if (config.isAutoColumnWidth()) {
                excelWriterBuilder.registerWriteHandler(new LongestMatchColumnWidthStyleStrategy());
            }
            excelWriter = excelWriterBuilder.build();

            // 创建 WriteSheet
            WriteSheet writeSheet = EasyExcel.writerSheet(
                    config.getSheetName() != null ? config.getSheetName() : "Sheet1"
            ).build();

            // 分批写入数据
            int batchSize = config.getBatchSize() > 0 ? config.getBatchSize() : 1000;
            int totalSize = data.size();

            for (int i = 0; i < totalSize; i += batchSize) {
                int endIndex = Math.min(i + batchSize, totalSize);
                List<T> subList = data.subList(i, endIndex);

                // 如果不包含表头，只在第一次写入时跳过表头
                if (!config.isIncludeHeader() && i == 0) {
                    WriteTable writeTable = EasyExcel.writerTable().needHead(false).build();
                    excelWriter.write(subList, writeSheet, writeTable);
                } else {
                    excelWriter.write(subList, writeSheet);
                }

                log.debug("流式写入进度: {}/{}", endIndex, totalSize);
            }

        } finally {
            if (excelWriter != null) {
                excelWriter.finish();
            }
        }
    }

    /**
     * 批量导出
     *
     * @param data    数据列表
     * @param clazz   数据类型
     * @param config  导出配置
     * @param <T>     数据类型
     */
    private <T> void exportBatch(List<T> data, Class<T> clazz, ExcelExportConfig config) {
        // 构建导出器
        var excelWriterBuilder = EasyExcel.write(config.getFileName(), clazz);
        if (config.isAutoColumnWidth()) {
            excelWriterBuilder.registerWriteHandler(new LongestMatchColumnWidthStyleStrategy());
        }

        // 如果不包含表头
        if (!config.isIncludeHeader()) {
            excelWriterBuilder
                    .sheet(config.getSheetName() != null ? config.getSheetName() : "Sheet1")
                    .needHead(false)
                    .doWrite(data);
        } else {
            excelWriterBuilder
                    .sheet(config.getSheetName() != null ? config.getSheetName() : "Sheet1")
                    .doWrite(data);
        }
    }

    /**
     * 基于模板导出
     *
     * @param templatePath 模板文件路径
     * @param data         数据列表
     * @param clazz        数据类型
     * @param config       导出配置
     * @param <T>          数据类型
     * @throws ExcelExportException 导出异常
     */
    public <T> void exportTemplate(String templatePath, List<T> data, Class<T> clazz, ExcelExportConfig config)
            throws ExcelExportException {
        // 参数校验
        if (templatePath == null || templatePath.trim().isEmpty()) {
            throw new IllegalArgumentException("模板路径不能为空");
        }
        if (data == null) {
            throw new IllegalArgumentException("数据列表不能为 null");
        }
        if (config == null) {
            throw new IllegalArgumentException("导出配置不能为 null");
        }
        if (config.getFileName() == null || config.getFileName().trim().isEmpty()) {
            throw new IllegalArgumentException("文件名不能为空");
        }

        // 检查模板文件是否存在
        File templateFile = new File(templatePath);
        if (!templateFile.exists()) {
            throw new ExcelExportException(
                    ExcelExportException.ExportType.TEMPLATE,
                    "模板文件不存在: " + templatePath
            );
        }

        File outputFile = new File(config.getFileName());
        File parentDir = outputFile.getParentFile();

        // 如果父目录不存在，创建父目录
        if (parentDir != null && !parentDir.exists()) {
            boolean created = parentDir.mkdirs();
            if (!created) {
                log.warn("创建父目录失败: {}", parentDir.getAbsolutePath());
            }
        }

        // 基于模板导出
        ExcelWriter excelWriter = null;
        try {
            var excelWriterBuilder = EasyExcel.write(outputFile, clazz)
                    .withTemplate(templateFile);
            excelWriter = excelWriterBuilder.build();

            // 设置 Sheet
            WriteSheet writeSheet;
            if (config.getSheetName() != null && !config.getSheetName().trim().isEmpty()) {
                writeSheet = EasyExcel.writerSheet(config.getSheetName()).build();
            } else {
                writeSheet = EasyExcel.writerSheet().build();
            }

            // 写入数据
            excelWriter.write(data, writeSheet);

            log.info("基于模板导出成功: {} (模板: {})", config.getFileName(), templatePath);

        } catch (Exception e) {
            log.error("基于模板导出失败: {} (模板: {})", config.getFileName(), templatePath, e);
            throw new ExcelExportException(
                    ExcelExportException.ExportType.TEMPLATE,
                    "基于模板导出失败: " + e.getMessage(),
                    e
            );
        } finally {
            if (excelWriter != null) {
                excelWriter.finish();
            }
        }
    }

    /**
     * 多 Sheet 导出
     *
     * @param sheetDataList Sheet 数据列表
     * @param config        导出配置
     * @throws ExcelExportException 导出异常
     */
    public void exportMultiSheet(List<SheetData<?>> sheetDataList, ExcelExportConfig config)
            throws ExcelExportException {
        // 参数校验
        if (sheetDataList == null || sheetDataList.isEmpty()) {
            throw new IllegalArgumentException("Sheet 数据列表不能为 null 或空");
        }
        if (config == null) {
            throw new IllegalArgumentException("导出配置不能为 null");
        }
        if (config.getFileName() == null || config.getFileName().trim().isEmpty()) {
            throw new IllegalArgumentException("文件名不能为空");
        }

        // 校验每个 Sheet 数据
        for (int i = 0; i < sheetDataList.size(); i++) {
            SheetData<?> sheetData = sheetDataList.get(i);
            if (sheetData == null) {
                throw new IllegalArgumentException("Sheet 数据不能为 null，索引: " + i);
            }
            if (sheetData.getSheetName() == null || sheetData.getSheetName().trim().isEmpty()) {
                throw new IllegalArgumentException("Sheet 名称不能为空，索引: " + i);
            }
            if (sheetData.getData() == null) {
                throw new IllegalArgumentException("Sheet 数据列表不能为 null，Sheet 名称: " + sheetData.getSheetName());
            }
            if (sheetData.getDataType() == null) {
                throw new IllegalArgumentException("Sheet 数据类型不能为 null，Sheet 名称: " + sheetData.getSheetName());
            }
        }

        try {
            File file = new File(config.getFileName());
            File parentDir = file.getParentFile();

            // 如果父目录不存在，创建父目录
            if (parentDir != null && !parentDir.exists()) {
                boolean created = parentDir.mkdirs();
                if (!created) {
                    log.warn("创建父目录失败: {}", parentDir.getAbsolutePath());
                }
            }

            // 创建 ExcelWriter
            ExcelWriter excelWriter = null;
            try {
                // 构建导出器
                var excelWriterBuilder = EasyExcel.write(config.getFileName());
                if (config.isAutoColumnWidth()) {
                    excelWriterBuilder.registerWriteHandler(new LongestMatchColumnWidthStyleStrategy());
                }
                excelWriter = excelWriterBuilder.build();

                // 逐个写入 Sheet
                int sheetNo = 0;
                for (SheetData<?> sheetData : sheetDataList) {
                    // 创建 WriteSheet
                    WriteSheet writeSheet = EasyExcel.writerSheet(sheetNo, sheetData.getSheetName())
                            .head(sheetData.getDataType())
                            .build();

                    // 写入数据
                    if (!config.isIncludeHeader()) {
                        WriteTable writeTable = EasyExcel.writerTable().needHead(false).build();
                        excelWriter.write(sheetData.getData(), writeSheet, writeTable);
                    } else {
                        excelWriter.write(sheetData.getData(), writeSheet);
                    }

                    log.debug("写入 Sheet: {}, 数据量: {}", sheetData.getSheetName(), sheetData.getData().size());
                    sheetNo++;
                }

                log.info("多 Sheet 导出成功: {}, Sheet 数量: {}", config.getFileName(), sheetDataList.size());

            } finally {
                if (excelWriter != null) {
                    excelWriter.finish();
                }
            }

        } catch (Exception e) {
            log.error("多 Sheet 导出异常: {}", config.getFileName(), e);
            throw new ExcelExportException(
                    ExcelExportException.ExportType.MULTI_SHEET,
                    "导出异常: " + e.getMessage(),
                    e
            );
        }
    }

    /**
     * 动态表头导出
     * <p>
     * 支持使用 @DynamicHeaderMapping 注解标记的动态列导出。
     * 可以生成二级表头结构：第一级表头是固定列，第二级表头是动态列。
     * </p>
     *
     * @param data   数据列表
     * @param clazz  数据类型
     * @param config 导出配置
     * @param <T>    数据类型
     * @throws ExcelExportException 导出异常
     */
    public <T> void exportWithDynamicHeaders(List<T> data, Class<T> clazz, ExcelExportConfig config)
            throws ExcelExportException {
        // 参数校验
        if (data == null) {
            throw new IllegalArgumentException("数据列表不能为 null");
        }
        if (config == null) {
            throw new IllegalArgumentException("导出配置不能为 null");
        }
        if (config.getFileName() == null || config.getFileName().trim().isEmpty()) {
            throw new IllegalArgumentException("文件名不能为空");
        }

        try {
            File file = new File(config.getFileName());
            File parentDir = file.getParentFile();

            // 如果父目录不存在，创建父目录
            if (parentDir != null && !parentDir.exists()) {
                boolean created = parentDir.mkdirs();
                if (!created) {
                    log.warn("创建父目录失败: {}", parentDir.getAbsolutePath());
                }
            }

            // 构建表头
            List<List<String>> headers = DynamicHeaderProcessor.buildFixedHeaders(clazz);

            // 添加动态列表头
            // 获取第一个元素以确定动态列结构
            if (!data.isEmpty()) {
                T firstElement = data.get(0);
                java.util.List<java.lang.reflect.Field> fields = DynamicHeaderProcessor.getAllFields(clazz);
                for (java.lang.reflect.Field field : fields) {
                    if (field.isAnnotationPresent(com.example.excel.annotation.DynamicHeaderMapping.class)) {
                        try {
                            field.setAccessible(true);
                            Object listValue = field.get(firstElement);
                            if (listValue instanceof List) {
                                List<?> items = (List<?>) listValue;
                                List<List<String>> dynamicHeaders = DynamicHeaderProcessor.buildDynamicHeaders(items, field);
                                headers.addAll(dynamicHeaders);
                            }
                        } catch (IllegalAccessException e) {
                            log.error("访问动态列字段失败: {}", field.getName(), e);
                        }
                        break; // 只处理第一个动态列字段
                    }
                }
            }

            // 扁平化数据
            List<List<Object>> flatData = DynamicHeaderProcessor.flattenData(data, clazz);

            // 创建 ExcelWriter
            ExcelWriter excelWriter = null;
            try {
                var excelWriterBuilder = EasyExcel.write(config.getFileName());
                if (config.isAutoColumnWidth()) {
                    excelWriterBuilder.registerWriteHandler(new LongestMatchColumnWidthStyleStrategy());
                }
                excelWriter = excelWriterBuilder.build();

                // 创建 WriteSheet
                WriteSheet writeSheet = EasyExcel.writerSheet(
                        config.getSheetName() != null ? config.getSheetName() : "Sheet1"
                ).build();

                // 写入表头和数据
                if (config.isIncludeHeader() && !headers.isEmpty()) {
                    excelWriter.write(headers, writeSheet);
                }
                if (!flatData.isEmpty()) {
                    excelWriter.write(flatData, writeSheet);
                }

                log.info("动态表头导出成功: {}, 数据量: {}", config.getFileName(), data.size());

            } finally {
                if (excelWriter != null) {
                    excelWriter.finish();
                }
            }

        } catch (Exception e) {
            log.error("动态表头导出失败: {}", config.getFileName(), e);
            throw new ExcelExportException(
                    ExcelExportException.ExportType.SIMPLE,
                    "动态表头导出失败: " + e.getMessage(),
                    e
            );
        }
    }
}