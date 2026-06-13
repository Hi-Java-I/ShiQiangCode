package com.drstrong.health.order.model.vo;

import com.drstrong.health.order.constants.enums.CanNotOrderReasonEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName: OrderConfirmVO
 * @Author:fant
 * @Description: 订单确认结果vo
 * @Date:Create in 13:55 2021/12/6
 * @version: v1.0
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel("订单确认结果")
public class OrderConfirmVO extends OrderBaseVO implements Serializable {
    private static final long serialVersionUID = 6342817352702056314L;

    @ApiModelProperty("是否可以下单否则，false：否（此订单没有一件商品符合购买条件），true：是（有符合购买条件的商品）")
    private Boolean isCanOrder;

    @ApiModelProperty("不可购买的健康辅助方列表")
    private List<CanNotHealthOrderProduct> canNotHealthOrderProductList;

    @ApiModelProperty("不可购买的自主选购商品列表")
    private List<CanNotOrderProduct> canNotOrderProductList;

    @Data
    public static class CanNotHealthOrderProduct implements Serializable {
        private static final long serialVersionUID = 1798393345565398570L;
        @ApiModelProperty("健康辅助方id")
        private Long healthId;

        @ApiModelProperty("不可购买商品列表")
        private List<CanNotOrderProduct> canNotOrderProducts;
    }


    @EqualsAndHashCode(callSuper = true)
    @Data
    @ApiModel("不可下单商品对象")
    public static class CanNotOrderProduct extends OrderStoreProductsVO.ProductVO implements Serializable {
        private static final long serialVersionUID = 7977923326773835806L;

        @ApiModelProperty("不可购买原因")
        private String canNotOrderReason;


        public void createWithReason(CanNotOrderReasonEnum canNotOrderReasonEnum, Long skuId) {
            this.canNotOrderReason = canNotOrderReasonEnum.getName();
            this.setSkuId(skuId);
        }
    }
}
