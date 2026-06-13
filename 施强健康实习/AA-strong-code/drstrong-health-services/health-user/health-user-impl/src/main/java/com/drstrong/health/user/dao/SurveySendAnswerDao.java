package com.drstrong.health.user.dao;

import com.drstrong.health.user.entity.SurveySendAnswerEntity;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * <p>
 * 问卷实际推送答案表 Mapper 接口
 * </p>
 *
 * @author zkp
 * @since 2021-09-06
 */
public interface SurveySendAnswerDao extends BaseMapper<SurveySendAnswerEntity>  {

    List<SurveySendAnswerEntity> findBySurveySendId(Long surveyNewSendId);

}
