package com.drstrong.health.order.model.entity;

import com.drstrong.health.order.constants.enums.OrderTypeEnum;
import com.drstrong.health.order.constants.enums.PayTypeEnum;
import com.drstrong.health.order.utils.LocalDateTimeTimestampDeserialize;
import com.drstrong.health.order.utils.LocalDateTimeTimestampSerializer;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @ClassName: WholeOrderInfo
 * @Author:fant
 * @Description: mongodb表完整的订单信息
 * @Date:Create in 17:11 2021/12/17
 * @version: V1.0
 */
@Data
@Document("whole_order_info")
public class WholeOrderInfoMongoDO implements Serializable {
    private static final long serialVersionUID = 6535240581564752830L;

    @Id
    private ObjectId id;
    /**
     * 订单基本信息
     */
    private OrderMongoDO orderBaseInfo;
    /**
     * 收货人信息
     */
    private OrderReceiverMongoDO orderReceiverInfoMongo;
    /**
     * 物流信息
     */
    private LogisticsOrderMongoDO logisticsOrderMongoDO;
    /**
     * 发票信息
     */
    private OrderInvoiceMongoDO orderInvoiceMongoDO;
    /**
     * 订单关联的商品信息列表
     */
    private List<OrderItemMongoDO> orderItemList;
    /**
     * 售后关联信息
     */
    private PostsaleMongoDO postsaleMongoDO;

    /**
     * 售后Item关联信息
     */
    private List<PostsaleItemMongoDO> postsaleItemMongoDOList;

    /**
     * 此订单关联的健康辅助方以及处方信息列表
     */
    private List<OrderPrescriptionMongoDO> prescriptionInfoMongoList;

    /**
     * 创建(提交)时间
     */
    @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
    @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
    private LocalDateTime createdAt;
    /**
     * 创建人
     */
    private Long createdBy;
    /**
     * 修改时间
     */
    @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
    @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
    private LocalDateTime changedAt;
    /**
     * 修改人
     */
    private Long changedBy;
    /**
     * 是否删除：0：正常 1：删除
     */
    private Boolean delFlag;

    @Data
    public static class OrderMongoDO implements Serializable {
        private static final long serialVersionUID = 3686450095542833022L;
        /**
         * 订单编号
         */
        private String orderSn;

        /**
         * 父订单编号，如果是父订单，则此值为0
         */
        private String parentOrderSn;

        /**
         * 下单用户id
         */
        private Long userId;

        /**
         * 店铺id,如果是父订单，则此值为0
         */
        private Long storeId;

        /**
         * 供应商 id
         */
        private Long supplierId;

        /**
         * {@link com.drstrong.health.order.constants.enums.OrderStatusEnum}
         */
        private Integer orderStatus;

        /**
         * {@link com.drstrong.health.order.constants.enums.OrderStatusEnum}
         */
        private Integer orderSubStatus;


        /**
         * {@link PayTypeEnum}
         */
        private Integer payType;

        /**
         * {@link com.drstrong.health.order.constants.enums.PayStatusEnum}
         */
        private Integer payStatus;

        /**
         * 支付流水号
         */
        private String payTransactionId;
        /**
         * 收款渠道
         */
        private Integer payChannel;

        /**
         * {@link OrderTypeEnum}
         */
        private Integer orderType;

        /**
         * {@link com.drstrong.health.order.constants.enums.OrderSourceEnum}
         */
        private Integer sourceType;

        /**
         * 是否有积分或者优惠券抵扣?1：是，0：否。
         */
        private Boolean hasDiscount;

        /**
         * 订单商品总金额(分)
         */
        private Integer productTotalAmount;

        /**
         * 实际支付金额(分) 订单商品+运费
         */
        private Integer payTotalAmount;

        /**
         * 运费金额(分)
         */
        private Integer deliveryAmount;
        /**
         * 配送方式：1物流配送；
         */
        private Integer deliveryType;

        /**
         * 是否需要发票(0:不需要，1：需要，默认不需要，用户点击后开启)
         */
        private Boolean needInvoice;

