package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.strong.common.base.SortedPageRequest;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.model.dto.DistributeSaveDTO;
import cn.strong.letao.work.order.model.dto.InvalidDTO;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.distribute.DistributeSaveReq;
import cn.strong.letao.work.order.model.request.invalid.BizInvalidReq;
import cn.strong.letao.work.order.model.request.query.QueryWorkOrderListReq;
import cn.strong.letao.work.order.model.request.query.WorkOrderInfoQueryReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderInfoResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.bo.*;
import com.drstrong.health.assistant.chain.allot.*;
import com.drstrong.health.assistant.constants.WorkOrderEventConstant;
import com.drstrong.health.assistant.dao.DaShiftStatusLogMapper;
import com.drstrong.health.assistant.entity.DaDoctorPatientRelationEntity;
import com.drstrong.health.assistant.entity.DaShiftStatusLog;
import com.drstrong.health.assistant.entity.DaWarningTipEntity;
import com.drstrong.health.assistant.entity.MedicalGuideRecordEntity;
import com.drstrong.health.assistant.enums.ShiftStatusEnum;
import com.drstrong.health.assistant.enums.WorkOrderTypeEnum;
import com.drstrong.health.assistant.feign.ICureFeignClient;
import com.drstrong.health.assistant.feign.IWorkOrderCenterFeignClient;
import com.drstrong.health.assistant.feign.pro.*;
import com.drstrong.health.assistant.model.dto.CureReserveBDNumDTO;
import com.drstrong.health.assistant.model.dto.CureReserveWorkOrderDTO;
import com.drstrong.health.assistant.model.request.TimelyWorkOrderTraceEventReq;
import com.drstrong.health.assistant.model.request.WorkOrderEventRequest;
import com.drstrong.health.assistant.model.request.eventTrace.TimelyWorkOrderTraceEvent;
import com.drstrong.health.assistant.model.request.workOrder.HandleOrderV2Request;
import com.drstrong.health.assistant.mq.handler.MqMessageHandler;
import com.drstrong.health.assistant.mq.service.WorkOrderEventService;
import com.drstrong.health.assistant.remote.EmrRemotePlus;
import com.drstrong.health.assistant.remote.ImRemotePlus;
import com.drstrong.health.assistant.service.*;
import com.drstrong.health.assistant.service.eventTrace.TimelyWorkOrderTraceEventRecordFactory;
import com.drstrong.health.assistant.util.DateUtil;
import com.drstrong.health.common.constant.*;
import com.drstrong.health.common.dto.cure.CureReserveDoctorNumDTO;
import com.drstrong.health.common.dto.emr.PatientDiseaseDTO;
import com.drstrong.health.common.dto.recommend.MedicationRecommendDTO;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.AiFollowupTaskSendPartitionMqMsg;
import com.drstrong.health.common.mq.HospitalFollowSendPartitionMqMsg;
import com.drstrong.health.common.mq.SendNewFollowEventMqMsg;
import com.drstrong.health.common.mq.ToBeReceivedCreateEventMqMsg;
import com.drstrong.health.common.mq.workOrder.base.CommonCreateWorkOrderMqMsg;
import com.drstrong.health.common.mq.workOrder.business.EffectiveScanCodeCreateMqMsg;
import com.drstrong.health.common.mq.workOrder.business.EffectivenessEvalCreateMqMsg;
import com.drstrong.health.common.mq.workOrder.business.FollowupDateDisagreeOrUnConfirmCreateMqMsg;
import com.drstrong.health.common.mq.workOrder.business.FollowupTrackCreateMqMsg;
import com.drstrong.health.common.request.PatientDiseaseRequest;
import com.drstrong.health.common.request.SendWorkOrderRequest;
import com.drstrong.health.common.request.prescription.RecomQueryRequest;
import com.drstrong.health.common.response.ai.AiFollowupTaskSceneResponse;
import com.drstrong.health.common.response.hospital.followup.HospitalFollowupWorkOrderMsgResponse;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.eventtrace.enums.EventCategoryEnum;
import com.drstrong.health.eventtrace.remote.api.EventTraceSDK;
import com.drstrong.health.finance.model.request.EffectiveScanQueryRequest;
import com.drstrong.health.followup.remote.domain.dto.FollowupPlanBySerialNumsDTO;
import com.drstrong.health.followup.remote.domain.vo.FollowupPlanBySerialNumsVO;
import com.drstrong.health.imapi.api.ImChatRecordApi;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.imapi.domain.vo.GroupBaseInfoVO;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.request.UserSearchRequest;
import com.drstrong.health.user.vo.BsUserDoctorVO;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.UserScanResponse;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.naiterui.ehp.bp.domain.medicationPlan.PatientMedicationSchedule;
import jodd.util.StringPool;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;


@Slf4j
@Service
public class WorkOrderTaskServiceImpl implements IWorkOrderTaskService {
    @Resource
    private AiComplaintPushService aiComplaintPushService;

    @Autowired
    private ICureFeignClient iCureFeignClient;

    @Autowired
    private UcUserFacade ucUserFacade;

    @Autowired
    private ImServiceApi imServiceApi;

    @Resource
    private IMedicalGuideRecordService medicalGuideRecordService;

    @Autowired
    private ImChatRecordApi imChatRecordApi;

    @Autowired
    private WorkOrderEventService workOrderEventService;

    @Autowired
    private IDaWarningTipService daWarningTipService;

    @Autowired
    private IWorkOrderService workOrderService;

    @Autowired
    RedisTemplate<String, Object> redisTemplate;

    @Resource
    private RecomFeignPlus recomFeignPlus;

    @Resource
    private DoctorFeignPlus doctorFeignPlus;

    @Resource
    private PatientFeignPlus patientFeignPlus;

    @Resource
    private CureFeignPlus cureFeignPlus;

    @Resource
    private UserFeignPlus userFeignPlus;

    @Resource
    private WorkOrderCenterFeignPlus workOrderCenterFeignPlus;

    @Resource
    private LeTaoOrgCenterFeignPlus leTaoOrgCenterFeignPlus;

    @Resource
    private DaDoctorAssistantFeignPlus daDoctorAssistantFeignPlus;

    @Resource
    private DaShiftStatusLogMapper daShiftStatusLogMapper;

    @Autowired
    private IDoctorListService doctorListService;

    @Resource
    private DealNotCompletePatientReplyAllotManager dealNotCompletePatientReplyAllotManager;

    @Resource
    private NotDealAndNotCompleteAllotManager notDealAndNotCompleteAllotManager;

    @Resource
    private CommonAllotManager commonAllotManager;

    @Resource
    private DealNotCompletePatientNotReplyAllotManager dealNotCompletePatientNotReplyAllotManager;

    @Resource
    private TransferAllotManager transferAllotManager;
    
    @Resource
    private IDaDoctorPatientRelationService daDoctorPatientRelationService;

    @Resource
    private IWorkOrderCenterFeignClient workOrderCenterFeignClient;

    @Resource
    private FinanceFeignPlus financeFeignPlus;

    @Resource
    private EmrRemotePlus emrRemotePlus;

    @Resource
    private FollowFeignPlus followFeignPlus;

    @Resource
    private ImRemotePlus imRemotePlus;

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Resource
    private EventTraceSDK eventTraceSDK;

    @Value(value = "${doctor.assistant.on.duty.buffer.pool.threshold.value:20}")
    private Integer formalDoctorAssistantBufferPoolThresholdValue;

    @Value(value = "${test.doctor.assistant.on.duty.buffer.pool.threshold.value:5}")
    private Integer testDoctorAssistantBufferPoolThresholdValue;

    @Value(value = "${doctor.assistant.pending.workorder.threshold.value:1}")
    private Integer pendingWorkorderThresholdValue;

    @Value(value = "${doctor.assistant.query.workorder.limit:1000}")
    private Integer queryWorkOrderLimit;

    @Value(value = "${pg.queryandexport.switch:false}")
    private boolean pgQueryAndExportSwitch;

    @Value(value = "#{${doctor.assistant.invalid}}")
    private Map<String, List<String>> invalidTimeConfigure;

    @Value(value = "${doctor.assistant.invalid.max.size:500}")
    private Integer invalidMaxSize;

    @Value(value = "${doctor.assistant.default.min.date.time:2024-05-25 00:00:00}")
    private String defaultMinDateTimeStr;

    // 2024-07-17 补充诊疗记录工单逻辑优化测试用

    @Value("${test.switch:true}")
    private boolean testSwitch;

    @Value("#{'${test.ucpatientid.list}'.split(',')}")
    private List<Long> testUcPatientIdList;

    @Value("#{'${forbid.allot.erpSn.list}'.split(',')}")
    private List<String> forbidAllotErpSnList;

    @Value("#{'${timely.workOrder.type.list}'.split(',')}")
    private List<Integer> timelyWorkOrderTypeList;

    @Value(value = "${timely.workOrder.tip.msg:生成%s患者%s工单，已加入至处理中工单列表且自动挂起，请及时为患者服务。}")
    private String timelyorkOrderTipMsg;

    @Value(value = "${transfer.timely.workOrder.tip.msg:健管-%s转交%s患者%s工单，已加入至处理中工单列表且自动挂起，请及时为患者服务。}")
    private String transferTimelyWorkOrderTipMsg;

    @Value("${doctor.assistant.ai.followup.task.limit.minutes.size:500}")
    private Integer aiFollowupTaskSize;

    @Value("${doctor.assistant.ai.followup.task.send.seconds:60}")
    private Integer aiFollowupTaskSeconds;

    @Value("${rocketmq.doctor.assistant.ai.followup.task.send.msg.topic:topId_ai_followup_task}")
    private String aiFollowupTaskMsgSendTopic;


    @Value("#{'${doctor.assistant.ai.show.group.work.order.list:1,5,22,33,25,26}'.split(',')}")
    private List<Integer> showWorkOrderList;

    @Value(value = "${doctor.assistant.timely.allot.da.work.order.limit:100}")
    private Integer timelyAllotDaWorkOrderSendLimit;

    private static final String TIMELY_WORK_ORDER_TIP_TITLE = "即时工单提示";
    private static final String TRANSFER_TIMELY_WORK_ORDER_TIP_TITLE = "转交即时工单提示";

