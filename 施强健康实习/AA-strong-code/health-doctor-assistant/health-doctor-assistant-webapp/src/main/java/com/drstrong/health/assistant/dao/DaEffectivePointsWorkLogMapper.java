package com.drstrong.health.assistant.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.assistant.entity.DaEffectivePointsWorkLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 工单有效积分变更记录日志表 Mapper 接口
 * </p>
 *
 * @author 焦宇盛
 * @since 2023-11-07
 */
@Mapper
public interface DaEffectivePointsWorkLogMapper extends BaseMapper<DaEffectivePointsWorkLog> {

}
