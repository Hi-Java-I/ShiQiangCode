package com.drstrong.health.order.model.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @ClassName: OrderConfirmVO
 * @Author:fant
 * @Description: 订单确认结果对象
 * @Date:Create in 15:45 2021/12/2
 * @version: v1.0
 */
@Data
@ApiModel("订单确认对象")
public class OrderBaseVO implements Serializable {
    private static final long serialVersionUID = -6350430520485858716L;

    @ApiModelProperty("订单编号")
    private String orderSn;

    @ApiModelProperty("订单状态")
    private Integer orderStatus;

    @ApiModelProperty("订单收货地址")
    private OrderAddressVO orderAddressVO;

    @NotEmpty(message = "订单商品列表不能为空")
    @ApiModelProperty("订单中的商品列表")
    private List<OrderStoreProductsVO> orderProductsList;

    @ApiModelProperty("订单备注")
    private String orderRemark;

    @ApiModelProperty("商品金额")
    private BigDecimal productTotalAmount;

    @ApiModelProperty("配送费")
    private BigDecimal deliveryAmount;

    @ApiModelProperty("配送方式:1物流配送")
    private Integer deliveryType;

    @ApiModelProperty("支付方式")
    private Integer payType;

    @ApiModelProperty("订单总金额")
    private BigDecimal totalAmount;

    @ApiModelProperty("订单时间")
    private LocalDateTime createAt;
}
