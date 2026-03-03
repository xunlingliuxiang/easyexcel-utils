package com.example.excel;

import com.example.excel.config.ExcelExportConfig;
import com.example.excel.config.ExcelImportConfig;
import com.example.excel.model.ExcelImportResult;
import com.example.excel.model.UserData;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * ExcelImporter 使用示例
 * 演示如何使用 ExcelImporter 导入 Excel 数据
 */
public class ExcelImporterUsageExample {

    public static void main(String[] args) {
        // 创建导入器
        ExcelImporter importer = new ExcelImporter();
        ExcelExporter exporter = new ExcelExporter();

        // 准备测试数据
        List<UserData> users = createTestUsers(10);

        // 导出数据到 Excel
        String fileName = "example_users.xlsx";
        ExcelExportConfig exportConfig = ExcelExportConfig.builder()
                .fileName(fileName)
                .sheetName("用户数据")
                .includeHeader(true)
                .autoColumnWidth(true)
                .build();

        try {
            exporter.exportSimple(users, UserData.class, exportConfig);
            System.out.println("数据导出成功: " + fileName);

            // 导入数据
            ExcelImportConfig importConfig = ExcelImportConfig.builder()
                    .sheetNo(0)
                    .headRowNumber(1)
                    .strictValidation(false)
                    .readAll(false)
                    .build();

            ExcelImportResult<UserData> result = importer.importExcel(fileName, UserData.class, importConfig);

            // 处理导入结果
            System.out.println("\n导入结果:");
            System.out.println("总数据量: " + result.getTotalCount());
            System.out.println("成功数量: " + result.getSuccessCount());
            System.out.println("失败数量: " + result.getErrorCount());
            System.out.println("是否全部成功: " + result.isAllSuccess());

            if (result.hasErrors()) {
                System.out.println("\n错误信息:");
                result.getErrors().forEach(error ->
                        System.out.println("  行 " + error.getRowIndex() + ": " + error.getMessage())
                );
            }

            if (result.isAllSuccess()) {
                System.out.println("\n导入的用户数据:");
                result.getSuccessData().forEach(user ->
                        System.out.println("  " + user.getUserId() + " - " + user.getUsername() + " - " + user.getEmail())
                );
            }

        } catch (Exception e) {
            System.err.println("操作失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static List<UserData> createTestUsers(int count) {
        List<UserData> users = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            users.add(UserData.builder()
                    .userId((long) i)
                    .username("user" + i)
                    .email("user" + i + "@example.com")
                    .phone("1380013800" + String.format("%02d", i % 100))
                    .age(20 + (i % 30))
                    .registerDate(LocalDate.now().minusDays(i * 10))
                    .status(i % 2 == 0 ? "活跃" : "禁用")
                    .build());
        }
        return users;
    }
}