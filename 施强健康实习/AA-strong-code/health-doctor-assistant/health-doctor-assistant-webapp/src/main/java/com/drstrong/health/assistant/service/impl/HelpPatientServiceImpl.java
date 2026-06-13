package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.strong.letao.work.order.constants.OperateActionEnum;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.query.QueryWorkOrderListReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderProcessingLogRespDto;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderInfoResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.assistant.bo.*;
import com.drstrong.health.assistant.constant.DoctorAssistantConstant;
import com.drstrong.health.assistant.constant.MsgContentConstant;
import com.drstrong.health.assistant.constants.HelpPatientStartConsultConstant;
import com.drstrong.health.assistant.constants.SatisfactionEvaluationConstant;
import com.drstrong.health.assistant.constants.ScheduleConstant;
import com.drstrong.health.assistant.constants.WorkOrderConstant;
import com.drstrong.health.assistant.entity.*;
import com.drstrong.health.assistant.enums.BizCodeEnum;
import com.drstrong.health.assistant.enums.EvaluateResultEnum;
import com.drstrong.health.assistant.exception.DoctorAssistantException;
import com.drstrong.health.assistant.feign.*;
import com.drstrong.health.assistant.feign.pro.*;
import com.drstrong.health.assistant.feign.ICureFeignClient;
import com.drstrong.health.assistant.feign.IEmrFeignClient;
import com.drstrong.health.assistant.feign.IFollowFeignClient;
import com.drstrong.health.assistant.feign.IWorkOrderCenterFeignClient;
import com.drstrong.health.assistant.handler.PatientBacklogHandler;
import com.drstrong.health.assistant.model.dto.CureReserveWorkOrderDTO;
import com.drstrong.health.assistant.model.dto.DiseaseMessageDTO;
import com.drstrong.health.assistant.model.dto.FollowupFeedbackPlanSendDTO;
import com.drstrong.health.assistant.model.request.*;
import com.drstrong.health.assistant.model.request.eventTrace.PatientGuideTraceEvent;
import com.drstrong.health.assistant.model.response.DiseaseVO;
import com.drstrong.health.assistant.model.response.FollowupCardCheckChetVO;
import com.drstrong.health.assistant.model.response.GuideDoctorDetailVO;
import com.drstrong.health.assistant.mq.handler.ImMessageHandler;
import com.drstrong.health.assistant.mq.handler.MqMessageHandler;
import com.drstrong.health.assistant.mq.service.Impl.WorkOrderEventParent;
import com.drstrong.health.assistant.remote.ImRemotePlus;
import com.drstrong.health.assistant.service.*;
import com.drstrong.health.assistant.service.eventtrace.PatientGuideTraceEventRecordFactory;
import com.drstrong.health.assistant.strategy.FeedbackResult.FeedbackResultContext;
import com.drstrong.health.assistant.util.JacksonUtils;
import com.drstrong.health.common.constant.CureReserveConstant;
import com.drstrong.health.common.constant.FollowUpConstant;
import com.drstrong.health.common.constant.HealthLogConstant;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.followup.FollowUpPlanCardDetailVO;
import com.drstrong.health.common.followup.FollowUpPlanCardUpdateVO;
import com.drstrong.health.common.im.DoctorCardMessage;
import com.drstrong.health.common.im.EfficacyTrackingMessage;
import com.drstrong.health.common.im.SatisfactionEvaluationMessage;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.*;
import com.drstrong.health.common.request.ImChatRecordRequest;
import com.drstrong.health.common.request.im.ImMsgReadRequest;
import com.drstrong.health.common.request.prescription.DetermineEffectivenessReq;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.TemplateMessageVO;
import com.drstrong.health.common.vo.cure.ConsultChargeGlobalVO;
import com.drstrong.health.eventtrace.enums.InterfaceTypeEnum;
import com.drstrong.health.eventtrace.remote.api.EventTraceSDK;
import com.drstrong.health.finance.model.enums.calculate.CalculateTypeEnum;
import com.drstrong.health.finance.model.request.calculate.CalculateTriggerRequest;
import com.drstrong.health.finance.remote.api.CalculateApi;
import com.drstrong.health.followup.enums.FlowCardTypeEnum;
import com.drstrong.health.followup.enums.FollowUpCardTypeEnum;
import com.drstrong.health.followup.model.request.BindFollowUpAssociationRequest;
import com.drstrong.health.common.followup.UpdateFollowupResultDTO;
import com.drstrong.health.followup.remote.api.FollowupServiceApi;
import com.drstrong.health.followup.remote.domain.dto.FollowPlanCardDTO;
import com.drstrong.health.followup.remote.domain.dto.FollowupPlanCardQueryDTO;
import com.drstrong.health.followup.remote.domain.dto.UpdateFollowUpPlansFlowDTO;
import com.drstrong.health.followup.remote.domain.vo.FollowUpPlanDetailVO;
import com.drstrong.health.followup.remote.domain.vo.FollowUpPlanFlowVO;
import com.drstrong.health.common.followup.FollowupContentInfo;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.*;
import com.drstrong.health.imapi.domain.model.GuideResultChatSummary;
import com.drstrong.health.imapi.domain.vo.*;
import com.drstrong.health.log.vo.HealthLogPageQueryVO;
import com.drstrong.health.log.vo.HealthLogQueryVO;
import com.drstrong.health.log.vo.HealthLogVO;
import com.drstrong.health.postsale.model.response.PostSaleOrderDetailVO;
import com.drstrong.health.order.model.old.MedicationRecom;
import com.drstrong.health.third.party.model.followup.request.HospitalFollowupPlanCardRequest;
import com.drstrong.health.third.party.model.followup.response.HospitalFollowupWorkOrderResponse;
import com.drstrong.health.user.api.*;
import com.drstrong.health.user.dto.DoctorInfosDTO;
import com.drstrong.health.user.dto.PatientFollowupSevenDayQueryDTO;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.DoctorHelperInfoVO;
import com.drstrong.health.user.vo.DoctorInfoVO;
import com.drstrong.health.user.vo.activity.PatientFollowupSevenDayQueryVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import com.drstrong.health.user.vo.remark.DoctorRemarkVO;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author liping
 * @since 2022/6/8
 */
@Service
@Slf4j
public class HelpPatientServiceImpl implements IHelpPatientService {

    @Value("${health.default.daHeadUrl}")
    private String defaultDaHeadUrl;

    @Value("${doctor.img-url.prefix}")
    private String doctorHeadUrlPrefix;

    @Value("${rocketmq.doctor.assistant.topic}")
    private String topIdDoctorAssistantWorkOrder;

    @Value("${rocketmq.doctor.assistant.followingCreate.tag}")
    private String gIdWorkOrderFollowingCreateEvent;

    @Value("${rocketmq.doctor.assistant.newFollowingCreate.tag}")
    private String gIdWorkOrderNewFollowingCreateEvent;

    @Value("${rocketmq.doctor.assistant.followingFeedbackCreate.tag}")
    private String gIdWorkOrderFollowingFeedbackCreateEvent;

    @Value("${work.order.followingCreate.badResult.delay.time}")
    private Integer followingCreateBadResultDelayTime;

    @Value("${work.order.followingCreate.delay.time}")
    private Integer followingCreateDelayTime;

    @Value("${work.order.followingCreate.planA:180}")
    private Integer followingCreatePlanA;

    @Value("${work.order.followingCreate.planB:4320}")
    private Integer followingCreatePlanB;

    @Value("${ChatRecordPerformanceRole.notMsgTypeList:-1}")
    private List<Integer> notMsgTypeList;

    @Value("${check.followup.plan.card.chat:false}")
    private boolean checkCardBoolean;

    @Value("${doctor.assistant.plan.card.if.send.limit:true}")
    private boolean ifSendLimit;

    @Value("${doctor.assistant.plan.card.send.limit.time:30}")
    private Integer sendLimitTime;

    @Value("${rocketmq.doctor.assistant.plan.card.send.topic}")
    private String planCardSendTopic;

    @Value("${rocketmq.doctor.assistant.plan.card.send.follow.feedback.topic}")
    private String sendFollowFeedbackTopic;

    @Value("${rocketmq.doctor.assistant.plan.card.send.seconds:60}")
    private Integer planCardSendSeconds;

    @Value("${doctor.assistant.plan.card.send.limit.minutes.size:500}")
    private Integer cardSendLimitSize;

    @Value("${doctor.assistant.plan.card.send.add.time:3}")
    private Integer cardSendAddTime;

    @Value("${doctor.assistant.plan.card.send.limit.latest.time:22}")
    private Integer cardSendLatestTime;

    @Value("${doctor.assistant.plan.card.send.limit.tomorrow.time:8}")
    private Integer cardSendTomorrowTime;

    @Value("${rocketmq.doctor.assistant.plan.card.send.partition.num.key.minute:5}")
    private Integer sendPartitionNumKey;

    @Value("${doctor.assistant.satisfaction.evaluation.redis.key.seconds:3}")
    private Integer satisfactionEvaluationRedisKey;

    @Value("${doctor.assistant.before.plan.card.day:7}")
    private Integer beforePlanCardDay;

    @Value("${doctor.assistant.after.plan.card.day:7}")
    private Integer afterPlanCardDay;


    @Autowired
    private ImMessageHandler imMessageHandler;

    @Autowired
    private IEmrFeignClient emrFeignClient;

    @Autowired
    private ICureFeignClient cureFeignClient;

    @Autowired
    private ImServiceApi imServiceApi;

    @Resource
    private ImRemotePlus impRemotePlus;

    @Resource
    private DoctorFacade doctorFacade;

    @Autowired
    private DaDoctorAssistantFacade daDoctorAssistantFacade;

    @Resource
    private UserFeignPlus userFeignPlus;

    @Resource
    private LogFeignPlus logFeignPlus;

    @Autowired
    private UcUserFacade ucUserFacade;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private FollowupServiceApi followupServiceApi;

    @Autowired
    private IDaSatisfactionEvaluationService evaluationService;

    @Autowired
    private WorkOrderEventParent workOrderEventParent;

    @Autowired
    private MqMessageHandler mqMessageHandler;

    @Resource
    private CureFeignPlus cureFeignPlus;

    @Resource
    private RemarkInfoFacade remarkInfoFacade;

    @Autowired
    private DrDepartmentFacade drDepartmentFacade;

    @Resource
    private PatientFeignPlus patientFeignPlus;

    @Resource
    private WorkOrderCenterFeignPlus workOrderCenterFeignPlus;

    @Autowired
    private IFollowFeignClient followFeignClient;

    @Resource
    private ImFeignPro imFeignPro;

    @Autowired
    private DaEvaluationWorkOrderService daEvaluationWorkOrderService;

    @Autowired
    private IEffectiveWorkService effectiveWorkService;

    @Autowired
    private IWorkOrderCenterFeignClient workOrderCenterFeignClient;
    @Resource
    private CalculateApi calculateApi;

    @Autowired
    private FollowUpCardFeignPlus followUpCardFeignPlus;

    @Resource
    private RecomFeignPlus recomFeignPlus;

    @Resource
    private MallOrdePostSalePlus mallOrdePostSalePlus;

    @Resource
    private FeedbackResultContext feedbackResultContext;

    @Resource
    private DoctorFeignPlus doctorFeignPlus;

    @Resource
    private IMedicalGuideRecordService medicalGuideRecordService;

    @Resource
    private EventTraceSDK eventTraceSDK;

    @Resource
    private ThirdPartyClientPlus thirdPartyClientPlus;

    @Resource
    private PatientBacklogHandler patientBacklogHandler;

    @Value("${postsale.query.count:300}")
    private Integer batchCount;

    @Value("${recommend.doctor.popWindows.config:true}")
    private Boolean recommendDoctorPopWindowsConfig;

    @Value("${doctor.assistant.patient.follow.status:0,1}")
    private String patientFollowStatus;

    @Value("${doctor.assistant.hospital.followup.status:0,1,2}")
    private String hospitalFollowupStatusList;

    private List<Integer> msgTypeList = Arrays.asList(MsgTypeEnum.TXT.getBusinessType(),
            MsgTypeEnum.IMG.getBusinessType(),
            MsgTypeEnum.VIDEO.getBusinessType(),
            MsgTypeEnum.AUDIO.getBusinessType()
    );

    @Override
    public Boolean getPopWindowsConfig() {
        return recommendDoctorPopWindowsConfig;
    }

    @Override
    public Result<Void> startConsult(HelpPatientStartConsultRequest request) {
        String groupId = request.getGroupId();
        Long ucDoctorId = request.getUcDoctorId();
        Long ucPatientId = request.getUcPatientId();

        if (existConsult(ucDoctorId, ucPatientId)) {
            return Result.failed("已存在问诊");
        }

        if (Objects.equals(request.getIsSendRecord(), HelpPatientStartConsultConstant.NOT_SEND_RECORD)) {
            request.setPatientDiseaseId("0");
        } else {
            ResponseVO<DiseaseVO> responseVO = emrFeignClient.getRecordDetail(request.getPatientDiseaseId());
            DiseaseVO disease = responseVO.getData().get(0);
            Integer patientPermission = disease.getPatientPermission();
            Ensure.that(Objects.isNull(patientPermission) || patientPermission == 1).isTrue().orThrowBusinessException(BizCodeEnum.CASE_PATIENT_PERMISSIONS_DENIED);
        }

        if (Objects.equals(groupId, HelpPatientStartConsultConstant.DEFAULT_GROUPID)) {
            //根据医生和患者id查询群组id
            CommonResponse<String> response = imServiceApi.getGroupIdByOwnerAndPatientId(ucDoctorId, ucPatientId);
            groupId = response.getData();
            if (StringUtils.isBlank(groupId)) {
                return Result.failed("未查询到医患群聊");
            }
            request.setGroupId(groupId);
            Result<DaDoctorAssistantVO> result = daDoctorAssistantFacade.selectByUcUserId(request.getUcAssistantId());
            DaDoctorAssistant daDoctorAssistant = new DaDoctorAssistant();
            if (result == null || result.getData() == null) {
                throw new DoctorAssistantException(BizCodeEnum.DA_NOT_EXIST);
            } else {
                BeanUtils.copyProperties(result.getData(), daDoctorAssistant);
            }
            DaJoinGroupDTO dto = new DaJoinGroupDTO().setGroupId(groupId).setUcUserId(request.getUcAssistantId())
                    .setUsername(daDoctorAssistant.getRealName()).setHeadUrl(defaultDaHeadUrl);
            CommonResponse<WorkOrderGroupInfoVO> commonResponse = imServiceApi.joinAndGetMemberInfo(dto);
            if (!commonResponse.isSuccess()) {
                return Result.failed(commonResponse.getMsg());
            }
        }

        //问诊服务 发起问诊
        Result<Long> cureResult = cureFeignClient.doctorAssistantStartConsult(groupId,
                HelpPatientStartConsultConstant.CONSULT_TYPE_PIC_WORDS,
                ucDoctorId,
                ucPatientId,
                request.getUcAssistantId(),
                request.getPatientDiseaseId());
        log.info("问诊结果：{}", cureResult.toString());
        //成功发起问诊
        if (cureResult.isSuccess()) {
            //判断是否需要发送就医记录 && 是否是免费问诊
            if (Objects.equals(request.getIsSendRecord(), HelpPatientStartConsultConstant.SEND_RECORD)
                    && Objects.equals(cureResult.getData(), HelpPatientStartConsultConstant.FREE_CURE_CONSULT)) {
                //推送病历
                sendDiseaseMsgToGroup(request);
            }
        } else {
            return Result.failed(cureResult.getMsg());
        }
        return Result.success();
    }

