# Spring Boot / Spring MVC / MyBatis

## 构建和运行

环境要求：JDK 17+。使用项目自带的 Maven 3.9.11 Wrapper，所有依赖版本由 `pom.xml` 中的 Spring Boot BOM 和明确声明的 MyBatis starter 版本管理。首次构建需要联网。

Windows：

```powershell
.\mvnw.cmd test package
java -jar target/zhixu.jar
```

Linux/macOS：

```bash
sh mvnw test package
java -jar target/zhixu.jar
```

Windows 也可双击 `start.cmd`。IDEA 导入 `pom.xml` 后运行 `com.zhixu.Main`，工作目录为本项目。默认地址为 http://127.0.0.1:8080，可通过 `-Dapp.port=8088` 改端口。只绑定本机；远程部署继续使用 HTTPS 反向代理。

## 配置与数据兼容

继续读取 `config/application.properties`，优先级为 Java `-D` 参数、环境变量、此本地文件、默认值。真实密码与配置文件保持 Git 忽略。

```properties
app.storage=mysql
db.host=127.0.0.1
db.port=3306
db.name=lunwen
db.username=YOUR_DATABASE_USER
db.password=YOUR_DATABASE_PASSWORD
db.sslMode=PREFERRED
```

原有 `APP_STORAGE`、`DB_*`、`MAIL_*` 环境变量保持兼容，`app.root`、`app.data`、`app.config` 可显式指定文件位置。`app.storage=file` 可继续读取旧加密文件。

迁移未修改 26 张表和 V001–V018 脚本；启动仍校验已执行迁移的 SHA-256。已有账号、密码哈希、工作空间、财务金额（整数分）、日期、备份与附件加密格式保持兼容。整库备份必须同时保存原 `data/database.key` 和附件及对应密钥；不要用新密钥替换已有密钥。

## 代码分层

- `Main` / `AppConfiguration`：Spring Boot 生命周期、配置、数据目录锁及依赖装配。
- MVC Controller：登录与密码、业务模块、附件与备份、静态页面四类接口。现有 `/api/...` 地址、JSON 格式和 HTTP 状态保留。
- `SessionService` / `RequestProtection` / `ApiErrorHandler`：原有账号会话、CSRF、来源检查、限流、统一错误响应。没有同时改换认证格式。
- 业务 Service：保留论文、客户、作者、写作者、投稿、收支和利润计算的既有规则。
- `MysqlStateMapper`：显式列与业务对象转换，保留字段类型、空值、时间精度及凭据加密。
- `BusinessRowMapper` / `BusinessRowSql`：MyBatis 读写业务表。表名、列名与排序字段来自编译期白名单，数据值使用参数绑定；每次操作都限定工作空间。
- `SqlCommandMapper`：内部固定的身份和迁移元数据 SQL，经参数绑定执行，不向 HTTP 接口暴露任意 SQL。
- `StoreTransaction`：使用 Spring `DataSourceTransactionManager`，在同一连接和可重复读事务内执行 MyBatis 读写。工作空间行锁、乐观版本、失败回滚逻辑保持兼容。

数据库 DDL 仍使用 JDBC 执行原迁移，避免重置版本记录或因迁移工具变更导致重复建表。MySQL DDL 本身会隐式提交；它与业务事务分开。文件模式不需要数据库服务。

## 测试

Maven 运行 MVC 集成测试与 SQL 参数/白名单测试：

```powershell
.\mvnw.cmd test
```

完整业务回归使用现有 Python/Node 测试。先生成 Maven 运行时类路径：

```powershell
.\mvnw.cmd test package dependency:build-classpath -Dmdep.outputFile=target/runtime-classpath.txt
python scripts/run_regression.py --jobs 2
node --test tests/frontend.test.cjs
```

MySQL 回归启动独立临时 MySQL 实例和随机端口，不使用真实 `lunwen` 数据库：

```powershell
python scripts/run_regression.py --mysql --pattern test_mysql.py --jobs 1
```

按需设置 `MYSQL_TEST_BIN` 为本机 MySQL `bin` 目录。测试数据与逐模块日志位于 `.test-data/`，不提交 Git。

## 部署包

`python scripts/package_release.py` 使用 Maven 构建，并生成只包含允许发布文件的 ZIP、tar.gz 和校验文件。部署包里的 `paper-desk.jar` 是包含 Spring Boot、MyBatis 和 MySQL 驱动的可执行 JAR；部署机只需 Java 17+，无需 Maven 或独立 JDBC 驱动。原有 Linux 安装脚本、systemd、Nginx 与数据库备份方式继续使用。
