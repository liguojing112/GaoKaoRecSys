# -*- coding: utf-8 -*-
"""导入广东高考一分一段表到 PostgreSQL"""
import sys, io, re
sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')
import openpyxl
import psycopg2

DB = "host=localhost port=15432 dbname=gaokao user=root password=root"

def parse_2024(path, year, category):
    """解析2024年Excel：结构清晰，A=分数 B=本科人数 C=本科累计 D=专科人数 E=专科累计"""
    wb = openpyxl.load_workbook(path)
    ws = wb.active
    rows = []
    for row in ws.iter_rows(min_row=6, max_col=5, values_only=True):
        score_val = row[0]
        if score_val is None: continue
        try:
            score = int(float(str(score_val).replace('分及以上','').replace('（含以上）','').replace(',','').strip()))
        except:
            continue
        if score < 50 or score > 750:
            continue
        bcount = int(row[1]) if row[1] else 0
        bcum   = int(row[2]) if row[2] else 0
        ccount = int(row[3]) if row[3] else 0
        ccum   = int(row[4]) if row[4] else 0
        rows.append((year, category, score, bcount, bcum, ccount, ccum))
    wb.close()
    print(f'  {year} {category}: {len(rows)} 条 ({rows[0][2]}~{rows[-1][2]}分)')
    return rows

def parse_2023_combined(path):
    """解析2023年物理+历史合并Excel - 列布局不统一，用智能探测"""
    wb = openpyxl.load_workbook(path)
    ws = wb.active

    physics_rows = []
    history_rows = []
    mode = 'physics'

    for r_idx, row in enumerate(ws.iter_rows(min_row=4, max_col=10, values_only=True), start=4):
        col_a = str(row[0]) if row[0] is not None else ''

        # 检测切换到历史部分（标题行含"历史"）
        if '历史' in col_a:
            mode = 'history'
            continue
        # 跳过标题/表头行
        if '分数' in col_a or '文化' in col_a or col_a.strip() == '':
            continue

        # 提取分数
        try:
            s = str(row[0]).replace('\n','').replace('分','').replace(' ','').strip()
            if '-' in s:
                s = s.split('-')[0]
            score = int(float(s))
        except:
            continue

        if score < 50 or score > 750:
            continue

        # 智能探测：尝试所有可能的 (人数列, 累计列) 组合
        count, cumulative = 0, 0
        candidates = [
            (1, 5),   # B=人数, F=累计 (物理主体)
            (3, 7),   # D=人数, H=累计 (物理末尾 / 历史尾部)
            (2, 6),   # C=人数, G=累计 (历史主体)
            (0, 1),   # A=人数, B=累计 (特殊情况)
        ]
        for ci, cc in candidates:
            c_val = row[ci] if len(row) > ci else None
            cum_val = row[cc] if len(row) > cc else None
            try:
                c_int = int(float(str(c_val).replace('\n','').strip())) if c_val is not None else None
                cum_int = int(float(str(cum_val).replace('\n','').strip())) if cum_val is not None else None
                if c_int is not None and cum_int is not None and c_int > 0 and cum_int > 0 and cum_int >= c_int:
                    count = c_int
                    cumulative = cum_int
                    break
            except:
                pass

        if mode == 'physics':
            physics_rows.append((2023, '物理', score, count, cumulative, 0, 0))
        else:
            history_rows.append((2023, '历史', score, count, cumulative, 0, 0))

    wb.close()
    print(f'  2023 物理: {len(physics_rows)} 条 ({physics_rows[0][2]}~{physics_rows[-1][2]}分)')
    print(f'  2023 历史: {len(history_rows)} 条 ({history_rows[0][2]}~{history_rows[-1][2]}分)')
    return physics_rows + history_rows

def main():
    # 1. 解析文件
    base = r'C:\Workspace\JavaProjects\GaoKaoRecSys\GaoKaoRecSys\data'
    wx  = r'C:\Software\Chat\WeChatData\xwechat_files\wxid_flicuspo3zhi22_d27e\msg\attach\ba26ee7a257ad0f4e3a815b4c443c96b\2026-05\Rec\53ef79662942bf78\F'

    all_rows = []
    all_rows += parse_2024(f'{base}/2.广东省2024年高考普通类（物理）一分一段表.xlsx', 2024, '物理')
    all_rows += parse_2024(f'{wx}/1/1.广东省2024年高考普通类（历史）一分一段表.xlsx', 2024, '历史')
    all_rows += parse_2023_combined(f'{wx}/4/2023广东高考一分一段表(物理类+历史类).xlsx')

    print(f'\n总计: {len(all_rows)} 条记录')

    # 2. 写入数据库
    conn = psycopg2.connect(DB)
    cur = conn.cursor()

    # 清空旧数据
    cur.execute("DELETE FROM gaokao_score_distribution")
    deleted = cur.rowcount
    print(f'已删除旧数据 {deleted} 条')

    # 重置序列
    cur.execute("SELECT setval('gaokao_score_distribution_id_seq', 1, false)")

    # 批量插入
    from psycopg2.extras import execute_values
    execute_values(cur,
        """INSERT INTO gaokao_score_distribution
           (year, category, score, bachelor_count, bachelor_cumulative, college_count, college_cumulative, remark, create_time, update_time)
           VALUES %s""",
        [(y, c, s, bc, bcu, cc, ccu, f'{y}年{c}类分数分布', '2026-05-13 17:00:00', '2026-05-13 17:00:00')
         for y, c, s, bc, bcu, cc, ccu in all_rows]
    )
    conn.commit()
    print(f'已插入 {len(all_rows)} 条新数据')

    # 验证
    cur.execute("SELECT year, category, COUNT(*), MIN(score), MAX(score) FROM gaokao_score_distribution GROUP BY year, category ORDER BY year, category")
    print('\n=== 数据库验证 ===')
    for row in cur.fetchall():
        print(f'  {row[0]} {row[1]}: {row[2]}条, {row[3]}~{row[4]}分')

    cur.close()
    conn.close()
    print('\n导入完成!')

if __name__ == '__main__':
    main()
