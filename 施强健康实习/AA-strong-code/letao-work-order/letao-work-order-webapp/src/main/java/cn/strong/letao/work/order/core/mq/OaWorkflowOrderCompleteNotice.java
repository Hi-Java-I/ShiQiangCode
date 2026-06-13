package cn.strong.letao.work.order.core.mq;

import cn.strong.letao.work.order.config.MqProperties;
import cn.strong.letao.work.order.constants.DelayLevelEnum;
import cn.strong.letao.work.order.core.mq.dto.OaWorkflowOrderCompleteDto;
import cn.strong.letao.work.order.facade.oaworkflow.OaWorkflowFacade;
import cn.strong.letao.work.order.facade.oaworkflow.common.util.OaWorkflowUtil;
import cn.strong.letao.work.order.facade.oaworkflow.model.OaWorkflowCompleteProcessContext;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * OA 工单结束通知
 *
 * @author jiayx
 * @email jiakme@163.com
 * @since 2023/2/14 下午2:39
 */
@Component
@RocketMQMessageListener(topic = "${letao.work.common.topic:letao_workorder_common_topic}",
        selectorExpression = MqProperties.WORK_ORDER_COMPLETE_OA_TAG,
        consumerGroup = "${letao.work.order.complete.oa.notice.consumer.group:letao_work_order_complete_oa_notice_consumer_group}")
@Slf4j
public class OaWorkflowOrderCompleteNotice implements RocketMQListener<OaWorkflowOrderCompleteDto> {

    @Resource
    private OaWorkflowFacade oaWorkflowFacade;
    @Resource
    private RocketMQTemplate rocketMQTemplate;

    private void sendRetryNotice(OaWorkflowOrderCompleteDto message) {
        message.updateRetryInfo();
        if (message.stopRetry()) {
            log.error("OA工单结束: 重试多次依旧失败, message={}", JSON.toJSONString(message));
            return;
        }
        log.info("OA工单结束: 当前消费失败等待延迟消费, message={}", JSON.toJSONString(message));
        rocketMQTemplate.syncSend(OaWorkflowUtil.MQ_DESTINATION
                , MessageBuilder.withPayload(message).build()
                , 3000
                , DelayLevelEnum.getByRetryNum(message.getRetryNum()).getLevel()
        );
    }

    @Override
    public void onMessage(OaWorkflowOrderCompleteDto message) {
        if (message == null) {
            log.error("OA工单结束: 消息为空");
            return;
        }
        log.info("OA工单结束: message={}", JSON.toJSONString(message));
        try {
            OaWorkflowCompleteProcessContext context = new OaWorkflowCompleteProcessContext()
                    .setApproval(message.isApproval())
                    .setExtraParams(message.getExtraParams());
            context
                    .setWorkflowCode(message.getWorkflowCode())
                    .setOaWorkflowId(message.getOaWorkflowId());
            if (oaWorkflowFacade.complete(context)) {
                return;
            }
        } catch (Throwable throwable) {
            log.error("OA工单结束消息处理失败: message={}", JSON.toJSONString(message), throwable);
        }
        // 处理失败重发延迟消息
        sendRetryNotice(message);
    }
}
