package com.drstrong.health.user.service.source.strategy.factory;

import com.drstrong.health.common.utils.SpringContextHolder;
import com.drstrong.health.user.service.source.strategy.SourceStrategy;
import org.springframework.stereotype.Component;

@Component
public class SourceStrategyFactory {
    private SourceStrategyFactory() {

    }

    public SourceStrategy createSourceStrategy(String strategyType) {
        return SpringContextHolder.getBean(strategyType);
    }
}
