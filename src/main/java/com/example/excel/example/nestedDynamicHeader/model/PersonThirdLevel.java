package com.example.excel.example.nestedDynamicHeader.model;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonThirdLevel {

    private String hobbyKind;
    @ExcelProperty("爱好名称")
    private String hobbyName;
}
