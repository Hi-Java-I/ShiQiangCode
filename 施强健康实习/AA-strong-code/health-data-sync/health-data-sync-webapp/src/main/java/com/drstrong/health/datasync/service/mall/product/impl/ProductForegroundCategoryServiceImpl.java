package com.drstrong.health.datasync.service.mall.product.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.dao.mybatis.mall.product.PmsProductForegroundCategoryMapper;
import com.drstrong.health.product.model.entity.category.v4.PmsProductForegroundCategoryEntity;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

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
public class ProductForegroundCategoryServiceImpl extends ServiceImpl<PmsProductForegroundCategoryMapper, PmsProductForegroundCategoryEntity> {

    public List<Long> getNewForegroundCategoryId(Set<String> oldCategoryName) {
        if (CollectionUtil.isEmpty(oldCategoryName)) {
            return Lists.newArrayList();
        }
        List<PmsProductForegroundCategoryEntity> productForegroundCategoryEntityList = lambdaQuery().in(PmsProductForegroundCategoryEntity::getCategoryName, oldCategoryName)
                .eq(PmsProductForegroundCategoryEntity::getDelFlag, 0).list();
        return productForegroundCategoryEntityList.stream().map(PmsProductForegroundCategoryEntity::getId).collect(Collectors.toList());
    }

    public List<Long> getNewForegroundCategoryId(String oldCategoryName) {
        return getNewForegroundCategoryId(Sets.newHashSet(oldCategoryName));
    }
}
