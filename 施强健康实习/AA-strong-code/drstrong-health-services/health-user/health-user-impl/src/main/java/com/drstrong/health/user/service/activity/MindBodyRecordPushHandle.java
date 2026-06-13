package com.drstrong.health.user.service.activity;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.strong.form.model.request.formFill.FormFillAddRequest;
import cn.strong.form.model.response.formFill.FormFillDetailResponse;
import cn.strong.form.model.response.formFill.FormFillResponse;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.dto.patient.PatientProfileBusinessDTO;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.PhaseStatusEnum;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.user.dto.PatientFollowupQueryDTO;
import com.drstrong.health.user.dto.request.ActivityProjectScaleRecordPushRequest;
import com.drstrong.health.user.dto.response.activity.ActivityManageInfoResponse;
import com.drstrong.health.user.entity.ActivityProjectOrgEntity;
import com.drstrong.health.user.entity.ActivityProjectScaleRecordEntity;
import com.drstrong.health.user.handler.PatientBacklogHandler;
import com.drstrong.health.user.remote.CustomFormFillRemotePlus;
import com.drstrong.health.user.service.doctor.IDoctorService;
import com.drstrong.health.user.service.patient.IPatientService;
import com.drstrong.health.user.utils.PatientProfileUtil;
import com.drstrong.health.user.vo.PatientFollowupPhaseVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.primitives.Ints;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * 心身临观表单推送处理器
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 11:42 2025/3/14
 * @description ：心身临观表单推送处理器
 */
@Component
@Slf4j
public class MindBodyRecordPushHandle implements RecordPushHandle {

    @Resource
    private IActivityProjectManageService activityProjectManageService;

    @Resource
    private CustomFormFillRemotePlus customFormFillRemotePlus;

    @Resource
    private IActivityProjectRecordService activityProjectRecordService;

    @Resource
    private IPatientService patientService;

    @Resource
    private IPatientFollowupPhaseService patientFollowupPhaseService;

    @Resource
    private IActivityProjectOrgService activityProjectOrgService;

    @Resource
    private PatientBacklogHandler patientBacklogHandler;


    @Autowired
    private PatientProfileUtil patientProfileUtil;

    @Autowired
    private IDoctorService doctorService;

    /**
     * 心生协会表单填写记录有效记录天数
     * @param request
     * @return
     */
    @Value("${activity.project.record.mind.body.day:7}")
    private Integer mindBodyRecordDay;

