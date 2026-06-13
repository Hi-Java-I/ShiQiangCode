package com.drstrong.health.assistant.service;

import com.drstrong.health.assistant.entity.DataAnalyse;


import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.assistant.model.request.DataAnalyseRequest;
import com.drstrong.health.assistant.model.request.bonus.BonusRequest;
import com.drstrong.health.assistant.model.request.dataStatistics.PerformanceStatisticsReq;
import com.drstrong.health.assistant.model.response.DataAnalyseWorkOrderPointsResp;
import com.drstrong.health.assistant.model.response.DataAnalyseResponse;
import com.drstrong.health.assistant.model.response.dataStatistics.PerformanceStatisticsResp;
import com.drstrong.health.assistant.model.response.excel.WorkOrderPointExcel;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.uaa.UserMessage;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/**
 * <p>
 * 医生助手数据中心统计表 服务类
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-02-06
 */
public interface IDataAnalyseService extends IService<DataAnalyse> {

    void  initEffectiveBusinessType();

    void  initWorkPointBusinessType();

    void initDoctorAssistantDataAnalyse(boolean isFirst);


    void initNewAddDoctorAssistantDataAnalyse(UserMessage userMessage);

    /**
     * 更新数据完善度总数
     * @param ucUserId 用户ID
     * @param statType 统计类型
     * @param statDate 统计日期
     * @param num 新增数量
     */
    Integer updateTotalCompleteDataNum(Long ucUserId, Integer statType, LocalDate statDate,Long num);


    /**
     * 统计更新医生助手坐班时长
     */
    void syncWorkTime(Long time);


    /**
     * 更新有效工单
     */
    void syncEffectiveWork(Long time);

    /**
     * 更新工单积分
     */
    void syncWorkPoints(Long time);

    /**
     * 更新完成工单数量
     */
    void syncFinishWork(Long time);

    /**
     * 开始更新满意的评价
     */
    void syncSatisfactionEvaluation(Long time);


    Set<Long> getDoctorAssistantId();

    Set<String> getDoctorAssistantErpSnSet();


    String getDoctorAssistantErpSn(DataAnalyseRequest request);

    String getDoctorAssistantErpSn(BonusRequest request);

    /**
     * 数据中心列表 - 分页
     */
    PageResult<DataAnalyseResponse> page(DataAnalyseRequest request);

    /**
     * 数据中心列表
     */
    List<DataAnalyseResponse> list(DataAnalyseRequest request);

    /**
     * 数据中心列表 - 有效工单列表 按工单完成时间倒序
     */
    PageResult<DataAnalyseWorkOrderPointsResp> pageEffectiveWork(DataAnalyseRequest request);


    /**
     * 数据中心列表 - 工单积分列表 按工单完成时间倒序
     */
    PageResult<DataAnalyseWorkOrderPointsResp> pageWorkPoints(DataAnalyseRequest request);

    List<WorkOrderPointExcel> excelWorkPoints(DataAnalyseRequest request);

    List<WorkOrderPointExcel> excelEffectiveWork(DataAnalyseRequest request);

    void initCheck(Long time);

    PageResult<PerformanceStatisticsResp> listPerformanceStatistics(PerformanceStatisticsReq request);
}
