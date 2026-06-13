package com.drstrong.health.datasync.service.ehp;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.datasync.model.ehp.entity.Category;

import java.util.List;
import java.util.Set;

/**
 * @author mybatis plus generator
 * @since 2022-11-10
 */
public interface CategoryService extends IService<Category> {

    List<Category> queryByIds(Set<Long> ids);

    Category getById(Long id);
}
