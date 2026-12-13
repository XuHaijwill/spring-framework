package com.example.debug.tx;

import com.example.debug.DebugApplication;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 事务调试入口 —— 与《Spring事务失效场景速查》配套。
 *
 * <p>断点建议：
 * <ol>
 *   <li>{@code TransactionInterceptor#invoke} —— 事务拦截入口</li>
 *   <li>{@code TransactionAspectSupport#invokeWithinTransaction}</li>
 *   <li>{@code AbstractPlatformTransactionManager#getTransaction -> commit/rollback}</li>
 * </ol>
 * <p>对比观察：
 * <ul>
 *   <li>调用 createOrder() —— 有 [Tx] doBegin/doCommit 日志，事务生效</li>
 *   <li>调用 placeOrder() —— 内部 pay() 自调用，无 [Tx] 日志，事务失效</li>
 * </ul>
 */
public class TransactionDemo {

    @Configuration
    @EnableTransactionManagement
    @EnableAspectJAutoProxy(proxyTargetClass = true)
    static class TxConfig {
        @Bean
        public SimpleTransactionManager transactionManager() {
            return new SimpleTransactionManager();
        }

        @Bean
        public OrderService orderService() {
            return new OrderService();
        }
    }

    public static void run() {
        System.out.println(">>> 场景：事务拦截器");
        AnnotationConfigApplicationContext ctx = DebugApplication.context(TxConfig.class);
        OrderService service = ctx.getBean(OrderService.class);

        System.out.println("--- 调用 createOrder()（外部调用，事务生效）---");
        service.createOrder();

        System.out.println("--- 调用 placeOrder()（内部 pay 自调用，事务失效）---");
        service.placeOrder();

        ctx.close();
        System.out.println("<<< 事务结束");
    }
}
