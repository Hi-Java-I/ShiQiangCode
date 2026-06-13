package com.drstrong.health.cure.service.cure.strategy.startConsult;

import com.drstrong.health.cure.service.cure.ConsultStartStrategy;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class ConsultStartStrategyFactory implements InitializingBean {
    private final Map<Integer, ConsultStartStrategy> strategyMap = new HashMap<Integer, ConsultStartStrategy>();

    @Resource
    private List<ConsultStartStrategy> strategies;

    @Override
    public void afterPropertiesSet() {
        // 遍历所有策略，实现按类型注册
        if (strategies != null) {
            for (ConsultStartStrategy strategy : strategies) {
                strategyMap.put(strategy.getConsultType(), strategy);
            }
        }
    }

    /**
     * 获取策略
     */
    public ConsultStartStrategy getStrategy(Integer type) {
        return strategyMap.get(type);
    }
}
