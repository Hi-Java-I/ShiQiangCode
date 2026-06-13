package com.drstrong.health.cure.service.handler;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.model.response.schedule.WorkScheduleVO;
import com.drstrong.health.assistant.remote.api.schedule.WorkScheduleServiceApi;
import com.drstrong.health.common.constant.BacklogConstant;
import com.drstrong.health.common.constant.CureReserveConstant;
import com.drstrong.health.common.constant.EventIdConstant;
import com.drstrong.health.common.constant.MqConstant;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.*;
import com.drstrong.health.common.mq.workOrder.business.BizCompleteWorkOrderMqMsg;
import com.drstrong.health.common.mq.workOrder.business.EffectiveScanCodeCreateMqMsg;
import com.drstrong.health.common.utils.JsonUtils;
import com.drstrong.health.cure.config.MqTopicConfig;
import com.drstrong.health.cure.config.RocketMqDelayLevelProperties;
import com.drstrong.health.cure.constants.BusinessConstant;
import com.drstrong.health.cure.entity.ConsultReservationInfo;
import com.drstrong.health.cure.entity.CureConsult;
import com.drstrong.health.cure.entity.ev.EvRemind;
import com.drstrong.health.cure.entity.servicepack.CureReserveOrder;
import com.drstrong.health.cure.enums.ConsultTypeEnum;
import com.drstrong.health.cure.properties.ConsultReservationProperties;
import com.drstrong.health.cure.service.IConsultReservationInfoService;
import com.drstrong.health.cure.service.ICureReserveOrderService;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

@Slf4j
@Service
public class DoctorAssistantMqHandler {

    /**
     * topic: 医生助手工单
     */
    // public static final String TOPIC_DOCTOR_ASSISTANT = MqConstant.TOPID_DOCTOR_ASSISTANT_WORK_ORDER;

    /**
     * tag: 医生助手生成工单统一tag
     */
    public static final String TAG_COMMON_GENERATE = MqConstant.TAGID_WORK_ORDER_GENERATE;

    /**
     * tag: 医生助手工单作废统一tag
     */
    public static final String TAG_COMMON_INVALID = MqConstant.TAGID_WORK_ORDER_EXPIRE;

    /**
     * tag：医生1小时未接诊
     * 延时消息
     * 触发场景1：患者已支付问诊订单，超过1h医生未接诊
     * 触发场景1：患者已发起免费问诊，超过1h医生未接诊
     */
    public static final String DOCTOR_1H_NOT_ACCEPT_CONSULT = MqConstant.TAGID_DOCTOR_ASSISTANT_NO_REPLY_COMPLETE;

    /**
     * tag：医生1小时未接诊(发送健管工单)
     * 延时消息
     * 触发场景1：患者已支付问诊订单，超过1h医生未接诊
     * 触发场景1：患者已发起免费问诊，超过1h医生未接诊
     */
    public static final String DOCTOR_1H_NOT_ACCEPT_CONSULT_TO_DA = MqConstant.TAGID_DOCTOR_ASSISTANT_NO_REPLY_COMPLETE_TO_DA;

    /**
     * tag：问诊开始后，医生1h内未开处方
     * 延时消息
     * 触发场景1：患者发起的问诊；医生接诊时
     * 触发场景2：医生发起的问诊：1发起免费问诊时，2发起付费问诊，患者支付成功后
     */
    public static final String CONSULT_HAVE_STARTED_BUT_1H_NOT_KAIFANG = "tagId_doctor_prescription_delay";

    /**
     * tag：医助帮助患者发起付费问诊，问诊付费后
     * 触发场景：医助帮助患者发起付费问诊，患者付费后，需要发送就医记录至群聊中
     */
    public static final String PATIENT_PAY_FOR_ASSISTANT_HELP_CONSULT = MqConstant.TAGID_PATIENT_PAY_FOR_ASSISTANT_HELP_CONSULT;

    @Autowired
    UserHandler userHandler;

    @Autowired
    MqMessageHandler mqMessageHandler;

    @Autowired
    RocketMqDelayLevelProperties mqDelayLevelProperties;

    @Autowired
    ImServiceApi imServiceApi;

    @Autowired
    ICureReserveOrderService cureReserveOrderService;

    @Autowired
    WorkScheduleServiceApi workScheduleServiceApi;

    @Resource
    private MqTopicConfig mqTopicConfig;

    @Value("${health.cure.rocketmq.topic.doctor-assistant-work-order}")
    private String adWorkOrderTopic;

    @Value("${health.cure.rocketmq.topic.doctor-assistant-send-msg}")
    private String daSendMsgTopic;

    @Value("${health.cure.rocketmq.topic.backlog}")
    private String backlogTopic;

    @Value("${health.cure.letao.date.reserve.topic}")
    private String letaoDateTopic;

    @Value("${health.cure.rocketmq.topic.schedule}")
    private String scheduleTopic;

    @Value("${doctor.assistant.send.event.topic}")
    private String doctorAssistantTopic;

    @Value("${reminder.invalid.event.tag}")
    private String reminderInvalidEventTag;

    @Value("${to.be.received.invalid.event.tag}")
    private String toBeReceivedInvalidEventTag;

    @Value("${doctor.assistant.biz.complete.event.tag}")
    private String workOrderBizCompleteTag;

    @Value("${doctor.assistant.tobereceived.create.event.tag}")
    private String toBeReceivedCreateEventTag;

    @Value("${effective.sacn.code.create.event.tag}")
    private String effectiveScanCodeCreateEventTag;

    @Value("${doctor.assistant.doctor.not.replay.event.tag}")
    private String doctorNotReplayTag;

    @Value("${doctor.not.replay.time:3600}")
    private Long doctorNotReplayTime;

    @Value("${doctor.not.replay.time.test:15}")
    private Long doctorNotReplayTimeTest;

    @Value("#{'${health.cure.rocketmq.topic.cure-no-reception-second-test-ucdoctorid:}'.split(',')}")
    private List<Long> cureNoReceptionMessageSecondTestUcDoctorId = new ArrayList<>();

    @Resource
    private ConsultReservationProperties consultReservationProperties;

    @Resource
    private IConsultReservationInfoService consultReservationInfoService;


