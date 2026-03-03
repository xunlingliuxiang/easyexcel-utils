package com.example.excel.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Excel 导入结果
 * 用于封装 Excel 导入的结果，包括成功数据和错误信息
 *
 * @param <T> 数据类型
 * @author ExcelUtils
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExcelImportResult<T> {

    /**
     * 成功导入的数据列表
     */
    private List<T> successData;

    /**
     * 错误信息列表
     */
    private List<ExcelError> errors;

    /**
     * 总数据量（成功 + 失败）
     */
    private Integer totalCount;

    /**
     * 成功数量
     */
    private Integer successCount;

    /**
     * 失败数量
     */
    private Integer errorCount;

    /**
     * 文件名（批量导入时使用）
     */
    private String fileName;

    /**
     * 构造函数（自动计算统计数据）
     *
     * @param successData 成功数据列表
     * @param errors      错误列表
     */
    public ExcelImportResult(List<T> successData, List<ExcelError> errors) {
        this.successData = new ArrayList<>(successData);
        this.errors = new ArrayList<>(errors);
        this.successCount = successData.size();
        this.errorCount = errors.size();
        this.totalCount = this.successCount + this.errorCount;
    }

    /**
     * 判断是否有错误
     *
     * @return 如果有错误返回 true，否则返回 false
     */
    public boolean hasErrors() {
        return errors != null && !errors.isEmpty();
    }

    /**
     * 判断是否全部成功
     *
     * @return 如果全部成功返回 true，否则返回 false
     */
    public boolean isAllSuccess() {
        return !hasErrors();
    }
}