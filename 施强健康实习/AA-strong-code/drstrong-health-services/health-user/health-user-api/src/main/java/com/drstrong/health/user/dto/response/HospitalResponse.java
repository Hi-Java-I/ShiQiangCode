package com.drstrong.health.user.dto.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: zsy
 * @Date: 2025/3/17 16:57
 */
@Data
public class HospitalResponse implements Serializable {
    @ApiModelProperty("医院id")
    private Integer id;
    @ApiModelProperty("医院名称")
    private String hospitalName;
}
