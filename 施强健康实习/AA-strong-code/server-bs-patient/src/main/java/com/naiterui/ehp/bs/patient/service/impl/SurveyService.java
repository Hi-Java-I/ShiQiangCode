package com.naiterui.ehp.bs.patient.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.ChartTypeEnum;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.response.SurveyInfoResponse;
import com.drstrong.health.common.utils.SurveyUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.followup.remote.api.FollowupServiceApi;
import com.drstrong.health.followup.remote.domain.dto.UpdateFollowUpPlansFlowDTO;
import com.drstrong.health.common.followup.UpdateFollowupResultDTO;
import com.drstrong.health.common.followup.FollowupContentInfo;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.CustomMessagePatientDoctorDTO;
import com.drstrong.health.imapi.domain.dto.DoctorSurveySelectedDTO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.naiterui.ehp.bp.bo.survey.SurveyResultSendBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.patient.dao.survey.ISurveyQuestionDao;
import com.naiterui.ehp.bs.patient.dao.survey.ISurveySendAnswerDao;
import com.naiterui.ehp.bs.patient.dao.survey.ISurveySendDao;
import com.naiterui.ehp.bs.patient.dao.survey.ISurveySendReportDao;
import com.naiterui.ehp.bs.patient.domain.SurveyQuestion;
import com.naiterui.ehp.bs.patient.domain.SurveySend;
import com.naiterui.ehp.bs.patient.domain.SurveySendAnswer;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.feign.DoctorFeignClient;
import com.naiterui.ehp.bs.patient.feign.ImFeginClient;
import com.naiterui.ehp.bs.patient.service.ISurveyService;
import com.naiterui.ehp.bs.patient.vo.survey.SurveyAnswerItemParam;
import com.naiterui.ehp.bs.patient.vo.survey.SurveyAnswerParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SurveyService implements ISurveyService {

	private static final String URL_KEY_PREVIEW = "quesPrvw";
	private static final String URL_KEY_ANSWERED = "quesAnsr";
    
	@Autowired
	private ISurveySendDao surveySendDao;
	@Autowired
	private ISurveyQuestionDao surveyQuestionDao;
	@Autowired
	private ISurveySendAnswerDao surveySendAnswerDao;
	@Autowired
	private ISurveySendReportDao surveySendReportDao;
	@Autowired
    private DoctorFeignClient doctorFeignClient;
	@Autowired
    private FollowupServiceApi followupServiceApi;

	@Autowired
	private ImServiceApi imServiceApi;

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void answer(SurveyAnswerParam param) throws BusinessException {
		log.info("量表提交,参数params={}", param);
		Long writingStartTime = param.getWritingStartTime();
		if (writingStartTime == null) {
			throw new BusinessException(ExceptionCodes.PARAM_ERROR, "随访量表填写开始时间不能为空");
		}
		List<SurveyAnswerItemParam> items = param.getItems();
		if (CollectionUtils.isEmpty(items)) {
			throw new BusinessException(ExceptionCodes.PARAM_ERROR, "随访量表问题回答项不能为空");
		}
		Long surveySendId = param.getSurveySendId();
		SurveySend surveySend = surveySendDao.get(surveySendId);
		if (surveySend == null) {
			throw new BusinessException(ExceptionCodes.PARAM_ERROR, "随访量表推送记录不存在");
		}
		Integer status = surveySend.getStatus();
		if (status >= SurveySend.STATUS_ANSWERED) {
			throw new BusinessException(ExceptionCodes.PARAM_ERROR, "该量表已提交，请不要重复操作");
		}
		
		//获取问题列表
		Long surveyId = surveySend.getSurveyId();
		List<SurveyQuestion> questions = surveyQuestionDao.findBySurveyId(surveyId);
		if (CollectionUtils.isEmpty(questions)) {
			throw new BusinessException(ExceptionCodes.PARAM_ERROR, "随访量表问题列表为空");
		}
		Map<Long, SurveyQuestion> questionMap = questions.stream()
				.collect(Collectors.toMap(SurveyQuestion::getId, Function.identity()));
		
		//构造回答项map，key为questionId，并校验问题存在
		Map<Long, SurveyAnswerItemParam> answerMap = new HashMap<>();
		for (SurveyAnswerItemParam item : items) {
			item.setAnswerScore(item.getAnswerScore() != null ? item.getAnswerScore() : 0);
			SurveyQuestion question = questionMap.get(item.getQuestionId());
			if (question == null) {
				throw new BusinessException(ExceptionCodes.PARAM_ERROR, "随访量表问题不存在,id=" + item.getQuestionId());
			}
			if (SurveyQuestion.TYPE_AUTO_SCORE.equals(question.getQuestionType())) {
				if (question.getAutoScoreStart() < 1 || question.getAutoScoreEnd() > questions.size()) {
					throw new BusinessException(ExceptionCodes.PARAM_ERROR, 
							"随访量表自动计算得分位置配置错误：questionId=" + item.getQuestionId() 
							+ ", autoScoreStart=" + question.getAutoScoreStart() 
							+", autoScoreEnd=" + question.getAutoScoreEnd() 
							);
				}
			}
			answerMap.put(question.getId(), item);
		}
		
		int totalScore = 0;
		for (SurveyAnswerItemParam item : items) {
			int answerScore = item.getAnswerScore();
			SurveyQuestion question = questionMap.get(item.getQuestionId());
			if (SurveyQuestion.TYPE_AUTO_SCORE.equals(question.getQuestionType())) {
				//自动计算得分
				item.setAnswerScore(autoScore(question, questions, answerMap));
			} else if (SurveyQuestion.TYPE_CUSTOM_SCORE.equals(question.getQuestionType())) {
				//总分使用前端计算结果
				totalScore = item.getAnswerScore();
			}else {
				//累加总分
				totalScore += answerScore;
			}
			//保存回答记录
			SurveySendAnswer answer = SurveySendAnswer.builder()
					.surveySendId(surveySend.getId()).surveyId(surveyId)
					.surveyQuestionId(item.getQuestionId())
					.answerOrder(item.getAnswerOrder())
					.answerDetail(item.getAnswerDetail())
					.answerScore(item.getAnswerScore())
					.build();
			surveySendAnswerDao.save(answer);
		}
		
		//更新状态
		surveySend.setWritingStart(new Date(writingStartTime));
		surveySend.setStatus(YesNoEnum.isYes(surveySend.getSurveySource()) ? SurveySend.STATUS_FINISH : SurveySend.STATUS_ANSWERED);
		surveySend.setWritingAt(new Date());
		surveySend.setSurveyScore(totalScore);
		surveySendDao.save(surveySend);
		//累加提交总数
		surveySendReportDao.updateSubmitCount(surveySend.getSurveyId(), 1);
		
		//发送卷结果IM消息
		SurveyResultSendBO surveyResultSendVO = SurveyResultSendBO.builder()
				.doctorId(surveySend.getDoctorId()).patientId(surveySend.getPatientId())
				.businessId(surveySend.getBusinessId())
				.formSendId(surveySend.getId())
				.formRecordId(surveySend.getSurveyId())
                .formSendTime(surveySend.getSendAt()).formSubmitTime(surveySend.getWritingAt())
                .formTitle(surveySend.getSurveyName())
                .formUrl(surveySendAnsweredUrl(surveySendId, surveySend.getSurveyId(), surveySend.getSurveyUrl()))
                //TODO: should we set sendType?
                //.sendType(surveySend.getPlan)
                .formResult(formResult(totalScore, surveySend.getSendMethod()))
				.build();
//		imFeginClient.sendSurveyResult(surveyResultSendVO);
        //没有分值不设置分值
		if(surveyResultSendVO.getFormRecordId()==19){
			surveyResultSendVO.setFormResult("见随访详情");
		}
		CustomMessagePatientDoctorDTO customMessageDTO = new CustomMessagePatientDoctorDTO();
		customMessageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
		customMessageDTO.setFrom(surveySend.getUcPatientId().toString());

		customMessageDTO.setDoctorId(surveySend.getUcDoctorId());
		customMessageDTO.setPatientId(surveySend.getUcPatientId());
		customMessageDTO.setMsgType(MsgTypeEnum.PATIENT_FILL_SURVEY.getBusinessType());
		//参数拼接
		String jsonString = JSONObject.toJSONString(surveyResultSendVO);
		Map map = JSONObject.parseObject(jsonString, Map.class);

		customMessageDTO.setData(map);
		CommonResponse<MsgVO> msgVOCommonResponse = imServiceApi.sendCustomMessageWithPatientDoctor(customMessageDTO);
		log.info("im发送消息result code：{}, msg:{}", msgVOCommonResponse.getCode(), msgVOCommonResponse.getMsg());
		
		//随访提交通知到医生端
		doctorFeignClient.surveyFollowUpNotice(surveySendId);

		// 处理更新随访子表
		try {
			handleRelatedFollowupInfo(surveySend);
		} catch (Exception e) {
			log.error("处理更新随访子表异常, surveySendId={}", surveySend.getId());
		}
	}

	private void handleRelatedFollowupInfo(SurveySend surveySend) {
		// 量表来源 null:默认 0：随访计划(医助关联随访计划，与医生端没关系) 1：导诊咨询 2：临观随访  3：医生随访 4：平台随访
		if (surveySend.getSurveySource() > 1 && surveySend.getSurveySource() < 5 && surveySend.getPlanId() > 0) {
			log.info("开始处理量表关联随访, surveySendId={}, surveySource={}, fuPlanRelationId={}", surveySend.getId(), surveySend.getSurveySource(), surveySend.getPlanId());

			FollowupContentInfo contentInfo = new FollowupContentInfo().setBusinessType(3).setBusinessName("随访量表")
					.setExtra(surveySend.getSurveyName()).setBusinessId(surveySend.getSurveyId())
					// 根据url获取回答后的url
					.setResult(SurveyUtils.surveySendAnsweredUrl(surveySend.getId(), surveySend.getSurveyId(), surveySend.getSurveyUrl()))
					.setBusinessUrl(surveySend.getSurveyUrl())
					.setCommitFlag(YesNoEnum.YES.getValue()).setCommitTime(new Date())
					.setCommitAccountType(UserUtil.getRole()).setCommitUserId(UserUtil.getUserId());
			UpdateFollowupResultDTO dto = new UpdateFollowupResultDTO()
					.setFollowupType(getFollowupTypeBySurveySource(surveySend.getSurveySource()))
					.setFuPlanRelationId(surveySend.getPlanId()).setFollowupContentInfo(contentInfo);
			CommonResponse<Void> response = followupServiceApi.updateAllFollowUpResult(dto);
			log.info("处理量表关联随访结果, surveySendId={}, result={}", surveySend.getId(), response);
			return;
		}
		log.info("没有关联到随访, 不需要处理关联随访关系, surveySendId={}, surveySource={}, fuPlanRelationId={}", surveySend.getId(), surveySend.getSurveySource(), surveySend.getPlanId());
	}

	private Integer getFollowupTypeBySurveySource(Integer surveySource) {
		// surveySource: 2：临观随访  3：医生随访 4：平台随访    followupType: 0-医生随访  1-临观随访 2-平台随访
		switch (surveySource) {
			case 2:
				return 1;
			case 3:
				return 0;
			default:
				return 2;
		}
	}

	@Override
	public void selectIllness(Long msgId, String illnessName) {
		log.info("消息id为：{}，疾病：{}改为选择状态", msgId, illnessName);
		DoctorSurveySelectedDTO dto = new DoctorSurveySelectedDTO();
		dto.setMsgId(msgId);
		dto.setIllnessName(illnessName);
		CommonResponse<Void> response = imServiceApi.doctorSurveySelected(dto);
		log.info("im发送消息result code：{}, msg:{}", response.getCode(), response.getMsg());
	}

	@Override
	public Map<Long, SurveyInfoResponse> selectOldAnswer(List<Long> surveyIdList) {
		if (CollectionUtils.isEmpty(surveyIdList)) {
			return new HashMap<>();
		}
		List<SurveySend> surveySends = surveySendDao.selectListByIds(surveyIdList);
		Map<Long, SurveyInfoResponse> map = new HashMap<>();
		surveySends.forEach(surveySend -> {
			SurveyInfoResponse surveyInfoResponse = new SurveyInfoResponse();
			String url = surveySendAnsweredUrl(surveySend.getId(), surveySend.getSurveyId(), surveySend.getSurveyUrl());
			surveyInfoResponse.setSurveyId(surveySend.getSurveyId());
			surveyInfoResponse.setSurveyName(surveySend.getSurveyName());
			surveyInfoResponse.setSurveyUrl(url);
			surveyInfoResponse.setId(surveySend.getId());
			map.put(surveySend.getId(),  surveyInfoResponse);
		});
		return map;
	}

	private static String formResult(int totalScore, Integer sendMethod) {
		if (SurveySend.SEND_METHOD_MANUAL.equals(sendMethod)) {
			return totalScore + "分";
		} else {
			//系统自动发送的问卷显示“见随访详情” (2.1.8调整)
			return "见随访详情";
		}
	}
	
	/**
	 * 拼接已填写或已提交的url
	 * 【未发送、已发送】：https://patienttest.drstrong.cn/vue/dist/#/quesPrvw/11
	 * 【已提交、已指导】：https://patienttest.drstrong.cn/vue/dist/#/quesAnsr/11/547
	 */
	public static String surveySendAnsweredUrl(Long surveySendId, Long surveyId, String surveyUrl) {
		int priviewUrlKeyworkIndex = surveyUrl.lastIndexOf(URL_KEY_PREVIEW);
		if (priviewUrlKeyworkIndex > 0) {
			String surveyUrlPrefix = surveyUrl.substring(0, priviewUrlKeyworkIndex);
			StringBuilder surveySendUrl = new StringBuilder(surveyUrlPrefix);
			surveySendUrl.append(URL_KEY_ANSWERED).append("/").append(surveyId).append("/").append(surveySendId);
			return surveySendUrl.toString();
		} else {
			log.error("随访: surveySendAnsweredUrl解析失败：{}", surveyUrl);
			return surveyUrl;
		}
	}
	
	private static Integer autoScore(SurveyQuestion autoScoreQuestion, 
			List<SurveyQuestion> questions, Map<Long, SurveyAnswerItemParam> answerMap) {
		int score = 0;
		for (int questionIndex = autoScoreQuestion.getAutoScoreStart() - 1; 
				questionIndex <= autoScoreQuestion.getAutoScoreEnd() - 1; 
				questionIndex++) {
			SurveyQuestion question = questions.get(questionIndex);
			// 只累加不是自动计算得分的题目
			if (!SurveyQuestion.TYPE_AUTO_SCORE.equals(question.getQuestionType())) {
				SurveyAnswerItemParam answer = answerMap.get(question.getId());
				score += answer.getAnswerScore();
			}
		}
		return score;
	}

}
