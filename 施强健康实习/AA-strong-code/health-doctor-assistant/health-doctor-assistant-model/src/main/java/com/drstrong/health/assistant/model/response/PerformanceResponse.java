package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel("健管绩效相关")
public class PerformanceResponse {

    @ApiModelProperty(value = "工单", required = true)
    private Long workOrderId;

    @ApiModelProperty(value = "积分", required = true)
    private Integer points = 0;

    @ApiModelProperty(value = "是否有效", required = true)
    private Integer effective = 0;

}
