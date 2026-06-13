package com.drstrong.health.assistant.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.assistant.entity.DaWorkChatRelationEntity;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface DaWorkChatRelationDao extends BaseMapper<DaWorkChatRelationEntity> {
    Boolean updateByGroupId(@Param("entity") DaWorkChatRelationEntity entity);

    List<DaWorkChatRelationEntity> getBeWorkOrder(@Param("timeOut") Long timeout,@Param("invalidTimeOut")Long invalidTimeOut);

    Integer getPendingWorkOrder(@Param("ucPatientId") Long ucPatientId,@Param("groupId") String groupId);

    Integer getCompletedWorkOrder(@Param("ucPatientId") Long ucPatientId,@Param("groupId") String groupId,@Param("timeOut") Long completedTimeout);

    void invalidMsg(@Param("msgId") Long msgId);

    void updateBatch(@Param("entityIds") List<Long> entityIds);
}
