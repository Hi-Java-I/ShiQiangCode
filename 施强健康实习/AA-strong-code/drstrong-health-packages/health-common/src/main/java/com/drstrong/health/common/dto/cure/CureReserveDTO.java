package com.drstrong.health.common.dto.cure;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

@Data
public class CureReserveDTO {

    @ApiModelProperty(value = "预约单id")
    private Long cureReserveId;

    @ApiModelProperty(value = "处方ID")
    private Long businessId;

    @ApiModelProperty(value = "预约单号")
    private String reserveSn;

    @ApiModelProperty(value = "预约日期")
    private LocalDateTime reserveDate;

    @ApiModelProperty(value = "预约单创建时间")
    private LocalDateTime createdAt;

    @ApiModelProperty(value = "预约单状态")
    private Integer reserveState;

    @ApiModelProperty(value = "预约单来源")
    private Integer businessSourceType;

    @ApiModelProperty(value = "业务id")
    private String businessSourceId;

    @ApiModelProperty("复诊方式类型: 1-线上问诊 2-线下就诊")
    private Integer revisitType;

    @ApiModelProperty("复诊日期具体时间段，1上午，2下午")
    private Integer reserveDateDetail;

    @ApiModelProperty(value = "用户中心患者ID")
    private Long ucPatientId;

    @ApiModelProperty(value = "患者ID")
    private Long patientId;

    @ApiModelProperty("用户中心医生ID")
    private Long ucDoctorId;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty(value = "复诊日期确认时间")
    private Date reserveDateConfirmTime;

    @ApiModelProperty(value = "医生确认结果：0-待确认，1-同意，2-不同意，3-健管沟通后同意")
    private Integer doctorConfirmType;

    @ApiModelProperty(value = "患者确认结果：0-待确认，1-同意，2-不同意，3-健管沟通后同意")
    private Integer patientConfirmType;

    @ApiModelProperty(value = "预约单创建人")
    private Integer createdAccountType;
}