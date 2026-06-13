package com.drstrong.health.datasync.model.ehp.mongo;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author zkp
 */
@ApiModel(value = "MedicalRecordsVO", description = "线上病历 VO")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class OnlineCaseVO implements Serializable {

    @ApiModelProperty(value = "记录id")
    private String id;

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

    @ApiModelProperty(value = "主诉")
    private String mainComplaint;

    @ApiModelProperty(value = "1-中医 0-西医")
    private Integer chineseMedicine;


    @ApiModelProperty(value = "处方id" )
    private Long prescriptionId;

    @ApiModelProperty(value = "处方笺编号" )
    private String prescriptionNumber;

    @ApiModelProperty(value = "处方药品" )
    private String prescriptionDrug;

    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @ApiModelProperty(value = "创建时间（yyyy-MM-dd hh:mm）")
    private Date createAt;

    @ApiModelProperty(value = "病历类型 4-普通病历 7-带处方病历")
    private Integer caseType;

    @ApiModelProperty(value = "病历诊断列表【包含备注信息】")
    private List<DiagnosisRecomVO> diagnosisInfoList;
}
