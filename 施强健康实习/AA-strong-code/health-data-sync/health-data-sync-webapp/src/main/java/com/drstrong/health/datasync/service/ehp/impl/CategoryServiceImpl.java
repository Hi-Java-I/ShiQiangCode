package com.drstrong.health.datasync.service.ehp.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.dao.mybatis.ehp.CategoryMapper;
import com.drstrong.health.datasync.model.ehp.entity.Category;
import com.drstrong.health.datasync.service.ehp.CategoryService;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

/**
 * @author liuqiuyi
 * @date 2024/2/1 14:58
 */
@Slf4j
@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    @Override
    public List<Category> queryByIds(Set<Long> ids) {
        if (CollectionUtil.isEmpty(ids)) {
            return Lists.newArrayList();
        }
        return lambdaQuery().in(Category::getId, ids).list();
    }

    @Override
    public Category getById(Long id) {
        List<Category> categoryList = queryByIds(Sets.newHashSet(id));
        return CollectionUtil.isEmpty(categoryList) ? null : categoryList.get(0);
    }
}
