package com.gaokaorecsys;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class DataFilter {
    
    public static void filterGuangdongData() throws IOException {
        String sourceBase = "g:\\waibao\\基于Spring Boot的高考志愿推荐系统\\中国高校各专业录取分数线、招生计划\\（06.07）全国数据2025年6月更新";
        String targetDir = "g:\\waibao\\GaoKaoRecSys\\data";
        String[] yearsToFilter = {"2021", "2022", "2023", "2024"};
        
        Path targetPath = Paths.get(targetDir);
        if (!Files.exists(targetPath)) {
            Files.createDirectories(targetPath);
            System.out.println("创建目标目录: " + targetDir);
        }
        
        Path guangdongPath = Paths.get(sourceBase, "2017-2024年（2025年6月更新）", "08-广东");
        
        if (!Files.exists(guangdongPath)) {
            System.err.println("广东数据目录不存在: " + guangdongPath);
            return;
        }
        
        System.out.println("开始筛选广东省数据...");
        System.out.println("源目录: " + guangdongPath);
        System.out.println("目标目录: " + targetDir);
        System.out.println("筛选年份: " + String.join(", ", yearsToFilter));
        System.out.println("-".repeat(80));
        
        List<String> copiedFiles = new ArrayList<>();
        
        Files.walk(guangdongPath)
            .filter(Files::isRegularFile)
            .forEach(sourceFile -> {
                String fileName = sourceFile.getFileName().toString().toLowerCase();
                if (fileName.endsWith(".xlsx") || fileName.endsWith(".xls") || fileName.endsWith(".csv")) {
                    for (String year : yearsToFilter) {
                        if (fileName.contains(year.toLowerCase()) || 
                            fileName.contains(year.substring(2))) {
                            Path targetFile = targetPath.resolve(sourceFile.getFileName());
                            if (!Files.exists(targetFile)) {
                                try {
                                    Files.copy(sourceFile, targetFile);
                                    System.out.println("复制: " + sourceFile.getFileName());
                                    copiedFiles.add(sourceFile.getFileName().toString());
                                } catch (IOException e) {
                                    System.err.println("复制失败: " + sourceFile.getFileName() + " - " + e.getMessage());
                                }
                            } else {
                                System.out.println("已存在: " + sourceFile.getFileName());
                            }
                            break;
                        }
                    }
                }
            });
        
        System.out.println("-".repeat(80));
        System.out.println("筛选完成！共复制 " + copiedFiles.size() + " 个文件");
        System.out.println("文件列表:");
        for (String file : copiedFiles) {
            System.out.println("  - " + file);
        }
    }
}