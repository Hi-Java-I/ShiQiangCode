package com.drstrong.health.common.vo.workBench;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @Author zth
 * @Date 2025/01/27/9:42
 */
@Data
public class CompleteDetailAgainVO {
    @ApiModelProperty("预约单Id")
    private Long reserveId;
    @ApiModelProperty("患者名")
    private String patientName;
    @ApiModelProperty("预约时间")
    private String reserveDate;

    @ApiModelProperty("预约表创建人的角色")
    private Integer createdAccountType;

    @ApiModelProperty("复诊方式")
    private String sourceBusinessType;

    @ApiModelProperty("复诊方式名称")
    private String sourceBusinessTypeName;

    @ApiModelProperty("预约主键id")
    private String sourceBusinessId;

    @ApiModelProperty("核销时间")
    private String createdAt;

    @ApiModelProperty("预约来源")
    private Integer businessType;

    @ApiModelProperty("预约来源名称")
    private String businessTypeName;

    @ApiModelProperty("后续复诊时间")
    private String followUpReserveDates;
    @ApiModelProperty("患者id")
    private Long patientId;
    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;
    @ApiModelProperty("医生id")
    private Long doctorId;
    @ApiModelProperty("医生用户中心Id")
    private Long ucDoctorId;
}

