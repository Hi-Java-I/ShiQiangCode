package com.drstrong.health.eventcenter.mq.consumer.order;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.eventcenter.feign.order.OrderFeignClient;
import com.drstrong.health.postsale.mq.model.DealPostSaleItemPolicyMqEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author huangpeng
 * @description 更新售后明细政策信息
 * @since 2024/9/4
 */
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "postsale", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${order.deal.postSale.item.policy.topic}", consumerGroup = "${order.deal.postSale.item.policy.group}", consumeMode = ConsumeMode.ORDERLY)
@Slf4j
public class DealPostSaleItemPolicyConsumer implements RocketMQListener<DealPostSaleItemPolicyMqEvent> {

    @Resource
    private OrderFeignClient orderFeignClient;

    @Override
    public void onMessage(DealPostSaleItemPolicyMqEvent message) {
        log.info("【{}】---【postsale服务】---【更新售后明细政策信息】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        Result<Void> result = orderFeignClient.dealPostSaleItemPolicy(message);
        if (!result.isSuccess()) {
            log.error("【{}】---【postsale服务】---【更新售后明细政策信息】---消费失败：{}, result={}", message.getMessageId(), JSON.toJSONString(message), result);
            throw new BusinessException(result.getMsg());
        }
        log.info("【{}】---【postsale服务】---【更新售后明细政策信息】---消费成功：{}, result={}", message.getMessageId(), JSON.toJSONString(message), result);
    }
}
