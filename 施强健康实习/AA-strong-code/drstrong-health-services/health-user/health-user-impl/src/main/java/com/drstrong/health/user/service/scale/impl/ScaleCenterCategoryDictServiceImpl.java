package com.drstrong.health.user.service.scale.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.user.dao.ScaleCenterCategoryDictMapper;
import com.drstrong.health.user.entity.scale.ScaleCenterCategoryDictEntity;
import com.drstrong.health.user.enums.ScaleCategoryStatusEnum;
import com.drstrong.health.user.service.scale.IScaleCenterCategoryDictService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author Zan
 * @Create 2025/9/16 14:41
 * @ClassName: ScaleCenterCategoryDictServiceImpl
 * @Description : 量表分类字典ServiceImpl
 */
@Service
@Slf4j
public class ScaleCenterCategoryDictServiceImpl extends ServiceImpl<ScaleCenterCategoryDictMapper, ScaleCenterCategoryDictEntity> implements IScaleCenterCategoryDictService {

    @Override
    public List<ScaleCenterCategoryDictEntity> queryScaleCategoryByCategoryCodes(List<String> categoryCodeList, Boolean subTreeFlag) {
        if (CollectionUtil.isEmpty(categoryCodeList)) {
            return Lists.newArrayList();
        }

        // 查出根分类
        LambdaQueryWrapper<ScaleCenterCategoryDictEntity> wrapper = Wrappers.<ScaleCenterCategoryDictEntity>lambdaQuery()
                .in(ScaleCenterCategoryDictEntity::getCategoryCode, categoryCodeList)
                .eq(ScaleCenterCategoryDictEntity::getCategoryStatus, ScaleCategoryStatusEnum.ENABLE.getCode())
                .eq(ScaleCenterCategoryDictEntity::getDelFlag, DelFlagEnum.NO.getValue());
        List<ScaleCenterCategoryDictEntity> rootCategoryList = this.list(wrapper);

        if (CollectionUtil.isEmpty(rootCategoryList)) {
            return Lists.newArrayList();
        }

        if (subTreeFlag) {
            // 一次性查出所有分类
            List<ScaleCenterCategoryDictEntity> allCategoryList = this.list(Wrappers.emptyWrapper());

            // parentId -> children
            Map<Long, List<ScaleCenterCategoryDictEntity>> childrenCategoryDictMap = allCategoryList.stream().collect(Collectors.groupingBy(ScaleCenterCategoryDictEntity::getParentId));

            // 结果集
            List<ScaleCenterCategoryDictEntity> result = new ArrayList<>(rootCategoryList);

            for (ScaleCenterCategoryDictEntity rootCategory : rootCategoryList) {
                collectChildrenRecursively(rootCategory.getId(), childrenCategoryDictMap, result);
            }
            return result;
        } else {
            return rootCategoryList;
        }
    }

    /**
     * 递归收集子分类
     */
    private void collectChildrenRecursively(Long parentId, Map<Long, List<ScaleCenterCategoryDictEntity>> childrenCategoryDictMap, List<ScaleCenterCategoryDictEntity> result) {
        List<ScaleCenterCategoryDictEntity> childrenCategoryDictList = childrenCategoryDictMap.get(parentId);
        if (CollectionUtil.isEmpty(childrenCategoryDictList)) {
            return;
        }
        result.addAll(childrenCategoryDictList);
        for (ScaleCenterCategoryDictEntity childCategoryDict : childrenCategoryDictList) {
            collectChildrenRecursively(childCategoryDict.getId(), childrenCategoryDictMap, result);
        }
    }

    @Override
    public List<ScaleCenterCategoryDictEntity> queryScaleCategoryDictByCategoryType(String categoryType) {
        if (StrUtil.isEmpty(categoryType)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<ScaleCenterCategoryDictEntity> wrapper = Wrappers.<ScaleCenterCategoryDictEntity>lambdaQuery()
                .eq(ScaleCenterCategoryDictEntity::getCategoryType, categoryType)
                .eq(ScaleCenterCategoryDictEntity::getCategoryStatus, ScaleCategoryStatusEnum.ENABLE.getCode())
                .eq(ScaleCenterCategoryDictEntity::getDelFlag, DelFlagEnum.NO.getValue());
        return this.list(wrapper);
    }

    @Override
    public List<ScaleCenterCategoryDictEntity> queryAllScaleCenterCategoryList() {
        LambdaQueryWrapper<ScaleCenterCategoryDictEntity> wrapper = Wrappers.<ScaleCenterCategoryDictEntity>lambdaQuery()
                .eq(ScaleCenterCategoryDictEntity::getCategoryStatus, ScaleCategoryStatusEnum.ENABLE.getCode())
                .eq(ScaleCenterCategoryDictEntity::getDelFlag, DelFlagEnum.NO.getValue());
        return this.list(wrapper);
    }
}
