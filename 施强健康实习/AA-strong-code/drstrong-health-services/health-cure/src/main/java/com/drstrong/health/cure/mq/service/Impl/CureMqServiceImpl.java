package com.drstrong.health.cure.mq.service.Impl;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.query.QueryWorkOrderReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.constant.ConsultConstant;
import com.drstrong.health.common.enums.UserTypeEnum;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.assistant.enums.SmsTemplateEnum;
import com.drstrong.health.assistant.model.request.SendSmsRequest;
import com.drstrong.health.assistant.model.request.smsTemplate.PatientTwoTemplateReq;
import com.drstrong.health.common.constant.DaWarningTipConstant;
import com.drstrong.health.common.constant.EffectiveScanConstant;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.dto.emr.PatientDiseaseDTO;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.im.PrescriptionWaitBuyAiAgentMessage;
import com.drstrong.health.common.im.System50ConsultMsg;
import com.drstrong.health.common.im.ConsultationMessage;
import com.drstrong.health.common.im.System50Msg;
import com.drstrong.health.common.im.SystemMessage;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.*;
import com.drstrong.health.common.mq.workOrder.business.SupplementMedicalRecordCreateMqMsg;
import com.drstrong.health.common.mq.workOrder.business.invalid.BizInvalidCommonMqMsg;
import com.drstrong.health.common.request.PatientDiseaseRequest;
import com.drstrong.health.common.vo.recom.SimpleRecomVO;
import com.drstrong.health.common.vo.tccc.PatientDoctorCallStatusVO;
import com.drstrong.health.cure.bo.old.NotifyBusinessPayBO;
import com.drstrong.health.cure.constants.BusinessConstant;
import com.drstrong.health.cure.constants.ConsultMsgConstant;
import com.drstrong.health.cure.dto.ConsultReservationMessageRequest;
import com.drstrong.health.cure.dto.CureReserveWorkOrderDTO;
import com.drstrong.health.cure.dto.LatestPrescriptionDoctorDTO;
import com.drstrong.health.cure.dto.request.CancelCureReserveRequest;
import com.drstrong.health.cure.dto.request.ReservedConfirmRequest;
import com.drstrong.health.cure.entity.BsUserInfoEntity;
import com.drstrong.health.cure.entity.ConsultReservationInfo;
import com.drstrong.health.cure.entity.CureConsult;
import com.drstrong.health.cure.entity.CureConsultOrder;
import com.drstrong.health.cure.entity.ef.EfEvaluation;
import com.drstrong.health.cure.entity.ev.EvRemind;
import com.drstrong.health.cure.entity.servicepack.CureReserveOrder;
import com.drstrong.health.cure.entity.servicepack.CureServiceBought;
import com.drstrong.health.cure.enums.*;
import com.drstrong.health.cure.feign.PatientFeign;
import com.drstrong.health.cure.feign.pro.FinanceFeignPlus;
import com.drstrong.health.cure.feign.pro.RecommendFeignPro;
import com.drstrong.health.cure.handler.PatientBacklogHandler;
import com.drstrong.health.cure.mapper.BsUserInfoMapper;
import com.drstrong.health.cure.mapper.CureReserveOrderMapper;
import com.drstrong.health.cure.mapper.CureServicePackMapper;
import com.drstrong.health.cure.mapper.ReConsultationReservationWriteOffRecordMapper;
import com.drstrong.health.cure.mq.service.CureMqService;
import com.drstrong.health.cure.plus.*;
import com.drstrong.health.cure.plus.BsPatientFeignPlus;
import com.drstrong.health.cure.plus.DoctorAssistantFeignPlus;
import com.drstrong.health.cure.plus.EmrFeignPlus;
import com.drstrong.health.cure.plus.ImServicePlus;
import com.drstrong.health.cure.plus.ImServicePlus;
import com.drstrong.health.cure.properties.ConsultProperties;
import com.drstrong.health.cure.properties.ConsultReservationProperties;
import com.drstrong.health.cure.service.*;
import com.drstrong.health.cure.service.cure.strategy.im.AbstractConsultReservationImStrategy;
import com.drstrong.health.cure.service.cure.strategy.im.ConsultReservationImStrategyFactory;
import com.drstrong.health.cure.service.handler.*;
import com.drstrong.health.cure.util.*;
import com.drstrong.health.cure.vo.consult.ConsultGroupInfoVO;
import com.drstrong.health.imapi.api.ImChatRecordApi;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.CmdMessageDTO;
import com.drstrong.health.imapi.domain.dto.CustomMessageAndExtDTO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.imapi.domain.dto.DirectedMessageDTO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.imapi.domain.vo.PrivateGroupVO;
import com.drstrong.health.message.tccc.response.CdrVO;
import com.drstrong.health.third.party.enums.LetaoBusinessCodeEnum;
import com.drstrong.health.third.party.model.letao.request.TaskCreateEventRequest;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.api.LeTaoUserFacade;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/7/29
 */
@Slf4j
@Service
public class CureMqServiceImpl implements CureMqService {

    @Autowired
    IEvRemindService iEvRemindService;

    @Autowired
    MqMessageHandler mqMessageHandler;

    @Autowired
    UserHandler userHandler;

    @Autowired
    ImMessageHandler imMessageHandler;

    @Autowired
    DoctorAssistantMqHandler doctorAssistantMqHandler;

    @Autowired
    CureReserveOrderMapper cureReserveOrderMapper;

    @Autowired
    ImServiceApi imServiceApi;

    @Autowired
    ConsultHandler consultHandler;

    @Autowired
    ICureConsultService iCureConsultService;

    @Autowired
    RefundHandler refundHandler;

    @Autowired
    ICureConsultOrderService iCureConsultOrderService;

    @Autowired
    private IEfEvaluationService efEvaluationService;

    @Autowired
    ICureServicePackOrderService cureServicePackOrderService;

    @Autowired
    CureServicePackMapper cureServicePackMapper;

    @Autowired
    BsUserInfoMapper bsUserInfoMapper;

    @Autowired
    RedisTemplate<String, Object> redisTemplate;

    @Autowired
    RecommendFeignPro recommendFeignPro;

    @Autowired
    EmrFeignPlus emrFeignPlus;

    @Autowired
    FinanceFeignPlus financeFeignPlus;

    @Autowired
    IReserveSourceRelationService sourceRelationService;

    @Value(value = "${health.cure.rocketmq.topic.service-pack-30days-reset-delay-msg}")
    private String thirtyDaysUpdateTimesLeftTopic;

    @Value("${health.cure.rocketmq.topic.remind-delay-msg}")
    private String remindDelayMsgTopic;

    @Value("${send official account.retry.interval.second:30}")
    private Integer sendOfficialAccountSecond;
    @Value("${send official account.retry.max:3}")
    private Integer sendOfficialAccountRetryMax;
    @Value("${rocketmq.health.cure.official.account.topic}")
    private String sendOfficialAccountTopic;

    @Autowired
    private PatientFeign patientFeign;

    @Autowired
    PatientFacade patientFacade;

    @Autowired
    private ImChatRecordApi imChatRecordApi;

    @Autowired
    private UcUserFacade ucUserFacade;

    @Autowired
    private ILeTaoService leTaoService;

    @Autowired
    private DoctorFacade doctorFacade;

    @Autowired
    ReConsultationReservationWriteOffRecordMapper reservationWriteOffRecordMapper;

    @Autowired
    ICureReserveOrderService cureReserveOrderService;

    private static final String LE_TAO_TASK_REMARK = "您有%s个患者预约于%s到%s进行复诊，请前去处理";

    @Resource
    private LeTaoUserFacade leTaoUserFacade;

    @Resource
    private DoctorAssistantFeignPlus doctorAssistantFeignPlus;

    @Resource
    private BsPatientFeignPlus bsPatientFeignPlus;

    @Resource
    private ImMsgSettingUtil imMsgSettingUtil;

    @Resource
    private ImServicePlus imServicePlus;

    @Resource
    private ConsultProperties consultProperties;

    @Value("${doctor.assistant.work.order.event.supplement.medicalRecord.topic}")
    private String supplementMedicalRecordTopic;

    @Value("${cure.sms.no.disturb.start.time}")
    private String cureSmsNoDisturbStartTime;

    @Value("${cure.sms.no.disturb.end.time}")
    private String cureSmsNoDisturbEndTime;

    @Value("${doctor.not.accept.after.flag:false}")
    private Boolean doctorNotAcceptAfter47hFlag;

    @Value("${cure.auto.confirm.text:这边给您设置%s的回访提醒，到时候回访您情况。有什么问题随时可以沟通。}")
    private String autoConfirmText;

    @Value(value = "${health.cure.rocketmq.topic.consult-24h-auto-close-delay-msg}")
    private String _24hAutoCloseConsultTopic;

    @Value("${health.cure.rocketmq.topic.doctor-accept-timeout-new}")
    private String _48hDoctorAcceptTimeOutTopicNew;

    @Value("${health.cure.rocketmq.topic.doctor_not_accept_consult_after_47h}")
    private String _47hDoctorNotAcceptTopic;

    @Resource
    private TcccServiceFeignPlus tcccServiceFeignPlus;

    @Resource
    private IConsultReservationInfoService consultReservationInfoService;

    @Resource
    private ConsultReservationImStrategyFactory imStrategyFactory;

    @Autowired
    private ConsultReservationProperties consultReservationProperties;

    @Resource
    private PatientBacklogHandler patientBacklogHandler;

    @Override
    public void remindEvent(ConsultRemindEventMqMsg msg) {
        log.info("start consume remind-event,ConsultMqMsg:[{}]", msg);
        if (msg == null) {
            log.error("remind-event:ConsultRemindMqMsg is null");
            return;
        }

        Date remindTime = msg.getRemindTime();
        if (remindTime == null) {
            log.error("remind-event:remindTime is null");
            return;
        }
        Long delaySeconds = msg.getDelaySeconds();
        if (delaySeconds == null) {
            log.error("remind-event:delaySeconds is null");
            return;
        }

        Long patientId = msg.getPatientId();
        Long doctorId = msg.getDoctorId();
        Integer remindType = msg.getRemindType();

        // 保存提醒记录
        EvRemind evRemind = EvRemind.builder()
                .remindTime(remindTime)
                .remindType(remindType)
                .ucDoctorId(doctorId)
                .ucPatientId(patientId)
                .sourceId(msg.getConsultId())
                .createdBy(msg.getCreateBy())
                .changedBy(msg.getCreateBy())
                .build();
        iEvRemindService.save(evRemind);

        UserHandler.NameVO nameVO = userHandler.getNameInfoByUcDoctorIdAndUcPatientId(doctorId, patientId);
        String doctorName = Optional.ofNullable(nameVO).map(UserHandler.NameVO::getDoctorName).orElse("");
        String patientName = Optional.ofNullable(nameVO).map(UserHandler.NameVO::getPatientName).orElse("");

        // 根据提醒时间，生成mq延时消息
        ConsultRemindMqMsg remindMqMsg = ConsultRemindMqMsg.builder()
                .remindId(evRemind.getId())
                .patientId(patientId)
                .doctorId(doctorId)
                .remindTime(remindTime)
                .doctorName(doctorName)
                .patientName(patientName)
                .build();
        mqMessageHandler.sendSelfDefineDelayMsg(remindDelayMsgTopic, null, delaySeconds, remindMqMsg);

        // 发送设置问诊提醒成功消息,医生拒诊设置的问诊提醒不需要发送此消息
        if (RemindTypeEnum.DA_SET_CONSULT_REMIND.getValue().equals(remindType)) {
            sendSetRemindSuccessMsg(remindTime, patientId, doctorId);
        }

        log.info("consume remind-event success,ConsultMqMsg:[{}]", msg);
    }

    @Override
    public void remindEventNew(ConsultRemindEventMqMsg msg) {
        log.info("start consume remind-event-new,ConsultMqMsg:[{}]", msg);
        if (msg == null) {
            log.error("remind-event-new:ConsultRemindMqMsg is null");
            return;
        }

        Date remindTime = msg.getRemindTime();
        if (remindTime == null) {
            log.error("remind-event-new:remindTime is null");
            return;
        }
        Long delaySeconds = msg.getDelaySeconds();
        if (delaySeconds == null) {
            log.error("remind-event-new:delaySeconds is null");
            return;
        }

        Long patientId = msg.getPatientId();
        Long doctorId = msg.getDoctorId();
        Integer remindType = msg.getRemindType();

        // 保存提醒记录
        EvRemind evRemind = EvRemind.builder()
                .remindTime(remindTime)
                .remindType(remindType)
                .ucDoctorId(doctorId)
                .ucPatientId(patientId)
                .sourceId(msg.getConsultId())
                .createdBy(msg.getCreateBy())
                .changedBy(msg.getCreateBy())
                .build();
        iEvRemindService.save(evRemind);

        DoctorVO doctorVO = userHandler.getDoctorInfoByUcDoctorId(doctorId);
        PatientVO patientVO = userHandler.getPatientInfoByUcDoctorIdAndUcPatientId(doctorId, patientId);

        // 根据提醒时间，生成mq延时消息
        ConsultRemindMqMsg remindMqMsg = ConsultRemindMqMsg.builder()
                .remindId(evRemind.getId())
                .patientId(patientId)
                .doctorId(doctorId)
                .remindTime(remindTime)
                .doctorName(doctorVO.getName())
                .patientName(StringUtils.isNotBlank(patientVO.getName()) ? patientVO.getName() : patientVO.getNickName())
                .build();
        mqMessageHandler.sendSelfDefineDelayMsg(remindDelayMsgTopic, null, delaySeconds, remindMqMsg);

        // 发送设置问诊提醒成功消息,医生拒诊设置的问诊提醒不需要发送此消息
        if (RemindTypeEnum.DA_SET_CONSULT_REMIND.getValue().equals(remindType)) {
            sendSetRemindSuccessMsg(remindTime, patientId, doctorId);
        }
        CureConsult cureConsult = iCureConsultService.getById(msg.getConsultId());
        if (ObjectUtil.equals(cureConsult.getConsultType(), ConsultTypeEnum.IMAGE_TEXT.getValue())) {
            // 为该医生生成【在线问诊】日程
            doctorAssistantMqHandler.generateOnlineConsultScheduleForDoctor(evRemind, patientVO, doctorVO.getId());
        }
        log.info("consume remind-event-new success,ConsultMqMsg:[{}]", msg);
    }

