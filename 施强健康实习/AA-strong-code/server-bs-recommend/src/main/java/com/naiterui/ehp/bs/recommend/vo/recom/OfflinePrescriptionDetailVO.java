package com.naiterui.ehp.bs.recommend.vo.recom;


import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.naiterui.ehp.bs.recommend.bean.DrMedicationRecomOffline;
import com.naiterui.ehp.bs.recommend.controller.v2.vo.OfflineCaseDetailVO;
import com.naiterui.ehp.bs.recommend.vo.prescription.offline.PresOfflineDetailDalVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author zws
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel("线下处方详细信息")
@Accessors(chain = true)
public class OfflinePrescriptionDetailVO extends PresOfflineDetailDalVO implements Serializable {
    private static final long serialVersionUID = 972316970490932212L;

    @ApiModelProperty(value = "上传人id")
    private Long businessId;

    @ApiModelProperty(value = "上传人:名字")
    private String uploader;

    @ApiModelProperty(value = "上传人类型 1-患者 2-医生 3-销售 4-医生助手")
    private Integer uploaderType;

    @ApiModelProperty(value = "患者性别，0:女，1:男")
    private Integer patientGender;

    @ApiModelProperty(value = "年龄")
    private Integer patientAge;

    @ApiModelProperty(value = "患者年龄单位")
    private String patientAgeUnit;

    @ApiModelProperty(value = "就诊时间")
    private String inquiryTime;

    @ApiModelProperty(value = "医院名")
    private String offlineHospital;

    @ApiModelProperty(value = "科室id")
    private Long departmentId;

    @ApiModelProperty(value = "科室名称")
    private String offlineDepartment;

