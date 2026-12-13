package com.example.debug.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

/** 切面：用于观察 AOP 代理如何织入通知。 */
@Aspect
@Component
public class LogAspect {

    @Before("execution(* com.example.debug.aop.CalcService.*(..))")
    public void before() {
        System.out.println("  [Aspect] before advice");
    }

    @Around("execution(* com.example.debug.aop.CalcService.*(..))")
    public Object around(ProceedingJoinPoint pjp) throws Throwable {
        System.out.println("  [Aspect] around before");
        Object result = pjp.proceed();
        System.out.println("  [Aspect] around after, result = " + result);
        return result;
    }
}
