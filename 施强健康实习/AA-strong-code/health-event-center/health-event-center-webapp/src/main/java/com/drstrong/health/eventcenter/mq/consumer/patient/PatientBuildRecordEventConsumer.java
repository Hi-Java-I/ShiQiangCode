package com.drstrong.health.eventcenter.mq.consumer.patient;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.FillHealthInfoMqMsg;
import com.drstrong.health.common.mq.WeChatMqMsg;
import com.drstrong.health.eventcenter.feign.patient.PatientFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 患者注册建档工单
 *
 * @author zzw
 * @since 2022/12/27
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "patient", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.assistant.work.order.topic}", selectorExpression = "${patient.rocketmq.tag.tagId_fill_health_info_work_order}", consumerGroup = "${patient.create_fill_health_info.group}")
public class PatientBuildRecordEventConsumer implements RocketMQListener<FillHealthInfoMqMsg> {

    @Autowired
    private PatientFeignClient patientFeignClient;

    @Override
    public void onMessage(FillHealthInfoMqMsg fillHealthInfoMqMsg) {
        log.info("【{}】---【patient服务】---【患者第二天18点建档校验生成BD工单消息回调】---请求体：{}", fillHealthInfoMqMsg.getMessageId(), JSON.toJSONString(fillHealthInfoMqMsg));
        patientFeignClient.healthInfoBDWorkOrderCheck(fillHealthInfoMqMsg);
        log.info("【{}】---【患者第二天18点建档校验生成BD工单消息回调】---消费成功", fillHealthInfoMqMsg.getMessageId());
    }
}
