package com.drstrong.health.common.request.cure;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 预约记录查询参数
 *
 * @Author: zsy
 * @Date: 2024/12/5 13:48
 */
@Data
public class HospitalAppointmentRecordsRequest extends HospitalBaseRequest {
    @ApiModelProperty(value = "预约操作开始时间")
    private String appointmentStartTime;
    @ApiModelProperty(value = "预约操作结束时间")
    private String appointmentEndTime;
    @ApiModelProperty(value = "身份证")
    private String patientIdCard;
}
