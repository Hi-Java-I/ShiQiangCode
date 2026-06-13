package com.drstrong.health.user.service.scale.center.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.user.dao.ScaleCenterMapper;
import com.drstrong.health.user.entity.scale.ScaleCenterCategoryDictEntity;
import com.drstrong.health.user.entity.scale.ScaleCenterCategoryEntity;
import com.drstrong.health.user.entity.scale.ScaleCenterEntity;
import com.drstrong.health.user.enums.ScaleCenterStatusEnum;
import com.drstrong.health.user.service.scale.IScaleCenterCategoryDictService;
import com.drstrong.health.user.service.scale.IScaleCenterCategoryService;
import com.drstrong.health.user.service.scale.center.IScaleCenterBaseService;
import com.drstrong.health.user.service.scale.center.IScaleCenterTreeService;
import com.drstrong.health.user.vo.scale.ScaleCategoryVO;
import com.drstrong.health.user.vo.scale.ScaleSimpleVO;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author Zan
 * @Create 2025/9/25 10:50
 * @ClassName: ScaleCenterTreeServiceImpl
 * @Description : 量表分类树服务Impl
 */
@Service
@Slf4j
public class ScaleCenterTreeServiceImpl extends ServiceImpl<ScaleCenterMapper, ScaleCenterEntity> implements IScaleCenterTreeService {

    @Resource
    private IScaleCenterCategoryDictService scaleCenterCategoryDictService;

    @Resource
    private IScaleCenterCategoryService scaleCenterCategoryService;

    @Resource
    private IScaleCenterBaseService scaleCenterBaseService;

    /**
     * 获取指定分类下的量表分类树（包含量表信息）
     *
     * @param categoryCodeList   分类编码列表
     * @param subTreeFlag 判断是否需要查出对应子树
     * @param scaleInfoFlag  是否包含量表详细信息
     * @return 分类树列表
     */
    @Override
    public List<ScaleCategoryVO> queryScaleCategoryTreeByCategoryCodeList(List<String> categoryCodeList, Boolean subTreeFlag, Boolean scaleInfoFlag) {
        // 参数校验
        if (CollectionUtil.isEmpty(categoryCodeList)) {
            return Lists.newArrayList();
        }

        // 查询分类数据
        List<ScaleCenterCategoryDictEntity> categoryList = scaleCenterCategoryDictService.queryScaleCategoryByCategoryCodes(categoryCodeList, subTreeFlag);
        if (CollectionUtil.isEmpty(categoryList)) {
            return Lists.newArrayList();
        }

        // 构建父分类ID到子分类列表的映射，并按排序字段排序
        Map<Long, List<ScaleCenterCategoryDictEntity>> childrenCategoryDictMap = categoryList.stream().collect(Collectors.groupingBy(ScaleCenterCategoryDictEntity::getParentId));
        // 对每个父分类下的子分类按排序字段排序
        childrenCategoryDictMap.values().forEach(children -> children.sort(Comparator.comparingInt(ScaleCenterCategoryDictEntity::getSortOrder)));
        // 构建分类编码到分类ID的映射
        Map<String, Long> codeToIdMap = categoryList.stream().collect(Collectors.toMap(ScaleCenterCategoryDictEntity::getCategoryCode, ScaleCenterCategoryDictEntity::getId, (v1, v2) -> v1));

        // 查询量表关联信息
        List<Long> categoryIds = categoryList.stream().map(ScaleCenterCategoryDictEntity::getId).collect(Collectors.toList());
        List<ScaleCenterCategoryEntity> scaleCenterCategoryEntityList = scaleCenterCategoryService.queryScaleCenterCategoryByCategoryIds(categoryIds);
        // 分类关联量表Map
        Map<Long, List<ScaleCenterCategoryEntity>> categoryRelationScaleMap = scaleCenterCategoryEntityList.stream().collect(Collectors.groupingBy(ScaleCenterCategoryEntity::getCategoryId));

        // 查询量表详细信息
        Map<Long, ScaleSimpleVO> scaleInfoMap = Maps.newHashMap();
        if (scaleInfoFlag && CollectionUtil.isNotEmpty(scaleCenterCategoryEntityList)) {
            List<Long> scaleIds = scaleCenterCategoryEntityList.stream().map(ScaleCenterCategoryEntity::getScaleCenterId).distinct().collect(Collectors.toList());
            scaleInfoMap = queryScaleInfoMap(scaleIds);
        }

        // 构建分类树
        List<ScaleCategoryVO> result = new ArrayList<>();
        for (String categoryCode : categoryCodeList) {
            // 先找到父节点
            ScaleCenterCategoryDictEntity rootCategory = categoryList.stream().filter(c -> categoryCode.equals(c.getCategoryCode())).findFirst().orElse(null);
            if (ObjectUtil.isNull(rootCategory)) {
                continue;
            }
            ScaleCategoryVO rootScaleCategoryVO;
            if (subTreeFlag) {
                rootScaleCategoryVO = buildCategoryTree(rootCategory, childrenCategoryDictMap, scaleInfoFlag, categoryRelationScaleMap, scaleInfoMap, codeToIdMap);
            } else {
                rootScaleCategoryVO = convertToVO(rootCategory);
                if (scaleInfoFlag) {
                    rootScaleCategoryVO.setScaleSimpleVOList(new ArrayList<>());
                    setScaleInfoForCategory(rootScaleCategoryVO, categoryRelationScaleMap, scaleInfoMap);
                }
            }
            result.add(rootScaleCategoryVO);
        }
        return result;
    }

