package com.drstrong.health.datasync.service.mall.ware.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.dao.mybatis.mall.ware.SkuStockManageMapper;
import com.drstrong.health.datasync.model.mall.ware.SkuStockManageEntity;
import com.drstrong.health.datasync.service.mall.common.IncrementPrimaryKeyService;
import com.drstrong.health.datasync.utils.RedisKeyUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.klock.annotation.Dlock;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author huangpeng
 * @description SupplierSkuServiceImpl
 * @since 2024/2/5
 */
@Slf4j
@Service
@DS(DsName.MALL_WARE)
public class SkuStockManageServiceImpl extends ServiceImpl<SkuStockManageMapper, SkuStockManageEntity> {
    @Resource
    private DataSourceTransactionManager dataSourceTransactionManager;

    @Resource
    private TransactionDefinition transactionDefinition;

    @Resource
    private IncrementPrimaryKeyService incrementPrimaryKeyService;


    @Dlock(prefix = RedisKeyUtils.MALL_SKU_LOCK, name = "#lockKey", waitTime = 2, leaseTime = 3)
    public void saveOrUpdateSkuStock(SkuStockManageEntity skuStockManageEntity, String lockKey) {
        Assert.notNull(skuStockManageEntity, () -> new BusinessException("保存sku库存信息时参数不能为空"));

        TransactionStatus transactionStatus = dataSourceTransactionManager.getTransaction(transactionDefinition);
        try {
            SkuStockManageEntity stockManageEntity = lambdaQuery().eq(SkuStockManageEntity::getSkuCode, skuStockManageEntity.getSkuCode())
                    .eq(SkuStockManageEntity::getSupplierId, skuStockManageEntity.getSupplierId())
                    .eq(SkuStockManageEntity::getDelFlag, 0)
                    .one();
            if (ObjectUtil.isNull(stockManageEntity)) {
                skuStockManageEntity.setId(getIncrementValue());
                save(skuStockManageEntity);
            } else {
                skuStockManageEntity.setId(stockManageEntity.getId());
                updateById(skuStockManageEntity);
            }
        } catch (Exception e) {
            dataSourceTransactionManager.rollback(transactionStatus);
            log.error("保存或更新wms_sku_stock数据失败,手动回滚事务!老的sku参数为:{},异常信息为:", lockKey, e);
            return;
        }
        dataSourceTransactionManager.commit(transactionStatus);
    }

    public Long getIncrementValue() {
        return incrementPrimaryKeyService.getNextIdByTableName("wms_sku_stock");
    }

    /**
     * 校准 sku 的预占和占用信息
     *
     * @author liuqiuyi
     * @date 2024/2/7 17:17
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateSkuStock(List<SkuStockManageEntity> skuStockManageEntityList) {
        if (CollectionUtil.isEmpty(skuStockManageEntityList)) {
            return;
        }
        skuStockManageEntityList.forEach(skuStockManageEntity -> {
            lambdaUpdate().eq(SkuStockManageEntity::getSupplierId, skuStockManageEntity.getSupplierId())
                    .eq(SkuStockManageEntity::getSkuCode, skuStockManageEntity.getSkuCode())
                    .set(ObjectUtil.isNotNull(skuStockManageEntity.getWillQuantity()), SkuStockManageEntity::getWillQuantity, skuStockManageEntity.getWillQuantity())
                    .set(ObjectUtil.isNotNull(skuStockManageEntity.getTakeUpQuantity()), SkuStockManageEntity::getTakeUpQuantity, skuStockManageEntity.getTakeUpQuantity())
                    .update();
        });
    }
}
