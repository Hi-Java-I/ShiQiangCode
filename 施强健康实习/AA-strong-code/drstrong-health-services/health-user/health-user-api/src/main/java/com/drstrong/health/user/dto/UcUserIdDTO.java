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
@ApiModel("用户中心的用户ID传输类")
public class UcUserIdDTO {

    @ApiModelProperty("用户中心的患者用户id")
    private Long ucPatientId;

    @ApiModelProperty("患者关注的医院：海南医院传1，桐庐医院传2")
    private Integer agencyId;

    @ApiModelProperty("用户中心的医生用户id")
    private Long ucDoctorId;
}
