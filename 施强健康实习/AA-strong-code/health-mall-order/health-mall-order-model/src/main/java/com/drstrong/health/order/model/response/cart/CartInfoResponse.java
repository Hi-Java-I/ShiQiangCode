package com.drstrong.health.order.model.response.cart;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liuyi
 */
@Data
public class CartInfoResponse {

    @ApiModelProperty("购物车id")
    private Long id;

    @ApiModelProperty("用户id")
    private Long userId;

    @ApiModelProperty("业务id")
    private Long businessId;

    @ApiModelProperty("业务类型")
    private Integer businessType;

    @ApiModelProperty("购买商品数量")
    private Integer byCount;
}
