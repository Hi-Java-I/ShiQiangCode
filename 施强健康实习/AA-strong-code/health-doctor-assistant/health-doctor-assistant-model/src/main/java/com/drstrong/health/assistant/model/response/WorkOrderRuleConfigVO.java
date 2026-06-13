package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description WorkOrderRuleConfigVO
 * @since 2024/11/21
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderRuleConfigVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("工单类型")
    private Integer businessType;

    @ApiModelProperty("触达类型")
    private Integer accessType;

    @ApiModelProperty("触达内容")
    private String accessContent;

    @ApiModelProperty("条件规则")
    private String conditionCode;

    @ApiModelProperty("触达时机类型")
    private Integer accessOpportunityType;

    @ApiModelProperty("触达时机")
    private String accessOpportunityValue;

    @ApiModelProperty("使用状态")
    private Integer useState;

}
