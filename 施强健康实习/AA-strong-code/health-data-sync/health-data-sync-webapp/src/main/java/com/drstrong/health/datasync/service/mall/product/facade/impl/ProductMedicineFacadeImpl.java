package com.drstrong.health.datasync.service.mall.product.facade.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.mall.product.HealthMedicineEntity;
import com.drstrong.health.datasync.model.mall.product.HealthMedicineSpecificationsEntity;
import com.drstrong.health.datasync.model.mall.product.MedicineUsageEntity;
import com.drstrong.health.datasync.model.mall.product.ProductInvoiceConfigEntity;
import com.drstrong.health.datasync.model.mall.product.StoreSkuInfoEntity;
import com.drstrong.health.datasync.model.mall.product.WesternMedicineEntity;
import com.drstrong.health.datasync.model.mall.product.WesternMedicineInstructionsEntity;
import com.drstrong.health.datasync.model.mall.product.WesternMedicineSpecificationsEntity;
import com.drstrong.health.datasync.service.mall.product.facade.ProductMedicineFacade;
import com.drstrong.health.datasync.service.mall.product.impl.HealthMedicineServiceImpl;
import com.drstrong.health.datasync.service.mall.product.impl.HealthMedicineSpecificationsServiceImpl;
import com.drstrong.health.datasync.service.mall.product.impl.MedicineDynamicsAttributeServiceImpl;
import com.drstrong.health.datasync.service.mall.product.impl.MedicineUsageServiceImpl;
import com.drstrong.health.datasync.service.mall.product.impl.ProductInvoiceConfigServiceImpl;
import com.drstrong.health.datasync.service.mall.product.impl.StoreSkuInfoServiceImpl;
import com.drstrong.health.datasync.service.mall.product.impl.WesternMedicineInstructionsServiceImpl;
import com.drstrong.health.datasync.service.mall.product.impl.WesternMedicineServiceImpl;
import com.drstrong.health.datasync.service.mall.product.impl.WesternMedicineSpecServiceImpl;
import com.drstrong.health.datasync.utils.RedisKeyUtils;
import com.drstrong.health.product.model.entity.medication.MedicineDynamicsAttributeEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.klock.annotation.Dlock;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * @author liuqiuyi
 * @date 2024/1/29 11:34
 */
@Slf4j
@Service
@DS(DsName.MALL_PRODUCT)
public class ProductMedicineFacadeImpl implements ProductMedicineFacade {

    @Resource
    WesternMedicineServiceImpl westernMedicineService;

    @Resource
    WesternMedicineInstructionsServiceImpl westernMedicineInstructionsService;

    @Resource
    WesternMedicineSpecServiceImpl westernMedicineSpecService;

    @Resource
    MedicineUsageServiceImpl medicineUsageService;

    @Resource
    HealthMedicineServiceImpl healthMedicineService;

    @Resource
    HealthMedicineSpecificationsServiceImpl healthMedicineSpecificationsService;

    @Resource
    StoreSkuInfoServiceImpl storeSkuInfoService;

    @Resource
    ProductInvoiceConfigServiceImpl productInvoiceConfigService;

    @Resource
    MedicineDynamicsAttributeServiceImpl medicineDynamicsAttributeService;

    @Resource
    private DataSourceTransactionManager dataSourceTransactionManager;

    @Resource
    private TransactionDefinition transactionDefinition;

