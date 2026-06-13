package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.lang.Pair;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.strong.common.base.SortedPageRequest;
import cn.strong.common.enums.BaseCode;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.constants.health.StateTagEnum;
import cn.strong.letao.work.order.model.bo.SubStateBo;
import cn.strong.letao.work.order.model.dto.DistributeRollbackDTO;
import cn.strong.letao.work.order.model.dto.DistributeSaveDTO;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.SubWorkOrder;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.complete.CompleteEventReq;
import cn.strong.letao.work.order.model.request.create.AssistantCreateEventReq;
import cn.strong.letao.work.order.model.request.create.WorkOrderProcessCreateEventObjectReq;
import cn.strong.letao.work.order.model.request.create.WorkOrderProcessCreateEventReq;
import cn.strong.letao.work.order.model.request.distribute.DistributeRollbackReq;
import cn.strong.letao.work.order.model.request.distribute.DistributeSaveReq;
import cn.strong.letao.work.order.model.request.invalid.*;
import cn.strong.letao.work.order.model.request.order.BatchBizSuspendReq;
import cn.strong.letao.work.order.model.request.order.BizSuspendReq;
import cn.strong.letao.work.order.model.request.order.BizUpdateReq;
import cn.strong.letao.work.order.model.request.query.*;
import cn.strong.letao.work.order.model.request.task.SelectTaskListReq;
import cn.strong.letao.work.order.model.request.transfer.TransferEventReq;
import cn.strong.letao.work.order.model.request.transfer.TransmitEventReq;
import cn.strong.letao.work.order.model.response.healthResponse.*;
import cn.strong.letao.work.order.model.response.task.SelectTaskResp;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderInfoResp;
import com.alibaba.compileflow.engine.ProcessEngine;
import com.alibaba.compileflow.engine.ProcessEngineFactory;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.LeTaoWorkOrderMqMsg;
import com.drstrong.health.assistant.bo.*;
import com.drstrong.health.assistant.constant.AiSceneConstant;
import com.drstrong.health.assistant.constant.DoctorAssistantConstant;
import com.drstrong.health.assistant.constants.WorkOrderConstant;
import com.drstrong.health.assistant.constants.*;
import com.drstrong.health.assistant.constants.docking.DockingConstant;
import com.drstrong.health.assistant.dao.*;
import com.drstrong.health.assistant.dto.DoctorAssistantAndDoctorPatientRelationDealDTO;
import com.drstrong.health.assistant.dto.NewFollowUpReminderForBdDTO;
import com.drstrong.health.assistant.entity.*;
import com.drstrong.health.assistant.enums.*;
import com.drstrong.health.assistant.exception.DoctorAssistantException;
import com.drstrong.health.assistant.feign.*;
import com.drstrong.health.assistant.feign.pro.*;
import com.drstrong.health.assistant.model.dto.*;
import com.drstrong.health.assistant.model.request.*;
import com.drstrong.health.assistant.model.request.docking.event.WorkOrderBaseRequest;
import com.drstrong.health.assistant.model.request.eventTrace.PatientGuideTraceEvent;
import com.drstrong.health.assistant.model.request.eventTrace.RequireFollowTraceEvent;
import com.drstrong.health.assistant.model.request.eventTrace.SubWorkOrderTraceEvent;
import com.drstrong.health.assistant.model.request.eventTrace.WorkOrderProcessTraceEvent;
import com.drstrong.health.assistant.model.request.subTask.BatchDealSubTaskRequest;
import com.drstrong.health.assistant.model.request.workOrder.*;
import com.drstrong.health.assistant.model.response.*;
import com.drstrong.health.assistant.model.response.DoctorInfoVO;
import com.drstrong.health.assistant.model.response.dataStatistics.PerformanceIndicatorsResp;
import com.drstrong.health.assistant.model.response.dataStatistics.SatisfactionEvaluationResp;
import com.drstrong.health.assistant.model.response.excel.WorkOrderExcel;
import com.drstrong.health.assistant.model.response.subTask.*;
import com.drstrong.health.assistant.model.response.requireFollow.RequireFollowDetailVO;
import com.drstrong.health.assistant.model.response.requireFollow.RequireFollowResponseListVO;
import com.drstrong.health.assistant.model.response.subTask.ReserveSubTaskQueryListResponse;
import com.drstrong.health.assistant.model.response.subTask.ReserveSubTaskRecordResponse;
import com.drstrong.health.assistant.model.response.subTask.WorkOrderSubTaskPopResponse;
import com.drstrong.health.assistant.model.response.subTask.WorkOrderSubTaskQueryListResponse;
import com.drstrong.health.assistant.mq.handler.MqMessageHandler;
import com.drstrong.health.assistant.mq.service.DoctorAssistantMqService;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.assistant.mq.service.Impl.efficacyTracking.FollowingPushCompletedEventDealImpl;
import com.drstrong.health.assistant.mq.service.SystemAlarmProducer;
import com.drstrong.health.assistant.mq.service.WorkOrderEventService;
import com.drstrong.health.assistant.performance.role.impl.ChatRecordPerformanceRole;
import com.drstrong.health.assistant.performance.role.impl.TcccRecordPerformanceRole;
import com.drstrong.health.assistant.remote.EmrRemotePlus;
import com.drstrong.health.assistant.remote.ImRemotePlus;
import com.drstrong.health.assistant.remote.LetaoTaskRemotePlus;
import com.drstrong.health.assistant.remote.UserRemotePlus;
import com.drstrong.health.assistant.service.*;
import com.drstrong.health.assistant.service.eventtrace.PatientGuideTraceEventRecordFactory;
import com.drstrong.health.assistant.service.eventtrace.RequireFollowTraceEventRecordFactory;
import com.drstrong.health.assistant.strategy.FeedbackResult.FeedbackResultContext;
import com.drstrong.health.assistant.service.eventTrace.SubWorkOrderTraceEventFactory;
import com.drstrong.health.assistant.service.eventTrace.WorkOrderProcessTraceEventFactory;
import com.drstrong.health.assistant.strategy.subTask.BdCureReserveOrderStrategy;
import com.drstrong.health.assistant.util.*;
import com.drstrong.health.assistant.util.DateUtil;
import com.drstrong.health.common.constant.*;
import com.drstrong.health.common.dto.doctorassistant.CureReserveBdWorkOrderDTO;
import com.drstrong.health.common.dto.doctorassistant.CureReserveBdWorkOrderListDTO;
import com.drstrong.health.common.dto.emr.PatientDiseaseDTO;
import com.drstrong.health.common.dto.im.AdminMsgSendMonitoringDTO;
import com.drstrong.health.common.dto.patient.PatientProfileBusinessDTO;
import com.drstrong.health.common.dto.recommend.PrescriptionEffectivenessDTO;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ImGroupTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.enums.cure.ConsultFeeConfigStatusEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.followup.FollowUpPlanCardDetailVO;
import com.drstrong.health.common.im.System50Msg;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.model.trace.cure.CureReserveActionRecordInfo;
import com.drstrong.health.common.mq.*;
import com.drstrong.health.common.mq.workOrder.base.*;
import com.drstrong.health.common.mq.workOrder.business.*;
import com.drstrong.health.common.request.ImChatRecordRequest;
import com.drstrong.health.common.request.PrescriptionEffectivenessRequest;
import com.drstrong.health.common.request.ai.AiSceneRequest;
import com.drstrong.health.common.request.ai.SceneInfoRequest;
import com.drstrong.health.common.request.cure.CureReserveOrderNewRequest;
import com.drstrong.health.common.request.followup.FollowupOrgConfigRequest;
import com.drstrong.health.common.response.cure.ConsultReservationInfoResponse;
import com.drstrong.health.common.response.cure.CureConsultFeeResponse;
import com.drstrong.health.common.response.ai.AiFollowupTaskSceneResponse;
import com.drstrong.health.common.response.ai.AiSceneResponse;
import com.drstrong.health.common.response.cure.ConsultReservationInfoResponse;
import com.drstrong.health.common.response.cure.CureConsultFeeResponse;
import com.drstrong.health.common.response.cure.CureReserveInfoResponse;
import com.drstrong.health.common.response.cure.GlobalConsultFeeResponse;
import com.drstrong.health.common.response.hospital.followup.FollowupHospitalConfigResponse;
import com.drstrong.health.common.response.hospital.followup.FollowupOrgConfigResponse;
import com.drstrong.health.common.utils.*;
import com.drstrong.health.common.vo.QualityInspectionRequireVO;
import com.drstrong.health.common.vo.WorkOrderInfoVO;
import com.drstrong.health.common.vo.WorkOrderQualityFinishRuleVO;
import com.drstrong.health.common.vo.WorkOrderQualityInspectionExtendInfo;
import com.drstrong.health.common.vo.cure.ConsultChargeGlobalVO;
import com.drstrong.health.common.vo.cure.CureConsultPatientDateVO;
import com.drstrong.health.common.vo.cure.CureConsultRecentlyVO;
import com.drstrong.health.common.vo.fullcourseservices.FullCourseRecordResponse;
import com.drstrong.health.common.vo.im.WorkOrderGroupVO;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.eventtrace.enums.EventCategoryEnum;
import com.drstrong.health.eventtrace.enums.PhoneTypeEnum;
import com.drstrong.health.eventtrace.model.event.content.*;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordListRequest;
import com.drstrong.health.eventtrace.model.event.response.BusinessEventRecordResponse;
import com.drstrong.health.common.vo.prescription.PrescriptionRecomVO;
import com.drstrong.health.eventtrace.remote.api.EventTraceSDK;
import com.drstrong.health.followup.enums.FlowStatusEnum;
import com.drstrong.health.followup.enums.FollowUpCardTypeEnum;
import com.drstrong.health.finance.model.enums.calculate.CalculateTypeEnum;
import com.drstrong.health.finance.model.response.calculate.BusinessCalculateConfigResponse;
import com.drstrong.health.finance.model.response.calculate.BusinessCalculateDetailResponse;
import com.drstrong.health.finance.model.response.calculate.ConditionResult;
import com.drstrong.health.followup.model.dto.FollowUpPlanFlowDTO;
import com.drstrong.health.followup.remote.api.FollowupServiceApi;
import com.drstrong.health.followup.remote.domain.vo.FollowUpPlanFlowVO;
import com.drstrong.health.imapi.api.ImChatRecordApi;
import com.drstrong.health.imapi.api.ImGroupCommonApi;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.*;
import com.drstrong.health.imapi.domain.model.GuideResultChatSummary;
import com.drstrong.health.imapi.domain.vo.*;
import com.drstrong.health.log.vo.HealthLogPageQueryVO;
import com.drstrong.health.log.vo.HealthLogQueryVO;
import com.drstrong.health.log.vo.HealthLogVO;
import com.drstrong.health.message.model.request.TcccTimeRequest;
import com.drstrong.health.message.remote.api.tccc.TcccRecordApi;
import com.drstrong.health.message.tccc.response.CdrVO;
import com.drstrong.health.order.constants.enums.PrescriptionTypeEnum;
import com.drstrong.health.order.model.dto.OrderDeliveryDTO;
import com.drstrong.health.order.remote.api.order.OrderRemoteApi;
import com.drstrong.health.third.party.enums.LetaoBusinessCodeEnum;
import com.drstrong.health.third.party.model.followup.request.HospitalFollowupPlanDetailCompleteRequest;
import com.drstrong.health.third.party.model.followup.response.HospitalFollowupWorkOrderResponse;
import com.drstrong.health.third.party.model.letao.request.TaskCreateEventRequest;
import com.drstrong.health.user.api.*;
import com.drstrong.health.user.dto.BusinessUserIdDTO;
import com.drstrong.health.user.dto.PatientPersonalDoctorDTO;
import com.drstrong.health.user.dto.UcUserLocationDTO;
import com.drstrong.health.user.dto.request.remarkInfo.QueryRemarkRequest;
import com.drstrong.health.user.dto.response.DoctorSimpleUserInfoResponse;
import com.drstrong.health.user.vo.*;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.drstrong.health.user.vo.remark.PatientRemarkVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomBO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRequireBO;
import com.naiterui.ehp.bp.domain.medicationPlan.PatientMedicationSchedule;
import com.xxl.job.core.biz.model.ReturnT;
import jodd.util.StringUtil;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.map.HashedMap;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.validator.internal.metadata.raw.ConstrainedType;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.SetOperations;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Slf4j
public class WorkOrderServiceImpl extends ServiceImpl<DaWorkOrderDao, DaWorkOrderEntity> implements IWorkOrderService {

    @Resource
    private WorkOrderCenterFeignPlus workOrderCenterFeignPlus;

    @Autowired
    private DaWorkOrderDao daWorkOrderDao;

    @Autowired
    private DaEventDao daEventDao;

    @Autowired
    private DoctorFacade doctorFacade;

    @Resource
    private DoctorFeignPlus doctorFeignPlus;

    @Autowired
    private PatientFacade patientFacade;

    @Autowired
    private DaDoctorAssistantFacade daDoctorAssistantFacade;

    @Autowired
    private DrDepartmentFacade drDepartmentFacade;

    @Autowired
    private HospitalFacade hospitalFacade;

    @Autowired
    private DaGenerateOrderWhiteListDao daGenerateOrderWhiteListDao;

    @Autowired
    private MqMessageHandler mqMessageHandler;

    @Autowired
    private IRecomRemoteFeignClient recomRemoteFeignClient;

    @Autowired
    private RecomFeignPlus recomFeignPlus;

    @Resource
    private FollowFeignPlus followFeignPlus;

    @Autowired
    private ImServiceApi imServiceApi;

    @Autowired
    private ImChatRecordApi imChatRecordApi;

    @Resource
    private ImRemotePlus imRemotePlus;

    @Autowired
    private UcUserFacade ucUserFacade;

    @Autowired
    private IErpInfoRemoteFeignClient erpInfoRemoteFeignClient;

    @Autowired
    private DaWorkOrderTransferDao daWorkOrderTransferDao;

    @Autowired
    private DaWorkOrderDealHistoryDao daWorkOrderDealHistoryDao;

    @Autowired
    private ImFeignClient imFeignClient;

    @Resource
    private HealthDoctorFeignClient healthDoctorFeignClient;

    @Autowired
    private RemarkInfoFacade remarkInfoFacade;


    @Autowired
    private IWorkOrderCenterFeignClient workOrderCenterFeignClient;

    @Autowired
    private DaGenerateOrderBlackListDao daGenerateOrderBlackListDao;

    @Autowired
    private ICureFeignClient cureFeignClient;

    @Autowired
    private CureFeignPlus cureFeignPlus;

    @Autowired
    private WorkOrderEventService workOrderEventService;

    @Resource
    private IMedicalGuideRecordService medicalGuideRecordService;

    @Resource
    private PatientFeign patientFeign;

    @Resource
    private OrderRemoteApi orderRemoteApi;

    @Resource
    private IB2cFeignClient ib2cFeignClient;

    @Resource
    private LeTaoOrgCenterFeignPlus leTaoOrgCenterFeignPlus;

    @Resource
    private LetaoTaskRemotePlus letaoTaskRemotePlus;

    @Resource
    private IDaDoctorAssistantService daDoctorAssistantService;

    @Resource
    private IDaDoctorPatientRelationService daDoctorPatientRelationService;

    @Resource
    private DaDoctorAssistantFeignPlus daDoctorAssistantFeignPlus;

    @Resource
    private TcccRecordApi tcccRecordApi;

    @Resource
    private ImFeignPro imFeignPro;

    @Resource
    private UserFeignPlus userFeignPlus;

    @Resource
    private IDaPatientReplyWorkOrderRelationService daPatientReplyWorkOrderRelationService;

    @Resource
    private FinanceFeignPlus financeFeignPlus;

    @Autowired
    private IWorkOrderService workOrderService;

    @Autowired
    private IOperationRecordService operationRecordService;

    @Resource
    private ChatRecordPerformanceRole chatRecordPerformanceRole;
    @Resource
    private TcccRecordPerformanceRole tcccRecordPerformanceRole;

    @Resource
    private EventTraceFeignPlus eventTraceFeignPlus;
    @Resource
    private DataStatisticsFeignClientPlus dataStatisticsFeignClientPlus;
    @Resource
    private DaEvaluationWorkOrderService daEvaluationWorkOrderService;
    @Resource
    private IDaSatisfactionEvaluationService daSatisfactionEvaluationService;

    @Resource
    private IDoctorListService doctorListService;

    @Resource
    private ISmsInfoService iSmsInfoService;
    @Resource
    private FeedbackResultContext feedbackResultContext;

    @Resource
    private WorkOrderQualityProofService workOrderQualityProofService;

    @Resource
    private EventTraceSDK eventTraceSDK;

    @Resource
    private PhoneCallFeignPlus phoneCallFeignPlus;

    @Resource
    private ISmsInfoService smsInfoService;

    @Autowired
    private IRequireFollowWorkService requireFollowWorkService;

    @Resource
    private RestTemplate restTemplate;

    @Resource
    private ThirdPartyClientPlus thirdPartyClientPlus;

    @Resource
    private  IAiAgentBusinessService aiAgentBusinessService;

    @Resource
    private AIAssistantFeignPlus aiAssistantFeignPlus;

    @Resource
    private IWorkOrderTaskService workOrderTaskService;

    @Value("${rocketmq.doctor.assistant.sign.create.event.tag}")
    private String createMqTag;

    //复诊提醒工单
    @Value("${rocketmq.doctor.assistant.follow.up.remind.create.event.tag}")
    private String followUpRemindMqTag;

    @Value("${doctor.assistant.effectiveness.create.event.tag:tagId_effectiveness_create_event}")
    private String effectivenessMqTag;

    @Value("${rocketmq.doctor.assistant.sign.invalid.event.tag}")
    private String invalidMqTag;

    @Value("${doctor.assistant.send.event.topic}")
    private String sendTopic;

    @Value("${rocketmq.patient.send.reminder.template.msg.topic}")
    private String sendReminderTemplateMsgTopic;

    @Value("${da.work.order.limit:5}")
    private Integer workOrderLimit;

    @Value("${da.privatechat.workOrder.flag.expire.days:3}")
    private Long privateChatWorkOrderFlagExpireDays;

    /**
     * 一次工单分配数量限制
     */
    @Value("${once.work.order.limit:200}")
    private Integer onceWorkOrderLimit;


    @Value(value = "${doctor.assistant.on.duty.buffer.pool.threshold.value:20}")
    private Integer onDutyDoctorAssistantBufferPoolThresholdValue;

    @Value("${rocketmq.doctor.assistant.docking.event.topic}")
    private String privateChatTopic;
    /**
     * http://thirdwx.qlogo.cn/mmopen/Q3auHgzwzM44dhmUt4aUlhpVUXaYgiaLhsYqEGU7KFORhIyPIhOiaNTZpFASDqczDNJhf0pHUW3q7r2PfH6pzZoQ/132
     */
    @Value("${health.default.daHeadUrl}")
    private String defaultDaHeadUrl;

    @Value("${doctor.img-url.prefix}")
    private String doctorHeadUrlPrefix;

    @Value("${rocketmq.doctor.assistant.topic}")
    private String daWorkerOrderTopic;

    @Value("${pull.assistant.switch}")
    private boolean pullAssistantSwitch;

    @Value("${permission.userIds}")
    private String userIds;

    @Value("${rocketmq.doctor.assistant.work.order.finish.topic}")
    private String workOrderFinishTopic;

    @Value("${doctor.assistant.work.order.evaluation.topic:topId_work_order_evaluation}")
    private String evaluationTopic;
    @Value("${doctor.assistant.workorder.pop.information}")
    private String popInformation;

    @Value("${doctor.assistant.following.push.completed.event.tag}")
    private String followingPushCompletedEventTag;

    @Value(value = "${doctor.assistant.old-sign-for-order-switch:1}")
    private Integer oldSignForOrderSwitch;

    @Value("${work.order.needPush:}")
    private Set<Long> workOrderNeedPush;

    @Value("${doctor.assistant.work.order.finish.delayLevel:3}")
    private Integer finishDelayLevel;

    @Value("${doctor.assistant.isSendPerformanceRocketMq:0}")
    private Integer isSendPerformanceRocketMq;

    @Value("${rocketmq.doctor.assistant.rollback.doing.workorder.topic}")
    private String rollbackDoingWorkorderTopic;

    @Value("${rocketmq.doctor.assistant.allocate.one.workorder.topic}")
    private String allocateOneWorkorderTopic;

    @Value("${rocketmq.doctor.assistant.rollback.one.workorder.topic}")
    private String rollbackOneWorkorderTopic;

    @Value("${rollback.doing.workorder.delay.seconds:10800}")
    private Long rollbackDoingWorkorderDelaySeconds;

    @Value("${doctor.assistant.auto.rollback.timeout:1800}")
    private Integer rollbackTimeOut;

    @Value("${ChatRecordPerformanceRole.notMsgTypeList:-1}")
    private List<Integer> notMsgTypeList;

    @Value("${rocketmq.doctor.assistant.leTao.workOrder.topic}")
    private String leTaoWorkOrderMqTopic;

    @Value("${rocketmq.doctor.assistant.leTao.workOrder.tag}")
    private String leTaoWorkOrderMqTag;

    @Value("${leTao.workOrder.redis.timeOut:10}")
    private Integer leTaoWorkOrderRedisTimeOut;

    @Value("${workOrder.followup.Processtitle.all.unfinish:第二天0点，BD仍未完成，工单失效}")
    private String allFinishTask;

    @Value("${workOrder.followup.Processtitle.some.unfinish:第二天0点，BD部分完成，工单失效}")
    private String someFinishTask;

    @Value("${workOrder.suspend.number.limit:30}")
    private Integer workOrderSuspendNumberLimit;


    @Value("${new.followup.reminder.day:1}")
    private Integer newFollowupReminderDay;

    @Value("${workOrder.suspend.auto.workOrderBusinessTypes:33}")
    private String aotuSuspendWorkOrderBusinessTypes;

    @Value("${rocketmq.doctor.assistant.renewal.application.create.event.tag}")
    private String renewalApplicationCreateEventTag;

    @Value("${renewal.application.create.delay.seconds:10800}")
    private Long renewalApplicationCreateDelaySeconds;

    @Value("${doctor.assistant.phone.reach.time:6}")
    private Integer phoneReachTime;

    @Value("${workOrder.sub.task.pop.message:工单达成自动完成或已失效条件，可直接点击完成工单}")
    private String subTaskPopMessage;

    @Value("${batch.deal.data:200}")
    private Integer batchQuery;

    @Value("${batch.deal.temp.data:500}")
    private Integer batchCount;

    @Value("${batch.deal.build.daorder:300}")
    private Integer batchBuildDaOrderCount;

    @Value("${batch.save.sub.record:50}")
    private Integer batchSaveSubRecord;

    @Value("${create.da.workorder.switch:false}")
    private boolean onCreateDaOrder;

    @Value("${quality.inspection.button:false}")
    private boolean qualityInspectionButton;

    @Value("${medical.guide.ai.switch:true}")
    private boolean medicalGuideAISwitch;

    @Value("${patient.guide.delay.check.IMMsg.topic}")
    private String patientGuideDelayCheckIMMqMsgTopic;

    @Value("${patient.guide.delay.check.IMMsg.tag}")
    private String patientGuideDelayCheckIMMqMsgTag;

    @Value("${patient.guide.delay.check.IMMsg.Seconds:300}")
    private Integer patientGuideDelayCheckIMMqMsgSeconds;

    @Value("${rocketmq.doctor.assistant.require.follow.send.partition.num.key.minute:5}")
    private Integer sendRequirePartitionKey;

    @Value("${medical.guide.ai.url:http://192.168.0.3:8192/doctor_assistant.html}")
    private String medicalGuideAIUrl;

    @Value("#{'${doctor.assistant.follow.plan.status.list:0,1}'.split(',')}")
    private List<Integer> unFinishFollowPlanStatusList;

    @Value("#{'${doctor.assistant.timely.work.business.type.list:1,5,22,33,24,25,26}'.split(',')}")
    private List<Integer> timelyWorkBusinessTypeList;

    private static final String[] WEEK_DAYS = {"", "周日", "周一", "周二", "周三", "周四", "周五", "周六"};

    private final static Pattern pattern = Pattern.compile("^R");


    private final String assistantPatientGroupId = "assistantPatientGroupId";
    private final String doctorPatientGroupId = "doctorPatientGroupId";
    private final String manageAllotTime_desc = "manageAllotTime.desc";
    private final String manageAllotTime_asc = "manageAllotTime.asc";
    private final String createdAt_desc = "createdAt.desc";

    private final String manageStartTime_asc = "manageStartTime.asc";
    private final String manageStartTime_desc = "manageStartTime.desc";
    //工单分配-工作流编码
    private final String workOrderAllocateCode = "bpm.workOrderAllocate";

    // 复诊提醒工单弹窗时需要判断是否填写了患者未就诊原因
    private final List<Integer> reserveStateList = Arrays.asList(CureReserveConstant.RESERVE_STATE_TO_CONSULT, CureReserveConstant.RESERVE_STATE_OVERDUE);

    private final List<Integer> msgTypeList = Arrays.asList(MsgTypeEnum.TXT.getBusinessType(),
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

    @Resource
    private FollowupServiceApi followupServiceApi;

    @Autowired
    private DoctorAssistantMqService doctorAssistantMqService;

    @Autowired
    private ImGroupCommonApi imGroupCommonApi;

    @Autowired
    RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private RedisTemplate<String, String> redisStringTemplate;

    @Value("${health.da.medical.guide.msg.remind}")
    private String remindMsgContent;

    @Value("${health.da.medical.guide.msg.offerHelp}")
    private String offerHelpMsgContent;

    @Value("${health.da.medical.guide.msg.limit.minutes}")
    private Long medicalGuideLimitMinutes;

    @Value("${rocketmq.doctor.assistant.rollback.pending.workorder.topic}")
    private String rollbackPendingWorkorderTopic;

    @Value("${rocketmq.doctor.assistant.deal.waitingforallot.workorder.topic}")
    private String dealWaitingForWorkorderTopic;

    @Value("${rollback.pending.workorder.delay.seconds:600}")
    private Long rollbackPendingWorkorderDelaySeconds;

    @Value("${doctor.assistant.new.followup.reminder.tomorrow.partition.num.key.minute:5}")
    private Integer sendFollowupTomorrowPartitionNumKey;

    @Autowired
    UcUserSourceFacade ucUserSourceFacade;

    @Autowired
    private IExitGroupService exitGroupService;

    @Value("${health.da.healthInfo.message:很遗憾，您可能因为某些原因未能完善线下就诊信息，暂时⽆法为您提供全病程诊疗服务，  但后续您有任何问题都可以随时与我们联系。}")
    private String message;

    @Value(value = "${bs.patient.forceRemove:true}")
    private boolean patientForceRemove;

    @Value(value = "${pg.queryandexport.switch:false}")
    private boolean pgQueryAndExportSwitch;

    @Value(value = "${join.and.exit.group.switch:true}")
    private boolean joinAndExitGroupSwitch;

    @Value("#{'${workOrder.select.sort}'.split(',')}")
    private List<Integer> WORKORDER_SELECT_SORT;

    @Value("${doctor.assistant.new.follow.up.reminder.tomorrow.create.size:500}")
    private Integer reminderLimitSize;

    @Value("${doctor.assistant.new.follow.up.reminder.tomorrow.create.send.seconds:60}")
    private Integer reminderSendSeconds;

    @Value("${rocketmq.doctor.assistant.new.follow.up.reminder.tomorrow.send.topic}")
    private String reminderSendTopic;

    @Value("${workOrder.interval.error.time:5}")
    private Integer workOrderIntervalErrorTime;

    @Value("${doctor.assistant.require.follow.work.order.task.record:患者未绑定医生}")
    private String requireFollowRecordTask;

    @Value("${doctor.assistant.require.follow.work.order.task.da.submit:患者未绑定医生~%s天需求关怀中间再次发送消息需要服务}")
    private String requireFollowDaSubmitTask;

    @Value("${doctor.assistant.pre.generate.require.record.days:14}")
    private Integer preGeneratedRequireRecordDays;

    @Value("#{${doctor.assistant.require.follow.msg.send.content:{1:'您好，您的问题是否得到解决？如果没有，可以留言哦~施强健康医助非常希望能帮助到您！', 2:'您好，我是医生的线上助手，近期情况怎么样？方便的时候可以和我反馈一下您的情况；如需问诊，可以点击医生头像，选择“图文问诊”，进行留言，医生忙完后会尽快上线回复您~', 3:'您好，我是医生的线上助手，近期情况怎么样？方便的时候可以和我反馈一下您的情况；如需问诊，可以点击医生头像，选择“图文问诊”，进行留言，医生忙完后会尽快上线回复您~', 4:'您好，我是医生的线上助手，近期感觉怎么样？方便的时候可以和我反馈一下您的情况；如需问诊，可以点击医生头像，选择“图文问诊”，进行留言，医生忙完后会尽快上线回复您~', 5:'您好，我是医生的线上助手，近期感觉怎么样？方便的时候可以和我反馈一下您的情况；如需问诊，可以点击医生头像，选择“图文问诊”，进行留言，医生忙完后会尽快上线回复您~',7:'您好，我是医生的线上助手，近期感觉怎么样？方便的时候可以和我反馈一下您的情况；如需问诊，可以点击医生头像，选择“图文问诊”，进行留言，医生忙完后会尽快上线回复您~'}}}")
    private Map<Long, String> requireFollowMsgContent;

    @Value("${doctor.assistant.send.private.chat.quick.remark:系统对患者发送了需求关怀话术，患者已回复请进行服务，发送需求关怀的原因为}")
    private String sendPrivateChatQuickRemark;

    @Value("${doctor.assistant.require.private.chat.quick.remark:系统即将在%s向患者发送需求关怀话术，发送需求关怀的原因为}")
    private String requirePrivateChatQuickRemark;

    @Value("${doctor.assistant.require.send.quick.remark:发送短信时机恰逢免打扰时段，故短信暂未发送}")
    private String sendQuickRemark;

    @Value("${doctor.assistant.hospital.default.name:杭州桐庐施强互联网医院}")
    private String hospitalDefaultName;

    @Value("${doctor.assistant.hospital.default.url:https://file.drstrong.cn/frontend/hospital-zj/strong.png}")
    private String hospitalDefaultUrl;

    @Autowired
    private WorkOrderEventParent workOrderEventParent;

    @Autowired
    private IDaWorkOrderDataRecordService daWorkOrderDataRecordService;

    @Autowired
    private DhDoctorHelperFacade doctorHelperFacade;

    @Resource
    private PatientFeignPlus patientFeignPlus;

    @Resource
    private UserRemotePlus userRemotePlus;

    @Autowired
    private IAdSubTaskRecordService adSubTaskRecordService;

    @Resource
    private SystemAlarmProducer systemAlarmProducer;

    @Resource
    private ISubTaskService subTaskService;

    @Autowired
    private BdCureReserveOrderStrategy bdCureReserveOrderStrategy;

    @Resource
    private IAdSubTaskRecordLogService adSubTaskRecordLogService;

    @Resource
    private LogFeignPlus logFeignPlus;

    @Resource
    private SendMsgPlus sendMsgPlus;

    @Resource
    private IHelpPatientService helpPatientService;
    @Resource
    private FollowUpCardFeignPlus followUpCardFeignPlus;

    @Resource
    private WorkOrderQualityProofService workOrderProofService;

    @Resource
    private EmrRemotePlus emrRemotePlus;


    private static final List<Integer> INCLUDING_DOCTOR_GROUP_TYPE = Arrays.asList(ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue(),
            ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue(), ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue());

    private static final List<String> BD_PHONE_TYPE = Arrays.asList(PhoneTypeEnum.CALL_TO_BD_RECORD.getPhoneType(), PhoneTypeEnum.CALL_FROM_BD_RECORD.getPhoneType());

    // 定义中文关键字到英文关键字的映射
    private static final Map<String, String> QUALITY_INSPECTION = new HashMap<>();


    static {
        QUALITY_INSPECTION.put("医生", "Doctor");
        QUALITY_INSPECTION.put("BD", "Bd");
        QUALITY_INSPECTION.put("患者", "Patient");
    }

    @Override
    public Result<PageResult<WorkOrderVO>> workOrderList(WorkOrderRequest request) {
        if (StringUtils.isNotBlank(request.getUcDoctorName()) && StringUtils.isNotBlank(request.getUcPatientName())) {
            return Result.success(new PageResult<>(Collections.EMPTY_LIST, 0, 1, 1));
        }
//        return buildResult(workOrderHandler(request));
        return buildResult(workOrderHandlerNew(request));
    }

    @Override
    public Result<WorkOrderVO> workOrderById(WorkOrderRequest request) {
        Ensure.that(request.getWorkOrderId()).isNotNull().orThrowBusinessException(BizCodeEnum.WORK_ORDER_ID_CAN_NOT_BLANK);
//        List<WorkOrderVO> workOrderVOList = changeToVo(workOrderHandler(request).getRecords());
        List<WorkOrderVO> workOrderVOList = changeToVo(workOrderHandlerNew(request).getRecords());
        if (CollectionUtils.isNotEmpty(workOrderVOList)) {
            return Result.success(workOrderVOList.get(0));
        }
        return Result.success(new WorkOrderVO());
    }

//    private IPage<WorkOrderDetailDTO> workOrderHandler(WorkOrderRequest request) {
//        WorkOrderDTO workOrderDTO = new WorkOrderDTO();
//        workOrderDTO.setUcAssistantId(request.getUcAssistantId());
//        if (!Objects.equals(request.getWorkOrderId(), null)) {
//            workOrderDTO.setWorkOrderId(request.getWorkOrderId());
//        }
//        if (StringUtils.isNotBlank(request.getSearchName())) {
//            String searchName = SqlValidateUtil.paramDeal(request.getSearchName());
//            workOrderDTO.setSearchName(searchName);
//        }
//        workOrderDTO.setOrderStatus(request.getOrderStatus());
//        workOrderDTO.setManageCreateStartTime(getStartTime(request.getManageCreateTime()));
//        workOrderDTO.setManageCreateEndTime(getEndTime(request.getManageCreateTime()));
//        workOrderDTO.setManageAllotStartTime(getStartTime(request.getManageAllotTime()));
//        workOrderDTO.setManageAllotEndTime(getEndTime(request.getManageAllotTime()));
//        workOrderDTO.setManageStartStartTime(getStartTime(request.getManageStartTime()));
//        workOrderDTO.setManageStartEndTime(getEndTime(request.getManageStartTime()));
//        workOrderDTO.setManageEndStartTime(getStartTime(request.getManageEndTime()));
//        workOrderDTO.setManageEndEndTime(getEndTime(request.getManageEndTime()));
//        workOrderDTO.setEventType(request.getEventType());
//        workOrderDTO.setOrderBy(createdAt_desc);
//        Page<DaWorkOrderEntity> page = new Page<>(request.getPageNo(), request.getPageSize());
//        IPage<WorkOrderDetailDTO> returnPage = new Page<>();
//        if (Objects.equals(request.getRequestType(), WorkOrderConstant.WORK_ORDER_REQUEST_LIST)) {
//            if (Objects.equals(request.getOrderStatus(), WorkOrderConstant.ORDER_STATUS_TRANSFER)) {
//                //查询转交历史表
//                List<DaWorkOrderDealHistoryEntity> dealIdList = daWorkOrderDealHistoryDao.queryTransferHistory(workOrderDTO);
//                if (!dealIdList.isEmpty()) {
//                    workOrderDTO.setTransferDealIdList(dealIdList.stream().map(DaWorkOrderDealHistoryEntity::getId).collect(Collectors.toList()));
//                    workOrderDTO.setTransferWorkOrderIdList(dealIdList.stream().map(DaWorkOrderDealHistoryEntity::getWorkOrderId).collect(Collectors.toList()));
//                    //查询转交的工单集合
//                    returnPage = daWorkOrderDao.queryTransferWorkOrderList(page, workOrderDTO);
//                }
//            } else if (request.getOrderStatus() == null) {
//                //查询转交历史表
//                List<DaWorkOrderDealHistoryEntity> dealIdList = daWorkOrderDealHistoryDao.queryTransferHistory(workOrderDTO);
//                if (dealIdList.isEmpty()) {
//                    returnPage = daWorkOrderDao.queryWorkOrderList(page, workOrderDTO);
//                } else {
//                    workOrderDTO.setTransferDealIdList(dealIdList.stream().map(DaWorkOrderDealHistoryEntity::getId).collect(Collectors.toList()));
//                    workOrderDTO.setTransferWorkOrderIdList(dealIdList.stream().map(DaWorkOrderDealHistoryEntity::getWorkOrderId).collect(Collectors.toList()));
//                    //查询带有转交的工单集合
//                    returnPage = daWorkOrderDao.queryAllWorkOrderList(page, workOrderDTO);
//                }
//            } else {
//                returnPage = daWorkOrderDao.queryWorkOrderList(page, workOrderDTO);
//            }
//        } else {
//            returnPage = daWorkOrderDao.queryWorkOrderList(page, workOrderDTO);
//        }
//        return returnPage;
//    }

    private IPage<WorkOrderDetailDTO> workOrderHandlerNew(WorkOrderRequest request) {
        WorkOrderDTO workOrderDTO = new WorkOrderDTO();
        workOrderDTO.setUcAssistantId(request.getUcAssistantId());
        if (!Objects.equals(request.getWorkOrderId(), null)) {
            workOrderDTO.setWorkOrderId(request.getWorkOrderId());
        }
        if (StringUtils.isNotBlank(request.getSearchName())) {
            String searchName = SqlValidateUtil.paramDeal(request.getSearchName());
            workOrderDTO.setSearchName(searchName);
        }
        workOrderDTO.setOrderStatus(request.getOrderStatus());
        workOrderDTO.setManageCreateStartTime(getStartTime(request.getManageCreateTime()));
        workOrderDTO.setManageCreateEndTime(getEndTime(request.getManageCreateTime()));
        workOrderDTO.setManageAllotStartTime(getStartTime(request.getManageAllotTime()));
        workOrderDTO.setManageAllotEndTime(getEndTime(request.getManageAllotTime()));
        workOrderDTO.setManageStartStartTime(getStartTime(request.getManageStartTime()));
        workOrderDTO.setManageStartEndTime(getEndTime(request.getManageStartTime()));
        workOrderDTO.setManageEndStartTime(getStartTime(request.getManageEndTime()));
        workOrderDTO.setManageEndEndTime(getEndTime(request.getManageEndTime()));
        workOrderDTO.setEventType(request.getEventType());
        workOrderDTO.setOrderBy(createdAt_desc);
        IPage<WorkOrderDetailDTO> returnPage = new Page<>();
        if (Objects.equals(request.getRequestType(), WorkOrderConstant.WORK_ORDER_REQUEST_LIST)) {
            //工单列表查询
            workOrderListQuery(request, workOrderDTO, returnPage);
        } else {
            //工作台查询
            workOrderBenchQuery(request, workOrderDTO, returnPage);
        }
        return returnPage;
    }

    /**
     * 工单列表查询
     *
     * @param request
     * @param workOrderDTO
     * @param returnPage
     */
    private void workOrderListQuery(WorkOrderRequest request, WorkOrderDTO workOrderDTO, IPage<WorkOrderDetailDTO> returnPage) {
        List<WorkOrderDetailDTO> list;
        if (Objects.equals(request.getOrderStatus(), WorkOrderConstant.ORDER_STATUS_TRANSFER)) {
            list = queryTransferWorkOrder(workOrderDTO);
        } else if (request.getOrderStatus() == null) {
            list = queryCommonWorkOrder(request, workOrderDTO);
            List<WorkOrderDetailDTO> transferWorkOrderList = queryTransferWorkOrder(workOrderDTO);
            if (!transferWorkOrderList.isEmpty()) {
                list.addAll(transferWorkOrderList);
            }
        } else {
            list = queryCommonWorkOrder(request, workOrderDTO);
        }
        list = list.stream().sorted(Comparator.comparing(WorkOrderDetailDTO::getCreatedAt).reversed()).collect(Collectors.toList());
        returnPage.setRecords(PageUtil.setPage(list, request.getPageNo(), request.getPageSize()));
        returnPage.setTotal(list.size());
        returnPage.setCurrent(request.getPageNo());
    }

    /**
     * 查询常规工单
     *
     * @param request
     * @param workOrderDTO
     * @return
     */
    private List<WorkOrderDetailDTO> queryCommonWorkOrder(WorkOrderRequest request, WorkOrderDTO workOrderDTO) {
        List<WorkOrderDetailDTO> workOrderList = daWorkOrderDao.queryWorkOrderListNew(workOrderDTO);
        List<DaWorkOrderTransferEntity> transferEntityList = daWorkOrderTransferDao.queryNewTransferId(request.getUcAssistantId());
        workOrderList = workOrderList.stream().map(m -> {
            transferEntityList.stream().filter(m2 -> Objects.equals(m.getWorkOrderId(), m2.getWorkOrderId())).forEach(s -> m.setTransferId(s.getId()));
            return m;
        }).collect(Collectors.toList());
        return workOrderList;
    }

    /**
     * 历史转交工单查询
     *
     * @param workOrderDTO
     * @return
     */
    private List<WorkOrderDetailDTO> queryTransferWorkOrder(WorkOrderDTO workOrderDTO) {
        List<WorkOrderDetailDTO> list = new ArrayList<>();
        List<DaWorkOrderDealHistoryEntity> workOrderHistoryList = daWorkOrderDealHistoryDao.queryTransferHistory(workOrderDTO);
        if (!workOrderHistoryList.isEmpty()) {
            workOrderDTO.setTransferDealIdList(workOrderHistoryList.stream().map(DaWorkOrderDealHistoryEntity::getWorkOrderId).collect(Collectors.toList()));
            //查询历史转交的工单信息
            list = daWorkOrderDao.queryTransferWorkOrderListNew(workOrderDTO);
            list = list.stream().map(m -> {
                workOrderHistoryList.stream().filter(m2 -> Objects.equals(m.getWorkOrderId(), m2.getWorkOrderId())).forEach(s -> {
                    m.setTransferId(s.getTransferId());
                });
                return m;
            }).collect(Collectors.toList());
        }
        list.forEach(l -> l.setOrderStatus(WorkOrderConstant.ORDER_STATUS_TRANSFER));
        return list;
    }

    /**
     * 工作台查询
     *
     * @param request
     * @param workOrderDTO
     * @param returnPage
     */
    private void workOrderBenchQuery(WorkOrderRequest request, WorkOrderDTO workOrderDTO, IPage<WorkOrderDetailDTO> returnPage) {
        List<WorkOrderDetailDTO> list = queryCommonWorkOrder(request, workOrderDTO);
        if (Objects.equals(request.getOrderStatus(), WorkOrderConstant.ORDER_STATUS_WAIT_HANDLE)) {
            list.sort(Comparator.comparing(WorkOrderDetailDTO::getPriority).reversed()
                    .thenComparing(WorkOrderDetailDTO::getManageAllotTime).reversed());
        } else if (Objects.equals(request.getOrderStatus(), WorkOrderConstant.ORDER_STATUS_HANDLE)) {
            list.sort(Comparator.comparing(WorkOrderDetailDTO::getPriority).reversed()
                    .thenComparing(WorkOrderDetailDTO::getManageStartTime).reversed());
        }
        returnPage.setRecords(PageUtil.setPage(list, request.getPageNo(), request.getPageSize()));
        returnPage.setTotal(list.size());
        returnPage.setCurrent(request.getPageNo());
    }

    @Override
    public Result<PageResult<WorkOrderVO>> workbenchList(SimpleWorkOrderRequest request) {
        Ensure.that(request.getOrderStatus()).isNotNull().orThrowBusinessException(BizCodeEnum.ORDER_STATUS_CAN_NOT_BLANK);
        WorkOrderDTO workOrderDTO = new WorkOrderDTO();
        workOrderDTO.setOrderStatus(request.getOrderStatus());
        workOrderDTO.setUcAssistantId(request.getUcAssistantId());
        if (StringUtils.isNotBlank(request.getSearchName())) {
            if (Objects.equals(request.getSearchType(), WorkOrderConstant.SEARCH_TYPE_NAME)) {
                String searchName = SqlValidateUtil.paramDeal(request.getSearchName());
                workOrderDTO.setSearchName(searchName);
            } else if (Objects.equals(request.getSearchType(), WorkOrderConstant.SEARCH_TYPE_ORDER_ID)) {
                if (StringUtils.isNumeric(request.getSearchName())) {
                    try {
                        Long workOrderId = Long.parseLong(request.getSearchName());
                        workOrderDTO.setWorkOrderId(workOrderId);
                    } catch (NumberFormatException e) {
                        throw new BusinessException(BizCodeEnum.WORK_ORDER_PARAM_ERROR);
                    }
                } else {
                    throw new BusinessException(BizCodeEnum.WORK_ORDER_PARAM_ERROR);
                }
            } else {
                throw new BusinessException(BizCodeEnum.SEARCH_TYPE_ERROR);
            }
        }
        // 排序："待处理“状态按分配时间从新到旧，”处理中“状态按处理时间，下拉加载，默认显示10条
        if (Objects.equals(request.getOrderStatus(), StatusEnum.PENDING.getCode())) {
            workOrderDTO.setOrderBy(manageAllotTime_desc);
        } else if (Objects.equals(request.getOrderStatus(), StatusEnum.PROCESSING.getCode())) {
            workOrderDTO.setOrderBy(manageStartTime_desc);
        }
//        Page<DaWorkOrderEntity> page = new Page<>(request.getPageNo(), request.getPageSize());
//        IPage<WorkOrderDetailDTO> orderDetailDTOIPage = daWorkOrderDao.queryWorkOrderList(page, workOrderDTO);
        IPage<WorkOrderDetailDTO> returnPage = new Page<>();
        WorkOrderRequest workOrderRequest = new WorkOrderRequest();
        workOrderRequest.setPageNo(request.getPageNo());
        workOrderRequest.setPageSize(request.getPageSize());
        workOrderRequest.setUcAssistantId(request.getUcAssistantId());
        //工作台查询
        workOrderBenchQuery(workOrderRequest, workOrderDTO, returnPage);
        return buildResult(returnPage);
    }

    @Override
    public Result<WorkOrderCountVO> workbenchCount(SimpleWorkOrderRequest request) {
        WorkOrderDTO workOrderDTO = new WorkOrderDTO();
        workOrderDTO.setUcAssistantId(request.getUcAssistantId());
        workOrderDTO.setOrderStatus(StatusEnum.PENDING.getCode());
        Integer pendingCount = daWorkOrderDao.countWorkOrderList(workOrderDTO);
        workOrderDTO.setOrderStatus(StatusEnum.PROCESSING.getCode());
        Integer processingCount = daWorkOrderDao.countWorkOrderList(workOrderDTO);
        WorkOrderCountVO workOrderCountVO = new WorkOrderCountVO();
        workOrderCountVO.setPendingCount(pendingCount);
        workOrderCountVO.setProcessingCount(processingCount);
        return Result.success(workOrderCountVO);
    }

    private String formatStr(String businessId) {
        if (businessId.contains("&")) {
            int index = businessId.lastIndexOf("&");
            return businessId.substring(0, index);
        } else if (businessId.contains("*")) {
            int index = businessId.lastIndexOf("*");
            return businessId.substring(0, index);
        }
        return businessId;
    }

    @Override
    public Result<List<OrderStatusVO>> orderStatusList() {
        OrderStatusVO pending = new OrderStatusVO();
        pending.setOrderStatus(StatusEnum.PENDING.getCode());
        pending.setOrderStatusContent(StatusEnum.PENDING.getMessage());

        OrderStatusVO processing = new OrderStatusVO();
        processing.setOrderStatus(StatusEnum.PROCESSING.getCode());
        processing.setOrderStatusContent(StatusEnum.PROCESSING.getMessage());

        OrderStatusVO completed = new OrderStatusVO();
        completed.setOrderStatus(StatusEnum.COMPLETED.getCode());
        completed.setOrderStatusContent(StatusEnum.COMPLETED.getMessage());

        OrderStatusVO invalid = new OrderStatusVO();
        invalid.setOrderStatus(StatusEnum.INVALID.getCode());
        invalid.setOrderStatusContent(StatusEnum.INVALID.getMessage());
        List<OrderStatusVO> orderStatusVOList = new ArrayList<>();
        orderStatusVOList.add(pending);
        orderStatusVOList.add(processing);
        orderStatusVOList.add(completed);
        orderStatusVOList.add(invalid);
        return Result.success(orderStatusVOList);
    }

    @Override
    public Result<List<EventTypeVO>> eventTypeList() {
        Wrapper<DaEventEntity> daEventQuaryWrapper = Wrappers.<DaEventEntity>lambdaUpdate()
                .eq(DaEventEntity::getUseStatus, WorkOrderConstant.USE_STATUS_ALLOW);
        List<DaEventEntity> daEventEntityList = daEventDao.selectList(daEventQuaryWrapper);
        List<EventTypeVO> eventTypeVOList = daEventEntityList.stream().map(daEventEntity -> {
            EventTypeVO eventTypeVO = new EventTypeVO();
            eventTypeVO.setEventType(daEventEntity.getEventType());
            eventTypeVO.setEventTypeContent(buildEventTypeContent(daEventEntity.getStageContent(), daEventEntity.getEventTypeContent()));
            return eventTypeVO;
        }).collect(Collectors.toList());
        EventTypeVO eventTypeVO = new EventTypeVO();
        eventTypeVO.setEventType("");
        eventTypeVO.setEventTypeContent("全部");
        eventTypeVOList.add(0, eventTypeVO);
        return Result.success(eventTypeVOList);
    }

    private Date getStartTime(List<Date> manageTime) {
        if (CollectionUtils.isEmpty(manageTime)) {
            return null;
        }
        return manageTime.get(0);
    }

    private Date getEndTime(List<Date> manageTime) {
        if (CollectionUtils.isEmpty(manageTime)) {
            return null;
        }
        return manageTime.get(1);
    }

    private String buildEventTypeContent(String setageContent, String eventTypeContent) {
        return "[" + setageContent + "]" + eventTypeContent;
    }

    private Result<PageResult<WorkOrderVO>> buildResult(IPage<WorkOrderDetailDTO> orderDetaiDTOIPage) {
        List<WorkOrderVO> workOrderVOList = changeToVo(orderDetaiDTOIPage.getRecords());
        PageResult<WorkOrderVO> pageResult = new PageResult<>(workOrderVOList, (int) orderDetaiDTOIPage.getTotal(), (int) orderDetaiDTOIPage.getSize(), (int) orderDetaiDTOIPage.getCurrent());
        return Result.success(pageResult);
    }

    private List<WorkOrderVO> changeToVo(List<WorkOrderDetailDTO> workOrderDetailDTOList) {
        if (CollectionUtils.isEmpty(workOrderDetailDTOList)) {
            return Collections.EMPTY_LIST;
        }
        List<String> serialNumbers = workOrderDetailDTOList.stream().filter(e -> e.getBusinessId() != null).map(WorkOrderDetailDTO::getBusinessId).collect(Collectors.toList());
        List<String> serialNum = new ArrayList<>();
        serialNumbers.stream().forEach(e -> {
            if (startsWithUpper(e)) {
                serialNum.add(e);
            }
        });
        Map<String, Integer> stringIntegerMap = new HashedMap();
        if (serialNum.size() > 0) {
            stringIntegerMap = recomRemoteFeignClient.getPresNoteIfExistActivity(serialNum);
        }
        Map<String, Integer> finalStringIntegerMap = stringIntegerMap;
        return workOrderDetailDTOList.stream().map(workOrder -> {
            WorkOrderVO workOrderVO = new WorkOrderVO();
            workOrderVO.setWorkOrderId(workOrder.getWorkOrderId());
            workOrderVO.setEventContent(workOrder.getEventContent());
            workOrderVO.setEventTypeContent(buildEventTypeContent(workOrder.getStageContent(), workOrder.getEventTypeContent()));
            workOrderVO.setBeRemindedType(workOrder.getToBeRemindedType());
            workOrderVO.setBeRemindedUser(buildBeRemindedUserName(workOrder));
            workOrderVO.setUcDoctorId(workOrder.getUcDoctorId());
            workOrderVO.setUcDoctorName(getDoctorName(workOrder));
            workOrderVO.setUcPatientId(workOrder.getUcPatientId());
            workOrderVO.setUcPatientName(getPatientName(workOrder));
            workOrderVO.setOrderStatus(workOrder.getOrderStatus());
            workOrderVO.setSerialNumber(startsWithUpper(workOrder.getBusinessId()) ? formatStr(workOrder.getBusinessId()) : "");
            workOrderVO.setPrescriptionType(getPrescriptionType(workOrderVO.getSerialNumber()));
            workOrderVO.setActivityFlag(finalStringIntegerMap.get(workOrderVO.getSerialNumber()));
            workOrderVO.setOrderStatusContent(buildOrderStatusContent(workOrder.getOrderStatus()));
            workOrderVO.setManageAllotTimeString(DateUtil.formatDate(workOrder.getManageAllotTime()));
            workOrderVO.setManageEndTimeString(DateUtil.checkIsDefaultDate(DateUtil.formatDate(workOrder.getManageEndTime())));
            workOrderVO.setManageStartTimeString(DateUtil.checkIsDefaultDate(DateUtil.formatDate(workOrder.getManageStartTime())));
            workOrderVO.setManageExpireTimeString(DateUtil.checkIsDefaultDate(DateUtil.formatDate(workOrder.getManageExpireTime())));
            workOrderVO.setCreatedAtString(DateUtil.formatDate(workOrder.getCreatedAt()));
            workOrderVO.setAssistantPatientGroupId(workOrder.getAssistantPatientGroupId());
            workOrderVO.setDoctorPatientGroupId(workOrder.getDoctorPatientGroupId());
            workOrderVO.setTransferFlag(workOrder.getTransferFlag());
            workOrderVO.setTransferId(workOrder.getTransferId());
            workOrderVO.setPriority(workOrder.getPriority());
            workOrderVO.setEventId(workOrder.getEventId());
            workOrderVO.setBusinessId(workOrder.getBusinessId());
            return workOrderVO;
        }).collect(Collectors.toList());
    }

    private Integer getPrescriptionType(String prescriptionNum) {
        if (!"".equals(prescriptionNum)) {
            return StrUtil.startWith(prescriptionNum, DoctorAssistantConstant.OFFLINE_PRES_PREF) ? 1 : 0;
        }
        return null;
    }

    /**
     * 判断是否前缀为大写字母
     *
     * @param s
     * @return
     */
    private boolean startsWithUpper(String s) {
        return Pattern.compile("^[A-Z]").matcher(s).find();
    }

    private String getPatientName(WorkOrderDetailDTO workOrderDetailDTO) {
        if (workOrderDetailDTO.getUcPatientId() == null) {
            return "";
        }
        log.info("getPatientName:{}", workOrderDetailDTO);
        if (StringUtils.isNotBlank(workOrderDetailDTO.getUcPatientName())) {
            return workOrderDetailDTO.getUcPatientName();
        } else {
            if (StringUtils.isNotBlank(workOrderDetailDTO.getPatientNickName())) {
                return workOrderDetailDTO.getPatientNickName();
            } else {
                return workOrderDetailDTO.getUcPatientId() + "";
            }
        }
    }

    private String getDoctorName(WorkOrderDetailDTO workOrderDetailDTO) {
        if (StringUtils.isNotBlank(workOrderDetailDTO.getUcDoctorName())) {
            return workOrderDetailDTO.getUcDoctorName();
        } else {
            if (StringUtils.isNotBlank(workOrderDetailDTO.getUcDoctorNickname())) {
                return workOrderDetailDTO.getUcDoctorNickname();
            } else {
                if (Objects.equals(workOrderDetailDTO.getUcDoctorId(), null)) {
                    return "";
                } else {
                    return workOrderDetailDTO.getUcDoctorId().toString();
                }
            }
        }
    }

    private String getAssistantName(WorkOrderDetailDTO workOrderDetailDTO) {
        CommonResponse<GroupMemberVO> groupMembers = imFeignClient.getGroupMembers(workOrderDetailDTO.getDoctorPatientGroupId());
        if (groupMembers.isSuccess()) {
            return groupMembers.getData().getAssistantInfo().getUsername();
        }
        return StrUtil.EMPTY;
    }

    private String buildBeRemindedUserName(WorkOrderDetailDTO workOrderDetailDTO) {
        log.info("workOrderDetailDTO 转换异常参数：{}", workOrderDetailDTO);
        if (Objects.equals(workOrderDetailDTO.getToBeRemindedType(), 1)) {
            if (workOrderDetailDTO.getUcDoctorId() == null) {
                return "";
            }
            if (StringUtils.isBlank(workOrderDetailDTO.getUcDoctorName())) {
                return workOrderDetailDTO.getUcDoctorId() + "";
            } else {
                return workOrderDetailDTO.getUcDoctorName();
            }
        } else if (Objects.equals(workOrderDetailDTO.getToBeRemindedType(), 2)) {
            return getAssistantName(workOrderDetailDTO);
        }
        return getPatientName(workOrderDetailDTO);
    }

    private String buildOrderStatusContent(Integer orderStatus) {
        return StatusEnum.getEnumByCode(orderStatus).get().getMessage();
    }

    @Override
    public Result<Void> pendingChat(Long patientId, Long ucPatientId, String groupId) {
        log.info("待处理患者单聊请求参数:{}", patientId);
        if (patientId == null) {
            throw new DoctorAssistantException(BizCodeEnum.PATIENT_NOT_EXIST);
        }
        CommonResponse<PrivateChatGroupInfoVO> chatGroupInfoResponse = imServiceApi.getPrivateChatGroupInfo(groupId, ucPatientId);
        Long ucDoctorId = Long.valueOf(chatGroupInfoResponse.getData().getGroupBusinessId());
        Result<DoctorVO> result = doctorFacade.selectByUcUserId(ucDoctorId);
        if (!chatGroupInfoResponse.isSuccess() || chatGroupInfoResponse.getData() == null) {
            return Result.failed("获取群信息失败");
        }
        if (null == result && result.getData() == null) {
            return Result.failed("未获取到医生信息");
        }
        //存在私聊群，校验是否存在BD
        List<GroupMemberInfoVO> doctorAssistantInfos = filterGroupMembers(chatGroupInfoResponse.getData().getDoctorAssistantInfos(), GroupMemberContant.ASSISTANT);
        Result<BsUserDoctorVO> resultBsUserDoctor = ucUserFacade.selectByDoctorIdAndUdStatus(result.getData().getId(), 0);
        if (pullAssistantSwitch && null != resultBsUserDoctor && resultBsUserDoctor.getData() != null) {
            if (CollectionUtils.isEmpty(doctorAssistantInfos)) {
                Result<BsUserInfoVO> bsUserInfoResult = ucUserFacade.selectById(resultBsUserDoctor.getData().getBusinessId());
                BsUserInfoVO bsUserInfo = bsUserInfoResult.getData();
                //存在绑定BD，拉进私聊群
                GroupMemberDTO groupMemberDTO = createGroupMemberDTO(groupId, UserTypeEnum.ASSISTANT,
                        bsUserInfo.getUcUserId(), bsUserInfo.getId(), bsUserInfo.getUserName());
                CommonResponse<Void> addResponse = imServiceApi.addGroupMember(groupMemberDTO);
                if (!addResponse.isSuccess()) {
                    return Result.failed("bd加入群聊失败");
                }
            }
        }
        doctorHelperJoinPrivateGroup(chatGroupInfoResponse.getData(), groupId, ucDoctorId);
        return Result.success();
    }


    @Override
    public void doctorHelperJoinPrivateGroup(PrivateChatGroupInfoVO privateChatGroupInfoVO, String groupId, Long ucDoctorId) {
        List<GroupMemberInfoVO> doctorHelperInfos = filterGroupMembers(privateChatGroupInfoVO.getDoctorAssistantInfos(), GroupMemberContant.DOCTOR_HELPER);
        Result<List<DoctorHelperInfoVO>> helperResult = doctorHelperFacade.queryHelperInfoByUcDoctorId(ucDoctorId);
        if(helperResult.isSuccess() && CollectionUtils.isNotEmpty(helperResult.getData())){
            List<DoctorHelperInfoVO> helperInfoVOS = helperResult.getData();
            List<Long> existingHelperIds = new ArrayList<>();
            if (CollectionUtils.isNotEmpty(doctorHelperInfos)) {
                existingHelperIds = doctorHelperInfos.stream().map(GroupMemberInfoVO::getUcUserId).collect(Collectors.toList());
            }
            List<Long> finalExistingHelperIds = existingHelperIds;
            try {
                helperInfoVOS = helperInfoVOS.stream().filter(h -> !finalExistingHelperIds.contains(h.getUcUserId())).collect(Collectors.toList());
                helperInfoVOS.forEach(h -> {
                    GroupMemberDTO groupMemberDTO = createGroupMemberDTO(groupId, UserTypeEnum.DOCTOR_HELPER,
                            h.getUcUserId(), h.getId(), h.getRealName());
                    // 辅助账号加入医患群聊
                    CommonResponse<Void> joinResponse = imServiceApi.addGroupMember(groupMemberDTO);
                    if (!joinResponse.isSuccess()) {
                        log.warn("Helper account bound to doctor not successfully,msg:{}, groupId: {}, helperUcId: {}",joinResponse.getMsg(), groupId, h.getUcUserId());
                    }
                });
            } catch (Exception e){
                log.error("患者私聊辅助号加入私聊异常,groupId:{},msg:{}", groupId, e.getMessage());
            }
        } else {
            log.info("患者发起私聊,医生未绑定辅助号,groupId:{}", groupId);
        }
    }


    private List<GroupMemberInfoVO> filterGroupMembers(List<GroupMemberInfoVO> groupMemberInfoVOS, Integer identityType) {
        return groupMemberInfoVOS.stream().filter(i -> !i.getDeleteFlag() && identityType.equals(i.getIdentityType())).collect(Collectors.toList());
    }

    private GroupMemberDTO createGroupMemberDTO(String groupId, UserTypeEnum identityType, Long ucUserId, Long userId, String userName) {
        GroupMemberDTO groupMemberDTO = new GroupMemberDTO();
        groupMemberDTO.setGroupId(groupId);
        groupMemberDTO.setIdentityType(identityType.getValue());
        groupMemberDTO.setUserId(ucUserId);
        groupMemberDTO.setUsername(userName);
        groupMemberDTO.setOldUserId(userId);
        groupMemberDTO.setGroupRole(1);
        return groupMemberDTO;
    }

    @Override
    public Result<Void> generateMedicalGuideWorkOrder(Long patientId, Long ucPatientId, String groupId) {
        log.info("生成导诊导医工单，参数：patientId={}， ucPatientId={}， groupId={}", patientId, ucPatientId, groupId);
        // 校验
        StringBuilder errorMsg = new StringBuilder();
        if (!checkBeforeGenerateMedicalGuideWorkOrder(patientId, ucPatientId, groupId, errorMsg)) {
            return Result.failed(errorMsg.toString());
        }

        // 检查患者是否绑定了医生，如果还未绑定医生，生成此工单；如果已绑定医生，发送系统消息提示患者更换医助群咨询
        Result<LatestDoctorVO> latestDoctorResult = cureFeignClient.getLatestDoctor(ucPatientId);
        LatestDoctorVO latestDoctorVO = Optional.ofNullable(latestDoctorResult).map(Result::getData).orElse(null);
        boolean bindDoctor = Objects.nonNull(latestDoctorVO) && Objects.nonNull(latestDoctorVO.getUcDoctorId());
        if (!bindDoctor) {
            // 未绑定医生，直接生成导诊导医工单
            WorkOrderEventRequest request = new WorkOrderEventRequest();
            request.setRequest(GuideConsultCreateEventMqMsg.builder().ucPatientId(ucPatientId).guideConsultGroupId(groupId).build());
            request.setEventName(WorkOrderEventConstant.GUIDE_CONSULT_CREATE_EVENT);
            log.info("生成导诊导医工单，调用中台，参数={}", request);
            workOrderEventService.sendEventHandle(request);
            return Result.success();
        }

        // 已经绑定医生，推送消息
        pushMsgIfPatientBindDoctor(ucPatientId, groupId, latestDoctorVO.getUcDoctorId());
        return Result.success();
    }

    @Override
    public Result<Void> generateMedicalGuideWorkOrderByArtificial(Long patientId, Long ucPatientId, String groupId) {
        log.info("患者选择人工医助服务,生成导诊咨询工单,patientId={},ucPatientId={},groupId={}", patientId, ucPatientId, groupId);
        //信息校验
        StringBuilder errorMsg = new StringBuilder();
        if (!checkBeforeGenerateMedicalGuideWorkOrder(patientId, ucPatientId, groupId, errorMsg)) {
            return Result.failed(errorMsg.toString());
        }
        MedicalGuideRecordEntity medicalGuideRecordEntity = medicalGuideRecordService.getByUcPatientId(ucPatientId);
        if (Objects.isNull(medicalGuideRecordEntity) || Objects.isNull(medicalGuideRecordEntity.getWorkOrderId())) {
            log.warn("当前患者的导诊记录为空或已生成导诊工单,medicalGuideRecordEntity:{}", JSON.toJSONString(medicalGuideRecordEntity));
            return Result.success();
        }
        if (Objects.nonNull(medicalGuideRecordEntity.getUcDoctorId()) && medicalGuideRecordEntity.getUcDoctorId() > 0L) {
            log.warn("患者已绑定医生");
            return Result.success();
        }
        if (ObjectUtil.equals(medicalGuideRecordEntity.getCooperationType(), GuideCooperationTypeEnum.MANUAL_SERVICE.getCode())) {
            log.warn("当前已经是人工协助");
            return Result.success();
        }
        WorkOrderEventRequest request = new WorkOrderEventRequest();
        GuideConsultCreateEventMqMsg guideConsultCreateEventMqMsg = GuideConsultCreateEventMqMsg.builder()
                .ucPatientId(ucPatientId)
                .guideConsultGroupId(groupId)
                .triggerType(GuideWorkOrderTriggerTypeEnum.MANUAL_SERVICE.getCode())
                .userSource(medicalGuideRecordEntity.getUserSource())
                .build();
        request.setRequest(guideConsultCreateEventMqMsg);
        request.setEventName(WorkOrderEventConstant.GUIDE_CONSULT_CREATE_EVENT);
        String workOrderId = workOrderEventService.sendEventHandle(request);
        //更新患者导诊记录
        LambdaUpdateWrapper<MedicalGuideRecordEntity> updateWrapper = new LambdaUpdateWrapper<MedicalGuideRecordEntity>().eq(MedicalGuideRecordEntity::getUcPatientId, ucPatientId)
                .eq(MedicalGuideRecordEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .set(StrUtil.isNotBlank(workOrderId), MedicalGuideRecordEntity::getWorkOrderId, workOrderId)
                .set(MedicalGuideRecordEntity::getCooperationType, GuideCooperationTypeEnum.MANUAL_SERVICE.getCode())
                .set(MedicalGuideRecordEntity::getTriggerType, GuideWorkOrderTriggerTypeEnum.MANUAL_SERVICE.getCode())
                .set(MedicalGuideRecordEntity::getChangedAt, LocalDateTime.now());
        medicalGuideRecordService.update(updateWrapper);
        //数据埋点
        if (StrUtil.isNotBlank(workOrderId)) {
            PatientGuideTraceEventReq patientGuideTraceEventReq = PatientGuideTraceEventReq.builder()
                    .ucPatientId(medicalGuideRecordEntity.getUcPatientId())
                    .eventType(PatientGuideTraceEventTypeEnum.MANUAL_SERVICE.getValue())
                    .bussinessType(PatientGuideTraceEventTypeEnum.MANUAL_SERVICE.getValue())
                    .bussinessId(workOrderId)
                    .build();
            eventTraceSDK.preSaveBusinessEventRecord(new PatientGuideTraceEvent(), new PatientGuideTraceEventRecordFactory(patientGuideTraceEventReq, medicalGuideRecordEntity));
        }
        Map<String, Object> content = Maps.newHashMap();
        content.put("msg", "人工助手正在来的路上，请稍等");
        content.put("toPatient", "人工助手正在来的路上，请稍等");
        content.put("toDa", "人工助手正在来的路上，请稍等");
        imServiceApi.sendCustomMessageToGroupByDoctorAssistant(medicalGuideRecordEntity.getGroupId(), MsgTypeEnum.BD_COMING_GUIDE.getBusinessType().toString(), content);
        return Result.success();
    }

    @Override
    public Result<MedicalGuideInfoVO> enterMedicalGuideGroup(String groupId) {
        if (ObjectUtil.notEqual(UserUtil.getRole(), AccountTypeEnum.PATIENT.getValue())) {
            log.warn("当前沟通的角色不是患者");
            return Result.failed("当前沟通的角色不是患者");
        }
        Long ucPatientId = UserUtil.getUserId();
        MedicalGuideRecordEntity medicalGuideRecordEntity = medicalGuideRecordService.getByUcPatientId(ucPatientId);
        if (Objects.isNull(medicalGuideRecordEntity)) {
            log.warn("当前患者的导诊记录为空");
            return Result.success("当前患者的导诊记录为空");
        }
        MedicalGuideInfoVO medicalGuideInfoVO = MedicalGuideInfoVO.builder()
                .bindDoctorFlag(Objects.nonNull(medicalGuideRecordEntity.getUcDoctorId()) && medicalGuideRecordEntity.getUcDoctorId() > 0L)
                .useAIFlag(!GuideCooperationTypeEnum.MANUAL_SERVICE.getCode().equals(medicalGuideRecordEntity.getCooperationType()) && medicalGuideAISwitch)
                .build();
        if ((Objects.isNull(medicalGuideRecordEntity.getWorkOrderId()) || medicalGuideRecordEntity.getWorkOrderId() == 0L) &&
                (GuideCooperationTypeEnum.NONE.getCode().equals(medicalGuideRecordEntity.getCooperationType()) || GuideCooperationTypeEnum.AI_ASSIST.getCode().equals(medicalGuideRecordEntity.getCooperationType()))) {
            //未生成工单 && (当前为初始状态 ||(AI协助中 ))
            medicalGuideInfoVO.setShowmanualServiceButton(Boolean.TRUE);
        }
        // 绑定医生未生成工单 || 绑定医生且生成工单且工单完成
        if (medicalGuideInfoVO.getBindDoctorFlag() && (Objects.isNull(medicalGuideRecordEntity.getWorkOrderId()) || medicalGuideRecordEntity.getWorkOrderId() == 0L)) {
            medicalGuideInfoVO.setGuideCloseFlag(Boolean.TRUE);
        } else if (medicalGuideInfoVO.getBindDoctorFlag() && Objects.nonNull(medicalGuideRecordEntity.getWorkOrderId()) && medicalGuideRecordEntity.getWorkOrderId() > 0L) {
            QueryWorkOrderListReq req = new QueryWorkOrderListReq();
            req.setStates(Sets.newHashSet(WorkOrderStateTypeEnum.DOING.getCode(), WorkOrderStateTypeEnum.TO_BE_ALLOCATE.getCode(), WorkOrderStateTypeEnum.PENDING.getCode()));
            req.setBusinessTypes(Sets.newHashSet(WorkOrderBusinessTypeEnum.GUIDE_CONSULT.getCode(), WorkOrderBusinessTypeEnum.REQUIREMENT_TRACKING.getCode()));
            req.setUcPatientId(ucPatientId);
            List<WorkOrderInfoResp> workOrderInfoRespList = workOrderCenterFeignPlus.queryList(req);
            medicalGuideInfoVO.setGuideCloseFlag(CollectionUtil.isEmpty(workOrderInfoRespList));
        }
        if (medicalGuideInfoVO.getGuideCloseFlag()) {
            medicalGuideInfoVO.setUseAIFlag(Boolean.FALSE);
            medicalGuideInfoVO.setShowmanualServiceButton(Boolean.FALSE);
        }
        return Result.success(medicalGuideInfoVO);
    }

    @Override
    public Result<MedicalGuideCommunicationVO> medicalGuideCommunication(MedicalGuideCommunicationReq medicalGuideCommunicationReq) {
        log.info("start invoke medicalGuideCommunication medicalGuideCommunicationReq:{}", JSON.toJSONString(medicalGuideCommunicationReq));
        if (ObjectUtil.notEqual(UserUtil.getRole(), AccountTypeEnum.PATIENT.getValue())) {
            log.warn("当前沟通的角色不是患者");
            return Result.failed("当前沟通的角色不是患者");
        }
        Long ucPatientId = UserUtil.getUserId();
        //判断患者当前发送的消息是否是第一条 && 患者是否已经生成导诊咨询工单
        MedicalGuideRecordEntity medicalGuideRecordEntity = medicalGuideRecordService.getByUcPatientId(ucPatientId);
        if (Objects.isNull(medicalGuideRecordEntity)) {
            log.warn("当前患者的导诊记录为空,medicalGuideCommunicationReq:{}", JSON.toJSONString(medicalGuideCommunicationReq));
            return Result.failed("当前患者的导诊记录为空");
        }
        MedicalGuideCommunicationVO medicalGuideCommunicationVO = MedicalGuideCommunicationVO.builder()
                .useAIFlag(!GuideCooperationTypeEnum.MANUAL_SERVICE.getCode().equals(medicalGuideRecordEntity.getCooperationType()) && medicalGuideAISwitch)
                .createGuideResultFlag(StrUtil.isNotEmpty(medicalGuideRecordEntity.getSummaryId()))
                .build();
        //更新AI消息回复标记
        if (StrUtil.isNotEmpty(medicalGuideRecordEntity.getAiConversationId())) {
            Object object = redisTemplate.opsForValue().get("AI_GUIDE_MSGID:" + medicalGuideRecordEntity.getAiConversationId());
            if(Objects.nonNull(object)){
                CompletableFuture.supplyAsync(() -> imServiceApi.updateAIGuideReply(Long.valueOf((String) object)));
            }
        }
        //是否绑定医生
        if (Objects.nonNull(medicalGuideRecordEntity.getUcDoctorId()) && medicalGuideRecordEntity.getUcDoctorId() > 0L) {
            log.warn("患者已绑定医生");
            return Result.success(medicalGuideCommunicationVO);
        }
        if (medicalGuideRecordEntity.getWorkOrderId() == 0L && ObjectUtil.equals(GuideCooperationTypeEnum.MANUAL_SERVICE.getCode(), medicalGuideRecordEntity.getCooperationType())) {
            log.warn("患者当前为人工服务");
            return Result.success(medicalGuideCommunicationVO);
        }
        if (Objects.nonNull(medicalGuideRecordEntity.getWorkOrderId()) && medicalGuideRecordEntity.getWorkOrderId() > 0L) {
            log.info("当前已经生成导诊咨询工单");
            //已生成工单
            WorkOrderInfoRespDto workOrderDTO = workOrderCenterFeignPlus.queryWorkOrderById(medicalGuideRecordEntity.getWorkOrderId());
            List<Integer> stateList = Arrays.asList(WorkOrderState.TO_BE_ALLOCATE.getCode(), WorkOrderState.PENDING.getCode(), WorkOrderState.DOING.getCode());
            if (Objects.nonNull(workOrderDTO) && !stateList.contains(workOrderDTO.getState())) {
                //判断工单是否完成 - 已完成需生成需求跟踪工单
                RequireFollowWorkOrderMqMsg message = RequireFollowWorkOrderMqMsg.builder()
                        .guideConsultGroupId(medicalGuideRecordEntity.getGroupId())
                        .build();
                message.setUcPatientId(ucPatientId);
                doctorAssistantMqService.createRequireFollowWorkOrder(message);
            }
        } else {
            //还未生成工单 -> 发送五分钟未说话延迟检测MQ
            PatientGuideDelayCheckIMMqMsg guideDelayCheckIMMqMsg = PatientGuideDelayCheckIMMqMsg.builder()
                    .groupId(medicalGuideRecordEntity.getGroupId())
                    .patientUcId(ucPatientId)
                    .build();
            mqMessageHandler.sendSelfDefineDelayMsg(patientGuideDelayCheckIMMqMsgTopic, patientGuideDelayCheckIMMqMsgTag, patientGuideDelayCheckIMMqMsgSeconds, guideDelayCheckIMMqMsg);
        }
        if (ObjectUtil.equals(GuideCooperationTypeEnum.MANUAL_SERVICE.getCode(), medicalGuideRecordEntity.getCooperationType())) {
            return Result.success(medicalGuideCommunicationVO);
        }
        //ai开关判断
        if (!medicalGuideAISwitch) {
            log.warn("当前AI总开关已关闭,无法使用AI沟通");
            medicalGuideCommunicationVO.setShowmanualServiceButton(Boolean.TRUE);
            return Result.success(medicalGuideCommunicationVO);
        }
        //调用ai获取结果
        getAIReply(medicalGuideCommunicationVO, medicalGuideRecordEntity, medicalGuideCommunicationReq.getMsg());
        return Result.success(medicalGuideCommunicationVO);
    }

    /**
     * 调用AI服务接口
     *
     * @param medicalGuideRecordEntity
     * @param msg
     * @return
     */
    private void getAIReply(MedicalGuideCommunicationVO medicalGuideCommunicationVO, MedicalGuideRecordEntity medicalGuideRecordEntity, String msg) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        MedicalGuideAIReplayReq medicalGuideAIReplayReq = MedicalGuideAIReplayReq.builder().p(MedicalGuideAIReplayReq.MedicalGuideContent.builder()
                .conversation_id(medicalGuideRecordEntity.getAiConversationId())
                .content(msg)
                .build()).build();
        HttpEntity<String> requestEntity = new HttpEntity<>(JSON.toJSONString(medicalGuideAIReplayReq), headers);
        log.info("getAIRelay medicalGuideAIReplayReq:{}", JSON.toJSONString(medicalGuideAIReplayReq));
        ResponseEntity<MedicalGuideAIReplayVO> response = restTemplate.postForEntity(medicalGuideAIUrl, requestEntity, MedicalGuideAIReplayVO.class);
        log.info("getAIRelay response:{}", JSON.toJSONString(response));
        if (response.getStatusCode().equals(HttpStatus.OK.value()) && Objects.nonNull(response.getBody()) && response.getBody().getSuccess()) {
            return;
        }
        MedicalGuideAIReplayVO medicalGuideAIReplayVO = response.getBody();
        MedicalGuideAIReplayVO.MedicalGuideResult medicalGuideResult = medicalGuideAIReplayVO.getData().getResult();
        MedicalGuideAIReplayVO.FollowUpQuestionContent followUpQuestionContent = medicalGuideAIReplayVO.getData().getFollow_up_question_content();
        if (ObjectUtil.equals(MedicalGuideAIReplayVO.HAS_GUIDE_RESULT, followUpQuestionContent.getQuestion()) && StrUtil.isEmpty(medicalGuideRecordEntity.getSummaryId())) {
            //以医助-AI名义向导诊群发送消息
            CommonResponse<MsgVO> msgVOCommonResponse = imServiceApi.sendTextMessageToGroupWithGroupIdByAIAssistant(medicalGuideRecordEntity.getGroupId(), "您好，这是您的导诊结果。");
            medicalGuideCommunicationVO.setAiReplayMsgId(msgVOCommonResponse.getData().getMsgId());
            //生成工单
            WorkOrderEventRequest request = new WorkOrderEventRequest();
            GuideConsultCreateEventMqMsg guideConsultCreateEventMqMsg = GuideConsultCreateEventMqMsg.builder()
                    .ucPatientId(medicalGuideRecordEntity.getUcPatientId())
                    .guideConsultGroupId(medicalGuideRecordEntity.getGroupId())
                    .triggerType(GuideWorkOrderTriggerTypeEnum.AI_ASSIST.getCode())
                    .userSource(medicalGuideRecordEntity.getUserSource())
                    .build();
            request.setRequest(guideConsultCreateEventMqMsg);
            request.setEventName(WorkOrderEventConstant.GUIDE_CONSULT_CREATE_EVENT);
            String workOrderId = workOrderEventService.sendEventHandle(request);
            //生成导诊小结
            List<ChatRecordDTO> chatRecordDTOS = imFeignPro.whetherUsersChatInGroupsInfos(
                    Collections.singletonList(medicalGuideRecordEntity.getGroupId()),
                    medicalGuideRecordEntity.getUcPatientId(),
                    AccountTypeEnum.PATIENT.getValue(),
                    medicalGuideRecordEntity.getCreatedAt().atZone(ZoneId.of("Asia/Shanghai")).toInstant().toEpochMilli(),
                    System.currentTimeMillis(), Lists.newArrayList(MsgTypeEnum.IMG.getBusinessType()), null);
            List<String> imageList = Optional.ofNullable(chatRecordDTOS).orElse(Lists.newArrayList()).stream().map(s -> s.getBodies().get("url").toString()).collect(Collectors.toList());
            String summaryId = sendGuideResultChatSummary(medicalGuideResult, medicalGuideRecordEntity, workOrderId, imageList);
            Map<String, Object> content = Maps.newHashMap();
            content.put("msg", "人工助手正在来的路上，请稍等");
            content.put("toPatient", "人工助手正在来的路上，请稍等");
            content.put("toDa", "人工助手正在来的路上，请稍等");
            imServiceApi.sendCustomMessageToGroupByDoctorAssistant(medicalGuideRecordEntity.getGroupId(), MsgTypeEnum.BD_COMING_GUIDE.getBusinessType().toString(), content);
            //更新患者导诊记录
            LambdaUpdateWrapper<MedicalGuideRecordEntity> updateWrapper = new LambdaUpdateWrapper<MedicalGuideRecordEntity>().eq(MedicalGuideRecordEntity::getUcPatientId, medicalGuideRecordEntity.getUcPatientId())
                    .eq(MedicalGuideRecordEntity::getDelFlag, DelFlagEnum.NO.getValue())
                    .set(MedicalGuideRecordEntity::getAiConversationId, medicalGuideAIReplayVO.getData().getConversation_id())
                    .set(MedicalGuideRecordEntity::getSummaryId, summaryId)
                    .set(StrUtil.isNotBlank(workOrderId), MedicalGuideRecordEntity::getWorkOrderId, workOrderId)
                    .set(MedicalGuideRecordEntity::getCooperationType, GuideCooperationTypeEnum.MANUAL_SERVICE.getCode())
                    .set(MedicalGuideRecordEntity::getTriggerType, GuideWorkOrderTriggerTypeEnum.AI_ASSIST.getCode())
                    .set(MedicalGuideRecordEntity::getChangedAt, LocalDateTime.now());
            medicalGuideRecordService.update(updateWrapper);
            medicalGuideCommunicationVO.setCreateGuideResultFlag(Boolean.TRUE);
            redisTemplate.opsForValue().set("AI_GUIDE_RECOMMEND:" + medicalGuideRecordEntity.getUcPatientId() + StrUtil.C_COLON + workOrderId, JSON.toJSONString(medicalGuideResult), 7, TimeUnit.DAYS);
            //数据埋点
            if (StrUtil.isNotBlank(workOrderId)) {
                PatientGuideTraceEventReq patientGuideTraceEventReq = PatientGuideTraceEventReq.builder()
                        .ucPatientId(medicalGuideRecordEntity.getUcPatientId())
                        .eventType(PatientGuideTraceEventTypeEnum.CREATE_AI_GUIDE_RESULT.getValue())
                        .bussinessType(PatientGuideTraceEventTypeEnum.CREATE_AI_GUIDE_RESULT.getValue())
                        .bussinessId(workOrderId)
                        .correlationId(summaryId)
                        .summaryId(summaryId)
                        .intentionMedicalDoctor(medicalGuideResult.getIntention_medical_doctor())
                        .addressId(medicalGuideResult.getAddress_id())
                        .departmentId(medicalGuideResult.getDepartment_id())
                        .build();
                eventTraceSDK.preSaveBusinessEventRecord(new PatientGuideTraceEvent(), new PatientGuideTraceEventRecordFactory(patientGuideTraceEventReq, medicalGuideRecordEntity));
            }
        } else {
            //以医助-AI名义向导诊群发送自定义卡片消息
            Map<String, Object> content = Maps.newHashMap();
            content.put("question", followUpQuestionContent.getQuestion());
            content.put("options", followUpQuestionContent.getOptions());
            content.put("question_type", followUpQuestionContent.getQuestion_type());
            content.put("replyFlag", "false");
            CommonResponse<MsgVO> msgVOCommonResponse = imServiceApi.sendCustomMessageToGroupWithGroupIdByAIAssistant(ImAdminEnum.AI_ASSISTANT_ADMIN.getValue() ,medicalGuideRecordEntity.getGroupId(), MsgTypeEnum.AI_GUIDE_MSG.getBusinessType().toString(), content);
            medicalGuideCommunicationVO.setAiReplayMsgId(msgVOCommonResponse.getData().getMsgId());
            medicalGuideCommunicationVO.setShowmanualServiceButton(Boolean.TRUE);
            redisTemplate.opsForValue().set("AI_GUIDE_MSGID:" + medicalGuideAIReplayVO.getData().getConversation_id(), msgVOCommonResponse.getData().getMsgId(), 30, TimeUnit.MINUTES);
            if (StrUtil.isEmpty(medicalGuideRecordEntity.getAiConversationId())) {
                medicalGuideRecordService.update(new LambdaUpdateWrapper<MedicalGuideRecordEntity>()
                        .eq(MedicalGuideRecordEntity::getUcPatientId, medicalGuideRecordEntity.getUcPatientId())
                        .eq(MedicalGuideRecordEntity::getDelFlag, DelFlagEnum.NO.getValue())
                        .set(MedicalGuideRecordEntity::getAiConversationId, medicalGuideAIReplayVO.getData().getConversation_id())
                        .set(MedicalGuideRecordEntity::getCooperationType, GuideCooperationTypeEnum.AI_ASSIST.getCode())
                        .set(MedicalGuideRecordEntity::getChangedAt, LocalDateTime.now()));
                //数据埋点
                PatientGuideTraceEventReq patientGuideTraceEventReq = PatientGuideTraceEventReq.builder()
                        .ucPatientId(medicalGuideRecordEntity.getUcPatientId())
                        .eventType(PatientGuideTraceEventTypeEnum.START_AI_GUIDE.getValue())
                        .bussinessType(PatientGuideTraceEventTypeEnum.START_AI_GUIDE.getValue())
                        .bussinessId(medicalGuideAIReplayVO.getData().getConversation_id())
                        .build();
                eventTraceSDK.preSaveBusinessEventRecord(new PatientGuideTraceEvent(), new PatientGuideTraceEventRecordFactory(patientGuideTraceEventReq, medicalGuideRecordEntity));
            }
        }
    }

    /**
     * 生成导诊结果小结
     *
     * @param medicalGuideResult
     * @param medicalGuideRecordEntity
     * @param workOrderId
     * @return
     */
    private String sendGuideResultChatSummary(MedicalGuideAIReplayVO.MedicalGuideResult medicalGuideResult, MedicalGuideRecordEntity medicalGuideRecordEntity, String workOrderId, List<String> imageList) {
        GuideResultChatSummary resultChatSummary = GuideResultChatSummary.builder()
                .addressInfo(medicalGuideResult.getAddress())
                .addressId(medicalGuideResult.getAddress_id())
                .currentMedicalHistory(medicalGuideResult.getCurrent_medical_history())
                .antecedentHistory(medicalGuideResult.getAntecedent_history())
                .allergyHistory(medicalGuideResult.getAllergy_history())
                .medicalHistory(medicalGuideResult.getMedical_history())
                .intentionMedicalHospital(medicalGuideResult.getIntention_medical_hospital())
                .intentionMedicalDepartment(medicalGuideResult.getIntention_medical_department())
                .intentionMedicalDoctor(medicalGuideResult.getIntention_medical_doctor())
                .requiredDrugs(medicalGuideResult.getRequired_drugs())
                .sleepQuality(medicalGuideResult.getSleep_quality())
                .stoolCondition(medicalGuideResult.getStool_condition())
                .recommendDepartment(medicalGuideResult.getRecommend_department())
                .departmentId(medicalGuideResult.getDepartment_id())
                .imageList(imageList)
                .build();
        CreateChatSummaryVO createChatSummaryVO = new CreateChatSummaryVO();
        createChatSummaryVO.setWorkOrderIds(Lists.newArrayList(Long.valueOf(workOrderId)));
        createChatSummaryVO.setGroupId(medicalGuideRecordEntity.getGroupId());
        createChatSummaryVO.setGroupType(ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue());
        createChatSummaryVO.setContents(JSON.toJSONString(resultChatSummary));
        log.info("createAIChatSummary createChatSummaryVO:{}", JSON.toJSONString(createChatSummaryVO));
        return imServiceApi.createAIChatSummary(createChatSummaryVO).getData();
    }

    @Override
    public Result<GuideRecommendedInfoVO> guideRecommendedInfo(Long workOrderId) {
        MedicalGuideRecordEntity medicalGuideRecordEntity = medicalGuideRecordService.getByWorkOrderId(workOrderId);
        if (Objects.isNull(medicalGuideRecordEntity) || StrUtil.isEmpty(medicalGuideRecordEntity.getSummaryId())) {
            return Result.success(new GuideRecommendedInfoVO());
        }
        GuideRecommendedInfoVO recommendedDoctorInfoVO = GuideRecommendedInfoVO.builder().summaryInformFlag(medicalGuideRecordEntity.getInformFlag()).summaryId(medicalGuideRecordEntity.getSummaryId()).build();
        medicalGuideRecordService.updateGuideInformFlag(workOrderId);
        return Result.success(recommendedDoctorInfoVO);
    }

    @Override
    public Result<GuideRecommendedDoctorInfoVO> guideRecommendedDoctorInfo(Long workOrderId) {
        MedicalGuideRecordEntity medicalGuideRecordEntity = medicalGuideRecordService.getByWorkOrderId(workOrderId);
        if (Objects.isNull(medicalGuideRecordEntity) || StrUtil.isEmpty(medicalGuideRecordEntity.getSummaryId())) {
            return Result.success(new GuideRecommendedDoctorInfoVO());
        }
        medicalGuideRecordService.updateGuideInformFlag(workOrderId);
        String key = "AI_GUIDE_RECOMMEND:" + medicalGuideRecordEntity.getUcPatientId() + StrUtil.C_COLON + workOrderId;
        if (Objects.nonNull(redisTemplate.opsForValue().get(key))) {
            MedicalGuideAIReplayVO.MedicalGuideResult medicalGuideResult = JSON.parseObject((String) redisTemplate.opsForValue().get(key), MedicalGuideAIReplayVO.MedicalGuideResult.class);
            GuideRecommendedDoctorInfoVO recommendedDoctorInfoVO = GuideRecommendedDoctorInfoVO.builder()
                    .hasGuideRecommendedFlag(Boolean.TRUE)
                    .addressId(medicalGuideResult.getAddress_id())
                    .departmentId(medicalGuideResult.getDepartment_id())
                    .intentionMedicalDoctor(medicalGuideResult.getIntention_medical_doctor())
                    .build();
            redisTemplate.delete(key);
            return Result.success(recommendedDoctorInfoVO);
        } else {
            return Result.success(new GuideRecommendedDoctorInfoVO());
        }
    }

    @Override
    public GuideGroupInfoVO getGuideGroupId(Long doctorUcId) {
        LatestPrescriptionDoctorDTO latestDoctor = null;
        if (Objects.nonNull(doctorUcId)) {
            DoctorVO doctorVO = doctorFacade.selectByUcUserId(doctorUcId).getData();
            if (Objects.nonNull(doctorVO)) {
                latestDoctor = new LatestPrescriptionDoctorDTO();
                latestDoctor.setDoctorId(doctorVO.getId());
                latestDoctor.setUcDoctorId(doctorVO.getUcUserId());
            }
        } else {
            latestDoctor = patientFeign.getLatestDoctor(UserUtil.getUserId());
        }
        if (Objects.isNull(latestDoctor) || Objects.isNull(latestDoctor.getDoctorId())) {
            PatientGroupChatIdDTO group = imFeignPro.getPatientGroupChatIdByGroupType(UserUtil.getUserId(), null, ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue());
            return GuideGroupInfoVO.builder()
                    .groupId(group.getGuideConsultGroupId())
                    .groupType(ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue())
                    .build();
        } else {
            DoctorVO doctorVO = doctorFacade.selectById(latestDoctor.getDoctorId()).getData();
            PatientGroupChatIdDTO group = imFeignPro.getPatientGroupChatIdByGroupType(UserUtil.getUserId(), latestDoctor.getUcDoctorId(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
            return GuideGroupInfoVO.builder()
                    .groupId(group.getPrivateGroupId())
                    .groupType(ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue())
                    .doctorName(doctorVO.getName())
                    .build();
        }
    }

    @Override
    public void repairLatestGuideGroup(Long ucPatientId) {
        Map<Long, String> map = imGroupCommonApi.getLatestGuideGroupList().getData();
        log.info("待修复的导诊群信息:{}", JSON.toJSONString(map));
        if (CollectionUtil.isEmpty(map)) {
            return;
        }
        if (Objects.nonNull(ucPatientId) && Objects.nonNull(map.get(ucPatientId))) {
            repairGuideInfo(ucPatientId, map.get(ucPatientId));
            return;
        }
        map.forEach((id, groupId) -> {
            repairGuideInfo(id, groupId);
        });
    }

    @Override
    public String createFollowupWorkOrder(HospitalFollowupCreateMqMsg mqMsg) {
        //创建需求跟踪工单
        WorkOrderEventRequest<HospitalFollowupCreateMqMsg> request = new WorkOrderEventRequest<>();
        request.setEventName(WorkOrderEventConstant.HOSPITAL_FOLLOW_UP_CREATE_EVENT);
        request.setRequest(mqMsg);
        String workOrderId = workOrderEventService.sendEventHandle(request);

        //失效代办
        try{
            if (Objects.isNull(mqMsg)||Objects.isNull(mqMsg.getPatientInpInfoId())){
                return workOrderId;
            }
            HospitalFollowupPlanDetailCompleteRequest completeRequest = new HospitalFollowupPlanDetailCompleteRequest();
            completeRequest.setPatientInpInfoIds(Arrays.asList(mqMsg.getPatientInpInfoId()));
            thirdPartyClientPlus.multiCompletePlanDetailByPatientInpInfos(completeRequest);
        }catch (Exception e){
            log.error("失效代办三方调用失败");
        }

        return workOrderId;
    }

    private void repairGuideInfo(Long ucPatientId, String groupId) {
        LocalDateTime now = LocalDateTime.now();
        MedicalGuideRecordEntity medicalGuideRecordEntity = medicalGuideRecordService.getByUcPatientId(ucPatientId);
        if (Objects.nonNull(medicalGuideRecordEntity)) {
            return;
        }
        medicalGuideRecordEntity = MedicalGuideRecordEntity.builder()
                .ucPatientId(ucPatientId)
                .groupId(groupId)
                .userSource(3)
                .createdBy(ucPatientId)
                .createdAt(now)
                .changedAt(now)
                .changedBy(ucPatientId)
                .build();
        Result<LatestDoctorVO> latestDoctorResult = cureFeignClient.getLatestDoctor(ucPatientId);
        LatestDoctorVO latestDoctorVO = Optional.ofNullable(latestDoctorResult).map(Result::getData).orElse(null);
        if (Objects.nonNull(latestDoctorVO) && Objects.nonNull(latestDoctorVO.getUcDoctorId())) {
            medicalGuideRecordEntity.setUcDoctorId(latestDoctorVO.getUcDoctorId());
        }
        QueryWorkOrderListReq req = new QueryWorkOrderListReq();
        req.setUcPatientId(ucPatientId);
        req.setBusinessTypes(Sets.newHashSet(WorkOrderBusinessTypeEnum.GUIDE_CONSULT.getCode()));
        LinkedHashMap<String, SortedPageRequest.Direction> sortMap = Maps.newLinkedHashMap();
        sortMap.put("id", SortedPageRequest.Direction.DESC);
        req.setSortMap(sortMap);
        List<WorkOrderInfoResp> workOrderInfoRespList = workOrderCenterFeignPlus.queryList(req);
        if (CollectionUtils.isNotEmpty(workOrderInfoRespList)) {
            medicalGuideRecordEntity.setWorkOrderId(workOrderInfoRespList.iterator().next().getId());
            medicalGuideRecordEntity.setCooperationType(GuideCooperationTypeEnum.MANUAL_SERVICE.getCode());
            medicalGuideRecordEntity.setTriggerType(GuideWorkOrderTriggerTypeEnum.MANUAL_SERVICE.getCode());
        }
        medicalGuideRecordService.save(medicalGuideRecordEntity);
    }

    @Override
    public void sendRequireFollowMessage(RequireFollowSendPartitionMqMsg message) {
        if (Objects.isNull(message) || CollectionUtils.isEmpty(message.getSendMessageMqMsgList()) || Objects.isNull(message.getSendPartitionNum())) {
            return;
        }
        String redisKey = RedisKeyGenerator.getSendRequireFollowPartitionLockKey(Long.valueOf(message.getSendPartitionNum()));
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "sendRequireFollowMessage", sendRequirePartitionKey, TimeUnit.MINUTES);
        if (absent == null || !absent) {
            log.info("创建需求跟踪消息事件正在处理中:{}", message.getSendPartitionNum());
            return;
        }

        try {
            //获取id列表，根据id查询发放状态
            List<Long> idLists = message.getSendMessageMqMsgList().stream().map(RequireFollowSendMessageMqMsg::getId).distinct().collect(Collectors.toList());
            if (CollectionUtils.isEmpty(idLists)) {
                log.info("创建需求跟踪消息事件id列表不存在:{}", message);
                return;
            }
            RequireFollowListDTO requireFollowListDTO = new RequireFollowListDTO();
            requireFollowListDTO.setIdList(idLists);
            requireFollowListDTO.setRecordSendStatus(RequireFollowSendStatusEnum.WAIT_PUSH.getValue());
            List<RequireFollowResponseListVO> responseList = requireFollowWorkService.selectRequireFollowList(requireFollowListDTO);
            log.info("创建需求跟踪消息事件发放列表数据:{}", responseList);
            if (CollectionUtils.isEmpty(responseList)){
                log.info("创建需求跟踪消息不存在待发送的消息：{}",responseList);
                return;
            }
            sendRequireFollow(responseList,message.getSendMessageMqMsgList());
        } catch (Exception e) {
            log.error("创建需求跟踪消息发放失败message:{}", message);
        }
    }

    private String buildRequireFollowContent(Integer recordHitScene) {
        //根据命中类型发放话术
        if (StringUtils.isNotBlank(requireFollowMsgContent.get(recordHitScene.longValue()))){
            return requireFollowMsgContent.get(recordHitScene.longValue());
        }
        return null;
    }

    private void sendRequireFollow(List<RequireFollowResponseListVO> responseList, List<RequireFollowSendMessageMqMsg> sendMessageMqMsgList) {
        Map<Long, RequireFollowSendMessageMqMsg> idRequireFollowMap = sendMessageMqMsgList.stream().collect(Collectors.toMap(RequireFollowSendMessageMqMsg::getId, i -> i));
        //发放接口不支持批量，循环发放
        for (RequireFollowResponseListVO data : responseList) {
            //如果医生ucId为0，查询导诊群，如果存在查询患者私聊群
            String groupId = null;
            AdminMsgSendMonitoringDTO adminMsgSendMonitoringDTO = new AdminMsgSendMonitoringDTO();
            if (idRequireFollowMap.isEmpty() || Objects.isNull(idRequireFollowMap.get(data.getId())) || Objects.isNull(idRequireFollowMap.get(data.getId()).getRecordHitScene())) {
                log.info("发放列表消息为空，不发放：{}", data);
                continue;
            }
            Integer recordHitSceneNow = idRequireFollowMap.get(data.getId()).getRecordHitScene();
            String content = buildRequireFollowContent(recordHitSceneNow);
            if (StringUtils.isBlank(content)) {
                log.info("发放列表消息未找到标签内容:{} data:{}", recordHitSceneNow, data);
                continue;
            }
            adminMsgSendMonitoringDTO.setContent(content);
            if (Objects.isNull(data.getUcDoctorId()) || Objects.equals(data.getUcDoctorId(), YesNoEnum.NO.getValue().longValue())) {
                PatientGroupChatIdDTO group = imFeignPro.getPatientGroupChatIdByGroupType(data.getUcPatientId(), null, ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue());
                if (Objects.isNull(group) || StringUtils.isBlank(group.getGuideConsultGroupId())) {
                    continue;
                }
                groupId = group.getGuideConsultGroupId();
                adminMsgSendMonitoringDTO.setUcPatientId(data.getUcPatientId());
                adminMsgSendMonitoringDTO.setUcDoctorId(null);
                adminMsgSendMonitoringDTO.setGroupId(groupId);
                adminMsgSendMonitoringDTO.setCheckGroupTypeList(Lists.newArrayList(ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue()));
            } else {
                PatientGroupChatIdDTO group = imFeignPro.getPatientGroupChatIdByGroupType(data.getUcPatientId(), data.getUcDoctorId(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
                if (Objects.isNull(group) || StringUtils.isBlank(group.getPrivateGroupId())) {
                    continue;
                }
                groupId = group.getPrivateGroupId();
                adminMsgSendMonitoringDTO.setUcPatientId(data.getUcPatientId());
                adminMsgSendMonitoringDTO.setUcDoctorId(data.getUcDoctorId());
                adminMsgSendMonitoringDTO.setGroupId(groupId);
                adminMsgSendMonitoringDTO.setCheckGroupTypeList(Lists.newArrayList(ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue()));
            }

            //根据场景发放消息
            adminMsgSendMonitoringDTO.setBusinessJSON(JSONObject.toJSONString(data));
            sendMsgPlus.sendDelayMsgByAdminForRequireFollow(adminMsgSendMonitoringDTO);
        }
    }

    private void pushMsgIfPatientBindDoctor(Long ucPatientId, String groupId, Long ucDoctorId) {
        // 已绑定医生，24小时内只推送一次系统消息
        String redisKey = RedisConstant.getLimitPushMedicalGuideMsg2PatientPrefix(ucPatientId);
        if (Boolean.TRUE.equals(redisTemplate.hasKey(redisKey))) {
            log.warn("导诊导医，24小时内不重复给患者推送提示【更换医助群咨询】消息");
            return;
        }

        // 发送自定义消息到患者导诊群：【您好，有任何问题请找您专属的医生助手】
        System50Msg system50Msg = new System50Msg();
        system50Msg.setToPatient(remindMsgContent);
        system50Msg.setToDa("");
        CommonResponse<MsgVO> remindResponse = imServiceApi.sendCustomMessageToGroupByAdmin(groupId, MsgTypeEnum.MEDICAL_GUIDE_REMIND_PATIENT.getBusinessType() + "", BeanUtil.beanToMap(system50Msg));
        log.info("导诊导医发送提示患者自定义消息，结果={}", remindResponse);

        // 查询患者最近咨询医生对应的医助私聊群
        GroupBaseInfoVO privateGroup = imGroupCommonApi.getGroupBaseInfoByBusinessInfo(ucPatientId, String.valueOf(ucDoctorId), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
        log.info("导诊导医获取患者的私聊群，结果={}", privateGroup);
        if (privateGroup != null && StringUtils.isNotEmpty(privateGroup.getGroupId())) {
            // 发送提供帮助文本消息到患者的医助私聊群：【您好，请问有什么可以帮您？】
            CommonResponse<MsgVO> offerHelpResponse = imServiceApi.sendTextMessageToGroupWithGroupIdByDoctorAssistant(privateGroup.getGroupId(), offerHelpMsgContent);
            log.info("导诊导医发送提供帮助普通文本消息，结果={}", offerHelpResponse);
        } else {
            log.error("导诊导医获取患者的私聊群失败，ucPatientId={},ucDoctorId={}", ucPatientId, ucDoctorId);
        }

        // 缓存患者信息到redis，用来处理24小时内不能重复推送
        redisTemplate.opsForValue().set(redisKey, 1, medicalGuideLimitMinutes, TimeUnit.MINUTES);
    }

    private boolean checkBeforeGenerateMedicalGuideWorkOrder(Long patientId, Long ucPatientId, String groupId, StringBuilder errorMsg) {
        if (patientId == null || ucPatientId == null || StringUtils.isEmpty(groupId)) {
            errorMsg.append("参数错误");
            return false;
        }
        GroupBaseInfoVO group = imGroupCommonApi.getGroupBaseInfoByGroupId(groupId);
        if (group == null) {
            errorMsg.append("该群不存在");
            return false;
        }
        if (!Objects.equals(group.getGroupType(), ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue())) {
            errorMsg.append("非患者导诊群不处理");
            return false;
        }
        if (!Objects.equals(group.getOwner(), ucPatientId)) {
            errorMsg.append("群和患者不匹配");
            return false;
        }
        return true;
    }

    @Override
    public Result<HandleWorkOrderVO> handle(HandleOrderRequest request) {
        // 判断登录状态以及归属信息
        DaWorkOrderEntity workOrder = checkInvalid(request.getWorkOrderId(), new ArrayList<>());

        // 如果是立即处理 需要判断状态为待处理
        if (request.isHandleFlag() && !StatusEnum.PENDING.getCode().equals(workOrder.getOrderStatus())) {
            throw new BusinessException("当前工单不是待处理状态");
        }

        HandleWorkOrderVO vo = new HandleWorkOrderVO();
        boolean assistantPatientFlag = EventIdConstant.PATIENT_HAVE_QUESTION.equals(workOrder.getEventId());
        String groupId = assistantPatientFlag ? workOrder.getAssistantPatientGroupId() : workOrder.getDoctorPatientGroupId();

        vo.setEventId(workOrder.getEventId()).setAssistantPatientFlag(assistantPatientFlag)
                .setOrderStatus(workOrder.getOrderStatus()).setWorkOrderId(workOrder.getId());

        // rpc调用im服务查询
        WorkOrderGroupInfoVO workOrderGroupInfoVO = getWorkOrderGroupInfoVO(groupId);
        vo.setWorkOrderGroupInfo(workOrderGroupInfoVO);

        // 如果为立即处理 需要更新状态为处理中
        if (request.isHandleFlag()) {
            this.update(Wrappers.<DaWorkOrderEntity>lambdaUpdate()
                    .eq(DaWorkOrderEntity::getOrderStatus, StatusEnum.PENDING.getCode())
                    .eq(DaWorkOrderEntity::getId, workOrder.getId())
                    .set(DaWorkOrderEntity::getOrderStatus, StatusEnum.PROCESSING.getCode())
                    .set(DaWorkOrderEntity::getManageStartTime, new Date()));
        }

        vo.setAssistantPatientGroupId(Objects.equals(workOrder.getAssistantPatientGroupId(), "0") ? null : workOrder.getAssistantPatientGroupId());
        return Result.success(vo);
    }

    @Override
    public Result<Integer> finish(HandleOrderRequest request) {
        Long ucUserId = UserUtil.getUserId();
        // 控制同一用户同一操作不能同时进行
        String redisKey = RedisKeyGenerator.genFinishWorkOrderKey(request.getWorkOrderId(), ucUserId);
        // 不存在时赋值 value 并设置过期时间  如果成功，则继续  如果不成功，说明有正在执行的操作  这里需要考虑到等待的时候
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "FINISH", 10, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            return Result.failed("工单处理中，请稍后再试");
        }
        try {
            if (request.isCompatibleHandleFlag()) {
                CompleteEventReq req = new CompleteEventReq();
                req.setEventName(WorkOrderEventType.COMPLETE_EVENT.getName());
                req.setRequestId(IdWorker.getId());
                req.setWorkOrderId(request.getWorkOrderId());
                log.info("医助完成工单，workOrderId:{}", request.getWorkOrderId());
                req.setCompleteState(request.getCompleteState());
                cn.strong.common.base.Result<WorkOrderInfoRespDto> respDtoResult = workOrderCenterFeignClient.queryWorkOrderById(req.getWorkOrderId());
                WorkOrderInfoRespDto workOrderInfo = respDtoResult.getData();
                Ensure.that(workOrderInfo).isNotNull().orThrowBusinessException(BizCodeEnum.DA_WORK_ORDER_NOT_EXIST);
                req.setCompleteWay(WorkOrderCompleteWayConstant.COMPLETE_WAY_HANDLE);
                if (!Objects.equals(workOrderInfo.getState(), WorkOrderState.DOING.getCode())){
                    log.warn("当前工单工单状态不正确 request:{}",JSONObject.toJSONString(request));
                    return Result.success();
                }
                HealthExtraInfo extraInfo = parseExtraInfoJson(workOrderInfo.getExtraInfo());
                if (Objects.equals(WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT.getCode(), workOrderInfo.getBusinessType())) {
                    WorkOrderContent daContent = doctorAssistantMqService.getDAContent(extraInfo.getAssistantPatientGroupId(), ucUserId);
                    if (Objects.nonNull(daContent)) {
                        req.setContent(daContent);
                    }
                }
                if (Objects.equals(WorkOrderBusinessType.FOLLOWING_PUSH.getCode(), workOrderInfo.getBusinessType())
                && (CollectionUtils.isEmpty(workOrderNeedPush) || !workOrderNeedPush.contains(workOrderInfo.getId())) ) {
                    Integer needPush = checkFollowingPush(Arrays.asList(workOrderInfo));

                    if (!Objects.equals(needPush,0)){
                        return Result.success(needPush);
                    }
                }


                if (Objects.equals(WorkOrderBusinessType.PENDING_WHOLE_PATIENT_SERVICE.getCode(), workOrderInfo.getBusinessType())) {
                    Integer needPush = checkFullCourseServices(workOrderInfo);
                    if (!Objects.equals(needPush,0)){
                        return Result.success(needPush);
                    }
                }
                workOrderCenterFeignClient.sendEventHandle(convertJsonObject(req));
                sendWorkOrderFinishMq(workOrderInfo, ucUserId);
                sendEvaluationPushMqMsg(workOrderInfo);

                //完成工单时，新增患者私聊工单缓存
                setPatientChatWorkOrderRedisKey(workOrderInfo);
            } else {
                DaWorkOrderEntity workOrder = checkInvalid(request.getWorkOrderId(), Arrays.asList(StatusEnum.PROCESSING));
                Ensure.that(request.getUcDoctorId()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
                // 更新状态为已完成 更新完成时间
                this.update(Wrappers.<DaWorkOrderEntity>lambdaUpdate()
                        .eq(DaWorkOrderEntity::getOrderStatus, StatusEnum.PROCESSING.getCode())
                        .eq(DaWorkOrderEntity::getId, workOrder.getId())
                        .set(DaWorkOrderEntity::getOrderStatus, StatusEnum.COMPLETED.getCode())
                        .set(DaWorkOrderEntity::getManageEndTime, new Date()));

                finishOrderExitPrivateGroup(workOrder);
                //添加私聊完成事件
                List<DaWorkOrderEntity> entities = new ArrayList<>();
                entities.add(workOrder);
                List<DaWorkOrderEntity> entiti = entities.stream().
                        filter(e -> (e.getEventId().equals(DockingConstant.CREATE_PRIVATE_CHAT_TIME_OUT_EVENT)) || (e.getEventId().equals(DockingConstant.CREATE_PRIVATE_CHAT_EVENT))).collect(Collectors.toList());
                dockingEvent(entiti, DockingConstant.FINISH_EVENT);
            }
        } finally {
            redisTemplate.delete(redisKey);
        }
        return Result.success();
    }

    private void setPatientChatWorkOrderRedisKey(WorkOrderInfoRespDto workOrderInfo){
        HealthExtraInfo info = JSON.parseObject(workOrderInfo.getExtraInfo(), HealthExtraInfo.class);
        if (Objects.equals(workOrderInfo.getType(), WorkOrderType.DA_FOLLOW.getCode())
                && Objects.equals(workOrderInfo.getBusinessType(), WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT.getCode())
                &&Objects.nonNull(info)
                &&Objects.nonNull(info.getUcPatientId())
                &&Objects.nonNull(info.getUcDoctorId())) {
            String hasCreateRedisKey = RedisKeyGenerator.genPrivateChatPatientHasCreateMsgKey(info.getUcPatientId(), info.getUcDoctorId());
            Long timeRemainingTodayInSeconds = DateUtil.getTimeRemainingTodayInSeconds();
            redisTemplate.opsForValue().setIfAbsent(hasCreateRedisKey, hasCreateRedisKey, timeRemainingTodayInSeconds, TimeUnit.SECONDS);
        }
    }


    private Integer checkFullCourseServices(WorkOrderInfoRespDto workOrderInfoRespDto) {
        HealthExtraInfo healthExtraInfo = parseExtraInfoJson(workOrderInfoRespDto.getExtraInfo());
        FullCourseRecordResponse fullCourseRecordResponse = patientFeignPlus.selectByUcDoctorIdAndUcPatientId(healthExtraInfo.getUcDoctorId(), healthExtraInfo.getUcPatientId());
        if (null != fullCourseRecordResponse && null != fullCourseRecordResponse.getCourseServicesFlag() && 0 == fullCourseRecordResponse.getCourseServicesFlag()) {
            return 4;
        }
        return 0;
    }

    private Integer checkPhoneConsultService(WorkOrderInfoRespDto dto) {
        HealthExtraInfo extra = parseExtraInfoJson(dto.getExtraInfo());
        Long consultId = Optional.ofNullable(extra).map(HealthExtraInfo::getConsultId).orElse(null);
        ConsultReservationInfoResponse resp = consultId == null ? null : cureFeignPlus.getConsultReservationInfoByConsultId(consultId);
        return (resp != null
                && resp.getConsultStatus() == 5
                && resp.getCompletionStatus() == 0
                && StrUtil.isBlank(resp.getAdditionalNotes()))
                ? 9 : 0;
    }


    @Override
    public Integer checkFollowingPushByBach(BatchHandleOrderRequest request) {
        List<Long> ids = Optional.ofNullable(request.getHandleOrderRequestList()).orElse(Collections.emptyList())
                .stream().map(HandleOrderRequest::getWorkOrderId).collect(Collectors.toList());
        List<WorkOrderInfoRespDto> workOrderInfoRespDtos = workOrderCenterFeignPlus.queryWorkOrderByIds(ids);
        return checkFollowingPush(workOrderInfoRespDtos);
    }

    @Override
    public Integer checkFollowingPushByBach(List<Long> ids) {
        List<WorkOrderInfoRespDto> workOrderInfoRespDtos = workOrderCenterFeignPlus.queryWorkOrderByIds(ids);
        return checkFollowingPush(workOrderInfoRespDtos);
    }



    /**
     * 判断是否需要弹窗
     * @param workOrderInfoRespDtos
     * @return 1:弹处方判断 2：弹疗效跟踪  3：弹处方判断+疗效跟踪
     */
    public Integer checkFollowingPush(List<WorkOrderInfoRespDto> workOrderInfoRespDtos) {
        int needPush = 0;
        // 筛选出符合条件的工单
        List<WorkOrderInfoRespDto> filteredWorkOrders = Optional.ofNullable(workOrderInfoRespDtos)
                .orElse(Collections.emptyList())
                .stream()
                .filter(workOrderInfoRespDto -> Objects.equals(workOrderInfoRespDto.getBusinessType(), WorkOrderBusinessType.FOLLOWING_PUSH.getCode()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(filteredWorkOrders)){
            return needPush;
        }
        // 提取健康额外信息
        List<HealthExtraInfo> healthExtraInfos = filteredWorkOrders.stream()
                .map(workOrderInfo -> parseExtraInfoJson(workOrderInfo.getExtraInfo()))
                .collect(Collectors.toList());

        // 提取随访计划流水号和随访计划 ID
        List<Long> followUpPlanFlowId = healthExtraInfos.stream()
                .map(HealthExtraInfo::getFollowUpPlanFlowId)
                .collect(Collectors.toList());

        // 查询随访流程详情
        List<FollowUpPlanFlowDTO> followUpPlanFlowDTOS = followFeignPlus.selectFollowUpPlanFlowDTOByIdList(followUpPlanFlowId);

        if(CollectionUtils.isEmpty(followUpPlanFlowDTOS)){
            log.warn("没有查询到相关的随访 workOrderInfoRespDtos:{}",JSONObject.toJSONString(workOrderInfoRespDtos));
            return needPush;
        }

        // 提取处方笺编号 及 关联处方编号
        Map<Long, Set<String>> followUpIdRecommendSerialNumberMap = new HashMap<>();
        for (FollowUpPlanFlowDTO followUpPlanFlowDTO : followUpPlanFlowDTOS) {
            Long followUpPlanId = followUpPlanFlowDTO.getFollowUpPlanId();
            String serialNumber = followUpPlanFlowDTO.getSerialNumber();
            // 获取或创建 Set<String>，用于存储结果
            Set<String> serialNumberSet = followUpIdRecommendSerialNumberMap.computeIfAbsent(followUpPlanId, k -> new HashSet<>());
            if (pattern.matcher(serialNumber).find()){
                serialNumberSet.add(serialNumber);
            }
            List<String> relevancyPrescriptionList = Optional.ofNullable(followUpPlanFlowDTO.getRelevancyPrescriptionList())
                    .orElse(Collections.emptyList())
                    .stream()
                    .filter(i -> StringUtils.isNotBlank(i) && pattern.matcher(i).find())
                    .collect(Collectors.toList());

            serialNumberSet.addAll(relevancyPrescriptionList);
        }

        Set<String> recommendSerialNumberList = followUpIdRecommendSerialNumberMap.values().stream().flatMap(Set::stream).collect(Collectors.toSet());

        Map<String,PrescriptionEffectivenessDTO> prescriptionEffectivenessDTOMap = new HashMap<>();
        Map<String,MedicationRecomBO> recomBOMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(recommendSerialNumberList)){
            // 获取处方有效性 DTO 映射
            PrescriptionEffectivenessRequest prescriptionEffectivenessRequest = new PrescriptionEffectivenessRequest();
            prescriptionEffectivenessRequest.setRecommendSerialNumberList(new ArrayList<>(recommendSerialNumberList));
            prescriptionEffectivenessDTOMap = recomFeignPlus
                    .selectPrescriptionEffectivenessDTOByPrescriptionEffectivenessRequest(prescriptionEffectivenessRequest)
                    .stream()
                    .filter(dto -> !Objects.equals(dto.getFinalResult(), 0))
                    .collect(Collectors.toMap(PrescriptionEffectivenessDTO::getSerialNumber,i->i,(k1,k2)->k2));
            // 提取退款的处方信息
            List<MedicationRecomBO> recomBOResponseVO = recomFeignPlus.getRecomVOBySerialNumberList(new ArrayList<>(recommendSerialNumberList));
            recomBOMap = recomBOResponseVO.stream()
                    .filter(i->!Objects.equals(i.getRefundStatus(),0))
                    .collect(Collectors.toMap(MedicationRecomBO::getSerialNumber,i->i));
        }
        // 获取随访计划流水号 DTO 映射
        Map<Long, List<FollowUpPlanFlowDTO>> followUpPlanFlowDTOMap = followUpPlanFlowDTOS
                .stream()
                .collect(Collectors.groupingBy(FollowUpPlanFlowDTO::getFollowUpPlanId));

        Set<Long> followUpHad = followUpPlanFlowDTOS.stream()
                .filter(dto -> Objects.equals(dto.getFlowResultStatus(), 0))
                .map(FollowUpPlanFlowDTO::getFollowUpPlanId).collect(Collectors.toSet());
        for(WorkOrderInfoRespDto workOrderInfo : filteredWorkOrders){
            if (checkFollowingPushFollowUpPlanFlowDTO(workOrderInfo, followUpHad)){
                needPush=needPush+2;
                break;
            }
        }
        for(WorkOrderInfoRespDto workOrderInfo : filteredWorkOrders){
            if (checkFollowingPushPrescriptionEffectivenessDTO(workOrderInfo,followUpIdRecommendSerialNumberMap,prescriptionEffectivenessDTOMap,followUpPlanFlowDTOMap,recomBOMap)){
                needPush=needPush+1;
                break;
            }
        }

        return needPush;
    }

    public boolean checkFollowingPushFollowUpPlanFlowDTO(WorkOrderInfoRespDto workOrderInfo,  Set<Long> followUpHad){
        HealthExtraInfo extraInfo = parseExtraInfoJson(workOrderInfo.getExtraInfo());
        return followUpHad.contains(extraInfo.getFollUpPlanId());
    }

    /**
     * 判断：
     * 1、为最后一次随访流程
     *   for each 每一个 相关的处方
     *   如果处方未被 评价 且未被售后
     * @param workOrderInfo 工单信息
     * @param prescriptionEffectivenessDTOMap 已经被评价的处方
     * @param followUpPlanFlowDTOListMap 随访流程
     * @param recomBOMap 被售后的处方
     * @return
     */
    public boolean checkFollowingPushPrescriptionEffectivenessDTO(WorkOrderInfoRespDto workOrderInfo,
                                                                  Map<Long, Set<String>> followUpIdRecommendSerialNumberMap,
                                                                  Map<String,PrescriptionEffectivenessDTO>  prescriptionEffectivenessDTOMap ,
                                                                  Map<Long, List<FollowUpPlanFlowDTO>> followUpPlanFlowDTOListMap,
                                                                  Map<String,MedicationRecomBO> recomBOMap){
        HealthExtraInfo extraInfo = parseExtraInfoJson(workOrderInfo.getExtraInfo());
        // 提取处方笺编号
        Set<String> recommendIds = followUpIdRecommendSerialNumberMap.get(extraInfo.getFollUpPlanId());
        List<FollowUpPlanFlowDTO> followUpPlanFlowDTOS = followUpPlanFlowDTOListMap.get(extraInfo.getFollUpPlanId());
        if (CollectionUtils.isEmpty(followUpPlanFlowDTOS)) {
            return false;
        }
        // 提取随访流程
        Map<Long,FollowUpPlanFlowDTO> followUpPlanFlowDTOMap = followUpPlanFlowDTOS.stream().collect(Collectors.toMap(FollowUpPlanFlowDTO::getId,i->i));
        FollowUpPlanFlowDTO followUpPlanFlow = followUpPlanFlowDTOMap.get(extraInfo.getFollowUpPlanFlowId());
        // 判断是否是为最后一次随访流程
        if (!Objects.equals(followUpPlanFlow.getIsLast(),1)){
            return false;
        }
        for (String recommendId :recommendIds){
            PrescriptionEffectivenessDTO prescriptionEffectivenessDTO = prescriptionEffectivenessDTOMap.get(recommendId);
            MedicationRecomBO recomBO = recomBOMap.get(recommendId);
            if (Objects.isNull(prescriptionEffectivenessDTO) && Objects.isNull(recomBO)){
                log.info("处方:{} 未判定疗效且未被售后",recommendId);
                return true;
            }
        }
        return false;
    }

    /**
     * 导诊群绑定医生且健管退群后，对该患者做退群操作
     * @param ucPatientId 患者ucId
     */
    public void patientLeaveGroup(@NonNull Long ucPatientId){
        log.info("导诊群绑定医生且健管退群后，对该患者做退群操作；patientId :{}",ucPatientId);
        if (!patientForceRemove){
            log.warn("导诊群绑定医生且健管退群后，对该患者做退群操作 配置关闭");
            return;
        }
        // 查询患者导诊群
        PatientGroupChatIdDTO patientGroupChatIdDTO = getGroupInfo(ucPatientId,null);
        if (patientGroupChatIdDTO == null || StringUtils.isBlank( patientGroupChatIdDTO.getGuideConsultGroupId() )){
            log.info("导诊群绑定医生且健管退群后，对该患者做退群操作;未查询导诊群");
            return;
        }
        String guideConsultGroupId = patientGroupChatIdDTO.getGuideConsultGroupId();
        Result<LatestDoctorVO> latestDoctorResult = cureFeignClient.getLatestDoctor(ucPatientId);
        LatestDoctorVO latestDoctorVO = Optional.ofNullable(latestDoctorResult).map(Result::getData).orElse(null);
        boolean bindDoctor = Objects.nonNull(latestDoctorVO) && Objects.nonNull(latestDoctorVO.getUcDoctorId());
        if (!bindDoctor){
            log.info("导诊群绑定医生且健管退群后，对该患者做退群操作;未绑定医患关系");
            return;
        }
        log.info("将患者移除导诊群 guideConsultGroupId:{} , ucPatientId:{}",guideConsultGroupId,ucPatientId);
        CommonResponse<Void> commonResponse1 =  imServiceApi.forceRemove(guideConsultGroupId);
        log.info("将患者移除导诊群成功:{}",commonResponse1);
    }

    public PatientGroupChatIdDTO getGroupInfo(Long ucPatientId, Long ucDoctorId) {
        CommonResponse<PatientGroupChatIdDTO> response = imServiceApi.getPatientGroupChatId(ucPatientId, ucDoctorId);
        if (response.isSuccess() && response.getData() != null) {
            return response.getData();
        } else {
            return new PatientGroupChatIdDTO();
        }
    }

    /**
     * 发送工单完成MQ，仅限于 健管手动完成
     */
    private void sendWorkOrderFinishMq(WorkOrderInfoRespDto workOrderInfo,Long ucUserId){
        if (!Objects.equals(isSendPerformanceRocketMq,0)){
            WorkCompleteMsg message =  BeanUtil.copyProperties(workOrderInfo, WorkCompleteMsg.class);
            message.setStartTime(DateUtils.localDateTimeToDate(workOrderInfo.getStartTime()));
            message.setTimeoutTime(DateUtils.localDateTimeToDate(workOrderInfo.getTimeoutTime()));
            message.setDealTime(DateUtils.localDateTimeToDate(workOrderInfo.getDealTime()));
            message.setCreatedOn(DateUtils.localDateTimeToDate(workOrderInfo.getCreatedOn()));
            message.setModifiedOn(DateUtils.localDateTimeToDate(workOrderInfo.getModifiedOn()));
            message.setState(WorkOrderState.FINISHED.getCode());
            HealthExtraInfo info = JSON.parseObject(workOrderInfo.getExtraInfo(), HealthExtraInfo.class);
            info.setCompleteWay(WorkOrderCompleteWayConstant.COMPLETE_WAY_HANDLE);
            message.setExtraInfo(JSON.toJSONString(info));
            // 赋值完成时间为当前时间
            message.setCompleteTime(new Date());
            // 赋值完成医生助手UCID
            message.setUcCompleteDoctorAssistantId(ucUserId);
            message.setMqSource(WorkCompleteMsg.MQ_SOURCE_ROCKETMQ);
            log.info("发送健管绩效计算MQ workOrderId:{}", message.getId());
            mqMessageHandler.sendDelyMsg(workOrderFinishTopic, "",finishDelayLevel, message);
        }
    }

    /**
     * 满意度评价卡片推送MQ
     */
    private void sendEvaluationPushMqMsg(WorkOrderInfoRespDto workOrderInfo){
        EvaluationPushMqMsg mqMsg = new EvaluationPushMqMsg();
        mqMsg.setWorkOrderId(workOrderInfo.getId());
        mqMsg.setPushType(EvaluationPushMqMsg.PUSH_TYPE_FINISH);
        log.info("发送满意度卡片判断MQ workOrderId:{}", workOrderInfo.getId());
        mqMessageHandler.sendMsg(evaluationTopic, null, mqMsg);
    }

    /**
     * 满意度评价卡片推送MQ
     */
    private void sendEvaluationPushMqMsg(Long workOrderId){
        EvaluationPushMqMsg mqMsg = new EvaluationPushMqMsg();
        mqMsg.setWorkOrderId(workOrderId);
        mqMsg.setPushType(EvaluationPushMqMsg.PUSH_TYPE_FINISH);
        log.info("发送满意度卡片判断MQ workOrderId:{}", workOrderId);
        mqMessageHandler.sendMsg(evaluationTopic, null, mqMsg);
    }

    /**
     * 满意度评价卡片推送MQ
     */
    private void sendEvaluationPushMqMsg(WorkOrderInfoResp workOrderInfo){
        EvaluationPushMqMsg mqMsg = new EvaluationPushMqMsg();
        mqMsg.setWorkOrderId(workOrderInfo.getId());
        mqMsg.setPushType(EvaluationPushMqMsg.PUSH_TYPE_TRANSFER);
        log.info("发送满意度卡片判断MQ workOrderId:{}", workOrderInfo.getId());
        mqMessageHandler.sendMsg(evaluationTopic, null, mqMsg);
    }

    /**
     * 满意度评价卡片推送MQ
     */
    private void sendEvaluationPushMqMsg(Long workOrderId, Boolean systemSend) {
        EvaluationPushMqMsg mqMsg = new EvaluationPushMqMsg();
        mqMsg.setWorkOrderId(workOrderId);
        mqMsg.setPushType(EvaluationPushMqMsg.PUSH_TYPE_TRANSFER);
        mqMsg.setEvaluationPushType(1);
        log.info("autoComplete evaluationPush 发送满意度卡片判断MQ workOrderId:{},evaluationPushType={}", workOrderId, systemSend);
        mqMessageHandler.sendMsg(evaluationTopic, null, mqMsg);
    }


    @Override
    public Result<Void> finishBySystem(HandleOrderRequest request) {
        DaWorkOrderEntity workOrder = checkInvalid(request.getWorkOrderId(), Arrays.asList(StatusEnum.PROCESSING));
        // 更新状态为已完成 更新完成时间
        this.update(Wrappers.<DaWorkOrderEntity>lambdaUpdate()
                .eq(DaWorkOrderEntity::getOrderStatus, StatusEnum.PROCESSING.getCode())
                .eq(DaWorkOrderEntity::getId, workOrder.getId())
                .set(DaWorkOrderEntity::getOrderStatus, StatusEnum.COMPLETED.getCode())
                .set(DaWorkOrderEntity::getManageEndTime, new Date()));
        return Result.success();
    }

    @Override
    public Result<Void> finishBySystemWithoutUser(HandleOrderRequest request, Integer orderStatus) {
//        DaWorkOrderEntity workOrder = checkInvalidWithOutUser(request.getWorkOrderId(), Arrays.asList(StatusEnum.PROCESSING));
        // 更新状态为已完成 更新完成时间
        this.update(Wrappers.<DaWorkOrderEntity>lambdaUpdate()
//                .eq(DaWorkOrderEntity::getOrderStatus, StatusEnum.PROCESSING.getCode())
                .eq(DaWorkOrderEntity::getId, request.getWorkOrderId())
                .set(DaWorkOrderEntity::getOrderStatus, orderStatus)
                .set(DaWorkOrderEntity::getManageEndTime, new Date()));
        return Result.success();
    }

    @Override
    public Result<PatientDaGroupVO> chatToPatient(PatientDaChatRequest request) {
        // rpc查询
        Long userId = UserUtil.getUserId();
        /*Long userId = 7041587L;*/
        if (userId == null) {
            throw new DoctorAssistantException(BizCodeEnum.LOGIN_INVALID);
        }
        Result<DaDoctorAssistantVO> daDoctorAssistantVoResult = daDoctorAssistantFacade.selectByUcUserId(userId);
        // Result<DoctorVO> doctorVoResult = doctorFacade.selectByUcUserIdAndAccountStatus(request.getUcDoctorId(), 0);
        Result<DoctorSimpleUserInfoResponse> doctorVoResult = doctorFacade.selectDoctorSimpleUserInfoByUcUserId(request.getUcDoctorId());
        if (daDoctorAssistantVoResult == null || doctorVoResult == null) {
            throw new DoctorAssistantException(BizCodeEnum.DA_NOT_EXIST);
        }
        Result<List<PatientVO>> patientListVoResult = patientFacade.selectByUcUserIds(Collections.singletonList(request.getUcPatientId()));
        List<PatientVO> patients = new ArrayList<>();
        if (patientListVoResult == null || CollectionUtils.isEmpty(patientListVoResult.getData())) {
            throw new DoctorAssistantException(BizCodeEnum.PATIENT_NOT_EXIST);
        } else {
            patients = patientListVoResult.getData();
        }
        PatientVO patient = patients.get(0);
        DaWorkOrderEntity workOrder = null;
        // 如果医助点击了私聊患者，则更新私聊groupId
        if (request.getWorkOrderId() != null) {
            workOrder = this.getById(request.getWorkOrderId());
            if (workOrder == null) {
                throw new DoctorAssistantException(BizCodeEnum.DA_WORK_ORDER_NOT_EXIST);
            }
            if (!workOrder.getUcDoctorId().equals(request.getUcDoctorId())) {
                throw new DoctorAssistantException(BizCodeEnum.WORK_ORDER_PARAM_ERROR);
            }
        }
        String username = StrUtil.isNotEmpty(patient.getName()) ? patient.getName()
                : (StrUtil.isNotEmpty(patient.getNickName()) ? patient.getNickName() : "患者" + patient.getUcUserId());
        GroupMemberDTO patientOwnerInfo = new GroupMemberDTO().setUserId(patient.getUcUserId())
                .setIdentityType(GroupMemberContant.PATIENT).setUsername(username).setHeadUrl(patient.getHeadUrl());

        GroupMemberDTO daInfo = new GroupMemberDTO().setUserId(daDoctorAssistantVoResult.getData().getUcUserId()).setUsername(daDoctorAssistantVoResult.getData().getRealName())
                .setIdentityType(GroupMemberContant.DOCTOR_ASSISTANT).setHeadUrl(defaultDaHeadUrl);

        GroupMemberDTO doctorInfo = new GroupMemberDTO().setUserId(doctorVoResult.getData().getUcDoctorId()).setUsername(doctorVoResult.getData().getName())
                .setIdentityType(GroupMemberContant.DOCTOR);
        JoinGetDaGroupDTO dto = new JoinGetDaGroupDTO();
        dto.setPatientOwnerInfo(patientOwnerInfo).setDaInfo(daInfo).setDoctorInfo(doctorInfo);
        CommonResponse<PatientDaGroupVO> response = imServiceApi.joinAndGetDaMemberInfoNew(dto);
        if (!response.isSuccess()) {
            return Result.failed(response.getMsg());
        }
        PatientDaGroupVO vo = response.getData();
        GroupMemberInfoVO patientInfo = vo.getPatientInfo();
        patientInfo.setBusinessId(patient.getId()).setAge(patient.getAge())
                .setGender(patient.getGender());
        if (null != workOrder && (StringUtils.isEmpty(workOrder.getAssistantPatientGroupId()) || "0".equals(workOrder.getAssistantPatientGroupId()))) {
            // 为空时 更新私聊groupId
            this.update(Wrappers.<DaWorkOrderEntity>lambdaUpdate().eq(DaWorkOrderEntity::getId, workOrder.getId())
                    .set(DaWorkOrderEntity::getAssistantPatientGroupId, vo.getGroupId()));
            log.info("医助私聊患者，更新工单私聊群组id, workOrderId={},groupId={}", workOrder.getId(), vo.getGroupId());
        }
        return Result.success(vo);
    }

    @Override
    public Result<DoctorDaGroupVO> chatToDoctor(DoctorDaChatRequest request) {
        Long userId = UserUtil.getUserId();
        log.info("健管获取/加入医生私聊群,userId:{},request:{}", userId, request);
        if (userId == null) {
            throw new DoctorAssistantException(BizCodeEnum.LOGIN_INVALID);
        }
        DaDoctorAssistantVO daDoctorAssistantVO = daDoctorAssistantFeignPlus.selectByUcUserId(userId);
        DoctorSimpleUserInfoResponse doctorVO = userRemotePlus.selectDoctorSimpleUserInfoByUcUserId(request.getUcDoctorId());
        if (daDoctorAssistantVO == null || doctorVO == null) {
            throw new DoctorAssistantException(BizCodeEnum.DA_NOT_EXIST);
        }

        DoctorDaGroupDTO dto = new DoctorDaGroupDTO();
        dto.setDoctorOwnerInfo(
                new GroupMemberDTO().setUserId(doctorVO.getUcDoctorId())
                        .setOldUserId(Long.valueOf(doctorVO.getDoctorId()))
                        .setUsername(doctorVO.getName())
                        .setHeadUrl(doctorHeadUrlPrefix + doctorVO.getHeadUrl())
                        .setIdentityType(GroupMemberContant.DOCTOR)
        );
        dto.setDaInfo(createGroupMemberDTO(null, UserTypeEnum.DOCTOR_ASSISTANT, daDoctorAssistantVO.getUcUserId(), daDoctorAssistantVO.getId(), daDoctorAssistantVO.getRealName()));
        //查询(加入)医生私聊群聊
        DoctorDaGroupVO doctorDaGroupVO = imRemotePlus.joinAndGetDoctorDaGroup(dto);
        if (CollectionUtils.isNotEmpty(doctorDaGroupVO.getDaInfos())) {
            List<DaDoctorAssistantVO> daDoctorAssistantVOList = daDoctorAssistantFacade.selectByUcUserIds(doctorDaGroupVO.getDaInfos().stream().map(GroupMemberInfoVO::getUcUserId).distinct().collect(Collectors.toList())).getData();
            Map<Long, DaDoctorAssistantVO> daDoctorAssistantVOMap = daDoctorAssistantVOList.stream().collect(Collectors.toMap(DaDoctorAssistantVO::getUcUserId, Function.identity()));
            for (GroupMemberInfoVO daInfo : doctorDaGroupVO.getDaInfos()) {
                daInfo.setErpId(daDoctorAssistantVOMap.get(daInfo.getUcUserId()).getErpId());
            }
        }
        return Result.success(doctorDaGroupVO);
    }

    @Override
    public Result<List<Long>> queryRelationOrder(QueryRelationOrderRequest request) {
        //查询会话id相同的关联工单
        WorkOrderDTO workOrderDTO = new WorkOrderDTO();
        workOrderDTO.setWorkOrderId(request.getWorkOrderId());
        workOrderDTO.setUcAssistantId(request.getUcUserId());
        List<DaWorkOrderEntity> workOrderEntityList = daWorkOrderDao.queryRelationOrder(workOrderDTO);
        List<Long> reList = new ArrayList<>();
        if (!workOrderEntityList.isEmpty()) {
            reList = workOrderEntityList.stream().map(DaWorkOrderEntity::getId).collect(Collectors.toList());
        }
        return Result.success(reList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<TransferFlagVO> transferOrder(TransferOrderRequest request) {
        //判断转交人 工单类型是否一致
        checkWorkOrderType(request.getUcUserId(), request.getTransferAllotId());
        List<Long> successWorkOrderIdList = new ArrayList<>();
        List<Long> failWorkOrderIdList = new ArrayList<>();
        List<Long> workOrderIdList = request.getWorkOrderIdList();
        List<DaWorkOrderEntity> workOrderList = daWorkOrderDao.queryWorkOrderInfoList(request.getUcUserId(), workOrderIdList);
        Map<Integer, List<DaWorkOrderEntity>> workOrderMap = workOrderList.stream().collect(Collectors.groupingBy(DaWorkOrderEntity::getOrderStatus));

        if (workOrderMap.containsKey(WorkOrderConstant.ORDER_STATUS_WAIT_HANDLE)) {
            successWorkOrderIdList.addAll(workOrderMap.get(WorkOrderConstant.ORDER_STATUS_WAIT_HANDLE).stream().map(DaWorkOrderEntity::getId).collect(Collectors.toList()));
            transferWaitHandleWorkOrder(workOrderMap.get(WorkOrderConstant.ORDER_STATUS_WAIT_HANDLE), request);
        }

        if (workOrderMap.containsKey(WorkOrderConstant.ORDER_STATUS_HANDLE)) {
            successWorkOrderIdList.addAll(workOrderMap.get(WorkOrderConstant.ORDER_STATUS_HANDLE).stream().map(DaWorkOrderEntity::getId).collect(Collectors.toList()));
            transferHandleWorkOrder(workOrderMap.get(WorkOrderConstant.ORDER_STATUS_HANDLE), request);
        }

        if (workOrderMap.containsKey(WorkOrderConstant.ORDER_STATUS_INVALID)) {
            failWorkOrderIdList = workOrderMap.get(WorkOrderConstant.ORDER_STATUS_INVALID).stream().map(DaWorkOrderEntity::getId).collect(Collectors.toList());
        }

        TransferFlagVO returnVo = new TransferFlagVO();
        returnVo.setSuccessWorkOrderId(successWorkOrderIdList);
        returnVo.setFailWorkOrderId(failWorkOrderIdList);
        if (!successWorkOrderIdList.isEmpty()) {
            Map<String, Object> content = new HashMap<>();
            content.put("ucAssistantId", request.getTransferAllotId());
            content.put("workList", successWorkOrderIdList);
            content.put("sponsor", request.getUserName());
            content.put("transferRemark", request.getTransferRemark());
            imServiceApi.sendCustomMessageToUserByAdmin(UserTypeEnum.DOCTOR_ASSISTANT.getValue(), request.getTransferAllotId(), MsgTypeEnum.ASSISTANT_WORK_ALLOCATION.getBusinessType() + "", content);
        }
        //转交该患者最后一个工单，退出私聊群
        workOrderList.forEach(o -> {
            finishOrderExitPrivateGroup(o);
        });
        return Result.success(returnVo);
    }

    @Override
    public Result<WorkOrderTransferEventVO> transferOrderNew(TransferEventReq request) {
        Long userId = UserUtil.getUserId();
        Assert.isTrue(CollectionUtils.isNotEmpty(request.getWorkOrderIdList()) && request.getBelongUserId() != null, () -> new BusinessException(BizCodeEnum.REQUEST_CAN_NOT_BLANK));
        Result<List<DaDoctorAssistantVO>> listResult = daDoctorAssistantFacade.selectByUcUserIds(Arrays.asList(userId, request.getBelongUserId()));
        List<DaDoctorAssistantVO> daDoctorAssistantList = listResult.getData();
        if (daDoctorAssistantList.size() < 2) {
            return Result.failed(BizCodeEnum.DA_NOT_EXIST);
        }
        Map<Long, DaDoctorAssistantVO> doctorAssistantMap = daDoctorAssistantList.stream().collect(Collectors.toMap(k -> k.getUcUserId(), v -> v));
        List<String> erpIdList = daDoctorAssistantList.stream().map(DaDoctorAssistantVO::getErpId).collect(Collectors.toList());
        DaDoctorAssistantVO belongUser = doctorAssistantMap.get(request.getBelongUserId());
        request.setBelongUserErpSn(belongUser.getErpId());
        request.setBelongUserId(belongUser.getUcUserId());
        request.setOnDutyType(belongUser.getShiftStatus());
        request.setEventName(WorkOrderEventType.TRANSFER_EVENT.getName());
        request.setRequestId(IdWorker.getId());
        request.setTransferName(doctorAssistantMap.get(userId).getRealName());
        request.setReceiveName(belongUser.getRealName());
        log.info("工单转交参数：{}", JSONObject.toJSONString(request));
        JSONObject jsonObject = workOrderCenterFeignClient.sendEventHandle(convertJsonObject(request));
        log.info("工单转交请求结果：{}", jsonObject);
        WorkOrderTransferEventVO vo = new ObjectMapper().convertValue(jsonObject.get("data"), WorkOrderTransferEventVO.class);
        if (CollectionUtils.isNotEmpty(vo.getSuccessIdList())){
            this.allocateNotice(erpIdList);
        }
        return Result.success(vo);
    }

    private void checkWorkOrderType(Long ucUserId, Long transferAllotId) {
        List<Long> list = new ArrayList<>();
        list.add(ucUserId);
        list.add(transferAllotId);
        Result<List<DaDoctorAssistantVO>> result = daDoctorAssistantFacade.selectByUcUserIdList(list);
        List<DaDoctorAssistantVO> voList;
        if (result == null || CollectionUtils.isEmpty(result.getData())) {
            throw new BusinessException("转交人和转交对象不能为空!");
        } else {
            voList = result.getData();
        }
        Map<Long, Integer> map = voList.stream().
                collect(Collectors.toMap(DaDoctorAssistantVO::getUcUserId, DaDoctorAssistantVO::getWorkOrderType));
        if (!Objects.equals(map.get(ucUserId), map.get(transferAllotId))) {
            throw new BusinessException("转交人和转交对象类型不一致!");
        }
    }

    //待处理工单转交
    private void transferWaitHandleWorkOrder(List<DaWorkOrderEntity> waitHandleWorkOrderList, TransferOrderRequest request) {
        Date nowDate = new Date();
        List<Long> workOrderIdList = waitHandleWorkOrderList.stream().map(DaWorkOrderEntity::getId).collect(Collectors.toList());
        batchInsertTransfer(workOrderIdList, request, nowDate);
        //工单状态改为待处理，增加转交标识
        Wrapper<DaWorkOrderEntity> updateWrapper = Wrappers.<DaWorkOrderEntity>lambdaUpdate()
                .in(DaWorkOrderEntity::getId, workOrderIdList)
                .set(DaWorkOrderEntity::getTransferFlag, WorkOrderConstant.TRANSFER_FLAG)
                .set(DaWorkOrderEntity::getUcAssistantId, request.getTransferAllotId())
                .set(DaWorkOrderEntity::getManageStartTime, DateUtil.parseDate(DateUtil.DEFAULT_DATE_STR))
                .set(DaWorkOrderEntity::getManageEndTime, DateUtil.parseDate(DateUtil.DEFAULT_DATE_STR))
                .set(DaWorkOrderEntity::getManageAllotTime, nowDate);
        daWorkOrderDao.update(null, updateWrapper);
    }

    //处理中工单转交
    private void transferHandleWorkOrder(List<DaWorkOrderEntity> handleWorkOrderList, TransferOrderRequest request) {
        Date nowDate = new Date();
        List<Long> workOrderIdList = handleWorkOrderList.stream().map(DaWorkOrderEntity::getId).collect(Collectors.toList());
        batchInsertTransfer(workOrderIdList, request, nowDate);
        //工单状态改为待处理，增加转交标识
        Wrapper<DaWorkOrderEntity> updateWrapper = Wrappers.<DaWorkOrderEntity>lambdaUpdate()
                .in(DaWorkOrderEntity::getId, workOrderIdList)
                .set(DaWorkOrderEntity::getOrderStatus, StatusEnum.PENDING.getCode())
                .set(DaWorkOrderEntity::getTransferFlag, WorkOrderConstant.TRANSFER_FLAG)
                .set(DaWorkOrderEntity::getUcAssistantId, request.getTransferAllotId())
                .set(DaWorkOrderEntity::getManageStartTime, DateUtil.parseDate(DateUtil.DEFAULT_DATE_STR))
                .set(DaWorkOrderEntity::getManageEndTime, DateUtil.parseDate(DateUtil.DEFAULT_DATE_STR))
                .set(DaWorkOrderEntity::getManageAllotTime, nowDate);
        daWorkOrderDao.update(null, updateWrapper);

    }

    /**
     * 添加转交工单表
     *
     * @param workOrderIdList
     * @param request
     */
    private void batchInsertTransfer(List<Long> workOrderIdList, TransferOrderRequest request, Date nowDate) {
        DaWorkOrderTransferEntity daWorkOrderTransfer = new DaWorkOrderTransferEntity();
        daWorkOrderTransfer.setTransferAllotId(request.getTransferAllotId());
        daWorkOrderTransfer.setTransferLaunchId(request.getUcUserId());
        daWorkOrderTransfer.setCreatedBy(request.getUcUserId());
        daWorkOrderTransfer.setTransferRemark(request.getTransferRemark());
        batchInsertHistory(workOrderIdList);
        workOrderIdList.forEach(l -> {
            daWorkOrderTransfer.setWorkOrderId(l);
            daWorkOrderTransferDao.insertTransfer(daWorkOrderTransfer);
            daWorkOrderDealHistoryDao.updateTransferIdByWorkOrderId(daWorkOrderTransfer.getId(), l, nowDate);
        });
    }

    private void batchInsertHistory(List<Long> workOrderIds) {
        daWorkOrderDealHistoryDao.insertHistory(workOrderIds);
    }

    @Override
    public Result<TransferOrderInfoVO> queryTransferOrderInfo(QueryTransferOrderInfoRequest request) {
        TransferOrderInfoVO returnVo = daWorkOrderTransferDao.queryTransferOrderInfo(request.getWorkOrderStatus(), request.getTransferId());
        if (request.getWorkOrderStatus() != null) {
            Result<DaDoctorAssistantVO> result = daDoctorAssistantFacade.selectByUcUserId(returnVo.getUcUserId());
            if (WorkOrderConstant.ORDER_STATUS_TRANSFER == request.getWorkOrderStatus()) {
                returnVo.setTransferAllot(result.isSuccess() && result.getData() != null ? result.getData().getRealName() : "");
            } else {
                returnVo.setTransferLaunch(result.isSuccess() && result.getData() != null ? result.getData().getRealName() : "");
            }
        }
        return Result.success(returnVo);
    }

    @Override
    public void workOrderToWaitAllot(Long ucUserId, Integer shiftStatus) {
        //状态从坐班改为休息，查询待处理工单数量，工单状态由待处理改为待分配
        if (Objects.equals(WorkOrderConstant.SHIFT_STATUS_REST, shiftStatus)) {
            List<Long> waitHandleWorkOrderIdList = daWorkOrderDao.queryWaitHandleWorkOrderCount(ucUserId);
            if (!waitHandleWorkOrderIdList.isEmpty()) {
                log.info("医助ucUserId为{}下的工单{}放回分配池", ucUserId, waitHandleWorkOrderIdList);
                daWorkOrderDao.updateWorkOrderStatusToSystemTransfer(ucUserId);
            }
        }
    }

    @Override
    public Result<Set<String>> queryAllGroupId(Long ucAssistantId, Integer workOrderSource) {
        Set<String> groupIdSet = new HashSet<>();
        if (null == workOrderSource) {
            List<DaWorkOrderEntity> workOrderEntityList = daWorkOrderDao.queryAllGroupIdByUcAssistantId(ucAssistantId, WorkOrderConstant.ORDER_STATUS_HANDLE);
            groupIdSet = workOrderEntityList.stream().map(DaWorkOrderEntity::getAssistantPatientGroupId).collect(Collectors.toSet());
            groupIdSet.addAll(workOrderEntityList.stream().map(DaWorkOrderEntity::getDoctorPatientGroupId).collect(Collectors.toSet()));
            groupIdSet.remove(WorkOrderConstant.DEFAULT_GROUP_ID);
        } else {
            groupIdSet = workOrderCorrespondGroupId(ucAssistantId);
        }
        return Result.success(groupIdSet);
    }

    @Override
    public Result<GroupMemberVO> queryGroupMembers(QueryGroupMembersRequest request) {
        GroupMemberVO vo = new GroupMemberVO();
        CommonResponse<GroupMemberVO> response = imFeignClient.getGroupMembers(request.getGroupId());
        if (response != null) {
            vo = response.getData();
        }
        return Result.success(vo);
    }

    private WorkOrderGroupInfoVO getWorkOrderGroupInfoVO(String groupId) {
        return JSONObject.parseObject(buildGroupInfoVOJson(groupId).toJSONString(), WorkOrderGroupInfoVO.class);
    }

    private GroupInfoVO getGroupInfoVO(String groupId) {
        return JSONObject.parseObject(buildGroupInfoVOJson(groupId).toJSONString(), GroupInfoVO.class);
    }

    private JSONObject buildGroupInfoVOJson(String groupId) {
        Long userId = UserUtil.getUserId();
        Result<DaDoctorAssistantVO> result = daDoctorAssistantFacade.selectByUcUserId(userId);
        DaDoctorAssistant daDoctorAssistant = new DaDoctorAssistant();
        if (result == null || result.getData() == null) {
            throw new DoctorAssistantException(BizCodeEnum.DA_NOT_EXIST);
        } else {
            BeanUtils.copyProperties(result.getData(), daDoctorAssistant);
        }
        DaJoinGroupDTO dto = new DaJoinGroupDTO().setGroupId(groupId).setUcUserId(userId)
                .setUsername(daDoctorAssistant.getRealName()).setHeadUrl(defaultDaHeadUrl);
        CommonResponse<WorkOrderGroupInfoVO> response = imServiceApi.joinAndGetMemberInfo(dto);
        GroupInfoVO vo = BeanMapper.map(response.getData(), GroupInfoVO.class);
        if (response.isSuccess()) {
            // 补充患者信息
            GroupMemberInfoVO patientInfo = vo.getPatientInfo();
            PatientVO patient = null;
            Long patientUcUserId = 0L;
            if (ObjectUtil.isNotNull(patientInfo)) {
                Result<List<PatientVO>> patientResult = patientFacade.selectByUcUserIds(Collections.singletonList(patientInfo.getUcUserId()));
                patientUcUserId = patientInfo.getUcUserId();
                List<PatientVO> patients = new ArrayList<>();
                if (patientResult != null) {
                    patients = patientResult.getData();
                }
                if (!patients.isEmpty()) {
                    patient = patients.get(0);
                }
                if (patient != null) {
                    patientInfo.setBusinessId(patient.getId());
                    patientInfo.setAge(patient.getAge());
                    patientInfo.setGender(patient.getGender());
                    patientInfo.setStatus(patient.getStatus());
                    String patientName = patient.getName() != null ? patient.getName() : (patient.getNickName() != null ? patient.getNickName() : "患者" + patient.getUcUserId());
                    patientInfo.setUsername(patientName);
                    patientInfo.setAccountStatus(patient.getAccountStatus());
                    UcUserLocationDTO data = ucUserSourceFacade.getLocation(patient.getUcUserId()).getData();
                    patientInfo.setAddress(Objects.nonNull(data) ? data.getAddress() : "暂未授权地理位置");
                }
            }
            //导诊工单需要增加患者绑定医生的信息
            if (ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue().equals(vo.getGroupType())) {
                MedicalGuideRecordEntity medicalGuideRecordEntity = medicalGuideRecordService.getByGroupId(groupId);
                if (Objects.nonNull(medicalGuideRecordEntity) && Objects.nonNull(medicalGuideRecordEntity.getUcDoctorId()) && medicalGuideRecordEntity.getUcDoctorId() > 0L) {
                    //监管入医生私聊群
                    DoctorDaGroupVO doctorDaGroupInfo = imRemotePlus.getDoctorDaGroupInfo(medicalGuideRecordEntity.getUcDoctorId());
                    if (ObjectUtil.isNotNull(doctorDaGroupInfo)) {
                        List<GroupMemberInfoVO> daInfos = doctorDaGroupInfo.getDaInfos();
                        if (CollUtil.isEmpty(daInfos) || daInfos.stream().noneMatch(i -> i.getUcUserId().equals(UserUtil.getUserId()) && i.getIdentityType().equals(GroupMemberContant.DOCTOR_ASSISTANT) && (!i.getDeleteFlag() || ObjectUtil.isNull(i.getDeleteFlag())))) {
                            DaJoinGroupDTO daJoinGroupDTO = new DaJoinGroupDTO()
                                    .setGroupId(doctorDaGroupInfo.getGroupId())
                                    .setUcUserId(userId)
                                    .setUsername(daDoctorAssistant.getRealName())
                                    .setHeadUrl(defaultDaHeadUrl);
                            imServiceApi.joinAndGetMemberInfo(daJoinGroupDTO);
                        }
                    }
                    Result<DoctorVO> doctorResult = doctorFacade.selectByUcUserId(medicalGuideRecordEntity.getUcDoctorId());
                    if (doctorResult != null && doctorResult.getData() != null) {
                        DoctorVO doctor = doctorResult.getData();
                        ConsultChargeGlobalVO consultChargeGlobalVO = cureFeignPlus.selectConsultChargeGlobalVOById(medicalGuideRecordEntity.getUcDoctorId(), doctor.getId());
                        Map<Long, List<CureConsultFeeResponse>> doctorFeeListByUcIdNew = cureFeignPlus.getDoctorFeeListByUcIdNew(medicalGuideRecordEntity.getUcDoctorId(), patientUcUserId);
                        Integer defaultCharge = cureFeignPlus.getDoctorFeeOrDefault(medicalGuideRecordEntity.getUcDoctorId(), 0L);
                        DoctorInfoVO doctorInfo = new DoctorInfoVO();
                        doctorInfo.setUsername(doctor.getName());
                        doctorInfo.setIdentityType(UserTypeEnum.DOCTOR.getValue());
                        doctorInfo.setUcUserId(doctor.getUcUserId());
                        doctorInfo.setUserId(doctor.getUcUserId().toString());
                        doctorInfo.setGender(doctor.getGender());
                        doctorInfo.setBusinessId(doctor.getId());
                        doctorInfo.setDoctorTitleId(doctor.getTitleId());
                        doctorInfo.setNotice(doctor.getNotice());
                        doctorInfo.setIntroduction(doctor.getIntroduction());
                        doctorInfo.setConsultationTime(doctor.getConsultationTime());
                        doctorInfo.setAccountStatus(buildDoctorStatus(doctor.getAccountStatus(), doctor.getIsCancel()));
                        doctorInfo.setHeadUrl(doctorHeadUrlPrefix + doctor.getHeadUrl());
                        doctorInfo.setDefaultCharge(defaultCharge);
                        doctorInfo.setThisPatientCharge(getThisPatientCharge(doctorFeeListByUcIdNew, patientUcUserId));
                        doctorInfo.setThisPatientChargeString(getThisPatientChargeString(doctorFeeListByUcIdNew, patientUcUserId));
                        doctorInfo.setFirsCureFree(consultChargeGlobalVO.getFirsCureFree());
                        doctorInfo.setDoctorAddCureFree(consultChargeGlobalVO.getDoctorAddCureFree());
                        doctorInfo.setChangeAt(doctor.getNoticeChangedTime());
                        doctorInfo.setCareerType(doctor.getCareerType());
                        doctorInfo.setCareerTypeDesc(DoctorCareerTypeEnum.getDescriptionByValue(doctor.getCareerType()));
                        getDoctorConsultationTimeUpdateInfo(doctorInfo);
                        vo.setHospitalName(doctor.getHospitalName());
                        if (StringUtils.isEmpty(doctor.getHospitalName())) {
                            Integer hospitalId = doctor.getHospitalId();
                            if (hospitalId != null) {
                                Result<String> strResult = hospitalFacade.selectById(hospitalId);
                                vo.setHospitalName(result.getData() == null ? "" : strResult.getData());
                            }
                        }
                        String departmentName = drDepartmentFacade.selectNameById(doctor.getDepartmentId()).getData();
                        vo.setDoctorDepartmentName(departmentName == null ? doctor.getDepartmentName() : departmentName);
                        vo.setDoctorInfo(doctorInfo);
                    }
                    BsUserInfoVO bsUserInfoVO = ucUserFacade.selectBDByDoctorId(medicalGuideRecordEntity.getUcDoctorId()).getData();
                    if (Objects.nonNull(bsUserInfoVO)) {
                        GroupMemberInfoVO groupMemberInfoVO = new GroupMemberInfoVO();
                        groupMemberInfoVO.setErpId(bsUserInfoVO.getErpId());
                        groupMemberInfoVO.setUcUserId(bsUserInfoVO.getUcUserId());
                        groupMemberInfoVO.setIdentityType(AccountTypeEnum.ASSISTANT.getValue());
                        groupMemberInfoVO.setUsername(bsUserInfoVO.getUserName());
                        groupMemberInfoVO.setUserId(UserUtil.getEmUserId(bsUserInfoVO.getUcUserId(), UserTypeEnum.getByValue(6)));
                        groupMemberInfoVO.setAccountStatus(bsUserInfoVO.getAccountStatus());
                        vo.setBindAssistant(groupMemberInfoVO);
                    }
                }
            }

            // 医患群时需要额外多查询一些信息
            if (INCLUDING_DOCTOR_GROUP_TYPE.contains(vo.getGroupType())) {
                // 补充医生信息
                DoctorInfoVO doctorInfo = vo.getDoctorInfo();
                Long ucDoctorId = 0L;
                if (StringUtils.isNotEmpty(vo.getGroupBusinessId()) && ObjectUtil.equals(ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue(), vo.getGroupType())) {
                    ucDoctorId = Long.valueOf(vo.getGroupBusinessId());
                } else if (null != doctorInfo) {
                    ucDoctorId = Long.valueOf(doctorInfo.getUserId());
                }
                Result<DoctorVO> doctorResult = doctorFacade.selectByUcUserId(ucDoctorId);
                if (doctorResult != null && doctorResult.getData() != null) {
                    DoctorVO doctor = doctorResult.getData();
                    ConsultChargeGlobalVO consultChargeGlobalVO = cureFeignPlus.selectConsultChargeGlobalVOById(ucDoctorId, doctor.getId());
                    Map<Long, List<CureConsultFeeResponse>> doctorFeeListByUcIdNew = cureFeignPlus.getDoctorFeeListByUcIdNew(ucDoctorId, patientUcUserId);
                    Integer defaultCharge = cureFeignPlus.getDoctorFeeOrDefault(ucDoctorId, 0L);

                    if (null == doctorInfo) {
                        DoctorInfoVO privateGroupDoctorInfo = new DoctorInfoVO();
                        privateGroupDoctorInfo.setBusinessId(doctor.getId());
                        privateGroupDoctorInfo.setGender(doctor.getGender());
                        privateGroupDoctorInfo.setHeadUrl(doctorHeadUrlPrefix + doctor.getHeadUrl());
                        privateGroupDoctorInfo.setUsername(doctor.getName());
                        privateGroupDoctorInfo.setIdentityType(UserTypeEnum.DOCTOR.getValue());
                        privateGroupDoctorInfo.setUcUserId(doctor.getUcUserId());
                        privateGroupDoctorInfo.setAccountStatus(buildDoctorStatus(doctor.getAccountStatus(), doctor.getIsCancel()));
                        vo.setDoctorInfo(privateGroupDoctorInfo);
                    } else {
                        doctorInfo.setGender(doctor.getGender());
                        doctorInfo.setBusinessId(doctor.getId());
                        doctorInfo.setDoctorTitleId(doctor.getTitleId());
                        doctorInfo.setNotice(doctor.getNotice());
                        doctorInfo.setIntroduction(doctor.getIntroduction());
                        doctorInfo.setConsultationTime(doctor.getConsultationTime());
                        doctorInfo.setAccountStatus(buildDoctorStatus(doctor.getAccountStatus(), doctor.getIsCancel()));
                        doctorInfo.setHeadUrl(doctorHeadUrlPrefix + doctor.getHeadUrl());
                        doctorInfo.setDefaultCharge(defaultCharge); // 赋值
                        doctorInfo.setThisPatientCharge(getThisPatientCharge(doctorFeeListByUcIdNew, patientUcUserId));
                        doctorInfo.setThisPatientChargeString(getThisPatientChargeString(doctorFeeListByUcIdNew, patientUcUserId));
                        doctorInfo.setFirsCureFree(consultChargeGlobalVO.getFirsCureFree());
                        doctorInfo.setDoctorAddCureFree(consultChargeGlobalVO.getDoctorAddCureFree());
                        doctorInfo.setChangeAt(doctor.getNoticeChangedTime());
                        doctorInfo.setCareerType(doctor.getCareerType());
                        doctorInfo.setCareerTypeDesc(DoctorCareerTypeEnum.getDescriptionByValue(doctor.getCareerType()));

                        getDoctorConsultationTimeUpdateInfo(doctorInfo);

                    }
                    vo.setHospitalName(doctor.getHospitalName());
                    if (StringUtils.isEmpty(doctor.getHospitalName())) {
                        Integer hospitalId = doctor.getHospitalId();
                        if (hospitalId != null) {
                            Result<String> strResult = hospitalFacade.selectById(hospitalId);
                            vo.setHospitalName(result.getData() == null ? "" : strResult.getData());
                        }
                    }
                    String departmentName = drDepartmentFacade.selectNameById(doctor.getDepartmentId()).getData();
                    vo.setDoctorDepartmentName(departmentName == null ? doctor.getDepartmentName() : departmentName);
                } else {
                    log.error("查询医生信息为空：ucDoctorId={}", doctorInfo.getUserId());
                }
                // 补充销售信息
                List<GroupMemberInfoVO> assistantInfos = vo.getAssistantInfos();
                if (!CollectionUtils.isEmpty(assistantInfos)) {
                    Optional<GroupMemberInfoVO> first = assistantInfos.stream().filter(i -> !i.getDeleteFlag()).findFirst();
                    if (first.isPresent()) {
                        GroupMemberInfoVO assistantInfo = first.get();
                        Result<BsUserInfoVO> bsUserInfoResult = ucUserFacade.selectByUcUserId(assistantInfo.getUcUserId());
                        BsUserInfoVO bsUserInfo = bsUserInfoResult.getData();
                        if (bsUserInfo != null) {
                            assistantInfo.setBusinessId(bsUserInfo.getId());
                            //患者备注信息
                            if(ObjectUtil.isNotNull(patient)){
                                QueryRemarkRequest remarkRequest = new QueryRemarkRequest();
                                remarkRequest.setRemarkPersonType(RemarkConstant.REMARK_PERSON_TYPE_BD);
                                remarkRequest.setBeRemarkType(RemarkConstant.BE_REMARK_TYPE_OTHER);
                                remarkRequest.setBeRemarkPersonType(RemarkConstant.BE_REMARK_PERSON_TYPE_PATIENT);
                                remarkRequest.setBusinessId(ucDoctorId);
                                remarkRequest.setBeRemarkIdList(Arrays.asList(patient.getId()));
                                remarkRequest.setRemarkId(bsUserInfo.getId());
                                Result<List<PatientRemarkVO>> remarkResult = remarkInfoFacade.getRemarklist(remarkRequest);
                                List<PatientRemarkVO> remarkList = remarkResult.getData();
                                vo.setPatientRemark(CollectionUtils.isNotEmpty(remarkList) ? remarkList.get(0).getBeRemarkContent() : StringUtils.EMPTY);
                            }
                        }
                    }
                }
                // 补充绑定BD的信息
                Result<BsUserInfoVO> bsUserInfoVOResult = ucUserFacade.selectBDByDoctorId(ucDoctorId);
                if (bsUserInfoVOResult.isSuccess() && bsUserInfoVOResult.getData() != null){
                    BsUserInfoVO bsUserInfoVO = bsUserInfoVOResult.getData();
                    vo.setBdErpId(bsUserInfoVO.getErpId());
                    vo.setBdDepartmentName(getBdDepartmentName(bsUserInfoVO.getErpId()));
                    GroupMemberInfoVO groupMemberInfoVO = new GroupMemberInfoVO();
                    groupMemberInfoVO.setErpId(bsUserInfoVO.getErpId());
                    groupMemberInfoVO.setUcUserId(bsUserInfoVO.getUcUserId());
                    groupMemberInfoVO.setIdentityType(6);
                    groupMemberInfoVO.setUsername(bsUserInfoVO.getUserName());
                    groupMemberInfoVO.setUserId(UserUtil.getEmUserId(bsUserInfoVO.getUcUserId(), UserTypeEnum.getByValue(6)));
                    groupMemberInfoVO.setAccountStatus(bsUserInfoVO.getAccountStatus());
                    vo.setBindAssistant(groupMemberInfoVO);
                }
            }
            //补充医助信息
            List<GroupMemberInfoVO> doctorAssistantInfos = vo.getDoctorAssistantInfos();
            if (CollectionUtils.isNotEmpty(doctorAssistantInfos)) {
                List<Long> ucUserIdList = doctorAssistantInfos.stream().map(GroupMemberInfoVO::getUcUserId).collect(Collectors.toList());
                Result<List<DaDoctorAssistantVO>> listResult = daDoctorAssistantFacade.selectByUcUserIds(ucUserIdList);
                if (listResult.isSuccess()) {
                    List<DaDoctorAssistantVO> data = listResult.getData();
                    Map<Long, DaDoctorAssistantVO> daMap = data.stream().collect(Collectors.toMap(k -> k.getUcUserId(), v -> v));
                    doctorAssistantInfos.forEach(dso -> {
                        DaDoctorAssistantVO daDoctorAssistantVO = daMap.get(dso.getUcUserId());
                        if (Objects.nonNull(daDoctorAssistantVO)) {
                            dso.setErpId(daDoctorAssistantVO.getErpId());
                        }
                    });
                }
            }
            // 设置最近一次问诊信息
            if (Objects.nonNull(vo.getPatientInfo()) && Objects.nonNull(vo.getDoctorInfo())) {

                Result<CureConsultRecentlyVO> consultRecently = cureFeignClient.getGraphicsOrPhoneConsultRecently(vo.getPatientInfo().getUcUserId(), vo.getDoctorInfo().getUcUserId());
                log.info("获取最近一次问诊信息consultRecently：{}", JSONObject.toJSONString(consultRecently));

                ConsultRecentlyVO consultRecentlyVO = new ConsultRecentlyVO();
                if (!consultRecently.isSuccess() || Objects.isNull(consultRecently.getData())) {
                    consultRecentlyVO.setConsultRecentlyPrice("暂无");
                    vo.setConsultRecently(consultRecentlyVO);
                } else {
                    CureConsultRecentlyVO data = consultRecently.getData();
                    consultRecentlyVO.setConsultRecentlyId(data.getConsultId().toString());
                    // 设置问诊的最后一次诊费
                    Double realPay;
                    if (Objects.equals(0, data.getFree()) || Objects.isNull(data.getRealPayAmount()) || Objects.equals(data.getRealPayAmount(), 0)) {
                        realPay = 0.00d;
                    } else {
                        BigDecimal bigDecimal = new BigDecimal((float) data.getRealPayAmount() / 100);
                        realPay = bigDecimal.setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
                    }
                    if (Objects.equals(CureConsultTypeEnum.PHONE_CONSULTATION.getValue(), data.getConsultType())) {
                        Long originalDuration = data.getOriginalDuration();
                        String realPayStr = realPay == 0.00d ? "免费/" : realPay + "元/";
                        consultRecentlyVO.setConsultRecentlyPrice(realPayStr + originalDuration + "分钟");
                    } else if (Objects.equals(CureConsultTypeEnum.VIDEO_CONSULTATION.getValue(), data.getConsultType())) {
                        Long originalDuration = data.getOriginalDuration();
                        String realPayStr = realPay == 0.00d ? "免费/" : realPay + "元/";
                        consultRecentlyVO.setConsultRecentlyPrice(realPayStr + originalDuration + "分钟");
                    } else {
                        String originalTimes = data.getOriginalTimes() == -1L ? "不限条数/" : data.getOriginalTimes().toString() + "条/";
                        Long originalDuration = data.getOriginalDuration() / 60;
                        String realPayStr = realPay == 0.00d ? "免费/" : realPay + "元/";
                        consultRecentlyVO.setConsultRecentlyPrice(realPayStr + originalTimes + originalDuration + "小时");
                    }
                    consultRecentlyVO.setConsultType(data.getConsultType());
                    vo.setConsultRecently(consultRecentlyVO);
                }
            }
            if (Objects.nonNull(vo.getDoctorInfo()) && Objects.nonNull(vo.getPatientInfo())) {
                Map<Long, List<Long>> ucIdList = Maps.newHashMap();
                ucIdList.put(vo.getDoctorInfo().getUcUserId(), Lists.newArrayList(vo.getPatientInfo().getUcUserId()));
                Map<Long, UserJoinProjectInfoVO> userJoinProjectInfoVOMap = userRemotePlus.getDoctorPatientProjectLabelInfo(ucIdList).get(vo.getDoctorInfo().getUcUserId());
                if (CollUtil.isNotEmpty(userJoinProjectInfoVOMap)) {
                    //医患项目标签
                    vo.setDoctorPatientProjectLabelInfoList(Optional.ofNullable(userJoinProjectInfoVOMap.get(vo.getPatientInfo().getUcUserId())).map(UserJoinProjectInfoVO::getProjectInfoVOList).orElse(null));
                }
            }
        } else {
            log.error("imServiceApi.getWorkOrderMembers failed, groupId={}, response:{}", groupId, response.getMsg());
            throw new BusinessException(response.getMsg());
        }
        return (JSONObject) JSONObject.toJSON(vo);
    }

    private String getThisPatientChargeString(Map<Long, List<CureConsultFeeResponse>> doctorFeeListByUcIdNew, Long patientUcUserId) {
        if (CollUtil.isEmpty(doctorFeeListByUcIdNew)) {
            return null;
        }
        List<CureConsultFeeResponse> cureConsultFeeResponses = doctorFeeListByUcIdNew.get(patientUcUserId);
        if  (CollUtil.isEmpty(cureConsultFeeResponses)) {
            return null;
        }
        CureConsultFeeResponse response = cureConsultFeeResponses.get(0);
        Long charge = response.getCharge();
        BigDecimal bigDecimal = new BigDecimal((float) charge / 100);
        Double chargeDou = bigDecimal.setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
        String chargeStr = chargeDou == 0 ? "免费" : chargeDou + "元/";
        String timesStr = response.getTimes() == -1L ? "不限条数/" : response.getTimes() + "条/";
        return chargeStr + timesStr + response.getDuration() / 60 + "小时";
    }

    private Integer getThisPatientCharge(Map<Long, List<CureConsultFeeResponse>> doctorFeeListByUcIdNew, Long patientUcUserId) {
        try {
            if (CollUtil.isEmpty(doctorFeeListByUcIdNew)) {
                return null;
            }
            List<CureConsultFeeResponse> cureConsultFeeResponses = doctorFeeListByUcIdNew.get(patientUcUserId);
            if  (CollUtil.isEmpty(cureConsultFeeResponses)) {
                return null;
            }
            Long charge = cureConsultFeeResponses.get(0).getCharge();
            BigDecimal bigDecimal = new BigDecimal((float) charge / 100);
            return bigDecimal.setScale(2, BigDecimal.ROUND_HALF_UP).intValue();
        } catch (Exception e) {
            log.error("【doctor-assistant服务异常】getThisPatientCharge error", e);
            return null;
        }
    }



    /**
     * @title
     * @description 展示医生在平台使用权限状态值
     * 权限状态显示以下三种：
     * 正常：即医生能正常使用平台。判断无果无停用和注销，则展示为正常
     * 停用：获取CMS后台设置医生停用状态，未有操作注销，则展示停用
     * 注销：获取CMS后台设置医生注销状态，未有操作停用，这展示注销
     * 停用、注销：判断CMS后台，如设置了停用和注销，则展示停用、注销
     * @author liping
     * @create 2023/11/21
     * @version 1.0
     * @param[1] accountStatus
     * @param[2] isCancel
     * @return Integer 0-正常，1-停用，2-注销 3-停用、注销
     */
    private Integer buildDoctorStatus(Integer accountStatus, Integer isCancel) {
        int doctorStatus = com.drstrong.health.common.constant.WorkOrderConstant.WORKORDER_PAGE_DOCTOR_STATUS_COMMON;
        if (Objects.equals(accountStatus, 0)) {
            if (Objects.equals(isCancel, YesNoEnum.YES.getValue())) {
                doctorStatus = com.drstrong.health.common.constant.WorkOrderConstant.WORKORDER_PAGE_DOCTOR_STATUS_CANCEL;
            }
        } else {
            if (Objects.equals(isCancel, YesNoEnum.NO.getValue())) {
                doctorStatus = com.drstrong.health.common.constant.WorkOrderConstant.WORKORDER_PAGE_DOCTOR_STATUS_STOP;
            } else if (Objects.equals(isCancel, YesNoEnum.YES.getValue())) {
                doctorStatus = com.drstrong.health.common.constant.WorkOrderConstant.WORKORDER_PAGE_DOCTOR_STATUS_STOP_AND_CANCEL;
            }
        }
        return doctorStatus;
    }

    private String getBdDepartmentName(String erpId) {
        if (StringUtils.isNotEmpty(erpId)) {
            Result<Map<String, Object>> staffBaseInfo = erpInfoRemoteFeignClient.getStaffBaseInfo(erpId);
            log.info("远程根据erpId获取部门信息：staffBaseInfo:{}", staffBaseInfo);
            if (staffBaseInfo.isSuccess()) {
                return staffBaseInfo.getData() == null
                        ? "" : staffBaseInfo.getData().getOrDefault("dptName", "").toString();
            }
        }
        return null;
    }

    private DaWorkOrderEntity checkInvalid(Long workOrderId, List<StatusEnum> status) {
        Long userId = UserUtil.getUserId();
        if (userId == null) {
            throw new DoctorAssistantException(BizCodeEnum.LOGIN_INVALID);
        }
        DaWorkOrderEntity workOrder = this.getById(workOrderId);
        if (workOrder == null) {
            throw new DoctorAssistantException(BizCodeEnum.DA_WORK_ORDER_NOT_EXIST);
        }
        if (!userId.equals(workOrder.getUcAssistantId())) {
            throw new DoctorAssistantException(BizCodeEnum.PERMISSIONS_DENIED);
        }
        if (CollectionUtils.isNotEmpty(status) && !status.contains(StatusEnum.getStatusEnumByCode(workOrder.getOrderStatus()))) {
            log.error("状态检验异常：status={}", workOrder.getOrderStatus());
            throw new DoctorAssistantException(BizCodeEnum.DA_WORK_ORDER_WRONG_STATUS);
        }

        return workOrder;
    }

    private DaWorkOrderEntity checkInvalidWithOutUser(Long workOrderId, List<StatusEnum> status) {
        DaWorkOrderEntity workOrder = this.getById(workOrderId);
        if (workOrder == null) {
            throw new DoctorAssistantException(BizCodeEnum.DA_WORK_ORDER_NOT_EXIST);
        }
        if (CollectionUtils.isNotEmpty(status) && !status.contains(StatusEnum.getStatusEnumByCode(workOrder.getOrderStatus()))) {
            log.error("状态检验异常：status={}", workOrder.getOrderStatus());
            throw new DoctorAssistantException(BizCodeEnum.DA_WORK_ORDER_WRONG_STATUS);
        }
        return workOrder;
    }

    @Override
    public Result<Void> allotOrder() {
        log.info("----------开始分配工单----------");
        List<DaWorkOrderEntity> toBeAllocatedList = getToBeAllocatedList(onceWorkOrderLimit);
        if (CollectionUtils.isEmpty(toBeAllocatedList)) {
            log.info("没有需要分配的工单,结束分配工单");
            return Result.success();
        }
        List<Long> allUcAssistantIdList = allUcAssistantIdList();
        log.info("获取全部可用医生助手列表: {} ", allUcAssistantIdList);
        Map<Long, Set<String>> ucAssistantGroupIdMap = buildUcAssistantGroupIdMap(allUcAssistantIdList);
        log.info("获取医生助手已有群组列表: {} ", ucAssistantGroupIdMap);
        List<Long> allocatableUcAssistantIdList = getAllocatableUcAssistantIdList();
        log.info("获取坐班中医生助手列表: {} ", allocatableUcAssistantIdList);
        Map<Long, Integer> ucAssistantWorkOrderNumMap = getUcAssistantWorkOrderNumMap(allocatableUcAssistantIdList);
        log.info("获取医生助手已有工单数列表: {} ", ucAssistantWorkOrderNumMap);
        List<DaWorkOrderEntity> pendingList = allotDetail(toBeAllocatedList, ucAssistantGroupIdMap, ucAssistantWorkOrderNumMap, allocatableUcAssistantIdList);
        log.info("已分配(待处理)任务列表: {} ", pendingList);
        updatePendingList(pendingList);
        log.info("----------结束分配工单----------");
        return Result.success();
    }

    @Override
    public Result<Void> allotOrderSupportBD() {
        log.info("----------开始分配工单----------");
        List<DaWorkOrderEntity> toBeAllocatedList = getToBeAllocatedList(onceWorkOrderLimit);
        if (CollectionUtils.isEmpty(toBeAllocatedList)) {
            log.info("没有需要分配的工单,结束分配工单");
            return Result.success();
        }
        List<DaWorkOrderEntity> pendingList = allotDetailNew(toBeAllocatedList);
        log.info("已分配(待处理)任务列表: {} ", pendingList);
        updatePendingList(pendingList);
        List<DaWorkOrderEntity> entiti = pendingList.stream().
                filter(e -> e.getEventId().equals(DockingConstant.CREATE_PRIVATE_CHAT_TIME_OUT_EVENT)).collect(Collectors.toList());
        dockingEvent(entiti, DockingConstant.BINDING_EVENT);
        log.info("----------结束分配工单----------");
        return Result.success();
    }

    /**
     * 医助跟进工单推送中台事件
     *
     * @param pendingList
     */
    private void dockingEvent(List<DaWorkOrderEntity> pendingList, String event) {
        //根据事件转换
        if (!CollectionUtils.isEmpty(pendingList)) {
            for (DaWorkOrderEntity entity : pendingList) {
                DaJoinGroupDTO joinGroupDTO = new DaJoinGroupDTO();
                joinGroupDTO.setGroupId(entity.getAssistantPatientGroupId());
                joinGroupDTO.setUcUserId(entity.getUcAssistantId());
                joinGroupDTO.setHeadUrl(defaultDaHeadUrl);
                joinGroupDTO.setUsername("医生助手");
                //将医助加入群聊
                CommonResponse<WorkOrderGroupInfoVO> response = imServiceApi.joinAndGetMemberInfo(joinGroupDTO);
                if (response.isSuccess()) {
                    log.info("dockingEvent 医助加入群聊成功：{}", response.getData().getAssistantInfos());
                }
                ChatRecordMqMsg chatRecordMqMsg = new ChatRecordMqMsg();
                chatRecordMqMsg.setMsgId(entity.getId());
                chatRecordMqMsg.setEventId(event);
                chatRecordMqMsg.setUcAssistantId(entity.getUcAssistantId());
                chatRecordMqMsg.setWorkOrderId(entity.getId());
                chatRecordMqMsg.setUserType(DockingConstant.USER_ASSISTANT);
                mqMessageHandler.sendMsg(privateChatTopic, null, chatRecordMqMsg);
                log.info("dockingEvent 医助跟进工单分配完成,创建医助分配事件：{}", chatRecordMqMsg);
            }
        }
    }


    /**
     * 坐班中的医助、测试医助
     */
    private List<Long> getAllocatableAssistantIdList() {
        Result<List<Long>> result = daDoctorAssistantFacade.selectAllocatableAssistantIdList(ShiftStatusEnum.ON_DUTY.getValue());
        if (result == null || CollectionUtils.isEmpty(result.getData())) {
            return new ArrayList<>();
        }
        return result.getData();
    }

    /**
     * 查询全部可用医助和测试医助
     */
    private List<DaDoctorAssistantVO> allUseAssistantIdList() {
        Result<List<DaDoctorAssistantVO>> result = daDoctorAssistantFacade.selectAssistantIdByAccountStatus(1);
        if (result == null || CollectionUtils.isEmpty(result.getData())) {
            return new ArrayList<>();
        }
        return result.getData();
    }


    /**
     * 获取 白名单
     *
     * @return
     */
    private Map<Long, Integer> selectWorkOrderTypeList() {
        List<DaGenerateOrderWhiteListEntity> whiteList = daGenerateOrderWhiteListDao.selectList(new QueryWrapper<>());
        if (CollectionUtils.isEmpty(whiteList)) {
            return new HashMap<>();
        }
        return whiteList.stream().collect(Collectors.toMap(DaGenerateOrderWhiteListEntity::getDoctorId, DaGenerateOrderWhiteListEntity::getWorkOrderType));
    }

    /**
     * 获取 测试医生白名单LIST
     *
     * @return
     */
    private List<Long> selectTestWhiteList() {
        List<DaGenerateOrderWhiteListEntity> daGenerateOrderWhiteListEntities = daGenerateOrderWhiteListDao.selectList
                (Wrappers.lambdaQuery(DaGenerateOrderWhiteListEntity.class)
                        .eq(DaGenerateOrderWhiteListEntity::getWorkOrderType, WorkOrderTypeEnum.TEST_DOCTOR_ASSISTANT.getWorkOrderType()));
        if (CollectionUtils.isEmpty(daGenerateOrderWhiteListEntities)) {
            return Lists.newArrayList();
        }
        return daGenerateOrderWhiteListEntities.stream().map(DaGenerateOrderWhiteListEntity::getDoctorId).collect(Collectors.toList());
    }

    private List<Long> selectBlackList() {
        List<DaGenerateOrderBlackListEntity> list = daGenerateOrderBlackListDao.selectList(Wrappers.lambdaQuery(DaGenerateOrderBlackListEntity.class)
                .eq(DaGenerateOrderBlackListEntity::getListType, WorkOrderConstant.DA_BLACK_LIST));
        if (CollectionUtils.isEmpty(list)) {
            return Lists.newArrayList();
        }
        return list.stream().map(DaGenerateOrderBlackListEntity::getDoctorId).collect(Collectors.toList());
    }

    /**
     * 主要分配工单逻辑
     *
     * @param toBeAllocatedList            待分配的工单
     * @param ucAssistantGroupIdMap        医生助手已有群组列表
     * @param ucAssistantWorkOrderNumMap   医生助手已有工单数列表
     * @param allocatableUcAssistantIdList 坐班中医生助手列表
     * @return
     */
    private List<DaWorkOrderEntity> allotDetail(List<DaWorkOrderEntity> toBeAllocatedList,
                                                Map<Long, Set<String>> ucAssistantGroupIdMap,
                                                Map<Long, Integer> ucAssistantWorkOrderNumMap,
                                                List<Long> allocatableUcAssistantIdList) {
        // 已分配(待处理)任务列表  1医助处理 2测试医助处理 3.销售医助处理
        List<DaWorkOrderEntity> pendingList = new ArrayList<>();
        for (DaWorkOrderEntity daWorkOrderEntity : toBeAllocatedList) {
            daWorkOrderEntity = allotByGroupId(daWorkOrderEntity, ucAssistantGroupIdMap);
            boolean addFlag = addPendingList(daWorkOrderEntity, pendingList, ucAssistantWorkOrderNumMap);
            if (addFlag) {
                log.info("会话id 优先分配 daWorkOrderEntity={}", daWorkOrderEntity);
                continue;
            }
            if (CollectionUtils.isEmpty(allocatableUcAssistantIdList)) {
                log.info("没有可分配医生助手 daWorkOrderEntity={}", daWorkOrderEntity);
                continue;
            }
            log.info("医生助手id 分配 daWorkOrderEntity={}", daWorkOrderEntity);
            daWorkOrderEntity = allotByUcAssistantId(daWorkOrderEntity, ucAssistantGroupIdMap, ucAssistantWorkOrderNumMap, allocatableUcAssistantIdList);
            addPendingList(daWorkOrderEntity, pendingList, ucAssistantWorkOrderNumMap);
        }
        return pendingList;
    }

    /**
     * 主要分配工单逻辑
     *
     * @param toBeAllocatedList 待分配的工单
     */
    private List<DaWorkOrderEntity> allotDetailNew(List<DaWorkOrderEntity> toBeAllocatedList) {
        //获取分配前的参数
        WorkOrderAllocateBo workOrderAllocateBo = QueryWorkOrderAllocateBo(toBeAllocatedList);
        // 已分配(待处理)任务列表  1医助处理 2测试医助处理 3.销售医助处理
        List<DaWorkOrderEntity> pendingList = new ArrayList<>();
        ProcessEngine engine = ProcessEngineFactory.getProcessEngine();
        for (DaWorkOrderEntity daWorkOrderEntity : toBeAllocatedList) {
            allocateWorkOrderFlow(daWorkOrderEntity, workOrderAllocateBo, pendingList, engine);
        }
        return pendingList;
    }

    private void allocateWorkOrderFlow(DaWorkOrderEntity daWorkOrderEntity, WorkOrderAllocateBo workOrderAllocateBo,
                                       List<DaWorkOrderEntity> pendingList, ProcessEngine engine) {

        Map<String, Object> context = new HashMap<String, Object>();
        context.put("daWorkOrderEntity", daWorkOrderEntity);
        context.put("whiteDoctorMap", workOrderAllocateBo.getWhiteDoctorMap());
        context.put("ucAssistantGroupIdMap", workOrderAllocateBo.getUcAssistantGroupIdMap());
        context.put("testUcAssistantGroupIdMap", workOrderAllocateBo.getTestUcAssistantGroupIdMap());
        context.put("pendingList", pendingList);
        context.put("ucAssistantWorkOrderNumMap", workOrderAllocateBo.getAssistantWorkOrderNumMap());
        context.put("allocatableUcAssistantIdList", workOrderAllocateBo.getAllocatableAssistantIdList());
        context.put("testAllocatableAssistantIdList", workOrderAllocateBo.getTestAllocatableAssistantIdList());
        context.put("testAssistantWorkOrderNumMap", workOrderAllocateBo.getTestAssistantWorkOrderNumMap());
        context.put("doctorBindingBdMap", workOrderAllocateBo.getDoctorBindingBdMap());
        context.put("assistantBdStatusMap", workOrderAllocateBo.getAssistantBdStatusMap());
        context.put("workOrderLimit", workOrderLimit);
        try {
            engine.execute(workOrderAllocateCode, context);
        } catch (Exception e) {
            log.error("工单分配异常:{}", daWorkOrderEntity.getId(), e);
        }
    }


    /**
     * 工单分配--信息查询
     */
    private WorkOrderAllocateBo QueryWorkOrderAllocateBo(List<DaWorkOrderEntity> toBeAllocatedList) {
        //查询医生白名单类型<doctorId,类型>
        Map<Long, Integer> whiteDoctorMap = selectWorkOrderTypeList();

        //全部可用医生医助、测试医助
        List<DaDoctorAssistantVO> daDoctorAssistantVoList = allUseAssistantIdList();
        //可用医助列表--对应类型<ucUserId,类型>
        Map<Long, Integer> assistantTypeMap = daDoctorAssistantVoList.stream().collect(Collectors.toMap(DaDoctorAssistantVO::getUcUserId, DaDoctorAssistantVO::getWorkOrderType));
        List<Long> allUcAssistantIdList = daDoctorAssistantVoList.stream().map(DaDoctorAssistantVO::getUcUserId).collect(Collectors.toList());
        log.info("获取全部可用医生助手列表: {} ", allUcAssistantIdList);
        Map<Long, Set<String>> ucAssistantGroupIdMapTotal = buildUcAssistantGroupIdMap(allUcAssistantIdList);
        log.info("获取医生助手已有群组列表: {} ", ucAssistantGroupIdMapTotal);

        //坐班中的医助、测试医助
        List<Long> allocatableUcAssistantIdList = getAllocatableAssistantIdList();
        log.info("获取坐班中医生助手列表: {} ", allocatableUcAssistantIdList);
        Map<Long, Integer> ucAssistantWorkOrderNumMap = getUcAssistantWorkOrderNumMap(allocatableUcAssistantIdList);
        log.info("获取医生助手已有工单数列表: {} ", ucAssistantWorkOrderNumMap);

        //坐班中医助列表
        List<Long> allocatableAssistantIdList = new ArrayList<>();
        //坐班中测试医助列表
        List<Long> testAllocatableAssistantIdList = new ArrayList<>();
        //将坐班中医助,测试分离
        splitAllocatableUcAssistantId(allocatableUcAssistantIdList, allocatableAssistantIdList, testAllocatableAssistantIdList, assistantTypeMap);

        //医助已有群组列表
        Map<Long, Set<String>> ucAssistantGroupIdMap = new HashMap<>();
        //测试医助已有群组列表
        Map<Long, Set<String>> testUcAssistantGroupIdMap = new HashMap<>();
        //测试医助，医助 已存在的群主分离
        splitUcAssistantGroupIdMap(ucAssistantGroupIdMap, testUcAssistantGroupIdMap, ucAssistantGroupIdMapTotal, assistantTypeMap);

        //医助已有工单数
        Map<Long, Integer> assistantWorkOrderNumMap = new HashMap<>();
        //测试医助已有工单数
        Map<Long, Integer> testAssistantWorkOrderNumMap = new HashMap<>();
        //将医助,测试医助 已有工单数分离
        splitWorkOrderNum(ucAssistantWorkOrderNumMap, assistantWorkOrderNumMap, testAssistantWorkOrderNumMap, assistantTypeMap);


        //查询销售池医生绑定bd(doctor_id,BD用户中心id)
        Map<Long, Long> doctorBindingBdMap = queryDoctorBindingBdInfo(toBeAllocatedList, whiteDoctorMap);
        //查询BD医助端的账号及状态<usUserId,status>
        Map<Long, Integer> assistantBdStatusMap = queryAssistantBdStatus(doctorBindingBdMap);

        WorkOrderAllocateBo workOrderAllocateBo = new WorkOrderAllocateBo();
        workOrderAllocateBo.setWhiteDoctorMap(whiteDoctorMap);
        //设置黑名单
        workOrderAllocateBo.setBlackDoctorMap(whiteDoctorMap);
        workOrderAllocateBo.setUcAssistantGroupIdMap(ucAssistantGroupIdMap);
        workOrderAllocateBo.setTestUcAssistantGroupIdMap(testUcAssistantGroupIdMap);
        workOrderAllocateBo.setAssistantWorkOrderNumMap(assistantWorkOrderNumMap);
        workOrderAllocateBo.setAllocatableAssistantIdList(allocatableAssistantIdList);
        workOrderAllocateBo.setTestAssistantWorkOrderNumMap(testAssistantWorkOrderNumMap);
        workOrderAllocateBo.setTestAllocatableAssistantIdList(testAllocatableAssistantIdList);
        workOrderAllocateBo.setDoctorBindingBdMap(doctorBindingBdMap);
        workOrderAllocateBo.setAssistantBdStatusMap(assistantBdStatusMap);
        return workOrderAllocateBo;
    }

    private void splitUcAssistantGroupIdMap(Map<Long, Set<String>> ucAssistantGroupIdMap, Map<Long, Set<String>> testUcAssistantGroupIdMap
            , Map<Long, Set<String>> ucAssistantGroupIdMapTotal, Map<Long, Integer> assistantTypeMap) {

        if (CollectionUtils.isEmpty(ucAssistantGroupIdMapTotal.entrySet())) {
            return;
        }
        for (Map.Entry<Long, Set<String>> entry : ucAssistantGroupIdMapTotal.entrySet()) {
            if (WorkOrderTypeEnum.DOCTOR_ASSISTANT.getWorkOrderType().equals(assistantTypeMap.get(entry.getKey()))) {
                ucAssistantGroupIdMap.put(entry.getKey(), entry.getValue());
            }
            if (WorkOrderTypeEnum.TEST_DOCTOR_ASSISTANT.getWorkOrderType().equals(assistantTypeMap.get(entry.getKey()))) {
                testUcAssistantGroupIdMap.put(entry.getKey(), entry.getValue());
            }
        }
    }

    /**
     * 工单分配--不使用工作流的处理逻辑
     */
    private void allotDealDetail(Map<Long, Integer> whiteDoctorMap, DaWorkOrderEntity daWorkOrderEntity,
                                 Map<Long, Set<String>> ucAssistantGroupIdMap, List<DaWorkOrderEntity> pendingList,
                                 Map<Long, Integer> assistantWorkOrderNumMap, List<Long> allocatableAssistantIdList,
                                 List<Long> testAllocatableAssistantIdList, Map<Long, Integer> testAssistantWorkOrderNumMap,
                                 Map<Long, Long> doctorBindingBdMap, Map<Long, Integer> assistantBdStatusMap) {
        //判断白名单类型--医助处理
        if (whiteDoctorMap.get(daWorkOrderEntity.getDoctorId()) != null
                && WorkOrderTypeEnum.DOCTOR_ASSISTANT.getWorkOrderType().equals(whiteDoctorMap.get(daWorkOrderEntity.getDoctorId()))) {
            allocateAssistant(ucAssistantGroupIdMap, daWorkOrderEntity, pendingList, assistantWorkOrderNumMap, allocatableAssistantIdList);
            return;
        }
        //判断白名单类型--测试处理
        if (whiteDoctorMap.get(daWorkOrderEntity.getDoctorId()) != null
                && WorkOrderTypeEnum.TEST_DOCTOR_ASSISTANT.getWorkOrderType().equals(whiteDoctorMap.get(daWorkOrderEntity.getDoctorId()))) {
            allocateAssistant(ucAssistantGroupIdMap, daWorkOrderEntity, pendingList, testAssistantWorkOrderNumMap, testAllocatableAssistantIdList);
            return;
        }
        //判断销售类型--销售处理
        if (whiteDoctorMap.get(daWorkOrderEntity.getDoctorId()) == null) {
            allocateAssistantBD(daWorkOrderEntity, pendingList, doctorBindingBdMap, assistantBdStatusMap);
        }
    }

    /**
     * 是否医助处理
     */
    public Boolean isAssistantDeal(DaWorkOrderEntity daWorkOrderEntity, Map<Long, Integer> whiteDoctorMap) {
        if (daWorkOrderEntity.getEventId().equals(DockingConstant.CREATE_PRIVATE_CHAT_TIME_OUT_EVENT)) {
            return true;
        }
        // 临观相关工单直接分配给医助
        if (Objects.equals(EventIdConstant.SCALE_TO_COMPLETED, daWorkOrderEntity.getEventId())
                || Objects.equals(EventIdConstant.OFFLINE_PRESCRIPTION, daWorkOrderEntity.getEventId())
                || Objects.equals(EventIdConstant.DRUG_RECEIPT, daWorkOrderEntity.getEventId())
                || Objects.equals(EventIdConstant.DRUG_MIDDLE, daWorkOrderEntity.getEventId())
                || Objects.equals(EventIdConstant.FOLLOW_UP_REMINDER, daWorkOrderEntity.getEventId())
                || Objects.equals(EventIdConstant.CURATIVE_EFFECT_FOLLOW, daWorkOrderEntity.getEventId())
        ) {
            return true;
        }
        //线下处方--且医生不在测试白名单的，分配给医助
        if (daWorkOrderEntity.getBusinessId().startsWith(DoctorAssistantConstant.OFFLINE_PRES_PREF)) {
            if (whiteDoctorMap.get(daWorkOrderEntity.getDoctorId()) == null
                    || whiteDoctorMap.get(daWorkOrderEntity.getDoctorId()).equals(WorkOrderTypeEnum.DOCTOR_ASSISTANT.getWorkOrderType())) {
                return true;
            }
        }
        return whiteDoctorMap.get(daWorkOrderEntity.getDoctorId()) != null
                && whiteDoctorMap.get(daWorkOrderEntity.getDoctorId()).equals(WorkOrderTypeEnum.DOCTOR_ASSISTANT.getWorkOrderType());
    }

    /**
     * 判断是否测试医助处理
     */
    public Boolean isTestAssistantDeal(DaWorkOrderEntity daWorkOrderEntity, Map<Long, Integer> whiteDoctorMap) {
        return whiteDoctorMap.get(daWorkOrderEntity.getDoctorId()) != null
                && whiteDoctorMap.get(daWorkOrderEntity.getDoctorId()).equals(WorkOrderTypeEnum.TEST_DOCTOR_ASSISTANT.getWorkOrderType());
    }

    /**
     * 判断是否销售医助处理
     */
    public Boolean isAllocateAssistantBD(DaWorkOrderEntity daWorkOrderEntity, Map<Long, Integer> whiteDoctorMap) {
        return whiteDoctorMap.get(daWorkOrderEntity.getDoctorId()) == null;
    }

    private Map<Long, Integer> queryAssistantBdStatus(Map<Long, Long> doctorBindingBdMap) {
        //判断医生绑定销售是否为空
        if (CollectionUtils.isEmpty(doctorBindingBdMap.entrySet())) {
            return new HashMap<>();
        }
        List<Long> assistantBdUcUserIdList = new ArrayList<>();
        for (Map.Entry<Long, Long> doctorBindingBdEntry : doctorBindingBdMap.entrySet()) {
            assistantBdUcUserIdList.add(doctorBindingBdEntry.getValue());
        }
        //根据销售id 查询销售医助信息
        Result<List<DaDoctorAssistantVO>> result = daDoctorAssistantFacade.selectAssistantByUserIdList(assistantBdUcUserIdList);
        if (result == null || CollectionUtils.isEmpty(result.getData())) {
            return new HashMap<>();
        }
        return result.getData().stream().collect(Collectors.toMap(DaDoctorAssistantVO::getUcUserId, DaDoctorAssistantVO::getAccountStatus));

    }

    private Map<Long, Long> queryDoctorBindingBdInfo(List<DaWorkOrderEntity> toBeAllocatedList, Map<Long, Integer> whiteDoctorMap) {
        //获取当前医生id,去除白名单
        List<Long> doctorIdList = toBeAllocatedList.stream().map(DaWorkOrderEntity::getDoctorId)
                .filter(e -> whiteDoctorMap.get(e) == null).collect(Collectors.toList());

        Map<Long, Long> doctorBindingBdMap = healthDoctorFeignClient.queryUcUserInfoId(doctorIdList);
        return doctorBindingBdMap == null ? new HashMap<>() : doctorBindingBdMap;
    }


    /**
     * @param daWorkOrderEntity    工单
     * @param pendingList          已分配-待处理
     * @param doctorBindingBdMap   医生绑定BD<doctorId,ucUserId>
     * @param assistantBdStatusMap BD医助对应的状态<ucUserId,accountStatus>
     */
    public void allocateAssistantBD(DaWorkOrderEntity daWorkOrderEntity, List<DaWorkOrderEntity> pendingList,
                                    Map<Long, Long> doctorBindingBdMap, Map<Long, Integer> assistantBdStatusMap) {
        //医生绑定销售id
        Long ucAssistantId = doctorBindingBdMap.get(daWorkOrderEntity.getDoctorId());
        if (ucAssistantId == null) {
            log.info("医生没有绑定的BD,doctorId={}, daWorkOrderEntity={}, 直接更新成无效", daWorkOrderEntity.getDoctorId(), daWorkOrderEntity);
            InvalidDaWorkOrder(ucAssistantId, daWorkOrderEntity, pendingList);
            return;
        }
        //BD医助状态
        Integer accountStatus = assistantBdStatusMap.get(ucAssistantId);
        if (accountStatus == null) {
            log.info("BD不能登录医生助手端,ucAssistantId={}, daWorkOrderEntity={}，直接更新成无效", ucAssistantId, daWorkOrderEntity);
            InvalidDaWorkOrder(ucAssistantId, daWorkOrderEntity, pendingList);
            return;
        }
        if (accountStatus == AccountStatusEnum.DISABLE.getAccountStatus()) {
            log.info("BD被禁用,ucAssistantId={}, daWorkOrderEntity={}，直接更新成无效", ucAssistantId, daWorkOrderEntity);
            InvalidDaWorkOrder(ucAssistantId, daWorkOrderEntity, pendingList);
            return;
        }
        updateDaWorkOrderEntity(daWorkOrderEntity, ucAssistantId);
        pendingList.add(daWorkOrderEntity);
    }

    private void InvalidDaWorkOrder(Long ucAssistantId, DaWorkOrderEntity daWorkOrderEntity, List<DaWorkOrderEntity> pendingList) {
        // 设置默认时间：2000-1-1
        /*SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date defaultDate = new Date();
        try {
            defaultDate = sdf.parse("2000-1-1");
        } catch (ParseException e) {

        }
        daWorkOrderEntity.setManageAllotTime(defaultDate);*/
        daWorkOrderEntity.setManageAllotTime(new Date());
        daWorkOrderEntity.setUcAssistantId(ucAssistantId == null ? -1 : ucAssistantId);
        daWorkOrderEntity.setOrderStatus(WorkOrderConstant.ORDER_STATUS_INVALID);
        // 用于标记一下
        daWorkOrderEntity.setChangedBy(666L);
        pendingList.add(daWorkOrderEntity);
    }

    private void splitAllocatableUcAssistantId(List<Long> allocatableUcAssistantIdList, List<Long> allocatableAssistantIdList,
                                               List<Long> testAllocatableAssistantIdList, Map<Long, Integer> assistantTypeMap) {
        for (Long ucAssistantId : allocatableUcAssistantIdList) {
            if (WorkOrderTypeEnum.DOCTOR_ASSISTANT.getWorkOrderType().equals(assistantTypeMap.get(ucAssistantId))) {
                allocatableAssistantIdList.add(ucAssistantId);
            }
            if (WorkOrderTypeEnum.TEST_DOCTOR_ASSISTANT.getWorkOrderType().equals(assistantTypeMap.get(ucAssistantId))) {
                testAllocatableAssistantIdList.add(ucAssistantId);
            }
        }
    }


    private void splitWorkOrderNum(Map<Long, Integer> ucAssistantWorkOrderNumMap, Map<Long, Integer> assistantWorkOrderNumMap,
                                   Map<Long, Integer> testAssistantWorkOrderNumMap, Map<Long, Integer> assistantTypeMap) {
        if (!ObjectUtils.isEmpty(ucAssistantWorkOrderNumMap)) {
            for (Map.Entry<Long, Integer> entry : ucAssistantWorkOrderNumMap.entrySet()) {
                if (WorkOrderTypeEnum.DOCTOR_ASSISTANT.getWorkOrderType().equals(assistantTypeMap.get(entry.getKey()))) {
                    assistantWorkOrderNumMap.put(entry.getKey(), entry.getValue());
                }
                if (WorkOrderTypeEnum.TEST_DOCTOR_ASSISTANT.getWorkOrderType().equals(assistantTypeMap.get(entry.getKey()))) {
                    testAssistantWorkOrderNumMap.put(entry.getKey(), entry.getValue());
                }
            }
        }
    }

    public void allocateAssistant(Map<Long, Set<String>> ucAssistantGroupIdMap,
                                  DaWorkOrderEntity daWorkOrderEntity,
                                  List<DaWorkOrderEntity> pendingList,
                                  Map<Long, Integer> ucAssistantWorkOrderNumMap,
                                  List<Long> allocatableUcAssistantIdList) {
        daWorkOrderEntity = allotByGroupId(daWorkOrderEntity, ucAssistantGroupIdMap);
        boolean addFlag = addPendingList(daWorkOrderEntity, pendingList, ucAssistantWorkOrderNumMap);
        if (addFlag) {
            log.info("会话id 优先分配 daWorkOrderEntity={}", daWorkOrderEntity);
            log.info("医生没有绑定的BD,doctorId={}, daWorkOrderEntity={}, 直接更新成无效", daWorkOrderEntity.getDoctorId(), daWorkOrderEntity);
//            InvalidDaWorkOrder(ucAssistantId, daWorkOrderEntity, pendingList);
            return;
        }
        if (CollectionUtils.isEmpty(allocatableUcAssistantIdList)) {
            log.info("没有可分配医生助手，daWorkOrderEntity={}", daWorkOrderEntity);
            return;
        }
        log.info("医生助手id 分配，daWorkOrderEntity={}", daWorkOrderEntity);
        daWorkOrderEntity = allotByUcAssistantId(daWorkOrderEntity, ucAssistantGroupIdMap, ucAssistantWorkOrderNumMap, allocatableUcAssistantIdList);
        addPendingList(daWorkOrderEntity, pendingList, ucAssistantWorkOrderNumMap);
    }

    public void allocateAssistantByWorkFlow(Map<Long, Set<String>> ucAssistantGroupIdMap,
                                            DaWorkOrderEntity daWorkOrderEntity,
                                            List<DaWorkOrderEntity> pendingList,
                                            Map<Long, Integer> ucAssistantWorkOrderNumMap,
                                            List<Long> allocatableUcAssistantIdList,
                                            Integer workOrderLimit) {
        daWorkOrderEntity = allotByGroupId(daWorkOrderEntity, ucAssistantGroupIdMap);
        boolean addFlag = addPendingList(daWorkOrderEntity, pendingList, ucAssistantWorkOrderNumMap);
        if (addFlag) {
            log.info("会话id 优先分配 daWorkOrderEntity={}", daWorkOrderEntity);
            return;
        }
        if (CollectionUtils.isEmpty(allocatableUcAssistantIdList)) {
            log.info("没有可分配医生助手 daWorkOrderEntity={}", daWorkOrderEntity);
            return;
        }
        log.info("医生助手id 分配 daWorkOrderEntity={}", daWorkOrderEntity);
        daWorkOrderEntity = allotByUcAssistantIdByWorkFlow(daWorkOrderEntity, ucAssistantGroupIdMap,
                ucAssistantWorkOrderNumMap, allocatableUcAssistantIdList, workOrderLimit);
        addPendingList(daWorkOrderEntity, pendingList, ucAssistantWorkOrderNumMap);
    }

    /**
     * 获取可分配任务的医生助手id, 分配工单
     *
     * @param ucAssistantWorkOrderNum      key ：医生助手id，value ：工单数
     * @param allocatableUcAssistantIdList 可分配医生助手id，坐班中
     * @return
     */
    private DaWorkOrderEntity allotByUcAssistantIdByWorkFlow(DaWorkOrderEntity daWorkOrderEntity,
                                                             Map<Long, Set<String>> ucAssistantGroupIdMap,
                                                             Map<Long, Integer> ucAssistantWorkOrderNum,
                                                             List<Long> allocatableUcAssistantIdList,
                                                             Integer workOrderLimit) {
        if (CollectionUtils.isEmpty(allocatableUcAssistantIdList)) {
            return daWorkOrderEntity;
        }
        Map<Long, Integer> valueResult = sortNum(ucAssistantWorkOrderNum);
        for (Long ucAssistantId : valueResult.keySet()) {
            if (!allocatableUcAssistantIdList.contains(ucAssistantId)) {
                continue;
            }
            if (workOrderLimit > valueResult.get(ucAssistantId)) {
                ucAssistantGroupIdMap = addUcAssistantIdGroupId(ucAssistantId, daWorkOrderEntity.getAssistantPatientGroupId(), ucAssistantGroupIdMap);
                ucAssistantGroupIdMap = addUcAssistantIdGroupId(ucAssistantId, daWorkOrderEntity.getDoctorPatientGroupId(), ucAssistantGroupIdMap);
                System.out.println("分配完成:医助id=" + ucAssistantId);
                return updateDaWorkOrderEntity(daWorkOrderEntity, ucAssistantId);
            }
        }
        return daWorkOrderEntity;
    }

    /**
     * 添加已分配(待处理)任务列表, 添加医助工单数
     *
     * @param daWorkOrderEntity
     * @param pendingList
     * @param ucAssistantWorkOrderNumMap
     * @return
     */
    private boolean addPendingList(DaWorkOrderEntity daWorkOrderEntity,
                                   List<DaWorkOrderEntity> pendingList,
                                   Map<Long, Integer> ucAssistantWorkOrderNumMap) {
        if (hasAllot(daWorkOrderEntity)) {
            // 添加到已分配(待处理)任务列表
            pendingList.add(daWorkOrderEntity);
            // 添加医助工单数
            addWorkOrderNum(daWorkOrderEntity.getUcAssistantId(), ucAssistantWorkOrderNumMap);
            return true;
        } else {
            return false;
        }
    }

    /**
     * 可分配医生助手id，坐班中
     *
     * @return
     */
    private List<Long> getAllocatableUcAssistantIdList() {
        Result<List<Long>> result = daDoctorAssistantFacade.selectUcUserIdByShiftStatus(ShiftStatusEnum.ON_DUTY.getValue());
        if (result == null || CollectionUtils.isEmpty(result.getData())) {
            return Collections.EMPTY_LIST;
        }
        return result.getData();
    }

    private List<Long> allUcAssistantIdList() {
        Result<List<Long>> result = daDoctorAssistantFacade.selectUcUserIdByAccountStatus(1);
        if (result == null || CollectionUtils.isEmpty(result.getData())) {
            return Collections.EMPTY_LIST;
        }
        return result.getData();
    }
    /**
     * 查询
     */

    /**
     * 医助已有群组id列表
     * key ：医生助手id，value ：群组id 列表
     *
     * @param allocatableUcAssistantIdList
     */
    private Map<Long, Set<String>> buildUcAssistantGroupIdMap(List<Long> allocatableUcAssistantIdList) {
        Map<Long, Set<String>> ucAssistantGroupIdMap = new HashMap<>();
        if (CollectionUtils.isEmpty(allocatableUcAssistantIdList)) {
            return ucAssistantGroupIdMap;
        }
        List<DaWorkOrderEntity> assistantPatientGroupIdList = daWorkOrderDao.queryAssistantPatientGroupIdByUcAssistantId(allocatableUcAssistantIdList);
        List<DaWorkOrderEntity> doctorPatientGroupIdList = daWorkOrderDao.queryDoctorPatientGroupIdByUcAssistantId(allocatableUcAssistantIdList);
        ucAssistantGroupIdMap = addMapByGroupType(assistantPatientGroupId, assistantPatientGroupIdList, ucAssistantGroupIdMap);
        ucAssistantGroupIdMap = addMapByGroupType(doctorPatientGroupId, doctorPatientGroupIdList, ucAssistantGroupIdMap);
        return ucAssistantGroupIdMap;
    }

    /**
     * 医助已有群组id列表
     *
     * @param groupType
     * @param orderEntityList
     * @param ucAssistantGroupIdMap
     * @return
     */
    private Map<Long, Set<String>> addMapByGroupType(String groupType, List<DaWorkOrderEntity> orderEntityList, Map<Long, Set<String>> ucAssistantGroupIdMap) {
        if (CollectionUtils.isNotEmpty(orderEntityList)) {
            for (DaWorkOrderEntity daWorkOrderEntity : orderEntityList) {
                Long ucAssistantId = daWorkOrderEntity.getUcAssistantId();
                String groupId;
                if (Objects.equals(doctorPatientGroupId, groupType)) {
                    groupId = daWorkOrderEntity.getDoctorPatientGroupId();
                } else if (Objects.equals(assistantPatientGroupId, groupType)) {
                    groupId = daWorkOrderEntity.getAssistantPatientGroupId();
                } else {
                    throw new DoctorAssistantException(BizCodeEnum.GROUP_ID_TYPE_ERROR);
                }
                if (Objects.equals(groupId, "0")) {
                    continue;
                }
                if (ucAssistantGroupIdMap.containsKey(ucAssistantId)) {
                    ucAssistantGroupIdMap.get(ucAssistantId).add(groupId);
                } else {
                    Set<String> groupIdList = new HashSet<>();
                    groupIdList.add(groupId);
                    ucAssistantGroupIdMap.put(ucAssistantId, groupIdList);
                }
            }
        }
        return ucAssistantGroupIdMap;
    }

    /**
     * 获取待分配任务列表
     *
     * @return
     */
    private List<DaWorkOrderEntity> getToBeAllocatedList(Integer limit) {
        List<DaWorkOrderEntity> toBeAllocatedList = daWorkOrderDao.queryToBeAllocatedList(limit);
        if (CollectionUtils.isEmpty(toBeAllocatedList)) {
            return Collections.EMPTY_LIST;
        }
        return toBeAllocatedList;
    }

    /**
     * 医助工单map
     * key ：医生助手id，value ：工单数
     *
     * @return
     */
    private Map<Long, Integer> getUcAssistantWorkOrderNumMap(List<Long> allocatableUcAssistantIdList) {
        Map<Long, Integer> ucAssistantWorkOrderNumMap = new LinkedHashMap<>();
        if (CollectionUtils.isEmpty(allocatableUcAssistantIdList)) {
            return ucAssistantWorkOrderNumMap;
        }
        for (Long ucAssistantId : allocatableUcAssistantIdList) {
            if (ucAssistantWorkOrderNumMap.containsKey(ucAssistantId)) {
                continue;
            }
            ucAssistantWorkOrderNumMap.put(ucAssistantId, 0);
        }
        List<WorkOrderNumDTO> workOrderNumDTOList = daWorkOrderDao.countByUcAssistantId();
        if (CollectionUtils.isEmpty(workOrderNumDTOList)) {
            return ucAssistantWorkOrderNumMap;
        }
        for (WorkOrderNumDTO workOrderNumDTO : workOrderNumDTOList) {
            ucAssistantWorkOrderNumMap.put(workOrderNumDTO.getUcAssistantId(), workOrderNumDTO.getNum());
        }
        return ucAssistantWorkOrderNumMap;
    }

    /**
     * 优先分配 同一会话id 的医生助手
     *
     * @param daWorkOrderEntity     待分配工单
     * @param ucAssistantGroupIdMap key ：医生助手id，value ：群组id 列表
     * @return
     */
    private DaWorkOrderEntity allotByGroupId(DaWorkOrderEntity daWorkOrderEntity,
                                             Map<Long, Set<String>> ucAssistantGroupIdMap) {
        for (Long ucAssistantId : ucAssistantGroupIdMap.keySet()) {
            Set<String> groupSet = ucAssistantGroupIdMap.get(ucAssistantId);
            if (CollectionUtils.isEmpty(groupSet)) {
                continue;
            }
            if (!checkNullGroupId(daWorkOrderEntity.getAssistantPatientGroupId())) {
                if (groupSet.contains(daWorkOrderEntity.getAssistantPatientGroupId())) {
                    daWorkOrderEntity = updateDaWorkOrderEntity(daWorkOrderEntity, ucAssistantId);
                    ucAssistantGroupIdMap = addUcAssistantIdGroupId(ucAssistantId, daWorkOrderEntity.getAssistantPatientGroupId(), ucAssistantGroupIdMap);
                }
            }
            if (!checkNullGroupId(daWorkOrderEntity.getDoctorPatientGroupId())) {
                if (groupSet.contains(daWorkOrderEntity.getDoctorPatientGroupId())) {
                    daWorkOrderEntity = updateDaWorkOrderEntity(daWorkOrderEntity, ucAssistantId);
                    ucAssistantGroupIdMap = addUcAssistantIdGroupId(ucAssistantId, daWorkOrderEntity.getDoctorPatientGroupId(), ucAssistantGroupIdMap);
                }
            }
            if (hasAllot(daWorkOrderEntity)) {
                return daWorkOrderEntity;
            }
        }
        return daWorkOrderEntity;
    }

    /**
     * 同一批 AssistantPatientGroupId 相同需要分配到同一组
     *
     * @param ucAssistantId
     * @param groupId
     * @param ucAssistantGroupIdMap
     * @return
     */
    private Map<Long, Set<String>> addUcAssistantIdGroupId(Long ucAssistantId, String groupId, Map<Long, Set<String>> ucAssistantGroupIdMap) {
        if (checkNullGroupId(groupId)) {
            return ucAssistantGroupIdMap;
        }
        if (ucAssistantGroupIdMap.containsKey(ucAssistantId)) {
            ucAssistantGroupIdMap.get(ucAssistantId).add(groupId);
        } else {
            Set<String> groupSet = new HashSet<>();
            groupSet.add(groupId);
            ucAssistantGroupIdMap.put(ucAssistantId, groupSet);
        }
        return ucAssistantGroupIdMap;
    }

    private boolean checkNullGroupId(String groupId) {
        return StringUtils.isBlank(groupId) || Objects.equals("0", groupId);
    }

    /**
     * 已经被分配
     *
     * @param daWorkOrderEntity
     * @return
     */
    private boolean hasAllot(DaWorkOrderEntity daWorkOrderEntity) {
        return StatusEnum.PENDING.getCode().equals(daWorkOrderEntity.getOrderStatus());
//        if (!Objects.equals(daWorkOrderEntity.getUcAssistantId(), null)
//                && !Objects.equals(daWorkOrderEntity.getUcAssistantId(), 0L)) {
//            return true;
//        }
//        return false;
    }

    /**
     * 医生助手，工单数 + 1
     *
     * @param ucAssistantId
     * @param ucAssistantWorkOrderNum
     * @return
     */
    private Map<Long, Integer> addWorkOrderNum(Long ucAssistantId, Map<Long, Integer> ucAssistantWorkOrderNum) {
        if (Objects.equals(ucAssistantId, null) || ucAssistantWorkOrderNum.isEmpty()) {
            return ucAssistantWorkOrderNum;
        }
        if (ucAssistantWorkOrderNum.containsKey(ucAssistantId)) {
            if (Objects.equals(ucAssistantWorkOrderNum.get(ucAssistantId), null)) {
                ucAssistantWorkOrderNum.put(ucAssistantId, 1);
            } else {
                ucAssistantWorkOrderNum.put(ucAssistantId, ucAssistantWorkOrderNum.get(ucAssistantId) + 1);
            }
        }
        return ucAssistantWorkOrderNum;
    }

    /**
     * 获取可分配任务的医生助手id, 分配工单
     *
     * @param ucAssistantWorkOrderNum      key ：医生助手id，value ：工单数
     * @param allocatableUcAssistantIdList 可分配医生助手id，坐班中
     * @return
     */
    private DaWorkOrderEntity allotByUcAssistantId(DaWorkOrderEntity daWorkOrderEntity,
                                                   Map<Long, Set<String>> ucAssistantGroupIdMap,
                                                   Map<Long, Integer> ucAssistantWorkOrderNum,
                                                   List<Long> allocatableUcAssistantIdList) {
        if (CollectionUtils.isEmpty(allocatableUcAssistantIdList)) {
            return daWorkOrderEntity;
        }
        Map<Long, Integer> valueResult = sortNum(ucAssistantWorkOrderNum);
        for (Long ucAssistantId : valueResult.keySet()) {
            if (!allocatableUcAssistantIdList.contains(ucAssistantId)) {
                continue;
            }
            if (workOrderLimit > valueResult.get(ucAssistantId)) {
                ucAssistantGroupIdMap = addUcAssistantIdGroupId(ucAssistantId, daWorkOrderEntity.getAssistantPatientGroupId(), ucAssistantGroupIdMap);
                ucAssistantGroupIdMap = addUcAssistantIdGroupId(ucAssistantId, daWorkOrderEntity.getDoctorPatientGroupId(), ucAssistantGroupIdMap);
                log.info("分配完成:医助id=" + ucAssistantId);
                return updateDaWorkOrderEntity(daWorkOrderEntity, ucAssistantId);
            }
        }
        return daWorkOrderEntity;
    }

    /**
     * 排序 value
     *
     * @param ucAssistantWorkOrderNum
     * @return
     */
    private Map<Long, Integer> sortNum(Map<Long, Integer> ucAssistantWorkOrderNum) {
        Map<Long, Integer> valueResult = new LinkedHashMap<>();
        for (Long aLong : ucAssistantWorkOrderNum.keySet()) {
            if (Objects.equals(ucAssistantWorkOrderNum.get(aLong), null)) {
                ucAssistantWorkOrderNum.put(aLong, 0);
            }
        }
        ucAssistantWorkOrderNum.entrySet().stream()
                .sorted(Map.Entry.comparingByValue())
                .forEachOrdered(b -> valueResult.put(b.getKey(), b.getValue()));
        return valueResult;
    }

    /**
     * 更新分配的工单信息
     *
     * @param pendingList
     */
    private void updatePendingList(List<DaWorkOrderEntity> pendingList) {
        if (CollectionUtils.isEmpty(pendingList)) {
            return;
        }
        daWorkOrderDao.updatePendingList(pendingList);
        Set<Long> promotionDivision = pendingList.stream().map(DaWorkOrderEntity::getUcAssistantId).collect(Collectors.toSet());
        promotionDivision.stream().forEach(e -> {
            Map<String, Object> content = new HashMap<>();
            content.put("ucAssistantId", e);
            imServiceApi.sendCustomMessageToUserByAdmin(UserTypeEnum.DOCTOR_ASSISTANT.getValue(), e, MsgTypeEnum.ASSISTANT_WORK_ALLOCATION.getBusinessType() + "", content);
        });
    }


    /**
     * 添加工单处理医助，修改工单状态
     *
     * @param daWorkOrderEntity
     * @param ucAssistantId
     * @return
     */
    private DaWorkOrderEntity updateDaWorkOrderEntity(DaWorkOrderEntity daWorkOrderEntity, Long ucAssistantId) {
        daWorkOrderEntity.setUcAssistantId(ucAssistantId);
        daWorkOrderEntity.setOrderStatus(StatusEnum.PENDING.getCode());
        daWorkOrderEntity.setManageAllotTime(new Date());
        return daWorkOrderEntity;
    }

    private void finishOrderExitPrivateGroup(DaWorkOrderEntity workOrder) {
        //查询该医生下该患者是否存在未处理完的工单，没有就退出群聊
        List<DaWorkOrderEntity> daWorkOrderEntities = this.list(Wrappers.<DaWorkOrderEntity>lambdaUpdate()
                .eq(DaWorkOrderEntity::getPatientId, workOrder.getPatientId())
                .eq(DaWorkOrderEntity::getUcDoctorId, workOrder.getUcDoctorId())
                .le(DaWorkOrderEntity::getOrderStatus, StatusEnum.PROCESSING.getCode())
        );
        if (CollectionUtils.isEmpty(daWorkOrderEntities)) {
            //获取私聊群groupId
            CommonResponse<PrivateGroupVO> commonResponse = imServiceApi.getPrivateGroup(workOrder.getUcPatientId(), workOrder.getUcDoctorId());
            if (commonResponse.isSuccess() && null != commonResponse.getData()) {
                if (StringUtils.isNotEmpty(commonResponse.getData().getGroupId())) {
                    log.info("退出私聊群,groupId:" + commonResponse.getData().getGroupId());
                    //退出群聊
                    imServiceApi.removeGroupMember(commonResponse.getData().getGroupId(), workOrder.getUcAssistantId(), UserTypeEnum.DOCTOR_ASSISTANT);
                }
            }
        }
    }


    @Override
    public Result<GroupChatIdVO> handelWorkOrder(WorkOrderBaseRequest request) {
        Long ucUserId = UserUtil.getUserId();
        GroupChatIdVO chatIdVO = new GroupChatIdVO();
        request.setRequestId(IdWorker.getId());
        request.setEventName(WorkOrderCenterEventTypeEnum.DEAL_EVENT.getValue());
        Ensure.that(request.getWorkOrderId()).isNotNull().orThrowBusinessException(BizCodeEnum.REQUEST_CAN_NOT_BLANK);
        cn.strong.common.base.Result<WorkOrderInfoRespDto> result = workOrderCenterFeignClient.queryWorkOrderById(request.getWorkOrderId());
        if (null == result.getData()) {
            return Result.failed(BizCodeEnum.DA_WORK_ORDER_NOT_EXIST.getMessage());
        }
        WorkOrderInfoRespDto workOrder = result.getData();
        List<Integer> concurrencyState = Arrays.asList(
                WorkOrderState.DOING.getCode(), WorkOrderState.INVALID.getCode(),
                WorkOrderState.FINISHED.getCode(), WorkOrderState.EXPIRED.getCode()
        );
        if (concurrencyState.contains(workOrder.getState())) {
            return Result.failed("工单状态已变更，无法处理");
        }
        HealthExtraInfo extraInfoDTO = parseExtraInfoJson(workOrder.getExtraInfo());
        log.info("工单处理,ucPatientId:{},ucDoctorId:{}", extraInfoDTO.getUcPatientId(), extraInfoDTO.getUcDoctorId());
        Integer groupType = ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue();
        String groupId = "";
        if (Objects.equals(WorkOrderBusinessType.GUIDE_CONSULT.getCode(), workOrder.getBusinessType())
                || Objects.equals(workOrder.getBusinessType(), WorkOrderBusinessType.REQUIREMENT_TRACKING.getCode())) {
            groupType = ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue();
        }
        //查询群id
        CommonResponse<PatientGroupChatIdDTO> groupChatIdResp = imServiceApi.getPatientGroupChatIdByGroupType(extraInfoDTO.getUcPatientId(), extraInfoDTO.getUcDoctorId(), groupType);
        if (!(Objects.equals(WorkOrderBusinessType.GUIDE_CONSULT.getCode(), workOrder.getBusinessType()) || Objects.equals(workOrder.getBusinessType(), WorkOrderBusinessType.REQUIREMENT_TRACKING.getCode()))) {
            groupId = Optional.ofNullable(groupChatIdResp).map(g -> g.getData()).map(group -> group.getGroupId()).orElse(StringUtils.EMPTY);
            chatIdVO.setGroupId(groupId);
        } else {
            groupId = Optional.ofNullable(groupChatIdResp).map(g -> g.getData()).map(group -> group.getGuideConsultGroupId()).orElse(StringUtils.EMPTY);
            chatIdVO.setGuideConsultGroupId(groupId);
        }
        if (StringUtils.isEmpty(groupId)) {
            return Result.failed("群聊不存在");
        }
        JSONObject jsonObject = workOrderCenterFeignClient.sendEventHandle(convertJsonObject(request));
        log.info("工单处理请求结果 jsonObject:{}", jsonObject);
        String gId = Optional.ofNullable(groupChatIdResp).map(g -> g.getData()).map(group -> group.getGroupId()).orElse(StringUtils.EMPTY);
        exitGroupService.initSatisfactionEvaluation(gId, extraInfoDTO.getUcPatientId());
        return Result.success(chatIdVO);
    }

    @Override
    public Result<PageResult<PendingWorkOrderVO>> getPendingWorkOrderList(QueryWorkInfoPage request) {
        Long ucUserId = UserUtil.getUserId();
        Result<DaDoctorAssistantVO> doctorAssistantVOResult = daDoctorAssistantFacade.selectByUcUserId(ucUserId);
        request.setSelectType(WorkOrderStateTypeEnum.PENDING.getCode());
        request.setBelongUserId(String.valueOf(ucUserId));
        request.setBelongUserErpSn(doctorAssistantVOResult.getData().getErpId());
        cn.strong.common.base.Result<cn.strong.common.base.Page<WorkOrderInfoRespDto>> pageResultResponse;
        if (pgQueryAndExportSwitch) {
            log.info("getPendingWorkOrderList数据查询queryByAssistantPageWithPostGre");
            pageResultResponse = workOrderCenterFeignClient.queryByAssistantPageWithPostGre(request);
        } else {
            log.info("getPendingWorkOrderList数据查询queryWorkOrderByPage");
            pageResultResponse = workOrderCenterFeignClient.queryWorkOrderByPage(request);
        }

        Boolean success = pageResultResponse.getSuccess();
        if (!success) {
            log.error("pageResultResponse 返回值:{}", pageResultResponse);
        }
        cn.strong.common.base.Page<WorkOrderInfoRespDto> data = pageResultResponse.getData();
        List<PendingWorkOrderVO> voList = new ArrayList<>();
        Map<String, Integer> activityFlagMap = getActivityFlagMap(data.getDataList());
        data.getDataList().forEach(d -> {
            PendingWorkOrderVO vo = new PendingWorkOrderVO();
            vo.setWorkOrderId(String.valueOf(d.getId()));
            vo.setCreateAt(Date.from(d.getCreatedOn().atZone(ZoneId.systemDefault()).toInstant()));
            HealthExtraInfo extraInfoDTO = parseExtraInfoJson(d.getExtraInfo());
            vo.setPatientName(extraInfoDTO.getUcPatientName());
            vo.setUcPatientId(extraInfoDTO.getUcPatientId());
            vo.setDoctorName(extraInfoDTO.getUcDoctorName());
            vo.setUcDoctorId(extraInfoDTO.getUcDoctorId());
            vo.setAssistantPatientGroupId(extraInfoDTO.getAssistantPatientGroupId());
            vo.setDoctorPatientGroupId(extraInfoDTO.getDoctorPatientGroupId());
            vo.setWorkOrderName(d.getTitle());
            vo.setWorkOrderType(d.getBusinessType());
            vo.setWorkOrderTypeDesc(getWorkOrderTypeDesc(d.getBusinessType(), extraInfoDTO));
            vo.setPriority(d.getPriority());
            vo.setTransferFlag(extraInfoDTO.getTransferFlag());
            vo.setBeRemindedType(extraInfoDTO.getReminderType());
            vo.setReminder(extraInfoDTO.getReminder());
            String serialNumber = extraInfoDTO.getSerialNumber();
            if (StringUtils.isNotEmpty(serialNumber)) {
                vo.setSerialNumber(extraInfoDTO.getSerialNumber());
                vo.setActivityFlag(PrescriptionConstant.PRES_ACTIVITY_NOT_EXIST);
                Integer activityFlag = activityFlagMap.get(serialNumber);
                if (Objects.nonNull(activityFlag)) {
                    vo.setActivityFlag(activityFlag);
                }
            }
            vo.setHeardUrl(extraInfoDTO.getIcon());
            vo.setPriority(d.getPriority());
            vo.setWorkOrderTask(extraInfoDTO.getWorkOrderTask());
            vo.setReserveSn(extraInfoDTO.getOrderNumber());
            voList.add(vo);
        });

        // 组装结果
        PageResult<PendingWorkOrderVO> pageResult = new PageResult<>(voList, data.getTotalSize(), data.getPageSize(), data.getCurPage());
        return Result.success(pageResult);
    }

    @Override
    public Result<WorkOrderCountVO> queryCount(String erpSn) {
        Long ucUserId = UserUtil.getUserId();
        Result<DaDoctorAssistantVO> result = daDoctorAssistantFacade.selectByUcUserId(ucUserId);
        Ensure.that(ucUserId).isNotNull().orThrowBusinessException(BizCodeEnum.DA_NOT_EXIST);
        WorkOrderCountVO vo = new WorkOrderCountVO();
        try {
            QueryCountRespDto data = workOrderCenterFeignClient.queryCount(StringUtils.isNotEmpty(erpSn) ? erpSn : result.getData().getErpId(), WorkOrderType.DA_FOLLOW.getCode()).getData();
            vo.setPendingCount(data.getPendingCount());
            vo.setProcessingCount(data.getDoingCount());
        } catch (Exception e) {
            return Result.failed(e.getMessage());
        }
        return Result.success(vo);
    }

    @Override
    public Result<List<ProcessingWorkOrderVO>> getProcessingWorkOrderList(QueryWorkInfoPage request) {
        Long ucUserId = UserUtil.getUserId();
        Result<DaDoctorAssistantVO> result = daDoctorAssistantFacade.selectByUcUserId(ucUserId);
        Ensure.that(result.getData()).isNotNull().orThrowBusinessException(BizCodeEnum.DA_NOT_EXIST);
        Map<String, List<WorkOrderInfoRespDto>> workOrderMap = new HashMap<>();
        Set<BatchQueryGroupDTO> batchGroupIdsSet = new HashSet<>();
        WorkOrderInfoQueryReq req = new WorkOrderInfoQueryReq();
        req.setBelongUserErpSn(result.getData().getErpId());
        req.setBelongUserId(String.valueOf(ucUserId));
        req.setStateList(Lists.newArrayList(WorkOrderStateTypeEnum.DOING.getCode()));
        req.setType(WorkOrderType.DA_FOLLOW.getCode());
        req.setWorkOrderId(request.getWorkOrderId());
        req.setBusinessType(request.getBusinessType());
        req.setName(request.getQueryName());
        req.setOrderByModifiedOn(YesNoEnum.NO.getValue());
        try {
            log.info("处理中工单请求req:{}", JSONObject.toJSONString(req));
            cn.strong.common.base.Result<List<WorkOrderInfoRespDto>> response = workOrderCenterFeignClient.queryWorkOrder(req);
            List<WorkOrderInfoRespDto> workOrderInfoRespDtos = response.getData();
            workOrderInfoRespDtos.forEach(s -> {
                BatchQueryGroupDTO batchGroupIdsDTO = new BatchQueryGroupDTO();
                HealthExtraInfo extraInfoDTO = parseExtraInfoJson(s.getExtraInfo());
                if (null != extraInfoDTO.getUcPatientId()) {
                    batchGroupIdsDTO.setUcPatientId(extraInfoDTO.getUcPatientId());
                    batchGroupIdsDTO.setUcDoctorId(extraInfoDTO.getUcDoctorId());
                    batchGroupIdsDTO.setGroupType(ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
                    if (Objects.equals(WorkOrderBusinessType.GUIDE_CONSULT.getCode(), s.getBusinessType())
                            || Objects.equals(s.getBusinessType(), WorkOrderBusinessType.REQUIREMENT_TRACKING.getCode())) {
                        batchGroupIdsDTO.setGroupType(ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue());
                    }
                    batchGroupIdsSet.add(batchGroupIdsDTO);
                }
                collectWorkOrder(workOrderMap, s);
            });
        } catch (Exception e) {
            return Result.failed(e.getMessage());
        }
        //查询工单对应的群组以及最后一条聊天内容
        CommonResponse<List<WorkOrderGroupInfoDTO>> groupInfoResponse = imServiceApi.getWorkOrderGroupInfoByUcUserIds(new ArrayList<>(batchGroupIdsSet));
        List<WorkOrderGroupInfoDTO> groupInfoData = groupInfoResponse.getData();
        List<Long> ucPatientIds = groupInfoData.stream().map(WorkOrderGroupInfoDTO::getUcPatientId).collect(Collectors.toList());
        Result<List<PatientVO>> patientVOsResult = patientFacade.selectByUcUserIdsPost(ucPatientIds);
        List<PatientVO> patientVOS = patientVOsResult.getData();
        Map<Long, PatientVO> patientVOMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(patientVOS)) {
            patientVOMap = patientVOS.stream().collect(Collectors.toMap(PatientVO::getUcUserId, v -> v, (k1, k2) -> k2));
        }
        List<ProcessingWorkOrderVO> workOrderVOList = new ArrayList<>();
        for (WorkOrderGroupInfoDTO groupInfoDTO : groupInfoData) {
            ProcessingWorkOrderVO vo = BeanUtil.copyProperties(groupInfoDTO, ProcessingWorkOrderVO.class);
            vo.setChatRecord(BeanUtil.copyProperties(groupInfoDTO.getChatRecordDTO(), ChatRecordVO.class));
            PatientVO patientVO = patientVOMap.get(groupInfoDTO.getUcPatientId());
            if (Objects.equals(ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue(), groupInfoDTO.getGroupType())) {
                vo.setGroupName(groupInfoDTO.getGroupName());
            } else {
                String doctorName = Optional.ofNullable(groupInfoDTO).map(WorkOrderGroupInfoDTO::getDoctorInfo).map(GroupMemberInfoVO::getUsername).orElse(StringUtils.EMPTY);
                if (Objects.nonNull(patientVO) && StringUtils.isNotEmpty(doctorName)) {
                    vo.setGroupName(String.format(DoctorAssistantConstant.GROUP_NAME, doctorName, StringUtils.isNotEmpty(patientVO.getName()) ? patientVO.getName() : patientVO.getNickName()));
                } else {
                    vo.setGroupName(groupInfoDTO.getGroupName());
                }
            }
//            vo.setGroupWorkOrders(buildGroupProcessingWorkOrders(workOrderMap, groupInfoDTO));
            CommonResponse<PatientGroupChatIdDTO> chatIdResp = imServiceApi.getPatientGroupChatIdByGroupType(groupInfoDTO.getUcPatientId(), groupInfoDTO.getUcDoctorId(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
            if (chatIdResp.isSuccess() && Objects.nonNull(chatIdResp.getData())) {
                vo.setAssistantPatientGroupId(chatIdResp.getData().getPrivateGroupId());
            }
            workOrderVOList.add(vo);
        }
        workOrderVOList = workOrderVOList.stream().sorted(Comparator.comparing(ProcessingWorkOrderVO::getGroupType, Comparator.nullsLast(Integer::compareTo)).reversed()).collect(Collectors.toList());
        return Result.success(workOrderVOList);
    }


    private List<GroupWorkOrderVO> buildGroupProcessingWorkOrders(Map<String, List<WorkOrderInfoRespDto>> workOrderMap, WorkOrderGroupInfoDTO groupInfoDTO) {
        List<GroupWorkOrderVO> workOrderVOS = new ArrayList<>();
        String mapKey = buildWorkOrderRelationGroupKey(groupInfoDTO.getGroupType(), groupInfoDTO.getUcPatientId(), groupInfoDTO.getUcDoctorId());
        List<WorkOrderInfoRespDto> dtoList = workOrderMap.get(mapKey);
        if (CollectionUtils.isNotEmpty(dtoList)) {
            Map<String, Integer> activityFlagMap = getActivityFlagMap(dtoList);
            dtoList.forEach(d -> {
                GroupWorkOrderVO groupWorkOrderVO = new GroupWorkOrderVO();
                groupWorkOrderVO.setWorkOrderId(String.valueOf(d.getId()));
                groupWorkOrderVO.setBusinessType(d.getBusinessType());
                groupWorkOrderVO.setWorkOrderStatus(d.getState());
                groupWorkOrderVO.setPriority(d.getPriority());
                HealthExtraInfo extraInfo = parseExtraInfoJson(d.getExtraInfo());
                String serialNumber = extraInfo.getSerialNumber();
                groupWorkOrderVO.setWorkBusinessTypeDesc(getWorkOrderTypeDesc(d.getBusinessType(), extraInfo));
                if (StringUtils.isNotEmpty(serialNumber)) {
                    groupWorkOrderVO.setSerialNumber(serialNumber);
                    groupWorkOrderVO.setActivityFlag(PrescriptionConstant.PRES_ACTIVITY_NOT_EXIST);
                    Integer activityFlag = activityFlagMap.get(serialNumber);
                    if (Objects.nonNull(activityFlag)) {
                        groupWorkOrderVO.setActivityFlag(activityFlag);
                    }
                }
                groupWorkOrderVO.setReserveSn(extraInfo.getOrderNumber());
                workOrderVOS.add(groupWorkOrderVO);
            });
        }
        return workOrderVOS;
    }

    @Override
    public Result<ProcessingWorkOrderGroupInfoVO> getWorkOrderGroupInfo(String groupId) {
        Long ucUserId = UserUtil.getUserId();
        Result<DaDoctorAssistantVO> daDoctorAssistantVOResult = daDoctorAssistantFacade.selectByUcUserId(ucUserId);
        DaDoctorAssistantVO daDoctorAssistant = daDoctorAssistantVOResult.getData();
        Ensure.that(daDoctorAssistant).isNotNull().orThrowBusinessException(BizCodeEnum.DA_NOT_EXIST);
        ProcessingWorkOrderGroupInfoVO vo = new ProcessingWorkOrderGroupInfoVO();
        //调用im服务(查询/加入)群聊
//        WorkOrderGroupInfoVO workOrderGroupInfoVO = getWorkOrderGroupInfoVO(groupId);
        GroupInfoVO workOrderGroupInfoVO = getGroupInfoVO(groupId);
        Long ucPatientId = workOrderGroupInfoVO.getPatientInfo().getUcUserId();
        Long ucDoctorId = Optional.ofNullable(workOrderGroupInfoVO).map(GroupInfoVO::getDoctorInfo).map(DoctorInfoVO::getUcUserId).orElse(null);
        CommonResponse<PatientGroupChatIdDTO> gpoupIdResult = imServiceApi.getPatientGroupChatId(ucPatientId, ucDoctorId);
        vo.setGroupInfo(workOrderGroupInfoVO);
        vo.setAssistantPatientGroupId(Optional.ofNullable(gpoupIdResult.getData()).map(PatientGroupChatIdDTO::getPrivateGroupId).orElse(StringUtils.EMPTY));
        WorkOrderInfoQueryReq req = new WorkOrderInfoQueryReq();
        req.setUcDoctorId(ucDoctorId);
        req.setUcPatientId(ucPatientId);
        //关联工单只展示待处理、处理中工单
        req.setStateList(Lists.newArrayList(WorkOrderState.PENDING.getCode(), WorkOrderState.DOING.getCode()));
        req.setType(WorkOrderType.DA_FOLLOW.getCode());
        //导诊群只查询关联的导诊类型工单
        if (Objects.equals(ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue(), workOrderGroupInfoVO.getGroupType())) {
            req.setBusinessTypeList(Arrays.asList(WorkOrderBusinessType.GUIDE_CONSULT.getCode(), WorkOrderBusinessType.REQUIREMENT_TRACKING.getCode()));
        }
        cn.strong.common.base.Result<List<WorkOrderInfoRespDto>> workOrderListResult = workOrderCenterFeignClient.queryWorkOrder(req);
        List<WorkOrderInfoRespDto> workOrderInfoRespDtos = workOrderListResult.getData();
        List<GroupWorkOrderVO> groupWorkOrderList = new ArrayList<>();
        Map<String, Integer> activityFlagMap = getActivityFlagMap(workOrderInfoRespDtos);
        for (WorkOrderInfoRespDto workOrderInfoRespDto : workOrderInfoRespDtos) {
            GroupWorkOrderVO workOrderVO = buildGroupWorkOrderVO(workOrderInfoRespDto, activityFlagMap, daDoctorAssistant);
            groupWorkOrderList.add(workOrderVO);
        }
        //状态、日期排序
        if (CollectionUtils.isNotEmpty(groupWorkOrderList)) {
            groupWorkOrderList = groupWorkOrderList.stream().sorted(Comparator.comparing(GroupWorkOrderVO::getWorkOrderStatus, Comparator.reverseOrder())
                    .thenComparing(GroupWorkOrderVO::getDealTime, Comparator.nullsLast(Date::compareTo))).collect(Collectors.toList());
        }
        vo.setGroupWorkOrderList(groupWorkOrderList);
        return Result.success(vo);
    }

    private GroupWorkOrderVO buildGroupWorkOrderVO(WorkOrderInfoRespDto dto, Map<String, Integer> activityFlagMap, DaDoctorAssistantVO daDoctorAssistant) {
        GroupWorkOrderVO workOrderVO = new GroupWorkOrderVO();
        workOrderVO.setWorkOrderId(String.valueOf(dto.getId()));
        workOrderVO.setBusinessType(dto.getBusinessType());
        workOrderVO.setCreateAt(Date.from(dto.getCreatedOn().atZone(ZoneId.systemDefault()).toInstant()));
        HealthExtraInfo extraInfo = parseExtraInfoJson(dto.getExtraInfo());
        workOrderVO.setWorkBusinessTypeDesc(getWorkOrderTypeDesc(dto.getBusinessType(), extraInfo));
        workOrderVO.setTransferFlag(extraInfo.getTransferFlag());
        workOrderVO.setWorkOrderStatus(dto.getState());
        workOrderVO.setTitle(dto.getTitle());
        workOrderVO.setHandler(extraInfo.getAcceptorName());
        workOrderVO.setHandlerType(dto.getType());
        workOrderVO.setBelongCurrentHandler(WorkOrderType.DA_FOLLOW.getCode().equals(dto.getType()) && daDoctorAssistant.getErpId().equals(extraInfo.getErpSn()));
        workOrderVO.setWorkOrderTask(extraInfo.getWorkOrderTask());
        workOrderVO.setDealTime(localDateTimeConvertToDate(dto.getDealTime()));
        String serialNumber = extraInfo.getSerialNumber();
        if (StringUtils.isNotEmpty(serialNumber)) {
            workOrderVO.setSerialNumber(extraInfo.getSerialNumber());
            workOrderVO.setActivityFlag(PrescriptionConstant.PRES_ACTIVITY_NOT_EXIST);
            Integer activityFlag = activityFlagMap.get(serialNumber);
            if (Objects.nonNull(activityFlag)) {
                workOrderVO.setActivityFlag(activityFlag);
            }
        }
        workOrderVO.setReserveSn(extraInfo.getOrderNumber());
        workOrderVO.setIsDoingInvalid(extraInfo.getIsDoingInvalid());
        workOrderVO.setFollUpPlanId(extraInfo.getFollUpPlanId());
        if (Objects.equals(WorkOrderBusinessType.FOLLOWING_PUSH.getCode(),workOrderVO.getBusinessType())){
            workOrderVO.setFollUpPlanFlowId(extraInfo.getFollowUpPlanFlowId());
        }
        return workOrderVO;
    }

    private GroupWorkOrderVO buildGroupWorkOrderVOV2(WorkOrderInfoRespDto dto, Map<String, Integer> activityFlagMap, DaDoctorAssistantVO daDoctorAssistant, Long letaoUserId) {
        GroupWorkOrderVO workOrderVO = new GroupWorkOrderVO();
        workOrderVO.setWorkOrderId(String.valueOf(dto.getId()));
        workOrderVO.setBusinessType(dto.getBusinessType());
        workOrderVO.setCreateAt(Date.from(dto.getCreatedOn().atZone(ZoneId.systemDefault()).toInstant()));
        workOrderVO.setCurrentWorkOrderFlag(Objects.equals(WorkOrderType.DA_FOLLOW.getCode(), dto.getType()) && Objects.equals(letaoUserId, dto.getBelongUserId()));
        workOrderVO.setCurrentHandlerLetaoUserId(dto.getBelongUserId());
        workOrderVO.setStateTag(dto.getStateTag());
        workOrderVO.setAllocatedNum(dto.getAllocatedNum());
        workOrderVO.setRemark(dto.getRemark());

        HealthExtraInfo extraInfo = parseExtraInfoJson(dto.getExtraInfo());
        workOrderVO.setCurrentHandlerName(extraInfo.getAcceptorName());
        workOrderVO.setWorkBusinessTypeDesc(getWorkOrderTypeDesc(dto.getBusinessType(), extraInfo));
        workOrderVO.setTransferFlag(extraInfo.getTransferFlag());
        workOrderVO.setWorkOrderStatus(dto.getState());
        workOrderVO.setTitle(dto.getTitle());
        workOrderVO.setHandler(extraInfo.getAcceptorName());
        workOrderVO.setHandlerType(dto.getType());
        workOrderVO.setBelongCurrentHandler(WorkOrderType.DA_FOLLOW.getCode().equals(dto.getType()) && daDoctorAssistant.getErpId().equals(extraInfo.getErpSn()));
        workOrderVO.setWorkOrderTask(extraInfo.getWorkOrderTask());
        workOrderVO.setDealTime(localDateTimeConvertToDate(dto.getDealTime()));
        workOrderVO.setExtraInfo(dto.getExtraInfo());
        buildQuickDealNavigationBusinessInfoByExtraInfo(workOrderVO, dto, extraInfo);
        String serialNumber = extraInfo.getSerialNumber();
        if (StringUtils.isNotEmpty(serialNumber)) {
            workOrderVO.setSerialNumber(extraInfo.getSerialNumber());
            workOrderVO.setActivityFlag(PrescriptionConstant.PRES_ACTIVITY_NOT_EXIST);
            Integer activityFlag = activityFlagMap.get(serialNumber);
            if (Objects.nonNull(activityFlag)) {
                workOrderVO.setActivityFlag(activityFlag);
            }
        }
        workOrderVO.setReserveSn(extraInfo.getOrderNumber());
        workOrderVO.setIsDoingInvalid(extraInfo.getIsDoingInvalid());
        workOrderVO.setFollUpPlanId(extraInfo.getFollUpPlanId());
        if (Objects.equals(WorkOrderBusinessType.FOLLOWING_PUSH.getCode(),workOrderVO.getBusinessType())){
            workOrderVO.setFollUpPlanFlowId(extraInfo.getFollowUpPlanFlowId());
        }
        // 设置挂起标识
        workOrderVO.setSuspendTag(dto.getSuspendTag());
        workOrderVO.setFeedbackNumber(extraInfo.getFeedbackNumber());
        workOrderVO.setFollowUpPlanCardId(extraInfo.getFollowUpPlanCardId());
        workOrderVO.setMedicationScheduleId(StrUtil.isNotBlank(extraInfo.getPatientMedicationScheduleId()) ? Long.valueOf(extraInfo.getPatientMedicationScheduleId()) : null);
        return workOrderVO;
    }

    private void buildQuickDealNavigationBusinessInfoByExtraInfo(GroupWorkOrderVO workOrderVO, WorkOrderInfoRespDto dto, HealthExtraInfo extraInfo) {
        OperationRecord operationRecord = operationRecordService.getLastWorkOrderOperation(Long.valueOf(workOrderVO.getWorkOrderId()));
        log.info("saveOperationRecord, workId={},dto.getId={}, operationRecord={}", workOrderVO.getWorkOrderId(), dto.getId(), operationRecord);
        setOperationInfo(workOrderVO, operationRecord);
        switch (dto.getBusinessType()) {
            case WorkOrderBusinessTypeNumConstant.EFFECTIVE_SCAN_CODE :
                workOrderVO.setQuickDealNavigationBusinessId(String.valueOf(extraInfo.getCureReserveId()));
                break;
            case WorkOrderBusinessTypeNumConstant.FOLLOWUP_DATE_DISAGREE :
                workOrderVO.setQuickDealNavigationBusinessId(String.valueOf(extraInfo.getCureReserveId()));
                workOrderVO.setQuickDealNavigationRelationAccountType(extraInfo.getReminderType());
                CureReserveInfoResponse response = cureFeignPlus.baseDetail(extraInfo.getCureReserveId());
                String dateStr = DateUtil.formatDate(response.getDoctorIntentionDate());
                if (!Objects.equals(DateUtil.DOCTOR_INTENTION_DEFAULT_DATE_TIME, dateStr)) {
                    workOrderVO.setQuickDealNavigationBusinessDate(dateStr);
                }
                workOrderVO.setQuickDealNavigationOtherRemark(buildQuickRemark(response));
                break;
            case WorkOrderBusinessTypeNumConstant.REQUIREMENT_TRACKING:
                workOrderVO.setQuickDealNavigationBusinessFollowRemark(buildRequirementTrackingQuickRemark(extraInfo.getUcPatientId()));
                break;
            case WorkOrderBusinessTypeNumConstant.WATI_REPLY_PATIENT:
                workOrderVO.setQuickDealNavigationDisplayFlag(YesNoEnum.NO.getValue());
                workOrderVO.setQuickDealNavigationBusinessFollowRemark(buildPrivateChatQuickRemark(extraInfo.getUcPatientId(), extraInfo.getUcDoctorId(), Long.valueOf(workOrderVO.getWorkOrderId())));
                if (StrUtil.isNotEmpty(workOrderVO.getQuickDealNavigationBusinessFollowRemark())) {
                    workOrderVO.setQuickDealNavigationDisplayFlag(YesNoEnum.YES.getValue());
                }
                if (StrUtil.isNotEmpty(extraInfo.getChatSummaryId())) {
                    Boolean chatSummaryNavigationStatus = aiAgentBusinessService.getChatSummaryNavigationStatus(extraInfo.getChatSummaryId());
                    if (BooleanUtil.isTrue(chatSummaryNavigationStatus)) {
                        workOrderVO.setQuickDealNavigationBusinessId(extraInfo.getChatSummaryId());
                        workOrderVO.setQuickDealNavigationDisplayFlag(YesNoEnum.YES.getValue());
                    }
                }
                break;
            case WorkOrderBusinessTypeNumConstant.FOLLOWUP_TRACK:
                if (Objects.nonNull(extraInfo.getCureReserveId())){
                    workOrderVO.setBusinessId(String.valueOf(extraInfo.getCureReserveId()));
                }
            case WorkOrderBusinessTypeNumConstant.FOLLOWUP_REMIND:
            case WorkOrderBusinessTypeNumConstant.TO_BE_PAY:
            case WorkOrderBusinessTypeNumConstant.TO_ADD_FOLLOWUP_DATE:
            case WorkOrderBusinessTypeNumConstant.FOLLOWUP_DATE_UN_CONFIRM :
            case WorkOrderBusinessTypeNumConstant.SUPPLEMENT_MEDICAL_RECORD_ISSUANCE:
                workOrderVO.setQuickDealNavigationDisplayFlag(YesNoEnum.NO.getValue());
                if (StrUtil.isNotEmpty(extraInfo.getChatSummaryId())) {
                    Boolean chatSummaryNavigationStatus = aiAgentBusinessService.getChatSummaryNavigationStatus(extraInfo.getChatSummaryId());
                    if (BooleanUtil.isTrue(chatSummaryNavigationStatus)) {
                        workOrderVO.setQuickDealNavigationBusinessId(extraInfo.getChatSummaryId());
                        workOrderVO.setQuickDealNavigationDisplayFlag(YesNoEnum.YES.getValue());
                    }
                }
                break;
            case WorkOrderBusinessTypeNumConstant.PHONE_CONSULT_WAIT_RECEIVE:
                workOrderVO.setQuickDealNavigationBusinessFollowRemark(StrUtil.EMPTY);
                break;
        }
    }

    private String buildQuickRemark(CureReserveInfoResponse response) {
        if (Objects.isNull(response) || Objects.isNull(response.getReserveId())) {
            return null;
        }
        BusinessEventRecordListRequest request = new BusinessEventRecordListRequest();
        request.setBusinessId(String.valueOf(response.getReserveId()));
        request.setEventCategory(EventCategoryEnum.CURE_RESERVE.getCategory());
        request.setEventType(EventTraceConstant.CURE_RESERVE_TRACE_TYPE_ACTION_RECORD);
        // 查询预约单修改埋点
        List<BusinessEventRecordResponse> businessEventRecordList = eventTraceFeignPlus.getBusinessEventRecordList(request);
        String descriptionByValue = AccountTypeEnum.getDescriptionByValue(response.getCreatedAccountType());
        BusinessEventRecordResponse eventRecordResponse = businessEventRecordList.stream().filter(i -> AccountTypeEnum.PATIENT.getValue().equals(i.getEventUserType())).findFirst().orElse(null);
        if (Objects.isNull(eventRecordResponse)) {
            return null;
        }
        CureReserveActionRecordInfo cureReserveActionRecordInfo = JSONObject.parseObject(eventRecordResponse.getEventContent(), CureReserveActionRecordInfo.class);
        CureReserveActionRecordInfo.CureReserveInfo afterModifyInfo = cureReserveActionRecordInfo.getCureReserveInfo();
        CureReserveActionRecordInfo.CureReserveInfo beforeModifyInfo = cureReserveActionRecordInfo.getBeforeUpdateCureReserveInfo();
        return String.format(OperatorContentConstant.QUICK_REMARK, descriptionByValue, getDateMsg(beforeModifyInfo), AccountTypeEnum.PATIENT.getDescription(), getDateMsg(afterModifyInfo));
    }

    private String getDateMsg(CureReserveActionRecordInfo.CureReserveInfo modifyInfo) {
        String dateMsg = "";
        Date reserveDate = modifyInfo.getReserveDate();
        String reserveDateStr = cn.hutool.core.date.DateUtil.formatDate(reserveDate);
        dateMsg += reserveDateStr;
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(reserveDate);
        int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);
        String weekDay = WEEK_DAYS[dayOfWeek];
        dateMsg += " " + weekDay;
        dateMsg += " " + (YesNoEnum.isYes(modifyInfo.getReserveDateDetail()) ? OperatorContentConstant.CONFIRM_FOLLOWUP_TIME_DATE_MORNING : OperatorContentConstant.CONFIRM_FOLLOWUP_TIME_DATE_AFTERNOON);
        dateMsg += " " + (YesNoEnum.isYes(modifyInfo.getRevisitType()) ? OperatorContentConstant.CONFIRM_FOLLOWUP_TIME_REVISIT_TYPE_ONLINE : OperatorContentConstant.CONFIRM_FOLLOWUP_TIME_REVISIT_TYPE_OFFLINE);
        return dateMsg;

    }

    /**
     * @Description 先确认是否需要标签，再实时查询标签，确定是否发送过，或下次发放时间
     * @Date 2024/12/25
     * @param ucPatientId
     * @param ucDoctorId
     * @param workOrderId
     * @return java.lang.String
    **/
    private String buildPrivateChatQuickRemark(Long ucPatientId, Long ucDoctorId, Long workOrderId) {
        //分为两种情况，1.未进入全病程周期（不存在预约单），需求关怀话术期间 2.发送过需求关怀话术

        String remark = null;
        List<Long> workOrderList = new ArrayList<>();
        //1.查询是否存在待确定待就诊预约单.
        CureReserveOrderNewRequest request = new CureReserveOrderNewRequest();
        request.setUcPatientId(ucPatientId);
        request.setUcDoctorId(ucDoctorId);
        request.setReserveStateList(Arrays.asList(CureReserveConstant.RESERVE_STATE_TO_CONSULT, CureReserveConstant.RESERVE_STATE_PATIENT));
        List<CureReserveWorkOrderDTO> cureReserveWorkOrderDTOS = cureFeignPlus.queryList(request);
        if (CollectionUtils.isNotEmpty(cureReserveWorkOrderDTOS)) {
            return null;
        }

        //2.实时查询场景标签命中
        List<RequireFollowRecord> sendRecordList = new ArrayList<>();
        RequireFollowRecord record = new RequireFollowRecord();
        record.setUcPatientId(ucPatientId);
        record.setUcDoctorId(ucDoctorId);
        sendRecordList.add(record);
        List<RequireFollowHitSceneDTO> requireFollowHitSceneDTOS = requireFollowWorkService.sceneRequireFollowForUcPatientIdAndUcDoctorId(sendRecordList);
        if (CollectionUtils.isEmpty(requireFollowHitSceneDTOS)) {
            return null;
        }
        //标签命中，并进行非空判定
        RequireFollowHitSceneDTO sceneDTO = requireFollowHitSceneDTOS.get(0);
        remark = RequireFollowHitSceneEnum.getDescriptionByValue(sceneDTO.getRecordHitScene());
        if (Objects.isNull(remark) || Objects.isNull(sceneDTO.getRecordHitSceneTime())) {
            return null;
        }
        //如果是补充诊疗记录，查询操作人
        if (Objects.equals(sceneDTO.getRecordHitScene(), RequireFollowHitSceneEnum.SUPPLEMENT_SET_CANCEL_CURE.getValue())) {
            PatientDiseaseDTO disease = emrRemotePlus.getPatientDiseaseById(sceneDTO.getPushHitBusinessId());
            if (Objects.isNull(disease) || Objects.isNull(disease.getCreateType())) {
                return null;
            }
            String descriptionByValue = AccountTypeEnum.getDescriptionByValue(disease.getCreateType());
            if (Objects.equals(disease.getCreateType(), AccountTypeEnum.DOCTOR_ASSISTANT.getValue())) {
                descriptionByValue = "健管";
            }
            remark = descriptionByValue + remark;
        }

        //3.发送过需求关怀话术的工单文案。查询是否有bd工单
        WorkOrderInfoResp workOrderInfoRespDtos = workOrderCenterFeignPlus.queryById(workOrderId);
        if (Objects.nonNull(workOrderInfoRespDtos) && Objects.nonNull(workOrderInfoRespDtos.getParentId()) && !Objects.equals(workOrderInfoRespDtos.getParentId(), 0L)) {
            workOrderList.add(workOrderInfoRespDtos.getParentId());
        }
        //查询是否有发送成功的需求关怀话术
        RequireFollowListDTO requireFollow = new RequireFollowListDTO();
        requireFollow.setUcPatientId(ucPatientId);
        requireFollow.setUcDoctorId(ucDoctorId);
        requireFollow.setRecordSendStatus(RequireFollowSendStatusEnum.IS_PUSHED.getValue());
        workOrderList.add(workOrderId);
        requireFollow.setPrivateChatWorkOrderIds(workOrderList);
        List<RequireFollowResponseListVO> requireFollowResponseListVOS = requireFollowWorkService.selectRequireFollowList(requireFollow);
        if (CollectionUtils.isNotEmpty(requireFollowResponseListVOS)) {
            log.info("有发送成功的需求关怀话术ucPatientId:{} ucDoctorId:{} workOrderId:{}", ucPatientId, ucDoctorId, workOrderId);
            return sendPrivateChatQuickRemark + "：" + remark;
        }

        // 4.没有发送过需求关怀话术文案或存在预生成的情况
        // 如果命中标签是当天，则加上默认生成日期；
        // 查询预生成是否存在，存在则判定发放日期是否大于当天，是发放；不存在，返回空
        // 4.1非当天查询是否存在待发放数据
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        RequireFollowListDTO preRequireFollow = new RequireFollowListDTO();
        preRequireFollow.setUcPatientId(ucPatientId);
        preRequireFollow.setUcDoctorId(ucDoctorId);
        preRequireFollow.setRecordSendStatus(RequireFollowSendStatusEnum.WAIT_PUSH.getValue());
        List<RequireFollowResponseListVO> preRequireFollowResponseListVOS = requireFollowWorkService.selectRequireFollowList(preRequireFollow);
        if (CollectionUtils.isNotEmpty(preRequireFollowResponseListVOS)){
            // 4.3存在则拿取发放时间，并判定是否大于当天
            RequireFollowResponseListVO requireFollowResponseListVO = preRequireFollowResponseListVOS.get(0);
            Date followRecordNextTime = requireFollowResponseListVO.getFollowRecordNextTime();
            LocalDate followRecordNextDateTime = followRecordNextTime.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            LocalDate currentDate = LocalDate.now();
            long daysBetween = ChronoUnit.DAYS.between(currentDate, followRecordNextDateTime);
            if (daysBetween > 0) {
                LocalDateTime localDateTime = LocalDateTime.now();
                LocalDate newDateTime = localDateTime.plusDays(daysBetween).toLocalDate();
                String formattedDate = newDateTime.format(formatter);
                log.info("存在待发放的需求跟踪话术ucPatientId:{} ucDoctorId:{} workOrderId:{}", ucPatientId, ucDoctorId, workOrderId);
                return String.format(requirePrivateChatQuickRemark, formattedDate) + ":" + remark;
            }
        }

        // 4.2判断是否是当天的
        Instant instant = sceneDTO.getRecordHitSceneTime().toInstant();
        LocalDateTime recordHitSceneLocalDateTime = instant.atZone(ZoneId.systemDefault()).toLocalDateTime();
        // 4.1命中标签是当天，则加上默认生成日期
        if (recordHitSceneLocalDateTime.toLocalDate().isEqual(LocalDateTime.now().toLocalDate())) {
            LocalDate localDate = recordHitSceneLocalDateTime.plusDays(preGeneratedRequireRecordDays).toLocalDate();
            String formattedDate = localDate.format(formatter);
            log.info("命中标签是当天，则加上默认生成日期ucPatientId:{} ucDoctorId:{} workOrderId:{}", ucPatientId, ucDoctorId, workOrderId);
            return String.format(requirePrivateChatQuickRemark, formattedDate) + ":" + remark;
        }
        return null;
    }

    private String buildRequirementTrackingQuickRemark(Long ucPatientId) {
        //如果患者绑定了医生不展示
        List<RequireFollowRecord> sendRecordList = new ArrayList<>();
        RequireFollowRecord record = new RequireFollowRecord();
        record.setUcPatientId(ucPatientId);
        record.setUcDoctorId(0L);
        sendRecordList.add(record);
        List<RequireFollowHitSceneDTO> requireFollowHitSceneDTOS = requireFollowWorkService.sceneRequireFollowForUcPatientIdAndUcDoctorId(sendRecordList);
        if (CollectionUtils.isEmpty(requireFollowHitSceneDTOS)) {
            return null;
        }
        //标签命中，并进行非空判定（判定时间非空，可能患者已经注销）
        RequireFollowHitSceneDTO sceneDTO = requireFollowHitSceneDTOS.get(0);
        if (!Objects.equals(sceneDTO.getRecordHitScene(), RequireFollowHitSceneEnum.PATIENT_UN_BINDING_DOCTOR.getValue())
                ||Objects.isNull(sceneDTO.getRecordHitSceneTime())) {
            return null;
        }

        RequireFollowListDTO requireFollowListDTO = new RequireFollowListDTO();
        requireFollowListDTO.setUcPatientId(ucPatientId);
        requireFollowListDTO.setRecordSendStatusList(Arrays.asList(RequireFollowSendStatusEnum.IS_PUSHED.getValue(), RequireFollowSendStatusEnum.WAIT_PUSH.getValue()));
        List<RequireFollowResponseListVO> lists = requireFollowWorkService.selectRequireFollowList(requireFollowListDTO);
        //如果为空说明是当天的预生成
        if (CollectionUtils.isEmpty(lists)) {
            Date recordHitSceneTime = sceneDTO.getRecordHitSceneTime();
            LocalDateTime localDateTime = recordHitSceneTime.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
            LocalDate newDateTime = localDateTime.plusDays(preGeneratedRequireRecordDays).toLocalDate();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            String formattedDate = newDateTime.format(formatter);
            return String.format(requirePrivateChatQuickRemark, formattedDate) + ":" + String.format(requireFollowDaSubmitTask, preGeneratedRequireRecordDays);
        }

        //如果未推送不为空说明是即将推送场景
        List<RequireFollowResponseListVO> waitPushList = lists.stream().filter(i -> Objects.equals(i.getRecordSendStatus(), RequireFollowSendStatusEnum.WAIT_PUSH.getValue())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(waitPushList)) {
            Date followRecordNextTime = waitPushList.get(0).getFollowRecordNextTime();
            LocalDate followRecordNextDateTime = followRecordNextTime.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            LocalDate currentDate = LocalDate.now();
            long daysBetween = ChronoUnit.DAYS.between(currentDate, followRecordNextDateTime);
            if (daysBetween > 0) {
                LocalDateTime localDateTime = LocalDateTime.now();
                LocalDate newDateTime = localDateTime.plusDays(daysBetween).toLocalDate();
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                String formattedDate = newDateTime.format(formatter);
                log.info("如果未推送不为空说明是即将推送场景ucPatientId:{} ", ucPatientId);
                return String.format(requirePrivateChatQuickRemark, formattedDate) + ":" + String.format(requireFollowDaSubmitTask, String.valueOf(daysBetween));
            } else {
                return null;
            }
        }

        //其余的都是推送后
        log.info("其余的都是推送后ucPatientId:{} ", ucPatientId);
        return sendPrivateChatQuickRemark + ":" + requireFollowRecordTask;
    }

    private void setOperationInfo(GroupWorkOrderVO workOrderVO, OperationRecord operationRecord) {
        if (operationRecord != null) {
            workOrderVO.setOperationTime(operationRecord.getCreatedAt());
            workOrderVO.setOperationName(operationRecord.getOperationName());
            workOrderVO.setOperationRole(operationRecord.getOperationRole());
            workOrderVO.setQuickDealNavigationDisplayFlag(YesNoEnum.NO.getValue());
        }
        if (YesNoEnum.isYes(workOrderVO.getQuickDealNavigationDisplayFlag()) && Objects.equals(workOrderVO.getStateTag(), StateTagEnum.AUTO_COMPLETE.getCode())) {
            workOrderVO.setQuickDealNavigationDisplayFlag(YesNoEnum.NO.getValue());
        }
    }


    @Override
    public List<LeTaoWorkOrderVO> buildLeTaoWorkOrderVOList(List<WorkOrderInfoRespDto> list) {
        List<LeTaoWorkOrderVO> voList = new ArrayList<>();
        Map<String, Integer> activityFlagMap = getActivityFlagMap(list);
        Map<String, String> belongName = getBelongName(list);
        list.forEach(s -> {
            LeTaoWorkOrderVO vo = buildLeTaoWorkOrderVO(s);
            String serialNumber = vo.getSerialNumber();
            if (StringUtils.isNotEmpty(serialNumber)) {
                Integer activityFlag = activityFlagMap.get(serialNumber);
                if (Objects.nonNull(activityFlag)) {
                    vo.setActivityFlag(activityFlag);
                }
            }
            HealthExtraInfo extraInfo = parseExtraInfoJson(s.getExtraInfo());
            String belongRealName = belongName.get(extraInfo.getErpSn());
            if (Objects.nonNull(belongRealName)) {
                vo.setBelongErpSn(extraInfo.getErpSn());
                vo.setAcceptorName(belongRealName);
            }
            if (Objects.equals(s.getBusinessType(), WorkOrderBusinessTypeEnum.ORDER_REGISTER.getCode())) {
                vo.setReserveSn(extraInfo.getOrderNumber());
            }
            if (Objects.equals(s.getBusinessType(), WorkOrderBusinessTypeEnum.FOLLOWING_PUSH.getCode()) ||
                    Objects.equals(s.getBusinessType(), WorkOrderBusinessTypeEnum.FOLLOWING_FOLLOW.getCode())
            ) {
                vo.setFollUpPlanId(extraInfo.getFollUpPlanId());
            }
            voList.add(vo);
        });
        return voList;
    }

    /**
     * 根据 taskId 查询结果
     *
     * @param taskId
     * @author liuqiuyi
     * @date 2024/6/14 12:22
     */
    @Override
    public Result<PageResult<LeTaoWorkOrderVO>> asynWorkOrderPageListByTaskId(String taskId) {
        PageResult<LeTaoWorkOrderVO> pageResult = new PageResult<>();
        // 判断 redis 中是否存在 key,不存在说明任务已经过期
        String leTaoWorkKey = RedisConstant.getLeTaoWorkKey(taskId);
        if (!redisTemplate.hasKey(leTaoWorkKey)) {
            log.warn("工单列表查询的异步task任务不存在,该任务可能已经超时,参数为:{}", taskId);
            pageResult.setTaskStatus(0);
            return Result.success(pageResult);
        }
        Integer status = (Integer) redisTemplate.opsForHash().get(leTaoWorkKey, "status");
        pageResult.setTaskStatus(status);
        if (status == 1) {
            //执行中
            log.warn("工单列表查询的异步task任务还在执行中,参数为:{}", taskId);
            return Result.success(pageResult);
        } else if (status == 2) {
            //执行完成
            Result<PageResult<LeTaoWorkOrderVO>> result = (Result<PageResult<LeTaoWorkOrderVO>>) redisTemplate.opsForHash().get(leTaoWorkKey, "result");
            log.info("工单列表查询的异步task任务执行完成,参数为:{},查询结果:{}", taskId, JSONObject.toJSONString(result));
            result.getData().setTaskStatus(status);
            return result;
        }
        return null;
    }

    @Override
    public CommonResponse<Boolean> haveWorkRecord(HaveWorkRecordRequest request) {
        if (request.getWorkOrderId() == null) {
            log.error("autoComplete haveWorkRecord 参数不能为空");
            return CommonResponse.fail("autoComplete haveWorkRecord 参数不能为空");
        }
        WorkOrderInfoResp workOrder = workOrderCenterFeignPlus.queryById(request.getWorkOrderId());
        log.info("autoComplete haveWorkRecord workOrder={}", workOrder);
        if (null == workOrder) {
            log.error("autoComplete haveWorkRecord 未查询到该工单, workOrderId={}", request.getWorkOrderId());
            return CommonResponse.fail("autoComplete haveWorkRecord 未查询到该工单, workOrderId=" + request.getWorkOrderId());
        }
        // 查询埋点信息
        BusinessEventRecordListRequest query = new BusinessEventRecordListRequest().setBusinessId(workOrder.getId().toString());
        List<BusinessEventRecordResponse> businessEventRecordList = eventTraceFeignPlus.getBusinessEventRecordList(query);
        //如果不存在处理时间，则必然无痕迹
        List<BusinessEventRecordResponse> handleList = businessEventRecordList.stream()
                .filter(item -> BuriedPointEventType.WORK_ORDER_HANDLE.getCode().equals(item.getEventType()))
                .collect(Collectors.toList());
        if (CollUtil.isEmpty(handleList)) {
            return CommonResponse.success(Boolean.FALSE);
        }

        //如果已经有痕迹记录，则直接返回
        List<BusinessEventRecordResponse> workTraceList = businessEventRecordList.stream()
                .filter(item -> EventCategoryEnum.SMS_MESSAGE.getCategory().equals(item.getEventCategory())
                        || EventCategoryEnum.PHONE.getCategory().equals(item.getEventCategory())
                        || EventCategoryEnum.MESSAGE.getCategory().equals(item.getEventCategory()))
                .collect(Collectors.toList());
        if (CollUtil.isNotEmpty(workTraceList)) {
            return CommonResponse.success(Boolean.TRUE);
        }
        WorkOrderInfoRespDto workOrderInfoRespDto = BeanUtil.copyProperties(workOrder, WorkOrderInfoRespDto.class);
        LocalDateTime recentCommunicateTime = this.getRecentCommunicateTime(workOrderInfoRespDto, Boolean.TRUE);
        LocalDateTime eventTime = handleList.stream().max(Comparator.comparing(BusinessEventRecordResponse::getEventTime)).get().getEventTime();
        if (recentCommunicateTime.isBefore(eventTime)) {
            return CommonResponse.success(Boolean.FALSE);
        }
        return CommonResponse.success(Boolean.TRUE);
    }

    @Override
    public void evaluationPush(EvaluationPushRequest request) {
        if (request.getWorkOrderId() == null) {
            log.error("autoComplete evaluationPush 参数不能为空");
            return;
        }
        WorkOrderInfoResp workOrder = workOrderCenterFeignPlus.queryById(request.getWorkOrderId());
        if (null == workOrder) {
            log.error("autoComplete evaluationPush 未查询到该工单, workOrderId={}", request.getWorkOrderId());
            return;
        }
        sendEvaluationPushMqMsg(workOrder.getId(), true);
    }

    /**
     * 业务——新增工单备注功能
     *
     * @param request
     * @return com.drstrong.health.common.model.Result<java.lang.Void>
     * @Date 2024/6/24
     **/
    @Override
    public Result<Void> workOrderRemark(WorkOrderRemarkRequest request) {
        log.info("业务——新增工单备注功能入参request：{}", request);
        if (Objects.isNull(request) || Objects.isNull(request.getWorkOrderId())) {
            return Result.failed("参数不合法");
        }
        Long ucUserId = UserUtil.getUserId();
        Result<DaDoctorAssistantVO> daDoctorAssistantVOResult = daDoctorAssistantFacade.selectByUcUserId(ucUserId);
        DaDoctorAssistantVO daDoctorAssistant = daDoctorAssistantVOResult.getData();
        Ensure.that(daDoctorAssistant).isNotNull().orThrowBusinessException(BizCodeEnum.DA_NOT_EXIST);

        //构造参数
        BizUpdateReq req = buildWorkOrderRemark(request,daDoctorAssistant);
        //调用中台接口
        workOrderCenterFeignPlus.workOrderBizUpdateEvent(req);
        return Result.success();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startAiFollowupReminderTomorrowEventJob(LocalDate nowDate, List<Long> ucDoctorIds) {
        try {
            LocalDate localDate = nowDate.plusDays(newFollowupReminderDay);
            // 根据日期查询待就诊复诊预约单
            List<CureReserveWorkOrderDTO> cureListResult = cureFeignPlus.getToConsultCureReservesByDate(localDate);
            if (CollectionUtils.isEmpty(cureListResult)) {
                log.info("Ai复诊提醒-根据日期查询待就诊复诊预约单为空");
                return;
            }
            //测试使用，如果有doctorIds，只限制这几个医生可以生成
            List<CureReserveWorkOrderDTO> filterList = buildFilterCureList(cureListResult, ucDoctorIds);
            log.info("Ai复诊提醒-构造复诊预约单数据：{}", filterList);

            // 数据整理
            Map<Long, List<CureReserveWorkOrderDTO>> ucDoctorIdMap = filterList.stream().collect(Collectors.groupingBy(CureReserveWorkOrderDTO::getUcDoctorId));
            log.info("Ai复诊提醒-数据整理，医生维度doctorIdMap：{}", ucDoctorIdMap);

            // 分批处理
            buildSendAdSubTaskWork(ucDoctorIdMap);
        } catch (Exception e) {
            log.error("Ai复诊提醒-定时任务执行失败:{}", nowDate);
            e.printStackTrace();
            systemAlarmProducer.sendSystemAlarm("Ai复诊提醒-定时任务执行失败" + nowDate, "", e.toString(), 1);
        }
    }

    private void buildSendAdSubTaskWork(Map<Long, List<CureReserveWorkOrderDTO>> ucDoctorIdMap) {
        if (Objects.isNull(ucDoctorIdMap)) {
            return;
        }

        // 分批处理
        List<Long> doctorIds = new ArrayList<>(ucDoctorIdMap.keySet());
        int totalSize = doctorIds.size();
        int partitionCount = (int) Math.ceil((double) totalSize / reminderLimitSize);
        for (int i = 0; i < partitionCount; i++) {
            int fromIndex = i * reminderLimitSize;
            int toIndex = Math.min(fromIndex + reminderLimitSize, totalSize);
            List<Long> subDoctorIds = doctorIds.subList(fromIndex, toIndex);
            List<CureReserveBdWorkOrderListDTO> partition = new ArrayList<>();
            for (Long ucDoctorId : subDoctorIds) {
                List<CureReserveWorkOrderDTO> subCureList = ucDoctorIdMap.get(ucDoctorId);
                List<CureReserveBdWorkOrderDTO> workOrderInfoRespDtos = BeanUtil.copyToList(subCureList, CureReserveBdWorkOrderDTO.class);
                CureReserveBdWorkOrderListDTO cureReserveBdWorkOrderListDTO = new CureReserveBdWorkOrderListDTO();
                cureReserveBdWorkOrderListDTO.setUcDoctorId(ucDoctorId);
                cureReserveBdWorkOrderListDTO.setCureReserves(workOrderInfoRespDtos);
                partition.add(cureReserveBdWorkOrderListDTO);
            }

            // 处理分组后的数据
            processPartitionFollowUpReminder(partition, i * reminderSendSeconds, i);
        }
    }

    private void processPartitionFollowUpReminder(List<CureReserveBdWorkOrderListDTO> partition, Integer delaySeconds, Integer sendPartitionNum) {
        // 处理拆分后的每一份数据
        log.info("Ai复诊提醒智能体创建处理一份拆分数据，共 {} 条", partition.size());
        FollowUpReminderBdWorkOrderMqMsg sendMqMsg = new FollowUpReminderBdWorkOrderMqMsg();
        sendMqMsg.setCreateFollowUpReminderList(partition);
        sendMqMsg.setSendPartitionNum(sendPartitionNum);
        // 在这里实现实际的处理逻辑，发送消息到队列
        mqMessageHandler.sendSelfDefineDelayMsg(reminderSendTopic, null, delaySeconds, sendMqMsg);
    }

    private List<CureReserveWorkOrderDTO> buildFilterCureList(List<CureReserveWorkOrderDTO> cureReserveList, List<Long> ucDoctorIds) {
        List<CureReserveWorkOrderDTO> filterList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(ucDoctorIds)) {
            Map<Long, List<CureReserveWorkOrderDTO>> cureMap = cureReserveList.stream().collect(Collectors.groupingBy(CureReserveWorkOrderDTO::getUcDoctorId));
            for (Long ucDoctorId : ucDoctorIds) {
                if (CollectionUtils.isNotEmpty(cureMap.get(ucDoctorId))) {
                    filterList.addAll(cureMap.get(ucDoctorId));
                }
            }
            log.info("复诊提醒-测试使用根据医生id筛选ucDoctorIds：{} filterList:{} cureListResult：{}", ucDoctorIds, filterList, cureReserveList);
        } else {
            filterList.addAll(cureReserveList);
        }
        return filterList;
    }

    @Override
    public void bdToDaWorkOrder(List<WorkOrderFromBdToDaRequest> requestList) {
        log.info("生成健管子待办入参：{}",JSON.toJSONString(requestList));
        //如果新的工单已存在则不生成
        List<Long> hasCheckDaList = requestList.stream().map(WorkOrderFromBdToDaRequest::getDaWorkOrderId).distinct().collect(Collectors.toList());
        List<AdSubTaskRecord> checkDaList = adSubTaskRecordService.list(Wrappers.<AdSubTaskRecord>lambdaQuery()
                .eq(AdSubTaskRecord::getParentTaskId, 0)
                .in(AdSubTaskRecord::getWorkOrderId, hasCheckDaList)
                .eq(AdSubTaskRecord::getDelFlag, 0)
        );
        if (CollectionUtils.isNotEmpty(checkDaList)) {
            Map<Long, List<AdSubTaskRecord>> checkAdTaskList = checkDaList.stream().collect(Collectors.groupingBy(AdSubTaskRecord::getWorkOrderId));
            // 使用迭代器的 remove 方法安全删除元素
            requestList.removeIf(daRequest -> CollectionUtils.isNotEmpty(checkAdTaskList.get(daRequest.getDaWorkOrderId())));
        }
        if (CollectionUtils.isEmpty(requestList)) {
            log.info("所有复诊提醒工单从bd变为da工单都存在：{}", requestList);
            return;
        }
        //获取预约单信息
        Map<Long, List<CureReserveWorkOrderDTO>> cureMap = queryCureServeInfo(requestList);
        for (WorkOrderFromBdToDaRequest request : requestList) {
            // 查询已有的，未完成的子任务列表
            List<AdSubTaskRecord> oldList = adSubTaskRecordService.list(Wrappers.<AdSubTaskRecord>lambdaQuery()
                    .eq(AdSubTaskRecord::getWorkOrderId, request.getBdWorkOrderId())
                    .eq(AdSubTaskRecord::getTaskStatus, 0)
                    .eq(AdSubTaskRecord::getDelFlag, 0)
            );
            if (CollectionUtils.isEmpty(oldList)) {
                continue;
            }
            log.info("复诊提醒-bd工单变为da工单request:{} oldList:{}", request, oldList);
            // 创建父代办
            String ucDoctorId = oldList.stream().filter(x -> Objects.equals(0L, x.getParentTaskId())).findFirst().map(AdSubTaskRecord::getBusinessId).orElse(null);
            if (StringUtils.isBlank(ucDoctorId)) {
                continue;
            }
            AdSubTaskRecord parentRecordFromDa = buildParentRecordFromDa(request.getDaWorkOrderId(), Long.valueOf(ucDoctorId), cureMap);
            adSubTaskRecordService.save(parentRecordFromDa);

            //构建并保存子代办
            adSubTaskRecordService.saveBatch(buildSonRecordFromDa(oldList, request.getDaWorkOrderId(), parentRecordFromDa.getId()));
        }
    }

    private Map<Long, List<CureReserveWorkOrderDTO>> queryCureServeInfo(List<WorkOrderFromBdToDaRequest> requestList) {
        log.info("获取预约单信息入参requestList：{}", JSON.toJSONString(requestList));
        Set<Long> bdOrderIdSet = requestList.stream().map(WorkOrderFromBdToDaRequest::getBdWorkOrderId).collect(Collectors.toSet());
        //获取预约单ID
        List<Long> bussinessId = queryBusinessId(bdOrderIdSet);
        //获取预约单
        return getDoctorCureMap(getCureReserveInfoResponses(bussinessId));
    }

    private Map<Long, List<CureReserveWorkOrderDTO>> getDoctorCureMap(List<CureReserveInfoResponse> cureReserveInfoResponses) {
        if (CollectionUtils.isEmpty(cureReserveInfoResponses)) {
            return null;
        }
        List<CureReserveWorkOrderDTO> cureReserveWorkOrderDTOList = cureReserveInfoResponses.stream().filter(cureReserveInfoResponse -> CureReserveConstant.RESERVE_STATE_TO_CONSULT.equals(cureReserveInfoResponse.getReserveState()))
                .map(cure -> {
                    CureReserveWorkOrderDTO cureReserveWorkOrderDTO = new CureReserveWorkOrderDTO();
                    BeanUtils.copyProperties(cure, cureReserveWorkOrderDTO);
                    cureReserveWorkOrderDTO.setCureReserveId(cure.getReserveId());
                    return cureReserveWorkOrderDTO;
                }).collect(Collectors.toList());
        log.info("获取预约单信息结果ID：{}", JSON.toJSONString(cureReserveWorkOrderDTOList.stream().map(CureReserveWorkOrderDTO::getCureReserveId).collect(Collectors.toList())));
        return cureReserveWorkOrderDTOList.stream().collect(Collectors.groupingBy(CureReserveWorkOrderDTO::getUcDoctorId));
    }

    private List<CureReserveInfoResponse> getCureReserveInfoResponses(List<Long> bussinessId) {
        if (CollectionUtils.isEmpty(bussinessId)) {
            return null;
        }
        CureReserveOrderNewRequest cureReserveOrderNewRequest = new CureReserveOrderNewRequest();
        cureReserveOrderNewRequest.setIdList(bussinessId);
        //获取预约单
        return cureFeignPlus.baseDetailList(cureReserveOrderNewRequest);
    }

    private List<Long> queryBusinessId(Set<Long> bdOrderIdSet) {
        if (CollectionUtils.isEmpty(bdOrderIdSet)) {
            return null;
        }
        List<AdSubTaskRecord> list = adSubTaskRecordService.list(Wrappers.<AdSubTaskRecord>lambdaQuery()
                .in(AdSubTaskRecord::getWorkOrderId, bdOrderIdSet)
                .eq(AdSubTaskRecord::getTaskStatus, 0)
                .eq(AdSubTaskRecord::getDelFlag, 0));
        //患者的预约单id
        List<Long> bussinessId = new ArrayList<>();
        list.stream().filter(record -> !Objects.equals(0L, record.getParentTaskId())).forEach(adSubTaskRecord -> {
            List<String> strBusinessId = Arrays.asList(adSubTaskRecord.getBusinessId().split(","));
            strBusinessId.forEach(id -> {
                bussinessId.add(Long.valueOf(id));
            });
        });
        return bussinessId;
    }

    private AdSubTaskRecord buildParentRecordFromDa(Long workId,Long ucDoctorId,Map<Long, List<CureReserveWorkOrderDTO>> cureMap){
        AdSubTaskRecord adSubTaskRecord = new AdSubTaskRecord();
        adSubTaskRecord.setWorkOrderId(workId);
        adSubTaskRecord.setBusinessId(ucDoctorId.toString());
        adSubTaskRecord.setBusinessType(AdSubTaskRecordBusinessTypeEnum.DA_CURE_RESERVE_ORDER.getDescription());
        adSubTaskRecord.setConditionStatus(AdSubTaskRecordConditionStatusEnum.ORIGINAL_STATE.getValue());
        if (Objects.nonNull(cureMap) && CollectionUtils.isNotEmpty(cureMap.get(Long.valueOf(ucDoctorId)))) {
            buildExtraPatent(cureMap.get(Long.valueOf(ucDoctorId)),adSubTaskRecord);
        }
        return adSubTaskRecord;
    }

    private List<AdSubTaskRecord> buildSonRecordFromDa(List<AdSubTaskRecord> oldList, Long workId, Long parentId) {
        List<AdSubTaskRecord> sonRecordList = new ArrayList<>();
        for (AdSubTaskRecord record : oldList) {
            //过滤父代办
            if (Objects.equals(record.getParentTaskId(),0L)){
                continue;
            }
            AdSubTaskRecord sonRecord = new AdSubTaskRecord();
            sonRecord.setWorkOrderId(workId);
            sonRecord.setParentTaskId(parentId);
            sonRecord.setBusinessId(record.getBusinessId());
            sonRecord.setConditionStatus(record.getConditionStatus());
            sonRecord.setBusinessType(AdSubTaskRecordBusinessTypeEnum.DA_CURE_RESERVE_ORDER.getDescription());
            sonRecord.setRemarks(record.getRemarks());
            sonRecordList.add(sonRecord);
        }

        return sonRecordList;
    }


    private Map<Long, String> buildWorkOrderMap(Map<Long, List<CureReserveWorkOrderDTO>> ucDoctorIdMap) {
        Map<Long, String> returnHashMap = new HashMap<>();
        //遍历医生维度，构造医生-工单map
        for (Map.Entry<Long, List<CureReserveWorkOrderDTO>> entry : ucDoctorIdMap.entrySet()) {
            try {
                WorkOrderEventRequest req = new WorkOrderEventRequest();
                req.setEventName(WorkOrderEventConst.NEW_FOLLOWUP_REMINDER_CREATE_EVENT);
                FollowUpRemindCreateNewMqMsg newFollowUpRemindCreateMqMsg = new FollowUpRemindCreateNewMqMsg();
                //一个医生只有一个工单，并且患者取任意医生
                CureReserveWorkOrderDTO cureReserve = entry.getValue().get(0);
                BeanUtils.copyProperties(cureReserve, newFollowUpRemindCreateMqMsg);
                Set<Long> cureReserveIdList = entry.getValue().stream().map(CureReserveWorkOrderDTO::getCureReserveId).collect(Collectors.toSet());
                newFollowUpRemindCreateMqMsg.setCureReserveIds(cureReserveIdList);
                Map<Long, List<CureReserveWorkOrderDTO>> numSizeMap = entry.getValue().stream().collect(Collectors.groupingBy(CureReserveWorkOrderDTO::getUcPatientId));
                newFollowUpRemindCreateMqMsg.setRemindNum(String.valueOf(numSizeMap.size()));
                req.setRequest(newFollowUpRemindCreateMqMsg);
                log.info("复诊提醒-参数初始化构造:{}", JSONObject.toJSONString(req));
                String workOrderId = workOrderEventService.sendEventHandle(req);
                if (StringUtils.isNotBlank(workOrderId)) {
                    //返回格式为{workOrderIds=[28109829]}
                    Pattern compile = Pattern.compile("\\d+");
                    Matcher matcher = compile.matcher(workOrderId);
                    String realWorkId = null;
                    while (matcher.find()) {
                        realWorkId = matcher.group();
                    }
                    if (StringUtils.isNotBlank(realWorkId)) {
                        returnHashMap.put(entry.getKey(), realWorkId);
                    }
                }
            } catch (Exception e) {
                log.error("复诊提醒-创建工单失败：{}", JSONObject.toJSONString(e));
                systemAlarmProducer.sendSystemAlarm("复诊提醒-定时任务执行失败" + ucDoctorIdMap.entrySet(), "", e.toString(), 1);
            }
        }
        log.info("复诊提醒-医生用户中心及工单map:{}", JSONObject.toJSONString(returnHashMap));
        return returnHashMap;
    }

    private Map<Long, List<CureReserveWorkOrderDTO>> buildUcDoctorMapFromMessage(FollowUpReminderBdWorkOrderMqMsg message) {
        Map<Long, List<CureReserveWorkOrderDTO>> ucDoctorIdMap = new HashMap<>();

        for (CureReserveBdWorkOrderListDTO item : message.getCreateFollowUpReminderList()) {
            Long doctorId = item.getUcDoctorId();
            List<CureReserveBdWorkOrderDTO> reserves = item.getCureReserves();

            if (doctorId != null && CollectionUtils.isNotEmpty(reserves)) {
                List<CureReserveWorkOrderDTO> workOrders = BeanUtil.copyToList(reserves, CureReserveWorkOrderDTO.class);
                ucDoctorIdMap.put(doctorId, workOrders);
            }
        }
        return ucDoctorIdMap;
    }

    private void buildUcDoctorWorkIdMap(Map<Long, String> ucDoctorWorkIdMap){
        //获取工单id，查询父子代办表是否存在（查父代办减少数据），存在则去除
        List<String> workOrderIds = new ArrayList<>(ucDoctorWorkIdMap.values());
        List<AdSubTaskRecord> adSubTaskRecords = adSubTaskRecordService.list(Wrappers.<AdSubTaskRecord>lambdaQuery()
                .eq(AdSubTaskRecord::getParentTaskId,0)
                .in(AdSubTaskRecord::getWorkOrderId, workOrderIds.stream().map(Long::valueOf).collect(Collectors.toList()))
                .eq(AdSubTaskRecord::getDelFlag, 0)
        );
        log.info("复诊提醒-工单幂等校验ucDoctorWorkIdMap：{} workOrderIds：{} adSubTaskRecords：{}",ucDoctorWorkIdMap,workOrderIds,adSubTaskRecords);
        if (CollectionUtils.isNotEmpty(adSubTaskRecords)){
            Map<Long, List<AdSubTaskRecord>> workOrderPatientMap = adSubTaskRecords.stream().collect(Collectors.groupingBy(AdSubTaskRecord::getWorkOrderId));
            // 使用迭代器的 remove 方法安全删除元素
            ucDoctorWorkIdMap.entrySet().removeIf(entry -> CollectionUtils.isNotEmpty(workOrderPatientMap.get(Long.valueOf(entry.getValue()))));
        }
        log.info("复诊提醒-工单幂等校验返回ucDoctorWorkIdMap：{} workOrderIds：{} adSubTaskRecords：{}",ucDoctorWorkIdMap,workOrderIds,adSubTaskRecords);
    }

    private List<AdSubTaskRecord> saveBuildAdSubTaskRecord(Map<Long, List<CureReserveWorkOrderDTO>> ucDoctorIdMap, Map<Long, String> ucDoctorWorkIdMap) {
        List<AdSubTaskRecord> subTaskRecordList = Lists.newArrayList();
        for (Map.Entry<Long, List<CureReserveWorkOrderDTO>> entry : ucDoctorIdMap.entrySet()) {
            if (StringUtils.isBlank(ucDoctorWorkIdMap.get(entry.getKey()))) {
                log.warn("复诊提醒-未获取到医生对应工单id:{} ucDoctorWorkIdMap:{}", entry.getKey(), JSONObject.toJSONString(ucDoctorWorkIdMap));
                continue;
            }
            String workId = ucDoctorWorkIdMap.get(entry.getKey());
            // 构造父代办参数，并保存
            AdSubTaskRecord adParent = buildParentRecord(entry.getValue(), workId);
            adSubTaskRecordService.save(adParent);

            // 构造子代办参数，并保存
            List<AdSubTaskRecord> adSubTaskRecordList = buildSonRecord(entry.getValue(), workId, adParent.getId());
            adSubTaskRecordService.saveBatch(adSubTaskRecordList);
            subTaskRecordList.addAll(adSubTaskRecordList);
        }
        return subTaskRecordList;
    }

    public void createBdTask(Map<Long, List<CureReserveWorkOrderDTO>> ucDoctorIdMap, Map<Long, String> ucDoctorWorkIdMap) {
        NewFollowUpReminderForBdDTO newFollowUpReminderForBdDTO = buildForBdDTO(ucDoctorWorkIdMap);
        log.info("复诊提醒-创建bd代办构造参数：{}", newFollowUpReminderForBdDTO);
        for (Map.Entry<Long, String> entry : ucDoctorWorkIdMap.entrySet()) {
            //校验参数
            if (Objects.isNull(newFollowUpReminderForBdDTO.getUcDoctorIdBdVoMap())
                    || Objects.isNull(newFollowUpReminderForBdDTO.getUcDoctorIdDoctorVoMap())) {
                continue;
            }

            Long ucDoctorId = entry.getKey();
            String workOrderId = entry.getValue();
            // 查询医生信息
            DoctorVO doctorVO = newFollowUpReminderForBdDTO.getUcDoctorIdDoctorVoMap().get(ucDoctorId);
            log.info("复诊提醒-创建bd代办查询医生是否存在ucDoctorId：{} doctorVO：{}", ucDoctorId, doctorVO);
            if (Objects.isNull(doctorVO)) {
                continue;
            }
            //获取bd
            BsUserInfoVO bsUserInfoVO = newFollowUpReminderForBdDTO.getUcDoctorIdBdVoMap().get(ucDoctorId);
            log.info("复诊提醒-创建bd代办查询bd是否存在ucDoctorId：{} bsUserInfoVO：{}", ucDoctorId, bsUserInfoVO);
            if (Objects.isNull(bsUserInfoVO)) {
                continue;
            }
            //查询代办是否存在
            log.info("复诊提醒-创建bd代办查询是否存在workOrderId：{} task：{}", workOrderId, newFollowUpReminderForBdDTO.getWorkIdTaskMap());
            if (Objects.nonNull(newFollowUpReminderForBdDTO.getWorkIdTaskMap())
                    && Objects.nonNull(newFollowUpReminderForBdDTO.getWorkIdTaskMap().get(workOrderId))) {
                continue;
            }

            //创建代办
            List<CureReserveWorkOrderDTO> cureData = ucDoctorIdMap.get(ucDoctorId);
            if (CollectionUtils.isNotEmpty(cureData)) {
                Map<Long, List<CureReserveWorkOrderDTO>> numSizeMap = cureData.stream().collect(Collectors.groupingBy(CureReserveWorkOrderDTO::getUcPatientId));
                TaskCreateEventRequest request = new TaskCreateEventRequest();
                request.setBelongUserId(leTaoOrgCenterFeignPlus.getLetaoUserIdByErpId(bsUserInfoVO.getErpId()));
                request.setBizId(workOrderId);
                request.setOperatorId(0L);
                request.setPriority(0);
                request.setTaskTypeCode(LetaoBusinessCodeEnum.HEALTH_FOLLOWUP_REMINDER.getValue());
                String title = (String.format(DoctorAssistantConstant.FOLLOW_UP_REMIND_NEW_TASK, null == doctorVO.getName() ? "" : doctorVO.getName(), String.valueOf(numSizeMap.size())));
                request.setTitle(title);
                request.setTimeoutText(title);
                request.setMsgText(title);
                request.setType(1);
                Map<String, String> urlParams = Maps.newHashMap();
                urlParams.put("workOrderId", workOrderId);
                request.setUrlParams(urlParams);
                log.info("复诊提醒-创建bd代办request:{}", request);
                letaoTaskRemotePlus.create(request);
            }
        }
    }

    private NewFollowUpReminderForBdDTO buildForBdDTO(Map<Long, String> ucDoctorWorkIdMap){
        NewFollowUpReminderForBdDTO newFollowUpReminderForBdDTO = new NewFollowUpReminderForBdDTO();
        List<Long> ucDoctorIdList = new ArrayList<>();
        List<String> workIdList = new ArrayList<>();
        for (Map.Entry<Long, String> entry : ucDoctorWorkIdMap.entrySet()) {
            Long ucDoctorId = entry.getKey();
            String workOrderId = entry.getValue();
            ucDoctorIdList.add(ucDoctorId);
            workIdList.add(workOrderId);
        }

        Map<Long, DoctorVO> ucDoctorIdDoctorVoMap = new HashMap<>();
        Map<Long, BsUserInfoVO> ucDoctorIdBdVoMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(ucDoctorIdList)) {
            Result<List<DoctorVO>> doctorList = doctorFacade.selectByUcUserIdsPost(ucDoctorIdList.stream().distinct().collect(Collectors.toList()));
            if (doctorList.isSuccess() && CollectionUtils.isNotEmpty(doctorList.getData())) {
                ucDoctorIdDoctorVoMap = doctorList.getData().stream().collect(Collectors.toMap(DoctorVO::getUcUserId, i -> i,(k1,k2)->k2));
                newFollowUpReminderForBdDTO.setUcDoctorIdDoctorVoMap(ucDoctorIdDoctorVoMap);
            }

            Result<List<BsUserInfoVO>> bdList = ucUserFacade.selectBDByDoctorIds(ucDoctorIdList.stream().distinct().collect(Collectors.toList()));
            if (bdList.isSuccess() && CollectionUtils.isNotEmpty(bdList.getData())) {
                ucDoctorIdBdVoMap = bdList.getData().stream().collect(Collectors.toMap(BsUserInfoVO::getUcDoctorId, i -> i,(k1,k2)->k2));
                newFollowUpReminderForBdDTO.setUcDoctorIdBdVoMap(ucDoctorIdBdVoMap);
            }
        }
        Map<String, SelectTaskResp> workIdTaskMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(workIdList)) {
            SelectTaskListReq selectTaskListReq = new SelectTaskListReq();
            selectTaskListReq.setBizIds(workIdList);
            List<SelectTaskResp> selectTaskResps = letaoTaskRemotePlus.queryTaskIdByTaskListReq(selectTaskListReq);
            if (CollectionUtils.isNotEmpty(selectTaskResps)) {
                workIdTaskMap = selectTaskResps.stream().collect(Collectors.toMap(SelectTaskResp::getBizId, i -> i,(k1,k2)->k2));
                newFollowUpReminderForBdDTO.setWorkIdTaskMap(workIdTaskMap);
            }
        }

        return newFollowUpReminderForBdDTO;
    }

    private AdSubTaskRecord buildParentRecord(List<CureReserveWorkOrderDTO> cureList, String workId) {
        AdSubTaskRecord adSubTaskRecord = new AdSubTaskRecord();
        adSubTaskRecord.setWorkOrderId(Long.valueOf(workId));
        adSubTaskRecord.setBusinessId(cureList.get(0).getUcDoctorId().toString());
        adSubTaskRecord.setBusinessType(AdSubTaskRecordBusinessTypeEnum.BD_CURE_RESERVE_ORDER.getDescription());
        adSubTaskRecord.setConditionStatus(AdSubTaskRecordConditionStatusEnum.ORIGINAL_STATE.getValue());
        buildExtraPatent(cureList, adSubTaskRecord);
        return adSubTaskRecord;
    }

    /**
     * 新增工单内患者汇总
     **/
    private void buildExtraPatent(List<CureReserveWorkOrderDTO> cureList, AdSubTaskRecord adSubTaskRecord) {
        log.info("新增工单内患者汇总开始入参cureList：{} adSubTaskRecord：{}",cureList,adSubTaskRecord);
        // 去重并收集唯一元素
        Map<Long, CureReserveWorkOrderDTO> uniqueCureMap = cureList.stream()
                .collect(Collectors.toMap(CureReserveWorkOrderDTO::getUcPatientId, cure -> cure, (c1, c2) -> c1));
        // 分类统计
        int morningClinic = 0;
        int morningOnline = 0;
        int afternoonClinic = 0;
        int afternoonOnline = 0;

        for (CureReserveWorkOrderDTO cure : uniqueCureMap.values()) {
            if (Objects.equals(cure.getReserveDateDetail(), DaWarningTipConstant.MORNING_FLAG)) { // 上午
                if (Objects.equals(cure.getRevisitType(), CureReserveConstant.REVISIT_TYPE_ONLINE)) {
                    morningOnline++;
                } else if (Objects.equals(cure.getRevisitType(), CureReserveConstant.REVISIT_TYPE_OFFLINE)) {
                    morningClinic++;
                }
            } else if (Objects.equals(cure.getReserveDateDetail(), DaWarningTipConstant.AFTERNOON_FLAG)) { // 下午
                if (Objects.equals(cure.getRevisitType(), CureReserveConstant.REVISIT_TYPE_ONLINE)) {
                    afternoonOnline++;
                } else if (Objects.equals(cure.getRevisitType(), CureReserveConstant.REVISIT_TYPE_OFFLINE)) {
                    afternoonClinic++;
                }
            }
        }

        String morningContent = null;
        String afternoonContent = null;
        if (morningClinic == 0 && morningOnline == 0) {
            morningContent = OperatorContentConstant.CONFIRM_FOLLOWUP_TIME_DATE_MORNING + "：" + "暂无";
        } else {
            morningContent = String.format(OperatorContentConstant.CONFIRM_FOLLOWUP_TIME_MORNING_COLLECT_CONTENT, morningClinic, morningOnline);
        }
        if (afternoonClinic == 0 && afternoonOnline == 0) {
            afternoonContent = OperatorContentConstant.CONFIRM_FOLLOWUP_TIME_DATE_AFTERNOON + "：" + "暂无";
        } else {
            afternoonContent = String.format(OperatorContentConstant.CONFIRM_FOLLOWUP_TIME_AFTERNOON_COLLECT_CONTENT, afternoonClinic, afternoonOnline);
        }

        AdSubTaskExtraContentDTO contentDTO = new AdSubTaskExtraContentDTO();
        contentDTO.setMorningContent(morningContent);
        contentDTO.setAfternoonContent(afternoonContent);
        log.info("新增工单内患者汇总数据存储：{}",contentDTO);
        adSubTaskRecord.setExtra(JSON.toJSONString(contentDTO));
    }
    public void callBuildExtraPatent(List<CureReserveWorkOrderDTO> cureList, AdSubTaskRecord adSubTaskRecord){
        buildExtraPatent(cureList,adSubTaskRecord);
    }

    private List<AdSubTaskRecord> buildSonRecord(List<CureReserveWorkOrderDTO> cureList, String workId, Long parentTaskId) {
        List<AdSubTaskRecord> returnList = new ArrayList<>();

        //cureList，ucPatientId，groupBy
        Map<Long, List<CureReserveWorkOrderDTO>> ucPatientCureGroupBy = cureList.stream().collect(Collectors.groupingBy(CureReserveWorkOrderDTO::getUcPatientId));
        for (Map.Entry<Long, List<CureReserveWorkOrderDTO>> entry : ucPatientCureGroupBy.entrySet()) {
            AdSubTaskRecord adSubTaskRecord = new AdSubTaskRecord();
            adSubTaskRecord.setWorkOrderId(Long.valueOf(workId));
            //1,2,3
            String cureIds = entry.getValue().stream().sorted(Comparator.comparing(CureReserveWorkOrderDTO::getCureReserveId)).map(CureReserveWorkOrderDTO::getCureReserveId).map(Object::toString).collect(Collectors.joining(","));
            adSubTaskRecord.setBusinessId(cureIds);
            adSubTaskRecord.setBusinessType(AdSubTaskRecordBusinessTypeEnum.BD_CURE_RESERVE_ORDER.getDescription());
            adSubTaskRecord.setConditionStatus(AdSubTaskRecordConditionStatusEnum.ORIGINAL_STATE.getValue());
            adSubTaskRecord.setParentTaskId(parentTaskId);
            //存放患者ucUserId
            String patientIds = entry.getValue().stream().map(CureReserveWorkOrderDTO::getUcPatientId).distinct().map(Object::toString).collect(Collectors.joining(","));
            adSubTaskRecord.setRemarks(patientIds);
            returnList.add(adSubTaskRecord);
        }
        return returnList;
    }

    @Override
    public Result<SuspendResponse> suspend(SuspendRequest request) {
        SuspendResponse response = new SuspendResponse();
        //构造参数
        String processDetail = request.getSuspendTag() == SuspendRequest.SUSPEND_TAG_OFF ? "健管主动取消挂起工单" :
                request.getSuspendTag() == SuspendRequest.SUSPEND_TAG_ON ? "健管主动挂起工单" : "系统自动挂起工单";
        Integer operateAction = request.getSuspendTag() == SuspendRequest.SUSPEND_TAG_OFF ? OperateActionEnum.CANCEL_MANUAL_SUSPEND.getCode() :
                request.getSuspendTag() == SuspendRequest.SUSPEND_TAG_ON ? OperateActionEnum.MANUAL_SUSPEND.getCode() : OperateActionEnum.AUTO_SUSPEND.getCode();
        request.setOperationDetail(processDetail);
        request.setOperateAction(operateAction);
        if (request.getSuspendTag() != SuspendRequest.SUSPEND_TAG_AUTO) {
            // 获取查询用户信息  当前只有健管
            String name = userFeignPlus.getUserNameByAccountTypeAndUcUserId(UserUtil.getRole(), UserUtil.getUserId());
            request.setOperationName("健管-" + name);
        }

        WorkOrderInfoQueryReq req = new WorkOrderInfoQueryReq();
        req.setType(WorkOrderType.DA_FOLLOW.getCode());
        req.setWorkOrderIdList(request.getWorkOrderIds());
        cn.strong.common.base.Result<List<WorkOrderInfoRespDto>> workOrderListResult = workOrderCenterFeignClient.queryWorkOrder(req);
        List<WorkOrderInfoRespDto> workOrderInfoRespDtos = workOrderListResult.getData();
        AssertUtils.notTrue(CollectionUtil.isEmpty(workOrderInfoRespDtos), "未查询到该工单");
        List<Long> selectWorkOrderIds = workOrderInfoRespDtos.stream().map(WorkOrderInfoRespDto::getId).collect(Collectors.toList());
        if (workOrderInfoRespDtos.size() != request.getWorkOrderIds().size()) {
            log.error("存在未查询到的工单, request param workOrderIds={}, select workOrderIds={}", request.getWorkOrderIds(), selectWorkOrderIds);
            throw new BusinessException("存在未查询到的工单");
        }
        Set<Integer> suspendTags = workOrderInfoRespDtos.stream().map(WorkOrderInfoRespDto::getSuspendTag).collect(Collectors.toSet());
        AssertUtils.notTrue(suspendTags.contains(SuspendRequest.SUSPEND_TAG_AUTO), "自动挂起工单不允许取消");

        // 取消挂起时
        if (request.getSuspendTag() == SuspendRequest.SUSPEND_TAG_OFF) {
            List<RollbackDoingWorkOrderMqMsg> rollbackMsgList = new ArrayList<>();
            for (WorkOrderInfoRespDto workOrderInfoRespDto : workOrderInfoRespDtos) {
                RollbackDoingWorkOrderMqMsg msg = new RollbackDoingWorkOrderMqMsg();
                msg.setWorkOrderId(workOrderInfoRespDto.getId());
                msg.setDealTime(DateUtil.localDateTimeFormatterToDate(workOrderInfoRespDto.getDealTime()));
                HealthExtraInfo extraInfoDTO = parseExtraInfoJson(workOrderInfoRespDto.getExtraInfo());
                msg.setDoctorAssistantErpId(extraInfoDTO.getErpSn());
                rollbackMsgList.add(msg);
            }
            request.setRollbackDoingWorkOrderMqMsgList(rollbackMsgList);
        }

        switch (request.getSuspendTag()) {
            case SuspendRequest.SUSPEND_TAG_ON:
                doSuspend(request, response);
                break;
            case SuspendRequest.SUSPEND_TAG_OFF:
                doCancelSuspend(request);
                break;
            case SuspendRequest.SUSPEND_TAG_AUTO:
                doAutoSuspend(request);
                break;
            default:
                throw new BusinessException("暂不支持该操作");
        }
        return Result.success(response);
    }

    @Override
    public ReturnT<String> startForceRollbackSuspendWorkOrder(String param) {

        // 获取需要回滚的工单IDs
        log.info("startForceRollbackSuspendWorkOrder 开始处理 param={}", param);
        // List<Long> workOrderIds = getWorkOrderIds(param);
        List<WorkOrderInfoRespDto> workOrderInfoRespDtos = getWorkOrderInfos(param);
        if (CollectionUtil.isEmpty(workOrderInfoRespDtos)) {
            log.info("startForceRollbackSuspendWorkOrder 查询获取需要回滚的工单IDs 为空, 不需要处理");
            return ReturnT.SUCCESS;
        }
        List<Long> workOrderIds = workOrderInfoRespDtos.stream().map(WorkOrderInfoRespDto::getId).collect(Collectors.toList());

        log.info("startForceRollbackSuspendWorkOrder 开始处理挂起工单回滚，workOrderIds.size={},workOrderIds={}", workOrderIds.size(), workOrderIds);
        this.rollbackWorkOrder(com.drstrong.health.common.constant.WorkOrderConstant.ALLOCATE_TAG_DEAL_COMMUNICATE,
                RollBackDetailTypeEnum.DOING_SUSPEND_ROLLBACK.getCode(), workOrderInfoRespDtos, true);

        return new ReturnT<>(workOrderIds.size() + workOrderIds.toString());
    }

    @Override
    public ReturnT<String> startForceAllDaToRest(String param) {
        log.info("startForceAllDaToRest 定时任务开始处理 坐班状态强制转为休息 param={}", param);
        Result<List<DaDoctorAssistantVO>> onDutyList = daDoctorAssistantFacade.selectByShiftStatus(ShiftStatusEnum.ON_DUTY.getValue());
        Result<List<DaDoctorAssistantVO>> onDutyRejectist = daDoctorAssistantFacade.selectByShiftStatus(ShiftStatusEnum.ON_DUTY_REJECT.getValue());
        List<DaDoctorAssistantVO> vos = new ArrayList<>();
        Set<String> toRestErpIds = new HashSet<>();
        if (onDutyList.isSuccess() && CollectionUtil.isNotEmpty(onDutyList.getData())) {
            Set<String> ondutyErpIds = onDutyList.getData().stream().map(DaDoctorAssistantVO::getErpId).collect(Collectors.toSet());
            toRestErpIds.addAll(ondutyErpIds);
            log.info("startForceAllDaToRest 添加坐班中的健管到待强制休息列表  准备强制变更状态为休息，onDutyErpIds={}", ondutyErpIds);
            vos.addAll(onDutyList.getData());
        }
        if (onDutyRejectist.isSuccess() && CollectionUtil.isNotEmpty(onDutyRejectist.getData())) {
            Set<String> ondutyRejectErpIds = onDutyRejectist.getData().stream().map(DaDoctorAssistantVO::getErpId).collect(Collectors.toSet());
            toRestErpIds.addAll(ondutyRejectErpIds);
            log.info("startForceAllDaToRest 添加坐班中(拒收)的健管到待强制休息列表  准备强制变更状态为休息，onDutyErpIds={}", ondutyRejectErpIds);
            vos.addAll(onDutyRejectist.getData());
        }
        if (CollectionUtil.isEmpty(vos)) {
            log.info("startForceAllDaToRest 全部健管都在休息中，不需要处理坐班状态强制休息");
            return ReturnT.SUCCESS;
        }

        log.info("startForceAllDaToRest 开始处理健管强制休息 处理列表 toRestErpIds={}", toRestErpIds);
        vos.forEach(vo -> daDoctorAssistantService.doSwitchShiftStatus(ShiftStatusEnum.REST.getValue(), vo, RollBackDetailTypeEnum.DEAL_FORCE_REST.getCode(), ShiftStatusSwitchReasonConstant.AUTO_REST_AT_MIDNIGHT, SwitchShiftTypeEnum.AUTO_SWITCH_WORK_SHIFT.getValue()));
        return ReturnT.SUCCESS;
    }

    private List<WorkOrderInfoRespDto> getWorkOrderInfos(String param) {
        List<Long> workOrderIds = new ArrayList<>();
        if (StrUtil.isNotEmpty(param)) {
            // 参数不为空时 按传入的参数处理
            String[] split = param.split(",");
            for (String s : split) {
                Long workOrderId = Long.valueOf(s);
                workOrderIds.add(workOrderId);
            }
            WorkOrderInfoQueryReq req = new WorkOrderInfoQueryReq();
            req.setWorkOrderIdList(workOrderIds);
            List<WorkOrderInfoRespDto> workOrderInfoRespDtos = workOrderCenterFeignPlus.queryWorkOrder(req);
            return workOrderInfoRespDtos;
        }

        WorkOrderInfoQueryReq req = new WorkOrderInfoQueryReq();
        req.setState(WorkOrderStateTypeEnum.DOING.getCode());
        req.setType(WorkOrderType.DA_FOLLOW.getCode());
        Set<Integer> suspendTags = new HashSet<>();
        suspendTags.add(SuspendRequest.SUSPEND_TAG_ON);
        suspendTags.add(SuspendRequest.SUSPEND_TAG_AUTO);
        req.setSuspendTags(suspendTags);
        return workOrderCenterFeignPlus.queryWorkOrder(req);
    }

    @Override
    public ReturnT<String> startForceRollbackSuspendWorkOrderCheck(String param) {
        // 获取需要回滚的工单IDs
        log.info("startForceRollbackSuspendWorkOrderCheck 开始处理 param={}", param);
        List<WorkOrderInfoRespDto> workOrderInfoRespDtos = getWorkOrderInfos(param);
        // List<Long> workOrderIds = getWorkOrderIds(param);
        List<Long> workOrderIds = workOrderInfoRespDtos.stream().map(WorkOrderInfoRespDto::getId).collect(Collectors.toList());
        log.info("startForceRollbackSuspendWorkOrderCheck  workOrderIds.size={},workOrderIds={}", workOrderIds.size(), workOrderIds);
        return new ReturnT<>(workOrderIds.size() + workOrderIds.toString());
    }

    private List<Long> getWorkOrderIds(String param) {
        List<Long> workOrderIds = new ArrayList<>();
        if (StrUtil.isNotEmpty(param)) {
            // 参数不为空时 按传入的参数处理
            String[] split = param.split(",");
            for (String s : split) {
                Long workOrderId = Long.valueOf(s);
                workOrderIds.add(workOrderId);
            }
            return workOrderIds;
        }

        // 参数为空时，查询到对应的挂起工单ID  然后处理
        QueryWorkOrderListReq req = new QueryWorkOrderListReq();
        req.setState(WorkOrderStateTypeEnum.DOING.getCode());
        req.setTenantId(TenantIdEnum.STRONG_HEALTH.getCode());
        req.setType(WorkOrderType.DA_FOLLOW.getCode());
        Set<Integer> suspendTags = new HashSet<>();
        suspendTags.add(SuspendRequest.SUSPEND_TAG_ON);
        suspendTags.add(SuspendRequest.SUSPEND_TAG_AUTO);
        req.setSuspendTags(suspendTags);
        workOrderIds = workOrderCenterFeignPlus.queryPostGreIdList(req);

        return workOrderIds;
    }

    private void doAutoSuspend(SuspendRequest request) {
        suspendWorkOrder(request);
    }

    private void doCancelSuspend(SuspendRequest request) {
        suspendWorkOrder(request);
    }

    private void suspendWorkOrder(SuspendRequest request) {
        BatchBizSuspendReq req = new BatchBizSuspendReq();
        req.setEventName(WorkOrderEventConst.BATCH_BIZ_SUSPEND_EVENT);
        req.setRequestId(IdWorker.getId());
        req.setProcessTitle(request.getOperationDetail());
        req.setSuspendTag(request.getSuspendTag());

        WorkOrderContent workOrderContent = new WorkOrderContent();
        workOrderContent.setOperateTime(new Date());
        workOrderContent.setOperateAccount(request.getOperationName());
        workOrderContent.setOperateAction(request.getOperateAction());
        workOrderContent.setProcessorName("--");
        workOrderContent.setDetail(request.getOperationDetail());
        req.setContent(workOrderContent);

        List<BizSuspendReq> suspendReqList = new ArrayList<>();
        for (Long workOrderId : request.getWorkOrderIds()) {
            BizSuspendReq suspendReq = new BizSuspendReq();
            suspendReq.setWorkOrderId(workOrderId);
            suspendReqList.add(suspendReq);
        }
        req.setSuspendReqList(suspendReqList);

        // 如果是取消挂起，则需要发送MQ处理3小时未处理回滚逻辑
        if (CollectionUtil.isNotEmpty(request.getRollbackDoingWorkOrderMqMsgList())) {
            request.getRollbackDoingWorkOrderMqMsgList()
                    .forEach(rollbackMsg -> mqMessageHandler.sendMsg(rollbackDoingWorkorderTopic, null, rollbackMsg));
        }

        //调用中台接口
        workOrderCenterFeignPlus.batchWorkOrderBizSuspendEvent(req);
    }

    private void doSuspend(SuspendRequest request, SuspendResponse response) {
        // 查询限制 workOrderSuspendNumberLimit

        DaDoctorAssistantVO daDoctorAssistant = daDoctorAssistantFacade.selectByUcUserId(UserUtil.getUserId()).getData();
        Ensure.that(daDoctorAssistant).isNotNull().orThrowBusinessException(BizCodeEnum.DA_NOT_EXIST);
        Long letaoUserId = leTaoOrgCenterFeignPlus.getLetaoUserIdByErpId(daDoctorAssistant.getErpId());
        Ensure.that(letaoUserId).isNotNull().orThrowBusinessException(BizCodeEnum.DA_NOT_EXIST);

        QueryWorkOrderListReq req = new QueryWorkOrderListReq();
        req.setState(WorkOrderStateTypeEnum.DOING.getCode());
        req.setTenantId(TenantIdEnum.STRONG_HEALTH.getCode());
        req.setType(WorkOrderType.DA_FOLLOW.getCode());
        req.setBelongUserId(letaoUserId);
        req.setSuspendTag(SuspendRequest.SUSPEND_TAG_ON);
        Long number = workOrderCenterFeignPlus.queryWorkOrderCount(req);
        log.info("查询挂起工单数量为：查询条件为：{}", number, req);
        if (number == null) {
            throw new BusinessException("查询挂起工单数量失败");
        }
        if (number + request.getWorkOrderIds().size() > workOrderSuspendNumberLimit) {
            response.setResult(false);
            response.setTitle(SuspendResponse.DEFAULT_TITLE);
            response.setMessage(String.format(SuspendResponse.DEFAULT_MESSAGE, workOrderSuspendNumberLimit));
            return;
        }

        // 调中台挂起
        suspendWorkOrder(request);
    }

    @Override
    public List<WorkOrderBusinessTypeDictVO> workOrderBusinessTypeDictList() {
        return Arrays.stream(WorkOrderBusinessTypeEnum.values())
                .filter(value -> value != WorkOrderBusinessTypeEnum.OPEN_RESERVATION && value != WorkOrderBusinessTypeEnum.TOMORROW_CLINIC && value != WorkOrderBusinessTypeEnum.EFFECTIVENESS && value != WorkOrderBusinessTypeEnum.CUSTOM)
                .map(typeEnum -> new WorkOrderBusinessTypeDictVO(typeEnum.getCode(), typeEnum.getName()))
                .sorted(Comparator.comparingInt(type -> WORKORDER_SELECT_SORT.indexOf(type.getEventType())))
                .collect(Collectors.toList());
    }

    @Override
    public List<WorkOrderFollowupProcessTitleVO> getIfFinishBdSubTask(List<Long> workOrderIds) {
        Ensure.that(workOrderIds).isNotEmpty().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        //根据工单查询代办
        List<AdSubTaskRecord> adSubTaskRecords = adSubTaskRecordService.list(Wrappers.<AdSubTaskRecord>lambdaQuery()
                .in(AdSubTaskRecord::getWorkOrderId, workOrderIds)
                .eq(AdSubTaskRecord::getDelFlag, 0)
        );

        if (CollectionUtils.isEmpty(adSubTaskRecords)) {
            return new ArrayList<>();
        }
        //删选
        Map<Long, List<AdSubTaskRecord>> workOrderAdSubMap = adSubTaskRecords.stream().collect(Collectors.groupingBy(AdSubTaskRecord::getWorkOrderId));
        List<Long> workIds = adSubTaskRecords.stream().map(AdSubTaskRecord::getWorkOrderId).distinct().collect(Collectors.toList());
        List<WorkOrderFollowupProcessTitleVO> returnWorkAds = new ArrayList<>();
        for (Long workOrderId : workIds) {
            if (CollectionUtils.isEmpty(workOrderAdSubMap.get(workOrderId))){
                continue;
            }
            List<AdSubTaskRecord> adSubTaskRecordList = workOrderAdSubMap.get(workOrderId);
            List<AdSubTaskRecord> finishAdSubTaskList = adSubTaskRecordList.stream().filter(i -> Objects.equals(i.getTaskStatus(), SubTaskStatusEnum.FINISHED_STR.getCode()) || Objects.equals(i.getTaskStatus(), SubTaskStatusEnum.NO_EFFECT_STR.getCode())).collect(Collectors.toList());
            if (Objects.equals(adSubTaskRecordList.size(),finishAdSubTaskList.size())){
                continue;
            }
            WorkOrderFollowupProcessTitleVO workOrderFollowupProcessTitleVO = new WorkOrderFollowupProcessTitleVO();
            workOrderFollowupProcessTitleVO.setProcessTitle(finishAdSubTaskList.size()==0?allFinishTask:someFinishTask);
            workOrderFollowupProcessTitleVO.setWorkOrderId(workOrderId);
            returnWorkAds.add(workOrderFollowupProcessTitleVO);
        }
        log.info("复诊提醒工单查询是否完成或部分完成出参：{}",returnWorkAds);
        return returnWorkAds;
    }

    @Override
    public Result<Set<String>> queryDaHandleGroupIds() {
        DaDoctorAssistantVO daDoctorAssistant = daDoctorAssistantFeignPlus.selectByUcUserId(UserUtil.getUserId());
        Ensure.that(daDoctorAssistant.getErpId()).isNotNull().orThrowBusinessException(BizCodeEnum.DA_NOT_EXIST);
        WorkOrderInfoQueryReq req = new WorkOrderInfoQueryReq();
        req.setBelongUserErpSn(daDoctorAssistant.getErpId());
        req.setState(WorkOrderStateTypeEnum.DOING.getCode());
        req.setType(WorkOrderType.DA_FOLLOW.getCode());
        req.setOrderByModifiedOn(YesNoEnum.NO.getValue());
        List<WorkOrderInfoRespDto> workOrderInfoRespDtos = workOrderCenterFeignPlus.queryWorkOrder(req);

        Set<BatchQueryGroupDTO> batchGroupIdsSet = new HashSet<>();
        for (WorkOrderInfoRespDto s : workOrderInfoRespDtos) {
            // 如果是新复诊提醒，查询出关联信息，填充
            if (Objects.equals(s.getBusinessType(), WorkOrderBusinessType.FOLLOWUP_REMINDER.getCode())) {
                buildFollowUpReminderGroupParams(s, batchGroupIdsSet);
                continue;
            }
            HealthExtraInfo extraInfoDTO = parseExtraInfoJson(s.getExtraInfo());
            if (null != extraInfoDTO.getUcPatientId()) {
                if (Objects.equals(WorkOrderBusinessType.GUIDE_CONSULT.getCode(), s.getBusinessType())
                        || Objects.equals(s.getBusinessType(), WorkOrderBusinessType.REQUIREMENT_TRACKING.getCode())) {
                    addBatchGroupParam(batchGroupIdsSet, extraInfoDTO.getUcDoctorId(), extraInfoDTO.getUcPatientId(), ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue());
                    MedicalGuideRecordEntity medicalGuideRecordEntity = medicalGuideRecordService.getByUcPatientId(extraInfoDTO.getUcPatientId());
                    if (Objects.nonNull(medicalGuideRecordEntity) && Objects.nonNull(medicalGuideRecordEntity.getUcDoctorId())) {
                        addBatchGroupParam(batchGroupIdsSet, medicalGuideRecordEntity.getUcDoctorId(), extraInfoDTO.getUcPatientId(), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
                        addBatchGroupParam(batchGroupIdsSet, medicalGuideRecordEntity.getUcDoctorId(), extraInfoDTO.getUcPatientId(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
                        addBatchGroupParam(batchGroupIdsSet, medicalGuideRecordEntity.getUcDoctorId(), extraInfoDTO.getUcPatientId(), ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue());
                    }
                } else {
                    addBatchGroupParam(batchGroupIdsSet, extraInfoDTO.getUcDoctorId(), extraInfoDTO.getUcPatientId(), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
                    addBatchGroupParam(batchGroupIdsSet, extraInfoDTO.getUcDoctorId(), extraInfoDTO.getUcPatientId(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
                    addBatchGroupParam(batchGroupIdsSet, extraInfoDTO.getUcDoctorId(), extraInfoDTO.getUcPatientId(), ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue());
                }
            } else if (ObjectUtil.isNull(extraInfoDTO.getUcPatientId()) && (ObjectUtil.equals(s.getBusinessType(), WorkOrderBusinessType.DOCTOR_PRIVATE_CHAT.getCode()) || ObjectUtil.equals(s.getBusinessType(), WorkOrderBusinessType.BD_ASSISTANT.getCode()))) {
                addBatchGroupParam(batchGroupIdsSet, extraInfoDTO.getUcDoctorId(), extraInfoDTO.getUcPatientId(), ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue());
            }
        }

        List<WorkOrderGroupInfoDTO> groupInfoData = imFeignPro.batchQueryWorkOrderGroupInfos(new ArrayList<>(batchGroupIdsSet));
        Set<String> groupIdSet = new HashSet<>();
        if (CollectionUtil.isNotEmpty(groupInfoData)) {
            for (WorkOrderGroupInfoDTO workOrderGroupInfoDTO: groupInfoData) {
                groupIdSet.add(workOrderGroupInfoDTO.getGroupId());
                groupIdSet.add(workOrderGroupInfoDTO.getAssistantPatientGroupId());
                groupIdSet.add(workOrderGroupInfoDTO.getDoctorDaGroupId());
                groupIdSet.add(workOrderGroupInfoDTO.getGuideConsultGroupId());
            }
        }
        groupIdSet.remove(WorkOrderConstant.DEFAULT_GROUP_ID);
        groupIdSet.remove(null);
        if (CollectionUtil.isNotEmpty(groupIdSet)) {
            // 调IM服务查询该健管是否都在群里面 过滤掉不在群里面的数据
            FilterGroupMembersDTO dto = new FilterGroupMembersDTO();
            dto.setGroupIds(groupIdSet).setUcUserId(daDoctorAssistant.getUcUserId()).setIdentityType(UserTypeEnum.DOCTOR_ASSISTANT.getValue());
            FilterMemberInGroupsVO vo = imRemotePlus.filterMemberInGroups(dto);
            log.info("调用IM服务查询过滤群组，groupIdSet={}, vo={}", groupIdSet, vo);
            return Result.success(vo.getInGroupIds());
        }
        return Result.success(groupIdSet);
    }

    private void buildFollowUpReminderGroupParams(WorkOrderInfoRespDto s, Set<BatchQueryGroupDTO> batchGroupIdsSet) {
        // 查询子代办(所有包括完成的)
        List<AdSubTaskRecord> list = adSubTaskRecordService.list(Wrappers.<AdSubTaskRecord>lambdaQuery()
                .eq(AdSubTaskRecord::getWorkOrderId, s.getId())
                .eq(AdSubTaskRecord::getDelFlag, 0)
                .ne(AdSubTaskRecord::getParentTaskId, 0)
        );
        if (CollectionUtils.isNotEmpty(list)) {
            //父待办  医生私聊群即可
            HealthExtraInfo extraInfoDTO = parseExtraInfoJson(s.getExtraInfo());
            addBatchGroupParam(batchGroupIdsSet, extraInfoDTO.getUcDoctorId(), null, ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue());

            //筛选未完成的子代办
            List<AdSubTaskRecord> showTaskRecordList = list.stream().filter(i -> !Objects.equals(i.getTaskStatus(), SubTaskStatusEnum.FINISHED_STR.getCode()) && !Objects.equals(i.getTaskStatus(), SubTaskStatusEnum.NO_EFFECT_STR.getCode())).collect(Collectors.toList());
            log.info("处理中列表构造复诊提醒筛选未完成子代办：{}", showTaskRecordList);
            //查询cure获取预约单
            List<Long> cureIds = new ArrayList<>();
            for (AdSubTaskRecord record : list) {
                if (StringUtils.isNotBlank(record.getBusinessId())) {
                    List<String> cureIdList = Arrays.asList(record.getBusinessId().split(","));
                    cureIds.add(Long.valueOf(cureIdList.get(0)));
                }
            }
            CureReserveOrderNewRequest cureReserveOrderNewRequest = new CureReserveOrderNewRequest().setIdList(cureIds.stream().distinct().collect(Collectors.toList()));
            List<CureReserveInfoResponse> cureList = cureFeignPlus.baseDetailList(cureReserveOrderNewRequest);
            log.info("处理中列表构造复诊提醒父子代办组获取预约单信息:{}", cureList);
            if (CollectionUtils.isNotEmpty(cureList)) {addBatchGroupParam(batchGroupIdsSet, extraInfoDTO.getUcDoctorId(), null, ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue());
                Map<Long, CureReserveInfoResponse> cureMap = cureList.stream().collect(Collectors.toMap(CureReserveInfoResponse::getReserveId, v -> v));
                for (AdSubTaskRecord data : showTaskRecordList) {
                    if (StringUtils.isNotBlank(data.getBusinessId()) && Objects.nonNull(cureMap.get(Long.valueOf(Arrays.asList(data.getBusinessId().split(",")).get(0))))) {
                        //子待办  需要医生私聊群、三方群、患者私聊群、
                        CureReserveInfoResponse cureResponse = cureMap.get(Long.valueOf(Arrays.asList(data.getBusinessId().split(",")).get(0)));
                        addBatchGroupParam(batchGroupIdsSet, cureResponse.getUcDoctorId(), cureResponse.getUcPatientId(), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
                        addBatchGroupParam(batchGroupIdsSet, cureResponse.getUcDoctorId(), cureResponse.getUcPatientId(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
                        addBatchGroupParam(batchGroupIdsSet, cureResponse.getUcDoctorId(), cureResponse.getUcPatientId(), ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue());
                    }
                }
            }
        }
    }

    public void addBatchGroupParam(Set<BatchQueryGroupDTO> batchGroupIdsSet, Long ucDoctorId, Long ucPatientId, Integer groupType) {
        BatchQueryGroupDTO sonBatchGroupIdsDTO = new BatchQueryGroupDTO();
        sonBatchGroupIdsDTO.setUcDoctorId(ucDoctorId);
        sonBatchGroupIdsDTO.setUcPatientId(ucPatientId);
        sonBatchGroupIdsDTO.setGroupType(groupType);
        batchGroupIdsSet.add(sonBatchGroupIdsDTO);
    }

    @Override
    public void sendRenewalApplicationCreateEventMsg(String workOrderId, Integer backlogType, List<String> skuNames) {
        if (StrUtil.EMPTY.equals(workOrderId)) {
            log.info("未创建BD续方工单，不再进行后续流程");
            return;
        }

        String workOrderIdStr = null;
        if (StringUtils.isNotBlank(workOrderId)) {
            Pattern pattern = Pattern.compile("workOrderIds=\\[(\\d+)\\]");
            Matcher matcher = pattern.matcher(workOrderId);
            if (matcher.find()) {
                workOrderIdStr = matcher.group(1);
            }
        }

        if (StrUtil.isEmpty(workOrderIdStr)) {
            log.info("创建工单后中台未返回工单id：{}", workOrderId);
            return;
        }

        RenewalApplicationCreateEventMsg msg = new RenewalApplicationCreateEventMsg();
        msg.setBdWorkOrderId(workOrderIdStr);
        if (Objects.nonNull(backlogType) && backlogType == 1) {
            msg.setBacklogType(1);
            msg.setSkuNames(skuNames);
        }
        mqMessageHandler.sendSelfDefineDelayMsg(sendTopic, renewalApplicationCreateEventTag, renewalApplicationCreateDelaySeconds, msg);
    }

    @Override
    public void renewalApplicationCreateEvent(RenewalApplicationCreateEventMsg message) {
        if (StrUtil.EMPTY.equals(message.getBdWorkOrderId())) {
            log.info("未创建BD续方工单，不再进行后续流程");
            return;
        }

        WorkOrderInfoRespDto workOrder = workOrderCenterFeignPlus.queryWorkOrderById(Long.parseLong(message.getBdWorkOrderId()));
        if (!Objects.equals(workOrder.getState(), WorkOrderStateTypeEnum.PENDING.getCode())) {
            log.info("BD续方工单非待处理状态，不再进行后续流程");
            return;
        }

        HealthExtraInfo info = JSON.parseObject(workOrder.getExtraInfo(), HealthExtraInfo.class);
        ImChatRecordRequest imChatRecordRequest = new ImChatRecordRequest();
        PatientGroupChatIdDTO patientGroupChatIdDTO = imRemotePlus.getPatientGroupChatId(info.getUcPatientId(), info.getUcDoctorId());
        PatientGroupChatIdDTO doctorPrivateGroupDTO = imRemotePlus.getPatientGroupChatIdByGroupType(info.getUcPatientId(), info.getUcDoctorId(), ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue());
        imChatRecordRequest.setGroupIds(Lists.newArrayList(patientGroupChatIdDTO.getGroupId(), patientGroupChatIdDTO.getPrivateGroupId(), doctorPrivateGroupDTO.getDoctorGroupId()));
        imChatRecordRequest.setStartTime(DateUtil.localDateTimeConvertToTimestamp(workOrder.getCreatedOn()));
        imChatRecordRequest.setEndTime(System.currentTimeMillis());
        imChatRecordRequest.setUserType(AccountTypeEnum.ASSISTANT.getValue());
        imChatRecordRequest.setUcUserId(info.getUcBDId());
        imChatRecordRequest.setMsgTypeList(msgTypeList);
        List<ChatRecordDTO> chatRecordList = imFeignPro.whetherUsersChatInGroupsInfosV2(imChatRecordRequest);
        if (CollUtil.isNotEmpty(chatRecordList)) {
            log.info("BD续方工单发送过消息，不再进行后续流程");
            return;
        }

        if (checkTcccRecord(workOrder, info)) {
            return;
        }

        message.setUcDoctorId(info.getUcDoctorId());
        message.setUcPatientId(info.getUcPatientId());
        message.setDoctorId(info.getDoctorId());
        message.setPatientId(info.getPatientId());
        message.setMedicationRequireId(info.getMedicationRequireId());
        WorkOrderEventRequest<RenewalApplicationCreateEventMsg> request = new WorkOrderEventRequest<RenewalApplicationCreateEventMsg>();
        request.setEventName(WorkOrderEventConstant.REQUIRE_MEDICATION_ASSISTANT_CREATE_EVENT);
        request.setRequest(message);
        workOrderEventService.sendEventHandle(request);
    }

//    @Override
//    public Result<List<WorkOrderTypeVO>> workOrderTypeAll() {
//        WorkOrderBusinessTypeEnum[] businessTypeEnums = WorkOrderBusinessTypeEnum.values();
//        List<WorkOrderTypeVO> vos = new ArrayList<>();
//        for (WorkOrderBusinessTypeEnum businessType : businessTypeEnums) {
//            WorkOrderTypeVO vo = new WorkOrderTypeVO();
//            vo.setWorkOrderType(businessType.getCode());
//            vo.setWorkOrderTypeName(businessType.getName());
//        }
//        return Result.success(vos);
//    }

    private boolean checkTcccRecord(WorkOrderInfoRespDto workOrder, HealthExtraInfo info) {
        TcccTimeRequest tcccTimePatientRequest = TcccTimeRequest.builder()
                .ucUserFirst(info.getUcBDId())
                .ucUserSecond(info.getUcPatientId())
                .timeFrom(workOrder.getCreatedOn())
                .timeTo(LocalDateTime.now())
                .build();
        List<CdrVO> tcccPatientList = tcccRecordApi.findListByUcCallerIdAndUcCalleeIdOneWay(tcccTimePatientRequest);
        if (CollUtil.isNotEmpty(tcccPatientList)) {
            log.info("BD续方工单拨打过患者虚拟电话，不再进行后续流程");
            return true;
        }

        TcccTimeRequest tcccTimeDoctorRequest = TcccTimeRequest.builder()
                .ucUserFirst(info.getUcBDId())
                .ucUserSecond(info.getUcDoctorId())
                .timeFrom(workOrder.getCreatedOn())
                .timeTo(LocalDateTime.now())
                .build();
        List<CdrVO> tcccDoctorList = tcccRecordApi.findListByUcCallerIdAndUcCalleeIdOneWay(tcccTimeDoctorRequest);
        if (CollUtil.isNotEmpty(tcccDoctorList)) {
            log.info("BD续方工单拨打过医生虚拟电话，不再进行后续流程");
            return true;
        }
        return false;
    }

    @Override
    public Result<WorkOrderDetailVO> workOrderDetailForFollowupReminder(Long subTaskId, Boolean hasAllLog, Integer followBusinessType) {
        Ensure.that(subTaskId).isNotNull().orThrowBusinessException(BizCodeEnum.REQUEST_CAN_NOT_BLANK);
        Ensure.that(followBusinessType).isNotNull().orThrowBusinessException(BizCodeEnum.REQUEST_CAN_NOT_BLANK);
        //根据子工单获取主工单信息
        AdSubTaskRecord adSubTaskRecord = adSubTaskRecordService.getById(subTaskId);
        if (Objects.isNull(adSubTaskRecord)){
            return Result.failed(BizCodeEnum.DA_WORK_ORDER_NOT_EXIST.getMessage());
        }
        Long workOrderId = adSubTaskRecord.getWorkOrderId();
        Result<WorkOrderDetailVO> voResult = getWorkOrderDetailById(workOrderId, hasAllLog);
        if (voResult.isSuccess()&&Objects.nonNull(voResult.getData())){
            //处理复诊提醒父子工单
            handleFollowupReminder(voResult.getData(),adSubTaskRecord,followBusinessType);
        }

        return voResult;
    }

    private void handleFollowupReminder(WorkOrderDetailVO vo, AdSubTaskRecord adSubTaskRecord, Integer followBusinessType) {
        LeTaoWorkOrderVO workOrderVO = vo.getWorkOrder();
        if (Objects.equals(workOrderVO.getBusinessType(), WorkOrderBusinessType.FOLLOWUP_REMINDER.getCode())) {
            //删选，如果是复诊提醒工单，并且businessType为WorkOrderSubTaskBusinessTypeEnum=0，去除群聊信息，医生子工单
            //如果businessType为WorkOrderSubTaskBusinessTypeEnum=1，患者子工单，重新填入患者信息
            if (Objects.equals(WorkOrderSubTaskBusinessTypeEnum.DOCTOR_BUSINESS_TYPE.getCode(), followBusinessType) && Objects.equals(adSubTaskRecord.getParentTaskId(), 0L)) {
                workOrderVO.setAssistantPatientGroupId(null);
                workOrderVO.setDoctorPatientGroupId(null);
                workOrderVO.setGuideConsultGroupId(null);
                workOrderVO.setInsideHospitalFlag(false);
            } else if (Objects.equals(WorkOrderSubTaskBusinessTypeEnum.PATIENT_BUSINESS_TYPE.getCode(), followBusinessType) && !Objects.equals(adSubTaskRecord.getParentTaskId(), 0L)) {
                Long ucPatientId = Long.valueOf(adSubTaskRecord.getRemarks());
                Result<PatientVO> result = patientFacade.selectByUcUserId(ucPatientId);
                if (result.isSuccess() && Objects.nonNull(result.getData())) {
                    workOrderVO.setUcPatientId(result.getData().getUcUserId());
                    workOrderVO.setPatientId(result.getData().getId());
                    workOrderVO.setUcPatientName(result.getData().getName() == null ? result.getData().getNickName() : result.getData().getName());
                }
                PatientGroupChatIdDTO groupInfo = workOrderEventParent.getGroupInfo(ucPatientId, vo.getWorkOrder().getUcDoctorId());
                workOrderVO.setDoctorPatientGroupId(Objects.isNull(groupInfo.getGroupId()) ? null : groupInfo.getGroupId());
                workOrderVO.setAssistantPatientGroupId(Objects.isNull(groupInfo.getPrivateGroupId()) ? null : groupInfo.getPrivateGroupId());
                workOrderVO.setGuideConsultGroupId(null);
            }
        }
    }

    private BizUpdateReq buildWorkOrderRemark(WorkOrderRemarkRequest request,DaDoctorAssistantVO daDoctorAssistant) {
        BizUpdateReq bizUpdateReq = new BizUpdateReq();
        bizUpdateReq.setEventName(WorkOrderEventConst.BIZ_UPDATE_EVENT);
        bizUpdateReq.setRequestId(IdWorker.getId());
        bizUpdateReq.setWorkOrderId(request.getWorkOrderId());
        bizUpdateReq.setRemark(request.getRemark());
        bizUpdateReq.setProcessTitle("修改工单信息");
        WorkOrderContent workOrderContent = new WorkOrderContent();
        workOrderContent.setOperateTime(new Date());
        workOrderContent.setOperateAccount(daDoctorAssistant.getRealName());
        workOrderContent.setOperateAction(OperateActionEnum.UPDATE_REMARK.getCode());
        workOrderContent.setProcessorName("--");
        workOrderContent.setDetail(request.getRemark());
        workOrderContent.setOperateErpSn(daDoctorAssistant.getErpId());
        bizUpdateReq.setContent(workOrderContent);
        return bizUpdateReq;
    }

    /**
     * MQ 异步查询处理
     *
     * @param leTaoWorkOrderMqMsg
     * @author liuqiuyi
     * @date 2024/6/14 11:35
     */
    @Override
    public void doGetAsynWorkOrderPageList(LeTaoWorkOrderMqMsg leTaoWorkOrderMqMsg) {
        Long ucUserId = leTaoWorkOrderMqMsg.getUcUserId();
        String taskId = leTaoWorkOrderMqMsg.getTaskId();
        WorkOrderInfoQueryReq workOrderInfoQueryReq = leTaoWorkOrderMqMsg.getWorkOrderInfoQueryReq();
        String leTaoWorkKey = RedisConstant.getLeTaoWorkKey(taskId);
        if (!redisTemplate.hasKey(leTaoWorkKey)) {
            log.warn("工单列表查询的异步task任务不存在,该任务可能已经超时,参数为:{}", taskId);
            return;
        }
        // 1.查询
        Result<PageResult<LeTaoWorkOrderVO>> workOrderPageList = getWorkOrderPageList(workOrderInfoQueryReq, ucUserId);
        // 2.将结果设置到 redis
        redisTemplate.opsForHash().put(leTaoWorkKey,"status", 2);
        redisTemplate.opsForHash().put(leTaoWorkKey,"result", workOrderPageList);
    }

    /**
     * 异步查询工单分页
     * <p/>如果是管理员查询所有的数据,异步;否则同步返回
     *
     * @param request
     * @author liuqiuyi
     * @date 2024/6/14 10:56
     */
    @Override
    public Result<PageResult<LeTaoWorkOrderVO>> getAsynWorkOrderPageList(WorkOrderInfoQueryReq request) {
        Long ucUserId = UserUtil.getUserId();
        if (userIds.contains(ucUserId.toString())) {
            // 1.生成任务 id
            String taskId = IdUtil.simpleUUID();
            // 2.设置 redis
            String leTaoWorkKey = RedisConstant.getLeTaoWorkKey(taskId);
            Map<String, Object> leTaoWorkMap = Maps.newHashMap();
            leTaoWorkMap.put("status", 1);
            redisTemplate.opsForHash().putAll(leTaoWorkKey, leTaoWorkMap);
            redisTemplate.expire(leTaoWorkKey, leTaoWorkOrderRedisTimeOut, TimeUnit.MINUTES);
            // 3.发送MQ
            LeTaoWorkOrderMqMsg leTaoWorkOrderMqMsg = new LeTaoWorkOrderMqMsg();
            leTaoWorkOrderMqMsg.setUcUserId(ucUserId);
            leTaoWorkOrderMqMsg.setTaskId(taskId);
            leTaoWorkOrderMqMsg.setWorkOrderInfoQueryReq(request);
            mqMessageHandler.sendMsg(leTaoWorkOrderMqTopic, leTaoWorkOrderMqTag, leTaoWorkOrderMqMsg);
            log.info("当前属于管理员用户,异步查询,用户id为:{},任务id为:{}", ucUserId, taskId);
            // 4.返回
            PageResult<LeTaoWorkOrderVO> pageResult = new PageResult<>(Lists.newArrayList(), 0, request.getPageSize(), request.getCurPage(), taskId);
            return Result.success(pageResult);
        } else {
            log.info("非管理员用户,实时查询工单列表,用户id为:{}", ucUserId);
            return getWorkOrderPageList(request, ucUserId);
        }
    }

    @Override
    public Result<PageResult<BdWorkOrderVO>> getBdWorkOrderPageList(QueryBdWorkOrderPageReq request) {
        request.setTenantId(1);
        if (StrUtil.isNotEmpty(request.getErpSn())) {
            request.setErpSnList(Lists.newArrayList(request.getErpSn()));
        }
        if (StrUtil.isNotEmpty(request.getUcBdName())) {
            // name to erpId
            List<BsUserInfoVO> bsUserInfoVOList = ucUserFacade.selectBDByBdName(request.getUcBdName()).getData();
            if (CollectionUtils.isNotEmpty(bsUserInfoVOList)) {
                List<String> bsErpSnList = bsUserInfoVOList.stream().map(BsUserInfoVO::getErpId).collect(Collectors.toList());
                // 查出来的BD的erp跟传入的erp不同，那就直接返回即可
                if (StrUtil.isEmpty(request.getErpSn())) {
                    request.setErpSnList(bsErpSnList);
                } else if (StrUtil.isNotEmpty(request.getErpSn()) && !bsErpSnList.contains(request.getErpSn())) {
                    return Result.success(new PageResult<>(Lists.newArrayList(), 0, request.getPageSize(), request.getCurPage()));
                } else if (StrUtil.isNotEmpty(request.getErpSn()) && bsErpSnList.contains(request.getErpSn())) {
                    request.setErpSnList(Lists.newArrayList(request.getErpSn()));
                }
            } else {
                // 如果说人都查找不到，那肯定就是为空
                return Result.success(new PageResult<>(Lists.newArrayList(), 0, request.getPageSize(), request.getCurPage()));
            }
        }
        log.info("开始调用中台BD工单分页接口:{}", JSONObject.toJSONString(request));
        cn.strong.common.base.Result<cn.strong.common.base.Page<WorkOrderInfoRespDto>> bdWorkOrderPage = workOrderCenterFeignClient.queryBdWorkOrderPage(request);
        log.info("分页返回BD工单分页结果:{}", JSONObject.toJSONString(bdWorkOrderPage));
        if (Objects.isNull(bdWorkOrderPage.getData()) || CollectionUtils.isEmpty(bdWorkOrderPage.getData().getDataList())) {
            return Result.success(new PageResult<>(Lists.newArrayList(), 0, request.getPageSize(), request.getCurPage()));
        }
        List<BdWorkOrderVO> bdWorkOrderVOList = Lists.newArrayList();
        // 默认时间
        LocalDateTime defaultDateTime = LocalDateTime.of(1970, 1, 1, 0, 0, 0, 0);
        for (WorkOrderInfoRespDto workOrderInfoRespDto : bdWorkOrderPage.getData().getDataList()) {
            HealthExtraInfo extraInfo = parseExtraInfoJson(workOrderInfoRespDto.getExtraInfo());
            BdWorkOrderVO bdWorkOrderVO = BdWorkOrderVO.builder()
                    .workOrderId(workOrderInfoRespDto.getId().toString())
                    .belongErpSn(extraInfo.getErpSn())
                    .acceptorName(extraInfo.getUcBDName())
                    .daWorkOrderId(workOrderInfoRespDto.getDaWorkOrderId())
                    .createTime(workOrderInfoRespDto.getCreatedOn().isEqual(defaultDateTime) ? null : workOrderInfoRespDto.getCreatedOn())
                    .dealTime(workOrderInfoRespDto.getDealTime().isEqual(defaultDateTime) ? null : workOrderInfoRespDto.getDealTime())
                    .timeoutTime(workOrderInfoRespDto.getTimeoutTime().isEqual(defaultDateTime) ? null : workOrderInfoRespDto.getTimeoutTime())
                    .completeTime(workOrderInfoRespDto.getCompleteTime().isEqual(defaultDateTime) ? null : workOrderInfoRespDto.getCompleteTime())
                    .failureTime(workOrderInfoRespDto.getCompleteTime().isEqual(defaultDateTime) ? null : workOrderInfoRespDto.getCompleteTime())
                    .workOrderStatus(workOrderInfoRespDto.getState())
                    .workOrderStatusDesc(BaseCode.getNameByCode(WorkOrderState.class, workOrderInfoRespDto.getState()))
                    .businessType(workOrderInfoRespDto.getBusinessType())
                    .businessTypeDesc(getWorkOrderTypeDesc(workOrderInfoRespDto.getBusinessType(), extraInfo))
                    .build();
            bdWorkOrderVOList.add(bdWorkOrderVO);
        }
        PageResult<BdWorkOrderVO> pageResult = new PageResult<>(bdWorkOrderVOList, bdWorkOrderPage.getData().getTotalSize(), request.getPageSize(), request.getCurPage());
        return Result.success(pageResult);
    }

    @Override
    public Result<PageResult<LeTaoWorkOrderVO>> getWorkOrderPageList(WorkOrderInfoQueryReq request, Long ucUserId) {
        if (Objects.isNull(ucUserId)) {
            ucUserId = UserUtil.getUserId();
        }

        Result<DaDoctorAssistantVO> daDoctorAssistantVOResult = daDoctorAssistantFacade.selectByUcUserId(ucUserId);
        DaDoctorAssistantVO daDoctorAssistantVO = daDoctorAssistantVOResult.getData();
        request.setType(WorkOrderType.DA_FOLLOW.getCode());
        //如果 当前用户不在配置文件中，查询全部
        if (!userIds.contains(ucUserId.toString())) {
            if (Objects.nonNull(daDoctorAssistantVO)) {
                request.setBelongUserErpSn(daDoctorAssistantVO.getErpId());
            }
        }

        checkAndDealRequestSort(request);

        log.info("开始调用中台工单分页接口:{}", JSONObject.toJSONString(request));
        cn.strong.common.base.Result<cn.strong.common.base.Page<WorkOrderInfoRespDto>> response;
        if (pgQueryAndExportSwitch) {
            log.info("getWorkOrderPageList数据查询queryPostGrePage");
            response = workOrderCenterFeignClient.queryPostGrePage(request);
        } else {
            log.info("getWorkOrderPageList数据查询workOrderQueryPage");
            response = workOrderCenterFeignClient.workOrderQueryPage(request);
        }

        log.info("分页返回结果:{}", JSONObject.toJSONString(response));
        cn.strong.common.base.Page<WorkOrderInfoRespDto> data = response.getData();
        List<LeTaoWorkOrderVO> voList = buildLeTaoWorkOrderVOList(data.getDataList());
        //构建医院信息
        buildHospitalName(voList);
        // 组装结果
        PageResult<LeTaoWorkOrderVO> pageResult = new PageResult<>(voList, data.getTotalSize(), data.getPageSize(), data.getCurPage());
        return Result.success(pageResult);
    }

    private void checkAndDealRequestSort(WorkOrderInfoQueryReq request) {
        Map<String, SortedPageRequest.Direction> sortMap = new LinkedHashMap<>();
        if (StringUtils.isNotEmpty(request.getSort()) && request.getSortType() != null) {
            if (Objects.equals("createdAt", request.getSort())) {
                // todo 遗留问题，需要前端修改传入排序字段
                sortMap.put("id", Objects.equals(request.getSortType(), YesNoEnum.YES.getValue()) ? SortedPageRequest.Direction.DESC : SortedPageRequest.Direction.ASC);
            } else {
                sortMap.put(request.getSort(), Objects.equals(request.getSortType(), YesNoEnum.YES.getValue()) ? SortedPageRequest.Direction.DESC : SortedPageRequest.Direction.ASC);
            }
        } else {
            if (Objects.equals(request.getState(), WorkOrderState.TO_BE_ALLOCATE.getCode())) {
                sortMap.put("created_on", SortedPageRequest.Direction.ASC);
            } else if (Objects.equals(request.getState(), WorkOrderState.FINISHED.getCode())) {
                sortMap.put("completeTime", SortedPageRequest.Direction.DESC);
            } else if (Objects.equals(request.getState(), WorkOrderState.PENDING.getCode())) {
                sortMap.put("created_on", SortedPageRequest.Direction.ASC);
            } else if (Objects.equals(request.getState(), WorkOrderState.DOING.getCode())) {
                sortMap.put("dealTime", SortedPageRequest.Direction.DESC);
            } else if (Objects.equals(request.getState(), WorkOrderState.EXPIRED.getCode())) {
                sortMap.put("created_on", SortedPageRequest.Direction.ASC);
            } else {
                sortMap.put("created_on", SortedPageRequest.Direction.DESC);
            }
        }
        request.setSortMap(sortMap);

        if (Objects.equals(request.getAllocatedNumType(), 0) && request.getState() == null) {
            request.setState(WorkOrderStateTypeEnum.TO_BE_ALLOCATE.getCode());
        }
    }

    private Map<String, String> getBelongName(List<WorkOrderInfoRespDto> dataList) {
        Map<String, String> belong = new HashedMap();
        if (CollectionUtils.isNotEmpty(dataList)) {
            Set<String> stringSet = new HashSet<>();
            dataList.forEach(e -> {
                HealthExtraInfo extraInfo = parseExtraInfoJson(e.getExtraInfo());
                String erpSn = extraInfo.getErpSn();
                stringSet.add(erpSn);
            });
            Result<List<DaDoctorAssistantVO>> listResult = daDoctorAssistantFacade.batchSelectByErpIdList(new ArrayList<>(stringSet));
            if (CollectionUtils.isNotEmpty(listResult.getData())) {
                belong = listResult.getData().stream().collect(Collectors.toMap(DaDoctorAssistantVO::getErpId, DaDoctorAssistantVO::getRealName));
            }
        }
        return belong;
    }

    @Override
    public Result<WorkOrderDetailVO> getWorkOrderDetailById(Long workOrderId, Boolean hasAllLog) {
        Ensure.that(workOrderId).isNotNull().orThrowBusinessException(BizCodeEnum.REQUEST_CAN_NOT_BLANK);
        //工单详情
        WorkOrderInfoRespDto workOrderDTO = workOrderCenterFeignPlus.queryWorkOrderById(workOrderId);
        if (null == workOrderDTO) {
            return Result.failed(BizCodeEnum.DA_WORK_ORDER_NOT_EXIST.getMessage());
        }
        LeTaoWorkOrderVO workOrderVO = buildLeTaoWorkOrderVO(workOrderDTO);
        if (StringUtils.isNotEmpty(workOrderVO.getSerialNumber())) {
            Map<String, Integer> activityFlagMap = getActivityFlagMap(Collections.singletonList(workOrderDTO));
            if (Objects.nonNull(activityFlagMap.get(workOrderVO.getSerialNumber()))) {
                workOrderVO.setActivityFlag(activityFlagMap.get(workOrderVO.getSerialNumber()));
            }
        }
        HealthExtraInfo extraInfo = parseExtraInfoJson(workOrderDTO.getExtraInfo());
        //设置工单名字
        Result<DaDoctorAssistantVO> result = daDoctorAssistantFacade.selectByErpId(extraInfo.getErpSn());
        workOrderVO.setBelongErpSn(extraInfo.getErpSn());
        if (result.isSuccess() && result.getData() != null) {
            workOrderVO.setAcceptorName(result.getData().getRealName());
        }
        workOrderVO.setIsValid(extraInfo.getIsValid());
        if (Objects.isNull(extraInfo.getIsValid()) && Objects.equals(workOrderVO.getWorkOrderStatus(), 200)) {
            workOrderVO.setIsValid(0);
        }

        // 获取日志列表
        List<WorkOrderLogVO> logList = getWorkOrderLogListByWorkOrderId(workOrderId, hasAllLog);
        //日志详情拼接埋点
        buildLogNewDetail(workOrderDTO,logList);
        WorkOrderDetailVO vo = WorkOrderDetailVO.builder().workOrder(workOrderVO).logList(logList).build();
        // 获取工单埋点记录
        BusinessEventRecordListRequest eventRecordListReq = new BusinessEventRecordListRequest();
        eventRecordListReq.setBusinessId(String.valueOf(workOrderId));
        eventRecordListReq.setEventCategory(EventCategoryEnum.WORK_ORDER.getCategory());
        if (WorkOrderState.FINISHED.getCode().equals(workOrderDTO.getState()) && result.isSuccess() && result.getData() != null) {
            workOrderVO.setCompleteName(result.getData().getRealName());
        }
        List<BusinessEventRecordResponse> eventRecords = eventTraceFeignPlus.getBusinessEventRecordList(eventRecordListReq);
        workOrderVO.setRollbackNumber(0L);
        if (cn.strong.common.utils.CollectionUtils.isNotEmpty(eventRecords)) {
            long count = eventRecords.stream().filter(i -> BuriedPointEventType.WORK_ORDER_HANDLE.getCode().equals(i.getEventType())).count();
            if (count > 0){
                workOrderVO.setRollbackNumber(count - 1);
            }
            LocalDateTime firstStartTime = eventRecords.stream().filter(i -> BuriedPointEventType.WORK_ORDER_UNPROCESSED_ALLOCATION.getCode().equals(i.getEventType()))
                    .map(BusinessEventRecordResponse::getEventTime)
                    .min(Comparator.naturalOrder()).orElse(null);
            workOrderVO.setFirstStartTime(localDateTimeConvertToDate(firstStartTime));
        }

        // 处理复诊跟踪工单时  新增字段返回
        handleSelectReserveUnRevisitReasonStr(vo, extraInfo);
        // 处理患者私聊、导诊咨询、需求跟踪
        handleRequireFollowDetail(vo, extraInfo);
        // 设置院内随访标识
        handHospitalFollowFlag(workOrderDTO, vo);
        return Result.success(vo);
    }

    private Long getOrgId(Integer hospitalId) {
        FollowupOrgConfigRequest request = new FollowupOrgConfigRequest();
        request.setConfigType("followupConfig");
        request.setConfigCode("orgMappedHospitalId");
        request.setConfigValue(String.valueOf(hospitalId));
        List<FollowupOrgConfigResponse> orgConfig = thirdPartyClientPlus.getOrgConfig(request);
        if (CollectionUtils.isEmpty(orgConfig)) {
            return null;
        }
        // 获取id最大的一条记录
        return orgConfig.stream()
                .max(Comparator.comparing(FollowupOrgConfigResponse::getId))
                .map(FollowupOrgConfigResponse::getOrgId)
                .orElse(null);
    }

    private void handHospitalFollowFlag(WorkOrderInfoRespDto workOrderDTO, WorkOrderDetailVO vo) {
        HospitalFlagVO hospitalFlagVO = handHospitalFlag(workOrderDTO.getExtraInfo(), workOrderDTO.getBusinessType());
        LeTaoWorkOrderVO workOrder = vo.getWorkOrder();
        workOrder.setInsideHospitalFlag(hospitalFlagVO.getInsideHospitalFlag());
        workOrder.setFollowUpOrderFlag(hospitalFlagVO.getFollowUpOrderFlag());
        workOrder.setPatientPlanId(hospitalFlagVO.getPatientPlanId());
        workOrder.setPatientPlanDetailId(hospitalFlagVO.getPatientPlanDetailId());
        workOrder.setFollowUpOrderFlag(Boolean.TRUE);
        workOrder.setOrgId(hospitalFlagVO.getOrgId());
        workOrder.setFollowupPlanId(hospitalFlagVO.getFollowupPlanId());
        vo.setWorkOrder(workOrder);
    }

    private void buildLogNewDetail(WorkOrderInfoRespDto workOrderDTO,List<WorkOrderLogVO> logList) {
        if (!WorkOrderBusinessTypeEnum.FOLLOWUP_REMINDER.getCode().equals(workOrderDTO.getBusinessType()) &&
                (WorkOrderState.FINISHED.getCode().equals(workOrderDTO.getState()) || WorkOrderState.INVALID.getCode().equals(workOrderDTO.getState()))) {
            //获取埋点信息
            List<BusinessEventRecordResponse> businessEventRecordList = queryBusinessEventRecord(workOrderDTO);
            if (CollectionUtils.isEmpty(businessEventRecordList)) {
                return;
            }
            Map<String, List<BusinessEventRecordResponse>> orderReasonMap = businessEventRecordList.stream().collect(Collectors.groupingBy(BusinessEventRecordResponse::getBusinessId));
            log.info("订单详情-获取埋点数据orderReasonMap：{},工单日志信息logList：{}", JSON.toJSONString(orderReasonMap), JSON.toJSONString(logList));
            //操作行为-终态
            List<Integer> operateActionList = operateActionStatusList();
            logList.forEach(workOrderLogVO -> {
                if (operateActionList.contains(workOrderLogVO.getOperateAction())) {
                    if (Objects.nonNull(orderReasonMap.get(String.valueOf(workOrderDTO.getId())))) {
                        List<BusinessEventRecordResponse> businessEventRecordResponses = orderReasonMap.get(String.valueOf(workOrderDTO.getId()));
                        List<String> reasonList = businessEventRecordResponses.stream().map(BusinessEventRecordResponse::getEventReason).collect(Collectors.toList());
                        workOrderLogVO.setNewDetail(workOrderLogVO.getOperateActionDesc() + StrUtil.DASHED + StringUtils.join(reasonList,";"));
                    }
                }
            });
        }
    }

    private List<Integer> operateActionStatusList() {
        List<Integer> operateActionList = Arrays.asList(OperateActionEnum.COMPLETE.getCode(),OperateActionEnum.INVALID.getCode(),
                OperateActionEnum.AUTO_COMPLETE.getCode(),OperateActionEnum.COMPLETE_AUTO_COMPLETE.getCode(),
                OperateActionEnum.TO_BE_ALLOCATE_AUTO_COMPLETE.getCode(), OperateActionEnum.ALLOCATED_AUTO_COMPLETE.getCode(),
                OperateActionEnum.OVERTIME_INVALID.getCode(),
                OperateActionEnum.TO_BE_ALLOCATE_AUTO_COMPLETE_WITH_ROLLBACK.getCode(),
                OperateActionEnum.PENDING_AUTO_COMPLETE_WITH_ROLLBACK.getCode(),
                OperateActionEnum.ASSISTANT_OVERTIME_INVALID_WORK_ORDER.getCode());
        return operateActionList;
    }

    private List<BusinessEventRecordResponse> queryBusinessEventRecord(WorkOrderInfoRespDto workOrderDTO) {
        BusinessEventRecordListRequest businessEventRecordListRequest = new BusinessEventRecordListRequest();
        businessEventRecordListRequest.setBusinessId(String.valueOf(workOrderDTO.getId()));
        String eventType = WorkOrderState.FINISHED.getCode().equals(workOrderDTO.getState()) ? BuriedPointEventType.WORK_ORDER_AUTO_COMPLETE_EVENT.getCode() : BuriedPointEventType.WORK_ORDER_INVALID_EVENT.getCode();
        businessEventRecordListRequest.setEventType(eventType);
        businessEventRecordListRequest.setEventCategory(EventCategoryEnum.WORK_ORDER.getCategory());
        List<BusinessEventRecordResponse> businessEventRecordList = eventTraceFeignPlus.getBusinessEventRecordList(businessEventRecordListRequest);
        return businessEventRecordList;
    }

    private void handleSelectReserveUnRevisitReasonStr(WorkOrderDetailVO vo, HealthExtraInfo extraInfo) {
        LeTaoWorkOrderVO workOrder = vo.getWorkOrder();
        if (!WorkOrderBusinessType.FOLLOWUP_TRACK.getCode().equals(workOrder.getBusinessType())) {
            // 不是复诊跟踪工单不需要处理
            return;
        }
        // 赋默认值 --  远程调用查询赋值
        workOrder.setUnRevisitReasonStr("--");
        Long cureReserveId = extraInfo.getCureReserveId();
        if (cureReserveId != null) {
            CureReserveInfoResponse cureReserveInfoResponse = cureFeignPlus.baseDetail(cureReserveId);
            if (cureReserveInfoResponse != null && StrUtil.isNotEmpty(cureReserveInfoResponse.getUnRevisitReasonStr())) {
                workOrder.setUnRevisitReasonStr(cureReserveInfoResponse.getUnRevisitReasonStr());
            }
        }
    }

    private void handleSelectReserveUnRevisitReasonStr(LeTaoWorkOrderVO workOrder, HealthExtraInfo extraInfo) {
        if (!WorkOrderBusinessType.FOLLOWUP_TRACK.getCode().equals(workOrder.getBusinessType())) {
            // 不是复诊跟踪工单不需要处理
            return;
        }
        // 赋默认值 --  远程调用查询赋值
        workOrder.setUnRevisitReasonStr("--");
        Long cureReserveId = extraInfo.getCureReserveId();
        if (cureReserveId != null) {
            CureReserveInfoResponse cureReserveInfoResponse = cureFeignPlus.baseDetail(cureReserveId);
            if (cureReserveInfoResponse != null && StrUtil.isNotEmpty(cureReserveInfoResponse.getUnRevisitReasonStr())) {
                workOrder.setUnRevisitReasonStr(cureReserveInfoResponse.getUnRevisitReasonStr());
            }
        }
    }

    private void handleRequireFollowDetail(WorkOrderDetailVO vo, HealthExtraInfo extraInfo) {
        LeTaoWorkOrderVO workOrder = vo.getWorkOrder();
        if (!(WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT.getCode().equals(workOrder.getBusinessType())
                || WorkOrderBusinessType.GUIDE_CONSULT.getCode().equals(workOrder.getBusinessType())
                || WorkOrderBusinessType.REQUIREMENT_TRACKING.getCode().equals(workOrder.getBusinessType()))) {
            // 不是患者私聊、导诊咨询、需求跟踪工单不需要处理
            RequireFollowDetailVO requireFollowDetailVO = new RequireFollowDetailVO();
            vo.setRequireFollowDetailVO(requireFollowDetailVO);
            return;
        }

        RequireFollowListDTO requireFollowListDTO = new RequireFollowListDTO();
        requireFollowListDTO.setBusinessWorkOrderId(Long.valueOf(vo.getWorkOrder().getWorkOrderId()));
        List<RequireFollowResponseListVO> requireFollowResponseList = requireFollowWorkService.selectRequireFollowList(requireFollowListDTO);
        if (CollectionUtils.isEmpty(requireFollowResponseList) || requireFollowResponseList.size() <= 0) {
            RequireFollowDetailVO requireFollowDetailVO = new RequireFollowDetailVO();
            vo.setRequireFollowDetailVO(requireFollowDetailVO);
        }else {
            vo.setRequireFollowDetailVO(BeanUtil.copyProperties(requireFollowResponseList.get(0), RequireFollowDetailVO.class));
        }
    }

    private List<WorkOrderLogVO> getWorkOrderLogListByWorkOrderId(Long workOrderId) {
        return getWorkOrderLogListByWorkOrderId(workOrderId, false);
    }

    private List<WorkOrderLogVO> getWorkOrderLogListByWorkOrderId(Long workOrderId, Boolean hasAllLog) {
        List<WorkOrderLogVO> returnList = new ArrayList<>();
        try {
            List<WorkOrderProcessingLogRespDto> logRespDtoList = workOrderCenterFeignPlus.queryWorkOrderProcessById(workOrderId, hasAllLog);
            List<WorkOrderLogVO> logList = BeanMapper.mapList(logRespDtoList, WorkOrderProcessingLogRespDto.class, WorkOrderLogVO.class);
            logList.stream().filter(log -> Objects.nonNull(log.getOperateAction())).forEach(log -> {
                log.setOperateActionDesc(BaseCode.getNameByCode(OperateActionEnum.class, log.getOperateAction()));
                log.setNewDetail(log.getDetail());
            });
            //过滤
            List<WorkOrderLogVO> collect = logList.stream().filter(i -> !Objects.equals(i.getOperateAction(), OperateActionEnum.UPDATE_REMARK.getCode())).collect(Collectors.toList());
            returnList = logListDistinctDeal(collect, OperateActionEnum.DOING_AUTO_COMPLETE.getCode());
        } catch (Exception e) {
            log.error("getWorkOrderLogListByWorkOrderId 查询工单日志错误：{}", e.getMessage());
        }
        return returnList;
    }

    private List<WorkOrderLogVO> logListDistinctDeal(List<WorkOrderLogVO> logList, Integer distinctCode) {
        if (CollUtil.isEmpty(logList)) {
            return logList;
        }
        List<WorkOrderLogVO> resultList = Lists.newArrayListWithExpectedSize(logList.size());
        boolean distinctType = false;
        for (WorkOrderLogVO vo : logList) {
            if (Objects.equals(vo.getOperateAction(), distinctCode) && !distinctType) {
                resultList.add(vo);
                distinctType = true;
            } else if (!Objects.equals(vo.getOperateAction(), distinctCode)) {
                resultList.add(vo);
            }
        }
        return resultList;
    }

    @Override
    public WorkOrderAllocateInfoVO queryAllocateInfo() {
        List<DaDoctorAssistantVO> usableVOList = allUseAssistantIdList();
        WorkOrderAllocateInfoVO workOrderAllocateInfoVO = new WorkOrderAllocateInfoVO();
        workOrderAllocateInfoVO.setTestDoctorIdList(selectTestWhiteList());
        workOrderAllocateInfoVO.setBlackDoctorIdList(selectBlackList());
        if (CollectionUtils.isEmpty(usableVOList)) {
            return workOrderAllocateInfoVO;
        }

        //获取可用医助类型，对应的类型 map<erpId,医助类型>
        Map<String, Integer> usableAssistantErpMap = usableVOList.stream()
                .collect(Collectors.toMap(DaDoctorAssistantVO::getErpId, DaDoctorAssistantVO::getWorkOrderType));
        workOrderAllocateInfoVO.setUsableTypeMap(usableAssistantErpMap);

        //获取坐班中医助，对应的类型 map<erpId,医助类型>
        Map<String, Integer> onDutyTypeMap = usableVOList.stream()
                .filter(s -> Objects.equals(s.getShiftStatus(), ShiftStatusEnum.ON_DUTY.getValue()))
                .collect(Collectors.toMap(DaDoctorAssistantVO::getErpId, DaDoctorAssistantVO::getWorkOrderType));
        workOrderAllocateInfoVO.setOnDutyTypeMap(onDutyTypeMap);

        //获取可用医助姓名 map<erpId,医助姓名>
        Map<String, String> assistantNameMap = usableVOList.stream()
                .collect(Collectors.toMap(DaDoctorAssistantVO::getErpId, DaDoctorAssistantVO::getRealName));
        workOrderAllocateInfoVO.setAssistantNameMap(assistantNameMap);
        log.info("查询工单分配信息接口queryAllocateInfo:{}", workOrderAllocateInfoVO);
        return workOrderAllocateInfoVO;
    }

    @Override
    public Result<List<RelationWorkOrderInfoVO>> queryWorkOrderCenterRelationOrder(Long workOrderId) {
        Ensure.that(workOrderId).isNotNull().orThrowBusinessException(BizCodeEnum.REQUEST_CAN_NOT_BLANK);
        cn.strong.common.base.Result<List<RelationWorkOrderInfo>> listResult = workOrderCenterFeignClient.queryRelationList(workOrderId);
        List<RelationWorkOrderInfoVO> vos = BeanMapper.mapList(listResult.getData(), RelationWorkOrderInfo.class, RelationWorkOrderInfoVO.class);
        return Result.success(vos);
    }

    @Override
    public void cancelFollowupPlanWorkOrder(Long planId, Integer isRepeat) {
        FollUpEventReq req = new FollUpEventReq();
        req.setFollUpPlanId(planId);
        req.setIsRepeat(isRepeat);
        req.setEventName(WorkOrderEventType.FOLL_UP_CANCEL_EVENT.getName());
        req.setTenantId(DockingConstant.TENANT_ID);
        req.setRequestId(IdWorker.getId());
        //异步调用取消随访工单
        log.info("异步调用取消随访工单 req:{}",JSONObject.toJSONString(req));
        workOrderCenterFeignClient.sendEventHandleAsync((JSONObject) JSONObject.toJSON(req));
    }

    @Override
    public CommonResponse<Boolean> followupPlanConfirmedVanish(Long ucPatientId) {
        FollUpCoincideDisappearEventReq req = new FollUpCoincideDisappearEventReq();
        req.setUcPatientId(ucPatientId);
        req.setEventName(WorkOrderEventType.FOLL_UP_COINCIDE_DISAPPEAR_EVENT.getName());
        req.setTenantId(DockingConstant.TENANT_ID);
        req.setRequestId(IdWorker.getId());
        workOrderCenterFeignClient.sendEventHandleAsync((JSONObject) JSONObject.toJSON(req));
        return CommonResponse.success();
    }

    @Override
    public CommonResponse<Void> queryLastPrescription(Long patientId, Long doctorId, Long assistantId) {
        BusinessUserIdDTO userIdDTO = BusinessUserIdDTO.builder()
                .patientId(patientId)
                .doctorId(doctorId)
                .build();
        Result<UcUserIdVO> ucUserIdVOResult = ucUserFacade.businessId2ucId(userIdDTO);
        UcUserIdVO ucUserId = ucUserIdVOResult.getData();
        Result<DaDoctorAssistantVO> daDoctorAssistantVOResult = daDoctorAssistantFacade.selectByUcUserId(assistantId);
        Long ucPatientId = ucUserId.getUcPatientId();
        Long ucDoctorId = ucUserId.getUcDoctorId();
        String erpSn = daDoctorAssistantVOResult.getData().getErpId();
        if (Objects.nonNull(ucPatientId) && Objects.nonNull(ucDoctorId) && StringUtils.isNotEmpty(erpSn)) {
            cn.strong.common.base.Result<WorkOrderInfoRespDto> workOrderInfoRespDtoResult = workOrderCenterFeignClient.queryLastPrescription(ucPatientId, ucDoctorId, erpSn);
        }
        return null;
    }

    @Override
    public void createCureReserveWorkOrder() {
        Result<List<CureReserveWorkOrderDTO>> result = cureFeignClient.getCureReserveList();
        if (result.isSuccess() && CollUtil.isNotEmpty(result.getData())) {
            List<CureReserveWorkOrderDTO> list = result.getData();
            for (CureReserveWorkOrderDTO dto : list) {
                log.info("预约记录{}生成待联系工单", dto.getReserveSn());
                try {
                    orderRegisterCreateEvent(dto);
                } catch (Exception e) {
                    log.error("预约记录{}生成工单失败，原因为：{}", dto.getReserveSn(), e);
                }
            }
        }
    }

    @Override
    public List<WorkOrderExcel> exportWorkOrder(WorkOrderInfoQueryReq req) {
        Long ucUserId = UserUtil.getUserId(); //6025340l;
        Result<DaDoctorAssistantVO> daDoctorAssistantVOResult = daDoctorAssistantFacade.selectByUcUserId(ucUserId);
        DaDoctorAssistantVO daDoctorAssistantVO = daDoctorAssistantVOResult.getData();
        req.setType(WorkOrderType.DA_FOLLOW.getCode());
        //如果 当前用户不在配置文件中，查询全部
        if (!userIds.contains(ucUserId.toString())) {
            if (Objects.nonNull(daDoctorAssistantVO)) {
                req.setBelongUserErpSn(daDoctorAssistantVO.getErpId());
            }
        }
        log.info("/workOrder/query 返回结果 :{}",JSONObject.toJSONString(req) );
        cn.strong.common.base.Result<List<WorkOrderInfoRespDto>> result;

        checkAndDealRequestSort(req);

        if (pgQueryAndExportSwitch) {
            log.info("exportWorkOrder导出数据查询queryPostGreList");
            result = workOrderCenterFeignClient.queryPostGreList(req);
        } else {
            log.info("exportWorkOrder导出数据查询queryWorkOrder");
            result = workOrderCenterFeignClient.queryWorkOrder(req);
        }

        log.info("/workOrder/query 返回结果:{}", JSONObject.toJSONString(result));
        List<WorkOrderExcel> workOrderExcels = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(result.getData())) {
            workOrderExcels = Lists.newArrayListWithCapacity(result.getData().size());
            Map<String, String> belongName = getBelongName(result.getData());
            for (WorkOrderInfoRespDto respDto : result.getData()) {
                WorkOrderExcel workOrderExcel = new WorkOrderExcel();
                LeTaoWorkOrderVO workOrderVO = buildLeTaoWorkOrderVO(respDto);
                BeanUtils.copyProperties(workOrderVO, workOrderExcel);
                String belongRealName = belongName.get(workOrderVO.getBelongErpSn());
                workOrderExcel.setAcceptorName(belongRealName);
                workOrderExcel.setStartTime(respDto.getStartTime());
                workOrderExcel.setCreatedOn(respDto.getCreatedOn());
                workOrderExcel.setDealTime(respDto.getDealTime());
                workOrderExcel.setCompleteTime(respDto.getCompleteTime());
                if (StringUtils.isNotEmpty(workOrderVO.getWorkOrderSubStatusDesc())) {
                    workOrderExcel.setWorkOrderStatusDesc(String.format("%s-%s", workOrderVO.getWorkOrderStatusDesc(), workOrderVO.getWorkOrderSubStatusDesc()));
                }
                workOrderExcels.add(workOrderExcel);
            }
        }
        return workOrderExcels;
    }

    private void orderRegisterCreateEvent(CureReserveWorkOrderDTO dto) {
        Result<BsUserInfoVO> bdResult = ucUserFacade.selectBDByDoctorId(dto.getUcDoctorId());
        if (bdResult.isSuccess() && bdResult.getData() != null) {
            CureReserveMqMsg msg = new CureReserveMqMsg();
            BeanUtils.copyProperties(dto, msg);
            BsUserInfoVO bdInfo = bdResult.getData();
            msg.setUcBdId(bdInfo.getUcUserId());
            msg.setUcBdName(bdInfo.getUserName());
            CommonResponse<MassGroupInfoVO> groupResponse = imServiceApi.getPrivateGroupByOwnerId(dto.getUcPatientId(), dto.getUcDoctorId());
            String groupId = Optional.ofNullable(groupResponse.getData()).map(g -> g.getGroupId()).orElse(StringUtils.EMPTY);
            msg.setGroupId(groupId);
            WorkOrderEventRequest request = new WorkOrderEventRequest();
            request.setEventName(WorkOrderEventConstant.ORDER_REGISTER_CREATE_EVENT);
            request.setRequest(msg);
            log.info("调用中台接口生成待联系工单:{}", msg);
            workOrderEventService.sendEventHandle(request);
        }
    }

    private Map<String, Integer> getOnDutyTypeMap(List<Long> onDutyList, Map<Long, Integer> assistantTypeMap, Map<Long, String> userIdErpIdMap) {
        Map<String, Integer> onDutyTypeMap = new HashMap<>();
        if (CollectionUtils.isEmpty(onDutyList)) {
            return onDutyTypeMap;
        }
        onDutyList.forEach(userId -> {
            if (userIdErpIdMap.get(userId) != null) {
                onDutyTypeMap.put(userIdErpIdMap.get(userId), assistantTypeMap.get(userId));
            }
        });
        return onDutyTypeMap;
    }

    private Map<String, Integer> getUsableAssistantErpMap(Map<Long, Integer> assistantTypeMap, Map<Long, String> userIdErpIdMap) {
        Map<String, Integer> usableAssistantErpMap = new HashMap<>();
        if (assistantTypeMap == null || assistantTypeMap.size() == 0) {
            return usableAssistantErpMap;
        }

        for (Map.Entry<Long, Integer> entry : assistantTypeMap.entrySet()) {
            Long userId = entry.getKey();
            if (userIdErpIdMap.get(userId) != null) {
                usableAssistantErpMap.put(userIdErpIdMap.get(userId), entry.getValue());
            }
        }
        return usableAssistantErpMap;

    }

    @Override
    public void allocateNotice(List<String> erpIdList) {
        if (CollectionUtils.isEmpty(erpIdList)) {
            return;
        }
        Set<Long> promotionDivision;
        Result<List<DaDoctorAssistantVO>> result = daDoctorAssistantFacade.selectByErpIdList(erpIdList);
        if (result != null && result.getData() != null) {
            promotionDivision = result.getData().stream().map(DaDoctorAssistantVO::getUcUserId).collect(Collectors.toSet());
        } else {
            return;
        }
        promotionDivision.stream().forEach(e -> {
            Map<String, Object> content = new HashMap<>();
            content.put("ucAssistantId", e);
            log.info("发送工单分配后，发给医助的刷新消息 content:{}", content);
            imServiceApi.sendCustomMessageToUserByAdmin(UserTypeEnum.DOCTOR_ASSISTANT.getValue(), e, MsgTypeEnum.ASSISTANT_WORK_ALLOCATION.getBusinessType() + "", content);
        });
    }

    private Set<String> workOrderCorrespondGroupId(Long ucAssistantId) {
        Set<String> groupIdSet = new HashSet<>();

        //查询健管信息
        DaDoctorAssistantVO doctorAssistantInfo = workOrderEventParent.getDoctorAssistantInfo(ucAssistantId);
        if (ObjectUtil.isNull(doctorAssistantInfo.getErpId())) {
            return groupIdSet;
        }

        //中台查询当前健管所有处理中工单
        WorkOrderInfoQueryReq req = new WorkOrderInfoQueryReq();
        req.setBelongUserErpSn(doctorAssistantInfo.getErpId());
        req.setStateList(Arrays.asList(WorkOrderStateTypeEnum.DOING.getCode()));
        req.setBelongUserId(String.valueOf(doctorAssistantInfo.getUcUserId()));
        req.setType(WorkOrderType.DA_FOLLOW.getCode());
        cn.strong.common.base.Result<List<WorkOrderInfoRespDto>> response = workOrderCenterFeignClient.queryWorkOrder(req);
        List<WorkOrderInfoRespDto> workOrderInfoRespDtos = response.getData();

        Set<BatchQueryGroupDTO> queryGroupSet = new HashSet<>();
        List<Long> ucDoctorIds = new ArrayList<>();
        workOrderInfoRespDtos.forEach(s -> {
            HealthExtraInfo extraInfoDTO = parseExtraInfoJson(s.getExtraInfo());
            Long ucPatientId = extraInfoDTO.getUcPatientId();
            Long ucDoctorId = extraInfoDTO.getUcDoctorId();
            if (ObjectUtil.isNotNull(ucPatientId)) {
                BatchQueryGroupDTO queryGroupDTO = new BatchQueryGroupDTO();
                queryGroupDTO.setUcPatientId(ucPatientId);
                queryGroupDTO.setUcDoctorId(ucDoctorId);
                queryGroupSet.add(queryGroupDTO);
            }
            if (ObjectUtil.isNotNull(ucDoctorId)) {
                ucDoctorIds.add(ucDoctorId);
            }
        });

        //医生私聊群id
        if(CollUtil.isNotEmpty(ucDoctorIds)){
            CommonResponse<Map<Long, String>> doctorDaGroupResp = imGroupCommonApi.getBatchDoctorDaGroupId(ucDoctorIds);
            if (doctorDaGroupResp.isSuccess() && MapUtil.isNotEmpty(doctorDaGroupResp.getData())) {
                groupIdSet.addAll(doctorDaGroupResp.getData().values());
            }
        }

        //患者群
        Set<Long> ucPatientIds = queryGroupSet.stream().map(BatchQueryGroupDTO::getUcPatientId).collect(Collectors.toSet());
        CommonResponse<List<GroupBaseInfoVO>> patientGroupsResp = imGroupCommonApi.getPatientGroupByUcPatientIds(ucPatientIds);
        if (!patientGroupsResp.isSuccess() || CollUtil.isEmpty(patientGroupsResp.getData())) {
            return groupIdSet;
        }

        List<GroupBaseInfoVO> groupBaseInfoList = patientGroupsResp.getData();
        groupBaseInfoList.forEach(g -> {
            BatchQueryGroupDTO matchGroup = new BatchQueryGroupDTO();
            if (ObjectUtil.equals(ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue(), g.getGroupType())) {
                matchGroup.setUcPatientId(Long.valueOf(g.getGroupBusinessId()));
                matchGroup.setUcDoctorId(g.getOwner());
            } else if (ObjectUtil.equals(ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue(), g.getGroupType())) {
                matchGroup.setUcPatientId(g.getOwner());
                matchGroup.setUcDoctorId(Long.valueOf(g.getGroupBusinessId()));
            } else {
                matchGroup.setUcPatientId(g.getOwner());
            }
            if (queryGroupSet.contains(matchGroup)) {
                groupIdSet.add(g.getGroupId());
            }
        });
        return groupIdSet;
    }

    private void collectWorkOrder(Map<String, List<WorkOrderInfoRespDto>> map, WorkOrderInfoRespDto workOrder) {
        HealthExtraInfo info = parseExtraInfoJson(workOrder.getExtraInfo());
        Integer groupType = ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue();
        if (Objects.equals(WorkOrderBusinessType.GUIDE_CONSULT.getCode(), workOrder.getBusinessType())
                || Objects.equals(workOrder.getBusinessType(), WorkOrderBusinessType.REQUIREMENT_TRACKING.getCode())) {
            groupType = ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue();
        } else if (ObjectUtil.equals(workOrder.getBusinessType(), WorkOrderBusinessType.DOCTOR_PRIVATE_CHAT.getCode()) || ObjectUtil.equals(workOrder.getBusinessType(), WorkOrderBusinessType.BD_ASSISTANT.getCode())) {
            groupType = ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue();
        }
        String mapKey = buildWorkOrderRelationGroupKey(groupType, info.getUcPatientId(), info.getUcDoctorId());
        List<WorkOrderInfoRespDto> dtoList = map.get(mapKey);
        if (null != dtoList) {
            if (!dtoList.contains(workOrder)) {
                dtoList.add(workOrder);
            }
        } else {
            dtoList = new ArrayList<>();
            dtoList.add(workOrder);
            map.put(mapKey, dtoList);
        }
    }

    private String buildWorkOrderRelationGroupKey(Integer groupType, Long ucPatientId, Long ucDoctorId) {
        StringBuilder groupKeyBuilder = new StringBuilder(String.valueOf(groupType));
        if (Objects.nonNull(ucPatientId)) {
            groupKeyBuilder.append("-").append(ucPatientId);
        }
        if (Objects.nonNull(ucDoctorId)) {
            groupKeyBuilder.append("-").append(ucDoctorId);
        }
        return groupKeyBuilder.toString();
    }

    private LeTaoWorkOrderVO buildLeTaoWorkOrderVO(WorkOrderInfoRespDto workOrderDTO) {
        LeTaoWorkOrderVO workOrderVO = new LeTaoWorkOrderVO();
        workOrderVO.setWorkOrderId(String.valueOf(workOrderDTO.getId()));
        workOrderVO.setTitle(workOrderDTO.getTitle());
        workOrderVO.setWorkOrderStatus(workOrderDTO.getState());
        workOrderVO.setWorkOrderStatusDesc(BaseCode.getNameByCode(WorkOrderState.class, workOrderDTO.getState()));
        workOrderVO.setCreatedAt(localDateTimeConvertToDate(workOrderDTO.getCreatedOn()));
        workOrderVO.setAllocatedNum(workOrderDTO.getAllocatedNum());
        SubStateBo subStateBo = JSON.parseObject(workOrderDTO.getSubState(), SubStateBo.class);
        if (null != subStateBo) {
            workOrderVO.setWorkOrderSubStatus(subStateBo.getSecondState());
            workOrderVO.setWorkOrderSubStatusDesc(BaseCode.getNameByCode(SecondStateEnum.class, subStateBo.getSecondState()));
        }
        HealthExtraInfo extraInfoDTO = parseExtraInfoJson(workOrderDTO.getExtraInfo());
        workOrderVO.setTransferFlag(extraInfoDTO.getTransferFlag());
        workOrderVO.setTransferFlagDesc(Objects.equals(extraInfoDTO.getTransferFlag(), WorkOrderConstant.TRANSFER) ? WorkOrderConstant.TRANSFER_DESC : WorkOrderConstant.NO_TRANSFER_DESC);
        workOrderVO.setBusinessType(workOrderDTO.getBusinessType());
        workOrderVO.setBusinessTypeDesc(getWorkOrderTypeDesc(workOrderDTO.getBusinessType(), extraInfoDTO));
        workOrderVO.setStateTag(workOrderDTO.getStateTag());
        workOrderVO.setStateTagDesc(getStateTagDesc(workOrderDTO.getStateTag()));
        workOrderVO.setReminder(extraInfoDTO.getReminder());
        workOrderVO.setRemindedType(extraInfoDTO.getReminderType());
        workOrderVO.setFirstDealTime(localDateTimeConvertToDate(extraInfoDTO.getFirstDealTime()));
        if (WorkOrderBusinessTypeEnum.AGREEMENT_APPROVAL.getCode().equals(workOrderDTO.getBusinessType()) || WorkOrderBusinessTypeEnum.AGREEMENT_DOCTOR_FAIL.getCode().equals(workOrderDTO.getBusinessType())) {
            workOrderVO.setBussinessCode(extraInfoDTO.getOrderSn());
        }
        if (Objects.equals(WorkOrderBusinessTypeEnum.GUIDE_CONSULT.getCode(), workOrderDTO.getBusinessType()) && extraInfoDTO.getUcDoctorId() == null) {
            MedicalGuideRecordEntity medicalGuideRecordEntity = medicalGuideRecordService.getByUcPatientId(extraInfoDTO.getUcPatientId());
            if (Objects.nonNull(medicalGuideRecordEntity) && medicalGuideRecordEntity.getUcDoctorId() > 0L) {
                extraInfoDTO.setUcDoctorId(medicalGuideRecordEntity.getUcDoctorId());
            }
        }
        if (StringUtils.isNotEmpty(extraInfoDTO.getSerialNumber())) {
            workOrderVO.setSerialNumber(extraInfoDTO.getSerialNumber());
            MedicationRecomBO medicationRecomBO = recomFeignPlus.getRecomVOBySerialNumberList(extraInfoDTO.getSerialNumber());
            workOrderVO.setRecomType(Optional.ofNullable(medicationRecomBO).map(MedicationRecomBO::getRecomType).orElse(null));
            workOrderVO.setRecomId(Optional.ofNullable(medicationRecomBO).map(MedicationRecomBO::getId).orElse(null));
            workOrderVO.setActivityFlag(PrescriptionConstant.PRES_ACTIVITY_NOT_EXIST);
        }
        workOrderVO.setPrescriptionSn(extraInfoDTO.getParentInstanceSn());
        workOrderVO.setWorkOrderTask(extraInfoDTO.getWorkOrderTask());
        workOrderVO.setCompleteTime(localDateTimeConvertToDate(workOrderDTO.getCompleteTime()));
        workOrderVO.setDealTime(localDateTimeConvertToDate(workOrderDTO.getDealTime()));
        workOrderVO.setStartTime(localDateTimeConvertToDate(workOrderDTO.getStartTime()));
        workOrderVO.setCreatedAt(localDateTimeConvertToDate(workOrderDTO.getCreatedOn()));
        workOrderVO.setTimeoutAt(localDateTimeConvertToDate(workOrderDTO.getTimeoutTime()));


        workOrderVO.setUcDoctorId(extraInfoDTO.getUcDoctorId());
        if (null != workOrderVO.getUcDoctorId()) {
            DoctorVO doctorVO = doctorFeignPlus.selectByUcUserId(workOrderVO.getUcDoctorId());
            workOrderVO.setDoctorId(Optional.ofNullable(doctorVO).map(DoctorVO::getId).orElse(null));
        }

        workOrderVO.setUcDoctorName(extraInfoDTO.getUcDoctorName());
        workOrderVO.setUcPatientId(extraInfoDTO.getUcPatientId());
        workOrderVO.setPatientId(extraInfoDTO.getPatientId());
        workOrderVO.setUcPatientName(extraInfoDTO.getUcPatientName());
        workOrderVO.setPriority(workOrderDTO.getPriority());
        workOrderVO.setDoctorPatientGroupId(buildDoctorPatientGroupIdByExtraInfoDTO(extraInfoDTO));
        if (Objects.isNull(extraInfoDTO.getAssistantDoctorGroupId())){
            //医生私聊群
            if(ObjectUtil.isNotNull(extraInfoDTO.getUcDoctorId())){
                String doctorDaGroupId = imRemotePlus.getDoctorDaGroupId(extraInfoDTO.getUcDoctorId());
                workOrderVO.setAssistantDoctorGroupId(doctorDaGroupId);
            }
        }else {
            workOrderVO.setAssistantDoctorGroupId(extraInfoDTO.getAssistantDoctorGroupId());
        }

        String privateGroupId = extraInfoDTO.getAssistantPatientGroupId();
        if (StringUtils.isBlank(privateGroupId)) {
            PatientGroupChatIdDTO groupInfo = workOrderEventParent.getGroupInfo(extraInfoDTO.getUcPatientId(), extraInfoDTO.getUcDoctorId());
            privateGroupId = groupInfo.getPrivateGroupId();
        }
        workOrderVO.setAssistantPatientGroupId(privateGroupId);
        workOrderVO.setGuideConsultGroupId(extraInfoDTO.getGuideConsultGroupId());
        workOrderVO.setIsDoingInvalid(extraInfoDTO.getIsDoingInvalid());
        workOrderVO.setBelongErpSn(extraInfoDTO.getErpSn());
        workOrderVO.setIsValid(extraInfoDTO.getIsValid());
        if (Objects.isNull(extraInfoDTO.getIsValid()) && Objects.equals(workOrderVO.getWorkOrderStatus(), 200)) {
            workOrderVO.setIsValid(0);
        }

        Long prescriptionRecomId = extraInfoDTO.getPrescriptionRecomId();
        workOrderVO.setPrescriptionRecomId(prescriptionRecomId);
        if (Objects.equals(WorkOrderBusinessTypeEnum.PRESCRIPTION_RECOM_DENIED.getCode(), workOrderDTO.getBusinessType()) && ObjectUtil.isNotNull(prescriptionRecomId)) {
            PrescriptionRecomVO recomVO = recomFeignPlus.getPrescriptionRecomById(prescriptionRecomId);
            if (ObjectUtil.isNotNull(recomVO)) {
                workOrderVO.setRecomType(recomVO.getRecomType());
            }
        }
        workOrderVO.setConsultId(
                Optional.ofNullable(extraInfoDTO).map(HealthExtraInfo::getConsultId).map(String::valueOf).orElse(StrUtil.EMPTY)
        );
        return workOrderVO;
    }

    private String buildDoctorPatientGroupIdByExtraInfoDTO(HealthExtraInfo extraInfoDTO) {
        if (StringUtils.isNotBlank(extraInfoDTO.getDoctorPatientGroupId())) {
            return extraInfoDTO.getDoctorPatientGroupId();
        }
        if (extraInfoDTO.getUcPatientId() == null || extraInfoDTO.getUcDoctorId() == null) {
            return null;
        }
        PatientGroupChatIdDTO patientGroupChatIdDTO = imRemotePlus.getPatientGroupChatId(extraInfoDTO.getUcPatientId(), extraInfoDTO.getUcDoctorId());
        return patientGroupChatIdDTO.getGroupId();
    }

    private String getStateTagDesc(Integer stateTag) {
        return BaseCode.getNameByCode(StateTagEnum.class, stateTag);
//        String stateTagDesc = null;
//        if (Objects.equals(stateTag, StateTagEnum.AUTO_COMPLETE.getCode())) {
//            stateTagDesc = StateTagEnum.AUTO_COMPLETE.getName();
//        }
//        if (Objects.equals(stateTag, StateTagEnum.DA_COMPLETE.getCode())) {
//            stateTagDesc = StateTagEnum.DA_COMPLETE.getName();
//        }
//        if (Objects.equals(stateTag, StateTagEnum.AUTO_COMPLETE_WITH_TRACE.getCode())) {
//            stateTagDesc = StateTagEnum.AUTO_COMPLETE_WITH_TRACE.getName();
//        }
//        return stateTagDesc;
    }


    //获取临观标签
    public Map<String, Integer> getActivityFlagMap(List<WorkOrderInfoRespDto> workOrderInfos) {
        Map<String, Integer> activityFlagMap = new HashMap();
        if (CollectionUtils.isNotEmpty(workOrderInfos)) {
            Set<String> serialNumbers = new HashSet<>();
            workOrderInfos.stream().forEach(s -> {
                HealthExtraInfo extraInfo = parseExtraInfoJson(s.getExtraInfo());
                String serialNumber = extraInfo.getSerialNumber();
                if (StringUtils.isNotEmpty(serialNumber)) {
                    serialNumbers.add(serialNumber);
                }
            });
            if (CollectionUtils.isNotEmpty(serialNumbers)) {
                try {
                    log.info("根据处方笺编号获取处方活动标签【批量】:{}",JSONObject.toJSONString(Lists.newArrayList(serialNumbers)));
                    activityFlagMap = recomRemoteFeignClient.getPresNoteIfExistActivity(Lists.newArrayList(serialNumbers));
                }catch (Exception e){
                    log.error("根据处方笺编号获取处方活动标签【批量】error:{}",e.getMessage());
                }
            }
        }
        return activityFlagMap;
    }

    private Date localDateTimeConvertToDate(LocalDateTime time) {
        DateTimeFormatter df = DateTimeFormatter.ofPattern(com.drstrong.health.common.utils.DateUtil.DATE_TIME_FORMAT);
        if (null != time) {
            String dateTime = df.format(time);
            if (dateTime.equals("1970-01-01 00:00:00")) {
                return null;
            }
            return Date.from(time.atZone(ZoneId.systemDefault()).toInstant());
        } else {
            return null;
        }

    }

    private HealthExtraInfo parseExtraInfoJson(String extraInfoJson) {
        Ensure.that(extraInfoJson).isNotNullOrEmpty().orThrowBusinessException(BizCodeEnum.REQUEST_CAN_NOT_BLANK);
        return JSON.parseObject(extraInfoJson, HealthExtraInfo.class);
    }

    private JSONObject convertJsonObject(Object object) {
        return (JSONObject) JSONObject.toJSON(object);
    }

    private String getWorkOrderTypeDesc(Integer businessType, HealthExtraInfo healthExtraInfo) {
        String base =  WorkOrderBusinessTypeEnum.getNameByCode(businessType);
        if (StrUtil.isEmpty(base)) {
            return StrUtil.EMPTY;
        }
        if (Objects.equals(WorkOrderBusinessTypeEnum.WAIT_RECEIVE.getCode(), businessType)) {
            int freeType = Optional.ofNullable(healthExtraInfo).map(HealthExtraInfo::getFreeType).orElse(0);
            return base + (freeType == 0 ? WorkOrderConstant.FREE_WAIT_RECEIVE : WorkOrderConstant.PAY_WAIT_RECEIVE);
        }
        if (Objects.equals(WorkOrderBusinessTypeEnum.PHONE_CONSULT_WAIT_RECEIVE.getCode(), businessType)) {
            Integer consultType = Optional.ofNullable(healthExtraInfo)
                    .map(HealthExtraInfo::getConsultType)
                    .orElse(null);
            if (consultType == null || Objects.equals(consultType, CureConsultTypeEnum.PHONE_CONSULTATION.getValue())) {
                return base + "（" + CureConsultTypeEnum.PHONE_CONSULTATION.getDescription() + "）";
            }
            if (Objects.equals(consultType, CureConsultTypeEnum.VIDEO_CONSULTATION.getValue())) {
                return base + "（" + CureConsultTypeEnum.VIDEO_CONSULTATION.getDescription() + "）";
            }
        }
        return base;
    }

    /**
     * 获取当前时间的前一小时，如果这个时间为前天一天则取当前时间当天的0点
     * @return
     */
    public static Date getOneHourAgo() {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        calendar.add(Calendar.HOUR_OF_DAY, -16);
        Date oneHourAgo = calendar.getTime();

        // Check if the time is two days ago
        Calendar now = Calendar.getInstance();
        now.setTime(new Date());
        Calendar oneHourAgoCalendar = Calendar.getInstance();
        oneHourAgoCalendar.setTime(oneHourAgo);

        if (now.get(Calendar.YEAR) == oneHourAgoCalendar.get(Calendar.YEAR) &&
                now.get(Calendar.DAY_OF_YEAR) != oneHourAgoCalendar.get(Calendar.DAY_OF_YEAR)) {
            // If the date is two days ago, set it to the current day's 00:00:00
            now.set(Calendar.HOUR_OF_DAY, 0);
            now.set(Calendar.MINUTE, 0);
            now.set(Calendar.SECOND, 0);
            now.set(Calendar.MILLISECOND, 0);
            return now.getTime();
        }

        return oneHourAgo;
    }


    @Override
    public Integer effectiveFollowing() {
        Date creatAtTo = new Date();
        Date creatAtFrom = getOneHourAgo();
        List<FollowUpPlanFlowVO>  followUpPlanFlowVOS  = new ArrayList<>();
        try {
            // 查询符合条件的随访流程
            followUpPlanFlowVOS = followupServiceApi.getFollowUpPlanFlowByTimeAndStatus(creatAtFrom,creatAtTo, FollowUpConstant.FLOW_TYPE_END,FollowUpConstant.PLAN_STATUS_CANCEL).getData();
        }catch (Exception e){
            log.error("查询符合条件的随访流程 失败 creatAtFrom:{},creatAtTo:{},status:{}", creatAtFrom, creatAtTo, FollowUpConstant.FLOW_TYPE_END);
        }
        String key = RedisConstant.EFFECTIVE_FOLLOWING_KEY+ LocalDateTimeUtil.format(LocalDateTime.now(),"yyyy-MM-dd");
        SetOperations<String,Object> setOperations  = redisTemplate.opsForSet();
        // 如果key不存在则先生成一个并设置失效时间
        Boolean keyExist = redisTemplate.hasKey(key);
        if (Boolean.FALSE.equals(keyExist)){
            setOperations.add(key, -1);
            redisTemplate.expire(key,RedisConstant.EFFECTIVE_FOLLOWING_EXPIRE,TimeUnit.HOURS);
        }
        for (FollowUpPlanFlowVO vo:followUpPlanFlowVOS){
            if (Boolean.FALSE.equals(setOperations.isMember(key, vo.getId()))){
                try {
                    sendFollowingPushCompletedEventMq(vo.getFollowUpPlanId(),vo.getId());
                    setOperations.add(key,vo.getId());
                }catch (Exception e){
                    log.error("sendFollowingPushCompletedEventMq error:{}",e.getMessage());
                }
            }
        }
        return null;
    }

    @Override
    public void workOrderDataPre(Integer workOrderBusinessType) {
        // 删除当日重复数据
        daWorkOrderDataRecordService.updateDelDateWorkOrderDataRecord(workOrderBusinessType);
        switch (workOrderBusinessType){
            //复诊提醒工单数据
            case 6:
                log.info("开始处理{}工单类型的数据",WorkOrderBusinessType.REMINDER.getName());
                preFollowUpRemindData();
                break;
            default:
                log.info("未知类型:{}",workOrderBusinessType);
                break;
        }
    }

    @Override
    public void workOrderCreate(Integer workOrderBusinessType) {
        switch (workOrderBusinessType){
            //复诊提醒工单创建
            case 6:
                log.info("开始创建{}工单类型的数据",WorkOrderBusinessType.REMINDER.getName());
                createFollowUpRemindWorkOrder();
                break;
            case 19:
                log.info("开始创建{}工单类型的数据",WorkOrderBusinessType.EFFECTIVENESS.getName());
                createEffectivenessWorkOrder();
                break;
            default:
                log.info("未知类型:{}",workOrderBusinessType);
                break;
        }

    }

    @Override
    public PendingPageVO queryPendingWorkOrderList() {
        Long ucUserId = UserUtil.getUserId();
        DaDoctorAssistantVO daDoctorAssistant = daDoctorAssistantFeignPlus.selectByUcUserId(ucUserId);
        Long letaoUserId = leTaoOrgCenterFeignPlus.getLetaoUserIdByErpId(daDoctorAssistant.getErpId());

        PendingPageVO vo = new PendingPageVO();
        vo.setPendingWorkOrder(getCurrentPendingWorkOrderVO(letaoUserId));
        List<WaitingForAllotWorkOrderVO> list = getWaitingForAllotWorkOrderVoList(ucUserId, daDoctorAssistant.getErpId());
        if (CollUtil.isNotEmpty(list)) {
            list = list.stream().sorted(Comparator.comparing(WaitingForAllotWorkOrderVO::getWorkOrderId)).collect(Collectors.toList());
        }
        vo.setWaitingForAllotWorkOrderList(list);
        return vo;
    }

    @Override
    public Result<List<ProcessingWorkOrderVO>> queryProcessingWorkOrderList(QueryWorkInfoPage request) {
        Long ucUserId = UserUtil.getUserId();
        DaDoctorAssistantVO daDoctorAssistant = daDoctorAssistantFeignPlus.selectByUcUserId(ucUserId);
        Ensure.that(daDoctorAssistant.getErpId()).isNotNull().orThrowBusinessException(BizCodeEnum.DA_NOT_EXIST);
        Set<BatchQueryGroupDTO> batchGroupIdsSet = new HashSet<>();
        List<PatientDoctorGroupDTO> dtoList = new ArrayList<>();
        WorkOrderInfoQueryReq req = buildWorkOrderInfoQueryReq(request, daDoctorAssistant);
        Map<String, Set<Long>> doctorPatiendKeyToSuspendNumberMap = new HashMap<>();
        try {
            log.info("处理中工单请求req:{}", JSONObject.toJSONString(req));
            List<WorkOrderInfoRespDto> workOrderInfoRespDtos = workOrderCenterFeignPlus.queryWorkOrder(req);
            workOrderInfoRespDtos.forEach(s -> {
                BatchQueryGroupDTO batchGroupIdsDTO = new BatchQueryGroupDTO();
                HealthExtraInfo extraInfoDTO = parseExtraInfoJson(s.getExtraInfo());

                // 处理计算挂起工单个数 工单挂起 @Since 2024-7-8
                countSuspendMap(doctorPatiendKeyToSuspendNumberMap, extraInfoDTO, s);

                if (null != extraInfoDTO.getUcPatientId()) {
                    batchGroupIdsDTO.setUcPatientId(extraInfoDTO.getUcPatientId());
                    batchGroupIdsDTO.setUcDoctorId(extraInfoDTO.getUcDoctorId());
                    batchGroupIdsDTO.setGroupType(ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
                    if (Objects.equals(WorkOrderBusinessType.GUIDE_CONSULT.getCode(), s.getBusinessType())
                            || Objects.equals(s.getBusinessType(), WorkOrderBusinessType.REQUIREMENT_TRACKING.getCode())) {
                        batchGroupIdsDTO.setGroupType(ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue());
                    }
                } else if (ObjectUtil.isNull(extraInfoDTO.getUcPatientId()) && (ObjectUtil.equals(s.getBusinessType(), WorkOrderBusinessType.DOCTOR_PRIVATE_CHAT.getCode()) || ObjectUtil.equals(s.getBusinessType(), WorkOrderBusinessType.BD_ASSISTANT.getCode()))) {
                    batchGroupIdsDTO.setUcDoctorId(extraInfoDTO.getUcDoctorId());
                    batchGroupIdsDTO.setGroupType(ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue());
                }
                batchGroupIdsSet.add(batchGroupIdsDTO);

                if (extraInfoDTO.getUcPatientId() != null
                        && extraInfoDTO.getUcDoctorId() != null
                        && StrUtil.isNotEmpty(extraInfoDTO.getAssistantPatientGroupId())) {
                    PatientDoctorGroupDTO dto = new PatientDoctorGroupDTO();
                    dto.setUcPatientId(extraInfoDTO.getUcPatientId());
                    dto.setUcDoctorId(extraInfoDTO.getUcDoctorId());
                    dto.setAssistantPatientGroupId(extraInfoDTO.getAssistantPatientGroupId());
                    dtoList.add(dto);
                }
            });
            log.info("dtoList:{}", JSONUtil.toJsonStr(dtoList));
        } catch (Exception e) {
            return Result.failed(e.getMessage());
        }
        log.info("查询处理中工单对应的群组信息param:{}", JSONUtil.toJsonStr(batchGroupIdsSet));
        //查询工单对应的群组以及最后一条聊天内容
        List<WorkOrderGroupInfoDTO> groupInfoData = imFeignPro.getWorkOrderGroupInfoByUcUserIds(new ArrayList<>(batchGroupIdsSet));
        List<Long> ucPatientIds = groupInfoData.stream().map(WorkOrderGroupInfoDTO::getUcPatientId).collect(Collectors.toList());
        List<PatientVO> patientVOS = patientFeignPlus.selectByUcUserIdsPost(ucPatientIds);
        Map<Long, PatientVO> patientVOMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(patientVOS)) {
            patientVOMap = patientVOS.stream().collect(Collectors.toMap(PatientVO::getUcUserId, v -> v, (k1, k2) -> k2));
        }
        List<ProcessingWorkOrderVO> workOrderVOList = new ArrayList<>();
        for (WorkOrderGroupInfoDTO groupInfoDTO : groupInfoData) {
            ProcessingWorkOrderVO vo = BeanUtil.copyProperties(groupInfoDTO, ProcessingWorkOrderVO.class);

            // 获取挂起数量 @Since 工单挂起 2024-7-8
            String key = generateSuspendMapKey(groupInfoDTO.getUcDoctorId(), groupInfoDTO.getUcPatientId());
            Set<Long> workOrderIds = doctorPatiendKeyToSuspendNumberMap.get(key);
            Integer suspendNumber = CollectionUtil.isEmpty(workOrderIds) ? 0 : workOrderIds.size();
            vo.setSuspendNumber(suspendNumber);
            vo.setSuspendWorkOrderIds(workOrderIds);

            vo.setChatRecord(BeanUtil.copyProperties(groupInfoDTO.getChatRecordDTO(), ChatRecordVO.class));
            PatientVO patientVO = patientVOMap.get(groupInfoDTO.getUcPatientId());
            if (Objects.equals(ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue(), groupInfoDTO.getGroupType())) {
                vo.setGroupName(groupInfoDTO.getGroupName());
            } else {
                String doctorName = Optional.ofNullable(groupInfoDTO).map(WorkOrderGroupInfoDTO::getDoctorInfo).map(GroupMemberInfoVO::getUsername).orElse(StringUtils.EMPTY);
                if (Objects.nonNull(patientVO) && StringUtils.isNotEmpty(doctorName)) {
                    vo.setGroupName(String.format(DoctorAssistantConstant.GROUP_NAME, doctorName, StringUtils.isNotEmpty(patientVO.getName()) ? patientVO.getName() : patientVO.getNickName()));
                } else if (ObjectUtil.equals(groupInfoDTO.getGroupType(), ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue())) {
                    GroupMemberInfoVO doctorInfo = groupInfoDTO.getDoctorInfo();
                    vo.setGroupName(String.format(WorkOrderConstant.DOCTOR_DA_GROUP_NAME, Optional.ofNullable(doctorInfo).map(GroupMemberInfoVO::getUsername).orElse(StrUtil.EMPTY)));
                } else {
                    vo.setGroupName(groupInfoDTO.getGroupName());
                }
            }

            List<String> assistantPatientGroupIds = dtoList.stream()
                    .filter(dto -> Objects.equals(dto.getUcPatientId(), groupInfoDTO.getUcPatientId()) && Objects.equals(dto.getUcDoctorId(), groupInfoDTO.getUcDoctorId()))
                    .map(PatientDoctorGroupDTO::getAssistantPatientGroupId)
                    .collect(Collectors.toList());
            if (CollUtil.isNotEmpty(assistantPatientGroupIds)) {
                log.info("assistantPatientGroupIds获取：{}", assistantPatientGroupIds);
                vo.setAssistantPatientGroupId(assistantPatientGroupIds.get(0));
            } else {
                PatientGroupChatIdDTO patientGroupChatIdDTO = imFeignPro.getPatientGroupChatIdByGroupType(groupInfoDTO.getUcPatientId(), groupInfoDTO.getUcDoctorId(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
                log.info("assistantPatientGroupIds查询获取：{}", patientGroupChatIdDTO);
                if (Objects.nonNull(patientGroupChatIdDTO.getPrivateGroupId())) {
                    vo.setAssistantPatientGroupId(patientGroupChatIdDTO.getPrivateGroupId());
                }
            }
            workOrderVOList.add(vo);
        }
        workOrderVOList = workOrderVOList.stream().sorted(Comparator.comparing(ProcessingWorkOrderVO::getGroupType, Comparator.nullsLast(Integer::compareTo)).reversed()).collect(Collectors.toList());
        return Result.success(workOrderVOList);
    }

    @Override
    public PendingPageVO queryPendingWorkOrderListV2() {
        Long ucUserId = UserUtil.getUserId();
        DaDoctorAssistantVO daDoctorAssistant = daDoctorAssistantFeignPlus.selectByUcUserId(ucUserId);
        Long letaoUserId = leTaoOrgCenterFeignPlus.getLetaoUserIdByErpId(daDoctorAssistant.getErpId());

        PendingPageVO vo = new PendingPageVO();
        vo.setPendingWorkOrder(getCurrentPendingWorkOrderVO(letaoUserId));
        List<WaitingForAllotWorkOrderVO> list = getWaitingForAllotWorkOrderVoList(ucUserId, daDoctorAssistant.getErpId());
        if (CollUtil.isNotEmpty(list)) {
            list = list.stream().sorted(Comparator.comparing(WaitingForAllotWorkOrderVO::getWorkOrderId)).collect(Collectors.toList());
        }
        vo.setWaitingForAllotWorkOrderList(list);
        // 待处理
        vo.setNum(Objects.isNull(vo.getPendingWorkOrder()) ? 0 : 1);

        //根据医生填充医院信息
        buildHospitalMessageForPending(vo);
        return vo;
    }

    @Override
    public Result<ProcessingWorkOrderV2VO> queryProcessingWorkOrderListV2(QueryWorkInfoPage request) {
        ProcessingWorkOrderV2VO processingWorkOrderV2VO = new ProcessingWorkOrderV2VO();
        Long ucUserId = UserUtil.getUserId();
        DaDoctorAssistantVO daDoctorAssistant = daDoctorAssistantFeignPlus.selectByUcUserId(ucUserId);
        Ensure.that(daDoctorAssistant.getErpId()).isNotNull().orThrowBusinessException(BizCodeEnum.DA_NOT_EXIST);
        Set<BatchQueryGroupDTO> batchGroupIdsSet = new HashSet<>();
        Set<BatchQueryGroupDTO> otherGroupSet = new HashSet<>();
        WorkOrderInfoQueryReq req = buildWorkOrderInfoQueryReq(request, daDoctorAssistant);
        Map<String, Pair<Set<Long>,Set<Long>>> doctorPatientKeyToSuspendNumberMap = new HashMap<>();
        Map<String, List<WorkOrderInfoRespDto>> workOrderBusinessMap = new HashMap<>();
        Set<String> communicatePatientUcIdDoctorUcId = new HashSet<>();
        try {
            log.info("处理中工单请求req:{}", JSONObject.toJSONString(req));  // 16:45:03.300
            List<WorkOrderInfoRespDto> workOrderInfoRespDtos = workOrderCenterFeignPlus.queryWorkOrder(req);   // // 16:45:03.417

            // 准备批量查询参数
            List<Long> reminderWorkIds = new ArrayList<>();
            List<Long> ucPatientIds = new ArrayList<>();
            for (WorkOrderInfoRespDto s : workOrderInfoRespDtos) {
                if (Objects.equals(s.getBusinessType(), WorkOrderBusinessType.FOLLOWUP_REMINDER.getCode())) {
                    reminderWorkIds.add(s.getId());
                } else {
                    HealthExtraInfo extraInfoDTO = parseExtraInfoJson(s.getExtraInfo());
                    ucPatientIds.add(extraInfoDTO.getUcPatientId());
                }
            }
            // 批量查询并分组
            Map<Long, List<AdSubTaskRecord>> workOrderIdToSubTaskRecordMap = batchSelectAndGroupToAdSubTaskRecordMap(reminderWorkIds);
            Map<Long, List<MedicalGuideRecordEntity>> medicalGuideRecordMap = batchSelectAndGroupToMedicalGuideRecordMap(ucPatientIds);

            for (WorkOrderInfoRespDto s : workOrderInfoRespDtos) {  // 1000ms
                // 如果是新复诊提醒，查询出关联信息，填充
                if (Objects.equals(s.getBusinessType(), WorkOrderBusinessType.FOLLOWUP_REMINDER.getCode())) {
                    buildFollowUpReminderGroup(s, batchGroupIdsSet, doctorPatientKeyToSuspendNumberMap, otherGroupSet, workOrderBusinessMap, workOrderIdToSubTaskRecordMap);  // 15ms
                } else {  // 6ms
                    HealthExtraInfo extraInfoDTO = parseExtraInfoJson(s.getExtraInfo());
                    // 处理计算挂起工单个数 工单挂起 @Since 2024-7-8
                    countSuspendMapV2(doctorPatientKeyToSuspendNumberMap, extraInfoDTO, s);
                    String key = generateSuspendMapKey(extraInfoDTO.getUcDoctorId(), extraInfoDTO.getUcPatientId());
                    workOrderBusinessMap.computeIfAbsent(key, k -> new ArrayList<>()).add(s);
                    if (null != extraInfoDTO.getUcPatientId()) {
                        if (Objects.equals(WorkOrderBusinessType.GUIDE_CONSULT.getCode(), s.getBusinessType())
                                || Objects.equals(s.getBusinessType(), WorkOrderBusinessType.REQUIREMENT_TRACKING.getCode())) {
                            addBatchGroupParam(batchGroupIdsSet, extraInfoDTO.getUcDoctorId(), extraInfoDTO.getUcPatientId(), ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue());
//                            MedicalGuideRecordEntity medicalGuideRecordEntity = medicalGuideRecordService.getByUcPatientId(extraInfoDTO.getUcPatientId());
                            MedicalGuideRecordEntity medicalGuideRecordEntity = CollectionUtil.isNotEmpty(medicalGuideRecordMap.get(extraInfoDTO.getUcPatientId())) ? medicalGuideRecordMap.get(extraInfoDTO.getUcPatientId()).get(0) : null;
                            if (Objects.nonNull(medicalGuideRecordEntity) && Objects.nonNull(medicalGuideRecordEntity.getUcDoctorId()) && medicalGuideRecordEntity.getUcDoctorId() > 0L) {
                                addBatchGroupParam(otherGroupSet, medicalGuideRecordEntity.getUcDoctorId(), extraInfoDTO.getUcPatientId(), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
                                addBatchGroupParam(otherGroupSet, medicalGuideRecordEntity.getUcDoctorId(), extraInfoDTO.getUcPatientId(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
                                addBatchGroupParam(otherGroupSet, medicalGuideRecordEntity.getUcDoctorId(), extraInfoDTO.getUcPatientId(), ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue());
                            }
                        }else {
                            addBatchGroupParam(batchGroupIdsSet, extraInfoDTO.getUcDoctorId(), extraInfoDTO.getUcPatientId(), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
                            addBatchGroupParam(otherGroupSet, extraInfoDTO.getUcDoctorId(), extraInfoDTO.getUcPatientId(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
                            addBatchGroupParam(otherGroupSet, extraInfoDTO.getUcDoctorId(), extraInfoDTO.getUcPatientId(), ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue());
                        }
                    } else if (ObjectUtil.isNull(extraInfoDTO.getUcPatientId()) && (ObjectUtil.equals(s.getBusinessType(), WorkOrderBusinessType.DOCTOR_PRIVATE_CHAT.getCode()) || ObjectUtil.equals(s.getBusinessType(), WorkOrderBusinessType.BD_ASSISTANT.getCode()))) {
                        addBatchGroupParam(batchGroupIdsSet, extraInfoDTO.getUcDoctorId(), extraInfoDTO.getUcPatientId(), ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue());
                    }else if(ObjectUtil.isNull(extraInfoDTO.getUcPatientId()) && Objects.equals(WorkOrderBusinessType.DOCTOR_REGISTER.getCode(),s.getBusinessType())){
                        log.info("build doctor register");
                        addBatchGroupParam(batchGroupIdsSet, extraInfoDTO.getUcDoctorId(), extraInfoDTO.getUcPatientId(), ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue());
                        log.info("build doctor register complete={}",JSON.toJSONString(batchGroupIdsSet));
                    }
                }
                HealthExtraInfo extraInfoDTO = parseExtraInfoJson(s.getExtraInfo());
                if (Objects.nonNull(extraInfoDTO) && YesNoEnum.YES.getValue().equals(extraInfoDTO.getIsComplaint())) {
                    String doctorUcId = Objects.nonNull(extraInfoDTO.getUcDoctorId()) ? String.valueOf(extraInfoDTO.getUcDoctorId()) : "0";
                    String patientUcId = Objects.nonNull(extraInfoDTO.getUcPatientId()) ? String.valueOf(extraInfoDTO.getUcPatientId()) : "0";
                    communicatePatientUcIdDoctorUcId.add(patientUcId + "_" + doctorUcId);
                }
            }
        } catch (Exception e) {
            log.error("查询处理中工单失败request：{} error:{}", request, e);
            return Result.failed(e.getMessage());
        }
        //查询工单对应的群组以及最后一条聊天内容
        List<WorkOrderGroupInfoDTO> groupInfoData = imFeignPro.getWorkOrderGroupInfoByUcUserIds(new ArrayList<>(batchGroupIdsSet));  /**  16:45:04.447 */
        List<Long> ucPatientIds = groupInfoData.stream().map(WorkOrderGroupInfoDTO::getUcPatientId).collect(Collectors.toList());
        List<PatientVO> patientVOS = patientFeignPlus.selectByUcUserIdsPost(ucPatientIds);
        Map<Long, PatientVO> patientVOMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(patientVOS)) {
            patientVOMap = patientVOS.stream().collect(Collectors.toMap(PatientVO::getUcUserId, v -> v, (k1, k2) -> k2));
        }

        List<ProcessingWorkOrderVO> workOrderVOList = new ArrayList<>();
        List<WorkOrderGroupInfoDTO> otherGroupInfoData = imFeignPro.getWorkOrderGroupInfoByUcUserIds(new ArrayList<>(otherGroupSet));    /** 16:45:04.889 */

        // 准备批量查询并分组
        List<Long> groupUcPatientIds = new ArrayList<>();
        for (WorkOrderGroupInfoDTO groupInfoDTO : groupInfoData) {
            groupUcPatientIds.add(groupInfoDTO.getUcPatientId());
        }
        Map<Long, List<MedicalGuideRecordEntity>> groupMedicalGuideRecordMap = batchSelectAndGroupToMedicalGuideRecordMap(groupUcPatientIds);

        for (WorkOrderGroupInfoDTO groupInfoDTO : groupInfoData) { // 792 ms   10ms
            ProcessingWorkOrderVO vo = BeanUtil.copyProperties(groupInfoDTO, ProcessingWorkOrderVO.class);
            vo.setChatRecord(BeanUtil.copyProperties(groupInfoDTO.getChatRecordDTO(), ChatRecordVO.class));
            PatientVO patientVO = patientVOMap.get(groupInfoDTO.getUcPatientId());

            // 获取挂起数量 @Since 工单挂起 2024-7-8
            String key = generateSuspendMapKey(groupInfoDTO.getUcDoctorId(), groupInfoDTO.getUcPatientId());

            Pair<Set<Long>, Set<Long>> pair = Optional.ofNullable(doctorPatientKeyToSuspendNumberMap.get(key)).orElse(Pair.of(new HashSet<>(), new HashSet<>()));
            Set<Long> manualWorkOrderIds = pair.getKey();
            Set<Long> autoWorkOrderIds = pair.getValue();
            vo.setSuspendManualNumber(CollectionUtil.isEmpty(manualWorkOrderIds) ? 0 : manualWorkOrderIds.size());
            vo.setSuspendAutoNumber(CollectionUtil.isEmpty(autoWorkOrderIds) ? 0 : autoWorkOrderIds.size());

            Integer suspendNumber = vo.getSuspendManualNumber() + vo.getSuspendAutoNumber();
            Set<Long> workOrderIds = new HashSet<>();
            workOrderIds.addAll(manualWorkOrderIds);
            workOrderIds.addAll(autoWorkOrderIds);
            vo.setSuspendNumber(suspendNumber);
            vo.setSuspendWorkOrderIds(workOrderIds);

            if (Objects.equals(ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue(), groupInfoDTO.getGroupType())) {
                vo.setGroupName(groupInfoDTO.getGroupName());
            } else {
                String doctorName = Optional.ofNullable(groupInfoDTO).map(WorkOrderGroupInfoDTO::getDoctorInfo).map(GroupMemberInfoVO::getUsername).orElse(StringUtils.EMPTY);
                if (Objects.nonNull(patientVO) && StringUtils.isNotEmpty(doctorName)) {
                    vo.setGroupName(String.format(DoctorAssistantConstant.GROUP_NAME, doctorName, StringUtils.isNotEmpty(patientVO.getName()) ? patientVO.getName() : patientVO.getNickName()));
                } else if (ObjectUtil.equals(groupInfoDTO.getGroupType(), ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue())) {
                    GroupMemberInfoVO doctorInfo = groupInfoDTO.getDoctorInfo();
                    vo.setGroupName(String.format(WorkOrderConstant.DOCTOR_DA_GROUP_NAME, Optional.ofNullable(doctorInfo).map(GroupMemberInfoVO::getUsername).orElse(StrUtil.EMPTY)));
                } else {
                    vo.setGroupName(groupInfoDTO.getGroupName());
                }
            }

            if (CollectionUtil.isNotEmpty(otherGroupInfoData)) {
                if (ObjectUtil.equals(ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue(), groupInfoDTO.getGroupType())) {
//                    MedicalGuideRecordEntity medicalGuideRecordEntity = medicalGuideRecordService.getByUcPatientId(groupInfoDTO.getUcPatientId());
                    MedicalGuideRecordEntity medicalGuideRecordEntity = CollectionUtil.isNotEmpty(groupMedicalGuideRecordMap.get(groupInfoDTO.getUcPatientId())) ? groupMedicalGuideRecordMap.get(groupInfoDTO.getUcPatientId()).get(0) : null;
                    if (Objects.nonNull(medicalGuideRecordEntity) && medicalGuideRecordEntity.getUcDoctorId() > 0) {
                        PatientGroupChatIdDTO patientGroupChatIdDTO = imServiceApi.getPatientGroupChatId(medicalGuideRecordEntity.getUcPatientId(), medicalGuideRecordEntity.getUcDoctorId()).getData();
                        vo.setGroupId(patientGroupChatIdDTO.getGroupId());
                        groupInfoDTO.setUcDoctorId(medicalGuideRecordEntity.getUcDoctorId());
                    }
                }
                WorkOrderGroupInfoDTO doctorPrivateGroup = filterWorkOrderGroupInfo(otherGroupInfoData, groupInfoDTO, ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue());
                WorkOrderGroupInfoDTO patientPrivateGroup = filterWorkOrderGroupInfo(otherGroupInfoData, groupInfoDTO, ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
                if (patientPrivateGroup != null) {
                    vo.setAssistantPatientGroupId(patientPrivateGroup.getAssistantPatientGroupId());
                }
                if (doctorPrivateGroup != null) {
                    vo.setDoctorDaGroupId(doctorPrivateGroup.getDoctorDaGroupId());
                }
            }

            if (!workOrderBusinessMap.isEmpty() && CollectionUtils.isNotEmpty(workOrderBusinessMap.get(key))) {
                vo.setBusinessTypeList(workOrderBusinessMap.get(key).stream().map(WorkOrderInfoRespDto::getBusinessType).distinct().collect(Collectors.toList()));
            }
            String doctorUcId = Objects.nonNull(groupInfoDTO.getUcDoctorId()) ? String.valueOf(groupInfoDTO.getUcDoctorId()) : "0";
            String patientUcId = Objects.nonNull(groupInfoDTO.getUcPatientId()) ? String.valueOf(groupInfoDTO.getUcPatientId()) : "0";
            String string = patientUcId + "_" + doctorUcId;
            if (communicatePatientUcIdDoctorUcId.contains(string)) {
                vo.setIsComplaint(YesNoEnum.YES.getValue());
            }
            workOrderVOList.add(vo);
        }
        workOrderVOList = workOrderVOList.stream().sorted(Comparator.comparing(ProcessingWorkOrderVO::getGroupType, Comparator.nullsLast(Integer::compareTo)).reversed()).collect(Collectors.toList());
        processingWorkOrderV2VO.setManualNum(workOrderVOList.stream().mapToInt(ProcessingWorkOrderVO::getSuspendManualNumber).sum());
        processingWorkOrderV2VO.setAutoNum(workOrderVOList.stream().mapToInt(ProcessingWorkOrderVO::getSuspendAutoNumber).sum());
        processingWorkOrderV2VO.setProcessingWorkOrderVOList(workOrderVOList);
        processingWorkOrderV2VO.setWorkOrderSuspendNumberLimit(workOrderSuspendNumberLimit);
        processingWorkOrderV2VO.setNum(processingWorkOrderV2VO.getProcessingWorkOrderVOList().size());

        //根据医生填充医院信息
        buildHospitalMessageForProcessing(processingWorkOrderV2VO.getProcessingWorkOrderVOList());
        return Result.success(processingWorkOrderV2VO);   /** 16:45:05.681 */
    }

    private Map<Long, List<AdSubTaskRecord>> batchSelectAndGroupToAdSubTaskRecordMap(List<Long> reminderWorkIds) {
        Map<Long, List<AdSubTaskRecord>> workOrderIdToSubTaskRecordMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(reminderWorkIds)) {
            // 批量查询子待办信息
            List<AdSubTaskRecord> allList = adSubTaskRecordService.list(Wrappers.<AdSubTaskRecord>lambdaQuery()
                    .in(AdSubTaskRecord::getWorkOrderId, reminderWorkIds)
                    .eq(AdSubTaskRecord::getDelFlag, 0)
                    .ne(AdSubTaskRecord::getParentTaskId, 0)
            );
            if (CollectionUtil.isNotEmpty(allList)) {
                // 按workOrderId 分组
                workOrderIdToSubTaskRecordMap = allList.stream().collect(Collectors.groupingBy(AdSubTaskRecord::getWorkOrderId));
            }
        }
        return workOrderIdToSubTaskRecordMap;
    }

    private Map<Long, List<MedicalGuideRecordEntity>> batchSelectAndGroupToMedicalGuideRecordMap(List<Long> groupUcPatientIds) {
        Map<Long, List<MedicalGuideRecordEntity>> groupMedicalGuideRecordMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(groupUcPatientIds)) {
            List<MedicalGuideRecordEntity> medicalGuideRecordEntities = medicalGuideRecordService.getByUcPatientIds(groupUcPatientIds);
            if (CollectionUtils.isNotEmpty(medicalGuideRecordEntities)) {
                groupMedicalGuideRecordMap = medicalGuideRecordEntities.stream().collect(Collectors.groupingBy(MedicalGuideRecordEntity::getUcPatientId));
            }
        }
        return groupMedicalGuideRecordMap;
    }

    private WorkOrderGroupInfoDTO filterWorkOrderGroupInfo(List<WorkOrderGroupInfoDTO> otherGroupInfoData, WorkOrderGroupInfoDTO groupInfoDTO, Integer groupType) {
        List<WorkOrderGroupInfoDTO> collect = otherGroupInfoData.stream()
                .filter(data -> Objects.equals(data.getUcPatientId(), groupInfoDTO.getUcPatientId())
                        && Objects.equals(data.getUcDoctorId(), groupInfoDTO.getUcDoctorId())
                        && Objects.equals(data.getGroupType(), groupType))
                .collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(collect)) {
            return collect.get(0);
        }
        return null;
    }

    private void countSuspendMap(Map<String, Pair<Set<Long>, Set<Long>>> doctorPatientKeyToSuspendNumberMap, Long ucDoctorId, Long ucPatientId, WorkOrderInfoRespDto workOrderInfo) {
        if (workOrderInfo.getSuspendTag() != null && workOrderInfo.getSuspendTag() > 0) {
            // 获取key
            String key = generateSuspendMapKey(ucDoctorId, ucPatientId);
            Pair<Set<Long>, Set<Long>> value = doctorPatientKeyToSuspendNumberMap.get(key);
            Set<Long> suspendManual;
            Set<Long> suspendAuto;

            if (value == null) {
                suspendManual = new HashSet<>();
                suspendAuto = new HashSet<>();
            } else {
                suspendManual = value.getKey();
                suspendAuto = value.getValue();
            }

            if (SuspendTagEnum.MANUAL_SUSPEND.getCode().equals(workOrderInfo.getSuspendTag())) {
                suspendManual.add(workOrderInfo.getId());
            } else if (SuspendTagEnum.AUTO_SUSPEND.getCode().equals(workOrderInfo.getSuspendTag())) {
                suspendAuto.add(workOrderInfo.getId());
            }

            doctorPatientKeyToSuspendNumberMap.put(key, Pair.of(suspendManual, suspendAuto));
        }
    }

    private Integer buildFollowUpReminderGroup(WorkOrderInfoRespDto s, Set<BatchQueryGroupDTO> batchGroupIdsSet, // 15ms
                                               Map<String, Pair<Set<Long>,Set<Long>>> doctorPatientKeyToSuspendNumberMap, Set<BatchQueryGroupDTO> otherGroupSet,
                                               Map<String, List<WorkOrderInfoRespDto>> workOrderBusinessMap, Map<Long, List<AdSubTaskRecord>> workOrderIdToSubTaskRecordMap) {
        log.info("处理中列表开始构造复诊提醒父子代办组s：{} batchGroupIdsSet：{}", s, batchGroupIdsSet);  /** 16:45:03.418  16:45:04.423	 */
        List<AdSubTaskRecord> list = workOrderIdToSubTaskRecordMap.get(s.getId());
        // 查询子代办(所有包括完成的)
//        List<AdSubTaskRecord> list = adSubTaskRecordService.list(Wrappers.<AdSubTaskRecord>lambdaQuery()
//                .eq(AdSubTaskRecord::getWorkOrderId, s.getId())
//                .eq(AdSubTaskRecord::getDelFlag, 0)
//                .ne(AdSubTaskRecord::getParentTaskId, 0)
//        );
        Map<String, List<WorkOrderInfoRespDto>> workOrderSubMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(list)) {
            //父代办
            HealthExtraInfo extraInfoDTO = parseExtraInfoJson(s.getExtraInfo());
            addBatchGroupParam(batchGroupIdsSet, extraInfoDTO.getUcDoctorId(), null, ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue());
            countSuspendMap(doctorPatientKeyToSuspendNumberMap, extraInfoDTO.getUcDoctorId(), null, s);
            String key = generateSuspendMapKey(extraInfoDTO.getUcDoctorId(), null);
            workOrderSubMap.computeIfAbsent(key, k -> new ArrayList<>()).add(s);

            //筛选未完成的子代办
            List<AdSubTaskRecord> showTaskRecordList = list.stream().filter(i -> !Objects.equals(i.getTaskStatus(), SubTaskStatusEnum.FINISHED_STR.getCode()) && !Objects.equals(i.getTaskStatus(), SubTaskStatusEnum.NO_EFFECT_STR.getCode())).collect(Collectors.toList());
            log.info("处理中列表构造复诊提醒筛选未完成子代办：{}", showTaskRecordList);  // 16:45:04.429
            //查询cure获取预约单
            List<Long> cureIds = new ArrayList<>();
            for (AdSubTaskRecord record : list) {
                if (StringUtils.isNotBlank(record.getBusinessId())) {
                    List<String> cureIdList = Arrays.asList(record.getBusinessId().split(","));
                    cureIds.add(Long.valueOf(cureIdList.get(0)));
                }
            }
            CureReserveOrderNewRequest cureReserveOrderNewRequest = new CureReserveOrderNewRequest().setIdList(cureIds.stream().distinct().collect(Collectors.toList()));
            List<CureReserveInfoResponse> cureList = cureFeignPlus.baseDetailList(cureReserveOrderNewRequest);
            if (CollectionUtils.isNotEmpty(cureList)) {
                Map<Long, CureReserveInfoResponse> cureMap = cureList.stream().collect(Collectors.toMap(CureReserveInfoResponse::getReserveId, v -> v));
                for (AdSubTaskRecord data : list) {

                    // 已完成的也要参与计算挂起个数  因为他可能还有别的处理中的工单  会一起展示该自动挂起的工单
                    CureReserveInfoResponse cureResponse = cureMap.get(Long.valueOf(Arrays.asList(data.getBusinessId().split(",")).get(0)));
                    if(Objects.isNull(cureResponse)){
                        continue;
                    }
                    countSuspendMap(doctorPatientKeyToSuspendNumberMap, cureResponse.getUcDoctorId(), cureResponse.getUcPatientId(), s);

                    if (showTaskRecordList.contains(data) && StringUtils.isNotBlank(data.getBusinessId())
                            && Objects.nonNull(cureMap.get(Long.valueOf(Arrays.asList(data.getBusinessId().split(",")).get(0))))) {
                        //子代办
                        addBatchGroupParam(batchGroupIdsSet, cureResponse.getUcDoctorId(), cureResponse.getUcPatientId(), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
                        addBatchGroupParam(otherGroupSet, cureResponse.getUcDoctorId(), cureResponse.getUcPatientId(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
                        addBatchGroupParam(otherGroupSet, cureResponse.getUcDoctorId(), cureResponse.getUcPatientId(), ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue());
                        String keySub = generateSuspendMapKey(cureResponse.getUcDoctorId(), cureResponse.getUcPatientId());
                        workOrderSubMap.computeIfAbsent(keySub, k -> new ArrayList<>()).add(s);
                    }
                }
            }
        }
        workOrderBusinessMap.putAll(workOrderSubMap);
        return CollectionUtils.isNotEmpty(list) ? list.size() : 0;
    }


    private WorkOrderInfoQueryReq buildWorkOrderInfoQueryReq(QueryWorkInfoPage request, DaDoctorAssistantVO daDoctorAssistant) {
        WorkOrderInfoQueryReq req = new WorkOrderInfoQueryReq();
        req.setBelongUserErpSn(daDoctorAssistant.getErpId());
        req.setState(WorkOrderStateTypeEnum.DOING.getCode());
        req.setType(WorkOrderType.DA_FOLLOW.getCode());
        req.setWorkOrderId(request.getWorkOrderId());
        req.setBusinessType(request.getBusinessType());
        req.setReminder(request.getReminder());
        req.setOrderByModifiedOn(YesNoEnum.NO.getValue());
        return req;
    }

    private void countSuspendMap(Map<String, Set<Long>> doctorPatiendKeyToSuspendNumberMap, HealthExtraInfo extraInfoDTO, WorkOrderInfoRespDto workOrderInfo) {
        if (workOrderInfo.getSuspendTag() != null && workOrderInfo.getSuspendTag() > 0) {
            // 获取key
            String key = generateSuspendMapKey(extraInfoDTO.getUcDoctorId(), extraInfoDTO.getUcPatientId());
            Set<Long> value = doctorPatiendKeyToSuspendNumberMap.get(key);
            if (CollectionUtil.isEmpty(value)) {
                value = new HashSet<>();
            }
            value.add(workOrderInfo.getId());
            doctorPatiendKeyToSuspendNumberMap.put(key, value);
        }
    }

    private void countSuspendMapV2(Map<String, Pair<Set<Long>, Set<Long>>> doctorPatientKeyToSuspendNumberMap, HealthExtraInfo extraInfoDTO, WorkOrderInfoRespDto workOrderInfo) {
        if (workOrderInfo.getSuspendTag() != null && workOrderInfo.getSuspendTag() > 0) {
            // 获取key
            String key = generateSuspendMapKey(extraInfoDTO.getUcDoctorId(), extraInfoDTO.getUcPatientId());
            Pair<Set<Long>, Set<Long>> value = doctorPatientKeyToSuspendNumberMap.get(key);
            Set<Long> suspendManual;
            Set<Long> suspendAuto;

            if (value == null) {
                suspendManual = new HashSet<>();
                suspendAuto = new HashSet<>();
            } else {
                suspendManual = value.getKey();
                suspendAuto = value.getValue();
            }

            if (SuspendTagEnum.MANUAL_SUSPEND.getCode().equals(workOrderInfo.getSuspendTag())) {
                suspendManual.add(workOrderInfo.getId());
            } else if (SuspendTagEnum.AUTO_SUSPEND.getCode().equals(workOrderInfo.getSuspendTag())) {
                suspendAuto.add(workOrderInfo.getId());
            }

            doctorPatientKeyToSuspendNumberMap.put(key, Pair.of(suspendManual, suspendAuto));
        }
    }

    private String generateSuspendMapKey(Long ucDoctorId, Long ucPatientId) {
        return (ucDoctorId == null ? "" : String.valueOf(ucDoctorId)) + "_" + (ucPatientId == null ? "" : String.valueOf(ucPatientId));
    }

    private List<WaitingForAllotWorkOrderVO> getWaitingForAllotWorkOrderVoList(Long ucUserId, String erpId) {
        String erpIdKey = RedisKeyGenerator.genDoctorAssistantWaitingForAllotKey(erpId);
        List<Object> workOrderIdObjList = redisTemplate.opsForList().range(erpIdKey, 0, -1);
        log.info("erpId为：{}的缓存池中工单id集合为：{}", erpId, workOrderIdObjList);
        if (CollUtil.isEmpty(workOrderIdObjList)) {
            return Collections.emptyList();
        }
        Set<Long> workOrderIdSet = workOrderIdObjList.stream().map(obj -> ((Integer) obj).longValue()).collect(Collectors.toSet());
        QueryWorkOrderListReq req = new QueryWorkOrderListReq();
        req.setState(WorkOrderStateTypeEnum.TO_BE_ALLOCATE.getCode());
        req.setIds(workOrderIdSet);
        List<WorkOrderInfoResp> respList = workOrderCenterFeignPlus.queryList(req);
        if (CollUtil.isEmpty(respList)) {
            return Collections.emptyList();
        }

        Map<String, Integer> activityFlagMap = getActivityFlagMapV2(respList);
        List<WaitingForAllotWorkOrderVO> list = new ArrayList<>();

        List<DaDoctorPatientRelationEntity> relationList = daDoctorPatientRelationService.getRelationEntityListByUcUserIdList(Collections.singletonList(ucUserId));

        List<Long> workOrderIdList = respList.stream().map(WorkOrderInfoResp::getId).collect(Collectors.toList());
        List<Long> patientReplyWorkOrderIdList = daPatientReplyWorkOrderRelationService.queryPatientReplyByWorkOrderIdList(workOrderIdList);

        respList.forEach(workOrder -> {
            WaitingForAllotWorkOrderVO vo = new WaitingForAllotWorkOrderVO();
            vo.setWorkOrderId(String.valueOf(workOrder.getId()));
            vo.setCreateAt(Date.from(workOrder.getCreatedOn().atZone(ZoneId.systemDefault()).toInstant()));
            vo.setAllocatedNum(workOrder.getAllocatedNum());
            vo.setStateTag(workOrder.getStateTag());
            HealthExtraInfo extraInfoDTO = parseExtraInfoJson(workOrder.getExtraInfo());
            vo.setPatientName(extraInfoDTO.getUcPatientName());
            vo.setUcPatientId(extraInfoDTO.getUcPatientId());
            vo.setDoctorName(extraInfoDTO.getUcDoctorName());
            vo.setUcDoctorId(extraInfoDTO.getUcDoctorId());
            vo.setAssistantPatientGroupId(extraInfoDTO.getAssistantPatientGroupId());
            vo.setDoctorPatientGroupId(extraInfoDTO.getDoctorPatientGroupId());
            vo.setWorkOrderName(workOrder.getTitle());
            vo.setWorkOrderType(workOrder.getBusinessType());
            vo.setWorkOrderTypeDesc(getWorkOrderTypeDesc(workOrder.getBusinessType(), extraInfoDTO));
            vo.setPriority(workOrder.getPriority());
            vo.setTransferFlag(extraInfoDTO.getTransferFlag());
            vo.setBeRemindedType(extraInfoDTO.getReminderType());
            vo.setReminder(extraInfoDTO.getReminder());
            String serialNumber = extraInfoDTO.getSerialNumber();
            if (StringUtils.isNotEmpty(serialNumber)) {
                vo.setSerialNumber(extraInfoDTO.getSerialNumber());
                vo.setActivityFlag(PrescriptionConstant.PRES_ACTIVITY_NOT_EXIST);
                Integer activityFlag = activityFlagMap.get(serialNumber);
                if (Objects.nonNull(activityFlag)) {
                    vo.setActivityFlag(activityFlag);
                }
            }
            vo.setHeardUrl(extraInfoDTO.getIcon());
            vo.setPriority(workOrder.getPriority());
            vo.setWorkOrderTask(extraInfoDTO.getWorkOrderTask());
            vo.setReserveSn(extraInfoDTO.getOrderNumber());
            vo.setAllotTimeFlag(workOrder.getAllocatedNum() > 1 ? YesNoEnum.YES.getValue() : YesNoEnum.NO.getValue());
            vo.setRelationFlag(checkIsHaveRelation(relationList, extraInfoDTO));
            vo.setPatientReplyFlag(patientReplyWorkOrderIdList.contains(workOrder.getId()) ? YesNoEnum.YES.getValue() : YesNoEnum.NO.getValue());
            list.add(vo);
        });
        return list;
    }

    private Integer checkIsHaveRelation(List<DaDoctorPatientRelationEntity> relationList, HealthExtraInfo extraInfoDTO) {
        return relationList.stream().anyMatch(item -> Objects.equals(item.getUcDoctorId(), extraInfoDTO.getUcDoctorId())
                && Objects.equals(item.getUcPatientId(), extraInfoDTO.getUcPatientId()))
                ? YesNoEnum.YES.getValue() : YesNoEnum.NO.getValue();
    }

    private ListWorkOrderVO getCurrentPendingWorkOrderVO(Long letaoUserId) {
        QueryWorkOrderListReq req = new QueryWorkOrderListReq();
        req.setState(WorkOrderStateTypeEnum.PENDING.getCode());
        req.setBelongUserId(letaoUserId);
        req.setLimit(1);
        List<WorkOrderInfoResp> respList = workOrderCenterFeignPlus.queryList(req);
        ListWorkOrderVO vo = new ListWorkOrderVO();
        if (CollUtil.isEmpty(respList)) {
            return null;
        }
        Map<String, Integer> activityFlagMap = getActivityFlagMapV2(respList);
        WorkOrderInfoResp workOrder = respList.get(0);
        vo.setWorkOrderId(String.valueOf(workOrder.getId()));
        vo.setCreateAt(Date.from(workOrder.getCreatedOn().atZone(ZoneId.systemDefault()).toInstant()));
        vo.setAllocatedNum(workOrder.getAllocatedNum());
        vo.setStateTag(workOrder.getStateTag());
        HealthExtraInfo extraInfoDTO = parseExtraInfoJson(workOrder.getExtraInfo());
        vo.setPatientName(extraInfoDTO.getUcPatientName());
        vo.setUcPatientId(extraInfoDTO.getUcPatientId());
        vo.setDoctorName(extraInfoDTO.getUcDoctorName());
        vo.setUcDoctorId(extraInfoDTO.getUcDoctorId());
        vo.setAssistantPatientGroupId(extraInfoDTO.getAssistantPatientGroupId());
        vo.setDoctorPatientGroupId(extraInfoDTO.getDoctorPatientGroupId());
        vo.setWorkOrderName(workOrder.getTitle());
        vo.setWorkOrderType(workOrder.getBusinessType());
        vo.setWorkOrderTypeDesc(getWorkOrderTypeDesc(workOrder.getBusinessType(), extraInfoDTO));
        vo.setPriority(workOrder.getPriority());
        vo.setTransferFlag(extraInfoDTO.getTransferFlag());
        vo.setBeRemindedType(extraInfoDTO.getReminderType());
        vo.setReminder(extraInfoDTO.getReminder());
        String serialNumber = extraInfoDTO.getSerialNumber();
        if (StringUtils.isNotEmpty(serialNumber)) {
            vo.setSerialNumber(extraInfoDTO.getSerialNumber());
            vo.setActivityFlag(PrescriptionConstant.PRES_ACTIVITY_NOT_EXIST);
            Integer activityFlag = activityFlagMap.get(serialNumber);
            if (Objects.nonNull(activityFlag)) {
                vo.setActivityFlag(activityFlag);
            }
        }
        vo.setHeardUrl(extraInfoDTO.getIcon());
        vo.setPriority(workOrder.getPriority());
        vo.setWorkOrderTask(extraInfoDTO.getWorkOrderTask());
        vo.setReserveSn(extraInfoDTO.getOrderNumber());
        return vo;
    }

    public Map<String, Integer> getActivityFlagMapV2(List<WorkOrderInfoResp> workOrderInfos) {
        Map<String, Integer> activityFlagMap = new HashMap();
        if (CollectionUtils.isNotEmpty(workOrderInfos)) {
            Set<String> serialNumbers = new HashSet<>();
            workOrderInfos.stream().forEach(s -> {
                HealthExtraInfo extraInfo = parseExtraInfoJson(s.getExtraInfo());
                String serialNumber = extraInfo.getSerialNumber();
                if (StringUtils.isNotEmpty(serialNumber)) {
                    serialNumbers.add(serialNumber);
                }
            });
            if (CollectionUtils.isNotEmpty(serialNumbers)) {
                try {
                    log.info("根据处方笺编号获取处方活动标签【批量】:{}",JSONObject.toJSONString(Lists.newArrayList(serialNumbers)));
                    activityFlagMap = recomRemoteFeignClient.getPresNoteIfExistActivity(Lists.newArrayList(serialNumbers));
                }catch (Exception e){
                    log.error("根据处方笺编号获取处方活动标签【批量】error:{}",e.getMessage());
                }
            }
        }
        return activityFlagMap;
    }

    @Override
    public void workOrderPreAllotToPool(AllotDoctorAssistantWorkOrderBO bo, AllotDoctorAssistantWorkOrderTypeBO allotBo) {
        if (CollUtil.isEmpty(allotBo.getAllotWorkOrderList()) || Objects.equals(allotBo.getAllotEndFlag(), Boolean.TRUE)) {
            return;
        }
        List<AllotWorkOrderBO> workOrderList = allotBo.getAllotWorkOrderList();
        List<AllotDoctorAssistantBO> doctorAssistantList = allotBo.getOnDutyDoctorAssistantList();
        List<DaDoctorPatientRelationEntity> relationList = allotBo.getRelationEntityList();
        Set<Long> set = bo.getHavePreAllotWorkIdSet();
        Boolean existRelationFlag = allotBo.getExistRelationFlag();
        for (AllotWorkOrderBO workOrder : workOrderList) {
            if (set.contains(workOrder.getWorkOrderId())) {
                continue;
            }

            set.add(workOrder.getWorkOrderId());
            if (Objects.equals(allotBo.getAllotEndFlag(), Boolean.TRUE)) {
                break;
            }

            // 判断工单上次处理人是否存在
            AllotDoctorAssistantBO preDealDoctorAssistant = doctorAssistantList.stream().filter(item -> Objects.equals(workOrder.getPreAllotDoctorAssistantLetaoUserId(), item.getLetaoUserId())).findFirst().orElse(null);
            // 如果上次处理人在线 且（是转交工单 或者 不是未处理/未处理未完成工单）
            if (preDealDoctorAssistant != null &&
                    (!(Objects.equals(workOrder.getAllocateTag(), com.drstrong.health.common.constant.WorkOrderConstant.ALLOCATE_TAG_NOT_DEAL)
                            || Objects.equals(workOrder.getAllocateTag(), com.drstrong.health.common.constant.WorkOrderConstant.ALLOCATE_TAG_DEAL_NOT_COMMUNICATE)))) {
                grantToDoctorAssistant(workOrder, preDealDoctorAssistant, bo.getOnDutyDoctorAssistantBufferPool(), allotBo.getWorkOrderBufferPoolThresholdValue());
                checkAndDealAllotIsEnd(allotBo);
                continue;
            }

            if (Objects.equals(existRelationFlag, Boolean.TRUE)) {
                // 判断关联关系是否存在
                DaDoctorPatientRelationEntity relationEntity = relationList.stream().filter(item -> Objects.equals(workOrder.getUcDoctorId(), item.getUcDoctorId()) && Objects.equals(workOrder.getUcPatientId(), item.getUcPatientId())).findFirst().orElse(null);
                if (relationEntity != null) {
                    AllotDoctorAssistantBO relationDoctorAssistant = doctorAssistantList.stream().filter(item -> Objects.equals(relationEntity.getDoctorAssistantLetaoUserId(), item.getLetaoUserId())).findFirst().orElse(null);
                    assert relationDoctorAssistant != null;
                    grantToDoctorAssistant(workOrder, relationDoctorAssistant, bo.getOnDutyDoctorAssistantBufferPool(), allotBo.getWorkOrderBufferPoolThresholdValue());
                    checkAndDealAllotIsEnd(allotBo);
                    continue;
                }
            }
            grantToDoctorAssistantBySequence(workOrder, bo.getOnDutyDoctorAssistantBufferPool(), allotBo);
            checkAndDealAllotIsEnd(allotBo);
        }
    }

    private void checkAndDealAllotIsEnd(AllotDoctorAssistantWorkOrderTypeBO allotBo) {
        List<AllotDoctorAssistantBO> allOnDutyDoctorAssistantList = allotBo.getOnDutyDoctorAssistantList();
        Boolean flag = allOnDutyDoctorAssistantList.stream().allMatch(doctorAssistant -> Objects.equals(doctorAssistant.getCanPushPoolFlag(), Boolean.FALSE));
        allotBo.setAllotEndFlag(flag);
    }

    private void grantToDoctorAssistantBySequence(AllotWorkOrderBO workOrder, Map<String, List<AllotWorkOrderBO>> onDutyDoctorAssistantBufferPool, AllotDoctorAssistantWorkOrderTypeBO allotBo) {
        List<AllotDoctorAssistantBO> onDutyDoctorAssistantList = allotBo.getOnDutyDoctorAssistantList();
        AllotDoctorAssistantBO doctorAssistant = onDutyDoctorAssistantList.get(allotBo.getAllotIndex());

        if (Objects.equals(Boolean.TRUE, doctorAssistant.getCanPushPoolFlag())) {
            List<AllotWorkOrderBO> boList = onDutyDoctorAssistantBufferPool.get(doctorAssistant.getErpId());
            boList.add(workOrder);
            allotBo.indexDeal();
            if (boList.size() >= allotBo.getWorkOrderBufferPoolThresholdValue()) {
                doctorAssistant.setCanPushPoolFlag(Boolean.FALSE);
            }
            return;
        }

        allotBo.indexDeal();
        grantToDoctorAssistantBySequence(workOrder, onDutyDoctorAssistantBufferPool, allotBo);
    }

    private void grantToDoctorAssistant(AllotWorkOrderBO workOrder, AllotDoctorAssistantBO doctorAssistant, Map<String, List<AllotWorkOrderBO>> onDutyDoctorAssistantBufferPool, Integer workOrderBufferPoolThresholdValue) {
        if (Objects.equals(Boolean.TRUE, doctorAssistant.getCanPushPoolFlag())) {
            List<AllotWorkOrderBO> boList = onDutyDoctorAssistantBufferPool.get(doctorAssistant.getErpId());
            if (boList.size() < workOrderBufferPoolThresholdValue) {
                boList.add(workOrder);
            } else {
                doctorAssistant.setCanPushPoolFlag(Boolean.FALSE);
            }
        }
    }

    /**
     * @title 构建并发送回滚待处理工单MQ
     * @description
     * @author liping
     * @create 2023/11/28
     * @version 1.0
     * @param[1] allocateTime
     * @param[2] dto
     */
    private void buildAndSendRollbackPendingWorkOrderMqMsg(LocalDateTime allocateTime, DistributeSaveDTO dto) {
        RollbackPendingWorkOrderMqMsg msg = new RollbackPendingWorkOrderMqMsg();
        msg.setWorkOrderId(dto.getWorkOrderId());
        msg.setAllocateTime(DateUtil.localDateTimeFormatterToDate(allocateTime));
        msg.setDoctorAssistantErpId(dto.getBelongUserErpSn());
        mqMessageHandler.sendSelfDefineDelayMsg(rollbackPendingWorkorderTopic, null, rollbackPendingWorkorderDelaySeconds, msg);
    }

    /**
     * @title 保存分配结果
     * @description
     * @author liping
     * @create 2023/11/28
     * @version 1.0
     * @param[1] list
     * @return JSONObject
     */
    private JSONObject saveAllotResult(List<DistributeSaveDTO> list) {
        DistributeSaveReq req = new DistributeSaveReq();
        req.setRequestId(IdWorker.getId());
        req.setTenantId(TenantIdEnum.STRONG_HEALTH.getCode());
        req.setEventName(WorkOrderCenterEventTypeEnum.DISTRIBUTE_SAVE_EVENT.getValue());
        req.setDistributeSaveList(list);
        JSONObject jsonObject = workOrderCenterFeignClient.sendEventHandle((JSONObject) JSONObject.toJSON(req));
        return jsonObject;
    }

    @Override
    public void saveSinglePreAllot(DistributeSaveDTO dto) {
        JSONObject jsonObject = saveAllotResult(Collections.singletonList(dto));
        log.info("工单分配请求结果：{}", jsonObject);

        if (jsonObject.getString("data") == null) {
            log.info("工单分配请求结束，中台返回data为null");
            return;
        }

        LocalDateTime allocateTime = DateUtil.dateFormatter(jsonObject.getString("data"));
        buildAndSendRollbackPendingWorkOrderMqMsg(allocateTime, dto);
    }

    /**
     * 发送mq处理健管待分配列表
     * @param bo
     */
    @Override
    public void dealWorkOrderBufferPool(AllotDoctorAssistantWorkOrderBO bo) {
        DaWorkOrderPoolDealMqMsg msg = new DaWorkOrderPoolDealMqMsg();
        if (CollUtil.isNotEmpty(bo.getOnDutyDoctorAssistantBufferPool())) {
            Map<String, List<Long>> convertedMap = bo.getOnDutyDoctorAssistantBufferPool().entrySet().stream()
                    .collect(Collectors.toMap(
                            Map.Entry::getKey,
                            entry -> entry.getValue().stream()
                                    .map(AllotWorkOrderBO::getWorkOrderId)
                                    .collect(Collectors.toList())
                    ));
            msg.setOnDutyDoctorAssistantBufferPool(convertedMap);
        }
        mqMessageHandler.sendMsg(dealWaitingForWorkorderTopic, null, msg);
    }

    @Override
    public Result<GroupChatIdVO> handelWorkOrderV2(HandleOrderV2Request request, Long userId) {
        log.info("健管开始处理");
        Ensure.that(request.getWorkOrderId()).isNotNull().orThrowBusinessException(BizCodeEnum.REQUEST_CAN_NOT_BLANK);
        GroupChatIdVO chatIdVO = new GroupChatIdVO();
        WorkOrderBaseRequest req = new WorkOrderBaseRequest();
        req.setRequestId(IdWorker.getId());
        req.setEventName(WorkOrderCenterEventTypeEnum.DEAL_EVENT.getValue());
        req.setWorkOrderId(request.getWorkOrderId());
        WorkOrderInfoResp workOrder = workOrderCenterFeignPlus.queryById(request.getWorkOrderId());
        if (null == workOrder) {
            return Result.failed(BizCodeEnum.DA_WORK_ORDER_NOT_EXIST.getMessage());
        }
        List<Integer> concurrencyState = Arrays.asList(
                WorkOrderState.DOING.getCode(), WorkOrderState.INVALID.getCode(),
                WorkOrderState.FINISHED.getCode(), WorkOrderState.EXPIRED.getCode()
        );

        List<Integer> autoCompleteList = Arrays.asList(StateTagEnum.AUTO_COMPLETE.getCode(), StateTagEnum.AUTO_COMPLETE_WITH_TRACE.getCode());
         if (WorkOrderState.FINISHED.getCode().equals(workOrder.getState()) && autoCompleteList.contains(workOrder.getStateTag())) {
            String msg = "patientName患者与doctorName医生的workOrderName工单达成自动完成条件，已关闭不再分配。";
            HealthExtraInfo extraInfoDTO = parseExtraInfoJson(workOrder.getExtraInfo());
            msg = msg.replace("patientName", extraInfoDTO.getUcPatientName()).replace("doctorName", extraInfoDTO.getUcDoctorName());
            String workOrderName = WorkOrderBusinessTypeEnum.getNameByCode(workOrder.getBusinessType());
            msg = msg.replace("workOrderName", workOrderName);
            return Result.of(null, ResultStatus.FAIL.getCode(),msg, false);
        }
        if (concurrencyState.contains(workOrder.getState())) {
            return Result.failed("工单状态已变更，无法处理");
        }
        //查询是否复诊提醒工单
        if (WorkOrderBusinessTypeEnum.FOLLOWUP_REMINDER.getCode().equals(workOrder.getBusinessType()) && WorkOrderType.DA_FOLLOW.getCode().equals(workOrder.getType())) {
            log.info("健管开始处理-当前工单为复诊提醒工单1002-BD工单ID:{}",workOrder.getParentId());
            if (Objects.nonNull(workOrder.getParentId())) {
                WorkOrderInfoRespDto bdWorkOrder = workOrderCenterFeignPlus.queryWorkOrderById(workOrder.getParentId());
                log.info("健管开始处理-当前工单为复诊提醒工单对应BD工单信息:{}", JSON.toJSONString(bdWorkOrder));
                if (Objects.nonNull(bdWorkOrder)) {
                    //获取未完成的子待办
                    LambdaQueryWrapper<AdSubTaskRecord> lambdaQueryWrapper = new LambdaQueryWrapper<>();
                    lambdaQueryWrapper.eq(AdSubTaskRecord::getWorkOrderId,bdWorkOrder.getId());
                    lambdaQueryWrapper.in(AdSubTaskRecord::getTaskStatus,Arrays.asList(SubTaskStatusEnum.NOT_STR.getCode(),SubTaskStatusEnum.DOING_STR.getCode()));
                    lambdaQueryWrapper.eq(AdSubTaskRecord::getDelFlag,DelFlagEnum.NO.getValue());
                    List<AdSubTaskRecord> list = adSubTaskRecordService.list(lambdaQueryWrapper);
                    log.info("健管开始处理-复诊提醒工单对应子待办{}", JSON.toJSONString(list));
                    dealSubTaskStatus(list,SubTaskStatusEnum.NO_EFFECT_STR.getCode(),FollowRemindSubOrderlogEnum.SUB_DOCTOR_INVALID_JG_DEAL.getType());
                }
            }
        }

        // 健管处理
        Result<DaDoctorAssistantVO> result = daDoctorAssistantFacade.selectByUcUserId(userId);
        DaDoctorAssistantVO daDoctorAssistant = result.getData();

        HealthExtraInfo extraInfoDTO = parseExtraInfoJson(workOrder.getExtraInfo());
        log.info("工单处理,ucPatientId:{},ucDoctorId:{}", extraInfoDTO.getUcPatientId(), extraInfoDTO.getUcDoctorId());
        if (!Objects.equals(daDoctorAssistant.getErpId(), extraInfoDTO.getErpSn()) || Objects.equals(workOrder.getState(), WorkOrderStateTypeEnum.TO_BE_ALLOCATE.getCode())) {
            String serviceUser = ObjectUtil.notEqual(workOrder.getBusinessType(), WorkOrderBusinessTypeEnum.BD_ASSISTANT) &&
                    ObjectUtil.notEqual(workOrder.getBusinessType(), WorkOrderBusinessTypeEnum.DOCTOR_PRIVATE_CHAT.getCode()) ?
                    String.format(com.drstrong.health.common.constant.WorkOrderConstant.DOCTOR_NAME_TYPE, extraInfoDTO.getUcDoctorName()) : String.format(com.drstrong.health.common.constant.WorkOrderConstant.PATIENT_NAME_TYPE, extraInfoDTO.getUcPatientName());
            chatIdVO.setTipMessage(String.format(com.drstrong.health.common.constant.WorkOrderConstant.DEAL_ROLLBACK_TIP_MESSAGE, serviceUser, WorkOrderBusinessTypeEnum.getNameByCode(workOrder.getBusinessType())));
            return Result.success(chatIdVO);
        }

        Integer groupType = ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue();
        String groupId = "";
        if (Objects.equals(WorkOrderBusinessType.GUIDE_CONSULT.getCode(), workOrder.getBusinessType())
                || Objects.equals(WorkOrderBusinessType.REQUIREMENT_TRACKING.getCode(), workOrder.getBusinessType())) {
            groupType = ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue();
        } else if (Objects.equals(WorkOrderBusinessType.BD_ASSISTANT.getCode(), workOrder.getBusinessType())
                || Objects.equals(WorkOrderBusinessType.DOCTOR_PRIVATE_CHAT.getCode(), workOrder.getBusinessType())
                || Objects.equals(WorkOrderBusinessType.FOLLOWUP_REMINDER.getCode(), workOrder.getBusinessType())
                || Objects.equals(WorkOrderBusinessType.DOCTOR_REGISTER.getCode(), workOrder.getBusinessType())) {
            extraInfoDTO.setUcPatientId(null);
            groupType = ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue();
        }
        //查询群id
        CommonResponse<PatientGroupChatIdDTO> groupChatIdResp = imServiceApi.getPatientGroupChatIdByGroupType(extraInfoDTO.getUcPatientId(), extraInfoDTO.getUcDoctorId(), groupType);
        log.info("群聊信息：{}", groupChatIdResp);
        if (Objects.equals(WorkOrderBusinessType.GUIDE_CONSULT.getCode(), workOrder.getBusinessType())
                || Objects.equals(WorkOrderBusinessType.REQUIREMENT_TRACKING.getCode(), workOrder.getBusinessType())) {
            groupId = Optional.ofNullable(groupChatIdResp).map(g -> g.getData()).map(group -> group.getGuideConsultGroupId()).orElse(StringUtils.EMPTY);
            chatIdVO.setGuideConsultGroupId(groupId);
        } else if (Objects.equals(WorkOrderBusinessType.DOCTOR_PRIVATE_CHAT.getCode(), workOrder.getBusinessType())
                || Objects.equals(WorkOrderBusinessType.BD_ASSISTANT.getCode(), workOrder.getBusinessType())
                || Objects.equals(WorkOrderBusinessType.FOLLOWUP_REMINDER.getCode(),workOrder.getBusinessType())
                || Objects.equals(WorkOrderBusinessType.DOCTOR_REGISTER.getCode(), workOrder.getBusinessType())
        ) {
            groupId = Optional.ofNullable(groupChatIdResp).map(g -> g.getData()).map(group -> group.getDoctorGroupId()).orElse(StringUtils.EMPTY);
            chatIdVO.setDoctorDaGroupId(groupId);
        } else {
            groupId = Optional.ofNullable(groupChatIdResp).map(g -> g.getData()).map(group -> group.getGroupId()).orElse(StringUtils.EMPTY);
            chatIdVO.setGroupId(groupId);
        }
        if (StringUtils.isEmpty(groupId)) {
            // 过期当前工单
            sendExpireEvent(request.getWorkOrderId());
            // 从缓存池获取一条新工单
            this.getOneWorkOrder();
            return Result.failed("医患关系不存在无法处理，请手动刷新系统会关闭该工单");
        }
        JSONObject jsonObject = workOrderCenterFeignClient.sendEventHandle(convertJsonObject(req));
        log.info("工单处理请求结果 jsonObject:{}", jsonObject);
        String gId = Optional.ofNullable(groupChatIdResp).map(g -> g.getData()).map(group -> group.getGroupId()).orElse(StringUtils.EMPTY);
        exitGroupService.initSatisfactionEvaluation(gId, extraInfoDTO.getUcPatientId());

        RollbackDoingWorkOrderMqMsg msg = new RollbackDoingWorkOrderMqMsg();
        msg.setWorkOrderId(request.getWorkOrderId());
        JSONObject dataObject = jsonObject.getJSONObject("data");
        DealEventRespDto dealEventRespDto = JSON.toJavaObject(dataObject, DealEventRespDto.class);
        msg.setDealTime(DateUtil.localDateTimeFormatterToDate(dealEventRespDto.getDealTime()));
        msg.setDoctorAssistantErpId(extraInfoDTO.getErpSn());
        mqMessageHandler.sendSelfDefineDelayMsg(rollbackDoingWorkorderTopic, null, rollbackDoingWorkorderDelaySeconds, msg);

        DoctorAssistantAndDoctorPatientRelationDealDTO dto = new DoctorAssistantAndDoctorPatientRelationDealDTO();
        Long letaoUserId = leTaoOrgCenterFeignPlus.getLetaoUserIdByErpId(daDoctorAssistant.getErpId());
        dto.setDoctorAssistantUcUserId(userId);
        dto.setDoctorAssistantLetaoUserId(letaoUserId);
        dto.setUcDoctorId(extraInfoDTO.getUcDoctorId());
        dto.setUcPatientId(extraInfoDTO.getUcPatientId());
        daDoctorPatientRelationService.checkAndAddRelation(dto);

        daDoctorAssistantService.doctorAssistantUntreatedNote(daDoctorAssistant.getErpId(), WorkOrderOperateTypeEnum.DEAL.getCode());

        try {
            if (Objects.equals(workOrder.getBusinessType(), WorkOrderBusinessTypeEnum.WATI_REPLY_PATIENT.getCode())) {
                log.info("处理私聊工单标记，工单相关信息：{}", workOrder);
                this.updatePrivateChatWorkOrderFlag(extraInfoDTO.getUcDoctorId(), extraInfoDTO.getUcPatientId(), userId);
            }
        } catch (Exception e) {
            log.warn("私聊工单标记处理失败，工单相关信息：{}", workOrder);
        }


        // 在线则触发处理分配工单
        if (Objects.equals(daDoctorAssistant.getShiftStatus(), ShiftStatusEnum.ON_DUTY.getValue())) {
            sendAllocateOneWorkOrderMq(daDoctorAssistant.getErpId(), daDoctorAssistant.getRealName());
        } else {
            trimAllotWorkOrderListByErpId(daDoctorAssistant.getErpId());
        }

        // 触发回滚工单
        RollbackOneWorkOrderMqMsg rollbackOneWorkOrderMqMsg = new RollbackOneWorkOrderMqMsg();
        rollbackOneWorkOrderMqMsg.setWorkOrderId(request.getWorkOrderId());
        rollbackOneWorkOrderMqMsg.setUcUserId(daDoctorAssistant.getUcUserId());
        rollbackOneWorkOrderMqMsg.setErpId(daDoctorAssistant.getErpId());
        mqMessageHandler.sendMsg(rollbackOneWorkorderTopic, null, rollbackOneWorkOrderMqMsg);

        // 如果是复诊提醒类型的工单  则自动挂起
        List<Integer> aotuSuspendWorkOrderBusinessTypeList = new ArrayList<>();
        String[] split = aotuSuspendWorkOrderBusinessTypes.split(",");
        for (String s : split) {
            aotuSuspendWorkOrderBusinessTypeList.add(Integer.valueOf(s));
        }
        if (aotuSuspendWorkOrderBusinessTypeList.contains((workOrder.getBusinessType()))) {
        // if (Objects.equals(workOrder.getBusinessType(), WorkOrderBusinessTypeEnum.FOLLOWUP_REMINDER.getCode())) {
            log.info("系统自动挂起复诊提醒工单，workOrderId={}", workOrder.getId());
            SuspendRequest suspendRequest = new SuspendRequest();
            suspendRequest.setWorkOrderIds(Arrays.asList(workOrder.getId()));
            suspendRequest.setOperationDetail("系统自动挂起工单");
            suspendRequest.setOperateAction(OperateActionEnum.AUTO_SUSPEND.getCode());
            suspendRequest.setOperationName("系统");
            suspendRequest.setSuspendTag(SuspendRequest.SUSPEND_TAG_AUTO);
            suspendWorkOrder(suspendRequest);
        }
        if (workOrder.getBusinessType().equals(WorkOrderBusinessTypeEnum.GUIDE_CONSULT.getCode())
                || workOrder.getBusinessType().equals(WorkOrderBusinessTypeEnum.FOLLOWING_FEEDBACK.getCode())) {
            //导诊工单 - 清除导诊小结弹窗标识
            MedicalGuideRecordEntity medicalGuideRecordEntity = medicalGuideRecordService.getByWorkOrderId(workOrder.getId());
            if (Objects.nonNull(medicalGuideRecordEntity) && StrUtil.isNotEmpty(medicalGuideRecordEntity.getSummaryId()) && medicalGuideRecordEntity.getInformFlag() == 1) {
                medicalGuideRecordEntity.setInformFlag(0);
                medicalGuideRecordService.updateById(medicalGuideRecordEntity);
            }
        }
        if (workOrder.getAllocatedNum() > 0 && (workOrder.getBusinessType().equals(WorkOrderBusinessTypeEnum.GUIDE_CONSULT.getCode()) || workOrder.getBusinessType().equals(WorkOrderBusinessTypeEnum.REQUIREMENT_TRACKING.getCode()))) {
            HealthExtraInfo info = JSON.parseObject(workOrder.getExtraInfo(), HealthExtraInfo.class);
            MedicalGuideRecordEntity medicalGuideRecordEntity = medicalGuideRecordService.getByUcPatientId(info.getUcPatientId());
            if (Objects.nonNull(medicalGuideRecordEntity) && medicalGuideRecordEntity.getUcDoctorId() > 0L) {
                //健管加入三方群
                PatientGroupChatIdDTO patientGroupChatIdDTO = imServiceApi.getPatientGroupChatId(medicalGuideRecordEntity.getUcPatientId(), medicalGuideRecordEntity.getUcDoctorId()).getData();
                if (ObjectUtil.isNotNull(patientGroupChatIdDTO)) {
                    DaDoctorAssistantVO daDoctorAssistantVO = daDoctorAssistantFacade.selectByUcUserId(userId).getData();
                    DaJoinGroupDTO daJoinGroupDTO = new DaJoinGroupDTO().setGroupId(patientGroupChatIdDTO.getGroupId()).setUcUserId(daDoctorAssistantVO.getUcUserId()).setUsername(daDoctorAssistantVO.getRealName()).setHeadUrl(defaultDaHeadUrl);
                    imServiceApi.joinAndGetMemberInfo(daJoinGroupDTO);
                }
            }
        }

        joinGroup(workOrder, userId);

        //记录工单回滚时间缓存,默认缓存2天
        String daWorkRollbackInfoKey = RedisConstant.getDaWorkRollbackInfoKey(daDoctorAssistant.getErpId(), request.getWorkOrderId());
        WorkOrderRollBackInfoBO workOrderRollBackInfoBO = new WorkOrderRollBackInfoBO();
        workOrderRollBackInfoBO.setGroupId(groupId);
        workOrderRollBackInfoBO.setRollbackTime(cn.hutool.core.date.DateUtil.offsetSecond(new Date(), rollbackDoingWorkorderDelaySeconds.intValue()).toJdkDate());
        workOrderRollBackInfoBO.setWorkOrderId(request.getWorkOrderId());
        redisTemplate.opsForValue().set(daWorkRollbackInfoKey, JSON.toJSONString(workOrderRollBackInfoBO), 3600 * 48, TimeUnit.SECONDS);

        return Result.success(chatIdVO);
    }

    private HospitalFlagVO handHospitalFlag(String extraInfoJson, Integer bussinessType) {
        HospitalFlagVO hospitalFlagVO = new HospitalFlagVO();
        HealthExtraInfo extraInfoDto = parseExtraInfoJson(extraInfoJson);
        if (Objects.equals(WorkOrderBusinessType.BD_ASSISTANT.getCode(), bussinessType)
                || Objects.equals(WorkOrderBusinessType.DOCTOR_PRIVATE_CHAT.getCode(), bussinessType)
                || Objects.equals(WorkOrderBusinessType.DOCTOR_REGISTER.getCode(), bussinessType
        )) {
            extraInfoDto.setUcPatientId(null);
        }
        // 获取组织机构id
        DoctorVO doctorVO = doctorFeignPlus.selectByUcUserId(extraInfoDto.getUcDoctorId());
        if (Objects.nonNull(doctorVO) && Objects.nonNull(doctorVO.getHospitalId())) {
            hospitalFlagVO.setOrgId(getOrgId(doctorVO.getHospitalId()));
        }
        hospitalFlagVO.setInsideHospitalFlag(getDoctorHospitalPushStatus(extraInfoDto.getUcPatientId(), extraInfoDto.getUcDoctorId()));
        hospitalFlagVO.setFollowUpOrderFlag(WorkOrderBusinessType.HOSPITAL_FOLLOW_UP.getCode().equals(bussinessType));
        hospitalFlagVO.setPatientPlanDetailId(extraInfoDto.getFollowupPlanDetailId());
        hospitalFlagVO.setPatientPlanId(extraInfoDto.getPatientPlanId());
        hospitalFlagVO.setUcPatientId(extraInfoDto.getUcPatientId());
        hospitalFlagVO.setFollowupPlanId(extraInfoDto.getFollowupPlanId());
        return hospitalFlagVO;
    }

    private Boolean getDoctorHospitalPushStatus(Long ucPatientId, Long ucDoctorId) {
        if (Objects.isNull(ucPatientId) || Objects.isNull(ucDoctorId)) {
            return false;
        }
        // 获取医院对接信息
        return doctorFeignPlus.queryHospitalPushFollowup(ucDoctorId);
    }

    private void dealSubTaskStatus(List<AdSubTaskRecord> list,Integer status,Integer type) {
        if (CollectionUtils.isNotEmpty(list)) {
            List<AdSubTaskRecordLog> adSubTaskRecordLogs = new ArrayList<>();
            LocalDateTime localDateTime = LocalDateTime.now();
            Long userId = 0L;
            Integer role = 0;
            Long workOrderId = 0L;
            try {
                userId = UserUtil.getUserId();
                role = UserUtil.getRole();
            } catch (Exception e) {
                log.info("获取用户信息失败");
            }

            //所有子待办失效
            for (AdSubTaskRecord adSubTaskRecord : list) {
                adSubTaskRecord.setTaskStatus(status);
                adSubTaskRecord.setFinishFlag(SubTaskFinishFlagEnum.AUTO.getCode());
                adSubTaskRecord.setChangedAt(localDateTime);
                adSubTaskRecord.setChangedBy(userId);
                adSubTaskRecord.setOperatorId(userId);
                adSubTaskRecord.setOperatorRole(role);

                AdSubTaskRecordLog adSubTaskRecordLog = new AdSubTaskRecordLog();
                adSubTaskRecordLog.setTaskRecordId(adSubTaskRecord.getId());
                adSubTaskRecordLog.setBeforeConditionStatus(adSubTaskRecord.getConditionStatus());
                adSubTaskRecordLog.setAfterConditionStatus(adSubTaskRecord.getConditionStatus());
                adSubTaskRecordLog.setCreatedBy(userId);
                adSubTaskRecordLog.setCreatedAt(localDateTime);
                adSubTaskRecordLog.setChangedAt(localDateTime);
                adSubTaskRecordLog.setChangedBy(WorkOrderConstant.ZERO_LONG);
                adSubTaskRecordLog.setDelFlag(Boolean.FALSE);
                if (SubTaskStatusEnum.NO_EFFECT_STR.getCode().equals(status)) {
                    adSubTaskRecordLog.setOperatorContent(OperatorContentConstant.NO_EFFECT);
                } else {
                    adSubTaskRecordLog.setOperatorContent(OperatorContentConstant.COMPLETE);
                }
                adSubTaskRecordLog.setOperatorId(userId);
                adSubTaskRecordLog.setOperatorRole(role);
                adSubTaskRecordLogs.add(adSubTaskRecordLog);
                workOrderId = adSubTaskRecord.getWorkOrderId();
            }
            //留痕
            log.info("处理子工单状态-修改子工单信息,子工单留痕list:{}，adSubTaskRecordLogs：{}", JSON.toJSONString(list),JSON.toJSONString(adSubTaskRecordLogs));
            adSubTaskRecordService.updateBatchById(list);
            adSubTaskRecordLogService.saveBatch(adSubTaskRecordLogs);
            try {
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
                    if (Objects.equals(workOrderInfoRespDto.getType(), WorkOrderType.BD_REPLY.getCode())){
                        role = AccountTypeEnum.ASSISTANT.getValue();
                    } else if (Objects.equals(workOrderInfoRespDto.getType(),WorkOrderType.DA_FOLLOW.getCode())){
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
                        list,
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
                eventTraceSDK.preSaveBusinessEventRecord(new WorkOrderProcessTraceEvent(), new WorkOrderProcessTraceEventFactory(list, null, cureFeignPlus, workOrderCenterFeignPlus, imFeignPro, phoneCallFeignPlus, smsInfoService, userId, role, LocalDateTime.now()));
            } catch (Exception e) {
                log.info("埋点有误, 未成功埋点, e:{}", JSON.toJSONString(e));
            }
            //发送日志事件
            List<WorkOrderProcessCreateEventReq> workOrderProcessCreateEventReqs = new ArrayList<>();
            Map<Long,String> doctorMap = new HashedMap();
            Map<Long,String> patientMap = new HashedMap();
            getDoctorPatientInfo(list, patientMap,doctorMap);
            Date date = new Date();
            for (AdSubTaskRecord adSubTaskRecord : list) {
                WorkOrderProcessCreateEventReq workOrderProcessCreateEventReq = getWorkOrderSubProcessCreateEventReq(doctorMap, patientMap, type, date, adSubTaskRecord);
                workOrderProcessCreateEventReqs.add(workOrderProcessCreateEventReq);
            }
            log.info("处理子工单状态-子工单日志:{}", JSON.toJSONString(workOrderProcessCreateEventReqs));
            //批量发送日志事件
            batchSendWorkProcessCreateEvent(workOrderProcessCreateEventReqs);
        }
    }

    @Override
    public Result<CheckRollbackBeforeHandleVO> checkRollbackBeforeHandle(HandleOrderV2Request request) {
        Ensure.that(request.getWorkOrderId()).isNotNull().orThrowBusinessException(BizCodeEnum.REQUEST_CAN_NOT_BLANK);
        WorkOrderInfoResp workOrder = workOrderCenterFeignPlus.queryById(request.getWorkOrderId());
        if (null == workOrder) {
            return Result.failed(BizCodeEnum.DA_WORK_ORDER_NOT_EXIST.getMessage());
        }

        // 获取健管信息
        Long userId = UserUtil.getUserId();
        DaDoctorAssistantVO daDoctorAssistant = daDoctorAssistantFacade.selectByUcUserId(userId).getData();
        RollbackOneWorkOrderMqMsg rollbackOneWorkOrderMqMsg = new RollbackOneWorkOrderMqMsg();
        rollbackOneWorkOrderMqMsg.setWorkOrderId(request.getWorkOrderId());
        rollbackOneWorkOrderMqMsg.setUcUserId(daDoctorAssistant.getUcUserId());
        rollbackOneWorkOrderMqMsg.setErpId(daDoctorAssistant.getErpId());

        if (doctorAssistantMqService.checkNeedRollbackOneWorkOrder(rollbackOneWorkOrderMqMsg)) {
            // 返回需要回滚工单
            return Result.success(CheckRollbackBeforeHandleVO.fail(request.getWorkOrderId(), userId, daDoctorAssistant.getErpId()));
        }
        return Result.success(CheckRollbackBeforeHandleVO.success(request.getWorkOrderId(), userId, daDoctorAssistant.getErpId()));
    }

    private void joinGroup(WorkOrderInfoResp workOrder,Long userId) {
        if (joinAndExitGroupSwitch) {
            HealthExtraInfo extraInfoDTO = parseExtraInfoJson(workOrder.getExtraInfo());
            DaDoctorAssistant daDoctorAssistant = getDaDoctorAssistant(userId);
            DaGroupsChangeDTO dto = new DaGroupsChangeDTO()
                    .setUcUserId(userId)
                    .setUsername(daDoctorAssistant.getRealName())
                    .setHeadUrl(defaultDaHeadUrl);
            setGroupDetails(dto, workOrder, extraInfoDTO);
            log.info("加入群聊组 workOrderId:{},  DaGroupsChangeDTO:{}", workOrder.getId(), dto);
            imServiceApi.joinGroups(dto);
        }
    }

    private DaDoctorAssistant getDaDoctorAssistant(Long userId) {
        Result<DaDoctorAssistantVO> result = daDoctorAssistantFacade.selectByUcUserId(userId);
        if (result == null || result.getData() == null) {
            throw new DoctorAssistantException(BizCodeEnum.DA_NOT_EXIST);
        }
        DaDoctorAssistant daDoctorAssistant = new DaDoctorAssistant();
        BeanUtils.copyProperties(result.getData(), daDoctorAssistant);
        return daDoctorAssistant;
    }

    private void setGroupDetails(DaGroupsChangeDTO dto, WorkOrderInfoResp workOrder, HealthExtraInfo extraInfoDTO) {
        dto.setUcPatientId(extraInfoDTO.getUcPatientId() != null ? Collections.singletonList(extraInfoDTO.getUcPatientId()) : null);
        dto.setUcDoctorId(extraInfoDTO.getUcDoctorId());

        List<Integer> groupTypes = new ArrayList<>();

        if (ObjectUtil.equals(workOrder.getBusinessType(), WorkOrderBusinessTypeEnum.GUIDE_CONSULT.getCode())
                || Objects.equals(workOrder.getBusinessType(), WorkOrderBusinessType.REQUIREMENT_TRACKING.getCode())) {
            groupTypes.add(ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue());
        } else if (ObjectUtil.equals(workOrder.getBusinessType(), WorkOrderBusinessTypeEnum.DOCTOR_PRIVATE_CHAT.getCode())) {
            groupTypes.add(ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue());
        } else if (ObjectUtil.equals(workOrder.getBusinessType(), WorkOrderBusinessTypeEnum.FOLLOWUP_REMINDER.getCode())) {
            ReserveSubTaskQueryListResponse reserveSubTaskQueryListResponse = subTaskService.reserveSubTaskQueryList(workOrder.getId(), SubTaskBusinessTypeEnum.DA_CURE_RESERVE_ORDER.getCode());
            dto.setUcPatientId(reserveSubTaskQueryListResponse.getReserveSubTaskRecordResponse().stream().map(ReserveSubTaskRecordResponse::getUcPatientId).collect(Collectors.toList()));
            dto.setUcDoctorId(reserveSubTaskQueryListResponse.getUcDoctorId());
            groupTypes.addAll(Arrays.asList(
                    ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue(),
                    ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue(),
                    ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue(),
                    ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue()));
        } else {
            groupTypes.addAll(Arrays.asList(
                    ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue(),
                    ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue(),
                    ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue(),
                    ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue()));
        }

        dto.setGroupTypeList(groupTypes);
    }

    private void sendExpireEvent(Long workOrderId) {
        BizExpireWorkOrderMqMsg msg = new BizExpireWorkOrderMqMsg();
        msg.setEventName(WorkOrderEventConstant.BIZ_EXPIRE_EVENT);
        msg.setWorkOrderId(workOrderId);
        WorkOrderEventRequest<BizExpireWorkOrderMqMsg> request = new WorkOrderEventRequest<BizExpireWorkOrderMqMsg>();
        request.setEventName(WorkOrderEventConstant.BIZ_EXPIRE_EVENT);
        request.setRequest(msg);
        workOrderEventService.sendEventHandle(request);
    }

    @Override
    public void generatePrivateChatWorkOrderFlag(Long ucDoctorId, Long ucPatientId) {
        PatientGroupChatIdDTO dto = imFeignPro.getPatientGroupChatIdByGroupType(ucPatientId, ucDoctorId, null);
        if (StringUtils.isNotBlank(dto.getGroupId())) {
            String groupKey = RedisKeyGenerator.genDoctorAssistantWorkOrderPrivatechatFlagKey(dto.getGroupId());
            redisStringTemplate.opsForValue().setIfAbsent(groupKey, String.valueOf(DoctorAssistantCommonConstant.DEFAULT_DOCTOR_ASSISTANT_UC_USER_ID), privateChatWorkOrderFlagExpireDays, TimeUnit.DAYS);
        }

        if (StringUtils.isNotBlank(dto.getPrivateGroupId())) {
            String privateGroupKey = RedisKeyGenerator.genDoctorAssistantWorkOrderPrivatechatFlagKey(dto.getPrivateGroupId());
            redisStringTemplate.opsForValue().setIfAbsent(privateGroupKey, String.valueOf(DoctorAssistantCommonConstant.DEFAULT_DOCTOR_ASSISTANT_UC_USER_ID), privateChatWorkOrderFlagExpireDays, TimeUnit.DAYS);
        }
    }

    @Override
    public void updatePrivateChatWorkOrderFlag(Long ucDoctorId, Long ucPatientId, Long ucDoctorAssistantId) {
        PatientGroupChatIdDTO dto = imFeignPro.getPatientGroupChatIdByGroupType(ucPatientId, ucDoctorId, null);
        if (StringUtils.isNotBlank(dto.getGroupId())) {
            String groupKey = RedisKeyGenerator.genDoctorAssistantWorkOrderPrivatechatFlagKey(dto.getGroupId());
            redisStringTemplate.opsForValue().set(groupKey, String.valueOf(ucDoctorAssistantId), privateChatWorkOrderFlagExpireDays, TimeUnit.DAYS);
        }

        if (StringUtils.isNotBlank(dto.getPrivateGroupId())) {
            String privateGroupKey = RedisKeyGenerator.genDoctorAssistantWorkOrderPrivatechatFlagKey(dto.getPrivateGroupId());
            redisStringTemplate.opsForValue().set(privateGroupKey, String.valueOf(ucDoctorAssistantId), privateChatWorkOrderFlagExpireDays, TimeUnit.DAYS);
        }
    }

    @Override
    public void deletePrivateChatWorkOrderFlag(Long ucDoctorId, Long ucPatientId, Long ucDoctorAssistantId) {
        PatientGroupChatIdDTO dto = imFeignPro.getPatientGroupChatIdByGroupType(ucPatientId, ucDoctorId, null);
        if (Objects.nonNull(dto.getGroupId())) {
            String groupKey = RedisKeyGenerator.genDoctorAssistantWorkOrderPrivatechatFlagKey(dto.getGroupId());
            redisTemplate.delete(groupKey);
        }

        if (Objects.nonNull(dto.getPrivateGroupId())) {
            String privateGroupKey = RedisKeyGenerator.genDoctorAssistantWorkOrderPrivatechatFlagKey(dto.getPrivateGroupId());
            redisTemplate.delete(privateGroupKey);
        }
    }

    @Override
    public Result<String> helpBdWorkOrder(DaFollowCreateEventRequest daFollowCreateEventRequest) {
        log.info("发送bd协助工单:{}", daFollowCreateEventRequest);

        //发送工单
        WorkOrderEventRequest<DaFollowCreateEventRequest> request = new WorkOrderEventRequest<DaFollowCreateEventRequest>();
        request.setEventName(WorkOrderEventConst.BD_ASSISTANT_CREATE_EVENT);
        request.setRequest(daFollowCreateEventRequest);
        workOrderEventService.sendEventHandle(request);
        return Result.success();
    }

    @Override
    public Boolean checkIsCreateEffectiveScanCodeWorkOrder(Long ucDoctorId) {
        if (Boolean.FALSE.equals(financeFeignPlus.judgeIsModelTwo(ucDoctorId))) {
            log.info("当前医生非模式二医生，不生成有效扫码工单:{}", ucDoctorId);
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    @Override
    public void allocateByWorkOrderId(Long workOrderId, String erpId) {
        String redisKey = RedisKeyGenerator.genDoctorAssistantAllotOneWorkOrderKey(erpId);
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "allocateOneWorkOrder", 5, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.info("正在对医助账号：{}分配：{}工单", erpId, workOrderId);
            return;
        }

        // 可能会出现缓存池中的工单自动完成的情况，这里需要跳过当前工单，分配下一条
        try {
            Long letaoUserId = leTaoOrgCenterFeignPlus.getLetaoUserIdByErpId(erpId);
            HasWorkOrderQueryReq req = new HasWorkOrderQueryReq();
            req.setTenantId(TenantIdEnum.STRONG_HEALTH.getCode());
            req.setBelongUserId(letaoUserId);
            req.setState(WorkOrderStateTypeEnum.PENDING.getCode());
            req.setType(WorkOrderType.DA_FOLLOW.getCode());
            Boolean havePendingWorkOrder = workOrderCenterFeignPlus.hasWorkOrder(req);

            if (Objects.equals(havePendingWorkOrder, Boolean.TRUE)) {
                log.info("allocateOneWorkOrder 医助账号：{}存在待处理工单", erpId);
                return;
            }

            DaDoctorAssistantVO vo = daDoctorAssistantFeignPlus.selectByErpId(erpId);

            WorkOrderInfoResp workOrderInfoResp = workOrderCenterFeignPlus.queryById(workOrderId);
            if (Objects.equals(workOrderInfoResp.getState(), WorkOrderStateTypeEnum.TO_BE_ALLOCATE.getCode())) {
                DistributeSaveDTO dto = new DistributeSaveDTO();
                dto.setWorkOrderId(workOrderId);
                dto.setBelongUserId(letaoUserId);
                dto.setBelongUserErpSn(erpId);
                dto.setBelongUserName(vo.getRealName());
                HealthExtraInfo info = JSON.parseObject(workOrderInfoResp.getExtraInfo(), HealthExtraInfo.class);
                dto.setHasTransmit(info.getTransferFlag() == 0 ? Boolean.FALSE : Boolean.TRUE);
                workOrderService.saveSinglePreAllot(dto);
                daPatientReplyWorkOrderRelationService.delReplyByWorkOrderIdList(Collections.singletonList(Long.valueOf(workOrderId)));
            }
        } finally {
            redisTemplate.delete(redisKey);
        }
    }

    @Override
    public boolean checkIsCreateWorkOrderByDate(Long ucDoctorId, Long ucPatientId, Integer businessType, Long cureReserveId) {
        QueryWorkOrderListReq req = new QueryWorkOrderListReq();
        req.setBusinessType(businessType);
        req.setUcDoctorId(ucDoctorId);
        req.setUcPatientId(ucPatientId);
        List<WorkOrderInfoResp> workOrderInfoRespList = workOrderCenterFeignPlus.queryList(req);
        if (CollUtil.isEmpty(workOrderInfoRespList)) {
            return true;
        }
        List<Long> cureReserveIdList = new ArrayList<>();
        workOrderInfoRespList.forEach(workOrderInfoResp -> {
            HealthExtraInfo info = JSON.parseObject(workOrderInfoResp.getExtraInfo(), HealthExtraInfo.class);
            cureReserveIdList.add(info.getCureReserveId());
        });
        if (cureReserveIdList.contains(cureReserveId)) {
            return false;
        }
        cureReserveIdList.add(cureReserveId);
        CureReserveOrderNewRequest request = new CureReserveOrderNewRequest();
        request.setUcDoctorId(ucDoctorId);
        request.setUcPatientId(ucPatientId);
        request.setIdList(cureReserveIdList);
        List<CureReserveInfoResponse> list = cureFeignPlus.baseDetailList(request);
        CureReserveInfoResponse info = new CureReserveInfoResponse();
        List<CureReserveInfoResponse> otherCureReserveResponseList = new ArrayList<>();
        for (CureReserveInfoResponse response : list) {
            response.setCureReverseDate(DateUtils.dateToLocalDate(response.getReserveDate()));
            if (Objects.equals(cureReserveId, response.getReserveId())) {
                info = response;
            } else {
                otherCureReserveResponseList.add(response);
            }
        }
        Map<LocalDate, List<CureReserveInfoResponse>> map = otherCureReserveResponseList.stream().collect(Collectors.groupingBy(CureReserveInfoResponse::getCureReverseDate));
        return CollUtil.isEmpty(map.get(info.getCureReverseDate()));
    }

    @Override
    public void sendAllocateOneWorkOrderMq(String erpId, String userName) {
        AllocateOneWorkOrderMqMsg allocateOneWorkOrderMqMsg = new AllocateOneWorkOrderMqMsg();
        allocateOneWorkOrderMqMsg.setErpId(erpId);
        allocateOneWorkOrderMqMsg.setUserName(userName);
        mqMessageHandler.sendMsg(allocateOneWorkorderTopic, null, allocateOneWorkOrderMqMsg);
    }

    @Override
    public void getOneWorkOrder() {
        Long userId = UserUtil.getUserId();
        DaDoctorAssistantVO vo = daDoctorAssistantFeignPlus.selectByUcUserId(userId);
        if (Objects.equals(vo.getShiftStatus(), ShiftStatusEnum.ON_DUTY.getValue())) {
            sendAllocateOneWorkOrderMq(vo.getErpId(), vo.getRealName());
        } else {
            trimAllotWorkOrderListByErpId(vo.getErpId());
            throw new BusinessException("当前不在坐班中(接收)状态下，无法领取工单");
        }
    }

    @Override
    public Result<OperateWorkOrderReturnVO> transferOrderV2(TransferOrderV2Request request) {
        Ensure.that(request.getWorkOrderId()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(request.getTransferAllotUcUserId()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);

        OperateWorkOrderReturnVO returnVo = new OperateWorkOrderReturnVO();
        WorkOrderInfoResp workOrder = workOrderCenterFeignPlus.queryById(request.getWorkOrderId());
        if (null == workOrder) {
            return Result.failed(BizCodeEnum.DA_WORK_ORDER_NOT_EXIST.getMessage());
        }

        Long userId = UserUtil.getUserId();
        Result<List<DaDoctorAssistantVO>> listResult = daDoctorAssistantFacade.selectByUcUserIds(Arrays.asList(userId, request.getTransferAllotUcUserId()));
        List<DaDoctorAssistantVO> daDoctorAssistantList = listResult.getData();
        if (daDoctorAssistantList.size() < 2) {
            return Result.failed(BizCodeEnum.DA_NOT_EXIST);
        }
        Map<Long, DaDoctorAssistantVO> doctorAssistantMap = daDoctorAssistantList.stream().collect(Collectors.toMap(k -> k.getUcUserId(), v -> v));
        DaDoctorAssistantVO transferUser = doctorAssistantMap.get(userId);
        HealthExtraInfo info = parseExtraInfoJson(workOrder.getExtraInfo());

        // 如果工单状态为待分配/当前工单所属人不是当前健管，判定为回滚工单
        if (!Objects.equals(transferUser.getErpId(), info.getErpSn()) || Objects.equals(workOrder.getState(), WorkOrderStateTypeEnum.TO_BE_ALLOCATE.getCode())) {
            String serviceUser = ObjectUtil.notEqual(workOrder.getBusinessType(), WorkOrderBusinessTypeEnum.BD_ASSISTANT) &&
                    ObjectUtil.notEqual(workOrder.getBusinessType(), WorkOrderBusinessTypeEnum.DOCTOR_PRIVATE_CHAT.getCode()) ?
                    String.format(com.drstrong.health.common.constant.WorkOrderConstant.DOCTOR_NAME_TYPE, info.getUcDoctorName()) : String.format(com.drstrong.health.common.constant.WorkOrderConstant.PATIENT_NAME_TYPE, info.getUcPatientName());
            returnVo.setTipMessage(String.format(com.drstrong.health.common.constant.WorkOrderConstant.DEAL_ROLLBACK_TIP_MESSAGE, serviceUser, WorkOrderBusinessTypeEnum.getNameByCode(workOrder.getBusinessType())));
            return Result.success(returnVo);
        }

        // 如果为自动完成工单，不可以做转交操作
        if (Objects.equals(workOrder.getStateTag(), StateTagEnum.AUTO_COMPLETE.getCode())) {
            returnVo.setTipMessage(com.drstrong.health.common.constant.WorkOrderConstant.WORKORDER_AUTO_COMPLETE_TIP_MESSAGE);
            return Result.success(returnVo);
        }

        DaDoctorAssistantVO transferTargetUser = doctorAssistantMap.get(request.getTransferAllotUcUserId());
        // 被转交人不在坐班状态报错提示
        if (!Objects.equals(transferTargetUser.getShiftStatus(), ShiftStatusEnum.ON_DUTY.getValue())) {
            return Result.failed(BizCodeEnum.DA_NOT_IN_DUTY.getMessage());
        }

        // 如果是最后一条关联工单被转交，需要删除关联关系
        Boolean lastRelationFlag = daDoctorPatientRelationService.checkIsLastRelationWorkOrder(request.getWorkOrderId(), info.getUcDoctorId(), info.getUcPatientId(), transferUser.getErpId());
        if (Boolean.TRUE.equals(lastRelationFlag) && Objects.equals(workOrder.getState(), WorkOrderStateTypeEnum.DOING.getCode())) {
            DoctorAssistantAndDoctorPatientRelationDealDTO dto = new DoctorAssistantAndDoctorPatientRelationDealDTO();
            dto.setDoctorAssistantUcUserId(userId);
            dto.setUcDoctorId(info.getUcDoctorId());
            dto.setUcPatientId(info.getUcPatientId());
            daDoctorPatientRelationService.removeRelation(Collections.singletonList(dto));

            exitGroups(workOrder,UserUtil.getUserId());
        }

        // 待处理工单转交触发分配
        if (Objects.equals(workOrder.getState(), WorkOrderStateTypeEnum.PENDING.getCode())) {
            if (Objects.equals(transferUser.getShiftStatus(), ShiftStatusEnum.ON_DUTY.getValue())) {
                if (!timelyWorkBusinessTypeList.contains(workOrder.getBusinessType())) {
                    sendAllocateOneWorkOrderMq(transferUser.getErpId(), transferUser.getRealName());
                }
            } else {
                trimAllotWorkOrderListByErpId(transferUser.getErpId());
            }
        }

        DaDoctorAssistantVO belongUser = doctorAssistantMap.get(request.getTransferAllotUcUserId());
        List<String> erpIdList = daDoctorAssistantList.stream().map(DaDoctorAssistantVO::getErpId).collect(Collectors.toList());
        TransmitEventReq req = new TransmitEventReq();
        req.setEventName(WorkOrderEventConst.TRANSMIT_EVENT);
        req.setTenantId(TenantIdEnum.STRONG_HEALTH.getCode());
        req.setRequestId(IdWorker.getId());
        req.setWorkOrderId(request.getWorkOrderId());
        req.setBelongUserErpSn(belongUser.getErpId());
        req.setTransferName(transferUser.getRealName());
        req.setTransferErpSn(belongUser.getErpId());
        req.setReceiveName(belongUser.getRealName());
        req.setRemark(request.getTransferRemark());
        log.info("工单转交参数：{}", JSONObject.toJSONString(req));
        JSONObject jsonObject = workOrderCenterFeignClient.sendEventHandle(convertJsonObject(req));
        log.info("工单转交请求结果：{}", jsonObject);
        sendEvaluationPushMqMsg(workOrder);
        WorkOrderTransferEventVO vo = new ObjectMapper().convertValue(jsonObject.get("data"), WorkOrderTransferEventVO.class);
        if (CollectionUtils.isNotEmpty(vo.getSuccessIdList())){
            this.allocateNotice(erpIdList);
        }

        if (timelyWorkBusinessTypeList.contains(workOrder.getBusinessType())) {
            //转为及时工单弹窗
            WorkOrderInfoResp workOrderInfoResp = BeanUtil.copyProperties(workOrder, WorkOrderInfoResp.class);
            Map<String, String> map = new HashMap<>();
            map.put("tipType", "1");
            map.put("transferUcUserId", String.valueOf(transferUser.getUcUserId()));
            map.put("transferUserName", transferUser.getRealName());
            workOrderTaskService.allotWorkOrder(workOrderInfoResp, belongUser, map);
        }

        //添加被转交人工单回滚缓存
        String daWorkRollbackInfoKey = RedisConstant.getDaWorkRollbackInfoKey(doctorAssistantMap.get(userId).getErpId(), workOrder.getId());
        Object value = redisTemplate.opsForValue().get(daWorkRollbackInfoKey);
        if (Objects.nonNull(value)) {
            String newDaWorkRollbackInfoKey = RedisConstant.getDaWorkRollbackInfoKey(doctorAssistantMap.get(request.getTransferAllotUcUserId()).getErpId(), workOrder.getId());
            WorkOrderRollBackInfoBO workOrderRollBackInfoBO = JSON.parseObject(value.toString(), WorkOrderRollBackInfoBO.class);
            workOrderRollBackInfoBO.setRollbackTime(cn.hutool.core.date.DateUtil.offsetSecond(new Date(), rollbackDoingWorkorderDelaySeconds.intValue()).toJdkDate());
            redisTemplate.opsForValue().set(newDaWorkRollbackInfoKey, JSON.toJSONString(workOrderRollBackInfoBO), 3600 * 48, TimeUnit.SECONDS);
        }
        // 健管连续未处理工单次数处理
        daDoctorAssistantService.doctorAssistantUntreatedNote(transferUser.getErpId(), WorkOrderOperateTypeEnum.DEAL.getCode());

        try {
            if (Objects.equals(workOrder.getBusinessType(), WorkOrderBusinessTypeEnum.WATI_REPLY_PATIENT.getCode())) {
                log.info("工单转交处理私聊工单标记，工单相关信息：{}", workOrder);
                HealthExtraInfo healthExtraInfo = JSON.parseObject(workOrder.getExtraInfo(), HealthExtraInfo.class);
                this.updatePrivateChatWorkOrderFlag(healthExtraInfo.getUcDoctorId(), healthExtraInfo.getUcPatientId(), DoctorAssistantCommonConstant.DEFAULT_DOCTOR_ASSISTANT_UC_USER_ID);
            }
        } catch (Exception e) {
            log.warn("工单转交处理私聊工单标记，工单相关信息：{}", workOrder);
        }


        return Result.success(returnVo);
    }

    private void exitGroups(WorkOrderInfoResp workOrder, Long ucUserId) {
        if (joinAndExitGroupSwitch) {
            HealthExtraInfo extraInfoDTO = parseExtraInfoJson(workOrder.getExtraInfo());
            if (ObjectUtil.equals(WorkOrderBusinessTypeEnum.GUIDE_CONSULT.getCode(), workOrder.getBusinessType()) || ObjectUtil.equals(WorkOrderBusinessTypeEnum.REQUIREMENT_TRACKING.getCode(), workOrder.getBusinessType())) {
                MedicalGuideRecordEntity medicalGuideRecordEntity = medicalGuideRecordService.getByUcPatientId(extraInfoDTO.getUcPatientId());
                if (Objects.nonNull(medicalGuideRecordEntity) && medicalGuideRecordEntity.getUcDoctorId() > 0) {
                    extraInfoDTO.setUcDoctorId(medicalGuideRecordEntity.getUcDoctorId());
                }
            }
            DaDoctorAssistantVO daDoctorAssistantVO = daDoctorAssistantFeignPlus.selectByErpId(extraInfoDTO.getErpSn());
            ucUserId = ucUserId != null ? ucUserId : Optional.ofNullable(daDoctorAssistantVO).map(DaDoctorAssistantVO::getUcUserId).orElse(null);
            if (ucUserId == null) {
                log.info("退出群聊组失败 未检索到用户中心ID workOrderId:{},  ErpSn:{}", workOrder.getId(), extraInfoDTO.getErpSn());
                return;
            }

            QueryWorkInfoPage request = new QueryWorkInfoPage();
            WorkOrderInfoQueryReq req = buildWorkOrderInfoQueryReq(request, daDoctorAssistantVO);
            req.setUcDoctorId(extraInfoDTO.getUcDoctorId());
            req.setUcPatientId(extraInfoDTO.getUcPatientId());
            List<WorkOrderInfoRespDto> processingWorkOrderList = workOrderCenterFeignPlus.queryWorkOrder(req);

            if (CollectionUtil.isNotEmpty(processingWorkOrderList) &&
                    CollectionUtil.isNotEmpty(processingWorkOrderList.stream().filter(o -> !Objects.equals(o.getId(), workOrder.getId())).collect(Collectors.toList()))) {
                return;
            }

            DaGroupsChangeDTO dto = new DaGroupsChangeDTO()
                    .setUcUserId(ucUserId)
                    .setUcDoctorId(extraInfoDTO.getUcDoctorId())
                    .setUcPatientId(extraInfoDTO.getUcPatientId() != null ? Collections.singletonList(extraInfoDTO.getUcPatientId()) : null)
                    .setGroupTypeList(Arrays.asList(
                            ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue(),
                            ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue(),
                            ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue(),
                            ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue()));

            if (ObjectUtil.equals(workOrder.getBusinessType(), WorkOrderBusinessTypeEnum.FOLLOWUP_REMINDER.getCode())) {
                ReserveSubTaskQueryListResponse reserveSubTaskQueryListResponse = subTaskService.reserveSubTaskQueryList(workOrder.getId(), SubTaskBusinessTypeEnum.DA_CURE_RESERVE_ORDER.getCode());
                dto.setUcPatientId(reserveSubTaskQueryListResponse.getReserveSubTaskRecordResponse().stream().map(ReserveSubTaskRecordResponse::getUcPatientId).collect(Collectors.toList()));
                dto.setUcDoctorId(reserveSubTaskQueryListResponse.getUcDoctorId());
            }

            log.info("退出群聊组 workOrderId:{},  DaGroupsChangeDTO:{}", workOrder.getId(), dto);
            imServiceApi.removeGroups(dto);
        }
    }

    @Override
    public Result<FinishWorkOrderReturnVO> finishV2(FinishOrderV2Request request) {
        FinishWorkOrderReturnVO returnVo = new FinishWorkOrderReturnVO();
        Long ucUserId = UserUtil.getUserId();
        // 控制同一用户同一操作不能同时进行
        String redisKey = RedisKeyGenerator.genFinishWorkOrderKey(request.getWorkOrderId(), ucUserId);
        // 不存在时赋值 value 并设置过期时间  如果成功，则继续  如果不成功，说明有正在执行的操作  这里需要考虑到等待的时候
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "FINISH", 10, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            return Result.failed("工单处理中，请稍后再试");
        }
        try {
            CompleteEventReq req = new CompleteEventReq();
            req.setEventName(WorkOrderEventType.COMPLETE_EVENT.getName());
            req.setRequestId(IdWorker.getId());
            req.setWorkOrderId(request.getWorkOrderId());
            WorkOrderInfoRespDto workOrderInfo = workOrderCenterFeignPlus.queryWorkOrderById(req.getWorkOrderId());
            Ensure.that(workOrderInfo).isNotNull().orThrowBusinessException(BizCodeEnum.DA_WORK_ORDER_NOT_EXIST);
            req.setCompleteWay(WorkOrderCompleteWayConstant.COMPLETE_WAY_HANDLE);
            HealthExtraInfo extraInfo = parseExtraInfoJson(workOrderInfo.getExtraInfo());

            // 判断处理人是否是当前用户，不是则弹窗提示回滚
            DaDoctorAssistantVO daDoctorAssistant = daDoctorAssistantFeignPlus.selectByUcUserId(ucUserId);
            log.info("v2 完成工单，当前工单状态为：{}，当前所属人为：{}", workOrderInfo.getState(), extraInfo.getErpSn());
            if (!Objects.equals(daDoctorAssistant.getErpId(), extraInfo.getErpSn())
                    || Objects.equals(workOrderInfo.getState(), WorkOrderStateTypeEnum.TO_BE_ALLOCATE.getCode())
                    || Objects.equals(workOrderInfo.getState(), WorkOrderStateTypeEnum.PENDING.getCode())) {
                String serviceUser = ObjectUtil.notEqual(workOrderInfo.getBusinessType(), WorkOrderBusinessTypeEnum.BD_ASSISTANT) &&
                        ObjectUtil.notEqual(workOrderInfo.getBusinessType(), WorkOrderBusinessTypeEnum.DOCTOR_PRIVATE_CHAT.getCode()) ?
                        String.format(com.drstrong.health.common.constant.WorkOrderConstant.DOCTOR_NAME_TYPE, extraInfo.getUcDoctorName()) : String.format(com.drstrong.health.common.constant.WorkOrderConstant.PATIENT_NAME_TYPE, extraInfo.getUcPatientName());
                returnVo.setTipMessage(String.format(com.drstrong.health.common.constant.WorkOrderConstant.FINISH_ROLLBACK_TIP_MESSAGE, serviceUser, WorkOrderBusinessTypeEnum.getNameByCode(workOrderInfo.getBusinessType())));
                return Result.success(returnVo);
            }

            if (!Objects.equals(workOrderInfo.getState(), WorkOrderState.DOING.getCode())){
                log.warn("当前工单工单状态不正确 request:{}",JSONObject.toJSONString(request));
                return Result.success();
            }

            if (Objects.equals(WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT.getCode(), workOrderInfo.getBusinessType())) {
                WorkOrderContent daContent = doctorAssistantMqService.getDAContent(extraInfo.getAssistantPatientGroupId(), ucUserId);
                if (Objects.nonNull(daContent)) {
                    req.setContent(daContent);
                }
            }

            if (Objects.equals(WorkOrderBusinessType.PENDING_WHOLE_PATIENT_SERVICE.getCode(), workOrderInfo.getBusinessType())) {
                Integer needPush = checkFullCourseServices(workOrderInfo);
                if (!Objects.equals(needPush,0)){
                    returnVo.setTipFlag(needPush);
                    return Result.success(returnVo);
                }
            }

            if (Objects.equals(WorkOrderBusinessType.FOLLOWING_PUSH.getCode(), workOrderInfo.getBusinessType())
                    && (CollectionUtils.isEmpty(workOrderNeedPush) || !workOrderNeedPush.contains(workOrderInfo.getId()))) {
                Integer needPush = checkFollowingPush(Arrays.asList(workOrderInfo));
                if (!Objects.equals(needPush,0)){
                    returnVo.setTipFlag(needPush);
                    return Result.success(returnVo);
                }
            }

            if (Objects.equals(WorkOrderBusinessType.EFFECTIVENESS_EVAL.getCode(), workOrderInfo.getBusinessType())) {
                PrescriptionEffectivenessRequest prescriptionEffectivenessRequest = new PrescriptionEffectivenessRequest();
                prescriptionEffectivenessRequest.setRecommendSerialNumber(extraInfo.getSerialNumber());
                prescriptionEffectivenessRequest.setFinalResultList(PrescriptionEffectivenessRequest.HAVE_FINAL_RESULT_LIST);
                List<PrescriptionEffectivenessDTO> prescriptionEffectivenessDTOS = recomFeignPlus.selectPrescriptionEffectivenessDTOByPrescriptionEffectivenessRequest(prescriptionEffectivenessRequest);
                // 查询用药计划
                Boolean determineEffectiveness = checkDetermineEffectiveness(extraInfo.getFollUpPlanId());
                if (CollUtil.isEmpty(prescriptionEffectivenessDTOS) && Objects.equals(Boolean.TRUE, determineEffectiveness)) {
                    returnVo.setTipFlag(1);
                    return Result.success(returnVo);
                }
            }

            if (Objects.equals(WorkOrderBusinessType.FOLLOWING_FEEDBACK.getCode(), workOrderInfo.getBusinessType())) {
                PrescriptionEffectivenessRequest prescriptionEffectivenessRequest = new PrescriptionEffectivenessRequest();
                prescriptionEffectivenessRequest.setRecommendSerialNumber(extraInfo.getSerialNumber());
                prescriptionEffectivenessRequest.setFinalResultList(PrescriptionEffectivenessRequest.HAVE_FINAL_RESULT_LIST);
                List<PrescriptionEffectivenessDTO> prescriptionEffectivenessDTOS = recomFeignPlus.selectPrescriptionEffectivenessDTOByPrescriptionEffectivenessRequest(prescriptionEffectivenessRequest);
                List<FollowUpPlanCardDetailVO> cards = followUpCardFeignPlus.getFollowupPlanCardListByMedicationScheduleId(Long.valueOf(extraInfo.getPatientMedicationScheduleId()));
                cards = cards.stream().filter(i -> FollowUpCardTypeEnum.EFFICACY_FEEDBACK.getValue().equals(i.getCardType()) && Objects.equals(i.getCardStatus(), FlowStatusEnum.NOT_PUSHED.getValue()))
                        .collect(Collectors.toList());
                // 没有疗效反馈卡片并且没有疗效判定结果，返回弹窗提示
                if (CollUtil.isEmpty(prescriptionEffectivenessDTOS) && CollUtil.isEmpty(cards)) {
                    returnVo.setTipFlag(6);
                    return Result.success(returnVo);
                }
            }

            if (Objects.equals(WorkOrderBusinessType.FOLLOWUP_TRACK.getCode(), workOrderInfo.getBusinessType())) {
                CureReserveInfoResponse cureReserveInfoResponse = cureFeignPlus.baseDetail(extraInfo.getCureReserveId());
                Integer needPush = checkCureReserveInfoResponse(cureReserveInfoResponse, workOrderInfo);
                if (!Objects.equals(needPush,0)){
                    returnVo.setTipFlag(needPush);
                    return Result.success(returnVo);
                }
            }

            if (Objects.equals(WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT.getCode(), workOrderInfo.getBusinessType())
                    || Objects.equals(WorkOrderBusinessType.GUIDE_CONSULT.getCode(), workOrderInfo.getBusinessType())
                    || Objects.equals(WorkOrderBusinessType.REQUIREMENT_TRACKING.getCode(), workOrderInfo.getBusinessType())) {
                Integer needPush = haveModifyOrToConsultCure(extraInfo.getUcPatientId(), extraInfo.getUcDoctorId(), workOrderInfo.getId(), workOrderInfo.getBusinessType(), extraInfo.getGuideConsultGroupId());
                if (!Objects.equals(needPush, 0)) {
                    returnVo.setTipFlag(needPush);
                    return Result.success(returnVo);
                }
            }

            if (Objects.equals(WorkOrderBusinessType.HOSPITAL_FOLLOW_UP.getCode(), workOrderInfo.getBusinessType())) {
                Integer needPush = haveFinishHospitalFollowup(extraInfo, workOrderInfo.getId());
                if (!Objects.equals(needPush, 0)) {
                    returnVo.setTipFlag(needPush);
                    return Result.success(returnVo);
                }
            }

            if (Objects.equals(WorkOrderBusinessType.PHONE_CONSULT.getCode(), workOrderInfo.getBusinessType())) {
                Integer needPush = checkPhoneConsultService(workOrderInfo);
                if (!Objects.equals(needPush, 0)) {
                    returnVo.setTipFlag(needPush);
                    return Result.success(returnVo);
                }
            }

            daDoctorAssistantService.doctorAssistantUntreatedNote(daDoctorAssistant.getErpId(), WorkOrderOperateTypeEnum.COMPLETE.getCode());

            // 如果是最后一条关联工单被完成，需要删除关联关系
            Boolean lastRelationFlag = daDoctorPatientRelationService.checkIsLastRelationWorkOrder(request.getWorkOrderId(), extraInfo.getUcDoctorId(), extraInfo.getUcPatientId(), daDoctorAssistant.getErpId());
            if (Boolean.TRUE.equals(lastRelationFlag) && Objects.equals(workOrderInfo.getState(), WorkOrderStateTypeEnum.DOING.getCode())) {
                DoctorAssistantAndDoctorPatientRelationDealDTO dto = new DoctorAssistantAndDoctorPatientRelationDealDTO();
                dto.setDoctorAssistantUcUserId(ucUserId);
                dto.setUcDoctorId(extraInfo.getUcDoctorId());
                dto.setUcPatientId(extraInfo.getUcPatientId());
                daDoctorPatientRelationService.removeRelation(Collections.singletonList(dto));
            }

            workOrderCenterFeignClient.sendEventHandle(convertJsonObject(req));

            if (Objects.equals(WorkOrderBusinessType.GUIDE_CONSULT.getCode(), workOrderInfo.getBusinessType())
                    || Objects.equals(WorkOrderBusinessType.REQUIREMENT_TRACKING.getCode(), workOrderInfo.getBusinessType())) {
                //导诊工单\需求跟踪工单完成 -> 推送系统消息
                MedicalGuideRecordEntity medicalGuideRecordEntity = medicalGuideRecordService.getByGroupId(extraInfo.getGuideConsultGroupId());
                if (Objects.nonNull(medicalGuideRecordEntity) && Objects.nonNull(medicalGuideRecordEntity.getUcDoctorId()) && medicalGuideRecordEntity.getUcDoctorId() > 0L) {
                    BsUserInfoVO bsUserInfoVO = ucUserFacade.selectBDByDoctorId(medicalGuideRecordEntity.getUcDoctorId()).getData();
                    DoctorVO doctorVO = doctorFeignPlus.selectByUcUserId(medicalGuideRecordEntity.getUcDoctorId());
                    if (Objects.nonNull(bsUserInfoVO)) {
                        Map<String, Object> map = Maps.newHashMap();
                        map.put("content", MsgTypeEnum.MEDICAL_GUIDE_CLOSE.getDesc());
                        map.put("toPatient", MsgTypeEnum.MEDICAL_GUIDE_CLOSE.getDesc());
                        map.put("toPatientLinkMsg", "咨询专属医助");
                        map.put("toDa", "系统提醒: 导诊服务结束，患者后续需求由绑定医生的专属医助进行服务");
                        map.put("toDaLinkMsg", "查看专属医助");
                        map.put("bdUcUserId", bsUserInfoVO.getUcUserId());
                        map.put("bdUserName", bsUserInfoVO.getUserName());
                        map.put("doctorName", doctorVO.getName());
                        PatientGroupChatIdDTO groupChatIdDTO = imServiceApi.getPatientGroupChatIdByGroupType(medicalGuideRecordEntity.getUcPatientId(), medicalGuideRecordEntity.getUcDoctorId(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue()).getData();
                        if (Objects.nonNull(groupChatIdDTO) && Objects.nonNull(groupChatIdDTO.getPrivateGroupId())) {
                            map.put("groupId", groupChatIdDTO.getPrivateGroupId());
                            imServiceApi.sendCustomMessageToPatientToPlatformGroupWithPdByAdmin(medicalGuideRecordEntity.getUcPatientId(), String.valueOf(MsgTypeEnum.MEDICAL_GUIDE_CLOSE.getBusinessType()), map);
                        }
                    } else {
                        log.warn("当前医生还未绑定BD,ucDoctorId:{}", medicalGuideRecordEntity.getUcDoctorId());
                    }
                }
            }

            try {
                if (Objects.equals(workOrderInfo.getBusinessType(), WorkOrderBusinessTypeEnum.WATI_REPLY_PATIENT.getCode())) {
                    log.info("删除私聊工单标记，工单相关信息：{}", workOrderInfo);
                    this.deletePrivateChatWorkOrderFlag(extraInfo.getUcDoctorId(), extraInfo.getUcPatientId(), ucUserId);
                }
            } catch (Exception e) {
                log.warn("私聊工单标记删除失败，工单相关信息：{}", workOrderInfo);
            }


            sendWorkOrderFinishMq(workOrderInfo, ucUserId);
            sendEvaluationPushMqMsg(workOrderInfo);

            //清除工单回滚时间缓存
            String daWorkRollbackInfoKey = RedisConstant.getDaWorkRollbackInfoKey(daDoctorAssistant.getErpId(), workOrderInfo.getId());
            redisTemplate.delete(daWorkRollbackInfoKey);

            //异步处理没有处理中的工单退群
            exitGroupService.finishWorkOrderExitGroupV2(workOrderInfo.getId(), extraInfo.getUcDoctorId(), extraInfo.getUcPatientId(), daDoctorAssistant.getErpId());

            //完成工单时，新增患者私聊工单缓存
            setPatientChatWorkOrderRedisKey(workOrderInfo);
        } finally {
            redisTemplate.delete(redisKey);
        }
        return Result.success(returnVo);
    }

    @Override
    public Result<FinishPreCheckResponse> checkIfCanFinish(FinishPreCheckRequest request) {
        FinishPreCheckResponse response = new FinishPreCheckResponse();

        // 处理工单
        if (Objects.equals(request.getType(), FatherOrSonWorkOderTypeEnum.FATHER_BUSINESS_TYPE.getCode())) {
            return handleFatherBusinessType(request, response);
        }
        // 处理子工单
        if (Objects.equals(request.getType(), FatherOrSonWorkOderTypeEnum.SON_BUSINESS_TYPE.getCode())) {
            return handleSonBusinessType(request, response);
        }

        return Result.failed("无效的工单类型");
    }

    /**
     * 处理工单
     */
    private Result<FinishPreCheckResponse> handleFatherBusinessType(FinishPreCheckRequest request, FinishPreCheckResponse response) {
        WorkOrderInfoRespDto workOrderInfo = workOrderCenterFeignPlus.queryWorkOrderById(request.getWorkOrderId());
        AssertUtils.notNull(workOrderInfo, "工单信息不存在，工单ID: " + request.getWorkOrderId());
        // 解析额外信息
        String extraInfo = workOrderInfo.getExtraInfo();
        HealthExtraInfo healthExtraInfo = JSON.parseObject(extraInfo, HealthExtraInfo.class);

        List<Integer> groupTypes;
        groupTypes = Arrays.asList(
                ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue(),
                ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue(),
                ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue()
        );
        if (isSpecificBusinessType(workOrderInfo.getBusinessType())) {
            return Result.success(response);
        }
        return handleGroups(healthExtraInfo.getUcPatientId(), healthExtraInfo.getUcDoctorId(), response, groupTypes, workOrderInfo.getDealTime());


    }
    /**
     * 通用：一次远程调用，批量检查指定 groupTypes 是否全部已读
     */
    private Result<FinishPreCheckResponse> handleGroups(Long ucPatientId, Long ucDoctorId, FinishPreCheckResponse response, List<Integer> groupTypes, LocalDateTime dateTime) {
        CheckMultiGroupReadDTO req = new CheckMultiGroupReadDTO();
        req.setUcPatientId(ucPatientId);
        req.setUcDoctorId(ucDoctorId);
        req.setGroupTypeList(groupTypes);
        req.setDateTime(dateTime);

        // 一次远程调用
        List<GroupBaseInfoVO> groupIds = imFeignPro.checkMultiGroupReadStatus(req);
        if (CollUtil.isNotEmpty(groupIds)) {
            response.setGroups(groupIds);
            response.setMessage(popInformation);
        }

        return Result.success(response);
    }

    /**
     * 判断是否为特定业务类型
     */
    private boolean isSpecificBusinessType(Integer businessType) {
        return Objects.equals(WorkOrderBusinessType.BD_ASSISTANT.getCode(), businessType) ||
                Objects.equals(WorkOrderBusinessType.DOCTOR_PRIVATE_CHAT.getCode(), businessType) ||
                Objects.equals(WorkOrderBusinessType.FOLLOWUP_REMINDER.getCode(), businessType) ||
                Objects.equals(WorkOrderBusinessType.GUIDE_CONSULT.getCode(), businessType) ||
                Objects.equals(WorkOrderBusinessType.DOCTOR_REGISTER.getCode(), businessType);
    }

    /**
     * 处理子工单
     */
    private Result<FinishPreCheckResponse> handleSonBusinessType(FinishPreCheckRequest request, FinishPreCheckResponse response) {
        AdSubTaskRecord subTaskRecord = adSubTaskRecordService.queryAdSubTaskRecordById(request.getWorkOrderId());
        AssertUtils.notNull(subTaskRecord, "子工单信息不存在，工单ID: " + request.getWorkOrderId());
        WorkOrderInfoRespDto workOrderInfo = workOrderCenterFeignPlus.queryWorkOrderById(subTaskRecord.getWorkOrderId());
        AssertUtils.notNull(workOrderInfo, "工单信息不存在，工单ID: " + request.getWorkOrderId());
        Long businessId = Long.valueOf(subTaskRecord.getBusinessId());

        if (subTaskRecord.getParentTaskId() == 0L) {
            return handleGroups(null, businessId, response, Collections.singletonList(ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue()), workOrderInfo.getDealTime());
        } else {
            // 拿到患者信息
            CureReserveInfoResponse reserveInfo = cureFeignPlus.baseDetail(businessId);
            List<Integer> groupTypes = Arrays.asList(
                    ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue(),
                    ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue(),
                    ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue()
            );
            return handleGroups(reserveInfo.getUcPatientId(), reserveInfo.getUcDoctorId(), response, groupTypes, workOrderInfo.getDealTime());
        }
    }

    private Boolean checkDetermineEffectiveness(Long follUpPlanId){
        Result<Boolean> booleanResult = recomRemoteFeignClient.checkDetermineEffectiveness(follUpPlanId);
        if (!booleanResult.isSuccess()||Objects.isNull(booleanResult.getData())){
            return Boolean.FALSE;
        }
        return booleanResult.getData();
    }

    private Integer checkCureReserveInfoResponse(CureReserveInfoResponse response, WorkOrderInfoRespDto workOrderInfo) {
        int needPush = 0;
        if (response != null) {
            Integer reserveState = response.getReserveState();

            // 当状态为待就诊或者已过期  且未填写患者未就诊原因时  需要弹窗  v1
            // 待就诊且没有修改复诊日期  且未填写患者未就诊原因时  需要弹窗  v2
            if (StrUtil.isEmpty(response.getUnRevisitReason()) && CureReserveConstant.RESERVE_STATE_TO_CONSULT.equals(response.getReserveState())) {
                //  1. 如果处理期间未修改  即更新时间在处理时间之前  则需要弹窗
                if (response.getUpdateAt().before(DateUtils.localDateTimeToDate(workOrderInfo.getDealTime()))) {
                    needPush = 5;
                    return needPush;
                }
                // 2. 如果处理期间有修改  即更新时间在处理时间之后  则要看是否健管修改  如果非健管修改时间  则弹窗
                if (!CureReserveConstant.CONFIRM_TYPE_HELP_AGREE.equals(response.getDoctorConfirmType())
                        && !CureReserveConstant.CONFIRM_TYPE_HELP_AGREE.equals(response.getPatientConfirmType())) {
                    needPush = 5;
                }
            }
            if (StrUtil.isEmpty(response.getUnRevisitReason()) && CureReserveConstant.RESERVE_STATE_CANCEL.equals(response.getReserveState())) {
                if (response.getUpdateAt().after(DateUtils.localDateTimeToDate(workOrderInfo.getDealTime()))) {
                    needPush = 5;
                }
            }
        }
        return needPush;
    }

    @Override
    public Result<ProcessingWorkOrderGroupInfoVO> getGroupInfoV2(String groupId) {
        Long ucUserId = UserUtil.getUserId();
        DaDoctorAssistantVO daDoctorAssistant = daDoctorAssistantFacade.selectByUcUserId(ucUserId).getData();
        Ensure.that(daDoctorAssistant).isNotNull().orThrowBusinessException(BizCodeEnum.DA_NOT_EXIST);
        Long letaoUserId = leTaoOrgCenterFeignPlus.getLetaoUserIdByErpId(daDoctorAssistant.getErpId());
        Ensure.that(letaoUserId).isNotNull().orThrowBusinessException(BizCodeEnum.DA_NOT_EXIST);
        ProcessingWorkOrderGroupInfoVO vo = new ProcessingWorkOrderGroupInfoVO();
        //调用im服务(查询/加入)群聊
        GroupInfoVO workOrderGroupInfoVO = getGroupInfoVO(groupId);
        Long ucPatientId = Optional.ofNullable(workOrderGroupInfoVO).map(GroupInfoVO::getPatientInfo).map(GroupMemberInfoVO::getUcUserId).orElse(null);
        Long ucDoctorId = Optional.ofNullable(workOrderGroupInfoVO).map(GroupInfoVO::getDoctorInfo).map(DoctorInfoVO::getUcUserId).orElse(null);


        CommonResponse<PatientGroupChatIdDTO> gpoupIdResult = imServiceApi.getPatientGroupChatId(ucPatientId, ucDoctorId);
        vo.setGroupInfo(workOrderGroupInfoVO);
        vo.setAssistantPatientGroupId(Optional.ofNullable(gpoupIdResult.getData()).map(PatientGroupChatIdDTO::getPrivateGroupId).orElse(StringUtils.EMPTY));
        vo.setDoctorPatientGroupId(Optional.ofNullable(gpoupIdResult.getData()).map(PatientGroupChatIdDTO::getGroupId).orElse(StringUtils.EMPTY));
        WorkOrderInfoQueryReq req = new WorkOrderInfoQueryReq();
        if (ObjectUtil.notEqual(ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue(), workOrderGroupInfoVO.getGroupType()) && Objects.nonNull(ucPatientId) && Objects.nonNull(ucDoctorId)) {
            // 查询当前医患是否存在导诊群聊信息
            MedicalGuideRecordEntity medicalGuideRecord = medicalGuideRecordService.getByUcPatientIdAndUcDoctorId(ucPatientId, ucDoctorId);
            vo.setMedicalGuideGroupId(Optional.ofNullable(medicalGuideRecord).map(MedicalGuideRecordEntity::getGroupId).orElse(null));
        }
        if (ObjectUtil.equals(ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue(), workOrderGroupInfoVO.getGroupType())) {
            vo.setMedicalGuideGroupId(workOrderGroupInfoVO.getGroupId());
        }
        if (ObjectUtil.notEqual(ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue(), workOrderGroupInfoVO.getGroupType())) {
            req.setUcDoctorId(ucDoctorId);
        }
        req.setUcPatientId(ucPatientId);

        //关联工单只展示待处理、处理中工单
        req.setStateList(Lists.newArrayList(WorkOrderState.PENDING.getCode(), WorkOrderState.DOING.getCode()));
        req.setType(WorkOrderType.DA_FOLLOW.getCode());

        //导诊群只查询关联的导诊类型工单
        if (Objects.equals(ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue(), workOrderGroupInfoVO.getGroupType())) {
            req.setBusinessTypeList(Arrays.asList(WorkOrderBusinessType.GUIDE_CONSULT.getCode(), WorkOrderBusinessType.REQUIREMENT_TRACKING.getCode()));
        }

        //医生私聊群只查询关联的导诊类型工单、注册工单
        if (Objects.equals(ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue(), workOrderGroupInfoVO.getGroupType())) {
            req.setBusinessTypeList(Arrays.asList(WorkOrderBusinessType.BD_ASSISTANT.getCode(), WorkOrderBusinessType.DOCTOR_PRIVATE_CHAT.getCode(),
                    WorkOrderBusinessType.DOCTOR_REGISTER.getCode()));
        }
        cn.strong.common.base.Result<List<WorkOrderInfoRespDto>> workOrderListResult = workOrderCenterFeignClient.queryWorkOrder(req);

        //构造复诊提醒及所有返回工单
        List<WorkOrderInfoRespDto> workOrderInfoRespDtos = workOrderListResult.getData();
        List<WorkOrderInfoRespDto> workOrderInfoResultDtos = buildNewFollowAndReturnList(ucDoctorId, ucPatientId, workOrderInfoRespDtos);
        log.info("处理中工单页面信息-构造复诊提醒及所有返回工单信息:{}",workOrderInfoResultDtos);

        List<GroupWorkOrderVO> groupWorkOrderList = new ArrayList<>();
        List<GroupWorkOrderVO> dealWorkOrderList = new ArrayList<>();
        Map<String, Integer> activityFlagMap = getActivityFlagMap(workOrderInfoResultDtos);
        Boolean haveAutoCompleteWorkOrder = Boolean.FALSE;
        for (WorkOrderInfoRespDto workOrderInfoRespDto : workOrderInfoResultDtos) {
            GroupWorkOrderVO workOrderVO = buildGroupWorkOrderVOV2(workOrderInfoRespDto, activityFlagMap, daDoctorAssistant, letaoUserId);
            // 调用远程接口获取备注信息
            log.info("调用远程接口获取工单信息开始入参：{}", workOrderInfoRespDto.getId());
            cn.strong.common.base.Result<UpdateRemarkRecordReq> updateRemarkRecordReqResult = workOrderCenterFeignClient.queryUpdateById(workOrderInfoRespDto.getId());
            if (updateRemarkRecordReqResult != null) {
                if (updateRemarkRecordReqResult.getData() != null) {
                    workOrderVO.setUpdateRemarkRecordReq(updateRemarkRecordReqResult.getData());
                }
            }
            log.info("调用远程接口获取工单信息结束出参：{}", updateRemarkRecordReqResult.getData());

            List<Integer> autoCompleteList = Arrays.asList(StateTagEnum.AUTO_COMPLETE.getCode(), StateTagEnum.AUTO_COMPLETE_WITH_TRACE.getCode());
            if (Boolean.TRUE.equals(workOrderVO.getCurrentWorkOrderFlag()) && Objects.equals(workOrderVO.getWorkOrderStatus(), WorkOrderStateTypeEnum.DOING.getCode())) {
                if (Boolean.FALSE.equals(haveAutoCompleteWorkOrder) && autoCompleteList.contains(workOrderInfoRespDto.getStateTag())) {
                    log.info("存在自动完成的工单：{}", workOrderInfoRespDto.getId());
                    haveAutoCompleteWorkOrder = Boolean.TRUE;
                    vo.setTipMessage(com.drstrong.health.common.constant.WorkOrderConstant.WORKORDER_AUTO_COMPLETE_TIP_MESSAGE);
                }
                dealWorkOrderList.add(workOrderVO);
            } else if (Boolean.FALSE.equals(workOrderVO.getCurrentWorkOrderFlag()) && (Objects.equals(workOrderVO.getWorkOrderStatus(), WorkOrderStateTypeEnum.PENDING.getCode()) || Objects.equals(workOrderVO.getWorkOrderStatus(), WorkOrderStateTypeEnum.DOING.getCode()))) {
                groupWorkOrderList.add(workOrderVO);
            }
            if (Objects.equals(WorkOrderBusinessType.DOCTOR_REGISTER.getCode(), workOrderInfoRespDto.getBusinessType())
            &&Objects.equals(WorkOrderType.DA_FOLLOW.getCode(),workOrderInfoRespDto.getType())) {
                //推送过BD工单就隐藏导航窗口
                cn.strong.common.base.Result<List<WorkOrderInfoRespDto>> result = workOrderCenterFeignClient.queryByParentId(workOrderInfoRespDto.getId());
                if (result.getSuccess() && CollectionUtils.isNotEmpty(result.getData())){
                    workOrderVO.setHideStatus(true);
                }
            }
        }
        // 创建时间排序
        if (CollectionUtils.isNotEmpty(groupWorkOrderList)) {
            groupWorkOrderList = groupWorkOrderList.stream().sorted(Comparator.comparing(GroupWorkOrderVO::getCreateAt, Comparator.nullsLast(Date::compareTo))).collect(Collectors.toList());
        }
        vo.setGroupWorkOrderList(groupWorkOrderList);

        if (CollectionUtils.isNotEmpty(dealWorkOrderList)) {
            dealWorkOrderList = dealWorkOrderList.stream().sorted(Comparator.comparing(GroupWorkOrderVO::getCreateAt, Comparator.nullsLast(Date::compareTo))).collect(Collectors.toList());
        }
        dealWorkOrderList.sort(Comparator.comparing((GroupWorkOrderVO i)-> i.getSuspendTag() == 0));
        // 设置医生医院配置信息
        dealWorkOrderList.forEach(order -> {
            HospitalFlagVO hospitalFlagVO = handHospitalFlag(order.getExtraInfo(), order.getBusinessType());
            BeanUtils.copyProperties(hospitalFlagVO, order);
        });
        vo.setDealWorkOrderList(dealWorkOrderList);
        //医生私聊群
        if (ObjectUtil.isNotNull(ucDoctorId)) {
            DoctorDaGroupVO doctorDaGroupInfo = imRemotePlus.getDoctorDaGroupInfo(ucDoctorId);
            if (ObjectUtil.isNotNull(doctorDaGroupInfo)) {
                List<GroupMemberInfoVO> daInfos = doctorDaGroupInfo.getDaInfos();
                if (CollUtil.isNotEmpty(daInfos) && daInfos.stream().anyMatch(i -> i.getUcUserId().equals(ucUserId)
                        && i.getIdentityType().equals(GroupMemberContant.DOCTOR_ASSISTANT) && (!i.getDeleteFlag() || ObjectUtil.isNull(i.getDeleteFlag())))) {
                    vo.setDoctorDaGroupId(doctorDaGroupInfo.getGroupId());
                }
            }
        }
        buildDoctorHospitalForMessage(ucDoctorId, vo);
        // 设置医生的全局诊费信息
        if (Objects.nonNull(vo.getGroupInfo().getDoctorInfo())) {
            List<GlobalConsultFeeResponse> queryGlobalConsultFee = cureFeignPlus.queryAllGlobalConsultFee(ucDoctorId, ConsultFeeConfigStatusEnum.ENABLED.getCode());
            // 根据类型进行map映射
            Map<Integer, List<GlobalConsultFeeResponse>> listMap = queryGlobalConsultFee.stream().collect(Collectors.groupingBy(GlobalConsultFeeResponse::getServiceType));
            // 设置图文问诊信息
            vo.getGroupInfo().getDoctorInfo().setDoctorDefaultConsultFeeConfigList(listMap.get(ConsultFeeConfigServiceTypeEnum.GRAPHIC_CONSULTATION.getValue()));
            // 设置电话问诊信息
            vo.getGroupInfo().getDoctorInfo().setDoctorPhoneDefaultConsultFeeConfigList(listMap.get(ConsultFeeConfigServiceTypeEnum.PHONE_CONSULTATION.getValue()));
            // 设置视频咨询
            vo.getGroupInfo().getDoctorInfo().setDoctorVideoDefaultConsultFeeConfigList(listMap.get(ConsultFeeConfigServiceTypeEnum.VIDEO_CONSULTATION.getValue()));
        }
        return Result.success(vo);
    }

    private void buildDoctorHospitalForMessage(Long ucDoctorId, ProcessingWorkOrderGroupInfoVO vo) {
        try{
            if (!Objects.isNull(ucDoctorId)) {
                List<Long> ucDoctorIds = new ArrayList<>();
                ucDoctorIds.add(ucDoctorId);
                // 获取 doctorId → HospitalConfigInfo 映射
                Map<Long, FollowupHospitalConfigResponse> doctorHospitalMap = getDoctorHospitalConfigMap(ucDoctorIds);

                // 填充 pending 工单
                if (vo.getGroupInfo() != null) {
                    FollowupHospitalConfigResponse info = doctorHospitalMap.get(ucDoctorId);
                    if (info != null) {
                        vo.getGroupInfo().setHospitalFollowName(StringUtil.isNotBlank(info.getSystemName()) ? info.getSystemName() : hospitalDefaultName);
                        vo.getGroupInfo().setHospitalFollowUrl(StringUtil.isNotBlank(info.getLogo()) ? info.getLogo() : hospitalDefaultUrl);
                    } else {
                        vo.getGroupInfo().setHospitalFollowName(hospitalDefaultName);
                        vo.getGroupInfo().setHospitalFollowUrl(hospitalDefaultUrl);
                    }
                }
            }
        }catch (Exception e){
            log.error("buildDoctorHospitalForMessage构建互联网信息失败");
        }
    }

    private List<WorkOrderInfoRespDto> buildNewFollowAndReturnList(Long ucDoctorId, Long ucPatientId, List<WorkOrderInfoRespDto> workOrderInfoRespDtos) {
        log.info("构造复诊提醒及所有返回工单入参ucDoctorId:{} ucPatientId:{} workOrderInfoRespDtos:{}", ucDoctorId, ucPatientId, workOrderInfoRespDtos);
        List<WorkOrderInfoRespDto> workOrderInfoResultDtos = new ArrayList<>(workOrderInfoRespDtos);
        //附加查询复诊提醒工单
        WorkOrderInfoQueryReq newFollowWorkOrderReq = new WorkOrderInfoQueryReq();
        newFollowWorkOrderReq.setUcDoctorId(ucDoctorId);
        newFollowWorkOrderReq.setStateList(Lists.newArrayList(WorkOrderState.PENDING.getCode(), WorkOrderState.DOING.getCode()));
        newFollowWorkOrderReq.setType(WorkOrderType.DA_FOLLOW.getCode());
        newFollowWorkOrderReq.setBusinessType(WorkOrderBusinessType.FOLLOWUP_REMINDER.getCode());
        //查询复诊提醒工单
        cn.strong.common.base.Result<List<WorkOrderInfoRespDto>> newFollowWorkOrder = workOrderCenterFeignClient.queryWorkOrder(newFollowWorkOrderReq);
        log.info("查询复诊提醒工单newFollowWorkOrderReq:{} newFollowWorkOrder:{}", newFollowWorkOrderReq, newFollowWorkOrder);
        if (Boolean.TRUE.equals(newFollowWorkOrder.getSuccess()) && CollectionUtils.isNotEmpty(newFollowWorkOrder.getData())) {
            // 一个医生存在多个复诊提醒工单
            Map<Long, WorkOrderInfoRespDto> newFollowWorkOrderMap = newFollowWorkOrder.getData().stream().collect(Collectors.toMap(WorkOrderInfoRespDto::getId, i -> i));
            List<Long> newFollowWorkOrderIdList = newFollowWorkOrder.getData().stream().map(WorkOrderInfoRespDto::getId).distinct().collect(Collectors.toList());
            List<Long> returnWorkOrderIds = new ArrayList<>();
            //没有患者，医生私聊群
            if (Objects.isNull(ucPatientId)) {
                returnWorkOrderIds.addAll(newFollowWorkOrderIdList);
                log.info("查询复诊提醒工单医生私聊获取工单信息returnWorkOrderIds:{} newFollowWorkOrderMap:{}", returnWorkOrderIds, newFollowWorkOrderMap);
            } else {
                //查询代办表，根据患者id（存remark），工单id，业务类型
                List<AdSubTaskRecord> adSubTaskRecords = adSubTaskRecordService.getBaseMapper().selectList(Wrappers.<AdSubTaskRecord>lambdaQuery()
                        .in(AdSubTaskRecord::getWorkOrderId, newFollowWorkOrderIdList)
                        .eq(AdSubTaskRecord::getBusinessType, AdSubTaskRecordBusinessTypeEnum.DA_CURE_RESERVE_ORDER.getDescription())
                        .like(AdSubTaskRecord::getRemarks, ucPatientId.toString())
                );
                if (CollectionUtils.isNotEmpty(adSubTaskRecords)) {
                    //整理工单id
                    List<Long> collect = adSubTaskRecords.stream().map(AdSubTaskRecord::getWorkOrderId).distinct().collect(Collectors.toList());
                    returnWorkOrderIds.addAll(collect);
                }
                log.info("查询代办表，构造返回参数adSubTaskRecords:{} returnWorkOrderIds:{}", adSubTaskRecords, returnWorkOrderIds);
            }

            //查询过滤工单id，并去重
            if (CollectionUtils.isNotEmpty(returnWorkOrderIds)) {
                for (Long workOrderId : returnWorkOrderIds) {
                    if (Objects.nonNull(newFollowWorkOrderMap.get(workOrderId))) {
                        workOrderInfoResultDtos.add(newFollowWorkOrderMap.get(workOrderId));
                    }
                }
            }
        }

        log.info("构造复诊提醒及所有返回工单出参workOrderInfoResultDtos：{}", workOrderInfoResultDtos.stream().distinct().collect(Collectors.toList()));
        return workOrderInfoResultDtos.stream().distinct().collect(Collectors.toList());
    }

    @Override
    public Integer getStateByWorkOrderId(Long workOrderId) {
        WorkOrderInfoResp workOrderInfoResp = workOrderCenterFeignPlus.queryById(workOrderId);
        return workOrderInfoResp.getState();
    }

    @Override
    public void rollbackWorkOrder(Integer allocateTag, Integer rollbackDetailType, List<WorkOrderInfoRespDto> dtoList, Boolean hasForceRollback) {
        if (CollUtil.isEmpty(dtoList)) {
            log.info("rollbackWorkOrder回滚列表为空");
            return;
        }
        // 处理回滚
        log.info("rollbackWorkOrder 开始处理回滚, hasForceRollback={}, rollbackDetailType={}, rollbackDetailTypeValue={}", hasForceRollback, rollbackDetailType, RollBackDetailTypeEnum.getValueByCode(rollbackDetailType));
        doHandleRollBack(allocateTag, rollbackDetailType, dtoList, hasForceRollback);
    }

    private void doHandleRollBack(Integer allocateTag, Integer rollbackDetailType, List<WorkOrderInfoRespDto> dtoList, boolean hasForceRollback) {
        DistributeRollbackReq req = new DistributeRollbackReq();
        req.setEventName(WorkOrderCenterEventTypeEnum.DISTRIBUTE_ROLLBACK_EVENT.getValue());
        req.setTenantId(DockingConstant.TENANT_ID);
        req.setRequestId(IdWorker.getId());
        if (hasForceRollback) {
            req.setHasForceRollback(true);
        }
        List<DistributeRollbackDTO> distributeRollbackList = new ArrayList<>();
        List<WorkOrderInfoRespDto> rollBackList = new ArrayList<>();
        for (WorkOrderInfoRespDto dto : dtoList) {
            DistributeRollbackDTO distributeRollbackDto = new DistributeRollbackDTO();
            distributeRollbackDto.setWorkOrderId(dto.getId());
            distributeRollbackDto.setAllocateTag(allocateTag == null ? getWorkOrderAllocateTag(dto) : allocateTag);
            distributeRollbackDto.setContent(buildWorkOrderContent(distributeRollbackDto.getAllocateTag(), rollbackDetailType, dto));
            distributeRollbackList.add(distributeRollbackDto);
            try {
                if (Objects.equals(dto.getBusinessType(), WorkOrderBusinessTypeEnum.WATI_REPLY_PATIENT.getCode())) {
                    log.info("工单回滚处理私聊工单标记，工单相关信息：{}", dto);
                    HealthExtraInfo healthExtraInfo = JSON.parseObject(dto.getExtraInfo(), HealthExtraInfo.class);
                    this.updatePrivateChatWorkOrderFlag(healthExtraInfo.getUcDoctorId(), healthExtraInfo.getUcPatientId(), DoctorAssistantCommonConstant.DEFAULT_DOCTOR_ASSISTANT_UC_USER_ID);
                }
            } catch (Exception e) {
                log.warn("工单回滚私聊工单标记处理失败，工单相关信息：{}", dto);
            }

            if ((SuspendTagEnum.NOT_SUSPEND.getCode().equals(dto.getSuspendTag()) || hasForceRollback)){
                rollBackList.add(dto);
            }

        }
        req.setDistributeRollbackList(distributeRollbackList);
        log.info("调用中台批量回滚工单rollbackWorkOrder接口入参为 : {}", JSONObject.toJSON(req));
        workOrderCenterFeignClient.sendEventHandle((JSONObject) JSONObject.toJSON(req));
        // 满意度评价卡片推送逻辑
        dtoList.forEach(this::sendEvaluationPushMqMsg);

        rollBackList.forEach(o-> exitGroups(BeanUtil.toBean(o, WorkOrderInfoResp.class), null));

    }

    @Override
    public Integer getWorkOrderAllocateTag(WorkOrderInfoRespDto dto) {
        int allocateTag = com.drstrong.health.common.constant.WorkOrderConstant.ALLOCATE_TAG_NOT_DEAL;
        if (Objects.equals(dto.getState(), WorkOrderStateTypeEnum.DOING.getCode())) {
            LocalDateTime recentCommunicateTime = getRecentCommunicateTime(dto, Boolean.TRUE);
            // 如果最后一次交流时间在分配时间和处理时间中间，判定为有处理
            if (recentCommunicateTime == null || recentCommunicateTime.isBefore(dto.getStartTime())) {
                allocateTag = com.drstrong.health.common.constant.WorkOrderConstant.ALLOCATE_TAG_DEAL_NOT_COMMUNICATE;
            } else {
                allocateTag = com.drstrong.health.common.constant.WorkOrderConstant.ALLOCATE_TAG_DEAL_COMMUNICATE;
            }
        }
        return allocateTag;
    }

    private WorkOrderContent buildWorkOrderContent(Integer allocateTag, Integer rollbackDetailType, WorkOrderInfoRespDto dto) {
        HealthExtraInfo info = JSON.parseObject(dto.getExtraInfo(), HealthExtraInfo.class);
        WorkOrderContent content = new WorkOrderContent();
        if (allocateTag != com.drstrong.health.common.constant.WorkOrderConstant.ALLOCATE_TAG_NOT_DEAL) {
            content.setProcessorName(info.getAcceptorName());
        }
        content.setOperateTime(new Date());
        content.setOperateAccount("系统");
        content.setOperateAction(OperateActionEnum.ALLOCATE_AGAIN.getCode());
        content.setDetail(String.format(com.drstrong.health.common.constant.WorkOrderConstant.ROLLBACK_RETAIL, getStrByAllocateTag(allocateTag), getStrByRollbackDetailType(rollbackDetailType)));
        content.setReason(getStrByRollbackDetailType(rollbackDetailType));
        return content;
    }

    @Override
    public LocalDateTime getRecentCommunicateTime(WorkOrderInfoRespDto dto, Boolean flag) {
        HealthExtraInfo info = JSON.parseObject(dto.getExtraInfo(), HealthExtraInfo.class);
        log.info("getRecentCommunicateTime HealthExtraInfo信息为：{}", info);
        if (info == null || StringUtils.isBlank(info.getErpSn())) {
            return null;
        }
        DaDoctorAssistantVO daDoctorAssistant = daDoctorAssistantFeignPlus.selectByErpId(info.getErpSn());
        Long daUcUserId = daDoctorAssistant.getUcUserId();
        // 获取最近的虚拟电话时间
        LocalDateTime recentTcccTime = getRecentTcccTime(info, daUcUserId);
        // 获取工单相关的群组id集合
        List<String> groupIdList = new ArrayList<>();
        if (flag) {
            groupIdList = getAllGroupIdListV2(info, dto);
        }else {
            groupIdList = getAllGroupIdList(info, dto);
        }
        // 获取最近的发送消息时间
        LocalDateTime recentChatTime = getRecentChatTime(daUcUserId, groupIdList);
        // 获取工单处理期间最近发送的短信消息
        LocalDateTime smsTime = getSmsSendTime(info,daUcUserId);
        return getRecentTime(recentTcccTime, recentChatTime,smsTime);
    }

    private LocalDateTime getSmsSendTime(HealthExtraInfo info, Long daUcUserId) {
        LocalDateTime recentSmsTime = null;
        //查询发送给患者的短信
        List<SmsInfoResponse> patientSend = iSmsInfoService.getBySendAndReceive(daUcUserId, info.getUcPatientId());
        Date patientTime = null;
        Date doctorTime = null;
        if (CollectionUtil.isNotEmpty(patientSend)){
            patientTime =patientSend.get(0).getSendTime();
        }
        //查询发送给医生的短信
        List<SmsInfoResponse> doctorSend = iSmsInfoService.getBySendAndReceive(daUcUserId, info.getUcDoctorId());
        if (CollectionUtil.isNotEmpty(doctorSend)){
            doctorTime = doctorSend.get(0).getSendTime();
        }
        patientTime = Optional.ofNullable(patientTime).orElse(new Date(0));
        doctorTime = Optional.ofNullable(doctorTime).orElse(new Date(0));

        recentSmsTime = patientTime.after(doctorTime) ? DateUtil.getLocalDateTimeByTimestamp(patientTime.getTime()):DateUtil.getLocalDateTimeByTimestamp(doctorTime.getTime());
        return recentSmsTime;
    }


    @Override
    public Integer getIsHaveDoingWorkOrderByUserId(QueryHaveDoingWorkOrderRequest request) {
//        Ensure.that(request.getUcPatientId()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Long ucUserId = UserUtil.getUserId();
        DaDoctorAssistantVO vo = daDoctorAssistantFeignPlus.selectByUcUserId(ucUserId);
        Long letaoUserId = leTaoOrgCenterFeignPlus.getLetaoUserIdByErpId(vo.getErpId());
        QueryWorkOrderListReq req = new QueryWorkOrderListReq();
        req.setBelongUserId(letaoUserId);
        req.setUcPatientId(request.getUcPatientId());
        if (request.getUcDoctorId() != null) {
            req.setUcDoctorId(request.getUcDoctorId());
        }
        req.setState(WorkOrderStateTypeEnum.DOING.getCode());
        List<WorkOrderInfoResp> list = workOrderCenterFeignPlus.queryList(req);
        log.info("根据用户信息查询当前健管是否存在处理中的工单-查询工单信息:{}",list);
        //如果存在复诊提醒工单，1.查询是否是三方群（医患ucUserId都有），2.并且子任务都已完成，都满足则list.size()-1
        if (CollectionUtils.isNotEmpty(list) && Objects.nonNull(request.getUcDoctorId()) && Objects.nonNull(request.getUcPatientId())) {
            List<WorkOrderInfoResp> followupReminderOrderList = list.stream().filter(i -> Objects.equals(i.getBusinessType(), WorkOrderBusinessType.FOLLOWUP_REMINDER.getCode())).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(followupReminderOrderList)) {
                //获取工单id，查询子任务存在未完成
                List<Long> followupWorkIds = followupReminderOrderList.stream().map(WorkOrderInfoResp::getId).collect(Collectors.toList());
                List<AdSubTaskRecord> adSubTaskRecords = adSubTaskRecordService.list(Wrappers.<AdSubTaskRecord>lambdaQuery()
                        .in(AdSubTaskRecord::getWorkOrderId, followupWorkIds)
                        .eq(AdSubTaskRecord::getRemarks,request.getUcPatientId().toString())
                        .eq(AdSubTaskRecord::getDelFlag, 0)
                        .ne(AdSubTaskRecord::getTaskStatus, SubTaskStatusEnum.FINISHED_STR.getCode())
                        .ne(AdSubTaskRecord::getTaskStatus, SubTaskStatusEnum.NO_EFFECT_STR.getCode())
                        .ne(AdSubTaskRecord::getParentTaskId, 0)
                );
                log.info("根据用户信息查询当前健管是否存在处理中的工单-查询子代办信息：{} 工单id:{}",adSubTaskRecords,followupWorkIds);
                if (CollectionUtils.isEmpty(adSubTaskRecords)) {
                    //不存在未完成的
                    list.removeAll(followupReminderOrderList);
                }
            }
        }
        log.info("根据用户信息查询当前健管是否存在处理中的工单-返回最后工单信息:{}",list);
        return CollUtil.isEmpty(list) ? YesNoEnum.NO.getValue() : YesNoEnum.YES.getValue();
    }

    @Override
    public void trimAllotWorkOrderListByErpId(String erpId) {
        String erpIdKey = RedisKeyGenerator.genDoctorAssistantWaitingForAllotKey(erpId);
        if (Boolean.TRUE.equals(redisTemplate.hasKey(erpIdKey)) && redisTemplate.opsForList().size(erpIdKey) != null) {
            redisTemplate.opsForList().trim(erpIdKey, 1, 0);
        }
    }

    /**
     * @title 对比获取最近的时间
     * @description
     * @author liping
     * @create 2023/12/2
     * @version 1.0
     * @param[1] recentTcccTime
     * @param[2] recentChatTime
     * @return LocalDateTime
     */
    private LocalDateTime getRecentTime(LocalDateTime recentTcccTime, LocalDateTime recentChatTime,LocalDateTime recentSmsTime) {
        //将非null的时间收集到集合中
        List<LocalDateTime> nonNullTimes = Arrays.asList(recentChatTime, recentTcccTime, recentSmsTime).stream().filter(Objects::nonNull).collect(Collectors.toList());

        if (nonNullTimes.isEmpty()){
            return null;
        }
        return nonNullTimes.stream().max(Comparator.naturalOrder()).orElse(null);
    }

    /**
     * @title 获取最近的发送消息时间
     * @description
     * @author liping
     * @create 2023/12/2
     * @version 1.0
     * @param[1] daUcUserId
     * @param[2] groupIdList
     * @return LocalDateTime
     */
    private LocalDateTime getRecentChatTime(Long daUcUserId, List<String> groupIdList) {
        LocalDateTime recentChatTime = null;
        try {
            log.info("获取工单处理期间医生助手最近的一条聊天信息 :{}", groupIdList);
            ChatRecordDTO chatRecordDto = imFeignPro.getRecentCommunicateMsg(groupIdList, daUcUserId, AccountTypeEnum.DOCTOR_ASSISTANT.getValue(), null, notMsgTypeList);
            recentChatTime = DateUtil.getLocalDateTimeByTimestamp(chatRecordDto.getTimestamp());
            log.info("获取工单处理期间医生助手聊天信息 response:{}", chatRecordDto);
        }catch (Exception e){
            log.error("获取聊天信息失败 e:{}",e.getMessage());
        }
        return recentChatTime;
    }


    /**
     * @title 获取最近的虚拟电话时间
     * @description
     * @author liping
     * @create 2023/12/2
     * @version 1.0
     * @param[1] info
     * @param[2] daUcUserId
     * @return LocalDateTime
     */
    private LocalDateTime getRecentTcccTime(HealthExtraInfo info, Long daUcUserId) {
        LocalDateTime recentTcccTime = null;
        try {
            TcccTimeRequest request = TcccTimeRequest.builder()
                    .ucUserFirst(daUcUserId)
                    .ucUserSecond(info.getUcPatientId())
                    .chatTime(0L)
                    .build();
            CdrVO patientCdrVO = tcccRecordApi.findTcccEndTimeByUcCallerIdAndUcCalleeIdOneWay(request);
            log.info("获取工单处理期间医生助手拨打患者虚拟电话，req:{}, resp:{}", request, patientCdrVO);
            request.setUcUserSecond(info.getUcDoctorId());
            CdrVO doctorCdrVO = tcccRecordApi.findTcccEndTimeByUcCallerIdAndUcCalleeIdOneWay(request);
            log.info("获取工单处理期间医生助手拨打医生虚拟电话，req:{}, resp:{}", request, doctorCdrVO);
            request.setUcUserSecond(info.getUcBDId());
            CdrVO bdCdrVO = tcccRecordApi.findTcccEndTimeByUcCallerIdAndUcCalleeIdOneWay(request);
            log.info("获取工单处理期间医生助手拨打医生虚拟电话，req:{}, resp:{}", request, bdCdrVO);
            Date patientDate = Optional.ofNullable(patientCdrVO).map(CdrVO::getEndTime).orElse(new Date(0));
            Date doctorDate = Optional.ofNullable(doctorCdrVO).map(CdrVO::getEndTime).orElse(new Date(0));
            Date bdDate = Optional.ofNullable(bdCdrVO).map(CdrVO::getEndTime).orElse(new Date(0));
            recentTcccTime = patientDate.after(doctorDate) ? DateUtil.getLocalDateTimeByTimestamp(patientDate.after(bdDate) ? patientDate.getTime() : bdDate.getTime()) : DateUtil.getLocalDateTimeByTimestamp(doctorDate.after(bdDate) ? doctorDate.getTime() : bdDate.getTime());
        }catch (Exception e){
            log.error("获取通话信息失败 e:{}",e.getMessage());
        }
        return recentTcccTime;
    }

    /**
     * @title 获取工单相关的群组id集合
     * @description
     * @author liping
     * @create 2023/12/2
     * @version 1.0
     * @param[1] info
     * @return List<String>
     */
    private List<String> getAllGroupIdList(HealthExtraInfo info, WorkOrderInfoRespDto dto) {
        // 医生私聊群 特殊处理
        if (Objects.equals(dto.getBusinessType(), WorkOrderBusinessType.DOCTOR_PRIVATE_CHAT.getCode())) {
            return Arrays.asList(info.getAssistantDoctorGroupId());
        }
        //复诊提醒工单，查询父子工单
        if (Objects.equals(dto.getBusinessType(), WorkOrderBusinessType.FOLLOWUP_REMINDER.getCode())) {
            return buildFollowupRollbackGroupIds(dto);
        }
        String privateGroupId = info.getAssistantPatientGroupId();
        String doctorPatientGroupId = info.getDoctorPatientGroupId();
        if (StringUtils.isBlank(privateGroupId) || StringUtils.isBlank(doctorPatientGroupId)) {
            PatientGroupChatIdDTO groupInfo = workOrderEventParent.getGroupInfo(info.getUcPatientId(), info.getUcDoctorId());
            privateGroupId = groupInfo.getPrivateGroupId();
            doctorPatientGroupId = groupInfo.getGroupId();
        }
        List<String> groupIdList = Stream.of(privateGroupId, doctorPatientGroupId, info.getGuideConsultGroupId()).filter(Objects::nonNull).collect(Collectors.toList());
        return groupIdList;
    }

    private List<String> getAllGroupIdListV2(HealthExtraInfo info, WorkOrderInfoRespDto dto) {
        // 医生私聊群 特殊处理
        if (Objects.equals(dto.getBusinessType(), WorkOrderBusinessType.DOCTOR_PRIVATE_CHAT.getCode()) || Objects.equals(dto.getBusinessType(), WorkOrderBusinessType.DOCTOR_REGISTER.getCode())) {
            return Arrays.asList(info.getAssistantDoctorGroupId());
        }
        //复诊提醒工单，查询父子工单
        if (Objects.equals(dto.getBusinessType(), WorkOrderBusinessType.FOLLOWUP_REMINDER.getCode())) {
            return buildFollowupRollbackGroupIds(dto);
        }
        String privateGroupId = info.getAssistantPatientGroupId();
        String doctorPatientGroupId = info.getDoctorPatientGroupId();
        String assistantDoctorGroupId = info.getAssistantDoctorGroupId();
        String guideConsultGroupId = info.getGuideConsultGroupId();
        if (info.getUcPatientId() != null && (StringUtils.isBlank(privateGroupId) || StringUtils.isBlank(doctorPatientGroupId))) {
            PatientGroupChatIdDTO groupInfo = workOrderEventParent.getGroupInfo(info.getUcPatientId(), info.getUcDoctorId());
            privateGroupId = groupInfo.getPrivateGroupId();
            doctorPatientGroupId = groupInfo.getGroupId();
        }
        // 医生助手群上面接口不返回，单独查一次
        if (info.getUcDoctorId() != null  && StringUtils.isBlank(assistantDoctorGroupId)) {
            assistantDoctorGroupId = imRemotePlus.getDoctorDaGroupId(info.getUcDoctorId());
        }
        List<String> groupIdList = Stream.of(privateGroupId, doctorPatientGroupId, assistantDoctorGroupId, guideConsultGroupId).filter(Objects::nonNull).collect(Collectors.toList());
        return groupIdList;
    }

    private List<String> buildFollowupRollbackGroupIds(WorkOrderInfoRespDto dto) {
        List<String> groupIdList = new ArrayList<>();
        List<AdSubTaskRecord> list = adSubTaskRecordService.list(Wrappers.<AdSubTaskRecord>lambdaQuery()
                .eq(AdSubTaskRecord::getWorkOrderId, dto.getId())
                .eq(AdSubTaskRecord::getDelFlag, 0)
        );
        if (CollectionUtils.isNotEmpty(list)) {
            List<AdSubTaskRecord> doctorRecordList = list.stream().filter(i -> Objects.equals(i.getParentTaskId(), 0L)).collect(Collectors.toList());
            List<AdSubTaskRecord> patientRecordList = list.stream().filter(i -> !Objects.equals(i.getParentTaskId(), 0L)).collect(Collectors.toList());
            log.info("复诊提醒工单回滚父子工单数据doctorRecordList：{} patientRecordList：{}", doctorRecordList, patientRecordList);
            if (CollectionUtils.isEmpty(doctorRecordList) || CollectionUtils.isEmpty(patientRecordList)) {
                return Collections.emptyList();
            }
            Long ucDoctorId = Long.valueOf(doctorRecordList.get(0).getBusinessId());
            //获取医生私聊群
            PatientGroupChatIdDTO doctorChatGroup = imFeignPro.getPatientGroupChatIdByGroupType(null, ucDoctorId, ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue());
            if (Objects.nonNull(doctorChatGroup) && StringUtils.isNotBlank(doctorChatGroup.getDoctorGroupId())) {
                groupIdList.add(doctorChatGroup.getDoctorGroupId());
            }
            //获取子工单患者群
            for (AdSubTaskRecord patientRecord : patientRecordList) {
                PatientGroupChatIdDTO groupInfo = workOrderEventParent.getGroupInfo(Long.valueOf(patientRecord.getRemarks()), ucDoctorId);
                groupIdList.add(groupInfo.getGroupId());
                groupIdList.add(groupInfo.getPrivateGroupId());
                groupIdList.add(groupInfo.getDoctorGroupId());
            }
        }
        List<String> groupList = groupIdList.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        log.info("复诊提醒工单回滚父子工单数据群组数据：{}", groupList);
        return groupList;
    }

    private String getStrByRollbackDetailType(Integer rollbackDetailType) {
        return RollBackDetailTypeEnum.getValueByCode(rollbackDetailType);
//        switch (rollbackDetailType) {
//            case com.drstrong.health.common.constant.WorkOrderConstant.PENDING_OVER_TIME:
//                rollbackDetailTypeStr = com.drstrong.health.common.constant.WorkOrderConstant.PENDING_OVER_TIME_STR;
//                break;
//            case com.drstrong.health.common.constant.WorkOrderConstant.PENDING_OVER_THREE_TIME:
//                rollbackDetailTypeStr = com.drstrong.health.common.constant.WorkOrderConstant.PENDING_OVER_THREE_TIME_STR;
//                break;
//            case com.drstrong.health.common.constant.WorkOrderConstant.DEAL_TO_REST:
//                rollbackDetailTypeStr = com.drstrong.health.common.constant.WorkOrderConstant.DEAL_TO_REST_STR;
//                break;
//            case com.drstrong.health.common.constant.WorkOrderConstant.DOING_OVER_THRESHOLD_VALUE:
//                rollbackDetailTypeStr = com.drstrong.health.common.constant.WorkOrderConstant.DOING_OVER_THRESHOLD_VALUE_STR;
//                break;
//            case com.drstrong.health.common.constant.WorkOrderConstant.DOING_OVER_TIME:
//                rollbackDetailTypeStr = com.drstrong.health.common.constant.WorkOrderConstant.DOING_OVER_TIME_STR;
//                break;
//            case com.drstrong.health.common.constant.WorkOrderConstant.DOING_SUSPEND_ROLLBACK:
//                rollbackDetailTypeStr = com.drstrong.health.common.constant.WorkOrderConstant.DOING_SUSPEND_ROLLBACK_STR;
//                break;
//            case com.drstrong.health.common.constant.WorkOrderConstant.DEAL_FORCE_REST:
//                rollbackDetailTypeStr = com.drstrong.health.common.constant.WorkOrderConstant.DEAL_FORCE_REST_STR;
//                break;
//            default:
//                rollbackDetailTypeStr = "";
//                break;
//        }
//        return rollbackDetailTypeStr;
    }

    private String getStrByAllocateTag(Integer allocateTag) {
        String allocateTagStr;
        switch (allocateTag) {
            case com.drstrong.health.common.constant.WorkOrderConstant.ALLOCATE_TAG_NOT_DEAL:
                allocateTagStr = com.drstrong.health.common.constant.WorkOrderConstant.ALLOCATE_TAG_NOT_DEAL_STR;
                break;
            case com.drstrong.health.common.constant.WorkOrderConstant.ALLOCATE_TAG_DEAL_NOT_COMMUNICATE:
                allocateTagStr = com.drstrong.health.common.constant.WorkOrderConstant.ALLOCATE_TAG_DEAL_NOT_COMMUNICATE_STR;
                break;
            case com.drstrong.health.common.constant.WorkOrderConstant.ALLOCATE_TAG_DEAL_COMMUNICATE:
                allocateTagStr = com.drstrong.health.common.constant.WorkOrderConstant.ALLOCATE_TAG_DEAL_COMMUNICATE_STR;
                break;
            default:
                allocateTagStr = "";
                break;
        }
        return allocateTagStr;
    }

    /**
     * 每天8点定时任务，从准备好的数据中搜索需要生成复诊提醒工单的数据
     */
    private void createFollowUpRemindWorkOrder() {
        //从准备好的数据中搜索需要生成复诊提醒工单的数据
        List<DaWorkOrderDataRecordEntity> workOrderDataRecordList = daWorkOrderDataRecordService.getFollowUpRemindData();
        if(CollectionUtils.isEmpty(workOrderDataRecordList)){
            log.info("需要生成复诊提醒工单的数据为空！");
            return;
        }
        workOrderDataRecordList.forEach(wodr -> {
            FollowUpRemindCreateMqMsg followUpRemindCreateMqMsg = new FollowUpRemindCreateMqMsg();
            followUpRemindCreateMqMsg.setPatientMedicationScheduleId(wodr.getBusinessId());
            followUpRemindCreateMqMsg.setUcPatientId(wodr.getUcPatientId());
            followUpRemindCreateMqMsg.setUcDoctorId(wodr.getUcDoctorId());
            followUpRemindCreateMqMsg.setEventName(wodr.getWorkOrderEventName());
            mqMessageHandler.sendMsg(sendTopic, followUpRemindMqTag, followUpRemindCreateMqMsg);
            // 发送复诊提醒模板消息
            sendReminderTemplateMsg(wodr);
        });
        daWorkOrderDataRecordService.updateWorkOrderDataRecordByIds(
                workOrderDataRecordList.stream().map(DaWorkOrderDataRecordEntity::getId).collect(Collectors.toList()),
                DaWorkOrderDataRecordEntity.WORK_ORDER_STATUS_SENT
        );
    }


    /**
     * 每天8点定时任务，生成有效判定工单
     */
    private void createEffectivenessWorkOrder() {
        //1.搜索用药周期符合条件的处方
        List<PatientMedicationSchedule> patientMedicationScheduleList = recomFeignPlus.getFollowUpRemindSchedule();
        patientMedicationScheduleList = patientMedicationScheduleList.stream()
                .filter(i->Arrays.asList(PrescriptionTypeEnum.CHINESE_PRESCRIPTION_TYPE.getCode(),PrescriptionTypeEnum.WESTERN_PRESCRIPTION_TYPE.getCode()).contains(i.getPrescriptionType()))
                .collect(Collectors.toList());
        //2.查处处方判定表
        List<Long> ids = patientMedicationScheduleList.stream().map(PatientMedicationSchedule::getId).collect(Collectors.toList());
        PrescriptionEffectivenessRequest request = new PrescriptionEffectivenessRequest();
        request.setMedicationScheduleIdList(ids);
        request.setFinalResultList(PrescriptionEffectivenessRequest.HAVE_FINAL_RESULT_LIST);
        List<PrescriptionEffectivenessDTO>  prescriptionEffectivenessDTOS = recomFeignPlus.selectPrescriptionEffectivenessDTOByPrescriptionEffectivenessRequest(request);
        Map<Long,PrescriptionEffectivenessDTO> prescriptionEffectivenessDTOMap =
                prescriptionEffectivenessDTOS.stream()
                        .collect(Collectors.toMap(PrescriptionEffectivenessDTO::getMedicationScheduleId,i->i));
        //3.过滤掉判断过的随访计划
        patientMedicationScheduleList.removeIf(schedule -> {
            return Objects.nonNull(prescriptionEffectivenessDTOMap.get(schedule.getId()));
        });
        //4.发送工单事件
        patientMedicationScheduleList.forEach(patientMedicationSchedule -> {
            EffectivenessCreateMqMsg effectivenessCreateMqMsg = new EffectivenessCreateMqMsg();
            effectivenessCreateMqMsg.setUcPatientId(patientMedicationSchedule.getUcPatientId());
            effectivenessCreateMqMsg.setUcDoctorId(patientMedicationSchedule.getUcDoctorId());
            effectivenessCreateMqMsg.setEventName(WorkOrderEventConst.EFFECTIVENESS_CREATE_EVENT);
            effectivenessCreateMqMsg.setPatientMedicationScheduleId(String.valueOf(patientMedicationSchedule.getId()));
            effectivenessCreateMqMsg.setPrescriptionId(patientMedicationSchedule.getPrescriptionId());
            effectivenessCreateMqMsg.setRecommendSerialNumber(patientMedicationSchedule.getSerialNumber());

            mqMessageHandler.sendMsg(sendTopic, effectivenessMqTag, effectivenessCreateMqMsg);
        });
        //5.插入数据准备表
        saveBatchWorkOrderRecordListByBusinesInfo(patientMedicationScheduleList,WorkOrderEventConst.EFFECTIVENESS_CREATE_EVENT);
    }

    private void sendReminderTemplateMsg(DaWorkOrderDataRecordEntity wodr) {
        SendReminderTemplateMqMsg msg = new SendReminderTemplateMqMsg();
        msg.setUcDoctorId(wodr.getUcDoctorId());
        msg.setUcPatientId(wodr.getUcPatientId());
        mqMessageHandler.sendMsg(sendReminderTemplateMsgTopic, null, msg);
    }

    /**
     * 准备复诊提醒工单数据 {@link WorkOrderBusinessType#REMINDER}
     */
    private void preFollowUpRemindData() {
        //1.搜索用药周期符合条件的处方
        List<PatientMedicationSchedule> patientMedicationScheduleList = recomFeignPlus.getFollowUpRemindSchedule();
        //排除过期的用药周期
        patientMedicationScheduleList = patientMedicationScheduleList.stream().filter(i->Objects.equals(i.getExpiredFlag(),0)).collect(Collectors.toList());
        Set<Long> patientIdSet = patientMedicationScheduleList.stream().map(PatientMedicationSchedule::getUcPatientId).collect(Collectors.toSet());
        //2.根据医患关系查询问诊单，续方申请，预约单
        //问诊单
        if (CollectionUtils.isEmpty(patientIdSet)){
            return;
        }
        List<CureConsultPatientDateVO> yesterdayCureConsults = cureFeignPlus.getYesterdayCureConsults(patientIdSet);
        //续方申请
        List<MedicationRequireBO> yesterdayMedicationRequires = recomFeignPlus.getYesterdayMedicationRequires(patientIdSet);
        //预约单
        List<CureReserveWorkOrderDTO> yesterdayCureReserves = cureFeignPlus.getYesterdayCureReserves(patientIdSet);
        //3.剔除有问诊单或者续方申请或者预约单的周期
        List<PatientMedicationSchedule> resultSchedules = filterMedicationSchedule(patientMedicationScheduleList, yesterdayCureConsults, yesterdayMedicationRequires, yesterdayCureReserves);
        //4.准备好的数据入库
        saveBatchWorkOrderRecordList(resultSchedules,WorkOrderBusinessType.REMINDER);
    }


    /**
     * 批量保存
     */
    private <T> void saveBatchWorkOrderRecordListByBusinesInfo(List<T> resultSchedules, String eventName) {
        List<DaWorkOrderDataRecordEntity> workOrderDataRecordList = Lists.newArrayListWithExpectedSize(resultSchedules.size());
        resultSchedules.forEach(rs -> {
            DaWorkOrderDataRecordEntity workOrderDataRecordEntity = new DaWorkOrderDataRecordEntity();
            workOrderDataRecordEntity.setCreatedAt(new Date());
            workOrderDataRecordEntity.setChangedAt(new Date());
            workOrderDataRecordEntity.setDelFlag(DelFlagEnum.NO.getValue());
            workOrderDataRecordEntity.setWorkOrderEventName(eventName);
            switch (eventName) {
                case WorkOrderEventConst.EFFECTIVENESS_CREATE_EVENT:
                    if (rs instanceof PatientMedicationSchedule) {
                        PatientMedicationSchedule medicationSchedule = (PatientMedicationSchedule) rs;
                        workOrderDataRecordEntity.setWorkOrderBusinessType(WorkOrderBusinessType.EFFECTIVENESS.getCode());
                        workOrderDataRecordEntity.setPatientId( medicationSchedule.getPatientId());
                        workOrderDataRecordEntity.setUcPatientId( medicationSchedule.getUcPatientId());
                        workOrderDataRecordEntity.setDoctorId( medicationSchedule.getDoctorId());
                        workOrderDataRecordEntity.setUcDoctorId(medicationSchedule.getUcDoctorId());
                        workOrderDataRecordEntity.setBusinessId(medicationSchedule.getId().toString());
                        workOrderDataRecordEntity.setWorkOrderStatus(DaWorkOrderDataRecordEntity.WORK_ORDER_STATUS_SENT);
                        workOrderDataRecordEntity.setBusinessType(1);
                    }
                    break;
                default:
                    log.error("saveBatchWorkOrderRecordListByBusinesInfo 未匹配到合适操作类型, eventName={}", eventName);
            }
            workOrderDataRecordList.add(workOrderDataRecordEntity);
        });
        daWorkOrderDataRecordService.saveBatch(workOrderDataRecordList);
    }

    /**
     * 批量保存
     * @param resultSchedules
     */
    private void saveBatchWorkOrderRecordList(List<PatientMedicationSchedule> resultSchedules,WorkOrderBusinessType WorkOrderBusinessType) {
        List<DaWorkOrderDataRecordEntity> workOrderDataRecordList = Lists.newArrayListWithExpectedSize(resultSchedules.size());
        resultSchedules.forEach(rs->{
            DaWorkOrderDataRecordEntity workOrderDataRecordEntity = new DaWorkOrderDataRecordEntity();
            workOrderDataRecordEntity.setWorkOrderBusinessType(WorkOrderBusinessType.getCode());
            workOrderDataRecordEntity.setWorkOrderEventName(WorkOrderEventConst.FOLLOWUP_REMINDER_CREATE_EVENT);
            workOrderDataRecordEntity.setPatientId(rs.getPatientId());
            workOrderDataRecordEntity.setUcPatientId(rs.getUcPatientId());
            workOrderDataRecordEntity.setDoctorId(rs.getDoctorId());
            workOrderDataRecordEntity.setUcDoctorId(rs.getUcDoctorId());
            workOrderDataRecordEntity.setBusinessId(rs.getId().toString());
            //todo fant 添加常量类
            workOrderDataRecordEntity.setBusinessType(1);
            workOrderDataRecordEntity.setCreatedAt(new Date());
            workOrderDataRecordEntity.setChangedAt(new Date());
            workOrderDataRecordEntity.setDelFlag(DelFlagEnum.NO.getValue());
            workOrderDataRecordList.add(workOrderDataRecordEntity);
        });
        daWorkOrderDataRecordService.saveBatch(workOrderDataRecordList);
    }


    /**
     * 剔除有问诊单或者续方申请或者预约单的周期
     * @param patientMedicationScheduleList
     * @param yesterdayCureConsults
     * @param yesterdayMedicationRequires
     * @param yesterdayCureReserves
     * @return
     */
    private List<PatientMedicationSchedule> filterMedicationSchedule(List<PatientMedicationSchedule> patientMedicationScheduleList, List<CureConsultPatientDateVO> yesterdayCureConsults, List<MedicationRequireBO> yesterdayMedicationRequires, List<CureReserveWorkOrderDTO> yesterdayCureReserves) {
        List<PatientMedicationSchedule> resultSchedules = Lists.newArrayList();
        if(CollectionUtils.isEmpty(patientMedicationScheduleList)){
            return resultSchedules;
        }
        Set<String> yccUcPatientAndDoctorId = yesterdayCureConsults.stream().map(ycc -> ycc.getUcPatientId() + "-" + ycc.getUcDoctorId()).collect(Collectors.toSet());
        Set<String> ymrPatientIdAndDoctorId = yesterdayMedicationRequires.stream().map(ymr -> ymr.getPatientId() + "-" + ymr.getDoctorId()).collect(Collectors.toSet());
        Set<String> ycrUcPatientAndDoctorId = yesterdayCureReserves.stream().map(ycr -> ycr.getUcPatientId() + "-" + ycr.getUcDoctorId()).collect(Collectors.toSet());
        return patientMedicationScheduleList.stream().filter(pms -> {
            String ucPatientAndDoctorId = pms.getUcPatientId() + "-" + pms.getUcDoctorId();
            String patientAndDoctorId = pms.getPatientId() + "-" + pms.getDoctorId();
            return !(yccUcPatientAndDoctorId.contains(ucPatientAndDoctorId) || ymrPatientIdAndDoctorId.contains(patientAndDoctorId) || ycrUcPatientAndDoctorId.contains(ucPatientAndDoctorId));
        }).collect(Collectors.toList());
    }

    /**
     * @see FollowingPushCompletedEventDealImpl
     */
    private void sendFollowingPushCompletedEventMq(Long follUpPlanId,Long follUpPlanFlowId){

        FollowingPushCompletedEventReqMqMsg eventMqMsg = new FollowingPushCompletedEventReqMqMsg();
        eventMqMsg.setFollUpPlanId(follUpPlanId);
        eventMqMsg.setFollUpPlanFlowId(follUpPlanFlowId);
        log.info("sendFollowingPushCompletedEventMq msg:{}",JSONObject.toJSONString(eventMqMsg));
        mqMessageHandler.sendMsg(sendTopic,followingPushCompletedEventTag,eventMqMsg);
    }

    @Override
    public void createSignWorkOrder(Date timeFrom,Date timeTo) {
        if (Objects.equals(oldSignForOrderSwitch, YesNoEnum.NO.getValue())) {
            log.info("旧签收工单定时任务：旧签收工单开关关闭，流程结束");
            return;
        }
        if (timeFrom == null ||  timeTo == null){
            // Get the current date and time
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(new Date());

            // Get the previous day's date
            calendar.add(Calendar.DAY_OF_MONTH, -1);

            // Set the start time to 0:00:00
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            timeFrom = calendar.getTime();

            // Set the end time to 23:59:59
            calendar.set(Calendar.HOUR_OF_DAY, 23);
            calendar.set(Calendar.MINUTE, 59);
            calendar.set(Calendar.SECOND, 59);
            timeTo = calendar.getTime();
            //        cn.hutool.core.date.DateUtil.beginOfDay();
            //        cn.hutool.core.date.DateUtil.endOfDay();
        }
        List<OrderDeliveryDTO> orderDeliveryDTOList = plusRecommondOrderDeliveryDTOList(timeFrom, timeTo);
        orderDeliveryDTOList.forEach(i->{
            createWorkOrder(i.getSerialNumber(),i.getUcPatientId(),i.getUcDoctorId(),i.getPatientId(),i.getDoctorId(),i.getReceiverTime());
        });
    }

    private void createWorkOrder(String serialNumber, Long ucPatientId, Long ucDoctorId,Long patient,Long doctorId,Date receiverTime) {
        try {
            SignForCreateMqMsg signForCreateMqMsg = new SignForCreateMqMsg();
            signForCreateMqMsg.setSerialNumber(serialNumber);
            signForCreateMqMsg.setUcDoctorId(ucDoctorId);
            signForCreateMqMsg.setUcPatientId(ucPatientId);
            signForCreateMqMsg.setPatientId(patient);
            signForCreateMqMsg.setDoctorId(doctorId);
            signForCreateMqMsg.setSignForDate(receiverTime);
            mqMessageHandler.sendMsg(sendTopic,createMqTag,signForCreateMqMsg);
        }catch (Exception e){
            log.info("创建工单时间失败 serialNumber:{}",serialNumber);
        }

    }

//    private void fillUserInfo(List<OrderDeliveryDTO> orderDeliveryDTOList) {
//        if (CollectionUtils.isEmpty(orderDeliveryDTOList)) return;
//        List<Long> doctorId = orderDeliveryDTOList.stream().map(OrderDeliveryDTO::getDoctorId).collect(Collectors.toList());
//        List<Long> patientId = orderDeliveryDTOList.stream().map(OrderDeliveryDTO::getDoctorId).collect(Collectors.toList());
//        Map<Long,Long> patientVOMap = plusSelectByPatientIds(patientId).stream().collect(Collectors.toMap(PatientVO::getId,PatientVO::getUcUserId));
//        Map<Long,Long> doctorVOMap = plusSelectByDoctorIds(doctorId).stream().collect(Collectors.toMap(DoctorVO::getId,DoctorVO::getUcUserId));
//        orderDeliveryDTOList.forEach(i->{
//            i.setUcDoctorId(doctorVOMap.get(i.getUcDoctorId()));
//            i.setUcPatientId(patientVOMap.get(i.getUcPatientId()));
//        });
//    }


    List<PatientVO> plusSelectByPatientIds(List<Long> ids){
        List<PatientVO> patientVOList = new ArrayList<>();
        try {
            patientVOList = patientFacade.selectByPatientIds(ids).getData();
        }catch (Exception e){
            log.error("selectByPatientIds error:{}",e.getMessage());
        }
        return patientVOList;
    }

    List<DoctorVO> plusSelectByDoctorIds(List<Long> ids){
        List<DoctorVO> patientVOList = new ArrayList<>();
        try {
            patientVOList = doctorFacade.selectByIds(ids).getData();
        }catch (Exception e){
            log.error("selectByIds error:{}",e.getMessage());
        }
        return patientVOList;
    }

    List<OrderDeliveryDTO> plusOrderDeliveryDTOList(Date dateFrom,Date dateTo){
        List<OrderDeliveryDTO> orderDeliveryDTOS = new ArrayList<>();
        try {
            orderDeliveryDTOS = orderRemoteApi.selectOrderDeliveryDTOList(dateFrom, dateTo).getData();
        }catch (Exception e){
            log.error("mall order selectOrderDeliveryDTOList error:{}",e.getMessage());
        }
        return orderDeliveryDTOS;
    }


    List<OrderDeliveryDTO> plusB2cOrderDeliveryDTOList(Date dateFrom,Date dateTo){
        List<OrderDeliveryDTO> orderDeliveryDTOS = new ArrayList<>();
        try {
            orderDeliveryDTOS = ib2cFeignClient.selectOrderDeliveryDTOList(dateFrom.getTime(), dateTo.getTime()).getData();
        }catch (Exception e){
            log.error("b2c selectOrderDeliveryDTOList error:{}",e.getMessage());
        }
        return orderDeliveryDTOS;
    }


    List<OrderDeliveryDTO> plusRecommondOrderDeliveryDTOList(Date dateFrom,Date dateTo){
        List<OrderDeliveryDTO> orderDeliveryDTOS = new ArrayList<>();
        try {
            orderDeliveryDTOS = recomRemoteFeignClient.selectOrderDeliveryDTOList(dateFrom.getTime(), dateTo.getTime()).getData();
        }catch (Exception e){
            log.error("recom selectOrderDeliveryDTOList error:{}",e.getMessage());
        }
        return orderDeliveryDTOS;
    }

    @Override
    public boolean sendToAddFollowupDateCreateEvent(ToAddFollowupDateCreateEventRequest request) {
        QueryWorkOrderListReq req = new QueryWorkOrderListReq();
        req.setBusinessType(WorkOrderBusinessTypeEnum.TO_ADD_FOLLOWUP_DATE.getCode());
        req.setUcPatientId(request.getUcPatientId());
        req.setUcDoctorId(request.getUcDoctorId());
        List<WorkOrderInfoResp> workOrderInfoRespList = workOrderCenterFeignPlus.queryList(req);
        if (CollUtil.isNotEmpty(workOrderInfoRespList)) {
            boolean notExistFlag = true;
            for (WorkOrderInfoResp workOrderInfoResp : workOrderInfoRespList) {
                HealthExtraInfo info = JSON.parseObject(workOrderInfoResp.getExtraInfo(), HealthExtraInfo.class);
                if (Objects.equals(info.getPatientDiseaseId(), request.getPatientDiseaseId())) {
                    notExistFlag = false;
                    break;
                }
            }
            if (notExistFlag) {
                log.info("存在待添加复诊日期工单：{}，不再重复生成", request);
                return false;
            }
        }
        createToAddFollowupDateWorkOrder(request);
        return true;
    }

    @Override
    public String prescriptionRecomDeniedWorkOrder(PrescriptionDeniedEventRequest request) {
        log.info("发送处方审核未通过工单:{}", JSONUtil.toJsonStr(request));
        //发送工单
        WorkOrderEventRequest<PrescriptionDeniedEventRequest> workOrderEventRequest = new WorkOrderEventRequest<PrescriptionDeniedEventRequest>();
        workOrderEventRequest.setEventName(WorkOrderEventConst.PRESCRIPTION_RECOM_DENIED_CREATE_EVENT);
        workOrderEventRequest.setRequest(request);
        return workOrderEventService.sendEventHandle(workOrderEventRequest);
    }

    private void createToAddFollowupDateWorkOrder(ToAddFollowupDateCreateEventRequest request) {
        ToAddFollowupDateCreateMqMsg message = new ToAddFollowupDateCreateMqMsg();
        message.setDoctorId(request.getDoctorId());
        message.setUcDoctorId(request.getUcDoctorId());
        message.setPatientId(request.getPatientId());
        message.setUcPatientId(request.getUcPatientId());
        message.setPatientDiseaseId(request.getPatientDiseaseId());
        message.setAccountType(request.getAccountType());
        WorkOrderEventRequest<ToAddFollowupDateCreateMqMsg> workOrderEventRequest = new WorkOrderEventRequest<ToAddFollowupDateCreateMqMsg>();
        workOrderEventRequest.setEventName(WorkOrderEventConstant.TO_ADD_FOLLOWUP_DATE_CREATE_EVENT);
        workOrderEventRequest.setRequest(message);
        log.info("【生成待添加复诊日期工单】---【{}】---数据处理", message);
        workOrderEventService.sendEventHandle(workOrderEventRequest);
    }


    @Override
    public Result<Void> processHistoricalData(ProcessHistoricalDataRequest request) {
        CustomizeGroupWithdrawalDTO customizeGroupWithdrawalDTO = BeanUtil.toBean(request, CustomizeGroupWithdrawalDTO.class);
        if (request.getStartTime() != null && request.getEndTime() != null) {

            WorkOrderInfoQueryReq workOrderInfoQueryReq = new WorkOrderInfoQueryReq();
            workOrderInfoQueryReq.setType(1002);
            workOrderInfoQueryReq.setCreateTimeStart(request.getStartTime());
            workOrderInfoQueryReq.setCreateTimeEnd(request.getEndTime());
            List<WorkOrderInfoRespDto> workOrderInfoRespDTOS = workOrderCenterFeignPlus.queryWorkOrder(workOrderInfoQueryReq);

            if (CollectionUtil.isNotEmpty(workOrderInfoRespDTOS)) {
                Map<Long, List<String>> daGroups = new HashMap<>();

                for (WorkOrderInfoRespDto workOrderInfoRespDto : workOrderInfoRespDTOS) {
                    HealthExtraInfo extraInfoDTO = parseExtraInfoJson(workOrderInfoRespDto.getExtraInfo());
                    List<String> groupIds = new ArrayList<>();
                    if (StrUtil.isNotEmpty(extraInfoDTO.getDoctorPatientGroupId())) {
                        groupIds.add(extraInfoDTO.getDoctorPatientGroupId());
                    }
                    if (StrUtil.isNotEmpty(extraInfoDTO.getAssistantPatientGroupId())) {
                        groupIds.add(extraInfoDTO.getAssistantPatientGroupId());
                    }
                    DaDoctorAssistantVO daDoctorAssistantVO = daDoctorAssistantFeignPlus.selectByErpId(extraInfoDTO.getErpSn());
                    if (daDoctorAssistantVO.getUcUserId() != null) {
                        daGroups.put(daDoctorAssistantVO.getUcUserId(), groupIds);
                    }
                }

                customizeGroupWithdrawalDTO.setDaGroups(daGroups);
            }

        }

        imGroupCommonApi.customizeGroupWithdrawal(customizeGroupWithdrawalDTO);
        return Result.success();
    }

    @Override
    public WorkOrderRollbackInfoVO queryWorkOrderRollbackInfo() {
        WorkOrderRollbackInfoVO workOrderRollbackInfoVO = new WorkOrderRollbackInfoVO();
        List<WorkOrderRollbackInfoVO.WorkOrderInfo> workOrderInfoList = new ArrayList<>();
        workOrderRollbackInfoVO.setRollbackTime(rollbackDoingWorkorderDelaySeconds.intValue());
        workOrderRollbackInfoVO.setRollbackTimeOut(rollbackTimeOut);
        Result<DaDoctorAssistantVO> result = daDoctorAssistantFacade.selectByUcUserId(UserUtil.getUserId());
        if (!result.isSuccess()) {
            log.error("获取医助信息失败，userId:{}, result:{}", UserUtil.getUserId(), result);
            return null;
        }
        log.info("获取医助信息成功，result:{}", result);
        DaDoctorAssistantVO daDoctorAssistantVO = result.getData();
        Long letaoUserId = leTaoOrgCenterFeignPlus.getLetaoUserIdByErpId(daDoctorAssistantVO.getErpId());
        QueryWorkOrderListReq req = new QueryWorkOrderListReq();
        req.setState(WorkOrderStateTypeEnum.DOING.getCode());
        req.setBelongUserId(letaoUserId);
        List<WorkOrderInfoResp> workOrderInfoRespList = workOrderCenterFeignPlus.queryList(req);
        // 复诊提醒工单要查出所有医患的三分群
        Set<BatchQueryGroupDTO> batchGroupIdsSet = new HashSet<>();
        workOrderInfoRespList.stream()
                .filter(item -> WorkOrderBusinessType.FOLLOWUP_REMINDER.getCode().equals(item.getBusinessType()))
                .forEach(item -> {
                    batchGroupIdsSet.addAll(buildFollowUpReminderGroup(item));
                });
        List<WorkOrderGroupInfoDTO> groupInfoData = imFeignPro.getWorkOrderGroupInfoByUcUserIds(new ArrayList<>(batchGroupIdsSet));

        workOrderInfoRespList.forEach(workOrderInfoResp -> {
            WorkOrderRollbackInfoVO.WorkOrderInfo workOrderInfo = new WorkOrderRollbackInfoVO.WorkOrderInfo();
            String daWorkRollbackInfoKey = RedisConstant.getDaWorkRollbackInfoKey(daDoctorAssistantVO.getErpId(), workOrderInfoResp.getId());
            Object value = redisTemplate.opsForValue().get(daWorkRollbackInfoKey);
            if (Objects.isNull(value)) {
                workOrderInfo.setWorkOrderId(workOrderInfoResp.getId());
                HealthExtraInfo extraInfoDTO = parseExtraInfoJson(workOrderInfoResp.getExtraInfo());
                //不同的工单，区分不同的群
                String groupId = extraInfoDTO.getDoctorPatientGroupId();
                if (Objects.equals(WorkOrderBusinessType.GUIDE_CONSULT.getCode(), workOrderInfoResp.getBusinessType())
                        || Objects.equals(workOrderInfoResp.getBusinessType(), WorkOrderBusinessType.REQUIREMENT_TRACKING.getCode())) {
                    groupId = extraInfoDTO.getGuideConsultGroupId();
                } else if (Objects.equals(WorkOrderBusinessType.BD_ASSISTANT.getCode(), workOrderInfoResp.getBusinessType())
                        || Objects.equals(WorkOrderBusinessType.DOCTOR_PRIVATE_CHAT.getCode(), workOrderInfoResp.getBusinessType())
                        || Objects.equals(WorkOrderBusinessType.FOLLOWUP_REMINDER.getCode(), workOrderInfoResp.getBusinessType())
                ) {
                    groupId = extraInfoDTO.getAssistantDoctorGroupId();
                }
                workOrderInfo.setGroupId(groupId);


                LocalDateTime dealtime = workOrderInfoResp.getDealTime();
                LocalDateTime recentCommunicateTime = getRecentCommunicateTime(BeanUtil.toBean(extraInfoDTO, WorkOrderInfoRespDto.class), Boolean.TRUE);
                Date rollbackTime;
                if (Objects.isNull(recentCommunicateTime)) {
                    rollbackTime = DateUtil.localDateTimeConvertToDate(dealtime.plusSeconds(rollbackDoingWorkorderDelaySeconds));
                } else {
                    rollbackTime = DateUtil.localDateTimeConvertToDate(dealtime.isBefore(recentCommunicateTime) ? recentCommunicateTime.plusSeconds(rollbackDoingWorkorderDelaySeconds) : dealtime.plusSeconds(rollbackDoingWorkorderDelaySeconds));
                }
                int rollbackTimeSecond =(int) cn.hutool.core.date.DateUtil.between(new Date(), rollbackTime, DateUnit.SECOND, Boolean.FALSE);
                workOrderInfo.setRollbackTime(Math.max(rollbackTimeSecond, 1));

                if (rollbackTimeSecond > 1) {
                    //存入缓存
                    WorkOrderRollBackInfoBO workOrderRollBackInfoBO = new WorkOrderRollBackInfoBO();
                    workOrderRollBackInfoBO.setWorkOrderId(workOrderInfo.getWorkOrderId());
                    workOrderRollBackInfoBO.setGroupId(workOrderInfo.getGroupId());
                    workOrderRollBackInfoBO.setRollbackTime(rollbackTime);
                    redisTemplate.opsForValue().set(daWorkRollbackInfoKey, JSON.toJSONString(workOrderRollBackInfoBO), 3600 * 48, TimeUnit.SECONDS);
                }
            } else {
                WorkOrderRollBackInfoBO workOrderRollBackInfoBO = JSON.parseObject(value.toString(), WorkOrderRollBackInfoBO.class);
                workOrderInfo.setWorkOrderId(workOrderRollBackInfoBO.getWorkOrderId());
                int rollbackTimeSecond =(int) cn.hutool.core.date.DateUtil.between(new Date(), workOrderRollBackInfoBO.getRollbackTime(), DateUnit.SECOND, Boolean.FALSE);
                workOrderInfo.setRollbackTime(Math.max(rollbackTimeSecond, 1));
                workOrderInfo.setGroupId(workOrderRollBackInfoBO.getGroupId());
            }
            //如果挂起工单，按23点59分59秒计算
            if (!SuspendTagEnum.NOT_SUSPEND.getCode().equals(workOrderInfoResp.getSuspendTag())) {
                LocalDateTime now = LocalDateTime.now();
                LocalDateTime dayEnd = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59).withNano(0);
                workOrderInfo.setRollbackTime((int) cn.hutool.core.date.DateUtil.between(new DateTime(now).toJdkDate(), new DateTime(dayEnd).toJdkDate(), DateUnit.SECOND, Boolean.FALSE));
            }
            //如果是复诊跟踪，需要重新添加群组信息
            if (Objects.equals(WorkOrderBusinessType.FOLLOWUP_REMINDER.getCode(), workOrderInfoResp.getBusinessType())) {
                workOrderInfoList.addAll(buildFollowUpReminderWorkOrderInfo(workOrderInfoResp, workOrderInfo, groupInfoData));
            } else {
                workOrderInfoList.add(workOrderInfo);
            }
        });

        workOrderRollbackInfoVO.setWorkOrderInfoList(workOrderInfoList);
        return workOrderRollbackInfoVO;
    }

    @Override
    public AutoChangeStatusVO autoRollbackWorkOrder(AutoRollbackWorkOrderRequest request) {
        log.info("前端自动回滚工单，request:{}", request);
        AutoChangeStatusVO autoChangeStatusVO = new AutoChangeStatusVO();
        autoChangeStatusVO.setChangeFlag(Boolean.FALSE);
        //加分布式锁，防止前后端同时回滚
        String key = RedisConstant.getAutoRollbackWorkOrderLockKey(request.getWorkOrderId());
        if (!redisTemplate.opsForValue().setIfAbsent(key, "1", 5, TimeUnit.SECONDS)) {
            log.warn("前端自动回滚工单，加锁失败，workOrderId:{}", request.getWorkOrderId());
            autoChangeStatusVO.setChangeFlag(Boolean.TRUE);
            return autoChangeStatusVO;
        }
        try {
            Date now = new Date();
            Result<DaDoctorAssistantVO> result = daDoctorAssistantFacade.selectByUcUserId(UserUtil.getUserId());
            if (!result.isSuccess()) {
                log.error("获取医助信息失败，userId:{}, result:{}", UserUtil.getUserId(), result);
                throw new BusinessException("获取医助信息失败");
            }
            DaDoctorAssistantVO daDoctorAssistantVO = result.getData();
            WorkOrderInfoResp workOrderInfoResp = workOrderCenterFeignPlus.queryById(request.getWorkOrderId());
            HealthExtraInfo healthExtraInfo = parseExtraInfoJson(workOrderInfoResp.getExtraInfo());
            // 工单不处于自己处理中，不需要自动回滚
            if (!(WorkOrderState.DOING.getCode().equals(workOrderInfoResp.getState()) && daDoctorAssistantVO.getErpId().equals(healthExtraInfo.getErpSn()))) {
                autoChangeStatusVO.setChangeFlag(Boolean.TRUE);
                return autoChangeStatusVO;
            }

            String daWorkRollbackInfoKey = RedisConstant.getDaWorkRollbackInfoKey(daDoctorAssistantVO.getErpId(), request.getWorkOrderId());
            Object value = redisTemplate.opsForValue().get(daWorkRollbackInfoKey);
            WorkOrderRollBackInfoBO workOrderRollBackInfoBO = Optional.ofNullable(value).map(item -> JSON.parseObject(item.toString(), WorkOrderRollBackInfoBO.class)).orElse(null);
            if (Objects.nonNull(workOrderRollBackInfoBO) && cn.hutool.core.date.DateUtil.between(now, workOrderRollBackInfoBO.getRollbackTime(), DateUnit.SECOND, Boolean.FALSE) > 0) {
                autoChangeStatusVO.setChangeTime((int)cn.hutool.core.date.DateUtil.between(now, workOrderRollBackInfoBO.getRollbackTime(), DateUnit.SECOND, Boolean.FALSE));
                return autoChangeStatusVO;
            }

            WorkOrderInfoRespDto workOrderInfoRespDto = BeanUtil.copyProperties(workOrderInfoResp, WorkOrderInfoRespDto.class);
            LocalDateTime recentCommunicateTime = workOrderService.getRecentCommunicateTime(workOrderInfoRespDto, Boolean.TRUE);
            LocalDateTime dealtime = workOrderInfoResp.getDealTime();
            Date rollbackTime;
            if (Objects.isNull(recentCommunicateTime)) {
                rollbackTime = DateUtil.localDateTimeConvertToDate(dealtime.plusSeconds(rollbackDoingWorkorderDelaySeconds));
            }else {
                rollbackTime = DateUtil.localDateTimeConvertToDate(dealtime.isBefore(recentCommunicateTime) ? recentCommunicateTime.plusSeconds(rollbackDoingWorkorderDelaySeconds) : dealtime.plusSeconds(rollbackDoingWorkorderDelaySeconds));
            }

            if (cn.hutool.core.date.DateUtil.between(now, rollbackTime, DateUnit.SECOND, Boolean.FALSE) > 0) {
                autoChangeStatusVO.setChangeTime((int)cn.hutool.core.date.DateUtil.between(now, rollbackTime, DateUnit.SECOND, Boolean.FALSE));
                return autoChangeStatusVO;
            }
            // 如果最后一次交流时间在分配时间和处理时间中间，判定为有处理
            int allocateTag = com.drstrong.health.common.constant.WorkOrderConstant.ALLOCATE_TAG_NOT_DEAL;
            if (recentCommunicateTime == null || recentCommunicateTime.isBefore(workOrderInfoRespDto.getStartTime())) {
                allocateTag = com.drstrong.health.common.constant.WorkOrderConstant.ALLOCATE_TAG_DEAL_NOT_COMMUNICATE;
            } else {
                allocateTag = com.drstrong.health.common.constant.WorkOrderConstant.ALLOCATE_TAG_DEAL_COMMUNICATE;
            }
            workOrderService.rollbackWorkOrder(allocateTag, RollBackDetailTypeEnum.DOING_OVER_TIME.getCode(), Collections.singletonList(workOrderInfoRespDto), false);
            autoChangeStatusVO.setChangeFlag(Boolean.TRUE);
            return autoChangeStatusVO;
        } finally {
            if (Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
                redisTemplate.delete(key);
            }
        }
    }

    @Override
    public Result<List<LeTaoWorkOrderVO>> queryRelationWorkOrder(Long workOrderId) {
        List<WorkOrderInfoResp> relationWorkOrder = workOrderCenterFeignPlus.getRelationWorkOrder(workOrderId);
        List<WorkOrderInfoRespDto> workOrderInfoRespDtos = BeanUtil.copyToList(relationWorkOrder, WorkOrderInfoRespDto.class);

        Set<String> erpSns = workOrderInfoRespDtos.stream().map(WorkOrderInfoRespDto::getExtraInfo).map(this::parseExtraInfoJson).map(HealthExtraInfo::getErpSn).collect(Collectors.toSet());
        Result<List<DaDoctorAssistantVO>> listResult = daDoctorAssistantFacade.batchSelectByErpIdList(new ArrayList<>(erpSns));
        Map<String, DaDoctorAssistantVO> erpIdMap = new ConcurrentHashMap<>();
        if (listResult.isSuccess() && cn.strong.common.utils.CollectionUtils.isEmpty(listResult.getData())){
            erpIdMap = listResult.getData().stream().collect(Collectors.toMap(DaDoctorAssistantVO::getErpId, Function.identity()));
        }

        ArrayList<LeTaoWorkOrderVO> leTaoWorkOrderVOS = new ArrayList<>();
        for (WorkOrderInfoRespDto workOrderDTO : workOrderInfoRespDtos) {
            LeTaoWorkOrderVO workOrderVO = buildLeTaoWorkOrderVO(workOrderDTO);
            if (StringUtils.isNotEmpty(workOrderVO.getSerialNumber())) {
                Map<String, Integer> activityFlagMap = getActivityFlagMap(Collections.singletonList(workOrderDTO));
                if (Objects.nonNull(activityFlagMap.get(workOrderVO.getSerialNumber()))) {
                    workOrderVO.setActivityFlag(activityFlagMap.get(workOrderVO.getSerialNumber()));
                }
            }
            HealthExtraInfo extraInfo = parseExtraInfoJson(workOrderDTO.getExtraInfo());
            //设置工单名字
            Result<DaDoctorAssistantVO> result = daDoctorAssistantFacade.selectByErpId(extraInfo.getErpSn());
            workOrderVO.setBelongErpSn(extraInfo.getErpSn());
            workOrderVO.setAcceptorName(erpIdMap.get(extraInfo.getErpSn()) != null ? erpIdMap.get(extraInfo.getErpSn()).getRealName() : "");
            workOrderVO.setIsValid(extraInfo.getIsValid());
            if (Objects.isNull(extraInfo.getIsValid()) && Objects.equals(workOrderVO.getWorkOrderStatus(), 200)) {
                workOrderVO.setIsValid(0);
            }
            // 处理复诊跟踪工单时  新增字段返回
            handleSelectReserveUnRevisitReasonStr(workOrderVO, extraInfo);
            leTaoWorkOrderVOS.add(workOrderVO);
        }

        buildHospitalForQueryRelationWorkOrder(leTaoWorkOrderVOS);
        return Result.success(leTaoWorkOrderVOS);
    }

    private void buildHospitalForQueryRelationWorkOrder(ArrayList<LeTaoWorkOrderVO> leTaoWorkOrderVOS){
        try{
            //获取医院信息
            if (CollectionUtils.isNotEmpty(leTaoWorkOrderVOS)){
                List<Long> ucDoctorIds = leTaoWorkOrderVOS.stream().map(LeTaoWorkOrderVO::getUcDoctorId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
                if (CollectionUtils.isEmpty(ucDoctorIds)){
                    return;
                }
                Map<Long, FollowupHospitalConfigResponse> doctorHospitalConfigMap = getDoctorHospitalConfigMap(ucDoctorIds);
                for (LeTaoWorkOrderVO item:leTaoWorkOrderVOS){
                    if (item == null || item.getUcDoctorId() == null){
                        continue;
                    }
                    FollowupHospitalConfigResponse info = doctorHospitalConfigMap.get(item.getUcDoctorId());
                    if (info != null) {
                        item.setHospitalFollowName(StringUtil.isNotBlank(info.getSystemName())?info.getSystemName():hospitalDefaultName);
                        item.setHospitalFollowUrl(StringUtil.isNotBlank(info.getLogo())?info.getLogo():hospitalDefaultUrl);
                    }else {
                        item.setHospitalFollowName(hospitalDefaultName);
                        item.setHospitalFollowUrl(hospitalDefaultUrl);
                    }
                }
            }
        }catch (Exception e){
            log.error("buildHospitalForQueryRelationWorkOrder构建互联网信息失败");
        }
    }

    @Override
    public List<Long> judgeIfGenerateDaWorkOrder(LocalDate nowDate, List<Long> ucDoctorIds) {
        try {
            LocalDate localDate = nowDate.plusDays(newFollowupReminderDay);
            // 根据日期查询待就诊复诊预约单
            List<CureReserveWorkOrderDTO> cureListResult = cureFeignPlus.getToConsultCureReservesByDate(localDate);
            if (CollectionUtils.isEmpty(cureListResult)) {
                log.info("判断复诊提醒生成健管工单-根据日期查询待就诊复诊预约单为空");
                return new ArrayList<>();
            }

            // 数据整理
            Map<Long, List<CureReserveWorkOrderDTO>> ucDoctorIdMap = cureListResult.stream().collect(Collectors.groupingBy(CureReserveWorkOrderDTO::getUcDoctorId));
            log.info("判断复诊提醒生成健管工单-数据整理，医生维度doctorIdMap：{}", ucDoctorIdMap);
            // 过滤出需要生成工单的医生ID
            // 只保留在 ucDoctorIdMap 中存在的医生ID
            List<Long> resultUcDoctorIds = ucDoctorIds.stream()
                    .filter(ucDoctorIdMap::containsKey)
                    .collect(Collectors.toList());

            log.info("判断复诊提醒生成健管工单-需要生成工单的医生ID列表：{}", resultUcDoctorIds);
            return resultUcDoctorIds;
        } catch (Exception e) {
            log.error("判断复诊提醒生成健管工单-生成任务执行失败:{}", nowDate);
            e.printStackTrace();
            systemAlarmProducer.sendSystemAlarm("判断复诊提醒生成健管工单-生成任务执行失败" + nowDate, "", e.toString(), 1);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }

    @Override
    public Result<WorkOrderSubTaskPopResponse> subTaskPopWindow(Long workOrderId) {
        Ensure.that(workOrderId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        WorkOrderSubTaskPopResponse workOrderSubTaskPopResponse = new WorkOrderSubTaskPopResponse();
        workOrderSubTaskPopResponse.setIfPopUpTag(Boolean.FALSE);
        WorkOrderInfoResp workOrder = workOrderCenterFeignPlus.queryById(workOrderId);
        log.info("查询复诊提醒工单保障弹窗措施查询工单workOrder：{}", workOrder);
        if (Objects.isNull(workOrder) || !Objects.equals(workOrder.getBusinessType(), WorkOrderBusinessType.FOLLOWUP_REMINDER.getCode())) {
            return Result.success(workOrderSubTaskPopResponse);
        }

        //查询子代办是否为空
        List<AdSubTaskRecord> subRecordList = adSubTaskRecordService.list(Wrappers.<AdSubTaskRecord>lambdaQuery()
                .eq(AdSubTaskRecord::getWorkOrderId, workOrderId)
                .ne(AdSubTaskRecord::getParentTaskId, 0)
                .eq(AdSubTaskRecord::getDelFlag, 0)
        );
        log.info("查询复诊提醒工单保障弹窗措施查询子代办是否为空subRecordList：{}", subRecordList);
        if (CollectionUtils.isEmpty(subRecordList)) {
            //自动完成工单，返回弹窗
            bdCureReserveOrderStrategy.completeWorkOrder(workOrderId);
            workOrderSubTaskPopResponse.setIfPopUpTag(Boolean.TRUE);
            workOrderSubTaskPopResponse.setMessage(subTaskPopMessage);
            return Result.success(workOrderSubTaskPopResponse);
        }

        return Result.success(workOrderSubTaskPopResponse);
    }
    @Override
    public List<WorkOrderProcessTraceVo> listWorkOrderProcessTrace(Long workOrderId, Long subTaskId, Integer userRole) {
        Ensure.that(workOrderId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        // 判断工单的类型
        WorkOrderInfoRespDto workOrderInfoRespDto = workOrderCenterFeignPlus.queryWorkOrderById(workOrderId);
        if (qualityInspectionButton) {
            if (Objects.nonNull(workOrderInfoRespDto) && (Objects.equals(workOrderInfoRespDto.getBusinessType(), WorkOrderBusinessTypeEnum.FOLLOWUP_REMINDER.getCode()))) {
                // 走新复诊提醒工单的查询处理痕迹（根据子待办来查）
                if (Objects.nonNull(subTaskId)) {
                    return querySolidifyQualityTraceDetection(workOrderId, subTaskId, userRole);
                }
            }
        }
        return OldDaTraceEvent(workOrderId);
    }

    // 老的健管处理痕迹（对非复诊提醒工单来说）
    private ArrayList<WorkOrderProcessTraceVo> OldDaTraceEvent(Long workOrderId) {
        List<WorkOrderProcessingLogRespDto> logRespDtoList = workOrderCenterFeignPlus.queryWorkOrderProcessById(workOrderId, false);

        if (cn.strong.common.utils.CollectionUtils.isEmpty(logRespDtoList)) {
            return new ArrayList<>();
        }
        logRespDtoList = logRespDtoList.stream().filter(log -> Objects.nonNull(log.getOperateAction()) && Objects.equals(workOrderId, log.getWorkOrderId()))
                .sorted((log1, log2) -> log1.getOperationTime().compareTo(log2.getOperationTime())).collect(Collectors.toList());

        Set<Integer> endOperation = getEndOperation();
        ArrayList<WorkOrderProcessTraceVo> workOrderProcessTraceVos = new ArrayList<>();
        WorkOrderProcessTraceVo workOrderProcessTraceVo = new WorkOrderProcessTraceVo();
        int sortResults = 1;
        for (WorkOrderProcessingLogRespDto logRespDto : logRespDtoList) {
            if (OperateActionEnum.DEAL.getCode().equals(logRespDto.getOperateAction())) {
                workOrderProcessTraceVo.setSortResults(sortResults);
                workOrderProcessTraceVo.setProcessId(logRespDto.getProcessId());
                workOrderProcessTraceVo.setDealTimeBegin(DateUtil.dateFormatterToLocalDateTime(logRespDto.getOperationTime()));
                workOrderProcessTraceVo.setDealUserErpSn(logRespDto.getOperateErpSn());
                workOrderProcessTraceVo.setDealUserName(logRespDto.getOperateAccount());
            }
            // 设置健管处理结束时间
            if (endOperation.contains(logRespDto.getOperateAction()) && Objects.nonNull(workOrderProcessTraceVo.getProcessId())) {
                workOrderProcessTraceVo.setDealTimeEnd(DateUtil.dateFormatterToLocalDateTime(logRespDto.getOperationTime()));
                workOrderProcessTraceVos.add(workOrderProcessTraceVo);
                sortResults = sortResults + 1;
                workOrderProcessTraceVo = new WorkOrderProcessTraceVo();
            }
        }

        if (cn.strong.common.utils.CollectionUtils.isEmpty(workOrderProcessTraceVos)) {
            return workOrderProcessTraceVos;
        }
        // 获取workOrderProcessTraceVos集合中最小处理时间
        LocalDateTime minDealTimeBegin = workOrderProcessTraceVos.stream().map(WorkOrderProcessTraceVo::getDealTimeBegin).min(LocalDateTime::compareTo).orElse(null);
        // 获取最大得处理结束时间
        LocalDateTime maxDealTimeEnd = workOrderProcessTraceVos.stream().map(WorkOrderProcessTraceVo::getDealTimeEnd).max(LocalDateTime::compareTo).orElse(null);

        BusinessEventRecordListRequest eventRecordListReq = new BusinessEventRecordListRequest();
        eventRecordListReq.setBusinessId(String.valueOf(workOrderId));
        eventRecordListReq.setEventStartTime(minDealTimeBegin);
        eventRecordListReq.setEventEndTime(maxDealTimeEnd);
        List<String> eventTypes = Arrays.asList(com.drstrong.health.eventtrace.enums.ImGroupTypeEnum.PATIENT_DOCTOR_GROUP.getTypeName(),
                com.drstrong.health.eventtrace.enums.ImGroupTypeEnum.PATIENT_GROUP.getTypeName(),
                com.drstrong.health.eventtrace.enums.ImGroupTypeEnum.DOCTOR_GROUP.getTypeName());
        List<String> eventCategorys = Arrays.asList(EventCategoryEnum.MESSAGE.getCategory(), EventCategoryEnum.PHONE.getCategory(), EventCategoryEnum.SMS_MESSAGE.getCategory());
        eventRecordListReq.setEventCategorys(eventCategorys);
        List<BusinessEventRecordResponse> businessEventRecordList = eventTraceFeignPlus.getBusinessEventRecordList(eventRecordListReq);

        ArrayList<WorkOrderProcessTraceVo> vos = new ArrayList<>();
        for (WorkOrderProcessTraceVo orderProcessTraceVo : workOrderProcessTraceVos) {
            LocalDateTime beginTime = orderProcessTraceVo.getDealTimeBegin();
            LocalDateTime endTime = orderProcessTraceVo.getDealTimeEnd();
            Map<String, List<BusinessEventRecordResponse>> imEvents = businessEventRecordList.stream()
                    .filter(i->EventCategoryEnum.MESSAGE.getCategory().equals(i.getEventCategory()) && eventTypes.contains(i.getEventType()))
                    .filter(i -> (i.getEventTime().isAfter(beginTime) && i.getEventTime().isBefore(endTime))
                            || i.getEventTime().withNano(0).equals(beginTime.withNano(0))
                            || i.getEventTime().withNano(0).equals(endTime.withNano(0))
                    )
                    .collect(Collectors.groupingBy(BusinessEventRecordResponse::getEventType));
            for (String s : imEvents.keySet()) {
                List<BusinessEventRecordResponse> businessEventRecordResponses = imEvents.get(s);
                ArrayList<ImEventContent.MsgUserInfo> readers = new ArrayList<>();
                // 取处理期间所有已读人的信息
                for (BusinessEventRecordResponse response : businessEventRecordResponses) {
                    ImEventContent imEventContent2 = JSONObject.parseObject(response.getEventContent(), ImEventContent.class);
                    readers.addAll(imEventContent2.getReaders());
                }
                BusinessEventRecordResponse eventRecordResponse = businessEventRecordResponses.get(0);
                ImEventContent imEventContent = JSONObject.parseObject(eventRecordResponse.getEventContent(), ImEventContent.class);
                imEventContent.setReaders(readers);
                eventRecordResponse.setEventContent(JSONObject.toJSONString(imEventContent));
                WorkOrderProcessTraceVo vo = this.getProcessTraceDetailVo(eventRecordResponse, orderProcessTraceVo);
                if (Objects.nonNull(vo)) {
                    vos.add(vo);
                }
            }
            // 通话取最长的通话时间做判断
            Map<String, BusinessEventRecordResponse> phoneEvents = businessEventRecordList.stream()
                    .filter(i->EventCategoryEnum.PHONE.getCategory().equals(i.getEventCategory()))
                    .filter(i -> i.getEventTime().isAfter(beginTime) && i.getEventTime().isBefore(endTime))
                    .collect(Collectors.toMap(
                            BusinessEventRecordResponse::getEventType, Function.identity(),
                            (existing, replacement) -> {
                                PhoneEventContent existingEventContent = JSONObject.parseObject(existing.getEventContent(), PhoneEventContent.class);
                                PhoneEventContent replacementEventContent = JSONObject.parseObject(replacement.getEventContent(), PhoneEventContent.class);
                                return existingEventContent.getDuration() > replacementEventContent.getDuration() ? existing : replacement;
                            }));
            for (String s : phoneEvents.keySet()) {
                WorkOrderProcessTraceVo vo = this.getProcessTraceDetailVo(phoneEvents.get(s), orderProcessTraceVo);
                if (Objects.nonNull(vo)) {
                    //添加通话记录相关ids
                    List<String> phoneRecordIds = businessEventRecordList.stream()
                            .filter(i->EventCategoryEnum.PHONE.getCategory().equals(i.getEventCategory()))
                            .filter(i -> i.getEventTime().isAfter(beginTime) && i.getEventTime().isBefore(endTime))
                            .filter(i -> i.getEventType().equals(phoneEvents.get(s).getEventType()))
                            .map(BusinessEventRecordResponse::getCorrelationId).collect(Collectors.toList());
                    vo.setMsgOrTcccRecordIds(phoneRecordIds);
                    vos.add(vo);
                }
            }
            //短信触达相关业务
            List<BusinessEventRecordResponse> smsBusinessEventRecordList = businessEventRecordList.stream().filter(i -> EventCategoryEnum.SMS_MESSAGE.getCategory().equals(i.getEventCategory())).collect(Collectors.toList());
            Map<String, List<BusinessEventRecordResponse>> smsEvents = this.dealSmsReach(smsBusinessEventRecordList, vos, orderProcessTraceVo, beginTime, endTime);
            // 无痕迹
            if (CollUtil.isEmpty(imEvents)&&CollUtil.isEmpty(phoneEvents)&&CollUtil.isEmpty(smsEvents)) {
                WorkOrderProcessTraceVo vo = new WorkOrderProcessTraceVo();
                BeanUtils.copyProperties(orderProcessTraceVo, vo);
                vo.setTraceType(ReachEnum.NO_TRACE.getCode());
                vo.setTraceName(ReachEnum.NO_TRACE.getName());
                vo.setIsReachPatient(null);
                vo.setIsReachDoctor(null);
                vo.setIsReachBd(null);
                vos.add(vo);
            }

        }
        return vos;
    }

    private Map<String, List<BusinessEventRecordResponse>> dealSmsReach(List<BusinessEventRecordResponse> smsBusinessEventRecordList, ArrayList<WorkOrderProcessTraceVo> vos, WorkOrderProcessTraceVo orderProcessTraceVo, LocalDateTime beginTime, LocalDateTime endTime) {
        if (CollectionUtils.isEmpty(smsBusinessEventRecordList)){
            return new HashMap<>();
        }
        Map<String, List<BusinessEventRecordResponse>> smsMap = smsBusinessEventRecordList.stream().filter(i -> i.getEventTime().isAfter(beginTime) && i.getEventTime().isBefore(endTime))
                .collect(Collectors.groupingBy(BusinessEventRecordResponse::getEventType));
        for (String s : smsMap.keySet()) {
            //同一种类型的数据
            List<BusinessEventRecordResponse> businessEventRecordResponses = smsMap.get(s);
            List<Long> smsIds = businessEventRecordResponses.stream().map((item -> Long.parseLong(item.getCorrelationId()))).collect(Collectors.toList());
            //过滤出触达的任意一条记录 如果都没有则视为未触达默认选择第一条数据
            Optional<BusinessEventRecordResponse> optional = businessEventRecordResponses.stream().map(item -> {
                SmsInfo smsInfo = JSON.parseObject(item.getEventContent(), SmsInfo.class);
                if (Objects.equals(SmsStatusEnum.SUCCESS.getCode(), smsInfo.getReadStatus())) {
                    return item;
                }
                return businessEventRecordResponses.get(0);
            }).findFirst();
            WorkOrderProcessTraceVo vo = this.getProcessTraceDetailVo(optional.get(), orderProcessTraceVo);
            if (Objects.nonNull(vo)) {
                vo.setSmsIds(smsIds);
                vos.add(vo);
            }
        }
        return smsMap;
    }

    @Override
    public Result<PerformanceIndicatorsResp> getPerformanceIndicators(Long workOrderId, Long adSubTaskRecordId) {
        Ensure.that(workOrderId).isNotNull().orThrowBusinessException(BizCodeEnum.REQUEST_CAN_NOT_BLANK);

        AdSubTaskRecord adSubTaskRecord = Objects.nonNull(adSubTaskRecordId) ? adSubTaskRecordService.getById(adSubTaskRecordId) : null;
        // 判断是否是医生子工单，医生子工单不需要查服务患者数
        boolean isDoctorSubTask = adSubTaskRecord != null && adSubTaskRecord.getParentTaskId().equals(0L);
        AdSubTaskRecord doctorAdSubTaskRecord = isDoctorSubTask ? null : adSubTaskRecordService.getById(adSubTaskRecord != null ? adSubTaskRecord.getParentTaskId() : null);

        PerformanceIndicatorsResp resp = new PerformanceIndicatorsResp();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("business_id", String.valueOf(workOrderId));
        jsonObject.put("correlation_id", "-1");
        if (Objects.nonNull(adSubTaskRecordId) && !isDoctorSubTask) {
            jsonObject.put("correlation_id", doctorAdSubTaskRecord.getBusinessId() + "@" + adSubTaskRecord.getRemarks());
        }
        // 复诊提醒工单，医生子工单不需要查服务患者，患者子工单不需要查医生
        if (adSubTaskRecordId != null) {
            if (isDoctorSubTask) {
                // 成功服务医生数
                resp.setServiceDoctorResps(dataStatisticsFeignClientPlus.getSuccessfulServiceDoctorCount(jsonObject));
            } else {
                // 成功服务患者数
                resp.setServicePatientResps(dataStatisticsFeignClientPlus.getSuccessfulServicePatientCount(jsonObject));
            }
        } else {
            // 成功服务患者数
            resp.setServicePatientResps(dataStatisticsFeignClientPlus.getSuccessfulServicePatientCount(jsonObject));
            // 成功服务医生数
            resp.setServiceDoctorResps(dataStatisticsFeignClientPlus.getSuccessfulServiceDoctorCount(jsonObject));
        }
        // 一个工单只会关联一个满意度评价
        List<DaEvaluationWorkOrder> daEvaluationWorkOrders = daEvaluationWorkOrderService.selectByWorkOrderIds(Collections.singletonList(workOrderId));
        if (cn.strong.common.utils.CollectionUtils.isEmpty(daEvaluationWorkOrders)) {
            return Result.success(resp);
        }
        DaSatisfactionEvaluation daSatisfactionEvaluation = daSatisfactionEvaluationService.getById(daEvaluationWorkOrders.get(0).getEvaluationId());
        resp.setUserName(daSatisfactionEvaluation.getPatientName());
        String time = DateUtil.formatDate(daSatisfactionEvaluation.getEvaluateTime());
        if (StrUtil.isBlank(time) || "1970-01-01 00:00:00".equals(time)) {
            resp.setEvaluateTime(null);
        } else {
            resp.setEvaluateTime(daSatisfactionEvaluation.getEvaluateTime());
            // 满意度评价
            List<SatisfactionEvaluationResp> satisfactionEvaluation = dataStatisticsFeignClientPlus.getSatisfactionEvaluation(jsonObject);
            Integer evaluateLevel = daSatisfactionEvaluation.getEvaluateResult();
            // 不满意评价字段是后加的，所以需要判断满意度评价结果，如果是不满意，需要进行赋值返回给前端
            List<Integer> dissatisfied = Arrays.asList(EvaluateResultEnum.VERY_DISSATISFIED.getValue(), EvaluateResultEnum.DISSATISFIED.getValue());
            List<Integer> satisfied = Arrays.asList(EvaluateResultEnum.SATISFIED.getValue(), EvaluateResultEnum.VERY_SATISFIED.getValue());
            if (dissatisfied.contains(evaluateLevel)) {
                satisfactionEvaluation.forEach(i -> i.setSatisfaction_cnt(i.getDissatisfied_cnt()));
                resp.setEvaluateLevelSign(2);
            } else if (satisfied.contains(evaluateLevel)) {
                resp.setEvaluateLevelSign(1);
            }
            resp.setEvaluationResps(satisfactionEvaluation);
            resp.setEvaluateLevel(EvaluateResultEnum.getDescriptionByValue(evaluateLevel));
        }
        return Result.success(resp);
    }

    private WorkOrderProcessTraceVo getProcessTraceDetailVo(BusinessEventRecordResponse businessEventRecordResponse, WorkOrderProcessTraceVo orderProcessTraceVo) {
        ReachEnum reachEnum = ReachEnum.getCodeByEventType(businessEventRecordResponse.getEventType());
        if (reachEnum == null) {
            return null;
        }
        WorkOrderProcessTraceVo vo = new WorkOrderProcessTraceVo();
        BeanUtils.copyProperties(orderProcessTraceVo, vo);
        vo.setTraceType(reachEnum.getCode());
        vo.setTraceName(reachEnum.getName());
        // 消息触达判断
        if (businessEventRecordResponse.getEventCategory().equals(EventCategoryEnum.MESSAGE.getCategory())) {
            ImEventContent imEventContent = JSONObject.parseObject(businessEventRecordResponse.getEventContent(), ImEventContent.class);
            vo.setMsgOrTcccRecordId(String.valueOf(imEventContent.getMsgId()));
            vo.setMsgGroupId(imEventContent.getGroupId());
            List<ImEventContent.MsgUserInfo> readers = imEventContent.getReaders();
            Set<Integer> collect = readers.stream().map(ImEventContent.MsgUserInfo::getIdentityType).collect(Collectors.toSet());
            if (collect.contains(UserTypeEnum.PATIENT.getValue())) {
                vo.setIsReachPatient(true);
            }
            if (collect.contains(UserTypeEnum.DOCTOR.getValue())) {
                vo.setIsReachDoctor(true);
            }
            if (collect.contains(UserTypeEnum.ASSISTANT.getValue())) {
                vo.setIsReachBd(true);
            }
            // 电话触达判断
        } else if (businessEventRecordResponse.getEventCategory().equals(EventCategoryEnum.PHONE.getCategory())) {
            PhoneEventContent phoneEventContent = JSONObject.parseObject(businessEventRecordResponse.getEventContent(), PhoneEventContent.class);
            if (phoneReachTime <= phoneEventContent.getDuration()) {
                vo.setMsgOrTcccRecordId(phoneEventContent.getTcccRecordId());
                // 类型需要询问一下从哪个枚举里面拿，把写死的值替换一下
                if (new Integer(1).equals(phoneEventContent.getCalleeType())) {
                    vo.setIsReachPatient(true);
                } else if (new Integer(2).equals(phoneEventContent.getCalleeType())) {
                    vo.setIsReachDoctor(true);
                } else if (new Integer(3).equals(phoneEventContent.getCalleeType())) {
                    vo.setIsReachBd(true);
                }
            }
            //短信触达
        } else if (businessEventRecordResponse.getEventCategory().equals(EventCategoryEnum.SMS_MESSAGE.getCategory())) {
            SmsRecordContent smsInfo = JSONObject.parseObject(businessEventRecordResponse.getEventContent(), SmsRecordContent.class);
            if (Objects.equals(smsInfo.getReadStatus(), SmsStatusEnum.SUCCESS.getCode())) {
                if (Objects.equals(AccountTypeEnum.DOCTOR.getValue(), smsInfo.getReceivePersonRole())) {
                    vo.setIsReachDoctor(true);
                } else if (Objects.equals(AccountTypeEnum.PATIENT.getValue(), smsInfo.getReceivePersonRole())) {
                    vo.setIsReachPatient(true);
                }
            }

        }
        handleWorkOrderProcessTraceVo(vo, reachEnum);
        return vo;
    }

    private void handleWorkOrderProcessTraceVo(WorkOrderProcessTraceVo vo, ReachEnum reachEnum) {
        switch (reachEnum) {
            case IM_DOCTOR_GROUP:
                vo.setIsReachPatient(null);
                break;
            case IM_PATIENT_GROUP:
                vo.setIsReachDoctor(null);
                break;
            case PHONE_CALL_TO_DOCTOR_RECORD:
                vo.setIsReachPatient(null);
                vo.setIsReachBd(null);
                break;
            case PHONE_CALL_TO_PATIENT_RECORD:
                vo.setIsReachDoctor(null);
                vo.setIsReachBd(null);
                break;
            case PHONE_PATIENT_GROUP:
                vo.setIsReachDoctor(null);
                vo.setIsReachPatient(null);
                break;
            default:
                break;
        }
    }

    private Set<Integer> getEndOperation() {
        HashSet<Integer> endOperations = new HashSet<>();
        endOperations.add(OperateActionEnum.TRANSFER.getCode());
        endOperations.add(OperateActionEnum.COMPLETE.getCode());
//        endOperations.add(OperateActionEnum.INVALID.getCode());
        endOperations.add(OperateActionEnum.ASSISTANT_COMPLETE.getCode());
        endOperations.add(OperateActionEnum.TRANSMIT_ALLOCATE.getCode());
        // 这是回滚
        endOperations.add(OperateActionEnum.ALLOCATE_AGAIN.getCode());
        endOperations.add(OperateActionEnum.TO_BE_ALLOCATE_AUTO_COMPLETE_WITH_ROLLBACK.getCode());
        return endOperations;
    }

    private List<WorkOrderRollbackInfoVO.WorkOrderInfo> buildFollowUpReminderWorkOrderInfo(WorkOrderInfoResp workOrderInfoResp, WorkOrderRollbackInfoVO.WorkOrderInfo workOrderInfo, List<WorkOrderGroupInfoDTO> groupInfoData) {
        List<WorkOrderRollbackInfoVO.WorkOrderInfo> workOrderInfoList = new ArrayList<>();
        HealthExtraInfo healthExtraInfo = parseExtraInfoJson(workOrderInfoResp.getExtraInfo());
        groupInfoData.stream().filter(item -> ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue().equals(item.getGroupType()) && healthExtraInfo.getUcDoctorId().equals(item.getUcDoctorId()))
                .findFirst().ifPresent(item -> {
                    WorkOrderRollbackInfoVO.WorkOrderInfo doctorInfo = new WorkOrderRollbackInfoVO.WorkOrderInfo();
                    doctorInfo.setWorkOrderId(workOrderInfo.getWorkOrderId());
                    doctorInfo.setRollbackTime(workOrderInfo.getRollbackTime());
                    doctorInfo.setGroupId(item.getDoctorDaGroupId());
                    workOrderInfoList.add(doctorInfo);
                });
        if (Objects.nonNull(healthExtraInfo.getSubWorkOrder())) {
            healthExtraInfo.getSubWorkOrder().forEach(subWorkOrder -> {
                groupInfoData.stream().filter(item -> ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue().equals(item.getGroupType())
                                && subWorkOrder.getUcPatientId().equals(item.getUcPatientId())
                                && healthExtraInfo.getUcDoctorId().equals(item.getUcDoctorId()))
                        .findFirst().ifPresent(item -> {
                            WorkOrderRollbackInfoVO.WorkOrderInfo patientInfo = new WorkOrderRollbackInfoVO.WorkOrderInfo();
                            patientInfo.setWorkOrderId(workOrderInfo.getWorkOrderId());
                            patientInfo.setRollbackTime(workOrderInfo.getRollbackTime());
                            patientInfo.setGroupId(item.getGroupId());
                            workOrderInfoList.add(patientInfo);
                        });
            });
        }else {
            List<WorkOrderSubTaskQueryListResponse> workOrderSubTaskQueryListResponses = subTaskService.workOrderSubTaskQueryList(workOrderInfoResp.getId(), SubTaskBusinessTypeEnum.DA_CURE_RESERVE_ORDER.getCode());
            Optional.ofNullable(workOrderSubTaskQueryListResponses).ifPresent(list -> list.stream()
                    .filter(item -> Objects.nonNull(item.getUcPatientId()))
                    .forEach(item -> {
                        groupInfoData.stream().filter(group -> ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue().equals(group.getGroupType())
                                && group.getUcPatientId().equals(item.getUcPatientId())
                                && healthExtraInfo.getUcDoctorId().equals(group.getUcDoctorId()))
                                .findFirst().ifPresent(group -> {
                                    WorkOrderRollbackInfoVO.WorkOrderInfo patientInfo = new WorkOrderRollbackInfoVO.WorkOrderInfo();
                                    patientInfo.setWorkOrderId(workOrderInfo.getWorkOrderId());
                                    patientInfo.setRollbackTime(workOrderInfo.getRollbackTime());
                                    patientInfo.setGroupId(group.getGroupId());
                                    workOrderInfoList.add(patientInfo);
                                });
                    }));
        }

        return workOrderInfoList;
    }

    private List<BatchQueryGroupDTO> buildFollowUpReminderGroup(WorkOrderInfoResp workOrderInfoResp) {
        Set<BatchQueryGroupDTO> batchQueryGroupDTOS = new HashSet<>();
        HealthExtraInfo healthExtraInfo = parseExtraInfoJson(workOrderInfoResp.getExtraInfo());
        addBatchGroupParam(batchQueryGroupDTOS, healthExtraInfo.getUcDoctorId(), null, ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue());
        if (Objects.nonNull(healthExtraInfo.getSubWorkOrder())) {
            healthExtraInfo.getSubWorkOrder().forEach(item -> {
                addBatchGroupParam(batchQueryGroupDTOS, healthExtraInfo.getUcDoctorId(), item.getUcPatientId(), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
            });
        } else {
            List<WorkOrderSubTaskQueryListResponse> workOrderSubTaskQueryListResponses = subTaskService.workOrderSubTaskQueryList(workOrderInfoResp.getId(), SubTaskBusinessTypeEnum.DA_CURE_RESERVE_ORDER.getCode());
            Optional.ofNullable(workOrderSubTaskQueryListResponses).ifPresent(list -> list.stream()
                    .filter(item -> Objects.nonNull(item.getUcPatientId()))
                    .forEach(item -> {
                        addBatchGroupParam(batchQueryGroupDTOS, healthExtraInfo.getUcDoctorId(), item.getUcPatientId(), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
                    }));
        }
        return new ArrayList<>(batchQueryGroupDTOS);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void followUpRemindDealBeforeNoEffect(String startTime,String endTime) {
        log.info("健管处理前定时任务-开启定时任务-startTime：{}，endTime:{}",startTime,endTime);
        //获取工单ID
        List<Long> idList = queryOrderId();
        log.info("健管处理前定时任务-工单过滤首次处理时间后ID信息-workOrderInfoRespDtos-idList：{}",idList);
        if (CollectionUtils.isEmpty(idList)) {
            return;
        }
        //获取子待办信息
        List<AdSubTaskRecord> asSubTaskList = getAdSubTaskRecords(idList,Arrays.asList(SubTaskStatusEnum.NOT_STR.getCode(),SubTaskStatusEnum.DOING_STR.getCode()));
        if (CollectionUtils.isEmpty(asSubTaskList)) {
            return;
        }
        log.info("健管处理前定时任务-子工单信息-asSubTaskList-size：{}，子工单ID：{}",asSubTaskList.size(),JSON.toJSONString(asSubTaskList.stream().map(AdSubTaskRecord::getId).collect(Collectors.toSet())));
        //处理首次处理前失效
        dealRemindBerforeTask(startTime, endTime, asSubTaskList);
    }

    private void dealRemindBerforeTask(String startTime, String endTime, List<AdSubTaskRecord> asSubTaskList) {
        //根据子患者获取复诊日期为当日，状态为待就诊的记录
        Result<List<Long>> result = getCureOrder(startTime, endTime, asSubTaskList);
        if (result == null) {
            return;
        }
        //子患者处理前失效的子工单
        List<Long> patientNoEffectIdList = new ArrayList<>();
        //获取失效工单
        List<Long> noEffectOrderIdList = getWorkOrderAndPatientList(asSubTaskList, result, patientNoEffectIdList);
        //获取失效工单的所有子待办
        List<AdSubTaskRecord> adSubTaskRecords = getAdSubTaskRecords(noEffectOrderIdList, null);
        log.info("健管处理前定时任务-失效子工单ID：{}----失效工单ID-失效工单的所有子工单：{}",JSON.toJSONString(patientNoEffectIdList), JSON.toJSONString(noEffectOrderIdList), JSON.toJSONString(adSubTaskRecords));
        //处理子待办及工单
        dealSubTaskAndOrder(patientNoEffectIdList, adSubTaskRecords);
    }

    private void dealSubTaskAndOrder(List<Long> patientNoEffectIdList, List<AdSubTaskRecord> adSubTaskRecords) {
        //失效子工单集合
        List<AdSubTaskRecord> noEffectRecord = new ArrayList<>();
        //失效工单
        List<Long> noEffectOrderList = new ArrayList<>();
        //完成工单
        List<Long> completeOrderList = new ArrayList<>();
        //组装失效子工单、失效工单、完成工单
        buildCompleteOrInvilidOrder(patientNoEffectIdList, adSubTaskRecords, noEffectRecord, noEffectOrderList, completeOrderList);
        log.info("健管处理前定时任务-失效工单：{}----完成工单：{}", JSON.toJSONString(noEffectOrderList), JSON.toJSONString(completeOrderList));
        //子工单入库留痕
        sendSubTaskRecord(noEffectRecord);
        //构建工单修改事件及日志
        sendWorkOrder(noEffectOrderList, completeOrderList);
    }

    private Result<List<Long>> getCureOrder(String startTime, String endTime, List<AdSubTaskRecord> asSubTaskList) {
        // 获取当前日期和时间
        LocalDateTime now = LocalDateTime.now();
        //今天 年月日：00:00:00
        LocalDateTime todayStart = now.with(LocalTime.MIDNIGHT);
        //昨天 年月日：00:00:00
        LocalDateTime yesterdayDate = todayStart.plusDays(WorkOrderConstant.NEGATIVE_ONE_INTEGER);
        String yesterday = StringUtils.isNotBlank(startTime) ? startTime : DateUtil.localDateTimeConverToString(yesterdayDate, DateUtil.DATE_FORMAT_STR);
        String today = StringUtils.isNotBlank(endTime) ? endTime : DateUtil.localDateTimeConverToString(todayStart, DateUtil.DATE_FORMAT_STR);
        log.info("健管处理前定时任务-待就诊记录,获取预约单入参-today：{}---tomorrow：{}",yesterday,today);
        Result<List<Long>> result = getCureInfo(yesterday, today, asSubTaskList);
        if (Objects.isNull(result) || CollectionUtil.isEmpty(result.getData())) {
            return null;
        }
        log.info("健管处理前定时任务-待就诊记录,获取预约单入参-today：{}---tomorrow：{}-result.getData.size：{},待就诊ID集合：{}",yesterday,today,result.getData().size(),JSON.toJSONString(result.getData()));
        return result;
    }

    private List<Long> queryOrderId() {
        //1.获取健管工单待分配、待处理记录
        List<WorkOrderInfoRespDto> workOrderInfoRespDtos = getWorkOrderInfoRespDtos();
        if (CollectionUtils.isEmpty(workOrderInfoRespDtos)) {
            log.info("startFollowUpRemindDealBeforeNoEffect-workOrderInfoRespDtos为空");
            return null;
        }
        //2.过滤firstDealTime不为空的记录
        workOrderInfoRespDtos.removeIf(x -> Objects.nonNull(parseExtraInfoJson(x.getExtraInfo()).getFirstDealTime()));
        //3.获取子患者信息-未完成、处理中
        return workOrderInfoRespDtos.stream().map(WorkOrderInfoRespDto::getId).collect(Collectors.toList());
    }

    @Override
    public void dealSubTaskStatusByOrderId(BatchDealSubTaskRequest request) {
        LambdaQueryWrapper<AdSubTaskRecord> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.in(AdSubTaskRecord::getWorkOrderId,request.getOrderList());
        lambdaQueryWrapper.in(AdSubTaskRecord::getTaskStatus,Arrays.asList(SubTaskStatusEnum.DOING_STR.getCode(),SubTaskStatusEnum.NOT_STR.getCode()));
        lambdaQueryWrapper.eq(AdSubTaskRecord::getDelFlag,DelFlagEnum.NO.getValue());
        List<AdSubTaskRecord> list = adSubTaskRecordService.list(lambdaQueryWrapper);
        log.info("处理子工单状态-查询子待办信息：{}", JSON.toJSONString(list));
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        //处理子工单状态
        dealSubTaskStatus(list,request.getStatus(),request.getType());
    }

    @Override
    public void dealSubTaskStatus(String orderIds) {
        log.info("子待办数据处理开始");
        WorkOrderInfoQueryReq workOrderInfoQueryReq = new WorkOrderInfoQueryReq();
        if (StringUtils.isNotBlank(orderIds)) {
            List<String> strings = Arrays.asList(orderIds.split(","));
            List<Long> orderIdList = strings.stream().map(x -> Long.valueOf(x)).collect(Collectors.toList());
            workOrderInfoQueryReq.setWorkOrderIdList(orderIdList);
        }
        workOrderInfoQueryReq.setStateList(Arrays.asList(WorkOrderState.FINISHED.getCode(),WorkOrderState.INVALID.getCode()));
        workOrderInfoQueryReq.setBusinessType(WorkOrderBusinessTypeEnum.FOLLOWUP_REMINDER.getCode());
        List<WorkOrderInfoRespDto> workOrderInfoRespDtoList = workOrderCenterFeignPlus.queryWorkOrderId(workOrderInfoQueryReq);
        if (CollectionUtils.isEmpty(workOrderInfoRespDtoList)) {
            return;
        }
        List<List<WorkOrderInfoRespDto>> partition = Lists.partition(workOrderInfoRespDtoList, batchCount);
        int i = 1;
        for (List<WorkOrderInfoRespDto> workOrderInfoRespDtos : partition) {
            log.info("子待办数据处理-分批第"+ i +"次处理工单信息");
            List<Long> orderIdList = workOrderInfoRespDtos.stream().map(WorkOrderInfoRespDto::getId).collect(Collectors.toList());
            Map<Long, WorkOrderInfoRespDto> orderIdOrderMap = workOrderInfoRespDtos.stream().collect(Collectors.toMap(WorkOrderInfoRespDto::getId, Function.identity()));

            LambdaQueryWrapper<AdSubTaskRecord> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.eq(AdSubTaskRecord::getDelFlag,DelFlagEnum.NO.getValue());
            lambdaQueryWrapper.eq(AdSubTaskRecord::getTaskStatus,SubTaskStatusEnum.NOT_STR.getCode());
            lambdaQueryWrapper.in(AdSubTaskRecord::getWorkOrderId,orderIdList);
            List<AdSubTaskRecord> list = adSubTaskRecordService.list(lambdaQueryWrapper);
            if (CollectionUtils.isEmpty(list)) {
                i++;
                continue;
            }

            for (AdSubTaskRecord adSubTaskRecord : list) {
                WorkOrderInfoRespDto workOrderInfoRespDto = orderIdOrderMap.get(adSubTaskRecord.getWorkOrderId());
                if (Objects.nonNull(workOrderInfoRespDto) && WorkOrderState.INVALID.getCode().equals(workOrderInfoRespDto.getState())) {
                    adSubTaskRecord.setTaskStatus(SubTaskStatusEnum.NO_EFFECT_STR.getCode());
                    adSubTaskRecord.setFinishFlag(SubTaskFinishFlagEnum.AUTO.getCode());
                } else {
                    adSubTaskRecord.setTaskStatus(SubTaskStatusEnum.FINISHED_STR.getCode());
                    adSubTaskRecord.setFinishFlag(SubTaskFinishFlagEnum.AUTO.getCode());
                }
                adSubTaskRecord.setChangedAt(workOrderInfoRespDto.getCompleteTime());
            }
            log.info("子待办数据处理-处理子待办状态ID集合为：{}", JSON.toJSONString(list.stream().map(AdSubTaskRecord::getId).collect(Collectors.toList())));
            adSubTaskRecordService.updateBatchById(list);
            log.info("子待办数据处理-分批第"+ i +"次已处理工单信息集合大小"+i * batchCount);
            i++;
        }
        log.info("子待办数据处理结束");
    }

    @Override
    public void startFollowUpRemindCreateDaOrder(List<Long> ucDoctorIds) {
        log.info("生成健管工单-startFollowUpRemindCreateDaOrder-进入");
        // 加锁
        String redisKey = RedisKeyGenerator.WORK_ORDER_REMIND_CREATE_DA_ORDER;
        // 不存在时赋值 value 并设置过期时间  如果成功，则继续  如果不成功，说明有正在执行的操作  这里需要考虑到等待的时候
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "FINISH", 600, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.info("当前还有复诊提醒失效工单任务没处理完, 请稍后再试");
            return ;
        }
        try {
            workOrderService.followUpRemindCreateDaOrder(ucDoctorIds);
        } finally {
            if (Boolean.TRUE.equals(redisTemplate.hasKey(redisKey))) {
                redisTemplate.delete(redisKey);
            }
        }
        log.info("生成健管工单-startFollowUpRemindCreateDaOrder-完成");
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void followUpRemindCreateDaOrder(List<Long> ucDoctorIds) {
        LocalDate localDate = LocalDate.now().plusDays(newFollowupReminderDay);
        // 根据日期查询待就诊复诊预约单
        List<CureReserveWorkOrderDTO> cureListResult = cureFeignPlus.getToConsultCureReservesByDate(localDate);
        log.info("生成健管工单-接口入参ucDoctorIds：{}，获取预约单返参cureListResult：{}，", JSON.toJSONString(ucDoctorIds),JSON.toJSONString(CollectionUtil.isNotEmpty(cureListResult) ? cureListResult.stream().map(CureReserveWorkOrderDTO::getCureReserveId).collect(Collectors.toList()) : null));
        if (CollectionUtils.isEmpty(cureListResult)) {
            return;
        }
        //如果有doctorIds，只限制这几个医生可以生成
        List<CureReserveWorkOrderDTO> filterList = buildFilterCureList(cureListResult, ucDoctorIds);
        //过滤黑名单医生
        List<CureReserveWorkOrderDTO> filterBlackCureList = filterBlackDoctor(filterList);
        //过滤已处理过的BD工单
        List<CureReserveWorkOrderDTO> filterDealBdUcDoctorList = filterDealBdUcDoctorId(filterBlackCureList);
        //过滤患者不存在
        List<CureReserveWorkOrderDTO> filterPatientCureList = filterNoExistPatient(filterDealBdUcDoctorList);
        //过滤医生不存在
        List<CureReserveWorkOrderDTO> filterDoctorCureList = filterNoExistDoctor(filterPatientCureList);
        //处理工单
        dealDaWorkOrder(filterDoctorCureList);
    }

    @Override
    public Result<Void> doctorAssistantSubmitFeedback(EfficacyFeedbackBO bo) {
        bo.setFlowFeedbackResultStatus(bo.getFlowResultStatus());
        if (FlowFeedbackResultEnum.FLOW_RESULT_DURING_MEDICATION.getCode().equals(bo.getFlowFeedbackResultStatus())) {
            AssertUtils.notTrue(Objects.isNull(bo.getMedicationEndDate()), "下次跟进时间不能为空");
        }
        // 校验填写有效期
        FollowUpPlanCardDetailVO followupPlanCardDetail = followUpCardFeignPlus.getFollowupPlanCardDetail(bo.getFollowUpPlanCardId());
        if (Objects.isNull(followupPlanCardDetail)) {
            return Result.success();
        }
        DaDoctorAssistantVO daDoctorAssistantVO = daDoctorAssistantFeignPlus.selectByUcUserId(UserUtil.getUserId());
        bo.setCommitUserName(daDoctorAssistantVO.getRealName());
        bo.setCommitUserId(UserUtil.getUserId());
        bo.setCommitAccountType(UserUtil.getRole());
        feedbackResultContext.handleFeedback(bo, followupPlanCardDetail);
        return Result.success();
    }

    @Override
    public void sendNewFollowUpReminderTomorrowWorkOrder(FollowUpReminderBdWorkOrderMqMsg message) {
        if (Objects.isNull(message) || CollectionUtils.isEmpty(message.getCreateFollowUpReminderList()) || Objects.isNull(message.getSendPartitionNum())) {
            return;
        }

        String redisKey = RedisKeyGenerator.getSendNewFollowUpReminderTomorrowPartitionLockKey(Long.valueOf(message.getSendPartitionNum()));
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "sendNewFollowUpReminder", sendFollowupTomorrowPartitionNumKey, TimeUnit.MINUTES);
        if (absent == null || !absent) {
            log.info("Ai复诊提醒正在创建中:{}", message.getSendPartitionNum());
            return;
        }

        try {
            //将参数转为Map<Long, List<CureReserveWorkOrderDTO>>
            Map<Long, List<CureReserveWorkOrderDTO>> ucDoctorIdMap = buildUcDoctorMapFromMessage(message);

            // 构造参数，注册场景，发送主动服务
            savePreFollowupAiScene(ucDoctorIdMap);
        } catch (Exception e) {
            log.error("Ai复诊提醒-批量创建失败：{}", JSONObject.toJSONString(e));
        } finally {
            if (Boolean.TRUE.equals(redisTemplate.hasKey(redisKey))) {
                redisTemplate.delete(redisKey);
            }
        }
    }

    private void savePreFollowupAiScene(Map<Long, List<CureReserveWorkOrderDTO>> ucDoctorIdMap) {
        //遍历医生维度，同一个医生下的先创建，以医生为条件，所以需要循环两次，数据量较小
        for (Map.Entry<Long, List<CureReserveWorkOrderDTO>> entry : ucDoctorIdMap.entrySet()) {
            List<CureReserveWorkOrderDTO> cureReserves = entry.getValue();
            for (CureReserveWorkOrderDTO dto : cureReserves) {
                try {
                    PreWaitBuyAiAgentServiceMqMsg preWaitBuyAiAgentServiceMqMsg = new PreWaitBuyAiAgentServiceMqMsg();
                    preWaitBuyAiAgentServiceMqMsg.setUcPatientId(dto.getUcPatientId());
                    preWaitBuyAiAgentServiceMqMsg.setUcDoctorId(dto.getUcDoctorId());
                    preWaitBuyAiAgentServiceMqMsg.setSceneCode(AiSceneCodeWorkOrderTypeEnum.FOLLOWUP_REMINDER_ISSUANCE.getName());
                    preWaitBuyAiAgentServiceMqMsg.setCureReserveId(dto.getCureReserveId());

                    recomFeignPlus.saveAiAgentAndMsgSendCommonService(preWaitBuyAiAgentServiceMqMsg);
                } catch (Exception e) {
                    log.error("Ai复诊提醒-创建失败：{}", JSONObject.toJSONString(e));
                    systemAlarmProducer.sendSystemAlarm("Ai复诊提醒-定时任务执行失败" + ucDoctorIdMap.entrySet(), "", e.toString(), 1);
                }
            }
        }
    }

    @Override
    public void createRequireFollowWorkOrder(RequireFollowWorkOrderMqMsg message) {
        if (Objects.isNull(message) || Objects.isNull(message.getUcPatientId())) {
            return;
        }

        PatientVO patientVO = patientFeignPlus.selectByUcUserId(message.getUcPatientId());
        if (Objects.isNull(patientVO)) {
            log.info("生成需求跟踪工单，患者不存在：{}", message);
            return;
        }

        List<Long> patient = new ArrayList<>();
        patient.add(message.getUcPatientId());
        List<PatientPersonalDoctorDTO> patientPersonalDoctorDTOS = userFeignPlus.selectPatientBindingByUcPatientIds(patient);
        if (CollectionUtils.isNotEmpty(patientPersonalDoctorDTOS)) {
            return;
        }

        //查询是否有健管填写的下次跟踪数据
        RequireFollowListDTO requireFollowListDTO = new RequireFollowListDTO();
        requireFollowListDTO.setUcPatientId(message.getUcPatientId());
        requireFollowListDTO.setRecordSendStatus(RequireFollowSendStatusEnum.WAIT_PUSH.getValue());
        String patientName = patientVO.getName() == null ? patientVO.getNickName() : patientVO.getName();
        message.setWorkOrderTask(String.format(WorkOrderEventConstant.REQUIRE_FOLLOW_WORK_ORDER_TASK, patientName));

        //创建需求跟踪工单
        WorkOrderEventRequest<RequireFollowWorkOrderMqMsg> request = new WorkOrderEventRequest<>();
        request.setEventName(WorkOrderEventConst.REQUIREMENT_TRACKING_CREATE_EVENT);
        request.setRequest(message);
        String workOrderId = workOrderEventService.sendEventHandle(request);

        //埋点
        if (StrUtil.isNotBlank(workOrderId)) {
            RequireFollowTraceEventReq requireFollowTraceEventReqBuilder = RequireFollowTraceEventReq.builder()
                    .bussinessId(workOrderId)
                    .bussinessType(EventTraceConstant.REQUIRE_FOLLOW_TRACE)
                    .eventType(EventTraceConstant.REQUIRE_FOLLOW_TRACE)
                    .patientVO(patientVO)
                    .build();
            WorkOrderInfoResp workOrderInfoResp = workOrderCenterFeignPlus.queryById(Long.valueOf(workOrderId));
            if (Objects.nonNull(workOrderInfoResp)){
                eventTraceSDK.preSaveBusinessEventRecord(new RequireFollowTraceEvent(), new RequireFollowTraceEventRecordFactory(requireFollowTraceEventReqBuilder,workOrderInfoResp));
            }
        }
    }

    private List<CureReserveWorkOrderDTO> filterNoExistDoctor(List<CureReserveWorkOrderDTO> filterPatientCureList) {
        if (CollectionUtils.isEmpty(filterPatientCureList)) {
            return null;
        }
        //获取医生
        List<Long> ucDoctorIdList = filterPatientCureList.stream().map(CureReserveWorkOrderDTO::getUcDoctorId).collect(Collectors.toList());
        Map<Long, DoctorVO> doctorMap = queryDoctorList(ucDoctorIdList);
        if (CollectionUtil.isNotEmpty(doctorMap) && CollectionUtil.isNotEmpty(doctorMap.keySet())) {
            log.info("生成健管工单-过滤不存在的医生-过滤预约单ID：{}",JSON.toJSONString(filterPatientCureList.stream().filter(cure -> !doctorMap.keySet().contains(cure.getUcDoctorId())).map(CureReserveWorkOrderDTO::getCureReserveId).collect(Collectors.toList())));
            filterPatientCureList.removeIf(cure -> !doctorMap.keySet().contains(cure.getUcDoctorId()));
        }
        return filterPatientCureList;
    }

    private List<CureReserveWorkOrderDTO> filterNoExistPatient(List<CureReserveWorkOrderDTO> filterDealBdUcDoctorList) {
        //获取患者
        Map<Long, PatientVO> patientMap = queryPaientList(filterDealBdUcDoctorList);
        if (CollectionUtil.isNotEmpty(patientMap) && CollectionUtil.isNotEmpty(patientMap.keySet())) {
            log.info("生成健管工单-过滤不存在的患者-过滤预约单ID：{}",JSON.toJSONString(filterDealBdUcDoctorList.stream().filter(cure -> !patientMap.keySet().contains(cure.getUcPatientId())).map(CureReserveWorkOrderDTO::getCureReserveId).collect(Collectors.toList())));
            filterDealBdUcDoctorList.removeIf(cure -> !patientMap.keySet().contains(cure.getUcPatientId()));
            //过滤注销掉的患者
            List<Long> signOutPatient = new ArrayList<>();
            for (PatientVO patientVO : patientMap.values()) {
                if (StringUtils.isNotBlank(patientVO.getUnionId()) && patientVO.getUnionId().startsWith(StrUtil.DASHED)) {
                    signOutPatient.add(patientVO.getUcUserId());
                }
            }
            log.info("生成健管工单-过滤注销的患者signOutPatient：{}", JSON.toJSONString(signOutPatient));
            filterDealBdUcDoctorList.removeIf(cure -> signOutPatient.contains(cure.getUcPatientId()));
        }
        return filterDealBdUcDoctorList;
    }

    private List<CureReserveWorkOrderDTO> filterDealBdUcDoctorId(List<CureReserveWorkOrderDTO> filterBlackCureList) {
        if (CollectionUtils.isEmpty(filterBlackCureList)) {
            return null;
        }
        //获取今天已处理的工单
        List<WorkOrderInfoResp> bdDealWorkOrderList = getWorkOrderInfoResps();
        if (CollectionUtil.isEmpty(bdDealWorkOrderList)) {
            return filterBlackCureList;
        }
        Set<Long> dealUcDoctorId = bdDealWorkOrderList.stream().map(order -> {
            HealthExtraInfo healthExtraInfo = JSON.parseObject(order.getExtraInfo(), HealthExtraInfo.class);
            if (Objects.nonNull(healthExtraInfo.getUcDoctorId())) {
                return healthExtraInfo.getUcDoctorId();
            }
            return null;
        }).collect(Collectors.toSet());
        if (CollectionUtil.isEmpty(dealUcDoctorId)) {
            return filterBlackCureList;
        }
        log.info("生成健管工单-获取已处理的BD工单ID集合：{}，已处理医生ID集合dealUcDoctorId：{}", JSON.toJSONString(bdDealWorkOrderList.stream().map(WorkOrderInfoResp::getId).collect(Collectors.toList())),JSON.toJSONString(dealUcDoctorId));
        List<CureReserveWorkOrderDTO> cureReserveWorkOrder = filterBlackCureList.stream().filter(cure -> !dealUcDoctorId.contains(cure.getUcDoctorId())).collect(Collectors.toList());
        return cureReserveWorkOrder;
    }

    private List<WorkOrderInfoResp> getWorkOrderInfoResps() {
        QueryWorkOrderListReq queryWorkOrderListReq = new QueryWorkOrderListReq();
        queryWorkOrderListReq.setCreatedOnFrom(LocalDateTime.of(LocalDate.from(LocalDateTime.now()),LocalDateTime.MIN.toLocalTime()));
        queryWorkOrderListReq.setCreatedOnTo(LocalDateTime.of(LocalDate.from(LocalDateTime.now()),LocalDateTime.MAX.toLocalTime()));
        queryWorkOrderListReq.setType(WorkOrderType.BD_REPLY.getCode());
        queryWorkOrderListReq.setBusinessType(WorkOrderBusinessType.FOLLOWUP_REMINDER.getCode());
        queryWorkOrderListReq.setStates(new HashSet<>(Arrays.asList(WorkOrderState.DOING.getCode(),WorkOrderState.FINISHED.getCode())));
        List<WorkOrderInfoResp> bdDealWorkOrderList = workOrderCenterFeignPlus.queryWorkOrderList(queryWorkOrderListReq);
        return bdDealWorkOrderList;
    }

    private void dealDaWorkOrder(List<CureReserveWorkOrderDTO> filterNoCreateCureList) {
        if (CollectionUtils.isEmpty(filterNoCreateCureList)) {
            return;
        }
        log.info("生成健管工单-预约单过滤完成id集合：{}", JSON.toJSONString(filterNoCreateCureList.stream().map(CureReserveWorkOrderDTO::getCureReserveId).collect(Collectors.toList())));
        //预约单根据医生分组
        Map<Long, List<CureReserveWorkOrderDTO>> ucDoctorIdMap = filterNoCreateCureList.stream().collect(Collectors.groupingBy(CureReserveWorkOrderDTO::getUcDoctorId));
        //组装工单信息
        List<WorkOrderInfoBO> workOrderInfoBos = buildDaWorkOrderList(ucDoctorIdMap);
        Map<Long, String> ucDoctorWorkIdMap = new HashedMap();
        //保存工单
        saveWorkOrder(workOrderInfoBos, ucDoctorWorkIdMap);
        //处理子待办
        dealSubRecord(ucDoctorIdMap, ucDoctorWorkIdMap);
    }

    private void saveWorkOrder(List<WorkOrderInfoBO> workOrderInfoBos, Map<Long, String> ucDoctorWorkIdMap) {
        if (CollectionUtil.isEmpty(workOrderInfoBos)) {
            return;
        }
        //开关
        if (onCreateDaOrder) {
            workOrderInfoBos.forEach(order -> {
                AssistantCreateEventReq assistantCreateEventReq = new AssistantCreateEventReq();
                BeanUtils.copyProperties(order, assistantCreateEventReq);
                HealthExtraInfo healthExtraInfo = JSON.parseObject(order.getExtraInfo(), HealthExtraInfo.class);
                assistantCreateEventReq.setExtraInfo(healthExtraInfo);
                try {
                    JSONObject jsonObject = workOrderCenterFeignClient.sendEventHandle((JSONObject) JSONObject.toJSON(assistantCreateEventReq));
                    if (Objects.nonNull(jsonObject.get(WorkOrderConstant.CODE)) && WorkOrderConstant.SUCCESS_CODE.equals((Integer) jsonObject.get(WorkOrderConstant.CODE))) {
                        String data = String.valueOf(jsonObject.get(WorkOrderConstant.DATA));
                        ucDoctorWorkIdMap.put(healthExtraInfo.getUcDoctorId(), data);
                    }
                } catch (Exception e) {
                    log.error("生成健管工单-保存工单信息异常-工单入参assistantCreateEventReq：{}，异常返回信息e：{}", JSON.toJSONString(assistantCreateEventReq), JSON.toJSONString(e));
                }
            });
        }
        log.info("生成健管工单-工单生成记录集合ucDoctorWorkIdMap：{}",JSON.toJSONString(ucDoctorWorkIdMap));
    }

    private void dealSubRecord(Map<Long, List<CureReserveWorkOrderDTO>> ucDoctorIdMap, Map<Long, String> ucDoctorWorkIdMap) {
        if (CollectionUtil.isEmpty(ucDoctorWorkIdMap)) {
            return;
        }
        // 保存到ad_sub_task_record
        List<AdSubTaskRecord> returnList = new ArrayList<>();
        for (Map.Entry<Long, List<CureReserveWorkOrderDTO>> entry : ucDoctorIdMap.entrySet()) {
            if (StringUtils.isBlank(ucDoctorWorkIdMap.get(entry.getKey()))) {
                log.warn("复诊提醒-未获取到医生对应工单id:{} ucDoctorWorkIdMap:{}", entry.getKey(), JSONObject.toJSONString(ucDoctorWorkIdMap));
                continue;
            }
            String workId = ucDoctorWorkIdMap.get(entry.getKey());
            // 构造父代办参数，并保存
            AdSubTaskRecord parentSubTaskRecord = buildDaParentSubRecord(entry, workId);
            adSubTaskRecordService.save(parentSubTaskRecord);
            //组装
            returnList.addAll(buildDaSubRecord(entry.getValue(),workId,parentSubTaskRecord.getId()));
        }
        List<List<AdSubTaskRecord>> partition = Lists.partition(returnList, batchSaveSubRecord);
        log.info("生成健管工单-处理子待办");
        for (List<AdSubTaskRecord> adSubTaskRecords : partition) {
            adSubTaskRecordService.saveBatch(adSubTaskRecords);
        }
    }

    private List<AdSubTaskRecord> buildDaSubRecord(List<CureReserveWorkOrderDTO> cureList,String workId,Long parentTaskId) {
        List<AdSubTaskRecord> returnList = new ArrayList<>();
        //cureList，ucPatientId，groupBy
        Map<Long, List<CureReserveWorkOrderDTO>> ucPatientCureGroupBy = cureList.stream().collect(Collectors.groupingBy(CureReserveWorkOrderDTO::getUcPatientId));
        for (Map.Entry<Long, List<CureReserveWorkOrderDTO>> entry : ucPatientCureGroupBy.entrySet()) {
            AdSubTaskRecord adSubTaskRecord = new AdSubTaskRecord();
            adSubTaskRecord.setWorkOrderId(Long.valueOf(workId));
            //1,2,3
            String cureIds = entry.getValue().stream().sorted(Comparator.comparing(CureReserveWorkOrderDTO::getCureReserveId)).map(CureReserveWorkOrderDTO::getCureReserveId).map(Object::toString).collect(Collectors.joining(","));
            adSubTaskRecord.setBusinessId(cureIds);
            adSubTaskRecord.setBusinessType(AdSubTaskRecordBusinessTypeEnum.DA_CURE_RESERVE_ORDER.getDescription());
            adSubTaskRecord.setConditionStatus(AdSubTaskRecordConditionStatusEnum.ORIGINAL_STATE.getValue());
            adSubTaskRecord.setParentTaskId(parentTaskId);
            //存放患者ucUserId
            String patientIds = entry.getValue().stream().map(CureReserveWorkOrderDTO::getUcPatientId).distinct().map(Object::toString).collect(Collectors.joining(","));
            adSubTaskRecord.setRemarks(patientIds);
            returnList.add(adSubTaskRecord);
        }
        return returnList;
    }

    private AdSubTaskRecord buildDaParentSubRecord(Map.Entry<Long, List<CureReserveWorkOrderDTO>> entry, String workId) {
        AdSubTaskRecord adSubTaskRecord = new AdSubTaskRecord();
        adSubTaskRecord.setWorkOrderId(Long.valueOf(workId));
        adSubTaskRecord.setBusinessId(entry.getValue().get(0).getUcDoctorId().toString());
        adSubTaskRecord.setBusinessType(AdSubTaskRecordBusinessTypeEnum.DA_CURE_RESERVE_ORDER.getDescription());
        adSubTaskRecord.setConditionStatus(AdSubTaskRecordConditionStatusEnum.ORIGINAL_STATE.getValue());
        buildExtraPatent(entry.getValue(), adSubTaskRecord);
        return adSubTaskRecord;
    }

    private List<WorkOrderInfoBO> buildDaWorkOrderList(Map<Long, List<CureReserveWorkOrderDTO>> ucDoctorIdMap) {
        List<Long> ucDoctorIds = new ArrayList<>(ucDoctorIdMap.keySet());
        //过滤已生成健管工单的医生
        List<Long> ucDoctorIdList = filterExistDaWorkOrder(ucDoctorIds);
        log.info("生成健管工单-过滤已生成健管工单医生后id集合：{}", JSON.toJSONString(ucDoctorIdList));
        if (CollectionUtil.isEmpty(ucDoctorIdList)) {
            return null;
        }
        List<List<Long>> partition = Lists.partition(ucDoctorIdList, batchBuildDaOrderCount);
        List<WorkOrderInfoBO> result = new ArrayList<>();
        for (List<Long> ucDoctorIdsPartition : partition) {
            //组装工单
            result.addAll(buildDaWorkOrder(ucDoctorIdsPartition,ucDoctorIdMap));
        }
        log.info("生成健管工单-组装工单集合大小：{}", JSON.toJSONString(result.size()));
        return result;
    }

    private List<Long> filterExistDaWorkOrder(List<Long> ucDoctorIds) {
        List<List<Long>> partition = Lists.partition(ucDoctorIds, batchBuildDaOrderCount);
        List<Long> existUcDoctorId = new ArrayList<>();
        for (List<Long> ids : partition) {
            //获取医生今天已生成的健管工单
            Map<Long, Long> daOrderMap = queryBdWorkOrder(ids,WorkOrderType.DA_FOLLOW.getCode());
            if (Objects.nonNull(daOrderMap) && CollectionUtil.isNotEmpty(daOrderMap.keySet())) {
                existUcDoctorId.addAll(daOrderMap.keySet());
            }
        }
        log.info("生成健管工单-已生成健管工单医生id集合existUcDoctorId：{}", JSON.toJSONString(existUcDoctorId));
        ucDoctorIds.removeIf(id -> existUcDoctorId.contains(id));
        return ucDoctorIds;
    }

    private List<WorkOrderInfoBO> buildDaWorkOrder(List<Long> ucDoctorIdsPartition,Map<Long, List<CureReserveWorkOrderDTO>> ucDoctorIdMap) {
        List<CureReserveWorkOrderDTO> cureReserveWorkOrderList = buildCureList(ucDoctorIdsPartition, ucDoctorIdMap);
        //获取患者
        Map<Long, PatientVO> patientMap = queryPaientList(cureReserveWorkOrderList);
        //获取医生
        List<Long> ucDoctorIdList = cureReserveWorkOrderList.stream().map(CureReserveWorkOrderDTO::getUcDoctorId).collect(Collectors.toList());
        Map<Long, DoctorVO> doctorMap = queryDoctorList(ucDoctorIdList);
        //获取bdUserInfo
        Map<Long, BsUserInfoVO> bdUserInfoMap = queryBdUserInfoList(ucDoctorIdList);
        //获取三方群聊信息
        Map<String, WorkOrderGroupInfoDTO> groupMap = queryGroupList(cureReserveWorkOrderList,ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
        //获取私聊群
        Map<String, WorkOrderGroupInfoDTO> privateGroupMap = queryGroupList(cureReserveWorkOrderList,ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
        //获取bd工单
        Map<Long, Long> bdOrderMap = queryBdWorkOrder(ucDoctorIdList,WorkOrderType.BD_REPLY.getCode());
        //组装工单实体
        return buildOrderEntity(ucDoctorIdMap,ucDoctorIdsPartition,patientMap,doctorMap,bdUserInfoMap,groupMap,privateGroupMap,bdOrderMap,null, null);
    }

    private List<WorkOrderInfoBO> buildOrderEntity(Map<Long, List<CureReserveWorkOrderDTO>> ucDoctorIdMap,List<Long> ucDoctorIdsPartition,Map<Long, PatientVO> patientMap,Map<Long, DoctorVO> doctorMap,Map<Long, BsUserInfoVO> bdUserInfoMap,Map<String, WorkOrderGroupInfoDTO> groupMap,Map<String, WorkOrderGroupInfoDTO> privateGroupMap,Map<Long, Long> bdOrderMap,String chatSummeryId, Integer isComplaint) {
        List<WorkOrderInfoBO> workOrderInfoResps = new ArrayList<>();
        for(Long ucDoctorId : ucDoctorIdsPartition) {
            WorkOrderInfoBO info = new WorkOrderInfoBO();
            //设置工单信息
            assignOrderInfo(doctorMap, bdOrderMap, ucDoctorId, info);
            HealthExtraInfo healthExtraInfo = new HealthExtraInfo();
            //设置患者信息
            assignPatient(ucDoctorIdMap, patientMap, ucDoctorId, healthExtraInfo);
            //设置医生信息
            assignDoctor(doctorMap, ucDoctorId, healthExtraInfo);
            //设置bd信息
            assignBdInfo(bdUserInfoMap, ucDoctorId, healthExtraInfo);
            //设置群信息
            assignGroup(ucDoctorIdMap, groupMap, privateGroupMap, ucDoctorId, healthExtraInfo);
            healthExtraInfo.setReminderType(AccountTypeEnum.DOCTOR.getValue());
            //设置subWorkOrder
            healthExtraInfo.setSubWorkOrder(buildSubWorkOrder(ucDoctorIdMap,ucDoctorId));
            healthExtraInfo.setWorkOrderTask(WorkOrderConstant.WORKORDERTASK);
            healthExtraInfo.setChatSummaryId(chatSummeryId);
            healthExtraInfo.setIsComplaint(isComplaint);
            info.setExtraInfo(JSON.toJSONString(healthExtraInfo));
            workOrderInfoResps.add(info);
        }
        return workOrderInfoResps;
    }

    private void assignOrderInfo(Map<Long, DoctorVO> doctorMap, Map<Long, Long> bdOrderMap, Long ucDoctorId, WorkOrderInfoBO info) {
        info.setTitle(String.format("“%s”医生复诊提醒工单", Objects.nonNull(doctorMap.get(ucDoctorId)) ? doctorMap.get(ucDoctorId).getName() : null));
        info.setPriority(WorkOrderPriority.NORMAL.getCode());
        info.setSource(WorkOrderSource.SYSTEM.getCode());
        info.setParentId((Objects.nonNull(bdOrderMap) && Objects.nonNull(bdOrderMap.get(ucDoctorId))) ? bdOrderMap.get(ucDoctorId) : 0L);
        info.setWorkOrderBusinessType(WorkOrderBusinessType.FOLLOWUP_REMINDER.getCode());
        info.setTenantId(TenantIdEnum.STRONG_HEALTH.getCode());
        info.setEventName(WorkOrderConstant.ASSISTANTCREATEEVENT);
        info.setRequestId(IdWorker.getId());
    }

    private void assignGroup(Map<Long, List<CureReserveWorkOrderDTO>> ucDoctorIdMap, Map<String, WorkOrderGroupInfoDTO> groupMap, Map<String, WorkOrderGroupInfoDTO> privateGroupMap, Long ucDoctorId, HealthExtraInfo healthExtraInfo) {
        if (Objects.nonNull(groupMap)) {
            WorkOrderGroupInfoDTO workOrderGroupInfoDTO = groupMap.get(ucDoctorId + StrUtil.DASHED + ucDoctorIdMap.get(ucDoctorId).get(0).getUcPatientId());
            healthExtraInfo.setDoctorPatientGroupId(Objects.nonNull(workOrderGroupInfoDTO) ? workOrderGroupInfoDTO.getGroupId() : "");
        }
        if (Objects.nonNull(privateGroupMap)) {
            WorkOrderGroupInfoDTO workOrderGroupInfoDTO = privateGroupMap.get(ucDoctorId + StrUtil.DASHED + ucDoctorIdMap.get(ucDoctorId).get(0).getUcPatientId());
            healthExtraInfo.setAssistantPatientGroupId(Objects.nonNull(workOrderGroupInfoDTO) ? workOrderGroupInfoDTO.getAssistantPatientGroupId() : "");
        }
    }

    private void assignBdInfo(Map<Long, BsUserInfoVO> bdUserInfoMap, Long ucDoctorId, HealthExtraInfo healthExtraInfo) {
        if (Objects.nonNull(bdUserInfoMap)) {
            if (Objects.nonNull(bdUserInfoMap.get(ucDoctorId))) {
                BsUserInfoVO bsUserInfoVO = bdUserInfoMap.get(ucDoctorId);
                healthExtraInfo.setUcBDId(bsUserInfoVO.getUcUserId());
                healthExtraInfo.setUcBDName(bsUserInfoVO.getUserName());
                healthExtraInfo.setErpSn(bsUserInfoVO.getErpId());
            }
        }
    }

    private void assignDoctor(Map<Long, DoctorVO> doctorMap, Long ucDoctorId, HealthExtraInfo healthExtraInfo) {
        if (Objects.nonNull(doctorMap) && Objects.nonNull(doctorMap.get(ucDoctorId))) {
            DoctorVO doctorVO = doctorMap.get(ucDoctorId);
            if (Objects.nonNull(doctorVO)) {
                healthExtraInfo.setDoctorId(doctorVO.getId());
                healthExtraInfo.setUcDoctorId(doctorVO.getUcUserId());
                healthExtraInfo.setUcDoctorName(doctorVO.getName());
                healthExtraInfo.setReminder(doctorVO.getName() == null ? "" : doctorVO.getName());
            }
        }
    }

    private void assignPatient(Map<Long, List<CureReserveWorkOrderDTO>> ucDoctorIdMap, Map<Long, PatientVO> patientMap, Long ucDoctorId, HealthExtraInfo healthExtraInfo) {
        if (Objects.nonNull(patientMap) && Objects.nonNull(ucDoctorIdMap.get(ucDoctorId).get(0).getUcPatientId())) {
            PatientVO patientVO = patientMap.get(ucDoctorIdMap.get(ucDoctorId).get(0).getUcPatientId());
            if (Objects.nonNull(patientVO)) {
                healthExtraInfo.setUcPatientId(patientVO.getUcUserId());
                healthExtraInfo.setPatientId(patientVO.getId());
                healthExtraInfo.setUcPatientName(patientVO.getName() == null ? patientVO.getNickName() : patientVO.getName());
                healthExtraInfo.setIcon(patientVO.getHeadUrl()!=null?patientVO.getHeadUrl(): StringUtils.EMPTY);
            }
        }
    }

    private List<CureReserveWorkOrderDTO> buildCureList(List<Long> ucDoctorIdsPartition,Map<Long, List<CureReserveWorkOrderDTO>> ucDoctorIdMap) {
        List<CureReserveWorkOrderDTO> filterNoCreateCureList = new ArrayList<>();
        for (Long id : ucDoctorIdsPartition) {
            filterNoCreateCureList.addAll(ucDoctorIdMap.get(id));
        }
        return filterNoCreateCureList;
    }

    private List<SubWorkOrder> buildSubWorkOrder(Map<Long, List<CureReserveWorkOrderDTO>> ucDoctorIdMap,Long ucDoctorId) {
        List<SubWorkOrder> subWorkOrders = new ArrayList<>();
        Map<Long, List<CureReserveWorkOrderDTO>> cureMap = ucDoctorIdMap.get(ucDoctorId).stream().collect(Collectors.groupingBy(CureReserveWorkOrderDTO::getUcPatientId));
        for (Long ucPatientId : cureMap.keySet()) {
            List<CureReserveWorkOrderDTO> cureReserveInfoResponses = cureMap.get(ucPatientId);
            String cureReserveIdsStr = cureReserveInfoResponses.stream().map(CureReserveWorkOrderDTO::getCureReserveId)
                    .map(String::valueOf).collect(Collectors.joining(","));
            SubWorkOrder subWorkOrder = new SubWorkOrder();
            subWorkOrder.setUcPatientId(ucPatientId);
            subWorkOrder.setUcPatientName(cureMap.get(ucPatientId).get(0).getPatientName());
            subWorkOrder.setCureReserveIds(cureReserveIdsStr);
            subWorkOrders.add(subWorkOrder);
        }
        return subWorkOrders;
    }

    private Map<Long,Long> queryBdWorkOrder(List<Long> ucDoctorIdList,Integer type) {
        QueryWorkOrderListReq queryWorkOrderListReq = new QueryWorkOrderListReq();
        queryWorkOrderListReq.setUcDoctorIds(new HashSet<>(ucDoctorIdList));
        queryWorkOrderListReq.setCreatedOnFrom(LocalDateTime.of(LocalDate.from(LocalDateTime.now()),LocalDateTime.MIN.toLocalTime()));
        queryWorkOrderListReq.setCreatedOnTo(LocalDateTime.of(LocalDate.from(LocalDateTime.now()),LocalDateTime.MAX.toLocalTime()));
        queryWorkOrderListReq.setType(type);
        queryWorkOrderListReq.setBusinessType(WorkOrderBusinessType.FOLLOWUP_REMINDER.getCode());
        List<WorkOrderInfoResp> bdWorkOrderList = workOrderCenterFeignPlus.queryWorkOrderList(queryWorkOrderListReq);
        if (CollectionUtil.isEmpty(bdWorkOrderList)) {
            return null;
        }
        Map<Long,Long> bdWorkOrderMap = new HashedMap();
        bdWorkOrderList.forEach(workOrder -> {
            HealthExtraInfo healthExtraInfo = JSON.parseObject(workOrder.getExtraInfo(), HealthExtraInfo.class);
            bdWorkOrderMap.put(healthExtraInfo.getUcDoctorId(),workOrder.getId());
        });
        log.info("生成健管工单-获取BD工单ID集合：{}，已处理医生ID集合dealUcDoctorId：{}", JSON.toJSONString(bdWorkOrderList.stream().map(WorkOrderInfoResp::getId).collect(Collectors.toList())),JSON.toJSONString(bdWorkOrderMap));
        return bdWorkOrderMap;
    }

    private Map<String,WorkOrderGroupInfoDTO> queryGroupList(List<CureReserveWorkOrderDTO> filterNoCreateCureList,Integer groupType) {
        List<BatchQueryGroupDTO> batchQueryGroupDtos = buildGroupParam(filterNoCreateCureList,groupType);
        List<WorkOrderGroupInfoDTO> groupList = workOrderEventParent.WorkOrderGroupInfoByUcUserIds(batchQueryGroupDtos);
        if (CollectionUtils.isEmpty(groupList)) {
            return null;
        }
        Map<String,WorkOrderGroupInfoDTO> map = new HashedMap();
        groupList.forEach(group -> {
            map.put(group.getUcDoctorId()+StrUtil.DASHED+group.getUcPatientId(),group);
        });
        return map;
    }

    private List<BatchQueryGroupDTO> buildGroupParam(List<CureReserveWorkOrderDTO> filterNoCreateCureList,Integer groupType) {
        List<BatchQueryGroupDTO> batchQueryGroupDtos = filterNoCreateCureList.stream().map(filterCureCreate -> {
            BatchQueryGroupDTO batchQueryGroupDto = new BatchQueryGroupDTO();
            batchQueryGroupDto.setGroupType(groupType);
            batchQueryGroupDto.setUcPatientId(filterCureCreate.getUcPatientId());
            batchQueryGroupDto.setUcDoctorId(filterCureCreate.getUcDoctorId());
            return batchQueryGroupDto;
        }).collect(Collectors.toList());
        return batchQueryGroupDtos;
    }

    private Map<Long, BsUserInfoVO> queryBdUserInfoList(List<Long> ucDoctorIdList) {
        List<BsUserInfoVO> bdUserInfoList = workOrderEventParent.getBdUserInfoByDoctorUcIdsV2(ucDoctorIdList);
        if (CollectionUtils.isEmpty(bdUserInfoList)) {
            return null;
        }
        return bdUserInfoList.stream().collect(Collectors.toMap(BsUserInfoVO::getUcDoctorId, Function.identity(), (v1, v2) -> v1));
    }

    private Map<Long, DoctorVO> queryDoctorList(List<Long> ucDoctorIdList) {
        List<List<Long>> partition = Lists.partition(ucDoctorIdList, batchBuildDaOrderCount);
        List<DoctorVO> result = new ArrayList<>();
        for (List<Long> ids : partition) {
            result.addAll(doctorFeignPlus.selectByUcUserId(ids));
        }
        if (CollectionUtils.isEmpty(result)) {
            return null;
        }
        return result.stream().collect(Collectors.toMap(DoctorVO::getUcUserId, Function.identity(), (v1, v2) -> v1));
    }

    private Map<Long,PatientVO> queryPaientList(List<CureReserveWorkOrderDTO> filterNoCreateCureList) {
        if (CollectionUtils.isEmpty(filterNoCreateCureList)) {
            return new HashMap<>();
        }
        List<Long> ucPatientIdList = filterNoCreateCureList.stream().map(CureReserveWorkOrderDTO::getUcPatientId).collect(Collectors.toList());
        List<List<Long>> partition = Lists.partition(ucPatientIdList, batchBuildDaOrderCount);
        List<PatientVO> result = new ArrayList<>();
        for (List<Long> ids : partition) {
            result.addAll(patientFeignPlus.selectByUcUserIdsPost(ids));
        }
        if (CollectionUtils.isEmpty(result)) {
            return new HashMap<>();
        }
        return result.stream().collect(Collectors.toMap(PatientVO::getUcUserId, Function.identity(), (v1, v2) -> v1));
    }

    private List<CureReserveWorkOrderDTO> filterBlackDoctor(List<CureReserveWorkOrderDTO> filterList) {
        if (CollectionUtils.isEmpty(filterList)) {
            return null;
        }
        //获取黑名单
        List<Long> blackList = doctorListService.getBlackList();
        log.info("生成健管工单-获取黑名单：{}", JSON.toJSONString(blackList));
        if (CollectionUtils.isEmpty(blackList)) {
            return filterList;
        }
        //过滤黑名单doctorId
        return filterList.stream().filter(cure -> !blackList.contains(cure.getDoctorId())).collect(Collectors.toList());
    }

    @Override
    public void startFollowUpRemindDealBeforeNoEffect(String startTime,String endTime) {
        log.info("健管处理前定时任务进入-startFollowUpRemindDealBeforeNoEffect-进入");
        // 加锁
        String redisKey = RedisKeyGenerator.WORK_ORDER_REMIND_INVALID_TASK_DEAL_BEFORE;
        // 不存在时赋值 value 并设置过期时间  如果成功，则继续  如果不成功，说明有正在执行的操作  这里需要考虑到等待的时候
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "FINISH", 600, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.info("当前还有复诊提醒失效工单任务没处理完, 请稍后再试");
            return ;
        }
        try {
            workOrderService.followUpRemindDealBeforeNoEffect(startTime,endTime);
        } finally {
            if (Boolean.TRUE.equals(redisTemplate.hasKey(redisKey))) {
                redisTemplate.delete(redisKey);
            }
        }
        log.info("startFollowUpRemindDealBeforeNoEffect-完成");
    }

    private void buildCompleteOrInvilidOrder(List<Long> patientNoEffectIdList, List<AdSubTaskRecord> adSubTaskRecords, List<AdSubTaskRecord> noEffectRecord, List<Long> noEffectOrderList, List<Long> completeOrderList) {
        //设置工单下失效的子待办状态
        setSubTaskStatus(patientNoEffectIdList, adSubTaskRecords, noEffectRecord);
        Map<Long, List<AdSubTaskRecord>> orderIdSubTaskMap = adSubTaskRecords.stream().collect(Collectors.groupingBy(AdSubTaskRecord::getWorkOrderId));
        for (Long id : orderIdSubTaskMap.keySet()) {
            List<AdSubTaskRecord> adSubTaskRecordsList = orderIdSubTaskMap.get(id);
            long noEffectCount = adSubTaskRecordsList.stream().filter(x -> WorkOrderConstant.ZERO_LONG != x.getParentTaskId() && SubTaskStatusEnum.NO_EFFECT_STR.getCode().equals(x.getTaskStatus())).count();
            if (noEffectCount == adSubTaskRecordsList.size() - WorkOrderConstant.ONE_INTEGER) {
                //失效-所有患者子待办是否失效，失效触发医生待办失效，所有子待办失效触发工单失效
                AdSubTaskRecord adSubTaskRecord = adSubTaskRecordsList.stream().filter(x -> WorkOrderConstant.ZERO_LONG == x.getParentTaskId()).findFirst().get();
                if (!SubTaskStatusEnum.FINISHED_STR.getCode().equals(adSubTaskRecord.getTaskStatus()) && !SubTaskStatusEnum.NO_EFFECT_STR.getCode().equals(adSubTaskRecord.getTaskStatus())) {
                    adSubTaskRecord.setTaskStatus(SubTaskStatusEnum.NO_EFFECT_STR.getCode());
                    adSubTaskRecord.setFinishFlag(SubTaskFinishFlagEnum.AUTO.getCode());
                    adSubTaskRecord.setChangedAt(LocalDateTime.now());
                    noEffectRecord.add(adSubTaskRecord);
                    noEffectOrderList.add(id);
                } else {
                    completeOrderList.add(id);
                }
                continue;
            }
            //处理自动完成
            dealAutoComplete(noEffectRecord, completeOrderList, id, adSubTaskRecordsList);
        }
    }

    private void setSubTaskStatus(List<Long> patientNoEffectIdList, List<AdSubTaskRecord> adSubTaskRecords, List<AdSubTaskRecord> noEffectRecord) {
        for (AdSubTaskRecord adSubTaskRecord : adSubTaskRecords) {
            if (patientNoEffectIdList.contains(adSubTaskRecord.getId())) {
                adSubTaskRecord.setTaskStatus(SubTaskStatusEnum.NO_EFFECT_STR.getCode());
                adSubTaskRecord.setFinishFlag(SubTaskFinishFlagEnum.AUTO.getCode());
                noEffectRecord.add(adSubTaskRecord);
            }
        }
    }

    private void dealAutoComplete(List<AdSubTaskRecord> noEffectRecord, List<Long> completeOrderList, Long id, List<AdSubTaskRecord> adSubTaskRecordsList) {
        long completeCount = adSubTaskRecordsList.stream().filter(x -> WorkOrderConstant.ZERO_LONG != x.getParentTaskId() && !(SubTaskFinishFlagEnum.MANUAL.getCode().equals(x.getFinishFlag()) && WorkOrderConstant.FOUR_INTEGER.equals(x.getOperatorRole())) && (SubTaskStatusEnum.NO_EFFECT_STR.getCode().equals(x.getTaskStatus()) || SubTaskStatusEnum.FINISHED_STR.getCode().equals(x.getTaskStatus()))).count();
        if (completeCount == adSubTaskRecordsList.size() - WorkOrderConstant.ONE_INTEGER) {
            //自动完成-所有患者子待办是否完成(除健管完成)，完成触发医生待办完成，所有子待办终态触发工单完成
            AdSubTaskRecord adSubTaskRecord = adSubTaskRecordsList.stream().filter(x -> WorkOrderConstant.ZERO_LONG == x.getParentTaskId()).findFirst().get();
            if (!SubTaskStatusEnum.FINISHED_STR.getCode().equals(adSubTaskRecord.getTaskStatus()) && !SubTaskStatusEnum.NO_EFFECT_STR.getCode().equals(adSubTaskRecord.getTaskStatus())) {
                adSubTaskRecord.setTaskStatus(SubTaskStatusEnum.FINISHED_STR.getCode());
                adSubTaskRecord.setFinishFlag(SubTaskFinishFlagEnum.AUTO.getCode());
                adSubTaskRecord.setChangedAt(LocalDateTime.now());
                noEffectRecord.add(adSubTaskRecord);
            }
            completeOrderList.add(id);
        }
    }

    private void sendWorkOrder(List<Long> noEffectOrderList, List<Long> completeOrderList) {
        Date date = new Date();
        log.info("健管处理前定时任务-工单事件处理-失效工单noEffectOrderList:{}，已完成工单completeOrderList:{}", JSON.toJSONString(noEffectOrderList), JSON.toJSONString(completeOrderList));
        if (CollectionUtils.isNotEmpty(noEffectOrderList)) {
            //失效
            List<ReminderInvalidEventBatchReq> reminderInvalidEventBatchReqs = new ArrayList<>();
            for (Long id : noEffectOrderList) {
                reminderInvalidEventBatchReqs.add(getWorkOrderProcessInvalidEventReq(FollowRemindOrderlogEnum.ORDER_NOEFFECT_DEAL_BEFORE.getType(),date,FollowRemindOrderlogEnum.ORDER_NOEFFECT_DEAL_BEFORE.getStatus(),SubTaskBusinessTypeEnum.DA_CURE_RESERVE_ORDER.getCode(),id,WorkOrderConstant.SIX_INTEGER));
            }
            if (CollectionUtils.isNotEmpty(reminderInvalidEventBatchReqs)) {
                batchSendWorkOrderInvalidEvent(reminderInvalidEventBatchReqs);
            }
        }
        if (CollectionUtils.isNotEmpty(completeOrderList)) {
            //完成
            List<ReminderAutoCompleteEventReq> reminderAutoCompleteEventReqs = new ArrayList<>();
            for (Long id : completeOrderList) {
                reminderAutoCompleteEventReqs.add(getWorkOrderProcessCompleteEventReq(FollowRemindOrderlogEnum.ORDER_NOEFFECT_DEAL_BEFORE.getType(),date,FollowRemindOrderlogEnum.ORDER_COMPLETE_DEAL_BEFORE.getStatus(),SubTaskBusinessTypeEnum.DA_CURE_RESERVE_ORDER.getCode(),id));
            }
            if (CollectionUtils.isNotEmpty(reminderAutoCompleteEventReqs)) {
                batchSendWorkOrderCompleteEvent(reminderAutoCompleteEventReqs);
            }
        }
    }

    private void batchSendWorkOrderInvalidEvent(List<ReminderInvalidEventBatchReq> reminderInvalidEventBatchReqs) {
        long length = reminderInvalidEventBatchReqs.size();
        if(length > batchQuery){
            int fromIndex = WorkOrderConstant.ZERO_INTEGER;
            int toIndex = batchQuery;
            while(length > WorkOrderConstant.ZERO_INTEGER) {
                if(toIndex > reminderInvalidEventBatchReqs.size()) {
                    toIndex = reminderInvalidEventBatchReqs.size();
                }
                List<ReminderInvalidEventBatchReq> subList =
                        reminderInvalidEventBatchReqs.subList(fromIndex, toIndex);
                sendWorkOrderInvalidEvent(subList);
                length = length - batchQuery;
                fromIndex = fromIndex + batchQuery;
                toIndex = toIndex + batchQuery;
            }
        }else{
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

    private void batchSendWorkOrderCompleteEvent(List<ReminderAutoCompleteEventReq> reminderAutoCompleteEventReqs) {
        long length = reminderAutoCompleteEventReqs.size();
        if(length > batchQuery){
            int fromIndex = WorkOrderConstant.ZERO_INTEGER;
            int toIndex = batchQuery;
            while(length > WorkOrderConstant.ZERO_INTEGER) {
                if(toIndex > reminderAutoCompleteEventReqs.size()) {
                    toIndex = reminderAutoCompleteEventReqs.size();
                }
                List<ReminderAutoCompleteEventReq> subList =
                        reminderAutoCompleteEventReqs.subList(fromIndex, toIndex);
                sendWorkOrderCompleteEvent(subList);
                length = length - batchQuery;
                fromIndex = fromIndex + batchQuery;
                toIndex = toIndex + batchQuery;
            }
        }else{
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

    private void sendSubTaskRecord(List<AdSubTaskRecord> noEffectRecord) {
        if (CollectionUtils.isNotEmpty(noEffectRecord)) {
            log.info("子工单状态修改ID集合：{}",JSON.toJSONString(noEffectRecord.stream().map(AdSubTaskRecord::getId).collect(Collectors.toSet())));
            //留痕
            List<AdSubTaskRecordLog> adSubTaskRecordLogs = new ArrayList<>();
            LocalDateTime localDateTime = LocalDateTime.now();
            for (AdSubTaskRecord adSubTaskRecord : noEffectRecord) {
                AdSubTaskRecordLog adSubTaskRecordLog = new AdSubTaskRecordLog();
                adSubTaskRecordLog.setTaskRecordId(adSubTaskRecord.getId());
                adSubTaskRecordLog.setBeforeConditionStatus(adSubTaskRecord.getConditionStatus());
                adSubTaskRecordLog.setAfterConditionStatus(adSubTaskRecord.getConditionStatus());
                adSubTaskRecordLog.setCreatedBy(WorkOrderConstant.ZERO_LONG);
                adSubTaskRecordLog.setCreatedAt(localDateTime);
                adSubTaskRecordLog.setChangedAt(localDateTime);
                adSubTaskRecordLog.setChangedBy(WorkOrderConstant.ZERO_LONG);
                adSubTaskRecordLog.setDelFlag(Boolean.FALSE);
                if (SubTaskStatusEnum.FINISHED_STR.getCode().equals(adSubTaskRecord.getTaskStatus())) {
                    adSubTaskRecordLog.setOperatorContent(String.format(OperatorContentConstant.AUTO_COMPLETE, cn.hutool.core.date.DateUtil.formatDateTime(new Date()), WorkOrderConstant.SYSTEM));
                } else {
                    adSubTaskRecordLog.setOperatorContent(String.format(OperatorContentConstant.DEAL_BEFORE_NO_EFFECT, cn.hutool.core.date.DateUtil.formatDateTime(new Date()), WorkOrderConstant.SYSTEM));
                }
                adSubTaskRecordLog.setOperatorId(WorkOrderConstant.ZERO_LONG);
                adSubTaskRecordLog.setOperatorRole(WorkOrderConstant.ZERO_INTEGER);
                adSubTaskRecordLogs.add(adSubTaskRecordLog);
            }
            log.info("健管处理前定时任务-修改子工单信息,子工单留痕noEffectRecord:{}，adSubTaskRecordLogs-size：{}", JSON.toJSONString(noEffectRecord.stream().map(AdSubTaskRecord::getId).collect(Collectors.toSet())),adSubTaskRecordLogs.size());
            adSubTaskRecordService.updateBatchById(noEffectRecord);
            adSubTaskRecordLogService.saveBatch(adSubTaskRecordLogs);
            //构建子工单日志
            List<WorkOrderProcessCreateEventReq> workOrderProcessCreateEventReqs = new ArrayList<>();
            Map<Long,String> doctorMap = new HashedMap();
            Map<Long,String> patientMap = new HashedMap();
            getDoctorPatientInfo(noEffectRecord, patientMap,doctorMap);
            Date date = new Date();
            for (AdSubTaskRecord adSubTaskRecord : noEffectRecord) {
                WorkOrderProcessCreateEventReq workOrderProcessCreateEventReq = getWorkOrderSubProcessCreateEventReq(doctorMap, patientMap, FollowRemindSubOrderlogEnum.SUB_DOCTOR_NOEFFECT_DEAL_BEFORE.getType(), date, adSubTaskRecord);
                workOrderProcessCreateEventReqs.add(workOrderProcessCreateEventReq);
            }
            //批量发送日志事件
            batchSendWorkProcessCreateEvent(workOrderProcessCreateEventReqs);
        }
    }

    private void batchSendWorkProcessCreateEvent(List<WorkOrderProcessCreateEventReq> workOrderProcessCreateEventReqs) {
        long length = workOrderProcessCreateEventReqs.size();
        if(length > batchQuery){
            int fromIndex = WorkOrderConstant.ZERO_INTEGER;
            int toIndex = batchQuery;
            while(length > WorkOrderConstant.ZERO_INTEGER) {
                if(toIndex > workOrderProcessCreateEventReqs.size()) {
                    toIndex = workOrderProcessCreateEventReqs.size();
                }
                List<WorkOrderProcessCreateEventReq> subList =
                        workOrderProcessCreateEventReqs.subList(fromIndex, toIndex);
                sendWorkProcessCreateEvent(subList);
                length = length - batchQuery;
                fromIndex = fromIndex + batchQuery;
                toIndex = toIndex + batchQuery;
            }
        }else{
            sendWorkProcessCreateEvent(workOrderProcessCreateEventReqs);
        }
    }

    private void sendWorkProcessCreateEvent(List<WorkOrderProcessCreateEventReq> workOrderProcessCreateEventReqs) {
        WorkOrderProcessCreateEventObjectReq workOrderProcessCreateEventObjectReq = new WorkOrderProcessCreateEventObjectReq();
        workOrderProcessCreateEventObjectReq.setWorkOrderProcessCreateEventReqs(workOrderProcessCreateEventReqs);
        workOrderProcessCreateEventObjectReq.setEventName(WorkOrderEventType.WORK_ORDER_PROCESS_CREATE_BATCH_EVENT.getName());
        workOrderProcessCreateEventObjectReq.setRequestId(IdWorker.getId());
        log.info("子工单日志事件:{}", JSON.toJSONString(workOrderProcessCreateEventObjectReq));
        workOrderCenterFeignClient.sendEventHandle((JSONObject) JSONObject.toJSON(workOrderProcessCreateEventObjectReq));
    }

    @Override
    public WorkOrderProcessCreateEventReq getWorkOrderSubProcessCreateEventReq(Map<Long, String> doctorMap, Map<Long, String> patientMap, Integer type, Date date, AdSubTaskRecord adSubTaskRecord) {
        WorkOrderProcessCreateEventReq workOrderProcessCreateEventReq = new WorkOrderProcessCreateEventReq();
        String content;
        String processorName;
        Integer operateAction;
        if (WorkOrderConstant.ZERO_LONG == adSubTaskRecord.getParentTaskId()) {
            String format = FollowRemindSubOrderlogEnum.getFormat(type, WorkOrderConstant.ZERO_INTEGER, adSubTaskRecord.getTaskStatus(),adSubTaskRecord.getBusinessType());
            String desc = FollowRemindSubOrderlogEnum.getDesc(type, WorkOrderConstant.ZERO_INTEGER, adSubTaskRecord.getTaskStatus(),adSubTaskRecord.getBusinessType());
            content = String.format(format, doctorMap.get(Long.valueOf(adSubTaskRecord.getBusinessId())),AccountTypeEnum.DOCTOR.getDescription(),desc);
            operateAction = FollowRemindSubOrderlogEnum.getOperateAction(type, WorkOrderConstant.ZERO_INTEGER, adSubTaskRecord.getTaskStatus(),adSubTaskRecord.getBusinessType());
            processorName = FollowRemindSubOrderlogEnum.getProcessorName(type, WorkOrderConstant.ZERO_INTEGER, adSubTaskRecord.getTaskStatus(),adSubTaskRecord.getBusinessType());
        } else {
            String format = FollowRemindSubOrderlogEnum.getFormat(type, WorkOrderConstant.ONE_INTEGER, adSubTaskRecord.getTaskStatus(),adSubTaskRecord.getBusinessType());
            String desc = FollowRemindSubOrderlogEnum.getDesc(type, WorkOrderConstant.ONE_INTEGER, adSubTaskRecord.getTaskStatus(),adSubTaskRecord.getBusinessType());
            content = String.format(format, patientMap.get(Long.valueOf(adSubTaskRecord.getRemarks())),AccountTypeEnum.PATIENT.getDescription(),desc);
            operateAction = FollowRemindSubOrderlogEnum.getOperateAction(type, WorkOrderConstant.ONE_INTEGER, adSubTaskRecord.getTaskStatus(),adSubTaskRecord.getBusinessType());
            processorName = FollowRemindSubOrderlogEnum.getProcessorName(type, WorkOrderConstant.ONE_INTEGER, adSubTaskRecord.getTaskStatus(),adSubTaskRecord.getBusinessType());
        }
        workOrderProcessCreateEventReq.setWorkOrderId(adSubTaskRecord.getWorkOrderId());
        workOrderProcessCreateEventReq.setEventName(WorkOrderEventType.WORK_ORDER_PROCESS_CREATE_BATCH_EVENT.getName());
        WorkOrderContent workOrderContent = new WorkOrderContent();
        workOrderContent.setDetail(content);
        workOrderContent.setOperateTime(date);
        workOrderContent.setOperateAccount(WorkOrderConstant.SYSTEM);
        workOrderContent.setOperateAction(operateAction);
        workOrderContent.setProcessorName(processorName);
        workOrderProcessCreateEventReq.setContent(workOrderContent);
        workOrderProcessCreateEventReq.setProcessTitle(content);
        return workOrderProcessCreateEventReq;
    }

    @Override
    public ReminderAutoCompleteEventReq getWorkOrderProcessCompleteEventReq(Integer type, Date date, Integer status, String businessType, Long workOrderId) {
        ReminderAutoCompleteEventReq reminderAutoCompleteEventReq = new ReminderAutoCompleteEventReq();
        String format = FollowRemindOrderlogEnum.getFormat(type, status,businessType);
        String desc = FollowRemindOrderlogEnum.getDesc(type, status,businessType);
        String content = String.format(format,desc);
        Integer operateAction = FollowRemindOrderlogEnum.getOperateAction(type,status,businessType);
        String processorName = FollowRemindOrderlogEnum.getProcessorName(type, status,businessType);
        String eventName = FollowRemindOrderlogEnum.getEventName(type, status,businessType);
        reminderAutoCompleteEventReq.setWorkOrderId(workOrderId);
        reminderAutoCompleteEventReq.setEventName(eventName);
        WorkOrderContent workOrderContent = new WorkOrderContent();
        workOrderContent.setDetail(content);
        workOrderContent.setOperateTime(date);
        workOrderContent.setOperateAccount(WorkOrderConstant.SYSTEM);
        workOrderContent.setOperateAction(operateAction);
        workOrderContent.setProcessorName(processorName);
        reminderAutoCompleteEventReq.setContent(workOrderContent);
        reminderAutoCompleteEventReq.setProcessTitle(content);
        return reminderAutoCompleteEventReq;
    }

    @Override
    public ReminderInvalidEventBatchReq getWorkOrderProcessInvalidEventReq(Integer type, Date date, Integer status, String businessType, Long workOrderId, Integer stateTag) {
        ReminderInvalidEventBatchReq reminderInvalidEventBatchReq = new ReminderInvalidEventBatchReq();
        String format = FollowRemindOrderlogEnum.getFormat(type, status,businessType);
        String desc = FollowRemindOrderlogEnum.getDesc(type, status,businessType);
        String content = String.format(format,desc);
        Integer operateAction = FollowRemindOrderlogEnum.getOperateAction(type,status,businessType);
        String processorName = FollowRemindOrderlogEnum.getProcessorName(type, status,businessType);
        String eventName = FollowRemindOrderlogEnum.getEventName(type, status,businessType);
        reminderInvalidEventBatchReq.setWorkOrderId(workOrderId);
        reminderInvalidEventBatchReq.setEventName(eventName);
        WorkOrderContent workOrderContent = new WorkOrderContent();
        workOrderContent.setDetail(content);
        workOrderContent.setOperateTime(date);
        workOrderContent.setOperateAccount(WorkOrderConstant.SYSTEM);
        workOrderContent.setOperateAction(operateAction);
        workOrderContent.setProcessorName(processorName);
        reminderInvalidEventBatchReq.setContent(workOrderContent);
        reminderInvalidEventBatchReq.setStateTag(stateTag);
        reminderInvalidEventBatchReq.setProcessTitle(content);
        return reminderInvalidEventBatchReq;
    }

    private List<Long> getWorkOrderAndPatientList(List<AdSubTaskRecord> asSubTaskList, Result<List<Long>> result, List<Long> patientNoEffectIdList) {
        //子患者失效的工单
        List<Long> noEffectOrderIdList = new ArrayList<>();
        //待就诊记录ID集合
        List<Long> reserveIdList = result.getData();
        //组装子患者及留痕信息
        //患者子待办与工单关系 key-子待办ID  value-工单ID
        Map<Long,Long> patientOrderMap = new HashedMap();
        //患者子待办与工单关系 key-bussinessId  value-子待办ID
        Map<Long,Long> bussinessIdPatientMap = new HashedMap();
        //医生子待办与工单关系  key-工单  value- 医生子待办ID
        asSubTaskList.forEach(x -> {
            if (WorkOrderConstant.ZERO_LONG != x.getParentTaskId()) {
                //患者
                patientOrderMap.put(x.getId(),x.getWorkOrderId());
                if (x.getBusinessId().contains(StrUtil.COMMA)) {
                    List<String> bussinessList = Arrays.asList(x.getBusinessId().split(StrUtil.COMMA));
                    bussinessList.forEach(y -> {
                        bussinessIdPatientMap.put(Long.valueOf(y),x.getId());
                    });
                } else {
                    bussinessIdPatientMap.put(Long.valueOf(x.getBusinessId()),x.getId());
                }
            }
        });
        reserveIdList.forEach(x -> {
            patientNoEffectIdList.add(bussinessIdPatientMap.get(x));
            noEffectOrderIdList.add(patientOrderMap.get(bussinessIdPatientMap.get(x)));
        });
        return noEffectOrderIdList;
    }

    private List<WorkOrderInfoRespDto> getWorkOrderInfoRespDtos() {
        WorkOrderInfoQueryReq workOrderInfoQueryReq = new WorkOrderInfoQueryReq();
        workOrderInfoQueryReq.setStateList(Arrays.asList(WorkOrderStateTypeEnum.INIT.getCode(),WorkOrderStateTypeEnum.TO_BE_ALLOCATE.getCode(),WorkOrderStateTypeEnum.PENDING.getCode()));
        workOrderInfoQueryReq.setType(WorkOrderType.DA_FOLLOW.getCode());
        workOrderInfoQueryReq.setBusinessType(WorkOrderBusinessTypeEnum.FOLLOWUP_REMINDER.getCode());
        return workOrderCenterFeignPlus.queryWorkOrder(workOrderInfoQueryReq);
    }

    private Result<List<Long>> getCureInfo(String todayStart, String tomorrowDate, List<AdSubTaskRecord> asSubTaskList) {
        List<String> bussinessIdList = asSubTaskList.stream().filter(x -> x.getParentTaskId() != WorkOrderConstant.ZERO_LONG).map(AdSubTaskRecord::getBusinessId).collect(Collectors.toList());
        Set<Long> bussinessIdLongList = new HashSet<>();
        bussinessIdList.stream().forEach(x -> {
            Set<String> bussinessIdSet = x.contains(StrUtil.COMMA) ? new HashSet(Arrays.asList(x.split(StrUtil.COMMA))) : new HashSet(Arrays.asList(x));
            bussinessIdLongList.addAll(bussinessIdSet.stream().map(y -> Long.valueOf(y)).collect(Collectors.toSet()));
        });
        //获取预约单信息-根据子患者ID集合+待就诊+就诊日期为当天
        return cureFeignClient.getCureReserveInfo(new ArrayList<>(bussinessIdLongList),ReserveStateEnum.TO_CONSULT.getValue(),todayStart,tomorrowDate);
    }

    @Override
    public void getDoctorPatientInfo(List<AdSubTaskRecord> adSubTaskRecords, Map<Long, String> patientMap,Map<Long, String> doctorMap) {
        Set<Long> doctorIdSet = adSubTaskRecords.stream().filter(x -> WorkOrderConstant.ZERO_LONG == x.getParentTaskId()).map(y -> Long.valueOf(y.getBusinessId())).collect(Collectors.toSet());
        Set<Long> patientIdSet = adSubTaskRecords.stream().filter(x -> WorkOrderConstant.ZERO_LONG != x.getParentTaskId()).map(y -> Long.valueOf(y.getRemarks())).collect(Collectors.toSet());
        List<DoctorVO> doctorInfos = getDoctorInfo(doctorIdSet);
        List<PatientVO> patientVOS = getpatientInfo(patientIdSet);
        if (CollectionUtils.isNotEmpty(doctorInfos)) {
            doctorMap.putAll(doctorInfos.stream().collect(Collectors.toMap(DoctorVO::getUcUserId,DoctorVO::getName)));
        }
        if (CollectionUtils.isNotEmpty(patientVOS)) {
            for (PatientVO patientVO : patientVOS) {
                patientMap.put(patientVO.getUcUserId(),StringUtils.isBlank(patientVO.getName()) ? patientVO.getNickName() : patientVO.getName());
            }
        }
    }

    private List<PatientVO> getpatientInfo(Set<Long> patientIdSet) {
        Result<List<PatientVO>> listResult = patientFacade.selectByUcUserIds(new ArrayList<>(patientIdSet));
        if (Objects.nonNull(listResult) && CollectionUtils.isNotEmpty(listResult.getData())) {
            return listResult.getData();
        } else {
            return new ArrayList<>();
        }
    }

    private List<DoctorVO> getDoctorInfo(Set<Long> doctorIdSet) {
        Result<List<DoctorVO>> listResult = doctorFacade.selectByUcUserIds(new ArrayList<>(doctorIdSet));
        if (Objects.nonNull(listResult) && CollectionUtils.isNotEmpty(listResult.getData())) {
            return listResult.getData();
        } else {
            return new ArrayList<>();
        }
    }

    private List<AdSubTaskRecord> getAdSubTaskRecords(List<Long> idList,List<Integer> status) {
        QueryWrapper<AdSubTaskRecord> queryWrapper = new QueryWrapper();
        if (CollectionUtil.isNotEmpty(idList)) {
            queryWrapper.in("work_order_id", idList);
        }
        if (CollectionUtil.isNotEmpty(status)) {
            queryWrapper.in("task_status",status);
        }
        queryWrapper.eq("del_flag",Boolean.FALSE);
        return adSubTaskRecordService.list(queryWrapper);
    }

    /**
     *
     * @param workOrderId 工单Id
     * @param adSubTaskId 子待办ID
     * @param operationBehavior 操作行为
     * @param ucUserId 医生 or 患者 用户中心ID （点击哪个按钮）
     * @return
     */
    @Override
    public QualityTraceDetectionVO queryQualityTraceDetection(Long workOrderId, Long adSubTaskId, Integer operationBehavior, Long ucUserId) {
        log.info("查询复诊提醒工单子待办痕迹/触达情况（实时）, workOrderId:{}, adSubTaskId:{}, operationBehavior:{}, ucUserId:{}", workOrderId, adSubTaskId, operationBehavior, ucUserId);
        Ensure.that(workOrderId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(adSubTaskId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(operationBehavior).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        WorkOrderInspectionEnum inspectionEnum = WorkOrderInspectionEnum.getByValue(operationBehavior);
        Long loginUserId = UserUtil.getUserId();
        Integer loginUserRole = UserUtil.getRole();
        QualityTraceDetectionVO vo = new QualityTraceDetectionVO();
        // 需要将该子待办的群组放进去，需要医患关系
        AdSubTaskRecord adSubTaskRecord = adSubTaskRecordService.getById(adSubTaskId);
        WorkOrderGroupVO workOrderGroupVO = getWorkOrderGroupVO(ucUserId, adSubTaskRecord);
        WorkOrderInfoRespDto workOrderInfoRespDto = workOrderCenterFeignPlus.queryWorkOrderById(workOrderId);
        // 开任务来跑另一个结算（效率问题）
        CompletableFuture<ConditionResult> conditionResultCompletableFuture = null;
        if (Objects.equals(inspectionEnum, WorkOrderInspectionEnum.BD_TO_PATIENT_CONFIRM_REVISITED) || Objects.equals(inspectionEnum, WorkOrderInspectionEnum.DA_TO_PATIENT_CONFIRM_REVISITED)) {
            // 如果是已复诊的，那就用痕迹策略去查
            conditionResultCompletableFuture = CompletableFuture.supplyAsync(() -> getConditionResult(workOrderId, adSubTaskId, operationBehavior, ucUserId, workOrderGroupVO, workOrderInfoRespDto, loginUserId, loginUserRole));
        }
        CalculateTriggerMsg calculateTriggerMsg = buildCalculateTriggerMsg(workOrderId, adSubTaskId, loginUserId, ucUserId, inspectionEnum, loginUserRole, workOrderGroupVO, workOrderInfoRespDto);
        List<ConditionResult> trigger = financeFeignPlus.trigger(calculateTriggerMsg);
        if (CollectionUtil.isEmpty(trigger)) {
            vo.setIfCanFinish(Boolean.FALSE);
            vo.setHasTrace(Boolean.FALSE);
            vo.setHasNeedMedicalRecords((Objects.equals(inspectionEnum, WorkOrderInspectionEnum.BD_TO_PATIENT_CONFIRM_REVISITED)
                    && Objects.equals(inspectionEnum, WorkOrderInspectionEnum.DA_TO_PATIENT_CONFIRM_REVISITED) ? Boolean.TRUE : Boolean.FALSE));
            return vo;
        }
        List<QualityInspectionRequireVO> qualityInspectionRequireList = new ArrayList<>();
        // 由于只有一个，所以直接取就好了
        ConditionResult conditionResult = trigger.get(0);
        // 设置质检结果
        vo.setHasTrace(null != conditionResultCompletableFuture ? conditionResultCompletableFuture.join().getLogicalResult() : conditionResult.getLogicalResult());
        vo.setIfCanFinish(Boolean.FALSE); // 总结果
        vo.setHasNeedMedicalRecords(Boolean.FALSE); // 诊疗记录
        // 对应的医生or患者信息
        SimpleUcUserVO simpleUcUserVO = userRemotePlus.getUcUserInfoById(ucUserId);
        vo.setSimpleUcUserVO(simpleUcUserVO);
        // 凭证照片
        WorkOrderQualityProof qualityProof = workOrderQualityProofService.getQualityProof(workOrderId, adSubTaskId, operationBehavior);
        Boolean isQualityProofFlag = Objects.isNull(qualityProof) ? Boolean.FALSE : Boolean.TRUE;
        if (isQualityProofFlag) {
            // 有凭证，所以保存
            vo.setQualityProofList(qualityProof.getProofUrls());
            vo.setQualityProofRemark(qualityProof.getRemark());
        }
        List<BusinessCalculateDetailResponse> businessCalculateDetailResponseList = conditionResult.getDetailList();
        Map<String, BusinessCalculateConfigResponse> map = financeFeignPlus.queryMapToParentCalculateConfig(businessCalculateDetailResponseList);
        // 创建变量用于判断补充诊疗记录结果
        Boolean isMedicalRecordFlag = Boolean.FALSE;
        // 创建一个Map，用于存储BD/医生/患者任意触达的总数
        Map<String, Integer> anyTraceOrReachMap = new HashMap<>();
        for (BusinessCalculateDetailResponse businessCalculateDetail : businessCalculateDetailResponseList) {
            // 解析Json
            ConditionResult result = JSON.parseObject(businessCalculateDetail.getCalculateDetail(), ConditionResult.class);
            // 判断是否需要补充诊疗记录
            if (Objects.equals(businessCalculateDetail.getCalculateCondition(), ReConsultationInspectionStrategyEnum.NEED_MEDICINE_RECORD.getStrategySqlName())) {
                isMedicalRecordFlag = result.getLogicalResult(); // 补充诊疗记录结果（结算策略结果）
                // 通过这个判断是否需要补充诊疗记录了
                vo.setHasNeedMedicalRecords(Boolean.TRUE);
                continue;
            }
            // 查询配置表
            BusinessCalculateConfigResponse parentCalculateConfigResponse = map.get(businessCalculateDetail.getCalculateCondition() + "|" + businessCalculateDetail.getCalculateType());
            // 判断他的parentId是否等于0，等于0说明是顶级父类，那就用自己的去查，如果不是，那就是子级父类，那就需要用子级父类去查
            List<WorkOrderQualityFinishRuleVO> workOrderQualityFinishRuleVOList = Collections.emptyList();
            // 有父的情况，但是会有诊疗记录的情况发生(或者说是对额外要求的要单独判断，他们还是用自己的，查询还是正常的走)，因此在做判断
            if (Objects.nonNull(parentCalculateConfigResponse)) {
                String calculateConditionCode = parentCalculateConfigResponse.getCalculateConditionCode();
                if (ObjectUtil.equals(parentCalculateConfigResponse.getParentCalculateId(), 0L)) {
                    // 没有父的，那就自己去查
                    workOrderQualityFinishRuleVOList = financeFeignPlus.getWorkOrderQualityFinishRuleList(result.getCalculateTypeCode(), businessCalculateDetail.getCalculateCondition());
                } else {
                    workOrderQualityFinishRuleVOList = financeFeignPlus.getWorkOrderQualityFinishRuleList(calculateConditionCode, parentCalculateConfigResponse.getCalculateCondition());
                }
            }
            if (CollectionUtil.isNotEmpty(workOrderQualityFinishRuleVOList)) {
                workOrderQualityFinishRuleVOList.forEach(workOrderQualityFinishRuleVO -> {
                    if (Objects.nonNull(workOrderQualityFinishRuleVO)) {
                        // 这个还需要匹配一下，BD匹配BD的，健管匹配健管的（workOrderQualityFinishRuleVO.getFinishRuleDetail() 和 businessCalculateDetail.getCalculateCondition()）
                        if (isRecordMatching(workOrderQualityFinishRuleVO.getFinishRuleDetail(), businessCalculateDetail.getCalculateCondition())) {
                            // 质检规则，通过 code 和 condition 查找对应的质检策略(诊疗记录策略不用管)
                            QualityInspectionRequireVO requireVO = buildQualityInspectionRequireVO(workOrderQualityFinishRuleVO, result);
                            anyTraceOrReachMap.put(getAnyTraceOrReachKey(requireVO), requireVO.getCalculateFinishCount() + anyTraceOrReachMap.getOrDefault(getAnyTraceOrReachKey(requireVO), 0));
                            qualityInspectionRequireList.add(requireVO);
                        }
                    }
                });
            }
        }
        log.info("实际对应的质检痕迹Map取值, anyTraceOrReachMap:{}", anyTraceOrReachMap);
        vo.setQualityInspectionRequireList(filterDistinctRequireList(qualityInspectionRequireList, anyTraceOrReachMap));
        // 需要做一个总的逻辑判断（首先肯定是根据质检来判断是否已经完成整个业务，如果不是，才进行下一步的判断）
        if (Objects.equals(vo.getHasTrace(), Boolean.TRUE)) {
            // 说明质检通过，但是需要再判断一下是否有补充诊疗记录，如果有，才算通过
            judgeHasNeedMedicalRecord(isMedicalRecordFlag, vo);
        } else {
            // 质检不通过，添加
            if (isQualityProofFlag) {
                judgeHasNeedMedicalRecord(isMedicalRecordFlag, vo);
            }
        }
        return vo;
    }

    private ConditionResult getConditionResult(Long workOrderId, Long adSubTaskId, Integer operationBehavior, Long ucUserId, WorkOrderGroupVO workOrderGroupVO, WorkOrderInfoRespDto workOrderInfoRespDto, Long loginUserId, Integer loginUserRole) {
        WorkOrderInspectionEnum inspectionEnum = WorkOrderInspectionEnum.getByValue(-operationBehavior);
        CalculateTriggerMsg calculateTriggerMsg = buildCalculateTriggerMsg(workOrderId, adSubTaskId, loginUserId, ucUserId, inspectionEnum, loginUserRole, workOrderGroupVO, workOrderInfoRespDto);
        List<ConditionResult> trigger = financeFeignPlus.trigger(calculateTriggerMsg);
        return trigger.get(0);
    }

    private static void judgeHasNeedMedicalRecord(Boolean isMedicalRecordFlag, QualityTraceDetectionVO vo) {
        if (vo.getHasNeedMedicalRecords()) {
            // 需要补充诊疗记录
            if (isMedicalRecordFlag) {
                vo.setIfCanFinish(Boolean.TRUE);
            }
        } else {
            vo.setIfCanFinish(Boolean.TRUE);
        }
    }

    private WorkOrderGroupVO getWorkOrderGroupVO(Long ucUserId, AdSubTaskRecord adSubTaskRecord) {
        WorkOrderGroupVO workOrderGroupVO = new WorkOrderGroupVO();
        if (Objects.nonNull(adSubTaskRecord) && Objects.equals(adSubTaskRecord.getParentTaskId(), 0L)) {
            // 医生子待办，只需要医生私聊
            String doctorDaGroupId = imRemotePlus.getDoctorDaGroupId(ucUserId);
            workOrderGroupVO.setAssistantDoctorGroupId(doctorDaGroupId);
        } else {
            // 患者子待办，三方群+私聊群(由于一个子待办下的预约单是相同的，所以医患关系是一样的)
            List<Long> reserveIds = Arrays.stream(adSubTaskRecord.getBusinessId().split(",")).map(String::trim).map(Long::valueOf).collect(Collectors.toList());
            CureReserveInfoResponse cureReserveInfoResponse = cureFeignPlus.baseDetail(reserveIds.get(0));
            List<BatchQueryGroupDTO> list = new ArrayList<>();
            if (Objects.nonNull(cureReserveInfoResponse)) {
                list.add(new BatchQueryGroupDTO(cureReserveInfoResponse.getUcDoctorId(), cureReserveInfoResponse.getUcPatientId(), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue()));
                list.add(new BatchQueryGroupDTO(cureReserveInfoResponse.getUcDoctorId(), cureReserveInfoResponse.getUcPatientId(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue()));
                List<WorkOrderGroupInfoDTO> workOrderGroupInfoDTOS = imFeignPro.batchQueryWorkOrderGroupInfos(list);
                if (CollectionUtil.isNotEmpty(workOrderGroupInfoDTOS)) {
                    workOrderGroupInfoDTOS.forEach(workOrderGroupInfoDTO -> {
                        if (Objects.nonNull(workOrderGroupInfoDTO.getGroupId())) {
                            workOrderGroupVO.setDoctorPatientGroupId(workOrderGroupInfoDTO.getGroupId());
                        }
                        if (Objects.nonNull(workOrderGroupInfoDTO.getAssistantPatientGroupId())) {
                            workOrderGroupVO.setAssistantPatientGroupId(workOrderGroupInfoDTO.getAssistantPatientGroupId());
                        }
                        if (Objects.nonNull(workOrderGroupInfoDTO.getDoctorDaGroupId())) {
                            workOrderGroupVO.setAssistantDoctorGroupId(workOrderGroupInfoDTO.getDoctorDaGroupId());
                        }
                    });
                }
            }
        }
        return workOrderGroupVO;
    }

    /**
     * 组装质检策略的结算参数
     */
    public static CalculateTriggerMsg buildCalculateTriggerMsg(Long workOrderId, Long adSubTaskId, Long loginUcUserId, Long ucUserId, WorkOrderInspectionEnum workOrderInspectionEnum, Integer userRole, WorkOrderGroupVO workOrderGroupVO, WorkOrderInfoRespDto workOrderInfoRespDto) {
        // 进行策略的查询，整合一下参数
        CalculateTriggerMsg calculateTriggerMsg = new CalculateTriggerMsg();
        calculateTriggerMsg.setBusinessId(String.valueOf(workOrderId));
        calculateTriggerMsg.setIsNeedToSave(Boolean.FALSE); // 注意（存风险有点大，数据量太大，速度方面）
        calculateTriggerMsg.setCorrelationId(loginUcUserId + "@" + ucUserId);
        calculateTriggerMsg.setCalculateCode(workOrderInspectionEnum.getCode());
        calculateTriggerMsg.setCalculateType(CalculateTypeEnum.RE_CONSULTATION_INSPECTION.getValue());
        calculateTriggerMsg.setCalculateTypeCode(workOrderInspectionEnum.getCode());
        calculateTriggerMsg.setExtendInfo(JSON.toJSONString(WorkOrderQualityInspectionExtendInfo.builder()
                .adSubTaskId(adSubTaskId)
                .workOrderInspectionEnum(workOrderInspectionEnum)
                .userRole(userRole)
                .workOrderGroupVO(workOrderGroupVO)
                .workOrderInfoVO(BeanUtil.copyProperties(workOrderInfoRespDto, WorkOrderInfoVO.class))
                .build()));
        calculateTriggerMsg.setSerialNumber(CustomerIdGeneratorUtil.getId().toString());
        return calculateTriggerMsg;
    }

    /**
     * 主要是为质检限制结果创建唯一键（为了BD/医生/患者任意痕迹/触达使用），正常也可以使用
     * @param requireVO
     * @return
     */
    public static String getAnyTraceOrReachKey(QualityInspectionRequireVO requireVO) {
        return requireVO.getCalculateConfigId() + "-" +
                requireVO.getCalculateRuleType() + "-" +
                requireVO.getCalculateRuleDetail() + "-" +
                requireVO.getCalculateRuleCount();
    }

    /**
     * 匹配是否对应的触达/痕迹走到了对应的任意触达/痕迹
     * 医生 -> Doctor
     * BD -> Bd
     * 患者 -> Patient
     */
    public static boolean isRecordMatching(String finishRuleDetail, String calculateCondition) {
        if (finishRuleDetail == null || calculateCondition == null) {
            return false;
        }

        // 提取关键字
        String finishRuleKeyword = extractKeyword(finishRuleDetail);

        // 检查英文关键字是否匹配(如果没有关键字，返回空，那永远是true，匹配上了IM/虚拟电话/短信的逻辑，因此仍然可以埋点进去，这里只是为了确保BD的规则给)
        return calculateCondition.contains(finishRuleKeyword);
    }

    public static String extractKeyword(String input) {
        // 遍历映射，查找输入字符串中的关键字
        for (Map.Entry<String, String> entry : QUALITY_INSPECTION.entrySet()) {
            if (input.contains(entry.getKey())) {
                return entry.getValue();  // 返回匹配到的英文关键字
            }
        }
        return "";  // 如果没有匹配到任何关键字，返回空字符串
    }

    /**
     * 组装限制条件以及完成情况
     * @param workOrderQualityFinishRuleVO
     * @param result
     * @return
     */
    public static QualityInspectionRequireVO buildQualityInspectionRequireVO(WorkOrderQualityFinishRuleVO workOrderQualityFinishRuleVO, ConditionResult result) {
        QualityInspectionRequireVO requireVO = new QualityInspectionRequireVO();
        requireVO.setCalculateConfigId(workOrderQualityFinishRuleVO.getId());
        requireVO.setCalculateRuleType(ReConsultationInspectionStrategyEnum.getQualityRuleByStrategy(workOrderQualityFinishRuleVO.getFinishRuleName()).getCode());
        requireVO.setCalculateRuleDetail(String.format(workOrderQualityFinishRuleVO.getFinishRuleDetail(), workOrderQualityFinishRuleVO.getFinishRuleLimit()));
        requireVO.setCalculateRuleCount(workOrderQualityFinishRuleVO.getFinishRuleLimit());
        requireVO.setCalculateFinishCount(result.getNumericalResult().intValue());
        requireVO.setHasInspectionFinish(result.getLogicalResult());
        return requireVO;
    }

    /**
     * 过滤重复的质检限制规则
     */
    public static List<QualityInspectionRequireVO> filterDistinctRequireList(List<QualityInspectionRequireVO> qualityInspectionRequireList, Map<String, Integer> anyTraceOrReachMap) {
        return qualityInspectionRequireList.stream()
                // 先排序，hasInspectionFinish 为 true 优先，其次根据 calculateFinishCount 降序排序
                .sorted(Comparator
                        .comparing(QualityInspectionRequireVO::getHasInspectionFinish, Comparator.reverseOrder()) // true 优先
                        .thenComparing(QualityInspectionRequireVO::getCalculateConfigId) // 按 calculateConfigId 升序排序（确保顺序）
                        .thenComparing(QualityInspectionRequireVO::getCalculateFinishCount, Comparator.reverseOrder())) // 然后按数量从大到小排序
                .collect(Collectors.toMap(
                        WorkOrderServiceImpl::getAnyTraceOrReachKey,
                        Function.identity(),
                        (existing, replacement) -> existing) // 如果有重复项，保留第一个（已经排序过，优先级高的会先被保留）
                )
                .values()
                .stream()
                .sorted(Comparator
                        .comparing(QualityInspectionRequireVO::getHasInspectionFinish, Comparator.reverseOrder()) // true 优先
                        .thenComparing(QualityInspectionRequireVO::getCalculateConfigId)) // 再次按 calculateConfigId 排序
                .map(qualityInspectionRequire -> {
                    qualityInspectionRequire.setCalculateFinishCount(anyTraceOrReachMap.get(getAnyTraceOrReachKey(qualityInspectionRequire)));
                    return qualityInspectionRequire;
                })
                .collect(Collectors.toList());
    }

    private void getDoctorConsultationTimeUpdateInfo(DoctorInfoVO doctorInfo) {
        if (ObjectUtil.isNull(doctorInfo)) {
            return;
        }
        HealthLogPageQueryVO queryVO = new HealthLogPageQueryVO();
        queryVO.setPageSize(1);
        queryVO.setBusinessId(StrUtil.toString(doctorInfo.getUcUserId()));
        queryVO.setObjectId(StrUtil.toString(doctorInfo.getUcUserId()));
        queryVO.setOrder(HealthLogQueryVO.Sort.DESC);
        queryVO.setSource(HealthLogConstant.DOCTOR_CONSULTATION_TIME_CHANGE);
        PageResult<HealthLogVO> healthLogVOPageResult = logFeignPlus.queryLogListByObjectIdAndPage(queryVO);
        List<HealthLogVO> healthLogVOS = healthLogVOPageResult.getList();
        if (CollUtil.isEmpty(healthLogVOS)) {
            return;
        }
        HealthLogVO healthLogVO = healthLogVOS.stream().findFirst().get();
        Integer uploaderType = healthLogVO.getUploaderType();
        String createdById = healthLogVO.getCreatedById();
        doctorInfo.setConsultationTimeLastUpdateAt(healthLogVO.getCreatedAt());
        if (Objects.equals(uploaderType, AccountTypeEnum.DOCTOR.getValue())) {
            doctorInfo.setConsultationTimeLastUpdateBy(String.format(DoctorAssistantConstant.DOCTOR_ROLE_NAME_PLACEHOLDER, doctorInfo.getUsername()));
        } else if (Objects.equals(uploaderType, AccountTypeEnum.DOCTOR_ASSISTANT.getValue())) {
            DaDoctorAssistantVO vo = daDoctorAssistantFacade.selectByUcUserId(Long.valueOf(createdById)).getData();
            doctorInfo.setConsultationTimeLastUpdateBy(ObjectUtil.isNotNull(vo) ? String.format(DoctorAssistantConstant.DA_ROLE_NAME_PLACEHOLDER, vo.getRealName()) : StrUtil.EMPTY);
        } else if (Objects.equals(uploaderType, AccountTypeEnum.ASSISTANT.getValue())) {
            BsUserInfoVO bsUserInfoVO = userFeignPlus.selectBdByUcUserId(Long.valueOf(createdById));
            doctorInfo.setConsultationTimeLastUpdateBy(ObjectUtil.isNotNull(bsUserInfoVO) ? String.format(DoctorAssistantConstant.BD_ROLE_NAME_PLACEHOLDER, bsUserInfoVO.getUserName()) : StrUtil.EMPTY);
        } else if (Objects.equals(uploaderType, AccountTypeEnum.DOCTOR_HELPER.getValue())) {
            DoctorHelperInfoVO doctorHelperInfoVO = userFeignPlus.queryDhByUcUserId(Long.valueOf(createdById));
            doctorInfo.setConsultationTimeLastUpdateBy(ObjectUtil.isNotNull(doctorHelperInfoVO) ? String.format(DoctorAssistantConstant.DH_ROLE_NAME_PLACEHOLDER, doctorHelperInfoVO.getRealName()) : StrUtil.EMPTY);
        }
    }

    /**
     * 查询工单埋点记录获取到对应的区间处理记录（工单ID、复诊提醒工单类型）
     * 通过该区间和子待办ID去查找子待办埋点记录（处理时间和结束时间【转交/回滚/完成】）
     * 然后通过子待办的信息填充记录
     * 后面处理痕迹触达的逻辑一样
     * @param workOrderId
     * @param adSubTaskId
     * @return
     */
    @Override
    public List<WorkOrderProcessTraceVo> querySolidifyQualityTraceDetection(Long workOrderId, Long adSubTaskId, Integer userRole) {
        log.info("查询复诊提醒工单子待办处理痕迹, workOrderId:{}, adSubTaskId:{}", workOrderId, adSubTaskId);
        // 工单ID和子待办ID都不能为null
        Ensure.that(workOrderId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(adSubTaskId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        AdSubTaskRecord adSubTaskRecord = adSubTaskRecordService.getById(adSubTaskId);
        // 子待办不存在，那就不需要查询了
        if (Objects.isNull(adSubTaskRecord)) {
            log.error("查询子待办不存在，子待办ID有误error~~~");
            return Collections.emptyList();
        }
        Integer DoOrPaRole = null;
        Long ucDoOrPaId = null;
        Long ucDoctorId = null;
        Long ucBdId = null;
        if (Objects.equals(0L, adSubTaskRecord.getParentTaskId())) {
            DoOrPaRole = AccountTypeEnum.DOCTOR.getValue();
            ucDoOrPaId = Long.valueOf(adSubTaskRecord.getBusinessId());
            ucDoctorId = Long.valueOf(adSubTaskRecord.getBusinessId());
        } else {
            DoOrPaRole = AccountTypeEnum.PATIENT.getValue();
            String reserveId = Arrays.stream(adSubTaskRecord.getBusinessId().split(",")).collect(Collectors.toList()).get(0);
            CureReserveInfoResponse cureReserveInfoResponse = cureFeignPlus.baseDetail(Long.valueOf(reserveId));
            if (Objects.nonNull(cureReserveInfoResponse)) {
                ucDoOrPaId = cureReserveInfoResponse.getUcPatientId();
                ucDoctorId = cureReserveInfoResponse.getUcDoctorId();
            }
        }
        ucBdId = userFeignPlus.getBdUcUserIdByDoctorId(ucDoctorId);
        // 查找工单埋点记录
        BusinessEventRecordListRequest workOrderRequest = new BusinessEventRecordListRequest();
        workOrderRequest.setBusinessId(String.valueOf(workOrderId));
        workOrderRequest.setBusinessType(String.valueOf(WorkOrderBusinessType.FOLLOWUP_REMINDER.getCode()));
        workOrderRequest.setEventCategory(EventCategoryEnum.WORK_ORDER.getCategory());
        workOrderRequest.setDescFlag(Boolean.FALSE);
        workOrderRequest.setEventUserType(userRole);
        List<BusinessEventRecordResponse> workOrderEventRecords = eventTraceFeignPlus.getBusinessEventRecordList(workOrderRequest);
        log.info("查询工单埋点记录成功, workOrderEventRecords:{}", workOrderEventRecords);
        // 子待办埋点参数组装
        BusinessEventRecordListRequest subWorkRequest = new BusinessEventRecordListRequest();
        subWorkRequest.setBusinessId(String.valueOf(adSubTaskId));
        subWorkRequest.setCorrelationId(String.valueOf(workOrderId));
        subWorkRequest.setBusinessType(String.valueOf(WorkOrderBusinessType.FOLLOWUP_REMINDER.getCode()));
        subWorkRequest.setEventCategory(EventCategoryEnum.SUB_WORK_ORDER.getCategory());
        subWorkRequest.setDescFlag(Boolean.FALSE);
        subWorkRequest.setEventUserType(userRole);
        // 开始时间和结束时间
        Set<String> startBuriedPointEvent = getStartBuriedPointEvent();
        Set<String> endBuriedPointEvent = getEndBuriedPointEvent();
        // 查询对象
        ArrayList<WorkOrderProcessTraceVo> workOrderProcessTraceVos = new ArrayList<>();
        int workOrderEventRecordSize = workOrderEventRecords.size();
        int sortResults = 1;
        for (BusinessEventRecordResponse workOrderEventRecord : workOrderEventRecords) {
            // 老的父工单存的是秒级别的eventTime，目前子待办和处理痕迹的eventTime是毫秒级别的，因此做一个简单的加一减一处理
            if (startBuriedPointEvent.contains(workOrderEventRecord.getEventType())) {
                subWorkRequest.setEventStartTime(workOrderEventRecord.getEventTime().minusSeconds(workOrderIntervalErrorTime)); // -
            }
            if (endBuriedPointEvent.contains(workOrderEventRecord.getEventType()) && Objects.nonNull(subWorkRequest.getEventStartTime())) {
                subWorkRequest.setEventEndTime(workOrderEventRecord.getEventTime().plusSeconds(workOrderIntervalErrorTime)); // +
            }
            // 有一种特殊情况需要处理（最后一条记录是处理中的时候，父工单还在处理，但是子待办完成了，那也是有记录的【作判断】）
            if (Objects.equals(workOrderEventRecords.get(workOrderEventRecordSize - 1), workOrderEventRecord) &&
                    Objects.equals(workOrderEventRecord.getEventType(), BuriedPointEventType.WORK_ORDER_HANDLE.getCode())) {
                subWorkRequest.setEventStartTime(workOrderEventRecord.getEventTime().minusSeconds(1));
                subWorkRequest.setEventEndTime(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS));
            }
            if (Objects.nonNull(subWorkRequest.getEventStartTime()) && Objects.nonNull(subWorkRequest.getEventEndTime())) {
                // 说明已经达成了一个区间（查询子待办埋点，进行埋点整合）
                List<BusinessEventRecordResponse> businessEventRecordList = eventTraceFeignPlus.getBusinessEventRecordList(subWorkRequest);
                if (CollectionUtil.isEmpty(businessEventRecordList)) {
                    log.info("未查询到子待办埋点，结束查询处理痕迹逻辑~~~");
                    subWorkRequest.setEventStartTime(null);
                    subWorkRequest.setEventEndTime(null);
                    continue;
                }
                for (BusinessEventRecordResponse eventRecord : businessEventRecordList) {
                    // 处理所有的子待办记录，将其组装成对应的参数
                    SubWorkOrderTraceEventContent subWorkOrderTraceEventContent = JSON.parseObject(eventRecord.getEventContent(), SubWorkOrderTraceEventContent.class);
                    if (Objects.isNull(subWorkOrderTraceEventContent)) {
                        log.info("当前子待办为空，无法进行处理痕迹的逻辑, eventRecord:{}", eventRecord);
                        continue;
                    }
                    List<AdSubTaskRecordLogResponse> adSubTaskRecordLogList = subWorkOrderTraceEventContent.getAdSubTaskRecordLogList();
                    if (CollectionUtil.isEmpty(adSubTaskRecordLogList)) {
                        log.info("子待办日志为空，没有处理信息（不进行组装）, subWorkOrderTraceEventContent:{}", subWorkOrderTraceEventContent);
                        continue;
                    }
                    for (AdSubTaskRecordLogResponse adSubTaskRecordLogResponse : adSubTaskRecordLogList) {
                        SimpleUcUserVO simpleUcUserVO = new SimpleUcUserVO();
                        if (ObjectUtil.notEqual(adSubTaskRecordLogResponse.getOperatorId(), WorkOrderConstant.ZERO_LONG)) {
                            simpleUcUserVO = userRemotePlus.getUcUserInfoById(adSubTaskRecordLogResponse.getOperatorId());
                        }
                        WorkOrderProcessTraceVo workOrderProcessTraceVo = new WorkOrderProcessTraceVo();
                        workOrderProcessTraceVo.setDealTimeBegin(subWorkRequest.getEventStartTime());
                        workOrderProcessTraceVo.setSortResults(sortResults++);
                        workOrderProcessTraceVo.setProcessId(eventRecord.getId());
                        workOrderProcessTraceVo.setDealTimeEnd(eventRecord.getEventTime());
                        workOrderProcessTraceVo.setDealUserName(simpleUcUserVO.getRealName());
                        workOrderProcessTraceVo.setDealUserErpSn(simpleUcUserVO.getErpId());
                        workOrderProcessTraceVos.add(workOrderProcessTraceVo);
                    }
                }
                // 重新置空找后面的区间
                subWorkRequest.setEventStartTime(null);
                subWorkRequest.setEventEndTime(null);
            }
        }
        if (CollectionUtil.isEmpty(workOrderProcessTraceVos)) {
            log.info("子待办埋点参数为空，不进行查询处理痕迹埋点数据, workOrderEventRecords:{}", workOrderEventRecords);
            return Collections.emptyList();
        }
        log.info("子待办埋点参数组装完毕, workOrderProcessTraceVos:{}", workOrderProcessTraceVos);
        // 查询所有的痕迹埋点数据
        BusinessEventRecordListRequest eventRecordListReq = new BusinessEventRecordListRequest();
        // 查询逻辑的变更
        eventRecordListReq.setBusinessId(String.valueOf(adSubTaskId));
        eventRecordListReq.setCorrelationId(String.valueOf(workOrderId));
        eventRecordListReq.setEventCategory(EventCategoryEnum.MESSAGE.getCategory());
        eventRecordListReq.setEventUserType(userRole);
        // IM消息埋点
        List<BusinessEventRecordResponse> imBusinessEventRecordList = eventTraceFeignPlus.getBusinessEventRecordList(eventRecordListReq);
        // 虚拟电话埋点
        eventRecordListReq.setEventCategory(EventCategoryEnum.PHONE.getCategory());
        List<BusinessEventRecordResponse> phoneBusinessEventRecordList = eventTraceFeignPlus.getBusinessEventRecordList(eventRecordListReq);
        // 短信埋点
        eventRecordListReq.setEventCategory(EventCategoryEnum.SMS_MESSAGE.getCategory());
        List<BusinessEventRecordResponse> smsBusinessEventRecordList = eventTraceFeignPlus.getBusinessEventRecordList(eventRecordListReq);
        ArrayList<WorkOrderProcessTraceVo> vos = new ArrayList<>();
        for (WorkOrderProcessTraceVo vo : workOrderProcessTraceVos) {
            LocalDateTime startDealTime = vo.getDealTimeBegin();
            LocalDateTime endDealTime = vo.getDealTimeEnd();
            // 判断是否有痕迹
            // IM短信记录（看是否已读）
            Map<String, List<BusinessEventRecordResponse>> imEvents = imBusinessEventRecordList.stream()
                    .filter(i -> i.getEventTime().isAfter(startDealTime) && i.getEventTime().isBefore(endDealTime))
                    .filter(distinctByKey(record -> record.getEventType() + "|" + record.getRemarks())) // 根据 eventType + remark 去重
                    .collect(Collectors.groupingBy(BusinessEventRecordResponse::getEventType));
            log.info("IM短信痕迹是否触达：imEvents:{}", imEvents);
            for (String s : imEvents.keySet()) {
                List<BusinessEventRecordResponse> businessEventRecordResponses = imEvents.get(s);
                ArrayList<ImEventContent.MsgUserInfo> readers = new ArrayList<>();
                // 取处理期间所有已读人的信息
                for (BusinessEventRecordResponse response : businessEventRecordResponses) {
                    ImEventContent imEventContent2 = JSONObject.parseObject(response.getEventContent(), ImEventContent.class);
                    readers.addAll(imEventContent2.getReaders());
                }
                BusinessEventRecordResponse eventRecordResponse = businessEventRecordResponses.get(0);
                ImEventContent imEventContent = JSONObject.parseObject(eventRecordResponse.getEventContent(), ImEventContent.class);
                imEventContent.setReaders(readers);
                eventRecordResponse.setEventContent(JSONObject.toJSONString(imEventContent));
                WorkOrderProcessTraceVo workOrderProcessTraceVo = this.getProcessTraceDetailVo(eventRecordResponse, vo);
                if (Objects.nonNull(workOrderProcessTraceVo)) {
                    vos.add(workOrderProcessTraceVo);
                }
            }
            // 通话取最长的通话时间做判断
            Map<String, List<BusinessEventRecordResponse>> phoneEvents = phoneBusinessEventRecordList.stream()
                    .filter(i -> i.getEventTime().isAfter(startDealTime) && i.getEventTime().isBefore(endDealTime))
                    .filter(distinctByKey(record -> record.getEventType() + "|" + record.getRemarks())) // 根据 eventType + remark 去重
                    .collect(Collectors.groupingBy(BusinessEventRecordResponse::getEventType));
            log.info("虚拟电话痕迹是否触达：phoneEvents:{}", phoneEvents);
            for (String s : phoneEvents.keySet()) {
                //添加通话记录相关ids（需要过滤一下不是该子待办医患关系的记录）
                List<String> filterPhoneIds = new ArrayList<>();
                List<BusinessEventRecordResponse> businessEventRecordResponses = phoneEvents.get(s);
                for (BusinessEventRecordResponse businessEventRecord : businessEventRecordResponses) {
                    PhoneEventContent phoneEventContent = JSONObject.parseObject(businessEventRecord.getEventContent(), PhoneEventContent.class);
                    if (Objects.nonNull(ucBdId) && Objects.nonNull(phoneEventContent)
                            && BD_PHONE_TYPE.contains(businessEventRecord.getEventType()) && Objects.equals(ucBdId, phoneEventContent.getCalleeUcUserId())) {
                        filterPhoneIds.add(businessEventRecord.getRemarks());
                        continue;
                    }
                    if (Objects.nonNull(ucDoOrPaId) && Objects.nonNull(DoOrPaRole) &&
                            Objects.equals(phoneEventContent.getCalleeType(), DoOrPaRole)
                            && Objects.equals(phoneEventContent.getCalleeUcUserId(), ucDoOrPaId)) {
                        // 说明是当前子待办的，存入
                        filterPhoneIds.add(businessEventRecord.getRemarks());
                    }
                }
                List<String> phoneIds = businessEventRecordResponses.stream()
                        .map((BusinessEventRecordResponse::getRemarks)).distinct()
                        .filter(filterPhoneIds::contains).collect(Collectors.toList());
                //过滤出触达的任意一条记录 如果都没有则视为未触达默认选择第一条数据
                // 这里得注意有可能有多条，如果只拿一条会有问题，那一条不是正确的，得筛选一下，拿到正确的那一条
                Optional<BusinessEventRecordResponse> optional = businessEventRecordResponses.stream()
                        .filter(item -> {
                            PhoneEventContent phoneEventContent = JSONObject.parseObject(item.getEventContent(), PhoneEventContent.class);
                            return filterPhoneIds.contains(item.getRemarks()) && phoneEventContent.getDuration() >= phoneReachTime;
                        })
                        .findFirst();
                if (!optional.isPresent()) {
                    // 如果没有找到满足 SUCCESS 的记录，再筛选基本条件
                    optional = businessEventRecordResponses.stream()
                            .filter(item -> filterPhoneIds.contains(item.getRemarks()))
                            .findFirst();
                }
                BusinessEventRecordResponse businessEventRecordResponse = optional.orElse(null);
                if (Objects.nonNull(businessEventRecordResponse)) {
                    WorkOrderProcessTraceVo workOrderProcessTraceVo = this.getProcessTraceDetailVo(businessEventRecordResponse, vo);
                    if (Objects.nonNull(workOrderProcessTraceVo)) {
                        workOrderProcessTraceVo.setMsgOrTcccRecordIds(phoneIds);
                        vos.add(workOrderProcessTraceVo);
                    }
                }
            }
            //短信触达相关业务
            Map<String, List<BusinessEventRecordResponse>> smsEvents = smsBusinessEventRecordList.stream()
                    .filter(i -> i.getEventTime().isAfter(startDealTime) && i.getEventTime().isBefore(endDealTime))
                    .filter(distinctByKey(record -> record.getEventType() + "|" + record.getRemarks())) // 根据 eventType + remark 去重
                    .collect(Collectors.groupingBy(BusinessEventRecordResponse::getEventType));
            log.info("短信痕迹是否触达：smsEvents:{}", smsEvents);
            for (String s : smsEvents.keySet()) {
                //同一种类型的数据
                List<Long> filterSmsIds = new ArrayList<>();
                List<BusinessEventRecordResponse> businessEventRecordResponses = smsEvents.get(s);
                for (BusinessEventRecordResponse businessEventRecord : businessEventRecordResponses) {
                    SmsRecordContent smsRecordContent = JSON.parseObject(businessEventRecord.getEventContent(), SmsRecordContent.class);
                    if (Objects.nonNull(smsRecordContent) && Objects.nonNull(ucDoOrPaId) && Objects.nonNull(DoOrPaRole) &&
                            Objects.equals(smsRecordContent.getReceivePersonRole(), DoOrPaRole) && Objects.equals(smsRecordContent.getReceivePersonId(), ucDoOrPaId)) {
                        // 说明是当前子待办的，存入
                        filterSmsIds.add(Long.valueOf(businessEventRecord.getRemarks()));
                    }
                }
                List<Long> smsIdList = businessEventRecordResponses.stream()
                        .map((item -> Long.parseLong(item.getRemarks()))).distinct()
                        .filter(filterSmsIds::contains).collect(Collectors.toList());
                //过滤出触达的任意一条记录 如果都没有则视为未触达默认选择第一条数据
                Optional<BusinessEventRecordResponse> optional = businessEventRecordResponses.stream()
                        // 优先筛选满足 SUCCESS 的记录
                        .filter(item -> {
                            SmsInfo smsInfo = JSON.parseObject(item.getEventContent(), SmsInfo.class);
                            return filterSmsIds.contains(Long.valueOf(item.getRemarks()))
                                    && Objects.equals(SmsStatusEnum.SUCCESS.getCode(), smsInfo.getReadStatus());
                        })
                        .findFirst(); // 如果找到满足 SUCCESS 的直接返回
                if (!optional.isPresent()) {
                    // 如果没有找到满足 SUCCESS 的记录，再筛选基本条件
                    optional = businessEventRecordResponses.stream()
                            .filter(item -> filterSmsIds.contains(Long.valueOf(item.getRemarks())))
                            .findFirst();
                }
                BusinessEventRecordResponse businessEventRecordResponse = optional.orElse(null);
                if (Objects.nonNull(businessEventRecordResponse)) {
                    WorkOrderProcessTraceVo workOrderProcessTraceVo = this.getProcessTraceDetailVo(businessEventRecordResponse, vo);
                    if (Objects.nonNull(workOrderProcessTraceVo)) {
                        workOrderProcessTraceVo.setSmsIds(smsIdList);
                        vos.add(workOrderProcessTraceVo);
                    }
                }
            }
            // 无痕迹
            if (CollUtil.isEmpty(imEvents) && CollUtil.isEmpty(phoneEvents) && CollUtil.isEmpty(smsEvents)) {
                WorkOrderProcessTraceVo workOrderProcessTraceVo = new WorkOrderProcessTraceVo();
                BeanUtils.copyProperties(vo, workOrderProcessTraceVo);
                workOrderProcessTraceVo.setTraceType(ReachEnum.NO_TRACE.getCode());
                workOrderProcessTraceVo.setTraceName(ReachEnum.NO_TRACE.getName());
                workOrderProcessTraceVo.setIsReachPatient(null);
                workOrderProcessTraceVo.setIsReachDoctor(null);
                workOrderProcessTraceVo.setIsReachBd(null);
                vos.add(workOrderProcessTraceVo);
            }
        }
        return vos;
    }

    private static <T> Predicate<T> distinctByKey(Function<? super T, ?> keyExtractor) {
        Set<Object> seen = ConcurrentHashMap.newKeySet(); // 使用线程安全的 Set
        return t -> seen.add(keyExtractor.apply(t)); // 如果添加成功，则保留，否则剔除
    }

    private Set<String> getStartBuriedPointEvent() {
        HashSet<String> startBuriedPointEvent = new HashSet<>();
        startBuriedPointEvent.add(BuriedPointEventType.WORK_ORDER_HANDLE.getCode());
        return startBuriedPointEvent;
    }

    private Set<String> getEndBuriedPointEvent() {
        HashSet<String> endBuriedPointEvent = new HashSet<>();
        endBuriedPointEvent.add(BuriedPointEventType.WORK_ORDER_COMPLETE_EVENT.getCode());
        endBuriedPointEvent.add(BuriedPointEventType.WORK_ORDER_AUTO_COMPLETE_EVENT.getCode());
        endBuriedPointEvent.add(BuriedPointEventType.WORK_ORDER_ROLLBACK.getCode());
        endBuriedPointEvent.add(BuriedPointEventType.WORK_ORDER_TRANSFER.getCode());
        endBuriedPointEvent.add(BuriedPointEventType.WORK_ORDER_INVALID_EVENT.getCode());
        endBuriedPointEvent.add(BuriedPointEventType.WORK_ORDER_EXPIRE_EVENT.getCode());
        return endBuriedPointEvent;
    }
    /**
     * 是否存在待确认、待就诊的预约单
     */
    private Integer haveModifyOrToConsultCure(Long ucPatientId, Long ucDoctorId, Long workOrderId, Integer businessType, String guideConsultGroupId) {
        //患者私聊不用查绑定医生，导诊咨询和需求跟踪，去查询绑定医生
        if (Objects.equals(WorkOrderBusinessType.GUIDE_CONSULT.getCode(), businessType)
                || Objects.equals(WorkOrderBusinessType.REQUIREMENT_TRACKING.getCode(), businessType)) {
            MedicalGuideRecordEntity medicalGuideRecordEntity = medicalGuideRecordService.getByGroupId(guideConsultGroupId);
            if (Objects.nonNull(medicalGuideRecordEntity) && Objects.nonNull(medicalGuideRecordEntity.getUcDoctorId()) && medicalGuideRecordEntity.getUcDoctorId() > 0L) {
                Result<DoctorVO> doctorResult = doctorFacade.selectByUcUserId(medicalGuideRecordEntity.getUcDoctorId());
                if (doctorResult != null && doctorResult.getData() != null) {
                    ucDoctorId = doctorResult.getData().getUcUserId();
                }
            }
        }

        if (Objects.nonNull(ucDoctorId) && !Objects.equals(ucDoctorId, YesNoEnum.NO.getValue().longValue())) {
            // 是否存在待确认、待就诊的预约单  存在则true
            CureReserveOrderNewRequest request = new CureReserveOrderNewRequest()
                    .setUcDoctorId(ucDoctorId).setUcPatientId(ucPatientId)
                    .setReserveStateList(Arrays.asList(CureReserveConstant.RESERVE_STATE_TO_CONSULT, CureReserveConstant.RESERVE_STATE_PATIENT))
                    .setPage(CureReserveOrderNewRequest.DEFAULT_PAGE).setPageSize(CureReserveOrderNewRequest.DEFAULT_PAGE);

            PageResult<CureReserveInfoResponse> result = cureFeignPlus.reserveList(request);
            if (result != null && result.getTotalCount() > 0) {
                log.info("【需求跟踪填写结果】-存在预约单状态为待就诊或待确认 返回true :ucPatientId={}, ucDoctorId={}, result={}", ucPatientId, ucDoctorId, result);
                return 0;
            }
        }

        // 查询该工单下是否已经存在需求跟踪数据。不管什么场景一个工单下只有一条需求跟踪结果
        RequireFollowListDTO requireFollowListDTO = new RequireFollowListDTO();
        requireFollowListDTO.setUcPatientId(ucPatientId);
        requireFollowListDTO.setBusinessWorkOrderId(workOrderId);
        List<RequireFollowResponseListVO> responseList = requireFollowWorkService.selectRequireFollowList(requireFollowListDTO);
        if (CollectionUtils.isNotEmpty(responseList)) {
            log.info("【需求跟踪填写结果】-查询该工单下是否已经存在需求跟踪数据：{}", responseList);
            return 0;
        }

        log.info("【需求跟踪填写结果】-弹窗返回false :ucPatientId={}, ucDoctorId={}", ucPatientId, ucDoctorId);
        return 7;
    }

    private Integer haveFinishHospitalFollowup(HealthExtraInfo extraInfo, Long workOrderId) {
        if (Objects.isNull(extraInfo) || Objects.isNull(extraInfo.getFollowupPlanDetailId())) {
            log.info("随访任务工单，随访详情id不存在:{}", workOrderId);
            return 0;
        }
        //followupPlanDetailId查询随访详情
        HospitalFollowupWorkOrderResponse planDetailById = thirdPartyClientPlus.getPlanDetailById(extraInfo.getFollowupPlanDetailId());
        if (Objects.isNull(planDetailById)){
            log.info("随访任务工单，随访详情不存在:{}", extraInfo.getFollowupPlanDetailId());
            return 0;
        }
        //如果不为完成态不让完成
        if (unFinishFollowPlanStatusList.contains(planDetailById.getFollowupStatus())){
            return 8;
        }
        return 0;
    }

    private void buildHospitalMessageForPending(PendingPageVO vo) {
        try {
            if (Objects.isNull(vo)) {
                return;
            }
            List<Long> ucDoctorIds = new ArrayList<>();
            if (Objects.nonNull(vo.getPendingWorkOrder()) && Objects.nonNull(vo.getPendingWorkOrder().getUcDoctorId())) {
                ucDoctorIds.add(vo.getPendingWorkOrder().getUcDoctorId());
            }
            if (CollectionUtils.isNotEmpty(vo.getWaitingForAllotWorkOrderList())) {
                List<Long> ucDoctorIdList = vo.getWaitingForAllotWorkOrderList().stream().map(ListWorkOrderVO::getUcDoctorId).filter(Objects::nonNull).collect(Collectors.toList());
                ucDoctorIds.addAll(ucDoctorIdList);
            }
            if (CollectionUtils.isEmpty(ucDoctorIds)) {
                return;
            }
            // 获取 doctorId → HospitalConfigInfo 映射
            Map<Long, FollowupHospitalConfigResponse> doctorHospitalMap = getDoctorHospitalConfigMap(ucDoctorIds.stream().distinct().collect(Collectors.toList()));

            // 填充 pending 工单
            if (vo.getPendingWorkOrder() != null && Objects.nonNull(vo.getPendingWorkOrder().getUcDoctorId())) {
                FollowupHospitalConfigResponse info = doctorHospitalMap.get(vo.getPendingWorkOrder().getUcDoctorId());
                if (info != null) {
                    vo.getPendingWorkOrder().setHospitalFollowName(StringUtil.isNotBlank(info.getSystemName())?info.getSystemName():hospitalDefaultName);
                    vo.getPendingWorkOrder().setHospitalFollowUrl(StringUtil.isNotBlank(info.getLogo())?info.getLogo():hospitalDefaultUrl);
                }else {
                    vo.getPendingWorkOrder().setHospitalFollowName(hospitalDefaultName);
                    vo.getPendingWorkOrder().setHospitalFollowUrl(hospitalDefaultUrl);
                }
            }

            // 填充 waiting 列表
            if (CollectionUtils.isNotEmpty(vo.getWaitingForAllotWorkOrderList())) {
                for (ListWorkOrderVO item : vo.getWaitingForAllotWorkOrderList()) {
                    if (item == null || item.getUcDoctorId() == null) {
                        continue;
                    }
                    FollowupHospitalConfigResponse info = doctorHospitalMap.get(item.getUcDoctorId());
                    if (info != null) {
                        item.setHospitalFollowName(StringUtil.isNotBlank(info.getSystemName())?info.getSystemName():hospitalDefaultName);
                        item.setHospitalFollowUrl(StringUtil.isNotBlank(info.getLogo())?info.getLogo():hospitalDefaultUrl);
                    }else {
                        item.setHospitalFollowName(hospitalDefaultName);
                        item.setHospitalFollowUrl(hospitalDefaultUrl);
                    }
                }
            }

        } catch (Exception e) {
            log.error("buildHospitalMessageForPending构建互联网信息失败");
        }
    }

    private void buildHospitalMessageForProcessing(List<ProcessingWorkOrderVO> processingWorkOrderVOList) {
        try {
            if (CollectionUtils.isEmpty(processingWorkOrderVOList)) {
                return;
            }
            List<Long> ucDoctorIds = processingWorkOrderVOList.stream()
                    .map(ProcessingWorkOrderVO::getDoctorInfo)
                    .filter(Objects::nonNull)
                    .map(GroupMemberInfoVO::getUcUserId)
                    .filter(Objects::nonNull)
                    .distinct()
                    .collect(Collectors.toList());

            if (CollectionUtils.isEmpty(ucDoctorIds)) {
                return;
            }
            // 获取 doctorId → HospitalConfigInfo 映射
            Map<Long, FollowupHospitalConfigResponse> doctorHospitalMap = getDoctorHospitalConfigMap(ucDoctorIds);

            // 遍历填充 hospitalName 和 hospitalUrl
            for (ProcessingWorkOrderVO workOrderVO : processingWorkOrderVOList) {
                if (workOrderVO == null || workOrderVO.getDoctorInfo() == null) {
                    continue;
                }
                Long ucDoctorId = workOrderVO.getDoctorInfo().getUcUserId();
                if (ucDoctorId == null) {
                    continue;
                }
                FollowupHospitalConfigResponse config = doctorHospitalMap.get(ucDoctorId);
                if (config != null) {
                    workOrderVO.setHospitalFollowName(StringUtils.isNotBlank(config.getSystemName())?config.getSystemName():hospitalDefaultName);
                    workOrderVO.setHospitalFollowUrl(StringUtils.isNotBlank(config.getLogo())?config.getLogo():hospitalDefaultUrl);
                }else {
                    workOrderVO.setHospitalFollowName(hospitalDefaultName);
                    workOrderVO.setHospitalFollowUrl(hospitalDefaultUrl);
                }
            }

        } catch (Exception e) {
            log.error("buildHospitalMessageForProcessing构建互联网信息失败");
        }
    }

    @Override
    public Map<Long, FollowupHospitalConfigResponse> getDoctorHospitalConfigMap(List<Long> doctorIds) {
        try{
            if (CollectionUtils.isEmpty(doctorIds)) {
                return new HashMap<>();
            }

            // 获取医生基本信息
            List<DoctorVO> doctorVOS = doctorFeignPlus.selectByUcUserId(doctorIds.stream().distinct().collect(Collectors.toList()));
            if (CollectionUtils.isEmpty(doctorVOS)) {
                return new HashMap<>();
            }

            // doctorId -> DoctorVO 映射
            Map<Long, DoctorVO> doctorMap = doctorVOS.stream()
                    .filter(d -> d.getUcUserId() != null)
                    .collect(Collectors.toMap(DoctorVO::getUcUserId, d -> d));

            // 获取 hospitalId 列表
            List<String> hospitalIdList = doctorVOS.stream()
                    .map(DoctorVO::getHospitalId)
                    .filter(Objects::nonNull)
                    .map(String::valueOf)
                    .distinct()
                    .collect(Collectors.toList());

            // 获取 hospitalId → orgId 映射
            FollowupOrgConfigRequest orgMappingRequest = new FollowupOrgConfigRequest();
            orgMappingRequest.setConfigType("followupConfig");
            orgMappingRequest.setConfigCode("orgMappedHospitalId");
            orgMappingRequest.setConfigValues(hospitalIdList);
            List<FollowupOrgConfigResponse> orgConfigs = thirdPartyClientPlus.getOrgConfig(orgMappingRequest);
            Map<String, Long> hospitalIdToOrgIdMap = orgConfigs.stream()
                    .filter(cfg -> cfg.getConfigValue() != null && cfg.getOrgId() != null)
                    .collect(Collectors.toMap(FollowupOrgConfigResponse::getConfigValue, FollowupOrgConfigResponse::getOrgId, (a, b) -> a));

            if (hospitalIdToOrgIdMap.isEmpty()) {
                return new HashMap<>();
            }

            // 获取 orgId → configCode 配置值
            List<Long> orgIdList = new ArrayList<>(new HashSet<>(hospitalIdToOrgIdMap.values()));
            FollowupOrgConfigRequest configRequest = new FollowupOrgConfigRequest();
            configRequest.setConfigType("followupConfig");
            configRequest.setOrgIds(orgIdList);
            configRequest.setConfigCodes(Arrays.asList("logo", "systemName"));
            List<FollowupOrgConfigResponse> configList = thirdPartyClientPlus.getOrgConfig(configRequest);

            Map<Long, Map<String, String>> orgConfigMap = new HashMap<>();
            for (FollowupOrgConfigResponse config : configList) {
                Long orgId = config.getOrgId();
                if (orgId == null || config.getConfigCode() == null) {
                    continue;
                }
                orgConfigMap
                        .computeIfAbsent(orgId, k -> new HashMap<>())
                        .put(config.getConfigCode(), config.getConfigValue());
            }

            // 构造 ucUserId -> HospitalConfigInfo 映射
            Map<Long, FollowupHospitalConfigResponse> result = new HashMap<>();
            for (Map.Entry<Long, DoctorVO> entry : doctorMap.entrySet()) {
                Long ucUserId = entry.getKey();
                DoctorVO doctor = entry.getValue();

                if (doctor.getHospitalId() == null) {
                    continue;
                }

                Long orgId = hospitalIdToOrgIdMap.get(String.valueOf(doctor.getHospitalId()));
                if (orgId == null) {
                    continue;
                }

                Map<String, String> config = orgConfigMap.get(orgId);
                if (config == null) {
                    continue;
                }

                String logo = config.get("logo");
                String systemName = config.get("systemName");

                result.put(ucUserId, new FollowupHospitalConfigResponse(systemName, logo));
            }

            return result;
        }catch (Exception e){
            log.error("获取构建互联网医院信息失败");
            return new HashMap<>();
        }
    }

    @Override
    public void createAiFollowupTaskScene(AiFollowupTaskSendPartitionMqMsg message) {
        List<AiFollowupTaskSceneResponse> msgList = message.getSendMessageMqMsgList();
        if (CollectionUtils.isEmpty(msgList)){
            return;
        }
        for(AiFollowupTaskSceneResponse dto:msgList){
            try {
                PreWaitBuyAiAgentServiceMqMsg preWaitBuyAiAgentServiceMqMsg = new PreWaitBuyAiAgentServiceMqMsg();
                preWaitBuyAiAgentServiceMqMsg.setUcPatientId(dto.getUcPatientId());
                preWaitBuyAiAgentServiceMqMsg.setUcDoctorId(dto.getUcDoctorId());
                preWaitBuyAiAgentServiceMqMsg.setSceneCode(AiSceneCodeWorkOrderTypeEnum.FOLLOWUP_TRACK_ISSUANCE.getName());
                preWaitBuyAiAgentServiceMqMsg.setCureReserveId(dto.getCureReserveId());

                recomFeignPlus.saveAiAgentAndMsgSendCommonService(preWaitBuyAiAgentServiceMqMsg);
            } catch (Exception e) {
                log.error("Ai复诊跟踪-创建失败：{}", JSONObject.toJSONString(e));
                systemAlarmProducer.sendSystemAlarm("Ai复诊跟踪-定时任务执行失败" + dto, "", e.toString(), 1);
            }
        }
    }
    @Override
    public List<WorkOrderInfoBO> getWorkOrderInfoBO(List<CureReserveWorkOrderDTO> cureReserveWorkOrderListPlus,List<Long> doctorIdList,Map<Long, List<CureReserveWorkOrderDTO>> ucDoctorIdMap,String chatSummaryId, Integer isComplaint){

        //获取患者
        Map<Long, PatientVO> patientMap = queryPaientList(cureReserveWorkOrderListPlus);
        //获取医生
        List<Long> ucDoctorIdList = cureReserveWorkOrderListPlus.stream().map(CureReserveWorkOrderDTO::getUcDoctorId).collect(Collectors.toList());
        Map<Long, DoctorVO> doctorMap = queryDoctorList(ucDoctorIdList);
        //获取bdUserInfo
        Map<Long, BsUserInfoVO> bdUserInfoMap = queryBdUserInfoList(ucDoctorIdList);
        //获取三方群聊信息
        Map<String, WorkOrderGroupInfoDTO> groupMap = queryGroupList(cureReserveWorkOrderListPlus,ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
        //获取私聊群
        Map<String, WorkOrderGroupInfoDTO> privateGroupMap = queryGroupList(cureReserveWorkOrderListPlus,ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
        //获取bd工单
        Map<Long, Long> bdOrderMap = null;
        //组装工单实体
        return buildOrderEntity(ucDoctorIdMap,doctorIdList,patientMap,doctorMap,bdUserInfoMap,groupMap,privateGroupMap,bdOrderMap,chatSummaryId, isComplaint);
    }

    @Override
    public void callSaveWorkOrder(List<WorkOrderInfoBO> workOrderInfoBos, Map<Long, String> ucDoctorWorkIdMap) {
        saveWorkOrder(workOrderInfoBos,ucDoctorWorkIdMap);
    }

    private void buildHospitalName(List<LeTaoWorkOrderVO> voList) {
        try{
            if (CollectionUtils.isEmpty(voList)) {
                return;
            }
            List<Long> ucDoctorIds = voList.stream().map(LeTaoWorkOrderVO::getUcDoctorId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
            if (CollectionUtils.isEmpty(ucDoctorIds)) {
                return;
            }
            Map<Long, FollowupHospitalConfigResponse> doctorHospitalConfigMap = getDoctorHospitalConfigMap(ucDoctorIds);
            for (LeTaoWorkOrderVO item : voList) {
                if (item == null || item.getUcDoctorId() == null) {
                    continue;
                }
                FollowupHospitalConfigResponse info = doctorHospitalConfigMap.get(item.getUcDoctorId());
                if (info != null) {
                    item.setHospitalFollowName(StringUtil.isNotBlank(info.getSystemName())?info.getSystemName():hospitalDefaultName);
                    item.setHospitalFollowUrl(StringUtil.isNotBlank(info.getLogo())?info.getLogo():hospitalDefaultUrl);
                }else {
                    item.setHospitalFollowName(hospitalDefaultName);
                    item.setHospitalFollowUrl(hospitalDefaultUrl);
                }

            }
        }catch (Exception e){
            log.error("buildHospitalName构建互联网信息失败");
        }
    }
}
