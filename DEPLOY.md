# SysAdmin 通用后台用户权限与数据字典系统部署说明（DEPLOY.md）

> 仓库地址：https://github.com/ws12-study/javaee-cd-2026-24110741100-wangshun
> 适用技术基线：JavaEE 8（`javax.*`）+ Tomcat 9 + JDK 8 + Maven 3.8+ + MySQL 8.0，未使用 JakartaEE / Tomcat 10+。

本文档面向“没有参与本项目的部署者”，从零开始完成部署与验证。提供两种方式：**Docker Compose 一键部署（推荐）** 和 **本地 Tomcat 9 手动部署**，并在第五节给出本地 Tomcat 启动后的访问地址、默认账号与关键功能测试用例。

## 一、环境前提

### 方式 A：Docker Compose（推荐）

- Docker Desktop 4.x 或 Linux Docker Engine 20.10+
- Docker Compose v2（`docker compose version` 可输出版本号）
- 构建阶段需联网访问 Maven 中央仓库（首次构建下载依赖，约几分钟）

### 方式 B：本地 Tomcat 9

- JDK 8（`java -version` 显示 1.8.x）
- Maven 3.8+（`mvn -v`）
- Tomcat 9.x（解压版即可，不要使用 Tomcat 10+）
- MySQL 8.0（已启动，3306 端口可连接）

## 二、获取源码

```bash
git clone https://github.com/ws12-study/javaee-cd-2026-24110741100-wangshun.git
cd javaee-cd-2026-24110741100-wangshun
```

> 正式项目源码位于 `src/main/java/com/yourname/**` 与 `src/main/webapp/**`；`experiments/phase1-lab-code/` 仅为前期实验示例，不参与正式 WAR 构建，无需部署。

## 三、数据库初始化

### Docker 方式（自动）

`docker-compose.yml` 已将 `./sql/init.sql` 挂载到 MySQL 容器的 `/docker-entrypoint-initdb.d/init.sql`。**首次启动**（数据目录为空时）会自动执行：

- 创建数据库 `sysadmin`（utf8mb4）
- 创建 13 张 `sys_*` 表（含 `sys_role_dept`，不含实验示例 `book` 表）
- 插入初始数据，默认管理员账号 `admin` / `admin123`
- 将 root 认证方式设为 `mysql_native_password`，兼容老版本 JDBC 驱动

> 注意：初始化脚本只在数据库首次创建时执行。若需重跑，执行 `docker compose down -v` 删除数据卷后再启动。

### 本地 MySQL 方式（手动）

`sql/init.sql` 已包含建库语句（库名统一小写 `sysadmin`），在仓库根目录执行：

```bash
mysql -uroot -p --default-character-set=utf8mb4 < sql/init.sql
```

验证表结构（应输出 13 张 `sys_*` 表，包含 `sys_role_dept`，不含 `book` 表）：

```bash
mysql -uroot -p -e "USE sysadmin; SHOW TABLES;"
mysql -uroot -p -e "USE sysadmin; SELECT COUNT(*) AS table_count FROM information_schema.tables WHERE table_schema='sysadmin';"
```

## 四、启动应用

### 方式 A：Docker Compose 一键启动

```bash
docker compose config                 # 校验配置
docker compose up -d --build          # 构建镜像并启动 mysql + web
docker compose ps                     # 查看状态，mysql 应为 Healthy
docker compose logs -f web            # 查看 Tomcat 启动日志
```

`Dockerfile` 为多阶段构建：第一阶段用 `maven:3.9-eclipse-temurin-8` 执行 `mvn -B clean package -DskipTests` 编译 war；第二阶段基于 `tomcat:9.0-jdk8`，清空默认 webapps 后把 `SysAdmin.war` 部署进去。因此**无需在本地安装 Maven 或预先打包 war**。

关键环境变量（`docker-compose.yml` 中 web 服务）：

| 变量 | 值 | 说明 |
| --- | --- | --- |
| `JDBC_URL` | `jdbc:mysql://mysql:3306/sysadmin?...` | Docker 网络内必须用服务名 `mysql`，不能用 `localhost` |
| `JDBC_USERNAME` | `root` | 数据库账号 |
| `JDBC_PASSWORD` | `123456` | 与 mysql 服务 `MYSQL_ROOT_PASSWORD` 保持一致 |

这些变量会覆盖 `src/main/resources/jdbc.properties` 中的 `${JDBC_URL:默认值}` 占位符。

### 方式 B：本地 Tomcat 9 部署

