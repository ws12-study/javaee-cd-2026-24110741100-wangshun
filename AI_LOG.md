# AI 协作日志（AI_LOG）

> 本课程为 AI 友好型课程，允许使用 AI 编程与问答工具，但要求实质性协作如实留痕。
> 本文件按《设计方案》表 9 与《考核内容及评分要点》"AI 使用留痕"要求整理，记录要素包括：时间、工具、目的、提示要点、产出摘要、采纳与修改情况（含未采纳建议及原因）。
> 全程约束：**不使用 AI 直接生成核心业务代码**；项目使用 `javax.*` 包（JDK 8 / Tomcat 9）；代码、SQL 与部署结果可复现、可审查。本记录与仓库提交记录及文档产出对应。

## 一、使用工具声明

| 工具 | 主要用途 | 使用阶段 |
| --- | --- | --- |
| 豆包（Doubao） | 概念问答、环境与版本咨询、Git/GitHub 操作排查、文档大纲与文字润色 | 基础实验、12 月上旬、文档准备、开发调试、v0.1—v1.0 |
| DeepSeek | 需求分析、框架比选与分阶段开发规划的对话式咨询 | 选题与框架设计阶段（共 11 轮） |
| CodeBuddy | 课程设计仓库迁移、AI_LOG/需求/架构/数据库/接口清单等文档整理与代码一致性核对 | 2026-12-28 课程设计文档补齐阶段 |
| VS Code AI 编程插件 | 代码补全、语法与 API 查询、报错解释 | 日常编码辅助 |

## 二、AI 协作时间线记录

| 时间/阶段 | 工具 | 目的 | 提示要点 | 产出摘要 | 采纳与修改情况 | 对应提交/文档 |
| --- | --- | --- | --- | --- | --- | --- |
| 基础实验阶段 | 豆包 | 完成 Servlet/Filter/HttpSession/EL/JSTL 基础实验 | 询问 Servlet 生命周期、过滤器链、会话跟踪与 JSTL 标签用法 | 概念解释与排错思路 | 遵守课程要求，**未使用 AI 生成业务代码**，Servlet、Filter、HttpSession、EL/JSTL 代码全部手写实现 | 实验一至实验三报告 |
| 12 月上旬 | 豆包 | Git 推送、GitHub PAT、仓库文件夹重命名与仓库文件清单核对 | 询问 `git push` 认证、`ghp_` 令牌使用、目录重命名、必备文件清单 | 操作步骤与排查方法 | 采纳操作步骤；仓库地址与令牌按平台要求自行配置，文件清单逐项核对 | 课程设计仓库初始化阶段 |
| 文档准备阶段 | 豆包 | 梳理 README、DEPLOY、需求文档、架构文档大纲并润色文本、生成版本更新备注 | 要求给出部署文档目录结构、需求/架构文档章节大纲与版本更新说明 | 文档大纲、措辞修改建议 | 采纳大纲与润色建议，技术细节按本项目实际代码核对后写入；**未照抄**与代码不一致的示例 | `README.md`、`DEPLOY.md`、`docs/需求`、`docs/设计` |
| 开发调试阶段 | 豆包 | 理解 JavaEE8、RBAC 权限模型、Tomcat 部署与数据库报错排查 | 询问 RBAC 表关系、Tomcat 启动失败/端口占用、MySQL 连接报错原因 | 概念解释与排查思路 | 采纳排查思路，**代码自主编写、调试验证**；未让 AI 直接生成核心业务代码 | `src/main/java/com/yourname/**`、`sql/` |
| 2026-12-01 前后（v0.1） | 豆包 | 搭建需求文档框架 | 需求规格说明书应包含哪些章节、如何写用例与验收标准 | 需求文档框架建议 | AI 辅助搭建文档框架，**需求分析自主完成**，业务边界与功能取舍由本人确定 | `docs/需求/需求规格说明书.md`、提交 `bc85898` |
| 2026-12-09 前后（v0.2） | 豆包 | 理解 RBAC 数据表设计思路 | 用户—角色—菜单多对多、角色数据权限如何落表 | 表关系与字段设计要点 | AI 辅助理解设计思路，**SQL 脚本自行编写与校验**；未采纳物理外键等与项目约束不符的建议 | `sql/sysadmin_schema.sql`、提交 `357920f`/`209bf7b` |
| 2026-12-20 前后（v1.0） | 豆包 | 完善部署文档说明 | 本地 Tomcat 与 Docker 部署步骤、常见问题如何写清楚 | 部署文档结构与 FAQ 建议 | AI 辅助完善部署文档说明，**功能开发、逻辑实现、部署测试全部独立完成** | `DEPLOY.md`、提交 `0e76662`/`e955be0` |
| 2026-12-28（课程设计仓库整改） | CodeBuddy | 解决平台检查指出的"仓库名不合规、缺少必备文件"问题 | 将仓库改为 `javaee-cd-2026-24110741100-wangshun` 并补齐 AI_LOG、需求文档、架构与数据库文档 | 迁移仓库、生成 5 份课程设计文档并核对与代码一致 | 采纳并逐项核对类名、表名、权限标识与提交记录；文档内容依据真实源码与 SQL 编写，未编造功能 | 课程设计仓库 `2d5ad59` |
| 2026-12-29（按评语整改） | CodeBuddy | 按老师评语补齐用例图、分层职责、实验示例隔离、数据库说明与排障留痕 | 修复 Mermaid 用例图、补全分层职责与约束、区分 Struts2 正式代码与 Servlet 实验代码、核对 13 张表、补充部署故障记录 | 用例图改为 `flowchart LR` 并核对 45 个启用 Action；实验示例迁至 `experiments/`；数据库文档补充脚本一致性结论；AI_LOG 增加故障排查记录 | 采纳全部整改建议，逐项以源码、SQL 和配置复核后写入；未改动核心业务代码 | 本次整改提交（`docs/`、`experiments/`、`AI_LOG.md`） |

