package com.drstrong.health.common.dto.postsale;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author zzw
 */
@Data
public class PostSaleOrderItemDTO implements Serializable {

    private static final long serialVersionUID = -4533272945416126145L;

    @ApiModelProperty(value = "售后sku id")
    private Long skuId;

    @ApiModelProperty(value = "售价")
    private Integer salePrice;

    @ApiModelProperty(value = "退货数量")
    private BigDecimal returnQuantity;

    @ApiModelProperty(value = "退款金额")
    private Integer returnPrice;

    @ApiModelProperty(value = "sku名称")
    private String skuName;

    @ApiModelProperty(value = "处方id")
    private Long recomId;
}