        /**
         * 订单备注
         */
        private String remark;

        /**
         * 药房点评
         */
        private String reviewContent;

        /**
         * 支付时间
         */
        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime paymentTime;

        /**
         * 发货时间
         */
        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime deliveryTime;

        /**
         * 确认收货时间
         */
        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime receiverTime;

        /**
         * 订单完成时间
         */
        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime completedTime;

        /**
         * 创建(提交)时间
         */
        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime createdAt;

        /**
         * 创建人
         */
        private Long createdBy;

        /**
         * 修改时间
         */
        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime changedAt;

        /**
         * 修改人
         */
        private Long changedBy;

        /**
         * 是否删除：0：正常 1：删除
         */
        private Boolean delFlag;
    }


    @Data
    public static class OrderItemMongoDO implements Serializable {
        private static final long serialVersionUID = 2900930659168767979L;
        /**
         * 订单编号
         */
        private String orderSn;


        /**
         * 0：健康辅助方；1：处方；2：自主购买
         */
        private Integer buyWay;
        /**
         * 健康辅助方id
         */
        private Long healthId;

        /**
         * 处方类型，处方类型，1-西药 2-中药 3-健康辅助方
         */
        private Integer businessType;

        /**
         * 中药处方/西药处方/健康辅助方id
         */
        private Long businessId;

        /**
         * 中药/西药处方编号
         */
        private String prescriptionSn;
        /**
         * 店铺id
         */
        private Long storeId;

        /**
         * 商品skuId
         */
        private Long skuId;
        /**
         * 商品code
         */
        private String skuCode;

        /**
         * 商品skuName
         */
        private String skuName;

        /**
         * 商品图片：第一张
         */
        private String productIcon;

        /**
         * 商品id
         */
        private Long productId;

        /**
         * 商品条码
         */
        private String productSn;
        /**
         * 商品名称
         */
        private String productName;

        /**
         * 售价(分)
         */
        private Integer productAmount;
        /**
         * 商品经过优惠后的分解实付价格（分）
         */
        private Integer payAmount;

        /**
         * 单件商品分摊运费（分）
         */
        private Integer singleDeliveryAmount;
        /**
         * 商品销售属性 [{"key":"颜色","value":"黑色"}，{"key":"容量","value":"4G"}]
         */
        private String productAttr;
        /**
         * 商品规格
         */
        private String packValue;

        /**
         * 是否有积分或者优惠券抵扣？1是：0：否
         */
        private Boolean hasDiscount;


        /**
         * 购买数量
         */
        private Integer quantity;

        /**
         * 三方药店商品进货价(分)
         */
        private Integer purchasePrice;
        /**
         * 商品分类id
         */
        private Long productCategoryId;

        /**
         * 创建时间
         */
        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime createdAt;

        /**
         * 创建人
         */
        private Long createdBy;

        /**
         * 修改时间
         */
        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime changedAt;

        /**
         * 修改人
         */
        private Long changedBy;

        /**
         * 是否删除：0：正常 1：删除
         */
        private Boolean delFlag;
    }

    @Data
    public static class OrderReceiverMongoDO implements Serializable {
        private static final long serialVersionUID = -1946221276829985471L;
        /**
         * 订单编号
         */
        private String orderSn;

        /**
         * 地址ID
         */
        private Long shippingInfoId;

        /**
         * 0:购物订单，1:退货订单
         */
        private Integer orderType;

        /**
         * 收货人姓名
         */
        private String receiverName;

        /**
         * 收货人电话
         */
        private String phone;

        /**
         * 收货人邮编
         */
        private String postCode;

        /**
         * 省份/直辖市
         */
        private String province;
        /**
         * 城市id
         */
        private Long cityId;

        /**
         * 城市
         */
        private String city;

        /**
         * 区县
         */
        private String county;

        /**
         * 详细地址
         */
        private String detailAddress;

        /**
         * 完整地址信息
         */
        private String fullAddress;

        /**
         * 创建时间
         */
        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime createdAt;

        /**
         * 创建人
         */
        private Long createdBy;

