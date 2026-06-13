package com.drstrong.health.order.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.drstrong.health.order.constants.enums.OrderTypeEnum;
import com.drstrong.health.order.constants.enums.PayTypeEnum;
import com.drstrong.health.order.model.dto.MallOrderConfirmDTO;
import com.drstrong.health.order.model.order.SubmitOrderDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

import static com.drstrong.health.order.constants.enums.OrderStatusEnum.WAIT_PAYMENT;
import static com.drstrong.health.order.constants.enums.OrderStatusEnum.WAIT_PAYMENT_SUB_WAIT_PAYMENT;
import static com.drstrong.health.order.constants.enums.OrderTypeEnum.PARENT_ORDER_TYPE;
import static com.drstrong.health.order.constants.enums.PayStatusEnum.NOT_PAID;

/**
 * <p>
 * 订单主表
 * </p>
 *
 * @author mybatis plus generator
 * @since 2021-12-09
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@TableName("oms_order")
public class OrderDO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 自增主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 订单编号
     */
    private String orderSn;

    /**
     * 父订单编号,父订单为0
     */
    @Builder.Default
    private String parentOrderSn = "0";

    /**
     * 下单用户id
     */
    private Long userId;

    /**
     * 店铺id,如果是父订单，则此值为0
     */
    @Builder.Default
    private Long storeId = 0L;

    /**
     * 供应商ID,父订单为0L
     */
    @Builder.Default
    private Long supplierId = 0L;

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
     * 配送方式：1物流配送；
     */
    private Integer deliveryType;

    /**
     * 订单类型：0：未知类型；1：仅普通商品；2：包含健康辅助方的订单；3：问诊订单；4.西药订单；5：中药订单。默认为0，未知类型
     * {@link OrderTypeEnum}
     */
    private Integer orderType;

    /**
     * {@link com.drstrong.health.order.constants.enums.OrderSourceEnum}
     */
    private Integer sourceType;

    /**
     * 是否有积分或者优惠券抵扣
     */
    @Builder.Default
    private Boolean hasDiscount = Boolean.FALSE;

    /**
     * 实际支付金额(分)
     */
    @Builder.Default
    private Integer payTotalAmount = 0;

    /**
     * 运费金额(分)
     */
    @Builder.Default
    private Integer deliveryAmount = 0;

    /**
     * 订单商品实付总金额(分) -- 优惠后的
     */
    @Builder.Default
    private Integer productTotalAmount = 0;

    /**
     * 订单商品店铺总金额(分) -- 优惠前的
     */
    @Builder.Default
    private Integer originalTotalAmount = 0;

    @Version
    @Builder.Default
    private Integer version = 1;

    /**
     * 是否需要发票(0:不需要，1：需要，默认不需要，用户点击后开启)
     */
    private Boolean needInvoice = Boolean.FALSE;

    /**
     * 订单备注
     */
    @Builder.Default
    private String remark = "";

    /**
     * 支付时间
     */
    private LocalDateTime paymentTime;

    /**
     * 发货时间
     */
    private LocalDateTime deliveryTime;

    /**
     * 确认收货时间
     */
    private LocalDateTime receiverTime;

    /**
     * 订单完成时间
     */
    private LocalDateTime completedTime;

    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    @TableField(value = "created_by", fill = FieldFill.INSERT)
    private Long createdBy;

    /**
     * 修改时间
     */
    @TableField(value = "changed_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime changedAt;

    /**
     * 修改人
     */
    @TableField(value = "changed_by", fill = FieldFill.INSERT_UPDATE)
    private Long changedBy;

    /**
     * 是否删除：0：正常 1：删除
     */
    @Builder.Default
    private Boolean delFlag = Boolean.FALSE;

    /**
     * 患者删除标识：0：正常 1：删除
     */
    @Builder.Default
    private Boolean patientDelFlag = Boolean.FALSE;

    /**
     * 订单点评
     */
    @Builder.Default
    private String reviewContent = "";

    /**
     * 老订单的主键id，数据迁移需要，新业务中都为0
     */
    @TableField(value = "e_order_id")
    private Long eOrderId;

    /**
     * 签收IM migId
     */
    private String signImMgsId;

    public void createParentOrder(String orderSn, Integer orderSourceType, MallOrderConfirmDTO mallOrderConfirmDTO, Integer productTotalAmount, Integer freightAmount) {
        this.orderSn = orderSn;
        this.parentOrderSn = "0";
        this.userId = mallOrderConfirmDTO.getUserId();
        this.storeId = mallOrderConfirmDTO.getStoreId();
        this.supplierId = 0L;
        this.orderStatus = WAIT_PAYMENT.getCode();
        this.orderSubStatus = WAIT_PAYMENT_SUB_WAIT_PAYMENT.getCode();
        this.payStatus = NOT_PAID.getCode();
        this.orderType = PARENT_ORDER_TYPE.getCode();
        this.sourceType = orderSourceType;
        this.payChannel = orderSourceType;
        this.payType = orderSourceType;
        this.productTotalAmount = productTotalAmount;
        this.payTotalAmount = mallOrderConfirmDTO.getMallTotalAmount().intValue();
        this.deliveryAmount = freightAmount;
        this.remark = mallOrderConfirmDTO.getRemark();
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.createdBy = userId;
        this.changedAt = now;
        this.changedBy = userId;
        this.delFlag = false;
        this.patientDelFlag = false;
        this.reviewContent = "";
    }

    public void createSubOrder(String orderSubSn, String orderParentSn, Integer orderSourceType, Long storeId, Long supplierId, OrderTypeEnum orderTypeEnum, Long userId, Integer productTotalAmount, Integer payTotalAmount, Integer freightAmount) {
        this.orderSn = orderSubSn;
        this.parentOrderSn = orderParentSn;
        this.userId = userId;
        this.storeId = storeId;
        this.supplierId = supplierId;
        this.orderStatus = WAIT_PAYMENT.getCode();
        this.orderSubStatus = WAIT_PAYMENT_SUB_WAIT_PAYMENT.getCode();
        this.payStatus = NOT_PAID.getCode();
        this.orderType = orderTypeEnum.getCode();
        this.sourceType = orderSourceType;
        this.payChannel = orderSourceType;
        this.payType = orderSourceType;
        this.productTotalAmount = productTotalAmount;
        this.payTotalAmount = payTotalAmount;
        this.deliveryAmount = freightAmount;
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.createdBy = userId;
        this.changedAt = now;
        this.changedBy = userId;
        this.delFlag = false;
        this.patientDelFlag = false;
        this.reviewContent = "";
    }
}
