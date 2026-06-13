package com.naiterui.ehp.bs.doctor.dao.survey;

import java.util.List;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.doctor.domain.SurveyQuestion;

public interface ISurveyQuestionDao extends IEntityDao<SurveyQuestion, Long> {

	List<SurveyQuestion> findBySurveyId(Long surveyId);

}
