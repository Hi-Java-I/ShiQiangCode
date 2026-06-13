package com.naiterui.ehp.bs.patient.service.notice.impl;

import cn.hutool.core.collection.CollectionUtil;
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
public class DoctorOutpatientNoticeStrategy implements NoticeRecordGenerateStrategy {

    @Resource
    private PatientNoticeRecordHandle patientNoticeRecordHandle;

    @Override
    public Integer supportType() {
        return PatientNoticeRecordTypeEnum.DOCTOR_OUTPATIENT.getValue();
    }

    /**
     * 医生更新门诊排班：doctor.consultation_time + dr_outpatient_info
     *
     * @param msg
     */
    @Override
    public void generate(PatientNoticeRecordMqMsg msg) {
        // 1. 校验消息有效性
        if (patientNoticeRecordHandle.checkCommonMsg(msg)) {
            log.error("处理生成患者通知-医生更新门诊排班 参数异常 msg={}", msg);
            return;
        }

        // 2. 校验重复
        Integer count = patientNoticeRecordHandle.countRepeat(msg);
        if (count == null || count > 0) {
            log.error("处理生成患者通知-医生更新门诊排班 重复消息数={}, msg={}", count, msg);
            return;
        }

        // 3. 查询业务数据 医生绑定的患者ucUserId
        List<Long> ucUserIds = patientNoticeRecordHandle.getBindRelationPatientIds(msg.getToUcUserId(), msg.getOwnerUcUserIds());
        if (CollectionUtil.isEmpty(ucUserIds)) {
            log.error("处理生成患者通知-医生更新门诊排班-获取患者数据失败 ucUserIds 为空");
            return;
        }

        // 4. 构建患者通知记录
        List<PatientNoticeRecord> records = patientNoticeRecordHandle.buildPatientNoticeRecord(ucUserIds, msg);

        // 5. 保存数据
        patientNoticeRecordHandle.batchSave(records);
        log.info("处理生成患者通知-医生更新门诊排班-完成 生成数量{}, msg={}", records.size(), msg);
    }

}