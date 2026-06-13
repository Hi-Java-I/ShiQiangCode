package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel("工单数")
public class WorkOrderCountVO implements Serializable {
    @ApiModelProperty("待处理工单数")
    private Integer pendingCount;

    @ApiModelProperty("处理中工单数")
    private Integer processingCount;

}
