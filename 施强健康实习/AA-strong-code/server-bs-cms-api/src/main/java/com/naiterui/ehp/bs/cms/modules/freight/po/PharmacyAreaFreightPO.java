package com.naiterui.ehp.bs.cms.modules.freight.po;

import com.naiterui.ehp.bs.cms.modules.freight.bo.WarehouseIdPharmacyIdPO;
import lombok.Data;

/**
 * @Auther: lw
 * @Date: 2021/1/12
 * @Description:
 */
@Data
public class PharmacyAreaFreightPO extends WarehouseIdPharmacyIdPO{

    /**
     * 邮费区域Id
     */
    private Integer areaId;
    
    /**
     * 邮费（分）
     */
    private Integer freightPrice;

    /**
     * 创建人
     */
    private String createdBy;
}