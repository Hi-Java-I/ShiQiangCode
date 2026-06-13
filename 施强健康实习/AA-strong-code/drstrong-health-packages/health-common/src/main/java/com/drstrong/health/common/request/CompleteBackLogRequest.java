package com.drstrong.health.common.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CompleteBackLogRequest {

    @ApiModelProperty("续方id")
    private Long requireId;

}
