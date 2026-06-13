package com.drstrong.health.common.followup;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author liping
 * @since 2023/7/13
 */
@Data
public class FollowUpPlanStageVO implements Serializable {

    @ApiModelProperty(value = "随访计划id", required = true)
    private Long id;

    @ApiModelProperty(value = "流程类型：1: 药品签收  2 中期回访 3 复诊提醒 4 用药结束回访 5 临观推送", required = true)
    private Integer flowType;

    @ApiModelProperty(value = "阶段名称",required = true)
    private String stageName;

    @ApiModelProperty(value = "推送状态",required = true)
    private String pushStatus;

    @ApiModelProperty(value = "推送状态",required = true)
    private Integer pushStatusCode;

    @ApiModelProperty(value = "随访时间",required = true)
    @JsonFormat(pattern= "yyyy-MM-dd",timezone = "GMT+8")
    private Date followDate;

    @ApiModelProperty(value = "随访结果",required = true)
    private String followResult;

    @ApiModelProperty(value = "编辑人id",required = true)
    private Long flowEditBy;

    @ApiModelProperty(value = "编辑人姓名",required = true)
    private String flowEditName;

    @ApiModelProperty(value = "编辑时间",required = true)
    private Date flowEditAt;

    @ApiModelProperty(value = "编辑人类型",required = true)
    private Integer flowEditByType;

    @ApiModelProperty(value = "工单id",required = true)
    private Long workOrderId;

    @ApiModelProperty(value = "评价时间",required = true)
    private Date cardEvaluateTime;

    @ApiModelProperty(value = "阶段详情",required = true)
    private List<FollowupContentInfo> stageDetailList;


}
