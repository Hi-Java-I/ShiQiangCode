package com.drstrong.ai.assistant.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 线程池配置
 * 
 * @author ：liuweichen
 * @date ：2025/07/08
 * @description ：线程池配置
 */
@Configuration
public class ThreadPoolConfig {

    @Bean(name = "llmJusticeExecutor")
    public ThreadPoolExecutor llmJusticeExecutor() {
        return new ThreadPoolExecutor(
                2, // 核心线程数
                4, // 最大线程数
                60L, // 空闲线程存活时间
                TimeUnit.SECONDS, // 时间单位
                new LinkedBlockingQueue<>(100), // 任务队列
                new ThreadPoolExecutor.CallerRunsPolicy() // 拒绝策略
        );
    }
}