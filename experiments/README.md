# experiments 目录说明

本目录集中存放《Java EE 及高级开发课程设计》前期实验阶段的示例工程，**不属于课程设计正式项目代码**。按老师建议统一归入 `phase1-lab-code/`：

- `phase1-lab-code/book-servlet-demo/`：实验二 JSP + Servlet + JDBC CRUD 示例工程（含 `book_db.sql` 图书示例库脚本）
- `phase1-lab-code/hello-servlet/`：实验一 Servlet 环境搭建示例

课程设计正式项目（题目 M.5A 通用后台用户权限与数据字典系统）的源码统一位于：

- `src/main/java/com/yourname/action`：表现层 Struts2 Action
- `src/main/java/com/yourname/service`、`service/impl`：Spring 业务层
- `src/main/java/com/yourname/mapper`：MyBatis 持久层接口
- `src/main/resources/struts.xml`、`applicationContext.xml`、`com/yourname/mapper/*.xml`：框架配置
- `sql/`：正式项目的建库与初始化脚本（13 张 `sys_*` 表，库名 `sysadmin`）

> 说明：`phase1-lab-code/book-servlet-demo/book_db.sql` 只用于图书示例（`book_db.book` 表），与本系统 13 张表无关，不属于正式数据库脚本。请勿将 `experiments/` 下的代码与正式项目混淆。
