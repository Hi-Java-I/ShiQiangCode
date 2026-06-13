package com.naiterui.ehp.bs.doctor.reponse;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/12/7 14:33
 */
@Data
public class CmsCityResponse {

    @ApiModelProperty(value = "省市区id")
    private Long value;

    @ApiModelProperty(value = "省市区名称")
    private String label;

    @ApiModelProperty(value = "所有字节点集合")
    private List<CmsCityResponse> children;
}
