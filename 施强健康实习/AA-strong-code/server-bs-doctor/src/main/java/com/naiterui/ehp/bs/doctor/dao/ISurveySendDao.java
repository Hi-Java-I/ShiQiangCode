package com.naiterui.ehp.bs.doctor.dao;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.common.repository.page.Page;
import com.naiterui.ehp.bs.doctor.domain.SurveySend;
import com.naiterui.ehp.bs.doctor.vo.survey.GaugeQueryVO;

/**
 * <pre>
 *
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/24 下午9:00
 * @since 1.0.0
 */
public interface ISurveySendDao extends IEntityDao<SurveySend, Long> {

    List<SurveySend> findBySessionIdAndPlanSendId(Long sessionId, Long planSendId);

    List<SurveySend> findBySessionIdAndPlanId(Long sessionId, Long planId);

    List<SurveySend> getSurveySendList(Long planSendId);
    
	Page<SurveySend> findByDoctorIdAndStatusAndBusinessId(Long doctorId, Integer status, int page, int num);

	List<SurveySend> findByPatientIdAndSurveyId(Long patientId, Long surveyId);

	List<SurveySend> findRecentByPatientIdAndSurveyIdList(Long patientId, List<Long> surveyIds);

	Page<SurveySend> findByDoctorIdAndPatientId(Long doctorId, Long patientId, int page, int num);

	Page<SurveySend> findByDoctorIdAndUcPatientIdPatientMerge(GaugeQueryVO gaugeQueryVO, Long ucPatientId, int page, int num);

	Long countBusinessSendByDoctorIdAndStatus(Long doctorId, Integer status);

	List<SurveySend> findByIds(Set<Long> surveySendIds);

	Long countBySurveyIdAndSessionIdAndRecomId(Long surveyId, Long sessionId, Long recomId);

	/**
	 * 根据医生用户中心ID查询发送过的量表ID及发送次数
	 *
	 * @param ucDoctorId 医生用户中心ID
	 * @return Map<量表ID, 发送次数>
	 */
	Map<Long, Long> findSurveySendCountByUcDoctorId(Long ucDoctorId);
}
