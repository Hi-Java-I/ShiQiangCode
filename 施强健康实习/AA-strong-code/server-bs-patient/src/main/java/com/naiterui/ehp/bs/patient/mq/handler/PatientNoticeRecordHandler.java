package com.naiterui.ehp.bs.patient.mq.handler;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.PatientNoticeRecordTypeEnum;
import com.drstrong.health.common.mq.PatientNoticeRecordMqMsg;
import com.drstrong.health.common.request.PatientNoticeRequest;
import com.drstrong.health.common.response.PatientNoticeRecordContentBO;
import com.drstrong.health.common.response.doctor.DoctorTeamDetailResponse;
import com.drstrong.health.user.dto.response.activity.ActivityManageInfoResponse;
import com.drstrong.health.user.enums.ActivityBindStatusEnum;
import com.naiterui.ehp.bs.patient.config.MqTopicConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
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

    private static final String DOCTOR_TEAM_TO_ACCEPT_NOTICE_RECORD_TITLE = "请耐心等待%s医生团队接诊";
//    private static final String DOCTOR_TEAM_NONE_ACCEPT_NOTICE_RECORD_TITLE = "%s医生团队暂无人接诊，可尝试重新找医生";

    public void patientNoticeRecordTeamToAccept(Long ucOwnerId, Long doctorTeamPatientInfoId, DoctorTeamDetailResponse teamInfo, ActivityManageInfoResponse project) {
        try {
            PatientNoticeRecordContentBO contentBO = new PatientNoticeRecordContentBO().setContent(JSONObject.toJSONString(teamInfo))
                    .setProjectId(project.getProjectId()).setProjectCode(project.getProjectCode()).setProjectName(project.getProjectName())
                    .setDoctorTeamLeaderName(teamInfo.getTeamLeaderName()).setDoctorTeamPhoto(teamInfo.getHeadImage());
            PatientNoticeRecordMqMsg msg = PatientNoticeRecordMqMsg.builder()
                    .toUcUserId(teamInfo.getId())
                    .ownerUcUserIds(Collections.singletonList(ucOwnerId))
                    .businessId(doctorTeamPatientInfoId.toString())
                    .bizEventTime(new Date())
                    .contentBO(contentBO)
                    .build();
            msg.setPatientNoticeRecordType(PatientNoticeRecordTypeEnum.DOCTOR_TEAM_TO_ACCEPT.getValue());
            msg.setTitle(String.format(DOCTOR_TEAM_TO_ACCEPT_NOTICE_RECORD_TITLE, teamInfo.getTeamLeaderName()));

            // 处理生成患者通知 发送mq 消息
            log.info("处理生成患者通知-待医生团队接诊, ucOwnerId={}, doctorTeamPatientInfoId={}, msg={}, teamInfo={}", ucOwnerId, doctorTeamPatientInfoId, msg, teamInfo);
            mqMessageHandler.sendMsg(mqTopicConfig.getPatientNoticeRecordGenerateTopic(), null, msg);
        } catch (Exception e) {
            log.error("处理生成患者通知-待医生团队接诊 失败", e);
        }
    }

    public String resendPatientNoticeToAccept(PatientNoticeRequest request) {
        // 自测用
        log.info("处理重新发送患者通知-待医生团队接诊, request={}", request);
//        List<ProjectPatientInfoEntity> entities = projectPatientInfoService.listByIds(request.getProjectPatientInfoIds());
//        List<Long> invalidEntities = entities.stream().filter(entity -> !entity.getBindStatus().equals(ActivityBindStatusEnum.NOT_CONSULTED.getValue()))
//                .map(ProjectPatientInfoEntity::getId).collect(Collectors.toList());
//        if (CollectionUtil.isNotEmpty(invalidEntities)) {
//            log.info("处理重新发送患者通知-医生团队无人接诊, request={}, invalidEntities={}", request, invalidEntities);
//            return "参数异常, invalidEntities=" + invalidEntities;
//        }
//
//        // 正常处理业务
//        boolean result = patientNoticeRecordTeamNoneAccept(entities, "主动触发");
//        return "处理完成 result=" + result;
        return "处理完成";
    }

}
