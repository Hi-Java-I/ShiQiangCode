package com.drstrong.health.assistant.performance.workorder;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @see cn.strong.letao.work.order.constants.WorkOrderBusinessType
 */
@Slf4j
public class WorkOrderPerformanceContext {

    /**
     * 建管绩效判断实现类 bean注入时的name 前缀
     */
    public static final String PERFORMANCE_BEAN_NAME_PREFIX = "performance_bean_name_prefix_";

    public static final String RECOMMEND_IMPL= "recommendPerformanceImpl";


    private static final Map<String, BaseAbsWorkOrderPerformance> strategies = new ConcurrentHashMap<>();

    private WorkOrderPerformanceContext() {
    }

    public static BaseAbsWorkOrderPerformance getStrategy(Integer workOrderBusinessType) {
        BaseAbsWorkOrderPerformance strategy = strategies.get(PERFORMANCE_BEAN_NAME_PREFIX + workOrderBusinessType);
        if (strategy == null) {
            log.info("根据workOrderBusinessType未找到对应的规则{}", workOrderBusinessType);
            return null;
        }
        return strategy;
    }


    public static BaseAbsWorkOrderPerformance getStrategy(String workOrderBusinessType) {
        BaseAbsWorkOrderPerformance strategy = strategies.get(workOrderBusinessType);
        if (strategy == null) {
            log.info("根据workOrderBusinessType未找到对应的规则{}", workOrderBusinessType);
            return null;
        }
        return strategy;
    }



    public static void register(String key, BaseAbsWorkOrderPerformance value) {
        if (StringUtils.isNotBlank(key) && null != value) {
            strategies.put(key, value);
        }
    }
}
