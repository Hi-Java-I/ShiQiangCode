package com.drstrong.health.cure.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author lx
 * @date 2022/12/13 11:47
 */
@Data
@ApiModel
public class MedicalGuideDTO {

    @ApiModelProperty("患者id")
    @NotNull(message = "患者id不能为空")
    private Long patientId;
}
