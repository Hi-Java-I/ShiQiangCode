package com.drstrong.health.datasync.service.mall.ware;

import com.drstrong.health.datasync.model.ehp.entity.PharmacyGoodsEntity;
import com.drstrong.health.datasync.model.ehp.entity.WarehouseGoodsEntity;
import com.drstrong.health.datasync.model.mall.ware.SupplierSkuEntity;

/**
 * @author huangpeng
 * @description SupplierSkuService
 * @since 2024/2/5
 */

public interface SupplierSkuService {

    Long getIncrementValue();

    void saveOrUpdateSupplierSkuEntity(SupplierSkuEntity supplierSkuEntity, String supplierIdAndProductDicCode);

    void syncSupplierSkuInfo(WarehouseGoodsEntity warehouseGoodsEntity, PharmacyGoodsEntity pharmacyGoodsEntity);
}
