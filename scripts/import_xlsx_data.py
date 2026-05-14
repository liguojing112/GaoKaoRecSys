"""
从 院校基础信息-版本2.xlsx 导入 type 和 website 到 gaokao_university_info 表
匹配方式：精确匹配 university_name
"""
import openpyxl
import psycopg2
import re

XLSX_PATH = "data/院校基础信息-版本2.xlsx"

# ============================================================
# 1. 读取 xlsx
# ============================================================
wb = openpyxl.load_workbook(XLSX_PATH, read_only=True)
ws = wb['Sheet2']

xlsx_data = {}  # name -> {type, website}
for row in ws.iter_rows(min_row=2, values_only=True):
    name = str(row[0]).strip() if row[0] else None
    typ = str(row[5]).strip() if row[5] else None
    website = str(row[28]).strip() if row[28] else None
    if name:
        # 标准化名称：去除多余空格
        name = re.sub(r'\s+', '', name)
        xlsx_data[name] = {'type': typ, 'website': website}

wb.close()
print(f"XLSX rows: {len(xlsx_data)}")
print(f"  with type: {sum(1 for v in xlsx_data.values() if v['type'])}")
print(f"  with website: {sum(1 for v in xlsx_data.values() if v['website'])}")

# ============================================================
# 2. 读取 DB
# ============================================================
conn = psycopg2.connect(host='localhost', port=5432, dbname='gaokao', user='root', password='root')
cur = conn.cursor()

cur.execute("SELECT id, university_name, level FROM gaokao_university_info")
db_rows = cur.fetchall()
print(f"\nDB rows: {len(db_rows)}")

# ============================================================
# 3. 类型规范化：xlsx 类型 → DB 约定（添加"类"后缀等）
# ============================================================
def normalize_type(typ):
    """将 xlsx 的类型值转换为 DB 中已有的命名风格"""
    if not typ:
        return None
    # 处理复合类型，如 "综合 师范"、"财经 政法"、"医药 政法" 等
    # 保持原样（两个词中间有空格）
    if ' ' in typ:
        return typ
    # 简单类型：添加"类"后缀（如果还没有）
    SIMPLE_TYPES = {
        '综合', '理工', '医药', '师范', '财经', '农林', '政法',
        '语言', '民族', '体育', '艺术', '军事', '农业',
        '医学', '工学', '理学', '法学', '文学', '历史学',
        '哲学', '经济学', '管理学', '教育学',
    }
    if typ in SIMPLE_TYPES:
        return typ + '类'
    # 以"类"结尾的保持不变
    if typ.endswith('类'):
        return typ
    # 其他保持原样
    return typ

# ============================================================
# 4. 匹配并生成更新
# ============================================================
matched = 0
unmatched_db = []
unmatched_xlsx = set(xlsx_data.keys())

updates = []  # (type, website, university_id)
stats = {'type_updated': 0, 'website_updated': 0, 'both_updated': 0, 'skipped': 0}

for uid, name, level in db_rows:
    name_clean = re.sub(r'\s+', '', name) if name else ''

    if name_clean in xlsx_data:
        xlsx = xlsx_data[name_clean]
        matched += 1
        unmatched_xlsx.discard(name_clean)

        new_type = normalize_type(xlsx['type'])
        new_website = xlsx['website']

        if new_type or new_website:
            updates.append((new_type, new_website, uid))
            if new_type and new_website:
                stats['both_updated'] += 1
            elif new_type:
                stats['type_updated'] += 1
            else:
                stats['website_updated'] += 1
        else:
            stats['skipped'] += 1
    else:
        unmatched_db.append(name)

# ============================================================
# 5. 执行更新
# ============================================================
print(f"\nMatching results:")
print(f"  Matched: {matched}/{len(db_rows)}")
print(f"  Unmatched DB: {len(unmatched_db)}")
print(f"  Unmatched XLSX: {len(unmatched_xlsx)}")
print(f"  Updates to execute: {len(updates)}")
print(f"    Both fields: {stats['both_updated']}")
print(f"    Type only: {stats['type_updated']}")
print(f"    Website only: {stats['website_updated']}")

if updates:
    print("\nExecuting updates...")
    batch_size = 500
    for i in range(0, len(updates), batch_size):
        batch = updates[i:i+batch_size]
        cur.executemany(
            "UPDATE gaokao_university_info SET type = %s, website = %s WHERE id = %s",
            batch
        )
        conn.commit()
        print(f"  Batch {i//batch_size + 1}: {len(batch)} rows updated")

# ============================================================
# 6. 输出未匹配报告
# ============================================================
if unmatched_db:
    print(f"\n--- Unmatched DB names (first 30) ---")
    for name in unmatched_db[:30]:
        print(f"  [{name}]")
    if len(unmatched_db) > 30:
        print(f"  ... and {len(unmatched_db) - 30} more")

if unmatched_xlsx:
    print(f"\n--- Unmatched XLSX names (first 30) ---")
    for name in sorted(unmatched_xlsx)[:30]:
        print(f"  [{name}]")
        if xlsx_data[name]['type']:
            print(f"    type={xlsx_data[name]['type']}")
    if len(unmatched_xlsx) > 30:
        print(f"  ... and {len(unmatched_xlsx) - 30} more")

# ============================================================
# 7. 验证
# ============================================================
cur.execute("SELECT COUNT(*) FROM gaokao_university_info WHERE type IS NOT NULL AND type != ''")
type_count = cur.fetchone()[0]
cur.execute("SELECT COUNT(*) FROM gaokao_university_info WHERE website IS NOT NULL AND website != ''")
website_count = cur.fetchone()[0]
cur.execute("SELECT COUNT(*) FROM gaokao_university_info")
total = cur.fetchone()[0]

print(f"\n--- Verification ---")
print(f"Total rows: {total}")
print(f"With type: {type_count} ({type_count/total*100:.1f}%)")
print(f"With website: {website_count} ({website_count/total*100:.1f}%)")

cur.close()
conn.close()
print("\nDone!")
