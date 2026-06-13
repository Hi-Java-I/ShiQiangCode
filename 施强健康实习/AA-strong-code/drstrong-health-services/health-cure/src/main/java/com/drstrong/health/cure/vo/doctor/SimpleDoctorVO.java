package com.drstrong.health.cure.vo.doctor;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author lx
 * @date 2022/4/2 11:03
 */
@Data
@ApiModel
public class SimpleDoctorVO {

    @ApiModelProperty("医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty("医生旧id")
    private Long doctorId;

    @ApiModelProperty("医生姓名")
    private String doctorName;
}
