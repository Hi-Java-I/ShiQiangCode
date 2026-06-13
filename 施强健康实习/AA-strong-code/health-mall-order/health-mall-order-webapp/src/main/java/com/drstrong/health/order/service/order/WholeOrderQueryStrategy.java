package com.drstrong.health.order.service.order;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import com.drstrong.health.order.model.request.OrderListRequest;
import com.drstrong.health.order.model.response.order.OrderListInfoResponse;
import com.drstrong.health.order.utils.PageUtil;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/8/6 16:19
 */
@Service
@Slf4j
public class WholeOrderQueryStrategy extends OrderQueryStrategy implements InitializingBean {

    @Resource(name = "waitPayOrderQueryStrategy")
    private OrderQueryStrategy waitPayOrderQueryStrategy;

    @Resource(name = "otherOrderQueryStrategy")
    private OrderQueryStrategy otherOrderQueryStrategy;

    /**
     * 供应链四期 - 分页查询订单信息
     *
     * @param orderListRequest
     * @param page
     * @return
     */
    @Override
    public List<OrderListInfoResponse> getOrderResponsePage(OrderListRequest orderListRequest, Page<OrderListInfoResponse> page) {
        List<OrderListInfoResponse> orderDetailResponseList = Lists.newArrayList();
        //查询待付款订单
        List<OrderListInfoResponse> waitPayOrderList = waitPayOrderQueryStrategy.getVirtualOrderPageV2(orderListRequest, null);
        //查询其他状态的订单,去除待付款
        List<OrderListInfoResponse> otherOrderList = otherOrderQueryStrategy.getOrderResponsePage(orderListRequest, null);
        otherOrderList.removeIf(x -> OrderStatusEnum.isWaitPayment(x.getOrderStatus()));
        orderDetailResponseList.addAll(waitPayOrderList);
        orderDetailResponseList.addAll(otherOrderList);
        return PageUtil.page(page, orderDetailResponseList);
    }

    @Override
    public void afterPropertiesSet() {
        OrderQueryFactory.register(OrderStatusEnum.ALL_STATUS.getCode(), this);
    }
}
