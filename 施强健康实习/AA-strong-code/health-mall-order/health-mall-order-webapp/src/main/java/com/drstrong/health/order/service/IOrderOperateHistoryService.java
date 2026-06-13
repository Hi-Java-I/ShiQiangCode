package com.drstrong.health.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.order.dao.mysql.OrderOperateHistoryDO;
import com.drstrong.health.order.model.entity.LogisticsOrderDO;
import com.drstrong.health.order.model.entity.OrderDO;

import java.util.List;

/**
 * <p>
 * 订单历史操作记录表 服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2021-12-09
 */
public interface IOrderOperateHistoryService extends IService<OrderOperateHistoryDO> {

    List<OrderOperateHistoryDO> findByOrderSn(String orderSn);

    void sendLog(Long userId, Integer orderSubStatus, String orderSn, String operateContent);

    void sendUserLog(Long userId, Integer orderSubStatus, String orderSn, String operateContent);

    void saveLogisticsOrder(Long orderId, String orderSn, String deliveryId, Long logisticsCompanyId, String operator);

    void updateLogisticsOrder(String deliveryId, Long logisticsCompanyId, LogisticsOrderDO logisticsOrder);

    void saveChangeHistory(OrderDO order, String content);
}
