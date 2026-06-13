package com.drstrong.health.assistant.strategy.backlog;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author xushaohua
 * @since 2022/7/5
 */
@Service
@Slf4j
public class BacklogContext {

    @Autowired
    Map<String, IBacklogStrategy> strategies = new ConcurrentHashMap<>();

    public IBacklogStrategy getStrategy(String backlogType) {
        IBacklogStrategy strategy = strategies.get(backlogType);
        if (strategy == null) {
            log.error("根据backlogType未找到对应的规则{}", backlogType);
            return null;
        }
        return strategy;
    }
}
