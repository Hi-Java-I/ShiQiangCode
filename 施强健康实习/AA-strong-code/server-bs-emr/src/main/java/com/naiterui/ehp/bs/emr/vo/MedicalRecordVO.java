package com.naiterui.ehp.bs.emr.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bp.bo.emr.params.DiagnosisRecomBO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @author: zkp
 * @date: 2021/12/14
 */


@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "MedicalRecordVO", description = "病历VO")
public class MedicalRecordVO {

    @ApiModelProperty(value = "病历id")
    private String id;

    @ApiModelProperty(value = "患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty(value = "医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "科室")
    private String department;

    @ApiModelProperty(value = "患者姓名")
    private String name;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "0女1男2未知")
    private Integer gender;

    @ApiModelProperty(value = "年龄")
    private String age;

    @ApiModelProperty(value = "创建时间")
    private Date createAt;

    @ApiModelProperty(value = "诊断")
    private String diagnosis;

    @ApiModelProperty(value = "处方药品(返回前端使用)")
    private List<String> medicationNames;

    /**
     * 诊断相关信息
     */
    private List<DiagnosisRecomBO> diagnosisInfoList;

    @ApiModelProperty(value = "是否临观活动 1-是 0-否")
    private Integer isFollowup;

    @ApiModelProperty(value = "复诊提醒时间")
    private Date planEndDate;
}
