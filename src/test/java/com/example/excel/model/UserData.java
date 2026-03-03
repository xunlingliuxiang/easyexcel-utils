package com.example.excel.model;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * 用户数据测试模型
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@HeadRowHeight(20)
@ContentRowHeight(18)
public class UserData {

    @ExcelProperty(value = "用户ID", index = 0)
    @ColumnWidth(15)
    private Long userId;

    @ExcelProperty(value = "用户名", index = 1)
    @ColumnWidth(20)
    private String username;

    @ExcelProperty(value = "邮箱", index = 2)
    @ColumnWidth(25)
    private String email;

    @ExcelProperty(value = "手机号", index = 3)
    @ColumnWidth(15)
    private String phone;

    @ExcelProperty(value = "年龄", index = 4)
    @ColumnWidth(10)
    private Integer age;

    @ExcelProperty(value = "注册日期", index = 5)
    @ColumnWidth(18)
    private LocalDate registerDate;

    @ExcelProperty(value = "状态", index = 6)
    @ColumnWidth(12)
    private String status;
}