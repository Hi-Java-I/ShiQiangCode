package com.naiterui.ehp.bs.cms.modules.freight.po;

import com.naiterui.ehp.bs.cms.modules.freight.bo.WarehouseIdPharmacyIdPO;
import lombok.Data;

/**
 * @Auther: lw
 * @Date: 2021/1/13
 * @Description:
 */
@Data
public class FreightPO extends WarehouseIdPharmacyIdPO{
    
    /**
     * 满多少包邮(分)
     */
    private Integer freeShippingPrice;

    private Integer areaId;

    /**
     * 邮费（分）
     */
    private Integer freightPrice;
    
}