package com.drstrong.health.user.vo.doctor;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 医生城市信息
 */
@Data
public class DoctorCityVO{

    @ApiModelProperty(value = "省市区id")
    private Long value;

    @ApiModelProperty(value = "省市区名称")
    private String label;

    @ApiModelProperty(value = "所有字节点集合")
    private List<DoctorCityVO> children;
}
