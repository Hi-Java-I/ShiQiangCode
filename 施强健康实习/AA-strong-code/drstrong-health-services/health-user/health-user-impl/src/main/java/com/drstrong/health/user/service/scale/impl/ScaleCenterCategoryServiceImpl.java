package com.drstrong.health.user.service.scale.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.user.dao.ScaleCenterCategoryMapper;
import com.drstrong.health.user.entity.scale.ScaleCenterCategoryEntity;
import com.drstrong.health.user.service.scale.IScaleCenterCategoryService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/9/16 14:47
 * @ClassName: ScaleCenterCategoryServiceImpl
 * @Description : 量表中心分类关联ServiceImpl
 */
@Service
@Slf4j
public class ScaleCenterCategoryServiceImpl extends ServiceImpl<ScaleCenterCategoryMapper, ScaleCenterCategoryEntity> implements IScaleCenterCategoryService {

    @Override
    public List<ScaleCenterCategoryEntity> queryScaleCenterCategoryByCategoryIds(List<Long> categoryIdList) {
        if (CollectionUtil.isEmpty(categoryIdList)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<ScaleCenterCategoryEntity> wrapper = Wrappers.<ScaleCenterCategoryEntity>lambdaQuery()
                .in(ScaleCenterCategoryEntity::getCategoryId, categoryIdList)
                .eq(ScaleCenterCategoryEntity::getDelFlag, DelFlagEnum.NO.getValue());
        return this.list(wrapper);
    }
}
