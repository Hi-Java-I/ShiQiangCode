package com.drstrong.health.assistant.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel("健管绩效相关请求")
public class PerformanceRequest {

    @ApiModelProperty(value = "工单id list", required = true)
    private List<Long> workOrderIdList;

    @ApiModelProperty(value = "是否更新积分", required = true)
    private Integer isUpdatePoints;

    @ApiModelProperty(value = "是否更新有效", required = true)
    private Integer isUpdateEffective;
}
