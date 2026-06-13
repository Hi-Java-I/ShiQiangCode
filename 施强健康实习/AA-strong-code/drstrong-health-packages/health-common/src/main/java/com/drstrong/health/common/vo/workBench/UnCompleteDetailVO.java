package com.drstrong.health.common.vo.workBench;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDate;

/**
 * @Author zth
 * @Date 2025/01/27/9:42
 */
@Data
public class UnCompleteDetailVO {
    @ApiModelProperty("预约单Id")
    private Long reserveId;
    @ApiModelProperty("患者名")
    private String patientName;
    @ApiModelProperty("预约时间")
    private String reserveDate;

    @ApiModelProperty("预约来源")
    private Integer businessType;

    @ApiModelProperty("预约来源名称")
    private String businessTypeName;

    @ApiModelProperty("预约表创建人的角色")
    private Integer createdAccountType;

    @ApiModelProperty("是否复诊提醒确认")
    private String conditionStatus;

    @ApiModelProperty("确认人id")
    private Long operatorId;

    @ApiModelProperty("确认角色")
    private Integer operatorRole;

    @ApiModelProperty("确认名称")
    private String operatorName;
    @ApiModelProperty("是否确认状态")
    private String confirmStatus;
    @ApiModelProperty("患者id")
    private Long patientId;
    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;
    @ApiModelProperty("医生id")
    private Long doctorId;
    @ApiModelProperty("医生用户中心Id")
    private Long ucDoctorId;
    @ApiModelProperty("工单id")
    private Long serverId;
    @ApiModelProperty("是否是bd工单")
    private Boolean bdWork;
    @ApiModelProperty("判断能否操作BD工单")
    private Boolean operateWork;
}
