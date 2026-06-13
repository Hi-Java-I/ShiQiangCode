package com.drstrong.health.message.service.notice.strategy;

import cn.hutool.core.text.StrFormatter;
import com.drstrong.health.common.exception.BusinessException;
import com.google.common.collect.Maps;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @author gujiadi@cnstrong.cn
 * @date 2023/2/3
 */
@Component
public class AppFactory {

    private static final Map<String, AppStrategy> APP_STRATEGY_MAP = Maps.newConcurrentMap();

    @Resource
    List<AppStrategy> appStrategyList;

    @PostConstruct
    public void postConstruct() {
        for (AppStrategy appStrategy : appStrategyList) {
            String code = Optional.ofNullable(appStrategy.getAppTypeEnum())
                    .orElseThrow(() -> new BusinessException(StrFormatter.format("该处理类{}未声明应用APP类型!!", appStrategy.getClass()))).getCode();
            APP_STRATEGY_MAP.put(code, appStrategy);
        }
    }

    /**
     * 根据APP类型 获取操作类
     */
    public AppStrategy getAppStrategy(String code) {
        return Optional.ofNullable(APP_STRATEGY_MAP.get(code)).orElseThrow(() -> new BusinessException(StrFormatter.format("未找到code为{}的应用处理类!", code)));
    }


}