    /**
     * 医生1小时未接诊【患者已发起免费问诊】
     * 患者发起免费问诊触发
     * @param ucDoctorId
     * @param ucPatientId
     * @param consultId
     * @return
     * @author lx
     * @date 2021/12/31 10:33
     */
    public void doctor1hNotAcceptConsultWhenPatientStartFreeConsult(Long ucDoctorId, Long ucPatientId, Long consultId, String groupId) {
        DoctorAssistantMqMsg msg = getDoctorAssistantMqMsgInstance(ucDoctorId, ucPatientId, consultId, groupId, EventIdConstant.FREE_CONSULT_DOCTOR_NOT_REPLY);
        //mqMessageHandler.sendDelayMsg(TOPIC_DOCTOR_ASSISTANT, DOCTOR_1H_NOT_ACCEPT_CONSULT, mqDelayLevelProperties.getDoctorNotAccept1h(), msg);
        // 修改为15分钟
        mqMessageHandler.sendSelfDefineDelayMsg(adWorkOrderTopic, DOCTOR_1H_NOT_ACCEPT_CONSULT, mqDelayLevelProperties.getDoctorNotReplay(), msg);

//        //同步触发健管工单
//        mqMessageHandler.sendSelfDefineDelayMsg(adWorkOrderTopic, DOCTOR_1H_NOT_ACCEPT_CONSULT_TO_DA, doctorNotReplayTime, msg);
    }

    /**
     * 医生1小时未接诊【作废工单】【患者已发起免费问诊】
     * 医生拒诊或接诊时触发
     * @param ucDoctorId
     * @param ucPatientId
     * @param consultId
     * @return
     * @author lx
     * @date 2021/12/31 10:33
     */
    public void invalidDoctor1hNotAcceptConsultWhenPatientStartFreeConsult(Long ucDoctorId, Long ucPatientId, Long consultId, String groupId) {
        DoctorAssistantMqMsg msg = getDoctorAssistantMqMsgInstance(ucDoctorId, ucPatientId, consultId, groupId, EventIdConstant.FREE_CONSULT_DOCTOR_NOT_REPLY);
        mqMessageHandler.sendMsg(adWorkOrderTopic, TAG_COMMON_INVALID, msg);
    }

    /**
     * 医生1小时未接诊【患者已支付问诊订单】
     * 支付回调触发
     * @param ucDoctorId
     * @param ucPatientId
     * @param consultId
     * @return
     * @author lx
     * @date 2021/12/31 10:33
     */
    public void doctor1hNotAcceptConsultWhenPatientPaidConsult(Long ucDoctorId, Long ucPatientId, Long consultId, String groupId) {
        DoctorAssistantMqMsg msg = getDoctorAssistantMqMsgInstance(ucDoctorId, ucPatientId, consultId, groupId, EventIdConstant.PAYMENT_CONSULT_DOCTOR_NOT_REPLY);
        //mqMessageHandler.sendDelayMsg(TOPIC_DOCTOR_ASSISTANT, DOCTOR_1H_NOT_ACCEPT_CONSULT, mqDelayLevelProperties.getDoctorNotAccept1h(), msg);
        // 修改为15分钟
        mqMessageHandler.sendSelfDefineDelayMsg(adWorkOrderTopic, DOCTOR_1H_NOT_ACCEPT_CONSULT, mqDelayLevelProperties.getDoctorNotReplay(), msg);

//        //同步触发健管工单
//        mqMessageHandler.sendSelfDefineDelayMsg(adWorkOrderTopic, DOCTOR_1H_NOT_ACCEPT_CONSULT_TO_DA, doctorNotReplayTime, msg);

    }

    public void sendCureNoReceptionToDa(CureNoReceptionMqMsg cureNoReceptionMqMsg) {
        //同步触发健管工单
        mqMessageHandler.sendSelfDefineDelayMsg(adWorkOrderTopic, DOCTOR_1H_NOT_ACCEPT_CONSULT_TO_DA,
                cureNoReceptionMessageSecondTestUcDoctorId.contains(cureNoReceptionMqMsg.getUcDoctorId()) ? doctorNotReplayTimeTest : doctorNotReplayTime, cureNoReceptionMqMsg);
    }


    /**
     * 医生1小时未接诊【作废工单】【患者已支付问诊订单】
     * 医生拒诊或接诊时触发
     * @param ucDoctorId
     * @param ucPatientId
     * @param consultId
     * @return
     * @author lx
     * @date 2021/12/31 10:33
     */
    public void invalidDoctor1hNotAcceptConsultForPatientPaidConsult(Long ucDoctorId, Long ucPatientId, Long consultId, String groupId) {
        DoctorAssistantMqMsg msg = getDoctorAssistantMqMsgInstance(ucDoctorId, ucPatientId, consultId, groupId, EventIdConstant.PAYMENT_CONSULT_DOCTOR_NOT_REPLY);
        mqMessageHandler.sendMsg(adWorkOrderTopic, TAG_COMMON_INVALID, msg);
    }




    /**
     * 医生拒诊【患者已发起免费问诊】
     * 医生拒绝患者的免费问诊时触发
     * @param ucDoctorId
     * @param ucPatientId
     * @param consultId
     * @return
     * @author lx
     * @date 2021/12/31 10:33
     */
    public void doctorRejectConsultWhenPatientStartFreeConsult(Long ucDoctorId, Long ucPatientId, Long consultId, String groupId) {
        DoctorAssistantMqMsg msg = getDoctorAssistantMqMsgInstance(ucDoctorId, ucPatientId, consultId, groupId, EventIdConstant.FREE_CONSULT_DOCTOR_REFUSE);
        mqMessageHandler.sendMsg(adWorkOrderTopic, TAG_COMMON_GENERATE, msg);
    }
    /**
     * 医生拒诊【作废工单】【发起免费问诊】
     * 医生和患者发起免费问诊时触发
     * @param ucDoctorId
     * @param ucPatientId
     * @param consultId
     * @return
     * @author lx
     * @date 2021/12/31 10:33
     */
    public void invalidDoctorRejectConsultWhenStartFreeConsult(Long ucDoctorId, Long ucPatientId, Long consultId, String groupId) {
        DoctorAssistantMqMsg msg = getDoctorAssistantMqMsgInstance(ucDoctorId, ucPatientId, consultId, groupId, EventIdConstant.FREE_CONSULT_DOCTOR_REFUSE);
        mqMessageHandler.sendMsg(adWorkOrderTopic, TAG_COMMON_INVALID, msg);
    }
    /**
     * 医生拒诊【患者已支付问诊订单】
     * 医生拒绝患者的付费问诊触发
     * @param ucDoctorId
     * @param ucPatientId
     * @param consultId
     * @return
     * @author lx
     * @date 2021/12/31 10:33
     */
    public void doctorRejectConsultWhenPatientPaidConsult(Long ucDoctorId, Long ucPatientId, Long consultId, String groupId) {
        DoctorAssistantMqMsg msg = getDoctorAssistantMqMsgInstance(ucDoctorId, ucPatientId, consultId, groupId, EventIdConstant.PAYMENT_CONSULT_DOCTOR_REFUSE);
        mqMessageHandler.sendMsg(adWorkOrderTopic, TAG_COMMON_GENERATE, msg);
    }
    /**
     * 医生拒诊【作废工单】【发起付费问诊】
     * 医生和患者发起付费问诊时触发
     * @param ucDoctorId
     * @param ucPatientId
     * @param consultId
     * @return
     * @author lx
     * @date 2021/12/31 10:33
     */
    public void invalidDoctorRejectConsultWhenStartNotFreeConsult(Long ucDoctorId, Long ucPatientId, Long consultId, String groupId) {
        DoctorAssistantMqMsg msg = getDoctorAssistantMqMsgInstance(ucDoctorId, ucPatientId, consultId, groupId, EventIdConstant.PAYMENT_CONSULT_DOCTOR_REFUSE);
        mqMessageHandler.sendMsg(adWorkOrderTopic, TAG_COMMON_INVALID, msg);
    }



