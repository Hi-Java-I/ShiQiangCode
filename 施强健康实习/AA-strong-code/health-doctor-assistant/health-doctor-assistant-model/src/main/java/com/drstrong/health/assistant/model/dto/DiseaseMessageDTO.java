package com.drstrong.health.assistant.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.validation.annotation.Validated;

import java.util.Date;

/**
 * @author liping
 * @since 2022/6/1
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel("发送IM 消息VO")
@Validated
public class DiseaseMessageDTO {

    @ApiModelProperty(value = "就医记录id")
    private String id;

    @ApiModelProperty(value = "患者ID")
    private Long patientId;
    @ApiModelProperty(value = "患者姓名")
    private String patientName;
    @ApiModelProperty(value = "患者年龄")
    private Integer patientAge;
    @ApiModelProperty(value = "患者年龄单位")
    private String patientAgeUnit;
    @ApiModelProperty(value = "患者性别，0:女，1:男，2:未知")
    private Integer patientGender;
    @ApiModelProperty(value = "医生ID")
    private Long doctorId;
    @ApiModelProperty(value = "科室ID")
    private Long departmentId;
    @ApiModelProperty(value = "科室名称")
    private String offlineDepartment;
    @ApiModelProperty(value = "就诊诊断")
    private String offlineDiagnosis;
    @ApiModelProperty(value = "病情描述")
    private String description;
    @ApiModelProperty(value = "就诊日期")
    private String inquiryTime;
    @ApiModelProperty(value = "线下病历图片")
    private String imgUrls;

    /**
     * 患者用户中心Id
     */
    @ApiModelProperty(value = "患者用户中心Id")
    private Long ucPatientId;

    /**
     * 医生用户中心Id
     */
    @ApiModelProperty(value = "医生用户中心Id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "创建时间")
    private Date createAt;

    @ApiModelProperty(value = "处方药品")
    private String medicationNames;

}
