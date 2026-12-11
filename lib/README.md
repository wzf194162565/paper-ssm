# MySQL JDBC 驱动

Spring Boot 版本通过 Maven 的 `com.mysql:mysql-connector-j` 依赖自动下载驱动，版本由 Spring Boot BOM 管理，并随 `target/zhixu.jar` 打包。无需手动下载或配置 `lib/*`。旧版留下的驱动文件不会参与新版构建。
