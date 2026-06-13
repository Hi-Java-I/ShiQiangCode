package com.naiterui.ehp.bs.doctor.service.impl;

import java.time.Duration;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.vo.scale.SurveySendCheckParamVO;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.BusinessUserIdDTO;
import com.drstrong.health.user.dto.request.scale.ScaleCenterBaseParam;
import com.drstrong.health.user.dto.response.activity.ActivityRecordResponse;
import com.drstrong.health.user.enums.ScaleCenterTypeEnum;
import com.drstrong.health.user.vo.UcUserIdVO;
import com.drstrong.health.user.vo.scale.ScaleCenterSendVO;
import com.drstrong.health.user.vo.scale.ScaleSimpleVO;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bs.doctor.config.CustomFormConfig;
import com.naiterui.ehp.bs.doctor.fegin.plus.ActivityProjectScaleRecordFeignPlus;
import com.naiterui.ehp.bs.doctor.fegin.plus.UserFeignPlus;
import com.naiterui.ehp.bs.doctor.mapper.PatientMapper;
import com.naiterui.ehp.bs.doctor.service.IDrPatientRemarkService;
import com.naiterui.ehp.bs.doctor.utils.SurveyUtils;
import com.naiterui.ehp.bs.doctor.vo.survey.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import com.naiterui.common.repository.page.CustomizedPageConvertor;
import com.naiterui.common.repository.page.Page;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.im.PatientMsgSendParamBO;
import com.naiterui.ehp.bp.bo.patient.MsgPublishParamBO;
import com.naiterui.ehp.bp.domain.DrPatientRemarkname;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bs.doctor.dao.IDrPatientRemarkDao;
import com.naiterui.ehp.bs.doctor.dao.IPatientDao;
import com.naiterui.ehp.bs.doctor.dao.IPlanDao;
import com.naiterui.ehp.bs.doctor.dao.IPlanSendDao;
import com.naiterui.ehp.bs.doctor.dao.ISurveyDao;
import com.naiterui.ehp.bs.doctor.dao.ISurveySendDao;
import com.naiterui.ehp.bs.doctor.dao.survey.ISurveyOptionDao;
import com.naiterui.ehp.bs.doctor.dao.survey.ISurveyQuestionDao;
import com.naiterui.ehp.bs.doctor.dao.survey.ISurveySendAnswerDao;
import com.naiterui.ehp.bs.doctor.dao.survey.ISurveySendReportDao;
import com.naiterui.ehp.bs.doctor.domain.Plan;
import com.naiterui.ehp.bs.doctor.domain.PlanSend;
import com.naiterui.ehp.bs.doctor.domain.Survey;
import com.naiterui.ehp.bs.doctor.domain.SurveyOption;
import com.naiterui.ehp.bs.doctor.domain.SurveyQuestion;
import com.naiterui.ehp.bs.doctor.domain.SurveySend;
import com.naiterui.ehp.bs.doctor.domain.SurveySendAnswer;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.fegin.PatientFeignClient;
import com.naiterui.ehp.bs.doctor.service.ISurveyService;
import com.naiterui.ehp.bs.doctor.utils.PatientUtil;

import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

@Slf4j
@Service
public class SurveyService implements ISurveyService {
	
	@Autowired
	private ISurveyDao surveyDao;
	@Autowired
	private IDrPatientRemarkService drPatientRemarkNameService;
	@Autowired
	private ISurveyQuestionDao surveyQuestionDao;
	@Autowired
	private ISurveyOptionDao surveyOptionDao;
	@Autowired
	private ISurveySendDao surveySendDao;
	@Autowired
	private ISurveySendAnswerDao surveySendAnswerDao;
	@Autowired
	private ISurveySendReportDao surveySendReportDao;
	@Autowired
    private IPlanSendDao planSendDao;
	@Autowired
	private IPlanDao planDao;
	@Autowired
	private IPatientDao patientDao;
	@Autowired
	private PatientMapper patientMapper;
	@Autowired
	private PatientMybatisServiceImpl patientMybatisService;
	@Autowired
    private IDrPatientRemarkDao drPatientRemarkDao;
	@Autowired
    private PatientFeignClient patientFeignClient;
	@Autowired
	private UcUserFacade ucUserFacade;

