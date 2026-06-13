package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.ArrayList;
import java.util.List;

import cn.hutool.core.collection.CollUtil;
import org.hibernate.criterion.DetachedCriteria;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.ISurveyDao;
import com.naiterui.ehp.bs.doctor.domain.Survey;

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

	@Override
	public List<Survey> getSurveyByIdList(List<Long> surveyIdList) {
		if(CollUtil.isEmpty(surveyIdList)){
			return new ArrayList<>();
		}
		DetachedCriteria detachedCriteria = super.createDetachedCriteria();
		detachedCriteria.add(Restrictions.in("id", surveyIdList));
		return super.findByCriteria(detachedCriteria);
	}

}
