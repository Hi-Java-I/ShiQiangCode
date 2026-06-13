package com.drstrong.health.common.vo.team;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/3/10
 */
@Data
@ApiModel("销售端-团队数据详情出参")
public class TeamDataInfoByAssistantResponse extends TeamDataByAssistantResponse {

    @ApiModelProperty(value = "团队名字")
    private String teamName;

    @ApiModelProperty(value = "团长名字")
    private String leaderName;

    @ApiModelProperty(value = "团队ID")
    private Long teamId;
}
