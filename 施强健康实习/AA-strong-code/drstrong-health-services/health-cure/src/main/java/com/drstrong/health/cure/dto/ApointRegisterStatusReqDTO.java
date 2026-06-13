package com.drstrong.health.cure.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author wuheng
 * 预约状态查询入参
 */
@Data
@ApiModel
public class ApointRegisterStatusReqDTO implements Serializable {

    private static final long serialVersionUID = -7331107848024937978L;

    @ApiModelProperty("医院患者PID")
    private String hospitalPatientId;
    @ApiModelProperty("排班ID")
    private String shiftScheduleId;
    @ApiModelProperty("号源序号")
    private String registrationNumber;
    @ApiModelProperty("身份证")
    private String patientIdCard;
    @ApiModelProperty("医生ucUserId")
    private Long ucDoctorId;
    @ApiModelProperty("医生ID")
    private Long doctorId;
}
