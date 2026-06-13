package com.drstrong.health.eventcenter.mq.consumer.finance;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.eventcenter.feign.finance.FinanceClient;
import com.drstrong.health.finance.model.request.OrgChangeRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;


/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/2/9 14:59
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "finance", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${finance.basesales.request.topic}",
        consumerGroup = "${finance.basesales.request.group}")
public class BaseSalesRequestConsumer implements RocketMQListener<OrgChangeRequest> {
    @Autowired
    private FinanceClient financeClient;

    @Override
    public void onMessage(OrgChangeRequest orgChangeRequest) {
        log.info("【finance服务】---【计算基础销售额】---businessId:{}, 请求体：{}", orgChangeRequest.getBusinessId(), CharSequenceUtil.maxLength(JSON.toJSONString(orgChangeRequest), 5000));
        financeClient.processBaseSales(orgChangeRequest);
        log.info("【计算基础销售额】---消费成功,businessId:{}", orgChangeRequest.getBusinessId());
    }
}
