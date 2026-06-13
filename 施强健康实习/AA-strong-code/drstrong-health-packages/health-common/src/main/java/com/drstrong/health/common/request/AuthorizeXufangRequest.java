package com.drstrong.health.common.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class AuthorizeXufangRequest {

    @ApiModelProperty("自动续方开关 0关闭 1开启")
    private Integer automaticXufangFlag;
}
