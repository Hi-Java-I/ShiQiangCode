package com.drstrong.health.eventcenter.mq.consumer.doctor;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.GenericMessageMsg;
import com.drstrong.health.eventcenter.feign.doctor.DoctorFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @Author Zan
 * @Create 2025/3/28 17:16
 * @ClassName: ThirdPartyCallbackBacklogConsumer
 * @Description : 三方服务——通用接口——添加医生系统消息
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctor", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${third.party.callback.generic.message.topic}", consumerGroup = "${third.party.callback.generic.message.group}")
public class ThirdPartyCallbackGenericMessageConsumer implements RocketMQListener<GenericMessageMsg> {

    @Resource
    private DoctorFeignClient doctorFeignClient;

    @Override
    public void onMessage(GenericMessageMsg message) {
        log.info("【{}】---【doctor服务】---【三方服务——通用接口——添加医生系统消息】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        Result<Void> voidResult = doctorFeignClient.thirdPartyCallBackGenericMessage(message);
        if (Objects.isNull(voidResult) || !voidResult.isSuccess()) {
            log.error("【{}】---【doctor服务】---【三方服务——通用接口——添加医生系统消息】---远程接口返回失败，返回值为：{}", message.getMessageId(), JSON.toJSONString(voidResult));
            throw new BusinessException("添加医生系统消息处理失败");
        }
        log.info("【{}】---【三方服务——通用接口——添加医生系统消息】---消费成功", message.getMessageId());
    }
}