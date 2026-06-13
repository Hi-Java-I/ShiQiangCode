package com.drstrong.health.assistant.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;

@Data
@ApiModel("系统重新分配一条工单")
public class AllocateOneWorkOrderRequest {

    @ApiModelProperty(value = "医助的erpId", required = true)
    @NotEmpty(message = "erpId不能为空")
    private String erpId;

    @ApiModelProperty(value = "医助的userName", required = true)
    @NotEmpty(message = "userName不能为空")
    private String userName;

}
