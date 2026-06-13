package com.drstrong.health.common.followup;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

@Accessors(chain = true)
@Data
public class FuPlanExecutionInfoVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "随访计划执行信息表ID", required = false)
    private Long fuPlanExecutionInfoId;

    @ApiModelProperty(value = "随访场景：1-电话 2-短信 3-随访量表 4-检查单 5-疗效跟踪 6-复诊提醒 7-满意度调查 8-用药指导 9-入院宣教 10-检查宣教 11-术前宣教", required = true)
    private Integer fuBusinessType;

//    @ApiModelProperty(value = "随访内容关联信息：疗效跟踪、检查单、复诊提醒直接文字, 量表传ids,示例：20,21", required = true)
//    private String fuBusinessInfo;

    @ApiModelProperty(value = "随访内容",required = true)
    private List<FollowupContentInfo> fuContentInfoList;

    @ApiModelProperty(value = "随访执行状态：0-待执行  1-执行中  2-执行失败  3- 执行成功(全部成功) 4-执行部分成功 5-不执行  6-取消执行", required = true)
    private Integer executionStatus;

//    @ApiModelProperty(value = "随访结果（json格式方便扩展）", required = true)
//    private String fuResultInfo;

//    @ApiModelProperty(value = "fuResultInfo 封装成类",required = true)
//    private List<FollowupContentInfo> fuContentInfoList;

//    @ApiModelProperty(value = "随访计划ID",required = true)
//    private Long followupPlanId;
//
//    @ApiModelProperty(value = "随访计划执行子表ID",required = true)
//    private Long planExecutionId;
//
//    @ApiModelProperty(value = "执行阶段  顺序",required = true)
//    private Integer fuSequence;
//
//    @ApiModelProperty(value = "执行类型：0-系统自动执行  1-任务形式",required = true)
//    private Integer executionType;
//
//    @ApiModelProperty(value = "发送随访途径 FuExecutionWayTypeEnum：1-电话 2-短信  3-公众号 4-小程序 5-app",required = true)
//    private Integer fuExecutionWay;
//
//    @ApiModelProperty(value = "随访结果（json格式方便扩展）：一般情况是关联业务id信息",required = true)
//    private String fuContentInfo;
//
//    @ApiModelProperty(value = "执行状态：0-待执行  1-执行中  2-执行失败  3- 执行成功",required = true)
//    private Integer executionStatus;
//
//    @ApiModelProperty(value = "实际执行时间",required = true)
//    private Date actualExecutionTime;

}
