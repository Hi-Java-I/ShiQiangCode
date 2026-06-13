package cn.strong.letao.work.order.core.mq;

import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.config.MqProperties;
import cn.strong.letao.work.order.core.mq.dto.HealthWorkOrderCreateDto;
import cn.strong.letao.work.order.core.remote.HealthAssistantClient;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 通知施强健康--销售工单创建成功
 */
@Component
@RocketMQMessageListener(topic = "${letao.work.common.topic:letao_workorder_common_topic}",
        selectorExpression = MqProperties.WORK_ORDER_CREATE_SALE_TAG,
        consumerGroup = "${health.work.order.create.notice.consumer.group:health_work_order_create_notice_consumer_group}")
@Slf4j
public class HealthWorkOrderCreateNotice implements RocketMQListener<HealthWorkOrderCreateDto> {
    @Resource
    HealthAssistantClient healthAssistantClient;

    @Override
    public void onMessage(HealthWorkOrderCreateDto dto) {
        if (dto == null || CollectionUtils.isEmpty(dto.getErpSnList())) {
            return;
        }
        //调用健康接口处理
        JSONObject resp = healthAssistantClient.sendCreateWorkOrder(dto.getErpSnList());
        log.info("工单创建通知施强健康成功, dto={}, resp={}", dto, resp);
    }
}
