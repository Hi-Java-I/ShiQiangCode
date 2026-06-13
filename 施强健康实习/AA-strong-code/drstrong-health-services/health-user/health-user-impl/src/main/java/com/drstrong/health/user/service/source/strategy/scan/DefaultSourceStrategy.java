package com.drstrong.health.user.service.source.strategy.scan;

import com.drstrong.health.user.dto.request.source.SourceCommonRequest;
import com.drstrong.health.user.service.source.strategy.SourceStrategy;
import org.springframework.stereotype.Component;


/**
 * @Author andy
 * @CDate 2025/3/14
 */
@Component
public class DefaultSourceStrategy implements SourceStrategy {


    @Override
    public Object execute(SourceCommonRequest sourceCommonRequest) {
        // 1. obtain data

        // 2. field mapping
        return null;
    }
}