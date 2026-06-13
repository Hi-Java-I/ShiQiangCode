package com.drstrong.health.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.user.entity.DaDoctorAssistantTypeEntity;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * <p>
 * 医助工单类型表 Mapper 接口
 * </p>
 *
 * @author lilinqian@cnstrong.cn
 * @since 2021-12-28
 */
public interface DaDoctorAssistantTypeDao extends BaseMapper<DaDoctorAssistantTypeEntity> {

    void updateByAssistantId(@Param("ucUserId") Long ucUserId, @Param("workOrderType") Integer workOrderType);

    List<DaDoctorAssistantTypeEntity> selectByUcUserId(@Param("ucUserId") Long ucUserId);

    Set<Long> selectDaDoctorAssistantUcId(@Param("type") Integer type);
}
