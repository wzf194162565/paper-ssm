package com.zhixu;

import jakarta.servlet.http.*;
import java.util.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.*;
import org.springframework.web.servlet.config.annotation.*;

@Component
class RequestProtection implements HandlerInterceptor, WebMvcConfigurer {
    private final SessionService sessions;
    RequestProtection(SessionService sessions) { this.sessions=sessions; }
    public void addInterceptors(InterceptorRegistry registry) { registry.addInterceptor(this); }
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        response.setHeader("Cache-Control","no-store");
        response.setHeader("X-Content-Type-Options","nosniff");
        response.setHeader("X-Frame-Options","DENY");
        response.setHeader("Referrer-Policy","no-referrer");
        response.setHeader("Content-Security-Policy","default-src 'self'; script-src 'self'; style-src 'self' 'unsafe-inline'; img-src 'self' data:; connect-src 'self'; object-src 'none'; base-uri 'none'; frame-ancestors 'none'; form-action 'self'");
        String host=request.getHeader("Host"), path=request.getRequestURI(), method=request.getMethod();
        int port=request.getLocalPort();
        if (!Set.of("127.0.0.1:"+port,"localhost:"+port).contains(host==null?"":host)) throw new ApiException(403,"请通过本机地址访问系统");
        if (!path.startsWith("/api/")) return true;
        if (!Set.of("GET","POST","PUT","DELETE").contains(method)) throw new ApiException(405,"不支持的请求方法");
        boolean mutation=!method.equals("GET");
        if (mutation) {
            String origin=request.getHeader("Origin"), type=request.getContentType();
            if (origin!=null && !origin.equals("http://"+host)) throw new ApiException(403,"请求来源无效");
            boolean binary=method.equals("POST") && (path.matches("/api/(papers|unused-manuscripts)/[0-9a-f\\-]{36}/files") || path.equals("/api/restore-archive"));
            if(type==null || !type.toLowerCase(Locale.ROOT).split(";",2)[0].trim().equals(binary?"application/octet-stream":"application/json")) throw new ApiException(415,"请求格式不正确");
        }
        if (Set.of("/api/session","/api/register/code","/api/register","/api/setup","/api/login","/api/password-reset/code","/api/password-reset").contains(path)) return true;
        SessionService.Session session=sessions.session(new WebContext(request,response));
        if(session==null)throw new ApiException(401,"登录已失效，请重新登录");
        if(mutation && !session.csrf().equals(request.getHeader("X-CSRF-Token")))throw new ApiException(403,"请求校验失败，请刷新页面");
        return true;
    }
}
