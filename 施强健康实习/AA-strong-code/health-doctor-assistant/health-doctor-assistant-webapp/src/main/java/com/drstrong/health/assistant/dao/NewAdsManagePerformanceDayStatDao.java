package com.drstrong.health.assistant.dao;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.assistant.entity.NewAdsManagePerformanceDayStatEntity;
import com.drstrong.health.assistant.model.request.dataStatistics.PerformanceStatisticsReq;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @Author: zsy
 * @Date: 2025/3/24 15:58
 */
@Mapper
@DS("clickhouse")
public interface NewAdsManagePerformanceDayStatDao extends BaseMapper<NewAdsManagePerformanceDayStatEntity> {

    IPage<NewAdsManagePerformanceDayStatEntity> listPerformanceStatistics(Page<NewAdsManagePerformanceDayStatEntity> page, @Param("request") PerformanceStatisticsReq request);
    NewAdsManagePerformanceDayStatEntity performanceStatisticsAmount(String startTime);
}
