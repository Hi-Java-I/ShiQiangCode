package cn.strong.letao.work.order.core.mq;

import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.config.MqProperties;
import cn.strong.letao.work.order.core.remote.HealthDoctorAssistantClient;
import cn.strong.letao.work.order.model.request.health.AllocateOneWorkOrderRequest;
import cn.strong.letao.work.order.model.request.health.EvaluationPushRequest;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 自动完成工单通知
 *
 * @author Mars
 * @date 2024/6/25 14:49
 */
@Component
@RocketMQMessageListener(topic = "${letao.work.common.topic:letao_workorder_common_topic}",
        selectorExpression = MqProperties.WORK_ORDER_PENDING_AUTOCOMPLETE_TAG,
        consumerGroup = "${health.work.order.pending.autocomplete.notice.consumer.group:health_work_order_pending_autocomplete_notice_consumer_group}")
@Slf4j
public class HealthWorkOrderPendingAutoCompleteNotice implements RocketMQListener<AllocateOneWorkOrderRequest> {
    @Resource
    HealthDoctorAssistantClient healthDoctorAssistantClient;

    @Override
    public void onMessage(AllocateOneWorkOrderRequest request) {
        JSONObject response = healthDoctorAssistantClient.allocateOneWorkOrder(request);
        log.info("allocateOneWorkOrder request:{}, response:{}", JsonUtils.toJSONString(request), response);
    }
}
