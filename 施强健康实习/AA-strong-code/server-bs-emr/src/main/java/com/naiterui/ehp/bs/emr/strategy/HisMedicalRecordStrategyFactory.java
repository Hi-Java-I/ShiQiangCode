package com.naiterui.ehp.bs.emr.strategy;


import com.drstrong.health.common.exception.BusinessException;
import com.naiterui.ehp.bs.emr.enums.HisStrategyTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@Component
public class HisMedicalRecordStrategyFactory {

    @Resource
    private ApplicationContext applicationContext;

    public HisMedicalRecordStrategy getStrategy(Integer type) {
        HisStrategyTypeEnum strategyEnum = HisStrategyTypeEnum.fromType(type);
        if (strategyEnum == null) {
            throw new BusinessException("无效的HIS策略类型: " + type);
        }

        try {
            return (HisMedicalRecordStrategy) applicationContext.getBean(strategyEnum.getBeanName());
        } catch (Exception e) {
            throw new BusinessException("未找到对应的HIS策略实现，type = " + type);

        }
    }
}
