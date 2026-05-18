-- 高考志愿推荐系统 - 业务菜单SQL
-- 版本: 1.2
-- 日期: 2026-04-04
-- 说明: 适配Ruoyi-Vue-Plus 5.X版本，使用独立ID范围避免冲突

-- 清除已存在的菜单和权限
DELETE FROM sys_role_menu WHERE menu_id IN (SELECT menu_id FROM sys_menu WHERE menu_name LIKE '%高考%' OR menu_name LIKE '%志愿%' OR menu_name LIKE '%投档%' OR menu_name LIKE '%高校%' OR menu_name LIKE '%专业%' OR menu_name LIKE '%分析%' OR menu_name LIKE '%推荐%');
DELETE FROM sys_menu WHERE menu_name LIKE '%高考%' OR menu_name LIKE '%志愿%' OR menu_name LIKE '%投档%' OR menu_name LIKE '%高校%' OR menu_name LIKE '%专业%' OR menu_name LIKE '%分析%' OR menu_name LIKE '%推荐%';

-- 插入菜单数据
-- 字段说明: menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
VALUES
-- 高考志愿管理 (一级菜单)
(30000, '高考志愿管理', 0, 10, 'gaokao', NULL, NULL, '1', '0', 'M', '0', '0', NULL, 'education', 103, 1, NOW(), NULL, NULL, '高考志愿推荐系统管理'),

-- 数据管理 (二级菜单)
(30001, '数据管理', 30000, 1, 'data', NULL, NULL, '1', '0', 'M', '0', '0', NULL, 'system', 103, 1, NOW(), NULL, NULL, '数据管理'),
(30002, '投档数据', 30001, 1, 'admission', 'gaokao/data/admission/index', NULL, '1', '0', 'C', '0', '0', 'gaokao:admission:list', 'chart', 103, 1, NOW(), NULL, NULL, '投档数据管理'),
(30003, '高校信息', 30001, 2, 'university', 'gaokao/data/university/index', NULL, '1', '0', 'C', '0', '0', 'gaokao:university:list', 'education', 103, 1, NOW(), NULL, NULL, '高校信息管理'),
(30004, '专业信息', 30001, 3, 'major', 'gaokao/data/major/index', NULL, '1', '0', 'C', '0', '0', 'gaokao:major:list', 'documentation', 103, 1, NOW(), NULL, NULL, '专业信息管理'),
(30005, '一分一段表', 30001, 4, 'score', 'gaokao/data/score/index', NULL, '1', '0', 'C', '0', '0', 'gaokao:score:list', 'chart', 103, 1, NOW(), NULL, NULL, '一分一段表管理'),
(30006, '特色专业', 30001, 5, 'featured', 'gaokao/data/featured/index', NULL, '1', '0', 'C', '0', '0', 'gaokao:featured:list', 'star', 103, 1, NOW(), NULL, NULL, '特色专业管理'),

-- 分析推荐 (二级菜单)
(30007, '分析推荐', 30000, 2, 'analytics', NULL, NULL, '1', '0', 'M', '0', '0', NULL, 'chart', 103, 1, NOW(), NULL, NULL, '分析推荐管理'),
(30008, '志愿智能推荐', 30007, 1, 'recommend', 'gaokao/analytics/recommend/index', NULL, '1', '0', 'C', '0', '0', 'gaokao:analytics:recommend', 'skill', 103, 1, NOW(), NULL, NULL, '志愿智能推荐'),
(30009, '历年录取趋势', 30007, 2, 'trend', 'gaokao/analytics/trend/index', NULL, '1', '0', 'C', '0', '0', 'gaokao:analytics:trend', 'chart', 103, 1, NOW(), NULL, NULL, '历年录取趋势'),
(30010, '高校排名分析', 30007, 3, 'ranking', 'gaokao/analytics/ranking/index', NULL, '1', '0', 'C', '0', '0', 'gaokao:analytics:ranking', 'star', 103, 1, NOW(), NULL, NULL, '高校排名分析'),
(30011, '专业热度分析', 30007, 4, 'hotspot', 'gaokao/analytics/hotspot/index', NULL, '1', '0', 'C', '0', '0', 'gaokao:analytics:hotspot', 'star', 103, 1, NOW(), NULL, NULL, '专业热度分析'),
(30016, '分数分布查询', 30007, 5, 'distribution', 'gaokao/analytics/distribution/index', NULL, '1', '0', 'C', '0', '0', 'gaokao:analytics:distribution', 'chart', 103, 1, NOW(), NULL, NULL, '分数分布查询'),
(30017, '分数排位查询', 30007, 6, 'scorerank', 'gaokao/analytics/scorerank/index', NULL, '1', '0', 'C', '0', '0', 'gaokao:analytics:scorerank', 'list', 103, 1, NOW(), NULL, NULL, '分数排位查询'),

