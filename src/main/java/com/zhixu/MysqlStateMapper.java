package com.zhixu;

import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;

/** Explicit relational row mapping. No business state is stored as an opaque JSON document. */
final class MysqlStateMapper {
    enum Kind { TEXT, NUMBER, DATE, TIME, SECRET }
    record Column(String sql, String field, Kind kind) {}
    record Table(String name, String key, List<Column> columns) {}
    record Row(String id, Map<String, Object> values) {}
    private final String workspace;
    private final MybatisAccess mybatis;
    private final DatabaseCrypto crypto;
    private final String fingerprint;

    private static Column s(String sql, String field) { return new Column(sql, field, Kind.TEXT); }
    private static Column n(String sql, String field) { return new Column(sql, field, Kind.NUMBER); }
    private static Column d(String sql, String field) { return new Column(sql, field, Kind.DATE); }
    private static Column t(String sql, String field) { return new Column(sql, field, Kind.TIME); }
    private static Table table(String name, String key, Column... columns) { return new Table(name, key, List.of(columns)); }
    static final Table CUSTOMERS = table("lw_customer", "id", s("id","id"),s("name","name"),s("phone","phone"),s("email","email"),s("wechat","wechat"),s("organization","organization"),s("address","address"),s("status","status"),s("customer_type","customerType"),s("referrer","referrer"),d("cooperation_started_at","cooperationStartedAt"),s("notes","notes"),n("version","version"),t("created_at","createdAt"),t("updated_at","updatedAt"));
    static final Table PAPERS = table("lw_paper", "id",s("id","id"),s("customer_id","customerId"),s("code","code"),s("title","title"),s("authors","authors"),s("author_bio","authorBio"),s("service_type","serviceType"),n("contract_cents","contractCents"),n("contract_deposit_cents","contractDepositCents"),d("follow_up_at","followUpAt"),s("follow_up_reason","followUpReason"),s("notes","notes"),n("version","version"),t("created_at","createdAt"),t("updated_at","updatedAt"));
    static final Table WRITING = table("lw_writing_task", "id",s("id","id"),s("paper_id","paperId"),s("writer_name","writer"),s("status","writingStatus"),d("start_at","writingStartAt"),d("due_at","writingDueAt"),d("delivered_at","writingDeliveredAt"),n("fee_cents","writerFeeCents"),n("deposit_cents","writerDepositCents"),n("version","version"),t("created_at","createdAt"),t("updated_at","updatedAt"),s("writer_id","writerId"),s("writer_assignment_id","writerAssignmentId"));
    static final Table SUBMISSIONS = table("lw_submission", "id",s("id","id"),s("paper_id","paperId"),s("title","title"),s("journal","journal"),s("system_name","submissionSystem"),s("system_url","submissionUrl"),s("status","status"),s("manuscript_id","manuscriptId"),d("submitted_at","submittedAt"),d("ended_at","endedAt"),d("published_at","publishedAt"),d("expected_published_at","expectedPublishedAt"),s("notes","notes"),n("sort_order","sortOrder"),n("version","version"),t("created_at","createdAt"),t("updated_at","updatedAt"));
    static final Table CREDENTIALS = table("lw_submission_credential", "submission_id",s("submission_id","id"),s("account_name","submissionAccount"),new Column("password_ciphertext","submissionPassword",Kind.SECRET),s("key_fingerprint","keyFingerprint"),s("bound_email","boundEmail"),s("bound_phone","boundPhone"),t("updated_at","updatedAt"));
    static final Table TRANSACTIONS = table("lw_financial_transaction", "id",s("id","id"),s("paper_id","paperId"),s("type","type"),n("amount_cents","amountCents"),d("occurred_at","date"),s("method","method"),s("note","note"),s("actor","actor"),s("reversal_of","reversalOf"),s("reversal_reason","reversalReason"),s("corrects_transaction_id","correctsTransactionId"),s("publication_account_id","publicationAccountId"),t("created_at","createdAt"),s("writer_id","writerId"),s("writer_assignment_id","writerAssignmentId"),s("writer_name","writerName"));
    static final Table HISTORY = table("lw_paper_history", "id",s("id","id"),s("paper_id","paperId"),s("submission_ref","submissionId"),s("action","action"),s("status","status"),s("journal","journal"),s("system_name","submissionSystem"),s("system_url","submissionUrl"),d("submitted_at","submittedAt"),n("sort_order","sortOrder"),t("event_at","at"));
    static final Table CURRENT = table("lw_paper_current_submission", "paper_id",s("paper_id","paperId"),s("submission_id","submissionId"));
    static final Table FILES = table("lw_paper_file","id",s("id","id"),s("paper_id","paperId"),s("filename","filename"),n("size_bytes","size"),s("sha256","sha256"),n("revision","revision"),s("note","note"),s("purpose","purpose"),s("transaction_id","transactionId"),s("uploaded_by","uploadedBy"),t("uploaded_at","uploadedAt"));
    static final Table TERMINATIONS=table("lw_paper_service_termination","paper_id",s("paper_id","paperId"),d("terminated_at","terminatedAt"),s("reason","reason"),n("customer_cents","customerCents"),n("writer_cents","writerCents"),t("updated_at","updatedAt"));
    static final Table PUBLICATION_FEES=table("lw_paper_publication_fee","paper_id",s("paper_id","paperId"),s("mode","publicationFeeMode"),n("amount_cents","publicationFeeCents"),t("updated_at","updatedAt"));
    static final Table COST_ACCOUNTS=table("lw_publication_account","id",s("id","id"),s("paper_id","paperId"),s("submission_id","submissionId"),s("journal","journal"),s("mode","mode"),n("amount_cents","amountCents"),s("settlement_status","settlementStatus"),n("final_cents","finalCents"),s("legacy","legacy"),t("created_at","createdAt"),t("updated_at","updatedAt"));
    static final Table FINANCIAL_AUDIT=table("lw_financial_audit","id",s("id","id"),s("paper_id","paperId"),s("action","action"),s("actor","actor"),t("event_at","at"),s("transaction_id","transactionId"),s("reversal_of","reversalOf"),s("corrects_transaction_id","correctsTransactionId"),s("publication_account_id","publicationAccountId"),s("file_id","fileId"),s("type","type"),n("amount_cents","amountCents"),d("occurred_at","date"),s("method","method"),s("note","note"),s("reason","reason"),s("writer_id","writerId"),s("writer_assignment_id","writerAssignmentId"),s("writer_name","writerName"));
    static final Table FOLLOW_UPS=table("lw_follow_up","id",s("id","id"),s("paper_id","paperId"),s("content","content"),d("follow_up_date","date"),s("status","status"),s("note","note"),s("closed_at","closedAt"),t("created_at","createdAt"),t("updated_at","updatedAt"));
    static final Table FOLLOW_UP_HISTORY=table("lw_follow_up_history","id",s("id","id"),s("paper_id","paperId"),s("content","content"),d("follow_up_date","date"),s("status","status"),s("note","note"),s("closed_at","closedAt"),t("created_at","createdAt"),t("updated_at","updatedAt"),s("task_id","taskId"),t("event_at","at"));
    static final Table WRITERS = table("lw_writer","id",s("id","id"),s("name","name"),s("phone","phone"),s("email","email"),s("wechat","wechat"),s("specialties","specialties"),s("notes","notes"),s("status","status"),n("version","version"),t("created_at","createdAt"),t("updated_at","updatedAt"),t("deleted_at","deletedAt"));
    static final Table ASSIGNMENTS=table("lw_writer_assignment","id",s("id","id"),s("paper_id","paperId"),s("writer_id","writerId"),s("writer_name","writer"),n("fee_cents","writerFeeCents"),n("deposit_cents","writerDepositCents"),n("final_cents","finalCents"),s("status","writingStatus"),d("start_at","writingStartAt"),d("due_at","writingDueAt"),d("delivered_at","writingDeliveredAt"),s("reason","reason"),s("closed_at","closedAt"),t("created_at","createdAt"));
    static final Table UNUSED = table("lw_unused_manuscript","id",s("id","id"),s("title","title"),s("writer","writer"),d("written_at","writtenAt"),s("journals","journals"),n("cost_cents","costCents"),s("reason","reason"),s("notes","notes"),s("status","status"),n("version","version"),t("created_at","createdAt"),t("updated_at","updatedAt"));
    static final Table UNUSED_FILES = new Table("lw_unused_manuscript_file","id",FILES.columns());
    static final List<Table> TABLES = List.of(UNUSED,UNUSED_FILES,WRITERS,CUSTOMERS,PAPERS,WRITING,ASSIGNMENTS,FILES,SUBMISSIONS,CREDENTIALS,COST_ACCOUNTS,TRANSACTIONS,FINANCIAL_AUDIT,HISTORY,CURRENT,TERMINATIONS,PUBLICATION_FEES,FOLLOW_UPS,FOLLOW_UP_HISTORY);

