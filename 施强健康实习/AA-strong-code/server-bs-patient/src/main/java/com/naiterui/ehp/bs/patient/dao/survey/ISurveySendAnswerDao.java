package com.naiterui.ehp.bs.patient.dao.survey;

import java.util.List;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.patient.domain.SurveySendAnswer;

public interface ISurveySendAnswerDao extends IEntityDao<SurveySendAnswer, Long> {

	List<SurveySendAnswer> findBySurveyNewSendId(Long surveyNewSendId);
	
}