    /**
     * 从分类树中提取所有的量表数据（递归提取）
     *
     * @param scaleCategoryVOList 分类列表
     * @return 所有量表的列表
     */
    @Override
    public List<ScaleSimpleVO> extractAllScalesFromCategoryList(List<ScaleCategoryVO> scaleCategoryVOList) {
        List<ScaleSimpleVO> allScales = new ArrayList<>();

        if (CollectionUtil.isEmpty(scaleCategoryVOList)) {
            return Lists.newArrayList();
        }

        for (ScaleCategoryVO scaleCategoryVO : scaleCategoryVOList) {
            // 添加当前分类的量表
            if (CollectionUtil.isNotEmpty(scaleCategoryVO.getScaleSimpleVOList())) {
                allScales.addAll(scaleCategoryVO.getScaleSimpleVOList());
            }

            // 递归添加子分类的量表
            if (CollectionUtil.isNotEmpty(scaleCategoryVO.getScaleCategoryVOList())) {
                allScales.addAll(extractAllScalesFromCategoryList(scaleCategoryVO.getScaleCategoryVOList()));
            }
        }

        return allScales;
    }

    /**
     * 批量查询量表信息并构建ID到VO的映射
     */
    private Map<Long, ScaleSimpleVO> queryScaleInfoMap(List<Long> scaleIds) {
        List<ScaleCenterEntity> scaleList = scaleCenterBaseService.queryScaleSimpleInfoByIds(scaleIds, ScaleCenterStatusEnum.ENABLE.getValue());
        List<ScaleSimpleVO> scaleVOList = convertToScaleSimpleVOList(scaleList);
        return scaleVOList.stream().collect(Collectors.toMap(ScaleSimpleVO::getScaleCenterId, dto -> dto, (v1, v2) -> v1));
    }

