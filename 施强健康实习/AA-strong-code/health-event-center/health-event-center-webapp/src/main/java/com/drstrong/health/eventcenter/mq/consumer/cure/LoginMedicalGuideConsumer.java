package com.drstrong.health.eventcenter.mq.consumer.cure;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.ConsultNotifyPayMsg;
import com.drstrong.health.common.mq.LoginMedicalGuideMqMsg;
import com.drstrong.health.eventcenter.feign.cure.CureFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 用户登录创建导诊群
 *
 * @author zkp
 * @date 2022/11/29
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "rocketMq", name = "cure", havingValue = "true", matchIfMissing = true)
@RocketMQMessageListener(topic = "${cure.login.medical.guide.topic}", consumerGroup = "${cure.login.medical.guide.group}")
public class LoginMedicalGuideConsumer implements RocketMQListener<LoginMedicalGuideMqMsg> {

    @Autowired
    private CureFeignClient cureFeignClient;

    @Override
    public void onMessage(LoginMedicalGuideMqMsg msg) {
        log.info("【{}】---【cure服务】---【用户登录创建导诊群】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        cureFeignClient.loginMedicalGuide(msg);
        log.info("【{}】---【用户登录创建导诊群】---消费成功", msg.getMessageId());
    }
}
