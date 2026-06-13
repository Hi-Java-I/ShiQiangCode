package com.drstrong.health.common.request.cure;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 预约请求
 *
 * @Author: zsy
 * @Date: 2024/12/5 11:44
 */
@Data
public class HospitalAppointmentRequest extends HospitalBaseRequest implements Serializable {
    @ApiModelProperty(value = "医院患者PID")
    private String hospitalPatientId;
    @ApiModelProperty(value = "排班ID")
    private String shiftScheduleId;
    @ApiModelProperty(value = "号源序号")
    private String registrationNumber;
    @ApiModelProperty(value = "身份证")
    private String patientIdCard;
    @ApiModelProperty(value = "病人姓名")
    private String patientName;
    @ApiModelProperty(value = "出生日期 yyyy-MM-dd")
    private String birthDate;
    @ApiModelProperty(value = "性别")
    private String sex;
    @ApiModelProperty(value = "联系电话")
    private String phone;
    @ApiModelProperty(value = "预约就诊卡号")
    private String visitCardNumber;
}
