package com.naiterui.ehp.bs.doctor.dao.survey;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.doctor.domain.SurveySendReport;

public interface ISurveySendReportDao extends IEntityDao<SurveySendReport, Long> {

	int updateSendCount(Long surveyId, Integer offset);
	
	int updateSubmitCount(Long surveyId, Integer offset);
	
	int updateGuideCount(Long surveyId, Integer offset);
	
}
