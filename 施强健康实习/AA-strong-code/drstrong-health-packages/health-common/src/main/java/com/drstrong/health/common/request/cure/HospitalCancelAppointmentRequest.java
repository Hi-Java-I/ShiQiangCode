package com.drstrong.health.common.request.cure;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 取消预约请求
 *
 * @Author: zsy
 * @Date: 2024/12/5 12:03
 */
@Data
public class HospitalCancelAppointmentRequest extends HospitalBaseRequest implements Serializable {
    @ApiModelProperty(value = "医院患者PID")
    private String hospitalPatientId;
    @ApiModelProperty(value = "身份证")
    private String patientIdCard;
    @ApiModelProperty(value = "预约凭证号")
    private String appointmentTicketNumber;
}
