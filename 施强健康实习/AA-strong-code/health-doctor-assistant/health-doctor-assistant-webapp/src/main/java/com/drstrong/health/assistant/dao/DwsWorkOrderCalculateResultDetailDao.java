package com.drstrong.health.assistant.dao;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.assistant.entity.DwsWorkOrderCalculateResultDetailEntity;
import com.drstrong.health.assistant.model.dto.RollbackRestEventRowDTO;
import com.drstrong.health.assistant.model.request.dataStatistics.CalculateResultQuery;
import com.drstrong.health.assistant.model.response.WorkOrderSettlementVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.Date;
import java.util.List;

/**
 * @Author: zsy
 * @Date: 2025/3/26 15:53
 */
@Mapper
@DS("clickhouse")
public interface DwsWorkOrderCalculateResultDetailDao extends BaseMapper<DwsWorkOrderCalculateResultDetailEntity> {

    IPage<WorkOrderSettlementVo> pageBenefitAmount(Page<WorkOrderSettlementVo> page, @Param("request") CalculateResultQuery request);
    IPage<WorkOrderSettlementVo> pageCompleteAmount(Page<WorkOrderSettlementVo> page, @Param("request") CalculateResultQuery request);
    IPage<WorkOrderSettlementVo> pageSatisfiedAmount(Page<WorkOrderSettlementVo> page, @Param("request") CalculateResultQuery request);
    IPage<WorkOrderSettlementVo> pageDisSatisfiedAmount(Page<WorkOrderSettlementVo> page, @Param("request") CalculateResultQuery request);
    int countRollbackWorkOrderFromToday(String startTime);
    /**
     * 查询当天处理工单数（event_type = workOrderHandle）
     */
    int countHandleWorkOrderFromToday(String startTime);

    Integer countReceive(@Param("erpSn") String erpSn, @Param("start") Date start, @Param("end") Date end);

    Integer countComplete(@Param("erpSn") String erpSn, @Param("start") Date start, @Param("end") Date end);

    Integer countRollback(@Param("erpSn") String erpSn, @Param("start") Date start, @Param("end") Date end);

    Integer countRollbackRestByErpSn(@Param("erpSn") String erpSn, @Param("start") Date start, @Param("end") Date end);

    /**
     * 批量查询所有健管人员的工单统计数据（已完成、处理、回滚）
     */
    List<com.drstrong.health.assistant.model.response.WorkOrderStatisticsVO> batchCountWorkOrderStatistics(@Param("start") Date start, @Param("end") Date end, @Param("tableName") String tableName);    /**
     * 统计今日新分配的处理工单数（今日创建且今日处理）
     */

    List<RollbackRestEventRowDTO> listRollbackRestEvents(@Param("start") Date start,
                                                         @Param("end") Date end,
                                                         @Param("erpSnList") List<String> erpSnList);

    int countHandleWorkOrderNewToday(@Param("startTime") String startTime, @Param("endTime") String endTime, @Param("tableName") String tableName);

    /**
     * 统计回滚后再处理的工单数（昨日以前创建，今日处理）
     */
    int countHandleWorkOrderFromRollback(@Param("startTime") String startTime, @Param("endTime") String endTime, @Param("tableName") String tableName);

    /**
     * 统计当日新回滚工单数（今日创建且今日回滚）
     */
    int countRollbackNewToday(@Param("startTime") String startTime, @Param("endTime") String endTime, @Param("tableName") String tableName);

    /**
     * 统计昨日以前回滚的工单数（昨日以前创建，今日回滚）
     */
    int countRollbackBeforeYesterday(@Param("startTime") String startTime, @Param("endTime") String endTime, @Param("tableName") String tableName);

    /**
     * 统计当日新未分配工单数（今日创建且当前未分配）
     */
    int countUnassignedNewToday(@Param("startTime") String startTime, @Param("endTime") String endTime, @Param("tableName") String tableName);

    /**
     * 统计昨日以前未分配工单数（昨日以前创建且当前未分配）
     */
    int countUnassignedBeforeYesterday(@Param("startTime") String startTime, @Param("tableName") String tableName);

    /**
     * 统计当日新已完成工单数（今日创建且今日完成）
     */
    int countCompleteNewToday(@Param("startTime") String startTime, @Param("endTime") String endTime, @Param("tableName") String tableName);

    /**
     * 统计昨日以前已完成工单数（昨日以前创建，今日完成）
     */
    int countCompleteBeforeYesterday(@Param("startTime") String startTime, @Param("endTime") String endTime, @Param("tableName") String tableName);

    /**
     * 获取所有健管人员erp_sn列表（从今日上线过的健管中获取）
     */
    List<String> getAllHealthManagerUserIds(@Param("startTime") String startTime, @Param("endTime") String endTime, 
                                           @Param("doctorAssistantDbName") String doctorAssistantDbName, 
                                           @Param("ehpDbName") String ehpDbName);

}
