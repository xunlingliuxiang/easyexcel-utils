package com.example.excel;

import com.alibaba.excel.EasyExcel;
import com.example.excel.model.UserData;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * 模板测试辅助类 - 用于创建测试模板文件
 */
@Slf4j
public class TemplateTestHelper {

    /**
     * 创建测试模板文件
     * 模板包含表头和示例数据行，用于后续填充
     */
    public static void createTestTemplate(String templatePath) {
        File templateFile = new File(templatePath);
        File parentDir = templateFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }

        // 创建包含表头的模板数据
        List<UserData> templateData = new ArrayList<>();
        templateData.add(UserData.builder()
                .userId(0L)
                .username("示例用户名")
                .email("example@example.com")
                .phone("13800138000")
                .age(25)
                .registerDate(LocalDate.now())
                .status("活跃")
                .build());

        // 导出为模板
        EasyExcel.write(templatePath, UserData.class)
                .sheet("用户数据")
                .doWrite(templateData);

        log.info("测试模板文件创建成功: {}", templatePath);
    }
}