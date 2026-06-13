package com.naiterui.ehp.bs.cms.modules.recommend.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
public class PrescriptionRecomAuditBO {

    @ApiModelProperty(value = "审核记录ID")
    private Long auditId;

    @ApiModelProperty(value = "推荐处方表ID")
    private Long prescriptionId;

    @ApiModelProperty(value = "处方编码")
    private String prescriptionSn;

    @ApiModelProperty(value = "处方名称")
    private String prescriptionName;

    @ApiModelProperty(value = "1-西药推荐方 2-推荐协定方")
    private Integer prescriptionType;

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ApiModelProperty(value = "医生UCID")
    private Long ucDoctorId;

    @ApiModelProperty(value = "审核类型(1:系统, 2:人工)")
    private Integer auditType;

    @ApiModelProperty(value = "审核前状态(0:待审核,1:通过,2:不通过)")
    private Integer beforeAuditStatus;

    @ApiModelProperty(value = "审核后状态(0:待审核,1:通过,2:不通过)")
    private Integer auditStatus;

    @ApiModelProperty(value = "审核人角色")
    private String auditRole;

    @ApiModelProperty(value = "审核人userId")
    private String auditUserId;

    @ApiModelProperty(value = "审核人姓名")
    private String auditName;

    @ApiModelProperty(value = "审核备注")
    private String remark;

    @ApiModelProperty(value = "创建人")
    private String createdBy;

    @ApiModelProperty(value = "首次上架使用")
    private Boolean isFirstUse;
}