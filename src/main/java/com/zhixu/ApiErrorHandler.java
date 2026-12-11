package com.zhixu;

import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.servlet.NoHandlerFoundException;

@RestControllerAdvice
class ApiErrorHandler {
    private final SessionService sessions;
    private final RequestProtection protection;
    ApiErrorHandler(SessionService sessions,RequestProtection protection) { this.sessions=sessions;this.protection=protection; }
    @ExceptionHandler(ApiException.class)
    void api(ApiException error, HttpServletRequest request, HttpServletResponse response) throws IOException {
        WebContext ex=new WebContext(request,response);
        ex.json(error.status,error.status==401 ? Map.of("error",error.getMessage(),"authenticated",sessions.session(ex)!=null,"code",request.getRequestURI().equals("/api/login")?"INVALID_CREDENTIALS":"UNAUTHORIZED") : Map.of("error",error.getMessage()));
    }
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    void method(HttpServletRequest request,HttpServletResponse response) throws IOException {
        try {
            protection.preHandle(request,response,this);
            if(request.getRequestURI().equals("/api/account/recovery-email")) {
                api(new ApiException(404,"请求的内容不存在"),request,response);
            } else api(new ApiException(405,"不支持的请求方法"),request,response);
        } catch(ApiException error) { api(error,request,response); }
    }
    @ExceptionHandler({NoResourceFoundException.class,NoHandlerFoundException.class})
    void missing(HttpServletRequest request,HttpServletResponse response) throws IOException {
        // MVC has no handler to intercept for an unknown path. Keep the same authentication boundary.
        try { protection.preHandle(request,response,this); api(new ApiException(404,"请求的内容不存在"),request,response); }
        catch(ApiException error) { api(error,request,response); }
    }
    @ExceptionHandler(Exception.class)
    void failed(Exception error,HttpServletRequest request,HttpServletResponse response) throws IOException {
        System.err.println("Request failed: "+error.getClass().getSimpleName());
        new WebContext(request,response).json(500,Map.of("error","操作未完成，请稍后重试；如持续出现，请检查存储服务、连接配置和磁盘空间"));
    }
}
