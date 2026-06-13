package com.naiterui.ehp.bs.cms.modules.wms.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 商品申请sku
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("p_product_apply_sku")
public class ProductApplySku extends BaseEntity {

    private static final long serialVersionUID = 5114134435101549717L;
    
    /**
     * 商品申请ID
     */
    private Long applyId;
    
    /**
     * 商品ID
     */
    private Long productId;
    
    /**
     * 商品skuID
     */
    private Long skuId;

    /**
     * sku编号
     */
    private String number;
    
    /**
     * sku名称（商品名 通用名 规格）
     */
    private String name;

    /**
     * 包装规格(30mg*6片/盒)
     */
    private String packingSpec;

    /**
     * 外包装单位（盒,瓶...)
     */
    private String packingUnit;
    
    /**
     * 最小包装单位（片,粒...）
     */
    private String packingUnitLimit;
    
    /**
     * 单位包装规格数量（180）
     */
    private Integer packingUnitNumber;

    /**
     * 包装规格单位（板，包，瓶）
     */
    private String specUnit;

    /**
     * 包装规格值
     */
    private Integer specValue;
    
    /**
     * 规格
     */
    private String specification;

    /**
     * 售价(分)
     */
    private Integer salePrice;

    /**
     * 关联药房ID
     */
    private Long warehouseId;
    
    /**
     * 图片列表，以逗号分隔
     */
    private String imageUrls;

    private Integer commAttribute;

    /**
     * 套餐数量
     */
    private Integer packageNum;

    /**
     * 是否套餐 0-否，1-是
     */
    private Integer isPackage;
}
