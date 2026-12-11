package com.zhixu;

import java.util.*;
import org.apache.ibatis.annotations.*;

/** Shared mapper for the existing explicit relational model, always scoped to one workspace. */
interface BusinessRowMapper {
    @SelectProvider(type=BusinessRowSql.class,method="select")
    List<Map<String,Object>> select(@Param("table")MysqlStateMapper.Table table,@Param("workspace")String workspace,@Param("order")String order);
    @DeleteProvider(type=BusinessRowSql.class,method="delete")
    int delete(@Param("table")MysqlStateMapper.Table table,@Param("workspace")String workspace,@Param("id")String id);
    @InsertProvider(type=BusinessRowSql.class,method="insert")
    int insert(@Param("table")MysqlStateMapper.Table table,@Param("workspace")String workspace,@Param("values")Map<String,Object> values);
    @UpdateProvider(type=BusinessRowSql.class,method="update")
    int update(@Param("table")MysqlStateMapper.Table table,@Param("workspace")String workspace,@Param("id")String id,@Param("values")Map<String,Object> values);
}
