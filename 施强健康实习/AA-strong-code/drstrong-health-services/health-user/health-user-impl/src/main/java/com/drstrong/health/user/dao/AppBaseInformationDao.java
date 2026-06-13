package com.drstrong.health.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.user.dto.request.activity.AppManageUpdateStatusRequest;
import com.drstrong.health.user.entity.AppBaseInformationEntity;
import org.apache.ibatis.annotations.Param;

public interface AppBaseInformationDao extends BaseMapper<AppBaseInformationEntity> {

    void updateStatus(@Param("appManageUpdateStatusRequest") AppManageUpdateStatusRequest appManageUpdateStatusRequest);
}