    @Override
    public void createToBeReceivedCreateEvent() {
        log.info("startToBeReceivedCreateEvent---start---->");
        //防止定时任务重复执行
        Boolean absent = redisTemplate.opsForValue().setIfAbsent("startToBeReceivedCreateEvent", "FINISH", 60, TimeUnit.MINUTES);
        if (absent == null || !absent) {
            return;
        }
        try {
            LocalDate now = LocalDate.now().minusDays(1);
            Result<List<PatientDoctorCureBO>> cureResult = iCureFeignClient.getCureByDateAndStatus(now, PrescriptionConstant.CURE_STATUS_VALID);
            log.info("待接诊工单事件问诊", cureResult.getData());
            if (cureResult.isSuccess() && !CollectionUtils.isEmpty(cureResult.getData())) {
                for (PatientDoctorCureBO cureBO : cureResult.getData()) {
                    Result<BsUserInfoVO> bsUserInfoVOResult = ucUserFacade.selectBDByDoctorId(cureBO.getUcDoctorId());
                    if (!bsUserInfoVOResult.isSuccess() || Objects.isNull(bsUserInfoVOResult.getData())) {
                        continue;
                    }
                    CommonResponse<PatientGroupChatIdDTO> groupChatIdResponse = imServiceApi.getPatientGroupChatId(cureBO.getUcPatientId(), cureBO.getUcDoctorId());
                    if (!groupChatIdResponse.isSuccess() || StringUtils.isEmpty(groupChatIdResponse.getData().getGroupId())) {
                        continue;
                    }
                    PatientGroupChatIdDTO groupChatIdDTO = groupChatIdResponse.getData();
                    String groupId = groupChatIdDTO.getGroupId();
                    String privateGroupId = groupChatIdDTO.getPrivateGroupId();
                    Long bdUcId = bsUserInfoVOResult.getData().getUcUserId();

                    //三方群回复消息查询
                    CommonResponse<Boolean> msgResponse = imChatRecordApi.bdWhetherReplyMessage(groupId, bdUcId,
                            cureBO.getStartTime().getTime(), DateUtil.getStartOrEndDateOfDay(cureBO.getStartTime(), Boolean.FALSE).getTime());
                    if (msgResponse.isSuccess() && Boolean.FALSE.equals(msgResponse.getData())) {
                        continue;
                    }
                    if (!StringUtils.isEmpty(privateGroupId)) {
                        //私聊群回复消息查询
                        CommonResponse<Boolean> privateChatResponse = imChatRecordApi.bdWhetherReplyMessage(privateGroupId, bdUcId, cureBO.getStartTime().getTime(), DateUtil.getStartOrEndDateOfDay(cureBO.getStartTime(), Boolean.FALSE).getTime());
                        if(privateChatResponse.isSuccess() && Boolean.FALSE.equals(privateChatResponse.getData())){
                            continue;
                        }
                    }
                    toBeReceivedCreateEvent(cureBO);
                    log.info("待接诊工单事件,问诊id:{}", cureBO.getId());
                }
            }
        } catch (Exception e) {
            log.error("startToBeReceivedCreateEventHandler fail", e);
        }
        log.info("startToBeReceivedCreateEvent---end---->");
    }

    private void toBeReceivedCreateEvent(PatientDoctorCureBO cureBO) {
        WorkOrderEventRequest request = new WorkOrderEventRequest();
        ToBeReceivedCreateEventMqMsg mqMsg = ToBeReceivedCreateEventMqMsg.builder()
                .ucDoctorId(cureBO.getUcDoctorId())
                .ucPatientId(cureBO.getUcPatientId())
                .consultId(cureBO.getId())
                .freeType(cureBO.getFreeType())
                .build();
        request.setEventName(WorkOrderEventConstant.TOBE_RECEIVED_CREATE_EVENT);
        request.setRequest(mqMsg);
        workOrderEventService.sendEventHandle(request);
    }


    @Override
    public void createOpenReservationCreateEvent() {
        log.info("createOpenReservationCreateEvent---start---->");
        try {
            LocalDate localDate = LocalDate.now().minusDays(1);
            List<Long> newDoctorIdList = recomFeignPlus.getNewDoctorIdListByLocalDate(localDate);
            log.info("上一天新备案医生，newDoctorIdList：{}", newDoctorIdList);
            if (CollUtil.isEmpty(newDoctorIdList)) {
                log.info("上一天没有新备案医生，定时任务结束");
                return;
            }

            List<Long> filterDoctorIdList = doctorFeignPlus.filterNoOpenSwitchDoctorIdList(newDoctorIdList);
            log.info("上一天新备案医生未设置了诊时间或未打开预约开关，filterDoctorIdList：{}", filterDoctorIdList);
            if (CollUtil.isEmpty(filterDoctorIdList)) {
                log.info("新备案医生都设置了出诊时间并且打开了预约开关，定时任务结束");
                return;
            }

            filterDoctorIdList.forEach(this::openReservationCreateEvent);
        } catch (Exception e) {
            log.error("createOpenReservationCreateEvent fail", e);
        }
        log.info("createOpenReservationCreateEvent---end---->");
    }

    @Override
    public void createTomorrowClinicCreateEvent() {
        log.info("createTomorrowClinicCreateEvent---start---->");
        LocalDate localDate = LocalDate.now().plusDays(1);
        List<CureReserveDoctorNumDTO> cureReserveDoctorNumDtoList = cureFeignPlus.getTomorrowWaitForCureReserves(localDate);
        log.info("下一天待就诊预约单，cureReserveDoctorNumDtoList：{}", cureReserveDoctorNumDtoList);
        if (CollUtil.isEmpty(cureReserveDoctorNumDtoList)) {
            log.info("下一天没有待就诊预约单，定时任务结束");
            return;
        }
        Map<Long, List<CureReserveDoctorNumDTO>> cureReserveDoctorMap = cureReserveDoctorNumDtoList.stream().collect(Collectors.groupingBy(CureReserveDoctorNumDTO::getDoctorId));

        List<Long> doctorIdList = cureReserveDoctorNumDtoList.stream().map(CureReserveDoctorNumDTO::getDoctorId).collect(Collectors.toList());
        List<BsUserDoctorVO> allBindList = userFeignPlus.selectByDoctorIdListAndUdStatus(doctorIdList, 0);
        if (CollUtil.isEmpty(allBindList)) {
            log.info("下一天没有待就诊预约单涉及医生没有绑定信息，定时任务结束");
            return;
        }

        Map<Long, List<BsUserDoctorVO>> bindMap = allBindList.stream().collect(Collectors.groupingBy(BsUserDoctorVO::getBusinessId));
        for(Long businessId : bindMap.keySet()) {
            try {
                List<BsUserDoctorVO> bindDoctorList = bindMap.get(businessId);
                List<Long> bindDoctorIdList = bindDoctorList.stream().map(BsUserDoctorVO::getDoctorId).collect(Collectors.toList());
                int cureReserveNum = getCureReserveNum(bindDoctorIdList, cureReserveDoctorMap);
                CureReserveBDNumDTO dto = new CureReserveBDNumDTO();
                dto.setBusinessId(businessId);
                dto.setCureReserveNum(cureReserveNum);
                // 生成工单
                tomorrowClinicCreateEvent(dto);
            } catch (Exception e) {
                log.error("符合生成工单条件的BD未生成工单，相关信息为：{}", bindMap.get(businessId));
                log.error("createTomorrowClinicCreateEvent fail", e);
            }
        }
        log.info("createTomorrowClinicCreateEvent---end---->");
    }

    private int getCureReserveNum(List<Long> bindDoctorIdList, Map<Long, List<CureReserveDoctorNumDTO>> cureReserveDoctorMap) {
        int cureReserveNum = 0;
        for (Long doctorId : bindDoctorIdList) {
            if (cureReserveDoctorMap.containsKey(doctorId)) {
                List<CureReserveDoctorNumDTO> list = cureReserveDoctorMap.get(doctorId);
                cureReserveNum = list.stream().mapToInt(CureReserveDoctorNumDTO::getCureReserveNum).sum();
            }
        }
        return cureReserveNum;
    }

    @Override
    public void createReserveNotCompletedCreateEvent() {
        log.info("createReserveNotCompletedCreateEvent---start---->");
        LocalDate localDate = LocalDate.now().minusDays(1);
        List<CureReserveWorkOrderDTO> yesterdayNotCompletedCureReserveList = cureFeignPlus.getYesterdayNotCompletedCureReserves(localDate);
        log.info("获取昨天未完成的预约单，cureReserveDoctorNumDtoList：{}", yesterdayNotCompletedCureReserveList);
        if (CollUtil.isEmpty(yesterdayNotCompletedCureReserveList)) {
            log.info("昨天没有未完成的预约单，定时任务结束");
            return;
        }
        for (CureReserveWorkOrderDTO dto: yesterdayNotCompletedCureReserveList) {
            try {
                reserveNotCompletedCreateEvent(dto);
            } catch (Exception e) {
                log.error("符合生成工单条件的预约单未生成工单，dto为：{}", dto);
                log.error("createReserveNotCompletedCreateEvent fail", e);
            }
        }
        log.info("createReserveNotCompletedCreateEvent---end---->");
    }

    // 生成预约未完成工单创建事件
    private void reserveNotCompletedCreateEvent(CureReserveWorkOrderDTO cureReserveWorkOrderDTO) {
        WorkOrderEventRequest request = new WorkOrderEventRequest();
        request.setEventName(WorkOrderEventConstant.RESERVE_NOT_COMPLETED_CREATE_EVENT);
        request.setRequest(cureReserveWorkOrderDTO);
        workOrderEventService.sendEventHandle(request);
    }

    // 生成明日就诊工单创建事件
    private void tomorrowClinicCreateEvent(CureReserveBDNumDTO cureReserveBDNumDTO) {
        WorkOrderEventRequest request = new WorkOrderEventRequest();
        request.setEventName(WorkOrderEventConstant.TOMORROW_CLINIC_CREATE_EVENT);
        request.setRequest(cureReserveBDNumDTO);
        workOrderEventService.sendEventHandle(request);
    }

    // 生成开通预约工单创建事件
    private void openReservationCreateEvent(Long doctorId) {
        WorkOrderEventRequest request = new WorkOrderEventRequest();
        request.setEventName(WorkOrderEventConstant.OPEN_RESERVATION_CREATE_EVENT);
        request.setRequest(doctorId);
        workOrderEventService.sendEventHandle(request);
    }

