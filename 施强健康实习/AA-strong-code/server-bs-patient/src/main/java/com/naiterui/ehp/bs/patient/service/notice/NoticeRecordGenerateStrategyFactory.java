package com.naiterui.ehp.bs.patient.service.notice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 患者通知记录生成策略工厂（自动注册所有策略实现）
 */
@Component
public class NoticeRecordGenerateStrategyFactory {

    private final Map<Integer, NoticeRecordGenerateStrategy> strategyMap = new HashMap<>();

    @Autowired
    public NoticeRecordGenerateStrategyFactory(List<NoticeRecordGenerateStrategy> strategies) {
        // 遍历所有策略实现，以 supportType 为 key 注册到 map
        strategies.forEach(strategy ->
                strategyMap.put(strategy.supportType(), strategy)
        );
    }

    /**
     * 根据通知类型获取对应的策略
     *
     * @param type 通知类型（对应 PatientNoticeRecordTypeEnum 的 code）
     * @return 策略实例
     */
    public Optional<NoticeRecordGenerateStrategy> getStrategy(Integer type) {
        return Optional.ofNullable(strategyMap.get(type));
    }
}