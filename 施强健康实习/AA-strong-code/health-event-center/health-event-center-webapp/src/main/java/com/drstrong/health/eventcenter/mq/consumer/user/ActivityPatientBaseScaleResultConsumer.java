package com.drstrong.health.eventcenter.mq.consumer.user;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.UpdatePatientScaleResultMqMsg;
import com.drstrong.health.common.mq.UserSendGnqScaleResultMqMsg;
import com.drstrong.health.eventcenter.feign.user.UserFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 患者名称修改，更新更年期量表初始化数据 consumer
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 15:46 2025/3/18
 * @description ：患者名称修改，更新更年期量表初始化数据 consumer
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "user", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${user.consumer.patient.update.gnq.scale.result.msg.topic:topId_patient_update_gnq_result_msg}",  consumerGroup = "${user.consumer.patient.update.gnq.scale.result.msg.group:gId_patient_update_gnq_result_msg}")
public class ActivityPatientBaseScaleResultConsumer implements RocketMQListener<UpdatePatientScaleResultMqMsg> {

    @Autowired
    private UserFeignClient userFeignClient;

    @Override
    public void onMessage(UpdatePatientScaleResultMqMsg msg) {
        log.info("【{}】---【user服务】---【患者名称修改，更新更年期量表初始化数据】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        userFeignClient.updateScaleGnqResult(msg);
        log.info("【{}】---【user服务】---【患者名称修改，更新更年期量表初始化数据】---消费成功", msg.getMessageId());
    }
}
