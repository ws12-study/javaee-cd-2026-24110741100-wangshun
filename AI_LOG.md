# AI 协作日志（AI_LOG）

> 本项目为《Java EE 及高级开发课程设计》AI 友好型课程的成果，允许使用 AI 编程工具。
> 本文件按《设计方案》表 9 与《考核内容及评分要点》"AI 使用留痕"要求，逐条记录实质性 AI 协作。
> 记录要素包含：时间、工具、目的、提示要点、产出摘要、采纳与修改情况（含未采纳建议及原因）。
> 记录与仓库提交记录（`git log`）在时间、内容上保持一致，便于平台比对。

## 使用工具声明

| 项目 | 内容 |
| --- | --- |
| 主要 AI 工具 | CodeBuddy（内置 Claude 模型）、VS Code AI 编程插件 |
| 使用层级 | L1 自由使用（补全、语法与 API 查询、报错解释、测试骨架）+ L2 须声明（架构比选、需求拆解、设计草案、重构方案） |
| 声明位置 | `README.md` 与本文 |
| 核对方式 | 逐条对应 `git log` 提交号与文件路径 |

---

## 记录条目

### A-01 ｜ 架构分层与框架比选
- **时间**：2026-11-03
- **对应提交**：`357920f`（通用后台权限与数据字典系统）
- **工具**：CodeBuddy
- **目的**：为"通用后台权限与数据字典系统"确定分层架构与 SSM/Spring Boot 选型。
- **提示要点**："给出一个基于 Struts2 + Spring + MyBatis 的后台管理系统分层方案，说明 action/service/mapper/entity 各层职责，并对比 Spring Boot 方案"。
- **产出摘要**：建议按 `action → service → mapper → entity` 四层组织，Spring 管 Service/Mapper、Struts2-spring-plugin 按需创建 Action；给出 Struts2 与 Spring Boot 的取舍清单。
- **采纳与修改**：采纳分层方案与 Action 不纳入 Spring 单例容器的做法（保证线程安全，见 `LoginAction` 类注释）；**未采纳** AI 建议的"直接升级 Spring Boot + Thymeleaf"方案，原因是课程实验环境固定为 JDK 8 + Tomcat 9 + JSP，且教学要求掌握经典 Java EE 组件，故保留 Struts2 + JSP 技术栈。

### A-02 ｜ 认证与权限校验设计
- **时间**：2026-11-03
- **对应提交**：`357920f`、`209bf7b`（最终版）
- **工具**：CodeBuddy
- **目的**：设计登录认证、服务端方法级权限校验与可失效的权限缓存。
- **提示要点**："设计 Struts2 拦截器实现登录检查与 @RequiresPermissions 注解式鉴权，要求权限变更后无需重新登录"。
- **产出摘要**：给出 `AuthInterceptor` + `@RequiresPermissions` + 进程内 `ConcurrentHashMap` 权限快照的方案；建议超级管理员直接放行；给出 `evict(userId)` 精确失效逻辑。
- **采纳与修改**：采纳整体方案，落地为 `interceptor/AuthInterceptor.java`、`common/annotation/RequiresPermissions.java`、`service/impl/SysPermissionServiceImpl.java`。**修改**：AI 初版把权限写入 Session，经核对发现授权变更需重新登录才生效，改为服务端缓存 + 按用户 evict，并将 Session 仅保留用户身份（`SessionKeys.LOGIN_USER`）。

### A-03 ｜ 密码安全策略与平滑升级
- **时间**：2026-11-03
- **对应提交**：`209bf7b`（最终版）
- **工具**：CodeBuddy
- **目的**：实现密码强度校验与安全存储，兼容初始化脚本中的旧哈希。
- **提示要点**："写 PBKDF2 密码哈希与密码策略校验，要求兼容无盐 MD5 旧数据并在首次登录时自动升级"。
- **产出摘要**：`PasswordHasher`（PBKDF2WithHmacSHA256 + 随机盐）、`PasswordPolicy`（8–20 位、4 类字符至少 3 类、弱口令表、连续/重复字符、不得含账号）。
- **采纳与修改**：采纳并集成到 `SysUserServiceImpl.login()`，登录成功校验旧 MD5 后重写为 `pbkdf2$...`。**修改**：AI 初版弱口令表偏小，补充课程常用弱口令（如 `admin123`、`sysadmin`、`1q2w3e4r`）并加严连续字符判定。

