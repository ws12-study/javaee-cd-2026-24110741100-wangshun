# SysAdmin-RBAC 部署说明（DEPLOY.md）

> 仓库地址：https://github.com/ws12-study/SysAdmin-RBAC
> 适用技术基线：JavaEE 8（`javax.*`）+ Tomcat 9 + JDK 8 + Maven 3.8+ + MySQL 8.0，未使用 JakartaEE / Tomcat 10+。

本文档面向“没有参与本项目的部署者”，从零开始完成部署与验证。提供两种方式：**Docker Compose 一键部署（推荐）** 和 **本地 Tomcat 9 手动部署**。

## 一、环境前提

### 方式 A：Docker Compose（推荐）

- Docker Desktop 4.x 或 Linux Docker Engine 20.10+
- Docker Compose v2（`docker compose version` 可输出版本号）
- 构建阶段需联网访问 Maven 中央仓库（首次构建下载依赖，约几分钟）

### 方式 B：本地 Tomcat 9

- JDK 8（`java -version` 显示 1.8.x）
- Maven 3.8+（`mvn -v`）
- Tomcat 9.x（解压版即可，不要使用 Tomcat 10+）
- MySQL 8.0

## 二、获取源码

```bash
git clone https://github.com/ws12-study/SysAdmin-RBAC.git
cd SysAdmin-RBAC
```

## 三、数据库初始化

### Docker 方式（自动）

`docker-compose.yml` 已将 `./sql/init.sql` 挂载到 MySQL 容器的 `/docker-entrypoint-initdb.d/init.sql`。**首次启动**（数据目录为空时）会自动执行：

- 创建数据库 `sysadmin`（utf8mb4）
- 创建 13 张表
- 插入初始数据，默认管理员账号 `admin` / `admin123`
- 将 root 认证方式设为 `mysql_native_password`，兼容老版本 JDBC 驱动

> 注意：初始化脚本只在数据库首次创建时执行。若需重跑，执行 `docker compose down -v` 删除数据卷后再启动。

### 本地 MySQL 方式（手动）

```bash
mysql -uroot -p -e "CREATE DATABASE IF NOT EXISTS sysadmin DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;"
mysql -uroot -p sysadmin < sql/init.sql
```

验证：

```bash
mysql -uroot -p -e "USE sysadmin; SHOW TABLES;"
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

1. 确认 `src/main/resources/jdbc.properties` 中的地址指向本地 MySQL（默认 `127.0.0.1:3306/sysadmin`、账号 `root`、密码 `123456`；如不一致请修改）。
2. 构建 war：

```bash
mvn clean package
```

3. 将 `target/SysAdmin.war` 复制到 `$CATALINA_HOME/webapps/`。
4. 启动 Tomcat：`$CATALINA_HOME/bin/startup.bat`（Windows）或 `startup.sh`（Linux/macOS）。

## 五、验证访问

浏览器打开：

```
http://localhost:8080/SysAdmin
```

使用默认账号 `admin` / `admin123` 登录。登录后检查：

- 顶栏菜单按当前用户权限渲染；
- “用户管理”列表能显示数据，且数据范围与角色 `data_scope` 一致；
- 修改用户状态、角色授权后，返回列表可见更新结果。

非 IDE 验证：在另一台电脑或手机（与宿主机同网段）访问 `http://<宿主机IP>:8080/SysAdmin`，确认可登录并查询。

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
| 访问 `/SysAdmin` 返回 404 | war 名或上下文路径不对；webapps 中有旧包残留 | 上下文路径由 war 文件名决定，必须是 `SysAdmin.war`；查看 `docker compose logs web` |
| 8080 / 3306 端口被占用 | 本机已有服务占用 | `netstat -ano \| findstr :8080` 定位；把 compose 端口映射改为 `"9090:8080"` 等 |
| 表不存在 | 初始化脚本未执行 | 仅首次建库时执行；用 `docker compose down -v` 清卷后重新 `up -d --build` |
| 页面中文乱码 | 编码参数缺失 | 确认 JDBC_URL 含 `characterEncoding=UTF-8` 与 `serverTimezone=Asia/Shanghai` |

## 八、安全提示（教学演示专用）

默认密码 `123456` / `admin123` 仅用于课程演示。若部署到公网环境，请务必修改 `docker-compose.yml` 中的 `MYSQL_ROOT_PASSWORD`、`JDBC_PASSWORD` 以及数据库中的管理员密码，并限制 3306 端口暴露范围。
