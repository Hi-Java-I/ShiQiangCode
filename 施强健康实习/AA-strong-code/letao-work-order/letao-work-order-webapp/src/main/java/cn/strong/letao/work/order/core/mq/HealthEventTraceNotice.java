package cn.strong.letao.work.order.core.mq;

import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.config.MqProperties;
import cn.strong.letao.work.order.utils.ConvertUtils;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordAddRequest;
import com.drstrong.health.eventtrace.remote.api.BusinessEventRecordRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * 埋点异步执行
 *
 * @Author: zsy
 * @Date: 2024/8/21 9:08
 */
@Component
@RocketMQMessageListener(topic = "${letao.work.common.topic:letao_workorder_common_topic}",
        selectorExpression = MqProperties.WORK_ORDER_EVENT_TRACE_TAG,
        consumerGroup = "${health.work.order.event.trace.consumer.group:health_work_order_event_trace_consumer_group}")
@Slf4j
public class HealthEventTraceNotice implements RocketMQListener<List<BusinessEventRecordAddRequest>> {

    @Resource
    private BusinessEventRecordRemoteApi businessEventRecordRemoteApi;

    @Override
    public void onMessage(List<BusinessEventRecordAddRequest> requests) {
        if (CollectionUtils.isEmpty(requests)) {
            return;
        }
        log.info("eventTrace request:{}", JsonUtils.toJSONString(requests));
        //调用埋点服务接口
        Result<Boolean> response = businessEventRecordRemoteApi.preBatchSaveBusinessEventRecord(requests);
        log.info("eventTrace response:{}", response);
    }

}
