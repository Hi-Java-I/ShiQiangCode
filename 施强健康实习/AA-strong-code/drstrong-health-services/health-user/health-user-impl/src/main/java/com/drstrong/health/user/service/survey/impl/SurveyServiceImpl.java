package com.drstrong.health.user.service.survey.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.constant.EventIdConstant;
import com.drstrong.health.common.constant.ImMsgConstant;
import com.drstrong.health.common.enums.ChartTypeEnum;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.im.SurveyResultMessage;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.DoctorAssistantMqMsg;
import com.drstrong.health.common.utils.ImMsgUtil;
import com.drstrong.health.common.utils.SurveyUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.followup.UpdateFollowupResultDTO;
import com.drstrong.health.followup.remote.api.FollowupServiceApi;
import com.drstrong.health.common.followup.FollowupContentInfo;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.CustomMessagePatientDoctorDTO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.user.config.ApolloConfig;
import com.drstrong.health.user.config.ImMsgSettingConfig;
import com.drstrong.health.user.dao.*;
import com.drstrong.health.user.dto.request.SurveyAnswerItemParam;
import com.drstrong.health.user.dto.request.SurveyAnswerParam;
import com.drstrong.health.user.entity.*;
import com.drstrong.health.user.enums.PatientErrorCodeEnum;
import com.drstrong.health.user.enums.ScaleCenterTypeEnum;
import com.drstrong.health.user.feign.ImFeignClient;
import com.drstrong.health.user.handler.MqMessageHandler;
import com.drstrong.health.user.service.log.HealthLogHandler;
import com.drstrong.health.user.service.scale.center.IScaleCenterBaseService;
import com.drstrong.health.user.service.survey.ISurveyService;
import com.drstrong.health.user.vo.scale.ScaleSimpleVO;
import com.drstrong.health.user.vo.survery.SurveyDetailVO;
import com.drstrong.health.user.vo.survery.SurveyOptionVO;
import com.drstrong.health.user.vo.survery.SurveyQuestionVO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.drstrong.health.user.entity.SurveyQuestionEntity.TYPE_TEXT;

/**
 * <p>
 * 问卷基础数据 服务实现类
 * </p>
 *
 * @author zkp
 * @since 2021-09-06
 */

@Slf4j
@Service
public class SurveyServiceImpl extends ServiceImpl<SurveyDao, SurveyEntity> implements ISurveyService {

    private static final String URL_KEY_PREVIEW = "quesPrvw";
    private static final String URL_KEY_ANSWERED = "quesAnsr";

    @Autowired
    private SurveyDao surveyDao;

    @Autowired
    private SurveyOptionDao surveyOptionDao;

    @Autowired
    private SurveyQuestionDao surveyQuestionDao;

    @Autowired
    private SurveySendDao surveySendDao;

    @Autowired
    private SurveySendAnswerDao surveySendAnswerDao;

    @Autowired
    private SurveySendReportDao surveySendReportDao;

    @Autowired
    private ImFeignClient imFeignClient;

    @Autowired
    private MqMessageHandler mqMessageHandler;

    @Autowired
    private ImServiceApi imServiceApi;

    @Value("${bs.doctor.rocketmq.topic.doctor-assisant-work-order-topic}")
    private String daWorkOrderTopic;

    @Autowired
    private HealthLogHandler healthLogHandler;

    @Autowired
    private FollowupServiceApi followupServiceApi;

    @Resource
    private ImMsgSettingConfig imMsgSettingConfig;

    @Resource
    private ApolloConfig apolloConfig;

    @Resource
    private IScaleCenterBaseService scaleCenterBaseService;

    //计算分数题目类型
    private static final Integer surveyS[] ={SurveyQuestionEntity.TYPE_STANDARD, SurveyQuestionEntity.TYPE_STANDARD_SEVEN};

