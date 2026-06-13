package com.drstrong.health.assistant.config;

import com.github.rholder.retry.*;
import com.google.common.base.Predicates;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * @Author: zsy
 * @Date: 2024/9/9 11:54
 */
@Configuration
public class RetryConfig {

    @Bean
    public Retryer<Boolean> retryer() {
        return RetryerBuilder.<Boolean>newBuilder()
                .retryIfExceptionOfType(Exception.class) // 设置出现 Exception 异常就重试
                .retryIfResult(Predicates.equalTo(false)) // 设置结果为 false 才重试
                .withWaitStrategy(WaitStrategies.fixedWait(10, TimeUnit.SECONDS)) // 设置每次重试间隔为 10s
                .withStopStrategy(StopStrategies.stopAfterAttempt(5)) // 设置重试次数为 5 次，超过 5 次就停止
                .withAttemptTimeLimiter(AttemptTimeLimiters.fixedTimeLimit(3, TimeUnit.SECONDS)) // 设置每次重试的时间限制为 3s
                .build();
    }

}