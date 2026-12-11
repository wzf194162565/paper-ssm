package com.zhixu;

import java.sql.Connection;
import javax.sql.DataSource;
import org.springframework.jdbc.datasource.*;
import org.springframework.transaction.*;
import org.springframework.transaction.support.DefaultTransactionDefinition;

/** Spring transaction boundary shared by all MyBatis statements in a store operation. */
final class StoreTransaction implements AutoCloseable {
    private final DataSource source;
    private final DataSourceTransactionManager manager;
    private final TransactionStatus status;
    StoreTransaction(DataSource source,DataSourceTransactionManager manager) {
        this.source=source;this.manager=manager;
        DefaultTransactionDefinition definition=new DefaultTransactionDefinition();
        definition.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        definition.setIsolationLevel(TransactionDefinition.ISOLATION_REPEATABLE_READ);
        status=manager.getTransaction(definition);
    }
    Connection connection(){return DataSourceUtils.getConnection(source);}
    void commit(){if(!status.isCompleted())manager.commit(status);}
    void rollback(){if(!status.isCompleted())manager.rollback(status);}
    public void close(){rollback();}
}
