package com.naiterui.ehp.bs.patient.dao.survey;

import java.util.List;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.patient.domain.SurveyQuestion;

public interface ISurveyQuestionDao extends IEntityDao<SurveyQuestion, Long> {

	List<SurveyQuestion> findBySurveyId(Long surveyId);

}
