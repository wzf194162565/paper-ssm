package com.zhixu;

import java.util.Map;

public class SqlCommandProvider {
    public static String sql(Map<String,Object> parameters) {
        String sql=(String)parameters.get("sql");
        Object[] args=(Object[])parameters.get("args");
        StringBuilder result=new StringBuilder();char quote=0;int index=0;
        for(int i=0;i<sql.length();i++) {
            char ch=sql.charAt(i);
            if(quote!=0) {
                result.append(ch);
                if(ch=='\\' && i+1<sql.length())result.append(sql.charAt(++i));
                else if(ch==quote) { if(i+1<sql.length()&&sql.charAt(i+1)==quote)result.append(sql.charAt(++i));else quote=0; }
            } else if(ch=='\'' || ch=='"' || ch=='`') {quote=ch;result.append(ch);}
            else if(ch=='?')result.append("#{args[").append(index++).append("]}");
            else result.append(ch);
        }
        if(index!=args.length)throw new IllegalArgumentException("SQL parameter count mismatch");
        return result.toString();
    }
}
