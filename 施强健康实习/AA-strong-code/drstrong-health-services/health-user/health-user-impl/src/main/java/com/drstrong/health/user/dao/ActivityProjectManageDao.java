package com.drstrong.health.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.user.entity.ActivityProjectManageEntity;
import com.drstrong.health.user.vo.activity.ActivityInfoVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ActivityProjectManageDao extends BaseMapper<ActivityProjectManageEntity> {
    ActivityInfoVO getActivityInfoByProjectIdAndOrgId(@Param("projectId") Long projectId,@Param("orgId") Long orgId);
}
