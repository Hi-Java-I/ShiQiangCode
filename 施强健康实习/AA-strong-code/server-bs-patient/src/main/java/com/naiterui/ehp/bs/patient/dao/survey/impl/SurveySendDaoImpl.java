package com.naiterui.ehp.bs.patient.dao.survey.impl;

import java.util.Iterator;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.survey.ISurveySendDao;
import com.naiterui.ehp.bs.patient.domain.SurveySend;

@Repository
public class SurveySendDaoImpl extends DefaultBaseDaoImpl<SurveySend, Long> implements ISurveySendDao {

	@Override
	public List<SurveySend> findByPlanSend(Long planSendId) {
		String hql = "from SurveySend where planSendId = ?";
        return super.find(hql, planSendId);
	}

	@Override
	public List<SurveySend> selectListByIds(List<Long> surveyIdList) {
		StringBuilder ids = new StringBuilder("(");
		for (Iterator<Long> iter = surveyIdList.iterator(); iter.hasNext();) {
			Long id = iter.next();
			ids.append(id);
			if (iter.hasNext()) {
				ids.append(",");
			}
		}
		ids.append(")");
		String hql = "from SurveySend where id in " + ids;
		return find(hql);
	}

}
