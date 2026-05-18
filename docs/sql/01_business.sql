-- 高考志愿推荐系统 - 业务表建表SQL
-- 版本: 1.2
-- 日期: 2026-04-04
-- PostgreSQL版本
-- 说明：已添加Ruoyi-Vue-Plus多租户字段和分析物化视图

-- =============================================
-- 1. 清除已存在的对象
-- =============================================

-- 先删除物化视图
DROP MATERIALIZED VIEW IF EXISTS mv_university_ranking;
DROP MATERIALIZED VIEW IF EXISTS mv_admission_trend;
DROP MATERIALIZED VIEW IF EXISTS mv_major_hotspot;

-- 删除函数
DROP FUNCTION IF EXISTS refresh_analytics_mviews();

-- 删除表（使用CASCADE级联删除依赖对象）
DROP TABLE IF EXISTS gaokao_volunteer_detail CASCADE;
DROP TABLE IF EXISTS gaokao_volunteer_plan CASCADE;
DROP TABLE IF EXISTS gaokao_user_preference CASCADE;
DROP TABLE IF EXISTS gaokao_featured_major CASCADE;
DROP TABLE IF EXISTS gaokao_score_distribution CASCADE;
DROP TABLE IF EXISTS gaokao_major_info CASCADE;
DROP TABLE IF EXISTS gaokao_university_info CASCADE;
DROP TABLE IF EXISTS gaokao_admission_data CASCADE;

-- =============================================
-- 2. 创建业务表
-- =============================================

