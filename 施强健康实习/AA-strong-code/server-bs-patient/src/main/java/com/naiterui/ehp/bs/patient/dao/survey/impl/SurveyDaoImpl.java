package com.naiterui.ehp.bs.patient.dao.survey.impl;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.survey.ISurveyDao;
import com.naiterui.ehp.bs.patient.domain.Survey;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <pre>
 *
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/28 下午5:56
 * @since 1.0.0
 */
@Repository
public class SurveyDaoImpl extends DefaultBaseDaoImpl<Survey, Long> implements ISurveyDao {

	@Override
	public List<Survey> findAutoSendSurveys() {
		String hql = "from Survey where sendMethod != 0";
		return super.find(hql);
	}
	
}
