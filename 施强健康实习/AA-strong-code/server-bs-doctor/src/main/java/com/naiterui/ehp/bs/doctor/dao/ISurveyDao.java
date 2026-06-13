package com.naiterui.ehp.bs.doctor.dao;

import java.util.List;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.doctor.domain.Survey;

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

    List<Survey> getSurveyByIdList(List<Long> surveyIdList);
}
