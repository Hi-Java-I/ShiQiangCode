package com.drstrong.health.common.response.patient;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;

/**
 * @Author: zsy
 * @Date: 2025/9/9 15:49
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class PatientCityResponse implements Serializable {

    private static final long serialVersionUID = 8568696998660998711L;

    @ApiModelProperty(value = "省市区id")
    private Long value;

    @ApiModelProperty(value = "省市区名称")
    private String label;

    @ApiModelProperty(value = "所有字节点集合")
    private List<PatientCityResponse> children;

}