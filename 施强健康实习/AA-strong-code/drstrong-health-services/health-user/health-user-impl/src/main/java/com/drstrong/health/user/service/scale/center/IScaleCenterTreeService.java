package com.drstrong.health.user.service.scale.center;

import com.drstrong.health.user.entity.scale.ScaleCenterEntity;
import com.drstrong.health.user.vo.scale.ScaleCategoryVO;
import com.drstrong.health.user.vo.scale.ScaleSimpleVO;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/9/24 9:46
 * @ClassName: IScaleCenterTreeService
 * @Description : 量表分类树服务
 */
public interface IScaleCenterTreeService {

    /**
     * 根据分类编码查询分类树
     *
     * @param categoryCodeList  分类编码列表
     * @param subTreeFlag 判断是否需要查出对应子树
     * @param scaleInfoFlag 判断是否需要带上量表信息
     * @return 分类关联量表VO类
     */
    List<ScaleCategoryVO> queryScaleCategoryTreeByCategoryCodeList(List<String> categoryCodeList, Boolean subTreeFlag, Boolean scaleInfoFlag);

    /**
     * 从分类树中提取所有的量表数据（递归提取）
     *
     * @param scaleCategoryVOList 分类树
     * @return 量表简易信息VO
     */
    List<ScaleSimpleVO> extractAllScalesFromCategoryList(List<ScaleCategoryVO> scaleCategoryVOList);

    /**
     * 批量将ScaleCenter列表转换为ScaleSimpleVO列表
     *
     * @param scaleCenterEntityList 量表中心List
     * @return 量表简易信息VO
     */
    List<ScaleSimpleVO> convertToScaleSimpleVOList(List<ScaleCenterEntity> scaleCenterEntityList);

    /**
     * 将ScaleCenter列表转换为ScaleSimpleVO列表
     *
     * @param scaleCenterEntity 量表中心
     * @return 量表简易信息VO
     */
    ScaleSimpleVO convertToScaleSimpleVO(ScaleCenterEntity scaleCenterEntity);
}
