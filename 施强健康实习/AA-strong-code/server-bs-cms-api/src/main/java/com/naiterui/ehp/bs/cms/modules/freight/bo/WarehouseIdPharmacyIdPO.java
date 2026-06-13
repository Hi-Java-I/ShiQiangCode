package com.naiterui.ehp.bs.cms.modules.freight.bo;

import lombok.Data;

/**
 * @Auther: lw
 * @Date: 2021/1/13
 * @Description:
 */
@Data
public class WarehouseIdPharmacyIdPO {
    /**
     * 医院自有药房ID
     */
    private Long warehouseId;

    /**
     * 第三方药店ID
     */
    private Long pharmacyId;
}