package com.example.debug.circular;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/** 循环依赖的一方：A 依赖 B（字段注入，可被三级缓存解决）。 */
@Component
public class ServiceA {

    @Autowired
    private ServiceB serviceB;

    public ServiceA() {
        System.out.println("  new ServiceA()");
    }

    public ServiceB getServiceB() {
        return serviceB;
    }
}
