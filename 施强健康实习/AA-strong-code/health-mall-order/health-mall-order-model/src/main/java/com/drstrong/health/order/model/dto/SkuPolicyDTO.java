package com.drstrong.health.order.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SkuPolicyDTO {

    @ApiModelProperty("政策主键ID")
    private String policyInfoOwnerId;

    @ApiModelProperty("来源编码")
    private String sourceCode;

    @ApiModelProperty("所属人ID")
    private String skuPolicyOwnerId;

    @ApiModelProperty("所属人类型")
    private Integer skuPolicyOwnerType;

    @ApiModelProperty("政策类型 1-固定奖励(单位:元),2-比例提成,3-无收益")
    private Integer skuPolicyType;

    @ApiModelProperty("政策值")
    private BigDecimal skuPolicyValue;

    @ApiModelProperty("计算维度")
    private String calculationDimensions;
}
