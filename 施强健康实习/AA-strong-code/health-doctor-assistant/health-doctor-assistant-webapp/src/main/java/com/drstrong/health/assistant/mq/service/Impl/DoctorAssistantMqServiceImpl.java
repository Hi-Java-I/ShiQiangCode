package com.drstrong.health.assistant.mq.service.Impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.strong.letao.work.order.model.request.create.OaWorkflowCreateEventReq;
import com.drstrong.health.assistant.constant.AiSceneConstant;
import com.drstrong.health.assistant.constants.ShiftStatusSwitchReasonConstant;
import com.drstrong.health.assistant.model.dto.*;
import com.drstrong.health.assistant.model.request.ai.chatSummary.AiChatSummeryCreateReq;
import com.drstrong.health.assistant.model.request.ai.workOrder.AiWorkOrderCreateReq;
import com.drstrong.health.assistant.remote.EmrRemotePlus;
import com.drstrong.health.assistant.strategy.ai.chatSummery.AiChatSummeryContext;
import com.drstrong.health.assistant.strategy.ai.chatSummery.IAiChatSummeryStrategy;
import com.drstrong.health.assistant.strategy.ai.workOrder.AiWorkOrderContext;
import com.drstrong.health.assistant.strategy.ai.workOrder.IAiWorkOrderStrategy;
import com.drstrong.health.assistant.strategy.ai.workOrder.impl.AiFollowupTaskWorkOrderImpl;
import com.drstrong.health.common.dto.recommend.MedicationRecommendDTO;
import com.drstrong.health.common.model.Result;
import cn.strong.common.base.SortedPageRequest;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.constants.health.CureReserveChangeTypeEnum;
import cn.strong.letao.work.order.model.dto.DistributeSaveDTO;
import cn.strong.letao.work.order.model.dto.InvalidDTO;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.complete.AutoCompleteEventReq;
import cn.strong.letao.work.order.model.request.complete.CompleteEventReq;
import cn.strong.letao.work.order.model.request.complete.PrivateReplyEventReq;
import cn.strong.letao.work.order.model.request.create.FollUpCoincideEventReq;
import cn.strong.letao.work.order.model.request.create.PrescriptionWaitPurchaseNumCreateEventReq;
import cn.strong.letao.work.order.model.request.create.WorkOrderProcessCreateEventObjectReq;
import cn.strong.letao.work.order.model.request.create.WorkOrderProcessCreateEventReq;
import cn.strong.letao.work.order.model.request.invalid.*;
import cn.strong.letao.work.order.model.request.query.HasWorkOrderQueryReq;
import cn.strong.letao.work.order.model.request.query.QueryWorkOrderListReq;
import cn.strong.letao.work.order.model.request.query.WorkOrderInfoQueryReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import cn.strong.letao.work.order.model.response.workorder.BizInvalidResp;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderInfoResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.assistant.config.MqConfig;
import com.drstrong.health.assistant.constant.DoctorAssistantConstant;
import com.drstrong.health.assistant.constant.MsgContentConstant;
import com.drstrong.health.assistant.constants.OperatorContentConstant;
import com.drstrong.health.assistant.constants.RedisConstant;
import com.drstrong.health.assistant.constants.SatisfactionEvaluationConstant;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.constants.docking.DockingConstant;
import com.drstrong.health.assistant.dto.DoctorAssistantAndDoctorPatientRelationDealDTO;
import com.drstrong.health.assistant.entity.*;
import com.drstrong.health.assistant.enums.*;
import com.drstrong.health.assistant.feign.ICureFeignClient;
import com.drstrong.health.assistant.feign.IEmrFeignClient;
import com.drstrong.health.assistant.feign.IFollowFeignClient;
import com.drstrong.health.assistant.feign.IWorkOrderCenterFeignClient;
import com.drstrong.health.assistant.feign.pro.*;
import com.drstrong.health.assistant.handler.PatientBacklogHandler;
import com.drstrong.health.assistant.model.request.ExpireOrderRequest;
import com.drstrong.health.assistant.model.request.GenerateOrderRequest;
import com.drstrong.health.assistant.model.request.PatientGuideTraceEventReq;
import com.drstrong.health.assistant.model.request.PrivateChatTraceEventReq;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.model.request.docking.event.ChatEventRequest;
import com.drstrong.health.assistant.model.request.docking.event.DetailDockingEvent;
import com.drstrong.health.assistant.model.request.docking.event.WorkOrderBaseRequest;
import com.drstrong.health.assistant.model.request.docking.event.WorkOrderQueryRequest;
import com.drstrong.health.assistant.model.request.eventTrace.HospitalFollowTraceEvent;
import com.drstrong.health.assistant.model.request.eventTrace.SubWorkOrderTraceEvent;
import com.drstrong.health.assistant.model.request.eventTrace.WorkOrderProcessTraceEvent;
import com.drstrong.health.assistant.model.request.eventTrace.PatientGuideTraceEvent;
import com.drstrong.health.assistant.model.request.eventTrace.PrivateChatTraceEvent;
import com.drstrong.health.assistant.model.response.DiseaseVO;
import com.drstrong.health.assistant.model.response.requireFollow.RequireFollowResponseListVO;
import com.drstrong.health.assistant.mq.handler.ImMessageHandler;
import com.drstrong.health.assistant.mq.handler.MqMessageHandler;
import com.drstrong.health.assistant.mq.service.DoctorAssistantMqService;
import com.drstrong.health.assistant.mq.service.WorkOrderEventService;
import com.drstrong.health.assistant.remote.ImRemotePlus;
import com.drstrong.health.assistant.remote.LetaoTaskRemotePlus;
import com.drstrong.health.assistant.service.*;
import com.drstrong.health.assistant.service.docking.IDockingService;
import com.drstrong.health.assistant.service.eventTrace.HospitalFollowupTraceEventRecordFactory;
import com.drstrong.health.assistant.service.eventTrace.SubWorkOrderTraceEventFactory;
import com.drstrong.health.assistant.service.eventTrace.WorkOrderProcessTraceEventFactory;
import com.drstrong.health.assistant.service.eventtrace.PatientGuideTraceEventRecordFactory;
import com.drstrong.health.assistant.service.eventtrace.PrivateChatTraceEventRecordFactory;
import com.drstrong.health.assistant.strategy.backlog.BacklogContext;
import com.drstrong.health.assistant.strategy.backlog.IBacklogStrategy;
import com.drstrong.health.assistant.strategy.expireOrder.ExpireOrderContext;
import com.drstrong.health.assistant.strategy.generateOrder.GenerateOrderContext;
import com.drstrong.health.assistant.strategy.privateChat.PrivateChatContext;
import com.drstrong.health.assistant.util.DateUtil;
import com.drstrong.health.assistant.util.JacksonUtils;
import com.drstrong.health.common.constant.*;
import com.drstrong.health.common.dto.emr.PatientDiseaseDTO;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.followup.FollowUpPlanCardUpdateVO;
import com.drstrong.health.common.im.EfficacyTrackingMessage;
import com.drstrong.health.common.im.System50Msg;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.mq.*;
import com.drstrong.health.common.mq.workOrder.base.*;
import com.drstrong.health.common.mq.workOrder.business.BizCompleteWorkOrderMqMsg;
import com.drstrong.health.common.mq.workOrder.business.CureReserveChangeMqMsg;
import com.drstrong.health.common.mq.workOrder.business.FollowingFeedbackCreateMqMsg;
import com.drstrong.health.common.mq.workOrder.business.FollowupTrackCreateMqMsg;
import com.drstrong.health.common.mq.workOrder.business.invalid.BizInvalidCommonMqMsg;
import com.drstrong.health.common.mq.workOrder.warningTip.WarningTipByPullingMqMsg;
import com.drstrong.health.common.request.ImChatRecordRequest;
import com.drstrong.health.common.request.cure.CureReserveOrderNewRequest;
import com.drstrong.health.common.request.cure.ReservedConfirmV2Request;
import com.drstrong.health.common.response.cure.CureReserveInfoResponse;
import com.drstrong.health.common.response.hospital.followup.HospitalFollowupWorkOrderMsgResponse;
import com.drstrong.health.common.uaa.DoctorAssistant24hLogOutUserMessage;
import com.drstrong.health.common.uaa.UserMessage;
import com.drstrong.health.common.uaa.mq.UaaMqConstants;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.common.utils.JsonUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.im.NormalMessageVO;
import com.drstrong.health.eventtrace.remote.api.EventTraceSDK;
import com.drstrong.health.followup.model.dto.FollowPlanPlanCardDTO;
import com.drstrong.health.followup.remote.api.FollowupServiceApi;
import com.drstrong.health.followup.remote.domain.dto.FollowupPlanCardInvalidDTO;
import com.drstrong.health.followup.remote.domain.dto.UpdateFollowUpPlansFlowDTO;
import com.drstrong.health.followup.remote.domain.vo.FollowUpPlanVO;
import com.drstrong.health.imapi.api.ImChatRecordApi;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.*;
import com.drstrong.health.imapi.domain.model.EffectiveSimpleChatRecord;
import com.drstrong.health.imapi.domain.model.FilterNoResponseEntity;
import com.drstrong.health.imapi.domain.vo.AllGroupMemberVO;
import com.drstrong.health.imapi.domain.vo.ChatSummaryUpdateVO;
import com.drstrong.health.imapi.domain.vo.GroupBaseInfoVO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.message.model.request.LatestCallersRequest;
import com.drstrong.health.message.remote.api.tccc.TcccRecordApi;
import com.drstrong.health.message.tccc.enums.CdrEndStatusEnum;
import com.drstrong.health.message.tccc.response.CdrVO;
import com.drstrong.health.user.api.DaDoctorAssistantFacade;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.map.HashedMap;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.drstrong.health.assistant.constants.WorkOrderConstant.DA_BLACK_LIST;

/**
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/2
 */
@Slf4j
@Service
public class DoctorAssistantMqServiceImpl implements DoctorAssistantMqService {

    @Autowired
    private BacklogContext backlogContext;

    @Autowired
    private ExpireOrderContext expireOrderContext;

    @Autowired
    private GenerateOrderContext generateOrderContext;

    @Resource
    private IDaDoctorAssistantService daDoctorAssistantService;

    @Resource
    private IWorkOrderService workOrderService;

    @Resource
    private WorkOrderCenterFeignPlus workOrderCenterFeignPlus;

    @Resource
    private LeTaoOrgCenterFeignPlus leTaoOrgCenterFeignPlus;

    @Resource
    private IDaWarningTipService daWarningTipService;

    @Resource
    private DaDoctorAssistantFeignPlus daDoctorAssistantFeignPlus;

    @Resource
    private IDaSatisfactionEvaluationService daSatisfactionEvaluationService;

    @Autowired
    private IEmrFeignClient emrFeignClient;

    @Autowired
    private ImServiceApi imServiceApi;

    @Autowired
    private ICureFeignClient cureFeignClient;

    @Autowired
    private PrivateChatContext privateChatContext;

    @Autowired
    private IDockingService iDockingService;

    @Autowired
    private IWorkScheduleService workScheduleService;

    @Autowired
    private IFollowFeignClient followFeignClient;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private IWorkOrderCenterFeignClient workOrderCenterFeignClient;

    @Autowired
    private UcUserFacade ucUserFacade;

    @Autowired
    private PatientFacade patientFacade;

    @Autowired
    private DoctorFacade doctorFacade;

    @Autowired
    private IAdSubTaskRecordService adSubTaskRecordService;

    @Resource
    private IWorkOrderUserTagService workOrderUserTagService;

    @Autowired
    private IAdSubTaskRecordLogService adSubTaskRecordLogService;

    @Autowired
    private IRequireFollowWorkService requireFollowWorkService;

    @Resource
    private PhoneCallFeignPlus phoneCallFeignPlus;

    @Resource
    private ISmsInfoService smsInfoService;

    @Resource
    private IBacklogService backlogService;

    @Resource
    private PatientFeignPlus patientFeignPlus;

    @Resource
    private DoctorFeignPlus doctorFeignPlus;

    @Resource
    private IEmrFeignClient iEmrFeignClient;

    @Value("${health.default.daHeadUrl}")
    private String defaultDaHeadUrl;

    @Value("${rocketmq.doctor.assistant.topic}")
    private String topIdDoctorAssistantWorkOrder;

    @Value("${rocketmq.doctor.assistant.followingCreate.tag}")
    private String tagIdWorkOrderFollowingCreateEvent;

    @Value("${work.order.followingCreate.delay.time}")
    private Integer followingCreateDelayTime;

    @Value("${rollback.doing.workorder.delay.seconds:10800}")
    private Long rollbackDoingWorkorderDelaySeconds;

    @Value("${rollback.doing.workorder.renewalSecondsRange:3}")
    private Long renewalSecondsRange;

    @Value("${rocketmq.doctor.assistant.rollback.doing.workorder.topic}")
    private String rollbackDoingWorkorderTopic;

    @Value("${doctor.assistant.doing.workorder.threshold.value:100}")
    private Integer doingWorkorderThresholdValue;

    @Value("#{'${timely.workOrder.type.list}'.split(',')}")
    private List<Integer> timelyWorkOrderTypeList;

    @Value("${ChatRecordPerformanceRole.notMsgTypeList:-1}")
    private List<Integer> notMsgTypeList;

    @Value("${doctor.assistant.private.chat.delay.redis.key.seconds:3}")
    private Long privateChatDelayRedisKey;

    @Value("${doctor.assistant.private.chat.rignt.nowredis.key.seconds:3}")
    private Long privateChatRightNowRedisKey;

    @Value("${im.msg.read.delay.notify.topic}")
    private String megReadDelayNotifyTopic;

    @Value("${complete.underConsultationWaitForReply.backlog.delay.seconds:60}")
    private Integer completeUnderConsultationWaitForReplyBacklogDelaySeconds;

    @Value("${loop.complete.underConsultationWaitForReply.backlog.count.limit:3}")
    private Integer loopCompleteUnderConsultationWaitForReplyBacklogCountLimit;

    @Value("${followup.track.check.Minutes:60}")
    private Long followupTrackCheckMinutes;

    @Resource
    MqConfig mqConfig;

    @Autowired
    private DaDoctorAssistantFacade daDoctorAssistantFacade;

    @Autowired
    private IDoctorListService doctorListService;

    @Autowired
    private ImMessageHandler imMessageHandler;

    @Autowired
    private ImChatRecordApi imChatRecordApi;

    @Resource
    private ImRemotePlus imRemotePlus;

    @Autowired
    private TcccRecordApi tcccRecordApi;

    @Autowired
    private WorkOrderEventService workOrderEventService;

    @Autowired
    private FollowupServiceApi followupServiceApi;

    @Autowired
    private MqMessageHandler mqMessageHandler;

    @Resource
    private IDaDoctorPatientRelationService daDoctorPatientRelationService;

    @Resource
    private IDaPatientReplyWorkOrderRelationService daPatientReplyWorkOrderRelationService;

    @Autowired
    private WorkOrderEventParent workOrderEventParent;

    @Resource
    private ImFeignPro imFeignPro;

    @Autowired
    private LetaoTaskRemotePlus letaoTaskRemotePlus;

    @Resource
    private EventTraceSDK eventTraceSDK;

    @Resource
    private CureFeignPlus cureFeignPlus;

    @Resource
    private WorkOrderQualityProofService workOrderQualityProofService;

    @Resource
    private AiWorkOrderContext aiWorkOrderContext;

    @Resource
    private FinanceFeignPlus financeFeignPlus;

    @Resource
    private AIAssistantFeignPlus aiAssistantFeignPlus;

    @Resource
    private AiChatSummeryContext aiChatSummeryContext;

    @Value("${work.order.followingCreate.badResult.delay.time}")
    private Integer followingCreateBadResultDelayTime;

    @Value("${work.order.following.tcc.chat.second:6}")
    private Long tccChatSeconds;

    private Integer defaultMsgLimit = 5;

    @Value("${doctor.assistant.invalid.workOrderType.doctorNoResponse:29}")
    private String doctorNoResponseWorkOrderTypes;

    @Value("${doctor.assistant.invalid.workOrderType.patientNoResponse:10,26,24,25,14,32,13,27,30,22,39}")
    private String patientNoResponseWorkOrderTypes;

    @Value("${doctor.assistant.invalid.handleNumber.limit:3000}")
    private Integer MAX_HANDLE_LIMIT;

    @Value("${doctor.assistant.invalid.commonHandleTime.beforeDays:45}")
    private Integer COMMON_HANDLE_BEFORE_DAYS;

    @Value("${doctor.assistant.invalid.toBePayHandleTime.beforeDays:10}")
    private Integer TO_BE_PAY_BEFORE_DAYS;

    /**
     * 默认48小时 即 172800 秒
     */
    @Value("${doctor.assistant.invalid.noResponse.seconds:172800}")
    private Long noResponseSeconds;

    @Value("${batch.deal.data:200}")
    private Integer batchQuery;

    @Resource
    private RecomFeignPlus recomFeignPlus;

    @Resource
    private FollowFeignPlus followFeignPlus;

    @Resource
    private IMedicalGuideRecordService medicalGuideRecordService;

    @Resource
    private IChatSummaryService chatSummaryService;

    @Resource
    private UserFeignPlus userFeignPlus;

    @Resource
    private EmrRemotePlus emrRemotePlus;
    @Autowired
    @Qualifier("genericRedisTemplate")
    private RedisTemplate<String, Object> genericRedisTemplate;
    @Resource
    private PatientBacklogHandler patientBacklogHandler;

    @Value("${rocketmq.doctor.assistant.auto.rest.topic}")
    private String doctorAssistantAutoRestTopic;

    @Value("${postsale.query.count:300}")
    private Integer batchCount;

    // 定义一个静态变量，表示 2000 年 1 月 1 日 00:00:00
    public static final LocalDateTime DEFAULT_MIN_TIME = LocalDateTime.of(2000, 1, 1, 0, 0);

    private static final String WORK_ORDER_CONTENT = "您所服务的医生名下目前有%s个处方未完成购买，请及时联系患者购买，处方有效时间72小时。";

    // 默认工单状态标签
    public static final Integer DEFAULT_STATE_TAG = 0;

    public static final Set<Integer> DEFAULT_STATES = new HashSet<>(Arrays.asList(1, 100, 101));

    private List<Integer> msgTypeList = Arrays.asList(MsgTypeEnum.TXT.getBusinessType(),
            MsgTypeEnum.IMG.getBusinessType(),
            MsgTypeEnum.VIDEO.getBusinessType(),
            MsgTypeEnum.AUDIO.getBusinessType(),
            MsgTypeEnum.HEALTH_ASSISTANT_SURVEY.getBusinessType(),
            MsgTypeEnum.PC_HEALTH_ASSISTANT_SURVEY.getBusinessType(),
            MsgTypeEnum.PATIENT_FILL_SURVEY.getBusinessType(),
            MsgTypeEnum.OFFLINE_EMR.getBusinessType(),
            MsgTypeEnum.CHECKLIST_UPLOAD.getBusinessType(),
            MsgTypeEnum.CHECKLIST_DETAIL.getBusinessType(),
            MsgTypeEnum.INITIATE_OFFLINE_REGISTRATION.getBusinessType(),
            MsgTypeEnum.COMPLETE_OFFLINE_REGISTRATION.getBusinessType()
    );

    private String[] weekDays = {"", "周日", "周一", "周二", "周三", "周四", "周五", "周六"};

    @Override
    public void backlogCureReserve(BacklogMqMsg message) {
        log.info("[tagId_backlog_cure_reserve] receive message, message:{}", message);
        if (message == null) {
            log.error("tagId_backlog_cure_reserve:BacklogMqMsg is null");
            return;
        }
        BacklogTypeEnum backlogType = BacklogTypeEnum.getBacklogTypeEnumByValue(message.getBacklogType());
        IBacklogStrategy strategy = backlogContext.getStrategy(backlogType.getName());
        strategy.handle(message);
        log.info("[tagId_backlog_cure_reserve] handle message success, message={}", message);
    }

    @Override
    public void backlogPrescriptionAudit(BacklogMqMsg message) {
        if (message == null) {
            log.error("backlogPrescriptionAudit:BacklogMqMsg is null");
            return;
        }
        BacklogTypeEnum backlogType = BacklogTypeEnum.getBacklogTypeEnumByValue(message.getBacklogType());
        IBacklogStrategy strategy = backlogContext.getStrategy(backlogType.getName());
        strategy.handle(message);
    }

    @Override
    public void expireOrder(DoctorAssistantMqMsg message) {
        log.info("[tagId_work_order_expire] receive message, message:{}", message);
        if (message == null) {
            log.error("expire-order:DoctorAssistantMqMsg is null");
            return;
        }
        ExpireOrderRequest request = new ExpireOrderRequest();
        BeanUtils.copyProperties(message, request);
        expireOrderContext.getStrategy(request.getEventId()).expireOrder(request);
        log.info("[tagId_work_order_expire] handle message success");
    }

    @Override
    public void generateOrder(DoctorAssistantMqMsg message) {
        log.info("[tagId_work_order_generate] receive message, message:{}", message);
        if (message == null) {
            log.error("generate-order:DoctorAssistantMqMsg is null");
            return;
        }
        GenerateOrderRequest request = new GenerateOrderRequest();
        BeanUtils.copyProperties(message, request);
        generateOrderContext.getStrategy(request.getEventId()).generateOrder(request);
        log.info("[tagId_work_order_generate] handle message success");
    }

    @Override
    public void loginNotification(UserMessage message) {
        log.info("topic:{},tag:{},message:{}", mqConfig.getWorkOrderUaaNotificationTopic(), mqConfig.getWorkOrderUaaLoginTag(), message);
        if (null == message) {
            log.error("invalid-message:UserMessage is null");
            return;
        }

        if (AccountTypeEnum.isDoctorAssistant(message.getRoleId())) {
            daDoctorAssistantService.switchShiftStatus(message.getUcUserId(), ShiftStatusEnum.ON_DUTY.getValue(), null, SwitchShiftTypeEnum.AUTO_SWITCH_WORK_SHIFT.getValue());
        }
    }

