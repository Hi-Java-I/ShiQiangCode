package com.drstrong.health.assistant.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.assistant.entity.WorkOrderQualityProof;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Author Zan
 * @Create 2024/11/18 10:33
 * @ClassName: WorkOrderQualityProofMapper
 * @Description : 工单质检凭证 dao
 */
@Mapper
public interface WorkOrderQualityProofMapper extends BaseMapper<WorkOrderQualityProof> {
    WorkOrderQualityProof getQualityProofByIds(Long workOrderId, Long adSubTaskId, Integer behavior, Long ucUserId, Integer userRole);
}
