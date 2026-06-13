package com.naiterui.ehp.bs.doctor.utils;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.log.model.constant.NoticePushConstant;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bs.doctor.config.NoticePushConfig;
import com.naiterui.ehp.bs.doctor.domain.AuditRecordLogs;
import com.naiterui.ehp.bs.doctor.handler.MqMessageHandler;
import com.naiterui.ehp.bs.doctor.mapper.AuditRecordLogsMapper;
import com.naiterui.ehp.bs.doctor.mapper.BsUserDoctorMapper;
import com.naiterui.ehp.bs.doctor.vo.record.NoticePush;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/1/9
 */
@Component
public class AuditLogUtil {

    @Resource
    private BsUserDoctorMapper bsUserDoctorMapper;

    @Autowired
    private MqMessageHandler mqMessageHandler;

    @Resource
    private NoticePushConfig noticePushConfig;

    @Autowired
    private AuditRecordLogsMapper auditRecordLogsMapper;


    public void sendAuditLog(AuditRecordLogs auditRecordLogs,Doctor doctor){
        //操作留痕
        auditRecordLogsMapper.insert(auditRecordLogs);
        //已读未读
        sendNoticePush(doctor, auditRecordLogs.getId().toString());
    }

    private void sendNoticePush(Doctor doctor, String businessId) {
        //未读
        Long ucAssistantId = bsUserDoctorMapper.getUcAssistantIdByDoctorId(doctor.getId());
        NoticePush noticePush = new NoticePush();
        noticePush.setSendUcUserId(doctor.getUcUserId());
        noticePush.setSendUcUserType(AccountTypeEnum.DOCTOR.getValue());
        noticePush.setUcUserId(ucAssistantId);
        noticePush.setAccountType(AccountTypeEnum.ASSISTANT.getValue());
        noticePush.setSource(NoticePushConstant.SOURCE_DOCTOR_RECORD);
        noticePush.setBusinessId(businessId);
        noticePush.setIsRead(YesNoEnum.NO.getValue());
        noticePush.setCreatedBy(doctor.getId());
        noticePush.setCreatedAt(new Date());
        noticePush.setChangeBy(doctor.getId());
        noticePush.setChangeAt(new Date());
        noticePush.setDeleteFlag(YesNoEnum.NO.getValue());
        String content = JSONUtil.toJsonStr(noticePush);

        BaseMessage baseMessage = new BaseMessage();
        baseMessage.setContent(content);
        mqMessageHandler.sendMsg(noticePushConfig.getNoticePushTopic(), noticePushConfig.getNoticePushTag(), baseMessage);
    }



}
