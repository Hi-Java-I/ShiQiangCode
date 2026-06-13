package com.drstrong.health.common.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class DoctorTeamRequest implements Serializable {

    @ApiModelProperty(value = "当前页码")
    private Integer pageNo = 1;

    @ApiModelProperty(value = "每页条数")
    private Integer pageSize = 10;

    @ApiModelProperty(value = "团队ID")
    private List<Long> teamIds;

    @ApiModelProperty(value = "团长姓名")
    private String teamLeaderName;
}
