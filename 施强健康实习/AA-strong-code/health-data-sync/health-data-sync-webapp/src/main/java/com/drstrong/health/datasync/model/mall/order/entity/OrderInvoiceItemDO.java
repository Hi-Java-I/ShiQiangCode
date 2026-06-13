package com.drstrong.health.datasync.model.mall.order.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("oms_order_invoice_item")
public class OrderInvoiceItemDO implements Serializable {


    private static final long serialVersionUID = 8964099107857076484L;


    @TableId(value = "id", type = IdType.INPUT)
    private Long id;
    /**
     * 订单编号
     */
    private String orderSn;


    /**
     * 调用诺诺的订单号
     */
    private String nuonuoOrderSn;


    /**
     * 发票ID
     */
    private Long invoiceId;

    /**
     * 订单类型 1-西药 2-中药 3-健康辅助方
     */
    private Integer orderType;

    /**
     * 供应商id
     */
    private Long supplierId;

    /**
     * 店铺id
     */
    private Long storeId;

    /**
     * sku ID
     */
    private Long skuId;

    /**
     * sku code
     */
    private String skuCode;

    /**
     * 商品名称
     */
    private String productName;

    /**
     * 数量
     */
    private Integer quantity;

    /**
     * 价格
     */
    private Integer payAmount;

    /**
     * 规格
     */
    private String spec;

    /**
     * 单位
     */
    private String unit;

    /**
     * 商品编码
     */
    private String goodsCode;

    /**
     * 含税标识1-含税 0-不含税
     */
    private String taxFlag;

    /**
     * 优惠政策标志 0:不使用 1:使用
     */
    private String favouredPolicyFlag;

    /**
     * 优惠政策名称 favouredPolicyFlag为1时必填
     */
    private String favouredPolicyName;

    /**
     * 零税率标志(空:非零税率、1:免税、2:不征税、3:普通零税率)
     */
    private String zeroRateFlag;

    /**
     * 税率
     */
    private String taxRate;

    /**
     * 税额
     */
    private String taxAmount;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    private LocalDateTime changedAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 是否删除：0：正常 1：删除
     */
    private Boolean delFlag;

    /**
     * 备注
     */
    private String remarks;
}
