package com.drstrong.health.user.dto.request.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ManuallyRegisterRequest {

    @ApiModelProperty("参与项目医生列表主键id")
    private Long id;


}
