package com.drstrong.health.user.service.source.strategy.loader;

import cn.hutool.extra.spring.SpringUtil;
import com.drstrong.health.user.dto.request.source.SourceCommonRequest;
import com.drstrong.health.user.entity.SourceConfigEntity;
import com.drstrong.health.user.service.source.ISourceConfigService;
import com.drstrong.health.user.service.source.strategy.SourceStrategy;
import com.drstrong.health.user.service.source.strategy.factory.SourceStrategyFactory;
import com.drstrong.health.user.service.source.strategy.scan.CooperationHospitalSourceStrategy;
import com.drstrong.health.user.service.source.strategy.scan.DefaultSourceStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Slf4j
public class DynamicStrategyLoader {

    @Resource
    private ISourceConfigService sourceConfigService;

    @Resource
    private SourceStrategyFactory sourceStrategyFactory;

    public SourceStrategy loadSourceStrategy(SourceCommonRequest sourceCommonRequest) {
        log.info("动态加载入参sourceCommonRequest:{}", sourceCommonRequest);
        SourceConfigEntity sourceConfigEntity = sourceConfigService.getConfigByUserTypeAndUserScene(sourceCommonRequest.getUserType(), sourceCommonRequest.getUserScene());

        if (sourceConfigEntity == null) {
            log.warn("规则未配置，跳过本次加载 ,sourceCommonRequest:{}", sourceCommonRequest);
            // 兜底方案逻辑和合作医院逻辑相同，改成合作医院的实现类
            return SpringUtil.getBean(CooperationHospitalSourceStrategy.class);
        }

        return sourceStrategyFactory.createSourceStrategy(sourceConfigEntity.getHandlerBean());
    }

}

