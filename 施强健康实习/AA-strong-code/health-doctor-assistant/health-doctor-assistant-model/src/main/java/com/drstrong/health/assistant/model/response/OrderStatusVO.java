package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel("工单状态")
public class OrderStatusVO implements Serializable {

    @ApiModelProperty("工单状态 ：1：待分配 2 待处理 3 处理中 4 已完成 5 已过期")
    private Integer orderStatus;

    @ApiModelProperty("工单状态 ：1：待分配 2 待处理 3 处理中 4 已完成 5 已过期")
    private String orderStatusContent;
}
