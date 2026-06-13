package com.drstrong.health.user.vo.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ActivityRuleSimpleVO {


    @ApiModelProperty("发送规则")
    private String sendRuleDescription;

    @ApiModelProperty("量表id")
    private Long surveyId;

    @ApiModelProperty("量表名称")
    private String surveyName;

    @ApiModelProperty("量表地址")
    private String surveyUrl;

}
