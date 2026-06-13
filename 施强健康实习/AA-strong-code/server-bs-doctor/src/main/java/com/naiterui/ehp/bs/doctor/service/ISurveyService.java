package com.naiterui.ehp.bs.doctor.service;

import com.drstrong.health.common.vo.scale.SurveySendCheckParamVO;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.domain.Survey;
import com.naiterui.ehp.bs.doctor.vo.survey.*;

import java.util.List;
import java.util.Map;

/**
 * 随访量表服务
 */
public interface ISurveyService {

	/**
	 * 获取随访量表详情
	 * @param surveyId 随访量表ID
	 */
	SurveyDetailVO getDetail(Long surveyId) throws BusinessException;
	
	/**
	 * 判断是否在一周内已发送过
	 * @param patientId 患者ID
	 * @param surveyIds 随访量表ID
	 * @param sendTime 发送时间
	 */
	boolean isSendInWeek(Long patientId, Long doctorId, List<Long> surveyIds, Integer surveyType, Long sendTime);

	/**
	 * 发送量表前检查V2版
	 *
	 * @param param
	 * @return
	 */
	boolean isSendInWeekV2(SurveySendCheckParamVO param);

	/**
	 * 获取健康管家发起的推送记录列表
	 * @param doctorId 医生ID
	 * @param status 推送状态
	 * @param pageParamsVO 分页参数
	 */
	PageVO<SurveySendInfo> getBusinessSendPage(Long doctorId, Integer status, PageParamVO pageParamsVO);
	
	/**
	 * 获取指定患者的随访量表推送列表
	 * @param doctorId 医生ID
	 * @param patientId 患者ID
	 * @param pageParamsVO 分页参数
	 * @return 医生关联的随访量表推送分页数据
	 */
	PageVO<PatientSurveySendVO> getPatientSurveySendPage(Long doctorId, Long patientId, PageParamVO pageParamsVO);



	/**
	 * 【2.2.0患者账号合并】获取指定患者的随访量表推送列表
	 * @param pageParamsVO 分页参数
	 * @return 医生关联的随访量表推送分页数据
	 */
	PageVO<PatientSurveySendVO> getPatientSurveySendPagePatientMerge(GaugeQueryVO gaugeQueryVO, PageParamVO pageParamsVO) throws BusinessException ;

	/**
	 * 随访量表推送详情
	 * @param surveySendId 随访量表推送ID
	 */
	SurveySendDetailVO getSendDetail(Long surveySendId) throws BusinessException;

	/**
	 * 获取随访量表推送状态
	 * @param surveySendId 推送记录ID
	 */
	Integer getSendStatus(Long surveySendId) throws BusinessException;
	
	/**
	 * 医生指导建议操作
	 * @param surveySendId 随访量表推送记录ID
	 * @param guidance 指导建议内容
	 */
	void guide(Long surveySendId, String guidance) throws BusinessException;

	PageVO<PatientSurveySendVO>  getPatientSurveySendPageMerge(Long doctorId, Long patientId, PageParamVO pageParamsVO) throws BusinessException;

	/**
	 * 根据ID查询随访量表详情
	 *
	 * @param idList 随访量表ID列表
	 * @return 随访量表ID关联记录
	 */
    Map<Long, Survey> querySurveySettingByIds(List<Long> idList);
}
