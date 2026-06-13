package com.drstrong.health.datasync.service.mall.ware.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.dao.mybatis.mall.product.HealthMedicineMapper;
import com.drstrong.health.datasync.dao.mybatis.mall.product.HealthMedicineSpecificationsMapper;
import com.drstrong.health.datasync.dao.mybatis.mall.product.WesternMedicineMapper;
import com.drstrong.health.datasync.dao.mybatis.mall.product.WesternMedicineSpecificationsMapper;
import com.drstrong.health.datasync.dao.mybatis.mall.ware.SupplierSkuEntityMapper;
import com.drstrong.health.datasync.model.ehp.entity.PharmacyGoodsEntity;
import com.drstrong.health.datasync.model.ehp.entity.WarehouseGoodsEntity;
import com.drstrong.health.datasync.model.mall.product.HealthMedicineEntity;
import com.drstrong.health.datasync.model.mall.product.HealthMedicineSpecificationsEntity;
import com.drstrong.health.datasync.model.mall.product.StoreSkuInfoEntity;
import com.drstrong.health.datasync.model.mall.product.WesternMedicineEntity;
import com.drstrong.health.datasync.model.mall.product.WesternMedicineSpecificationsEntity;
import com.drstrong.health.datasync.model.mall.ware.SupplierSkuEntity;
import com.drstrong.health.datasync.service.cms.impl.CmsUserServiceImpl;
import com.drstrong.health.datasync.service.mall.common.IncrementPrimaryKeyService;
import com.drstrong.health.datasync.service.mall.product.impl.StoreSkuInfoServiceImpl;
import com.drstrong.health.datasync.service.mall.product.operation.ProductMedicineOperationImpl;
import com.drstrong.health.datasync.service.mall.ware.SupplierSkuService;
import com.drstrong.health.datasync.utils.DateUtil;
import com.drstrong.health.datasync.utils.RedisKeyUtils;
import com.drstrong.health.product.model.enums.DelFlagEnum;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.ware.enums.GoodsTypeEnum;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.klock.annotation.Dlock;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * @author huangpeng
 * @description SupplierSkuServiceImpl
 * @since 2024/2/5
 */
@Slf4j
@Service
@DS(DsName.MALL_WARE)
public class SupplierSkuServiceImpl extends ServiceImpl<SupplierSkuEntityMapper, SupplierSkuEntity> implements SupplierSkuService {

    @Resource
    private DataSourceTransactionManager dataSourceTransactionManager;

    @Resource
    private TransactionDefinition transactionDefinition;

    @Resource
    private StoreSkuInfoServiceImpl storeSkuInfoService;

    @Resource
    private ProductMedicineOperationImpl productMedicineOperation;

    @Resource
    private WesternMedicineSpecificationsMapper westernMedicineSpecificationsMapper;

    @Resource
    private WesternMedicineMapper westernMedicineMapper;

    @Resource
    private HealthMedicineMapper healthMedicineMapper;

    @Resource
    private HealthMedicineSpecificationsMapper healthMedicineSpecificationsMapper;

    @Resource
    private IncrementPrimaryKeyService incrementPrimaryKeyService;

    @Resource
    CmsUserServiceImpl cmsUserService;

    /**
     * 获取数据迁移表主键自增ID
     *
     * @return
     */
    @Override
    public Long getIncrementValue() {
        return incrementPrimaryKeyService.getNextIdByTableName("wms_supplier_sku");
    }

    /**
     * 新增/保存供应商商品信息
     *
     * @param supplierSkuEntity 供应商sku
     */
    @Override
    @Dlock(prefix = RedisKeyUtils.MALL_WARE_LOCK_SUPPLIERSKU, name = "#supplierIdAndProductDicCode", waitTime = 2, leaseTime = 3)
    public void saveOrUpdateSupplierSkuEntity(SupplierSkuEntity supplierSkuEntity, String supplierIdAndProductDicCode) {
        TransactionStatus transactionStatus = dataSourceTransactionManager.getTransaction(transactionDefinition);
        try {
            SupplierSkuEntity skuEntity = getBySupplierIdAndProductDicCode(supplierSkuEntity.getSupplierId(), supplierSkuEntity.getProductDicCode());
            if (Objects.isNull(skuEntity)) {
                supplierSkuEntity.setId(getIncrementValue());
                save(supplierSkuEntity);
            } else {
                supplierSkuEntity.setId(skuEntity.getId());
                supplierSkuEntity.setVersion(null);
                updateById(supplierSkuEntity);
            }
        } catch (Exception e) {
            dataSourceTransactionManager.rollback(transactionStatus);
            log.error("保存或更新wms_supplier_sku数据失败,手动回滚事务!参数为:{},异常信息为:", JSONUtil.toJsonStr(supplierSkuEntity), e);
            return;
        }
        dataSourceTransactionManager.commit(transactionStatus);
    }

