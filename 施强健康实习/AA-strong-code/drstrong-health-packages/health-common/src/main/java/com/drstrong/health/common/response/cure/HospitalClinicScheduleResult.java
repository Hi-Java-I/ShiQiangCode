package com.drstrong.health.common.response.cure;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/12/5 15:13
 */
@Data
public class HospitalClinicScheduleResult {
    @ApiModelProperty(value = "排班信息")
    private List<HospitalClinicScheduleResponse> date;
    @ApiModelProperty(value = "返回信息")
    private HospitalResult result;
}
