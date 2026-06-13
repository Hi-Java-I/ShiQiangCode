package com.drstrong.health.eventcenter.mq.consumer.ware;

import cn.hutool.core.lang.Assert;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.eventcenter.feign.order.OrderFeignClient;
import com.drstrong.health.eventcenter.feign.ware.WareFeignClient;
import com.drstrong.health.ware.mq.model.SupplierStatusChangeEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Objects;


@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "ware", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${supplier.status.change.topic}", consumerGroup = "${supplier.status.change.tag}", consumeMode = ConsumeMode.ORDERLY)
public class SupplierStatusChangeConsumer implements RocketMQListener<SupplierStatusChangeEvent> {

    @Autowired
    private OrderFeignClient orderFeignClient;

    @Override
    public void onMessage(SupplierStatusChangeEvent message) {
        log.info("【{}】---【ware服务】---【供应商状态变更的事件】---请求体：{}", message.getMessageId(), JSON.toJSONString(message));
        Result<Void> resultVo = orderFeignClient.doSupplierStatusChange(message);
        Assert.isTrue(Objects.nonNull(resultVo) && resultVo.isSuccess(), () -> new BusinessException("供应商状态变更的事件处理失败"));
        log.info("【{}】---【供应商状态变更的事件】---消费成功", message.getMessageId());
    }
}
