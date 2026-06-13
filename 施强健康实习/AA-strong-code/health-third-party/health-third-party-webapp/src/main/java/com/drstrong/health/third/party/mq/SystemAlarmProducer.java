package com.drstrong.health.third.party.mq;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.third.party.enums.ThirdPartyEnum;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/18 16:17
 */
@Component
public class SystemAlarmProducer {
    @Value("${rocketmq.alarm.topic}")
    private String alarmTopic;
    @Value("${rocketmq.alarm.tag}")
    private String alarmTag;

    @Resource
    private RocketMQTemplate rocketMQTemplate;

    public void sendSystemAlarm(Integer thirdParty, String url, String param, String message) {
        sendSystemAlarm(thirdParty, url, param, message, 3);
    }

    public void sendSystemAlarm(Integer thirdParty, String url, String param, String message, Integer retryTimes) {
        BaseMessage baseMessage = new BaseMessage();
        baseMessage.setContent(buildMessage(thirdParty, url, param,  message, retryTimes));
        rocketMQTemplate.convertAndSend(alarmTopic + ":" + alarmTag, baseMessage);
    }

    private String buildMessage(Integer thirdParty, String url, String param, String message, Integer retryTimes) {
        // 服务名*任务名称*时间*异常信息*重试次数
        return String.format("%s*访问%s异常,URL:%s, Param:%s*%s*%s*%s", ServiceNameConstants.HEALTH_THIRD_PARTY,
                ThirdPartyEnum.getDescriptionByValue(thirdParty),
                url,
                CharSequenceUtil.maxLength(param, 200),
                DateUtil.now(),
                message,
                retryTimes);
    }
}
