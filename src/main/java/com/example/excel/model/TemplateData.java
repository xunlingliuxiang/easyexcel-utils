package com.example.excel.model;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 模板数据模型
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TemplateData {

    @ExcelProperty("序号")
    @ColumnWidth(10)
    private Integer index;

    @ExcelProperty("姓名")
    @ColumnWidth(15)
    private String name;

    @ExcelProperty("部门")
    @ColumnWidth(15)
    private String department;

    @ExcelProperty("职位")
    @ColumnWidth(15)
    private String position;

    @ExcelProperty("入职日期")
    @ColumnWidth(20)
    private String joinDate;

    @ExcelProperty("薪资")
    @ColumnWidth(15)
    private Double salary;
}