    MysqlStateMapper(String workspace, DatabaseCrypto crypto, MybatisAccess mybatis) throws Exception { this.mybatis=mybatis;this.workspace=workspace;this.crypto=crypto;fingerprint=crypto.fingerprint(); }

    Map<String,Object> read(Connection connection, String username) throws Exception {
        Map<String,Object> state = new LinkedHashMap<>(); state.put("schema",2);state.put("username",username);
        state.put("unusedManuscripts",new ArrayList<>(readTable(connection,UNUSED,"created_at,id")));
        Map<String,Map<String,Object>> unusedById=new HashMap<>();
        for(Object item:UnusedManuscriptService.records(state)){var r=Json.object(item);r.put("files",new ArrayList<>());unusedById.put(Main.string(r,"id"),r);}
        for(var f:readTable(connection,UNUSED_FILES,"revision,id")){String parent=Main.string(f,"paperId");f.remove("paperId");Json.array(required(unusedById,parent).get("files")).add(f);}
        state.put("writers",new ArrayList<>(readTable(connection,WRITERS,"name,id")));
        List<Object> customers = new ArrayList<>(readTable(connection,CUSTOMERS,"updated_at,id"));state.put("customers",customers);
        List<Object> papers = new ArrayList<>(readTable(connection,PAPERS,"created_at,id"));state.put("papers",papers);
        Map<String,Map<String,Object>> byPaper = new LinkedHashMap<>(), bySubmission = new HashMap<>(), byCustomer = new HashMap<>();
        for(Object item:customers) { Map<String,Object> c=Json.object(item);byCustomer.put(Main.string(c,"id"),c); }
        for(Object item:papers) {
            Map<String,Object> p=Json.object(item);byPaper.put(Main.string(p,"id"),p);
            p.put("transactions",new ArrayList<>());p.put("history",new ArrayList<>());p.put("submissions",new ArrayList<>());p.put("files",new ArrayList<>());p.put("activeSubmissionId","");
            p.put("publicationFees",new ArrayList<>());p.put("financialAudit",new ArrayList<>());
            for(String field:List.of("writer","writingStartAt","writingDueAt","writingDeliveredAt"))p.put(field,"");
            p.put("writingStatus",BusinessService.hasWriting(p)?"待分配":"");p.put("writerFeeCents",0L);p.put("writerDepositCents",0L);
            String customerId=Main.string(p,"customerId");p.put("customer",customerId.isEmpty()?"":byCustomer.get(customerId).get("name"));
        }
        for(Table table:List.of(FOLLOW_UPS,FOLLOW_UP_HISTORY))for(Map<String,Object> task:readTable(connection,table,table==FOLLOW_UPS?"created_at,id":"event_at,id")) {
            String parent=Main.string(task,"paperId");task.remove("paperId");
            Map<String,Object> paper=required(byPaper,parent);
            String field=table==FOLLOW_UPS?"followUps":"followUpHistory";
            paper.putIfAbsent(field,new ArrayList<>());Json.array(paper.get(field)).add(task);
        }
        for(Map<String,Object> w:readTable(connection,WRITING,"paper_id")) {
            Map<String,Object> p=required(byPaper,Main.string(w,"paperId"));
            for(String field:List.of("writer","writingStatus","writingStartAt","writingDueAt","writingDeliveredAt","writerFeeCents","writerDepositCents"))p.put(field,w.get(field));
            for(String field:List.of("writerId","writerAssignmentId"))if(!Main.string(w,field).isEmpty())p.put(field,w.get(field));
        }
        for(Map<String,Object>a:readTable(connection,ASSIGNMENTS,"created_at,id")){String parent=Main.string(a,"paperId");a.remove("paperId");Map<String,Object>p=required(byPaper,parent);p.putIfAbsent("writerAssignments",new ArrayList<>());Json.array(p.get("writerAssignments")).add(a);}
        for(Map<String,Object> f:readTable(connection,FILES,"revision,id")) {
            String parent=Main.string(f,"paperId");f.remove("paperId");Json.array(required(byPaper,parent).get("files")).add(f);
        }
        for(Map<String,Object> sub:readTable(connection,SUBMISSIONS,"sort_order,id")) {
            String parent=Main.string(sub,"paperId"); sub.remove("paperId");sub.remove("sortOrder");
            Json.array(required(byPaper,parent).get("submissions")).add(sub);bySubmission.put(Main.string(sub,"id"),sub);
        }
        for(Map<String,Object> credential:readTable(connection,CREDENTIALS,"submission_id")) {
            Map<String,Object> sub=required(bySubmission,Main.string(credential,"id"));
            if(!fingerprint.equals(Main.string(credential,"keyFingerprint")))throw new IllegalStateException("投稿凭据密钥指纹不匹配");
            for(String field:List.of("submissionAccount","submissionPassword","boundEmail","boundPhone"))sub.put(field,credential.get(field));
        }
        for(Map<String,Object> tx:readTable(connection,TRANSACTIONS,"created_at,id")) {
            String parent=Main.string(tx,"paperId");tx.remove("paperId");Json.array(required(byPaper,parent).get("transactions")).add(tx);
        }
        for(Map<String,Object> event:readTable(connection,HISTORY,"sort_order,id")) {
            String parent=Main.string(event,"paperId");event.remove("paperId");event.remove("sortOrder");
            if(Main.string(event,"submissionId").isEmpty())event.remove("submissionId");
            Json.array(required(byPaper,parent).get("history")).add(event);
        }
        for(Map<String,Object> current:readTable(connection,CURRENT,"paper_id"))required(byPaper,Main.string(current,"paperId")).put("activeSubmissionId",current.get("submissionId"));
        for(Object item:papers)BusinessService.syncCurrent(Json.object(item));
        for(Map<String,Object> closure:readTable(connection,TERMINATIONS,"paper_id")) {
            String id=Main.string(closure,"paperId");closure.remove("paperId");required(byPaper,id).put("termination",closure);
        }
        for(Map<String,Object> fee:readTable(connection,PUBLICATION_FEES,"paper_id")) {
            Map<String,Object> paper=required(byPaper,Main.string(fee,"paperId"));
            paper.put("publicationFeeMode",fee.get("publicationFeeMode"));paper.put("publicationFeeCents",fee.get("publicationFeeCents"));
        }
        for(Map<String,Object> account:readTable(connection,COST_ACCOUNTS,"created_at,id")){String parent=Main.string(account,"paperId");account.remove("paperId");Json.array(required(byPaper,parent).get("publicationFees")).add(account);}
        for(Map<String,Object> event:readTable(connection,FINANCIAL_AUDIT,"event_at,id")){String parent=Main.string(event,"paperId");event.remove("paperId");Json.array(required(byPaper,parent).get("financialAudit")).add(event);}
        return state;
    }