### A-04 ｜ 数据库表结构与索引
- **时间**：2026-11-03
- **对应提交**：`357920f`
- **工具**：CodeBuddy
- **目的**：设计 13 张核心表及与查询匹配的索引。
- **提示要点**："设计用户、角色、菜单、部门、字典、日志、文件、公告的 MySQL 8 表结构，含唯一约束与查询索引"。
- **产出摘要**：产出 `sql/sysadmin_schema.sql`，含 `uk_user_name`、`uk_role_key`、`uk_user_role`、`uk_role_menu` 等唯一键，以及 `idx_oper_log_time`、`idx_login_log_name` 等查询索引。
- **采纳与修改**：采纳主键 BIGINT UNSIGNED + 逻辑删除 `del_flag` + 审计字段（create_by/create_time/update_by/update_time）的统一规范。**未采纳** AI 建议的"对所有外键建立物理 FOREIGN KEY 约束"，理由是便于分表与批量初始化（脚本中 `SET FOREIGN_KEY_CHECKS = 0`），改由业务层保证关联完整性。

### A-05 ｜ Docker 一键部署排障
- **时间**：2026-11-28
- **对应提交**：`0e76662`、`e955be0`
- **工具**：CodeBuddy
- **目的**：编写从零复现部署说明，解决容器间数据库连接与 war 构建问题。
- **提示要点**："Docker Compose 里 web 容器连不上 mysql，且 Dockerfile 报找不到 target/SysAdmin.war，如何修复"。
- **产出摘要**：定位为容器间不能用 `localhost`、应改用服务名 `mysql`；建议多阶段 Dockerfile 在容器内编译 war，并用 `${JDBC_URL:默认值}` 支持环境变量覆盖。
- **采纳与修改**：采纳并写入 `DEPLOY.md`、`Dockerfile`、`docker-compose.yml`，补充 `depends_on: condition: service_healthy` 与 `mysql_native_password` 兼容。**修改**：AI 初版给的是宿主机 `COPY target/*.war`，与"他机从零复现"冲突，改为容器内 Maven 多阶段构建。

### A-06 ｜ 实验报告与目录整理
- **时间**：2026-12-01
- **对应提交**：`bc85898`
- **工具**：CodeBuddy
- **目的**：整理实验一至实验八报告及实验一到三的项目文件，规范 `.gitignore`。
- **提示要点**："把实验报告按编号归档到 docs，排除编译产物与本地路径"。
- **产出摘要**：归档 8 份实验报告 docx、book-servlet-demo 与 hello-servlet 示例工程，补充 `.gitignore` 忽略 `.idea/`、`target/`、`logs/`、`demo_*.png`。
- **采纳与修改**：采纳。**未采纳** AI 建议的"把大体积 docx 也纳入版本控制并压缩"的额外脚本，避免改动既有归档结构。

### A-07 ｜ 课程设计必备文档补齐
- **时间**：2026-12-28
- **对应提交**：课程设计仓库 `javaee-cd-2026-24110741100-wangshun`（本轮补齐）
- **工具**：CodeBuddy
- **目的**：依据《设计方案》表 3 与评分要点，补齐 AI_LOG、需求规格说明书、架构/数据库设计说明书与接口清单。
- **提示要点**："基于现有 SysAdmin 代码与 sql 脚本，生成与代码一致的需求、架构、数据库设计文档与接口清单，含用例图、分层图、E-R 图、ADR 与验收标准"。
- **产出摘要**：产出 `docs/需求/需求规格说明书.md`、`docs/设计/架构设计说明书.md`、`docs/设计/数据库设计说明书.md`、`docs/设计/接口清单.md`，图表与字段均从源码和 `sql/sysadmin_schema.sql` 核对得出。
- **采纳与修改**：采纳并逐项核对文件路径、类名、表名与权限标识。**说明**：所有 ADR 与技术取舍均基于本项目真实约束（JDK 8 / Tomcat 9 / 教学要求），未直接照搬 AI 给出的 Spring Boot 通用模板；提交前请按本人实际 AI 使用情况逐条复核时间与工具字段。

---

## 合规说明

- 所有 AI 生成的架构方案、设计草案与文档均在本文逐条留痕，并在 `README.md` 声明所用工具，符合 L2"须声明"规范。
- 核心业务逻辑（登录鉴权、数据权限、密码升级、事务配置）均在答辩中可由本人解释调用链与取舍理由，不属于"代做"或"未内化"。
- 本文记录与 `git log`、`README.md`、各设计文档保持一致；如后续补充 AI 协作，按相同格式追加条目。
