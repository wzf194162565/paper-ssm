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
}
