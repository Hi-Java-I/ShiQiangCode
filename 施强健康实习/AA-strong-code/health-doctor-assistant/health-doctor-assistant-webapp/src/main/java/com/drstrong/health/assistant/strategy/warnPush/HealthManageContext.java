package com.drstrong.health.assistant.strategy.warnPush;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author chuangyin
 * @date 2025/12/19 10:10
 * @description 预警推送策略上下文
 */
@Slf4j
@Component
public class HealthManageContext {

    @Resource
    private List<HealthManagePushStrategy> strategyList;

    /**
     * 依次执行所有策略
     */
    public void executeAll() {
        if (strategyList == null || strategyList.isEmpty()) {
            log.warn("HealthManagePushContext.executeAll 未找到任何预警推送策略");
            return;
        }
        strategyList.sort(java.util.Comparator.comparingInt(HealthManagePushStrategy::order));

        for (HealthManagePushStrategy strategy : strategyList) {
            try {
                log.info("开始执行健管预警推送策略：{}", strategy.getStrategyName());
                strategy.pushHealthManageWarn();
                log.info("结束执行健管预警推送策略：{}", strategy.getStrategyName());
            } catch (Exception e) {
                // 防止一个策略异常导致整个任务失败
                log.error("执行健管预警推送策略异常：{}", strategy.getStrategyName(), e);
            }
        }
    }
}
