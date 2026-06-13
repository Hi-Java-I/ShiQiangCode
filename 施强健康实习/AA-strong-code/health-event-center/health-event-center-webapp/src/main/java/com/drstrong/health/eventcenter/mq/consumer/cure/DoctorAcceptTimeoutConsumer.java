package com.drstrong.health.eventcenter.mq.consumer.cure;


import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.ConsultCureMqMsg;
import com.drstrong.health.eventcenter.feign.cure.CureFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * 医生接诊超时（48小时未接诊）,关闭问诊
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/1
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "cure", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${cure.doctor.accept.timeout.topic}", consumerGroup = "${cure.doctor.accept.timeout.group}")
public class DoctorAcceptTimeoutConsumer implements RocketMQListener<ConsultCureMqMsg> {

    @Autowired
    private CureFeignClient cureFeignClient;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onMessage(ConsultCureMqMsg consultCureMqMsg) {
        log.info("【{}】---【cure服务】---【医生接诊超时（48小时未接诊）,关闭问诊】---请求体：{}", consultCureMqMsg.getMessageId(), JSON.toJSONString(consultCureMqMsg));
        cureFeignClient.doctorAcceptTimeout(consultCureMqMsg);
        log.info("【{}】---【医生接诊超时（48小时未接诊）,关闭问诊】---消费成功", consultCureMqMsg.getMessageId());
    }
}