    /**
     * 问诊开始后，医生1h内未开处方
     * 患者发起的问诊；医生接诊时
     * 医生发起的问诊：1发起免费问诊时，2发起付费问诊，患者支付成功后
     * @param ucDoctorId
     * @param ucPatientId
     * @param consultId
     * @return
     * @author lx
     * @date 2021/12/31 10:33
     */
    public void consultHaveStartedBut1hNotKaifang(Long ucDoctorId, Long ucPatientId, Long consultId, String groupId) {
        DoctorAssistantMqMsg msg = getDoctorAssistantMqMsgInstance(ucDoctorId, ucPatientId, consultId, groupId, EventIdConstant.CONSULT_DOCTOR_NOT_RECOM);
        //获取一小时前时间
        msg.setAlternateField( Date.from(LocalDateTime.now(ZoneId.systemDefault()).plusHours(-1).atZone(ZoneId.systemDefault()).toInstant()).getTime()+"");
        mqMessageHandler.sendDelayMsg(adWorkOrderTopic, CONSULT_HAVE_STARTED_BUT_1H_NOT_KAIFANG, mqDelayLevelProperties.getDoctorNotkaifang1h(), msg);
    }
    /**
     * 问诊开始后，医生1h内未开处方【作废工单】【问诊结束】
     * 问诊结束时触发
     * @param ucDoctorId
     * @param ucPatientId
     * @param consultId
     * @return
     * @author lx
     * @date 2021/12/31 10:33
     */
    public void invalidConsultHaveStartedBut1hNotKaifang(Long ucDoctorId, Long ucPatientId, Long consultId, String groupId) {
        DoctorAssistantMqMsg msg = getDoctorAssistantMqMsgInstance(ucDoctorId, ucPatientId, consultId, groupId, EventIdConstant.CONSULT_DOCTOR_NOT_RECOM);
        mqMessageHandler.sendMsg(adWorkOrderTopic, TAG_COMMON_INVALID, msg);
    }

    /**
     * 发起问诊后1h内医生未接诊
     * 发送MQ医助生成工单
     * @param msg
     * @author liping
     * @date 2022/01/05
     */
    public void doctorRefuseConsultGenerateOrder(DoctorAssistantMqMsg msg) {
        mqMessageHandler.sendMsg(adWorkOrderTopic, TAG_COMMON_GENERATE, msg);
    }

    /**
     * 发起问诊后1h内医生未接诊
     * 发送MQ健管生成工单
     * @param msg
     * @author liping
     * @date 2022/01/05
     */
    public void doctorRefuseConsultGenerateOrderToDa(ToBeReceivedCreateEventMqMsg toBeReceivedCreateEventMqMsg) {
        mqMessageHandler.sendMsg(doctorAssistantTopic, doctorNotReplayTag, toBeReceivedCreateEventMqMsg);
    }


    /**
     * 发起预约单后销售2h未确认
     * 发送MQ医助生成工单
     *
     * @param doctorId
     * @param patientId
     */
    public void appointment2hNotContacted(Long doctorId, Long patientId, String businessId, String groupId) {
        DoctorAssistantMqMsg msg = getDoctorAssistantMqMsgInstance(doctorId, patientId, 0L, groupId, EventIdConstant.APPOINTMENT_CONTACT);
        msg.setBusinessId(businessId);
        mqMessageHandler.sendMsg(adWorkOrderTopic, TAG_COMMON_GENERATE, msg);
    }

    /**
     * 发起预约单后销售2h未确认【作废工单】
     * 确认预约,取消预约触发
     *
     * @param doctorId
     * @param patientId
     */
    public void invalidAppointment2hNotContacted(Long doctorId, Long patientId, String businessId, String groupId) {
        DoctorAssistantMqMsg msg = getDoctorAssistantMqMsgInstance(doctorId, patientId, 0L, groupId, EventIdConstant.APPOINTMENT_CONTACT);
        msg.setBusinessId(businessId);
        mqMessageHandler.sendMsg(adWorkOrderTopic, TAG_COMMON_INVALID, msg);
    }



    /**
     * 患者24小时未填问诊评价【工单】
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @param consultId
     * @return
     * @author lx
     * @date 2022/4/26 14:55
     */
    public void patientNotEvaluateConsult(Long ucDoctorId, Long ucPatientId, Long consultId, String groupId) {
        DoctorAssistantMqMsg msg = getDoctorAssistantMqMsgInstance(ucDoctorId, ucPatientId, consultId, groupId, EventIdConstant.PATIENT_NOT_EVALUATE_CONSULT);
        mqMessageHandler.sendMsg(adWorkOrderTopic, TAG_COMMON_GENERATE, msg);
    }
    /**
     * 患者24小时未填问诊评价【作废工单】
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @param consultId
     * @return
     * @author lx
     * @date 2022/4/26 15:30
     */
    public void invalidPatientNotEvaluateConsult(Long ucDoctorId, Long ucPatientId, Long consultId, String groupId) {
        DoctorAssistantMqMsg msg = getDoctorAssistantMqMsgInstance(ucDoctorId, ucPatientId, consultId, groupId, EventIdConstant.PATIENT_NOT_EVALUATE_CONSULT);
        mqMessageHandler.sendMsg(adWorkOrderTopic, TAG_COMMON_INVALID, msg);
    }


    /**
     * 组装医助工单mq消息实体
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @param consultId
     * @param groupId
     * @param eventId
     * @return {@link DoctorAssistantMqMsg}
     * @author lx
     * @date 2021/12/29 15:28
     */
    public DoctorAssistantMqMsg getDoctorAssistantMqMsgInstance(Long ucDoctorId, Long ucPatientId, Long consultId, String groupId, String eventId) {
        DoctorAssistantMqMsg doctorAssistantMqMsg = new DoctorAssistantMqMsg();
        doctorAssistantMqMsg.setUcDoctorId(ucDoctorId);
        doctorAssistantMqMsg.setUcPatientId(ucPatientId);
        doctorAssistantMqMsg.setBusinessId(consultId.toString());
        doctorAssistantMqMsg.setDoctorPatientGroupId(groupId);
        doctorAssistantMqMsg.setEventId(eventId);
        UserHandler.IdVO idVO = userHandler.getIdInfoByUcDoctorIdAndUcPatientId(ucDoctorId, ucPatientId);
        if (idVO != null) {
            doctorAssistantMqMsg.setDoctorId(idVO.getDoctorId());
            doctorAssistantMqMsg.setPatientId(idVO.getPatientId());
        }
        return doctorAssistantMqMsg;

    }

