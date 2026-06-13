package com.drstrong.health.user.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zws
 */
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@ApiModel("根据id,姓名（真实姓名、昵称）获取ucUserID")
public class UcUserDTO {
    @ApiModelProperty("患者用户id")
    private Long patientId;

    @ApiModelProperty("医生用户id")
    private Long doctorId;

    @ApiModelProperty("患者姓名或昵称")
    private String patientName;

    @ApiModelProperty("医生姓名或昵称")
    private String doctorName;
}
