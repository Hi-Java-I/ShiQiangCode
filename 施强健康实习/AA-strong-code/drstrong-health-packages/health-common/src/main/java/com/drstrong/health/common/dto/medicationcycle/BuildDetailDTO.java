package com.drstrong.health.common.dto.medicationcycle;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@ApiModel("埋点中的buidlDetail")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BuildDetailDTO implements Serializable {

    private static final long serialVersionUID = -90067992216127711L;

    @ApiModelProperty("患者ucid")
    private Long ucPatientId;

    @ApiModelProperty("患者id")
    private Long patientId;

    @ApiModelProperty("医生ucid")
    private Long ucDoctorId;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("临观组id")
    private Long observationId;

    @ApiModelProperty("阶段id")
    private Long followPhaseId;

    @ApiModelProperty("skucode")
    private List<String> skuCode;

    @ApiModelProperty("阶段 2  3")
    private Integer phase;

    @ApiModelProperty(" 1线上 2线下")
    private Integer prescriptionOnline;

    @ApiModelProperty("项目id")
    private Long projectId;

    @ApiModelProperty("项目编码")
    private String projectCode;


}
