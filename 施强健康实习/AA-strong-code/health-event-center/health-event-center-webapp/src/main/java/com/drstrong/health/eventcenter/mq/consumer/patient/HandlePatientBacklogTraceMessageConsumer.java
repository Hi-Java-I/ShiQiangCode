package com.drstrong.health.eventcenter.mq.consumer.patient;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.PatientBacklogTraceMqMsg;
import com.drstrong.health.eventcenter.feign.patient.PatientFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @Author Zan
 * @Create 2025/11/5 15:41
 * @ClassName: HandlePatientBacklogTraceMessageConsumer
 * @Description : 处理患者待办埋点Consumer
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "patient", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${patient.handle.backlog.trace.topic}", consumerGroup = "${patient.handle.backlog.trace.group}")
public class HandlePatientBacklogTraceMessageConsumer implements RocketMQListener<PatientBacklogTraceMqMsg> {

    @Resource
    private PatientFeignClient patientFeignClient;

    @Override
    public void onMessage(PatientBacklogTraceMqMsg patientBacklogTraceMqMsg) {
        log.info("【{}】---【patient服务】---【处理患者待办埋点】---请求体：{}", patientBacklogTraceMqMsg.getMessageId(), JSON.toJSONString(patientBacklogTraceMqMsg));
        Result<Void> voidResult = patientFeignClient.handlePatientBacklogTrace(patientBacklogTraceMqMsg);
        if (Objects.isNull(voidResult) || !voidResult.isSuccess()) {
            log.error("处理患者待办埋点失败，请求的参数为：{}", JSONUtil.toJsonStr(patientBacklogTraceMqMsg));
            throw new BusinessException("处理患者待办埋点失败");
        }
        log.info("【{}】---【处理患者待办埋点】---消费成功", patientBacklogTraceMqMsg.getMessageId());
    }
}