    /**
     * 医助发起问诊且选择发送患者病历，患者付费后发送MQ
     * @param consultId
     * @param groupId
     */
    public void sendPatientDiseaseMqMsg(Long consultId, String groupId) {
        SendPatientDiseaseMqMsg msg = getSendPatientDiseaseMqMsgInstance(consultId, groupId);
        mqMessageHandler.sendMsg(daSendMsgTopic, PATIENT_PAY_FOR_ASSISTANT_HELP_CONSULT, msg);
    }

    /**
     * 组装发送患者就医记录mq消息实体
     * @param consultId
     * @param groupId
     * @return
     */
    public SendPatientDiseaseMqMsg getSendPatientDiseaseMqMsgInstance(Long consultId, String groupId) {
        SendPatientDiseaseMqMsg sendPatientDiseaseMqMsg = new SendPatientDiseaseMqMsg();
        sendPatientDiseaseMqMsg.setConsultId(consultId);
        sendPatientDiseaseMqMsg.setGroupId(groupId);
        return sendPatientDiseaseMqMsg;
    }

    /**
     * 发送线下预约挂号医生待办
     * @param msg
     * @author xushaohua
     * @date 2022/07/06
     */
    public void sendDoctorBacklogMqMsg(BacklogMqMsg msg) {
        mqMessageHandler.sendMsg(backlogTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, msg);
    }

    /**
     * 发送乐桃日程
     * @param msg
     * @author xck
     * @date 2024/04/29
     */
    public void sendLeTaoTaskMqMsg(LeTaoTaskRemoteMqMsg msg) {
        mqMessageHandler.sendMsg(letaoDateTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, msg);
    }

    /**
     * 发送线下预约挂号医生待办 延时
     * @param msg
     * @author xushaohua
     * @date 2022/07/06
     */
    public void sendDelayDoctorBacklogMqMsg(BacklogMqMsg msg, long delaySeconds) {
        mqMessageHandler.sendSelfDefineDelayMsg(backlogTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, delaySeconds, msg);
    }

    /**
     * 生成【医生接诊】待办：当医生处于待接诊时（1患者发起免费问诊后；2患者发起付费问诊并支付成功后）
     *
     * @param cureConsult
     */
    public void generateDoctorAcceptConsultBacklog(CureConsult cureConsult) {
        try {
            BacklogMqMsg backlogMqMsg = cureConsult2BacklogMqMsg(cureConsult);
            // 生成和关闭代办使用的同一个topic，用消息体中的字段区分这两个场景
            backlogMqMsg.setBacklogOperation(BacklogOperationEnum.DOCTOR_ACCEPT_CONSULT_GENERATE.getValue());
            mqMessageHandler.sendMsg(backlogTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, backlogMqMsg);
        } catch (Exception e) {
            log.error("生成【医生待接诊】待办异常,cureConsult={}", cureConsult, e);
        }
    }
    private BacklogMqMsg cureConsult2BacklogMqMsg(CureConsult cureConsult){
        Long consultId = cureConsult.getId();
        Long ucDoctorId = cureConsult.getDoctorId();
        Long ucPatientId = cureConsult.getPatientId();
        DoctorVO doctorVO = userHandler.getDoctorInfoByUcDoctorId(ucDoctorId);
        Long doctorId = Optional.ofNullable(doctorVO).map(DoctorVO::getId).orElseThrow(() -> new BusinessException("获取医生信息失败"));
        PatientVO patientVO = userHandler.getPatientInfoByUcDoctorIdAndUcPatientId(ucDoctorId, ucPatientId);
        return new BacklogMqMsg()
                .setOwnerId(doctorId)
                .setUcOwnerId(ucDoctorId)
                .setBacklogOwnerType(BacklogConstant.BACKLOG_OWNER_TYPE_DOCTOR)
                .setBacklogType(BacklogTypeEnum.DOCTOR_ACCEPT_CONSULT.getValue())
                .setBusinessType(BacklogBusinessTypeEnum.DOCTOR_ACCEPT_CONSULT.getValue())
                .setPriority(BacklogConstant.PRIORITY_DEFAULT)
                .setBacklogStatus(BacklogConstant.BACKLOG_STATUS_TODO)
                .setBacklogTitle(BacklogBusinessTypeEnum.DOCTOR_ACCEPT_CONSULT.getDesc())
                .setBacklogContent(getDoctorAcceptConsultBacklogContent(patientVO))
                .setBusinessId(consultId)
                // 备注字段存医患群组id，客户端用来跳转im页面
                .setRemark(cureConsult.getGroupId())
                .setBacklogToIdentity(UserTypeEnum.PATIENT.getValue())
                .setBacklogToUserId(ucPatientId)
                .setBusinessStatus(BusinessConstant.ConsultStatus.TO_BE_ACCEPTED)
                .setExpiredTime(DateUtils.addDays(new Date(), 2))
                .setRemindTime(DateUtils.addDays(new Date(), 2))
                .setCreatedByIdentity(UserTypeEnum.PATIENT.getValue())
                .setCreatedBy(ucPatientId)
                .setChangedBy(ucPatientId);
    }

    public String getDoctorAcceptConsultBacklogContent(PatientVO patientVO){
        if (Objects.nonNull(patientVO)) {
            String patientName = StringUtils.isNotBlank(patientVO.getName()) ? patientVO.getName() : patientVO.getNickName();
            return String.format(BacklogConstant.BACKLOG_CONTENT_DOCTOR_ACCEPT_CONSULT, patientName);
        }
        return "";
    }

    /**
     * 关闭【医生待接诊】待办：
     * 触发条件：1医生接诊后；2医生拒诊
     *
     * @param businessId
     */
    public void closeDoctorAcceptConsultBacklog(Long businessId) {
        try {
            BacklogMqMsg backlogMqMsg = new BacklogMqMsg().setBusinessId(businessId);
            // 生成和关闭代办使用的同一个topic，用消息体中的字段区分这两个场景
            backlogMqMsg.setBacklogOperation(BacklogOperationEnum.DOCTOR_ACCEPT_CONSULT_CLOSE.getValue());
            // 用来选择策略类
            backlogMqMsg.setBacklogType(BacklogTypeEnum.DOCTOR_ACCEPT_CONSULT.getValue());
            mqMessageHandler.sendMsg(backlogTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, backlogMqMsg);
        } catch (Exception e) {
            log.error("关闭【医生待接诊】待办异常,consultId={}", businessId, e);
        }
    }

