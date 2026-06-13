package com.naiterui.ehp.bs.doctor.dao.survey.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.survey.ISurveySendAnswerDao;
import com.naiterui.ehp.bs.doctor.domain.SurveySendAnswer;

@Repository
public class SurveySendAnswerDaoImpl extends DefaultBaseDaoImpl<SurveySendAnswer, Long> implements ISurveySendAnswerDao {

	@Override
	public List<SurveySendAnswer> findBySurveySendId(Long surveySendId) {
		String hql = "from SurveySendAnswer where surveySendId = ?";
		return super.find(hql, surveySendId);
	}

}
