package com.naiterui.ehp.bs.patient.service.notice;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.enums.PatientNoticeRecordTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.mq.PatientNoticeRecordMqMsg;
import com.naiterui.ehp.bs.patient.domain.PatientNoticeRecord;
import com.naiterui.ehp.bs.patient.domain.PatientNoticeRecordContent;
import com.naiterui.ehp.bs.patient.mapper.PatientDoctorMapper;
import com.naiterui.ehp.bs.patient.service.PatientNoticeRecordContentService;
import com.naiterui.ehp.bs.patient.service.PatientNoticeRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
public class PatientNoticeRecordHandle {

    @Autowired
    private PatientNoticeRecordService patientNoticeRecordService;

    @Autowired
    private PatientNoticeRecordContentService patientNoticeRecordContentService;

    @Resource
    private PatientDoctorMapper patientDoctorMapper;

    public Integer countRepeat(PatientNoticeRecordMqMsg msg) {

        // 分别处理
        Integer noticeTypeValue = msg.getPatientNoticeRecordType();
        PatientNoticeRecordTypeEnum noticeType = PatientNoticeRecordTypeEnum.getPatientNoticeTypeByValue(noticeTypeValue);

        switch (noticeType) {
            case DOCTOR_OUTPATIENT:
            case DOCTOR_ANNOUNCEMENT:
                return patientNoticeRecordService.count(Wrappers.<PatientNoticeRecord>lambdaQuery()
                        .eq(PatientNoticeRecord::getNoticeType, noticeTypeValue)
                        .eq(PatientNoticeRecord::getToUcUserId, msg.getToUcUserId())
                        .eq(PatientNoticeRecord::getBizEventTime, msg.getBizEventTime()));
            case DOCTOR_TEAM_TO_ACCEPT:
            case DOCTOR_TEAM_NONE_ACCEPT:
                return patientNoticeRecordService.count(Wrappers.<PatientNoticeRecord>lambdaQuery()
                        .in(PatientNoticeRecord::getOwnerUcUserId, msg.getOwnerUcUserIds())
                        .eq(PatientNoticeRecord::getNoticeType, noticeTypeValue)
                        .eq(PatientNoticeRecord::getToUcUserId, msg.getToUcUserId())
                        .eq(PatientNoticeRecord::getBizEventTime, msg.getBizEventTime()));
            default:
                log.error("处理生成患者通知-医生更新门诊排班-无此通知类型 noticeType = {}", noticeType);
                return null;
        }
    }

    public List<PatientNoticeRecord> buildPatientNoticeRecord(List<Long> ucUserIds, PatientNoticeRecordMqMsg msg) {

        // 需要先保存内容到数据库
        Long contentId = savePatientNoticeRecordContent(msg);
        List<PatientNoticeRecord> records = new ArrayList<>();
        for (Long ucUserId : ucUserIds) {
            PatientNoticeRecord patientNoticeRecord = buildPatientNoticeRecordEntity(msg, ucUserId, contentId);
            records.add(patientNoticeRecord);
        }
        return records;
    }

    private Long savePatientNoticeRecordContent(PatientNoticeRecordMqMsg msg) {
        String content = buildDoctorOutPatientContent(msg);
        PatientNoticeRecordContent contentEntity = PatientNoticeRecordContent.builder().content(content).build();
        patientNoticeRecordContentService.save(contentEntity);
        return contentEntity.getId();
    }

    private PatientNoticeRecord buildPatientNoticeRecordEntity(PatientNoticeRecordMqMsg msg, Long ownerUcUserId, Long contentId) {
        Integer noticeType = msg.getPatientNoticeRecordType();
        return PatientNoticeRecord.builder()
                .ownerUcUserId(ownerUcUserId)
                .toUcUserId(msg.getToUcUserId())
                .noticeType(noticeType)
                .title(msg.getTitle())
                .contentId(contentId)
                .businessId(msg.getBusinessId())
                .readFlag(YesNoEnum.NO.getValue())
                .bizEventTime(msg.getBizEventTime())
                .readTime(null)
                .remarks(msg.getRemark())
                .build();
    }

    private String buildDoctorOutPatientContent(PatientNoticeRecordMqMsg msg) {
        return JSONObject.toJSONString(msg.getContentBO());
    }

    public boolean checkCommonMsg(PatientNoticeRecordMqMsg msg) {
        boolean commonCheck = msg.getToUcUserId() == null || msg.getBizEventTime() == null || msg.getTitle() == null || msg.getPatientNoticeRecordType() == null;

        PatientNoticeRecordTypeEnum noticeType = PatientNoticeRecordTypeEnum.getPatientNoticeTypeByValue(msg.getPatientNoticeRecordType());
        switch (noticeType) {
            case DOCTOR_OUTPATIENT:
            case DOCTOR_ANNOUNCEMENT:
                return commonCheck;
            case DOCTOR_TEAM_TO_ACCEPT:
            case DOCTOR_TEAM_NONE_ACCEPT:
                return CollectionUtil.isEmpty(msg.getOwnerUcUserIds()) || commonCheck;
            default:
                log.error("处理生成患者通知-无此通知类型 noticeType = {}", noticeType);
                return true;
        }
    }

    public List<Long> getBindRelationPatientIds(Long toUcUserId, List<Long> ownerUcUserIds) {
        // 优先取传过来的参数
        if (CollectionUtil.isNotEmpty(ownerUcUserIds)) {
            return ownerUcUserIds;
        }
        return patientDoctorMapper.getBoundUcPatientByUcDoctorId(toUcUserId);
    }

    public void batchSave(List<PatientNoticeRecord> records) {
        if (CollectionUtil.isNotEmpty(records)) {
            patientNoticeRecordService.saveBatch(records);
        }
    }

}