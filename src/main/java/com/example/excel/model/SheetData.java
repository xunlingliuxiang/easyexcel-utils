package com.example.excel.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Sheet 数据模型
 * 用于多 Sheet 导出时封装每个 Sheet 的数据
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SheetData<T> {

    /**
     * Sheet 名称
     */
    private String sheetName;

    /**
     * 数据列表
     */
    @JsonIgnore
    private List<T> data;

    /**
     * 数据类型（全限定类名）
     */
    private String dataClass;

    /**
     * 数据类型（运行时类型，不序列化）
     */
    @JsonIgnore
    private Class<T> dataType;

    /**
     * 数据 JSON 字符串（用于序列化）
     */
    private String dataJson;

    /**
     * 创建 SheetData 的便捷方法
     *
     * @param sheetName Sheet 名称
     * @param data      数据列表
     * @param dataType  数据类型
     * @param <T>       数据类型
     * @return SheetData 实例
     */
    public static <T> SheetData<T> of(String sheetName, List<T> data, Class<T> dataType) {
        return SheetData.<T>builder()
                .sheetName(sheetName)
                .data(data)
                .dataType(dataType)
                .dataClass(dataType.getName())
                .build();
    }
}