package com.drstrong.health.cure.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel
public class CureConsultDTO{

    @ApiModelProperty("群组id")
    private String groupId;

    @ApiModelProperty("问诊类型：问诊类型：0图文问诊、1音视频问诊")
    private Integer consultType;

    @ApiModelProperty("医生id")
    private String doctorId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("患者id")
    private String patientId;

    @ApiModelProperty("医生问诊配置ID")
    private Long consultConfigId = 1L;

    @ApiModelProperty("就诊人id")
    private Long patientProfileId;
}
