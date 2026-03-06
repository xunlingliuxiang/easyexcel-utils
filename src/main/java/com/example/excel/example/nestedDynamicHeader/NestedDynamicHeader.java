package com.example.excel.example.nestedDynamicHeader;

import com.example.excel.ExcelExporter;
import com.example.excel.config.ExcelExportConfig;
import com.example.excel.example.nestedDynamicHeader.model.PersonFirstLevel;
import com.example.excel.example.nestedDynamicHeader.model.PersonSecondLevel;
import com.example.excel.example.nestedDynamicHeader.model.PersonThirdLevel;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Slf4j
public class NestedDynamicHeader {

    public static void main(String[] args) {
        List<PersonFirstLevel> data = getData();
        ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName("人员信息表.xlsx")
                .sheetName("人员信息")
                .build();
        ExcelExporter exporter = new ExcelExporter();
        exporter.exportWithDynamicHeaders(data,PersonFirstLevel.class,config);
    }


    private static List<PersonFirstLevel> getData(){
        List<PersonFirstLevel> result = new ArrayList<>();
        result.add(PersonFirstLevel.builder()
                        .id(1)
                        .name("小明")
                        .origin("上海")
                        .nation("汉族")
                        .baseInfos(Arrays.asList(PersonSecondLevel.builder()
                                        .infoName("身高")
                                        .info("177cm")
                                                .hobby(Arrays.asList(PersonThirdLevel.builder()
                                                        .hobbyKind("体育")
                                                        .hobbyName("踢足球").build()))
                                        .build(),
                                PersonSecondLevel.builder()
                                        .infoName("体重")
                                        .info("70kg")
                                        .hobby(Arrays.asList(PersonThirdLevel.builder()
                                                .hobbyKind("文艺")
                                                .hobbyName("小提琴").build()))
                                        .build(),
                                PersonSecondLevel.builder()
                                        .infoName("视力")
                                        .info("4.8")
                                        .hobby(Arrays.asList(PersonThirdLevel.builder()
                                                .hobbyKind("娱乐")
                                                .hobbyName("打游戏").build()))
                                        .build()))
                .build());

        result.add(PersonFirstLevel.builder()
                .id(2)
                .name("小红")
                .origin("北京")
                .nation("汉族")
                .baseInfos(Arrays.asList(PersonSecondLevel.builder()
                                .infoName("身高")
                                .info("165cm")
                                .hobby(Arrays.asList(PersonThirdLevel.builder()
                                        .hobbyKind("体育")
                                        .hobbyName("打排球").build()))
                                .build(),
                        PersonSecondLevel.builder()
                                .infoName("体重")
                                .info("50kg")
                                .hobby(Arrays.asList(PersonThirdLevel.builder()
                                        .hobbyKind("文艺")
                                        .hobbyName("钢琴").build()))
                                .build()))
                .build());

        result.add(PersonFirstLevel.builder()
                .id(1)
                .name("小强")
                .origin("四川")
                .nation("汉族")
                .baseInfos(Arrays.asList(PersonSecondLevel.builder()
                                .infoName("身高")
                                .info("173cm")
                                .hobby(Arrays.asList(PersonThirdLevel.builder()
                                        .hobbyKind("体育")
                                        .hobbyName("打篮球").build()))
                                .build(),
                        PersonSecondLevel.builder()
                                .infoName("视力")
                                .info("5.2")
                                .hobby(Arrays.asList(PersonThirdLevel.builder()
                                        .hobbyKind("娱乐")
                                        .hobbyName("看书").build()))
                                .build()))
                .build());
        result.forEach(a -> log.info(a.toString()));
        return result;
    }
}
