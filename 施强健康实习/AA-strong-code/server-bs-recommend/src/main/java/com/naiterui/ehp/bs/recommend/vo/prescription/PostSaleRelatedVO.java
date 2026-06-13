package com.naiterui.ehp.bs.recommend.vo.prescription;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
@Data
public class PostSaleRelatedVO implements Serializable {

    @ApiModelProperty(value = "售后编号")
    private String salesSn;

    @ApiModelProperty(value = "订单号" )
    private String orderSn;

    @ApiModelProperty(value = "售后原因选择字典 sales_selection")
    private  Integer salesSelection;

    @ApiModelProperty(value = "售后原因")
    private  String salesReason;

    @ApiModelProperty(value = "处方ID")
    private Long recomId;

    @ApiModelProperty(value = "skuNumber")
    private String skuNumber;

    @ApiModelProperty(value = "sku 名称")
    private String skuName;

    @ApiModelProperty(value = "数量")
    private BigDecimal quantity;

    @ApiModelProperty(value = "售价")
    private BigDecimal salePrice;

    @ApiModelProperty(value = "退货数量")
    private BigDecimal returnQuantity;

    @ApiModelProperty(value = "实退金额(退款金额)")
    private BigDecimal returnPrice;

    @ApiModelProperty(value = "应退金额")
    private BigDecimal shouldRefund;

    @ApiModelProperty(value = "实付")
    private BigDecimal realPay;

    @ApiModelProperty(value = "规格")
    private String specification;

    @ApiModelProperty("运费")
    private BigDecimal freight;

    @ApiModelProperty("退款运费")
    private BigDecimal refundFreight;
}