    /**
     * 自动失效【医生待接诊】待办：
     * 触发条件：医生超时未接诊
     *
     * @param businessId
     */
    public void expireDoctorAcceptConsultBacklog(Long businessId) {
        try {
            BacklogMqMsg backlogMqMsg = new BacklogMqMsg().setBusinessId(businessId);
            backlogMqMsg.setBacklogOperation(BacklogOperationEnum.DOCTOR_ACCEPT_CONSULT_EXPIRE.getValue());
            // 用来选择策略类
            backlogMqMsg.setBacklogType(BacklogTypeEnum.DOCTOR_ACCEPT_CONSULT.getValue());
            mqMessageHandler.sendMsg(backlogTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, backlogMqMsg);
        } catch (Exception e) {
            log.error("自动失效【医生待接诊】待办异常,consultId={}", businessId, e);
        }
    }

    /**
     * 新增复诊日期逻辑修改，先查询是否存在，再走新增或修改逻辑
     *
     * @param reserve
     */
    public void saveOrUpdateReserveSchedule(CureReserveOrder reserve) {
        Result<WorkScheduleVO> workScheduleVOResult = workScheduleServiceApi.selectByBusinessTypeAndId(ScheduleBusinessTypeEnum.CURE_RESERVE.getValue(), reserve.getId().toString());
        if (!workScheduleVOResult.isSuccess()) {
            log.error("根据唯一码查询日程失败e:{} reserve:{} ", workScheduleVOResult.getMsg(), reserve);
            return;
        }

        //存在数据则修改，不存在则新增
        if (Objects.isNull(workScheduleVOResult.getData())) {
            log.info("新增医生复诊日期reserve：{}", reserve);
            generateReserveSchedule(reserve);
        } else {
            log.info("修改医生复诊日期reserve：{}", reserve);
            updateReserveSchedule(reserve);
        }
    }

    /**
     * 医生确认预约挂号后，生成预约挂号日程
     *
     * @param reserve
     */
    public void generateReserveSchedule(CureReserveOrder reserve) {
        try {
            ScheduleGenerateMqMsg scheduleGenerateMqMsg = new ScheduleGenerateMqMsg();
            scheduleGenerateMqMsg.setBusinessId(reserve.getId().toString());
            scheduleGenerateMqMsg.setBusinessType(ScheduleBusinessTypeEnum.CURE_RESERVE.getValue());
            scheduleGenerateMqMsg.setUcOwnerId(reserve.getUcDoctorId());
            scheduleGenerateMqMsg.setOwnerId(reserve.getDoctorId());
            scheduleGenerateMqMsg.setOwnerType(UserTypeEnum.DOCTOR.getValue());
            scheduleGenerateMqMsg.setContent("患者："+ reserve.getPatientName());
            scheduleGenerateMqMsg.setRemindTime(reserve.getReserveDate());
            scheduleGenerateMqMsg.setCreatedByIdentity(UserTypeEnum.DOCTOR.getValue());
            scheduleGenerateMqMsg.setCreatedBy(reserve.getUcDoctorId());
            //根据线上线下区分
            if (Objects.equals(reserve.getRevisitType(),CureReserveConstant.REVISIT_TYPE_ONLINE)){
                scheduleGenerateMqMsg.setTitle(ScheduleBusinessTypeEnum.NEW_ONLINE_CONSULT.getTitle());
            }else if (Objects.equals(reserve.getRevisitType(),CureReserveConstant.REVISIT_TYPE_OFFLINE)){
                scheduleGenerateMqMsg.setTitle(ScheduleBusinessTypeEnum.NEW_OFFLINE_CONSULT.getTitle());
            }
            mqMessageHandler.sendMsg(scheduleTopic, MqConstant.TAGID_SCHEDULE_GENERATE, scheduleGenerateMqMsg);
        } catch (Exception e) {
            log.error("医生确认预约挂号后，生成预约挂号日程失败,CureReserveOrder={}", reserve, e);
        }
    }

    /**
     * 取消预约挂号后，删除预约挂号日程
     *
     * @param reserveId 预约挂号id
     * @param changedBy 取消人
     */
    public void deleteReserveSchedule(Long reserveId, Long changedBy) {
        try {
            ScheduleModifyMqMsg scheduleModifyMqMsg = new ScheduleModifyMqMsg();
            scheduleModifyMqMsg.setBusinessId(reserveId.toString());
            scheduleModifyMqMsg.setBusinessType(ScheduleBusinessTypeEnum.CURE_RESERVE.getValue());
            scheduleModifyMqMsg.setDeleteFlag(true);
            scheduleModifyMqMsg.setChangedBy(changedBy);
            mqMessageHandler.sendMsg(scheduleTopic, MqConstant.TAGID_SCHEDULE_MODIFY, scheduleModifyMqMsg);
        } catch (Exception e) {
            log.error("取消预约挂号后，删除预约挂号日程失败,reserveId={}", reserveId, e);
        }
    }

    /**
     * 取消预约挂号后，批量删除预约挂号日程（只是封装，还是for循环调用）
     *
     * @param reserveIdList 预约挂号id
     * @param changedBy 取消人
     */
    public void deleteReserveScheduleList(List<Long> reserveIdList, Long changedBy) {
        try {
            for (Long reserveId:reserveIdList){
                ScheduleModifyMqMsg scheduleModifyMqMsg = new ScheduleModifyMqMsg();
                scheduleModifyMqMsg.setBusinessId(reserveId.toString());
                scheduleModifyMqMsg.setBusinessType(ScheduleBusinessTypeEnum.CURE_RESERVE.getValue());
                scheduleModifyMqMsg.setDeleteFlag(true);
                scheduleModifyMqMsg.setChangedBy(changedBy);
                mqMessageHandler.sendMsg(scheduleTopic, MqConstant.TAGID_SCHEDULE_MODIFY, scheduleModifyMqMsg);
            }
        } catch (Exception e) {
            log.error("取消预约挂号后，批量删除预约挂号日程失败,reserveIdList={}", reserveIdList, e);
        }
    }


