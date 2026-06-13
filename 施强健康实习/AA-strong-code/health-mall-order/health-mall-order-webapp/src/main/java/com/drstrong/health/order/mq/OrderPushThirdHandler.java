package com.drstrong.health.order.mq;

import com.drstrong.health.order.config.MqTopicConfig;
import com.drstrong.health.order.constants.constant.OrderConstant;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.mq.model.event.ThirdStoreOrderEvent;
import com.drstrong.health.order.service.IOrderService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * @ClassName: OrderPushThirdHandler
 * @Author:fant
 * @Description: 订单推送三方系统生产者
 * @Date:Create in 15:23 2021/12/22
 * @version: v1.0
 */
@Slf4j
@Service
public class OrderPushThirdHandler extends BaseMqMessageHandler {
    @Resource
    private MqTopicConfig mqTopicConfig;

    @Resource
    private IOrderService orderService;

    /**
     * 推送订单到三方商店（发送mq，真正推送三方商店由库存服务去实现）
     *
     * @param orderDO 父订单DO
     */
    public void pushOrderToThirdStore(OrderDO orderDO, List<String> orderSns) {
        // 修改子订单的状态为 WAIT_DELIVER_SUB_PUSHING_THIRD(24,"待发货：推送三方系统中")
        if (CollectionUtils.isEmpty(orderSns) || Objects.isNull(orderDO)) {
            log.info("推送订单到三方商店参数为空!");
            return;
        }
        orderService.pushing(orderDO.getOrderSn(), null);
        orderSns.removeIf(s -> Objects.equals(orderDO.getOrderSn(), s) && OrderConstant.PARENT_ORDER.equals(orderDO.getParentOrderSn()));
        this.sendMsg(mqTopicConfig.getOrderPushThirdTopic(), mqTopicConfig.getOrderPushThirdTag(), new ThirdStoreOrderEvent(orderDO.getOrderSn(), orderSns));
    }
}
