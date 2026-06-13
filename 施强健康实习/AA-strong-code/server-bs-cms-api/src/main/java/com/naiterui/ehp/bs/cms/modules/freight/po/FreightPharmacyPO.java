package com.naiterui.ehp.bs.cms.modules.freight.po;

import com.naiterui.ehp.bs.cms.modules.freight.bo.WarehouseIdPharmacyIdPO;
import lombok.Data;

/**
 * @Auther: lw
 * @Date: 2021/1/12
 * @Description: 单个药房配送费表
 */
@Data
public class FreightPharmacyPO extends WarehouseIdPharmacyIdPO{
  
    /**
     * 满多少包邮(分)
     */
    private Integer freeShippingPrice;
    
    /**
     * 是否删除 0未删除，1删除
     */
    private Integer delFlag;

    /**
     * 创建人
     */
    private String createdBy;
}