## 三、DeepSeek 需求与框架咨询记录（共 11 轮，摘要）

对话主题：为"通用后台用户权限与数据字典系统"做需求分析、框架设计与分阶段开发规划，并讨论是否严格遵循 Jakarta EE 规范。

| 轮次 | 提问/指令要点 | AI 回应要点 | 最终处理 |
| --- | --- | --- | --- |
| 1 | 分析系统需求、设计框架、逐步辅助开发 | 建议 Spring Boot + Spring Security + MyBatis-Plus，给出分层架构、核心表与六阶段计划 | **未直接采纳**技术栈，仅参考分层与阶段划分 |
| 2 | 要求严格遵循 Jakarta EE 规范 | 改推 Jakarta EE 10 Web Profile + WildFly 27+、JPA/REST/CDI/Jakarta Security，并说明按钮级权限需混合模式 | 作为备选方案评估，**最终未采用** Jakarta EE + WildFly |
| 3 | 特殊要求功能可以增加什么 | 按难度列出 12 个可选功能，建议优先部门/组织架构、数据权限、登录日志+在线用户、文件管理 | 作为功能池参考 |
| 4 | 就用难度低的 | 锁定 4 个低难度功能，给出 `sys_dept`、`sys_role_dept`、`sys_login_log`、`sys_file` 表设计要点 | 采纳部门、数据权限、登录日志、文件管理 |
| 5 | 通知公告也要加上 | 增加 `sys_notice`，功能扩展为 5 项，总表数 13 张 | 采纳通知公告，形成 13 张表 |
| 6 | 明确具体框架是什么 | 从技术栈、分层结构、模块划分、开发规范、架构图、框架边界六方面说明 | 参考其分层与模块划分；技术栈按课程环境确定为 Struts2 + Spring + MyBatis + Tomcat |
| 7 | 首先我要干什么 | （分享记录未完整包含该轮回复） | 按课程节点自行推进 |
| 8 | WildFly 这是啥 | （记录未包含该轮回答） | 了解后评估学习成本 |
| 9 | JDK 和 Tomcat 需要什么版本 | （记录未包含该轮回答） | 最终采用 JDK 8 + Tomcat 9 |
| 10 | WildFly 没学过，可以用 Tomcat 吗 | （记录未包含该轮回答） | **决定使用 Tomcat 9**，不使用 WildFly |
| 11 | 还是装 WildFly，JDK 必须是 17 吗，8 可以吗 | （记录未包含该轮回答） | **决定保留 JDK 8 + `javax.*`**，保证环境可复现 |

### 最终落地与 AI 建议的差异

