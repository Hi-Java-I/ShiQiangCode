package com.drstrong.health.assistant.strategy.privateChat;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
@Service
@Slf4j
public class PrivateChatContext {
    @Autowired
    Map<String, IPrivateChatStrategy> privateChatStrategy = new ConcurrentHashMap<>();

    public IPrivateChatStrategy getStrategy(String eventId) {
        IPrivateChatStrategy strategy = privateChatStrategy.get(eventId);
        if (strategy == null) {
            log.error("根据eventId未找到对应的规则{}", eventId);
            return null;
        }
        return strategy;
    }

}
