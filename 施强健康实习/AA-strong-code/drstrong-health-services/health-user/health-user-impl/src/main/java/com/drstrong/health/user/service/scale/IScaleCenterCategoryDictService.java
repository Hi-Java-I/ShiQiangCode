package com.drstrong.health.user.service.scale;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.user.entity.scale.ScaleCenterCategoryDictEntity;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/9/16 14:41
 * @ClassName: IScaleCenterCategoryDictService
 * @Description : 量表分类字典Service
 */
public interface IScaleCenterCategoryDictService extends IService<ScaleCenterCategoryDictEntity> {

    /**
     * 根据分类编码列表批量查询分类及其子分类（自定义控制）
     *
     * @param categoryCodeList 分类编码列表
     * @param subTreeFlag 是否返回子分类
     * @return 分类字典List
     */
    List<ScaleCenterCategoryDictEntity> queryScaleCategoryByCategoryCodes(List<String> categoryCodeList, Boolean subTreeFlag);

    /**
     * 根据分类类别查询分类字典List
     *
     * @param categoryType 分类类别
     * @return 分类字典List
     */
    List<ScaleCenterCategoryDictEntity> queryScaleCategoryDictByCategoryType(String categoryType);

    /**
     * 查询所有分类字典
     *
     * @return 分类字典List
     */
    List<ScaleCenterCategoryDictEntity> queryAllScaleCenterCategoryList();
}
