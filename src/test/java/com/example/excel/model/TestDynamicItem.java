package com.example.excel.model;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 动态表头测试项数据模型
 * 用于测试动态表头的二级结构
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestDynamicItem {

    @ExcelProperty(value = "名称", index = 0)
    @ColumnWidth(15)
    private String name;

    @ExcelProperty(value = "数值", index = 1)
    @ColumnWidth(12)
    private Integer value;

    @ExcelProperty(value = "备注", index = 2)
    @ColumnWidth(20)
    private String remark;
}