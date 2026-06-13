package com.drstrong.health.cure.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.PatternPool;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import cn.strong.letao.work.order.constants.health.CureReserveChangeTypeEnum;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.alibaba.fastjson.JSON;
import com.alibaba.nacos.common.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.constants.OperatorConstant;
import com.drstrong.health.assistant.cycle.enums.DiseaseCourseCycleBusinessTypeEnum;
import com.drstrong.health.assistant.enums.SubTaskBusinessTypeEnum;
import com.drstrong.health.assistant.enums.SubTaskFinishFlagEnum;
import com.drstrong.health.assistant.model.dto.AdSubTaskRecordDetailDTO;
import com.drstrong.health.assistant.model.dto.ScheduleAddDTO;
import com.drstrong.health.assistant.model.request.subTask.CompleteSubTaskRequest;
import com.drstrong.health.assistant.model.response.subTask.AdSubTaskRecordResponse;
import com.drstrong.health.assistant.remote.api.schedule.ScheduleServiceApi;
import com.drstrong.health.common.constant.*;
import com.drstrong.health.common.cure.ReserveTempBO;
import com.drstrong.health.common.dto.cure.CureHealthPreQueryDTO;
import com.drstrong.health.common.dto.cure.CureReserveDTO;
import com.drstrong.health.common.dto.cure.CureReserveDoctorNumDTO;
import com.drstrong.health.common.dto.cure.CureReserveHealthPreDTO;
import com.drstrong.health.common.dto.doctor.DrOutpatientInfoListDTO;
import com.drstrong.health.common.dto.emr.PatientDiseaseDTO;
import com.drstrong.health.common.dto.patient.PatientProfileSearchDTO;
import com.drstrong.health.common.dto.recommend.MedicationRecommendDTO;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.enums.cure.CureHealthLogRemarkSourceEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.im.CancelCureReserveMessage;
import com.drstrong.health.common.im.OfflineRegistrationMessage;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.model.trace.cure.CureReserveActionRecordInfo;
import com.drstrong.health.common.mq.*;
import com.drstrong.health.common.mq.workOrder.base.CommonCompleteWorkOrderMqMsg;
import com.drstrong.health.common.mq.workOrder.business.BizCompleteWorkOrderMqMsg;
import com.drstrong.health.common.mq.workOrder.business.CureReserveChangeMqMsg;
import com.drstrong.health.common.mq.workOrder.business.EffectiveScanCodeInvalidMqMsg;
import com.drstrong.health.common.mq.workOrder.business.FollowupDateDisagreeOrUnConfirmCreateMqMsg;
import com.drstrong.health.common.request.ImChatRecordRequest;
import com.drstrong.health.common.request.QueryPatientBacklogReq;
import com.drstrong.health.common.request.bd.BdAccompanySaveReq;
import com.drstrong.health.common.request.cure.*;
import com.drstrong.health.common.response.cure.CompleteReserveDetailResponse;
import com.drstrong.health.common.response.cure.CureReserveInfoResponse;
import com.drstrong.health.common.response.cure.DoctorFollowUpCntResponse;
import com.drstrong.health.common.response.doctorassistant.PatientBacklogVO;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.DrOutpatientInfoVO;
import com.drstrong.health.common.vo.cure.*;
import com.drstrong.health.common.vo.doctor.CooperationDoctorlVO;
import com.drstrong.health.common.vo.doctor.CooperationHospitalVO;
import com.drstrong.health.common.vo.doctor.DoctorHospitalNumberSourceVO;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.common.vo.workBench.CompleteDetailAgainVO;
import com.drstrong.health.common.vo.workBench.UnCompleteDetailVO;
import com.drstrong.health.cooperation.hospital.model.bo.CheckStartReserveBO;
import com.drstrong.health.cooperation.hospital.model.request.HospitalIdInfoRequest;
import com.drstrong.health.cooperation.hospital.remote.api.CooperationHospitalRemoteApi;
import com.drstrong.health.cure.config.MqTopicConfig;
import com.drstrong.health.cure.config.RocketMqDelayLevelProperties;
import com.drstrong.health.cure.constants.HealthLogConstant;
import com.drstrong.health.cure.constants.*;
import com.drstrong.health.cure.dto.*;
import com.drstrong.health.cure.dto.request.CureReserveOrderNewRequest;
import com.drstrong.health.cure.dto.request.*;
import com.drstrong.health.cure.dto.trace.AddDiseaseCourseCycleEventTraceDto;
import com.drstrong.health.cure.entity.*;
import com.drstrong.health.cure.entity.mongo.HealthLog;
import com.drstrong.health.cure.entity.servicepack.CureReserveLog;
import com.drstrong.health.cure.entity.servicepack.CureReserveOrder;
import com.drstrong.health.cure.enums.*;
import com.drstrong.health.cure.feign.*;
import com.drstrong.health.cure.feign.pro.AiAssistantFeignPlus;
import com.drstrong.health.cure.feign.pro.FinanceFeignPlus;
import com.drstrong.health.cure.feign.pro.RecommendFeignPro;
import com.drstrong.health.cure.feign.pro.UserFeignPro;
import com.drstrong.health.cure.handler.AIHandler;
import com.drstrong.health.cure.handler.PatientBacklogHandler;
import com.drstrong.health.cure.mapper.*;
import com.drstrong.health.cure.plus.*;
import com.drstrong.health.cure.request.HospitalAppointmentStatisticsRequest;
import com.drstrong.health.cure.request.RecordUnRevisitReasonRequest;
import com.drstrong.health.cure.service.*;
import com.drstrong.health.cure.service.eventTrace.aiTrack.AiTrackEvent;
import com.drstrong.health.cure.service.eventTrace.aiTrack.AiTrackEventRecordFactory;
import com.drstrong.health.cure.service.eventTrace.factory.AddDiseaseCourseCycleEventTraceFactory;
import com.drstrong.health.cure.service.eventTrace.factory.CureReserveModifyEvent;
import com.drstrong.health.cure.service.eventTrace.factory.CureReserveModifyEventRecordFactory;
import com.drstrong.health.cure.service.handler.*;
import com.drstrong.health.cure.service.reserve.CureReserveMessageFactory;
import com.drstrong.health.cure.service.reserve.CureReserveMessageService;
import com.drstrong.health.cure.service.reserve.cahce.PatientScanReserveCacheManager;
import com.drstrong.health.cure.util.*;
import com.drstrong.health.cure.vo.HealthLogVO;
import com.drstrong.health.cure.vo.consult.ReserveDateCountVO;
import com.drstrong.health.cure.vo.doctor.CureReserveOrderStatisticsVO;
import com.drstrong.health.cure.vo.doctor.DoctorVO;
import com.drstrong.health.cure.vo.doctor.HospitalDetailVO;
import com.drstrong.health.cure.vo.reserve.*;
import com.drstrong.health.eventtrace.remote.api.EventTraceSDK;
import com.drstrong.health.finance.model.request.EffectiveScanBindingAndAuditRequest;
import com.drstrong.health.imapi.api.ImChatRecordApi;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.*;
import com.drstrong.health.imapi.domain.vo.CreatPrivateGroupVO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.imapi.domain.vo.PrivateGroupVO;
import com.drstrong.health.message.model.request.TcccTimeRequest;
import com.drstrong.health.message.remote.api.tccc.TcccRecordApi;
import com.drstrong.health.message.tccc.response.CdrVO;
import com.drstrong.health.redis.utils.RedissLockUtil;
import com.drstrong.health.user.api.DhDoctorHelperFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.PatientPersonalDoctorDTO;
import com.drstrong.health.user.enums.AgencyEnum;
import com.drstrong.health.user.enums.DoctorAcademicTitleEnum;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomExtendBO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationAdapter;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import javax.annotation.Resource;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author gujiadi@cnstrong.cn
 * @date 2022/4/2
 */
@Service
@Slf4j
public class CureReserveOrderServiceImpl extends ServiceImpl<CureReserveOrderMapper, CureReserveOrder> implements ICureReserveOrderService {

    @Autowired
    private DoctorMapper doctorMapper;

    @Autowired
    private PatientMapper patientMapper;

    @Autowired
    private DrHospitalMapper drHospitalMapper;
    @Resource
    private UserFeignPro userFeignPro;
    @Autowired
    PatientFeign patientFeign;

    @Autowired
    CureReserveOrderMapper cureReserveOrderMapper;

    @Autowired
    MqMessageHandler mqMessageHandler;

    @Autowired
    RocketMqDelayLevelProperties mqDelayLevelProperties;

    @Autowired
    LogFeign logFeign;

    @Autowired
    BsUserInfoMapper bsUserInfoMapper;

    @Autowired
    ReConsultationReservationWriteOffRecordMapper reservationWriteOffRecordMapper;

    @Autowired
    private DoctorAssistantMqHandler doctorAssistantMqHandler;

    @Autowired
    ImServiceApi imServiceApi;

    @Autowired
    CMSFeign cmsFeign;

    @Autowired
    TaskRemoteFeign taskRemoteFeign;

    @Autowired
    ICureConsultService cureConsultService;

    @Resource
    CooperationHospitalRemoteUtils cooperationHospitalRemoteUtils;

    @Resource
    private CooperationHospitalRemoteApi cooperationHospitalRemoteApi;

    @Autowired
    RedisTemplate<String, String> redisTemplate;

    @Autowired
    private ScheduleServiceApi scheduleServiceApi;

    @Autowired
    private UcUserFacade ucUserFacade;

    @Autowired
    private ILogService logService;

    @Autowired
    private ILeTaoService leTaoService;

    @Autowired
    ConsultHandler consultHandler;

    @Autowired
    private FinanceFeignPlus financeFeignPlus;

    @Autowired
    private EmrFeignPlus emrFeignPlus;

    @Autowired
    private ImChatRecordApi imChatRecordApi;

    @Autowired
    private TcccRecordApi tcccRecordApi;

    @Autowired
    private PatientFeignPlus patientFeignPlus;

    @Resource
    private UserFeignPlus userFeignPlus;

    @Resource
    private AiAssistantFeignPlus aiAssistantFeignPlus;

    @Value("${doctor.img-url}")
    private String doctorUrl;

    @Value("${health.cure.rocketmq.topic.health-log}")
    private String logTopic;

    @Value("${health.cure.rocketmq.tag.health-log}")
    private String logTag;

    @Value("${health.cure.rocketmq.topic.appointment_2h_not_contacted}")
    private String _2hNotContacted;

    @Value("${push.warning}")
    public String warningPushUrl;

    @Value("${doctor.assistant.send.event.topic}")
    private String doctorAssistantTopic;

    @Value("${doctor.assistant.biz.complete.event.tag}")
    private String workOrderBizCompleteTag;

    @Value("${order.register.invalid.event.tag}")
    private String orderRegisterInvalidEventTag;

    @Value("${health.cure.rocketmq.topic.reserve-3h-doctor-advice-remind}")
    private String reserve3hDoctorAdviceRemindTopic;

    @Value("${health.cure.rocketmq.delay-seconds.reserve-3h}")
    private Long reserve3hDelaySeconds;
    @Value("${health.cure.existCureReserveTodayToast:当天已有预约单}")
    private String existCureReserveTodayToast;

    @Value("${health.cure.reserve-48h.delay-minutes}")
    private Long reserve48hDelayMinutes;

    @Value("${health.cure.rocketmq.topic.check-is-archive}")
    private String checkIsArchiveTopic;

    @Value("${followup.date.disagree.create.event.tag}")
    private String followupDateDisagreeCreateEventTag;

    @Value("${audit.effective.scan.topic}")
    private String auditEffectiveScanTopic;

    @Value("${scan.audit.delay.seconds:5}")
    private Long scanAuditDelaySeconds;

    @Value("${health.cure.effective.scan.code.invalid.event.tag}")
    private String effectiveScanCodeInvalidEventTag;

    @Value("${complete.sub.task.switch:true}")
    private boolean completeSubTaskSwitch;

    @Value("${tcc.chat.second:6}")
    private Long tccChatSeconds;

    @Value("${limit.time.offset:2}")
    private int limitTimeOffset;

    @Value("${health.cure.effective.scan.code.future.day:3}")
    private Integer futureDay;

    @Value("${health.cure.write.off.cancel.current.flag:true}")
    private Boolean writeOffAndCancelFlag;

    @Value("${rocketmq.health.cure.reserve.change.topic}")
    private String cureReserveChangeTopic;

    @Value("#{'${cure.reserve.states.orders.list:0,3,5,6}'.split(',')}")
    private List<Integer> getCureReserveListAndOrderStates = new ArrayList<>();

    @Value("${health.cure.query.limit.cure.reserve.day:3}")
    private int limitCureReserveDay;

    @Value("${health.cure.query.default.cure.reserve.day:14}")
    private int defaultCureReserveDay;

    @Value("${health.cure.rocketmq.send.unconfirmed.appointment.sms.topic}")
    private String sendUnconfirmedAppointmentSmsTopic;

    @Value("${send.unconfirmed.appointment.sms.seconds:7200}")
    private Long sendUnconfirmedAppointmentSmsSeconds;

    @Value("${health.cure.blacklist.dates.limit}")
    private String blacklistDatesConfig;

    @Value("${health.cure.blacklist.dates.add.date:1}")
    private Long addBlacklistDatesConfig;

    @Value("${health.cure.rocketmq.topic.new.five.data.scan.code.reward}")
    private String newFiveDataScanCodeRewardTopic;

    @Resource
    MqTopicConfig mqTopicConfig;

    @Autowired
    private PatientProfileUtil patientProfileUtil;

    @Autowired
    private UserHandler userHandler;

    @Resource
    private DoctorFeignPlus doctorFeignPlus;

    @Autowired
    ImMessageHandler imMessageHandler;

    @Autowired
    ImServicePlus imServicePlus;

    @Resource
    private PatientScanReserveCacheManager patientScanReserveCacheManager;

    @Autowired
    private IReserveSourceRelationService reserveSourceRelationService;

    @Resource
    private RecommendFeignPro recommendFeignPro;

    @Resource
    private DoctorAssistantFeignPlus doctorAssistantFeignPlus;

    @Resource
    private PatientProfileHandler patientProfileHandler;

    @Resource
    private EventTraceSDK eventTraceSDK;

    @Resource
    private IAdAssistantFeignClient adAssistantFeignClient;

    @Resource
    private BsPatientFeignPlus bsPatientFeignPlus;

    @Resource
    private CureReserveLogMapper cureReserveLogMapper;

    @Resource
    private ICureReserveOrderService cureReserveOrderService;

    @Resource
    AddDiseaseCourseCycleEventTraceFactory addDiseaseCourseCycleEventTraceFactory;

    @Resource
    private ICureReserveDetailOrderService iCureReserveDetailOrderService;

    @Resource
    private CureReserveDetailMapper cureReserveDetailMapper;

    @Resource
    private AssistantFeignPlus assistantFeignPlus;

    @Resource
    private PatientBacklogHandler patientBacklogHandler;

    @Autowired
    private AIHandler aiHandler;

    private final String[] TITLE_STR = new String[]{"医师", "副主任医师", "主任医师", "主治医师", "主院医师"};

    private final List<String> OPERATE_CONTENT = Arrays.asList("预约时间", "确认就诊", "确认未就诊");

    private static final Integer CURE_PATIENT_UPDATE_SOURCE = 3;

    private static final String[] WEEK_DAYS = {"周日", "周一", "周二", "周三", "周四", "周五", "周六"};

    /**
     * 防重复执行key
     */
    public static final String CURE_RESERVE_DOCTOR = "CURE:GOGO:DOCTOR:%d";

    public Patient selectPatientByUcUserId(Long ucUserId) {
        Wrapper<Patient> patientWrapper = Wrappers.<Patient>lambdaQuery()
                .eq(Patient::getUcUserId, ucUserId);
        List<Patient> patients = patientMapper.selectList(patientWrapper);

        if (CollUtil.isNotEmpty(patients)) {
            return patients.stream().filter(p -> AgencyEnum.TONGLU.getCode().equals(p.getAgencyId())).findFirst()
                    .orElse(patients.get(0));
        } else {
            throw new BusinessException("患者信息异常");
        }
    }

    @Override
    public List<CompleteReserveDetailResponse> getCompleteReserveDetails(List<Long> reserveIds, Integer reType) {
        List<CompleteReserveDetailResponse> completeDetails = new ArrayList<>();

        List<BasicReserveInfo> basicInfos = cureReserveOrderMapper.selectBasicReserveInfo(reserveIds);
        if (basicInfos.isEmpty()) {
            return completeDetails;
        }
        // 获取所有必要的数据
        List<String> reserveSns = basicInfos.stream().map(BasicReserveInfo::getReserveSn).collect(Collectors.toList());
        List<ReConsultationInfo> reConsultInfos = cureReserveOrderMapper.selectFollowComplete(reserveSns);
        List<String> businessIds = reConsultInfos.stream().map(ReConsultationInfo::getSourceBusinessId).collect(Collectors.toList());

        if (businessIds.isEmpty()) {
            return completeDetails;
        }
        Map<String, ReConsultationInfo> consultMap = reConsultInfos.stream().collect(Collectors.toMap(ReConsultationInfo::getReserveSn, Function.identity()));

        for (BasicReserveInfo info : basicInfos) {
            CompleteReserveDetailResponse detail = new CompleteReserveDetailResponse();
            detail.setPatientName(info.getPatientName());
            detail.setReserveDate(DateStrUtil.formatWithoutAmPm(info.getReserveDate()));
            detail.setReserveSn(info.getReserveSn());
            detail.setReserveId(info.getReserveId());
            detail.setCreatedAccountType(info.getCreatedAccountType());

            ReConsultationInfo consult = consultMap.get(info.getReserveSn());
            if (consult != null) {
                detail.setSourceBusinessType(consult.getSourceBusinessType());
                detail.setCreatedAt(DateStrUtil.formatWithoutAmPm(consult.getCreatedAt()));
                detail.setSourceBusinessId(consult.getSourceBusinessId());
                completeDetails.add(detail);
            }
        }

        return completeDetails;
    }

    public List<AdSubTaskRecordResponse> processAdSubTaskRecordResponses(List<Long> reserveIds, List<AdSubTaskRecordResponse> adSubTaskRecordResponses, List<WorkOrderInfoRespDto> workOrderInfoRespDtos) {

        // 如果 workOrderInfoRespDtos 为空，返回默认状态
        if (CollectionUtils.isEmpty(workOrderInfoRespDtos)) {
            return reserveIds.stream().map(reserveId -> {
                AdSubTaskRecordResponse record = new AdSubTaskRecordResponse();
                record.setBusinessId(String.valueOf(reserveId));
                record.setConditionStatus(ConditionStatusEnum.UNCONFIRMED_ORDER_NOT_GENERATED.getStatus());
                return record;
            }).collect(Collectors.toList());
        }

        if (CollectionUtils.isEmpty(adSubTaskRecordResponses)) {
            return adSubTaskRecordResponses;
        }

        // 构建工单映射
        Map<Long, WorkOrderInfoRespDto> workOrderMap = workOrderInfoRespDtos.stream().collect(Collectors.toMap(WorkOrderInfoRespDto::getId, Function.identity()));
        BsUserInfoVO bsUserInfoVO = userFeignPro.selectByUcUserIdBs(UserUtil.getUserId());
        return adSubTaskRecordResponses.stream().map(record -> {
            String conditionStatus = record.getConditionStatus();
            String businessType = record.getBusinessType();
            Integer taskStatus = record.getTaskStatus();
            Long workOrderId = record.getWorkOrderId();

            // 默认状态
            String updatedConditionStatus = ConditionStatusEnum.UNCONFIRMED_ORDER_NOT_GENERATED.getStatus();
            boolean conditionStatusUpdated = false;

            // 判断状态字符串是否以 “1” 开头 或者等于 "0-1", "0-1-0", "0-1-0-0"
            if ((conditionStatus.startsWith("1") || "0-1".equals(conditionStatus) || "0-1-0".equals(conditionStatus) || "0-1-0-0".equals(conditionStatus)) && !conditionStatusUpdated) {
                updatedConditionStatus = ConditionStatusEnum.CONFIRMED_PATIENT_NOTIFIED.getStatus();
                conditionStatusUpdated = true;
            }

            String[] statusParts = conditionStatus.split("-");
            if (statusParts.length >= 4 && "1".equals(statusParts[3]) && !conditionStatusUpdated) {
                updatedConditionStatus = ConditionStatusEnum.CONFIRMED_PATIENT_RETURNED.getStatus();
                conditionStatusUpdated = true;
            }

            if (("0-0-1".equals(conditionStatus) || "0-0-1-0".equals(conditionStatus)) && !conditionStatusUpdated) {
                updatedConditionStatus = ConditionStatusEnum.UNCONFIRMED_CANNOT_CONTACT.getStatus();
                conditionStatusUpdated = true;
            } else if (BusinessTypeEnum.isCureReserveOrder(businessType)
                    && taskStatus != null && taskStatus == 3 && !conditionStatusUpdated) {
                updatedConditionStatus = ConditionStatusEnum.UNCONFIRMED_ORDER_INVALID.getStatus();
                conditionStatusUpdated = true;
            } else if (workOrderId != null && workOrderMap.containsKey(workOrderId) && !conditionStatusUpdated) {
                WorkOrderInfoRespDto workOrder = workOrderMap.get(workOrderId);
                int state = workOrder.getState();
                // 根据工单状态更新条件状态
                for (WorkOrderStateEnum stateEnum : WorkOrderStateEnum.values()) {
                    if (stateEnum.contains(state)) {
                        updatedConditionStatus = stateEnum.getStatus();
                        conditionStatusUpdated = true;
                        break;
                    }
                }
            }

            // 独立设置 bdWork 和 operateWork 的逻辑
            if (workOrderId != null && workOrderMap.containsKey(workOrderId)) {
                WorkOrderInfoRespDto workOrder = workOrderMap.get(workOrderId);
                if (WorkOrderTypeVisitEnum.isBDWorkOrder(workOrder.getType())) {
                    record.setBdWork(true);
                }
                HealthExtraInfo extraInfo = JSON.parseObject(workOrder.getExtraInfo(), HealthExtraInfo.class);
                String erpSn = extraInfo.getErpSn();
                record.setOperateWork(!bsUserInfoVO.getErpId().equals(erpSn));

            }

            record.setConditionStatus(updatedConditionStatus);
            return record;
        }).collect(Collectors.toList());
    }


    private boolean containsReserveId(String businessIdStr, Long reserveId) {
        if (StringUtils.isBlank(businessIdStr) || reserveId == null) {
            return false;
        }
        return Arrays.stream(businessIdStr.split("\\s*,\\s*")) // 允许逗号前后有空格
                .peek(part -> System.out.println("Part: " + part))
                .anyMatch(part -> {
                    try {
                        return Long.parseLong(part) == reserveId;
                    } catch (NumberFormatException e) {
                        return false;
                    }
                });

    }


    @Override
    public List<UnCompleteDetailVO> fetchUnCompleteDetails(List<Long> reserveIds) {
        List<UnCompleteDetailVO> completeDetails = new ArrayList<>();
        List<BasicReserveInfo> basicInfos = cureReserveOrderMapper.selectBasicReserveInfo(reserveIds);
        if (basicInfos.isEmpty()) {
            return completeDetails;
        }
        List<FollowUpReserve> businessTypes = cureReserveOrderMapper.selectBusinessTypeByReserveSn(reserveIds);
        List<AdSubTaskRecordResponse> adSubTaskRecordResponses = doctorAssistantFeignPlus.getAdSubTaskRecordsByReserveIds(reserveIds);
        // 查询父工单
        List<Long> workOrderIds = adSubTaskRecordResponses.stream().map(AdSubTaskRecordResponse::getWorkOrderId).collect(Collectors.toList());
        List<WorkOrderInfoRespDto> getAdSubTaskRecordsByWorkIds = doctorAssistantFeignPlus.queryWorkOrderByIds(workOrderIds);
        adSubTaskRecordResponses = processAdSubTaskRecordResponses(reserveIds, adSubTaskRecordResponses, getAdSubTaskRecordsByWorkIds);
        List<AdSubTaskRecordDetailDTO> adSubTaskRecords = adSubTaskRecordResponses.stream().map(response ->
                BeanUtil.copyProperties(response, AdSubTaskRecordDetailDTO.class)
        ).collect(Collectors.toList());

        // 组合所有信息
        for (BasicReserveInfo info : basicInfos) {
            UnCompleteDetailVO detail = new UnCompleteDetailVO();
            detail.setPatientName(info.getPatientName());
            detail.setReserveDate(DateStrUtil.formatWithoutAmPm(info.getReserveDate()));
            detail.setCreatedAccountType(info.getCreatedAccountType());
            detail.setReserveId(info.getReserveId());

            businessTypes.stream().filter(bt -> bt.getReserveId().equals(info.getReserveId())).findFirst().ifPresent(bt -> detail.setBusinessType(bt.getBusinessType()));
            adSubTaskRecords.stream().filter(record -> containsReserveId(record.getBusinessId(), info.getReserveId())).findFirst()
                    .ifPresent(record -> {
                        String[] splitStatus = Optional.ofNullable(record.getConditionStatus()).orElse(",").split(",");
                        detail.setConfirmStatus(splitStatus[0]);
                        detail.setConditionStatus(splitStatus[1]);
                        detail.setOperatorId(record.getOperatorId());
                        detail.setOperatorRole(record.getOperatorRole());
                        detail.setServerId(record.getWorkOrderId());
                        detail.setBdWork(record.getBdWork());
                        detail.setOperateWork(record.getOperateWork());
                    });


            completeDetails.add(detail);
        }
        // 过滤 confirmStatus 为 null 的数据
        return completeDetails.stream().filter(detail -> detail.getConfirmStatus() != null).collect(Collectors.toList());
    }

    @Override
    public List<CureReserveLogs> reserveOperationLog(String reserveSn) {
        if (StrUtil.isEmpty(reserveSn)) {
            return Collections.emptyList();
        }
        //处理日志
        Result<List<HealthLogVO>> data = logFeign.queryLogEntry(HealthLogConstant.REGISTRATION_OPERATION, reserveSn);
        return getCureReserveLogs(data);
    }

    @Override
    public List<CompleteDetailAgainVO> fetchCompleteDetails(List<Long> reserveIds) {
        // 查询基本预约信息
        List<BasicReserveInfo> basicInfos = cureReserveOrderMapper.selectBasicReserveInfo(reserveIds);


        List<String> reserveSns = basicInfos.stream().map(BasicReserveInfo::getReserveSn).collect(Collectors.toList());
        List<ReConsultationInfo> reConsultationInfos = cureReserveOrderMapper.selectFollowComplete(reserveSns);

        List<String> businessIds = reConsultationInfos.stream().map(ReConsultationInfo::getSourceBusinessId).collect(Collectors.toList());
        List<ReserveSourceRelationVO> businessTypes = reserveSourceRelationService.getVOByReserveIds(reserveIds);
        List<FollowUpReserve> followUpReserves = cureReserveOrderMapper.selectFollowUpReserveIds(businessIds);

        List<Long> followUpReserveIds = followUpReserves.isEmpty() ? Collections.emptyList() : followUpReserves.stream().map(FollowUpReserve::getReserveId).collect(Collectors.toList());
        List<FollowUpReserveDate> followUpReserveDates = !followUpReserveIds.isEmpty() ? cureReserveOrderMapper.selectFollowUpReserveDates(followUpReserveIds) : Collections.emptyList();

        for (BasicReserveInfo basicInfo : basicInfos) {
            // 获取核销表的souceBusinessId
            String sourceBusinessId = reConsultationInfos.stream()
                    .filter(reConsultationInfo -> reConsultationInfo.getReserveSn().equals(basicInfo.getReserveSn()))
                    .findFirst()
                    .map(ReConsultationInfo::getSourceBusinessId)
                    .orElse(null);
            // 获取下一次的预约单id
            followUpReserves.stream()
                    .filter(followUpReserve -> followUpReserve.getBusinessId().equals(sourceBusinessId))
                    .findFirst()
                    .map(followUpReserve -> basicInfo.setNextReserveId(followUpReserve.getReserveId()));

        }

        return basicInfos.stream().map(basicInfo -> {
            CompleteDetailAgainVO detail = new CompleteDetailAgainVO();
            detail.setPatientName(basicInfo.getPatientName());
            detail.setReserveDate(DateStrUtil.formatWithoutAmPm(basicInfo.getReserveDate()));
            detail.setCreatedAccountType(basicInfo.getCreatedAccountType());
            detail.setReserveId(basicInfo.getReserveId());

            reConsultationInfos.stream().filter(rc -> rc.getReserveSn().equals(basicInfo.getReserveSn())).findFirst().ifPresent(rc -> {
                detail.setSourceBusinessType(rc.getSourceBusinessType());
                detail.setCreatedAt(DateStrUtil.formatWithoutAmPm(rc.getCreatedAt()));
            });

            businessTypes.stream().filter(fu -> fu.getReserveId().equals(basicInfo.getReserveId())).findFirst().ifPresent(fu ->
                    detail.setBusinessType(fu.getBusinessType()));

            followUpReserveDates.stream().filter(fud -> fud.getId().equals(basicInfo.getNextReserveId())).findFirst().ifPresent(fud ->
                    detail.setFollowUpReserveDates(DateStrUtil.formatWithoutAmPm(fud.getReserveDate())));

            return detail;
        }).collect(Collectors.toList());
    }

    @Override
    public CureReserveOrderVO detail(Long id) {
        Ensure.that(id).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        CureReserveOrder cureReserveOrder = this.baseMapper.selectById(id);
        CureReserveOrderVO cureReserveOrderVO = BeanUtil.toBean(cureReserveOrder, CureReserveOrderVO.class);
        //获取医生头像
        Wrapper<Doctor> doctorWrapper = Wrappers.<Doctor>lambdaQuery().eq(Doctor::getUcUserId, cureReserveOrderVO.getUcDoctorId());
        Doctor doctor = doctorMapper.selectOne(doctorWrapper);
        cureReserveOrderVO.setDoctorHeadUrl(doctorUrl + doctor.getHeadUrl());
        //获取机构id
        Patient patient = selectPatientByUcUserId(cureReserveOrderVO.getUcPatientId());
        cureReserveOrderVO.setAgencyId(patient.getAgencyId());
        //获取患者头像
        cureReserveOrderVO.setPatientHeadUrl(patient.getHeadUrl());
        cureReserveOrderVO.setCureId(cureReserveOrder.getBusinessId());
        if (AgencyEnum.isTongLu(cureReserveOrderVO.getAgencyId())) {
            cureReserveOrderVO.setAgencyHospitalName("桐庐施强互联网医院");
        } else {
            cureReserveOrderVO.setAgencyHospitalName("海南施强互联网医院");
        }
        //查询医院经纬度以及地址信息
        DrHospitalEntity drHospitalEntity = drHospitalMapper.selectById(cureReserveOrderVO.getHospitalId());
        cureReserveOrderVO.setCoordinate(drHospitalEntity.getCoordinate());
        cureReserveOrderVO.setAddress(drHospitalEntity.getAddress());
        //查询操作日志
        Result<List<HealthLogVO>> data = logFeign.queryLogEntry(HealthLogConstant.REGISTRATION_OPERATION, cureReserveOrderVO.getReserveSn());
        //处理日志
        cureReserveOrderVO.setOperationLog(buildLogs(data));
        //就诊日期格式化处理（只对线下挂号进行处理）
        if (CureServiceEnum.REVISIT_REGISTRATION.getBusinessCode().equals(cureReserveOrderVO.getReserveType())) {
            cureReserveOrderVO.setReserveDate(DateStrUtil.dateWeekConversion(DateUtil.parse(cureReserveOrderVO.getReserveDate())));
            cureReserveOrderVO.setOldReserveDate(DateStrUtil.dateDeal(cureReserveOrder.getReserveDate()));
            //获取问诊相关信息
            if (!Objects.equals(cureReserveOrder.getBusinessId(), 0L)) {
                CureConsult cureConsult = cureConsultService.getById(cureReserveOrder.getBusinessId());
                if (cureConsult != null) {
                    CureConsultHistoryDTO dto = new CureConsultHistoryDTO();
                    dto.setCureConsultId(cureConsult.getId().toString());
                    dto.setConsultStatus(cureConsult.getConsultStatus());
                    dto.setCreatedAt(cureConsult.getCreatedAt());
                    cureReserveOrderVO.setCureConsultHistory(dto);
                }
            }
        } else {
            cureReserveOrderVO.setReserveDate(DateUtil.format(cureReserveOrder.getReserveDate(), "yyyy-MM-dd HH:mm:ss"));
        }
        log.info("开始创建私聊:cureReserveOrderVO:{},doctor {},patient {}", cureReserveOrderVO, doctor, patient);
        //获取医助
        BsUserInfoEntity bsUserInfoEntity = doctorMapper.getCountBd(doctor.getId());
        if (bsUserInfoEntity != null) {
            cureReserveOrderVO.setBdUserId(bsUserInfoEntity.getUcUserId());
        }
        //预约挂号获取就诊信息
        getAppointRegisterCure(cureReserveOrder, cureReserveOrderVO);

        // 处理就诊人  详情
        cureReserveOrderVO.setPatientProfileCommonVO(patientProfileHandler.selectAndGetPatientProfileCommonVO(cureReserveOrderVO.getUcPatientId(), cureReserveOrderVO.getPatientProfileId(), null));
        return cureReserveOrderVO;
    }

    @Override
    public CureReserveOrderNewVO detailNew(Long reserveId) {
        Ensure.that(reserveId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        CureReserveOrder cureReserveOrder = this.baseMapper.selectById(reserveId);
        AssertUtils.notNull(cureReserveOrder, "未查询到该记录");
        List<ReserveSourceRelationVO> relations = reserveSourceRelationService.getVOByReserveId(reserveId);
        CureReserveOrderNewVO cureReserveOrderVO = BeanUtil.toBean(cureReserveOrder, CureReserveOrderNewVO.class);
        cureReserveOrderVO.setReserveSourceRelations(relations);
        cureReserveOrderVO.setRegisterFlag(Objects.nonNull(cureReserveOrder.getReserveDataFlag()) && ReserveDateFlagEnum.YES.getValue().equals(cureReserveOrder.getReserveDataFlag()) ? Boolean.TRUE : Boolean.FALSE);

        //获取医生头像
        Wrapper<Doctor> doctorWrapper = Wrappers.<Doctor>lambdaQuery().eq(Doctor::getUcUserId, cureReserveOrderVO.getUcDoctorId());
        Doctor doctor = doctorMapper.selectOne(doctorWrapper);
        cureReserveOrderVO.setDoctorHeadUrl(doctorUrl + doctor.getHeadUrl());
        //获取机构id
        Patient patient = selectPatientByUcUserId(cureReserveOrderVO.getUcPatientId());
        cureReserveOrderVO.setAgencyId(patient.getAgencyId());
        //获取患者头像
        cureReserveOrderVO.setPatientHeadUrl(patient.getHeadUrl());
        cureReserveOrderVO.setCureId(cureReserveOrder.getBusinessId());
        if (AgencyEnum.isTongLu(cureReserveOrderVO.getAgencyId())) {
            cureReserveOrderVO.setAgencyHospitalName("桐庐施强互联网医院");
        } else {
            cureReserveOrderVO.setAgencyHospitalName("海南施强互联网医院");
        }
        //查询医院经纬度以及地址信息
        DrHospitalEntity drHospitalEntity = drHospitalMapper.selectById(cureReserveOrderVO.getHospitalId());
        cureReserveOrderVO.setCoordinate(drHospitalEntity.getCoordinate());
        cureReserveOrderVO.setAddress(drHospitalEntity.getAddress());
        cureReserveOrderVO.setHospitalName(drHospitalEntity.getName());
        //查询操作日志
        Result<List<HealthLogVO>> data = logFeign.queryLogEntry(HealthLogConstant.REGISTRATION_OPERATION, cureReserveOrderVO.getReserveSn());
        //处理日志
        cureReserveOrderVO.setOperationLog(buildLogs(data));
        //就诊日期格式化处理（只对线下挂号进行处理）
        if (CureServiceEnum.REVISIT_REGISTRATION.getBusinessCode().equals(cureReserveOrderVO.getReserveType())) {
            cureReserveOrderVO.setReserveDateStr(DateStrUtil.dateDealAndYear(cureReserveOrderVO.getReserveDate()));
            cureReserveOrderVO.setOldReserveDate(DateStrUtil.dateDeal(cureReserveOrder.getReserveDate()));
            //获取问诊相关信息
            if (!Objects.equals(cureReserveOrder.getBusinessId(), 0L)) {
                CureConsult cureConsult = cureConsultService.getById(cureReserveOrder.getBusinessId());
                if (cureConsult != null) {
                    CureConsultHistoryDTO dto = new CureConsultHistoryDTO();
                    dto.setCureConsultId(cureConsult.getId().toString());
                    dto.setConsultStatus(cureConsult.getConsultStatus());
                    dto.setCreatedAt(cureConsult.getCreatedAt());
                    cureReserveOrderVO.setCureConsultHistory(dto);
                }
            }
        } else {
            cureReserveOrderVO.setReserveDateStr(DateUtil.format(cureReserveOrder.getReserveDate(), "yyyy-MM-dd HH:mm:ss"));
        }
        //获取医助
        BsUserInfoEntity bsUserInfoEntity = doctorMapper.getCountBd(doctor.getId());
        if (bsUserInfoEntity != null) {
            cureReserveOrderVO.setBdUserId(bsUserInfoEntity.getUcUserId());
        }
        //预约挂号获取就诊信息
        getAppointRegister(cureReserveOrder, cureReserveOrderVO);

        List<PatientProfileCommonVO> commonVOList = patientProfileUtil.listPatientProfileCommonBatch(cureReserveOrderVO.getUcPatientId(), null);
        PatientProfileCommonVO commonVO = patientProfileUtil.getPatientProfileCommonVO(cureReserveOrderVO.getUcPatientId(), cureReserveOrder.getPatientProfileId(), commonVOList);
        // 得到与之匹配的就诊人
        cureReserveOrderVO.setPatientProfileCommonVO(commonVO);

        return cureReserveOrderVO;
    }


    private void getAppointRegister(CureReserveOrder cureReserveOrder, CureReserveOrderNewVO cureReserveOrderVO) {
        if (CureServiceEnum.APPOINT_REGISTER_REGISTRATION.getBusinessCode().equals(cureReserveOrder.getReserveType())) {
            //获取医院配置信息
            DoctorHospitalNumberSourceVO doctorHospitalNumberSourceVO = doctorFeignPlus.queryHospitalNumberSourceSetting(cureReserveOrder.getUcDoctorId(), cureReserveOrder.getDoctorId(), cureReserveOrder.getHospitalId());
            if (Objects.nonNull(doctorHospitalNumberSourceVO)) {
                cureReserveOrderVO.setMedicalNotice(doctorHospitalNumberSourceVO.getMedicalNotice());
                cureReserveOrderVO.setBlacklistContent(doctorHospitalNumberSourceVO.getBlacklistContent());
            }
            //获取预约挂号子表信息
            List<CureReserveDetail> cureReserveDetailList = cureReserveDetailMapper.selectList(Wrappers.<CureReserveDetail>lambdaQuery().eq(CureReserveDetail::getReserveId, cureReserveOrder.getId()));
            if (CollectionUtil.isNotEmpty(cureReserveDetailList)) {
                CureReserveDetail cureReserveDetail = cureReserveDetailList.get(0);
                cureReserveOrderVO.setPidQrcodeUrl(cureReserveDetail.getPidQrcodeUrl());
                cureReserveOrderVO.setReserveNum(cureReserveDetail.getReserveNum());
                cureReserveOrderVO.setReserveAdress(cureReserveDetail.getReserveAdress());
                cureReserveOrderVO.setAccessCipher(cureReserveDetail.getAccessCipher());
                cureReserveOrderVO.setVisitTimeSlot(cureReserveDetail.getVisitTimeSlot());
                cureReserveOrderVO.setBranchHospital(cureReserveDetail.getBranchHospital());
                cureReserveOrderVO.setHospitalPatientId(cureReserveDetail.getHospitalPatientId());
            }
            String str = ReserveCommonConstant.ONE_INEGER.equals(cureReserveOrder.getReserveDateDetail()) ? "上午" : "下午";
            String desc = DateUtil.format(cureReserveOrder.getReserveDate(), "yyyy-MM-dd") + " " + DateStrUtil.getWeek(DateUtil.format(cureReserveOrder.getReserveDate(), DatePattern.NORM_DATE_PATTERN)) + " " + str;
            cureReserveOrderVO.setAppointReserveStr(desc);
            //处理日志
            Result<List<HealthLogVO>> data = logFeign.queryLogEntry(HealthLogConstant.APPOINTMENT_REGISTER_OPERATION, cureReserveOrderVO.getReserveSn());
            //处理日志
            cureReserveOrderVO.setOperationLog(getCureReserveLogs(data));
        }
    }

    private void getAppointRegisterCure(CureReserveOrder cureReserveOrder, CureReserveOrderVO cureReserveOrderVO) {
        if (CureServiceEnum.APPOINT_REGISTER_REGISTRATION.getBusinessCode().equals(cureReserveOrder.getReserveType())) {
            //获取医院配置信息
            DoctorHospitalNumberSourceVO doctorHospitalNumberSourceVO = doctorFeignPlus.queryHospitalNumberSourceSetting(cureReserveOrder.getUcDoctorId(), cureReserveOrder.getDoctorId(), cureReserveOrder.getHospitalId());
            if (Objects.nonNull(doctorHospitalNumberSourceVO)) {
                cureReserveOrderVO.setMedicalNotice(doctorHospitalNumberSourceVO.getMedicalNotice());
                cureReserveOrderVO.setBlacklistContent(doctorHospitalNumberSourceVO.getBlacklistContent());
            }
            //获取预约挂号子表信息
            List<CureReserveDetail> cureReserveDetailList = cureReserveDetailMapper.selectList(Wrappers.<CureReserveDetail>lambdaQuery().eq(CureReserveDetail::getReserveId, cureReserveOrder.getId()));
            if (CollectionUtil.isNotEmpty(cureReserveDetailList)) {
                CureReserveDetail cureReserveDetail = cureReserveDetailList.get(0);
                cureReserveOrderVO.setPidQrcodeUrl(cureReserveDetail.getPidQrcodeUrl());
                cureReserveOrderVO.setReserveNum(cureReserveDetail.getReserveNum());
                cureReserveOrderVO.setReserveAdress(cureReserveDetail.getReserveAdress());
                cureReserveOrderVO.setAccessCipher(cureReserveDetail.getAccessCipher());
                cureReserveOrderVO.setVisitTimeSlot(cureReserveDetail.getVisitTimeSlot());
            }
            String str = ReserveCommonConstant.ONE_INEGER.equals(cureReserveOrder.getReserveDateDetail()) ? "上午" : "下午";
            String desc = DateUtil.format(cureReserveOrder.getReserveDate(), "yyyy-MM-dd") + " " + DateStrUtil.getWeek(DateUtil.format(cureReserveOrder.getReserveDate(), DatePattern.NORM_DATE_PATTERN)) + " " + str;
            cureReserveOrderVO.setAppointReserveStr(desc);
            cureReserveOrderVO.setReserveDate(desc);
            //处理日志
            Result<List<HealthLogVO>> data = logFeign.queryLogEntry(HealthLogConstant.APPOINTMENT_REGISTER_OPERATION, cureReserveOrderVO.getReserveSn());
            //处理日志
            cureReserveOrderVO.setOperationLog(getCureReserveLogs(data));
        }
    }

    private List<CureReserveLogs> getCureReserveLogs(Result<List<HealthLogVO>> data) {
        Integer identityType;
        try {
            identityType = UserUtil.getIdentityType();
        } catch (Exception e) {
            log.info("获取身份报错", e);
            identityType = UserTypeEnum.ASSISTANT.getValue();
        }
        List<CureReserveLogs> operationLogs = new ArrayList<>();
        for (HealthLogVO healthLogVO : data.getData()) {
            //获取操作内容
            CureReserveLogs operationLog = new CureReserveLogs();
            String operation = healthLogVO.getContentMaps().get("operation");
            //获取操作备注
            operationLog.setRemark(healthLogVO.getContentMaps().get("remark"));
            operationLog.setContent(operation);
            if (healthLogVO.getContentMaps().get("accountType") != null) {
                operationLog.setAccountType(buildAccountType(identityType, healthLogVO));
            }
            operationLog.setOperatedAt(DateUtil.format(DateUtil.parse(healthLogVO.getCreatedAt()), "yyyy年MM月dd日 HH:mm:ss"));
            operationLog.setOperatedByName(healthLogVO.getCreatedBy());
            operationLogs.add(operationLog);
        }
        return operationLogs;
    }

    @Override
    public List<String> getReserveOrderDays(CureReserveOrderNewRequest cureReserveOrderNewRequest) {
        IPage<CureReserveOrder> page = new Page<>(CureReserveOrderNewRequest.DEFAULT_PAGE, CureReserveOrderNewRequest.DEFAULT_PAGE_SIZE);
        QueryWrapper<CureReserveOrder> entityWrapper = buildEntityNewWrapper(cureReserveOrderNewRequest);
        if (entityWrapper == null) {
            return Collections.emptyList();
        }
        IPage<CureReserveOrder> orderPage = this.baseMapper.selectPage(page, entityWrapper);
        Map<String, List<CureReserveOrder>> collect = orderPage.getRecords().stream()
                .collect(Collectors.groupingBy(i -> DateUtil.format(i.getReserveDate(), DatePattern.NORM_DATE_PATTERN)));

        return new ArrayList<>(collect.keySet());
    }

    @Override
    public CureReserveOrderVO jumpDetails(String reserveSn) {
        //获取预约ID
        Wrapper<CureReserveOrder> wrapper = Wrappers.<CureReserveOrder>lambdaQuery().eq(CureReserveOrder::getReserveSn, reserveSn);
        CureReserveOrder one = baseMapper.selectOne(wrapper);
        return detail(one.getId());
    }

    @Override
    public PageResult<CureReserveOrderVO> queryPage(Integer current, Integer size, CureReserveOrderRequest cureReserveOrderRequest) {
        Ensure.that(current).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(size).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        IPage<CureReserveOrder> page = new Page<>(current, size);
        // 兼容处理原接口  只查询线下挂号数据；   -- 增加预约挂号类型
        if (!CureServiceEnum.APPOINT_REGISTER_REGISTRATION.getBusinessCode().equals(cureReserveOrderRequest.getReserveType())) {
            cureReserveOrderRequest.setReserveTypes(Arrays.asList(CureServiceEnum.REVISIT_REGISTRATION.getBusinessCode(), CureServiceEnum.APPOINT_REGISTER_REGISTRATION.getBusinessCode()));
        }

        // 处理就诊人 搜索
        List<Long> patientProfileIds = patientProfileHandler.getSearchPatientProfileIds(cureReserveOrderRequest.getPatientProfileSearchKey(), cureReserveOrderRequest.getUcDoctorId(), cureReserveOrderRequest.getUcPatientId(), cureReserveOrderRequest.getPatientId());
        cureReserveOrderRequest.setPatientProfileIds(patientProfileIds);
        if (StrUtil.isNotEmpty(cureReserveOrderRequest.getPatientProfileSearchKey()) && CollectionUtil.isEmpty(patientProfileIds)) {
            // 搜索不到就诊人  直接返回
            log.info("搜索不到就诊人  直接返回 patientProfileSearchKey={}", cureReserveOrderRequest.getPatientProfileSearchKey());
            return new PageResult<>();
        }

        QueryWrapper<CureReserveOrder> entityWrapper = buildEntityWrapper(cureReserveOrderRequest);
        IPage<CureReserveOrder> orderPage = this.baseMapper.selectPage(page, entityWrapper);

        Set<Long> ucPatientIdSet = orderPage.getRecords().stream().map(CureReserveOrder::getUcPatientId).collect(Collectors.toSet());
        Map<Long, PatientVO> patientVOMap = userHandler.selectPatientMapByUcPatientIds(new ArrayList<>(ucPatientIdSet));

        List<CureReserveOrderVO> cureReserveOrderList = orderPage.getRecords().stream().map(o -> {
            CureReserveOrderVO cureReserveOrderVO = BeanUtil.toBean(o, CureReserveOrderVO.class);
            cureReserveOrderVO.setReserveDate(DateStrUtil.dateDealAndYear(o.getReserveDate()));
            PatientVO patientVO = patientVOMap.get(o.getUcPatientId());
            cureReserveOrderVO.setPatientHeadUrl(Optional.ofNullable(patientVO).map(PatientVO::getHeadUrl).orElse(""));
            return cureReserveOrderVO;
        }).collect(Collectors.toList());


        // 处理就诊人  列表
        List<Long> ucPatientIds = cureReserveOrderList.stream().map(CureReserveOrderVO::getUcPatientId).distinct().collect(Collectors.toList());
        List<PatientProfileCommonVO> profileCommonVOS = patientProfileHandler.listPatientProfileCommonBatch(null, ucPatientIds);
        cureReserveOrderList.forEach(s -> s.setPatientProfileCommonVO(patientProfileHandler.getPatientProfileCommonVO(s.getUcPatientId(), s.getPatientProfileId(), profileCommonVOS)));

        return new PageResult<CureReserveOrderVO>(cureReserveOrderList, (int) orderPage.getTotal(), size, current);
    }

    @Override
    public PageResult<CureReserveOrderNewVO> queryPageNew(Integer current, Integer size, CureReserveOrderNewRequest cureReserveOrderNewRequest) {
        return queryPageNew(current, size, cureReserveOrderNewRequest, null);
    }


    @Override
    public PageResult<CureReserveOrderNewVO> queryPageNew(Integer current, Integer size, CureReserveOrderNewRequest cureReserveOrderNewRequest, Long patientProfileId) {
        Ensure.that(current).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(size).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        IPage<CureReserveOrder> page = new Page<>(current, size);
        QueryWrapper<CureReserveOrder> entityWrapper = buildEntityNewWrapper(cureReserveOrderNewRequest, patientProfileId);
        if (entityWrapper == null) {
            return new PageResult<CureReserveOrderNewVO>(Collections.emptyList(), 0, size, current);
        }
        IPage<CureReserveOrder> orderPage = this.baseMapper.selectPage(page, entityWrapper);

        Set<Long> ucPatientIdSet = orderPage.getRecords().stream().map(CureReserveOrder::getUcPatientId).collect(Collectors.toSet());
        Map<Long, PatientVO> patientVOMap = userHandler.selectPatientMapByUcPatientIds(new ArrayList<>(ucPatientIdSet));

        List<Long> reserveIds = orderPage.getRecords().stream().map(CureReserveOrder::getId).collect(Collectors.toList());
        List<ReserveSourceRelationVO> relationsVos = reserveSourceRelationService.getVOByReserveIds(reserveIds);

        // 处理查询绑定关系的详情，比如查询处方中西药类型
        handleRelationDetail(relationsVos, cureReserveOrderNewRequest.getRelationDetail());
        Map<Long, List<ReserveSourceRelationVO>> relationVOMap = relationsVos.stream().collect(Collectors.groupingBy(ReserveSourceRelationVO::getReserveId));

        //获取医生头像
        Map<Long, String> headUrlMap = new HashMap<>();
        Set<Long> doctorIds = orderPage.getRecords().stream().map(CureReserveOrder::getDoctorId).collect(Collectors.toSet());
        if (CollectionUtil.isNotEmpty(doctorIds)) {
            List<Doctor> doctors = doctorMapper.selectList(Wrappers.<Doctor>lambdaQuery().in(Doctor::getId, doctorIds));
            if (CollectionUtil.isNotEmpty(doctors)) {
                headUrlMap = doctors.stream().collect(Collectors.toMap(Doctor::getId, Doctor::getHeadUrl));
            }
        }
        List<CureReserveOrderNewVO> cureReserveOrderNewList = new ArrayList<>();
        // 查询就诊人详情
        List<PatientProfileCommonVO> commonVOList = patientProfileUtil.listPatientProfileCommonBatch(null, orderPage.getRecords().stream().map(CureReserveOrder::getUcPatientId).collect(Collectors.toList()));

        for (CureReserveOrder record : orderPage.getRecords()) {
            List<ReserveSourceRelationVO> relations = relationVOMap.get(record.getId());
            if (CollectionUtil.isEmpty(relations)) {
                relations = new ArrayList<>();
                ReserveSourceRelationVO relation = new ReserveSourceRelationVO();
                relation.setBusinessType(CureReserveConstant.SOURCE_TYPE_OFFLINE_REGISTER);
                relation.setBusinessId(record.getBusinessId() == null ? "" : record.getBusinessId().toString());
                relation.setReserveId(record.getId());
                relation.setReserveSn(record.getReserveSn());
                relation.setCreatedAt(record.getCreatedAt());
                relation.setBusinessTypeDetail(record.getReserveDateDetail());
                relations.add(relation);
            }
            CureReserveOrderNewVO cureReserveOrderNewVO = BeanUtil.toBean(record, CureReserveOrderNewVO.class);
            cureReserveOrderNewVO.setReserveDateStr(DateStrUtil.dateDealAndYear(record.getReserveDate()));
            cureReserveOrderNewVO.setReserveDate(record.getReserveDate());
            PatientVO patientVO = patientVOMap.getOrDefault(record.getUcPatientId(),new PatientVO());
            cureReserveOrderNewVO.setPatientHeadUrl(Optional.ofNullable(patientVO).map(PatientVO::getHeadUrl).orElse(""));
            cureReserveOrderNewVO.setPatientName(StrUtil.isNotBlank(patientVO.getName()) ? patientVO.getName() : patientVO.getNickName());
            cureReserveOrderNewVO.setDoctorHeadUrl(doctorUrl + headUrlMap.get(record.getDoctorId()));
            cureReserveOrderNewVO.setReserveSourceRelations(relations);
            // 选择就诊人
            PatientProfileCommonVO commonVO = patientProfileUtil.getPatientProfileCommonVO(record.getUcPatientId(), record.getPatientProfileId(), commonVOList);
            // 插入数据
            cureReserveOrderNewVO.setPatientProfileCommonVO(commonVO);
            cureReserveOrderNewList.add(cureReserveOrderNewVO);
        }
        return new PageResult<CureReserveOrderNewVO>(cureReserveOrderNewList, (int) orderPage.getTotal(), size, current);
    }

    private void handleRelationDetail(List<ReserveSourceRelationVO> relationsVos, Boolean relationDetail) {
        // 不需要查询详情时直接return  关联关系为空时也直接返回
        if (Objects.isNull(relationDetail) || !relationDetail || CollectionUtil.isEmpty(relationsVos)) {
            return;
        }

        Set<Long> prescriptionIds = relationsVos.stream()
                .filter(i -> i.getBusinessType().equals(CureReserveConstant.SOURCE_TYPE_ONLINE_PRES))
                .map(j -> Long.valueOf(j.getBusinessId()))
                .collect(Collectors.toSet());

        if (CollectionUtil.isEmpty(prescriptionIds)) {
            return;
        }

        // 远程调用查询处方类型
        List<MedicationRecomExtendBO> lists = recommendFeignPro.listRecom(prescriptionIds);
        // Map<Long, Integer> map = lists.stream().collect(Collectors.toMap(MedicationRecomExtendBO::getId, MedicationRecomExtendBO::getRecomType));
        Map<Long, MedicationRecomExtendBO> boMap = lists.stream().collect(Collectors.toMap(MedicationRecomExtendBO::getId, i -> i));
        relationsVos.forEach(i -> {
            if (i.getBusinessType().equals(CureReserveConstant.SOURCE_TYPE_ONLINE_PRES)) {
                i.setBusinessTypeDetail(boMap.get(Long.valueOf(i.getBusinessId())).getRecomType());
                i.setSerialNumber(boMap.get(Long.valueOf(i.getBusinessId())).getSerialNumber());
            }
        });
    }

    @Override
    public ReserveBaseInfoVO baseInfo(Long ucDoctorId, Long ucPatientId) {
        Ensure.that(ucDoctorId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(ucPatientId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        //获取医生基本信息
        ReserveBaseInfoVO reserveBaseInfoVO = doctorMapper.getDoctorInfo(ucDoctorId);
        //获取患者基本信息
        Patient patient = selectPatientByUcUserId(ucPatientId);
        reserveBaseInfoVO.setPatientName(StrUtil.isBlank(patient.getName()) ? patient.getNickName() : patient.getName());
        reserveBaseInfoVO.setUcPatientId(patient.getUcUserId());
        reserveBaseInfoVO.setPatientPhone(patient.getEncryptMobile());
        //根据排班获取指定时间 时间戳集合
        reserveBaseInfoVO.setReserveDateList(generateVisitTime(reserveBaseInfoVO.getConsultationTime()));
        return reserveBaseInfoVO;
    }

    @Override
    public void makeAnAppointment(Long ucDoctorId, Long ucPatientId, Long ucDoctorAssistantId, String groupId) {
        ReserveBaseInfoVO reserveBaseInfoVO = this.baseInfo(ucDoctorId, ucPatientId);
        //发送im卡片消息
        CustomMessageDTO messageDTO = new CustomMessageDTO();
        messageDTO.setFromType(UserTypeEnum.DOCTOR_ASSISTANT);
        messageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        messageDTO.setMsgType(MsgTypeEnum.INITIATE_OFFLINE_REGISTRATION.getBusinessType());
        messageDTO.setFrom(String.valueOf(ucDoctorAssistantId));
        messageDTO.setTo(groupId);
        OfflineRegistrationMessage imMessage = BeanUtil.toBean(reserveBaseInfoVO, OfflineRegistrationMessage.class);
        imMessage.setCustomDesc(MsgTypeEnum.INITIATE_OFFLINE_REGISTRATION.getDesc());
        messageDTO.setData(JacksonUtils.beanToMap(imMessage));
        imServiceApi.sendCustomMessageWithGroup(messageDTO);
        log.info("医生助手主动给患者发起线下挂号预约卡片————》完成，推送入参：{}", imMessage);
    }

    @Override
    public void makeAnAppointmentByBd(Long ucDoctorId, Long ucPatientId, Long ucUserId, String groupId) {
        ReserveBaseInfoVO reserveBaseInfoVO = this.baseInfo(ucDoctorId, ucPatientId);
        //发送im卡片消息
        CustomMessageDTO messageDTO = new CustomMessageDTO();
        messageDTO.setFromType(UserTypeEnum.ASSISTANT);
        messageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        messageDTO.setMsgType(MsgTypeEnum.INITIATE_OFFLINE_REGISTRATION.getBusinessType());
        messageDTO.setFrom(String.valueOf(ucUserId));
        messageDTO.setTo(groupId);
        OfflineRegistrationMessage imMessage = BeanUtil.toBean(reserveBaseInfoVO, OfflineRegistrationMessage.class);
        imMessage.setCustomDesc(MsgTypeEnum.INITIATE_OFFLINE_REGISTRATION.getDesc());
        messageDTO.setData(JacksonUtils.beanToMap(imMessage));
        imServiceApi.sendCustomMessageWithGroup(messageDTO);
        log.info("销售主动给患者发起线下挂号预约卡片————>完成，推送入参：{}", imMessage);
    }


    @Override
    public IPage<AppointmentCardVO> appointmentCard(CureReserveAssistantRequest cureReserveAssistantRequest) {
        Integer role = cureReserveAssistantRequest.getRoleType();
        //获取当前销售名下医生
        IPage<CureReserveOrder> page = new Page<>(cureReserveAssistantRequest.getPageNo(), cureReserveAssistantRequest.getPageSize());
        //判断name是否为空字符串，是则不进行搜索
        cureReserveAssistantRequest.setName("".equals(cureReserveAssistantRequest.getName()) ? null : cureReserveAssistantRequest.getName());
        IPage<AppointmentCardVO> appointmentCard = new Page<>();
        if (ObjectUtil.isNotNull(role) && AccountTypeEnum.isDoctorHelper(role)) {
            //辅助号
            appointmentCard = this.baseMapper.getAppointmentCardByHelperUcId(
                    page,
                    cureReserveAssistantRequest.getDoctorHelperUcId(),
                    cureReserveAssistantRequest.getReserveState(),
                    cureReserveAssistantRequest.getName()
            );
        } else {
            //销售
            appointmentCard = this.baseMapper.getAppointmentCard(
                    page,
                    cureReserveAssistantRequest.getErpId(),
                    buildReserveState(cureReserveAssistantRequest.getReserveState()),
                    cureReserveAssistantRequest.getName(),
                    cureReserveAssistantRequest.getUcPatientId()
            );
        }
        appointmentCard.getRecords().stream().map(o -> {
            //日期处理
            o.setReserveDate(dateConversion(DateUtil.parse(o.getReserveDate())));
            return o;
        }).collect(Collectors.toList());
        return appointmentCard;
    }

    private List<Integer> buildReserveState(Integer reserveState) {
        if (null == reserveState) {
            return null;
        } else if (Objects.equals(ReserveStateEnum.TO_BE_CONTACTED.getValue(), reserveState)) {
            return Arrays.asList(ReserveStateEnum.TO_BE_CONTACTED.getValue(), ReserveStateEnum.MODIFY.getValue());
        } else {
            return Collections.singletonList(reserveState);
        }
    }

    @Override
    public ReserveCountVO total(CureReserveAssistantRequest cureReserveAssistantRequest) {
        //判断name是否为空字符串，是则不进行搜索
        cureReserveAssistantRequest.setName(cureReserveAssistantRequest.getName() == "" ? null : cureReserveAssistantRequest.getName());
        ReserveCountVO reserveCountVO = new ReserveCountVO();
        Integer role = UserUtil.getRole();
        //如果状态为99 则返回所有状态数量
        if (RegistrationConstant.ALL.equals(cureReserveAssistantRequest.getReserveState())) {
            List<ReserveCountDTO> reserveCountList = Lists.newArrayList();
            if (AccountTypeEnum.isDoctorHelper(role)) {
                reserveCountList = this.baseMapper.getReserveCountMapByDoctorHelper(UserUtil.getUserId(), cureReserveAssistantRequest.getName());
            } else {
                reserveCountList = this.baseMapper.getReserveCountMap(cureReserveAssistantRequest.getErpId(), cureReserveAssistantRequest.getName());
            }
            if (CollectionUtils.isNotEmpty(reserveCountList)) {
                Map<Integer, Integer> collect = reserveCountList.stream().collect(Collectors.toMap(ReserveCountDTO::getReserveState, ReserveCountDTO::getCount));
                reserveCountVO.setToBeContactedCount(Optional.ofNullable(collect.get(BusinessConstant.reserveState.TO_BE_CONTACTED)).orElse(0));
                reserveCountVO.setContactedCount(Optional.ofNullable(collect.get(BusinessConstant.reserveState.CONTACTED)).orElse(0));
                reserveCountVO.setCancelledCount(Optional.ofNullable(collect.get(BusinessConstant.reserveState.CANCELLED)).orElse(0));
            }
        } else {
            Integer reserveCount = null;
            if (AccountTypeEnum.isDoctorHelper(role)) {
                reserveCount = this.baseMapper.getReserveCountByDoctorHelper(UserUtil.getUserId(), cureReserveAssistantRequest.getReserveState(), cureReserveAssistantRequest.getName());
            } else {
                reserveCount = this.baseMapper.getReserveCount(cureReserveAssistantRequest.getErpId(), cureReserveAssistantRequest.getReserveState(), cureReserveAssistantRequest.getName());
            }
            reserveCountVO.setToBeContactedCount(reserveCount);
        }
        return reserveCountVO;
    }

    @Override
    public Integer getWaitConfirmCount(String erpId) {
        return this.baseMapper.getReserveCount(erpId, BusinessConstant.ReserveState.WAIT_CONFIRM, null);
    }

    @Override
    public IPage<AppointmentCardVO> myRegistration(Integer pageNo, Integer pageSize, Long ucPatientId, Long patientProfileId) {
        Ensure.that(pageNo).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(pageSize).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        log.info("获取患者预约列表————>patientProfileId={}", patientProfileId);
        IPage<CureReserveOrder> page = new Page<>(pageNo, pageSize);
        IPage<AppointmentCardVO> reserveListByPatient = this.baseMapper.getReserveListByPatientAndPatientProfileId(page, ucPatientId, patientProfileId);
        List<AppointmentCardVO> collect = reserveListByPatient.getRecords().stream().map(o -> {
            // 医生头像拼接域名
            o.setDoctorHeadUrl(doctorUrl + o.getDoctorHeadUrl());
            //日期处理
            o.setReserveDate(dateConversion(DateUtil.parse(o.getReserveDate())));
            return o;
        }).collect(Collectors.toList());
        return reserveListByPatient.setRecords(collect);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateState(Long reserveId, String erpId, Integer confirm) {
        Ensure.that(reserveId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Integer role = UserUtil.getRole();
        Long ucUserId = UserUtil.getUserId();
        CureReserveOrder cureReserveOrder = this.baseMapper.selectById(reserveId);
        //获取登录BD信息
        Wrapper<BsUserInfoEntity> doctorWrapper = Wrappers.<BsUserInfoEntity>lambdaQuery().eq(BsUserInfoEntity::getErpId, erpId);
        //获取当前用户基本信息
        Patient patient = selectPatientByUcUserId(cureReserveOrder.getUcPatientId());
        Map<String, String> contentMaps = new HashMap<>(4);
        //1：确认预约   2：取消预约
        switch (confirm) {
            case 1:
                cureReserveOrder.setReserveState(RegistrationConstant.CONFIRM);
                this.baseMapper.updateById(cureReserveOrder);
                contentMaps.put("operation", "确认预约");
                break;
            case 2:
                cureReserveOrder.setReserveState(RegistrationConstant.CANCEL);
                this.baseMapper.updateById(cureReserveOrder);
                //推送公众号消息 -- 日期处理
                Map<String, Object> paramMap = new HashMap<>(10);
                paramMap.put("patientId", patient.getId());
                paramMap.put("reserveId", cureReserveOrder.getId());
                paramMap.put("doctorName", cureReserveOrder.getDoctorName());
                paramMap.put("reserveDate", dateConversion(cureReserveOrder.getReserveDate()));
                paramMap.put("cancelReason", "协商一致取消");
                patientFeign.messagePublishToWX(2, 20, JSON.toJSONString(paramMap));
                contentMaps.put("operation", "取消预约");
                // 发送MQ完成预约未完成工单
                sendReserveNotCompletedCompletedEventMqMsg(cureReserveOrder);
                break;
            default:
                break;
        }
        //调用日志服务，存储操作日志
        String name = ucUserFacade.getUserNameByAccountTypeAndUcUserId(role, ucUserId).getData();
        BaseMessage msg = getLogBaseMqMsgInstance(logTag, cureReserveOrder.getReserveSn(), name, ucUserId.toString(), DateUtil.date(), contentMaps);
        log.info("销售确认/取消预约，日志存储，发送mq内容:{}", msg);
        mqMessageHandler.sendMsg(logTopic, logTag, msg);

        //医生助手订单自动过期失效
        CommonResponse<String> response = imServiceApi.getGroupIdByOwnerAndPatientId(cureReserveOrder.getUcDoctorId(), cureReserveOrder.getUcPatientId());
        doctorAssistantMqHandler.invalidAppointment2hNotContacted(cureReserveOrder.getUcDoctorId(), cureReserveOrder.getUcPatientId(), cureReserveOrder.getReserveSn(), response.getData());
        log.info("发起预约单后销售2h未确认，工单失效，reserveSn：{}", cureReserveOrder.getReserveSn());

    }

    @Override
    @Transactional
    public CommonResponse<CureReserveOrder> submit(CureReserveSubmitRequest cureReserveSubmitRequest) throws BusinessException {
        CureReserveOrder cureReserveOrder = null;
        //信息校验
        Ensure.that(cureReserveSubmitRequest.getHospitalId()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(cureReserveSubmitRequest.getHospitalName()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(cureReserveSubmitRequest.getUcDoctorId()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(cureReserveSubmitRequest.getUcPatientId()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(cureReserveSubmitRequest.getReserveDate()).isNotNull().orThrowBusinessException("请选择就诊时间");
        //患者姓名校验
        if (StringUtils.isBlank(cureReserveSubmitRequest.getPatientName()) || !valRealName(cureReserveSubmitRequest.getPatientName())) {
            return CommonResponse.fail("请输入正确就诊人姓名");
        }
        //患者手机号校验
        if (StringUtils.isBlank(cureReserveSubmitRequest.getPatientPhone()) || !valRealPhone(cureReserveSubmitRequest.getPatientPhone())) {
            return CommonResponse.fail("请输入正确手机号");
        }
        String key = String.format(CURE_RESERVE_DOCTOR, cureReserveSubmitRequest.getUcDoctorId());
        ;
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "1", 10, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            return CommonResponse.fail("前方拥挤，请稍后再试");
        }
        try {
            List<Integer> integers = Arrays.asList(ReserveStateEnum.TO_BE_CONTACTED.getValue(), ReserveStateEnum.TO_CONSULT.getValue()
                    , ReserveStateEnum.TO_PRESCRIBE.getValue(), ReserveStateEnum.MODIFY.getValue());
            //查询该医生与该患者是否有存在于待联系的预约单
            Wrapper<CureReserveOrder> patientWrapper = Wrappers.<CureReserveOrder>lambdaQuery()
                    .eq(CureReserveOrder::getUcDoctorId, cureReserveSubmitRequest.getUcDoctorId())
                    .eq(CureReserveOrder::getUcPatientId, cureReserveSubmitRequest.getUcPatientId())
                    .eq(CureReserveOrder::getReserveType, CureServiceEnum.REVISIT_REGISTRATION.getBusinessCode())
                    .in(CureReserveOrder::getReserveState, integers);
            Integer count = this.baseMapper.selectCount(patientWrapper);
            if (count > 0) {
                return CommonResponse.fail("已存在待联系的预约单，无需重复发起。");
            }

            ReserveBaseInfoVO doctorInfo = doctorMapper.getDoctorInfo(cureReserveSubmitRequest.getUcDoctorId());
            if (Boolean.FALSE.equals(doctorFeignPlus.isOpenReserve(doctorInfo.getDoctorId()))) {
                return CommonResponse.fail("医生已关闭复诊预约服务");
            }

            //人数校验 直接返回
            CommonResponse<Void> voidCommonResponse = numberLimit(cureReserveSubmitRequest);
            if (!voidCommonResponse.isSuccess()) {
                log.info("查询医生人数校验：{}", JSON.toJSONString(voidCommonResponse));
                return CommonResponse.success(null);
            }
            //出诊时间校验
            List<Long> longs = generateVisitTime(doctorInfo.getConsultationTime());
            if (!longs.contains(cureReserveSubmitRequest.getReserveDate().getTime())) {
                return CommonResponse.fail("医生出诊时间发生变更，请刷新");
            }

            //创建预约单
            cureReserveOrder = saveReserveForm(cureReserveSubmitRequest);

            if (judgeIsAssistantHelp(UserUtil.getRole())) {
                doctorAssistantMqHandler.generateReserveSchedule(cureReserveOrder);
            }
        } catch (Exception e) {
            log.error("/cure/reserve/submit 提交预约挂号异常，e={}", e);
        } finally {
            redisTemplate.delete(key);
        }
        return CommonResponse.success(cureReserveOrder);
    }

    @Override
    @Transactional
    public CommonResponse<CureReserveOrder> submitNew(CureReserveSubmitRequest cureReserveSubmitRequest) {
        CureReserveOrder cureReserveOrder = null;
        //信息校验
        Ensure.that(cureReserveSubmitRequest.getUcDoctorId()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(cureReserveSubmitRequest.getUcPatientId()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(cureReserveSubmitRequest.getReserveDate()).isNotNull().orThrowBusinessException("请选择就诊时间");

        // 获取医生基本信息  获取患者基本信息
        ReserveBaseInfoVO reserveBaseInfoVO = doctorMapper.getDoctorInfo(cureReserveSubmitRequest.getUcDoctorId());
        Patient patient = selectPatientByUcUserId(cureReserveSubmitRequest.getUcPatientId());
        cureReserveSubmitRequest.setPatientPhone(patient.getPhone());
        cureReserveSubmitRequest.setPatientName(patient.getName());

        String key = String.format(CURE_RESERVE_DOCTOR, cureReserveSubmitRequest.getUcDoctorId());
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "1", 10, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            return CommonResponse.fail("前方拥挤，请稍后再试");
        }

        try {
            ReserveBaseInfoVO doctorInfo = doctorMapper.getDoctorInfo(cureReserveSubmitRequest.getUcDoctorId());
//            if (Boolean.FALSE.equals(doctorFeignPlus.isOpenReserve(doctorInfo.getDoctorId()))) {
//                return CommonResponse.fail("医生已关闭复诊预约服务");
//            }
            // 出诊时间校验
            // 兼容多个坐诊机构 支持传入医院ID
            String consultationTime = doctorInfo.getConsultationTime();
            if (cureReserveSubmitRequest.getHospitalId() != null) {
                // 新逻辑  传医院id则直接查询
                DrOutpatientInfoListDTO dto = new DrOutpatientInfoListDTO().setUcDoctorId(doctorInfo.getUcDoctorId()).setHospitalId(cureReserveSubmitRequest.getHospitalId());
                List<DrOutpatientInfoVO> drOutpatientInfoVOS = doctorFeignPlus.commonListOutpatientInfo(dto);
                if (CollectionUtil.isNotEmpty(drOutpatientInfoVOS)) {
                    DrOutpatientInfoVO drOutpatientInfoVO = drOutpatientInfoVOS.get(0);
                    if (drOutpatientInfoVO.getRegisterFlag() > 0) {
                        return CommonResponse.fail("该坐诊机构已关闭复诊预约服务");
                    }
                    consultationTime = drOutpatientInfoVO.getConsultationTime();
                }
                if (cureReserveSubmitRequest.getHospitalId() == (long) reserveBaseInfoVO.getHospitalId()) {
                    // 医院id=第一执业点医院id时  校验开关
                    CommonResponse<Void> response = numberLimit(cureReserveSubmitRequest);
                    if (!response.isSuccess()) {
                        log.error("医生已关闭线下预约挂号：{}", JSON.toJSONString(response));
                        return CommonResponse.fail(response.getMsg());
                    }
                }
            } else {
                // 兼容老逻辑 不传医院id则从医生信息中取
                cureReserveSubmitRequest.setHospitalId((long) reserveBaseInfoVO.getHospitalId());
                cureReserveSubmitRequest.setHospitalName(reserveBaseInfoVO.getHospitalName());

                // 校验开关
                CommonResponse<Void> response = numberLimit(cureReserveSubmitRequest);
                if (!response.isSuccess()) {
                    log.error("医生已关闭线下预约挂号：{}", JSON.toJSONString(response));
                    return CommonResponse.fail(response.getMsg());
                }
            }

            List<Long> longs = generateVisitTime(consultationTime);
            if (!longs.contains(cureReserveSubmitRequest.getReserveDate().getTime())) {
                return CommonResponse.fail("医生出诊时间发生变更，请刷新");
            }

            //查询是否已存在预约单
            List<CureReserveInfoResponse> cureReserveListAndOrder = getCureReserveListAndOrder(patient.getUcUserId(), cureReserveSubmitRequest.getUcDoctorId(), cureReserveSubmitRequest.getReserveDate());
            log.info("提交预约单-新，查询是否已存在预约单：{}", cureReserveListAndOrder);
            //不存在走正常创建逻辑
            if (CollectionUtils.isNotEmpty(cureReserveListAndOrder)) {
                //存在，先取消预约单
                cancelCureReserveList(cureReserveListAndOrder, UserUtil.getUserId(), UserUtil.getRole(), Boolean.TRUE);
            }
            //创建预约单
            cureReserveOrder = saveReserveFormNew(cureReserveSubmitRequest);

            // 处理创建预约单的埋点
            consultHandler.handleCureReserveActionRecordTrace(cureReserveOrder, cureReserveSubmitRequest.getReserveEntry(), cureReserveSubmitRequest.getModifyReserveDateFlag(),
                    CureReserveActionRecordInfo.ACTION_ADD, null, cureReserveOrder.getCreatedAccountType());


            if (judgeIsAssistantHelp(UserUtil.getRole())) {
                //删除原先的日程
//                doctorAssistantMqHandler.deleteReserveScheduleList(cureReserveListAndOrder.stream().map(CureReserveInfoResponse::getReserveId).collect(Collectors.toList()), UserUtil.getUserId());
                //创建新的日程
                doctorAssistantMqHandler.generateReserveSchedule(cureReserveOrder);
            }

            //预约线下加入陪诊列表
            addOfflineAccompany(cureReserveOrder, Boolean.FALSE, UserUtil.getUserId());

            // 生成【复诊预约】患者待办
            patientBacklogHandler.sendCreateCureReserveBacklogMq(cureReserveOrder.getUcPatientId(), cureReserveOrder.getUcDoctorId(), String.valueOf(cureReserveOrder.getId()), cureReserveOrder.getSimpleDateReserveTime());

            // 生成AI场景注册、主动服务
            createAiScene(cureReserveOrder);

            //不存在待患者确认预约单 结束智能体
            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronizationAdapter() {
                        @Override
                        public void afterCommit() {
                            dealCloseAiFollowupDateUnConfirm(cureReserveSubmitRequest.getUcDoctorId(), cureReserveSubmitRequest.getUcPatientId());
                        }
                    }
            );
        } catch (Exception e) {
            log.error("/cure/reserve/submit 提交预约挂号异常，e={}", e);
        } finally {
            redisTemplate.delete(key);
        }
        return CommonResponse.success(cureReserveOrder);
    }

    private void addOfflineAccompany(CureReserveOrder cureReserveOrder, Boolean isCancel, Long ucUserId) {
        try {
            if (Objects.nonNull(cureReserveOrder)) {
                BdAccompanySaveReq bdAccompanySaveReq = new BdAccompanySaveReq();
                bdAccompanySaveReq.setDoctorId(cureReserveOrder.getDoctorId());
                bdAccompanySaveReq.setVisitTime(cureReserveOrder.getReserveDate());
                bdAccompanySaveReq.setPatientUcUserId(cureReserveOrder.getUcPatientId());
                bdAccompanySaveReq.setOperator(ucUserId);
                bdAccompanySaveReq.setRevisitType(cureReserveOrder.getRevisitType());
                bdAccompanySaveReq.setReserveState(cureReserveOrder.getReserveState());
                bdAccompanySaveReq.setNotNeedReserve(isCancel);
                assistantFeignPlus.confirmVisitDateAddBdAccompany(bdAccompanySaveReq);
            }
        } catch (Exception e) {
            log.error("预约线下加入陪诊列表失败", e);
        }
    }

    private Boolean cancelCureReserveList(List<CureReserveInfoResponse> cureReserveListAndOrder, Long updateBy, Integer updateRole, Boolean completeOrInvalidWorkOrder) {
        log.info("处理已存在的预约单和工单cureReserveListAndOrder：{},updateBy:{},updateRole:{}", cureReserveListAndOrder, updateBy, updateRole);
        //工单模型，取消逻辑
        sendCureReserveWorkOrderChangeCancel(cureReserveListAndOrder, completeOrInvalidWorkOrder, updateBy, updateRole);
        //取消预约单
        doCancelCureReserve(cureReserveListAndOrder, updateBy, updateRole);
        return Boolean.TRUE;
    }

    private void sendCureReserveWorkOrderChangeCancel(List<CureReserveInfoResponse> cureReserveListAndOrder, Boolean completeOrInvalidWorkOrder, Long updateBy, Integer updateRole) {
        for (CureReserveInfoResponse cure : cureReserveListAndOrder) {
            CureReserveChangeMqMsg cureReserveChangeMqMsg = new CureReserveChangeMqMsg();
            cureReserveChangeMqMsg.setChangeType(CureReserveChangeTypeEnum.CANCEL.getCode());
            cureReserveChangeMqMsg.setUcDoctorId(cure.getUcDoctorId());
            cureReserveChangeMqMsg.setUcPatientId(cure.getUcPatientId());
            cureReserveChangeMqMsg.setCureReserveId(cure.getReserveId());
            cureReserveChangeMqMsg.setUserId(updateBy);
            cureReserveChangeMqMsg.setRole(updateRole);
            cureReserveChangeMqMsg.setCompleteOrInvalidWorkOrder(completeOrInvalidWorkOrder);
            log.info("取消预约单发送工单事件：{}", cureReserveChangeMqMsg);
            mqMessageHandler.sendMsg(cureReserveChangeTopic, null, cureReserveChangeMqMsg);
        }
    }

    private void doCancelCureReserve(List<CureReserveInfoResponse> cancelCureReserve, Long updateBy, Integer updateRole) {
        if (CollectionUtils.isEmpty(cancelCureReserve)) {
            return;
        }
        Map<Long, CureReserveInfoResponse> oldCancelCureList = cancelCureReserve.stream().collect(Collectors.toMap(CureReserveInfoResponse::getReserveId, p -> p));
        //取消预约单，修改状态即可
        List<UpdateCureReserveInfoRequest> updateCureReserveInfoRequestList = new ArrayList<>();
        cancelCureReserve.forEach(i -> {
            UpdateCureReserveInfoRequest updateCureReserveInfoRequest = new UpdateCureReserveInfoRequest();
            updateCureReserveInfoRequest.setUpdateReserveId(i.getReserveId());
            updateCureReserveInfoRequest.setReserveState(ReserveStateEnum.CANCELLED.getValue());
            updateCureReserveInfoRequest.setUpdateBy(updateBy);
            updateCureReserveInfoRequestList.add(updateCureReserveInfoRequest);
        });

        // 处理关闭智能体 复诊跟踪和复诊提醒
        aiHandler.doHandleBatchCloseIntelligentFollowupByReserveVO(cancelCureReserve);

        log.info("开始处理已存在的预约单：{}", updateCureReserveInfoRequestList);
        doUpdateCureReserveList(updateCureReserveInfoRequestList);

        //记录日志。没有批量接口只能单个记录
        for (CureReserveInfoResponse cureReserveInfoResponse : cancelCureReserve) {
            CureReserveOrder cureReserveOrder = BeanMapper.map(cureReserveInfoResponse, CureReserveOrder.class);
            cureReserveOrder.setId(cureReserveInfoResponse.getReserveId());
            try {
                logService.pushAppointmentRegisterLog(cureReserveOrder, HealthArchivesActionTypeEnum.CANCEL_APPOINTMENT.getActionType(), updateBy, updateRole);
            } catch (Exception e) {
                log.error("复诊预约服务日志记录失败", e);
            }

            //调用日志服务，存储操作日志
            CureReserveInfoResponse oldReserve = oldCancelCureList.get(cureReserveInfoResponse.getReserveId());
            Map<String, String> contentMaps = new HashMap<>();
            contentMaps.put("operation", "取消预约");
            contentMaps.put("ucUserId", updateBy.toString());
            contentMaps.put("accountType", String.valueOf(updateRole));
            contentMaps.put("oldReserveDateDetail", oldReserve.getReserveDateDetail() != null ? String.valueOf(oldReserve.getReserveDateDetail()) : null);
            contentMaps.put("oldReserveDate", oldReserve.getReserveDate() != null ? String.valueOf(oldReserve.getReserveDate()) : null);
            contentMaps.put("remark", null);
            String name = ucUserFacade.getUserNameByAccountTypeAndUcUserId(updateRole, updateBy).getData();
            BaseMessage msg = getLogBaseMqMsgInstance(logTag, cureReserveOrder.getReserveSn(), name, updateBy.toString(), DateUtil.date(), contentMaps);
            log.info("{}提交预约单，日志存储，发送mq内容:{}", AccountTypeEnum.getByValue(updateRole).getDescription(), msg);
            mqMessageHandler.sendMsg(logTopic, logTag, msg);

//            //如果之前存在医生代办，取消代办RESERVE_CANCEL
//            sendDoctorBacklogMessage(cureReserveOrder, cureReserveOrder.getDoctorId(), AccountTypeEnum.DOCTOR.getValue(),
//                    StringUtils.EMPTY,
//                    BacklogOperationEnum.RESERVE_CANCEL.getValue(),
//                    String.format(BacklogConstant.BACKLOG_CONTENT_TEMPLATE, cureReserveOrder.getPatientName()));
//
//            //如果之前存在BD日程，则取消
//            leTaoService.invalidTaskRemoteByUcDoctorIdAndDate(cureReserveOrder.getUcDoctorId(), cureReserveOrder.getReserveDate(), cureReserveOrder.getUpdateBy(), cureReserveOrder.getReserveDateDetail());

            // 之前生成的【复诊预约】患者待办，需要进行失效
            patientBacklogHandler.sendCompleteOrInvalidPatientBacklogMq(PatientBacklogBusinessTypeEnum.CURE_RESERVE.getValue(),
                    PatientBacklogOperationEnum.EXPIRE_CURE_RESERVE.getValue(), String.valueOf(cureReserveOrder.getId()));

            // 之前生成的【复诊提醒】患者待办，也需要进行失效
            patientBacklogHandler.sendCompleteOrInvalidPatientBacklogMq(PatientBacklogBusinessTypeEnum.CURE_REMIND.getValue(),
                    PatientBacklogOperationEnum.EXPIRE_CURE_REMIND.getValue(), String.valueOf(cureReserveOrder.getId()));
        }
    }

    private CureReserveOrder saveReserveForm(CureReserveSubmitRequest cureReserveSubmitRequest) {
        Integer role = UserUtil.getRole();
        Long ucUserId = UserUtil.getUserId();
        CureReserveOrder cureReserveOrder = BeanUtil.toBean(cureReserveSubmitRequest, CureReserveOrder.class);
        //获取医生基本信息
        ReserveBaseInfoVO reserveBaseInfoVO = doctorMapper.getDoctorInfo(cureReserveSubmitRequest.getUcDoctorId());
        Wrapper<Doctor> doctorWrapper = Wrappers.<Doctor>lambdaQuery().eq(Doctor::getUcUserId, cureReserveSubmitRequest.getUcDoctorId());
        Doctor doctor = doctorMapper.selectOne(doctorWrapper);
        //获取当前用户基本信息
        Patient patient = selectPatientByUcUserId(cureReserveSubmitRequest.getUcPatientId());

        Long sequence = redisTemplate.opsForValue().increment(RedisConstant.SERVICE_PACKAGE_RESERVE_PREFIX, 1);
        log.info("获取自增数成功：{}", sequence);
        //生成订单号并赋值
        cureReserveOrder.setReserveSn(CureReserveOrder.newReserveSn(sequence, CureServiceEnum.REVISIT_REGISTRATION.getBusinessCode()));
        //patientID 默认取ucPatientID
        cureReserveOrder.setPatientId(patient.getId());
        //注意：当前设计 存储的预约患者名字和手机号码  不一定为 当前用户，可能为他人预约
        cureReserveOrder.setMobile(cureReserveSubmitRequest.getPatientPhone());
        cureReserveOrder.setReserveType(CureServiceEnum.REVISIT_REGISTRATION.getBusinessCode());
        if (AccountTypeEnum.isPatient(role)) {
            cureReserveOrder.setReserveState(ReserveStateEnum.TO_BE_CONTACTED.getValue());
        } else {
            cureReserveOrder.setReserveState(ReserveStateEnum.TO_CONSULT.getValue());
            cureReserveOrder.setReserveDateConfirmTime(com.drstrong.health.common.utils.DateUtil.getCurrentDate());
        }

        cureReserveOrder.setDepartment(reserveBaseInfoVO.getDepartmentName());
        cureReserveOrder.setDoctorId(doctor.getId());
        cureReserveOrder.setDoctorName(doctor.getName());
        cureReserveOrder.setAcademicTitle(DoctorAcademicTitleEnum.getDescriptionByValue(doctor.getTitleId()));
        cureReserveOrder.setCreatedBy(UserUtil.getUserId());
        cureReserveOrder.setCreatedAccountType(role);
        cureReserveOrder.setIsDeleted(YesNoEnum.NO.getValue());
        // 生成时默认医生自己操作 没有bd协助
        cureReserveOrder.setHelpType(judgeIsAssistantHelp(role) ? 0 : 1);
        this.saveAndSendWorkOrder(cureReserveOrder, "", CureReserveConstant.SOURCE_TYPE_OFFLINE_REGISTER);

        //服务日志记录
        try {
            logService.pushAppointmentRegisterLog(cureReserveOrder, HealthArchivesActionTypeEnum.CREATE_APPOINTMENT.getActionType(), UserUtil.getUserId(), role);
        } catch (Exception e) {
            log.error("复诊预约服务日志记录失败", e);
        }

        //调用日志服务，存储操作日志
        Map<String, String> contentMaps = new HashMap<>();
        contentMaps.put("operation", String.format(HealthLogConstant.RESERVE_ORDER_CREATE_OPERATION, DateStrUtil.cardDateLogFormat(cureReserveOrder.getReserveDate()), cureReserveOrder.getRevisitType() != null ? RevisitTypeEnum.getValueByCode(cureReserveOrder.getRevisitType()) : RevisitTypeEnum.OFFLINE.getValue()));
        contentMaps.put("ucUserId", UserUtil.getUserId().toString());
        contentMaps.put("accountType", String.valueOf(role));
        contentMaps.put("remark", null);
        String name = ucUserFacade.getUserNameByAccountTypeAndUcUserId(role, ucUserId).getData();
        BaseMessage msg = getLogBaseMqMsgInstance(logTag, cureReserveOrder.getReserveSn(), name, patient.getUcUserId().toString(), DateUtil.date(), contentMaps);
        log.info("{}提交预约单，日志存储，发送mq内容:{}", AccountTypeEnum.getByValue(role).getDescription(), msg);
        mqMessageHandler.sendMsg(logTopic, logTag, msg);

        //TODO 复诊预约优化待定   发起延时工单处理 2h
        DoctorAssistantMqMsg workOrderMqMsg = DoctorAssistantMqMsg.builder().eventId(EventIdConstant.APPOINTMENT_CONTACT)
                .alternateField("")
                .doctorId(cureReserveOrder.getDoctorId())
                .patientId(cureReserveOrder.getPatientId())
                .businessId(cureReserveOrder.getReserveSn()).build();
        mqMessageHandler.sendSelfDefineDelayMsg(_2hNotContacted, null, mqDelayLevelProperties.getReserveNotContacted(), workOrderMqMsg);
        log.info("患者发起预约单，创建两小时延时医助工单：{}", workOrderMqMsg);

        //APP推送
        pushHandler(doctor);

        //消息推送
        dealReserveMessageByOrder(cureReserveOrder, ReserveOperationEnum.INITIATE_APPOINTMENT.getValue());

        // 发送mq处理待办
        sendDoctorBacklog(cureReserveOrder, null, null);
        return cureReserveOrder;
    }

    private CureReserveOrder saveReserveFormNew(CureReserveSubmitRequest cureReserveSubmitRequest) {
        Integer role = UserUtil.getRole();
        Long ucUserId = UserUtil.getUserId();

        List<PatientProfileCommonVO> commonVOList = patientProfileUtil.listPatientProfileCommonBatch(cureReserveSubmitRequest.getUcPatientId(), null);
        PatientProfileCommonVO commonVO = patientProfileUtil.getPatientProfileCommonVO(cureReserveSubmitRequest.getUcPatientId(), cureReserveSubmitRequest.getPatientProfileId(), commonVOList);

        CureReserveOrder cureReserveOrder = BeanUtil.toBean(cureReserveSubmitRequest, CureReserveOrder.class);

        // 赋值就诊人ID
        cureReserveOrder.setPatientProfileId(commonVO != null ? commonVO.getPatientProfileId() : 0L);

        //获取医生基本信息
        ReserveBaseInfoVO reserveBaseInfoVO = doctorMapper.getDoctorInfo(cureReserveSubmitRequest.getUcDoctorId());
        Wrapper<Doctor> doctorWrapper = Wrappers.<Doctor>lambdaQuery().eq(Doctor::getUcUserId, cureReserveSubmitRequest.getUcDoctorId());
        Doctor doctor = doctorMapper.selectOne(doctorWrapper);
        //获取当前用户基本信息
        Patient patient = selectPatientByUcUserId(cureReserveSubmitRequest.getUcPatientId());

        // 保存线下复诊预约挂号记录
        buildAndSaveOfflineRegister(cureReserveSubmitRequest, role, cureReserveOrder, reserveBaseInfoVO, doctor, patient);

        //服务日志记录
        try {
            logService.pushAppointmentRegisterLog(cureReserveOrder, HealthArchivesActionTypeEnum.CREATE_APPOINTMENT.getActionType(), UserUtil.getUserId(), role);
        } catch (Exception e) {
            log.error("复诊预约服务日志记录失败", e);
        }

        //调用日志服务，存储操作日志
        Map<String, String> contentMaps = new HashMap<>();
        contentMaps.put("operation", String.format(HealthLogConstant.RESERVE_ORDER_CREATE_OPERATION, DateStrUtil.cardDateLogFormat(cureReserveOrder.getReserveDate()), cureReserveOrder.getRevisitType() != null ? RevisitTypeEnum.getValueByCode(cureReserveOrder.getRevisitType()) : RevisitTypeEnum.OFFLINE.getValue()));
        contentMaps.put("ucUserId", UserUtil.getUserId().toString());
        contentMaps.put("accountType", String.valueOf(role));
        //remark修改
        String remark = buildHealthLogRemark(CureHealthLogRemarkSourceEnum.CREATE_CURE.getCode(), YesNoEnum.YES.getValue(), cureReserveOrder.getReserveType(), CureReserveConstant.SOURCE_TYPE_OFFLINE_RECORD, null, null, null);
        contentMaps.put("remark", remark);
        String name = ucUserFacade.getUserNameByAccountTypeAndUcUserId(role, ucUserId).getData();
        BaseMessage msg = getLogBaseMqMsgInstance(logTag, cureReserveOrder.getReserveSn(), name, patient.getUcUserId().toString(), DateUtil.date(), contentMaps);
        log.info("{}提交预约单，日志存储，发送mq内容:{}", AccountTypeEnum.getByValue(role).getDescription(), msg);
        mqMessageHandler.sendMsg(logTopic, logTag, msg);

//        DoctorAssistantMqMsg workOrderMqMsg = DoctorAssistantMqMsg.builder().eventId(EventIdConstant.APPOINTMENT_CONTACT)
//                .alternateField("")
//                .doctorId(cureReserveOrder.getDoctorId())
//                .patientId(cureReserveOrder.getPatientId())
//                .businessId(cureReserveOrder.getReserveSn()).build();
//        mqMessageHandler.sendSelfDefineDelayMsg(_2hNotContacted, null, mqDelayLevelProperties.getReserveNotContacted(), workOrderMqMsg);
//        log.info("患者发起预约单，创建两小时延时医助工单：{}", workOrderMqMsg);

        //APP推送
        pushHandler(doctor);

        //消息推送
        dealReserveMessageByOrder(cureReserveOrder, ReserveOperationEnum.RESERVE_OFFLINE_REGISTER.getValue());

        // 发送mq处理待办
//        sendDoctorBacklog(cureReserveOrder, null, null);

        if (AccountTypeEnum.isDoctorAssistant(role) || AccountTypeEnum.isPatient(role)) {
            // 发送mq审核有效扫码
            sendEffectiveScanAuditMQ(cureReserveOrder);
        }
        return cureReserveOrder;
    }

    private void buildAndSaveOfflineRegister(CureReserveSubmitRequest cureReserveSubmitRequest, Integer role, CureReserveOrder cureReserveOrder, ReserveBaseInfoVO reserveBaseInfoVO, Doctor doctor, Patient patient) {
        Long sequence = redisTemplate.opsForValue().increment(RedisConstant.SERVICE_PACKAGE_RESERVE_PREFIX, 1);
        log.info("获取自增数成功：{}", sequence);
        //生成订单号并赋值
        cureReserveOrder.setReserveSn(CureReserveOrder.newReserveSn(sequence, CureServiceEnum.REVISIT_REGISTRATION.getBusinessCode()));
        //patientID 默认取ucPatientID
        cureReserveOrder.setPatientId(patient.getId());
        //注意：当前设计 存储的预约患者名字和手机号码  不一定为 当前用户，可能为他人预约
        cureReserveOrder.setMobile(cureReserveSubmitRequest.getPatientPhone());
        cureReserveOrder.setReserveType(CureServiceEnum.REVISIT_REGISTRATION.getBusinessCode());
        cureReserveOrder.dealCreateParamByRole(role);
        cureReserveOrder.setHelpType(judgeIsAssistantHelp(role) ? 0 : 1);

        cureReserveOrder.setReserveState((AccountTypeEnum.isPatient(role) || AccountTypeEnum.isDoctorAssistant(role)) ? ReserveStateEnum.TO_CONSULT.getValue() : ReserveStateEnum.MODIFY.getValue());
        cureReserveOrder.setDoctorConfirmType(CureReserveConstant.CONFIRM_TYPE_AGREE);
        cureReserveOrder.setPatientConfirmType((AccountTypeEnum.isPatient(role) || AccountTypeEnum.isDoctorAssistant(role)) ? CureReserveConstant.CONFIRM_TYPE_AGREE : CureReserveConstant.CONFIRM_TYPE_TODO);

        // 补充设置默认值
        cureReserveOrder.setRevisitType(CureReserveConstant.REVISIT_TYPE_OFFLINE);
        // cureReserveOrder.setBusinessSourceType(CureReserveConstant.SOURCE_TYPE_OFFLINE_REGISTER);
        cureReserveOrder.setReserveDateDetail(DateStrUtil.transDateDetail(cureReserveOrder.getReserveDate()));

        cureReserveOrder.setDepartment(reserveBaseInfoVO.getDepartmentName());
        cureReserveOrder.setDoctorId(doctor.getId());
        cureReserveOrder.setDoctorName(doctor.getName());
        cureReserveOrder.setAcademicTitle(DoctorAcademicTitleEnum.getDescriptionByValue(doctor.getTitleId()));
        cureReserveOrder.setCreatedBy(UserUtil.getUserId());
        cureReserveOrder.setCreatedAccountType(role);
        cureReserveOrder.setIsDeleted(YesNoEnum.NO.getValue());
        //复诊时期确认时间
        if (ObjectUtil.isNotNull(cureReserveOrder.getReserveState()) && ObjectUtil.equal(cureReserveOrder.getReserveState(), ReserveStateEnum.TO_CONSULT.getValue())) {
            cureReserveOrder.setReserveDateConfirmTime(com.drstrong.health.common.utils.DateUtil.getCurrentDate());
        }
        this.saveAndSendWorkOrder(cureReserveOrder, "", CureReserveConstant.SOURCE_TYPE_OFFLINE_REGISTER);
    }


    /**
     * 创建预约单
     * 发送预约单完成事件
     *
     * @param cureReserveOrder
     */
    private void saveAndSendWorkOrder(CureReserveOrder cureReserveOrder, String businessId, Integer businessType) {
        log.info("CureReserveOrderServiceImpl[]saveAndSendWorkOrder[]cureReserveOrder:{} businessId:{} businessType:{}", cureReserveOrder, businessId, businessType);
        this.save(cureReserveOrder);

        // 同时保存新表
        ReserveSourceRelation relation = new ReserveSourceRelation();
        relation.setReserveId(cureReserveOrder.getId())
                .setReserveSn(cureReserveOrder.getReserveSn())
                .setBusinessType(businessType)
                .setCreatedBy(cureReserveOrder.getCreatedBy() != null ? cureReserveOrder.getCreatedBy().toString() : "")
                .setBusinessId(businessId);
        reserveSourceRelationService.save(relation);

        try {
            BizCompleteWorkOrderMqMsg bizCompleteWorkOrderMqMsg = new BizCompleteWorkOrderMqMsg();
            bizCompleteWorkOrderMqMsg.setEventName("bizCompleteEvent");
            //WorkOrderBusinessType # REMINDER(6, "复诊提醒工单")
            bizCompleteWorkOrderMqMsg.setWorkOrderBusinessType(6);
            //WorkOrderType # BD_REPLY(1001, "回复工单", 1001, "医助系统工单ID")
            bizCompleteWorkOrderMqMsg.setWorkOrderType(1001);
            bizCompleteWorkOrderMqMsg.setCompleteType(CommonCompleteWorkOrderMqMsg.REMINDER_BC_COMPLETE_TYPE_$_CREATE_ORDER_REGISTER);
            bizCompleteWorkOrderMqMsg.setUcPatientId(cureReserveOrder.getUcPatientId());
            bizCompleteWorkOrderMqMsg.setUcDoctorId(cureReserveOrder.getUcDoctorId());
            mqMessageHandler.sendMsg(doctorAssistantTopic, workOrderBizCompleteTag, bizCompleteWorkOrderMqMsg);
        } catch (Exception e) {
            log.info("发送预约单完成复诊提醒工单失败!cureConsultId{}", cureReserveOrder.getId());
            e.printStackTrace();
        }
    }


    private void sendDoctorBacklog(CureReserveOrder cureReserveOrder, Long userId, Integer role) {
        log.info("ReversedConfirmMessageServiceImpl[]sendDoctorBacklog[]sendBackLog[]start[]cureReserveOrder:{} userId：{} role：{}", cureReserveOrder, userId, role);
        CommonResponse<String> response = imServicePlus.getGroupId(cureReserveOrder.getUcDoctorId(), cureReserveOrder.getUcPatientId());
        log.info("ReversedConfirmMessageServiceImpl[]sendDoctorBacklog[]getGroup[]response:{}", response);
        if (!response.isSuccess()) {
            log.error("ReversedConfirmMessageServiceImpl[]sendDoctorBacklog[]getGroup[]fail[]UcDoctorId:{} UcPatientId:{}", cureReserveOrder.getUcDoctorId(), cureReserveOrder.getUcPatientId());
            throw new BusinessException("获取群组失败");
        }
        if (userId == null) {
            userId = UserUtil.getUserId();
        }
        if (role == null) {
            role = UserUtil.getRole();
        }
        BacklogMqMsg message = getReserveCommonBacklogMsg(cureReserveOrder, AccountTypeEnum.getUserTypeByAccountType(role).getValue(), userId);
        Date expiredTime = getBacklogExpiredTime(cureReserveOrder.getReserveDate(), BacklogConstant.BACKLOG_BUSINESS_STATUS_TO_CONFIRM);
        message.setExpiredTime(expiredTime)
                .setRemindTime(expiredTime)
                .setBusinessStatus(BacklogConstant.BACKLOG_BUSINESS_STATUS_TO_CONFIRM);
        if (AccountTypeEnum.isPatient(role) || AccountTypeEnum.isAssistant(role)) {
            log.info("ReversedConfirmMessageServiceImpl[]sendDoctorBacklog[]sendBackLog[]RESERVE_SUCCESS");
            message.setBacklogTitle(BacklogConstant.BACKLOG_TITLE_TO_CONFIRM);
            message.setBacklogOperation(BacklogOperationEnum.RESERVE_SUCCESS.getValue());
        } else {
            log.info("ReversedConfirmMessageServiceImpl[]sendDoctorBacklog[]sendBackLog[]RESERVE_CONFIRM");
            message.setBacklogTitle(BacklogConstant.BACKLOG_TITLE_TO_CONSULT);
            message.setBacklogOperation(BacklogOperationEnum.RESERVE_CONFIRM.getValue());
        }
        message.setRemark(response.getData());
        log.info("ReversedConfirmMessageServiceImpl[]sendDoctorBacklog[]sendBackLog[]message:{}", message);
        doctorAssistantMqHandler.sendDoctorBacklogMqMsg(message);
    }

    /**
     * 推送APP
     */
    private void pushHandler(Doctor doctor) {
        try {
            //获取医生对应BD
            BsUserInfoEntity bsUserInfoEntity = bsUserInfoMapper.findBdByDoctor(doctor.getId());
            if (bsUserInfoEntity == null) {
                return;
            }
            String params = "userId=%s&pushMessage=%s&userType=%s";
            String trueParams = String.format(params, bsUserInfoEntity.getId(), "您有一条预约单待处理", "a");
            String result = HttpClientUtil.sendHttpPost(warningPushUrl, trueParams);
            log.info("推送预约单提交结果:{}", result);
        } catch (Exception e) {
            log.error("pushHandler error : {}", e);
        }
    }

    /**
     * 获取mq消息实体
     */
    public BaseMessage getLogBaseMqMsgInstance(String logTag, String reserveSn, String createdBy, String createdById, Date createdAt, Map<String, String> contentMaps) {
        BaseMessage baseMessage = new BaseMessage();
        HealthLog healthLog = HealthLog.builder()
                .source(HealthLogConstant.REGISTRATION_OPERATION)
                .tag(logTag)
                .businessId(reserveSn)
                .createdBy(createdBy)
                .createdById(createdById)
                .createdAt(createdAt)
                .contentMaps(contentMaps)
                .build();
        String content = JSONUtil.toJsonStr(healthLog);
        baseMessage.setContent(content);
        baseMessage.setMessageId(IdWorker.get32UUID());
        return baseMessage;
    }


    /**
     * 验证真实姓名合法性[汉字，字母]
     **/
    private boolean valRealName(String name) {
        String regex = "^[\\u4E00-\\u9FA5A-Za-z•·]+$";
        return name.matches(regex);
    }

    /**
     * 验证手机号合法性
     **/
    private boolean valRealPhone(String phone) {
        String regex = PatternPool.MOBILE.pattern();
        return phone.matches(regex);
    }

    /**
     * 日期转换
     */
    private String dateConversion(Date reserveDate) {
        int hour = DateUtil.hour(reserveDate, true);
        String str = DateUtil.format(reserveDate, "yyyy年MM月dd日 ");
        switch (hour) {
            case 8:
                str += "上午";
                break;
            case 13:
                str += "下午";
                break;
            case 14:
                str += "下午";
                break;
            case 22:
                str += "晚上";
                break;
            default:
                break;
        }
        return str;
    }

    public List<CureReserveLogs> buildLogs(Result<List<HealthLogVO>> data) {
        Integer identityType;
        try {
            identityType = UserUtil.getIdentityType();
        } catch (Exception e) {
            log.info("获取身份报错", e);
            identityType = UserTypeEnum.ASSISTANT.getValue();
        }

        List<CureReserveLogs> operationLog = new ArrayList<>();
        if (data.isSuccess()) {
            for (HealthLogVO healthLogVO : data.getData()) {
                //获取操作内容
                CureReserveLogs cureReserveLogs = new CureReserveLogs();
                String operation = healthLogVO.getContentMaps().get("operation");
                //获取操作备注
                cureReserveLogs.setRemark(healthLogVO.getContentMaps().get("remark"));
                //患者端过滤
                try {
                    if (UserTypeEnum.isPatient(identityType)) {
                        log.info("患者身份:{}", identityType);
                        log.info("操作内容:{} 备注:{}", operation, healthLogVO.getContentMaps().get("remark"));
                        //修改时间、确认就诊、确认未就诊 这三条患者端过滤
                        Boolean flag = false;
                        for (String content : OPERATE_CONTENT) {
                            if (operation.contains(content)) {
                                log.info("取消日志展示:{}", operation);
                                flag = true;
                            }
                        }
                        if (flag) {
                            continue;
                        }
                        //取消预约时选择的原因患者端是不展示的
                        if (operation.contains("取消预约")) {
                            cureReserveLogs.setRemark(null);
                        }
                    }
                } catch (Exception e) {
                    log.info("cms 调用预约详情,无法获取用户信息");
                }
                cureReserveLogs.setContent(operation);
                if (healthLogVO.getContentMaps().get("accountType") != null) {
                    cureReserveLogs.setAccountType(buildAccountType(identityType, healthLogVO));
                }

                cureReserveLogs.setOperatedAt(DateUtil.format(DateUtil.parse(healthLogVO.getCreatedAt()), "yyyy年MM月dd日 HH:mm:ss"));
                cureReserveLogs.setOperatedByName(healthLogVO.getCreatedBy());

                operationLog.add(cureReserveLogs);
            }
        }
        return operationLog;
    }

    private String buildAccountType(Integer identityType, HealthLogVO healthLogVO) {
        String accountTypeStr = "";
        // 如果是医生端，BD/健管日志统一展示为 医助
        if (UserTypeEnum.isDoctor(identityType) && Boolean.TRUE.equals((AccountTypeEnum.isAssistantType(Integer.valueOf(healthLogVO.getContentMaps().get("accountType")))))) {
            return "医助";
        }

        // 如果是BD/健管端日志中操作角色分开展示（AccountTypeEnum中健管角色显示为医生助手，这里需要特殊处理）
        if ((UserTypeEnum.isAssistant(identityType) || UserTypeEnum.isDoctorAssistant(identityType))
                && (AccountTypeEnum.isDoctorAssistant(Integer.valueOf(healthLogVO.getContentMaps().get("accountType"))))) {
            return "健管";
        }

        accountTypeStr = AccountTypeEnum.getByValue(Integer.valueOf(healthLogVO.getContentMaps().get("accountType"))).getDescription();

        return accountTypeStr;
    }

    @Override
    public List<DoctorVO> validDoctorList(Long ucPatientId) {
        List<DoctorVO> list = doctorMapper.validDoctorList(ucPatientId);
        if (CollectionUtils.isEmpty(list)) {
            return Lists.newArrayList();
        }
        log.info("初始化数据:list{}", list);
        //远程校验是否合作医院及 开启预约挂号开关
        List<HospitalIdInfoRequest> hospitalIdInfoRequests = new ArrayList<>(list.size());
        for (DoctorVO doctorVO : list) {
            if (doctorVO.getDepartmentId() == null || doctorVO.getHospitalId() == null) {
                continue;
            }
            HospitalIdInfoRequest hospitalIdInfoRequest = new HospitalIdInfoRequest();
            hospitalIdInfoRequest.setHospitalId(Long.valueOf(doctorVO.getHospitalId()));
            hospitalIdInfoRequest.setDepartmentId(Long.valueOf(doctorVO.getDepartmentId()));
            hospitalIdInfoRequests.add(hospitalIdInfoRequest);
        }
        //空集合返回
        if (CollectionUtils.isEmpty(hospitalIdInfoRequests)) {
            return Lists.newArrayList();
        }
        log.info("开始调用远程接口调用:{}", hospitalIdInfoRequests);
        Result<List<CheckStartReserveBO>> listResult = cooperationHospitalRemoteApi.listCheckStartReserve(hospitalIdInfoRequests);
        log.info("校验远程接口调用结果:{}", listResult);
        checkCooper(listResult, list);
        //去重 distinct无法使用
        if (CollectionUtils.isNotEmpty(list)) {
            list = list.stream()
                    .filter(distinctByKeys(DoctorVO::getId, DoctorVO::getName))
                    .filter(e -> e.getRegisterFlag() == 0)
                    .collect(Collectors.toList());
            list.forEach(e -> e.setHeadUrl(doctorUrl + e.getHeadUrl()));
        }
        return list;
    }

    /**
     * 校验合作医院是否开启 预约挂号
     *
     * @param listResult
     * @param list
     */
    private void checkCooper(Result<List<CheckStartReserveBO>> listResult, List<DoctorVO> list) {
        if (listResult.isSuccess()) {
            //获取数据源
            List<CheckStartReserveBO> reserveBOS = listResult.getData();
            if (CollectionUtils.isNotEmpty(reserveBOS)) {
                //双重for 循环
                for (CheckStartReserveBO reserveBO : reserveBOS) {
                    for (DoctorVO doctorVO : list) {
                        //处理测试环境为空的老数据
                        if (doctorVO.getHospitalId() == null || doctorVO.getDepartmentId() == null) {
                            continue;
                        }
                        //匹配 医院和科室id  必须转换类型Long 保持一致
                        Long hospitalId = Long.valueOf(doctorVO.getHospitalId());
                        Long departmentId = Long.valueOf(doctorVO.getDepartmentId());
                        if (reserveBO.getHospitalId().equals(hospitalId) && reserveBO.getDepartmentId().equals(departmentId)) {
                            //是合作医院
                            if (reserveBO.getCooperativeFlag() != null && reserveBO.getCooperativeFlag()) {
                                //获取预约挂号开关  不为空且为true
                                doctorVO.setRegisterFlag(reserveBO.getStartReserve() != null && reserveBO.getStartReserve() ? 0 : 1);
                            }
                        }
                    }
                }
            }

        } else {
            log.error("调用远程合作医院接口失败， e={}", listResult.getMsg());
        }
    }


    /**
     * @param keyExtractors
     * @param <T>
     * @return
     */
    private static <T> Predicate<T> distinctByKeys(Function<? super T, ?>... keyExtractors) {
        final Map<List<?>, Boolean> seen = new ConcurrentHashMap<>();

        return t ->
        {
            final List<?> keys = Arrays.stream(keyExtractors)
                    .map(ke -> ke.apply(t))
                    .collect(Collectors.toList());
            return seen.putIfAbsent(keys, Boolean.TRUE) == null;
        };
    }


    /**
     * 获取就诊时间
     */
    private List<Long> generateVisitTime(String consultationTime) {
        List<Long> visitTime = new ArrayList<>();
        //根据就诊时间判断是否出诊
        LocalDateTime localDateTime = LocalDateTime.now();
        JSONObject jsonObject = JSONUtil.parseObj(consultationTime);
        //暂定上午为每日8点,下午为每日14点
        LocalDateTime morning = LocalDateTime.of(localDateTime.getYear(), localDateTime.getMonthValue(), localDateTime.getDayOfMonth(), RegistrationConstant.MORNING_TIME, 0);
        LocalDateTime afternoon = LocalDateTime.of(localDateTime.getYear(), localDateTime.getMonthValue(), localDateTime.getDayOfMonth(), RegistrationConstant.AFTERNOON_TIME, 0);
        LocalDateTime evening = LocalDateTime.of(localDateTime.getYear(), localDateTime.getMonthValue(), localDateTime.getDayOfMonth(), RegistrationConstant.EVENING_TIME, 0);
        int day;
        for (day = 0; day <= RegistrationConstant.TIME_FRAME; day++) {
            LocalDateTime nextMorning = morning.plusDays(day);
            LocalDateTime nextAfternoon = afternoon.plusDays(day);
            LocalDateTime nextEvening = evening.plusDays(day);
            JSONArray objects = JSONUtil.parseArray(jsonObject.get(nextMorning.getDayOfWeek().getValue() + ""));
            if (objects.get(0).equals(1)) {
                visitTime.add(Date.from(nextMorning.atZone(ZoneId.systemDefault()).toInstant()).getTime());
            }
            if (objects.get(1).equals(1)) {
                visitTime.add(Date.from(nextAfternoon.atZone(ZoneId.systemDefault()).toInstant()).getTime());
            }
            if (objects.get(2).equals(1)) {
                visitTime.add(Date.from(nextEvening.atZone(ZoneId.systemDefault()).toInstant()).getTime());
            }
        }
        return visitTime;
    }

    private QueryWrapper<CureReserveOrder> buildEntityWrapper(CureReserveOrderRequest cureReserveOrderRequest) {
        QueryWrapper<CureReserveOrder> entityWrapper = new QueryWrapper<>();
        String reserveSn = cureReserveOrderRequest.getReserveSn();
        entityWrapper.eq(StringUtils.isNotBlank(reserveSn), "reserve_sn", reserveSn);
        Long ucPatientId = cureReserveOrderRequest.getUcPatientId();
        entityWrapper.eq(ObjectUtils.isNotNull(ucPatientId), "uc_patient_id", ucPatientId);
        Long patientId = cureReserveOrderRequest.getPatientId();
        entityWrapper.eq(ObjectUtils.isNotNull(patientId), "patient_id", patientId);
        Long ucDoctorId = cureReserveOrderRequest.getUcDoctorId();
        entityWrapper.like(ObjectUtils.isNotNull(ucDoctorId), "uc_doctor_id", ucDoctorId);
        String patientName = cureReserveOrderRequest.getPatientName();
        entityWrapper.like(StringUtils.isNotBlank(patientName), "patient_name", patientName);
        String doctorName = cureReserveOrderRequest.getDoctorName();
        entityWrapper.like(StringUtils.isNotBlank(doctorName), "doctor_name", doctorName);
        Integer reserveType = cureReserveOrderRequest.getReserveType();
        entityWrapper.eq(ObjectUtils.isNotEmpty(reserveType), "reserve_type", reserveType);
        List<Integer> reserveTypes = cureReserveOrderRequest.getReserveTypes();
        entityWrapper.in(CollectionUtil.isNotEmpty(reserveTypes), "reserve_type", reserveTypes);
        Integer reserveState = cureReserveOrderRequest.getReserveState();
        entityWrapper.eq(ObjectUtils.isNotEmpty(reserveState), "reserve_state", reserveState);
        Date reserveDateFrom = cureReserveOrderRequest.getReserveDate();
        if (reserveDateFrom != null) {
            entityWrapper.between("reserve_date", reserveDateFrom, getDay(reserveDateFrom, 1));
        }
        Date createdAtFrom = cureReserveOrderRequest.getCreatedAtFrom();
        entityWrapper.ge(ObjectUtils.isNotEmpty(createdAtFrom), "created_at", createdAtFrom);
        Date createdAtTo = cureReserveOrderRequest.getCreatedAtTo();
        if (createdAtTo != null) {
            entityWrapper.le(ObjectUtils.isNotEmpty(createdAtTo), "created_at", getDay(createdAtTo, 1));
        }
        entityWrapper.eq(Objects.nonNull(cureReserveOrderRequest.getDoctorId()), "doctor_id", cureReserveOrderRequest.getDoctorId());
        entityWrapper.eq(Objects.nonNull(cureReserveOrderRequest.getHospitalId()), "hospital_id", cureReserveOrderRequest.getHospitalId());
        entityWrapper.eq(Objects.nonNull(cureReserveOrderRequest.getPartnerHospitalDepartmentId()), "partner_hospital_department_id", cureReserveOrderRequest.getPartnerHospitalDepartmentId());
        if (CollUtil.isNotEmpty(cureReserveOrderRequest.getReserveStates())) {
            entityWrapper.in("reserve_state", cureReserveOrderRequest.getReserveStates());
        }
        if (cureReserveOrderRequest.getReserveStartDate() != null) {
            entityWrapper.ge("reserve_date", cureReserveOrderRequest.getReserveStartDate());
        }
        if (cureReserveOrderRequest.getReserveEndDate() != null) {
            entityWrapper.le("reserve_date", getDay(cureReserveOrderRequest.getReserveEndDate(), 1));
        }

        if (CollectionUtil.isNotEmpty(cureReserveOrderRequest.getPatientProfileIds())) {
            entityWrapper.in("patient_profile_id", cureReserveOrderRequest.getPatientProfileIds());
        }

        entityWrapper.orderBy(true, false, "id");
        return entityWrapper;
    }

    private QueryWrapper<CureReserveOrder> buildEntityNewWrapper(CureReserveOrderNewRequest request) {
        return buildEntityNewWrapper(request, request.getPatientProfileId());
    }

    private QueryWrapper<CureReserveOrder> buildEntityNewWrapper(CureReserveOrderNewRequest request, Long patientProfileId) {
        QueryWrapper<CureReserveOrder> entityWrapper = new QueryWrapper<>();

        if (!StringUtils.isEmpty(request.getPatientProfileSearchKey())) {
            log.info("根据搜素字段,patientProfileSearchKey={}",request.getPatientProfileSearchKey());
            // 根据搜素字段查询就诊人ID
            PatientProfileSearchDTO dto = new PatientProfileSearchDTO();
            dto.setPatientProfileSearchKey(request.getPatientProfileSearchKey())
                    .setUcDoctorId(request.getUcDoctorId())
                    .setUcPatientId(request.getUcPatientId());
            List<Long> ids = patientFeignPlus.searchPatientProfileIds(dto);
            log.info("根据搜素字段查询就诊人ID,ids={}",ids);
            if (CollUtil.isEmpty(ids)) {
                return null;
            }
            //再设置查询语句
            entityWrapper.in(CollUtil.isNotEmpty(ids), "patient_profile_id", ids);
        }

        entityWrapper.eq(patientProfileId != null, "patient_profile_id", patientProfileId);

        String reserveSn = request.getReserveSn();
        entityWrapper.eq(StringUtils.isNotBlank(reserveSn), "reserve_sn", reserveSn);
        Long ucPatientId = request.getUcPatientId();
        entityWrapper.eq(ObjectUtils.isNotNull(ucPatientId), "uc_patient_id", ucPatientId);
        Long patientId = request.getPatientId();
        entityWrapper.eq(patientId != null, "patient_id", patientId);
        Long ucDoctorId = request.getUcDoctorId();
        entityWrapper.eq(ObjectUtils.isNotNull(ucDoctorId), "uc_doctor_id", ucDoctorId);
        List<Long> ucDoctorIdList = request.getUcDoctorIdList();
        entityWrapper.in(CollUtil.isNotEmpty(ucDoctorIdList), "uc_doctor_id", ucDoctorIdList);
        String patientName = request.getPatientName();
        entityWrapper.like(StringUtils.isNotBlank(patientName), "patient_name", patientName);
        String doctorName = request.getDoctorName();
        entityWrapper.like(StringUtils.isNotBlank(doctorName), "doctor_name", doctorName);
        Integer reserveType = request.getReserveType();
        entityWrapper.eq(ObjectUtils.isNotEmpty(reserveType), "reserve_type", reserveType);
        Integer reserveState = request.getReserveState();
        entityWrapper.eq(ObjectUtils.isNotEmpty(reserveState), "reserve_state", reserveState);
        List<Integer> reserveStateList = request.getReserveStateList();
        entityWrapper.in(ObjectUtils.isNotEmpty(reserveStateList), "reserve_state", reserveStateList);
        Date reserveDateFrom = request.getReserveDate();
        if (reserveDateFrom != null) {
            entityWrapper.ge("reserve_date", reserveDateFrom);
            entityWrapper.lt("reserve_date", getDay(reserveDateFrom, 1));
        }
        Date createdAtFrom = request.getCreatedAtFrom();
        entityWrapper.ge(ObjectUtils.isNotEmpty(createdAtFrom), "created_at", createdAtFrom);
        Date createdAtTo = request.getCreatedAtTo();
        if (createdAtTo != null) {
            entityWrapper.le(ObjectUtils.isNotEmpty(createdAtTo), "created_at", getDay(createdAtTo, 1));
        }

        Date reserveDateMin = request.getReserveDateMin();
        Date reserveDateMax = request.getReserveDateMax();
        if (reserveDateMin != null) {
            entityWrapper.ge("reserve_date", reserveDateMin);
        }
        if (reserveDateMax != null) {
            entityWrapper.lt("reserve_date", getDay(reserveDateMax, 1));
        }

        Integer revisitType = request.getRevisitType();
        entityWrapper.eq(ObjectUtils.isNotEmpty(revisitType), "revisit_type", revisitType);

        if (request.isReserveDateReserveDescFlag()) {
            entityWrapper.orderByDesc("reserve_date");
        } else if (request.isReserveDateReserveAscFlag()) {
            entityWrapper.orderByAsc("reserve_date");
            entityWrapper.orderByDesc("revisit_type");
        } else {
            entityWrapper.orderBy(true, false, "id");
        }
        return entityWrapper;
    }

    public static Date getDay(Date date, Integer days) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DAY_OF_MONTH, days);
        date = calendar.getTime();
        return date;
    }

    @Override
    @Transactional
    public CommonResponse<UpdateResultVO> updateCureReserveStatus(CureReserveStatusChangeRequest changeRequest) {
        UpdateResultVO vo = new UpdateResultVO();
        // 加锁控制并发 防止医生和销售同时处理  简单起见 所有操作都加锁
        String key = RedisKeyGenerator.genCureReserveChangeKey(changeRequest.getReserveId());
        // 不存在时赋值 value 并设置过期时间  如果成功，则继续  如果不成功，说明有正在执行的操作
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "DEALING", 10, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.error("当前正在并发处理中，请稍后再试, redisKey={}", key);
            throw new BusinessException("当前正在并发处理中，请稍后再试");
        }

        try {
            // 校验身份 及操作权限  医生都可以操作
            CureReserveOrder reserve = checkUpdateCureReserve(changeRequest.getUcDoctorId()
                    , changeRequest.getErpId(), changeRequest.getReserveId());


            if (null != changeRequest.getOriginalReserveState() && !changeRequest.getOriginalReserveState().equals(reserve.getReserveState())) {
                throw new BusinessException(ResultStatus.BUSINESS_ERROR.getCode(), "复诊预约单发生变化，刷新中");
            }
            // 区分类型开始分别处理
            ReserveOperationEnum operation = ReserveOperationEnum.getReserveOperationEnum(changeRequest.getOperatorType());
            AssertUtils.notNull(operation, "操作类型不支持：operatorType=" + changeRequest.getOperatorType());
            changeRequest.setIdentityType(UserTypeEnum.getByValue(UserUtil.getIdentityType()));
            changeRequest.setUcUserId(UserUtil.getUserId());
            changeRequest.setRole(UserUtil.getRole());

            switch (operation) {
                // 操作类型: 1: 确认预约单  2: 取消预约单  3: 确认未就诊  4: 确认已就诊  5: 无需开方  6: 开具处方
                case RESERVE_CONFIRM:
                    handleConfirmReserve(changeRequest, reserve, operation);
                    sendOrderRegisterInvalidEvent(reserve);
                    addDetail(reserve);
                    break;
                case RESERVE_CANCEL:
                    handlerCancelReserve(changeRequest, reserve, operation);
                    sendOrderRegisterInvalidEvent(reserve);
                    break;
                case RESERVE_NOT_CONSULT:
                    handleUnConsult(changeRequest, reserve, operation);
                    break;
                case RESERVE_CONSULT:
                    handleConsult(changeRequest, reserve, operation);
                    break;
                case RESERVE_NOT_PRESCRIBE:
                    handleUnPrescribe(changeRequest, reserve, operation);
                    break;
                case RESERVE_PRESCRIBE:
                    handlePrescribe(changeRequest, reserve, operation);
                    // 此时新增返回groupId字段
                    CommonResponse<String> response = imServiceApi.getGroupIdByOwnerAndPatientId(reserve.getUcDoctorId(), reserve.getUcPatientId());
                    vo.setGroupId(response.getData());
                    break;
                case RESERVE_MODIFY_TIME:
                    handleModifyTime(changeRequest, reserve, operation);
                    break;
                default:
                    throw new BusinessException("操作类型不支持：operatorType=" + changeRequest.getOperatorType());
            }
        } finally {
            redisTemplate.delete(key);
        }

        return CommonResponse.success(vo);
    }

    private void handleModifyTime(CureReserveStatusChangeRequest changeRequest, CureReserveOrder reserve, ReserveOperationEnum operation) {
        Ensure.that(changeRequest).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(changeRequest.getReserveDate()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        // 除了患者都可以修改时间
        AssertUtils.notTrue(AccountTypeEnum.isPatient(changeRequest.getRole()), "您无权限进行该操作");

        if (!Arrays.asList(ReserveStateEnum.TO_BE_CONTACTED.getValue(), ReserveStateEnum.MODIFY.getValue()).contains(reserve.getReserveState())) {
            throw new BusinessException("该状态不允许修改时间");
        }

        // 状态变更 + 变更时间
        if (AccountTypeEnum.isDoctor(changeRequest.getRole())) {
            this.cureReserveStatusChange(reserve.getId(), null, ReserveStateEnum.MODIFY,
                    changeRequest.getRole(), changeRequest.getUcUserId(), null, null, null, changeRequest.getReserveDate());
        } else if (AccountTypeEnum.isAssistant(changeRequest.getRole())) {
            this.cureReserveStatusChange(reserve.getId(), null, ReserveStateEnum.TO_CONSULT,
                    changeRequest.getRole(), changeRequest.getUcUserId(), null, null, null, changeRequest.getReserveDate());
        }

        if (judgeIsAssistantHelp(changeRequest.getRole())) {
            confirmBusiness(changeRequest, reserve);
        }

        //调用日志服务，存储操作日志
        saveReserveLog(changeRequest, reserve, String.format(HealthLogConstant.RESERVE_ORDER_UPDATE_OPERATION, DateStrUtil.cardDateLogFormat(reserve.getReserveDate()), RevisitTypeEnum.getValueByCode(reserve.getRevisitType())), null, operation);

        // 处理消息
        dealReserveMessage(changeRequest.getReserveId(), changeRequest.getOperatorType());

    }

    private void dealReserveMessage(Long reserveId, Integer operatorType) {
        dealReserveMessageByOrder(null, reserveId, operatorType);
    }

    private void dealReserveMessageByOrder(CureReserveOrder order, Integer operatorType) {
        dealReserveMessageByOrder(order, null, operatorType);
    }

    private void dealReserveMessageByOrder(CureReserveOrder order, Long reserveId, Integer operatorType) {
        // 推送消息
        if (order == null) {
            order = getById(reserveId);
        }
        CureReserveMessageService messageService = CureReserveMessageFactory.getByMessageType(operatorType);
        messageService.pushAllMessage(order);
    }

    private void addDetail(CureReserveOrder reserve) {
        Result<BsUserInfoVO> result = ucUserFacade.selectBDByOldDoctorId(reserve.getDoctorId());
        if (result.isSuccess() && result.getData() != null) {
            ScheduleAddDTO scheduleAddDTO = new ScheduleAddDTO();
            scheduleAddDTO.setScheduleType(2);
            scheduleAddDTO.setBdUcId(result.getData().getUcUserId());
            scheduleAddDTO.setDoctorId(reserve.getDoctorId());
            scheduleAddDTO.setUcDoctorId(reserve.getUcDoctorId());
            scheduleAddDTO.setDoctorName(reserve.getDoctorName());
            scheduleAddDTO.setPatientId(reserve.getPatientId());
            scheduleAddDTO.setUcPatientId(reserve.getUcPatientId());
            scheduleAddDTO.setPatientName(reserve.getPatientName());
            scheduleAddDTO.setScheduleTime(reserve.getReserveDate());
            scheduleAddDTO.setScheduleThemeName(buildScheduleThemeName(reserve.getPatientName()));
            scheduleServiceApi.addScheduleTheme(scheduleAddDTO);
        }
    }

    private String buildScheduleThemeName(String patientName) {
        return String.format("预约单-患者%s", patientName);
    }

    private void sendOrderRegisterInvalidEvent(CureReserveOrder cureReserveOrder) {
        CureReserveMqMsg invalidMsg = new CureReserveMqMsg();
        invalidMsg.setReserveSn(cureReserveOrder.getReserveSn());
        mqMessageHandler.sendMsg(doctorAssistantTopic, orderRegisterInvalidEventTag, invalidMsg);
        log.info("预约工单失效，reserveSn：{}", cureReserveOrder.getReserveSn());
    }

    /**
     * 开具处方
     *
     * @param changeRequest
     * @param reserve
     * @param operation
     */
    private void handlePrescribe(CureReserveStatusChangeRequest changeRequest, CureReserveOrder reserve, ReserveOperationEnum operation) {
        // 只有医生能操作开具处方和无需开方
        AssertUtils.notTrue(!AccountTypeEnum.isDoctor(changeRequest.getRole()), "您无权限进行该操作");

        // 校验状态 此处因为待就诊和待开方状态下都能可以开具处方，所以两个校验都失败时才报错
        ReserveCheckStatusVO vo = checkReserveStatus(ReserveStateEnum.getReserveStateEnum(reserve.getReserveState())
                , ReserveStateEnum.TO_PRESCRIBE, ReserveOperationEnum.RESERVE_PRESCRIBE);
        ReserveCheckStatusVO vo2 = checkReserveStatus(ReserveStateEnum.getReserveStateEnum(reserve.getReserveState())
                , ReserveStateEnum.TO_CONSULT, ReserveOperationEnum.RESERVE_PRESCRIBE);

        AssertUtils.notTrue(!vo.isResult() && !vo2.isResult(), vo.getMessage());

        /**
         * 击开具处方，1已在问诊中，将该预约单和已存在的问诊进行关联，2不在问诊中，生成一个问诊单，将该问诊与预约单关联，
         * 3待接诊状态自动接诊，4待支付状态关闭待支付订单，生成新问诊，5问诊异常时Toast提示系统异常，请重试
         * 234需要做埋点记录，在运营后台问诊记录中可查。
         */
        Long consultId = cureConsultService.forceGetConsultId(reserve);

        // 状态变更
        this.cureReserveStatusChange(reserve.getId(), null, ReserveStateEnum.CONTACTED,
                changeRequest.getRole(), changeRequest.getUcUserId(), null, null, consultId);

        //调用日志服务，存储操作日志
        saveReserveLog(changeRequest, reserve, "完成", null, operation);

        // 发送mq处理待办
        BacklogMqMsg msg = getReserveCommonBacklogMsg(reserve, changeRequest.getIdentityType().getValue(), changeRequest.getUcUserId());
        Date expiredTime = getBacklogExpiredTime(reserve.getReserveDate(), BacklogConstant.BACKLOG_BUSINESS_STATUS_EMPTY);
        msg.setExpiredTime(expiredTime)
                .setRemindTime(expiredTime)
                .setBacklogTitle(StringUtils.EMPTY)
                .setBusinessStatus(BacklogConstant.BACKLOG_BUSINESS_STATUS_EMPTY)
                .setBacklogOperation(BacklogOperationEnum.RESERVE_PRESCRIBE.getValue());
        doctorAssistantMqHandler.sendDoctorBacklogMqMsg(msg);

        // 发送3h延时消息
        // 1.判断是否生成预约未完成工单创建事件
        // 2.判断是否发送医嘱提醒模板消息
        sendReserveMedicalRecordMqAndDealReserveDoctorAdviceRemindMqMsg(reserve);

        // 发送MQ完成预约未完成工单
        sendReserveNotCompletedCompletedEventMqMsg(reserve);
    }

    private void sendReserveNotCompletedCompletedEventMqMsg(CureReserveOrder reserve) {
        log.info("发送MQ完成预约未完成工单:{}", reserve);
        BizCompleteWorkOrderMqMsg bizCompleteWorkOrderMqMsg = new BizCompleteWorkOrderMqMsg();
        bizCompleteWorkOrderMqMsg.setEventName(WorkOrderConstant.BIZ_COMPLETE_EVENT);
        bizCompleteWorkOrderMqMsg.setWorkOrderBusinessType(WorkOrderConstant.WORK_ORDER_TYPE_RESERVE_NOT_COMPLETED);
        bizCompleteWorkOrderMqMsg.setWorkOrderType(WorkOrderConstant.BD_REPLY);
        bizCompleteWorkOrderMqMsg.setCompleteType(buildCompleteType(reserve.getReserveState()));
        bizCompleteWorkOrderMqMsg.setUcPatientId(reserve.getUcPatientId());
        bizCompleteWorkOrderMqMsg.setUcDoctorId(reserve.getUcDoctorId());
        mqMessageHandler.sendMsg(doctorAssistantTopic, workOrderBizCompleteTag, bizCompleteWorkOrderMqMsg);
    }

    private Integer buildCompleteType(Integer reserveState) {
        if (Objects.equals(reserveState, ReserveStateEnum.CONTACTED.getValue())) {
            return WorkOrderConstant.COMPLETE_TYPE_A;
        } else if (Objects.equals(reserveState, ReserveStateEnum.CANCELLED.getValue())) {
            return WorkOrderConstant.COMPLETE_TYPE_B;
        }
        return 0;
    }

    private void sendReserveMedicalRecordMqAndDealReserveDoctorAdviceRemindMqMsg(CureReserveOrder reserve) {
        log.info("3h延时消息判断是否需要生成预约病历工单：{}", reserve);
        CheckIsArchiveMqMsg checkIsArchiveMqMsg = buildCheckIsArchiveMqMsg(reserve);
        mqMessageHandler.sendSelfDefineDelayMsg(checkIsArchiveTopic, null, reserve3hDelaySeconds, checkIsArchiveMqMsg);
        if (Objects.equals(YesNoEnum.NO.getValue(), reserve.getIsRemindFlag())) {
            log.info("3h延时消息发送医嘱提醒模板消息：{}", reserve);
            ReserveDoctorAdviceRemindMqMsg reserveDoctorAdviceRemindMqMsg = buildReserveDoctorAdviceRemindMqMsg(reserve);
            mqMessageHandler.sendSelfDefineDelayMsg(reserve3hDoctorAdviceRemindTopic, null, reserve3hDelaySeconds, reserveDoctorAdviceRemindMqMsg);
        }
    }

    private CheckIsArchiveMqMsg buildCheckIsArchiveMqMsg(CureReserveOrder reserve) {
        return CheckIsArchiveMqMsg.builder()
                .cureReserveId(reserve.getId())
                .ucDoctorId(reserve.getUcDoctorId())
                .ucPatientId(reserve.getUcPatientId())
                .businessTime(new Date())
                .build();
    }

    /**
     * 构建MQ消息体
     * @param reserve
     * @return
     */
    private ReserveDoctorAdviceRemindMqMsg buildReserveDoctorAdviceRemindMqMsg(CureReserveOrder reserve) {
        return ReserveDoctorAdviceRemindMqMsg.builder()
                .cureReserveId(reserve.getId())
                .ucDoctorId(reserve.getUcDoctorId())
                .ucPatientId(reserve.getUcPatientId())
                .businessTime(new Date())
                .build();
    }

    /**
     * 无需开方
     *
     * @param changeRequest
     * @param reserve
     * @param operation
     */
    private void handleUnPrescribe(CureReserveStatusChangeRequest changeRequest, CureReserveOrder reserve, ReserveOperationEnum operation) {
        // 只有医生能操作开具处方和无需开方
        AssertUtils.notTrue(!AccountTypeEnum.isDoctor(changeRequest.getRole()), "您无权限进行该操作");

        // 校验状态
        ReserveCheckStatusVO vo = checkReserveStatus(ReserveStateEnum.getReserveStateEnum(reserve.getReserveState())
                , ReserveStateEnum.TO_PRESCRIBE, ReserveOperationEnum.RESERVE_NOT_PRESCRIBE);
        AssertUtils.notTrue(!vo.isResult(), vo.getMessage());

        // 状态变更
        this.cureReserveStatusChange(reserve.getId(), ReserveStateEnum.TO_PRESCRIBE, ReserveStateEnum.CONTACTED,
                changeRequest.getRole(), changeRequest.getUcUserId(), null, null, null);

        //调用日志服务，存储操作日志
        saveReserveLog(changeRequest, reserve, "完成", null, operation);

        // 发送MQ完成预约未完成工单
        sendReserveNotCompletedCompletedEventMqMsg(reserve);

        // 发送mq处理待办
        BacklogMqMsg msg = getReserveCommonBacklogMsg(reserve, changeRequest.getIdentityType().getValue(), changeRequest.getUcUserId());
        Date expiredTime = getBacklogExpiredTime(reserve.getReserveDate(), BacklogConstant.BACKLOG_BUSINESS_STATUS_EMPTY);
        msg.setExpiredTime(expiredTime)
                .setRemindTime(expiredTime)
                .setBacklogTitle(StringUtils.EMPTY)
                .setBusinessStatus(BacklogConstant.BACKLOG_BUSINESS_STATUS_EMPTY)
                .setBacklogOperation(BacklogOperationEnum.RESERVE_NOT_PRESCRIBE.getValue());
        doctorAssistantMqHandler.sendDoctorBacklogMqMsg(msg);
    }

    /**
     * 确认已就诊
     *
     * @param changeRequest
     * @param reserve
     * @param operation
     */
    private void handleConsult(CureReserveStatusChangeRequest changeRequest, CureReserveOrder reserve, ReserveOperationEnum operation) {

        // 校验状态
        ReserveCheckStatusVO vo = checkReserveStatus(ReserveStateEnum.getReserveStateEnum(reserve.getReserveState())
                , ReserveStateEnum.TO_CONSULT, ReserveOperationEnum.RESERVE_CONSULT);
        AssertUtils.notTrue(!vo.isResult(), vo.getMessage());

        // 状态变更
        this.cureReserveStatusChange(reserve.getId(), ReserveStateEnum.TO_CONSULT, ReserveStateEnum.TO_PRESCRIBE,
                changeRequest.getRole(), changeRequest.getUcUserId(), null, null, null);

        //调用日志服务，存储操作日志
        saveReserveLog(changeRequest, reserve, operation.getDesc(), null, operation);

        // 发送MQ完成预约未完成工单
        sendReserveNotCompletedCompletedEventMqMsg(reserve);

        // 发送mq处理待办
        BacklogMqMsg msg = getReserveCommonBacklogMsg(reserve, changeRequest.getIdentityType().getValue(), changeRequest.getUcUserId());
        Date expiredTime = getBacklogExpiredTime(reserve.getReserveDate(), BacklogConstant.BACKLOG_BUSINESS_STATUS_TO_PRESCRIBE);
        msg.setExpiredTime(expiredTime)
                .setRemindTime(expiredTime)
                .setBacklogTitle(BacklogConstant.BACKLOG_TITLE_TO_PRESCRIBE)
                .setBusinessStatus(BacklogConstant.BACKLOG_BUSINESS_STATUS_TO_PRESCRIBE)
                .setBacklogOperation(BacklogOperationEnum.RESERVE_CONSULT.getValue());

        fillRemark(msg, reserve.getId());

        doctorAssistantMqHandler.sendDoctorBacklogMqMsg(msg);

        // 发送3h延时消息发送医嘱提醒模板消息
        sendReserveMedicalRecordMqAndDealReserveDoctorAdviceRemindMqMsg(reserve);
    }

    private void fillRemark(BacklogMqMsg msg, Long reserveId) {
        if (Boolean.TRUE.equals(patientScanReserveCacheManager.existCache(reserveId)) && AccountTypeEnum.isPatient(UserUtil.getRole())) {
            msg.setRemark(patientScanReserveCacheManager.remarks);
            patientScanReserveCacheManager.delCache(reserveId);
        }
    }

    /**
     * 确认未就诊
     *
     * @param changeRequest
     * @param reserve
     * @param operation
     */
    private void handleUnConsult(CureReserveStatusChangeRequest changeRequest, CureReserveOrder reserve, ReserveOperationEnum operation) {

        // 校验状态
        ReserveCheckStatusVO vo = checkReserveStatus(ReserveStateEnum.getReserveStateEnum(reserve.getReserveState())
                , ReserveStateEnum.TO_CONSULT, ReserveOperationEnum.RESERVE_NOT_CONSULT);
        AssertUtils.notTrue(!vo.isResult(), vo.getMessage());

        FailReasonTypeEnum failReasonType = FailReasonTypeEnum.getFailReasonTypeEnum(changeRequest.getFailReasonType());
        AssertUtils.notNull(failReasonType, "取消预约原因参数错误：failReasonType" + changeRequest.getFailReasonType());

        // 取消原因不能超过30字
        String failReasonContent = getFailReasonType(failReasonType, changeRequest.getFailReasonContent(), changeRequest.getIdentityType());
        AssertUtils.notTrue(failReasonContent.length() > 30, "取消原因不能超过30字");

        // 状态变更
        this.cureReserveStatusChange(reserve.getId(), ReserveStateEnum.TO_CONSULT, ReserveStateEnum.CANCELLED,
                changeRequest.getRole(), changeRequest.getUcUserId(), changeRequest.getFailReasonType(),
                failReasonContent, null);

        // 消息
        dealReserveMessage(changeRequest.getReserveId(), changeRequest.getOperatorType());

        //推送公众号消息 -- 日期处理
//        Map<String, Object> paramMap = new HashMap<>(10);
//        paramMap.put("patientId", reserve.getPatientId());
//        paramMap.put("reserveId", reserve.getId());
//        paramMap.put("doctorName", reserve.getDoctorName());
//        paramMap.put("reserveDate", dateConversion(reserve.getReserveDate()));
//        paramMap.put("cancelReason", "协商一致取消");
//        patientFeign.messagePublishToWX(2, 20, JSON.toJSONString(paramMap));

        //调用日志服务，存储操作日志
        saveReserveLog(changeRequest, reserve, operation.getDesc(), failReasonContent, operation);

        // 发送MQ完成预约未完成工单
        sendReserveNotCompletedCompletedEventMqMsg(reserve);

        // 发送mq处理待办
        BacklogMqMsg msg = getReserveCommonBacklogMsg(reserve, changeRequest.getIdentityType().getValue(), changeRequest.getUcUserId());
        Date expiredTime = getBacklogExpiredTime(reserve.getReserveDate(), BacklogConstant.BACKLOG_BUSINESS_STATUS_EMPTY);
        msg.setExpiredTime(expiredTime)
                .setRemindTime(expiredTime)
                .setBacklogTitle(StringUtils.EMPTY)
                .setBusinessStatus(BacklogConstant.BACKLOG_BUSINESS_STATUS_EMPTY)
                .setBacklogOperation(BacklogOperationEnum.RESERVE_NOT_CONSULT.getValue());
        doctorAssistantMqHandler.sendDoctorBacklogMqMsg(msg);
    }

    /**
     * 取消预约单
     *
     * @param changeRequest
     * @param reserve
     * @param operation
     */
    private void handlerCancelReserve(CureReserveStatusChangeRequest changeRequest, CureReserveOrder reserve, ReserveOperationEnum operation) {

        ReserveCheckStatusVO vo = checkReserveStatus(ReserveStateEnum.getReserveStateEnum(reserve.getReserveState())
                , ReserveStateEnum.TO_BE_CONTACTED, ReserveOperationEnum.RESERVE_CANCEL);
        AssertUtils.notTrue(!vo.isResult(), vo.getMessage());

        FailReasonTypeEnum failReasonType = FailReasonTypeEnum.getFailReasonTypeEnum(changeRequest.getFailReasonType());
        AssertUtils.notNull(failReasonType, "取消预约原因参数错误：failReasonType" + changeRequest.getFailReasonType());

        // 取消原因不能超过30字
        String failReasonContent = getFailReasonType(failReasonType, changeRequest.getFailReasonContent(), changeRequest.getIdentityType());
        AssertUtils.notTrue(failReasonContent.length() > 30, "取消原因不能超过30字");

        // 状态变更
        this.cureReserveStatusChange(reserve.getId(), null, ReserveStateEnum.CANCELLED,
                changeRequest.getRole(), changeRequest.getUcUserId(), changeRequest.getFailReasonType(),
                failReasonContent, null);

        //调用日志服务，存储操作日志
        saveReserveLog(changeRequest, reserve, operation.getDesc(), failReasonContent, operation);

        //医生助手订单自动过期失效
        CommonResponse<String> response = imServiceApi.getGroupIdByOwnerAndPatientId(reserve.getUcDoctorId(), reserve.getUcPatientId());
        doctorAssistantMqHandler.invalidAppointment2hNotContacted(reserve.getUcDoctorId(), reserve.getUcPatientId(), reserve.getReserveSn(), response.getData());
        log.info("handleConfirmReserve 确认预约触发工单失效，reserveSn：{}", reserve.getReserveSn());

//        //推送公众号消息 -- 日期处理
//        Map<String, Object> paramMap = new HashMap<>(10);
//        paramMap.put("patientId", reserve.getPatientId());
//        paramMap.put("reserveId", reserve.getId());
//        paramMap.put("doctorName", reserve.getDoctorName());
//        paramMap.put("reserveDate", dateConversion(reserve.getReserveDate()));
//        paramMap.put("cancelReason", "协商一致取消");
//        patientFeign.messagePublishToWX(2, 20, JSON.toJSONString(paramMap));

        // 发送im卡片消息
//        sendCancelMessage(reserve, changeRequest.getIdentityType(), changeRequest.getUcUserId());
        dealReserveMessage(changeRequest.getReserveId(), changeRequest.getOperatorType());


        // 发送mq处理待办
        BacklogMqMsg msg = getReserveCommonBacklogMsg(reserve, changeRequest.getIdentityType().getValue(), changeRequest.getUcUserId());
        Date expiredTime = getBacklogExpiredTime(reserve.getReserveDate(), BacklogConstant.BACKLOG_BUSINESS_STATUS_EMPTY);
        msg.setExpiredTime(expiredTime)
                .setRemindTime(expiredTime)
                .setBacklogTitle(StringUtils.EMPTY)
                .setBusinessStatus(BacklogConstant.BACKLOG_BUSINESS_STATUS_EMPTY)
                .setBacklogOperation(BacklogOperationEnum.RESERVE_CANCEL.getValue());
        doctorAssistantMqHandler.sendDoctorBacklogMqMsg(msg);

        // 发送MQ完成预约未完成工单
        sendReserveNotCompletedCompletedEventMqMsg(reserve);

        // 删除预约挂号日程
        doctorAssistantMqHandler.deleteReserveSchedule(reserve.getId(), changeRequest.getUcUserId());
    }

    private String getFailReasonType(FailReasonTypeEnum failReasonType, String failReasonContent, UserTypeEnum identityType) {
        if (FailReasonTypeEnum.CANCEL_OTHER == failReasonType || FailReasonTypeEnum.UN_CONSULT_OTHER == failReasonType) {
            return StringUtils.isEmpty(failReasonContent) ? "其它" : failReasonContent;
        }
        return identityType == UserTypeEnum.DOCTOR ? failReasonType.getDoctorDesc() : failReasonType.getBdDesc();
    }

    @Override
    public CommonResponse<ReserveCheckStatusVO> reserveStateCheck(Long reserveId, Integer reserveState, Integer operatorType) {
        // 该接口可不用校验身份  直接根据id查询
        CureReserveOrder cureReserve = this.getOne(Wrappers.<CureReserveOrder>lambdaQuery()
                .eq(CureReserveOrder::getId, reserveId));
        AssertUtils.notNull(cureReserve, "未查询到预约记录");
        ReserveCheckStatusVO vo = checkReserveStatus(ReserveStateEnum.getReserveStateEnum(cureReserve.getReserveState())
                , ReserveStateEnum.getReserveStateEnum(reserveState), ReserveOperationEnum.getReserveOperationEnum(operatorType));
        return CommonResponse.success(vo);
    }

    private ReserveCheckStatusVO checkReserveStatus(ReserveStateEnum selectReserveState,
                                                    ReserveStateEnum checkReserveState, ReserveOperationEnum operation) {
        AssertUtils.notTrue(selectReserveState == null || checkReserveState == null, "状态不能为空");
        AssertUtils.notTrue(operation == null, "操作类型不能为空");

        ReserveCheckStatusVO vo = new ReserveCheckStatusVO();
        if (selectReserveState == checkReserveState) {
            // 正常情况
            vo.setResult(true);
            return vo;
        }
        // 异常情况  不同情况返回不同的值
        String msg = "当前预约单状态校验失败";
        boolean flag = false;
        switch (checkReserveState) {
            case TO_BE_CONTACTED:
                // 待确认时  可以修改时间、取消预约、确认预约
                switch (operation) {
                    case RESERVE_MODIFY:
                        flag = true;
                        msg = ReserveStateEnum.CANCELLED == selectReserveState ? "当前预约已取消，无法修改时间" : "已确认预约，不可修改时间";
                        break;
                    case RESERVE_CONFIRM:
                        flag = false;
//                        msg = ReserveStateEnum.CANCELLED == selectReserveState ? "当前预约已取消 \n 无法确认" : "当前预约已确认 \n 请勿重复操作";
                        break;
                    case RESERVE_CANCEL:
                        flag = false;
//                        msg = ReserveStateEnum.CANCELLED == selectReserveState ? "当前预约已取消 \n 请勿重复操作" : "当前预约已确认 \n 无法取消";
                        break;
                }
                break;
            case CONTACTED:
                break;
            case TO_CONSULT:
                // 待就诊时  可以操作确认未就诊  确认已就诊  开具处方
                switch (operation) {
                    case RESERVE_NOT_CONSULT:
                        flag = true;
                        msg = ReserveStateEnum.CANCELLED == selectReserveState ? "当前预约已取消 \n 请勿重复操作" : "患者已就诊 \n 无法操作";
                        break;
                    case RESERVE_CONSULT:
                        flag = true;
                        msg = ReserveStateEnum.CANCELLED == selectReserveState ? "当前预约已取消 \n 无法操作" : "患者已就诊 \n 请勿重复操作";
                        break;
                    case RESERVE_PRESCRIBE:
                        if (ReserveStateEnum.CANCELLED == selectReserveState) {
                            flag = true;
                            msg = "当前预约已取消 \n 无法操作";
                        }
                        break;
                }
                break;
            case TO_PRESCRIBE:
                // 待开方时  可以操作  无需开方 和开具处方
                switch (operation) {
                    case RESERVE_NOT_PRESCRIBE:
                    case RESERVE_PRESCRIBE:
                        if (ReserveStateEnum.CANCELLED == selectReserveState) {
                            flag = true;
                            msg = "当前预约已取消 \n 无法操作";
                        }
                        if (ReserveStateEnum.CONTACTED == selectReserveState) {
                            flag = true;
                            msg = "预约单已完成 \n 请勿重复操作";
                        }
                        break;
                }
                break;
            case CANCELLED:
                break;
            default:
                break;
        }
        if (flag) {
            log.error("当前预约单状态校验失败：selectReserveState={}, checkReserveState={}, operation={}"
                    , selectReserveState, checkReserveState, operation);
            vo.setResult(false).setMessage(msg);
        } else {
            vo.setResult(true);
        }

        return vo;
    }

    private void sendCancelMessage(CureReserveOrder reserve, UserTypeEnum identityType, Long ucUserId) {
        CustomMessagePatientDoctorDTO messageDTO = new CustomMessagePatientDoctorDTO();
        try {
            // 填写发送消息基本信息
            messageDTO.setFromType(identityType);
            messageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
            messageDTO.setMsgType(MsgTypeEnum.CANCEL_CURE_RESERVE.getBusinessType());
            messageDTO.setFrom(ucUserId.toString());
            messageDTO.setDoctorId(reserve.getUcDoctorId());
            messageDTO.setPatientId(reserve.getUcPatientId());

            // 填写卡片内容
            CancelCureReserveMessage imMessage = new CancelCureReserveMessage();
            imMessage.setCustomDesc(MsgTypeEnum.CANCEL_CURE_RESERVE.getDesc());
            imMessage.setHospitalName(reserve.getHospitalName());
            imMessage.setDoctorName(reserve.getDoctorName());
            imMessage.setReserveDate(DateStrUtil.cardDateFormat(reserve.getReserveDate()));
            imMessage.setReserveId(reserve.getId());
            imMessage.setHospitalId(reserve.getHospitalId());
            imMessage.setPatientName(reserve.getPatientName());
            imMessage.setUcDoctorId(reserve.getUcDoctorId());
            imMessage.setUcPatientId(reserve.getUcPatientId());
            messageDTO.setData(JacksonUtils.beanToMap(imMessage));

            // 发送卡片
            CommonResponse<MsgVO> response = imServiceApi.sendCustomMessageWithPatientDoctor(messageDTO);
            log.info("取消预约单发送消息卡片————》完成，推送结果:{},入参：{}", response.getData(), imMessage);
        } catch (Exception e) {
            log.error("取消预约单发送消息卡片失败, sendCancelMessage error,入参：{} error: {}", messageDTO, e);
        }
    }

    /**
     * 确认预约单
     *
     * @param changeRequest
     * @param reserve
     * @param operation
     */
    private void handleConfirmReserve(CureReserveStatusChangeRequest changeRequest,
                                      CureReserveOrder reserve, ReserveOperationEnum operation) {
        ReserveCheckStatusVO vo = checkReserveStatus(ReserveStateEnum.getReserveStateEnum(reserve.getReserveState())
                , ReserveStateEnum.TO_BE_CONTACTED, ReserveOperationEnum.RESERVE_CONFIRM);
        AssertUtils.notTrue(!vo.isResult(), vo.getMessage());

        // 状态变更
        this.cureReserveStatusChange(reserve.getId(), null, ReserveStateEnum.TO_CONSULT,
                changeRequest.getRole(), changeRequest.getUcUserId(), null, null, null);

        //调用日志服务，存储操作日志
        saveReserveLog(changeRequest, reserve, operation.getDesc(), null, operation);

        confirmBusiness(changeRequest, reserve);

        // 处理消息
        dealReserveMessage(changeRequest.getReserveId(), changeRequest.getOperatorType());
    }

    private void confirmBusiness(CureReserveStatusChangeRequest changeRequest, CureReserveOrder reserve) {
        //医生助手订单自动过期失效
        CommonResponse<String> response = imServiceApi.getGroupIdByOwnerAndPatientId(reserve.getUcDoctorId(), reserve.getUcPatientId());
        doctorAssistantMqHandler.invalidAppointment2hNotContacted(reserve.getUcDoctorId(), reserve.getUcPatientId(), reserve.getReserveSn(), response.getData());
        log.info("handleConfirmReserve 确认预约触发工单失效，reserveSn：{}", reserve.getReserveSn());

        // 发送mq处理待办 作废待确认消息
        BacklogMqMsg msg = getReserveCommonBacklogMsg(reserve, changeRequest.getIdentityType().getValue(), changeRequest.getUcUserId());
        Date expiredTime = getBacklogExpiredTime(reserve.getReserveDate(), BacklogConstant.BACKLOG_BUSINESS_STATUS_TO_CONSULT);
        msg.setExpiredTime(expiredTime)
                .setRemindTime(expiredTime)
                .setBacklogTitle(BacklogConstant.BACKLOG_TITLE_TO_CONSULT)
                .setBusinessStatus(BacklogConstant.BACKLOG_BUSINESS_STATUS_TO_CONSULT)
                .setBacklogOperation(BacklogOperationEnum.RESERVE_CONFIRM.getValue());
        doctorAssistantMqHandler.sendDoctorBacklogMqMsg(msg);

        // 发送mq处理待办  生成待就诊消息
        long delaySeconds = getDelaySeconds(reserve.getReserveDate());
        msg.setOperationSecond("create");
        doctorAssistantMqHandler.sendDelayDoctorBacklogMqMsg(msg, delaySeconds);

        // 生成预约挂号日程
        doctorAssistantMqHandler.generateReserveSchedule(reserve);
    }

    private long getDelaySeconds(Date reserveDate) {
        // 取预约就诊当天早上7点   如果当前时间超过预约就诊当天早上7点了  则立即发送，返回0, 否则返回时间差
        Date createTime = DateUtils.setHours(reserveDate, 7);
        Date now = new Date();
        long gapSeconds = (createTime.getTime() - now.getTime()) / 1000;
        log.info("createTime={}, now={}, gapSeconds={}", createTime, now, gapSeconds);
        return gapSeconds > 0 ? gapSeconds : 0;
    }

    private Date getBacklogExpiredTime(Date reserveDate, Integer backlogBusinessStatus) {
        // 为待开方时
        if (backlogBusinessStatus == BacklogConstant.BACKLOG_BUSINESS_STATUS_TO_PRESCRIBE) {
            // 取确认已就诊时间+1小时  生成待开方时才会用
            return DateUtils.addHours(new Date(), 1);
        } else {
            // 其他情况 预约就诊时间为上午：14:00  预约就诊时间为下午：19:00
            Date date = DateUtils.setHours(reserveDate, 14);
            return reserveDate.before(date) ? date : DateUtils.setHours(reserveDate, 19);
        }
    }

    private BacklogMqMsg getReserveCommonBacklogMsg(CureReserveOrder reserve, Integer identityType, Long ucUserId) {
        return new BacklogMqMsg()
                .setBacklogType(BacklogTypeEnum.CURE_RESERVE_DOCTOR.getValue())
                .setBacklogOwnerType(BacklogConstant.BACKLOG_OWNER_TYPE_DOCTOR)
                .setBusinessType(BacklogBusinessTypeEnum.DOCTOR_CURE_RESERVE.getValue())
                .setOwnerId(reserve.getDoctorId()).setUcOwnerId(reserve.getUcDoctorId())
                .setPriority(BacklogConstant.PRIORITY_DEFAULT)
                .setBacklogStatus(BacklogConstant.BACKLOG_STATUS_TODO)
                .setBusinessId(reserve.getId())
                .setBacklogToIdentity(UserTypeEnum.PATIENT.getValue())
                .setBacklogToUserId(reserve.getUcPatientId())
                .setCreatedByIdentity(identityType)
                .setCreatedBy(ucUserId)
                .setBacklogContent(String.format(BacklogConstant.BACKLOG_CONTENT_TEMPLATE, reserve.getPatientName()));
    }

    private void saveReserveLog(CureReserveStatusChangeRequest changeRequest, CureReserveOrder reserve, String operator, String remark, ReserveOperationEnum operation) {
        Map<String, String> contentMaps = new HashMap<>();
        Integer aiImport = changeRequest.getAiImport();
        Integer sourceFlagAi = changeRequest.getSourceFlagAi();
        Long ucUserId = changeRequest.getUcUserId();
        Integer role = changeRequest.getRole();
        boolean isAi = Objects.equals(sourceFlagAi, SourceFlagAiEnum.IS_AI.getCode());
        contentMaps.put("operation", operator);
        contentMaps.put("ucUserId", isAi ? "0" : ucUserId.toString());
        contentMaps.put("accountType", isAi ? AccountTypeEnum.INTELLIGENT_DOCTOR_ASSISTANT.getValue().toString() : role.toString());
        contentMaps.put("remark", remark);
        if (aiImport != null) {
            contentMaps.put("aiImport", String.valueOf(aiImport));
        }
        if (sourceFlagAi != null) {
            contentMaps.put("sourceFlagAi", String.valueOf(sourceFlagAi));
        }

        // TODO 复诊预约优化使用嘉迪的用户新接口
//        if (UserTypeEnum.ASSISTANT == changeRequest.getIdentityType()) {
//            // bd处理时 查出bd的基本信息
//            BsUserInfoEntity bsUserInfo = bsUserInfoMapper.selectOne(Wrappers.<BsUserInfoEntity>lambdaQuery()
//                    .eq(BsUserInfoEntity::getErpId, changeRequest.getErpId()));
//            name = bsUserInfo.getUserName();
//        }
//        if (UserTypeEnum.DOCTOR == changeRequest.getIdentityType()) {
//            // 处理为医生操作时  查询医生基本信息
//            Doctor doctor = doctorMapper.selectOne(Wrappers.<Doctor>lambdaQuery().eq(Doctor::getUcUserId, ucUserId));
//            AssertUtils.notNull(doctor, "未查询到该医生");
//            name = doctor.getName();
//        }

        String name = ucUserFacade.getUserNameByAccountTypeAndUcUserId(role, ucUserId).getData();
        BaseMessage msg = getLogBaseMqMsgInstance(logTag, reserve.getReserveSn(), isAi ? AccountTypeEnum.INTELLIGENT_DOCTOR_ASSISTANT.getDescription() : name, isAi ? "0" : ucUserId.toString(), DateUtil.date(), contentMaps);
        log.info("saveReserveLog 预约单状态变更，日志存储，发送mq内容:{}", msg);
        mqMessageHandler.sendMsg(logTopic, logTag, msg);

        //服务日志记录
        try {
            CureReserveOrder cureReserveOrder = this.baseMapper.selectById(reserve.getId());
            if (Objects.nonNull(operation) && Objects.nonNull(operation.getHealthArchivesActionTypeEnum())) {
                HealthArchivesActionTypeEnum healthArchivesActionTypeEnum = operation.getHealthArchivesActionTypeEnum();
                logService.pushAppointmentRegisterLog(cureReserveOrder, healthArchivesActionTypeEnum.getActionType(), isAi ? 0L :changeRequest.getUcUserId(), isAi ? AccountTypeEnum.INTELLIGENT_DOCTOR_ASSISTANT.getValue() :changeRequest.getRole());
            }
        } catch (Exception e) {
            log.error("预约挂号服务日志记录失败", e);
        }
    }

    @Override
    @Transactional
    public CommonResponse<Void> updateCureReserveTime(CureReserveUpdateRequest updateRequest) {
        // 加锁控制并发 防止医生和销售同时处理  简单起见 所有操作都加锁
        String key = RedisKeyGenerator.genCureReserveChangeKey(updateRequest.getReserveId());
        // 不存在时赋值 value 并设置过期时间  如果成功，则继续  如果不成功，说明有正在执行的操作
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "DEALING", 10, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.error("当前正在并发处理中，请稍后再试, redisKey={}", key);
            throw new BusinessException("当前正在并发处理中，请稍后再试");
        }

        try {
            // 身份校验  校验销售身份 以及校验销售和医生的绑定关系
            CureReserveOrder reserve = checkUpdateCureReserve(updateRequest.getUcDoctorId()
                    , updateRequest.getErpId(), updateRequest.getReserveId());

            CommonResponse<String> groupData = imServicePlus.getGroupId(reserve.getUcDoctorId(), reserve.getUcPatientId());
            log.info("ReversedConfirmMessageServiceImpl[]updateCureReserveTime[]getGroup[]response:{}", groupData);
            if (!groupData.isSuccess()) {
                log.error("ReversedConfirmMessageServiceImpl[]updateCureReserveTime[]getGroup[]fail[]UcDoctorId:{} UcPatientId:{}", reserve.getUcDoctorId(), reserve.getUcPatientId());
                throw new BusinessException("获取群组失败");
            }

            // 校验是否可修改：1 校验状态为待确认  2 校验新的预约时间可用
            CommonResponse<String> response = checkStatusAndReserveTime(updateRequest, reserve);
            AssertUtils.notTrue(!response.isSuccess(), response.getMsg());

            CureReserveStatusChangeRequest changeRequest = new CureReserveStatusChangeRequest();
            changeRequest.setUcUserId(UserUtil.getUserId()).setRole(UserUtil.getRole())
                    .setErpId(updateRequest.getErpId()).setIdentityType(UserTypeEnum.getByValue(UserUtil.getIdentityType()));

            // 修改记录
            String from = DateStrUtil.cancelFormat(reserve.getReserveDate());
            if (UserTypeEnum.DOCTOR != changeRequest.getIdentityType()) {
                // 如果不是医生自主操作的 默认为医助协助
                reserve.setHelpType(0);
            }
            reserve.setReserveDate(updateRequest.getReserveDate());
            reserve.setUpdateBy(changeRequest.getUcUserId());
            reserve.setUpdateAt(new Date());
            this.updateById(reserve);

            //调用日志服务，存储操作日志
            String to = DateStrUtil.cancelFormat(updateRequest.getReserveDate());
            saveReserveLog(changeRequest, reserve, String.format(HealthLogConstant.RESERVE_ORDER_UPDATE_OPERATION, DateStrUtil.cardDateLogFormat(updateRequest.getReserveDate()), RevisitTypeEnum.getValueByCode(reserve.getRevisitType())), null, ReserveOperationEnum.RESERVE_MODIFY);

            // 发送mq处理待办
            BacklogMqMsg message = getReserveCommonBacklogMsg(reserve, changeRequest.getIdentityType().getValue(), changeRequest.getUcUserId());
            Date expiredTime = getBacklogExpiredTime(reserve.getReserveDate(), BacklogConstant.BACKLOG_BUSINESS_STATUS_TO_CONFIRM);
            message.setExpiredTime(expiredTime)
                    .setRemindTime(expiredTime)
                    .setBacklogTitle(BacklogConstant.BACKLOG_TITLE_TO_CONFIRM)
                    .setBusinessStatus(BacklogConstant.BACKLOG_BUSINESS_STATUS_TO_CONFIRM)
                    .setBacklogOperation(BacklogOperationEnum.RESERVE_MODIFY.getValue())
                    .setRemark(groupData.getData());
            doctorAssistantMqHandler.sendDoctorBacklogMqMsg(message);
        } finally {
            redisTemplate.delete(key);
        }
        return CommonResponse.success();
    }

    private CommonResponse<String> checkStatusAndReserveTime(CureReserveUpdateRequest updateRequest, CureReserveOrder reserve) {
        // 校验状态
        ReserveCheckStatusVO vo = checkReserveStatus(ReserveStateEnum.getReserveStateEnum(reserve.getReserveState())
                , ReserveStateEnum.TO_BE_CONTACTED, ReserveOperationEnum.RESERVE_MODIFY);
        if (!vo.isResult()) {
            return CommonResponse.fail(vo.getMessage());
        }

        // 校验出诊时间
        ReserveBaseInfoVO doctorInfo = doctorMapper.getDoctorInfo(reserve.getUcDoctorId());
        // 查询类型 queryType : 1 医生查询
        Integer queryType = (updateRequest.getUcDoctorId() == null || updateRequest.getUcDoctorId() == 0) ? 0 : 1;
        List<Date> availableDates = CureDateUtils.getAvailableDates(queryType, doctorInfo.getConsultationTime());
        log.info("reserveDate={},checkStatusAndReserveTime availableDates={}", updateRequest.getReserveDate(), availableDates);
        // List<Long> longs = generateVisitTime(doctorInfo.getConsultationTime());
        AssertUtils.notTrue(!availableDates.contains(updateRequest.getReserveDate()), "该时间段不可用");

        // 人数校验 医生修改时不用校验已满  bd需要校验满人
        if (!Objects.equals(queryType, BusinessConstant.QueryTypeItem.DOCTOR_QUERY)) {
            CureReserveSubmitRequest request = new CureReserveSubmitRequest();
            request.setUcDoctorId(reserve.getUcDoctorId());
            request.setReserveDate(updateRequest.getReserveDate());
            CommonResponse<Void> response = numberLimit(request);
            AssertUtils.notTrue(!response.isSuccess(), response.getMsg());
        }

        return CommonResponse.success();
    }

    /**
     * 校验登录信息  参数一致性 操作数据权限问题
     *
     * @param ucDoctorId
     * @param erpId
     * @param reserveId
     */
    private CureReserveOrder checkUpdateCureReserve(Long ucDoctorId, String erpId, Long reserveId) {
        AssertUtils.notNull(reserveId, "预约挂号id参数不能为空");
//        AssertUtils.notTrue((ucDoctorId == null || ucDoctorId <= 0)
//                        && StringUtils.isEmpty(erpId), "登录信息不能为空");
        CureReserveOrder cureReserve = this.getById(reserveId);
        AssertUtils.notNull(cureReserve, "未查询到该预约记录: reserveId=" + reserveId);

        // 为医生时校验医生
        if (ucDoctorId != null && ucDoctorId > 0) {
            checkDoctor(ucDoctorId, cureReserve);
            return cureReserve;
        }

        // 为bd时校验bd
        if (StringUtils.isNotEmpty(erpId)) {
            checkBd(erpId, cureReserve);
        }
        return cureReserve;
    }

    private void checkBd(String erpId, CureReserveOrder cureReserve) {
        //获取登录BD信息  校验账号匹配  权限匹配  不用校验绑定关系
        BsUserInfoEntity bsUserInfoEntity = bsUserInfoMapper.selectOne(Wrappers.<BsUserInfoEntity>lambdaQuery()
                .eq(BsUserInfoEntity::getErpId, erpId));
        AssertUtils.notNull(bsUserInfoEntity, "未查询到该bd");
        AssertUtils.notTrue(!AccountTypeEnum.isAssistant(UserUtil.getRole()), "请先登录bd账号");
        // log.info("ucUserId={},bsUserInfoEntity={}", UserUtil.getUserId(), bsUserInfoEntity);
        AssertUtils.notTrue(!bsUserInfoEntity.getUcUserId().equals(UserUtil.getUserId()),
                "登录信息与参数不匹配，请传正确的bd用户中心id");
    }

    private void checkDoctor(Long ucDoctorId, CureReserveOrder cureReserve) {
        // 校验医生账号相同，并且登录账号和要操作的预约记录匹配
        AssertUtils.notTrue(!AccountTypeEnum.isDoctor(UserUtil.getRole()), "请登录医生账号");
        AssertUtils.notTrue(!ucDoctorId.equals(UserUtil.getUserId()), "登录信息与参数不匹配，请传正确的医生用户中心id");
        AssertUtils.notTrue(!ucDoctorId.equals(cureReserve.getUcDoctorId()), "您无权限操作该预约记录");
    }

    @Override
    public CommonResponse<Void> numberLimit(CureReserveSubmitRequest cureReserveSubmitRequest) {

        ReserveBaseInfoVO doctorInfo = doctorMapper.getDoctorInfo(cureReserveSubmitRequest.getUcDoctorId());
        Boolean aBoolean = cooperationHospitalRemoteUtils.checkIsCooperationHospital(doctorInfo.getHospitalId(), doctorInfo.getDepartmentId());
        if (aBoolean) {
            Result<Boolean> booleanResult = cooperationHospitalRemoteApi.checkIsStartReserve(Long.valueOf(doctorInfo.getHospitalId()), Long.valueOf(doctorInfo.getDepartmentId()));
            doctorInfo.setRegisterFlag(booleanResult.getData() ? 0 : 1);
        }
        //预约挂号校验
        if (doctorInfo.getRegisterFlag() != 0) {
            return CommonResponse.fail("医生已关闭线下预约挂号");
        }
        return CommonResponse.success();
    }


    @Override
    public List<ReserveDateCountVO> getReserveCountInfoByDoctorId(Long doctorId) {
        return cureReserveOrderMapper.getReserveCountInfoByDoctorId(doctorId);
    }

    @Override
    public PageResult<ReserveListVO> queryReserveList(QueryCureReserveRequest request) {
        IPage<CureReserveOrder> page = new Page<>(request.getPageNo(), request.getPageSize());
        try {
            dateDeal(request);
        } catch (DateTimeParseException e) {
            throw new BusinessException(ResultStatus.PARAM_ERROR.getMessage());
        }
        buildReserveState(request);

        // 根据搜索字段判断就诊人IDS
        List<Long> patientProfileIds = null;
        if  (!StringUtils.isBlank(request.getPatientProfileSearchKey())) {
            patientProfileIds = patientProfileUtil.searchPatientProfileIds(null, request.getUcDoctorId(), request.getPatientProfileSearchKey());
            if (CollectionUtil.isEmpty(patientProfileIds)) {
                return new PageResult<>(Collections.emptyList(), 0, request.getPageSize(), request.getPageNo());
            }
        }

        IPage<ReverseDataDTO> iPage = cureReserveOrderMapper.getReserveListByDoctor(page, request, patientProfileIds);
        List<ReverseDataDTO> tempList = iPage.getRecords();
        List<ReserveListVO> result = new ArrayList<>(20);
        List<ReserveListVO> voList = new ArrayList<>(20);
        List<ReverseDataDTO> totalList = cureReserveOrderMapper.getReserveListTotal(request);
        if (!tempList.isEmpty()) {
            tempList.forEach(l -> l.setReserveDate(DateStrUtil.dateWeekConversion(DateUtil.parse(l.getReserveDate()))));
            //按时间分组
            Map<String, List<ReverseDataDTO>> map = tempList.stream().collect(Collectors.groupingBy(ReverseDataDTO::getReserveDateStr));
            Map<String, List<ReverseDataDTO>> totalMap = totalList.stream().collect(Collectors.groupingBy(ReverseDataDTO::getReserveDateStr));
            //筛选状态后不查询医助服务人次
            if (CollectionUtil.isEmpty(request.getReserveStateList()) && (StringUtils.isBlank(request.getSearchName()) || StringUtils.isBlank(request.getPatientProfileSearchKey()))) {
                map.keySet().forEach(reserveDate -> {
                    ReserveListVO vo = new ReserveListVO();
                    getReserveListVO(map, totalMap, reserveDate, vo);
                    //获取医助服务人次
                    Result<Integer> resultInfo = cmsFeign.getDoctorAssistantServiceCnt(request.getUcDoctorId(), reserveDate);
                    Integer serviceCnt = 0;
                    if (resultInfo.isSuccess() && resultInfo.getData() != null) {
                        serviceCnt = resultInfo.getData();
                    }
                    vo.setDoctorAssistantServiceCnt(serviceCnt);
                    voList.add(vo);
                });
            } else {
                map.keySet().forEach(reserveDate -> {
                    ReserveListVO vo = new ReserveListVO();
                    getReserveListVO(map, totalMap, reserveDate, vo);
                    voList.add(vo);
                });
            }
            result = voList.stream().sorted(Comparator.comparing(ReserveListVO::getReserveDate).reversed()).collect(Collectors.toList());
        }

        // 处理就诊人  列表
        List<Long> ucPatientIds = result.stream()
                .flatMap(vo -> vo.getReserveList().stream())
                .map(ReverseDataDTO::getUcPatientId)
                .distinct()
                .collect(Collectors.toList());
        List<PatientProfileCommonVO> profileCommonVOS = patientProfileUtil.listPatientProfileCommonBatch(null, ucPatientIds);
        result.stream()
                .flatMap(vo -> vo.getReserveList().stream())
                .forEach(s -> s.setPatientProfileCommonVO(patientProfileUtil.getPatientProfileCommonVO(s.getUcPatientId(), s.getPatientProfileId(), profileCommonVOS)));

        return new PageResult<>(result, totalList.size(), request.getPageSize(), request.getPageNo());
    }

    private void buildReserveState(QueryCureReserveRequest request) {
        if (request.getReserveState() == null) {
            return;
        }
        if (CollectionUtil.isEmpty(request.getReserveStateList())) {
            request.setReserveStateList(new ArrayList<>());
        }
        request.getReserveStateList().add(request.getReserveState());
        if (Objects.equals(ReserveStateEnum.TO_BE_CONTACTED.getValue(), request.getReserveState())) {
            request.getReserveStateList().add(ReserveStateEnum.MODIFY.getValue());
        }

//        if (Objects.equals(ReserveStateEnum.TO_BE_CONTACTED.getValue(), request.getReserveState())) {
//            request.setReserveStateList(Arrays.asList(ReserveStateEnum.TO_BE_CONTACTED.getValue(), ReserveStateEnum.MODIFY.getValue()));
//        } else {
//            request.setReserveStateList(Collections.singletonList(request.getReserveState()));
//        }
    }

    private void dateDeal(QueryCureReserveRequest request) {
        if (StringUtils.isNotEmpty(request.getSearchDate())) {
            Map<String, String> dateMap = CureDateUtils.getYearMonthFirstAndEndDay(request.getSearchDate());
            request.setSearchDateStart(dateMap.get("start"));
            request.setSearchDateEnd(dateMap.get("end"));
        }
    }

    @Override
    public boolean cureReserveStatusChange(Long reserveId, ReserveStateEnum originalState, ReserveStateEnum finalState,
                                           Integer operatorAccountType, Long ucUserId, Integer failReasonType,
                                           String failReasonContent, Long consultId) {
        return cureReserveStatusChange(reserveId, originalState, finalState, operatorAccountType, ucUserId, failReasonType, failReasonContent, consultId, null);
    }

    @Override
    public boolean cureReserveStatusChange(Long reserveId, ReserveStateEnum originalState, ReserveStateEnum finalState,
                                           Integer operatorAccountType, Long ucUserId, Integer failReasonType,
                                           String failReasonContent, Long consultId, Date reserveDate) {
        return this.update(Wrappers.<CureReserveOrder>lambdaUpdate().eq(CureReserveOrder::getId, reserveId)
                .eq(originalState != null, CureReserveOrder::getReserveState, originalState == null ? null : originalState.getValue())
                .set(CureReserveOrder::getReserveState, finalState.getValue())
                //复诊日期确认时间
                .set(ObjectUtil.isNotNull(finalState) && ObjectUtil.equal(finalState, ReserveStateEnum.TO_CONSULT), CureReserveOrder::getReserveDateConfirmTime, com.drstrong.health.common.utils.DateUtil.getCurrentDate())
                // 不是医生时 判断为医助协助
                .set(judgeIsAssistantHelp(operatorAccountType), CureReserveOrder::getHelpType, 0)
                .set(failReasonType != null, CureReserveOrder::getFailReasonType, failReasonType)
                .set(StringUtils.isNotEmpty(failReasonContent), CureReserveOrder::getFailReasonContent, failReasonContent)
                .set(CureReserveOrder::getUpdateBy, ucUserId)
                .set(CureReserveOrder::getUpdateAt, new Date())
                .set(null != reserveDate, CureReserveOrder::getReserveDate, reserveDate)
                .set(consultId != null, CureReserveOrder::getBusinessId, consultId));
    }

    private boolean judgeIsAssistantHelp(Integer role) {
        return AccountTypeEnum.isAssistant(role) || AccountTypeEnum.isDoctorAssistant(role) || AccountTypeEnum.DOCTOR_HELPER.getValue().equals(role);
    }

    @Override
    public String creatPrivate(Long bdUserId, Long ucPatientId, Long ucDoctorId) {
        //获取患者
        Patient patient = selectPatientByUcUserId(ucPatientId);
        //获取医生
        Wrapper<Doctor> doctorWrapper = Wrappers.<Doctor>lambdaQuery().eq(Doctor::getUcUserId, ucDoctorId);
        Doctor doctor = doctorMapper.selectOne(doctorWrapper);
        // 患者信息
        String patientName = "";
        if (patient.getName() != null) {
            patientName = patient.getName();
        } else {
            if (patient.getNickName() != null) {
                patientName = patient.getNickName();
            } else {
                patientName = "患者" + patient.getUcUserId();
            }
        }
        //获取医生是否绑定bd
        BsUserInfoEntity bsUserInfoEntity = doctorMapper.getCountBd(doctor.getId());
        if (bsUserInfoEntity != null && bsUserInfoEntity.getUcUserId() != null) {
            log.info("医生绑定医助消息:{}", bsUserInfoEntity);
            CommonResponse<PrivateGroupVO> privateGroup = imServiceApi.getPrivateGroup(patient.getId(), doctor.getId());
            PrivateGroupVO data = privateGroup.getData();
            if (data != null) {
                return data.getGroupId();
            }
            if (privateGroup.getData() == null) {
                log.info("医生销售开始创建群聊:{}", privateGroup);
                //新建群聊-空群，发消息时拉进BD或发工单医助
                CreatePrivateGroupDTO createPrivateGroupDTO = new CreatePrivateGroupDTO();
                createPrivateGroupDTO.setDoctorId(doctor.getUcUserId());
                createPrivateGroupDTO.setDoctorName(doctor.getName());
                createPrivateGroupDTO.setOwner(patient.getUcUserId());
                String groupName = patientName + "-" + doctor.getName();
                String description = patientName + "-" + doctor.getName() + "医生的私聊群";
                createPrivateGroupDTO.setGroupName(groupName);
                createPrivateGroupDTO.setDescription(description);
                GroupMemberDTO groupMemberDTO = new GroupMemberDTO();
                groupMemberDTO.setIdentityType(UserTypeEnum.PATIENT.getValue());
                groupMemberDTO.setUserId(patient.getUcUserId());
                groupMemberDTO.setUsername(patientName);
                groupMemberDTO.setHeadUrl(patient.getHeadUrl());
                groupMemberDTO.setOldUserId(patient.getId());
                groupMemberDTO.setGroupRole(3);
                createPrivateGroupDTO.setOwnerInfo(groupMemberDTO);
                //设置群成员
                GroupMemberDTO bd = new GroupMemberDTO();
                bd.setIdentityType(GroupMemberContant.ASSISTANT);
                bd.setUserId(bsUserInfoEntity.getUcUserId());
                bd.setUsername(bsUserInfoEntity.getUserName());

                createPrivateGroupDTO.setGroupMembers(Arrays.asList(bd));
                CommonResponse<CreatPrivateGroupVO> groupResponse = imServiceApi.createPrivateGroup(createPrivateGroupDTO);
                log.info("医生销售结束创建群聊:{}", groupResponse);
                if (groupResponse.isSuccess()) {
                    CreatPrivateGroupVO groupVO = groupResponse.getData();
                    return groupVO.getGroupId();
                }
            }
        }
        return null;
    }

    @Override
    public List<CureReserveWorkOrderDTO> getCureReserveList() {
        Map<String, String> map = CureDateUtils.getYesterdayStartAndEndDate();
        return cureReserveOrderMapper.getCureReserveListByDate(map.get("startDate"), map.get("endDate"));
    }

    private void getReserveListVO(Map<String, List<ReverseDataDTO>> map,
                                  Map<String, List<ReverseDataDTO>> totalMap,
                                  String reserveDate,
                                  ReserveListVO vo) {
        vo.setReserveDate(reserveDate);
        List<ReverseDataDTO> list = map.get(reserveDate);
        List<ReverseDataDTO> totalList = totalMap.get(reserveDate);
        vo.setReserveList(list);
        vo.setReserveNum(totalList.size());
        vo.setDoctorAssistantHelpNum((int) totalList.stream().filter(l -> Objects.equals(l.getHelpType(), 0)).count());
    }

    @Override
    public Integer selectCureReserveCountByDateAndIdAndCreatTime(Long ucPatientId, LocalDateTime timeFrom, LocalDateTime timeTo) {
        return cureReserveOrderMapper.selectCountByDateAndIdAndCreatTime(ucPatientId, timeFrom, timeTo);
    }

    @Override
    public void updateCureReverseRemindFlagById(Long cureReserveId) {
        this.update(Wrappers.<CureReserveOrder>lambdaUpdate().eq(CureReserveOrder::getId, cureReserveId)
                .set(CureReserveOrder::getIsRemindFlag, YesNoEnum.YES.getValue()));
    }

    @Override
    public List<CureReserveWorkOrderDTO> getYesterdayCureReserves(Set<Long> ucPatientIds) {
        if (CollectionUtils.isEmpty(ucPatientIds)) {
            return Lists.newArrayList();
        }
        return cureReserveOrderMapper.getYesterdayCureReserves(ucPatientIds);
    }

    @Override
    public List<CureReserveDoctorNumDTO> getTomorrowWaitForCureReserves(LocalDate localDate) {
        Date startDate = CureDateUtils.getLocalDateDayStartConvertToDate(localDate);
        Date endDate = CureDateUtils.getLocalDateDayEndConvertToDate(localDate);
        List<CureReserveOrder> cureReserveOrderList = this.baseMapper.selectList(Wrappers.<CureReserveOrder>lambdaQuery()
                .eq(CureReserveOrder::getReserveState, ReserveStateEnum.TO_CONSULT.getValue())
                .between(CureReserveOrder::getReserveDate, startDate, endDate)
                .eq(CureReserveOrder::getReserveType, CureServiceEnum.REVISIT_REGISTRATION.getBusinessCode()));
        List<CureReserveDoctorNumDTO> list = new ArrayList<>();
        if (CollUtil.isNotEmpty(cureReserveOrderList)) {
            Map<Long, List<CureReserveOrder>> map = cureReserveOrderList.stream().collect(Collectors.groupingBy(CureReserveOrder::getDoctorId));
            for (Long doctorId : map.keySet()) {
                CureReserveDoctorNumDTO dto = new CureReserveDoctorNumDTO();
                dto.setDoctorId(doctorId);
                dto.setCureReserveNum(map.get(doctorId).size());
                list.add(dto);
            }
        }
        return list;
    }

    @Override
    public List<CureReserveWorkOrderDTO> getYesterdayNotCompletedCureReserves(LocalDate localDate) {
        Date startDate = CureDateUtils.getLocalDateDayStartConvertToDate(localDate);
        Date endDate = CureDateUtils.getLocalDateDayEndConvertToDate(localDate);
        List<Integer> notCompletedStatusList = Arrays.stream(ReserveStateEnum.values())
                .filter(state -> state != ReserveStateEnum.TO_BE_CONTACTED
                        && state != ReserveStateEnum.CONTACTED
                        && state != ReserveStateEnum.TO_PRESCRIBE
                        && state != ReserveStateEnum.CANCELLED)
                .map(ReserveStateEnum::getValue).collect(Collectors.toList());
        List<CureReserveOrder> cureReserveOrderList = this.baseMapper.selectList(Wrappers.<CureReserveOrder>lambdaQuery()
                .in(CureReserveOrder::getReserveState, notCompletedStatusList)
                .between(CureReserveOrder::getReserveDate, startDate, endDate)
                .eq(CureReserveOrder::getReserveType, CureServiceEnum.REVISIT_REGISTRATION.getBusinessCode()));
        List<CureReserveWorkOrderDTO> list = new ArrayList<>();
        if (CollUtil.isNotEmpty(cureReserveOrderList)) {
            cureReserveOrderList.forEach(cureReserveOrder -> {
                CureReserveWorkOrderDTO dto = new CureReserveWorkOrderDTO();
                BeanUtils.copyProperties(cureReserveOrder, dto);
                dto.setCureReserveId(cureReserveOrder.getId());
                list.add(dto);
            });
        }
        return list;
    }

    @Override
    public List<CureReserveWorkOrderDTO> getUnconfirmedCureReservesByDate(LocalDate localDate) {
        Date startDate = CureDateUtils.getLocalDateDayStartConvertToDate(localDate);
        Date endDate = CureDateUtils.getLocalDateDayEndConvertToDate(localDate);
        List<Integer> stateList = Arrays.asList(ReserveStateEnum.TO_BE_CONTACTED.getValue(), ReserveStateEnum.MODIFY.getValue());
        List<CureReserveOrder> cureReserveOrderList = this.baseMapper.selectList(Wrappers.<CureReserveOrder>lambdaQuery()
                .in(CureReserveOrder::getReserveState, stateList)
                .between(CureReserveOrder::getCreatedAt, startDate, endDate)
                .eq(CureReserveOrder::getReserveType, CureServiceEnum.REVISIT_REGISTRATION.getBusinessCode())
                .eq(CureReserveOrder::getIsDeleted, YesNoEnum.NO.getValue()));
        List<CureReserveWorkOrderDTO> list = new ArrayList<>();
        if (CollUtil.isNotEmpty(cureReserveOrderList)) {
            cureReserveOrderList.forEach(cureReserveOrder -> {
                CureReserveWorkOrderDTO dto = new CureReserveWorkOrderDTO();
                BeanUtils.copyProperties(cureReserveOrder, dto);
                dto.setCureReserveId(cureReserveOrder.getId());
                dto.setAccountType(judgeNeedConfirmRole(cureReserveOrder));
                list.add(dto);
            });
        }
        return list;
    }

    /**
     * 根据预约单判断需要确认的角色
     * @return
     */
    @Override
    public Integer judgeNeedConfirmRole(CureReserveOrder cureReserveOrder) {
        if (Objects.equals(cureReserveOrder.getReserveState(), ReserveStateEnum.TO_BE_CONTACTED.getValue())) {
            return AccountTypeEnum.DOCTOR.getValue();
        } else if (Objects.equals(cureReserveOrder.getReserveState(), ReserveStateEnum.MODIFY.getValue())) {
            return AccountTypeEnum.PATIENT.getValue();
        } else {
            return -1;
        }
    }

    @Override
    public Result<CureReserveInfoResponse> updateReserve(UpdateCureReserveInfoRequest request) {
        if (request.getUpdateReserveId() == null) {
            log.error("待更新的预约单ID为空, request={}", request);
            return Result.success();
        }
        CureReserveOrder reserve = this.getById(request.getUpdateReserveId());
        if (reserve == null) {
            log.error("未查询到需要更新的预约单ID, request={}", request);
            return Result.success();
        }

        CureReserveOrder original = BeanMapper.map(reserve, CureReserveOrder.class);
        log.info("updateReserve 开始更新预约单，updateCureReserveInfoRequest={}", request);
        setUpdateValue(request, reserve);
        this.updateById(reserve);

        eventTraceSDK.preSaveBusinessEventRecord(new CureReserveModifyEvent(), new CureReserveModifyEventRecordFactory(original, reserve, request.getUpdateRole(), adAssistantFeignClient));

        // 预约单修改埋点
        consultHandler.handleCureReserveActionRecordTrace(reserve, request.getReserveEntry(), 1, CureReserveActionRecordInfo.ACTION_UPDATE, original, request.getUpdateRole());

        return Result.success(getCureReserveInfoResponseByCureReserveOrder(reserve));
    }

    private void setUpdateValue(UpdateCureReserveInfoRequest request, CureReserveOrder reserve) {
        reserve.setRevisitType(request.getRevisitType() != null ? request.getRevisitType() : reserve.getRevisitType());
        reserve.setReserveDateDetail(request.getReserveDateDetail() != null ? request.getReserveDateDetail() : reserve.getReserveDateDetail());
        reserve.setReserveDate(request.getReserveDate() != null ? request.getReserveDate() : reserve.getReserveDate());
        reserve.setUpdateBy(request.getUpdateBy() != null ? request.getUpdateBy() : reserve.getUpdateBy());
        reserve.setUpdateAt(new Date());
        reserve.setReserveState(request.getReserveState() != null ? request.getReserveState() : reserve.getReserveState());
    }

    @Override
    @Transactional
    public Result<CureReserveInfoResponse> invalidAndCreatReserve(InvalidAndCreatReserveRequest request) {
        // 处理取消预约单
        CureReserveOrder invalidReserve = handleCancelReserve(request);

        // 处理新增预约单
        return Result.success(handleCreateNewReserve(request.getNewCureReserveInfo(), invalidReserve));
    }

    @Override
    @Transactional
    public Result<CureReserveInfoResponse> updateReserveAll(UpdateCureReserveInfoRequest request) {
        // 先处理编辑预约单信息修改
        Result<CureReserveInfoResponse> responseResult = updateReserve(request);

        // 处理取消后的关联业务
        CureReserveOrder reserve = this.getById(request.getUpdateReserveId());
        doHandleCancelReserveRelation(reserve, request.getUpdateRole(), request.getUpdateBy());

        // 处理发送卡片消息及日志、待办
        handleUpdateSendMsgAndRecordLog(reserve, request.getBusinessSourceId());
        return responseResult;
    }

    @Override
    public List<CureReserveWorkOrderDTO> getToConsultCureReservesByDate(LocalDate localDate) {
        Date startDate = CureDateUtils.getLocalDateDayStartConvertToDate(localDate);
        Date endDate = CureDateUtils.getLocalDateDayEndConvertToDate(localDate);
        List<CureReserveOrder> cureReserveOrderList = this.baseMapper.selectList(Wrappers.<CureReserveOrder>lambdaQuery()
                .eq(CureReserveOrder::getReserveState, ReserveStateEnum.TO_CONSULT.getValue())
                .between(CureReserveOrder::getReserveDate, startDate, endDate)
                .eq(CureReserveOrder::getReserveType, CureServiceEnum.REVISIT_REGISTRATION.getBusinessCode())
                .eq(CureReserveOrder::getIsDeleted, YesNoEnum.NO.getValue()));
        List<CureReserveWorkOrderDTO> list = new ArrayList<>();
        if (CollUtil.isNotEmpty(cureReserveOrderList)) {
            cureReserveOrderList.forEach(cureReserveOrder -> {
                CureReserveWorkOrderDTO dto = new CureReserveWorkOrderDTO();
                BeanUtils.copyProperties(cureReserveOrder, dto);
                dto.setCureReserveId(cureReserveOrder.getId());
                list.add(dto);
            });
        }
        return list;
    }

    @Override
    public CureReserveWorkOrderDTO getRecentToConsultCureReservesByDoctorIdAndPatientIdAndDate(Long ucDoctorId, Long ucPatientId, Date date) {
        log.info("getRecentToConsultCureReservesByDoctorIdAndPatientIdAndDate param：{}，{}，{}", ucDoctorId, ucPatientId, date);
        LocalDateTime localDateTime = LocalDateTime.now();
        Date startDate = CureDateUtils.localDateTimeConvertToDate(localDateTime);
        Date endDate = CureDateUtils.localDateTimeConvertToDate(localDateTime.toLocalDate().plusDays(futureDay).atTime(LocalTime.MAX));
        if (null == date) {
            date = Date.from(localDateTime.toLocalDate().atStartOfDay().atZone(ZoneId.systemDefault()).toInstant());
        } else {
            date = Date.from(CureDateUtils.DateParseToLocalDate(date).atStartOfDay().atZone(ZoneId.systemDefault()).toInstant());
        }
        log.info("getRecentToConsultCureReservesByDoctorIdAndPatientIdAndDate date param：{}，{}，{}", startDate, endDate, date);
        List<CureReserveOrder> cureReserveOrderList = this.baseMapper.selectList(Wrappers.<CureReserveOrder>lambdaQuery()
                .eq(CureReserveOrder::getReserveState, ReserveStateEnum.TO_CONSULT.getValue())
                .eq(CureReserveOrder::getUcDoctorId, ucDoctorId)
                .eq(CureReserveOrder::getUcPatientId, ucPatientId)
                .eq(CureReserveOrder::getReserveType, CureServiceEnum.REVISIT_REGISTRATION.getBusinessCode())
                .eq(CureReserveOrder::getIsDeleted, YesNoEnum.NO.getValue())
                .between(CureReserveOrder::getReserveDate, startDate, endDate)
                .lt(CureReserveOrder::getCreatedAt, date)
                .orderByAsc(CureReserveOrder::getId));
        log.info("getRecentToConsultCureReservesByDoctorIdAndPatientIdAndDate查询cureReserveOrderList结果为：{}", cureReserveOrderList);
        CureReserveWorkOrderDTO dto = null;
        if (CollUtil.isNotEmpty(cureReserveOrderList)) {
            dto = new CureReserveWorkOrderDTO();
            CureReserveOrder cureReserveOrder = cureReserveOrderList.get(0);
            BeanUtils.copyProperties(cureReserveOrder, dto);
            dto.setCureReserveId(cureReserveOrder.getId());
        }
        return dto;
    }

    @Override
    public List<CureReserveInfoResponse> getReserveListInfoByOrderSn(String orderSn) {
        AssertUtils.notTrue(StrUtil.isEmpty(orderSn), "orderSn不能为空");
        List<Long> recomIds = recommendFeignPro.getRecomByOrderSn(orderSn);
        List<String> businessIds = recomIds.stream().map(String::valueOf).collect(Collectors.toList());
        List<ReserveSourceRelation> relations = reserveSourceRelationService.getByBusinessSource(businessIds, CureReserveConstant.SOURCE_TYPE_ONLINE_PRES);
        List<Long> reserveIds = relations.stream().map(ReserveSourceRelation::getReserveId).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(reserveIds)) {
            return new ArrayList<>();
        }

        List<CureReserveInfoResponse> list = new ArrayList<>();
        // 过滤状态 待患者确认k
        List<CureReserveOrder> reserves = this.listByIds(reserveIds);
        reserves = reserves.stream().filter(i -> i.getReserveState() == ReserveStateEnum.MODIFY.getValue()).collect(Collectors.toList());

        List<Long> updateIds = new ArrayList<>();
        Set<Date> repeatSet = new HashSet<>();
        for (CureReserveOrder reserve : reserves) {
            updateIds.add(reserve.getId());
            // 未弹窗的才返回  按 date 去重  返回弹窗
            if (YesNoEnum.NO.getValue().equals(reserve.getRemindPatientFlag())
                    && repeatSet.add(DateUtil.beginOfDay(reserve.getReserveDate()))) {
                CureReserveInfoResponse response = getCureReserveInfoResponseByCureReserveOrder(reserve);
                list.add(response);
            }
        }
        // 更新提醒患者弹窗字段
        if (CollectionUtil.isNotEmpty(updateIds)) {
            this.update(Wrappers.<CureReserveOrder>lambdaUpdate()
                    .in(CureReserveOrder::getId, updateIds)
                    .set(CureReserveOrder::getRemindPatientFlag, YesNoEnum.YES.getValue()));
        }
        return list;
    }

    private CureReserveInfoResponse handleCreateNewReserve(CureReserveInfoRequest request, CureReserveOrder invalidReserve) {
        if (request == null) {
            log.info("创建新预约单参数为空，不需要创建");
            return null;
        }

        // 获取医生基本信息
        ReserveBaseInfoVO reserveBaseInfoVO = doctorMapper.getDoctorInfo(request.getUcDoctorId());
        Wrapper<Doctor> doctorWrapper = Wrappers.<Doctor>lambdaQuery().eq(Doctor::getUcUserId, request.getUcDoctorId());
        Doctor doctor = doctorMapper.selectOne(doctorWrapper);

        // 获取当前用户基本信息
        Patient patient = selectPatientByUcUserId(request.getUcPatientId());

        // 保存预约单主表
        CureReserveOrder cureReserveInfo = buildAndSaveReserve(request, reserveBaseInfoVO, doctor, patient);

        // 校验是否已处理  未失效的数据
        List<ReserveSourceRelation> reserveSourceRelations = reserveSourceRelationService
                .getByBusinessSource(Collections.singletonList(request.getBusinessSourceId()), request.getBusinessSourceType());
        if (CollectionUtil.isEmpty(reserveSourceRelations)) {
            log.info("该业务未绑定复诊预约单 重新创建新的预约单, request={}", request);
            // 保存绑定关系表
            buildAndSaveReserveRelation(request, cureReserveInfo);
        }
        if (CollectionUtil.isNotEmpty(reserveSourceRelations) && reserveSourceRelations.size() == 1) {
            log.info("该业务已绑定复诊记录, 需要创建后换绑到新的预约单, request={}", request);
            changeBindingReserve(request.getCreatedBy().toString(), cureReserveInfo, reserveSourceRelations.get(0));
        }
        if (CollectionUtil.isNotEmpty(reserveSourceRelations) && reserveSourceRelations.size() > 1) {
            log.error("该业务绑定了多条复诊预约单 换绑第一条 逻辑删除其他数据, reserveSourceRelations={}", reserveSourceRelations);
            ReserveSourceRelation reserveSourceRelation = reserveSourceRelations.get(0);
            changeBindingReserve(request.getCreatedBy().toString(), cureReserveInfo, reserveSourceRelation);

            // 移除第一条后其他的都逻辑删除
            reserveSourceRelations.remove(0);
            reserveSourceRelationService.logicRemove(reserveSourceRelations);
        }

        // 处理更新复诊预约单埋点 因为是修改的场景入口 所以全都处理成修改操作行为 （特殊情况当取消的为空时也不做特殊处理 即由空的诊疗记录预约单修改为新的）
        consultHandler.handleCureReserveActionRecordTrace(cureReserveInfo, request.getReserveEntry(), 1,
                CureReserveActionRecordInfo.ACTION_UPDATE, invalidReserve, cureReserveInfo.getCreatedAccountType());

        // 处理发送卡片消息及日志、待办
        handleUpdateSendMsgAndRecordLog(cureReserveInfo, request.getBusinessSourceId());

        return getCureReserveInfoResponseByCureReserveOrder(cureReserveInfo);
    }

    private void handleUpdateSendMsgAndRecordLog(CureReserveOrder cureReserveInfo, String businessSourceId) {
        // 调用日志服务，存储操作日志
        CureReserveStatusChangeRequest changeRequest = new CureReserveStatusChangeRequest();
        changeRequest.setUcUserId(cureReserveInfo.getCreatedBy()).setRole(cureReserveInfo.getCreatedAccountType());
        String remark = String.format(HealthLogConstant.REMARK_TITLE, HealthLogConstant.ARTIFICIAL_SET_REMARK);
        if (cureReserveInfo.getReserveState().equals(ReserveStateEnum.TO_CONSULT.getValue())) {
            saveReserveLog(changeRequest, cureReserveInfo, cureReserveInfo.createReserveRole(cureReserveInfo.getCreatedAccountType())
                    + "确认复诊预约单", remark, ReserveOperationEnum.RESERVE_CONFIRM_DATE);
        } else {
            saveReserveLog(changeRequest, cureReserveInfo, String.format(HealthLogConstant.RESERVE_ORDER_CREATE_OPERATION,
                            DateStrUtil.cardDateLogFormat(cureReserveInfo.getReserveDate()), cureReserveInfo.getRevisitType() != null
                                    ? RevisitTypeEnum.getValueByCode(cureReserveInfo.getRevisitType()) : RevisitTypeEnum.OFFLINE.getValue()),
                    remark, ReserveOperationEnum.INITIATE_APPOINTMENT);
        }
        // 当为医生处理时 需要发送医生待办  同时发送预约单卡片及
        if (ReserveStateEnum.TO_BE_CONTACTED.getValue() == cureReserveInfo.getReserveState()
                && CureReserveConstant.CONFIRM_TYPE_TODO.equals(cureReserveInfo.getDoctorConfirmType())) {
            // 发送mq处理待办
            sendDoctorBacklog(cureReserveInfo, cureReserveInfo.getCreatedBy(), cureReserveInfo.getCreatedAccountType());
        }
        //主状态为待患者确认，发送公众号消息
        if (Objects.equals(cureReserveInfo.getReserveState(), ReserveStateEnum.MODIFY.getValue())) {
            log.info("CureReserveOrderServiceImpl[]handleCreateNewReserve[]handleUpdateSendMsgAndRecordLog[]cureReserveOrder:{}", cureReserveInfo);
            patientFeign.sendPatientCureMessage(cureReserveInfo.getUcDoctorId(), cureReserveInfo.getUcPatientId(), cureReserveInfo.getCreatedAccountType());
        }
        //当状态为待就诊时，发送BD日程
        if (ReserveStateEnum.TO_CONSULT.getValue() == cureReserveInfo.getReserveState()) {
            doctorAssistantMqHandler.sendLeTaoTaskMqMsg(buildLeTaoTaskMqMsg(cureReserveInfo, cureReserveInfo.getUpdateBy()));
            //发送医生日程
            log.info("CureReserveOrderServiceImpl[]handleCreateNewReserve[]handleUpdateSendMsgAndRecordLog[]cureReserveInfo:{}", cureReserveInfo);
            doctorAssistantMqHandler.generateReserveSchedule(cureReserveInfo);
        }

        // 发送卡片
        // 29020:生成复诊预约单（双方都确认）.29021:待医生确认复诊预约单.29022:待患者确认复诊预约单
        // 50603:（系统消息）医生不同意预约单.50604:（系统消息）患者不同意预约单
        // 确定同意走卡片，不同意走系统消息
        dealReserveMessage(cureReserveInfo.getId(), ReserveOperationEnum.RESERVE_SUPPLEMENT_START_RESERVE.getValue());
    }

    private void changeBindingReserve(String changedByString, CureReserveOrder cureReserveInfo, ReserveSourceRelation reserveSourceRelation) {
        reserveSourceRelation.setChangedBy(changedByString).setChangedAt(new Date())
                .setReserveId(cureReserveInfo.getId()).setReserveSn(cureReserveInfo.getReserveSn());
        reserveSourceRelationService.updateById(reserveSourceRelation);
    }

    private CureReserveOrder handleCancelReserve(InvalidAndCreatReserveRequest request) {
        if (request.getCancelReserveId() == null) {
            log.info("待取消预约单ID为空，不需要取消 request={}", request);
            return null;
        }
        AssertUtils.notNull(request.getUpdateBy(), "修改人不能为空");
        AssertUtils.notTrue(request.getFailReasonType() == null, "取消原因不能为空:" + request.getFailReasonType());
        CureReserveOrder cancelReserve = this.getById(request.getCancelReserveId());
        if (cancelReserve == null) {
            log.error("未查询到待取消预约单，cancelReserveId={}", request.getCancelReserveId());
            return null;
        }
        if (cancelReserve.getReserveState() == ReserveStateEnum.CANCELLED.getValue()) {
            log.error("当前预约单状态为已取消，无需再次取消 cancelReserveId={}", request.getCancelReserveId());
            return null;
        }
        // 开始更新
        cancelReserve.setReserveState(ReserveStateEnum.CANCELLED.getValue());
        cancelReserve.setUpdateBy(request.getUpdateBy());
        cancelReserve.setFailReasonType(request.getFailReasonType());
        cancelReserve.setFailReasonContent(request.getFailReasonContent());
        cancelReserve.setUpdateAt(new Date());
        this.updateById(cancelReserve);

        // 调用日志服务，存储操作日志
        CureReserveStatusChangeRequest changeRequest = new CureReserveStatusChangeRequest();
        changeRequest.setUcUserId(request.getUpdateBy()).setRole(request.getUpdateRole());
        saveReserveLog(changeRequest, cancelReserve, request.getFailReasonContent(), request.getBusinessSourceId(), ReserveOperationEnum.RESERVE_CANCEL);
        // saveReserveLog(changeRequest, cancelReserve, "健管取消复诊预约单", request.getBusinessSourceId(), ReserveOperationEnum.RESERVE_CANCEL);

        // 处理取消后的关联业务
        doHandleCancelReserveRelation(cancelReserve, request.getUpdateRole(), request.getUpdateBy());

        // 处理关闭智能体 复诊跟踪和复诊提醒
        aiHandler.doHandleCloseIntelligentFollowup(cancelReserve.getUcDoctorId(), cancelReserve.getUcPatientId());

        return cancelReserve;
    }

    private void doHandleCancelReserveRelation(CureReserveOrder cancelReserve, Integer role, Long ucUserId) {
        //如果之前存在医生代办，取消代办RESERVE_CANCEL
        sendDoctorBacklogMessage(cancelReserve, cancelReserve.getDoctorId(), AccountTypeEnum.DOCTOR.getValue(),
                StringUtils.EMPTY,
                BacklogOperationEnum.RESERVE_CANCEL.getValue(),
                String.format(BacklogConstant.BACKLOG_CONTENT_TEMPLATE, cancelReserve.getPatientName()));

        //如果之前存在BD日程，则取消
        leTaoService.invalidTaskRemoteByUcDoctorIdAndDate(cancelReserve.getUcDoctorId(), cancelReserve.getReserveDate(), cancelReserve.getUpdateBy(), cancelReserve.getReserveDateDetail());

        // 失效工单
        invalidWorkOrder(cancelReserve, role, ucUserId);
    }

    private void invalidWorkOrder(CureReserveOrder cure, Integer updateRole, Long updateBy) {
        CureReserveChangeMqMsg cureReserveChangeMqMsg = new CureReserveChangeMqMsg();
        cureReserveChangeMqMsg.setChangeType(CureReserveChangeTypeEnum.CANCEL.getCode());
        cureReserveChangeMqMsg.setUcDoctorId(cure.getUcDoctorId());
        cureReserveChangeMqMsg.setUcPatientId(cure.getUcPatientId());
        cureReserveChangeMqMsg.setCureReserveId(cure.getId());
        cureReserveChangeMqMsg.setUserId(updateBy);
        cureReserveChangeMqMsg.setRole(updateRole);
        cureReserveChangeMqMsg.setCompleteOrInvalidWorkOrder(Boolean.TRUE);
        log.info("取消预约单发送工单失效事件：{}", cureReserveChangeMqMsg);
        mqMessageHandler.sendMsg(cureReserveChangeTopic, null, cureReserveChangeMqMsg);
    }

    @Override
    public Long getUnFinishIdByUcPatientIdAndUcDoctorIdAndDate(Long ucPatientId, Long ucDoctorId, Date startTime, Date endTime) {
        return cureReserveOrderMapper.getByUcPatientIdAndUcDoctorIdAndDate(ucPatientId, ucDoctorId, startTime, endTime, Collections.singletonList(ReserveStateEnum.TO_CONSULT.getValue()));
    }

    @Override
    public List<CureReserveOrder> getListByUcPatientIdAndUcDoctorId(Long ucPatientId, Long ucDoctorId, String startTime, String endTime) {
        return cureReserveOrderMapper.getListByUcPatientIdAndUcDoctorIdAndDate(ucPatientId, ucDoctorId, startTime, endTime, Collections.singletonList(ReserveStateEnum.TO_CONSULT.getValue()));
    }

    @Override
    public List<CureReserveOrder> getByDateAndReserveStates(Date startTime, Date endTime, List<Integer> reserveStates) {
        return cureReserveOrderMapper.getByDateAndReserveStates(startTime, endTime, reserveStates);
    }

    @Override
    public List<CureReserveOrder> getByDateAndDoctor(Date date, List<Long> doctorId) {
        LocalDateTime localDateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(date.getTime()), ZoneId.systemDefault());
        return cureReserveOrderMapper.getByDateAndDoctor(Date.from(localDateTime.with(LocalTime.MIN).atZone(ZoneId.systemDefault()).toInstant()), Date.from(localDateTime.with(LocalTime.MAX).atZone(ZoneId.systemDefault()).toInstant()), doctorId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResponse<Void> cancelReserve(CancelCureReserveRequest request) {
        log.info("CureReserveOrderServiceImpl[]cancelReserve[]request:{}", request);
        List<CureReserveOrder> cancelCureList = new ArrayList<>();
        //有预约单id，就核销当前的，没有就核销传入cancelReserveDate当日的
        if (Objects.nonNull(request.getCancelReserveId())) {
            CureReserveOrder cureReserveOrder = cureReserveOrderMapper.selectById(request.getCancelReserveId());
            if (Objects.nonNull(cureReserveOrder)) {
                cancelCureList.add(cureReserveOrder);
            }
        } else {
            //根据医生id、患者id查询、预约类型线下预约挂号、待接诊查询预约表
            List<CureReserveOrder> cureReserveOrderList = cureReserveOrderMapper.getReserveByDoctorIdAndPatientIdAndStatus(request.getUcDoctorId(), request.getUcPatientId(), ReserveStateEnum.TO_CONSULT.getValue());
            log.info("CureReserveOrderServiceImpl[]cancelReserve[]cureReserveOrderList:{}", cureReserveOrderList);
            if (CollectionUtils.isEmpty(cureReserveOrderList)) {
                log.info("CureReserveOrderServiceImpl[]cancelReserve[]cureReserveOrderList[]empty[]request:{}", request);
                return CommonResponse.success();
            }

            //数据整理
            Map<String, List<CureReserveOrder>> cureOrEffectiveOrderMap = buildCureOrEffectiveOrderMap(cureReserveOrderList, request.getCancelReserveDate());
            log.info("CureReserveOrderServiceImpl[]cancelReserve[]cureOrEffectiveOrderMap:{}", cureOrEffectiveOrderMap);
            if (cureOrEffectiveOrderMap.isEmpty()) {
                log.info("CureReserveOrderServiceImpl[]cancelReserve[]cureOrEffectiveOrderMap[]empty[]request:{}", request);
                return CommonResponse.success();
            }
            //当日，key=0；之前，key=1
            cancelCureList = cureOrEffectiveOrderMap.get(CureTodayEnum.ON_DAY.getValue().toString());
        }


        if (CollectionUtils.isEmpty(cancelCureList)) {
            return CommonResponse.success();
        }

        // 加锁控制并发
        String key = RedisKeyGenerator.genCureReserveCancelKey(request.getUcDoctorId(), request.getUcPatientId(), request.getSourceBusinessId());
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "1", 10, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.error("cancelReserve:频繁请求key:{}", key);
            return CommonResponse.fail("正在处理中，请勿频繁操作");
        }
        try {
            // 处理关闭智能体 复诊跟踪和复诊提醒
            aiHandler.doHandleBatchCloseIntelligentFollowup(cancelCureList);

            // 核销流程，批量状态变更
            List<Long> reserveIds = cancelCureList.stream().map(CureReserveOrder::getId).collect(Collectors.toList());
            updateCancelReserveListStatus(reserveIds,
                    ReserveStateEnum.CONTACTED,
                    request.getRole(),
                    request.getUcUserId());

            // 如果是待确定到核销，有效扫码数
            sendEffectScanAuditCancelMQ(request, cancelCureList);

            // 失效有效扫码工单
            sendEffectiveScanCodeInvalidEventMQ(request);

            // 复诊跟踪自动完成条件：非当下负责该工单健管  确认已复诊或修改复诊日期时间或确认无需复诊
            if (AccountTypeEnum.isDoctorAssistant(request.getRole())) {
                consultHandler.sendTrackMq(cancelCureList.get(0), WorkOrderConstant.AutoCompleteReason.RESERVE_TRACE_OTHER_DA);
            }

            //调用日志服务，存储操作日志
            saveCancelReserveLog(request, cancelCureList);

            //核销对应工单逻辑
            sendCureReserveWorkOrderChangeWriteOff(cancelCureList, request);

            // 核销复诊预约单,写入医患全病程周期埋点
            addDiseaseCourseCycleEventTrace(request.getUcDoctorId(), request.getUcPatientId(), DiseaseCourseCycleBusinessTypeEnum.VERIFICATION_RESERVE, reserveIds);

            // 核销【复诊预约】患者待办
            sendCompleteCureReserveBacklog(cancelCureList);
        } catch (Exception e) {
            log.error("CureReserveOrderServiceImpl[]cancelReserve[]error:", e);
            return CommonResponse.fail("核销流程失败");
        } finally {
            redisTemplate.delete(key);
        }
        return CommonResponse.success();
    }

    private void sendCompleteCureReserveBacklog(List<CureReserveOrder> cancelCureList) {
        for (CureReserveOrder cureReserveOrder : cancelCureList) {
            // 完成【复诊预约】患者待办
            patientBacklogHandler.sendCompleteOrInvalidPatientBacklogMq(PatientBacklogBusinessTypeEnum.CURE_RESERVE.getValue(),
                    PatientBacklogOperationEnum.COMPLETE_CURE_RESERVE.getValue(), String.valueOf(cureReserveOrder.getId()));
        }
    }

    private void sendCureReserveWorkOrderChangeWriteOff(List<CureReserveOrder> cancelCureList, CancelCureReserveRequest request) {
        for (CureReserveOrder cure : cancelCureList) {
            CureReserveChangeMqMsg cureReserveChangeMqMsg = new CureReserveChangeMqMsg();
            cureReserveChangeMqMsg.setChangeType(CureReserveChangeTypeEnum.WRITE_OFF.getCode());
            cureReserveChangeMqMsg.setUcDoctorId(cure.getUcDoctorId());
            cureReserveChangeMqMsg.setUcPatientId(cure.getUcPatientId());
            cureReserveChangeMqMsg.setCureReserveId(cure.getId());
            cureReserveChangeMqMsg.setUserId(request.getUcUserId());
            cureReserveChangeMqMsg.setRole(request.getRole());
            cureReserveChangeMqMsg.setCompleteOrInvalidWorkOrder(request.getCompleteOrInvalidWorkOrder());
            log.info("核销预约单发送工单事件：{}", cureReserveChangeMqMsg);
            mqMessageHandler.sendMsg(cureReserveChangeTopic, null, cureReserveChangeMqMsg);
        }
    }

    private void sendEffectScanAuditCancelMQ(CancelCureReserveRequest request, List<CureReserveOrder> cancelCureList) {
        // 如果是待确定到核销，有效扫码数+1
        for (CureReserveOrder reserveOrder : cancelCureList) {
            List<Integer> statesList = Arrays.asList(ReserveStateEnum.TO_BE_CONTACTED.getValue(), ReserveStateEnum.MODIFY.getValue(), ReserveStateEnum.INVALID.getValue());
            if (statesList.contains(reserveOrder.getReserveState())) {
                //查询预约单的来源，发送有效扫码逻辑
                EffectiveScanAuditMqMsg msg = new EffectiveScanAuditMqMsg();
                BeanUtils.copyProperties(reserveOrder, msg);
                msg.setAuditPersonType(EffectiveScanConstant.SYSTEM_AUDIT);
                msg.setTriggerType(EffectiveScanConstant.TRIGGER_TYPE_WRITE_OFF_CURE);
                msg.setCureReserveId(reserveOrder.getId());
                msg.setWriteOffPassFlag(EffectiveScanConstant.WRITE_OFF_TYPE);

                log.info("复诊核销发送有效扫码：{}", msg);
                mqMessageHandler.sendSelfDefineDelayMsg(auditEffectiveScanTopic, null, scanAuditDelaySeconds, msg);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommonResponse<Void> cancelReserveByWorkOrder(CancelCureReserveByWorkOrderRequest request) {
        log.info("cancelReserveByWorkOrder request:{}", request);
        Long userId = UserUtil.getUserId();
        // 1.核销预约单
        CancelCureReserveRequest cancelRequest = new CancelCureReserveRequest();
        cancelRequest.setUcDoctorId(request.getUcDoctorId());
        cancelRequest.setUcPatientId(request.getUcPatientId());
        cancelRequest.setRole(UserUtil.getRole());
        cancelRequest.setUcUserId(userId);
        cancelRequest.setSourceBusinessType(request.getCompleteCureActionType());
        cancelRequest.setSourceBusinessId(request.getCompleteCureActionId());
        cancelRequest.setWorkOrderId(request.getWorkOrderId());
        cancelRequest.setCancelReserveDate(request.getCompleteCureReserveDate());
        this.cancelReserve(cancelRequest);

        // 2.判定有效扫码
        if (request.getScanId() != null && request.getScanCureActionType() != null && request.getScanCureActionId() != null) {
            EffectiveScanBindingAndAuditRequest effectiveScanBindingAndAuditRequest = new EffectiveScanBindingAndAuditRequest();
            effectiveScanBindingAndAuditRequest.setScanId(request.getScanId());

            effectiveScanBindingAndAuditRequest.setUcDoctorId(request.getUcDoctorId());
            effectiveScanBindingAndAuditRequest.setDoctorId(request.getDoctorId());
            effectiveScanBindingAndAuditRequest.setUcPatientId(request.getUcPatientId());
            effectiveScanBindingAndAuditRequest.setPatientId(request.getPatientId());

            effectiveScanBindingAndAuditRequest.setAuditPersonType(EffectiveScanConstant.SYSTEM_AUDIT);
            effectiveScanBindingAndAuditRequest.setAuditUcUserId(userId);
            effectiveScanBindingAndAuditRequest.setTriggerType(EffectiveScanConstant.TRIGGER_TYPE_CUSTOM);
            effectiveScanBindingAndAuditRequest.setWorkOrderId(request.getWorkOrderId());
            if (Objects.equals(request.getScanCureActionType(), EffectiveScanConstant.SELSCT_RECOM)) {
                effectiveScanBindingAndAuditRequest.setRecomId(Long.valueOf(request.getScanCureActionId()));
                CureReserveDTO dto = this.getCureReserveBySource(CureReserveConstant.SOURCE_TYPE_ONLINE_PRES, request.getScanCureActionId());
                if (dto.getCureReserveId() != null) {
                    effectiveScanBindingAndAuditRequest.setCureReserveId(dto.getCureReserveId());
                    effectiveScanBindingAndAuditRequest.setCureReserveDate(dto.getReserveDate());
                    effectiveScanBindingAndAuditRequest.setCureReserveState(dto.getReserveState());
                }

                MedicationRecommendDTO recomDto = recommendFeignPro.getRecomDTOById(Long.valueOf(request.getScanCureActionId()));
                if (recomDto != null) {
                    effectiveScanBindingAndAuditRequest.setDiagnosis(recomDto.getDiagnosis());
                }
            } else if (Objects.equals(request.getScanCureActionType(), EffectiveScanConstant.SELSCT_PATIENT_DISEASE)) {
                effectiveScanBindingAndAuditRequest.setPatientDiseaseId(request.getScanCureActionId());
                CureReserveDTO dto = this.getCureReserveBySource(CureReserveConstant.SOURCE_TYPE_OFFLINE_RECORD, request.getScanCureActionId());
                if (dto.getCureReserveId() != null) {
                    effectiveScanBindingAndAuditRequest.setCureReserveId(dto.getCureReserveId());
                    effectiveScanBindingAndAuditRequest.setCureReserveDate(dto.getReserveDate());
                    effectiveScanBindingAndAuditRequest.setCureReserveState(dto.getReserveState());
                }
                PatientDiseaseDTO patientDiseaseDto = emrFeignPlus.getPatientDiseaseById(request.getScanCureActionId());
                if (patientDiseaseDto != null) {
                    effectiveScanBindingAndAuditRequest.setDiagnosis(patientDiseaseDto.getOfflineDiagnosis());
                }
            }
            financeFeignPlus.scanBinding(effectiveScanBindingAndAuditRequest);
        }
        return CommonResponse.success();
    }

    private void sendEffectiveScanCodeInvalidEventMQ(CancelCureReserveRequest request) {
        if (AccountTypeEnum.isDoctorAssistant(request.getRole())) {
            log.info("健管核销预约单，发送失效有效扫码事件：{}", request);
            EffectiveScanCodeInvalidMqMsg msg = new EffectiveScanCodeInvalidMqMsg();
            msg.setUcDoctorId(request.getUcDoctorId());
            msg.setUcPatientId(request.getUcPatientId());
            msg.setReason(WorkOrderConstant.AutoCompleteReason.EFFECT_SCAN_OTHER_FINISH);
            mqMessageHandler.sendMsg(doctorAssistantTopic, effectiveScanCodeInvalidEventTag, msg);
        }
    }

    @Override
    public CureReserveOrderVO getCureReserveByBusinessSourceId(String businessSourceId) {
        log.info("CureReserveOrderServiceImpl[]getCureReserveByBusinessSourceId[]businessSourceId:{}", businessSourceId);
        Ensure.that(businessSourceId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);

        List<ReserveSourceRelation> reserveSourceRelations = reserveSourceRelationService.getByBusinessSource(Collections.singletonList(businessSourceId), null);
        if (CollectionUtil.isEmpty(reserveSourceRelations)) {
            return null;
        }
        CureReserveOrder cureReserveOrder = this.getById(reserveSourceRelations.get(0).getReserveId());
        if (cureReserveOrder == null) {
            log.info("根据ID未查询到记录 CureReserveOrderServiceImpl[]getCureReserveByBusinessSourceId={},reserveId={}", businessSourceId, reserveSourceRelations.get(0).getReserveId());
            return null;
        }
//        CureReserveOrder cureReserveOrder = this.baseMapper.selectOne(new LambdaQueryWrapper<CureReserveOrder>()
//                .eq(CureReserveOrder::getBusinessSourceId, businessSourceId).eq(CureReserveOrder::getIsDeleted, Boolean.FALSE));
        CureReserveOrderVO cureReserveOrderVO = BeanUtil.toBean(cureReserveOrder, CureReserveOrderVO.class);
        cureReserveOrderVO.setReserveDate(DateUtil.format(cureReserveOrder.getReserveDate(), "yyyy-MM-dd"));
        return cureReserveOrderVO;
    }

    @Override
    public CommonResponse<Boolean> checkReversedConfirm(ReservedConfirmRequest cureReserveConfirmRequest) {
        log.info("CureReserveOrderServiceImpl[]checkReversedConfirm[]request:{}", cureReserveConfirmRequest);
        //查询用户类型，复诊预约单信息
        Integer role = UserUtil.getRole();
        Long ucUserId = UserUtil.getUserId();
        cureReserveConfirmRequest.setRole(role);
        cureReserveConfirmRequest.setUserId(ucUserId);
        CureReserveOrder cureReserveOrder = this.baseMapper.selectById(cureReserveConfirmRequest.getReserveId());
        if (Objects.isNull(role) || Objects.isNull(ucUserId) || Objects.isNull(cureReserveOrder)) {
            log.error("CureReserveOrderServiceImpl[]checkReversedConfirm[]is null request:{}", cureReserveConfirmRequest);
            return CommonResponse.fail("对应预约单不存在");
        }

        //限制预约单状态
        if (Boolean.FALSE.equals(checkCureReserveState(cureReserveOrder.getReserveState()))) {
            log.error("CureReserveOrderServiceImpl[]checkReversedConfirm[]checkCureReserveState[]fail[]reserveState：{}", cureReserveOrder.getReserveState());
            return CommonResponse.fail("预约单状态已变更，无法操作");
        }

        //根据用户判断状态
        if (Boolean.FALSE.equals(checkCureReserveStatus(role, cureReserveOrder,null))) {
            log.error("CureReserveOrderServiceImpl[]checkReversedConfirm[]checkCureReserveStatus[]fail[]role:{}request：{}", role, cureReserveConfirmRequest);
            return CommonResponse.fail("您已操作过该信息，请查看复诊日程表");
        }
        return CommonResponse.success();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reversedConfirmBatch(List<ReservedConfirmV2Request> cureReserveConfirmListRequest) throws BusinessException {
        log.info("批量完成复诊时间确认 reversedConfirmBatch :{}", cureReserveConfirmListRequest);
        for (ReservedConfirmV2Request reservedConfirmRequest : cureReserveConfirmListRequest) {
            reversedConfirm(BeanUtil.toBean(reservedConfirmRequest, ReservedConfirmRequest.class), false);
        }

        doctorAssistantFeignPlus.batchCompleteSubTask(buildCompleteSubTaskRequest(cureReserveConfirmListRequest));
    }

    private List<CompleteSubTaskRequest> buildCompleteSubTaskRequest(List<ReservedConfirmV2Request> cureReserveConfirmListRequest) {
        List<CompleteSubTaskRequest> completeSubTaskRequests = new ArrayList<>();

        for (ReservedConfirmV2Request reservedConfirmRequest : cureReserveConfirmListRequest) {
            CompleteSubTaskRequest completeSubTaskRequest = new CompleteSubTaskRequest();
            completeSubTaskRequest.setTaskId(reservedConfirmRequest.getTaskId());
            completeSubTaskRequest.setFinishFlag(Optional.ofNullable(reservedConfirmRequest.getFinishFlag()).orElse(SubTaskFinishFlagEnum.MANUAL.getCode()));
            completeSubTaskRequest.setOperatorEnum(OperatorConstant.CONFIRM_FOLLOWUP_TIME);
            completeSubTaskRequest.setSubTaskBusinessType(SubTaskBusinessTypeEnum.BD_CURE_RESERVE_ORDER.getCode());
            completeSubTaskRequest.setExtendedFields(JSON.toJSONString(reservedConfirmRequest));
            completeSubTaskRequests.add(completeSubTaskRequest);
        }
        return completeSubTaskRequests;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean reversedConfirm(ReservedConfirmRequest cureReserveConfirmRequest, boolean completeSubTaskFlag) {

        // 加锁控制并发 防止医生和销售同时处理  简单起见 所有操作都加锁
        String key = RedisKeyGenerator.genCureReserveChangeKey(cureReserveConfirmRequest.getReserveId());
        // 不存在时赋值 value 并设置过期时间  如果成功，则继续  如果不成功，说明有正在执行的操作
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(key, "DEALING", 10, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.error("当前正在并发处理中，请稍后再试, redisKey={}", key);

            if (completeSubTaskFlag) {
                log.error("预约单正在处理 ,跳过此预约单 cureReserveConfirmRequest:{}", cureReserveConfirmRequest);
                return Boolean.FALSE;
            }
            throw new BusinessException("当前正在并发处理中，请稍后再试");
        }

        try {

            log.info("CureReserveOrderServiceImpl[]reversedConfirm[]cureReserveConfirmRequest:{}", cureReserveConfirmRequest);
            if (Objects.isNull(cureReserveConfirmRequest.getReserveId()) && CollectionUtils.isEmpty(cureReserveConfirmRequest.getReserveIdList())) {
                log.info("CureReserveOrderServiceImpl[]reversedConfirm[]参数不合法:{}", cureReserveConfirmRequest);
                return Boolean.FALSE;
            }
            //整合日期，保留最后值ReserveDate
            buildReserveDate(cureReserveConfirmRequest);
            //校验是否修改，并获取校验通过的复诊预约单（预约单状态校验）
            List<Long> reserveIds = getReserveIds(cureReserveConfirmRequest);
            log.info("CureReserveOrderServiceImpl[]reversedConfirm[]reserveIds:{}", reserveIds);
            if (CollectionUtils.isEmpty(reserveIds)) {
                log.info("校验是否修改，并获取校验通过的复诊预约单均修改cureReserveConfirmRequest:{} completeSubTaskFlag:{}", cureReserveConfirmRequest, completeSubTaskFlag);
                return Boolean.FALSE;
            }

            Long sendNum = 0L;
            for (Long doIds : reserveIds) {
                cureReserveConfirmRequest.setReserveId(doIds);
                doReversedConfirm(cureReserveConfirmRequest, sendNum);
                sendNum++;
            }

            if (completeSubTaskSwitch && completeSubTaskFlag && !cureReserveConfirmRequest.getConfirmed()) {
                CompleteSubTaskRequest completeSubTaskRequest = new CompleteSubTaskRequest();
                completeSubTaskRequest.setBusinessId(reserveIds.get(0).toString());
                completeSubTaskRequest.setFinishFlag(Optional.ofNullable(cureReserveConfirmRequest.getFinishFlag()).orElse(SubTaskFinishFlagEnum.AUTO.getCode()));
                completeSubTaskRequest.setOperatorEnum(OperatorConstant.CONFIRM_FOLLOWUP_TIME);
                completeSubTaskRequest.setSubTaskBusinessType(SubTaskBusinessTypeEnum.BD_CURE_RESERVE_ORDER.getCode());
                completeSubTaskRequest.setExtendedFields(JSON.toJSONString(cureReserveConfirmRequest));
                doctorAssistantFeignPlus.batchCompleteSubTask(Collections.singletonList(completeSubTaskRequest));
            }
            return Boolean.TRUE;
        } catch (Exception e) {
            log.error("复诊预约单流转失败e:{}", e);
            throw new BusinessException(e.getMessage());
        } finally {
            redisTemplate.delete(key);
        }
    }

    /**
     * 添加全病程周期核销的标记，仅增加埋点数据
     * <p/> 1、核销复诊预约单   2、无需复诊
     *
     * @author liuqiuyi
     * @date 2024/11/15 19:40
     */
    private void addDiseaseCourseCycleEventTrace(Long ucDoctorId, Long ucPatientId, DiseaseCourseCycleBusinessTypeEnum courseCycleBusinessTypeEnum, List<Long> businessSourceIdIds) {
        AddDiseaseCourseCycleEventTraceDto addDiseaseCourseCycleEventTraceDto = AddDiseaseCourseCycleEventTraceDto.builder()
                .ucDoctorId(ucDoctorId)
                .ucPatientId(ucPatientId)
                .businessSourceId(CollectionUtil.join(businessSourceIdIds, "|"))
                .courseCycleBusinessTypeEnum(courseCycleBusinessTypeEnum)
                .businessTime(LocalDateTime.now())
                .build();
        addDiseaseCourseCycleEventTraceFactory.sendEvent(addDiseaseCourseCycleEventTraceDto);
    }

    private List<Long> getReserveIds(ReservedConfirmRequest cureReserveConfirmRequest) {
        // 获取所有的预约 ID
        List<Long> reserveIdList = new ArrayList<>();
        if (Objects.nonNull(cureReserveConfirmRequest.getReserveId())) {
            reserveIdList.add(cureReserveConfirmRequest.getReserveId());
        }
        if (!CollectionUtils.isEmpty(cureReserveConfirmRequest.getReserveIdList())) {
            reserveIdList.addAll(cureReserveConfirmRequest.getReserveIdList());
        }


        reserveIdList = reserveIdList.stream().distinct().collect(Collectors.toList());
        List<Integer> limitReserveStateList = Arrays.asList(
                ReserveStateEnum.TO_BE_CONTACTED.getValue(),
                ReserveStateEnum.MODIFY.getValue(),
                ReserveStateEnum.TO_CONSULT.getValue(),
                ReserveStateEnum.INVALID.getValue());
        // 判定为修改，查询日期、时段、复诊方式都未修改的排查
        if (Boolean.FALSE.equals(cureReserveConfirmRequest.getConfirmed()) && !Boolean.TRUE.equals(cureReserveConfirmRequest.getIsCancel())) {
            // 查询
            List<CureReserveOrder> cureList = cureReserveOrderMapper.getCureReserveDTOByIdList(reserveIdList);
            log.info("查询预约单状态是否修改cureReserveConfirmRequest:{} cureList：{}", cureReserveConfirmRequest, cureList);
            reserveIdList = reserveIdList.stream()
                    .filter(id -> cureList.stream().noneMatch(cure ->
                            Objects.equals(cure.getId(), id) &&
                                    Objects.equals(cure.getReserveDate(), cureReserveConfirmRequest.getReserveDate()) &&
                                    Objects.equals(cure.getReserveDateDetail(), cureReserveConfirmRequest.getReserveDateDetail()) &&
                                    Objects.equals(cure.getRevisitType(), cureReserveConfirmRequest.getRevisitType())
                    ))
                    .collect(Collectors.toList());

            if (CollectionUtils.isNotEmpty(reserveIdList)) {
                // 添加状态过滤逻辑：只保留状态在limitReserveStateList中的reserveId
                reserveIdList = reserveIdList.stream()
                        .filter(id -> cureList.stream().anyMatch(cure ->
                                limitReserveStateList.contains(cure.getReserveState()) && Objects.equals(cure.getId(), id)
                        ))
                        .collect(Collectors.toList());
            }
        }
        return reserveIdList;
    }

    private void doReversedConfirm(ReservedConfirmRequest cureReserveConfirmRequest, Long sendNum) {
        //查询用户类型，复诊预约单信息
        Integer role = Objects.isNull(cureReserveConfirmRequest.getRole()) ? UserUtil.getRole() : cureReserveConfirmRequest.getRole();
        Long ucUserId = Objects.isNull(cureReserveConfirmRequest.getUserId()) ? UserUtil.getUserId() : cureReserveConfirmRequest.getUserId();
        cureReserveConfirmRequest.setRole(role);
        cureReserveConfirmRequest.setUserId(ucUserId);
        CureReserveOrder cureReserveOrder = this.baseMapper.selectById(cureReserveConfirmRequest.getReserveId());
        CureReserveOrder beforeModifyInfo = BeanMapper.map(cureReserveOrder, CureReserveOrder.class);
        cureReserveOrder.setSource(cureReserveConfirmRequest.getSource());
        cureReserveOrder.setPatientName(cureReserveConfirmRequest.getPatientName());
        cureReserveOrder.setGender(cureReserveConfirmRequest.getPatientGender());
        cureReserveOrder.setAge(cureReserveConfirmRequest.getPatientAge());
        cureReserveOrder.setSourceFlagAi(cureReserveConfirmRequest.getSourceFlagAi());
        cureReserveOrder.setAiConfirmTime(Objects.nonNull(cureReserveConfirmRequest.getSourceFlagAi()) && cureReserveConfirmRequest.getSourceFlagAi() == 1 ? new Date() : null);
        if (cureReserveOrder.getPatientProfileId() == null || cureReserveOrder.getPatientProfileId() <= 0) {
            log.info("完善患者信息 更新就诊人 cureReserveId={}, patientProfileId={}", cureReserveOrder.getId(), cureReserveConfirmRequest.getPatientProfileId());
            cureReserveOrder.setPatientProfileId(cureReserveConfirmRequest.getPatientProfileId());
        }
        cureReserveOrder.setConfirmInAI(cureReserveConfirmRequest.getAiImport());
        log.info("CureReserveOrderServiceImpl[]reversedConfirm[]cureReserveOrder:{}", cureReserveOrder);
        if (Objects.isNull(role) || Objects.isNull(ucUserId) || Objects.isNull(cureReserveOrder)) {
            log.error("CureReserveOrderServiceImpl[]reversedConfirm[]is null cureReserveConfirmRequest:{}", cureReserveConfirmRequest);
            throw new BusinessException("对应预约单不存在");
        }
        try {
            //根据用户判断状态
            if (Boolean.FALSE.equals(checkCureReserveStatus(role, cureReserveOrder,cureReserveConfirmRequest.getAiImport()))) {
                log.error("CureReserveOrderServiceImpl[]reversedConfirm[]checkCureReserveStatus[]fail[]role:{}cureReserveOrder：{}", role, cureReserveConfirmRequest);
                throw new BusinessException("您已操作过该信息，请查看复诊日程表");
            }
            //命中状态
            ReservedUpdateConfirmDTO updateConfirmDTO = new ReservedUpdateConfirmDTO();
            //主要逻辑
            //根据各状态进行判断赋值和操作
            buildCureReserveOrderThroughStatus(cureReserveConfirmRequest, cureReserveOrder, updateConfirmDTO);
            if (Objects.isNull(updateConfirmDTO.getSwitchCaseBoolean()) || Boolean.FALSE.equals(updateConfirmDTO.getSwitchCaseBoolean())) {
                log.warn("CureReserveOrderServiceImpl[]reversedConfirm[]updateMiss[]cureReserveConfirmRequest:{}", cureReserveConfirmRequest);
                return;
            }
            //更新复诊表
            cureReserveOrder.setUpdateAt(new Date());
            cureReserveOrder.setUpdateBy(ucUserId);
            cureReserveOrder.setRemark(cureReserveConfirmRequest.getRemark());
            log.info("CureReserveOrderServiceImpl[]reversedConfirm[]update[]cureReserveOrder:{}", cureReserveOrder);
            if (Objects.isNull(cureReserveOrder.getSource()) || WorkOrderConstant.SOURCE_PERSON != cureReserveOrder.getSource()) {
                if (ObjectUtil.isNotNull(cureReserveOrder.getReserveState()) && ObjectUtil.equal(cureReserveOrder.getReserveState(), ReserveStateEnum.TO_CONSULT.getValue()) && cureReserveOrder.getReserveDateConfirmTime().before(DateUtil.parse("2000-01-01", DatePattern.NORM_DATE_PATTERN))) {
                    cureReserveOrder.setReserveDateConfirmTime(com.drstrong.health.common.utils.DateUtil.getCurrentDate());
                }
                this.baseMapper.updateById(cureReserveOrder);
            }
            // 处理修改复诊日期埋点
            if (Boolean.TRUE.equals(cureReserveConfirmRequest.isEventTraceFlag())) {
                eventTraceSDK.preSaveBusinessEventRecord(new CureReserveModifyEvent(), new CureReserveModifyEventRecordFactory(beforeModifyInfo, cureReserveOrder, role, adAssistantFeignClient));
                // 因为要重复调用, 所以需要将此参数重新置为false
                cureReserveConfirmRequest.setEventTraceFlag(false);
            }

            if (Objects.equals(cureReserveConfirmRequest.getAiImport(),SourceFlagAiEnum.IS_AI.getCode())){
                cureReserveConfirmRequest.setReserveEntry(ReserveEntryEnum.RESERVE_ENTRY_UPDATE_AI_DATE.getValue());
            }
            // 处理创建预约单的埋点
            consultHandler.handleCureReserveActionRecordTrace(cureReserveOrder, cureReserveConfirmRequest.getReserveEntry(), 1, CureReserveActionRecordInfo.ACTION_UPDATE, beforeModifyInfo, role);

            //调用日志服务，存储操作日志
            CureReserveStatusChangeRequest changeRequest = new CureReserveStatusChangeRequest();
            changeRequest.setRole(role);
            changeRequest.setUcUserId(ucUserId);
            changeRequest.setOperatorType(updateConfirmDTO.getOperationEnum().getValue());
            changeRequest.setAiImport(cureReserveConfirmRequest.getAiImport());
            changeRequest.setSourceFlagAi(cureReserveConfirmRequest.getSourceFlagAi());
            Integer remarkSource = ReserveOperationEnum.UPDATE_CONFIRM_DATE.equals(updateConfirmDTO.getOperationEnum()) ? CureHealthLogRemarkSourceEnum.UPDATE_CURE.getCode() : CureHealthLogRemarkSourceEnum.CONFIRM_CURE.getCode();
            String remark = buildHealthLogRemark(remarkSource, null, cureReserveOrder.getReserveType(), null, null, cureReserveConfirmRequest.getSourceFlagAi(), cureReserveConfirmRequest.getSyncCureDay());
            saveReserveLog(changeRequest, cureReserveOrder, getLogOperation(updateConfirmDTO, cureReserveOrder), remark, updateConfirmDTO.getOperationEnum());
            //发送卡片、系统消息、代办、日程、工单
            cureReserveOrder.setRole(role);
            cureReserveOrder.setUcUserId(ucUserId);
            sendMessage(cureReserveOrder, cureReserveConfirmRequest, changeRequest, sendNum);

            // 如果是无需复诊,写入医患的全病程周期埋点
            if (ObjectUtil.equals(Boolean.TRUE, cureReserveConfirmRequest.getIsCancel())) {
                addDiseaseCourseCycleEventTrace(cureReserveOrder.getUcDoctorId(), cureReserveOrder.getUcPatientId(), DiseaseCourseCycleBusinessTypeEnum.NO_NEED_RESERVE, Lists.newArrayList(cureReserveOrder.getId()));
            }
            // 新五项数据-有效扫码判定
            sendNewDataEffectiveScanMQ(cureReserveOrder);

            //待就诊患者加入陪诊列表
            addOfflineAccompany(cureReserveOrder, cureReserveConfirmRequest.getIsCancel(), ucUserId);

            // 完成【复诊预约】患者待办
            patientBacklogHandler.sendCompleteOrInvalidPatientBacklogMq(PatientBacklogBusinessTypeEnum.CURE_RESERVE.getValue(),
                    PatientBacklogOperationEnum.COMPLETE_CURE_RESERVE.getValue(), String.valueOf(cureReserveOrder.getId()));

            // 确认复诊，生成【复诊提醒】患者待办
            if (ObjectUtil.notEqual(Boolean.TRUE, cureReserveConfirmRequest.getIsCancel())) {
                patientBacklogHandler.sendCreateCureRemindBacklogMq(cureReserveOrder.getUcPatientId(), cureReserveOrder.getUcDoctorId(),
                        String.valueOf(cureReserveOrder.getId()), cureReserveOrder.getSimpleDateReserveTime());
            }

            //ai轨迹埋点
            aiTrack(cureReserveConfirmRequest, role, cureReserveOrder);

            // 处理关闭智能体 复诊跟踪和复诊提醒
            aiHandler.doHandleCloseIntelligentFollowup(cureReserveOrder.getUcDoctorId(), cureReserveOrder.getUcPatientId());

            //不存在待患者确认预约单 结束智能体
            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronizationAdapter() {
                        @Override
                        public void afterCommit() {
                            dealCloseAiFollowupDateUnConfirm(cureReserveOrder.getUcDoctorId(), cureReserveOrder.getUcPatientId());
                        }
                    }
            );

        } catch (Exception e) {
            log.error("复诊预约单流转失败e:{}", e);
            throw new BusinessException(e.getMessage());
        } finally {
            //更新卡片消息
            log.info("CureReserveOrderServiceImpl[]reversedConfirm[]updateIM[]cureReserveConfirmRequest:{} cureReserveOrder：{}", cureReserveConfirmRequest, cureReserveOrder);
            if (Objects.nonNull(cureReserveConfirmRequest.getMessageId())) {
                imServiceApi.updateReversedConfirmStatus(Long.valueOf(cureReserveConfirmRequest.getMessageId()), cureReserveOrder.getReserveState());
            }
        }
    }

    private void aiTrack(ReservedConfirmRequest cureReserveConfirmRequest, Integer role, CureReserveOrder cureReserveOrder) {
        try {
            String eventDesc = null;
            if (Objects.nonNull(cureReserveConfirmRequest.getSourceFlagAi()) && cureReserveConfirmRequest.getSourceFlagAi() == 1) {
                if (Objects.nonNull(cureReserveConfirmRequest.getConfirmed()) && cureReserveConfirmRequest.getConfirmed()) {
                    eventDesc = AITrackEnum.CONFIRM_REVISIT_DATE_BY_AI.getDesc();
                }
            } else if (AccountTypeEnum.isPatient(role)) {
                if (Objects.nonNull(cureReserveConfirmRequest.getConfirmed()) && cureReserveConfirmRequest.getConfirmed()) {
                    eventDesc = AITrackEnum.CONFIRM_REVISIT_DATE.getDesc();
                }
                if (Objects.nonNull(cureReserveConfirmRequest.getConfirmed()) && !cureReserveConfirmRequest.getConfirmed() && Objects.nonNull(cureReserveConfirmRequest.getReserveDate())) {
                    Date reserveDate = cureReserveConfirmRequest.getReserveDate();
                    Integer revisitType = cureReserveConfirmRequest.getRevisitType();
                    Integer reserveDateDetail = cureReserveConfirmRequest.getReserveDateDetail();
                    String revisitTypeStr = revisitType == 1 ? "线上问诊" : "线下就诊";
                    String reserveDateStr = DateUtil.format(reserveDate, DatePattern.NORM_DATE_PATTERN);
                    String amAndPmStr = reserveDateDetail == 1 ? "上午" : "下午";
                    int dayOfWeek = DateUtil.dayOfWeek(reserveDate);
                    String weekDayStr = WEEK_DAYS[dayOfWeek - 1];
                    eventDesc = AITrackEnum.MODIFY_REVISIT_DATE.getDesc() + reserveDateStr + " （" + weekDayStr + "） " + amAndPmStr + " " + revisitTypeStr + " 遵医嘱复诊";
                }
            }
            if (eventDesc != null) {
                eventTraceSDK.preSaveBusinessEventRecord(new AiTrackEvent(AiSceneCodeWorkOrderTypeEnum.FOLLOWUP_DATE_UN_CONFIRM_ISSUANCE.getName()),
                        new AiTrackEventRecordFactory(
                                cureReserveOrder.getUcDoctorId(),
                                cureReserveOrder.getUcPatientId(),
                                AiSceneCodeWorkOrderTypeEnum.FOLLOWUP_DATE_UN_CONFIRM_ISSUANCE.getName(),
                                aiAssistantFeignPlus,
                                eventDesc));
            }
        } catch (Exception e) {
            log.error("ai处理轨迹埋点异常", e);
        }
    }

    /**
     * 不存在待患者确认的预约单则结束智能体
     *
     * @param ucDoctorId
     * @param ucPatientId
     */
    private void dealCloseAiFollowupDateUnConfirm(Long ucDoctorId, Long ucPatientId) {
        CureReserveInfoResponse cureReserveInfoResponse = cureReserveOrderService.selectCureRecently(ucPatientId, ucDoctorId);
        if (Objects.isNull(cureReserveInfoResponse)) {
            aiHandler.doHandleCloseIntelligentUnconfirmedFollowup(ucDoctorId, ucPatientId);
            return;
        }
        if (Objects.equals(cureReserveInfoResponse.getReserveState(), CureReserveConstant.RESERVE_STATE_PATIENT)) {
            log.info("存在待患者确认预约单,不关闭智能体");
            return;
        }
        aiHandler.doHandleCloseIntelligentUnconfirmedFollowup(ucDoctorId, ucPatientId);
    }

    private String getLogOperation(ReservedUpdateConfirmDTO updateConfirmDTO, CureReserveOrder cureReserveOrder) {
        String logOperation = "";
        if (ReserveOperationEnum.UPDATE_CONFIRM_DATE.equals(updateConfirmDTO.getOperationEnum())) {
            logOperation = String.format(HealthLogConstant.RESERVE_ORDER_UPDATE_OPERATION, DateStrUtil.cardDateLogFormat(cureReserveOrder.getReserveDate()), RevisitTypeEnum.getValueByCode(cureReserveOrder.getRevisitType()));
        } else if (ReserveOperationEnum.RESERVE_CONFIRM_DATE.equals(updateConfirmDTO.getOperationEnum())) {
            logOperation = String.format(HealthLogConstant.RESERVE_CONFIRM_DATE_OPERATION, updateConfirmDTO.getOperationEnum().getDesc(), DateStrUtil.cardDateLogFormat(cureReserveOrder.getReserveDate()), RevisitTypeEnum.getValueByCode(cureReserveOrder.getRevisitType()));
        } else {
            logOperation = updateConfirmDTO.getOperationEnum().getDesc();
        }
        return logOperation;
    }


    private void sendNewDataEffectiveScanMQ(CureReserveOrder cureReserveOrder) {
        List<ReserveSourceRelation> reserveSourceRelations = reserveSourceRelationService.getByReserveId(cureReserveOrder.getId());
        if (CollectionUtil.isEmpty(reserveSourceRelations)) {
            log.info("新五项数据-有效扫码判定-为查询到预约单来源信息,cureReserveOrder:{}", JSON.toJSONString(cureReserveOrder));
            return;
        }
        ReserveSourceRelation reserveSourceRelation = reserveSourceRelations.get(0);
        ScanCodeRewardMqMsg msg = new ScanCodeRewardMqMsg();
        msg.setBusinessId(reserveSourceRelation.getBusinessId());
        // 预约单来源表1：门诊病历 2：处方  扫码绑定表2：处方  3：门诊病历
        Integer businessType;
        if (CureReserveConstant.SOURCE_TYPE_OFFLINE_RECORD.equals(reserveSourceRelation.getBusinessType())) {
            businessType = EffectiveScanConstant.TRIGGER_TYPE_PATIENT_DISEASE;
        } else if (CureReserveConstant.SOURCE_TYPE_ONLINE_PRES.equals(reserveSourceRelation.getBusinessType())) {
            businessType = EffectiveScanConstant.TRIGGER_TYPE_RECOM;
        } else {
            log.info("新五项数据-有效扫码判定-预约单来源既不是处方也不是门诊病历,reserveSourceRelation:{}", JSON.toJSONString(reserveSourceRelation));
            return;
        }
        msg.setBusinessType(businessType);
        mqMessageHandler.sendSelfDefineDelayMsg(newFiveDataScanCodeRewardTopic, null, MqDelayLevelEnum._10_SECOND.getDelayLevel(), msg);

    }

    private void createFollowupDateDisagreeWorkOrder(CureReserveOrder cureReserveOrder, Integer roleType) {
        if (AccountTypeEnum.isDoctorAssistant(roleType) || AccountTypeEnum.isAssistant(roleType)) {
            log.info("健管或bd不同意复诊日期，不生成工单，参数为：{}", cureReserveOrder);
            return;
        }
        log.info("{}不同意复诊日期，生成工单，参数为：{}", AccountTypeEnum.getDescriptionByValue(roleType), cureReserveOrder);
        FollowupDateDisagreeOrUnConfirmCreateMqMsg msg = new FollowupDateDisagreeOrUnConfirmCreateMqMsg();
        msg.setCureReserveId(cureReserveOrder.getId());
        msg.setDoctorId(cureReserveOrder.getDoctorId());
        msg.setUcDoctorId(cureReserveOrder.getUcDoctorId());
        msg.setPatientId(cureReserveOrder.getPatientId());
        msg.setUcPatientId(cureReserveOrder.getUcPatientId());
        msg.setAccountType(roleType);
        mqMessageHandler.sendMsg(doctorAssistantTopic, followupDateDisagreeCreateEventTag, msg);
    }

    public void buildCureReserveOrderThroughStatus(ReservedConfirmRequest cureReserveConfirmRequest, CureReserveOrder cureReserveOrder, ReservedUpdateConfirmDTO updateConfirmDTO) {
        updateConfirmDTO.setSwitchCaseBoolean(Boolean.TRUE);
        if (Objects.equals(AccountTypeEnum.PATIENT.getValue(), cureReserveConfirmRequest.getRole())) {
            // 患者 开方/补充诊疗记录修改预约单信息的，如果复诊类型是线上问诊的，默认同意 全病程1.9.2
            if (Objects.equals(CURE_PATIENT_UPDATE_SOURCE, cureReserveConfirmRequest.getSource())) {
                cureReserveConfirmRequest.setConfirmed(true);
            }
            //患者
            if (Objects.equals(Boolean.TRUE, cureReserveConfirmRequest.getConfirmed())) {
                //患者同意
                log.info("CureReserveOrderServiceImpl[]reversedConfirm[]TRUE_1[]cureReserveConfirmRequest:{}", cureReserveConfirmRequest);
                cureReserveOrder.setPatientConfirmType(CureReserveConstant.CONFIRM_TYPE_AGREE);
                //是否取消复诊（无需复诊）
                if (Objects.nonNull(cureReserveConfirmRequest.getIsCancel()) && Objects.equals(Boolean.TRUE, cureReserveConfirmRequest.getIsCancel())) {
                    cureReserveOrder.setReserveState(ReserveStateEnum.CANCELLED.getValue());
                    updateConfirmDTO.setOperationEnum(ReserveOperationEnum.SETTING_NONEED_CONFIRM);
                } else {
                    cureReserveOrder.setReserveState(ReserveStateEnum.TO_CONSULT.getValue());
                    updateConfirmDTO.setOperationEnum(ReserveOperationEnum.RESERVE_CONFIRM_DATE);
                    if (Objects.nonNull(cureReserveConfirmRequest.getReserveDateDetail())) {
                        cureReserveOrder.setDoctorIntentionDateDetail(cureReserveOrder.getReserveDateDetail());
                        cureReserveOrder.setReserveDateDetail(cureReserveConfirmRequest.getReserveDateDetail());
                    }
                    if (Objects.nonNull(cureReserveConfirmRequest.getRevisitType())) {
                        cureReserveOrder.setRevisitType(cureReserveConfirmRequest.getRevisitType());
                    }
                    if (Objects.nonNull(cureReserveConfirmRequest.getReserveDate())) {
                        cureReserveOrder.setDoctorIntentionDate(cureReserveOrder.getReserveDate());
                        cureReserveOrder.setReserveDate(cureReserveConfirmRequest.getReserveDate());
                    }
                    // 发送mq审核有效扫码
                    sendEffectiveScanAuditMQ(cureReserveOrder);
                }
                // 患者点击确认  自动完成复诊提醒未确认工单
                consultHandler.sendUnConfirmMq(cureReserveOrder, WorkOrderConstant.AutoCompleteReason.RESERVE_UNCONFIRM_DOCTOR_OR_PATIENT);
            } else if (Objects.equals(Boolean.FALSE, cureReserveConfirmRequest.getConfirmed())) {
                //患者不同意
                log.info("CureReserveOrderServiceImpl[]reversedConfirm[]FALSE_1[]cureReserveConfirmRequest:{}", cureReserveConfirmRequest);
                //是否取消复诊（无需复诊）
                if (Objects.nonNull(cureReserveConfirmRequest.getIsCancel()) && Objects.equals(Boolean.TRUE, cureReserveConfirmRequest.getIsCancel())) {
                    cureReserveOrder.patientConfirm(YesNoEnum.NO.getValue(), YesNoEnum.YES.getValue(),cureReserveConfirmRequest.getAiImport());
                    cureReserveOrder.setFailReasonType(FailReasonTypeEnum.CANCEL_DATE_OTHER.getValue());
                    //updateConfirmDTO.setOperationEnum(ReserveOperationEnum.RESERVE_UN_CONFIRM_DATE);
                    updateConfirmDTO.setOperationEnum(ReserveOperationEnum.SETTING_NONEED_CONFIRM);
                } else {
                    cureReserveOrder.patientConfirm(YesNoEnum.NO.getValue(), null,null);
                    if (Objects.nonNull(cureReserveConfirmRequest.getReserveDate())) {
                        cureReserveOrder.setDoctorIntentionDate(cureReserveOrder.getReserveDate());
                        cureReserveOrder.setReserveDate(cureReserveConfirmRequest.getReserveDate());
                    }
                    //判断取消和修改复诊日期
                    if (Objects.nonNull(cureReserveConfirmRequest.getConfirmed()) && Objects.equals(Boolean.FALSE, cureReserveConfirmRequest.getConfirmed())) {
                        if (Objects.equals(Boolean.TRUE, cureReserveConfirmRequest.getIsCancel())) {
                            updateConfirmDTO.setOperationEnum(ReserveOperationEnum.CANCEL_CONFIRM_DATE);
                        }
                        if (Objects.isNull(cureReserveConfirmRequest.getIsCancel()) || Objects.equals(Boolean.FALSE, cureReserveConfirmRequest.getIsCancel())) {
                            updateConfirmDTO.setOperationEnum(ReserveOperationEnum.UPDATE_CONFIRM_DATE);
                        }
                    }
                    if (Objects.nonNull(cureReserveConfirmRequest.getReserveDateDetail())) {
                        cureReserveOrder.setDoctorIntentionDateDetail(cureReserveOrder.getReserveDateDetail());
                        cureReserveOrder.setReserveDateDetail(cureReserveConfirmRequest.getReserveDateDetail());
                    }
                    if (Objects.nonNull(cureReserveConfirmRequest.getRevisitType())) {
                        cureReserveOrder.setRevisitType(cureReserveConfirmRequest.getRevisitType());
                    }
                    //updateConfirmDTO.setOperationEnum(ReserveOperationEnum.RESERVE_UN_CONFIRM_DATE);
//                    updateConfirmDTO.setOperationEnum(ReserveOperationEnum.CANCEL_OR_UPDATE_CONFIRM_DATE);
                }
            }
        } else if (Objects.equals(AccountTypeEnum.DOCTOR.getValue(), cureReserveConfirmRequest.getRole())) {
            //医生
            if (Objects.equals(Boolean.TRUE, cureReserveConfirmRequest.getConfirmed())) {
                //医生同意
                log.info("CureReserveOrderServiceImpl[]reversedConfirm[]TRUE_2[]cureReserveConfirmRequest:{}", cureReserveConfirmRequest);
                updateConfirmDTO.setOperationEnum(ReserveOperationEnum.RESERVE_CONFIRM_DATE);
                cureReserveOrder.doctorConfirm(YesNoEnum.YES.getValue(), null);

                // 发送mq审核有效扫码
                sendEffectiveScanAuditMQ(cureReserveOrder);

                // 医生点击确认  自动完成复诊提醒未确认工单
                consultHandler.sendUnConfirmMq(cureReserveOrder, WorkOrderConstant.AutoCompleteReason.RESERVE_UNCONFIRM_DOCTOR_OR_PATIENT);
            } else if (Objects.equals(Boolean.FALSE, cureReserveConfirmRequest.getConfirmed())) {
                //医生不同意
                log.info("CureReserveOrderServiceImpl[]reversedConfirm[]FALSE_2[]cureReserveConfirmRequest:{}", cureReserveConfirmRequest);
                //是否取消复诊（无需复诊）
                if (Objects.nonNull(cureReserveConfirmRequest.getIsCancel()) && Objects.equals(Boolean.TRUE, cureReserveConfirmRequest.getIsCancel())) {
                    cureReserveOrder.doctorConfirm(YesNoEnum.NO.getValue(), YesNoEnum.YES.getValue());
                    cureReserveOrder.setFailReasonType(FailReasonTypeEnum.CANCEL_DATE_OTHER.getValue());
                    //updateConfirmDTO.setOperationEnum(ReserveOperationEnum.RESERVE_UN_CONFIRM_DATE);
                    updateConfirmDTO.setOperationEnum(ReserveOperationEnum.SETTING_NONEED_CONFIRM);
                } else {
                    cureReserveOrder.doctorConfirm(YesNoEnum.NO.getValue(), null);
                    if (Objects.nonNull(cureReserveConfirmRequest.getReserveDate())) {
                        cureReserveOrder.setDoctorIntentionDate(cureReserveConfirmRequest.getReserveDate());
                    }
                    //判断取消和修改复诊日期
                    if (Objects.nonNull(cureReserveConfirmRequest.getConfirmed()) && Objects.equals(Boolean.FALSE, cureReserveConfirmRequest.getConfirmed())) {
                        if (Objects.equals(Boolean.TRUE, cureReserveConfirmRequest.getIsCancel())) {
                            updateConfirmDTO.setOperationEnum(ReserveOperationEnum.CANCEL_CONFIRM_DATE);
                        }
                        if (Objects.isNull(cureReserveConfirmRequest.getIsCancel()) || Objects.equals(Boolean.FALSE, cureReserveConfirmRequest.getIsCancel())) {
                            updateConfirmDTO.setOperationEnum(ReserveOperationEnum.UPDATE_CONFIRM_DATE);
                        }
                    }
                    if (Objects.nonNull(cureReserveConfirmRequest.getReserveDateDetail())) {
                        cureReserveOrder.setDoctorIntentionDateDetail(cureReserveConfirmRequest.getReserveDateDetail());
                    }
                    if (Objects.nonNull(cureReserveConfirmRequest.getRevisitType())) {
                        cureReserveOrder.setRevisitType(cureReserveConfirmRequest.getRevisitType());
                    }
                    //updateConfirmDTO.setOperationEnum(ReserveOperationEnum.RESERVE_UN_CONFIRM_DATE);
//                    updateConfirmDTO.setOperationEnum(ReserveOperationEnum.CANCEL_OR_UPDATE_CONFIRM_DATE);
                }
            }
        } else if (Objects.equals(AccountTypeEnum.DOCTOR_ASSISTANT.getValue(), cureReserveConfirmRequest.getRole()) || Objects.equals(AccountTypeEnum.ASSISTANT.getValue(), cureReserveConfirmRequest.getRole())) {
            //健管
            if (Objects.equals(Boolean.TRUE, cureReserveConfirmRequest.getConfirmed())) {
                //健管同意
                cureReserveOrder.doctorAssistantConfirm(YesNoEnum.YES.getValue(), null, null);
                updateConfirmDTO.setOperationEnum(ReserveOperationEnum.RESERVE_CONFIRM_DATE);
                // 发送mq审核有效扫码
                sendEffectiveScanAuditMQ(cureReserveOrder);
                // 复诊日期未确认、复诊日期不同意的自动完成条件：非当下负责该工单健管点击确认/修改
                consultHandler.sendUnConfirmMq(cureReserveOrder, WorkOrderConstant.AutoCompleteReason.RESERVE_UNCONFIRM_OTHER_DA);
                consultHandler.sendDisagreeMq(cureReserveOrder, WorkOrderConstant.AutoCompleteReason.RESERVE_DISAGREE_OTHER_DA);
            } else if (Objects.equals(Boolean.FALSE, cureReserveConfirmRequest.getConfirmed())) {
                //健管不同意
                log.info("CureReserveOrderServiceImpl[]reversedConfirm[]FALSE_4[]cureReserveConfirmRequest:{}", cureReserveConfirmRequest);

                // 复诊跟踪自动完成条件：非当下负责该工单健管  确认已复诊或修改复诊日期时间或确认无需复诊
                consultHandler.sendTrackMq(cureReserveOrder, WorkOrderConstant.AutoCompleteReason.RESERVE_TRACE_OTHER_DA);

                //是否取消复诊（无需复诊）
                if (Objects.nonNull(cureReserveConfirmRequest.getIsCancel()) && Objects.equals(Boolean.TRUE, cureReserveConfirmRequest.getIsCancel())) {
                    cureReserveOrder.doctorAssistantConfirm(YesNoEnum.NO.getValue(), YesNoEnum.YES.getValue(), null);
                    cureReserveOrder.setFailReasonType(FailReasonTypeEnum.CANCEL_DATE_OTHER.getValue());
                    //updateConfirmDTO.setOperationEnum(ReserveOperationEnum.RESERVE_UN_CONFIRM_DATE);
                    updateConfirmDTO.setOperationEnum(ReserveOperationEnum.SETTING_NONEED_CONFIRM);
                } else {
                    // 这种情况下需要进行复诊日期的埋点  先进行标记
                    cureReserveConfirmRequest.setEventTraceFlag(true);

                    if (Objects.nonNull(cureReserveConfirmRequest.getReserveDate())) {
                        cureReserveOrder.setReserveDate(cureReserveConfirmRequest.getReserveDate());
                    }
                    //判断取消和修改复诊日期
                    if (Objects.nonNull(cureReserveConfirmRequest.getConfirmed()) && Objects.equals(Boolean.FALSE, cureReserveConfirmRequest.getConfirmed())) {
                        if (Objects.equals(Boolean.TRUE, cureReserveConfirmRequest.getIsCancel())) {
                            updateConfirmDTO.setOperationEnum(ReserveOperationEnum.CANCEL_CONFIRM_DATE);
                        }
                        if (Objects.isNull(cureReserveConfirmRequest.getIsCancel()) || Objects.equals(Boolean.FALSE, cureReserveConfirmRequest.getIsCancel())) {
                            updateConfirmDTO.setOperationEnum(ReserveOperationEnum.UPDATE_CONFIRM_DATE);
                        }
                    }
                    if (Objects.nonNull(cureReserveConfirmRequest.getReserveDateDetail())) {
                        cureReserveOrder.setReserveDateDetail(cureReserveConfirmRequest.getReserveDateDetail());
                    }
                    if (Objects.nonNull(cureReserveConfirmRequest.getRevisitType())) {
                        cureReserveOrder.setRevisitType(cureReserveConfirmRequest.getRevisitType());
                    }
                    cureReserveOrder.doctorAssistantConfirm(YesNoEnum.NO.getValue(), null, YesNoEnum.YES.getValue());
                    //updateConfirmDTO.setOperationEnum(ReserveOperationEnum.RESERVE_UN_CONFIRM_DATE);
//                    updateConfirmDTO.setOperationEnum(ReserveOperationEnum.CANCEL_OR_UPDATE_CONFIRM_DATE);

                    // 发送mq审核有效扫码
                    sendEffectiveScanAuditMQ(cureReserveOrder);
                    // 复诊日期未确认、复诊日期不同意的自动完成条件：非当下负责该工单健管点击确认/修改
                    consultHandler.sendUnConfirmMq(cureReserveOrder, WorkOrderConstant.AutoCompleteReason.RESERVE_UNCONFIRM_OTHER_DA);
                    consultHandler.sendDisagreeMq(cureReserveOrder, WorkOrderConstant.AutoCompleteReason.RESERVE_DISAGREE_OTHER_DA);
                }
            }
        } else {
            //排查其他情况
            updateConfirmDTO.setSwitchCaseBoolean(Boolean.FALSE);
        }
    }

    private void buildReserveDate(ReservedConfirmRequest cureReserveConfirmRequest) throws ParseException {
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


    private void sendEffectiveScanAuditMQ(CureReserveOrder cureReserveOrder) {
        EffectiveScanAuditMqMsg msg = new EffectiveScanAuditMqMsg();
        BeanUtils.copyProperties(cureReserveOrder, msg);
        msg.setAuditPersonType(EffectiveScanConstant.SYSTEM_AUDIT);
        msg.setTriggerType(EffectiveScanConstant.TRIGGER_TYPE_ENSURE_RESERVE);
        msg.setTriggerDate(new Date());
        msg.setCureReserveId(cureReserveOrder.getId());
        mqMessageHandler.sendSelfDefineDelayMsg(auditEffectiveScanTopic, null, scanAuditDelaySeconds, msg);
    }

    private Boolean checkCureReserveStatus(Integer role, CureReserveOrder cureReserveOrder,Integer sourceFlagAi) {
        if (Objects.nonNull(cureReserveOrder.getSource()) && WorkOrderConstant.SOURCE_PERSON == cureReserveOrder.getSource()) {
            //患者公众号进入小程序-待就诊 预约单日期不一致
            return Boolean.TRUE;
        }
        if (Objects.nonNull(sourceFlagAi) && Objects.equals(sourceFlagAi,SourceFlagAiEnum.IS_AI.getCode()) && Objects.equals(role,AccountTypeEnum.PATIENT.getValue())){
            return Boolean.TRUE;
        }
        if (Objects.equals(role, AccountTypeEnum.DOCTOR_ASSISTANT.getValue()) || Objects.equals(role, AccountTypeEnum.ASSISTANT.getValue())) {
            //健管不限制状态
            return Boolean.TRUE;
        } else if (Objects.equals(role, judgeNeedConfirmRole(cureReserveOrder))) {
            //状态校验，患者则子状态为患者未确认；医生则子状态为医生未确认
            if (Objects.equals(role, AccountTypeEnum.DOCTOR.getValue())
                    && Objects.equals(cureReserveOrder.getDoctorConfirmType(), CureConfirmTypeEnum.UN_CONFIRMED.getValue())) {
                return Boolean.TRUE;
            } else if (Objects.equals(role, AccountTypeEnum.PATIENT.getValue())
                    && Objects.equals(cureReserveOrder.getPatientConfirmType(), CureConfirmTypeEnum.UN_CONFIRMED.getValue())) {
                return Boolean.TRUE;
            } else {
                return Boolean.FALSE;
            }
        } else {
            return Boolean.FALSE;
        }
    }

    private void buildNewCureReserve(CureReserveOrder oldCure, CureReserveOrder newCure, ReservedConfirmRequest cureReserveConfirmRequest, String switchCase) {
        //如果预约为不同意，根据日期、创建人进行更新
        BeanUtils.copyProperties(oldCure, newCure);
        newCure.setUpdateAt(new Date());
        newCure.setUpdateBy(cureReserveConfirmRequest.getUserId());
        newCure.setDoctorIntentionDate(cureReserveConfirmRequest.getReserveDateStr());
        newCure.setDoctorIntentionDateDetail(cureReserveConfirmRequest.getReserveDateDetail());

        //患者不同意，医生更新为未确认，主状态更新为待医生确认。新数据患者结果更新为同意
        if (Objects.equals(switchCase, "FALSE_1")) {
            newCure.setDoctorConfirmType(CureConfirmTypeEnum.UN_CONFIRMED.getValue());
//            newCure.setReserveState(ReserveStateEnum.NEW_TO_CONFIRM_BY_DOCTOR.getValue());
        }
        //医生不同意，患者状态更新为未确认，主状态更新为待患者确认。新数据医生结果更新为同意
        if (Objects.equals(switchCase, "FALSE_2")) {
            newCure.setPatientConfirmType(CureConfirmTypeEnum.UN_CONFIRMED.getValue());
//            newCure.setReserveState(ReserveStateEnum.NEW_TO_CONFIRM_BY_PATIENT.getValue());
        }
    }

    private void reInsertCureReserve(CureReserveOrder newCureReserveOrder) {
        if (Objects.isNull(newCureReserveOrder)) {
            return;
        }
        this.baseMapper.insert(newCureReserveOrder);
    }

    private void sendMessage(CureReserveOrder cureReserveOrder, ReservedConfirmRequest cureReserveConfirmRequest, CureReserveStatusChangeRequest changeRequest, Long sendNum) {
        // 29020:生成复诊预约单（双方都确认）.29021:待医生确认复诊预约单.29022:待患者确认复诊预约单
        // 50603:（系统消息）医生不同意预约单.50604:（系统消息）患者不同意预约单
        //确定同意走卡片，不同意走系统消息
        if (sendNum < 1) {
            if (Objects.isNull(cureReserveOrder.getSource()) || WorkOrderConstant.SOURCE_PERSON != cureReserveOrder.getSource()) {
                //仅发送一次消息
                dealReserveMessageByOrder(cureReserveOrder, changeRequest.getOperatorType());
            }
        }

        //已取消流程结束
        if (Objects.equals(cureReserveOrder.getReserveState(), ReserveStateEnum.CANCELLED.getValue())) {
            log.info("CureReserveOrderServiceImpl[]reversedConfirm[]isCancel[]cureReserveOrder:{}", cureReserveOrder);
            //发送RESERVE_CANCEL代办
            sendDoctorBacklogMessage(cureReserveOrder, cureReserveOrder.getDoctorId(), AccountTypeEnum.DOCTOR.getValue(),
                    StringUtils.EMPTY,
                    BacklogOperationEnum.RESERVE_CANCEL.getValue(),
                    String.format(BacklogConstant.BACKLOG_CONTENT_TEMPLATE, cureReserveOrder.getPatientName()));
        }
        //主状态为待医生确定，生成医生代办
        if (AccountTypeEnum.isDoctor(judgeNeedConfirmRole(cureReserveOrder))) {
            log.info("CureReserveOrderServiceImpl[]reversedConfirm[]sendDoctorBacklog[]cureReserveOrder:{}", cureReserveOrder);
            sendDoctorBacklogMessage(cureReserveOrder, cureReserveOrder.getDoctorId(), AccountTypeEnum.DOCTOR.getValue(),
                    BacklogConstant.BACKLOG_TITLE_APPOINTMENT_CONFIRM,
                    BacklogOperationEnum.RESERVE_SUCCESS.getValue(),
                    String.format(BacklogConstant.BACKLOG_CONTENT_APPOINTMENT_CONFIRM, cureReserveOrder.getPatientName()));
        }
        //主状态为待患者确认，删除医生代办
        if (Objects.equals(cureReserveOrder.getReserveState(), ReserveStateEnum.MODIFY.getValue())) {
            log.info("CureReserveOrderServiceImpl[]reversedConfirm[]deletedDoctorBack[]cureReserveOrder:{} user:{}", cureReserveOrder, cureReserveConfirmRequest.getUserId());
            //发送RESERVE_CONFIRM代办
            sendDoctorBacklogMessage(cureReserveOrder, cureReserveOrder.getDoctorId(), AccountTypeEnum.DOCTOR.getValue(),
                    BacklogConstant.BACKLOG_TITLE_APPOINTMENT_CONFIRM,
                    BacklogOperationEnum.RESERVE_CONFIRM.getValue(),
                    String.format(BacklogConstant.BACKLOG_CONTENT_TEMPLATE, cureReserveOrder.getPatientName()));
            //发送公众号卡片消息让患者确认
            log.info("CureReserveOrderServiceImpl[]reversedConfirm[]sendPatientCureMessage[]cureReserveOrder:{}", cureReserveOrder);
            patientFeign.sendPatientCureMessage(cureReserveOrder.getUcDoctorId(), cureReserveOrder.getUcPatientId(), cureReserveOrder.getCreatedAccountType());
        }
        //主状态为待就诊，发送BD日程。医生端：删除待确认代办，生成待就诊代办
        if (Objects.equals(cureReserveOrder.getReserveState(), ReserveStateEnum.TO_CONSULT.getValue())) {
            log.info("CureReserveOrderServiceImpl[]reversedConfirm[]sendLeTaoTaskRemote[]cureReserveOrder:{} user:{}", cureReserveOrder, cureReserveConfirmRequest.getUserId());
            doctorAssistantMqHandler.sendLeTaoTaskMqMsg(buildLeTaoTaskMqMsg(cureReserveOrder, cureReserveConfirmRequest.getUserId()));
            //发送RESERVE_CONFIRM代办
            sendDoctorBacklogMessage(cureReserveOrder, cureReserveOrder.getDoctorId(), AccountTypeEnum.DOCTOR.getValue(),
                    BacklogConstant.BACKLOG_TITLE_APPOINTMENT_CONFIRM,
                    BacklogOperationEnum.RESERVE_CONFIRM.getValue(),
                    String.format(BacklogConstant.BACKLOG_CONTENT_TEMPLATE, cureReserveOrder.getPatientName()));
            //发送医生日程
            log.info("CureReserveOrderServiceImpl[]reversedConfirm[]generateReserveSchedule[]cureReserveOrder:{}", cureReserveOrder);
            doctorAssistantMqHandler.saveOrUpdateReserveSchedule(cureReserveOrder);
        }
        //不同意的时候，发送代办和复诊不同意工单。医生端：作废待确认代办
        if (Boolean.FALSE.equals(cureReserveConfirmRequest.getConfirmed())) {
            if (Objects.nonNull(cureReserveConfirmRequest.getIsCancel()) && Objects.equals(Boolean.TRUE, cureReserveConfirmRequest.getIsCancel())) {
                //发送RESERVE_CANCEL代办
                sendDoctorBacklogMessage(cureReserveOrder, cureReserveOrder.getDoctorId(), AccountTypeEnum.DOCTOR.getValue(),
                        StringUtils.EMPTY,
                        BacklogOperationEnum.RESERVE_CANCEL.getValue(),
                        String.format(BacklogConstant.BACKLOG_CONTENT_TEMPLATE, cureReserveOrder.getPatientName()));
            } else {
                //健管-工单详情修改复诊日/患者详情修改复诊日不生成不同意工单
                if (Objects.nonNull(cureReserveConfirmRequest.getSource())
                        && (WorkOrderConstant.TO_BE_ALLOCATE == cureReserveConfirmRequest.getSource() || WorkOrderConstant.REPLY_TYPE_DA == cureReserveConfirmRequest.getSource())) {
                    return;
                }
                //发送RESERVE_CANCEL代办
                sendDoctorBacklogMessage(cureReserveOrder, cureReserveOrder.getDoctorId(), AccountTypeEnum.DOCTOR.getValue(),
                        StringUtils.EMPTY,
                        BacklogOperationEnum.RESERVE_CANCEL.getValue(),
                        String.format(BacklogConstant.BACKLOG_CONTENT_TEMPLATE, cureReserveOrder.getPatientName()));
                // 患者修改复诊预约，预约类型为门诊就诊才会生成不同意工单
                if (Objects.equals(cureReserveOrder.getRevisitType(), RevisitTypeEnum.ONLINE.getCode())) {
                    return;
                }
                //2025-11-19 ai复诊 不生成复诊日期不同意工单
                // 生成复诊日期不同意工单
                //createFollowupDateDisagreeWorkOrder(cureReserveOrder, cureReserveConfirmRequest.getRole());
            }
        }

    }

    private LeTaoTaskRemoteMqMsg buildLeTaoTaskMqMsg(CureReserveOrder cureReserveOrder, Long userId) {
        LeTaoTaskRemoteMqMsg leTaoTaskRemoteMqMsg = new LeTaoTaskRemoteMqMsg();
        leTaoTaskRemoteMqMsg.setReserveId(cureReserveOrder.getId());
        leTaoTaskRemoteMqMsg.setReserveSn(cureReserveOrder.getReserveSn());
        leTaoTaskRemoteMqMsg.setOperatorId(userId);
        leTaoTaskRemoteMqMsg.setUcDoctorId(cureReserveOrder.getUcDoctorId());
        leTaoTaskRemoteMqMsg.setReserveDate(cureReserveOrder.getReserveDate());
        return leTaoTaskRemoteMqMsg;
    }

    private void sendDoctorBacklogMessage(CureReserveOrder cureReserveOrder, Long userId, Integer role, String title, Integer backlogOperation, String backlogContent) {
        CommonResponse<String> response = imServicePlus.getGroupId(cureReserveOrder.getUcDoctorId(), cureReserveOrder.getUcPatientId());
        log.info("ReversedConfirmMessageServiceImpl[]sendDoctorBacklogMessage[]getGroup[]response:{}", response);
        if (!response.isSuccess()) {
            log.error("ReversedConfirmMessageServiceImpl[]sendDoctorBacklogMessage[]getGroup[]fail[]UcDoctorId:{} UcPatientId:{}", cureReserveOrder.getUcDoctorId(), cureReserveOrder.getUcPatientId());
            throw new BusinessException("获取群组失败");
        }
        BacklogMqMsg message = buildReserveCommonBacklogMsg(cureReserveOrder, AccountTypeEnum.getUserTypeByAccountType(role).getValue(), userId, backlogContent);
        Date expiredTime = getBacklogExpiredTime(cureReserveOrder.getReserveDate(), BacklogConstant.BACKLOG_BUSINESS_STATUS_TO_CONFIRM);
        message.setExpiredTime(expiredTime)
                .setRemindTime(expiredTime)
                .setBusinessStatus(BacklogConstant.BACKLOG_BUSINESS_STATUS_TO_CONFIRM);

        message.setBacklogTitle(title);
        message.setBacklogOperation(backlogOperation);
        message.setRemark(response.getData());
        message.setReserveState(cureReserveOrder.getReserveState());
        doctorAssistantMqHandler.sendDoctorBacklogMqMsg(message);
    }

    private BacklogMqMsg buildReserveCommonBacklogMsg(CureReserveOrder reserve, Integer identityType, Long ucUserId, String backlogContent) {
        return new BacklogMqMsg()
                .setBacklogType(BacklogTypeEnum.CURE_RESERVE_DOCTOR.getValue())
                .setBacklogOwnerType(BacklogConstant.BACKLOG_OWNER_TYPE_DOCTOR)
                .setBusinessType(BacklogBusinessTypeEnum.DOCTOR_CURE_RESERVE.getValue())
                .setOwnerId(reserve.getDoctorId()).setUcOwnerId(reserve.getUcDoctorId())
                .setPriority(BacklogConstant.PRIORITY_DEFAULT)
                .setBacklogStatus(BacklogConstant.BACKLOG_STATUS_TODO)
                .setBusinessId(reserve.getId())
                .setBacklogToIdentity(UserTypeEnum.PATIENT.getValue())
                .setBacklogToUserId(reserve.getUcPatientId())
                .setCreatedByIdentity(identityType)
                .setCreatedBy(ucUserId)
                .setBacklogContent(backlogContent);
    }

    /**
     * 数据整理，根据有效日期，整理当日及之前预约单
     * 当日，key=0；之前，key=1; CureTodayEnum
     *
     * @param cureReserveOrderList
     * @return java.util.Map<java.lang.String, java.util.List < com.drstrong.health.cure.entity.servicepack.CureReserveOrder>>
     * @Date 2024/4/10
     **/
    private Map<String, List<CureReserveOrder>> buildCureOrEffectiveOrderMap(List<CureReserveOrder> cureReserveOrderList, String cancelReserveDate) {
        log.info("CureReserveOrderServiceImpl[]cancelReserve[]buildCureOrEffectiveOrderMap[]cureReserveOrderList：{} cancelReserveDate：{}", cureReserveOrderList, cancelReserveDate);
        Map<String, List<CureReserveOrder>> resultMap = new HashMap<>();
        if (CollectionUtils.isEmpty(cureReserveOrderList) || Objects.isNull(cancelReserveDate)) {
            return resultMap;
        }

        //当天和前几天的list
        List<CureReserveOrder> todayList = new ArrayList<>();
        List<CureReserveOrder> beforeList = new ArrayList<>();
        for (CureReserveOrder checkOrder : cureReserveOrderList) {
            if (!Objects.equals(ReserveStateEnum.TO_CONSULT.getValue(), checkOrder.getReserveState())) {
                continue;
            }


            if (CureDateUtils.dateFormatter(checkOrder.getReserveDate()).equals(cancelReserveDate)) {
                todayList.add(checkOrder);
            }
            if (CureDateUtils.dateFormatter(checkOrder.getReserveDate()).compareTo(cancelReserveDate) > 0) {
                beforeList.add(checkOrder);
            }
        }

        if (!CollectionUtils.isEmpty(todayList)) {
            resultMap.put(CureTodayEnum.ON_DAY.getValue().toString(), todayList);
        }
        if (!CollectionUtils.isEmpty(beforeList)) {
            resultMap.put(CureTodayEnum.BEFORE_TODAY.getValue().toString(), beforeList);
        }

        return resultMap;
    }

    /**
     * 根据id批量更新
     *
     * @param reserveIds
     * @param finalState
     * @param operatorAccountType
     * @param ucUserId
     * @Date 2024/4/10
     **/
    public void updateCancelReserveListStatus(List<Long> reserveIds,
                                              ReserveStateEnum finalState,
                                              Integer operatorAccountType,
                                              Long ucUserId) {
        log.info("CureReserveOrderServiceImpl[]cancelReserve[]updateCancelReserveListStatus[]reserveIds:{} finalState:{} operatorAccountType:{} ucUserId:{}",
                reserveIds, finalState, operatorAccountType, ucUserId);

        cureReserveOrderMapper.updateCancelReserveListStatus(reserveIds, finalState.getValue(), ucUserId);
    }

    /**
     * 批量新增日志
     *
     * @param request
     * @param todayCureList
     * @Date 2024/4/10
     **/
    private void saveCancelReserveLog(CancelCureReserveRequest request, List<CureReserveOrder> todayCureList) {
        log.info("CureReserveOrderServiceImpl[]cancelReserve[]saveCancelReserveLog[]request:{} todayCureList:{}", request, todayCureList);
        //核销流程，原逻辑，记录日志
        //调用日志服务，存储操作日志
        CureReserveStatusChangeRequest changeRequest = new CureReserveStatusChangeRequest();
        changeRequest.setRole(request.getRole());
        changeRequest.setUcUserId(request.getUcUserId());
        changeRequest.setOperatorType(ReserveOperationEnum.RESERVE_CONSULT.getValue());
        //待确定是否优化
        todayCureList.forEach(i -> {
            saveReserveLog(changeRequest, i, ReserveOperationEnum.RESERVE_CONSULT.getDesc(), null, ReserveOperationEnum.RESERVE_CONSULT);

        });

        //核销流程，新增核销记录表
        List<ReConsultationReservationWriteOffRecord> writeOffRecordList = new ArrayList<>();
        ReConsultationReservationWriteOffRecord writeOffRecord = new ReConsultationReservationWriteOffRecord();
        BeanUtils.copyProperties(request, writeOffRecord);
        writeOffRecord.setAccountType(request.getRole());
        writeOffRecord.setCreatedBy(request.getUcUserId());
        writeOffRecord.setChangedBy(request.getUcUserId());
        writeOffRecord.setDeleteFlag(YesNoEnum.NO.getValue());
        todayCureList.forEach(i -> {
            writeOffRecord.setReserveSn(i.getReserveSn());
            if (Objects.isNull(writeOffRecord.getWorkOrderId())) {
                writeOffRecord.setWorkOrderId(0L);
            }
            writeOffRecordList.add(writeOffRecord);
        });
        log.info("CureReserveOrderServiceImpl[]cancelReserve[]saveReserveListInfo[]list:{}", writeOffRecordList);
        reservationWriteOffRecordMapper.saveReserveListInfo(writeOffRecordList);
    }


    @Override
    @Transactional
    public Result<CureReserveInfoResponse> preSaveReserve(CureReserveInfoRequest request) {
        // 校验是否已处理   未失效的数据
        CureReserveOrder order = this.getPresPreSave(request);
        if (order != null) {
            log.error("该处方已生成复诊记录, 无需再生成 reserveId={}，request={}", order.getId(), request);
            return null;
        }

        //获取医生基本信息
        ReserveBaseInfoVO reserveBaseInfoVO = doctorMapper.getDoctorInfo(request.getUcDoctorId());
        Wrapper<Doctor> doctorWrapper = Wrappers.<Doctor>lambdaQuery().eq(Doctor::getUcUserId, request.getUcDoctorId());
        Doctor doctor = doctorMapper.selectOne(doctorWrapper);

        //获取当前用户基本信息
        Patient patient = selectPatientByUcUserId(request.getUcPatientId());

        // 构建复诊信息
        CureReserveOrder cureReserveInfo = buildAndSaveCureReserveInfo(request, reserveBaseInfoVO, doctor, patient);

        return Result.success(getCureReserveInfoResponseByCureReserveOrder(cureReserveInfo));
    }

    @Override
    public Result<CureReserveInfoResponse> getEffectiveReserveInfo(CureReserveInfoRequest cureReserveInfoRequest) {

        List<String> businessIds = new ArrayList<>();
        if (cureReserveInfoRequest.getBusinessId() != null) {
            businessIds.add(cureReserveInfoRequest.getBusinessId().toString());
        }
        if (CollectionUtil.isNotEmpty(cureReserveInfoRequest.getBusinessIds())) {
            for (Long businessId : cureReserveInfoRequest.getBusinessIds()) {
                businessIds.add(businessId.toString());
            }
        }
        if (CollectionUtil.isNotEmpty(cureReserveInfoRequest.getBusinessSourceIds())) {
            businessIds.addAll(cureReserveInfoRequest.getBusinessSourceIds());
        }
        List<ReserveSourceRelation> reserveSourceRelations = reserveSourceRelationService.getByBusinessSource(businessIds, cureReserveInfoRequest.getBusinessSourceType());

        List<CureReserveOrder> list = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(reserveSourceRelations)) {
            Set<Long> reserveIds = reserveSourceRelations.stream().map(ReserveSourceRelation::getReserveId).collect(Collectors.toSet());
            list = this.list(Wrappers.<CureReserveOrder>lambdaQuery()
                    .eq(CureReserveOrder::getId, reserveIds)
                    .eq(CureReserveOrder::getUcDoctorId, cureReserveInfoRequest.getUcDoctorId())
                    .eq(CureReserveOrder::getUcPatientId, cureReserveInfoRequest.getUcPatientId())
                    .eq(CureReserveOrder::getReserveType, CureReserveConstant.RESERVE_TYPE_APPOINTMENT)
                    .ne(CureReserveOrder::getReserveState, ReserveStateEnum.INVALID.getValue())
            );
        }

        if (CollectionUtils.isEmpty(list)) {
            log.info("根据医患Id和处方ID未查询到对应的复诊信息, cureReserveInfoRequest={}", cureReserveInfoRequest);
            return null;
        }
        if (list.size() > 1) {
            log.error("查询到多条记录，数据异常, cureReserveInfoRequest={}， list={}", cureReserveInfoRequest, list);
        }
        return Result.success(getCureReserveInfoResponseByCureReserveOrder(list.get(0)));
    }

    private CureReserveInfoResponse getCureReserveInfoResponseByCureReserveOrder(CureReserveOrder cureReserveInfo) {
        if (cureReserveInfo == null) {
            return null;
        }
        CureReserveInfoResponse response = BeanMapper.map(cureReserveInfo, CureReserveInfoResponse.class);

        List<PatientProfileCommonVO> commonVOList = patientProfileUtil.listPatientProfileCommonBatch(cureReserveInfo.getUcPatientId(), null);
        PatientProfileCommonVO commonVO = patientProfileUtil.getPatientProfileCommonVO(cureReserveInfo.getUcPatientId(), cureReserveInfo.getPatientProfileId(), commonVOList);
        response.setPatientProfileCommonVO(commonVO);
        response.setReserveId(cureReserveInfo.getId());
        return response;
    }

    private CureReserveOrder buildAndSaveCureReserveInfo(CureReserveInfoRequest request, ReserveBaseInfoVO reserveBaseInfoVO, Doctor doctor, Patient patient) {
        //如果选择日期是第二天，直接生成待就诊预约单
        // AI复诊智能体去除创建预约单复诊日期是第二天直接确认的逻辑，仍需要患者确认。
        // ifTomorrowDaySetReserve(request);

        // 保存预约单主表
        CureReserveOrder cureReserveOrder = buildAndSaveReserve(request, reserveBaseInfoVO, doctor, patient);

        // 同时保存新表
        buildAndSaveReserveRelation(request, cureReserveOrder);

        return cureReserveOrder;
    }

    private void ifTomorrowDaySetReserve(CureReserveInfoRequest request) {
        if (Objects.nonNull(request.getReserveDate())) {
            if (isTomorrow(request.getReserveDate())) {
                request.setReserveState(ReserveStateEnum.TO_CONSULT.getValue());
                request.setDoctorConfirmType(CureReserveConstant.CONFIRM_TYPE_AGREE);
                request.setPatientConfirmType(CureReserveConstant.CONFIRM_TYPE_AGREE);
                request.setIfTomorrowTag(Boolean.TRUE);
            }
        }
    }

    private boolean isTomorrow(Date reserveDate) {
        // 获取当前日期并转为LocalDate类型，只保留日期部分
        LocalDate currentDate = LocalDate.now();

        // 计算明天的日期
        LocalDate tomorrowDate = currentDate.plusDays(1);

        // 将 Date 类型的 reserveDate 转换为 LocalDate 类型，只保留日期部分
        LocalDate reserveLocalDate = reserveDate.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();

        // 比较 reserveDate 和 tomorrowDate 是否相等
        return reserveLocalDate.equals(tomorrowDate);
    }

    private void buildAndSaveReserveRelation(CureReserveInfoRequest request, CureReserveOrder cureReserveOrder) {
        ReserveSourceRelation relation = new ReserveSourceRelation();
        relation.setReserveId(cureReserveOrder.getId())
                .setReserveSn(cureReserveOrder.getReserveSn())
                .setBusinessType(request.getBusinessSourceType())
                .setBusinessId(request.getBusinessSourceId())
                .setCreatedBy(cureReserveOrder.getCreatedBy().toString());
        reserveSourceRelationService.save(relation);
    }

    private CureReserveOrder buildAndSaveReserve(CureReserveInfoRequest request, ReserveBaseInfoVO reserveBaseInfoVO, Doctor doctor, Patient patient) {
        //生成订单号并赋值
        Long sequence = redisTemplate.opsForValue().increment(RedisConstant.SERVICE_PACKAGE_RESERVE_PREFIX, 1);
        String reserveSn = CureReserveOrder.newReserveSn(sequence, CureServiceEnum.REVISIT_REGISTRATION.getBusinessCode());
        log.info("获取自增数成功：sequence={}, reserveSn={}", sequence, reserveSn);
        CureReserveOrder cureReserveOrder = BeanUtil.toBean(request, CureReserveOrder.class);

        PatientProfileCommonVO patientProfileCommonVO = patientProfileUtil.getPatientProfileCommonVO(patient.getUcUserId(), request.getPatientProfileId(),
                patientProfileUtil.listPatientProfileCommonBatch(patient.getUcUserId(), null));


        cureReserveOrder.setId(null)
                .setReserveSn(reserveSn)
                .setPatientProfileId(patientProfileCommonVO == null ? 0L : patientProfileCommonVO.getPatientProfileId())
                .setPatientName(StringUtils.isNotBlank(patient.getName()) ? patient.getName() : patient.getNickName())
                .setIdCard(patient.getIdCard())
                .setGender(patient.getGender())
                .setAge(patient.getAge())
                .setMobile(patient.getPhone())
                .setHospitalId(reserveBaseInfoVO.getHospitalId().longValue())
                .setHospitalName(reserveBaseInfoVO.getHospitalName())
                .setDepartment(reserveBaseInfoVO.getDepartmentName())
                .setDoctorName(doctor.getName())
                .setAcademicTitle(DoctorAcademicTitleEnum.getDescriptionByValue(doctor.getTitleId()))
                .setSourceFlagAi(request.getSourceFlagAi())
                .setAiConfirmTime(Objects.nonNull(request.getSourceFlagAi()) && request.getSourceFlagAi() == 1 ? new Date() : null);
        if (ObjectUtil.isNotNull(cureReserveOrder.getReserveState()) && ObjectUtil.equal(cureReserveOrder.getReserveState(), ReserveStateEnum.TO_CONSULT.getValue())) {
            cureReserveOrder.setReserveDateConfirmTime(com.drstrong.health.common.utils.DateUtil.getCurrentDate());
        }
        if (cureReserveOrder.getIsDeleted() > 0) {
            cureReserveOrder.setRemark(request.getModifyReserveDateFlag() == null ? "-1" : request.getModifyReserveDateFlag().toString());
        }
        this.save(cureReserveOrder);
        return cureReserveOrder;
    }

    @Override
    public Result<CureReserveInfoResponse> confirmSaveReserve(CureReserveInfoRequest request) {
        // 校验参数
        AssertUtils.notNull(request.getUcDoctorId(), "医生UCID不能为空");
        AssertUtils.notNull(request.getUcPatientId(), "患者UCID不能为空");
        AssertUtils.notNull(request.getBusinessSourceId(), "业务ID不能为空");
        AssertUtils.notNull(request.getBusinessSourceType(), "业务类型不能为空");

        //幂等校验
        String lockKey = RedisKeyGenerator.getCureConfirmSaveReserveLockKey(request.getUcPatientId(), request.getUcDoctorId());
        boolean lockAcquired = false;
        try {
            if (RedissLockUtil.tryLock(lockKey, 5, 6)) {
                lockAcquired = true;
                //先核销再取消预约单判断是否成功
                Boolean changeCureBoolean = writeOffAndCancelCureForConfirmSave(request);
                if (Boolean.FALSE.equals(changeCureBoolean)) {
                    log.info("开方先核销再创建预约单失败， businessSourceId={}", request.getBusinessSourceId());
                    return Result.success();
                }

                //预约单激活
                List<CureReserveInfoResponse> cureReserveHasList = getCureReserveByUcPatientIdAndUcDoctorIdAndPatientProfileId
                        (request.getUcPatientId(), request.getUcDoctorId(), request.getPatientProfileId());
                if (CollectionUtils.isNotEmpty(cureReserveHasList)) {
                    return Result.success(cureReserveHasList.get(0));
                }
                // 查询只查询处方类型未失效的数据
                CureReserveOrder preSaveReserveInfo = this.getPresPreSaveWithLogicDelete(request);
                if (preSaveReserveInfo == null) {
                    // 处理本次无复诊情况
//                    handleSetEmptyReserveCache(request);
                    return Result.success();
                }

                // 更新保存记录
                this.baseMapper.preToSave(preSaveReserveInfo.getId());

                // 处理创建预约单的埋点
                preSaveReserveInfo.setIsDeleted(0);
                Integer reserveEntry = request.getReserveEntry() == null ? ReserveEntryEnum.RESERVE_ENTRY_ADD_PRESCRIPTION.getValue() : request.getReserveEntry();
                Integer modifyReserveDateFlag = StrUtil.isEmpty(preSaveReserveInfo.getRemark()) ? -1 : Integer.parseInt(preSaveReserveInfo.getRemark());
                consultHandler.handleCureReserveActionRecordTrace(preSaveReserveInfo, reserveEntry, modifyReserveDateFlag,
                        CureReserveActionRecordInfo.ACTION_ADD, null, preSaveReserveInfo.getCreatedAccountType());

                //调用日志服务，存储操作日志
                CureReserveStatusChangeRequest changeRequest = new CureReserveStatusChangeRequest();
                changeRequest.setUcUserId(preSaveReserveInfo.getCreatedBy()).setRole(preSaveReserveInfo.getCreatedAccountType());

                Integer modifyFlag = buildModifyFlag(preSaveReserveInfo);
                String remark = buildHealthLogRemark(CureHealthLogRemarkSourceEnum.CREATE_CURE.getCode(), modifyFlag, preSaveReserveInfo.getReserveType(), CureReserveConstant.SOURCE_TYPE_ONLINE_PRES, request.getBusinessSourceId(), null, null);
                saveReserveLog(changeRequest, preSaveReserveInfo, String.format(HealthLogConstant.RESERVE_ORDER_CREATE_OPERATION, DateStrUtil.cardDateLogFormat(preSaveReserveInfo.getReserveDate()), RevisitTypeEnum.getValueByCode(preSaveReserveInfo.getRevisitType())), remark, ReserveOperationEnum.INITIATE_APPOINTMENT);

                // 生成【复诊预约】患者待办
                patientBacklogHandler.sendCreateCureReserveBacklogMq(preSaveReserveInfo.getUcPatientId(), preSaveReserveInfo.getUcDoctorId(), String.valueOf(preSaveReserveInfo.getId()), preSaveReserveInfo.getSimpleDateReserveTime());

//                // 生成AI场景注册、主动服务
//                createAiScene(preSaveReserveInfo);
                return Result.success(getCureReserveInfoResponseByCureReserveOrder(preSaveReserveInfo));
            } else {
                log.error("实际生成预约单获取锁失败UcPatientId:{} UcDoctorId:{}", request.getUcPatientId(), request.getUcDoctorId());
                return Result.success();
            }
        } catch (Exception e) {
            log.error("实际生成预约单失败UcPatientId:{} UcDoctorId:{}", request.getUcPatientId(), request.getUcDoctorId());
            return Result.success();
        } finally {
            // 释放锁时，先检查当前持有锁的线程是否是持有锁的线程
            if (lockAcquired) {
                log.info("开方确认保存复诊预约记录完成， businessSourceId={}", request.getBusinessSourceId());
                RedissLockUtil.unlock(lockKey);
            }
            //预约线下加入陪诊列表
            addOfflineAccompany(request);
        }
    }

    private void addOfflineAccompany(CureReserveInfoRequest request) {
        try {
            if (Objects.nonNull(request.getRevisitType())) {
                BdAccompanySaveReq bdAccompanySaveReq = new BdAccompanySaveReq();
                bdAccompanySaveReq.setDoctorId(request.getDoctorId());
                bdAccompanySaveReq.setVisitTime(request.getReserveDate());
                bdAccompanySaveReq.setPatientUcUserId(request.getUcPatientId());
                bdAccompanySaveReq.setOperator(request.getUcDoctorId());
                bdAccompanySaveReq.setRevisitType(request.getRevisitType());
                assistantFeignPlus.confirmVisitDateAddBdAccompany(bdAccompanySaveReq);
            }
        } catch (Exception e) {
            log.error("预约线下加入陪诊列表失败", e);
        }
    }

    private Boolean writeOffAndCancelCureForConfirmSave(CureReserveInfoRequest request) {
        //先核销再取消预约单
        CureReserveWriteOffAndCancelRequest writeOffAndCancelRequest = new CureReserveWriteOffAndCancelRequest();
        writeOffAndCancelRequest.setUcDoctorId(request.getUcDoctorId());
        writeOffAndCancelRequest.setUcPatientId(request.getUcPatientId());
        writeOffAndCancelRequest.setRole(AccountTypeEnum.DOCTOR.getValue());
        writeOffAndCancelRequest.setUcUserId(request.getUcDoctorId());
        writeOffAndCancelRequest.setSourceBusinessId(request.getBusinessSourceId());
        writeOffAndCancelRequest.setSourceBusinessType(request.getBusinessSourceType());
        return writeOffAndCancelCureReserve(writeOffAndCancelRequest);
    }

    private boolean checkExistReserve(CureReserveInfoRequest request, List<CureReserveOrder> reserveOrders) {
        // 如果存在预约单，校验是否是处方合并逻辑里面的预约单：即和缓存里面的reverseId一样  如果是则走merge逻辑   没有缓存  说明不是处方相关
        String key = RedisKeyGenerator.reserveDate48hKey(request.getUcDoctorId(), request.getUcPatientId());
        String value = redisTemplate.opsForValue().get(key);
        if (StrUtil.isNotEmpty(value)) {
            // 如果有缓存  且和查询的一样 则返回false 走合并逻辑
            ReserveTempBO reserveOrder = JSON.parseObject(value, ReserveTempBO.class);
            if (reserveOrder != null && reserveOrders.size() == 1 && reserveOrders.get(0).getId().equals(reserveOrder.getReserveId())) {
                return false;
            }
        }
        return true;
    }

//    private void handleSetEmptyReserveCache(CureReserveInfoRequest cureReserveInfoRequest) {
//        // 如果没有查询到 说明没有设置复诊日期  查询是否存在缓存处理覆盖逻辑
//        String key = RedisKeyGenerator.reserveDate48hKey(cureReserveInfoRequest.getUcDoctorId(), cureReserveInfoRequest.getUcPatientId());
//        String value = redisTemplate.opsForValue().get(key);
//        Long expire = redisTemplate.getExpire(key);
//        if (StrUtil.isEmpty(value)) {
//            // 如果不存在缓存 直接设置空值的缓存
//            ReserveTempBO bo = new ReserveTempBO().setTimestamp(new Date().getTime());
//            redisTemplate.opsForValue().set(key, JSON.toJSONString(bo), reserve48hDelayMinutes, TimeUnit.MINUTES);
//            return;
//        }
//
//        // 如果存在缓存  且缓存中的预约单 ID == null 则不需要处理
//        ReserveTempBO reserveOrder = JSON.parseObject(value, ReserveTempBO.class);
//        if (reserveOrder.getReserveId() == null) {
//            return;
//        }
//
//        // 缓存中的预约单 ID > 0,   则需要： 1、重置缓存 不重置过期时间  2、查询出之前预约单 并取消该预约单
//        // 1. 重新设置redis的value  不重置过期时间
//        ReserveTempBO bo = new ReserveTempBO().setTimestamp(reserveOrder.getTimestamp());
//        redisTemplate.opsForValue().set(key, JSON.toJSONString(bo), expire, TimeUnit.SECONDS);
//
//        // 2. 查询出之前的数据并取消该预约单
//        CureReserveOrder mergeReserve = this.getOne(Wrappers.<CureReserveOrder>lambdaQuery()
//                .eq(CureReserveOrder::getUcDoctorId, cureReserveInfoRequest.getUcDoctorId())
//                .eq(CureReserveOrder::getUcPatientId, cureReserveInfoRequest.getUcPatientId())
//                .eq(CureReserveOrder::getId, reserveOrder.getReserveId()));
//
//        // 处理取消预约单
//        handleCacheCancelReserve(mergeReserve, cureReserveInfoRequest.getBusinessSourceId());
//    }

//    private void handleCacheCancelReserve(CureReserveOrder mergeReserve, String businessSourceId) {
//        if (mergeReserve == null) {
//            return;
//        }
//        InvalidAndCreatReserveRequest invalidAndCreatReserveRequest = new InvalidAndCreatReserveRequest();
//        invalidAndCreatReserveRequest.setCancelReserveId(mergeReserve.getId())
//                .setUpdateBy(mergeReserve.getCreatedBy())
//                .setUpdateRole(mergeReserve.getCreatedAccountType())
//                .setFailReasonType(FailReasonTypeEnum.CANCEL_DATE_OTHER.getValue())
//                .setFailReasonContent(FailReasonTypeEnum.CANCEL_DATE_OTHER.getDoctorDesc())
//                .setBusinessSourceId(businessSourceId)
//                .setBusinessSourceType(CureReserveConstant.SOURCE_TYPE_ONLINE_PRES);
//        handleCancelReserve(invalidAndCreatReserveRequest);
//    }

    private CureReserveOrder getMergeReserve(CureReserveInfoRequest cureReserveInfoRequest, CureReserveOrder preSaveReserveInfo) {
        String key = RedisKeyGenerator.reserveDate48hKey(cureReserveInfoRequest.getUcDoctorId(), cureReserveInfoRequest.getUcPatientId());
        String value = redisTemplate.opsForValue().get(key);
        Long expire = redisTemplate.getExpire(key);
        CureReserveOrder mergeReserve = null;
        if (StrUtil.isEmpty(value)) {
            // 如果没有值  则设置值
            ReserveTempBO bo = new ReserveTempBO().setReserveDate(preSaveReserveInfo.getReserveDate()).setReserveId(preSaveReserveInfo.getId())
                    .setReserveDateDetail(preSaveReserveInfo.getReserveDateDetail()).setRevisitType(preSaveReserveInfo.getRevisitType())
                    .setBusinessSourceId(cureReserveInfoRequest.getBusinessSourceId()).setTimestamp(new Date().getTime());
            redisTemplate.opsForValue().set(key, JSON.toJSONString(bo), reserve48hDelayMinutes, TimeUnit.MINUTES);
        } else {
            // 如果有值  查询出需要更新的 全部更新为最新的
            ReserveTempBO reserveOrder = JSON.parseObject(value, ReserveTempBO.class);
            if (reserveOrder.getReserveId() != null) {
                mergeReserve = this.getOne(Wrappers.<CureReserveOrder>lambdaQuery()
                        .eq(CureReserveOrder::getUcDoctorId, cureReserveInfoRequest.getUcDoctorId())
                        .eq(CureReserveOrder::getUcPatientId, cureReserveInfoRequest.getUcPatientId())
                        .eq(CureReserveOrder::getId, reserveOrder.getReserveId()));

                // 修改one的时间及状态  状态变更逻辑：当有修改时状态重置为待患者确认，其他情况保持原状态
                if (preSaveReserveInfo.getReserveDate().getTime() != mergeReserve.getReserveDate().getTime()
                        || !preSaveReserveInfo.getReserveDateDetail().equals(mergeReserve.getReserveDateDetail())
                        || !preSaveReserveInfo.getRevisitType().equals(mergeReserve.getRevisitType())) {
                    log.info("confirmSaveReserve 48小时内合并处方复诊预约单 复诊预约时间或方式有修改,直接覆盖原复诊预约单并重置流程, preSaveReserveId={}, mergeReserveId={}", preSaveReserveInfo.getId(), mergeReserve.getId());
                    mergeReserve.setReserveDate(preSaveReserveInfo.getReserveDate()).setReserveDateDetail(preSaveReserveInfo.getReserveDateDetail())
                            .setRevisitType(preSaveReserveInfo.getRevisitType()).setUpdateAt(new Date())
                            .setUpdateBy(-1 * preSaveReserveInfo.getUpdateBy())
                            .setReserveState(ReserveStateEnum.MODIFY.getValue())
                            .setPatientConfirmType(CureReserveConstant.CONFIRM_TYPE_TODO)
                            .setDoctorConfirmType(CureReserveConstant.CONFIRM_TYPE_AGREE);
                    this.updateById(mergeReserve);

                    // 重新设置redis的value  不重置过期时间
                    ReserveTempBO bo = new ReserveTempBO().setTimestamp(reserveOrder.getTimestamp())
                            .setReserveDate(mergeReserve.getReserveDate())
                            .setReserveId(mergeReserve.getId())
                            .setReserveDateDetail(mergeReserve.getReserveDateDetail())
                            .setRevisitType(mergeReserve.getRevisitType())
                            .setBusinessSourceId(reserveOrder.getBusinessSourceId());
                    redisTemplate.opsForValue().set(key, JSON.toJSONString(bo), expire, TimeUnit.SECONDS);
                } else {
                    log.info("confirmSaveReserve 48小时内合并处方复诊预约单 复诊预约时间或方式无修改,直接复用原复诊预约单, preSaveReserveId={}, mergeReserveId={}", preSaveReserveInfo.getId(), mergeReserve.getId());
                }

            } else {
                // 重新设置redis的value  不重置过期时间
                ReserveTempBO bo = new ReserveTempBO().setTimestamp(reserveOrder.getTimestamp())
                        .setReserveDate(preSaveReserveInfo.getReserveDate())
                        .setReserveId(preSaveReserveInfo.getId())
                        .setReserveDateDetail(preSaveReserveInfo.getReserveDateDetail())
                        .setRevisitType(preSaveReserveInfo.getRevisitType())
                        .setBusinessSourceId(cureReserveInfoRequest.getBusinessSourceId());
                redisTemplate.opsForValue().set(key, JSON.toJSONString(bo), expire, TimeUnit.SECONDS);
            }
        }
        log.info("getMergeReserve redisKey={}, value={},expire={}, mergeReserve={}", key, value, expire, mergeReserve);
        return mergeReserve;
    }

    @Override
    public Result<CureReserveInfoResponse> saveReserve(CureReserveInfoRequest request) {
        // 校验是否已处理  未失效的数据
        CureReserveOrder preReserveInfo = this.getPresPreSave(request);
        if (preReserveInfo != null) {
            log.error("该业务已生成复诊记录, 无需再生成 reserveId={}，request={}", preReserveInfo.getId(), request);
            return null;
        }

        // 获取医生基本信息
        ReserveBaseInfoVO reserveBaseInfoVO = doctorMapper.getDoctorInfo(request.getUcDoctorId());
        Wrapper<Doctor> doctorWrapper = Wrappers.<Doctor>lambdaQuery().eq(Doctor::getUcUserId, request.getUcDoctorId());
        Doctor doctor = doctorMapper.selectOne(doctorWrapper);

        // 获取当前用户基本信息
        Patient patient = selectPatientByUcUserId(request.getUcPatientId());

        // 构建复诊信息
        CureReserveOrder cureReserveInfo = buildAndSaveCureReserveInfo(request, reserveBaseInfoVO, doctor, patient);

        // 处理创建复诊预约单埋点
        handleReserveTrace(request, cureReserveInfo);

        // 处理发送卡片消息及日志、待办
        handleSendMsgAndRecordLog(cureReserveInfo, request);

        if (AccountTypeEnum.isPatient(request.getCreatedAccountType()) && YesNoEnum.NO.getValue().equals(cureReserveInfo.getIsDeleted())) {
            // 发送mq审核有效扫码
            sendEffectiveScanAuditMQ(cureReserveInfo);
        }
        // 2025-11-19 ai复诊 去除这条短信发送
        // 发送延时mq 患者未确认发送短信提示
//        SendCureSmsMqSms sendCureSmsMqSms = new SendCureSmsMqSms();
//        sendCureSmsMqSms.setReserveId(cureReserveInfo.getId());
//        mqMessageHandler.sendSelfDefineDelayMsg(sendUnconfirmedAppointmentSmsTopic, null, sendUnconfirmedAppointmentSmsSeconds, sendCureSmsMqSms);
        String key = RedisKeyGenerator.genCureRecommendModifyKey(cureReserveInfo.getId());
        redisTemplate.opsForValue().set(key, request.getModifyReserveDateFlag().toString(), 1, TimeUnit.HOURS);
        return Result.success(getCureReserveInfoResponseByCureReserveOrder(cureReserveInfo));

    }

    private void handleReserveTrace(CureReserveInfoRequest request, CureReserveOrder cureReserveInfo) {
        log.info("saveReserve handleReserveTrace 处理埋点 request={}, cureReserveInfo={}", request, cureReserveInfo);
        if (YesNoEnum.NO.getValue().equals(cureReserveInfo.getIsDeleted())) {
            // 当为逻辑删除时说明是预保存 实际保存时才处理该逻辑
            Integer reserveEntry = request.getReserveEntry() == null ? ReserveEntryEnum.RESERVE_ENTRY_ADD_SUPPLEMENT.getValue() : request.getReserveEntry();
            Integer modifyReserveDateFlag = request.getModifyReserveDateFlag();
            consultHandler.handleCureReserveActionRecordTrace(cureReserveInfo, reserveEntry, modifyReserveDateFlag,
                    CureReserveActionRecordInfo.ACTION_ADD, null, cureReserveInfo.getCreatedAccountType());
        }
    }

    private void handleSendMsgAndRecordLog(CureReserveOrder cureReserveInfo, CureReserveInfoRequest request) {
        if (YesNoEnum.YES.getValue().equals(cureReserveInfo.getIsDeleted())) {
            // 当为逻辑删除时说明是预保存 实际保存时才处理该逻辑
            return;
        }

        // 调用日志服务，存储操作日志
        CureReserveStatusChangeRequest changeRequest = new CureReserveStatusChangeRequest();
        changeRequest.setUcUserId(cureReserveInfo.getCreatedBy()).setRole(cureReserveInfo.getCreatedAccountType());
        // 构建备注
        String remark = buildHealthLogRemark(CureHealthLogRemarkSourceEnum.CREATE_CURE.getCode(), request.getModifyReserveDateFlag(), request.getReserveType(), request.getBusinessSourceType(), request.getBusinessSourceId(), null, null);
        if (Objects.nonNull(request.getIfTomorrowTag()) && Objects.equals(Boolean.TRUE, request.getIfTomorrowTag()) && cureReserveInfo.getReserveState().equals(ReserveStateEnum.TO_CONSULT.getValue())) {
            saveReserveLog(changeRequest, cureReserveInfo, "选择第二日，确定复诊预约单", remark, ReserveOperationEnum.RESERVE_CONFIRM_DATE);
        } else if (cureReserveInfo.getReserveState().equals(ReserveStateEnum.TO_CONSULT.getValue())) {
            saveReserveLog(changeRequest, cureReserveInfo, cureReserveInfo.createReserveRole(cureReserveInfo.getCreatedAccountType()) + "确认复诊预约单", remark, ReserveOperationEnum.RESERVE_CONFIRM_DATE);
        } else {
            saveReserveLog(changeRequest, cureReserveInfo, String.format(HealthLogConstant.RESERVE_ORDER_CREATE_OPERATION, DateStrUtil.cardDateLogFormat(cureReserveInfo.getReserveDate()), cureReserveInfo.getRevisitType() != null ? RevisitTypeEnum.getValueByCode(cureReserveInfo.getRevisitType()) : RevisitTypeEnum.OFFLINE.getValue()), remark, ReserveOperationEnum.INITIATE_APPOINTMENT);
        }

        // 当为医生处理时 需要发送医生待办  同时发送预约单卡片及
        if (ReserveStateEnum.TO_BE_CONTACTED.getValue() == cureReserveInfo.getReserveState()
                && CureReserveConstant.CONFIRM_TYPE_TODO.equals(cureReserveInfo.getDoctorConfirmType())) {
            // 发送mq处理待办
            sendDoctorBacklog(cureReserveInfo, cureReserveInfo.getCreatedBy(), cureReserveInfo.getCreatedAccountType());
        }

        //主状态为待患者确认，发送公众号消息
        if (Objects.equals(cureReserveInfo.getReserveState(), ReserveStateEnum.MODIFY.getValue())) {
            log.info("CureReserveOrderServiceImpl[]saveReserve[]handleSendMsgAndRecordLog[]cureReserveOrder:{}", cureReserveInfo);
            patientFeign.sendPatientCureMessage(cureReserveInfo.getUcDoctorId(), cureReserveInfo.getUcPatientId(), cureReserveInfo.getCreatedAccountType());
        }

        //当状态为待就诊时，发送BD日程
        if (ReserveStateEnum.TO_CONSULT.getValue() == cureReserveInfo.getReserveState()) {
            doctorAssistantMqHandler.sendLeTaoTaskMqMsg(buildLeTaoTaskMqMsg(cureReserveInfo, cureReserveInfo.getCreatedBy()));
            //发送医生日程
            log.info("CureReserveOrderServiceImpl[]saveReserve[]handleSendMsgAndRecordLog[]cureReserveInfo:{}", cureReserveInfo);
            doctorAssistantMqHandler.generateReserveSchedule(cureReserveInfo);
        }


        // 发送卡片
        // 29020:生成复诊预约单（双方都确认）.29021:待医生确认复诊预约单.29022:待患者确认复诊预约单
        // 50603:（系统消息）医生不同意预约单.50604:（系统消息）患者不同意预约单
        // 确定同意走卡片，不同意走系统消息
        dealReserveMessage(cureReserveInfo.getId(), ReserveOperationEnum.RESERVE_SUPPLEMENT_START_RESERVE.getValue());

    }

    @Override
    public CureReserveOrder getPresPreSave(CureReserveInfoRequest cureReserveInfoRequest) {
        // 查询
        List<ReserveSourceRelation> reserveSourceRelations = reserveSourceRelationService
                .getByBusinessSource(Collections.singletonList(cureReserveInfoRequest.getBusinessSourceId()),
                        cureReserveInfoRequest.getBusinessSourceType());
        List<CureReserveOrder> list = new ArrayList<>();
        if (CollectionUtil.isNotEmpty(reserveSourceRelations)) {
            Set<Long> reserveIds = reserveSourceRelations.stream().map(ReserveSourceRelation::getReserveId).collect(Collectors.toSet());
            list = this.list(Wrappers.<CureReserveOrder>lambdaQuery()
                    .in(CureReserveOrder::getId, reserveIds)
                    .eq(CureReserveOrder::getUcDoctorId, cureReserveInfoRequest.getUcDoctorId())
                    .eq(CureReserveOrder::getUcPatientId, cureReserveInfoRequest.getUcPatientId())
                    .eq(CureReserveOrder::getReserveType, CureReserveConstant.RESERVE_TYPE_APPOINTMENT)
                    .ne(CureReserveOrder::getReserveState, ReserveStateEnum.INVALID.getValue())
                    .orderByDesc(CureReserveOrder::getId)
            );
        }
        if (CollectionUtils.isEmpty(list)) {
            log.info("未查询到对应需要保存的复诊信息, cureReserveInfoRequest={}", cureReserveInfoRequest);
            return null;
        }
        if (list.size() > 1) {
            log.error("查询到多条记录，数据异常, cureReserveInfoRequest={}， list={}", cureReserveInfoRequest, list);
        }
        return list.get(0);
    }

    @Override
    public CureReserveOrder getPresPreSaveWithLogicDelete(CureReserveInfoRequest cureReserveInfoRequest) {
        // 查询
        List<CureReserveOrder> list = new ArrayList<>();
        String businessSourceId = cureReserveInfoRequest.getBusinessSourceId();
        list = this.baseMapper.getReserveByUcDoctorIdAndPatientIdAndBusinessId(cureReserveInfoRequest.getUcDoctorId(),
                cureReserveInfoRequest.getUcPatientId(), businessSourceId);
        if (CollectionUtils.isEmpty(list)) {
            log.info("未查询到对应需要保存的复诊信息, cureReserveInfoRequest={}", cureReserveInfoRequest);
            return null;
        }
        if (list.size() > 1) {
            log.error("查询到多条记录，数据异常, cureReserveInfoRequest={}， list={}", cureReserveInfoRequest, list);
        }
        return list.get(0);
    }

    @Override
    public Result<Void> invalidReserve(CureReserveInfoRequest request) {
        //  只查询处方类型  未失效的数据
        CureReserveOrder order = this.getPresPreSave(request);
        if (order == null) {
            log.info("作废处方时失效复诊预约: 未查询到需要失效的数据,直接结束 invalidReserve request={}", request);
            return Result.success();
        }
        // 查询绑定关系  如果有多条，则取消该绑定关系  如果只有一条则处理取消预约单
        List<ReserveSourceRelation> reserveSourceRelations = reserveSourceRelationService.getByReserveId(order.getId());
        if (CollectionUtil.isNotEmpty(reserveSourceRelations) && reserveSourceRelations.size() > 1) {
            // 直接解除绑定关系， 然后结束即可
            List<ReserveSourceRelation> relations = reserveSourceRelations.stream()
                    .filter(i -> i.getBusinessType().equals(CureReserveConstant.SOURCE_TYPE_ONLINE_PRES)
                            && i.getBusinessId().equals(request.getBusinessSourceId())).collect(Collectors.toList());
            reserveSourceRelationService.logicRemove(relations);
            return Result.success();
        }

        // 处理取消预约单
        InvalidAndCreatReserveRequest invalidAndCreatReserveRequest = new InvalidAndCreatReserveRequest();
        invalidAndCreatReserveRequest.setCancelReserveId(order.getId())
                .setUpdateBy(order.getCreatedBy())
                .setUpdateRole(order.getCreatedAccountType())
                .setFailReasonType(FailReasonTypeEnum.CANCEL_INVALID_RECOM.getValue())
                .setFailReasonContent(FailReasonTypeEnum.CANCEL_INVALID_RECOM.getDoctorDesc())
                .setBusinessSourceId(request.getBusinessId().toString())
                .setBusinessSourceType(request.getBusinessSourceType());
        handleCancelReserve(invalidAndCreatReserveRequest);
//        // 处理失效
//        this.update(Wrappers.<CureReserveOrder>lambdaUpdate().eq(CureReserveOrder::getId, order.getId())
//                .set(CureReserveOrder::getReserveState, ReserveStateEnum.INVALID.getValue())
//                .set(CureReserveOrder::getUpdateBy, order.getCreatedBy()));

        // 处方作废，失效【复诊预约】待办
        patientBacklogHandler.sendCompleteOrInvalidPatientBacklogMq(PatientBacklogBusinessTypeEnum.CURE_RESERVE.getValue(),
                PatientBacklogOperationEnum.EXPIRE_CURE_RESERVE.getValue(), String.valueOf(invalidAndCreatReserveRequest.getCancelReserveId()));

        // 用药建议作废，失效【复诊提醒】待办
        patientBacklogHandler.sendCompleteOrInvalidPatientBacklogMq(PatientBacklogBusinessTypeEnum.CURE_REMIND.getValue(),
                PatientBacklogOperationEnum.EXPIRE_CURE_REMIND.getValue(), String.valueOf(invalidAndCreatReserveRequest.getCancelReserveId()));

        return Result.success();
    }


    @Override
    public AppointmentCardVO getPatientLastAppointmentCard(CureReserveAssistantRequest cureReserveAssistantRequest) {
        return cureReserveOrderMapper.getPatientLastAppointmentCard(cureReserveAssistantRequest);
    }

    @Override
    public AppointmentCardVO patientLastCureForNewRule(CureReserveAssistantRequest cureReserveAssistantRequest) {
        if (Objects.isNull(cureReserveAssistantRequest.getUcDoctorId()) || Objects.isNull(cureReserveAssistantRequest.getUcPatientId())) {
            return null;
        }
        //先获取最新预约单原则
        List<CureReserveInfoResponse> cureReserveListAndOrder = getCureReserveListAndOrder(cureReserveAssistantRequest.getUcPatientId(), cureReserveAssistantRequest.getUcDoctorId(), new Date());
        if (CollectionUtils.isEmpty(cureReserveListAndOrder)) {
            return null;
        }
        Long reserveId = cureReserveListAndOrder.get(0).getReserveId();
        cureReserveAssistantRequest.setReserveId(reserveId);
        return cureReserveOrderMapper.getPatientLastAppointmentCard(cureReserveAssistantRequest);
    }

    @Override
    public CureReserveDTO getCureReserveBySource(Integer businessType, String businessId) {
        CureReserveOrder order = this.baseMapper.getCureReserveBySource(businessType, businessId);
        CureReserveDTO dto = new CureReserveDTO();
        if (order != null) {
            dto.setCureReserveId(order.getId());
            dto.setReserveSn(order.getReserveSn());
            dto.setReserveState(order.getReserveState());
            dto.setReserveDate(order.getReserveDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
            dto.setRevisitType(order.getRevisitType());
        }
        return dto;
    }

    @Override
    public List<CureReserveDTO> getCureReserveBySourceIds(Integer businessType, List<String> businessIds) {
        if (Objects.isNull(businessType) || CollectionUtils.isEmpty(businessIds)) {
            return new ArrayList<>();
        }
        return this.baseMapper.getCureReserveByBusinessTypeAndBusinessIds(businessType, businessIds);
    }

    @Override
    public CureReserveDTO getCureReserveDTOById(Long cureReserveId) {
        return this.baseMapper.getCureReserveDTOById(cureReserveId);
    }

    @Override
    public List<UnRevisitReasonEnum> getAllUnRevisitReason() {
        return UnRevisitReasonEnum.getAllUnRevisitReasonEnum().stream()
                .filter(unRevisitReasonEnum -> Objects.equals(1, unRevisitReasonEnum.getPageDisplay()))
                .collect(Collectors.toList());
    }

    @Override
    public Boolean recordUnRevisitReason(RecordUnRevisitReasonRequest request) {
        checkParam(request);
        CureReserveOrder reserveOrder = this.getById(request.getReserveId());
        if (reserveOrder == null) {
            return false;
        }

        reserveOrder.setUnRevisitReason(request.getUnRevisitReason()).setUnRevisitSupplement(request.getUnRevisitSupplement())
                .setUpdateBy(request.getUpdateBy()).setUpdateAt(new Date());
        this.updateById(reserveOrder);
        return true;
    }

    @Override
    public CureReserveInfoResponse baseDetail(Long reserveId) {
        CureReserveOrder reserve = this.getById(reserveId);
        CureReserveInfoResponse response = getCureReserveInfoResponseByCureReserveOrder(reserve);
        // 处理未复诊原因展示文案
        handleFormatUnRevisitReasonStr(response);
        return response;
    }

    @Override
    public List<CureReserveWorkOrderDTO> getContactedCureReservesByDate(LocalDate localDate) {
        Date startDate = CureDateUtils.getLocalDateDayStartConvertToDate(localDate);
        Date endDate = CureDateUtils.getLocalDateDayEndConvertToDate(localDate);
        List<CureReserveOrder> cureReserveOrderList = this.baseMapper.selectList(Wrappers.<CureReserveOrder>lambdaQuery()
                .eq(CureReserveOrder::getReserveState, ReserveStateEnum.CONTACTED.getValue())
                .between(CureReserveOrder::getReserveDate, startDate, endDate)
                .eq(CureReserveOrder::getReserveType, CureServiceEnum.REVISIT_REGISTRATION.getBusinessCode())
                .eq(CureReserveOrder::getIsDeleted, YesNoEnum.NO.getValue()));
        List<CureReserveWorkOrderDTO> list = new ArrayList<>();
        if (CollUtil.isNotEmpty(cureReserveOrderList)) {
            cureReserveOrderList.forEach(cureReserveOrder -> {
                CureReserveWorkOrderDTO dto = new CureReserveWorkOrderDTO();
                BeanUtils.copyProperties(cureReserveOrder, dto);
                dto.setCureReserveId(cureReserveOrder.getId());
                list.add(dto);
            });
        }
        return list;
    }

    private void handleFormatUnRevisitReasonStr(CureReserveInfoResponse response) {
        if (StrUtil.isEmpty(response.getUnRevisitReason())) {
            return;
        }
        String unRevisitReasonStr = UnRevisitReasonEnum.getUnRevisitReasonStr(response.getUnRevisitReason(), response.getUnRevisitSupplement());
        response.setUnRevisitReasonStr(unRevisitReasonStr);
    }

    private void checkParam(RecordUnRevisitReasonRequest request) {
        for (String reason : request.getUnRevisitReason().split(StrUtil.COMMA)) {
            AssertUtils.notTrue(Integer.parseInt(reason) > 10, "未就诊原因格式错误");
            AssertUtils.notTrue(Integer.parseInt(reason) < 0, "未就诊原因格式错误");
        }
        if (request.getUpdateBy() == null) {
            request.setUpdateBy(UserUtil.getUserId());
        }
    }

    @Override
    public PageResult<CureReserveInfoResponse> reserveList(com.drstrong.health.common.request.cure.CureReserveOrderNewRequest request) {
        CureReserveOrderNewRequest cureReserveOrderNewRequest = BeanMapper.map(request, CureReserveOrderNewRequest.class);
        PageResult<CureReserveOrderNewVO> result = queryPageNew(request.getPage(), request.getPageSize(), cureReserveOrderNewRequest);

        List<CureReserveInfoResponse> vos = new ArrayList<>();
        for (CureReserveOrderNewVO cureReserveOrderNewVO : result.getList()) {
            CureReserveInfoResponse vo = BeanMapper.map(cureReserveOrderNewVO, CureReserveInfoResponse.class);
            vo.setReserveId(cureReserveOrderNewVO.getId());
            vos.add(vo);
        }
        return new PageResult<CureReserveInfoResponse>(vos, (int) result.getTotalCount(), request.getPageSize(), request.getPage());
    }

    @Override
    public Boolean existWriteOffRecord(Long workOrderId) {
        LambdaQueryWrapper<ReConsultationReservationWriteOffRecord> queryWrapper = new LambdaQueryWrapper<ReConsultationReservationWriteOffRecord>().eq(ReConsultationReservationWriteOffRecord::getWorkOrderId, workOrderId);
        List<ReConsultationReservationWriteOffRecord> recordList = reservationWriteOffRecordMapper.selectList(queryWrapper);
        return CollUtil.isNotEmpty(recordList);
    }

    @Override
    public CureReserveOrderVO getCureReserveByBusinessTypeAndId(Integer businessType, String businessId) {
        CureReserveOrder order = this.baseMapper.getCureReserveBySource(businessType, businessId);
        CureReserveOrderVO vo = new CureReserveOrderVO();
        if (order != null) {
            vo.setId(order.getId());
            vo.setReserveSn(order.getReserveSn());
            vo.setReserveState(order.getReserveState());
            vo.setRevisitType(order.getRevisitType());
            vo.setReserveDate(DateUtil.formatDateTime(order.getReserveDate()));
            vo.setReserveDateDetail(order.getReserveDateDetail());
            vo.setDoctorIntentionDateDetail(order.getDoctorIntentionDateDetail());
        }
        return vo;
    }

    @Override
    public Boolean existReserveByUcUserIdAndTime(com.drstrong.health.common.request.cure.CureReserveOrderNewRequest cureReserveOrderNewRequest) {
        List<CureReserveOrder> list = this.baseMapper.getReserveByUcUserIdAndTime(cureReserveOrderNewRequest.getUcDoctorId(), cureReserveOrderNewRequest.getUcPatientId(), cureReserveOrderNewRequest.getUcUserId(), cureReserveOrderNewRequest.getCreatedAtFrom(), cureReserveOrderNewRequest.getCreatedAtTo());
        return CollUtil.isNotEmpty(list);
    }

    @Override
    public List<CureReserveInfoResponse> baseDetailList(com.drstrong.health.common.request.cure.CureReserveOrderNewRequest cureReserveOrderNewRequest) {
        // 安全问题处理
        if (cureReserveOrderNewRequest.getUcDoctorId() == null && cureReserveOrderNewRequest.getUcPatientId() == null && CollectionUtils.isEmpty(cureReserveOrderNewRequest.getIdList())) {
            log.info("条件为空的全表查询直接返回空");
            return new ArrayList<>();
        }
        LambdaQueryWrapper<CureReserveOrder> queryWrapper = new LambdaQueryWrapper<CureReserveOrder>()
                .eq(Objects.nonNull(cureReserveOrderNewRequest.getUcDoctorId()), CureReserveOrder::getUcDoctorId, cureReserveOrderNewRequest.getUcDoctorId())
                .eq(Objects.nonNull(cureReserveOrderNewRequest.getUcPatientId()), CureReserveOrder::getUcPatientId, cureReserveOrderNewRequest.getUcPatientId())
                .in(CollectionUtils.isNotEmpty(cureReserveOrderNewRequest.getIdList()), CureReserveOrder::getId, cureReserveOrderNewRequest.getIdList());
        List<CureReserveOrder> list = this.list(queryWrapper);
        List<CureReserveInfoResponse> returnList = new ArrayList<>();
        if (CollUtil.isNotEmpty(list)) {
            list.forEach(cureReserveOrder -> {
                CureReserveInfoResponse response = getCureReserveInfoResponseByCureReserveOrder(cureReserveOrder);
                returnList.add(response);
            });
        }
        return returnList;
    }

    @Override
    public Long getCureReserveId(Long ucPatientId, Long ucDoctorId) {
        return this.baseMapper.getCureReserveId(ucDoctorId, ucPatientId);
    }

    @Override
    public List<CureReserveWorkOrderDTO> queryList(com.drstrong.health.common.request.cure.CureReserveOrderNewRequest request) {
        Ensure.that(request).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        CureReserveOrderNewRequest cureReserveOrderNewRequest = BeanMapper.map(request, CureReserveOrderNewRequest.class);
        QueryWrapper<CureReserveOrder> entityWrapper = buildEntityNewWrapper(cureReserveOrderNewRequest);
        if (entityWrapper == null) {
            return Collections.emptyList();
        }
        List<CureReserveOrder> list = this.baseMapper.selectList(entityWrapper);
        if (CollUtil.isEmpty(list)) {
            return new ArrayList<>();
        }
        List<CureReserveWorkOrderDTO> dtoList = new ArrayList<>(list.size());
        list.forEach(cureReserveOrder -> {
            CureReserveWorkOrderDTO dto = new CureReserveWorkOrderDTO();
            BeanUtils.copyProperties(cureReserveOrder, dto);
            dto.setCureReserveId(cureReserveOrder.getId());
            dtoList.add(dto);
        });
        return dtoList;
    }

    @Override
    public Boolean checkIfCombinedDate(Long ucPatientId, Long ucDoctorId, Date reserveDate) {
        try {
            Ensure.that(ucPatientId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
            Ensure.that(ucDoctorId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
            if (Objects.isNull(reserveDate)) {
                return Boolean.FALSE;
            }
            //reserveDate转为yyyy-mm-dd
            String startTime = DateUtil.format(reserveDate, "yyyy-MM-dd 00:00:00");
            String endTime = DateUtil.format(reserveDate, "yyyy-MM-dd 23:59:59");
            List<Integer> reserveStates = new ArrayList<>();
            reserveStates.add(ReserveStateEnum.TO_BE_CONTACTED.getValue());
            reserveStates.add(ReserveStateEnum.TO_CONSULT.getValue());
            reserveStates.add(ReserveStateEnum.MODIFY.getValue());
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            log.info("校验是否当天存在待就诊或待确认预约单入参ucPatientId：{} ucDoctorId:{} reserveDate:{} startTime:{} endTime:{} reserveStates:{}",
                    ucPatientId, ucDoctorId, reserveDate, startTime, endTime, reserveStates);
            Integer count = this.baseMapper.selectCount(Wrappers.<CureReserveOrder>lambdaQuery()
                    .eq(CureReserveOrder::getUcPatientId, ucPatientId)
                    .eq(CureReserveOrder::getUcDoctorId, ucDoctorId)
                    .in(CureReserveOrder::getReserveState, reserveStates)
                    .ge(CureReserveOrder::getReserveDate, dateFormat.parse(startTime))
                    .le(CureReserveOrder::getReserveDate, dateFormat.parse(endTime))
            );
            return count > 0 ? Boolean.TRUE : Boolean.FALSE;
        } catch (Exception e) {
            log.error("校验是否当天存在待就诊或待确认预约单失败ucPatientId：{} ucDoctorId：{} reserveDate：{} error:{}", ucPatientId, ucDoctorId, reserveDate, e);
            return Boolean.FALSE;
        }
    }


    public List<CureReserveInfoResponse> getIfExistCureReserveList(Long ucPatientId, Long ucDoctorId, Date reserveDate) {
        log.info("查询上一个开具且符合状态要求的一条预约单ucPatientId：{} ucDoctorId：{} getCureReserveListAndStates:{}", ucPatientId, ucDoctorId, getCureReserveListAndOrderStates);
        Ensure.that(ucPatientId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(ucDoctorId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(reserveDate).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);

        try {
            List<CureReserveOrder> cureReserveOrderList = this.baseMapper.selectList(Wrappers.<CureReserveOrder>lambdaQuery()
                    .eq(CureReserveOrder::getUcPatientId, ucPatientId)
                    .eq(CureReserveOrder::getUcDoctorId, ucDoctorId)
                    .eq(CureReserveOrder::getIsDeleted, YesNoEnum.NO.getValue())
                    .eq(CureReserveOrder::getReserveType, CureServiceEnum.REVISIT_REGISTRATION.getBusinessCode())
                    .in(CureReserveOrder::getReserveState, getCureReserveListAndOrderStates)
                    .orderByDesc(CureReserveOrder::getId)
            );

            if (CollectionUtils.isEmpty(cureReserveOrderList)) {
                return new ArrayList<>();
            }
            List<CureReserveInfoResponse> returnList = new ArrayList<>();
            if (CollUtil.isNotEmpty(cureReserveOrderList)) {
                cureReserveOrderList.forEach(cureReserveOrder -> {
                    CureReserveInfoResponse response = getCureReserveInfoResponseByCureReserveOrder(cureReserveOrder);
                    returnList.add(response);
                });
            }
            // 对列表按reserveDate进行排序：当天 > 过去 > 未来，过去和未来越接近当天排越前
            returnList.sort((o1, o2) -> {
                Date date1 = o1.getReserveDate();
                Date date2 = o2.getReserveDate();

                // 判断是否是当天
                boolean isSameDay1 = DateUtils.isSameDay(date1, reserveDate);
                boolean isSameDay2 = DateUtils.isSameDay(date2, reserveDate);

                if (isSameDay1 && !isSameDay2) {
                    // date1是当天，排前面
                    return -1;
                } else if (!isSameDay1 && isSameDay2) {
                    // date2是当天，排前面
                    return 1;
                }

                // 如果都不是当天，按时间远近排序
                boolean isBefore1 = date1.before(reserveDate);
                boolean isBefore2 = date2.before(reserveDate);

                if (isBefore1 && !isBefore2) {
                    // date1是过去的日期，排前面
                    return -1;
                } else if (!isBefore1 && isBefore2) {
                    // date2是过去的日期，排前面
                    return 1;
                } else if (isBefore1 && isBefore2) {
                    // 都是过去的日期，越接近当天的排前面
                    return Long.compare(Math.abs(reserveDate.getTime() - date1.getTime()), Math.abs(reserveDate.getTime() - date2.getTime()));
                } else {
                    // 都是未来的日期，越接近当天的排前面
                    return Long.compare(Math.abs(date1.getTime() - reserveDate.getTime()), Math.abs(date2.getTime() - reserveDate.getTime()));
                }
            });
            log.info("查询待就诊或待确认预约单，并按第一优先级原则返回参数:{}", returnList);
            return returnList;
        } catch (Exception e) {
            log.error("查询待就诊或待确认预约单，并按第一优先级原则失败ucPatientId：{} ucDoctorId：{} error:{}", ucPatientId, ucDoctorId, e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<CureReserveInfoResponse> getCureReserveListAndOrder(Long ucPatientId, Long ucDoctorId, Date reserveDate) {
        log.info("查询待就诊或待确认预约单，并按第一优先级开始ucPatientId：{} ucDoctorId：{} reserveDate：{} getCureReserveListAndOrderStates:{}", ucPatientId, ucDoctorId, reserveDate, getCureReserveListAndOrderStates);
        //查询待就诊或待确认预约单，并按第一优先级：当天>以前>未来 第二优先级:取最近一条排序
        Ensure.that(ucPatientId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(ucDoctorId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(reserveDate).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);

        try {
            //根据医生、患者查询最近的一条待确认、待就诊的预约单
            List<CureReserveOrder> cureReserveOrderList = this.baseMapper.selectList(Wrappers.<CureReserveOrder>lambdaQuery()
                    .eq(CureReserveOrder::getUcPatientId, ucPatientId)
                    .eq(CureReserveOrder::getUcDoctorId, ucDoctorId)
                    .eq(CureReserveOrder::getIsDeleted, YesNoEnum.NO.getValue())
                    .eq(CureReserveOrder::getReserveType, CureServiceEnum.REVISIT_REGISTRATION.getBusinessCode())
                    .in(CureReserveOrder::getReserveState, getCureReserveListAndOrderStates)
                    .orderByDesc(CureReserveOrder::getId)
            );
            if (CollectionUtils.isEmpty(cureReserveOrderList)) {
                return new ArrayList<>();
            }
            List<CureReserveInfoResponse> returnList = new ArrayList<>();
            if (CollUtil.isNotEmpty(cureReserveOrderList)) {
                cureReserveOrderList.forEach(cureReserveOrder -> {
                    CureReserveInfoResponse response = getCureReserveInfoResponseByCureReserveOrder(cureReserveOrder);
                    returnList.add(response);
                });
            }
            // 对列表按reserveDate进行排序：当天 > 过去 > 未来，过去和未来越接近当天排越前
            returnList.sort((o1, o2) -> {
                Date date1 = o1.getReserveDate();
                Date date2 = o2.getReserveDate();

                // 判断是否是当天
                boolean isSameDay1 = DateUtils.isSameDay(date1, reserveDate);
                boolean isSameDay2 = DateUtils.isSameDay(date2, reserveDate);

                if (isSameDay1 && !isSameDay2) {
                    // date1是当天，排前面
                    return -1;
                } else if (!isSameDay1 && isSameDay2) {
                    // date2是当天，排前面
                    return 1;
                }

                // 如果都不是当天，按时间远近排序
                boolean isBefore1 = date1.before(reserveDate);
                boolean isBefore2 = date2.before(reserveDate);

                if (isBefore1 && !isBefore2) {
                    // date1是过去的日期，排前面
                    return -1;
                } else if (!isBefore1 && isBefore2) {
                    // date2是过去的日期，排前面
                    return 1;
                } else if (isBefore1 && isBefore2) {
                    // 都是过去的日期，越接近当天的排前面
                    return Long.compare(Math.abs(reserveDate.getTime() - date1.getTime()), Math.abs(reserveDate.getTime() - date2.getTime()));
                } else {
                    // 都是未来的日期，越接近当天的排前面
                    return Long.compare(Math.abs(date1.getTime() - reserveDate.getTime()), Math.abs(date2.getTime() - reserveDate.getTime()));
                }
            });

            log.info("查询待就诊或待确认预约单，并按第一优先级返回参数:{}", returnList);
            return returnList;
        } catch (Exception e) {
            log.error("查询待就诊或待确认预约单，并按第一优先级失败ucPatientId：{} ucDoctorId：{} error:{}", ucPatientId, ucDoctorId, e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<CureReserveOrder> selectCombinedDate(Long ucPatientId, Long ucDoctorId, Date reserveDate) {
        Ensure.that(ucPatientId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(ucDoctorId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        if (Objects.isNull(reserveDate)) {
            return Collections.emptyList();
        }
        try {
            //reserveDate转为yyyy-mm-dd
            String startTime = DateUtil.format(reserveDate, "yyyy-MM-dd 00:00:00");
            String endTime = DateUtil.format(reserveDate, "yyyy-MM-dd 23:59:59");
            List<Integer> reserveStates = new ArrayList<>();
            reserveStates.add(ReserveStateEnum.TO_BE_CONTACTED.getValue());
            reserveStates.add(ReserveStateEnum.TO_CONSULT.getValue());
            reserveStates.add(ReserveStateEnum.MODIFY.getValue());
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            log.info("校验是否当天存在待就诊或待确认预约单入参ucPatientId：{} ucDoctorId:{} reserveDate:{} startTime:{} endTime:{} reserveStates:{}",
                    ucPatientId, ucDoctorId, reserveDate, startTime, endTime, reserveStates);
            return this.list(Wrappers.<CureReserveOrder>lambdaQuery()
                    .eq(CureReserveOrder::getUcPatientId, ucPatientId)
                    .eq(CureReserveOrder::getUcDoctorId, ucDoctorId)
                    .in(CureReserveOrder::getReserveState, reserveStates)
                    .ge(CureReserveOrder::getReserveDate, dateFormat.parse(startTime))
                    .le(CureReserveOrder::getReserveDate, dateFormat.parse(endTime))
            );
        } catch (Exception e) {
            log.error("校验是否当天存在待就诊或待确认预约单列表失败ucPatientId：{} ucDoctorId：{} reserveDate：{} error:{}", ucPatientId, ucDoctorId, reserveDate, e);
            return Collections.emptyList();
        }
    }


    @Override
    public ReserveQueryExistVO queryExistCureReserve(Long ucPatientId, Long ucDoctorId, String reserveDate) {
        Ensure.that(ucPatientId).isNotNull().orThrowBusinessException("患者不能为空");
        Ensure.that(ucDoctorId).isNotNull().orThrowBusinessException("医生不能为空");

        try {
            if (Objects.nonNull(reserveDate)) {
                Boolean exist = checkIfHaveCureForExistQuery(ucPatientId, ucDoctorId, reserveDate);
                if (Boolean.TRUE.equals(exist)) {
                    throw new BusinessException("当天已有门诊就诊预约单");
                }
            }

            List<CureReserveInfoResponse> cureReserveListAndOrder = getCureReserveListAndOrder(ucPatientId, ucDoctorId, new Date());
            ReserveQueryExistVO reserveQueryExistVO = new ReserveQueryExistVO();
            if (CollectionUtils.isEmpty(cureReserveListAndOrder)) {
                return null;
            }

            CureReserveInfoResponse cureReserveOrder = cureReserveListAndOrder.get(0);
            reserveQueryExistVO.setId(cureReserveOrder.getReserveId());
            reserveQueryExistVO.setReserveDateDetail(cureReserveOrder.getReserveDateDetail());
            reserveQueryExistVO.setRevisitType(cureReserveOrder.getRevisitType());
            reserveQueryExistVO.setReserveDateStr(DateUtil.format(cureReserveOrder.getReserveDate(), "yyyy-MM-dd"));
            return reserveQueryExistVO;
        } catch (Exception e) {
            log.error("提交预约单前置弹窗查询失败ucPatientId：{} ucDoctorId：{} error:{}", ucPatientId, ucDoctorId, e);
            throw new BusinessException(e.getMessage());
        }
    }

    @Override
    public ReserveQueryExistVO queryCureReserveVO(Long ucPatientId, Long patientId, Long ucDoctorId) {
        PatientVO patientVO = null;
        if (ObjectUtil.isNull(ucPatientId) && (ObjectUtil.isNull(patientId) || NumberUtil.equals(patientId, 0))) {
            return null;
        }
        if (Objects.nonNull(patientId) && Objects.isNull(ucPatientId)) {
            patientVO = patientFeignPlus.selectById(patientId);
            if (Objects.isNull(patientVO)) {
                throw new BusinessException("患者信息不存在");
            }
            ucPatientId = patientVO.getUcUserId();
        }
        PatientPersonalDoctorDTO patientPersonalDoctorDTO = userFeignPlus.selectDoctorPatientBinding(ucPatientId, ucDoctorId);
        if (ObjectUtil.isNull(patientPersonalDoctorDTO) || ObjectUtil.equals(patientPersonalDoctorDTO.getRelationFlag(), 1)) {
            log.info("医患未绑定,ucPatientId:{}, ucDoctorId:{}", ucPatientId, ucDoctorId);
            return null;
        }
        try {
            List<CureReserveInfoResponse> cureReserveListAndOrder = getIfExistCureReserveList(ucPatientId, ucDoctorId, new Date());
            ReserveQueryExistVO reserveQueryExistVO = new ReserveQueryExistVO();
            if (CollectionUtils.isEmpty(cureReserveListAndOrder)) {
                return null;
            }
            CureReserveInfoResponse cureReserveOrder = cureReserveListAndOrder.get(0);

            // 核销不展示弹窗
            String format = DateUtil.format(new Date(), "yyyy-MM-dd");
            String key = RedisKeyGenerator.getCureWriteOffAndCancelCurrentKey(ucPatientId, ucDoctorId, format);
            if (Objects.nonNull(redisTemplate.opsForValue().get(key))) {
                if (!DateUtil.isSameDay(cureReserveOrder.getCreatedAt(), new Date())) {
                    log.info("当天未核销，不存在取消预约单：{}");
                    return null;
                }
                log.info("当天创建过预约单，展示上一条预约单信息");
            }


            reserveQueryExistVO.setId(cureReserveOrder.getReserveId());
            reserveQueryExistVO.setReserveDateDetail(cureReserveOrder.getReserveDateDetail());
            reserveQueryExistVO.setRevisitType(cureReserveOrder.getRevisitType());
            reserveQueryExistVO.setReserveDateStr(DateUtil.format(cureReserveOrder.getReserveDate(), "yyyy-MM-dd"));
            return reserveQueryExistVO;
        } catch (Exception e) {
            log.error("查询取消弹窗失败ucPatientId：{} ucDoctorId：{} error:{}", ucPatientId, ucDoctorId, e);
            throw new BusinessException(e.getMessage());
        }
    }

    @Override
    public void doUpdateCureReserveList(List<UpdateCureReserveInfoRequest> updateCureReserveInfoRequestList) {
        if (CollectionUtils.isEmpty(updateCureReserveInfoRequestList)) {
            return;
        }

        List<CureReserveOrder> list = this.list(Wrappers.<CureReserveOrder>lambdaQuery()
                .in(CureReserveOrder::getId, updateCureReserveInfoRequestList.stream().map(UpdateCureReserveInfoRequest::getUpdateReserveId).collect(Collectors.toList()))
                .eq(CureReserveOrder::getIsDeleted, YesNoEnum.NO.getValue())
        );
        if (CollectionUtils.isEmpty(list)) {
            log.error("未查询到需要批量取消的预约单, updateCureReserveInfoRequestList={}", updateCureReserveInfoRequestList);
            return;
        }
        log.info("doUpdateCureReserveList 开始更新预约单，updateCureReserveInfoRequestList={}", updateCureReserveInfoRequestList);

        Map<Long, UpdateCureReserveInfoRequest> updateMap = updateCureReserveInfoRequestList.stream().collect(Collectors.toMap(UpdateCureReserveInfoRequest::getUpdateReserveId, p -> p));
        for (CureReserveOrder reserve : list) {
            if (Objects.nonNull(updateMap.get(reserve.getId()))) {
                UpdateCureReserveInfoRequest request = updateMap.get(reserve.getId());
                setUpdateValue(request, reserve);
            }
        }
        this.updateBatchById(list);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean writeOffAndCancelCureReserve(CureReserveWriteOffAndCancelRequest request) {
        //分布式锁，短时间只请求一次
        String lockKey = RedisKeyGenerator.getCureWriteOffAndCancelLockKey(request.getUcPatientId(), request.getUcDoctorId());
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", 10, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.error("writeOffAndCancelCureReserve:频繁请求key:{}", lockKey);
            return Boolean.TRUE;
        }

        try {
            //查询是否已存在预约单
            List<CureReserveInfoResponse> cureReserveListAndOrder = getCureReserveListAndOrder(request.getUcPatientId(), request.getUcDoctorId(), new Date());
            log.info("先核销再取消预约单逻辑，查询是否已存在预约单：{}", cureReserveListAndOrder);
            if (CollectionUtils.isEmpty(cureReserveListAndOrder)) {
                log.info("先核销再取消预约单逻辑，不存在预约单，返回正常：{}", request);
                return Boolean.TRUE;
            }

            CureReserveInfoResponse writeOffCureReserve = new CureReserveInfoResponse();
            List<CureReserveInfoResponse> cancelCureReserveList = new ArrayList<>();

            //先排查掉当天的预约单
            Date todayStart = DateUtils.truncate(new Date(), java.util.Calendar.DAY_OF_MONTH);
            List<CureReserveInfoResponse> notCreateTodayReserves = cureReserveListAndOrder.stream()
                    .filter(cureReserve -> cureReserve.getCreatedAt() == null || cureReserve.getCreatedAt().before(todayStart))
                    .collect(Collectors.toList());
            //不存在非当日的预约单，统一走取消逻辑
            String format = DateUtil.format(new Date(), "yyyy-MM-dd");
            String key = RedisKeyGenerator.getCureWriteOffAndCancelCurrentKey(request.getUcPatientId(), request.getUcDoctorId(), format);
            log.info("先核销再取消预约单逻辑，先排查掉当天的预约单：{} key:{} writeOffAndCancelFlag:{}", notCreateTodayReserves, key, writeOffAndCancelFlag);
            if (CollectionUtils.isEmpty(notCreateTodayReserves)) {
                cancelCureReserveList.addAll(cureReserveListAndOrder);
            } else {
                //获取非当日的预约单，走核销，获取需要核销的预约单，一个医患一天只核销一次，当日创建的预约单不核销
                if (writeOffAndCancelFlag && Objects.nonNull(redisTemplate.opsForValue().get(key))) {
                    //核销过了一次，统一走取消逻辑
                    cancelCureReserveList.addAll(cureReserveListAndOrder);
                } else {
                    //没核销过
                    writeOffCureReserve = notCreateTodayReserves.get(0);
                    Long writeOffReserveId = writeOffCureReserve.getReserveId();
                    cancelCureReserveList.addAll(cureReserveListAndOrder.stream()
                            .filter(cureReserve -> !cureReserve.getReserveId().equals(writeOffReserveId))
                            .collect(Collectors.toList()));
                }

            }
            //取消逻辑
            if (CollectionUtils.isNotEmpty(cancelCureReserveList)) {
                log.info("取消复诊预约单数据入参：{}", cancelCureReserveList);
                cancelCureReserveList(cancelCureReserveList, request.getUcUserId(), request.getRole(), request.getCompleteOrInvalidWorkOrder());
            }

            //核销逻辑
            if (Objects.nonNull(writeOffCureReserve.getReserveId())) {
                CancelCureReserveRequest cureReserveRequest = new CancelCureReserveRequest();
                BeanUtils.copyProperties(request, cureReserveRequest);
                cureReserveRequest.setCancelReserveId(writeOffCureReserve.getReserveId());
                cureReserveRequest.setCompleteOrInvalidWorkOrder(request.getCompleteOrInvalidWorkOrder());
                log.info("核销复诊预约单数据入参：{}", cureReserveRequest);
                cancelReserve(cureReserveRequest);

                //增加当天剩余时间的缓存
                LocalDateTime now = LocalDateTime.now();
                LocalDateTime endOfDay = now.toLocalDate().plusDays(1).atStartOfDay();
                long secondsLeft = Duration.between(now, endOfDay).getSeconds();
                redisTemplate.opsForValue().set(key, key, secondsLeft);
            }

            return Boolean.TRUE;
        } catch (Exception e) {
            log.error("先核销再取消预约单逻辑失败：{}", request, e);
            throw new BusinessException("先核销再取消预约单逻辑失败");
        } finally {
            redisTemplate.delete(lockKey);
        }
    }

    @Override
    public List<CureReserveInfoResponse> getCureReserveByUcPatientIdAndUcDoctorId(Long ucPatientId, Long ucDoctorId) {
        return getCureReserveByUcPatientIdAndUcDoctorIdAndPatientProfileId(ucPatientId, ucDoctorId, null);
    }

    @Override
    public List<CureReserveInfoResponse> getCureReserveByUcPatientIdAndUcDoctorIdAndPatientProfileId(Long ucPatientId, Long ucDoctorId, Long patientProfileId) {
        List<Integer> stateList = Arrays.asList(ReserveStateEnum.TO_BE_CONTACTED.getValue(), ReserveStateEnum.MODIFY.getValue(), ReserveStateEnum.TO_CONSULT.getValue());
        LambdaQueryWrapper<CureReserveOrder> queryWrapper = new LambdaQueryWrapper<CureReserveOrder>()
                .eq(CureReserveOrder::getUcDoctorId, ucDoctorId)
                .eq(CureReserveOrder::getUcPatientId, ucPatientId)
                .eq(CureReserveOrder::getReserveType, CureServiceEnum.REVISIT_REGISTRATION.getBusinessCode())
                .in(CureReserveOrder::getReserveState, stateList)
                .eq(CureReserveOrder::getIsDeleted, YesNoEnum.NO.getValue())
                .orderByDesc(CureReserveOrder::getId);
        if (patientProfileId == null || patientProfileId <= 0L) {
            List<PatientProfileCommonVO> com = patientProfileUtil.listPatientProfileCommonBatch(ucPatientId, null);
            PatientProfileCommonVO collect = com.stream().filter(t -> t.getRelation() == 0).findFirst().orElse(null);
            if (Objects.isNull(collect)) {
                log.error("患者没有为本人的就诊人信息。");
                return new ArrayList<>();
            }
            patientProfileId = collect.getPatientProfileId();
        }
        queryWrapper.eq(CureReserveOrder::getPatientProfileId, patientProfileId);
        List<CureReserveOrder> list = this.list(queryWrapper);
        List<CureReserveInfoResponse> returnList = new ArrayList<>();
        if (CollUtil.isNotEmpty(list)) {
            list.forEach(cureReserveOrder -> {
                CureReserveInfoResponse response = getCureReserveInfoResponseByCureReserveOrder(cureReserveOrder);
                returnList.add(response);
            });
        }
        return returnList;
    }
    @Override
    public List<CureReserveDaysAndStatesVO> getReserveOrderDaysAndStates(CureReserveOrderNewRequest cureReserveOrderNewRequest) {
        // 初始化分页查询对象
        IPage<CureReserveOrder> page = new Page<>(CureReserveOrderNewRequest.DEFAULT_PAGE, CureReserveOrderNewRequest.DEFAULT_PAGE_SIZE);

        // 构建查询条件并根据reserveDate倒序排序
        QueryWrapper<CureReserveOrder> entityWrapper = buildEntityNewWrapper(cureReserveOrderNewRequest);
        if (entityWrapper == null) {
            return Collections.emptyList();
        }
        entityWrapper.orderByDesc("reserve_date"); // 使用数据库中的字段名 reserve_date 进行倒序排序

        // 查询分页数据
        IPage<CureReserveOrder> orderPage = this.baseMapper.selectPage(page, entityWrapper);

        // 初始化返回结果列表
        List<CureReserveDaysAndStatesVO> resultList = new ArrayList<>();
        // 使用Set来保证复诊日期的唯一性
        Set<String> uniqueReserveDates = new HashSet<>();
        // 获取当前时间
        Date currentDate = new Date();

        // 遍历查询结果，将其转换为VO对象
        for (CureReserveOrder order : orderPage.getRecords()) {
            // 假设reserveDate是String格式，转换为Date进行比较
            String reserveDate = DateUtil.format(order.getReserveDate(), DatePattern.NORM_DATE_PATTERN);

            // 检查复诊日期的唯一性
            if (uniqueReserveDates.contains(reserveDate)) {
                continue; // 跳过重复的复诊日期
            }
            uniqueReserveDates.add(reserveDate);

            // 创建VO对象并设置属性
            CureReserveDaysAndStatesVO vo = new CureReserveDaysAndStatesVO();
            vo.setReserveDate(reserveDate);
            vo.setReserveState(order.getReserveState());

            // 初始化预约状态颜色
            int reserveStateColor = 0; // 默认灰色

            // 根据复诊日期与当前时间进行比较
            try {
                Date parsedReserveDate = new SimpleDateFormat("yyyy-MM-dd").parse(reserveDate); // 假设日期格式为"yyyy-MM-dd"
                if (parsedReserveDate.before(currentDate)) {
                    reserveStateColor = 0; // 如果复诊日期小于当前时间，设置为灰色
                }
            } catch (ParseException e) {
                e.printStackTrace();
                continue; // 处理日期解析错误，跳过此记录
            }

            // 根据预约状态判断颜色
            Integer reserveState = order.getReserveState();
            if (reserveState != null && (reserveState == 0 || reserveState == 3 || reserveState == 5 || reserveState == 6)) {
                reserveStateColor = 1; // 设置为绿色
            }

            vo.setReserveStateColor(reserveStateColor);

            // 将VO对象添加到结果列表中
            resultList.add(vo);
        }

        // 返回结果列表
        return resultList;
    }


    @Override
    public List<CureReserveWorkOrderDTO> getOfflineToConsultCureReservesByDate(LocalDate localDate) {
        Date startDate = CureDateUtils.getLocalDateDayStartConvertToDate(localDate);
        Date endDate = CureDateUtils.getLocalDateDayEndConvertToDate(localDate);
        List<CureReserveOrder> cureReserveOrderList = this.baseMapper.selectList(Wrappers.<CureReserveOrder>lambdaQuery()
                .eq(CureReserveOrder::getReserveState, ReserveStateEnum.TO_CONSULT.getValue())
                .between(CureReserveOrder::getReserveDate, startDate, endDate)
                .eq(CureReserveOrder::getReserveType, CureServiceEnum.REVISIT_REGISTRATION.getBusinessCode())
                .eq(CureReserveOrder::getRevisitType, CureReserveConstant.REVISIT_TYPE_OFFLINE)
                .eq(CureReserveOrder::getIsDeleted, YesNoEnum.NO.getValue()));
        List<CureReserveWorkOrderDTO> list = new ArrayList<>();
        if (CollUtil.isNotEmpty(cureReserveOrderList)) {
            cureReserveOrderList.forEach(cureReserveOrder -> {
                CureReserveWorkOrderDTO dto = new CureReserveWorkOrderDTO();
                BeanUtils.copyProperties(cureReserveOrder, dto);
                dto.setCureReserveId(cureReserveOrder.getId());
                list.add(dto);
            });
        }
        return list;
    }

    @Override
    public Boolean haveFutureToConsultCureReserve(Long ucPatientId, Long ucDoctorId) {
        List<CureReserveOrder> list = this.baseMapper.getFutureToConsultCureReserve(ucPatientId, ucDoctorId);
        return CollUtil.isNotEmpty(list);
    }

    @Override
    public Boolean getSourceReserveByUcDoctorIdAndPatientId(Long ucPatientId, Long ucDoctorId) {
        List<CureReserveOrder> list = this.baseMapper.getSourceReserveByUcDoctorIdAndPatientId(ucPatientId, ucDoctorId);
        return CollUtil.isNotEmpty(list);
    }

    @Override
    public ReserveQueryPopWindowVO queryPopWindow(Long ucPatientId, Long patientId, Long ucDoctorId, Long doctorId, Integer operationType) {
        ReserveQueryPopWindowVO reserveQueryPopWindowVO = new ReserveQueryPopWindowVO();

        List<CureReserveOrder> cureReserveOrders = getCureReserveOrders(ucPatientId, ucDoctorId);

        if (CollUtil.isEmpty(cureReserveOrders)) {
            log.info("未检索到预约信息  return ,ucPatientId:{},ucDoctorId:{}", ucPatientId, ucDoctorId);
            return reserveQueryPopWindowVO;
        }

        Map<String, List<CureReserveOrder>> cureReserveMap = cureReserveOrders.stream().collect(Collectors.groupingBy(obj -> DateUtil.format(obj.getReserveDate(), "yyyy-MM-dd")));

        cureReserveMap.values().forEach(o -> checkPopWindow(o, ucPatientId, ucDoctorId, operationType, reserveQueryPopWindowVO));

        return reserveQueryPopWindowVO;
    }

    private void checkPopWindow(List<CureReserveOrder> cureReserveOrders, Long ucPatientId, Long ucDoctorId, Integer operationType, ReserveQueryPopWindowVO reserveQueryPopWindowVO) {
        List<AdSubTaskRecordResponse> adSubTaskRecordList = doctorAssistantFeignPlus.getTaskIdByBusinessId(cureReserveOrders.get(0).getId().toString(), ucPatientId == null);
        if (CollUtil.isEmpty(adSubTaskRecordList)) {
            log.info("未检索到待办信息  return ,ucPatientId:{},ucDoctorId:{}", ucPatientId, ucDoctorId);
            return;
        }

        AdSubTaskRecordResponse adSubTaskRecordResponse = adSubTaskRecordList.get(0);

        if (operationType == ReserveQueryPopConstant.RESERVE_QUERY_POP_OPERATION_TYPE_GROUP_CHAT) {
            handleGroupChatOperation(reserveQueryPopWindowVO, ucPatientId, ucDoctorId, adSubTaskRecordResponse, cureReserveOrders);
        } else if (operationType == ReserveQueryPopConstant.RESERVE_QUERY_POP_OPERATION_TYPE_TCCC) {
            handleTcccOperation(reserveQueryPopWindowVO, ucPatientId, ucDoctorId, adSubTaskRecordResponse, cureReserveOrders);
        }

    }

    private List<CureReserveOrder> getCureReserveOrders(Long ucPatientId, Long ucDoctorId) {
        return baseMapper.selectList(Wrappers.<CureReserveOrder>lambdaQuery()
                .eq(CureReserveOrder::getUcDoctorId, ucDoctorId)
                .eq(ucPatientId != null, CureReserveOrder::getUcPatientId, ucPatientId)
                .eq(CureReserveOrder::getReserveState, ReserveStateEnum.TO_CONSULT.getValue())
                .between(CureReserveOrder::getReserveDate, DateUtil.beginOfDay(new Date()), DateUtil.endOfDay(DateUtil.offset(new Date(), DateField.DAY_OF_MONTH, 1))));
    }

    private void handleGroupChatOperation(ReserveQueryPopWindowVO reserveQueryPopWindowVO, Long ucPatientId, Long ucDoctorId, AdSubTaskRecordResponse adSubTaskRecordResponse, List<CureReserveOrder> cureReserveOrders) {
        Integer chatType = ucPatientId != null ? ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue() : ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue();

        CommonResponse<PatientGroupChatIdDTO> response = imServiceApi.getPatientGroupChatIdByGroupType(ucPatientId, ucDoctorId, chatType);
        String groupId = response.isSuccess() && response.getData() != null ? (ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue().equals(chatType) ? response.getData().getDoctorGroupId() : response.getData().getPrivateGroupId()) : null;

        Boolean historyBetween = getChatHistoryBetween(adSubTaskRecordResponse.getCreatedAt(), LocalDateTime.now(), UserUtil.getUserId(), Stream.of(groupId).filter(Objects::nonNull).collect(Collectors.toList()), UserUtil.getRole(), chatType, ucPatientId, ucDoctorId);
        if (historyBetween) {
            buildReserveQueryPopWindowVO(reserveQueryPopWindowVO, cureReserveOrders, adSubTaskRecordResponse);
        }
    }

    private void handleTcccOperation(ReserveQueryPopWindowVO reserveQueryPopWindowVO, Long ucPatientId, Long ucDoctorId, AdSubTaskRecordResponse adSubTaskRecordResponse, List<CureReserveOrder> cureReserveOrders) {
        TcccTimeRequest request = TcccTimeRequest.builder()
                .ucUserFirst(UserUtil.getUserId())
                .ucUserSecond(ucPatientId != null ? ucPatientId : ucDoctorId)
                .timeFrom(adSubTaskRecordResponse.getCreatedAt())
                .timeTo(LocalDateTime.now())
                .callerType(UserUtil.getRole())
                .calleeType(ucPatientId != null ? AccountTypeEnum.PATIENT.getValue() : AccountTypeEnum.DOCTOR.getValue())
                .chatTime(tccChatSeconds)
                .build();
        List<CdrVO> cdrList = tcccRecordApi.findListByUcCallerIdAndUcCalleeIdOneWay(request);
        if (CollUtil.isNotEmpty(cdrList)) {
            buildReserveQueryPopWindowVO(reserveQueryPopWindowVO, cureReserveOrders, adSubTaskRecordResponse);
        }
    }

    public Boolean getChatHistoryBetween(LocalDateTime timeFrom, LocalDateTime timeTo, Long ucUserId, List<String> groupList, Integer userType, Integer chatType, Long ucPatientId, Long ucDoctorId) {
        if (CollectionUtil.isEmpty(groupList)) return Boolean.FALSE;

        ImChatRecordRequest imChatRecordRequest = new ImChatRecordRequest();
        imChatRecordRequest.setGroupIds(groupList);
        imChatRecordRequest.setStartTime(timeFrom.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());
        imChatRecordRequest.setEndTime(timeTo.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli());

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

    private void buildReserveQueryPopWindowVO(ReserveQueryPopWindowVO reserveQueryPopWindowVO, List<CureReserveOrder> cureReserveOrders, AdSubTaskRecordResponse adSubTaskRecordResponse) {
        ReserveQueryPopWindowInfoVO reserveQueryPopWindowInfoVO = new ReserveQueryPopWindowInfoVO();

        if (cureReserveOrders.size() > 1) {
            reserveQueryPopWindowInfoVO.setBusinessId(cureReserveOrders.stream()
                    .map(order -> String.valueOf(order.getId()))
                    .collect(Collectors.joining(StrUtil.COMMA)));
            reserveQueryPopWindowInfoVO.setPatientName(cureReserveOrders.get(0).getPatientName());
            reserveQueryPopWindowInfoVO.setDoctorName(cureReserveOrders.get(0).getDoctorName());
            reserveQueryPopWindowInfoVO.setReserveDate(cureReserveOrders.get(0).getReserveDate());
        } else {
            CureReserveOrder cureReserveOrder = cureReserveOrders.get(0);
            reserveQueryPopWindowInfoVO.setReserveDate(cureReserveOrder.getReserveDate());
            reserveQueryPopWindowInfoVO.setRevisitType(cureReserveOrder.getRevisitType());
            reserveQueryPopWindowInfoVO.setReserveDateDetail(cureReserveOrder.getReserveDateDetail());
            reserveQueryPopWindowInfoVO.setPatientName(cureReserveOrder.getPatientName());
            reserveQueryPopWindowInfoVO.setDoctorName(cureReserveOrder.getDoctorName());
            reserveQueryPopWindowInfoVO.setBusinessId(cureReserveOrder.getId().toString());
        }

        reserveQueryPopWindowInfoVO.setTaskId(adSubTaskRecordResponse.getId());
        reserveQueryPopWindowInfoVO.setWorkOrderId(adSubTaskRecordResponse.getWorkOrderId());
        reserveQueryPopWindowInfoVO.setLimitTime(DateUtil.offset(Date.from(adSubTaskRecordResponse.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant()), DateField.DAY_OF_MONTH, limitTimeOffset));
        List<ReserveQueryPopWindowInfoVO> reserveQueryPopWindowInfoVOS = Optional.ofNullable(reserveQueryPopWindowVO.getReserveQueryPopWindowInfoVOs()).orElse(new ArrayList<>());
        reserveQueryPopWindowInfoVOS.add(reserveQueryPopWindowInfoVO);
        reserveQueryPopWindowVO.setReserveQueryPopWindowInfoVOs(reserveQueryPopWindowInfoVOS);
        reserveQueryPopWindowVO.setIsPop(true);
    }

    @Override
    public List<CureReserveDTO> listByReserveIdListOrSnList(CureReserveOrderCommonRequest cureReserveOrderCommonRequest) {
        log.info("查询复诊预约单的入参为:{}", JSONUtil.toJsonStr(cureReserveOrderCommonRequest));
        return lambdaQuery()
                .in(CollectionUtil.isNotEmpty(cureReserveOrderCommonRequest.getReserveIdList()), CureReserveOrder::getId, cureReserveOrderCommonRequest.getReserveIdList())
                .in(CollectionUtil.isNotEmpty(cureReserveOrderCommonRequest.getReserveSnList()), CureReserveOrder::getReserveSn, cureReserveOrderCommonRequest.getReserveSnList())
                .list()
                .stream().map(cureReserveOrder -> {
                    CureReserveDTO cureReserveDTO = new CureReserveDTO();
                    cureReserveDTO.setCureReserveId(cureReserveOrder.getId());
                    cureReserveDTO.setReserveSn(cureReserveOrder.getReserveSn());
                    cureReserveDTO.setReserveDate(DateUtil.toLocalDateTime(cureReserveOrder.getReserveDate()));
                    cureReserveDTO.setCreatedAt(DateUtil.toLocalDateTime(cureReserveOrder.getCreatedAt()));
                    cureReserveDTO.setReserveState(cureReserveOrder.getReserveState());
                    cureReserveDTO.setBusinessSourceId(cureReserveOrder.getBusinessId().toString());
                    cureReserveDTO.setDoctorId(cureReserveOrder.getDoctorId());
                    cureReserveDTO.setUcDoctorId(cureReserveOrder.getUcDoctorId());
                    cureReserveDTO.setPatientId(cureReserveOrder.getPatientId());
                    cureReserveDTO.setUcPatientId(cureReserveOrder.getUcPatientId());
                    return cureReserveDTO;
                }).collect(Collectors.toList());
    }

    private Boolean checkIfHaveCureForExistQuery(Long ucPatientId, Long ucDoctorId, String reserveDate) {
        //查询复诊预约时，是否存在过渡态的，同方式、同时间、同时段的预约单
        try {
            //reserveDate转为yyyy-mm-dd
            List<Integer> reserveStates = new ArrayList<>();
            reserveStates.add(ReserveStateEnum.TO_BE_CONTACTED.getValue());
            reserveStates.add(ReserveStateEnum.TO_CONSULT.getValue());
            reserveStates.add(ReserveStateEnum.MODIFY.getValue());
            reserveStates.add(ReserveStateEnum.INVALID.getValue());
            log.info("查询复诊预约时，是否存在过渡态的，同方式、同时间、同时段的预约单ucPatientId：{} ucDoctorId:{} reserveDate:{} reserveDate:{} reserveStates:{}",
                    ucPatientId, ucDoctorId, reserveDate, reserveDate, reserveStates);
            Integer count = this.baseMapper.selectCount(Wrappers.<CureReserveOrder>lambdaQuery()
                    .eq(CureReserveOrder::getUcPatientId, ucPatientId)
                    .eq(CureReserveOrder::getUcDoctorId, ucDoctorId)
                    .eq(CureReserveOrder::getReserveDate, reserveDate)
                    .eq(CureReserveOrder::getReserveType, CureServiceEnum.REVISIT_REGISTRATION.getBusinessCode())
                    .eq(CureReserveOrder::getRevisitType, CureReserveConstant.REVISIT_TYPE_OFFLINE)
                    .in(CureReserveOrder::getReserveState, reserveStates)

            );
            return count > 0 ? Boolean.TRUE : Boolean.FALSE;
        } catch (Exception e) {
            log.error("查询复诊预约时，是否存在过渡态的，同方式、同时间、同时段的预约单失败ucPatientId：{} ucDoctorId：{} reserveDate：{} error:{}", ucPatientId, ucDoctorId, reserveDate, e);
            return Boolean.FALSE;
        }
    }

    @Override
    public List<Long> getCureReserveInfo(List<Long> idList, Integer reserveState, String formDateTime, String toDateTime) {
        log.info("getCureReserveInfo入参，idList：{}，reserveState：{}，formDateTime：{}，toDateTime：{}", JSON.toJSONString(idList), reserveState, formDateTime, toDateTime);
        QueryWrapper<CureReserveOrder> queryWrapper = new QueryWrapper();
        queryWrapper.eq("is_deleted", YesNoEnum.NO.getValue());
        if (CollectionUtil.isNotEmpty(idList)) {
            queryWrapper.in("id", idList);
        }
        if (Objects.nonNull(reserveState)) {
            queryWrapper.eq("reserve_state", reserveState);
        }
        if (StringUtils.isNotBlank(formDateTime) && StringUtils.isNotBlank(toDateTime)) {
            queryWrapper.gt("reserve_date", formDateTime);
            queryWrapper.lt("reserve_date", toDateTime);
        }
        log.info("getCureReserveInfo入参，queryWrapper：{}", JSON.toJSONString(queryWrapper));
        List<CureReserveOrder> list = this.list(queryWrapper);
        log.info("getCureReserveInfo返参，list：{}", JSON.toJSONString(list));
        if (CollectionUtil.isNotEmpty(list)) {
            return list.stream().map(CureReserveOrder::getId).collect(Collectors.toList());
        }
        return new ArrayList<>();
    }

    @Override
    public List<CureReserveTagVO> queryCureReserveTag(CureReserveOrderTagRequest cureReserveOrderTagRequest) {
        log.info("获取预约单标签-入参cureReserveOrderTagRequest：{}", JSON.toJSONString(cureReserveOrderTagRequest));
        checkCureTagParam(cureReserveOrderTagRequest);
        //查询当月预约单信息
        List<CureReserveOrder> list = getCureReserveOrderList(cureReserveOrderTagRequest);
        if (CollectionUtil.isEmpty(list)) {
            return new ArrayList<>();
        }
        //传了patientId没传ucPatientId--设置ucPatientId
        settingUcPatientId(cureReserveOrderTagRequest);
        Map<String, List<CureReserveOrder>> dateCureMap = list.stream()
                .collect(Collectors.groupingBy(i -> DateUtil.format(i.getReserveDate(), DatePattern.NORM_DATE_PATTERN)));
        log.info("获取预约单标签-预约单id信息：{}", JSON.toJSONString(list.stream().map(CureReserveOrder::getId).collect(Collectors.toList())));
        return buildResult(cureReserveOrderTagRequest, dateCureMap);
    }

    @Override
    public CureReserveDayVO queryCureByUcDoctorUcPatient(Long ucDoctorId, Long ucPatientId) {
        List<CureReserveInfoResponse> cureReserveListAndOrder = cureReserveOrderService.getCureReserveListAndOrder(ucPatientId, ucDoctorId, new Date());
        if (CollectionUtil.isEmpty(cureReserveListAndOrder)) {
            return null;
        }
        List<CureReserveInfoResponse> cureReserveInfoResponses = cureReserveListAndOrder.stream().filter(cureReserve -> ReserveStateEnum.TO_BE_CONTACTED.getValue() != cureReserve.getReserveState()).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(cureReserveInfoResponses)) {
            return null;
        }
        CureReserveDayVO cureReserveDayVO = new CureReserveDayVO();
        CureReserveInfoResponse cureReserveInfoResponse = cureReserveInfoResponses.get(0);
        BeanUtils.copyProperties(cureReserveInfoResponse, cureReserveDayVO);
        cureReserveDayVO.setId(cureReserveInfoResponse.getReserveId());
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE");
        cureReserveDayVO.setWeek(sdf.format(cureReserveDayVO.getReserveDate()));
        log.info("根据医生和患者id获取中间态的复诊日期cureReserveInfoResponse:{},cureReserveDayVO:{}", JSON.toJSONString(cureReserveInfoResponse), JSON.toJSONString(cureReserveDayVO));
        return cureReserveDayVO;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateCureDate(CureReserveLogDTO cureReserveLogDTO) {
        log.info("已就诊修改复诊日-入参cureReserveLogDTO：{}", JSON.toJSONString(cureReserveLogDTO));
        if (ReserveFlagEnum.NO.getValue().equals(cureReserveLogDTO.getReserveDataFlag()) && Objects.nonNull(cureReserveLogDTO.getNewResereDate())) {
            AssertUtils.notTrue(cureReserveLogDTO.getNewResereDate().before(DateStrUtil.maxCurrentDay()), "新的预约日期从第二天开始");
        }
        CureReserveOrder cureReserveOrder = this.getBaseMapper().selectById(cureReserveLogDTO.getReserveId());
        AssertUtils.notNull(cureReserveOrder, "预约单不存在");
        //线下挂号与预约单日期不一致
        if (ReserveFlagEnum.NO.getValue().equals(cureReserveLogDTO.getReserveDataFlag())) {
            //不一致为已挂号无医院挂号日期
            cureReserveOrder.setReserveDataFlag(ReserveDateFlagEnum.NO.getValue());
            cureReserveOrder.setNewReserveDate(null);
            cureReserveOrder.setNewRevisitDateType(WorkOrderConstant.ALL_STATUS);
            if (Objects.nonNull(cureReserveLogDTO.getNewResereDate())) {
                //不一致+有日期为已挂号已确认医院挂号日期
                cureReserveOrder.setReserveDataFlag(ReserveDateFlagEnum.YES.getValue());
                cureReserveOrder.setNewRevisitDateType(cureReserveLogDTO.getNewRevisitDateType());
                cureReserveOrder.setReserveDateDetail(cureReserveLogDTO.getNewRevisitDateType());
                cureReserveOrder.setNewReserveDate(cureReserveLogDTO.getNewResereDate());
                cureReserveOrder.setReserveDate(cureReserveLogDTO.getNewResereDate());
                //调用公共修改预约日期接口(不修改日期)
                updateCureReserveDate(cureReserveLogDTO, cureReserveOrder);
            }
        }
        //线下挂号与预约单日期一致
        if (ReserveFlagEnum.YES.getValue().equals(cureReserveLogDTO.getReserveDataFlag())) {
            cureReserveOrder.setReserveDataFlag(ReserveDateFlagEnum.YES.getValue());
            cureReserveOrder.setNewReserveDate(cureReserveOrder.getReserveDate());
            cureReserveOrder.setNewRevisitDateType(cureReserveOrder.getReserveDateDetail());
            cureReserveOrder.setReserveDateDetail(cureReserveOrder.getReserveDateDetail());
        }
        //预约单留痕
        dealCureReserveOrderOrLog(cureReserveLogDTO, cureReserveOrder);
    }

    @Override
    public List<CureReserveDTO> getCureReserveByReserveDateConfirmTime(String startTime, String endTime) {
        return this.baseMapper.getCureReserveByReserveDateConfirmTime(startTime, endTime);
    }

    @Override
    public List<CureReserveOrderStatisticsVO> queryAppointRegisterstatistics(HospitalAppointmentStatisticsRequest request) {
        StatisticsTypeEnum typeEnum = StatisticsTypeEnum.getByValue(request.getType());
        HospitalStatisticsDTO query = initQuery(request);
        switch (typeEnum) {
            case HOSPITAL:
                //查cms后端医院统计
                return getHospitalStatisticsVOS(request, query);
            case DEPARTMENT:
                //查询合作科室统计
                AssertUtils.notTrue(Objects.isNull(request.getHospitalId()), "医院入参不能为空");
                return getDepartmentStatisticsVOS(request, query);
            case DOCTOR:
                //查询合作科室下的医生统计
                AssertUtils.notTrue(Objects.isNull(request.getHospitalId()) || Objects.isNull(request.getDepartmentId()), "医院科室入参不能为空");
                return getDoctorStatisticsVOS(request, query);
        }
        return Collections.emptyList();
    }

    @Override
    public CureReserveOrder getCureReserveOrderById(Long reserveId) {
        if (Objects.isNull(reserveId)) {
            return null;
        }
        return this.getById(reserveId);
    }

    @Override
    public CureReserveOrder getAppointReserveOrderByQuery() {
        return cureReserveOrderService.getOne(Wrappers.<CureReserveOrder>lambdaQuery()
                .eq(CureReserveOrder::getIsDeleted, YesNoEnum.NO.getValue())
                .eq(CureReserveOrder::getReserveState, ReserveStateEnum.APPOINTMENT_SUCCESSFUL.getValue())
                .eq(CureReserveOrder::getReserveType, CureServiceEnum.APPOINT_REGISTER_REGISTRATION.getBusinessCode())
                .gt(CureReserveOrder::getReserveDate, DateStrUtil.getCurrentDay(ReserveCommonConstant.NEGATIVE_ONE_INTEGER))
                .lt(CureReserveOrder::getReserveDate, DateStrUtil.getCurrentDay(null))
                .orderByAsc(CureReserveOrder::getUpdateAt)
                .last("limit 1"));
    }

    @Override
    public List<CureReserveHealthPreDTO> selectCureReserveList(CureHealthPreQueryDTO cureHealthPreQueryDTO) {
        if (Objects.isNull(cureHealthPreQueryDTO)) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<CureReserveOrder> queryWrapper = Wrappers.<CureReserveOrder>lambdaQuery()
                .eq(CureReserveOrder::getIsDeleted, DelFlagEnum.NO.getValue())
                .eq(CureReserveOrder::getReserveType, CureServiceEnum.REVISIT_REGISTRATION.getBusinessCode())
                .in(CollectionUtil.isNotEmpty(cureHealthPreQueryDTO.getUcDoctorId()), CureReserveOrder::getUcDoctorId, cureHealthPreQueryDTO.getUcDoctorId())
                .in(CollectionUtil.isNotEmpty(cureHealthPreQueryDTO.getUcPatientId()), CureReserveOrder::getUcPatientId, cureHealthPreQueryDTO.getUcPatientId())
                .between(Objects.nonNull(cureHealthPreQueryDTO.getStartDate()) && Objects.nonNull(cureHealthPreQueryDTO.getEndDate()),
                        CureReserveOrder::getCreatedAt, cureHealthPreQueryDTO.getStartDate(), cureHealthPreQueryDTO.getEndDate())
                .in(CollectionUtil.isNotEmpty(cureHealthPreQueryDTO.getReserveStateList()), CureReserveOrder::getReserveState, cureHealthPreQueryDTO.getReserveStateList());
        List<CureReserveOrder> list = this.list(queryWrapper);
        return BeanUtil.copyToList(list, CureReserveHealthPreDTO.class);
    }

    private List<CureReserveOrderStatisticsVO> getDoctorStatisticsVOS(HospitalAppointmentStatisticsRequest request, HospitalStatisticsDTO query) {
        query.setHospitalList(Collections.singletonList(request.getHospitalId()));
        query.setDepartmentList(Collections.singletonList(request.getDepartmentId()));
        // 查询医生
        List<CooperationDoctorlVO> list = Optional.ofNullable(doctorFeignPlus.queryCooperationDoctorList(request.getHospitalId(), request.getDepartmentId())).orElse(new ArrayList<>());
        //查询医生统计
        List<CureReserveOrderStatisticsVO> cureReserveOrderStatisticsVOS = cureReserveOrderMapper.queryHospitalStatistics(query);
        List<Long> doctorList = Optional.ofNullable(list.stream().map(CooperationDoctorlVO::getDoctorId).collect(Collectors.toList())).orElse(new ArrayList<>());
        // 处理医生部门信息变更的数据
        cureReserveOrderStatisticsVOS.stream().filter(i -> !doctorList.contains(i.getId())).forEach(i -> {
            CooperationDoctorlVO cooperationDoctorlVO = new CooperationDoctorlVO();
            cooperationDoctorlVO.setDoctorId(i.getId());
            cooperationDoctorlVO.setDoctorName(i.getName());
            list.add(cooperationDoctorlVO);
        });
        return getResult(list, cureReserveOrderStatisticsVOS, CooperationDoctorlVO::getDoctorId, CooperationDoctorlVO::getDoctorName);
    }

    private List<CureReserveOrderStatisticsVO> getDepartmentStatisticsVOS(HospitalAppointmentStatisticsRequest request, HospitalStatisticsDTO query) {
        query.setHospitalList(Collections.singletonList(request.getHospitalId()));
        //查询合作医院的科室信息
        List<CooperationHospitalVO> list = doctorFeignPlus.queryCooperationDepartmentList(request.getHospitalId());
        if (CollectionUtil.isEmpty(list)) {
            return Collections.emptyList();
        }
        query.setDepartmentList(list.stream().map(CooperationHospitalVO::getDepartmentId).collect(Collectors.toList()));
        //查询科室统计
        List<CureReserveOrderStatisticsVO> cureReserveOrderStatisticsVOS = cureReserveOrderMapper.queryHospitalStatistics(query);
        //处理数据
        return getResult(list, cureReserveOrderStatisticsVOS, CooperationHospitalVO::getDepartmentId, CooperationHospitalVO::getDepartmentName);
    }

    private List<CureReserveOrderStatisticsVO> getHospitalStatisticsVOS(HospitalAppointmentStatisticsRequest request, HospitalStatisticsDTO query) {
        //查询医院
        List<HospitalDetailVO> list = iCureReserveDetailOrderService.queryHospitalInfo(request.getHospitalId(), ReserveCommonConstant.ONE_INEGER);
        if (CollectionUtil.isEmpty(list)) {
            return Collections.emptyList();
        }
        query.setHospitalList(list.stream().map(HospitalDetailVO::getId).collect(Collectors.toList()));
        //查询医院统计
        List<CureReserveOrderStatisticsVO> cureReserveOrderStatisticsVOS = cureReserveOrderMapper.queryHospitalStatistics(query);
        //处理数据
        return getResult(list, cureReserveOrderStatisticsVOS, HospitalDetailVO::getId, HospitalDetailVO::getHospitalName);
    }

    private HospitalStatisticsDTO initQuery(HospitalAppointmentStatisticsRequest request) {
        HospitalStatisticsDTO query = new HospitalStatisticsDTO();
        query.setType(request.getType());
        query.setBeginTime(request.getBeginTime());
        if (Objects.nonNull(request.getEndTime())) {
            query.setEndTime(DateUtil.endOfDay(request.getEndTime()));
        }
        return query;
    }

    private <T> List<CureReserveOrderStatisticsVO> getResult(List<T> list, List<CureReserveOrderStatisticsVO> doctorStatisticsVOS, Function<T, Long> idMapper, Function<T, String> nameMapper) {
        Map<Long, CureReserveOrderStatisticsVO> longCureReserveOrderStatisticsVOMap = Optional.of(doctorStatisticsVOS.stream().collect(Collectors.toMap(CureReserveOrderStatisticsVO::getId, Function.identity(), (a, b) -> a))).orElse(new HashMap<>());
        return list.stream().map(i -> {
            CureReserveOrderStatisticsVO cureReserveOrderStatisticsVO = new CureReserveOrderStatisticsVO();
            cureReserveOrderStatisticsVO.setId(idMapper.apply(i));
            cureReserveOrderStatisticsVO.setName(nameMapper.apply(i));
            CureReserveOrderStatisticsVO cureReserveOrderStatistics = longCureReserveOrderStatisticsVOMap.get(idMapper.apply(i));
            if (Objects.nonNull(cureReserveOrderStatistics)) {
                BeanUtils.copyProperties(cureReserveOrderStatistics, cureReserveOrderStatisticsVO, "id", "name");
            }
            return cureReserveOrderStatisticsVO;
        }).collect(Collectors.toList());
    }

    private void updateCureReserveDate(CureReserveLogDTO cureReserveLogDTO, CureReserveOrder cureReserveOrder) {
        ReservedConfirmRequest cureReserveConfirmRequest = new ReservedConfirmRequest();
        cureReserveConfirmRequest.setReserveId(cureReserveOrder.getId());
        cureReserveConfirmRequest.setReserveDate(cureReserveLogDTO.getNewResereDate());
        cureReserveConfirmRequest.setRevisitType(cureReserveOrder.getRevisitType());
        cureReserveConfirmRequest.setIsCancel(Boolean.FALSE);
        cureReserveConfirmRequest.setReserveDateDetail(cureReserveLogDTO.getNewRevisitDateType());
        cureReserveConfirmRequest.setConfirmed(Boolean.FALSE);
        cureReserveConfirmRequest.setSource(WorkOrderConstant.SOURCE_PERSON);
        cureReserveConfirmRequest.setModifyReserveDateFlag(cureReserveLogDTO.getModifyReserveDateFlag());
        cureReserveConfirmRequest.setReserveEntry(cureReserveLogDTO.getReserveEntry());
        cureReserveConfirmRequest.setSyncCureDay(YesNoEnum.YES.getValue());
        reversedConfirm(cureReserveConfirmRequest, Boolean.TRUE);
    }

    private void dealCureLog(CureReserveLogDTO cureReserveLogDTO, CureReserveOrder cureReserveOrder) {
        CureReserveLog cureReserveLog = CureReserveLog.builder().reserveId(cureReserveLogDTO.getReserveId()).reserveDataFlag(cureReserveLogDTO.getReserveDataFlag())
                .oldReserveDate(cureReserveOrder.getReserveDate())
                .ucDoctorId(cureReserveOrder.getUcDoctorId()).ucPatientId(cureReserveOrder.getUcPatientId())
                .createdBy(UserUtil.getUserId()).createdAt(new Date()).updateAt(new Date()).updateBy(UserUtil.getUserId()).build();
        cureReserveLogMapper.insert(cureReserveLog);
    }

    private void dealCureReserveOrderOrLog(CureReserveLogDTO cureReserveLogDTO, CureReserveOrder cureReserveOrder) {
        LambdaUpdateWrapper<CureReserveOrder> lambdaQueryWrapper = new LambdaUpdateWrapper<>();
        lambdaQueryWrapper.eq(CureReserveOrder::getId, cureReserveOrder.getId());
        lambdaQueryWrapper.set(CureReserveOrder::getNewReserveDate, cureReserveOrder.getNewReserveDate());
        lambdaQueryWrapper.set(CureReserveOrder::getNewRevisitDateType, cureReserveOrder.getNewRevisitDateType());
        lambdaQueryWrapper.set(CureReserveOrder::getUpdateBy, UserUtil.getUserId());
        lambdaQueryWrapper.set(CureReserveOrder::getUpdateAt, new Date());
        lambdaQueryWrapper.set(CureReserveOrder::getReserveDataFlag, cureReserveOrder.getReserveDataFlag());
        lambdaQueryWrapper.set(CureReserveOrder::getReserveDate, cureReserveOrder.getReserveDate());
        lambdaQueryWrapper.set(CureReserveOrder::getReserveDateDetail, cureReserveOrder.getReserveDateDetail());
        this.getBaseMapper().update(cureReserveOrder, lambdaQueryWrapper);
    }

    @Override
    public List<CureReserveInfoResponse> getCureReserveListByCreateAndUcPatientId(LocalDateTime createTime, List<Long> ucPatientIds) {
        //根据日期查询，不过滤状态和医患信息
        Date startDate = CureDateUtils.getLocalDateDayStartConvertToDate(createTime.toLocalDate());
        Date endDate = CureDateUtils.getLocalDateDayEndConvertToDate(createTime.toLocalDate());
        List<Integer> stateList = Arrays.asList(ReserveStateEnum.TO_BE_CONTACTED.getValue(), ReserveStateEnum.MODIFY.getValue(), ReserveStateEnum.TO_CONSULT.getValue());

        LambdaQueryWrapper<CureReserveOrder> queryWrapper = new LambdaQueryWrapper<CureReserveOrder>()
                .in(CollectionUtil.isNotEmpty(ucPatientIds), CureReserveOrder::getUcPatientId, ucPatientIds)
                .between(CureReserveOrder::getCreatedAt, startDate, endDate)
                .eq(CureReserveOrder::getReserveType, CureServiceEnum.REVISIT_REGISTRATION.getBusinessCode())
                .in(CureReserveOrder::getReserveState, stateList)
                .eq(CureReserveOrder::getIsDeleted, YesNoEnum.NO.getValue())
                .orderByDesc(CureReserveOrder::getId);
        List<CureReserveOrder> list = this.list(queryWrapper);
        List<CureReserveInfoResponse> returnList = new ArrayList<>();
        if (CollUtil.isNotEmpty(list)) {
            list.forEach(cureReserveOrder -> {
                CureReserveInfoResponse response = getCureReserveInfoResponseByCureReserveOrder(cureReserveOrder);
                returnList.add(response);
            });
        }
        return returnList;
    }

    @Override
    public List<CureReserveInfoResponse> getCureReserveListByCreateAndDoctorPatient(List<CureReserveOrderRequireRequest> request) {
        // 根据ucPatientId、ucDoctorId、createTime查询
        if (CollectionUtils.isEmpty(request)) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<CureReserveOrder> queryWrapper = new LambdaQueryWrapper<CureReserveOrder>();
        queryWrapper.and(wrapper -> {
            for (CureReserveOrderRequireRequest req : request) {
                Date startDate = CureDateUtils.getLocalDateDayStartConvertToDate(req.getCreateTime().toLocalDate());
                Date endDate = CureDateUtils.getLocalDateDayEndConvertToDate(req.getCreateTime().toLocalDate());
                wrapper.or(subWrapper -> {
                    subWrapper.eq(req.getUcPatientId() != null, CureReserveOrder::getUcPatientId, req.getUcPatientId())
                            .eq(req.getUcDoctorId() != null, CureReserveOrder::getUcDoctorId, req.getUcDoctorId())
                            .in(CureReserveOrder::getReserveState, Arrays.asList(ReserveStateEnum.TO_BE_CONTACTED.getValue(), ReserveStateEnum.MODIFY.getValue(), ReserveStateEnum.TO_CONSULT.getValue()))
                            .between(CureReserveOrder::getCreatedAt, startDate, endDate);
                });
            }
        });
        List<CureReserveOrder> list = this.list(queryWrapper);
        List<CureReserveInfoResponse> returnList = new ArrayList<>();
        if (CollUtil.isNotEmpty(list)) {
            list.forEach(cureReserveOrder -> {
                CureReserveInfoResponse response = getCureReserveInfoResponseByCureReserveOrder(cureReserveOrder);
                returnList.add(response);
            });
        }
        return returnList;
    }

    @Override
    public CureReserveInfoResponse selectCureRecently(Long ucPatientId, Long ucDoctorId) {
        List<Integer> integers = Arrays.asList(ReserveStateEnum.TO_BE_CONTACTED.getValue(), ReserveStateEnum.TO_CONSULT.getValue(), ReserveStateEnum.MODIFY.getValue());
        LambdaQueryWrapper<CureReserveOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CureReserveOrder::getUcDoctorId, ucDoctorId)
                .eq(CureReserveOrder::getUcPatientId, ucPatientId)
                .in(CureReserveOrder::getReserveState, integers)
                .orderByDesc(CureReserveOrder::getId)
                .last("limit 1");
        CureReserveOrder cureReserveOrder = this.getOne(queryWrapper);
        if (Objects.isNull(cureReserveOrder)) {
            return null;
        }
        return getCureReserveInfoResponseByCureReserveOrder(cureReserveOrder);
    }

    @Override
    public CureReserveInfoResponse queryCureUnLimitRecently(Long ucPatientId, Long ucDoctorId, List<Integer> reserveStates) {
        if (Objects.isNull(ucDoctorId) || Objects.isNull(ucPatientId)) {
            return null;
        }
        LambdaQueryWrapper<CureReserveOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CureReserveOrder::getUcDoctorId, ucDoctorId)
                .eq(CureReserveOrder::getUcPatientId, ucPatientId)
                .in(CollectionUtils.isNotEmpty(reserveStates), CureReserveOrder::getReserveState, reserveStates)
                .orderByDesc(CureReserveOrder::getId)
                .last("limit 1");
        CureReserveOrder cureReserveOrder = this.getOne(queryWrapper);
        if (Objects.isNull(cureReserveOrder)) {
            return null;
        }
        return getCureReserveInfoResponseByCureReserveOrder(cureReserveOrder);
    }

    @Override
    public CureReserveDateVO queryLimitAndDefaultDate(String reserveDate) {
        if (Objects.isNull(reserveDate)) {
            // 如果 reserveDate 为 null，使用当前日期
            reserveDate = DateUtil.format(new Date(), "yyyy-MM-dd");
        }

        DateTime reserveDateTime;
        try {
            // 将字符串解析为 DateTime
            reserveDateTime = DateUtil.parse(reserveDate, "yyyy-MM-dd");
        } catch (Exception e) {
            log.error("查询预约单限制和系统推荐日期无法解析日期 reserveDate：{}", reserveDate, e);
            // 如果解析失败，使用当前日期
            reserveDateTime = DateUtil.date();
        }

        // 设置日期，防止报错
        DateTime limitDay = DateUtil.offsetDay(reserveDateTime, limitCureReserveDay);
        DateTime defaultDay = DateUtil.offsetDay(reserveDateTime, defaultCureReserveDay);

        CureReserveDateVO cureReserveDateVO = new CureReserveDateVO();
        cureReserveDateVO.setLimitCureDate(DateUtil.beginOfDay(limitDay));
        cureReserveDateVO.setDefaultCureDate(DateUtil.beginOfDay(defaultDay));

        try {
            cureReserveDateVO.setDefaultCureDate(getSkipLastTime(DateUtil.beginOfDay(defaultDay)));
            return cureReserveDateVO;
        } catch (Exception e) {
            log.error("查询预约单限制和系统推荐日期失败reserveDate：{}", reserveDate, e);
            return cureReserveDateVO;
        }
    }


    private void settingUcPatientId(CureReserveOrderTagRequest cureReserveOrderTagRequest) {
        if (cureReserveOrderTagRequest.getPrescribe() && Objects.isNull(cureReserveOrderTagRequest.getUcPatientId()) && Objects.nonNull(cureReserveOrderTagRequest.getPatientId())) {
            PatientVO patientVO = patientFeignPlus.selectById(cureReserveOrderTagRequest.getPatientId());
            if (Objects.nonNull(patientVO)) {
                cureReserveOrderTagRequest.setUcPatientId(patientVO.getUcUserId());
            }
        }
    }

    private List<CureReserveTagVO> buildResult(CureReserveOrderTagRequest cureReserveOrderTagRequest, Map<String, List<CureReserveOrder>> dateCureMap) {
        //设置状态值
        return dealCureTag(cureReserveOrderTagRequest, dateCureMap);
    }

    private List<CureReserveTagVO> dealCureTag(CureReserveOrderTagRequest cureReserveOrderTagRequest, Map<String, List<CureReserveOrder>> dateCureMap) {
        //返参
        List<CureReserveTagVO> result = new ArrayList<>();
        for (String dateStr : dateCureMap.keySet()) {
            CureReserveTagVO cureReserveTagVO = new CureReserveTagVO();
            cureReserveTagVO.setReserveDate(dateStr);
            List<CureReserveOrder> cureReserveOrders = dateCureMap.get(dateStr);
            Set<Integer> reserveStateSet = cureReserveOrders.stream().map(CureReserveOrder::getReserveState).collect(Collectors.toSet());
            //待患者确认-待就诊-已失效(待修改)高亮
            if (reserveStateSet.contains(ReserveStateEnum.MODIFY.getValue()) || reserveStateSet.contains(ReserveStateEnum.TO_CONSULT.getValue()) || reserveStateSet.contains(ReserveStateEnum.INVALID.getValue())) {
                //日程表展示高亮
                if (!cureReserveOrderTagRequest.getPrescribe()) {
                    cureReserveTagVO.setReserveTag(ReserveTagEnum.HIGH_LIGHT.getValue());
                }
                //开方/补充诊疗-不会被核销(当天多个预约单)，高亮展示
                if (cureReserveOrderTagRequest.getPrescribe() &&
                        existCurrentCure(cureReserveOrders, reserveStateSet)) {
                    cureReserveTagVO.setReserveTag(ReserveTagEnum.HIGH_LIGHT.getValue());
                }
                //开方和补充诊疗不展示标签(中间态和终态共存时，以中间态为准)
                result.add(cureReserveTagVO);
                continue;
            }
            if (reserveStateSet.contains(ReserveStateEnum.CONTACTED.getValue()) || reserveStateSet.contains(ReserveStateEnum.CANCELLED.getValue()) || reserveStateSet.contains(ReserveStateEnum.EXPIRED.getValue())) {
                //已完成-已取消置灰
                cureReserveTagVO.setReserveTag(ReserveTagEnum.PLACING_ASHES.getValue());
            }
            result.add(cureReserveTagVO);
        }
        return result;
    }

    /**
     * 不会被核销(当天多个预约单)，高亮展示
     * @param cureReserveOrders
     * @param reserveStateSet
     * @return
     */
    private Boolean existCurrentCure(List<CureReserveOrder> cureReserveOrders, Set<Integer> reserveStateSet) {
        for (CureReserveOrder cureReserveOrder : cureReserveOrders) {
            if ((reserveStateSet.contains(ReserveStateEnum.MODIFY.getValue()) || reserveStateSet.contains(ReserveStateEnum.TO_CONSULT.getValue()) || reserveStateSet.contains(ReserveStateEnum.INVALID.getValue())) &&
                    DateUtils.isSameDay(cureReserveOrder.getCreatedAt(), new Date())) {
                return true;
            }
        }
        return false;
    }

    private List<CureReserveOrder> getCureReserveOrderList(CureReserveOrderTagRequest cureReserveOrderTagRequest) {
        LambdaQueryWrapper<CureReserveOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CureReserveOrder::getIsDeleted, YesNoEnum.NO.getValue());
        queryWrapper.eq(CureReserveOrder::getReserveType, CureServiceEnum.REVISIT_REGISTRATION.getBusinessCode());
        if (Objects.nonNull(cureReserveOrderTagRequest.getUcPatientId())) {
            queryWrapper.eq(CureReserveOrder::getUcPatientId, cureReserveOrderTagRequest.getUcPatientId());
        }
        if (Objects.nonNull(cureReserveOrderTagRequest.getPatientId())) {
            queryWrapper.eq(CureReserveOrder::getPatientId, cureReserveOrderTagRequest.getPatientId());
        }
        if (Objects.nonNull(cureReserveOrderTagRequest.getUcDoctorId())) {
            queryWrapper.eq(CureReserveOrder::getUcDoctorId, cureReserveOrderTagRequest.getUcDoctorId());
        }
        if (Objects.nonNull(cureReserveOrderTagRequest.getReserveDateMin())) {
            queryWrapper.ge(CureReserveOrder::getReserveDate, cureReserveOrderTagRequest.getReserveDateMin());
        }
        if (Objects.nonNull(cureReserveOrderTagRequest.getReserveDateMax())) {
            queryWrapper.lt(CureReserveOrder::getReserveDate, getDay(cureReserveOrderTagRequest.getReserveDateMax(), 1));
        }

        Long ucPatientId = cureReserveOrderTagRequest.getUcPatientId();
        if (Objects.isNull(ucPatientId)) {
            ucPatientId = patientMapper.selectById(cureReserveOrderTagRequest.getPatientId()).getUcUserId();
        }

        queryWrapper.eq(cureReserveOrderTagRequest.getPatientProfileId() != null, CureReserveOrder::getPatientProfileId, cureReserveOrderTagRequest.getPatientProfileId());

        queryWrapper.orderByAsc(CureReserveOrder::getReserveDate);
        return this.list(queryWrapper);
    }

    private void checkCureTagParam(CureReserveOrderTagRequest cureReserveOrderTagRequest) {
        AssertUtils.notTrue(Objects.isNull(cureReserveOrderTagRequest), "入参不能为空");
        AssertUtils.notTrue(Objects.isNull(cureReserveOrderTagRequest.getPrescribe()), "开方/补充诊疗标识不能为空");
        AssertUtils.notTrue(cureReserveOrderTagRequest.getPrescribe().equals(Boolean.TRUE) && Objects.isNull(cureReserveOrderTagRequest.getUcDoctorId()), "开方/补充诊疗医生ucId不能为空");
        AssertUtils.notTrue(Objects.isNull(cureReserveOrderTagRequest.getPatientId()) && Objects.isNull(cureReserveOrderTagRequest.getUcPatientId()), "患者Id不能为空");
    }

    @Override
    public Map<Long, CureReserveInfoResponse> baseDetailToMap(List<Long> reserveIds) {
        Map<Long, CureReserveInfoResponse> map = new HashMap<>();
        reserveIds.forEach(reserveId -> {
            CureReserveOrder reserve = this.getById(reserveId);
            CureReserveInfoResponse response = getCureReserveInfoResponseByCureReserveOrder(reserve);
            if (Objects.nonNull(response)) {
                response.setReserveDateStr(DateStrUtil.dateDealAndYear(response.getReserveDate()));
            }
            // 有值在map，不需要map个null进去
            if (Objects.nonNull(reserve)) {
                map.put(reserveId, response);
            }
        });
        return map;
    }

    /**
     * @Description 校验预约单状态，待确定/待修改/待就诊的
     * @Date 2024/12/27
     * @param reserveState
     * @return java.lang.Boolean
     **/
    private Boolean checkCureReserveState(Integer reserveState) {
        if (Objects.isNull(reserveState)) {
            return false;
        }
        List<Integer> limitReserveStateList = Arrays.asList(
                ReserveStateEnum.TO_BE_CONTACTED.getValue(),
                ReserveStateEnum.MODIFY.getValue(),
                ReserveStateEnum.TO_CONSULT.getValue(),
                ReserveStateEnum.INVALID.getValue());

        if (limitReserveStateList.contains(reserveState)) {
            return true;
        }
        return false;
    }

    @Override
    public void updateSendSmsStatus(Long reserveId, Integer sendSmsStatus) {
        if (Objects.isNull(reserveId)) {
            return;
        }
        CureReserveOrder cureReserveOrder = new CureReserveOrder();
        cureReserveOrder.setId(reserveId);
        cureReserveOrder.setSendSmsStatus(sendSmsStatus);
        this.updateById(cureReserveOrder);
    }

    @Override
    public CureSkipReserveDateVO querySkipHolidayDate(String reserveDate) {
        if (Objects.isNull(reserveDate)) {
            reserveDate = DateUtil.format(new Date(), "yyyy-MM-dd");
        }

        DateTime reserveDateTime;
        try {
            // 将 reserveDate 从 String 转换为 DateTime
            reserveDateTime = DateUtil.parse(reserveDate, "yyyy-MM-dd");
        } catch (Exception e) {
            log.error("跳过限制日期无法解析日期 reserveDate：{}", reserveDate, e);
            // 如果解析失败，使用当前日期
            reserveDateTime = DateUtil.date();
        }
        // 创建并返回 CureSkipReserveDateVO 对象
        CureSkipReserveDateVO result = new CureSkipReserveDateVO();
        // 默认无偏移量
        DateTime limitDay = DateUtil.offsetDay(reserveDateTime, 0);

        // 默认值，避免影响流程
        result.setSkipReserveDate(DateUtil.beginOfDay(limitDay));
        try {
            // 设置最终的预约日期，调用 getSkipLastTime 方法处理最终日期
            result.setSkipReserveDate(getSkipLastTime(reserveDateTime));
            return result;
        } catch (Exception e) {
            log.error("跳过限制日期失败reserveDate：{}", reserveDate, e);
            // 返回结果，即使失败
            return result;
        }
    }

    @Override
    public CureHolidayNameVO queryHolidayName(String reserveDate) {
        if (Objects.isNull(reserveDate)) {
            reserveDate = DateUtil.format(new Date(), "yyyy-MM-dd");
        }

        DateTime reserveDateTime;
        try {
            // 将 reserveDate 从 String 转换为 DateTime
            reserveDateTime = DateUtil.parse(reserveDate, "yyyy-MM-dd");
        } catch (Exception e) {
            log.error("获取节假日名称无法解析日期 reserveDate：{}", reserveDate, e);
            // 如果解析失败，使用当前日期
            reserveDateTime = DateUtil.date();
        }
        CureHolidayNameVO result = new CureHolidayNameVO();
        try {
            String holidayNameInput = ChineseHolidayUtil.isHolidayName(reserveDateTime);
            //此时返回的是Spring Festival,春节,3
            if (StringUtils.isNotBlank(holidayNameInput)) {
                String[] parts = holidayNameInput.split(",");
                if (parts.length > 1) {
                    result.setHolidayName(parts[1]);
                }
            }
            return result;
        } catch (Exception e) {
            log.error("获取节假日名称失败reserveDate：{}", reserveDate, e);
            return result;
        }
    }

    @Override
    public List<DoctorFollowUpCntResponse> getReservationWriteOffList(DoctorFollowUpCntRequest request) {
        if (Objects.isNull(request.getStartDateTime()) || Objects.isNull(request.getEndDateTime())) {
            log.warn("扫码数据统计,日期参数为空");
            return Collections.emptyList();
        }
        return this.baseMapper.getReservationWriteOffList(request).stream().map(i -> {
            if (i.getFollowUpAppointmentCnt() == null) {
                i.setFollowUpAppointmentCnt(0);
            }
            return i;
        }).collect(Collectors.toList());
    }

    private Date getSkipLastTime(Date reserveDate) {
        // 获取黑名单日期
        List<Date> blacklistDates = getBlacklistDates();
        if (CollectionUtils.isEmpty(blacklistDates)) {
            return reserveDate;
        }
        // 如果预约日期在黑名单日期内，则日期+1天
        if (blacklistDates.contains(reserveDate)) {
            // 日期+1天
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(reserveDate);
            calendar.add(Calendar.DAY_OF_MONTH, addBlacklistDatesConfig.intValue());
            reserveDate = calendar.getTime();
        }
        return reserveDate;
    }

    // 获取黑名单日期
    public List<Date> getBlacklistDates() {
        if (blacklistDatesConfig == null || blacklistDatesConfig.isEmpty()) {
            // 如果没有配置黑名单日期，返回空列表
            return Collections.emptyList();
        }

        // 将配置字符串按逗号分隔
        String[] dateStrings = blacklistDatesConfig.split(",");

        // 格式化日期
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        List<Date> blacklistDates = new ArrayList<>();

        try {
            for (String dateString : dateStrings) {
                // 解析每个日期
                blacklistDates.add(sdf.parse(dateString.trim()));
            }
        } catch (ParseException e) {
            // 解析异常处理
            e.printStackTrace();
            return Collections.emptyList();
        }

        return blacklistDates;
    }


    @Override
    public List<CureReserveInfoResponse> getAfterTodayOfflineCureReserveOrder() {
        LambdaQueryWrapper<CureReserveOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CureReserveOrder::getReserveType, 3)
                .eq(CureReserveOrder::getRevisitType, RevisitTypeEnum.OFFLINE.getCode())
                // 只查询待就诊
                .in(CureReserveOrder::getReserveState, ReserveStateEnum.TO_CONSULT.getValue())
                .eq(CureReserveOrder::getIsDeleted, DelFlagEnum.NO.getValue())
                //  预约时间大于当天时间
                .ge(CureReserveOrder::getReserveDate, DateUtil.endOfDay(new Date()).toString())
                .select(CureReserveOrder::getId,
                        CureReserveOrder::getMobile,
                        CureReserveOrder::getPatientName,
                        CureReserveOrder::getIdCard,
                        CureReserveOrder::getPatientId,
                        CureReserveOrder::getUcPatientId,
                        CureReserveOrder::getReserveDate,
                        CureReserveOrder::getDoctorId,
                        CureReserveOrder::getUcDoctorId
                );
        List<CureReserveOrder> cureReserveOrders = cureReserveOrderMapper.selectList(queryWrapper);
        return BeanUtil.copyToList(cureReserveOrders, CureReserveInfoResponse.class);
    }

    @Override
    public void repairCureReserveBacklog(Long ucUserId, String reserveDate) {
        log.info("start invoke repairCureReserveBacklog");

        Long cursorId = null;
        int batchSize = 1000;

        // 查询所有【复诊预约】患者待办
        List<String> businessIdList = Lists.newArrayList();
        QueryPatientBacklogReq req = QueryPatientBacklogReq.builder()
                .backlogBusinessType(PatientBacklogBusinessTypeEnum.CURE_RESERVE.getValue())
                .build();
        if (ObjectUtil.isNotNull(ucUserId)) {
            req.setPatientUcId(ucUserId);
        }
        List<PatientBacklogVO> patientBacklogVOList = patientFeignPlus.queryPatientBacklogList(req);
        if (CollectionUtil.isNotEmpty(patientBacklogVOList)) {
            businessIdList = patientBacklogVOList.stream().map(PatientBacklogVO::getBusinessId).distinct().collect(Collectors.toList());
        }

        // 解析时间参数
        Date parseDate = DateUtil.parse(reserveDate, "yyyy-MM-dd HH:mm:ss");

        for (int i = 0; i < Integer.MAX_VALUE; i++) {
            // 构建查询条件
            LambdaQueryWrapper<CureReserveOrder> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(CureReserveOrder::getReserveType, CureReserveConstant.RESERVE_TYPE_APPOINTMENT)
                    .eq(CureReserveOrder::getReserveState, CureReserveConstant.RESERVE_STATE_PATIENT)
                    .eq(CureReserveOrder::getIsDeleted, DelFlagEnum.NO.getValue())
                    .eq(ObjectUtil.isNotNull(ucUserId), CureReserveOrder::getUcPatientId, ucUserId)
                    .gt(CureReserveOrder::getReserveDate, parseDate)
                    .orderByAsc(CureReserveOrder::getId);
            if (ObjectUtil.isNotNull(ucUserId)) {
                queryWrapper.eq(CureReserveOrder::getUcPatientId, ucUserId);
            }

            // 添加游标条件（非第一批次）
            if (cursorId != null) {
                queryWrapper.gt(CureReserveOrder::getId, cursorId);
            }

            // 限制批次大小
            queryWrapper.last("limit " + batchSize);

            List<CureReserveOrder> reservationList = this.list(queryWrapper);

            if (CollectionUtil.isEmpty(reservationList)) {
                break;
            }

            // 更新游标为当前批次的最后一条记录的ID
            cursorId = reservationList.get(reservationList.size() - 1).getId();

            for (CureReserveOrder cureReserveOrder : reservationList) {
                if (businessIdList.contains(String.valueOf(cureReserveOrder.getId()))) {
                    continue;
                }
                patientBacklogHandler.sendCreateCureReserveBacklogMq(cureReserveOrder.getUcPatientId(), cureReserveOrder.getUcDoctorId(),
                        String.valueOf(cureReserveOrder.getId()), cureReserveOrder.getSimpleDateReserveTime());
            }
        }

        log.info("end invoke repairCureReserveBacklog");
    }

    @Override
    public void repairCureRemindBacklog(Long ucUserId) {
        log.info("start invoke repairCureRemindBacklog");

        Long cursorId = null;
        int batchSize = 1000;

        // 查询所有【复诊提醒】患者待办
        List<String> businessIdList = Lists.newArrayList();
        QueryPatientBacklogReq req = QueryPatientBacklogReq.builder()
                .backlogBusinessType(PatientBacklogBusinessTypeEnum.CURE_REMIND.getValue())
                .build();
        if (ObjectUtil.isNotNull(ucUserId)) {
            req.setPatientUcId(ucUserId);
        }
        List<PatientBacklogVO> patientBacklogVOList = patientFeignPlus.queryPatientBacklogList(req);
        if (CollectionUtil.isNotEmpty(patientBacklogVOList)) {
            businessIdList = patientBacklogVOList.stream().map(PatientBacklogVO::getBusinessId).distinct().collect(Collectors.toList());
        }

        for (int i = 0; i < Integer.MAX_VALUE; i++) {
            // 构建查询条件
            LambdaQueryWrapper<CureReserveOrder> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(CureReserveOrder::getReserveType, CureReserveConstant.RESERVE_TYPE_APPOINTMENT)
                    .eq(CureReserveOrder::getReserveState, CureReserveConstant.RESERVE_STATE_TO_CONSULT)
                    .eq(CureReserveOrder::getIsDeleted, DelFlagEnum.NO.getValue())
                    .eq(ObjectUtil.isNotNull(ucUserId), CureReserveOrder::getUcPatientId, ucUserId)
                    // 使用 apply 方法处理复杂的日期比较
                    .apply("NOW() < DATE_ADD(DATE(reserve_date), INTERVAL 1 DAY)")
                    .orderByAsc(CureReserveOrder::getId);
            if (ObjectUtil.isNotNull(ucUserId)) {
                queryWrapper.eq(CureReserveOrder::getUcPatientId, ucUserId);
            }

            // 添加游标条件（非第一批次）
            if (cursorId != null) {
                queryWrapper.gt(CureReserveOrder::getId, cursorId);
            }

            // 限制批次大小
            queryWrapper.last("limit " + batchSize);

            List<CureReserveOrder> reservationList = this.list(queryWrapper);

            if (CollectionUtil.isEmpty(reservationList)) {
                break;
            }

            // 更新游标为当前批次的最后一条记录的ID
            cursorId = reservationList.get(reservationList.size() - 1).getId();

            for (CureReserveOrder cureReserveOrder : reservationList) {
                if (businessIdList.contains(String.valueOf(cureReserveOrder.getId()))) {
                    continue;
                }
                patientBacklogHandler.sendCreateCureRemindBacklogMq(cureReserveOrder.getUcPatientId(), cureReserveOrder.getUcDoctorId(),
                        String.valueOf(cureReserveOrder.getId()), cureReserveOrder.getSimpleDateReserveTime());
            }
        }

        log.info("end invoke repairCureRemindBacklog");
    }

    @Override
    public List<CureReserveWorkOrderDTO> getToConsultCureReservesByDoctorPatientAndDate(Long ucDoctorId, Long ucPatientId, LocalDate localDate) {
        log.info("根据医患ID和日期查询待就诊预约单，医生ID：{}，患者ID：{}，日期：{}", ucDoctorId, ucPatientId, localDate);

        // 转换日期为开始和结束时间
        Date startDate = CureDateUtils.getLocalDateDayStartConvertToDate(localDate);
        Date endDate = CureDateUtils.getLocalDateDayEndConvertToDate(localDate);
        // 构建查询条件
        LambdaQueryWrapper<CureReserveOrder> queryWrapper = Wrappers.<CureReserveOrder>lambdaQuery()
                .eq(CureReserveOrder::getReserveState, ReserveStateEnum.TO_CONSULT.getValue())
                .eq(CureReserveOrder::getUcDoctorId, ucDoctorId)
                .eq(CureReserveOrder::getUcPatientId, ucPatientId)
                .eq(CureReserveOrder::getIsDeleted, YesNoEnum.NO.getValue())
                .between(CureReserveOrder::getReserveDate, startDate, endDate);
        // 执行查询
        List<CureReserveOrder> cureReserveOrderList = this.baseMapper.selectList(queryWrapper);

        // 转换为DTO
        List<CureReserveWorkOrderDTO> list = new ArrayList<>();
        if (CollUtil.isEmpty(cureReserveOrderList)) {
            return list;
        }
        cureReserveOrderList.forEach(cureReserveOrder -> {
            CureReserveWorkOrderDTO dto = new CureReserveWorkOrderDTO();
            BeanUtils.copyProperties(cureReserveOrder, dto);
            dto.setCureReserveId(cureReserveOrder.getId());
            list.add(dto);
        });
        return list;
    }

    @Override
    public CureReserveInfoResponse getToConfirmedCureReserveInfoByPatIdDocId(Long ucDoctorId) {
        Long patientId = UserUtil.getUserId();
        //构建查询条件
        LambdaQueryWrapper<CureReserveOrder> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CureReserveOrder::getUcDoctorId, ucDoctorId)
                .eq(CureReserveOrder::getUcPatientId,patientId)
                .in(CureReserveOrder::getReserveState,
                        ReserveStateEnum.MODIFY.getValue(),
                        ReserveStateEnum.TO_CONSULT.getValue(),
                        ReserveStateEnum.TO_BE_CONTACTED)
                .orderByDesc(CureReserveOrder::getCreatedAt)
                .last("LIMIT 1");
        CureReserveOrder cureReserveOrder = this.baseMapper.selectOne(queryWrapper);
        CureReserveInfoResponse cureReserveInfoResponse = new CureReserveInfoResponse();
        if (cureReserveOrder == null) {
            throw new BusinessException("暂无可修改预约单");
        }
        BeanUtils.copyProperties(cureReserveOrder, cureReserveInfoResponse);
        cureReserveInfoResponse.setReserveId(cureReserveOrder.getId());
        return cureReserveInfoResponse;

    }

    private void createAiScene(CureReserveOrder dto) {
        if (!Objects.equals(dto.getReserveState(), ReserveStateEnum.MODIFY.getValue())) {
            return;
        }
        try {

            PreWaitBuyAiAgentServiceMqMsg preWaitBuyAiAgentServiceMqMsg = new PreWaitBuyAiAgentServiceMqMsg();
            preWaitBuyAiAgentServiceMqMsg.setUcPatientId(dto.getUcPatientId());
            preWaitBuyAiAgentServiceMqMsg.setUcDoctorId(dto.getUcDoctorId());
            preWaitBuyAiAgentServiceMqMsg.setSceneCode(AiSceneCodeWorkOrderTypeEnum.FOLLOWUP_DATE_UN_CONFIRM_ISSUANCE.getName());
            preWaitBuyAiAgentServiceMqMsg.setCureReserveId(dto.getId());
            preWaitBuyAiAgentServiceMqMsg.setUnConfirmDateBuy(Boolean.TRUE);
            recommendFeignPro.saveAiAgentAndMsgSendCommonService(preWaitBuyAiAgentServiceMqMsg);

        } catch (Exception e) {
            log.error("Ai复诊日期-未确认-创建失败：{}", com.alibaba.fastjson.JSONObject.toJSONString(e));
        }
    }

    private String buildHealthLogRemark(Integer remarkSource, Integer modifyReserveDateFlag, Integer reserveType, Integer businessSourceType, String businessSourceId, Integer sourceFlagAi, Integer syncCureDay) {
        log.info("buildHealthLogRemark 入参remarkSource：{} modifyReserveDateFlag:{} reserveType:{} businessSourceType:{} businessSourceId：{} sourceFlagAi：{} syncCureDay：{}", remarkSource, modifyReserveDateFlag, reserveType, businessSourceType, businessSourceId, sourceFlagAi, syncCureDay);
        String remark = null;
        //新增
        if (Objects.equals(CureHealthLogRemarkSourceEnum.CREATE_CURE.getCode(), remarkSource)) {
            //复诊预约，remark
            if (Objects.equals(reserveType, CureServiceEnum.REVISIT_REGISTRATION.getBusinessCode())) {
                //已修改
                if (Objects.equals(modifyReserveDateFlag, YesNoEnum.YES.getValue())) {
                    remark = String.format(HealthLogConstant.REMARK_TITLE, HealthLogConstant.ARTIFICIAL_SET_REMARK);
                }
                //未修改日期
                if (Objects.equals(modifyReserveDateFlag, YesNoEnum.NO.getValue())) {
                    //线下
                    if (Objects.equals(businessSourceType, CureReserveConstant.SOURCE_TYPE_OFFLINE_RECORD) || Objects.equals(businessSourceType, CureReserveConstant.SOURCE_TYPE_OFFLINE_REGISTER)) {
                        remark = String.format(HealthLogConstant.REMARK_TITLE, HealthLogConstant.SYSTEM_DEFAULT_REMARK);
                    }
                    //线上
                    if (Objects.equals(businessSourceType, CureReserveConstant.SOURCE_TYPE_ONLINE_PRES)) {
                        remark = String.format(HealthLogConstant.REMARK_TITLE, HealthLogConstant.ACCORD_MEDICATION_REMARK);
                    }
                }
            }
        }

        //确认
        if (Objects.equals(CureHealthLogRemarkSourceEnum.CONFIRM_CURE.getCode(), remarkSource)) {
            if (Objects.equals(sourceFlagAi,YesNoEnum.YES.getValue())){
                remark = String.format(HealthLogConstant.REMARK_TITLE, HealthLogConstant.AI_ASSISTANT_REMARK);
            }else if (Objects.equals(syncCureDay, YesNoEnum.YES.getValue())){
                remark = String.format(HealthLogConstant.REMARK_TITLE, HealthLogConstant.SYNC_CURE_DATE);
            }else {
                remark = String.format(HealthLogConstant.REMARK_TITLE, HealthLogConstant.ARTIFICIAL_SET_REMARK);

            }
        }
        //修改
        if (Objects.equals(CureHealthLogRemarkSourceEnum.UPDATE_CURE.getCode(), remarkSource)) {
            if (Objects.equals(syncCureDay, YesNoEnum.YES.getValue())) {
                remark = String.format(HealthLogConstant.REMARK_TITLE, HealthLogConstant.SYNC_CURE_DATE);
            }else {
                remark = String.format(HealthLogConstant.REMARK_TITLE, HealthLogConstant.ARTIFICIAL_SET_REMARK);
            }
        }

        if (StringUtils.isBlank(remark) && StringUtils.isNotBlank(businessSourceId)) {
            remark = businessSourceId;
        }
        return remark;
    }

    private Integer buildModifyFlag(CureReserveOrder preSaveReserveInfo) {
        //保存时获取到是否有点击
        String key = RedisKeyGenerator.genCureRecommendModifyKey(preSaveReserveInfo.getId());
        String modify = redisTemplate.opsForValue().get(key);
        Integer modifyFlag = YesNoEnum.NO.getValue();
        if (StringUtils.isNotBlank(modify)) {
            log.info("获取缓存，查询是否人为修改：{}", modifyFlag);
            modifyFlag = Integer.valueOf(modify);
        }
        //查询是否是预病例，是预病例，都为false
        Long ifAmrRelationByCureReserveId = cureReserveOrderMapper.getIfAmrRelationByCureReserveId(preSaveReserveInfo.getId());
        if (Objects.nonNull(ifAmrRelationByCureReserveId)) {
            log.info("预病例都为人为修改：{}", ifAmrRelationByCureReserveId);
            modifyFlag = YesNoEnum.YES.getValue();
        }

        return modifyFlag;
    }
}