    /**
     * 保存或者更新西药品库
     * <p/>加锁并保障事务
     *
     * @author liuqiuyi
     * @date 2024/1/31 9:22
     */
    @Override
    @Dlock(prefix = RedisKeyUtils.MALL_SKU_LOCK, name = "#lockKey", waitTime = 2, leaseTime = 3)
    public void saveOrUpdateMedicine(WesternMedicineEntity westernMedicineEntity,
                                     WesternMedicineInstructionsEntity westernMedicineInstructionsEntity,
                                     WesternMedicineSpecificationsEntity westernMedicineSpecificationsEntity,
                                     MedicineUsageEntity medicineUsageEntity,
                                     ProductInvoiceConfigEntity invoiceConfigEntity,
                                     String lockKey) {
        TransactionStatus transactionStatus = dataSourceTransactionManager.getTransaction(transactionDefinition);

        try {
            Long medicineId = westernMedicineService.saveOrUpdateEntity(westernMedicineEntity);
            westernMedicineInstructionsEntity.setMedicineId(medicineId);
            westernMedicineInstructionsService.saveOrUpdateEntity(westernMedicineInstructionsEntity);
            westernMedicineSpecificationsEntity.setMedicineId(medicineId);
            Long specId = westernMedicineSpecService.saveOrUpdateEntity(westernMedicineSpecificationsEntity);
            if (Objects.nonNull(medicineUsageEntity)) {
                medicineUsageEntity.setRelationId(specId);
                medicineUsageEntity.setRelationType(1);
                medicineUsageService.saveOrUpdateEntity(medicineUsageEntity);
            }
            productInvoiceConfigService.saveOrUpdateEntity(invoiceConfigEntity);
        } catch (Exception e) {
            dataSourceTransactionManager.rollback(transactionStatus);
            log.error("保存或更新西药材库数据失败,手动回滚事务!老的sku参数为:{},异常信息为:", lockKey, e);
            return;
        }
        dataSourceTransactionManager.commit(transactionStatus);
    }

    /**
     * 保存或者更新健康用品库
     * <p/>加锁并保障事务
     *
     * @author liuqiuyi
     * @date 2024/1/31 9:22
     */
    @Override
    @Dlock(prefix = RedisKeyUtils.MALL_SKU_LOCK, name = "#lockKey", waitTime = 2, leaseTime = 3)
    public void saveOrUpdateProduct(HealthMedicineEntity healthMedicineEntity,
                                    HealthMedicineSpecificationsEntity healthMedicineSpecificationsEntity,
                                    ProductInvoiceConfigEntity invoiceConfigEntity,
                                    List<MedicineDynamicsAttributeEntity> medicineDynamicsAttributeEntityList,
                                    String lockKey) {

        TransactionStatus transactionStatus = dataSourceTransactionManager.getTransaction(transactionDefinition);
        try {
            Long medicineId = healthMedicineService.saveOrUpdateEntity(healthMedicineEntity);
            healthMedicineSpecificationsEntity.setMedicineId(medicineId);
            healthMedicineSpecificationsService.saveOrUpdateEntity(healthMedicineSpecificationsEntity);
            if (Objects.nonNull(invoiceConfigEntity)) {
                productInvoiceConfigService.saveOrUpdateEntity(invoiceConfigEntity);
            }
            medicineDynamicsAttributeService.saveOrUpdateDynamicsAttribute(medicineDynamicsAttributeEntityList);
        } catch (Exception e) {
            dataSourceTransactionManager.rollback(transactionStatus);
            log.error("保存或更新健康用品库数据失败,手动回滚事务!老的sku参数为:{},异常信息为:", lockKey, e);
            return;
        }
        dataSourceTransactionManager.commit(transactionStatus);
    }

    /**
     * 保存或者更新店铺 sku
     * <p/>加锁并保障事务
     *
     * @param storeSkuInfoEntity
     * @author liuqiuyi
     * @date 2024/1/31 17:28
     */
    @Override
    @Dlock(prefix = RedisKeyUtils.MALL_SKU_LOCK, name = "#lockKey", waitTime = 2, leaseTime = 3)
    public void saveOrUpdateSku(StoreSkuInfoEntity storeSkuInfoEntity, String lockKey) {
        TransactionStatus transactionStatus = dataSourceTransactionManager.getTransaction(transactionDefinition);

        try {
            storeSkuInfoService.saveOrUpdateEntity(storeSkuInfoEntity);
        } catch (Exception e) {
            dataSourceTransactionManager.rollback(transactionStatus);
            log.error("保存或更新店铺sku数据失败,手动回滚事务!老的sku参数为:{},异常信息为:", lockKey, e);
            return;
        }
        dataSourceTransactionManager.commit(transactionStatus);
    }
}
