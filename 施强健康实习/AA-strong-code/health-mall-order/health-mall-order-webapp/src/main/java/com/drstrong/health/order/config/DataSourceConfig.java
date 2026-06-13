package com.drstrong.health.order.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

/**
 * @ClassName: DataSourceConfig
 * @Author:fant
 * @Description: 数据源配置类
 * @Date:Create in 9:33 2021/12/10
 * @version: v1.0
 */
@Configuration
@MapperScan(basePackages = {"com.drstrong.health.order.dao.mybatis"})
public class DataSourceConfig {
    @Bean
    @ConfigurationProperties(prefix = "spring.datasource")
    public DataSource dataSource() {
        return DataSourceBuilder.create().build();
    }
}
