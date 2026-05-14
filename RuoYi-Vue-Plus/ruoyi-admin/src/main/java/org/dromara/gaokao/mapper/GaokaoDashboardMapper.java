package org.dromara.gaokao.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.dromara.gaokao.domain.vo.HotUniversityVo;

import java.util.List;
import java.util.Map;

/**
 * 仪表盘数据Mapper
 */
@Mapper
public interface GaokaoDashboardMapper {

    /**
     * 获取高校数量
     */
    @Select("SELECT COUNT(*) FROM gaokao_university_info")
    Long selectUniversityCount();

    /**
     * 获取专业数量
     */
    @Select("SELECT COUNT(*) FROM gaokao_major_info")
    Long selectMajorCount();

    /**
     * 获取投档数据数量
     */
    @Select("SELECT COUNT(*) FROM gaokao_admission_data")
    Long selectAdmissionCount();

    /**
     * 获取用户数量
     */
    @Select("SELECT COUNT(*) FROM sys_user WHERE del_flag = '0'")
    Long selectUserCount();

    /**
     * 获取热门高校Top10（按985/211/双一流优先，然后按录取分数排序）
     */
    /**
     * 从专业组表回填专业名称和代码到投档数据表
     */
    @Update("UPDATE gaokao_admission_data ad SET " +
            "major_code = mg.major_code, " +
            "major_name = mg.major_name " +
            "FROM gaokao_major_group mg " +
            "WHERE ad.university_code = mg.university_code " +
            "AND ad.major_group_code = mg.major_group_code " +
            "AND ad.year = mg.year " +
            "AND ad.category = mg.category " +
            "AND ad.batch = mg.batch " +
            "AND (ad.major_name IS NULL OR ad.major_name = '')")
    int backfillMajorInfo();

    @Select("SELECT " +
            "  ui.university_code as universityCode, " +
            "  ui.university_name as universityName, " +
            "  ui.level, " +
            "  ui.type, " +
            "  MIN(ad.min_score) as minScore " +
            "FROM gaokao_university_info ui " +
            "LEFT JOIN gaokao_admission_data ad ON RIGHT(ui.university_code, 5) = ad.university_code " +
            "WHERE ui.level = '本科' " +
            "GROUP BY ui.university_code, ui.university_name, ui.level, ui.type, " +
            "  ui.is_985, ui.is_211, ui.is_double_first_class " +
            "ORDER BY " +
            "  (CASE WHEN ui.is_985 = true THEN 3 WHEN ui.is_211 = true THEN 2 WHEN ui.is_double_first_class = true THEN 1 ELSE 0 END) DESC, " +
            "  MIN(ad.min_score) DESC " +
            "LIMIT 10")
    List<HotUniversityVo> selectHotUniversities();

    /**
     * 获取高校类型分布统计（合并独立学院和近似类型，null归"未分类"）
     */
    @Select("WITH normalized AS (" +
            "  SELECT " +
            "    CASE " +
            "      WHEN type IS NULL OR type = '' THEN '未分类' " +
            "      WHEN type IN ('医学类', '医科(军事)') THEN '医药类' " +
            "      WHEN type IN ('农业类') THEN '农林类' " +
            "      WHEN type IN ('应用型', '师范(综合)类', '理工(多科性)', '财经政法类') THEN '综合类' " +
            "      WHEN type IN ('航空航天类', '环境类', '工科', '新工科') THEN '理工类' " +
            "      WHEN type IN ('电影技术类') THEN '艺术类' " +
            "      WHEN type LIKE '%医学%独立学院%' THEN '医药类' " +
            "      WHEN type LIKE '%医药%独立学院%' THEN '医药类' " +
            "      WHEN type LIKE '%旅游%' THEN '未分类' " +
            "      WHEN type LIKE '%消防救援%' THEN '未分类' " +
            "      WHEN type LIKE '%独立学院%' THEN REPLACE(type, '独立学院', '') " +
            "      ELSE type " +
            "    END as type_name " +
            "  FROM gaokao_university_info" +
            "  WHERE level = '本科'" +
            ") " +
            "SELECT type_name as name, COUNT(*) as value " +
            "FROM normalized " +
            "GROUP BY type_name " +
            "ORDER BY value DESC")
    List<Map<String, Object>> selectTypeDistribution();
}
