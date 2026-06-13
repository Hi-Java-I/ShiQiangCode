package com.drstrong.health.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.user.entity.SurveyOptionEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 问卷基础数据 Mapper 接口
 * </p>
 *
 * @author zkp
 * @since 2021-09-06
 */
@Mapper
public interface SurveyOptionDao extends BaseMapper<SurveyOptionEntity> {

}
