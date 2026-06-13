package com.drstrong.health.common.response.cure;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author: zsy
 * @Date: 2024/12/5 15:14
 */
@Data
public class HospitalAppointmentInfoResult {
    @ApiModelProperty(value = "预约记录id")
    private String appointmentRecordId;
    @ApiModelProperty(value = "预约凭证号")
    private String appointmentTicketNumber;
    @ApiModelProperty(value = "门诊就诊时间")
    private String visitTime;
    @ApiModelProperty(value = "门诊就诊地点")
    private String visitLocation;
    @ApiModelProperty(value = "预约状态")
    private String appointmentState;
    @ApiModelProperty(value = "返回信息")
    private HospitalResult result;
}
