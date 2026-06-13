package com.drstrong.health.user.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author xushaohua
 */
@Data
@ApiModel("根据医生id或者ucId查询医生信息")
public class DoctorInfosDTO {
    @ApiModelProperty("医生老id")
    private List<Long> doctorIds;

    @ApiModelProperty("医生用户中心id")
    private List<Long> ucDoctorIds;

}
