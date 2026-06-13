package com.drstrong.health.order.service;

import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.third.party.model.supplier.yt.dto.YtOrderInfoDTO;
import com.drstrong.health.third.party.model.supplier.zk.dto.ZkOrderInfoDTO;
import com.drstrong.health.ware.model.deposit.OrderFeedback;

/**
 * @Author xieYueFeng
 * @Date 2022/08/19/17:49
 */
public interface IDepositOrderStatusService {
    /**
     * 确认订单状态
     * @param orderDO order
     * @param orderFeedback  第三方回调结果
     */
     void confirmOrderStatus(OrderDO orderDO, OrderFeedback orderFeedback) ;

    void confirmYtOrderStatus(OrderDO orderDO, YtOrderInfoDTO ytOrderInfoDTO);

    void confirmZkOrderStatus(OrderDO orderDO, ZkOrderInfoDTO zkOrderInfoDTO);
}
