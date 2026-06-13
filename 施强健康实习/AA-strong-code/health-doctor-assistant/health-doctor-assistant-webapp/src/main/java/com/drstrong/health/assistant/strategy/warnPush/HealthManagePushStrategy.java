package com.drstrong.health.assistant.strategy.warnPush;

/**
 * @author chuangyin
 * @date 2025/12/19 10:08
 * @description 健管预警推送策略接口
 */
public interface HealthManagePushStrategy {

    void pushHealthManageWarn();

    String getStrategyName();
    int order(); // 越小越先执行
}
