package com.drstrong.health.cure.service.cure.strategy.im;

import com.drstrong.health.common.enums.ConsultReservationEventTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class ConsultReservationImStrategyFactory {
    private final Map<ConsultReservationEventTypeEnum, AbstractConsultReservationImStrategy> strategyMap = new HashMap<>();

    @Autowired
    public ConsultReservationImStrategyFactory(List<AbstractConsultReservationImStrategy> strategies) {
        for (AbstractConsultReservationImStrategy strategy : strategies) {
            // 遍历该策略支持的所有事件类型，逐个绑定到同一个策略
            List<ConsultReservationEventTypeEnum> supportedEvents = strategy.getSupportedEvents();
            for (ConsultReservationEventTypeEnum eventType : supportedEvents) {
                // 防止重复绑定（如果多个策略支持同一个事件，抛异常提示）
                if (strategyMap.containsKey(eventType)) {
                    throw new BusinessException("事件类型" + eventType + "已绑定策略，请勿重复配置");
                }
                strategyMap.put(eventType, strategy);
            }
        }
    }

    public AbstractConsultReservationImStrategy getStrategy(ConsultReservationEventTypeEnum eventType) {
        AbstractConsultReservationImStrategy strategy = strategyMap.get(eventType);
        if (strategy == null) {
            throw new BusinessException("未找到对应的IM消息策略: " + eventType);
        }
        return strategy;
    }
}
