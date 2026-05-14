-- 高考志愿推荐系统 - CSV数据导入脚本
-- 使用PostgreSQL的COPY命令导入CSV数据

-- 导入投档数据
\copy gaokao_admission_data(year,batch,category,university_code,university_name,major_group_code,major_code,major_name,plan_count,min_score,max_score,avg_score,min_ranking,max_ranking,remark) FROM '/cvs/admission_data.csv' WITH (FORMAT csv, HEADER true, ENCODING 'UTF8');

-- 导入高校信息
\copy gaokao_university_info(university_code,university_name,province,city,level,type,is_985,is_211,is_double_first_class,website,address,remark) FROM '/cvs/university_info.csv' WITH (FORMAT csv, HEADER true, ENCODING 'UTF8');

-- 导入专业信息
\copy gaokao_major_info(major_code,major_name,category,major_class,degree_type,duration,remark) FROM '/cvs/major_info.csv' WITH (FORMAT csv, HEADER true, ENCODING 'UTF8');

-- 导入一分一段表
\copy gaokao_score_distribution(year,category,score,bachelor_count,bachelor_cumulative,college_count,college_cumulative,remark) FROM '/cvs/score_distribution.csv' WITH (FORMAT csv, HEADER true, ENCODING 'UTF8');

-- 导入特色专业
\copy gaokao_featured_major(university_code,university_name,major_code,major_name,is_national_feature,remark) FROM '/cvs/featured_major.csv' WITH (FORMAT csv, HEADER true, ENCODING 'UTF8');

-- 导入专业组-专业关联表
\copy gaokao_major_group(year,category,batch,university_code,university_name,major_group_code,subject_requirement,major_code,major_name,plan_count,tuition,duration,remark) FROM '/cvs/major_group.csv' WITH (FORMAT csv, HEADER true, ENCODING 'UTF8');

-- 刷新物化视图
SELECT refresh_analytics_mviews();

-- 输出导入结果
SELECT 'admission_data: ' || COUNT(*)::text || ' rows' as result FROM gaokao_admission_data
UNION ALL
SELECT 'university_info: ' || COUNT(*)::text || ' rows' FROM gaokao_university_info
UNION ALL
SELECT 'major_info: ' || COUNT(*)::text || ' rows' FROM gaokao_major_info
UNION ALL
SELECT 'score_distribution: ' || COUNT(*)::text || ' rows' FROM gaokao_score_distribution
UNION ALL
SELECT 'featured_major: ' || COUNT(*)::text || ' rows' FROM gaokao_featured_major
UNION ALL
SELECT 'major_group: ' || COUNT(*)::text || ' rows' FROM gaokao_major_group;
