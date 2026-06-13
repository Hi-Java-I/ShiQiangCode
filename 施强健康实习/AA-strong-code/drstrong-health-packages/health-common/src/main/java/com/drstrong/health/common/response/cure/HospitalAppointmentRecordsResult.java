package com.drstrong.health.common.response.cure;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/12/5 15:14
 */
@Data
public class HospitalAppointmentRecordsResult {
    @ApiModelProperty(value = "预约记录")
    private List<HospitalAppointmentRecordsResponse> date;
    @ApiModelProperty(value = "返回信息")
    private HospitalResult result;
}
