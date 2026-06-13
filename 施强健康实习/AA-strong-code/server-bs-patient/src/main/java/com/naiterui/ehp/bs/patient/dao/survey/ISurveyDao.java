package com.naiterui.ehp.bs.patient.dao.survey;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.patient.domain.Survey;

import java.util.List;

/**
 * <pre>
 *
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/28 下午5:55
 * @since 1.0.0
 */
public interface ISurveyDao extends IEntityDao<Survey, Long> {

	List<Survey> findAutoSendSurveys();
}
