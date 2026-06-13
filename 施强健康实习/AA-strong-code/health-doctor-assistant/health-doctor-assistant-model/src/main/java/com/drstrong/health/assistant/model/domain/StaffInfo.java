package com.drstrong.health.assistant.model.domain;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Set;

@Data
@Accessors(chain = true)
public class StaffInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "用户中心ID")
    private Long userId;

    @ApiModelProperty(value = "ERP ID")
    private String erpId;

    @ApiModelProperty("dptIds")
    private Set<Long> dptIds;

    @ApiModelProperty(value = "管辖部门ID")
    private Set<Long> jurisdictionDeptIds;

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
    private Long dptId;

    @ApiModelProperty("jobId")
    private Long jobId;

    @ApiModelProperty("dptLevel")
    private Integer dptLevel;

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
