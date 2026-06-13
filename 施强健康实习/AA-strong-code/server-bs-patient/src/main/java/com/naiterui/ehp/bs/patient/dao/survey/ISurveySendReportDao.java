package com.naiterui.ehp.bs.patient.dao.survey;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.patient.domain.SurveySendReport;

public interface ISurveySendReportDao extends IEntityDao<SurveySendReport, Long> {

	int updateSendCount(Long surveyId, Integer offset);
	
	int updateSubmitCount(Long surveyId, Integer offset);
	
	int updateGuideCount(Long surveyId, Integer offset);
	
}
