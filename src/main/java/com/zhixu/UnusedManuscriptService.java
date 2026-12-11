package com.zhixu;

import java.time.*;
import java.util.*;

/** Resalable manuscripts are inventory records, separate from customer service and cash ledgers. */
final class UnusedManuscriptService {
    private final ApplicationStore store;
    UnusedManuscriptService(ApplicationStore store) { this.store=store; }
    static List<Object> records(Map<String,Object> state) {
        return Json.array(state.computeIfAbsent("unusedManuscripts", k->new ArrayList<>()));
    }
    List<Object> list() { return records(store.read()); }
    static Map<String,Object> find(Map<String,Object> state,String id) {
        return records(state).stream().map(Json::object).filter(r->id.equals(r.get("id"))).findFirst().orElseThrow(()->new ApiException(404,"黄稿记录不存在"));
    }
    private static Map<String,Object> fields(Map<String,Object> input) {
        Map<String,Object> r=new LinkedHashMap<>();
        for(String field:List.of("title","writer","journals","reason","notes","status"))
            r.put(field,PaperService.text(input,field,Set.of("journals","notes").contains(field)?5000:field.equals("reason")?1000:300));
        if(Main.string(r,"title").isBlank()||Main.string(r,"writer").isBlank())throw new ApiException(400,"请填写文章题目和写作人");
        String date=PaperService.date(input,"writtenAt");
        if(date.isEmpty()||date.compareTo(LocalDate.now().toString())>0)throw new ApiException(400,"请填写不晚于今天的写作完成日期");
        r.put("writtenAt",date);
        if(!Set.of("待售","已售出").contains(Main.string(r,"status")))throw new ApiException(400,"请选择有效的库存状态");
        if(PaperService.text(input,"costAmount",30).isBlank())throw new ApiException(400,"请填写写作成本，可填 0");
        r.put("costCents",PaperService.money(input,"costAmount"));return r;
    }
    Map<String,Object> save(String id,Map<String,Object> input) throws Exception {
        Map<String,Object> values=fields(input);
        return store.mutate(state->{
            Map<String,Object> r;
            if(id==null){
                if(records(state).size()>=10000)throw new ApiException(400,"黄稿数量达到上限");
                r=new LinkedHashMap<>();r.put("id",UUID.randomUUID().toString());r.put("createdAt",PaperService.now());r.put("version",0L);records(state).add(r);
            }else{r=find(state,id);PaperService.checkVersion(r,input);}
            r.putAll(values);PaperService.touch(r);return r;
        });
    }
    void delete(String id,Map<String,Object> input) throws Exception {
        synchronized(store) {
            List<Map<String,Object>> removed=store.mutate(state->{Map<String,Object> r=find(state,id);PaperService.checkVersion(r,input);List<Map<String,Object>> files=AttachmentService.files(r).stream().map(Json::object).toList();records(state).remove(r);return files;});
            new AttachmentService(store).removeBlobs(removed);
        }
    }
    static void validate(Map<String,Object> state) {
        Set<String> ids=new HashSet<>();if(records(state).size()>10000)throw new IllegalArgumentException();
        for(Object item:records(state)){
            Map<String,Object> r=Json.object(item);String id=Main.string(r,"id");UUID.fromString(id);if(!ids.add(id))throw new IllegalArgumentException();
            Map<String,Object> input=new LinkedHashMap<>(r);input.put("costAmount",java.math.BigDecimal.valueOf(PaperService.number(r.get("costCents")),2).toPlainString());fields(input);
            if(PaperService.number(r.get("version"))<1)throw new IllegalArgumentException();
            Instant.parse(Main.string(r,"createdAt"));Instant.parse(Main.string(r,"updatedAt"));
        }
    }
}
