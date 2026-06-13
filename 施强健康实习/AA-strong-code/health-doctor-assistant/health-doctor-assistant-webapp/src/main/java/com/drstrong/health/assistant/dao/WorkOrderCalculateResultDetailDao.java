package com.drstrong.health.assistant.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.assistant.entity.WorkOrderCalculateResultDetailEntity;
import com.drstrong.health.assistant.model.request.WorkOrderCalculateResultDetailReq;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/9/4 19:17
 */
@Mapper
public interface WorkOrderCalculateResultDetailDao extends BaseMapper<WorkOrderCalculateResultDetailEntity> {

    IPage<WorkOrderCalculateResultDetailEntity> page(Page page, @Param("req") WorkOrderCalculateResultDetailReq req);

    List<WorkOrderCalculateResultDetailEntity> list(@Param("req") WorkOrderCalculateResultDetailReq req);
}
