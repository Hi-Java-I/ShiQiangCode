package com.drstrong.health.eventcenter.mq.consumer.patient;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.patient.UpdatePatientBaseInfoMqMsg;
import com.drstrong.health.eventcenter.feign.patient.PatientFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 更新患者的基础信息
 *
 * @author liuqiuyi
 * @date 2025/8/18 14:59
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "patient", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${recommend.update.patient.base.info.topic}", consumerGroup = "${recommend.update.patient.base.info.group}")
public class UpdatePatientBaseInfoConsumer implements RocketMQListener<UpdatePatientBaseInfoMqMsg> {

    @Autowired
    private PatientFeignClient patientFeignClient;

    @Override
    public void onMessage(UpdatePatientBaseInfoMqMsg updatePatientBaseInfoMqMsg) {
        log.info("【{}】---【patient服务】---【更新患者基础信息】---请求体：{}", updatePatientBaseInfoMqMsg.getMessageId(), JSON.toJSONString(updatePatientBaseInfoMqMsg));
        Result<Void> voidResult = patientFeignClient.updateBaseInfo(updatePatientBaseInfoMqMsg);
        if (Objects.isNull(voidResult) || !voidResult.isSuccess()) {
            log.error("更新患者基础信息失败，请求的参数为：{}", JSONUtil.toJsonStr(updatePatientBaseInfoMqMsg));
            throw new BusinessException("更新患者基础信息失败");
        }
        log.info("【{}】---【更新患者基础信息】---消费成功", updatePatientBaseInfoMqMsg.getMessageId());
    }
}
