package com.drstrong.health.datasync.service.ehp.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.dao.mybatis.ehp.WarehouseGoodsMapper;
import com.drstrong.health.datasync.model.ehp.entity.WarehouseGoodsEntity;
import com.drstrong.health.datasync.service.ehp.WarehouseGoodsService;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 单品表 服务实现类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-10
 */
@Service
@Slf4j
public class WarehouseGoodsServiceImpl extends ServiceImpl<WarehouseGoodsMapper, WarehouseGoodsEntity> implements WarehouseGoodsService {

    @Override
    public WarehouseGoodsEntity queryById(Long id) {
        return lambdaQuery().eq(WarehouseGoodsEntity::getId, id).one();
    }

    @Override
    public List<WarehouseGoodsEntity> queryBySkuId(Long skuId) {
        if (Objects.isNull(skuId)) {
            return Lists.newArrayList();
        }
        return lambdaQuery().eq(WarehouseGoodsEntity::getSkuId, skuId).list();
    }
}