    private List<Map<String,Object>> readTable(Connection connection,Table table,String order) throws Exception {
        List<Map<String,Object>> rows=new ArrayList<>();
        try(var session=mybatis.session(connection)) {
            for(Map<String,Object> raw:session.getMapper(BusinessRowMapper.class).select(table,workspace,order)) {
                Map<String,Object> row=new LinkedHashMap<>();String id=Objects.toString(raw.get(table.key),"");
                for(Column column:table.columns) {
                    Object original=raw.get(column.sql);
                    Object value=switch(column.kind) {
                        case NUMBER -> original==null?0L:((Number)original).longValue();
                        case TIME -> original==null?"":(original instanceof java.sql.Timestamp timestamp?timestamp.toLocalDateTime():(LocalDateTime)original).toInstant(ZoneOffset.UTC).toString();
                        case DATE -> original==null?"":original.toString();
                        case SECRET -> crypto.decrypt(id,Objects.toString(original,""));
                        case TEXT -> Objects.toString(original,"");
                    };
                    row.put(column.field,value);
                }
                rows.add(row);
            }
        }
        return rows;
    }
    void writeChanges(Connection connection,Map<String,Object> before,Map<String,Object> after)throws Exception {
        Map<Table,Map<String,Row>> previous=flatten(before),next=flatten(after);
        try(var session=mybatis.session(connection)) {
            BusinessRowMapper mapper=session.getMapper(BusinessRowMapper.class);
            List<Table> reverse=new ArrayList<>(TABLES);Collections.reverse(reverse);
            for(Table table:reverse)if(table!=CUSTOMERS)for(Row row:previous.get(table).values())
                if(!next.get(table).containsKey(row.id)||(table==CURRENT&&!row.equals(next.get(table).get(row.id))))mapper.delete(table,workspace,row.id);
            for(Table table:TABLES)for(Row row:next.get(table).values())if(!row.equals(previous.get(table).get(row.id))) {
                Map<String,Object> values=new LinkedHashMap<>();
                for(Column column:table.columns) {
                    Object value=row.values.get(column.sql);
                    if(value!=null)value=switch(column.kind) {
                        case TIME -> LocalDateTime.ofInstant((Instant)value,ZoneOffset.UTC);
                        case DATE -> LocalDate.parse(value.toString());
                        case SECRET -> crypto.encrypt(row.id,value.toString());
                        default -> value;
                    };
                    values.put(column.sql,value);
                }
                if(table!=CURRENT&&previous.get(table).containsKey(row.id))mapper.update(table,workspace,row.id,values);
                else mapper.insert(table,workspace,values);
            }
            for(Row row:previous.get(CUSTOMERS).values())if(!next.get(CUSTOMERS).containsKey(row.id))mapper.delete(CUSTOMERS,workspace,row.id);
        }
    }

