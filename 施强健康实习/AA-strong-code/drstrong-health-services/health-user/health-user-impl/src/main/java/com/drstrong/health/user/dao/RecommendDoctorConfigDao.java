package com.drstrong.health.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.user.entity.RecommendDoctorConfigEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 推荐医生配置表 Mapper 接口
 * </p>
 *
 * @author zhangzhenwu@cnstrong.cn
 * @since 2025-03-12
 */
@Mapper
public interface RecommendDoctorConfigDao extends BaseMapper<RecommendDoctorConfigEntity> {

    List<RecommendDoctorConfigEntity> getRecommendDoctorConfigByTagIds(@Param("tagIds") List<Long> tagIds, @Param("recommendType") Integer recommendType);

    RecommendDoctorConfigEntity getConformRecommendDoctorConfigByTagIds(@Param("tagIds") List<Long> tagIds, @Param("recommendType") Integer recommendType);

    void increaseCurrentQuotaById(@Param("id") Long id);

}
