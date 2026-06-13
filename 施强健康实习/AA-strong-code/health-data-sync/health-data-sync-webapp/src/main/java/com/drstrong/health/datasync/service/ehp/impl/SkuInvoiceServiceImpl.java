package com.drstrong.health.datasync.service.ehp.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.dao.mybatis.ehp.SkuInvoiceMapper;
import com.drstrong.health.datasync.model.ehp.entity.SkuInvoiceEntity;
import com.drstrong.health.datasync.service.ehp.SkuInvoiceService;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

/**
 * <p>
 * 商品主表 服务实现类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-10
 */
@Slf4j
@Service
public class SkuInvoiceServiceImpl extends ServiceImpl<SkuInvoiceMapper, SkuInvoiceEntity> implements SkuInvoiceService {

    @Override
    public SkuInvoiceEntity queryBySkuId(Long skuId) {
        if (ObjectUtil.isNull(skuId)) {
            return null;
        }
        return lambdaQuery().eq(SkuInvoiceEntity::getSkuId, skuId).one();
    }

    @Override
    public List<SkuInvoiceEntity> listBySkuIds(Set<Long> oldSkuIds) {
        if (CollectionUtil.isEmpty(oldSkuIds)) {
            return Lists.newArrayList();
        }
        return lambdaQuery().in(SkuInvoiceEntity::getSkuId, oldSkuIds)
                .select(SkuInvoiceEntity::getSkuId, SkuInvoiceEntity::getInvoiceCode, SkuInvoiceEntity::getTaxRate)
                .list();
    }
}