    @Override
    public Result<SurveyDetailVO> getDetail(Long surveyId, Long surveySendId) {
        SurveyEntity survey = surveyDao.selectById(surveyId);
        if (survey == null) {
            return Result.failed("随访量表不存在");
        }

        //获取随访量表关联的所有选项，并按问题ID分组
        QueryWrapper<SurveyOptionEntity> optionQueryWrapper = Wrappers.query();
        optionQueryWrapper.eq("survey_id", surveyId);
        List<SurveyOptionEntity> options = surveyOptionDao.selectList(optionQueryWrapper);
        List<SurveyOptionVO> optionVOS = BeanUtil.copyToList(options, SurveyOptionVO.class);

        Map<Long, List<SurveyOptionVO>> questionToOptionsMap = optionVOS.stream().collect(Collectors.groupingBy(surveyOptionVO -> surveyOptionVO.getSurveyQuestionId()));

        //获取问题列表
        QueryWrapper<SurveyQuestionEntity> questionQueryWrapper = Wrappers.query();
        questionQueryWrapper.eq("survey_id", surveyId);
        List<SurveyQuestionEntity> questions = surveyQuestionDao.selectList(questionQueryWrapper);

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

        //患者是否填写
        SurveySendEntity surveySend = surveySendDao.selectById(surveySendId);
        if (surveySend != null) {
            Integer status = surveySend.getStatus();
            detail.setGuidance(surveySend.getGuidance());
            if (status >= SurveySendEntity.STATUS_ANSWERED) {
                detail.setSubmitStatus(SurveySendEntity.STATUS_SENDED);
            } else {
                detail.setSubmitStatus(SurveySendEntity.STATUS_INIT);
            }
            //判断是否已指导
            if (SurveySendEntity.STATUS_GUIDED.equals(status)) {
                detail.setGuidanceStatus(SurveySendEntity.STATUS_GUIDED);
            } else {
                detail.setGuidanceStatus(SurveySendEntity.STATUS_INIT);
            }
            //设置答案
            List<SurveySendAnswerEntity> answers = surveySendAnswerDao.findBySurveySendId(surveySendId);
            Map<Long, SurveySendAnswerEntity> questionToAnswerMap = answers.stream()
                    .collect(Collectors.toMap(SurveySendAnswerEntity::getSurveyQuestionId, Function.identity(),
                            //如果出现同一个问题有多个提交答案，只取第一个
                            (first, duplicate) -> {
                                return first;
                            }, HashMap::new));
            //多个答案
            Map<Long, List<SurveySendAnswerEntity>> answerMap = answers.stream()
                    .collect(Collectors.groupingBy(SurveySendAnswerEntity::getSurveyQuestionId));
            questionVos.forEach(questionVo -> {
                SurveySendAnswerEntity answer = questionToAnswerMap.get(questionVo.getId());
                if (answer != null) {
                    questionVo.setAnswerOrder(answer.getAnswerOrder());
                    questionVo.setAnswerDetail(answer.getAnswerDetail());
                    questionVo.setAnswerScore(answer.getAnswerScore());
                }
                List<SurveySendAnswerEntity> surveySendAnswerEntities = answerMap.get(questionVo.getId());
                if (surveySendAnswerEntities != null){
                    List<Integer> answerOrders = surveySendAnswerEntities.stream().map(SurveySendAnswerEntity::getAnswerOrder).collect(Collectors.toList());
                    questionVo.setAnswerOrders(answerOrders);
                }

                if(Arrays.asList(surveyS).contains(questionVo)){
                    questionVo.setQuestionType(TYPE_TEXT);
                }
            });
        }
        //无分值量表不显示分数
        List<Long> integers = Arrays.asList(16L, 17L, 19L,35l);
        if (integers.contains(detail.getId())) {
            detail.setShowScore(false);
        } else {
            detail.setShowScore(true);
        }
        //
        return Result.success(detail);
    }

