package com.naiterui.ehp.bs.doctor.dao.survey.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.survey.ISurveyQuestionDao;
import com.naiterui.ehp.bs.doctor.domain.SurveyQuestion;

@Repository
public class SurveyQuestionDaoImpl extends DefaultBaseDaoImpl<SurveyQuestion, Long> implements ISurveyQuestionDao {

	@Override
	public List<SurveyQuestion> findBySurveyId(Long surveyId) {
		String hql = "from SurveyQuestion where surveyId = ?";
		return super.find(hql, surveyId);
	}

}