	@Resource
	private ActivityProjectScaleRecordFeignPlus activityProjectScaleRecordFeignPlus;

	@Resource
	private UserFeignPlus userFeignPlus;

	//计算分数题目类型
	private static final Integer surveyS[] ={SurveyDetailVO.TYPE_STANDARD, SurveyDetailVO.TYPE_STANDARD_SEVEN};
	
	@Override
	public SurveyDetailVO getDetail(Long surveyId) throws BusinessException {
		Survey survey = surveyDao.get(surveyId);
    	if (survey == null) {
    		throw new BusinessException(ExceptionCodes.PARAM_ERROR, "随访量表不存在");
    	}
		//获取随访量表关联的所有选项，并按问题ID分组
    	List<SurveyOption> options = surveyOptionDao.findBySurveyId(survey.getId());
    	Map<Long, List<SurveyOption>> questionToOptionsMap = options.stream()
    			.collect(Collectors.groupingBy(option -> option.getSurveyQuestionId()));
    	//获取问题列表
    	List<SurveyQuestion> questions = surveyQuestionDao.findBySurveyId(survey.getId());
    	List<SurveyQuestionVO> questionVos = new ArrayList<>();
    	questions.forEach(question -> {
    		SurveyQuestionVO vo = SurveyQuestionVO.builder().id(question.getId())
    				.questionName(question.getQuestionName()).questionType(question.getQuestionType())
    				.autoScoreStart(question.getAutoScoreStart()).autoScoreEnd(question.getAutoScoreEnd())
    				.build();
    		vo.setOptions(questionToOptionsMap.get(question.getId()));
    		questionVos.add(vo);
    	});
    	SurveyDetailVO detail = SurveyDetailVO.builder()
    			.id(survey.getId()).surveyName(survey.getName())
    			.sendMethod(survey.getSendMethod())
    			.surveyDesc(survey.getDescription()).warmReminder(survey.getWarmReminder())
    			.questions(questionVos)
    			.build();
		return detail;
	}
	
	@Override
	public boolean isSendInWeek(Long patientId, Long doctorId, List<Long> surveyIds, Integer surveyType, Long sendTime) {
		if (YesNoEnum.NO.getValue().equals(surveyType)) {
			return isOldSendInWeek(patientId, surveyIds, sendTime);
		}
		return isNewSendInWeek(patientId, doctorId, surveyIds);
	}

