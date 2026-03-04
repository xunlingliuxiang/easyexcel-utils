package com.example.excel;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.metadata.data.ReadCellData;

import java.io.File;
import java.util.Map;

/**
 * 动态表头调试测试2 - 查看Excel结构
 */
class DynamicHeaderDebugTest2 {

    public static void main(String[] args) {
        String fileName = "test-debug.xlsx";

        System.out.println("=== 开始读取Excel文件 ===");

        EasyExcel.read(fileName, new AnalysisEventListener<Map<Integer, String>>() {
            @Override
            public void invokeHead(Map<Integer, ReadCellData<?>> headMap, AnalysisContext context) {
                int rowIndex = context.readRowHolder().getRowIndex();
                System.out.println("\n=== 表头行 " + rowIndex + " ===");
                headMap.forEach((colIndex, cellData) -> {
                    System.out.println("  列 " + colIndex + ": " + cellData.getStringValue());
                });
            }

            @Override
            public void invoke(Map<Integer, String> data, AnalysisContext context) {
                int rowIndex = context.readRowHolder().getRowIndex();
                System.out.println("\n=== 数据行 " + rowIndex + " ===");
                data.forEach((colIndex, value) -> {
                    System.out.println("  列 " + colIndex + ": " + value);
                });
            }

            @Override
            public void doAfterAllAnalysed(AnalysisContext context) {
                System.out.println("\n=== 读取完成 ===");
            }
        }).sheet().headRowNumber(2).doRead();
    }
}