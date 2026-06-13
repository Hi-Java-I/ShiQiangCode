package com.naiterui.ehp.bs.doctor.service;

import java.text.ParseException;
import java.util.List;

import org.springframework.web.bind.annotation.RequestBody;

import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomBO;
import com.naiterui.ehp.bp.bo.recommend.OrderRecommendBO;
import com.naiterui.ehp.bp.bo.survey.SurveyBO;
import com.naiterui.ehp.bp.bo.survey.SurveyDepartmentListBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.vo.survey.PatientPlanFinishDetailVO;
import com.naiterui.ehp.bs.doctor.vo.survey.PatientSurveyInfoVO;
import com.naiterui.ehp.bs.doctor.vo.survey.PlanDetailVO;
import com.naiterui.ehp.bs.doctor.vo.survey.PlanVO;
import com.naiterui.ehp.bs.doctor.vo.survey.SurveyResultVO;
import com.naiterui.ehp.bs.doctor.vo.survey.SurveySendVO;
import com.naiterui.ehp.bs.doctor.vo.survey.SurveyVO;
import com.naiterui.ehp.bs.doctor.vo.survey.UsePlanParamVO;
import com.naiterui.ehp.bs.doctor.vo.survey.UseSurveyParamVO;
import com.naiterui.ehp.bs.jinshuju.bean.JinshujuInfo;

/**
 * <pre>
 *
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/24 下午7:28
 * @since 1.0.0
 */
public interface IPlanService {

    void saveOrUpdatePlan(PlanDetailVO param, Long doctorId) throws BusinessException;

    List<PlanVO> planList(Long doctorId) throws BusinessException;

    PlanDetailVO planDetail(Long id) throws BusinessException;

    List<SurveyVO> surveyList(Long doctorId, String keyword, String projectCode);

    List<SurveyVO> surveyListV2(Long doctorId, String keyword, String projectCode, Long departmentId);

    List<SurveyVO> commonList(Long doctorId);

    void saveUsePlan(UsePlanParamVO param) throws BusinessException;

    void saveUseSurvey(UseSurveyParamVO param) throws BusinessException;
    
    void saveUseSurvey(UseSurveyParamVO param, MedicationRecomBO recomId) throws BusinessException;

    PageVO<PatientSurveyInfoVO> getPatientSurveyInfo(Long doctorId, Long patientId, PageParamVO pageParamsVO);

    Long saveOrUpdate(@RequestBody SurveyBO param) throws BusinessException;

    void saveSurveyDepartmentBatch(SurveyDepartmentListBO param);

    void saveCloseSessionSurveySend(Long sessionId) throws BusinessException;

    void send(Long surveySendId) throws BusinessException;

    void planCallback(JinshujuInfo jinshujuEvent) throws BusinessException;
    
    void followUpNotice(Long surveySendId, String surveyName);

    SurveyResultVO surveyResult(Long recordId);

    SurveySendVO surveyInfo(Long recordId);

    void saveOrderReceivedSurveySend(OrderRecommendBO recom) throws BusinessException, ParseException;

    PatientPlanFinishDetailVO patientPlanDetail(Long patientId, Long planId, Long sessionId);

    void removePlan(Long doctorId, Long planId) throws BusinessException;
}
