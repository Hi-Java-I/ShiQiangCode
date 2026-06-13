package com.naiterui.ehp.bs.doctor.dao.survey;

import java.util.List;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.doctor.domain.SurveyOption;

public interface ISurveyOptionDao extends IEntityDao<SurveyOption, Long> {

	List<SurveyOption> findBySurveyId(Long surveyId);

}
