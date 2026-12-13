package com.example.debug.aop;

import com.example.debug.DebugApplication;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

/**
 * AOP 代理调试入口。
 *
 * <p>断点建议：
 * <ol>
 *   <li>{@code AbstractAutoProxyCreator#postProcessAfterInitialization} —— 创建代理时机</li>
 *   <li>{@code AbstractAutoProxyCreator#createProxy}</li>
 *   <li>{@code ProxyFactory#getProxy}</li>
 *   <li>{@code JdkDynamicAopProxy#invoke} 或 {@code CglibAopProxy} —— 方法拦截</li>
 *   <li>{@code ReflectiveMethodInvocation#proceed} —— 通知链执行</li>
 * </ol>
 * <p>观察点：ctx.getBean(CalcService.class) 拿到的其实是代理对象，
 * 打印其 getClass() 可见 JdkDynamicAopProxy / CGLIB 增强类。
 */
public class AopDemo {

    @Configuration
    @ComponentScan("com.example.debug.aop")
    @EnableAspectJAutoProxy(proxyTargetClass = true)
    static class AopConfig {
    }

    public static void run() {
        System.out.println(">>> 场景：AOP 代理");
        AnnotationConfigApplicationContext ctx = DebugApplication.context(AopConfig.class);

        CalcService proxy = ctx.getBean(CalcService.class);
        System.out.println("  Bean 实际类型 = " + proxy.getClass().getName());
        int result = proxy.add(3, 5);
        System.out.println("  结果 = " + result);

        ctx.close();
        System.out.println("<<< AOP 结束");
    }
}
