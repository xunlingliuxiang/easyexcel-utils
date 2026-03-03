package com.example.excel;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.example.excel.config.ExcelImportConfig;
import com.example.excel.model.ExcelError;
import com.example.excel.model.ExcelImportResult;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

/**
 * Excel 导入监听器
 * 用于监听 Excel 数据的读取过程，收集成功数据和错误信息
 *
 * @param <T> 数据类型
 * @author ExcelUtils
 * @since 1.0.0
 */
@Slf4j
public class ExcelImportListener<T> extends AnalysisEventListener<T> {

    /**
     * 成功数据列表
     */
    private final List<T> successData;

    /**
     * 错误信息列表
     */
    private final List<ExcelError> errors;

    /**
     * 导入配置
     */
    private final ExcelImportConfig config;

    /**
     * 是否遇到错误
     */
    private boolean hasError = false;

    /**
     * 构造函数
     *
     * @param config 导入配置
     */
    public ExcelImportListener(ExcelImportConfig config) {
        this.successData = new ArrayList<>();
        this.errors = new ArrayList<>();
        this.config = config;
    }

    /**
     * 每一条数据解析都会调用
     *
     * @param data    一行数据
     * @param context 上下文
     */
    @Override
    public void invoke(T data, AnalysisContext context) {
        try {
            int rowIndex = context.readRowHolder().getRowIndex();

            // 如果不读取所有数据，且数据为空，则跳过
            if (!config.isReadAll() && isEmptyData(data)) {
                log.debug("跳过空行，行索引: {}", rowIndex);
                return;
            }

            // 添加到成功数据列表
            successData.add(data);
            log.debug("读取数据成功，行索引: {}, 数据: {}", rowIndex, data);

        } catch (Exception e) {
            int rowIndex = context.readRowHolder().getRowIndex();
            log.error("读取数据失败，行索引: {}", rowIndex, e);

            // 如果严格校验模式，抛出异常
            if (config.isStrictValidation()) {
                throw new RuntimeException("读取数据失败，行索引: " + rowIndex, e);
            }

            // 记录错误
            ExcelError error = new ExcelError();
            error.setRowIndex(rowIndex);
            error.setMessage("读取数据失败: " + e.getMessage());
            errors.add(error);
            hasError = true;
        }
    }

    /**
     * 所有数据解析完成调用
     *
     * @param context 上下文
     */
    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        log.info("所有数据解析完成，成功: {}, 失败: {}", successData.size(), errors.size());
    }

    /**
     * 异常处理
     *
     * @param exception 异常
     * @param context   上下文
     */
    @Override
    public void onException(Exception exception, AnalysisContext context) {
        int rowIndex = context.readRowHolder().getRowIndex();
        log.error("解析异常，行索引: {}", rowIndex, exception);

        // 如果严格校验模式，抛出异常
        if (config.isStrictValidation()) {
            throw new RuntimeException("解析异常，行索引: " + rowIndex, exception);
        }

        // 记录错误
        ExcelError error = new ExcelError();
        error.setRowIndex(rowIndex);
        error.setMessage("解析异常: " + exception.getMessage());
        errors.add(error);
        hasError = true;
    }

    /**
     * 判断数据是否为空
     *
     * @param data 数据对象
     * @return 如果为空返回 true，否则返回 false
     */
    private boolean isEmptyData(T data) {
        if (data == null) {
            return true;
        }

        // 如果是字符串类型
        if (data instanceof String) {
            return ((String) data).trim().isEmpty();
        }

        // 其他情况，通过反射检查所有字段是否都为 null
        // 这里简化处理，假设不为 null 就是有数据
        return false;
    }

    /**
     * 获取成功数据列表
     *
     * @return 成功数据列表
     */
    public List<T> getSuccessData() {
        return new ArrayList<>(successData);
    }

    /**
     * 获取错误信息列表
     *
     * @return 错误信息列表
     */
    public List<ExcelError> getErrors() {
        return new ArrayList<>(errors);
    }

    /**
     * 是否有错误
     *
     * @return 如果有错误返回 true，否则返回 false
     */
    public boolean hasError() {
        return hasError;
    }

    /**
     * 获取导入结果
     *
     * @return 导入结果
     */
    public ExcelImportResult<T> getImportResult() {
        return new ExcelImportResult<>(successData, errors);
    }
}