	@Override
	public boolean isSendInWeekV2(SurveySendCheckParamVO param) {
		if (ObjectUtil.isNull(param) || CollectionUtil.isEmpty(param.getSurveyVOList())) {
			throw new BusinessException(BaseExceptionCodes.PARAM_ERROR);
		}

		List<com.drstrong.health.common.vo.scale.SurveyVO> surveyVOList = param.getSurveyVOList();
		Long doctorId = param.getDoctorId();
		Long patientId = param.getPatientId();
		Long sendTime = param.getSendTime();

		Map<Integer, List<com.drstrong.health.common.vo.scale.SurveyVO>> surveyVOMap = surveyVOList.stream().collect(Collectors.groupingBy(com.drstrong.health.common.vo.scale.SurveyVO::getSurveyType));

		List<com.drstrong.health.common.vo.scale.SurveyVO> oldSurveyVOList = surveyVOMap.get(ScaleCenterTypeEnum.OLD_SURVEY.getValue());
		List<com.drstrong.health.common.vo.scale.SurveyVO> newSurveyVOList = surveyVOMap.get(ScaleCenterTypeEnum.NEW_MIDDLE_PLATFORM_SURVEY.getValue());
		List<com.drstrong.health.common.vo.scale.SurveyVO> projectSurveyVOList = surveyVOMap.get(ScaleCenterTypeEnum.NEW_PROJECT_SURVEY.getValue());

		if (CollectionUtil.isEmpty(oldSurveyVOList) && CollectionUtil.isEmpty(newSurveyVOList) && CollectionUtil.isEmpty(projectSurveyVOList)) {
			log.warn("isSendInWeek 未查询到量表记录，surveyVOList:{}", surveyVOList);
			return false;
		}
		boolean oldSurveyCheck = false;
		boolean newSurveyCheck = false;
		boolean projectSurveyCheck = false;
		if (CollectionUtil.isNotEmpty(oldSurveyVOList)) {
			List<Long> oldSurveyIdList = oldSurveyVOList.stream().map(com.drstrong.health.common.vo.scale.SurveyVO::getSurveyId).distinct().collect(Collectors.toList());
			// 这里获取到的是老随访量表关联的新量表中心的ID，得获取到对应的老随访量表ID
			List<ScaleSimpleVO> scaleSimpleVOList = userFeignPlus.queryScaleSimpleListByIds(oldSurveyIdList);
			if (CollectionUtil.isNotEmpty(scaleSimpleVOList)) {
				// 获取老随访量表ID
				oldSurveyIdList = scaleSimpleVOList.stream().map(ScaleSimpleVO::getScaleId).distinct().collect(Collectors.toList());
				oldSurveyCheck = isOldSendInWeek(patientId, oldSurveyIdList, sendTime);
			}
		}
		if (CollectionUtil.isNotEmpty(newSurveyVOList)) {
			List<Long> newSurveyIdList = newSurveyVOList.stream().map(com.drstrong.health.common.vo.scale.SurveyVO::getSurveyId).distinct().collect(Collectors.toList());
			newSurveyCheck = checkNewSurvey(newSurveyIdList, patientId, doctorId);
		}
		if (CollectionUtil.isNotEmpty(projectSurveyVOList)) {
			List<Long> projectSurveyIdList = projectSurveyVOList.stream().map(com.drstrong.health.common.vo.scale.SurveyVO::getSurveyId).distinct().collect(Collectors.toList());
			List<ScaleSimpleVO> scaleSimpleVOList = userFeignPlus.queryScaleSimpleListByIds(projectSurveyIdList);
			List<Long> scaleIdList = scaleSimpleVOList.stream().map(ScaleSimpleVO::getScaleId).collect(Collectors.toList());
			projectSurveyCheck = isNewSendInWeek(patientId, doctorId, scaleIdList);
		}
		// 任意一种类型量表在一周内发送过，则返回true
		return oldSurveyCheck || newSurveyCheck || projectSurveyCheck;
	}

	/**
	 * 检查新健康中心量表
	 */
	private boolean checkNewSurvey(List<Long> newSurveyIdList, Long patientId, Long doctorId) {
		// 查询发送结果表，看是否已经发送过（按照医患维度，不区分就诊人）
		ScaleCenterBaseParam scaleCenterBaseParam = ScaleCenterBaseParam.builder()
				.scaleCenterIdList(newSurveyIdList)
				.doctorId(doctorId)
				.patientId(patientId)
				.build();
		// 查询最近一次的发送记录
		List<ScaleCenterSendVO> scaleCenterSendVOList = userFeignPlus.queryLastScaleCenterSendListByScaleCenterIdAndDoctorAndPatientRelation(scaleCenterBaseParam);
		if (CollectionUtil.isEmpty(scaleCenterSendVOList)) {
			return false;
		}
		// 判断一下每一个发送时间，是否在7天内
		Map<Long, ScaleCenterSendVO> sendRecordMap = scaleCenterSendVOList.stream().collect(Collectors.toMap(ScaleCenterSendVO::getScaleCenterId, Function.identity(), (existing, replacement) -> existing));

		return newSurveyIdList.stream()
				.anyMatch(newSurveyId -> {
					ScaleCenterSendVO sendRecord = sendRecordMap.get(newSurveyId);

					// 如果有记录且在7天内，返回true（说明7天内已经发送过了）
					return ObjectUtil.isNotNull(sendRecord) &&
							cn.hutool.core.date.DateUtil.between(sendRecord.getSendTime(), new Date(), DateUnit.DAY) <= 7;
				});
	}

