# 高考志愿推荐系统 (GaoKaoRecSys)

> 基于 RuoYi-Vue-Plus 构建的高考志愿智能推荐与数据分析平台，零外部依赖一键启动。

## 功能模块

| 模块 | 说明 |
|------|------|
| **仪表盘** | 高校数量、专业数量、录取数据量、用户数统计，高校类型分布饼图 |
| **高校信息管理** | 2847 所高校的层次、类型、省份、城市、985/211/双一流标签管理 |
| **专业信息管理** | 792 个专业的学位授予、专业分类管理 |
| **专业组管理** | 按选科要求与专业组合的专业组维护（含国家特色专业标注） |
| **录取数据管理** | 2023-2024 年广东省本科/专科/特殊类型招生投档数据 |
| **一分一段表** | 高考分数段统计与排位查询（含 2023-2024 数据） |
| **分数分布查询** | 按年份/科类查询各分数段的本科/专科累计人数 |
| **分数排位查询** | 输入分数查询省内排位 |
| **志愿智能推荐** | 基于分数、排位、选科、城市偏好，自动分"冲/稳/保"三档推荐 |
| **录取趋势分析** | 高校历年录取分数线与排位变化趋势 |
| **数据导入** | 支持 Excel/CSV 批量导入高校、专业、录取数据 |

## 技术栈

| 层级 | 技术 | 说明 |
|------|------|------|
| 后端框架 | Spring Boot 3.5.12 + RuoYi-Vue-Plus 5.6.0 | |
| 数据库 | 内嵌 H2 (PostgreSQL 兼容模式) | 零安装，首次启动自动初始化 |
| 缓存 | 内嵌 Redis 5.0.14 | 零安装，随应用启动 |
| ORM | MyBatis-Plus 3.5.16 | |
| 权限 | Sa-Token 1.44.0 + JWT | |
| 前端框架 | Vue 3 + Vite 7 + TypeScript | |
| UI 组件 | Element Plus 2.x | |

## 项目结构

```
├── RuoYi-Vue-Plus/              # 后端
│   ├── ruoyi-admin/             #  高考业务代码（controller/service/mapper）
│   ├── ruoyi-common/            #  通用工具
│   ├── ruoyi-extend/            #  第三方集成
│   ├── ruoyi-modules/           #  业务子模块
│   └── gaokao-backend.jar       #  预编译 JAR（169MB，直接运行）
├── plus-ui/                     # 前端（Vue 3 + Element Plus）
├── data/                        # H2 数据库初始化脚本（gaokao_h2.sql）
├── docs/sql/                    # 数据库设计文档与维护 SQL
├── scripts/                     # 运维脚本
├── start-backend.bat            # 后端一键启动
└── GaoKaoRecSys_v3.zip          # 交付压缩包（含 JAR + 全量数据）
```

## 快速启动（命令行）

### 环境要求

- **JDK 17+**（推荐 JDK 24）
- **Node.js 18+**
- **pnpm**（`npm i -g pnpm`）

无需安装 PostgreSQL、Redis 或 Maven。

### 启动后端

```bash
cd RuoYi-Vue-Plus
java -jar gaokao-backend.jar
```

首次启动会自动初始化数据库（约 2 分钟），看到 `RuoYi-Vue-Plus启动成功` 即就绪。

> 如果端口 6379 被占用：`netstat -ano | findstr :6379` → `taskkill /F /PID <PID>`

### 启动前端

```bash
cd plus-ui
pnpm install      # 仅首次
pnpm dev
```

### 访问系统

浏览器打开 `http://localhost:8084`，使用以下账号登录：

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin123 |
| 测试用户 | test | 666666 |
| 测试用户 | test1 | 666666 |

### API 文档

http://localhost:8080/swagger-ui.html

## 主要改进记录

### 零安装启动
- 数据库从外部 PostgreSQL 迁移为内嵌 H2（PostgreSQL 兼容模式），启动时自动建表导入数据
- 缓存从外部 Redis 迁移为内嵌嵌入式 Redis
- `start-backend.bat` 自动检测 JDK 路径、清理端口、健康检查

### 志愿推荐优化
- 自动从一分一段表推算用户排位
- 优化评分公式阈值（保≥68，稳≥38，冲<38），解决"保一保"永远为空的问题
- 评分维度：位次匹配(40%) + 录取稳定性(25%) + 学校档次(15%) + 城市热度(10%) + 专业就业(10%)

### 权限修复
- 分数分布查询 / 分数排位查询页面需要调用一分一段表 API（`gaokao:score:list` 权限）
- 三层修复：`gaokao_h2.sql`（新库）→ `docs/sql/03_menu.sql`（文档）→ `EmbeddedPostgresInitializer` 自动迁移（已有库）  
- 每次启动自动检查并补充缺失权限

### 数据完整性
- 高校类型覆盖率：44.9% → 97.5%
- 学位信息覆盖率：0% → 100%
- 高校官网覆盖率：0% → 90.3%
- 一分一段表：含 2023-2024 两年数据（历史/物理两科）

## License

MIT
