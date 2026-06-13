package com.drstrong.health.order.mq;

import com.drstrong.health.common.mq.OrderSignForMqMsg;
import com.drstrong.health.order.config.MqTopicConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class OrderSignForPushMsgHandler extends BaseMqMessageHandler {

    @Resource
    private MqTopicConfig mqTopicConfig;

    public void sendOrderSignForPushMsg(String orderSn, List<Long> recommendIdList, Integer recommendType) {
        OrderSignForMqMsg msg = new OrderSignForMqMsg();
        msg.setOrderSn(orderSn);
        msg.setRecomIdList(recommendIdList);
        msg.setSignForDate(new Date());
        msg.setPrescriptionType(recommendType);
        log.info("订单签收，判断是否发送系统话术mq:{}", msg);
        this.sendMsg(mqTopicConfig.getSignForCheckPushMsgTopic(), null, msg);
    }

}
