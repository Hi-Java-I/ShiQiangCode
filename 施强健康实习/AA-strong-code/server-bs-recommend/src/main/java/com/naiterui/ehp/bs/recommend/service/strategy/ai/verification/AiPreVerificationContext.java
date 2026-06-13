package com.naiterui.ehp.bs.recommend.service.strategy.ai.verification;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @ClassName AiPreVerificationContext
 * @Description
 * @Author xuchenkang
 * @Date 2025/10/17 9:56
 */
@Service
@Slf4j
public class AiPreVerificationContext {
    @Autowired
    Map<String, IAiPreVerificationStrategy> strategies = new ConcurrentHashMap<>();

    public IAiPreVerificationStrategy getStrategy(String eventId) {
        IAiPreVerificationStrategy strategy = strategies.get(eventId + "_" + "verification");
        if (strategy == null) {
            log.error("根据eventId未找到对应的Ai工单校验的填充规则{}", eventId);
            return null;
        }
        return strategy;
    }
}
