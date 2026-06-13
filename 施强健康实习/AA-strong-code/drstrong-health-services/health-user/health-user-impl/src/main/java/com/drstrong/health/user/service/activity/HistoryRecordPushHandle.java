package com.drstrong.health.user.service.activity;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.strong.form.model.request.formFill.FormFillAddRequest;
import cn.strong.form.model.response.formFill.FormFillResponse;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.dto.patient.PatientProfileBusinessDTO;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.user.dto.request.ActivityProjectScaleRecordPushRequest;
import com.drstrong.health.user.dto.response.activity.ActivityManageInfoResponse;
import com.drstrong.health.user.entity.ActivityProjectScaleRecordEntity;
import com.drstrong.health.user.remote.CustomFormFillRemotePlus;
import com.drstrong.health.user.service.doctor.IDoctorService;
import com.drstrong.health.user.utils.PatientProfileUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Objects;
import java.util.Optional;

/**
 * 表单历史记录推送策略
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 19:49 2025/3/27
 * @description ：表单历史记录推送策略
 */
@Component
@Slf4j
public class HistoryRecordPushHandle implements RecordPushHandle {

    @Resource
    private IActivityProjectRecordService activityProjectRecordService;

    @Resource
    private IActivityProjectManageService activityProjectManageService;

    @Resource
    private CustomFormFillRemotePlus customFormFillRemotePlus;

    @Value("${activity.project.scale.history.push.config}")
    private String pushConfig;

    @Autowired
    private PatientProfileUtil patientProfileUtil;

    @Autowired
    private IDoctorService doctorService;


    @Override
    public ActivityProjectScaleRecordEntity push(ActivityProjectScaleRecordPushRequest request) {
        JSONObject config = JSON.parseObject(pushConfig);
        Integer day = Optional.ofNullable(config.getInteger(request.getProjectCode()))
                .orElse(config.getInteger("default"));
        ActivityProjectScaleRecordEntity activityProjectScaleRecordEntity = activityProjectRecordService.getLastRecord(request.getPatientId(), request.getDoctorId(), request.getScaleId());
        if (Objects.nonNull(activityProjectScaleRecordEntity) && DateUtil.offsetDay(activityProjectScaleRecordEntity.getCreatedAt(), day).isAfter(new Date())) {
            return activityProjectScaleRecordEntity;
        }
        ActivityManageInfoResponse activityManageInfoResponse = activityProjectManageService.getByCode(request.getProjectCode());
        //初始化一份空的表单内容
        FormFillAddRequest formFillAddRequest = new FormFillAddRequest()
                .setFormId(request.getScaleId())
                .setFormVersion(request.getScaleVersion());
        formFillAddRequest.setFillJson("{}");
        FormFillResponse response = customFormFillRemotePlus.saveFormFill(formFillAddRequest);
        activityProjectScaleRecordEntity = new ActivityProjectScaleRecordEntity()
                .setProjectId(Optional.ofNullable(activityManageInfoResponse).map(ActivityManageInfoResponse::getProjectId).orElse(null))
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
                .setChangedAt(new Date());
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
        return activityProjectScaleRecordEntity;
    }
}
