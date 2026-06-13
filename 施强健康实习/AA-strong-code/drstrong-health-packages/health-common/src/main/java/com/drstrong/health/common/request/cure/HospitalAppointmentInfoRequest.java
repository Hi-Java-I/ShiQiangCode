package com.drstrong.health.common.request.cure;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: zsy
 * @Date: 2024/12/5 12:00
 */
@Data
public class HospitalAppointmentInfoRequest extends HospitalBaseRequest implements Serializable {
    @ApiModelProperty(value = "医院患者PID")
    private String hospitalPatientId;
    @ApiModelProperty(value = "排班ID")
    private String shiftScheduleId;
    @ApiModelProperty(value = "号源序号")
    private String registrationNumber;
    @ApiModelProperty(value = "身份证")
    private String patientIdCard;
}
