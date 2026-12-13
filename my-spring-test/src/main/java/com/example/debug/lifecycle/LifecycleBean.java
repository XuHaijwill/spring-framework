package com.example.debug.lifecycle;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.BeanNameAware;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

/** 一个覆盖主要生命周期回调的 Bean，用于逐步观察 Bean 的创建过程。 */
public class LifecycleBean implements BeanNameAware, BeanFactoryAware, ApplicationContextAware,
        InitializingBean, DisposableBean {

    private String name;

    public LifecycleBean() {
        System.out.println("[1] 实例化 constructor");
    }

    public void setName(String name) {
        System.out.println("[3] 属性注入 setName = " + name);
        this.name = name;
    }

    @Override
    public void setBeanName(String beanName) {
        System.out.println("[2] BeanNameAware.setBeanName = " + beanName);
    }

    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        System.out.println("[2] BeanFactoryAware.setBeanFactory");
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        System.out.println("[2] ApplicationContextAware.setApplicationContext");
    }

    public void initMethod() {
        System.out.println("[5] 自定义 init-method");
    }

    @Override
    public void afterPropertiesSet() {
        System.out.println("[4] InitializingBean.afterPropertiesSet");
    }

    @Override
    public void destroy() {
        System.out.println("[7] DisposableBean.destroy");
    }

    public String getName() {
        return name;
    }
}
