package com.naiterui.ehp.bs.cms.modules.wms.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 商品分类关联关系
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("p_product_category")
public class ProductCategory extends BaseEntity {

    private static final long serialVersionUID = 5114134435101549717L;
    
    public static final Integer STATUS_DISABLE = 0;
    public static final Integer STATUS_ENABLE = 1;

    /**
     * 商品ID
     */
    private Long productId;
    
    /**
     * 分类ID
     */
    private Long categoryId;
    
    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;
    
}
