package com.drstrong.health.datasync.model.mall.ware;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("wms_supplier_sku")
public class SupplierSkuEntity implements Serializable {

    private static final long serialVersionUID = 8498028506851891110L;

    /**
     * 自增主键
     */
    @TableId(type = IdType.INPUT)
    private Long id;

    /**
     * 供应商ID
     */
    private Long supplierId;

    /**
     * 商品字典表编码
     */
    private String productDicCode;

    /**
     * 三方sku编码
     */
    private String goodsCode;

    /**
     * 三方sku名称
     */
    private String productDicName;

    /**
     * 实物库存（毫克）,null代表无限库存或--
     */
    private Long physicalQuantity;

    /**
     * 三方合作状态:0:下架 1:上架
     */
    private Integer goodsStatus;

    private Long backstageCategoryId;

    /**
     * 药品类型：1-中药材，2-西药，3-保健品,4-协定方（预制）
     */
    private Integer goodsType;

    /**
     * 库存阈值（毫克）
     */
    private Long threshold;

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
     * 是否删除 0：正常 1：删除
     */
    private Integer delFlag;

    /**
     * 乐观锁字段
     */
    private Integer version;
}
