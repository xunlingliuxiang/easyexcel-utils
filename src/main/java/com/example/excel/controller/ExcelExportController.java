package com.example.excel.controller;

import com.alibaba.excel.EasyExcel;
import com.example.excel.ExcelExporter;
import com.example.excel.config.ExcelExportConfig;
import com.example.excel.exception.ExcelExportException;
import com.example.excel.model.DynamicHeaderExportRequest;
import com.example.excel.model.ExcelExportRequest;
import com.example.excel.model.SheetDataDTO;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Excel 导出控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/excel/export")
@RequiredArgsConstructor
@Tag(name = "Excel 导出", description = "Excel 导出相关接口")
public class ExcelExportController {

    private final ExcelExporter excelExporter;
    private final ObjectMapper objectMapper;

    /**
     * 简单导出
     *
     * @param request  导出请求
     * @param response HTTP 响应
     */
    @PostMapping("/simple")
    @Operation(summary = "简单导出", description = "将数据导出为 Excel 文件")
    public void exportSimple(
            @Parameter(description = "导出请求") @RequestBody ExcelExportRequest request,
            HttpServletResponse response) throws IOException {

        log.info("收到简单导出请求，文件名: {}, 数据类型: {}", request.getFileName(), request.getDataClass());

        try {
            // 解析数据类型
            Class<?> dataClass = Class.forName(request.getDataClass());

            // 解析数据
            List<?> data = objectMapper.readValue(request.getData(), new TypeReference<List<?>>() {
            });

            // 设置响应头
            setResponseHeaders(response, request.getFileName());

            // 写入响应流
            try (OutputStream outputStream = response.getOutputStream()) {
                EasyExcel.write(outputStream, dataClass)
                        .registerWriteHandler(new com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy())
                        .sheet(request.getSheetName() != null ? request.getSheetName() : "Sheet1")
                        .doWrite(data);
            }

            log.info("简单导出成功，文件名: {}, 数据量: {}", request.getFileName(), data.size());

        } catch (ClassNotFoundException e) {
            log.error("数据类型不存在: {}", request.getDataClass(), e);
            throw new IllegalArgumentException("数据类型不存在: " + request.getDataClass());
        } catch (IOException e) {
            log.error("导出失败", e);
            throw new ExcelExportException(
                    ExcelExportException.ExportType.SIMPLE,
                    "导出失败: " + e.getMessage(),
                    e
            );
        }
    }

    /**
     * 基于模板导出
     *
     * @param request  导出请求
     * @param response HTTP 响应
     */
    @PostMapping("/template")
    @Operation(summary = "基于模板导出", description = "使用模板文件导出数据")
    public void exportTemplate(
            @Parameter(description = "导出请求") @RequestBody ExcelExportRequest request,
            HttpServletResponse response) throws IOException {

        log.info("收到模板导出请求，文件名: {}, 模板路径: {}", request.getFileName(), request.getTemplatePath());

        try {
            // 解析数据类型
            Class<?> dataClass = Class.forName(request.getDataClass());

            // 解析数据
            List<?> data = objectMapper.readValue(request.getData(), new TypeReference<List<?>>() {
            });

            // 设置响应头
            setResponseHeaders(response, request.getFileName());

            // 临时文件路径
            String tempFilePath = System.getProperty("java.io.tmpdir") + "/temp_export_" + System.currentTimeMillis() + ".xlsx";
            ExcelExportConfig exportConfig = ExcelExportConfig.builder()
                    .fileName(tempFilePath)
                    .sheetName(request.getSheetName())
                    .build();

            // 执行导出（使用反射）
            exportWithTemplate(request.getTemplatePath(), data, dataClass, exportConfig);

            // 读取临时文件并写入响应
            try (OutputStream outputStream = response.getOutputStream()) {
                java.nio.file.Files.copy(
                        java.nio.file.Paths.get(tempFilePath),
                        outputStream
                );
            }

            // 删除临时文件
            java.nio.file.Files.deleteIfExists(java.nio.file.Paths.get(tempFilePath));

            log.info("模板导出成功，文件名: {}, 数据量: {}", request.getFileName(), data.size());

        } catch (ClassNotFoundException e) {
            log.error("数据类型不存在: {}", request.getDataClass(), e);
            throw new IllegalArgumentException("数据类型不存在: " + request.getDataClass());
        } catch (Exception e) {
            log.error("导出失败", e);
            throw new ExcelExportException(
                    ExcelExportException.ExportType.TEMPLATE,
                    "导出失败: " + e.getMessage(),
                    e
            );
        }
    }

