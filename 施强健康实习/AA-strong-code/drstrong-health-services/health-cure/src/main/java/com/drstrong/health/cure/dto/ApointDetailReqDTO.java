package com.drstrong.health.cure.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author wuheng
 * 预约挂号入参
 */
@Data
@ApiModel
@AllArgsConstructor
@NoArgsConstructor
public class ApointDetailReqDTO implements Serializable {

    private static final long serialVersionUID = 3363499039117069557L;

    @ApiModelProperty("号源序号")
    private String registrationNumber;
    @ApiModelProperty("排班ID")
    private String shiftScheduleId;
    @ApiModelProperty("时间段")
    private String visitTimeSlot;
    @ApiModelProperty("门诊就诊地点")
    private String visitLocation;
    @ApiModelProperty("预约凭证号/取号密码")
    private String appointmentTicketNumber;
    @ApiModelProperty("医院医生ID")
    private String hospitalDoctorId;
    @ApiModelProperty("患者pid")
    private String patientPid;
    @ApiModelProperty("二维码宽")
    private Integer imageWidth;
    @ApiModelProperty("二维码高")
    private Integer imageHeight;

}
