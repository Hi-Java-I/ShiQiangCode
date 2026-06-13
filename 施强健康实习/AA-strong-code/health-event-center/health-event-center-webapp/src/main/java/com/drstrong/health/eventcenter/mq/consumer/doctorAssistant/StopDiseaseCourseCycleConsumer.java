package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.assistant.cycle.msg.StopDiseaseCourseCycleMqMsg;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 关闭医患全病程周期的 MQ 消费者
 *
 * @author liuqiuyi
 * @date 2024/11/15 11:21
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${stop.disease.course.cycle.topic}", consumerGroup = "${stop.disease.course.cycle.group}")
public class StopDiseaseCourseCycleConsumer implements RocketMQListener<StopDiseaseCourseCycleMqMsg> {

    @Resource
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(StopDiseaseCourseCycleMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【关闭医患全病程周期】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        Result<Void> voidResult = doctorAssistantFeignClient.stopDiseaseCourseCycle(message);
        if (Objects.isNull(voidResult) || !voidResult.isSuccess()) {
            throw new BusinessException("关闭医患全病程周期失败");
        }
        log.info("【{}】---【关闭医患全病程周期】---消费成功", message.getMessageId());
    }
}