    /**
     * 多 Sheet 导出
     *
     * @param request  导出请求
     * @param response HTTP 响应
     */
    @PostMapping("/multi-sheet")
    @Operation(summary = "多 Sheet 导出", description = "将多个 Sheet 的数据导出为一个 Excel 文件")
    public void exportMultiSheet(
            @Parameter(description = "导出请求") @RequestBody ExcelExportRequest request,
            HttpServletResponse response) throws IOException {

        log.info("收到多 Sheet 导出请求，文件名: {}", request.getFileName());

        try {
            // 解析 Sheet 数据列表
            List<SheetDataDTO> sheetDataList = objectMapper.readValue(
                    request.getSheetDataList(),
                    new TypeReference<List<SheetDataDTO>>() {
                    }
            );

            // 校验并转换每个 Sheet 数据
            for (SheetDataDTO sheetData : sheetDataList) {
                Class<?> dataClass = Class.forName(sheetData.getDataClass());
                sheetData.setDataType(dataClass);
                // 解析数据
                List<?> data = objectMapper.readValue(
                        sheetData.getDataJson(),
                        new TypeReference<List<?>>() {
                        }
                );
                sheetData.setData(data);
            }

            // 设置响应头
            setResponseHeaders(response, request.getFileName());

            // 写入响应流
            try (OutputStream outputStream = response.getOutputStream()) {
                com.alibaba.excel.ExcelWriter excelWriter = EasyExcel.write(outputStream).build();

                for (int i = 0; i < sheetDataList.size(); i++) {
                    SheetDataDTO sheetData = sheetDataList.get(i);
                    com.alibaba.excel.write.metadata.WriteSheet writeSheet =
                            EasyExcel.writerSheet(i, sheetData.getSheetName())
                                    .head(sheetData.getDataType())
                                    .build();
                    excelWriter.write(sheetData.getData(), writeSheet);
                }

                excelWriter.finish();
            }

            log.info("多 Sheet 导出成功，文件名: {}, Sheet 数量: {}", request.getFileName(), sheetDataList.size());

        } catch (ClassNotFoundException e) {
            log.error("数据类型不存在", e);
            throw new IllegalArgumentException("数据类型不存在: " + e.getMessage());
        } catch (IOException e) {
            log.error("导出失败", e);
            throw new ExcelExportException(
                    ExcelExportException.ExportType.MULTI_SHEET,
                    "导出失败: " + e.getMessage(),
                    e
            );
        }
    }

    /**
     * 设置响应头
     *
     * @param response HTTP 响应
     * @param fileName 文件名
     */
    private void setResponseHeaders(HttpServletResponse response, String fileName) {
        response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        // 设置文件名编码
        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8)
                .replaceAll("\\+", "%20");

        response.setHeader(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename*=UTF-8''" + encodedFileName + ".xlsx");
    }

    /**
     * 基于模板导出（辅助方法）
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private void exportWithTemplate(String templatePath, List<?> data, Class<?> clazz, ExcelExportConfig config)
            throws ExcelExportException {
        excelExporter.exportTemplate(templatePath, (List) data, clazz, config);
    }

    /**
     * 动态表头导出
     *
     * @param request  导出请求
     * @param response HTTP 响应
     */
    @PostMapping("/dynamic-headers")
    @Operation(summary = "动态表头导出", description = "使用动态表头注解导出数据，支持二级表头结构")
    public void exportWithDynamicHeaders(
            @Parameter(description = "动态表头导出请求") @RequestBody DynamicHeaderExportRequest request,
            HttpServletResponse response) throws IOException {

        log.info("收到动态表头导出请求，文件名: {}, 数据类型: {}", request.getFileName(), request.getDataClass());

        try {
            // 解析数据类型
            Class<?> dataClass = Class.forName(request.getDataClass());

            // 解析数据
            List<?> data = objectMapper.readValue(request.getData(), new TypeReference<List<?>>() {
            });

            // 临时文件路径
            String tempFilePath = System.getProperty("java.io.tmpdir") + "/temp_dynamic_export_" + System.currentTimeMillis() + ".xlsx";
            ExcelExportConfig exportConfig = ExcelExportConfig.builder()
                    .fileName(tempFilePath)
                    .sheetName(request.getSheetName())
                    .includeHeader(request.getIncludeHeader() != null ? request.getIncludeHeader() : true)
                    .autoColumnWidth(request.getAutoColumnWidth() != null ? request.getAutoColumnWidth() : true)
                    .build();

            // 执行动态表头导出（使用反射）
            exportDynamicHeaders(data, dataClass, exportConfig);

            // 设置响应头
            setResponseHeaders(response, request.getFileName());

            // 读取临时文件并写入响应
            try (OutputStream outputStream = response.getOutputStream()) {
                java.nio.file.Files.copy(
                        java.nio.file.Paths.get(tempFilePath),
                        outputStream
                );
            }

            // 删除临时文件
            java.nio.file.Files.deleteIfExists(java.nio.file.Paths.get(tempFilePath));

            log.info("动态表头导出成功，文件名: {}, 数据量: {}", request.getFileName(), data.size());

        } catch (ClassNotFoundException e) {
            log.error("数据类型不存在: {}", request.getDataClass(), e);
            throw new IllegalArgumentException("数据类型不存在: " + request.getDataClass());
        } catch (Exception e) {
            log.error("动态表头导出失败", e);
            throw new ExcelExportException(
                    ExcelExportException.ExportType.SIMPLE,
                    "动态表头导出失败: " + e.getMessage(),
                    e
            );
        }
    }

    /**
     * 动态表头导出（辅助方法）
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private void exportDynamicHeaders(List<?> data, Class<?> clazz, ExcelExportConfig config)
            throws ExcelExportException {
        excelExporter.exportWithDynamicHeaders((List) data, clazz, config);
    }
}