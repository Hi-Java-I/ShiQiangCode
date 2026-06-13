package com.naiterui.ehp.bs.doctor.utils;

import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.drstrong.health.common.resilience4j.IStrongCircuitBreaker;
import com.naiterui.ehp.bs.doctor.mq.SystemAlarmProducer;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author liuqiuyi
 * @date 2025/12/17 20:35
 */
@Component
@Slf4j
public class DoctorDefaultCircuitBreaker implements IStrongCircuitBreaker {
    public static final String SPRING_PROFILES_ACTIVE_KEY = "spring.profiles.active";
    public static final String SPRING_APPLICATION_NAME_KEY = "spring.application.name";
    public static final String ENV_KEY = "env";
    public static final String UNKNOWN = "未知";
    public static final String DEFAULT_CIRCUIT_BREAKER_NAME = "DoctorDefaultCircuitBreaker";
    public static final String LOG_TEMPLATE = "【%s】【%s】【%s】 %s 熔断器状态发生变更：从 %s 切换为 %s ，请及时关注！";
    public static final String OPEN_MSG = "【%s】【%s】【%s】 %s 熔断器启动，接口开始降级返回默认值，请及时关注！";
    public static final String CLOSED_MSG = "【%s】【%s】【%s】 %s 熔断器关闭，接口恢复正常请求";
    public static final String HALF_OPEN_MSG = "【%s】【%s】【%s】 %s 熔断器半开，尝试恢复接口调用";

    @Resource
    SystemAlarmProducer systemAlarmProducer;

    @Bean
    public CircuitBreakerRegistry doctorCircuitBreakerRegistry() {
        return createCircuitBreaker();
    }

    @Override
    public CircuitBreakerRegistry createCircuitBreaker() {
        // 创建 CircuitBreakerRegistry 并注册默认配置
        CircuitBreakerRegistry registry = CircuitBreakerRegistry.of(buildCircuitBreakerConfig());
        CircuitBreaker defaultCircuitBreaker = registry.circuitBreaker(DEFAULT_CIRCUIT_BREAKER_NAME);
        // 添加监听器以处理状态变更事件
        addCircuitBreakerListeners(defaultCircuitBreaker, DEFAULT_CIRCUIT_BREAKER_NAME);
        return registry;
    }

    @Override
    public void addCircuitBreakerListeners(CircuitBreaker circuitBreaker, String circuitBreakerName) {
        circuitBreaker.getEventPublisher().onStateTransition(event -> {
            CircuitBreaker.State oldState = event.getStateTransition().getFromState();
            CircuitBreaker.State newState = event.getStateTransition().getToState();
            log.error("{} CircuitBreaker transitioned from {} to {}", circuitBreakerName, oldState, newState);
            // 获取环境、服务名称和env参数
            String active = StrUtil.nullToDefault(SpringUtil.getProperty(SPRING_PROFILES_ACTIVE_KEY), UNKNOWN);
            String applicationName = StrUtil.nullToDefault(SpringUtil.getProperty(SPRING_APPLICATION_NAME_KEY), UNKNOWN);
            String env = StrUtil.nullToDefault(SpringUtil.getProperty(ENV_KEY), UNKNOWN);
            // 发送企微告警
            String msg;
            switch (newState) {
                case OPEN:
                    msg = String.format(OPEN_MSG, active, applicationName, env, circuitBreakerName);
                    break;
                case CLOSED:
                    msg = String.format(CLOSED_MSG, active, applicationName, env, circuitBreakerName);
                    break;
                case HALF_OPEN:
                    msg = String.format(HALF_OPEN_MSG, active, applicationName, env, circuitBreakerName);
                    break;
                default:
                    msg = String.format(LOG_TEMPLATE, active, applicationName, env, circuitBreakerName, oldState, newState);
                    break;
            }
            systemAlarmProducer.sendSystemAlarmText(msg);
        });
    }
}