    @Override
    public Result<Void> pushDoctorsCard(PushDoctorsCardsRequest request) {
        // rpc批量查询医生信息
        DoctorInfosDTO dto = new DoctorInfosDTO();
        dto.setDoctorIds(request.getDoctorIds());
        Result<List<DoctorInfoVO>> result = ucUserFacade.getDoctorInfos(dto);
        log.info("/user-info/doctors/get ucUserFacade.getDoctorInfos request={},result={}", request, result);
        if (!result.isSuccess()) {
            log.error("/user-info/doctors/get ucUserFacade.getDoctorInfos result error. msg={}", result.getMsg());
            return Result.failed(result.getMsg());
        }

        if (CollectionUtil.isEmpty(result.getData())) {
            log.error("/user-info/doctors/get ucUserFacade.getDoctorInfos result is empty 未查询到医生信息, request={}", request);
            return Result.failed("未查询到医生信息");
        }

        // 循环发送卡片消息
        MedicalGuideRecordEntity medicalGuideRecordEntity = medicalGuideRecordService.getByUcPatientId(request.getUcPatientId());
        String from = String.valueOf(request.getUcAssistantId());
        Integer msgType = MsgTypeEnum.DOCTOR_CARD.getBusinessType();
        for (DoctorInfoVO doctorInfoVO : result.getData()) {
            DoctorCardMessage cardMessage = BeanMapper.map(doctorInfoVO, DoctorCardMessage.class);
            if (StringUtils.isNotEmpty(cardMessage.getHeadUrl())) {
                // 头像加前缀
                cardMessage.setHeadUrl(doctorHeadUrlPrefix + cardMessage.getHeadUrl());
            }
            imMessageHandler.sendMessageWithGroupId(UserTypeEnum.DOCTOR_ASSISTANT, from, request.getGroupId(), msgType, cardMessage);
            //数据埋点
            if (Objects.nonNull(medicalGuideRecordEntity)) {
                PatientGuideTraceEventReq patientGuideTraceEventReq = PatientGuideTraceEventReq.builder()
                        .ucPatientId(medicalGuideRecordEntity.getUcPatientId())
                        .eventType(PatientGuideTraceEventTypeEnum.PUSH_RECOMMEND_DOCTOR.getValue())
                        .bussinessType(PatientGuideTraceEventTypeEnum.PUSH_RECOMMEND_DOCTOR.getValue())
                        .bussinessId(doctorInfoVO.getUcDoctorId().toString())
                        .correlationId(from)
                        .ucDoctrorId(doctorInfoVO.getUcDoctorId())
                        .build();
                eventTraceSDK.preSaveBusinessEventRecord(new PatientGuideTraceEvent(), new PatientGuideTraceEventRecordFactory(patientGuideTraceEventReq, medicalGuideRecordEntity));
            }
        }
        return Result.success();
    }

    /**
     * 判断是否存在问诊，暂时从redis中判断
     *
     * @param ucDoctorId  医生用户中心id
     * @param ucPatientId 患者用户中心id
     * @return boolean
     */
    private boolean existConsult(Long ucDoctorId, Long ucPatientId) {
        String consultKey = RedisKeyGenerator.genConsultKey(ucDoctorId, ucPatientId);
        return Boolean.TRUE.equals(redisTemplate.hasKey(consultKey));
    }

    private void sendDiseaseMsgToGroup(HelpPatientStartConsultRequest request) {
        String groupId = request.getGroupId();
        if (StringUtils.isEmpty(groupId)) {
            // 兼容旧版本小程序，2022.5.17号以前
            CustomMessagePatientDoctorDTO customMessageDTO = new CustomMessagePatientDoctorDTO();
            customMessageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
            customMessageDTO.setFrom(request.getUcAssistantId().toString());
            customMessageDTO.setFromType(UserTypeEnum.DOCTOR_ASSISTANT);
            customMessageDTO.setDoctorId(request.getUcDoctorId());
            customMessageDTO.setPatientId(request.getUcPatientId());
            customMessageDTO.setMsgType(MsgTypeEnum.OFFLINE_EMR.getBusinessType());
            customMessageDTO.setData(getDiseaseMsgContentMap(request));
            log.info("上传病历，使用医患id发送im消息，消息内容={}", customMessageDTO);
            CommonResponse<MsgVO> msgVOCommonResponse = imServiceApi.sendCustomMessageWithPatientDoctor(customMessageDTO);
            log.info("上传病历，使用医患id发送im消息，结果={}", msgVOCommonResponse);
            emrFeignClient.pushOfflineCase(request.getPatientDiseaseId(), request.getUcAssistantId(), AccountTypeEnum.DOCTOR_ASSISTANT.getValue());
        } else {
            CustomMessageDTO messageDTO = new CustomMessageDTO();
            messageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
            messageDTO.setFrom(request.getUcAssistantId().toString());
            messageDTO.setFromType(UserTypeEnum.DOCTOR_ASSISTANT);
            messageDTO.setTo(request.getGroupId());
            messageDTO.setMsgType(MsgTypeEnum.OFFLINE_EMR.getBusinessType());
            messageDTO.setData(getDiseaseMsgContentMap(request));
            log.info("上传病历，使用groupId发送im消息，消息内容={}", messageDTO);
            CommonResponse<MsgVO> commonResponse = imServiceApi.sendCustomMessageWithGroup(messageDTO);
            log.info("上传病历，使用groupId发送im消息，结果={}", commonResponse);
            emrFeignClient.pushOfflineCase(request.getPatientDiseaseId(), request.getUcAssistantId(), AccountTypeEnum.DOCTOR_ASSISTANT.getValue());
        }
    }

