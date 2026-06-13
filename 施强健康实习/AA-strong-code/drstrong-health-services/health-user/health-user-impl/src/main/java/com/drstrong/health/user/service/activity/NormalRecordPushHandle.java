package com.drstrong.health.user.service.activity;

import cn.hutool.core.util.ObjectUtil;
import cn.strong.form.model.request.formFill.FormFillAddRequest;
import cn.strong.form.model.response.formFill.FormFillResponse;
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
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Optional;

/**
 * 正常表单推送处理器
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 11:37 2025/3/14
 * @description ：正常表单推送处理器
 */
@Component
@Slf4j
public class NormalRecordPushHandle implements RecordPushHandle {

    @Resource
    private IActivityProjectManageService activityProjectManageService;

    @Resource
    private CustomFormFillRemotePlus customFormFillRemotePlus;

    @Resource
    private IActivityProjectRecordService activityProjectRecordService;


    @Autowired
    private PatientProfileUtil patientProfileUtil;

    @Autowired
    private IDoctorService doctorService;


    @Override
    public ActivityProjectScaleRecordEntity push(ActivityProjectScaleRecordPushRequest request) {
        ActivityManageInfoResponse activityManageInfoResponse = activityProjectManageService.getByCode(request.getProjectCode());
        //初始化一份空的表单内容
        FormFillAddRequest formFillAddRequest = new FormFillAddRequest()
                .setFormId(request.getScaleId())
                .setFormVersion(request.getScaleVersion());
        formFillAddRequest.setFillJson("{}");
        FormFillResponse response = customFormFillRemotePlus.saveFormFill(formFillAddRequest);
        ActivityProjectScaleRecordEntity activityProjectScaleRecordEntity = new ActivityProjectScaleRecordEntity()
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
        //  得到为本人的就诊人ID
        PatientProfileCommonVO info = patientProfileUtil.getBusinessPatientProfileInfo(request.getUcUserId(), ucDoctorId, PatientProfileBusinessDTO.SORT_TYPE_SELF, request.getPatientId());
        activityProjectScaleRecordEntity.setPatientProfileId(info.getPatientProfileId());

        activityProjectRecordService.save(activityProjectScaleRecordEntity);
        return activityProjectScaleRecordEntity;
    }
}
