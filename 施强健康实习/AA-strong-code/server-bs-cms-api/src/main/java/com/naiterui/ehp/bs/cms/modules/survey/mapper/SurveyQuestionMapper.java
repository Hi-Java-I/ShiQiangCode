package com.naiterui.ehp.bs.cms.modules.survey.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.survey.entity.SurveyQuestion;
import com.naiterui.ehp.bs.cms.modules.survey.vo.SurveyQuestionVO;
import org.springframework.transaction.annotation.Transactional;

@DS(DsName.EHP)
public interface SurveyQuestionMapper extends BaseMapper<SurveyQuestion> {
	@Transactional(readOnly = true)
	List<SurveyQuestionVO> selectBySurveyId(@Param("surveyId") Long surveyId);

}
