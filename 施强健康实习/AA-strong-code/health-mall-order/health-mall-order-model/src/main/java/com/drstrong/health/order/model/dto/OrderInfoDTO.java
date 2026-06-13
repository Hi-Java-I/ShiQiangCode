package com.drstrong.health.order.model.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @ClassName: OrderInfoDTO
 * @Author:fant
 * @Description: 订单
 * @Date:Create in 14:33 2022/8/22
 * @version: v2.0
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderInfoDTO implements Serializable {
    private static final long serialVersionUID = 8459048606671553768L;

    @ApiModelProperty(value = "订单id,一些老业务上需要,新业务请使用 orderSn")
    private Long orderId;

    @ApiModelProperty(value = "uc用户id")
    private Long ucUserId;

    @ApiModelProperty(value = "收货人名称")
    private String receiverName;

    @ApiModelProperty(value = "订单编号")
    private String orderSn;

    @ApiModelProperty(value = "处方id")
    private Long prescriptionId;

    @ApiModelProperty(value = "商品总价 -- 优惠后的价格")
    private BigDecimal totalAmount;

    @ApiModelProperty(value = "商品总价 -- 优惠前的价格，如果没有套餐等活动，可能为0")
    private BigDecimal originalTotalAmount;

    @ApiModelProperty(value = "实付")
    private BigDecimal realPay;

    @ApiModelProperty(value = "邮费")
    private BigDecimal freight;

    @ApiModelProperty(value = "优惠券抵扣")
    private BigDecimal couponPay;

    @ApiModelProperty(value = "发货时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date sendTime;

    @ApiModelProperty(value = "支付时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date payTime;

    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;


    @ApiModelProperty(value = "订单完成时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date completedTime;

    @ApiModelProperty(value = "订单状态：1：待支付，2：待发货；3.待收货；4:已完成；5：已取消")
    private Integer orderStatusCode;

    @ApiModelProperty(value = "订单子状态")
    private Integer orderSubStatusCode;

    @ApiModelProperty(value = "订单状态：1：待支付，2：待发货；3.待收货；4:已完成；5：已取消")
    private String orderStatus;

    @ApiModelProperty(value = "物流单号")
    private String deliveryId;

    @ApiModelProperty(value = "订单点评")
    private String reviewContent;

    @ApiModelProperty(value = "确认收货时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date receiverTime;
}
