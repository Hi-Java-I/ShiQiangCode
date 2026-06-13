package com.drstrong.health.cure.service.handler;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.DesensitizedUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.constant.ConsultConstant;
import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.common.dto.MedicalConditionDescriptionDTO;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.im.*;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.*;
import com.drstrong.health.common.mq.workOrder.business.FollowupDateDisagreeOrUnConfirmInvalidMqMsg;
import com.drstrong.health.common.mq.workOrder.business.FollowupTrackInvalidMqMsg;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.common.vo.tccc.PatientDoctorCallStatusVO;
import com.drstrong.health.cure.bo.old.NotifyBusinessPayBO;
import com.drstrong.health.cure.bo.old.NotifyBusinessRefundBO;
import com.drstrong.health.cure.config.ImMsgConfig;
import com.drstrong.health.cure.config.RocketMqDelayLevelProperties;
import com.drstrong.health.cure.constants.BusinessConstant;
import com.drstrong.health.cure.constants.ConsultMsgConstant;
import com.drstrong.health.cure.constants.ConsultReservationImMsgConstant;
import com.drstrong.health.cure.constants.old.BusiConstant;
import com.drstrong.health.cure.dto.ConsultParamDTO;
import com.drstrong.health.cure.dto.ConsultReservationMessageRequest;
import com.drstrong.health.cure.dto.PatientStartConsultDTO;
import com.drstrong.health.cure.entity.*;
import com.drstrong.health.cure.entity.cure.ConsultFeeConfigEntity;
import com.drstrong.health.cure.entity.servicepack.CureReserveOrder;
import com.drstrong.health.cure.enums.CloseConsultConditionEnum;
import com.drstrong.health.cure.enums.ConsultTypeEnum;
import com.drstrong.health.cure.enums.PayServerPayStatusEnum;
import com.drstrong.health.cure.feign.*;
import com.drstrong.health.cure.handler.PatientBacklogHandler;
import com.drstrong.health.cure.mapper.ConsultFeeConfigDetailMapper;
import com.drstrong.health.cure.mq.msg.CancelSuccessMsg;
import com.drstrong.health.cure.mq.service.SystemAlarmProducer;
import com.drstrong.health.cure.plus.DoctorFeignPlus;
import com.drstrong.health.cure.plus.ImServicePlus;
import com.drstrong.health.cure.plus.PatientFeignPlus;
import com.drstrong.health.cure.plus.ThirdPartyFeignPlus;
import com.drstrong.health.cure.properties.ConsultReservationProperties;
import com.drstrong.health.cure.service.*;
import com.drstrong.health.cure.service.cure.ConsultFeeConfigService;
import com.drstrong.health.cure.service.cure.strategy.im.AbstractConsultReservationImStrategy;
import com.drstrong.health.cure.service.cure.strategy.im.ConsultReservationImStrategyFactory;
import com.drstrong.health.cure.service.eventTrace.factory.*;
import com.drstrong.health.cure.service.impl.CureConsultServiceImpl;
import com.drstrong.health.cure.util.*;
import com.drstrong.health.eventtrace.remote.api.EventTraceSDK;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.CmdMessageDTO;
import com.drstrong.health.imapi.domain.dto.CustomMessageAndExtDTO;
import com.drstrong.health.imapi.domain.dto.DirectedMessageDTO;
import com.drstrong.health.imapi.domain.dto.OrderInvalidDTO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.product.util.BigDecimalUtil;
import com.drstrong.health.third.party.model.meeting.tencent.request.RoomIdDTO;
import com.drstrong.health.user.api.DaDoctorAssistantFacade;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.PatientPersonalDoctorDTO;
import com.drstrong.health.user.dto.UcUserIdDTO;
import com.drstrong.health.user.vo.BusinessUserVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.drstrong.health.user.vo.patient.SimplePatientVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class ConsultHandler {

    @Value(value = "${health.cure.rocketmq.topic.consult-24h-auto-close-delay-msg}")
    private String _24hAutoCloseConsultTopic;

    @Value(value = "${health.cure.rocketmq.topic.doctor-60m-no-reply-delay-msg}")
    private String _60mDoctorNoreplyTopic;

    @Autowired
    ICureConsultService consultService;

    @Autowired
    ICureConsultOrderService consultOrderService;

    @Autowired
    RedisTemplate<String, Object> redisTemplate;

    @Autowired
    ImServiceApi imServiceApi;

    @Autowired
    RocketMQTemplate rocketMQTemplate;

    @Autowired
    ImMessageHandler messageHandler;

    @Autowired
    MqMessageHandler mqMessageHandler;

    @Autowired
    UcUserFacade ucUserFacade;

    @Autowired
    PatientFeign patientFeign;

    @Autowired
    IConsultBillService iConsultBillService;

    @Autowired
    private UserHandler userHandler;

    @Autowired
    PayFeign payFeign;

    @Autowired
    NewPayFeign newPayFeign;

    @Autowired
    INotFreeConsultSendPatientDiseaseService iNotFreeConsultSendPatientDiseaseService;

    @Autowired
    private DoctorAssistantMqHandler doctorAssistantMqHandler;

    @Autowired
    RefundHandler refundHandler;

    @Autowired
    private SmsMqHandler smsMqHandler;

    @Autowired
    RocketMqDelayLevelProperties mqDelayLevelProperties;

    @Autowired
    private IEfEvaluationService efEvaluationService;

    @Autowired
    ImMessageHandler imMessageHandler;

    @Autowired
    EmrFeignClient emrFeignClient;

    @Autowired
    ICureConsultOrderRelationService cureConsultOrderRelationService;

    @Autowired
    PatientFacade patientFacade;

    @Autowired
    ImServicePlus imServicePlus;

    @Autowired
    private ConsultHandler consultHandler;

    @Autowired
    private DaDoctorAssistantFacade daDoctorAssistantFacade;

    @Autowired
    private CureConsultServiceImpl cureConsultServiceImpl;

    @Resource
    private EventTraceSDK eventTraceSDK;

    @Resource
    private IAdAssistantFeignClient adAssistantFeignClient;

    @Resource
    private DoctorFeignPlus doctorFeignPlus;

    @Resource
    private PatientFeignPlus patientFeignPlus;

    @Resource
    private ImMsgSettingUtil imMsgSettingUtil;

    @Resource
    private ImMsgConfig imMsgConfig;

    @Resource
    private IMedicalConditionDescriptionService conditionDescriptionService;

    @Resource
    private ConsultFeeConfigService consultFeeConfigService;

    @Resource
    private PatientProfileHandler patientProfileHandler;

    @Resource
    private ConsultReservationImStrategyFactory imStrategyFactory;

    @Resource
    private ConsultReservationProperties consultReservationProperties;

    @Resource
    private ThirdPartyFeignPlus thirdPartyFeignPlus;

    @Value("${doctor.assistant.send.event.topic}")
    private String doctorAssistantTopic;

    @Value("${health.cure.followup.track.invalid.event.tag}")
    private String followupTrackTag;

    @Value("${health.cure.followup.date.unconfirm.invalid.event.tag}")
    private String followupDateUnConfirmTag;

    @Value("${health.cure.followup.date.disagree.invalid.event.tag}")
    private String followupDateDisagreeTag;

    @Value("${health.cure.rocketmq.topic.doctor_not_accept_consult_after_47h}")
    private String _47hDoctorNotAcceptTopic;

    @Value("${health.cure.rocketmq.topic.cure-no-reception-message}")
    private String cureNoReceptionMessageTopic;

    @Value("${health.cure.rocketmq.topic.cure-no-reception-second}")
    private Long cureNoReceptionMessageSecond;

    @Value("${health.cure.rocketmq.topic.doctor-accept-timeout-new}")
    private String _48hDoctorAcceptTimeOutTopicNew;

    @Value("${useNingBoPay}")
    Boolean useNewPay;

    @Value("${health.cure.rocketmq.topic.consult-pay-callback-bind}")
    private String payCallbackBindTopic;

    /**
     * # 图文咨询 发生就诊人信息卡片开关 0-关 1-开
     */
    @Value("${health.patientProfile.mediaConsultation.switch:1}")
    private Integer patientProfileMediaConsultationSwitch;

    @Autowired
    private SystemAlarmProducer systemAlarmProducer;

    @Resource
    private ConsultFeeConfigDetailMapper consultFeeConfigDetailMapper;

    @Resource
    private IConsultReservationInfoService consultReservationInfoService;

    @Resource
    private IVideoMeetingRoomService videoMeetingRoomService;

    @Resource
    private PatientBacklogHandler patientBacklogHandler;

    @Value("${health.cure.rocketmq.topic.cure-no-reception-second-test:5}")
    private Long cureNoReceptionMessageSecondTest;

    @Value("#{'${health.cure.rocketmq.topic.cure-no-reception-second-test-ucdoctorid:}'.split(',')}")
    private List<Long> cureNoReceptionMessageSecondTestUcDoctorId = new ArrayList<>();
     // 咨询无沟通时长
    private static final long VIDEO_CONSULT_NO_COMMUNICATION_DURATION = 0L;

    /**
     * 关闭问诊
     *
     * @param consultId     问诊id
     * @param conditionEnum 24小时超时自动取消，医生主动取消，24小时超时自动关闭，医生主动关闭
     */
    @Transactional(rollbackFor = Exception.class)
    public void closeConsult(Long consultId, CloseConsultConditionEnum conditionEnum) {
        log.info("closeConsult,consultId:[{}],closeConsultConditionEnum:[{}]", consultId, conditionEnum);
        //查询问诊
        CureConsult consult = consultService.getOne(Wrappers.<CureConsult>lambdaQuery().eq(CureConsult::getId, consultId));
        if (consult == null) {
            throw new BusinessException("问诊不存在");
        }
        int consultStatus = consult.getConsultStatus();
        boolean flag = (consultStatus == BusinessConstant.ConsultStatus.FINISHED ||
                consultStatus == BusinessConstant.ConsultStatus.AUTO_CANCELED ||
                consultStatus == BusinessConstant.ConsultStatus.DOCTOR_CANCELED ||
                consultStatus == BusinessConstant.ConsultStatus.DOCTOR_FINISHED ||
                consultStatus == BusinessConstant.ConsultStatus.DOCTOR_REJECT_FINISHED ||
                consultStatus == BusinessConstant.ConsultStatus.DOCTOR_ACCEPT_TIMEOUT_FINISHED);
        if (flag) {
            return;
        }

        Long doctorId = consult.getDoctorId();
        Long patientId = consult.getPatientId();
        String groupId = consult.getGroupId();
        Integer creatorType = consult.getCreatorType();
        Integer free = consult.getFree();
        Date startTime = consult.getStartTime();

        // 医生关闭问诊时候删除防重复提交锁
        String duplicateKey = RedisKeyGenerator.genConsultStartKeyDuplicate(doctorId, patientId);
        if (Boolean.TRUE.equals(redisTemplate.hasKey(duplicateKey))) {
            redisTemplate.delete(duplicateKey);
        }

        //查询最新问诊订单
        CureConsultOrder consultOrder = consultOrderService.getOne(Wrappers.<CureConsultOrder>lambdaQuery()
                .eq(CureConsultOrder::getConsultId, consultId)
                .eq(CureConsultOrder::getOrderType, 0)
                .orderByDesc(CureConsultOrder::getId)
                .last("limit 1"));

        Wrapper<CureConsultOrder> eq = Wrappers.<CureConsultOrder>lambdaQuery()
                .eq(CureConsultOrder::getConsultId, consultId)
                .eq(CureConsultOrder::getPayStatus, BusinessConstant.PayStatus.SUCCEED)
                .eq(CureConsultOrder::getOrderType, 0);
        List<CureConsultOrder> cureConsultOrderList = consultOrderService.getBaseMapper().selectList(eq);

        Date now = new Date();
        switch (conditionEnum) {
            case AUTO_CANCELED_24H:
                // 如果患者付费return
                if (consultOrder != null && consultOrder.getPayStatus() == BusinessConstant.PayStatus.SUCCEED) {
                    log.warn("自动取消时，患者已支付");
                    return;
                }
                // 更新问诊状态和结束时间
                updateConsultById(consultId, BusinessConstant.ConsultStatus.AUTO_CANCELED, now);

                // 更新问诊订单状态和取消时间
                consultOrder.setPayStatus(BusinessConstant.PayStatus.CANCELED);
                consultOrder.setCancelTime(now);
                consultOrderService.getBaseMapper().updateById(consultOrder);

                // 更新支付订单消息取消状态，更新成不能再取消
                // 手动关闭和自动关闭场景已经在支付成功回调中处理完了，这里不再处理
                // 患者发起的问诊不会有支付消息，不需要作废
                if (consult.getFree().equals(BusinessConstant.IsFree.NO_FREE) && BusinessConstant.CreatorType.DOCTOR == creatorType) {
                    makePayOrderMessageInvalid(consultId, groupId);
                }

                if (ObjectUtil.equals(consult.getConsultType(), ConsultTypeEnum.IMAGE_TEXT.getValue())) {
                    // 患者禁言
                    blockPatientSendMessage(patientId, groupId);
                }

                // 发送自动取消系统消息
                sendAutoCancelSystemMsgToGroup(groupId, consultId, doctorId, patientId, creatorType);

                // 失效电话咨询/视频咨询医生待办
                doctorAssistantMqHandler.closeConsultReservationBacklog(consult);

                break;
            case DOCTOR_CANCELED:

                if (consultOrder != null && consultOrder.getPayStatus() == BusinessConstant.PayStatus.SUCCEED) {
                    throw new BusinessException("患者已付费，不能取消");
                }

                // 更新问诊状态和结束时间
                updateConsultById(consultId, BusinessConstant.ConsultStatus.DOCTOR_CANCELED, now);

                // 更新问诊订单状态和取消时间
                consultOrder.setPayStatus(BusinessConstant.PayStatus.CANCELED);
                consultOrder.setCancelTime(now);
                consultOrderService.getBaseMapper().updateById(consultOrder);

                if (ObjectUtil.equals(consult.getConsultType(), ConsultTypeEnum.IMAGE_TEXT.getValue())) {
                    // 患者禁言
                    blockPatientSendMessage(patientId, groupId);
                }

                // 更新支付订单消息取消状态，更新成不能再取消
                // 手动关闭和自动关闭场景已经在支付成功回调中处理完了，这里不再处理
                // 患者发起的问诊不会有支付消息，不需要作废
                if (consult.getFree().equals(BusinessConstant.IsFree.NO_FREE)
                    // 医生主动取消患者支付的情况（线下预约挂号开具处方时）  && BusinessConstant.CreatorType.DOCTOR == creatorType
                ) {
                    makePayOrderMessageInvalid(consultId, groupId);
                }

                // 发送取消成功消息
                sendCancelSuccessMsg(groupId, consult, AccountTypeEnum.DOCTOR.getValue());

                // 失效电话咨询/视频咨询医生待办
                doctorAssistantMqHandler.closeConsultReservationBacklog(consult);

                //视频/电话咨询结束im发送
                sendConsultEndImMessage(consult);

                break;
            case PATIENT_CANCELED:
                if (ObjectUtil.equals(consult.getConsultType(), ConsultTypeEnum.IMAGE_TEXT.getValue())) {
                    if (consultOrder != null && consultOrder.getPayStatus() == BusinessConstant.PayStatus.SUCCEED) {
                        throw new BusinessException("患者已付费，不能取消");
                    }
                    // 更新问诊状态和结束时间
                    updateConsultById(consultId, BusinessConstant.ConsultStatus.PATIENT_CANCELED, now);
                    // 更新问诊订单状态和取消时间
                    consultOrder.setPayStatus(BusinessConstant.PayStatus.CANCELED);
                    consultOrder.setCancelTime(now);
                    consultOrderService.getBaseMapper().updateById(consultOrder);
                    // 患者禁言
                    blockPatientSendMessage(patientId, groupId);

                    // 更新支付订单消息取消状态，更新成不能再取消
                    // 手动关闭和自动关闭场景已经在支付成功回调中处理完了，这里不再处理
                    // 患者发起的问诊不会有支付消息，不需要作废
                    if (consult.getFree().equals(BusinessConstant.IsFree.NO_FREE)) {
                        // 医生主动取消患者支付的情况（线下预约挂号开具处方时）  && BusinessConstant.CreatorType.DOCTOR == creatorType
                        makePayOrderMessageInvalid(consultId, groupId);
                    }
                } else if (ObjectUtil.equals(consult.getConsultType(), ConsultTypeEnum.PHONE_CONSULT.getValue()) || ObjectUtil.equals(consult.getConsultType(), ConsultTypeEnum.AUDIO_VIDEO.getValue())) {
                    //检验取消
                    checkPatientCancelConsult(consult, consultOrder);

                    LambdaUpdateWrapper<CureConsult> consultUpdateWrapper = new LambdaUpdateWrapper<>();
                    consultUpdateWrapper.eq(CureConsult::getId, consultId);
                    consultUpdateWrapper.set(CureConsult::getConsultStatus, BusinessConstant.ConsultStatus.PATIENT_CANCELED);
                    consultUpdateWrapper.set(CureConsult::getEndTime, DateUtil.getCurrentDate());
                    if (ObjectUtil.equals(consultOrder.getPayStatus(), BusinessConstant.PayStatus.TO_BE_PAID)) {
                        consultOrder.setPayStatus(BusinessConstant.PayStatus.CANCELED);
                        consultOrderService.updateById(consultOrder);
                    } else if (ObjectUtil.equals(consultOrder.getPayStatus(), BusinessConstant.PayStatus.SUCCEED)) {
                        consultUpdateWrapper.set(CureConsult::getRefundStatus, YesNoEnum.YES.getValue());
                        refundHandler.refundByConsultOrder(cureConsultOrderList);
                    }
                    //更新问诊状态、退款、结束时间
                    consultService.update(consultUpdateWrapper);
                    // 失效电话咨询/视频咨询医生待办
                    doctorAssistantMqHandler.closeConsultReservationBacklog(consult);
                }
                sendCancelSuccessMsg(groupId, consult, AccountTypeEnum.PATIENT.getValue());
                break;
            case AUTO_FINISHED_24H:
                // 更新问诊状态和结束时间
                updateConsultById(consultId, BusinessConstant.ConsultStatus.FINISHED, now);
                // 生成问诊账单
                iConsultBillService.createByConsultAndConsultOrder(consult, consultOrder);
                if (ObjectUtil.equals(consult.getConsultType(), ConsultTypeEnum.IMAGE_TEXT.getValue())) {
                    // 医生是否响应患者
                    boolean hasReply = doctorHasReply(groupId, startTime);
                    if (hasReply) {
                        // 已回复患者
                        sendNormalCloseMsg(groupId, doctorId);
                        // 给患者推送问诊评价消息
                        try {
                            efEvaluationService.saveConsultEvaluationAndSendMsg(consultId, groupId, patientId, doctorId);
                        } catch (Exception e) {
                            log.error("saveConsultEvaluationAndSendMsg异常", e);
                        }
                    } else {
                        // 未回复患者：退费、发送不同的结束消息
                        //refundHandler.refundByConsultOrder(consultOrder);
                        refundHandler.refundByConsultOrder(cureConsultOrderList);
                        sendCloseSystemMsgToGroup(groupId, doctorId, patientId, creatorType, free);

                        // 医生未回复时 更新退款状态
                        updateRefundStatusById(consultId);
                    }
                    // 患者禁言
                    blockPatientSendMessage(patientId, groupId);
                } else if (ObjectUtil.equals(consult.getConsultType(), ConsultTypeEnum.PHONE_CONSULT.getValue())) {
                    PatientDoctorCallStatusVO callStatusVO = consultReservationInfoService.getPatientAndDoctorOnTheCall(consult.getId(), consult.getPatientId(), consult.getDoctorId());
                    if (!BooleanUtil.isTrue(callStatusVO.getIsInCall()) && !BooleanUtil.isTrue(callStatusVO.getValidCallRecords())) {
                        //不在通话中，也不存在有效通话记录，退款
                        refundHandler.refundByConsultOrder(cureConsultOrderList);
                        updateRefundStatusById(consultId);
                    }
                    if (BooleanUtil.isTrue(callStatusVO.getCallDuration() >= consultReservationProperties.getEffectiveCallDuration())) {
                        efEvaluationService.saveConsultEvaluationAndSendMsg(consultId, groupId, patientId, doctorId);
                    }
                    // 失效电话咨询/视频咨询医生待办
                    doctorAssistantMqHandler.closeConsultReservationBacklog(consult);
                } else if (ObjectUtil.equals(consult.getConsultType(), ConsultTypeEnum.AUDIO_VIDEO.getValue())) {
                    ConsultReservationInfo reservationInfo = consultReservationInfoService.getByConsultId(consultId);
                    if (!BooleanUtil.isTrue(ConsultUtil.checkVideoConsultEffective(reservationInfo, LocalDateTime.now(), consultReservationProperties.getEffectiveCallDuration()))) {
                        //不在有效视频则退款
                        refundHandler.refundByConsultOrder(cureConsultOrderList);
                        updateRefundStatusById(consultId);
                    } else {
                        efEvaluationService.saveConsultEvaluationAndSendMsg(consultId, groupId, patientId, doctorId);
                    }
                    // 失效电话咨询/视频咨询医生待办
                    doctorAssistantMqHandler.closeConsultReservationBacklog(consult);
                }
                //发送结束im
                sendConsultEndImMessage(consult);
                //医生助手，作废1小时未开方工单
                doctorAssistantMqHandler.invalidConsultHaveStartedBut1hNotKaifang(doctorId, patientId, consultId, groupId);
                break;
            case DOCTOR_FINISHED:
                // 更新问诊状态和结束时间
                updateConsultById(consultId, BusinessConstant.ConsultStatus.DOCTOR_FINISHED, now);
                if (ObjectUtil.equals(consult.getConsultType(), ConsultTypeEnum.IMAGE_TEXT.getValue())) {
                    // 发送问诊结束消息,不再区分是医生发起还是患者发起
                    sendNormalCloseMsg(groupId, doctorId);
                    // 生成问诊账单
                    iConsultBillService.createByConsultAndConsultOrder(consult, consultOrder);

                    // 医生是否响应患者
                    boolean hasReplyDoctorFinished = doctorHasReply(groupId, startTime);
                    if (!hasReplyDoctorFinished) {
                        // 未回复患者：退费、发送不同的结束消息
                        refundHandler.refundByConsultOrder(cureConsultOrderList);
                        //refundHandler.refundByConsultOrder(consultOrder);

                        // 医生未回复时 更新退款状态
                        updateRefundStatusById(consultId);
                    } else {
                        // 给患者推送问诊评价消息
                        try {
                            efEvaluationService.saveConsultEvaluationAndSendMsg(consultId, groupId, patientId, doctorId);
                        } catch (Exception e) {
                            log.error("saveConsultEvaluationAndSendMsg异常", e);
                        }
                    }
                    // 患者禁言
                    blockPatientSendMessage(patientId, groupId);
                    //医生助手da工单：作废1小时未开方工单
                    doctorAssistantMqHandler.invalidConsultHaveStartedBut1hNotKaifang(doctorId, patientId, consultId, groupId);
                } else if (ObjectUtil.equals(consult.getConsultType(), ConsultTypeEnum.PHONE_CONSULT.getValue())) {
                    PatientDoctorCallStatusVO callStatusVO = consultReservationInfoService.getPatientAndDoctorOnTheCall(consultId, consult.getPatientId(), consult.getDoctorId());
                    log.info("不存在有效通话记录且不在通话中退款,callStatusVO:{}", JSONUtil.toJsonStr(callStatusVO));
                    if (!BooleanUtil.isTrue(callStatusVO.getCallDuration() > consultReservationProperties.getEffectiveCallDuration())) {
                        // 未回复患者：退费、发送不同的结束消息
                        refundHandler.refundByConsultOrder(cureConsultOrderList);
                        //  更新退款状态
                        updateRefundStatusById(consultId);
                    } else {
                        log.warn("存在有效通话时长，退费失败, consultId:{}", consultId);
                    }
                    if (BooleanUtil.isTrue(callStatusVO.getCallDuration() >= consultReservationProperties.getEffectiveCallDuration())) {
                        efEvaluationService.saveConsultEvaluationAndSendMsg(consultId, groupId, patientId, doctorId);
                    }
                    // 失效电话咨询/视频咨询医生待办
                    doctorAssistantMqHandler.closeConsultReservationBacklog(consult);

                    //视频/电话咨询结束im发送
                    sendConsultEndImMessage(consult);
                }  else if (ObjectUtil.equals(consult.getConsultType(), ConsultTypeEnum.AUDIO_VIDEO.getValue())) {
                    ConsultReservationInfo reservationInfo = consultReservationInfoService.getByConsultId(consultId);
                    if (ObjectUtil.isNull(reservationInfo)) {
                        log.error("视频咨询自动结束，未找到预约信息, consultId:{}", consultId);
                    } else {
                        handleVideoConsultEnd(reservationInfo, consult, consultId, groupId, patientId, doctorId, cureConsultOrderList);
                    }
                    // 失效电话咨询/视频咨询医生待办
                    doctorAssistantMqHandler.closeConsultReservationBacklog(consult);

                    //视频/电话咨询结束im发送
                    sendConsultEndImMessage(consult);
                }
                break;
            default:
                log.warn("closeConsult:unknown close consult condition");
        }

        //清除redis中问诊信息
        String existKey = ObjectUtil.equals(consult.getConsultType(), ConsultTypeEnum.IMAGE_TEXT.getValue()) ? RedisKeyGenerator.genConsultKey(doctorId, patientId) :
                RedisKeyGenerator.genNewConsultKey(doctorId, patientId, consult.getConsultType());
        redisTemplate.delete(existKey);

        //解散会议
        if (ObjectUtil.equals(consult.getConsultType(), ConsultTypeEnum.AUDIO_VIDEO.getValue())) {
            destroyRoomByConsultId(consultId);
        }
        //完成患者视频咨询待办
        patientBacklogHandler.sendCompleteOrInvalidPatientBacklogMq(PatientBacklogBusinessTypeEnum.VIDEO_CONSULT.getValue(),
                PatientBacklogOperationEnum.COMPLETE_VIDEO_CONSULT.getValue(), String.valueOf(consultId));
    }

    /**
     * 处理视频咨询结束时的退费与评价逻辑
     */
    private void handleVideoConsultEnd(ConsultReservationInfo reservationInfo,
                                       CureConsult consult,
                                       Long consultId,
                                       String groupId,
                                       Long patientId,
                                       Long doctorId,
                                       List<CureConsultOrder> cureConsultOrderList) {

        Integer effectiveCallDuration = consultReservationProperties.getEffectiveCallDuration();
        Long durationSeconds = consultReservationInfoService.calculateVideoConsultEffectiveDuration(reservationInfo, consult);

        if (durationSeconds < effectiveCallDuration || ObjectUtil.equals(VIDEO_CONSULT_NO_COMMUNICATION_DURATION, durationSeconds)) {
            // 已沟通但时长小于阈值：退费
            log.info("视频咨询通话时长小于{}秒，退费, consultId:{}, durationSeconds:{}", effectiveCallDuration, consultId, durationSeconds);
            refundHandler.refundByConsultOrder(cureConsultOrderList);
            updateRefundStatusById(consultId);
        } else {
            // 已沟通且时长大于等于阈值：不退费，发送评价
            log.info("视频咨询通话时长大于等于{}秒，不退费, consultId:{}, durationSeconds:{}", effectiveCallDuration, consultId, durationSeconds);
            try {
                efEvaluationService.saveConsultEvaluationAndSendMsg(consultId, groupId, patientId, doctorId);
            } catch (Exception e) {
                log.error("saveConsultEvaluationAndSendMsg异常", e);
            }
        }
    }

    private void sendConsultEndImMessage(CureConsult consult) {
        if (!BooleanUtil.isTrue(consultReservationProperties.getPhoneOrVideoConsultEndMsgSwitch())) {
            return;
        }
        String key = String.format(ConsultReservationImMsgConstant.VIDEO_CONSULTATION_END_KEY, consult.getId());
        Boolean locked = redisTemplate.opsForValue().setIfAbsent(key, "1", 1, TimeUnit.HOURS);
        if (Boolean.FALSE.equals(locked)) {
            return;
        }
        ConsultReservationInfo reservationInfo = consultReservationInfoService.getByConsultId(consult.getId());
        if (ObjectUtil.equals(consult.getConsultType(), ConsultTypeEnum.AUDIO_VIDEO.getValue())) {
            AbstractConsultReservationImStrategy strategy = imStrategyFactory.getStrategy(ConsultReservationEventTypeEnum.VIDEO_CONSULTATION_ENDED);
            ConsultReservationMessageRequest request = ConsultReservationMessageRequest.builder()
                    .consult(consult).reservationInfo(reservationInfo).fromUserType(UserTypeEnum.DOCTOR).fromUserId(StrUtil.toString(reservationInfo.getUcDoctorId()))
                    .eventTypeEnum(ConsultReservationEventTypeEnum.VIDEO_CONSULTATION_ENDED)
                    .build();
            strategy.sendConsultReservationMessage(request);
        } else if (ObjectUtil.equals(consult.getConsultType(), ConsultTypeEnum.PHONE_CONSULT.getValue())) {
            AbstractConsultReservationImStrategy strategy = imStrategyFactory.getStrategy(ConsultReservationEventTypeEnum.PHONE_CONSULTATION_ENDED);
            ConsultReservationMessageRequest request = ConsultReservationMessageRequest.builder()
                    .consult(consult).reservationInfo(reservationInfo).fromUserType(UserTypeEnum.DOCTOR).fromUserId(StrUtil.toString(reservationInfo.getUcDoctorId()))
                    .eventTypeEnum(ConsultReservationEventTypeEnum.PHONE_CONSULTATION_ENDED)
                    .build();
            strategy.sendConsultReservationMessage(request);
        }
    }

    private void sendCancelSuccessMsg(String groupId, CureConsult consult, Integer role) {
        try {
            if (consult.getCreatorType() == BusinessConstant.CreatorType.DOCTOR) {
                // 发送取消成功消息
                CancelSuccessMsg cancelSuccessMsg = new CancelSuccessMsg();
                cancelSuccessMsg.setContent(PropertiesHolderUtils.getPropertyFromImMsg("msg.cancel-success"));
                cancelSuccessMsg.setToPatient(AccountTypeEnum.isDoctor(role) ? PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor.cancel-success") : PropertiesHolderUtils.getPropertyFromImMsg("msg.user.cancel-success"));
                cancelSuccessMsg.setToDoctor(AccountTypeEnum.isDoctor(role) ? PropertiesHolderUtils.getPropertyFromImMsg("msg.user.cancel-success") : PropertiesHolderUtils.getPropertyFromImMsg("msg.patient.cancel-success"));
                cancelSuccessMsg.setToBd(AccountTypeEnum.isDoctor(role) ? PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor.cancel-success") : PropertiesHolderUtils.getPropertyFromImMsg("msg.patient.cancel-success"));
                cancelSuccessMsg.setToDa(AccountTypeEnum.isDoctor(role) ? PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor.cancel-success") : PropertiesHolderUtils.getPropertyFromImMsg("msg.patient.cancel-success"));
                Map<String, Object> bodyMap = JacksonUtils.beanToMap(cancelSuccessMsg);
                bodyMap.putAll(imMsgSettingUtil.loadingImSettingBodyMap(ImMsgSettingUtil.ConfigType.CLOSE_CONSULT));
                CustomMessageAndExtDTO customMessageAndExtDTO = CustomMessageAndExtDTO.builder()
                        .groupId(groupId)
                        .msgType(String.valueOf(MsgTypeEnum.DOCTOR_CANCEL_CONSULT.getBusinessType()))
                        .bodyMap(bodyMap)
                        .extMap(imMsgSettingUtil.buildImSettingExtMap(ImMsgSettingUtil.ConfigType.CLOSE_CONSULT))
                        .build();
                imMessageHandler.sendCustomMessageAndExtToGroupByAdmin(customMessageAndExtDTO);
            } else if (consult.getCreatorType() == BusinessConstant.CreatorType.PATIENT) {
                CancelSuccessMsg cancelSuccessMsg = new CancelSuccessMsg();
                cancelSuccessMsg.setContent(PropertiesHolderUtils.getPropertyFromImMsg("msg.cancel-success"));
                cancelSuccessMsg.setToPatient(AccountTypeEnum.isDoctor(role) ? PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor.cancel-success") : PropertiesHolderUtils.getPropertyFromImMsg("msg.user.cancel-success"));
                cancelSuccessMsg.setToBd(AccountTypeEnum.isDoctor(role) ? PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor.cancel-success") : PropertiesHolderUtils.getPropertyFromImMsg("msg.patient.cancel-success"));
                cancelSuccessMsg.setToDa(AccountTypeEnum.isDoctor(role) ? PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor.cancel-success") : PropertiesHolderUtils.getPropertyFromImMsg("msg.patient.cancel-success"));

                DirectedMessageDTO directedMessageDTO = new DirectedMessageDTO();
                directedMessageDTO.setMsgType(MsgTypeEnum.DOCTOR_CANCEL_CONSULT.getBusinessType());
                directedMessageDTO.setFromType(UserTypeEnum.PATIENT);
                directedMessageDTO.setTo(groupId);
                directedMessageDTO.setFrom("strongHealthAdmin");
                List<String> users = new ArrayList<>();
                users.add(UserUtil.getEmUserId(consult.getPatientId(), UserTypeEnum.PATIENT));
                directedMessageDTO.setUsers(users);
                Map<String, Object> bodyMap = new ObjectMapper().convertValue(cancelSuccessMsg, Map.class);
                Map<String, Object> imSettingBodyMap = imMsgSettingUtil.loadingImSettingBodyMap(ImMsgSettingUtil.ConfigType.CLOSE_CONSULT);
                bodyMap.putAll(imSettingBodyMap);
                directedMessageDTO.setData(bodyMap);
                directedMessageDTO.setImVisibleSetting(imMsgConfig.getCloseConsultMsgVisibleSetting());
                directedMessageDTO.setImRedDotReminderSetting(imMsgConfig.getCloseConsultMsgRedDotReminderSetting());
                log.info("向患者发送取消消息，doctorPatientGroupId={} ", groupId);
                imMessageHandler.sendDirectedMessage(directedMessageDTO);
            }
        } catch (Exception e) {
            log.error("发送取消成功消息失败， e:{}", e);
        }
    }

    /**
     * 解除禁言
     *
     * @param consult
     * @param patientId
     * @param groupId
     * @param consultOrder
     */
    private void unBlockSendMessage(CureConsult consult, Long patientId, String groupId, CureConsultOrder consultOrder) {
        if (consult.getFree().equals(BusinessConstant.IsFree.NO_FREE)) {
            // 排除使用服务包的情况
            if (!(consultOrder != null && consultOrder.getPayWay() == BusinessConstant.PayWay.SERVICE_PACK)) {
                //解除患者禁言
                log.info("closeConsult调用im服务解除禁言，参数：patientId：[{}]，groupId：[{}]", patientId, groupId);
                CommonResponse<Void> commonResponse = imServiceApi.unblockUserSendMsgToGroup(patientId, groupId);
                log.info("closeConsult调用im服务解除禁言，返回值：[{}]", commonResponse);
            }
        }
    }


    /**
     * 支付回调发送MQ
     *
     * @param payBO
     */
    public void sendPayCallback(NotifyBusinessPayBO payBO) {
        ConsultNotifyPayMsg msg = new ConsultNotifyPayMsg();
        BeanUtils.copyProperties(payBO, msg);
        log.info("收到问诊绑定支付回调,发送MQ处理，msg:{}", msg);
        mqMessageHandler.sendMsg(payCallbackBindTopic, null, msg);
    }

    /**
     * 支付回调绑定
     *
     * @param payBO
     */
    @Transactional(rollbackFor = Exception.class)
    public void handlePayCallbackBind(NotifyBusinessPayBO payBO) {
        //1、根据订单号查询临时表信息
        CureConsultOrderRelation relation = cureConsultOrderRelationService.getOne(Wrappers.<CureConsultOrderRelation>lambdaQuery().eq(CureConsultOrderRelation::getOrderNo, payBO.getOrderSn()));
        log.info("【支付回调绑定】根据订单号查询临时表信息 orderSn:{}, relation:{}", payBO.getOrderSn(), relation);
        if (Objects.isNull(relation)) {
            log.error("【支付回调绑定】根据订单号查询临时表信息为空 orderSn:{}", payBO.getOrderSn());
            return;
        }


        if (payBO.getOrderStatus() != PayServerPayStatusEnum.PAY_SUCCESS.getValue()) {
            log.error("handlePayCallbackBind：支付不成功,order_sn:[{}],payStatus:[{}]，回调参数：[{}]", payBO.getOrderSn(), payBO.getOrderStatus(), payBO);
            return;
        }

        if (relation.getPayStatus() != BusinessConstant.ConsultStatus.TO_BE_CONSULTED) {
            // 非待付款，直接退费
            refundHandler.refundByRealPayFee(relation, payBO.getTotalFee());
            log.warn("【支付回调绑定】handlePayCallback：预支付回调时，非待付款，payBO:[{}]，CureConsultOrderRelation:[{}]", payBO, relation);
            return;
        }
        Long ucDoctorId = relation.getDoctorId();
        Long ucPatientId = relation.getPatientId();

        //校验医患关系
        PatientPersonalDoctorDTO patientPersonalDoctorDTO = patientFacade.selectDoctorAndPatientRelation(ucPatientId, ucDoctorId);
        if (Objects.nonNull(patientPersonalDoctorDTO)) {
            log.warn("【支付回调绑定】已存在医患关系！！！退款 payBO:{}", payBO);
            //退款
            refundHandler.refundByRealPayFee(relation, payBO.getTotalFee());
            return;
        }

        //校验通过 更新临时表支付状态和支付时间
        Wrapper<CureConsultOrderRelation> updateWrapper = Wrappers.<CureConsultOrderRelation>lambdaUpdate()
                .eq(CureConsultOrderRelation::getId, relation.getId())
                .set(CureConsultOrderRelation::getPayTime, payBO.getPayTime())
                .set(CureConsultOrderRelation::getPayWay, BusinessConstant.PayWay.WECHAT)
                .set(CureConsultOrderRelation::getPayStatus, BusinessConstant.PayStatus.SUCCEED);
        cureConsultOrderRelationService.update(updateWrapper);

        //2、绑定医患关系、创建群聊
        String groupId = null;
        try {
            groupId = patientFeign.bindDoctor(ucPatientId, ucDoctorId);
        } catch (Exception e) {
            log.error("【支付回调绑定】支付回调调用patient服务绑定医患创建群聊失败patientId：{}， doctorId：{}", ucPatientId, ucDoctorId, e);
            systemAlarmProducer.sendSystemAlarm("orderSn:" + payBO.getOrderSn() + "支付回调绑定创建群聊失败", "inner/patient/bindDoctorByUcId", e.toString(), 1);
        }
        log.info("【支付回调绑定】支付回调调用patient服务绑定医患创建群聊orderSn:{}, groupId:{}", payBO.getOrderSn(), groupId);

        if (StringUtils.isBlank(groupId)) {
            //调用IM获取群组id
            CommonResponse<String> response = imServicePlus.getGroupId(ucDoctorId, ucPatientId);
            if (Objects.nonNull(response)) {
                groupId = response.getData();
            }
        }
        //3、插入问诊表
        if (StringUtils.isBlank(groupId)) {
            //创建医患群聊失败
            log.error("【支付回调绑定】异常情况！！！获取医患群聊信息失败 patientId：{}， doctorId：{}", ucPatientId, ucDoctorId);
            //groupId设为默认值
            groupId = PatientStartConsultDTO.DEFAULT_GROUP;
        }
        String redisKey = ObjectUtil.equals(relation.getConsultType(), ConsultTypeEnum.IMAGE_TEXT.getValue()) ?
                RedisKeyGenerator.genConsultKey(ucDoctorId, ucPatientId) : RedisKeyGenerator.genNewConsultKey(ucDoctorId, ucPatientId, relation.getConsultType());
        ConsultParamDTO params = new ConsultParamDTO().setConsultRedisKey(redisKey)
                .setUcDoctorId(ucDoctorId)
                .setUcPatientId(ucPatientId)
                .setConsultPrice(0)
                .setGroupId(groupId)
                .setConsultType(BusinessConstant.ConsultType.IMAGE_TEXT)
                .setDoctorAssistantStart(false)
                .setCreatorType(BusinessConstant.CreatorType.PATIENT)
                .setFree(Boolean.FALSE)
                .setConsultPrice(relation.getPrice());
        CureConsult consult = consultService.handleCallBackBind(params);
        log.info("【支付回调绑定】插入问诊成功，id:{}", consult.getId());


        //4、插入问诊订单表
        CureConsultOrder newConsultOrder = new CureConsultOrder();
        newConsultOrder.setConsultId(consult.getId());
        newConsultOrder.setPayStatus(BusinessConstant.PayStatus.TO_BE_PAID);
        newConsultOrder.setOrderNo(relation.getOrderNo());

        newConsultOrder.setShouldPayAmount(relation.getPrice());
        newConsultOrder.setCreatedBy(ucPatientId);
        newConsultOrder.setChangedBy(ucPatientId);
        consultOrderService.save(newConsultOrder);

        log.info("【支付回调绑定】插入问诊订单成功，id:{}", newConsultOrder.getId());
        //5、原回调接口，开启问诊
        handlePayCallback(payBO);
    }

    /**
     * 处理预支付后回调
     * 1.更新问诊状态和开始时间
     * 2.更新问诊订单支付状态和支付时间
     * 3.发送问诊开始系统消息
     * 4.解除患者禁言
     * 5.发送24小时自动关闭mq消息
     * 6.更新redis中问诊状态
     * 7.发送60分钟医生未响应mq消息
     * 8.更改支付订单消息取消状态，使医生不再能取消问诊
     * 9.医生和该患者的问诊次数+1
     * 10.患者停留在支付页面，此时医生已经取消问诊或者超时取消了问诊，而患者又支付成功的情况，要发起退费流程
     *
     * @param payBO
     * @return
     */
    public void handlePayCallback(NotifyBusinessPayBO payBO) {
        log.info("handlePayCallback：处理预问诊回调，参数：[{}]", payBO);
        String orderSn = payBO.getOrderSn();
        Integer orderType = payBO.getOrderType();
        Integer payStatus = payBO.getOrderStatus();

        // 不处理非图文问诊的逻辑
        if (orderType != BusiConstant.MESSAGE_CONSULT_ORDERSN) {
            return;
        }
        if (payStatus != PayServerPayStatusEnum.PAY_SUCCESS.getValue()) {
            log.error("handlePayCallback：支付不成功,order_sn:[{}],payStatus:[{}]，回调参数：[{}]", orderSn, payStatus, payBO);
            return;
        }
        // 根据订单号查问诊订单
        Wrapper<CureConsultOrder> queryWrapper = Wrappers.<CureConsultOrder>lambdaQuery().eq(CureConsultOrder::getOrderNo, orderSn);
        CureConsultOrder consultOrder = consultOrderService.getOne(queryWrapper);
        if (consultOrder == null) {
            log.error("handlePayCallback:根据订单号:[{}]查询不到问诊订单", orderSn);
            return;
        }
        // 根据问诊id查问诊
        Long consultId = consultOrder.getConsultId();
        CureConsult consult = consultService.getOne(Wrappers.<CureConsult>lambdaQuery().eq(CureConsult::getId, consultId));
        if (consult == null) {
            log.error("handlePayCallback:根据问诊id:[{}]查询不到问诊", consultId);
            return;
        }

        Long patientId = consult.getPatientId();
        String groupId = consult.getGroupId();

        /**
         * 处理：患者停留在支付页面，此时医生已经取消问诊或者超时取消了问诊，而患者又支付成功的情况，要发起退费流程
         */
        Integer consultStatus = consult.getConsultStatus();
        if (consultStatus == BusinessConstant.ConsultStatus.AUTO_CANCELED || consultStatus == BusinessConstant.ConsultStatus.DOCTOR_CANCELED) {
            log.warn("handlePayCallback：预支付回调时，问诊已取消，consultId:[{}]，consultStatus:[{}]", consultId, consultStatus);

            // 到这里说明已经支付成功，此时不再校验是否支付成功，直接退费
            refundHandler.refundByRealPayFee(consultOrder, payBO.getTotalFee());

            // 这里不再处理后续的事情，因为有一部分事件已经在【取消】的时候处理过了，有一部分不需要再处理了，比如：发送24小时自动关闭mq消息。
            // 即使支付成功，也不再发送消息
            // 此时订单状态继续保持为【已取消】而不是【支付成功】
            return;
        }

        if (ObjectUtil.equals(consult.getConsultType(), ConsultTypeEnum.IMAGE_TEXT.getValue())) {
            //解除患者禁言
            log.info("handlePayCallback调用im服务解除禁言，参数：patientId：[{}]，groupId：[{}]", patientId, groupId);
            CommonResponse<Void> commonResponse = imServiceApi.unblockUserSendMsgToGroup(patientId, groupId);
            log.info("handlePayCallback调用im服务解除禁言，返回值：[{}]", commonResponse);
        }

        Date now = new Date();
        // 更新问诊订单支付状态和支付时间
        Wrapper<CureConsultOrder> consultOrderUpdateWrapper = Wrappers.<CureConsultOrder>lambdaUpdate()
                .eq(CureConsultOrder::getOrderNo, orderSn)
                .set(CureConsultOrder::getPayTime, payBO.getPayTime())
                .set(CureConsultOrder::getPayWay, BusinessConstant.PayWay.WECHAT)
                .set(CureConsultOrder::getPayStatus, BusinessConstant.PayStatus.SUCCEED);
        consultOrderService.update(consultOrderUpdateWrapper);

        /**
         * 查询当前问诊记录对应付款成功问诊订单的个数
         * successCureConsultOrderCount >= 2 表示本次问诊订单支付回调是来源于【进行中/待接诊】的问诊续费操作
         */
        Integer successCureConsultOrderCount = consultOrderService.getBaseMapper().selectCount(new LambdaQueryWrapper<CureConsultOrder>()
                .eq(CureConsultOrder::getConsultId, consultId)
                .eq(CureConsultOrder::getOrderType, 0)
                .eq(CureConsultOrder::getPayStatus, BusinessConstant.PayStatus.SUCCEED));
        if (successCureConsultOrderCount >= 2 && ObjectUtil.equals(ConsultTypeEnum.IMAGE_TEXT.getValue(), consult.getConsultType())) {
            log.info("执行问诊续费操作的支付回调逻辑");
            String existKey = RedisKeyGenerator.genConsultKey(consult.getDoctorId(), consult.getPatientId());
            redisTemplate.expire(existKey, BusinessConstant.CONSULT_EXIST_EXPIRE_TIME, TimeUnit.DAYS);
            //获取问诊快照配置记录
            ConsultFeeConfigDetail consultFeeConfigDetail = consultFeeConfigDetailMapper.selectOne(new LambdaQueryWrapper<ConsultFeeConfigDetail>().eq(ConsultFeeConfigDetail::getOrderNo, orderSn));
            //获取咨询配置ID
            ConsultFeeConfigEntity consultFeeConfigEntity = consultFeeConfigService.getById(consultFeeConfigDetail.getFreeConfigId());
            //更新问诊记录
            if (consult.getConsultStatus() == BusinessConstant.ConsultStatus.TO_BE_ACCEPTED) {
                //待接诊 -> 重置开始时间
                consult.setStartTime(now);
                redisTemplate.opsForHash().put(existKey, ConsultConstant.CONSULT_CONSULT_TIMESTAMP_KEY, now.getTime());
                consult.setDuration(consult.getDuration() > consultFeeConfigEntity.getDuration() ? consult.getDuration() : consultFeeConfigEntity.getDuration());
            } else {
                //接诊中 -> 更新结束时间
                Date endTime = consult.getEndTime().getTime() > System.currentTimeMillis() + consultFeeConfigEntity.getDuration() * 60 * 1000 ? consult.getEndTime() : new Date(System.currentTimeMillis() + consultFeeConfigEntity.getDuration() * 60 * 1000);
                consult.setEndTime(endTime);
                consult.setDuration((consult.getEndTime().getTime() - consult.getStartTime().getTime()) / 60000);
            }
            consult.setPrice(consultFeeConfigEntity.getCharge().intValue() + consult.getPrice());
            consult.setRemainTimes(consult.getRemainTimes() + consultFeeConfigEntity.getTimes());
            consultService.getBaseMapper().updateById(consult);
            //更新缓存信息
            Object cacheTimes = redisTemplate.opsForHash().get(existKey, ConsultConstant.CONSULT_REMAIN_TIMES_KEY);
            if (Objects.nonNull(cacheTimes)) {
                Long remainTimes = consultFeeConfigEntity.getTimes() + Integer.parseInt(cacheTimes.toString());
                redisTemplate.opsForHash().put(existKey, ConsultConstant.CONSULT_REMAIN_TIMES_KEY, remainTimes);
            }
            Object cacheDuration = redisTemplate.opsForHash().get(existKey, ConsultConstant.CONSULT_DURATION_KEY);
            if (Objects.nonNull(cacheDuration)) {
                redisTemplate.opsForHash().put(existKey, ConsultConstant.CONSULT_DURATION_KEY, consult.getDuration());
            }
            //续费成功IM
            sendRenewalSuccessfulMsg(consult, consultFeeConfigEntity.getCharge(), consultFeeConfigEntity.getTimes());
            //消息透传(40015)
            sendRefreshConsultTimesCmdMessage(consult.getId(), consult.getGroupId(), consult.getRemainTimes());
            //推送微信公众号(好友代付)
            pushPayMsgToUser(payBO, patientId);
            return;
        }

        Integer creatorType = consult.getCreatorType();
        Integer realPayFee = payBO.getTotalFee();
        Long doctorId = consult.getDoctorId();

        ConsultCureMqMsg consultCureMqMsg = ConsultCureMqMsg.builder().consultId(consultId).build();

        LambdaUpdateWrapper<CureConsult> consultUpdateWrapper = new LambdaUpdateWrapper<>();
        consultUpdateWrapper.eq(CureConsult::getId, consultId);
        consultUpdateWrapper.set(CureConsult::getStartTime, now);
        CureConsult cureConsult;
        if (BusinessConstant.CreatorType.DOCTOR == creatorType) {
            // 医生发起的问诊，付成功后进入【问诊中】状态，问诊还未开始
            // 更新问诊状态和开始时间
            consultUpdateWrapper.set(CureConsult::getConsultStatus, BusinessConstant.ConsultStatus.CONSULTING);
            consultService.update(consultUpdateWrapper);
            //患者接受问诊埋点
            cureConsult = consultService.getByConsultId(consultId);
            List<String> list = cureConsultServiceImpl.getRoleNameById(doctorId, patientId);
            //拼接语句，格式为某某患者接受某某医生发起问诊，医生名和患者取doctorVOResult和patientVOResult里面的name字段
            String eventDetailAccept = String.format("%s患者接受%s医生发起问诊", list.get(1), list.get(0));
            consultHandler.handleConsultRecordTrace(cureConsult, eventDetailAccept, BusinessConstant.CreatorType.PATIENT, EventTraceConstant.CONSULT_TRACE_TYPE_ACCEPT);
            // 发送支付成功消息
            PaySuccessMessage paySuccessMessage = PaySuccessMessage.builder().price(realPayFee).consultId(String.valueOf(consultId)).build();
            messageHandler.sendMessageAndExtWithGroupId(UserTypeEnum.PATIENT, String.valueOf(patientId), groupId, MsgTypeEnum.PAYMENT_SUCCESS.getBusinessType(), paySuccessMessage, ImMsgSettingUtil.ConfigType.START_CONSULT);

            // 24h自动关闭mq消息
            //mqMessageHandler.sendDelayMsg(_24hAutoCloseConsultTopic, null, mqDelayLevelProperties.getConsultAutoFinished(), consultCureMqMsg);
            /**
             * 关闭问诊延迟消息(延迟时间非固定,依赖问诊配置)
             */
            mqMessageHandler.sendSelfDefineDelayMsg(_24hAutoCloseConsultTopic, null, cureConsult.getDuration() * 60, consultCureMqMsg);

            // 60分钟医生未响应mq消息
            consultCureMqMsg.setDoctorId(doctorId);
            mqMessageHandler.sendDelayMsg(_60mDoctorNoreplyTopic, null, mqDelayLevelProperties.getDoctorNotReply1h(), consultCureMqMsg);

            // 医生助手da工单：问诊开始后，医生1h内未开处方
            doctorAssistantMqHandler.consultHaveStartedBut1hNotKaifang(doctorId, patientId, consultId, groupId);

            // 更新redis中问诊状态和重置过期时间
            updateRedisConsultInfo(patientId, doctorId, consult, BusinessConstant.ConsultStatus.CONSULTING, BusinessConstant.CreatorType.DOCTOR, now);

            // 更改支付订单消息取消状态，使医生不再能取消问诊
            makePayOrderMessageInvalid(consultId, groupId);
        } else {
            // 患者发起的问诊,支付成功后进入【待接诊】状态，问诊还未开始
            // 更新问诊状态和开始时间
            consultUpdateWrapper.set(CureConsult::getConsultStatus, BusinessConstant.ConsultStatus.TO_BE_ACCEPTED);
            consultService.update(consultUpdateWrapper);
            cureConsult = consultService.getByConsultId(consultId);
            // 患者发起问诊埋点
            //拿到刚保存的问诊单
            if (BusinessConstant.CreatorType.PATIENT == creatorType) {
                List<String> list = cureConsultServiceImpl.getRoleNameById(doctorId, patientId);
                //拼接语句，格式为某某患者向某某医生发起问诊，医生名和患者取doctorVOResult和patientVOResult里面的name字段
                String eventDetail = String.format("%s患者向%s医生发起问诊", list.get(1), list.get(0), ConsultTypeEnum.getNewDescByValue(cureConsult.getConsultType()));
                consultHandler.handleConsultRecordTrace(cureConsult, eventDetail, BusinessConstant.CreatorType.PATIENT, EventTraceConstant.CONSULT_TRACE_TYPE_START);
            } else {
                Result<DaDoctorAssistantVO> daDoctorAssistantVOResult = daDoctorAssistantFacade.selectByUcUserId(consult.getDoctorAssistantId());
                Result<PatientVO> patientVOResult = patientFacade.selectByUcUserId(patientId);
                AssertUtils.notTrue(((!daDoctorAssistantVOResult.isSuccess()) || Objects.isNull(daDoctorAssistantVOResult.getData())), "找不到该医助");
                AssertUtils.notTrue(((!patientVOResult.isSuccess()) || Objects.isNull(patientVOResult.getData())), "找不到该患者");
                //拼接语句，格式为某某患者接受某某医助发起问诊，医助名和患者取doctorVOResult和patientVOResult里面的name字段
                String eventDetail = String.format("%s患者接受%s医助发起问诊", patientVOResult.getData().getName(), daDoctorAssistantVOResult.getData().getRealName());
                consultHandler.handleConsultRecordTrace(cureConsult, eventDetail, BusinessConstant.CreatorType.PATIENT, EventTraceConstant.CONSULT_TRACE_TYPE_ACCEPT);
            }
            // 发送支付成功消息
            // sendPaySuccessSystemMsgToGroup(groupId, doctorId, consultId);

            // 发送导诊咨询接诊提示
            try {
                consultService.sendToGuideMsg(doctorId, patientId, consultId, groupId);
            } catch (Exception e) {
                log.error("发送导诊消息异常ucDoctorId:{}, ucPatientId:{}, consultId:{}, groupId:{} ", doctorId, patientId, consultId, groupId, e);
            }

            // 更新redis中问诊状态和重置过期时间
            updateRedisConsultInfo(patientId, doctorId, consult, BusinessConstant.ConsultStatus.TO_BE_ACCEPTED, BusinessConstant.CreatorType.PATIENT, now);

            // 发送短信提醒医生接诊
            if (ObjectUtil.equals(consult.getConsultType(), ConsultTypeEnum.IMAGE_TEXT.getValue())) {
                // 医生助手da工单：医生1小时未接诊【患者已支付问诊订单】
                doctorAssistantMqHandler.doctor1hNotAcceptConsultWhenPatientPaidConsult(doctorId, patientId, consultId, groupId);
                //15分钟延时消息提示语
                mqMessageHandler.sendSelfDefineDelayMsg(cureNoReceptionMessageTopic, null,
                        cureNoReceptionMessageSecondTestUcDoctorId.contains(doctorId) ? cureNoReceptionMessageSecondTest : cureNoReceptionMessageSecond,
                        CureNoReceptionMqMsg.builder().consultId(consultId).ucDoctorId(doctorId).groupId(groupId).build());
                //同步触发健管工单
                doctorAssistantMqHandler.sendCureNoReceptionToDa(CureNoReceptionMqMsg.builder().consultId(consultId).ucDoctorId(doctorId).groupId(groupId).build());
                smsMqHandler.patientStartConsultToDoctor(doctorId, consultId, patientId);
                // 患者支付成功后，生成【待接诊】医生待办
                doctorAssistantMqHandler.generateDoctorAcceptConsultBacklog(consult);
                // 发送接诊倒计时提醒mq 47小时
                mqMessageHandler.sendSelfDefineDelayMsg(_47hDoctorNotAcceptTopic, null, mqDelayLevelProperties.getDoctorNotAccept47h(), consultCureMqMsg);
                // 发送未接诊自动关闭mq 48小时自动结束
                mqMessageHandler.sendSelfDefineDelayMsg(_48hDoctorAcceptTimeOutTopicNew, null, mqDelayLevelProperties.getDoctorNotAccept48h(), consultCureMqMsg);
            } else if (ObjectUtil.equals(consult.getConsultType(), ConsultTypeEnum.PHONE_CONSULT.getValue())) {
                // 发送电话咨询预约短信通知医生
                smsMqHandler.sendPatientApplyConsultReservationNotice(ConsultTypeEnum.PHONE_CONSULT.getValue(), consultId);
                // 患者支付成功后，生成【电话咨询】医生待办
                doctorAssistantMqHandler.generatePhoneConsultBacklog(consult);
                // 发送未接诊自动关闭mq 24小时自动结束
                mqMessageHandler.sendSelfDefineDelayMsg(_48hDoctorAcceptTimeOutTopicNew, null, consultReservationProperties.getPhoneConsultNotAcceptedDelaySeconds(), consultCureMqMsg);
            } else if (ObjectUtil.equals(consult.getConsultType(), ConsultTypeEnum.AUDIO_VIDEO.getValue())) {
                // 发送视频咨询预约电话通知医生
                smsMqHandler.sendPatientApplyConsultReservationNotice(ConsultTypeEnum.AUDIO_VIDEO.getValue(), consultId);
                // 患者支付成功后，生成【视频咨询】医生待办
                doctorAssistantMqHandler.generateVideoConsultBacklog(consult);
                // 发送未接诊自动关闭mq 24小时自动结束
                mqMessageHandler.sendSelfDefineDelayMsg(_48hDoctorAcceptTimeOutTopicNew, null, consultReservationProperties.getPhoneConsultNotAcceptedDelaySeconds(), consultCureMqMsg);
            }

            if (BusinessConstant.CreatorType.DOCTOR_ASSISTANT == creatorType) {
                QueryWrapper<NotFreeConsultSendPatientDisease> wrapper = new QueryWrapper<>();
                wrapper.lambda().eq(NotFreeConsultSendPatientDisease::getConsultId, consultId)
                        .eq(NotFreeConsultSendPatientDisease::getGroupId, groupId);
                NotFreeConsultSendPatientDisease entity = iNotFreeConsultSendPatientDiseaseService.getOne(wrapper);
                if (entity != null) {
                    //医助发起问诊且选择发送患者病历，患者付费后发送mq
                    doctorAssistantMqHandler.sendPatientDiseaseMqMsg(consultId, groupId);
                }
            }
        }

        if (ObjectUtil.equals(consult.getConsultType(), ConsultTypeEnum.IMAGE_TEXT.getValue())) {
            // 问诊次数+1
            consultService.increaseConsultTimes(doctorId, patientId);

            //推送微信公众号
            pushPayMsgToUser(payBO, patientId);

            //添加问诊对应的病情描述
            MedicalConditionDescriptionDTO dto = MedicalConditionDescriptionDTO.builder()
                    .ucPatientId(patientId).ucDoctorId(doctorId).consultId(consultId).build();
            conditionDescriptionService.saveRecord(dto);

            // 发生卡片消息 就诊人
            consultHandler.sendImCardPatientProfileMediaConsultation(cureConsult);
        } else if (ObjectUtil.equals(consult.getConsultType(), ConsultTypeEnum.PHONE_CONSULT.getValue())) {
            // 咨询申请IM消息
            AbstractConsultReservationImStrategy strategy = imStrategyFactory.getStrategy(ConsultReservationEventTypeEnum.PATIENT_TELEPHONE_CONSULTATION_APPLICATION);
            ConsultReservationInfo reservationInfo = consultReservationInfoService.getByConsultId(consult.getId());
            ConsultReservationMessageRequest request = ConsultReservationMessageRequest.builder()
                    .consult(consult).reservationInfo(reservationInfo).fromUserType(UserTypeEnum.PATIENT).fromUserId(StrUtil.toString(reservationInfo.getUcPatientId()))
                    .eventTypeEnum(ConsultReservationEventTypeEnum.PATIENT_TELEPHONE_CONSULTATION_APPLICATION)
                    .build();
            strategy.sendConsultReservationMessage(request);
            //未确认im提醒
            consultReservationInfoService.sendConsultReservationRemindMq(reservationInfo, cureConsult, ConsultReservationEventTypeEnum.UNCONFIRMED_TIMEOUT_REMINDER_TO_PATIENTS.getValue());
            //电话咨询待确认工单
            sendPhoneConsultReservationConfirmEventMq(reservationInfo, ConsultTypeEnum.PHONE_CONSULT.getValue(),ConsultTypeEnum.PHONE_CONSULT.getValue());
        } else if (ObjectUtil.equals(consult.getConsultType(), ConsultTypeEnum.AUDIO_VIDEO.getValue())) {
            // 咨询申请IM消息
            AbstractConsultReservationImStrategy strategy = imStrategyFactory.getStrategy(ConsultReservationEventTypeEnum.PATIENT_VIDEO_CONSULTATION_APPLICATION);
            ConsultReservationInfo reservationInfo = consultReservationInfoService.getByConsultId(consult.getId());
            ConsultReservationMessageRequest request = ConsultReservationMessageRequest.builder()
                    .consult(consult).reservationInfo(reservationInfo).fromUserType(UserTypeEnum.PATIENT).fromUserId(StrUtil.toString(reservationInfo.getUcPatientId()))
                    .eventTypeEnum(ConsultReservationEventTypeEnum.PATIENT_VIDEO_CONSULTATION_APPLICATION)
                    .build();
            strategy.sendConsultReservationMessage(request);
            //未确认im提醒
            consultReservationInfoService.sendConsultReservationRemindMq(reservationInfo, cureConsult, ConsultReservationEventTypeEnum.UNCONFIRMED_TIMEOUT_REMINDER_TO_PATIENTS_VIDEO.getValue());
            //视频咨询待确认工单
            sendPhoneConsultReservationConfirmEventMq(reservationInfo, ConsultTypeEnum.AUDIO_VIDEO.getValue(),ConsultTypeEnum.AUDIO_VIDEO.getValue());
        }

    }

    /**
     * 处理退费成功回调
     * 1.发送退费成功消息
     *
     * @param refundBO
     */
    public void handleRefundCallback(NotifyBusinessRefundBO refundBO) {
        log.info("handleRefundCallback：处理退款回调，参数:[{}]", refundBO);
        String orderSn = refundBO.getOrderSn();
        if (StringUtils.isBlank(orderSn)) {
            log.error("handleRefundCallback：问诊退款回调订单号为空");
            return;
        }
        Wrapper<CureConsultOrder> eq = Wrappers.<CureConsultOrder>lambdaQuery()
                .eq(CureConsultOrder::getOrderNo, orderSn);
        CureConsultOrder consultOrder = consultOrderService.getOne(eq);
        if (consultOrder == null) {
            log.error("handleRefundCallback：根据订单号:[{}]查不到问诊订单", orderSn);
            return;
        }
        Long consultId = consultOrder.getConsultId();
        CureConsult consult = consultService.getById(consultId);
        if (consult == null) {
            log.error("handleRefundCallback：根据问诊订单的consultId:[{}]查不到问诊", consultId);
            return;
        }

        String groupId = consult.getGroupId();
        Long doctorId = consult.getDoctorId();

        // 发送退费消息
        RefundMessage refundMessage = new RefundMessage();
        refundMessage.setRefundFee(refundBO.getRefundFee());
        messageHandler.sendMessageAndExtWithGroupId(UserTypeEnum.DOCTOR, String.valueOf(doctorId), groupId, MsgTypeEnum.REFUND.getBusinessType(), refundMessage, ImMsgSettingUtil.ConfigType.CLOSE_CONSULT);

    }

    /**
     * 更新redis中问诊状态和重置过期时间
     *
     * @param patientId
     * @param doctorId
     * @param consult
     * @param consultStatus
     * @param now
     * @return
     * @author lx
     * @date 2021/12/28 20:02
     */
    private void updateRedisConsultInfo(Long patientId, Long doctorId, CureConsult consult, int consultStatus, int creatorType, Date now) {
        String existKey = ObjectUtil.equals(consult.getConsultType(), ConsultTypeEnum.IMAGE_TEXT.getValue()) ?
                RedisKeyGenerator.genConsultKey(doctorId, patientId) : RedisKeyGenerator.genNewConsultKey(doctorId, patientId, consult.getConsultType());
        log.info("更新redis中问诊状态和重置过期时间，consultId:{},existKey:{},now:{}", consult.getId(), existKey, now);
        if (redisTemplate.hasKey(existKey)) {
            // 更新redis中问诊状态
            redisTemplate.opsForHash().put(existKey, ConsultConstant.CONSULT_STATUS_KEY, consultStatus);
            // 重置过期时间
            if (BusinessConstant.CreatorType.PATIENT == creatorType) {
                //患者发起的问诊，进入待接诊状态，待接诊有效时间是48小时
                redisTemplate.expire(existKey, BusinessConstant.CONSULT_ACCEPT_EFFECTIVE_HOURS, TimeUnit.HOURS);
            } else {
                //医生发起的问诊，进入问诊中状态，问诊的有效时间是24小时
                redisTemplate.expire(existKey, BusinessConstant.CONSULT_EXIST_EXPIRE_TIME, TimeUnit.DAYS);
            }
            // 缓存待接诊或问诊中的开始时间
            redisTemplate.opsForHash().put(existKey, ConsultConstant.CONSULT_CONSULT_TIMESTAMP_KEY, now.getTime());
        } else {
            log.error("处理支付回调，更新问诊状态和重置过期时间时，发现redis中已经不存在该问诊，consultId:[{}],redisKey:[{}]", consult.getId(), existKey);
        }
    }

    private void pushPayMsgToUser(NotifyBusinessPayBO notifyBusinessPay, Long ucPatientId) {
        try {
            Long payerUserId = notifyBusinessPay.getPayerUserId();
            if (payerUserId.equals(ucPatientId)) {
                return;
            }
            String payUserName;
            if (payerUserId == 0) {
                payUserName = "您的好友";
            } else {
                //支付者id及医生id获取对应姓名
                Result<BusinessUserVO> businessUserVOResult = ucUserFacade.ucId2User(UcUserIdDTO.builder()
                        .ucPatientId(payerUserId).build());
                log.info("调用用户中心根据UCID获取businessUserVOResult businessUserVOResult:{}", businessUserVOResult);

                SimplePatientVO patientVO = businessUserVOResult.getData().getPatientVOS().get(0);
                String mobile = StringUtils.isBlank(patientVO.getMobile()) ? "您的好友" : DesensitizedUtil.mobilePhone(patientVO.getMobile());
                String nickName = StringUtils.isBlank(patientVO.getPatientNickName()) ? mobile : patientVO.getPatientNickName();
                payUserName = StringUtils.isBlank(patientVO.getPatientName()) ? nickName : patientVO.getPatientName();
            }
            List<SimplePatientVO> data = ucUserFacade.ucId2Patient(ucPatientId).getData();
            log.info("调用用户中心根据UCID获取patientId  result:{}", data);
            SimplePatientVO latestPatient = PatientUtil.getLatestPatient(data);
            Long patientId = latestPatient.getPatientId();
            Map<String, Object> paramMap = new HashMap<>();
            paramMap.put("amount", notifyBusinessPay.getTotalFee() / 100F);
            paramMap.put("patientId", patientId);
            paramMap.put("payTime", notifyBusinessPay.getPayTime());
            paramMap.put("payUserName", payUserName);
            //orderType 订单类别 写死 1 商品订单   2 问诊订单
            paramMap.put("orderType", 2);
            patientFeign.messagePublishToWX(2, 13, JSON.toJSONString(paramMap));
            log.info("推送消息成功, orderSn：{}, paramMap:{}", notifyBusinessPay.getOrderSn(), paramMap);
        } catch (Exception e) {
            log.error("推送他人代付消息失败");
        }
    }

    /**
     * 更新支付订单消息的取消状态
     *
     * @param consultId
     * @param groupId
     */
    private void makePayOrderMessageInvalid(Long consultId, String groupId) {
        OrderInvalidDTO orderInvalidDTO = new OrderInvalidDTO();
        orderInvalidDTO.setConsultId(consultId);
        orderInvalidDTO.setGroupId(groupId);
        orderInvalidDTO.setMsgType(MsgTypeEnum.PAYMENT_NOTICE.getBusinessType());
        log.info("调用im服务，更新支付订单消息的取消状态，参数：[{}]", orderInvalidDTO);
        CommonResponse<Void> commonResponse = imServiceApi.orderInvalid(orderInvalidDTO);
        log.info("调用im服务，更新支付订单消息的取消状态，返回值：[{}]", commonResponse);
        if (!commonResponse.isSuccess()) {
            log.error("更新支付订单消息取消状态，更新成不能再取消,CommonResponse:[{}]", commonResponse);
        }
    }

    /**
     * 根据id更新consult
     *
     * @param id
     * @param consultStatus
     * @param endTime
     */
    private void updateConsultById(Long id, Integer consultStatus, Date endTime) {
        Wrapper<CureConsult> consultUpdateWrapper = Wrappers.<CureConsult>lambdaUpdate()
                .eq(CureConsult::getId, id)
                .set(CureConsult::getConsultStatus, consultStatus)
                .set(CureConsult::getEndTime, endTime);
        consultService.update(consultUpdateWrapper);
    }

    /**
     * 医生未回复时 更新退款状态
     *
     * @param cureConsultId
     */
    private void updateRefundStatusById(Long cureConsultId) {
        Wrapper<CureConsult> consultUpdateWrapper = Wrappers.<CureConsult>lambdaUpdate()
                .eq(CureConsult::getId, cureConsultId)
                .set(CureConsult::getRefundStatus, YesNoEnum.YES.getValue());
        consultService.update(consultUpdateWrapper);
    }

    /**
     * 使患者在群中禁言
     *
     * @param patientId
     * @param groupId
     * @return
     * @author lx
     * @date 2021/12/24 10:50
     */
    private void blockPatientSendMessage(Long patientId, String groupId) {
        log.info("closeConsult调用im服务禁言，参数：patientId：[{}]，groupId：[{}]", patientId, groupId);
        CommonResponse<Void> commonResponse = imServiceApi.blockUserSendMsgToGroup(patientId, groupId);
        log.info("closeConsult调用im服务禁言，返回值：[{}]", commonResponse);
        if (commonResponse != null && !commonResponse.isSuccess()) {
            log.error("closeConsult，设置患者禁言失败，原因：" + commonResponse.getMsg());
        }
    }

    /**
     * 医生是否回复患者
     *
     * @param groupId
     * @param startTime
     * @return {@link boolean}
     * @author lx
     * @date 2022/1/4 17:53
     */
    private boolean doctorHasReply(String groupId, Date startTime) {
        boolean hasReply = true;
        log.info("closeConsult调用im服务，查看医生是否响应患者，参数：groupId:[{}],consultStartTime:[{}]", groupId, startTime);
        CommonResponse<Boolean> commonResponse = imServiceApi.doctorStartCure(groupId, startTime.getTime());
        log.info("closeConsult调用im服务，查看医生是否响应患者，返回值：[{}]", commonResponse);
        if (commonResponse != null && commonResponse.isSuccess()) {
            hasReply = commonResponse.getData();
        }
        return hasReply;
    }

    /**
     * 根据不同情况发送不同的自动取消问诊系统消息
     *
     * @param groupId
     * @param consultId
     * @param doctorId
     * @param patientId
     * @param creatorType
     * @return
     * @author lx
     * @date 2021/12/24 16:28
     */
    private void sendAutoCancelSystemMsgToGroup(String groupId, Long consultId, Long doctorId, Long patientId, Integer creatorType) {
        if (BusinessConstant.CreatorType.DOCTOR == creatorType) {
            //发送自动取消im消息
            AutoCanceledConsultMessage autoCanceledConsultMessage = new AutoCanceledConsultMessage();
            autoCanceledConsultMessage.setConsultId(String.valueOf(consultId));
            messageHandler.sendMessageAndExtWithGroupId(UserTypeEnum.PATIENT, String.valueOf(patientId), groupId, MsgTypeEnum.AUTO_CANCEL_CONSULT.getBusinessType(), autoCanceledConsultMessage, ImMsgSettingUtil.ConfigType.CLOSE_CONSULT);
        } else {
            System50Msg system50Msg = new System50Msg();
            String toPatient = PropertiesHolderUtils.getPropertyFromImMsg("msg.patient-start-consult-timeout-not-pay.patient");
            String toBd = PropertiesHolderUtils.getPropertyFromImMsg("msg.patient-start-consult-timeout-not-pay.bd");
            String toDa = PropertiesHolderUtils.getPropertyFromImMsg("msg.patient-start-consult-timeout-not-pay.da");
            system50Msg.setToPatient(toPatient);
            system50Msg.setToDoctor("");
            system50Msg.setToBd(toBd);
            system50Msg.setToDa(toDa);
            String ext = userHandler.getDoctorInfoJsonStringByUcDoctorId(doctorId);
            system50Msg.setExt(ext);
            Map<String, Object> bodyMap = JacksonUtils.beanToMap(system50Msg);
            bodyMap.putAll(imMsgSettingUtil.loadingImSettingBodyMap(ImMsgSettingUtil.ConfigType.CLOSE_CONSULT));
            CustomMessageAndExtDTO customMessageAndExtDTO = CustomMessageAndExtDTO.builder()
                    .groupId(groupId)
                    .msgType(String.valueOf(MsgTypeEnum.PATIENT_START_CONSULT_TIMEOUT_NOT_PAY.getBusinessType()))
                    .bodyMap(bodyMap)
                    .extMap(imMsgSettingUtil.buildImSettingExtMap(ImMsgSettingUtil.ConfigType.CLOSE_CONSULT))
                    .build();
            imMessageHandler.sendCustomMessageAndExtToGroupByAdmin(customMessageAndExtDTO);
        }
    }

    /**
     * 根据不同情况发送不同的关闭问诊系统消息
     *
     * @param groupId
     * @param doctorId
     * @param patientId
     * @param creatorType
     * @param free
     * @return
     * @author lx
     * @date 2021/12/24 16:28
     */
    private void sendCloseSystemMsgToGroup(String groupId, Long doctorId, Long patientId, Integer creatorType, Integer free) {
        if (creatorType.equals(BusinessConstant.CreatorType.DOCTOR)) {
            // 发送问诊结束im消息
            sendNormalCloseMsg(groupId, doctorId);
        } else {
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
                toPatient = PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-accept-free-consult-but-not-reply.patient");
                toDoctor = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-accept-free-consult-but-not-reply.doctor"), patientName);
                toBd = PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-accept-free-consult-but-not-reply.bd");
                toDa = PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-accept-free-consult-but-not-reply.da");
                system50Msg.setToPatient(toPatient);
                system50Msg.setToDoctor(toDoctor);
                system50Msg.setToBd(toBd);
                system50Msg.setToDa(toDa);
                Map<String, Object> bodyMap = JacksonUtils.beanToMap(system50Msg);
                bodyMap.putAll(imMsgSettingUtil.loadingImSettingBodyMap(ImMsgSettingUtil.ConfigType.CLOSE_CONSULT));
                CustomMessageAndExtDTO customMessageAndExtDTO = CustomMessageAndExtDTO.builder()
                        .groupId(groupId)
                        .msgType(String.valueOf(MsgTypeEnum.DOCTOR_ACCEPT_FREE_CONSULT_BUT_NOT_REPLY.getBusinessType()))
                        .bodyMap(bodyMap)
                        .extMap(imMsgSettingUtil.buildImSettingExtMap(ImMsgSettingUtil.ConfigType.CLOSE_CONSULT))
                        .build();
                messageHandler.sendCustomMessageAndExtToGroupByAdmin(customMessageAndExtDTO);
            } else {
                toPatient = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-accept-consult-but-not-reply.patient"), doctorName);
                toDoctor = String.format(PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-accept-consult-but-not-reply.doctor"), patientName);
                toBd = PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-accept-consult-but-not-reply.bd");
                toDa = PropertiesHolderUtils.getPropertyFromImMsg("msg.doctor-accept-consult-but-not-reply.da");
                system50Msg.setToPatient(toPatient);
                system50Msg.setToDoctor(toDoctor);
                system50Msg.setToBd(toBd);
                system50Msg.setToDa(toDa);
                Map<String, Object> bodyMap = JacksonUtils.beanToMap(system50Msg);
                bodyMap.putAll(imMsgSettingUtil.loadingImSettingBodyMap(ImMsgSettingUtil.ConfigType.CLOSE_CONSULT));
                CustomMessageAndExtDTO customMessageAndExtDTO = CustomMessageAndExtDTO.builder()
                        .groupId(groupId)
                        .msgType(String.valueOf(MsgTypeEnum.DOCTOR_ACCEPT_CONSULT_BUT_NOT_REPLY.getBusinessType()))
                        .bodyMap(bodyMap)
                        .extMap(imMsgSettingUtil.buildImSettingExtMap(ImMsgSettingUtil.ConfigType.CLOSE_CONSULT))
                        .build();
                messageHandler.sendCustomMessageAndExtToGroupByAdmin(customMessageAndExtDTO);
            }
        }
    }

    private void sendNormalCloseMsg(String groupId, Long doctorId) {
        String content = PropertiesHolderUtils.getPropertyFromImMsg("msg.consult-end");
        SystemMessage endMsg = SystemMessage.builder().content(content).build();
        //不能以患者身份发送，否者患者微信公众号收不到该消息
        messageHandler.sendMessageAndExtWithGroupId(UserTypeEnum.DOCTOR, String.valueOf(doctorId), groupId, MsgTypeEnum.CONSULT_END.getBusinessType(), endMsg, ImMsgSettingUtil.ConfigType.CLOSE_CONSULT);
    }

    /**
     * 发送支付成功系统消息
     *
     * @param groupId   群组id
     * @param doctorId  医生用户中心id
     * @param consultId 问诊id
     * @return
     * @author lx
     * @date 2021/12/28 9:34
     */
    private void sendPaySuccessSystemMsgToGroup(String groupId, Long doctorId, Long consultId) {
        System50ConsultMsg system50Msg = new System50ConsultMsg();
        String toPatient = PropertiesHolderUtils.getPropertyFromImMsg("msg.patient-start-consult-paid.patient");
        String toDoctor = PropertiesHolderUtils.getPropertyFromImMsg("msg.patient-start-consult-paid.doctor");
        String toBd = PropertiesHolderUtils.getPropertyFromImMsg("msg.patient-start-consult-paid.bd");
        String toDa = PropertiesHolderUtils.getPropertyFromImMsg("msg.patient-start-consult-paid.da");
        system50Msg.setToPatient(toPatient);
        system50Msg.setToDoctor(toDoctor);
        system50Msg.setToBd(toBd);
        system50Msg.setToDa(toDa);
        system50Msg.setConsultId(consultId);
        String ext = userHandler.getDoctorInfoJsonStringByUcDoctorId(doctorId);
        system50Msg.setExt(ext);
        Map<String, Object> bodyMap = JacksonUtils.beanToMap(system50Msg);
        bodyMap.putAll(imMsgSettingUtil.loadingImSettingBodyMap(ImMsgSettingUtil.ConfigType.DOCTOR_TREATED_CONSULT));
        CustomMessageAndExtDTO customMessageAndExtDTO = CustomMessageAndExtDTO.builder()
                .groupId(groupId)
                .msgType(String.valueOf(MsgTypeEnum.PATIENT_START_CONSULT_PAID.getBusinessType()))
                .bodyMap(bodyMap)
                .extMap(imMsgSettingUtil.buildImSettingExtMap(ImMsgSettingUtil.ConfigType.DOCTOR_TREATED_CONSULT))
                .build();
        imMessageHandler.sendCustomMessageAndExtToGroupByAdmin(customMessageAndExtDTO);
    }

    public void sendUnConfirmMq(CureReserveOrder cureReserveOrder, String invalidReason) {
        log.info("tagId_followup_date_unconfirm_invalid_event cureReserveOrder={}", cureReserveOrder);
        FollowupDateDisagreeOrUnConfirmInvalidMqMsg msg = new FollowupDateDisagreeOrUnConfirmInvalidMqMsg();
        msg.setCureReserveId(cureReserveOrder.getId());
        msg.setDoctorId(cureReserveOrder.getDoctorId());
        msg.setUcDoctorId(cureReserveOrder.getUcDoctorId());
        msg.setPatientId(cureReserveOrder.getPatientId());
        msg.setUcPatientId(cureReserveOrder.getUcPatientId());
        msg.setReason(invalidReason);
        mqMessageHandler.sendMsg(doctorAssistantTopic, followupDateUnConfirmTag, msg);
    }

    public void sendDisagreeMq(CureReserveOrder cureReserveOrder, String invalidReason) {
        FollowupDateDisagreeOrUnConfirmInvalidMqMsg msg = new FollowupDateDisagreeOrUnConfirmInvalidMqMsg();
        msg.setUcDoctorId(cureReserveOrder.getUcDoctorId());
        msg.setUcPatientId(cureReserveOrder.getUcPatientId());
        msg.setReason(invalidReason);
        mqMessageHandler.sendMsg(doctorAssistantTopic, followupDateDisagreeTag, msg);
    }

    public void sendTrackMq(CureReserveOrder cureReserveOrder, String invalidReason) {
        FollowupTrackInvalidMqMsg msg = new FollowupTrackInvalidMqMsg();
        msg.setUcDoctorId(cureReserveOrder.getUcDoctorId());
        msg.setUcPatientId(cureReserveOrder.getUcPatientId());
        msg.setReason(invalidReason);
        mqMessageHandler.sendMsg(doctorAssistantTopic, followupTrackTag, msg);
    }

    public void handleCureReserveActionRecordTrace(CureReserveOrder cureReserveInfo, Integer reserveEntry, Integer modifyReserveDateFlag,
                                                   String action, CureReserveOrder beforeUpdateCureReserveInfo, Integer role) {
        log.info("设置复诊预约单埋点开始： handleCureReserveActionRecordTrace:{}, modifyReserveDateFlag:{}, reserveEntry={}", cureReserveInfo, modifyReserveDateFlag, reserveEntry);
        eventTraceSDK.preSaveBusinessEventRecord(new CureReserveActionRecordEvent(), new CureReserveActionRecordEventRecordFactory(adAssistantFeignClient,
                cureReserveInfo, reserveEntry, modifyReserveDateFlag, action, beforeUpdateCureReserveInfo, role));
        log.info("设置复诊预约单埋点结束： handleCureReserveActionRecordTrace:{}, modifyReserveDateFlag:{}, reserveEntry={}", cureReserveInfo, modifyReserveDateFlag, reserveEntry);
    }

    public void handleConsultRecordTrace(CureConsult consult, String eventDetail, Integer coreUserType, String type) {
        AssertUtils.notTrue(Objects.isNull(type), "type参数为空");
        switch (type) {
            case EventTraceConstant.CONSULT_TRACE_TYPE_ACCEPT:
                log.info("接受问诊埋点开始: handleConsultRecordTrace:{},eventDetail:{}", consult, eventDetail);
                eventTraceSDK.preSaveBusinessEventRecord(new AcceptConsultEvent(), new AcceptConsultEventRecordFactory(consult, eventDetail, coreUserType, doctorFeignPlus, patientFeignPlus));
                log.info("接受问诊埋点完成: handleConsultRecordTrace:{},eventDetail:{}", consult, eventDetail);
                break;
            case EventTraceConstant.CONSULT_TRACE_TYPE_START:
                log.info("发起问诊埋点开始: handleConsultRecordTrace:{},eventDetail:{}", consult, eventDetail);
                eventTraceSDK.preSaveBusinessEventRecord(new StartConsultEvent(), new StartConsultEventRecordFactory(consult, eventDetail, coreUserType));
                log.info("发起问诊埋点完成: handleConsultRecordTrace:{},eventDetail:{}", consult, eventDetail);
                break;
            case EventTraceConstant.CONSULT_TRACE_TYPE_REJECT:
                log.info("拒绝问诊埋点开始: handleConsultRecordTrace:{},eventDetail:{}", consult, eventDetail);
                eventTraceSDK.preSaveBusinessEventRecord(new RejectConsultEvent(), new RejectConsultEventRecordFactory(consult, eventDetail, coreUserType));
                log.info("拒绝问诊埋点完成: handleConsultRecordTrace:{},eventDetail:{}", consult, eventDetail);
                break;
            default:
                throw new BusinessException("请输入正确的问诊操作类型");
        }
    }

    private void sendRenewalSuccessfulMsg(CureConsult consult, Long price, Long times) {
        try {
            String patientRenewalSuccessfulStr = String.format(ConsultMsgConstant.PATIENT_RENEWAL_SUCCESSFUL_TO_ASSISTANT, BigDecimalUtil.F2Y(price), times == -1L ? "不限" : times);
            ConsultationMessage consultationMessage = ConsultationMessage.builder()
                    .ucDoctorId(StrUtil.toString(consult.getDoctorId()))
                    .ucPatientId(StrUtil.toString(consult.getPatientId()))
                    .toPatient(String.format(ConsultMsgConstant.PATIENT_RENEWAL_SUCCESSFUL_PRICE, BigDecimalUtil.F2Y(price), times == -1L ? "不限" : times))
                    .toDoctor(patientRenewalSuccessfulStr)
                    .toDa(patientRenewalSuccessfulStr)
                    .toBd(patientRenewalSuccessfulStr)
                    .consultId(StrUtil.toString(consult.getId()))
                    .giftTimes(StrUtil.toString(times))
                    .price(StrUtil.toString(BigDecimalUtil.F2Y(price))).build();
            MsgVO msgVO = imServicePlus.sendCustomMessageToGroupByAdmin(consult.getGroupId(), MsgTypeEnum.PATIENT_RENEW_CONSULTATION.getBusinessType(), BeanUtil.beanToMap(consultationMessage, new HashMap<>(), CopyOptions.create().setIgnoreNullValue(true)));
            log.info("续费成功消息,msgId:{}", msgVO.getMsgId());
        } catch (Exception e) {
            log.error("发送续费成功系统消息失败", e);
        }
    }


    private void sendRefreshConsultTimesCmdMessage(Long cureConsultId, String groupId, Long remainTimes) {
        CmdMessageDTO cmdMessageDTO = new CmdMessageDTO();
        cmdMessageDTO.setChatType("chatgroups");
        cmdMessageDTO.setTo(groupId);
        cmdMessageDTO.setAction(MsgTypeEnum.CMD_REFRESH_CONSULT_TIMES.getBusinessType());
        Map<String, Object> data = Maps.newHashMap();
        data.put("type", 1);
        data.put("consultId", cureConsultId);
        data.put("remainTimes", remainTimes);
        cmdMessageDTO.setData(data);
        imServicePlus.sendCmdMessage(cmdMessageDTO);
    }

    public void sendImCardPatientProfileMediaConsultation(CureConsult cureConsult) {
        log.info("图文咨询 发生就诊人信息卡片开关 0-关 1-开 patientProfileMediaConsultationSwitch={}, cureConsult={}", patientProfileMediaConsultationSwitch, cureConsult);
        if (patientProfileMediaConsultationSwitch == 0) {
            return;
        }

        if (cureConsult == null) {
            log.error("问诊信息为空, 发生卡片失败");
            return;
        }

        if (!Arrays.asList(BusinessConstant.ConsultStatus.CONSULTING, BusinessConstant.ConsultStatus.TO_BE_ACCEPTED).contains(cureConsult.getConsultStatus())) {
            log.info("问诊状态不是待接诊和进行中, 不处理 cureConsult.consultStatus = {}", cureConsult.getConsultStatus());
            return;
        }

        MediaConsultationMessage msg = new MediaConsultationMessage();
        msg.setGroupId(cureConsult.getGroupId()).setCureConsultId(cureConsult.getId()).setUcPatientId(cureConsult.getPatientId()).setUcDoctorId(cureConsult.getDoctorId())
                .setPatientId(getPatientIdByUcPatientId(cureConsult.getPatientId())).setDoctorId(getDoctorIdByUcDoctorId(cureConsult.getDoctorId()));
        PatientProfileCommonVO vo = patientProfileHandler.selectAndGetPatientProfileCommonVO(cureConsult.getPatientId(), cureConsult.getPatientProfileId(), null);
        if (vo != null) {
            msg.setPatientProfileId(vo.getPatientProfileId()).setPatientProfileName(vo.getPatientProfileName())
                    .setGender(vo.getGender()).setAge(vo.getAge()).setRelation(vo.getRelation());
        }
        Map<String, Object> bodyMap = JacksonUtils.beanToMap(msg);
        // 按待接诊场景处理
        bodyMap.putAll(imMsgSettingUtil.loadingImSettingBodyMap(ImMsgSettingUtil.ConfigType.DOCTOR_TREATED_CONSULT));
        CustomMessageAndExtDTO customMessageAndExtDTO = CustomMessageAndExtDTO.builder()
                .groupId(cureConsult.getGroupId())
                .msgType(String.valueOf(MsgTypeEnum.PATIENT_PROFILE_MEDIA_CONSULTATION.getBusinessType()))
                .bodyMap(bodyMap)
                .extMap(imMsgSettingUtil.buildImSettingExtMap(ImMsgSettingUtil.ConfigType.DOCTOR_TREATED_CONSULT))
                .build();
        imMessageHandler.sendCustomMessageAndExtToGroupByAdmin(customMessageAndExtDTO);
    }

    private Long getDoctorIdByUcDoctorId(Long ucDoctorId) {
        if (ucDoctorId != null && ucDoctorId > 0) {
            DoctorVO doctorInfo = doctorFeignPlus.getDoctorInfoByUcDoctorId(ucDoctorId);
            if (doctorInfo != null) {
                return doctorInfo.getId();
            }
        }
        return 0L;
    }

    private Long getPatientIdByUcPatientId(Long ucPatientId) {
        if (ucPatientId != null && ucPatientId > 0) {
            Result<PatientVO> patientVOResult = patientFacade.selectByUcUserId(ucPatientId);
            PatientVO data = patientVOResult.getData();
            if (data != null) {
                return data.getId();
            }
        }
        return 0L;
    }

    private void checkPatientCancelConsult(CureConsult consult, CureConsultOrder consultOrder) {
        if (ObjectUtil.isNull(consultOrder)) {
            throw new BusinessException("订单不存在");
        }
        ConsultReservationInfo reservationInfo = consultReservationInfoService.getByConsultId(consult.getId());
        if (ObjectUtil.isNull(reservationInfo)) {
            throw new BusinessException("电话预约信息不存在");
        }
        LocalDateTime expectedEndTime = reservationInfo.getExpectedEndTime();
        if (ObjectUtil.equals(consult.getConsultStatus(), BusinessConstant.ConsultStatus.TO_BE_ACCEPTED) && ObjectUtil.equals(reservationInfo.getConfirmStatus(), 0) && LocalDateTime.now().isBefore(expectedEndTime)) {
            throw new BusinessException("当前时间不可取消");
        }
        LocalDateTime confirmTime = reservationInfo.getConfirmTime();
        if (ObjectUtil.equals(consult.getConsultStatus(), BusinessConstant.ConsultStatus.TO_BE_ACCEPTED) && ObjectUtil.equals(reservationInfo.getConfirmStatus(), 1) && LocalDateTime.now().isBefore(confirmTime)) {
            throw new BusinessException("当前时间不可取消");
        }
        PatientDoctorCallStatusVO callStatusVO = consultReservationInfoService.getPatientAndDoctorOnTheCall(consult.getId(), consult.getPatientId(), consult.getDoctorId());
        if (BooleanUtil.isTrue(callStatusVO.getIsInCall()) || BooleanUtil.isTrue(callStatusVO.getValidCallRecords())) {
            throw new BusinessException("存在通话不可取消电话咨询");
        }
    }

    private void sendPhoneConsultReservationConfirmEventMq(ConsultReservationInfo info, Integer status, Integer type) {
        log.info("生成BD电话or视频咨询待办,consultId:{},type:{}", info.getConsultId(), type);
        try {
            if (Objects.equals(status, ConsultTypeEnum.PHONE_CONSULT.getValue())) {
                String topic = consultReservationProperties.getPhoneConsultReservationConfirmTopic();
                // 直接生成电话咨询BD待办
                mqMessageHandler.sendMsg(
                        topic,
                        null,
                        buildConfirmEvent(info, ConsultReservationEventTypeEnum.BD_ASSIST_DOCTOR_CONFIRMS_PHONE_CONSULTATION.getValue(),type)
                );
                // 延迟生成电话咨询健管工单
                mqMessageHandler.sendSelfDefineDelayMsg(
                        topic,
                        null,
                        consultReservationProperties.getAssistantPhoneConsultReservationConfirmSeconds(),
                        buildConfirmEvent(info, ConsultReservationEventTypeEnum.DOCTOR_ASSISTANT_ASSIST_DOCTOR_CONFIRMS_PHONE_CONSULTATION.getValue(),type)
                );
            } else if (Objects.equals(status, ConsultTypeEnum.AUDIO_VIDEO.getValue())) {
                String topic = consultReservationProperties.getPhoneConsultReservationConfirmTopic();
                // 直接生成视频咨询BD待办
                mqMessageHandler.sendMsg(
                        topic,
                        null,
                        buildConfirmEvent(info, ConsultReservationEventTypeEnum.BD_ASSIST_DOCTOR_CONFIRMS_VIDEO_CONSULTATION.getValue(), type)
                );
                // 延迟生成视频咨询健管工单
                mqMessageHandler.sendSelfDefineDelayMsg(
                        topic,
                        null,
                        consultReservationProperties.getAssistantPhoneConsultReservationConfirmSeconds(),
                        buildConfirmEvent(info, ConsultReservationEventTypeEnum.DOCTOR_ASSISTANT_ASSIST_DOCTOR_CONFIRMS_VIDEO_CONSULTATION.getValue(),type)
                );
            }
        } catch (Exception e) {
            log.error("电话咨询待确认工单mq发送异常", e);
        }
    }

    private ConsultConfirmedCreateEventMqMsg buildConfirmEvent(ConsultReservationInfo info, Integer eventType, Integer type) {
        return ConsultConfirmedCreateEventMqMsg.builder()
                .ucDoctorId(info.getUcDoctorId())
                .ucPatientId(info.getUcPatientId())
                .patientName(info.getPatientName())
                .consultId(info.getConsultId())
                .expectedStartTime(DateUtil.toDate(info.getExpectedStartTime()))
                .expectedEndTime(DateUtil.toDate(info.getExpectedEndTime()))
                .consultReservationEventType(eventType)
                .consultType(type)
                .build();
    }

    private void destroyRoomByConsultId(Long consultId) {
        log.info("问诊关闭解散房间,consultId:{}", consultId);
        VideoMeetingRoom meetingRoom = videoMeetingRoomService.getByBizIdAndBizType(StrUtil.toString(consultId), MeetingRoomBizTypeEnum.VIDEO_CONSULT.getType());
        if (ObjectUtil.isNotNull(meetingRoom)) {
            thirdPartyFeignPlus.destroyRoom(RoomIdDTO.builder().RoomId(meetingRoom.getRoomId()).build());
        }
    }
}
