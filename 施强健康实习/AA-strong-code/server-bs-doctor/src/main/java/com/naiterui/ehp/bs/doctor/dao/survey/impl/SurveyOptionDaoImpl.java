package com.naiterui.ehp.bs.doctor.dao.survey.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.survey.ISurveyOptionDao;
import com.naiterui.ehp.bs.doctor.domain.SurveyOption;

@Repository
public class SurveyOptionDaoImpl extends DefaultBaseDaoImpl<SurveyOption, Long> implements ISurveyOptionDao {

	@Override
	public List<SurveyOption> findBySurveyId(Long surveyId) {
		String hql = "from SurveyOption where surveyId = ? order by optionOrder asc";
		return super.find(hql, surveyId);
	}

}
