package com.gaokaorecsys;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class DataCleaner {
    
    public static void cleanAndConvertToCSV() throws IOException {
        String dataDir = "g:\\waibao\\GaoKaoRecSys\\data";
        Path dataPath = Paths.get(dataDir);
        
        if (!Files.exists(dataPath)) {
            System.err.println("数据目录不存在: " + dataDir);
            return;
        }
        
        System.out.println("开始清洗数据并转换为CSV格式...");
        System.out.println("数据目录: " + dataDir);
        System.out.println("-".repeat(80));
        
        List<String> processedFiles = new ArrayList<>();
        
        Files.walk(dataPath)
            .filter(Files::isRegularFile)
            .filter(file -> file.toString().toLowerCase().endsWith(".xlsx") || 
                          file.toString().toLowerCase().endsWith(".xls"))
            .forEach(excelFile -> {
                try {
                    String csvFileName = excelFile.getFileName().toString()
                            .replaceAll("\\.(xlsx|xls)$", ".csv");
                    Path csvFile = dataPath.resolve(csvFileName);
                    
                    if (!Files.exists(csvFile)) {
                        convertExcelToCSV(excelFile, csvFile);
                        System.out.println("转换: " + excelFile.getFileName() + " -> " + csvFileName);
                        processedFiles.add(csvFileName);
                    } else {
                        System.out.println("CSV已存在: " + csvFileName);
                        processedFiles.add(csvFileName);
                    }
                } catch (Exception e) {
                    System.err.println("转换失败: " + excelFile.getFileName() + " - " + e.getMessage());
                }
            });
        
        System.out.println("-".repeat(80));
        System.out.println("清洗完成！共处理 " + processedFiles.size() + " 个文件");
        System.out.println("CSV文件列表:");
        for (String file : processedFiles) {
            System.out.println("  - " + file);
        }
    }
    
    private static void convertExcelToCSV(Path excelFile, Path csvFile) throws IOException {
        try (FileInputStream fis = new FileInputStream(excelFile.toFile());
             Workbook workbook = new XSSFWorkbook(fis);
             BufferedWriter writer = Files.newBufferedWriter(csvFile)) {
            
            Sheet sheet = workbook.getSheetAt(0);
            
            for (Row row : sheet) {
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < row.getLastCellNum(); i++) {
                    Cell cell = row.getCell(i);
                    String cellValue = getCellValueAsString(cell);
                    
                    if (i > 0) {
                        sb.append(",");
                    }
                    
                    if (cellValue.contains(",") || cellValue.contains("\"") || cellValue.contains("\n")) {
                        sb.append("\"").append(cellValue.replace("\"", "\"\"")).append("\"");
                    } else {
                        sb.append(cellValue);
                    }
                }
                writer.write(sb.toString());
                writer.newLine();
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