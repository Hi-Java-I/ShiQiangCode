package com.drstrong.health.assistant.mq.service;

import com.drstrong.health.common.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @description 解析请求
 * @author qiaojie
 **/
@Service
@Slf4j
public class ParseEventContext {

    @Autowired
    Map<String, IDealEventStrategy> strategies = new ConcurrentHashMap<>();

    public IDealEventStrategy getStrategy(String eventNameStrategy) {
        IDealEventStrategy strategy = strategies.get(eventNameStrategy);
        if (strategy == null) {
            log.error("根据eventName未找到对应的规则 : {}", eventNameStrategy);
            throw new BusinessException("根据eventName未找到对应的规则");
        }
        return strategy;
    }

}
