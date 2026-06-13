package com.naiterui.ehp.bs.cms.modules.wms.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * sku发票信息
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("p_sku_invoice")
public class SkuInvoice extends BaseEntity {
	
    private static final long serialVersionUID = 1L;
    
    public static SkuInvoice empty() {
    	SkuInvoice entity = new SkuInvoice();
    	entity.setInvoiceCode("");
    	entity.setTaxRate(0);
    	return entity;
    }
    
    /**
     * skuId
     */
    private Long skuId;

    /**
     * 发票编码
     */
    private String invoiceCode;
    
    /**
     * 发票税率：百分数
     */
    private Integer taxRate;

}
