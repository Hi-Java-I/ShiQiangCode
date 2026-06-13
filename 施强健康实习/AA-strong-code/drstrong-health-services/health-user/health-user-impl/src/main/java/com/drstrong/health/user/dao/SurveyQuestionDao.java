package com.drstrong.health.user.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.user.entity.SurveyQuestionEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * <p>
 * 随访问卷问题表 Mapper 接口
 * </p>
 *
 * @author zkp
 * @since 2021-09-06
 */
@Mapper
public interface SurveyQuestionDao extends BaseMapper<SurveyQuestionEntity> {

}
