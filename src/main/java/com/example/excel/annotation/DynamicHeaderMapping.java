package com.example.excel.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 动态表头映射注解
 * <p>
 * 用于标记需要进行动态表头映射的类，支持动态生成多层表头、字段过滤等功能。
 * </p>
 * <p>
 * 使用示例：
 * <pre>
 * &#64;DynamicHeaderMapping(
 *     nameField = "label",
 *     headerLevel = 2,
 *     includeFields = {"code", "value"},
 *     excludeFields = {"id", "timestamp"}
 * )
 * public class ProductModel {
 *     private String id;
 *     private String code;
 *     private String label;
 *     private String value;
 *     private String timestamp;
 * }
 * </pre>
 * </p>
 *
 * @author easyexcel-utils
 * @since 1.0.0
 */
@Target({ElementType.TYPE, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface DynamicHeaderMapping {

    /**
     * 字段名称属性名
     * <p>
     * 指定哪个字段用于存储表头显示名称。
     * 默认值为 "name"，表示使用名为 name 的字段作为表头名称。
     * </p>
     *
     * @return 字段名称属性名，默认为 "name"
     */
    String nameField() default "name";

    /**
     * 表头层级
     * <p>
     * 指定表头的层级深度，范围从 1 到 10。
     * 值越大，表头层级越深，支持多级表头结构。
     * </p>
     *
     * @return 表头层级，默认为 1，有效范围为 1-10
     */
    int headerLevel() default 1;

    /**
     * 包含字段列表
     * <p>
     * 指定需要包含在 Excel 导出/导入中的字段名称数组。
     * 如果为空数组（默认），则包含所有字段（排除 excludeFields 中指定的字段）。
     * </p>
     *
     * @return 包含的字段名称数组，默认为空数组
     */
    String[] includeFields() default {};

    /**
     * 排除字段列表
     * <p>
     * 指定需要从 Excel 导出/导入中排除的字段名称数组。
     * 如果为空数组（默认），则不排除任何字段。
     * </p>
     *
     * @return 排除的字段名称数组，默认为空数组
     */
    String[] excludeFields() default {};
}