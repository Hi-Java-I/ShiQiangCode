package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Set;

/**
 * @author huangpeng
 * @description WorkOrderResp
 * @since 2024/4/16
 */
@Data
public class WorkOrderResp implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("工单ID列表")
    private Set<Long> workOrderIds;

    @ApiModelProperty("工单业务类型列表")
    private Set<Integer> workOrderBusinessTypes;
}