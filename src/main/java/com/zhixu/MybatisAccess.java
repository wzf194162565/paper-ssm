package com.zhixu;

import java.sql.*;
import java.util.*;
import org.apache.ibatis.session.*;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.transaction.managed.ManagedTransactionFactory;
import javax.sql.DataSource;

/** Short-lived sessions join the caller's connection and never commit, rollback or close it. */
final class MybatisAccess {
    private final SqlSessionFactory factory;
    MybatisAccess(DataSource source) { factory=createFactory(source); }
    SqlSessionFactory factory() { return factory; }
    private static SqlSessionFactory createFactory(DataSource source) {
        ManagedTransactionFactory transactions=new ManagedTransactionFactory();
        Properties properties=new Properties();properties.setProperty("closeConnection","false");transactions.setProperties(properties);
        Configuration config=new Configuration(new Environment("zhixu",transactions,source));
        config.setLocalCacheScope(LocalCacheScope.STATEMENT);
        config.setCallSettersOnNulls(true);
        config.setJdbcTypeForNull(org.apache.ibatis.type.JdbcType.NULL);
        config.addMapper(BusinessRowMapper.class);config.addMapper(SqlCommandMapper.class);
        return new SqlSessionFactoryBuilder().build(config);
    }
    SqlSession session(Connection connection){return factory.openSession(connection);}
    List<LinkedHashMap<String,Object>> select(Connection connection,String sql,Object...args) {
        try(SqlSession session=session(connection)){return session.getMapper(SqlCommandMapper.class).select(sql,args);}
    }
    String scalar(Connection connection,String sql,Object...args) {
        var rows=select(connection,sql,args);
        return rows.isEmpty()||rows.get(0).isEmpty()?"":Objects.toString(rows.get(0).values().iterator().next(),"");
    }
    int execute(Connection connection,String sql,Object...args) {
        try(SqlSession session=session(connection)){return session.getMapper(SqlCommandMapper.class).execute(sql,args);}
    }
}
