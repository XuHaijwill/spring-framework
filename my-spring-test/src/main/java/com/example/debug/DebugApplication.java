package com.example.debug;

import com.example.debug.aop.AopDemo;
import com.example.debug.circular.CircularDependencyDemo;
import com.example.debug.lifecycle.LifecycleDemo;
import com.example.debug.tx.TransactionDemo;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.util.Scanner;

/**
 * Spring 源码调试主入口。
 *
 * <p>运行方式：IDE 中直接 Run/Debug 本类的 main 方法，或命令行：
 * <pre>
 *   ./gradlew :my-spring-test:run --args=lifecycle
 * </pre>
 * （若未配置 application 插件，可在 IDE 里传程序参数）
 *
 * <p>调试要点：在各 Demo 的方法内下断点，用 Step Into (F7) 进入 Spring 源码，
 * 观察调用栈。所有依赖均为 project(":spring-*") 源码工程，可直接跳转。
 */
public class DebugApplication {

    public static void main(String[] args) {
        if (args != null && args.length > 0) {
            dispatch(args[0]);
            return;
        }
        System.out.println("===== Spring 源码调试入口 =====");
        System.out.println("请选择场景，输入序号后回车：");
        System.out.println("  1) lifecycle  - Bean 生命周期（doCreateBean / populateBean / initializeBean）");
        System.out.println("  2) circular   - 循环依赖与三级缓存（getSingleton / getEarlyBeanReference）");
        System.out.println("  3) aop        - AOP 代理创建（createProxy / JdkDynamicAopProxy）");
        System.out.println("  4) tx         - 事务拦截器（TransactionInterceptor.invoke）");
        System.out.print("> ");
        Scanner scanner = new Scanner(System.in);
        String choice = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
        dispatch(choice);
        scanner.close();
    }

    private static void dispatch(String key) {
        switch (key) {
            case "1":
            case "lifecycle":
                LifecycleDemo.run();
                break;
            case "2":
            case "circular":
                CircularDependencyDemo.run();
                break;
            case "3":
            case "aop":
                AopDemo.run();
                break;
            case "4":
            case "tx":
                TransactionDemo.run();
                break;
            default:
                System.out.println("未知场景: " + key + "，默认运行 lifecycle");
                LifecycleDemo.run();
        }
    }

    /** 供各 Demo 复用的容器创建辅助：这里也是观察 refresh() 全流程的好断点。 */
    public static AnnotationConfigApplicationContext context(Class<?>... configs) {
        // 断点建议：AnnotationConfigApplicationContext#refresh -> AbstractApplicationContext#refresh
        return new AnnotationConfigApplicationContext(configs);
    }
}
