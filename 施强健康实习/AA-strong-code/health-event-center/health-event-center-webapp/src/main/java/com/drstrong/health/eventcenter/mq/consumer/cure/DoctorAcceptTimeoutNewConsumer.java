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
 * 适配蓝绿发布，超时未接诊mq使用新的topic
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/30
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "cure", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${cure.doctor.accept.timeout.new.topic}", consumerGroup = "${cure.doctor.accept.timeout.new.group}")
public class DoctorAcceptTimeoutNewConsumer implements RocketMQListener<ConsultCureMqMsg> {

    @Autowired
    private CureFeignClient cureFeignClient;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void onMessage(ConsultCureMqMsg consultCureMqMsg) {
        log.info("【{}】---【cure服务】---【医生接诊超时（48小时未接诊）,关闭问诊new】---请求体：{}", consultCureMqMsg.getMessageId(), JSON.toJSONString(consultCureMqMsg));
        cureFeignClient.doctorAcceptTimeoutNew(consultCureMqMsg);
        log.info("【{}】---【医生接诊超时（48小时未接诊）,关闭问诊new】---消费成功", consultCureMqMsg.getMessageId());
    }
}
