package com.zhixu;

import jakarta.servlet.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/unused-manuscripts")
class UnusedManuscriptController {
    private final SessionService sessions;
    UnusedManuscriptController(SessionService sessions){this.sessions=sessions;}
    private UnusedManuscriptService service(WebContext ex){return new UnusedManuscriptService(sessions.requireStore(ex));}
    @GetMapping void list(HttpServletRequest req,HttpServletResponse res)throws Exception{WebContext ex=new WebContext(req,res);ex.json(200,service(ex).list());}
    @PostMapping void create(HttpServletRequest req,HttpServletResponse res)throws Exception{WebContext ex=new WebContext(req,res);ex.json(201,service(ex).save(null,ex.body()));}
    @PutMapping("/{id}") void update(@PathVariable("id")String id,HttpServletRequest req,HttpServletResponse res)throws Exception{WebContext ex=new WebContext(req,res);ex.json(200,service(ex).save(id,ex.body()));}
    @DeleteMapping("/{id}") void delete(@PathVariable("id")String id,HttpServletRequest req,HttpServletResponse res)throws Exception{WebContext ex=new WebContext(req,res);service(ex).delete(id,ex.body());ex.json(200,java.util.Map.of("ok",true));}
    @PostMapping("/{id}/files")
    void upload(@PathVariable("id")String id,HttpServletRequest req,HttpServletResponse res)throws Exception {
        WebContext ex=new WebContext(req,res);ApplicationStore store=sessions.requireStore(ex);
        long version;
        try{version=Long.parseLong(java.util.Objects.toString(ex.header("X-Paper-Version"),""));}catch(NumberFormatException e){throw new ApiException(400,"请提供废稿版本号");}
        if(req.getContentLengthLong()>AttachmentService.maxBytes())throw new ApiException(413,"文件超过允许大小");
        ex.json(201,new AttachmentService(store,true).upload(id,ex.decodedHeader("X-File-Name"),ex.decodedHeader("X-File-Note"),version,java.util.Objects.toString(ex.header("X-Upload-Id"),""),ex.input()));
    }
    @GetMapping("/{id}/files/{fileId}")
    void download(@PathVariable("id")String id,@PathVariable("fileId")String fileId,HttpServletRequest req,HttpServletResponse res)throws Exception {
        WebContext ex=new WebContext(req,res);ApplicationStore store=sessions.requireStore(ex);
        synchronized(store) {
            var metadata=AttachmentService.find(UnusedManuscriptService.find(store.read(),id),fileId);
            var plain=new AttachmentService(store,true).download(id,fileId);
            try{ex.sendFile(plain,Main.string(metadata,"filename"));}finally{java.nio.file.Files.deleteIfExists(plain);}
        }
    }
}