1. 确认 JDK 8、Maven、MySQL 已就绪，且已完成第三节数据库初始化。
2. 确认数据库连接参数：`src/main/resources/jdbc.properties` 默认连接 `127.0.0.1:3306/sysadmin`，账号 `root`、密码 `123456`；如本机不一致，可用环境变量 `JDBC_URL`、`JDBC_USERNAME`、`JDBC_PASSWORD` 覆盖，或修改该文件（不要提交真实生产密码）。
3. 在仓库根目录构建 WAR（同时运行配置冒烟测试）：

```bash
mvn -B clean package
```

构建成功后生成 `target/SysAdmin.war`。`ConfigSmokeTest` 中不依赖数据库的 3 项检查必须通过；与本机 MySQL 连通检查在 3306 可连接时执行，否则自动跳过。

4. 将 WAR 复制到 Tomcat 的 `webapps` 目录（文件名必须为 `SysAdmin.war`，它决定上下文路径 `/SysAdmin`）：

```bash
# Windows CMD
copy target\SysAdmin.war "%CATALINA_HOME%\webapps\SysAdmin.war"

# Linux / macOS / Git Bash
cp target/SysAdmin.war "$CATALINA_HOME/webapps/SysAdmin.war"
```

若 `webapps` 下存在旧的 `SysAdmin` 解压目录或旧 WAR，请先删除，避免旧页面/旧类残留。

5. 启动 Tomcat。建议首次在前台运行以便查看日志：

```bash
# Windows
%CATALINA_HOME%\bin\catalina.bat run

# Linux / macOS
"$CATALINA_HOME/bin/catalina.sh" run

# 或使用后台脚本
%CATALINA_HOME%\bin\startup.bat
"$CATALINA_HOME/bin/startup.sh"
```

6. 确认启动成功：控制台或 `logs/catalina.out`（Windows 为 `logs/catalina.<日期>.log`）中出现 `Deployment of web application archive ... SysAdmin.war has finished`，且无数据库连接异常、Spring 初始化异常或端口占用错误。默认端口为 8080，如修改了 `server.xml` 请替换下方访问地址中的端口。

## 五、本地 Tomcat 启动后的验证步骤

### 5.1 访问地址与默认账号

| 项目 | 地址 / 值 | 说明 |
| --- | --- | --- |
| 系统首页 | `http://localhost:8080/SysAdmin/` | 根目录 `index.jsp` 自动重定向到登录入口 |
| 登录页 | `http://localhost:8080/SysAdmin/login_input.action` | 转发到 `/WEB-INF/jsp/login.jsp`；`/WEB-INF/` 下 JSP 受保护，不能直接输入 `/SysAdmin/WEB-INF/jsp/login.jsp` 访问 |
| 登录后首页 | `http://localhost:8080/SysAdmin/index.action` | 需登录，展示顶部菜单和首页概览 |
| 超级管理员 | `admin / admin123` | 角色 `admin`，`AuthInterceptor` 直接放行全部功能 |
| 普通角色用户 | `test / admin123` | 角色 `common`，默认只有本部门数据范围和 `system:user:list`，访问未授权菜单应返回 403 |

> 默认密码仅用于课程演示与本地验收，部署到其他环境后请立即修改。

### 5.2 关键功能测试用例

按以下顺序在浏览器中执行（建议打开开发者工具 Network 面板查看 HTTP 状态码与重定向）：

| 编号 | 测试功能 | 操作步骤 | 预期结果 |
| --- | --- | --- | --- |
| TC-01 | 首页与登录入口 | 访问 `http://localhost:8080/SysAdmin/` | 重定向到 `login_input.action`，页面显示“SysAdmin 登录”表单、账号/密码输入框和初始账号提示 |
| TC-02 | 未登录访问受保护功能 | 清理浏览器会话后直接访问 `http://localhost:8080/SysAdmin/role_list.action` | 不显示角色数据，展示登录页面（或跳转到登录入口）；不能绕过登录访问后台功能 |
| TC-03 | 管理员登录闭环 | 在登录页输入 `admin / admin123` 点击登录 | 登录成功并进入 `index.action`，顶部显示系统菜单；首页可正常加载数据，登录日志中新增一条成功记录 |
| TC-04 | 权限拦截返回 403 | 退出登录，改用 `test / admin123` 登录；访问 `http://localhost:8080/SysAdmin/role_list.action` | Network 中该请求 HTTP 状态码为 **403**，页面显示“403 · 没有访问权限”；`test` 用户未获 `system:role:list` 权限，不能查看角色列表 |
| TC-05 | 角色管理 CRUD | 重新用 `admin / admin123` 登录，进入“角色管理”（`role_list.action`）：① 点击“新增角色”，填写角色名称（如 `验收角色`）、权限字符（如 `qa_role`）、排序、数据范围并勾选菜单，保存；② 在列表点击“编辑/授权”修改名称或菜单后保存；③ 对刚创建且未分配用户的角色点击“删除”并确认 | ① 保存后回到角色列表并提示“角色保存成功”，列表出现新角色及所选数据范围；② 编辑保存后列表显示修改结果；③ 删除后该角色从列表消失，无异常页面 |
| TC-06 | 用户管理与授权入口 | 以 `admin` 进入“用户管理”（`user_list.action`），对 `test` 用户执行“分配角色”或启用/停用操作并保存 | 页面可打开用户列表、角色勾选页，保存后回到列表且状态/角色变更可见；对应操作可在“操作日志”中查询到记录 |
| TC-07 | 退出登录 | 点击退出或访问 `logout.action` | 会话失效并回到登录页；再次访问 `index.action` 需要重新登录 |

