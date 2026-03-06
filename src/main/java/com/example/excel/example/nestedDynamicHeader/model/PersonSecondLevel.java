package com.example.excel.example.nestedDynamicHeader.model;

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
public class PersonSecondLevel {
    private String infoName;
    @ExcelProperty("数值")
    private String info;
    @DynamicHeaderMapping(nameField = "hobbyKind",headerLevel = 3)
    @ExcelProperty("爱好")
    private List<PersonThirdLevel> hobby;
}
