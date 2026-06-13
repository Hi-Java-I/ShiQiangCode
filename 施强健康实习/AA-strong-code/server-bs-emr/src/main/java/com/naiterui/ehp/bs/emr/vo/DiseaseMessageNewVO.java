package com.naiterui.ehp.bs.emr.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel("发送IM 消息VO")
@Validated
public class DiseaseMessageNewVO {

    @ApiModelProperty(value = "复诊预约ID")
    private Long reservedId;

    @ApiModelProperty(value = "复诊提醒类型: 1-线上问诊 2-线下就诊")
    private Integer revisitRemindType;

    @ApiModelProperty(value = "复诊日期 上午传 08:00:00  下午传 14:00:00")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date revisitRemindDate;

    @ApiModelProperty(value = "ID")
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

    @ApiModelProperty(value = "建档标志：0未建档 1已建档")
    private Integer archiveFlag;

    @ApiModelProperty(value = "跳转页面标志：0预病历 1线下病历")
    private Integer jumpFlag = 1;

}
