package com.drstrong.health.datasync.config;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Set;
import java.util.concurrent.TimeUnit;

@Configuration
public class CacheConfig {

    public static final String HAINAN_DOCTOR_IDS_CACHE_KEY= "hainanDoctorIDs";
    public static final String HAINAN_DOCTOR_UC_USER_ID_CACHE_KEY= "hainanDoctorUcUserIds";

    public static final String HAINAN_USER_ID_CACHE_KEY= "hainanUserIds";
    @Bean(name = "cache")
    public Cache<String, Set<Long>> cache(){
        return Caffeine.newBuilder()
                // 写入/访问 后固定的 更新时间
                .initialCapacity(100)
                .maximumSize(1000)
                .build();
    }
}
