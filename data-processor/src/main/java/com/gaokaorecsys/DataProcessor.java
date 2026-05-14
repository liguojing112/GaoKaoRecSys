package com.gaokaorecsys;

public class DataProcessor {
    
    public static void main(String[] args) {
        try {
            System.out.println("=".repeat(80));
            System.out.println("高考志愿推荐系统 - 数据处理程序");
            System.out.println("=".repeat(80));
            
            if (args.length > 0 && args[0].equals("analyze")) {
                DataAnalyzer.analyzeDataFiles();
            } else if (args.length > 0 && args[0].equals("convert")) {
                System.out.println("\n" + "=".repeat(80));
                System.out.println("开始转换数据为CSV格式...");
                System.out.println("=".repeat(80));
                DataCleaner.cleanAndConvertToCSV();
                
                System.out.println("\n" + "=".repeat(80));
                System.out.println("CSV转换完成！");
                System.out.println("=".repeat(80));
                System.out.println("CSV文件已生成在 g:\\waibao\\GaoKaoRecSys\\data 目录");
                System.out.println("提示：CSV文件可直接导入到PostgreSQL数据库");
            } else if (args.length > 0 && args[0].equals("generate")) {
                System.out.println("\n" + "=".repeat(80));
                System.out.println("开始生成核心CSV文件...");
                System.out.println("=".repeat(80));
                CSVGenerator.generateCoreCSVFiles();
                
                System.out.println("\n" + "=".repeat(80));
                System.out.println("核心CSV文件生成完成！");
                System.out.println("=".repeat(80));
                System.out.println("CSV文件已生成在 g:\\waibao\\GaoKaoRecSys\\data\\cvs 目录");
                System.out.println("提示：这些CSV文件可直接导入到PostgreSQL数据库");
                System.out.println("提示：生成的文件包括：cvs/admission_data.csv, cvs/score_distribution.csv, cvs/university_info.csv, cvs/major_info.csv, cvs/featured_major.csv");
            } else {
                System.out.println("\n" + "=".repeat(80));
                System.out.println("开始数据筛选...");
                System.out.println("=".repeat(80));
                DataFilter.filterGuangdongData();
                
                System.out.println("\n" + "=".repeat(80));
                System.out.println("开始查看数据文件内容...");
                System.out.println("=".repeat(80));
                DataViewer.viewDataFiles();
                
                System.out.println("\n" + "=".repeat(80));
                System.out.println("开始生成核心CSV文件...");
                System.out.println("=".repeat(80));
                CSVGenerator.generateCoreCSVFiles();
                
                System.out.println("\n" + "=".repeat(80));
                System.out.println("数据处理完成！");
                System.out.println("=".repeat(80));
                System.out.println("注意：数据已复制到 g:\\waibao\\GaoKaoRecSys\\data 目录");
                System.out.println("数据格式：Excel文件和核心CSV文件（CSV文件在cvs子目录中）");
                System.out.println("\n提示：运行 'java -jar xxx.jar analyze' 可以分析数据结构");
                System.out.println("提示：运行 'java -jar xxx.jar convert' 可以执行单个文件CSV转换");
                System.out.println("提示：运行 'java -jar xxx.jar generate' 可以生成核心CSV文件");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}