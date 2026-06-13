package com.drstrong.health.order.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.drstrong.health.order.constants.enums.PrescriptionTypeEnum;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @ClassName: OrderItemPrescription
 * @Author:fant
 * @Description: 订单明细
 * @Date:Create in 15:24 2022/8/5
 * @version: v2.0
 */
@Data
@Accessors(chain = true)
@TableName("oms_order_item_prescription")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderItemPrescriptionDO implements Serializable {

    private static final long serialVersionUID = -2531393693948667739L;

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
     * sku编码
     */
    private String skuCode;

    /**
     * sku类型
     */
    private Integer productType;

    /**
     * 当前处方购买的数量
     */
    private Integer quantity;

    /**
     * 处方类型
     */
    private Integer businessType;

    /**
     * 处方ID
     */
    private Long businessId;

    /**
     * 处方编号
     */
    private String businessSn;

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
    private Boolean delFlag;

    /**
     * 版本号
     */
    @Version
    @Builder.Default
    private Integer version = 1;

    public void create(Long userId, String orderSn, Long prescriptionId, String prescriptionSn, Integer quantity, String skuCode, Integer orderType) {
        this.orderSn = orderSn;
        this.businessId = prescriptionId;
        this.businessSn = prescriptionSn;
        this.businessType = orderType;
        this.quantity = quantity;
        this.skuCode = skuCode;
        this.productType = 2;
        this.changedAt = LocalDateTime.now();
        this.createdAt = LocalDateTime.now();
        this.createdBy = userId;
        this.changedBy = userId;
    }

    public void createVirtual(Long userId, String orderSn, Long prescriptionId, String prescriptionSn, Integer quantity, String skuCode) {
        this.orderSn = orderSn;
        this.businessId = prescriptionId;
        this.businessSn = prescriptionSn;
        this.businessType = PrescriptionTypeEnum.CONSULT_FEE_TYPE.getCode();
        this.quantity = quantity;
        this.skuCode = skuCode;
        this.productType = ProductTypeEnum.VIRTUAL_GOODS.getCode();
        this.changedAt = LocalDateTime.now();
        this.createdAt = LocalDateTime.now();
        this.createdBy = userId;
        this.changedBy = userId;
    }
}
