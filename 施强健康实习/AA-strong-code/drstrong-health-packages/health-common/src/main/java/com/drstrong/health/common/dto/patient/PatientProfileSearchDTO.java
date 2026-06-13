package com.drstrong.health.common.dto.patient;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@Accessors(chain = true)
@ApiModel("就诊人搜索请求类")
public class PatientProfileSearchDTO {

    @ApiModelProperty("患者id 如果传了patientId 和 ucPatientId 则优先 ucPatientId 忽略该字段")
    private Long patientId;

    @ApiModelProperty("患者账号ucId")
    private Long ucPatientId;

    @ApiModelProperty("医生账号ucID")
    private Long ucDoctorId;

//    @ApiModelProperty("患者ids")
//    private List<Long> patientIds;

    @ApiModelProperty("患者账号ucID")
    private List<Long> ucPatientIds;

    @ApiModelProperty("医生账号ucID")
    private List<Long> ucDoctorIds;

    @ApiModelProperty("搜索字段")
    private String patientProfileSearchKey;

    @ApiModelProperty("搜索字段")
    private Integer limit;

}