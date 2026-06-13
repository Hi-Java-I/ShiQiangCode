package com.drstrong.health.user.dto.request.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


@Data
public class ActivityFindRequest {

    @ApiModelProperty("projectIds 和 projectCodes 任选一个传入,都传默认按照projectId")
    private List<Long> projectIds;

    private List<String> projectCodes;

    @ApiModelProperty("0或不传默认 1cms需要医生组装返回")
    private Integer searchType;
}
