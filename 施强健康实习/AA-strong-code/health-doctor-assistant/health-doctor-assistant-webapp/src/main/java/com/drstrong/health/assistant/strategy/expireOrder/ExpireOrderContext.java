package com.drstrong.health.assistant.strategy.expireOrder;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author liping
 * @since 2022/1/21
 */
@Service
@Slf4j
public class ExpireOrderContext {

    @Autowired
    Map<String, IExpireOrderStrategy> strategies = new ConcurrentHashMap<>();

    public IExpireOrderStrategy getStrategy(String eventId) {
        IExpireOrderStrategy strategy = strategies.get(eventId + "ExpireOrder");
        if (strategy == null) {
            log.error("根据eventId未找到对应的规则{}", eventId);
            return null;
        }
        return strategy;
    }

}
