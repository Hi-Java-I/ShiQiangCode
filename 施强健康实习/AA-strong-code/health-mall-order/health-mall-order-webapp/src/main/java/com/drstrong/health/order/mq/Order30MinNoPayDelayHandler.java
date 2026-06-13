package com.drstrong.health.order.mq;

import com.drstrong.health.common.enums.MqDelayLevelEnum;
import com.drstrong.health.order.config.MqTopicConfig;
import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import com.drstrong.health.order.model.entity.OrderCombineDO;
import com.drstrong.health.order.mq.model.event.Order30MinNoPayEvent;
import com.drstrong.health.order.service.IOrderCombineService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @ClassName: Order30MinNoPayDelayHandler
 * @Author:fant
 * @Description: 30分钟未支付，给用户提醒的消息
 * @Date:Create in 16:15 2022/1/5
 * @version: v1.0
 */
@Slf4j
@Service
public class Order30MinNoPayDelayHandler extends BaseMqMessageHandler {

    @Resource
    private IOrderCombineService orderCombineService;

    @Resource
    private MqTopicConfig mqTopicConfig;

    /**
     * 发送订单自动审核消息：订单到达超时时间未支付，则系统自动取消订单
     *
     * @param orderSn 订单编号
     */
    public void send30MinNoPay(String orderSn) {
        if(StringUtils.isBlank(orderSn)){
            log.info("Order30MinNoPayDelayHandler sendOrderAutoCheck orderSn is blank");
            return;
        }
        OrderCombineDO orderCombineDO = orderCombineService.findByOrderSn(orderSn);
        if (OrderStatusEnum.WAIT_PAYMENT.getCode().equals(orderCombineDO.getOrderStatus())) {
            Order30MinNoPayEvent order30MinNoPayEvent = new Order30MinNoPayEvent(orderSn);
            this.sendDelayMsg(mqTopicConfig.getOrder30MinNoPayTopic(), mqTopicConfig.getOrder30MinNoPayTag(), MqDelayLevelEnum._30_MINUTE.getDelayLevel(), order30MinNoPayEvent);
        }
    }
}
