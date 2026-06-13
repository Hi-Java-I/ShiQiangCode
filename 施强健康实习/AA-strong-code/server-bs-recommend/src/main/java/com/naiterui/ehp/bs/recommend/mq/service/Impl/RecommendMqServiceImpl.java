package com.naiterui.ehp.bs.recommend.mq.service.Impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.assistant.enums.AccessOpportunityTypeEnum;
import com.drstrong.health.assistant.enums.AccessTypeEnum;
import com.drstrong.health.assistant.model.dto.ScheduleAddDTO;
import com.drstrong.health.assistant.model.request.SendSmsRequest;
import com.drstrong.health.assistant.model.request.WorkOrderUserTagDTO;
import com.drstrong.health.assistant.model.request.smsTemplate.PatientFourTemplateReq;
import com.drstrong.health.assistant.model.response.SmsResultVO;
import com.drstrong.health.assistant.model.response.WorkOrderRuleConfigVO;
import com.drstrong.health.assistant.model.response.WorkOrderUserTagVO;
import com.drstrong.health.assistant.remote.api.schedule.ScheduleServiceApi;
import com.drstrong.health.assistant.remote.api.sms.SmsInfoRemoteInnerApi;
import com.drstrong.health.assistant.remote.api.work.WorkOrderRuleConfigRemoteApi;
import com.drstrong.health.assistant.remote.api.work.WorkOrderUserTagRemoteApi;
import com.drstrong.health.common.constant.*;
import com.drstrong.health.common.dto.ProjectPatientInfoDTO;
import com.drstrong.health.common.dto.combination.VirtualCombinationPrescriptionDTO;
import com.drstrong.health.common.dto.cure.CureReserveDTO;
import com.drstrong.health.common.dto.im.AdminMsgSendMonitoringDTO;
import com.drstrong.health.common.dto.prescription.ChineseDiagnosisDTO;
import com.drstrong.health.common.dto.prescription.DrStandardDiagnosisDTO;
import com.drstrong.health.common.dto.recommend.SkuInfo;
import com.drstrong.health.common.dto.recommend.UnionPrescriptionInfoDTO;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.im.SystemSuggestJoinGroupMsg;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.*;
import com.drstrong.health.common.mq.support.MedicationRequireMqMsg;
import com.drstrong.health.common.request.PatientCaseInfoRequest;
import com.drstrong.health.common.request.bd.PatientCommonHandleReq;
import com.drstrong.health.common.request.followup.FollowupOrgConfigRequest;
import com.drstrong.health.common.response.hospital.followup.FollowupOrgConfigResponse;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.common.vo.prescription.PresActivityInfoBO;
import com.drstrong.health.common.vo.prescription.PrescriptionSkuVO;
import com.drstrong.health.common.vo.prescription.PrescriptionVO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.drstrong.health.common.vo.recom.RecomItemParamVO;
import com.drstrong.health.eventtrace.model.event.content.PrescriptionActionEventContent;
import com.drstrong.health.eventtrace.remote.api.EventTraceSDK;
import com.drstrong.health.followup.remote.api.FollowupServiceApi;
import com.drstrong.health.followup.remote.domain.dto.MedicationPlanDealFollowupPlanDTO;
import com.drstrong.health.followup.remote.domain.vo.FollowUpPlanVO;
import com.drstrong.health.imapi.api.ImChatRecordApi;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.PatientGroupChatIdDTO;
import com.drstrong.health.imapi.domain.dto.SendNoDisturbingMsgDTO;
import com.drstrong.health.message.constants.SmsConstant;
import com.drstrong.health.message.model.request.TcccTimeRequest;
import com.drstrong.health.message.remote.api.tccc.TcccRecordApi;
import com.drstrong.health.message.tccc.response.CdrVO;
import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import com.drstrong.health.order.constants.enums.PrescriptionTypeEnum;
import com.drstrong.health.order.model.vo.OrderStatusVO;
import com.drstrong.health.product.enums.ActivityStatusEnum;
import com.drstrong.health.product.model.dto.product.MedicineDetailInfoVO;
import com.drstrong.health.product.model.dto.product.PackageDetailVO;
import com.drstrong.health.product.model.dto.product.RecommendedPackageVO;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.product.model.request.product.ActivityPackageListReq;
import com.drstrong.health.product.model.request.product.MedicineDetailReq;
import com.drstrong.health.product.model.request.product.RecommendSkuInfo;
import com.drstrong.health.product.remote.api.product.ProductBussinessRemoteApi;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.PatientPersonalDoctorDTO;
import com.drstrong.health.user.enums.UcUserSourceEnum;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.UserVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientIdCardVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.bo.hospital.HospitalVO;
import com.naiterui.ehp.bp.bo.recommend.activity.ActivityTemplateBO;
import com.naiterui.ehp.bp.constants.MedicationPlanConstant;
import com.naiterui.ehp.bp.domain.activity.ActivityRecord;
import com.naiterui.ehp.bp.domain.activity.ActivityTemplateRelation;
import com.naiterui.ehp.bp.domain.activity.request.PatientAutoEnterGroupReq;
import com.naiterui.ehp.bp.domain.activity.request.SingleJoinGroupRequest;
import com.naiterui.ehp.bp.domain.medicationPlan.PatientMedicationSchedule;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.bean.*;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceMedicationPolicy;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.config.MqTopicConfig;
import com.naiterui.ehp.bs.recommend.constant.DiagnosisConstant;
import com.naiterui.ehp.bs.recommend.dao.*;
import com.naiterui.ehp.bs.recommend.dto.RecomAndActivityDTO;
import com.naiterui.ehp.bs.recommend.dto.prescription.CombinationPrescriptionItemDTO;
import com.naiterui.ehp.bs.recommend.enums.MedicationRequireStatusEnum;
import com.naiterui.ehp.bs.recommend.handler.BacklogHandler;
import com.naiterui.ehp.bs.recommend.handler.MqMessageHandler;
import com.naiterui.ehp.bs.recommend.mall.MallServicePlus;
import com.naiterui.ehp.bs.recommend.mapper.PatientMedicationScheduleMapper;
import com.naiterui.ehp.bs.recommend.mapper.PrescriptionRecommendMapper;
import com.naiterui.ehp.bs.recommend.mq.service.RecommendMqService;
import com.naiterui.ehp.bs.recommend.remote.CureConsultFeignClient;
import com.naiterui.ehp.bs.recommend.remote.IAdAssistantFeignClient;
import com.naiterui.ehp.bs.recommend.remote.ICmsFeignClient;
import com.naiterui.ehp.bs.recommend.remote.IDoctorFeignClient;
import com.naiterui.ehp.bs.recommend.remote.IPatientFeignClient;
import com.naiterui.ehp.bs.recommend.remote.plus.*;
import com.naiterui.ehp.bs.recommend.service.*;
import com.naiterui.ehp.bs.recommend.service.ai.AIAgentService;
import com.naiterui.ehp.bs.recommend.service.combination.ICombinationPrescriptionV2Service;
import com.naiterui.ehp.bs.recommend.service.combination.ICombinationPrescriptionVirtualService;
import com.naiterui.ehp.bs.recommend.service.eventTrace.EventTraceService;
import com.naiterui.ehp.bs.recommend.service.eventTrace.factory.RecommendDoctorNewEvent;
import com.naiterui.ehp.bs.recommend.service.eventTrace.factory.RecommendDoctorNewEventRecordFactory;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceMedicationPolicyService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceRelationService;
import com.naiterui.ehp.bs.recommend.service.properties.PrescriptionWaitBuyAiAgentProperties;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceServicePolicyService;
import com.naiterui.ehp.bs.recommend.util.*;
import com.naiterui.ehp.bs.recommend.vo.AddCartRecomVO;
import com.naiterui.ehp.bs.recommend.vo.CureConsultDetailVO;
import com.naiterui.ehp.bs.recommend.vo.dto.RecomEsignDTO;
import com.naiterui.ehp.bs.recommend.vo.health.HealthPrescriptionDetailVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.quartz.CronExpression;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toMap;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/7/28
 */
@Slf4j
@Service
public class RecommendMqServiceImpl implements RecommendMqService {

    @Resource
    private ScheduleServiceApi scheduleServiceApi;
    @Resource
    private UcUserFacadePlus ucUserFacadePlus;
    @Resource
    private PatientFacade patientFacade;

    @Resource
    private DoctorFacade doctorFacade;

    @Resource
    private IMedicationRecomDao medicationRecomDao;

    @Resource
    private IActivityPresRelationService activityPresRelationService;

    @Resource
    private IActivityRecordService activityService;

    @Resource
    private PrescriptionRecommendMapper prescriptionRecommendMapper;

    @Resource
    private IActivityTemplateService activityTemplateService;

    @Resource
    private IMedicationRecomInfoDao medicationRecomInfoDao;

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Resource
    private CureConsultFeignClient cureConsultFeignClient;

    @Resource
    private IDrHealthPrescriptionDao healthPrescriptionDao;

    @Resource
    private IDrHealthPrescriptionDetailDao drHealthPrescriptionDetailDao;

    @Resource
    private IPatientFeignClient patientFeignClient;

    @Resource
    private IPrescriptionInstanceRelationService prescriptionInstanceRelationService;

    @Resource
    private EventTraceService eventTraceService;

    @Resource
    private IPrescriptionEffectivenessExtraService prescriptionEffectivenessExtraService;

    @Resource
    private IPrescriptionInstanceServicePolicyService instanceServicePolicyService;

    @Resource
    private PrescriptionWaitBuyAiAgentProperties aiAgentProperties;

    @Resource
    private ImRemotePlus imRemotePlus;

    @Value(value = "${bs.recommend.rocketmq.topic.doctor-assisant-work-order-topic}")
    private String daWorkOrderTopic;

    @Value(value = "${bs.recommend.rocketmq.topic.work-order-event-topic}")
    private String workOrderEventTopic;

    @Value(value = "${bs.recommend.rocketmq.sign.invalid.event.tag}")
    private String signInvalidTag;

    @Value(value = "${bs.recommend.rocketmq.sign-for-assistant-create-event-tag}")
    private String signForAssistantCreateEventTag;

    @Value(value = "${bs.recommend.rocketmq.sign-for-complete-event-tag}")
    private String signForCompleteEventTag;

    @Value(value = "${bs.recommend.old-sign-for-order-switch:1}")
    private Integer oldSignForOrderSwitch;

    @Value("${bs.recommend.rocketmq.topic.generate-medication-plan-topic}")
    private String generateMedicationPlanTopic;

    @Value("${bs.recommend.rocketmq.tag.sign-for-generate-medication-plan-delay-tag}")
    private String generateMedicationPlanDelayTag;

    @Value("${bs.recommend.rocketmq.delaySeconds.sign-for-generate-medication-plan-delay-seconds:3}")
    private Integer generateMedicationPlanDelaySeconds;

    @Resource
    @Value("${doctor.assistant.prescription.not.pay.event.for.bd.tag:tagId_prescription_not_pay_for_bd_event}")
    private String genNotPayWorkOrderTag;

    @Resource
    private IMedicationRequireDao medicationRequireDao;

    @Resource
    private BacklogHandler backlogHandler;

    @Resource
    private IDoctorFeignClient doctorFeignClient;

    @Resource
    private IDrMedicationRecomService drMedicationRecomService;

    @Resource
    private FollowupServiceApi followupServiceApi;

    @Resource
    private ImChatRecordApi imChatRecordApi;

    @Resource
    private ImServiceApi imServiceApi;

    @Resource
    private UcUserFacade ucUserFacade;

    @Resource
    private TcccRecordApi tcccRecordApi;

    @Resource
    private PatientMedicationScheduleMapper patientMedicationScheduleMapper;

    @Resource
    private IDrMedicationRecomOfflineService drMedicationRecomOfflineService;

    @Resource
    private IPrescriptionEffectivenessService prescriptionEffectivenessService;

    @Resource
    private RecomUtil recomUtil;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private IPatientMedicationScheduleService patientMedicationScheduleService;

    @Resource
    private IPrescriptionInstanceRelationService instanceRelationService;

    @Resource
    private ProductBussinessRemoteApi productBussinessRemoteApi;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Resource
    private OrderRemoteService orderRemoteService;

    @Resource
    private PostsaleRemoteService postsaleRemoteService;

    @Resource
    private IMedicationRecomDetailDao medicationRecomDetailDao;

    @Resource
    private IMedicationRecomDiagnosisDao medicationRecomDiagnosisDao;

    @Resource
    private IAdAssistantFeignClient adAssistantFeignClient;

    @Resource
    private IRecomAuditLogDao recomAuditLogDao;

    @Resource
    private EventTraceSDK eventTraceSDK;

    @Resource
    private IPrescriptionInstanceMedicationPolicyService prescriptionInstanceMedicationPolicyService;

    @Resource
    private SmsInfoRemoteInnerApi smsInfoRemoteInnerApi;

    @Resource
    private WorkOrderUserTagRemoteApi workOrderUserTagRemoteApi;

    @Resource
    private WorkOrderRuleConfigRemoteApi workOrderRuleConfigRemoteApi;

    @Resource
    private Environment environment;

    @Resource
    private IPrescriptionRecommendationRelationService prescriptionRecommendationRelationService;

    @Resource
    private IHealthPrescriptionService iHealthPrescriptionService;

    @Resource
    private MqTopicConfig mqTopicConfig;

    @Resource
    private IPrescriptionService prescriptionService;

    @Resource
    private PatientFacadePlus patientFacadePlus;

    @Resource
    private IRecomCreaterService recomCreaterService;

    @Resource
    private IChineseMedicinePrescriptionService chineseMedicinePrescriptionService;

    @Resource
    private IDrMedicationRecomDiagnosisService recomDiagnosisService;

    @Resource
    private IDrDiagnosisService drDiagnosisService;

    @Resource
    private ICmsFeignClient cmsFeignClient;

    @Resource
    private ThirdPartyFeignPlus thirdPartyFeignPlus;

    @Autowired
    private IChineseDiagnosisDao chineseDiagnosisDao;

    @Resource
    private ICombinationPrescriptionVirtualService combinationPrescriptionVirtualService;

    @Resource
    private IDrMedicationRecomDiagnosisService drMedicationRecomDiagnosisService;

    @Resource
    private ICombinationPrescriptionV2Service combinationPrescriptionV2Service;

    @Resource
    private IDoctorPatientValidCaseRecordService doctorPatientValidCaseRecordService;

    @Resource
    private com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionService prescriptionServiceV2;

    @Value("${bs.recommend.inform.patient.signFor.delay.topic}")
    private String informPatientSignForTopic;

    @Value("${bs.recommend.followup.push.patient.topic:topId_hospital_followup_push_patient}")
    private String followupPushPatientTopic;

    @Value("${bs.recommend.followup.push.patient.tag:tag_hospital_followup_push_patient}")
    private String followupPushPatientTag;

    @Value("${bs.recommend.followup.close.plan.topic:topId_hospital_followup_close_plan}")
    private String followupClosePlanTopic;

    @Value("${bs.recommend.check.patient.signFor.Msg.read.delay.time:43200}")
    private Integer checkPatientSignForMsgReadDelayTime;

    @Value("${bs.recommend.check.patient.signFor.Msg.read.delay.tag}")
    private String checkPatientSignForMsgReadDelayTag;

    @Value("${bs.recommend.create.signFor.event.delay.tag}")
    private String createSignForEventDelayTag;

    @Value("${request.url.priefix}")
    private String requestUrlPriefix;

    @Value("${no.disturbing.start.time:22}")
    private Integer noDisturbingStartTime;

    @Value("${no.disturbing.end.time:8}")
    private Integer noDisturbingEndTime;

    @Value("${msg.read.notify.prefix.over.seconds:604800}")
    private Long MSG_READ_NOTIFY_PREFIX_OVER_SECONDS;

    @Value("${order.signFor.firstMsg.to.patient:'您好！我是%s医生的线上助手，物流显示您的药品已签收，请尽快遵医嘱用药，用药期间有任何问题随时与我们联系，祝早日康复！'}")
    private String orderSignForFirstMsgToPatient;

    @Value("${order.signFor.second.msg.toPatient:'您好！不好意思又打扰您，请您抽空看一下我们的信息，有什么问题及时与我们联系～'}")
    private String orderSignForSecondMsgToPatient;

    @Value("${bs.recommend.sinfor.imOrSms.read.check.topic}")
    private String sinforImOrSmsReadCheckTopic;

    @Value("${bs.recommend.sinfor.imOrSms.read.check.tag}")
    private String sinforImOrSmsReadCheckTag;

    @Value("${bs.recommend.delay.send.sinfor.im.topic}")
    private String sinforDelaySendImMsgTopic;

    @Value("${bs.recommend.delay.send.sinfor.im.tag}")
    private String sinforDelaySendImMsgTag;

    @Value("${send.signFor.msg.not.disturb.start.hour:22}")
    private Integer notdisturbStartHour;

    @Value("${send.signFor.msg.not.disturb.start.minutes:0}")
    private Integer notdisturbStartMinutes;

    @Value("${send.signFor.msg.not.disturb.end.hour:8}")
    private Integer notdisturbEndHour;

    @Value("${send.signFor.msg.not.disturb.end.minutes:0}")
    private Integer notdisturbEndMinutes;

    @Value("${send.signFor.monitoring.seconds:10800}")
    private Long monitoringSeconds;

    @Value("${send.signFor.interval.days:1}")
    private Integer intervalDays;

    @Value("${prescription.event.record.exception.alarm.robotUrl}")
    private String prescriptionEventRecordRobotUrl;

    @Value("${bd.accompany.doctor.payment.prescription.sms.expire.day:3}")
    private Integer paymentPrescriptionSmsExpireDay;

    @Value("${bd.accompany.doctor.payment.prescription.sms.customer-service.phone:400768788}")
    private String paymentPrescriptionSmsCustomerPhone;

    /**
     * 手机号:模板ID:参数1医生姓名:参数2文本:参数3跳转链接:参数4有效时间:参数5操作指引
     */
    @Value("${patient.medication.advice.link}")
    private String patientMedicationAdviceLink;

    @Value("${operation.guide.content:请通过首页-咨询医生助手}")
    private String operationGuideContent;

    @Value("${patient.medication.advice.sms.expire.day:3}")
    private Integer patientMedicationAdviceSmsExpireDay;

    @Value("${patient.medication.advice.sms.customer-service.phone:400768788}")
    private String patientMedicationAdviceSmsCustomerPhone;

    @Resource
    private AIAgentService aiAgentService;

    @Resource
    private AiAgentUtil aiAgentUtil;

    @Resource
    private IAmrRelationPrescriptionService amrRelationPrescriptionService;

