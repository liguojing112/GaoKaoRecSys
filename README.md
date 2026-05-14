# 高考志愿推荐系统 (GaoKaoRecSys)

> **一个紧急救火的毕设项目——2 天内从零交付完整的高考志愿推荐与数据分析平台。**

## 项目背景

客户（毕业生雇主）原有毕设项目存在严重问题：数据缺失率高达 55%（高校类型字段大部分为空）、学位信息 100% 为空、官网链接无一可用，且系统无法正常演示。本项目在接到求助后，2 天内完成了数据修复、功能补全、系统调优和文档整理，确保雇主顺利通过答辩演示。

## 功能概览

| 模块 | 说明 |
|------|------|
| **仪表盘** | 高校类型分布、学位分布、录取趋势等可视化统计 |
| **高校信息管理** | 2847 所高校的类型、官网、排名、层次等信息管理与查询 |
| **专业信息管理** | 792 个专业的学位授予、专业分类、培养方向管理 |
| **专业组管理** | 按选科要求与专业组合的专业组维护 |
| **录取数据管理** | 2024 年广东省各批次录取分数线与投档数据 |
| **分数分布分析** | 高考分数段统计与排名分析 |
| **志愿模拟填报** | 基于用户偏好与历史数据的志愿方案智能推荐 |
| **数据导入** | 支持 Excel/CSV 批量导入高校、专业、录取数据 |

## 技术栈

| 层级 | 技术 |
|------|------|
| **后端框架** | Spring Boot 3.5.12，基于 [RuoYi-Vue-Plus](https://gitee.com/dromara/RuoYi-Vue-Plus) 5.6.0 |
| **ORM** | MyBatis-Plus 3.5.16 |
| **权限** | Sa-Token 1.44.0 |
| **数据库** | 内嵌 H2（开发），兼容 PostgreSQL（生产） |
| **前端框架** | Vue 3 + Vite + TypeScript |
| **UI 组件** | Element Plus 2.x |
| **数据处理** | Python 3 + pandas + openpyxl |

## 项目结构

```
├── RuoYi-Vue-Plus/          # 后端（ruoyi-admin 模块为核心业务）
│   ├── ruoyi-admin/         #  ⮕ 高考业务代码（controller/service/mapper）
│   ├── ruoyi-common/        #  通用工具与配置
│   ├── ruoyi-extend/        #  第三方扩展集成
│   └── ruoyi-modules/       #  业务子模块
├── plus-ui/                 # 前端（Vue 3 + Element Plus）
├── data/                    # 数据文件（Excel/CSV）
├── data-processor/          # 数据处理脚本
├── scripts/                 # 运维脚本（数据导入/转换）
├── docs/                    # 项目文档与维护日志
├── start-backend.bat        # 后端一键启动
├── start-frontend.bat       # 前端一键启动
├── start-all.bat            # 一键启动全部服务
└── stop-all.bat             # 一键停止全部服务
```

## 快速启动

### 环境要求

- **JDK 17+**（推荐 JDK 24，安装到 `%USERPROFILE%\.jdks\temurin-24`）
- **Node.js 18+**
- **Maven 3.9+**（源码编译时需要）

### 启动后端

方式一：直接运行编译好的 JAR（无需 Maven，248MB 已包含在 `RuoYi-Vue-Plus/ruoyi-admin/target/` 中）

```bat
set JAVA_HOME=%USERPROFILE%\.jdks\temurin-24
java -jar RuoYi-Vue-Plus\ruoyi-admin\target\ruoyi-admin.jar
```

方式二：从源码编译启动

```bat
cd RuoYi-Vue-Plus
mvn -pl ruoyi-admin -am package -DskipTests
java -jar ruoyi-admin/target/ruoyi-admin.jar
```

启动后访问：
- API 文档：http://localhost:8080/swagger-ui.html
- 后端接口：http://localhost:8080

### 启动前端

```bat
cd plus-ui
npm install        # 仅首次
npm run dev        # 开发模式，默认端口 80
```

### 访问系统

浏览器打开 `http://localhost`，使用以下账号登录：

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | admin | admin123 |
| 测试用户 | test | test123 |

## 救火记录

核心修复内容（详见 [docs/MAINTENANCE.md](docs/MAINTENANCE.md)）：

- **高校类型数据修复**：覆盖率从 44.9% 提升至 97.5%，基于雇主提供的 Excel 文件匹配 + 类型标准化
- **学位信息回填**：从 0% 覆盖至 100%，基于教育部标准学科门类映射推断学位授予类型
- **高校官网补全**：从 0% 修复至 90.3%，匹配 2570 所高校官网链接
- **仪表盘饼图修复**：将"未分类"占比从 55% 降至 0.3%（过滤专科，仅统计本科）
- **框架菜单隐藏**：隐藏 RuoYi 内置系统管理菜单，仅展示高考业务功能
- **RuoYi-Vue-Plus 框架集成**：基于框架快速搭建后台管理系统

## License

MIT
