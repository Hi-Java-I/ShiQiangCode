package com.drstrong.health.common.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class RequireMedicationCycleDTO {

    @ApiModelProperty("联合处方编号")
    private String parentSn;

    @ApiModelProperty("用药周期结束时间")
    private Date medicationEndTime;
}
