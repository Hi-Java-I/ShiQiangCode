package com.drstrong.health.common.response.cure;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 预约记录
 *
 * @Author: zsy
 * @Date: 2024/12/5 11:21
 */
@Data
public class HospitalAppointmentRecordsResponse implements Serializable {
    @ApiModelProperty(value = "科室名称")
    private String departmentName;
    @ApiModelProperty(value = "医生名称")
    private String doctorName;
    @ApiModelProperty(value = "门诊就诊时间")
    private String visitTime;
    @ApiModelProperty(value = "预约操作时间")
    private String appointmentTime;
    @ApiModelProperty(value = "上午下午")
    private String amPm;
    @ApiModelProperty(value = "预约凭证号")
    private String appointmentTicketNumber;
    @ApiModelProperty(value = "预约来源")
    private String appointmentSource;
    @ApiModelProperty(value = "预约状态")
    private String appointmentState;
}
