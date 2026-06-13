package com.drstrong.health.user.service.scale;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.user.entity.scale.ScaleCenterCategoryEntity;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/9/16 14:46
 * @ClassName: IScaleCenterCategoryService
 * @Description : 量表中心分类关联Service
 */
public interface IScaleCenterCategoryService extends IService<ScaleCenterCategoryEntity> {

    /**
     * 通过分类ID批量查询关联量表ID
     *
     * @param categoryIdList 分类ID列表
     * @return 关联量表记录
     */
    List<ScaleCenterCategoryEntity> queryScaleCenterCategoryByCategoryIds(List<Long> categoryIdList);
}
