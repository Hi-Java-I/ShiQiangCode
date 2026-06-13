package com.drstrong.health.common.response.ai;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @ClassName AiFollowupTaskSceneResponse
 * @Description
 * @Author xuchenkang
 * @Date 2025/10/18 14:43
 */
@Data
public class AiFollowupTaskSceneResponse implements Serializable {
    private static final long serialVersionUID = 202510181443523523L;
    @ApiModelProperty("订单号")
    private String reserveSn;
    @ApiModelProperty("预约单id")
    private Long cureReserveId;
    @ApiModelProperty("患者id")
    private Long patientId;
    @ApiModelProperty("患者ucid")
    private Long ucPatientId;
    @ApiModelProperty("患者姓名")
    private String patientName;
    @ApiModelProperty("医生id")
    private Long doctorId;
    @ApiModelProperty("医生ucid")
    private Long ucDoctorId;
    @ApiModelProperty("医生姓名")
    private String doctorName;
    @ApiModelProperty("不同意/未确认用户类型")
    private Integer accountType;
    @ApiModelProperty("预约日期")
    private Date reserveDate;
    @ApiModelProperty("复诊方式类型: 1-线上问诊 2-线下就诊")
    private Integer revisitType;
    @ApiModelProperty("复诊提醒日期具体时间端: 0-未设置 1-上午 2-下午")
    private Integer reserveDateDetail;

}
