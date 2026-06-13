package com.drstrong.health.common.response.cure;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author: zsy
 * @Date: 2024/12/5 15:47
 */
@Data
public class HospitalCancelAppointmentResult {
    @ApiModelProperty(value = "返回信息")
    private HospitalResult result;
}
