package com.example.debug;

import com.example.debug.circular.ServiceA;
import com.example.debug.circular.ServiceB;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;

/** 用 JUnit 驱动调试：在测试里下断点比 main 方法更方便（IDE 直接 Debug 测试）。 */
class SpringDebugTest {

    @Configuration
    @ComponentScan("com.example.debug.circular")
    static class TestConfig {
    }

    @Test
    void circularDependencyShouldResolve() {
        AnnotationConfigApplicationContext ctx = new AnnotationConfigApplicationContext(TestConfig.class);
        try {
            ServiceA a = ctx.getBean(ServiceA.class);
            ServiceB b = ctx.getBean(ServiceB.class);
            assertThat(a.getServiceB()).isSameAs(b);
            assertThat(b.getServiceA()).isSameAs(a);
        } finally {
            ctx.close();
        }
    }
}
