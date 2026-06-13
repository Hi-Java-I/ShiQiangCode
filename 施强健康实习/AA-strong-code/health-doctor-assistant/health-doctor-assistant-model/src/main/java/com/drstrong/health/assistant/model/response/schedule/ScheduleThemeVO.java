package com.drstrong.health.assistant.model.response.schedule;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author lx
 * @date 2022/8/13 10:29
 */
@Data
@ApiModel("日程列表VO类")
public class ScheduleThemeVO {

    /**
     * 日程id
     */
    @ApiModelProperty("日程id")
    private Long id;

    /**
     * 日程主题名
     */
    @ApiModelProperty("日程主题名")
    private String scheduleThemeName;

    /**
     * 日程类型：0-手动新增日程，1-复诊提醒日程，2-预约单日程
     */
    @ApiModelProperty("日程类型")
    private Integer scheduleType;

    /**
     * 销售用户中心id
     */
    @ApiModelProperty("销售用户中心id")
    private Long bdUcId;

    /**
     * 医生id
     */
    @ApiModelProperty("医生id")
    private Long doctorId;

    /**
     * 医生用户中心id
     */
    @ApiModelProperty("医生用户中心id")
    private Long ucDoctorId;

    /**
     * 医生名
     */
    @ApiModelProperty("医生名")
    private String doctorName;

    /**
     * 患者id
     */
    @ApiModelProperty("患者id")
    private Long patientId;

    /**
     * 患者用户中心id
     */
    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    /**
     * 患者名
     */
    @ApiModelProperty("患者名")
    private String patientName;

    /**
     * 医患私聊群id
     */
    @ApiModelProperty("医患私聊群id")
    private String privateGroupId;

    /**
     * 日程时间，格式为yyyy-MM-dd HH:mm:ss
     */
    @ApiModelProperty("日程时间")
    private Date scheduleTime;

    /**
     * 有效状态：0-有效，1-失效
     */
    @ApiModelProperty("有效状态：0-有效，1-失效")
    private Integer scheduleEffective;
}
