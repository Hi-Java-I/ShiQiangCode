package com.drstrong.health.datasync.utils;

import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.exception.BusinessException;

import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

import org.springframework.stereotype.Service;

import java.lang.reflect.ParameterizedType;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SpringContextUtil implements ApplicationContextAware  {
    private static ApplicationContext applicationContext;
    private static Map<Class, ServiceImpl> modelServiceMap = new ConcurrentHashMap<>();
    public static ApplicationContext getApplicationContext() {
        checkApplicationContext();
        return applicationContext;
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
        Map<String, ServiceImpl> serviceMap = SpringContextUtil.getBeanByType(ServiceImpl.class);
        serviceMap.forEach((k,v)->{
            ParameterizedType parameterizedType = (ParameterizedType)v.getClass().getSuperclass().getGenericSuperclass();
            Class actualTypeArgument = (Class) parameterizedType.getActualTypeArguments()[1];
            modelServiceMap.put(actualTypeArgument,v);
        });
    }

    public static ServiceImpl getServiceByModel(Class clazz) {
        checkApplicationContext();
        return  modelServiceMap.get(clazz);
    }


    public static <T> Map<String, T> getBeanByType(Class<T> clazz) {
        checkApplicationContext();
        return  applicationContext.getBeansOfType(clazz);
    }

    public static <T> T getBean(String name) {
        checkApplicationContext();
        return (T) applicationContext.getBean(name);
    }

    public static <T> T getBean(String name, Class<T> clazz) {
        checkApplicationContext();
        return applicationContext.getBean(name, clazz);
    }

    public static <T> T getBean(Class<T> clazz) {
        checkApplicationContext();
        return applicationContext.getBean(clazz);
    }

    private static void checkApplicationContext() {
        if (applicationContext == null) {
            throw new BusinessException("SpringContextUtil中applicationContext未注入");
        }
    }
}
