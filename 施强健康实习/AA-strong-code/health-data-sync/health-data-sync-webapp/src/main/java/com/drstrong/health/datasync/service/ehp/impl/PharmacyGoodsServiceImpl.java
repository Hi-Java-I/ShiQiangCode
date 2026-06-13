package com.drstrong.health.datasync.service.ehp.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.dao.mybatis.ehp.PharmacyGoodsEntityMapper;
import com.drstrong.health.datasync.model.ehp.entity.PharmacyGoodsEntity;
import com.drstrong.health.datasync.service.ehp.PharmacyGoodsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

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
public class PharmacyGoodsServiceImpl extends ServiceImpl<PharmacyGoodsEntityMapper, PharmacyGoodsEntity> implements PharmacyGoodsService {
    @Override
    public PharmacyGoodsEntity queryById(Long id) {
        return lambdaQuery().eq(PharmacyGoodsEntity::getId, id).one();
    }

    @Override
    public List<PharmacyGoodsEntity> queryBySkuId(Long skuId) {
        return lambdaQuery().eq(PharmacyGoodsEntity::getSkuId, skuId).list();
    }
}
