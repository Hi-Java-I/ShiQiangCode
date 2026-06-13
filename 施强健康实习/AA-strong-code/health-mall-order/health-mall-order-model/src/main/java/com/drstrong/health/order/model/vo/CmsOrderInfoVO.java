package com.drstrong.health.order.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author huangpeng
 * @description CmsOrderInfoVO
 * @since 2024/3/20
 */
@Data
@ApiModel("CMD订单列表对象VO")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CmsOrderInfoVO implements Serializable {

    private static final long serialVersionUID = -1L;

    /**
     * 不允许发起售后
     */
    public static int POSTSALE_BUTTON_NONE = 0;

    /**
     * 允许整单取消
     */
    public static int POSTSALE_BUTTON_DIRECT_ADD = 1;

    /**
     * 允许发起售后
     */
    public static int POSTSALE_BUTTON_ADD = 2;

    @ApiModelProperty("订单编号")
    private String orderSn;

    @ApiModelProperty("父订单编号")
    private String parentOrderSn;

    @ApiModelProperty("订单类型")
    private Integer orderType;

    @ApiModelProperty("订单类型")
    private String orderTypeName;

    @ApiModelProperty("处方ID(多个采用、分隔)")
    private String businessId;

    @ApiModelProperty("用户id")
    private Long userId;

    @ApiModelProperty("收货人姓名")
    private String receiverName;

    @ApiModelProperty("收货人手机号(脱敏)")
    private String receiverPhone;

    @ApiModelProperty("商品总价(元)")
    private BigDecimal productTotalAmount;

    @ApiModelProperty("配送费(元)")
    private BigDecimal deliveryAmount;

    @ApiModelProperty("优惠金额(元)")
    private BigDecimal discountAmount;

    @ApiModelProperty("实付(元)")
    private BigDecimal payTotalAmount;

    @ApiModelProperty("店铺ID")
    private Long storeId;

    @ApiModelProperty("店铺")
    private String storeName;

    @ApiModelProperty("供应商Id")
    private Long supplierId;

    @ApiModelProperty("供应商名称")
    private String supplierName;

    @ApiModelProperty("子订单状态")
    private Integer orderSubStatus;

    @ApiModelProperty("子订单状态名称")
    private String orderSubStatusName;

    @ApiModelProperty("发票状态")
    private Integer invoiceStatus;

    @ApiModelProperty("发票状态名称")
    private String invoiceStatusName;

    @ApiModelProperty("支付流水号")
    private String payTransactionId;

    @ApiModelProperty("收款渠道")
    private Integer payChannel;

    @ApiModelProperty("收款渠道名称")
    private String payChannelName;

    @ApiModelProperty("订单创建时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderCreateTime;

    @ApiModelProperty("支付时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime paymentTime;

    @ApiModelProperty("发货时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deliveryTime;

    @ApiModelProperty("实退金额(元)")
    private BigDecimal returnPrice;

    @ApiModelProperty("退款时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime refundTime;

    @ApiModelProperty("暂停审核原因")
    private String reason;

    @ApiModelProperty("发起售后方式 0:不允许发起售后,1:取消订单,2:发起售后")
    @Builder.Default
    private Integer addPostsaleChannel = POSTSALE_BUTTON_NONE;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("售后状态(0:待收货未退款,1:已收货待退款,2:已结束,3:已取消,4:待收货已退款,5:需报损) ")
    private String postsaleStatus;
}
