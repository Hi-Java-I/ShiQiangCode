package com.drstrong.health.eventcenter.mq.consumer.doctor;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.constant.MqConstant;
import com.drstrong.health.common.mq.ExpiredExitGroupMqMsg;
import com.drstrong.health.eventcenter.feign.doctor.DoctorFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 临观活动到期退出组
 *
 * @author gujiadi@cnstrong.cn
 * @since 2023/3/30
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctor", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${doctor.activity.expired.exitGroup.topic}", selectorExpression = MqConstant.TAGID_EXPIRED_EXIT_GROUP,
        consumerGroup = "${doctor.activity.expired.exitGroup.group}")
public class ExpiredExitGroupConsumer implements RocketMQListener<ExpiredExitGroupMqMsg> {

    @Autowired
    private DoctorFeignClient doctorFeignClient;

    @Override
    public void onMessage(ExpiredExitGroupMqMsg expiredExitGroupMqMsg) {
        log.info("【{}】---【doctor服务】---【活动到期处理退出临观组】---请求体：{}", expiredExitGroupMqMsg.getMessageId(), JSON.toJSONString(expiredExitGroupMqMsg));
        doctorFeignClient.expiredExitGroup(expiredExitGroupMqMsg);
        log.info("【{}】---【活动到期处理退出临观组】---消费成功", expiredExitGroupMqMsg.getMessageId());
    }
}