| AI 建议 | 是否采纳 | 原因与替代方案 |
| --- | --- | --- |
| Spring Boot + Spring Security + MyBatis-Plus | 否 | 课程实验环境固定 JDK 8 + Tomcat 9 + JSP，教学要求掌握经典 Java EE 组件；改用 Struts2 2.5.33 + Spring 5.3.31 + MyBatis 3.5.14，JDK 8、`javax.*` |
| Jakarta EE 10 + WildFly 27+ + `jakarta.*` | 否 | 未学习过 WildFly，且会改变实验室 JDK/Tomcat 环境；改用 Tomcat 9 + `javax.servlet`，确保本机与他机均可复现 |
| 登录日志 + 在线用户 | 部分采纳 | 已实现登录日志（`sys_login_log`）；在线用户未单独开发，作为后续扩展，不虚报已实现功能 |
| 物理外键约束 | 否 | 初始化脚本需批量导入、便于迁移，采用唯一键 + 业务层校验保证完整性（见《架构设计说明书》ADR-005） |
| 部门/数据权限/文件管理/通知公告 | 是 | 已落地 `sys_dept`、`sys_role_dept`、`sys_file`、`sys_notice` 及对应 Action/Service/Mapper |

## 四、未采纳 AI 建议及原因（汇总）

1. **Spring Boot 全家桶**：与课程"经典 Java EE（Struts2/Spring/MyBatis）+ JSP + Tomcat"教学要求不符，放弃。
2. **Jakarta EE 10 + WildFly**：WildFly 未学过、实验室使用 JDK 8 + Tomcat 9，采用 `javax.*` 更利于复现，放弃。
3. **在线用户功能**：课程周期内优先保证 13 张表与核心 RBAC 闭环，在线用户未实现，仅在登录日志中保留登录痕迹，如实说明。
4. **物理外键**：为保证 `sql/init.sql` 一键初始化与跨环境迁移，不建物理外键，改由唯一键和 Service 层校验。

## 五、开发调试与部署故障排查记录

> 以下记录根据开发调试、Docker/Tomcat 部署及配对部署验证阶段的实际排查整理，并已同步沉淀为 `DEPLOY.md` 第七节“常见问题（故障分支）”。AI 主要用于解释报错含义与提供排查方向，具体定位、修改配置与复测由本人完成。