	private boolean isNewSendInWeek(Long patientId, Long doctorId, List<Long> surveyIds) {
		ActivityRecordResponse lastRecord = activityProjectScaleRecordFeignPlus.getLastRecord(patientId, doctorId, surveyIds.get(0));
		if (lastRecord == null) {
			return false;
		}
		return cn.hutool.core.date.DateUtil.offsetDay(lastRecord.getCreatedAt(), 7).isAfter(new Date());
	}

	private boolean isOldSendInWeek(Long patientId, List<Long> surveyIds, Long sendTime) {
		List<SurveySend> surveySendList = surveySendDao.findRecentByPatientIdAndSurveyIdList(patientId, surveyIds);
		log.info("发送量表记录:{}", surveySendList);
		if (CollUtil.isNotEmpty(surveySendList)) {
			for (SurveySend surveySend : surveySendList) {
				Date recentlySendAt = surveySend.getSendAt();
				long passedTime = sendTime - recentlySendAt.getTime();
				//判断是否在一周内已发送过
				if (passedTime <= Duration.ofDays(7).getSeconds() * 1000) {
					return true;
				}
			}
		}
		return false;
	}

	@Override
	public PageVO<SurveySendInfo> getBusinessSendPage(Long doctorId, Integer status, PageParamVO pageParamsVO) {
		Page<SurveySend> sendPage = surveySendDao.findByDoctorIdAndStatusAndBusinessId(doctorId, status,
				pageParamsVO.getPage(), pageParamsVO.getNum());
		List<SurveySend> sends = sendPage.getResult();
		if (CollectionUtils.isEmpty(sends)) {
			return new PageVO<>();
		}
		Set<Long> patientIds = sends.stream().map(send -> send.getPatientId()).collect(Collectors.toSet());
		//获取患者信息
		List<Patient> patients = patientMybatisService.selectList(patientIds);
//		List<Patient> patients = patientDao.findAllPatientByIds(new ArrayList<>(patientIds));
		Map<Long, Patient> patientMap = patients.stream().collect(Collectors.toMap(Patient::getId, Function.identity()));

		List<SurveySendInfo> sendVos = new ArrayList<>();
		sends.forEach(send -> {
			Patient patient = patientMap.get(send.getPatientId());
			if (null != patient) {
//				DrPatientRemarkname drRemark = this.drPatientRemarkNameService.getRemarkInfo(doctorId, send.getPatientId());
				String patientName = !StringUtils.isEmpty(patient.getName()) ? patient.getName() : patient.getNickName();
				SurveySendInfo vo = SurveySendInfo.builder()
						.id(send.getId()).status(send.getStatus())
						.surveyName(send.getSurveyName()).surveyScore(send.getSurveyScore())
						.sendAt(DateUtil.formatDate(send.getSendAt(), DateUtil.DATE_TIME))
						.writingAt(DateUtil.formatDate(send.getWritingAt(), DateUtil.DATE_TIME))
						.patientId(patient.getId())
//						.patientName(PatientUtil.getPatientName(patient, drRemark))
						.patientName(patientName)
						.patientGender(PatientUtil.getGenderName(patient.getGender()))
						.patientAge(PatientUtil.getPatientAge(patient.getBirthday(), null))
						.build();
				if (CharSequenceUtil.isNotBlank(send.getSurveyUrl()) && send.getStatus() >= SurveySend.STATUS_ANSWERED) {
					vo.setSurveyUrl(SurveyUtils.surveySendAnsweredUrl(send.getId(), send.getSurveyId(), send.getSurveyUrl()));
				} else {
					vo.setSurveyUrl(send.getSurveyUrl());
				}
				sendVos.add(vo);
			}
		});
		return CustomizedPageConvertor.pageConvert(sendPage, sendVos);
	}
	