    /**
     * 同步数据
     */
    @Override
    public void syncSupplierSkuInfo(WarehouseGoodsEntity warehouseGoodsEntity, PharmacyGoodsEntity pharmacyGoodsEntity) {
        // 2.获取供应商id
        Long supplierId = null;
        Long skuId = null;
        if (Objects.nonNull(warehouseGoodsEntity)) {
            supplierId = productMedicineOperation.pharmacyIdSupplierIdMap.get(warehouseGoodsEntity.getWarehouseId());
            skuId = warehouseGoodsEntity.getSkuId();
        } else if (Objects.nonNull(pharmacyGoodsEntity)) {
            supplierId = productMedicineOperation.pharmacyIdSupplierIdMap.get(pharmacyGoodsEntity.getPharmacyId());
            skuId = pharmacyGoodsEntity.getSkuId();
        }
        if (Objects.isNull(supplierId)) {
            log.error("未找到新的供应商id，药房参数为：{}，药店参数为：{}", JSONUtil.toJsonStr(warehouseGoodsEntity), JSONUtil.toJsonStr(pharmacyGoodsEntity));
            return;
        }
        // 3.获取新的sku
        List<StoreSkuInfoEntity> storeSkuInfoEntityList = storeSkuInfoService.getByOldSkuId(skuId);
        if (CollectionUtils.isEmpty(storeSkuInfoEntityList)) {
            log.error("根据老的skuId未查询到数据，不处理,药房参数为：{}，药店参数为：{}", JSONUtil.toJsonStr(warehouseGoodsEntity), JSONUtil.toJsonStr(pharmacyGoodsEntity));
            return;
        }
        // 4.更新或者保存
        StoreSkuInfoEntity storeSkuInfoEntity = storeSkuInfoEntityList.get(0);
        SupplierSkuEntity supplierSkuEntity = new SupplierSkuEntity();
        supplierSkuEntity.setSupplierId(supplierId);
        supplierSkuEntity.setProductDicCode(storeSkuInfoEntity.getMedicineCode());
        // 老的sku名称，就是现在的csku名称，所以可以直接取
        supplierSkuEntity.setProductDicName(storeSkuInfoEntity.getSkuName());
        if (Objects.nonNull(warehouseGoodsEntity)) {
            supplierSkuEntity.setGoodsCode(storeSkuInfoEntity.getOldSkuId().toString());
            supplierSkuEntity.setChangedAt(DateUtil.dateToLocalDateTime(warehouseGoodsEntity.getCreatedAt()));
            supplierSkuEntity.setChangedBy(cmsUserService.getUserIdByCmsName(warehouseGoodsEntity.getCreatedBy()));
            supplierSkuEntity.setCreatedAt(DateUtil.dateToLocalDateTime(warehouseGoodsEntity.getCreatedAt()));
            supplierSkuEntity.setCreatedBy(cmsUserService.getUserIdByCmsName(warehouseGoodsEntity.getCreatedBy()));
        } else {
            supplierSkuEntity.setGoodsCode(pharmacyGoodsEntity.getGoodsId());
            supplierSkuEntity.setChangedAt(DateUtil.dateToLocalDateTime(pharmacyGoodsEntity.getCreatedAt()));
            supplierSkuEntity.setChangedBy(cmsUserService.getUserIdByCmsName(pharmacyGoodsEntity.getCreatedBy()));
            supplierSkuEntity.setCreatedAt(DateUtil.dateToLocalDateTime(pharmacyGoodsEntity.getCreatedAt()));
            supplierSkuEntity.setCreatedBy(cmsUserService.getUserIdByCmsName(pharmacyGoodsEntity.getCreatedBy()));
        }
        //待ware服务的库存同步定时任务执行即可
        supplierSkuEntity.setPhysicalQuantity(null);
        if (Objects.nonNull(warehouseGoodsEntity)) {
            supplierSkuEntity.setGoodsStatus(ObjectUtil.equal(warehouseGoodsEntity.getStatus(), 1) ? 0 : 1);
        }
        if (Objects.nonNull(pharmacyGoodsEntity)) {
            supplierSkuEntity.setGoodsStatus(ObjectUtil.equal(pharmacyGoodsEntity.getStatus(), 1) ? 0 : 1);
        }
        supplierSkuEntity.setBackstageCategoryId(storeSkuInfoEntity.getBackCategoryInfo());
        supplierSkuEntity.setGoodsType(GoodsTypeEnum.productTypeCodeToGoodsType(storeSkuInfoEntity.getSkuType()));
        supplierSkuEntity.setVersion(0);
        supplierSkuEntity.setDelFlag(DelFlagEnum.UN_DELETED.getCode());

        SupplierSkuService supplierSkuService = SpringUtil.getBean(SupplierSkuService.class);
        supplierSkuService.saveOrUpdateSupplierSkuEntity(supplierSkuEntity, supplierSkuEntity.getSupplierId() + StrUtil.COLON + supplierSkuEntity.getProductDicCode());
    }