    /**
     * 及时工单分配逻辑
     */
    @Override
    public void timelyAllotDaWorkOrder(String workOrderId, List<String> erpSnList) {
        // 防止定时任务重复执行
        Boolean absent = redisTemplate.opsForValue().setIfAbsent("timelyAllotDaWorkOrder", "timelyAllot", 60, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.info("timelyAllotDaWorkOrder 定时任务重复执行");
            return;
        }
        try {
            //获取坐班的监管(上班时间排序)
            List<DaDoctorAssistantVO> daDoctorAssistantVOList = Optional.ofNullable(daDoctorAssistantFeignPlus.selectByShiftStatus(ShiftStatusEnum.ON_DUTY.getValue())).orElse(Lists.newArrayList());
            if (CollectionUtil.isNotEmpty(erpSnList) && CollectionUtil.isNotEmpty(daDoctorAssistantVOList)) {
                daDoctorAssistantVOList = daDoctorAssistantVOList.stream().filter(s -> erpSnList.contains(s.getErpId())).collect(Collectors.toList());
            }
            if (CollectionUtil.isNotEmpty(forbidAllotErpSnList)) {
                daDoctorAssistantVOList = daDoctorAssistantVOList.stream().filter(s -> !forbidAllotErpSnList.contains(s.getErpId())).collect(Collectors.toList());
            }
            log.info("timelyAllotDaWorkOrder 获取所有坐班中的健管:{}", daDoctorAssistantVOList);
            if (CollectionUtils.isEmpty(daDoctorAssistantVOList) || CollectionUtils.isEmpty(timelyWorkOrderTypeList)) {
                log.info("timelyAllotDaWorkOrder 暂无健管在坐班中或及时工单类型为空,分配结束");
                return;
            }
            QueryWorkOrderListReq req = new QueryWorkOrderListReq();
            req.setStates(Sets.newHashSet(WorkOrderStateTypeEnum.TO_BE_ALLOCATE.getCode()));
            req.setBusinessTypes(timelyWorkOrderTypeList.stream().collect(Collectors.toSet()));
            LinkedHashMap<String, SortedPageRequest.Direction> sortMap = Maps.newLinkedHashMap();
            sortMap.put("id", SortedPageRequest.Direction.ASC);
            req.setSortMap(sortMap);
            req.setLimit(timelyAllotDaWorkOrderSendLimit);
            if (StringUtil.isNotBlank(workOrderId)){
                Set<Long> workOrderIdSet = new HashSet<>();
                workOrderIdSet.add(Long.valueOf(workOrderId));
                req.setIds(workOrderIdSet);
            }
            List<WorkOrderInfoResp> workOrderInfoRespList = workOrderCenterFeignPlus.queryList(req);
            if (CollectionUtils.isEmpty(workOrderInfoRespList)) {
                log.info("timelyAllotDaWorkOrder 暂无待分配的工单,分配结束");
                return;
            }
            log.info("待分配的及时工单:{}", JSON.toJSONString(workOrderInfoRespList));
            // 正式健管
            List<DaDoctorAssistantVO> formalDoctorAssistantList = daDoctorAssistantVOList.stream()
                    .filter(bo -> Objects.equals(WorkOrderTypeEnum.DOCTOR_ASSISTANT.getWorkOrderType(), bo.getWorkOrderType()))
                    .collect(Collectors.toList());

            // 获取正式健管的坐班日志
            List<DaShiftStatusLog> formalShiftStatusLogList = Collections.emptyList();
            if (CollectionUtil.isNotEmpty(formalDoctorAssistantList)) {
                formalShiftStatusLogList = daShiftStatusLogMapper.getDoctorAssistantLatestLog(
                        formalDoctorAssistantList.stream().map(DaDoctorAssistantVO::getUcUserId).collect(Collectors.toList()));
            }
            LinkedHashMap<Long, DaShiftStatusLog> formalShiftStatusLogMap = formalShiftStatusLogList.stream()
                    .collect(Collectors.toMap(DaShiftStatusLog::getId, Function.identity(), (existingValue, newValue) -> existingValue, LinkedHashMap::new));

            // 测试健管
            List<DaDoctorAssistantVO> testDoctorAssistantList = daDoctorAssistantVOList.stream()
                    .filter(bo -> Objects.equals(WorkOrderTypeEnum.TEST_DOCTOR_ASSISTANT.getWorkOrderType(), bo.getWorkOrderType()))
                    .collect(Collectors.toList());

            // 获取测试健管的坐班日志
            List<DaShiftStatusLog> testShiftStatusLogList = Collections.emptyList();
            if (CollectionUtil.isNotEmpty(testDoctorAssistantList)) {
                testShiftStatusLogList = daShiftStatusLogMapper.getDoctorAssistantLatestLog(
                        testDoctorAssistantList.stream().map(DaDoctorAssistantVO::getUcUserId).collect(Collectors.toList()));
            }
            LinkedHashMap<Long, DaShiftStatusLog> testShiftStatusLogMap = testShiftStatusLogList.stream()
                    .collect(Collectors.toMap(DaShiftStatusLog::getId, Function.identity(), (existingValue, newValue) -> existingValue, LinkedHashMap::new));

            // 获取正式健管的最新shiftId
            Object formalShiftIdInfo = redisTemplate.opsForValue().get("LATEST_TIMELY_WORKORDER_FORMAL_SHIFT_ID");
            Long latestFormalBelongShiftId = Objects.nonNull(formalShiftIdInfo) ? Long.valueOf(formalShiftIdInfo.toString()) : 0L;
            log.info("正式健管的坐班顺序为:{}, latestFormalBelongShiftId:{}", JSON.toJSONString(formalShiftStatusLogList), latestFormalBelongShiftId);

            // 获取测试健管的最新shiftId
            Object testShiftIdInfo = redisTemplate.opsForValue().get("LATEST_TIMELY_WORKORDER_TEST_SHIFT_ID");
            Long latestTestBelongShiftId = Objects.nonNull(testShiftIdInfo) ? Long.valueOf(testShiftIdInfo.toString()) : 0L;
            log.info("测试健管的坐班顺序为:{}, latestTestBelongShiftId:{}", JSON.toJSONString(testShiftStatusLogList), latestTestBelongShiftId);

            // 创建ERP SN到健管VO的映射
            Map<String, DaDoctorAssistantVO> formalErpSnToVOMap = formalDoctorAssistantList.stream().collect(Collectors.toMap(DaDoctorAssistantVO::getErpId, Function.identity()));
            Map<String, DaDoctorAssistantVO> testErpSnToVOMap = testDoctorAssistantList.stream().collect(Collectors.toMap(DaDoctorAssistantVO::getErpId, Function.identity()));

            // 创建用户ID到健管VO的映射
            Map<Long, DaDoctorAssistantVO> formalUserIdToVOMap = formalDoctorAssistantList.stream().collect(Collectors.toMap(DaDoctorAssistantVO::getUcUserId, Function.identity()));
            Map<Long, DaDoctorAssistantVO> testUserIdToVOMap = testDoctorAssistantList.stream().collect(Collectors.toMap(DaDoctorAssistantVO::getUcUserId, Function.identity()));

            //测试医生
            Set<Long> testUcDoctorIdSet = doctorListService.getWhiteUcDoctorIdListByType(DoctorAssistantTypeEnum.TEST_DOCTOR_ASSISTANT.getCode());

            // 分别记录已分配的ERP SN
            List<String> allocatedFormalErpSnList = Lists.newArrayList();
            List<String> allocatedTestErpSnList = Lists.newArrayList();

            /**
             * 工单分配规则:
             *  1.已回滚工单 && 上次处理该工单的监管仍坐班 -> 直接分配给上次处理该工单的监管
             *  2.(已回滚工单 && 上次处理该工单的监管非坐班) || 非回滚工单 -> 按照轮询机制分配
             */
            for (WorkOrderInfoResp workOrderInfoResp : workOrderInfoRespList) {
                DaDoctorAssistantVO daDoctorAssistantVO = null;
                HealthExtraInfo extraInfo = JSON.parseObject(workOrderInfoResp.getExtraInfo(), HealthExtraInfo.class);
                String belongErpSn = extraInfo.getErpSn();
                Long ucDoctorId = extraInfo.getUcDoctorId();
                Long ucPatientId = extraInfo.getUcPatientId();

                // 判断是否为测试医生
                boolean isTestDoctor = testUcDoctorIdSet.contains(ucDoctorId);
                DaDoctorPatientRelationEntity relation = daDoctorPatientRelationService.getRelationByUcDoctorIdAndUcPatientId(ucDoctorId, ucPatientId);
                if (isTestDoctor) {
                    log.info("工单:{}为测试医生工单, belongErpSn:{}", workOrderInfoResp.getId(), belongErpSn);
                    //获取工单关联关系，有则优先取关联
                    if (ObjectUtil.isNotNull(relation) && ObjectUtil.isNotNull(testUserIdToVOMap.get(relation.getDoctorAssistantUcUserId()))) {
                        log.info("工单分配关联工单的健管为：{}", JSON.toJSONString(relation));
                        Long doctorAssistantUcUserId = relation.getDoctorAssistantUcUserId();
                        daDoctorAssistantVO = testUserIdToVOMap.get(doctorAssistantUcUserId);
                        if (ObjectUtil.isNotNull(daDoctorAssistantVO)) {
                            DaShiftStatusLog daShiftStatusLog = testShiftStatusLogMap.values().stream()
                                    .filter(log -> log.getUcUserId().equals(doctorAssistantUcUserId)).findFirst().get();
                            latestTestBelongShiftId = daShiftStatusLog.getId();
                            log.info("获取当前工单关联分配的健管为：{}，latestBelongShiftId:{}", JSON.toJSONString(daDoctorAssistantVO), latestTestBelongShiftId);
                        }
                    } else if (workOrderInfoResp.getAllocatedNum() > 0 && testErpSnToVOMap.containsKey(belongErpSn)) {
                        // 已分配过且原健管仍在坐班
                        daDoctorAssistantVO = testErpSnToVOMap.get(belongErpSn);
                        allocatedTestErpSnList.add(belongErpSn);
                    } else {
                        // 按照轮询机制分配给测试健管
                        daDoctorAssistantVO = getNextAssistant(testShiftStatusLogMap, testUserIdToVOMap, allocatedTestErpSnList, latestTestBelongShiftId, ucDoctorId, ucPatientId);
                        latestTestBelongShiftId = daDoctorAssistantVO != null ? getShiftIdByUserId(daDoctorAssistantVO.getUcUserId(), testShiftStatusLogMap) : latestTestBelongShiftId;
                    }
                } else {
                    // 正式医生分配给正式健管
                    if (ObjectUtil.isNotNull(relation) && ObjectUtil.isNotNull(formalUserIdToVOMap.get(relation.getDoctorAssistantUcUserId()))) {
                        log.info("工单分配关联工单的健管为：{}", JSON.toJSONString(relation));
                        Long doctorAssistantUcUserId = relation.getDoctorAssistantUcUserId();
                        daDoctorAssistantVO = formalUserIdToVOMap.get(doctorAssistantUcUserId);
                        if (ObjectUtil.isNotNull(daDoctorAssistantVO)) {
                            DaShiftStatusLog daShiftStatusLog = formalShiftStatusLogMap.values().stream()
                                    .filter(log -> log.getUcUserId().equals(doctorAssistantUcUserId)).findFirst().get();
                            latestFormalBelongShiftId = daShiftStatusLog.getId();
                            log.info("获取当前工单关联分配的健管为：{}，latestBelongShiftId:{}", JSON.toJSONString(daDoctorAssistantVO), latestFormalBelongShiftId);
                        }
                    } else if (workOrderInfoResp.getAllocatedNum() > 0 && formalErpSnToVOMap.containsKey(belongErpSn)) {
                        // 已分配过且原健管仍在坐班
                        daDoctorAssistantVO = formalErpSnToVOMap.get(belongErpSn);
                        allocatedFormalErpSnList.add(belongErpSn);
                    } else if (CollectionUtil.isNotEmpty(formalDoctorAssistantList)) {
                        // 按照轮询机制分配给正式健管
                        daDoctorAssistantVO = getNextAssistant(formalShiftStatusLogMap, formalUserIdToVOMap, allocatedFormalErpSnList, latestFormalBelongShiftId, ucDoctorId, ucPatientId);
                        latestFormalBelongShiftId = daDoctorAssistantVO != null ? getShiftIdByUserId(daDoctorAssistantVO.getUcUserId(), formalShiftStatusLogMap) : latestFormalBelongShiftId;
                    }
                }
                if (daDoctorAssistantVO != null) {
                    //分配
                    allotWorkOrder(workOrderInfoResp, daDoctorAssistantVO, Maps.newHashMap());
                } else {
                    log.warn("无法为工单 {} 分配健管，isTestDoctor: {}", workOrderInfoResp.getId(), isTestDoctor);
                }
            }
            // 更新缓存
            if (CollUtil.isNotEmpty(formalDoctorAssistantList)) {
                redisTemplate.opsForValue().set("LATEST_TIMELY_WORKORDER_FORMAL_SHIFT_ID", latestFormalBelongShiftId, 7, TimeUnit.DAYS);
            }
            if (CollUtil.isNotEmpty(testDoctorAssistantList)) {
                redisTemplate.opsForValue().set("LATEST_TIMELY_WORKORDER_TEST_SHIFT_ID", latestTestBelongShiftId, 7, TimeUnit.DAYS);
            }
        } finally {
            redisTemplate.delete("timelyAllotDaWorkOrder");
        }
    }

