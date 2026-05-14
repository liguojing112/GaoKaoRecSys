package com.gaokaorecsys;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class DataViewer {
    
    public static void viewDataFiles() throws IOException {
        String dataDir = "g:\\waibao\\GaoKaoRecSys\\data";
        Path dataPath = Paths.get(dataDir);
        
        if (!Files.exists(dataPath)) {
            System.err.println("数据目录不存在: " + dataDir);
            return;
        }
        
        System.out.println("开始查看数据文件...");
        System.out.println("数据目录: " + dataDir);
        System.out.println("-".repeat(80));
        
        List<String> excelFiles = new ArrayList<>();
        
        Files.walk(dataPath)
            .filter(Files::isRegularFile)
            .filter(file -> file.toString().toLowerCase().endsWith(".xlsx") || 
                          file.toString().toLowerCase().endsWith(".xls"))
            .forEach(file -> {
                excelFiles.add(file.getFileName().toString());
            });
        
        System.out.println("找到 " + excelFiles.size() + " 个Excel文件");
        System.out.println("-".repeat(80));
        
        int fileCount = 0;
        for (String fileName : excelFiles) {
            if (fileCount >= 5) {
                System.out.println("... (还有 " + (excelFiles.size() - fileCount) + " 个文件)");
                break;
            }
            
            System.out.println("\n文件: " + fileName);
            System.out.println("-".repeat(40));
            
            try {
                Path filePath = dataPath.resolve(fileName);
                viewExcelFile(filePath);
            } catch (Exception e) {
                System.err.println("读取失败: " + e.getMessage());
            }
            
            fileCount++;
        }
        
        System.out.println("\n" + "-".repeat(80));
        System.out.println("查看完成！共 " + excelFiles.size() + " 个Excel文件");
    }
    
    private static void viewExcelFile(Path filePath) throws IOException {
        try (FileInputStream fis = new FileInputStream(filePath.toFile());
             Workbook workbook = new XSSFWorkbook(fis)) {
            
            Sheet sheet = workbook.getSheetAt(0);
            
            int rowCount = 0;
            for (Row row : sheet) {
                if (rowCount >= 5) {
                    System.out.println("... (还有更多行)");
                    break;
                }
                
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < row.getLastCellNum(); i++) {
                    Cell cell = row.getCell(i);
                    String cellValue = getCellValueAsString(cell);
                    
                    if (i > 0) {
                        sb.append(" | ");
                    }
                    
                    if (cellValue.length() > 20) {
                        sb.append(cellValue.substring(0, 20)).append("...");
                    } else {
                        sb.append(cellValue);
                    }
                }
                
                System.out.println(sb.toString());
                rowCount++;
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