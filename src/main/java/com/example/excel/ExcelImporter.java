package com.example.excel;

import com.alibaba.excel.EasyExcel;
import com.example.excel.config.ExcelImportConfig;
import com.example.excel.exception.ExcelImportException;
import com.example.excel.model.ExcelError;
import com.example.excel.model.ExcelImportResult;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Excel 导入工具类
 * 提供从 Excel 文件导入数据的功能
 *
 * @author ExcelUtils
 * @since 1.0.0
 */
@Slf4j
public class ExcelImporter {

    /**
     * 简单导入
     *
     * @param fileName 文件名
     * @param clazz    数据类型
     * @param config   导入配置
     * @param <T>      数据类型
     * @return 导入结果
     * @throws ExcelImportException 导入异常
     */
    public <T> ExcelImportResult<T> importExcel(String fileName, Class<T> clazz, ExcelImportConfig config)
            throws ExcelImportException {
        // 参数校验
        if (fileName == null || fileName.trim().isEmpty()) {
            throw new IllegalArgumentException("文件名不能为空");
        }
        if (clazz == null) {
            throw new IllegalArgumentException("数据类型不能为 null");
        }
        if (config == null) {
            throw new IllegalArgumentException("导入配置不能为 null");
        }

        // 检查文件是否存在
        File file = new File(fileName);
        if (!file.exists()) {
            throw new ExcelImportException(
                    ExcelImportException.ImportType.SIMPLE,
                    "文件不存在: " + fileName
            );
        }

        // 检查文件是否可读
        if (!file.canRead()) {
            throw new ExcelImportException(
                    ExcelImportException.ImportType.SIMPLE,
                    "文件不可读: " + fileName
            );
        }

        try (InputStream inputStream = new FileInputStream(file)) {
            // 创建监听器
            ExcelImportListener<T> listener = new ExcelImportListener<>(config);

            // 构建 ExcelReader
            var excelReaderBuilder = EasyExcel.read(inputStream, clazz, listener);
            excelReaderBuilder
                    .sheet(config.getSheetNo())
                    .headRowNumber(config.getHeadRowNumber())
                    .doRead();

            // 构建导入结果
            List<T> successData = listener.getSuccessData();
            List<ExcelError> errors = listener.getErrors();

            ExcelImportResult<T> result = new ExcelImportResult<>(successData, errors);

            log.info("Excel 导入完成: {}, 总数: {}, 成功: {}, 失败: {}",
                    fileName, result.getTotalCount(), result.getSuccessCount(), result.getErrorCount());

            return result;

        } catch (IOException e) {
            log.error("Excel 导入失败: {}", fileName, e);
            throw new ExcelImportException(
                    ExcelImportException.ImportType.SIMPLE,
                    "导入失败: " + e.getMessage(),
                    e
            );
        } catch (Exception e) {
            log.error("Excel 导入异常: {}", fileName, e);
            throw new ExcelImportException(
                    ExcelImportException.ImportType.SIMPLE,
                    "导入异常: " + e.getMessage(),
                    e
            );
        }
    }

    /**
     * 动态表头导入
     * <p>
     * 支持固定列和动态列混合的二级表头结构的数据导入。
     * 使用 DynamicHeaderListener 监听器进行数据解析和映射。
     * </p>
     *
     * @param fileName 文件名
     * @param clazz    数据类型
     * @param config   导入配置
     * @param <T>      数据类型
     * @return 导入结果
     * @throws ExcelImportException 导入异常
     */
    public <T> ExcelImportResult<T> importWithDynamicHeaders(String fileName, Class<T> clazz, ExcelImportConfig config)
            throws ExcelImportException {
        // 参数校验
        if (fileName == null || fileName.trim().isEmpty()) {
            throw new IllegalArgumentException("文件名不能为空");
        }
        if (clazz == null) {
            throw new IllegalArgumentException("数据类型不能为 null");
        }
        if (config == null) {
            throw new IllegalArgumentException("导入配置不能为 null");
        }

        // 检查文件是否存在
        File file = new File(fileName);
        if (!file.exists()) {
            throw new ExcelImportException(
                    ExcelImportException.ImportType.DYNAMIC_HEADER,
                    "文件不存在: " + fileName
            );
        }

        // 检查文件是否可读
        if (!file.canRead()) {
            throw new ExcelImportException(
                    ExcelImportException.ImportType.DYNAMIC_HEADER,
                    "文件不可读: " + fileName
            );
        }

        try (InputStream inputStream = new FileInputStream(file)) {
            // 创建动态表头监听器
            DynamicHeaderListener<T> listener = new DynamicHeaderListener<>(clazz, config);

            // 构建 ExcelReader - 使用 Map 类型读取
            var excelReaderBuilder = EasyExcel.read(inputStream, listener);
            excelReaderBuilder
                    .sheet(config.getSheetNo())
                    .headRowNumber(config.getHeadRowNumber())
                    .doRead();

            // 构建导入结果
            List<T> successData = listener.getSuccessData();
            List<ExcelError> errors = listener.getErrors();

            ExcelImportResult<T> result = new ExcelImportResult<>(successData, errors);

            log.info("Excel 动态表头导入完成: {}, 总数: {}, 成功: {}, 失败: {}",
                    fileName, result.getTotalCount(), result.getSuccessCount(), result.getErrorCount());

            return result;

        } catch (IOException e) {
            log.error("Excel 动态表头导入失败: {}", fileName, e);
            throw new ExcelImportException(
                    ExcelImportException.ImportType.DYNAMIC_HEADER,
                    "导入失败: " + e.getMessage(),
                    e
            );
        } catch (Exception e) {
            log.error("Excel 动态表头导入异常: {}", fileName, e);
            throw new ExcelImportException(
                    ExcelImportException.ImportType.DYNAMIC_HEADER,
                    "导入异常: " + e.getMessage(),
                    e
            );
        }
    }
}