    @Override
    public void appointment2hNotContacted(DoctorAssistantMqMsg doctorAssistantMqMsg) {
        log.info("start consume topId_appointment_not_contacted,doctorAssistantMqMsg:[{}]", doctorAssistantMqMsg);
        //获取预约单（创建时间大于2H，且未联系）
        Wrapper<CureReserveOrder> patientWrapper = Wrappers.<CureReserveOrder>lambdaQuery()
                .eq(CureReserveOrder::getReserveSn, doctorAssistantMqMsg.getBusinessId())
                .eq(CureReserveOrder::getReserveState, ReserveStateEnum.TO_BE_CONTACTED.getValue())
                .gt(CureReserveOrder::getCreatedAt, DateUtil.offsetDay(new Date(), -2));
        CureReserveOrder cureReserveOrder = cureReserveOrderMapper.selectOne(patientWrapper);
        //存在此订单，创建工单
        if (BeanUtil.isNotEmpty(cureReserveOrder)) {
            CommonResponse<String> response = imServiceApi.getGroupIdByOwnerAndPatientId(cureReserveOrder.getUcDoctorId(), cureReserveOrder.getUcPatientId());
            if (StrUtil.isNotBlank(response.getData())) {
                //添加处方的医生和患者id
                doctorAssistantMqHandler.appointment2hNotContacted(cureReserveOrder.getUcDoctorId(), cureReserveOrder.getUcPatientId(), doctorAssistantMqMsg.getBusinessId(), response.getData());
                log.info("超过2h预约单未联系，待提醒BD: {}", doctorAssistantMqMsg);
            }
        }
    }

    @Override
    public void syncConsultTimes(ReduceConsultTimesMqMsg reduceConsultTimesMqMsg) {
        CureConsult cureConsult = iCureConsultService.getByConsultId(reduceConsultTimesMqMsg.getConsultId());
        /**
         * 1.取 reduceConsultTimesMqMsg.remainTimes 参数无法保证MQ到达的顺序,造成数据库数据不一致
         * 2.MQ 内每次取实时缓存的话,虽保证了数据一致性,但可能存在多次 cacheTimes == 1,造成 IM 消息发送多次
         */
        if (Objects.nonNull(reduceConsultTimesMqMsg.getSendImMsg()) && reduceConsultTimesMqMsg.getSendImMsg()) {
            //发送IM消息提醒
            sendGiftRemindMessage(cureConsult);
            return;
        }
        String existKey = RedisKeyGenerator.genConsultKey(cureConsult.getDoctorId(), cureConsult.getPatientId());
        Object cacheTimes = redisTemplate.opsForHash().get(existKey, ConsultConstant.CONSULT_REMAIN_TIMES_KEY);
        if (Objects.nonNull(cacheTimes)) {
            cureConsult.setRemainTimes(Long.parseLong(cacheTimes.toString()));
        } else {
            cureConsult.setRemainTimes(reduceConsultTimesMqMsg.getRemainTimes());
        }
        iCureConsultService.updateById(cureConsult);
        //消息透传(40015)
        sendRefreshConsultTimesCmdMessage(cureConsult.getId(), cureConsult.getGroupId(), cureConsult.getRemainTimes());
    }

    @Override
    public void triggerDoctorPhoneConsultTimer(DoctorPhoneConsultTimerMsg msg) {
        Boolean isLocked = redisTemplate.opsForValue().setIfAbsent(String.format("phone:consult:timer:lock:%s:%s", msg.getCureConsultId(), msg.getSessionId()), "1", 3L, TimeUnit.SECONDS);
        if (isLocked == null || !isLocked) {
            log.error("当前存在正在处理的请求，请勿重复提交");
            return;
        }
        //根据通话记录id查询本次记录
        CdrVO cdrVO = tcccServiceFeignPlus.getCdrById(msg.getCdrId());
        //在触发前已经挂断，直接返回
        if (StrUtil.isNotEmpty(cdrVO.getEndStatus())) {
            return;
        }
        CureConsult cureConsult = iCureConsultService.getById(msg.getCureConsultId());

        Long time = cureConsult.getRemainDuration() - msg.getCallTime();
        log.info("触发电话挂断，剩余时间:{},msg:{}", time, msg);
        //挂断电话
        tcccServiceFeignPlus.hangUpPhone(msg.getSessionId());
        //剩余时间为0
        cureConsult.setRemainDuration(0L);
        iCureConsultService.updateById(cureConsult);
        consultHandler.closeConsult(cureConsult.getId(), CloseConsultConditionEnum.AUTO_FINISHED_24H);
    }

    @Override
    public void consultReservationRemind(ConsultReservationInfoMqMsg msg) {
        Long consultId = msg.getConsultId();
        CureConsult cureConsult = iCureConsultService.getById(consultId);
        if (ObjectUtil.isNull(cureConsult)) {
            log.error("问诊信息不存在,consultId:{}", consultId);
            return;
        }
        ConsultReservationInfo reservationInfo = consultReservationInfoService.getByConsultId(consultId);
        if (ObjectUtil.isNull(reservationInfo)) {
            log.error("问诊预约信息不存在,consultId:{}", consultId);
            return;
        }
        Integer consultReservationEventType = msg.getConsultReservationEventType();
        if (ObjectUtil.equals(consultReservationEventType, ConsultReservationEventTypeEnum.UNCONFIRMED_TIMEOUT_REMINDER_TO_PATIENTS.getValue())) {
            //预约未确认，im提醒患者
            if (ObjectUtil.equals(cureConsult.getConsultStatus(), BusinessConstant.ConsultStatus.TO_BE_ACCEPTED) && ObjectUtil.equals(reservationInfo.getConfirmStatus(), 0)) {
                AbstractConsultReservationImStrategy strategy = imStrategyFactory.getStrategy(ConsultReservationEventTypeEnum.UNCONFIRMED_TIMEOUT_REMINDER_TO_PATIENTS);
                ConsultReservationMessageRequest request = ConsultReservationMessageRequest.builder()
                        .consult(cureConsult).reservationInfo(reservationInfo).fromUserId(ImAdminEnum.EM_ADMIN.getValue())
                        .eventTypeEnum(ConsultReservationEventTypeEnum.UNCONFIRMED_TIMEOUT_REMINDER_TO_PATIENTS)
                        .build();
                strategy.sendConsultReservationMessage(request);
            }
        } else if (ObjectUtil.equals(consultReservationEventType, ConsultReservationEventTypeEnum.NO_CALL_DUE_TO_TIMEOUT_REMINDER_TO_PATIENT.getValue())) {
            //超时未通话，提醒患者
            if (ObjectUtil.notEqual(cureConsult.getConsultStatus(), BusinessConstant.ConsultStatus.CONSULTING)) {
                log.info("非问诊中不推送提醒，consultId:{}", reservationInfo.getConsultId());
                return;
            }
            if (ObjectUtil.notEqual(msg.getConfirmRecordId(), reservationInfo.getConfirmRecordId())) {
                log.info("通话确认时间已变更不推送提醒，consultId:{}", reservationInfo.getConsultId());
                return;
            }
            PatientDoctorCallStatusVO callStatusVO = consultReservationInfoService.getPatientAndDoctorOnTheCall(reservationInfo.getConsultId(), reservationInfo.getUcPatientId(), reservationInfo.getUcDoctorId());
            if (BooleanUtil.isTrue(callStatusVO.getIsInCall()) || BooleanUtil.isTrue(callStatusVO.getValidCallRecords())) {
                return;
            }
            AbstractConsultReservationImStrategy strategy = imStrategyFactory.getStrategy(ConsultReservationEventTypeEnum.NO_CALL_DUE_TO_TIMEOUT_REMINDER_TO_PATIENT);
            ConsultReservationMessageRequest request = ConsultReservationMessageRequest.builder()
                    .consult(cureConsult).reservationInfo(reservationInfo).fromUserId(ImAdminEnum.EM_ADMIN.getValue())
                    .eventTypeEnum(ConsultReservationEventTypeEnum.NO_CALL_DUE_TO_TIMEOUT_REMINDER_TO_PATIENT)
                    .build();
            strategy.sendConsultReservationMessage(request);
        }else if (ObjectUtil.equals(consultReservationEventType, ConsultReservationEventTypeEnum.UNCONFIRMED_TIMEOUT_REMINDER_TO_PATIENTS_VIDEO.getValue())) {
            //预约未确认，im提醒患者
            if (ObjectUtil.equals(cureConsult.getConsultStatus(), BusinessConstant.ConsultStatus.TO_BE_ACCEPTED) && ObjectUtil.equals(reservationInfo.getConfirmStatus(), 0)) {
                AbstractConsultReservationImStrategy strategy = imStrategyFactory.getStrategy(ConsultReservationEventTypeEnum.UNCONFIRMED_TIMEOUT_REMINDER_TO_PATIENTS_VIDEO);
                ConsultReservationMessageRequest request = ConsultReservationMessageRequest.builder()
                        .consult(cureConsult).reservationInfo(reservationInfo).fromUserId(ImAdminEnum.EM_ADMIN.getValue())
                        .eventTypeEnum(ConsultReservationEventTypeEnum.UNCONFIRMED_TIMEOUT_REMINDER_TO_PATIENTS_VIDEO)
                        .build();
                strategy.sendConsultReservationMessage(request);
            }
        } else if (ObjectUtil.equals(consultReservationEventType, ConsultReservationEventTypeEnum.NO_VIDEO_CALL_DUE_TO_TIMEOUT_REMINDER_TO_PATIENT.getValue())) {
            //超时未通话，提醒患者
            if (ObjectUtil.notEqual(cureConsult.getConsultStatus(), BusinessConstant.ConsultStatus.CONSULTING)) {
                log.info("非问诊中不推送提醒，consultId:{}", reservationInfo.getConsultId());
                return;
            }
            if (ObjectUtil.notEqual(msg.getConfirmRecordId(), reservationInfo.getConfirmRecordId())) {
                log.info("通话确认时间已变更不推送提醒，consultId:{}", reservationInfo.getConsultId());
                return;
            }
            PatientDoctorCallStatusVO callStatusVO = consultReservationInfoService.getPatientAndDoctorOnTheCall(reservationInfo.getConsultId(), reservationInfo.getUcPatientId(), reservationInfo.getUcDoctorId());
            if (BooleanUtil.isTrue(callStatusVO.getIsInCall()) || BooleanUtil.isTrue(callStatusVO.getValidCallRecords())) {
                return;
            }
            AbstractConsultReservationImStrategy strategy = imStrategyFactory.getStrategy(ConsultReservationEventTypeEnum.NO_VIDEO_CALL_DUE_TO_TIMEOUT_REMINDER_TO_PATIENT);
            ConsultReservationMessageRequest request = ConsultReservationMessageRequest.builder()
                    .consult(cureConsult).reservationInfo(reservationInfo).fromUserId(ImAdminEnum.EM_ADMIN.getValue())
                    .eventTypeEnum(ConsultReservationEventTypeEnum.NO_VIDEO_CALL_DUE_TO_TIMEOUT_REMINDER_TO_PATIENT)
                    .build();
            strategy.sendConsultReservationMessage(request);
        } else {
            log.error("不支持的事件类型,eventType:{}", consultReservationEventType);
            return;
        }
    }

    private void sendRefreshConsultTimesCmdMessage(Long cureConsultId, String groupId, Long remainTimes) {
        CmdMessageDTO cmdMessageDTO = new CmdMessageDTO();
        cmdMessageDTO.setChatType("chatgroups");
        cmdMessageDTO.setTo(groupId);
        cmdMessageDTO.setAction(MsgTypeEnum.CMD_REFRESH_CONSULT_TIMES.getBusinessType());
        Map<String, Object> data = Maps.newHashMap();
        data.put("type", 0);
        data.put("consultId", cureConsultId);
        data.put("remainTimes", remainTimes);
        cmdMessageDTO.setData(data);
        imServicePlus.sendCmdMessage(cmdMessageDTO);
    }

