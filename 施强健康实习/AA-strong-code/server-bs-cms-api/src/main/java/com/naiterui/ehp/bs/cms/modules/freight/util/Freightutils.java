package com.naiterui.ehp.bs.cms.modules.freight.util;

import com.naiterui.ehp.bs.cms.common.constants.WarehousePharmacyConstants;
import com.naiterui.ehp.bs.cms.modules.freight.bo.WarehouseIdPharmacyIdPO;

/**
 * @Auther: lw
 * @Date: 2021/1/13
 * @Description:
 */
public class Freightutils {

    public static <T extends WarehouseIdPharmacyIdPO> T handleWarehouseIdAndPharmacyId(T t, Long wpId, Integer wpType){
        if (WarehousePharmacyConstants.WAREHOUSE_TYPE.equals(wpType)) {
            t.setWarehouseId(wpId);
        } else if (WarehousePharmacyConstants.PHARMACY_TYPE.equals(wpType)){
            t.setPharmacyId(wpId);
        }
        return t;
    }
}