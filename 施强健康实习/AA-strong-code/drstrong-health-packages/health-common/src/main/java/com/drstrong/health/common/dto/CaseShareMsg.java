package com.drstrong.health.common.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class CaseShareMsg {
    @ApiModelProperty("医生端消息")
    private String msgTxt;
    @ApiModelProperty("治疗方案Id")
    private String prescriptionSn;
    @ApiModelProperty("分享病例Id")
    private Long caseInfoId;
    @ApiModelProperty("消息高亮部分")
    private String highLightMsg;
    @ApiModelProperty("团长名")
    private String teamLeaderName;
    @ApiModelProperty("团长头像")
    private String teamLeaderHeadUrl;
    @ApiModelProperty("回复文案")
    private String msgContent;

}
