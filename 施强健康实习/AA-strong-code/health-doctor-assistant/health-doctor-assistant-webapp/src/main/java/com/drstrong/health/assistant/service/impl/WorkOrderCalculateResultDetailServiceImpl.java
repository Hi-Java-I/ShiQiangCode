package com.drstrong.health.assistant.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.dao.WorkOrderCalculateResultDetailDao;
import com.drstrong.health.assistant.entity.WorkOrderCalculateResultDetailEntity;
import com.drstrong.health.assistant.model.request.WorkOrderCalculateResultDetailReq;
import com.drstrong.health.assistant.service.WorkOrderCalculateResultDetailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/9/4 19:52
 */
@Slf4j
@Service
public class WorkOrderCalculateResultDetailServiceImpl extends ServiceImpl<WorkOrderCalculateResultDetailDao, WorkOrderCalculateResultDetailEntity> implements WorkOrderCalculateResultDetailService {
    @Value("${bigData.ck.mv.workOrder.calculateResult.database:mv}")
    private String workOrderCalculateResultDatabase;

    @Override
    @DS("clickhouse")
    public List<WorkOrderCalculateResultDetailEntity> page(Page page, WorkOrderCalculateResultDetailReq req) {
        req.setDatabase(workOrderCalculateResultDatabase);
        return baseMapper.page(page, req).getRecords();
    }

    @Override
    @DS("clickhouse")
    public List<WorkOrderCalculateResultDetailEntity> list(WorkOrderCalculateResultDetailReq req) {
        req.setDatabase(workOrderCalculateResultDatabase);
        return baseMapper.list(req);
    }
}
