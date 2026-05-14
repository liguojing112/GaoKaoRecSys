-- 高考志愿推荐系统 - 系统字典补充SQL
-- 版本: 1.1
-- 日期: 2026-04-04
-- 说明: 适配Ruoyi-Vue-Plus 5.X版本

-- 清除已存在的字典数据
DELETE FROM sys_dict_data WHERE dict_type LIKE 'gaokao%';
DELETE FROM sys_dict_type WHERE dict_type LIKE 'gaokao%';

-- 插入字典类型
-- 字段说明: dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark
INSERT INTO sys_dict_type (dict_id, tenant_id, dict_name, dict_type, create_dept, create_by, create_time, update_by, update_time, remark)
VALUES
(10001, '000000', '年份', 'gaokao_year', 103, 1, NOW(), 1, NULL, '高考年份'),
(10002, '000000', '批次', 'gaokao_batch', 103, 1, NOW(), 1, NULL, '录取批次'),
(10003, '000000', '科类', 'gaokao_category', 103, 1, NOW(), 1, NULL, '考试科类'),
(10004, '000000', '院校层次', 'gaokao_university_level', 103, 1, NOW(), 1, NULL, '院校办学层次'),
(10005, '000000', '院校类型', 'gaokao_university_type', 103, 1, NOW(), 1, NULL, '院校办学类型'),
(10006, '000000', '专业门类', 'gaokao_major_category', 103, 1, NOW(), 1, NULL, '专业门类'),
(10007, '000000', '推荐类型', 'gaokao_recommend_type', 103, 1, NOW(), 1, NULL, '推荐类型'),
(10008, '000000', '分析维度', 'gaokao_analysis_dimension', 103, 1, NOW(), 1, NULL, '分析维度');

-- 插入字典数据
-- 年份
-- 字段说明: dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark)
VALUES
(10001, '000000', 1, '2021', '2021', 'gaokao_year', '', '', 'Y', 103, 1, NOW(), NULL, NULL, '2021年'),
(10002, '000000', 2, '2022', '2022', 'gaokao_year', '', '', 'N', 103, 1, NOW(), NULL, NULL, '2022年'),
(10003, '000000', 3, '2023', '2023', 'gaokao_year', '', '', 'N', 103, 1, NOW(), NULL, NULL, '2023年'),
(10004, '000000', 4, '2024', '2024', 'gaokao_year', '', '', 'N', 103, 1, NOW(), NULL, NULL, '2024年');

-- 批次
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark)
VALUES
(10005, '000000', 1, '本科', '本科', 'gaokao_batch', '', '', 'Y', 103, 1, NOW(), NULL, NULL, '本科批次'),
(10006, '000000', 2, '专科', '专科', 'gaokao_batch', '', '', 'N', 103, 1, NOW(), NULL, NULL, '专科批次');

-- 科类
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark)
VALUES
(10007, '000000', 1, '历史', '历史', 'gaokao_category', '', '', 'Y', 103, 1, NOW(), NULL, NULL, '历史类'),
(10008, '000000', 2, '物理', '物理', 'gaokao_category', '', '', 'N', 103, 1, NOW(), NULL, NULL, '物理类');

-- 院校层次
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark)
VALUES
(10009, '000000', 1, '本科', '本科', 'gaokao_university_level', '', '', 'Y', 103, 1, NOW(), NULL, NULL, '本科层次'),
(10010, '000000', 2, '专科', '专科', 'gaokao_university_level', '', '', 'N', 103, 1, NOW(), NULL, NULL, '专科层次');

-- 院校类型
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark)
VALUES
(10011, '000000', 1, '公办', '公办', 'gaokao_university_type', '', '', 'Y', 103, 1, NOW(), NULL, NULL, '公办院校'),
(10012, '000000', 2, '民办', '民办', 'gaokao_university_type', '', '', 'N', 103, 1, NOW(), NULL, NULL, '民办院校'),
(10013, '000000', 3, '中外合作', '中外合作', 'gaokao_university_type', '', '', 'N', 103, 1, NOW(), NULL, NULL, '中外合作院校');

