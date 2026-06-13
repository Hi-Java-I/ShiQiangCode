package com.drstrong.health.common.vo.team;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class TeamDataIndicatorsDetailResponse {

    @ApiModelProperty(value = "排序ID  可以取dr_team_member表的id")
    private Long sortId;

    @ApiModelProperty(value = "团员ID")
    private Long memberId;

    @ApiModelProperty(value = "角色")
    private Integer role;

    @ApiModelProperty(value = "角色")
    private String roleName;

    @ApiModelProperty(value = "团员名")
    private String memberName;

    @ApiModelProperty(value = "团员头像")
    private String headImage;

    @ApiModelProperty(value = "指标值")
    private BigDecimal indicatorsValue = BigDecimal.ZERO;

}
