package com.naiterui.ehp.bs.recommend.controller.v2.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.DiagnosisDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @Author zkp
 * @Date 2022/6/21 18:39
 **/
@ApiModel(value = "OfflineCaseDetailVO", description = "线下病历详情 VO")
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class OfflineCaseDetailVO {
    private String id;

    @ApiModelProperty(value = "患者用户中心Id")
    private Long ucPatientId;

    @ApiModelProperty(value = "医生用户中心Id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "患者ID")
    private Long patientId;

    @ApiModelProperty(value = "患者姓名")
    private String patientName;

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

    @ApiModelProperty(value = "就诊时间")
    private String inquiryTime;

    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @ApiModelProperty(value = "创建时间")
    private Date createAt;

    @ApiModelProperty(value = "操作人Id")
    private String createBy;

    @ApiModelProperty(value = "群组id （患者上传必填）")
    private String groupId;


    @ApiModelProperty(value = "处方药品")
    private List<String> medicationNames;

    @ApiModelProperty("操作类型：1-医生上传线下病历 2-医生线下观察 3-患者上传线下病历 4-医助上传线下病历 5-销售上传线下病历 6-销售建档")
    private Integer operateType;

    @ApiModelProperty(value = "是否临观 1-是 0-否")
    private Integer isFollowup;

    @ApiModelProperty(value = "是否包含处方 1-是 0-否" )
    private Integer isPrescription;

    @ApiModelProperty(value = "科室信息")
    private DepartmentInfo departmentInfo;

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

    @ApiModelProperty(value = "诊断列表")
    private List<DiagnosisDTO> diagnosisList;

    @ApiModelProperty(value = "病情描述")
    private String description;


    @ApiModelProperty(value = "病历图片")
    private List<String> imgUrls;


    @ApiModelProperty(value = "检查单")
    private List<String> checkList;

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


    @ApiModelProperty(value = "上传人:名字")
    private String uploader;

    @ApiModelProperty(value = "上传人类型")
    private Integer uploaderType;

    @ApiModelProperty(value = "线下处方药品信息")
    private PrescriptionInfo prescriptionInfo;

    @ApiModelProperty(value = "是否可编辑 1-是 0-否")
    private Integer audit;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PrescriptionInfo{

        @ApiModelProperty(value = "活动Id")
        private Long activityId;

        @ApiModelProperty(value = "活动名称")
        private String activityName;

        @ApiModelProperty(value = "处方药品")
        private List<String> medicationNames;

        @ApiModelProperty(value = "用药周期，单位 天")
        private Integer medicineCycle;

        @ApiModelProperty(value = "开始时间")
        private Date beginTime;

        @ApiModelProperty(value = "结束时间")
        private Date endTime;

        @ApiModelProperty(value = "处方图片")
        private List<String> prescriptionImages;
    }

}