    @Override
    public void activityPrescription(ConsultMqMsg consultMqMsg) {
        if (Objects.nonNull(consultMqMsg.getRecomType()) && consultMqMsg.getRecomType().equals(PrescriptionTypeEnum.HEALTH_TYPE.getCode())) {
            log.warn("当前处方为健康辅助方,暂不作处理,consultMqMsg:{}", JSONObject.toJSON(consultMqMsg));
            return;
        }
        Long recomId = consultMqMsg.getRecomId();
        MedicationRecom medicationRecom = medicationRecomDao.get(recomId);
        ActivityPresRelation activityPresRelation = activityPresRelationService.getOne(
                Wrappers.<ActivityPresRelation>lambdaQuery()
                        .eq(ActivityPresRelation::getPrescriptionId, recomId)
                        .eq(ActivityPresRelation::getPrescriptionType, PrescriptionConstant.PRES_ONLINE)
                        .eq(ActivityPresRelation::getActivityFlag, 1)
        );
        ActivityRecord record = activityService.getOne(Wrappers.<ActivityRecord>lambdaQuery()
                .eq(ActivityRecord::getRecommendId, recomId)
                .eq(ActivityRecord::getActivityType, PrescriptionConstant.PRES_ONLINE));
        log.info("topic:prescription-pay-success-delay-msg,consultMqMsg:{}", consultMqMsg);
        if (null != activityPresRelation && null == record && activityPresRelation.getActivityTemplateId() != 0) {
            log.info("购买处方存在活动，保存活动记录,recomId:{}", recomId);
            ActivityTemplateBO activityTemplateBO = activityTemplateService.getActivityTemplateInfoById(activityPresRelation.getActivityTemplateId());
            ActivityTemplateRelation activityTemplateRelation = activityTemplateService.getActivityTemplateRelation(activityPresRelation.getActivityTemplateId());
            DrMedicationRecomInfo medicationRecomInfo = medicationRecomInfoDao.getRecomInfoByRecomId(recomId);
            Date now = DateUtil.getCurrentDate();
            ActivityRecord activityRecord = new ActivityRecord();
            activityRecord.setActivityTemplateId(activityPresRelation.getActivityTemplateId());
            activityRecord.setActivityTemplateName(activityTemplateBO.getActivityTemplateName());
            activityRecord.setActivityType(activityPresRelation.getPrescriptionType());
            activityRecord.setRecommendId(activityPresRelation.getPrescriptionId());
            activityRecord.setSerialNumber(activityPresRelation.getSerialNumber());
            activityRecord.setDoctorId(medicationRecom.getDoctorId());
            activityRecord.setPatientId(medicationRecom.getPatientId());
            activityRecord.setUcDoctorId(medicationRecom.getUcDoctorId());
            activityRecord.setUcPatientId(medicationRecom.getUcPatientId());
            activityRecord.setDoctorName(medicationRecomInfo.getDoctorName());
            activityRecord.setPatientName(medicationRecomInfo.getPatientName());
            activityRecord.setPurchaseTime(now);
            activityRecord.setPresSendTime(activityPresRelation.getCreatedAt());
            activityRecord.setCreatedAt(now);
            if (activityTemplateRelation.getRelationType() == 0) {
                PrescriptionRecom prescriptionRecom = prescriptionRecommendMapper.getPresRecomInfoById(medicationRecom.getOriginRecom());
                activityRecord.setAgencyId(prescriptionRecom.getAgencyId());
                activityRecord.setPrescriptionId(prescriptionRecom.getId());
                activityRecord.setPrescriptionName(prescriptionRecom.getName());
            } else {
                PackageDetailVO packageDetailVO = productBussinessRemoteApi.getPackageDetailVO(activityTemplateRelation.getRelationId()).getData();
                activityRecord.setAgencyId(medicationRecom.getAgencyId());
                activityRecord.setPrescriptionId(packageDetailVO.getId());
                activityRecord.setPrescriptionName(packageDetailVO.getPackageName());
            }
            activityService.save(activityRecord);

            // 2023-03-29 全病程4.1v增加患者购买临观处方入组逻辑
            // 2023-04-26 全病程4.2 删除自动入组逻辑原逻辑改为维护组内处方编号
            SingleJoinGroupRequest request = buildSingleJoinGroupRequest(activityRecord);
            doctorFeignClient.maintainGroupSerialNumber(request);

            try {
                // 处理购买后直接推送随访计划 （判断是否需要推送也都在followup服务）
                handlePushAfterPurchase(activityRecord.getSerialNumber());
            } catch (Exception e) {
                log.error("新增购买完成时直接推送的逻辑 处理失败");
            }
        }

        // 处理有效率判定相关需求  系统判定  @Since 2023-9-19
        try {
            log.info("购买完成处理有效率判定相关需求开始， recomId={}", recomId);
            prescriptionEffectivenessService.systemDetermining(recomId);
        } catch (Exception e) {
            log.error("处理有效率判定相关需求 处理失败", e);
        }
        // 处理购买完成后更新卡片状态  @Since 2024-4-23
        try {
            log.info("处理购买完成后更新卡片状态开始， recomId={}", recomId);
            CommonResponse<Integer> response = imServiceApi.updateRecomBuyFlag(medicationRecom.getUcDoctorId(), medicationRecom.getUcPatientId(), Arrays.asList(recomId));
            log.info("处理购买完成后更新卡片状态结束， recomId={}, response={}", recomId, response);
        } catch (Exception e) {
            log.error("处理购买完成后更新卡片状态 处理失败", e);
        }
        // 处理是否已经分享过病例，自动生成一条团长已查阅该治疗方案的查阅记录
        try {
            Long sessionId = medicationRecom.getSessionId();
            Long ucDoctorId = medicationRecom.getUcDoctorId();
            Long ucPatientId = medicationRecom.getUcPatientId();
            Long doctorId = medicationRecom.getDoctorId();
            log.info("处理自动生成病例开始， sessionId={},ucDoctorId={},ucPatientId={}", sessionId, ucDoctorId, ucPatientId);
            ProjectPatientInfoDTO projectPatientInfoDTO = ucUserFacadePlus.PatientPoolAndShareCase(ucDoctorId, ucPatientId);
            if (projectPatientInfoDTO != null) {
                PatientCaseInfoRequest patientCaseInfoRequest = new PatientCaseInfoRequest();
                patientCaseInfoRequest.setSessionId(sessionId);
                patientCaseInfoRequest.setDoctorId(doctorId);
                patientCaseInfoRequest.setUcDoctorId(ucDoctorId);
                patientCaseInfoRequest.setUcPatientId(ucPatientId);
                patientCaseInfoRequest.setDoctorTeamId(projectPatientInfoDTO.getBindDoctorTeamId());
                List<PrescriptionInstanceRelation> prescriptionInstanceRelationList = instanceRelationService.queryOtherSonInstanceBySn(medicationRecom.getSerialNumber());
                if (CollectionUtils.isNotEmpty(prescriptionInstanceRelationList)) {
                    List<String> recomIds = prescriptionInstanceRelationList.stream().map(PrescriptionInstanceRelation::getParentSn).filter(Objects::nonNull).collect(Collectors.toList());
                    patientCaseInfoRequest.setRecomIds(recomIds);
                }
                doctorFacadePlus.whetherShareCase(patientCaseInfoRequest);
            }

        } catch (Exception e) {
            log.error("处理自动生成病例失败", e);
        }
        try {
            log.info("推送患者信息到随访系统， recomId={}", recomId);
            this.pushFollowupPatient(medicationRecom);
        } catch (Exception e) {
            log.error("推送患者信息到随访系统 处理失败", e);
        }
        //处方实例购买状态维护 -- 作废，对于购买状态的处理，统一使用 com.naiterui.ehp.bs.recommend.service.IPrescriptionRecommendService.updateRecommendStatus 方法，由order服务触发
        PrescriptionInstanceRelation prescriptionInstanceRelation = instanceRelationService.updateBuyStateByInstanceSn(medicationRecom.getSerialNumber());

        //关闭处方待购AI场景
        aiAgentUtil.aiPreWaitBuySceneClose(prescriptionInstanceRelation.getUcPatientId(), prescriptionInstanceRelation.getUcDoctorId(), prescriptionInstanceRelation.getParentSn());
    }

    private void handlePushAfterPurchase(String serialNumber) {
        ActivityCyclePlanTaskMqMsg msg = new ActivityCyclePlanTaskMqMsg();
        msg.setBusinessId(serialNumber);
        msg.setActivityCyclePlanItemTypeEnum(ActivityCyclePlanItemTypeEnum.PURCHASE_FINISH);
        followupServiceApi.createPlanAndPushAfterPurchase(msg);
    }

    private void pushFollowupPatient(MedicationRecom medicationRecom) {
        DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(medicationRecom.getUcDoctorId());
        HospitalVO hospitalVO = cmsFeignClient.queryById(Long.valueOf(doctorVO.getHospitalId()));
        if (Objects.isNull(hospitalVO) || YesNoEnum.NO.getValue().equals(hospitalVO.getPushFollowup())) {
            return;
        }
        Long orgId = getOrgId(doctorVO.getHospitalId());
        if (Objects.isNull(orgId)) {
            log.info("推送患者信息到随访系统 医院配置未找到,不推送, hospitalId:{}", doctorVO.getHospitalId());
            return;
        }
        PrescriptionInstanceRelation relation = instanceRelationService.queryByInstanceSn(medicationRecom.getSerialNumber());
        if (Objects.isNull(relation)) {
            return;
        }
        // 获取mqMsg实体类
        FollowupPatientPushMqMsg msg = buileFollowupPatientPushMqMsg(orgId, relation, medicationRecom, doctorVO);

        List<DrMedicationRecomDiagnosis> recomDiagnoses = recomDiagnosisService.listByPresIdsAndType(Collections.singleton(medicationRecom.getId()), PrescriptionConstant.PRES_ONLINE);
        // 获取诊断信息
        FollowupPatientPushMqMsg.TempMessageDTO tempMessageDTO = getFollowupTempMessageDTO(recomDiagnoses);
        if (Objects.isNull(tempMessageDTO)) {
            log.info("未查询到诊断信息:{}", JSONUtil.toJsonStr(recomDiagnoses));
            return;
        }
        msg.setDiagnosis(Collections.singletonList(tempMessageDTO));
        // 获取药品信息
        buildMedicationInfos(msg, relation.getParentSn());
        mqMessageHandler.sendMsg(followupPushPatientTopic, followupPushPatientTag, msg);
    }

    private Long getOrgId(Integer hospitalId) {
        FollowupOrgConfigRequest request = new FollowupOrgConfigRequest();
        request.setConfigType("followupConfig");
        request.setConfigCode("orgMappedHospitalId");
        request.setConfigValue(String.valueOf(hospitalId));
        List<FollowupOrgConfigResponse> orgConfig = thirdPartyFeignPlus.getOrgConfig(request);
        if (org.apache.commons.collections4.CollectionUtils.isEmpty(orgConfig)) {
            return null;
        }
        // 获取id最大的一条记录
        return orgConfig.stream()
                .max(Comparator.comparing(FollowupOrgConfigResponse::getId))
                .map(FollowupOrgConfigResponse::getOrgId)
                .orElse(null);
    }

    private FollowupPatientPushMqMsg buileFollowupPatientPushMqMsg(Long orgId, PrescriptionInstanceRelation relation, MedicationRecom medicationRecom, DoctorVO doctorVO) {
        FollowupPatientPushMqMsg msg = new FollowupPatientPushMqMsg();
        PatientIdCardVO patientVO = patientFacadePlus.selectByUcUserIdUnEncrypt(relation.getUcPatientId());
        msg.setOrgId(orgId);
        msg.setOrgPatientId(String.valueOf(patientVO.getUcUserId()));
        msg.setPatientName(StringUtils.isNotBlank(patientVO.getName()) ? patientVO.getName() : patientVO.getNickName());
        if (GenderEnum.MALE.getCode().equals(patientVO.getGender())) {
            msg.setPatientGender(HospitalFollowupConstant.FOLLOWUP_SEX_MALE);
        } else if (GenderEnum.UNKNOWN.getCode().equals(patientVO.getGender())) {
            msg.setPatientGender(HospitalFollowupConstant.FOLLOWUP_SEX_FEMALE);
        }
        msg.setPatientAge(patientVO.getAge());
        msg.setHeight(String.valueOf(patientVO.getHeight()));
        msg.setWeight(String.valueOf(patientVO.getWeight()));
        msg.setMaritalStatus(patientVO.getMaritalStatus());
        msg.setIdCard(patientVO.getIdCard());
        UserVO userVO = ucUserFacadePlus.getUserPhoneById(patientVO.getUcUserId());
        msg.setPatientMobile(userVO.getPhone());
//        msg.setAddress();
        // 默认门诊患者
        msg.setPatientType(HospitalFollowupConstant.FOLLOWUP_PATIENT_TYPE_OUTPATIENT);
        msg.setBusinessId(relation.getParentSn());
        msg.setBusinessType(HospitalFollowupConstant.FOLLOWUP_PATIENT_TYPE_PRESCRIPTION);
        msg.setVisitDate(medicationRecom.getCreatedAt());
        msg.setDepartmentId(doctorVO.getDepartmentId());
        msg.setDepartmentName(doctorVO.getDepartmentName());
        CureReserveDTO reserveDTO = cureConsultFeignClient.getCureReserveByBusinessTypeAndId(SourceBusinessTypeEnum.ONLINE_PRESCRIPTION.getCode(), medicationRecom.getId().toString()).getData();
        if (Objects.nonNull(reserveDTO) && Objects.nonNull(reserveDTO.getReserveDate())) {
            msg.setNextReserveDate(DateTimeUtil.localDateTimeConvertToDate(reserveDTO.getReserveDate()));
        }
        msg.setDoctorId(doctorVO.getUcUserId());
        msg.setDoctorName(doctorVO.getName());
        return msg;
    }

    private FollowupPatientPushMqMsg.TempMessageDTO getFollowupTempMessageDTO(List<DrMedicationRecomDiagnosis> diagnosisList) {
        if (CollUtil.isEmpty(diagnosisList)) {
            return null;
        }
        // 有西医诊断取第一个诊断，否则取第一个证型
        DrMedicationRecomDiagnosis diagnosis = diagnosisList.stream()
                .filter(i -> Objects.equals(i.getDiagnosisType(), DiagnosisConstant.DIAGNOSIS))
                .min((o1, o2) -> Long.compare(o1.getId(), o2.getId())).orElse(null);
        if (Objects.isNull(diagnosis)) {
            diagnosis = diagnosisList.get(0);
        }
        FollowupPatientPushMqMsg.TempMessageDTO tempMessageDTO = new FollowupPatientPushMqMsg.TempMessageDTO();
        if (Objects.equals(diagnosis.getDiagnosisType(), DiagnosisConstant.DIAGNOSIS)) {
            // 西医诊断
            List<DrStandardDiagnosis> standardDiagnosisDTOS = drDiagnosisService.findStandardByIds(Collections.singleton(diagnosis.getDiagnosisId()));
            if (CollUtil.isEmpty(standardDiagnosisDTOS)) {
                return null;
            }
            DrStandardDiagnosis drStandardDiagnosisDTO = standardDiagnosisDTOS.get(0);
            tempMessageDTO.setCode(drStandardDiagnosisDTO.getMainCode());
            tempMessageDTO.setName(drStandardDiagnosisDTO.getName());
        } else if (Objects.equals(diagnosis.getDiagnosisType(), DiagnosisConstant.CHINESE_DIAGNOSIS)) {
            // 中医诊断
            List<ChineseDiagnosis> chineseDiagnoses = chineseDiagnosisDao.findByIds(Collections.singleton(diagnosis.getDiagnosisId()));
            if (CollUtil.isEmpty(chineseDiagnoses)) {
                return null;
            }
            ChineseDiagnosis chineseDiagnosisDTO = chineseDiagnoses.get(0);
            tempMessageDTO.setCode(chineseDiagnosisDTO.getGb21Code());
            tempMessageDTO.setName(chineseDiagnosisDTO.getGb21Name());
        } else {
            log.info("推送患者信息到随访系统 诊断类型不支持, diagnosis:{}", JSONObject.toJSONString(diagnosis));
            return null;
        }
        return tempMessageDTO;
    }

    private void buildMedicationInfos(FollowupPatientPushMqMsg msg, String parentSn) {
        // 查询父处方实例
        List<PrescriptionInstanceRelation> prescriptionInstanceRelationList = prescriptionInstanceRelationService.queryByParentInstanceSn(parentSn);
        if (CollectionUtil.isEmpty(prescriptionInstanceRelationList)) {
            log.info("未查询到治疗方案:{}", parentSn);
            return;
        }
        Set<String> instanceSnList = prescriptionInstanceRelationList.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(Collectors.toSet());
        // 查询处方关联的商品
        List<PrescriptionInstanceMedicationPolicy> policyListByInstanceSnList = prescriptionInstanceMedicationPolicyService.getPolicyListByInstanceSnList(instanceSnList);
        if (CollectionUtil.isEmpty(policyListByInstanceSnList)) {
            return;
        }
        List<FollowupPatientPushMqMsg.TempMessageDTO> collect = policyListByInstanceSnList.stream().map(i -> {
            FollowupPatientPushMqMsg.TempMessageDTO messageDTO = new FollowupPatientPushMqMsg.TempMessageDTO();
            messageDTO.setCode(i.getSkuCode());
            messageDTO.setName(i.getSkuName());
            return messageDTO;
        }).distinct().collect(Collectors.toList());
        msg.setMedicationInfos(collect);
    }

    private SingleJoinGroupRequest buildSingleJoinGroupRequest(ActivityRecord activityRecord) {
        SingleJoinGroupRequest request = new SingleJoinGroupRequest();
        request.setActivityTemplateId(activityRecord.getActivityTemplateId());
        request.setSerialNumber(activityRecord.getSerialNumber());
        request.setPatientId(activityRecord.getPatientId());
        request.setDoctorId(activityRecord.getDoctorId());
        request.setUcPatientId(activityRecord.getUcPatientId());
        request.setUcDoctorId(activityRecord.getUcDoctorId());
        return request;
    }

    @Override
    public void doctorIssue(DoctorAssistantMqMsg workOrderMqMsg) {
        //消费延时消息：1.查询处方信息，判断处方是否是仍然未支付，如果是，则发送即时消息推送生成工单
        CommonResponse<CureConsultDetailVO> cure = cureConsultFeignClient.detail(Long.parseLong(workOrderMqMsg.getBusinessId()));
        log.info("cure:{}" + cure);
        if (cure.isSuccess()) {
            CureConsultDetailVO detailVO = cure.getData();
            if (detailVO != null && detailVO.getConsultStatus() == 1) {
                MedicationRecom medicationRecom = medicationRecomDao.getMedicationRecomBysessionId(workOrderMqMsg.getBusinessId());
                DrHealthPrescription healthPrescription = healthPrescriptionDao.getHealthRecomBysessionId(workOrderMqMsg.getBusinessId());
                log.info("topic:topId_doctor_assistant_work_order,tag : tagId_doctor_prescription_delay consultMqMsg:{}", workOrderMqMsg);
                //	医生接诊开始后，1h内未开处方
                if (null == medicationRecom && null == healthPrescription) {
                    DoctorAssistantMqMsg workOrder = DoctorAssistantMqMsg.builder().eventId(EventIdConstant.CONSULT_DOCTOR_NOT_RECOM)
                            .doctorId(workOrderMqMsg.getDoctorId())
                            .patientId(workOrderMqMsg.getPatientId())
                            .doctorPatientGroupId(workOrderMqMsg.getDoctorPatientGroupId())
                            .businessId(workOrderMqMsg.getBusinessId())
                            .alternateField(workOrderMqMsg.getAlternateField()).build();
                    //根据生成工单所需参数，进行消息推送
                    mqMessageHandler.sendDelyMsg(daWorkOrderTopic, "tagId_work_order_generate", 0, workOrder);
                }
            }
        }
    }

