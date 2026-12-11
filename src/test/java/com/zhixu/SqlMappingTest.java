package com.zhixu;

import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.api.Test;

class SqlMappingTest {
    @Test void parametersStayBoundAndQuotedQuestionMarksStayLiteral() {
        String sql="SELECT '?' AS marker FROM lw_user WHERE username=? AND status='enabled'";
        assertEquals("SELECT '?' AS marker FROM lw_user WHERE username=#{args[0]} AND status='enabled'",
                SqlCommandProvider.sql(Map.of("sql",sql,"args",new Object[]{"' OR 1=1 --"})));
        assertThrows(IllegalArgumentException.class, () -> SqlCommandProvider.sql(Map.of("sql",sql,"args",new Object[0])));
    }
    @Test void businessIdentifiersMustComeFromTheCompiledModel() {
        var unsafe=new MysqlStateMapper.Table("lw_user; DROP TABLE lw_user","id",List.of());
        assertThrows(IllegalArgumentException.class, () -> BusinessRowSql.select(Map.of("table",unsafe,"order","id")));
        assertThrows(IllegalArgumentException.class, () -> BusinessRowSql.select(Map.of("table",MysqlStateMapper.PAPERS,"order","id; DROP TABLE lw_user")));
        String sql=BusinessRowSql.delete(Map.of("table",MysqlStateMapper.PAPERS));
        assertTrue(sql.contains("workspace_id=#{workspace}"));
        assertTrue(sql.contains("`id`=#{id}"));
    }
}
