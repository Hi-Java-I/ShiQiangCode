package com.drstrong.health.assistant.strategy.subTask;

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
 * @date 2023/6/12
 */
@Component
public class SubTaskFactory {

    @Resource
    List<SubTaskStrategy> subTaskStrategyList;

    private static final Map<String, SubTaskStrategy> SUB_TASK_STRATEGY_MAP = Maps.newConcurrentMap();

    @PostConstruct
    public void postConstruct() {
        for (SubTaskStrategy subTaskStrategy : subTaskStrategyList) {
            String value = Optional.ofNullable(subTaskStrategy.getSubTaskBusinessTypeEnum())
                    .orElseThrow(() -> new BusinessException(StrFormatter.format("该处理类{}未声明用户类型!!", subTaskStrategy.getClass()))).getCode();
            SUB_TASK_STRATEGY_MAP.put(value, subTaskStrategy);

        }
    }

    /**
     * 根据合同类型 获取操作类
     */
    public SubTaskStrategy getSubTaskStrategy(String value) {
        return Optional.ofNullable(SUB_TASK_STRATEGY_MAP.get(value)).orElseThrow(() -> new BusinessException(StrFormatter.format("未找到value为{}的用户处理类!", value)));
    }

}
