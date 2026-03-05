package com.example.excel;

import com.alibaba.excel.EasyExcel;
import com.example.excel.config.ExcelExportConfig;
import com.example.excel.model.TestDynamicItem;
import com.example.excel.model.TestDynamicVO;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * 动态表头导出示例
 * 演示如何使用 @DynamicHeaderMapping 注解导出包含动态列的 Excel
 */
public class DynamicHeaderExportExample {

    public static void main(String[] args) {
        // 创建测试数据
        List<TestDynamicVO> data = createTestData();

        // 创建导出器
        ExcelExporter exporter = new ExcelExporter();

        // 准备配置
        ExcelExportConfig config = ExcelExportConfig.builder()
                .fileName("dynamic_header_demo.xlsx")
                .sheetName("动态表头示例")
                .includeHeader(true)
                .autoColumnWidth(true)
                .build();

        try {
            // 执行导出
            exporter.exportWithDynamicHeaders(data, TestDynamicVO.class, config);

            System.out.println("导出成功！文件路径: " + config.getFileName());

            // 验证文件存在
            File file = new File(config.getFileName());
            if (file.exists()) {
                System.out.println("文件大小: " + file.length() + " 字节");

                // 读取并显示表头
                List<List<String>> headers = EasyExcel.read(file)
                        .sheet()
                        .headRowNumber(2)
                        .doReadSync();

                System.out.println("表头行数: 2");
                System.out.println("数据行数: " + (headers.size() - 2));
            }

        } catch (Exception e) {
            System.err.println("导出失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static List<TestDynamicVO> createTestData() {
        List<TestDynamicVO> data = new ArrayList<>();

        // 第一条数据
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

        // 第二条数据
        List<TestDynamicItem> items2 = new ArrayList<>();
        items2.add(TestDynamicItem.builder()
                .name("项目B")
                .value(150)
                .remark("良好")
                .build());
        items2.add(TestDynamicItem.builder()
                .name("项目A")
                .value(180)
                .remark("优秀")
                .build());

        data.add(TestDynamicVO.builder()
                .id(2L)
                .name("李四")
                .department("产品部")
                .position("产品经理")
                .items(items2)
                .build());

        return data;
    }
}