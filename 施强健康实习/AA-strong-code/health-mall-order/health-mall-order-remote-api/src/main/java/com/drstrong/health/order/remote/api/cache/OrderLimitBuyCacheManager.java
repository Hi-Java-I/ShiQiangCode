package com.drstrong.health.order.remote.api.cache;

public class OrderLimitBuyCacheManager {

    public static final String ORDER_LIMIT_BUY_KEY = "ORDER:LIMIT:BUY:%s_%s";

    public static  String getCacheKey(Long ucUserId, Long skuId){
        return String.format(ORDER_LIMIT_BUY_KEY, ucUserId, skuId);
    }

}
