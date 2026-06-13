package com.drstrong.health.common.followup;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * @description: 自动创建随访计划 入参
 * @author: xushaohua
 * @date: 2022-3-31
 */
@Accessors(chain = true)
@Data
public class UpdateFollowupResultDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "随访类型标识：0-医生随访  1-临观随访 2-平台随访", required = true)
    private Integer followupType;

    @ApiModelProperty(value = "对于医生随访来说 传的是 fuPlanExecutionInfoId  平台和临观随访传followupFlowId", required = true)
    private Long fuPlanRelationId;

    @ApiModelProperty(value = "随访计划id", required = true)
    private FollowupContentInfo followupContentInfo;

}
