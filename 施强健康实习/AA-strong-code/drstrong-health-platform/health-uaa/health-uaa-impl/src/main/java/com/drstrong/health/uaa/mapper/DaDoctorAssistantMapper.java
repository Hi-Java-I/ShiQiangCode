package com.drstrong.health.uaa.mapper;

import com.drstrong.health.uaa.domain.DaDoctorAssistant;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 医生助手信息表 Mapper 接口
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-12-24
 */
public interface DaDoctorAssistantMapper extends BaseMapper<DaDoctorAssistant> {
    DaDoctorAssistant selectByErpId(@Param("erpId") String erpId);
}
