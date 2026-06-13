package com.naiterui.ehp.bs.emr.vo;

import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.emr.vo.offlinecase.OfflineMedicalRecordVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;


/**
 * @author zzw
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel(value = "UnifiedMedicalRecordVO", description = "病历VO")
public class UnifiedMedicalRecordV2VO {

    @ApiModelProperty(value = "2,  线上病历 3,  线下病历")
    private Integer medicalRecordType;

    @ApiModelProperty(value = "记录id")
    private String onlineId;

    @ApiModelProperty(value = "互联网医院Id")
    private Integer agencyId;

    @ApiModelProperty(value = "医生id")
    private Long doctorId;

    @ApiModelProperty(value = "医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "医生职称")
    private String title;

    @ApiModelProperty(value = "科室")
    private String department;

    @ApiModelProperty(value = "医院名称")
    private String hospitalName;

    @ApiModelProperty(value = "就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;

    /**
     *  就诊人ID
     */
    @ApiModelProperty("就诊人ID")
    private Long patientProfileId;


    @ApiModelProperty(value = "患者id")
    private Long patientId;

    @ApiModelProperty(value = "患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty(value = "患者姓名")
    private String name;

    @ApiModelProperty(value = "患者性别0女1男")
    private Integer gender;

    @ApiModelProperty(value = "年龄")
    private String age;

    @ApiModelProperty(value = "年龄单位:岁，月，周")
    private String ageUnit;

    @ApiModelProperty(value = "诊断 （，分隔）")
    private String diagnosisNames;

    @ApiModelProperty(value = "无需复诊标识,false-需要复诊 true-无需复诊 ,为 true 的情况下,reserveDate为空")
    private Boolean notNeedReserve = Boolean.TRUE;

    @ApiModelProperty(value = "复诊预约日期")
    @JsonFormat(locale = "zh",  timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime reserveDate;

    @ApiModelProperty(value = "主诉")
    private String mainComplaint;

    @ApiModelProperty(value = "1-中医 0-西医")
    private Integer chineseMedicine;

    @ApiModelProperty(value = "处方id" )
    private Long prescriptionId;

    @ApiModelProperty(value = "处方笺编号" )
    private String prescriptionNumber;

    @ApiModelProperty(value = "处方笺备注" )
    private String remark;

    @ApiModelProperty(value = "处方名称" )
    private String prescriptionName;

    @ApiModelProperty(value = "1:协定方 2:常用方 3:健康辅助方(暂不使用) 4:推荐处方")
    private Integer instanceBusinessType;

    @ApiModelProperty(value = "处方实例数量")
    private Integer instanceNum;

    @ApiModelProperty(value = "处方药品" )
    private String prescriptionDrug;

    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @ApiModelProperty(value = "创建时间（yyyy-MM-dd hh:mm）")
    private Date createAt;

    @ApiModelProperty(value = "病历类型 4-普通病历 7-带处方病历")
    private Integer caseType;

    @ApiModelProperty(value = "病历诊断列表【包含备注信息】")
    private List<DiagnosisRecomVO> diagnosisInfoList;

    @ApiModelProperty(value = "协定方西医诊断")
    private List<DiagnosisRecomVO> westernDiagnosis;

    @ApiModelProperty(value = "中医证型")
    private List<DiagnosisRecomVO> chineseDiagnosis;




    private String offlineId;

    public void setUcPatientId(String ucPatientId) {
        this.ucPatientId = UserUtil.getUcUserIdByEmUserId(ucPatientId);
    }

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("患者年龄")
    private Integer patientAge;

    @ApiModelProperty("患者年龄单位")
    private String patientAgeUnit;

    @ApiModelProperty("患者性别，0:女，1:男")
    private Integer patientGender;

    @ApiModelProperty("诊断名称")
    private String offlineDiagnosis;

    @ApiModelProperty("就诊时间")
    private String inquiryTime;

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

    @ApiModelProperty("操作类型：1-医生上传线下病历 2-医生线下观察 3-患者上传线下病历 4-患者病情描述 5-医助上传线下病历 6-销售上传线下病历 7-销售建档 8-医生上传临观病历 9销售上传临观病历 10辅助账号上传线下病例 13金华市中心医院his病历 ")
    private Integer operateType;

    @ApiModelProperty("是否临观活动 1-是 0-否")
    private Integer isFollowup;

    @ApiModelProperty("是否包含处方 1-是 0-否")
    private Integer isPrescription;

    @ApiModelProperty("线下处方药品信息")
    private OfflineMedicalRecordVO.PrescriptionInfo prescriptionInfo;

    @ApiModelProperty(value = "联合处方父编号")
    private String unionPreParentSn;

    @ApiModelProperty(value = "所有诊断的名称，使用特定符号拼接")
    private String diagnosisStr;

    @ApiModelProperty("合作医院患者pid")
    private String pid;

    @ApiModelProperty("医院id")
    private Long hospitalId;
}
