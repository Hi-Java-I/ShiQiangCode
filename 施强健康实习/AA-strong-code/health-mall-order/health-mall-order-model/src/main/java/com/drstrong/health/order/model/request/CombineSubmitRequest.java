package com.drstrong.health.order.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * @ClassName: CombineSubmitRequest
 * @Author:fant
 * @Description: 合并提交订单请求对象
 * @Date:Create in 20:42 2022/8/2
 * @version: v2.0
 */
@Data
public class CombineSubmitRequest implements Serializable {
    private static final long serialVersionUID = -4624591052828845778L;

    @ApiModelProperty(value = "购物车id")
    @NotNull(message = "购物车列表不能为空")
    private List<CombineConfirmRequest.CartItemRequest> cartItemList;

    /**
     * 收货地址Id
     */
    @ApiModelProperty(value = "收货地址ID")
    @NotNull(message = "收货地址不能为空")
    private Long shippingInfoId;
    /**
     * 支付方式
     */
    @ApiModelProperty(value = "支付方式  1:微信支付，3：支付宝支付 4：支付宝移动医保支付")
    private Integer payType;
    /**
     * 订单总价(分)
     */
    @ApiModelProperty(value = "订单总价(包含运费)")
    @NotNull(message = "订单总价不能为空")
    private Integer totalAmount;

    @ApiModelProperty(value = "用户Id",hidden = true)
    private Long userId;

    /**
     * v2.0新增字段：b2c订单总价(分)
     */
    @ApiModelProperty(value = "b2c订单总价(分)")
    private Integer b2cTotalAmount;



}
