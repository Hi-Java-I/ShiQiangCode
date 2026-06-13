package com.drstrong.health.user.dto.request.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class BacklogUpdateRequest {

    @ApiModelProperty(value = "主键id")
    private Long id;

    @ApiModelProperty(value = "0关闭 1开启")
    private Integer backlogFlag;
}
