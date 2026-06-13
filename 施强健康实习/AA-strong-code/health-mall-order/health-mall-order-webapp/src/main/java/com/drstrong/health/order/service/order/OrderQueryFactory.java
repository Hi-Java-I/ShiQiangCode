package com.drstrong.health.order.service.order;

import com.google.common.collect.Maps;

import java.util.Map;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/8/6 14:50
 */
public class OrderQueryFactory {
    private static final Map<Integer, OrderQueryStrategy> orderQueryStrategyMap = Maps.newConcurrentMap();

    private OrderQueryFactory() {

    }

    public static OrderQueryStrategy getByOrderStatus(Integer status) {
        OrderQueryStrategy orderQueryStrategy = orderQueryStrategyMap.get(status);
        if (null != orderQueryStrategy) {
            return orderQueryStrategy;
        } else {
            throw new UnsupportedOperationException("暂不支持该订单状态查询");
        }
    }

    public static void register(Integer type, OrderQueryStrategy orderQueryStrategy) {
        if (null != type && null != orderQueryStrategy) {
            orderQueryStrategyMap.put(type, orderQueryStrategy);
        }
    }
}