| 编号 | 场景 | 具体现象/报错 | 原因定位 | 解决过程与验证 | AI 辅助方式 |
| --- | --- | --- | --- | --- | --- |
| T-01 | 启动 Docker Compose | 执行 `docker compose up -d --build` 报 `docker: Cannot connect to the Docker daemon` | 宿主机 Docker Desktop / dockerd 未启动，并非容器内 MySQL 配置问题 | 启动 Docker Desktop 并确认引擎就绪后重新执行 `docker compose up -d --build`，服务正常创建 | 豆包解释 daemon 是宿主机 Docker 服务，据此先检查 Docker 状态 |
| T-02 | 构建 Web 镜像 | 构建阶段报 `COPY failed: .../target/SysAdmin.war: no such file` | 旧版 Dockerfile 直接 `COPY` 本地 `target/SysAdmin.war`，但镜像构建前未执行 Maven 打包 | 改为仓库中的多阶段 `Dockerfile`：第一阶段 `maven:3.9-eclipse-temurin-8` 执行 `mvn -B clean package -DskipTests`，第二阶段 `tomcat:9.0-jdk8` 从构建阶段复制 `/app/target/SysAdmin.war` 到 `/usr/local/tomcat/webapps/SysAdmin.war`；重新构建成功 | 豆包协助解释多阶段构建与构建上下文；Dockerfile 由本人按项目实际整理并验证 |
| T-03 | `web` 容器启动 | 启动日志报 `Communications link failure`，无法连接数据库 | `JDBC_URL` 使用了 `localhost`（容器内指向 Web 容器自身），或 MySQL 健康检查尚未通过 | 将 `JDBC_URL` 主机改为 Compose 服务名 `jdbc:mysql://mysql:3306/sysadmin?...`，并在 `depends_on` 配置 `condition: service_healthy`；通过 `docker compose ps`、`docker compose logs mysql` 确认 MySQL 健康后 Web 正常启动 | 豆包解释容器网络与服务名解析，排查方向经 `docker-compose.yml` 逐项核对 |
| T-04 | 登录时数据库认证失败 | 登录报 MySQL 认证插件错误（`caching_sha2_password` 与老版本 JDBC 驱动不兼容） | MySQL 8 默认认证插件与项目使用的老版本 Connector/J 不匹配 | 在 `docker-compose.yml` 的 MySQL 服务启用 `command: --default-authentication-plugin=mysql_native_password`；`sql/init.sql` 执行 `ALTER USER IF EXISTS 'root'@'%' IDENTIFIED WITH mysql_native_password BY '123456'`，并与 `JDBC_PASSWORD` 保持一致；重新初始化后登录成功 | 豆包解释 MySQL 8 认证插件差异；修改内容按本项目配置与 `init.sql` 核对 |
| T-05 | 访问应用返回 404 | 浏览器访问 `/SysAdmin` 返回 404 | WAR 名称或上下文路径不一致，或 `webapps` 中残留旧包 | 确认多阶段构建复制文件名为 `SysAdmin.war`，上下文路径固定为 `/SysAdmin`；清理旧容器与旧包后重新构建，并用 `docker compose logs web` 查看部署日志，页面正常打开 | 豆包提供“上下文路径由 WAR 文件名决定”的排查思路，实际路径由本人核对 |
| T-06 | 宿主机端口冲突 | 8080 或 3306 端口被占用，容器无法绑定端口 | 本机已有其他服务监听相同端口 | 使用 `netstat -ano \| findstr :8080`（或 `:3306`）定位占用进程；调整 `docker-compose.yml` 端口映射，如将 Web 映射改为 `"9090:8080"`，重启后改用新端口验证 | 豆包提供端口定位命令与映射修改思路，本人执行命令并修改配置 |
| T-07 | 独立配对部署验证 | 搭档在 Windows 11 上部署时远程访问失败，且访问路径曾误写为 `/` 或 `/SysAdmin_war_exploded` 导致 404 | 宿主机防火墙未放行 8080 端口；对 WAR 上下文路径理解不准确 | 在 Windows 防火墙放行 8080 端口，使用实际上下文路径 `/SysAdmin` 访问；验证浏览器可打开登录页，使用 `admin / admin123` 登录成功，用户管理、角色授权等核心功能可用 | 排障过程见 `DEPLOY.md` 与双方实验六报告；此处仅记录实际验证结果 |
| T-08 | 初始化后提示表不存在 | 启动应用查询数据时提示表不存在 | `sql/init.sql` 仅在 MySQL 数据卷首次为空时执行，已有旧数据卷时不会重复建表 | 确认脚本包含 13 张 `sys_*` 表；使用 `docker compose down -v` 清空数据卷后重新 `docker compose up -d --build`，再通过 `SHOW TABLES;` 确认 13 张表已创建 | 豆包解释 MySQL 官方镜像 `/docker-entrypoint-initdb.d/` 的首次初始化机制；本人清卷重测 |
| T-09 | 页面中文乱码 | 列表与表单中文显示乱码 | JDBC URL 缺少编码或时区参数 | 确认 `JDBC_URL` 包含 `useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai`，重建容器后页面与数据库中文显示正常 | 豆包提供编码参数排查方向，参数在 `docker-compose.yml` 与 `jdbc.properties` 中核对 |

### 排查方法与反思

1. **先读第一条根因日志**：例如 `COPY failed` 指向构建阶段文件不存在，`Communications link failure` 指向数据库连接链路，避免只盯着页面现象修改。
2. **区分宿主机、容器网络与应用配置**：Docker daemon 属于宿主机服务；容器内访问数据库必须使用 Compose 服务名 `mysql`；端口映射属于宿主机与容器之间的映射。
3. **核对可复现配置**：数据库密码、认证插件、库名大小写、JDBC 编码参数在 `docker-compose.yml`、`sql/init.sql`、`jdbc.properties` 三处保持一致，并在修改后通过清卷重建和实际登录复测。
4. **把问题沉淀到部署文档**：上述故障现象与处理步骤已整理进 `DEPLOY.md` 第七节，便于他人按文档独立部署时快速定位；本次仅整理真实排查记录，未虚构不存在的报错。

## 六、合规说明

- 基础实验的业务代码（Servlet、Filter、HttpSession、EL/JSTL）手写完成；课程设计核心业务逻辑（认证鉴权、数据权限、密码策略、事务与日志）均由本人编写和调试，AI 仅提供概念解释、排错思路与文档辅助。
- 所有实质性 AI 协作已在本文记录，并在 `README.md` 第九节声明所用工具。
- 本文记录与仓库提交（`git log`）、`docs/需求`、`docs/设计` 文档相互对应；如后续有新增 AI 协作，按相同要素追加记录。