    @ApiModelProperty(value = "医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "医生老id")
    private Long doctorId;

    @ApiModelProperty(value = "医生名")
    private String offlineDoctor;

    @ApiModelProperty(value = "开始时间")
    private Date beginTime;

    @ApiModelProperty(value = "结束时间")
    private Date endTime;

    @ApiModelProperty(value = "是否临观 1-是 0-否")
    private Integer isFollowup;

    /**
     * 各个角色权限 1表示此角色有权限 0表示无权限
     * <p>
     * 患者上传全部为 1
     * 医生上传（上传、线下观察） doctor 固定为 1，patient、assistant、DoctorAssistant可自定义
     * 销售上传 doctor 固定为 1，assistant、DoctorAssistant 为1， patient 可自定义
     * 销售建档 doctor 固定为 1，assistant、DoctorAssistant 为1， patient 固定为 0
     * 医助上传 doctor 固定为 1，assistant、DoctorAssistant 为1， patient 可自定义
     * 辅助账号上传 doctor固定为 1，DoctorAssistant为1，assistant、patient、可自定义
     */
    private Integer doctorPermission;
    private Integer patientPermission;
    private Integer assistPermission;
    private Integer doctorAssistantPermission;
    private Integer doctorHelperPermission;

    @ApiModelProperty(value = "是否可编辑 1-是 0-否")
    private Integer audit;

    @ApiModelProperty(value = "观察量表 0:未上传,1:已上传")
    private Integer observeScale;

    @ApiModelProperty(value = "观察检查单 0:未上传,1:已上传")
    private Integer observeCheckList;

    @ApiModelProperty(value = "病情描述")
    private String description;

    @ApiModelProperty(value = "病历图片")
    private List<String> imgUrls;

    @ApiModelProperty(value = "检查单")
    private List<String> checkList;

    @ApiModelProperty(value = "治疗状态")
    private Integer cureStatus;

    @ApiModelProperty(value = "治疗判定时间")
    private Date assertCureTime;

    @ApiModelProperty(value = "判定人-健管姓名")
    private String assertCureName;

    //设置默认值
    {
        this.observeScale = 0;
        this.observeCheckList = 0;
    }

    public OfflinePrescriptionDetailVO fillOfflineCaseDetailByOfflineCaseDetailVO(OfflineCaseDetailVO offlineCaseDetail){
        //线下病历中的信息
        if (offlineCaseDetail != null && offlineCaseDetail.getId() != null) {
            OfflineCaseDetailVO.PrescriptionInfo prescriptionInfo = offlineCaseDetail.getPrescriptionInfo();
            this.setInquiryTime(offlineCaseDetail.getInquiryTime())
                    .setOfflineHospital(offlineCaseDetail.getOfflineHospital())
                    .setDepartmentId(offlineCaseDetail.getDepartmentId())
                    .setOfflineDepartment(offlineCaseDetail.getOfflineDepartment())
                    .setUcDoctorId(offlineCaseDetail.getUcDoctorId())
                    .setDoctorId(offlineCaseDetail.getDoctorId())
                    .setOfflineDoctor(offlineCaseDetail.getOfflineDoctor())
                    .setBeginTime(prescriptionInfo == null ? this.beginTime : prescriptionInfo.getBeginTime())
                    .setEndTime(prescriptionInfo == null ? this.endTime : prescriptionInfo.getEndTime())
                    .setIsFollowup(offlineCaseDetail.getIsFollowup())
                    .setPatientAgeUnit(offlineCaseDetail.getPatientAgeUnit())
                    .setDescription(offlineCaseDetail.getDescription())
                    .setImgUrls(Objects.nonNull(this.getPrescriptionPicUrls()) ? new ArrayList<>() : offlineCaseDetail.getImgUrls())
                    .setCheckList(offlineCaseDetail.getCheckList());
            this.setPatientAge(offlineCaseDetail.getPatientAge())
                    .setPatientGender(offlineCaseDetail.getPatientGender())
                    .setPatientAgeUnit(offlineCaseDetail.getPatientAgeUnit())
                    .setPatientName(offlineCaseDetail.getPatientName());
        }
        return this;
    }
    public OfflinePrescriptionDetailVO fillOfflineByDrMedicationRecomOffline(DrMedicationRecomOffline offline){
        //填充上传人信息
        if (offline != null) {
            this.setBusinessId(offline.getBusinessId())
                    .setUploaderType(offline.getUploadType())
                    .setPatientPermission(offline.getPatientPermission())
                    .setDoctorPermission(offline.getDoctorPermission())
                    .setAssistPermission(offline.getAssistPermission())
                    .setDoctorHelperPermission(offline.getDoctorHelperPermission())
                    .setDoctorAssistantPermission(offline.getDoctorAssistantPermission());
        }
        return this;
    }
    public OfflinePrescriptionDetailVO fillPatientByPatientVO(PatientVO patient){
        //填充患者信息
        if (patient != null) {
            this.setPatientGender(patient.getGender())
                    .setPatientAge(patient.getAge());
        }
        return this;
    }
    public OfflinePrescriptionDetailVO fillCreateUserBySimpleUcUserVO(SimpleUcUserVO createUser) {
        //填充上传人姓名
        if (createUser != null) {
            String upLoader = CharSequenceUtil.isNotEmpty(createUser.getRealName()) ? createUser.getRealName() : createUser.getNickname();
            if(CharSequenceUtil.isEmpty(upLoader)){
                upLoader = String.valueOf(createUser.getId());
            }
            this.setUploader(upLoader);
        }
        return this;
    }


    /**
     * 编辑校验：
     * 1、上传人本人 2、非临观 3、没有生成随访计划 可编辑
     * 销售不可编辑
     */
    public void checkAudit(Long userId, Integer role) {
        Long uploaderId = this.getBusinessId();
        this.setAudit(YesNoEnum.NO.getValue());
        if (userId != null && role != null) {
            //销售端默认不可编辑
            if (AccountTypeEnum.isAssistant(role) || AccountTypeEnum.isDoctorHelper(role)) {
                return;
            }
            //非本人 不可编辑
            if (Objects.isNull(uploaderId) || !Objects.equals(userId, uploaderId) || !Objects.equals(uploaderType, role)) {
                return;
            }
            //临观 不可编辑
            if (YesNoEnum.isYes(this.getIsFollowup())) {
                return;
            }
            //生成随访计划 不可编辑
            if (this.getFollowUpPlanId() != null) {
                return;
            }
            //有权限
            this.setAudit(YesNoEnum.YES.getValue());
        }
    }
}
