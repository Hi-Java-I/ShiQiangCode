package com.drstrong.health.order.model.entity;

import com.drstrong.health.order.utils.*;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * @author huangpeng
 * @description OrderInfoMongoDO 订单mongo宽表
 * @since 2024/1/31
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document("order_detail_info")
public class OrderInfoMongoDO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    private ObjectId id;

    private OrderMongoDO orderBaseInfo;

    private List<OrderItemMongoDO> orderItemList;

    private List<OrderSkuIncentivePolicyMongoDO> orderSkuIncentivePolicyMongoDOList;

    private OrderReceiverMongoDO orderReceiverInfoMongo;

    private LogisticsOrderMongoDO logisticsOrderMongoDO;

    private List<OrderInvoiceMongoDO> orderInvoiceMongoDOList;

    private List<PostsaleMongoDO> postsaleMongoDOList;

    private List<PostsaleItemMongoDO> postsaleItemMongoDOList;


    /**
     * 是否删除：0：正常 1：删除
     */
    private Boolean delFlag;

    /**
     * 对应 oms_order 表的订单数据,字段相匹配
     */
    @Data
    public static class OrderMongoDO implements Serializable {

        private static final long serialVersionUID = 1L;

        private Long id;

        private String orderSn;

        private String parentOrderSn;

        private Long userId;

        private Long storeId;

        private Long supplierId;

        private Integer orderStatus;

        private Integer orderSubStatus;

        private Integer payType;

        private Integer payStatus;

        private String payTransactionId;

        private Integer payChannel;

        private Integer deliveryType;

        private Integer orderType;

        private Integer sourceType;

        private Boolean hasDiscount;

        private Integer payTotalAmount;

        private Integer deliveryAmount;

        private Integer productTotalAmount;

        private Integer originalTotalAmount;

        private Boolean needInvoice;

        private String remark;

        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime paymentTime;

        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime deliveryTime;

        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime receiverTime;

        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime completedTime;

        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime createdAt;

        private Long createdBy;

        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime changedAt;

        private Long changedBy;

        private Boolean delFlag;

        private Boolean patientDelFlag;

        private String reviewContent;
    }

    /**
     * 对应 oms_order_sku_incentive_policy 表的订单数据,字段相匹配
     */
    @Data
    public static class OrderSkuIncentivePolicyMongoDO implements Serializable {

        private static final long serialVersionUID = 1L;

        private Long id;

        private String orderSn;

        private String serialNumber;

        private String businessId;

        private String businessType;

        private String sourceType;

        private String sourceCode;

        private BigDecimal quantity;

        private String skuCode;

        private Integer skuNum;

        private Integer oneSkuPayAmount;

        private Integer payAmount;

        /**
         * 【新收费模式新增】新药费价格(总价)(分)
         */
        private BigDecimal medicineFee;

        /**
         * 【新收费模式新增】政策费用(总价)(分)
         */
        private BigDecimal policyFee;

        /**
         * 【新收费模式新增】服务取整费用(总价)(分)
         */
        private BigDecimal serviceRoundOffFee;

        /**
         * 【新收费模式新增】医生自设费用(总价)(分)
         */
        private BigDecimal doctorSelfSetFee;

        private BigDecimal returnQuantity;

        private Integer returnPrice;

        /**
         * 【新收费模式新增】新药费退款费用(总价)(分)
         */
        private BigDecimal medicineRefund;

        /**
         * 【新收费模式新增】政策退款费用(总价)(分)
         */
        private BigDecimal ploicyRefund;

        /**
         * 【新收费模式新增】服务取整退款费用(总价)(分)
         */
        private BigDecimal serviceRoundOffRefund;

        /**
         * 【新收费模式新增】医生自设退款费用(总价)(分)
         */
        private BigDecimal doctorSelfSetRefund;

        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime createdAt;

        private Long createdBy;

        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime changedAt;

        private Long changedBy;

        private Boolean delFlag;
    }

    /**
     * 对应 oms_order_item 表的订单数据,字段相匹配
     */
    @Data
    public static class OrderItemMongoDO implements Serializable {

        private static final long serialVersionUID = 1L;

        private Long id;

        private String orderSn;

        private Integer buyWay;

        private Long doctorId;

        private Long storeId;

        private Long supplierId;

        private Long skuId;

        private String skuCode;

        private String skuName;

        private Integer productType;

        private String masterImageUrl;

        private Long productId;

        private String spuCode;

        private String productName;

        private Integer productAmount;

        private Integer payAmount;

        /**
         * 【新收费模式新增】单个商品优惠后的店铺价格(分)
         */
        private Integer productPreferentialPrice;

        /**
         * 【新收费模式新增】新药费单价(分)
         */
        private Integer medicineFee;

        private Integer oneSkuPayAmount;

        private String packValue;

        private Boolean hasDiscount = Boolean.FALSE;

        private Integer quantity;

        private Integer purchasePrice;

        private Long productCategoryId;

        private Integer commAttribute;

        @JsonSerialize(using = LabelDetailSerializer.class)
        @JsonDeserialize(using = LabelDetailDeserialize.class)
        private List<OrderItemDO.SkuLabelInfo> labelDetail;

        @JsonSerialize(using = DiscountInfoSerializer.class)
        @JsonDeserialize(using = DiscountInfoDeserialize.class)
        private OrderItemDO.OrderDiscountInfo discountInfo;

        @JsonSerialize(using = IncentivePolicyInfoSerializer.class)
        @JsonDeserialize(using = IncentivePolicyInfoDeserialize.class)
        private List<OrderItemDO.SkuIncentivePolicyInfo> incentivePolicyInfo;

        private Long businessId;

        private String businessSn;

        private Integer businessType;

        private Integer rx;

        private Integer medicineAttributeId;

        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime createdAt;

        private Long createdBy;

        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime changedAt;

        private Long changedBy;

        private Boolean delFlag;

    }

    /**
     * 对应 oms_order_receiver 表的订单数据,字段相匹配
     */
    @Data
    public static class OrderReceiverMongoDO implements Serializable {

        private static final long serialVersionUID = 1L;

        private Long id;

        private String orderSn;

        private Integer orderType;

        private Long shippingInfoId;

        private String receiverName;

        private String phone;

        private String postCode;

        private String province;

        private Long cityId;

        private String city;

        private String county;

        private String detailAddress;

        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime createdAt;

        private Long createdBy;

        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime changedAt;

        private Long changedBy;

        private Boolean delFlag;
    }

    /**
     * 对应 oms_order_invoice 表的订单数据,字段相匹配
     */
    @Data
    public static class OrderInvoiceMongoDO implements Serializable {

        private static final long serialVersionUID = 1L;

        private Long id;

        private Long orderId;

        private String orderSn;

        private String nuonuoOrderSn;

        private Integer invoiceAmount;

        private Long userId;

        private String userName;

        private String buyerName;

        private String userPhone;

        private Integer invoiceType;

        private Integer invoiceStatus;

        private String invoiceTitle;

        private String invoiceTaxNo;

        private String buyerTel;

        private String buyerAddress;

        private String buyerAccount;

        private String applyResultMsg;

        private String resultMsg;

        private String applyUrl;

        private String resultUrl;

        private String invoiceCode;

        private String invoiceNum;

        private String invoiceSerialNum;

        private String invoiceFileUrl;

        private Integer expireStatus;

        private Date issueTime;

        private Integer invoiceTitleType;

        private String receiveEmail;

        private String businessAddress;

        private String businessPhone;

        private String accountOpenBank;

        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime createdAt;

        private String createdBy;

        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime changedAt;

        private String changedBy;

        private Integer delFlag;
    }

    /**
     * 对应 oms_logistics_order 表的订单数据,字段相匹配
     */
    @Data
    public static class LogisticsOrderMongoDO implements Serializable {

        private static final long serialVersionUID = 1L;

        private Long id;

        private Long orderId;

        private String orderSn;

        private Long logisticsCompanyId;

        private String logisticsCompanyName;

        private String deliveryId;

        private Integer routeStatus;

        private Integer logisticsType;

        private Integer logisticsStatus;

        private String remark;

        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime createdAt;

        private String createdBy;

        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime changedAt;

        private String changedBy;

        private Integer delFlag;
    }

    /**
     * 对应 mall_postsale_order 表的订单数据,字段相匹配
     */
    @Data
    public static class PostsaleMongoDO implements Serializable {

        private static final long serialVersionUID = 1L;

        private Long id;

        private String postsaleSn;

        private String combineOrderSn;

        private String orderSn;

        private Integer orderType;

        private String parentOrderSn;

        private Long storeId;

        private Long supplierId;

        private Integer orderSubStatus;

        private Integer postsaleStatus;

        private Integer postsaleType;

        private Integer returnPrice;

        private Integer returnShould;

        private Integer freightReal;

        private Integer freightReturn;

        private Integer freightShould;

        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime refundAt;

        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime returnedAt;

        private Integer refundMethod;

        private String receiver;

        private String phone;

        private String handleUserName;

        private Long startReason;

        private Long cancelReason;

        private String payTransactionId;

        private Integer payType;

        private Integer payChannel;

        private Integer returnQuantityChanged;

        private Integer zbCallbackConfirmFlag;

        private Long eSalesId;

        private Integer version;

        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime createdAt;

        private Long createdBy;

        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime changedAt;

        private Long changedBy;

        private Integer delFlag;
    }

    /**
     * 对应 mall_postsale_order_item 表的订单数据,字段相匹配
     */
    @Data
    public static class PostsaleItemMongoDO implements Serializable {

        private static final long serialVersionUID = 1L;

        private Long id;

        private Long postsaleId;

        private Integer productType;

        private Long skuId;

        private String skuName;

        private String skuCode;

        private String packValue;

        private BigDecimal buyQuantity;

        private Integer salePrice;

        private Integer realAmount;

        private BigDecimal returnQuantity;

        private Integer returnPrice;

        private Integer returnShould;

        private Integer buyWay;

        private Integer businessType;

        private Long businessId;

        private String businessSn;

        private String postsaleSn;

        private Integer version;

        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime createdAt;

        private Long createdBy;

        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime changedAt;

        private Long changedBy;

        private Integer delFlag;
    }

}
