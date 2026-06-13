package com.drstrong.health.user.dao;

import com.drstrong.health.user.entity.UcCancelLogEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
 * <p>
 * 用户注销日志表-临时注销方案，适配注销需要恢复数据 Mapper 接口
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2022-12-22
 */
public interface UcCancelLogDao extends BaseMapper<UcCancelLogEntity> {
    UcCancelLogEntity selectByUcUserId(@Param("ucUserId") Long ucUserId);
}
