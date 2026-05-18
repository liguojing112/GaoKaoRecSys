package org.dromara.gaokao.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;

import java.io.File;
import java.io.StringReader;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;

/**
 * H2 数据库初始化器 - 纯 Java，零安装
 */
public class EmbeddedPostgresInitializer
    implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    private static final Logger log = LoggerFactory.getLogger(EmbeddedPostgresInitializer.class);

    @Override
    public void initialize(ConfigurableApplicationContext ctx) {
        try {
            initData();
        } catch (Exception e) {
            log.error("H2 init failed", e);
            throw new RuntimeException(e);
        }
    }

    private void initData() throws Exception {
        String url = "jdbc:h2:file:./data/gaokao;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;NON_KEYWORDS=YEAR,VALUE";
        try (Connection conn = DriverManager.getConnection(url, "sa", "");
             ResultSet rs = conn.createStatement().executeQuery(
                 "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE LOWER(TABLE_NAME) = 'gaokao_admission_data'")) {
            if (rs.next() && rs.getInt(1) > 0) {
                log.info("H2 database already initialized, skipping data import");
                return;
            }
        }

        File sqlFile = null;
        File dir = new File(System.getProperty("user.dir"));
        while (dir != null) {
            File f = new File(dir, "data/gaokao_h2.sql");
            if (f.exists()) { sqlFile = f; break; }
            dir = dir.getParentFile();
        }
        if (sqlFile == null) {
            log.warn("gaokao_h2.sql not found, skipping");
            return;
        }

        log.info("Loading {} ({} MB)...", sqlFile.getName(), sqlFile.length() / 1024 / 1024);
        String sql = Files.readString(sqlFile.toPath());
        sql = preprocessForH2(sql);

        // 写临时文件供 RunScript 使用
        File tmpFile = File.createTempFile("gaokao_h2_", ".sql");
        tmpFile.deleteOnExit();
        Files.writeString(tmpFile.toPath(), sql);

        log.info("Executing SQL script via RunScript...");
        try (Connection conn = DriverManager.getConnection(url, "sa", "")) {
            org.h2.tools.RunScript.execute(conn, new StringReader(sql));
        }
        tmpFile.delete();
        log.info("H2 database initialized successfully");

        // 执行 schema 迁移（即使表已存在也会运行）
        runMigrations(url);
    }

    private void runMigrations(String url) throws Exception {
        try (Connection conn = DriverManager.getConnection(url, "sa", "")) {
            // 迁移1: 添加 short_code 列（如果不存在）
            try {
                conn.createStatement().execute(
                    "ALTER TABLE gaokao_university_info ADD COLUMN IF NOT EXISTS short_code VARCHAR(5)");
                conn.createStatement().execute(
                    "UPDATE gaokao_university_info SET short_code = RIGHT(university_code, 5) WHERE short_code IS NULL");
                log.info("Migration: short_code column ensured");
            } catch (Exception e) {
                log.warn("Migration short_code: {}", e.getMessage());
            }

            // 迁移2: 为 role 3/4 补充一分一段表权限（分数分布/排位查询页面需要）
            try {
                conn.createStatement().execute(
                    "INSERT INTO sys_role_menu (role_id, menu_id) " +
                    "SELECT r.role_id, m.menu_id FROM sys_role r CROSS JOIN sys_menu m " +
                    "WHERE r.role_key IN ('test1', 'test2') AND m.menu_id IN (30001, 30005, 30119) " +
                    "AND NOT EXISTS (SELECT 1 FROM sys_role_menu rm WHERE rm.role_id = r.role_id AND rm.menu_id = m.menu_id)");
                log.info("Migration: score-distribution menu permissions ensured");
            } catch (Exception e) {
                log.warn("Migration permissions: {}", e.getMessage());
            }
        }
    }

    private String preprocessForH2(String sql) {
        sql = sql.replace("\r\n", "\n").replace("\r", "\n");
        return sql;
    }
}