	@Override
	public PageVO<PatientSurveySendVO> getPatientSurveySendPage(Long doctorId, Long patientId, PageParamVO pageParamsVO) {
		Page<SurveySend> sendPage = surveySendDao.findByDoctorIdAndPatientId(doctorId, patientId, 
				pageParamsVO.getPage(), pageParamsVO.getNum());
		log.info("send:{}",sendPage);
        List<SurveySend> sends = sendPage.getResult();
        if (CollectionUtils.isEmpty(sends)) {
            return new PageVO<PatientSurveySendVO>();
        }
        List<PatientSurveySendVO> resultList = new ArrayList<>();
        sends.forEach(send -> {
        	PlanSend planSend = planSendDao.get(send.getPlanSendId());
        	PatientSurveySendVO resultVo = PatientSurveySendVO.builder()
        			.id(send.getId()).surveyName(send.getSurveyName())
        			.doctorId(send.getDoctorId())
        			.planSendType(planSend==null?2:planSend.getType())
        			.writingAt(DateUtil.formatDate(send.getWritingAt(), DateUtil.DATE_TIME_FORMAT))
                    .sendAt(DateUtil.formatDate(send.getSendAt(), DateUtil.DATE_TIME_FORMAT))
                    .status(send.getStatus())
        			.build();
        	if (send.getStatus() >= SurveySend.STATUS_ANSWERED) {
				resultVo.setSurveyUrl(SurveyUtils.surveySendAnsweredUrl(send.getId(), send.getSurveyId(), send.getSurveyUrl()));
				if(Objects.equals(send.getSurveyName(),"用药情况随访问卷")
						|| Objects.equals(send.getSurveyName(),"复诊情况随访问卷")){
					if(Objects.equals(send.getSurveyScore() ,0)){
						resultVo.setSurveyResult("见随访详情");
					}else {
						resultVo.setSurveyResult(send.getSurveyScore() + "分");
					}
				}else {
					resultVo.setSurveyResult(send.getSurveyScore() + "分");
				}
			} else {
        		resultVo.setSurveyUrl(send.getSurveyUrl());
        		resultVo.setSurveyResult(null);
        	}
        	Long planId = send.getPlanId();
        	if (planId != null&&planId!=0L) {
        		Plan plan = planDao.get(planId);
                // 总次数
                Integer times = planSendDao.getCountTimesByPlanId(planId);
                resultVo.setPlanName(plan.getName());
                resultVo.setSendCount(String.format("第%d次（共%d次）", send.getPlanNumber(), times));
        	}
            resultList.add(resultVo);
        });
        return CustomizedPageConvertor.pageConvert(sendPage, resultList);
	}


	@Override
	public PageVO<PatientSurveySendVO> getPatientSurveySendPagePatientMerge(GaugeQueryVO gaugeQueryVO, PageParamVO pageParamsVO) throws BusinessException {

		log.info("根据patientId:{}获取用户中心id", gaugeQueryVO.getPatientId());
		Long patientId = gaugeQueryVO.getPatientId();
		UcUserIdVO data = ucUserFacade.businessId2ucId(BusinessUserIdDTO.builder().patientId(patientId).build()).getData();
		Long ucPatientId = data.getUcPatientId();
		if (Objects.isNull(ucPatientId)){
			log.info("获取ucPatientId为空，patientId：{}", patientId);
			throw new BusinessException(ExceptionCodes.PATIENT_ERROR);
		}

		Page<SurveySend> sendPage = surveySendDao.findByDoctorIdAndUcPatientIdPatientMerge(gaugeQueryVO, ucPatientId,
				pageParamsVO.getPage(), pageParamsVO.getNum());
		List<SurveySend> sends = sendPage.getResult();
		if (CollectionUtils.isEmpty(sends)) {
			return new PageVO<PatientSurveySendVO>();
		}
		List<PatientSurveySendVO> resultList = new ArrayList<>();
		sends.forEach(send -> {
			PlanSend planSend = planSendDao.get(send.getPlanSendId());
			PatientSurveySendVO resultVo = PatientSurveySendVO.builder()
					.id(send.getId()).surveyName(send.getSurveyName())
					.doctorId(send.getDoctorId())
					.planSendType(planSend==null?2:planSend.getType())
					.writingAt(DateUtil.formatDate(send.getWritingAt(), DateUtil.DATE_TIME_FORMAT))
					.sendAt(DateUtil.formatDate(send.getSendAt(), DateUtil.DATE_TIME_FORMAT))
					.status(send.getStatus())
					.activityFlag(send.getActivityFlag())
					.build();
			if (send.getStatus() >= SurveySend.STATUS_ANSWERED && !YesNoEnum.isYes(send.getSurveyShape())) {
				resultVo.setSurveyUrl(SurveyUtils.surveySendAnsweredUrl(send.getId(), send.getSurveyId(), send.getSurveyUrl()));
				if(Objects.equals(send.getSurveyName(),"用药情况随访问卷")
						|| Objects.equals(send.getSurveyName(),"复诊情况随访问卷")){
					if(Objects.equals(send.getSurveyScore() ,0)){
						resultVo.setSurveyResult("见随访详情");
					}else {
						resultVo.setSurveyResult(send.getSurveyScore() + "分");
					}
				}else {
					resultVo.setSurveyResult(send.getSurveyScore() + "分");
				}
			} else {
				resultVo.setSurveyUrl(send.getSurveyUrl());
				resultVo.setSurveyResult(null);
			}
			Long planId = send.getPlanId();
			if (planId != null && planId!=0L) {
				Plan plan = planDao.get(planId);
				// 总次数
				Integer times = planSendDao.getCountTimesByPlanId(planId);
				resultVo.setPlanName(plan.getName());
				resultVo.setSendCount(String.format("第%d次（共%d次）", send.getPlanNumber(), times));
			}
			resultList.add(resultVo);
		});
		return CustomizedPageConvertor.pageConvert(sendPage, resultList);
	}

	
	private SurveySend getSurveySend(Long surveySendId) throws BusinessException {
		SurveySend surveySend = surveySendDao.get(surveySendId);
		if (surveySend == null) {
    		throw new BusinessException(ExceptionCodes.PARAM_ERROR, "随访量表推送记录不存在");
    	}
		return surveySend;
	}

