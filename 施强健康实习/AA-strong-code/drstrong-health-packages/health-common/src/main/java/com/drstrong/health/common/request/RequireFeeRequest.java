package com.drstrong.health.common.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RequireFeeRequest {

    @ApiModelProperty("原联合处方编码")
    private String originInstanceSn;

    @ApiModelProperty("场景 0正常开方 1续方")
    private Integer scene;

    @ApiModelProperty("医生ucId")
    private Long ucDoctorId;

    @ApiModelProperty("患者ucId")
    private Long ucPatientId;
}
