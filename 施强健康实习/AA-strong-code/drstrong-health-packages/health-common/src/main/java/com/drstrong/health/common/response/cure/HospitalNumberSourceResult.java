package com.drstrong.health.common.response.cure;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/12/5 15:13
 */
@Data
public class HospitalNumberSourceResult {
    @ApiModelProperty(value = "医院号源信息")
    private List<HospitalNumberSourceResponse> date;
    @ApiModelProperty(value = "返回信息")
    private HospitalResult result;
}
