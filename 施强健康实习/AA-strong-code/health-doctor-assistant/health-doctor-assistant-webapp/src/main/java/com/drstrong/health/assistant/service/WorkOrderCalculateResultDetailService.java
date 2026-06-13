package com.drstrong.health.assistant.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.assistant.entity.WorkOrderCalculateResultDetailEntity;
import com.drstrong.health.assistant.model.request.WorkOrderCalculateResultDetailReq;

import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/9/4 19:52
 */
public interface WorkOrderCalculateResultDetailService extends IService<WorkOrderCalculateResultDetailEntity> {

    List<WorkOrderCalculateResultDetailEntity> page(Page page, WorkOrderCalculateResultDetailReq req);

    List<WorkOrderCalculateResultDetailEntity> list(WorkOrderCalculateResultDetailReq req);

}
