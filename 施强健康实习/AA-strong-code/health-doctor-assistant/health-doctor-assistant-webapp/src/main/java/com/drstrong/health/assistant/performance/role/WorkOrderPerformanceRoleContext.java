package com.drstrong.health.assistant.performance.role;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @see cn.strong.letao.work.order.constants.WorkOrderBusinessType
 */
@Slf4j
public class WorkOrderPerformanceRoleContext {

    /**
     * 建管绩效判断实现类 bean注入时的name 前缀
     */
    public static final String PERFORMANCE_ROLE_BEAN_NAME_PREFIX = "performance_role_bean_name_prefix_";


    private static final Map<String, IPerformanceRole> strategies = new ConcurrentHashMap<>();

    private WorkOrderPerformanceRoleContext() {
    }

    public static IPerformanceRole getStrategy(String beanName) {
        IPerformanceRole strategy = strategies.get(beanName);
        if (strategy == null) {
            log.info("根据beanName未找到对应的规则{}", beanName);
            return null;
        }
        return strategy;
    }

    public static IPerformanceRole getStrategyByClazzName(String beanName) {
        IPerformanceRole strategy = strategies.get(PERFORMANCE_ROLE_BEAN_NAME_PREFIX + beanName);
        if (strategy == null) {
            log.info("根据beanName未找到对应的规则{}", beanName);
            return null;
        }
        return strategy;
    }

    public static void register(String key, IPerformanceRole value) {
        if (StringUtils.isNotBlank(key) && null != value) {
            strategies.put(key, value);
        }
    }
}
