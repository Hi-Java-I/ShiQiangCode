package com.drstrong.health.datasync.service.mall.product.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.dao.mybatis.mall.product.StoreSkuInfoMapper;
import com.drstrong.health.datasync.model.mall.product.StoreSkuInfoEntity;
import com.drstrong.health.datasync.service.mall.common.IncrementPrimaryKeyService;
import com.drstrong.health.product.model.enums.DelFlagEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * <p>
 * 药品规格用法用量 服务实现类
 * </p>
 *
 * @author zzw
 * @since 2023-06-07
 */
@Service
@Slf4j
public class StoreSkuInfoServiceImpl extends ServiceImpl<StoreSkuInfoMapper, StoreSkuInfoEntity> {
    @Resource
    private IncrementPrimaryKeyService incrementPrimaryKeyService;

    public void saveOrUpdateEntity(StoreSkuInfoEntity storeSkuInfoEntity) {
        StoreSkuInfoEntity skuInfoEntity = lambdaQuery().eq(StoreSkuInfoEntity::getStoreId, storeSkuInfoEntity.getStoreId())
                .eq(StoreSkuInfoEntity::getMedicineCode, storeSkuInfoEntity.getMedicineCode())
                .eq(StoreSkuInfoEntity::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .one();
        if (ObjectUtil.isNull(skuInfoEntity)) {
            storeSkuInfoEntity.setId(getIncrementValue());
            save(storeSkuInfoEntity);
        } else {
            storeSkuInfoEntity.setId(skuInfoEntity.getId());
            storeSkuInfoEntity.setSkuCode(skuInfoEntity.getSkuCode());
            storeSkuInfoEntity.setVersion(null);
            updateById(storeSkuInfoEntity);
        }
    }


    public Long getIncrementValue() {
        return incrementPrimaryKeyService.getNextIdByTableName("pms_store_sku_info");
    }

    public StoreSkuInfoEntity getByOldSkuIdAndStoreId(Long oldSkuId, Long storeId) {
        if (Objects.isNull(oldSkuId) || Objects.isNull(storeId)) {
            return null;
        }
        LambdaQueryWrapper<StoreSkuInfoEntity> queryWrapper = new LambdaQueryWrapper<StoreSkuInfoEntity>()
                .eq(StoreSkuInfoEntity::getOldSkuId, oldSkuId)
                .eq(StoreSkuInfoEntity::getStoreId, storeId)
                .eq(StoreSkuInfoEntity::getDelFlag, DelFlagEnum.UN_DELETED.getCode());
        return baseMapper.selectOne(queryWrapper);
    }

    public List<StoreSkuInfoEntity> getByOldSkuId(Long oldSkuId) {
        if (Objects.isNull(oldSkuId)) {
            return Lists.newArrayList();
        }
        return lambdaQuery().eq(StoreSkuInfoEntity::getOldSkuId, oldSkuId)
                .eq(StoreSkuInfoEntity::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .list();
    }

    public List<StoreSkuInfoEntity> queryOldSkuIdBySkuIds(Set<Long> skuIds) {
        if (Objects.isNull(skuIds)) {
            return Lists.newArrayList();
        }
        return lambdaQuery().eq(StoreSkuInfoEntity::getId, skuIds)
                .eq(StoreSkuInfoEntity::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .select(StoreSkuInfoEntity::getId, StoreSkuInfoEntity::getOldSkuId)
                .list();
    }
}
