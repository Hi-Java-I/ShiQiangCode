package com.drstrong.health.common.dto.prescription;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;


@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "推荐处方审核DTO", description = "推荐处方审核DTO")
@JsonIgnoreProperties(ignoreUnknown = true)
public class PrescriptionRecomAuditDTO implements Serializable {

    @ApiModelProperty("推荐处方ID")
    private Long prescriptionId;

    @ApiModelProperty("处方编码")
    @NotEmpty(message = "处方编码不能为空")
    private String prescriptionSn;

    @ApiModelProperty("1-协定方 2-推荐处方")
    private Integer prescriptionType;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("医生UCID")
    private Long ucDoctorId;

    @ApiModelProperty("审核类型(1:系统, 2:人工)")
    private Integer auditType;

    @ApiModelProperty("审核前状态(0:待审核,1:通过,2:不通过)")
    @Max(value = 2, message = "审核状态错误")
    @Min(value = 0, message = "审核状态错误")
    private Integer beforeAuditStatus;

    @ApiModelProperty("审核后状态(0:待审核,1:通过,2:不通过)")
    @Max(value = 2, message = "审核状态错误")
    @Min(value = 0, message = "审核状态错误")
    private Integer auditStatus;

    @ApiModelProperty("审核人角色")
    private String auditRole;

    @ApiModelProperty("审核人userId")
    private String auditUserId;

    @ApiModelProperty("审核人姓名")
    private String auditName;

    @ApiModelProperty("审核备注")
    private String remark;

    @ApiModelProperty(value = "操作人id")
    private Long operatorId;

    @ApiModelProperty(value = "操作人名称")
    private String operatorName;

}
