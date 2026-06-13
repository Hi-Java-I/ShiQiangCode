package com.naiterui.ehp.bs.doctor.dao.survey;

import java.util.List;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.doctor.domain.SurveySendAnswer;

public interface ISurveySendAnswerDao extends IEntityDao<SurveySendAnswer, Long> {

	List<SurveySendAnswer> findBySurveySendId(Long surveyNewSendId);
	
}
