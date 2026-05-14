package org.dromara.gaokao.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.util.ArrayList;

/**
 * H2 数据库初始化器 - 纯 Java，零安装
 */
public class EmbeddedPostgresInitializer
    implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    private static final Logger log = LoggerFactory.getLogger(EmbeddedPostgresInitializer.class);

    @Override
    public void initialize(ConfigurableApplicationContext ctx) {
        try {
            // H2 自动创建，只需检查并初始化表数据
            initData();
        } catch (Exception e) {
            log.error("H2 init failed", e);
            throw new RuntimeException(e);
        }
    }

    private void initData() throws Exception {
        String url = "jdbc:h2:file:./data/gaokao;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE";
        try (Connection conn = DriverManager.getConnection(url, "sa", "");
             ResultSet rs = conn.createStatement().executeQuery(
                 "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = 'GAOKAO_ADMISSION_DATA'")) {
            if (rs.next() && rs.getInt(1) > 0) {
                log.info("H2 database already initialized, skipping data import");
                return;
            }
        }

        // 向上搜索 gaokao_h2.sql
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
        String sql = new String(java.nio.file.Files.readAllBytes(sqlFile.toPath()));

        // 按分号分割并执行
        var stmts = splitSql(sql);
        log.info("Executing {} statements...", stmts.size());
        try (Connection conn = DriverManager.getConnection(url, "sa", "");
             var stmt = conn.createStatement()) {
            for (int i = 0; i < stmts.size(); i++) {
                String s = stmts.get(i).trim();
                if (s.isEmpty()) continue;
                try {
                    stmt.execute(s);
                } catch (Exception e) {
                    log.error("SQL #{} failed: {}", i, s.substring(0, Math.min(100, s.length())));
                    throw e;
                }
            }
        }
        log.info("H2 database initialized successfully");
    }

    private ArrayList<String> splitSql(String sql) {
        var list = new ArrayList<String>();
        int start = 0, depth = 0;
        String tag = null;
        boolean inString = false, inLine = false;
        for (int i = 0; i < sql.length(); i++) {
            char c = sql.charAt(i);
            if (inLine) { if (c == '\n') inLine = false; continue; }
            if (inString) {
                if (c == '\'') { if (i + 1 < sql.length() && sql.charAt(i + 1) == '\'') i++; else inString = false; }
                continue;
            }
            if (c == '-' && i + 1 < sql.length() && sql.charAt(i + 1) == '-' && depth == 0) { inLine = true; i++; continue; }
            if (c == '\'' && depth == 0) { inString = true; continue; }
            if (c == '$' && depth == 0) {
                int e = sql.indexOf('$', i + 1);
                if (e > i) { depth++; tag = sql.substring(i, e + 1); i = e; continue; }
            }
            if (c == '$' && depth > 0) {
                int e = sql.indexOf('$', i + 1);
                if (e > i) {
                    String t = sql.substring(i, e + 1);
                    if (t.equals(tag)) { depth--; tag = null; }
                    i = e; continue;
                }
            }
            if (c == ';' && depth == 0) {
                list.add(sql.substring(start, i + 1));
                start = i + 1;
            }
        }
        String last = sql.substring(start).trim();
        if (!last.isEmpty()) list.add(last);
        return list;
    }
}
