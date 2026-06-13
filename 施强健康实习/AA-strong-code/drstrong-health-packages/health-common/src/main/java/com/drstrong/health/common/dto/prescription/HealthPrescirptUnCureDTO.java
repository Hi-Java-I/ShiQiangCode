package com.drstrong.health.common.dto.prescription;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
@ApiModel(value = "单开健康辅助方无复诊日")
public class HealthPrescirptUnCureDTO {

    @ApiModelProperty(value = "uc患者id")
    private Long ucPatientId;

    @ApiModelProperty(value = "uc医生id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "健康辅助方id")
    private Long id;

    @ApiModelProperty(value = "创建时间")
    private Date createdAt;

    @ApiModelProperty(value = "是否有复诊日 0 存在  1 不存在")
    private Integer noCureReserve;
}