-- 2.1 投档情况表
CREATE TABLE gaokao_admission_data (
    id BIGSERIAL PRIMARY KEY,
    year INTEGER NOT NULL, -- 年份
    batch VARCHAR(50) NOT NULL, -- 批次：本科/专科
    category VARCHAR(50) NOT NULL, -- 科类：历史/物理
    university_code VARCHAR(20) NOT NULL, -- 院校代码
    university_name VARCHAR(255) NOT NULL, -- 院校名称
    major_group_code VARCHAR(50), -- 专业组代码
    major_code VARCHAR(50), -- 专业代码
    major_name VARCHAR(255), -- 专业名称
    plan_count INTEGER, -- 计划数
    min_score INTEGER, -- 最低分
    max_score INTEGER, -- 最高分
    avg_score DECIMAL(10,2), -- 平均分
    min_ranking INTEGER, -- 最低排名
    max_ranking INTEGER, -- 最高排名
    remark VARCHAR(500), -- 备注
    tenant_id BIGINT, -- 租户ID
    create_dept BIGINT, -- 创建部门ID
    create_by BIGINT, -- 创建者ID
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_by BIGINT, -- 更新者ID
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 创建索引
CREATE INDEX idx_admission_year ON gaokao_admission_data(year);
CREATE INDEX idx_admission_category ON gaokao_admission_data(category);
CREATE INDEX idx_admission_university ON gaokao_admission_data(university_code);
CREATE INDEX idx_admission_tenant ON gaokao_admission_data(tenant_id);
CREATE INDEX idx_admission_cat_batch_score ON gaokao_admission_data(category, batch, min_score);

-- 2.2 高校信息表
CREATE TABLE gaokao_university_info (
    id BIGSERIAL PRIMARY KEY,
    university_code VARCHAR(20) NOT NULL, -- 院校代码
    university_name VARCHAR(255) NOT NULL, -- 院校名称
    province VARCHAR(100) NOT NULL, -- 所在省
    city VARCHAR(100), -- 所在城市
    level VARCHAR(50), -- 办学层次
    type VARCHAR(50), -- 办学类型
    is_985 BOOLEAN DEFAULT FALSE, -- 是否985
    is_211 BOOLEAN DEFAULT FALSE, -- 是否211
    is_double_first_class BOOLEAN DEFAULT FALSE, -- 是否双一流
    website VARCHAR(255), -- 官网
    address VARCHAR(500), -- 地址
    remark VARCHAR(500), -- 备注
    tenant_id BIGINT, -- 租户ID
    create_dept BIGINT, -- 创建部门ID
    create_by BIGINT, -- 创建者ID
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_by BIGINT, -- 更新者ID
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 创建索引
CREATE INDEX idx_university_code ON gaokao_university_info(university_code);
CREATE INDEX idx_university_name ON gaokao_university_info(university_name);
CREATE INDEX idx_university_province ON gaokao_university_info(province);
CREATE INDEX idx_university_tenant ON gaokao_university_info(tenant_id);
ALTER TABLE gaokao_university_info ADD COLUMN IF NOT EXISTS short_code VARCHAR(5);
UPDATE gaokao_university_info SET short_code = RIGHT(university_code, 5);
CREATE INDEX IF NOT EXISTS idx_uni_short_code ON gaokao_university_info(short_code);

-- 2.3 专业信息表
CREATE TABLE gaokao_major_info (
    id BIGSERIAL PRIMARY KEY,
    major_code VARCHAR(20) NOT NULL, -- 专业代码
    major_name VARCHAR(255) NOT NULL, -- 专业名称
    category VARCHAR(100) NOT NULL, -- 门类
    major_class VARCHAR(100) NOT NULL, -- 专业类
    duration INTEGER, -- 学制
    degree_type VARCHAR(100), -- 授予学位
    remark VARCHAR(500), -- 备注
    tenant_id BIGINT, -- 租户ID
    create_dept BIGINT, -- 创建部门ID
    create_by BIGINT, -- 创建者ID
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_by BIGINT, -- 更新者ID
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 创建索引
CREATE INDEX idx_major_code ON gaokao_major_info(major_code);
CREATE INDEX idx_major_name ON gaokao_major_info(major_name);
CREATE INDEX idx_major_category ON gaokao_major_info(category);
CREATE INDEX idx_major_tenant ON gaokao_major_info(tenant_id);

-- 2.4 专业组-专业关联表
CREATE TABLE gaokao_major_group (
    id BIGSERIAL PRIMARY KEY,
    year INTEGER NOT NULL, -- 年份
    category VARCHAR(50) NOT NULL, -- 科类：历史/物理
    batch VARCHAR(50), -- 批次
    university_code VARCHAR(20) NOT NULL, -- 院校代码
    university_name VARCHAR(255) NOT NULL, -- 院校名称
    major_group_code VARCHAR(50) NOT NULL, -- 专业组代码
    subject_requirement VARCHAR(255), -- 再选科目要求
    major_code VARCHAR(50), -- 专业代码
    major_name VARCHAR(255), -- 专业名称
    plan_count INTEGER, -- 计划人数
    tuition VARCHAR(100), -- 学费
    duration INTEGER, -- 学制
    remark VARCHAR(500), -- 备注
    tenant_id BIGINT, -- 租户ID
    create_dept BIGINT, -- 创建部门ID
    create_by BIGINT, -- 创建者ID
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_by BIGINT, -- 更新者ID
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 创建索引
CREATE INDEX idx_major_group_year ON gaokao_major_group(year);
CREATE INDEX idx_major_group_category ON gaokao_major_group(category);
CREATE INDEX idx_major_group_university ON gaokao_major_group(university_code);
CREATE INDEX idx_major_group_code ON gaokao_major_group(major_group_code);
CREATE INDEX idx_major_group_tenant ON gaokao_major_group(tenant_id);

-- 2.5 一分一段表
CREATE TABLE gaokao_score_distribution (
    id BIGSERIAL PRIMARY KEY,
    year INTEGER NOT NULL, -- 年份
    category VARCHAR(50) NOT NULL, -- 科类：历史/物理
    score INTEGER NOT NULL, -- 分数
    bachelor_count INTEGER, -- 本科人数
    bachelor_cumulative INTEGER, -- 本科累计人数
    college_count INTEGER, -- 专科人数
    college_cumulative INTEGER, -- 专科累计人数
    remark VARCHAR(500), -- 备注
    tenant_id BIGINT, -- 租户ID
    create_dept BIGINT, -- 创建部门ID
    create_by BIGINT, -- 创建者ID
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_by BIGINT, -- 更新者ID
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 创建索引
CREATE INDEX idx_score_year ON gaokao_score_distribution(year);
CREATE INDEX idx_score_category ON gaokao_score_distribution(category);
CREATE INDEX idx_score_score ON gaokao_score_distribution(score);
CREATE INDEX idx_score_tenant ON gaokao_score_distribution(tenant_id);

-- 2.6 特色专业表
CREATE TABLE gaokao_featured_major (
    id BIGSERIAL PRIMARY KEY,
    university_code VARCHAR(20), -- 院校代码
    university_name VARCHAR(255) NOT NULL, -- 院校名称
    major_code VARCHAR(20), -- 专业代码
    major_name VARCHAR(255) NOT NULL, -- 专业名称
    is_national_feature BOOLEAN DEFAULT FALSE, -- 是否国家特色
    remark VARCHAR(500), -- 备注
    tenant_id BIGINT, -- 租户ID
    create_dept BIGINT, -- 创建部门ID
    create_by BIGINT, -- 创建者ID
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_by BIGINT, -- 更新者ID
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 创建索引
CREATE INDEX idx_featured_university ON gaokao_featured_major(university_name);
CREATE INDEX idx_featured_major ON gaokao_featured_major(major_name);
CREATE INDEX idx_featured_tenant ON gaokao_featured_major(tenant_id);

-- 2.7 用户偏好表
CREATE TABLE gaokao_user_preference (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL, -- 用户ID
    category VARCHAR(50), -- 科类
    score INTEGER, -- 高考分数
    prefer_province VARCHAR(100), -- 偏好省份
    prefer_university VARCHAR(255), -- 偏好高校
    prefer_major VARCHAR(255), -- 偏好专业
    prefer_985 BOOLEAN DEFAULT FALSE, -- 偏好985
    prefer_211 BOOLEAN DEFAULT FALSE, -- 偏好211
    prefer_double_first_class BOOLEAN DEFAULT FALSE, -- 偏好双一流
    remark VARCHAR(500), -- 备注
    tenant_id BIGINT, -- 租户ID
    create_dept BIGINT, -- 创建部门ID
    create_by BIGINT, -- 创建者ID
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_by BIGINT, -- 更新者ID
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 创建索引
CREATE INDEX idx_user_preference_user ON gaokao_user_preference(user_id);
CREATE INDEX idx_user_preference_tenant ON gaokao_user_preference(tenant_id);

-- 2.8 志愿方案表
CREATE TABLE gaokao_volunteer_plan (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL, -- 用户ID
    plan_name VARCHAR(255) NOT NULL, -- 方案名称
    batch VARCHAR(50), -- 批次
    category VARCHAR(50), -- 科类
    score INTEGER, -- 高考分数
    volunteer_count INTEGER DEFAULT 0, -- 志愿数量
    remark VARCHAR(500), -- 备注
    tenant_id BIGINT, -- 租户ID
    create_dept BIGINT, -- 创建部门ID
    create_by BIGINT, -- 创建者ID
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_by BIGINT, -- 更新者ID
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 创建索引
CREATE INDEX idx_volunteer_plan_user ON gaokao_volunteer_plan(user_id);
CREATE INDEX idx_volunteer_plan_tenant ON gaokao_volunteer_plan(tenant_id);

-- 2.9 志愿详情表
CREATE TABLE gaokao_volunteer_detail (
    id BIGSERIAL PRIMARY KEY,
    plan_id BIGINT NOT NULL, -- 方案ID
    volunteer_order INTEGER NOT NULL, -- 志愿序号
    strategy_type VARCHAR(20), -- 策略类型：冲/稳/保
    university_code VARCHAR(20), -- 院校代码
    university_name VARCHAR(255) NOT NULL, -- 院校名称
    major_group_code VARCHAR(50), -- 专业组代码
    major_name VARCHAR(255), -- 专业名称
    last_year_score INTEGER, -- 往年分数
    last_year_rank INTEGER, -- 往年排名
    admission_probability DECIMAL(5,2), -- 录取概率
    remark VARCHAR(500), -- 备注
    tenant_id BIGINT, -- 租户ID
    create_dept BIGINT, -- 创建部门ID
    create_by BIGINT, -- 创建者ID
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_by BIGINT, -- 更新者ID
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 创建索引
CREATE INDEX idx_volunteer_detail_plan ON gaokao_volunteer_detail(plan_id);
CREATE INDEX idx_volunteer_detail_tenant ON gaokao_volunteer_detail(tenant_id);

-- =============================================
-- 3. 分析物化视图
-- =============================================

-- 3.1 物化视图 - 高校排名统计
CREATE MATERIALIZED VIEW mv_university_ranking AS
SELECT 
    ui.university_code,
    ui.university_name,
    ui.province,
    ui.city,
    ui.level,
    ui.type,
    ui.is_985,
    ui.is_211,
    ui.is_double_first_class,
    ad.category,
    ad.year,
    COUNT(*) as record_count,
    AVG(ad.avg_score) as avg_score,
    MIN(ad.min_score) as min_score,
    MAX(ad.max_score) as max_score,
    AVG(ad.min_ranking) as avg_rank,
    MIN(ad.min_ranking) as min_rank,
    MAX(ad.max_ranking) as max_rank
FROM gaokao_university_info ui
INNER JOIN gaokao_admission_data ad ON ui.university_code = ad.university_code
GROUP BY ui.university_code, ui.university_name, ui.province, ui.city, 
         ui.level, ui.type, ui.is_985, ui.is_211, ui.is_double_first_class,
         ad.category, ad.year
ORDER BY avg_score DESC;

CREATE UNIQUE INDEX idx_mv_univ_rank ON mv_university_ranking(university_code, category, year);
CREATE INDEX idx_mv_univ_rank_category ON mv_university_ranking(category);
CREATE INDEX idx_mv_univ_rank_year ON mv_university_ranking(year);
CREATE INDEX idx_mv_univ_rank_score ON mv_university_ranking(avg_score DESC);

-- 3.2 物化视图 - 历年录取趋势
CREATE MATERIALIZED VIEW mv_admission_trend AS
SELECT 
    university_code,
    university_name,
    major_group_code,
    category,
    year,
    avg_score as admission_score,
    min_ranking as admission_rank,
    AVG(avg_score) OVER (
        PARTITION BY university_code, major_group_code, category 
        ORDER BY year 
        ROWS BETWEEN 2 PRECEDING AND CURRENT ROW
    ) as avg_3year_score,
    AVG(avg_score) OVER (
        PARTITION BY university_code, major_group_code, category 
        ORDER BY year 
        ROWS BETWEEN 1 PRECEDING AND CURRENT ROW
    ) as avg_2year_score,
    avg_score - LAG(avg_score, 1) OVER (
        PARTITION BY university_code, major_group_code, category 
        ORDER BY year
    ) as score_change,
    min_ranking - LAG(min_ranking, 1) OVER (
        PARTITION BY university_code, major_group_code, category 
        ORDER BY year
    ) as rank_change
FROM gaokao_admission_data
ORDER BY university_code, major_group_code, category, year DESC;

CREATE INDEX idx_mv_trend_univ ON mv_admission_trend(university_code);
CREATE INDEX idx_mv_trend_category ON mv_admission_trend(category);
CREATE INDEX idx_mv_trend_year ON mv_admission_trend(year);

-- 3.3 物化视图 - 专业热度统计
CREATE MATERIALIZED VIEW mv_major_hotspot AS
SELECT 
    university_name,
    major_group_code,
    category,
    year,
    COUNT(*) as apply_count,
    AVG(avg_score) as avg_score,
    AVG(plan_count) as avg_plan,
    RANK() OVER (PARTITION BY category, year ORDER BY COUNT(*) DESC) as hot_rank
FROM gaokao_admission_data
GROUP BY university_name, major_group_code, category, year
ORDER BY category, year, apply_count DESC;

CREATE INDEX idx_mv_hotspot_category ON mv_major_hotspot(category);
CREATE INDEX idx_mv_hotspot_year ON mv_major_hotspot(year);
CREATE INDEX idx_mv_hotspot_rank ON mv_major_hotspot(hot_rank);

-- =============================================
-- 4. 索引优化
-- =============================================
CREATE INDEX IF NOT EXISTS idx_admission_year_category ON gaokao_admission_data(year, category);
CREATE INDEX IF NOT EXISTS idx_admission_avg_score ON gaokao_admission_data(avg_score DESC);
CREATE INDEX IF NOT EXISTS idx_admission_min_ranking ON gaokao_admission_data(min_ranking);
CREATE INDEX IF NOT EXISTS idx_admission_univ ON gaokao_admission_data(university_code);

CREATE INDEX IF NOT EXISTS idx_score_year_category ON gaokao_score_distribution(year, category);
CREATE INDEX IF NOT EXISTS idx_score_score ON gaokao_score_distribution(score DESC);

CREATE INDEX IF NOT EXISTS idx_univ_level ON gaokao_university_info(level);
CREATE INDEX IF NOT EXISTS idx_univ_province ON gaokao_university_info(province);
CREATE INDEX IF NOT EXISTS idx_univ_985 ON gaokao_university_info(is_985) WHERE is_985 = true;
CREATE INDEX IF NOT EXISTS idx_univ_211 ON gaokao_university_info(is_211) WHERE is_211 = true;
CREATE INDEX IF NOT EXISTS idx_univ_double ON gaokao_university_info(is_double_first_class) WHERE is_double_first_class = true;

CREATE INDEX IF NOT EXISTS idx_mg_univ_name_major ON gaokao_major_group(university_name, major_name);
CREATE INDEX IF NOT EXISTS idx_fm_univ_name_major ON gaokao_featured_major(university_name, major_name);
CREATE INDEX IF NOT EXISTS idx_admission_code_group ON gaokao_admission_data(university_code, major_group_code);

-- =============================================
-- 5. 刷新物化视图的函数
-- =============================================
CREATE OR REPLACE FUNCTION refresh_analytics_mviews() 
RETURNS void AS $$
BEGIN
    REFRESH MATERIALIZED VIEW mv_university_ranking;
    REFRESH MATERIALIZED VIEW mv_admission_trend;
    REFRESH MATERIALIZED VIEW mv_major_hotspot;
END;
$$ LANGUAGE plpgsql;

-- =============================================
-- 完成
-- =============================================
SELECT '业务表和分析物化视图创建完成！' as message;
