package com.example.debug.circular;

import com.example.debug.DebugApplication;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * 循环依赖调试入口 —— 与《Spring循环依赖与三级缓存专题》配套。
 *
 * <p>断点建议（复现专题里的 7 步）：
 * <ol>
 *   <li>{@code DefaultSingletonBeanRegistry#getSingleton}（三级查找顺序）</li>
 *   <li>{@code AbstractAutowireCapableBeanFactory#doCreateBean} 中
 *       {@code addSingletonFactory(...)} —— 放入三级缓存（专题第 1 步）</li>
 *   <li>{@code AbstractBeanFactory#doGetBean -> getSingleton} —— B 找 A（第 4 步）</li>
 *   <li>{@code DefaultSingletonBeanRegistry#getEarlyBeanReference} —— 关键破局（第 5 步）</li>
 *   <li>观察 field 注入成功后 A、B 都进入一级缓存（第 6、7 步）</li>
 * </ol>
 *
 * <p>观察变量：单例工厂的三个 Map —— singletonObjects / earlySingletonObjects / singletonFactories。
 */
public class CircularDependencyDemo {

    @Configuration
    @ComponentScan("com.example.debug.circular")
    static class CircularConfig {
    }

    public static void run() {
        System.out.println(">>> 场景：循环依赖与三级缓存");
        AnnotationConfigApplicationContext ctx = DebugApplication.context(CircularConfig.class);

        ServiceA a = ctx.getBean(ServiceA.class);
        ServiceB b = ctx.getBean(ServiceB.class);
        System.out.println("A.serviceB = " + a.getServiceB());
        System.out.println("B.serviceA = " + b.getServiceA());
        System.out.println("循环依赖已解决：A 与 B 互相持有引用 ✔");

        ctx.close();
        System.out.println("<<< 循环依赖结束");
    }
}
