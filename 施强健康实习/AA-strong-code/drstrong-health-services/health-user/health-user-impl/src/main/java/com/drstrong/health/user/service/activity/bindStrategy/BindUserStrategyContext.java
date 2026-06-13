package com.drstrong.health.user.service.activity.bindStrategy;

import com.drstrong.health.user.dto.request.activity.ActivityManageUpdateRequest;
import com.drstrong.health.user.enums.ActivityEnum;
import com.drstrong.health.user.enums.UcUserSourceEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class BindUserStrategyContext {

    private final Map<UcUserSourceEnum, BindUserStrategy> strategyMap = new ConcurrentHashMap<>();

    private final Map<ActivityEnum, BindUserStrategy> activityStrategyMap = new ConcurrentHashMap<>();

    @Autowired
    private ApplicationContext applicationContext;

    @PostConstruct
    public void initStrategies() {
        // 自动发现所有策略实现
        applicationContext.getBeansOfType(BindUserStrategy.class)
                .values()
                .stream()
                .filter(strategy -> {
                    UcUserSourceEnum type = strategy.getStrategyType();
                    if (type == null) {
                        log.warn("策略类 {} 未正确实现getStrategyType()方法", strategy.getClass().getSimpleName());
                        return false;
                    }
                    return true;
                })
                .forEach(strategy ->
                        strategyMap.put(strategy.getStrategyType(), strategy));
        applicationContext.getBeansOfType(BindUserStrategy.class)
                .values()
                .forEach(strategy ->
                        activityStrategyMap.put(strategy.getActivityEnum(), strategy));
    }

    public BindUserStrategy getStrategy(UcUserSourceEnum type) {
        return strategyMap.get(type);
    }

    public BindUserStrategy getStrategy(String projectCode) {
        ActivityEnum type = ActivityEnum.getByCode(projectCode);
        if (type != null){
            return activityStrategyMap.get(type);
        }
        return null;
    }

    public Integer getProjectJoinUserCount(String projectCode) {
        BindUserStrategy strategy = getStrategy(projectCode);
        if (strategy != null) {
            return strategy.joinProjectCount(projectCode);
        }
        return 0;
    }


    public void cmsBindDoctor(ActivityManageUpdateRequest activityManageUpdateRequest) {
        BindUserStrategy strategy = getStrategy(activityManageUpdateRequest.getProjectCode());
        if (strategy != null) {
            strategy.cmsBindDoctor(activityManageUpdateRequest);
        }
    }
}
