package com.drstrong.health.order.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * @ClassName: CombineConfirmVO
 * @Author:fant
 * @Description: 合单确认接口VO
 * @Date:Create in 20:22 2022/8/2
 * @version: v2.0
 */
@ApiModel("合并确认订单vo对象")
@Data
public class CombineConfirmRequest implements Serializable {

    private static final long serialVersionUID = 7577794731447432554L;


    @ApiModelProperty("购物车列表信息")
    @NotNull(message = "购物车列表不能为空")
    private List<CartItemRequest> cartItemList;

    @ApiModelProperty("收货地址id（不传返回默认地址或者null,当为null时用户需要设置地址信息）")
    private Long shippingInfoId;



    @Data
    @ApiModel("购物车对象VO")
    public static class CartItemRequest implements Serializable {

        private static final long serialVersionUID = -2962471765557289794L;

        @ApiModelProperty("1:b2c购物车；2：商城购物车")
        private Integer type;

        @ApiModelProperty("购物车id")
        private Long cartItemId;

    }
}