    /**
     * 修改医生日程
     *
     * @param reserve
     */
    public void updateReserveSchedule(CureReserveOrder reserve) {
        try {
            ScheduleModifyMqMsg scheduleModifyMqMsg = new ScheduleModifyMqMsg();
            scheduleModifyMqMsg.setBusinessId(reserve.getId().toString());
            scheduleModifyMqMsg.setBusinessType(ScheduleBusinessTypeEnum.CURE_RESERVE.getValue());
            scheduleModifyMqMsg.setDeleteFlag(Boolean.FALSE);
            scheduleModifyMqMsg.setRemindTime(reserve.getReserveDate());
            scheduleModifyMqMsg.setChangedBy(reserve.getUpdateBy());
            log.info("修改医生日程发送消息scheduleModifyMqMsg：{}", scheduleModifyMqMsg);
            mqMessageHandler.sendMsg(scheduleTopic, MqConstant.TAGID_SCHEDULE_MODIFY, scheduleModifyMqMsg);
        } catch (Exception e) {
            log.error("修改医生日程失败reserve：{}", reserve, e);
        }
    }

    /**
     * 生成医生在线问诊日程
     *
     * @param evRemind  提醒信息
     * @param patientVO 病人信息
     * @param doctorId  医生id(非用户中心id)
     */
    public void generateOnlineConsultScheduleForDoctor(EvRemind evRemind, PatientVO patientVO, Long doctorId) {
        try {
            Long evRemindId = evRemind.getId();
            Long ucDoctorId = evRemind.getUcDoctorId();
            Long ucPatientId = evRemind.getUcPatientId();
            Integer remindType = evRemind.getRemindType();
            Date remindTime = evRemind.getRemindTime();
            Long createdBy = evRemind.getCreatedBy();

            String scheduleContent = getOnlineConsultScheduleContent(patientVO);

            // 获取医患群组id
            CommonResponse<String> groupIdResult = imServiceApi.getGroupIdByOwnerAndPatientId(ucDoctorId, ucPatientId);
            String groupId = Optional.ofNullable(groupIdResult).map(CommonResponse::getData).orElseThrow(() -> new BusinessException("获取医患群id失败"));

            ScheduleGenerateMqMsg msg = new ScheduleGenerateMqMsg();
            msg.setBusinessId(evRemindId.toString());
            msg.setBusinessType(ScheduleBusinessTypeEnum.ONLINE_CONSULT.getValue());
            msg.setUcOwnerId(ucDoctorId);
            msg.setOwnerId(doctorId);
            msg.setOwnerType(UserTypeEnum.DOCTOR.getValue());
            msg.setTitle(ScheduleBusinessTypeEnum.ONLINE_CONSULT.getTitle());
            msg.setContent(scheduleContent);
            msg.setRemindTime(remindTime);
            // 备注字段存医患群组id，客户端用来跳转im页面
            msg.setRemark(groupId);
            if (RemindTypeEnum.DA_SET_CONSULT_REMIND.getValue().equals(remindType)){
                msg.setCreatedByIdentity(UserTypeEnum.DOCTOR_ASSISTANT.getValue());
            }else if (RemindTypeEnum.DOCTOR_REJECT_CONSULT_REMIND.getValue().equals(remindType)){
                msg.setCreatedByIdentity(UserTypeEnum.DOCTOR.getValue());
            }
            msg.setCreatedBy(createdBy);

            mqMessageHandler.sendMsg(scheduleTopic, MqConstant.TAGID_SCHEDULE_GENERATE, msg);
        } catch (BusinessException e) {
            log.error("生成医生在线问诊日程异常，evRemind:[{}]", evRemind, e);
        }
    }

    private String getOnlineConsultScheduleContent(PatientVO patientVO) {
        StringBuilder sb = new StringBuilder();
        String patientName = StringUtils.isNotBlank(patientVO.getName()) ? patientVO.getName() : patientVO.getNickName();
        if (StringUtils.isNotBlank(patientName)) {
            sb.append("患者：" + patientName);
        }else {
            sb.append("患者：" + patientVO.getUcUserId());
        }
        /*if (Objects.nonNull(patientVO.getBirthday())) {
            sb.append(" " + patientVO.getAge() + "岁");
        }
        Integer gender = patientVO.getGender();
        if (Objects.nonNull(gender)) {
            if (Objects.equals(gender, 0)){
                sb.append(" 女");
            }
            if (Objects.equals(gender, 1)){
                sb.append(" 男");
            }
        }*/
        return sb.toString();
    }

    /**
     * 失效复诊提醒
     */
    public void sendReminderInvalidEvent(ReminderInvalidEventMqMsg reminderInvalidEventMqMsg) {
        log.info("发送复诊提醒失效MQ sendReminderInvalidEvent:{}",reminderInvalidEventMqMsg);
        mqMessageHandler.sendMsg(doctorAssistantTopic, reminderInvalidEventTag, reminderInvalidEventMqMsg);
    }

    /**
     * 失效复诊提醒
     */
    public void sendReminderInvalidEvent(Long ucPatientId ,Long ucDoctorId , Integer invalidType ) {
        try {
            ReminderInvalidEventMqMsg reminderInvalidEventMqMsg = ReminderInvalidEventMqMsg.builder()
                    .ucPatientId(ucPatientId)
                    .ucDoctorId(ucDoctorId)
                    .invalidType(invalidType)
                    .build();
            sendReminderInvalidEvent(reminderInvalidEventMqMsg);
        }catch (Exception e){
            log.error("发送复诊提醒失效MQ===失败 e:{}",e.toString());
        }
    }

    /**
     * 待接诊失效
     *
     */
    public void sendToBeReceivedInvalidEvent(Long ucDoctorId, Long ucPatientId, String invalidReason) {
        ToBeReceivedInvalidEventMqMsg toBeReceivedInvalidEventMqMsg = ToBeReceivedInvalidEventMqMsg.builder()
                .ucDoctorId(ucDoctorId)
                .ucPatientId(ucPatientId)
                .build();
        toBeReceivedInvalidEventMqMsg.setReason(invalidReason);
        log.info("发送复诊提醒工单失效mq toBeReceivedInvalidEventMqMsg:{}",toBeReceivedInvalidEventMqMsg);
        mqMessageHandler.sendMsg(doctorAssistantTopic, toBeReceivedInvalidEventTag, toBeReceivedInvalidEventMqMsg);
    }

    /**
     * 创建待接诊工单(BD)
     */
    public void sendToBeReceivedCreateEvent(ToBeReceivedCreateEventMqMsg toBeReceivedCreateEventMqMsg) {
        mqMessageHandler.sendMsg(doctorAssistantTopic, toBeReceivedCreateEventTag, toBeReceivedCreateEventMqMsg);
        log.info("发送创建待接诊工单mq toBeReceivedCreateEventMqMsg:{}", toBeReceivedCreateEventMqMsg);
    }

