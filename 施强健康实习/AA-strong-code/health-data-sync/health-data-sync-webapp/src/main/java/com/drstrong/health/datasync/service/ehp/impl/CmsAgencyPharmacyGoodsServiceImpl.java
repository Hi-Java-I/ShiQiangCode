package com.drstrong.health.datasync.service.ehp.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.dao.mybatis.ehp.CmsAgencyPharmacyGoodsMapper;
import com.drstrong.health.datasync.model.ehp.entity.CmsAgencyPharmacyGoodsEntity;
import com.drstrong.health.datasync.service.ehp.CmsAgencyPharmacyGoodsService;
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
public class CmsAgencyPharmacyGoodsServiceImpl extends ServiceImpl<CmsAgencyPharmacyGoodsMapper, CmsAgencyPharmacyGoodsEntity> implements CmsAgencyPharmacyGoodsService {
    @Override
    public List<CmsAgencyPharmacyGoodsEntity> queryBySkuId(Long skuId) {
        if (Objects.isNull(skuId)) {
            return Lists.newArrayList();
        }
        return lambdaQuery().eq(CmsAgencyPharmacyGoodsEntity::getSkuId, skuId)
                .eq(CmsAgencyPharmacyGoodsEntity::getInvalid, 0)
                .eq(CmsAgencyPharmacyGoodsEntity::getStatus, 0)
                .list();
    }
}
