package com.drstrong.health.order.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @author huangpeng
 * @description OrderStatusVO
 * @since 2024/1/3
 */
@Builder
@Data
public class OrderStatusVO {

    @ApiModelProperty(value = "订单ID")
    private Long orderId;

    @ApiModelProperty(value = "订单编号")
    private String orderSn;

    @ApiModelProperty(value = "订单状态")
    private Integer status;

    @ApiModelProperty(value = "订单子状态")
    private Integer subStatus;

    @ApiModelProperty(value = "订单前端展示状态 ")
    private Integer displayStatus;

    @ApiModelProperty(value = "订单前端展示状态描述 ")
    private String displayStatusDesc;

    @ApiModelProperty(value = "处方ID")
    private Long recomId;

    @ApiModelProperty(value = "订单创建时间")
    private Date createdAt;

    @ApiModelProperty("支付时间")
    private Date paymentAt;

    @ApiModelProperty(value = "处方编号")
    private List<String> businessSnList;
}
