package com.drstrong.health.order.model.request.order;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * @author huangpeng
 * @description 订单结算请求参数
 * @since 2023/10/30
 */
@ApiModel("订单结算请求参数")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderConfirmReq implements Serializable {

    private static final long serialVersionUID = 7599994731447432554L;

    @ApiModelProperty("购物车ID列表")
    @NotNull(message = "购物车ID列表不能为空")
    private List<Long> cartItemIdList;

    @ApiModelProperty("收货地址id（不传返回默认地址或者null,当为null时用户需要设置地址信息）")
    private Long shippingInfoId;

    @ApiModelProperty("订单来源:1-微信小程序,2-支付宝小程序")
    private Integer orderSourceType;

    @ApiModelProperty("是否合作医院扫码进入购买 0-否 1-是")
    private Integer whetherPartnerHospital = 0;

    @ApiModelProperty("合作医院id")
    private Long cooperationHospitalId;
}
