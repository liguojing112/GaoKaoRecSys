package com.gaokaorecsys;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class CSVGenerator {
    
    public static void generateCoreCSVFiles() throws IOException {
        String dataDir = "g:\\waibao\\GaoKaoRecSys\\data";
        Path dataPath = Paths.get(dataDir);
        Path csvPath = dataPath.resolve("cvs");
        
        // 创建cvs目录
        if (!Files.exists(csvPath)) {
            Files.createDirectories(csvPath);
            System.out.println("创建cvs目录: " + csvPath);
        }
        
        if (!Files.exists(dataPath)) {
            System.err.println("数据目录不存在: " + dataDir);
            return;
        }
        
        System.out.println("开始生成核心CSV文件...");
        System.out.println("数据目录: " + dataDir);
        System.out.println("CSV输出目录: " + csvPath);
        System.out.println("-".repeat(80));
        
        // 1. 生成投档情况CSV
        generateAdmissionDataCSV(dataPath, csvPath);
        
        // 2. 生成一分一段表CSV
        generateScoreDistributionCSV(dataPath, csvPath);
        
        // 3. 生成高校信息CSV
        generateUniversityInfoCSV(dataPath, csvPath);
        
        // 4. 生成专业信息CSV
        generateMajorInfoCSV(dataPath, csvPath);
        
        // 5. 生成特色专业CSV
        generateFeaturedMajorCSV(dataPath, csvPath);
        
        // 6. 生成专业组-专业关联表CSV
        generateMajorGroupCSV(dataPath, csvPath);
        
        System.out.println("-".repeat(80));
        System.out.println("核心CSV文件生成完成！");
        System.out.println("生成的文件：");
        System.out.println("  - cvs/admission_data.csv");
        System.out.println("  - cvs/score_distribution.csv");
        System.out.println("  - cvs/university_info.csv");
        System.out.println("  - cvs/major_info.csv");
        System.out.println("  - cvs/featured_major.csv");
        System.out.println("  - cvs/major_group.csv");
        System.out.println("\n提示：这些CSV文件可直接导入到PostgreSQL数据库");
    }
    
    private static void generateAdmissionDataCSV(Path dataPath, Path csvPath) throws IOException {
        Path csvFile = csvPath.resolve("admission_data.csv");
        try (BufferedWriter writer = Files.newBufferedWriter(csvFile, java.nio.charset.StandardCharsets.UTF_8)) {
            // 写入表头（匹配新表结构）
            writer.write("year,batch,category,university_code,university_name,major_group_code,major_code,major_name,plan_count,min_score,max_score,avg_score,min_ranking,max_ranking,remark");
            writer.newLine();
            
            // 处理投档情况文件
            Files.walk(dataPath)
                .filter(Files::isRegularFile)
                .filter(file -> file.toString().toLowerCase().endsWith(".xlsx") || 
                              file.toString().toLowerCase().endsWith(".xls"))
                .filter(file -> file.getFileName().toString().contains("投档情况"))
                .forEach(excelFile -> {
                    try {
                        processAdmissionExcel(excelFile, writer);
                    } catch (Exception e) {
                        System.err.println("处理投档文件失败: " + excelFile.getFileName() + " - " + e.getMessage());
                    }
                });
        }
        System.out.println("生成: admission_data.csv");
    }
    
    private static void processAdmissionExcel(Path excelFile, BufferedWriter writer) throws IOException {
        try (FileInputStream fis = new FileInputStream(excelFile.toFile());
             Workbook workbook = new XSSFWorkbook(fis)) {
            
            Sheet sheet = workbook.getSheetAt(0);
            String fileName = excelFile.getFileName().toString();
            
            // 从文件名提取信息
            int year = extractYear(fileName);
            String batch = extractBatch(fileName);
            String category = extractCategory(fileName);
            
            // 跳过表头，从第二行开始
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                
                try {
                    String universityCode = getCellValueAsString(row.getCell(0));
                    String universityName = getCellValueAsString(row.getCell(1));
                    String majorGroupCode = getCellValueAsString(row.getCell(2));
                    String planCount = getCellValueAsString(row.getCell(3));
                    String admissionScore = getCellValueAsString(row.getCell(5));
                    String admissionRank = getCellValueAsString(row.getCell(6));
                    
                    // 跳过非数据行
                    if (universityCode.isEmpty() || universityName.isEmpty() || 
                        universityCode.contains("院校代码") || universityCode.contains("院校") ||
                        universityName.contains("院校名称") || universityName.contains("名称") ||
                        majorGroupCode.contains("专业组") || universityCode.contains("SUBTOTAL")) {
                        continue;
                    }
                    
                    // 确保universityCode是数字（真正的院校代码）
                    if (!universityCode.matches("\\d+")) {
                        continue;
                    }
                    
                    // 转换数据格式：admission_score作为min_score和avg_score
                    String minScore = cleanScoreValue(admissionScore);
                    String maxScore = cleanScoreValue(admissionScore);
                    String avgScore = cleanScoreValue(admissionScore);
                    String minRanking = cleanRankingValue(admissionRank);
                    String maxRanking = cleanRankingValue(admissionRank);
                    String majorCode = "";
                    String majorName = "";
                    String remark = year + "年" + batch + category + "类投档数据";
                    
                    // 写入CSV行
                    writer.write(String.format("%d,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s",
                            year, batch, category, universityCode, universityName, 
                            majorGroupCode, majorCode, majorName, planCount, 
                            minScore, maxScore, avgScore, minRanking, maxRanking, remark));
                    writer.newLine();
                } catch (Exception e) {
                    // 跳过格式不正确的行
                }
            }
        }
    }
    
    private static String cleanScoreValue(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        // 移除"以上"、"以下"等文字
        String cleaned = value.replace("以上", "").replace("以下", "").replace("左右", "");
        // 只保留数字
        StringBuilder sb = new StringBuilder();
        for (char c : cleaned.toCharArray()) {
            if (Character.isDigit(c)) {
                sb.append(c);
            }
        }
        return sb.toString();
    }
    
    private static String cleanRankingValue(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        // 只保留数字
        StringBuilder sb = new StringBuilder();
        for (char c : value.toCharArray()) {
            if (Character.isDigit(c)) {
                sb.append(c);
            }
        }
        return sb.toString();
    }
    
    private static void generateScoreDistributionCSV(Path dataPath, Path csvPath) throws IOException {
        Path csvFile = csvPath.resolve("score_distribution.csv");
        try (BufferedWriter writer = Files.newBufferedWriter(csvFile, java.nio.charset.StandardCharsets.UTF_8)) {
            // 写入表头（匹配新表结构）
            writer.write("year,category,score,bachelor_count,bachelor_cumulative,college_count,college_cumulative,remark");
            writer.newLine();
            
            // 处理一分一段表文件
            Files.walk(dataPath)
                .filter(Files::isRegularFile)
                .filter(file -> file.toString().toLowerCase().endsWith(".xlsx") || 
                              file.toString().toLowerCase().endsWith(".xls"))
                .filter(file -> file.getFileName().toString().contains("一分一段") || 
                              file.getFileName().toString().contains("分数段"))
                .forEach(excelFile -> {
                    try {
                        processScoreExcel(excelFile, writer);
                    } catch (Exception e) {
                        System.err.println("处理一分一段表失败: " + excelFile.getFileName() + " - " + e.getMessage());
                    }
                });
        }
        System.out.println("生成: score_distribution.csv");
    }
    
    private static void processScoreExcel(Path excelFile, BufferedWriter writer) throws IOException {
        try (FileInputStream fis = new FileInputStream(excelFile.toFile());
             Workbook workbook = new XSSFWorkbook(fis)) {
            
            Sheet sheet = workbook.getSheetAt(0);
            String fileName = excelFile.getFileName().toString();
            
            // 从文件名提取信息
            int year = extractYear(fileName);
            String category = extractCategory(fileName);
            
            // 跳过表头，从第二行开始
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                
                try {
                    String scoreRaw = getCellValueAsString(row.getCell(0));
                    String bachelorCount = getCellValueAsString(row.getCell(1));
                    String bachelorCumulative = getCellValueAsString(row.getCell(2));
                    String collegeCount = getCellValueAsString(row.getCell(3));
                    String collegeCumulative = getCellValueAsString(row.getCell(4));
                    String remark = year + "年" + category + "类分数分布";
                    
                    // 清理分数值，只保留数字
                    String score = cleanScoreValue(scoreRaw);
                    
                    // 跳过非数据行
                    if (score.isEmpty() || scoreRaw.contains("文化总分") || scoreRaw.contains("合成总分") || scoreRaw.contains("分数段")) {
                        continue;
                    }
                    
                    // 跳过包含表头信息的行
                    if (bachelorCount.contains("分数段人数") || bachelorCumulative.contains("累计人数")) {
                        continue;
                    }
                    
                    // 确保分数是有效的数字
                    if (!score.matches("\\d+")) {
                        continue;
                    }
                    
                    // 写入CSV行
                    writer.write(String.format("%d,%s,%s,%s,%s,%s,%s,%s",
                            year, category, score, bachelorCount, bachelorCumulative, collegeCount, collegeCumulative, remark));
                    writer.newLine();
                } catch (Exception e) {
                    // 跳过格式不正确的行
                }
            }
        }
    }
    
    private static void generateUniversityInfoCSV(Path dataPath, Path csvPath) throws IOException {
        Path csvFile = csvPath.resolve("university_info.csv");
        try (BufferedWriter writer = Files.newBufferedWriter(csvFile, java.nio.charset.StandardCharsets.UTF_8)) {
            // 写入表头（匹配新表结构）
            writer.write("university_code,university_name,province,city,level,type,is_985,is_211,is_double_first_class,website,address,remark");
            writer.newLine();
            
            // 处理高校信息文件
            Path universityFile = dataPath.resolve("绝密报考-全国本科专科高校清单完整版Excel表格(截至2023年6月15日).xlsx");
            if (Files.exists(universityFile)) {
                processUniversityExcel(universityFile, writer);
            }
        }
        System.out.println("生成: university_info.csv");
    }
    
    private static void processUniversityExcel(Path excelFile, BufferedWriter writer) throws IOException {
        try (FileInputStream fis = new FileInputStream(excelFile.toFile());
             Workbook workbook = new XSSFWorkbook(fis)) {
            
            Sheet sheet = workbook.getSheetAt(0);
            
            for (int i = 0; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                
                try {
                    String col0 = getCellValueAsString(row.getCell(0));
                    String col1 = getCellValueAsString(row.getCell(1));
                    
                    if (col0.contains("序号") || col0.contains("SUBTOTAL") || col0.contains("全国普通高等学校") || col0.contains("（")) {
                        continue;
                    }
                    
                    if (col0.isEmpty() && col1.isEmpty()) {
                        continue;
                    }
                    
                    String universityCode = getCellValueAsString(row.getCell(2));
                    String universityName = col1;
                    String province = getCellValueAsString(row.getCell(4));
                    String city = getCellValueAsString(row.getCell(5));
                    String level = getCellValueAsString(row.getCell(6));
                    String type = getCellValueAsString(row.getCell(10));
                    String is985Str = getCellValueAsString(row.getCell(8));
                    String isDoubleFirstClassStr = getCellValueAsString(row.getCell(9));
                    
                    if (universityName.isEmpty() || province.isEmpty()) {
                        continue;
                    }
                    
                    String is985Bool = is985Str.contains("985") ? "true" : "false";
                    String is211Bool = is985Str.contains("211") ? "true" : "false";
                    String isDoubleFirstClassBool = isDoubleFirstClassStr.contains("一流") ? "true" : "false";
                    
                    String website = "";
                    String address = "";
                    String remark = isDoubleFirstClassStr;
                    
                    writer.write(String.format("%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s",
                            universityCode, universityName, province, city, level, type, 
                            is985Bool, is211Bool, isDoubleFirstClassBool, website, address, remark));
                    writer.newLine();
                } catch (Exception e) {
                    // 跳过格式不正确的行
                }
            }
        }
    }
    
    private static void generateMajorInfoCSV(Path dataPath, Path csvPath) throws IOException {
        Path csvFile = csvPath.resolve("major_info.csv");
        try (BufferedWriter writer = Files.newBufferedWriter(csvFile, java.nio.charset.StandardCharsets.UTF_8)) {
            // 写入表头（匹配新表结构）
            writer.write("major_code,major_name,category,major_class,degree_type,duration,remark");
            writer.newLine();
            
            // 处理专业目录文件
            Path majorFile = dataPath.resolve("绝密报考-普通高等学校本科专业目录（2023年完整版）.xlsx");
            if (Files.exists(majorFile)) {
                processMajorExcel(majorFile, writer);
            }
        }
        System.out.println("生成: major_info.csv");
    }
    
    private static void processMajorExcel(Path excelFile, BufferedWriter writer) throws IOException {
        try (FileInputStream fis = new FileInputStream(excelFile.toFile());
             Workbook workbook = new XSSFWorkbook(fis)) {
            
            Sheet sheet = workbook.getSheetAt(0);
            
            // 跳过表头，从第二行开始
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                
                try {
                    // 专业目录文件的格式可能不同，尝试不同的列索引
                    String majorCode = "";
                    String majorName = "";
                    String category = "";
                    String majorClass = "";
                    String degreeType = "";
                    String duration = "4";
                    String remark = "";
                    
                    // 尝试获取不同列的数据
                    if (row.getCell(5) != null) {
                        majorCode = getCellValueAsString(row.getCell(5));
                    }
                    if (row.getCell(6) != null) {
                        majorName = getCellValueAsString(row.getCell(6));
                    }
                    if (row.getCell(2) != null) {
                        category = getCellValueAsString(row.getCell(2));
                    }
                    if (row.getCell(3) != null) {
                        majorClass = getCellValueAsString(row.getCell(3));
                    }
                    
                    // 跳过非数据行
                    if (majorCode.isEmpty() || majorName.isEmpty()) {
                        continue;
                    }
                    
                    // 跳过表头信息和SUBTOTAL行
                    if (majorCode.contains("专业代码") || majorName.contains("专业名称") || majorCode.contains("SUBTOTAL")) {
                        continue;
                    }
                    
                    // 写入CSV行
                    writer.write(String.format("%s,%s,%s,%s,%s,%s,%s",
                            majorCode, majorName, category, majorClass, degreeType, duration, remark));
                    writer.newLine();
                } catch (Exception e) {
                    // 跳过格式不正确的行
                }
            }
        }
    }
    
    private static void generateFeaturedMajorCSV(Path dataPath, Path csvPath) throws IOException {
        Path csvFile = csvPath.resolve("featured_major.csv");
        try (BufferedWriter writer = Files.newBufferedWriter(csvFile, java.nio.charset.StandardCharsets.UTF_8)) {
            // 写入表头（匹配新表结构）
            writer.write("university_code,university_name,major_code,major_name,is_national_feature,remark");
            writer.newLine();
            
            // 处理特色专业文件
            Path featuredFile = dataPath.resolve("特色专业_2021.xlsx");
            if (Files.exists(featuredFile)) {
                processFeaturedExcel(featuredFile, writer);
            }
        }
        System.out.println("生成: featured_major.csv");
    }
    
    private static void processFeaturedExcel(Path excelFile, BufferedWriter writer) throws IOException {
        try (FileInputStream fis = new FileInputStream(excelFile.toFile());
             Workbook workbook = new XSSFWorkbook(fis)) {
            
            Sheet sheet = workbook.getSheetAt(0);
            
            // 跳过表头，从第二行开始
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                
                try {
                    String universityName = getCellValueAsString(row.getCell(0));
                    String majorName = getCellValueAsString(row.getCell(1));
                    String isNationalFeature = getCellValueAsString(row.getCell(8));
                    
                    // 转换布尔值
                    String isNationalFeatureBool = !isNationalFeature.isEmpty() ? "true" : "false";
                    
                    // 其他字段
                    String universityCode = "";
                    String majorCode = "";
                    String remark = "";
                    
                    // 写入CSV行
                    writer.write(String.format("%s,%s,%s,%s,%s,%s",
                            universityCode, universityName, majorCode, majorName, isNationalFeatureBool, remark));
                    writer.newLine();
                } catch (Exception e) {
                    // 跳过格式不正确的行
                }
            }
        }
    }
    
    private static int extractYear(String fileName) {
        if (fileName.contains("2024")) return 2024;
        if (fileName.contains("2023")) return 2023;
        if (fileName.contains("2022")) return 2022;
        if (fileName.contains("2021")) return 2021;
        return 2024;
    }
    
    private static String extractBatch(String fileName) {
        if (fileName.contains("本科")) return "本科";
        if (fileName.contains("专科")) return "专科";
        return "本科";
    }
    
    private static String extractCategory(String fileName) {
        if (fileName.contains("历史")) return "历史";
        if (fileName.contains("物理")) return "物理";
        return "历史";
    }
    
    private static String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return "";
        }
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim().replace(",", " ");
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
    
    private static void generateMajorGroupCSV(Path dataPath, Path csvPath) throws IOException {
        Path csvFile = csvPath.resolve("major_group.csv");
        try (BufferedWriter writer = Files.newBufferedWriter(csvFile, java.nio.charset.StandardCharsets.UTF_8)) {
            writer.write("year,category,batch,university_code,university_name,major_group_code,subject_requirement,major_code,major_name,plan_count,tuition,duration,remark");
            writer.newLine();
            
            Files.walk(dataPath)
                .filter(Files::isRegularFile)
                .filter(file -> file.toString().toLowerCase().endsWith(".xlsx") || 
                              file.toString().toLowerCase().endsWith(".xls"))
                .filter(file -> file.getFileName().toString().contains("招生计划"))
                .forEach(excelFile -> {
                    try {
                        processEnrollmentPlanExcel(excelFile, writer);
                    } catch (Exception e) {
                        System.err.println("处理文件失败: " + excelFile.getFileName());
                        e.printStackTrace();
                    }
                });
        }
        System.out.println("生成: major_group.csv");
    }
    
    private static void processEnrollmentPlanExcel(Path excelFile, BufferedWriter writer) throws IOException {
        int year = extractYear(excelFile.getFileName().toString());
        
        try (FileInputStream fis = new FileInputStream(excelFile.toFile());
             Workbook workbook = new XSSFWorkbook(fis)) {
            
            Sheet sheet = workbook.getSheetAt(0);
            
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                
                try {
                    String category = getCellValueAsString(row.getCell(0));
                    String batch = getCellValueAsString(row.getCell(1));
                    String universityCode = getCellValueAsString(row.getCell(2));
                    String universityName = getCellValueAsString(row.getCell(3));
                    String majorGroupCode = getCellValueAsString(row.getCell(4));
                    String subjectRequirement = getCellValueAsString(row.getCell(5));
                    String majorCode = getCellValueAsString(row.getCell(6));
                    String majorName = getCellValueAsString(row.getCell(7));
                    String remark = getCellValueAsString(row.getCell(8));
                    String planCountStr = getCellValueAsString(row.getCell(9));
                    String tuition = getCellValueAsString(row.getCell(10));
                    String durationStr = getCellValueAsString(row.getCell(11));
                    
                    if (universityCode.isEmpty() || universityName.isEmpty()) {
                        continue;
                    }
                    
                    if (universityCode.contains("院校代码") || universityName.contains("院校名称")) {
                        continue;
                    }
                    
                    Integer planCount = null;
                    if (!planCountStr.isEmpty()) {
                        try {
                            planCount = Integer.parseInt(planCountStr);
                        } catch (Exception e) {
                        }
                    }
                    
                    Integer duration = null;
                    if (!durationStr.isEmpty()) {
                        try {
                            duration = Integer.parseInt(durationStr);
                        } catch (Exception e) {
                        }
                    }
                    
                    writer.write(String.format("%d,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s",
                            year,
                            escapeCSV(category),
                            escapeCSV(batch),
                            escapeCSV(universityCode),
                            escapeCSV(universityName),
                            escapeCSV(majorGroupCode),
                            escapeCSV(subjectRequirement),
                            escapeCSV(majorCode),
                            escapeCSV(majorName),
                            planCount != null ? planCount : "",
                            escapeCSV(tuition),
                            duration != null ? duration : "",
                            escapeCSV(remark)));
                    writer.newLine();
                } catch (Exception e) {
                }
            }
        }
    }
    
    private static String escapeCSV(String value) {
        if (value == null) return "";
        String escaped = value.replace("\"", "\"\"");
        if (escaped.contains(",") || escaped.contains("\"") || escaped.contains("\n")) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }
}
