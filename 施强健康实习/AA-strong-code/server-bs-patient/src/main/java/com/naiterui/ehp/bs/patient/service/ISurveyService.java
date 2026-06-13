package com.naiterui.ehp.bs.patient.service;

import com.drstrong.health.common.response.SurveyInfoResponse;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.patient.vo.survey.SurveyAnswerParam;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * 随访量表服务
 */
public interface ISurveyService {

	/**
	 * 随访量表问题回答
	 */
	void answer(SurveyAnswerParam param) throws BusinessException;

	void selectIllness(Long msgId, String illnessName);

	/**
	 * 查询健康旧问卷url
	 * @param surveyIdList
	 * @return
	 */
	Map<Long, SurveyInfoResponse> selectOldAnswer(List<Long> surveyIdList);

}
