package com.drstrong.health.common.vo.team;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author: 王健
 * @CreateTime: 2025-01-10
 */

@Data
@ApiModel("团队和团长基本信息")
public class TeamAndTeamLeadInfoResponse {
    @ApiModelProperty(value = "团长ID")
    private Long teamLeaderId;

    @ApiModelProperty(value = "医生团队ID")
    private Long teamId;

    @ApiModelProperty(value = "医生姓名")
    private String teamLeaderName;

    @ApiModelProperty(value = "医生团队姓名")
    private String teamName;
}
