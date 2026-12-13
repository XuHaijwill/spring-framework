package com.example.debug.lifecycle;

import com.example.debug.DebugApplication;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Bean 生命周期调试入口。
 *
 * <p>断点建议（按执行顺序）：
 * <ol>
 *   <li>{@code AbstractApplicationContext#refresh}</li>
 *   <li>{@code AbstractApplicationContext#finishBeanFactoryInitialization}</li>
 *   <li>{@code DefaultListableBeanFactory#preInstantiateSingletons}</li>
 *   <li>{@code AbstractBeanFactory#doGetBean}</li>
 *   <li>{@code AbstractAutowireCapableBeanFactory#createBean -> doCreateBean}</li>
 *   <li>{@code AbstractAutowireCapableBeanFactory#populateBean}（属性注入）</li>
 *   <li>{@code AbstractAutowireCapableBeanFactory#initializeBean -> invokeAwareMethods -> invokeInitMethods}</li>
 * </ol>
 */
public class LifecycleDemo {

    @Configuration
    static class LifeConfig {
        @Bean(initMethod = "initMethod", destroyMethod = "destroy")
        public LifecycleBean lifecycleBean() {
            LifecycleBean bean = new LifecycleBean();
            bean.setName("debug-bean");
            return bean;
        }
    }

    public static void run() {
        System.out.println(">>> 场景：Bean 生命周期");
        AnnotationConfigApplicationContext ctx = DebugApplication.context(LifeConfig.class);
        LifecycleBean bean = ctx.getBean(LifecycleBean.class);
        System.out.println("最终 bean.name = " + bean.getName());
        ctx.close();
        System.out.println("<<< 生命周期结束");
    }
}
