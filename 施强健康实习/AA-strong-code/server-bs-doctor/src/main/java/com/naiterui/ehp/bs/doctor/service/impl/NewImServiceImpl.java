package com.naiterui.ehp.bs.doctor.service.impl;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.strong.form.model.response.form.FormResponse;
import cn.strong.form.model.response.formFill.FormFillResponse;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.constant.EventIdConstant;
import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.dto.FileDTO;
import com.drstrong.health.common.dto.survey.BatchSurveySendDTO;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.ActivityScaleRecordRemindMqMsg;
import com.drstrong.health.common.mq.DoctorAssistantMqMsg;
import com.drstrong.health.common.mq.ThirdPartyScaleReminderMqMsg;
import com.drstrong.health.common.request.custom.CustomFormFillThirdPartyRequest;
import com.drstrong.health.common.response.custom.CustomFormFillThirdPartyResponse;
import com.drstrong.health.common.utils.FileUtil;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.common.vo.scale.SendSurveyVO;
import com.drstrong.health.common.vo.scale.SurveySendParamVO;
import com.drstrong.health.followup.model.request.BindFollowUpAssociationRequest;
import com.drstrong.health.followup.remote.api.FollowupServiceApi;
import com.drstrong.health.followup.remote.domain.vo.FollowUpPlanVO;
import com.drstrong.health.common.followup.FollowupContentInfo;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.AssistantDTO;
import com.drstrong.health.imapi.domain.dto.CustomMessageDTO;
import com.drstrong.health.imapi.domain.vo.AssistantFailVO;
import com.drstrong.health.user.api.DhDoctorHelperFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.BusinessUserIdDTO;
import com.drstrong.health.user.dto.request.ActivityProjectScaleRecordPushRequest;
import com.drstrong.health.user.dto.request.activity.ActivityRecordPageRequest;
import com.drstrong.health.user.dto.request.scale.ScaleCenterResultPageRequest;
import com.drstrong.health.user.dto.response.activity.ActivityRecordResponse;
import com.drstrong.health.user.enums.ActivityScaleStatusEnum;
import com.drstrong.health.user.enums.ScaleCenterTypeEnum;
import com.drstrong.health.user.enums.ScaleStatusEnum;
import com.drstrong.health.user.vo.DoctorHelperInfoVO;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import com.drstrong.health.user.vo.UcUserIdVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.scale.ScaleCenterResultVO;
import com.drstrong.health.user.vo.scale.ScaleCenterSendRecordVO;
import com.drstrong.health.user.vo.scale.ScaleCenterSendVO;
import com.drstrong.health.user.vo.scale.ScaleSimpleVO;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.bo.doctor.AuthorizeAssistentBO;
import com.naiterui.ehp.bp.bo.im.group.GroupMembers;
import com.naiterui.ehp.bp.bo.patient.MsgPublishParamBO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomBO;
import com.naiterui.ehp.bp.constants.DoctorPatientRelation;
import com.naiterui.ehp.bp.domain.*;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.utils.biz.ScheduleUtils;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bs.doctor.bo.PatientMsgSendParamBO;
import com.naiterui.ehp.bs.doctor.config.CustomFormConfig;
import com.naiterui.ehp.bs.doctor.dao.*;
import com.naiterui.ehp.bs.doctor.dao.survey.ISurveySendReportDao;
import com.naiterui.ehp.bs.doctor.domain.*;
import com.naiterui.ehp.bs.doctor.dto.PictureSurveySendDTO;
import com.naiterui.ehp.bs.doctor.dto.SurveyAdminSendDTO;
import com.naiterui.ehp.bs.doctor.dto.SurveyListDTO;
import com.naiterui.ehp.bs.doctor.enums.SurveySendStateEnum;
import com.naiterui.ehp.bs.doctor.enums.SurveyStateEnum;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.fegin.AssistantFeginApClient;
import com.naiterui.ehp.bs.doctor.fegin.AssistantFeginClient;
import com.naiterui.ehp.bs.doctor.fegin.FileFeignClient;
import com.naiterui.ehp.bs.doctor.fegin.ICmsFeignClient;
import com.naiterui.ehp.bs.doctor.fegin.PatientFeignClient;
import com.naiterui.ehp.bs.doctor.fegin.plus.ActivityProjectScaleRecordFeignPlus;
import com.naiterui.ehp.bs.doctor.fegin.plus.CustomFormFeignPlus;
import com.naiterui.ehp.bs.doctor.fegin.plus.UserFeignPlus;
import com.naiterui.ehp.bs.doctor.handler.MqMessageHandler;
import com.naiterui.ehp.bs.doctor.mapper.DoctorMapper;
import com.naiterui.ehp.bs.doctor.mapper.PatientMapper;
import com.naiterui.ehp.bs.doctor.mapper.SurveySendMapper;
import com.naiterui.ehp.bs.doctor.mongo.GroupMemberDao;
import com.naiterui.ehp.bs.doctor.remote.pro.*;
import com.naiterui.ehp.bs.doctor.service.*;
import com.naiterui.ehp.bs.doctor.service.survey.ISurveySendAnswerService;
import com.naiterui.ehp.bs.doctor.utils.*;
import com.naiterui.ehp.bs.doctor.vo.survey.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.math.BigInteger;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * v2.18版本im改造接口
 */
@Service
@Slf4j
public class NewImServiceImpl implements INewImService {

    private static final Logger LOGGER = LoggerFactory.getLogger(NewImServiceImpl.class);

    private static final String HTTP = "http";
    // 按照file服务的命名规则
    private static final String FACE_IMG = "chat/user/face/%s/%s";

    @Autowired
    private IPatientDao patientDao;

    @Autowired
    private PatientMapper patientMapper;

    @Autowired
    private IPatientService patientService;

    @Autowired
    private IDrSpecPatientDao drSpecPatientDao;
    @Autowired
    private IPatientPersonDoctorDao patientPersonDoctorDao;

    @Autowired
    private IDrPatientGroupDetailDao patientGroupDetailDao;

    @Autowired
    private IDrPatientRemarkService drPatientRemarkNameService;

    @Autowired
    private IPatientpersonalDoctorLogDao patientPersonDoctorLogDao;

    @Autowired
    private ImServiceApi imFeignClient;

    @Autowired
    private FollowupServiceApi followupServiceApi;

    @Autowired
    private IPlanDao planDao;

    @Autowired
    private IDoctorDao doctorDao;

    @Autowired
    private DoctorMapper doctorMapper;

    @Autowired
    private IPlanTimeDao planTimeDao;

    @Autowired
    private IPlanSendDao planSendDao;
    @Autowired
    private ISurveySendDao surveySendDao;
    @Autowired
    private ISurveyDao surveyDao;

    @Autowired
    private IBsUserInfoDao bsUserInfoDao;

    @Autowired
    private ISurveySendReportDao surveySendReportDao;

    @Autowired
    private MqMessageHandler mqMessageHandler;

    @Autowired
    private IDoctorService doctorService;


    @Autowired
    private AssistantFeginApClient assistantFeginApClient;

    @Autowired
    private GroupMemberDao groupMemberDao;


    @Resource
    private UcUserFacade ucUserFacade;


    @Autowired
    private PatientFeignClient patientFeignClient;

    @Resource
    private SurveySendMapper surveySendMapper;

    @Autowired
    private ILogService logService;

    @Autowired
    private ISurveySendAnswerService surveySendAnswerService;

    @Autowired
    private ISurveySendService surveySendService;

    @Autowired
    private AssistantFeginClient assistantFeginClient;

    @Autowired
    private ICmsFeignClient cmsFeignClient;

    @Autowired
    private DhDoctorHelperFacade doctorHelperFacade;

    @Resource
    FileFeignClient fileFeignClient;

    @Resource
    private ActivityProjectScaleRecordFeignPlus activityProjectScaleRecordFeignPlus;

    @Resource
    private CustomFormFeignPlus customFormFeignPlus;

    @Resource
    private CustomFormConfig customFormConfig;

    @Autowired
    private ImGroupApiPlus imGroupApiPlus;

    @Resource
    private UserFeignPlus userFeignPlus;

    @Resource
    private PatientProfileUtil patientProfileUtil;

    @Resource
    private ThirdPartyFeignPlus thirdPartyFeignPlus;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Value("${bs.doctor.rocketmq.topic.doctor-assisant-work-order-topic}")
    private String daWorkOrderTopic;

    @Value("${survey.picture.id}")
    private Long pictureSurveyId;

    @Value("${file.domain:https://file.drstrong.cn}")
    private String fileDomain;

    @Value("${user.activity.scale.record.remind.topic:topId_activity_scale_record_remind}")
    private String activityScaleRecordRemindTopic;

    @Value("${activity.scale.record.remind.second:3600}")
    private Integer activityScaleRecordRemindSecond;

    @Value("${user.activity.third.party.scale.reminder.topic:topic_third_party_not_filled_remind}")
    private String thirdPartyScaleReminderTopic;

