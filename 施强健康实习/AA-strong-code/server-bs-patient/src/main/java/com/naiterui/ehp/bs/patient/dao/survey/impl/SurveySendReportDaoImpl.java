package com.naiterui.ehp.bs.patient.dao.survey.impl;

import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.survey.ISurveySendReportDao;
import com.naiterui.ehp.bs.patient.domain.SurveySendReport;

@Repository
public class SurveySendReportDaoImpl extends DefaultBaseDaoImpl<SurveySendReport, Long> implements ISurveySendReportDao {

	@Override
	public int updateSendCount(Long surveyId, Integer offset) {
		String sql = "update dr_survey_send_report set send_count = (send_count + ?) where survey_id = ?";
		return super.executeSQLResult(sql, offset, surveyId);
	}

	@Override
	public int updateSubmitCount(Long surveyId, Integer offset) {
		String sql = "update dr_survey_send_report set submit_count = (submit_count + ?) where survey_id = ?";
		return super.executeSQLResult(sql, offset, surveyId);
	}

	@Override
	public int updateGuideCount(Long surveyId, Integer offset) {
		String sql = "update dr_survey_send_report set guide_count = (guide_count + ?) where survey_id = ?";
		return super.executeSQLResult(sql, offset, surveyId);
	}

}