-- 志愿管理 (二级菜单)
(30012, '志愿管理', 30000, 3, 'volunteer', NULL, NULL, '1', '0', 'M', '0', '0', NULL, 'list', 103, 1, NOW(), NULL, NULL, '志愿管理'),
(30013, '用户偏好', 30012, 1, 'preference', 'gaokao/preference/index', NULL, '1', '0', 'C', '0', '0', 'gaokao:preference:list', 'user', 103, 1, NOW(), NULL, NULL, '用户偏好'),
(30014, '志愿方案', 30012, 2, 'plan', 'gaokao/plan/index', NULL, '1', '0', 'C', '0', '0', 'gaokao:plan:list', 'documentation', 103, 1, NOW(), NULL, NULL, '志愿方案'),
(30015, '志愿详情', 30012, 3, 'detail', 'gaokao/detail/index', NULL, '1', '0', 'C', '0', '0', 'gaokao:detail:list', 'list', 103, 1, NOW(), NULL, NULL, '志愿详情');

-- 插入权限数据
INSERT INTO sys_menu (menu_id, menu_name, parent_id, order_num, path, component, query_param, is_frame, is_cache, menu_type, visible, status, perms, icon, create_dept, create_by, create_time, update_by, update_time, remark)
VALUES
-- 投档数据权限
(30101, '查看', 30002, 1, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:admission:list', '#', 103, 1, NOW(), NULL, NULL, '查看权限'),
(30102, '新增', 30002, 2, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:admission:add', '#', 103, 1, NOW(), NULL, NULL, '新增权限'),
(30103, '修改', 30002, 3, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:admission:edit', '#', 103, 1, NOW(), NULL, NULL, '修改权限'),
(30104, '删除', 30002, 4, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:admission:remove', '#', 103, 1, NOW(), NULL, NULL, '删除权限'),
(30105, '导入', 30002, 5, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:admission:import', '#', 103, 1, NOW(), NULL, NULL, '导入权限'),
(30106, '导出', 30002, 6, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:admission:export', '#', 103, 1, NOW(), NULL, NULL, '导出权限'),

-- 高校信息权限
(30107, '查看', 30003, 1, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:university:list', '#', 103, 1, NOW(), NULL, NULL, '查看权限'),
(30108, '新增', 30003, 2, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:university:add', '#', 103, 1, NOW(), NULL, NULL, '新增权限'),
(30109, '修改', 30003, 3, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:university:edit', '#', 103, 1, NOW(), NULL, NULL, '修改权限'),
(30110, '删除', 30003, 4, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:university:remove', '#', 103, 1, NOW(), NULL, NULL, '删除权限'),
(30111, '导入', 30003, 5, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:university:import', '#', 103, 1, NOW(), NULL, NULL, '导入权限'),
(30112, '导出', 30003, 6, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:university:export', '#', 103, 1, NOW(), NULL, NULL, '导出权限'),

-- 专业信息权限
(30113, '查看', 30004, 1, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:major:list', '#', 103, 1, NOW(), NULL, NULL, '查看权限'),
(30114, '新增', 30004, 2, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:major:add', '#', 103, 1, NOW(), NULL, NULL, '新增权限'),
(30115, '修改', 30004, 3, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:major:edit', '#', 103, 1, NOW(), NULL, NULL, '修改权限'),
(30116, '删除', 30004, 4, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:major:remove', '#', 103, 1, NOW(), NULL, NULL, '删除权限'),
(30117, '导入', 30004, 5, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:major:import', '#', 103, 1, NOW(), NULL, NULL, '导入权限'),
(30118, '导出', 30004, 6, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:major:export', '#', 103, 1, NOW(), NULL, NULL, '导出权限'),

-- 一分一段表权限
(30119, '查看', 30005, 1, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:score:list', '#', 103, 1, NOW(), NULL, NULL, '查看权限'),
(30120, '新增', 30005, 2, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:score:add', '#', 103, 1, NOW(), NULL, NULL, '新增权限'),
(30121, '修改', 30005, 3, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:score:edit', '#', 103, 1, NOW(), NULL, NULL, '修改权限'),
(30122, '删除', 30005, 4, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:score:remove', '#', 103, 1, NOW(), NULL, NULL, '删除权限'),
(30123, '导入', 30005, 5, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:score:import', '#', 103, 1, NOW(), NULL, NULL, '导入权限'),
(30124, '导出', 30005, 6, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:score:export', '#', 103, 1, NOW(), NULL, NULL, '导出权限'),

-- 特色专业权限
(30125, '查看', 30006, 1, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:featured:list', '#', 103, 1, NOW(), NULL, NULL, '查看权限'),
(30126, '新增', 30006, 2, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:featured:add', '#', 103, 1, NOW(), NULL, NULL, '新增权限'),
(30127, '修改', 30006, 3, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:featured:edit', '#', 103, 1, NOW(), NULL, NULL, '修改权限'),
(30128, '删除', 30006, 4, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:featured:remove', '#', 103, 1, NOW(), NULL, NULL, '删除权限'),
(30129, '导入', 30006, 5, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:featured:import', '#', 103, 1, NOW(), NULL, NULL, '导入权限'),
(30130, '导出', 30006, 6, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:featured:export', '#', 103, 1, NOW(), NULL, NULL, '导出权限'),

-- 分析推荐权限
(30131, '志愿智能推荐', 30008, 1, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:analytics:recommend', '#', 103, 1, NOW(), NULL, NULL, '志愿智能推荐权限'),
(30132, '历年录取趋势', 30009, 1, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:analytics:trend', '#', 103, 1, NOW(), NULL, NULL, '历年录取趋势权限'),
(30133, '高校排名分析', 30010, 1, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:analytics:ranking', '#', 103, 1, NOW(), NULL, NULL, '高校排名分析权限'),
(30134, '专业热度分析', 30011, 1, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:analytics:hotspot', '#', 103, 1, NOW(), NULL, NULL, '专业热度分析权限'),
(30135, '分数分布查询', 30007, 5, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:analytics:distribution', '#', 103, 1, NOW(), NULL, NULL, '分数分布查询权限'),
(30136, '分数排位查询', 30007, 6, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:analytics:scorerank', '#', 103, 1, NOW(), NULL, NULL, '分数排位查询权限'),

-- 用户偏好权限
(30137, '查看', 30013, 1, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:preference:list', '#', 103, 1, NOW(), NULL, NULL, '查看权限'),
(30138, '新增', 30013, 2, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:preference:add', '#', 103, 1, NOW(), NULL, NULL, '新增权限'),
(30139, '修改', 30013, 3, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:preference:edit', '#', 103, 1, NOW(), NULL, NULL, '修改权限'),
(30140, '删除', 30013, 4, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:preference:remove', '#', 103, 1, NOW(), NULL, NULL, '删除权限'),

-- 志愿方案权限
(30141, '查看', 30014, 1, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:plan:list', '#', 103, 1, NOW(), NULL, NULL, '查看权限'),
(30142, '新增', 30014, 2, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:plan:add', '#', 103, 1, NOW(), NULL, NULL, '新增权限'),
(30143, '修改', 30014, 3, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:plan:edit', '#', 103, 1, NOW(), NULL, NULL, '修改权限'),
(30144, '删除', 30014, 4, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:plan:remove', '#', 103, 1, NOW(), NULL, NULL, '删除权限'),

-- 志愿详情权限
(30145, '查看', 30015, 1, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:detail:list', '#', 103, 1, NOW(), NULL, NULL, '查看权限'),
(30146, '新增', 30015, 2, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:detail:add', '#', 103, 1, NOW(), NULL, NULL, '新增权限'),
(30147, '修改', 30015, 3, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:detail:edit', '#', 103, 1, NOW(), NULL, NULL, '修改权限'),
(30148, '删除', 30015, 4, '#', NULL, NULL, '1', '0', 'F', '0', '0', 'gaokao:detail:remove', '#', 103, 1, NOW(), NULL, NULL, '删除权限');

-- 分配权限给管理员角色
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT r.role_id, m.menu_id
FROM sys_role r
CROSS JOIN sys_menu m
WHERE r.role_key = 'superadmin'
AND (m.menu_name LIKE '%高考%' OR m.menu_name LIKE '%志愿%' OR m.menu_name LIKE '%投档%'
     OR m.menu_name LIKE '%高校%' OR m.menu_name LIKE '%专业%' OR m.menu_name LIKE '%分析%' OR m.menu_name LIKE '%推荐%');

-- 分配分析推荐模块给普通用户角色（test1、test2）—— 包含父菜单"高考志愿管理"
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT r.role_id, m.menu_id
FROM sys_role r
CROSS JOIN sys_menu m
WHERE r.role_key IN ('test1', 'test2')
AND (m.menu_id = 30000
     OR m.menu_id IN (30007, 30008, 30009, 30010, 30011, 30016, 30017, 30131, 30132, 30133, 30134, 30135, 30136));

-- 分配数据管理模块给普通用户角色（分数分布/排位查询页面需要调用一分一段表API）
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT r.role_id, m.menu_id
FROM sys_role r
CROSS JOIN sys_menu m
WHERE r.role_key IN ('test1', 'test2')
AND m.menu_id IN (30001, 30005, 30119);