    /**
     * 构建分类树结构（递归找子树）
     */
    private ScaleCategoryVO buildCategoryTree(ScaleCenterCategoryDictEntity category, Map<Long, List<ScaleCenterCategoryDictEntity>> childrenMap,
                                              Boolean scaleInfoFlag, Map<Long, List<ScaleCenterCategoryEntity>> categoryRelationScaleMap,
                                              Map<Long, ScaleSimpleVO> scaleInfoMap, Map<String, Long> codeToIdMap) {
        // 转换为VO对象
        ScaleCategoryVO categoryVO = convertToVO(category);

        // 设置量表信息
        if (scaleInfoFlag) {
            categoryVO.setScaleSimpleVOList(new ArrayList<>());
            setScaleInfoForCategory(categoryVO, categoryRelationScaleMap, scaleInfoMap);
        }

        // 递归构建子分类
        Long categoryId = codeToIdMap.get(category.getCategoryCode());
        List<ScaleCenterCategoryDictEntity> children = childrenMap.get(categoryId);

        if (CollectionUtil.isNotEmpty(children)) {
            for (ScaleCenterCategoryDictEntity child : children) {
                ScaleCategoryVO childVO = buildCategoryTree(child, childrenMap, scaleInfoFlag, categoryRelationScaleMap, scaleInfoMap, codeToIdMap);
                // 父树添加子树
                categoryVO.getScaleCategoryVOList().add(childVO);
            }
        }

        return categoryVO;
    }

    /**
     * 为分类VO设置量表信息
     */
    private void setScaleInfoForCategory(ScaleCategoryVO categoryVO, Map<Long, List<ScaleCenterCategoryEntity>> categoryRelationScaleMap, Map<Long, ScaleSimpleVO> scaleInfoMap) {
        List<ScaleCenterCategoryEntity> relations = categoryRelationScaleMap.get(categoryVO.getCategoryId());
        if (CollectionUtil.isEmpty(relations)) {
            return;
        }

        List<ScaleSimpleVO> scaleList = relations.stream()
                .map(relation -> scaleInfoMap.get(relation.getScaleCenterId()))
                .filter(ObjectUtil::isNotNull)
                .collect(Collectors.toList());

        categoryVO.setScaleSimpleVOList(scaleList);

        // 排序
        if (CollectionUtil.isNotEmpty(categoryVO.getScaleSimpleVOList())) {
            categoryVO.getScaleSimpleVOList().sort(Comparator.comparing(ScaleSimpleVO::getScaleSort));
        }
    }

    /**
     * 将ScaleCenter列表转换为ScaleSimpleVO列表
     */
    @Override
    public List<ScaleSimpleVO> convertToScaleSimpleVOList(List<ScaleCenterEntity> scaleCenterEntityList) {
        if (CollectionUtil.isEmpty(scaleCenterEntityList)) {
            return Lists.newArrayList();
        }

        return scaleCenterEntityList.stream()
                .map(this::convertToScaleSimpleVO)
                .collect(Collectors.toList());
    }

    /**
     * 将单个ScaleCenter转换为ScaleSimpleVO
     */
    @Override
    public ScaleSimpleVO convertToScaleSimpleVO(ScaleCenterEntity scaleCenterEntity) {
        if (ObjectUtil.isNull(scaleCenterEntity)) {
            return null;
        }

        return ScaleSimpleVO.builder()
                .scaleCenterId(scaleCenterEntity.getId())
                .scaleType(scaleCenterEntity.getScaleType())
                .scaleId(scaleCenterEntity.getScaleId())
                .scaleName(scaleCenterEntity.getScaleName())
                .scaleSubtitle(scaleCenterEntity.getScaleSubtitle())
                .scaleCoverImg(scaleCenterEntity.getScaleCoverImg())
                .scaleUsageCount(scaleCenterEntity.getScaleUsageCount())
                .selfDesignName(scaleCenterEntity.getSelfDesignName())
                .scaleSort(scaleCenterEntity.getScaleSort())
                .build();
    }

    /**
     * 将ScaleCategoryDict转换为ScaleCategoryVO
     */
    private ScaleCategoryVO convertToVO(ScaleCenterCategoryDictEntity category) {
        return ScaleCategoryVO.builder()
                .categoryId(category.getId())
                .categoryType(category.getCategoryType())
                .categoryCode(category.getCategoryCode())
                .categoryName(category.getCategoryName())
                .categorySubtitle(category.getCategorySubtitle())
                .categoryIcon(category.getCategoryIcon())
                .sortOrder(category.getSortOrder())
                .scaleCategoryVOList(new ArrayList<>())
                .build();
    }
}