    @Override
    public void consult24hAutoClose(ConsultCureMqMsg consultCureMqMsg) {
        log.info("start consume consult-24h-auto-close-delay-msg,ConsultMqMsg:[{}]", consultCureMqMsg);
        if (consultCureMqMsg == null) {
            log.error("consult-24h-auto-close:consultMqMsg is null");
            return;
        }
        Long consultId = consultCureMqMsg.getConsultId();
        CureConsult cureConsult = iCureConsultService.getById(consultId);
        if (Objects.equals(cureConsult, null)) {
            log.error("consume consult-24h-auto-close message,consult not exist,consultId;[{}]", consultId);
            return;
        }
        // 只处理状态是【问诊中】的问诊
        Integer consultStatus = cureConsult.getConsultStatus();
        if (consultStatus == BusinessConstant.ConsultStatus.CONSULTING) {
            if (ObjectUtil.equals(cureConsult.getConsultType(), ConsultTypeEnum.IMAGE_TEXT.getValue()) && cureConsult.getEndTime().getYear() != 1970) {
                Long delaySeconds = (cureConsult.getEndTime().getTime() - System.currentTimeMillis()) / 1000;
                if (delaySeconds > 0L) {
                    ConsultCureMqMsg mqMsg = ConsultCureMqMsg.builder()
                            .confirmRecordId(consultCureMqMsg.getConfirmRecordId()).consultId(consultCureMqMsg.getConsultId()).doctorId(consultCureMqMsg.getDoctorId()).build();
                    mqMessageHandler.sendSelfDefineDelayMsg(_24hAutoCloseConsultTopic, null, delaySeconds, mqMsg);
                    log.info("invoke consult24hAutoClose,延迟关闭问诊,consultId:{},delaySeconds:{}", consultId, delaySeconds);
                    return;
                }
            } else if (ObjectUtil.equals(cureConsult.getConsultType(), ConsultTypeEnum.PHONE_CONSULT.getValue()) || ObjectUtil.equals(cureConsult.getConsultType(), ConsultTypeEnum.AUDIO_VIDEO.getValue())) {
                Long confirmRecordId = consultCureMqMsg.getConfirmRecordId();
                ConsultReservationInfo reservationInfo = consultReservationInfoService.getByConsultId(consultId);
                if (ObjectUtil.notEqual(confirmRecordId, reservationInfo.getConfirmRecordId())) {
                    log.info("电话咨询时间已被修改，不处理当前关闭问诊mq，consultCureMqMsg:{}", JSONUtil.toJsonStr(consultCureMqMsg));
                    return;
                }
            }
            //自动关闭问诊
            consultHandler.closeConsult(consultId, CloseConsultConditionEnum.AUTO_FINISHED_24H);
            log.info("consume consult-24h-auto-close-delay-msg success,ConsultMqMsg:[{}]", consultCureMqMsg);
        } else {
            log.warn("consume consult-24h-auto-close message,但是问诊是非【问诊中】状态，不再处理，consultId:[{}], consultStatus:[{}]", consultId, consultStatus);
        }
    }

    @Override
    public void doctor60mNoReply(ConsultCureMqMsg consultCureMqMsg) {
        log.info("start consume topic_doctor_60m_no_reply,ConsultMqMsg:[{}]", consultCureMqMsg);
        if (consultCureMqMsg == null) {
            log.error("topic_doctor_60m_no_reply:consultMqMsg is null");
            return;
        }
        Long consultId = consultCureMqMsg.getConsultId();
        CureConsult cureConsult = iCureConsultService.getById(consultId);
        if (cureConsult == null) {
            log.error("consume topic_doctor_60m_no_reply message,consult not exist,consultId:[{}]", consultId);
            return;
        }

        // 只处理状态是【问诊中】的问诊
        Integer consultStatus = cureConsult.getConsultStatus();
        if (consultStatus != BusinessConstant.ConsultStatus.CONSULTING) {
            log.warn("consume topic_doctor_60m_no_reply message,但是问诊是非【问诊中】状态，不再处理，consultId:[{}], consultStatus:[{}]", consultId, consultStatus);
            return;
        }
        String groupId = cureConsult.getGroupId();

        //查询当前问诊，医生是否有给患者发送消息
        Boolean hasReply = true;
        Date startTime = cureConsult.getStartTime();
        log.info("topic_doctor_60m_no_reply调用im服务，consultId:[{}],查看医生是否响应患者，参数：groupId:[{}],consultStartTime:[{}]", consultId, groupId, startTime);
        CommonResponse<Boolean> commonResponse = imServiceApi.doctorStartCure(groupId, startTime.getTime());
        log.info("topic_doctor_60m_no_reply调用im服务，查看医生是否响应患者，返回值：[{}]", commonResponse);
        if (commonResponse != null && commonResponse.isSuccess()) {
            hasReply = commonResponse.getData();
        }

        if (Boolean.TRUE.equals(hasReply)) {
            // 医生已经回复患者不再处理
            return;
        }

        Long doctorId = cureConsult.getDoctorId();
        Integer free = cureConsult.getFree();

        if (cureConsult.getCreatorType().equals(BusinessConstant.CreatorType.DOCTOR)) {
            // 发送医生未响应消息
            String contentStr = PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-no-replay");
            SystemMessage systemMessage = SystemMessage.builder().content(contentStr).build();
            //这里发送者不能用医生，如果是医生可能会患者的退费流程
            imMessageHandler.sendCustomMessageToGroupByAdmin(groupId, MsgTypeEnum.DOCTOR_NOT_REPLY_AFTER_PATIENT_PAID.getBusinessType(), systemMessage);
        } else {
            System50Msg system50Msg = new System50Msg();
            String toPatient = "";
            String toDoctor = "";
            String toBd = "";
            system50Msg.setToPatient("");
            system50Msg.setToDa("");
            String ext = userHandler.getDoctorInfoJsonStringByUcDoctorId(doctorId);
            system50Msg.setExt(ext);
            if (free == BusinessConstant.IsFree.NO_FREE) {
                toPatient = PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-accept-consult-but-1h-no-reply.patient");
                toDoctor = PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-accept-consult-but-1h-no-reply.doctor");
                toBd = PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-accept-consult-but-1h-no-reply.bd");
                system50Msg.setToPatient(toPatient);
                system50Msg.setToDoctor(toDoctor);
                system50Msg.setToBd(toBd);
//                imMessageHandler.sendCustomMessageToGroupByAdmin(groupId, MsgTypeEnum.DOCTOR_ACCEPT_CONSULT_BUT_1H_NO_REPLY.getBusinessType(), system50Msg);
            } else {
                toPatient = PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-accept-free-consult-but-1h-no-reply.patient");
                toDoctor = PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-accept-free-consult-but-1h-no-reply.doctor");
                toBd = PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-accept-free-consult-but-1h-no-reply.bd");
                system50Msg.setToPatient(toPatient);
                system50Msg.setToDoctor(toDoctor);
                system50Msg.setToBd(toBd);
//                imMessageHandler.sendCustomMessageToGroupByAdmin(groupId, MsgTypeEnum.DOCTOR_ACCEPT_FREE_CONSULT_BUT_1H_NO_REPLY.getBusinessType(), system50Msg);
            }
        }
        log.info("consume topic_doctor_60m_no_reply success,ConsultMqMsg:[{}]", consultCureMqMsg);
    }

    @Override
    public void doctor60mNotReplyConsult(DoctorAssistantMqMsg doctorAssistantMqMsg) {
        log.info("start consume topId_doctor_assistant_work_order,doctorAssistantMqMsg:[{}]", doctorAssistantMqMsg);
        //获取问诊状态
        CureConsult consult = iCureConsultService.getById(Long.valueOf(doctorAssistantMqMsg.getBusinessId()));
        Integer consultStatus = -1;
        if (consult != null) {
            consultStatus = consult.getConsultStatus();
        }
        if (Objects.equals(consultStatus, BusinessConstant.ConsultStatus.TO_BE_ACCEPTED)) {
            log.info("consultStatus为:{}", consultStatus);
            //延时消息到期如果未接诊则发送MQ生成工单
            doctorAssistantMqHandler.doctorRefuseConsultGenerateOrder(doctorAssistantMqMsg);
        }
    }

    @Override
    public void doctor60mNotReplyConsultToDa(CureNoReceptionMqMsg msg) {
        log.info("start consume topId_doctor_assistant_work_order (doctor-assistant) ,cureNoReceptionMqMsg:[{}]", msg);
        if (Objects.isNull(msg) || Objects.isNull(msg.getConsultId()) || Objects.isNull(msg.getUcDoctorId()) || Objects.isNull(msg.getGroupId())) {
            log.error("1小时未接诊 触发健管工单消息体为空");
            return;
        }
        CureConsult consult = iCureConsultService.getById(msg.getConsultId());
        if (Objects.isNull(consult)) {
            log.error("问诊为空,param:{}", JSONObject.toJSONString(msg));
            return;
        }
        if (Objects.equals(ConsultStatusEnum.TO_ACCEPT.getValue(), consult.getConsultStatus()) || Objects.equals(ConsultStatusEnum.DOCTOR_CANCELED.getValue(), consult.getConsultStatus())) {
            log.info("医生1小时未接诊或拒诊,生成健管的问诊待接诊工单,param:{},consult:{}", JSONObject.toJSONString(msg), JSONObject.toJSONString(consult));
            ToBeReceivedCreateEventMqMsg toBeReceivedCreateEventMqMsg = new ToBeReceivedCreateEventMqMsg();
            toBeReceivedCreateEventMqMsg.setUcPatientId(consult.getPatientId());
            toBeReceivedCreateEventMqMsg.setUcDoctorId(consult.getDoctorId());
            toBeReceivedCreateEventMqMsg.setConsultId(consult.getId());
            toBeReceivedCreateEventMqMsg.setFreeType(consult.getFree());
            doctorAssistantMqHandler.doctorRefuseConsultGenerateOrderToDa(toBeReceivedCreateEventMqMsg);
        } else {
            log.info("医生未处于未接诊状态 不生成工单");
        }
    }

    @Override
    public void doctorAcceptTimeout(ConsultCureMqMsg consultCureMqMsg) {
        log.info("start consume topic_doctor_accept_timeout,ConsultMqMsg:[{}]", consultCureMqMsg);
        if (consultCureMqMsg == null) {
            log.error("topic_doctor_accept_timeout:consultMqMsg is null");
            return;
        }
        Long consultId = consultCureMqMsg.getConsultId();
        CureConsult cureConsult = iCureConsultService.getById(consultId);
        if (cureConsult == null) {
            log.error("consume topic_doctor_accept_timeout message,consult not exist,consultId:[{}]", consultId);
            return;
        }
        // 只处理状态是【待接诊】的问诊
        Integer consultStatus = cureConsult.getConsultStatus();
        if (consultStatus != BusinessConstant.ConsultStatus.TO_BE_ACCEPTED) {
            log.warn("consume topic_doctor_accept_timeout message,但是问诊是非【待接诊】状态，不再处理，consultId:[{}],consultStatus:[{}]", consultId, consultStatus);
            return;
        }

        try {
            BizInvalidCommonMqMsg message = new BizInvalidCommonMqMsg();
            message.setWorkOrderInvalidReason(WorkOrderConstant.WorkOrderInvalidReason.CURE_CONSULT_OVER_TIME);
            message.setUcPatientId(cureConsult.getPatientId());
            message.setUcDoctorId(cureConsult.getDoctorId());
            message.setCureConsultId(cureConsult.getId());
            if (ObjectUtil.equals(cureConsult.getConsultType(), ConsultTypeEnum.IMAGE_TEXT.getValue())) {
                message.setWorkOrderBusinessType(WorkOrderBusinessTypeEnum.WAIT_RECEIVE.getCode());
            } else if (ObjectUtil.equals(cureConsult.getConsultType(), ConsultTypeEnum.PHONE_CONSULT.getValue())) {
                message.setWorkOrderBusinessType(WorkOrderBusinessTypeEnum.PHONE_CONSULT_WAIT_RECEIVE.getCode());
            }
            log.info("问诊单超过48小时 失效待接诊工单：message={}", JSON.toJSONString(message));
            doctorAssistantFeignPlus.commonInvalidWorkOrderV2(message);
        } catch (Exception e) {
            log.error("问诊单超过48小时 失效待接诊工单,处理失效待接诊工单失败", e);
        }

        // 更新问诊状态和结束时间
        Wrapper<CureConsult> consultUpdateWrapper = Wrappers.<CureConsult>lambdaUpdate()
                .set(CureConsult::getConsultStatus, BusinessConstant.ConsultStatus.DOCTOR_ACCEPT_TIMEOUT_FINISHED)
                .set(CureConsult::getEndTime, new Date())
                .eq(CureConsult::getId, consultId)
                .eq(CureConsult::getConsultStatus, BusinessConstant.ConsultStatus.TO_BE_ACCEPTED);
        boolean update = iCureConsultService.update(consultUpdateWrapper);
        if (!update) {
            log.error("topic_doctor_accept_timeout,更新失败，consultId=[{}],consultStatus=[{}]", consultId, consultStatus);
            return;
        }
        String groupId = cureConsult.getGroupId();
        Long patientId = cureConsult.getPatientId();
        Long doctorId = cureConsult.getDoctorId();
        Integer free = cureConsult.getFree();

        // 发送系统消息
        sendSystemMsgToGroup(groupId, patientId, doctorId, free, cureConsult.getConsultType());

        // 付费问诊，退费
        if (BusinessConstant.IsFree.NO_FREE == free) {
            Wrapper<CureConsultOrder> eq = Wrappers.<CureConsultOrder>lambdaQuery()
                    .eq(CureConsultOrder::getConsultId, consultId)
                    .eq(CureConsultOrder::getPayStatus, BusinessConstant.PayStatus.SUCCEED)
                    .eq(CureConsultOrder::getOrderType, 0);
            List<CureConsultOrder> cureConsultOrderList = iCureConsultOrderService.getBaseMapper().selectList(eq);
            if (CollectionUtil.isNotEmpty(cureConsultOrderList)) {
                for (CureConsultOrder consultOrder : cureConsultOrderList) {
                    Integer refundFee = consultOrder.getShouldPayAmount() - consultOrder.getDiscountAmount();
                    refundHandler.refund(consultOrder.getOrderNo(), refundFee);
                }
            }

            // 医生助手da工单：作废 医生1小时未接付费问诊工单
            doctorAssistantMqHandler.invalidDoctor1hNotAcceptConsultForPatientPaidConsult(doctorId, patientId, consultId, groupId);
            // 医生拒绝付费问诊工单
            doctorAssistantMqHandler.doctorRejectConsultWhenPatientPaidConsult(doctorId, patientId, consultId, groupId);
        } else {
            // 医生助手da工单：作废 医生1小时未接免费问诊工单
            doctorAssistantMqHandler.invalidDoctor1hNotAcceptConsultWhenPatientStartFreeConsult(doctorId, patientId, consultId, groupId);
            // 医生拒绝免费问诊工单
            doctorAssistantMqHandler.doctorRejectConsultWhenPatientStartFreeConsult(doctorId, patientId, consultId, groupId);
        }
        doctorAssistantMqHandler.sendToBeReceivedInvalidEvent(doctorId, patientId, WorkOrderConstant.AutoCompleteReason.RECEIVED_DOCTOR_ACCEPT_TIMEOUT);
        // 患者禁言
        log.info("topic_doctor_accept_timeout调用im服务禁言，参数：consultId:[{}],patientId：[{}]，groupId：[{}]", consultId, patientId, groupId);
        CommonResponse<Void> voidCommonResponse = imServiceApi.blockUserSendMsgToGroup(patientId, groupId);
        log.info("topic_doctor_accept_timeout调用im服务禁言，返回值：[{}]", voidCommonResponse);

        //清除redis中问诊信息
        String existKey = ObjectUtil.equals(cureConsult.getConsultType(), ConsultTypeEnum.IMAGE_TEXT.getValue()) ?
                RedisKeyGenerator.genConsultKey(doctorId, patientId) : RedisKeyGenerator.genNewConsultKey(doctorId, patientId, cureConsult.getConsultType());
        redisTemplate.delete(existKey);
        log.info("consume topic_doctor_accept_timeout success,ConsultMqMsg:[{}]", consultCureMqMsg);
    }


