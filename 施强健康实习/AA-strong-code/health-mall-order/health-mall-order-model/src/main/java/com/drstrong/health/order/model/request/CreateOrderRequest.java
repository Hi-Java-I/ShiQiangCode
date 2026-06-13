package com.drstrong.health.order.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
public class CreateOrderRequest implements Serializable {

    @ApiModelProperty(value = "收货地址ID")
    @NotNull(message = "收货地址不能为空")
    private Long shippingInfoId;

    @ApiModelProperty("购物车ID列表")
    @NotNull(message = "购物车ID列表不能为空")
    private List<Long> cartItemIdList;

    @ApiModelProperty(value = "支付方式:1-微信支付,3-支付宝支付,4-支付宝移动医保支付")
    @NotNull(message = "支付方式不能为空")
    private Integer payType;

    @ApiModelProperty(value = "订单总价(包含运费)")
    @NotNull(message = "订单总价不能为空")
    private Integer totalAmount;

}
