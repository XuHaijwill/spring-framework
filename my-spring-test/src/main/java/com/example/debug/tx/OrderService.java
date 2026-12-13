package com.example.debug.tx;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 事务目标类：演示正常事务与「自调用导致事务失效」。 */
@Service
public class OrderService {

    /** 外部调用：事务正常生效。 */
    @Transactional
    public void createOrder() {
        System.out.println("  [Biz] createOrder 执行（事务内）");
        // 模拟异常触发回滚：取消注释下一行观察 doRollback
        // throw new RuntimeException("模拟异常");
    }

    /** 入口方法：内部 this.pay() 自调用 —— pay 的事务不会生效（经典失效场景）。 */
    public void placeOrder() {
        System.out.println("  [Biz] placeOrder 开始");
        pay(); // 自调用，绕过代理，@Transactional 失效
        System.out.println("  [Biz] placeOrder 结束");
    }

    @Transactional
    public void pay() {
        System.out.println("  [Biz] pay 执行（期望有事务，但自调用时实际没有）");
    }
}
