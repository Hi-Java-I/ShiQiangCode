package com.drstrong.health.assistant.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author liping
 * @since 2022/11/29
 */
@Data
public class CureReserveWorkOrderDTO {

    @ApiModelProperty(value = "订单号")
    private String reserveSn;

    @ApiModelProperty(value = "预约单id")
    private Long cureReserveId;

    @ApiModelProperty(value = "患者id")
    private Long patientId;

    @ApiModelProperty(value = "患者ucid")
    private Long ucPatientId;

    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    @ApiModelProperty(value = "医生id")
    private Long doctorId;

    @ApiModelProperty(value = "医生ucid")
    private Long ucDoctorId;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty("不同意/未确认用户类型")
    private Integer accountType;

    @ApiModelProperty("预约日期")
    private Date reserveDate;

    @ApiModelProperty(value = "复诊方式类型: 1-线上问诊 2-线下就诊")
    private Integer revisitType;

    @ApiModelProperty(value = "复诊提醒日期具体时间端: 0-未设置 1-上午 2-下午")
    private Integer reserveDateDetail;
}
