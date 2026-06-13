package com.drstrong.health.user.mapper;

import com.drstrong.health.user.entity.SurveyOptionEntity;
import com.drstrong.health.user.vo.survery.SurveyOptionVO;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author: zkp
 * @date: 2021/9/6
 */
@Mapper
public interface SurveyOptionMapper  extends BeanMapper<SurveyOptionEntity, SurveyOptionVO> {

}
