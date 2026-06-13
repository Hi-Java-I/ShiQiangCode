package cn.strong.letao.work.order.core.mq;

import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.order.config.MqProperties;
import cn.strong.letao.work.order.core.remote.HealthDoctorAssistantClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Set;

/**
 * 通知施强健康--健管工单分配完成
 */
@Component
@RocketMQMessageListener(topic = "${letao.work.common.topic:letao_workorder_common_topic}",
        selectorExpression = MqProperties.WORK_ORDER_ALLOCATE_TAG,
        consumerGroup = "${health.work.order.allocate.notice.consumer.group:health_work_order_allocate_notice_consumer_group}")
@Slf4j
public class HealthWorkOrderAllocateNotice implements RocketMQListener<Set<String>> {

    @Resource
    HealthDoctorAssistantClient healthDoctorAssistantClient;

    @Override
    public void onMessage(Set<String> erpSnSet) {
        if(CollectionUtils.isEmpty(erpSnSet)){
            return;
        }
        //调用施强健康接口
        healthDoctorAssistantClient.sendAllocateWorkOrder(new ArrayList<>(erpSnSet));
    }
}
