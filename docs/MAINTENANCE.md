# Maintenance Operations Log

This document records manual database operations performed on the system for future reference and rollback capability.

---

## 2026-05-13 — Import University Type and Website from XLSX

**Date:** 2026-05-13
**Operator:** Dev Team
**Reason:** The "官网" (website) column in university info was 100% empty (0/2847) and the "类型" (type) column was only 44.9% populated (1278/2847 — only 本科 had type data from the original CSV source). The employer provided a new xlsx file (`data/院校基础信息-版本2.xlsx`) containing 3236 university records with type and website data.

**Solution:** A Python script (`scripts/import_xlsx_data.py`) read the xlsx, matched universities by name against the database, normalized type values to the existing naming convention (e.g., "综合" → "综合类"), and executed batched UPDATE statements.

**Results:**

| Metric | Before | After | Change |
|--------|--------|-------|--------|
| Type populated | 1,278 (44.9%) | 2,775 (97.5%) | +1,497 |
| Website populated | 0 (0%) | 2,570 (90.3%) | +2,570 |
| DB rows matched | - | 2,753/2,847 (96.7%) | - |

**Type normalization applied:**
- xlsx simple types ("综合", "理工", etc.) → added "类" suffix → "综合类", "理工类"
- Composite types ("综合 师范", "财经 政法") → extracted first word + "类" → "综合类", "财经类"
- Special cases: "工科"/"新工科" → "理工类", "应用型" → "综合类", "医科(军事)" → "医药类"
- 29 composite type rows normalized, 5 rows ("工科"/"新工科") mapped to "理工类"

**94 unmatched DB rows:** Mostly branch campuses (分校), independent colleges with naming differences, and some specialized institutions. These retain their original type/website values.

**464 unmatched XLSX rows:** Institutions in the employer's xlsx that don't exist in our database (different coverage scope — the xlsx covers more schools than were imported from the original CSV).

**Dashboard SQL updated:** `GaokaoDashboardMapper.selectTypeDistribution()` — added mappings for edge case types discovered during import (`航空航天类`, `环境类`, `工科`, `新工科` → "理工类"; `电影技术类` → "艺术类").

### Rollback — Restore from Backup

```sql
-- The original CSV data can be re-imported if needed, or restore from database backup
```

---

## 2026-05-13 — Backfill Degree Types for Major Info

**Date:** 2026-05-13
**Operator:** Dev Team
**Reason:** The "授予学位" (degree type) column on the major info page was 100% empty (792/792 rows) because the source CSV file had no degree data.

**Solution:** Inferred degree types from `major_class` field using China's Ministry of Education standard mapping. A one-time UPDATE script mapped 87 distinct major classes to 12 degree categories.

**Degree mapping summary:**

| Degree | Count |
|--------|-------|
| 工学学士 | 457 |
| 文学学士 | 125 |
| 理学学士 | 74 |
| 管理学学士 | 54 |
| 农学学士 | 47 |
| 医学学士 | 39 |
| 法学学士 | 36 |
| 艺术学学士 | 31 |
| 经济学学士 | 26 |
| 教育学学士 | 16 |
| 历史学学士 | 9 |
| 哲学学士 | 4 |

**Total:** 792 rows updated (100% coverage)

### Rollback — Clear Degree Types

```sql
UPDATE gaokao_major_info SET degree_type = NULL;
```

---

## 2026-05-13 — Hide Framework System Menus

## 2026-05-13 — Hide Framework System Menus

**Date:** 2026-05-13
**Operator:** Dev Team
**Reason:** Client requested to hide RuoYi-Vue-Plus built-in system management menus (System Management, System Monitor, System Tools, etc.) from the sidebar, keeping only the GaoKao business menus visible.

**Operation:** Disabled top-level framework menus by setting `status = '1'` in `sys_menu` table.

```sql
UPDATE sys_menu SET status = '1' WHERE menu_id IN (1, 2, 3, 4, 5, 6);
```

**Affected menus:**

| menu_id | menu_name | parent_id | Description |
|---------|-----------|-----------|-------------|
| 1 | 系统管理 (System Management) | 0 | User, Role, Menu, Dept, Post, Dict, Config, Notice, Log mgmt |
| 2 | 系统监控 (System Monitor) | 0 | Online users, Cache monitor, etc. |
| 3 | 系统工具 (System Tools) | 0 | Code generator, Form builder, etc. |
| 4 | PLUS官网 (PLUS Official Site) | 0 | External link to gitee |
| 5 | 测试菜单 (Test Menu) | 0 | Demo/test pages |
| 6 | 租户管理 (Tenant Management) | 0 | Multi-tenant management |

> **Note:** This disables the parent menu AND all its children cascade. The menu records remain in the database — they are simply hidden from the sidebar. Existing permissions and role assignments are preserved.

### Rollback — Restore System Menus

If the client requests to restore any of these menus, run the following SQL:

```sql
-- Restore all framework menus
UPDATE sys_menu SET status = '0' WHERE menu_id IN (1, 2, 3, 4, 5, 6);

-- Or restore specific menus only
-- UPDATE sys_menu SET status = '0' WHERE menu_id = 1;  -- System Management only
-- UPDATE sys_menu SET status = '0' WHERE menu_id IN (1, 2);  -- System Mgmt + Monitor
```

After executing, users need to log out and log back in for changes to take effect.

---

## 2026-05-12 — Fix User Missing Phone Numbers

**Date:** 2026-05-12
**Operator:** Dev Team
**Reason:** Test users `test` and `test1` had empty phone numbers in the user management table, which looked broken during demo.

**Operation:** Updated phone numbers for test users.

```sql
UPDATE sys_user SET phonenumber = '13900000001' WHERE user_name = 'test';
UPDATE sys_user SET phonenumber = '13900000002' WHERE user_name = 'test1';
```

> These are placeholder demo phone numbers. Update them as needed for real deployments.

---

## 2026-05-12 — Fix University Type Distribution Pie Chart

**Date:** 2026-05-12
**Operator:** Dev Team
**Reason:** The "高校类型分布" pie chart on the dashboard had 55% classified as "未分类" (unclassified) because most vocational (专科) colleges lack `type` data in the source CSV.

**Solution:** Changed the SQL in `GaokaoDashboardMapper.selectTypeDistribution()` to filter only undergraduate (本科) institutions:

```sql
-- Added WHERE clause
SELECT ... FROM gaokao_university_info WHERE level = '本科' ...
```

This reduced "未分类" from 55% (1573/2847) to 0.3% (4/1275), since 100% of undergraduate institutions have `type` populated in the source data.

**Affected file:** `GaokaoDashboardMapper.java` — `selectTypeDistribution()` method
