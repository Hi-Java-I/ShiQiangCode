package com.drstrong.health.assistant.model.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class BdInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "BD的用户中心ID")
    private Long userId;

    @ApiModelProperty(value = "BD的ERP ID")
    private String bdErpId;

    @ApiModelProperty(value = "BD姓名")
    private String bdName;

    @ApiModelProperty(value = "BD宣广处")
    private String dptName;

    @ApiModelProperty("分公司")
    private String branchOfficeName;

    @ApiModelProperty(value = "大区")
    private String majorAreaName;

    @ApiModelProperty("jobName")
    private String jobName;

    @ApiModelProperty("companyName")
    private String companyName;

    @ApiModelProperty("companyId")
    private String companyId;

    @ApiModelProperty("dptId")
    private String dptId;

    @ApiModelProperty("jobId")
    private String jobId;

    @ApiModelProperty("dptLevel")
    private String dptLevel;

    @ApiModelProperty("staffSn")
    private String staffSn;

    @ApiModelProperty("trueName")
    private String trueName;

    @ApiModelProperty("leaveDate")
    private String leaveDate;

    @ApiModelProperty("regularDate")
    private String regularDate;

    @ApiModelProperty("hireDate")
    private String hireDate;

    @ApiModelProperty("stuffState")
    private String stuffState;

    @ApiModelProperty("flag")
    private String flag;

    @ApiModelProperty("isMain")
    private String isMain;

    @ApiModelProperty("majorAreaId")
    private String majorAreaId;

    @ApiModelProperty("branchOfficeId")
    private String branchOfficeId;

    @ApiModelProperty("broadcastingId")
    private String broadcastingId;

    @ApiModelProperty("broadcastingName")
    private String broadcastingName;


}
