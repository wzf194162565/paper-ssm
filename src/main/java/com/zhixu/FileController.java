package com.zhixu;

import jakarta.servlet.http.*;
import java.nio.file.*;
import java.util.*;
import org.springframework.web.bind.annotation.*;
import static com.zhixu.Main.string;

@RestController
@RequestMapping("/api")
class FileController {
    private final SessionService sessions;
    FileController(SessionService sessions) { this.sessions=sessions; }
    @PostMapping("/papers/{id}/files")
    void upload(@PathVariable("id") String id,HttpServletRequest request,HttpServletResponse response)throws Exception {
        WebContext ex=new WebContext(request,response);ApplicationStore vault=sessions.requireStore(ex);
        long version;
        try{version=Long.parseLong(Objects.toString(ex.header("X-Paper-Version"),""));}catch(NumberFormatException e){throw new ApiException(400,"请提供论文版本号");}
        if(request.getContentLengthLong()>AttachmentService.maxBytes())throw new ApiException(413,"文件超过允许大小");
        ex.json(201,new AttachmentService(vault).upload(id,ex.decodedHeader("X-File-Name"),ex.decodedHeader("X-File-Note"),version,Objects.toString(ex.header("X-Upload-Id"),""),ex.input(),Objects.toString(ex.header("X-Transaction-Id"),"")));
    }
    @GetMapping("/papers/{id}/files/{fileId}")
    void download(@PathVariable("id")String id,@PathVariable("fileId")String fileId,HttpServletRequest request,HttpServletResponse response)throws Exception {
        WebContext ex=new WebContext(request,response);ApplicationStore vault=sessions.requireStore(ex);
        synchronized(vault) {
            AttachmentService files=new AttachmentService(vault);
            Map<String,Object> file=AttachmentService.find(PaperService.find(vault.read(),id),fileId);
            Path plain=files.download(id,fileId);
            try{ex.sendFile(plain,string(file,"filename"));}finally{Files.deleteIfExists(plain);}
        }
    }
    @GetMapping("/backup")
    void backup(HttpServletRequest request,HttpServletResponse response)throws Exception {
        WebContext ex=new WebContext(request,response);ApplicationStore vault=sessions.requireStore(ex);
        synchronized(vault) {
            if(!AttachmentService.all(vault.read()).isEmpty()) {
                Path archive=AttachmentArchive.backup(vault);
                try{ex.sendFile(archive,"paper-desk-"+java.time.LocalDate.now()+".zip");}finally{Files.deleteIfExists(archive);}
            } else {
                response.setHeader("Content-Disposition","attachment; filename=paper-desk-"+java.time.LocalDate.now()+".vault");
                ex.send(200,"application/octet-stream",vault.backup());
            }
        }
    }
    @PostMapping("/restore-archive")
    void restoreArchive(HttpServletRequest request,HttpServletResponse response)throws Exception {
        WebContext ex=new WebContext(request,response);ApplicationStore vault=sessions.requireStore(ex);
        AttachmentArchive.restore(vault,ex.input(),ex.decodedHeader("X-Backup-Password"));ex.json(200,Map.of("ok",true));
    }
    @PostMapping("/restore")
    void restore(HttpServletRequest request,HttpServletResponse response)throws Exception {
        WebContext ex=new WebContext(request,response);ApplicationStore vault=sessions.requireStore(ex);Map<String,Object> body=ex.body();
        try {
            byte[] encoded=Base64.getDecoder().decode(string(body,"backup"));
            if(encoded.length>8*1024*1024)throw new ApiException(413,"备份文件过大");
            synchronized(vault) {
                if(!AttachmentService.all(Vault.readBackup(encoded,string(body,"password"))).isEmpty())throw new ApiException(400,"包含稿件的备份请使用完整 ZIP 备份恢复");
                List<Map<String,Object>> previous=AttachmentService.all(vault.read());
                vault.restore(encoded,string(body,"password"));new AttachmentService(vault).removeBlobs(previous);
            }
        } catch(IllegalArgumentException e){throw new ApiException(400,"备份文件格式不正确");}
        ex.json(200,Map.of("ok",true));
    }
}
