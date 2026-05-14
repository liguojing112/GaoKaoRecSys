package com.gaokaorecsys;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class DataAnalyzer {
    
    public static void analyzeDataFiles() throws IOException {
        String dataDir = "g:\\waibao\\GaoKaoRecSys\\data";
        Path dataPath = Paths.get(dataDir);
        
        if (!Files.exists(dataPath)) {
            System.err.println("数据目录不存在: " + dataDir);
            return;
        }
        
        System.out.println("=".repeat(80));
        System.out.println("数据分析报告");
        System.out.println("=".repeat(80));
        
        List<String> keyFiles = Arrays.asList(
            "广东省2024年本科普通类（历史）投档情况.xlsx",
            "广东省2024年本科普通类（物理）投档情况.xlsx",
            "1.广东省2024年高考普通类（历史）一分一段表-（含本、专科层次加分）.xlsx",
            "绝密报考-全国本科专科高校清单完整版Excel表格(截至2023年6月15日).xlsx",
            "绝密报考-普通高等学校本科专业目录（2023年完整版）.xlsx",
            "特色专业_2021.xlsx"
        );
        
        for (String fileName : keyFiles) {
            Path filePath = dataPath.resolve(fileName);
            if (Files.exists(filePath)) {
                System.out.println("\n" + "=".repeat(80));
                System.out.println("文件: " + fileName);
                System.out.println("=".repeat(80));
                analyzeExcelFile(filePath);
            }
        }
        
        System.out.println("\n" + "=".repeat(80));
        System.out.println("分析完成！");
        System.out.println("=".repeat(80));
    }
    
    private static void analyzeExcelFile(Path filePath) throws IOException {
        try (FileInputStream fis = new FileInputStream(filePath.toFile());
             Workbook workbook = new XSSFWorkbook(fis)) {
            
            Sheet sheet = workbook.getSheetAt(0);
            
            Row headerRow = sheet.getRow(0);
            if (headerRow != null) {
                System.out.println("\n表头字段:");
                for (int i = 0; i < headerRow.getLastCellNum(); i++) {
                    Cell cell = headerRow.getCell(i);
                    String cellValue = getCellValueAsString(cell);
                    if (!cellValue.isEmpty()) {
                        System.out.println("  " + (i + 1) + ". " + cellValue);
                    }
                }
            }
            
            int dataRowCount = 0;
            for (int i = 1; i <= Math.min(3, sheet.getLastRowNum()); i++) {
                Row row = sheet.getRow(i);
                if (row != null) {
                    dataRowCount++;
                }
            }
            
            System.out.println("\n数据行数: " + (sheet.getLastRowNum()));
            System.out.println("\n前3行数据示例:");
            
            for (int i = 1; i <= Math.min(3, sheet.getLastRowNum()); i++) {
                Row row = sheet.getRow(i);
                if (row != null) {
                    System.out.println("第" + i + "行:");
                    for (int j = 0; j < Math.min(5, row.getLastCellNum()); j++) {
                        Cell cell = row.getCell(j);
                        String cellValue = getCellValueAsString(cell);
                        if (cellValue.length() > 30) {
                            cellValue = cellValue.substring(0, 30) + "...";
                        }
                        System.out.println("  列" + (j + 1) + ": " + cellValue);
                    }
                    if (row.getLastCellNum() > 5) {
                        System.out.println("  ... (还有 " + (row.getLastCellNum() - 5) + " 列)");
                    }
                }
            }
        }
    }
    
    private static String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return "";
        }
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    double numValue = cell.getNumericCellValue();
                    if (numValue == (long) numValue) {
                        return String.valueOf((long) numValue);
                    } else {
                        return String.valueOf(numValue);
                    }
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            case BLANK:
                return "";
            default:
                return "";
        }
    }
}