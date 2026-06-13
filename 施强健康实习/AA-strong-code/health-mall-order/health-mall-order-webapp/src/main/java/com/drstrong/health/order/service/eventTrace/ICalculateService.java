package com.drstrong.health.order.service.eventTrace;

import com.drstrong.health.order.model.entity.OmsOrderSkuIncentivePolicyDO;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.model.entity.OrderItemDO;

import java.util.List;
import java.util.Map;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2024/9/11
 */
public interface ICalculateService {

    Map<String, String> matchCalculationDimensions(List<OmsOrderSkuIncentivePolicyDO> omsOrderSkuIncentivePolicyList, List<OrderItemDO> childOrderItemList, List<OrderDO> childOrderList);

}