    /**
     * 及时工单分配
     *
     * @param workOrderInfoResp
     * @param daDoctorAssistantVO
     */
    @Override
    public void allotWorkOrder(WorkOrderInfoResp workOrderInfoResp, DaDoctorAssistantVO daDoctorAssistantVO, Map<String, String> extraInfo) {
        //最后校验监管是否坐班
        DaDoctorAssistantVO assistantVO = daDoctorAssistantFeignPlus.selectByErpId(daDoctorAssistantVO.getErpId());
        if (Objects.isNull(assistantVO) || ObjectUtil.notEqual(ShiftStatusEnum.ON_DUTY.getValue(), assistantVO.getShiftStatus())) {
            log.warn("健管{}此时并未坐班,工单直接进入下一次分配", daDoctorAssistantVO.getErpId());
            return;
        }
        WorkOrderInfoRespDto workOrderDTO = workOrderCenterFeignPlus.queryWorkOrderById(workOrderInfoResp.getId());
        if (Objects.isNull(workOrderDTO) || ObjectUtil.notEqual(WorkOrderStateTypeEnum.TO_BE_ALLOCATE.getCode(), workOrderDTO.getState())) {
            log.warn("工单{}状态变更,暂停本次分配", workOrderInfoResp.getId());
            return;
        }
        //分配逻辑
        Long letaoUserId = leTaoOrgCenterFeignPlus.getLetaoUserIdByErpId(daDoctorAssistantVO.getErpId());
        if (Objects.isNull(letaoUserId)) {
            log.warn("letaoUserId is null,暂停本次分配");
            return;
        }
        DistributeSaveDTO dto = new DistributeSaveDTO();
        dto.setWorkOrderId(workOrderInfoResp.getId());
        dto.setBelongUserId(letaoUserId);
        dto.setBelongUserErpSn(daDoctorAssistantVO.getErpId());
        dto.setBelongUserName(daDoctorAssistantVO.getRealName());
        HealthExtraInfo info = JSON.parseObject(workOrderInfoResp.getExtraInfo(), HealthExtraInfo.class);
        dto.setHasTransmit(info.getTransferFlag() == 0 ? Boolean.FALSE : Boolean.TRUE);
        DistributeSaveReq distributeSaveReq = new DistributeSaveReq();
        distributeSaveReq.setRequestId(IdWorker.getId());
        distributeSaveReq.setTenantId(TenantIdEnum.STRONG_HEALTH.getCode());
        distributeSaveReq.setEventName(WorkOrderCenterEventTypeEnum.DISTRIBUTE_SAVE_EVENT.getValue());
        distributeSaveReq.setDistributeSaveList(Lists.newArrayList(dto));
        JSONObject jsonObject = workOrderCenterFeignClient.sendEventHandle((JSONObject) JSONObject.toJSON(distributeSaveReq));
        if (Objects.isNull(jsonObject) || !jsonObject.containsKey("code") || !jsonObject.get("code").toString().equals("200")) {
            log.error("工单{}分配失败,中台分配工单返回值:{}", workOrderInfoResp.getId(), jsonObject);
            return;
        }
        //处理逻辑
        HandleOrderV2Request request = new HandleOrderV2Request();
        request.setWorkOrderId(workOrderInfoResp.getId());
        workOrderService.handelWorkOrderV2(request, daDoctorAssistantVO.getUcUserId());
        log.info("工单{}已分配给{}", workOrderInfoResp.getId(), daDoctorAssistantVO.getErpId());
        //投诉工单企微推送
        try {
            if(ObjectUtil.equals(info.getIsComplaint(),YesNoEnum.YES.getValue())){
                log.info("开始工单分配处投诉工单企微推送, workOrderId={}, sceneType={}, ucAssistantId={}", workOrderInfoResp.getId(), 1, daDoctorAssistantVO.getUcUserId());
                aiComplaintPushService.pushAiComplaintByWorkOrderId(workOrderInfoResp.getId(), 1, daDoctorAssistantVO.getUcUserId());
            }
        } catch (Exception e) {
            log.error("投诉工单企微推送失败，不影响分配工单主流程, workOrderId={}", workOrderInfoResp.getId(), e);
        }
        //健管端弹窗展示
        allotTip(workOrderInfoResp, daDoctorAssistantVO.getUcUserId(), extraInfo);

        try {
            String tipType = extraInfo.get("tipType");
            Integer transferFlag = (StrUtil.isNotBlank(tipType) && "1".equals(tipType)) ? 1 : 0;
            Long transferUcUserId = StrUtil.isNotBlank(extraInfo.get("transferUcUserId")) ? Long.parseLong(extraInfo.get("transferUcUserId")) : null;
            String transferUserName = StrUtil.isNotBlank(extraInfo.get("transferUserName")) ? extraInfo.get("transferUserName") : null;
            //及时工单埋点
            TimelyWorkOrderTraceEventReq eventReq = TimelyWorkOrderTraceEventReq.builder()
                    .workOrderId(workOrderInfoResp.getId())
                    .workOrderType(workOrderInfoResp.getBusinessType())
                    .businessType(EventTraceConstant.TIMELY_WORK_ORDER_TRACE)
                    .eventType(EventTraceConstant.TIMELY_WORK_ORDER_TRACE)
                    .transferFlag(transferFlag)
                    .transferUcUserId(transferUcUserId)
                    .transferUserName(transferUserName)
                    .acceptUcUserId(daDoctorAssistantVO.getUcUserId())
                    .acceptUserName(daDoctorAssistantVO.getRealName())
                    .build();
            eventTraceSDK.preSaveBusinessEventRecord(new TimelyWorkOrderTraceEvent(), new TimelyWorkOrderTraceEventRecordFactory(eventReq));
        } catch (Exception e) {
            log.error("及时工单埋点异常", e);
        }
    }

