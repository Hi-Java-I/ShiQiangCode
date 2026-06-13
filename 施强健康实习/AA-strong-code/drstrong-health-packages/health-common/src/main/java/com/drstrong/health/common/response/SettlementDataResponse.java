package com.drstrong.health.common.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;

@Accessors(chain = true)
@Data
public class SettlementDataResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "查询未结算订单")
    private Integer orderSettlement;

    @ApiModelProperty(value = "查询未结算售后 ")
    private Integer postSaleSettlement;

    @ApiModelProperty(value = "结算的订单")
    private List<String> orderSkuIncentivePolicyOrderSnList;

    @ApiModelProperty(value = "未结算的订单")
    private List<String> orderSkuIncentivePolicyPostsaleOrderSnList;

    @ApiModelProperty(value = "未结算的订单")
    private List<String> unSettlementOrderSnList;

    @ApiModelProperty(value = "未结算的售后")
    private List<String> unSettlementPostsaleOrderSnList;

    @ApiModelProperty(value = "未结算的售后单号ID")
    private List<Long> unSettlementPostsaleIdList;

}
