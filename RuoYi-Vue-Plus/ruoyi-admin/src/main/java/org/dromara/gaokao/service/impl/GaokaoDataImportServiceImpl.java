package org.dromara.gaokao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.gaokao.domain.GaokaoMajorGroup;
import org.dromara.gaokao.mapper.GaokaoMajorGroupMapper;
import org.dromara.gaokao.service.GaokaoDataImportService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@RequiredArgsConstructor
@Service
public class GaokaoDataImportServiceImpl implements GaokaoDataImportService {

    private final GaokaoMajorGroupMapper majorGroupMapper;

    private static final Pattern CATEGORY_PATTERN = Pattern.compile("普通类\\((物理|历史)\\)");

    @Override
    @Transactional
    public int importMajorGroupFromCsv() {
        String[] tryPaths = {
            "c:/Workspace/JavaProjects/GaoKaoRecSys/GaoKaoRecSys/data/cvs/major_group.csv",
            "../../data/cvs/major_group.csv",
            "../data/cvs/major_group.csv",
            "data/cvs/major_group.csv"
        };
        File csvFile = null;
        for (String p : tryPaths) {
            File f = new File(p);
            if (f.exists()) {
                csvFile = f;
                break;
            }
        }
        if (csvFile == null) {
            log.error("CSV file not found, tried: {}", (Object) tryPaths);
            return -1;
        }

        log.info("Truncating gaokao_major_group...");
        majorGroupMapper.delete(new LambdaQueryWrapper<>());

        log.info("Reading CSV from: {}", csvFile.getAbsolutePath());
        int totalCount = 0;
        int year2023Count = 0;
        int year2024Count = 0;
        int skippedCount = 0;
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(csvFile.getAbsolutePath()))) {
            reader.readLine(); // skip header
            List<GaokaoMajorGroup> batch = new ArrayList<>(5000);
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] cols = parseCsvLine(line);
                if (cols.length < 13) continue;

                int year = parseIntSafe(cols[0]);

                GaokaoMajorGroup g;
                if (year == 2023) {
                    // 2023 has TWO formats:
                    // Standard: col[1] = "物理"/"历史"
                    //   → year,category,batch,univ_code,univ_name,major_group_code,
                    //     subject_req,major_code,major_name,plan_count,tuition,duration,remark
                    // Alternative: col[1] = 5-digit university code
                    //   → year,univ_code,univ_name,batch,category_detail,major_group_code,
                    //     major_code,major_name,remark/req,empty,duration,empty,plan_count
                    if ("物理".equals(cols[1]) || "历史".equals(cols[1])) {
                        g = parse2023StandardFormat(cols);
                    } else {
                        g = parse2023AlternativeFormat(cols);
                    }
                    year2023Count++;
                } else if (year == 2024) {
                    g = parse2024Format(cols);
                    year2024Count++;
                } else {
                    skippedCount++;
                    continue;
                }

                if (g != null) {
                    batch.add(g);
                    if (batch.size() >= 5000) {
                        majorGroupMapper.insertBatch(batch);
                        totalCount += batch.size();
                        batch.clear();
                    }
                }
            }
            if (!batch.isEmpty()) {
                majorGroupMapper.insertBatch(batch);
                totalCount += batch.size();
            }
        } catch (Exception e) {
            log.error("Failed to import CSV: {}", e.getMessage(), e);
            return -1;
        }

        log.info("Import complete. 2023: {}, 2024: {}, skipped: {}, total: {}",
            year2023Count, year2024Count, skippedCount, totalCount);
        return totalCount;
    }

    private GaokaoMajorGroup parse2023StandardFormat(String[] cols) {
        // year,category,batch,university_code,university_name,
        // major_group_code,subject_requirement,major_code,major_name,
        // plan_count,tuition,duration,remark
        GaokaoMajorGroup g = new GaokaoMajorGroup();
        g.setYear(parseIntSafe(cols[0]));
        g.setCategory(cols[1]);
        g.setBatch(cols[2]);
        g.setUniversityCode(cols[3]);
        g.setUniversityName(cols[4]);
        g.setMajorGroupCode(cols[5]);
        g.setSubjectRequirement(cols[6]);
        g.setMajorCode(cols[7]);
        g.setMajorName(cols[8]);
        g.setPlanCount(parseIntSafe(cols[9]));
        g.setTuition(cols[10]);
        g.setDuration(parseIntSafe(cols[11]));
        g.setRemark(cols[12]);
        return g;
    }

    private GaokaoMajorGroup parse2023AlternativeFormat(String[] cols) {
        // year(0),univ_code(1),univ_name(2),batch(3),categoryDetail(4),
        // major_group_code(5),major_code(6),major_name(7),remark(8),
        // empty(9),duration(10),empty(11),plan_count(12)
        GaokaoMajorGroup g = new GaokaoMajorGroup();
        g.setYear(parseIntSafe(cols[0]));
        g.setCategory(extractCategory(cols[4]));
        g.setBatch(cols[3]);
        g.setUniversityCode(cols[1]);
        g.setUniversityName(cols[2]);
        g.setMajorGroupCode(cols[5]);
        g.setMajorCode(cols[6]);
        g.setMajorName(cols[7]);
        g.setSubjectRequirement("");
        g.setPlanCount(parseIntSafe(cols[12]));
        g.setTuition(null);
        g.setDuration(parseIntSafe(cols[10]));
        g.setRemark(cols[8]);
        return g;
    }

    private GaokaoMajorGroup parse2024Format(String[] cols) {
        // year(0),yearDup(1),province(2),batch(3),categoryDetail(4),
        // university_code(5),university_name(6),major_group_code(7),major_code(8),
        // planCount(9-empty),subject_requirement(10),extraNum(11),major_name(12)
        GaokaoMajorGroup g = new GaokaoMajorGroup();
        g.setYear(parseIntSafe(cols[0]));
        g.setCategory(extractCategory(cols[4]));
        g.setBatch(cols[3]);
        g.setUniversityCode(cols[5]);
        g.setUniversityName(cols[6]);
        g.setMajorGroupCode(cols[7]);
        g.setSubjectRequirement(cols[10]);
        g.setMajorCode(cols[8]);
        g.setMajorName(cols[12]);
        g.setPlanCount(parseIntSafe(cols[9]));
        g.setTuition(null);
        g.setDuration(null);
        g.setRemark(cols[4]);
        return g;
    }

    private String extractCategory(String categoryDetail) {
        if (categoryDetail == null) return "";
        Matcher m = CATEGORY_PATTERN.matcher(categoryDetail);
        if (m.find()) {
            return m.group(1);
        }
        return categoryDetail;
    }

    private String[] parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        sb.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    sb.append(c);
                }
            } else {
                if (c == '"') {
                    inQuotes = true;
                } else if (c == ',') {
                    fields.add(sb.toString().trim());
                    sb.setLength(0);
                } else {
                    sb.append(c);
                }
            }
        }
        fields.add(sb.toString().trim());
        return fields.toArray(new String[0]);
    }

    private Integer parseIntSafe(String s) {
        if (s == null || s.isEmpty()) return null;
        try { return Integer.parseInt(s.trim()); } catch (NumberFormatException e) { return null; }
    }
}
