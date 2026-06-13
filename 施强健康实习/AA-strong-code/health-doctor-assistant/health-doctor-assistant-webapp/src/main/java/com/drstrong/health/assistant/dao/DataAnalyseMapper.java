package com.drstrong.health.assistant.dao;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.assistant.entity.DataAnalyse;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.assistant.model.request.DataAnalyseRequest;
import com.drstrong.health.assistant.model.response.DataAnalyseDataCompeteResp;
import com.drstrong.health.assistant.model.response.DataAnalyseWorkOrderPointsResp;
import com.drstrong.health.assistant.model.response.DataAnalyseResponse;
import com.drstrong.health.assistant.model.response.DataAnalyseWorkOrderPointsResp;
import com.drstrong.health.common.model.PageResult;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

/**
 * <p>
 * 医生助手数据中心统计表 Mapper 接口
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-02-06
 */
@Mapper
public interface DataAnalyseMapper extends BaseMapper<DataAnalyse> {

    /**
     * 更新数据完善度总数
     * @param ucUserId 用户ID
     * @param statType 统计类型
     * @param statDate 统计日期
     * @param num 新增数量
     */
    Integer updateTotalCompleteDataNum(@Param("ucUserId") Long ucUserId, @Param("statType") Integer statType, @Param("statDate") LocalDate statDate, @Param("num") Long num);


    /**
     * 更新坐班时长
     * @param ucUserId 用户ID
     * @param statType 统计类型
     * @param statDate 统计日期
     * @param totalWorkingSeconds 坐班时长
     */
    Integer updateTotalWorkingSeconds(@Param("ucUserId") Long ucUserId, @Param("statType") Integer statType, @Param("statDate") LocalDate statDate, @Param("totalWorkingSeconds") Long totalWorkingSeconds);

    /**
     * 更新有效工单数量
     * @param ucUserId 用户ID
     * @param statType 统计类型
     * @param statDate 统计日期
     * @param effectiveCount 有效工单数量
     */
    Integer updateEffectiveWork(@Param("ucUserId") Long ucUserId, @Param("statType") Integer statType, @Param("statDate") LocalDate statDate, @Param("effectiveCount") Long effectiveCount);


    Integer updateEvaluationCount(@Param("ucUserId") Long ucUserId, @Param("statType") Integer statType, @Param("statDate") LocalDate statDate, @Param("evaluationCount") Long evaluationCount);
    /**
     * 更新工单积分
     * @param ucUserId 用户ID
     * @param statType 统计类型
     * @param statDate 统计日期
     * @param pointsCount 工单积分
     */
    Integer updateWorkPoints(@Param("ucUserId") Long ucUserId, @Param("statType") Integer statType, @Param("statDate") LocalDate statDate, @Param("pointsCount") Long pointsCount);

    /**
     * 更新工单完成数量
     * @param ucUserId 用户ID
     * @param statType 统计类型
     * @param statDate 统计日期
     * @param completeWorks 工单完成数量
     */
    Integer updateCompleteWorks(@Param("ucUserId") Long ucUserId, @Param("statType") Integer statType, @Param("statDate") LocalDate statDate, @Param("completeWorks") Long completeWorks);

    IPage<DataAnalyseResponse> page(Page<?> page, @Param("request") DataAnalyseRequest request, @Param("timeFrom") LocalDateTime timeFrom , @Param("timeTo") LocalDateTime timeTo, @Param("ucIdLists")Collection<Long> ucIdLists);

    List<DataAnalyseResponse> list(@Param("request") DataAnalyseRequest request, @Param("timeFrom") LocalDateTime timeFrom , @Param("timeTo") LocalDateTime timeTo, @Param("ucIdLists")Collection<Long> ucIdLists);
}