    @Override
    public void doctorAcceptTimeoutNew(ConsultCureMqMsg consultCureMqMsg) {
        log.info("start consume topic_doctor_accept_timeout_new,ConsultMqMsg:[{}]", consultCureMqMsg);
        if (consultCureMqMsg == null) {
            log.error("topic_doctor_accept_timeout_new:consultMqMsg is null");
            return;
        }
        Long consultId = consultCureMqMsg.getConsultId();
        CureConsult cureConsult = iCureConsultService.getById(consultId);
        if (cureConsult == null) {
            log.error("consume topic_doctor_accept_timeout_new message,consult not exist,consultId:[{}]", consultId);
            return;
        }
        // 只处理状态是【待接诊】的问诊
        Integer consultStatus = cureConsult.getConsultStatus();
        if (consultStatus != BusinessConstant.ConsultStatus.TO_BE_ACCEPTED) {
            log.warn("consume topic_doctor_accept_timeout_new message,但是问诊是非【待接诊】状态，不再处理，consultId:[{}],consultStatus:[{}]", consultId, consultStatus);
            return;
        }
        if (ObjectUtil.equals(cureConsult.getConsultType(), ConsultTypeEnum.IMAGE_TEXT.getValue())) {
            /**
             * 判断问诊开始时间和当前时间是否间隔48小时,不是则重新发送延迟MQ
             * 考虑场景: 付费咨询中患者第二次续费咨询时已重置48小时延迟时间
             */
            Long intervalTime = ((cureConsult.getStartTime().getTime() + 48 * 60 * 60 * 1000) - System.currentTimeMillis()) / 1000;
            if (intervalTime > 0L) {
                //判断是否存在二次续费操作
                int payCount = iCureConsultOrderService.count(new LambdaQueryWrapper<CureConsultOrder>()
                        .eq(CureConsultOrder::getConsultId, consultCureMqMsg.getConsultId())
                        .eq(CureConsultOrder::getPayStatus, BusinessConstant.PayStatus.SUCCEED));
                if (payCount >= 2) {
                    mqMessageHandler.sendSelfDefineDelayMsg(_48hDoctorAcceptTimeOutTopicNew, null, intervalTime, ConsultCureMqMsg.builder()
                            .consultId(consultCureMqMsg.getConsultId())
                            .doctorId(consultCureMqMsg.getDoctorId())
                            .build());
                    log.info("重新发送延迟MQ,JSON.toJSON:{}", consultCureMqMsg);
                    return;
                }
            }
        }

        try {
            BizInvalidCommonMqMsg message = new BizInvalidCommonMqMsg();
            if (ObjectUtil.equals(cureConsult.getConsultType(), ConsultTypeEnum.IMAGE_TEXT.getValue())) {
                message.setWorkOrderInvalidReason(WorkOrderConstant.WorkOrderInvalidReason.CURE_CONSULT_OVER_TIME);
                message.setWorkOrderBusinessType(WorkOrderBusinessTypeEnum.WAIT_RECEIVE.getCode());
            } else if (ObjectUtil.equals(cureConsult.getConsultType(), ConsultTypeEnum.PHONE_CONSULT.getValue())) {
                message.setWorkOrderInvalidReason(WorkOrderConstant.WorkOrderInvalidReason.CURE_CONSULT_OVER_TIME_24H);
                message.setWorkOrderBusinessType(WorkOrderBusinessTypeEnum.PHONE_CONSULT_WAIT_RECEIVE.getCode());
            } else if (ObjectUtil.equals(cureConsult.getConsultType(), ConsultTypeEnum.AUDIO_VIDEO.getValue())) {
                message.setWorkOrderInvalidReason(WorkOrderConstant.WorkOrderInvalidReason.CURE_CONSULT_OVER_TIME_24H);
                message.setWorkOrderBusinessType(WorkOrderBusinessTypeEnum.PHONE_CONSULT_WAIT_RECEIVE.getCode());
            }
            message.setUcPatientId(cureConsult.getPatientId());
            message.setUcDoctorId(cureConsult.getDoctorId());
            message.setCureConsultId(cureConsult.getId());
            log.info("问诊单超过48小时 失效待接诊工单：message={}", JSON.toJSONString(message));
            doctorAssistantFeignPlus.commonInvalidWorkOrderV2(message);
        } catch (Exception e) {
            log.error("问诊单超过48小时 失效待接诊工单,处理失效待接诊工单失败", e);
        }

        // 更新问诊状态和结束时间
        Wrapper<CureConsult> consultUpdateWrapper = Wrappers.<CureConsult>lambdaUpdate()
                .set(CureConsult::getConsultStatus, BusinessConstant.ConsultStatus.DOCTOR_ACCEPT_TIMEOUT_FINISHED)
                .set(CureConsult::getEndTime, new Date())
                .eq(CureConsult::getId, consultId)
                .eq(CureConsult::getConsultStatus, BusinessConstant.ConsultStatus.TO_BE_ACCEPTED);
        boolean update = iCureConsultService.update(consultUpdateWrapper);
        if (!update) {
            log.error("topic_doctor_accept_timeout_new,更新失败，consultId=[{}],consultStatus=[{}]", consultId, consultStatus);
            return;
        }
        String groupId = cureConsult.getGroupId();
        Long patientId = cureConsult.getPatientId();
        Long doctorId = cureConsult.getDoctorId();
        Integer free = cureConsult.getFree();

        // 付费问诊，退费
        if (BusinessConstant.IsFree.NO_FREE == free) {
            Wrapper<CureConsultOrder> eq = Wrappers.<CureConsultOrder>lambdaQuery()
                    .eq(CureConsultOrder::getConsultId, consultId)
                    .eq(CureConsultOrder::getOrderType, 0)
                    .eq(CureConsultOrder::getPayStatus, BusinessConstant.PayStatus.SUCCEED);
            List<CureConsultOrder> cureConsultOrderList = iCureConsultOrderService.getBaseMapper().selectList(eq);
            if (CollUtil.isNotEmpty(cureConsultOrderList)) {
                for (CureConsultOrder cureConsultOrder : cureConsultOrderList) {
                    Integer refundFee = cureConsultOrder.getShouldPayAmount() - cureConsultOrder.getDiscountAmount();
                    refundHandler.refund(cureConsultOrder.getOrderNo(), refundFee);
                }
            }
            if (ObjectUtil.equals(cureConsult.getConsultType(), ConsultTypeEnum.IMAGE_TEXT.getValue())) {
                // 医生助手da工单：作废 医生1小时未接付费问诊工单
                doctorAssistantMqHandler.invalidDoctor1hNotAcceptConsultForPatientPaidConsult(doctorId, patientId, consultId, groupId);
                // 医生拒绝付费问诊工单
                doctorAssistantMqHandler.doctorRejectConsultWhenPatientPaidConsult(doctorId, patientId, consultId, groupId);
            }
        } else {
            if (ObjectUtil.equals(cureConsult.getConsultType(), ConsultTypeEnum.IMAGE_TEXT.getValue())) {
                // 医生助手da工单：作废 医生1小时未接免费问诊工单
                doctorAssistantMqHandler.invalidDoctor1hNotAcceptConsultWhenPatientStartFreeConsult(doctorId, patientId, consultId, groupId);
                // 医生拒绝免费问诊工单
                doctorAssistantMqHandler.doctorRejectConsultWhenPatientStartFreeConsult(doctorId, patientId, consultId, groupId);
            }
        }
        doctorAssistantMqHandler.sendToBeReceivedInvalidEvent(doctorId, patientId, WorkOrderConstant.AutoCompleteReason.RECEIVED_DOCTOR_ACCEPT_TIMEOUT);
        if (ObjectUtil.equals(cureConsult.getConsultType(), ConsultTypeEnum.IMAGE_TEXT.getValue())) {
            // 患者禁言
            log.info("topic_doctor_accept_timeout_new调用im服务禁言，参数：consultId:[{}],patientId：[{}]，groupId：[{}]", consultId, patientId, groupId);
            CommonResponse<Void> voidCommonResponse = imServiceApi.blockUserSendMsgToGroup(patientId, groupId);
            log.info("topic_doctor_accept_timeout_new调用im服务禁言，返回值：[{}]", voidCommonResponse);

        }
        // 发送系统消息
        sendSystemMsgToGroup(groupId, patientId, doctorId, free, cureConsult.getConsultType());
        //清除redis中问诊信息
        String existKey = ObjectUtil.equals(cureConsult.getConsultType(), ConsultTypeEnum.IMAGE_TEXT.getValue()) ? RedisKeyGenerator.genConsultKey(doctorId, patientId) : RedisKeyGenerator.genNewConsultKey(doctorId, patientId, cureConsult.getConsultType());
        redisTemplate.delete(existKey);

        //自动失效【医生待接诊】代办
        doctorAssistantMqHandler.expireDoctorAcceptConsultBacklog(consultId);

        if (ObjectUtil.equals(cureConsult.getConsultType(), ConsultTypeEnum.AUDIO_VIDEO.getValue())) {
            patientBacklogHandler.sendCompleteOrInvalidPatientBacklogMq(PatientBacklogBusinessTypeEnum.VIDEO_CONSULT.getValue(),
                    PatientBacklogOperationEnum.EXPIRE_VIDEO_CONSULT.getValue(), String.valueOf(consultId));
        }

        log.info("consume topic_doctor_accept_timeout_new success,ConsultMqMsg:[{}]", consultCureMqMsg);
    }

