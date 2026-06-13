package com.drstrong.health.common.vo.team;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

@Data
@ApiModel("团队数据看板出参")
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class DoctorTeamDataInfoResponse {

    public static final int PERMISSION_MIN = 0;
    public static final int PERMISSION_MAX = 1;

    @ApiModelProperty(value = "团队数据看板具体指标")
    private List<TeamDataIndicatorsResponse> teamDataList;

    @ApiModelProperty(value = "团队ID")
    private Long teamId;

    @ApiModelProperty(value = "团队ID")
    private Long teamleaderId;

    @ApiModelProperty(value = "团队名称")
    private String teamName;

    @ApiModelProperty(value = "团队类型：1-普通医生团队 2-新医生团队")
    private Integer teamType;

    @ApiModelProperty(value = "权限：0-个人数据  1-团队数据")
    private Integer permission = 1;

}
