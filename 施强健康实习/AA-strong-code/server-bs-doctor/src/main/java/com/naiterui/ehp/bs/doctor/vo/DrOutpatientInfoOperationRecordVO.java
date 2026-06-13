package com.naiterui.ehp.bs.doctor.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 医生门诊排班操作记录VO
 */
@Accessors(chain = true)
@Data
@ApiModel("医生门诊排班操作记录VO")
public class DrOutpatientInfoOperationRecordVO {

    @ApiModelProperty("操作记录 展示文案（已格式化）")
    private String formatOperationString;

    @ApiModelProperty("医生UCID")
    private Long ucDoctorId;

    @ApiModelProperty("操作类型")
    private String operation;

    @ApiModelProperty("操作人")
    private String operationName;

    @ApiModelProperty("操作人ucId")
    private String operationUcId;

    @ApiModelProperty("操作人角色")
    private Integer operationRole;

    @ApiModelProperty("操作时间")
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date operationTime;

}