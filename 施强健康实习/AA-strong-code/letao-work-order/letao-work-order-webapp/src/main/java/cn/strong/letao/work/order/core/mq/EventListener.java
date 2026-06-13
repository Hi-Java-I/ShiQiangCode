package cn.strong.letao.work.order.core.mq;

import cn.strong.letao.work.order.config.MqProperties;
import cn.strong.letao.work.order.service.WorkOrderService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@RocketMQMessageListener(topic = "${letao.work.common.topic:letao_workorder_common_topic}",
        selectorExpression = MqProperties.EVENT_TAG,
        consumerGroup = "${workorder.event.consumer.group:workorder_event_consumer_group}")
@Slf4j
public class EventListener implements RocketMQListener<JSONObject> {
    @Resource
    private WorkOrderService workOrderService;

    @Override
    public void onMessage(JSONObject jsonObject) {
        workOrderService.eventHandler(jsonObject);
    }
}
