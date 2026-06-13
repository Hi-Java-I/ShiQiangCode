package com.drstrong.health.user.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@ApiModel("根据id获取用户信息  id分类型  新老id都有则优先取老id")
public class UserInfoDTO {

    @ApiModelProperty("患者id")
    private Long patientId;

    @ApiModelProperty("用户中心的医生用户id")
    private Long ucDoctorId;

    @ApiModelProperty("用户中心的医生用户id")
    private Long doctorId;

    @ApiModelProperty("医助用户中心的ids")
    private Set<Long> ucDoctorAssistantIds;
}
