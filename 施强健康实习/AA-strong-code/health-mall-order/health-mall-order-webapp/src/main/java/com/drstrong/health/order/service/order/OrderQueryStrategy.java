package com.drstrong.health.order.service.order;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.order.model.request.OrderListRequest;
import com.drstrong.health.order.model.response.order.OrderInfoDetailResponse;
import com.drstrong.health.order.model.response.order.OrderListInfoResponse;

import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/8/6 16:06
 */
public abstract class OrderQueryStrategy {
    /**
     * 供应链四期 - 分页查询待付款订单列表
     *
     * @author liuqiuyi
     * @date 2023/11/2 17:41
     */
    public List<OrderListInfoResponse> getVirtualOrderPageV2(OrderListRequest orderListRequest, Page<OrderListInfoResponse> page) {
        throw new UnsupportedOperationException("暂不支持");
    }

    /**
     * 供应链四期 - 分页查询订单信息
     *
     * @author liuqiuyi
     * @date 2023/11/2 17:44
     */
    public List<OrderListInfoResponse> getOrderResponsePage(OrderListRequest orderListRequest, Page<OrderListInfoResponse> page) {
        throw new UnsupportedOperationException("暂不支持");
    }

    /**
     * 订单详情
     *
     * @param orderSn
     * @return
     */
    public OrderInfoDetailResponse getOrderDetail(String orderSn) {
        throw new UnsupportedOperationException("暂不支持");
    }
}
