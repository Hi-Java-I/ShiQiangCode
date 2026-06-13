package com.naiterui.ehp.bs.cms.modules.mall.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * <pre>
 *    售后订单表
 * </pre>
 *
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("e_postsale_order")
public class PostSale extends BaseEntity implements java.io.Serializable {

    /////////////////////////////  售后类型 /////////////////////////////////
    /**
     * 售后类型 未收货，仅退款 0
     */
    public static final int SALE_TYPE_REFUND_ONLY = 0;
    /**
     * 售后类型 已收货，仅退款 1
     */
    public static final int SALE_TYPE_RECEIVED_REFUND = 1;
    /**
     * 售后类型 已收货，退款退货 2
     */
    public static final int SALE_TYPE_REFUND_RETURN = 2;
    /////////////////////////////  售后状态 /////////////////////////////////
    /**
     * 售后状态 待收货 0
     */
    public static final int SALE_STATUS_TO_RECEIVED = 0;
    /**
     * 售后状态 待退款 1
     */
    public static final int SALE_STATUS_TO_REFUND = 1;
    /**
     * 售后状态 已退款 2
     */
    public static final int SALE_STATUS_REFUNDED = 2;
    /**
     * 售后状态 已取消 3
     */
    public static final int SALE_STATUS_CANCLE = 3;
    ///////////////////////////// 商品单状态 /////////////////////////////////

    /**
     *订单已发货 0
     */
    public static final int ORDER_STATUS_DELIVERED = 0;

    /**
     * 订单已签收 1
     */
    public static final int ORDER_STATUS_SIGNED = 1;

    /**
     * 售后编号
     */
//    @TableField(strategy = FieldStrategy.NOT_EMPTY)
    private String salesSn;
    /**
     * 退款编号
     */
//    @TableField(strategy = FieldStrategy.NOT_EMPTY)
    private String refundSn;
    /**
     * 订单号
     */
//    @TableField(strategy = FieldStrategy.NOT_EMPTY)
    private String orderSn;

    /**
     * 售后类型(0:未收货，仅退款,1:已收货，仅退款,2:已收货，退款退货)
     */
    private Integer salesType;
    /**
     * 售后状态(0:待收货,1:待退款,2:已退款,3:已取消)
     */
    private Integer salesStatus;
    /**
     * 商品单状态(0:订单已发货,1:订单已签收)
     */
    private Integer orderType;
    /**
     * 退款时间
     */
    private Date returnedAt;
    /**
     * 退款总额(分)
     */
    private Integer salesPay;

    /**
     * 联系人
     */
    private String receiver;
    /**
     * 联系电话
     */
    private String phone;
    /**
     * 售后原因
     */
    private String salesReason;
    /**
     * 签名图片文件路径
     */
    private String sealImage;

    /**
     * 退货药店
     */
    private String pharmacyId;

    /**
     * 退货药房
     */
    private String warehouseId;

}
