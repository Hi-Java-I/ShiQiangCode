package com.drstrong.health.gateway.filter;

/**
 * @author zhaoyingjie@cnstrong.cn
 * <p> Description : 过滤器排序值统一管理 </p>
 */
public class FilterOrder {
    private FilterOrder() {

    }

    private static final int INITIAL_ORDER = -10;
    private static final int ORDER_STEP = 10;
    private static final int ORDER_SMALL_STEP = 1;

    public static final int GLOBAL_LOG_FILTER_ORDER = INITIAL_ORDER;
    public static final int GLOBAL_SLEUTH_FILTER_ORDER = GLOBAL_LOG_FILTER_ORDER + ORDER_SMALL_STEP;
    public static final int GLOBAL_HEAD_FILTER_ORDER = GLOBAL_LOG_FILTER_ORDER + ORDER_STEP;
    public static final int GLOBAL_CERTIFICATION_FILTER_ORDER = GLOBAL_HEAD_FILTER_ORDER + ORDER_STEP;
    public static final int GLOBAL_PERMISSION_FILTER_ORDER = GLOBAL_CERTIFICATION_FILTER_ORDER + ORDER_STEP;
    public static final int GLOBAL_CORS_FILTER_ORDER = GLOBAL_CERTIFICATION_FILTER_ORDER + ORDER_STEP;
}
