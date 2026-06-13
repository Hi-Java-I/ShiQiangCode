package com.drstrong.health.assistant.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.assistant.entity.WorkOrderExcellentCase;
import com.drstrong.health.assistant.model.request.dataStatistics.CalculateResultQuery;
import com.drstrong.health.assistant.model.response.WorkOrderSettlementVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface WorkOrderExcellentCaseMapper extends BaseMapper<WorkOrderExcellentCase> {

    IPage<WorkOrderSettlementVo> pageExcellentCase(Page<WorkOrderSettlementVo> page, @Param("request") CalculateResultQuery request);

}