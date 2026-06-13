package com.naiterui.ehp.bs.cms.modules.mall.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
public class OrderInfoVO implements Serializable {

    @ApiModelProperty(value = "订单ID")
    private String orderSn;

    @ApiModelProperty(value = "退款总额(元)")
    private BigDecimal salesPay;

    @ApiModelProperty(value = "退款时间")
    private Date refundAt;

    @ApiModelProperty(value = "商品总价")
    private BigDecimal totalAmount;

    @ApiModelProperty(value = "实付")
    private BigDecimal realPay;

    @ApiModelProperty(value = "邮费")
    private BigDecimal freight;

    @ApiModelProperty(value = "优惠券抵扣")
    private BigDecimal couponPay;

    @ApiModelProperty(value = "发货时间")
    private Date sendTime;

    @ApiModelProperty(value = "支付时间")
    private Date payTime;

    @ApiModelProperty(value = "创建时间")
    private Date createdAt;

    @ApiModelProperty(value = "订单状态：1:待付款,2:待审核,3:订单审核完成,4:库房分配完成,5:药店已接收,6:订单已发货,7:订单已签收,8:已取消")
    private String orderStatus;

    @ApiModelProperty(value = "物流单号")
    private String deliveryId;

}
