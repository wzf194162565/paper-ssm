package com.zhixu;

import jakarta.servlet.http.*;
import java.nio.file.*;
import java.util.*;
import org.springframework.core.io.ClassPathResource;
import org.springframework.web.bind.annotation.*;

@RestController
class StaticController {
    private final DatabaseConfig config;
    StaticController(DatabaseConfig config) { this.config=config; }
    @GetMapping({"/","/index.html","/app.js","/business.js","/files.js","/ledger.js","/followups.js","/styles.css","/favicon.svg"})
    void page(HttpServletRequest request,HttpServletResponse response) throws Exception {
        String file=request.getRequestURI().equals("/")?"index.html":request.getRequestURI().substring(1);
        String type=file.endsWith(".js")?"text/javascript; charset=utf-8":file.endsWith(".css")?"text/css; charset=utf-8":file.endsWith(".svg")?"image/svg+xml":"text/html; charset=utf-8";
        Path local=config.root.resolve("web").resolve(file);
        byte[] bytes;
        if(Files.isRegularFile(local))bytes=Files.readAllBytes(local);
        else try(var input=new ClassPathResource("web/"+file).getInputStream()){bytes=input.readAllBytes();}
        new WebContext(request,response).send(200,type,bytes);
    }
}