    private String getProductDicName(StoreSkuInfoEntity storeSkuInfoEntity) {
        String productDicName = "";
        if (ProductTypeEnum.MEDICINE.getCode().equals(storeSkuInfoEntity.getSkuType()) || ProductTypeEnum.CHINESE_PATENT.getCode().equals(storeSkuInfoEntity.getSkuType())) {
            LambdaQueryWrapper<WesternMedicineSpecificationsEntity> queryWrapper = new LambdaQueryWrapper<WesternMedicineSpecificationsEntity>()
                    .eq(WesternMedicineSpecificationsEntity::getSpecCode, storeSkuInfoEntity.getMedicineCode())
                    .eq(WesternMedicineSpecificationsEntity::getDelFlag, DelFlagEnum.UN_DELETED.getCode());
            WesternMedicineSpecificationsEntity westernMedicineSpecificationsEntity = westernMedicineSpecificationsMapper.selectOne(queryWrapper);
            if (Objects.nonNull(westernMedicineSpecificationsEntity)) {
                LambdaQueryWrapper<WesternMedicineEntity> lambdaQueryWrapper = new LambdaQueryWrapper<WesternMedicineEntity>()
                        .eq(WesternMedicineEntity::getId, westernMedicineSpecificationsEntity.getMedicineId())
                        .eq(WesternMedicineEntity::getDelFlag, DelFlagEnum.UN_DELETED.getCode());
                WesternMedicineEntity westernMedicineEntity = westernMedicineMapper.selectOne(lambdaQueryWrapper);
                if (Objects.nonNull(westernMedicineEntity)) {
                    productDicName = westernMedicineEntity.getFullName() + " " + westernMedicineSpecificationsEntity.getSpecName();
                }
            }
        } else if (ProductTypeEnum.HEALTH.getCode().equals(storeSkuInfoEntity.getSkuType())) {
            LambdaQueryWrapper<HealthMedicineSpecificationsEntity> lambdaQueryWrapper = new LambdaQueryWrapper<HealthMedicineSpecificationsEntity>()
                    .eq(HealthMedicineSpecificationsEntity::getSpecCode, storeSkuInfoEntity.getMedicineCode())
                    .eq(HealthMedicineSpecificationsEntity::getDelFlag, DelFlagEnum.UN_DELETED.getCode());
            HealthMedicineSpecificationsEntity healthMedicineSpecificationsEntity = healthMedicineSpecificationsMapper.selectOne(lambdaQueryWrapper);
            if (Objects.nonNull(healthMedicineSpecificationsEntity)) {
                LambdaQueryWrapper<HealthMedicineEntity> queryWrapper = new LambdaQueryWrapper<HealthMedicineEntity>()
                        .eq(HealthMedicineEntity::getId, healthMedicineSpecificationsEntity.getMedicineId())
                        .eq(HealthMedicineEntity::getDelFlag, DelFlagEnum.UN_DELETED.getCode());
                HealthMedicineEntity healthMedicineEntity = healthMedicineMapper.selectOne(queryWrapper);
                if (Objects.nonNull(healthMedicineEntity)) {
                    productDicName = healthMedicineEntity.getFullName() + " " + healthMedicineSpecificationsEntity.getPackingSpec();
                }
            }
        }
        return productDicName;
    }

    public SupplierSkuEntity getBySupplierIdAndProductDicCode(Long supplierId, String productDicCode) {
        if (Objects.isNull(supplierId) || StringUtil.isEmpty(productDicCode)) {
            return null;
        }
        LambdaQueryWrapper<SupplierSkuEntity> queryWrapper = new LambdaQueryWrapper<SupplierSkuEntity>()
                .eq(SupplierSkuEntity::getSupplierId, supplierId)
                .eq(SupplierSkuEntity::getProductDicCode, productDicCode)
                .eq(SupplierSkuEntity::getDelFlag, 0);
        return baseMapper.selectOne(queryWrapper);
    }

}
