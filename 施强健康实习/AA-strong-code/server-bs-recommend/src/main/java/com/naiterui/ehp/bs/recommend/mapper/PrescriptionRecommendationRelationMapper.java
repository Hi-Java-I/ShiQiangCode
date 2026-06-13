package com.naiterui.ehp.bs.recommend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.recommend.bean.PrescriptionRecommendationRelation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface PrescriptionRecommendationRelationMapper extends BaseMapper<PrescriptionRecommendationRelation> {

    Integer recommendationModifiedCount(@Param("recommendationSn") String recommendationSn);

    List<PrescriptionRecommendationRelation> recommendationModifiedInfo(@Param("recommendationSn") String recommendationSn);

    List<PrescriptionRecommendationRelation> selectListByParentSnAndRecommendationSns(@Param("parentSn") String parentSn, @Param("recommendationSnList") List<String> recommendationSnList);

    List<PrescriptionRecommendationRelation> selectListByParentSn(@Param("parentSn") String parentSn);
}
