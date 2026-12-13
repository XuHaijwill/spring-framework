package com.example.debug.circular;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/** 循环依赖的另一方：B 依赖 A。 */
@Component
public class ServiceB {

    @Autowired
    private ServiceA serviceA;

    public ServiceB() {
        System.out.println("  new ServiceB()");
    }

    public ServiceA getServiceA() {
        return serviceA;
    }
}