    private Map<Table,Map<String,Row>> flatten(Map<String,Object> state) {
        Map<Table,Map<String,Row>> result=new LinkedHashMap<>();for(Table table:TABLES)result.put(table,new LinkedHashMap<>());
        for(Object item:UnusedManuscriptService.records(state)){
            var record=Json.object(item);add(result,UNUSED,record);
            for(Object file:AttachmentService.files(record)){var f=new LinkedHashMap<>(Json.object(file));f.put("paperId",record.get("id"));add(result,UNUSED_FILES,f);}
        }
        for(Object item:WriterService.profiles(state))add(result,WRITERS,Json.object(item));
        for(Object item:Json.array(state.get("customers")))add(result,CUSTOMERS,Json.object(item));
        for(Object item:Json.array(state.get("papers"))) {
            Map<String,Object> paper=new LinkedHashMap<>(Json.object(item));paper.put("serviceType",BusinessService.serviceType(paper));
            String id=Main.string(paper,"id");add(result,PAPERS,paper);
            if(paper.containsKey("publicationFeeMode")) { Map<String,Object> fee=new LinkedHashMap<>(paper);fee.put("paperId",id);add(result,PUBLICATION_FEES,fee); }
            for(Object itemAccount:PublicationFees.accounts(paper)){Map<String,Object> account=new LinkedHashMap<>(Json.object(itemAccount));account.put("paperId",id);add(result,COST_ACCOUNTS,account);}
            for(Object itemAudit:FinancialLedger.audits(paper)){Map<String,Object> audit=new LinkedHashMap<>(Json.object(itemAudit));audit.put("paperId",id);add(result,FINANCIAL_AUDIT,audit);}
            if(ServiceTermination.ended(paper)) { Map<String,Object> closure=new LinkedHashMap<>(Json.object(paper.get("termination")));closure.put("paperId",id);add(result,TERMINATIONS,closure); }
            for(Table table:List.of(FOLLOW_UPS,FOLLOW_UP_HISTORY))for(Object itemTask:Json.array(paper.getOrDefault(table==FOLLOW_UPS?"followUps":"followUpHistory",List.of()))) {
                Map<String,Object> task=new LinkedHashMap<>(Json.object(itemTask));task.put("paperId",id);add(result,table,task);
            }
            for(Object file:AttachmentService.files(paper)) { Map<String,Object> f=new LinkedHashMap<>(Json.object(file));f.put("paperId",id);add(result,FILES,f); }
            if(BusinessService.hasWriting(paper)) { Map<String,Object> writing=new LinkedHashMap<>(paper);writing.put("paperId",id);add(result,WRITING,writing); }
            for(Object assignmentItem:WriterAssignments.all(paper)){Map<String,Object>a=new LinkedHashMap<>(Json.object(assignmentItem));a.put("paperId",id);add(result,ASSIGNMENTS,a);}
            int position=0;
            for(Object subItem:Json.array(paper.get("submissions"))) {
                Map<String,Object> sub=new LinkedHashMap<>(Json.object(subItem));sub.put("paperId",id);sub.put("sortOrder",position++);add(result,SUBMISSIONS,sub);
                sub.put("keyFingerprint",fingerprint);add(result,CREDENTIALS,sub);
            }
            for(Object txItem:Json.array(paper.get("transactions"))) { Map<String,Object> tx=new LinkedHashMap<>(Json.object(txItem));tx.put("paperId",id);add(result,TRANSACTIONS,tx); }
            position=0;
            for(Object eventItem:Json.array(paper.get("history"))) {
                Map<String,Object> event=new LinkedHashMap<>(Json.object(eventItem));event.put("paperId",id);event.put("sortOrder",position);
                String stable=Main.string(event,"id");
                if(stable.isEmpty())stable=UUID.nameUUIDFromBytes((id+":"+position+":"+Instant.parse(Main.string(event,"at")).truncatedTo(ChronoUnit.MICROS)).getBytes(StandardCharsets.UTF_8)).toString();
                event.put("id",stable);add(result,HISTORY,event);position++;
            }
            if(!Main.string(paper,"activeSubmissionId").isEmpty())add(result,CURRENT,Map.of("paperId",id,"submissionId",paper.get("activeSubmissionId")));
        }
        return result;
    }

