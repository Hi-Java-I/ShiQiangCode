package com.naiterui.ehp.bs.patient.dao.survey;

import java.util.List;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.patient.domain.SurveySend;

public interface ISurveySendDao extends IEntityDao<SurveySend, Long> {

	List<SurveySend> findByPlanSend(Long planSendId);


	List<SurveySend> selectListByIds(List<Long> surveyIdList);
	
}
