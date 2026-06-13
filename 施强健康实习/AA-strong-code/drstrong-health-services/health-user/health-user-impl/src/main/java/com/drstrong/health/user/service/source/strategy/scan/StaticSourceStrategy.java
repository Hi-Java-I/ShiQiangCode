package com.drstrong.health.user.service.source.strategy.scan;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.user.dto.request.source.SourceCommonRequest;
import com.drstrong.health.user.entity.SourceConfigEntity;
import com.drstrong.health.user.service.source.ISourceConfigService;
import com.drstrong.health.user.service.source.strategy.SourceStrategy;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;

/**
 * @Author andy
 * @CDate 2025/3/14
 */
@Component("StaticSourceStrategy")
public class StaticSourceStrategy implements SourceStrategy {

    @Resource
    private ISourceConfigService sourceConfigService;

    @Override
    public Object execute(SourceCommonRequest sourceCommonRequest) {
        // 1. obtain data
        SourceConfigEntity sourceConfigEntity = sourceConfigService.getConfigByUserTypeAndUserScene(sourceCommonRequest.getUserType(), sourceCommonRequest.getUserScene());

        // 2. field mapping
        return JSON.parseObject(sourceConfigEntity.getFieldMapping());
    }
}