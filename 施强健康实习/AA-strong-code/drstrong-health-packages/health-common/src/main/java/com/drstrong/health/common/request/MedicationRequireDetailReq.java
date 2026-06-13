package com.drstrong.health.common.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class MedicationRequireDetailReq {

    @ApiModelProperty("求药id")
    private Long requireId;

    @ApiModelProperty("联合处方编号")
    private String prescriptionSn;
}
