package com.naiterui.ehp.bs.cms.modules.sys.utils;

import com.drstrong.health.common.mq.BaseMessage;
import com.naiterui.ehp.bs.cms.modules.handle.MqMessageHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 处理短信mq
 *
 * @author lx
 * @date 2021/12/30 15:28
 */
@Slf4j
@Component
public class SmsUtil {

    @Value("${rocketmq.message.sms.topic}")
    public String messageSmsTopic;

    @Value("${rocketmq.message.sms.tag}")
    public String messageSmsTag;

    @Value("${rocketmq.message.sms.verify.templateId:10019}")
    public String messageSmsVerifyTemplateId;

    @Autowired
    MqMessageHandler mqMessageHandler;

    /**
     * 发送短信
     */
    public void sendMobileSms(String mobile, String code) {
        log.info("");
        mqMessageHandler.sendMsg(messageSmsTopic, messageSmsTag, getSmsBaseMqMsgInstance(mobile, messageSmsVerifyTemplateId, code));
    }

    /**
     * 获取mq消息实体
     */
    public BaseMessage getSmsBaseMqMsgInstance(String mobile, String templateId, String code) {
        BaseMessage baseMessage = new BaseMessage();
        String content = String.format("%s:%s:%s", mobile, templateId, code);
        baseMessage.setContent(content);
        return baseMessage;
    }
}
