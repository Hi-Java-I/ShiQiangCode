package com.drstrong.health.user.handler;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.PatientNoticeRecordTypeEnum;
import com.drstrong.health.common.mq.PatientNoticeRecordMqMsg;
import com.drstrong.health.common.request.PatientNoticeRequest;
import com.drstrong.health.common.response.PatientNoticeRecordContentBO;
import com.drstrong.health.common.response.doctor.DoctorTeamDetailResponse;
import com.drstrong.health.user.config.MqTopicConfig;
import com.drstrong.health.user.dto.response.activity.ActivityManageInfoResponse;
import com.drstrong.health.user.entity.ProjectPatientInfoEntity;
import com.drstrong.health.user.enums.ActivityBindStatusEnum;
import com.drstrong.health.user.remote.DoctorRemotePlus;
import com.drstrong.health.user.service.activity.IActivityProjectManageService;
import com.drstrong.health.user.service.doctor.IProjectPatientInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@Slf4j
public class PatientNoticeRecordHandler {

    @Resource
    private MqTopicConfig mqTopicConfig;

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Resource
    private IActivityProjectManageService activityProjectManageService;

    @Resource
    private DoctorRemotePlus doctorRemotePlus;

    @Resource
    private IProjectPatientInfoService projectPatientInfoService;

    private static final String DOCTOR_TEAM_NONE_ACCEPT_NOTICE_RECORD_TITLE = "%s医生团队暂无人接诊，可尝试重新找医生";

    public boolean patientNoticeRecordTeamNoneAccept(List<ProjectPatientInfoEntity> entities, String remark) {
        try {
            log.info("处理生成患者通知-医生团队无人接诊 批量, entities={}", entities);
            if (CollectionUtil.isEmpty(entities)) {
                log.info("处理生成患者通知-医生团队无人接诊 批量, entities={}", entities);
                return false;
            }

            // 根据projectIds 查询项目信息
            Map<Long, ActivityManageInfoResponse> activityManageInfoResponseMap = getLongActivityManageInfoResponseMap(entities);

            // 根据teamIds 获取团队信息
            Map<Long, DoctorTeamDetailResponse> teamDetailMap = getLongDoctorTeamDetailResponseMap(entities);

            Date now = new Date();
            for (ProjectPatientInfoEntity entity : entities) {
                // 构建mq消息
                PatientNoticeRecordMqMsg msg = buildPatientNoticeRecordMqMsg(remark, entity, now, activityManageInfoResponseMap, teamDetailMap);

                // 处理生成患者通知 发生mq 消息
                log.info("处理生成患者通知-医生团队无人接诊, ucOwnerId={}, msg={}", entity.getUcPatientId(), msg);
                mqMessageHandler.sendMsg(mqTopicConfig.getPatientNoticeRecordGenerateTopic(), null, msg);
            }
        } catch (Exception e) {
            log.error("处理生成患者通知-医生团队无人接诊 失败", e);
            return false;
        }
        return true;
    }

    private PatientNoticeRecordMqMsg buildPatientNoticeRecordMqMsg(String remark, ProjectPatientInfoEntity entity,
                                                                   Date now, Map<Long, ActivityManageInfoResponse> activityManageInfoResponseMap,
                                                                  Map<Long, DoctorTeamDetailResponse> teamDetailMap) {
        PatientNoticeRecordContentBO contentBO = getPatientNoticeRecordContentBO(entity, activityManageInfoResponseMap, teamDetailMap);
        return PatientNoticeRecordMqMsg.builder()
                .toUcUserId(entity.getBindDoctorTeamId())
                .ownerUcUserIds(Collections.singletonList(entity.getUcPatientId()))
                .businessId(entity.getId().toString())
                .patientNoticeRecordType(PatientNoticeRecordTypeEnum.DOCTOR_TEAM_NONE_ACCEPT.getValue())
                .title(String.format(DOCTOR_TEAM_NONE_ACCEPT_NOTICE_RECORD_TITLE, entity.getDoctorTeamName()))
                .bizEventTime(now)
                .remark(remark)
                .contentBO(contentBO)
                .build();
    }

    private PatientNoticeRecordContentBO getPatientNoticeRecordContentBO(ProjectPatientInfoEntity entity,
                                                                         Map<Long, ActivityManageInfoResponse> activityManageInfoResponseMap,
                                                                         Map<Long, DoctorTeamDetailResponse> teamDetailMap) {
        ActivityManageInfoResponse project = activityManageInfoResponseMap.get(entity.getProjectId());
        DoctorTeamDetailResponse teamInfo = teamDetailMap.get(entity.getBindDoctorTeamId());
        PatientNoticeRecordContentBO contentBO = new PatientNoticeRecordContentBO().setContent(JSONObject.toJSONString(entity));
        if (project != null) {
            contentBO.setProjectId(project.getProjectId()).setProjectCode(project.getProjectCode()).setProjectName(project.getProjectName());
        }
        if (teamInfo != null) {
            contentBO.setDoctorTeamLeaderName(teamInfo.getTeamLeaderName()).setDoctorTeamPhoto(teamInfo.getHeadImage());;
        }
        return contentBO;
    }

    private Map<Long, DoctorTeamDetailResponse> getLongDoctorTeamDetailResponseMap(List<ProjectPatientInfoEntity> entities) {
        List<Long> teamIds = entities.stream().map(ProjectPatientInfoEntity::getBindDoctorTeamId).distinct().collect(Collectors.toList());
        Map<Long, DoctorTeamDetailResponse> teamDetailMap = doctorRemotePlus.listTeamInfos(teamIds).stream()
                .collect(Collectors.toMap(DoctorTeamDetailResponse::getId, Function.identity()));
        log.info("处理生成患者通知-医生团队无人接诊 批量, teamInfo={}", teamDetailMap);
        return teamDetailMap;
    }

    private Map<Long, ActivityManageInfoResponse> getLongActivityManageInfoResponseMap(List<ProjectPatientInfoEntity> entities) {
        List<Long> projectIds = entities.stream().map(ProjectPatientInfoEntity::getProjectId).distinct().collect(Collectors.toList());
        Map<Long, ActivityManageInfoResponse> activityManageInfoResponseMap = activityProjectManageService.getProjectList(projectIds)
                .stream().collect(Collectors.toMap(ActivityManageInfoResponse::getId, Function.identity()));
        log.info("处理生成患者通知-医生团队无人接诊 批量, projectInfo={}", activityManageInfoResponseMap);
        return activityManageInfoResponseMap;
    }

    public String resendPatientNoticeNoneAccept(PatientNoticeRequest request) {
        // 自测用
        log.info("处理重新发送患者通知-医生团队无人接诊, request={}", request);
        List<ProjectPatientInfoEntity> entities = projectPatientInfoService.listByIds(request.getProjectPatientInfoIds());
        List<Long> invalidEntities = entities.stream().filter(entity -> !entity.getBindStatus().equals(ActivityBindStatusEnum.NOT_CONSULTED.getValue()))
                .map(ProjectPatientInfoEntity::getId).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(invalidEntities)) {
            log.info("处理重新发送患者通知-医生团队无人接诊, request={}, invalidEntities={}", request, invalidEntities);
            return "参数异常, invalidEntities=" + invalidEntities;
        }

        // 正常处理业务
        boolean result = patientNoticeRecordTeamNoneAccept(entities, "主动触发");
        return "处理完成 result=" + result;
    }
}
