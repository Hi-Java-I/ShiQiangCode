package com.drstrong.health.order.model.dto;

import com.drstrong.health.order.model.request.OrderConfirmRequest;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @ClassName: OrderConfirmPrepareDataDTO
 * @Author:fant
 * @Description: 订单确认数据准备DTO
 * @Date:Create in 11:24 2021/12/15
 * @version: v1.0
 */
@Data
public class OrderConfirmRequestDataDTO {
    /**
     * 需要获取商品信息的skuId集合
     */
    private List<Long> skuIds;
    /**
     * 自主购买的skuId及其数量信息
     */
    private Map<Long, Integer> skuIdAndMySelfQuantityMap;
    /**
     * skuId以及购物车id对应的map
     */
    private Map<Long,Long> skuIdAndShopCartIdMap;
    /**
     * 健康辅助方及其对应的sku集合信息
     */
    private Map<Long, List<OrderConfirmRequest.ConfirmDetailRequest>> healthIdAndConfirmDetailListMap;
}