    @Override
    public Result answer(SurveyAnswerParam param) {

        Long writingStartTime = param.getWritingStartTime();
        if (writingStartTime == null) {
            return Result.failed(PatientErrorCodeEnum.SURVEY_PARAM_ERROR, "随访量表填写开始时间不能为空");
        }
        List<SurveyAnswerItemParam> items = param.getItems();
        if (CollectionUtils.isEmpty(items)) {
            return Result.failed(PatientErrorCodeEnum.SURVEY_PARAM_ERROR, "随访量表问题回答项不能为空");
        }
        Long surveySendId = param.getSurveySendId();
        SurveySendEntity surveySend = surveySendDao.selectById(surveySendId);

        if (surveySend == null) {
            return Result.failed(PatientErrorCodeEnum.SURVEY_PARAM_ERROR, "随访量表推送记录不存在");
        }

        Integer status = surveySend.getStatus();
        if (status >= SurveySendEntity.STATUS_ANSWERED) {
            return Result.failed(PatientErrorCodeEnum.SURVEY_PARAM_ERROR, "该量表已提交，请不要重复操作");
        }

        //获取问题列表
        Long surveyId = surveySend.getSurveyId();
        List<SurveyQuestionEntity> questions = getSurveyQuestionBySurveyId(surveyId);
        if (CollectionUtils.isEmpty(questions)) {
            return Result.failed(PatientErrorCodeEnum.SURVEY_PARAM_ERROR, "随访量表问题列表为空");
        }
        Map<Long, SurveyQuestionEntity> questionMap = questions.stream()
                .collect(Collectors.toMap(SurveyQuestionEntity::getId, Function.identity()));

        //构造回答项map，key为questionId，并校验问题存在
        Map<Long, SurveyAnswerItemParam> answerMap = new HashMap<>();
        for (SurveyAnswerItemParam item : items) {
            item.setAnswerScore(item.getAnswerScore() != null ? item.getAnswerScore() : 0);
            SurveyQuestionEntity question = questionMap.get(item.getQuestionId());
            if (question == null) {
                return Result.failed(PatientErrorCodeEnum.SURVEY_PARAM_ERROR, "随访量表问题不存在");
            }
            if (SurveyQuestionEntity.TYPE_AUTO_SCORE.equals(question.getQuestionType())||
                    SurveyQuestionEntity.TYPE_STANDARD_SEVEN.equals(question.getQuestionType())) {
                if (question.getAutoScoreStart() < 1 || question.getAutoScoreEnd() > questions.size()) {
                    return Result.failed(PatientErrorCodeEnum.SURVEY_PARAM_ERROR, "随访量表自动计算得分位置配置错误：questionId=" + item.getQuestionId()
                            + ", autoScoreStart=" + question.getAutoScoreStart()
                            + ", autoScoreEnd=" + question.getAutoScoreEnd());
                }
            }
            answerMap.put(question.getId(), item);
        }

        int totalScore = 0;
        int questionType = 0;
        SurveyEntity survey = surveyDao.selectById(surveyId);
        for (SurveyAnswerItemParam item : items) {
            int answerScore = item.getAnswerScore();
            SurveyQuestionEntity question = questionMap.get(item.getQuestionId());
            if (SurveyQuestionEntity.TYPE_AUTO_SCORE.equals(question.getQuestionType())) {
                //自动计算得分
                item.setAnswerScore(autoScore(question, questions, answerMap));
            } else {
                //累加总分
                totalScore += answerScore;
            }
            if (Arrays.asList(surveyS).contains(question.getQuestionType())) {
                questionType = question.getQuestionType();
            }
            if (SurveyQuestionEntity.TYPE_RESULT_EXPLAIN.equals(question.getQuestionType())) {
                item.setAnswerDetail(survey.getResultExplain());
            }
            //含有标准分的话总分*1.25 取整
            if (SurveyQuestionEntity.TYPE_STANDARD.equals(question.getQuestionType())) {
                totalScore = (int) Math.floor(totalScore * 1.25);
                item.setAnswerScore(totalScore);
                item.setAnswerDetail(totalScore+"");
            }
            //设置选项分值
            if (SurveyQuestionEntity.TYPE_STANDARD_SEVEN .equals(question.getQuestionType()) ) {
                //获取单选问题个数
                int size = questions.stream().filter(e -> SurveyQuestionEntity.TYPE_SINGLE_CHOICE.equals(e.getQuestionType())).collect(Collectors.toList()).size();
                totalScore = (int) Math.floor(totalScore * 25 / size);
                item.setAnswerScore(totalScore);
                item.setAnswerDetail(totalScore+"");
            }

            //保存回答记录
            SurveySendAnswerEntity answer = SurveySendAnswerEntity.builder()
                    .surveySendId(surveySend.getId()).surveyId(surveyId)
                    .surveyQuestionId(item.getQuestionId())
                    .answerOrder(item.getAnswerOrder())
                    .answerDetail(item.getAnswerDetail())
                    .answerScore(item.getAnswerScore())
                    .build();
            surveySendAnswerDao.insert(answer);
        }

        Date sendAt = surveySend.getSendAt();
        //更新状态
        surveySend.setWritingStart(new Date(writingStartTime));
        surveySend.setStatus(YesNoEnum.isYes(surveySend.getSurveySource()) ? SurveySendEntity.STATUS_FINISH : SurveySendEntity.STATUS_ANSWERED);
        surveySend.setWritingAt(new Date());
        surveySend.setSurveyScore(totalScore);
        surveySend.setSendAt(null);
        surveySendDao.updateById(surveySend);
        //累加提交总数
        surveySendReportDao.updateSubmitCount(surveySend.getSurveyId(), 1);
        DoctorAssistantMqMsg workOrderMqMsg = DoctorAssistantMqMsg.builder().eventId(EventIdConstant.SCALE_TO_COMPLETED)
                .doctorId(surveySend.getDoctorId())
                .patientId(surveySend.getPatientId())
                .businessId("&" + surveySendId).build();
        mqMessageHandler.sendDelyMsg(daWorkOrderTopic, "tagId_work_order_expire",
                0, workOrderMqMsg);
        log.info("处方患者24h已经提交随访量表，处理工单作废{}", workOrderMqMsg);


        //调用 im 服务发送消息
        CustomMessagePatientDoctorDTO customMessageDTO = new CustomMessagePatientDoctorDTO();
        customMessageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        customMessageDTO.setFrom(surveySend.getUcPatientId().toString());

        customMessageDTO.setDoctorId(surveySend.getUcDoctorId());
        customMessageDTO.setPatientId(surveySend.getUcPatientId());
        customMessageDTO.setMsgType(MsgTypeEnum.PATIENT_FILL_SURVEY.getBusinessType());
        customMessageDTO.setFromType(UserTypeEnum.PATIENT);

        //复诊提醒中的随访问卷，发送23007
        if (param.getType() != null && param.getType() == 2) {
            customMessageDTO.setMsgType(MsgTypeEnum.RE_CONSULT_REMIND_TO_DOCTOR.getBusinessType());
        }

        //参数拼接
        SurveyResultMessage messageVO = SurveyResultMessage.builder()
                .formSendId(surveySend.getId())
                .formRecordId(surveySend.getSurveyId())
                .formSendTime(sendAt.getTime()).formSubmitTime(surveySend.getWritingAt().getTime())
                .formTitle(surveySend.getSurveyName())
                .formUrl(surveySendAnsweredUrl(surveySendId, surveySend.getSurveyId(), surveySend.getSurveyUrl()))
                .formResult(formResult(totalScore, surveySend.getSendMethod()))
                .build();
        // 没有分数 的量表 不展示 分数
        if (messageVO.getFormRecordId() == 19 || messageVO.getFormRecordId() == 35) {
            messageVO.setFormResult("见随访详情");
        }
        String jsonString = JSONObject.toJSONString(messageVO);
        Map<String, Object> map = JSONObject.parseObject(jsonString, Map.class);
        Map<String, Object> settingBodyMap = buildSettingBodyMap();
        map.putAll(settingBodyMap);
        customMessageDTO.setData(map);
        customMessageDTO.setExtension(buildSettingExtMap());
        log.info("im发送随访消息 customMessageDTO：{}", customMessageDTO);
        CommonResponse<MsgVO> msgVOCommonResponse = imServiceApi.sendCustomMessageAndExtWithPatientDoctor(customMessageDTO);
        log.info("im发送消息result code：{}, msg:{}", msgVOCommonResponse.getCode(), msgVOCommonResponse.getMsg());

        //记录日志
        try {
            healthLogHandler.pushSurveyPlanSendLog(surveySend);
        } catch (Exception e) {
            log.info("随访量表记录推送日志错误,{}", surveySend, e);
        }

        // 处理更新随访子表
        try {
            handleRelatedFollowupInfo(surveySend);
        } catch (Exception e) {
            log.error("处理更新随访子表异常, surveySendId={}", surveySend.getId());
        }

        return Result.success();
    }