    @Override
    public void doctorNotAcceptAfter47h(ConsultCureMqMsg consultCureMqMsg) {
        log.info("start consume doctor_not_accept_consult_after_47h,ConsultMqMsg:[{}]", consultCureMqMsg);
        if (consultCureMqMsg == null) {
            log.error("doctor_not_accept_consult_after_47h:consultMqMsg is null");
            return;
        }
        if (Objects.equals(Boolean.FALSE, doctorNotAcceptAfter47hFlag)) {
            log.info("医生47h未接诊消息提醒开关未打开，不处理，参数为：{}", JSONUtil.toJsonStr(consultCureMqMsg));
            return;
        }

        Long consultId = consultCureMqMsg.getConsultId();
        CureConsult cureConsult = iCureConsultService.getById(consultId);
        if (cureConsult == null) {
            log.error("consume doctor_not_accept_consult_after_47h message,consult not exist, consultId:[{}]", consultId);
            return;
        }

        // 只处理状态是【待接诊】的问诊
        Integer consultStatus = cureConsult.getConsultStatus();
        if (consultStatus != BusinessConstant.ConsultStatus.TO_BE_ACCEPTED) {
            log.warn("consume doctor_not_accept_consult_after_47h message,但是问诊是非【待接诊】状态，不再处理，consultId:[{}] consultStatus:[{}]", consultId, consultStatus);
            return;
        }
        /**
         * 判断问诊开始时间和当前时间是否间隔47小时,不是则重新发送延迟MQ
         * 考虑场景: 付费咨询中患者第二次续费咨询时已重置48小时延迟时间
         */
        Long intervalTime = ((cureConsult.getStartTime().getTime() + 47 * 60 * 60 * 1000) - System.currentTimeMillis()) / 1000;
        if (intervalTime > 0L) {
            //判断是否存在二次续费操作
            int payCount = iCureConsultOrderService.count(new LambdaQueryWrapper<CureConsultOrder>()
                    .eq(CureConsultOrder::getConsultId, consultCureMqMsg.getConsultId())
                    .eq(CureConsultOrder::getPayStatus, BusinessConstant.PayStatus.SUCCEED));
            if (payCount >= 2) {
                mqMessageHandler.sendSelfDefineDelayMsg(_47hDoctorNotAcceptTopic, null, intervalTime, ConsultCureMqMsg.builder()
                        .consultId(consultCureMqMsg.getConsultId())
                        .doctorId(consultCureMqMsg.getDoctorId())
                        .build());
                log.info("重新发送延迟MQ,JSON.toJSON:{}", consultCureMqMsg);
                return;
            }
        }

        Long patientId = cureConsult.getPatientId();
        Integer free = cureConsult.getFree();
        String groupId = cureConsult.getGroupId();
        Long doctorId = cureConsult.getDoctorId();

        UserHandler.NameVO nameVO = userHandler.getNameInfoByUcDoctorIdAndUcPatientId(doctorId, patientId);
        String doctorName = nameVO.getDoctorName();
        String patientName = nameVO.getPatientName();
        System50Msg system50Msg = new System50Msg();
        String toBd = "";
        String toDoctor = "";
        system50Msg.setToPatient("");
        system50Msg.setToDa("");
        String ext = userHandler.getDoctorInfoJsonStringByUcDoctorId(doctorId);
        system50Msg.setExt(ext);
        if (free == BusinessConstant.IsFree.NO_FREE) {
            toDoctor = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor_not_accept_consult_after_47h.doctor"), doctorName, patientName);
            toBd = PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor_not_accept_consult_after_47h.bd");
            system50Msg.setToDoctor(toDoctor);
            system50Msg.setToBd(toBd);
            Map<String, Object> bodyMap = JacksonUtils.beanToMap(system50Msg);
            Map<String, Object> settingBodyMap = imMsgSettingUtil.loadingImSettingBodyMap(ImMsgSettingUtil.ConfigType.CLOSE_CONSULT);
            bodyMap.putAll(settingBodyMap);
            CustomMessageAndExtDTO customMessageAndExtDTO = CustomMessageAndExtDTO.builder()
                    .groupId(groupId)
                    .msgType(String.valueOf(MsgTypeEnum.DOCTOR_NOT_ACCEPT_CONSULT_AFTER_47H.getBusinessType()))
                    .bodyMap(bodyMap)
                    .extMap(imMsgSettingUtil.buildImSettingExtMap(ImMsgSettingUtil.ConfigType.CLOSE_CONSULT))
                    .build();
            imMessageHandler.sendCustomMessageAndExtToGroupByAdmin(customMessageAndExtDTO);
        } else {
            toDoctor = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor_not_accept_free_consult_after_47h.doctor"), doctorName, patientName);
            toBd = PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor_not_accept_free_consult_after_47h.bd");
            system50Msg.setToDoctor(toDoctor);
            system50Msg.setToBd(toBd);
            Map<String, Object> bodyMap = JacksonUtils.beanToMap(system50Msg);
            Map<String, Object> settingBodyMap = imMsgSettingUtil.loadingImSettingBodyMap(ImMsgSettingUtil.ConfigType.CLOSE_CONSULT);
            bodyMap.putAll(settingBodyMap);
            CustomMessageAndExtDTO customMessageAndExtDTO = CustomMessageAndExtDTO.builder()
                    .groupId(groupId)
                    .msgType(String.valueOf(MsgTypeEnum.DOCTOR_NOT_ACCEPT_FREE_CONSULT_AFTER_47H.getBusinessType()))
                    .bodyMap(bodyMap)
                    .extMap(imMsgSettingUtil.buildImSettingExtMap(ImMsgSettingUtil.ConfigType.CLOSE_CONSULT))
                    .build();
            imMessageHandler.sendCustomMessageAndExtToGroupByAdmin(customMessageAndExtDTO);
        }
        log.info("consume doctor_not_accept_consult_after_47h success,ConsultMqMsg:[{}]", consultCureMqMsg);
    }

    @Override
    public void patient1hNoPaid(ConsultCureMqMsg consultCureMqMsg) {
        if (consultCureMqMsg == null) {
            log.error("topic_patient_1h_no_paid:consultMqMsg is null");
            return;
        }
        Long consultId = consultCureMqMsg.getConsultId();
        log.info("start consume topic_patient_1h_no_paid,consultId:[{}]", consultId);
        CureConsult cureConsult = iCureConsultService.getById(consultId);
        if (cureConsult == null) {
            log.error("consume topic_patient_1h_no_paid message,consult not exist,consultId:[{}]", consultId);
            return;
        }
        // 状态是非【待问诊/待支付】的问诊不处理
        if (cureConsult.getConsultStatus() != BusinessConstant.ConsultStatus.TO_BE_CONSULTED) {
            log.warn("consume topic_patient_1h_no_paid message,但是问诊状态非【待问诊】状态，不再处理，consultId:[{}],consultStatus:[{}]", consultId, cureConsult.getConsultStatus());
            return;
        }

        if (BusinessConstant.CreatorType.PATIENT == cureConsult.getCreatorType()) {
            //给bd发送患者未支付消息
            String groupId = cureConsult.getGroupId();
            Long doctorId = cureConsult.getDoctorId();
            System50Msg system50Msg = new System50Msg();
            String toBd = PropertiesHolderUtils.getPropertyFromImMsg("msg.patient-start-consult-1h-not-pay.bd");
            String toDa = PropertiesHolderUtils.getPropertyFromImMsg("msg.patient-start-consult-1h-not-pay.da");
            system50Msg.setToPatient("");
            system50Msg.setToDoctor("");
            system50Msg.setToBd(toBd);
            system50Msg.setToDa(toDa);
            String ext = userHandler.getDoctorInfoJsonStringByUcDoctorId(doctorId);
            system50Msg.setExt(ext);
            imMessageHandler.sendCustomMessageToGroupByAdmin(groupId, MsgTypeEnum.PATIENT_START_CONSULT_1H_NOT_PAY.getBusinessType(), system50Msg);
        }
        log.info("consume topic_patient_1h_no_paid success,consultId:[{}]", consultId);
    }

    @Override
    public void patient24hNoPaid(ConsultCureMqMsg consultCureMqMsg) {
        if (consultCureMqMsg == null) {
            log.error("patient-24h-no-paid:consultMqMsg is null");
            return;
        }
        Long consultId = consultCureMqMsg.getConsultId();
        log.info("start consume patient-24h-no-paid-delay-msg,consultId:[{}]", consultId);
        CureConsult cureConsult = iCureConsultService.getById(consultId);
        if (cureConsult == null) {
            log.error("consume patient-24h-no-paid message,consult not exist,consultId:[{}]", consultId);
            return;
        }
        // 状态是非【待问诊/待支付】的问诊不处理
        if (cureConsult.getConsultStatus() != BusinessConstant.ConsultStatus.TO_BE_CONSULTED) {
            log.warn("consume patient-24h-no-paid message,但是问诊状态非【待问诊】状态，不再处理，consultId:[{}], consultStatus:[{}]", consultId, cureConsult.getConsultStatus());
            return;
        }
        consultHandler.closeConsult(consultId, CloseConsultConditionEnum.AUTO_CANCELED_24H);
        log.info("consume patient-24h-no-paid-delay-msg success,consultId:[{}]", consultId);
    }

    @Override
    public void patient24HourNotEvaluateConsult(CommonMqMsg msg) {
        log.info("start consume patient-24h-not-evaluate-consult,msg:[{}]", msg);
        if (msg == null) {
            log.error("patient-24h-not-evaluate-consult:msg is null");
            return;
        }

        Long evaluationId = msg.getBusinessId();
        // 获取群组id
        String groupId = msg.getExt();
        EfEvaluation evaluation = efEvaluationService.getById(evaluationId);
        if (evaluation == null) {
            log.error("patient-24h-not-evaluate-consult:不存该评价，evaluationId={}", evaluationId);
            return;
        }
        if (evaluation.getEvaluateStatus() == BusinessConstant.EvaluateStatus.EVALUATED) {
            log.warn("patient-24h-not-evaluate-consult: 患者已经评价，不再生成医助工单");
            return;
        }

        // 生成医助工单
        doctorAssistantMqHandler.patientNotEvaluateConsult(evaluation.getUcDoctorId(), evaluation.getUcPatientId(), evaluation.getBusinessId(), groupId);

        log.info("consume patient-24h-not-evaluate-consult success,msg:[{}]", msg);
    }

    @Override
    public void remindDelayMsg(ConsultRemindMqMsg msg) {
        log.info("start consume remind-delay-msg,ConsultRemindEventMqMsg:[{}]", msg);
        // 校验
        if (!checkBeforeConsume(msg)) {
            return;
        }

        // 更新提醒状态
        Wrapper<EvRemind> updateWrapper = Wrappers.<EvRemind>lambdaUpdate()
                .set(EvRemind::getRemindStatus, RemindStatusEnum.HAVE_REMINDED.getValue())
                .eq(EvRemind::getId, msg.getRemindId());
        iEvRemindService.update(updateWrapper);

        // 提醒
        Long doctorId = msg.getDoctorId();
        Long patientId = msg.getPatientId();
        System50Msg system50Msg = buildSystem50Msg(msg);
        imMessageHandler.sendMessageAndExtWithDoctorIdAndPatientId(UserTypeEnum.DOCTOR, String.valueOf(doctorId), doctorId, patientId, MsgTypeEnum.CONSULT_REMIND_CONTENT.getBusinessType(), system50Msg, ImMsgSettingUtil.ConfigType.CLOSE_CONSULT);
        log.info("consume remind-delay-msg success,ConsultRemindMqMsg:[{}]", msg);
    }

    @Override
    public void servicePack24hNoPaid(ServicePackMqMsg msg) {
        log.info("[handle24hNoPaidOrder] receive 24h cancel msg, msg:{}", msg);
        cureServicePackOrderService.handle24hNoPaidOrder(msg);
        log.info("[handle24hNoPaidOrder] handle 24h cancel msg success");
    }

    /**
     * 1. 增加次数
     * 2. 查询剩余时间是否小于30天，小于则不再发送延时消息，否则发送延时消息
     *
     * @param msg
     */
    @Override
    public void servicePack30daysReset(ServicePackMqMsg msg) {
        log.info("[service-pack-30days-reset] receive service reset msg, msg:{}", msg);
        List<CureServiceBought> cureServiceBought = cureServicePackMapper.cureServicePackPreBuy(msg.getPackId(), msg.getUcPatientId());
        for (CureServiceBought svc : cureServiceBought) {
            svc.setNumberOfTimesLeft(svc.getQuantityOfService());
            svc.setUpdateBy(msg.getUcPatientId());
        }
        cureServicePackMapper.updateSvcPackPackBought(cureServiceBought);
        CureServiceBought bought = cureServiceBought.get(0);
        if (bought.getExpiredDate().after(new Date(System.currentTimeMillis() + 1000L * 60 * 60 * 24 * 30))) {
            mqMessageHandler.sendDelayMsg(thirtyDaysUpdateTimesLeftTopic, null, MqDelayLevelEnum._30_DAY.getDelayLevel(), msg);
            log.info("[service-pack-30days-reset] send new msg to mq");
        }
        log.info("[service-pack-30days-reset] handle msg success");
    }

    /**
     * 1. 消费消息，将数据直接置为已过期
     *
     * @param msg
     */
    @Override
    public void servicePackExpired(ServicePackMqMsg msg) {
        log.info("[service-pack-status-expired] receive expired msg, msg:{}", msg);
        cureServicePackMapper.updatePackStatusExpired(msg.getPackId(), msg.getUcPatientId());
        log.info("[service-pack-status-expired] handle msg success");
    }

    private void sendSetRemindSuccessMsg(Date remindTime, Long patientId, Long doctorId) {
        String timeStr = DateUtil.format(remindTime, BusinessConstant.CHINESE_MD_FORMAT);
        String toDoctor = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.da—set-consult-remind.doctor"), timeStr);
        String toPatient = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.da—set-consult-remind.patient"), timeStr);
        String toDa = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.da—set-consult-remind.da"), timeStr);
        String toBd = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.da—set-consult-remind.bd"), timeStr);

        System50Msg system50Msg = System50Msg.builder()
                .toDoctor(toDoctor)
                .toPatient(toPatient)
                .toBd(toDa)
                .toDa(toBd)
                // 扩展字段放入要处理的内容的客户端样式
                .ext(ClientStyleUtil.getBoldBlackClientStyleJsonStr(timeStr))
                .build();
        imMessageHandler.sendMessageAndExtWithDoctorIdAndPatientId(UserTypeEnum.DOCTOR, String.valueOf(doctorId), doctorId, patientId, MsgTypeEnum.CONSULT_REMIND_SET_SUCCESS.getBusinessType(), system50Msg, ImMsgSettingUtil.ConfigType.CLOSE_CONSULT);
    }


    @Override
    public void payCallbackBind(ConsultNotifyPayMsg msg) {
        NotifyBusinessPayBO payBO = new NotifyBusinessPayBO();
        BeanUtil.copyProperties(msg, payBO);
        consultHandler.handlePayCallbackBind(payBO);
    }

    @Override
    public void patientLoginMedicalGuide(LoginMedicalGuideMqMsg msg) {
        if (Objects.isNull(msg) || Objects.isNull(msg.getUcPatientId())) {
            log.error("患者登录导诊处理消息体为空");
            return;
        }
        Long ucPatientId = msg.getUcPatientId();
        // 查询患者最近一次咨询的医生
        LatestPrescriptionDoctorDTO latestDoctor = patientFeign.getLatestDoctor(ucPatientId);
        if (Objects.nonNull(latestDoctor)) {
            log.info("患者：{} 最近绑定医生：{},不再导诊", ucPatientId, latestDoctor.getUcDoctorId());
            return;
        }
        Result<PatientVO> patientVOResult = patientFacade.selectByUcUserId(ucPatientId);
        if (patientVOResult == null || !patientVOResult.isSuccess()) {
            log.error("获取患者信息失败 ucPatientId:{}", ucPatientId);
            return;
        }
        PatientVO patientVO = patientVOResult.getData();
        if (patientVO == null) {
            log.error("患者不存在 ucPatientId:{}", ucPatientId);
            return;
        }
        // 未绑定医生，创建患者导诊群，发送欢迎语
        ConsultGroupInfoVO groupInfoVO = iCureConsultService.createGuideGroupAndSayHelloWhenPatientMedicalGuide(patientVO);
        log.info("用户登录创建导诊群成功 ucPatientId:{},groupId:{}", ucPatientId, groupInfoVO.getGroupId());
    }

