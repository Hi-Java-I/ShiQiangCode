package com.drstrong.health.assistant.model.dto;

import com.drstrong.health.common.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Date;

@Data
public class ScheduleAddDTO {

    @ApiModelProperty("日程主题名")
    @NotNull(message = "日程名不能为空")
    private String scheduleThemeName;

    @ApiModelProperty("日程类型：0-手动新增日程，1-复诊提醒日程，2-预约单日程,3-签收工单日程")
    private Integer scheduleType;

    @ApiModelProperty("处方类型 0：线上 1：线下")
    private Integer prescriptionType;

    @ApiModelProperty("处方id")
    private Long prescriptionId;

    @ApiModelProperty("bdUcId")
    private Long bdUcId;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty("患者id")
    private Long patientId;

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("日程时间")
    @NotNull(message = "日程时间不能为空")
    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    private Date scheduleTime;

    @ApiModelProperty("用药提醒时间时间")
    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    private Date medicationEndTime;

    @ApiModelProperty("私聊id")
    private String privateGroupId;

    @ApiModelProperty("随访id")
    private Long followUpPlanId;
}
