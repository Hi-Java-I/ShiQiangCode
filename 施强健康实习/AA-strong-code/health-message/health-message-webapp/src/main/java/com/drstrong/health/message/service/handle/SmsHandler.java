package com.drstrong.health.message.service.handle;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.common.vo.sms.MessageResponseVO;
import com.drstrong.health.message.model.sms.request.SendSmsRequest;
import com.drstrong.health.message.model.sms.response.SendSmsResponse;
import com.drstrong.health.message.model.sms.response.SmsResult;
import com.drstrong.health.message.mq.constant.MessageMqConstant;
import com.drstrong.health.message.properties.SmsDelayProperties;
import com.drstrong.health.message.service.sms.template.SmsMessageServiceFactory;
import com.drstrong.health.message.util.SmsUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Slf4j
@Service
public class SmsHandler {

    @Autowired
    private SmsUtil smsUtil;

    @Resource
    private SmsDelayProperties smsDelayProperties;

    @Autowired
    private MqMessageHandler mqMessageHandler;

    @Value("${rocketmq.sms.delay.topic}")
    private String smsDelayTopic;

    /**
     * 实时短信发送
     *
     * @param content
     */
    public void realTimeSMSSending(String content) {
        log.info("短信消息——消费者消费 content:{}", content);
        //手机号:模板Id:参数
        String[] arr = content.split(StrUtil.COLON);
        String mobile = arr[0];
        String templateId = arr[1];
        String[] data = content.split(StrUtil.COLON, 3)[2].split(StrUtil.COLON);
        //部分短信模板参数处理
        try {
            if (SmsMessageServiceFactory.getByTemplateId(templateId) != null){
                data = SmsMessageServiceFactory.getByTemplateId(templateId).templateParameterHandling(data);
            }
        } catch (Exception e) {
            log.error("处理短信模版参数失败，e:", e);
            return;
        }
        // 调用远程接口，发送短信
        try {
            smsUtil.sendSms(mobile, templateId, data);
        } catch (Exception e) {
            log.error("发送短信失败，电话为phoneNum=" + mobile);
        }
    }

    /**
     * 延迟短信发送
     *
     * @param content
     */
    public void delaySMSDelivery(String content) {
        LocalDateTime now = LocalDateTime.now();
        //设置免打扰开始以及截止之间
        Integer star = smsDelayProperties.getUndisturbedStar();
        Integer end = smsDelayProperties.getUndisturbedEnd();
        LocalDateTime starTime = LocalDateTime.of(LocalDate.now(), LocalTime.of(star, 0));
        LocalDateTime endTime = LocalDateTime.of(LocalDate.now(), LocalTime.of(end, 0));
        if (star > end && now.getHour() > end) {
            endTime = endTime.plusDays(1);
        } else if (star > end) {
            starTime = starTime.minusDays(1);
        }
        //判断是否在免打扰时间段
        if (isDisturb(now, starTime, endTime)) {
            //获取时间差(秒)
            long seconds = Duration.between(now, endTime).getSeconds();
            //发送mq延时消息
            BaseMessage baseMessage = new BaseMessage();
            baseMessage.setContent(content);
            mqMessageHandler.sendSelfDefineDelayMsg(smsDelayTopic, MessageMqConstant.MESSAGE_SMS_TOPIC_TAG, seconds, baseMessage);
        } else {
            this.realTimeSMSSending(content);
        }
    }

    /**
     * 同步发送短信
     * @param request
     */
    public Result<SendSmsResponse> syncSmsSend(SendSmsRequest request) {
        MessageResponseVO messageResponseVO = smsUtil.sendSms(request);
        SendSmsResponse sendSmsResponse = BeanUtil.copyProperties(messageResponseVO, SendSmsResponse.class);
        return Result.success(sendSmsResponse);
    }


    private Boolean isDisturb(LocalDateTime now, LocalDateTime starTime, LocalDateTime endTime) {
        return starTime.isBefore(now) && endTime.isAfter(now);
    }
}

