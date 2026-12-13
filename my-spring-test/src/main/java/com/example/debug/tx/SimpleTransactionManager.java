package com.example.debug.tx;

import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;

/**
 * 极简的事务管理器（内存实现，无真实数据库），纯粹用于调试事务拦截器调用链。
 * 真实项目中应替换为 DataSourceTransactionManager / JpaTransactionManager。
 */
public class SimpleTransactionManager extends AbstractPlatformTransactionManager {

    @Override
    protected Object doGetTransaction() {
        return new SimpleTransactionObject();
    }

    @Override
    protected void doBegin(Object transaction, TransactionDefinition definition) {
        System.out.println("  [Tx] doBegin - 开启事务");
    }

    @Override
    protected void doCommit(DefaultTransactionStatus status) {
        System.out.println("  [Tx] doCommit - 提交事务");
    }

    @Override
    protected void doRollback(DefaultTransactionStatus status) {
        System.out.println("  [Tx] doRollback - 回滚事务");
    }

    private static class SimpleTransactionObject {
    }
}
