package com.drstrong.health.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.user.entity.TagMappingScaleConfigEntity;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * <p>
 * 标签映射量表症状结果表 Mapper 接口
 * </p>
 *
 * @author zhangzhenwu@cnstrong.cn
 * @since 2025-03-12
 */
@Mapper
public interface TagMappingScaleConfigDao extends BaseMapper<TagMappingScaleConfigEntity> {

    List<TagMappingScaleConfigEntity> selectAllTag();
}