    @Override
    public void pendingPrescription(ConsultMqMsg consultMqMsg) {
        log.info("topic:topId_doctor_assistant_work_order,tag : tagId_patient_payment_delay consultMqMsg:{}", consultMqMsg);
        //消费延时消息：1.查询处方信息，判断处方是否是仍然未支付，如果是，则发送即时消息推送生成工单
        if (AddCartRecomVO.HEALTH_TYPE.equals(consultMqMsg.getRecomType())) {
            DrHealthPrescription healthPrescription = healthPrescriptionDao.getHealthRecomById(consultMqMsg.getRecomId());
            log.info("tagId_patient_payment_delay,healthPrescription:{}" + healthPrescription);
            if (null != healthPrescription
                    && (Objects.equals(healthPrescription.getStatus(), Constants.RecomStatusEunm.NOT_BUY.getCode())
                    || Objects.equals(healthPrescription.getStatus(), Constants.RecomStatusEunm.ALREADY_ORDER.getCode()))
            ) {
                DoctorAssistantMqMsg workOrderMqMsg = DoctorAssistantMqMsg.builder().eventId(EventIdConstant.TIME_OUT_RECOM_NOT_BUY)
                        .doctorId(healthPrescription.getDoctorId())
                        .patientId(healthPrescription.getPatientId())
                        .businessId(healthPrescription.getSerialNumber()).build();
                log.info("健康辅助方处方超30min未支付，生成工单: TimeOutRecomNotBuy {}", workOrderMqMsg);
                //根据生成工单所需参数，进行消息推送
                mqMessageHandler
                        .sendDelyMsg(daWorkOrderTopic, "tagId_work_order_generate", 0, workOrderMqMsg);
            }
        } else {
            MedicationRecom medicationRecom = medicationRecomDao.getMedicationRecomById(consultMqMsg.getRecomId());
            if (checkPrescriptionStatus(consultMqMsg.getRecomSerialNumber(), consultMqMsg.getRecomId())) {
                //处方超30min未支付，生成工单
                DoctorAssistantMqMsg workOrderMqMsg = DoctorAssistantMqMsg.builder()
                        .eventId(EventIdConstant.TIME_OUT_RECOM_NOT_BUY)
                        .doctorId(medicationRecom.getDoctorId())
                        .patientId(medicationRecom.getPatientId())
                        .businessId(medicationRecom.getSerialNumber()).build();
                log.info("处方超30min未支付，生成工单: TimeOutRecomNotBuy {}", workOrderMqMsg);
                //根据生成工单所需参数，进行消息推送
                mqMessageHandler.sendDelyMsg(daWorkOrderTopic, "tagId_work_order_generate", 0, workOrderMqMsg);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void medicationRequireExpire(MedicationRequireMqMsg medicationRequireMqMsg) {
        log.info("消费topId_medication_require,medicationRequireMqMsg={}", medicationRequireMqMsg);
        if (medicationRequireMqMsg == null) {
            return;
        }
        Long requireId = medicationRequireMqMsg.getRequireId();
        if (requireId == null) {
            return;
        }
        MedicationRequire medicationRequire = medicationRequireDao.get(requireId);
        if (medicationRequire == null) {
            log.error("消费topId_medication_require, 查询不到对应续方请求,requireId={}", requireId);
            return;
        }
        Integer applyStatus = medicationRequire.getApplyStatus();
        if (!Objects.equals(MedicationRequireStatusEnum.DEFAULT.getValue(), applyStatus)) {
            log.warn("消费topId_medication_require, 该续方申请已被处理,requireId={}, applyStatus={}", requireId, applyStatus);
            return;
        }
        // 更新状态
        medicationRequire.setApplyStatus(MedicationRequireStatusEnum.EXPIRE.getValue());
        medicationRequire.setApplySubStatus(ApplyStatusSwapUtil.convertToSubStatus(MedicationRequireStatusEnum.EXPIRE.getValue()));
        medicationRequire.setChangedAt(new Date());
        medicationRequireDao.update(medicationRequire);

        // 待办自动失效
        backlogHandler.expirePatientApplyXuFangBacklog(requireId);
    }

    @Override
    public boolean checkIsSendCreateEvent(RecomStatusJudgeMqMsg recomStatusJudgeMqMsg) {
        return checkRecom(recomStatusJudgeMqMsg);
    }

    @Override
    public boolean checkIsSendCreateDoctorAssistantWorkOrder(RecomStatusJudgeMqMsg recomStatusJudgeMqMsg) {
        if (!checkRecom(recomStatusJudgeMqMsg)) return false;
        if (bdHaveChatOrTccc(recomStatusJudgeMqMsg)) {
            log.info("BD 存在沟通 recomStatusJudgeMqMsg:{}", recomStatusJudgeMqMsg);
            return false;
        }
        return true;
    }

    private boolean checkRecom(RecomStatusJudgeMqMsg recomStatusJudgeMqMsg) {
        boolean sendFlag = false;
        MedicationRecom medicationRecom = medicationRecomDao.getMedicationRecomById(recomStatusJudgeMqMsg.getRecomId());
        if (Objects.equals(MedicationRecom.INVALID_DEFAULT, medicationRecom.getInvalid())
                && (Objects.equals(PrescriptionConstant.NOT_BUY, medicationRecom.getStatus())
                || Objects.equals(PrescriptionConstant.ORDER, medicationRecom.getStatus()))) {
            sendFlag = true;
        }
        return sendFlag;
    }

    public Boolean bdHaveChatOrTccc(RecomStatusJudgeMqMsg recomStatusJudgeMqMsg) {
        // 获取患者信息
        Result<PatientVO> patientVoResult = patientFacade.selectById(recomStatusJudgeMqMsg.getPatientId());
        Ensure.that(patientVoResult.isSuccess() && Objects.nonNull(patientVoResult.getData()))
                .isTrue().orThrowBusinessException("查询患者用户失败");
        Long patientUcUserId = patientVoResult.getData().getUcUserId();
        // 获取医生信息
        Result<DoctorVO> doctorVOResult = doctorFacade.selectById(recomStatusJudgeMqMsg.getDoctorId());
        Ensure.that(doctorVOResult.isSuccess() && Objects.nonNull(doctorVOResult.getData()))
                .isTrue().orThrowBusinessException("查询医生用户失败");
        Long doctorUcUserId = doctorVOResult.getData().getUcUserId();
        // 获取BD信息
        Result<BsUserInfoVO> bsUserInfoVOResult = ucUserFacade.selectByUcUserId(doctorUcUserId);
        Ensure.that(bsUserInfoVOResult.isSuccess() && Objects.nonNull(bsUserInfoVOResult.getData()))
                .isTrue().orThrowBusinessException("查询BD用户失败");
        Long bdUcUserId = bsUserInfoVOResult.getData().getUcUserId();
        // 获取聊天群ID
        CommonResponse<PatientGroupChatIdDTO> groupChatIdResponse = imServiceApi.getPatientGroupChatId(patientVoResult.getData().getUcUserId(), doctorVOResult.getData().getUcUserId());
        List<String> groupIdList = Arrays.asList(groupChatIdResponse.getData().getPrivateGroupId(), groupChatIdResponse.getData().getGroupId(), groupChatIdResponse.getData().getGuideConsultGroupId());
        Boolean isBdChat = getBdChat(patientUcUserId, doctorUcUserId, groupIdList, bdUcUserId);
        if (isBdChat) {
            log.info("BD存在聊天 recomStatusJudgeMqMsg:{}", recomStatusJudgeMqMsg);
            return Boolean.FALSE;
        }
        Boolean isBdTccc = getBdTccc(patientUcUserId, bdUcUserId);
        if (isBdTccc) {
            log.info("BD存在语音 recomStatusJudgeMqMsg:{}", recomStatusJudgeMqMsg);
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    public Boolean getBdChat(Long patientId, Long doctorId, List<String> groupIdList, Long bdUcUserId) {
        // 获取当前时间戳
        long currentTimestamp = Instant.now().getEpochSecond();
        // 计算五天前的时间戳
        long fiveDaysAgoTimestamp = currentTimestamp - (5 * 24 * 60 * 60);
        // 计算当前时间后一小时的时间戳
        long oneHourLaterTimestamp = currentTimestamp + (60 * 60);
        log.info("判断医生助手聊天记录 开始时间:{} 结束时间:{} bdUcUserId:{} groupList:{} mesTypeList:{}", fiveDaysAgoTimestamp, oneHourLaterTimestamp, bdUcUserId, groupIdList, null);
        CommonResponse<Boolean> commonResponse = imChatRecordApi.whetherUsersChatInGroups(groupIdList, bdUcUserId, AccountTypeEnum.DOCTOR_ASSISTANT.getValue(), fiveDaysAgoTimestamp, oneHourLaterTimestamp, null);
        log.info("判断医生助手聊天记录 resp:{}", commonResponse);
        return commonResponse.getData();
    }

    public Boolean getBdTccc(Long ucPatientId, Long bdUcUserId) {
        // 获取当前时间
        LocalDateTime currentDateTime = LocalDateTime.now();
        // 计算五天前的时间
        LocalDateTime fiveDaysAgoDateTime = currentDateTime.minus(5, ChronoUnit.DAYS);
        // 计算当前时间后一小时的时间
        LocalDateTime oneHourLaterDateTime = currentDateTime.plus(1, ChronoUnit.HOURS);
        log.info("判断医生助手语音聊天记录 开始时间:{} 结束时间:{} bdUcUserId:{} patientUcId:{}", fiveDaysAgoDateTime, oneHourLaterDateTime, bdUcUserId, ucPatientId);
        TcccTimeRequest tcccTimeRequest = TcccTimeRequest.builder()
                .timeFrom(fiveDaysAgoDateTime)
                .timeTo(oneHourLaterDateTime)
                .ucUserFirst(bdUcUserId)
                .ucUserSecond(ucPatientId)
                .build();

        List<CdrVO> cdrVOList = tcccRecordApi.findListByUcCallerIdAndUcCalleeId(tcccTimeRequest);
        tcccTimeRequest.setUcUserFirst(ucPatientId);
        tcccTimeRequest.setUcUserSecond(bdUcUserId);
        List<CdrVO> cdrVOListPatient = tcccRecordApi.findListByUcCallerIdAndUcCalleeId(tcccTimeRequest);
        cdrVOList.addAll(cdrVOListPatient);
        return CollectionUtil.isNotEmpty(cdrVOList);
    }

    @Override
    public boolean checkIsSendInvalidEvent(RecomStatusJudgeMqMsg recomStatusJudgeMqMsg) {
        return checkPrescriptionStatus(recomStatusJudgeMqMsg.getRecomSerialNumber(), recomStatusJudgeMqMsg.getRecomId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void signForGenerateMedicationPlan(MedicationPlanMqMsg medicationPlanMqMsg) {
        MedicationRecom recom = medicationRecomDao.getMedicationRecomById(medicationPlanMqMsg.getRecomId());
        if (null == recom) {
            log.error("根据参数未查询到处方相关信息：{}", medicationPlanMqMsg);
            return;
        }

        // redis锁+幂等性校验  保证一个处方只有一个用药计划  redis版本较低，无法一次性设置过期时间  先将就吧  问题也不大
        String lockKey = RedisKeyGenerator.genRecomMedicationScheduleRelation(recom.getUcDoctorId(), recom.getUcPatientId());
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(lockKey, recom.getId());
        if (absent == null || !absent) {
            checkAndDealRetrySendMq(lockKey, medicationPlanMqMsg);
            return;
        }
        try {
            redisTemplate.expire(lockKey, 10, TimeUnit.SECONDS);

            // 幂等性处理
            if (checkIsDealMedicationPlan(recom.getId(), recom.getRecomType())) {
                log.error("当前处方已处理用药计划：{}", medicationPlanMqMsg);
                return;
            }
            // 签收埋点-心身临观
//            eventTraceSDK.preSaveBusinessEventRecord(new SignMedicationPlanEvent(),);
            // 查询有效未过期的用药计划
            PatientMedicationSchedule goingSchedule = getEffectiveAndNotExpiredPatientMedicationScheduleByDoctorIdAndPatientId(recom.getDoctorId(), recom.getPatientId());
            PatientMedicationSchedule schedule = buildPatientMedicationScheduleByInlineRecom(recom, medicationPlanMqMsg);
            // 没有有效未过期的数据则直接插入有效未过期的用药计划
            if (null == goingSchedule) {
                buildStatusAndInsertMedicationPlan(schedule, MedicationPlanConstant.EFFECTIVE, MedicationPlanConstant.NOT_EXPIRED);
                dealFollowup(schedule, null, null);
                addSignScheduleTheme(schedule);
                return;
            }

            // 原用药计划处方创建时间与当前记录的处方创建时间在同一天则插入无效已过期记录
            if (DateTimeUtil.isSameDay(recom.getCreatedAt(), goingSchedule.getRecomCreatedAt())) {
                buildStatusAndInsertMedicationPlan(schedule, MedicationPlanConstant.INVALID, MedicationPlanConstant.EXPIRED);
                sendSignForInvalidEventMqMsg(schedule);
                addSignScheduleTheme(schedule);
                return;
            }

            // 原用药计划结束时间晚于新用药计划则插入无效已过期记录
            if (goingSchedule.getEndTime().getTime() >= schedule.getEndTime().getTime()) {
                buildStatusAndInsertMedicationPlan(schedule, MedicationPlanConstant.INVALID, MedicationPlanConstant.EXPIRED);
                sendSignForInvalidEventMqMsg(schedule);
                addSignScheduleTheme(schedule);
                return;
            }

            // 新用药计划结束时间晚于原用药计划
            // 原用药计划改为过期，并插入有效未过期记录
            LambdaUpdateWrapper<PatientMedicationSchedule> updateWrapper = Wrappers.<PatientMedicationSchedule>lambdaUpdate()
                    .eq(PatientMedicationSchedule::getId, goingSchedule.getId())
                    .set(PatientMedicationSchedule::getExpiredFlag, MedicationPlanConstant.EXPIRED);
            patientMedicationScheduleMapper.update(null, updateWrapper);
            sendSignForInvalidEventMqMsg(goingSchedule);
            addSignScheduleTheme(goingSchedule);

            buildStatusAndInsertMedicationPlan(schedule, MedicationPlanConstant.EFFECTIVE, MedicationPlanConstant.NOT_EXPIRED);
            dealFollowup(schedule, goingSchedule.getSerialNumber(), goingSchedule.getId());
        } finally {
            if (redisTemplate.hasKey(lockKey)) {
                redisTemplate.delete(lockKey);
            }
        }
    }

    /**
     * 订单签收触发[健康辅助方除外]  ---  更改兼容健康辅助方[新收入全病程]
     *
     * @param orderSignForMqMsg
     */
    @Override
    public void orderSignFor(OrderSignForMqMsg orderSignForMqMsg) {
        List<MedicationRecom> medicationRecoms = checkNeedPushMsg(orderSignForMqMsg);
        if (CollectionUtil.isEmpty(medicationRecoms)) {
            return;
        }
        sendSignForMsgToPatient(medicationRecoms, orderSignForMqMsg.getOrderSn(), orderSignForMqMsg.getSignForDate());
    }

    /**
     * 校验订单签收消息推送
     * 规则:同一天开的处方只推送一次消息提醒,且当天只能推送一次[前提同一个医患关系]
     *
     * @param orderSignForMqMsg
     * @return 不为空表示可以进行消息推送
     */
    private List<MedicationRecom> checkNeedPushMsg(OrderSignForMqMsg orderSignForMqMsg) {
        if (StringUtils.isBlank(orderSignForMqMsg.getOrderSn()) || CollectionUtils.isEmpty(orderSignForMqMsg.getRecomIdList())) {
            return null;
        }
        //获取处方信息
        List<MedicationRecom> medicationRecomList = getMedicationRecomList(orderSignForMqMsg);
        //获取医患+时间的所有处方信息并过滤当前处方
        List<MedicationRecom> recomList = getALLRecommentByDate(medicationRecomList, orderSignForMqMsg);
        //获取订单状态
        List<OrderStatusVO> orderStatusVOS = getOrderStatusByRecommIds(recomList);
        //判断是否有签收过，有则直接返回，无则发送签收话术
        AtomicBoolean flag = getFlag(recomList, orderStatusVOS);
        if (!flag.get()) {
            log.info("checkNeedPushMsg !flag.get()");
            return null;
        }
        //判断当天是否发送过消息  SEND_SINFOR_MSG@ucPatientId 2024-07-10
        Long ucDoctorId = medicationRecomList.iterator().next().getUcDoctorId();
        Long ucPatientId = medicationRecomList.iterator().next().getUcPatientId();
        String redisKey = RedisKeyGenerator.getCheckPatientHassendMsgPrefixKey(ucPatientId, ucDoctorId);
        Object sendMsg = redisTemplate.opsForValue().get(redisKey);
        if (Objects.nonNull(sendMsg) && (sendMsg.equals(LocalDateTimeUtil.format(LocalDateTime.now(), DatePattern.NORM_DATE_PATTERN)))) {
            log.info("checkNeedPushMsg 当天已发送过消息");
            //当天已发送过消息
            return null;
        }
        return medicationRecomList;
    }

    private AtomicBoolean getFlag(List<MedicationRecom> recomList, List<OrderStatusVO> orderStatusVOS) {
        List<Long> finishedrecomList = orderStatusVOS.stream().filter(s -> OrderStatusEnum.FINISHED.getCode().equals(s.getStatus())).map(OrderStatusVO::getRecomId).collect(Collectors.toList());
        AtomicBoolean flag = new AtomicBoolean(Boolean.FALSE);
        Map<String, List<Long>> medicationRecomMap = recomList.stream().collect(Collectors.groupingBy(s -> LocalDateTimeUtil.format(LocalDateTimeUtil.of(s.getCreatedAt()), DatePattern.NORM_DATE_PATTERN), Collectors.mapping(MedicationRecom::getId, Collectors.toList())));
        //为空标识可以触发签收话术
        if (CollectionUtil.isEmpty(medicationRecomMap)) {
            flag.set(Boolean.TRUE);
            return flag;
        }
        //校验是否存在已签收的
        medicationRecomMap.forEach((data, orderStatusVOList) -> {
            if (medicationRecomMap.get(data).stream().noneMatch(finishedrecomList::contains)) {
                //表示当天不存在处方已被签收
                log.info("checkNeedPushMsg 表示当天不存在处方已被签收");
                flag.set(Boolean.TRUE);
            }
        });
        return flag;
    }

    private List<OrderStatusVO> getOrderStatusByRecommIds(List<MedicationRecom> recomList) {
        if (CollectionUtil.isEmpty(recomList)) {
            return Lists.newArrayList();
        }
        List<String> recomSnList = recomList.stream().map(MedicationRecom::getSerialNumber).collect(Collectors.toList());
        //获取处方对应的订单状态
        return orderRemoteService.getOrderInfoByRecomIdAndBussType(recomSnList, null);
    }

    private List<MedicationRecom> getALLRecommentByDate(List<MedicationRecom> medicationRecomList, OrderSignForMqMsg orderSignForMqMsg) {
        if (CollectionUtil.isEmpty(medicationRecomList)) {
            return Collections.emptyList();
        }
        Long ucDoctorId = medicationRecomList.iterator().next().getUcDoctorId();
        Long ucPatientId = medicationRecomList.iterator().next().getUcPatientId();
        List<String> dateList = medicationRecomList.stream().map(s -> LocalDateTimeUtil.format(LocalDateTimeUtil.of(s.getCreatedAt()), DatePattern.NORM_DATE_PATTERN)).collect(Collectors.toList());
        //中西药
        List<MedicationRecom> recomList = drMedicationRecomService.getByDateListAndUcPatientId(ucPatientId, ucDoctorId, dateList);
        if (!PrescriptionTypeEnum.HEALTH_TYPE.getCode().equals(orderSignForMqMsg.getPrescriptionType())) {
            recomList.removeIf(recomm -> orderSignForMqMsg.getRecomIdList().contains(recomm.getId()));
        }
        //健康辅助方
        List<HealthPrescriptionDetailVO> healthPrescripList = iHealthPrescriptionService.getByDateListUcDoctorIdAndUcPatientId(ucPatientId, ucDoctorId, dateList);
        if (PrescriptionTypeEnum.HEALTH_TYPE.getCode().equals(orderSignForMqMsg.getPrescriptionType())) {
            healthPrescripList.removeIf(recomm -> orderSignForMqMsg.getRecomIdList().contains(recomm.getId()));
        }
        List<MedicationRecom> healthMedicationRecoms = BeanUtil.copyToList(healthPrescripList, MedicationRecom.class);
        //组合
        recomList.addAll(healthMedicationRecoms);
        return recomList;
    }

    private List<MedicationRecom> getMedicationRecomList(OrderSignForMqMsg orderSignForMqMsg) {
        if (PrescriptionTypeEnum.HEALTH_TYPE.getCode().equals(orderSignForMqMsg.getPrescriptionType())) {
            //健康辅助方
            List<HealthPrescriptionDetailVO> healthPrescriptionDetailVOS = iHealthPrescriptionService.queryHealthPrescripByIds(orderSignForMqMsg.getRecomIdList());
            return BeanUtil.copyToList(healthPrescriptionDetailVOS, MedicationRecom.class);
        }
        //中西药
        return drMedicationRecomService.getMedicationRecomInfos(orderSignForMqMsg.getRecomIdList());
    }

    /**
     * 处方订单[健康辅助方订单除外]签收后,以医助身份发送消息到患者私聊群 [2024.7 - 全病程优化1.3] --- 更改兼容健康辅助方[新收入全病程]
     *
     * @param medicationRecomList
     */
    private void sendSignForMsgToPatient(List<MedicationRecom> medicationRecomList, String orderSn, Date signForDate) {
        Long ucPatientId = medicationRecomList.iterator().next().getUcPatientId();
        Long ucDoctorId = medicationRecomList.iterator().next().getUcDoctorId();
        log.info("sendSignForMsgToPatient ucPatientId:{},ucDoctorId:{}", ucPatientId, ucDoctorId);
        DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(ucDoctorId);
        if (Objects.isNull(doctorVO)) {
            log.warn("invoke sendSignForMsgToPatient doctorVO is null,medicationRecomList:{}", JSONObject.toJSON(medicationRecomList));
            return;
        }
        CommonResponse<PatientGroupChatIdDTO> response = imServiceApi.getPatientGroupChatIdByGroupType(ucPatientId, ucDoctorId, ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
        if (Objects.isNull(response) || !response.isSuccess() || Objects.isNull(response.getData())) {
            log.warn("invoke sendSignForMsgToPatient 未查询到私聊群信息:ucDoctorId:{}, ucPatientId:{}", ucDoctorId, ucPatientId);
            return;
        }
        String groupId = response.getData().getPrivateGroupId();
        //获取签收工单触达规则
        List<WorkOrderRuleConfigVO> workOrderRuleConfigVOList = workOrderRuleConfigRemoteApi.getRuleListByBusinessType(WorkOrderBusinessTypeEnum.SIGN.getCode()).getData();
        Map<Integer, WorkOrderRuleConfigVO> workOrderRuleConfigVOMap = Optional.ofNullable(workOrderRuleConfigVOList).orElse(Lists.newArrayList()).stream().collect(toMap(WorkOrderRuleConfigVO::getAccessType, Function.identity()));
        WorkOrderRuleConfigVO workOrderRuleConfigVO = workOrderRuleConfigVOMap.get(AccessTypeEnum.ACCESS_TYPE_IM.getCode());
        if (Objects.isNull(workOrderRuleConfigVO)) {
            return;
        }
        StringBuilder msg = new StringBuilder(String.format(workOrderRuleConfigVO.getAccessContent(), doctorVO.getName()));
        //拼接医生处方嘱托
        if (CollectionUtils.isNotEmpty(medicationRecomList) && (
                CollectionUtils.isNotEmpty(medicationRecomList.stream().filter(s -> StrUtil.isNotBlank(s.getTaboo())).collect(Collectors.toList())) ||
                        CollectionUtils.isNotEmpty(medicationRecomList.stream().filter(s -> StrUtil.isNotBlank(s.getAdvice())).collect(Collectors.toList())))) {
            if (!judgBlank(medicationRecomList)) {
                msg.append("\n【");
                for (MedicationRecom recom : medicationRecomList) {
                    StringBuilder doctorAdvice = new StringBuilder();
                    if (StringUtils.isNotBlank(recom.getTaboo()) || StringUtils.isNotBlank(recom.getAdvice())) {
                        if (StringUtils.isNotBlank(recom.getTaboo()) && !com.naiterui.ehp.bs.recommend.constant.PrescriptionConstant.NO_TABOOS.equals(recom.getTaboo())) {
                            doctorAdvice.append(recom.getTaboo());
                        }
                        if (StringUtils.isNotBlank(recom.getTaboo()) && !com.naiterui.ehp.bs.recommend.constant.PrescriptionConstant.NO_TABOOS.equals(recom.getTaboo()) && StringUtils.isNotBlank(recom.getAdvice())) {
                            doctorAdvice.append(com.naiterui.ehp.bs.recommend.constant.PrescriptionConstant.SEMICOLON);
                        }
                        if (StringUtils.isNotBlank(recom.getAdvice())) {
                            doctorAdvice.append(recom.getAdvice());
                        }
                    }
                    if (StringUtils.isNotBlank(doctorAdvice.toString())) {
                        if (medicationRecomList.size() > com.naiterui.ehp.bs.recommend.constant.PrescriptionConstant.QUERY_TYPE_NEW
                                && !com.naiterui.ehp.bs.recommend.constant.PrescriptionConstant.SEMICOLON.equals(doctorAdvice.
                                charAt(doctorAdvice.length() - com.naiterui.ehp.bs.recommend.constant.PrescriptionConstant.QUERY_TYPE_NEW))) {
                            doctorAdvice.append(com.naiterui.ehp.bs.recommend.constant.PrescriptionConstant.SEMICOLON);
                        }
                        msg.append(doctorAdvice);
                    }
                }
                msg.append("】");
            }
        }
        log.info("sendSignForMsgToPatient msg-after:{}", msg);
        //判断订单是否存在未取消的售后单
        if (postsaleRemoteService.checkOrderHasUnfinishedPostSale(orderSn)) {
            log.info("invoke sendSignForMsgToPatient checkOrderHasUnfinishedPostSale true");
            return;
        }
        //免打扰消息推送
        String redisKey = RedisKeyGenerator.getCheckPatientHassendMsgPrefixKey(ucPatientId, ucDoctorId);
        Object sendMsg = redisTemplate.opsForValue().get(redisKey);
        if (Objects.nonNull(sendMsg) && (sendMsg.equals(LocalDateTimeUtil.format(LocalDateTime.now(), DatePattern.NORM_DATE_PATTERN)))) {
            //当天已发送过消息
            return;
        }
        redisTemplate.opsForValue().set(redisKey, LocalDateTimeUtil.format(LocalDateTime.now(), DatePattern.NORM_DATE_PATTERN), 24, TimeUnit.HOURS);
        CheckPatientSignForMsgReadMqMsg checkPatientSignForMsgReadMqMsg = CheckPatientSignForMsgReadMqMsg.builder()
                .groupId(groupId)
                .ucPatientId(ucPatientId)
                .ucDoctorId(ucDoctorId)
                .orderSn(orderSn)
                .serialNumberList(medicationRecomList.stream().map(MedicationRecom::getSerialNumber).collect(Collectors.toList()))
                .signForDate(signForDate)
                .build();
        AdminMsgSendMonitoringDTO adminMsgSendMonitoringDTO = AdminMsgSendMonitoringDTO.builder()
                .ucPatientId(ucPatientId)
                .ucDoctorId(ucDoctorId)
                .groupId(groupId)
                .content(msg.toString())
                .notdisturbFlag(Boolean.TRUE)
                .notdisturbStartHour(notdisturbStartHour)
                .notdisturbStartMinutes(notdisturbStartMinutes)
                .notdisturbEndHour(notdisturbEndHour)
                .notdisturbEndMinutes(notdisturbEndMinutes)
                .monitoringSeconds(monitoringSeconds)
                .intervalDays(intervalDays)
                .checkGroupTypeList(Lists.newArrayList(ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue()))
                .callBackUrl(requestUrlPriefix + ServiceNameConstants.RECOMMEND + "/inner/accept/signFor/sendDelayMsgByAdmin/callback")
                .businessJSON(JSONObject.toJSONString(checkPatientSignForMsgReadMqMsg))
                .build();
        Long delaySeconds = getDelaySeconds(workOrderRuleConfigVO);
        if (delaySeconds <= 0) {
            log.info("invoke sendDelayMsgByAdmin,adminMsgSendMonitoringDTO:{}", JSON.toJSONString(adminMsgSendMonitoringDTO));
            imServiceApi.sendDelayMsgByAdmin(adminMsgSendMonitoringDTO);
        } else {
            mqMessageHandler.sendSelfDefineDelayMsg(sinforDelaySendImMsgTopic, sinforDelaySendImMsgTag, delaySeconds, DelaySendSignForImMsgMqMsg.builder().adminMsgSendMonitoringDTO(adminMsgSendMonitoringDTO).build());
        }
    }

    /**
     * 延迟发送签收免打扰IM消息
     *
     * @param delaySendSignForImMsgMqMsg
     */
    @Override
    public void delaySendSignForImMsg(DelaySendSignForImMsgMqMsg delaySendSignForImMsgMqMsg) {
        imServiceApi.sendDelayMsgByAdmin(delaySendSignForImMsgMqMsg.getAdminMsgSendMonitoringDTO());
    }

    /**
     * 签收IM已发 -> 发送延迟MQ校验已读情况
     *
     * @param businessJSON
     * @param msgId
     */
    @Override
    public void sendDelayMsgByAdminCallback(String businessJSON, String msgId) {
        CheckPatientSignForMsgReadMqMsg checkPatientSignForMsgReadMqMsg = JSONObject.parseObject(businessJSON, CheckPatientSignForMsgReadMqMsg.class);
        //缓存IM消息
        cacheSignForImMsg(msgId, checkPatientSignForMsgReadMqMsg.getSerialNumberList().iterator().next(), checkPatientSignForMsgReadMqMsg.getUcDoctorId(), checkPatientSignForMsgReadMqMsg.getUcPatientId());
        checkPatientSignForMsgReadMqMsg.setMsgId(msgId);
        CheckSignForImAndSmsReadMqMsg checkSignForImAndSmsReadMqMsg = CheckSignForImAndSmsReadMqMsg.builder()
                .checkPatientSignForMsgReadMqMsg(checkPatientSignForMsgReadMqMsg)
                .build();
        // 订单关联发送的签收IM msgId
        orderRemoteService.associatOrderSignMsgId(checkPatientSignForMsgReadMqMsg.getOrderSn(), msgId);
        List<WorkOrderRuleConfigVO> workOrderRuleConfigVOList = workOrderRuleConfigRemoteApi.getRuleListByBusinessType(WorkOrderBusinessTypeEnum.SIGN.getCode()).getData();
        Map<Integer, WorkOrderRuleConfigVO> workOrderRuleConfigVOMap = Optional.ofNullable(workOrderRuleConfigVOList).orElse(Lists.newArrayList()).stream().collect(toMap(WorkOrderRuleConfigVO::getAccessType, Function.identity()));
        WorkOrderRuleConfigVO workOrderRuleConfigVO = workOrderRuleConfigVOMap.get(AccessTypeEnum.ACCESS_TYPE_SMS.getCode());
        if (Objects.isNull(workOrderRuleConfigVO)) {
            return;
        }
        Long delaySeconds = getDelaySeconds(workOrderRuleConfigVO);
        if (delaySeconds <= 0) {
            mqMessageHandler.sendMsg(sinforImOrSmsReadCheckTopic, sinforImOrSmsReadCheckTag, checkSignForImAndSmsReadMqMsg);
        } else {
            mqMessageHandler.sendSelfDefineDelayMsg(sinforImOrSmsReadCheckTopic, sinforImOrSmsReadCheckTag, delaySeconds, checkSignForImAndSmsReadMqMsg);
        }
    }

    /**
     * 缓存订单签收发送后的IM消息(48h),用于消息已读后完成工单
     *
     * @param msgId        消息ID
     * @param serialNumber 处方编号
     */
    private void cacheSignForImMsg(String msgId, String serialNumber, Long ucDoctorId, Long ucPatientId) {
        // 需要缓存完成工单时传给中台的参数数据
        String redisKey = RedisKeyGenerator.getMsgReadNotifyPrefixKey(Long.parseLong(msgId));
        SignForCompleteMqMsg msg = new SignForCompleteMqMsg();
        msg.setRecomSn(serialNumber);
        msg.setUcDoctorId(ucDoctorId);
        msg.setUcPatientId(ucPatientId);
        msg.setSendSecondMsgFlag(Boolean.FALSE);
        String value = JSON.toJSONString(msg);
        log.info("cache cacheSignForImMsg key:{}, value:{}", redisKey, value);
        redisTemplate.opsForValue().set(redisKey, value, MSG_READ_NOTIFY_PREFIX_OVER_SECONDS, TimeUnit.SECONDS);
    }

    /**
     * 动态获取工单触达方式的触达时间
     *
     * @param workOrderRuleConfigVO
     * @return
     */
    private Long getDelaySeconds(WorkOrderRuleConfigVO workOrderRuleConfigVO) {
        Long delaySeconds = 0L;
        if (workOrderRuleConfigVO.getAccessOpportunityType().equals(AccessOpportunityTypeEnum.CRON_EXPRESSION.getCode())) {
            String cronExpression = workOrderRuleConfigVO.getAccessOpportunityValue();
            Date lastExecutionTime = getLastExecutionTime(cronExpression);
            if (Objects.nonNull(lastExecutionTime)) {
                delaySeconds = (lastExecutionTime.getTime() - new Date().getTime()) / 1000;
            }
        } else if (workOrderRuleConfigVO.getAccessOpportunityType().equals(AccessOpportunityTypeEnum.DELAY_TIME.getCode())) {
            delaySeconds = Long.valueOf(workOrderRuleConfigVO.getAccessOpportunityValue());
        }
        return delaySeconds;
    }

    /**
     * 校验签收IM消息是否已读
     *
     * @param checkSignForImReadMqMsg
     */
    @Override
    public void checkSignForImAndSmsRead(CheckSignForImAndSmsReadMqMsg checkSignForImReadMqMsg) {
        CheckPatientSignForMsgReadMqMsg checkPatientSignForMsgReadMqMsg = checkSignForImReadMqMsg.getCheckPatientSignForMsgReadMqMsg();
        List<WorkOrderRuleConfigVO> workOrderRuleConfigVOList = workOrderRuleConfigRemoteApi.getRuleListByBusinessType(WorkOrderBusinessTypeEnum.SIGN.getCode()).getData();
        Map<Integer, WorkOrderRuleConfigVO> workOrderRuleConfigVOMap = Optional.ofNullable(workOrderRuleConfigVOList).orElse(Lists.newArrayList()).stream().collect(toMap(WorkOrderRuleConfigVO::getAccessType, Function.identity()));
        if (Objects.equals(CheckSignForImAndSmsReadMqMsg.CHECK_IM_READ, checkSignForImReadMqMsg.getCheckSwich()) && StrUtil.isNotEmpty(checkSignForImReadMqMsg.getCheckPatientSignForMsgReadMqMsg().getMsgId()) && checkSinforAccess(AccessTypeEnum.ACCESS_TYPE_SMS.getCode(), checkPatientSignForMsgReadMqMsg)) {
            // 发送短信
            DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(checkPatientSignForMsgReadMqMsg.getUcDoctorId());
            WorkOrderRuleConfigVO smsWorkOrderRuleConfigVO = workOrderRuleConfigVOMap.get(AccessTypeEnum.ACCESS_TYPE_SMS.getCode());
            if (Objects.isNull(smsWorkOrderRuleConfigVO)) {
                return;
            }
            PatientFourTemplateReq req = new PatientFourTemplateReq();
            req.setDoctorName(doctorVO.getName());
            SendSmsRequest sendSmsRequest = SendSmsRequest.builder()
                    .sendType(AccountTypeEnum.DOCTOR.getValue())
                    .sendTypeSnapshot("通用-提醒类")
                    .templateId(smsWorkOrderRuleConfigVO.getAccessContent())
                    .sendPerson(AccountTypeEnum.SYSTEM.getDescription())
                    .sendPersonId(0L)
                    .sendPersonRole(AccountTypeEnum.SYSTEM.getValue())
                    .receivePersonId(checkPatientSignForMsgReadMqMsg.getUcPatientId())
                    .receivePersonRole(AccountTypeEnum.PATIENT.getValue())
                    .doctorUcId(checkPatientSignForMsgReadMqMsg.getUcDoctorId())
                    .patientUcId(checkPatientSignForMsgReadMqMsg.getUcPatientId())
                    .templateParas(JSON.parseObject(JSON.toJSONString(req)))
                    .build();
            SmsResultVO smsResultVOResult = smsInfoRemoteInnerApi.sendSms(sendSmsRequest).getData();
            checkPatientSignForMsgReadMqMsg.setSmsMsgId(smsResultVOResult.getSmsMsgId());
            // 缓存短信ID,用于已读完成工单
            cacheSignForSmsMsg(smsResultVOResult.getSmsMsgId(), checkPatientSignForMsgReadMqMsg.getSerialNumberList().iterator().next(), checkPatientSignForMsgReadMqMsg.getUcDoctorId(), checkPatientSignForMsgReadMqMsg.getUcPatientId());
            // 新老患者检测
            if (!checkPatientIsNew(WorkOrderBusinessTypeEnum.SIGN.getCode(), checkPatientSignForMsgReadMqMsg.getUcPatientId())) {
                log.info("check patient is old,UcPatientId:{}", checkPatientSignForMsgReadMqMsg.getUcPatientId());
            } else {
                // 延迟MQ检测短信已读 -> 获取动态配置
                WorkOrderRuleConfigVO workOrderRuleConfigVO = workOrderRuleConfigVOMap.get(AccessTypeEnum.ACCESS_TYPE_WORKORDER.getCode());
                if (Objects.isNull(workOrderRuleConfigVO)) {
                    return;
                }
                Long delaySeconds = getDelaySeconds(workOrderRuleConfigVO);
                CheckSignForImAndSmsReadMqMsg checkSignForImAndSmsReadMqMsg = CheckSignForImAndSmsReadMqMsg.builder()
                        .checkSwich(CheckSignForImAndSmsReadMqMsg.CHECK_SMS_READ)
                        .checkPatientSignForMsgReadMqMsg(checkPatientSignForMsgReadMqMsg)
                        .build();
                if (delaySeconds <= 0L) {
                    mqMessageHandler.sendMsg(sinforImOrSmsReadCheckTopic, sinforImOrSmsReadCheckTag, checkSignForImAndSmsReadMqMsg);
                } else {
                    mqMessageHandler.sendSelfDefineDelayMsg(sinforImOrSmsReadCheckTopic, sinforImOrSmsReadCheckTag, delaySeconds, checkSignForImAndSmsReadMqMsg);
                }
            }
        } else if (Objects.equals(CheckSignForImAndSmsReadMqMsg.CHECK_SMS_READ, checkSignForImReadMqMsg.getCheckSwich()) && StrUtil.isNotEmpty(checkSignForImReadMqMsg.getCheckPatientSignForMsgReadMqMsg().getSmsMsgId()) && checkSinforAccess(AccessTypeEnum.ACCESS_TYPE_WORKORDER.getCode(), checkPatientSignForMsgReadMqMsg)) {
            // 推送健管签收工单创建事件
            SignForAssistantCreateMqMsg signForAssistantCreateMqMsg = new SignForAssistantCreateMqMsg();
            signForAssistantCreateMqMsg.setUcDoctorId(checkPatientSignForMsgReadMqMsg.getUcDoctorId());
            signForAssistantCreateMqMsg.setUcPatientId(checkPatientSignForMsgReadMqMsg.getUcPatientId());
            signForAssistantCreateMqMsg.setOrderSn(checkPatientSignForMsgReadMqMsg.getOrderSn());
            signForAssistantCreateMqMsg.setSerialNumberList(checkPatientSignForMsgReadMqMsg.getSerialNumberList());
            signForAssistantCreateMqMsg.setSignForDate(checkPatientSignForMsgReadMqMsg.getSignForDate());
            mqMessageHandler.sendMsg(workOrderEventTopic, signForAssistantCreateEventTag, signForAssistantCreateMqMsg);
        }
    }

    /**
     * 缓存订单签收发送后的SMS短信(48h),用于短信消息已读后完成工单
     *
     * @param smsId        SMS短信ID
     * @param serialNumber 处方编号
     */
    private void cacheSignForSmsMsg(String smsId, String serialNumber, Long ucDoctorId, Long ucPatientId) {
        // 需要缓存完成工单时传给中台的参数数据
        String redisKey = RedisKeyGenerator.getCacheSinforSmsMsgPrefix(smsId);
        SignForCompleteMqMsg msg = new SignForCompleteMqMsg();
        msg.setRecomSn(serialNumber);
        msg.setUcDoctorId(ucDoctorId);
        msg.setUcPatientId(ucPatientId);
        msg.setSendSecondMsgFlag(Boolean.FALSE);
        String value = JSON.toJSONString(msg);
        log.info("cache cacheSignForSmsMsg key:{}, value:{}", redisKey, value);
        redisTemplate.opsForValue().set(redisKey, value, MSG_READ_NOTIFY_PREFIX_OVER_SECONDS, TimeUnit.SECONDS);
    }

    /**
     * 触达规则校验
     *
     * @param accessType                      触达类型
     * @param checkPatientSignForMsgReadMqMsg
     * @return
     */
    private Boolean checkSinforAccess(Integer accessType, CheckPatientSignForMsgReadMqMsg checkPatientSignForMsgReadMqMsg) {
        if (ObjectUtil.equals(AccessTypeEnum.ACCESS_TYPE_SMS.getCode(), accessType)) {
            //触发发送SMS: 订单是否存在未取消的售后单 && 校验IM是否未读
            if (postsaleRemoteService.checkOrderHasUnfinishedPostSale(checkPatientSignForMsgReadMqMsg.getOrderSn())) {
                log.info("当前订单存在未取消的售后单、不再发送SMS");
                return Boolean.FALSE;
            }
            if (imServiceApi.checkMsgRead(Long.valueOf(checkPatientSignForMsgReadMqMsg.getMsgId()), checkPatientSignForMsgReadMqMsg.getUcPatientId(), UserTypeEnum.PATIENT.getValue()).getData()) {
                log.info("IM消息已读、不再发送SMS");
                return Boolean.FALSE;
            }
        } else if (ObjectUtil.equals(AccessTypeEnum.ACCESS_TYPE_WORKORDER.getCode(), accessType)) {
            //触发生成工单: 订单是否存在未取消的售后单 && 校验IM是否未读 && 校验SMS是否未读 && 是否新患者
            if (postsaleRemoteService.checkOrderHasUnfinishedPostSale(checkPatientSignForMsgReadMqMsg.getOrderSn())) {
                log.info("当前订单存在未取消的售后单、不再生成工单");
                return Boolean.FALSE;
            }
            if (imServiceApi.checkMsgRead(Long.valueOf(checkPatientSignForMsgReadMqMsg.getMsgId()), checkPatientSignForMsgReadMqMsg.getUcPatientId(), UserTypeEnum.PATIENT.getValue()).getData()) {
                log.info("IM消息已读、不再生成工单");
                return Boolean.FALSE;
            }
            if (smsInfoRemoteInnerApi.checkSmsRead(checkPatientSignForMsgReadMqMsg.getSmsMsgId()).getData()) {
                log.info("SMS短信已读、不再生成工单");
                return Boolean.FALSE;
            }
            if (!checkPatientIsNew(WorkOrderBusinessTypeEnum.SIGN.getCode(), checkPatientSignForMsgReadMqMsg.getUcPatientId())) {
                log.info("当前患者为老患者、不再生成工单");
                return Boolean.FALSE;
            }
        }
        return Boolean.TRUE;
    }

    /**
     * 新老患者检测
     * 老患者: 只要达成一次: IM已读｜短信已读｜虚拟电话触达(通话15秒)
     *
     * @return 新患者返回 True
     */
    private Boolean checkPatientIsNew(Integer businessType, Long ucUserId) {
        WorkOrderUserTagVO workOrderUserTagVO = workOrderUserTagRemoteApi.getWorkOrderUserTagByUserId(businessType, ucUserId).getData();
        if (Objects.isNull(workOrderUserTagVO)) {
            return Boolean.TRUE;
        }
        return ObjectUtil.notEqual(workOrderUserTagVO.getTag(), WorkOrderUserTagVO.OLD_PATIENT);
    }

    /**
     * 根据 Cron 表达式获取下一次的执行时间
     *
     * @param cronExpression
     * @return
     */
    private Date getLastExecutionTime(String cronExpression) {
        try {
            CronExpression expression = new CronExpression(cronExpression);
            return expression.getNextValidTimeAfter(new Date());
        } catch (Exception e) {
            log.error("incoke getLastExecutionTime error", e);
            return null;
        }
    }

    private Boolean judgBlank(List<MedicationRecom> medicationRecomList) {
        Set<String> adviceSet = medicationRecomList.stream().filter(advice -> StringUtils.isNotBlank(advice.getAdvice())).map(MedicationRecom::getAdvice).collect(Collectors.toSet());
        Set<String> taBooSet = new HashSet<>();
        medicationRecomList.stream().forEach(medicat -> {
            if (StringUtils.isNotBlank(medicat.getTaboo())) {
                taBooSet.addAll(Arrays.asList(medicat.getTaboo().split(",")));
            }
        });
        if (CollectionUtil.isEmpty(adviceSet) && CollectionUtil.isNotEmpty(taBooSet) && taBooSet.size() == 1 && com.naiterui.ehp.bs.recommend.constant.PrescriptionConstant.NO_TABOOS.equals(taBooSet.iterator().next())) {
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    @Override
    public void acceptSignForMsgDelayFirstCallback(String businessJSON, String msgId) {
        try {
            //发送12h的延时MQ -- 判断是否继续发第二条提醒消息
            CheckPatientSignForMsgReadMqMsg checkPatientSignForMsgReadMqMsg = JSONObject.parseObject(businessJSON, CheckPatientSignForMsgReadMqMsg.class);
            checkPatientSignForMsgReadMqMsg.setMsgId(msgId);
            checkPatientSignForMsgReadMqMsg.setMessageId(UUID.randomUUID().toString());
            mqMessageHandler.sendSelfDefineDelayMsg(informPatientSignForTopic, checkPatientSignForMsgReadDelayTag, checkPatientSignForMsgReadDelayTime, checkPatientSignForMsgReadMqMsg);
            cacheSignForMsgInfo(msgId, checkPatientSignForMsgReadMqMsg.getSerialNumberList().iterator().next(), checkPatientSignForMsgReadMqMsg.getUcDoctorId(), checkPatientSignForMsgReadMqMsg.getUcPatientId());
        } catch (Exception e) {
            log.error("Error decoding businessJSON: {}", e);
        }
    }

    /**
     * 缓存订单签收发送后的第一条信息(48h),用于消息已读后完成工单
     *
     * @param msgId        消息ID
     * @param serialNumber 处方编号
     */
    private void cacheSignForMsgInfo(String msgId, String serialNumber, Long ucDoctorId, Long ucPatientId) {
        // 需要缓存完成工单时传给中台的参数数据
        String redisKey = RedisKeyGenerator.getMsgReadNotifyPrefixKey(Long.parseLong(msgId));
        SignForCompleteMqMsg msg = new SignForCompleteMqMsg();
        msg.setRecomSn(serialNumber);
        msg.setUcDoctorId(ucDoctorId);
        msg.setUcPatientId(ucPatientId);
        msg.setSendSecondMsgFlag(Boolean.FALSE);
        String value = JSON.toJSONString(msg);
        log.info("cache sinforMsgReadNotifyMqMsg key:{}, value:{}", redisKey, value);
        redisTemplate.opsForValue().set(redisKey, value, MSG_READ_NOTIFY_PREFIX_OVER_SECONDS, TimeUnit.SECONDS);
    }

    /**
     * 短信已读
     *
     * @param smsMsgReadMqMsg
     */
    @Override
    public void smsMsgRead(SmsMsgReadMqMsg smsMsgReadMqMsg) {
        log.info("start invoke smsMsgRead,smsMsgReadMqMsg:{}", JSONObject.toJSON(smsMsgReadMqMsg));
        if (Objects.isNull(smsMsgReadMqMsg) || Objects.isNull(smsMsgReadMqMsg.getSmsId())) {
            return;
        }
        String redisKey = RedisKeyGenerator.getCacheSinforSmsMsgPrefix(smsMsgReadMqMsg.getSmsId());
        Object object = redisTemplate.opsForValue().get(redisKey);
        if (Objects.isNull(object)) {
            log.info("缓存不存在sms信息,结束流程");
            return;
        }
        SignForCompleteMqMsg signForCompleteMqMsg = JSON.parseObject((String) object, SignForCompleteMqMsg.class);
        signForCompleteMqMsg.setReason(WorkOrderConstant.AutoCompleteReason.SIGN_FOR_PATIENT_READ_SMS);
        log.info("签收SMS短信已读去完成工单,msgId:{},signForCompleteMqMsg:{}", smsMsgReadMqMsg.getSmsId(), JSON.toJSONString(signForCompleteMqMsg));
        if (checkPatientIsNew(WorkOrderBusinessTypeEnum.SIGN.getCode(), signForCompleteMqMsg.getUcPatientId())) {
            // 新老患者判定 -> 新患者 ->  更新标签
            WorkOrderUserTagDTO workOrderUserTagDTO = WorkOrderUserTagDTO.builder()
                    .businessType(WorkOrderBusinessTypeEnum.SIGN.getCode())
                    .ucUserId(signForCompleteMqMsg.getUcPatientId())
                    .accessType(AccessTypeEnum.ACCESS_TYPE_SMS.getCode())
                    .bussinessId(smsMsgReadMqMsg.getSmsId().toString())
                    .tag(WorkOrderUserTagDTO.OLD_PATIENT)
                    .build();
            workOrderUserTagRemoteApi.updateUserTag(workOrderUserTagDTO);
            log.info("更新签收工单新老患者信息,workOrderUserTagDTO:{}", JSON.toJSONString(workOrderUserTagDTO));
        }
        // 发送自动完成工单事件
        mqMessageHandler.sendMsg(workOrderEventTopic, signForCompleteEventTag, signForCompleteMqMsg);
        redisTemplate.delete(redisKey);
    }

    /**
     * 消息已读
     *
     * @param msgReadNotifyMqMsg
     */
    @Override
    public void sinforMsgReadNotifyMqMsg(MsgReadNotifyMqMsg msgReadNotifyMqMsg) {
        log.info("start invoke sinforMsgReadNotifyMqMsg,msgReadNotifyMqMsg:{}", JSONObject.toJSON(msgReadNotifyMqMsg));
        if (Objects.isNull(msgReadNotifyMqMsg) || Objects.isNull(msgReadNotifyMqMsg.getMsgId())) {
            return;
        }
        String redisKey = RedisKeyGenerator.getMsgReadNotifyPrefixKey(msgReadNotifyMqMsg.getMsgId());
        Object object = redisTemplate.opsForValue().get(redisKey);
        if (Objects.isNull(object)) {
            log.info("缓存不存在消息信息，结束流程");
            return;
        }
        SignForCompleteMqMsg signForCompleteMqMsg = JSON.parseObject((String) object, SignForCompleteMqMsg.class);
        signForCompleteMqMsg.setReason(WorkOrderConstant.AutoCompleteReason.SIGN_FOR_PATIENT_READ);
        //判断是否是指定的人已读 再执行后续业务 已读的话调用监管服务再去完成工单
        if (!msgReadNotifyMqMsg.getUcUserId().equals(signForCompleteMqMsg.getUcPatientId()) || !UserTypeEnum.PATIENT.getValue().equals(msgReadNotifyMqMsg.getIdentityType())) {
            log.info("不是患者已读签收消息，结束流程");
            return;
        }
        log.info("签收消息已读去完成工单，msgId:{},signForCompleteMqMsg:{}", msgReadNotifyMqMsg.getMsgId(), JSON.toJSONString(signForCompleteMqMsg));
        if (checkPatientIsNew(WorkOrderBusinessTypeEnum.SIGN.getCode(), signForCompleteMqMsg.getUcPatientId())) {
            //新老患者判定 -> 新患者 ->  更新标签
            WorkOrderUserTagDTO workOrderUserTagDTO = WorkOrderUserTagDTO.builder()
                    .businessType(WorkOrderBusinessTypeEnum.SIGN.getCode())
                    .ucUserId(signForCompleteMqMsg.getUcPatientId())
                    .accessType(AccessTypeEnum.ACCESS_TYPE_IM.getCode())
                    .bussinessId(msgReadNotifyMqMsg.getMsgId().toString())
                    .tag(WorkOrderUserTagDTO.OLD_PATIENT)
                    .build();
            workOrderUserTagRemoteApi.updateUserTag(workOrderUserTagDTO);
            log.info("更新签收工单新老患者信息,workOrderUserTagDTO:{}", JSON.toJSONString(workOrderUserTagDTO));
        }
        // 发送自动完成工单事件
        mqMessageHandler.sendMsg(workOrderEventTopic, signForCompleteEventTag, signForCompleteMqMsg);
        redisTemplate.delete(redisKey);
    }

    /**
     * 订单签收延迟MQ(12h) -- 判断消息是否已读
     *
     * @param checkPatientSignForMsgReadMqMsg
     */
    @Override
    public void checkPatientSignForMsgRead(CheckPatientSignForMsgReadMqMsg checkPatientSignForMsgReadMqMsg) {
        //判断消息是否已读
        CommonResponse<Boolean> checkMsgReadResponse = imServiceApi.checkMsgRead(Long.valueOf(checkPatientSignForMsgReadMqMsg.getMsgId()), checkPatientSignForMsgReadMqMsg.getUcPatientId(), UserTypeEnum.PATIENT.getValue());
        if (Boolean.TRUE.equals(checkMsgReadResponse.getData())) {
            return;
        }
        //判断订单是否存在未取消的售后单
        if (postsaleRemoteService.checkOrderHasUnfinishedPostSale(checkPatientSignForMsgReadMqMsg.getOrderSn())) {
            log.info("invoke checkPatientSignForMsgRead checkOrderHasUnfinishedPostSale true");
            return;
        }
        //未读 --> 发送第二条提醒消息
        String redisKey = RedisKeyGenerator.getMsgReadNotifyPrefixKey(Long.valueOf(checkPatientSignForMsgReadMqMsg.getMsgId()));
        Object object = redisTemplate.opsForValue().get(redisKey);
        if (Objects.isNull(object)) {
            log.info("缓存不存在第一条消息记录,结束流程");
            return;
        }
        SignForCompleteMqMsg signForCompleteMqMsg = JSON.parseObject((String) object, SignForCompleteMqMsg.class);
        if (Objects.nonNull(signForCompleteMqMsg.getSendSecondMsgFlag()) && signForCompleteMqMsg.getSendSecondMsgFlag()) {
            log.info("第二条签收消息已发送,结束流程");
            return;
        }
        SendNoDisturbingMsgDTO sendNoDisturbingMsgDTO = SendNoDisturbingMsgDTO.builder()
                .groupId(checkPatientSignForMsgReadMqMsg.getGroupId()).msg(orderSignForSecondMsgToPatient)
                .noDisturbingStartTime(noDisturbingStartTime).noDisturbingEndTime(noDisturbingEndTime)
                .callBackUrl(requestUrlPriefix + ServiceNameConstants.RECOMMEND + "/inner/accept/signForMsg/delay/callback-2")
                .businessJSON(JSONObject.toJSONString(checkPatientSignForMsgReadMqMsg))
                .build();
        imServiceApi.sendNoDisturbingTextMessageToGroupWithGroupIdByAdmin(sendNoDisturbingMsgDTO);
        //标记下第一条消息已发送
        signForCompleteMqMsg.setSendSecondMsgFlag(Boolean.TRUE);
        redisTemplate.opsForValue().set(redisKey, JSON.toJSONString(signForCompleteMqMsg), MSG_READ_NOTIFY_PREFIX_OVER_SECONDS, TimeUnit.SECONDS);
    }

    @Override
    public void acceptSignForMsgDelaySecondCallback(String businessJSON, String msgId) {
        //发送12h的延时MQ -- 再次判断患者第一条签收提醒消息是否已读 -- 仍然未读则创建监管签收工单
        CheckPatientSignForMsgReadMqMsg checkPatientSignForMsgReadMqMsg = JSONObject.parseObject(businessJSON, CheckPatientSignForMsgReadMqMsg.class);
        checkPatientSignForMsgReadMqMsg.setMessageId(UUID.randomUUID().toString());
        //判断订单是否存在未取消的售后单
        if (postsaleRemoteService.checkOrderHasUnfinishedPostSale(checkPatientSignForMsgReadMqMsg.getOrderSn())) {
            log.info("invoke acceptSignForMsgDelaySecondCallback checkOrderHasUnfinishedPostSale true");
            return;
        }
        mqMessageHandler.sendSelfDefineDelayMsg(informPatientSignForTopic, createSignForEventDelayTag, checkPatientSignForMsgReadDelayTime, checkPatientSignForMsgReadMqMsg);
    }

    /**
     * 判断订单签收后发送的第一条提醒消息是否已读-- 否则推送监管工单
     *
     * @param checkPatientSignForMsgReadMqMsg
     */
    @Override
    public void createSignForEventDelayMsg(CheckPatientSignForMsgReadMqMsg checkPatientSignForMsgReadMqMsg) {
        if (Objects.isNull(checkPatientSignForMsgReadMqMsg) || StringUtils.isBlank(checkPatientSignForMsgReadMqMsg.getMsgId())) {
            return;
        }
        //判断消息是否已读
        CommonResponse<Boolean> checkMsgReadResponse = imServiceApi.checkMsgRead(Long.valueOf(checkPatientSignForMsgReadMqMsg.getMsgId()), checkPatientSignForMsgReadMqMsg.getUcPatientId(), UserTypeEnum.PATIENT.getValue());
        if (Boolean.TRUE.equals(checkMsgReadResponse.getData())) {
            return;
        }
        SignForAssistantCreateMqMsg signForAssistantCreateMqMsg = new SignForAssistantCreateMqMsg();
        signForAssistantCreateMqMsg.setUcDoctorId(checkPatientSignForMsgReadMqMsg.getUcDoctorId());
        signForAssistantCreateMqMsg.setUcPatientId(checkPatientSignForMsgReadMqMsg.getUcPatientId());
        signForAssistantCreateMqMsg.setOrderSn(checkPatientSignForMsgReadMqMsg.getOrderSn());
        signForAssistantCreateMqMsg.setSerialNumberList(checkPatientSignForMsgReadMqMsg.getSerialNumberList());
        signForAssistantCreateMqMsg.setSignForDate(checkPatientSignForMsgReadMqMsg.getSignForDate());
        //推送健管签收工单创建事件
        mqMessageHandler.sendMsg(workOrderEventTopic, signForAssistantCreateEventTag, signForAssistantCreateMqMsg);
    }

    private void checkAndDealRetrySendMq(String lockKey, MedicationPlanMqMsg medicationPlanMqMsg) {
        if (Boolean.TRUE.equals(redisTemplate.hasKey(lockKey))) {
            Long dealingRecomId = (Long) redisTemplate.opsForValue().get(lockKey);
            if (Objects.equals(dealingRecomId, medicationPlanMqMsg.getRecomId())) {
                log.info("id为：{}的处方已生成用药计划，不再重试处理", dealingRecomId);
                return;
            }
            if (Boolean.TRUE.equals(medicationPlanMqMsg.retryTimesAdd())) {
                mqMessageHandler.sendSelfDefineDelayMsg(generateMedicationPlanTopic, generateMedicationPlanDelayTag, generateMedicationPlanDelaySeconds, medicationPlanMqMsg);
                log.info("由于并发问题，id为：{}的处方未生成用药计划，重试处理，重试次数为：{}", dealingRecomId, medicationPlanMqMsg.getRetryTimes());
            } else {
                log.error("由于并发问题，id为：{}的处方未生成用药计划，重试处理，重试次数超过5次，需要人工排查处理", dealingRecomId);
            }
        }
    }

    private boolean checkIsDealMedicationPlan(Long recomId, Integer recomType) {
        LambdaQueryWrapper<PatientMedicationSchedule> wrapper = Wrappers.<PatientMedicationSchedule>lambdaQuery()
                .eq(PatientMedicationSchedule::getPrescriptionId, recomId)
                .eq(PatientMedicationSchedule::getPrescriptionType, recomType)
                .eq(PatientMedicationSchedule::getDeleteFlag, MedicationPlanConstant.NOT_DEL);
        return patientMedicationScheduleMapper.selectCount(wrapper) > 0;
    }

    /**
     * 处理随访计划
     *
     * @param schedule
     */
    private void dealFollowup(PatientMedicationSchedule schedule, String oldSerialNumber, Long oldMedicationScheduleId) {
        log.info("处理随访计划schedule:{} oldSerialNumber:{}", schedule, oldSerialNumber);
        MedicationPlanDealFollowupPlanDTO dto = new MedicationPlanDealFollowupPlanDTO();
        dto.setOldSerialNumber(oldSerialNumber);
        dto.setNewBeginTime(schedule.getBeginTime());
        dto.setNewMedicationCycle(schedule.getMedicationCycle());
        dto.setNewRecomType(schedule.getPrescriptionType());
        dto.setNewPrescriptionId(schedule.getPrescriptionId());
        dto.setNewPrescriptionType(bulidPrescriptionType(schedule.getPrescriptionType()));
        dto.setNewSerialNumber(schedule.getSerialNumber());
        dto.setNewMedicationScheduleId(schedule.getId());
        dto.setOldMedicationScheduleId(oldMedicationScheduleId);
        followupServiceApi.medicationPlanDealFollowup(dto);
    }

    private Integer bulidPrescriptionType(Integer prescriptionType) {
        if (Objects.equals(prescriptionType, MedicationPlanConstant.PRESCRIPTION_TYPE_WESTERN) || Objects.equals(prescriptionType, MedicationPlanConstant.PRESCRIPTION_TYPE_CHINESE)) {
            return PrescriptionConstant.PRES_ONLINE;
        } else if (Objects.equals(prescriptionType, MedicationPlanConstant.PRESCRIPTION_TYPE_OFF_LINE)) {
            return PrescriptionConstant.PRES_OFFLINE;
        }
        return -1;
    }

    /**
     * 构建线上处方用药计划实体类
     *
     * @param medicationRecom
     * @param medicationPlanMqMsg
     * @return
     */
    private PatientMedicationSchedule buildPatientMedicationScheduleByInlineRecom(MedicationRecom medicationRecom, MedicationPlanMqMsg medicationPlanMqMsg) {
        PatientMedicationSchedule entity = new PatientMedicationSchedule();
        entity.setPrescriptionId(medicationRecom.getId());
        entity.setSerialNumber(medicationRecom.getSerialNumber());
        entity.setPrescriptionType(medicationRecom.getRecomType());
        entity.setPatientId(medicationRecom.getPatientId());
        entity.setUcPatientId(medicationRecom.getUcPatientId());
        entity.setDoctorId(medicationRecom.getDoctorId());
        entity.setUcDoctorId(medicationRecom.getUcDoctorId());
        entity.setRecomCreatedAt(medicationRecom.getCreatedAt());
        entity.setBeginTime(medicationPlanMqMsg.getSignOrUploadDate());
        // 获取用药周期
        PresActivityInfoBO presInfo = drMedicationRecomService.getOnlinePresInfo(medicationRecom.getId());
        entity.setMedicationCycle(presInfo.getMedicationCycle());
        entity.setEndTime(DateUtil.addDays(entity.getBeginTime(), presInfo.getMedicationCycle()));
        setPlanEndTime(entity, presInfo, medicationRecom);
        return entity;
    }

    private static void setPlanEndTime(PatientMedicationSchedule entity, PresActivityInfoBO presInfo, MedicationRecom medicationRecom) {
        if (Objects.nonNull(medicationRecom) && Objects.nonNull(medicationRecom.getPlanEndDate())) {
            entity.setPlanEndDate(cn.hutool.core.date.DateUtil.date(medicationRecom.getPlanEndDate()));
            return;
        }
        if (presInfo.getMedicationCycle() > 7) {
            entity.setPlanEndDate(DateUtil.addDays(entity.getEndTime(), -3));
        } else {
            entity.setPlanEndDate(entity.getEndTime());
        }
    }

    /**
     * 根据医生和患者id获取有效未过期的用药计划
     *
     * @param doctorId
     * @param patientId
     * @return
     */
    private PatientMedicationSchedule getEffectiveAndNotExpiredPatientMedicationScheduleByDoctorIdAndPatientId(Long doctorId, Long patientId) {
        LambdaQueryWrapper<PatientMedicationSchedule> wrapper = Wrappers.<PatientMedicationSchedule>lambdaQuery()
                .eq(PatientMedicationSchedule::getDoctorId, doctorId)
                .eq(PatientMedicationSchedule::getPatientId, patientId)
                .eq(PatientMedicationSchedule::getEffectiveFlag, MedicationPlanConstant.EFFECTIVE)
                .eq(PatientMedicationSchedule::getExpiredFlag, MedicationPlanConstant.NOT_EXPIRED)
                .eq(PatientMedicationSchedule::getDeleteFlag, MedicationPlanConstant.NOT_DEL)
                .orderByDesc(PatientMedicationSchedule::getId);
        List<PatientMedicationSchedule> list = patientMedicationScheduleMapper.selectList(wrapper);
        if (CollUtil.isEmpty(list)) {
            return null;
        } else {
            if (list.size() > 1) {
                log.error("根据医生和患者id获取有效未过期的用药计划查询出多条数据，请及时处理：{}", list);
            }
            return list.get(0);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addOfflineCaseGenerateMedicationPlan(MedicationPlanMqMsg medicationPlanMqMsg) {
        // 查询线下处方
        DrMedicationRecomOffline recom = drMedicationRecomOfflineService.getOne(Wrappers.<DrMedicationRecomOffline>lambdaQuery().eq(DrMedicationRecomOffline::getId, medicationPlanMqMsg.getRecomId()));
        if (null == recom) {
            log.error("根据参数未查询到处方相关信息：{}", medicationPlanMqMsg);
            return;
        }
        // 查询上一次的用药计划，不为空走编辑逻辑
        PatientMedicationSchedule preSchedule = getPrePatientMedicationScheduleByOfflineCaseIdAndType(medicationPlanMqMsg.getRecomType(), medicationPlanMqMsg.getOfflineCaseId());
        if (preSchedule != null) {
            updateOfflineCaseGenerateMedicationPlan(medicationPlanMqMsg);
            return;
        }

        // 查询有效未过期的用药计划
        PatientMedicationSchedule goingSchedule = getEffectiveAndNotExpiredPatientMedicationScheduleByDoctorIdAndPatientId(recom.getDoctorId(), recom.getPatientId());

        PatientMedicationSchedule schedule = buildPatientMedicationScheduleByOfflineRecom(recom, medicationPlanMqMsg);
        // 没有有效未过期的数据则直接插入有效未过期记录
        if (null == goingSchedule) {
            buildStatusAndInsertMedicationPlan(schedule, MedicationPlanConstant.EFFECTIVE, MedicationPlanConstant.NOT_EXPIRED);
            dealFollowup(schedule, null, null);
            return;
        }

        // 原用药计划结束时间晚于新用药计划则插入无效已过期记录
        if (goingSchedule.getEndTime().getTime() > schedule.getEndTime().getTime()) {
            buildStatusAndInsertMedicationPlan(schedule, MedicationPlanConstant.INVALID, MedicationPlanConstant.EXPIRED);
            sendSignForInvalidEventMqMsg(schedule);
            return;
        }

        // 新用药计划结束时间晚于原用药计划则插入无效已过期记录
        LambdaUpdateWrapper<PatientMedicationSchedule> updateWrapper = Wrappers.<PatientMedicationSchedule>lambdaUpdate()
                .eq(PatientMedicationSchedule::getId, goingSchedule.getId())
                .set(PatientMedicationSchedule::getExpiredFlag, MedicationPlanConstant.EXPIRED);
        patientMedicationScheduleMapper.update(null, updateWrapper);
        sendSignForInvalidEventMqMsg(goingSchedule);

        buildStatusAndInsertMedicationPlan(schedule, MedicationPlanConstant.EFFECTIVE, MedicationPlanConstant.NOT_EXPIRED);
        dealFollowup(schedule, goingSchedule.getSerialNumber(), goingSchedule.getId());
    }

    /**
     * 构建线下处方用药计划实体类
     *
     * @param recom
     * @param medicationPlanMqMsg
     * @return
     */
    private PatientMedicationSchedule buildPatientMedicationScheduleByOfflineRecom(DrMedicationRecomOffline recom, MedicationPlanMqMsg medicationPlanMqMsg) {
        PatientMedicationSchedule entity = new PatientMedicationSchedule();
        entity.setPrescriptionId(recom.getId());
        entity.setSerialNumber(recom.getSerialNumber());
        entity.setPrescriptionType(medicationPlanMqMsg.getRecomType());
        entity.setBusinessId(medicationPlanMqMsg.getOfflineCaseId());
        entity.setPatientId(recom.getPatientId());
        entity.setUcPatientId(recom.getUcPatientId());
        entity.setDoctorId(recom.getDoctorId());
        entity.setUcDoctorId(recom.getUcDoctorId());
        entity.setRecomCreatedAt(recom.getCreatedAt());
        entity.setBeginTime(medicationPlanMqMsg.getSignOrUploadDate());
        entity.setMedicationCycle(recom.getMedicineCycle());
        entity.setEndTime(DateUtil.addDays(entity.getBeginTime(), recom.getMedicineCycle()));
        if (recom.getMedicineCycle() > 7) {
            entity.setPlanEndDate(DateUtil.addDays(entity.getEndTime(), -3));
        } else {
            entity.setPlanEndDate(entity.getEndTime());
        }
        return entity;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOfflineCaseGenerateMedicationPlan(MedicationPlanMqMsg medicationPlanMqMsg) {
        // 查询上一次的用药计划
        PatientMedicationSchedule goingSchedule = getPrePatientMedicationScheduleByOfflineCaseIdAndType(medicationPlanMqMsg.getRecomType(), medicationPlanMqMsg.getOfflineCaseId());
        DrMedicationRecomOffline recom = drMedicationRecomOfflineService.getOne(Wrappers.<DrMedicationRecomOffline>lambdaQuery().eq(DrMedicationRecomOffline::getId, medicationPlanMqMsg.getRecomId()));
        PatientMedicationSchedule schedule = buildPatientMedicationScheduleByOfflineRecom(recom, medicationPlanMqMsg);
        // 如果为空则走新增线下病历的逻辑
        if (null == goingSchedule) {
            buildStatusAndInsertMedicationPlan(schedule, MedicationPlanConstant.EFFECTIVE, MedicationPlanConstant.NOT_EXPIRED);
            dealFollowup(schedule, null, null);
            return;
        }

        // 原用药计划无效则插入无效已过期记录
        if (Objects.equals(MedicationPlanConstant.INVALID, goingSchedule.getEffectiveFlag())) {
            buildStatusAndInsertMedicationPlan(schedule, MedicationPlanConstant.INVALID, goingSchedule.getExpiredFlag());
            sendSignForInvalidEventMqMsg(schedule);
            return;
        }

        // 原用药计划改为无效
        LambdaUpdateWrapper<PatientMedicationSchedule> updateWrapper = Wrappers.<PatientMedicationSchedule>lambdaUpdate()
                .eq(PatientMedicationSchedule::getId, goingSchedule.getId())
                .set(PatientMedicationSchedule::getEffectiveFlag, MedicationPlanConstant.INVALID);
        patientMedicationScheduleMapper.update(null, updateWrapper);
        sendSignForInvalidEventMqMsg(goingSchedule);
        loseEfficacySchedule(goingSchedule);

        // 原用药计划未过期则插入有效未过期记录
        if (Objects.equals(MedicationPlanConstant.NOT_EXPIRED, goingSchedule.getExpiredFlag())) {
            buildStatusAndInsertMedicationPlan(schedule, MedicationPlanConstant.EFFECTIVE, MedicationPlanConstant.NOT_EXPIRED);
            dealFollowup(schedule, goingSchedule.getSerialNumber(), goingSchedule.getId());
            return;
        }

        // 原用药计划已过期则插入有效已过期记录
        buildStatusAndInsertMedicationPlan(schedule, MedicationPlanConstant.EFFECTIVE, MedicationPlanConstant.EXPIRED);
        sendSignForInvalidEventMqMsg(schedule);
    }

    private void buildStatusAndInsertMedicationPlan(PatientMedicationSchedule schedule, int effective, int notExpired) {
        schedule.setEffectiveFlag(effective);
        schedule.setExpiredFlag(notExpired);
        patientMedicationScheduleService.save(schedule);
        if (effective == MedicationPlanConstant.EFFECTIVE) {
            this.addReminderScheduleTheme(schedule);
        }
    }

    /**
     * 查询上一次的用药计划
     *
     * @param recomType
     * @param offlineCaseId
     * @return
     */
    private PatientMedicationSchedule getPrePatientMedicationScheduleByOfflineCaseIdAndType(Integer recomType, String offlineCaseId) {
        LambdaQueryWrapper<PatientMedicationSchedule> wrapper = Wrappers.<PatientMedicationSchedule>lambdaQuery()
                .eq(PatientMedicationSchedule::getPrescriptionType, recomType)
                .eq(PatientMedicationSchedule::getBusinessId, offlineCaseId)
                .eq(PatientMedicationSchedule::getDeleteFlag, MedicationPlanConstant.NOT_DEL)
                .orderByDesc(PatientMedicationSchedule::getChangedAt)
                .orderByDesc(PatientMedicationSchedule::getId);
        List<PatientMedicationSchedule> list = patientMedicationScheduleMapper.selectList(wrapper);
        if (CollUtil.isEmpty(list)) {
            return null;
        }
        return list.get(0);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOfflineCaseInvalidMedicationPlan(MedicationPlanMqMsg medicationPlanMqMsg) {
        // 查询上一次的用药计划
        PatientMedicationSchedule schedule = getPrePatientMedicationScheduleByOfflineCaseIdAndType(medicationPlanMqMsg.getRecomType(), medicationPlanMqMsg.getOfflineCaseId());
        if (schedule == null) {
            return;
        }
        // 原用药计划改为无效
        LambdaUpdateWrapper<PatientMedicationSchedule> updateWrapper = Wrappers.<PatientMedicationSchedule>lambdaUpdate()
                .eq(PatientMedicationSchedule::getId, schedule.getId())
                .set(PatientMedicationSchedule::getEffectiveFlag, MedicationPlanConstant.INVALID);
        patientMedicationScheduleMapper.update(null, updateWrapper);
        sendSignForInvalidEventMqMsg(schedule);
        loseEfficacySchedule(schedule);
        // 随访计划改为取消
        followupServiceApi.invalidPlatformFollowupBySerialNumber(schedule.getSerialNumber());
    }

    @Override
    public void postSaleInvalidMedicationPlan(PostSaleFinishInvalidMedicationMqMsg postSaleFinishInvalidMedicationMqMsg) {
        LambdaQueryWrapper<PatientMedicationSchedule> wrapper = Wrappers.<PatientMedicationSchedule>lambdaQuery()
                .eq(PatientMedicationSchedule::getPrescriptionId, postSaleFinishInvalidMedicationMqMsg.getRecomId())
                .eq(PatientMedicationSchedule::getPrescriptionType, postSaleFinishInvalidMedicationMqMsg.getRecomType())
                .eq(PatientMedicationSchedule::getEffectiveFlag, MedicationPlanConstant.EFFECTIVE)
                .eq(PatientMedicationSchedule::getExpiredFlag, MedicationPlanConstant.NOT_EXPIRED)
                .eq(PatientMedicationSchedule::getDeleteFlag, MedicationPlanConstant.NOT_DEL)
                .orderByDesc(PatientMedicationSchedule::getId);
        List<PatientMedicationSchedule> list = patientMedicationScheduleMapper.selectList(wrapper);
        if (CollUtil.isEmpty(list)) {
            return;
        }
        if (list.size() > 1) {
            log.error("根据医生和患者id获取有效未过期的用药计划查询出多条数据，请及时处理：{}", list);
        }
        PatientMedicationSchedule schedule = list.get(0);
        LambdaUpdateWrapper<PatientMedicationSchedule> updateWrapper = Wrappers.<PatientMedicationSchedule>lambdaUpdate()
                .eq(PatientMedicationSchedule::getId, schedule.getId())
                .set(PatientMedicationSchedule::getEffectiveFlag, MedicationPlanConstant.INVALID);
        patientMedicationScheduleMapper.update(null, updateWrapper);
        sendSignForInvalidEventMqMsg(schedule);
        loseEfficacySchedule(schedule);
        // 售后退款成功  1、将已判定的处方删除  2、失效BD工单
        prescriptionEffectivenessService.removePrescriptionEffectiveness(schedule.getSerialNumber());
        // 将已判定的扩展信息删除
        prescriptionEffectivenessExtraService.removePrescriptionEffectivenessExtra(schedule.getSerialNumber());
        recomUtil.sendEffectivenessInvalidMqMsg(Collections.singletonList(schedule));

        followupServiceApi.invalidPlatformFollowupBySerialNumber(schedule.getSerialNumber());

        //售后取消疗效跟踪卡片发放
        followupServiceApi.invalidPlatformFollowupCardByMedicationScheduleId(schedule.getId());
    }

    @Override
    public void recom23hNoBuyNotice(ConsultMqMsg consultMqMsg) {
        log.info("topic:prescription-23h-no-buy-delay-msg,consultMqMsg:{}", consultMqMsg);
        //未购买推送公众号消息提醒
        if (checkPrescriptionStatus(consultMqMsg.getRecomSerialNumber(), consultMqMsg.getRecomId())) {
            MedicationRecom medicationRecom = medicationRecomDao.getMedicationRecomById(consultMqMsg.getRecomId());
            PrescriptionInstanceRelation instanceRelation = instanceRelationService.queryByInstanceSn(medicationRecom.getSerialNumber());
            String parentSn = instanceRelation.getParentSn();
            Map<String, Object> paramMap = new HashMap<String, Object>() {
                {
                    put("patientId", instanceRelation.getPatientId());
                    put("doctorId", instanceRelation.getDoctorId());
                    put("recommendId", instanceRelation.getInstanceId());
                    if (StrUtil.isNotEmpty(parentSn) && parentSn.startsWith(PropertyValueConstants.UNITE_PRESCRIPTION_SN_PRE)) {
                        put("parentInstanceSn", instanceRelation.getParentSn());
                    }
                }
            };
            try {
                log.info("推送消息的内容为：{}", JSONUtil.toJsonStr(paramMap));
                patientFeignClient.patientPush(IPatientFeignClient.PATIENT_PUSH_PLATFORMID, IPatientFeignClient.PATIENT_PUSH_TEMPLATED_RCOM_NO_BUY_REMIND, JSON.toJSONString(paramMap));
            } catch (BusinessException e) {
                log.error("处方23小时未购提醒推送异常,e:{}", e.getMessage(), e);
            }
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

    public DoctorVO getDoctorInfoByUcId(Long ucDoctorId) {
        Result<DoctorVO> result = doctorFacade.selectByUcUserId(ucDoctorId);
        if (result.isSuccess() && result.getData() != null) {
            return result.getData();
        } else {
            return new DoctorVO();
        }
    }

    @Override
    public void addSignScheduleTheme(PatientMedicationSchedule schedule) {
        if (Boolean.FALSE.equals(checkSignForSwitch(oldSignForOrderSwitch))) {
            log.info("生成旧签收日程：旧签收日程开关关闭，流程结束");
        }
        log.info("addSignScheduleTheme receive PatientMedicationSchedule={}", schedule);
        //随访计划Id
        FollowUpPlanVO followUpPlanVO = null;
        try {
            CommonResponse<FollowUpPlanVO> commonResponse = followupServiceApi.getDaPlanId(schedule.getSerialNumber());
            followUpPlanVO = commonResponse.isSuccess() ? commonResponse.getData() : null;
        } catch (Exception e) {
            e.printStackTrace();
            log.error("获取随访计划失败");
            return;
        }
        if (followUpPlanVO == null) {
            log.info("未查询到随访计划 SerialNumber:{}", schedule.getSerialNumber());
        }
        log.info("addReminderScheduleTheme followUpPlanVO:{}", followUpPlanVO);
        //发送消息添加日程
        addSignScheduleThemeDetail(followUpPlanVO, schedule);
    }

    /**
     * 添加签收日程
     *
     * @param followUpPlan
     */
    private void addSignScheduleThemeDetail(FollowUpPlanVO followUpPlan, PatientMedicationSchedule schedule) {
        try {
            Result<BsUserInfoVO> result = ucUserFacade.selectBDByOldDoctorId(schedule.getDoctorId());
            if (result == null || result.getData() == null) {
                log.error("获取绑定BD失败 schedule:{}", schedule);
                return;
            }
            ScheduleAddDTO scheduleAddDTO = new ScheduleAddDTO();
            scheduleAddDTO.setScheduleType(3);
            scheduleAddDTO.setBdUcId(result.getData().getUcUserId());
            scheduleAddDTO.setFollowUpPlanId(followUpPlan != null ? followUpPlan.getId() : null);
            scheduleAddDTO.setScheduleThemeName("药品签收提醒");
            scheduleAddDTO.setPrescriptionType(schedule.getPrescriptionType());
            scheduleAddDTO.setPrescriptionId(schedule.getPrescriptionId());
            scheduleAddDTO.setUcDoctorId(schedule.getUcDoctorId());
            scheduleAddDTO.setUcPatientId(schedule.getUcPatientId());
            scheduleAddDTO.setDoctorId(schedule.getDoctorId());
            scheduleAddDTO.setPatientId(schedule.getPatientId());
            scheduleAddDTO.setDoctorName(getDoctorInfoByUcId(schedule.getUcDoctorId()).getName());
            PatientVO patientVO = getPatientInfo(schedule.getUcPatientId());
            String patientName = StringUtils.isNotBlank(patientVO.getName()) ? patientVO.getName() : patientVO.getNickName();
            scheduleAddDTO.setPatientName(patientName);
            scheduleAddDTO.setScheduleTime(schedule.getBeginTime());
            scheduleAddDTO.setMedicationEndTime(schedule.getEndTime());
            scheduleAddDTO.setFollowUpPlanId(followUpPlan != null ? followUpPlan.getId() : null);
            log.info("addSignScheduleTheme invoke addScheduleTheme:{}", JSONObject.toJSONString(scheduleAddDTO));
            scheduleServiceApi.addScheduleTheme(scheduleAddDTO);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("addSignScheduleTheme error : {}", e.getMessage());
        }
    }

    @Override
    public void addReminderScheduleTheme(PatientMedicationSchedule schedule) {
        log.info("addReminderScheduleTheme receive PatientMedicationSchedule={}", schedule);
        //随访计划Id
        FollowUpPlanVO followUpPlanVO = null;
        try {
            CommonResponse<FollowUpPlanVO> commonResponse = followupServiceApi.getDaPlanId(schedule.getSerialNumber());
            followUpPlanVO = commonResponse.isSuccess() ? commonResponse.getData() : null;
        } catch (Exception e) {
            e.printStackTrace();
            log.error("获取随访计划失败");
            return;
        }
        if (followUpPlanVO == null) {
            log.info("未查询到随访计划 SerialNumber:{}", schedule.getSerialNumber());
        }
        //发送消息添加日程
        addReminderScheduleDetail(followUpPlanVO, schedule);
    }

    @Override
    public void validateAndSendSuggestJoinGroupMsg(SuggestJoinGroupMqMsg suggestJoinGroupMqMsg) {
        Long recomId = suggestJoinGroupMqMsg.getRecomId();
        RecomAndActivityDTO vo = activityService.getActivityRecordByRecomId(recomId);
        if (null != vo) {
            //判断推荐处方是否使用/套餐是否下架
            if (vo.getRelationType() == 0) {
                PrescriptionRecom prescriptionRecom = prescriptionRecommendMapper.getPresRecomInfoById(vo.getRelationId());
                if (prescriptionRecom.getInvalid() == 1 || prescriptionRecom.getEffective() == 0) {
                    log.warn("推荐处方已作废或已失效,推荐处方ID:{}", vo.getRelationId());
                    return;
                }
            } else if (vo.getRelationType() == 1) {
                ActivityPackageListReq req = new ActivityPackageListReq();
                req.setPackageIds(Lists.newArrayList(vo.getRelationId()));
                List<RecommendedPackageVO> recommendedPackageVOList = productBussinessRemoteApi.getActivityPackageList(req).getData();
                if (CollectionUtil.isEmpty(recommendedPackageVOList) || !recommendedPackageVOList.iterator().next().getActivityStatus().equals(ActivityStatusEnum.UNDER_WAY.getCode())) {
                    log.warn("活动套餐已下架或已结束,活动套餐ID:{}", vo.getRelationId());
                    return;
                }
            }
            Integer groupingMode = vo.getGroupingMode();
            if (groupingMode == 1) {
                MedicationRecom recom = medicationRecomDao.get(recomId);
                //自动入组
                PatientAutoEnterGroupReq patientAutoEnterGroupReq = new PatientAutoEnterGroupReq();
                patientAutoEnterGroupReq.setActivityTemplateId(vo.getActivityTemplateId());
                patientAutoEnterGroupReq.setUcPatientId(suggestJoinGroupMqMsg.getUcPatientId());
                patientAutoEnterGroupReq.setUcDoctorId(suggestJoinGroupMqMsg.getUcDoctorId());
                patientAutoEnterGroupReq.setSerialNumber(recom.getSerialNumber());
                patientAutoEnterGroupReq.setUserId(suggestJoinGroupMqMsg.getUcDoctorId());
                doctorFeignClient.patientAutoEnterGroup(patientAutoEnterGroupReq);
                log.info("invoke doctorFeignClient.patientAutoEnterGroup patientAutoEnterGroupReq:{}", JSON.toJSONString(patientAutoEnterGroupReq));
            } else {
                //手动入组
                CommonResponse<PatientGroupChatIdDTO> groupResponse = imServiceApi.getPatientGroupChatIdByGroupType(suggestJoinGroupMqMsg.getUcPatientId(), suggestJoinGroupMqMsg.getUcDoctorId(), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
                String groupId = groupResponse.getData().getGroupId();
                Map<String, Object> map = new HashMap<>();
                SystemSuggestJoinGroupMsg systemSuggestJoinGroupMsg = new SystemSuggestJoinGroupMsg();
                String msg = String.format(systemSuggestJoinGroupMsg.getContent(), vo.getActivityGroupName());
                map.put("toPatient", "");
                map.put("toDoctor", msg);
                map.put("toBd", msg);
                map.put("toDa", msg);
                map.put("activityTemplateId", vo.getActivityId());
                map.put("operateFlag", systemSuggestJoinGroupMsg.getOperateFlag());
                //发送系统消息
                imServiceApi.sendCustomMessageToGroupByAdmin(groupId, String.valueOf(String.valueOf(MsgTypeEnum.SUGGEST_PATIENT_JOIN_GROUP.getBusinessType())), map);
            }
        } else {
            log.info("根据处方id未获取到对应的临观组信息");
        }
    }

    /**
     * 判读处方是否作废/是否有效/是否购买
     * 后期都以联合处方为维度判断，但此时还需兼容部分中西药子处方实例
     *
     * @param recomSerialNumber
     * @param recomId
     * @return
     */
    private Boolean checkPrescriptionStatus(String recomSerialNumber, Long recomId) {
        Boolean flag = Boolean.FALSE;
        if (StrUtil.isEmpty(recomSerialNumber) && Objects.isNull(recomId)) {
            return Boolean.FALSE;
        }
        if (StrUtil.isNotBlank(recomSerialNumber) && recomSerialNumber.startsWith(PrescriptionInstanceRelation.UNITE_PRESCRIPTION_SERIAL_NUMBER)) {
            //以联合处方为维度发送待购工单
            PrescriptionInstanceRelation prescriptionInstanceRelation = prescriptionInstanceRelationService.queryByInstanceSn(recomSerialNumber);
            if (Objects.isNull(prescriptionInstanceRelation)) {
                return Boolean.FALSE;
            }
            List<PrescriptionInstanceRelation> prescriptionInstanceRelations = prescriptionInstanceRelationService.queryByParentInstanceSn(prescriptionInstanceRelation.getInstanceSn());
            if (CollectionUtil.isEmpty(prescriptionInstanceRelations)) {
                return Boolean.FALSE;
            }
            PrescriptionInstanceRelation instanceRelation = prescriptionInstanceRelations.stream().filter(s -> !PrescriptionTypeEnum.HEALTH_TYPE.getCode().equals(s.getInstanceType())).findFirst().orElse(null);
            if (Objects.isNull(instanceRelation)) {
                return Boolean.FALSE;
            }
            MedicationRecom medicationRecom = medicationRecomDao.getMedicationRecomById(instanceRelation.getInstanceId());
            if (Objects.isNull(medicationRecom)) {
                return Boolean.FALSE;
            }
            flag = Objects.equals(PrescriptionConstant.NOT_BUY, prescriptionInstanceRelation.getBuyState()) &&
                    Objects.equals(MedicationRecom.INVALID_DEFAULT, medicationRecom.getInvalid()) &&
                    medicationRecom.getExpireAt().after(new Date());
        } else {
            //兼容部分历史数据
            MedicationRecom medicationRecom = medicationRecomDao.getMedicationRecomById(recomId);
            if (Objects.isNull(medicationRecom)) {
                return Boolean.FALSE;
            }
            flag = Objects.equals(MedicationRecom.INVALID_DEFAULT, medicationRecom.getInvalid())
                    && (Objects.equals(PrescriptionConstant.NOT_BUY, medicationRecom.getStatus())
                    || Objects.equals(PrescriptionConstant.ORDER, medicationRecom.getStatus()))
                    && medicationRecom.getExpireAt().after(new Date());
        }
        return flag;
    }

    /**
     * 【15m延迟消息】判断处方状态,是否发送生成销售待购工单事件
     *
     * @param recomStatusJudgeMqMsg
     */
    @Override
    public void recom1hStatusJudge(RecomStatusJudgeMqMsg recomStatusJudgeMqMsg) {
        if (checkPrescriptionStatus(recomStatusJudgeMqMsg.getRecomSerialNumber(), recomStatusJudgeMqMsg.getRecomId())) {
            RecomStatusJudgeMqMsg mqMsg = RecomStatusJudgeMqMsg.builder()
                    .recomId(recomStatusJudgeMqMsg.getRecomId())
                    .recomSerialNumber(recomStatusJudgeMqMsg.getRecomSerialNumber())
                    .doctorId(recomStatusJudgeMqMsg.getDoctorId())
                    .patientId(recomStatusJudgeMqMsg.getPatientId())
                    .build();
            mqMessageHandler.sendMsg(workOrderEventTopic, genNotPayWorkOrderTag, mqMsg);
        }
    }

    @Override
    public boolean handleRecommendTrace(RecommendTraceMqMsg recommendTraceMqMsg) {
        // redis锁 幂等性校验  使用 MD5 加密 recommendTraceMqMsg 作为key  redis版本较低，无法一次性设置过期时间 暂时问题不大
        String lockKey = RedisKeyGenerator.genTraceRepeat(DigestUtil.md5Hex(JSON.toJSONString(recommendTraceMqMsg)));
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(lockKey, "DEALING");
        try {
            if (absent == null || !absent) {
                log.error("已处理该请求 不需要重复处理 recommendTraceMqMsg={}", recommendTraceMqMsg);
                return true;
            }
            redisTemplate.expire(lockKey, 30, TimeUnit.SECONDS);

            // 当前只处理医生开具处方业务 其他创建订单事件,购买事件, 售后退款等事件 已有其他单独处理入口
            // 全病程1.8埋点里复用该方法，增加查询处方作废事件
            if (!(EventTraceConstant.RECOMMEND_TRACE_TYPE_NEW.equals(recommendTraceMqMsg.getRecommendEventType())
                    || EventTraceConstant.RECOMMEND_TRACE_TYPE_INVALID.equals(recommendTraceMqMsg.getRecommendEventType()))) {
                log.info("该业务埋点已有其他入口单独处理，此处不处理");
                return true;
            }

            // 处理处方埋点
            return eventTraceSDK.preSaveBusinessEventRecord(new RecommendDoctorNewEvent(), new RecommendDoctorNewEventRecordFactory(recommendTraceMqMsg,
                    adAssistantFeignClient, medicationRecomDao, recomAuditLogDao, healthPrescriptionDao, instanceRelationService,
                    drHealthPrescriptionDetailDao, prescriptionInstanceMedicationPolicyService,
                    medicationRecomDetailDao, medicationRecomDiagnosisDao));
        } finally {
            if (Boolean.TRUE.equals(redisTemplate.hasKey(lockKey))) {
                redisTemplate.delete(lockKey);
            }
        }
    }

    /**
     * 添加复诊提醒日程
     *
     * @param followUpPlan
     */
    private void addReminderScheduleDetail(FollowUpPlanVO followUpPlan, PatientMedicationSchedule schedule) {
        try {
            ScheduleAddDTO scheduleAddDTO = new ScheduleAddDTO();
            scheduleAddDTO.setScheduleType(1);
            scheduleAddDTO.setPrescriptionType(schedule.getPrescriptionType());
            scheduleAddDTO.setPrescriptionId(schedule.getPrescriptionId());
            scheduleAddDTO.setUcDoctorId(schedule.getUcDoctorId());
            scheduleAddDTO.setUcPatientId(schedule.getUcPatientId());
            scheduleAddDTO.setDoctorId(schedule.getDoctorId());
            scheduleAddDTO.setPatientId(schedule.getPatientId());
            scheduleAddDTO.setDoctorName(getDoctorInfoByUcId(schedule.getUcDoctorId()).getName());
            PatientVO patientVO = getPatientInfo(schedule.getUcPatientId());
            String patientName = StringUtils.isNotBlank(patientVO.getName()) ? patientVO.getName() : patientVO.getNickName();
            scheduleAddDTO.setPatientName(patientName);
            if (schedule.getPlanEndDate() != null) {
                Calendar calendar = Calendar.getInstance();
                calendar.setTime(schedule.getPlanEndDate());
                // 复诊预约优化迭代 2023-08-22 by liping 由10点生成日程改为8点
                // 计算10点
                calendar.set(Calendar.HOUR_OF_DAY, 8);
                calendar.set(Calendar.MINUTE, 0);
                calendar.set(Calendar.SECOND, 0);
                Date tClock = calendar.getTime();
                scheduleAddDTO.setScheduleTime(tClock);
            } else {
                log.error("用药计划 结束时间为空 schedule:{}", schedule);
                return;
            }
            scheduleAddDTO.setMedicationEndTime(schedule.getEndTime());
            scheduleAddDTO.setFollowUpPlanId(followUpPlan != null ? followUpPlan.getId() : null);
            log.info("addReminderScheduleTheme invoke addScheduleTheme:{}", JSONObject.toJSONString(scheduleAddDTO));
            scheduleServiceApi.addScheduleTheme(scheduleAddDTO);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("addReminderScheduleTheme error : {}", e.getMessage());
        }
    }

    private void loseEfficacySchedule(PatientMedicationSchedule schedule) {
        log.info("失效日程 PatientMedicationSchedule:{}", schedule);
        //失效日程
        try {
            scheduleServiceApi.loseEfficacySchedule(schedule.getPrescriptionType(), schedule.getPrescriptionId());
        } catch (Exception e) {
            e.printStackTrace();
            log.error("失效日程异常 id：{}", schedule.getPrescriptionId(), e);
        }
    }

    @Override
    @Deprecated
    public void sendSignForInvalidEventMqMsg(PatientMedicationSchedule schedule) {
        log.info("发送签收工单失效MQ schedule:{}", schedule);
    }

    @Override
    @Deprecated
    public void sendSignForInvalidEventMqMsg(String serialNumber, Long ucDoctorId, Long ucPatient) {
        SignForInvalidEventMqMsg message = new SignForInvalidEventMqMsg();
        message.setSerialNumber(serialNumber);
        message.setUcDoctorId(ucDoctorId);
        message.setUcPatientId(ucPatient);
        mqMessageHandler.sendMsg(workOrderEventTopic, signInvalidTag, message);
    }

    @Override
    public void handlePrescriptionActionEventTrace(PrescriptionActionEventTraceMqMsg actionEventTraceMqMsg) {
        try {
            PrescriptionActionEventContent prescriptionActionEventContent = BeanUtil.copyProperties(actionEventTraceMqMsg, PrescriptionActionEventContent.class);
            eventTraceService.prescriptionActionRecord(prescriptionActionEventContent);
        } catch (Exception e) {
            log.error("医生开方埋点异常,param:{}", JSONUtil.toJsonStr(actionEventTraceMqMsg), e);
            prescriptionEventRecordAlarm(actionEventTraceMqMsg);
        }
    }

    @Override
    public void handleCalculationTreatmentPlanPrice(CalculatePrePriceMsg calculatePrePriceMsg) {
        instanceServicePolicyService.calculationTreatmentPlanPrice(calculatePrePriceMsg.getParentInstanceSn(), Boolean.FALSE);
    }

    @Override
    public void closeFollowup(List<PrescriptionInstanceRelation> relationList) {
        if (CollUtil.isEmpty(relationList)) {
            return;
        }
        // 一个售后订单只会有一个处方实例关系
        PrescriptionInstanceRelation relation = relationList.stream().filter(i -> StringUtils.isNotBlank(i.getParentSn())).findFirst().orElse(null);
        if (relation == null) {
            log.info("终止随访计划 处方实例关系未找到,不推送");
            return;
        }
        DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(relation.getUcDoctorId());
        HospitalVO hospitalVO = cmsFeignClient.queryById(Long.valueOf(doctorVO.getHospitalId()));
        if (Objects.isNull(hospitalVO) || YesNoEnum.NO.getValue().equals(hospitalVO.getPushFollowup())) {
            return;
        }
        Long orgId = getOrgId(doctorVO.getHospitalId());
        if (Objects.isNull(orgId)) {
            log.info("终止随访计划 医院配置未找到,不推送, hospitalId:{}", doctorVO.getHospitalId());
            return;
        }

        PatientRefundCancelFollowupMqMsg mqMsg = new PatientRefundCancelFollowupMqMsg();
        mqMsg.setDoctorId(relation.getUcDoctorId());
        mqMsg.setOrgPatientId(String.valueOf(relation.getUcPatientId()));
        mqMsg.setBusinessId(relation.getParentSn());
        mqMsg.setBusinessType(HospitalFollowupConstant.FOLLOWUP_PATIENT_TYPE_PRESCRIPTION);
        mqMsg.setOrgId(orgId);
        mqMessageHandler.sendMsg(followupClosePlanTopic, null, mqMsg);
    }

    private Boolean checkSignForSwitch(Integer signForOrderSwitch) {
        return YesNoEnum.isYes(signForOrderSwitch);
    }

    private void prescriptionEventRecordAlarm(PrescriptionActionEventTraceMqMsg actionEventTraceMqMsg) {
        String warnContent = Arrays.toString(environment.getActiveProfiles()) + String.format("医生开方埋点异常！联合处方编号为：【%s】，埋点参数为：【%s】", actionEventTraceMqMsg.getUserActionBusinessCode(), JSONUtil.toJsonStr(actionEventTraceMqMsg));
        QiWeiMessageUtil.sendWithUrl(Collections.emptyList(), warnContent, prescriptionEventRecordRobotUrl);
    }

    @Override
    public void dealRecomRelation(DealRecomRelationMqMsg dealRecomRelationMqMsg) {
        log.info("dealRecomRelation receive DealRecomRelationMqMsg={}", JSONObject.toJSONString(dealRecomRelationMqMsg));
        prescriptionRecommendationRelationService.dealRecomRelation(dealRecomRelationMqMsg);
    }

    @Override
    public void sendSms(String phone, Long ucDoctorId, String prescriptionSn) {
        log.info("BD端短信支付链接发送短信入参, phone:{}, ucDoctorId:{}, prescriptionSn:{}", phone, ucDoctorId, prescriptionSn);
        if (ObjectUtil.isNull(ucDoctorId) || StrUtil.isEmpty(prescriptionSn)) {
            log.error("BD端短信支付链接发送短信入参未空, ucDoctorId:{}, prescriptionSn:{}", ucDoctorId, prescriptionSn);
        }
        // 构建幂等键（完全独立于锁键）
        String idempotentKey = RedisKeyGenerator.getAdvanceMedicalRecordSmsPaymentLink(phone, prescriptionSn);
        // 快速幂等检查（检查业务状态）
        if (Boolean.TRUE.equals(redisTemplate.hasKey(idempotentKey))) {
            log.info("【快速拦截】短信已发送，跳过重复请求。手机号:{} 处方号:{}", phone, prescriptionSn);
            return;
        }
        // 构建锁键（使用独立前缀，使用UUID确保全局唯一）
        String lockKey = "LOCK:SMS:" + IdWorker.get32UUID();
        // 尝试获取分布式锁
        Boolean lockAcquired = redisTemplate.opsForValue().setIfAbsent(lockKey, "LOCKED");
        if (lockAcquired != null && lockAcquired) {
            try {
                // 设置锁过期时间（关键：必须设置）
                redisTemplate.expire(lockKey, 10, TimeUnit.SECONDS);
                // 锁内幂等检查（双重校验）
                if (Boolean.TRUE.equals(redisTemplate.hasKey(idempotentKey))) {
                    log.info("【锁内拦截】短信已发送，跳过重复请求。手机号:{} 处方号:{}", phone, prescriptionSn);
                    return;
                }
                DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(ucDoctorId);
                if (Objects.nonNull(doctorVO)) {
                    // 手机号:模板ID:参数1医生姓名:参数2文本:参数3跳转链接:参数4有效时间:参数5操作指引
                    String smsLink = String.format(patientMedicationAdviceLink, phone, SmsConstant.PATIENT_TREATMENT_MEDICATION_SMS, doctorVO.getName(), "治疗方案", prescriptionSn, UcUserSourceEnum.BD_PAYMENT_LINK.getValue(), doctorVO.getUcUserId(), paymentPrescriptionSmsExpireDay, operationGuideContent);
                    BaseMessage baseMessage = new BaseMessage();
                    baseMessage.setContent(smsLink);
                    baseMessage.setMessageId(IdWorker.get32UUID());
                    mqMessageHandler.sendMsg(mqTopicConfig.getSmsSendTopic(), mqTopicConfig.getSmsSendTag(), baseMessage);
                }
                // 设置幂等键（业务状态）
                int expireDays = paymentPrescriptionSmsExpireDay + 1;
                redisTemplate.opsForValue().set(idempotentKey, "SENT");
                redisTemplate.expire(idempotentKey, expireDays, TimeUnit.DAYS);
                log.info("短信发送成功并记录幂等标识, key:{} 有效期:{}天", idempotentKey, expireDays);
            } catch (Exception e) {
                log.error("短信发送异常", e);
            } finally {
                // 释放分布式锁
                redisTemplate.delete(lockKey);
            }
        } else {
            log.warn("重复请求被拦截，手机号:{} 处方号:{}", phone, prescriptionSn);
        }
    }

    @Override
    public void recomSignRetry(ConsultMqMsg consultMqMsg) {
        if (ObjectUtil.isNull(consultMqMsg) || ObjectUtil.isNull(consultMqMsg.getRecomId())) {
            return;
        }
        try {
            prescriptionService.newRecomSignRetry(consultMqMsg.getRecomId());
        } catch (Exception e) {
            log.info("处方签名重试异常", e);
        }
    }

    @Override
    public void dealMedicationRecommendationSms(MedicationRecommendationSmsMqMsg medicationRecommendationSmsMqMsg) {
        if (ObjectUtil.isNull(medicationRecommendationSmsMqMsg) || ObjectUtil.isNull(medicationRecommendationSmsMqMsg.getMedicationRecommendationId())
                || ObjectUtil.isNull(medicationRecommendationSmsMqMsg.getParentInstanceSn()) || ObjectUtil.isNull(medicationRecommendationSmsMqMsg.getShareType())
                || ObjectUtil.isNull(medicationRecommendationSmsMqMsg.getSharePhone()) || ObjectUtil.isNull(medicationRecommendationSmsMqMsg.getUcUserId())) {
            return;
        }
        sendMedicationAdviceSms(medicationRecommendationSmsMqMsg.getSharePhone(), medicationRecommendationSmsMqMsg.getUcUserId(), medicationRecommendationSmsMqMsg.getParentInstanceSn());
        // 查询患者信息
        PatientVO patientVO = patientFacadePlus.selectPatientInfoByPhone(medicationRecommendationSmsMqMsg.getSharePhone());
        if (ObjectUtil.isEmpty(patientVO)) {
            log.info("查询不到患者信息，不进行认领");
            return;
        }
        // 查询绑定关系
        PatientPersonalDoctorDTO patientPersonalDoctorDTO = ucUserFacadePlus.selectDoctorPatientBinding(patientVO.getUcUserId(), medicationRecommendationSmsMqMsg.getUcUserId());
        Boolean pdBinding = ObjectUtil.isNotNull(patientPersonalDoctorDTO) && ObjectUtil.equals(patientPersonalDoctorDTO.getRelationFlag(), 0);
        if (!BooleanUtil.isTrue(pdBinding)) {
            log.info("医患未绑定，无法认领治疗方案");
            return;
        }
        PatientCommonHandleReq req = PatientCommonHandleReq.builder()
                .phone(medicationRecommendationSmsMqMsg.getSharePhone())
                .patientUcUserId(patientVO.getUcUserId())
                .scanTime(new Date())
                .source(UcUserSourceEnum.PATIENT_MEDICATION_ADVICE_LINK.getValue())
                .doctorUcId(medicationRecommendationSmsMqMsg.getUcUserId())
                .prescriptionSn(medicationRecommendationSmsMqMsg.getParentInstanceSn())
                .build();
        try {
            Result<Void> result = prescriptionInstanceRelationService.patientReceivePrescription(req);
            if (ObjectUtil.isNull(result) || !result.isSuccess()) {
                log.error("[patientReceivePrescription调用错误]入参：{}", JSON.toJSONString(req));
            }
            log.info("[patientReceivePrescription]入参：{}，返参：{}", JSON.toJSONString(req), JSON.toJSONString(result));
        } catch (Exception e) {
            log.error("[patientReceivePrescription调用错误]入参：{}，异常：", JSON.toJSONString(req), e);
        }
    }

    public void sendMedicationAdviceSms(String phone, Long ucDoctorId, String prescriptionSn) {
        if (ObjectUtil.isNull(ucDoctorId) || StrUtil.isEmpty(prescriptionSn)) {
            log.error("患者端用药建议短信链接发送短信入参为空, ucDoctorId:{}, prescriptionSn:{}", ucDoctorId, prescriptionSn);
            throw new com.drstrong.health.common.exception.BusinessException(ResultStatus.PARAM_ERROR);
        }
        DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(ucDoctorId);
        if (Objects.nonNull(doctorVO)) {
            // 手机号:模板ID:参数1医生姓名:参数2文本:参数3跳转链接:参数4有效时间:参数5操作指引
            String smsLink = String.format(patientMedicationAdviceLink, phone, SmsConstant.PATIENT_TREATMENT_MEDICATION_SMS, doctorVO.getName(), "用药建议", prescriptionSn, UcUserSourceEnum.PATIENT_MEDICATION_ADVICE_LINK.getValue(), doctorVO.getUcUserId(), patientMedicationAdviceSmsExpireDay, operationGuideContent);
            BaseMessage baseMessage = new BaseMessage();
            baseMessage.setContent(smsLink);
            baseMessage.setMessageId(IdWorker.get32UUID());
            mqMessageHandler.sendMsg(mqTopicConfig.getSmsSendTopic(), mqTopicConfig.getSmsSendTag(), baseMessage);
        }
    }

    @Override
    public void dealMedicationRecommendationEsign(MedicationRecommendationEsignMqMsg medicationRecommendationEsignMqMsg) {
        if (ObjectUtil.isNull(medicationRecommendationEsignMqMsg) || StrUtil.isEmpty(medicationRecommendationEsignMqMsg.getParentInstanceSn())
                || ObjectUtil.isNull(medicationRecommendationEsignMqMsg.getMedicationRecommendationId())) {
            log.error("用药建议签署处方文件入参为空，medicationRecommendationEsignMqMsg:{}", medicationRecommendationEsignMqMsg);
        }
        Long medicationRecommendationId = medicationRecommendationEsignMqMsg.getMedicationRecommendationId();
        String parentInstanceSn = medicationRecommendationEsignMqMsg.getParentInstanceSn();
        List<PrescriptionInstanceRelation> childInstanceRelationList = prescriptionInstanceRelationService.listByParentSn(parentInstanceSn);
        List<Long> recomIdList = childInstanceRelationList.stream().filter(p -> ObjectUtil.notEqual(p.getInstanceType(), com.drstrong.health.common.enums.PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())).map(PrescriptionInstanceRelation::getInstanceId).collect(Collectors.toList());
        List<MedicationRecom> medicationRecomList = Lists.newArrayList();
        if (CollectionUtil.isNotEmpty(recomIdList)) {
            medicationRecomList = drMedicationRecomService.listByIds(recomIdList);
        }
        // 循环处理处方文件
        Map<Long, PrescriptionInstanceRelation> childInstanceRelationMap = childInstanceRelationList.stream().collect(toMap(PrescriptionInstanceRelation::getInstanceId, dto -> dto, (v1, v2) -> v1));
        Map<Long, MedicationRecom> medicationRecomMap = medicationRecomList.stream().collect(toMap(MedicationRecom::getId, dto -> dto, (v1, v2) -> v1));
        Map<Long, DrMedicationRecomInfo> recomInfoMap = medicationRecomInfoDao.getRecomInfoMap(new HashSet<>(recomIdList));
        recomIdList.forEach(recomId -> {
            String recomEsignStr = RedisUtil.valueOps().getString(RedisKeyGenerator.getMedicationAdviceSaveSignLink(medicationRecommendationId, recomId));
            if (StrUtil.isEmpty(recomEsignStr)) {
                log.error("该处方没有文件签署数据 recomId:{}", recomId);
                return;
            }
            RecomEsignDTO recomEsignDTO = JSON.parseObject(recomEsignStr, RecomEsignDTO.class);
            log.info("获取对应的签名对象，解析数据 recomEsignDTO:{}", JSONObject.toJSONString(recomEsignDTO));
            if (ObjectUtil.isNull(recomEsignDTO)) {
                log.error("处方文件签署报错，数据丢失，recomEsignStr:{}", recomEsignStr);
                return;
            }
            recomEsignDTO.setRecom(medicationRecomMap.get(recomId));
            recomEsignDTO.setMedicationRecomInfo(recomInfoMap.get(recomId));
            log.info("更新签名对象，更新数据 recomEsignDTO:{}", JSONObject.toJSONString(recomEsignDTO));
            PrescriptionInstanceRelation prescriptionInstanceRelation = childInstanceRelationMap.get(recomId);
            if (ObjectUtil.isNotNull(prescriptionInstanceRelation)) {
                if (ObjectUtil.equals(com.drstrong.health.common.enums.PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue(), prescriptionInstanceRelation.getInstanceType())) {
                    recomCreaterService.savePrescriptionFile(recomEsignDTO.getUserInfoBO(), recomEsignDTO.getRecom(), recomEsignDTO.getMedicationRecomInfo(), recomEsignDTO.getItemParamVO());
                } else if (ObjectUtil.equals(com.drstrong.health.common.enums.PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue(), prescriptionInstanceRelation.getInstanceType())) {
                    chineseMedicinePrescriptionService.savePrescriptionFile(recomEsignDTO.getUserInfoBO(), recomEsignDTO.getRecom(), recomEsignDTO.getMedicationRecomInfo(), recomEsignDTO.getAddVO());
                }
            } else {
                log.error("用药建议更新该处方文件签署有误，recomId:{}", recomId);
            }
        });
    }

    @Override
    public void dealVirtualCombinationPrescription(VirtualCombinationMqMsg virtualCombinationMqMsg) {
        String virtualCombinationSn = virtualCombinationMqMsg.getVirtualCombinationSn();
        String lastParentInstanceSn = virtualCombinationMqMsg.getParentInstanceSn();
        if (ObjectUtil.isNull(virtualCombinationMqMsg) || ObjectUtil.isNull(virtualCombinationSn)
                || ObjectUtil.isNull(lastParentInstanceSn)) {
            log.error("保存虚拟推荐方入参为空，virtualCombinationMqMsg:{}", JSONObject.toJSONString(virtualCombinationMqMsg));
            return;
        }
        VirtualCombinationPrescriptionDTO dto = new VirtualCombinationPrescriptionDTO();
        dto.setVirtualCombinationSn(virtualCombinationSn);
        dto.setParentInstanceSn(lastParentInstanceSn);

        // 获取虚拟推荐方的关联关系
        String treatmentAndCombinationSnRedisKey = RedisKeyGenerator.getSaveTreatmentAndCombinationSn(lastParentInstanceSn);
        String associationCombinationSn = RedisUtils.getString(treatmentAndCombinationSnRedisKey);
        dto.setCombinationSn(associationCombinationSn);

        // 处理药品（整合成skuType、skuCode、skuName、skuNum）
        List<PrescriptionInstanceRelation> relations = prescriptionInstanceRelationService.queryByParentInstanceSn(lastParentInstanceSn);
        List<CombinationPrescriptionItemDTO> prescriptionItemDTOList = combinationPrescriptionV2Service.buildCombinationPrescriptionItems(relations);
        if (CollectionUtil.isEmpty(prescriptionItemDTOList)) {
            log.error("药品为空，保存虚拟推荐方失败，virtualCombinationMqMsg:{}", JSONObject.toJSONString(virtualCombinationMqMsg));
            return;
        }
        prescriptionItemDTOList.forEach(prescriptionItemDTO -> {
            if (ObjectUtil.equals(ProductTypeEnum.CHINESE_PATENT.getCode(), prescriptionItemDTO.getMedicineType())) {
                prescriptionItemDTO.setMedicineType(ProductTypeEnum.MEDICINE.getCode());
            }
        });
        dto.setDetailInfo(JSONObject.toJSONString(prescriptionItemDTOList));

        // 处理诊断
        List<Long> instanceIdList = relations.stream().filter(r -> ObjectUtil.equals(com.drstrong.health.common.enums.PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue(), r.getInstanceType())
                        || (ObjectUtil.equals(com.drstrong.health.common.enums.PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue(), r.getInstanceType())
                        && ObjectUtil.equals(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue(), r.getInstanceBusinessType())))
                .map(PrescriptionInstanceRelation::getInstanceId)
                .distinct()
                .collect(Collectors.toList());
        List<DiagnosisVO> diagnosisVOList = drMedicationRecomDiagnosisService.queryDiagnosisVOByInstanceIdList(instanceIdList);
        if (CollectionUtil.isEmpty(diagnosisVOList)) {
            log.error("诊断为空，保存虚拟推荐方失败，virtualCombinationMqMsg:{}", JSONObject.toJSONString(virtualCombinationMqMsg));
            return;
        }
        dto.setDiagnosisInfo(JSONObject.toJSONString(diagnosisVOList));
        combinationPrescriptionVirtualService.saveVirtualCombinationPrescription(dto);
    }


    @Override
    public void sendMsgToPrescriptionWaitBuyAiAgent(ImMsgInfoMqMsg imMsgInfoMqMsg) {
        try {
            aiAgentService.sendPrescriptionWaitBuyAiAgentMsg(imMsgInfoMqMsg);
        } catch (Exception e) {
            log.info("发送患者消息到Ai智能体", e);
        }
    }

    @Override
    public void startPreWaitBuyAiAgentService(PreWaitBuyAiAgentServiceMqMsg preWaitBuyAiAgentServiceMqMsg) {
        try {
            aiAgentService.startPreWaitBuyAiAgentService(preWaitBuyAiAgentServiceMqMsg);
        } catch (Exception e) {
            log.info("处方待购智能体服务开始异常", e);
        }
    }

    @Override
    public void startPreWaitBuyAiAgentTestSendSms(PreWaitBuyAiAgentServiceMqMsg preWaitBuyAiAgentServiceMqMsg) {
        try {
            log.info("短信测试推送,param:{}", JSONUtil.toJsonStr(preWaitBuyAiAgentServiceMqMsg));
            aiAgentService.startPreWaitBuyAiAgentTestSendSms(preWaitBuyAiAgentServiceMqMsg);
        } catch (Exception e) {
            log.info("处方待购智能体服务开始异常", e);
        }
    }
    @Override
    public void startPreWaitBuyAiAgentTestSendAiMag(PreWaitBuyAiAgentServiceMqMsg preWaitBuyAiAgentServiceMqMsg) {
        aiAgentService.startPreWaitBuyAiAgentTestSendAiMsg(preWaitBuyAiAgentServiceMqMsg);
    }

    @Override
    public void startAiAgentSaveService(AiSaveAgentServiceMqMsg aiSaveAgentServiceMqMsg) {
        aiAgentService.startAiAgentSaveService(aiSaveAgentServiceMqMsg);
    }

    @Override
    public void validCaseRecordGenerate(ValidCaseRecordGenerate mqMsg) {
        doctorPatientValidCaseRecordService.handleValidCaseRecord(mqMsg);
    }

}
