package com.drstrong.health.datasync.service.mall.product.facade;

import com.drstrong.health.datasync.model.mall.product.HealthMedicineEntity;
import com.drstrong.health.datasync.model.mall.product.HealthMedicineSpecificationsEntity;
import com.drstrong.health.datasync.model.mall.product.MedicineUsageEntity;
import com.drstrong.health.datasync.model.mall.product.ProductInvoiceConfigEntity;
import com.drstrong.health.datasync.model.mall.product.StoreSkuInfoEntity;
import com.drstrong.health.datasync.model.mall.product.WesternMedicineEntity;
import com.drstrong.health.datasync.model.mall.product.WesternMedicineInstructionsEntity;
import com.drstrong.health.datasync.model.mall.product.WesternMedicineSpecificationsEntity;
import com.drstrong.health.product.model.entity.medication.MedicineDynamicsAttributeEntity;

import java.util.List;

public interface ProductMedicineFacade {

    /**
     * 保存或者更新西药品库
     * <p/>加锁并保障事务
     *
     * @author liuqiuyi
     * @date 2024/1/31 9:22
     */
    void saveOrUpdateMedicine(WesternMedicineEntity westernMedicineEntity,
                              WesternMedicineInstructionsEntity westernMedicineInstructionsEntity,
                              WesternMedicineSpecificationsEntity westernMedicineSpecificationsEntity,
                              MedicineUsageEntity medicineUsageEntity,
                              ProductInvoiceConfigEntity invoiceConfigEntity,
                              String lockKey);

    /**
     * 保存或者更新健康用品库
     * <p/>加锁并保障事务
     *
     * @author liuqiuyi
     * @date 2024/1/31 9:22
     */
    void saveOrUpdateProduct(HealthMedicineEntity healthMedicineEntity,
                             HealthMedicineSpecificationsEntity healthMedicineSpecificationsEntity,
                             ProductInvoiceConfigEntity invoiceConfigEntity,
                             List<MedicineDynamicsAttributeEntity> medicineDynamicsAttributeEntityList,
                             String lockKey);

    /**
     * 保存或者更新店铺 sku
     * <p/>加锁并保障事务
     *
     * @author liuqiuyi
     * @date 2024/1/31 17:28
     */
    void saveOrUpdateSku(StoreSkuInfoEntity storeSkuInfoEntity, String lockKey);
}
