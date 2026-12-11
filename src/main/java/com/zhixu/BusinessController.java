package com.zhixu;

import jakarta.servlet.http.*;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
class BusinessController {
    private final SessionService sessions;
    BusinessController(SessionService sessions) { this.sessions=sessions; }
    @GetMapping("/writers")
    void listWriters(HttpServletRequest request,HttpServletResponse response) throws Exception {
        WebContext ex=new WebContext(request,response);
        ApplicationStore vault=sessions.requireStore(ex);
        PaperService papers=new PaperService(vault); BusinessService business=new BusinessService(vault); WriterService writers=new WriterService(vault);
        ex.json(200,writers.list());
    }
    @PostMapping("/writers")
    void createWriter(HttpServletRequest request,HttpServletResponse response) throws Exception {
        WebContext ex=new WebContext(request,response);
        ApplicationStore vault=sessions.requireStore(ex);
        PaperService papers=new PaperService(vault); BusinessService business=new BusinessService(vault); WriterService writers=new WriterService(vault);
        ex.json(201,writers.create(ex.body()));
    }
    @GetMapping("/writers/{id}")
    void getWriter(@PathVariable("id") String id,HttpServletRequest request,HttpServletResponse response) throws Exception {
        WebContext ex=new WebContext(request,response);
        ApplicationStore vault=sessions.requireStore(ex);
        PaperService papers=new PaperService(vault); BusinessService business=new BusinessService(vault); WriterService writers=new WriterService(vault);
        ex.json(200,writers.get(id));
    }
    @PutMapping("/writers/{id}")
    void updateWriter(@PathVariable("id") String id,HttpServletRequest request,HttpServletResponse response) throws Exception {
        WebContext ex=new WebContext(request,response);
        ApplicationStore vault=sessions.requireStore(ex);
        PaperService papers=new PaperService(vault); BusinessService business=new BusinessService(vault); WriterService writers=new WriterService(vault);
        ex.json(200,writers.update(id,ex.body()));
    }
    @GetMapping("/papers")
    void listPapers(HttpServletRequest request,HttpServletResponse response) throws Exception {
        WebContext ex=new WebContext(request,response);
        ApplicationStore vault=sessions.requireStore(ex);
        PaperService papers=new PaperService(vault); BusinessService business=new BusinessService(vault); WriterService writers=new WriterService(vault);
        ex.json(200,papers.list());
    }
    @PostMapping("/papers")
    void createPaper(HttpServletRequest request,HttpServletResponse response) throws Exception {
        WebContext ex=new WebContext(request,response);
        ApplicationStore vault=sessions.requireStore(ex);
        PaperService papers=new PaperService(vault); BusinessService business=new BusinessService(vault); WriterService writers=new WriterService(vault);
        ex.json(201,papers.create(ex.body()));
    }
    @GetMapping("/papers/{id}")
    void getPaper(@PathVariable("id") String id,HttpServletRequest request,HttpServletResponse response) throws Exception {
        WebContext ex=new WebContext(request,response);
        ApplicationStore vault=sessions.requireStore(ex);
        PaperService papers=new PaperService(vault); BusinessService business=new BusinessService(vault); WriterService writers=new WriterService(vault);
        ex.json(200,papers.get(id));
    }
    @PutMapping("/papers/{id}")
    void updatePaper(@PathVariable("id") String id,HttpServletRequest request,HttpServletResponse response) throws Exception {
        WebContext ex=new WebContext(request,response);
        ApplicationStore vault=sessions.requireStore(ex);
        PaperService papers=new PaperService(vault); BusinessService business=new BusinessService(vault); WriterService writers=new WriterService(vault);
        ex.json(200,papers.update(id,ex.body()));
    }
    @GetMapping("/account/authors")
    void authors(HttpServletRequest request,HttpServletResponse response) throws Exception {
        WebContext ex=new WebContext(request,response);
        ApplicationStore vault=sessions.requireStore(ex);
        PaperService papers=new PaperService(vault); BusinessService business=new BusinessService(vault); WriterService writers=new WriterService(vault);
        ex.json(200,business.accountAuthors());
    }
    @GetMapping("/customers")
    void listCustomers(HttpServletRequest request,HttpServletResponse response) throws Exception {
        WebContext ex=new WebContext(request,response);
        ApplicationStore vault=sessions.requireStore(ex);
        PaperService papers=new PaperService(vault); BusinessService business=new BusinessService(vault); WriterService writers=new WriterService(vault);
        ex.json(200,business.customers());
    }
    @PostMapping("/customers")
    void createCustomer(HttpServletRequest request,HttpServletResponse response) throws Exception {
        WebContext ex=new WebContext(request,response);
        ApplicationStore vault=sessions.requireStore(ex);
        PaperService papers=new PaperService(vault); BusinessService business=new BusinessService(vault); WriterService writers=new WriterService(vault);
        ex.json(201,business.createCustomer(ex.body()));
    }
    @GetMapping("/customers/{id}")
    void getCustomer(@PathVariable("id") String id,HttpServletRequest request,HttpServletResponse response) throws Exception {
        WebContext ex=new WebContext(request,response);
        ApplicationStore vault=sessions.requireStore(ex);
        PaperService papers=new PaperService(vault); BusinessService business=new BusinessService(vault); WriterService writers=new WriterService(vault);
        ex.json(200,business.customer(id));
    }
    @PutMapping("/customers/{id}")
    void updateCustomer(@PathVariable("id") String id,HttpServletRequest request,HttpServletResponse response) throws Exception {
        WebContext ex=new WebContext(request,response);
        ApplicationStore vault=sessions.requireStore(ex);
        PaperService papers=new PaperService(vault); BusinessService business=new BusinessService(vault); WriterService writers=new WriterService(vault);
        ex.json(200,business.updateCustomer(id,ex.body()));
    }
    @PostMapping("/papers/{id}/writer-reassignment")
    void reassign(@PathVariable("id") String id,HttpServletRequest request,HttpServletResponse response) throws Exception {
        WebContext ex=new WebContext(request,response);
        ApplicationStore vault=sessions.requireStore(ex);
        PaperService papers=new PaperService(vault); BusinessService business=new BusinessService(vault); WriterService writers=new WriterService(vault);
        ex.json(200,papers.reassignWriter(id,ex.body()));
    }
    @PostMapping("/papers/{id}/followups")
    void addFollowUp(@PathVariable("id") String id,HttpServletRequest request,HttpServletResponse response) throws Exception {
        WebContext ex=new WebContext(request,response);
        ApplicationStore vault=sessions.requireStore(ex);
        PaperService papers=new PaperService(vault); BusinessService business=new BusinessService(vault); WriterService writers=new WriterService(vault);
        ex.json(201,papers.saveFollowUp(id,null,ex.body()));
    }
    @PutMapping("/papers/{id}/followups/{child}")
    void updateFollowUp(@PathVariable("id") String id,@PathVariable("child") String child,HttpServletRequest request,HttpServletResponse response) throws Exception {
        WebContext ex=new WebContext(request,response);
        ApplicationStore vault=sessions.requireStore(ex);
        PaperService papers=new PaperService(vault); BusinessService business=new BusinessService(vault); WriterService writers=new WriterService(vault);
        ex.json(200,papers.saveFollowUp(id,child,ex.body()));
    }
    @PutMapping("/papers/{id}/publication-fee")
    void publicationFee(@PathVariable("id") String id,HttpServletRequest request,HttpServletResponse response) throws Exception {
        WebContext ex=new WebContext(request,response);
        ApplicationStore vault=sessions.requireStore(ex);
        PaperService papers=new PaperService(vault); BusinessService business=new BusinessService(vault); WriterService writers=new WriterService(vault);
        ex.json(200,papers.publicationFee(id,ex.body()));
    }
    @PostMapping("/papers/{id}/termination")
    void terminate(@PathVariable("id") String id,HttpServletRequest request,HttpServletResponse response) throws Exception {
        WebContext ex=new WebContext(request,response);
        ApplicationStore vault=sessions.requireStore(ex);
        PaperService papers=new PaperService(vault); BusinessService business=new BusinessService(vault); WriterService writers=new WriterService(vault);
        ex.json(200,papers.terminate(id,ex.body(),false));
    }
    @PutMapping("/papers/{id}/termination")
    void updateTermination(@PathVariable("id") String id,HttpServletRequest request,HttpServletResponse response) throws Exception {
        WebContext ex=new WebContext(request,response);
        ApplicationStore vault=sessions.requireStore(ex);
        PaperService papers=new PaperService(vault); BusinessService business=new BusinessService(vault); WriterService writers=new WriterService(vault);
        ex.json(200,papers.terminate(id,ex.body(),true));
    }
    @PostMapping("/papers/{id}/submissions")
    void addSubmission(@PathVariable("id") String id,HttpServletRequest request,HttpServletResponse response) throws Exception {
        WebContext ex=new WebContext(request,response);
        ApplicationStore vault=sessions.requireStore(ex);
        PaperService papers=new PaperService(vault); BusinessService business=new BusinessService(vault); WriterService writers=new WriterService(vault);
        ex.json(201,business.addSubmission(id,ex.body()));
    }
    @PutMapping("/papers/{id}/submissions/{child}")
    void updateSubmission(@PathVariable("id") String id,@PathVariable("child") String child,HttpServletRequest request,HttpServletResponse response) throws Exception {
        WebContext ex=new WebContext(request,response);
        ApplicationStore vault=sessions.requireStore(ex);
        PaperService papers=new PaperService(vault); BusinessService business=new BusinessService(vault); WriterService writers=new WriterService(vault);
        ex.json(200,business.updateSubmission(id,child,ex.body()));
    }
    @DeleteMapping("/papers/{id}/submissions/{child}")
    void deleteSubmission(@PathVariable("id") String id,@PathVariable("child") String child,HttpServletRequest request,HttpServletResponse response) throws Exception {
        WebContext ex=new WebContext(request,response);
        ApplicationStore vault=sessions.requireStore(ex);
        PaperService papers=new PaperService(vault); BusinessService business=new BusinessService(vault); WriterService writers=new WriterService(vault);
        ex.json(200,business.deleteSubmission(id,child,ex.body()));
    }
    @PostMapping("/papers/{id}/submissions/{child}/credentials")
    void submissionCredentials(@PathVariable("id") String id,@PathVariable("child") String child,HttpServletRequest request,HttpServletResponse response) throws Exception {
        WebContext ex=new WebContext(request,response);
        ApplicationStore vault=sessions.requireStore(ex);
        PaperService papers=new PaperService(vault); BusinessService business=new BusinessService(vault); WriterService writers=new WriterService(vault);
        ex.json(200,business.submissionCredentials(id,child));
    }
    @PostMapping("/papers/{id}/credentials")
    void credentials(@PathVariable("id") String id,HttpServletRequest request,HttpServletResponse response) throws Exception {
        WebContext ex=new WebContext(request,response);
        ApplicationStore vault=sessions.requireStore(ex);
        PaperService papers=new PaperService(vault); BusinessService business=new BusinessService(vault); WriterService writers=new WriterService(vault);
        ex.json(200,papers.credentials(id));
    }
    @PostMapping("/papers/{id}/transactions")
    void addTransaction(@PathVariable("id") String id,HttpServletRequest request,HttpServletResponse response) throws Exception {
        WebContext ex=new WebContext(request,response);
        ApplicationStore vault=sessions.requireStore(ex);
        PaperService papers=new PaperService(vault); BusinessService business=new BusinessService(vault); WriterService writers=new WriterService(vault);
        ex.json(201,papers.addTransaction(id,ex.body()));
    }
    @PostMapping("/papers/{id}/transactions/{child}/reversal")
    void reverseTransaction(@PathVariable("id") String id,@PathVariable("child") String child,HttpServletRequest request,HttpServletResponse response) throws Exception {
        WebContext ex=new WebContext(request,response);
        ApplicationStore vault=sessions.requireStore(ex);
        PaperService papers=new PaperService(vault); BusinessService business=new BusinessService(vault); WriterService writers=new WriterService(vault);
        ex.json(200,papers.reverseTransaction(id,child,ex.body()));
    }
    @DeleteMapping("/papers/{id}/transactions/{child}")
    void deleteTransaction(@PathVariable("id") String id,@PathVariable("child") String child,HttpServletRequest request,HttpServletResponse response) throws Exception {
        WebContext ex=new WebContext(request,response);
        ApplicationStore vault=sessions.requireStore(ex);
        PaperService papers=new PaperService(vault); BusinessService business=new BusinessService(vault); WriterService writers=new WriterService(vault);
        ex.json(200,papers.deleteTransaction(id,child,ex.body()));
    }

