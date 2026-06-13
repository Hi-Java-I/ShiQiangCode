package com.drstrong.health.order.model.request.invoice;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class ArDiscountItem implements Serializable {


    private static final long serialVersionUID = 3545116126571744645L;

    /**
     * 所属明细code
     */
    @ApiModelProperty("所属明细code")
    private String itemCode;

    /**
     * 折扣率
     */
    @ApiModelProperty("折扣率")
    private BigDecimal rate;

    /**
     * 折扣金额
     */
    @ApiModelProperty("折扣金额")
    private BigDecimal amount;

    /**
     * 税率
     */
    @ApiModelProperty("税率")
    private BigDecimal taxPercent;

    /**
     * 税额
     */
    @ApiModelProperty("税额")
    private BigDecimal tax;

    /**
     * 是否含税
     */
    @ApiModelProperty("是否含税")
    private Boolean taxIncluded;

    /**
     * CNY金额
     */
    @ApiModelProperty("CNY金额")
    private BigDecimal amountCny;

    /**
     * CNY税额
     */
    @ApiModelProperty("CNY税额")
    private BigDecimal taxCny;

    /**
     * 币种
     */
    @ApiModelProperty("币种")
    private String currency;
}
