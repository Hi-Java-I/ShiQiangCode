package com.naiterui.ehp.bs.doctor.service.impl;

import com.drstrong.health.common.mq.AuditReadMsg;
import com.naiterui.ehp.bs.doctor.constants.DoctorConstants;
import com.naiterui.ehp.bs.doctor.handler.DelayMqMessageHandler;
import com.naiterui.ehp.bs.doctor.service.IAuditMsgService;
import io.swagger.models.auth.In;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * @author Gao Linhua
 * @since 2024/7/15
 */
@Slf4j
@Service
public class AuditMsgServiceImpl implements IAuditMsgService {
    @Resource
    private DelayMqMessageHandler delayMqMessageHandler;
    //health-doctor-mq   topic_privatechat_auditRead_delay
    @Value("${bs.doctor.rocketmq.topic.doctor_audit_read_topic}")
    private String topic;
    //health-doctor-mq   tag_privatechat_auditRead_delay
    @Value("${bs.doctor.rocketmq.topic.doctor_audit_read_tag}")
    private String tag;

    @Value("${doctor.audit_firstMsg.delay_day}")
    private Integer firstDay;
    @Value("${doctor.audit_firstMsg.delay_hour}")
    private Integer firstHour;
    @Value("${doctor.audit_firstMsg.delay_minute}")
    private Integer firstMinute;
    @Value("${doctor.audit_secondMsg.delay_day}")
    private Integer secondDay;
    @Value("${doctor.audit_secondMsg.delay_hour}")
    private Integer secondHour;
    @Value("${doctor.audit_secondMsg.delay_minute}")
    private Integer secondMinute;
    /**
     * 医生审核通过后发送IM话术并推送MQ
     * @param usUserId
     * @param doctorName
     */
    @Override
    public void sendAuditMsg(String msgId,String groupId,String doctorName,Long usUserId,Long doctorId) {
        Assert.notNull(msgId,"IM消息ID不能为空");
        Assert.notNull(doctorName,"医生姓名不能为空");
        Assert.notNull(usUserId,"医生ucUserID不能为空");
        Assert.notNull(groupId,"群组不能为空");
        Assert.notNull(doctorId,"医生doctorID不能为空");
        //推送MQ
        AuditReadMsg auditReadMsg=new AuditReadMsg();
        auditReadMsg.setMsgId(msgId);
        auditReadMsg.setUcUserId(usUserId);
        auditReadMsg.setGroupId(groupId);
        //消息已读：根据消息记录的医生ucUserId和身份过滤 （1 医生，0患者，6医助）
        auditReadMsg.setIdentityType(1);
        auditReadMsg.setDoctorId(doctorId);
        auditReadMsg.setImSendUnread(String.format(DoctorConstants.DOCTOR_DA_GROUP_AGAIN_AUDITMSG,doctorName));
        auditReadMsg.setType(1);
        auditReadMsg.setDoctorName(doctorName);

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime tomorrowAtTime = LocalDateTime.of(now.toLocalDate().plusDays(firstDay),
                java.time.LocalTime.of(firstHour, firstMinute));
        long time = Duration.between(now, tomorrowAtTime).getSeconds();
        LocalDateTime dayAfterTomorrowAtTime = LocalDateTime.of(now.toLocalDate().plusDays(secondDay),
                java.time.LocalTime.of(secondHour, secondMinute));
        long duration2 = Duration.between(tomorrowAtTime, dayAfterTomorrowAtTime).getSeconds();
        auditReadMsg.setImSendUnreadTime(duration2);
        delayMqMessageHandler.sendSelfDefineDelayMsg(topic,tag,time,auditReadMsg);

    }

}