        /**
         * 修改时间
         */
        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime changedAt;

        /**
         * 修改人
         */
        private Long changedBy;

        /**
         * 是否删除：0：正常 1：删除
         */
        private Boolean delFlag;
    }


    @Data
    public static class OrderPrescriptionMongoDO implements Serializable {

        private static final long serialVersionUID = -3168515220481706529L;

        /**
         * 父订单编号
         */
        private String orderParentSn;

        /**
         * 处方类型
         */
        private Integer businessType;

        private Integer hospitalId;

        private Long businessId;

        private Long doctorId;

        private String businessSn;

        private Boolean invalid;

        /**
         * 创建时间
         */
        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime createdAt;

        /**
         * 创建人
         */
        private Long createdBy;

        /**
         * 修改时间
         */
        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime changedAt;

        /**
         * 修改人
         */
        private Long changedBy;

        /**
         * 是否删除，0：正常；1：删除
         */
        private Boolean delFlag;
    }

    @Data
    public static class OrderInvoiceMongoDO implements Serializable{
        private static final long serialVersionUID = 6582397986951926210L;

        /**
         * 订单编号
         */
        private String orderSn;

        /**
         * 下单用户ID
         */
        private Long userId;

        /**
         * 下单用户姓名
         */
        private String userName;

        /**
         * 下单用户姓名
         */
        private String buyerName;

        /**
         * 下单用户手机号
         */
        private String userPhone;

        /**
         * 发票类型(1:正票,2:红票)
         */
        private Integer invoiceType;

        /**
         * 开票状态(1:待开票,2:开票中,3:开票成功,4开票失败)
         */
        private Integer invoiceStatus;

        /**
         * 发票抬头，企业发票时填写企业名称
         */
        private String invoiceTitle;

        /**
         * 购方发票税号 购方税号（企业要填，个人可为空）
         */
        private String invoiceTaxNo;

        /**
         * 购方电话
         */
        private String buyerTel;

        /**
         * 购方地址
         */
        private String buyerAddress;

        /**
         * 购方银行账号及开户行地址
         */
        private String buyerAccount;

        /**
         * 第三方开票提交申请结果描述
         */
        private String applyResultMsg;

        /**
         * 查询第三方开票结果描述
         */
        private String resultMsg;

        /**
         * 诺诺扫码开票url地址
         */
        private String applyUrl;

        /**
         * 查看诺诺发票url地址
         */
        private String resultUrl;

        /**
         * 开正票时第三方返回的发票代码
         */
        private String invoiceCode;

        /**
         * 开票时第三方返回的发票号码
         */
        private String invoiceNum;

        /**
         * 开票时第三方返回的发票流水号,发票流水号是唯一的
         */
        private String invoiceSerialNum;

        /**
         * 开票时第三方返回的发票pdf地址
         */
        private String invoiceFileUrl;
        /**
         * 开票时间
         */
        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime invoiceTime;

        /**
         * 创建时间
         */
        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime createdAt;

        /**
         * 创建人
         */
        private String createdBy;

        /**
         * 修改时间
         */
        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime changedAt;

        /**
         * 修改人
         */
        private String changedBy;

        /**
         * 是否删除 0：正常 1：删除
         */
        private Integer delFlag;
    }

    /**
     * 设置物流信息，注意物流公司名称
     */
    @Data
    public static class LogisticsOrderMongoDO implements Serializable{
        private static final long serialVersionUID = 2300240725911942952L;

        /**
         * 订单编号
         */
        private String orderSn;

        /**
         * 快递公司id
         */
        private Long logisticsCompanyId;

        /**
         *
         * 快递公司名称
         */
        private String logisticsCompanyName;

        /**
         * 物流单号
         */
        private String deliveryId;

        /**
         * 路由状态（0：暂无，1：已揽收，2：运输中，3:已签收，4：拒收）
         */
        private Integer routeStatus;

        /**
         * 0:正常配送；1：上门取件；2：退货单
         */
        private Integer logisticsType;

        /**
         * 物流单状态：0正常；1：异常
         */
        private Integer logisticsStatus;

