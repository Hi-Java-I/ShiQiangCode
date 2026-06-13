package com.naiterui.ehp.bs.patient.service.notice.impl;

import com.drstrong.health.common.enums.PatientNoticeRecordTypeEnum;
import com.drstrong.health.common.mq.PatientNoticeRecordMqMsg;
import com.naiterui.ehp.bs.patient.domain.PatientNoticeRecord;
import com.naiterui.ehp.bs.patient.service.notice.PatientNoticeRecordHandle;
import com.naiterui.ehp.bs.patient.service.notice.NoticeRecordGenerateStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

@Component
@Slf4j
public class DoctorTeamNoneAcceptNoticeStrategy implements NoticeRecordGenerateStrategy {

    @Resource
    private PatientNoticeRecordHandle patientNoticeRecordHandle;

    @Override
    public Integer supportType() {
        return PatientNoticeRecordTypeEnum.DOCTOR_TEAM_NONE_ACCEPT.getValue();
    }

    @Override
    public void generate(PatientNoticeRecordMqMsg msg) {
        // 1. 校验消息有效性
        if (patientNoticeRecordHandle.checkCommonMsg(msg)) {
            log.error("处理生成患者通知-医生团队无人接诊 参数异常 msg={}", msg);
            return;
        }

        // 2. 校验重复
        Integer count = patientNoticeRecordHandle.countRepeat(msg);
        if (count == null || count > 0) {
            log.error("处理生成患者通知-医生团队无人接诊 重复消息数={}, msg={}", count, msg);
            return;
        }

        // 3. 查询业务数据 医生绑定的患者ucUserId
        List<Long> ucUserIds = msg.getOwnerUcUserIds();

        // 4. 构建患者通知记录
        List<PatientNoticeRecord> records = patientNoticeRecordHandle.buildPatientNoticeRecord(ucUserIds, msg);

        // 5. 保存数据
        patientNoticeRecordHandle.batchSave(records);
        log.info("处理生成患者通知-医生团队无人接诊-完成 生成数量{}, msg={}", records.size(), msg);
    }

}