    private static void add(Map<Table,Map<String,Row>> output,Table table,Map<String,Object> source) {
        Map<String,Object> values=new LinkedHashMap<>();String key="";
        for(Column column:table.columns) {
            Object value=switch(column.kind) {
                case NUMBER -> PaperService.number(source.getOrDefault(column.field,0));
                case TIME -> table==WRITERS&&column.field.equals("deletedAt")&&Main.string(source,column.field).isEmpty()?null:Instant.parse(Main.string(source,column.field)).truncatedTo(ChronoUnit.MICROS);
                default -> Main.string(source,column.field);
            };
            if(column.sql.equals(table.key))key=value.toString();
            if((column.kind==Kind.DATE||Set.of("customer_id","submission_ref","submission_id","transaction_id","reversal_of","corrects_transaction_id","publication_account_id","file_id").contains(column.sql))&&value.toString().isEmpty())value=null;
            values.put(column.sql,value);
        }
        if(key.isEmpty()||output.get(table).put(key,new Row(key,values))!=null)throw new IllegalArgumentException("Duplicate or empty entity ID in "+table.name);
    }
    private static Map<String,Object> required(Map<String,Map<String,Object>> values,String id) {
        Map<String,Object> value=values.get(id);if(value==null)throw new IllegalStateException("数据库关联记录缺失");return value;
    }
}
