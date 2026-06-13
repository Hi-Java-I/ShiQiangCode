package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class RelationWorkOrderInfoVO {

    @ApiModelProperty("工单id")
    private String id;

    @ApiModelProperty("工单业务类型")
    private Integer businessType;
}
