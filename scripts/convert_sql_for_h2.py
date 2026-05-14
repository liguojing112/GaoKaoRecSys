"""将 PostgreSQL dump 转为 H2 兼容格式"""
import re

with open('../data/gaokao_clean.sql', 'r', encoding='utf-8') as f:
    content = f.read()

# 移除 PG 特有语句块 (按顺序)
# 1. 函数定义 (含 $_$ / $$ 引用)
content = re.sub(r'CREATE FUNCTION.*?\$_?\$;\n?', '', content, flags=re.DOTALL)
content = re.sub(r'CREATE FUNCTION.*?\$\$;\n?', '', content, flags=re.DOTALL)

# 2. CAST 定义
content = re.sub(r'CREATE CAST.*?;\n', '', content)

# 3. 物化视图
content = re.sub(r'CREATE MATERIALIZED VIEW.*?;\n?', '', content, flags=re.DOTALL)
content = re.sub(r'DROP MATERIALIZED VIEW.*?;\n', '', content)

# 4. pg_catalog 相关
content = re.sub(r'SELECT pg_catalog\.setval.*?;\n', '', content)

# 5. ALTER TABLE ONLY ... SET DEFAULT nextval
content = re.sub(r"ALTER TABLE ONLY.*?SET DEFAULT nextval\('.*?'::regclass\);\n", '', content)

# 6. CREATE SEQUENCE + ALTER SEQUENCE (MyBatis-Plus 用 ASSIGN_ID)
content = re.sub(r'CREATE SEQUENCE.*?;\n', '', content)
content = re.sub(r'ALTER SEQUENCE.*?;\n', '', content)

# 7. 移除 public. 前缀
content = content.replace('public.', '')

# 8. 移除 SET 语句
content = re.sub(r"SET .*?;\n", '', content)

# 9. 移除 OWNER TO
content = re.sub(r'OWNER TO \w+;\n?', '', content)

# 10. 移除 SELECT pg_catalog 语句
content = re.sub(r'SELECT pg_catalog.*?;\n', '', content)

# 11. 移除多余空行
content = re.sub(r'\n\n\n+', '\n\n', content)

with open('../data/gaokao_h2.sql', 'w', encoding='utf-8') as f:
    f.write(content)

print("Done: gaokao_h2.sql created")
