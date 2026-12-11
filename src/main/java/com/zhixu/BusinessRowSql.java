package com.zhixu;

import java.util.*;
import java.util.stream.Collectors;

/** Identifiers come exclusively from the compiled table/column allowlist, values are bound parameters. */
public class BusinessRowSql {
    private static MysqlStateMapper.Table table(Map<String,Object> p) {
        MysqlStateMapper.Table table=(MysqlStateMapper.Table)p.get("table");
        if(!MysqlStateMapper.TABLES.contains(table))throw new IllegalArgumentException("Unknown business table");
        return table;
    }
    private static String column(String value){return "`"+value+"`";}
    public static String select(Map<String,Object> p) {
        var t=table(p);String order=(String)p.get("order");
        Set<String> columns=t.columns().stream().map(MysqlStateMapper.Column::sql).collect(Collectors.toSet());
        for(String name:order.split(","))if(!columns.contains(name))throw new IllegalArgumentException("Unknown order column");
        return "SELECT "+t.columns().stream().map(c->column(c.sql())).collect(Collectors.joining(","))+" FROM "+t.name()+" WHERE workspace_id=#{workspace} ORDER BY "+order;
    }
    public static String delete(Map<String,Object> p) {var t=table(p);return "DELETE FROM "+t.name()+" WHERE workspace_id=#{workspace} AND "+column(t.key())+"=#{id}";}
    public static String insert(Map<String,Object> p) {
        var t=table(p);
        String columns=t.columns().stream().map(c->column(c.sql())).collect(Collectors.joining(","));
        String values=t.columns().stream().map(c->"#{values."+c.sql()+"}").collect(Collectors.joining(","));
        return "INSERT INTO "+t.name()+" (workspace_id,"+columns+") VALUES (#{workspace},"+values+")";
    }
    public static String update(Map<String,Object> p) {
        var t=table(p);
        String updates=t.columns().stream().map(c->column(c.sql())+"=#{values."+c.sql()+"}").collect(Collectors.joining(","));
        return "UPDATE "+t.name()+" SET "+updates+" WHERE workspace_id=#{workspace} AND "+column(t.key())+"=#{id}";
    }
}
