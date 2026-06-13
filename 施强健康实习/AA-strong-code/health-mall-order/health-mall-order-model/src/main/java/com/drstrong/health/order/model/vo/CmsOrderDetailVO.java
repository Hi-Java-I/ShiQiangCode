package com.drstrong.health.order.model.vo;

import cn.hutool.core.collection.CollectionUtil;
import com.drstrong.health.order.constants.enums.OrderTypeEnum;
import com.drstrong.health.payment.model.response.his.PaymentHisPayDetailResponse;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@ApiModel("CMS订单明细")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CmsOrderDetailVO implements Serializable {
    private static final long serialVersionUID = 4498882551436892410L;

    @ApiModelProperty("订单编号")
    private String orderSn;

    @ApiModelProperty("父订单编号")
    private String parentOrderSn;

    @ApiModelProperty("订单类型")
    private Integer orderType;

    @ApiModelProperty("订单状态")
    private Integer orderStatus;

    @ApiModelProperty("订单状态名称")
    private String orderStatusName;

    @ApiModelProperty("订单子状态")
    private Integer orderSubStatus;

    @ApiModelProperty("CMS订单子状态名称")
    private String orderSubStatusName;

    @ApiModelProperty("订单类型")
    private String orderTypeName;

    @ApiModelProperty("下单用户ID")
    private Long userId;

    @ApiModelProperty("收货地址")
    private String receiverAddress;

    @ApiModelProperty("收货地址")
    private String receiverName;

    @ApiModelProperty("用户手机号")
    private String userPhone;

    @ApiModelProperty("店铺ID")
    private Long storeId;

    @ApiModelProperty("店铺")
    private String storeName;

    @ApiModelProperty("供应商Id")
    private Long supplierId;

    @ApiModelProperty("供应商名称")
    private String supplierName;

    @ApiModelProperty("订单创建时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderCreateTime;

    @ApiModelProperty("订单结束时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime completedTime;

    @ApiModelProperty("订单备注")
    private String orderRemark;

    @ApiModelProperty("药房点评")
    private String reviewContent;

    @ApiModelProperty("订单支付详情")
    private OrderPayInfo orderPayInfo;

    @ApiModelProperty("订单商品明细")
    private List<OrderProductInfo> orderProductInfoList;

    @ApiModelProperty("订单物流详情")
    private OrderLogisticInfo orderLogisticInfo;

    @ApiModelProperty("订单发票详情")
    private OrderInvoiceInfo orderInvoiceInfo;

    @ApiModelProperty("订单售后详情")
    private List<OrderPostsaleInfo> orderPostsaleInfoList;

    @ApiModelProperty("日志信息")
    private List<CmsOrderLogInfoVO> cmsOrderLogInfoVO;

    @ApiModelProperty("收货地址城市ID")
    private Long cityId;

    @ApiModelProperty("收货地址详情地址")
    private String detailAddress;

    @ApiModelProperty("发起售后方式 0:不允许发起售后,1:取消订单,2:发起售后")
    @Builder.Default
    private Integer addPostsaleChannel = CmsOrderInfoVO.POSTSALE_BUTTON_NONE;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("医生名称")
    private String doctorName;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("订单支付详情")
    public static class OrderPayInfo implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty("支付流水号")
        private String payTransactionId;

        @ApiModelProperty("支付方式")
        private Integer payType;

        @ApiModelProperty("支付方式")
        private String payTypeName;

        @ApiModelProperty("支付状态")
        private Integer payStatus;

        @ApiModelProperty("支付状态名称")
        private String payStatusName;

        @ApiModelProperty("支付时间")
        @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime paymentTime;

        @ApiModelProperty("收款渠道")
        private Integer payChannel;

        @ApiModelProperty("收款渠道名称")
        private String payChannelName;

        @ApiModelProperty("订单实付金额(元)[商品总价 + 邮费 - 优惠价]")
        private BigDecimal payTotalAmount;

        @ApiModelProperty("订单金额(元)[商品优惠前总价 + 邮费 ]")
        private BigDecimal orderTotalAmount;

        @ApiModelProperty("商品总价(元) 优惠前的")
        private BigDecimal productTotalAmount;

        @ApiModelProperty("配送费(元)")
        private BigDecimal deliveryAmount;

        @ApiModelProperty("优惠金额(元)")
        private BigDecimal discountAmount;

        @ApiModelProperty("医保支付明细")
        private List<PaymentHisPayDetailResponse> paymentHisPayDetail;

    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("订单商品详情")
    public static class OrderProductInfo implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty("购买渠道")
        private Integer buyWay;

        @ApiModelProperty("购买渠道")
        private String buyWayName;

        @ApiModelProperty("处方ID")
        private Long recommendId;

        @ApiModelProperty("处方编号")
        private String prescriptionSn;

        @ApiModelProperty("sku编号")
        private String skuCode;

        @ApiModelProperty("sku名称")
        private String skuName;

        @ApiModelProperty("规格")
        private String packValue;

        @ApiModelProperty("商品单价(元)")
        private BigDecimal productAmount;

        @ApiModelProperty("优惠金额(元)")
        private BigDecimal discountAmount;

        @ApiModelProperty("商品优惠信息")
        private String discountInfo;

        @ApiModelProperty("购买数量(中药g)")
        private BigDecimal quantity;

        @ApiModelProperty("商品总价(不包含优惠)")
        private BigDecimal productTotalAmount;

        @ApiModelProperty("实付金额(元)")
        private BigDecimal payAmount;

        @ApiModelProperty("医生ID")
        private Long doctorId;

        @ApiModelProperty("医生名称")
        private String doctorName;

        @ApiModelProperty("优惠总价(元)")
        private BigDecimal discountTotalAmount;

    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("订单物流详情")
    public static class OrderLogisticInfo implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty("物流公司名称")
        private String logisticsCompanyName;

        @ApiModelProperty("物流单号")
        private String deliveryId;

        @ApiModelProperty("发货时间")
        @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime deliveryTime;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("订单发票详情")
    public static class OrderInvoiceInfo implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty("开票状态")
        private Integer invoiceStatus;

        @ApiModelProperty("开票状态名称")
        private String invoiceStatusName;

        @ApiModelProperty("发票编号")
        private String invoiceNum;

        @ApiModelProperty("申请时间")
        @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime createdTime;

        @ApiModelProperty("开票时间")
        @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime issueTime;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("订单售后详情")
    public static class OrderPostsaleInfo implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty("售后编号")
        private String postsaleSn;

        @ApiModelProperty("联系人")
        private String receiverName;

        @ApiModelProperty("售后类型")
        private Integer postsaleType;

        @ApiModelProperty("售后类型名称")
        private String postsaleTypeName;

        @ApiModelProperty("应退金额(元)")
        private BigDecimal returnShouldAmount;

        @ApiModelProperty("实退金额(元)")
        private BigDecimal returnAmount;

        @ApiModelProperty("创建时间")
        @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime createdTime;

        @ApiModelProperty("退款时间")
        @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime refundTime;

        @ApiModelProperty("售后状态")
        private Integer postsaleStatus;

        @ApiModelProperty("售后状态名称")
        private String postsaleStatusName;
    }

    /**
     * 订单详情隐藏协定方明细
     */
    public void hideAgreementProductInfoList() {
        if (CollectionUtil.isEmpty(this.orderProductInfoList) || !OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode().equals(this.orderType)) {
            return;
        }
        for (OrderProductInfo orderProductInfo : this.orderProductInfoList) {
            orderProductInfo.setSkuCode(null);
            orderProductInfo.setSkuName(null);
            orderProductInfo.setPackValue(null);
            orderProductInfo.setProductAmount(null);
            orderProductInfo.setDiscountAmount(null);
            orderProductInfo.setQuantity(null);
            orderProductInfo.setProductTotalAmount(null);
            orderProductInfo.setPayAmount(null);
        }
    }

}
