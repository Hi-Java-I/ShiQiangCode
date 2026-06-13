package com.drstrong.health.assistant.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.assistant.entity.WorkOrderQualityProofLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Author Zan
 * @Create 2024/11/18 10:33
 * @ClassName: WorkOrderQualityProofMapper
 * @Description : 凭证审核日志记录 dao
 */
@Mapper
public interface WorkOrderQualityProofLogMapper extends BaseMapper<WorkOrderQualityProofLog> {
}
