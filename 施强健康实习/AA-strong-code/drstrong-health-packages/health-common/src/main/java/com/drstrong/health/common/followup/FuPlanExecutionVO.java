package com.drstrong.health.common.followup;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Accessors(chain = true)
@Data
public class FuPlanExecutionVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "随访计划执行子表ID", required = false)
    private Long fuPlanExecutionId;

    @ApiModelProperty(value = "随访阶段名称", required = true)
    private String executionName;

    @ApiModelProperty(value = "执行阶段  顺序", required = true)
    private Integer fuSequence;

    @ApiModelProperty(value = "对应枚举类 FuReferenceTypeEnum：0-无 1-上次（seq-1） 2-入院 3-出院 ……", required = true)
    private Integer referenceType;

    @ApiModelProperty(value = "间隔时间", required = true)
    private String referenceGap;

    @ApiModelProperty(value = "计划执行时间", required = true)
    private Date plannedExecutionTime;

    @ApiModelProperty(value = "随访执行状态：0-待执行  1-执行中  2-执行失败  3- 执行成功(全部成功) 4-执行部分成功 5-不执行  6-取消执行", required = true)
    private Integer executionStatus;

    @ApiModelProperty(value = "实际执行时间", required = true)
    private Date actualExecutionTime;

    @ApiModelProperty(value = "随访执行信息列表", required = true)
    private List<FuPlanExecutionInfoVO> fuPlanExecutionInfoVOS;

    @ApiModelProperty(value = "是否可编辑：0-可编辑 1-不可编辑", required = true)
    private Integer editable;

    @ApiModelProperty(value = "随访推送状态：0：未推送   1：已推送  2：取消推送 3：不推送", required = true)
    private Integer pushStatus;

    @ApiModelProperty(value = "平台随访展示才需要用到该字段：疗效跟踪结果状态1：很好，2：良好，3：一般，4：不好，5：无回复", required = true)
    private Integer efficacyTrackingResult;

//    @ApiModelProperty(value = "随访计划id",required = true)
//    private Long fuFollowupPlanId;

//    @ApiModelProperty(value = "执行类型：0-系统自动执行  1-任务形式",required = true)
//    private Integer executionType;
//
//    @ApiModelProperty(value = "执行人身份：主体类型(AccountTypeEnum)：0-系统  1-患者 2-医生  3-BD 4-健管 5 合作医院 6 cms",required = true)
//    private Integer executionSubject;
//
//    @ApiModelProperty(value = "执行人ID",required = true)
//    private Long executionId;


}
