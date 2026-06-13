package com.drstrong.health.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.user.dto.AppInformationDTO;
import com.drstrong.health.user.dto.request.activity.AppManageUserConfigRequest;
import com.drstrong.health.user.entity.AppUserConfigEntity;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface AppUserConfigDao extends BaseMapper<AppUserConfigEntity> {
    List<AppInformationDTO> getAppList(@Param("appTerminalCode") String appTerminalCode, @Param("role") Integer role, @Param("userId") Long userId);

    void clearUserConfig(@Param("appManageUserConfigRequest") AppManageUserConfigRequest appManageUserConfigRequest);

}
