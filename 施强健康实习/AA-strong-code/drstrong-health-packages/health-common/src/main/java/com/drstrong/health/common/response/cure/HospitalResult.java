package com.drstrong.health.common.response.cure;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: zsy
 * @Date: 2024/12/5 14:48
 */
@Data
public class HospitalResult implements Serializable {
    @ApiModelProperty(value = "返回码")
    private Integer code;
    @ApiModelProperty(value = "返回信息")
    private String msg;
}
