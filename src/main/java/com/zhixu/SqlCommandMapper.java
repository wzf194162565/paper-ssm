package com.zhixu;

import java.util.*;
import org.apache.ibatis.annotations.*;

/** Internal fixed SQL for identity and schema metadata. Never receives SQL from HTTP input. */
interface SqlCommandMapper {
    @SelectProvider(type=SqlCommandProvider.class,method="sql")
    List<LinkedHashMap<String,Object>> select(@Param("sql")String sql,@Param("args")Object[] args);
    @UpdateProvider(type=SqlCommandProvider.class,method="sql")
    int execute(@Param("sql")String sql,@Param("args")Object[] args);
}
