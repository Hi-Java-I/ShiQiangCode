package com.drstrong.health.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.user.entity.scale.ScaleCenterSendEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Author Zan
 * @Create 2025/9/30 9:37
 * @ClassName: ScaleCenterSendMapper
 * @Description : 量表中心发送记录Mapper
 */
@Mapper
public interface ScaleCenterSendMapper extends BaseMapper<ScaleCenterSendEntity> {
}
