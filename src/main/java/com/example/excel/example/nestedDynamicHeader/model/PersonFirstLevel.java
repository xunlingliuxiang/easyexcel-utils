package com.example.excel.example.nestedDynamicHeader.model;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.example.excel.annotation.DynamicHeaderMapping;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonFirstLevel {

    @ExcelIgnore
    private Integer id;
    @ExcelProperty({"基本信息","姓名"})
    private String name;
    @ExcelProperty({"基本信息","名族"})
    private String nation;
    @ExcelProperty({"基本信息","籍贯"})
    private String origin;
    @DynamicHeaderMapping(nameField = "infoName",headerLevel = 2)
    @ExcelProperty("基本信息")
    private List<PersonSecondLevel> baseInfos;
}
