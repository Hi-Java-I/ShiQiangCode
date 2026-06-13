package com.drstrong.health.user.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@ApiModel("辅助号绑定医生")
public class HelperBindDoctorDTO {

    @ApiModelProperty("辅助号用户中心id")
    private Long helperUcId;

    @ApiModelProperty("医生用户中心id")
    private Long doctorUcId;
}