    /**
     * 完成待接诊工单(BD+监管)
     */
    public void sendToBeReceivedCompleteEvent(Long ucDoctorId, Long ucPatientId, String processTitle, String invalidReason) {
        BizCompleteWorkOrderMqMsg bizCompleteWorkOrderMqMsg = new BizCompleteWorkOrderMqMsg();
        bizCompleteWorkOrderMqMsg.setEventName(WorkOrderEventConstant.BIZ_COMPLETE_EVENT);
        bizCompleteWorkOrderMqMsg.setWorkOrderBusinessType(8);
        bizCompleteWorkOrderMqMsg.setWorkOrderType(1001);
        bizCompleteWorkOrderMqMsg.setUcPatientId(ucPatientId);
        bizCompleteWorkOrderMqMsg.setUcDoctorId(ucDoctorId);
        bizCompleteWorkOrderMqMsg.setProcessTitle(processTitle);
        bizCompleteWorkOrderMqMsg.setReason(invalidReason);
        mqMessageHandler.sendMsg(doctorAssistantTopic, workOrderBizCompleteTag, bizCompleteWorkOrderMqMsg);
        log.info("发送完成待接诊工单mq bizCompleteWorkOrderMqMsg:{}", bizCompleteWorkOrderMqMsg);
    }

    public void sendEffectiveScanCodeCreateEvent(Long ucPatientId, Long ucDoctorId, Integer businessSource, Integer businessCreateAccountType, Long cureReserveId) {
        try {
            EffectiveScanCodeCreateMqMsg msg = new EffectiveScanCodeCreateMqMsg();
            msg.setCureReserveId(cureReserveId);
            msg.setUcDoctorId(ucDoctorId);
            msg.setUcPatientId(ucPatientId);
            msg.setBusinessSource(businessSource);
            msg.setBusinessCreateAccountType(businessCreateAccountType);
            mqMessageHandler.sendMsg(doctorAssistantTopic, effectiveScanCodeCreateEventTag, msg);
            log.info("sendCreateEffectiveScanCode msg:[{}]", msg);
        } catch (Exception e) {
            log.error("生成有效扫码工单失败", e);
        }
    }

    public void sendDoctorCureReserveBacklogCreateEvent(BacklogMqMsg message) {
        mqMessageHandler.sendMsg(backlogTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, message);
        log.info("发送创建医生复诊预约待办MQ message:{}", JSONObject.toJSONString(message));
    }

    public void generatePhoneConsultBacklog(CureConsult cureConsult) {
        try {
            BacklogMqMsg backlogMqMsg = buildPhoneConsultBacklogMqMsg(cureConsult);
            backlogMqMsg.setBacklogOperation(BacklogOperationEnum.PHONE_CONSULTATION_WAIT_AUDIT_GENERATE.getValue());
            // 生成【电话咨询】医生待办
            mqMessageHandler.sendMsg(backlogTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, backlogMqMsg);

            // 失效【电话咨询】医生待办（24h延迟MQ）
            BacklogMqMsg backlogInvalidMqMsg = new BacklogMqMsg()
                    .setBusinessType(BacklogBusinessTypeEnum.PHONE_CONSULTATION_WAIT_AUDIT.getValue())
                    .setBusinessId(cureConsult.getId())
                    .setBacklogType(BacklogTypeEnum.PHONE_CONSULTATION_WAIT_AUDIT.getValue())
                    .setBacklogOperation(BacklogOperationEnum.PHONE_CONSULTATION_WAIT_AUDIT_INVALID.getValue());
            mqMessageHandler.sendSelfDefineDelayMsg(backlogTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, mqTopicConfig.getPhoneConsultBacklogInvalidDelayTime(), backlogInvalidMqMsg);
        } catch (Exception e) {
            log.error("生成【电话咨询】医生待办异常,cureConsult={}", cureConsult, e);
        }
    }

    public void generateVideoConsultBacklog(CureConsult cureConsult) {
        try {
            BacklogMqMsg backlogMqMsg = buildVideoConsultBacklogMqMsg(cureConsult);
            backlogMqMsg.setBacklogOperation(BacklogOperationEnum.VIDEO_CONSULTATION_WAIT_AUDIT_GENERATE.getValue());
            // 生成【视频咨询】医生待办
            mqMessageHandler.sendMsg(backlogTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, backlogMqMsg);

            // 失效【视频咨询】医生待办（24h延迟MQ）
            BacklogMqMsg backlogInvalidMqMsg = new BacklogMqMsg()
                    .setBusinessType(BacklogBusinessTypeEnum.VIDEO_CONSULTATION_WAIT_AUDIT.getValue())
                    .setBusinessId(cureConsult.getId())
                    .setBacklogType(BacklogTypeEnum.VIDEO_CONSULTATION_WAIT_AUDIT.getValue())
                    .setBacklogOperation(BacklogOperationEnum.VIDEO_CONSULTATION_WAIT_AUDIT_INVALID.getValue());
            mqMessageHandler.sendSelfDefineDelayMsg(backlogTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, mqTopicConfig.getPhoneConsultBacklogInvalidDelayTime(), backlogInvalidMqMsg);
        } catch (Exception e) {
            log.error("生成【视频咨询】医生待办异常,cureConsult={}", cureConsult, e);
        }
    }

    /**
     * 构建【电话咨询】待办MQ消息体
     */
    private BacklogMqMsg buildPhoneConsultBacklogMqMsg(CureConsult cureConsult){
        Long consultId = cureConsult.getId();
        Long ucDoctorId = cureConsult.getDoctorId();
        Long ucPatientId = cureConsult.getPatientId();
        DoctorVO doctorVO = userHandler.getDoctorInfoByUcDoctorId(ucDoctorId);
        Long doctorId = Optional.ofNullable(doctorVO).map(DoctorVO::getId).orElseThrow(() -> new BusinessException("获取医生信息失败"));
        ConsultReservationInfo consultReservationInfo = consultReservationInfoService.getByConsultId(consultId);
        if (ObjectUtil.isNull(consultReservationInfo)) {
            throw new BusinessException("获取咨询信息失败");
        }
        String patientName = consultReservationInfo.getPatientName();
        return new BacklogMqMsg()
                .setOwnerId(doctorId)
                .setUcOwnerId(ucDoctorId)
                .setBacklogOwnerType(BacklogConstant.BACKLOG_OWNER_TYPE_DOCTOR)
                // 走对应策略
                .setBacklogType(BacklogTypeEnum.PHONE_CONSULTATION_WAIT_AUDIT.getValue())
                // 入库类型
                .setBusinessType(BacklogBusinessTypeEnum.PHONE_CONSULTATION_WAIT_AUDIT.getValue())
                .setPriority(BacklogConstant.PRIORITY_DEFAULT)
                .setBacklogStatus(BacklogConstant.BACKLOG_STATUS_TODO)
                .setBacklogTitle(BacklogBusinessTypeEnum.PHONE_CONSULTATION_WAIT_AUDIT.getDesc())
                .setBacklogContent(getPhoneConsultBacklogContent(patientName))
                .setBusinessId(consultId)
                // 备注字段存医患群组id，客户端用来跳转im页面
                .setRemark(cureConsult.getGroupId())
                .setBacklogToIdentity(UserTypeEnum.PATIENT.getValue())
                .setBacklogToUserId(ucPatientId)
                .setExpiredTime(DateUtils.addDays(new Date(), 1))
                .setRemindTime(DateUtils.addDays(new Date(), 1))
                .setCreatedByIdentity(UserTypeEnum.PATIENT.getValue())
                .setCreatedBy(ucPatientId)
                .setChangedBy(ucPatientId);
    }