    /**
     * 为了客户端展示
     */
    private Map<String, Object> buildSettingBodyMap() {
        return ImMsgUtil.loadMultipleSettings(
                Pair.of(ImMsgConstant.BODY_VISIBLE_SETTING, imMsgSettingConfig.getUserAnswerSurveyVisibleSetting()),
                Pair.of(ImMsgConstant.BODY_RED_DOT_REMINDER_SETTING, imMsgSettingConfig.getUserAnswerSurveyRedDotReminderSetting())
        );
    }

    /**
     * 构建额外配置（为了入库）
     */
    private Map<String, Object> buildSettingExtMap() {
        Map<String, Object> extMap = new HashMap<>();
        extMap.put(ImMsgConstant.EXT_VISIBLE_SETTING, imMsgSettingConfig.getUserAnswerSurveyVisibleSetting());
        extMap.put(ImMsgConstant.EXT_RED_DOT_REMINDER_SETTING, imMsgSettingConfig.getUserAnswerSurveyRedDotReminderSetting());
        return extMap;
    }

    @Override
    public List<SurveySendEntity> querySurveyListByPatientIdAndScaleId(Long patientId, Integer userType, Long scaleId, Integer beforeDay, Integer status) {
        if (Objects.isNull(patientId) || Objects.isNull(scaleId) || Objects.isNull(userType) || Objects.isNull(beforeDay)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<SurveySendEntity> queryWrapper = Wrappers.<SurveySendEntity>lambdaQuery()
                .eq(Objects.nonNull(status), SurveySendEntity::getStatus, status)
                .eq(SurveySendEntity::getPatientId, patientId)
                .eq(SurveySendEntity::getSurveyId, scaleId)
                .between(SurveySendEntity::getCreatedAt, DateUtil.offsetDay(new Date(), -beforeDay), new Date())
                .orderByDesc(SurveySendEntity::getCreatedAt);

        return surveySendDao.selectList(queryWrapper);
    }

    private void handleRelatedFollowupInfo(SurveySendEntity surveySend) {
        // 量表来源 null:默认 0：随访计划(医助关联随访计划，与医生端没关系) 1：导诊咨询 2：临观随访  3：医生随访 4：平台随访
        if (surveySend.getSurveySource() > 1 && surveySend.getSurveySource() < 5 && surveySend.getAdPlanId() > 0) {
            log.info("开始处理量表关联随访, surveySendId={}, surveySource={}, fuPlanRelationId={}", surveySend.getId(), surveySend.getSurveySource(), surveySend.getAdPlanId());

            Long surveyId = surveySend.getSurveyId();
            // 查询转换后的scaleCenterId
            if (apolloConfig.getUserHealthScaleCenterSetting()) {
                // 新量表，需要转换ID
                ScaleSimpleVO scaleSimpleVO = scaleCenterBaseService.queryScaleSimpleByScaleTypeAndScaleId(ScaleCenterTypeEnum.OLD_SURVEY.getValue(), surveyId);
                if (ObjectUtil.isNull(scaleSimpleVO)) {
                    log.error("查询量表失败, surveyId={}", surveyId);
                    return;
                }
                surveyId = scaleSimpleVO.getScaleCenterId();
            }
            FollowupContentInfo contentInfo = new FollowupContentInfo()
                    .setBusinessType(3)
                    .setBusinessName("随访量表")
                    .setExtra(surveySend.getSurveyName())
                    .setBusinessId(surveyId)
                    // 根据url获取回答后的url
                    .setResult(SurveyUtils.surveySendAnsweredUrl(surveySend.getId(), surveySend.getSurveyId(), surveySend.getSurveyUrl()))
                    .setBusinessUrl(surveySend.getSurveyUrl())
                    .setCommitFlag(YesNoEnum.YES.getValue())
                    .setCommitTime(new Date())
                    .setCommitAccountType(UserUtil.getRole())
                    .setCommitUserId(UserUtil.getUserId())
                    .setSubBusinessType(ScaleCenterTypeEnum.OLD_SURVEY.getValue());
            UpdateFollowupResultDTO dto = new UpdateFollowupResultDTO()
                    .setFollowupType(getFollowupTypeBySurveySource(surveySend.getSurveySource()))
                    .setFuPlanRelationId(surveySend.getAdPlanId()).setFollowupContentInfo(contentInfo);
            CommonResponse<Void> response = followupServiceApi.updateAllFollowUpResult(dto);
            log.info("处理量表关联随访结果, surveySendId={}, result={}", surveySend.getId(), response);
            return;
        }
        log.info("没有关联到随访, 不需要处理关联随访关系, surveySendId={}, surveySource={}, fuPlanRelationId={}", surveySend.getId(), surveySend.getSurveySource(), surveySend.getAdPlanId());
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

    private static String formResult(int totalScore, Integer sendMethod) {
        if (SurveySendEntity.SEND_METHOD_MANUAL.equals(sendMethod)) {
            return totalScore + "分";
        } else {
            return "见随访详情";
        }
    }

    private List<SurveyQuestionEntity> getSurveyQuestionBySurveyId(Long surveyId) {
        QueryWrapper<SurveyQuestionEntity> questionQueryWrapper = Wrappers.query();
        questionQueryWrapper.eq("survey_id", surveyId);
        return surveyQuestionDao.selectList(questionQueryWrapper);
    }


    private static Integer autoScore(SurveyQuestionEntity autoScoreQuestion,
                                     List<SurveyQuestionEntity> questions, Map<Long, SurveyAnswerItemParam> answerMap) {
        int score = 0;
        for (int questionIndex = autoScoreQuestion.getAutoScoreStart() - 1;
             questionIndex <= autoScoreQuestion.getAutoScoreEnd() - 1;
             questionIndex++) {
            SurveyQuestionEntity question = questions.get(questionIndex);
            // 只累加不是自动计算得分的题目
            if (!SurveyQuestionEntity.TYPE_AUTO_SCORE.equals(question.getQuestionType())) {
                SurveyAnswerItemParam answer = answerMap.get(question.getId());
                score += answer.getAnswerScore();
            }
        }
        return score;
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


}
