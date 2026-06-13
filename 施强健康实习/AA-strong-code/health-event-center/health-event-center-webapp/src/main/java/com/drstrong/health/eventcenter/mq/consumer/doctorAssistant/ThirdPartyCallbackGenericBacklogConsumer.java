package com.drstrong.health.eventcenter.mq.consumer.doctorAssistant;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.BacklogMqMsg;
import com.drstrong.health.eventcenter.feign.doctorAssistant.DoctorAssistantFeignClient;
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
 * @Description : 三方服务——通用接口——添加/完成/失效医生待办
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "doctorAssistant", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${third.party.callback.generic.backlog.topic}", consumerGroup = "${third.party.callback.generic.backlog.group}")
public class ThirdPartyCallbackGenericBacklogConsumer implements RocketMQListener<BacklogMqMsg> {

    @Resource
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    @Override
    public void onMessage(BacklogMqMsg message) {
        log.info("【{}】---【doctor-assistant服务】---【三方服务——通用接口——添加/完成/失效医生待办】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        Result<Void> voidResult = doctorAssistantFeignClient.thirdPartyCallBackGenericBacklog(message);
        if (Objects.isNull(voidResult) || !voidResult.isSuccess()) {
            log.error("【{}】---【doctor-assistant服务】---【三方服务——通用接口——添加/完成/失效医生待办】---远程接口返回失败，返回值为：{}", message.getMessageId(), JSON.toJSONString(voidResult));
            throw new BusinessException("待办处理失败");
        }
        log.info("【{}】---【三方服务——通用接口——添加/完成/失效医生待办】---消费成功", message.getMessageId());
    }
}