	@Override
	public SurveySendDetailVO getSendDetail(Long surveySendId) throws BusinessException {
		SurveySend surveySend = getSurveySend(surveySendId);
		SurveyDetailVO surveyDetail = getDetail(surveySend.getSurveyId());
    	SurveySendDetailVO detail = SurveySendDetailVO.builder()
    			.id(surveySend.getId()).status(surveySend.getStatus())
    			.surveyName(surveyDetail.getSurveyName()).surveyDesc(surveyDetail.getSurveyDesc())
    			.warmReminder(surveyDetail.getWarmReminder())
    			.sendMethod(surveyDetail.getSendMethod())
    			.patientId(surveySend.getPatientId())
    			.build();
    	if (!Survey.SEND_METHOD_MANUAL.equals(surveyDetail.getSendMethod())) {
    		//如果是系统自动发送的量表，返回患者姓名
			Patient patient = patientMapper.selectById(surveySend.getPatientId());
//			Patient patient = patientDao.get(surveySend.getPatientId());
        	DrPatientRemarkname remarkInfo = drPatientRemarkDao.getRemarkname(surveySend.getDoctorId(), patient.getId());
        	detail.setPatientName(PatientUtil.getPatientName(patient, remarkInfo));
    	}
    	
    	List<SurveyQuestionVO> questionVos = surveyDetail.getQuestions();
    	//如果状态为已提交或已指导，则获取答案列表
    	if (surveySend.getStatus() >= SurveySend.STATUS_ANSWERED) {
    		List<SurveySendAnswer> answers = surveySendAnswerDao.findBySurveySendId(surveySendId);
			log.info("随访量表答案:{}",answers);
    		Map<Long, SurveySendAnswer> questionToAnswerMap = answers.stream()
    				.collect(Collectors.toMap(SurveySendAnswer::getSurveyQuestionId, Function.identity(), 
    						//如果出现同一个问题有多个提交答案，只取第一个
    						(first, duplicate) -> {return first;}, HashMap::new));
			//多个答案
			Map<Long, List<SurveySendAnswer>> answerMap = answers.stream()
					.collect(Collectors.groupingBy(SurveySendAnswer::getSurveyQuestionId));
			questionVos.forEach(questionVo -> {
				SurveySendAnswer answer = questionToAnswerMap.get(questionVo.getId());
				if (answer != null) {
					questionVo.setAnswerOrder(answer.getAnswerOrder());
					questionVo.setAnswerDetail(answer.getAnswerDetail());
					questionVo.setAnswerScore(answer.getAnswerScore());
				}
				List<SurveySendAnswer> surveySendAnswerEntities = answerMap.get(questionVo.getId());
				if (surveySendAnswerEntities != null){
					List<Integer> answerOrders = surveySendAnswerEntities.stream().map(SurveySendAnswer::getAnswerOrder).collect(Collectors.toList());
					questionVo.setAnswerOrders(answerOrders);
				}
				// 兼容 样式问题
				if(Arrays.asList(surveyS).contains(questionVo.getQuestionType())){
					questionVo.setQuestionType(SurveyDetailVO.TYPE_STANDARD);
				}
			});
    		detail.setGuidance(surveySend.getGuidance());
    		if(surveySend.getStatus()==3){
    			detail.setGuidanceStatus(3);
			}else {
				detail.setGuidanceStatus(0);
			}

			//过滤没有答案的问题
			questionVos = questionVos.stream().filter(questionVo -> Objects.nonNull(questionVo.getAnswerOrder()) || CollUtil.isNotEmpty(questionVo.getAnswerOrders())).collect(Collectors.toList());
    	}
    	detail.setQuestions(questionVos);
    	return detail;
	}

