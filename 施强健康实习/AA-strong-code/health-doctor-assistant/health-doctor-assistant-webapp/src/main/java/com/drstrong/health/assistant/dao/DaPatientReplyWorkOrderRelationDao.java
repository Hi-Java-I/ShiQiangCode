package com.drstrong.health.assistant.dao;

import com.drstrong.health.assistant.entity.DaPatientReplyWorkOrderRelationEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 患者回复工单关联表 Mapper 接口
 * </p>
 *
 * @author liping
 * @since 2023-11-03
 */
public interface DaPatientReplyWorkOrderRelationDao extends BaseMapper<DaPatientReplyWorkOrderRelationEntity> {

    void delReplyByWorkOrderIdList(@Param("workOrderIdList") List<Long> workOrderIdList);

}
