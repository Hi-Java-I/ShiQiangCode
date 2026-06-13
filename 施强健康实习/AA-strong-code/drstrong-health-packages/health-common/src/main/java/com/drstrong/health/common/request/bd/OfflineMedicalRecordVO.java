package com.drstrong.health.common.request.bd;

import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.dto.emr.PatientDiseaseDTO;
import com.drstrong.health.common.utils.UserUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class OfflineMedicalRecordVO {

    private String id;

    @ApiModelProperty("患者用户中心Id")
    private Long ucPatientId;

    public void setUcPatientId(String ucPatientId) {
        if (StrUtil.isNotBlank(ucPatientId)){
            this.ucPatientId = UserUtil.getUcUserIdByEmUserId(ucPatientId);
        }
    }

    @ApiModelProperty("医生用户中心Id")
    private Long ucDoctorId;

    @ApiModelProperty("患者ID")
    private Long patientId;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("患者年龄")
    private Integer patientAge;

    @ApiModelProperty("患者年龄单位")
    private String patientAgeUnit;

    @ApiModelProperty("患者性别，0:女，1:男")
    private Integer patientGender;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("诊断名称")
    private String offlineDiagnosis;

    @ApiModelProperty(value = "复诊日期")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date reserveDate;

    @ApiModelProperty(value = "是否无需复诊，默认false,由于历史代码原因,这里和数据库字段无法对应起来,会影响该类的子类字段")
    private Boolean notNeedReserveFlag;

    /**
     * 复诊预约单ID
     */
    private Long reserveId;

    @ApiModelProperty("就诊时间")
    private String inquiryTime;

    @ApiModelProperty("创建时间/上传时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date createAt;

    @ApiModelProperty("操作人")
    private String createBy;

    @ApiModelProperty("创建人id")
    private Long createId;

    @ApiModelProperty("创建人类型")
    private Integer createType;

    @ApiModelProperty("上传人 id")
    private Long uploaderId;

    @ApiModelProperty("上传人:名字")
    private String uploader;

    @ApiModelProperty("上传人类型")
    private Integer uploaderType;

    @ApiModelProperty("编辑时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date changeAt;

    @ApiModelProperty("编辑人姓名")
    private String changeName;

    @ApiModelProperty("群组id （患者上传必填）")
    private String groupId;

    @ApiModelProperty("处方药品(返回前端使用)")
    private List<String> medicationNames;

    @ApiModelProperty("暂无用药 1-是 0-否")
    private Integer noMedication;

    @ApiModelProperty("操作类型：1-医生上传线下病历 2-医生线下观察 3-患者上传线下病历 4-患者病情描述 5-医助上传线下病历 6-销售上传线下病历 7-销售建档 8-医生上传临观病历 9销售上传临观病历 10辅助账号上传线下病例")
    private Integer operateType;

    @ApiModelProperty("是否临观活动 1-是 0-否")
    private Integer isFollowup;

    @ApiModelProperty("是否包含处方 1-是 0-否")
    private Integer isPrescription;

    @ApiModelProperty("线下处方药品信息")
    private OfflineMedicalRecordVO.PrescriptionInfo prescriptionInfo;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PrescriptionInfo {

        @ApiModelProperty("活动Id 不参加活动传 -1")
        private Long activityId;

        @ApiModelProperty(value = "处方药品spuIds列表", required = true)
        private List<Long> spuIds;

        @ApiModelProperty("活动名称")
        private String activityName;

        @ApiModelProperty("处方药品")
        private List<String> medicationNames;

        @ApiModelProperty("用药周期，单位 天")
        private Integer medicineCycle;

        @ApiModelProperty("开始时间")
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
        private Date beginTime;

        @ApiModelProperty("结束时间")
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
        private Date endTime;

        @ApiModelProperty("处方图片")
        private List<PatientDiseaseDTO.FileVO> prescriptionImageList;

        @ApiModelProperty("活动处方id")
        private Long prescriptionRecommendId;

        @ApiModelProperty("活动处方名")
        private String prescriptionRecommendName;

        @ApiModelProperty("临观药品")
        private List<PrescriptionRecomDetailInfo> prescriptionRecomDetailInfoList;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PrescriptionRecomDetailInfo implements Serializable {

        private Long id;

        @ApiModelProperty("药品Id")
        private Long medicineId;

        @ApiModelProperty("spuId")
        private Long spuId;

        @ApiModelProperty("药品CODE")
        private String medicineCode;

        @ApiModelProperty("药品名称")
        private String medicineName;

        @ApiModelProperty("药品数量")
        private Integer medicineNum;

        @ApiModelProperty("用药周期")
        private Double medicineCycle;

        @ApiModelProperty("用药周期单位")
        private String medicineCycleUnit;
    }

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

    @ApiModelProperty("是否可编辑 1-是 0-否")
    private Integer audit;
}
