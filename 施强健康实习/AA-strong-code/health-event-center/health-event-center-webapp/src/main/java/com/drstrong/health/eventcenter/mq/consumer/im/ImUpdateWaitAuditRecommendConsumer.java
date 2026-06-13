package com.drstrong.health.eventcenter.mq.consumer.im;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.im.UpdateRecommendInfoMsg;
import com.drstrong.health.eventcenter.feign.im.ImFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @author liuqiuyi
 * @date 2025/8/23 14:15
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "im", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${im.update.wait.audit.recommend.topic}", consumerGroup = "${im.update.wait.audit.recommend.group}")
public class ImUpdateWaitAuditRecommendConsumer implements RocketMQListener<UpdateRecommendInfoMsg> {

    @Resource
    private ImFeignClient imFeignClient;

    @Override
    public void onMessage(UpdateRecommendInfoMsg updateRecommendInfoMsg) {
        log.info("【{}】---【im服务】---【修改处方im待审核消息中的购买状态或作废状态】---请求体：{}", updateRecommendInfoMsg.getMessageId(), JSONUtil.toJsonStr(updateRecommendInfoMsg));
        Result<Void> voidResult = imFeignClient.updateWaitAuditRecommendMsgInfo(updateRecommendInfoMsg);
        if (Objects.isNull(voidResult) || !voidResult.isSuccess()) {
            log.error("修改处方im待审核消息中的购买状态或作废状态,远程接口返回失败，返回值为:{}", JSONUtil.toJsonStr(voidResult));
            throw new BusinessException("修改处方im待审核消息中的购买状态或作废状态处理失败");
        }
        log.info("【{}】---【修改处方im待审核消息中的购买状态或作废状态】---消费成功", updateRecommendInfoMsg.getMessageId());
    }
}