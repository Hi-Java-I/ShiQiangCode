package com.drstrong.health.order.service.impl;

import cn.strong.mybatis.plus.extend.CustomServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.drstrong.health.order.constants.enums.DelFlagEnum;
import com.drstrong.health.order.constants.enums.OrderOperateTypeEnum;
import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import com.drstrong.health.order.dao.mybatis.OrderOperateHistoryMapper;
import com.drstrong.health.order.dao.mysql.OrderOperateHistoryDO;
import com.drstrong.health.order.model.entity.LogisticsOrderDO;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.mq.OrderLogisticsHandler;
import com.drstrong.health.order.service.ILogisticsOrderService;
import com.drstrong.health.order.service.IOrderOperateHistoryService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 订单历史操作记录表 服务实现类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2021-12-09
 */
@Service
public class OrderOperateHistoryServiceImpl extends CustomServiceImpl<OrderOperateHistoryMapper, OrderOperateHistoryDO> implements IOrderOperateHistoryService {

    @Resource
    private ILogisticsOrderService logisticsOrderService;

    @Resource
    private OrderLogisticsHandler orderLogisticsHandler;

    private static final String[] IGNORE_LOGISTICS_UPDATEPROPERTIES = new String[]{"id", "deliveryId", "logisticsCompanyId", "changedAt"};

    @Override
    public List<OrderOperateHistoryDO> findByOrderSn(String orderSn) {
        QueryWrapper<OrderOperateHistoryDO> qw = new QueryWrapper<>();
        qw.lambda().eq(OrderOperateHistoryDO::getOrderSn, orderSn).eq(OrderOperateHistoryDO::getDelFlag, false);
        return this.list(qw);
    }

    /**
     * 记录
     */
    @Override
    public void sendLog(Long userId, Integer orderSubStatus, String orderSn, String operateContent) {
        OrderOperateHistoryDO orderOperateHistoryDO = new OrderOperateHistoryDO();
        orderOperateHistoryDO.setOrderSn(orderSn);
        orderOperateHistoryDO.setOperateUserId(userId);
        orderOperateHistoryDO.setOperateType(OrderOperateTypeEnum.ADMIN.getCode());
        orderOperateHistoryDO.setRemark(operateContent);
        orderOperateHistoryDO.setAfterOrderSubStatus(orderSubStatus);
        this.save(orderOperateHistoryDO);
    }

    @Override
    public void sendUserLog(Long userId, Integer orderSubStatus, String orderSn, String operateContent) {
        OrderOperateHistoryDO orderOperateHistoryDO = new OrderOperateHistoryDO();
        orderOperateHistoryDO.setOrderSn(orderSn);
        orderOperateHistoryDO.setOperateUserId(userId);
        orderOperateHistoryDO.setOperateType(OrderOperateTypeEnum.USER.getCode());
        orderOperateHistoryDO.setRemark(operateContent);
        orderOperateHistoryDO.setAfterOrderSubStatus(orderSubStatus);
        this.save(orderOperateHistoryDO);
    }

    /**
     * 保存订单操作记录
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveLogisticsOrder(Long orderId, String orderSn, String deliveryId, Long logisticsCompanyId, String operator) {
        LogisticsOrderDO logisticsOrder = new LogisticsOrderDO();
        logisticsOrder.setOrderId(orderId)
                .setOrderSn(orderSn)
                .setDeliveryId(deliveryId)
                .setLogisticsCompanyId(logisticsCompanyId)
                .setCreatedBy(operator)
                .setChangedBy(operator);
        logisticsOrderService.saveOrUpdateLogisticsOrder(logisticsOrder, Boolean.TRUE);
        // 同步物流信息到Mongo
        orderLogisticsHandler.sendOrderLogistics(logisticsOrder);
    }

    /**
     * 更新物流公司+物流单号
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateLogisticsOrder(String deliveryId, Long logisticsCompanyId, LogisticsOrderDO logisticsOrder) {
        logisticsOrderService.lambdaUpdate()
                .eq(LogisticsOrderDO::getId, logisticsOrder.getId())
                .set(LogisticsOrderDO::getDelFlag, DelFlagEnum.IS_DELETED.getCode())
                .update();

        LogisticsOrderDO logisticsOrderDO = new LogisticsOrderDO();
        BeanUtils.copyProperties(logisticsOrder, logisticsOrderDO, IGNORE_LOGISTICS_UPDATEPROPERTIES);
        logisticsOrderDO.setDeliveryId(deliveryId);
        logisticsOrderDO.setLogisticsCompanyId(logisticsCompanyId);
        logisticsOrderDO.setChangedAt(LocalDateTime.now());
        this.logisticsOrderService.save(logisticsOrderDO);
        // 同步物流信息到Mongo
        orderLogisticsHandler.sendOrderLogistics(logisticsOrderDO);
    }

    /**
     * 记录物流信息更新成功后的日志
     *
     * @param order
     */
    @Override
    public void saveChangeHistory(OrderDO order, String content) {
        OrderOperateHistoryDO orderOperateHistoryDO = new OrderOperateHistoryDO();
        orderOperateHistoryDO.setOrderType(order.getOrderType());
        orderOperateHistoryDO.setOrderSn(order.getOrderSn());
        orderOperateHistoryDO.setContent(content);
        orderOperateHistoryDO.setBeforeOrderStatus(order.getOrderStatus());
        orderOperateHistoryDO.setBeforeOrderSubStatus(order.getOrderSubStatus());
        orderOperateHistoryDO.setAfterOrderStatus(OrderStatusEnum.WAIT_RECEIVING.getCode());
        orderOperateHistoryDO.setAfterOrderSubStatus(OrderStatusEnum.WAIT_RECEIVING_SUB_HAS_LOGISTICS.getCode());
        orderOperateHistoryDO.setRemark(content);
        this.save(orderOperateHistoryDO);
    }
}
