# my-spring-test —— Spring 源码调试模块

一个独立模块，依赖 Spring Framework **源码工程**（而非二进制 jar），方便在 IDE 里直接 Step Into 调试 Spring 内部实现。

## 为什么能调试进源码

`build.gradle` 中依赖写的是 `implementation(project(":spring-core"))` 等工程依赖。
Gradle 会把这些模块的 **class 输出目录 + 源码目录** 一并放进运行/测试的 classpath 和 IDE 模块依赖里，
因此在断点处按 `F7 (Step Into)` 可以直接进入 Spring 源码，而非反编译字节码。

## 模块注册

已在 `settings.gradle` 末尾追加：

```groovy
include 'my-spring-test'
```

> 注意：本模块名不以 `spring-` 开头，所以根构建脚本不会套用 `spring-module.gradle` 约定
> （没有 `optional()` 配置、不参与 API 校验/发布）。这是刻意为之 —— 让它成为一个轻量的"调试沙盒"。

## 四个调试场景

入口类：`com.example.debug.DebugApplication`（运行 main 方法，可传参数）：

| 参数 | 场景 | 核心断点 |
|---|---|---|
| `lifecycle` | Bean 生命周期 | `AbstractAutowireCapableBeanFactory#doCreateBean` → `populateBean` → `initializeBean` |
| `circular` | 循环依赖与三级缓存 | `DefaultSingletonBeanRegistry#getSingleton`、`AbstractAutowireCapableBeanFactory#getEarlyBeanReference`（第 981 行）、`addSingletonFactory`（第 613 行） |
| `aop` | AOP 代理创建 | `AbstractAutoProxyCreator#createProxy`、`JdkDynamicAopProxy#invoke` |
| `tx` | 事务拦截器 | `TransactionInterceptor#invoke`、`TransactionAspectSupport#invokeWithinTransaction` |

## ⚠️ 环境前提：必须用 JDK 8 构建

本机默认是 JDK 21（major version 65），Gradle 7.2 会报 `Unsupported class file major version 65` 而失败。
已验证可用 JDK 8：`D:\tools\zulu8.86.0.25-ca-jdk8.0.452-win_x64`。

- **命令行**：设置 `JAVA_HOME` 指向 JDK 8 后再执行 gradlew。
- **IDEA**：File → Project Structure → SDK 设为 JDK 8；Gradle 面板的 `Gradle JVM` 也要选 JDK 8。
  （源码里的中文已通过 build.gradle 的 `options.encoding = "UTF-8"` 处理，不会再报 GBK 错误。）

## 在 IDEA 中调试（推荐）

1. 刷新 Gradle：右侧 Gradle 面板点 **Reload All Gradle Projects**（让 IDEA 识别新模块）。
2. 打开 `DebugApplication`，Run/Debug 其 `main` 方法；在 `main` 的参数里填 `circular` 等场景名。
   - 或直接 Debug `com.example.debug.SpringDebugTest#circularDependencyShouldResolve` 测试方法。
3. 在对应场景的 Demo 类和上面列出的 Spring 源码方法里打断点。
4. 以 Debug 模式运行，命中断点后 `F7` 进入源码、`F8` 单步、`Shift+F8` 跳出。

## 命令行运行

```bash
# 编译
./gradlew :my-spring-test:compileJava

# 运行测试（验证循环依赖场景）
./gradlew :my-spring-test:test

# 观察测试输出
./gradlew :my-spring-test:test --info | grep "\[Biz\]"
```

## 依赖清单

- `spring-core` / `spring-beans` / `spring-context` / `spring-aop` / `spring-expression` / `spring-tx` / `spring-jdbc`（均为源码工程）
- `org.aspectj:aspectjweaver`（AOP 场景，版本 1.9.7 由根脚本管理）
- JUnit 5 + AssertJ（测试；由根 `javaProjects` 约定 + 本模块显式声明提供）

## 小提示

- 事务场景用了内存版 `SimpleTransactionManager`，无真实数据库；想观察回滚，取消 `OrderService#createOrder` 里抛异常的注释。
- 事务失效场景：`placeOrder()` 内部调用 `pay()` 属于自调用，`@Transactional` 不生效 —— 对照《Spring事务失效场景速查》一起看。
- JDK 兼容：根脚本默认按 Java 8 语言级别编译（见 `gradle/toolchains.gradle`），源码请使用 Java 8 语法。
