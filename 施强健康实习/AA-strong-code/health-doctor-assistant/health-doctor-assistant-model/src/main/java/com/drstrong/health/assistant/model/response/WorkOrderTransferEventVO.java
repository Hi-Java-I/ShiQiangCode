package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class WorkOrderTransferEventVO {

    @ApiModelProperty("转交状态 0:成功 1:存在处理中工单失效")
    private Integer transferStatus = 0;

    @ApiModelProperty("处理中失效列表")
    private List<RelationWorkOrderInfoVO> doingInvalidIdList;

    @ApiModelProperty("失败列表")
    private List<String> failIdList;

    @ApiModelProperty("成功列表")
    private List<String> successIdList;
}
