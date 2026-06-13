package com.naiterui.ehp.bs.doctor.handler;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.drstrong.health.common.enums.PatientNoticeRecordTypeEnum;
import com.drstrong.health.common.mq.PatientNoticeRecordMqMsg;
import com.drstrong.health.common.response.PatientNoticeRecordContentBO;
import com.drstrong.health.common.vo.DrOutpatientInfoVO;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bs.doctor.config.MqTopicConfig;
import com.naiterui.ehp.bs.doctor.dto.DrOutpatientInfoCommonDTO;
import com.naiterui.ehp.bs.doctor.service.DrOutpatientInfoService;
import com.naiterui.ehp.bs.doctor.service.IDoctorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Slf4j
public class PatientNoticeRecordHandler {

    @Resource
    private MqTopicConfig mqTopicConfig;

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Resource
    private DrOutpatientInfoService drOutpatientInfoService;

    @Resource
    private IDoctorService doctorService;

    private static final String OUTPATIENT_NOTICE_RECORD_TITLE = "%s医生更新门诊排班";
    private static final String DOCTOR_ANNOUNCEMENT_NOTICE_RECORD_TITLE = "%s医生发布新公告";

    public void patientNoticeRecordOutpatient(Long ucDoctorId, Doctor doctor, Long ucUserId, Integer ucRole) {
        try {
            DrOutpatientInfoCommonDTO request = new DrOutpatientInfoCommonDTO().setUcUserId(ucUserId).setUcRole(ucRole).setUcDoctorId(ucDoctorId);
            List<DrOutpatientInfoVO> vos = drOutpatientInfoService.drOutpatientInfoList(request);
            List<Long> drOutpatientInfoIds = vos.stream().map(DrOutpatientInfoVO::getDrOutpatientInfoId).collect(Collectors.toList());
            String businessId = drOutpatientInfoIds.stream().map(String::valueOf).collect(Collectors.joining(","));
            Integer agencyId = doctorService.getDoctorAgencyId(doctor.getId());

            PatientNoticeRecordContentBO contentBO = new PatientNoticeRecordContentBO()
                    .setDoctorId(doctor.getId())
                    .setUcDoctorId(ucDoctorId)
                    .setDoctorName(doctor.getName())
                    .setAgencyId(agencyId)
                    .setContent(JSONArray.toJSONString(vos));
            PatientNoticeRecordMqMsg msg = commonBuildNoticeRecordMqMsg(ucDoctorId, businessId, contentBO);
            msg.setPatientNoticeRecordType(PatientNoticeRecordTypeEnum.DOCTOR_OUTPATIENT.getValue());
            msg.setTitle(String.format(OUTPATIENT_NOTICE_RECORD_TITLE, doctor.getName()));

            // 处理生成患者通知 发生mq 消息
            log.info("处理生成患者通知-医生更新门诊排班, ucDoctorId={}, ucUserId={}, ucRole={}, msg={}", ucDoctorId, ucUserId, ucRole, msg);
            mqMessageHandler.sendMsg(mqTopicConfig.getPatientNoticeRecordGenerateTopic(), null, msg);
        } catch (Exception e) {
            log.error("处理生成患者通知-医生更新门诊排班 失败", e);
        }
    }

    public void patientNoticeRecordDoctorNotice(Doctor doctor) {
        try {
            Long ucDoctorId = doctor.getUcUserId();
            String doctorName = doctor.getName();
            String notice = doctor.getNotice();
            PatientNoticeRecordContentBO contentBO = new PatientNoticeRecordContentBO().setContent(notice)
                    .setDoctorId(doctor.getId())
                    .setUcDoctorId(ucDoctorId)
                    .setDoctorName(doctor.getName());
            PatientNoticeRecordMqMsg msg = commonBuildNoticeRecordMqMsg(ucDoctorId, StrUtil.EMPTY, contentBO);
            msg.setPatientNoticeRecordType(PatientNoticeRecordTypeEnum.DOCTOR_ANNOUNCEMENT.getValue());
            msg.setTitle(String.format(DOCTOR_ANNOUNCEMENT_NOTICE_RECORD_TITLE, doctorName));

            // 处理生成患者通知 发生mq 消息
            log.info("处理生成患者通知-医生发布新公告, ucDoctorId={}, doctorName={}, notice={}, msg={}", ucDoctorId, doctorName, notice, msg);
            mqMessageHandler.sendMsg(mqTopicConfig.getPatientNoticeRecordGenerateTopic(), null, msg);
        } catch (Exception e) {
            log.error("处理生成患者通知-医生发布新公告 失败", e);
        }
    }

    private PatientNoticeRecordMqMsg commonBuildNoticeRecordMqMsg(Long ucDoctorId, String businessId, PatientNoticeRecordContentBO contentBO) {
        return PatientNoticeRecordMqMsg.builder()
                .toUcUserId(ucDoctorId)
                .ownerUcUserIds(null)
                .businessId(businessId)
                .bizEventTime(new Date())
                .contentBO(contentBO)
                .build();
    }

}