    @Override
    public void logoutNotification(UserMessage message) {
        log.info("topic:{},tag:{},message:{}", mqConfig.getWorkOrderUaaNotificationTopic(), mqConfig.getWorkOrderUaaLogoutTag(), message);
        if (null == message) {
            log.error("invalid-message:UserMessage is null");
            return;
        }
        if (AccountTypeEnum.isDoctorAssistant(message.getRoleId())) {
            // 控制同一用户同一操作不能同时进行
            String redisKey = RedisKeyGenerator.genDoctorAssistantLogOutKey(message.getUcUserId());
            Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "logOut", 3, TimeUnit.SECONDS);
            if (absent == null || !absent) {
                log.info("医助账号{}正在进行登出操作", message.getUcUserId());
                return;
            }
            Integer originShiftStatus = daDoctorAssistantFacade.selectShiftStatusByUcUSerId(message.getUcUserId()).getData();
            if (Objects.equals(originShiftStatus, ShiftStatusEnum.REST.getValue())) {
                log.info("医助账号{}休息中状态无法进行登出操作", message.getUcUserId());
                return;
            }
//            workOrderService.workOrderToWaitAllot(message.getUcUserId(), ShiftStatusEnum.REST.getValue());
            daDoctorAssistantService.switchShiftStatus(message.getUcUserId(), ShiftStatusEnum.REST.getValue(), ShiftStatusSwitchReasonConstant.LOGOUT, SwitchShiftTypeEnum.AUTO_SWITCH_WORK_SHIFT.getValue());
        }
    }

    @Override
    public void doctorAssistant24hLogoutNotification(DoctorAssistant24hLogOutUserMessage message) {
        log.info("topic:{}, message:{}", UaaMqConstants.UAA_DOCTOR_ASSISTANT_24H_LOGOUT_TOPIC, message);
        String redisKey = RedisKeyGenerator.genDoctorAssistantEffectiveTokenKey(message.getUcUserId());
        String redisValue = redisTemplate.opsForValue().get(redisKey);
        if (StringUtils.isNotEmpty(redisValue) && Objects.equals(redisValue, message.getToken())) {
            UserMessage userMessage = UserMessage.builder()
                    .ucUserId(message.getUcUserId())
                    .roleId(message.getRoleId()).build();
            this.logoutNotification(userMessage);
            //清除缓存
            redisTemplate.delete(redisKey);
        }
    }

    @Override
    public void sendRecord(SendPatientDiseaseMqMsg message) {
        Long consultId = message.getConsultId();
        String groupId = message.getGroupId();
        //获取医助id和患者就诊记录id
        Result<Map<String, Object>> result = cureFeignClient.getMsgInfoByConsultIdAndGroupId(consultId, groupId);
        if (result.isSuccess() && result.getData() != null) {
            CustomMessageDTO messageDTO = new CustomMessageDTO();
            messageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
            messageDTO.setFrom(result.getData().get("doctorAssistantId").toString());
            messageDTO.setFromType(UserTypeEnum.DOCTOR_ASSISTANT);
            messageDTO.setTo(groupId);
            messageDTO.setMsgType(MsgTypeEnum.OFFLINE_EMR.getBusinessType());
            messageDTO.setData(getDiseaseMsgContentMap(result.getData().get("patientDiseaseId").toString()));
            log.info("上传病历，使用groupId发送im消息，消息内容={}", messageDTO);
            CommonResponse<MsgVO> commonResponse = imServiceApi.sendCustomMessageWithGroup(messageDTO);
            log.info("上传病历，使用groupId发送im消息，结果={}", commonResponse);
            cureFeignClient.changeSendStatus(consultId, groupId);
        }
    }

    @Override
    public void chatRecord(ChatRecordMqMsg chatRecordMqMsg) {
        log.info("[im-workorder-topic] receive message, message:{}", chatRecordMqMsg);
        if (chatRecordMqMsg == null) {
            log.error("chat-workorder-order:ChatRecordMqMsg is null");
            return;
        }
        if (chatRecordMqMsg.getEventId() == null) {
            return;
        }
        ChatEventRequest eventRequest = new ChatEventRequest();
        BeanUtils.copyProperties(chatRecordMqMsg, eventRequest);
        privateChatContext.getStrategy(chatRecordMqMsg.getEventId()).generateEvent(eventRequest);
        log.info("[privatechat-workorder] handle message success");
    }

    @Override
    public void dockingEvent(ChatRecordMqMsg message) {
        ChatEventRequest chatEventRequest = new ChatEventRequest();
        BeanUtil.copyProperties(message, chatEventRequest);
        try {
            Result<DetailDockingEvent> result = iDockingService.buildEvent(chatEventRequest);
            iDockingService.send(result.getData());
        } catch (Exception e) {
            log.error("DockingEventConsumer onMessage error ", e);
        }
    }

    @Override
    public void generateSchedule(ScheduleGenerateMqMsg message) {
        log.info("[tagid_schedule_generate] receive message, message:{}", message);
        if (message == null) {
            log.error("tagid_schedule_generate:message is null");
            return;
        }
        workScheduleService.generate(message);
        log.info("[tagid_schedule_generate] handle message success, message={}", message);
    }

    @Override
    public void modifySchedule(ScheduleModifyMqMsg message) {
        log.info("[tagid_schedule_modify] receive message, message:{}", message);
        if (message == null) {
            log.error("tagid_schedule_modify:message is null");
            return;
        }
        if (Boolean.TRUE.equals(message.getDeleteFlag())) {
            workScheduleService.deleteByBusinessTypeAndId(message.getBusinessType(), message.getBusinessId());
        } else {
            workScheduleService.update(message);
        }
        log.info("[tagid_schedule_modify] handle message success, message={}", message);
    }

    @Override
    public void privateChatWorkOrder(PrivateChatWorkOrderMqMsg message) {
        try {
            if (Objects.equals(message.getUserType(), UserTypeEnum.PATIENT.getValue())) {
                dealPatientMqMsg(message);
            } else if (Objects.equals(message.getUserType(), UserTypeEnum.DOCTOR_ASSISTANT.getValue())) {
                dealPrivateChatMqMsg(message);
            } else if (Objects.equals(message.getUserType(), UserTypeEnum.ASSISTANT.getValue()) ||
                    Objects.equals(message.getUserType(), UserTypeEnum.DOCTOR_HELPER.getValue())) {
                dealPrivateChatMqMsg(message);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void dealPrivateChatMqMsg(PrivateChatWorkOrderMqMsg message) {
        WorkOrderEventRequest req = new WorkOrderEventRequest();
        req.setEventName(WorkOrderCenterEventTypeEnum.PRIVATE_REPLY.getValue());
        req.setRequest(message);
        workOrderEventService.sendEventHandle(req);
    }

    private void dealDoctorChatMqMsg(PrivateChatWorkOrderMqMsg message) {
        WorkOrderEventRequest req = new WorkOrderEventRequest();
        req.setEventName(WorkOrderEventConstant.DOCTOR_INVALID_NO_REPLY_EVENT);
        DaFollowInvalidEventReq reqMessage = new DaFollowInvalidEventReq();
        reqMessage.setAssistantDoctorGroupId(message.getAssistantPatientGroupId());
        reqMessage.setUcDoctorId(message.getUcDoctorId());
        reqMessage.setEventName(WorkOrderEventConstant.DOCTOR_INVALID_NO_REPLY_EVENT);
        reqMessage.setReason(WorkOrderConstant.AutoCompleteReason.PRIVATE_OTHER_FINISH);
        req.setRequest(reqMessage);
        workOrderEventService.sendEventHandle(req);
    }

    private void dealBDMqMsg(PrivateChatWorkOrderMqMsg message) {
        PrivateReplyEventReq request = new PrivateReplyEventReq();
        request.setRequestId(IdWorker.getId());
        request.setEventName(WorkOrderCenterEventTypeEnum.PRIVATE_REPLY.getValue());
        request.setType(WorkOrderConstant.REPLY_TYPE_BD);
        request.setAssistantPatientGroupId(message.getAssistantPatientGroupId());
        BsUserInfoVO vo = getBdInfo(message.getUcUserId());
        request.setContent(buildBDContent(message, vo));
        log.info("调用中台接口处理BD工单接口，入参为：{}", request);
        workOrderCenterFeignClient.sendEventHandle((JSONObject) JSONObject.toJSON(request));
    }

    private void dealPatientMqMsg(PrivateChatWorkOrderMqMsg message) {
        String redisKey = RedisKeyGenerator.genPrivateChatPatientSendMsgKey(message.getAssistantPatientGroupId());
        if (!haveMsgNoRecall(message)) {
            log.info("期间聊天记录都被撤回了 不生成私聊工单 message:{}", message);
            redisTemplate.delete(redisKey);
            return;
        }
        WorkOrderEventRequest req = new WorkOrderEventRequest();
        req.setEventName(WorkOrderCenterEventTypeEnum.PRIVATE_MANY_TIMES_NOREPLY.getValue());
        req.setRequest(message);
        String workOrderId = workOrderEventService.sendEventHandle(req);

        log.info("生成私聊工单标记，工单相关信息：{}", message);
        workOrderService.generatePrivateChatWorkOrderFlag(message.getUcDoctorId(), message.getUcPatientId());

        //清除缓存
        redisTemplate.delete(redisKey);

        if (StringUtils.isNotBlank(workOrderId)) {
            //绑定患者私聊和需求关怀话术
            updateRequireFollowPrivateChatWorkOrderId(message.getUcDoctorId(), message.getUcPatientId(), Long.valueOf(workOrderId));
        }
    }

    private BsUserInfoVO getBdInfo(Long ucUserId) {
        Result<BsUserInfoVO> result = ucUserFacade.selectById(ucUserId);
        if (result.isSuccess() && result.getData() != null) {
            return result.getData();
        } else {
            return new BsUserInfoVO();
        }
    }

    private DaDoctorAssistantVO getDoctorAssistantInfo(Long ucUserId) {
        Result<DaDoctorAssistantVO> result = daDoctorAssistantFacade.selectByUcUserId(ucUserId);
        if (result.isSuccess() && result.getData() != null) {
            return result.getData();
        } else {
            return new DaDoctorAssistantVO();
        }
    }

    private PatientVO getPatientInfo(Long ucPatientId) {
        Result<PatientVO> result = patientFacade.selectByUcUserId(ucPatientId);
        if (result.isSuccess() && result.getData() != null) {
            return result.getData();
        } else {
            return new PatientVO();
        }
    }

    private DoctorVO getDoctorInfo(Long ucDoctorId) {
        Result<DoctorVO> result = doctorFacade.selectByUcUserId(ucDoctorId);
        if (result.isSuccess() && result.getData() != null) {
            return result.getData();
        } else {
            return new DoctorVO();
        }
    }

    private BsUserInfoVO getBdUserInfoByUcDoctorId(Long ucDoctorId) {
        Result<BsUserInfoVO> result = ucUserFacade.selectBDByDoctorId(ucDoctorId);
        if (result.isSuccess() && result.getData() != null) {
            return result.getData();
        } else {
            return new BsUserInfoVO();
        }
    }

    private List<WorkOrderContent.Message> buildMessages(PrivateChatWorkOrderMqMsg message) {
        GroupLastLimitChatRecordDTO dto = new GroupLastLimitChatRecordDTO();
        dto.setLimit(defaultMsgLimit);
        dto.setGroupId(message.getAssistantPatientGroupId());
        dto.setMsgTypeList(msgTypeList);
        List<NormalMessageVO> resultList = imChatRecordApi.getGroupLastLimitChatRecords(dto);
        log.info("查询最近五条信息结果为：{}", resultList);
        Map<Long, String> userIdNameMap = getUserIdNameMap(resultList);
        List<WorkOrderContent.Message> list = new ArrayList<>();
        for (NormalMessageVO normalMessageVO : resultList) {
            WorkOrderContent.Message vo = new WorkOrderContent.Message();
            String username = normalMessageVO.getUsername();
            if (StringUtils.isNotBlank(username)) {
                String deletedFirstUserName = username.replaceFirst("[a-zA-Z]", "");
                if (deletedFirstUserName.chars().allMatch(Character::isDigit)) {
                    Long userId = Long.valueOf(deletedFirstUserName);
                    vo.setUsername(userIdNameMap.getOrDefault(userId, ""));
                }
            }
            vo.setUrl(normalMessageVO.getUrl());
            vo.setContent(normalMessageVO.getContent());
            vo.setType(normalMessageVO.getType());
            vo.setDuration(normalMessageVO.getDuration());
            vo.setCreateTime(DateUtil.dateFormatter(normalMessageVO.getCreateTime()));
            vo.setRoleId(getRoleId(normalMessageVO.getRoleId()));
            list.add(vo);
        }
        return list;
    }

    private Map<Long, String> getUserIdNameMap(List<NormalMessageVO> normalMessageVOS) {
        if (org.springframework.util.CollectionUtils.isEmpty(normalMessageVOS)) {
            return new HashMap<>();
        }
        List<Long> userIds = normalMessageVOS.stream()
                .filter(normalMessageVO -> normalMessageVO.getUsername().matches(".*\\d+.*"))
                .map(normalMessageVO -> Long.valueOf(normalMessageVO.getUsername().replaceFirst("[a-zA-Z]", "")))
                .collect(Collectors.toList());
        Result<List<SimpleUcUserVO>> userResult = ucUserFacade.getUcUserInfoByIds(userIds);
        if (userResult == null || !userResult.isSuccess()) {
            return new HashMap<>();
        }
        List<SimpleUcUserVO> userList = userResult.getData();
        if (userList.isEmpty()) {
            return new HashMap<>();
        }
        return userList.stream()
                .collect(Collectors.toMap(SimpleUcUserVO::getId, simpleUcUserVO -> StringUtils.isBlank(simpleUcUserVO.getRealName()) ? simpleUcUserVO.getNickname() : simpleUcUserVO.getRealName()));
    }

    /**
     * 茴茴角色编码转乐淘角色编码
     *
     * @param huihui 发送者类型 ,0患者，1医生，6医助,7医生助手
     * @return roleId ； 工单完成者角色，可选值 1患者 2bd 3医生助手
     */
    private String getRoleId(Integer huihui) {
        // 辅助号回复完成工单算bd完成
        if (ObjectUtil.equals(UserTypeEnum.DOCTOR_HELPER.getValue(), huihui)) {
            huihui = UserRoleMapEnum.BD.getHuihui();
        }
        return UserRoleMapEnum.getLetaoByHuihui(huihui).toString();
    }

    private WorkOrderContent buildBDContent(PrivateChatWorkOrderMqMsg message, BsUserInfoVO vo) {
        WorkOrderContent.User user = new WorkOrderContent.User();
        user.setUserId(String.valueOf(vo.getUcUserId()));
        user.setAvatar(defaultDaHeadUrl);
        user.setUsername(vo.getUserName());
        user.setRoleType(PrivateChatWorkOrderRole.BD.getCode());
        log.info("content---user：{}", user);
        WorkOrderContent content = new WorkOrderContent();
        content.setUser(user);
        content.setMessages(buildMessages(message));
        log.info("content---content：{}", content);
        return content;
    }

    private WorkOrderContent buildDAContent(PrivateChatWorkOrderMqMsg message, DaDoctorAssistantVO vo) {
        WorkOrderContent.User user = new WorkOrderContent.User();
        user.setUserId(String.valueOf(vo.getUcUserId()));
        user.setAvatar(defaultDaHeadUrl);
        user.setUsername(vo.getRealName());
        user.setRoleType(PrivateChatWorkOrderRole.DA.getCode());
        log.info("content---user：{}", user);
        WorkOrderContent content = new WorkOrderContent();
        content.setUser(user);
        content.setMessages(buildMessages(message));
        log.info("content---content：{}", content);
        return content;
    }

    @Value("${haveMsgNoRecall.subStartTime:1000}")
    private Long subStartTime;

    /**
     * 是否存在未撤回的消息
     */
    public boolean haveMsgNoRecall(PrivateChatWorkOrderMqMsg message) {
        Date fromTime = cn.hutool.core.date.DateUtil.parse(message.getPrivateChatMsgTimeValue(), "yyyy-MM-dd HH:mm:ss");
        List<ChatRecordDTO> chatRecordDTOS = imFeignPro.whetherUsersChatInGroupsInfos(
                Collections.singletonList(message.getAssistantPatientGroupId()),
                message.getUcPatientId(),
                AccountTypeEnum.PATIENT.getValue(),
                fromTime.getTime() - subStartTime,
                new Date().getTime(), null, null);
        return CollectionUtil.isNotEmpty(Optional.ofNullable(chatRecordDTOS).orElse(new ArrayList<>())
                .stream().filter(i -> Objects.equals(i.getMsgStatus(), 0)).collect(Collectors.toList()));
    }

    /**
     * 是否存在医生未撤回的消息
     */
    public boolean haveDoctorMsgNoRecall(PrivateChatWorkOrderMqMsg message) {
        Date fromTime = cn.hutool.core.date.DateUtil.parse(message.getPrivateChatMsgTimeValue(), "yyyy-MM-dd HH:mm:ss");
        log.info("是否存在医生未撤回的消息:{}", message);
        List<ChatRecordDTO> chatRecordDTOS = imFeignPro.whetherUsersChatInGroupsInfos(
                Collections.singletonList(message.getAssistantPatientGroupId()),
                message.getUcDoctorId(),
                AccountTypeEnum.DOCTOR.getValue(),
                fromTime.getTime() - subStartTime,
                new Date().getTime(), null, null);
        log.info("是否存在医生消息返回chatRecordDTOS:{}", chatRecordDTOS);
        return CollectionUtil.isNotEmpty(Optional.ofNullable(chatRecordDTOS).orElse(new ArrayList<>())
                .stream().filter(i -> Objects.equals(i.getMsgStatus(), 0)).collect(Collectors.toList()));
    }

    @Override
    public void privateChatWorkOrderDelay(PrivateChatWorkOrderMqMsg message) {
        String privateRedisKey = RedisKeyGenerator.genPrivateChatPatientDelayRedisLockKey(message.getUcPatientId(), message.getUcDoctorId());
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(privateRedisKey, privateRedisKey, privateChatDelayRedisKey, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            return;
        }

        try {
            String redisKey = RedisKeyGenerator.genPrivateChatPatientSendMsgKey(message.getAssistantPatientGroupId());
            String privateChatMsgTimeStr = message.getPrivateChatMsgTimeValue();
            String redisValue = redisTemplate.opsForValue().get(redisKey);
            if (redisValue != null && Objects.equals(privateChatMsgTimeStr, redisValueDeal(redisValue))) {
                // 处方待购智能体1.1优化去掉该系统消息
//                sendSystemMsgToPrivateChatGroup(message.getAssistantPatientGroupId(), message.getUcDoctorId(), message.getUcPatientId());
                BsUserInfoVO bdVo = getBdUserInfoByUcDoctorId(message.getUcDoctorId());
                if (StringUtils.isEmpty(bdVo.getErpId())) {
                    //清除缓存
                    redisTemplate.delete(redisKey);
                    return;
                }
                WorkOrderEventRequest req = new WorkOrderEventRequest();
                req.setEventName(WorkOrderCenterEventTypeEnum.PRIVATE_NOREPLY.getValue());
                req.setRequest(message);
                if (!haveMsgNoRecall(message)) {
                    log.info("期间聊天记录都被撤回了 不生成私聊工单 message:{}", message);
                    redisTemplate.delete(redisKey);
                    return;
                }

                String workOrderId = workOrderEventService.sendEventHandle(req);
                //清除缓存
                redisTemplate.delete(redisKey);

                if (StringUtils.isNotBlank(workOrderId)) {
                    //绑定患者私聊和需求关怀话术
                    updateRequireFollowPrivateChatWorkOrderId(message.getUcDoctorId(), message.getUcPatientId(), Long.valueOf(workOrderId));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void privateChatWorkOrderCreateRightNow(PrivateChatWorkOrderMqMsg message) {
        String privateRedisKey = RedisKeyGenerator.genPrivateChatPatientRightNowRedisLockKey(message.getUcPatientId(), message.getUcDoctorId());
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(privateRedisKey, privateRedisKey, privateChatRightNowRedisKey, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            return;
        }

        String redisKey = RedisKeyGenerator.genPrivateChatPatientSendMsgKey(message.getAssistantPatientGroupId());
        String redisValue = redisTemplate.opsForValue().get(redisKey);
        if (redisValue != null) {
            //清除缓存
            redisTemplate.delete(redisKey);
        }
        WorkOrderEventRequest req = new WorkOrderEventRequest();
        req.setEventName(WorkOrderEventConstant.PATIENT_CHET_WORK_ORDER_CREATE_EVENT);
        req.setRequest(message);
        if (!haveMsgNoRecall(message)) {
            log.info("直接创建患者私聊工单-期间聊天记录都被撤回了 不生成私聊工单 message:{}", message);
            return;
        }
        String workOrderId = workOrderEventService.sendEventHandle(req);
        if (Objects.nonNull(message.getUcDoctorId()) && Objects.nonNull(message.getUcPatientId())) {
            String hasCreateRedisKey = RedisKeyGenerator.genPrivateChatPatientHasCreateMsgKey(message.getUcPatientId(), message.getUcDoctorId());
            String hasCreateRedisValue = redisTemplate.opsForValue().get(hasCreateRedisKey);
            if (hasCreateRedisValue != null) {
                //清除缓存
                redisTemplate.delete(hasCreateRedisKey);
            }
        }
        if (StringUtils.isNotBlank(workOrderId)) {
            //绑定患者私聊和需求关怀话术
            updateRequireFollowPrivateChatWorkOrderId(message.getUcDoctorId(), message.getUcPatientId(), Long.valueOf(workOrderId));
        }
    }

    @Override
    public void handleInvalidTask(List<WorkOrderInfoResp> workOrderInfoRespList) {
        List<Integer> bdWorkOrderTypes = Arrays.asList(WorkOrderType.BD_REPLY.getCode(), WorkOrderType.AGENT.getCode());
        // 根据type过滤出BD工单
        List<WorkOrderInfoResp> bdWorkOrderInfoRespList = workOrderInfoRespList.stream()
                .filter(i -> bdWorkOrderTypes.contains(i.getType())).collect(Collectors.toList());

        if (CollectionUtil.isEmpty(bdWorkOrderInfoRespList)) {
            log.info("失效BD工单时 需要一起处理对应的BD待办 过滤后需要失效的BD待办数为0");
            return;
        }
        // 处理待办
        List<Long> workOrderIds = bdWorkOrderInfoRespList.stream().map(WorkOrderInfoResp::getId).collect(Collectors.toList());
        log.info("失效BD工单时 需要一起处理对应的BD待办 待失效待办数量：{}, BD工单ID workOrderIds={}", workOrderIds.size(), workOrderIds);
        for (WorkOrderInfoResp workOrderInfoResp : bdWorkOrderInfoRespList) {
            letaoTaskRemotePlus.invalid(workOrderInfoResp.getId().toString());
        }
    }

    private boolean bdOrDaIsNotSendMsgForDoctorWork(String assistantPatientGroupId) {
        CommonResponse<Boolean> commonResponse = imServiceApi.getMessageFromBDOrDAForDoctorWork(assistantPatientGroupId);
        log.info("医生私聊工单-BD或者健管是否发送过信息，结果为：{}", commonResponse);
        if (commonResponse.isSuccess() && commonResponse.getData() != null) {
            return !commonResponse.getData();
        } else {
            return true;
        }
    }

    /**
     * 患者私聊BD，超过15分钟无人回复，生成BD回复工单时，群聊中推送默认安抚文案
     */
    private void sendSystemMsgToPrivateChatGroup(String groupId, Long ucDoctorId, Long ucPatientId) {
        try {
            if (StringUtils.isBlank(groupId)) {
                log.error("患者私聊BD，超过15分钟无人回复，生成BD回复工单时，群聊中推送默认安抚文案，sendSystemMsgToPrivateChatGroup时groupId为空");
                return;
            }
            String key = RedisKeyGenerator.genImGroupPreWaitBuyAiAgentSwitchKey(groupId);
            if (BooleanUtil.isTrue(genericRedisTemplate.hasKey(key))) {
                log.warn("当前群聊处于智能体服务中，不推送系统话术,groupId:{}", groupId);
                return;
            }
            //智能体结束，有处理中的待购工单，则不推送系统话术
            QueryWorkOrderListReq req = new QueryWorkOrderListReq();
            req.setBusinessType(WorkOrderBusinessTypeEnum.TO_BE_PAY.getCode());
            req.setUcDoctorId(ucDoctorId);
            req.setUcPatientId(ucPatientId);
            req.setStates(Stream.of(WorkOrderStateTypeEnum.TO_BE_ALLOCATE.getCode(), WorkOrderStateTypeEnum.PENDING.getCode(), WorkOrderStateTypeEnum.DOING.getCode()).collect(Collectors.toSet()));
            List<WorkOrderInfoResp> workOrderInfoRespList = workOrderCenterFeignPlus.queryList(req);
            if (CollUtil.isNotEmpty(workOrderInfoRespList)) {
                log.info("当前群聊有待购待处理工单，不推送系统话术,groupId:{}", groupId);
                return;
            }
            System50Msg system50Msg = new System50Msg();
            system50Msg.setToPatient(MsgContentConstant.PRIVATE_CHAT_MSG_TO_PATIENT);
            system50Msg.setToBd(MsgContentConstant.PRIVATE_CHAT_MSG_TO_BD);
            system50Msg.setToDa(MsgContentConstant.PRIVATE_CHAT_MSG_TO_DA);
            imMessageHandler.sendCustomMessageToGroupByAdmin(groupId, MsgTypeEnum.PRIVATE_CHAT_EVENT_REMIND_PATIENT.getBusinessType(), system50Msg);
        } catch (Exception e) {
            log.error("sendSystemMsgToPrivateChatGroup异常", e);
        }
    }

    /**
     * 医生私聊BD，超过15分钟无人回复，生成BD回复工单时，群聊中推送默认安抚文案
     */
    private void sendDoctorSystemMsgToPrivateChatGroup(String groupId) {
        log.info("医生私聊BD，超过15分钟无人回复:{}", groupId);
        try {
            if (StringUtils.isBlank(groupId)) {
                log.error("医生私聊BD，超过15分钟无人回复，生成BD回复工单时，群聊中推送默认安抚文案，sendDoctorSystemMsgToPrivateChatGroup时groupId为空");
                return;
            }
            System50Msg system50Msg = new System50Msg();
            system50Msg.setToDoctor(MsgContentConstant.DOCTOR_PRIVATE_CHAT_MSG_TO_DOCTOR);
            system50Msg.setToBd(MsgContentConstant.DOCTOR_PRIVATE_CHAT_MSG_TO_BD);
            system50Msg.setToDa(MsgContentConstant.DOCTOR_PRIVATE_CHAT_MSG_TO_DA);
            imMessageHandler.sendCustomMessageToGroupByAdmin(groupId, MsgTypeEnum.DOCTOR_PRIVATE_CHAT_EVENT_REMIND_PATIENT.getBusinessType(), system50Msg);
        } catch (Exception e) {
            log.error("sendSystemMsgToPrivateChatGroup异常", e);
        }
    }

    @Override
    public void innerHandleWorkOrder(HandleWorkOrderMqMsg message) {
        WorkOrderInfoQueryReq req = new WorkOrderInfoQueryReq();
        req.setUcDoctorId(message.getUcDoctorId());
        req.setUcPatientId(message.getUcPatientId());
        req.setBusinessType(message.getWorkOrderType());
        req.setType(WorkOrderType.BD_REPLY.getCode());
        req.setStateList(Arrays.asList(WorkOrderState.TO_BE_ALLOCATE.getCode(), WorkOrderState.PENDING.getCode(), WorkOrderState.DOING.getCode()));
        cn.strong.common.base.Result<List<WorkOrderInfoRespDto>> listResult = workOrderCenterFeignClient.queryWorkOrder(req);
        List<WorkOrderInfoRespDto> workOrderList = listResult.getData();
        log.info("内部处理完成建档工单,ucPatietnId:{},recomId:{}", message.getUcPatientId(), message.getRecomId());
        if (CollectionUtils.isEmpty(workOrderList)) {
            log.info("患者ucId:{},医生ucId:{},不存在建档工单", message.getUcPatientId(), message.getUcDoctorId());
            return;
        }
        workOrderList.forEach(s -> {
            WorkOrderBaseRequest request = new WorkOrderBaseRequest();
            request.setRequestId(IdWorker.getId());
            request.setEventName(WorkOrderCenterEventTypeEnum.COMPLETE_EVENT.getValue());
            request.setWorkOrderId(s.getId());
            JSONObject jsonObject = workOrderCenterFeignClient.sendEventHandle((JSONObject) JSONObject.toJSON(request));
            log.info("工单内部处理请求结果 jsonObject:{},workOrderId:{}", jsonObject, s.getId());
        });
    }

    private String redisValueDeal(String redisValue) {
        return redisValue.replace("\"", "");
    }

    @Override
    public void test(FollowupPlanToBeConfirmedMqMsg message) {
        FollUpCoincideEventReq req = new FollUpCoincideEventReq();
        HealthExtraInfo extraInfo = new HealthExtraInfo();
        extraInfo.setRequestId(IdWorker.getId());
        extraInfo.setUcPatientId(message.getUcPatientId());
        extraInfo.setUcPatientName(message.getUcPatientName());
        extraInfo.setUcDoctorId(message.getUcDoctorId());
        extraInfo.setUcDoctorName(message.getUcDoctorName());
        extraInfo.setDoctorPatientGroupId(message.getDoctorPatientGroupId());
        extraInfo.setAssistantPatientGroupId(message.getAssistantPatientGroupId());
        extraInfo.setTransferFlag(0);
        extraInfo.setPrescriptionId(message.getPrescriptionId());
        extraInfo.setReminder(String.format("患者{}", message.getUcPatientName()));
        extraInfo.setReminderType(0);
        req.setExtraInfo(extraInfo);
        req.setPriority(20);
        req.setTitle(String.format(DoctorAssistantConstant.FOLLOWUP_PLAN_TO_Efficacy_Tracking, message.getSerialNumber(), message.getRemark()));
        req.setSource(1);
        req.setEventName(WorkOrderCenterEventTypeEnum.FOLLOWING_REPLY.getValue());
        req.setTenantId(DockingConstant.TENANT_ID);
        req.setRequestId(IdWorker.getId());
        workOrderCenterFeignClient.sendEventHandle((JSONObject) JSONObject.toJSON(req));
    }

    @Override
    public WorkOrderContent getDAContent(String assistantPatientGroupId, Long ucUserId) {
        PrivateChatWorkOrderMqMsg mqMsg = PrivateChatWorkOrderMqMsg.builder().assistantPatientGroupId(assistantPatientGroupId).build();
        DaDoctorAssistantVO daDoctorAssistantVO = getDoctorAssistantInfo(ucUserId);
        return buildDAContent(mqMsg, daDoctorAssistantVO);
    }

    private Map<String, Object> getDiseaseMsgContentMap(String patientDiseaseId) {
        DiseaseMessageDTO messageVO = new DiseaseMessageDTO();
        //获取病历信息
        ResponseVO<DiseaseVO> responseVO = emrFeignClient.getRecordDetail(patientDiseaseId);
        if (responseVO.getData() != null && responseVO.getData().size() > 0) {
            DiseaseVO disease = responseVO.getData().get(0);
            BeanUtils.copyProperties(disease, messageVO);
            String imgStr = JSONObject.toJSONString(disease.getImgUrls());
            messageVO.setImgUrls(imgStr);
            messageVO.setId(patientDiseaseId);
            if (Objects.nonNull(disease.getMedicationNames())) {
                List<String> medicationNames = disease.getMedicationNames();
                messageVO.setMedicationNames(CollectionUtils.isNotEmpty(medicationNames) ?
                        medicationNames.stream().collect(Collectors.joining("，")) : "");
            }
            return JSONObject.parseObject(JSONObject.toJSONString(messageVO), Map.class);
        } else {
            return Collections.emptyMap();
        }
    }


    @Override
    public void createFollowupPlanToBeConfirmed(FollowupPlanToBeConfirmedMqMsg message) {
        CommonResponse<Boolean> response = doctorListService.checkDoctorBlackList(message.getUcDoctorId(), DA_BLACK_LIST);
        ;
        if (response != null && !response.getData()) {
            FollUpCoincideEventReq req = new FollUpCoincideEventReq();
            HealthExtraInfo extraInfo = new HealthExtraInfo();
            extraInfo.setRequestId(IdWorker.getId());
            extraInfo.setUcPatientId(message.getUcPatientId());
            extraInfo.setUcPatientName(message.getUcPatientName());
            extraInfo.setUcDoctorId(message.getUcDoctorId());
            extraInfo.setUcDoctorName(message.getUcDoctorName());
            extraInfo.setDoctorPatientGroupId(message.getDoctorPatientGroupId());
            extraInfo.setAssistantPatientGroupId(StringUtils.isEmpty(message.getAssistantPatientGroupId()) ? null : message.getAssistantPatientGroupId());
            extraInfo.setTransferFlag(WorkOrderConstant.NO_TRANSFER);
            extraInfo.setDoctorId(message.getDoctorId());
            extraInfo.setPrescriptionId(message.getPrescriptionId());
            extraInfo.setReminder(message.getUcPatientName());
            extraInfo.setReminderType(AccountTypeEnum.PATIENT.getValue());
            extraInfo.setWorkOrderTask(String.format(DoctorAssistantConstant.FOLLOWUP_PLAN_TO_BECONFIRMED_WORDS, message.getSerialNumber()));
            extraInfo.setSerialNumber(message.getSerialNumber());
            extraInfo.setPrescriptionId(message.getPrescriptionId());
            if (!Objects.isNull(message.getOnline())) {
                extraInfo.setPrescriptionType(message.getOnline() ? PrescriptionConstant.PRES_ONLINE : PrescriptionConstant.PRES_OFFLINE);
            }
            Result<PatientVO> patientVOResult = patientFacade.selectById(message.getPatientId());
            extraInfo.setIcon(Optional.ofNullable(patientVOResult.getData()).map(PatientVO::getHeadUrl).orElse(StringUtils.EMPTY));
            req.setExtraInfo(extraInfo);
            req.setPriority(WorkOrderPriority.NORMAL.getCode());
            req.setTitle(String.format(DoctorAssistantConstant.FOLLOWUP_PLAN_TO_BECONFIRMED_WORDS, message.getSerialNumber()));
            req.setSource(WorkOrderSource.USER.getCode());
            req.setEventName(WorkOrderCenterEventTypeEnum.FOLLUP_COINCIDE.getValue());
            req.setTenantId(DockingConstant.TENANT_ID);
            req.setRequestId(IdWorker.getId());
            JSONObject jsonObject = workOrderCenterFeignClient.sendEventHandle((JSONObject) JSONObject.toJSON(req));
            log.info("随访待确认工单事件请求结果 result:{}", jsonObject);
        } else {
            log.info("黑名单医生生成工单，ucDoctorId", message.getUcDoctorId());
        }
    }

    @Override
    public void createEfficacyTracking(FollowupPlanToBeConfirmedMqMsg message) {
        //remark 三位组成 1 计划 id 2 流程 id 3 第几次 随访流程
        String[] split = message.getRemark().split(",");
        Long flowId = Long.valueOf(split[1]);
        Long followUpPlanId = Long.valueOf(split[0]);
        EfficacyTrackingMessage msg = new EfficacyTrackingMessage();
        msg.setFollowUpPlanId(followUpPlanId);
        msg.setFollowUpPlanFlowId(flowId);
        msg.setFlowResultStatus(0);
        msg.setUcDoctorId(message.getUcDoctorId());
        msg.setUcPatientId(message.getUcPatientId());
        String groupId = message.getDoctorPatientGroupId();
        if (StringUtils.isEmpty(groupId)) {
            groupId = workOrderEventParent.getGroupInfo(message.getUcPatientId(), message.getUcDoctorId()).getGroupId();
        }
        msg.setGroupId(groupId);
        msg.setPrivateGroupId(msg.getPrivateGroupId());
        CommonResponse<MsgVO> response = imServiceApi.sendCustomMessageToGroupByAdmin(
                message.getAssistantPatientGroupId(),
                String.valueOf(MsgTypeEnum.EFFICACY_TRACKING_TO_BE_EVALUATED.getBusinessType()),
                JacksonUtils.beanToMap(msg)
        );
        //修改随访阶段推送人
        UpdateFollowUpPlansFlowDTO flowDTO = new UpdateFollowUpPlansFlowDTO();
        flowDTO.setFlowId(flowId);
        flowDTO.setFlowPushByType(FollowUpConstant.FLOW_PUSH_TYPE_SYSTEM);
        CommonResponse<Void> updateResult = followupServiceApi.updateFollowupPlanFlow(flowDTO);
        log.info("系统推送疗效跟踪卡片结果：MsgVO:{}", response.getData());
        message.setCreateType(1);
        mqMessageHandler.sendSelfDefineDelayMsg(topIdDoctorAssistantWorkOrder, tagIdWorkOrderFollowingCreateEvent, followingCreateDelayTime, message);
        //设置患者 6小时缓存
//        redisTemplate.opsForValue().set(FollowUpConstant.EFFICACY_TRACKING+message.getUcPatientId().toString()+message.getAssistantPatientGroupId(),JSONObject.toJSONString(message),
//                expireTime, TimeUnit.MINUTES);
        //发送聊天自定义 消息
        //imServiceApi.sendTextMessageToGroupWithGroupIdByAdmin(message.getAssistantPatientGroupId(), message.getContent());
    }

    @Override
    public void createEfficacyTrackingWorkOrder(FollowupPlanToBeConfirmedMqMsg message) {
        FollUpCoincideEventReq req = new FollUpCoincideEventReq();
        HealthExtraInfo extraInfo = new HealthExtraInfo();
        String remark = message.getRemark();
        String[] split = remark.split(",");
        extraInfo.setRequestId(IdWorker.getId());
        extraInfo.setUcPatientId(message.getUcPatientId());
        extraInfo.setUcDoctorId(message.getUcDoctorId());
        extraInfo.setUcDoctorName(message.getUcDoctorName());
        extraInfo.setDoctorId(message.getDoctorId());
        extraInfo.setDoctorPatientGroupId(message.getDoctorPatientGroupId());
        extraInfo.setAssistantPatientGroupId(message.getAssistantPatientGroupId());
        extraInfo.setTransferFlag(0);
        extraInfo.setFollUpPlanId(message.getFollUpPlanIds().get(0));
        extraInfo.setPrescriptionId(message.getPrescriptionId());
        extraInfo.setReminderType(1);
        extraInfo.setSerialNumber(message.getSerialNumber());
        //优先取 实名再取 昵称 ，最后用户中心id
        Result<PatientVO> patientVOResult = patientFacade.selectById(message.getPatientId());
        log.info("获取患者信息 patientVOResult :{}", patientVOResult);
        PatientVO patientVO = patientVOResult.getData();
        String name = patientVO.getName();
        String nickName = patientVO.getNickName();
        String patientName;
        patientName = StringUtils.isNotEmpty(name) ? name : nickName;
        patientName = StringUtils.isNotEmpty(patientName) ? patientName : StringUtils.join("患者", patientVO.getUcUserId());
        extraInfo.setUcPatientName(patientName);
        extraInfo.setIcon(Optional.ofNullable(patientVOResult.getData()).map(PatientVO::getHeadUrl).orElse(StringUtils.EMPTY));
        extraInfo.setReminder(extraInfo.getUcPatientName());
        extraInfo.setWorkOrderTask(String.format(DoctorAssistantConstant.FOLLOWUP_PLAN_TO_Efficacy_Tracking, message.getSerialNumber(), split[2]));
        req.setExtraInfo(extraInfo);
        req.setPriority(20);
        req.setSource(1);
        req.setEventName(WorkOrderCenterEventTypeEnum.FOLLOWING_REPLY.getValue());
        req.setTenantId(DockingConstant.TENANT_ID);
        req.setRequestId(IdWorker.getId());
        log.info("开始调用生成中台疗效工单 参数:{}", req);
        JSONObject jsonObject = workOrderCenterFeignClient.sendEventHandle((JSONObject) JSONObject.toJSON(req));
        if ((int) jsonObject.get("code") == 200) {
            String data = jsonObject.get("data").toString();
            log.info("开始回调修改流程状态:{}", data);
            followFeignClient.updateStatus(data, split[1]);
        }
    }

    @Override
    public void followingCreateEvent(FollowupPlanToBeConfirmedMqMsg message) {
        //remark 三位组成 1 计划 id 2 流程 id 3 第几次 随访流程
        String[] split = message.getRemark().split(",");
        Long flowId = Long.valueOf(split[1]);
        if (Objects.isNull(flowId)) {
            log.info("生成疗效跟踪待跟进工单随访流程id为空");
            return;
        }
        CommonResponse<FollowUpPlanVO> planVO = followupServiceApi.getDaPlanId(message.getSerialNumber());
        log.info("getDaPlanId success:{}", JSONObject.toJSONString(planVO));
        if (Objects.nonNull(planVO.getData()) && Objects.equals(planVO.getData().getPlanStatus(), FollowUpConstant.PLAN_STATUS_CANCEL)) {
            log.info("随访状态不正确 message:{}", JSONObject.toJSONString(message));
            return;
        }
        if (Objects.equals(com.drstrong.health.assistant.constants.WorkOrderConstant.CREATETYPE_PATIENT, message.getCreateType())) {
            Date currentDate = com.drstrong.health.common.utils.DateUtil.getCurrentDate();
            //15min内是否发起私聊
            CommonResponse<Boolean> response = imChatRecordApi.whetherUsersChatInGroups(
                    Arrays.asList(message.getAssistantPatientGroupId()),
                    message.getUcPatientId(),
                    AccountTypeEnum.PATIENT.getValue(),
                    com.drstrong.health.common.utils.DateUtil.addSeconds(currentDate, -followingCreateBadResultDelayTime).getTime(),
                    currentDate.getTime(),
                    MsgTypeEnum.getMsgTypeNotCmdNotIn(Collections.singletonList(MsgTypeEnum.EFFICACY_TRACKING_EVALUATED.getBusinessType())).stream().map(MsgTypeEnum::getBusinessType).collect(Collectors.toList())
            );
            log.info("whetherUsersChatInGroups success :{}", JSONObject.toJSONString(response));
            if (response.isSuccess() && response.getData()) {
                log.info("查询到存在聊天记录 message:{}", JSONObject.toJSONString(message));
                return;
            }
            //15min内是否发起问诊
            Result<Integer> result = cureFeignClient.selectCureCountByDateAndIdAndCreatTime(
                    message.getUcPatientId(), LocalDateTime.now().plus(-15, ChronoUnit.MINUTES), LocalDateTimeUtil.now());
            log.info("selectCureCountByDateAndIdAndCreatTime success:{}", JSONObject.toJSONString(result));
            if (result.isSuccess() && result.getData() > 0) {
                log.info("15分钟内发起问诊 message:{}", JSONObject.toJSONString(message));
                return;
            }
            sendFollowingCreateEvent(planVO, message, flowId);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rollbackPendingWorkOrder(RollbackPendingWorkOrderMqMsg message) {
        WorkOrderInfoRespDto dto = workOrderCenterFeignPlus.queryWorkOrderById(message.getWorkOrderId());
        if (!Objects.equals(dto.getState(), WorkOrderStateTypeEnum.PENDING.getCode())) {
            log.info("工单状态已变更为：{}，RollbackPendingWorkOrder消费结束", dto.getState());
            return;
        }

        if (Boolean.FALSE.equals(DateUtil.compareLocalDateTimeWithinSeconds(dto.getStartTime(), DateUtil.dateFormatterToLocalDateTime(message.getAllocateTime())))) {
            log.info("工单已重新分配处理，RollbackPendingWorkOrder消费结束");
            return;
        }

        // 处理健管连续未处理工单记录
        daDoctorAssistantService.doctorAssistantUntreatedNote(message.getDoctorAssistantErpId(), WorkOrderOperateTypeEnum.PENDING_NO_DEAL.getCode());

        // 工单回滚
        workOrderService.rollbackWorkOrder(WorkOrderConstant.ALLOCATE_TAG_NOT_DEAL, RollBackDetailTypeEnum.PENDING_OVER_TIME.getCode(), Collections.singletonList(dto), false);

        // 清除待分配列表 2023-12-29 工单优化迭代去除
//        workOrderService.trimAllotWorkOrderListByErpId(message.getDoctorAssistantErpId());
    }

    @Override
    public void rollbackDoingWorkOrder(RollbackDoingWorkOrderMqMsg message) {
        log.info("后端自动回滚工单，request:{}", message);
        //加分布式锁，防止前后端同时回滚
        String key = RedisConstant.getAutoRollbackWorkOrderLockKey(message.getWorkOrderId());
        if (!redisTemplate.opsForValue().setIfAbsent(key, "1", 5, TimeUnit.SECONDS)) {
            log.warn("后端自动回滚工单，加锁失败，workOrderId:{}", message.getWorkOrderId());
            return;
        }
        try {
            WorkOrderInfoRespDto dto = workOrderCenterFeignPlus.queryWorkOrderById(message.getWorkOrderId());
            if (!Objects.equals(dto.getState(), WorkOrderStateTypeEnum.DOING.getCode())) {
                log.info("rollbackDoingWorkOrder 工单状态已变更为：{}，消费结束", dto.getState());
                return;
            }

            if (Boolean.FALSE.equals(DateUtil.compareLocalDateTimeWithinSeconds(dto.getDealTime(), DateUtil.dateFormatterToLocalDateTime(message.getDealTime())))) {
                log.info("rollbackDoingWorkOrder 工单已重新分配处理，消费结束");
                return;
            }

            // 计算出当前时间和开始处理时间的时间差  如果 续期时间 = 配置时间 - 该时间 > 0 （单位秒） 说明未到该过期时间，开始转发续期
            long nowTimestamp = System.currentTimeMillis();
            long dealTimeTimestamp = dto.getDealTime().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
            long renewalSeconds = rollbackDoingWorkorderDelaySeconds - (nowTimestamp - dealTimeTimestamp) / 1000;
            // 误差范围设置为3s 配置 误差范围内直接处理  范围外重新发mq处理
            if (renewalSeconds > renewalSecondsRange) {
                log.info("rollbackDoingWorkOrder 未到该过期时间，开始转发续期：nowTimestamp={},dealTimeTimestamp={},renewalSeconds={}", nowTimestamp, dealTimeTimestamp, renewalSeconds);
                RollbackDoingWorkOrderMqMsg newRollMessage = new RollbackDoingWorkOrderMqMsg();
                newRollMessage.setWorkOrderId(message.getWorkOrderId());
                newRollMessage.setDealTime(message.getDealTime());
                newRollMessage.setDoctorAssistantErpId(message.getDoctorAssistantErpId());
                mqMessageHandler.sendSelfDefineDelayMsg(rollbackDoingWorkorderTopic, null, renewalSeconds, newRollMessage);
                return;
            }


            LocalDateTime communicateTime = workOrderService.getRecentCommunicateTime(dto, Boolean.TRUE);
            log.info("rollbackDoingWorkOrder 获取最近交流时间：{}", communicateTime);
            if (communicateTime == null) {
                workOrderService.rollbackWorkOrder(WorkOrderConstant.ALLOCATE_TAG_DEAL_NOT_COMMUNICATE, RollBackDetailTypeEnum.DOING_OVER_TIME.getCode(), Collections.singletonList(dto), false);
                HealthExtraInfo info = JSON.parseObject(dto.getExtraInfo(), HealthExtraInfo.class);
                Set<BatchQueryGroupDTO> batchGroupIdsSet = new HashSet<>();
                Map<String, Object> content = new HashMap<>();
                content.put("ucAssistantId", message.getUcUserId());
                content.put("ucDoctorId", info.getUcDoctorId());
                content.put("ucPatientId", info.getUcPatientId());
                if (Objects.equals(dto.getBusinessType(), WorkOrderBusinessTypeEnum.GUIDE_CONSULT.getCode())
                        || Objects.equals(WorkOrderBusinessType.REQUIREMENT_TRACKING.getCode(), dto.getBusinessType())) {
                    content.put("guideConsultGroupId", info.getGuideConsultGroupId());
                    workOrderService.addBatchGroupParam(batchGroupIdsSet, info.getUcDoctorId(), info.getUcPatientId(), ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue());
                } else if (Objects.equals(dto.getBusinessType(), WorkOrderBusinessTypeEnum.FOLLOWUP_REMINDER.getCode())) {
                    content.put("assistantDoctorGroupId", info.getGuideConsultGroupId());
                    workOrderService.addBatchGroupParam(batchGroupIdsSet, info.getUcDoctorId(), info.getUcPatientId(), ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue());
                } else {
                    content.put("doctorPatientGroupId", info.getDoctorPatientGroupId());
                    content.put("assistantPatientGroupId", info.getAssistantPatientGroupId());
                    workOrderService.addBatchGroupParam(batchGroupIdsSet, info.getUcDoctorId(), info.getUcPatientId(), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
                    workOrderService.addBatchGroupParam(batchGroupIdsSet, info.getUcDoctorId(), info.getUcPatientId(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
                    workOrderService.addBatchGroupParam(batchGroupIdsSet, info.getUcDoctorId(), info.getUcPatientId(), ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue());
                }

                // 重新赋值content
                reBuildContent(info, batchGroupIdsSet, content);

                log.info("处理中工单：{}超出阈值回滚工单发送IM消息给前端：{}", dto.getId(), content);
                imServiceApi.sendCustomMessageToUserByAdmin(UserTypeEnum.DOCTOR_ASSISTANT.getValue(), message.getUcUserId(), String.valueOf(MsgTypeEnum.DOING_WORK_ORDER_ROLLBACK.getBusinessType()), content);
                // 清除工单回滚信息缓存
                String daWorkRollbackInfoKey = RedisConstant.getDaWorkRollbackInfoKey(message.getDoctorAssistantErpId(), dto.getId());
                redisTemplate.delete(daWorkRollbackInfoKey);
                return;
            }

            long durationSeconds = Duration.between(communicateTime, LocalDateTime.now()).getSeconds();
            long duration3hSeconds = Duration.between(LocalDateTime.now(), communicateTime.plusSeconds(rollbackDoingWorkorderDelaySeconds)).getSeconds();
            log.info("rollbackDoingWorkOrder durationSeconds：{}，duration3hSeconds：{}", durationSeconds, duration3hSeconds);
            if (durationSeconds >= rollbackDoingWorkorderDelaySeconds || duration3hSeconds <= 0) {
                log.info("rollbackDoingWorkOrder 超过工单回滚时间阈值，进行回滚");
                workOrderService.rollbackWorkOrder(workOrderService.getWorkOrderAllocateTag(dto), RollBackDetailTypeEnum.DOING_OVER_TIME.getCode(), Collections.singletonList(dto), false);
                HealthExtraInfo info = JSON.parseObject(dto.getExtraInfo(), HealthExtraInfo.class);
                Set<BatchQueryGroupDTO> batchGroupIdsSet = new HashSet<>();
                Boolean lastRelationFlag = daDoctorPatientRelationService.checkIsLastRelationWorkOrder(dto.getId(), info.getUcDoctorId(), info.getUcPatientId(), message.getDoctorAssistantErpId());
                log.info("rollbackDoingWorkOrder 工单回滚，是否为最后一条工单：{}", lastRelationFlag);
                if (Boolean.TRUE.equals(lastRelationFlag)) {
                    DoctorAssistantAndDoctorPatientRelationDealDTO relationDealDto = new DoctorAssistantAndDoctorPatientRelationDealDTO();
                    DaDoctorAssistantVO vo = daDoctorAssistantFeignPlus.selectByErpId(message.getDoctorAssistantErpId());
                    relationDealDto.setDoctorAssistantUcUserId(vo.getUcUserId());
                    relationDealDto.setUcDoctorId(info.getUcDoctorId());
                    relationDealDto.setUcPatientId(info.getUcPatientId());
                    daDoctorPatientRelationService.removeRelation(Collections.singletonList(relationDealDto));
                }

                Map<String, Object> content = new HashMap<>();
                content.put("ucAssistantId", message.getUcUserId());
                content.put("ucDoctorId", info.getUcDoctorId());
                content.put("ucPatientId", info.getUcPatientId());
                if (Objects.equals(dto.getBusinessType(), WorkOrderBusinessTypeEnum.GUIDE_CONSULT.getCode())
                        || Objects.equals(WorkOrderBusinessType.REQUIREMENT_TRACKING.getCode(), dto.getBusinessType())) {
                    content.put("guideConsultGroupId", info.getGuideConsultGroupId());
                    workOrderService.addBatchGroupParam(batchGroupIdsSet, info.getUcDoctorId(), info.getUcPatientId(), ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue());
                } else if (Objects.equals(dto.getBusinessType(), WorkOrderBusinessTypeEnum.FOLLOWUP_REMINDER.getCode())) {
                    content.put("assistantDoctorGroupId", info.getGuideConsultGroupId());
                    workOrderService.addBatchGroupParam(batchGroupIdsSet, info.getUcDoctorId(), info.getUcPatientId(), ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue());
                } else {
                    content.put("doctorPatientGroupId", info.getDoctorPatientGroupId());
                    content.put("assistantPatientGroupId", info.getAssistantPatientGroupId());
                    workOrderService.addBatchGroupParam(batchGroupIdsSet, info.getUcDoctorId(), info.getUcPatientId(), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
                    workOrderService.addBatchGroupParam(batchGroupIdsSet, info.getUcDoctorId(), info.getUcPatientId(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
                    workOrderService.addBatchGroupParam(batchGroupIdsSet, info.getUcDoctorId(), info.getUcPatientId(), ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue());
                }

                // 重新赋值content
                reBuildContent(info, batchGroupIdsSet, content);

                log.info("处理中工单：{}超出阈值回滚工单发送IM消息给前端：{}", dto.getId(), content);
                imServiceApi.sendCustomMessageToUserByAdmin(UserTypeEnum.DOCTOR_ASSISTANT.getValue(), message.getUcUserId(), String.valueOf(MsgTypeEnum.DOING_WORK_ORDER_ROLLBACK.getBusinessType()), content);

                // 清除工单回滚信息缓存
                String daWorkRollbackInfoKey = RedisConstant.getDaWorkRollbackInfoKey(message.getDoctorAssistantErpId(), dto.getId());
                redisTemplate.delete(daWorkRollbackInfoKey);
            } else {
                RollbackDoingWorkOrderMqMsg newRollMessage = new RollbackDoingWorkOrderMqMsg();
                newRollMessage.setWorkOrderId(message.getWorkOrderId());
                newRollMessage.setDealTime(message.getDealTime());
                newRollMessage.setDoctorAssistantErpId(message.getDoctorAssistantErpId());
                mqMessageHandler.sendSelfDefineDelayMsg(rollbackDoingWorkorderTopic, null, duration3hSeconds, newRollMessage);
            }
        } finally {
            if (Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
                redisTemplate.delete(key);
            }
        }

    }

    private void reBuildContent(HealthExtraInfo info, Set<BatchQueryGroupDTO> batchGroupIdsSet, Map<String, Object> content) {
        List<WorkOrderGroupInfoDTO> groupInfoData = imFeignPro.getWorkOrderGroupInfoByUcUserIds(new ArrayList<>(batchGroupIdsSet));
        if (CollectionUtil.isNotEmpty(groupInfoData)) {
            WorkOrderGroupInfoDTO guideGroup = filterWorkOrderGroupInfo(groupInfoData, info.getUcDoctorId(), info.getUcPatientId(), ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue());
            WorkOrderGroupInfoDTO doctorPatientGroup = filterWorkOrderGroupInfo(groupInfoData, info.getUcDoctorId(), info.getUcPatientId(), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
            WorkOrderGroupInfoDTO patientPrivateGroup = filterWorkOrderGroupInfo(groupInfoData, info.getUcDoctorId(), info.getUcPatientId(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
            WorkOrderGroupInfoDTO doctorPrivateGroup = filterWorkOrderGroupInfo(groupInfoData, info.getUcDoctorId(), info.getUcPatientId(), ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue());

            if (guideGroup != null && StrUtil.isNotEmpty(guideGroup.getGuideConsultGroupId())) {
                content.put("guideConsultGroupId", guideGroup.getGuideConsultGroupId());
            }
            if (doctorPatientGroup != null && StrUtil.isNotEmpty(doctorPatientGroup.getGroupId())) {
                content.put("doctorPatientGroupId", doctorPatientGroup.getGroupId());
            }
            if (patientPrivateGroup != null && StrUtil.isNotEmpty(patientPrivateGroup.getGuideConsultGroupId())) {
                content.put("assistantPatientGroupId", patientPrivateGroup.getGuideConsultGroupId());
            }
            if (doctorPrivateGroup != null && StrUtil.isNotEmpty(doctorPrivateGroup.getDoctorDaGroupId())) {
                content.put("doctorDaGroupId", doctorPrivateGroup.getDoctorDaGroupId());
            }
        }
    }


    private WorkOrderGroupInfoDTO filterWorkOrderGroupInfo(List<WorkOrderGroupInfoDTO> otherGroupInfoData, Long ucDoctorId, Long ucPatientId, Integer groupType) {
        List<WorkOrderGroupInfoDTO> collect = otherGroupInfoData.stream()
                .filter(data -> Objects.equals(data.getUcPatientId(), ucPatientId)
                        && Objects.equals(data.getUcDoctorId(), ucDoctorId)
                        && Objects.equals(data.getGroupType(), groupType))
                .collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(collect)) {
            return collect.get(0);
        }
        return null;
    }

    @Override
    public void restRollbackWorkOrder(RestRollbackWorkOrderMqMsg message) {
        Long letaoUserId = leTaoOrgCenterFeignPlus.getLetaoUserIdByErpId(message.getDoctorAssistantErpId());
        QueryWorkOrderListReq req = new QueryWorkOrderListReq();
        Set<Integer> stateSet = new HashSet<>();
        stateSet.add(WorkOrderStateTypeEnum.PENDING.getCode());
        stateSet.add(WorkOrderStateTypeEnum.DOING.getCode());
        req.setStates(stateSet);
        req.setBelongUserId(letaoUserId);
        List<WorkOrderInfoResp> respList = workOrderCenterFeignPlus.queryList(req);
        Integer rollbackType = message.getRollBackDetailType() == null ? RollBackDetailTypeEnum.DEAL_TO_REST.getCode() : message.getRollBackDetailType();
        workOrderService.rollbackWorkOrder(null, rollbackType, BeanUtil.copyToList(respList, WorkOrderInfoRespDto.class), true);
        List<DoctorAssistantAndDoctorPatientRelationDealDTO> list = new ArrayList<>();
        DaDoctorAssistantVO vo = daDoctorAssistantFeignPlus.selectByErpId(message.getDoctorAssistantErpId());
        for (WorkOrderInfoResp resp : respList) {
            DoctorAssistantAndDoctorPatientRelationDealDTO dto = new DoctorAssistantAndDoctorPatientRelationDealDTO();
            HealthExtraInfo info = JSON.parseObject(resp.getExtraInfo(), HealthExtraInfo.class);
            dto.setDoctorAssistantUcUserId(vo.getUcUserId());
            dto.setUcDoctorId(info.getUcDoctorId());
            dto.setUcPatientId(info.getUcPatientId());
            list.add(dto);
        }
        daDoctorPatientRelationService.removeRelation(list);
        workOrderService.trimAllotWorkOrderListByErpId(message.getDoctorAssistantErpId());
    }

    @Override
    public void updatePatientReplyWorkOrderRelation(PatientReplyWorkOrderMqMsg message) {
        try {
            //复诊提醒工单获取工单id，根据群拆分患者或医生信息，查询工单id
            List<Long> workOrderFollowupList = getWorkOrderFollowupList(message);

            //获取正常渠道工单id
            QueryWorkOrderListReq req = new QueryWorkOrderListReq();
            req.setState(WorkOrderStateTypeEnum.TO_BE_ALLOCATE.getCode());
            req.setAllocateTag(WorkOrderConstant.ALLOCATE_TAG_DEAL_COMMUNICATE);
            if (Objects.equals(message.getGroupType(), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue())) {
                req.setDoctorPatientGroupId(message.getGroupId());
            }
            if (Objects.equals(message.getGroupType(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue())) {
                req.setAssistantPatientGroupId(message.getGroupId());
            }
            if (Objects.equals(message.getGroupType(), ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue())) {
                req.setGuideConsultGroupId(message.getGroupId());
            }
            List<WorkOrderInfoResp> list = workOrderCenterFeignPlus.queryList(req);
            if (CollUtil.isEmpty(list) && CollectionUtils.isEmpty(workOrderFollowupList)) {
                log.info("患者发送消息，不存在已处理未完成工单，不做处理");
                return;
            }
            List<Long> workOrderIdList = list.stream().map(WorkOrderInfoResp::getId).collect(Collectors.toList());
            List<Long> combinedList = Stream.concat(workOrderFollowupList.stream(), workOrderIdList.stream())
                    .distinct()
                    .collect(Collectors.toList());
            daPatientReplyWorkOrderRelationService.checkAndDealPatientReplyRelation(message.getGroupId(), message.getGroupType(), combinedList, message.getReplyTime());
        } catch (Exception e) {
            log.error("处理患者回复工单信息-失败message:{} error:{}", message, e);
        }
    }

    private List<Long> getWorkOrderFollowupList(PatientReplyWorkOrderMqMsg message) {
        // 获取指定群组ID的所有群组成员
        AllGroupMemberVO vo = imFeignPro.getAllGroupMembers(message.getGroupId());
        if (Objects.isNull(vo)) {
            log.warn("未查询到群组成员，groupId:{}", message.getGroupId());
            return Collections.emptyList();
        }

        //私聊群和导诊群，查询子工单查询患者即可，三方群，先查询医生获取parent_task_id，再进行查询
        List<AdSubTaskRecord> adSubTaskRecords = buildPatientReplySubTaskRecordList(message, vo);
        if (CollectionUtils.isEmpty(adSubTaskRecords)) {
            log.warn("未找到子任务记录，message:{}", message);
            return Collections.emptyList();
        }

        // 从子任务中提取工单ID
        Set<Long> workIdSet = adSubTaskRecords.stream().map(AdSubTaskRecord::getWorkOrderId).collect(Collectors.toSet());
        // 准备查询工单的请求
        QueryWorkOrderListReq req = new QueryWorkOrderListReq();
        req.setState(WorkOrderStateTypeEnum.TO_BE_ALLOCATE.getCode());
        req.setAllocateTag(WorkOrderConstant.ALLOCATE_TAG_DEAL_COMMUNICATE);
        req.setIds(workIdSet);
        // 从工单中心查询工单
        List<WorkOrderInfoResp> list = workOrderCenterFeignPlus.queryList(req);
        if (CollectionUtils.isEmpty(list)) {
            log.warn("未找到工单，req:{}", req);
            return Collections.emptyList();
        }
        // 返回唯一的工单ID列表
        log.info("获取最后符合标签条件的工单:{}", list);
        return list.stream().map(WorkOrderInfoResp::getId).distinct().collect(Collectors.toList());
    }

    private List<AdSubTaskRecord> buildPatientReplySubTaskRecordList(PatientReplyWorkOrderMqMsg message, AllGroupMemberVO vo) {
        Long ucPatientId = vo.getUcPatientId();
        Long ucDoctorId = vo.getUcDoctorId();
        List<AdSubTaskRecord> adSubTaskRecords = new ArrayList<>();
        log.info("患者回复标签-构建子工单数据message：{} vo:{}", message, vo);
        if (Objects.equals(message.getGroupType(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue())
                || Objects.equals(message.getGroupType(), ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue())) {
            if (Objects.isNull(ucPatientId)) {
                log.warn("患者回复标签-未查询到患者，groupId:{}", message.getGroupId());
                return new ArrayList<>();
            }
            // 查询与患者相关的子任务记录
            adSubTaskRecords = adSubTaskRecordService.list(Wrappers.<AdSubTaskRecord>lambdaQuery()
                    .ne(AdSubTaskRecord::getParentTaskId, 0)
                    .eq(AdSubTaskRecord::getRemarks, ucPatientId.toString())
                    .eq(AdSubTaskRecord::getDelFlag, 0)
            );

        } else if (Objects.equals(message.getGroupType(), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue())) {
            //查询医生子工单
            List<AdSubTaskRecord> doctorRecordList = adSubTaskRecordService.list(Wrappers.<AdSubTaskRecord>lambdaQuery()
                    .eq(AdSubTaskRecord::getParentTaskId, 0)
                    .eq(AdSubTaskRecord::getBusinessId, ucDoctorId.toString())
                    .eq(AdSubTaskRecord::getDelFlag, 0)
            );
            if (CollectionUtils.isEmpty(doctorRecordList)) {
                log.warn("未查询到群组成员，groupId:{}", message.getGroupId());
                return new ArrayList<>();
            }

            //查询患者子工单，根据parent_task_id和患者ucId查询
            List<Long> adSubIds = doctorRecordList.stream().map(AdSubTaskRecord::getId).distinct().collect(Collectors.toList());
            log.info("患者回复标签-根据医生工单获取子工单信息adSubIds:{}", adSubIds);
            adSubTaskRecords = adSubTaskRecordService.list(Wrappers.<AdSubTaskRecord>lambdaQuery()
                    .in(AdSubTaskRecord::getParentTaskId, adSubIds)
                    .eq(AdSubTaskRecord::getRemarks, ucPatientId.toString())
                    .eq(AdSubTaskRecord::getDelFlag, 0)
            );
        }
        log.info("患者回复标签-返回子工单数据adSubTaskRecords：{} message：{} vo:{}", adSubTaskRecords, message, vo);
        return adSubTaskRecords;
    }

    @Override
    public void dealWaitingForWorkOrder(DaWorkOrderPoolDealMqMsg message) {
        Map<String, List<Long>> map = message.getOnDutyDoctorAssistantBufferPool();
        for (String erpId : map.keySet()) {
            List<Long> workOrderIdList = map.get(erpId);
            if (CollUtil.isEmpty(workOrderIdList)) {
                continue;
            }
            List<String> workOrderIdStrList = workOrderIdList.stream().map(String::valueOf).collect(Collectors.toList());
            String erpIdKey = RedisKeyGenerator.genDoctorAssistantWaitingForAllotKey(erpId);
            if (Boolean.TRUE.equals(redisTemplate.hasKey(erpIdKey))) {
                Long poolSize = redisTemplate.opsForList().size(erpIdKey);
                if (poolSize != null && poolSize > 0) {
                    redisTemplate.opsForList().trim(erpIdKey, 1, 0);
                }
                redisTemplate.opsForList().rightPushAll(erpIdKey, workOrderIdStrList);
            } else {
                long expireSeconds = DateUtil.getSecondsUntilMidnight();
                redisTemplate.opsForList().rightPushAll(erpIdKey, workOrderIdStrList);
                redisTemplate.expire(erpIdKey, expireSeconds, TimeUnit.SECONDS);
            }
            log.info("saveWaitingForWorkOrderToDoctorAssistantRelation 处理erpId为：{}，待分配列表为：{}", erpId, workOrderIdStrList);
            workOrderService.sendAllocateOneWorkOrderMq(erpId, null);
        }
    }

    @Override
    public void allocateOneWorkOrder(AllocateOneWorkOrderMqMsg message) {
        String redisKey = RedisKeyGenerator.genDoctorAssistantAllotOneWorkOrderKey(message.getErpId());
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "allocateOneWorkOrder", 5, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.info("正在对医助账号：{}分配工单", message.getErpId());
            return;
        }

        // 可能会出现缓存池中的工单自动完成的情况，这里需要跳过当前工单，分配下一条
        Boolean needJumpThisWorkOrder = Boolean.FALSE;
        try {
            Long letaoUserId = leTaoOrgCenterFeignPlus.getLetaoUserIdByErpId(message.getErpId());
            HasWorkOrderQueryReq req = new HasWorkOrderQueryReq();
            req.setTenantId(TenantIdEnum.STRONG_HEALTH.getCode());
            req.setBelongUserId(letaoUserId);
            req.setState(WorkOrderStateTypeEnum.PENDING.getCode());
            req.setType(WorkOrderType.DA_FOLLOW.getCode());
            Boolean havePendingWorkOrder = workOrderCenterFeignPlus.hasWorkOrder(req);

            if (Objects.equals(havePendingWorkOrder, Boolean.TRUE)) {
                log.info("allocateOneWorkOrder 医助账号：{}存在待处理工单", message.getErpId());
                return;
            }

            String erpIdKey = RedisKeyGenerator.genDoctorAssistantWaitingForAllotKey(message.getErpId());
            String workOrderId = redisTemplate.opsForList().leftPop(erpIdKey);
            log.info("allocateOneWorkOrder获取缓存list最左边一条工单id：{}", workOrderId);
            if (StringUtils.isBlank(workOrderId)) {
                return;
            }

            if (message.getUserName() == null) {
                DaDoctorAssistantVO vo = daDoctorAssistantFeignPlus.selectByErpId(message.getErpId());
                message.setUserName(vo.getRealName());
            }

            WorkOrderInfoResp workOrderInfoResp = workOrderCenterFeignPlus.queryById(Long.valueOf(workOrderId));
            if (Objects.equals(workOrderInfoResp.getState(), WorkOrderStateTypeEnum.TO_BE_ALLOCATE.getCode())) {
                DistributeSaveDTO dto = new DistributeSaveDTO();
                dto.setWorkOrderId(Long.valueOf(workOrderId));
                dto.setBelongUserId(letaoUserId);
                dto.setBelongUserErpSn(message.getErpId());
                dto.setBelongUserName(message.getUserName());
                HealthExtraInfo info = JSON.parseObject(workOrderInfoResp.getExtraInfo(), HealthExtraInfo.class);
                dto.setHasTransmit(info.getTransferFlag() == 0 ? Boolean.FALSE : Boolean.TRUE);
                workOrderService.saveSinglePreAllot(dto);
                daPatientReplyWorkOrderRelationService.delReplyByWorkOrderIdList(Collections.singletonList(Long.valueOf(workOrderId)));
            } else {
                needJumpThisWorkOrder = Boolean.TRUE;
            }
        } finally {
            redisTemplate.delete(redisKey);
        }

        if (Objects.equals(needJumpThisWorkOrder, Boolean.TRUE)) {
            workOrderService.sendAllocateOneWorkOrderMq(message.getErpId(), message.getUserName());
        }
    }

    @Override
    public void rollbackOneWorkOrder(RollbackOneWorkOrderMqMsg message) {
        Long letaoUserId = leTaoOrgCenterFeignPlus.getLetaoUserIdByErpId(message.getErpId());

        QueryWorkOrderListReq req = new QueryWorkOrderListReq();
        req.setState(WorkOrderStateTypeEnum.DOING.getCode());
        req.setBelongUserId(letaoUserId);
        List<WorkOrderInfoResp> workOrderInfoRespList = workOrderCenterFeignPlus.queryList(req);
        workOrderInfoRespList = Optional.ofNullable(workOrderInfoRespList).orElse(Lists.newArrayList()).stream()
                .filter(item -> !timelyWorkOrderTypeList.contains(item.getBusinessType())).collect(Collectors.toList());
        log.info("rollbackOneWorkOrder doingWorkorderThresholdValue={},查询数量workOrderInfoRespList.size={}", doingWorkorderThresholdValue, workOrderInfoRespList.size());
        // 处理中工单>阈值，进行回滚
        if (CollUtil.isEmpty(workOrderInfoRespList) || workOrderInfoRespList.size() <= doingWorkorderThresholdValue) {
            log.info("erp编号为：{}的账号暂无工单需要回滚", message.getErpId());
            return;
        }

        workOrderInfoRespList = workOrderInfoRespList.stream()
                .filter(item -> !Objects.equals(item.getId(), message.getWorkOrderId()) && item.getSuspendTag() == 0)
                //.filter(item -> !timelyWorkOrderTypeList.contains(item.getBusinessType()))
                .collect(Collectors.toList());
        if (CollectionUtil.isEmpty(workOrderInfoRespList)) {
            log.info("rollbackOneWorkOrder 排除当前工单和挂起工单后没有可回滚的工单，直接结束");
            return;
        }
        Set<String> groupIdSet = new HashSet<>();
        for (WorkOrderInfoResp resp : workOrderInfoRespList) {
            HealthExtraInfo info = JSON.parseObject(resp.getExtraInfo(), HealthExtraInfo.class);
            if (StringUtils.isNotBlank(info.getAssistantPatientGroupId())) {
                groupIdSet.add(info.getAssistantPatientGroupId());
            }
            if (StringUtils.isNotBlank(info.getDoctorPatientGroupId())) {
                groupIdSet.add(info.getDoctorPatientGroupId());
            }
            if (StringUtils.isNotBlank(info.getGuideConsultGroupId())) {
                groupIdSet.add(info.getGuideConsultGroupId());
            }
        }

        // 获取最早处理的工单
        WorkOrderInfoResp earlistDealWorkOrder;

        List<ChatRecordDTO> dtoList = imFeignPro.getEveryGroupRecentCommunicateMsgList(new ArrayList<>(groupIdSet), null, notMsgTypeList);
        if (CollUtil.isEmpty(dtoList)) {
            // 回滚最早分配的工单
            earlistDealWorkOrder = Collections.min(workOrderInfoRespList, Comparator.comparing(WorkOrderInfoResp::getDealTime, Comparator.nullsLast(Comparator.naturalOrder())));
            rollbackLastOneWorkOrder(message, earlistDealWorkOrder);

            //清除工单回滚信息缓存
            String daWorkRollbackInfoKey = RedisConstant.getDaWorkRollbackInfoKey(message.getErpId(), message.getWorkOrderId());
            redisTemplate.delete(daWorkRollbackInfoKey);
            return;
        }

        for (WorkOrderInfoResp resp : workOrderInfoRespList) {
            resp.setModifiedOn(resp.getDealTime());
            HealthExtraInfo info = JSON.parseObject(resp.getExtraInfo(), HealthExtraInfo.class);
            checkAndSetCommunicate(dtoList, resp, info);
        }
        workOrderInfoRespList.sort(Comparator
                .comparing(WorkOrderInfoResp::getModifiedOn)
                .thenComparing(WorkOrderInfoResp::getPriority));
        log.info("workOrderInfoRespList 排序结果：{}", workOrderInfoRespList);
        earlistDealWorkOrder = workOrderInfoRespList.get(0);
        rollbackLastOneWorkOrder(message, earlistDealWorkOrder);
        //清除工单回滚信息缓存
        String daWorkRollbackInfoKey = RedisConstant.getDaWorkRollbackInfoKey(message.getErpId(), message.getWorkOrderId());
        redisTemplate.delete(daWorkRollbackInfoKey);
    }

    @Override
    public boolean checkNeedRollbackOneWorkOrder(RollbackOneWorkOrderMqMsg message) {
        Long letaoUserId = leTaoOrgCenterFeignPlus.getLetaoUserIdByErpId(message.getErpId());
        QueryWorkOrderListReq req = new QueryWorkOrderListReq();
        req.setState(WorkOrderStateTypeEnum.DOING.getCode());
        req.setBelongUserId(letaoUserId);
        List<WorkOrderInfoResp> workOrderInfoRespList = Optional.ofNullable(workOrderCenterFeignPlus.queryList(req)).orElse(Lists.newArrayList()).stream()
                .filter(item -> !timelyWorkOrderTypeList.contains(item.getBusinessType())).collect(Collectors.toList());
        log.info("checkNeedRollbackOneWorkOrder doingWorkorderThresholdValue={},查询数量workOrderInfoRespList.size={}", doingWorkorderThresholdValue, workOrderInfoRespList.size());
        // 当前处理中的工单数量需要小于阈值才不会回滚   等于的时候也会触发回滚 与处理中不同点在于：处理中是先处理工单 后回滚 而校验时该工单还未处理 因此边界值相差1
        if (workOrderInfoRespList.size() < doingWorkorderThresholdValue) {
            log.info("checkNeedRollbackOneWorkOrder erp编号为：{}的账号暂无工单需要回滚", message.getErpId());
            return false;
        }
        return true;
    }

    private static void checkAndSetCommunicate(List<ChatRecordDTO> dtoList, WorkOrderInfoResp resp, HealthExtraInfo info) {
        boolean communicateFlag = false;
        for (ChatRecordDTO dto : dtoList) {
            LocalDateTime communicateTime = DateUtil.getLocalDateTimeByTimestamp(dto.getTimestamp());
            if ((Objects.equals(dto.getTo(), info.getAssistantPatientGroupId())
                    || Objects.equals(dto.getTo(), info.getDoctorPatientGroupId())
                    || Objects.equals(dto.getTo(), info.getGuideConsultGroupId()))
                    && (communicateTime.isAfter(resp.getModifiedOn()))) {
                communicateFlag = true;
                resp.setModifiedOn(communicateTime);
            }
        }

        if (communicateFlag) {
            resp.setPriority(WorkOrderPriority.HIGH.getCode());
        } else {
            resp.setPriority(WorkOrderPriority.NORMAL.getCode());
        }
    }

    private void rollbackLastOneWorkOrder(RollbackOneWorkOrderMqMsg message, WorkOrderInfoResp needRollBackWorkOrder) {
        WorkOrderInfoRespDto workOrderInfoRespDto = new WorkOrderInfoRespDto();
        BeanUtils.copyProperties(needRollBackWorkOrder, workOrderInfoRespDto);
        workOrderService.rollbackWorkOrder(workOrderService.getWorkOrderAllocateTag(workOrderInfoRespDto),
                RollBackDetailTypeEnum.DOING_OVER_THRESHOLD_VALUE.getCode(),
                Collections.singletonList(workOrderInfoRespDto), false);

        Set<BatchQueryGroupDTO> batchGroupIdsSet = new HashSet<>();
        HealthExtraInfo info = JSON.parseObject(workOrderInfoRespDto.getExtraInfo(), HealthExtraInfo.class);
        Boolean lastRelationFlag = daDoctorPatientRelationService.checkIsLastRelationWorkOrder(workOrderInfoRespDto.getId(), info.getUcDoctorId(), info.getUcPatientId(), info.getErpSn());
        if (Boolean.TRUE.equals(lastRelationFlag) && Objects.equals(workOrderInfoRespDto.getState(), WorkOrderStateTypeEnum.DOING.getCode())) {
            DoctorAssistantAndDoctorPatientRelationDealDTO relationDealDto = new DoctorAssistantAndDoctorPatientRelationDealDTO();
            relationDealDto.setDoctorAssistantUcUserId(message.getUcUserId());
            relationDealDto.setUcDoctorId(info.getUcDoctorId());
            relationDealDto.setUcPatientId(info.getUcPatientId());
            daDoctorPatientRelationService.removeRelation(Collections.singletonList(relationDealDto));
        }

        Map<String, Object> content = new HashMap<>();
        content.put("ucAssistantId", message.getUcUserId());
        content.put("ucDoctorId", info.getUcDoctorId());
        content.put("ucPatientId", info.getUcPatientId());
        if (Objects.equals(workOrderInfoRespDto.getBusinessType(), WorkOrderBusinessTypeEnum.GUIDE_CONSULT.getCode())
                || Objects.equals(WorkOrderBusinessType.REQUIREMENT_TRACKING.getCode(), workOrderInfoRespDto.getBusinessType())) {
            content.put("guideConsultGroupId", info.getGuideConsultGroupId());
            workOrderService.addBatchGroupParam(batchGroupIdsSet, info.getUcDoctorId(), info.getUcPatientId(), ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue());
        } else {
            content.put("doctorPatientGroupId", info.getDoctorPatientGroupId());
            content.put("assistantPatientGroupId", info.getAssistantPatientGroupId());
            workOrderService.addBatchGroupParam(batchGroupIdsSet, info.getUcDoctorId(), info.getUcPatientId(), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
            workOrderService.addBatchGroupParam(batchGroupIdsSet, info.getUcDoctorId(), info.getUcPatientId(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
            workOrderService.addBatchGroupParam(batchGroupIdsSet, info.getUcDoctorId(), info.getUcPatientId(), ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue());
        }

        // 重新赋值content
        reBuildContent(info, batchGroupIdsSet, content);

        log.info("处理中工单：{}超出阈值回滚工单发送IM消息给前端：{}", workOrderInfoRespDto.getId(), content);
        imServiceApi.sendCustomMessageToUserByAdmin(UserTypeEnum.DOCTOR_ASSISTANT.getValue(), message.getUcUserId(), String.valueOf(MsgTypeEnum.DOING_WORK_ORDER_ROLLBACK.getBusinessType()), content);
    }

    @Override
    public void pullingWarningTip(WarningTipByPullingMqMsg message) {
        Long ucUserId = message.getUcUserId();
        daWarningTipService.sendWarningTipImMessageByUcUserId(ucUserId);
    }

    private void sendFollowingCreateEvent(CommonResponse<FollowUpPlanVO> planVO, FollowupPlanToBeConfirmedMqMsg message, Long flowId) {
        if (Arrays.asList(FollowUpConstant.PLAN_STATUS_ING, FollowUpConstant.PLAN_STATUS_END).contains(planVO.getData().getPlanStatus())) {
            WorkOrderEventRequest req = new WorkOrderEventRequest();
            req.setEventName(WorkOrderCenterEventTypeEnum.FOLLOWING_CREATE_EVENT.getValue());
            req.setRequest(message);
            workOrderEventService.sendEventHandle(req);
            log.info("患者填写结果为不好,发送工单事件,flowId:{}", flowId);
        }

    }

    @Override
    public void dealPrivateChatWorkOrderFlag(DealPrivateChatWorkOrderFlagMqMsg message) {
        String redisPrivateKey = RedisKeyGenerator.genDoctorAssistantWorkOrderPrivatechatFlagKey(message.getGroupId());
        String ucUserIdStr = redisTemplate.opsForValue().get(redisPrivateKey);
        if (StringUtils.isBlank(ucUserIdStr)) {
            log.info("不存在私聊标记，流程结束");
            return;
        }

        Long ucUserId = Long.valueOf(ucUserIdStr);
        if (Objects.equals(message.getUserType(), UserTypeEnum.DOCTOR_ASSISTANT.getValue())
                && Objects.equals(message.getUcUserId(), ucUserId)) {
            log.info("群消息为当前健管所发，流程结束");
            return;
        }

        QueryWorkOrderListReq req = new QueryWorkOrderListReq();
        req.setBusinessType(WorkOrderBusinessTypeEnum.WATI_REPLY_PATIENT.getCode());
        req.setStates(Stream.of(WorkOrderStateTypeEnum.TO_BE_ALLOCATE.getCode(), WorkOrderStateTypeEnum.PENDING.getCode(), WorkOrderStateTypeEnum.DOING.getCode()).collect(Collectors.toSet()));
        if (Objects.equals(message.getGroupType(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue())) {
            req.setAssistantPatientGroupId(message.getGroupId());
        } else if (Objects.equals(message.getGroupType(), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue())) {
            AllGroupMemberVO vo = imFeignPro.getAllGroupMembers(message.getGroupId());
            req.setUcDoctorId(vo.getUcDoctorId());
            req.setUcPatientId(vo.getUcPatientId());
        }

        List<WorkOrderInfoResp> workOrderInfoRespList = workOrderCenterFeignPlus.queryList(req);
        if (CollUtil.isEmpty(workOrderInfoRespList)) {
            log.info("不存在私聊工单，流程结束");
        }

        workOrderInfoRespList.forEach(workOrder -> {
            // 自动完成工单
//            AutoCompleteEventReq completeEventReq = new AutoCompleteEventReq();
//            completeEventReq.setTenantId(TenantIdEnum.STRONG_HEALTH.getCode());
//            completeEventReq.setRequestId(IdWorker.getId());
//            completeEventReq.setEventName(WorkOrderEventConst.AUTO_COMPLETE_EVENT);
//            completeEventReq.setWorkOrderId(workOrder.getId());
//            completeEventReq.setReason(WorkOrderConstant.AutoCompleteReason.PRIVATE_OTHER_FINISH);
//            log.info("调用中台接口自动完成私聊工单，入参为：{}", completeEventReq);
//            workOrderCenterFeignClient.sendEventHandle((JSONObject) JSONObject.toJSON(completeEventReq));

            HealthExtraInfo healthExtraInfo = JSON.parseObject(workOrder.getExtraInfo(), HealthExtraInfo.class);
            log.info("删除私聊工单标记，工单相关信息：{}", workOrder);
            workOrderService.deletePrivateChatWorkOrderFlag(healthExtraInfo.getUcDoctorId(), healthExtraInfo.getUcPatientId(), ucUserId);
        });
    }

    @Override
    public void satisfactionEvaluationCheck(SatisfactionEvaluationInvalidCheckMqMsg message) {
        Wrapper<DaSatisfactionEvaluation> queryWrapper = Wrappers.<DaSatisfactionEvaluation>lambdaQuery()
                .eq(DaSatisfactionEvaluation::getId, message.getDaSatisfactionEvaluationId());
        DaSatisfactionEvaluation entity = daSatisfactionEvaluationService.getOne(queryWrapper);
        if (entity != null && Objects.equals(entity.getEvaluateStatus(), SatisfactionEvaluationConstant.NOT_EVALUATION)) {
            entity.setEvaluateStatus(SatisfactionEvaluationConstant.INVALID_EVALUATION);
            daSatisfactionEvaluationService.updateById(entity);
            imServiceApi.satisfactionEvaluationInvalid(message.getMsgId());
        }
    }

    @Override
    public void privateChatDoctorWorkOrder(PrivateChatWorkOrderMqMsg message) {
        log.info("医生私聊工单开始message：{}", message);
        try {
            if (Objects.equals(message.getUserType(), UserTypeEnum.DOCTOR.getValue())) {
                log.info("医生端：医生私聊工单处理消息message:{}", message);
                dealDoctorMqMsg(message);
            } else if (Objects.equals(message.getUserType(), UserTypeEnum.DOCTOR_ASSISTANT.getValue())
                    || Objects.equals(message.getUserType(), UserTypeEnum.ASSISTANT.getValue())
                    || Objects.equals(message.getUserType(), UserTypeEnum.DOCTOR_HELPER.getValue())) {
                log.info("其他端医生私聊工单处理消息message:{}", message);
                dealDoctorChatMqMsg(message);
            }
            //完成待接诊工单
            completeWaitReceiveWorkInfo(message);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private void completeWaitReceiveWorkInfo(PrivateChatWorkOrderMqMsg message) {
        if (ObjectUtil.notEqual(message.getUserType(), UserTypeEnum.ASSISTANT.getValue())) {
            return;
        }
        log.info("invoke privateChatDoctorWorkOrder.completeWaitReceiveWorkInfo message:{}", JSONObject.toJSONString(message));
        BizCompleteWorkOrderMqMsg bizCompleteWorkOrderMqMsg = new BizCompleteWorkOrderMqMsg();
        bizCompleteWorkOrderMqMsg.setEventName(WorkOrderEventConstant.BIZ_COMPLETE_EVENT);
        bizCompleteWorkOrderMqMsg.setWorkOrderBusinessType(WorkOrderBusinessType.WAIT_RECEIVE.getCode());
        bizCompleteWorkOrderMqMsg.setWorkOrderType(WorkOrderType.BD_REPLY.getCode());
        bizCompleteWorkOrderMqMsg.setUcPatientId(message.getUcPatientId());
        bizCompleteWorkOrderMqMsg.setUcDoctorId(message.getUcDoctorId());
        bizCompleteWorkOrderMqMsg.setProcessTitle("BD沟通医生，工单完成");
        WorkOrderEventRequest<BizCompleteWorkOrderMqMsg> request = new WorkOrderEventRequest<BizCompleteWorkOrderMqMsg>();
        request.setRequest(bizCompleteWorkOrderMqMsg);
        request.setEventName(WorkOrderEventConstant.BIZ_COMPLETE_EVENT);
        workOrderEventService.sendEventHandle(request);
    }

    @Override
    public void privateChatDoctorWorkOrderDelay(PrivateChatWorkOrderMqMsg message) {
        log.info("医生私聊工单延时处理消息：{}", message);
        //判断工单是否存在
        QueryWorkOrderListReq queryListReq = new QueryWorkOrderListReq();
        queryListReq.setUcDoctorId(message.getUcDoctorId());
        queryListReq.setBusinessType(WorkOrderBusinessType.DOCTOR_PRIVATE_CHAT.getCode());
        queryListReq.setCreatedOnFrom(LocalDateTimeUtil.beginOfDay(LocalDateTime.now()));
        queryListReq.setType(WorkOrderType.DA_FOLLOW.getCode());
        queryListReq.setTenantId(DockingConstant.TENANT_ID);
        queryListReq.setLimit(1);
        log.info("privateChatDoctorWorkOrderDelay[]医生私聊工单查询是否存在query：{}", queryListReq);
        cn.strong.common.base.Result<List<WorkOrderInfoResp>> result = workOrderCenterFeignClient.queryList(queryListReq);
        if (result != null && Objects.equals(result.getCode(), 200) && CollectionUtils.isNotEmpty(result.getData())) {
            log.info("privateChatDoctorWorkOrderDelay[]医生私聊工单已存在，不再生成，message：{} result:{}", message, result.getData());
            return;
        }

        String redisKey = RedisKeyGenerator.genPrivateChatDoctorSendMsgKey(message.getAssistantPatientGroupId());
        try {
            String privateChatMsgTimeStr = message.getPrivateChatMsgTimeValue();
            String redisValue = redisTemplate.opsForValue().get(redisKey);
            log.info("医生私聊工单延时判断是否发放redisValue：{} privateChatMsgTimeStr：{}", redisValue, privateChatMsgTimeStr);
            if (redisValue != null && Objects.equals(privateChatMsgTimeStr, redisValueDeal(redisValue))) {

                if (bdOrDaIsNotSendMsgForDoctorWork(message.getAssistantPatientGroupId())) {
                    log.info("医生私聊工单延时bd等未回复：{}", message);
                    WorkOrderEventRequest req = new WorkOrderEventRequest();
                    req.setEventName(WorkOrderEventConstant.DOCTOR_NO_REPLY_EVENT);
                    req.setRequest(message);
                    if (!haveDoctorMsgNoRecall(message)) {
                        log.info("医生期间聊天记录都被撤回了 不生成私聊工单 message:{}", message);
                        return;
                    }
                    log.info("医生私聊工单延时发送消息req：{}", req);
                    workOrderEventService.sendEventHandle(req);
                    // 处方待购智能体1.1优化去掉该系统消息
//                    sendDoctorSystemMsgToPrivateChatGroup(message.getAssistantPatientGroupId());
                }

            }
            //完成待接诊工单
            completeWaitReceiveWorkInfo(message);
        } catch (Exception e) {
            log.error("医生私聊工单延时处理消息失败：{} message:{}", e, message);
        } finally {
            //清除缓存
            redisTemplate.delete(redisKey);
        }
    }

    @Override
    public void newFollowingCreateEvent(FollowupPlanToBeConfirmedMqMsg message) {
        log.info("生成新疗效跟踪工单处理消息：{}", message);
        //增加redis 锁
        String redisKey = RedisKeyGenerator.getEffectTrackingOrderGenerationLockKey(message.getBadFollowUpPlanCardId());
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "newFollowingCreateEvent", 5, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.error("生成新疗效跟踪工单处理消息-卡片Id", message.getBadFollowUpPlanCardId());
            return;
        }
        try {
            //同一天 同一用药计划只能一条工单
            List<WorkOrderInfoRespDto> workOrderInfoRespDtos = queryCurrentDayExistOrder(message);
            if (CollectionUtil.isNotEmpty(workOrderInfoRespDtos)) {
                log.error("生成新疗效跟踪工单处理消息-今天已生成疗效跟踪工单：{}", JSON.toJSONString(workOrderInfoRespDtos.stream().map(WorkOrderInfoRespDto::getId).collect(Collectors.toList())));
                return;
            }
            //存在同一医患未完成/失效的工单的反馈工单，疗效跟踪不生成
            List<WorkOrderInfoRespDto> workOrderInfoRespList = queryfeedbackOrder(message);
            if (CollectionUtil.isNotEmpty(workOrderInfoRespList)) {
                log.error("生成新疗效跟踪工单处理消息-已存在未完成的疗效反馈工单：{}", JSON.toJSONString(workOrderInfoRespList.stream().map(WorkOrderInfoRespDto::getId).collect(Collectors.toList())));
                return;
            }
            //患者选择不好时，直接发送新疗效跟踪工单
            WorkOrderEventRequest req = new WorkOrderEventRequest();
            req.setEventName(WorkOrderEventConstant.EFFECTIVENESS_TRACK_CREATE_EVENT);
            req.setRequest(message);
            String workOrderId = workOrderEventService.sendEventHandle(req);

            //follow_up_plan_card 这个表的relation_business_id填充
            updateRelationBusinessId(message, workOrderId);
        } catch (Exception e) {
            log.info("生成新疗效跟踪工单处理消息失败：{}", JSON.toJSONString(e));
        } finally {
            //清除缓存
            redisTemplate.delete(redisKey);
        }

    }

    private List<WorkOrderInfoRespDto> queryfeedbackOrder(FollowupPlanToBeConfirmedMqMsg message) {
        WorkOrderInfoQueryReq workOrderInfoQueryReq = new WorkOrderInfoQueryReq();
        workOrderInfoQueryReq.setBusinessType(WorkOrderBusinessType.FOLLOWING_FEEDBACK.getCode());
        workOrderInfoQueryReq.setType(WorkOrderType.DA_FOLLOW.getCode());
        workOrderInfoQueryReq.setUcDoctorId(message.getUcDoctorId());
        workOrderInfoQueryReq.setUcPatientId(message.getUcPatientId());
        workOrderInfoQueryReq.setStateList(Arrays.asList(WorkOrderState.TO_BE_ALLOCATE.getCode(), WorkOrderState.PENDING.getCode(), WorkOrderState.DOING.getCode()));
        workOrderInfoQueryReq.setSerialNumbers(new HashSet<>(Collections.singletonList(message.getSerialNumber())));
        List<WorkOrderInfoRespDto> workOrderInfoRespDtos = workOrderCenterFeignPlus.queryWorkOrder(workOrderInfoQueryReq);
        return workOrderInfoRespDtos;
    }

    private List<WorkOrderInfoRespDto> queryCurrentDayExistOrder(FollowupPlanToBeConfirmedMqMsg message) {
        WorkOrderInfoQueryReq workOrderInfoQueryReq = new WorkOrderInfoQueryReq();
        workOrderInfoQueryReq.setBusinessType(WorkOrderBusinessType.EFFECTIVENESS_TRACK.getCode());
        workOrderInfoQueryReq.setType(WorkOrderType.DA_FOLLOW.getCode());
        workOrderInfoQueryReq.setPatientMedicationScheduleIds(Collections.singleton(String.valueOf(message.getMedicationScheduleId())));
        workOrderInfoQueryReq.setStateList(Arrays.asList(WorkOrderState.TO_BE_ALLOCATE.getCode(), WorkOrderState.PENDING.getCode(), WorkOrderState.DOING.getCode()));
        LocalDateTime localDateTime = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        Date startDate = Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
        LocalDateTime localDate = localDateTime.plusDays(com.drstrong.health.assistant.constants.WorkOrderConstant.ONE_INTEGER);
        Date endDate = Date.from(localDate.atZone(ZoneId.systemDefault()).toInstant());
        workOrderInfoQueryReq.setCreateTimeStart(startDate);
        workOrderInfoQueryReq.setCreateTimeEnd(endDate);
        workOrderInfoQueryReq.setUcDoctorId(message.getUcDoctorId());
        workOrderInfoQueryReq.setUcPatientId(message.getUcPatientId());
        List<WorkOrderInfoRespDto> workOrderInfoRespDtos = workOrderCenterFeignPlus.queryWorkOrder(workOrderInfoQueryReq);
        return workOrderInfoRespDtos;
    }

    private void updateRelationBusinessId(FollowupPlanToBeConfirmedMqMsg message, String workOrderId) {
        log.info("更新新疗效跟踪工单信息message：{} workOrderId：{}", message, workOrderId);
        if (Objects.isNull(message.getBadFollowUpPlanCardId()) || Strings.isBlank(workOrderId)) {
            return;
        }
        FollowUpPlanCardUpdateVO followUpPlanCardUpdateVO = new FollowUpPlanCardUpdateVO();
        followUpPlanCardUpdateVO.setCardId(message.getBadFollowUpPlanCardId());
        followUpPlanCardUpdateVO.setRelationBusinessId(Long.valueOf(workOrderId));
        followFeignClient.updateFollowupPlanCard(followUpPlanCardUpdateVO);
    }

    private void updateRelationBusinessId(FollowingFeedbackCreateMqMsg message, String workOrderId) {
        log.info("更新新疗效跟踪工单信息message：{} workOrderId：{}", message, workOrderId);
        if (Objects.isNull(message.getBadFollowUpPlanCardId()) || Strings.isBlank(workOrderId)) {
            return;
        }
        FollowUpPlanCardUpdateVO followUpPlanCardUpdateVO = new FollowUpPlanCardUpdateVO();
        followUpPlanCardUpdateVO.setCardId(message.getBadFollowUpPlanCardId());
        followUpPlanCardUpdateVO.setRelationBusinessId(Long.valueOf(workOrderId));
        followFeignClient.updateFollowupPlanCard(followUpPlanCardUpdateVO);
    }

    @Override
    public void followupRemindSubTask(FollowUpReminderSubTaskMqMsg message) {
        log.info("复诊提醒-发送日志接口入参：{}", message);
        try {
            //查询代办信息
            AdSubTaskRecord adSubTaskRecord = adSubTaskRecordService.getById(message.getTaskId());
            if (Objects.isNull(adSubTaskRecord)) {
                log.warn("复诊提醒-查询代办信息为空：{}", message);
                return;
            }

            WorkOrderBuildContentDTO buildContentDTO = buildBdOrDaContent(adSubTaskRecord, message);
            if (Objects.isNull(buildContentDTO) || StringUtils.isBlank(buildContentDTO.getProcessTitle())) {
                log.warn("复诊提醒-构造工单文案为空：{}", message);
                return;
            }
            //发送日志记录
            WorkOrderProcessCreateEventReq req = new WorkOrderProcessCreateEventReq();
            req.setEventName(WorkOrderEventType.WORK_ORDER_PROCESS_CREATE_EVENT.getName());
            req.setRequestId(IdWorker.getId());
            req.setWorkOrderId(adSubTaskRecord.getWorkOrderId());
            req.setProcessTitle(buildContentDTO.getProcessTitle());
            if (Objects.nonNull(buildContentDTO.getWorkOrderConstant())) {
                WorkOrderContent content = new WorkOrderContent();
                BeanUtils.copyProperties(buildContentDTO.getWorkOrderConstant(), content);
                req.setContent(content);
            }
            log.info("复诊提醒-调用中台接口发送日志记录，入参为：{}", JSONObject.toJSON(req));
            workOrderCenterFeignClient.sendEventHandle((JSONObject) JSONObject.toJSON(req));
        } catch (Exception e) {
            log.error("复诊提醒-发送日志操作失败:{}", JSON.toJSONString(e));
        }
    }

    @Override
    public List<BizInvalidResp> commonInvalidWorkOrderV2(BizInvalidCommonMqMsg message) {
        // 参数校验 工单ID没传时，工单类型必传 否则可能查询到很多数据
        if (CollectionUtil.isEmpty(message.getWorkOrderIds()) && CollectionUtil.isEmpty(message.getWorkOrderBusinessTypes())
                && message.getWorkOrderBusinessType() == null) {
            log.info("commonInvalidWorkOrder 工单失效事件V2 工单类型为空, 直接结束, message={}", message);
            return Lists.newArrayList();
        }

        // 查询需要处理的工单ID
        QueryWorkOrderListReq queryReq = buildInvalidQueryReq(message);
        if (WorkOrderBusinessTypeEnum.TO_BE_PAY.getCode().equals(message.getWorkOrderBusinessType())) {
            // 特殊处理  BD工单一起失效
            queryReq.setType(null);
        }
        List<WorkOrderInfoResp> workOrderInfoRespList = workOrderCenterFeignPlus.queryWorkOrderList(queryReq);
        if (CollectionUtil.isEmpty(workOrderInfoRespList)) {
            log.info("commonInvalidWorkOrder 工单失效事件V2 未查询到需要处理的工单, 直接结束, message={}", message);
            return Lists.newArrayList();
        }

        // 处理处方待购工单筛选
        if (message.getRecomId() != null && WorkOrderBusinessTypeEnum.TO_BE_PAY.getCode().equals(message.getWorkOrderBusinessType())) {
            workOrderInfoRespList = workOrderInfoRespList.stream().filter(workOrderInfo -> {
                HealthExtraInfo info = JSON.parseObject(workOrderInfo.getExtraInfo(), HealthExtraInfo.class);
                return message.getRecomId().equals(info.getPrescriptionId());
            }).collect(Collectors.toList());
        }

        // 处理待接诊工单
        if (message.getCureConsultId() != null && WorkOrderBusinessTypeEnum.WAIT_RECEIVE.getCode().equals(message.getWorkOrderBusinessType())) {
            workOrderInfoRespList = workOrderInfoRespList.stream().filter(workOrderInfo -> {
                HealthExtraInfo info = JSON.parseObject(workOrderInfo.getExtraInfo(), HealthExtraInfo.class);
                return message.getCureConsultId().equals(info.getConsultId());
            }).collect(Collectors.toList());
        }
        if (CollectionUtils.isEmpty(workOrderInfoRespList)) {
            log.info("commonInvalidWorkOrder 工单失效事件V2 待失效的列表为空, 直接结束, message={}", message);
            return Lists.newArrayList();
        }
        // 批量失效 根据工单信息
        return this.batchInvalidByWorkOrderInfos(workOrderInfoRespList, message.getWorkOrderInvalidReason());
    }

    public List<BizInvalidResp> batchInvalidByWorkOrderInfos(List<WorkOrderInfoResp> workOrderInfoRespList, String invalidReason) {
        BizInvalidReq invalidReq = new BizInvalidReq();
        invalidReq.setRequestId(IdWorker.getId());
        invalidReq.setEventName(WorkOrderEventConst.BIZ_INVALID_EVENT_V2);
        invalidReq.setEventType(WorkOrderEventType.BIZ_INVALID_EVENT_V2.getCode());
        invalidReq.setSecondState(SecondStateEnum.CONDITION_INVALID.getCode());
        invalidReq.setInvalidList(buildInvalidDTOS(workOrderInfoRespList));
        invalidReq.setContent(buildInvalidContent(invalidReason));
        List<BizInvalidResp> bizInvalidResps = workOrderCenterFeignPlus.invalidWorkOrderEvent(invalidReq);
        // 如果是BD工单，则失效工单后，需要同步更新对应的待办状态
        this.handleInvalidTask(workOrderInfoRespList);
        return bizInvalidResps;
    }

    @Override
    public List<BizInvalidResp> handlePatientOrDoctorNoResponseWorkOrder(String noResponseWorkOrderTypes, Integer accountTypeNoResponse) {
        // 开始查询患者/医生未回复的工单: 工单类型list + 处理过 + 最大处理限制1000条 + 工单生成时间为15天内
        List<WorkOrderInfoResp> workOrderInfoRespList = getToHandleNoResponseWorkOrderInfoRespList(noResponseWorkOrderTypes);
        if (CollectionUtil.isEmpty(workOrderInfoRespList)) {
            log.info("定时任务处理工单失效事件 未查询到患者或者医生未回复对应工单类型的工单, 直接结束 accountTypeNoResponse={}", accountTypeNoResponse);
            return Lists.newArrayList();
        }
        log.info("定时任务处理工单失效事件 查询到患者或者医生未回复对应工单类型的工单, 开始处理, accountTypeNoResponse={},workOrderInfoRespList.size={}, workOrderInfoRespIds={}"
                , accountTypeNoResponse, workOrderInfoRespList.size(), workOrderInfoRespList.stream().map(WorkOrderInfoResp::getId).collect(Collectors.toList()));

        // 定义一个医患ID为key, 工单List为value的map
        Map<String, List<WorkOrderInfoResp>> map = new HashMap<>();
        // 开始处理 同一个医患作为一组一起查询回复处理
        for (WorkOrderInfoResp workOrderInfoResp : workOrderInfoRespList) {
            HealthExtraInfo info = JSON.parseObject(workOrderInfoResp.getExtraInfo(), HealthExtraInfo.class);
            groupingByDoctorIdAndPatientId(info.getUcDoctorId(), info.getUcPatientId(), map, workOrderInfoResp);
        }

        log.info("定时任务处理工单失效事件 查询到患者或者医生未回复对应工单类型的工单, 开始处理, accountTypeNoResponse={},map.size={}, map.keySet={}"
                , accountTypeNoResponse, map.size(), CollectionUtil.isNotEmpty(map) ? map.keySet() : "[]");
        // 处理查询是否患者or医生未回复
        List<WorkOrderInfoResp> needInvalidWorkOrderInfos = filterNoResponse(map, accountTypeNoResponse, null, new ArrayList<>());
        log.info("filterNoResponse, accountTypeNoResponse={},needInvalidWorkOrderInfos.size={}, needInvalidWorkOrderInfos={}", accountTypeNoResponse, needInvalidWorkOrderInfos.size(), needInvalidWorkOrderInfos);

        if (CollectionUtil.isEmpty(needInvalidWorkOrderInfos)) {
            log.info("定时任务处理工单失效事件 未查询到符合要求的未回复数据, 直接结束 accountTypeNoResponse={}", accountTypeNoResponse);
            return Lists.newArrayList();
        }
        log.info("filterNoResponse, accountTypeNoResponse={},needInvalidWorkOrderInfos.size={}, needInvalidWorkOrderInfosIds={}",
                accountTypeNoResponse, needInvalidWorkOrderInfos.size(), needInvalidWorkOrderInfos.stream().map(WorkOrderInfoResp::getId).collect(Collectors.toSet()));

        // 批量失效 根据工单信息
        String invalidReason = AccountTypeEnum.isPatient(accountTypeNoResponse)
                ? WorkOrderConstant.WorkOrderInvalidReason.PATIENT_NO_RESPONSE : WorkOrderConstant.WorkOrderInvalidReason.DOCTOR_NO_RESPONSE;
        return this.batchInvalidByWorkOrderInfos(needInvalidWorkOrderInfos, invalidReason);
    }

    /**
     * 过滤出指定时间内未回复的数据
     *
     * @param dashedMap
     * @param noResponseAccountType
     * @return
     */
    private List<WorkOrderInfoResp> filterNoResponse(Map<String, List<WorkOrderInfoResp>> dashedMap, Integer noResponseAccountType, Map<String, WorkOrderGroupInfoDTO> groupMap, List<String> ucDoctorUcPatienOrderIdtList) {

        // 构建查询的参数
        List<FilterNoResponseEntity> request = buildFilterNoResponseRequest(dashedMap, noResponseAccountType, groupMap);
        log.info("定时任务处理工单失效事件 构建查询的参数, noResponseAccountType={},request={}", noResponseAccountType, request);

        if (CollectionUtil.isEmpty(request)) {
            log.error("异常数据：FilterNoResponseEntity request is empty ");
            return Lists.newArrayList();
        }
        List<FilterNoResponseEntity> filterNoResponseEntities = imRemotePlus.filterNoResponseAndGetEffectiveChatRecords(request);
        log.info("impRemotePlus.filterNoResponseAndGetEffectiveChatRecords filterNoResponseEntities.size={}, result={}", filterNoResponseEntities.size(), filterNoResponseEntities);

        // 查询通话记录 加入到list中
        Map<Long, List<CdrVO>> tcccRecordMap = getTcccRecordMap(noResponseAccountType, request);
        log.info("tcccRecordApi.batchGetLatestCallerCdr tcccRecordMap.size={}, tcccRecordMap.keySet={}",
                CollectionUtil.isNotEmpty(tcccRecordMap) ? tcccRecordMap.size() : 0, CollectionUtil.isNotEmpty(tcccRecordMap) ? tcccRecordMap.keySet() : "[]");

        // 处理结果
        return filterFinalInvalidWorkOrderInfos(dashedMap, noResponseAccountType, filterNoResponseEntities, tcccRecordMap, groupMap, ucDoctorUcPatienOrderIdtList);
    }

    private Map<Long, List<CdrVO>> getTcccRecordMap(Integer noResponseAccountType, List<FilterNoResponseEntity> request) {
        LatestCallersRequest latestCallersRequest = new LatestCallersRequest();
        Set<Long> ucUserIds;
        if (AccountTypeEnum.isPatient(noResponseAccountType)) {
            ucUserIds = request.stream().map(FilterNoResponseEntity::getUcPatientId).collect(Collectors.toSet());
        } else {
            ucUserIds = request.stream().map(FilterNoResponseEntity::getUcDoctorId).collect(Collectors.toSet());
        }
        // 获取 request 中 baseTime 最小的值
        long baseTime = request.stream().map(FilterNoResponseEntity::getBaseTime).min(Long::compare).orElse(System.currentTimeMillis());
        latestCallersRequest.setUcUserIds(ucUserIds).setAccountType(noResponseAccountType).setBaseTime(baseTime);
        return tcccRecordApi.batchGetLatestCallerCdr(latestCallersRequest);
    }

    private List<FilterNoResponseEntity> buildFilterNoResponseRequest(Map<String, List<WorkOrderInfoResp>> dashedMap, Integer noResponseAccountType, Map<String, WorkOrderGroupInfoDTO> groupMap) {
        List<FilterNoResponseEntity> request = new ArrayList<>();
        for (String dashedKey : dashedMap.keySet()) {
            FilterNoResponseEntity filterNoResponseEntity = new FilterNoResponseEntity();
            filterNoResponseEntity.setFormatDashedKey(dashedKey);
            filterNoResponseEntity.setNoResponseAccountType(noResponseAccountType);
            Set<String> groupIdSet = new HashSet<>();
            List<WorkOrderInfoResp> workOrderInfoResps = dashedMap.get(dashedKey);
            long baseTime = System.currentTimeMillis();
            for (WorkOrderInfoResp workOrderInfoResp : workOrderInfoResps) {
                HealthExtraInfo info = JSON.parseObject(workOrderInfoResp.getExtraInfo(), HealthExtraInfo.class);
                long firstDealTimestamp = info.getFirstDealTime().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
                if (firstDealTimestamp < baseTime) {
                    baseTime = firstDealTimestamp;
                }
                if (Objects.nonNull(groupMap)) {
                    getGoupId(groupMap, dashedKey, groupIdSet);
                } else {
                    addAllGroupInfo(groupIdSet, info);
                }
                if (StrUtil.isEmpty(info.getGuideConsultGroupId()) && StrUtil.isEmpty(info.getDoctorPatientGroupId())
                        && StrUtil.isEmpty(info.getAssistantPatientGroupId()) && StrUtil.isEmpty(info.getAssistantDoctorGroupId())) {
                    log.error("异常数据：工单中未查询到对应群聊信息, workOrderId={}", workOrderInfoResp.getId());
                }
            }

            if (CollectionUtil.isEmpty(groupIdSet)) {
                log.error("异常数据：工单中未查询到对应群聊信息, 跳过不查询 dashedKey={}", dashedKey);
                continue;
            }
            filterNoResponseEntity.setGroupIds(groupIdSet);
            // 取最小的处理时间  当最小时间很小时  处理成 15天前
            long minBaseTime = System.currentTimeMillis() - COMMON_HANDLE_BEFORE_DAYS * 24 * 60 * 60 * 1000;
            if (baseTime < minBaseTime) {
                baseTime = minBaseTime;
            }
            filterNoResponseEntity.setBaseTime(baseTime);
            request.add(filterNoResponseEntity);
        }
        return request;
    }

    private void getGoupId(Map<String, WorkOrderGroupInfoDTO> groupMap, String dashedKey, Set<String> groupIdSet) {
        WorkOrderGroupInfoDTO workOrderGroupInfoDTO = groupMap.get(dashedKey);
        if (Objects.nonNull(workOrderGroupInfoDTO)) {
            groupIdSet.add(workOrderGroupInfoDTO.getGroupId());
            groupIdSet.add(workOrderGroupInfoDTO.getAssistantPatientGroupId());
        }
        groupIdSet.remove(null);
        groupIdSet.remove(StrUtil.EMPTY);
    }

    private List<WorkOrderInfoResp> filterFinalInvalidWorkOrderInfos(Map<String, List<WorkOrderInfoResp>> dashedMap, Integer noResponseAccountType,
                                                                     List<FilterNoResponseEntity> list, Map<Long, List<CdrVO>> tcccRecordMap, Map<String, WorkOrderGroupInfoDTO> groupMap,
                                                                     List<String> ucDoctorUcPatienOrderIdtList) {
        List<WorkOrderInfoResp> needInvalidWorkOrderInfos = new ArrayList<>();
        for (FilterNoResponseEntity filterNoResponse : list) {

            boolean patientFlag = AccountTypeEnum.isPatient(noResponseAccountType);
            Long ucUserId = Long.valueOf(filterNoResponse.getDashedKey().split(StrUtil.DASHED)[patientFlag ? 1 : 0]);
            List<CdrVO> cdrVOS = CollectionUtil.isEmpty(tcccRecordMap) ? Lists.newArrayList() : tcccRecordMap.get(ucUserId);

            List<WorkOrderInfoResp> workOrderInfoRespList = dashedMap.get(filterNoResponse.getDashedKey());
            List<EffectiveSimpleChatRecord> effectiveChatRecordList = filterNoResponse.getEffectiveChatRecordList();
            // log.info("开始处理filterFinalInvalidWorkOrderInfos workOrderInfoRespList={}， effectiveChatRecordList={}", workOrderInfoRespList, effectiveChatRecordList);
            for (WorkOrderInfoResp workOrderInfoResp : workOrderInfoRespList) {
                HealthExtraInfo info = JSON.parseObject(workOrderInfoResp.getExtraInfo(), HealthExtraInfo.class);
                Set<String> groupIdSet = new HashSet<>();
                if (Objects.nonNull(groupMap)) {
                    getGoupId(groupMap, filterNoResponse.getDashedKey(), groupIdSet);
                } else {
                    addAllGroupInfo(groupIdSet, info);
                }
                log.info("开始处理workOrderInfoResp.id={}, groupIdSet={}, info={}", workOrderInfoResp.getId(), groupIdSet, info);
                if (CollectionUtil.isEmpty(groupIdSet)) {
                    // 没有群组的不处理
                    log.info("没有群组的不处理 workOrderInfoResp.id={}", workOrderInfoResp.getId());
                    continue;
                }
                long firstDealTimestamp = info.getFirstDealTime().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
                List<EffectiveSimpleChatRecord> workOrderChatRecords = new ArrayList<>();
                if (CollectionUtil.isNotEmpty(effectiveChatRecordList)) {
                    workOrderChatRecords = effectiveChatRecordList.stream().filter(i -> i.getTimestamp() > firstDealTimestamp).collect(Collectors.toList());
                }

                // 拼接上虚拟电话一起计算  首先过滤出有效的虚拟电话匹配值
                buildTcccMessageToEffectiveSimpleChatRecord(cdrVOS, firstDealTimestamp, patientFlag, workOrderChatRecords);

                // 计算得到该工单的匹配结果
                log.info("getMatchResultByChatRecords begin, workOrderInfoResp.id={}, workOrderChatRecords={}, noResponseAccountType={}, groupIdSet={}",
                        workOrderInfoResp.getId(), workOrderChatRecords, noResponseAccountType, groupIdSet);
                boolean noResponse = getMatchResultByChatRecords(workOrderChatRecords, noResponseAccountType, groupIdSet);
                log.info("getMatchResultByChatRecords end, workOrderInfoResp.id={}, workOrderChatRecords={}, noResponseAccountType={}, groupIdSet={}, noResponse={}",
                        workOrderInfoResp.getId(), workOrderChatRecords, noResponseAccountType, groupIdSet, noResponse);
                if (noResponse) {
                    // 如果未回复  则失效该工单
                    needInvalidWorkOrderInfos.add(workOrderInfoResp);
                    ucDoctorUcPatienOrderIdtList.add(filterNoResponse.getDashedKey() + StrUtil.DASHED + workOrderInfoResp.getId());
                }
            }
        }
        return needInvalidWorkOrderInfos;
    }

    /**
     * 将虚拟电话的记录 构造成对应的数据结构 方便统一计算匹配结果
     *
     * @param cdrVOS
     * @param firstDealTimestamp
     * @param patientFlag
     * @param workOrderChatRecords
     */
    private void buildTcccMessageToEffectiveSimpleChatRecord(List<CdrVO> cdrVOS, long firstDealTimestamp, boolean patientFlag, List<EffectiveSimpleChatRecord> workOrderChatRecords) {
        if (CollectionUtil.isNotEmpty(cdrVOS)) {
            List<CdrVO> effectiveCdrVOS = cdrVOS.stream().filter(i -> StrUtil.isNotEmpty(i.getEndStatus())
                    && i.getStartTime().getTime() > firstDealTimestamp).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(effectiveCdrVOS)) {
                for (CdrVO effectiveCdrVO : effectiveCdrVOS) {
                    EffectiveSimpleChatRecord simpleChatRecord = new EffectiveSimpleChatRecord();
                    simpleChatRecord.setCommunicationType(1).setMsgId(effectiveCdrVO.getCdrId())
                            .setTimestamp(effectiveCdrVO.getStartTime().getTime()).setFrom("");
                    // 只有正常结束 这种情况算是回复了  即 等价于 医生/患者回复消息
                    if (effectiveCdrVO.getEndStatus().equals(CdrEndStatusEnum.OK.getCode())) {
                        simpleChatRecord.setFrom(patientFlag ? "p" : "1");
                    }
                    workOrderChatRecords.add(simpleChatRecord);
                }
            }
        }
    }

    private void addAllGroupInfo(Set<String> groupIdSet, HealthExtraInfo info) {
        // 添加医生导诊群
        groupIdSet.add(info.getGuideConsultGroupId());
        // 添加医生患者三方群
        groupIdSet.add(info.getDoctorPatientGroupId());
        // 添加患者私聊群
        groupIdSet.add(info.getAssistantPatientGroupId());
        // 添加医生私聊群
        groupIdSet.add(info.getAssistantDoctorGroupId());
        groupIdSet.remove(null);
        groupIdSet.remove(StrUtil.EMPTY);
    }

    private boolean getMatchResultByChatRecords(List<EffectiveSimpleChatRecord> workOrderChatRecords, Integer noResponseAccountType, Set<String> groupIdSet) {
        // 没有任何聊天  不算未回复
        if (CollectionUtil.isEmpty(workOrderChatRecords)) {
            return false;
        }
        // 过滤出对应groupId的数据 或者虚拟电话记录数据
        workOrderChatRecords = workOrderChatRecords.stream().filter(i -> i.getCommunicationType() == 1
                || (i.getCommunicationType() == 0 && groupIdSet.contains(i.getGroupId()))).collect(Collectors.toList());

        // 按时间戳倒序
        workOrderChatRecords.sort(Comparator.comparing(EffectiveSimpleChatRecord::getTimestamp).reversed());

        // 如果最后一条消息是患者或者医生发的  不算未回复
        if (workOrderChatRecords.get(0).getFrom().startsWith("p") && AccountTypeEnum.isPatient(noResponseAccountType)) {
            return false;
        }
        if (startsWithNumber(workOrderChatRecords.get(0).getFrom()) && AccountTypeEnum.isDoctor(noResponseAccountType)) {
            return false;
        }

        // 如果不是医患发的 是其他人发的  则计算时间差是否超过48小时
        long lastMessageTimestamp = workOrderChatRecords.get(0).getTimestamp();

        // 计算时间差  如果时间差超过48小时  则算未回复
        long timeDiff = System.currentTimeMillis() - lastMessageTimestamp;
        return timeDiff > noResponseSeconds * 1000;
    }

    public static boolean startsWithNumber(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        // 检查第一个字符是否为数字
        char firstChar = str.charAt(0);
        return Character.isDigit(firstChar);
    }

    @Override
    public String startInvalidWorkOrdersNoResponse(String param) {
        log.info("startInvalidWorkOrdersNoResponse 定时任务处理工单失效事件（未回复） 开始");
        // 加锁
        String redisKey = RedisKeyGenerator.WORK_ORDER_INVALID_TASK_NO_RESPONSE;
        // 不存在时赋值 value 并设置过期时间  如果成功，则继续  如果不成功，说明有正在执行的操作  这里需要考虑到等待的时候
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "FINISH", 600, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            return "当前还有失效未回复工单任务没处理完, 请稍后再试";
        }
        try {
            /**
             * 患者48H未回复工单类型：导诊咨询(10) 填写诊断及复诊日期(26) 复诊日期不同意(24) 复诊日期-未确认(25) 签收(14) 疗效跟踪(32)  续方(13) 复诊核销(27) 疗效判定 新(30) 复诊跟踪(22) 患者私聊(1 暂时不处理)
             * 医生48H未回复工单类型：医生私聊(28 暂时不处理)  BD协助(29)
             * doctorNoResponseWorkOrderTypes: 28,29
             * patientNoResponseWorkOrderTypes: 10,26,24,25,14,32,13,27,19,22,1
             */
            // 处理患者48H未回复
            List<BizInvalidResp> patientInvalidSuccessInfo = this.handlePatientOrDoctorNoResponseWorkOrder(patientNoResponseWorkOrderTypes, AccountTypeEnum.PATIENT.getValue());

            //处理复诊提醒患者48H未回复
            handlePatientNoResponseFollowRemindWorkOrder(String.valueOf(WorkOrderBusinessTypeEnum.FOLLOWUP_REMINDER.getCode()), AccountTypeEnum.PATIENT.getValue());

            // 处理医生48H未回复
            List<BizInvalidResp> doctorInvalidSuccessInfo = this.handlePatientOrDoctorNoResponseWorkOrder(doctorNoResponseWorkOrderTypes, AccountTypeEnum.DOCTOR.getValue());

            String result = "startInvalidWorkOrders 定时任务处理工单失效事件 结束 成功失效患者未回复工单数=" + patientInvalidSuccessInfo.size() + ", 成功失效医生未回复工单数=" + doctorInvalidSuccessInfo.size();
            log.info(result);
            return result;
        } finally {
            if (Boolean.TRUE.equals(redisTemplate.hasKey(redisKey))) {
                redisTemplate.delete(redisKey);
            }
        }

    }

    public void handlePatientNoResponseFollowRemindWorkOrder(String noResponseWorkOrderTypes, Integer accountTypeNoResponse) {
        // 开始查询患者/医生未回复的工单: 工单类型list + 处理过 + 最大处理限制1000条 + 工单生成时间为15天内
        List<WorkOrderInfoResp> workOrderInfoRespList = getToHandleNoResponseWorkOrderInfoRespList(noResponseWorkOrderTypes);
        log.info("定时任务处理复诊提醒工单失效,查询到患者未回复对应工单类型的工单, 开始处理, accountTypeNoResponse={},workOrderInfoRespList.size={}, workOrderInfoRespIds={}"
                , accountTypeNoResponse, workOrderInfoRespList.size(), workOrderInfoRespList.stream().map(WorkOrderInfoResp::getId).collect(Collectors.toList()));
        if (CollectionUtil.isEmpty(workOrderInfoRespList)) {
            log.info("定时任务处理复诊提醒工单失效, 未查询到患者未回复对应工单类型的工单, 直接结束 accountTypeNoResponse={}", accountTypeNoResponse);
            return;
        }
        //获取医患信息
        List<AdSubTaskRecord> adSubTaskRecordList = getSubTaskRecord(workOrderInfoRespList);
        if (CollectionUtils.isEmpty(adSubTaskRecordList)) {
            return;
        }
        log.info("定时任务处理复诊提醒工单失效，查询子工单信息-adSubTaskRecordList-size:{},adSubTaskRecordList-ID集合：{}", adSubTaskRecordList.size(), JSON.toJSONString(adSubTaskRecordList.stream().map(AdSubTaskRecord::getId).collect(Collectors.toSet())));
        //查询群入参
        List<BatchQueryGroupDTO> ucUserIds = new ArrayList<>();
        //获取key ucDoctorId-ucPatientId  value  工单集合
        Map<String, List<WorkOrderInfoResp>> map = getDoctorPatientOrderMap(workOrderInfoRespList, adSubTaskRecordList, ucUserIds);
        log.info("定时任务处理工单失效事件,查询到患者或者医生对应工单类型的工单,  map.size={}, map={}", map.size(), JSON.toJSONString(map));
        //获取群聊ID
        Map<String, WorkOrderGroupInfoDTO> groupMap = new HashedMap();
        getGroupMap(ucUserIds, groupMap);
        log.info("定时任务处理工单失效事件,查询groupMap,  groupMap={}", JSON.toJSONString(groupMap));
        //doctor-paitent-工单ID拼接的key集合
        List<String> ucDoctorUcPatienOrderIdtList = new ArrayList<>();
        // 处理查询是否患者or医生未回复
        filterNoResponse(map, accountTypeNoResponse, groupMap, ucDoctorUcPatienOrderIdtList);
        log.info("定时任务处理工单失效事件,查询ucDoctorUcPatientList,  ucDoctorUcPatientList={}", JSON.toJSONString(ucDoctorUcPatienOrderIdtList));
        //处理子待办失效，判断是否终态，触发工单自动完成/自动失效
        dealSubTaskAndOrderEvent(adSubTaskRecordList, ucDoctorUcPatienOrderIdtList);
    }

    private List<AdSubTaskRecord> getSubTaskRecord(List<WorkOrderInfoResp> workOrderInfoRespList) {
        Set<Long> orderIdSet = workOrderInfoRespList.stream().map(WorkOrderInfoResp::getId).collect(Collectors.toSet());
        LambdaQueryWrapper<AdSubTaskRecord> adSubTaskRecordLambdaQueryWrapper = new LambdaQueryWrapper<>();
        adSubTaskRecordLambdaQueryWrapper.in(AdSubTaskRecord::getWorkOrderId, orderIdSet);
        List<AdSubTaskRecord> adSubTaskRecordList = adSubTaskRecordService.list(adSubTaskRecordLambdaQueryWrapper);
        return adSubTaskRecordList;
    }

    private void dealSubTaskAndOrderEvent(List<AdSubTaskRecord> adSubTaskRecordList, List<String> ucDoctorUcPatienOrderIdtList) {
        if (CollectionUtils.isNotEmpty(ucDoctorUcPatienOrderIdtList)) {
            //获取患者
            Set<AdSubTaskRecord> noEffectSubTaskRecords = new HashSet<>();
            Map<Long, AdSubTaskRecord> idTaskMap = adSubTaskRecordList.stream().collect(Collectors.toMap(AdSubTaskRecord::getId, Function.identity()));
            for (AdSubTaskRecord adSubTaskRecord : adSubTaskRecordList) {
                if (com.drstrong.health.assistant.constants.WorkOrderConstant.ZERO_LONG != adSubTaskRecord.getParentTaskId()) {
                    String key = idTaskMap.get(adSubTaskRecord.getParentTaskId()).getBusinessId() + StrUtil.DASHED + adSubTaskRecord.getRemarks() + StrUtil.DASHED + adSubTaskRecord.getWorkOrderId();
                    if (ucDoctorUcPatienOrderIdtList.contains(key) && !SubTaskStatusEnum.FINISHED_STR.getCode().equals(adSubTaskRecord.getTaskStatus()) && !SubTaskStatusEnum.NO_EFFECT_STR.getCode().equals(adSubTaskRecord.getTaskStatus())) {
                        noEffectSubTaskRecords.add(adSubTaskRecord);
                    }
                }
            }
            if (CollectionUtils.isNotEmpty(noEffectSubTaskRecords)) {
                log.info("定时任务处理复诊提醒工单失效事件 查询noEffectSubTaskRecords,  noEffectSubTaskRecords={}", JSON.toJSONString(noEffectSubTaskRecords.stream().map(AdSubTaskRecord::getId).collect(Collectors.toSet())));
                Date date = new Date();
                Set<Long> workOrderIdSet = new HashSet<>();
                //赋予失效状态
                noEffectSubTaskRecords.forEach(x -> {
                    x.setTaskStatus(SubTaskStatusEnum.NO_EFFECT_STR.getCode());
                    x.setFinishFlag(SubTaskFinishFlagEnum.AUTO.getCode());
                    workOrderIdSet.add(x.getWorkOrderId());
                });
                List<AdSubTaskRecord> subTaskRecords = adSubTaskRecordList.stream().filter(x -> workOrderIdSet.contains(x.getWorkOrderId())).collect(Collectors.toList());
                Set<Long> taskIdSet = noEffectSubTaskRecords.stream().map(AdSubTaskRecord::getId).collect(Collectors.toSet());
                //所有子待办针对已失效的赋值失效
                for (AdSubTaskRecord adSubTaskRecord : subTaskRecords) {
                    if (taskIdSet.contains(adSubTaskRecord.getId())) {
                        adSubTaskRecord.setTaskStatus(SubTaskStatusEnum.NO_EFFECT_STR.getCode());
                        adSubTaskRecord.setFinishFlag(SubTaskFinishFlagEnum.AUTO.getCode());
                    }
                }
                //获取子工单对应的工单信息
                List<Long> noEffectOrderList = new ArrayList<>();
                List<Long> completeOrderList = new ArrayList<>();
                Map<Long, List<AdSubTaskRecord>> orderIdSubTaskMap = subTaskRecords.stream().collect(Collectors.groupingBy(AdSubTaskRecord::getWorkOrderId));
                //组装失效的子工单、工单、完成的工单
                buildNoEffectList(noEffectSubTaskRecords, noEffectOrderList, completeOrderList, orderIdSubTaskMap);
                log.info("定时任务处理工单失效事件 查询查询noEffectOrderList：{}, 查询completeOrderList：{}", JSON.toJSONString(noEffectOrderList), JSON.toJSONString(completeOrderList));
                List<AdSubTaskRecordLog> adSubTaskRecordLogs = new ArrayList<>();
                //处理子工单及事件
                dealSubTaskRecordAndEvent(noEffectSubTaskRecords, date, adSubTaskRecordLogs);
                //构建工单修改事件及日志
                buildOrderEvent(noEffectOrderList, completeOrderList, date);
            }
        }
    }

    private void dealSubTaskRecordAndEvent(Set<AdSubTaskRecord> noEffectSubTaskRecords, Date date, List<AdSubTaskRecordLog> adSubTaskRecordLogs) {
        LocalDateTime localDateTime = LocalDateTime.now();
        final Long[] workOrderId = new Long[1];
        noEffectSubTaskRecords.forEach(x -> {
            x.setChangedAt(localDateTime);
            AdSubTaskRecordLog adSubTaskRecordLog = new AdSubTaskRecordLog();
            adSubTaskRecordLog.setTaskRecordId(x.getId());
            adSubTaskRecordLog.setBeforeConditionStatus(x.getConditionStatus());
            adSubTaskRecordLog.setAfterConditionStatus(x.getConditionStatus());
            adSubTaskRecordLog.setCreatedBy(com.drstrong.health.assistant.constants.WorkOrderConstant.ZERO_LONG);
            adSubTaskRecordLog.setCreatedAt(localDateTime);
            adSubTaskRecordLog.setChangedAt(localDateTime);
            adSubTaskRecordLog.setChangedBy(com.drstrong.health.assistant.constants.WorkOrderConstant.ZERO_LONG);
            adSubTaskRecordLog.setDelFlag(Boolean.FALSE);
            if (SubTaskStatusEnum.NO_EFFECT_STR.getCode().equals(x.getTaskStatus())) {
                adSubTaskRecordLog.setOperatorContent(String.format(OperatorContentConstant.DEAL_AFTER_NO_EFFECT, cn.hutool.core.date.DateUtil.formatDateTime(new Date()), com.drstrong.health.assistant.constants.WorkOrderConstant.SYSTEM));
            } else if (SubTaskStatusEnum.FINISHED_STR.getCode().equals(x.getTaskStatus())) {
                adSubTaskRecordLog.setOperatorContent(String.format(OperatorContentConstant.AUTO_COMPLETE, cn.hutool.core.date.DateUtil.formatDateTime(new Date()), com.drstrong.health.assistant.constants.WorkOrderConstant.SYSTEM));
            }
            adSubTaskRecordLog.setOperatorId(com.drstrong.health.assistant.constants.WorkOrderConstant.ZERO_LONG);
            adSubTaskRecordLog.setOperatorRole(com.drstrong.health.assistant.constants.WorkOrderConstant.ZERO_INTEGER);
            adSubTaskRecordLogs.add(adSubTaskRecordLog);
            workOrderId[0] = x.getWorkOrderId();
        });
        log.info("定时任务处理复诊提醒工单失效事件，修改子待办noEffectSubTaskRecords留痕");
        adSubTaskRecordService.updateBatchById(noEffectSubTaskRecords);
        adSubTaskRecordLogService.saveBatch(adSubTaskRecordLogs);
        try {
            Long userId = 0L;
            Integer role = 0;
            // 通过工单拿，对应子待办的任意一个的父工单ID去查
            WorkOrderInfoRespDto workOrderInfoRespDto = workOrderCenterFeignPlus.queryWorkOrderById(workOrderId[0]);
            if (Objects.isNull(workOrderInfoRespDto)) {
                log.info("查询不到工单error, workOrderId:{}", workOrderId[0]);
            } else {
                HealthExtraInfo healthExtraInfo = JSON.parseObject(workOrderInfoRespDto.getExtraInfo(), HealthExtraInfo.class);
                if (ObjectUtil.isNotNull(healthExtraInfo)) {
                    SimpleUcUserVO simpleUcUserVO = userFeignPlus.getSimpleUcUserInfoByEprId(healthExtraInfo.getErpSn());
                    if (ObjectUtil.isNotNull(simpleUcUserVO)) {
                        userId = simpleUcUserVO.getId();
                    }
                }
                if (Objects.equals(workOrderInfoRespDto.getType(), WorkOrderType.BD_REPLY.getCode())) {
                    role = AccountTypeEnum.ASSISTANT.getValue();
                } else if (Objects.equals(workOrderInfoRespDto.getType(), WorkOrderType.DA_FOLLOW.getCode())) {
                    role = AccountTypeEnum.DOCTOR_ASSISTANT.getValue();
                }
                // 同时对埋点的操作人作处理
                for (AdSubTaskRecordLog adSubTaskRecordLog : adSubTaskRecordLogs) {
                    adSubTaskRecordLog.setOperatorId(userId);
                    adSubTaskRecordLog.setOperatorRole(role);
                }
            }
            // 创建子待办埋点（工单失效）
            eventTraceSDK.preSaveBusinessEventRecord(new SubWorkOrderTraceEvent(), new SubWorkOrderTraceEventFactory(
                    SubWorkOrderEventTypeEnum.SUB_WORK_ORDER_INVALID_EVENT,
                    new ArrayList<>(noEffectSubTaskRecords),
                    adSubTaskRecordLogs,
                    null,
                    financeFeignPlus,
                    workOrderCenterFeignPlus,
                    workOrderQualityProofService,
                    cureFeignPlus,
                    imFeignPro,
                    imRemotePlus,
                    userId,
                    role
            ));
            // 创建处理痕迹埋点
            eventTraceSDK.preSaveBusinessEventRecord(new WorkOrderProcessTraceEvent(), new WorkOrderProcessTraceEventFactory(new ArrayList<>(noEffectSubTaskRecords), null, cureFeignPlus, workOrderCenterFeignPlus, imFeignPro, phoneCallFeignPlus, smsInfoService, userId, role, LocalDateTime.now()));
        } catch (Exception e) {
            log.info("埋点有误, 未成功埋点, e:{}", JSON.toJSONString(e));
        }
        //子工单日志
        List<WorkOrderProcessCreateEventReq> workOrderProcessCreateEventReqs = new ArrayList<>();
        Map<Long, String> doctorMap = new HashedMap();
        Map<Long, String> patientMap = new HashedMap();
        workOrderService.getDoctorPatientInfo(new ArrayList<>(noEffectSubTaskRecords), patientMap, doctorMap);
        for (AdSubTaskRecord adSubTaskRecord : noEffectSubTaskRecords) {
            WorkOrderProcessCreateEventReq workOrderProcessCreateEventReq = workOrderService.getWorkOrderSubProcessCreateEventReq(doctorMap, patientMap, FollowRemindSubOrderlogEnum.SUB_DOCTOR_COMPLETE_DEAL_AFTER.getType(), date, adSubTaskRecord);
            workOrderProcessCreateEventReqs.add(workOrderProcessCreateEventReq);
        }
        log.info("定时任务处理复诊提醒工单失效事件 查询workOrderProcessCreateEventReqs={}", JSON.toJSONString(workOrderProcessCreateEventReqs));
        if (CollectionUtils.isNotEmpty(workOrderProcessCreateEventReqs)) {
            //批量发送日志事件
            batchSendWorkProcessCreateEvent(workOrderProcessCreateEventReqs);
        }
    }

    private void batchSendWorkProcessCreateEvent(List<WorkOrderProcessCreateEventReq> workOrderProcessCreateEventReqs) {
        long length = workOrderProcessCreateEventReqs.size();
        if (length > batchQuery) {
            int fromIndex = com.drstrong.health.assistant.constants.WorkOrderConstant.ZERO_INTEGER;
            int toIndex = batchQuery;
            while (length > com.drstrong.health.assistant.constants.WorkOrderConstant.ZERO_INTEGER) {
                if (toIndex > workOrderProcessCreateEventReqs.size()) {
                    toIndex = workOrderProcessCreateEventReqs.size();
                }
                List<WorkOrderProcessCreateEventReq> subList =
                        workOrderProcessCreateEventReqs.subList(fromIndex, toIndex);
                sendWorkProcessCreateEvent(subList);
                length = length - batchQuery;
                fromIndex = fromIndex + batchQuery;
                toIndex = toIndex + batchQuery;
            }
        } else {
            sendWorkProcessCreateEvent(workOrderProcessCreateEventReqs);
        }
    }

    private void sendWorkProcessCreateEvent(List<WorkOrderProcessCreateEventReq> workOrderProcessCreateEventReqs) {
        WorkOrderProcessCreateEventObjectReq workOrderProcessCreateEventObjectReq = new WorkOrderProcessCreateEventObjectReq();
        workOrderProcessCreateEventObjectReq.setWorkOrderProcessCreateEventReqs(workOrderProcessCreateEventReqs);
        workOrderProcessCreateEventObjectReq.setEventName(WorkOrderEventType.WORK_ORDER_PROCESS_CREATE_BATCH_EVENT.getName());
        workOrderProcessCreateEventObjectReq.setRequestId(IdWorker.getId());
        log.info("健管处理前定时任务-子工单日志事件:{}", JSON.toJSONString(workOrderProcessCreateEventObjectReq));
        workOrderCenterFeignClient.sendEventHandle((JSONObject) JSONObject.toJSON(workOrderProcessCreateEventObjectReq));
    }

    private void buildNoEffectList(Set<AdSubTaskRecord> noEffectSubTaskRecords, List<Long> noEffectOrderList, List<Long> completeOrderList, Map<Long, List<AdSubTaskRecord>> orderIdSubTaskMap) {
        for (Long id : orderIdSubTaskMap.keySet()) {
            List<AdSubTaskRecord> adSubTaskList = orderIdSubTaskMap.get(id);
            long noEffectCount = adSubTaskList.stream().filter(x -> com.drstrong.health.assistant.constants.WorkOrderConstant.ZERO_LONG != x.getParentTaskId() && SubTaskStatusEnum.NO_EFFECT_STR.getCode().equals(x.getTaskStatus())).count();
            if (noEffectCount == adSubTaskList.size() - com.drstrong.health.assistant.constants.WorkOrderConstant.ONE_INTEGER) {
                //失效
                AdSubTaskRecord adSubTaskRecord = adSubTaskList.stream().filter(x -> com.drstrong.health.assistant.constants.WorkOrderConstant.ZERO_LONG == x.getParentTaskId()).findFirst().get();
                if (SubTaskStatusEnum.FINISHED_STR.getCode().equals(adSubTaskRecord.getTaskStatus())) {
                    completeOrderList.add(id);
                    continue;
                } else if (SubTaskStatusEnum.NO_EFFECT_STR.getCode().equals(adSubTaskRecord.getTaskStatus())) {
                    noEffectOrderList.add(id);
                    continue;
                } else {
                    adSubTaskRecord.setTaskStatus(SubTaskStatusEnum.NO_EFFECT_STR.getCode());
                    adSubTaskRecord.setFinishFlag(SubTaskFinishFlagEnum.AUTO.getCode());
                    adSubTaskRecord.setChangedAt(LocalDateTime.now());
                    noEffectSubTaskRecords.add(adSubTaskRecord);
                    noEffectOrderList.add(id);
                    continue;
                }
            }
            long completeCount = adSubTaskList.stream().filter(x -> com.drstrong.health.assistant.constants.WorkOrderConstant.ZERO_LONG != x.getParentTaskId() && (SubTaskStatusEnum.NO_EFFECT_STR.getCode().equals(x.getTaskStatus()) || SubTaskStatusEnum.FINISHED_STR.getCode().equals(x.getTaskStatus())) &&
                    !(SubTaskFinishFlagEnum.MANUAL.getCode().equals(x.getFinishFlag()) && com.drstrong.health.assistant.constants.WorkOrderConstant.FOUR_INTEGER.equals(x.getOperatorRole()))).count();
            if (completeCount == adSubTaskList.size() - com.drstrong.health.assistant.constants.WorkOrderConstant.ONE_INTEGER) {
                //自动完成
                AdSubTaskRecord adSubTaskRecord = adSubTaskList.stream().filter(x -> com.drstrong.health.assistant.constants.WorkOrderConstant.ZERO_LONG == x.getParentTaskId()).findFirst().get();
                if (!SubTaskStatusEnum.FINISHED_STR.getCode().equals(adSubTaskRecord.getTaskStatus()) && !SubTaskStatusEnum.NO_EFFECT_STR.getCode().equals(adSubTaskRecord.getTaskStatus())) {
                    adSubTaskRecord.setTaskStatus(SubTaskStatusEnum.FINISHED_STR.getCode());
                    adSubTaskRecord.setFinishFlag(SubTaskFinishFlagEnum.AUTO.getCode());
                    adSubTaskRecord.setChangedAt(LocalDateTime.now());
                    noEffectSubTaskRecords.add(adSubTaskRecord);
                }
                completeOrderList.add(id);
            }
        }
    }

    private void buildOrderEvent(List<Long> noEffectOrderList, List<Long> completeOrderList, Date date) {
        log.info("定时任务处理复诊提醒工单失效事件-工单完成/失效事件，noEffectOrderList：{}，completeOrderList：{}", JSON.toJSONString(noEffectOrderList), JSON.toJSONString(completeOrderList));
        if (CollectionUtils.isNotEmpty(noEffectOrderList)) {
            //失效
            List<ReminderInvalidEventBatchReq> reminderInvalidEventBatchReqs = new ArrayList<>();
            for (Long id : noEffectOrderList) {
                reminderInvalidEventBatchReqs.add(workOrderService.getWorkOrderProcessInvalidEventReq(FollowRemindOrderlogEnum.ORDER_NOEFFECT_DEAL_AFTER.getType(), date, FollowRemindOrderlogEnum.ORDER_NOEFFECT_DEAL_AFTER.getStatus(), SubTaskBusinessTypeEnum.DA_CURE_RESERVE_ORDER.getCode(), id, com.drstrong.health.assistant.constants.WorkOrderConstant.SEVEN_INTEGER));
            }
            log.info("定时任务处理复诊提醒工单失效事件 查询reminderInvalidEventBatchReqs={}", JSON.toJSONString(reminderInvalidEventBatchReqs));
            if (CollectionUtils.isNotEmpty(reminderInvalidEventBatchReqs)) {
                batchSendWorkOrderInvalidEvent(reminderInvalidEventBatchReqs);
            }
        }

        if (CollectionUtils.isNotEmpty(completeOrderList)) {
            //完成
            List<ReminderAutoCompleteEventReq> reminderAutoCompleteEventReqs = new ArrayList<>();
            for (Long id : completeOrderList) {
                reminderAutoCompleteEventReqs.add(workOrderService.getWorkOrderProcessCompleteEventReq(FollowRemindOrderlogEnum.ORDER_NOEFFECT_DEAL_AFTER.getType(), date, FollowRemindOrderlogEnum.ORDER_COMPLETE_DEAL_AFTER.getStatus(), SubTaskBusinessTypeEnum.DA_CURE_RESERVE_ORDER.getCode(), id));
            }
            log.info("定时任务处理复诊提醒工单失效事件 查询reminderAutoCompleteEventReqs={}", JSON.toJSONString(reminderAutoCompleteEventReqs));
            if (CollectionUtils.isNotEmpty(reminderAutoCompleteEventReqs)) {
                batchSendWorkOrderCompleteEvent(reminderAutoCompleteEventReqs);
            }
        }
    }

    private void batchSendWorkOrderCompleteEvent(List<ReminderAutoCompleteEventReq> reminderAutoCompleteEventReqs) {
        long length = reminderAutoCompleteEventReqs.size();
        if (length > batchQuery) {
            int fromIndex = com.drstrong.health.assistant.constants.WorkOrderConstant.ZERO_INTEGER;
            int toIndex = batchQuery;
            while (length > com.drstrong.health.assistant.constants.WorkOrderConstant.ZERO_INTEGER) {
                if (toIndex > reminderAutoCompleteEventReqs.size()) {
                    toIndex = reminderAutoCompleteEventReqs.size();
                }
                List<ReminderAutoCompleteEventReq> subList =
                        reminderAutoCompleteEventReqs.subList(fromIndex, toIndex);
                sendWorkOrderCompleteEvent(subList);
                length = length - batchQuery;
                fromIndex = fromIndex + batchQuery;
                toIndex = toIndex + batchQuery;
            }
        } else {
            sendWorkOrderCompleteEvent(reminderAutoCompleteEventReqs);
        }
    }

    private void sendWorkOrderCompleteEvent(List<ReminderAutoCompleteEventReq> reminderAutoCompleteEventReqs) {
        ReminderAutoCompleteEventObjectReq reminderAutoCompleteEventObjectReq = new ReminderAutoCompleteEventObjectReq();
        reminderAutoCompleteEventObjectReq.setReminderAutoCompleteEventReqs(reminderAutoCompleteEventReqs);
        reminderAutoCompleteEventObjectReq.setEventName(WorkOrderEventType.REMINDER_AUTO_BATCH_COMPLETE.getName());
        reminderAutoCompleteEventObjectReq.setRequestId(IdWorker.getId());
        workOrderCenterFeignClient.sendEventHandle((JSONObject) JSONObject.toJSON(reminderAutoCompleteEventObjectReq));
    }

    private void batchSendWorkOrderInvalidEvent(List<ReminderInvalidEventBatchReq> reminderInvalidEventBatchReqs) {
        long length = reminderInvalidEventBatchReqs.size();
        if (length > batchQuery) {
            int fromIndex = com.drstrong.health.assistant.constants.WorkOrderConstant.ZERO_INTEGER;
            int toIndex = batchQuery;
            while (length > com.drstrong.health.assistant.constants.WorkOrderConstant.ZERO_INTEGER) {
                if (toIndex > reminderInvalidEventBatchReqs.size()) {
                    toIndex = reminderInvalidEventBatchReqs.size();
                }
                List<ReminderInvalidEventBatchReq> subList =
                        reminderInvalidEventBatchReqs.subList(fromIndex, toIndex);
                sendWorkOrderInvalidEvent(subList);
                length = length - batchQuery;
                fromIndex = fromIndex + batchQuery;
                toIndex = toIndex + batchQuery;
            }
        } else {
            sendWorkOrderInvalidEvent(reminderInvalidEventBatchReqs);
        }
    }

    private void sendWorkOrderInvalidEvent(List<ReminderInvalidEventBatchReq> reminderInvalidEventBatchReqs) {
        ReminderInvalidEventBatchObjectReq reminderInvalidEventBatchObjectReq = new ReminderInvalidEventBatchObjectReq();
        reminderInvalidEventBatchObjectReq.setReminderInvalidEventBatchReqs(reminderInvalidEventBatchReqs);
        reminderInvalidEventBatchObjectReq.setEventName(WorkOrderEventType.REMINDER_INVALID_BATCH_EVENT.getName());
        reminderInvalidEventBatchObjectReq.setRequestId(IdWorker.getId());
        workOrderCenterFeignClient.sendEventHandle((JSONObject) JSONObject.toJSON(reminderInvalidEventBatchObjectReq));
    }

    private void getGroupMap(List<BatchQueryGroupDTO> ucUserIds, Map<String, WorkOrderGroupInfoDTO> groupMap) {
        List<WorkOrderGroupInfoDTO> doctorPatientGroupInfoList = imFeignPro.getWorkOrderGroupInfoByUcUserIds(ucUserIds);
        log.info("定时任务处理工单失效事件 查询患者群信息-doctorPatientGroupInfoList{}"
                , CollectionUtils.isNotEmpty(doctorPatientGroupInfoList) ? doctorPatientGroupInfoList.size() : 0);
        ucUserIds.forEach(x -> x.setGroupType(ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue()));
        List<WorkOrderGroupInfoDTO> patientPrivateWorkOrderGroupInfo = imFeignPro.getWorkOrderGroupInfoByUcUserIds(ucUserIds);
        log.info("定时任务处理工单失效事件 查询患者群信息-patientPrivateWorkOrderGroupInfo{}"
                , CollectionUtils.isNotEmpty(patientPrivateWorkOrderGroupInfo) ? patientPrivateWorkOrderGroupInfo.size() : 0);
        Map<String, WorkOrderGroupInfoDTO> doctorPatientMap = new HashedMap();
        Map<String, WorkOrderGroupInfoDTO> patientPrivateMap = new HashedMap();
        if (CollectionUtil.isNotEmpty(doctorPatientGroupInfoList)) {
            doctorPatientGroupInfoList.forEach(x -> {
                doctorPatientMap.put(x.getUcDoctorId() + StrUtil.DASHED + x.getUcPatientId(), x);
            });
        }
        if (CollectionUtil.isNotEmpty(patientPrivateWorkOrderGroupInfo)) {
            patientPrivateWorkOrderGroupInfo.forEach(x -> {
                patientPrivateMap.put(x.getUcDoctorId() + StrUtil.DASHED + x.getUcPatientId(), x);
            });
        }
        if (CollectionUtils.isNotEmpty(ucUserIds)) {
            ucUserIds.forEach(x -> {
                WorkOrderGroupInfoDTO workOrderGroupInfoDTO = new WorkOrderGroupInfoDTO();
                if (Objects.nonNull(doctorPatientMap)) {
                    WorkOrderGroupInfoDTO workOrderGroupInfo = doctorPatientMap.get(x.getUcDoctorId() + StrUtil.DASHED + x.getUcPatientId());
                    if (Objects.nonNull(workOrderGroupInfo)) {
                        workOrderGroupInfoDTO.setGroupId(workOrderGroupInfo.getGroupId());
                    }
                }
                if (Objects.nonNull(patientPrivateMap)) {
                    WorkOrderGroupInfoDTO workOrderGroupInfo = patientPrivateMap.get(x.getUcDoctorId() + StrUtil.DASHED + x.getUcPatientId());
                    if (Objects.nonNull(workOrderGroupInfo)) {
                        workOrderGroupInfoDTO.setAssistantPatientGroupId(workOrderGroupInfo.getAssistantPatientGroupId());
                    }
                }
                groupMap.put(x.getUcDoctorId() + StrUtil.DASHED + x.getUcPatientId(), workOrderGroupInfoDTO);
            });
        }
    }

    private Map<String, List<WorkOrderInfoResp>> getDoctorPatientOrderMap(List<WorkOrderInfoResp> workOrderInfoRespList, List<AdSubTaskRecord> adSubTaskRecordList, List<BatchQueryGroupDTO> ucUserIds) {
        // 定义一个医患ID为key, 工单List为value的map
        Map<String, List<WorkOrderInfoResp>> map = new HashMap<>();
        //key 订单ID  value  订单对象
        Map<Long, WorkOrderInfoResp> IdOrderMap = workOrderInfoRespList.stream().collect(Collectors.toMap(WorkOrderInfoResp::getId, Function.identity()));
        Map<Long, List<AdSubTaskRecord>> orderIdSubListMap = adSubTaskRecordList.stream().collect(Collectors.groupingBy(AdSubTaskRecord::getWorkOrderId));
        for (Long id : orderIdSubListMap.keySet()) {
            List<AdSubTaskRecord> adSubTaskRecords = orderIdSubListMap.get(id);
            AdSubTaskRecord adSubTaskRecord = adSubTaskRecords.stream().filter(x -> com.drstrong.health.assistant.constants.WorkOrderConstant.ZERO_LONG == x.getParentTaskId()).findFirst().get();
            String doctorId = adSubTaskRecord.getBusinessId();
            WorkOrderInfoResp workOrderInfoResp = IdOrderMap.get(id);
            adSubTaskRecords.stream().filter(x -> com.drstrong.health.assistant.constants.WorkOrderConstant.ZERO_LONG != x.getParentTaskId()).forEach(y -> {
                BatchQueryGroupDTO batchQueryGroupDTO = new BatchQueryGroupDTO();
                map.computeIfAbsent(doctorId + StrUtil.DASHED + y.getRemarks(), k -> new ArrayList<>()).add(workOrderInfoResp);
                batchQueryGroupDTO.setUcDoctorId(Long.valueOf(doctorId));
                batchQueryGroupDTO.setUcPatientId(Long.valueOf(y.getRemarks()));
                batchQueryGroupDTO.setGroupType(ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
                ucUserIds.add(batchQueryGroupDTO);
            });
        }
        return map;
    }

    @Override
    public String startInvalidWorkOrdersReserveOverTime(String param) {
        log.info("startInvalidWorkOrdersReserveOverTime 定时任务处理工单失效事件（预约单超时） 开始");
        // 加锁
        String redisKey = RedisKeyGenerator.WORK_ORDER_INVALID_TASK_RESERVE_OVERTIME;
        // 不存在时赋值 value 并设置过期时间  如果成功，则继续  如果不成功，说明有正在执行的操作  这里需要考虑到等待的时候
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "FINISH", 600, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            return "当前还有失效复诊日期工单任务没处理完, 请稍后再试";
        }
        try {
            // 开始查询患者/医生未回复的工单: 工单类型list + 处理过 + 最大处理限制2000条 + 工单生成时间为15天内
            List<WorkOrderInfoResp> workOrderInfoRespList = getToHandleReserveOvertimeWorkOrderInfoRespList();
            if (CollectionUtil.isEmpty(workOrderInfoRespList)) {
                String msg = "定时任务处理工单失效事件 未查询到超过复诊日期对应工单类型的工单, 直接结束";
                log.info(msg);
                return msg;
            }

            // 构建预约单id到工单的映射关系分组
            Map<Long, List<WorkOrderInfoResp>> cureReserveIdToWorkOrderInfosMap = buildCureReserveIdToWorkOrderInfosMap(workOrderInfoRespList);
            log.info("cureReserveIdToWorkOrderInfosMap.keySet = {}",
                    CollectionUtil.isNotEmpty(cureReserveIdToWorkOrderInfosMap) ? cureReserveIdToWorkOrderInfosMap.keySet() : "[]");

            // 批量查询预约单日期
            Set<Long> cureReserveIds = cureReserveIdToWorkOrderInfosMap.keySet();
            List<CureReserveInfoResponse> cureReserveInfos = batchGetCureReserveInfos(cureReserveIds);
            log.info("批量查询预约单日期 cureReserveInfos = {}", cureReserveInfos);
            if (CollectionUtil.isEmpty(cureReserveInfos)) {
                String msg = "定时任务处理工单失效事件 未查询到预约单信息, 直接结束 cureReserveIds=" + cureReserveIds;
                log.info(msg);
                return msg;
            }

            // 过滤出需要失效的工单ID
            Set<Long> toInvalidWorkOrderIds = filterToInvalidReserveWorkOrderIds(cureReserveInfos, cureReserveIdToWorkOrderInfosMap);
            log.info("过滤出需要失效的工单ID toInvalidWorkOrderIds = {}", toInvalidWorkOrderIds);

            // 开始批量处理失效超过复诊预约日期的工单
            List<BizInvalidResp> bizInvalidResps = invalidWorkOrder(toInvalidWorkOrderIds, WorkOrderConstant.WorkOrderInvalidReason.RESERVATION_OVER_TIME, null);

            String msg = "startInvalidWorkOrdersReserveOverTime 定时任务处理工单失效事件 结束 失效工单数=" + bizInvalidResps.size();
            log.info(msg);
            return msg;
        } finally {
            if (Boolean.TRUE.equals(redisTemplate.hasKey(redisKey))) {
                redisTemplate.delete(redisKey);
            }
        }
    }

    @Override
    public String startInvalidWorkOrdersRecomInvalid(String param) {
        log.info("startInvalidWorkOrdersRecomInvalid 定时任务处理工单失效事件（处方失效或者作废） 开始");
        // 加锁
        String redisKey = RedisKeyGenerator.WORK_ORDER_INVALID_TASK_RECOM_INVALID;
        // 不存在时赋值 value 并设置过期时间  如果成功，则继续  如果不成功，说明有正在执行的操作  这里需要考虑到等待的时候
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "FINISH", 600, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            return "当前还有失效处方作废工单任务没处理完, 请稍后再试";
        }
        try {
            // 开始查询处方待购工单: 工单类型list + 处理过 + 最大处理限制2000条 + 工单生成时间为15天内
            List<WorkOrderInfoResp> workOrderInfoRespList = getToHandleRecomInvalidWorkOrderInfoRespList();
            if (CollectionUtil.isEmpty(workOrderInfoRespList)) {
                String msg = "定时任务处理工单失效事件 未查询到处方待购对应工单类型的工单, 直接结束";
                log.info(msg);
                return msg;
            }

            Map<Long, List<WorkOrderInfoResp>> map = new HashMap<>();
            for (WorkOrderInfoResp workOrderInfoResp : workOrderInfoRespList) {
                HealthExtraInfo info = JSON.parseObject(workOrderInfoResp.getExtraInfo(), HealthExtraInfo.class);
                Long recommendId = info.getPrescriptionId();
                if (recommendId != null) {
                    map.computeIfAbsent(recommendId, k -> new ArrayList<>()).add(workOrderInfoResp);
                }
            }

            Set<Long> recomIds = map.keySet();
            List<Long> invalidRecomIds = recomFeignPlus.filterInvalidRecommend(new ArrayList<>(recomIds));
            if (CollectionUtil.isEmpty(invalidRecomIds)) {
                String msg = "定时任务处理处方待购工单失效事件 未查询到需要失效的处方, 直接结束 recomIds=" + recomIds + ", invalidRecomIds.size=0";
                log.info(msg);
                return msg;
            }

            Set<Long> toInvalidWorkOrderIds = filterToInvalidRecomInvalidWorkOrderIds(invalidRecomIds, map);

            // 开始批量处理失效处方待购工单
            List<BizInvalidResp> bizInvalidResps = invalidWorkOrder(toInvalidWorkOrderIds, WorkOrderConstant.WorkOrderInvalidReason.PRESCRIPTION_OVER_TIME, WorkOrderBusinessTypeEnum.TO_BE_PAY.getCode());

            String msg = "startInvalidWorkOrdersReserveOverTime 定时任务处理处方待购工单失效事件 结束 失效工单数=" + bizInvalidResps.size();
            log.info(msg);
            return msg;
        } finally {
            if (Boolean.TRUE.equals(redisTemplate.hasKey(redisKey))) {
                redisTemplate.delete(redisKey);
            }
        }
    }

    @Override
    public void doctorAssistantRest(DoctorAssistantRestMsg message) {
        Result<DaDoctorAssistantVO> result = daDoctorAssistantFacade.selectByUcUserId(message.getUserId());
        if (!result.isSuccess() || result.getData() == null) {
            log.error("获取医助信息失败, result:{}", result);
            throw new RuntimeException("远程接口调用错误");
        }
        log.info("获取医助信息成功，result:{}", result);
        DaDoctorAssistantVO daDoctorAssistantVO = result.getData();
        switch (DoctorAssistantRestOperationTypeEnum.getByType(message.getType())) {
            case REST:
                if (ShiftStatusEnum.REST.getValue().equals(daDoctorAssistantVO.getShiftStatus())) {
                    log.warn("医助已经处于休息状态，无效再修改状态");
                    return;
                }
                String daAutoRestTimeKey = RedisConstant.getDaAutoRestTimeKey(message.getUserId());
                String restTimeStr = redisTemplate.opsForValue().get(daAutoRestTimeKey);
                if (StrUtil.isEmpty(restTimeStr)) {
                    return;
                }
                Date restTime = cn.hutool.core.date.DateUtil.parse(restTimeStr.replace("\"", "")).toJdkDate();
                if (cn.hutool.core.date.DateUtil.between(new Date(), restTime, DateUnit.SECOND, Boolean.FALSE) <= 0) {
                    daDoctorAssistantService.doSwitchShiftStatus(ShiftStatusEnum.REST.getValue(), daDoctorAssistantVO, RollBackDetailTypeEnum.DEAL_FORCE_REST.getCode(),  ShiftStatusSwitchReasonConstant.AUTO_REST_AT_MIDNIGHT, SwitchShiftTypeEnum.AUTO_SWITCH_WORK_SHIFT.getValue());
                    log.info("doctorAssistantRest 医助自动休息成功");
                } else {
                    //继续发送延迟消息，触发自动休息
                    DoctorAssistantRestMsg doctorAssistantRestMsg = new DoctorAssistantRestMsg();
                    doctorAssistantRestMsg.setUserId(daDoctorAssistantVO.getUcUserId());
                    doctorAssistantRestMsg.setType(DoctorAssistantRestOperationTypeEnum.REST.getType());
                    mqMessageHandler.sendSelfDefineDelayMsg(doctorAssistantAutoRestTopic, null, cn.hutool.core.date.DateUtil.between(new Date(), restTime, DateUnit.SECOND), doctorAssistantRestMsg);
                }
                break;
            case REST_OPEN:
                Map<String, Object> restOpenContent = new HashMap<>();
                restOpenContent.put("ucAssistantId", message.getUserId());
                imServiceApi.sendCustomMessageToUserByAdmin(UserTypeEnum.DOCTOR_ASSISTANT.getValue(), message.getUserId(), String.valueOf(MsgTypeEnum.ASSISTANT_AUTO_REST_OPEN.getBusinessType()), restOpenContent);
                break;
            case REST_CLOSE:
                Map<String, Object> restCloseContent = new HashMap<>();
                restCloseContent.put("ucAssistantId", message.getUserId());
                imServiceApi.sendCustomMessageToUserByAdmin(UserTypeEnum.DOCTOR_ASSISTANT.getValue(), message.getUserId(), String.valueOf(MsgTypeEnum.ASSISTANT_AUTO_REST_CLOSE.getBusinessType()), restCloseContent);
                //删除医生自动休息缓存
                redisTemplate.delete(RedisConstant.getDaAutoRestTimeKey(message.getUserId()));
                break;
            default:
                log.error("医助自动休息未知操作类型，message:{}", message);
        }
    }

    private Set<Long> filterToInvalidRecomInvalidWorkOrderIds(List<Long> invalidRecomIds, Map<Long, List<WorkOrderInfoResp>> map) {
        Set<Long> toInvalidWorkOrderIds = new HashSet<>();
        for (Long invalidRecomId : invalidRecomIds) {
            List<WorkOrderInfoResp> workOrderInfoResps = map.get(invalidRecomId);
            if (CollectionUtil.isNotEmpty(workOrderInfoResps)) {
                toInvalidWorkOrderIds.addAll(workOrderInfoResps.stream().map(WorkOrderInfoResp::getId).collect(Collectors.toList()));
            }
        }
        log.info("filterToInvalidRecomInvalidWorkOrderIds 根据失效的处方ID找到需要失效的工单ID, invalidRecomIds.size={},toInvalidWorkOrderIds.size={}, " +
                "invalidRecomIds={}, toInvalidWorkOrderIds={}", invalidRecomIds.size(), toInvalidWorkOrderIds.size(), invalidRecomIds, toInvalidWorkOrderIds);
        return toInvalidWorkOrderIds;
    }

    private List<WorkOrderInfoResp> getToHandleRecomInvalidWorkOrderInfoRespList() {
        QueryWorkOrderListReq queryReq = getInvalidBaseReq();
        // BD工单一起失效
        queryReq.setType(null);
        queryReq.setCreatedOnFrom(LocalDateTime.now().minus(Period.ofDays(TO_BE_PAY_BEFORE_DAYS)));
        // 查询 处方待购工单
        queryReq.setBusinessTypes(new HashSet<>(Collections.singletonList(WorkOrderBusinessTypeEnum.TO_BE_PAY.getCode())));
        return workOrderCenterFeignPlus.queryWorkOrderList(queryReq);
    }

    private List<BizInvalidResp> invalidWorkOrder(Set<Long> toInvalidWorkOrderIds, String invalidReason, Integer workOrderBusinessType) {
        if (CollectionUtil.isEmpty(toInvalidWorkOrderIds)) {
            log.info("invalidReserveOvertimeWorkOrder toInvalidWorkOrderIds is empty");
            return new ArrayList<>();
        }
        BizInvalidCommonMqMsg message = new BizInvalidCommonMqMsg();
        message.setWorkOrderIds(toInvalidWorkOrderIds);
        message.setWorkOrderInvalidReason(invalidReason);
        if (workOrderBusinessType != null) {
            message.setWorkOrderBusinessType(workOrderBusinessType);
        }
        return this.commonInvalidWorkOrderV2(message);
    }

    private Set<Long> filterToInvalidReserveWorkOrderIds(List<CureReserveInfoResponse> cureReserveInfos, Map<Long, List<WorkOrderInfoResp>> cureReserveIdToWorkOrderInfosMap) {
        Set<Long> toInvalidWorkOrderIds = new HashSet<>();
        long nowTime = System.currentTimeMillis();
        for (CureReserveInfoResponse cureReserveInfo : cureReserveInfos) {
            if (cureReserveInfo.getReserveDate() != null) {
                // 如果复诊日期小于当前时间戳 则认为已失效
                if (cn.hutool.core.date.DateUtil.endOfDay(cureReserveInfo.getReserveDate()).getTime() < nowTime) {
                    List<WorkOrderInfoResp> workOrderInfoResps = cureReserveIdToWorkOrderInfosMap.get(cureReserveInfo.getReserveId());
                    if (CollectionUtil.isNotEmpty(workOrderInfoResps)) {
                        toInvalidWorkOrderIds.addAll(workOrderInfoResps.stream().map(WorkOrderInfoResp::getId).collect(Collectors.toSet()));
                    }
                }
            }
        }
        return toInvalidWorkOrderIds;
    }

    private List<CureReserveInfoResponse> batchGetCureReserveInfos(Set<Long> cureReserveIds) {
        List<CureReserveInfoResponse> cureReserveInfos = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(cureReserveIds)) {
            CureReserveOrderNewRequest request = new CureReserveOrderNewRequest();
            request.setIdList(new ArrayList<>(cureReserveIds));
            cureReserveInfos = cureFeignClient.baseDetailList(request).getData();
        }
        return cureReserveInfos;
    }

    private Map<Long, List<WorkOrderInfoResp>> buildCureReserveIdToWorkOrderInfosMap(List<WorkOrderInfoResp> workOrderInfoRespList) {
        Map<Long, List<WorkOrderInfoResp>> map = new HashMap<>();
        for (WorkOrderInfoResp workOrderInfoResp : workOrderInfoRespList) {
            // 获取工单内容 预约单ID
            HealthExtraInfo info = JSON.parseObject(workOrderInfoResp.getExtraInfo(), HealthExtraInfo.class);
            Long cureReserveId = info.getCureReserveId();
            if (cureReserveId != null) {
                map.computeIfAbsent(cureReserveId, k -> new ArrayList<>()).add(workOrderInfoResp);
            }
        }
        return map;
    }

    private void groupingByDoctorIdAndPatientId(Long ucDoctorId, Long ucPatientId, Map<String, List<WorkOrderInfoResp>> map, WorkOrderInfoResp workOrderInfoResp) {
        // 处理key 做好空值处理，为空时使用特殊值
        ucDoctorId = ObjectUtil.isNull(ucDoctorId) ? 0L : ucDoctorId;
        ucPatientId = ObjectUtil.isNull(ucPatientId) ? 0L : ucPatientId;

        String key = ucDoctorId + StrUtil.DASHED + ucPatientId;

        map.computeIfAbsent(key, k -> new ArrayList<>()).add(workOrderInfoResp);
    }

    private List<WorkOrderInfoResp> getToHandleReserveOvertimeWorkOrderInfoRespList() {
        QueryWorkOrderListReq queryReq = getInvalidBaseReq();
        queryReq.setCreatedOnFrom(LocalDateTime.now().minus(Period.ofDays(COMMON_HANDLE_BEFORE_DAYS)));
        // 查询 复诊日期未确认 和 复诊日期不同意工单
        queryReq.setBusinessTypes(new HashSet<>(Arrays.asList(WorkOrderBusinessTypeEnum.FOLLOWUP_DATE_DISAGREE.getCode(), WorkOrderBusinessTypeEnum.FOLLOWUP_DATE_UN_CONFIRM.getCode())));
        return workOrderCenterFeignPlus.queryWorkOrderList(queryReq);
    }

    private List<WorkOrderInfoResp> getToHandleNoResponseWorkOrderInfoRespList(String noResponseWorkOrderTypes) {
        Set<Integer> noResponseWorkOrderTypeSet = getNoResponseWorkOrderTypes(noResponseWorkOrderTypes);
        if (CollectionUtil.isEmpty(noResponseWorkOrderTypeSet)) {
            log.info("定时任务处理工单失效事件 未配置未回复对应的工单类型, 结束");
            return new ArrayList<>();
        }

        QueryWorkOrderListReq queryReq = getInvalidBaseReq();
        // queryReq.setType(WorkOrderType.DA_FOLLOW.getCode());
        queryReq.setDealTimeFrom(DEFAULT_MIN_TIME);
        queryReq.setCreatedOnFrom(LocalDateTime.now().minus(Period.ofDays(COMMON_HANDLE_BEFORE_DAYS)));
        queryReq.setBusinessTypes(noResponseWorkOrderTypeSet);
        List<WorkOrderInfoResp> workOrderInfoResps = workOrderCenterFeignPlus.queryWorkOrderList(queryReq);
        log.info("定时任务处理工单失效事件 查询到未回复工单数量为:workOrderInfoResps.size={}", workOrderInfoResps.size());
        // 过滤没有首次处理时间的数据
        List<WorkOrderInfoResp> result = new ArrayList<>();
        for (WorkOrderInfoResp workOrderInfoResp : workOrderInfoResps) {
            HealthExtraInfo info = JSON.parseObject(workOrderInfoResp.getExtraInfo(), HealthExtraInfo.class);
            if (info != null && info.getFirstDealTime() != null && info.getFirstDealTime().isAfter(DEFAULT_MIN_TIME)) {
                result.add(workOrderInfoResp);
            }
        }
        log.info("定时任务处理工单失效事件 过滤后未回复工单数量为:result.size={}", result.size());
        return result;
    }

    private QueryWorkOrderListReq getInvalidBaseReq() {
        QueryWorkOrderListReq queryReq = new QueryWorkOrderListReq();
        queryReq.setLimit(MAX_HANDLE_LIMIT);
        queryReq.setStateTag(DEFAULT_STATE_TAG);
        queryReq.setStates(DEFAULT_STATES);
        queryReq.setType(WorkOrderType.DA_FOLLOW.getCode());
        return queryReq;
    }

    private Set<Integer> getNoResponseWorkOrderTypes(String noResponseWorkOrderTypes) {
        String[] split = noResponseWorkOrderTypes.split(StrUtil.COMMA);
        if (split.length == 0) {
            return new HashSet<>();
        }
        Set<Integer> workOrderTypes = Arrays.stream(split).map(Integer::parseInt).collect(Collectors.toSet());
        log.info("getNoResponseWorkOrderTypes, workOrderTypes={}", workOrderTypes);
        return workOrderTypes;
    }

    private QueryWorkOrderListReq buildInvalidQueryReq(BizInvalidCommonMqMsg message) {
        QueryWorkOrderListReq queryReq = getInvalidBaseReq();
        if (CollectionUtil.isNotEmpty(message.getWorkOrderIds())) {
            // 如果设置了工单ID  直接按ID来处理
            queryReq.setIds(message.getWorkOrderIds());
            return queryReq;
        }

        // 没有设置工单ID 则按条件查询  设置45天内  时间可配置
        queryReq.setCreatedOnFrom(LocalDateTime.now().minus(Period.ofDays(COMMON_HANDLE_BEFORE_DAYS)));
        if (message.getWorkOrderBusinessType() != null) {
            // workOrderBusinessType有时优先取这个
            queryReq.setBusinessType(message.getWorkOrderBusinessType());
        } else {
            queryReq.setBusinessTypes(message.getWorkOrderBusinessTypes());
        }
        if (message.getUcDoctorId() != null) {
            queryReq.setUcDoctorId(message.getUcDoctorId());
        }
        if (message.getUcPatientId() != null) {
            queryReq.setUcPatientId(message.getUcPatientId());
        }
        return queryReq;
    }

    private WorkOrderContent buildInvalidContent(String workOrderInvalidReason) {
        WorkOrderContent content = new WorkOrderContent();
        content.setReason(workOrderInvalidReason);
        content.setOperateTime(new Date());
        content.setOperateAccount("系统");
        content.setOperateAction(OperateActionEnum.INVALID.getCode());
        content.setDetail(workOrderInvalidReason);
        return content;
    }

    private static List<InvalidDTO> buildInvalidDTOS(List<WorkOrderInfoResp> workOrderInfoResps) {
        return workOrderInfoResps.stream().map(workOrderInfoResp -> {
            InvalidDTO invalidDTO = new InvalidDTO();
            invalidDTO.setWorkOrderId(workOrderInfoResp.getId());
            return invalidDTO;
        }).collect(Collectors.toList());
    }

    private static List<InvalidDTO> buildInvalid(List<Long> ids) {
        return ids.stream().map(id -> {
            InvalidDTO invalidDTO = new InvalidDTO();
            invalidDTO.setWorkOrderId(id);
            return invalidDTO;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cureReserveChangeEvent(CureReserveChangeMqMsg message) {
        log.info("预约单状态变更事件开始入参message:{}", message);
        if (Objects.isNull(message) || Objects.isNull(message.getCureReserveId()) || Objects.isNull(message.getUcDoctorId()) || Objects.isNull(message.getUcPatientId())) {
            return;
        }

        //复诊提醒工单逻辑
        // 在质检场景下，需要取消对复诊提醒工单的自动完成和失效逻辑（一些日志的操作在完成待办的时候同样会记入）
        if (message.getCompleteOrInvalidWorkOrder()) {
            // 默认是true，因此会执行，如果是质检场景，是false，不执行
            doAdSubTaskByCureReserve(message);
        }
        //其他工单逻辑
        WorkOrderEventRequest<CureReserveChangeMqMsg> request = new WorkOrderEventRequest<CureReserveChangeMqMsg>();
        request.setEventName(WorkOrderEventConst.CURE_RESERVE_CHANGE_EVENT);
        request.setRequest(message);
        workOrderEventService.sendEventHandle(request);
        log.info("预约单状态变更事件完成");
    }

    private void doAdSubTaskByCureReserve(CureReserveChangeMqMsg message) {
        //根据预约单查询复诊提醒工单
        List<AdSubTaskRecord> checkDaList = adSubTaskRecordService.list(Wrappers.<AdSubTaskRecord>lambdaQuery()
                .ne(AdSubTaskRecord::getParentTaskId, 0)
                .apply(message.getCureReserveId() != null, "FIND_IN_SET({0}, business_id) > 0", message.getCureReserveId())
                .ne(AdSubTaskRecord::getTaskStatus, SubTaskStatusEnum.FINISHED_STR.getCode())
                .ne(AdSubTaskRecord::getTaskStatus, SubTaskStatusEnum.NO_EFFECT_STR.getCode())
                .eq(AdSubTaskRecord::getDelFlag, 0)
        );
        log.info("预约单状态变更事件，复诊提醒代办工单：{} message:{}", checkDaList, message);
        if (CollectionUtils.isNotEmpty(checkDaList)) {
            //保存预约单和日志
            saveAdSubTaskRecordAndLog(checkDaList, message);

            //记录工单日志，判断是bd工单还是健管工单，拼接文案
            buildWorkOrderProcessForCure(checkDaList, message);

            //如果子工单全部完成，调用主工单自动完成事件
            builidSubTaskAndOrderEvent(message, checkDaList);
        }
    }

    private void builidSubTaskAndOrderEvent(CureReserveChangeMqMsg message, List<AdSubTaskRecord> checkDaList) {
        List<Long> workOrderIdSet = checkDaList.stream().map(AdSubTaskRecord::getWorkOrderId).collect(Collectors.toList());
        List<WorkOrderInfoRespDto> workOrderInfoRespDtos = getWorkOrderInfoRespDtos(workOrderIdSet);
        if (CollectionUtils.isEmpty(workOrderInfoRespDtos)) {
            log.info("获取工单信息为空-workOrderInfoRespDtos");
            return;
        }
        //获取所有子待办
        List<AdSubTaskRecord> adSubTaskRecordList = getAllAdSubTaskRecords(workOrderIdSet);
        log.info("预约单状态变更事件，获取工单：{}，工单下的所有子工单：{}", JSON.toJSONString(workOrderIdSet), JSON.toJSONString(adSubTaskRecordList));
        if (CollectionUtils.isEmpty(adSubTaskRecordList)) {
            log.info("获取子工单信息为空-adSubTaskRecordList");
            return;
        }
        //处理子待办及工单
        dealSubTaskAndOrder(message, checkDaList, workOrderInfoRespDtos, adSubTaskRecordList);
    }

    private void dealSubTaskAndOrder(CureReserveChangeMqMsg message, List<AdSubTaskRecord> checkDaList, List<WorkOrderInfoRespDto> workOrderInfoRespDtos, List<AdSubTaskRecord> adSubTaskRecordList) {
        //医生子待办需要变更的记录
        List<AdSubTaskRecord> completeAdSubTaskRecords = new ArrayList<>();
        //处理子待办信息、获取完成的订单id
        List<Long> orderIdList = buildOrderIdList(checkDaList, adSubTaskRecordList, completeAdSubTaskRecords);
        Integer type = getType(message.getChangeType());
        log.info("预约单状态变更事件，变更类型：{},医生待办信息：{}", type, completeAdSubTaskRecords);
        //医生待办修改已完成并留痕
        buildSubTaskEvent(completeAdSubTaskRecords, type, message);
        //工单判断状态，发送事件及日志
        buildOrderEvent(workOrderInfoRespDtos, orderIdList, type);
    }

    private Integer getType(Integer type) {
        return Objects.equals(type, CureReserveChangeTypeEnum.WRITE_OFF.getCode())
                ? FollowRemindSubOrderlogEnum.SUB_DOCTOR_COMPLETE_BD_RESERVAT_COMPLETE.getType()
                : FollowRemindSubOrderlogEnum.SUB_DOCTOR_COMPLETE_DA_RESERVAT_CANCEL.getType();
    }

    private List<WorkOrderInfoRespDto> getWorkOrderInfoRespDtos(List<Long> workOrderIdSet) {
        WorkOrderInfoQueryReq workOrderInfoQueryReq = new WorkOrderInfoQueryReq();
        workOrderInfoQueryReq.setWorkOrderIdList(workOrderIdSet);
        //获取工单信息
        List<WorkOrderInfoRespDto> workOrderInfoRespDtos = workOrderCenterFeignPlus.queryWorkOrder(workOrderInfoQueryReq);
        return workOrderInfoRespDtos.stream().filter(order -> !WorkOrderState.FINISHED.getCode().equals(order.getState()) &&
                !WorkOrderState.INVALID.getCode().equals(order.getState())).collect(Collectors.toList());
    }

    private List<AdSubTaskRecord> getAllAdSubTaskRecords(List<Long> workOrderIdSet) {
        QueryWrapper<AdSubTaskRecord> queryWrapper = new QueryWrapper();
        queryWrapper.in("work_order_id", workOrderIdSet);
        queryWrapper.eq("del_flag", Boolean.FALSE);
        List<AdSubTaskRecord> adSubTaskRecordList = adSubTaskRecordService.list(queryWrapper);
        return adSubTaskRecordList;
    }

    private List<Long> buildOrderIdList(List<AdSubTaskRecord> checkDaList, List<AdSubTaskRecord> adSubTaskRecordList, List<AdSubTaskRecord> completeAdSubTaskRecords) {
        List<Long> orderIdList = new ArrayList<>();
        Map<Long, Integer> subIdStatusMap = checkDaList.stream().collect(Collectors.toMap(AdSubTaskRecord::getId, AdSubTaskRecord::getTaskStatus));
        Map<Long, List<AdSubTaskRecord>> orderIdMap = adSubTaskRecordList.stream().collect(Collectors.groupingBy(AdSubTaskRecord::getWorkOrderId));
        for (Long id : orderIdMap.keySet()) {
            List<AdSubTaskRecord> adSubTaskRecords = orderIdMap.get(id);
            //设置工单下的子待办状态
            setAllSubTaskStatus(subIdStatusMap, adSubTaskRecords);
            //医生工单
            AdSubTaskRecord adSubTaskRecord = adSubTaskRecords.stream().filter(x -> com.drstrong.health.assistant.constants.WorkOrderConstant.ZERO_LONG == x.getParentTaskId()).findFirst().get();
            //处理bd子待办
            dealBdSubTask(orderIdList, id, adSubTaskRecords, adSubTaskRecord);
            //处理健管子待办
            dealDaSubTask(completeAdSubTaskRecords, orderIdList, id, adSubTaskRecords, adSubTaskRecord);
        }
        return orderIdList;
    }

    private void dealDaSubTask(List<AdSubTaskRecord> completeAdSubTaskRecords, List<Long> orderIdList, Long id, List<AdSubTaskRecord> adSubTaskRecords, AdSubTaskRecord adSubTaskRecord) {
        if (SubTaskBusinessTypeEnum.DA_CURE_RESERVE_ORDER.getCode().equals(adSubTaskRecord.getBusinessType())) {
            long count = adSubTaskRecords.stream().filter(x -> com.drstrong.health.assistant.constants.WorkOrderConstant.ZERO_LONG != x.getParentTaskId() && (SubTaskStatusEnum.FINISHED_STR.getCode().equals(x.getTaskStatus()) || SubTaskStatusEnum.NO_EFFECT_STR.getCode().equals(x.getTaskStatus())) && !(SubTaskStatusEnum.FINISHED_STR.getCode().equals(x.getTaskStatus()) && com.drstrong.health.assistant.constants.WorkOrderConstant.FOUR_INTEGER.equals(x.getOperatorRole()))).count();
            log.info("预约单状态变更事件，工单id：{} --对应自动完成的数量大小：{}", id, count);
            if (count == adSubTaskRecords.size() - com.drstrong.health.assistant.constants.WorkOrderConstant.ONE_INTEGER) {
                if (!SubTaskStatusEnum.FINISHED_STR.getCode().equals(adSubTaskRecord.getTaskStatus()) && !SubTaskStatusEnum.NO_EFFECT_STR.getCode().equals(adSubTaskRecord.getTaskStatus())) {
                    adSubTaskRecord.setTaskStatus(SubTaskStatusEnum.FINISHED_STR.getCode());
                    adSubTaskRecord.setFinishFlag(SubTaskFinishFlagEnum.AUTO.getCode());
                    completeAdSubTaskRecords.add(adSubTaskRecord);
                }
                orderIdList.add(id);
            }
        }
    }

    private void dealBdSubTask(List<Long> orderIdList, Long id, List<AdSubTaskRecord> adSubTaskRecords, AdSubTaskRecord adSubTaskRecord) {
        if (SubTaskBusinessTypeEnum.BD_CURE_RESERVE_ORDER.getCode().equals(adSubTaskRecord.getBusinessType())) {
            long count = adSubTaskRecords.stream().filter(x -> SubTaskStatusEnum.FINISHED_STR.getCode().equals(x.getTaskStatus()) || SubTaskStatusEnum.NO_EFFECT_STR.getCode().equals(x.getTaskStatus())).count();
            if (count == adSubTaskRecords.size()) {
                orderIdList.add(id);
            }
        }
    }

    private void setAllSubTaskStatus(Map<Long, Integer> subIdStatusMap, List<AdSubTaskRecord> adSubTaskRecords) {
        for (AdSubTaskRecord adSubTaskRecord : adSubTaskRecords) {
            if (subIdStatusMap.keySet().contains(adSubTaskRecord.getId())) {
                adSubTaskRecord.setTaskStatus(subIdStatusMap.get(adSubTaskRecord.getId()));
            }
        }
    }

    private void buildOrderEvent(List<WorkOrderInfoRespDto> workOrderInfoRespDtos, List<Long> orderIdList, Integer type) {
        if (CollectionUtils.isNotEmpty(orderIdList)) {
            Date date = new Date();
            Map<Long, WorkOrderInfoRespDto> idOrderMap = workOrderInfoRespDtos.stream().collect(Collectors.toMap(WorkOrderInfoRespDto::getId, Function.identity()));
            //处理完成事件并获取BD待办的工单id
            List<Long> toDoOrderIds = buildAutoCompleteEvent(orderIdList, type, date, idOrderMap);
            //BD工单完成待办
            dealToDoOrder(toDoOrderIds);
        }
    }

    private List<Long> buildAutoCompleteEvent(List<Long> orderIdList, Integer type, Date date, Map<Long, WorkOrderInfoRespDto> idOrderMap) {
        List<Long> orderIds = new ArrayList<>();
        List<ReminderAutoCompleteEventReq> reminderAutoCompleteEventReqs = new ArrayList<>();
        orderIdList.forEach(x -> {
            WorkOrderInfoRespDto workOrderInfoRespDto = idOrderMap.get(x);
            if (WorkOrderType.BD_REPLY.getCode().equals(workOrderInfoRespDto.getType())) {
                orderIds.add(workOrderInfoRespDto.getId());
            }
            String bussinessType = WorkOrderType.DA_FOLLOW.getCode().equals(workOrderInfoRespDto.getType()) ? SubTaskBusinessTypeEnum.DA_CURE_RESERVE_ORDER.getCode() : SubTaskBusinessTypeEnum.BD_CURE_RESERVE_ORDER.getCode();
            log.info("预约单状态变更事件,工单ID：{}，工单类型bussinessType：{},工单触发场景类型tupe：{}", x, bussinessType, type);
            reminderAutoCompleteEventReqs.add(workOrderService.getWorkOrderProcessCompleteEventReq(type, date, FollowRemindOrderlogEnum.ORDER_COMPLETE_DEAL_BEFORE.getStatus(), bussinessType, x));
        });
        log.info("预约单状态变更事件，工单完成事件信息：{}", JSON.toJSONString(reminderAutoCompleteEventReqs));
        if (CollectionUtils.isNotEmpty(reminderAutoCompleteEventReqs)) {
            batchSendWorkOrderCompleteEvent(reminderAutoCompleteEventReqs);
        }
        return orderIds;
    }

    private void dealToDoOrder(List<Long> orderIds) {
        log.info("预约单状态变更事件-处理BD工单待办：{}", JSON.toJSONString(orderIds));
        if (CollectionUtils.isEmpty(orderIds)) {
            return;
        }
        orderIds.forEach(id -> {
            letaoTaskRemotePlus.complete(id.toString());
        });
    }

    private void buildSubTaskEvent(List<AdSubTaskRecord> completeAdSubTaskRecords, Integer type, CureReserveChangeMqMsg message) {
        if (CollectionUtils.isNotEmpty(completeAdSubTaskRecords)) {
            //组装子待办留痕
            buildSubTaskRecordLog(completeAdSubTaskRecords, message);
            //获取医生患者名称
            Map<Long, String> doctorMap = new HashedMap();
            Map<Long, String> patientMap = new HashedMap();
            workOrderService.getDoctorPatientInfo(completeAdSubTaskRecords, patientMap, doctorMap);
            log.info("预约单状态变更事件，医生信息：{},患者信息：{}", JSON.toJSONString(doctorMap), JSON.toJSONString(patientMap));
            //处理子待办日志
            dealWorkOrderProcess(completeAdSubTaskRecords, type, doctorMap, patientMap);
        }
    }

    private void dealWorkOrderProcess(List<AdSubTaskRecord> completeAdSubTaskRecords, Integer type, Map<Long, String> doctorMap, Map<Long, String> patientMap) {

        List<WorkOrderProcessCreateEventReq> workOrderProcessCreateEventReqs = new ArrayList<>();
        for (AdSubTaskRecord adSubTaskRecord : completeAdSubTaskRecords) {
            WorkOrderProcessCreateEventReq workOrderProcessCreateEventReq = workOrderService.getWorkOrderSubProcessCreateEventReq(doctorMap, patientMap, type, new Date(), adSubTaskRecord);
            workOrderProcessCreateEventReqs.add(workOrderProcessCreateEventReq);
        }
        log.info("预约单状态变更事件，医生子工单事件信息：{}", JSON.toJSONString(workOrderProcessCreateEventReqs));
        if (CollectionUtils.isNotEmpty(workOrderProcessCreateEventReqs)) {
            batchSendWorkProcessCreateEvent(workOrderProcessCreateEventReqs);
        }
    }

    private void buildSubTaskRecordLog(List<AdSubTaskRecord> completeAdSubTaskRecords, CureReserveChangeMqMsg message) {
        List<AdSubTaskRecordLog> adSubTaskRecordLogs = new ArrayList<>();
        LocalDateTime localDateTime = LocalDateTime.now();
        Long workOrderId = 0L;
        for (AdSubTaskRecord adSubTaskRecord : completeAdSubTaskRecords) {
            adSubTaskRecord.setChangedBy(message.getUserId());
            adSubTaskRecord.setChangedAt(localDateTime);
            adSubTaskRecord.setOperatorId(message.getUserId());
            adSubTaskRecord.setOperatorRole(message.getRole());

            AdSubTaskRecordLog adSubTaskRecordLog = new AdSubTaskRecordLog();
            adSubTaskRecordLog.setTaskRecordId(adSubTaskRecord.getId());
            adSubTaskRecordLog.setBeforeConditionStatus(adSubTaskRecord.getConditionStatus());
            adSubTaskRecordLog.setAfterConditionStatus(adSubTaskRecord.getConditionStatus());
            adSubTaskRecordLog.setCreatedBy(message.getUserId());
            adSubTaskRecordLog.setCreatedAt(localDateTime);
            adSubTaskRecordLog.setChangedAt(localDateTime);
            adSubTaskRecordLog.setChangedBy(message.getUserId());
            adSubTaskRecordLog.setDelFlag(Boolean.FALSE);
            if (SubTaskStatusEnum.FINISHED_STR.getCode().equals(adSubTaskRecord.getTaskStatus())) {
                adSubTaskRecordLog.setOperatorContent(String.format(OperatorContentConstant.AUTO_COMPLETE, cn.hutool.core.date.DateUtil.formatDateTime(new Date()), com.drstrong.health.assistant.constants.WorkOrderConstant.SYSTEM));
            }
            adSubTaskRecordLog.setOperatorId(message.getUserId());
            adSubTaskRecordLog.setOperatorRole(message.getRole());
            adSubTaskRecordLogs.add(adSubTaskRecordLog);
            workOrderId = adSubTaskRecord.getWorkOrderId();
        }
        adSubTaskRecordService.updateBatchById(completeAdSubTaskRecords);
        adSubTaskRecordLogService.saveBatch(adSubTaskRecordLogs);
        try {
            Long userId = 0L;
            Integer role = 0;
            // 通过工单拿，对应子待办的任意一个的父工单ID去查
            WorkOrderInfoRespDto workOrderInfoRespDto = workOrderCenterFeignPlus.queryWorkOrderById(workOrderId);
            if (Objects.isNull(workOrderInfoRespDto)) {
                log.info("查询不到工单error, workOrderId:{}", workOrderId);
            } else {
                HealthExtraInfo healthExtraInfo = JSON.parseObject(workOrderInfoRespDto.getExtraInfo(), HealthExtraInfo.class);
                if (ObjectUtil.isNotNull(healthExtraInfo)) {
                    SimpleUcUserVO simpleUcUserVO = userFeignPlus.getSimpleUcUserInfoByEprId(healthExtraInfo.getErpSn());
                    if (ObjectUtil.isNotNull(simpleUcUserVO)) {
                        userId = simpleUcUserVO.getId();
                    }
                }
                if (Objects.equals(workOrderInfoRespDto.getType(), WorkOrderType.BD_REPLY.getCode())) {
                    role = AccountTypeEnum.ASSISTANT.getValue();
                } else if (Objects.equals(workOrderInfoRespDto.getType(), WorkOrderType.DA_FOLLOW.getCode())) {
                    role = AccountTypeEnum.DOCTOR_ASSISTANT.getValue();
                }
                // 同时对埋点的操作人作处理
                for (AdSubTaskRecordLog adSubTaskRecordLog : adSubTaskRecordLogs) {
                    adSubTaskRecordLog.setOperatorId(userId);
                    adSubTaskRecordLog.setOperatorRole(role);
                }
            }
            // 创建子待办埋点（自动完成）
            eventTraceSDK.preSaveBusinessEventRecord(new SubWorkOrderTraceEvent(), new SubWorkOrderTraceEventFactory(
                    SubWorkOrderEventTypeEnum.SUB_WORK_ORDER_AUTO_COMPLETE_EVENT,
                    completeAdSubTaskRecords,
                    adSubTaskRecordLogs,
                    null,
                    financeFeignPlus,
                    workOrderCenterFeignPlus,
                    workOrderQualityProofService,
                    cureFeignPlus,
                    imFeignPro,
                    imRemotePlus,
                    userId,
                    role
            ));
            // 创建处理痕迹埋点
            eventTraceSDK.preSaveBusinessEventRecord(new WorkOrderProcessTraceEvent(), new WorkOrderProcessTraceEventFactory(completeAdSubTaskRecords, null, cureFeignPlus, workOrderCenterFeignPlus, imFeignPro, phoneCallFeignPlus, smsInfoService, userId, role, LocalDateTime.now()));
        } catch (Exception e) {
            log.info("埋点有误, 未成功埋点, e:{}", JSON.toJSONString(e));
        }
    }


    private WorkOrderBuildContentDTO buildBdOrDaContent(AdSubTaskRecord adSubTaskRecord, FollowUpReminderSubTaskMqMsg message) {
        if (Objects.equals(message.getSubTaskBusinessType(), SubTaskBusinessTypeEnum.BD_CURE_RESERVE_ORDER.getCode())) {
            return buildBDFollowupRemindSubTaskContent(adSubTaskRecord, message);
        }
        if (Objects.equals(message.getSubTaskBusinessType(), SubTaskBusinessTypeEnum.DA_CURE_RESERVE_ORDER.getCode())) {
            return buildDAFollowupRemindSubTaskContent(adSubTaskRecord, message);
        }
        return null;
    }

    private WorkOrderBuildContentDTO buildBDFollowupRemindSubTaskContent(AdSubTaskRecord adSubTaskRecord, FollowUpReminderSubTaskMqMsg message) {
        log.info("复诊提醒bd-开始构造工单文案adSubTaskRecord:{} message:{}", adSubTaskRecord, message);
        try {
            String content = "";
            //医生
            if (Objects.equals(adSubTaskRecord.getParentTaskId(), 0L)) {
                String reminder = getDoctorInfo(Long.valueOf(adSubTaskRecord.getBusinessId())).getName();
                content = String.format(OperatorContentConstant.CONFIRM_FOLLOWUP_TIME_DOCTOR_TO_WORK_ORDER_FROM,
                        message.getOperatorName(),
                        reminder,
                        SubTaskOperatorEnum.getSubTaskOperatorByCode(message.getOperatorEnum()).getDescription()
                ) + buildVestigeMessage(adSubTaskRecord, message);
                log.info("复诊提醒bd-医生端构造工单文案reminder：{} content：{}", reminder, content);
            } else {
                PatientVO patientInfo = getPatientInfo(Long.valueOf(adSubTaskRecord.getRemarks()));
                log.info("复诊提醒bd-患者信息获取 ucPatientId:{} ,patientInfo：{}", Long.valueOf(adSubTaskRecord.getRemarks()), patientInfo);
                String reminder = patientInfo.getName() == null
                        ? patientInfo.getNickName() : patientInfo.getName();
                if (Objects.equals(message.getOperatorEnum(), SubTaskOperatorEnum.CONFIRM_AWARENESS.getCode())) {
                    content = String.format(OperatorContentConstant.CONFIRM_FOLLOWUP_TIME_PATIENT_TO_WORK_ORDER_FROM,
                            message.getOperatorName(),
                            reminder) + buildVestigeMessage(adSubTaskRecord, message);
                }
                if (Objects.equals(message.getOperatorEnum(), SubTaskOperatorEnum.CONFIRM_FOLLOWUP_TIME.getCode())) {
                    ReservedConfirmV2Request reservedConfirmRequest = JSONObject.parseObject(message.getSubTaskBusinessData(), ReservedConfirmV2Request.class);
                    buildReserveDate(reservedConfirmRequest);
                    String getDateMsg = Boolean.TRUE.equals(reservedConfirmRequest.getIsCancel()) ? OperatorContentConstant.CONFIRM_FOLLOWUP_TIME_IS_CANCEL_FROM :
                            cn.hutool.core.date.DateUtil.format(reservedConfirmRequest.getReserveDate(), OperatorContentConstant.CONFIRM_FOLLOWUP_TIME_DATE_FORMAT);

                    // 自定义日期格式，包括年、月、日和上午/下午
                    // 获取周几的中文表示
                    if (Objects.nonNull(reservedConfirmRequest.getReserveDate())) {
                        Calendar calendar = Calendar.getInstance();
                        calendar.setTime(reservedConfirmRequest.getReserveDate());
                        // 获取星期几，1=周日, 2=周一, ..., 7=周六
                        int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);
                        String weekDay = weekDays[dayOfWeek]; // 获取对应的中文表示
                        getDateMsg += " " + weekDay; // 添加周几
                    }

                    getDateMsg += " " + (YesNoEnum.isYes(reservedConfirmRequest.getReserveDateDetail()) ? OperatorContentConstant.CONFIRM_FOLLOWUP_TIME_DATE_MORNING
                            : OperatorContentConstant.CONFIRM_FOLLOWUP_TIME_DATE_AFTERNOON);

                    content = String.format(OperatorContentConstant.CONFIRM_FOLLOWUP_TIME_UPDATE_PATIENT_TO_WORK_ORDER_FROM,
                            message.getOperatorName(),
                            reminder,
                            getDateMsg) + buildVestigeMessage(adSubTaskRecord, message);
                }
                //无法联系
                if (Objects.equals(message.getOperatorEnum(), SubTaskOperatorEnum.CONFIRM_UNCONTACT.getCode())) {
                    content = String.format(OperatorContentConstant.CONFIRM_FOLLOWUP_TIME_PATIENT_UNCONTACT_TO_WORK_ORDER_FROM,
                            message.getOperatorName(),
                            reminder, SubTaskOperatorEnum.CONFIRM_UNCONTACT.getDescription()) + buildVestigeMessage(adSubTaskRecord, message);
                }
                // 确认已复诊(日志)
                if (Objects.equals(message.getOperatorEnum(), SubTaskOperatorEnum.CONFIRM_REVISITED.getCode())) {
                    content = String.format(OperatorContentConstant.CONFIRM_FOLLOWUP_TIME_PATIENT_REVISITED_TO_WORK_ORDER_FROM,
                            message.getOperatorName(), reminder, SubTaskOperatorEnum.CONFIRM_REVISITED.getDescription())
                            + buildVestigeMessage(adSubTaskRecord, message);
                }
                log.info("复诊提醒bd-患者端构造工单文案reminder：{} content：{}", reminder, content);
            }
            WorkOrderBuildContentDTO buildContentDTO = new WorkOrderBuildContentDTO();
            buildContentDTO.setProcessTitle(content);
            return buildContentDTO;
        } catch (Exception e) {
            log.error("复诊提醒bd-构造文案失败:{}", JSON.toJSONString(e));
            return null;
        }
    }

    private WorkOrderBuildContentDTO buildDAFollowupRemindSubTaskContent(AdSubTaskRecord adSubTaskRecord, FollowUpReminderSubTaskMqMsg message) {
        log.info("复诊提醒da-开始构造工单文案adSubTaskRecord:{} message:{}", adSubTaskRecord, message);
        try {
            String content = "";
            Integer operateAction;
            String processorName = "-";
            WorkOrderContentDTO workOrderContentDTO = new WorkOrderContentDTO();
            //医生
            if (Objects.equals(adSubTaskRecord.getParentTaskId(), 0L)) {
                String reminder = getDoctorInfo(Long.valueOf(adSubTaskRecord.getBusinessId())).getName();
                if (Objects.equals(adSubTaskRecord.getFinishFlag(), SubTaskFinishFlagEnum.AUTO.getCode())) {
                    content = String.format(OperatorContentConstant.CONFIRM_FOLLOWUP_TIME_AUTO_COMPLETE,
                            reminder + AccountTypeEnum.DOCTOR.getDescription());
                    operateAction = OperateActionEnum.AUTO_COMPLETE_SUB_WORK_ORDER.getCode();

                    log.info("复诊提醒da-医生端自动完成构造工单文案reminder：{} content：{} operateAction:{} processorName：{}", reminder, content, operateAction, processorName);
                } else {
                    content = String.format(OperatorContentConstant.CONFIRM_FOLLOWUP_TIME_MANUAL_COMPLETE,
                            reminder + AccountTypeEnum.DOCTOR.getDescription(),
                            SubTaskOperatorEnum.getSubTaskOperatorByCode(message.getOperatorEnum()).getDescription());
                    operateAction = OperateActionEnum.CLOSE_SUB_WORK_ORDER.getCode();
                    processorName = "健管-" + message.getOperatorName();
                    log.info("复诊提醒da-医生端手动完成构造工单文案reminder：{} content：{} operateAction：{} processorName：{}", reminder, content, operateAction, processorName);
                }

            } else {
                PatientVO patientInfo = getPatientInfo(Long.valueOf(adSubTaskRecord.getRemarks()));
                log.info("复诊提醒da-患者信息获取 ucPatientId:{} ,patientInfo：{}", Long.valueOf(adSubTaskRecord.getRemarks()), patientInfo);
                String reminder = patientInfo.getName() == null
                        ? patientInfo.getNickName() : patientInfo.getName();
                if (Objects.equals(adSubTaskRecord.getFinishFlag(), SubTaskFinishFlagEnum.AUTO.getCode())) {
                    content = String.format(OperatorContentConstant.CONFIRM_FOLLOWUP_TIME_AUTO_COMPLETE,
                            reminder + AccountTypeEnum.PATIENT.getDescription());
                    operateAction = OperateActionEnum.AUTO_COMPLETE_SUB_WORK_ORDER.getCode();
                    log.info("复诊提醒da-患者端自动完成构造工单文案reminder：{} content：{} operateAction:{} processorName：{}", reminder, content, operateAction, processorName);
                } else {
                    content = String.format(OperatorContentConstant.CONFIRM_FOLLOWUP_TIME_MANUAL_COMPLETE,
                            reminder + AccountTypeEnum.PATIENT.getDescription(),
                            SubTaskOperatorEnum.getSubTaskOperatorByCode(message.getOperatorEnum()).getDescription());
                    operateAction = OperateActionEnum.CLOSE_SUB_WORK_ORDER.getCode();
                    processorName = "健管-" + message.getOperatorName();
                    log.info("复诊提醒da-患者端手动完成构造工单文案reminder：{} content：{} operateAction：{} processorName：{}", reminder, content, operateAction, processorName);
                }
            }
            WorkOrderBuildContentDTO buildContentDTO = new WorkOrderBuildContentDTO();
            buildContentDTO.setProcessTitle(content);
            workOrderContentDTO.setDetail(content);
            workOrderContentDTO.setOperateTime(new Date());
            workOrderContentDTO.setOperateAccount("健管-" + message.getOperatorName());
            workOrderContentDTO.setOperateAction(operateAction);
            workOrderContentDTO.setProcessorName(processorName);
            buildContentDTO.setWorkOrderConstant(workOrderContentDTO);
            return buildContentDTO;
        } catch (Exception e) {
            log.error("复诊提醒da-构造文案失败:{}", JSON.toJSONString(e));
            return null;
        }

    }

    private String buildVestigeMessage(AdSubTaskRecord adSubTaskRecord, FollowUpReminderSubTaskMqMsg message) {
        log.info("复诊提醒构造痕迹adSubTaskRecord：{} message：{}", adSubTaskRecord, message);
        Integer vestigeFlag = null;
        if (Objects.nonNull(message.getTaskStatus()) && Objects.equals(message.getTaskStatus(), SubTaskStatusEnum.DOING_STR.getCode())) {
            if (Objects.equals(adSubTaskRecord.getParentTaskId(), 0L)) {
                // 医生沟通
                vestigeFlag = getFollowupRemindSubTaskVestigeFlag(adSubTaskRecord.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(),
                        null,
                        Long.valueOf(adSubTaskRecord.getBusinessId()),
                        message.getOperatorUcUserId());

            } else {
                // 患者
                // 获取主代办医生信息
                AdSubTaskRecord patientTask = adSubTaskRecordService.getById(adSubTaskRecord.getParentTaskId());
                if (Objects.isNull(patientTask)) {
                    return null;
                }
                vestigeFlag = getFollowupRemindSubTaskVestigeFlag(adSubTaskRecord.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(),
                        Long.valueOf(adSubTaskRecord.getRemarks()),
                        Long.valueOf(patientTask.getBusinessId()),
                        message.getOperatorUcUserId());
            }
        }
        log.info("复诊提醒构造痕迹vestige:{} adSubTaskRecord：{} message：{}", vestigeFlag, adSubTaskRecord, message);
        if (Objects.isNull(vestigeFlag)) {
            return "";
        }
        return String.format(OperatorContentConstant.CONFIRM_FOLLOWUP_TIME_CHAT_FROM, SubTaskVestigeFlagEnum.getSubTaskVestigeFlagByCode(vestigeFlag).getDescription());

    }

    private Integer getFollowupRemindSubTaskVestigeFlag(Long startTime, Long ucPatientId, Long ucDoctorId, Long ucId) {
        log.info("复诊提醒-查询私聊或虚拟电话startTime：{} ucPatientId：{} ucDoctorId：{} ucId：{}", startTime, ucPatientId, ucDoctorId, ucId);
        List<String> groupIds = new ArrayList<>();
        List<CdrVO> callList = new ArrayList<>();
        // 患者不存在，查医生私聊群
        if (Objects.isNull(ucPatientId)) {
            PatientGroupChatIdDTO dto = imFeignPro.getPatientGroupChatIdByGroupType(null, ucDoctorId, ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue());
            if (StringUtils.isNotBlank(dto.getDoctorGroupId())) {
                groupIds.add(dto.getDoctorGroupId());
            }

            //查询是否存在过虚拟电话
            callList = workOrderEventParent.findListByUcCallerIdAndUcCalleeIdOneWay(startTime, System.currentTimeMillis(), ucId, ucDoctorId, tccChatSeconds);
        } else {
            // 患者存在，患者私聊群
            PatientGroupChatIdDTO dto = imFeignPro.getPatientGroupChatIdByGroupType(ucPatientId, ucDoctorId, null);
            if (StringUtils.isNotBlank(dto.getPrivateGroupId())) {
                groupIds.add(dto.getPrivateGroupId());
            }
            //查询是否存在过虚拟电话
            callList = workOrderEventParent.findListByUcCallerIdAndUcCalleeIdOneWay(startTime, System.currentTimeMillis(), ucId, ucPatientId, tccChatSeconds);
        }
        if (CollectionUtils.isEmpty(groupIds)) {
            return null;
        }
        Integer chatType = ucPatientId != null ? ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue() : ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue();
        Boolean chatHistoryBetween = getChatHistoryBetween(startTime, System.currentTimeMillis(), ucId, groupIds, AccountTypeEnum.ASSISTANT.getValue(), chatType, ucPatientId, ucDoctorId);
        log.info("复诊提醒-查询工作痕迹callList：{} chatHistoryBetween：{}", callList, chatHistoryBetween);
        if (chatHistoryBetween) {
            return SubTaskVestigeFlagEnum.PRIVATE_CHAT.getCode();
        }
        if (CollectionUtils.isNotEmpty(callList)) {
            return SubTaskVestigeFlagEnum.VIRTUAL_PHONE.getCode();
        }
        return null;
    }

    public Boolean getChatHistoryBetween(Long timeFrom, Long timeTo, Long ucUserId, List<String> groupList, Integer userType, Integer chatType, Long ucPatientId, Long ucDoctorId) {
        if (CollectionUtil.isEmpty(groupList)) {
            return Boolean.FALSE;
        }

        ImChatRecordRequest imChatRecordRequest = new ImChatRecordRequest();
        imChatRecordRequest.setGroupIds(groupList);
        imChatRecordRequest.setStartTime(timeFrom);
        imChatRecordRequest.setEndTime(timeTo);

        CommonResponse<List<ChatRecordDTO>> commonResponse = imChatRecordApi.whetherUsersChatInGroupsInfosV2(imChatRecordRequest);
        List<ChatRecordDTO> chatRecordDTOS = Optional.ofNullable(commonResponse.getData()).orElseGet(ArrayList::new);

        String bdEmUserId = UserUtil.getEmUserId(ucUserId, userType);

        if (ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue().equals(chatType)) {
            return isChatBetweenUsers(chatRecordDTOS, bdEmUserId, UserUtil.getEmUserId(ucPatientId, AccountTypeEnum.PATIENT.getValue()));
        } else if (ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue().equals(chatType)) {
            return isChatBetweenUsers(chatRecordDTOS, bdEmUserId, UserUtil.getEmUserId(ucDoctorId, AccountTypeEnum.DOCTOR.getValue()));
        }
        return Boolean.FALSE;
    }

    private Boolean isChatBetweenUsers(List<ChatRecordDTO> chatRecordDTOS, String fromUserId, String toUserId) {
        ChatRecordDTO latestFromUser = chatRecordDTOS.stream()
                .filter(message -> fromUserId.equals(message.getFrom()))
                .min(Comparator.comparing(ChatRecordDTO::getTimestamp))
                .orElse(null);

        if (latestFromUser == null) {
            return Boolean.FALSE;
        }

        ChatRecordDTO latestToUser = chatRecordDTOS.stream()
                .filter(message -> toUserId.equals(message.getFrom()) && message.getTimestamp() > latestFromUser.getTimestamp())
                .min(Comparator.comparing(ChatRecordDTO::getTimestamp))
                .orElse(null);

        return latestToUser != null;
    }

    private void buildReserveDate(ReservedConfirmV2Request cureReserveConfirmRequest) throws ParseException {
        if (Objects.nonNull(cureReserveConfirmRequest.getReserveDateStr()) && Objects.isNull(cureReserveConfirmRequest.getReserveDate())) {
            cureReserveConfirmRequest.setReserveDate(cureReserveConfirmRequest.getReserveDateStr());
        }
        if (Objects.nonNull(cureReserveConfirmRequest.getReserveDate()) && Objects.nonNull(cureReserveConfirmRequest.getReserveDateDetail())) {
            if (Objects.equals(cureReserveConfirmRequest.getReserveDateDetail(), DaWarningTipConstant.MORNING_FLAG)) {
                SimpleDateFormat morStartDate = new SimpleDateFormat("yyyy-MM-dd 08:00:00");
                String morStartStr = morStartDate.format(cureReserveConfirmRequest.getReserveDate());
                cureReserveConfirmRequest.setReserveDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(morStartStr));
            } else if (Objects.equals(cureReserveConfirmRequest.getReserveDateDetail(), DaWarningTipConstant.AFTERNOON_FLAG)) {
                SimpleDateFormat aftStartDate = new SimpleDateFormat("yyyy-MM-dd 14:00:00");
                String aftStartStr = aftStartDate.format(cureReserveConfirmRequest.getReserveDate());
                cureReserveConfirmRequest.setReserveDate(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(aftStartStr));
            }
        }
    }

    @Override
    public void workOrderAutoComplete(WorkOrderAutoCompleteMqMsg message) {
        log.info("自动完成工单(BD或DA)处理消息：{}", message);
        //获取工单信息，判定是健管工单还是bd工单
        WorkOrderInfoRespDto workOrderDTO = workOrderCenterFeignPlus.queryWorkOrderById(message.getWorkOrderId());
        if (Objects.isNull(workOrderDTO)) {
            log.warn("自动完成工单(BD或DA)工单查询失败:{}", message.getWorkOrderId());
            return;
        }

        if (!Objects.equals(workOrderDTO.getBusinessType(), WorkOrderBusinessType.FOLLOWUP_REMINDER.getCode())) {
            log.warn("自动完成工单(BD或DA)工单类型不是复诊提醒:{} workOrderDTO：{}", message.getWorkOrderId(), workOrderDTO);
            return;
        }

        if (Objects.equals(workOrderDTO.getType(), WorkOrderType.BD_REPLY.getCode())) {
            CompleteEventReq req = new CompleteEventReq();
            req.setReason(WorkOrderConstant.AutoCompleteReason.FOLLOWUP_REMINDER_ALL_CHILDREN_FINISH);
            req.setEventName(WorkOrderEventType.COMPLETE_EVENT.getName());
            req.setRequestId(IdWorker.getId());
            req.setWorkOrderId(message.getWorkOrderId());
            log.info("调用中台接口自动完成复诊提醒工单(BD)，入参为：{}", req);
            workOrderCenterFeignClient.sendEventHandle((JSONObject) JSONObject.toJSON(req));
            //自动完成代办
            letaoTaskRemotePlus.complete(message.getWorkOrderId().toString());
        }
        if (Objects.equals(workOrderDTO.getType(), WorkOrderType.DA_FOLLOW.getCode())) {
            AutoCompleteEventReq completeEventReq = new AutoCompleteEventReq();
            completeEventReq.setReason(WorkOrderConstant.AutoCompleteReason.FOLLOWUP_REMINDER_ALL_CHILDREN_FINISH);
            completeEventReq.setTenantId(TenantIdEnum.STRONG_HEALTH.getCode());
            completeEventReq.setRequestId(IdWorker.getId());
            completeEventReq.setEventName(WorkOrderEventConst.AUTO_COMPLETE_EVENT);
            completeEventReq.setWorkOrderId(message.getWorkOrderId());
            log.info("调用中台接口自动完成复诊提醒工单(DA)，入参为：{}", completeEventReq);
            workOrderCenterFeignClient.sendEventHandle((JSONObject) JSONObject.toJSON(completeEventReq));
        }
    }

    private void dealDoctorMqMsg(PrivateChatWorkOrderMqMsg message) {
        String redisKey = RedisKeyGenerator.genPrivateChatDoctorSendMsgKey(message.getAssistantPatientGroupId());
        if (!haveDoctorMsgNoRecall(message)) {
            log.info("医生期间聊天记录都被撤回了 不生成私聊工单 message:{}", message);
            redisTemplate.delete(redisKey);
            return;
        }

        //判断工单是否存在
        QueryWorkOrderListReq queryListReq = new QueryWorkOrderListReq();
        queryListReq.setUcDoctorId(message.getUcDoctorId());
        queryListReq.setBusinessType(WorkOrderBusinessType.DOCTOR_PRIVATE_CHAT.getCode());
        queryListReq.setCreatedOnFrom(LocalDateTimeUtil.beginOfDay(LocalDateTime.now()));
        queryListReq.setType(WorkOrderType.DA_FOLLOW.getCode());
        queryListReq.setTenantId(DockingConstant.TENANT_ID);
        queryListReq.setLimit(1);
        log.info("dealDoctorMqMsg[]医生私聊工单查询是否存在query：{}", queryListReq);
        cn.strong.common.base.Result<List<WorkOrderInfoResp>> result = workOrderCenterFeignClient.queryList(queryListReq);
        if (result != null && Objects.equals(result.getCode(), 200) && CollectionUtils.isNotEmpty(result.getData())) {
            log.info("dealDoctorMqMsg[]医生私聊工单已存在，不再生成，message：{} result:{}", message, result.getData());
            return;
        }

        //发送医生私聊工单
        WorkOrderEventRequest req = new WorkOrderEventRequest();
        req.setEventName(WorkOrderEventConstant.DOCTOR_NO_REPLY_EVENT);
        req.setRequest(message);
        workOrderEventService.sendEventHandle(req);

        //清除缓存
        redisTemplate.delete(redisKey);
    }

    private void saveAdSubTaskRecordAndLog(List<AdSubTaskRecord> checkDaList, CureReserveChangeMqMsg message) {
        List<AdSubTaskRecordLog> adSubTaskRecordLogs = new ArrayList<>();
        final Long[] workOrderId = {0L};
        //更新子工单自动完成
        checkDaList.stream().forEach(i -> {
            AdSubTaskRecordLog adSubTaskRecordLog = new AdSubTaskRecordLog();
            adSubTaskRecordLog.setTaskRecordId(i.getId());
            adSubTaskRecordLog.setBeforeConditionStatus(i.getConditionStatus());
            adSubTaskRecordLog.setAfterConditionStatus(AdSubTaskRecordConditionStatusEnum.UN_KNOW_EDIT.getValue());
            if (SubTaskBusinessTypeEnum.BD_CURE_RESERVE_ORDER.getCode().equals(i.getBusinessType())) {
                adSubTaskRecordLog.setOperatorContent(Objects.equals(message.getChangeType(), CureReserveChangeTypeEnum.CANCEL.getCode()) ? OperatorContentConstant.NO_EFFECT : OperatorContentConstant.COMPLETE);
                i.setTaskStatus(Objects.equals(message.getChangeType(), CureReserveChangeTypeEnum.CANCEL.getCode()) ? SubTaskStatusEnum.NO_EFFECT_STR.getCode() : SubTaskStatusEnum.FINISHED_STR.getCode());
            } else {
                adSubTaskRecordLog.setOperatorContent(Objects.equals(message.getChangeType(), CureReserveChangeTypeEnum.CANCEL.getCode()) ? OperatorContentConstant.CURE_CHANGE_CANCEL : OperatorContentConstant.CURE_CHANGE_WRITE_OFF);
                i.setTaskStatus(SubTaskStatusEnum.FINISHED_STR.getCode());
            }
            adSubTaskRecordLog.setOperatorId(message.getUserId());
            adSubTaskRecordLog.setOperatorRole(message.getRole());
            adSubTaskRecordLog.setCreatedBy(message.getUserId());
            LocalDateTime now = LocalDateTime.now();
            adSubTaskRecordLog.setCreatedAt(now);
            adSubTaskRecordLog.setChangedAt(now);
            adSubTaskRecordLog.setChangedBy(message.getUserId());
            adSubTaskRecordLogs.add(adSubTaskRecordLog);

            i.setFinishFlag(SubTaskFinishFlagEnum.AUTO.getCode());
            i.setConditionStatus(AdSubTaskRecordConditionStatusEnum.UN_KNOW_EDIT.getValue());
            i.setChangedAt(now);
            i.setChangedBy(message.getUserId());
            i.setOperatorId(message.getUserId());
            i.setOperatorRole(message.getRole());
            workOrderId[0] = i.getWorkOrderId();
        });
        log.info("预约单状态变更事件更新复诊提醒工单checkDaList：{} adSubTaskRecordLogs：{}", checkDaList, adSubTaskRecordLogs);
        adSubTaskRecordService.updateBatchById(checkDaList);
        adSubTaskRecordLogService.saveBatch(adSubTaskRecordLogs);
        try {
            Long userId = 0L;
            Integer role = 0;
            // 通过工单拿，对应子待办的任意一个的父工单ID去查
            WorkOrderInfoRespDto workOrderInfoRespDto = workOrderCenterFeignPlus.queryWorkOrderById(workOrderId[0]);
            if (Objects.isNull(workOrderInfoRespDto)) {
                log.info("查询不到工单error, workOrderId:{}", workOrderId[0]);
            } else {
                HealthExtraInfo healthExtraInfo = JSON.parseObject(workOrderInfoRespDto.getExtraInfo(), HealthExtraInfo.class);
                if (ObjectUtil.isNotNull(healthExtraInfo)) {
                    SimpleUcUserVO simpleUcUserVO = userFeignPlus.getSimpleUcUserInfoByEprId(healthExtraInfo.getErpSn());
                    if (ObjectUtil.isNotNull(simpleUcUserVO)) {
                        userId = simpleUcUserVO.getId();
                    }
                }
                if (Objects.equals(workOrderInfoRespDto.getType(), WorkOrderType.BD_REPLY.getCode())) {
                    role = AccountTypeEnum.ASSISTANT.getValue();
                } else if (Objects.equals(workOrderInfoRespDto.getType(), WorkOrderType.DA_FOLLOW.getCode())) {
                    role = AccountTypeEnum.DOCTOR_ASSISTANT.getValue();
                }
                // 同时对埋点的操作人作处理
                for (AdSubTaskRecordLog adSubTaskRecordLog : adSubTaskRecordLogs) {
                    adSubTaskRecordLog.setOperatorId(userId);
                    adSubTaskRecordLog.setOperatorRole(role);
                }
            }
            // 创建子待办埋点（自动完成）
            eventTraceSDK.preSaveBusinessEventRecord(new SubWorkOrderTraceEvent(), new SubWorkOrderTraceEventFactory(
                    SubWorkOrderEventTypeEnum.SUB_WORK_ORDER_AUTO_COMPLETE_EVENT,
                    checkDaList,
                    adSubTaskRecordLogs,
                    null,
                    financeFeignPlus,
                    workOrderCenterFeignPlus,
                    workOrderQualityProofService,
                    cureFeignPlus,
                    imFeignPro,
                    imRemotePlus,
                    userId,
                    role
            ));
            // 创建处理痕迹埋点
            eventTraceSDK.preSaveBusinessEventRecord(new WorkOrderProcessTraceEvent(), new WorkOrderProcessTraceEventFactory(checkDaList, null, cureFeignPlus, workOrderCenterFeignPlus, imFeignPro, phoneCallFeignPlus, smsInfoService, userId, role, LocalDateTime.now()));
        } catch (Exception e) {
            log.info("埋点有误, 未成功埋点, e:{}", JSON.toJSONString(e));
        }
    }

    private void buildWorkOrderProcessForCure(List<AdSubTaskRecord> checkDaList, CureReserveChangeMqMsg message) {
        for (AdSubTaskRecord record : checkDaList) {
            WorkOrderBuildContentDTO buildContentDTO = buildCureDaOrBdContent(record, message);
            if (Objects.isNull(buildContentDTO) || StringUtils.isBlank(buildContentDTO.getProcessTitle())) {
                log.warn("核销或取消构造工单文案为空：{}", message);
                return;
            }
            //发送日志记录
            WorkOrderProcessCreateEventReq req = new WorkOrderProcessCreateEventReq();
            req.setEventName(WorkOrderEventType.WORK_ORDER_PROCESS_CREATE_EVENT.getName());
            req.setRequestId(IdWorker.getId());
            req.setWorkOrderId(record.getWorkOrderId());
            req.setProcessTitle(buildContentDTO.getProcessTitle());
            if (Objects.nonNull(buildContentDTO.getWorkOrderConstant())) {
                WorkOrderContent content = new WorkOrderContent();
                BeanUtils.copyProperties(buildContentDTO.getWorkOrderConstant(), content);
                req.setContent(content);
            }
            log.info("核销或取消调用中台接口发送日志记录，入参为：{}", JSONObject.toJSON(req));
            workOrderCenterFeignClient.sendEventHandle((JSONObject) JSONObject.toJSON(req));
        }
    }

    private WorkOrderBuildContentDTO buildCureDaOrBdContent(AdSubTaskRecord record, CureReserveChangeMqMsg message) {
        if (Objects.equals(record.getBusinessType(), SubTaskBusinessTypeEnum.BD_CURE_RESERVE_ORDER.getCode())) {
            return buildCureBdWorkOrderContent(record, message);
        }
        if (Objects.equals(record.getBusinessType(), SubTaskBusinessTypeEnum.DA_CURE_RESERVE_ORDER.getCode())) {
            return buildCureDaWorkOrderContent(record, message);
        }
        return null;
    }

    private WorkOrderBuildContentDTO buildCureBdWorkOrderContent(AdSubTaskRecord record, CureReserveChangeMqMsg message) {
        String content = "";
        String format = Objects.equals(message.getChangeType(), CureReserveChangeTypeEnum.CANCEL.getCode()) ? OperatorContentConstant.SUB_BD_AUTO_INVALID : OperatorContentConstant.SUB_BD_AUTO_COMPLETE;
        //医生
        if (Objects.equals(record.getParentTaskId(), 0L)) {
            String reminder = getDoctorInfo(Long.valueOf(record.getBusinessId())).getName();
            content = String.format(format,
                    reminder + "医生",
                    Objects.equals(message.getChangeType(), CureReserveChangeTypeEnum.CANCEL.getCode()) ? OperatorContentConstant.CURE_CHANGE_CANCEL : OperatorContentConstant.CURE_CHANGE_WRITE_OFF);
            log.info("预约单状态变更事件,bd端医生构造工单文案reminder：{} content：{}", reminder, content);
        } else {
            //患者
            PatientVO patientInfo = getPatientInfo(Long.valueOf(record.getRemarks()));
            String reminder = patientInfo.getName() == null
                    ? patientInfo.getNickName() : patientInfo.getName();
            content = String.format(format,
                    reminder + "患者",
                    Objects.equals(message.getChangeType(), CureReserveChangeTypeEnum.CANCEL.getCode()) ? OperatorContentConstant.CURE_CHANGE_CANCEL : OperatorContentConstant.CURE_CHANGE_WRITE_OFF);
            log.info("预约单状态变更事件,bd端患者构造工单文案reminder：{} content：{}", reminder, content);
        }
        WorkOrderBuildContentDTO buildContentDTO = new WorkOrderBuildContentDTO();
        buildContentDTO.setProcessTitle(content);
        return buildContentDTO;
    }

    private WorkOrderBuildContentDTO buildCureDaWorkOrderContent(AdSubTaskRecord record, CureReserveChangeMqMsg message) {
        String content = "";
        //医生
        if (Objects.equals(record.getParentTaskId(), 0L)) {
            String reminder = getDoctorInfo(Long.valueOf(record.getBusinessId())).getName();
            content = String.format(OperatorContentConstant.CURE_DA_CONTENT,
                    reminder + "医生",
                    Objects.equals(message.getChangeType(), CureReserveChangeTypeEnum.CANCEL.getCode()) ? OperatorContentConstant.CURE_CHANGE_CANCEL : OperatorContentConstant.CURE_CHANGE_WRITE_OFF);
            log.info("预约单状态变更事件,da端医生构造工单文案reminder：{} content：{}", reminder, content);
        } else {
            //患者
            PatientVO patientInfo = getPatientInfo(Long.valueOf(record.getRemarks()));
            String reminder = patientInfo.getName() == null
                    ? patientInfo.getNickName() : patientInfo.getName();
            content = String.format(OperatorContentConstant.CURE_DA_CONTENT,
                    reminder + "患者",
                    Objects.equals(message.getChangeType(), CureReserveChangeTypeEnum.CANCEL.getCode()) ? OperatorContentConstant.CURE_CHANGE_CANCEL : OperatorContentConstant.CURE_CHANGE_WRITE_OFF);
            log.info("预约单状态变更事件,da端患者构造工单文案reminder：{} content：{}", reminder, content);
        }
        WorkOrderBuildContentDTO buildContentDTO = new WorkOrderBuildContentDTO();
        WorkOrderContentDTO workOrderContentDTO = new WorkOrderContentDTO();
        workOrderContentDTO.setDetail(content);
        workOrderContentDTO.setOperateTime(new Date());
        workOrderContentDTO.setOperateAccount("系统");
        workOrderContentDTO.setOperateAction(OperateActionEnum.AUTO_COMPLETE_SUB_WORK_ORDER.getCode());
        workOrderContentDTO.setProcessorName("-");
        buildContentDTO.setWorkOrderConstant(workOrderContentDTO);
        buildContentDTO.setProcessTitle(content);
        return buildContentDTO;
    }

    /**
     * 售后取消失效事件
     *
     * @param message
     */
    @Override
    public void postSaleOrderInvalidEvent(PostsaleOrderInvalidEventMqMsg message) {
        WorkOrderEventRequest<PostsaleOrderInvalidEventMqMsg> request = new WorkOrderEventRequest<>();
        request.setEventName(WorkOrderEventConstant.REFUND_INVALID_EVENT);
        request.setRequest(message);
        workOrderEventService.sendEventHandle(request);
    }

    /**
     * 复诊提醒bd工单创建
     *
     * @param message
     */
    @Override
    public void sendNewFollowUpReminderTomorrowWorkOrder(FollowUpReminderBdWorkOrderMqMsg message) {
        workOrderService.sendNewFollowUpReminderTomorrowWorkOrder(message);
    }

    @Override
    public void createRequireFollowWorkOrder(RequireFollowWorkOrderMqMsg message) {
        workOrderService.createRequireFollowWorkOrder(message);
    }

    /**
     * 校验患者有无说话 -> 未说话生成导诊工单
     *
     * @param message
     */
    @Override
    public void patientGuideDelayCheckIM(PatientGuideDelayCheckIMMqMsg message) {
        if (Objects.isNull(message) || Objects.isNull(message.getGroupId()) || Objects.isNull(message.getPatientUcId())) {
            return;
        }
        //校验患者在导诊群是否说话
        List<ChatRecordDTO> chatRecordDTOS = imFeignPro.whetherUsersChatInGroupsInfos(Lists.newArrayList(message.getGroupId()), message.getPatientUcId(), AccountTypeEnum.PATIENT.getValue(), message.getCreateTime(), System.currentTimeMillis(), null, null);
        if (CollectionUtil.isNotEmpty(chatRecordDTOS)) {
            return;
        }
        MedicalGuideRecordEntity medicalGuideRecordEntity = medicalGuideRecordService.getByUcPatientId(message.getPatientUcId());
        if (Objects.isNull(medicalGuideRecordEntity)) {
            log.warn("当前患者的导诊记录为空");
            return;
        }
        if (Objects.nonNull(medicalGuideRecordEntity.getWorkOrderId()) && medicalGuideRecordEntity.getWorkOrderId() > 0L) {
            log.warn("当前已经生成导诊咨询工单");
            return;
        }
        //是否绑定医生
        if (Objects.nonNull(medicalGuideRecordEntity.getUcDoctorId()) && medicalGuideRecordEntity.getUcDoctorId() > 0L) {
            log.warn("患者已绑定医生");
            return;
        }
        WorkOrderEventRequest request = new WorkOrderEventRequest();
        GuideConsultCreateEventMqMsg guideConsultCreateEventMqMsg = GuideConsultCreateEventMqMsg.builder()
                .ucPatientId(message.getPatientUcId())
                .guideConsultGroupId(message.getGroupId())
                .triggerType(GuideWorkOrderTriggerTypeEnum.NO_REPLY.getCode())
                .userSource(medicalGuideRecordEntity.getUserSource())
                .build();
        request.setRequest(guideConsultCreateEventMqMsg);
        request.setEventName(WorkOrderEventConstant.GUIDE_CONSULT_CREATE_EVENT);
        String workOrderId = workOrderEventService.sendEventHandle(request);
        log.info("检测到患者在导诊群内五分钟未说话,生成导诊工单,message:{},request:{},workOrderId:{}", JSON.toJSONString(message), JSON.toJSONString(request), workOrderId);
        Map<String, Object> content = Maps.newHashMap();
        content.put("msg", "人工助手正在来的路上，请稍等");
        content.put("toPatient", "人工助手正在来的路上，请稍等");
        content.put("toDa", "人工助手正在来的路上，请稍等");
        imServiceApi.sendCustomMessageToGroupByDoctorAssistant(medicalGuideRecordEntity.getGroupId(), MsgTypeEnum.BD_COMING_GUIDE.getBusinessType().toString(), content);
        //更新患者导诊记录
        LambdaUpdateWrapper<MedicalGuideRecordEntity> updateWrapper = new LambdaUpdateWrapper<MedicalGuideRecordEntity>().eq(MedicalGuideRecordEntity::getUcPatientId, message.getPatientUcId())
                .eq(MedicalGuideRecordEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .set(StrUtil.isNotBlank(workOrderId), MedicalGuideRecordEntity::getWorkOrderId, workOrderId)
                .set(MedicalGuideRecordEntity::getCooperationType, GuideCooperationTypeEnum.MANUAL_SERVICE.getCode())
                .set(MedicalGuideRecordEntity::getTriggerType, GuideWorkOrderTriggerTypeEnum.NO_REPLY.getCode())
                .set(MedicalGuideRecordEntity::getChangedAt, LocalDateTime.now());
        medicalGuideRecordService.update(updateWrapper);
        //数据埋点
        if (StrUtil.isNotBlank(workOrderId)) {
            PatientGuideTraceEventReq patientGuideTraceEventReq = PatientGuideTraceEventReq.builder()
                    .ucPatientId(medicalGuideRecordEntity.getUcPatientId())
                    .eventType(PatientGuideTraceEventTypeEnum.NO_REPLY.getValue())
                    .bussinessType(PatientGuideTraceEventTypeEnum.NO_REPLY.getValue())
                    .bussinessId(workOrderId)
                    .build();
            eventTraceSDK.preSaveBusinessEventRecord(new PatientGuideTraceEvent(), new PatientGuideTraceEventRecordFactory(patientGuideTraceEventReq, medicalGuideRecordEntity));
        }
    }

    @Override
    public void sendRequireFollowMessage(RequireFollowSendPartitionMqMsg message) {
        workOrderService.sendRequireFollowMessage(message);
    }

    /**
     * 虚拟电话回调通知
     *
     * @param message
     */
    @Override
    public void callRecordCallBack(CallRecordMqMsg message) {
        workOrderUserTagService.handleSinforCallRecord(message);
    }

    @Override
    public void postSaleOrderCurativeEffectInvalidEvent(PostsaleOrderCurativeeffectInvalidEventMqMsg message) {
        //增加幂等
        String redisKey = RedisKeyGenerator.postSaleOrderCurativeEffectInvalidEventKey(message.getOrderSn());
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "allocateOneWorkOrder", 5, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.error("正在处理疗效跟踪/反馈卡片/工单失效", message.getOrderSn());
            return;
        }
        log.info("疗效跟踪反馈卡片工单失效-入参：{}", JSON.toJSONString(message));
        //疗效跟踪/反馈卡片失效并返回医患用药计划id
        FollowupPlanCardInvalidDTO followupPlanCardInvalidDTO = new FollowupPlanCardInvalidDTO();
        followupPlanCardInvalidDTO.setSerialNumbers(new ArrayList<>(message.getSerialNumberList()));
        followupPlanCardInvalidDTO.setChangeAt(message.getChangeAt());
        List<FollowPlanPlanCardDTO> followPlanPlanCardDTOS = followFeignPlus.dealCurativeEffectCardInvalid(followupPlanCardInvalidDTO);
        log.info("疗效跟踪反馈卡片工单失效-卡片失效结果：{}", JSON.toJSONString(followPlanPlanCardDTOS));
        //疗效跟踪工单处理
        dealCurationEffectOrder(followPlanPlanCardDTOS);
        //疗效跟踪/反馈工单获取
        dealCurationEffectFeedBackOrder(message);
        // 处理【疗效跟踪 / 疗效反馈】患者待办
        dealEfficacyPatientBacklog(followPlanPlanCardDTOS);
    }

    private void dealEfficacyPatientBacklog(List<FollowPlanPlanCardDTO> followPlanPlanCardDTOS) {
        followPlanPlanCardDTOS.forEach(followPlanPlanCardDTO -> {
            if (ObjectUtil.equals(FlowCardTypeEnum.EFFICACY_TRACKING.getValue(), followPlanPlanCardDTO.getCardType())) {
                // 疗效跟踪
                patientBacklogHandler.sendCompleteOrInvalidPatientBacklogMq(PatientBacklogBusinessTypeEnum.EFFICACY_FOLLOWUP.getValue(),
                        PatientBacklogOperationEnum.EXPIRE_EFFICACY_FOLLOWUP.getValue(), String.valueOf(followPlanPlanCardDTO.getId()));
            } else if (ObjectUtil.equals(FlowCardTypeEnum.THERAPEUTIC_FEEDBACK.getValue(), followPlanPlanCardDTO.getCardType())) {
                // 疗效反馈
                patientBacklogHandler.sendCompleteOrInvalidPatientBacklogMq(PatientBacklogBusinessTypeEnum.EFFICACY_FEEDBACK.getValue(),
                        PatientBacklogOperationEnum.EXPIRE_EFFICACY_FEEDBACK.getValue(), String.valueOf(followPlanPlanCardDTO.getId()));
            }
        });
    }

    private void dealCurationEffectFeedBackOrder(PostsaleOrderCurativeeffectInvalidEventMqMsg message) {
        if (CollectionUtil.isEmpty(message.getRecommIds())) {
            return;
        }
        WorkOrderInfoQueryReq workOrderInfoQueryReq = new WorkOrderInfoQueryReq();
        workOrderInfoQueryReq.setPrescriptionIds(message.getRecommIds());
        workOrderInfoQueryReq.setBusinessType(WorkOrderBusinessType.FOLLOWING_FEEDBACK.getCode());
        workOrderInfoQueryReq.setType(WorkOrderType.DA_FOLLOW.getCode());
        workOrderInfoQueryReq.setStateList(Arrays.asList(WorkOrderState.TO_BE_ALLOCATE.getCode(), WorkOrderState.PENDING.getCode(), WorkOrderState.DOING.getCode()));
        List<WorkOrderInfoRespDto> workOrderInfoRespDtos = workOrderCenterFeignPlus.queryWorkOrder(workOrderInfoQueryReq);
        //疗效反馈工单失效
        if (CollectionUtil.isNotEmpty(workOrderInfoRespDtos)) {
            batchDealInvalidOrder(workOrderInfoRespDtos, com.drstrong.health.assistant.constants.WorkOrderConstant.WORKORDER_INVALID_REASON);
        }
    }

    private void dealCurationEffectOrder(List<FollowPlanPlanCardDTO> followPlanPlanCardDTOS) {
        if (CollectionUtil.isEmpty(followPlanPlanCardDTOS)) {
            return;
        }
        Set<String> medicationScheduleIdSet = followPlanPlanCardDTOS.stream().map(planCard -> {
            return String.valueOf(planCard.getMedicationScheduleId());
        }).collect(Collectors.toSet());
        List<Long> ucDoctorIdList = followPlanPlanCardDTOS.stream().map(FollowPlanPlanCardDTO::getUcDoctorId).collect(Collectors.toList());
        List<Long> ucPatientList = followPlanPlanCardDTOS.stream().map(FollowPlanPlanCardDTO::getUcPatientId).collect(Collectors.toList());
        WorkOrderInfoQueryReq workOrderInfoQueryReq = new WorkOrderInfoQueryReq();
        workOrderInfoQueryReq.setUcDoctorIdList(ucDoctorIdList);
        workOrderInfoQueryReq.setUcPatientIdList(ucPatientList);
        workOrderInfoQueryReq.setPatientMedicationScheduleIds(medicationScheduleIdSet);
        workOrderInfoQueryReq.setBusinessType(WorkOrderBusinessType.EFFECTIVENESS_TRACK.getCode());
        workOrderInfoQueryReq.setType(WorkOrderType.DA_FOLLOW.getCode());
        workOrderInfoQueryReq.setStateList(Arrays.asList(WorkOrderState.TO_BE_ALLOCATE.getCode(), WorkOrderState.PENDING.getCode(), WorkOrderState.DOING.getCode()));
        List<WorkOrderInfoRespDto> workOrderInfoRespDtos = workOrderCenterFeignPlus.queryWorkOrder(workOrderInfoQueryReq);
        //疗效跟踪工单失效
        if (CollectionUtil.isNotEmpty(workOrderInfoRespDtos)) {
            batchDealInvalidOrder(workOrderInfoRespDtos, com.drstrong.health.assistant.constants.WorkOrderConstant.WORKORDER_INVALID_REASON);
        }
    }

    private void batchDealInvalidOrder(List<WorkOrderInfoRespDto> workOrderInfoRespDtos, String reason) {
        Set<Long> orderIdSet = workOrderInfoRespDtos.stream().map(WorkOrderInfoRespDto::getId).collect(Collectors.toSet());
        List<List<Long>> partition = Lists.partition(new ArrayList<>(orderIdSet), batchCount);
        for (List<Long> ids : partition) {
            BizInvalidReq bizInvalidReq = new BizInvalidReq();
            bizInvalidReq.setInvalidList(buildInvalid(ids));
            bizInvalidReq.setRequestId(IdWorker.getId());
            bizInvalidReq.setEventType(WorkOrderEventType.BIZ_INVALID_EVENT_V2.getCode());
            bizInvalidReq.setContent(buildInvalidContent(reason));
            bizInvalidReq.setEventName(WorkOrderEventConst.BIZ_INVALID_EVENT_V2);
            bizInvalidReq.setSecondState(SecondStateEnum.CONDITION_INVALID.getCode());
            workOrderCenterFeignClient.sendEventHandle((JSONObject) JSONObject.toJSON(bizInvalidReq));
        }
    }

    @Override
    public void followingFeedbackCreate(FollowingFeedbackCreateMqMsg message) {
        log.info("生成疗效反馈工单处理消息：{}", message);
        // 失效疗效跟踪工单
        invalidEffectivenessTrack(message);
        //患者选择无效时，直接生成疗效反馈工单
        WorkOrderEventRequest req = new WorkOrderEventRequest();
        req.setEventName(WorkOrderEventConstant.FOLLOWING_FEEDBACK_CREATE_EVENT);
        req.setRequest(message);
        String workOrderId = workOrderEventService.sendEventHandle(req);
        //follow_up_plan_card 这个表的relation_business_id填充
        updateRelationBusinessId(message, workOrderId);
    }

    private void invalidEffectivenessTrack(FollowingFeedbackCreateMqMsg message) {
        WorkOrderInfoQueryReq workOrderInfoQueryReq = new WorkOrderInfoQueryReq();
        workOrderInfoQueryReq.setUcDoctorId(message.getUcDoctorId());
        workOrderInfoQueryReq.setUcPatientId(message.getUcPatientId());
        workOrderInfoQueryReq.setBusinessType(WorkOrderBusinessType.EFFECTIVENESS_TRACK.getCode());
        workOrderInfoQueryReq.setType(WorkOrderType.DA_FOLLOW.getCode());
        workOrderInfoQueryReq.setStateList(Arrays.asList(WorkOrderState.TO_BE_ALLOCATE.getCode(), WorkOrderState.PENDING.getCode(), WorkOrderState.DOING.getCode()));
        List<WorkOrderInfoRespDto> workOrderInfoRespDtos = workOrderCenterFeignPlus.queryWorkOrder(workOrderInfoQueryReq);
        List<Long> ids = workOrderInfoRespDtos.stream().map(WorkOrderInfoRespDto::getId).collect(Collectors.toList());
        log.info("生成疗效反馈工单，失效疗效反馈工单：{}", JSONObject.toJSONString(ids));
        if (CollectionUtil.isNotEmpty(workOrderInfoRespDtos)) {
            batchDealInvalidOrder(workOrderInfoRespDtos, com.drstrong.health.assistant.constants.WorkOrderConstant.WORKORDER_INVALID_EFFECTIVENESS_TRACK);
        }
    }

    @Override
    public void patientBindDoctor(PatientBindDoctorMqMsg message) {
        if (Objects.isNull(message.getUcPatientId()) || Objects.isNull(message.getUcDoctorId())) {
            return;
        }
        MedicalGuideRecordEntity medicalGuideRecordEntity = medicalGuideRecordService.getByUcPatientId(message.getUcPatientId());
        if (Objects.isNull(medicalGuideRecordEntity)) {
            return;
        }
        if (Objects.nonNull(medicalGuideRecordEntity) && medicalGuideRecordEntity.getWorkOrderId() > 0) {
            QueryWorkOrderListReq req = new QueryWorkOrderListReq();
            //req.setStates(Sets.newHashSet(WorkOrderStateTypeEnum.DOING.getCode()));
            req.setBusinessTypes(Sets.newHashSet(WorkOrderBusinessTypeEnum.GUIDE_CONSULT.getCode()));
            LinkedHashMap<String, SortedPageRequest.Direction> sortMap = Maps.newLinkedHashMap();
            sortMap.put("id", SortedPageRequest.Direction.DESC);
            req.setSortMap(sortMap);
            req.setUcPatientId(medicalGuideRecordEntity.getUcPatientId());
            List<WorkOrderInfoResp> workOrderInfoRespList = workOrderCenterFeignPlus.queryList(req);
            if (CollectionUtils.isNotEmpty(workOrderInfoRespList)) {
                WorkOrderInfoResp workOrderDTO = workOrderInfoRespList.iterator().next();
                if (Objects.nonNull(workOrderDTO) && ObjectUtil.equals(workOrderDTO.getState(), WorkOrderStateTypeEnum.DOING.getCode())) {
                    HealthExtraInfo extraInfo = parseExtraInfoJson(workOrderDTO.getExtraInfo());
                    DaDoctorAssistantVO daDoctorAssistantVO = daDoctorAssistantFacade.selectByErpId(extraInfo.getErpSn()).getData();
                    //监管加入三方群
                    PatientGroupChatIdDTO patientGroupChatIdDTO = imServiceApi.getPatientGroupChatId(medicalGuideRecordEntity.getUcPatientId(), message.getUcDoctorId()).getData();
                    if (ObjectUtil.isNotNull(patientGroupChatIdDTO)) {
                        DaJoinGroupDTO daJoinGroupDTO = new DaJoinGroupDTO().setGroupId(patientGroupChatIdDTO.getGroupId())
                                .setUcUserId(daDoctorAssistantVO.getUcUserId())
                                .setUsername(daDoctorAssistantVO.getRealName())
                                .setHeadUrl(defaultDaHeadUrl);
                        imServiceApi.joinAndGetMemberInfo(daJoinGroupDTO);
                    }
                }
                if (Objects.nonNull(workOrderDTO) && ObjectUtil.equals(workOrderDTO.getState(), WorkOrderStateTypeEnum.FINISHED.getCode())) {
                    QueryWorkOrderListReq req1 = new QueryWorkOrderListReq();
                    req1.setStates(Sets.newHashSet(WorkOrderStateTypeEnum.DOING.getCode()));
                    req1.setBusinessTypes(Sets.newHashSet(WorkOrderBusinessTypeEnum.REQUIREMENT_TRACKING.getCode()));
                    LinkedHashMap<String, SortedPageRequest.Direction> sort = Maps.newLinkedHashMap();
                    sort.put("id", SortedPageRequest.Direction.DESC);
                    req1.setSortMap(sortMap);
                    req1.setUcPatientId(medicalGuideRecordEntity.getUcPatientId());
                    List<WorkOrderInfoResp> respList = workOrderCenterFeignPlus.queryList(req1);
                    if (CollectionUtils.isNotEmpty(respList)) {
                        for (WorkOrderInfoResp workOrderInfoResp : respList) {
                            HealthExtraInfo extraInfo = parseExtraInfoJson(workOrderInfoResp.getExtraInfo());
                            DaDoctorAssistantVO daDoctorAssistantVO = daDoctorAssistantFacade.selectByErpId(extraInfo.getErpSn()).getData();
                            //监管加入三方群
                            PatientGroupChatIdDTO patientGroupChatIdDTO = imServiceApi.getPatientGroupChatId(medicalGuideRecordEntity.getUcPatientId(), message.getUcDoctorId()).getData();
                            if (ObjectUtil.isNotNull(patientGroupChatIdDTO)) {
                                DaJoinGroupDTO daJoinGroupDTO = new DaJoinGroupDTO().setGroupId(patientGroupChatIdDTO.getGroupId())
                                        .setUcUserId(daDoctorAssistantVO.getUcUserId())
                                        .setUsername(daDoctorAssistantVO.getRealName())
                                        .setHeadUrl(defaultDaHeadUrl);
                                imServiceApi.joinAndGetMemberInfo(daJoinGroupDTO);
                            }
                        }
                    }
                }
            }
        }
        //数据埋点
        PatientGuideTraceEventReq patientGuideTraceEventReq = PatientGuideTraceEventReq.builder()
                .ucPatientId(message.getUcPatientId())
                .eventType(PatientGuideTraceEventTypeEnum.BIND_DOCTOR.getValue())
                .bussinessType(PatientGuideTraceEventTypeEnum.BIND_DOCTOR.getValue())
                .bussinessId(message.getUcDoctorId().toString())
                .ucDoctrorId(message.getUcDoctorId())
                .bindSource(message.getBindSource())
                .build();
        if (Objects.nonNull(message.getDateTimeNow())) {
            LocalDateTime toLocalDateTime = message.getDateTimeNow().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
            patientGuideTraceEventReq.setLocalDateTimeNow(toLocalDateTime);
        }
        eventTraceSDK.preSaveBusinessEventRecord(new PatientGuideTraceEvent(), new PatientGuideTraceEventRecordFactory(patientGuideTraceEventReq, medicalGuideRecordEntity));
        if (medicalGuideRecordEntity.getUcDoctorId() > 0L) {
            return;
        }
        medicalGuideRecordService.savePatientBindDoctor(message.getUcPatientId(), message.getUcDoctorId());
        DoctorVO doctorVO = doctorFacade.selectByUcUserId(message.getUcDoctorId()).getData();
        Map<String, Object> map = new HashMap<>();
        map.put("content", MsgTypeEnum.PATIENT_BIND_DOCTOR_NEW.getDesc());
        map.put("toPatient", MsgTypeEnum.PATIENT_BIND_DOCTOR_NEW.getDesc());
        map.put("toPatientLinkMsg", "发起问诊");
        map.put("toDa", "患者绑定医生成功，");
        map.put("toDaLinkMsg", "查看绑定的医生");
        map.put("ucDoctorId", doctorVO.getUcUserId());
        map.put("doctorId", doctorVO.getId());
        map.put("doctorName", doctorVO.getName());
        PatientGroupChatIdDTO groupChatIdDTO = imServiceApi.getPatientGroupChatIdByGroupType(message.getUcPatientId(), doctorVO.getUcUserId(), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue()).getData();
        if (Objects.nonNull(groupChatIdDTO)) {
            map.put("groupId", groupChatIdDTO.getGroupId());
        }
        imServiceApi.sendCustomMessageToPatientToPlatformGroupWithPdByAdmin(message.getUcPatientId(), String.valueOf(MsgTypeEnum.PATIENT_BIND_DOCTOR_NEW.getBusinessType()), map);
        if (medicalGuideRecordEntity.getWorkOrderId() > 0L) {
            WorkOrderInfoRespDto workOrderDTO = workOrderCenterFeignPlus.queryWorkOrderById(medicalGuideRecordEntity.getWorkOrderId());
            if (Objects.nonNull(workOrderDTO) && ObjectUtil.equals(WorkOrderState.DOING.getCode(), workOrderDTO.getState())) {
                //erpsn to ucUserId
                HealthExtraInfo extraInfo = parseExtraInfoJson(workOrderDTO.getExtraInfo());
                DaDoctorAssistantVO daDoctorAssistantVO = daDoctorAssistantFacade.selectByErpId(extraInfo.getErpSn()).getData();
                Map<String, Object> restOpenContent = Maps.newHashMap();
                restOpenContent.put("ucAssistantId", daDoctorAssistantVO.getUcUserId());
                restOpenContent.put("workOrderID", medicalGuideRecordEntity.getWorkOrderId());
                imServiceApi.sendCustomMessageToUserByAdmin(UserTypeEnum.DOCTOR_ASSISTANT.getValue(), daDoctorAssistantVO.getUcUserId(), String.valueOf(MsgTypeEnum.ASSISTANT_PATIENT_BIND_DOCTOR.getBusinessType()), restOpenContent);
            } else {
                QueryWorkOrderListReq req = new QueryWorkOrderListReq();
                req.setStates(Sets.newHashSet(WorkOrderStateTypeEnum.DOING.getCode()));
                req.setBusinessTypes(Sets.newHashSet(WorkOrderBusinessTypeEnum.REQUIREMENT_TRACKING.getCode()));
                LinkedHashMap<String, SortedPageRequest.Direction> sortMap = Maps.newLinkedHashMap();
                sortMap.put("id", SortedPageRequest.Direction.DESC);
                req.setSortMap(sortMap);
                req.setUcPatientId(medicalGuideRecordEntity.getUcPatientId());
                List<WorkOrderInfoResp> workOrderInfoRespList = workOrderCenterFeignPlus.queryList(req);
                if (CollectionUtils.isNotEmpty(workOrderInfoRespList)) {
                    HealthExtraInfo extraInfo = parseExtraInfoJson(workOrderInfoRespList.iterator().next().getExtraInfo());
                    DaDoctorAssistantVO daDoctorAssistantVO = daDoctorAssistantFacade.selectByErpId(extraInfo.getErpSn()).getData();
                    Map<String, Object> restOpenContent = Maps.newHashMap();
                    restOpenContent.put("ucAssistantId", daDoctorAssistantVO.getUcUserId());
                    restOpenContent.put("workOrderID", workOrderInfoRespList.iterator().next().getId());
                    imServiceApi.sendCustomMessageToUserByAdmin(UserTypeEnum.DOCTOR_ASSISTANT.getValue(), daDoctorAssistantVO.getUcUserId(), String.valueOf(MsgTypeEnum.ASSISTANT_PATIENT_BIND_DOCTOR.getBusinessType()), restOpenContent);
                }
            }
        }
    }

    private HealthExtraInfo parseExtraInfoJson(String extraInfoJson) {
        Ensure.that(extraInfoJson).isNotNullOrEmpty().orThrowBusinessException(BizCodeEnum.REQUEST_CAN_NOT_BLANK);
        return JSON.parseObject(extraInfoJson, HealthExtraInfo.class);
    }

    private void buildEventTraceEvent(Long ucPatientId, Long ucDoctorId, String workOrderId) {
        List<RequireFollowRecord> sendRecordList = new ArrayList<>();
        RequireFollowRecord record = new RequireFollowRecord();
        record.setUcPatientId(ucPatientId);
        record.setUcDoctorId(ucDoctorId);
        sendRecordList.add(record);
        List<RequireFollowHitSceneDTO> requireFollowHitSceneDTOS = requireFollowWorkService.sceneRequireFollowForUcPatientIdAndUcDoctorId(sendRecordList);
        PrivateChatTraceEventReq privateChatTraceEventReq = PrivateChatTraceEventReq.builder()
                .ucPatientId(ucPatientId)
                .ucDoctorId(ucDoctorId)
                .bussinessId(workOrderId)
                .bussinessType(EventTraceConstant.PRIVATE_CHAT_TRACE)
                .eventType(EventTraceConstant.PRIVATE_CHAT_TRACE)
                .requireFollowHitSceneDTOS(requireFollowHitSceneDTOS)
                .build();
        eventTraceSDK.preSaveBusinessEventRecord(new PrivateChatTraceEvent(), new PrivateChatTraceEventRecordFactory(privateChatTraceEventReq));
    }


    /**
     * @param ucDoctorId
     * @param ucPatientId
     * @param workOrderId
     * @Description 查询是否存在发送成功的需求跟踪话术，如果存在则存入工单信息
     * @Date 2024/12/17
     **/
    private void updateRequireFollowPrivateChatWorkOrderId(Long ucDoctorId, Long ucPatientId, Long workOrderId) {
        //查询最后一条记录是否没有绑定患者私聊
        RequireFollowListDTO requireFollowListDTO = new RequireFollowListDTO();
        requireFollowListDTO.setUcDoctorId(ucDoctorId);
        requireFollowListDTO.setUcPatientId(ucPatientId);
        requireFollowListDTO.setRecordSendStatus(RequireFollowSendStatusEnum.IS_PUSHED.getValue());
        List<RequireFollowResponseListVO> requireFollowResponseListVOS = requireFollowWorkService.selectRequireFollowList(requireFollowListDTO);
        if (CollectionUtils.isEmpty(requireFollowResponseListVOS)) {
            log.info("查询发现不存在发送成功的需求跟踪话术ucDoctorId：{} ucPatientId：{} workOrderId:{}", ucDoctorId, ucPatientId, workOrderId);
            return;
        }
        RequireFollowResponseListVO requireFollowResponse = requireFollowResponseListVOS.get(0);
        if (!Objects.equals(requireFollowResponse.getPrivateChatWorkOrderId(), 0L)) {
            log.info("最后一条需求跟踪话术已和患者私聊工单进行过绑定关系requireFollowResponse:{}", requireFollowResponse);
            return;
        }
        RequireFollowRecord record = new RequireFollowRecord();
        record.setId(requireFollowResponse.getId());
        record.setPrivateChatWorkOrderId(workOrderId);
        log.info("绑定需求关怀话术和患者私聊工单关系:{}", record);
        requireFollowWorkService.updateRequireFollowRecord(record);
    }

    @Override
    public void backlogThirdPartyByHealthTask(BacklogMqMsg message) {
        if (message == null) {
            log.error("backlogThirdPartyByHealthTask:BacklogMqMsg is null");
            return;
        }
        BacklogTypeEnum backlogType = BacklogTypeEnum.getBacklogTypeEnumByValue(message.getBacklogType());
        IBacklogStrategy strategy = backlogContext.getStrategy(backlogType.getName());
        strategy.handle(message);
    }

    @Override
    public void backlogDoctorTeamConsult(BacklogMqMsg message) {
        log.info("backlogDoctorTeamConsult, message:{}", message);
        if (message == null) {
            log.error("backlogDoctorTeamConsult:BacklogMqMsg is null");
            return;
        }
        BacklogTypeEnum backlogType = BacklogTypeEnum.getBacklogTypeEnumByValue(message.getBacklogType());
        IBacklogStrategy strategy = backlogContext.getStrategy(backlogType.getName());
        strategy.handle(message);
    }

    @Override
    public void refreshDoctorTasks(BacklogMqMsg message) {
        backlogService.refreshDoctorTasks(message);
    }

    /**
     * 生成医生问诊待回复待办
     *
     * @param message
     */
    @Override
    public void handleUnderConsultationWaitForReplyBacklog(CreateUnderConsultationWaitForReplyBacklogMqMsg message) {
        String redisLockKey = RedisKeyGenerator.genCreateUnderConsultationWaitForReplyBacklogRedisLockKey(message.getPatientUcId(), message.getDoctorUcId());
        try {
            Boolean lockResult = redisTemplate.opsForValue().setIfAbsent(redisLockKey, message.getMsgId().toString(), 3, TimeUnit.SECONDS);
            if (lockResult) {
                //1.判断消息是否医生已读
                Boolean doctorReadFlag = imRemotePlus.checkMsgRead(message.getMsgId(), message.getDoctorUcId(), AccountTypeEnum.DOCTOR.getValue());
                if (doctorReadFlag) {
                    log.info("医生已读消息,结束流程");
                    return;
                }
                //2.判断当前医患是否存在未完成的问诊待回复待办
                BacklogEntity backlogEntity = backlogService.getOne(new LambdaQueryWrapper<BacklogEntity>()
                        .eq(BacklogEntity::getDeleteFlag, DelFlagEnum.NO.getValue())
                        .eq(BacklogEntity::getBusinessType, BacklogBusinessTypeEnum.UNDER_CONSULTATION_WAIT_FOR_REPLY.getValue())
                        .eq(BacklogEntity::getUcOwnerId, message.getDoctorUcId())
                        .eq(BacklogEntity::getBacklogToUserId, message.getPatientUcId())
                        .eq(BacklogEntity::getBacklogStatus, BacklogConstant.BACKLOG_STATUS_TODO)
                        .eq(BacklogEntity::getRemark, message.getGroupId()));
                if (Objects.nonNull(backlogEntity)) {
                    log.info("当前医患已存在问诊待回复待办");
                    return;
                }
                //3.判断三方群是否存在进行中的问诊
                Boolean consultFlag = cureFeignPlus.checkLastConsultByGroupId(String.valueOf(message.getGroupId()));
                if (Objects.isNull(consultFlag) || !consultFlag) {
                    log.info("当前医患不存在进行中的问诊");
                    return;
                }
                //4.生成待办
                DoctorVO doctorVO = doctorFacade.selectByUcUserId(message.getDoctorUcId()).getData();
                BacklogTypeEnum backlogType = BacklogTypeEnum.getBacklogTypeEnumByValue(BacklogTypeEnum.UNDER_CONSULTATION_WAIT_FOR_REPLY.getValue());
                IBacklogStrategy strategy = backlogContext.getStrategy(backlogType.getName());
                PatientVO patientVO = patientFacade.selectByUcUserId(message.getPatientUcId()).getData();
                BacklogMqMsg backlogMqMsg = new BacklogMqMsg()
                        .setOwnerId(doctorVO.getId())
                        .setUcOwnerId(message.getDoctorUcId())
                        .setBacklogOwnerType(BacklogConstant.BACKLOG_OWNER_TYPE_DOCTOR)
                        .setBacklogType(BacklogTypeEnum.UNDER_CONSULTATION_WAIT_FOR_REPLY.getValue())
                        .setBusinessType(BacklogBusinessTypeEnum.UNDER_CONSULTATION_WAIT_FOR_REPLY.getValue())
                        .setPriority(BacklogConstant.PRIORITY_DEFAULT)
                        .setBacklogStatus(BacklogConstant.BACKLOG_STATUS_TODO)
                        .setBacklogTitle(BacklogBusinessTypeEnum.UNDER_CONSULTATION_WAIT_FOR_REPLY.getDesc())
                        .setBacklogContent(String.format(BacklogConstant.BACKLOG_CONTENT_UNDER_CONSULTATION_WAIT_FOR_REPLY, StrUtil.isNotEmpty(patientVO.getName()) ? patientVO.getName() : patientVO.getNickName()))
                        .setBusinessId(message.getMsgId())
                        .setRemark(message.getGroupId().toString())
                        .setBacklogToIdentity(UserTypeEnum.PATIENT.getValue())
                        .setBacklogToUserId(message.getPatientUcId())
                        .setBacklogOperation(BacklogOperationEnum.UNDER_CONSULTATION_WAIT_FOR_REPLY_CREATE.getValue())
                        .setExpiredTime(DateUtils.addDays(new Date(), 1))
                        .setRemindTime(DateUtils.addDays(new Date(), 1))
                        .setCreatedByIdentity(UserTypeEnum.PATIENT.getValue())
                        .setCreatedBy(message.getPatientUcId())
                        .setChangedBy(message.getPatientUcId());
                strategy.handle(backlogMqMsg);
                //5.记录缓存
                String cacheKey = RedisKeyGenerator.genCreateUnderConsultationWaitForReplyBacklogRedisLockKey(message.getDoctorUcId(), message.getMsgId());
                redisTemplate.opsForValue().set(cacheKey, message.getMsgId().toString(), 30, TimeUnit.DAYS);
            }
        } catch (Exception e) {
            log.error("invoke handleUnderConsultationWaitForReplyBacklog error", e);
        } finally {
            //避免删除其他线程的key
            if (Objects.equals(redisTemplate.opsForValue().get(redisLockKey), message.getMsgId().toString())) {
                redisTemplate.delete(redisLockKey);
            }
        }
    }

    @Override
    public void completeUnderConsultationWaitForReplyBacklog(MsgReadNotifyDelayMqMsg message) {
        if (Objects.isNull(message) || Objects.isNull(message.getMsgId())) {
            return;
        }
        if (message.getMsgRead() && !UserTypeEnum.DOCTOR.getValue().equals(message.getIdentityType())) {
            log.info("不是医生已读消息,结束流程,msgId:{}", message.getMsgId());
            return;
        }
        if (message.getMsgWithdraw() && !UserTypeEnum.PATIENT.getValue().equals(message.getIdentityType())) {
            log.info("不是患者撤回消息,结束流程,msgId:{}", message.getMsgId());
            return;
        }
        String redisKey = RedisKeyGenerator.genCreateUnderConsultationWaitForReplyBacklogRedisLockKey(message.getUcUserId(), message.getMsgId());
        String cacheInfo = redisTemplate.opsForValue().get(redisKey);
        if (StrUtil.isEmpty(cacheInfo)) {
            //获取循环次数
            String countLimitRedisKey = RedisKeyGenerator.genLoopCompleteUnderConsultationWaitForReplyBacklogCountLimitRedisLockKey(message.getMsgId());
            String countStr = redisTemplate.opsForValue().get(countLimitRedisKey);
            Integer count = StrUtil.isEmpty(countStr) ? 1 : Integer.parseInt(countStr);
            if (count <= loopCompleteUnderConsultationWaitForReplyBacklogCountLimit) {
                log.info("未找到相应缓存待办信息,发起循环重试,msgId:{},count:{}", message.getMsgId(), count);
                MsgReadNotifyDelayMqMsg notifyDelayMqMsg = MsgReadNotifyDelayMqMsg.builder()
                        .msgId(message.getMsgId())
                        .ucUserId(message.getUcUserId())
                        .identityType(message.getIdentityType())
                        .build();
                mqMessageHandler.sendSelfDefineDelayMsg(megReadDelayNotifyTopic, null, 2L * count * completeUnderConsultationWaitForReplyBacklogDelaySeconds, notifyDelayMqMsg);
                count++;
                redisTemplate.opsForValue().set(countLimitRedisKey, count.toString(), completeUnderConsultationWaitForReplyBacklogDelaySeconds, TimeUnit.MINUTES);
            } else {
                log.warn("处理待办次数超过限制,结束流程,msgId:{}", message.getMsgId());
                redisTemplate.delete(countLimitRedisKey);
            }
            return;
        }
        //完成 or 失效待办
        BacklogTypeEnum backlogType = BacklogTypeEnum.getBacklogTypeEnumByValue(BacklogTypeEnum.UNDER_CONSULTATION_WAIT_FOR_REPLY.getValue());
        IBacklogStrategy strategy = backlogContext.getStrategy(backlogType.getName());
        BacklogMqMsg backlogMqMsg = new BacklogMqMsg()
                .setUcOwnerId(message.getUcUserId())
                .setBusinessType(BacklogBusinessTypeEnum.UNDER_CONSULTATION_WAIT_FOR_REPLY.getValue())
                .setBusinessId(message.getMsgId())
                .setBacklogOperation(message.getMsgRead() ? BacklogOperationEnum.UNDER_CONSULTATION_WAIT_FOR_REPLY_COMPLETE.getValue() : BacklogOperationEnum.UNDER_CONSULTATION_WAIT_FOR_REPLY_EXPIRE.getValue());
        strategy.handle(backlogMqMsg);
        redisTemplate.delete(redisKey);
    }


    @Override
    public void buildHospitalFollowWorkOrder(HospitalFollowSendPartitionMqMsg message) {
        //批量记录埋点，通过埋点触发工单
        for (HospitalFollowupWorkOrderMsgResponse msgResponse : message.getSendMessageMqMsgList()) {
            eventTraceSDK.preSaveBusinessEventRecord(new HospitalFollowTraceEvent(), new HospitalFollowupTraceEventRecordFactory(msgResponse, doctorFeignPlus, patientFeignPlus));
        }
    }

    @Override
    public void invalidHospitalFollowupWorkOrder(HospitalFollowInvalidMqMsg message) {
        WorkOrderEventRequest req = new WorkOrderEventRequest();
        req.setEventName(WorkOrderEventConstant.HOSPITAL_FOLLOW_UP_INVALID_EVENT);
        HospitalFollowInvalidEventReq reqMessage = new HospitalFollowInvalidEventReq();
        reqMessage.setPatientPlanId(message.getPatientPlanId());
        reqMessage.setUcPatientId(message.getUcPatientId());
        reqMessage.setEventName(WorkOrderEventConstant.HOSPITAL_FOLLOW_UP_INVALID_EVENT);
        reqMessage.setReason(WorkOrderEventConstant.HOSPITAL_FOLLOW_UP_INVALID_REASON);
        req.setRequest(reqMessage);
        workOrderEventService.sendEventHandle(req);
    }

    @Override
    public void createAiFollowupTaskScene(AiFollowupTaskSendPartitionMqMsg message) {
        workOrderService.createAiFollowupTaskScene(message);
    }

    @Override
    public void createFollowupTrackWorkOrder(FollowupCreateWorkOrderMqMsg message) {
        Long ucPatientId = message.getUcPatientId();
        Long ucDoctorId = message.getUcDoctorId();
        if (message == null) {
            log.error("createFollowupTrackWorkOrder:FollowupCreateWorkOrderMqMsg is null");
            return;
        }
        try {
            // 1. 前一个小时内，是否有补充诊疗
            if (checkSupplementMedicalRecordTodoInLastHour(message)) {
                log.info("前一个小时内存在补充诊疗，跳过复诊跟踪工单创建, ucDoctorId:{}, ucPatientId:{}",
                        message.getUcDoctorId(), message.getUcPatientId());
                return;
            }

            // 2. 前一个小时内，是否有开方
            if (checkPrescriptionTodoInLastHour(message)) {
                log.info("前一个小时内存在开方，跳过复诊跟踪工单创建, ucDoctorId:{}, ucPatientId:{}",
                        message.getUcDoctorId(), message.getUcPatientId());
                return;
            }

            // 3. 前一天是否还存在待就诊的预约单
            List<CureReserveWorkOrderDTO> cureReserveWorkOrderDTOS = checkPendingCureReserveFromYesterday(message);
            if (cureReserveWorkOrderDTOS.isEmpty()) {
                log.info("前一天不存在待就诊的预约单，跳过复诊跟踪工单创建, ucDoctorId:{}, ucPatientId:{}",
                        message.getUcDoctorId(), message.getUcPatientId());
                return;
            }

            // 4. 查询是否存在工单
            QueryWorkOrderListReq req = new QueryWorkOrderListReq();
            req.setBusinessType(WorkOrderBusinessTypeEnum.FOLLOWUP_TRACK.getCode());
            req.setUcDoctorId(ucDoctorId);
            req.setUcPatientId(ucPatientId);
            req.setType(WorkOrderType.DA_FOLLOW.getCode());
            req.setCreatedOnFrom(LocalDateTime.of(LocalDate.from(LocalDateTime.now()), LocalDateTime.MIN.toLocalTime()));
            req.setCreatedOnTo(LocalDateTime.of(LocalDate.from(LocalDateTime.now()), LocalDateTime.MAX.toLocalTime()));
            List<WorkOrderInfoResp> workOrderInfoRespList = workOrderCenterFeignPlus.queryList(req);
            if (CollectionUtils.isNotEmpty(workOrderInfoRespList)) {
                log.info("已存在过复诊跟踪工单，跳过复诊跟踪工单创建, ucDoctorId:{}, ucPatientId:{}",
                        message.getUcDoctorId(), message.getUcPatientId());
                return;
            }

            String finalSceneCode = AiSceneActiveTriggerTypeEnum.FOLLOWUP_TRACK_ISSUANCE.getCode();
            //生成小结
            String chatSummaryId = createChatSummary(ucPatientId, ucDoctorId, finalSceneCode);

            // 工单小结导航（Redis缓存）
            chatSummaryService.buildChatSummaryForAiFollowupTask(chatSummaryId);
            log.info("ai生成聊天小结,chatSummaryId:{}", chatSummaryId);

            // 创建复诊跟踪工单
            IAiWorkOrderStrategy strategy = aiWorkOrderContext.getStrategy(AiSceneCodeWorkOrderTypeEnum.FOLLOWUP_TRACK_ISSUANCE.getName());
            AiWorkOrderCreateReq aiWorkOrderCreateReq = new AiWorkOrderCreateReq();
            aiWorkOrderCreateReq.setChatSummaryId(chatSummaryId);
            aiWorkOrderCreateReq.setUcDoctorId(ucDoctorId);
            aiWorkOrderCreateReq.setUcPatientId(ucPatientId);
            Set<Long> workOrderIds = strategy.createWorkOrders(aiWorkOrderCreateReq);

            if (CollUtil.isEmpty(workOrderIds)) {
                log.error("复诊跟踪工单创建未获取到工单id，ucPatientId:{}, ucDoctorId:{}", ucPatientId, ucDoctorId);
                return;
            }

            // 修改小结工单id（更新小结与工单的关联）
            ChatSummaryUpdateVO updateVO = new ChatSummaryUpdateVO();
            updateVO.setChatSummaryId(chatSummaryId);
            updateVO.setWorkOrderIds(new ArrayList<>(workOrderIds));
            imRemotePlus.updateChatSummaryWorkOrderIds(updateVO);

            log.info("复诊跟踪工单创建成功,ucPatientId:{}, ucDoctorId:{}", ucPatientId, ucDoctorId);
        } catch (Exception e) {
            log.error("复诊跟踪工单创建异常：{}", e.getMessage(), e);
            throw e;
        }

    }

    /**
     * 创造小结
     */
    private String createChatSummary(Long ucPatientId, Long ucDoctorId, String finalSceneCode) {
        // 获取私聊群ID
        GroupBaseInfoVO groupBaseInfoVO = imRemotePlus.getGroupBaseInfoByBusinessInfo(
                ucPatientId, StrUtil.toString(ucDoctorId), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
        if (ObjectUtil.isNull(groupBaseInfoVO) || ObjectUtil.isNull(groupBaseInfoVO.getGroupId())) {
            log.error("未查询到患者私聊群id,ucPatientId:{},ucDoctorId:{}", ucPatientId, ucDoctorId);
            return StringUtils.EMPTY;
        }
        String finalPrivateGroupId = groupBaseInfoVO.getGroupId();
        String chatSummaryContent = aiAssistantFeignPlus.call(
                finalPrivateGroupId, ucPatientId, ucDoctorId,
                AIAgentMsgClickEventEnum.CONVERT_ARTIFICIAL.getEventName(),
                "followUpTrackWorkflow");

        if (chatSummaryContent.contains(AiSceneConstant.ALREADY_AI_CONVERT_ARTIFICIAL)) {
            chatSummaryContent = chatSummaryContent.replace(AiSceneConstant.ALREADY_AI_CONVERT_ARTIFICIAL, StrUtil.EMPTY);
        }

        // 创建小结
        IAiChatSummeryStrategy aiChatSummeryStrategy = aiChatSummeryContext.getStrategy(finalSceneCode);
        AiChatSummeryCreateReq aiChatSummeryCreateReq = new AiChatSummeryCreateReq();
        aiChatSummeryCreateReq.setFinalPrivateGroupId(finalPrivateGroupId);
        aiChatSummeryCreateReq.setUcPatientId(ucPatientId);
        aiChatSummeryCreateReq.setUcDoctorId(ucDoctorId);
        aiChatSummeryCreateReq.setChatSummaryContent(chatSummaryContent);
        String chatSummaryId = aiChatSummeryStrategy.createChatSummary(aiChatSummeryCreateReq);

        if (StrUtil.isEmpty(chatSummaryId)) {
            log.error("创建复诊跟踪小结失败,ucPatientId:{}, ucDoctorId:{}", ucPatientId, ucDoctorId);
            return StringUtils.EMPTY;
        }

        return chatSummaryId;
    }


    /**
     * 检查前一个小时内是否有补充诊疗
     */
    private boolean checkSupplementMedicalRecordTodoInLastHour(FollowupCreateWorkOrderMqMsg message) {
        try {
            // 查询最新的补充诊疗记录
            PatientDiseaseDTO patientDiseaseDTO = emrRemotePlus.selectSupplementRecently(message.getUcPatientId(), message.getUcDoctorId());
            if (patientDiseaseDTO == null || patientDiseaseDTO.getCreateAt() == null) {
                return false;
            }


            LocalDateTime oneHourAgo = LocalDateTime.now().minusMinutes(followupTrackCheckMinutes);
            LocalDateTime createTime = patientDiseaseDTO.getCreateAt().toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime();

            // 如果创建时间在一小时内，说明有补充诊疗
            return createTime.isAfter(oneHourAgo);

        } catch (Exception e) {
            log.error("检查补充诊疗todo异常：{}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * 检查前一个小时内是否有开方
     */
    private boolean checkPrescriptionTodoInLastHour(FollowupCreateWorkOrderMqMsg message) {
        try {
            // 查询最新的开方记录
            MedicationRecommendDTO latestPrescription = recomFeignPlus.selectMedicationRecommendRecently(message.getUcPatientId(), message.getUcDoctorId());

            if (latestPrescription == null || latestPrescription.getCreatedAt() == null) {
                // 没有开方记录，返回false（没有开方）
                return false;
            }

            LocalDateTime oneHourAgo = LocalDateTime.now().minusMinutes(followupTrackCheckMinutes);
            LocalDateTime createTime = latestPrescription.getCreatedAt().toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime();

            // 如果创建时间在一小时内，说明有开方
            return createTime.isAfter(oneHourAgo);

        } catch (Exception e) {
            log.error("检查开方todo异常：{}", e.getMessage(), e);
            return false;
        }
    }

    /**
     * 检查前一天是否还存在待就诊的预约单
     */
    private List<CureReserveWorkOrderDTO> checkPendingCureReserveFromYesterday(FollowupCreateWorkOrderMqMsg message) {
        try {
            //查询前一天预约单是否存在
            List<CureReserveWorkOrderDTO> cureList = cureFeignPlus.getToConsultCureReservesByDoctorPatientAndDate(
                    LocalDate.now().minusDays(1),
                    message.getUcDoctorId(),
                    message.getUcPatientId()
            );
            // 如果能查到预约单，说明前一天确实有预约单
            return cureList;

        } catch (Exception e) {
            log.error("检查待就诊预约单异常：{}", e.getMessage(), e);
            return new ArrayList<>();
        }
    }

    @Override
    public void createPrescriptionWaitPurchaseNum(PrescriptionPurchaseNumReminderMqMsg message) {
        log.info("创建处方待购数量提醒工单,message:{}", message);
        WorkOrderEventRequest req = new WorkOrderEventRequest();
        req.setEventName(WorkOrderEventConstant.PRESCRIPTION_WAIT_PURCHASE_NUM_CREATE_EVENT);
        PrescriptionWaitPurchaseNumCreateEventReq eventReq = new PrescriptionWaitPurchaseNumCreateEventReq();
        eventReq.setNum(message.getNum());
        eventReq.setBdUcId(message.getBdUcId());
        eventReq.setProcessTitle("BD所服务的医生名下有处方未完成购买，生成BD工单");
        HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
        healthExtraInfo.setWorkOrderTask(String.format(WORK_ORDER_CONTENT, message.getNum()));
        healthExtraInfo.setUcBDId(message.getBdUcId());
        eventReq.setExtraInfo(healthExtraInfo);
        req.setRequest(eventReq);
        workOrderEventService.sendEventHandle(req);
    }

    @Override
    public void invalidPrescriptionWaitPurchaseNum(PrescriptionPurchaseNumInvalidMqMsg message) {
        log.info("处方待购数量提醒工单失效,message:{}", message);
        WorkOrderEventRequest req = new WorkOrderEventRequest();
        req.setEventName(WorkOrderEventConstant.PRESCRIPTION_WAIT_PURCHASE_NUM_INVALID_EVENT);
        PrescriptionWaitPurchaseNumInvalidEventReq eventReq = new PrescriptionWaitPurchaseNumInvalidEventReq();
        eventReq.setStartTime(message.getStartTime());
        eventReq.setEndTime(message.getEndTime());
        eventReq.setProcessTitle("BD第二天晚上6点前未完成，工单失效");
        req.setRequest(eventReq);
        workOrderEventService.sendEventHandle(req);
    }

    @Override
    public void creatPhoneConsultToBeConfirmed(ConsultConfirmedCreateEventMqMsg message) {
        Integer consultStatus = cureFeignPlus.getCureConsultStatusById(message.getConsultId());
        if (ObjectUtil.isNull(consultStatus) || ObjectUtil.notEqual(consultStatus, 5)) {
            log.info("当前电话咨询非待接诊状态不生成工单，consultId:{},consultStatus:{}", message.getConsultId(), consultStatus);
            return;
        }
        WorkOrderEventRequest<ConsultConfirmedCreateEventMqMsg> request = new WorkOrderEventRequest<>();
        request.setRequest(message);
        if (ObjectUtil.equals(message.getConsultReservationEventType(), ConsultReservationEventTypeEnum.BD_ASSIST_DOCTOR_CONFIRMS_PHONE_CONSULTATION.getValue())) {
            request.setEventName(WorkOrderEventConstant.PHONE_CONSULT_CREATE_BD_EVENT);
        } else if (ObjectUtil.equals(message.getConsultReservationEventType(), ConsultReservationEventTypeEnum.DOCTOR_ASSISTANT_ASSIST_DOCTOR_CONFIRMS_PHONE_CONSULTATION.getValue())) {
            request.setEventName(WorkOrderEventConstant.PHONE_CONSULT_CREATE_DA_EVENT);
        } else if (ObjectUtil.equals(message.getConsultReservationEventType(), ConsultReservationEventTypeEnum.BD_ASSIST_DOCTOR_CONFIRMS_VIDEO_CONSULTATION.getValue())) {
            request.setEventName(WorkOrderEventConstant.PHONE_CONSULT_CREATE_BD_EVENT);
        } else if (ObjectUtil.equals(message.getConsultReservationEventType(), ConsultReservationEventTypeEnum.DOCTOR_ASSISTANT_ASSIST_DOCTOR_CONFIRMS_VIDEO_CONSULTATION.getValue())) {
            request.setEventName(WorkOrderEventConstant.PHONE_CONSULT_CREATE_DA_EVENT);
        }
        workOrderEventService.sendEventHandle(request);
    }

    @Override
    public void completePhoneConsultToBeConfirmed(ConsultConfirmedCompleteEventMqMsg message) {
        WorkOrderEventRequest<ConsultConfirmedCompleteEventMqMsg> request = new WorkOrderEventRequest<>();
        request.setRequest(message);
        request.setEventName(WorkOrderEventConstant.PHONE_CONSULT_COMPLETE_EVENT);
        workOrderEventService.sendEventHandle(request);
    }
}
