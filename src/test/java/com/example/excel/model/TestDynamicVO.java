package com.example.excel.model;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.example.excel.annotation.DynamicHeaderMapping;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 动态表头测试主数据模型
 * 包含固定列和动态列
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestDynamicVO {

    @ExcelProperty(value = "ID", index = 0)
    @ColumnWidth(10)
    private Long id;

    @ExcelProperty(value = "姓名", index = 1)
    @ColumnWidth(15)
    private String name;

    @ExcelProperty(value = "部门", index = 2)
    @ColumnWidth(15)
    private String department;

    @ExcelProperty(value = "职位", index = 3)
    @ColumnWidth(15)
    private String position;

    @DynamicHeaderMapping(nameField = "name")
    @ExcelProperty(value = "项目明细", index = 4)
    private List<TestDynamicItem> items;
}