    /**
     * 发送系统消息
     *
     * @param groupId   群组id
     * @param patientId 患者用户中心id
     * @param doctorId  医生用户中心id
     * @param free      付费还是免费
     * @return
     * @author lx
     * @date 2021/12/24 9:53
     */
    private void sendSystemMsgToGroup(String groupId, Long patientId, Long doctorId, Integer free, Integer consultType) {
        //获取医生和患者姓名信息
        UserHandler.NameVO nameVO = userHandler.getNameInfoByUcDoctorIdAndUcPatientId(doctorId, patientId);
        String doctorName = nameVO.getDoctorName();
        String patientName = nameVO.getPatientName();
        System50Msg system50Msg = new System50Msg();
        String toPatient = "";
        String toDoctor = "";
        String toBd = "";
        String toDa = "";
        String ext = userHandler.getDoctorInfoJsonStringByUcDoctorId(doctorId);
        system50Msg.setExt(ext);
        if (BusinessConstant.IsFree.FREE == free) {
            toPatient = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-accept-free-consult-timeout.patient"), doctorName);
            toDoctor = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-accept-free-consult-timeout.doctor"), patientName);
            toBd = PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-accept-free-consult-timeout.bd");
            system50Msg.setToPatient(toPatient);
            system50Msg.setToDoctor(toDoctor);
            system50Msg.setToBd(toBd);
            system50Msg.setToDa("");
            Map<String, Object> bodyMap = JacksonUtils.beanToMap(system50Msg);
            bodyMap.putAll(imMsgSettingUtil.loadingImSettingBodyMap(ImMsgSettingUtil.ConfigType.CLOSE_CONSULT));
            CustomMessageAndExtDTO customMessageAndExtDTO = CustomMessageAndExtDTO.builder()
                    .groupId(groupId)
                    .msgType(String.valueOf(MsgTypeEnum.DOCTOR_ACCEPT_FREE_CONSULT_TIMEOUT.getBusinessType()))
                    .bodyMap(bodyMap)
                    .extMap(imMsgSettingUtil.buildImSettingExtMap(ImMsgSettingUtil.ConfigType.CLOSE_CONSULT))
                    .build();
            imMessageHandler.sendCustomMessageAndExtToGroupByAdmin(customMessageAndExtDTO);
        } else {
            if (ObjectUtil.equals(consultType, ConsultTypeEnum.IMAGE_TEXT.getValue())) {
                toPatient = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-accept-consult-timeout.patient"), doctorName);
                toDoctor = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-accept-consult-timeout.doctor"), patientName);
                toBd = PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-accept-consult-timeout.bd");
            } else if (ObjectUtil.equals(consultType, ConsultTypeEnum.PHONE_CONSULT.getValue())) {
                toPatient = String.format(consultReservationProperties.getDoctorTimeOutNoAcceptPhoneConsultToPatient(), doctorName);
                toDoctor = consultReservationProperties.getDoctorTimeOutNoAcceptPhoneConsultToDoctor();
                toBd = consultReservationProperties.getDoctorTimeOutNoAcceptPhoneConsultToAssistant();
                toDa = consultReservationProperties.getDoctorTimeOutNoAcceptPhoneConsultToAssistant();
            } else if (ObjectUtil.equals(consultType, ConsultTypeEnum.AUDIO_VIDEO.getValue())) {
                toPatient = String.format(consultReservationProperties.getDoctorTimeOutNoAcceptVideoConsultToPatient(), doctorName);
                toDoctor = consultReservationProperties.getDoctorTimeOutNoAcceptVideoConsultToDoctor();
                toBd = consultReservationProperties.getDoctorTimeOutNoAcceptPhoneConsultToAssistant();
                toDa = consultReservationProperties.getDoctorTimeOutNoAcceptPhoneConsultToAssistant();
            }
            system50Msg.setToPatient(toPatient);
            system50Msg.setToDoctor(toDoctor);
            system50Msg.setToBd(toBd);
            system50Msg.setToDa(toDa);
            Map<String, Object> bodyMap = JacksonUtils.beanToMap(system50Msg);
            bodyMap.putAll(imMsgSettingUtil.loadingImSettingBodyMap(ImMsgSettingUtil.ConfigType.CLOSE_CONSULT));
            CustomMessageAndExtDTO customMessageAndExtDTO = CustomMessageAndExtDTO.builder()
                    .groupId(groupId)
                    .msgType(String.valueOf(MsgTypeEnum.DOCTOR_ACCEPT_CONSULT_TIMEOUT.getBusinessType()))
                    .bodyMap(bodyMap)
                    .extMap(imMsgSettingUtil.buildImSettingExtMap(ImMsgSettingUtil.ConfigType.CLOSE_CONSULT))
                    .build();
            imMessageHandler.sendCustomMessageAndExtToGroupByAdmin(customMessageAndExtDTO);
        }
    }

    private boolean checkBeforeConsume(ConsultRemindMqMsg msg) {
        if (msg == null) {
            log.error("remind-delay-msg:ConsultRemindEventMqMsg is null");
            return false;
        }
        Long remindId = msg.getRemindId();
        EvRemind evRemind = iEvRemindService.getById(remindId);
        if (evRemind == null) {
            log.error("remind-delay-msg:提醒记录不存在，remindId={}", remindId);
            return false;
        }
        if (!RemindStatusEnum.TO_BE_REMIND.getValue().equals(evRemind.getRemindStatus())) {
            log.warn("remind-delay-msg:非待提醒状态的提醒记录，不再发送提醒，remindId={}，remindStatus={}", remindId, evRemind.getRemindStatus());
            return false;
        }

        Wrapper<CureConsult> queryWrapper = Wrappers.<CureConsult>lambdaQuery()
                .eq(CureConsult::getDoctorId, msg.getDoctorId())
                .eq(CureConsult::getPatientId, msg.getPatientId())
                .eq(CureConsult::getConsultStatus, BusinessConstant.ConsultStatus.CONSULTING);
        List<CureConsult> cureConsultList = iCureConsultService.list(queryWrapper);
        if (CollUtil.isNotEmpty(cureConsultList)) {
            log.warn("remind-delay-msg:该医患存在正在问诊中的数据，不再提醒");
            return false;
        }
        return true;
    }

    private System50Msg buildSystem50Msg(ConsultRemindMqMsg msg) {
        String doctorName = msg.getDoctorName();
        String patientName = msg.getPatientName();
        String toDoctor = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.consult-remind.doctor"), patientName);
        String toPatient = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.consult-remind.patient"), doctorName);
        String toBd = PropertiesHolderUtils.getPropertyFromImMsg("msg.consult-remind.bd");
        String toDa = PropertiesHolderUtils.getPropertyFromImMsg("msg.consult-remind.da");
        System50Msg system50Msg = System50Msg.builder()
                .toDoctor(toDoctor)
                .toPatient(toPatient)
                .toBd(toBd)
                .toDa(toDa)
                .build();
        // 扩展字段添加提醒时间信息，供微信公众号消息使用
        addRemindTimeInfo(msg.getRemindTime(), system50Msg);
        return system50Msg;
    }

    /**
     * 扩展字段添加提醒时间信息，供微信公众号消息使用
     *
     * @param remindTime
     * @param system50Msg
     * @return
     * @author lx
     * @date 2022/5/10 15:38
     */
    private void addRemindTimeInfo(Date remindTime, System50Msg system50Msg) {
        Map<String, Object> extMap = new HashMap<>();
        if (remindTime != null) {
            extMap.put("remindTime", DateUtil.format(remindTime, "yyyy.MM.dd HH:mm"));
        } else {
            // 使用当前系统时间
            extMap.put("remindTime", DateUtil.format(new Date(), "yyyy.MM.dd HH:mm"));
            log.error("remind-delay-msg:未获取到提醒时间，使用当前系统时间");
        }
        system50Msg.setExt(JacksonUtils.toJsonString(extMap));
    }


    @Override
    public void noReceptionCheck(CureNoReceptionMqMsg msg) {
        if (Objects.isNull(msg) || Objects.isNull(msg.getConsultId()) || Objects.isNull(msg.getUcDoctorId()) || Objects.isNull(msg.getGroupId())) {
            log.error("15分支未接诊消息体为空");
            return;
        }
        CureConsult consult = iCureConsultService.getById(msg.getConsultId());
        if (Objects.isNull(consult)) {
            log.error("问诊为空,param:{}", JSONObject.toJSONString(msg));
            return;
        }
        if (Objects.equals(ConsultStatusEnum.TO_ACCEPT.getValue(), consult.getConsultStatus()) || Objects.equals(ConsultStatusEnum.DOCTOR_CANCELED.getValue(), consult.getConsultStatus())) {
            log.info("医生15min未接诊或拒诊,生成BD的问诊待接诊工单,param:{},consult:{}", JSONObject.toJSONString(msg), JSONObject.toJSONString(consult));
            ToBeReceivedCreateEventMqMsg toBeReceivedCreateEventMqMsg = new ToBeReceivedCreateEventMqMsg();
            toBeReceivedCreateEventMqMsg.setUcPatientId(consult.getPatientId());
            toBeReceivedCreateEventMqMsg.setUcDoctorId(consult.getDoctorId());
            toBeReceivedCreateEventMqMsg.setConsultId(consult.getId());
            toBeReceivedCreateEventMqMsg.setFreeType(consult.getFree());
            doctorAssistantMqHandler.sendToBeReceivedCreateEvent(toBeReceivedCreateEventMqMsg);
        }
        if (consult.getFree() != 0 || !Objects.equals(ConsultStatusEnum.TO_ACCEPT.getValue(), consult.getConsultStatus())) {
            log.info("医生15min未接诊发送系统消息校验, 非待接诊无需发送消息 param:{}", msg);
            return;
        }
        CommonResponse<String> response = imServiceApi.getGroupIdByOwnerAndPatientId(consult.getDoctorId(), consult.getPatientId());
        CommonResponse<PrivateGroupVO> privateResponse = imServiceApi.getPrivateGroup(consult.getPatientId(), consult.getDoctorId());
        String groupId = response.isSuccess() && response.getData() != null ? response.getData() : null;
        String privateGroupId = privateResponse.isSuccess() && privateResponse.getData() != null ? privateResponse.getData().getGroupId() : null;
        Boolean patientChat = getChatHistoryBetween(consult.getCreatedAt(), new Date(), consult.getPatientId(), Stream.of(groupId).filter(Objects::nonNull).collect(Collectors.toList()), AccountTypeEnum.PATIENT.getValue());
        Boolean doctorAssistantChat = getMessageFromBDOrDA(consult.getCreatedAt(), Stream.of(groupId, privateGroupId).filter(Objects::nonNull).collect(Collectors.toList()));
        Boolean bdChat = getMessageFromBDOrDA(consult.getCreatedAt(), Stream.of(groupId, privateGroupId).filter(Objects::nonNull).collect(Collectors.toList()));
        if (!patientChat) {
            log.info("患者未在群聊发过消息 param:{}", msg);
            return;
        }
        if (doctorAssistantChat || bdChat) {
            log.info("BD 或 医生助手在私聊/群聊有回复 param:{}", msg);
        }
    }

    @Override
    public void cancelReserve(ConsultCureWriteOffMqMsg request) {
        CancelCureReserveRequest cureReserveRequest = new CancelCureReserveRequest();
        BeanUtil.copyProperties(request, cureReserveRequest);
        cureReserveOrderService.cancelReserve(cureReserveRequest);
    }

    @Override
    public void supplementMedicalRecord(SupplementMedicalRecordCreateMqMsg msg) {
        Date from = msg.getScanTime();
        LocalDateTime fromLocalDateTime = from.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        LocalDateTime toLocalDateTime = fromLocalDateTime.plusHours(3L);
        Date to = Date.from(toLocalDateTime.atZone(ZoneId.systemDefault()).toInstant());

        List<SimpleRecomVO> recomList = recommendFeignPro.getRecomByUcDoctorIdAndUcPatientIdAndTime(msg.getUcDoctorId(), msg.getUcPatientId(), fromLocalDateTime, toLocalDateTime);

        PatientDiseaseRequest patientDiseaseRequest = new PatientDiseaseRequest();
        patientDiseaseRequest.setUcDoctorId(msg.getUcDoctorId());
        patientDiseaseRequest.setUcPatientId(msg.getUcPatientId());
        patientDiseaseRequest.setCreateAtFrom(from);
        patientDiseaseRequest.setCreateAtTo(to);
        List<PatientDiseaseDTO> patientDiseaseList = emrFeignPlus.selectByPatientDiseaseRequestV2(patientDiseaseRequest);

        if (CollUtil.isEmpty(recomList) && CollUtil.isEmpty(patientDiseaseList)) {
            log.info("3小时未抓取到开方/补充诊疗记录：{},{}", msg.getUcDoctorId(), msg.getUcPatientId());
            SupplementMedicalRecordCreateMqMsg vo = new SupplementMedicalRecordCreateMqMsg();
            BeanUtils.copyProperties(msg, vo);
            vo.setMessageId(UUID.randomUUID().toString());
            mqMessageHandler.sendMsg(supplementMedicalRecordTopic, null, vo);
        }
    }