    /**
     * 监管端及时工单分配弹窗
     *
     * @param workOrderInfoResp
     * @param belongUserId
     */
    @Override
    public void allotTip(WorkOrderInfoResp workOrderInfoResp, Long belongUserId, Map<String, String> extraInfo) {
        Map<String, Object> restOpenContent = Maps.newHashMap();
        restOpenContent.put("ucAssistantId", belongUserId);
        restOpenContent.put("workOrderID", workOrderInfoResp.getId());
        restOpenContent.put("businessType", workOrderInfoResp.getBusinessType());
        HealthExtraInfo info = JSON.parseObject(workOrderInfoResp.getExtraInfo(), HealthExtraInfo.class);
        if (ObjectUtil.equals(WorkOrderBusinessTypeEnum.GUIDE_CONSULT.getCode(), workOrderInfoResp.getBusinessType())
                || ObjectUtil.equals(WorkOrderBusinessTypeEnum.REQUIREMENT_TRACKING.getCode(), workOrderInfoResp.getBusinessType())) {
            MedicalGuideRecordEntity medicalGuideRecordEntity = medicalGuideRecordService.getByUcPatientId(info.getUcPatientId());
            restOpenContent.put("groupId", medicalGuideRecordEntity.getGroupId());
        } else if (showWorkOrderList.contains(workOrderInfoResp.getBusinessType())) {
            //复诊提醒工单取医生私聊
            if (ObjectUtil.equals(WorkOrderBusinessTypeEnum.FOLLOWUP_REMINDER.getCode(), workOrderInfoResp.getBusinessType())) {
                String doctorDaGroupId = imRemotePlus.getDoctorDaGroupId(info.getUcDoctorId());
                restOpenContent.put("groupId", doctorDaGroupId);
            } else {
                GroupBaseInfoVO groupBaseInfoVO = imRemotePlus.getGroupBaseInfoByBusinessInfo(info.getUcDoctorId(), StrUtil.toString(info.getUcPatientId()), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
                restOpenContent.put("groupId", groupBaseInfoVO.getGroupId());
            }

        }
        String tipType = extraInfo.get("tipType");
        String transferName = extraInfo.get("transferUserName");
        restOpenContent.put("title", (StrUtil.isNotBlank(tipType) && "1".equals(tipType)) ? TRANSFER_TIMELY_WORK_ORDER_TIP_TITLE : TIMELY_WORK_ORDER_TIP_TITLE);
        String transferMsg = String.format(transferTimelyWorkOrderTipMsg, transferName, info.getUcPatientName().replace("患者", ""), WorkOrderBusinessTypeEnum.getNameByCode(workOrderInfoResp.getBusinessType()));
        String msg = String.format(timelyorkOrderTipMsg, info.getUcPatientName().replace("患者", ""), WorkOrderBusinessTypeEnum.getNameByCode(workOrderInfoResp.getBusinessType()));
        restOpenContent.put("tipMsg", (StrUtil.isNotBlank(tipType) && "1".equals(tipType)) ? transferMsg : msg);
        imServiceApi.sendCustomMessageToUserByAdmin(UserTypeEnum.DOCTOR_ASSISTANT.getValue(), belongUserId, String.valueOf(MsgTypeEnum.TIMELY_WORKORDER_ALLOT_TIP.getBusinessType()), restOpenContent);
    }

    @Override
    public void allotDaWorkOrder() {
        // 防止定时任务重复执行
        Boolean absent = redisTemplate.opsForValue().setIfAbsent("allotDaWorkOrder", "allot", 30, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.info("allotDaWorkOrder 定时任务重复执行");
            return;
        }

        try {
            // 获取坐班中的健管
            List<DaDoctorAssistantVO> allOnDutyDoctorAssistantVoList = daDoctorAssistantFeignPlus.selectByShiftStatus(ShiftStatusEnum.ON_DUTY.getValue());
            log.info("allotDaWorkOrder 获取所有坐班中的健管：{}", allOnDutyDoctorAssistantVoList);

            if (CollUtil.isEmpty(allOnDutyDoctorAssistantVoList)) {
                log.info("allotDaWorkOrder 暂无健管在坐班中（接受）状态，分配结束");
                return;
            }

            // 生成处理bo类
            AllotDoctorAssistantWorkOrderBO bo = initAllotDoctorAssistantWorkOrderBo(allOnDutyDoctorAssistantVoList);
            // 处理有效的关联关系
            buildEffectiveRelation(bo);
            // 查询并分配工单
            allotWorkOrder(bo);
        } finally {
            redisTemplate.delete("allotDaWorkOrder");
        }
    }

    // 处理关联关系
    private void buildEffectiveRelation(AllotDoctorAssistantWorkOrderBO bo) {
        List<AllotDoctorAssistantBO> allOnDutyDoctorAssistantList = bo.getAllOnDutyDoctorAssistantList();
        List<Long> doctorAssistantLetaoUserIdList = allOnDutyDoctorAssistantList.stream().map(AllotDoctorAssistantBO::getLetaoUserId).collect(Collectors.toList());
        List<DaDoctorPatientRelationEntity> entityList = daDoctorPatientRelationService.getRelationEntityListByLetaoUserIdList(doctorAssistantLetaoUserIdList);
        if (CollUtil.isEmpty(entityList)) {
            log.info("dealEffectiveRelation 当前坐班中的健管：{}不存在关联关系", allOnDutyDoctorAssistantList);
            return;
        }
        Map<Long, List<DaDoctorPatientRelationEntity>> map = entityList.stream().collect(Collectors.groupingBy(DaDoctorPatientRelationEntity::getDoctorAssistantLetaoUserId));
        List<DaDoctorPatientRelationEntity> effectiveFormalRelationList = new ArrayList<>();
        List<DaDoctorPatientRelationEntity> effectiveTestRelationList = new ArrayList<>();
        for (AllotDoctorAssistantBO doctorAssistantBo : allOnDutyDoctorAssistantList) {
            List<DaDoctorPatientRelationEntity> relationEntityList = map.get(doctorAssistantBo.getLetaoUserId());
            if (CollUtil.isEmpty(relationEntityList)) {
                continue;
            }
            if (Objects.equals(doctorAssistantBo.getWorkOrderType(), WorkOrderTypeEnum.DOCTOR_ASSISTANT.getWorkOrderType())) {
                checkAndDealRelationList(effectiveFormalRelationList, relationEntityList);
            } else if (Objects.equals(doctorAssistantBo.getWorkOrderType(), WorkOrderTypeEnum.TEST_DOCTOR_ASSISTANT.getWorkOrderType())) {
                checkAndDealRelationList(effectiveTestRelationList, relationEntityList);
            }
        }

        if (CollUtil.isEmpty(effectiveFormalRelationList)) {
            bo.getFormalAllotBo().setExistRelationFlag(Boolean.FALSE);
        } else {
            bo.getFormalAllotBo().setExistRelationFlag(Boolean.TRUE);
            bo.getFormalAllotBo().setRelationEntityList(effectiveFormalRelationList);
        }

        if (CollUtil.isEmpty(effectiveTestRelationList)) {
            bo.getTestAllotBo().setExistRelationFlag(Boolean.FALSE);
        } else {
            bo.getTestAllotBo().setExistRelationFlag(Boolean.TRUE);
            bo.getTestAllotBo().setRelationEntityList(effectiveTestRelationList);
        }
    }

    // 校验处理关联关系
    private void checkAndDealRelationList(List<DaDoctorPatientRelationEntity> effectiveRelationList, List<DaDoctorPatientRelationEntity> relationEntityList) {
        for (DaDoctorPatientRelationEntity entity : relationEntityList) {
            if (effectiveRelationList.stream().noneMatch(relation -> Objects.equals(relation.getUcDoctorId(), entity.getUcDoctorId()) && Objects.equals(relation.getUcPatientId(), entity.getUcPatientId()))) {
                effectiveRelationList.add(entity);
            }
        }
    }

    // 初始化bo类
    private AllotDoctorAssistantWorkOrderBO initAllotDoctorAssistantWorkOrderBo(List<DaDoctorAssistantVO> allOnDutyDoctorAssistantVoList) {
        // 根据onDutyDoctorAssistantVoList初始化正式/测试健管集合
        List<AllotDoctorAssistantBO> boList = initAllotDoctorAssistantBoList(allOnDutyDoctorAssistantVoList);
        List<AllotDoctorAssistantBO> formalBoList = new ArrayList<>(boList.size());
        List<AllotDoctorAssistantBO> testBoList = new ArrayList<>();
        boList.forEach(assistantBo -> {
            if (Objects.equals(WorkOrderTypeEnum.DOCTOR_ASSISTANT.getWorkOrderType(), assistantBo.getWorkOrderType())) {
                formalBoList.add(assistantBo);
            } else if (Objects.equals(WorkOrderTypeEnum.TEST_DOCTOR_ASSISTANT.getWorkOrderType(), assistantBo.getWorkOrderType())) {
                testBoList.add(assistantBo);
            }
        });
        AllotDoctorAssistantWorkOrderTypeBO formalBo = new AllotDoctorAssistantWorkOrderTypeBO();
        if (CollUtil.isEmpty(formalBoList)) {
            formalBo.setAllotEndFlag(Boolean.TRUE);
        } else {
            formalBo.setAllotEndFlag(Boolean.FALSE);
        }
        formalBo.setOnDutyDoctorAssistantList(formalBoList);

        AllotDoctorAssistantWorkOrderTypeBO testBo = new AllotDoctorAssistantWorkOrderTypeBO();
        if (CollUtil.isEmpty(testBoList)) {
            testBo.setAllotEndFlag(Boolean.TRUE);
        } else {
            testBo.setAllotEndFlag(Boolean.FALSE);
        }
        testBo.setOnDutyDoctorAssistantList(testBoList);

        AllotDoctorAssistantWorkOrderBO bo = new AllotDoctorAssistantWorkOrderBO();
        bo.setFormalAllotBo(formalBo);
        bo.setTestAllotBo(testBo);
        bo.setAllOnDutyDoctorAssistantList(boList);

        // 初始化医生助手工单缓冲池
        Map<String, List<AllotWorkOrderBO>> poolMap = initOnDutyDoctorAssistantBufferPoolMap(boList);
        bo.setOnDutyDoctorAssistantBufferPool(poolMap);
        formalBo.setAllotWorkOrderList(new ArrayList<>());
        testBo.setAllotWorkOrderList(new ArrayList<>());
        bo.setHavePreAllotWorkIdSet(new HashSet<>());
        bo.setQueryWorkOrderLimit(queryWorkOrderLimit);
        bo.setAllotEndFlag(Boolean.FALSE);
        formalBo.setWorkOrderBufferPoolThresholdValue(formalDoctorAssistantBufferPoolThresholdValue);
        testBo.setWorkOrderBufferPoolThresholdValue(testDoctorAssistantBufferPoolThresholdValue);

        // 第一次分配指针指向第一个健管
        formalBo.setAllotIndex(0);
        // 第一次分配指针指向第一个测试健管
        testBo.setAllotIndex(0);

        Set<Long> testUcDoctorIdSet = doctorListService.getWhiteUcDoctorIdListByType(DoctorAssistantTypeEnum.TEST_DOCTOR_ASSISTANT.getCode());
        bo.setTestUcDoctorIdSet(testUcDoctorIdSet);
        return bo;
    }

    private Map<String, List<AllotWorkOrderBO>> initOnDutyDoctorAssistantBufferPoolMap(List<AllotDoctorAssistantBO> boList) {
        Map<String, List<AllotWorkOrderBO>> map = new HashMap<>();
        for (AllotDoctorAssistantBO doctorAssistant : boList) {
            List<AllotWorkOrderBO> workOrderList = new ArrayList<>(formalDoctorAssistantBufferPoolThresholdValue);
            map.put(doctorAssistant.getErpId(), workOrderList);
        }
        return map;
    }

    @Override
    public void daWarningTip() {
        Boolean absent = redisTemplate.opsForValue().setIfAbsent("daWarningTip", "send", 5, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            return;
        }
        daWarningTipService.sendWarningTipByTask();
    }

    @Override
    public void daWarningNotAllotDeal() {
        WorkOrderInfoQueryReq request = new WorkOrderInfoQueryReq();
        request.setType(WorkOrderType.DA_FOLLOW.getCode());
        request.setState(WorkOrderStateTypeEnum.TO_BE_ALLOCATE.getCode());
        request.setUnAllocatedFlag(2);
        log.info("开始调用中台工单分页接口:{}", JSONObject.toJSONString(request));
        cn.strong.common.base.Result<cn.strong.common.base.Page<WorkOrderInfoRespDto>> response;
        if (pgQueryAndExportSwitch) {
            log.info("getWorkOrderPageList数据查询queryPostGrePage");
            response = workOrderCenterFeignClient.queryPostGrePage(request);
        } else {
            log.info("getWorkOrderPageList数据查询workOrderQueryPage");
            response = workOrderCenterFeignClient.workOrderQueryPage(request);
        }
        List<WorkOrderInfoRespDto> list = response.getData().getDataList();
        if (CollUtil.isEmpty(list)) {
            log.info("暂无数据，处理结束");
            return;
        }

        List<DaWarningTipEntity> entityList = buildDaWarningList(list);
        daWarningTipService.saveBatch(entityList);
    }

    private List<DaWarningTipEntity> buildDaWarningList(List<WorkOrderInfoRespDto> list) {
        List<DaWarningTipEntity> entityList = new ArrayList<>(list.size());
        for (WorkOrderInfoRespDto dto : list) {
            DaWarningTipEntity entity = new DaWarningTipEntity();
            entity.setWarningBusinessId(dto.getId());
            entity.setWarningHeader(WorkOrderBusinessTypeEnum.getNameByCode(dto.getBusinessType()));
            entity.setWarningType(DaWarningTipConstant.WARNING_TYPE_NOT_ALLOCATE);
            entity.setWarningContent(DaWarningTipConstant.WORKORDER_NOT_ALLOT_WARNING);
            entityList.add(entity);
        }
        return entityList;
    }

    /**
     * 初始化AllotDoctorAssistantBoList
     * 按坐班时间排序
     * @param allOnDutyDoctorAssistantList
     * @return
     */
    private List<AllotDoctorAssistantBO> initAllotDoctorAssistantBoList(List<DaDoctorAssistantVO> allOnDutyDoctorAssistantList) {
        List<String> erpIdList = allOnDutyDoctorAssistantList.stream().map(DaDoctorAssistantVO::getErpId).collect(Collectors.toList());
        Map<String, Long> map = leTaoOrgCenterFeignPlus.mapByStaffSnList(erpIdList);
        List<AllotDoctorAssistantBO> boList = new ArrayList<>();
        if (CollUtil.isNotEmpty(map)) {
            for (DaDoctorAssistantVO vo : allOnDutyDoctorAssistantList) {
                AllotDoctorAssistantBO bo = new AllotDoctorAssistantBO();
                bo.setErpId(vo.getErpId());
                bo.setRealName(vo.getRealName());
                bo.setOnDutyDateTime(vo.getChangedAt());
                bo.setWorkOrderType(vo.getWorkOrderType());
                String erpId = vo.getErpId();
                Long letaoUserId = map.get(erpId);
                if (letaoUserId != null) {
                    bo.setCanPushPoolFlag(Boolean.TRUE);
                    bo.setLetaoUserId(letaoUserId);
                    boList.add(bo);
                }
            }
            boList = boList.stream().sorted(Comparator.comparing(AllotDoctorAssistantBO::getOnDutyDateTime)).collect(Collectors.toList());
            log.info("initAllotDoctorAssistantBoList 构建分配健管列表，按坐班时间排序：{}", boList);
        }
        return boList;
    }

    /**
     * @title 分配工单（责任链模式）
     * @description
     * 1.已处理未完成（患者回复）工单分配管理
     * 2.转交工单分配管理
     * 3.未处理未完成/未处理工单分配管理
     * 4.常规梯队工单分配管理
     * 5.已处理未完成（患者未回复）工单分配管理
     * @author liping
     * @create 2023/11/30
     * @version 1.0
     * @param[1] request
     */
    private void allotWorkOrder(AllotDoctorAssistantWorkOrderBO bo) {
        // 设置处理者之间的链路关系
        dealNotCompletePatientReplyAllotManager.setNextManager(transferAllotManager);
        transferAllotManager.setNextManager(notDealAndNotCompleteAllotManager);
        notDealAndNotCompleteAllotManager.setNextManager(commonAllotManager);
        commonAllotManager.setNextManager(dealNotCompletePatientNotReplyAllotManager);
        // 工单分配处理
        dealNotCompletePatientReplyAllotManager.handleAllot(bo);
    }

    @Override
    public void followupDateUnConfirmCreateEvent(LocalDate localDate) {
        List<CureReserveWorkOrderDTO> yesterdayUnconfirmedCureReserveList = cureFeignPlus.getUnconfirmedCureReservesByDate(localDate);
        log.info("根据入参获取待确认的预约单，yesterdayUnconfirmedCureReserveList：{}", yesterdayUnconfirmedCureReserveList);
        if (CollUtil.isEmpty(yesterdayUnconfirmedCureReserveList)) {
            log.info("没有待确认的预约单，定时任务结束");
            return;
        }
        for (CureReserveWorkOrderDTO dto: yesterdayUnconfirmedCureReserveList) {
            try {
                followupDateUnConfirmCreateEvent(dto);
            } catch (Exception e) {
                log.error("符合生成工单条件的预约单未生成工单，dto为：{}", dto);
            }
        }
        log.info("followupDateUnConfirmCreateEvent---end---->");
    }

    // 生成复诊预约未确认工单
    private void followupDateUnConfirmCreateEvent(CureReserveWorkOrderDTO cureReserveWorkOrderDTO) {
        if (!workOrderService.checkIsCreateWorkOrderByDate(cureReserveWorkOrderDTO.getUcDoctorId(), cureReserveWorkOrderDTO.getUcPatientId(), WorkOrderBusinessTypeEnum.FOLLOWUP_DATE_UN_CONFIRM.getCode(), cureReserveWorkOrderDTO.getCureReserveId())) {
            log.info("【已存在当日的复诊日期未确认工单】");
            return;
        }
        WorkOrderEventRequest request = new WorkOrderEventRequest();
        request.setEventName(WorkOrderEventConstant.FOLLOWUP_DATE_UNCONFIRM_CREATE_EVENT);
        FollowupDateDisagreeOrUnConfirmCreateMqMsg msg = new FollowupDateDisagreeOrUnConfirmCreateMqMsg();
        msg.setCureReserveId(cureReserveWorkOrderDTO.getCureReserveId());
        msg.setDoctorId(cureReserveWorkOrderDTO.getDoctorId());
        msg.setUcDoctorId(cureReserveWorkOrderDTO.getUcDoctorId());
        msg.setPatientId(cureReserveWorkOrderDTO.getPatientId());
        msg.setUcPatientId(cureReserveWorkOrderDTO.getUcPatientId());
        msg.setAccountType(cureReserveWorkOrderDTO.getAccountType());
        request.setRequest(cureReserveWorkOrderDTO);
        workOrderEventService.sendEventHandle(request);
    }

    @Override
    public void followupTrackCreateEvent(LocalDate localDate, List<Long> ucDoctorIds) {
        List<CureReserveWorkOrderDTO> yesterdayToConsultCureReserveList = cureFeignPlus.getToConsultCureReservesByDate(localDate);
        log.info("根据入参获取待就诊的预约单，yesterdayToConsultCureReserveList：{}", yesterdayToConsultCureReserveList);
        if (CollUtil.isEmpty(yesterdayToConsultCureReserveList)) {
            log.info("没有待就诊的预约单，定时任务结束");
            return;
        }
        // 如果入参 ucDoctorIds 不为空，则只保留匹配的医生预约单
        if (CollUtil.isNotEmpty(ucDoctorIds)) {
            yesterdayToConsultCureReserveList = yesterdayToConsultCureReserveList.stream()
                    .filter(item -> ucDoctorIds.contains(item.getUcDoctorId()))
                    .collect(Collectors.toList());
            log.info("根据ucDoctorIds过滤后的预约单数量：{}", yesterdayToConsultCureReserveList.size());
        }

        if (CollUtil.isEmpty(yesterdayToConsultCureReserveList)) {
            log.info("过滤后没有匹配医生的预约单，定时任务结束");
            return;
        }

        aiFollowupTaskPartition(yesterdayToConsultCureReserveList);
        log.info("followupTrackCreateEvent---end---->");
    }

    // 生成复诊跟踪智能体
    private void aiFollowupTaskPartition(List<CureReserveWorkOrderDTO> cureReserveWorkOrderDTOs) {
        int totalSize = cureReserveWorkOrderDTOs.size();
        int partitionCount = (int) Math.ceil((double) totalSize / aiFollowupTaskSize);

        for (int i = 0; i < partitionCount; i++) {
            int fromIndex = i * aiFollowupTaskSize;
            int toIndex = Math.min(fromIndex + aiFollowupTaskSize, totalSize);
            List<CureReserveWorkOrderDTO> partition = cureReserveWorkOrderDTOs.subList(fromIndex, toIndex);
            // 处理分组后的数据
            processPartition(partition, i * aiFollowupTaskSeconds, i);
        }
    }

    private void processPartition(List<CureReserveWorkOrderDTO> partition, Integer delaySeconds, Integer sendPartitionNum) {
        // 处理拆分后的每一份数据
        log.info("ai复诊跟踪数据拆分数据，共 {} 条", partition.size());
        AiFollowupTaskSendPartitionMqMsg sendPartitionMqMsg = new AiFollowupTaskSendPartitionMqMsg();
        sendPartitionMqMsg.setSendMessageMqMsgList(BeanUtil.copyToList(partition, AiFollowupTaskSceneResponse.class));
        sendPartitionMqMsg.setSendPartitionNum(sendPartitionNum);
        // 在这里实现实际的处理逻辑，发送消息到队列
        mqMessageHandler.sendSelfDefineDelayMsg(aiFollowupTaskMsgSendTopic, null, delaySeconds, sendPartitionMqMsg);
    }


    @Override
    public void effectivenessEvalCreateEvent() {
        // 查询前3天的用药周期，连表查询处方判定表，无效和不存在的生成疗效判定工单
        List<PatientMedicationSchedule> patientMedicationScheduleList = recomFeignPlus.getFutureNotJudgeSchedule();
        if (CollUtil.isEmpty(patientMedicationScheduleList)) {
            log.info("不存在符合条件的处方判定，疗效判定工单生成结束");
            return;
        }

        // 拼接疗效判定的随访数据
        Map<String, List<FollowupPlanBySerialNumsVO>> numsVOMap = buildFollowPlanBySerialNumToMap(patientMedicationScheduleList);

        // 生成工单
        for (PatientMedicationSchedule patientMedicationSchedule : patientMedicationScheduleList) {
            if (Objects.nonNull(numsVOMap)
                    && !CollectionUtils.isEmpty(numsVOMap.get(patientMedicationSchedule.getSerialNumber()))
                    && Objects.nonNull(numsVOMap.get(patientMedicationSchedule.getSerialNumber()).get(0))
                    && !CollectionUtils.isEmpty(numsVOMap.get(patientMedicationSchedule.getSerialNumber()).get(0).getFollowupPlanIds())
                    && Objects.nonNull(numsVOMap.get(patientMedicationSchedule.getSerialNumber()).get(0).getFollowupPlanIds().get(0))) {
                log.info("生成疗效判定工单：{}", patientMedicationSchedule);
                createEffectivenessEvalWorkOrder(patientMedicationSchedule, numsVOMap.get(patientMedicationSchedule.getSerialNumber()).get(0).getFollowupPlanIds().get(0));

            }
        }
    }

    private Map<String, List<FollowupPlanBySerialNumsVO>> buildFollowPlanBySerialNumToMap(List<PatientMedicationSchedule> patientMedicationScheduleList){
        List<String> serialNumberList = patientMedicationScheduleList.stream().map(PatientMedicationSchedule::getSerialNumber).collect(Collectors.toList());
        FollowupPlanBySerialNumsDTO dto = new FollowupPlanBySerialNumsDTO().setSerialNumbers(serialNumberList);
        List<FollowupPlanBySerialNumsVO> followupPlanBySerialNumsVOList = followFeignPlus.getPlanIdsBySerialNumbers(dto);
        return followupPlanBySerialNumsVOList.stream().collect(Collectors.groupingBy(FollowupPlanBySerialNumsVO::getSerialNumber));
    }

    private void createEffectivenessEvalWorkOrder(PatientMedicationSchedule patientMedicationSchedule, Long followUpPlanId) {
        WorkOrderEventRequest workOrderEventRequest = new WorkOrderEventRequest();
        workOrderEventRequest.setEventName(WorkOrderEventConstant.EFFECTIVENESS_EVAL_CREATE_EVENT);
        EffectivenessEvalCreateMqMsg msg = new EffectivenessEvalCreateMqMsg();
        msg.setUcPatientId(patientMedicationSchedule.getUcPatientId());
        msg.setUcDoctorId(patientMedicationSchedule.getUcDoctorId());
        msg.setPatientMedicationScheduleId(String.valueOf(patientMedicationSchedule.getId()));
        msg.setPrescriptionId(patientMedicationSchedule.getPrescriptionId());
        msg.setRecommendSerialNumber(patientMedicationSchedule.getSerialNumber());
        msg.setFollowUpPlanId(followUpPlanId);
        workOrderEventRequest.setRequest(msg);
        workOrderEventService.sendEventHandle(workOrderEventRequest);
    }


    @Override
    public void effectiveScanCodeCreateEvent(LocalDate localDate) {
        List<CureReserveWorkOrderDTO> yesterdayContactedCureReserveList = cureFeignPlus.getContactedCureReservesByDate(localDate);
        log.info("根据入参获取已完成的预约单，yesterdayContactedCureReserveList：{}", yesterdayContactedCureReserveList);
        if (CollUtil.isEmpty(yesterdayContactedCureReserveList)) {
            log.info("没有已完成的预约单，定时任务结束");
            return;
        }
        for (CureReserveWorkOrderDTO dto: yesterdayContactedCureReserveList) {
            try {
                effectiveScanCodeCreateEvent(dto);
            } catch (Exception e) {
                log.error("符合生成工单条件的预约单未生成工单，dto为：{}", dto);
            }
        }
        log.info("effectiveScanCodeCreateEvent---end---->");
    }

    private void effectiveScanCodeCreateEvent(CureReserveWorkOrderDTO cureReserveWorkOrderDTO) {
        if (Boolean.FALSE.equals(workOrderService.checkIsCreateEffectiveScanCodeWorkOrder(cureReserveWorkOrderDTO.getUcDoctorId()))) {
            log.info("非模式二医生，不生成有效扫码工单");
            return;
        }

        LocalDate localDate = LocalDate.now();
        Date from = DateUtil.getLocalDateDayStartConvertToDate(localDate);
        Date to = DateUtil.getLocalDateDayEndConvertToDate(localDate);

        // 查询是否存在扫码信息
        EffectiveScanQueryRequest effectiveScanQueryRequest = new EffectiveScanQueryRequest();
        effectiveScanQueryRequest.setUcDoctorId(cureReserveWorkOrderDTO.getUcDoctorId());
        effectiveScanQueryRequest.setUcPatientId(cureReserveWorkOrderDTO.getUcPatientId());
        effectiveScanQueryRequest.setFrom(from);
        effectiveScanQueryRequest.setTo(to);
        Boolean existScanFlag = CollUtil.isNotEmpty(financeFeignPlus.existScanRecord(effectiveScanQueryRequest));

        // 查询补充诊疗记录信息
        PatientDiseaseRequest patientDiseaseRequest = new PatientDiseaseRequest();
        patientDiseaseRequest.setUcDoctorId(cureReserveWorkOrderDTO.getUcDoctorId());
        patientDiseaseRequest.setUcPatientId(cureReserveWorkOrderDTO.getUcPatientId());
        patientDiseaseRequest.setCreateAtFrom(from);
        patientDiseaseRequest.setCreateAtTo(to);
        Boolean existPatientDiseaseFlag = CollUtil.isNotEmpty(emrRemotePlus.selectByPatientDiseaseRequestV2(patientDiseaseRequest));

        if (Boolean.TRUE.equals(existScanFlag) && Boolean.FALSE.equals(existPatientDiseaseFlag)) {
            log.info("存在扫码不存在诊疗记录，生成有效扫码工单：{}", cureReserveWorkOrderDTO);
            createEffectiveScanCodeWorkOrder(cureReserveWorkOrderDTO);
        }

        if (Boolean.TRUE.equals(existPatientDiseaseFlag) && Boolean.FALSE.equals(existScanFlag)) {
            log.info("存在诊疗记录不存在扫码，生成有效扫码工单：{}", cureReserveWorkOrderDTO);
            createEffectiveScanCodeWorkOrder(cureReserveWorkOrderDTO);
        }
    }

    private void createEffectiveScanCodeWorkOrder(CureReserveWorkOrderDTO cureReserveWorkOrderDTO) {
        WorkOrderEventRequest request = new WorkOrderEventRequest();
        request.setEventName(WorkOrderEventConstant.EFFECTIVE_SCAN_CODE_CREATE_EVENT);
        EffectiveScanCodeCreateMqMsg msg = new EffectiveScanCodeCreateMqMsg();
        msg.setCureReserveId(cureReserveWorkOrderDTO.getCureReserveId());
        msg.setDoctorId(cureReserveWorkOrderDTO.getDoctorId());
        msg.setUcDoctorId(cureReserveWorkOrderDTO.getUcDoctorId());
        msg.setPatientId(cureReserveWorkOrderDTO.getPatientId());
        msg.setUcPatientId(cureReserveWorkOrderDTO.getUcPatientId());
        request.setRequest(cureReserveWorkOrderDTO);
        workOrderEventService.sendEventHandle(request);
    }

    @Override
    public void invalidWorkOrder() {
        log.info("失效时间配置为：{}", invalidTimeConfigure);
        if (CollUtil.isEmpty(invalidTimeConfigure)) {
            log.info("失效时间配置为空，不做处理");
            return;
        }

        for (String invalidTimeStr : invalidTimeConfigure.keySet()) {
            List<String> workOrderTypeStrList = invalidTimeConfigure.get(invalidTimeStr);
            log.info("invalidTimeStr为：{}，workOrderTypeStrList为：{}", invalidTimeStr, workOrderTypeStrList);
            if (CollUtil.isEmpty(workOrderTypeStrList)) {
                continue;
            }
            Set<Integer> workOrderTypeSet = workOrderTypeStrList.stream().map(Integer::parseInt).collect(Collectors.toSet());
            int invalidTime = Integer.parseInt(invalidTimeStr);
            List<WorkOrderInfoResp> needInvalidWorkOrderList = getNeedInvalidWorkOrderList(workOrderTypeSet, invalidTime);
            if (CollUtil.isEmpty(needInvalidWorkOrderList)) {
                log.info("当前配置时间：{}，工单类型：{} 没有需要失效的工单", invalidTimeStr, workOrderTypeStrList);
                continue;
            }

            BizInvalidReq invalidReq = new BizInvalidReq();
            invalidReq.setEventName(WorkOrderEventConst.BIZ_INVALID_EVENT);
            invalidReq.setEventType(WorkOrderEventType.OVERTIME_INVALID_EVENT.getCode());
            invalidReq.setSecondState(SecondStateEnum.OVERTIME_INVALID.getCode());
            invalidReq.setWhiteStates(Collections.singleton(WorkOrderState.TO_BE_ALLOCATE.getCode()));
            List<InvalidDTO> invalidList = needInvalidWorkOrderList.stream().map(resp -> {
                InvalidDTO dto = new InvalidDTO();
                dto.setWorkOrderId(resp.getId());
                return dto;
            }).collect(Collectors.toList());
            invalidWorkOrder(invalidReq, invalidList);
        }
        log.info("invalidWorkOrder 定时任务执行结束");
    }

    @Override
    public void supplementMedicalRecordCreateEvent(LocalDate localDate) {
        UserSearchRequest userSearchRequest = buildUserSearchRequest(localDate);
        List<UserScanResponse> scanResponseList = fetchScanList(userSearchRequest);
        if (CollUtil.isEmpty(scanResponseList)) {
            log.info("不存在扫码信息，supplementMedicalRecordCreateEvent结束");
            return;
        }

        Set<String> unionIdSet = extractUnionIds(scanResponseList);
        List<PatientVO> patientList = fetchPatientsByUnionIds(unionIdSet);
        Set<String> patientDoctorIdSet = generatePatientDoctorIdSet(patientList, scanResponseList);

        Set<String> existingUserPairs = generateExistingUser(patientDoctorIdSet);
        Set<Long> ucPatientIdSet = extractUcPatientIds(patientList);
        existingUserPairs.addAll(fetchExistingCureReserve(ucPatientIdSet));
        existingUserPairs.addAll(fetchExistingRecom(ucPatientIdSet, localDate));
        existingUserPairs.addAll(fetchExistingPatientDisease(ucPatientIdSet, localDate));

        patientDoctorIdSet.removeAll(existingUserPairs);
        if (CollUtil.isEmpty(patientDoctorIdSet)) {
            log.info("不存在需要生成补充诊疗记录工单的医患");
            return;
        }

        for (String userPair : patientDoctorIdSet) {
            try {
                createAndSendWorkOrder(userPair);
            } catch (Exception e) {
                log.error("健管补充诊疗记录工单创建失败", e);
            }
        }
    }

    private Set<String> generateExistingUser(Set<String> patientDoctorIdSet) {
        List<SendWorkOrderRequest> requests = Lists.newArrayList();
        patientDoctorIdSet.forEach(patientDoctorId -> {
            List<String> split = CharSequenceUtil.split(patientDoctorId, StrUtil.DASHED);
            SendWorkOrderRequest sendWorkOrderRequest = new SendWorkOrderRequest();
            sendWorkOrderRequest.setUcPatientId(Long.valueOf(split.get(0)));
            sendWorkOrderRequest.setUcDoctorId(Long.valueOf(split.get(1)));
            sendWorkOrderRequest.setDateInterval(0);
            requests.add(sendWorkOrderRequest);
        });

        Map<String, Boolean> resultMap = patientFeignPlus.canSendSupplementMedicalRecordWorkOrderOrNotPartition(requests);

        Set<String> existUser = Sets.newHashSet();

        resultMap.keySet().forEach(key -> {
            if (Boolean.FALSE.equals(resultMap.get(key))) {
                existUser.add(key);
            }
        });
        return existUser;
    }

    private UserSearchRequest buildUserSearchRequest(LocalDate date) {
        UserSearchRequest request = new UserSearchRequest();
        request.setStarTime(DateUtil.getLocalDateDayStartConvertToDate(date));
        request.setEndTime(DateUtil.getLocalDateDayEndConvertToDate(date));
        request.setInviterAccountType(UserScanConstant.INVITER_ACCOUNT_TYPE_PATIENT);
        request.setUserSourceList(Arrays.asList(UserScanConstant.USER_SOURCE_DOCTOR, UserScanConstant.USER_SOURCE_BD));
        return request;
    }

    private List<UserScanResponse> fetchScanList(UserSearchRequest request) {
        return userFeignPlus.getScanListByRequest(request);
    }

    private Set<String> extractUnionIds(List<UserScanResponse> scanResponseList) {
        return scanResponseList.stream().map(UserScanResponse::getInviteeUnionId).collect(Collectors.toSet());
    }

    private List<PatientVO> fetchPatientsByUnionIds(Set<String> unionIdSet) {
        return patientFeignPlus.selectByUnionIds(new ArrayList<>(unionIdSet));
    }

    private Set<String> generatePatientDoctorIdSet(List<PatientVO> patientList, List<UserScanResponse> scanResponseList) {
        Set<String> set = new HashSet<>();
        for (UserScanResponse response : scanResponseList) {
            PatientVO vo = findPatientByUnionId(patientList, response.getInviteeUnionId());
            if (vo != null) {
                set.add(vo.getUcUserId() + StringPool.DASH + response.getInviterId());
            }
        }
        return set;
    }

    private PatientVO findPatientByUnionId(List<PatientVO> patientList, String unionId) {
        return patientList.stream().filter(patient -> Objects.equals(patient.getUnionId(), unionId)).findFirst().orElse(null);
    }

    private Set<String> fetchExistingCureReserve(Set<Long> ucPatientIdSet) {
        List<CureReserveWorkOrderDTO> orders = cureFeignPlus.getYesterdayCureReserves(ucPatientIdSet);
        return extractUserPairs(orders);
    }

    private Set<String> fetchExistingRecom(Set<Long> ucPatientIdSet, LocalDate date) {
        List<MedicationRecommendDTO> prescriptions = recomFeignPlus.getRecomDTOByRequest(buildRecomQueryRequest(ucPatientIdSet, date));
        return extractUserPairs(prescriptions);
    }

    private Set<String> fetchExistingPatientDisease(Set<Long> ucPatientIdSet, LocalDate date) {
        List<PatientDiseaseDTO> diseases = emrRemotePlus.selectByPatientDiseaseRequestV2(buildPatientDiseaseRequest(ucPatientIdSet, date));
        return extractUserPairs(diseases);
    }

    private Set<Long> extractUcPatientIds(List<PatientVO> patientList) {
        return patientList.stream().map(PatientVO::getUcUserId).collect(Collectors.toSet());
    }

    private Set<String> extractUserPairs(List<?> list) {
        return list.stream().map(object -> {
            if (object instanceof CureReserveWorkOrderDTO) {
                CureReserveWorkOrderDTO order = (CureReserveWorkOrderDTO) object;
                return order.getUcPatientId() + StringPool.DASH + order.getUcDoctorId();
            } else if (object instanceof MedicationRecommendDTO) {
                MedicationRecommendDTO prescription = (MedicationRecommendDTO) object;
                return prescription.getUcPatientId() + StringPool.DASH + prescription.getUcDoctorId();
            } else if (object instanceof PatientDiseaseDTO) {
                PatientDiseaseDTO disease = (PatientDiseaseDTO) object;
                return disease.getUcPatientId() + StringPool.DASH + disease.getUcDoctorId();
            }
            return null;
        }).filter(Objects::nonNull).collect(Collectors.toSet());
    }

    private RecomQueryRequest buildRecomQueryRequest(Set<Long> ucPatientIdSet, LocalDate date) {
        RecomQueryRequest request = new RecomQueryRequest();
        request.setUcPatientIdList(new ArrayList<>(ucPatientIdSet));
        request.setTimeFrom(LocalDateTime.of(date, LocalTime.MIN));
        request.setTimeTo(LocalDateTime.of(date, LocalTime.MAX));
        return request;
    }

    private PatientDiseaseRequest buildPatientDiseaseRequest(Set<Long> ucPatientIdSet, LocalDate date) {
        PatientDiseaseRequest request = new PatientDiseaseRequest();
        request.setUcPatientIdList(new ArrayList<>(ucPatientIdSet));
        request.setCreateAtFrom(DateUtil.localDateTimeConvertToDate(LocalDateTime.of(date, LocalTime.MIN)));
        request.setCreateAtTo(DateUtil.localDateTimeConvertToDate(LocalDateTime.of(date, LocalTime.MAX)));
        return request;
    }

    private void createAndSendWorkOrder(String userPair) {
        String[] userIds = userPair.split(StringPool.DASH);
        String patientUcUserId = userIds[0];
        String doctorUcUserId = userIds[1];
        WorkOrderEventRequest request = new WorkOrderEventRequest();
        request.setEventName(WorkOrderEventConstant.SUPPLEMENT_MEDICAL_RECORD_DA_CREATE_EVENT);
        CommonCreateWorkOrderMqMsg msg = new CommonCreateWorkOrderMqMsg();
        msg.setUcDoctorId(Long.valueOf(doctorUcUserId));
        msg.setUcPatientId(Long.valueOf(patientUcUserId));
        request.setRequest(msg);
        if (testSwitch) {
            if (testUcPatientIdList.contains(Long.valueOf(patientUcUserId))) {
                workOrderEventService.sendEventHandle(request);
            }
        } else {
            workOrderEventService.sendEventHandle(request);
        }
    }

    private void invalidWorkOrder(BizInvalidReq invalidReq, List<InvalidDTO> invalidList) {
        if (CollUtil.isEmpty(invalidList)) {
            log.info("传入invalidList为空，没有需要失效的工单");
            return;
        }
        List<List<InvalidDTO>> lists = Lists.partition(invalidList, invalidMaxSize);
        lists.forEach(list -> {
            invalidReq.setRequestId(IdWorker.getId());
            invalidReq.setInvalidList(list);
            invalidReq.setContent(buildWorkOrderContent());
            log.info("调用超时失效工单请求参数 invalidReq:{}", JSON.toJSONString(invalidReq));
            JSONObject jsonObject = workOrderCenterFeignClient.sendEventHandle((JSONObject) JSONObject.toJSON(invalidReq));
            log.info("调用超时失效工单返回参数 jsonObject:{}", jsonObject);
        });
    }

    private List<WorkOrderInfoResp> getNeedInvalidWorkOrderList(Set<Integer> workOrderTypeSet, Integer defaultInvalidTime) {
        QueryWorkOrderListReq req = new QueryWorkOrderListReq();
        req.setState(WorkOrderStateTypeEnum.TO_BE_ALLOCATE.getCode());
        req.setTransferFlag(WorkOrderConstant.NO_TRANSFER);
        req.setBusinessTypes(workOrderTypeSet);
        req.setCreatedOnFrom(DateUtil.dateFormatter(defaultMinDateTimeStr));
        req.setCreatedOnTo(LocalDateTime.now().minusMinutes(defaultInvalidTime));
        req.setBelongUserId(WorkOrderConstant.NO_BELONG_USER_ID);
        log.info("查询需要失效的工单list入参为：{}", req);
        return workOrderCenterFeignPlus.queryList(req);
    }

    private WorkOrderContent buildWorkOrderContent() {
        WorkOrderContent content = new WorkOrderContent();
        content.setOperateTime(new Date());
        content.setOperateAccount(WorkOrderConstant.SYSTEM_OPERATE_ACCOUNT);
        content.setOperateAction(OperateActionEnum.OVERTIME_INVALID.getCode());
        content.setProcessorName(WorkOrderConstant.NO_PROCESSOR_NAME);
        content.setDetail(WorkOrderConstant.OVERTIME_INVALID);
        return content;
    }

    // 判断是否为测试医生（需要根据实际业务逻辑实现）
    private boolean isTestDoctor(Long ucDoctorId) {
        // 这里根据实际业务逻辑判断doctorId是否为测试医生
        // 例如：doctorId以特定前缀开头，或者在测试医生列表中
        return ucDoctorId != null ;
    }

    // 获取下一个分配的健管
    private DaDoctorAssistantVO getNextAssistant(LinkedHashMap<Long, DaShiftStatusLog> shiftStatusLogMap,
                                                 Map<Long, DaDoctorAssistantVO> userIdToVOMap,
                                                 List<String> allocatedErpSnList, Long latestBelongShiftId, Long ucDoctorId, Long ucPatientId) {
        if (shiftStatusLogMap.isEmpty()) {
            return null;
        }
        // 如果已经分配到最后一条记录，重置为0
        if (Lists.newArrayList(shiftStatusLogMap.values()).get(shiftStatusLogMap.values().size() - 1).getId() <= latestBelongShiftId) {
            latestBelongShiftId = 0L;
        }

        DaDoctorAssistantVO assistantVO = null;
        while (assistantVO == null) {
            for (Map.Entry<Long, DaShiftStatusLog> entry : shiftStatusLogMap.entrySet()) {
                if (entry.getKey() > latestBelongShiftId) {
                    latestBelongShiftId = entry.getValue().getId();
                    Long userId = entry.getValue().getUcUserId();
                    DaDoctorAssistantVO candidate = userIdToVOMap.get(userId);
                    if (candidate != null) {
                        // 检查该健管是否已经被分配过工单
                        if (allocatedErpSnList.remove(candidate.getErpId())) {
                            // 如果已经被分配过，继续找下一个
                            if (Lists.newArrayList(shiftStatusLogMap.values()).get(shiftStatusLogMap.values().size() - 1).getId() <= latestBelongShiftId) {
                                latestBelongShiftId = 0L;
                            }
                        } else {
                            assistantVO = candidate;
                            break;
                        }
                    } else {
                        return null;
                    }
                }
            }
            // 如果遍历完所有健管都没找到，重置并重新开始
            if (assistantVO == null && latestBelongShiftId != 0L) {
                latestBelongShiftId = 0L;
            } else {
                break;
            }
        }
        log.info("获取当前工单顺序分配的健管为：{},latestBelongShiftId:{}", JSON.toJSONString(assistantVO), latestBelongShiftId);
        return assistantVO;
    }

    // 根据用户ID获取shiftId
    private Long getShiftIdByUserId(Long userId, LinkedHashMap<Long, DaShiftStatusLog> shiftStatusLogMap) {
        for (Map.Entry<Long, DaShiftStatusLog> entry : shiftStatusLogMap.entrySet()) {
            if (entry.getValue().getUcUserId().equals(userId)) {
                return entry.getKey();
            }
        }
        return 0L;
    }

}
