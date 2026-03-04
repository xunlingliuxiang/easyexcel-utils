package com.example.excel;

import com.example.excel.config.ExcelExportConfig;
import com.example.excel.model.TestDynamicItem;
import com.example.excel.model.TestDynamicVO;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * 动态表头调试测试
 */
class DynamicHeaderDebugTest {

    @Test
    void testExportAndInspect() throws Exception {
        ExcelExporter exporter = new ExcelExporter();

        List<TestDynamicVO> data = new ArrayList<>();

        List<TestDynamicItem> items1 = new ArrayList<>();
        items1.add(TestDynamicItem.builder()
                .name("项目A")
                .value(100)
                .remark("正常")
                .build());
        items1.add(TestDynamicItem.builder()
                .name("项目B")
                .value(200)
                .remark("优秀")
                .build());

        data.add(TestDynamicVO.builder()
                .id(1L)
                .name("张三")
                .department("技术部")
                .position("开发工程师")
                .items(items1)
                .build());

        ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName("test-debug.xlsx")
                .sheetName("测试")
                .includeHeader(true)
                .build();

        exporter.exportWithDynamicHeaders(data, TestDynamicVO.class, config);

        System.out.println("文件已导出: " + new File(config.getFileName()).getAbsolutePath());
    }
}