    @Override
    public void effectiveScanCode(EffectiveScanCodeCreateCheckMqMsg msg) {
        log.info("effectiveScanCode入参EffectiveScanCodeCreateCheckMqMsg为：{}", msg);
        String redisKey = RedisKeyGenerator.genEffectiveScanCodeGenerateKey(msg.getUcDoctorId(), msg.getUcPatientId());
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "1", 2, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.error("当前正在并发处理中，请稍后再试, redisKey={}", redisKey);
            return;
        }
        // 查询当前医患未来的预约单
        CureReserveWorkOrderDTO dto = cureReserveOrderService.getRecentToConsultCureReservesByDoctorIdAndPatientIdAndDate(msg.getUcDoctorId(), msg.getUcPatientId(), msg.getBusinessDate());
        if (dto == null) {
            log.info("未查询到确定的预约单记录：{},{}，流程结束", msg.getUcDoctorId(), msg.getUcPatientId());
            return;
        }

        // 补充诊疗场景需要判断未来的预约单是不是补充诊疗记录带进去的预约单
        // 2024-05-23 会议讨论补充诊疗场景不生成有效扫码工单
        if (Objects.equals(msg.getBusinessSource(), EffectiveScanConstant.BUSINESS_SOURCE_PATIENT_DISEASE)) {
            log.info("补充诊疗场景不生成有效扫码工单，流程结束");
            return;
        }

