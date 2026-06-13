package com.drstrong.health.assistant.dao;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.assistant.entity.DwdHuiHuiWorkOrderEventRecordDetailEntity;
import com.drstrong.health.assistant.model.request.dataStatistics.CalculateResultQuery;
import com.drstrong.health.assistant.model.response.WorkOrderSettlementVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
@Mapper
@DS("clickhouse")
public interface DwdHuiHuiWorkOrderEventRecordDetailDao extends BaseMapper<DwdHuiHuiWorkOrderEventRecordDetailEntity> {
    IPage<WorkOrderSettlementVo> pageMoreThreeRollBack(Page<WorkOrderSettlementVo> page, @Param("request") CalculateResultQuery request);

}
