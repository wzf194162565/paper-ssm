package com.zhixu;

import java.util.Map;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import java.net.*;
import java.nio.file.*;

@SpringBootApplication(exclude = DataSourceAutoConfiguration.class)
public class Main {
    public static void main(String[] args) throws Exception {
        Path root=Path.of(System.getProperty("app.root", ".")).toAbsolutePath().normalize();
        Path data=Path.of(System.getProperty("app.data",root.resolve("data").toString())).toAbsolutePath().normalize();
        DatabaseConfig config=new DatabaseConfig(root,data);
        int port=Integer.parseInt(config.value("app.port","PORT","8080"));
        // Give the same useful startup diagnostics before creating the Spring context.
        try(DataDirectoryLock ignored=new DataDirectoryLock(data)) {
            try(java.net.ServerSocket probe=new java.net.ServerSocket()) { probe.bind(new InetSocketAddress("127.0.0.1",port)); }
            catch(BindException e) {
                System.out.println("端口 "+port+" 已被其他程序占用，服务未启动。请通过 VM 参数 -Dapp.port=8088 更换端口。");return;
            }
        } catch(IllegalStateException e) { System.out.println(e.getMessage());return; }
        SpringApplication.run(Main.class, args);
    }
    static String string(Map<String,Object> body, String key) { return body.get(key) instanceof String s ? s : ""; }
}