    @Override
    public ActivityProjectScaleRecordEntity push(ActivityProjectScaleRecordPushRequest request) {
        //查询7天内是否有发送过的量表，发送过直接使用
        ActivityProjectScaleRecordEntity activityProjectScaleRecordEntity = activityProjectRecordService.getLastRecord(request.getPatientId(), request.getDoctorId(), request.getScaleId());
        List<String> specialScaleIds = patientFollowupPhaseService.queryProtocolSyndromeSpecialList();
        if (Objects.nonNull(activityProjectScaleRecordEntity)){
            //如果为特殊模板直接返回
            if (specialScaleIds.contains(request.getScaleId().toString())){
                return activityProjectScaleRecordEntity;
            }
            //非特殊模板，但是满足对应天数
            if (DateUtil.offsetDay(activityProjectScaleRecordEntity.getCreatedAt(), mindBodyRecordDay).isAfter(new Date())){
                return activityProjectScaleRecordEntity;
            }
        }
        ActivityManageInfoResponse activityManageInfoResponse = activityProjectManageService.getByCode(request.getProjectCode());
        // 初始化一份表单，部分信息从最新的表单中获取
        FormFillAddRequest formFillAddRequest = new FormFillAddRequest().setFormId(request.getScaleId()).setFormVersion(request.getScaleVersion());
        PatientFollowupQueryDTO patientFollowupQueryDTO = new PatientFollowupQueryDTO().setPatientId(request.getPatientId()).setDoctorId(request.getDoctorId()).setProjectCode(request.getProjectCode());
        PatientFollowupPhaseVO patientFollowupPhaseVO = Optional.ofNullable(patientFollowupPhaseService.queryPatientLastFollowupPhase(patientFollowupQueryDTO)).orElse(new PatientFollowupPhaseVO());
        log.info("查询到患者临观状态信息，patientFollowupPhaseVO:{}", patientFollowupPhaseVO);
        if (Objects.nonNull(activityProjectScaleRecordEntity)) {
            FormFillDetailResponse formFillById = customFormFillRemotePlus.getFormFillById(activityProjectScaleRecordEntity.getScaleResultId());
            // 信息自动带入上一次的
            FormFillBO formFillBO = JSON.parseObject(formFillById.getFillJson(), FormFillBO.class);
            formFillBO.setStage(Ints.min(Optional.ofNullable(patientFollowupPhaseVO.getPhase()).orElse(0) + 1, 3));
            //如果是系统推送，并且阶段为待发送，则默认此次发送阶段为此阶段
            if (AccountTypeEnum.SYSTEM.getValue().equals(request.getPushUserType()) && PhaseStatusEnum.TO_BE_SEND.getValue().equals(patientFollowupPhaseVO.getPhaseStatus())) {
                formFillBO.setStage(patientFollowupPhaseVO.getPhase());
            }
            formFillBO.setLastSurveyFilled(Boolean.TRUE.equals(formFillBO.getLastSurveyFilled()) ? formFillBO.getLastSurveyFilled() : PhaseStatusEnum.COMPLETED.getValue().equals(patientFollowupPhaseVO.getPhaseStatus()));
            // 判断是否处于新周期，新周期定义：3阶段完成，或者距离上个阶段超过28天
            Boolean isOver = PhaseStatusEnum.COMPLETED.getValue().equals(patientFollowupPhaseVO.getPhaseStatus()) && patientFollowupPhaseVO.getPhaseStatus() == 3;
            Boolean isOutTime = DateUtil.offsetDay(patientFollowupPhaseVO.getPhasePreSendTime(), 28).isBefore(new Date());
            if (isOver || isOutTime) {
                formFillBO.setStage(1);
                formFillBO.setLastSurveyFilled(Boolean.FALSE);
            }
            formFillAddRequest.setFillJson(JSON.toJSONString(formFillBO));
        }else {
            PatientVO patientVO = patientService.selectPatientInfoById(request.getPatientId());
            FormFillBO formFillBO = new FormFillBO();
            if (Objects.nonNull(patientVO) && (Objects.nonNull(patientVO.getAge()) || Objects.nonNull(patientVO.getGender()) || Objects.nonNull(patientVO.getName()))) {
                BasicInformation basicInfomation = new BasicInformation();
                basicInfomation.setUserName(patientVO.getName());
                basicInfomation.setUserAge(patientVO.getAge());
                basicInfomation.setSex(patientVO.getGender());
                basicInfomation.setPhone(patientVO.getPhone());
                formFillBO.setBasicInformation(basicInfomation);
            }
            //默认
            formFillBO.setStage(1);
            formFillBO.setLastSurveyFilled(Boolean.FALSE);
            formFillAddRequest.setFillJson(JSON.toJSONString(formFillBO));
        }

        // 机构id设置，注意只存了第一个机构id
        Long orgId = null;
        if (Objects.nonNull(activityManageInfoResponse) && Objects.nonNull(activityManageInfoResponse.getId())) {
            ActivityProjectOrgEntity activityProjectOrg = activityProjectOrgService.queryOneOrgByProjectId(activityManageInfoResponse.getId());
            if (Objects.nonNull(activityProjectOrg)) {
                orgId = activityProjectOrg.getId();
            }
        }

        FormFillResponse response = customFormFillRemotePlus.saveFormFill(formFillAddRequest);
        activityProjectScaleRecordEntity = new ActivityProjectScaleRecordEntity()
                .setProjectId(Optional.ofNullable(activityManageInfoResponse).map(ActivityManageInfoResponse::getProjectId).orElse(null))
                .setOrgId(Optional.ofNullable(orgId).orElse(null))
                .setDoctorId(request.getDoctorId())
                .setPatientId(request.getPatientId())
                .setPushUcUserId(request.getPushUcUserId())
                .setPushUserType(request.getPushUserType())
                .setScaleId(request.getScaleId())
                .setScaleResultId(response.getId())
                .setImGroupId(request.getGroupId())
                .setCreatedBy(request.getPushUcUserId())
                .setCreatedAt(new Date())
                .setChangedBy(request.getPushUcUserId())
                .setChangedAt(new Date())
                .setUserType(request.getUserType())
                .setUcUserId(request.getUcUserId());
        if (ObjectUtil.isNotNull(request.getAdPlanId())) {
            activityProjectScaleRecordEntity.setExtraInfo(
                    ActivityProjectScaleRecordEntity.ExtraInfo.builder()
                            .adPlanId(request.getAdPlanId())
                            .build());
        }
        // 得到医生ucid
        Long ucDoctorId = doctorService.getUcDoctorIdByDoctorId(request.getDoctorId());
        //  得到就诊人ID
        PatientProfileCommonVO info = patientProfileUtil.getBusinessPatientProfileInfo(request.getUcUserId(), ucDoctorId, PatientProfileBusinessDTO.SORT_TYPE_SELF, request.getPatientId());
        activityProjectScaleRecordEntity.setPatientProfileId(info.getPatientProfileId());

        activityProjectRecordService.save(activityProjectScaleRecordEntity);

        // 生成【量表测评】患者待办
        PatientVO patientVO = patientService.selectPatientById(request.getPatientId());
        if (ObjectUtil.isNotNull(patientVO) && ObjectUtil.notEqual(AccountTypeEnum.DOCTOR.getValue(), request.getPushUcUserId())) {
            // 推送不是医生
            patientBacklogHandler.sendCreateScaleEvaluationBacklogMq(patientVO.getUcUserId(), String.valueOf(activityProjectScaleRecordEntity.getId()));
        }
        return activityProjectScaleRecordEntity;
    }

    @Data
    public static class FormFillBO {
        /**
         * 基本信息
         */
        BasicInformation basicInformation;
        /**
         * 阶段
         */
        private Integer stage;
        /**
         * 上一个阶段的量表是否填写
         */
        private Boolean lastSurveyFilled = false;

    }

    @Data
    public static class BasicInformation {
        /**
         * 用户名
         */
        private String userName;
        /**
         * 用户年龄
         */
        private Integer userAge;
        /**
         * 性别 性别（1：男, 0：女）
         */
        private Integer sex;
        /**
         * 学历
         *
         */
        private Integer educational;
        /**
         * 病程时间
         */
        private Integer medicalHistory;
        /**
         * 是否存在压力
         */
        private Integer contradiction;

        /**
         * 是否容易入眠
         */
        private Integer fallingAsleep;

        /**
         * 联系电话
         */
        private String phone;
    }


}
