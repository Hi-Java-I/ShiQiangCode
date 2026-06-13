package com.drstrong.health.datasync.config;

import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * mybatis plus 插件配置
 *
 * @author liuqiuyi
 * @date 2021/12/16 17:52
 */
@Configuration
public class MybatisPlusConfig {
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new OptimisticLockerInnerInterceptor());
        return interceptor;
    }


    /**
     * 创建时间和修改时间自动插入的组件
     */
    @Bean
    @Primary
    public CustomizeMetaObjectHandler customizeMetaObjectHandler() {
        return new CustomizeMetaObjectHandler();
    }
}