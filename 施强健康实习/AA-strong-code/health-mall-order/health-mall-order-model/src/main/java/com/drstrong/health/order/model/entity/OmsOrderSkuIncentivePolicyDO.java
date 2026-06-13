package com.drstrong.health.order.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author huangpeng
 * @description 订单sku政策明细
 * @since 2024/8/22
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@TableName(value = "oms_order_sku_incentive_policy", autoResultMap = true)
public class OmsOrderSkuIncentivePolicyDO implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String orderSn;

    /**
     * 处方编码
     */
    private String serialNumber;

    /**
     * 处方ID
     */
    private Long businessId;

    /**
     * 处方类型
     */
    private Integer businessType;

    /**
     * sku来源类型:1-协定方,4-推荐处方,5-健康用品,6-套餐,7-单药品
     */
    private Integer sourceType;

    /**
     * 来源编码(协定方编码/推荐处方编码/sku编码)
     */
    private String sourceCode;

    private String skuCode;

    /**
     * 购买数量(协定方/推荐处方/活动套餐/单药品)
     * 套餐存在小数情况
     */
    private BigDecimal quantity;

    /**
     * 具体sku数量
     */
    private Integer skuNum;

    /**
     * 单位:分;西药-单个sku实付价格;中药-每克单价;协定方为空
     */
    private Integer oneSkuPayAmount;

    /**
     * 商品总价
     */
    private Integer payAmount;

    /**
     * 销售费用明细：包括诊后服务管理费和新药费 SaleFeeInfo对象
     */
    private String saleFeeInfo;

    /**
     * 政策快照id
     */
    private Long incentivePolicyId;

    /**
     * 新政策信息
     */
    private String policyValueInfo;

    /**
     * 政策额外信息
     */
    private String policyExtendInfo;

    /**
     * 退货数量
     */
    private Integer returnQuantity;

    /**
     * 退货金额
     */
    private Integer returnPrice;

    /**
     * 订单订单退款时间
     */
    private LocalDateTime returnCreateTime;

    /**
     * 销售费用售后退款明细 SaleFeeInfo对象
     */
    private String returnSaleFeeInfo;

    private Integer version;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(value = "created_by", fill = FieldFill.INSERT)
    private Long createdBy;

    @TableField(value = "changed_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime changedAt;

    @TableField(value = "changed_by", fill = FieldFill.INSERT_UPDATE)
    private Long changedBy;

    @Builder.Default
    private Boolean delFlag = Boolean.FALSE;

}
