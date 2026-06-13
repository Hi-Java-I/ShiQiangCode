package com.drstrong.health.assistant.model.response;

import com.drstrong.health.common.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @Author: zsy
 * @Date: 2024/9/20 18:07
 */
@Data
@ApiModel(description = "优秀案例详情")
public class ExcellentCaseRemoteVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "优秀案例ID")
    private Long excellentCaseId;

    @ApiModelProperty(value = "优秀案例的用户角色类型")
    private Integer excellentUserRoleType;

    @ApiModelProperty(value = "工单ID")
    private Long workOrderId;

    @ApiModelProperty(value = "工单类型")
    private Integer workOrderType;

    @ApiModelProperty(value = "工单类型")
    private String workOrderTypeName;

    @ApiModelProperty("健管名")
    private String daName;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "患者名")
    private String patientName;

    @ApiModelProperty(value = "医生对应BD名 BD名（快照）")
    private String bdName;

    @ApiModelProperty(value = "BD宣广处（快照）")
    private String dptName;

    @ApiModelProperty(value = "BD分公司（快照）")
    private String branchCompanyName;

    @ApiModelProperty(value = "大区（快照）")
    private String majorAreaName;

    @ApiModelProperty(value = "优秀案例背景")
    private String caseBackground;

    @ApiModelProperty(value = "优秀案例内容")
    private String caseContent;

    @ApiModelProperty(value = "优秀案例结果")
    private String caseResult;

    @ApiModelProperty(value = "优秀案例价值")
    private String caseValue;

    @ApiModelProperty(value = "审核状态 0-待审核 1-审核中 2-审核通过 3-审核不通过")
    private Integer auditStatus;

    @ApiModelProperty(value = "审核状态 0-待审核 1-审核中 2-审核通过 3-审核不通过")
    private String auditStatusValue;

    @ApiModelProperty(value = "审核备注")
    private String auditRemarks;

    @ApiModelProperty(value = "审核时间")
    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    @DateTimeFormat(pattern = DateUtil.DATE_TIME_FORMAT)
    private Date auditTime;

    @ApiModelProperty(value = "上传时间-创建时间")
    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    @DateTimeFormat(pattern = DateUtil.DATE_TIME_FORMAT)
    private Date createdAt;

    @ApiModelProperty(value = "创建人ID")
    private Long createdBy;

    @ApiModelProperty(value = "上传人-创建人姓名")
    private String createdByName;

    @ApiModelProperty("患者姓名")
    private String ucPatientName;

    @ApiModelProperty("患者ucId")
    private Long ucPatientId;

    @ApiModelProperty("医患群组id")
    private String doctorPatientGroupId;

    @ApiModelProperty("患者私聊群组id")
    private String assistantPatientGroupId;

    @ApiModelProperty("医生私聊群组id")
    private String assistantDoctorGroupId;

    @ApiModelProperty("导诊群id")
    private String guideConsultGroupId;

    @ApiModelProperty("优秀案例复制模板")
    private String ExcellentCaseCopyPrint;
}
