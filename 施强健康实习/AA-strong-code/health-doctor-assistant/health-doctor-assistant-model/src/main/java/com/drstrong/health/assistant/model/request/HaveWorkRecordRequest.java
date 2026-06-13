package com.drstrong.health.assistant.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("查询是否有工作痕迹")
public class HaveWorkRecordRequest {

    @ApiModelProperty(value = "工单id", required = true)
    private Long workOrderId;

    @ApiModelProperty(value = "健管用户中心ID", required = true)
    private Long ucUserId;

}
