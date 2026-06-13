package com.naiterui.ehp.bs.emr.vo.healtharchives;


import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.SymbolEnum;
import com.drstrong.health.common.utils.UserUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.naiterui.ehp.bs.emr.vo.healtharchives.constant.HealthArchivesConstants;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author zkp
 */
@ApiModel(value = "OfflineCaseVO", description = "线下病历 VO")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class OfflineCaseVO implements Serializable {

    private String id;

    @ApiModelProperty(value = "患者用户中心Id")
    private Long ucPatientId;
    public void setUcPatientId(String ucPatientId){
        this.ucPatientId = UserUtil.getUcUserIdByEmUserId(ucPatientId);
    }

    @ApiModelProperty(value = "医生用户中心Id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "患者ID")
    private Long patientId;

    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    @ApiModelProperty(value = "就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty(value = "患者年龄")
    private Integer patientAge;

    @ApiModelProperty(value = "患者年龄单位")
    private String patientAgeUnit;

    @ApiModelProperty(value = "患者性别，0:女，1:男")
    private Integer patientGender;

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ApiModelProperty(value = "医生名")
    private String offlineDoctor;

    @ApiModelProperty(value = "医院名")
    private String offlineHospital;

    @ApiModelProperty(value = "科室名称")
    private String offlineDepartment;

    @ApiModelProperty(value = "科室id")
    private Long departmentId;

    @ApiModelProperty(value = "诊断名称")
    private String offlineDiagnosis;

    @ApiModelProperty(value = "无需复诊标识,false-需要复诊 true-无需复诊 ,为 true 的情况下,reserveDate为空")
    private Boolean notNeedReserve = Boolean.TRUE;

    @ApiModelProperty(value = "复诊预约日期")
    @JsonFormat(locale = "zh",  timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime reserveDate;

    /**
     * 复诊预约单ID
     */
    private Long reserveId;

    @ApiModelProperty(value = "就诊时间")
    private String inquiryTime;

    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @ApiModelProperty(value = "创建时间")
    private Date createAt;

    @ApiModelProperty(value = "操作人")
    private String createBy;

    @ApiModelProperty(value = "群组id （患者上传必填）")
    private String groupId;


    @ApiModelProperty(value = "处方药品(返回前端使用)")
    private List<String> medicationNames;

    /**
     * @see com.naiterui.ehp.bs.emr.enums.NoMedicationEnum
     */
    @ApiModelProperty(value = "暂无用药 1-是 0-否")
    private Integer noMedication;

    @ApiModelProperty("操作类型：1-医生上传线下病历 2-医生线下观察 3-患者上传线下病历 4-患者病情描述 5-医助上传线下病历 6-销售上传线下病历 7-销售建档 8-医生上传临观病历 9销售上传临观病历")
    private Integer operateType;

    @ApiModelProperty(value = "是否临观活动 1-是 0-否")
    private Integer isFollowup;

    @ApiModelProperty(value = "是否包含处方 1-是 0-否" )
    private Integer isPrescription;

    @ApiModelProperty(value = "是否可编辑 1-是 0-否")
    private Integer audit;

    @ApiModelProperty(value = "上传人 id")
    private Long uploaderId;

    @ApiModelProperty(value = "上传人:名字")
    private String uploader;

    @ApiModelProperty(value = "上传人类型")
    private Integer uploaderType;

    @ApiModelProperty(value = "科室信息")
    private DepartmentInfo departmentInfo;

    @ApiModelProperty(value = "所有诊断的名称，使用特定符号拼接")
    private String diagnosisStr;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(value = "科室信息")
    public static class DepartmentInfo{
        @ApiModelProperty(value = "科室Id")
        private Long departmentId;

        @ApiModelProperty(value = "科室名称")
        private String departmentName;

        @ApiModelProperty(value = "父级科室Id")
        private Long parentDepartmentId;

        @ApiModelProperty(value = "父级科室名称")
        private String parentDepartmentName;
    }

    private Integer updateFlag;

    @ApiModelProperty(value = "线下处方药品信息")
    private PrescriptionInfo prescriptionInfo;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PrescriptionInfo{

        @ApiModelProperty(value = "活动Id 不参加活动传 -1")
        private Long activityId;

        @ApiModelProperty(value = "处方药品spuIds列表 【参加活动必填】",required = true)
        private List<Long> spuIds;

        @ApiModelProperty(value = "活动名称")
        private String activityName;

        @ApiModelProperty(value = "处方药品")
        private List<String> medicationNames;

        @ApiModelProperty(value = "用药周期，单位 天")
        private Integer medicineCycle;

        @ApiModelProperty(value = "开始时间")
        @JsonInclude(JsonInclude.Include.NON_DEFAULT)
        private Date beginTime;

        @ApiModelProperty(value = "结束时间")
        @JsonInclude(JsonInclude.Include.NON_DEFAULT)
        private Date endTime;

        @ApiModelProperty(value = "处方图片")
        private List<String> prescriptionImages;

        @ApiModelProperty("活动处方id")
        private Long prescriptionRecommendId;

        @ApiModelProperty("活动处方名")
        private String prescriptionRecommendName;
    }

    /**
     * 各个角色权限 1表示此角色有权限 0表示无权限
     *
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

    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    private Date changeAt;
    private String changeBy;
    private Integer changeType;
    private String changeName;

    @ApiModelProperty("合作医院患者pid")
    private String pid;

    @ApiModelProperty("合作医院id")
    private Long hospitalId;

    /**
     * 上传人添加类型
     */
    public void dealUploader() {
        String s;
        if (Objects.nonNull(this.uploaderType) && Objects.nonNull(this.uploader)) {
            s = AccountTypeEnum.getByValue(this.uploaderType).getDescription() + SymbolEnum.DASH.getSymbol() + this.uploader;
        } else {
            s = AccountTypeEnum.getByValue(AccountTypeEnum.PATIENT.getValue()).getDescription() + SymbolEnum.DASH.getSymbol() + this.getPatientName();
        }
        this.setUploader(s);
    }

    public boolean checkCurrentRolePermission(Integer role) {
        if (Objects.equals(HealthArchivesConstants.ACCOUNT_TYPE_DOCTOR, role)) {
            return Objects.equals(1, doctorPermission);
        } else if (Objects.equals(HealthArchivesConstants.ACCOUNT_TYPE_PATIENT, role)) {
            return Objects.equals(1, patientPermission);
        } else if (Objects.equals(HealthArchivesConstants.ACCOUNT_TYPE_DOCTOR_ASSISTANT, role)) {
            return Objects.equals(1, doctorAssistantPermission);
        } else if (Objects.equals(HealthArchivesConstants.ACCOUNT_TYPE_ASSISTANT, role)) {
            return Objects.equals(1, assistPermission);
        } else if (Objects.equals(HealthArchivesConstants.ACCOUNT_TYPE_DOCTOR_HELPER, role)) {
            return Objects.equals(1, doctorHelperPermission);
        } else {
            return false;
        }
    }
}