        /**
         * 备注
         */
        private String remark;

        /**
         * 创建时间
         */
        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime createdAt;

        /**
         * 创建人
         */
        private String createdBy;

        /**
         * 修改时间
         */
        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime changedAt;

        /**
         * 修改人
         */
        private String changedBy;

        /**
         * 是否删除：0：正常 1：删除
         */
        private Integer delFlag;
    }

    @Data
    public static class PostsaleMongoDO implements Serializable{
        private static final long serialVersionUID = 2431999045499214963L;
        /**
         * 订单编号
         */
        private String orderSn;
        /**
         * 售后单编号
         */
        private String postsaleSn;
        /**
         * 退款金额（包含运费）
         */
        private Integer returnPrice;
        /**
         * 应退金额(分)
         */
        private Integer returnShould;
        /**
         * 实退邮费
         */
        private Integer freightReturn;
        /**
         * 应退邮费
         */
        private Integer freightShould;
        /**
         * {@link com.drstrong.health.postsale.constants.PostsaleStatusEnum}
         * 售后状态(0:待收货未退款,1:已收货待退款,2:已结束,3:已取消,4:待收货已退款,5:需报损)
         */
        private Integer postsaleStatus;
        /**
         * {@link com.drstrong.health.postsale.constants.PostsaleTypeEnum}
         * 售后类型(0、未收货，仅退款 1、已收货，仅退款 2、已收货，退 款退货 3、未收货，退款退货）
         */
        private Integer postsaleType;
        /**
         * 退款时间
         */
        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime refundAt;
        /**
         * 退货时间
         */
        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime returnedAt;
        /**
         * 退款方式 0：线上，1：线下
         * {@link com.drstrong.health.postsale.constants.PostsaleConstants}
         */
        private Integer refundMethod;
        /**
         * 操作账户名
         */
        private String handleUserName;
        /**
         * 发起售后单原因ID
         */
        private Long startReason;
        /**
         * 取消售后单原因ID
         */
        private Long cancelReason;
        /**
         * 联系人3
         */
        private String receiver;
        /**
         * 联系电话
         */
        private String phone;
        /**
         * 退货数量是否存在改动 0:存在 1:不存在
         */
        private Integer returnQuantityChanged;

        private Long storeId;

        private Long supplierId;
    }


    @Data
    public static class PostsaleItemMongoDO implements Serializable{

        private static final long serialVersionUID = -1427348337031409105L;

        private Long id;
        /**
         * @see com.drstrong.health.postsale.constants.PostsaleConstants
         * 0商品，1药品；2中药
         * sku类型
         */
        private Integer productType;

        /**
         * sku_id
         */
        private Long skuId;

        /**
         * SKU名称
         */
        private String skuName;

        /**
         * SKU_SN
         */
        private String skuCode;

        /**
         * 规格值
         */
        private String packValue;

        /**
         * 购买数量 中药：贴数*每贴数数量 （毫克）西药：购买数量
         */
        private BigDecimal buyQuantity;

        /**
         * SKU总价
         */
        private Integer realAmount;

        /**
         * 退货数量 中药：贴数*每贴数数量 （毫克）西药：购买数量
         */
        private BigDecimal returnQuantity;

        /**
         * 退款金额(分)
         */
        private Integer returnPrice;

        /**
         * 应退金额(分)
         */
        private Integer returnShould;

        /**
         * 1医生推荐 2自助购买
         */
        private Integer buyWay;

        /**
         * 处方类型，0：健康辅助方，1：西药处方，2：中药处方
         */
        private Integer businessType;

        /**
         * 中药处方/西药处方/健康辅助方id
         */
        private Long businessId;

        /**
         * 中药处方/西药处方/健康辅助方编号
         */
        private String businessSn;

        /**
         * 创建(提交)时间
         */
        @JsonSerialize(using = LocalDateTimeTimestampSerializer.class)
        @JsonDeserialize(using = LocalDateTimeTimestampDeserialize.class)
        private LocalDateTime createdAt;

        /**
         * 售价
         */
        private Integer salePrice;
    }
}