	@Override
	public Integer getSendStatus(Long surveySendId) throws BusinessException {
		SurveySend surveySend = getSurveySend(surveySendId);
		return surveySend.getStatus();
	}
	
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void guide(Long surveySendId, String guidance) throws BusinessException {
		SurveySend surveySend = getSurveySend(surveySendId);
		Integer status = surveySend.getStatus();
		if (status < SurveySend.STATUS_ANSWERED) {
			throw new BusinessException(ExceptionCodes.SURVEY_NEW_SEND_STATUS_ERROR, "状态错误：患者未提交");
		}
		surveySend.setGuidance(guidance);
		surveySend.setStatus(SurveySend.STATUS_GUIDED);
		surveySend.setGuideAt(new Date());
		surveySendDao.update(surveySend);
		//累加指导总数
		surveySendReportDao.updateGuideCount(surveySend.getSurveyId(), 1);
		
		//发送医嘱提醒至患者端
		MsgPublishParamBO message = MsgPublishParamBO.builder()
	        .doctorId(surveySend.getDoctorId())
	        .patientId(surveySend.getPatientId())
	        .surveyRecordId(String.valueOf(surveySendId))
	        .content(ellipsisText(guidance))
	        .msgType(PatientMsgSendParamBO.MsgType.SURVEY_GUIDE)
	        .build();
		patientFeignClient.publishMessage(message);
	}

	@Override
	public PageVO<PatientSurveySendVO> getPatientSurveySendPageMerge(Long doctorId, Long patientId, PageParamVO pageParamsVO) throws BusinessException {
		GaugeQueryVO gaugeQueryVO = new GaugeQueryVO();
		gaugeQueryVO.setDoctorId(doctorId);
		gaugeQueryVO.setPatientId(patientId);
		PageVO<PatientSurveySendVO> sendPagePatientMerge = getPatientSurveySendPagePatientMerge(gaugeQueryVO,pageParamsVO);
		return sendPagePatientMerge;
	}

	private static String ellipsisText(String guidance) {
		if (StringUtils.hasText(guidance) && guidance.length() > 32) {
			return new StringBuilder(guidance.substring(0, 28)).append("...").toString();
		}
		return guidance;
	}

	@Override
	public Map<Long, Survey> querySurveySettingByIds(List<Long> idList) {
		if (CollectionUtil.isEmpty(idList)) {
			return Maps.newHashMap();
		}
		List<Survey> surveyList = surveyDao.getSurveyByIdList(idList);
		if (CollectionUtil.isEmpty(surveyList)) {
			return Maps.newHashMap();
		}
		return surveyList.stream().collect(Collectors.toMap(Survey::getId, dto -> dto, (v1, v2) -> v1));
	}
}
