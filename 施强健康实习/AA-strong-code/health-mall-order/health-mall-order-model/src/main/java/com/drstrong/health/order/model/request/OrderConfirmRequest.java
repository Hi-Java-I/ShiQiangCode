package com.drstrong.health.order.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName: OrderConfirmRequest
 * @Author:fant
 * @Description: 订单确认请求体
 * @Date:Create in 15:03 2021/12/2
 * @version: v1.0.0
 */
@Data
@ApiModel("订单确认请求体")
public class OrderConfirmRequest implements Serializable {
    private static final long serialVersionUID = 6579127104368388429L;

    @ApiModelProperty(value = "地址id",required = false)
    private Long shippingInfoId;

    @ApiModelProperty("订单确认请求列表")
    private List<ConfirmDetailRequest> confirmDetailRequestList;

    @ApiModel("确认明细对象")
    @Data
    public static class ConfirmDetailRequest implements Serializable {
        private static final long serialVersionUID = -3884980718909354110L;
        @ApiModelProperty("健康辅助方id")
        private Long healthId;

        @ApiModelProperty("购物车id")
        private Long shopCartId;

        @ApiModelProperty(value = "商品skuId",hidden = true)
        private Long skuId;

        @ApiModelProperty("商品skuCode")
        private String skuCode;

        @ApiModelProperty("购买数量")
        private Integer quantity;


    }
}