    @DeleteMapping("/writers/{id}") void deleteWriter(@PathVariable("id")String id,HttpServletRequest request,HttpServletResponse response)throws Exception {
        WebContext ex=new WebContext(request,response);
        List<String> removed=new WriterService(sessions.requireStore(ex)).delete(id,ex.body());
        ex.json(200,Map.of("ok",true,"deletedPaperIds",removed,"deletedPaperCount",removed.size()));
    }
    @DeleteMapping("/papers/{id}") void deletePaper(@PathVariable("id")String id,HttpServletRequest request,HttpServletResponse response)throws Exception {
        WebContext ex=new WebContext(request,response); ApplicationStore vault=sessions.requireStore(ex);
        synchronized(vault) {
            List<Map<String,Object>> files=AttachmentService.files(PaperService.find(vault.read(),id)).stream().map(Json::object).toList();
            new PaperService(vault).delete(id,ex.body());new AttachmentService(vault).removeBlobs(files);
        }
        ex.json(200,Map.of("ok",true));
    }
    @DeleteMapping("/customers/{id}") void deleteCustomer(@PathVariable("id")String id,HttpServletRequest request,HttpServletResponse response)throws Exception {
        WebContext ex=new WebContext(request,response); ApplicationStore vault=sessions.requireStore(ex);
        Map<String,Object> input=ex.body();
        synchronized(vault) {
            List<Map<String,Object>> files=new ArrayList<>();
            for(Object item:Json.array(vault.read().get("papers"))) {
                Map<String,Object> paper=Json.object(item);
                if(Main.string(paper,"customerId").equals(id))files.addAll(AttachmentService.files(paper).stream().map(Json::object).toList());
            }
            new BusinessService(vault).deleteCustomer(id,input);new AttachmentService(vault).removeBlobs(files);
        }
        ex.json(200,Map.of("ok",true));
    }
}
