package com.drstrong.health.cure.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@ApiModel
public class DoctorChargeDTO {

    @ApiModelProperty("医生id")
    @NotNull(message = "医生id不能为空")
    private Long doctorId;

    @ApiModelProperty("诊费，以分为单位")
    @NotNull(message = "诊费不能为空")
    private Integer price;

    @ApiModelProperty("患者id")
    @NotEmpty(message = "患者id不能为空")
    private List<Long> patientIds;

}