### 5.3 验收判定

- TC-01 至 TC-07 全部符合预期，即视为本地 Tomcat 核心闭环（登录页面、会话认证、403 权限拦截、角色管理 CRUD）可用。
- 若 TC-04 只看到 403 页面但 Network 状态码不是 403，请确认使用的是包含 `AuthInterceptor` 设置 `HttpServletResponse.SC_FORBIDDEN` 的最新代码，并清理 Tomcat `work` 目录后重新部署。
- 若页面 404，请核对 WAR 文件名与访问上下文是否为 `/SysAdmin`；若登录时报数据库连接错误，先按第三节与第七节排查 MySQL。

### 5.4 非 IDE 验证（可选）

在另一台电脑或手机（与宿主机同网段）访问 `http://<宿主机IP>:8080/SysAdmin`，确认可登录并查询。使用 Docker 时如修改端口映射为 `"9090:8080"`，将地址端口替换为 `9090`。

## 六、常用运维命令

```bash
docker compose ps                 # 状态
docker compose logs -f mysql      # 数据库日志
docker compose logs -f web        # 应用日志
docker compose restart web        # 重启应用
docker compose down               # 停止并删除容器（数据卷保留）
docker compose down -v            # 停止并删除容器与数据卷（清空数据库）
```

## 七、常见问题（故障分支）

| 现象 | 可能原因 | 处理 |
| --- | --- | --- |
| `docker: Cannot connect to the Docker daemon` | Docker 未启动 | 启动 Docker Desktop / dockerd |
| 构建报 `COPY failed: .../target/SysAdmin.war: no such file` | 使用了旧版“直接拷贝本地 war”的 Dockerfile | 确认使用仓库中的多阶段 `Dockerfile`；不要手工改回 COPY 本地路径 |
| `web` 启动即报 `Communications link failure` | JDBC_URL 写了 `localhost`，或 MySQL 未就绪 | 主机必须是服务名 `mysql`；确认 `depends_on: condition: service_healthy` |
| 登录报认证插件错误 | MySQL 8 默认 `caching_sha2_password` 与老驱动不兼容 | 确认 compose 中 `command: --default-authentication-plugin=mysql_native_password` 且 `init.sql` 执行过 `ALTER USER ... mysql_native_password` |
| 访问 `/SysAdmin` 返回 404 | war 名或上下文路径不对；webapps 中有旧包残留 | 上下文路径由 war 文件名决定，必须是 `SysAdmin.war`；查看 `docker compose logs web` 或 Tomcat 日志 |
| 8080 / 3306 端口被占用 | 本机已有服务占用 | 用 `netstat -ano` 找到监听 8080 或 3306 的 PID，再用 `tasklist` 核对进程；把 compose 端口映射改为 `"9090:8080"` 等，或修改 Tomcat `server.xml` |
| 表不存在 | 初始化脚本未执行 | 仅首次建库时执行；用 `docker compose down -v` 清卷后重新 `up -d --build`，再核对 `SHOW TABLES;` 为 13 张表 |
| 页面中文乱码 | 编码参数缺失 | 确认 JDBC_URL 含 `characterEncoding=UTF-8` 与 `serverTimezone=Asia/Shanghai` |
| 权限不足页面出现但 Network 状态码为 200 | 部署了旧版本代码 | 使用最新 `AuthInterceptor`（无权限时 `setStatus(403)`），清理 `webapps/SysAdmin` 与 `work` 后重新打包部署 |

## 八、安全提示（教学演示专用）

默认密码 `123456` / `admin123` 仅用于课程演示。若部署到公网环境，请务必修改 `docker-compose.yml` 中的 `MYSQL_ROOT_PASSWORD`、`JDBC_PASSWORD` 以及数据库中的管理员密码，并限制 3306 端口暴露范围。
