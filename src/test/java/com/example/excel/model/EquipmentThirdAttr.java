package com.example.excel.model;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EquipmentThirdAttr {

    private String attrName;

    @ExcelProperty("属性值")
    private String attrValue;
    @ExcelProperty("单位444")
    private String unit;
}
