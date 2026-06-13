package com.drstrong.health.common.response.prescription;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author zth
 * @Date 2025/02/12/15:25
 */
@Data
public class PrescriptionJumpDetailsResponse {
    @ApiModelProperty("处方Id")
    private Long instanceId;
    @ApiModelProperty("处方类型")
    private Integer instanceType;
    @ApiModelProperty("关联父编号")
    private String parentSn;
    @ApiModelProperty("患者id")
    private Long patientId;
}
