package com.zhixu;

import java.nio.file.*;
import org.springframework.context.annotation.*;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.boot.web.servlet.server.ConfigurableServletWebServerFactory;

@Configuration
class AppConfiguration {
    @Bean DatabaseConfig databaseConfig() throws Exception {
        Path root = Path.of(System.getProperty("app.root", ".")).toAbsolutePath().normalize();
        Path data = Path.of(System.getProperty("app.data", root.resolve("data").toString())).toAbsolutePath().normalize();
        DatabaseConfig config = new DatabaseConfig(root, data);
        if (System.getProperty("app.fileMaxMb") == null) System.setProperty("app.fileMaxMb", config.value("app.fileMaxMb", "APP_FILE_MAX_MB", "50"));
        AttachmentService.maxBytes();
        return config;
    }
    @Bean(destroyMethod="close") DataDirectoryLock dataDirectoryLock(DatabaseConfig config) throws Exception { return new DataDirectoryLock(config.data); }
    @Bean ApplicationStore applicationStore(DatabaseConfig config, DataDirectoryLock lock) throws Exception {
        return config.storage.equals("mysql") ? new MysqlStore(config) : new Vault(config.data);
    }
    @Bean AccountRegistry accountRegistry(ApplicationStore store, DatabaseConfig config) { return new AccountRegistry(store, config.data); }
    @Bean SmtpMailer smtpMailer(DatabaseConfig config) { return new SmtpMailer(config); }
    @Bean WebServerFactoryCustomizer<ConfigurableServletWebServerFactory> localServer(DatabaseConfig config) {
        return factory -> {
            try { factory.setAddress(java.net.InetAddress.getByName("127.0.0.1")); }
            catch (java.net.UnknownHostException e) { throw new IllegalStateException(e); }
            factory.setPort(Integer.parseInt(config.value("app.port", "PORT", "8080")));
        };
    }
    @Bean org.apache.ibatis.session.SqlSessionFactory sqlSessionFactory(DatabaseConfig config) { return config.mybatis().factory(); }
    @Bean org.springframework.transaction.PlatformTransactionManager transactionManager(DatabaseConfig config) { return config.transactionManager(); }
}
