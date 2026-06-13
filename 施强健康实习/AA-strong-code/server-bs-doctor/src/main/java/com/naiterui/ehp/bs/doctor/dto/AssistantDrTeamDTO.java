package com.naiterui.ehp.bs.doctor.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
public class AssistantDrTeamDTO {

    /**
     * 团队名称
     */
    @ApiModelProperty(value = "团队名称")
    private String teamName;

    /**
     * 团队名称
     */
    @ApiModelProperty(value = "团队类别 1 我加入的 2 未加入的")
    private Integer applyTeamType;
}