-- 专业门类
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark)
VALUES
(10014, '000000', 1, '哲学', '哲学', 'gaokao_major_category', '', '', 'N', 103, 1, NOW(), NULL, NULL, '哲学门类'),
(10015, '000000', 2, '经济学', '经济学', 'gaokao_major_category', '', '', 'N', 103, 1, NOW(), NULL, NULL, '经济学门类'),
(10016, '000000', 3, '法学', '法学', 'gaokao_major_category', '', '', 'N', 103, 1, NOW(), NULL, NULL, '法学门类'),
(10017, '000000', 4, '教育学', '教育学', 'gaokao_major_category', '', '', 'N', 103, 1, NOW(), NULL, NULL, '教育学门类'),
(10018, '000000', 5, '文学', '文学', 'gaokao_major_category', '', '', 'N', 103, 1, NOW(), NULL, NULL, '文学门类'),
(10019, '000000', 6, '历史学', '历史学', 'gaokao_major_category', '', '', 'N', 103, 1, NOW(), NULL, NULL, '历史学门类'),
(10020, '000000', 7, '理学', '理学', 'gaokao_major_category', '', '', 'N', 103, 1, NOW(), NULL, NULL, '理学门类'),
(10021, '000000', 8, '工学', '工学', 'gaokao_major_category', '', '', 'N', 103, 1, NOW(), NULL, NULL, '工学门类'),
(10022, '000000', 9, '农学', '农学', 'gaokao_major_category', '', '', 'N', 103, 1, NOW(), NULL, NULL, '农学门类'),
(10023, '000000', 10, '医学', '医学', 'gaokao_major_category', '', '', 'N', 103, 1, NOW(), NULL, NULL, '医学门类'),
(10024, '000000', 11, '管理学', '管理学', 'gaokao_major_category', '', '', 'N', 103, 1, NOW(), NULL, NULL, '管理学门类'),
(10025, '000000', 12, '艺术学', '艺术学', 'gaokao_major_category', '', '', 'N', 103, 1, NOW(), NULL, NULL, '艺术学门类');

-- 推荐类型
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark)
VALUES
(10026, '000000', 1, '冲', '冲', 'gaokao_recommend_type', '', 'primary', 'N', 103, 1, NOW(), NULL, NULL, '冲：录取概率30%-50%'),
(10027, '000000', 2, '稳', '稳', 'gaokao_recommend_type', '', 'success', 'Y', 103, 1, NOW(), NULL, NULL, '稳：录取概率50%-80%'),
(10028, '000000', 3, '保', '保', 'gaokao_recommend_type', '', 'warning', 'N', 103, 1, NOW(), NULL, NULL, '保：录取概率80%以上');

-- 分析维度
INSERT INTO sys_dict_data (dict_code, tenant_id, dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, create_dept, create_by, create_time, update_by, update_time, remark)
VALUES
(10029, '000000', 1, '年份', 'year', 'gaokao_analysis_dimension', '', '', 'Y', 103, 1, NOW(), NULL, NULL, '按年份分析'),
(10030, '000000', 2, '批次', 'batch', 'gaokao_analysis_dimension', '', '', 'N', 103, 1, NOW(), NULL, NULL, '按批次分析'),
(10031, '000000', 3, '科类', 'category', 'gaokao_analysis_dimension', '', '', 'N', 103, 1, NOW(), NULL, NULL, '按科类分析'),
(10032, '000000', 4, '院校', 'university', 'gaokao_analysis_dimension', '', '', 'N', 103, 1, NOW(), NULL, NULL, '按院校分析'),
(10033, '000000', 5, '专业', 'major', 'gaokao_analysis_dimension', '', '', 'N', 103, 1, NOW(), NULL, NULL, '按专业分析');