        // 非今日复诊预约生成有效扫码工单
        if (!DateStrUtil.isToday(dto.getReserveDate()) && dto.getReserveDate().after(new Date())) {
            doctorAssistantMqHandler.sendEffectiveScanCodeCreateEvent(msg.getUcPatientId(), msg.getUcDoctorId(), msg.getBusinessSource(), msg.getBusinessCreateAccountType(), dto.getCureReserveId());
            log.info("非今日复诊预约生成有效扫码工单：{},{}，流程结束", msg.getUcDoctorId(), msg.getUcPatientId());
        }
    }

    @Override
    public void checkPatientDiseaseAndCreateEffectiveScanCode(ScanCheckPatientDiseaseMqMsg msg) {
        EffectiveScanCodeCreateCheckMqMsg mqMsg = new EffectiveScanCodeCreateCheckMqMsg();
        mqMsg.setUcDoctorId(msg.getUcDoctorId());
        mqMsg.setUcPatientId(msg.getUcPatientId());
        mqMsg.setBusinessCreateAccountType(msg.getBusinessCreateAccountType());
        mqMsg.setBusinessDate(msg.getScanTime());

        PatientDiseaseRequest request = new PatientDiseaseRequest();
        request.setUcDoctorId(msg.getUcDoctorId());
        request.setUcPatientId(msg.getUcPatientId());
        request.setCreateAtFrom(msg.getScanTime());
        request.setCreateAtTo(new Date());

        List<PatientDiseaseDTO> list = emrFeignPlus.selectByPatientDiseaseRequestV2(request);
        if (CollUtil.isEmpty(list)) {
            mqMsg.setBusinessSource(WorkOrderConstant.BUSINESS_SOURCE_SCAN_NOT_UPLOAD_PATIENT_DISEASE);
        } else {
            mqMsg.setBusinessSource(WorkOrderConstant.BUSINESS_SOURCE_SCAN_UPLOAD_PATIENT_DISEASE);
        }
        this.effectiveScanCode(mqMsg);
    }

    @Override
    public void sendSendOfficialAccountMessage(SendOfficialAccountListMqMsg msg) {
        List<SendOfficialAccountMqMsg> list = msg.getList();
        if (CollUtil.isEmpty(list)) {
            return;
        }
        for (SendOfficialAccountMqMsg mqMsg : list) {
            if (Objects.nonNull(mqMsg.getRetryCount()) && mqMsg.getRetryCount() > sendOfficialAccountRetryMax) {
                log.info("sendSendOfficialAccountMessage,超过最大重试次数.mqMsg:{}", JSONObject.toJSONString(mqMsg));
                return;
            }
            String redisKey = RedisKeyGenerator.getCureSendOfficialAccountKey(mqMsg.getReserveId());
            // 判断是否已发送
            if (Boolean.TRUE.equals(redisTemplate.hasKey(redisKey))) {
                return;
            }
            // 捕捉异常，防止一个消息发送失败，导致剩下的消息不发送
            try {
                bsPatientFeignPlus.sendPatientofficialAccountMessage(mqMsg.getUcDoctorId(), mqMsg.getUcPatientId(), mqMsg.getReserveDate(), mqMsg.getReserveId());
                // 发送成功缓存预约单id，防止当天重复发送
                redisTemplate.opsForValue().setIfAbsent(redisKey, "1", 23, TimeUnit.HOURS);
            } catch (Exception e) {
                // 异常捕捉，重新发送延时mq进行重试
                log.error("sendSendOfficialAccountMessage.mqMsg:{}", JSONObject.toJSONString(msg), e);
                sendSetRemindSuccessMsg(mqMsg);
            }
        }
    }

    @Override
    public void sendUnconfirmedAppointmentSms(SendCureSmsMqSms msg) {
        CureReserveOrder cureReserveOrder = cureReserveOrderService.getById(msg.getReserveId());
        if (Objects.isNull(cureReserveOrder)) {
            return;
        }
        if (!CureSmsTypeEnum.WAIT_SEND.getCode().equals(cureReserveOrder.getSendSmsStatus()) || !cureReserveOrder.getReserveState().equals(ReserveStateEnum.MODIFY.getValue())) {
            log.info("短信不发送，预约单id：reserveId:{},短信发送状态：sendSmsStatus:{}", msg.getReserveId(), cureReserveOrder.getSendSmsStatus());
            return;
        }
        // 判断是否免打扰时段
        if (isDisturb()) {
            // 修改发送短信状态
            cureReserveOrderService.updateSendSmsStatus(msg.getReserveId(), CureSmsTypeEnum.DELAYED_SEND.getCode());
        } else {
            doctorAssistantFeignPlus.sendSms(buildSendSmsRequest(cureReserveOrder));
            // 修改发送短信状态
            cureReserveOrderService.updateSendSmsStatus(msg.getReserveId(), CureSmsTypeEnum.HAS_BEEN_SENT.getCode());
        }
    }

    private SendSmsRequest buildSendSmsRequest(CureReserveOrder cureReserveOrder) {
        SendSmsRequest sendSmsRequest = new SendSmsRequest();
        sendSmsRequest.setSendType(AccountTypeEnum.PATIENT.getValue());
        sendSmsRequest.setSendTypeSnapshot("通用-提醒类");
        sendSmsRequest.setTemplateId(SmsTemplateEnum.PATIENT_THREE.getTemplateId());
        sendSmsRequest.setTemplateName(SmsTemplateEnum.PATIENT_THREE.getTemplateContent());
        sendSmsRequest.setReceivePersonId(cureReserveOrder.getUcPatientId());
        sendSmsRequest.setReceivePersonRole(AccountTypeEnum.PATIENT.getValue());
        sendSmsRequest.setSendPersonId(AccountTypeEnum.SYSTEM.getLongValue());
        sendSmsRequest.setSendPersonRole(AccountTypeEnum.SYSTEM.getValue());
        sendSmsRequest.setSendPerson(AccountTypeEnum.SYSTEM.getDescription());
        sendSmsRequest.setDoctorUcId(cureReserveOrder.getUcDoctorId());
        sendSmsRequest.setPatientUcId(cureReserveOrder.getUcPatientId());
        PatientTwoTemplateReq templateReq = new PatientTwoTemplateReq();
        templateReq.setDoctorUcId(cureReserveOrder.getUcDoctorId());
        templateReq.setHospitalId(cureReserveOrder.getHospitalId());
        JSONObject jsonObject = (JSONObject) JSON.toJSON(templateReq);
        sendSmsRequest.setTemplateParas(jsonObject);
        return sendSmsRequest;
    }

    public Boolean isDisturb() {
        LocalDateTime now = LocalDateTime.now();
        LocalTime startTime = CureDateUtils.stringParseToLocalTime(cureSmsNoDisturbStartTime);
        LocalTime endTime = CureDateUtils.stringParseToLocalTime(cureSmsNoDisturbEndTime);

        LocalDateTime startDateTime = LocalDateTime.of(LocalDate.now(), CureDateUtils.stringParseToLocalTime(cureSmsNoDisturbStartTime));
        LocalDateTime endDateTime = LocalDateTime.of(LocalDate.now(), CureDateUtils.stringParseToLocalTime(cureSmsNoDisturbEndTime));

        // 判断是否跨天
        if (startTime.isAfter(endTime)) {
            // 如果开始时间晚于结束时间，意味着跨天
            if (now.toLocalTime().isAfter(endTime)) {
                // 当前时间已过结束时间，结束时间加一天
                endDateTime = endDateTime.plusDays(1);
            } else {
                // 当前时间在结束时间之前，开始时间减一天
                startDateTime = startDateTime.minusDays(1);
            }
        }
        if (startDateTime.isBefore(now) && endDateTime.isAfter(now)) {
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    private void sendSetRemindSuccessMsg(SendOfficialAccountMqMsg mqMsg) {
        // 增加重试次数
        mqMsg.setRetryCount(Objects.isNull(mqMsg.getRetryCount()) ? 1 : mqMsg.getRetryCount() + 1);
        ArrayList<SendOfficialAccountMqMsg> sendOfficialAccountMqMsgs = new ArrayList<>();
        sendOfficialAccountMqMsgs.add(mqMsg);
        SendOfficialAccountListMqMsg listMqMsg = new SendOfficialAccountListMqMsg();
        listMqMsg.setList(sendOfficialAccountMqMsgs);
        // 发送消息到队列
        mqMessageHandler.sendSelfDefineDelayMsg(sendOfficialAccountTopic, null, sendOfficialAccountSecond, listMqMsg);
    }

    @Override
    public void sendLeTaoTaskRemote(LeTaoTaskRemoteMqMsg msg) {
        log.info("CureMqServiceImpl[]sendLeTaoTaskRemote[]msg:{}", msg);
        List<TaskCreateEventRequest> list = buildReversedDoctorToConfirm(msg);
        if (CollectionUtils.isEmpty(list)) {
            log.warn("乐桃日程发送内容为空：{}", msg);
            return;
        }
        //上午下午，最多两天
        list.forEach(i -> {
            leTaoService.sendLeTaoTaskRemote(i);
        });
    }

    public Boolean getChatHistoryBetween(Date timeFrom, Date timeTo, Long ucUserId, List<String> groupList, Integer userType) {
        if (CollectionUtil.isEmpty(groupList)) return Boolean.FALSE;
        CommonResponse<Boolean> commonResponse = imChatRecordApi.whetherUsersChatInGroups(groupList, ucUserId, userType, timeFrom.getTime(), timeTo.getTime(), null);
        return commonResponse.getData() != null ? commonResponse.getData() : Boolean.FALSE;
    }

    public Boolean getMessageFromBDOrDA(Date timeFrom, List<String> groupList) {
        if (CollectionUtil.isEmpty(groupList)) return Boolean.FALSE;
        for (String group : groupList) {
            CommonResponse<Boolean> commonResponse = imChatRecordApi.getMessageFromBDOrDA(group, timeFrom.getTime());
            if (commonResponse.isSuccess() && Objects.equals(commonResponse.getData(), Boolean.TRUE)) {
                return Boolean.TRUE;
            }
        }
        return Boolean.FALSE;
    }

    private List<TaskCreateEventRequest> buildReversedDoctorToConfirm(LeTaoTaskRemoteMqMsg msg) {
        //根据ucDoctor获取医生信息
        Result<DoctorVO> doctorVO = doctorFacade.selectByUcUserId(msg.getUcDoctorId());
        if (!doctorVO.isSuccess() || Objects.isNull(doctorVO.getData())) {
            log.error("CureMqServiceImpl[]buildReversedDoctorToConfirm[]该医生不存在:{}", msg.getUcDoctorId());
            return Collections.emptyList();
        }

        //获取医生对应BD
        BsUserInfoEntity bsUserInfoEntity = bsUserInfoMapper.findBdByDoctor(doctorVO.getData().getId());
        if (bsUserInfoEntity == null) {
            log.error("CureMqServiceImpl[]buildReversedDoctorToConfirm[]该医生：{}关联bd不存在", doctorVO.getData().getId());
            return Collections.emptyList();
        }

        //erpId再去查一下ucUserId
        List<String> erpIdList = new ArrayList<>();
        erpIdList.add(bsUserInfoEntity.getErpId());
        Result<Map<String, Long>> mapResult = leTaoUserFacade.mapUserIdsByStaffList(erpIdList);
        log.info("CureMqServiceImpl[]buildReversedDoctorToConfirm[]mapResult:{}", mapResult);
        if (!mapResult.isSuccess() || mapResult.getData().isEmpty() || Objects.isNull(mapResult.getData().get(bsUserInfoEntity.getErpId()))) {
            log.error("CureMqServiceImpl[]buildReversedDoctorToConfirm[]该bd对应userId不存在erpIdList:{}", erpIdList);
            return Collections.emptyList();
        }

        //获取BD下的所有医生
        List<String> bdErpIds = new ArrayList<>();
        bdErpIds.add(bsUserInfoEntity.getErpId());
        Result<List<Integer>> doctorList = ucUserFacade.selectDoctorIdByBD(bdErpIds);
        if (!doctorList.isSuccess() || CollectionUtils.isEmpty(doctorList.getData())) {
            log.error("CureMqServiceImpl[]buildReversedDoctorToConfirm[]bd下医生不存在：{}", bsUserInfoEntity.getErpId());
            return Collections.emptyList();
        }


        //根据医生列表和复诊日期获取患者信息
        List<CureReserveOrder> byDateAndDoctor = cureReserveOrderService.getByDateAndDoctor(msg.getReserveDate(), doctorList.getData().stream().map(Integer::longValue).collect(Collectors.toList()));
        if (CollectionUtils.isEmpty(byDateAndDoctor)) {
            return Collections.emptyList();
        }
        log.info("CureMqServiceImpl[]buildReversedDoctorToConfirm[]buildTaskCreateEventList[]byDateAndDoctor:{}, mapResult:{}, bsUserInfoEntity:{}, msg:{}", byDateAndDoctor, mapResult, bsUserInfoEntity, msg);
        return buildTaskCreateEventList(byDateAndDoctor, mapResult, bsUserInfoEntity, msg);
    }

    private List<TaskCreateEventRequest> buildTaskCreateEventList(List<CureReserveOrder> byDateAndDoctor, Result<Map<String, Long>> mapResult, BsUserInfoEntity bsUserInfoEntity, LeTaoTaskRemoteMqMsg msg) {
        List<TaskCreateEventRequest> returnList = new ArrayList<>();
        //时间格式
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        SimpleDateFormat remarkDate = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        SimpleDateFormat urlSdf = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat morStartDate = new SimpleDateFormat("yyyy-MM-dd 08:00:00");
        SimpleDateFormat morEndDate = new SimpleDateFormat("yyyy-MM-dd 12:00:00");
        SimpleDateFormat aftStartDate = new SimpleDateFormat("yyyy-MM-dd 14:00:00");
        SimpleDateFormat aftEndDate = new SimpleDateFormat("yyyy-MM-dd 17:00:00");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        List<CureReserveOrder> morDate = new ArrayList<>();
        List<CureReserveOrder> aftDate = new ArrayList<>();
        //整理获取患者数量,整理获取开始日期和结束日期
        for (CureReserveOrder data : byDateAndDoctor) {
            if (Objects.equals(data.getReserveDateDetail(), DaWarningTipConstant.MORNING_FLAG)) {
                morDate.add(data);
            }
            if (Objects.equals(data.getReserveDateDetail(), DaWarningTipConstant.AFTERNOON_FLAG)) {
                aftDate.add(data);
            }
        }

        if (CollectionUtils.isNotEmpty(morDate)) {
            TaskCreateEventRequest morDateTask = new TaskCreateEventRequest();
            morDateTask.setType(ScheduleAgentTypeEnum.SCHEDULE.getCode());
            morDateTask.setBelongUserId(mapResult.getData().get(bsUserInfoEntity.getErpId()));
            morDateTask.setTaskTypeCode(LetaoBusinessCodeEnum.HEALTH_SCHEDULE_REVISIT_APPOINTMENT.getValue());
            morDateTask.setOperatorId(msg.getOperatorId());
            morDateTask.setTitle("复诊日期");
            // bizId设为bd+bdUserId+医生userid+年月日日期+上午下午枚举
            morDateTask.setBizId("BD" + mapResult.getData().get(bsUserInfoEntity.getErpId()) + msg.getUcDoctorId() + sdf.format(msg.getReserveDate()) + DaWarningTipConstant.MORNING_FLAG);
            int numSize = morDate.stream().collect(Collectors.groupingBy(CureReserveOrder::getUcPatientId)).size();
            //上午时间固定08:00-12:00
            Date dateTime = msg.getReserveDate();
            String morStartStr = morStartDate.format(dateTime);
            String morEndStr = morEndDate.format(dateTime);
            morDateTask.setStartTime(LocalDateTime.parse(morStartStr, formatter));
            morDateTask.setTimeoutTime(LocalDateTime.parse(morEndStr, formatter));
            morDateTask.setRemark(String.format(LE_TAO_TASK_REMARK, String.valueOf(numSize), morStartStr, morEndStr));
            Map<String, String> urlParams = Maps.newHashMap();
            urlParams.put("startTime", urlSdf.format(dateTime));
            urlParams.put("timeoutTime", urlSdf.format(dateTime));
            morDateTask.setUrlParams(urlParams);
            morDateTask.setNeedTaskIdToUrl(Boolean.TRUE);
            returnList.add(morDateTask);
        }

        if (CollectionUtils.isNotEmpty(aftDate)) {
            TaskCreateEventRequest aftDateTask = new TaskCreateEventRequest();
            aftDateTask.setType(ScheduleAgentTypeEnum.SCHEDULE.getCode());
            aftDateTask.setBelongUserId(mapResult.getData().get(bsUserInfoEntity.getErpId()));
            aftDateTask.setTaskTypeCode(LetaoBusinessCodeEnum.HEALTH_SCHEDULE_REVISIT_APPOINTMENT.getValue());
            aftDateTask.setOperatorId(msg.getOperatorId());
            aftDateTask.setTitle("复诊日期");
            // bizId设为bd+bdUserId+医生userid+年月日日期+上午下午枚举
            aftDateTask.setBizId("BD" + mapResult.getData().get(bsUserInfoEntity.getErpId()) + msg.getUcDoctorId() + sdf.format(msg.getReserveDate()) + DaWarningTipConstant.AFTERNOON_FLAG);
            int numSize = aftDate.stream().collect(Collectors.groupingBy(CureReserveOrder::getUcPatientId)).size();
            //下午时间固定14:00-17:00
            Date dateTime = msg.getReserveDate();
            String aftStartStr = aftStartDate.format(dateTime);
            String aftEndStr = aftEndDate.format(dateTime);
            aftDateTask.setStartTime(LocalDateTime.parse(aftStartStr, formatter));
            aftDateTask.setTimeoutTime(LocalDateTime.parse(aftEndStr, formatter));
            aftDateTask.setRemark(String.format(LE_TAO_TASK_REMARK, String.valueOf(numSize), aftStartStr, aftEndStr));
            Map<String, String> urlParams = Maps.newHashMap();
            urlParams.put("startTime", urlSdf.format(dateTime));
            urlParams.put("timeoutTime", urlSdf.format(dateTime));
            aftDateTask.setUrlParams(urlParams);
            aftDateTask.setNeedTaskIdToUrl(Boolean.TRUE);
            returnList.add(aftDateTask);
        }
        log.info("CureReserveOrderServiceImpl[]reversedConfirm[]buildReversedDoctorToConfirm[]returnList:{}", returnList);
        return returnList;
    }

    @Override
    public void autoConfirmFollowupDate(AutoConfirmFollowupDateMsg msg) {
        if (Objects.isNull(msg) || Objects.isNull(msg.getCureReserveId())) {
            return;
        }
        CureReserveOrder cureReserveOrder = cureReserveOrderService.getCureReserveOrderById(msg.getCureReserveId());
        if (Objects.isNull(cureReserveOrder)) {
            return;
        }
        log.info("autoConfirmFollowupDate[]cureReserveOrder:{}", JSON.toJSONString(cureReserveOrder));
        //查询是否创建了复诊日期未确认工单
        QueryWorkOrderReq queryWorkOrderReq = new QueryWorkOrderReq();
        queryWorkOrderReq.setUcPatientId(msg.getUcPatientId());
        queryWorkOrderReq.setUcDoctorId(msg.getUcDoctorId());
        queryWorkOrderReq.setBusinessType(AiSceneCodeWorkOrderTypeEnum.FOLLOWUP_DATE_UN_CONFIRM_ISSUANCE.getValue());
        List<WorkOrderInfoRespDto> workOrderList = doctorAssistantFeignPlus.queryWorkOrderByDoctorAndPatient(queryWorkOrderReq);
        workOrderList = workOrderList.stream().filter(w -> {
            JSONObject extraInfo = JSONObject.parseObject(w.getExtraInfo());
            if (Objects.nonNull(extraInfo)) {
                return Objects.equals(extraInfo.getString("cureReserveId"), cureReserveOrder.getId().toString());
            }
            return false;
        }).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(workOrderList)) {
            log.info("已创建复诊提醒未确认工单,不兜底 :{}", JSONObject.toJSONString(workOrderList));
            return;
        }

        //判断预约单状态是否未确认
        if (!Objects.equals(cureReserveOrder.getReserveState(), ReserveStateEnum.MODIFY.getValue())) {
            log.info("预约单状态不是待确认，不处理");
            return;
        }
        log.info("开始自动确认复诊日期:{}", JSON.toJSONString(cureReserveOrder));
        //预约单状态改为待就诊
        ReservedConfirmRequest cureReserveConfirmRequest = buildConfirmRequest(cureReserveOrder);
        Boolean confirm = cureReserveOrderService.reversedConfirm(cureReserveConfirmRequest, true);
        if (confirm && StrUtil.isNotBlank(msg.getGroupId())) {
            //发送回访提醒
            Date reserveDate = cureReserveOrder.getReserveDate();
            String reserveDateStr = DateUtil.format(reserveDate, "yyyy年MM月dd日");
            PrescriptionWaitBuyAiAgentMessage message = buildPrescriptionMessage(String.format(autoConfirmText, reserveDateStr), cureReserveOrder.getUcPatientId(), cureReserveOrder.getUcDoctorId(), 1);
            MsgVO msgVO = imServicePlus.sendCustomMessageToGroupWithGroupIdByAIAssistant(
                    ImAdminEnum.AI_ASSISTANT.getValue(),
                    msg.getGroupId(),
                    MsgTypeEnum.AI_AGENT_PRESCRIPTION_WAIT_BUY.getBusinessType().toString(),
                    BeanUtil.beanToMap(message, false, false)
            );
            log.info("回访消息发送成功:{}", JSON.toJSONString(msgVO));
        }

    }

    private static ReservedConfirmRequest buildConfirmRequest(CureReserveOrder cureReserveOrder) {
        ReservedConfirmRequest cureReserveConfirmRequest = new ReservedConfirmRequest();
        cureReserveConfirmRequest.setReserveId(cureReserveOrder.getId());
        cureReserveConfirmRequest.setConfirmed(true);
        cureReserveConfirmRequest.setModifyReserveDateFlag(1);
        cureReserveConfirmRequest.setReserveEntry(17);
        cureReserveConfirmRequest.setRole(AccountTypeEnum.PATIENT.getValue());
        cureReserveConfirmRequest.setUserId(cureReserveOrder.getUcPatientId());
        cureReserveConfirmRequest.setSourceFlagAi(1);
        return cureReserveConfirmRequest;
    }

    private static PrescriptionWaitBuyAiAgentMessage buildPrescriptionMessage(String aiMessage, Long ucPatientId, Long ucDoctorId, Integer serviceType) {
        PrescriptionWaitBuyAiAgentMessage message = new PrescriptionWaitBuyAiAgentMessage();
        message.setUcPatientId(ucPatientId);
        message.setUcDoctorId(ucDoctorId);
        List<PrescriptionWaitBuyAiAgentMessage.ClickEvent> events = new ArrayList<>();
        // 用 description 直接匹配关键字，无需额外字段或 if else
        for (AIAgentMsgClickEventEnum eventEnum : AIAgentMsgClickEventEnum.values()) {
            // 例如 "转人工"
            String eventName = eventEnum.getEventName();
            if (StringUtils.isBlank(eventName)) {
                continue;
            }
            // 对应 AiSceneConstant 中的标记，如 "[转人工]"
            String keyword = "[" + eventName + "]";
            if (aiMessage.contains(keyword)) {
                events.add(buildClickEvent(eventEnum));
                // 这里使用 replace 而不是 replaceAll，确保精确替换方括号内的标记
                aiMessage = aiMessage.replace(keyword, StrUtil.EMPTY);
            }
        }
        message.setTextContent(StrUtil.trim(aiMessage));
        message.setToPatientEvents(events);
        message.setAgentServiceType(serviceType);
        return message;
    }

    private static PrescriptionWaitBuyAiAgentMessage.ClickEvent buildClickEvent(AIAgentMsgClickEventEnum eventEnum) {
        return PrescriptionWaitBuyAiAgentMessage.ClickEvent.builder()
                .eventName(eventEnum.getEventName())
                .type(eventEnum.getType())
                .value(eventEnum.getValue())
                .build();
    }

    private void sendGiftRemindMessage(CureConsult cureConsult) {
        String consultMarkMsg = String.format(ConsultMsgConstant.REMIND_DOCTOR_GIFT_PATIENT_CONSULT_MARK_MSG, consultProperties.getGiftConsultationMessageTimes());
        String remindDoctorGiftPatientConsultToDaMsg = String.format(ConsultMsgConstant.REMIND_DOCTOR_GIFT_PATIENT_CONSULT_TO_DA_MSG, consultMarkMsg);
        ConsultationMessage consultationMessage = ConsultationMessage.builder()
                .toDoctor(String.format(ConsultMsgConstant.REMIND_DOCTOR_GIFT_PATIENT_CONSULT_MSG, consultMarkMsg))
                .toBd(remindDoctorGiftPatientConsultToDaMsg)
                .toDa(remindDoctorGiftPatientConsultToDaMsg)
                .ucPatientId(StrUtil.toString(cureConsult.getPatientId())).ucDoctorId(StrUtil.toString(cureConsult.getDoctorId()))
                .consultId(StrUtil.toString(cureConsult.getId()))
                .giftTimes(consultProperties.getGiftConsultationMessageTimes())
                .giftDuration(StrUtil.toString(consultProperties.getGiftConsultationMessageDuration()))
                .markText(consultMarkMsg)
                .build();
        Map<String, Object> data = BeanUtil.beanToMap(consultationMessage, new HashMap<>(), CopyOptions.create().setIgnoreNullValue(true));
        MsgVO msgVO = imServicePlus.sendCustomMessageToGroupByAdmin(cureConsult.getGroupId(), MsgTypeEnum.REMIND_DOCTOR_INCREASE_CONSULTATION.getBusinessType(), data);
        log.info("患者的咨询条数已用完IM消息提醒msgId:{}", msgVO.getMsgId());
    }
}