    public String getPhoneConsultBacklogContent(String patientName){
        if (StrUtil.isNotEmpty(patientName)) {
            return String.format(BacklogConstant.BACKLOG_CONTENT_PHONE_CONSULT, patientName);
        }
        return "";
    }

    /**
     * 构建【视频咨询】待办MQ消息体
     */
    private BacklogMqMsg buildVideoConsultBacklogMqMsg(CureConsult cureConsult){
        Long consultId = cureConsult.getId();
        Long ucDoctorId = cureConsult.getDoctorId();
        Long ucPatientId = cureConsult.getPatientId();
        DoctorVO doctorVO = userHandler.getDoctorInfoByUcDoctorId(ucDoctorId);
        Long doctorId = Optional.ofNullable(doctorVO).map(DoctorVO::getId).orElseThrow(() -> new BusinessException("获取医生信息失败"));
        ConsultReservationInfo consultReservationInfo = consultReservationInfoService.getByConsultId(consultId);
        if (ObjectUtil.isNull(consultReservationInfo)) {
            throw new BusinessException("获取咨询信息失败");
        }
        String patientName = consultReservationInfo.getPatientName();
        return new BacklogMqMsg()
                .setOwnerId(doctorId)
                .setUcOwnerId(ucDoctorId)
                .setBacklogOwnerType(BacklogConstant.BACKLOG_OWNER_TYPE_DOCTOR)
                // 走对应策略
                .setBacklogType(BacklogTypeEnum.VIDEO_CONSULTATION_WAIT_AUDIT.getValue())
                // 入库类型
                .setBusinessType(BacklogBusinessTypeEnum.VIDEO_CONSULTATION_WAIT_AUDIT.getValue())
                .setPriority(BacklogConstant.PRIORITY_DEFAULT)
                .setBacklogStatus(BacklogConstant.BACKLOG_STATUS_TODO)
                .setBacklogTitle(BacklogBusinessTypeEnum.VIDEO_CONSULTATION_WAIT_AUDIT.getDesc())
                .setBacklogContent(getVideoConsultBacklogContent(patientName))
                .setBusinessId(consultId)
                // 备注字段存医患群组id，客户端用来跳转im页面
                .setRemark(cureConsult.getGroupId())
                .setBacklogToIdentity(UserTypeEnum.PATIENT.getValue())
                .setBacklogToUserId(ucPatientId)
                .setExpiredTime(DateUtils.addDays(new Date(), 1))
                .setRemindTime(DateUtils.addDays(new Date(), 1))
                .setCreatedByIdentity(UserTypeEnum.PATIENT.getValue())
                .setCreatedBy(ucPatientId)
                .setChangedBy(ucPatientId);
    }

    public String getVideoConsultBacklogContent(String patientName){
        if (StrUtil.isNotEmpty(patientName)) {
            return String.format(BacklogConstant.BACKLOG_CONTENT_VIDEO_CONSULT, patientName);
        }
        return "";
    }

    /**
     * 关闭【电话咨询/视频咨询】医生待办
     *
     * @param cureConsult
     */
    public void closeConsultReservationBacklog(CureConsult cureConsult) {
        try {
            // 关闭【电话咨询/视频咨询】医生待办
            if (ObjectUtil.equals(cureConsult.getConsultType(), ConsultTypeEnum.PHONE_CONSULT.getValue())) {
                BacklogMqMsg backlogCompleteMqMsg = new BacklogMqMsg()
                        .setBusinessType(BacklogBusinessTypeEnum.PHONE_CONSULTATION_WAIT_AUDIT.getValue())
                        .setBusinessId(cureConsult.getId())
                        .setBacklogType(BacklogTypeEnum.PHONE_CONSULTATION_WAIT_AUDIT.getValue())
                        .setBacklogOperation(BacklogOperationEnum.PHONE_CONSULTATION_WAIT_AUDIT_INVALID.getValue());
                mqMessageHandler.sendMsg(backlogTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, backlogCompleteMqMsg);
            } else if (ObjectUtil.equals(cureConsult.getConsultType(), ConsultTypeEnum.AUDIO_VIDEO.getValue())) {
                BacklogMqMsg backlogCompleteMqMsg = new BacklogMqMsg()
                        .setBusinessType(BacklogBusinessTypeEnum.VIDEO_CONSULTATION_WAIT_AUDIT.getValue())
                        .setBusinessId(cureConsult.getId())
                        .setBacklogType(BacklogTypeEnum.VIDEO_CONSULTATION_WAIT_AUDIT.getValue())
                        .setBacklogOperation(BacklogOperationEnum.VIDEO_CONSULTATION_WAIT_AUDIT_INVALID.getValue());
                mqMessageHandler.sendMsg(backlogTopic, MqConstant.TAGID_BACKLOG_CURE_RESERVE, backlogCompleteMqMsg);
            }
        } catch (Exception e) {
            log.error("关闭【电话咨询/视频咨询】医生待办异常,cureConsult={}", cureConsult, e);
        }
    }

    /**
     * 创建电话咨询待确认工单(BD)
     */
    public void sendPhoneConsultationPendingConfirmationCreateEvent(ConsultReservationInfoMqMsg msg) {
        mqMessageHandler.sendMsg(doctorAssistantTopic, toBeReceivedCreateEventTag, msg);
        log.info("发送创建电话咨询待确认待办mq ConsultReservationInfoMqMsg:{}", JsonUtils.toJSONString(msg));
    }

    /**
     * 完成电话咨询事件
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @param consultId
     */
    public void completePhoneConsultCreateEvent(Long ucDoctorId, Long ucPatientId, Long consultId, Integer type) {
        ConsultConfirmedCompleteEventMqMsg mqMsg = ConsultConfirmedCompleteEventMqMsg.builder()
                .ucDoctorId(ucDoctorId)
                .ucPatientId(ucPatientId)
                .consultId(consultId)
                .consultType(type)
                .build();
        mqMessageHandler.sendMsg(doctorAssistantTopic, consultReservationProperties.getCompletePhoneConsultEventTag(), mqMsg);
        log.info("发送电话/视频咨询完成事件mq ConsultConfirmedCompleteEventMqMsg:{}", JsonUtils.toJSONString(mqMsg));
    }
}
