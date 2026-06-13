package com.drstrong.health.order.facade;

import com.drstrong.health.order.model.response.dept.OrderDeptResponse;

import java.util.Collection;
import java.util.List;

/**
 * @Author: liuyi
 * @CreateTime: 2024-08-29
 * @Description: 订单组织架构关系
 * @Version: 1.0
 */
public interface IOrderDeptFacade {

    List<OrderDeptResponse> getOrderDeptRelationByOrderSns(Collection<String> orderSns);
}
