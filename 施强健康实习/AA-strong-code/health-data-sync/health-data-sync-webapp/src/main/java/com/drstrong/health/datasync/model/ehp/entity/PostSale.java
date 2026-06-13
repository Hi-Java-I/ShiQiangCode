package com.drstrong.health.datasync.model.ehp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.*;
import lombok.experimental.Accessors;

import java.util.Date;


@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("e_postsale_order")
public class PostSale extends Model<PostSale> {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 售后编号
     */
    private String salesSn;

    private Long orderId;

    private Long recomId;

    /**
     * 订单号
     */
    private String orderSn;

    /**
     * 售后类型(0:未收货，仅退款,1:已收货，仅退款,2:已收货，退款退货)
     */
    private Integer salesType;

    /**
     * 售后状态(0:待收货未退款(待收货),1:已收货待退款(待退款),2:(已结束)已退款,3:已取消,4:待收货已退款,5:需报损)
     */
    private Integer salesStatus;

    /**
     * 商品单状态(0:订单已发货,1:订单已签收)
     */
    private Integer orderStatus;

    /**
     * 中宝回调状态：0-已同步，1-未同步
     */
    private Integer confirmStatus;

    /**
     * 实退金额（退款总额）(分)
     */
    private Integer salesPay;

    /**
     * 应退金额 （分）
     */
    private Integer shouldRefund;

    /**
     * 实退邮费(分)
     */
    private Integer freight;

    private Integer shouldRefundFreight;

    /**
     * 处方类型：1 西药处方 2 中药处方
     */
    private Integer recomType;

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
     * 退货时间
     */
    private String returnedAt;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 退款时间
     */
    private String refundAt;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 退货药店
     */
    private Long pharmacyId;

    /**
     * 退货药房
     */
    private Long warehouseId;

    /**
     * 退款方式 0：线上，1：线下
     */
    private Integer refundMethod;

    /**
     * 售后原因选择，以数字字典配置为准
     */
    private Integer salesSelection;

    private Integer isDeleted;

    /**
     * 乐观锁
     */
    private Integer version;
}
