package com.example.debug.aop;

import org.springframework.stereotype.Service;

/** 被 AOP 代理的目标类。 */
@Service
public class CalcService {

    public int add(int a, int b) {
        System.out.println("  CalcService.add(" + a + ", " + b + ")");
        return a + b;
    }
}
