package com.example.excel.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 校验结果模型
 * 用于封装数据校验的结果信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ValidationResult {

    /**
     * 是否校验通过
     */
    private boolean valid;

    /**
     * 错误信息（校验失败时使用）
     */
    private String errorMessage;

    /**
     * 创建成功的校验结果
     *
     * @return 校验成功的结果对象
     */
    public static ValidationResult success() {
        return new ValidationResult(true, null);
    }

    /**
     * 创建失败的校验结果
     *
     * @param errorMessage 错误信息
     * @return 校验失败的结果对象
     */
    public static ValidationResult failure(String errorMessage) {
        return new ValidationResult(false, errorMessage);
    }
}