    private Map<String, Object> getDiseaseMsgContentMap(HelpPatientStartConsultRequest request) {
        DiseaseMessageDTO messageVO = new DiseaseMessageDTO();
        //获取病历信息
        ResponseVO<DiseaseVO> responseVO = emrFeignClient.getRecordDetail(request.getPatientDiseaseId());
        if (responseVO.getData() != null && responseVO.getData().size() > 0) {
            BeanUtils.copyProperties(responseVO.getData().get(0), messageVO);
            String imgStr = JSONObject.toJSONString(responseVO.getData().get(0).getImgUrls());
            DiseaseVO disease = responseVO.getData().get(0);
            messageVO.setImgUrls(imgStr);
            messageVO.setId(request.getPatientDiseaseId());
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
    public Result<Void> pushEfficacyTracking(PushEfficacyTrackingRequest request) {
        //查询当前医生、患者疗效跟踪，当前最近时间未推送且未填写结果的疗效跟踪阶段
        PatientGroupChatIdDTO groupInfo = workOrderEventParent.getGroupInfo(request.getUcPatientId(), request.getUcDoctorId());
        if (StringUtils.isNotEmpty(groupInfo.getPrivateGroupId())) {
            EfficacyTrackingMessage message = new EfficacyTrackingMessage();
            CustomMessageDTO dto = new CustomMessageDTO();
            dto.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
            dto.setFrom(request.getUcAssistantId().toString());
            dto.setFromType(UserTypeEnum.DOCTOR_ASSISTANT);
            dto.setTo(groupInfo.getPrivateGroupId());
            dto.setMsgType(MsgTypeEnum.EFFICACY_TRACKING_TO_BE_EVALUATED.getBusinessType());
            message.setFollowUpPlanId(request.getFollowUpPlanId());
            message.setFollowUpPlanFlowId(request.getFollowUpPlanFlowId());
            message.setFlowResultStatus(0);
            message.setUcDoctorId(request.getUcDoctorId());
            message.setUcPatientId(request.getUcPatientId());
            message.setUcAssistantId(request.getUcAssistantId());
            message.setPrivateGroupId(groupInfo.getPrivateGroupId());
            message.setGroupId(groupInfo.getGroupId());
            dto.setData(JacksonUtils.beanToMap(message));
            CommonResponse<MsgVO> commonResponse = imServiceApi.sendCustomMessageWithGroup(dto);
            if (commonResponse.isSuccess()) {
                //修改随访阶段推送人
                UpdateFollowUpPlansFlowDTO flowDTO = new UpdateFollowUpPlansFlowDTO();
                flowDTO.setFlowId(request.getFollowUpPlanFlowId());
                flowDTO.setFlowPushByType(FollowUpConstant.FLOW_PUSH_TYPE_DA);
                flowDTO.setFlowPushBy(request.getUcAssistantId());
                CommonResponse<Void> updateResult = followupServiceApi.updateFollowupPlanFlow(flowDTO);
                log.info("随访阶段编辑人修改,updateResult:{}", updateResult.getData());

                //健管手动推送，6h无人填写结果则生成待跟进工单 TODO
                FollowupPlanToBeConfirmedMqMsg mqMsg = buildFollowupPlanToBeConfirmedMqMsg(request.getFollowUpPlanId(), request.getFollowUpPlanFlowId(),null, WorkOrderConstant.CREATETYPE_DOCTOR_ASSISTANT);
                if(Objects.nonNull(mqMsg)){
                    mqMessageHandler.sendSelfDefineDelayMsg(topIdDoctorAssistantWorkOrder, gIdWorkOrderFollowingCreateEvent, followingCreateDelayTime, mqMsg);
                }

                BindFollowUpAssociationRequest follow =  new BindFollowUpAssociationRequest();
                follow.setUcDoctorId(request.getUcDoctorId());
                follow.setUcPatientId(request.getUcPatientId());
                FollowupContentInfo followupContentInfo = new FollowupContentInfo();
                followupContentInfo.setBusinessType(5);
                followupContentInfo.setBusinessId(request.getFollowUpPlanFlowId());
                followupContentInfo.setBusinessName("疗效跟踪");
                followupContentInfo.setCommitFlag(YesNoEnum.NO.getValue());
                followupContentInfo.setExtra(commonResponse.getData().getMsgId());
                follow.setFollowupContentInfo(followupContentInfo);

                followupServiceApi.bindFollowUpAssociation(follow);

            }
            log.info("发送疗效跟踪卡片消息成功,msg:{}", commonResponse.getData());
        } else {
            log.info("发送疗效跟踪卡片失败，不存在私聊群,ucPatientId:{}", request.getUcPatientId());
        }
        return Result.success();
    }

    @Override
    public Boolean patientSubmitEfficacyEvaluation(EfficacyEvaluationBO bo) {
        // 1. 修改im消息结果
        EvaluationDTO dto = new EvaluationDTO();
        dto.setMsgId(bo.getMsgId());
        dto.setFlowResultStatus(bo.getFlowResultStatus());
        CommonResponse<UpdateEvaluationVO> response = imServiceApi.updateEvaluationNew(dto);
        UpdateEvaluationVO evaluationVO = response.getData();
        AssertUtils.notTrue(!response.isSuccess(), "调用IM修改消息结果失败");

        // 2. 修改随访阶结果为评价结果
//        UpdateFollowUpPlansFlowDTO flowDTO = new UpdateFollowUpPlansFlowDTO();
//        flowDTO.setFlowId(bo.getFollowUpPlanFlowId());
//        flowDTO.setFlowEditBy(evaluationVO.getUcPatientId());
//        flowDTO.setFlowEditByType(FollowUpConstant.FLOW_EDIT_TYPE_PATIENT);
//        flowDTO.setFlowResultStatus(bo.getFlowResultStatus());
//        CommonResponse<Void> updateResult = followupServiceApi.updateFollowupPlanFlow(flowDTO);

        // 2. 修改随访阶结果为评价结果
        FollowupContentInfo contentInfo = new FollowupContentInfo().setResult(bo.getFlowResultStatus().toString())
                .setCommitFlag(YesNoEnum.YES.getValue()).setCommitAccountType(bo.getCommitAccountType())
                .setCommitUserName(bo.getCommitUserName()).setCommitUserId(bo.getCommitUserId())
                .setCommitTime(new Date()).setExtra(bo.getMsgId().toString())
                // 设置类型为疗效跟踪
                .setBusinessType(5).setBusinessId(bo.getFollowUpPlanFlowId()).setBusinessName("疗效跟踪");
        UpdateFollowupResultDTO followupResultDTO = new UpdateFollowupResultDTO();
        followupResultDTO.setFollowupType(bo.getFollowupType()).setFuPlanRelationId(bo.getFollowUpPlanFlowId())
                .setFollowupContentInfo(contentInfo);
        CommonResponse<Void> updateResult = followupServiceApi.updateAllFollowUpResult(followupResultDTO);
        log.info("随访阶段编辑人修改,updateResult:{}", updateResult.getData());

        // 3. 发送通知卡片消息
        CustomMessageDTO messageDTO = new CustomMessageDTO();
        messageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        messageDTO.setFrom(evaluationVO.getUcPatientId().toString());
        messageDTO.setFromType(UserTypeEnum.PATIENT);
        messageDTO.setTo(evaluationVO.getGroupId());
        messageDTO.setMsgType(MsgTypeEnum.EFFICACY_TRACKING_EVALUATED.getBusinessType());
        EfficacyTrackingMessage message = new EfficacyTrackingMessage();
        message.setFollowUpPlanId(bo.getFollowUpPlanId());
        message.setFollowUpPlanFlowId(bo.getFollowUpPlanFlowId());
        message.setFlowResultStatus(bo.getFlowResultStatus());
        message.setUcDoctorId(evaluationVO.getUcDoctorId());
        message.setUcPatientId(evaluationVO.getUcPatientId());
        messageDTO.setData(JacksonUtils.beanToMap(message));
        CommonResponse<MsgVO> commonResponse = imServiceApi.sendCustomMessageWithGroup(messageDTO);
        log.info("发送疗效跟踪已评价卡片消息成功,msg:{}", commonResponse.getData());
        // 4. 差评时，立马生成新的疗效跟踪工单，【原来15min后生成疗效跟踪(待跟进)工单删除】
        if(commonResponse.isSuccess() && Objects.equals(bo.getFlowResultStatus(), FlowResultEnum.FLOW_RESULT_BAD.getCode())){
            FollowupPlanToBeConfirmedMqMsg mqMsg = buildFollowupPlanToBeConfirmedMqMsg(bo.getFollowUpPlanId(), bo.getFollowUpPlanFlowId(), bo.getFlowResultStatus(), WorkOrderConstant.CREATETYPE_PATIENT);
            if(Objects.nonNull(mqMsg)){
//                mqMessageHandler.sendMsg(topIdDoctorAssistantWorkOrder, gIdWorkOrderNewFollowingCreateEvent, mqMsg);
                mqMessageHandler.sendSelfDefineDelayMsg(topIdDoctorAssistantWorkOrder, gIdWorkOrderFollowingCreateEvent, followingCreateBadResultDelayTime, mqMsg);
            }
        }
        return Boolean.TRUE;
    }

    @Override
    public Boolean patientSubmitEfficacyEvaluationNew(EfficacyEvaluationNewBO bo) {
        log.info("疗效跟踪卡片评价入参,bo:{}", JSON.toJSONString(bo));
        // 老数据兼容
        if (Objects.isNull(bo.getMedicationScheduleId())||Objects.isNull(bo.getFollowUpPlanCardId())){
            log.warn("老数据兼容新疗效跟踪：{}",bo);
            return Boolean.TRUE;
        }

        //超过用药结束24点后失效
        Date endTime = recomFeignPlus.queryMedicationEndTimeByMedicationScheduleId(bo.getMedicationScheduleId());
        if (Objects.nonNull(endTime) && endTime.before(new Date())) {
            throw new BusinessException("用药计划失效-超过用药计划当天24点");
        }
        // 1. 修改im消息结果
        EvaluationDTO dto = new EvaluationDTO();
        dto.setMsgId(bo.getMsgId());
        dto.setFlowResultStatus(bo.getFlowResultStatus());
        CommonResponse<UpdateEvaluationVO> response = imServiceApi.updateEvaluationNew(dto);
        UpdateEvaluationVO evaluationVO = response.getData();
        AssertUtils.notTrue(!response.isSuccess(), "调用IM修改消息结果失败");

        //2.修改疗效跟踪卡片表为已评价
        FollowUpPlanCardUpdateVO followUpPlanCardUpdateVO = new FollowUpPlanCardUpdateVO();
        followUpPlanCardUpdateVO.setCardId(bo.getFollowUpPlanCardId());
        followUpPlanCardUpdateVO.setCardStatus(FollowupPlanCardEnum.IS_RATED.getValue());
        followUpPlanCardUpdateVO.setCardResultStatus(bo.getFlowResultStatus());
        followFeignClient.updateFollowupPlanCardStatus(followUpPlanCardUpdateVO);

        // 3. 发送通知卡片消息
        CustomMessageDTO messageDTO = new CustomMessageDTO();
        messageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        messageDTO.setFrom(evaluationVO.getUcPatientId().toString());
        messageDTO.setFromType(UserTypeEnum.PATIENT);
        messageDTO.setTo(evaluationVO.getGroupId());
        messageDTO.setMsgType(MsgTypeEnum.EFFICACY_TRACKING_EVALUATED.getBusinessType());
        EfficacyTrackingMessage message = new EfficacyTrackingMessage();
        message.setFollowUpPlanCardId(bo.getFollowUpPlanCardId());
        message.setMedicationScheduleId(bo.getMedicationScheduleId());
        message.setFlowResultStatus(bo.getFlowResultStatus());
        message.setUcDoctorId(evaluationVO.getUcDoctorId());
        message.setUcPatientId(evaluationVO.getUcPatientId());
        messageDTO.setData(JacksonUtils.beanToMap(message));
        CommonResponse<MsgVO> commonResponse = imServiceApi.sendCustomMessageWithGroup(messageDTO);
        log.info("发送疗效跟踪已评价卡片消息成功,msg:{}", commonResponse.getData());


        //判定是否是私聊群入参
        CommonResponse<PrivateChatGroupInfoVO> privateChatGroupInfo = imServiceApi.getPrivateChatGroupInfo(bo.getPrivateGroupId(), bo.getUcPatientId());
        log.info("发送疗效跟踪卡片判定是否是私聊群:{}", JSONObject.toJSONString(privateChatGroupInfo));
        // 4. 差评时，立马生成新的疗效跟踪工单
        if (commonResponse.isSuccess() && Objects.equals(bo.getFlowResultStatus(), FlowResultEnum.FLOW_RESULT_BAD.getCode()) && privateChatGroupInfo.isSuccess() && Objects.nonNull(privateChatGroupInfo.getData())) {
            FollowupPlanToBeConfirmedMqMsg mqMsg = buildFollowupPlanCardToBeConfirmedMqMsg(bo.getFollowUpPlanCardId(), bo.getFlowResultStatus(), WorkOrderConstant.CREATETYPE_PATIENT);
            if (Objects.nonNull(mqMsg)) {
                mqMessageHandler.sendMsg(topIdDoctorAssistantWorkOrder, gIdWorkOrderNewFollowingCreateEvent, mqMsg);
//                mqMessageHandler.sendSelfDefineDelayMsg(topIdDoctorAssistantWorkOrder, gIdWorkOrderFollowingCreateEvent, followingCreateBadResultDelayTime, mqMsg);
            }
        }

        // 完成患者【诊疗跟踪】待办
        patientBacklogHandler.sendCompleteOrInvalidPatientBacklogMq(PatientBacklogBusinessTypeEnum.EFFICACY_FOLLOWUP.getValue(),
                PatientBacklogOperationEnum.COMPLETE_EFFICACY_FOLLOWUP.getValue(), String.valueOf(bo.getFollowUpPlanCardId()));

        return Boolean.TRUE;
    }

    @Override
    public void sendNewFollowUpPlanCardEvent(SendNewFollowUpPlanCardEventMqMsg sendMessage) {
        if (Objects.isNull(sendMessage) || CollectionUtils.isEmpty(sendMessage.getList()) || Objects.isNull(sendMessage.getSendPartitionNum())) {
            return;
        }
        List<SendNewFollowEventMqMsg> list = sendMessage.getList();
        String redisKey = RedisKeyGenerator.getSendNewFollowUpPlanCardPartitionLockKey(Long.valueOf(sendMessage.getSendPartitionNum()));
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, "sendNewFollowUpPlan", sendPartitionNumKey, TimeUnit.MINUTES);
        if (absent == null || !absent) {
            log.info("发放疗效跟踪卡片正在处理中:{}", sendMessage.getSendPartitionNum());
            return;
        }
        //卡片状态过滤查询
        List<SendNewFollowEventMqMsg> sendNewFollowEventMqMsgs = buildNewFollowEventCardStatus(sendMessage.getList());
        if (CollectionUtils.isEmpty(sendNewFollowEventMqMsgs)){
            return;
        }
        //去除心身临观量表
        filterExistingFollowupDataForNewFollowEvent(list);
        if (CollectionUtils.isEmpty(list)) {
            return;
        }

        //去除前后7天，存在随访任务
        filterHospitalFollowupDataForNewFollowList(list);
        if (CollectionUtils.isEmpty(list)){
            return;
        }

        //批量获取是否已发起售后
        Set<String> serialNumberSet = list.stream().map(SendNewFollowEventMqMsg::getSerialNumbers).collect(Collectors.toSet());
        Map<String, List<PostSaleOrderDetailVO>> postSaleOrderStatus = getPostSaleOrderStatus(serialNumberSet);
        //批量获取私聊群
        Map<String, String> patientPrivateMap = batchQueryPrivatGroup(list, ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
        //批量获取三方群
        Map<String, String> patientGroupMap = batchQueryPrivatGroup(list, ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
        //批量获取疗效跟踪结束时间
        Map<Long, Date> invalidMap = batchQueryCardInvalidTime(list);
        // 获取医生信息
        Map<Long, DoctorVO> doctorInfoMap = batchQueryDoctorInfo(list);
        //处理发送卡片
        dealSendCard(list, postSaleOrderStatus, patientPrivateMap, patientGroupMap,invalidMap,doctorInfoMap);
        // 生成患者【诊疗跟踪】待办
        dealEfficacyFollowupBacklogMq(list, invalidMap);
    }

    private void dealEfficacyFollowupBacklogMq(List<SendNewFollowEventMqMsg> list, Map<Long, Date> invalidMap) {
        for (SendNewFollowEventMqMsg sendNewFollowEventMqMsg : list) {
            Date endTime = null;
            if (ObjectUtil.isNotNull(invalidMap) && ObjectUtil.isNotNull(invalidMap.get(sendNewFollowEventMqMsg.getFollowUpPlanCardId()))) {
                endTime = invalidMap.get(sendNewFollowEventMqMsg.getFollowUpPlanCardId());
            }
            patientBacklogHandler.sendCreateEfficacyFollowupBacklogMq(sendNewFollowEventMqMsg.getUcPatientId(), String.valueOf(sendNewFollowEventMqMsg.getFollowUpPlanCardId()), endTime);
        }
    }

    private Map<Long, DoctorVO> batchQueryDoctorInfo(List<SendNewFollowEventMqMsg> list) {
        List<Long> udDoctorIds = list.stream().map(SendNewFollowEventMqMsg::getUcDoctorId).collect(Collectors.toList());
        // 防止查询医生数量过多，分批 进行批量查询
        List<List<Long>> partition = Lists.partition(udDoctorIds, batchCount);
        List<DoctorVO> result = new ArrayList<>();
        for (List<Long> ids : partition) {
            result.addAll(doctorFeignPlus.selectByUcUserId(ids));
        }
        return result.stream().collect(Collectors.toMap(DoctorVO::getUcUserId, Function.identity(), (v1, v2) -> v1));
    }

    private Map<Long, Date> batchQueryCardInvalidTime(List<SendNewFollowEventMqMsg> list) {
        FollowupPlanCardQueryDTO followupPlanCardQueryDTO = new FollowupPlanCardQueryDTO();
        List<FollowPlanCardDTO> followPlanCardDTOS = list.stream().map(followMsg ->{
            FollowPlanCardDTO followPlanCardDTO = new FollowPlanCardDTO();
            followPlanCardDTO.setFollowUpPlanCardId(followMsg.getFollowUpPlanCardId());
            followPlanCardDTO.setMedicationScheduleId(followMsg.getMedicationScheduleId());
            return followPlanCardDTO;
        }).collect(Collectors.toList());
        followupPlanCardQueryDTO.setFollowPlanCardDTOS(followPlanCardDTOS);
        return followUpCardFeignPlus.queryFlowPlanCardInvalidTime(followupPlanCardQueryDTO);
    }

    private void dealSendCard(List<SendNewFollowEventMqMsg> list, Map<String, List<PostSaleOrderDetailVO>> postSaleOrderStatus, Map<String, String> patientPrivateMap, Map<String, String> patientGroupMap, Map<Long, Date> invalidMap, Map<Long, DoctorVO> doctorInfoMap) {
        for (SendNewFollowEventMqMsg message : list) {
            try {
                //发送卡片消息处理
                if (dealFollowEventMsg(postSaleOrderStatus, patientPrivateMap, patientGroupMap, invalidMap, message, doctorInfoMap)) {
                    continue;
                }
            } catch (Exception e) {
                log.error("发放疗效跟踪卡片失败message：{}", message, e);
            }
        }
    }

    private boolean dealFollowEventMsg(Map<String, List<PostSaleOrderDetailVO>> postSaleOrderStatus, Map<String, String> patientPrivateMap, Map<String, String> patientGroupMap, Map<Long, Date> invalidMap, SendNewFollowEventMqMsg message, Map<Long, DoctorVO> doctorInfoMap) {
        //查询当前医生、患者私聊群是否存在
        if (Objects.isNull(patientPrivateMap) || Objects.isNull(patientPrivateMap.get(message.getUcDoctorId() + StrUtil.DASHED + message.getUcPatientId()))) {
            log.error("发送新疗效跟踪卡片消息：{} 私聊群不存在", message);
            return true;
        }
        if (Objects.isNull(patientGroupMap) || Objects.isNull(patientGroupMap.get(message.getUcDoctorId() + StrUtil.DASHED + message.getUcPatientId()))) {
            log.error("发送新疗效跟踪卡片消息：{} 三方群不存在", message);
            return true;
        }
        //组装group
        PatientGroupChatIdDTO groupInfo = new PatientGroupChatIdDTO();
        groupInfo.setGroupId(patientGroupMap.get(message.getUcDoctorId() + StrUtil.DASHED + message.getUcPatientId()));
        groupInfo.setPrivateGroupId(patientPrivateMap.get(message.getUcDoctorId() + StrUtil.DASHED + message.getUcPatientId()));
        //群聊聊天及是否最后一次发放限制-已发起售后不发送卡片
        FollowupCardCheckChetVO recordMsg = checkChetRecordMsgAndLastOne(groupInfo, message, postSaleOrderStatus);
        if (checkCardBoolean) {
            //测试环境，跳过群聊限制
            log.info("发送新疗效跟踪卡片测试环境跳过校验：{} recordMsg:{}", checkCardBoolean, recordMsg);
            recordMsg.setCheckBoolean(Boolean.TRUE);
        }
        //发送卡片处理
        dealSendCard(message, groupInfo, recordMsg, invalidMap, doctorInfoMap.get(message.getUcDoctorId()));
        return false;
    }

    private Map<String,String> batchQueryPrivatGroup(List<SendNewFollowEventMqMsg> list,Integer groupType) {
        List<BatchQueryGroupDTO> ucUserIds = list.stream().map(planCard -> {
            BatchQueryGroupDTO batchQueryGroupDTO = new BatchQueryGroupDTO();
            batchQueryGroupDTO.setGroupType(groupType);
            batchQueryGroupDTO.setUcPatientId(planCard.getUcPatientId());
            batchQueryGroupDTO.setUcDoctorId(planCard.getUcDoctorId());
            return batchQueryGroupDTO;
        }).collect(Collectors.toList());
        List<WorkOrderGroupInfoDTO> patientPrivateWorkOrderGroupInfo = imFeignPro.getWorkOrderGroupInfoByUcUserIds(ucUserIds);
        if (CollectionUtil.isEmpty(patientPrivateWorkOrderGroupInfo)) {
            return null;
        }
        Map<String,String> patientGroupMap = new HashMap<>();
        patientPrivateWorkOrderGroupInfo.forEach(x -> {
            String groupId = ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue().equals(groupType) ? x.getAssistantPatientGroupId() : x.getGroupId();
            patientGroupMap.put(x.getUcDoctorId() + StrUtil.DASHED + x.getUcPatientId(),groupId);
        });
        return patientGroupMap;
    }

    private Map<String,String> queryGroup(List<SendFollowFeedbackMqMsg> list,Integer groupType) {
        List<BatchQueryGroupDTO> ucUserIds = list.stream().map(planCard -> {
            BatchQueryGroupDTO batchQueryGroupDTO = new BatchQueryGroupDTO();
            batchQueryGroupDTO.setGroupType(groupType);
            batchQueryGroupDTO.setUcPatientId(planCard.getUcPatientId());
            batchQueryGroupDTO.setUcDoctorId(planCard.getUcDoctorId());
            return batchQueryGroupDTO;
        }).collect(Collectors.toList());
        List<WorkOrderGroupInfoDTO> patientPrivateWorkOrderGroupInfo = imFeignPro.getWorkOrderGroupInfoByUcUserIds(ucUserIds);
        if (CollectionUtil.isEmpty(patientPrivateWorkOrderGroupInfo)) {
            return null;
        }
        Map<String,String> patientGroupMap = new HashMap<>();
        if (CollectionUtil.isNotEmpty(patientPrivateWorkOrderGroupInfo)) {
            patientPrivateWorkOrderGroupInfo.forEach(x -> {
                if (ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue().equals(groupType)) {
                    patientGroupMap.put(x.getUcDoctorId() + StrUtil.DASHED + x.getUcPatientId(),x.getAssistantPatientGroupId());
                }
                if (ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue().equals(groupType)) {
                    patientGroupMap.put(x.getUcDoctorId() + StrUtil.DASHED + x.getUcPatientId(),x.getGroupId());
                }
            });
        }
        return patientGroupMap;
    }

    private void dealSendCard(SendNewFollowEventMqMsg message, PatientGroupChatIdDTO groupInfo, FollowupCardCheckChetVO recordMsg, Map<Long, Date> invalidMap, DoctorVO doctorInfo) {
        Integer sendStatus;
        String msgId = null;
        String unSendReason = null;
        Date updateSendTime = null;
        if (Boolean.FALSE.equals(recordMsg.getCheckBoolean())) {
            log.error("群聊聊天限制校验不通过：{} groupInfo：{}", message, groupInfo);
            //卡片状态值变更
            sendStatus = FollowupPlanCardEnum.UN_PUSH.getValue();
            unSendReason = recordMsg.getReturnMsg();
        } else {
            //发送卡片
            EfficacyTrackingMessage efficacyTrackingMessage = buildEfficayTrackingMessage(message, groupInfo, doctorInfo);
            //获取用药结束时间
            if (Objects.nonNull(invalidMap) && Objects.nonNull(invalidMap.get(message.getFollowUpPlanCardId()))) {
                efficacyTrackingMessage.setEndTime(invalidMap.get(message.getFollowUpPlanCardId()));
            }
            log.info("发放疗效跟踪卡片 群组:{} 消息类型：{} 消息实体：{}", groupInfo.getPrivateGroupId(), String.valueOf(MsgTypeEnum.EFFICACY_TRACKING_TO_BE_EVALUATED.getBusinessType()), JacksonUtils.beanToMap(efficacyTrackingMessage));
            if (ifSendLimit) {
                CommonResponse<MsgVO> response = imServiceApi.sendCustomMessageToGroupByAdmin(groupInfo.getPrivateGroupId(), String.valueOf(MsgTypeEnum.EFFICACY_TRACKING_TO_BE_EVALUATED.getBusinessType()), JacksonUtils.beanToMap(efficacyTrackingMessage));
                if (response != null && response.isSuccess()) {
                    msgId = response.getData().getMsgId();
                    sendStatus = FollowupPlanCardEnum.IS_PUSHED.getValue();
                } else {
                    unSendReason = FollowupPlanCardUnSendEnum.OTHER.getName();
                    sendStatus = FollowupPlanCardEnum.UN_PUSH.getValue();
                }
            } else {
                unSendReason = FollowupPlanCardUnSendEnum.OTHER.getName();
                sendStatus = FollowupPlanCardEnum.UN_PUSH.getValue();
            }
        }
        //卡片状态值变更
        updateFollowupPlanCardStatus(message.getFollowUpPlanCardId(), sendStatus, msgId, unSendReason, updateSendTime);
    }

    private void dealSendCard(SendFollowFeedbackMqMsg message, PatientGroupChatIdDTO groupInfo, FollowupCardCheckChetVO recordMsg) {
        Integer sendStatus;
        String msgId = null;
        String unSendReason = null;
        Date updateSendTime = null;
        if (Boolean.FALSE.equals(recordMsg.getCheckBoolean())) {
            log.error("限制校验不通过：{} groupInfo：{}", message, groupInfo);
            //卡片状态值变更
            sendStatus = FollowupPlanCardEnum.UN_PUSH.getValue();
            unSendReason = recordMsg.getReturnMsg();
        } else {
            //发送卡片
            EfficacyTrackingMessage efficacyTrackingMessage = buildEfficayTrackingMessage(message, groupInfo);
            LocalDateTime endOfDay = LocalDate.now().atTime(LocalTime.MAX);
            Date date = Date.from(endOfDay.atZone(ZoneId.systemDefault()).toInstant());
            efficacyTrackingMessage.setEndTime(date);
            log.info("发放疗效反馈卡片 群组:{} 消息类型：{} 消息实体：{}", groupInfo.getPrivateGroupId(), String.valueOf(MsgTypeEnum.EFFICACY_FEEDBACK_TO_BE_EVALUATED.getBusinessType()), JacksonUtils.beanToMap(efficacyTrackingMessage));
            if (ifSendLimit) {
                CommonResponse<MsgVO> response = imServiceApi.sendCustomMessageToGroupByAdmin(groupInfo.getPrivateGroupId(), String.valueOf(MsgTypeEnum.EFFICACY_FEEDBACK_TO_BE_EVALUATED.getBusinessType()), JacksonUtils.beanToMap(efficacyTrackingMessage));
                if (response != null && response.isSuccess()) {
                    msgId = response.getData().getMsgId();
                    sendStatus = FollowupPlanCardEnum.IS_PUSHED.getValue();
                } else {
                    unSendReason = FollowupPlanCardUnSendEnum.OTHER.getName();
                    sendStatus = FollowupPlanCardEnum.UN_PUSH.getValue();
                }
            } else {
                unSendReason = FollowupPlanCardUnSendEnum.OTHER.getName();
                sendStatus = FollowupPlanCardEnum.UN_PUSH.getValue();
            }
        }
        //卡片状态值变更
        updateFollowupPlanCardStatus(message.getFollowUpPlanCardId(), sendStatus, msgId, unSendReason, updateSendTime);
    }

    private EfficacyTrackingMessage buildEfficayTrackingMessage(SendNewFollowEventMqMsg message, PatientGroupChatIdDTO groupInfo, DoctorVO doctorVO) {
        EfficacyTrackingMessage efficacyTrackingMessage = new EfficacyTrackingMessage();
        efficacyTrackingMessage.setFlowResultStatus(0);
        efficacyTrackingMessage.setUcDoctorId(message.getUcDoctorId());
        efficacyTrackingMessage.setUcPatientId(message.getUcPatientId());
        efficacyTrackingMessage.setDoctorName(Objects.nonNull(doctorVO) ? doctorVO.getName() : "");
        efficacyTrackingMessage.setPrivateGroupId(groupInfo.getPrivateGroupId());
        efficacyTrackingMessage.setGroupId(groupInfo.getGroupId());
        efficacyTrackingMessage.setFollowUpPlanCardId(message.getFollowUpPlanCardId());
        efficacyTrackingMessage.setMedicationScheduleId(message.getMedicationScheduleId());
        efficacyTrackingMessage.setSerialNumbers(message.getSerialNumbers());
        return efficacyTrackingMessage;
    }

    private EfficacyTrackingMessage buildEfficayTrackingMessage(SendFollowFeedbackMqMsg message, PatientGroupChatIdDTO groupInfo) {
        EfficacyTrackingMessage efficacyTrackingMessage = new EfficacyTrackingMessage();
        efficacyTrackingMessage.setFlowResultStatus(0);
        efficacyTrackingMessage.setUcDoctorId(message.getUcDoctorId());
        efficacyTrackingMessage.setUcPatientId(message.getUcPatientId());
        efficacyTrackingMessage.setPrivateGroupId(groupInfo.getPrivateGroupId());
        efficacyTrackingMessage.setGroupId(groupInfo.getGroupId());
        efficacyTrackingMessage.setFollowUpPlanCardId(message.getFollowUpPlanCardId());
        efficacyTrackingMessage.setMedicationScheduleId(message.getMedicationScheduleId());
        efficacyTrackingMessage.setSerialNumbers(message.getPrescriptionSerialNumber());
        return efficacyTrackingMessage;
    }

    /**
     *
     * @param serialNumberSet
     * @return
     */
    private  Map<String, List<PostSaleOrderDetailVO>>  getPostSaleOrderStatus(Set<String> serialNumberSet) {
        //批量获取处方的售后记录-300条一次(可配置)
        List<List<String>> partition = Lists.partition(new ArrayList<>(serialNumberSet), batchCount);
        List<PostSaleOrderDetailVO> allPostSaleOrderList = new ArrayList<>();
        for (List<String> subList : partition) {
            List<PostSaleOrderDetailVO> subResult = mallOrdePostSalePlus.queryOrderPostSaleByRecommSn(subList);
            if (CollectionUtil.isNotEmpty(subResult)) {
                allPostSaleOrderList.addAll(subResult);
            }
        }
        return allPostSaleOrderList.stream().collect(Collectors.groupingBy(PostSaleOrderDetailVO::getSerialNumber));
    }

    @Override
    public Boolean patientSubmitFeedback(EfficacyFeedbackBO bo) {
        // 校验填写有效期
        FollowUpPlanCardDetailVO followupPlanCardDetail = followUpCardFeignPlus.getFollowupPlanCardDetail(bo.getFollowUpPlanCardId());
        if (Objects.isNull(followupPlanCardDetail)) {
            throw new BusinessException("未查询到疗效反馈卡片id");
        }
        if (!followupPlanCardDetail.getFlowFeedbackResultStatus().equals(FlowFeedbackResultEnum.NOT_FILL_IN.getCode())) {
            throw new BusinessException("疗效反馈已提交，请勿重复提交");
        }
        if (!checkCardBoolean) {
            //测试环境，跳过用药周期限制
            // 判断CardSendTime是否和当前时间是同一天
            String cardSendTime = DateUtil.formatDate(followupPlanCardDetail.getCardSendTime(), DateUtil.DATE_FORMAT);
            String nowDate = DateUtil.formatDate(new Date(), DateUtil.DATE_FORMAT);
            if (!Objects.equals(nowDate, cardSendTime)) {
                throw new BusinessException("已超出填写有效期");
            }
        }
        // 1. 修改im消息结果
        updateImEvaluation(bo);
        //2.修改疗效反馈卡片表为已评价
        updateFollowupPlanCardStatus(bo);
        // 3.处理评价结果
        feedbackResultContext.handleFeedback(bo, followupPlanCardDetail);
        // 4.发送通知卡片消息
        this.sendNotice(bo);
        // 完成【疗效反馈】患者待办
        patientBacklogHandler.sendCompleteOrInvalidPatientBacklogMq(PatientBacklogBusinessTypeEnum.EFFICACY_FEEDBACK.getValue(),
                PatientBacklogOperationEnum.COMPLETE_EFFICACY_FEEDBACK.getValue(), String.valueOf(bo.getFollowUpPlanCardId()));
        return Boolean.TRUE;
    }

    private void updateFollowupPlanCardStatus(EfficacyFeedbackBO bo) {
        FollowUpPlanCardUpdateVO followUpPlanCardUpdateVO = new FollowUpPlanCardUpdateVO();
        followUpPlanCardUpdateVO.setCardId(bo.getFollowUpPlanCardId());
        followUpPlanCardUpdateVO.setCardStatus(FollowupPlanCardEnum.IS_RATED.getValue());
        followUpPlanCardUpdateVO.setCardType(FollowUpCardTypeEnum.EFFICACY_FEEDBACK.getValue());
        followUpPlanCardUpdateVO.setFlowFeedbackResultStatus(bo.getFlowFeedbackResultStatus());
        followUpCardFeignPlus.updateFollowupPlanCardStatus(followUpPlanCardUpdateVO);
    }

    private void sendNotice(EfficacyFeedbackBO bo) {
        CustomMessageDTO messageDTO = new CustomMessageDTO();
        messageDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        messageDTO.setFrom(bo.getUcPatientId().toString());
        messageDTO.setFromType(UserTypeEnum.PATIENT);
        messageDTO.setTo(bo.getPrivateGroupId());
        messageDTO.setMsgType(MsgTypeEnum.EFFICACY_FEEDBACK_EVALUATED.getBusinessType());
        EfficacyTrackingMessage message = new EfficacyTrackingMessage();
        message.setFollowUpPlanCardId(bo.getFollowUpPlanCardId());
        message.setMedicationScheduleId(bo.getMedicationScheduleId());
        message.setFlowResultStatus(bo.getFlowResultStatus());
        message.setUcDoctorId(bo.getUcDoctorId());
        message.setUcPatientId(bo.getUcPatientId());
        if (FlowFeedbackResultEnum.FLOW_RESULT_DURING_MEDICATION.getCode().equals(bo.getFlowFeedbackResultStatus())) {
            message.setMedicationEndDate(com.drstrong.health.assistant.util.DateUtil.localDateConvertToStr(bo.getMedicationEndDate()));
        }
        messageDTO.setData(JacksonUtils.beanToMap(message));
        CommonResponse<MsgVO> commonResponse = imServiceApi.sendCustomMessageWithGroup(messageDTO);
        log.info("发送疗效跟踪已评价卡片消息成功,msg:{}", commonResponse.getData());
    }

    @Override
    public void sendFollowFeedbackCardEvent(SendFollowFeedbackCardEventMqMsg sendMessage) {
        List<SendFollowFeedbackMqMsg> list = sendMessage.getList();
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        //卡片状态过滤查询
        list = filterNotPushCard(sendMessage.getList());
        if (CollectionUtils.isEmpty(list)) {
            return;
        }

        // 去除已存在的医患数据，并更新为取消推送
        filterExistingFollowupDataForFeedback(list);
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        //去除前后7天，存在随访任务
        filterHospitalFollowupDataForFeedbackList(list);
        if (CollectionUtils.isEmpty(list)) {
            return;
        }

        //批量获取是否已发起售后
        Set<String> serialNumberSet = list.stream().map(SendFollowFeedbackMqMsg::getPrescriptionSerialNumber).collect(Collectors.toSet());
        Map<String, List<PostSaleOrderDetailVO>> postSaleOrderStatus = getPostSaleOrderStatus(serialNumberSet);
        //批量获取私聊群
        Map<String, String> patientPrivateMap = queryGroup(list, ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
        //批量获取三方群
        Map<String, String> patientGroupMap = queryGroup(list, ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
        for (SendFollowFeedbackMqMsg message : list) {
            // 校验卡片推送条件
            sendCardCheck(message, postSaleOrderStatus, patientPrivateMap, patientGroupMap);
            // 生成【诊疗反馈】待办
            patientBacklogHandler.sendCreateEfficacyFeedbackBacklogMq(message.getUcPatientId(), String.valueOf(message.getFollowUpPlanCardId()));
        }
    }

    @Override
    public GuideDoctorDetailVO doctorDetail(Long ucDoctorId) {
        Result<DoctorVO> doctorResult = doctorFacade.selectByUcUserId(ucDoctorId);
        GuideDoctorDetailVO doctorInfo = GuideDoctorDetailVO.builder().build();
        if (doctorResult != null && doctorResult.getData() != null) {
            DoctorVO doctor = doctorResult.getData();
            ConsultChargeGlobalVO consultChargeGlobalVO = cureFeignPlus.selectConsultChargeGlobalVOById(ucDoctorId, doctor.getId());
            Integer defaultCharge = cureFeignPlus.getDoctorFeeOrDefault(ucDoctorId, 0L);
            List<DoctorRemarkVO> remarkVOList = remarkInfoFacade.getDoctorRemarkInfoList(Lists.newArrayList(ucDoctorId)).getData();
            doctorInfo.setIdentityType(AccountTypeEnum.DOCTOR.getValue());
            doctorInfo.setUserId(ucDoctorId.toString());
            doctorInfo.setDoctorId(doctor.getId());
            doctorInfo.setUcUserId(ucDoctorId);
            doctorInfo.setUsername(doctor.getName());
            doctorInfo.setGender(doctor.getGender());
            doctorInfo.setBusinessId(doctor.getId());
            doctorInfo.setDoctorTitleId(doctor.getTitleId());
            doctorInfo.setNotice(doctor.getNotice());
            doctorInfo.setIntroduction(doctor.getIntroduction());
            doctorInfo.setConsultationTime(doctor.getConsultationTime());
            doctorInfo.setAccountStatus(buildDoctorStatus(doctor.getAccountStatus(), doctor.getIsCancel()));
            doctorInfo.setHeadUrl(doctorHeadUrlPrefix + doctor.getHeadUrl());
            doctorInfo.setDefaultCharge(defaultCharge); // 赋值
            doctorInfo.setFirsCureFree(consultChargeGlobalVO.getFirsCureFree());
            doctorInfo.setDoctorAddCureFree(consultChargeGlobalVO.getDoctorAddCureFree());
            doctorInfo.setChangeAt(doctor.getNoticeChangedTime());
            if (CollectionUtil.isNotEmpty(remarkVOList)) {
                doctorInfo.setSynergyRemark(remarkVOList.iterator().next().getBeRemarkContent());
                doctorInfo.setDoctorRemarkVO(remarkVOList.iterator().next());
            }
            doctorInfo.setHospitalName(doctor.getHospitalName());
            String departmentName = drDepartmentFacade.selectNameById(doctor.getDepartmentId()).getData();
            doctorInfo.setDoctorDepartmentName(departmentName == null ? doctor.getDepartmentName() : departmentName);
            getDoctorConsultationTimeUpdateInfo(doctorInfo);
        }
        return doctorInfo;
    }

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

    private void getDoctorConsultationTimeUpdateInfo(GuideDoctorDetailVO doctorInfo) {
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

    private void sendCardCheck(SendFollowFeedbackMqMsg message, Map<String, List<PostSaleOrderDetailVO>> postSaleOrderStatus, Map<String, String> patientPrivateMap, Map<String, String> patientGroupMap) {
        String key = message.getUcDoctorId() + StrUtil.DASHED + message.getUcPatientId();
        try {
            //查询当前医生、患者私聊群是否存在
            if (Objects.isNull(patientPrivateMap) || Objects.isNull(patientPrivateMap.get(key))) {
                log.error("发送新疗效跟踪卡片消息：{} 私聊群不存在", message);
                return;
            }
            if (Objects.isNull(patientGroupMap) || Objects.isNull(patientGroupMap.get(key))) {
                log.error("发送新疗效跟踪卡片消息：{} 三方群不存在", message);
                return;
            }
            //组装group
            PatientGroupChatIdDTO groupInfo = new PatientGroupChatIdDTO();
            groupInfo.setGroupId(patientGroupMap.get(key));
            groupInfo.setPrivateGroupId(patientPrivateMap.get(key));
            //三小时内有聊天 || 处方有售后 || 处方已判定
            FollowupCardCheckChetVO recordMsg = checkSendCard(groupInfo, message, postSaleOrderStatus);
            if (checkCardBoolean) {
                //测试环境，跳过发送限制
                log.info("发送新疗效跟踪卡片测试环境跳过校验：{} recordMsg:{}", checkCardBoolean, recordMsg);
                recordMsg.setCheckBoolean(Boolean.TRUE);
            }
            //发送卡片处理
            dealSendCard(message, groupInfo, recordMsg);
        } catch (Exception e) {
            log.error("发放疗效跟踪卡片失败message：{} e:{}", message, e);
        }
    }

    private List<SendFollowFeedbackMqMsg> filterNotPushCard(List<SendFollowFeedbackMqMsg> list){
        List<Long> cardIdList = list.stream().map(SendFollowFeedbackMqMsg::getFollowUpPlanCardId).distinct().collect(Collectors.toList());
        if (CollectionUtils.isEmpty(cardIdList)){
            return new ArrayList<>();
        }

        List<FollowUpPlanCardDetailVO> followupPlanCardByIdList = followUpCardFeignPlus.getFollowupPlanCardByIdList(cardIdList);
        if (CollectionUtils.isEmpty(followupPlanCardByIdList)){
            return new ArrayList<>();
        }

        // 创建一个包含所有cardId为0的cardStatus的map
        Set<Long> validCardIds = followupPlanCardByIdList.stream()
                .filter(card -> Objects.equals(card.getCardStatus(),FollowupPlanCardEnum.NOT_PUSH.getValue()))
                .map(FollowUpPlanCardDetailVO::getId)
                .collect(Collectors.toSet());

        // 过滤list，只保留那些cardId在validCardIds中的元素
        return list.stream()
                .filter(msg -> validCardIds.contains(msg.getFollowUpPlanCardId()))
                .collect(Collectors.toList());
    }

    private void updateImEvaluation(EfficacyFeedbackBO bo) {
        EvaluationDTO dto = new EvaluationDTO();
        dto.setMsgId(bo.getMsgId());
        dto.setFlowResultStatus(bo.getFlowFeedbackResultStatus());
        if (FlowFeedbackResultEnum.FLOW_RESULT_DURING_MEDICATION.getCode().equals(bo.getFlowFeedbackResultStatus())) {
            dto.setMedicationEndDate(com.drstrong.health.assistant.util.DateUtil.localDateConvertToStr(bo.getMedicationEndDate()));
        }
        CommonResponse<UpdateEvaluationVO> response = imServiceApi.updateEvaluationNew(dto);
        AssertUtils.notTrue(!response.isSuccess(), "调用IM修改消息结果失败");
    }

    private List<SendNewFollowEventMqMsg> buildNewFollowEventCardStatus(List<SendNewFollowEventMqMsg> list){
        List<Long> cardIdList = list.stream().map(SendNewFollowEventMqMsg::getFollowUpPlanCardId).distinct().collect(Collectors.toList());
        if (CollectionUtils.isEmpty(cardIdList)){
            return new ArrayList<>();
        }

        List<FollowUpPlanCardDetailVO> followupPlanCardByIdList = followUpCardFeignPlus.getFollowupPlanCardByIdList(cardIdList);
        if (CollectionUtils.isEmpty(followupPlanCardByIdList)){
            return new ArrayList<>();
        }

        // 创建一个包含所有cardId为0的cardStatus的map
        Set<Long> validCardIds = followupPlanCardByIdList.stream()
                .filter(card -> Objects.equals(card.getCardStatus(),FollowupPlanCardEnum.NOT_PUSH.getValue()))
                .map(FollowUpPlanCardDetailVO::getId)
                .collect(Collectors.toSet());

        // 过滤list，只保留那些cardId在validCardIds中的元素
        return list.stream()
                .filter(msg -> validCardIds.contains(msg.getFollowUpPlanCardId()))
                .collect(Collectors.toList());
    }

    private FollowupCardCheckChetVO checkSendCard(PatientGroupChatIdDTO groupInfo, SendFollowFeedbackMqMsg message, Map<String, List<PostSaleOrderDetailVO>> postSaleOrderStatus) {
        FollowupCardCheckChetVO followupCardCheckChetVO = new FollowupCardCheckChetVO();
        followupCardCheckChetVO.setCheckBoolean(Boolean.TRUE);
        //已发起售后不发送卡片
        if (CollectionUtil.isNotEmpty(postSaleOrderStatus)
                && CollectionUtil.isNotEmpty(postSaleOrderStatus.get(message.getPrescriptionSerialNumber()))) {
            log.error("发送新疗效跟踪卡片消息-已发起售后：{},followUpPlanCardId:{} ", JSON.toJSONString(postSaleOrderStatus.get(message.getPrescriptionSerialNumber())), message.getFollowUpPlanCardId());
            followupCardCheckChetVO.setCheckBoolean(Boolean.FALSE);
            followupCardCheckChetVO.setReturnMsg(FollowupPlanCardUnSendEnum.EXIST_ORDER_POSTSALE.getName());
            return followupCardCheckChetVO;
        }
        //推送时前三小时私聊群无聊天记录
        List<String> thirdTimeGroup = new ArrayList<>();
        thirdTimeGroup.add(groupInfo.getPrivateGroupId());
        thirdTimeGroup.add(groupInfo.getGroupId());
        ImChatRecordRequest request = new ImChatRecordRequest();
        request.setStartTime(DateUtil.addMinutes(new Date(), -followingCreatePlanA).getTime());
        request.setEndTime(System.currentTimeMillis());
//        request.setNotMsgTypeList(notMsgTypeList);
        request.setMsgTypeList(msgTypeList);
        request.setUcUserId(null);
        request.setGroupIds(thirdTimeGroup);
        List<ChatRecordDTO> thirdTimeChatRecordList = imFeignPro.whetherUsersChatInGroupsInfosV2(request);
        log.info("新疗效跟踪群聊一条件聊天记录：{} message：{}", thirdTimeChatRecordList, message);
        if (CollectionUtils.isNotEmpty(thirdTimeChatRecordList)) {
            log.info("推送时前三小时有聊天记录：{} message：{}", thirdTimeChatRecordList, message);
            followupCardCheckChetVO.setCheckBoolean(Boolean.FALSE);
            followupCardCheckChetVO.setReturnMsg(FollowupPlanCardUnSendEnum.THIRD_TIME_CHAT_RECORD.getName());
            return followupCardCheckChetVO;
        }
        // 判断是否有疗效判定结果
        MedicationRecom medicationRecom = recomFeignPlus.getBySerialNumbers(Collections.singleton(message.getPrescriptionSerialNumber())).get(0);
        DetermineEffectivenessReq req = new DetermineEffectivenessReq();
        req.setRecomId(medicationRecom.getId());
        if (Boolean.FALSE.equals(recomFeignPlus.systemDetermining(req))) {
            followupCardCheckChetVO.setCheckBoolean(Boolean.FALSE);
            followupCardCheckChetVO.setReturnMsg(FollowupPlanCardUnSendEnum.VALID_JUDGMENT.getName());
            return followupCardCheckChetVO;
        }
        return followupCardCheckChetVO;
    }

    private Date buildFollowUpCardSendTime(Long followUpPlanCardId) {
        FollowUpPlanCardDetailVO followupPlanCardDetail = followUpCardFeignPlus.getFollowupPlanCardDetail(followUpPlanCardId);
        if (Objects.isNull(followupPlanCardDetail)) {
            return null;
        }

        Date oldCardSendTime = followupPlanCardDetail.getCardSendTime();
        LocalDateTime cardSendTime = oldCardSendTime.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        LocalDateTime updatedSendTime = cardSendTime.plusHours(cardSendAddTime);

        // 获取配置的最新时间和明天的时间
        LocalDateTime todayLatestTime = cardSendTime.withHour(cardSendLatestTime).withMinute(0).withSecond(0).withNano(0);
        LocalDateTime tomorrowTime = cardSendTime.plusDays(1).withHour(cardSendTomorrowTime).withMinute(0).withSecond(0).withNano(0);

        // 判断如果更新后的时间超过了当天的限制时间，则设置为第二天的时间
        if (updatedSendTime.isAfter(todayLatestTime)) {
            updatedSendTime = tomorrowTime;
        }

        // 转换为 Date 对象并返回
        return Date.from(updatedSendTime.atZone(ZoneId.systemDefault()).toInstant());
    }

    /**
     * 判断是否为最后一次满意度评价
     * @deprecated 工单机制优化去掉此逻辑
     */
    @Deprecated
    private void checkLastPatientSubmitSatisfactionEvaluation(SatisfactionEvaluationBO bo){
        DaSatisfactionEvaluation daSatisfactionEvaluation = evaluationService.getOne(
                Wrappers.<DaSatisfactionEvaluation>lambdaQuery()
                        .eq(DaSatisfactionEvaluation::getUcPatientId, bo.getUcPatientId())
                        .orderByDesc(DaSatisfactionEvaluation::getCreatedAt,DaSatisfactionEvaluation::getId)
                        .last("LIMIT 1")
        );
        Assert.isTrue(Objects.equals(bo.getId(),daSatisfactionEvaluation.getId()),
                ()->new BusinessException("评价已过期"));
    }

    @Override
    public Boolean patientSubmitSatisfactionEvaluation(SatisfactionEvaluationBO bo) {
        //增加幂等
        String privateRedisKey = RedisKeyGenerator.genSatisfactionEvaluationRedisLockKey(bo.getId());
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(privateRedisKey, privateRedisKey, satisfactionEvaluationRedisKey, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.info("修改满意度评价结果重复消费id：{}", bo.getId());
            throw new BusinessException("您已进行过评价，请勿重复点击");
        }
        //判断是否存在评价过
        DaSatisfactionEvaluation evaluationServiceById = evaluationService.getById(bo.getId());
        if (Objects.nonNull(evaluationServiceById) && Objects.equals(evaluationServiceById.getEvaluateStatus(), SatisfactionEvaluationConstant.ALREADY_EVALUATION)) {
            throw new BusinessException("您已进行过评价，请勿重复点击");
        }

        //checkLastPatientSubmitSatisfactionEvaluation(bo);
        //修改满意度评价结果
        boolean result = evaluationService.update(
                Wrappers.<DaSatisfactionEvaluation>lambdaUpdate()
                        .eq(DaSatisfactionEvaluation::getId, bo.getId())
                        .set(DaSatisfactionEvaluation::getEvaluateResult, bo.getEvaluateResult())
                        .set(DaSatisfactionEvaluation::getEvaluateTime, DateUtil.getCurrentDate())
                        .set(DaSatisfactionEvaluation::getEvaluateStatus, SatisfactionEvaluationConstant.ALREADY_EVALUATION)
        );
        if (result) {
            //修改im消息
            EvaluationDTO dto = new EvaluationDTO();
            dto.setMsgId(bo.getMsgId());
            dto.setEvaluateResult(bo.getEvaluateResult());
            CommonResponse<Void> response = imServiceApi.efficacyEvaluation(dto);
            //发送评价消息
            SatisfactionEvaluationMessage message = new SatisfactionEvaluationMessage();
            message.setId(bo.getId());
            message.setEvaluateResult(bo.getEvaluateResult());
            message.setPrivateGroupId(bo.getPrivateGroupId());
            message.setUcPatientId(bo.getUcPatientId());
            // 调用结算中心
            this.preBatchTrigger(bo.getId());
            CommonResponse<MsgVO> msgResp = imServiceApi.sendCustomMessageToGroupByAdmin(bo.getPrivateGroupId(), String.valueOf(MsgTypeEnum.SATISFACTION_EVALUATION.getBusinessType()), JacksonUtils.beanToMap(message));
            log.info("患者提交满意度评价,msgResp:{}", msgResp.getData());

            //更新疗效判定工单为有效
            updateEffectivenessTrackWorkOrder(bo.getId(),bo.getEvaluateResult());
        }
        return result;
    }

    public void preBatchTrigger(Long id) {
        if (Objects.isNull(id)) {
            return;
        }
        Wrapper<DaEvaluationWorkOrder> queryWrapper = Wrappers.<DaEvaluationWorkOrder>lambdaQuery()
                .eq(DaEvaluationWorkOrder::getEvaluationId, id);
        Set<Long> workOrderIds = daEvaluationWorkOrderService.list(queryWrapper).stream().map(DaEvaluationWorkOrder::getWorkOrderId).collect(Collectors.toSet());
        log.info("发起满意度结算工单，workOrderIds:{}", JSONObject.toJSONString(workOrderIds));
        ArrayList<CalculateTriggerRequest> calculateTriggerRequests = new ArrayList<>();
        for (Long workOrderId : workOrderIds) {
            CalculateTriggerRequest request = new CalculateTriggerRequest();
            request.setBusinessId(String.valueOf(workOrderId));
            request.setCalculateType(CalculateTypeEnum.SATISFACTION_EVALUATION_NUM.getValue());
            request.setCalculateCode(CalculateTypeEnum.SATISFACTION_EVALUATION_NUM.getValue());
            request.setCalculateTypeCode(CalculateTypeEnum.SATISFACTION_EVALUATION_NUM.getValue());
            request.setInterfaceType(InterfaceTypeEnum.WORK_ORDER_PERFORMANCE.getInterfaceType());
            calculateTriggerRequests.add(request);
            CalculateTriggerRequest request2 = new CalculateTriggerRequest();
            request2.setBusinessId(String.valueOf(workOrderId));
            request2.setCalculateType(CalculateTypeEnum.DISSATISFACTION_EVALUATION_NUM.getValue());
            request2.setCalculateCode(CalculateTypeEnum.DISSATISFACTION_EVALUATION_NUM.getValue());
            request2.setCalculateTypeCode(CalculateTypeEnum.DISSATISFACTION_EVALUATION_NUM.getValue());
            request2.setInterfaceType(InterfaceTypeEnum.WORK_ORDER_PERFORMANCE.getInterfaceType());
            calculateTriggerRequests.add(request2);
        }
        log.info("调用结算中心，request:{}", JSONObject.toJSONString(calculateTriggerRequests));
        calculateApi.preBatchTrigger(calculateTriggerRequests);

//        CompletableFuture.supplyAsync(() -> {
//            try {
//                retryer.call(() -> calculateApi.preBatchTrigger(calculateTriggerRequests).isSuccess());
//            } catch (ExecutionException e) {
//                log.error("发起满意度结算，运行时异常：{}", e.getMessage());
//                throw new RuntimeException(e);
//            } catch (RetryException e) { // 超过指定的重试次数、超过的最大等待时间或超过重试时间就会抛这个异常
//                log.error("重试失败：{}", e.getMessage());
//                throw new RuntimeException(e);
//            }
//            return null;
//        });
    }

    private void updateEffectivenessTrackWorkOrder(Long id, Integer evaluateResult) {
        log.info("更新新疗效判定工单满意度评价id：{} evaluateResult：{}", id, evaluateResult);
        if (!Objects.equals(evaluateResult, EvaluateResultEnum.VERY_SATISFIED.getValue())) {
            return;
        }
        //根据满意度卡片查询关联工单，如果是32的新疗效跟踪工单，则新增有效
        LambdaQueryWrapper<DaEvaluationWorkOrder> queryWrapper = Wrappers.<DaEvaluationWorkOrder>lambdaQuery()
                .eq(DaEvaluationWorkOrder::getEvaluationId, id)
                .eq(DaEvaluationWorkOrder::getDelFlag, ScheduleConstant.NO_DEL_FLAG)
                .eq(DaEvaluationWorkOrder::getBusinessType, WorkOrderBusinessType.EFFECTIVENESS_TRACK.getCode());
        List<DaEvaluationWorkOrder> list = daEvaluationWorkOrderService.list(queryWrapper);
        log.info("新疗效判定，需要更新的工单：{}", list);
        if (CollectionUtils.isEmpty(list)) {
            log.info("更新新疗效判定，未查询到工单id：{} evaluateResult：{}", id, evaluateResult);
            return;
        }
        List<Long> workOrderIdList = list.stream().map(DaEvaluationWorkOrder::getWorkOrderId).distinct().collect(Collectors.toList());
        cn.strong.common.base.Result<List<WorkOrderInfoRespDto>> queryWorkOrderByIds = workOrderCenterFeignClient.queryWorkOrderByIds(workOrderIdList);
        log.info("新疗效判定，查询工单信息：{}", JSON.toJSONString(queryWorkOrderByIds));
        if (Boolean.FALSE.equals(queryWorkOrderByIds.getSuccess()) || CollectionUtils.isEmpty(queryWorkOrderByIds.getData())) {
            log.info("新疗效判定，查不到工单信息id：{} evaluateResult：{} workOrderIdList：{}", id, evaluateResult, workOrderIdList);
            return;
        }
        List<WorkOrderInfoRespDto> workOrderList = queryWorkOrderByIds.getData();
        for (WorkOrderInfoRespDto workOrder : workOrderList) {
            if (!Objects.equals(workOrder.getState(), WorkOrderStateTypeEnum.FINISHED.getCode())) {
                continue;
            }
            //获取完成工单的健管
            List<WorkOrderProcessingLogRespDto> processLogList = workOrderCenterFeignPlus.queryWorkOrderProcessById(workOrder.getId());
            log.info("新疗效判定，获取健管日志workId:{} processLogList:{}", workOrder.getId(), processLogList);
            if (CollectionUtils.isEmpty(processLogList)) {
                log.error("新疗效判定，获取不到健管日志workId：{} workOrder:{}", workOrder.getId(), JSONObject.toJSONString(workOrder));
                continue;
            }
            Set<String> erpIdSet = processLogList.stream().filter(item -> Objects.equals(item.getOperateAction(), OperateActionEnum.ASSISTANT_COMPLETE.getCode())).map(WorkOrderProcessingLogRespDto::getOperateErpSn).collect(Collectors.toSet());
            log.info("新疗效判定，获取健管erpSn:{} processLogList:{}", erpIdSet, processLogList);
            if (CollUtil.isEmpty(erpIdSet)) {
                log.error("新疗效判定，找不到erpSn：{} workOrder:{}", erpIdSet, JSONObject.toJSONString(workOrder));
                continue;
            }
            List<DaDoctorAssistantVO> daDoctorAssistantVOList = workOrderEventParent.selectByErpIdList(new ArrayList<>(erpIdSet));
            if (CollUtil.isEmpty(daDoctorAssistantVOList)) {
                log.error("新疗效判定获取不到健管信息erpIdSet：{} workOrder:{}", erpIdSet, JSONObject.toJSONString(workOrder));
                continue;
            }
            WorkCompleteMsg workCompleteMsg = new WorkCompleteMsg();
            workCompleteMsg.setId(workOrder.getId());
            workCompleteMsg.setUcCompleteDoctorAssistantId(daDoctorAssistantVOList.get(0).getUcUserId());
            workCompleteMsg.setBusinessType(WorkOrderBusinessType.EFFECTIVENESS_EVAL.getCode());
            workCompleteMsg.setCompleteTime(new Date());
            HealthExtraInfo info = JSON.parseObject(workOrder.getExtraInfo(), HealthExtraInfo.class);
            effectiveWorkService.doIsValid(workCompleteMsg, info);
        }
    }


    private static Pattern p=Pattern.compile("\\d+");
    private FollowupPlanToBeConfirmedMqMsg buildFollowupPlanCardToBeConfirmedMqMsg(Long followUpPlanCardId, Integer result, Integer createType){
        CommonResponse<FollowUpPlanCardDetailVO> response = followFeignClient.getFollowupPlanCardDetail(followUpPlanCardId);
        if(!response.isSuccess() || Objects.isNull(response.getData())){
            return null;
        }
        FollowUpPlanCardDetailVO detailVO = response.getData();
        FollowupPlanToBeConfirmedMqMsg mqMsg = new FollowupPlanToBeConfirmedMqMsg();
        PatientGroupChatIdDTO groupInfo = workOrderEventParent.getGroupInfo(detailVO.getUcPatientId(), detailVO.getUcDoctorId());
        mqMsg.setUcDoctorId(detailVO.getUcDoctorId());
        mqMsg.setUcPatientId(detailVO.getUcPatientId());
        mqMsg.setDoctorPatientGroupId(groupInfo.getGroupId());
        mqMsg.setAssistantPatientGroupId(groupInfo.getPrivateGroupId());
        mqMsg.setSerialNumber(detailVO.getSerialNumber());
        mqMsg.setMedicationScheduleId(detailVO.getMedicationScheduleId());
        if(Objects.nonNull(result)){
            mqMsg.setFlowResultStatus(result);
        }

        String str = detailVO.getCardName();
        Matcher matcher = p.matcher(str);
        String num = null;
        while (matcher.find()){
            num = matcher.group();
        }
        mqMsg.setFollowingTimes(Objects.isNull(num) ? null : Integer.valueOf(num));
        mqMsg.setCreateType(createType);
        mqMsg.setBadFollowUpPlanCardId(followUpPlanCardId);
        return mqMsg;
    }

    private FollowupPlanToBeConfirmedMqMsg buildFollowupPlanToBeConfirmedMqMsg(Long followUpPlanId, Long followUpPlanFlowId, Integer result, Integer createType){
        CommonResponse<FollowUpPlanDetailVO> response = followupServiceApi.cmsFollowUpPlanDetail(followUpPlanId);
        if(!response.isSuccess() || Objects.isNull(response.getData())){
            return null;
        }
        FollowUpPlanDetailVO detailVO = response.getData();
        FollowupPlanToBeConfirmedMqMsg mqMsg = new FollowupPlanToBeConfirmedMqMsg();
        PatientGroupChatIdDTO groupInfo = workOrderEventParent.getGroupInfo(detailVO.getUcPatientId(), detailVO.getUcDoctorId());
        mqMsg.setDoctorId(detailVO.getDoctorId());
        mqMsg.setUcDoctorId(detailVO.getUcDoctorId());
        mqMsg.setUcDoctorName(detailVO.getDoctorName());
        mqMsg.setPatientId(detailVO.getPatientId());
        mqMsg.setUcPatientId(detailVO.getUcPatientId());
        mqMsg.setUcPatientName(detailVO.getPatientName());
        mqMsg.setDoctorPatientGroupId(groupInfo.getGroupId());
        mqMsg.setAssistantPatientGroupId(groupInfo.getPrivateGroupId());
        mqMsg.setPrescriptionId(detailVO.getPrescriptionId());
        mqMsg.setSerialNumber(detailVO.getSerialNumber());
        mqMsg.setFollUpPlanIds(Arrays.asList(detailVO.getFollowupPlanId()));
        mqMsg.setFollUpPlanId(detailVO.getFollowupPlanId());
        if(Objects.nonNull(result)){
            mqMsg.setFlowResultStatus(result);
        }
        List<FollowUpPlanFlowVO> flows = detailVO.getFollowUpPlanFlows();
        flows = flows.stream().filter(f -> Objects.equals(followUpPlanFlowId, f.getId())).collect(Collectors.toList());
        Integer times = 0;
        if(CollectionUtils.isNotEmpty(flows)){
            times = Arrays.stream(flows.get(0).getFlowName().split("\\D+"))
                    .filter(s -> !s.isEmpty())
                    .mapToInt(Integer::parseInt)
                    .findFirst()
                    .orElse(0);
        }
        mqMsg.setRemark(detailVO.getFollowupPlanId() + "," + followUpPlanFlowId + "," + times);
        mqMsg.setCreateType(createType);
        return mqMsg;
    }

    @Override
    public void followUpReminderSendGzhMsg(LocalDate localDate, Integer reminderType) throws UnsupportedEncodingException {

        log.info("复诊提醒任务执行localDate:{}, reminderType:{}", localDate, reminderType);

        List<CureReserveWorkOrderDTO> reserveDtoList = cureFeignPlus.getToConsultCureReservesByDate(localDate);
        if (CollUtil.isEmpty(reserveDtoList)) {
            log.info("待就诊复诊预约为空, localDate:{}", localDate);
            return;
        }

        log.info("待就诊预约单记录：{}", reserveDtoList);

        //复诊日期正序排序
        reserveDtoList = reserveDtoList.stream().sorted(Comparator.comparing(CureReserveWorkOrderDTO::getReserveDate)).collect(Collectors.toList());
        for (CureReserveWorkOrderDTO dto : reserveDtoList) {

            Long ucPatientId = dto.getUcPatientId();
            Long ucDoctorId = dto.getUcDoctorId();

            //患者-医生是否存在未完成有效扫码工单，有则不推送复诊提醒消息
            QueryWorkOrderListReq req = new QueryWorkOrderListReq();
            req.setUcDoctorId(ucDoctorId);
            req.setUcPatientId(ucPatientId);
            req.setBusinessType(WorkOrderBusinessType.EFFECTIVE_SCAN_CODE.getCode());
            req.setStates(Stream.of(
                    WorkOrderStateTypeEnum.INIT.getCode(),
                    WorkOrderStateTypeEnum.TO_BE_ALLOCATE.getCode(),
                    WorkOrderStateTypeEnum.PENDING.getCode(),
                    WorkOrderStateTypeEnum.DOING.getCode()).collect(Collectors.toSet())
            );
            List<WorkOrderInfoResp> respList = workOrderCenterFeignPlus.queryList(req);
            if (CollUtil.isNotEmpty(respList)) {
                log.info("存在未完成的有效扫码工单，不推送复诊提醒消息,respList:{},reserveSn:{}", respList, dto.getReserveSn());
                continue;
            }
            //代表是下午的公众号提醒需要修改业务，假如用户已读的话就不用去发送公众号提醒
            if (reminderType == 2) {
                log.info("进入 PM 分支, 准备读取 aiAgentMsgKey");
                // 检查是否读ai的第一条消息
                String aiAgentMsgKey = RedisKeyGenerator.genAiAgentMsgKey(
                        ucDoctorId,
                        ucPatientId,
                        AiSceneActiveTriggerTypeEnum.FOLLOWUP_REMINDER_ISSUANCE.getCode(),
                        String.valueOf(dto.getCureReserveId()));
                //消息id
                Object id = redisTemplate.opsForValue().get(aiAgentMsgKey);
                if (id ==null) {
                    log.info("aiAgentMsgKey 未命中, 跳过");
                    continue;
                }
                Long msgId = (Long) id;
               // Long msgId = Long.valueOf((String) id);
                //构造请求参数，判断消息是否已读
                ImMsgReadRequest readRequest = new ImMsgReadRequest();
                readRequest.setMsgId(msgId);
                readRequest.setReadPerson(UserUtil.getEmUserId(ucPatientId,UserTypeEnum.PATIENT));
                Boolean hasRead = imFeignPro.getMsgHasItBeenRead(readRequest);
                if (BooleanUtil.isTrue(hasRead)) {
                    log.info("AI消息已读，停止发送公众号提醒, msgId:{}, ucPatientId:{}, ucDoctorId:{}", msgId, ucPatientId, ucDoctorId);
                    continue;
                }
                log.info("AI消息未读，继续发送公众号提醒, msgId:{}, ucPatientId:{}, ucDoctorId:{}", msgId, ucPatientId, ucDoctorId);
            }

            String key = RedisKeyGenerator.genReminderFollowUpVisitsToPatient(ucPatientId, ucDoctorId);
            Boolean hasKey = redisTemplate.hasKey(key);
            if (BooleanUtil.isTrue(hasKey)) {
                Integer value = (Integer) redisTemplate.opsForValue().get(key);
                if (ObjectUtil.equals(reminderType, value)) {
                    log.info("存在多条预约记录，只推送一条,ucPatientId:{},ucDoctorId:{},key:{}, value:{}", ucPatientId, ucDoctorId, key, value);
                    continue;
                }
            }

            TemplateMessageVO messageVO = new TemplateMessageVO();
            CureReserveGzhMsgRemindBO vo = BeanUtil.copyProperties(dto, CureReserveGzhMsgRemindBO.class);
            if (ObjectUtil.equals(dto.getRevisitType(), CureReserveConstant.REVISIT_TYPE_ONLINE)) {
                //线上跳转IM页面
                GroupBaseInfoVO groupBaseInfoVO = impRemotePlus.getGroupBaseInfoByBusinessInfo(ucDoctorId, String.valueOf(ucPatientId), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
                if (ObjectUtil.isNull(groupBaseInfoVO)) {
                    continue;
                }
                vo.setTargetPage(String.format(CureReserveGzhMsgRemindBO.GROUP_CHAT_ROOM_PAGE_URL, URLEncoder.encode(String.format(MsgContentConstant.GROUP_CHAT_TITLE, dto.getDoctorName()), "UTF-8"), UserUtil.getEmUserId(ucPatientId, UserTypeEnum.PATIENT), groupBaseInfoVO.getGroupId()));
            } else if (ObjectUtil.equals(dto.getRevisitType(), CureReserveConstant.REVISIT_TYPE_OFFLINE)) {
                //线下跳转预约详情页
                vo.setTargetPage(String.format(CureReserveGzhMsgRemindBO.REGISTER_DETAIL_PAGE_URL, dto.getCureReserveId()));
            } else {
                log.warn("复诊预约提醒类型异常,data:{}", JSONUtil.toJsonStr(dto));
                continue;
            }
            vo.setReserveDate(String.format(MsgContentConstant.CONSULTATION_REMINDER_MSG, ObjectUtil.equals(dto.getRevisitType(), CureReserveConstant.REVISIT_TYPE_ONLINE) ?
                    MsgContentConstant.ONLINE_CONSULTATION : MsgContentConstant.OUTPATIENT_SERVICE, getReserveFormatDate(dto.getReserveDate())));
            messageVO.setPlatformId(MsgContentConstant.PATIENT_PUSH_PLATFORMID);
            messageVO.setTemplateId(MsgContentConstant.FOLLOW_UP_REMINDER_TEMPLATE_ID);
            messageVO.setParamData(JSONUtil.toJsonStr(vo));
            patientFeignPlus.sendGzhMsgNew(messageVO);
            redisTemplate.opsForValue().set(key, reminderType, cn.hutool.core.date.DateUtil.between(DateUtil.getCurrentDate(), cn.hutool.core.date.DateUtil.endOfDay(DateUtil.getCurrentDate()), DateUnit.SECOND), TimeUnit.SECONDS);
        }
    }

    @Override
    public void sendNewFollowingCard(LocalDateTime now, List<Long> ucDoctorIds) {
        try {
            log.info("发送新疗效跟踪卡片消息now：{} ucDoctorIds:{}", now, ucDoctorIds);
            //根据日期查询疗效跟踪卡片,测试使用，如果有doctorIds，只限制这几个医生可以生成。
            List<FollowUpPlanCardDetailVO> followupPlanCardListByDateAndDoctors = followUpCardFeignPlus.getFollowupPlanCardListByDateAndDoctors(now, ucDoctorIds, FlowCardTypeEnum.EFFICACY_TRACKING.getValue());
            if (CollectionUtils.isEmpty(followupPlanCardListByDateAndDoctors)) {
                return;
            }

            List<SendNewFollowEventMqMsg> sendNewFollowEventMqMsgs = new ArrayList<>();
            for (FollowUpPlanCardDetailVO cardDetailVO : followupPlanCardListByDateAndDoctors) {
                SendNewFollowEventMqMsg message = new SendNewFollowEventMqMsg();
                message.setFollowUpPlanCardId(cardDetailVO.getId());
                message.setUcPatientId(cardDetailVO.getUcPatientId());
                message.setUcDoctorId(cardDetailVO.getUcDoctorId());
                message.setMedicationScheduleId(cardDetailVO.getMedicationScheduleId());
                message.setSerialNumbers(cardDetailVO.getSerialNumber());
                sendNewFollowEventMqMsgs.add(message);
            }
            // 按照 cardSendLimitSize 拆分数据
            int totalSize = sendNewFollowEventMqMsgs.size();
            int partitionCount = (int) Math.ceil((double) totalSize / cardSendLimitSize);

            for (int i = 0; i < partitionCount; i++) {
                int fromIndex = i * cardSendLimitSize;
                int toIndex = Math.min(fromIndex + cardSendLimitSize, totalSize);
                List<SendNewFollowEventMqMsg> partition = sendNewFollowEventMqMsgs.subList(fromIndex, toIndex);
                // 处理分组后的数据
                processPartition(partition, i * planCardSendSeconds, i);
            }

        } catch (Exception e) {
            log.error("发送新疗效跟踪卡片失败now：{} ucDoctorIds:{}", now, ucDoctorIds);
        }
    }

    private void processPartition(List<SendNewFollowEventMqMsg> partition, Integer delaySeconds, Integer sendPartitionNum) {
        // 处理拆分后的每一份数据
        log.info("新疗效跟踪卡片-处理一份拆分数据，共 {} 条", partition.size());
        SendNewFollowUpPlanCardEventMqMsg sendNewFollowUpPlanCardEventMqMsg = new SendNewFollowUpPlanCardEventMqMsg();
        sendNewFollowUpPlanCardEventMqMsg.setList(partition);
        sendNewFollowUpPlanCardEventMqMsg.setSendPartitionNum(sendPartitionNum);
        // 在这里实现实际的处理逻辑，发送消息到队列
        mqMessageHandler.sendSelfDefineDelayMsg(planCardSendTopic, null, delaySeconds, sendNewFollowUpPlanCardEventMqMsg);
    }

    private void updateFollowupPlanCardStatus(Long cardId, Integer sendStatus, String msgId, String unSendReason, Date updateSendTime) {
        FollowUpPlanCardUpdateVO followUpPlanCardUpdateVO = new FollowUpPlanCardUpdateVO();
        followUpPlanCardUpdateVO.setCardId(cardId);
        followUpPlanCardUpdateVO.setCardStatus(sendStatus);
        followUpPlanCardUpdateVO.setCardMsgId(msgId);
        followUpPlanCardUpdateVO.setUnSendReason(unSendReason);
        followUpPlanCardUpdateVO.setUpdateSendTime(updateSendTime);
        followFeignClient.updateFollowupPlanCardStatus(followUpPlanCardUpdateVO);
    }

    @Override
    public void sendFollowingFeedbackCard(FollowupFeedbackPlanSendDTO dto) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime localDateTime = StringUtils.isBlank(dto.getParam()) ? LocalDateTime.of(LocalDate.now(), LocalTime.of(10, 0, 0)) : LocalDateTime.parse(dto.getParam(), formatter);
        List<FollowUpPlanCardDetailVO> cardDetailVOS = followUpCardFeignPlus.getFollowupPlanCardListByDateAndDoctors(localDateTime, dto.getUcDoctorIds(), FollowUpCardTypeEnum.EFFICACY_FEEDBACK.getValue());
        if (CollectionUtils.isEmpty(cardDetailVOS)) {
            return;
        }
        List<SendFollowFeedbackMqMsg> sendNewFollowEventMqMsgs = new ArrayList<>();
        for (FollowUpPlanCardDetailVO cardDetailVO : cardDetailVOS) {
            SendFollowFeedbackMqMsg message = new SendFollowFeedbackMqMsg();
            message.setFollowUpPlanCardId(cardDetailVO.getId());
            message.setUcPatientId(cardDetailVO.getUcPatientId());
            message.setUcDoctorId(cardDetailVO.getUcDoctorId());
            message.setMedicationScheduleId(cardDetailVO.getMedicationScheduleId());
            message.setPrescriptionSerialNumber(cardDetailVO.getSerialNumber());
            sendNewFollowEventMqMsgs.add(message);
        }
        // 按照 cardSendLimitSize 拆分数据
        int totalSize = sendNewFollowEventMqMsgs.size();
        int partitionCount = (int) Math.ceil((double) totalSize / cardSendLimitSize);

        for (int i = 0; i < partitionCount; i++) {
            int fromIndex = i * cardSendLimitSize;
            int toIndex = Math.min(fromIndex + cardSendLimitSize, totalSize);
            List<SendFollowFeedbackMqMsg> partition = sendNewFollowEventMqMsgs.subList(fromIndex, toIndex);
            // 处理分组后的数据
            feedbackCardProcessPartition(partition, i * planCardSendSeconds);
        }

    }

    private void feedbackCardProcessPartition(List<SendFollowFeedbackMqMsg> partition, Integer delaySeconds) {
        // 处理拆分后的每一份数据
        log.info("疗效反馈卡片-处理一份拆分数据，共 {} 条", partition.size());
        SendFollowFeedbackCardEventMqMsg sendNewFollowUpPlanCardEventMqMsg = new SendFollowFeedbackCardEventMqMsg();
        sendNewFollowUpPlanCardEventMqMsg.setList(partition);
        // 在这里实现实际的处理逻辑，发送消息到队列
        mqMessageHandler.sendSelfDefineDelayMsg(sendFollowFeedbackTopic, null, delaySeconds, sendNewFollowUpPlanCardEventMqMsg);
    }

    private FollowupCardCheckChetVO checkChetRecordMsgAndLastOne(PatientGroupChatIdDTO groupInfo, SendNewFollowEventMqMsg message, Map<String, List<PostSaleOrderDetailVO>> postSaleOrderStatus){
        FollowupCardCheckChetVO followupCardCheckChetVO = new FollowupCardCheckChetVO();
        followupCardCheckChetVO.setCheckBoolean(Boolean.TRUE);

        //已发起售后不发送卡片
        if (CollectionUtil.isNotEmpty(postSaleOrderStatus)
                && CollectionUtil.isNotEmpty(postSaleOrderStatus.get(message.getSerialNumbers()))) {
            log.error("发送新疗效跟踪卡片消息-已发起售后：{},followUpPlanCardId:{} ", JSON.toJSONString(postSaleOrderStatus.get(message.getSerialNumber())),message.getFollowUpPlanCardId());
            followupCardCheckChetVO.setCheckBoolean(Boolean.FALSE);
            followupCardCheckChetVO.setReturnMsg(FollowupPlanCardUnSendEnum.EXIST_ORDER_POSTSALE.getName());
            return followupCardCheckChetVO;
        };

        //推送时前三小时私聊群无聊天记录
        List<String> thirdTimeGroup = new ArrayList<>();
        thirdTimeGroup.add(groupInfo.getPrivateGroupId());
        thirdTimeGroup.add(groupInfo.getGroupId());
        ImChatRecordRequest request = new ImChatRecordRequest();
        request.setStartTime(DateUtil.addMinutes(new Date(), -followingCreatePlanA).getTime());
        request.setEndTime(System.currentTimeMillis());
//        request.setNotMsgTypeList(notMsgTypeList);
        request.setMsgTypeList(msgTypeList);
        request.setUcUserId(null);
        request.setGroupIds(thirdTimeGroup);
        List<ChatRecordDTO> thirdTimeChatRecordList = imFeignPro.whetherUsersChatInGroupsInfosV2(request);
        log.info("新疗效跟踪群聊一条件聊天记录：{} message：{}", thirdTimeChatRecordList, message);
        if (CollectionUtils.isNotEmpty(thirdTimeChatRecordList)) {
            log.info("推送时前三小时有聊天记录：{} message：{}", thirdTimeChatRecordList, message);
            followupCardCheckChetVO.setCheckBoolean(Boolean.FALSE);
            followupCardCheckChetVO.setReturnMsg(FollowupPlanCardUnSendEnum.THIRD_TIME_CHAT_RECORD.getName());
            return followupCardCheckChetVO;
        }
        return followupCardCheckChetVO;
    }

    private String getReserveFormatDate(Date reserveDate) {
        SimpleDateFormat sdf = new SimpleDateFormat(DateUtil.DATE_FORMAT_A, Locale.CHINESE);
        return sdf.format(reserveDate);
    }

    @Override
    public void recommendDoctorSearchTraceRecord(RecommendDoctorSearchTraceRecordReq request) {
        MedicalGuideRecordEntity medicalGuideRecordEntity = medicalGuideRecordService.getByWorkOrderId(request.getWorkOrderId());
        if (Objects.isNull(medicalGuideRecordEntity) || StrUtil.isEmpty(medicalGuideRecordEntity.getSummaryId())) {
            return;
        }
        ChatSummaryInfoVO chatSummaryInfoVO = imServiceApi.getChatSummary(medicalGuideRecordEntity.getSummaryId()).getData();
        if (Objects.isNull(chatSummaryInfoVO)) {
            return;
        }
        GuideResultChatSummary guideResultChatSummary = JSON.parseObject(chatSummaryInfoVO.getContents(), GuideResultChatSummary.class);
        Boolean useAIRecommendFlag = (Objects.nonNull(guideResultChatSummary.getAddressId()) && guideResultChatSummary.getAddressId() > 0L && guideResultChatSummary.getAddressId().equals(request.getCityId())) ||
                (Objects.nonNull(guideResultChatSummary.getDepartmentId()) && guideResultChatSummary.getDepartmentId() > 0L && guideResultChatSummary.getDepartmentId().equals(request.getDepartmentId())) ||
                (StrUtil.isNotEmpty(guideResultChatSummary.getIntentionMedicalDoctor()) && ObjectUtil.notEqual(guideResultChatSummary.getIntentionMedicalDoctor(), "无") && guideResultChatSummary.getIntentionMedicalDoctor().equals(request.getName()));
        //数据埋点
        PatientGuideTraceEventReq patientGuideTraceEventReq = PatientGuideTraceEventReq.builder()
                .ucPatientId(medicalGuideRecordEntity.getUcPatientId())
                .eventType(PatientGuideTraceEventTypeEnum.RECOMMEND_DOCTOR_SEARCH.getValue())
                .bussinessType(PatientGuideTraceEventTypeEnum.RECOMMEND_DOCTOR_SEARCH.getValue())
                .bussinessId(request.getWorkOrderId().toString())
                .name(request.getName())
                .hospitalName(request.getHospitalName())
                .departmentID(request.getDepartmentId())
                .cityId(request.getCityId())
                .useAIRecommendFlag(useAIRecommendFlag)
                .build();
        eventTraceSDK.preSaveBusinessEventRecord(new PatientGuideTraceEvent(), new PatientGuideTraceEventRecordFactory(patientGuideTraceEventReq, medicalGuideRecordEntity));
    }

    /**
     * 过滤掉已存在的医患数据
     */
    private <T> void filterExistingFollowupData(List<T> list, Function<T, Long> getUcDoctorId, Function<T, Long> getUcPatientId) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }

        // **获取查询参数**
        List<Long> ucDoctorIds = list.stream()
                .map(getUcDoctorId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        List<Long> ucPatientIds = list.stream()
                .map(getUcPatientId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(ucDoctorIds) || CollectionUtils.isEmpty(ucPatientIds)) {
            return;
        }

        // 调用查询接口
        PatientFollowupSevenDayQueryDTO queryDTO = new PatientFollowupSevenDayQueryDTO();
        queryDTO.setUcDoctorIds(ucDoctorIds);
        queryDTO.setUcPatientIds(ucPatientIds);
        List<Integer> collect = Arrays.stream(patientFollowStatus.split(","))
                .map(Integer::parseInt)
                .collect(Collectors.toList());
        queryDTO.setPhaseStatus(collect);
        List<PatientFollowupSevenDayQueryVO> existingFollowups = userFeignPlus.patientFollowPhaseForBeforeAfterSevenDay(queryDTO);

        if (CollectionUtils.isEmpty(existingFollowups)) {
            return;
        }

        // 构建已存在的医患组合
        Set<String> existingPairs = existingFollowups.stream()
                .map(vo -> vo.getUcDoctorId() + "_" + vo.getUcPatientId())
                .collect(Collectors.toSet());

        // 过滤 list，将已存在的医患组合移除
        List<T> toRemove = list.stream()
                .filter(msg -> existingPairs.contains(getUcDoctorId.apply(msg) + "_" + getUcPatientId.apply(msg)))
                .collect(Collectors.toList());

        // 如果有符合条件的数据，需要移除并更新
        if (!toRemove.isEmpty()) {
            // 先移除符合条件的记录
            list.removeAll(toRemove);

            // 更新符合条件的数据
            log.info("存在心身临观数据，取消发放：{}",toRemove);
            updateFollowUpPlanCardToCancelPush(toRemove, FollowupPlanCardUnSendEnum.MIND_BODY_FORM_EXISTS.getName());
        }
    }

    private <T> void filterExistingHospitalFollowupData(List<T> list, Function<T, Long> getUcDoctorId, Function<T, Long> getUcPatientId) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }

        // **获取查询参数**
        List<Long> ucDoctorIds = list.stream()
                .map(getUcDoctorId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        List<Long> ucPatientIds = list.stream()
                .map(getUcPatientId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(ucDoctorIds) || CollectionUtils.isEmpty(ucPatientIds)) {
            return;
        }

        // 调用查询接口
        HospitalFollowupPlanCardRequest queryDTO = new HospitalFollowupPlanCardRequest();
        queryDTO.setUcDoctorIdList(ucDoctorIds);
        queryDTO.setUcPatientIdList(ucPatientIds);
        List<Integer> collect = Arrays.stream(hospitalFollowupStatusList.split(","))
                .map(Integer::parseInt)
                .collect(Collectors.toList());
        queryDTO.setFollowStatusList(collect);
        //开始结束时间构造
        LocalDate today = LocalDate.now();
        LocalDateTime startTime = today.minusDays(beforePlanCardDay).atStartOfDay();
        LocalDateTime endTime = today.plusDays(afterPlanCardDay).atTime(LocalTime.MAX);
        queryDTO.setStartTime(startTime);
        queryDTO.setEndTime(endTime);
        List<HospitalFollowupWorkOrderResponse> existingFollowups = thirdPartyClientPlus.getPlanDetailListForPlanCard(queryDTO);

        if (CollectionUtils.isEmpty(existingFollowups)) {
            return;
        }

        // 构建已存在的医患组合
        Set<String> existingPairs = existingFollowups.stream()
                .map(vo -> vo.getUcDoctorId() + "_" + vo.getUcPatientId())
                .collect(Collectors.toSet());

        // 过滤 list，将已存在的医患组合移除
        List<T> toRemove = list.stream()
                .filter(msg -> existingPairs.contains(getUcDoctorId.apply(msg) + "_" + getUcPatientId.apply(msg)))
                .collect(Collectors.toList());

        // 如果有符合条件的数据，需要移除并更新
        if (!toRemove.isEmpty()) {
            // 先移除符合条件的记录
            log.info("存在随访任务，取消发放：{}",toRemove);
            list.removeAll(toRemove);

            //更新为取消推送
            updateFollowUpPlanCardToCancelPush(toRemove, FollowupPlanCardUnSendEnum.HOSPITAL_FOLLOWUP_PLAN_EXISTS.getName());
        }
    }


    /**
     * 过滤 SendNewFollowEventMqMsg 中已存在的医患数据，并更新为取消推送
     */
    private void filterExistingFollowupDataForNewFollowEvent(List<SendNewFollowEventMqMsg> list) {
        filterExistingFollowupData(list, SendNewFollowEventMqMsg::getUcDoctorId, SendNewFollowEventMqMsg::getUcPatientId);
    }

    /**
     * 过滤 SendFollowFeedbackMqMsg 中已存在的医患数据，并更新为取消推送
     */
    private void filterExistingFollowupDataForFeedback(List<SendFollowFeedbackMqMsg> list) {
        filterExistingFollowupData(list, SendFollowFeedbackMqMsg::getUcDoctorId, SendFollowFeedbackMqMsg::getUcPatientId);
    }

    /**
     * 过滤 SendNewFollowEventMqMsg 中存在随访任务的数据
     */
    private void filterHospitalFollowupDataForNewFollowList(List<SendNewFollowEventMqMsg> list) {
        filterExistingHospitalFollowupData(list, SendNewFollowEventMqMsg::getUcDoctorId, SendNewFollowEventMqMsg::getUcPatientId);
    }

    /**
     * 过滤 SendFollowFeedbackMqMsg 中存在随访任务的数据
     */
    private void filterHospitalFollowupDataForFeedbackList(List<SendFollowFeedbackMqMsg> list) {
        filterExistingHospitalFollowupData(list, SendFollowFeedbackMqMsg::getUcDoctorId, SendFollowFeedbackMqMsg::getUcPatientId);
    }

    /**
     * 更新 follow_up_plan_card 表中的记录，将其标记为取消推送
     */
    private <T> void updateFollowUpPlanCardToCancelPush(List<T> list, String unSendReason) {
        // 遍历 list，更新对应的 followUpPlanCardId 为取消推送
        list.forEach(msg -> {
            Long followUpPlanCardId = null;
            if (msg instanceof SendNewFollowEventMqMsg) {
                followUpPlanCardId = ((SendNewFollowEventMqMsg) msg).getFollowUpPlanCardId();
            } else if (msg instanceof SendFollowFeedbackMqMsg) {
                followUpPlanCardId = ((SendFollowFeedbackMqMsg) msg).getFollowUpPlanCardId();
            }

            if (followUpPlanCardId != null) {
                FollowUpPlanCardUpdateVO followUpPlanCardUpdateVO = new FollowUpPlanCardUpdateVO();
                followUpPlanCardUpdateVO.setCardId(followUpPlanCardId);
                followUpPlanCardUpdateVO.setCardStatus(FollowupPlanCardEnum.UN_PUSH.getValue());
                followUpPlanCardUpdateVO.setUnSendReason(unSendReason);
                followUpCardFeignPlus.updateFollowupPlanCardStatus(followUpPlanCardUpdateVO);
            }
        });
    }
}
