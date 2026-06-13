package com.drstrong.health.cure.util;

import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

/**
 * @author: wuheng
 * @decription:
 * @date: 2024/12/23 15:30
 */
@Component
public class BeanHelper implements ApplicationContextAware {

    private static ApplicationContext context;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) {
        context = applicationContext;
    }

    // 手动获取 Bean
    public static <T> T getBean(Class<T> beanClass) {
        return context.getBean(beanClass);
    }
}
