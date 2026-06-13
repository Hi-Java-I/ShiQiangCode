package com.drstrong.health.order.model.old;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @Auther: zkp
 * @Date: 2021/7/14
 */

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel(value = "MergeOrderParamVO", description = "合并下单请求参数")
public class MergeOrderParamVO {



    @NotNull(message = "购物车id")
    @ApiModelProperty(value = "购物车id , 分隔")
    private String cartItemIdStr;

    /**
     * 收货地址Id
     */
    @NotNull(message = "没有选择收货地址")
    @ApiModelProperty(value = "收货地址ID")
    private Long shippingInfoId;

    /**
     * 支付方式
     */
    @NotNull(message = "没有选择支付方式")
    @ApiModelProperty(value = "支付方式  1:微信支付")
    private Integer payType;

    /**
     * 订单总价(分)
     */
    @ApiModelProperty(value = "订单总价(分)")
    private Integer totalAmount;

    /**
     * 需要扣减的邮费
     */
    @ApiModelProperty(value = "扣减邮费(分)")
    private Integer deductionFreight;

    /**
     * 备注
     */
    @ApiModelProperty(value = "订单备注")
    private String remark;

    @ApiModelProperty(value = "用户id", hidden = true)
    private Long userId;

    @ApiModelProperty("是否支持医保支付: 0 不支持  1 支持")
    private Integer hisPayFlag = 0;
}
