package com.example.excel.controller;

import com.alibaba.excel.EasyExcel;
import com.example.excel.ExcelImportListener;
import com.example.excel.ExcelImporter;
import com.example.excel.config.ExcelImportConfig;
import com.example.excel.exception.ExcelImportException;
import com.example.excel.model.DynamicHeaderImportRequest;
import com.example.excel.model.ExcelImportRequest;
import com.example.excel.model.ExcelImportResult;
import com.example.excel.strategy.ValidationLevel;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/**
 * Excel 导入控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/excel/import")
@RequiredArgsConstructor
@Tag(name = "Excel 导入", description = "Excel 导入相关接口")
public class ExcelImportController {

    private final ExcelImporter excelImporter;

    /**
     * 简单导入
     *
     * @param file        Excel 文件
     * @param dataClass   数据类型
     * @param sheetName   Sheet 名称（可选）
     * @param sheetNo     Sheet 索引（可选）
     * @param headRowNumber 表头行号
     * @param skipEmptyRows 是否跳过空行
     * @param strictTypeCheck 是否严格类型校验
     * @param validationStrategy 校验策略
     * @return 导入结果
     */
    @PostMapping(value = "/simple", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "简单导入", description = "上传 Excel 文件并解析数据")
    public ResponseEntity<ExcelImportResult<?>> importSimple(
            @Parameter(description = "Excel 文件") @RequestParam("file") MultipartFile file,
            @Parameter(description = "数据类型（全限定类名）") @RequestParam("dataClass") String dataClass,
            @Parameter(description = "Sheet 名称（可选）") @RequestParam(value = "sheetName", required = false) String sheetName,
            @Parameter(description = "Sheet 索引（可选）") @RequestParam(value = "sheetNo", required = false, defaultValue = "0") Integer sheetNo,
            @Parameter(description = "表头行号") @RequestParam(value = "headRowNumber", required = false, defaultValue = "0") Integer headRowNumber,
            @Parameter(description = "是否跳过空行") @RequestParam(value = "skipEmptyRows", required = false, defaultValue = "true") Boolean skipEmptyRows,
            @Parameter(description = "是否严格类型校验") @RequestParam(value = "strictTypeCheck", required = false, defaultValue = "false") Boolean strictTypeCheck,
            @Parameter(description = "校验策略") @RequestParam(value = "validationStrategy", required = false, defaultValue = "BASIC") String validationStrategy
    ) {

        log.info("收到简单导入请求，文件名: {}, 数据类型: {}", file.getOriginalFilename(), dataClass);

        try {
            // 解析数据类型
            Class<?> clazz = Class.forName(dataClass);

            // 解析校验级别
            ValidationLevel validationLevel = ValidationLevel.valueOf(validationStrategy.toUpperCase());

            // 构建导入配置
            ExcelImportConfig config = ExcelImportConfig.builder()
                    .sheetName(sheetName)
                    .sheetNo(sheetNo != null ? sheetNo : 0)
                    .headRowNumber(headRowNumber != null ? headRowNumber : 0)
                    .skipEmptyRows(skipEmptyRows != null ? skipEmptyRows : true)
                    .strictTypeCheck(strictTypeCheck != null ? strictTypeCheck : false)
                    .validationLevel(validationLevel)
                    .build();

            // 读取文件
            try (InputStream inputStream = file.getInputStream()) {
                // 创建监听器
                ExcelImportListener<?> listener = new ExcelImportListener<>(config);

                // 读取 Excel
                if (sheetName != null && !sheetName.trim().isEmpty()) {
                    EasyExcel.read(inputStream, clazz, listener)
                            .sheet(sheetName)
                            .headRowNumber(config.getHeadRowNumber())
                            .doRead();
                } else {
                    EasyExcel.read(inputStream, clazz, listener)
                            .sheet(config.getSheetNo())
                            .headRowNumber(config.getHeadRowNumber())
                            .doRead();
                }

                // 获取结果
                ExcelImportResult<?> result = listener.getImportResult();

                log.info("导入成功，文件名: {}, 总数: {}, 成功: {}, 失败: {}",
                        file.getOriginalFilename(),
                        result.getTotalCount(),
                        result.getSuccessCount(),
                        result.getErrorCount());

                return ResponseEntity.ok(result);
            }

        } catch (ClassNotFoundException e) {
            log.error("数据类型不存在: {}", dataClass, e);
            throw new IllegalArgumentException("数据类型不存在: " + dataClass);
        } catch (IOException e) {
            log.error("导入失败", e);
            throw new ExcelImportException(
                    ExcelImportException.ImportType.SIMPLE,
                    "导入失败: " + e.getMessage(),
                    e
            );
        } catch (IllegalArgumentException e) {
            log.error("校验策略不存在: {}", validationStrategy, e);
            throw new IllegalArgumentException("校验策略不存在: " + validationStrategy);
        }
    }

    /**
     * 批量导入（支持多文件）
     *
     * @param files       Excel 文件列表
     * @param dataClass   数据类型
     * @param sheetName   Sheet 名称（可选）
     * @param sheetNo     Sheet 索引（可选）
     * @param headRowNumber 表头行号
     * @param skipEmptyRows 是否跳过空行
     * @param strictTypeCheck 是否严格类型校验
     * @param validationStrategy 校验策略
     * @return 导入结果列表
     */
    @PostMapping(value = "/batch", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "批量导入", description = "上传多个 Excel 文件并解析数据")
    public ResponseEntity<List<ExcelImportResult<?>>> importBatch(
            @Parameter(description = "Excel 文件列表") @RequestParam("files") MultipartFile[] files,
            @Parameter(description = "数据类型（全限定类名）") @RequestParam("dataClass") String dataClass,
            @Parameter(description = "Sheet 名称（可选）") @RequestParam(value = "sheetName", required = false) String sheetName,
            @Parameter(description = "Sheet 索引（可选）") @RequestParam(value = "sheetNo", required = false, defaultValue = "0") Integer sheetNo,
            @Parameter(description = "表头行号") @RequestParam(value = "headRowNumber", required = false, defaultValue = "0") Integer headRowNumber,
            @Parameter(description = "是否跳过空行") @RequestParam(value = "skipEmptyRows", required = false, defaultValue = "true") Boolean skipEmptyRows,
            @Parameter(description = "是否严格类型校验") @RequestParam(value = "strictTypeCheck", required = false, defaultValue = "false") Boolean strictTypeCheck,
            @Parameter(description = "校验策略") @RequestParam(value = "validationStrategy", required = false, defaultValue = "BASIC") String validationStrategy
    ) {

        log.info("收到批量导入请求，文件数量: {}, 数据类型: {}", files.length, dataClass);

        try {
            // 解析数据类型
            Class<?> clazz = Class.forName(dataClass);

            // 解析校验级别
            ValidationLevel validationLevel = ValidationLevel.valueOf(validationStrategy.toUpperCase());

            // 构建导入配置
            ExcelImportConfig config = ExcelImportConfig.builder()
                    .sheetName(sheetName)
                    .sheetNo(sheetNo != null ? sheetNo : 0)
                    .headRowNumber(headRowNumber != null ? headRowNumber : 0)
                    .skipEmptyRows(skipEmptyRows != null ? skipEmptyRows : true)
                    .strictTypeCheck(strictTypeCheck != null ? strictTypeCheck : false)
                    .validationLevel(validationLevel)
                    .build();

            List<ExcelImportResult<?>> results = new java.util.ArrayList<>();

            // 逐个处理文件
            for (MultipartFile file : files) {
                try (InputStream inputStream = file.getInputStream()) {
                    // 创建监听器
                    ExcelImportListener<?> listener = new ExcelImportListener<>(config);

                    // 读取 Excel
                    if (sheetName != null && !sheetName.trim().isEmpty()) {
                        EasyExcel.read(inputStream, clazz, listener)
                                .sheet(sheetName)
                                .headRowNumber(config.getHeadRowNumber())
                                .doRead();
                    } else {
                        EasyExcel.read(inputStream, clazz, listener)
                                .sheet(config.getSheetNo())
                                .headRowNumber(config.getHeadRowNumber())
                                .doRead();
                    }

                    // 获取结果
                    ExcelImportResult<?> result = listener.getImportResult();
                    result.setFileName(file.getOriginalFilename());
                    results.add(result);

                    log.info("文件导入成功: {}, 总数: {}, 成功: {}, 失败: {}",
                            file.getOriginalFilename(),
                            result.getTotalCount(),
                            result.getSuccessCount(),
                            result.getErrorCount());

                } catch (IOException e) {
                    log.error("文件导入失败: {}", file.getOriginalFilename(), e);
                    throw new ExcelImportException(
                            ExcelImportException.ImportType.SIMPLE,
                            "文件导入失败: " + file.getOriginalFilename() + ", " + e.getMessage(),
                            e
                    );
                }
            }

            return ResponseEntity.ok(results);

        } catch (ClassNotFoundException e) {
            log.error("数据类型不存在: {}", dataClass, e);
            throw new IllegalArgumentException("数据类型不存在: " + dataClass);
        } catch (IllegalArgumentException e) {
            log.error("校验策略不存在: {}", validationStrategy, e);
            throw new IllegalArgumentException("校验策略不存在: " + validationStrategy);
        }
    }

    /**
     * 动态表头导入
     *
     * @param file        Excel 文件
     * @param dataClass   数据类型
     * @param sheetName   Sheet 名称（可选）
     * @param sheetNo     Sheet 索引（可选）
     * @param headRowNumber 表头行数（二级表头时设置为2）
     * @param skipEmptyRows 是否跳过空行
     * @param strictTypeCheck 是否严格类型校验
     * @param strictValidation 是否严格校验模式
     * @return 导入结果
     */
    @PostMapping(value = "/dynamic-headers", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "动态表头导入", description = "上传 Excel 文件并解析动态表头数据，支持二级表头结构")
    public ResponseEntity<ExcelImportResult<?>> importWithDynamicHeaders(
            @Parameter(description = "Excel 文件") @RequestParam("file") MultipartFile file,
            @Parameter(description = "数据类型（全限定类名）") @RequestParam("dataClass") String dataClass,
            @Parameter(description = "Sheet 名称（可选）") @RequestParam(value = "sheetName", required = false) String sheetName,
            @Parameter(description = "Sheet 索引（可选）") @RequestParam(value = "sheetNo", required = false, defaultValue = "0") Integer sheetNo,
            @Parameter(description = "表头行数（二级表头时设置为2）") @RequestParam(value = "headRowNumber", required = false, defaultValue = "2") Integer headRowNumber,
            @Parameter(description = "是否跳过空行") @RequestParam(value = "skipEmptyRows", required = false, defaultValue = "true") Boolean skipEmptyRows,
            @Parameter(description = "是否严格类型校验") @RequestParam(value = "strictTypeCheck", required = false, defaultValue = "false") Boolean strictTypeCheck,
            @Parameter(description = "是否严格校验模式") @RequestParam(value = "strictValidation", required = false, defaultValue = "false") Boolean strictValidation
    ) {

        log.info("收到动态表头导入请求，文件名: {}, 数据类型: {}", file.getOriginalFilename(), dataClass);

        try {
            // 解析数据类型
            Class<?> clazz = Class.forName(dataClass);

            // 构建导入配置
            ExcelImportConfig config = ExcelImportConfig.builder()
                    .sheetName(sheetName)
                    .sheetNo(sheetNo != null ? sheetNo : 0)
                    .headRowNumber(headRowNumber != null ? headRowNumber : 2)
                    .skipEmptyRows(skipEmptyRows != null ? skipEmptyRows : true)
                    .strictTypeCheck(strictTypeCheck != null ? strictTypeCheck : false)
                    .strictValidation(strictValidation != null ? strictValidation : false)
                    .build();

            // 保存到临时文件
            String tempFilePath = System.getProperty("java.io.tmpdir") + "/temp_dynamic_import_" + System.currentTimeMillis() + ".xlsx";
            file.transferTo(new java.io.File(tempFilePath));

            // 执行导入
            ExcelImportResult<?> result = excelImporter.importWithDynamicHeaders(tempFilePath, clazz, config);

            // 删除临时文件
            java.nio.file.Files.deleteIfExists(java.nio.file.Paths.get(tempFilePath));

            log.info("动态表头导入成功，文件名: {}, 总数: {}, 成功: {}, 失败: {}",
                    file.getOriginalFilename(),
                    result.getTotalCount(),
                    result.getSuccessCount(),
                    result.getErrorCount());

            return ResponseEntity.ok(result);

        } catch (ClassNotFoundException e) {
            log.error("数据类型不存在: {}", dataClass, e);
            throw new IllegalArgumentException("数据类型不存在: " + dataClass);
        } catch (IOException e) {
            log.error("动态表头导入失败", e);
            throw new ExcelImportException(
                    ExcelImportException.ImportType.DYNAMIC_HEADER,
                    "动态表头导入失败: " + e.getMessage(),
                    e
            );
        } catch (Exception e) {
            log.error("动态表头导入异常", e);
            throw new ExcelImportException(
                    ExcelImportException.ImportType.DYNAMIC_HEADER,
                    "动态表头导入异常: " + e.getMessage(),
                    e
            );
        }
    }
}