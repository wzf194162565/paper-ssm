package com.zhixu;

import jakarta.servlet.http.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Request/response utilities shared by MVC controllers; no routing or session state. */
record WebContext(HttpServletRequest request, HttpServletResponse response) {
    String header(String name) { return request.getHeader(name); }
    String ip() { return request.getRemoteAddr(); }
    InputStream input() throws IOException { return request.getInputStream(); }
    Map<String,Object> body() throws IOException {
        byte[] bytes = input().readNBytes(12 * 1024 * 1024 + 1);
        if (bytes.length > 12 * 1024 * 1024) throw new ApiException(413, "请求过大，单次请求最多 12MB");
        try { return Json.object(Json.parse(new String(bytes, StandardCharsets.UTF_8))); }
        catch (IllegalArgumentException e) { throw new ApiException(400, "JSON 格式不正确"); }
    }
    void json(int status, Object body) throws IOException { send(status,"application/json; charset=utf-8",Json.write(body).getBytes(StandardCharsets.UTF_8)); }
    void send(int status, String type, byte[] body) throws IOException {
        response.setStatus(status); response.setContentType(type); response.setContentLengthLong(body.length); response.getOutputStream().write(body);
    }
    String decodedHeader(String name) {
        try { return URLDecoder.decode(Objects.toString(header(name),""),StandardCharsets.UTF_8); }
        catch (IllegalArgumentException e) { throw new ApiException(400,"文件请求参数格式无效"); }
    }
    void sendFile(Path file, String name) throws IOException {
        String encoded=URLEncoder.encode(name,StandardCharsets.UTF_8).replace("+","%20");
        String extension=name.contains(".")?name.substring(name.lastIndexOf('.')).toLowerCase(Locale.ROOT):"";
        if(!extension.matches("\\.[a-z0-9]{1,10}"))extension="";
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition","attachment; filename=paper-desk-download"+extension+"; filename*=UTF-8''"+encoded);
        response.setContentLengthLong(Files.size(file));
        Files.copy(file,response.getOutputStream());
    }
}