    /**
     * <pre>
     * 删除医患关系
     * </pre>
     *
     * @param doctorId  医生ID
     * @param patientId 患者ID
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public CommonResponse<String> deletePatientRelation(Long doctorId, Long patientId) throws BusinessException {

        Patient patient = patientMapper.selectById(patientId);
//        Patient patient = patientDao.get(patientId);
        if (patient == null) {
            throw new BusinessException(ExceptionCodes.PATIENT_RECORD_NOT_EXSIT);
        }

        Doctor doctor = doctorMapper.selectById(doctorId);
//        Doctor doctor = doctorDao.get(doctorId);
        if (Objects.isNull(doctor)) {
            throw new BusinessException(ExceptionCodes.DOCTOR_NOT_EXIST);
        }

        //获取用户中心id
        Long ucPatientId = patient.getUcUserId();
        Long ucDoctorId = doctor.getUcUserId();
        if (Objects.isNull(ucPatientId) || Objects.isNull(ucDoctorId)) {
            throw new BusinessException(ExceptionCodes.DOCTOR_PATIENT_NOT_EXIST);
        }
        String consultKey = RedisKeyGenerator.genConsultKey(ucDoctorId, ucPatientId);
        if (RedisUtil.keyOps().existsKey(consultKey)) {
            throw new BusinessException(ExceptionCodes.CANNOT_DEL_PATIENT_IN_CONSULT);
        }

        // 清空患者上级
        if (doctorId.equals(patient.getRecomDoctor())) {
            patient.setRecomDoctor(null);
            patientMapper.updateById(patient);
//            patientDao.update(patient);
        }

        PatientPersonDoctor patientPersonDoctor = this.getPatientPersonDoctor(doctorId, patientId);
        if (patientPersonDoctor.getRelationFlag() == PatientPersonDoctor.RELATION_FLAG_DELETE) {
            LOGGER.warn("患者已经删除不需要再次删除 doctorId:{} patientId:{}", doctorId, patientId);
            throw new BusinessException(ExceptionCodes.REPEAT_DELETE, "患者已经删除，不需要重复删除");

        }
        // 删除医患关系
        patientPersonDoctor.setRelationFlag(PatientPersonDoctor.RELATION_FLAG_DELETE);
        patientPersonDoctor.setOperateDate(new Date());
        patientPersonDoctorDao.update(patientPersonDoctor);
        //保存医患关系记录
        this.savePatientPersonDoctorLog(doctorId, patientId, 1);
        // 删除特别关心
        DrSpecPatient specPatient = drSpecPatientDao.getSpecPatient(doctorId, patientId);
        if (specPatient != null) {
            drSpecPatientDao.deleteSpecPatient(specPatient);
        }

        String doctorPatientRelationRedisKey = DoctorPatientRelation.getRedisKey(doctorId, patientId);
        RedisUtil.valueOps().set(doctorPatientRelationRedisKey, PatientPersonDoctor.RELATION_FLAG_DELETE);

        //调用远程删除患者的id   当ucId存在时处理  不存在（为0）时不用处理
        String groupId = null;
        if (ucPatientId != 0 && ucDoctorId != 0) {
            CommonResponse<String> response = imFeignClient.getGroupIdByOwnerAndPatientId(ucDoctorId, ucPatientId);
            if (response.isSuccess()) {
                groupId = response.getData();
                CommonResponse<Void> imResponse = imFeignClient.blockUserSendMsgToGroup(ucPatientId, groupId);
                if (!imResponse.isSuccess()) {
                    throw new BusinessException(ExceptionCodes.REMOTE_CALL_FAIL, "删除医患关系失败，请稍后再试");
                }
            }
        }
        return CommonResponse.success(groupId);
    }

    /**
     * 批量恢复患者
     *
     * @param doctorId
     * @param patientIds
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updatePatientRecover(Long doctorId, List<Long> patientIds) throws BusinessException {
        int result = patientPersonDoctorDao.updateRelationFlag(doctorId, patientIds);

        if (patientIds.size() != result) {
            LOGGER.warn("医患关系和执行数量不相等，需要执行的数量:{} 最终执行数量:{}", patientIds.size(), result);
        }
        patientIds.forEach(patientId -> {
            //保存医患关系记录
            this.savePatientPersonDoctorLog(doctorId, patientId, 2);

            /**
             * 远程调用im接口成功后才进行以下redis操作
             */
            /*String redisKey = DoctorPatientRelation.getRedisKey(doctorId, patientId);
            RedisUtil.keyOps().delete(redisKey);*/
        });

        patientIds.forEach(patientId -> {
            String redisKey = DoctorPatientRelation.getRedisKey(doctorId, patientId);
            RedisUtil.keyOps().delete(redisKey);
        });

    }

    /**
     * 随访计划
     *
     * @param param
     */
    @Override
    public void saveUsePlan(UsePlanParamVO param) throws BusinessException {
        Plan plan = planDao.get(param.getPlanId());
        List<Plan> planByParentId = planDao.getPlanByParentId(plan.getId());
        final List<Long> surveyIdList = planByParentId.stream().map(Plan::getSurveyId).collect(Collectors.toList());
        List<Survey> surveyList = surveyDao.getSurveyByIdList(surveyIdList);

        List<PlanTime> planTimes = planTimeDao.getByPlanId(param.getPlanId());
        List<String> planDetail = new ArrayList<>();
        Optional.ofNullable(planTimes).ifPresent(times -> times.forEach(t -> {
            planDetail.add("第" + t.getDay() + "天");
        }));
        //新增群聊id
        Long consultId = param.getConsultId();

        // 获取用户中心的ID
        Result<UcUserIdVO> ucUserIdVOResult = ucUserFacade.businessId2ucId(new BusinessUserIdDTO(param.getPatientId(), param.getDoctorId()));

        Long ucDoctorId = Optional.ofNullable(ucUserIdVOResult).map(Result::getData).map(UcUserIdVO::getUcDoctorId).orElse(GlobalConstant.ADMIN);
        Long ucPatientId = Optional.ofNullable(ucUserIdVOResult).map(Result::getData).map(UcUserIdVO::getUcPatientId).orElse(GlobalConstant.ADMIN);

        //保存计划发送记录
        PlanSend planSend = PlanSend.builder()
                .planId(param.getPlanId())
                .createdAt(new Date())
                .doctorId(param.getDoctorId())
                .ucDoctorId(ucDoctorId)
                .patientId(param.getPatientId())
                .ucPatientId(ucPatientId)
                .type(PlanSend.PLAN_SEND_TYPE_PLAN)
                //设置IM会话ID
                .sessionId(consultId)
                .build();
        Long planSendId = planSendDao.save(planSend);
        //生成计划所需要的随访推送记录
        if (!CollectionUtils.isEmpty(planTimes)) {
            int planNumber = 0;
            Doctor doctor = getDoctor(param.getDoctorId());
            for (PlanTime planTime : planTimes) {
                planNumber++;
                for (Survey survey : surveyList) {
                    //录入发送记录
                    SurveySend surveySend = SurveySend.builder()
                            .surveyId(survey.getId()).surveyUrl(survey.getUrl())
                            .doctorId(param.getDoctorId()).patientId(param.getPatientId())
                            .ucDoctorId(ucDoctorId).ucPatientId(ucPatientId)
                            .planSendId(planSendId).sessionId(consultId)
                            .planId(plan.getId()).planDay(planTime.getDay()).planNumber(planNumber)
                            .status(SurveySend.STATUS_INIT)
                            .ucAssistantId(0L)
                            .build();
                    surveySend.fillSurveySendNewField(survey, doctor.getName());
                    surveySendDao.save(surveySend);
                }
            }
        }
        saveCloseSessionSurveySend(consultId);
    }

    /**
     * 随访问卷
     *
     * @param param
     */
    @Override
    public void saveUseSurvey(UseSurveyParamVO param) throws BusinessException {


        // 获取用户中心的ID
        Result<UcUserIdVO> ucUserIdVOResult = ucUserFacade.businessId2ucId(new BusinessUserIdDTO(param.getPatientId(), param.getDoctorId()));

        Long ucDoctorId = Optional.ofNullable(ucUserIdVOResult).map(Result::getData).map(UcUserIdVO::getUcDoctorId).orElse(GlobalConstant.ADMIN);


        MedicationRecomBO recom = null;
        Survey survey = surveyDao.get(param.getSurveyId());
        //获取发送人姓名
        String sendPerson = getSendPerson(param.getDoctorId(), param.getBusinessId(), param.getAssistantId());

        PlanSend planSend = PlanSend.builder()
                .surveyId(param.getSurveyId())
                .doctorId(param.getDoctorId()).patientId(param.getPatientId())
                .createdAt(new Date()).build();
        if (Survey.TYPE_NEW.equals(survey.getType())) {
            planSend.setType(PlanSend.PLAN_SEND_TYPE_SURVEY_NEW);
        } else {
            planSend.setType(PlanSend.PLAN_SEND_TYPE_SURVEY);
        }
        Long planSendId = planSendDao.save(planSend);
        //群聊Id
        Long groupId = param.getGroupId();

        boolean isManualSendSurvey = Survey.SEND_METHOD_MANUAL.equals(survey.getSendMethod());
        Date sendTime = new Date(param.getSendTime());
        // 录入发送记录
        SurveySend surveySend = SurveySend.builder()
                .sendAt(sendTime)
                .surveyId(param.getSurveyId())
                .doctorId(param.getDoctorId())
                .patientId(param.getPatientId())
                .businessId(param.getBusinessId())
                .status(SurveySend.STATUS_INIT)
                .planSendId(planSendId)
                .surveyUrl(survey.getUrl())
                .build();
        surveySend.fillSurveySendNewField(survey, sendPerson);
        if (!isManualSendSurvey && recom != null) {
            surveySend.setSessionId(recom.getSessionId());
            surveySend.setRecomId(recom.getId());
        }
        Long surveySendId = surveySendDao.save(surveySend);

        // 如果发送时间在当前时间之后的1分钟内，则不走定时，直接发送。
        LocalDateTime localDateTime = LocalDateTime.now();
        LocalDateTime result = localDateTime.plusMinutes(1);
        Date nowSendEndTime = Date.from(result.atZone(ZoneId.systemDefault()).toInstant());

    }

    @Override
    @Transactional
    public void guide(Long surveySendId, String guidance, Long groupId) throws BusinessException {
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

        // 获取用户中心的ID
        Result<UcUserIdVO> ucUserIdVOResult = ucUserFacade.businessId2ucId(new BusinessUserIdDTO(surveySend.getPatientId(), surveySend.getDoctorId()));

        Long ucDoctorId = Optional.ofNullable(ucUserIdVOResult).map(Result::getData).map(UcUserIdVO::getUcDoctorId).orElse(GlobalConstant.ADMIN);
        Long ucPatientId = Optional.ofNullable(ucUserIdVOResult).map(Result::getData).map(UcUserIdVO::getUcPatientId).orElse(GlobalConstant.ADMIN);

        //发送医嘱提醒至患者端
        MsgPublishParamBO message = MsgPublishParamBO.builder()
                .doctorId(ucDoctorId)
                .patientId(ucPatientId)
                .surveyRecordId(String.valueOf(surveySend.getSurveyId()))
                .content(ellipsisText(guidance))
                .msgType(PatientMsgSendParamBO.MsgType.SURVEY_GUIDE)
                .surveySendId(String.valueOf(surveySendId))
                .build();
        CustomMessageDTO customMessageDTO = new CustomMessageDTO();
        //发送人员
        customMessageDTO.setFrom(String.valueOf(ucDoctorId));
        customMessageDTO.setFromType(UserTypeEnum.DOCTOR);
        customMessageDTO.setTo(imFeignClient.getGroupIdByOwnerAndPatientId(ucDoctorId, ucPatientId).getData());
        //待发送数据
        Map map = JSON.parseObject(JSON.toJSONString(message), Map.class);
        customMessageDTO.setData(map);
        customMessageDTO.setChatType("chatgroups");
        customMessageDTO.setMsgType(MsgTypeEnum.DOCTOR_GUIDANCE.getBusinessType());
        imFeignClient.sendCustomMessageWithGroup(customMessageDTO);
    }


    private SurveySend getSurveySend(Long surveySendId) throws BusinessException {
        SurveySend surveySend = surveySendDao.get(surveySendId);
        if (surveySend == null) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "随访量表推送记录不存在");
        }
        return surveySend;
    }


    private static String ellipsisText(String guidance) {
        if (StringUtils.hasText(guidance) && guidance.length() > 32) {
            return new StringBuilder(guidance.substring(0, 28)).append("...").toString();
        }
        return guidance;
    }

    /**
     * 根据医生ID保存医患关系当前患者数量
     *
     * @param doctorId 医生ID
     */
    private void savePatientPersonDoctorLog(Long doctorId, Long patientId, Integer operateType) {
        LOGGER.info("根据医生ID保存医患关系当前患者数量 请求参数：doctorId = {}", doctorId);
        Assert.notNull(doctorId, "医生ID不能为null");
        Assert.notNull(patientId, "患者ID不能为null");
        Assert.notNull(operateType, "操作类型不能为null");
        PatientpersonalDoctorLog patientpersonalDoctorLog = new PatientpersonalDoctorLog();
        patientpersonalDoctorLog.setDoctorId(doctorId);
        patientpersonalDoctorLog.setPatientId(patientId);
        patientpersonalDoctorLog.setOperateType(operateType);
        patientpersonalDoctorLog.setOperateDate(new Date());
        patientpersonalDoctorLog.setChangedAt(new Date());
        patientpersonalDoctorLog.setCreatedAt(new Date());
        patientpersonalDoctorLog.setCreatedBy("system");
        patientpersonalDoctorLog.setChangedBy("system");
        patientPersonDoctorLogDao.save(patientpersonalDoctorLog);
    }


    public PatientPersonDoctor getPatientPersonDoctor(Long doctorId, Long patientId) throws BusinessException {
        PatientPersonDoctorPK personPK = new PatientPersonDoctorPK();
        personPK.setDoctorId(doctorId);
        personPK.setPatientId(patientId);
        PatientPersonDoctor patientPersonDoctor = patientPersonDoctorDao.get(personPK);
        if (patientPersonDoctor == null) {
            LOGGER.warn("医患关系不存在 doctorId:{} patientId:{}", doctorId, patientId);
            throw new BusinessException(ExceptionCodes.DOCTOR_PATIENT_HASHNO_RELATION);
        }
        return patientPersonDoctor;
    }

    private Doctor getDoctor(Long doctorId) throws BusinessException {
        Doctor doctor = doctorMapper.selectById(doctorId);
//        Doctor doctor = doctorDao.get(doctorId);
        if (doctor == null) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "医生不存在");
        }
        return doctor;
    }

    /**
     * 如果健康管家存在，则返回健康管家姓名，否则返回医生姓名
     */
    private String getSendPerson(Long doctorId, Long businessId, Long assistantId) throws BusinessException {
        if (businessId != null && businessId > 0) {
            BsUserInfo bsUserInfo = bsUserInfoDao.get(businessId);
            if (bsUserInfo == null) {
                throw new BusinessException(ExceptionCodes.PARAM_ERROR, "健康管家不存在");
            }
            return bsUserInfo.getUserName();
        }
        if (Objects.nonNull(assistantId) && assistantId > 0L) {
            SimpleUcUserVO simpleUcUserVO = ucUserFacade.getUcUserInfoById(assistantId).getData();
            if (Objects.isNull(simpleUcUserVO)) {
                throw new BusinessException(ExceptionCodes.PARAM_ERROR, "健管pc不存在");
            }
            String name = CharSequenceUtil.isNotBlank(simpleUcUserVO.getRealName()) ? simpleUcUserVO.getRealName() : simpleUcUserVO.getNickname();
            return CharSequenceUtil.isNotBlank(name) ? name : assistantId.toString();
        }
        Doctor doctor = getDoctor(doctorId);
        return doctor.getName();
    }

    @Override
    public void send(Long surveySendId, Integer surveyType, Integer sendPersonType, Long businessId, Long assistantId, Long doctorId, Integer followUpSurvey, Boolean ifNoDisturb) {
        send(surveySendId, surveyType, sendPersonType, businessId, assistantId, null, null, followUpSurvey, ifNoDisturb);
    }

    @Override
    public void send(Long surveySendId, Integer surveyType, Integer sendPersonType, Long businessId, Long assistantId, String groupId, Long doctorId, Integer followUpSurvey, Boolean ifNoDisturb) {
        if (YesNoEnum.NO.getValue().equals(surveyType)) {
            sendOldSurvey(surveySendId, sendPersonType, businessId, assistantId, groupId);
            return;
        }
        sendNewSurvey(surveySendId, sendPersonType, businessId, assistantId, groupId, doctorId, followUpSurvey, ifNoDisturb);

    }

    private void sendNewSurvey(Long surveySendId, Integer sendPersonType, Long businessId, Long assistantId, String groupId, Long doctorId, Integer followUpSurvey, Boolean ifNoDisturb) {
        ActivityRecordResponse activityRecordResponse = activityProjectScaleRecordFeignPlus.getRecordById(surveySendId);
        if (Objects.isNull(activityRecordResponse)) {
            log.error("随访量表推送记录不存在, surveySendId:{}", surveySendId);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "随访量表推送记录不存在");
        }
        patientFeignClient.publishMessage(MsgPublishParamBO.builder()
                        .doctorId((Objects.nonNull(doctorId)&&!Objects.equals(0L,doctorId))?doctorId:activityRecordResponse.getDoctorId())
                        .patientId(activityRecordResponse.getPatientId())
                        .surveyRecordId("custom@"+ activityRecordResponse.getScaleResultId())
                        .msgType(com.naiterui.ehp.bp.bo.im.PatientMsgSendParamBO.MsgType.SURVEY)
                        .businessId(businessId)
                        .ucAssistantId(assistantId)
                        .content(JSON.toJSONString(activityRecordResponse))
                        .groupId(groupId)
                        .sendPersonType(sendPersonType)
                        .followUpSurvey(followUpSurvey)
                        .ifNoDisturb(ifNoDisturb)
                        .build());

        //记录日志
        logService.pushScaleRecordLog(activityRecordResponse);
    }

    private void sendOldSurvey(Long surveySendId, Integer sendPersonType, Long businessId, Long assistantId, String groupId) {
        SurveySend surveySend = surveySendDao.get(surveySendId);
        log.info("发送随访量表:surveySendId:{},surveySend:{}", surveySendId, surveySend);
        // 维护survey_send状态
        surveySend.setStatus(SurveySend.STATUS_SENDED);
        surveySendDao.update(surveySend);
        // 累加发送总数
        surveySendReportDao.updateSendCount(surveySend.getSurveyId(), 1);

        patientFeignClient.publishMessage(MsgPublishParamBO.builder()
                .doctorId(surveySend.getDoctorId())
                .patientId(surveySend.getPatientId())
                .surveyRecordId(surveySendId + "")
                .msgType(com.naiterui.ehp.bp.bo.im.PatientMsgSendParamBO.MsgType.SURVEY)
                .businessId(businessId)
                .ucAssistantId(assistantId)
                .content(JSON.toJSONString(surveySend))
                .groupId(groupId)
                .sendPersonType(sendPersonType)
                .build());

        Long planId = surveySend.getPlanId();
        // 如果是计划类型的问卷推送，判断是否有下一次，有的话更新下一次推送的相关时间并建立定时
        if (planId != null) {
            SurveySend nextSend = getNextSurveySend(surveySend);
            if (nextSend != null) {
                nextSend.setRecomId(surveySend.getRecomId());
                updateSurveySendTime(nextSend, surveySend.getReferenceAt());
                // 增加定时任务处理
                addCustomerTask(nextSend.getId(), nextSend.getSendAt(), System.currentTimeMillis() + "");
            }
        }

        //记录日志
        try {
            SurveyCommonVO surveyCommonVO = this.surveyList(surveySend.getId());
            logService.pushSurveyPlanSendLog(surveySend, surveyCommonVO);
        } catch (Exception e) {
            log.info("随访量表记录推送日志错误,{}", surveySend, e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void newDoctorAuthorizeAssistent(Long doctorId, Boolean isAuthorize) throws BusinessException {
        AuthorizeAssistentBO authorizeAssistentBO = new AuthorizeAssistentBO();
        authorizeAssistentBO.setDoctorId(doctorId);
        authorizeAssistentBO.setIsAuthorize(isAuthorize);
        //缓存医生授权医助状态
        RedisUtil.valueOps().set(NameUtils.getDoctorAssistantKey(doctorId), String.valueOf(isAuthorize));
        //修改授权医助状态

        Boolean isAuthizedModify = doctorService.authorizeAssistent(authorizeAssistentBO);
        ;
        //要更改的状态和现在一样
        if (!isAuthizedModify) {
            return;
        }
        //当前医助为null,
        ResponseVO<GroupMembers> authorizeAssistantInfoWithoutStatus = assistantFeginClient.getAuthorizeAssistantInfoWithoutStatus(doctorId);
        log.info("查询医助参数：{}", JSON.toJSONString(authorizeAssistantInfoWithoutStatus));
        //如果没有医助，则不修改状态
        if (null == authorizeAssistantInfoWithoutStatus || CollUtil.isEmpty(authorizeAssistantInfoWithoutStatus.getData())) {
            return;
        }

        GroupMembers authorizeAssistantInfo = authorizeAssistantInfoWithoutStatus.getData().get(0);
        com.naiterui.ehp.bs.doctor.domain.GroupMembers groupMembers = new com.naiterui.ehp.bs.doctor.domain.GroupMembers();
        BeanUtils.copyProperties(authorizeAssistantInfo, groupMembers);


        //授权或不授权处理群组
        groupMemberDao.updateGroupMember(doctorId, groupMembers, isAuthorize, false);
        Doctor doctorRecordInfo = new Doctor();
        try {
            doctorRecordInfo = doctorMapper.selectById(doctorId);
//            doctorRecordInfo = doctorDao.get(doctorId);
        } catch (Exception e) {
            log.info("获取医生消息失败:{}", e);
        }
        //开启医助
        if (isAuthorize) {
            //处理im群聊
            AssistantDTO assistantDTO = new AssistantDTO();
            assistantDTO.setDoctorId(doctorRecordInfo.getUcUserId());
            assistantDTO.setAssistantId(authorizeAssistantInfo.getUcUserId());
            //获取头像
            //assistantDTO.setHeadUrl(String.format(qrCodeUrl, authorizeAssistantInfo.getMId()));
            assistantDTO.setIdentityType(authorizeAssistantInfo.getMType());
            assistantDTO.setUsername(authorizeAssistantInfo.getMName());
            log.info("开启医助开始调用im:参数{}", JSON.toJSONString(assistantDTO));
            CommonResponse<List<AssistantFailVO>> response = imFeignClient.addAssistantOn(assistantDTO);
            if (response != null && !response.isSuccess()) {
                throw new BusinessException(ExceptionCodes.ASSISTANT_ERROR, response.getMsg());
            }
        } else {
            log.info("医生用户中心id：{},医助用户中心id:{}", doctorRecordInfo.getUcUserId(), authorizeAssistantInfo.getUcUserId());
            imFeignClient.removeAssistantFromGroup(doctorRecordInfo.getUcUserId(), authorizeAssistantInfo.getUcUserId());
        }
    }

    @Override
    public void openAllDoctorAuthorizeAssistant(List<Long> doctorIds) {
        if (CollUtil.isEmpty(doctorIds)) {
            doctorIds = doctorMapper.getAllDoctorCloseAuthorizeAssistant();
        }
        if (CollUtil.isEmpty(doctorIds)) {
            log.info("不存在关闭授权医助的医生");
        }
        for (Long doctorId : doctorIds) {
            try {
                newDoctorAuthorizeAssistent(doctorId, Boolean.TRUE);
            } catch (Exception e) {
                log.warn("批量开启医助授权异常", e);
            }
        }
    }

    @Override
    public CustomFormFillThirdPartyResponse saveForThirdParty(CustomFormFillThirdPartyRequest request) {
        if (Objects.isNull(request) || Objects.isNull(request.getTemplateId())) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }

        //1.构造量表发送入参
        UseSurveyParamVO param = buildUserSurveyParamForThirdParty(request);

        //2.发放量表统一接口调用
        Long surveySendId = saveUseSurveyByUserCenter(param, null);

        //3.发放公众号消息提醒
        sendThirdPartyScaleReminderMq(request, surveySendId);

        //4.结果拼接返回
        return buildResponseForCustomFill(surveySendId);
    }

    private void sendThirdPartyScaleReminderMq(CustomFormFillThirdPartyRequest request, Long surveySendId) {
        if (Objects.isNull(surveySendId)) {
            return;
        }
        ThirdPartyScaleReminderMqMsg mqMsg = new ThirdPartyScaleReminderMqMsg();
        mqMsg.setId(surveySendId);
        mqMsg.setUcPatientId(request.getUcPatientId());
        mqMessageHandler.sendMsg(thirdPartyScaleReminderTopic, null, mqMsg);
    }

    private CustomFormFillThirdPartyResponse buildResponseForCustomFill(Long surveySendId) {
        ActivityRecordResponse recordById = activityProjectScaleRecordFeignPlus.getRecordById(surveySendId);
        CustomFormFillThirdPartyResponse customFormFillThirdPartyResponse = new CustomFormFillThirdPartyResponse();
        customFormFillThirdPartyResponse.setScaleRecordId(surveySendId);
        customFormFillThirdPartyResponse.setScaleResultId(recordById.getScaleResultId());
        return customFormFillThirdPartyResponse;
    }

    private UseSurveyParamVO buildUserSurveyParamForThirdParty(CustomFormFillThirdPartyRequest request) {
        UseSurveyParamVO useSurveyParamVO = new UseSurveyParamVO();
        //构建患者信息
        List<Patient> patients = patientService.getPatientByUcId(request.getUcPatientId());
        if (CollectionUtils.isEmpty(patients)) {
            throw new BusinessException(ExceptionCodes.PATIENT_RECORD_NOT_EXSIT);
        }
        Patient patient = patients.get(0);
        if (Objects.isNull(patient)){
            throw new BusinessException(ExceptionCodes.PATIENT_RECORD_NOT_EXSIT);
        }

        Doctor doctor = doctorService.getDoctorByUcId(request.getUcDoctorId());
        if (Objects.isNull(doctor)) {
            throw new BusinessException(ExceptionCodes.DOCTOR_NOT_EXIST);
        }

        String group = imGroupApiPlus.getGroup(request.getUcPatientId(), request.getUcDoctorId(), request.getGroupType());
        if (org.apache.commons.lang3.StringUtils.isBlank(group)){
            throw new BusinessException(ExceptionCodes.GROUP_NOT_EXIST);
        }

        useSurveyParamVO.setPatientId(patient.getId());
        useSurveyParamVO.setDoctorId(doctor.getId());
        useSurveyParamVO.setSendTime(request.getSendTime());
        useSurveyParamVO.setSendPersonId(0L);
        useSurveyParamVO.setSendPersonType(0);
        useSurveyParamVO.setSurveyType(YesNoEnum.YES.getValue());
        useSurveyParamVO.setGroupId(Long.valueOf(group));
        useSurveyParamVO.setUcUserId(request.getUcUserId());
        useSurveyParamVO.setUserType(request.getUserType());
        useSurveyParamVO.setFollowUpSurvey(YesNoEnum.YES.getValue());
        useSurveyParamVO.setSurveyId(Long.valueOf(request.getTemplateId()));
        useSurveyParamVO.setIfNoDisturb(Boolean.TRUE);
        useSurveyParamVO.fillUseSurveyParamVO();
        return useSurveyParamVO;
    }



    @Override
    public QuestionnaireResultVO getQuestionnaireResults(String businessId, Integer subBusinessType) {
        QuestionnaireResultVO questionnaireResultVO = new QuestionnaireResultVO();
        questionnaireResultVO.setBusinessId(businessId);
        questionnaireResultVO.setSubBusinessType(subBusinessType);
        // 处理健康新问卷(动态表单)
        handHealthQuest(businessId, subBusinessType, questionnaireResultVO);
        // 处理随访问卷(动态表单)
        handFollowQuest(businessId, subBusinessType, questionnaireResultVO);
        return questionnaireResultVO;
    }

    private void handFollowQuest(String businessId, Integer subBusinessType, QuestionnaireResultVO questionnaireResultVO) {
        // 1-随访问卷(动态表单)
        if (Objects.nonNull(subBusinessType) && 1 == subBusinessType) {
            // 查询随访表单
            List<FormFillResponse> formFillResponses = thirdPartyFeignPlus.queryFormFillList(Collections.singletonList(Long.valueOf(businessId)), null);
            // 填充表单内容
            handFormFillContent(questionnaireResultVO, formFillResponses);
        }
    }

    private void handHealthQuest(String businessId, Integer subBusinessType, QuestionnaireResultVO questionnaireResultVO) {
        // 3-健康新问卷(动态表单)
        if (Objects.nonNull(subBusinessType) && 3 == subBusinessType) {
            // 获取问卷结果id
            ActivityRecordResponse activityRecordResponse = userFeignPlus.getCureConsultByIds(Long.valueOf(businessId));
            // 查询健康表单
            Long scaleResultId = activityRecordResponse.getScaleResultId();
            List<FormFillResponse> formFillResponses = customFormFeignPlus.queryFormFillList(Collections.singletonList(scaleResultId), null);
            // 填充表单内容
            handFormFillContent(questionnaireResultVO, formFillResponses);
        }
    }

    private void handFormFillContent(QuestionnaireResultVO questionnaireResultVO, List<FormFillResponse> formFillResponses) {
        if (CollectionUtil.isEmpty(formFillResponses)) {
            return;
        }
        FormFillResponse formFillResponse = formFillResponses.get(0);
        if (Objects.nonNull(formFillResponse)) {
            questionnaireResultVO.setItemValue(formFillResponse.getFormJson());
            questionnaireResultVO.setItemFillValue(formFillResponse.getFillJson());
            questionnaireResultVO.setFormName(formFillResponse.getFormName());
        }
    }

    /**
     * 增加定时任务处理
     *
     * @param surveySendId 随访量表推送ID
     * @param sendTime     发送时间
     * @param unionId      自定义任务业务id
     */
    private static void addCustomerTask(Long surveySendId, Date sendTime, String unionId) {
        try {
            String scheduleHost = ConfigUtil.getString("schedule.host.url");
            String refreshTimeStr = DateUtil.formatDate(sendTime, DateUtil.CRON_TIME_FORMAT);
            String rollbackUrl = ConfigUtil.getString("survey.send.v2.rollback.url");
            Map<String, String> scheduleParam = new HashMap<>();
            scheduleParam.put("surveySendId", surveySendId.toString());
            scheduleParam.put("surveySendId", surveySendId.toString());

            log.info("使用随访量表定时添加，Host {}, 触发时间 {}, 回调地址 {}, 回调参数 {}", scheduleHost, refreshTimeStr,
                    rollbackUrl, scheduleParam);
            ScheduleUtils.addCustomerTask(scheduleHost, refreshTimeStr,
                    ScheduleUtils.TASK_TYPE_SURVEY_SEND, unionId, rollbackUrl, scheduleParam);
        } catch (Exception e) {
            log.info("随访量表定时推送失败，参数为 surveySendId {}", surveySendId);
        }
    }


    @Transactional(rollbackFor = Exception.class)
    public Long doSaveUseSurveyByUserCenter(UseSurveyParamVO param, MedicationRecomBO recom) throws BusinessException {
        Survey survey = surveyDao.get(param.getSurveyId());

        //获取发送人姓名
        Integer role = param.getSendPersonType();
        String sendPerson = null;
        if (AccountTypeEnum.DOCTOR_HELPER.equals(role)) {
            //辅助账号
            sendPerson = doctorHelperFacade.queryById(param.getBusinessId()).getData().getRealName();
        } else if (AccountTypeEnum.ASSISTANT.equals(role)) {
            sendPerson = getSendPerson(param.getDoctorId(), param.getBusinessId(), param.getAssistantId());
        }

        // 获取用户中心的ID
        Result<UcUserIdVO> ucUserIdVOResult = ucUserFacade.businessId2ucId(new BusinessUserIdDTO(param.getPatientId(), param.getDoctorId(), null));
        Long ucDoctorId = Optional.ofNullable(ucUserIdVOResult).map(Result::getData).map(UcUserIdVO::getUcDoctorId).orElse(GlobalConstant.ADMIN);
        Long ucPatientId = Optional.ofNullable(ucUserIdVOResult).map(Result::getData).map(UcUserIdVO::getUcPatientId).orElse(GlobalConstant.ADMIN);

        Long doctorId = Objects.nonNull(param.getDoctorId()) ? param.getDoctorId() : GlobalConstant.ADMIN;
        PlanSend planSend = PlanSend.builder()
                .surveyId(param.getSurveyId())
                .doctorId(doctorId)
                // 是否需要判空处理为ID为0的统一认为没初始化成功
                .ucDoctorId(ucDoctorId)
                .ucPatientId(ucPatientId)
                .patientId(param.getPatientId())
                .createdAt(new Date()).build();
        if (Survey.TYPE_NEW.equals(survey.getType())) {
            planSend.setType(PlanSend.PLAN_SEND_TYPE_SURVEY_NEW);
        } else {
            planSend.setType(PlanSend.PLAN_SEND_TYPE_SURVEY);
        }
        Long planSendId = planSendDao.save(planSend);

        boolean isManualSendSurvey = Survey.SEND_METHOD_MANUAL.equals(survey.getSendMethod());
        Date sendTime = new Date(param.getSendTime());

        // 查询当前业务就诊人
        PatientProfileCommonVO info = patientProfileUtil.getBusinessPatientProfileInfoSortDefault(ucPatientId, ucDoctorId, param.getPatientId());


        // 录入发送记录
        SurveySend surveySend = SurveySend.builder()
                .sendAt(sendTime)
                .surveyId(param.getSurveyId())
                .doctorId(doctorId)
                .patientId(param.getPatientId())
                .ucDoctorId(ucDoctorId)
                .ucPatientId(ucPatientId)
                .businessId(param.getBusinessId())
                .status(SurveySend.STATUS_INIT)
                .planSendId(planSendId)
                .surveyUrl(survey.getUrl())
                .activityFlag(param.getActivityFlag() == null ? 0 : param.getActivityFlag())
                .ucAssistantId(param.getAssistantId() == null ? 0L : param.getAssistantId())
                .surveySource(param.getSurveySource())
                .build();
        surveySend.setPatientProfileId(info.getPatientProfileId());
        surveySend.fillSurveySendNewField(survey, sendPerson);
        if (!isManualSendSurvey && recom != null) {
            surveySend.setSessionId(recom.getSessionId());
            surveySend.setRecomId(recom.getId());
        }
        try {
            if (!StringUtils.isEmpty(param.getSerialNumber())) {
                CommonResponse<FollowUpPlanVO> response = followupServiceApi.getDaPlanId(param.getSerialNumber());
                if (response.isSuccess()) {
                    FollowUpPlanVO followUpPlan = response.getData();
                    if (followUpPlan != null) {
                        surveySend.setRecomId(followUpPlan.getPrescriptionId());
                        surveySend.setOnLine(followUpPlan.getPrescriptionType());
                        surveySend.setAdPlanId(followUpPlan.getId());
                        surveySend.setSurveySource(YesNoEnum.NO.getValue());
                    }
                }
            }
        } catch (Exception e) {
            log.error(e.getMessage());
        }
        if (surveySend.getAdPlanId() == null) {
            surveySend.setAdPlanId(0L);
        }
        if (surveySend.getRecomId() == null) {
            surveySend.setRecomId(0L);
        }
        if (surveySend.getOnLine() == null) {
            surveySend.setOnLine(0);
        }
        if (surveySend.getActivityFlag() == null) {
            surveySend.setActivityFlag(0);
        }
        surveySend.setSendPersonId(param.getSendPersonId());
        surveySend.setSendPersonType(param.getSendPersonType());
        surveySend.setSubmitPersonId(0L);
        surveySend.setSubmitPersonType(0);
        log.info("批量发送量表,sendPersonId:{},sendPersonType:{}", param.getSendPersonId(), param.getSendPersonType());
        Long surveySendId = surveySendDao.save(surveySend);

        if (AccountTypeEnum.isDoctorAssistant(param.getSendPersonType())){
            BindFollowUpAssociationRequest follow =  BeanUtil.toBean(param, BindFollowUpAssociationRequest.class);
            FollowupContentInfo followupContentInfo = new FollowupContentInfo();
            followupContentInfo.setBusinessType(3);
            followupContentInfo.setBusinessId(param.getSurveyId());
            followupContentInfo.setBusinessUrl(survey.getUrl());
            followupContentInfo.setResult(SurveyUtils.surveySendAnsweredUrl(surveySendId, param.getSurveyId(), survey.getUrl()));
            followupContentInfo.setBusinessName("随访量表");
            followupContentInfo.setExtra(survey.getName());
            followupContentInfo.setCommitFlag(YesNoEnum.NO.getValue());
            follow.setFollowupContentInfo(followupContentInfo);

            CommonResponse<Long> response = followupServiceApi.bindFollowUpAssociation(follow);
            if (response.isSuccess() && response.getData() != null) {
                // 如果绑定成功 则更新随访类型和子随访ID
                log.info("绑定子随访成功, 开始更新, surveySendId={}, 子随访ID={}", surveySend.getId(), response.getData());
                surveySend.setAdPlanId(response.getData());
                surveySend.setSurveySource(4);
                surveySendDao.update(surveySend);
            }
        }

        return surveySendId;
    }

    @Override
    public Long saveUseSurveyByUserCenter(UseSurveyParamVO param, MedicationRecomBO recom) {
        Long surveySendId;
        // 根据量表类型走不同的逻辑
        if (YesNoEnum.NO.getValue().equals(param.getSurveyType())) {
            surveySendId = doSaveUseSurveyByUserCenter(param, recom);
        }else {
            surveySendId = customFormPush(param, recom);
        }

        // 如果发送时间在当前时间之后的1分钟内，则不走定时，直接发送。
        LocalDateTime localDateTime = LocalDateTime.now();
        LocalDateTime result = localDateTime.plusMinutes(1);
        Date nowSendEndTime = Date.from(result.atZone(ZoneId.systemDefault()).toInstant());
        Date sendTime = new Date(param.getSendTime());
        if (sendTime.before(nowSendEndTime)) {
            checkAndSend(param, surveySendId);
            // 立即发送
            if (param.getGroupId() != null) {
                this.send(surveySendId, param.getSurveyType(), param.getSendPersonType(), param.getBusinessId(), param.getAssistantId(), String.valueOf(param.getGroupId()),param.getDoctorId(), param.getFollowUpSurvey(), param.getIfNoDisturb());
            } else {
                this.send(surveySendId, param.getSurveyType(), param.getSendPersonType(), param.getBusinessId(), param.getAssistantId(), param.getDoctorId(), param.getFollowUpSurvey(), param.getIfNoDisturb());
            }
        } else {
            //增加定时任务处理
            addCustomerTask(surveySendId, sendTime, surveySendId.toString());
        }

        // 新量表需要发送延迟短信
        if (YesNoEnum.YES.getValue().equals(param.getSurveyType())) {
            ActivityScaleRecordRemindMqMsg activityScaleRecordRemindMqMsg = new ActivityScaleRecordRemindMqMsg().setId(surveySendId);
            mqMessageHandler.sendSelfDefineDelayMsg(activityScaleRecordRemindTopic, null, activityScaleRecordRemindSecond, activityScaleRecordRemindMqMsg);
        }
        return surveySendId;
    }

    @Override
    public void saveUseSurveyByUserCenterV2(SurveySendParamVO param) {
        // 拆分入参各个模块
        List<SendSurveyVO> sendSurveyVOList = param.getSurveyVOList();
        Map<Integer, List<SendSurveyVO>> sendSurveyMap = sendSurveyVOList.stream().collect(Collectors.groupingBy(SendSurveyVO::getSurveyType));

        List<SendSurveyVO> oldSurveyVOList = sendSurveyMap.get(ScaleCenterTypeEnum.OLD_SURVEY.getValue());
        List<SendSurveyVO> newSurveyVOList = sendSurveyMap.get(ScaleCenterTypeEnum.NEW_MIDDLE_PLATFORM_SURVEY.getValue());
        List<SendSurveyVO> projectSurveyVOList = sendSurveyMap.get(ScaleCenterTypeEnum.NEW_PROJECT_SURVEY.getValue());

        if (CollectionUtil.isEmpty(oldSurveyVOList) && CollectionUtil.isEmpty(newSurveyVOList) && CollectionUtil.isEmpty(projectSurveyVOList)) {
            log.warn("入参拆分的模块有误，sendSurveyVOList:{}", JSONObject.toJSONString(sendSurveyVOList));
            return;
        }
        // 老随访量表逻辑
        if (CollectionUtil.isNotEmpty(oldSurveyVOList)) {
            List<Long> oldScaleCenterIdList = oldSurveyVOList.stream().map(SendSurveyVO::getSurveyId).distinct().collect(Collectors.toList());
            if (CollectionUtil.isEmpty(oldScaleCenterIdList)) {
                log.error("量表ID为空，跳过老随访量表逻辑 oldSurveyVOList: {}", oldSurveyVOList);
            } else {
                // 查询量表中心，获取对应的老随访量表的ID
                List<ScaleSimpleVO> scaleSimpleVOList = userFeignPlus.queryScaleSimpleListByIds(oldScaleCenterIdList);
                if (CollectionUtil.isNotEmpty(scaleSimpleVOList)) {
                    Map<Long, ScaleSimpleVO> scaleSimpleMap = scaleSimpleVOList.stream().collect(Collectors.toMap(ScaleSimpleVO::getScaleCenterId, dto -> dto, (v1, v2) -> v1));
                    if (MapUtil.isNotEmpty(scaleSimpleMap)) {
                        log.info("处理老随访量表发送 oldSurveyVOList：{}", oldSurveyVOList);
                        oldSurveyVOList.forEach(sendSurveyVO -> {
                            UseSurveyParamVO useSurveyParamVO = BeanUtil.copyProperties(param, UseSurveyParamVO.class);
                            ScaleSimpleVO scaleSimpleVO = scaleSimpleMap.get(sendSurveyVO.getSurveyId());
                            if (ObjectUtil.isNotNull(scaleSimpleVO)) {
                                useSurveyParamVO.setSurveyId(scaleSimpleVO.getScaleId());
                            }
                            // 老随访类型，走老逻辑
                            useSurveyParamVO.setSurveyType(YesNoEnum.NO.getValue());
                            useSurveyParamVO.setProjectCode(sendSurveyVO.getProjectCode());
                            useSurveyParamVO.setActivityFlag(sendSurveyVO.getActivityFlag());
                            useSurveyParamVO.setSurveySource(sendSurveyVO.getSurveySource());
                            useSurveyParamVO.setFollowUpSurvey(sendSurveyVO.getFollowUpSurvey());
                            useSurveyParamVO.setIfNoDisturb(sendSurveyVO.getIfNoDisturb());
                            saveUseSurveyByUserCenter(useSurveyParamVO, null);
                        });
                    }
                }
            }
        }
        // 新量表中心逻辑
        if (CollectionUtil.isNotEmpty(newSurveyVOList)) {
            Long patientId = param.getPatientId();
            Long ucPatientId = patientService.getPatientIdOrUcId(patientId, null);
            if (ObjectUtil.isNull(ucPatientId) || ObjectUtil.equals(0L, ucPatientId)) {
                log.error("患者ID转换失败，跳过新量表中心逻辑 newSurveyVOList: {}", newSurveyVOList);
            } else {
                log.info("处理新量表中心量表发送 newSurveyVOList：{}", newSurveyVOList);
                newSurveyVOList.forEach(sendSurveyVO -> {
                    ScaleCenterSendVO scaleCenterSendVO = BeanUtil.copyProperties(param, ScaleCenterSendVO.class);
                    scaleCenterSendVO.setScaleCenterId(sendSurveyVO.getSurveyId());
                    // 发送人可以是医生、BD、健管
                    scaleCenterSendVO.setSendUserType(param.getSendPersonType());
                    scaleCenterSendVO.setSendUserId(param.getSendPersonId());
                    // 接收人只会是患者
                    scaleCenterSendVO.setReceiveUserType(AccountTypeEnum.PATIENT.getValue());
                    scaleCenterSendVO.setReceiveUserId(ucPatientId);
                    ScaleCenterSendRecordVO scaleCenterSendRecordVO = userFeignPlus.pushScaleCenter(scaleCenterSendVO);
                    // 新量表中心发送IM逻辑
                    if (ObjectUtil.isNotNull(scaleCenterSendRecordVO) && ObjectUtil.isNotNull(scaleCenterSendRecordVO.getId())) {
                        sendImForScaleCenter(param, scaleCenterSendRecordVO.getId());
                    }
                });
            }
        }
        // 项目量表逻辑
        if (CollectionUtil.isNotEmpty(projectSurveyVOList)) {
            log.info("处理项目量表发送 projectSurveyVOList：{}", projectSurveyVOList);
            List<Long> surveyIdList = projectSurveyVOList.stream().map(SendSurveyVO::getSurveyId).distinct().collect(Collectors.toList());
            List<ScaleSimpleVO> scaleSimpleVOList = userFeignPlus.queryScaleSimpleListByIds(surveyIdList);
            if (CollectionUtil.isEmpty(scaleSimpleVOList)) {
                log.error("量表ID为空，跳过项目量表逻辑 oldSurveyVOList: {}", oldSurveyVOList);
            } else {
                Map<Long, ScaleSimpleVO> scaleSimpleMap = scaleSimpleVOList.stream().collect(Collectors.toMap(ScaleSimpleVO::getScaleCenterId, dto -> dto, (v1, v2) -> v1));
                // 获取对应的项目量表ID，而不是量表中心ID（因为要走老逻辑）
                projectSurveyVOList.forEach(sendSurveyVO -> {
                    ScaleSimpleVO scaleSimpleVO = scaleSimpleMap.get(sendSurveyVO.getSurveyId());
                    UseSurveyParamVO useSurveyParamVO = BeanUtil.copyProperties(param, UseSurveyParamVO.class);
                    useSurveyParamVO.setSurveyId(scaleSimpleVO.getScaleId());
                    useSurveyParamVO.setSurveyType(YesNoEnum.YES.getValue());
                    useSurveyParamVO.setProjectCode(sendSurveyVO.getProjectCode());
                    useSurveyParamVO.setActivityFlag(sendSurveyVO.getActivityFlag());
                    useSurveyParamVO.setSurveySource(sendSurveyVO.getSurveySource());
                    useSurveyParamVO.setFollowUpSurvey(sendSurveyVO.getFollowUpSurvey());
                    useSurveyParamVO.setIfNoDisturb(sendSurveyVO.getIfNoDisturb());
                    saveUseSurveyByUserCenter(useSurveyParamVO, null);
                });
            }
        }
    }

    private void sendImForScaleCenter(SurveySendParamVO param, Long surveySendId) {
        // 如果发送时间在当前时间之后的1分钟内，则不走定时，直接发送。
        LocalDateTime localDateTime = LocalDateTime.now();
        LocalDateTime result = localDateTime.plusMinutes(1);
        Date nowSendEndTime = Date.from(result.atZone(ZoneId.systemDefault()).toInstant());
        Date sendTime = new Date(param.getSendTime());
        if (sendTime.before(nowSendEndTime)) {
            ScaleCenterSendRecordVO scaleCenterSendRecordVO = userFeignPlus.queryScaleCenterSendById(surveySendId);
            if (Objects.isNull(scaleCenterSendRecordVO)) {
                log.error("量表中心量表推送记录不存在, surveySendId:{}", surveySendId);
                throw new BusinessException(ExceptionCodes.PARAM_ERROR, "随访量表推送记录不存在");
            }
            patientFeignClient.publishMessage(MsgPublishParamBO.builder()
                    .doctorId(param.getDoctorId())
                    .patientId(param.getPatientId())
                    .surveyRecordId("scaleCenter@"+ scaleCenterSendRecordVO.getScaleResultId())
                    .msgType(com.naiterui.ehp.bp.bo.im.PatientMsgSendParamBO.MsgType.SURVEY)
                    .businessId(param.getBusinessId())
                    .ucAssistantId(param.getAssistantId())
                    .content(JSON.toJSONString(scaleCenterSendRecordVO))
                    .groupId(param.getGroupId())
                    .sendPersonType(param.getSendPersonType())
                    .build());
            //记录日志
            logService.pushScaleRecordLog(scaleCenterSendRecordVO);
        } else {
            //增加定时任务处理
            addCustomerTask(surveySendId, sendTime, surveySendId.toString());
        }
    }

    private Long customFormPush(UseSurveyParamVO param, MedicationRecomBO recom) {
        ActivityProjectScaleRecordPushRequest activityProjectScaleRecordPushRequest = new ActivityProjectScaleRecordPushRequest()
                .setProjectCode(param.getProjectCode())
                .setDoctorId(param.getDoctorId())
                .setPatientId(param.getPatientId())
                .setPushUcUserId(param.getSendPersonId())
                .setPushUserType(param.getSendPersonType())
                .setScaleId(param.getSurveyId())
                .setGroupId(param.getGroupId().toString())
                .setUcUserId(param.getUcUserId())
                .setUserType(param.getUserType())
                ;
        ActivityRecordResponse response = activityProjectScaleRecordFeignPlus.push(activityProjectScaleRecordPushRequest);
        return response.getId();
    }

    private void checkAndSend(UseSurveyParamVO param, Long surveySendId) {
        //新量表发送不执行健管提醒
        if (YesNoEnum.YES.getValue().equals(param.getSurveyType())) {
            return;
        }
        DoctorAssistantMqMsg workOrderMqMsg = DoctorAssistantMqMsg.builder().eventId(EventIdConstant.SCALE_TO_COMPLETED)
                .alternateField(param.getSerialNumber())
                .doctorId(param.getDoctorId())
                .patientId(param.getPatientId())
                .businessId("&" + surveySendId).build();
        SurveySend surveySend = surveySendDao.get(surveySendId);
        if (Objects.isNull(surveySend)) {
            return;
        }
        mqMessageHandler.sendDelyMsg(daWorkOrderTopic, "tagId_scale_to_completed", MqDelayLevelEnum._24_HOUR.getDelayLevel(), workOrderMqMsg);
        log.info("量表待填写，提醒健管进行人工回访{}", workOrderMqMsg);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchSaveUseSurveyByUserCenter(UseSurveyParamVO param, MedicationRecomBO recomId) throws BusinessException {
        // 如果是患者角色调用接口，改为医生类型及id，不存在患者发送量表的场景
        paramRoleInit(param);
        List<Long> surveyIds = param.getSurveyIds();
        if (CollectionUtils.isEmpty(surveyIds)) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        surveyIds.forEach(surverId -> {
            param.setSurveyId(surverId);
            this.saveUseSurveyByUserCenter(param, recomId);
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchSaveUseSurveyByUserCenterV2(SurveySendParamVO param) {
        // 如果是患者角色调用接口，改为医生类型及id，不存在患者发送量表的场景
        paramRoleInit(param);
        this.saveUseSurveyByUserCenterV2(param);
    }

    private void paramRoleInit(UseSurveyParamVO param) {
        if (AccountTypeEnum.isPatient(param.getSendPersonType())) {
            param.setSendPersonType(AccountTypeEnum.DOCTOR.getValue());
            param.setSendPersonId(Optional.ofNullable(doctorService.getDoctorById(param.getSendPersonId())).map(Doctor::getUcUserId).orElse(0L));
        }
    }

    private void paramRoleInit(SurveySendParamVO param) {
        if (AccountTypeEnum.isPatient(param.getSendPersonType())) {
            param.setSendPersonType(AccountTypeEnum.DOCTOR.getValue());
            param.setSendPersonId(Optional.ofNullable(doctorService.getDoctorById(param.getSendPersonId())).map(Doctor::getUcUserId).orElse(0L));
        }
    }

    @Override
    public void batchSaveUseSurveyByAdmin(SurveyAdminSendDTO surveyAdminSendDTO) {
        surveyAdminSendDTO.checkParam();
        List<Long> surveyIds = surveyAdminSendDTO.getSurveyIds();
        if (CollectionUtils.isEmpty(surveyIds)) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        surveyIds.forEach(surverId -> {
            surveyAdminSendDTO.setSurveyId(surverId);
            surveySendService.sendSurveyByAdmin(surveyAdminSendDTO);
        });
    }

    @Override
    public Long saveUseSurveyByAdmin(SurveyAdminSendDTO surveyAdminSendDTO) {
        surveyAdminSendDTO.checkParam();
        if (Objects.isNull(surveyAdminSendDTO.getSurveyId())) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        Long surveySendId = surveySendService.sendSurveyByAdmin(surveyAdminSendDTO);
        log.info("量表发送记录id:{}", surveySendId);
        return surveySendId;
    }


    @Override
    public BatchSurveySendDTO batchSurveySendDTO(BatchSurveySendDTO batchSurveySendDTO) {
        surveySendService.batchSurveySendDTO(batchSurveySendDTO);
        log.info("量表发送结果:{}", batchSurveySendDTO);
        return batchSurveySendDTO;
    }

    @Override
    public BatchSurveySendDTO batchSurveySendDTOV2(BatchSurveySendDTO batchSurveySendDTO) {
        surveySendService.batchSurveySendDTOV2(batchSurveySendDTO);
        log.info("量表发送结果V2:{}", batchSurveySendDTO);
        return batchSurveySendDTO;
    }

    private void updateSurveySendTime(SurveySend send, Date referenceAt) {
        send.setReferenceAt(referenceAt);
        send.setSendAt(getSendAt(referenceAt, send.getPlanDay()));
        surveySendDao.save(send);
    }


    /**
     * 问卷推送执行时间
     */
    public static Date getSendAt(Date referenceAt, Integer day) {
        LocalDateTime sendAt = referenceAt.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime().plusDays(day);
        return Date.from(sendAt.atZone(ZoneId.systemDefault()).toInstant());
    }


    private SurveySend getNextSurveySend(SurveySend currentSend) {
        List<SurveySend> sends = surveySendDao.findBySessionIdAndPlanSendId(currentSend.getSessionId(), currentSend.getPlanSendId());
        if (!CollectionUtils.isEmpty(sends)) {
            int sendSize = sends.size();
            for (int i = 0; i < sendSize; i++) {
                SurveySend send = sends.get(i);
                if (send.getId().equals(currentSend.getId())) {
                    i++;
                    if (i < sendSize) {
                        SurveySend nextSend = sends.get(i);
                        if (nextSend.getReferenceAt() == null && nextSend.getSendAt() == null) {
                            return nextSend;
                        }
                    }
                }
            }
        }
        return null;
    }


    @Async
    @Override
    public void saveCloseSessionSurveySend(Long consultId) throws BusinessException {
        log.info("会话结束随访计划逻辑处理，consultId {}", consultId);
        List<BigInteger> planSendIds = planSendDao.getSessionClosePlanSendId(consultId);
        if (!CollectionUtils.isEmpty(planSendIds)) {
            for (BigInteger id : planSendIds) {
                Long planSendId = id.longValue();
                log.info("会话结束随访处理， consultId={}, planSendId={}", consultId, planSendId);
                List<SurveySend> sends = surveySendDao.findBySessionIdAndPlanSendId(consultId, planSendId);
                if (!CollectionUtils.isEmpty(sends)) {
                    for (SurveySend surveySend : sends) {
                        updateSurveySendTime(surveySend, new Date());
                        // 增加定时任务处理
                        addCustomerTask(surveySend.getId(), surveySend.getSendAt(), System.currentTimeMillis() + "");
                    }
                }
            }
        }
    }

    @Override
    public IPage<SurveyListVO> personalList(SurveyListDTO surveyListDTO) throws BusinessException {
        if (surveyListDTO.getCurrent() == null || surveyListDTO.getSize() == null) {
            throw new BusinessException(-1, "分页参数不能为空");
        }
        IPage<SurveyListVO> page = new Page<>(surveyListDTO.getCurrent(), surveyListDTO.getSize());
        //处理患者用户中心id转老id
        Long patientId = surveySendMapper.getPatientId(surveyListDTO.getPatientId());
        log.info("老患者用户id :{}", patientId);
        surveyListDTO.setPatientId(String.valueOf(patientId));

        //获取量表类型
        List<Integer> surveyShapeList = surveyListDTO.listSurveyShape();
        log.info("查询量表类型:{}", surveyShapeList);

        Page<SurveyListVO> surveySendList = surveySendMapper.personalList(page, surveyListDTO, surveyShapeList);
        if (surveySendList != null) {
            List<SurveyListVO> records = surveySendList.getRecords();
            if (!CollectionUtils.isEmpty(records)) {

                //属性处理
                List<Long> ucUserIdList = records.stream().map(SurveyListVO::getSubmitPersonId).collect(Collectors.toList());
                Result<List<SimpleUcUserVO>> result = ucUserFacade.getUcUserInfoByIds(ucUserIdList);
                log.info("相关人信息：{}", result);
                Map<Long, SimpleUcUserVO> ucUserVoMap = result.getData().stream().collect(Collectors.toMap(SimpleUcUserVO::getId, x -> x));

                //图片量表处理
                List<Long> surveySendIdList = records.stream().filter(x -> YesNoEnum.isYes(x.getSurveyShape()))
                        .map(SurveyListVO::getId).collect(Collectors.toList());
                Map<Long, List<SurveySendAnswer>> surveySendAnswerListMap = surveySendAnswerService.getSurveyMapBySurveySendIdList(surveySendIdList);
                log.info("筛选出图片量表:{}-{}", surveySendIdList, surveySendAnswerListMap);

                for (SurveyListVO surveyListVO : records) {
                    //处理数据
                    surveyListVO.dealData(surveySendAnswerListMap, ucUserVoMap);

                    surveySendList.setRecords(records);
                }
            }
        }
        return surveySendList;
    }

    @Override
    public PageResult<SurveyCommonVO> surveyList(SurveyListDTO surveyListDTO) {
        //校验
/*        Ensure.that(ObjectUtil.isNotEmpty(surveyListDTO) && surveyListDTO.getPatientId() != null)
                .isTrue().orThrowBusinessException(ResultStatus.PARAM_ERROR);*/
        List<Long> ids = null;
        // 判断随访量表列表搜索字段
        if (!StringUtils.isEmpty(surveyListDTO.getPatientProfileSearchKey())) {
            ids = patientProfileUtil.searchPatientProfileIdsResponseVO(surveyListDTO.getPatientProfileSearchKey()
                    , surveyListDTO.getPatientId(), null, surveyListDTO.getDoctorId(), null);
            log.info("搜索患者ids:{}", ids);
            if (CollectionUtils.isEmpty(ids)) {
                return new PageResult<>(Collections.emptyList(), 0, surveyListDTO.getSize(), surveyListDTO.getCurrent());
            }
        }

        List<SurveyCommonVO> allRecords = Lists.newArrayList();

        //获取量表状态
        List<Integer> surveySendStateList = SurveySendStateEnum.getSurveySendStateList(surveyListDTO.getStatus());
        //获取量表类型
        List<Integer> surveyShapeList = surveyListDTO.listSurveyShape();
        log.info("查询量表类型:{}", surveyShapeList);

        IPage<SurveyCommonVO> page = new Page<>(1, Integer.MAX_VALUE);
        Page<SurveyCommonVO> surveyCommonVoPage = surveySendMapper.getListByPatientAndDoctorAndSurveySendStateAndPatientProfileIds(page, surveyListDTO, surveySendStateList, surveyShapeList, ids);
        List<SurveyCommonVO> oldSurveyRecords = surveyCommonVoPage.getRecords();
        if (CollectionUtil.isNotEmpty(oldSurveyRecords)) {
            oldSurveyRecords.forEach(r -> {
                r.setSurveyType(ScaleCenterTypeEnum.OLD_SURVEY.getValue());
                r.setSortTime(r.getSendAt());
            });
            allRecords.addAll(oldSurveyRecords);
        }

        // 健管不查询新量表
        if (!AccountTypeEnum.isDoctorAssistant(UserUtil.getRole())) {
            //查询新量表
            ActivityRecordPageRequest activityRecordPageRequest = new ActivityRecordPageRequest();
            activityRecordPageRequest.setPageNo(1);
            activityRecordPageRequest.setPageSize(Integer.MAX_VALUE);
            if (Objects.nonNull(surveyListDTO.getDoctorId())) {
                Long doctorId = doctorMapper.selectOne(Wrappers.lambdaQuery(Doctor.class).eq(Doctor::getUcUserId, surveyListDTO.getDoctorId())).getId();
                activityRecordPageRequest.setDoctorId(doctorId);
            }
            if (Objects.nonNull(surveyListDTO.getPatientId())) {
                // 多个患者 默认去桐庐机构下的
                Long patientId = patientMapper.selectOne(Wrappers.lambdaQuery(Patient.class).eq(Patient::getUcUserId, surveyListDTO.getPatientId()).orderByDesc(Patient::getAgencyId).last(" limit 1 ")).getId();
                activityRecordPageRequest.setPatientId(patientId);
            }
            activityRecordPageRequest.setPatientProfileIds(ids);
            PageResult<ActivityRecordResponse> activityRecordPage = activityProjectScaleRecordFeignPlus.getActivityRecordPage(activityRecordPageRequest);
            if (activityRecordPage.getList().size() > 0) {
                List<Long> scaleIds = activityRecordPage.getList().stream().map(ActivityRecordResponse::getScaleId).collect(Collectors.toList());
                List<Long> patientIds = activityRecordPage.getList().stream().map(ActivityRecordResponse::getPatientId).collect(Collectors.toList());
                List<Long> doctorIds = activityRecordPage.getList().stream().map(ActivityRecordResponse::getDoctorId).collect(Collectors.toList());
                List<FormResponse> formResponses = customFormFeignPlus.getFromListByIds(scaleIds);
                List<Patient> patients = patientMapper.selectBatchIds(patientIds);
                List<Doctor> doctors = doctorMapper.selectByIds(doctorIds);
                Map<Long, FormResponse> formMap = formResponses.stream().collect(Collectors.toMap(FormResponse::getId, Function.identity()));
                Map<Long, Patient> patientMap = patients.stream().collect(Collectors.toMap(Patient::getId, Function.identity()));
                Map<Long, Doctor> doctorMap = doctors.stream().collect(Collectors.toMap(Doctor::getId, Function.identity()));
                List<SurveyCommonVO> newSurveyList = activityRecordPage.getList().stream().map(item -> {
                    SurveyCommonVO surveyCommonVO = new SurveyCommonVO();
                    surveyCommonVO.setId(item.getId());
                    surveyCommonVO.setSurveyId(item.getScaleId());
                    surveyCommonVO.setSurveyName(Optional.ofNullable(formMap.get(item.getScaleId())).map(FormResponse::getFormName).orElse(StrUtil.EMPTY));
                    surveyCommonVO.setUcPatientId(Optional.ofNullable(patientMap.get(item.getPatientId())).map(Patient::getUcUserId).orElse(0L));
                    surveyCommonVO.setUcDoctorId(Optional.ofNullable(doctorMap.get(item.getDoctorId())).map(Doctor::getUcUserId).orElse(0L));
                    surveyCommonVO.setSendPersonId(item.getPushUcUserId());
                    surveyCommonVO.setSendPersonType(item.getPushUserType());
                    surveyCommonVO.setPatientProfileId(item.getPatientProfileId());
                    surveyCommonVO.setSubmitPersonId(item.getUcUserId());
                    surveyCommonVO.setSubmitPersonType(item.getUserType());
                    surveyCommonVO.setSendAt(item.getCreatedAt());
                    surveyCommonVO.setWritingAt(item.getWritingAt());
                    surveyCommonVO.setSurveyType(ScaleCenterTypeEnum.NEW_PROJECT_SURVEY.getValue());
                    surveyCommonVO.setSurveyShape(YesNoEnum.NO.getValue());
                    // 兼容老的表单的状态值
                    surveyCommonVO.setPatientStatus(ActivityScaleStatusEnum.FILLED.getValue().equals(item.getScaleStatus()) ? SurveyStateEnum.FILLED.getCode() : SurveyStateEnum.NOT_FILLED.getCode());
                    surveyCommonVO.setUrl(ActivityScaleStatusEnum.FILLED.getValue().equals(item.getScaleStatus())
                            ? String.format(customFormConfig.getCustomFormFillDetailUrl(), item.getScaleId(), item.getScaleResultId())
                            : String.format(customFormConfig.getCustomFormFillUrl(), item.getScaleId(), item.getScaleResultId()));
                    surveyCommonVO.setSortTime(item.getCreatedAt());
                    surveyCommonVO.setDoctorId(item.getDoctorId());
                    return surveyCommonVO;
                }).collect(Collectors.toList());
                if (CollectionUtil.isNotEmpty(newSurveyList)) {
                    allRecords.addAll(newSurveyList);
                }
            }
        }

        // 查询新量表
        Boolean newVersionFlag = customFormConfig.getDoctorHealthScaleCenterSetting();
        // 新版本 + 不是健管端图片量表
        if (newVersionFlag && ObjectUtil.notEqual(1, surveyListDTO.getSurveyShape())) {
           // 查询新健康量表中心结果记录，获取对应的填写情况
            ScaleCenterResultPageRequest request = new ScaleCenterResultPageRequest();
            if (DoctorUtil.checkDoctorIdExist(surveyListDTO.getDoctorId())) {
                request.setUcDoctorId(surveyListDTO.getDoctorId());
            }
            if (PatientUtil.checkPatientIdExist(surveyListDTO.getPatientId())) {
                request.setUcPatientId(surveyListDTO.getPatientId());
            }
            request.setPageNo(1);
            request.setPageSize(Integer.MAX_VALUE);
            request.setPatientProfileIdList(ids);
            //获取量表状态
            List<Integer> scaleStatusList = ScaleStatusEnum.getScaleCenterStatusListForSurveySendState(surveyListDTO.getStatus());
            if (CollectionUtil.isNotEmpty(scaleStatusList)) {
                request.setStatusList(scaleStatusList);
            }
            PageResult<ScaleCenterResultVO> scaleCenterResultPageResult = userFeignPlus.queryScaleCenterResultPageByUcPatientIdAndUcDoctorId(request);
            if (CollectionUtil.isNotEmpty(scaleCenterResultPageResult.getList())) {
                // 查询医生信息
                List<Long> ucDoctorIdList = scaleCenterResultPageResult.getList().stream().map(ScaleCenterResultVO::getUcDoctorId).collect(Collectors.toList());
                List<DoctorVO> doctorVOList = doctorFacadePlus.selectByDoctorUcIdList(ucDoctorIdList);
                Map<Long, DoctorVO> doctorVOMap = doctorVOList.stream().collect(Collectors.toMap(DoctorVO::getUcUserId, Function.identity()));
                List<Long> scaleResultIdList = scaleCenterResultPageResult.getList().stream().map(ScaleCenterResultVO::getScaleResultId).collect(Collectors.toList());
                List<FormFillResponse> formFillResponses = customFormFeignPlus.queryFormFillList(scaleResultIdList, null);
                if (CollectionUtil.isNotEmpty(formFillResponses)) {
                    Map<Long, FormFillResponse> formFillResponseMap = formFillResponses.stream().collect(Collectors.toMap(FormFillResponse::getId, dto -> dto, (v1, v2) -> v1));
                    List<SurveyCommonVO> newSurveyList = scaleCenterResultPageResult.getList().stream().map(item -> {
                        SurveyCommonVO surveyCommonVO = new SurveyCommonVO();
                        surveyCommonVO.setScaleCenterId(item.getScaleCenterId());
                        surveyCommonVO.setId(item.getId());
                        surveyCommonVO.setSurveyId(item.getScaleId());
                        surveyCommonVO.setSurveyName(item.getScaleName());
                        surveyCommonVO.setUcPatientId(item.getUcPatientId());
                        surveyCommonVO.setUcDoctorId(item.getUcDoctorId());
                        surveyCommonVO.setSendPersonId(item.getSendUserId());
                        surveyCommonVO.setSendPersonType(item.getSendUserType());
                        surveyCommonVO.setPatientProfileId(item.getWritingProfileId());
                        surveyCommonVO.setSubmitPersonId(item.getWritingUserId());
                        surveyCommonVO.setSubmitPersonType(item.getWritingUserType());
                        surveyCommonVO.setSendAt(item.getSendAt());
                        surveyCommonVO.setWritingAt(item.getWritingAt());
                        surveyCommonVO.setSurveyType(item.getScaleType());
                        surveyCommonVO.setSurveyShape(YesNoEnum.NO.getValue());
                        // 兼容老的表单的状态值
                        surveyCommonVO.setPatientStatus(ScaleStatusEnum.WRITE.getValue().equals(item.getScaleStatus())
                                ? SurveyStateEnum.FILLED.getCode()
                                : SurveyStateEnum.NOT_FILLED.getCode());
                        surveyCommonVO.setUrl(ScaleStatusEnum.WRITE.getValue().equals(item.getScaleStatus())
                                ? String.format(customFormConfig.getCustomFormFillDetailUrl(), item.getScaleId(), item.getScaleResultId())
                                : String.format(customFormConfig.getCustomFormFillUrl(), item.getScaleId(), item.getScaleResultId()));

                        // 赋值分数
                        FormFillResponse formFillResponse = formFillResponseMap.get(item.getScaleResultId());
                        if (ObjectUtil.isNotNull(formFillResponse)) {
                            cn.hutool.json.JSONObject jsonObject = JSONUtil.parseObj(formFillResponse.getFillJson());
                            // totalScore 总分字段（并不准确，有些量表有多个分值）
                            Object totalScore = jsonObject.get("totalScore");
                            if (ObjectUtil.isNotNull(totalScore)) {
                                surveyCommonVO.setSurveyScore(String.valueOf(totalScore));
                            } else {
                                surveyCommonVO.setSurveyScore("0");
                            }
                        }

                        // 赋值排序时间
                        surveyCommonVO.setSortTime(ObjectUtil.isNotNull(item.getSendAt()) ? item.getSendAt() : item.getWritingAt());
                        // 赋值医生ID，用于填写
                        surveyCommonVO.setDoctorId(Optional.ofNullable(doctorVOMap.get(item.getUcDoctorId())).map(DoctorVO::getId).orElse(0L));

                        return surveyCommonVO;
                    }).collect(Collectors.toList());
                    if (CollectionUtil.isNotEmpty(newSurveyList)) {
                        allRecords.addAll(newSurveyList);
                    }
                }
            }
        }

        allRecords = allRecords.stream()
                .sorted(Comparator.comparing(SurveyCommonVO::getSortTime, Comparator.nullsLast(Comparator.reverseOrder())))
                .collect(Collectors.toList());

        List<SurveyCommonVO> records = allRecords.stream()
                .skip((surveyListDTO.getCurrent() - 1) * surveyListDTO.getSize())
                .limit(surveyListDTO.getSize())
                .collect(Collectors.toList());

        //填充量表状态
        if (CollUtil.isNotEmpty(records)) {
            //随访计划总次数
            List<Long> planIdList = records.stream().map(SurveyCommonVO::getPlanId)
                    .filter(Objects::nonNull).collect(Collectors.toList());
            List<PlanTime> planTimeList = planTimeDao.getByPlanIdList(planIdList);
            Map<Long, Long> planIdCountMap = planTimeList.stream().collect(Collectors.groupingBy(PlanTime::getPlanId, Collectors.counting()));

            //相关人属性处理
            List<Long> ucUserIdList = new ArrayList<>();
            ucUserIdList.addAll(records.stream().map(SurveyCommonVO::getUcAssistantId).collect(Collectors.toList()));
            ucUserIdList.addAll(records.stream().map(SurveyCommonVO::getUcDoctorId).collect(Collectors.toList()));
            ucUserIdList.addAll(records.stream().map(SurveyCommonVO::getUcPatientId).collect(Collectors.toList()));
            ucUserIdList.addAll(records.stream().map(SurveyCommonVO::getSendPersonId).collect(Collectors.toList()));
            ucUserIdList.addAll(records.stream().map(SurveyCommonVO::getSubmitPersonId).collect(Collectors.toList()));
            Result<List<SimpleUcUserVO>> result = ucUserFacade.getUcUserInfoByIds(ucUserIdList);
            Map<Long, SimpleUcUserVO> ucUserVoMap = result.getData().stream().collect(Collectors.toMap(SimpleUcUserVO::getId, x -> x));
            ucUserIdList.clear();
            ucUserIdList.addAll(records.stream().map(SurveyCommonVO::getSubmitPersonId).collect(Collectors.toList()));
            ucUserIdList.addAll(records.stream().map(SurveyCommonVO::getSendPersonId).collect(Collectors.toList()));
            List<SimpleUcUserVO> cmsUserList = Optional.ofNullable(cmsFeignClient.simpleInfoByIdList(ucUserIdList)).orElse(new ArrayList<>());
            ucUserVoMap.putAll(cmsUserList.stream().collect(Collectors.toMap(SimpleUcUserVO::getId, x -> x)));

            //图片量表处理
            List<Long> surveySendIdList = records.stream().filter(x -> YesNoEnum.isYes(x.getSurveyShape()))
                    .map(SurveyCommonVO::getId).collect(Collectors.toList());
            Map<Long, List<SurveySendAnswer>> surveySendAnswerListMap = surveySendAnswerService.getSurveyMapBySurveySendIdList(surveySendIdList);
            log.info("筛选图片量表:{}->{}", surveySendIdList, surveySendAnswerListMap);

            records.forEach(x -> x.dealField(planIdCountMap, ucUserVoMap, surveySendAnswerListMap));
            //设置量表发送人名称(BD/医生辅助账号)
            for (SurveyCommonVO record : records) {
                if (Objects.nonNull(record.getBusinessId()) && AccountTypeEnum.ASSISTANT.getValue().equals(record.getSendPersonType())) {
                    String sendName = surveySendMapper.getSendNameByBusinessId(record.getBusinessId());
                    record.setSendName(sendName);
                } else if (Objects.nonNull(record.getBusinessId()) && AccountTypeEnum.DOCTOR_HELPER.getValue().equals(record.getSendPersonType())) {
                    DoctorHelperInfoVO doctorHelperInfoVO = doctorHelperFacade.queryById(record.getBusinessId()).getData();
                    String name = ObjectUtil.isNotNull(doctorHelperInfoVO) ? doctorHelperInfoVO.getRealName() : StrUtil.EMPTY;
                    record.setSendName(name);
                    record.setSendPersonName(name);
                }
            }
        }
        // 得到就诊人信息
        List<Long> ucPatientIdList = records.stream().map(SurveyCommonVO::getUcPatientId).filter(i -> i != null && i != 0L).distinct().collect(Collectors.toList());
        List<PatientProfileCommonVO> patientProfileCommonVOS = patientProfileUtil.listPatientProfileCommonBatch(null, ucPatientIdList);
        records.forEach(x -> {
            x.setPatientProfileCommonVO(patientProfileUtil.getPatientProfileCommonVO(x.getUcPatientId(), x.getPatientProfileId(), patientProfileCommonVOS));
        });
        return new PageResult<>(records, allRecords.size(), surveyListDTO.getSize(), surveyListDTO.getCurrent());
    }

    @Override
    public SurveyCommonVO surveyList(Long id) {
        SurveyCommonVO surveyCommonVO = surveySendMapper.getListById(id);
        if (Objects.nonNull(surveyCommonVO)) {
            //设置量表发送人名称(BD/医生辅助账号)
            if (Objects.nonNull(surveyCommonVO.getBusinessId()) && AccountTypeEnum.ASSISTANT.getValue().equals(surveyCommonVO.getSendPersonType())) {
                String sendName = surveySendMapper.getSendNameByBusinessId(surveyCommonVO.getBusinessId());
                surveyCommonVO.setSendName(sendName);
            } else if (Objects.nonNull(surveyCommonVO.getBusinessId()) && AccountTypeEnum.DOCTOR_HELPER.getValue().equals(surveyCommonVO.getSendPersonType())) {
                DoctorHelperInfoVO doctorHelperInfoVO = doctorHelperFacade.queryById(surveyCommonVO.getBusinessId()).getData();
                surveyCommonVO.setSendName(doctorHelperInfoVO.getRealName());
            }
            //随访计划总次数
            List<PlanTime> planTimeList = planTimeDao.getByPlanId(surveyCommonVO.getPlanId());
            Map<Long, Long> planIdCountMap = planTimeList.stream().collect(Collectors.groupingBy(PlanTime::getPlanId, Collectors.counting()));
            //相关人属性处理
            List<Long> ucUserIdList = new ArrayList<>();
            ucUserIdList.add(surveyCommonVO.getUcAssistantId());
            ucUserIdList.add(surveyCommonVO.getUcDoctorId());
            ucUserIdList.add(surveyCommonVO.getUcPatientId());
            Result<List<SimpleUcUserVO>> result = ucUserFacade.getUcUserInfoByIds(ucUserIdList);
            Map<Long, SimpleUcUserVO> ucUserVoMap = result.getData().stream().collect(Collectors.toMap(SimpleUcUserVO::getId, x -> x));
            ucUserIdList.clear();
            ucUserIdList.add(surveyCommonVO.getSubmitPersonId());
            ucUserIdList.add(surveyCommonVO.getSendPersonId());
            List<SimpleUcUserVO> cmsUserList = Optional.ofNullable(cmsFeignClient.simpleInfoByIdList(ucUserIdList)).orElse(new ArrayList<>());
            ucUserVoMap.putAll(cmsUserList.stream().collect(Collectors.toMap(SimpleUcUserVO::getId, x -> x)));

            //图片量表处理
            List<Long> surveySendIdList = Stream.of(surveyCommonVO).filter(x -> YesNoEnum.isYes(x.getSurveyShape()))
                    .map(SurveyCommonVO::getId).collect(Collectors.toList());
            Map<Long, List<SurveySendAnswer>> surveySendAnswerListMap = surveySendAnswerService.getSurveyMapBySurveySendIdList(surveySendIdList);
            log.info("筛选图片量表:{}->{}", surveySendIdList, surveySendAnswerListMap);

            surveyCommonVO.dealField(planIdCountMap, ucUserVoMap, surveySendAnswerListMap);
        }
        return surveyCommonVO;
    }

    /**
     * 校验并修改图片url
     * <p/>因为健管端聊天的过程中，实时消息是环境的url地址，如果直接保存到数据库中，会导致后面出现一系列问题，所以需要进行处理
     * <p/>处理方式：如果url不是file域名开头的，先上传到七牛云，在保存到数据库中
     *
     * @author liuqiuyi
     * @date 2024/2/22 16:09
     */
    private void checkAndReplaceFileUrl(PictureSurveySendDTO pictureSurveySendDto) {
        // 筛选出不是file域名开头的url,上传七牛云
        List<String> newPictureUrlList = Optional.ofNullable(pictureSurveySendDto.getPictureUrlList()).orElse(new ArrayList<>()).stream()
                .filter(paramUrl -> !paramUrl.startsWith(fileDomain) && paramUrl.startsWith(HTTP))
                .map(paramUrl -> {
                    String newFileUrl = String.format(FACE_IMG, ObjectUtil.defaultIfNull(pictureSurveySendDto.getUcPatientId(), 0), IdUtil.simpleUUID());
                    CommonResponse commonResponse = fileFeignClient.uploadWithUrl(paramUrl, newFileUrl);
                    if (ObjectUtil.isNull(commonResponse) || !commonResponse.isSuccess()) {
                        throw new BusinessException(ExceptionCodes.FILE_UPLOAD_LOST);
                    }
                    String uploadUrl = fileDomain + "/" + newFileUrl;
                    log.info("原始url链接为：{}，上传七牛云后的链接地址为：{}", paramUrl, uploadUrl);
                    return uploadUrl;
                }).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(newPictureUrlList)) {
            pictureSurveySendDto.setPictureUrlList(newPictureUrlList);
        }

        List<FileDTO> fileDTOList = Optional.ofNullable(pictureSurveySendDto.getPictureFileList()).orElse(new ArrayList<>()).stream()
                .filter(paramFile -> ObjectUtil.isNotNull(paramFile) && !paramFile.getFilePath().startsWith(fileDomain) && paramFile.getFilePath().startsWith(HTTP))
                .map(paramFile -> {
                    // 上传七牛云
                    String newFileUrl = String.format(FACE_IMG, ObjectUtil.defaultIfNull(pictureSurveySendDto.getUcPatientId(), 0), IdUtil.simpleUUID());
                    CommonResponse commonResponse = fileFeignClient.uploadWithUrl(paramFile.getFilePath(), newFileUrl);
                    if (ObjectUtil.isNull(commonResponse) || !commonResponse.isSuccess()) {
                        throw new BusinessException(ExceptionCodes.FILE_UPLOAD_LOST);
                    }
                    String uploadUrl = fileDomain + "/" + newFileUrl;
                    // 重新拼接对象返回
                    FileDTO fileDTO = BeanUtil.copyProperties(paramFile, FileDTO.class);
                    fileDTO.setFilePath(uploadUrl);
                    log.info("原始url链接为：{}，上传七牛云后的链接地址为：{}", paramFile.getFilePath(), uploadUrl);
                    return fileDTO;
                }).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(fileDTOList)) {
            pictureSurveySendDto.setPictureFileList(fileDTOList);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PictureSurveySendDTO saveOrUpdatePictureSurvey(PictureSurveySendDTO pictureSurveySendDto) {
        // 校验图片链接
        checkAndReplaceFileUrl(pictureSurveySendDto);

        List<String> pictureUrlList = Optional.ofNullable(pictureSurveySendDto.getPictureUrlList()).orElse(new ArrayList<>());
        List<FileDTO> fileDTOList = Optional.ofNullable(pictureSurveySendDto.getPictureFileList()).orElse(new ArrayList<>());
        for (String url : pictureUrlList) {
            FileDTO fileDTO = FileDTO.builder()
                    .filePath(url)
                    .fileName(FileUtil.getDefaultName(url)).build();
            fileDTOList.add(fileDTO);
        }
        pictureSurveySendDto.setPictureFileList(fileDTOList);

        log.info("量表保存更新参数，pictureSurveyId:{}-pictureSurveySendDto{}", pictureSurveyId, pictureSurveySendDto);
        Ensure.that(!Objects.isNull(pictureSurveyId) && CollUtil.isNotEmpty(pictureSurveySendDto.getPictureFileList()))
                .isTrue().orThrowBusinessException("保存更新失败，参数为空");

        //构建数据
        Survey survey = surveyDao.get(pictureSurveyId);
        Ensure.that(survey).isNotNull().orThrowBusinessException("保存更新失败，该量表类型不存在");
        SurveySend surveySend = pictureSurveySendDto.buildSurveySend(survey);

        //保存
        Long id = pictureSurveySendDto.getId();
        if (Objects.isNull(id)) {
            //保存量表记录
            surveySend.setCreatedAt(new Date());
            surveySendMapper.insert(surveySend);
        } else {
            //更新量表记录
            surveySendMapper.updateById(surveySend);
            //删除量表答案
            LambdaQueryWrapper<SurveySendAnswer> surveySendAnswerWrapper = Wrappers.<SurveySendAnswer>lambdaQuery()
                    .eq(SurveySendAnswer::getSurveySendId, surveySend.getId());
            surveySendAnswerService.remove(surveySendAnswerWrapper);
        }
        //保存量表答案
        List<SurveySendAnswer> surveySendAnswerList = pictureSurveySendDto.buildSurveySendAnswer(surveySend);
        log.info("量表患者答案：{}", surveySendAnswerList);
        surveySendAnswerService.saveBatch(surveySendAnswerList);
        Map<String, SurveySendAnswer> surveySendAnswerMap = surveySendAnswerList.stream().collect(Collectors.toMap(SurveySendAnswer::getAnswerDetail, x -> x));

        //回传相关信息
        pictureSurveySendDto.setId(surveySend.getId());
        pictureSurveySendDto.setSurveyName(surveySend.getSurveyName());
        List<FileDTO> pictureFileList = pictureSurveySendDto.getPictureFileList();
        for (FileDTO fileDTO : pictureFileList) {
            Long surveySendAnswerId = Optional.ofNullable(surveySendAnswerMap.get(fileDTO.getFilePath()))
                    .map(SurveySendAnswer::getId).orElse(null);
            fileDTO.setBusinessId(surveySendAnswerId);
        }
        log.info("回传图片量表信息:{}", pictureSurveySendDto);

        return pictureSurveySendDto;
    }

    @Override
    public void deletePictureSurvey(Long surveySendId) {
        //删除量表记录
        surveySendMapper.deleteById(surveySendId);
        //删除量表答案
        LambdaQueryWrapper<SurveySendAnswer> surveySendAnswerWrapper = Wrappers.<SurveySendAnswer>lambdaQuery()
                .eq(SurveySendAnswer::getSurveySendId, surveySendId);
        surveySendAnswerService.remove(surveySendAnswerWrapper);
    }
}
