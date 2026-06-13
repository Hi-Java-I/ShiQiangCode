package com.naiterui.ehp.bs.doctor.dao;

import java.math.BigInteger;
import java.util.Date;
import java.util.List;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.common.repository.page.Page;
import com.naiterui.ehp.bs.doctor.domain.PlanSend;
import com.naiterui.ehp.bs.doctor.vo.survey.PatientSurveyVO;

/**
 * <pre>
 *
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/24 下午9:01
 * @since 1.0.0
 */
public interface IPlanSendDao extends IEntityDao<PlanSend, Long> {

    Page<PlanSend> getPlanSendPage(Long doctorId, Long patientId, Integer page, Integer size);

    List<PatientSurveyVO> getPatientSurvey(String planSendIds);

    Date getMaxSendAtByPlanSendId(Long planSendId);

    Date getMaxWritingAtByPlanSendId(Long planSendId);

    Integer getMaxNumberByPlanSendId(Long planSendId);

    Integer getCountWritingNumByPlanSendId(Long planSendId);

    Integer getCountTimesByPlanId(Long planId);

    List<BigInteger> getSessionClosePlanSendId(Long sessionId);

    List<BigInteger> getOrderReceivePlanSendId(Long sessionId);
}
