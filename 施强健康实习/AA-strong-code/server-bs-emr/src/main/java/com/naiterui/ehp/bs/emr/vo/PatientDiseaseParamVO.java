package com.naiterui.ehp.bs.emr.vo;

import org.springframework.validation.annotation.Validated;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.Date;
import java.util.List;

/**
 * @author gaoliangliang
 * @date 2019/9/6 11:26 上午
 * @since 1.0.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel("患者病情描述详情")
@Validated
public class PatientDiseaseParamVO {

    @ApiModelProperty(value = "患者ID")
    private Long patientId;
    @ApiModelProperty(value = "患者姓名")
    private String patientName;
    @ApiModelProperty(value = "患者年龄")
    private Integer patientAge;
    @ApiModelProperty(value = "患者年龄单位，周、个月、岁")
    private String patientAgeUnit;
    @ApiModelProperty(value = "患者性别，0:女，1:男，2:未知")
    private Integer patientGender;
    @ApiModelProperty(value = "医生ID")
    private Long doctorId;
    @ApiModelProperty(value = "线下问诊医生名")
    private String offlineDoctor;
    @ApiModelProperty(value = "线下问诊医院名")
    private String offlineHospital;
    @ApiModelProperty(value = "线下问诊科室名称")
    private String offlineDepartment;
    @ApiModelProperty(value = "线下问诊科室名称")
    private String offlineDiagnosis;
    @ApiModelProperty(value = "线下问诊病情描述")
    private String description;
    @ApiModelProperty(value = "就诊时间")
    private Date inquiryTime;
    @ApiModelProperty(value = "线下病历图片")
    private List<String> imgUrls;
}
