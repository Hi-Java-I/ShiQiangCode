package com.drstrong.health.order.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @ClassName: OperationOrderInfoVO
 * @Author:fant
 * @Description: 运营平台订单搜索列表子对象
 * @Date:Create in 20:52 2021/12/2
 * @version: v1.0
 */
@Data
@ApiModel("运营平台订单搜索列表子对象")
@Deprecated
public class CmsOrderBaseInfoVO implements Serializable {
    private static final long serialVersionUID = -7663201605128456189L;

    // 不允许发起售后
    public static int POSTSALE_BUTTON_NONE = 0;

    // 允许整单取消(通过取消订单的方式发起售后)
    public static int POSTSALE_BUTTON_DIRECT_ADD = 1;

    // 允许发起售后
    public static int POSTSALE_BUTTON_ADD = 2;

    // "2021-09-14"
    // 老B2C对于此前的订单不允许展示取消订单入口
    public static LocalDateTime OLD_DATA_TIME = LocalDateTime.of(2021, 9, 14, 0, 0);

    @ApiModelProperty("订单id,老的b2c数据才设值,新的订单统一使用 orderSn 字段")
    private Long orderId;

    @ApiModelProperty("订单编号")
    private String orderSn;

    @ApiModelProperty("父订单编号")
    private String parentOrderSn;

    @ApiModelProperty("用户id")
    private Long userId;

    @ApiModelProperty("收货人姓名")
    private String receiverName;

    @ApiModelProperty("商品总价")
    private BigDecimal totalAmount;

    @ApiModelProperty("配送费")
    private BigDecimal deliveryAmount;

    @ApiModelProperty("实付")
    private BigDecimal payTotalAmount;

    @ApiModelProperty("店铺ID")
    private Long storeId;

    @ApiModelProperty("店铺")
    private String storeName;

    @ApiModelProperty("供应商Id")
    private Long supplierId;

    @ApiModelProperty("供应商名称")
    private String supplierName;

    @ApiModelProperty("订单状态")
    private Integer orderStatus;

    @ApiModelProperty("老b2c系统中的订单状态,用于售后使用")
    private Integer oldOrderStatus;

    @ApiModelProperty("子订单状态")
    private Integer orderSubStatus;

    @ApiModelProperty("子订单状态名称")
    private String orderSubStatusName;

    @ApiModelProperty("发票状态")
    private Integer invoiceStatus;

    @ApiModelProperty("支付流水号")
    private String payTransactionId;

    @ApiModelProperty("收款渠道")
    private Integer payChannel;

    @ApiModelProperty("发起售后方式 0:不允许发起售后,1:取消订单,2:发起售后")
    private Integer addPostsaleChannel;

    @ApiModelProperty("订单创建时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderCreateTime;

    @ApiModelProperty("支付时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime paymentTime;

    @ApiModelProperty("发货时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deliveryTime;

    @ApiModelProperty("是否为老订单. true-b2c老中药订单  false-商城的中药订单")
    private Boolean oldOrderFlag;

    @ApiModelProperty("互联网医院 id")
    private Long agencyId;

    @ApiModelProperty("收货人手机号")
    private String userPhone;

    @ApiModelProperty("实退金额（元）")
    private BigDecimal returnPrice;

    @ApiModelProperty("退款时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime refundAt;

    @ApiModelProperty("业务 id,中药订单时为处方 id")
    private Long businessId;

    @ApiModelProperty("暂停审核原因")
    private String reason;
}
