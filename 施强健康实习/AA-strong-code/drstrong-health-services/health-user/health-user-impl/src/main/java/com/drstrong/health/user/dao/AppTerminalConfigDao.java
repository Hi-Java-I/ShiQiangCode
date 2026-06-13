package com.drstrong.health.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.user.dto.AppInformationDTO;
import com.drstrong.health.user.entity.AppBaseInformationEntity;
import com.drstrong.health.user.entity.AppTerminalConfigEntity;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface AppTerminalConfigDao extends BaseMapper<AppTerminalConfigEntity> {
    void updateTerminalConfig(@Param("oldAppCode") String oldAppCode,@Param("newAppCode") String newAppCode, @Param("appSort") Integer appSort);

    List<AppInformationDTO> getAppList(@Param("appTerminalCode") String appTerminalCode, @Param("version") String version);

    List<AppInformationDTO> getAppListByAppCode(@Param("appCodeList") List<String> appCodeList);

}
