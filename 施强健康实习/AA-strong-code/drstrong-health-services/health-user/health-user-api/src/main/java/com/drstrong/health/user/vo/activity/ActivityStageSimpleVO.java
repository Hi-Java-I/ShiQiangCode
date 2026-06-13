package com.drstrong.health.user.vo.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class ActivityStageSimpleVO {


    @ApiModelProperty("阶段名称")
    private String stageName;

    @ApiModelProperty("发送时机类型")
    private Integer sendTimeType;

    @ApiModelProperty("发送时机名称")
    private String sendTimeTypeName;

    @ApiModelProperty("发送时间类型")
    private Integer timeType;

    @ApiModelProperty("发送时间名称")
    private String timeTypeName;

    @ApiModelProperty("发送时间数量")
    private Integer timeNum;

    @ApiModelProperty("规则信息")
    private List<ActivityRuleSimpleVO> activityRuleSimpleList;


}
