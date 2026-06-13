package com.naiterui.ehp.bs.recommend.util;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.lang.Pair;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.drstrong.health.assistant.model.response.BacklogVO;
import com.drstrong.health.common.constant.*;
import com.drstrong.health.common.dto.patient.PatientProfileBusinessDTO;
import com.drstrong.health.common.dto.patient.PatientProfileListCommonDTO;
import com.drstrong.health.common.dto.patient.PatientProfileSearchDTO;
import com.drstrong.health.common.dto.prescription.AddInstanceRelationDTO;
import com.drstrong.health.common.dto.recommend.MedicationRecommendDTO;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.im.PrescriptionInstanceMessage;
import com.drstrong.health.common.im.System50Msg;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.*;
import com.drstrong.health.common.mq.workOrder.base.CommonCompleteWorkOrderMqMsg;
import com.drstrong.health.common.mq.workOrder.business.BizCompleteWorkOrderMqMsg;
import com.drstrong.health.common.mq.workOrder.business.EffectivenessCompleteMqMsg;
import com.drstrong.health.common.mq.workOrder.business.EffectivenessInvalidMqMsg;
import com.drstrong.health.common.mq.workOrder.business.SupplementMedicalRecordInvalidMqMsg;
import com.drstrong.health.common.request.AddPlanEndTimeForRecommendRequest;
import com.drstrong.health.common.request.TreatmentServiceFeeSettingLogAddRequest;
import com.drstrong.health.common.request.TreatmentServiceFeeSettingLogRequest;
import com.drstrong.health.common.request.ai.AiSceneRequest;
import com.drstrong.health.common.request.bd.BdAccompanySaveReq;
import com.drstrong.health.common.request.cure.CureReserveInfoRequest;
import com.drstrong.health.common.response.TreatmentServiceFeeSettingLogResponse;
import com.drstrong.health.common.response.bd.BdAccompanyQueryRes;
import com.drstrong.health.common.response.cure.CureReserveInfoResponse;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.utils.ImMsgUtil;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.AmrRelationAndAdvanceRecordVO;
import com.drstrong.health.common.vo.PendingProcessingAmrVO;
import com.drstrong.health.common.vo.cure.CureConsultVO;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.common.vo.prescription.PresActivityInfoBO;
import com.drstrong.health.common.vo.prescription.PrescriptionInstanceInfoVO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.drstrong.health.common.web.RequestContextHolderUtil;
import com.drstrong.health.finance.model.enums.policy.PolicyOwnerTypeEnum;
import com.drstrong.health.finance.model.enums.policy.PolicySkuTypeEnum;
import com.drstrong.health.finance.model.request.policy.DoctorPolicyInfoBySkuCodesRequest;
import com.drstrong.health.finance.model.response.policy.CommonPolicyInfoResponse;
import com.drstrong.health.finance.model.response.policy.SkuCodePolicyDetailResponse;
import com.drstrong.health.gray.common.context.StrongGrayRequestContext;
import com.drstrong.health.gray.common.context.StrongGrayRequestContextHolder;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.*;
import com.drstrong.health.imapi.domain.vo.GroupBaseInfoVO;
import com.drstrong.health.imapi.domain.vo.GroupMemberInfoVO;
import com.drstrong.health.imapi.domain.vo.GroupMemberVO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.order.constants.enums.PrescriptionTypeEnum;
import com.drstrong.health.product.enums.DictTypeEnum;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.product.remote.api.product.ProductBussinessRemoteApi;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.scale.ScaleCenterResultVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bp.bo.b2c.VirtualGoodsDTO;
import com.naiterui.ehp.bp.bo.doctor.RecomDoctorBO;
import com.naiterui.ehp.bp.bo.doctor.RecomPatientBO;
import com.naiterui.ehp.bp.bo.doctor.RecomUserInfoBO;
import com.naiterui.ehp.bp.bo.emr.params.DiagnosisRecomBO;
import com.naiterui.ehp.bp.bo.emr.params.DrCaseParams;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomBO;
import com.naiterui.ehp.bp.bo.recommend.param.ListRecommendByParamDTO;
import com.naiterui.ehp.bp.constants.AgencyNewContant;
import com.naiterui.ehp.bp.domain.DoctorInfoVO;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bp.domain.medicationPlan.PatientMedicationSchedule;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.security.HeaderConstant;
import com.naiterui.ehp.bp.support.utils.AssertUtils;
import com.naiterui.ehp.bp.utils.biz.VersionUtil;
import com.naiterui.ehp.bp.utils.encypt.AESUtil;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bp.utils.thread.ThreadPoolUtil;
import com.naiterui.ehp.bs.recommend.bean.*;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionEntity;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceMedicationPolicy;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceServicePolicyEntity;
import com.naiterui.ehp.bs.recommend.bo.PatientBO;
import com.naiterui.ehp.bs.recommend.bo.RevisitRemindInfoBO;
import com.naiterui.ehp.bs.recommend.config.MqTopicConfig;
import com.naiterui.ehp.bs.recommend.config.RecommendCommonConfig;
import com.naiterui.ehp.bs.recommend.constant.AdvanceMedicalRecordConstant;
import com.naiterui.ehp.bs.recommend.constant.AiSceneConstant;
import com.naiterui.ehp.bs.recommend.constant.DiagnosisConstant;
import com.naiterui.ehp.bs.recommend.controller.response.CheckPlanEndTimeForRecommendResponse;
import com.naiterui.ehp.bs.recommend.dao.IDrHealthPrescriptionDetailDao;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRecomInfoDao;
import com.naiterui.ehp.bs.recommend.dao.IRecomAuditLogDao;
import com.naiterui.ehp.bs.recommend.dao.IRecomEsignPharmacistDao;
import com.naiterui.ehp.bs.recommend.dto.CureConsultDTO;
import com.naiterui.ehp.bs.recommend.dto.PresOfflineSubmitDTO;
import com.naiterui.ehp.bs.recommend.exception.CureRecommendRuntimeException;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.func.RecomSettingFunc;
import com.naiterui.ehp.bs.recommend.handler.*;
import com.naiterui.ehp.bs.recommend.mapper.AmrRelationPrescriptionMapper;
import com.naiterui.ehp.bs.recommend.mapper.DrCommonPrescriptionMapper;
import com.naiterui.ehp.bs.recommend.mapper.PatientMedicationScheduleMapper;
import com.naiterui.ehp.bs.recommend.mapper.PrescriptionRecommendMapper;
import com.naiterui.ehp.bs.recommend.mapper.prescription.PrescriptionInstanceRelationMapper;
import com.naiterui.ehp.bs.recommend.mq.service.RecommendMqService;
import com.naiterui.ehp.bs.recommend.remote.*;
import com.naiterui.ehp.bs.recommend.remote.plus.*;
import com.naiterui.ehp.bs.recommend.service.*;
import com.naiterui.ehp.bs.recommend.service.impl.RecomEsignPharmacistServiceImpl;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceRelationService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceServicePolicyService;
import com.naiterui.ehp.bs.recommend.service.properties.AdvanceMedicalRecordProperties;
import com.naiterui.ehp.bs.recommend.vo.AddCartRecomVO;
import com.naiterui.ehp.bs.recommend.vo.SimpleCureConsultVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseMedicinePrescriptionAddVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.MedicineDetail;
import com.naiterui.ehp.bs.recommend.vo.chinese.res.ChineseMedicinePrescriptionDetailVO;
import com.naiterui.ehp.bs.recommend.vo.crm.CrmRecomSettingVO;
import com.naiterui.ehp.bs.recommend.vo.health.HealthPrescriptionParam;
import com.naiterui.ehp.bs.recommend.vo.health.HealthPrescriptionProductVO;
import com.naiterui.ehp.bs.recommend.vo.health.SkuInfo;
import com.naiterui.ehp.bs.recommend.vo.param.RecomParamVO;
import com.naiterui.ehp.bs.recommend.vo.param.RecommendCureParamVO;
import com.naiterui.ehp.bs.recommend.vo.prescription.PrescriptionDetailVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.text.MessageFormat;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.hutool.core.date.DatePattern.NORM_DATETIME_FORMATTER;
import static cn.hutool.core.date.DatePattern.NORM_DATE_FORMATTER;
import static com.naiterui.ehp.bs.recommend.exception.CureRecommendRuntimeException.NEED_NEW_CURE;
import static java.util.stream.Collectors.toMap;

@Slf4j
@Component
public class RecomUtil {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    @Resource
    private CureConsultFeignClient cureConsultFeignClient;

    @Autowired
    private RecomSettingFunc recomSettingFunc;
    @Autowired
    private IRecomEsignPharmacistDao recomEsignPharmacistDao;
    @Autowired
    private IRecomAuditService recomAuditService;
    @Autowired
    private IMedicationRecomInfoDao medicationRecomInfoDao;
    @Autowired
    private IRecomAuditLogDao recomAuditLogDao;
    @Autowired
    private IRemoter remoter;
    @Autowired
    ImMessageHandler imMessageHandler;

    @Autowired
    private MqMessageHandler mqMessageHandler;

    @Resource
    private PrescriptionInstanceRelationMapper prescriptionInstanceRelationMapper;

    @Resource
    private IRecomCreaterService recomCreaterService;

    @Resource
    private FinanceFeignPlus financeFeignPlus;

    @Autowired
    private RecomUtil recomUtil;

    @Resource
    private IPrescriptionInstanceServicePolicyService instanceServicePolicyService;

    @Value(value = "${bs.recommend.rocketmq.topic.prescription-23h-no-buy-delay-msg}")
    private String recom23hNoBuyTopic;

    @Value(value = "${bs.recommend.rocketmq.topic.recom-1h-status-judge-topic}")
    private String recom1hStatusJudgeTopic;
    @Value(value = "${bs.recommend.rocketmq.topic.recom-24h-status-judge-topic}")
    private String recom24hStatusJudgeTopic;
    @Value(value = "${health.rocketmq.delaySeconds.recom1hStatusJudge}")
    private Integer recom1hStatusJudgeDelaySeconds;
    @Value(value = "${health.rocketmq.delaySeconds.recom72hStatusJudge}")
    private Integer recom72hStatusJudgeDelaySeconds;
    @Value(value = "${bs.recommend.rocketmq.topic.work-order-event-topic}")
    private String workOrderEventTopic;
    @Value(value = "${bs.recommend.rocketmq.topic.supplement-medical-record-invalid-event-tag}")
    private String supplementMedicalRecordInvalidEventTag;
    @Value(value = "${bs.recommend.rocketmq.topic.recom-sign-retry}")
    private String recomSignRetry;
    @Value(value = "${bs.recommend.rocketmq.topic.recom-handle-work-order-topic}")
    private String handleWorkOrderTopic;
    @Value(value = "${bs.recommend.rocketmq.topic.recom-handle-work-order-tag}")
    private String handleWorkOrderTag;
    @Value(value = "${doctor.assistant.biz.complete.event.tag}")
    private String workOrderBizCompleteTag;
    @Value(value = "${doctor.assistant.effectiveness.complete.event.tag:tagId_effectiveness_complete_event}")
    private String effectivenessCompleteTag;

    @Value(value = "${doctor.assistant.effectiveness.invalid.event.tag:tagId_effectiveness_invalid_event}")
    private String effectivenessInvalidTag;

    @Value("${bs.recommend.rocketmq.topic.write-off-reserve-topic}")
    private String writeOffReserveTopic;

    @Autowired
    private PatientMedicationScheduleMapper patientMedicationScheduleMapper;

    @Value(value = "${bs.recommend.rocketmq.topic.validate-and-send-suggest-join-group-topic}")
    private String validateAndSendSuggestJoinGroupMsgTopic;

    @Value(value = "${bs.recommend.rocketmq.delaySeconds.validate-and-send-suggest-join-group-delay-seconds:5}")
    private Integer validateAndSendSuggestJoinGroupMsgDelaySeconds;

    @Value("${doctor.xidDingFang.version:4.0.0}")
    private String doctorXdfVersion;

    @Value("${bs.recommend.rocketmq.topic.audit-effective-scan}")
    private String auditEffectiveScanTopic;

    @Value("${bs.recommend.rocketmq.topic-effective-scan-code}")
    private String effectiveScanCodeTopic;

    @Value("${scan.audit.delay.seconds:10}")
    private Long scanAuditDelaySeconds;

    @Value(value = "${recommend.rocketmq.topic.recommend-trace-topic:topId_recommend_trace}")
    private String recommendTraceTopic;

    @Value(value = "${health.prescription.eventTrace.delaySeconds:40}")
    private Integer healthPrescriptionEventTraceDelaySeconds;

    @Value(value = "${health.recommend.eventTrace.delaySeconds:20}")
    private Integer healthRecommendEventTraceDelaySeconds;

    @Value("${bs.recommend.not.generate.reserve.white.list}")
    private String notGenerateReserveWhiteList;

    @Value("${sunshine_settlement.work.order.switch:false}")
    private Boolean sunshineSettlementWorkOrderSwitch;

    @Value("${bs.recommend.rocketmq.topic.new-effectiveness-complete-event-topic}")
    private String newEffectivenessCompleteTopic;

    @Value("${bs.recommend.log.longest.length:4000}")
    private Integer longestLogLength;

    @Value("${health.recommend.rocketmq.topic.new.five.data.scan.code.reward}")
    private String newFiveDataScanCodeRewardTopic;

    @Autowired
    private ImServiceApi imServiceApi;
    @Autowired
    private IEmrFeignClient emrFeignClient;
    @Autowired
    private PrescriptionRecommendMapper prescriptionRecommendMapper;
    @Autowired
    private DrCommonPrescriptionMapper drCommonPrescriptionMapper;

    @Autowired
    private IB2cFeignClient b2cFeignClient;

    @Autowired
    private IDoctorFeignClient doctorFeignClient;

    @Autowired
    private CureFeignPlus cureFeignPlus;

    @Autowired
    private IDrMedicationRecomService medicationRecomService;

    @Resource
    private IPrescriptionInstanceRelationService instanceRelationService;

    @Resource
    private ProductBussinessRemoteApi productBussinessRemoteApi;

    @Resource
    private IRecomService recomService;
    @Resource
    private IChineseMedicinePrescriptionService chineseMedicinePrescriptionService;

    @Resource
    private IHealthPrescriptionService healthPrescriptionService;

    @Resource
    private IDrMedicationRecomService drMedicationRecomService;

    @Resource
    private IDrHealthPrescriptionDetailDao drHealthPrescriptionDetailDao;

    @Resource
    private ILogService logService;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Resource
    private AssistantFeignPlus assistantFeignPlus;

    @Resource
    private DoctorAssistantRemotePlus doctorAssistantRemotePlus;

    @Resource
    private AmrRelationPrescriptionMapper amrRelationPrescriptionMapper;

    @Resource
    private AIAssistantFeignPlus aiAssistantFeignPlus;

    private static final String PRESCRIPTION_POSTFIX = "处方笺";
    public static final String SIGNATURE_POSTFIX = "专用章";

    private static final String SIGN_FILENAME_PRE = ConfigUtil.getString("esign.sign.filename.pre");
    //医院章地址
    private static final String IMG_URL = ConfigUtil.getString("img.url");
    //处方未购提醒
    private static final Integer recom1hNoBuy = ConfigUtil.getInt("mq.delay-level.recom1hNoBuy");
    private static final Integer recom23hNoBuy = ConfigUtil.getInt("mq.delay-level.recom23hNoBuy");

    @Value("${spring.profiles.active}")
    private String env;

    @Autowired
    private MallPrescriptionHandler mallPrescriptionHandler;

    @Resource
    private IDrMedicationRecomDiagnosisService recomDiagnosisService;

    @Value("${new.income.version:false}")
    private Boolean newVersion;

    @Value("${not.purchasedSecond.work.order.delay.time:420}")
    private Integer notPurchasedSecond;

    @Resource
    private IMedicationCyclePlanService medicationCyclePlanService;

    @Resource
    private IAdvanceMedicalRecordService advanceMedicalRecordService;

    @Resource
    private IAmrRelationPrescriptionService amrRelationPrescriptionService;

    @Resource
    private RecommendMqService recommendMqService;

    @Resource
    private AdvanceMedicalRecordProperties advanceMedicalRecordProperties;

    @Resource
    private MqTopicConfig mqTopicConfig;

    @Resource
    private PatientFacadePlus patientFacadePlus;

    @Autowired
    private IPatientFeignClientPlus patientFeignClientPlus;


    @Resource
    private RecommendCommonConfig recommendCommonConfig;

    @Resource
    private ImRemotePlus imRemotePlus;

    @Resource
    private PatientBacklogHandler patientBacklogHandler;

    @Resource
    private AiAgentUtil aiAgentUtil;

    @Resource
    private UcUserFacade ucUserFacade;

    @Resource
    private UcUserFacadePlus ucUserFacadePlus;

    @Resource
    private AIHandler aiHandler;

    public void sendBizCompleteWorkOrderMqMsg(MedicationRecom medicationRecom, Integer workOrderType, Integer completeType) {
        try {
            BizCompleteWorkOrderMqMsg bizCompleteWorkOrderMqMsg = new BizCompleteWorkOrderMqMsg();
            bizCompleteWorkOrderMqMsg.setEventName("bizCompleteEvent");
            //WorkOrderBusinessType.RENEWAL_APPLICATION.getCode() 经过讨论不引入中台的包
            bizCompleteWorkOrderMqMsg.setWorkOrderBusinessType(13);
            bizCompleteWorkOrderMqMsg.setWorkOrderType(workOrderType);
            bizCompleteWorkOrderMqMsg.setCompleteType(completeType);
            bizCompleteWorkOrderMqMsg.setUcPatientId(medicationRecom.getUcPatientId());
            bizCompleteWorkOrderMqMsg.setUcDoctorId(medicationRecom.getUcDoctorId());
            bizCompleteWorkOrderMqMsg.setReason(WorkOrderConstant.AutoCompleteReason.RENEWAL_DOCTOR_NEW_PRESCRIPTION);
            log.info("新增处方完成续费工单发送MQ medicationRecom:{}", medicationRecom);
            mqMessageHandler.sendMsg(workOrderEventTopic, workOrderBizCompleteTag, bizCompleteWorkOrderMqMsg);
        } catch (Exception e) {
            log.info("新增处方完成续费工单发送MQ失败!medicationRecom{}", medicationRecom.getId());
            e.printStackTrace();
        }
    }

    /**
     * 续方工单
     * 新增处方
     * 完成DA工单
     */
    public void newBDRecommendAndCompleteRequireMedicationWorkOrder(MedicationRecom medicationRecom) {
        if (ObjectUtil.equals(medicationRecom.getPatientId(), 0L)) {
            return;
        }
        //WorkOrderType.DA_FOLLOW.getCode() 经过讨论不引入中台的包
        log.info("newBDRecommendAndCompleteRequireMedicationWorkOrder medicationRecom:{}", JSONObject.toJSONString(medicationRecom));
        sendBizCompleteWorkOrderMqMsg(medicationRecom, 1002, CommonCompleteWorkOrderMqMsg.RENEWAL_APPLICATION_DA_COMPLETE_TYPE_$_NEW_RECOMMEND);
    }

    /**
     * 续方工单
     * 申请48小时后新增处方
     * 完成BD工单
     */
    public void newDARecommendAndCompleteRequireMedicationWorkOrder(MedicationRecom medicationRecom) {
        log.info("newDARecommendAndCompleteRequireMedicationWorkOrder medicationRecom:{}", JSONObject.toJSONString(medicationRecom));
        if (ObjectUtil.equals(medicationRecom.getPatientId(), 0L)) {
            return;
        }
        String redisKey = RedisKeyGenerator.genNewRecommendRequireRecommendWorkOrder(medicationRecom.getUcPatientId(), medicationRecom.getUcDoctorId());
        if (Boolean.FALSE.equals(redisTemplate.hasKey(redisKey))) {
            log.debug("当前医患不存在BD续方工单 medicationRecom:{}", medicationRecom);
            return;
        }
        // 经过讨论不引入中台的包
        sendBizCompleteWorkOrderMqMsg(medicationRecom, 1001, CommonCompleteWorkOrderMqMsg.RENEWAL_APPLICATION_BD_COMPLETE_TYPE_$_NEW_RECOMMEND);
        redisTemplate.delete(redisKey);
    }

    /**
     * 新处方显示处理
     *
     * @param recomInfo
     * @param prescriptionDetail
     * @throws BusinessException
     */
    public void handleNewPrescription(DrMedicationRecomInfo recomInfo, ChineseMedicinePrescriptionDetailVO prescriptionDetail, Integer agencyId, boolean showHosUrl) throws BusinessException {
        //默认医院章
        if (showHosUrl) {
            prescriptionDetail.setHospitalSealUrl(IMG_URL + AgencyNewContant.getTongLuPrescriptionHistoryUrl(new Date(prescriptionDetail.getRecomTime())));
        }
        if (AgencyNewContant.HAINAN_AGENCY.equals(agencyId)) {
            prescriptionDetail.setTitle(AgencyNewContant.getHainanAgencyName(null) + PRESCRIPTION_POSTFIX);
            if (showHosUrl) {
                prescriptionDetail.setHospitalSealUrl(IMG_URL + AgencyNewContant.getHainanPrescriptionHistoryUrl(new Date(prescriptionDetail.getRecomTime())));
            }
        } else if (AgencyNewContant.TONGLU_AGENCY.equals(agencyId)) {
            prescriptionDetail.setTitle(AgencyNewContant.getTongLuAgencyName(new Date(prescriptionDetail.getRecomTime())) + PRESCRIPTION_POSTFIX);
        }
        /*
         * 由医生服务提供信息
         */
        prescriptionDetail.setDoctorId(recomInfo.getDoctorId());
        prescriptionDetail.setDoctorName(recomInfo.getDoctorName());
        prescriptionDetail.setDepartmentName(recomInfo.getDepartmentName());
        prescriptionDetail.setPatientName(recomInfo.getPatientName());
        prescriptionDetail.setPatientAge(recomInfo.getPatientAge());
        String ageUnit = RecomPatientBO.AgeUnitEunm.YEAR.getUnit();// 默认年龄单位为岁
        if (StringUtils.isNotEmpty(recomInfo.getPatientAgeUnit())) {
            ageUnit = recomInfo.getPatientAgeUnit();
        }
        prescriptionDetail.setPatientAgeUnit(ageUnit);
        prescriptionDetail.setPatientGender(recomInfo.getPatientGender());

        // 处方有效期
        prescriptionDetail.setExpireDesc(ConfigUtil.getString("prescription.expire.desc"));
        // 药师姓名
        String pharmacistName = "";
        if (StringUtils.isEmpty(recomInfo.getPharmacistName())) {
            RecomAuditLog recomAuditLog = recomAuditLogDao.findByRecomId(recomInfo.getRecommendId());
            pharmacistName = StringUtils.isEmpty(recomAuditLog.getPharmacistName()) ? "system" : recomAuditLog.getPharmacistName();
        } else {
            pharmacistName = recomInfo.getPharmacistName();
        }
        prescriptionDetail.setPharmacistName(pharmacistName);
        // 医生签名状态
        Integer doctorSignStatus = recomInfo.getDoctorSignStatus();
        // 医生是否已签名
        boolean doctorSignDone = doctorSignStatus != null && DrMedicationRecomInfo.DOCTOR_SIGN_STATUS_DONE == doctorSignStatus;
        // 是否显示医生签章
        prescriptionDetail
                .setShowDoctorSignature(PrescriptionDetailVO.SHOW_SIGNATURE_TRUE);
        if (doctorSignDone) {
            if (recomInfo.getDoctorSignTime() != null) {
                prescriptionDetail.setDoctorAuditTime(recomInfo.getDoctorSignTime().getTime());
            }
        }
        // 药师签名状态
        Integer pharmacistSignStatus = recomInfo.getPharmacistSignStatus();
        // 药师是否已签名
        boolean pharmacistSignDone = pharmacistSignStatus != null && DrMedicationRecomInfo.PHARMACIST_SIGN_STATUS_DONE == pharmacistSignStatus;
        // 是否显示药师签章
        prescriptionDetail.setShowPharmacistSignature(PrescriptionDetailVO.SHOW_SIGNATURE_TRUE);
        if (pharmacistSignDone) {
            if (recomInfo.getPharmacistSignTime() != null) {
                // 药师审核时间
                prescriptionDetail.setPharmacistAuditTime(recomInfo.getPharmacistSignTime().getTime());
            }
        }
        //返回核对发药数据
        prescriptionDetail.setCheckMedicationName(recomInfo.getCheckMedicationName() == null ? "" : recomInfo
                .getCheckMedicationName());
        if (AgencyNewContant.HAINAN_AGENCY.equals(agencyId)) {
            // 签章名称信息
            prescriptionDetail.setSignatureContent(AgencyNewContant.getHainanAgencyName(null) + SIGNATURE_POSTFIX);
        } else if (AgencyNewContant.TONGLU_AGENCY.equals(agencyId)) {
            prescriptionDetail.setSignatureContent(AgencyNewContant.getTongLuAgencyName(new Date(prescriptionDetail.getRecomTime())) + SIGNATURE_POSTFIX);
        }
    }

    /**
     * 历史处方显示处理
     *
     * @param doctorId           医生ID
     * @param patientId          患者ID
     * @param prescriptionDetail 返回VO
     * @throws BusinessException
     * @Description
     * @author wangchuan
     * @Date 2017年7月28日
     * @since V2.9.0
     */
    public void handleOldPrescription(Long doctorId, Long patientId, ChineseMedicinePrescriptionDetailVO prescriptionDetail, Integer agencyId, boolean showHosUrl) throws BusinessException {
        //默认显示
        if (showHosUrl) {
            prescriptionDetail.setHospitalSealUrl(IMG_URL + AgencyNewContant.getTongLuPrescriptionHistoryUrl(new Date(prescriptionDetail.getRecomTime())));
        }
        //抬头统一显示
        if (AgencyNewContant.HAINAN_AGENCY.equals(agencyId)) {
            prescriptionDetail.setTitle(AgencyNewContant.getHainanAgencyName(new Date(prescriptionDetail.getRecomTime())) + PRESCRIPTION_POSTFIX);
            if (showHosUrl) {
                prescriptionDetail.setHospitalSealUrl(IMG_URL + AgencyNewContant.getHainanPrescriptionHistoryUrl(new Date(prescriptionDetail.getRecomTime())));
            }
        } else if (AgencyNewContant.TONGLU_AGENCY.equals(agencyId)) {
            prescriptionDetail.setTitle(AgencyNewContant.getTongLuAgencyName(new Date(prescriptionDetail.getRecomTime())) + PRESCRIPTION_POSTFIX);
        }
        RecomUserInfoBO userInfo = this.remoter.getUserInfo(doctorId, patientId);
        RecomDoctorBO doctor = userInfo.getDoctor();
        RecomPatientBO patient = userInfo.getPatient();
        if (doctor == null || patient == null) {
            log.info("医生或患者信息不存在。doctorId={}, patientId={}", doctorId, patientId);
            throw new BusinessException(ExceptionCodes.USER_NOT_EXIST);
        }
        //由医生服务提供信息
        prescriptionDetail.setDoctorId(doctor.getId());
        prescriptionDetail.setDoctorName(doctor.getName());
        prescriptionDetail.setDepartmentName(doctor.getDepartmentName());

        String patientName = patient.getName();
        prescriptionDetail.setPatientName(patientName == null ? "" : patientName);
        prescriptionDetail.setPatientAge(patient.getAge());
        if (patient.getAge() != null && patient.getAge() != 0) {
            prescriptionDetail.setPatientAgeUnit(RecomPatientBO.AgeUnitEunm.YEAR.getUnit());
        }
        prescriptionDetail.setPatientGender(patient.getGender());
        // 处方有效期不显示
        prescriptionDetail.setExpireDesc("");
        // 药师不显示
        prescriptionDetail.setPharmacistName("");
        // 签章不显示
        prescriptionDetail.setShowDoctorSignature(PrescriptionDetailVO.SHOW_SIGNATURE_FALSE);
        prescriptionDetail.setShowPharmacistSignature(PrescriptionDetailVO.SHOW_SIGNATURE_FALSE);
        //返回核对发药人为空
        prescriptionDetail.setCheckMedicationName("");
    }


    public void rePurchaseRemindReset(Long patientId) {
        if (ObjectUtil.isNull(patientId) || ObjectUtil.equals(patientId, 0L)) {
            return;
        }
        try {
            doctorFeignClient.updateSendCycle(patientId);
        } catch (BusinessException e) {
            log.warn("[recom]通知复购提醒失败patientId:{}", patientId, e);
        }
    }

    public RecomEsignPharmacist esignAutoForPharmacist(Long recomId, Integer agencyId, Integer recomType) {
        RecomEsignPharmacist pharmacistUser = null;
        // 药师电子签名
        List<RecomEsignPharmacist> pharmacistUsers =
                recomEsignPharmacistDao.findAllPharmacistOrderByIdDescLimit(RecomEsignPharmacist.STATUS_NORMAL,
                        RecomEsignPharmacist.TYPE_AUTO_AUDIT_USER, agencyId, recomType, 10);
        log.info("药师审核处方实例,recomId:{}, agencyId:{},pharmacistUsers:{}", recomId, agencyId, pharmacistUsers);
        if (pharmacistUsers != null && !pharmacistUsers.isEmpty()) {
            // 最后10名药师中随机
            int index = (int) (Math.random() * pharmacistUsers.size());
            pharmacistUser = pharmacistUsers.get(index);
            String signPwd = AESUtil.decrypt(RecomEsignPharmacistServiceImpl.PHARMACIST_SIGN_PASS_SECRET + pharmacistUser.getSalt(), pharmacistUser.getEncodePassword());
            RecomEsignPharmacist finalPharmacistUser = pharmacistUser;
            ThreadPoolUtil.execute(() -> {
                try {
                    Thread.sleep(5000);
                    recomAuditService.pharmacistSign(recomId, finalPharmacistUser, signPwd);
                } catch (BusinessException e) {
                    log.warn("自动药师电子签名失败 recomId:{}, msg:{}", recomId, e.getMessage());
                } catch (Exception e) {
                    log.warn("自动药师电子签名异常 recomId:{}", recomId, e);
                }
            });
        }
        return pharmacistUser;
    }

    public void verifyRecomConfirmInfo(Long recomId, Long doctorId, Long patientId, Integer forceRecom, Boolean force,
                                       DrMedicationRecomInfo recomInfo, RecomUserInfoBO userInfo) throws BusinessException {
        if (recomInfo == null) {
            log.warn("[recom]推荐处方信息不存在recomId:{}, doctorId:{}", recomId, doctorId);
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_EXITS);
        }

        if (forceRecom != MedicationRecom.FORCE_RECOM_STATUS_NOT_SEND) {
            log.warn("[recom]推荐处方单重复发送recomId:{}, doctorId:{}", recomId, doctorId);
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_ALREADY_SEND);
        }

        // 客户端强制 发送且医生电子签名状态不为 需要签名待签名，则状态异常
        if (force && recomInfo.getDoctorSignStatus() != DrMedicationRecomInfo.DOCTOR_SIGN_STATUS_UNDO) {
            log.warn("[recom]推荐处方强制发送状态异常recomId:{}, doctorId:{}, force:{}, doctorSignStatus:{}", recomId, doctorId, force,
                    recomInfo.getDoctorSignStatus());
            throw new BusinessException(ExceptionCodes.ILLEGAL_REQUEST);
        }

        if (userInfo == null || userInfo.getDoctor() == null) {
            log.warn("[recom]推荐单对应用户不存在recomId:{}, doctorId:{}, patientId:{}", recomId, doctorId, patientId);
            throw new BusinessException(ExceptionCodes.USER_NOT_EXIST);
        }
    }


    public void getAndNewConsultIdChinese(Long consultId, MedicationRecom recom, ChineseMedicinePrescriptionAddVO vo) {
        // 如果不是系统自动处方的场景，才需要走版本号校验
        if (ObjectUtil.notEqual(Boolean.TRUE, vo.getSystemAutoPrescription())) {
            // 如果是老版本无需进行任何操作，在推送问诊的时候会赋值
            Boolean oldVersion = Objects.isNull(RequestContextHolderUtil.getRequest()) ? Boolean.FALSE : VersionComparator.checkOldVersion(doctorXdfVersion);
            //自动续方从患者端发起，需要跳过校验
            if (Boolean.TRUE.equals(oldVersion) && !AccountTypeEnum.isPatient(UserUtil.getRole())) {
                return;
            }
        }
        /*   协定方合规化 上线后保存处方就需要复诊 */
        Integer recomSource = recom.getRecomSource();
        String key = String.format("consultIdForXuFang:%s:%s", vo.getUcDoctorId(), vo.getUcPatientId());
        if (recomSource != null && (recomSource == 6 || recomSource == 7)) {
            // 发起免费问诊
            String consultIdStr = redisTemplate.opsForValue().get(key);
            if (StrUtil.isBlank(consultIdStr)) {
                // 处理就诊人
                if (recom.getPatientProfileId() == null || recom.getPatientProfileId() <= 0) {
                    Long patientProfileId = recomUtil.getPatientProfileId(recom.getUcDoctorId(), recom.getPatientId(), recom.getUcPatientId());
                    recom.setPatientProfileId(patientProfileId);
                }
                log.info("/cure/inner/get-consult-id-for-xufang/v2 getAndNewConsultId consultIdForXuFang: ucDoctorId={}, ucPatientId={}, recomSource={}, patientProfileId={}", recom.getUcDoctorId(), recom.getUcPatientId(), recom.getRecomSource(), recom.getPatientProfileId());
                Long consultIdForXuFang = cureConsultFeignClient.getConsultIdForXuFangV2(recom.getUcDoctorId(), recom.getUcPatientId(), recom.getRecomSource(), recom.getPatientProfileId());
                Assert.isTrue(consultIdForXuFang != null, () -> new com.drstrong.health.common.exception.BusinessException("发起问诊失败"));
                log.info("getAndNewConsultId consultIdForXuFang:{}", consultIdForXuFang);
                consultId = consultIdForXuFang;
                redisTemplate.opsForValue().set(key, consultId.toString(), 3, TimeUnit.MINUTES);
            } else {
                consultId = Long.valueOf(consultIdStr);
            }
        } else if (Objects.nonNull(vo.getAdvanceMedicalRecordId())) {
            CureConsultVO cureConsultVO = cureFeignPlus.selectCureByUcPatientIdUcDoctorId(vo.getUcPatientId(), vo.getUcDoctorId(), 2);
            consultId = Optional.ofNullable(cureConsultVO).map(CureConsultVO::getConsultId).orElse(null);
            if (Objects.isNull(consultId) && Objects.nonNull(vo.getUcPatientId()) && vo.getUcPatientId() != 0) {
                // 处理就诊人
                if (recom.getPatientProfileId() == null || recom.getPatientProfileId() <= 0) {
                    Long patientProfileId = recomUtil.getPatientProfileId(recom.getUcDoctorId(), recom.getPatientId(), recom.getUcPatientId());
                    recom.setPatientProfileId(patientProfileId);
                }
                Long consultIdForXuFang = cureConsultFeignClient.getConsultIdForXuFangV2(recom.getUcDoctorId(), recom.getUcPatientId(), ConsultSourceEnum.ADVANCE_MEDICAL_RECORD.getValue(), recom.getPatientProfileId());
                Assert.isTrue(consultIdForXuFang != null, () -> new com.drstrong.health.common.exception.BusinessException("发起问诊失败"));
                consultId = consultIdForXuFang;
                redisTemplate.opsForValue().set(key, consultId.toString(), 3, TimeUnit.MINUTES);
            }
            log.info("consultIdForXuFang:{}", consultId);
        } else {
            consultId = getRealCureId(vo.getUcPatientId(), vo.getUcDoctorId());
        }
        recom.setSessionId(consultId);
        vo.setConsultId(consultId);
        if (Objects.nonNull(vo.getRecommendCureParamVO())) {
            vo.getRecommendCureParamVO().setConsultId(consultId);
        }
    }

    /**
     * 开方获取免费问诊 ID
     * @param consultId
     * @param recom
     * @param vo
     */
    public void getAndNewConsultIdChineseV2(Long consultId, MedicationRecom recom, ChineseMedicinePrescriptionAddVO vo) {
        if (!PatientUtils.checkPatientIdExist(recom.getPatientId())) {
            return;
        }
        // 如果不是系统自动处方的场景，才需要走版本号校验
        if (ObjectUtil.notEqual(Boolean.TRUE, vo.getSystemAutoPrescription())) {
            Boolean oldVersion = Objects.isNull(RequestContextHolderUtil.getRequest()) ? Boolean.FALSE : VersionComparator.checkOldVersion(doctorConsultVersion);
            if (oldVersion) {
                getAndNewConsultIdChinese(consultId, recom, vo);
                return;
            }
        }
        if (Objects.isNull(consultId) || consultId == 0) {
            String key = String.format("consultIdForXuFang:%s:%s", vo.getUcDoctorId(), vo.getUcPatientId());
            String consultIdStr = redisTemplate.opsForValue().get(key);
            if (StrUtil.isBlank(consultIdStr)) {
                Integer recomSource = null;
                if (Objects.nonNull(vo.getAdvanceMedicalRecordId())) {
                    recomSource = ConsultSourceEnum.ADVANCE_MEDICAL_RECORD.getValue();
                } else if (recomSource != null && (recomSource == 6 || recomSource == 7)) {
                    recomSource = recom.getRecomSource();
                } else {
                    recomSource = ConsultSourceEnum.NEW_PRESCRIPTION.getValue();
                }
                // 处理就诊人
                if (recom.getPatientProfileId() == null || recom.getPatientProfileId() <= 0) {
                    Long patientProfileId = recomUtil.getPatientProfileId(recom.getUcDoctorId(), recom.getPatientId(), recom.getUcPatientId());
                    recom.setPatientProfileId(patientProfileId);
                }
                Long consultIdForXuFang = cureConsultFeignClient.getConsultIdForXuFangV2(recom.getUcDoctorId(), recom.getUcPatientId(), recomSource, recom.getPatientProfileId());

                // Long consultIdForXuFang = cureConsultFeignClient.getConsultIdForXuFang(recom.getUcDoctorId(), recom.getUcPatientId(), recomSource);
                Assert.isTrue(consultIdForXuFang != null, () -> new com.drstrong.health.common.exception.BusinessException("发起问诊失败"));
                log.info("getAndNewConsultIdV2 consultIdForXuFang:{}", consultIdForXuFang);
                consultId = consultIdForXuFang;
                redisTemplate.opsForValue().set(key, consultId.toString(), 3, TimeUnit.MINUTES);
            } else {
                consultId = Long.valueOf(consultIdStr);
            }
        }
        recom.setSessionId(consultId);
        vo.setConsultId(consultId);
        if (Objects.nonNull(vo.getRecommendCureParamVO())) {
            vo.getRecommendCureParamVO().setConsultId(consultId);
        }
    }

    @Value("${doctor.new.consult.version:5.2.4}")
    private String doctorConsultVersion;

    /**
     * 开方获取免费问诊 ID
     * @param consultId
     * @param recom
     * @param vo
     */
    public void getAndNewConsultIdV2(Long consultId, MedicationRecom recom, RecomParamVO vo) {
        if (!PatientUtils.checkPatientIdExist(recom.getPatientId())) {
            return;
        }
        // 如果不是系统自动处方的场景，才需要走版本号校验
        if (ObjectUtil.notEqual(Boolean.TRUE, vo.getSystemAutoPrescription())) {
            Boolean oldVersion = Objects.isNull(RequestContextHolderUtil.getRequest()) ? Boolean.FALSE : VersionComparator.checkOldVersion(doctorConsultVersion);
            if (oldVersion) {
                getAndNewConsultId(consultId, recom, vo);
                return;
            }
        }
        if (Objects.isNull(consultId) || consultId == 0) {
            String key = String.format("consultIdForXuFang:%s:%s", vo.getUcDoctorId(), vo.getUcPatientId());
            String consultIdStr = redisTemplate.opsForValue().get(key);
            if (StrUtil.isBlank(consultIdStr)) {
                Integer recomSource = null;
                if (Objects.nonNull(vo.getAdvanceMedicalRecordId())) {
                    recomSource = ConsultSourceEnum.ADVANCE_MEDICAL_RECORD.getValue();
                } else if (recomSource != null && (recomSource == 6 || recomSource == 7)) {
                    recomSource = recom.getRecomSource();
                } else {
                    recomSource = ConsultSourceEnum.NEW_PRESCRIPTION.getValue();
                }
                // 处理就诊人
                if (recom.getPatientProfileId() == null || recom.getPatientProfileId() <= 0) {
                    Long patientProfileId = recomUtil.getPatientProfileId(recom.getUcDoctorId(), recom.getPatientId(), recom.getUcPatientId());
                    recom.setPatientProfileId(patientProfileId);
                }
                Long consultIdForXuFang = cureConsultFeignClient.getConsultIdForXuFangV2(recom.getUcDoctorId(), recom.getUcPatientId(), recomSource, recom.getPatientProfileId());

                // Long consultIdForXuFang = cureConsultFeignClient.getConsultIdForXuFang(recom.getUcDoctorId(), recom.getUcPatientId(), recomSource);
                Assert.isTrue(consultIdForXuFang != null, () -> new com.drstrong.health.common.exception.BusinessException("发起问诊失败"));
                log.info("getAndNewConsultIdV2 consultIdForXuFang:{}", consultIdForXuFang);
                consultId = consultIdForXuFang;
                redisTemplate.opsForValue().set(key, consultId.toString(), 3, TimeUnit.MINUTES);
            } else {
                consultId = Long.valueOf(consultIdStr);
            }
        }
        recom.setSessionId(consultId);
        vo.setConsultId(consultId);
        if (Objects.nonNull(vo.getRecommendCureParamVO())) {
            vo.getRecommendCureParamVO().setConsultId(consultId);
        }
    }

    public void getAndNewConsultId(Long consultId, MedicationRecom recom, RecomParamVO vo) {
        if (!PatientUtils.checkPatientIdExist(recom.getPatientId())) {
            return;
        }
        // 如果是老版本无需进行任何操作，在推送问诊的时候会赋值
        Boolean oldVersion = Objects.isNull(RequestContextHolderUtil.getRequest()) ? Boolean.FALSE : VersionComparator.checkOldVersion(doctorXdfVersion);
        if (Boolean.TRUE.equals(oldVersion)) return;

        /*   协定方合规化 上线后保存处方就需要复诊 */
        Integer recomSource = recom.getRecomSource();
        String key = String.format("consultIdForXuFang:%s:%s", vo.getUcDoctorId(), vo.getUcPatientId());
        if (recomSource != null && (recomSource == 6 || recomSource == 7)) {
            // 发起免费问诊
            String consultIdStr = redisTemplate.opsForValue().get(key);
            if (StrUtil.isBlank(consultIdStr)) {
                // 处理就诊人
                if (recom.getPatientProfileId() == null || recom.getPatientProfileId() <= 0) {
                    Long patientProfileId = recomUtil.getPatientProfileId(recom.getUcDoctorId(), recom.getPatientId(), recom.getUcPatientId());
                    recom.setPatientProfileId(patientProfileId);
                }
                Long consultIdForXuFang = cureConsultFeignClient.getConsultIdForXuFangV2(recom.getUcDoctorId(), recom.getUcPatientId(), recom.getRecomSource(), recom.getPatientProfileId());
                Assert.isTrue(consultIdForXuFang != null, () -> new com.drstrong.health.common.exception.BusinessException("发起问诊失败"));
                log.info("getAndNewConsultId consultIdForXuFang:{}", consultIdForXuFang);
                consultId = consultIdForXuFang;
                redisTemplate.opsForValue().set(key, consultId.toString(), 3, TimeUnit.MINUTES);
            } else {
                consultId = Long.valueOf(consultIdStr);
            }
        } else if (Objects.nonNull(vo.getAdvanceMedicalRecordId())) {
            CureConsultVO cureConsultVO = cureFeignPlus.selectCureByUcPatientIdUcDoctorId(vo.getUcPatientId(), vo.getUcDoctorId(), 2);
            consultId = Optional.ofNullable(cureConsultVO).map(CureConsultVO::getConsultId).orElse(null);
            if (Objects.isNull(consultId) && Objects.nonNull(vo.getUcPatientId()) && vo.getUcPatientId() != 0) {
                // 处理就诊人
                if (recom.getPatientProfileId() == null || recom.getPatientProfileId() <= 0) {
                    Long patientProfileId = recomUtil.getPatientProfileId(recom.getUcDoctorId(), recom.getPatientId(), recom.getUcPatientId());
                    recom.setPatientProfileId(patientProfileId);
                }
                Long consultIdForXuFang = cureConsultFeignClient.getConsultIdForXuFangV2(recom.getUcDoctorId(), recom.getUcPatientId(), ConsultSourceEnum.ADVANCE_MEDICAL_RECORD.getValue(), recom.getPatientProfileId());
                Assert.isTrue(consultIdForXuFang != null, () -> new com.drstrong.health.common.exception.BusinessException("发起问诊失败"));
                consultId = consultIdForXuFang;
                redisTemplate.opsForValue().set(key, consultId.toString(), 3, TimeUnit.MINUTES);
            }
            log.info("consultIdForXuFang:{}", consultId);
        } else {
            consultId = getRealCureId(vo.getUcPatientId(), vo.getUcDoctorId());
        }
        recom.setSessionId(consultId);
        vo.setConsultId(consultId);
        if (Objects.nonNull(vo.getRecommendCureParamVO())) {
            vo.getRecommendCureParamVO().setConsultId(consultId);
        }
    }

    public Long getRealCureId(Long ucPatientId, Long ucDoctorId) {
        if (ObjectUtil.isNull(ucPatientId) || NumberUtil.equals(ucPatientId, 0)) {
            return 0L;
        }
        CureConsultVO cureConsultVO = cureFeignPlus.selectCureByUcPatientIdUcDoctorId(ucPatientId, ucDoctorId, 1);
        cn.hutool.core.lang.Assert.isTrue(Objects.nonNull(cureConsultVO) && Objects.nonNull(cureConsultVO.getConsultId()), () -> new CureRecommendRuntimeException(NEED_NEW_CURE));
        return cureConsultVO.getConsultId();
    }

    public void saveTreatmentServiceFeeSettingLogAddRequest(Long id, Long consultId) {
        String s = redisTemplate.opsForValue().get(String.format(RedisKeyGenerator.genRecommendCureFreeAdd(id), id));
        if (StringUtils.isBlank(s)) {
            return;
        }
        TreatmentServiceFeeSettingLogAddRequest request = JSONObject.parseObject(s, TreatmentServiceFeeSettingLogAddRequest.class);
        cureFeignPlus.insert(request);
    }

    public void cacheTreatmentServiceFeeSettingLogAddRequest(RecommendCureParamVO recommendCureParamVO, Long id, String parentSn, String recommendSn, Long ucPatientId, Long ucDoctorId, Integer recomType) {
        if (Objects.isNull(recommendCureParamVO)) return;
        TreatmentServiceFeeSettingLogAddRequest request = new TreatmentServiceFeeSettingLogAddRequest();
        request.setConsultId(recommendCureParamVO.getConsultId());
        request.setPayAmountYuan(recommendCureParamVO.getPayAmountYuan());
        request.setUcDoctorId(ucDoctorId);
        request.setUcPatientId(ucPatientId);
        request.setRecommendId(id);
        request.setRecommendSn(recommendSn);
        request.setParentSn(parentSn);
        request.setRecomType(recomType);
        redisTemplate.opsForValue().set(RedisKeyGenerator.genRecommendCureFreeAdd(id), JSONObject.toJSONString(request), 30, TimeUnit.DAYS);
    }


    /**
     * 推药条件校验
     * RecomServiceImpl.verifyRecomLimit()
     *
     * @param doctorInfo
     * @throws BusinessException
     * @Author guoyongxiang
     * @Date 2017年8月1日
     * @since 2.9.0
     */
    public void verifyRecomLimit(RecomDoctorBO doctorInfo) throws BusinessException {
        if (doctorInfo == null) {
            log.warn("[recom]医生信息不存在");
            throw new BusinessException(ExceptionCodes.DOCTOR_NOT_EXIST);
        }

        // 认证状态校验
        if (doctorInfo.getDoctorStatus() != PropertyValueConstants.DOCTOR_AUTH_STATUS_SUCCESS) {
            log.warn("[recom]推荐单未认证医生已达到试用次数doctorId={}", doctorInfo.getId());
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_MEDIC_TRIAL_LIMIT);
        }

        // 备案未通过禁止推药
        if (PropertyValueConstants.DOCTOR_RECORD_STATUS_SUCCESS != doctorInfo.getRecordStatus()) {
            log.warn("[recom]需要完成备案才可推药 doctorId:{}", doctorInfo.getId());
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_MUST_RECORD);
        }

    }

    public String getDiagnosisStr(List<String> diagnosisList) {
        if (CollectionUtils.isEmpty(diagnosisList)) {
            return "";
        }
        StringBuilder bd = new StringBuilder();
        for (String name : diagnosisList) {
            bd.append(name).append(",");
        }
        return bd.substring(0, bd.length() - 1);
    }

    /**
     * 设置CRM审核配置本地化设置
     */
    public void settingCrmConfig(DrMedicationRecomInfo recomInfo, Integer recordStatus) {

        // 获取远程CRM审核配置
        CrmRecomSettingVO recomSetting = this.recomSettingFunc.getSetting();

        // 设置本地化CRM配置默认值
        Integer checkingConfig = DrMedicationRecomInfo.AUDIT_TYPE_AUTO;
        Integer checkingPinStatus = DrMedicationRecomInfo.CHECKING_PIN_STATUS_OFF;
        Integer checkingStatus = DrMedicationRecomInfo.CHECKING_STATUS_DEF;
        Integer pharmacistSignConfig = DrMedicationRecomInfo.PHARMACIST_SIGN_CONFIG_OFF;
        Integer auditStatus;
        //如果处方触发安全用量,则使用用量超量审核开关,否则使用普通审核开关
        auditStatus = recomSetting.getAudit();
        //CRM3.3 增加未备案医生也需要审核需求,所以在此删掉备案条件判断 created by  wanglin 2018-11-05
        //CRM审核开关开启，人工审核
        if (CrmRecomSettingVO.AUDIT_TYPE_MANUAL.equals(auditStatus)) {
            checkingConfig = DrMedicationRecomInfo.AUDIT_TYPE_MANUAL;
            checkingStatus = DrMedicationRecomInfo.CHECKING_STATUS_IN;
        } else if (CrmRecomSettingVO.AUDIT_TYPE_AUTO.equals(auditStatus) && recomSetting.getDelay() > 0) {
            // CRM审核开关关闭且有延时，自动审核
            checkingConfig = DrMedicationRecomInfo.AUDIT_TYPE_AUTO;
            checkingStatus = DrMedicationRecomInfo.CHECKING_STATUS_IN;
        }
        // 设置CRM审核PIN码开关
        if (CrmRecomSettingVO.RECOM_PIN_ON == recomSetting.getPin()) {
            checkingPinStatus = DrMedicationRecomInfo.CHECKING_PIN_STATUS_ON;
        }

        // 药师电子签名开关
        if (CrmRecomSettingVO.RECOM_SIGN_ON == recomSetting.getSign()) {
            pharmacistSignConfig = DrMedicationRecomInfo.PHARMACIST_SIGN_CONFIG_ON;
        }

        recomInfo.setCheckingConfig(checkingConfig);
        recomInfo.setCheckingStatus(checkingStatus);
        recomInfo.setCheckingPinStatus(checkingPinStatus);
        recomInfo.setPharmacistSignConfig(pharmacistSignConfig);
        recomInfo.setCheckingDelay(recomSetting.getDelay());
    }

    public void sendRecord(MedicationRecom recom, DrMedicationRecomInfo medicationRecomInfo, List<DrMedicationRecomDiagnosis> medicationRecomDiagnoses) {
        if (ObjectUtil.isNull(recom.getPatientId()) || NumberUtil.equals(recom.getPatientId(), 0)) {
            return;
        }
        Integer chineseMedicine = Objects.equals(MedicationRecom.RECOM_TYPE_CHINESE, recom.getRecomType()) ? 1 : 0;
        boolean existRecord = emrFeignClient.checkPatientIfExistRecord(recom.getUcPatientId(), recom.getDoctorId(), chineseMedicine);
        log.info("发送处方前校验是否发送病历：recomId:{}, existRecord:{}", recom.getId(), existRecord);
        if (!existRecord) {
            DrCaseParams drCaseParams = new DrCaseParams();
            drCaseParams.setDoctorId(recom.getDoctorId());
            drCaseParams.setPatientId(recom.getPatientId());
            drCaseParams.setUcDoctorId(recom.getUcDoctorId());
            drCaseParams.setUcPatientId(recom.getUcPatientId());
            drCaseParams.setPatientName(medicationRecomInfo.getPatientName());
            drCaseParams.setPatientGender(medicationRecomInfo.getPatientGender());
            drCaseParams.setAge(medicationRecomInfo.getPatientAge());
            drCaseParams.setAgeUnit(medicationRecomInfo.getPatientAgeUnit());
            drCaseParams.setMainComplaint(recom.getMainComplaint());
            drCaseParams.setRevisitFalg(2);
            drCaseParams.setTemplateType(1);
            drCaseParams.setTemplateId(1L);
            // 获取诊断
            if (CollectionUtils.isNotEmpty(medicationRecomDiagnoses)) {
                List<String> diagnosisList = Lists.newArrayListWithCapacity(medicationRecomDiagnoses.size());
                List<DiagnosisRecomBO> diagnosisInfoList = Lists.newArrayListWithCapacity(medicationRecomDiagnoses.size());

                medicationRecomDiagnoses.forEach(recomDiagnosis -> {
                    diagnosisList.add(recomDiagnosis.getName());
                    DiagnosisRecomBO recomBO = new DiagnosisRecomBO();
                    recomBO.setDiagnosisName(recomDiagnosis.getName());
                    recomBO.setRemark(recomDiagnosis.getRemark());
                    diagnosisInfoList.add(recomBO);
                });
                drCaseParams.setDiagnosisList(diagnosisList);
                drCaseParams.setDiagnosisInfoList(diagnosisInfoList);
            }
            emrFeignClient.firstSaveCaseRecord(drCaseParams, chineseMedicine);
        }
    }

    private Boolean cachParentPrescription(String serialNumber) {
        PrescriptionInstanceRelation prescriptionInstanceRelation = prescriptionInstanceRelationMapper.queryParentInstanceByInstanceSn(serialNumber);
        if (Objects.isNull(prescriptionInstanceRelation)) {
            return Boolean.FALSE;
        }
        String obj = redisTemplate.opsForValue().get("CACH_PARENT_PRESCRIPTION:" + prescriptionInstanceRelation.getInstanceSn());
        return Objects.isNull(obj);
    }

    public void recomNotBuyRemind(Long recomId) {
        MedicationRecom recomInfo = drMedicationRecomService.getMedicationRecomInfo(recomId);
        PrescriptionInstanceRelation prescriptionInstanceRelation = prescriptionInstanceRelationMapper.queryParentInstanceByInstanceSn(recomInfo.getSerialNumber());
        if (Objects.isNull(prescriptionInstanceRelation)) {
            return;
        }
        String lockKey = "recomNotBuyRemind:" + prescriptionInstanceRelation.getInstanceSn();
        log.info("新版本：{}，prescriptionInstanceRelation：{}", newVersion, JSON.toJSONString(prescriptionInstanceRelation));
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(lockKey, "1");
        try {
            if (absent == null || !absent) {
                return;
            }
            redisTemplate.expire(lockKey, 5, TimeUnit.SECONDS);
            if (!cachParentPrescription(recomInfo.getSerialNumber())) {
                return;
            }
            //发送待购提醒消息、创建待购工单、待购工单失效处理
            dealOrderAndMessage(recomId, prescriptionInstanceRelation);
        } finally {
            if (Boolean.TRUE.equals(redisTemplate.hasKey(lockKey))) {
                redisTemplate.delete(lockKey);
            }
        }
    }

    private void dealOrderAndMessage(Long recomId, PrescriptionInstanceRelation prescriptionInstanceRelation) {
        //处方1h,23h未购提醒消息
        sendNotPurchasedMessage(recomId, prescriptionInstanceRelation);
        RecomStatusJudgeMqMsg mqMsg = RecomStatusJudgeMqMsg.builder()
                .recomId(recomId)
                .recomSerialNumber(prescriptionInstanceRelation.getInstanceSn())
                .doctorId(prescriptionInstanceRelation.getDoctorId())
                .patientId(prescriptionInstanceRelation.getPatientId())
                .build();
        //15m延迟消息 待购工单创建事件
        mqMessageHandler.sendSelfDefineDelayMsg(recom1hStatusJudgeTopic, null, recom1hStatusJudgeDelaySeconds, mqMsg);
        log.info("生成待购工单创建事件发送mq消息 RecomStatusJudgeMqMsg:{}", mqMsg);
        //72h延迟消息-待购工单失效事件
        mqMessageHandler.sendSelfDefineDelayMsg(recom24hStatusJudgeTopic, null, recom72hStatusJudgeDelaySeconds, mqMsg);
        log.info("72h延迟消息,待购工单失效事件发送mq消息 RecomStatusJudgeMqMsg:{}", mqMsg);
        redisTemplate.opsForValue().set("CACH_PARENT_PRESCRIPTION:" + prescriptionInstanceRelation.getInstanceSn(), prescriptionInstanceRelation.getInstanceSn());
    }

    /**
     * 推送待购消息
     * - 推送时间：治疗方案生成、超过1小时未购买、超过23小时未购买
     * - 触犯范围：所有治疗方案
     *
     * @param recomId
     * @param prescriptionInstanceRelation
     */
    private void sendNotPurchasedMessage(Long recomId, PrescriptionInstanceRelation prescriptionInstanceRelation) {
        mqMessageHandler.sendSelfDefineDelayMsg(recom23hNoBuyTopic, null, 120, new ConsultMqMsg(recomId, prescriptionInstanceRelation.getInstanceSn(), prescriptionInstanceRelation.getInstanceType()));

/*        //新收入新版本
        if (newVersion) {
            mqMessageHandler.sendDelyMsg(recom23hNoBuyTopic, null, recom1hNoBuy, new ConsultMqMsg(recomId, prescriptionInstanceRelation.getInstanceSn(), prescriptionInstanceRelation.getInstanceType()));
            mqMessageHandler.sendSelfDefineDelayMsg(recom23hNoBuyTopic, null, notPurchasedSecond, new ConsultMqMsg(recomId, prescriptionInstanceRelation.getInstanceSn(), prescriptionInstanceRelation.getInstanceType()));
        } else {
            mqMessageHandler.sendDelyMsg(recom23hNoBuyTopic, null, recom1hNoBuy, new ConsultMqMsg(recomId, prescriptionInstanceRelation.getInstanceSn(), prescriptionInstanceRelation.getInstanceType()));
            mqMessageHandler.sendDelyMsg(recom23hNoBuyTopic, null, recom23hNoBuy, new ConsultMqMsg(recomId, prescriptionInstanceRelation.getInstanceSn(), prescriptionInstanceRelation.getInstanceType()));
        }*/
    }

    @Deprecated
    public void sendWorkOrderEvent(Long recomId) {
        MedicationRecomBO recomVO = recomService.getRecomVO(recomId);
        //1h延迟消息，判断处方状态，是否发送生成销售待购工单事件
        RecomStatusJudgeMqMsg mqMsg = RecomStatusJudgeMqMsg.builder()
                .recomId(recomId)
                .recomSerialNumber(recomVO.getSerialNumber())
                .doctorId(recomVO.getDoctorId())
                .patientId(recomVO.getPatientId())
                .build();
        // BD 工单生成MQ 5.3后不再判断处方的购买状态,之前在event-center 判断的处方购买状态的逻辑删除 ***  0621 重新启用 延迟逻辑
        mqMessageHandler.sendSelfDefineDelayMsg(recom1hStatusJudgeTopic, null, recom1hStatusJudgeDelaySeconds, mqMsg);
        log.info("生成销售待购工单事件发送mq消息 RecomStatusJudgeMqMsg:{}", mqMsg);
        //72h延迟消息，判断处方状态，是否发送失效工单事件
        mqMessageHandler.sendSelfDefineDelayMsg(recom24hStatusJudgeTopic, null, recom72hStatusJudgeDelaySeconds, mqMsg);
        log.info("72h延迟消息，医助服务判断处方是否被购买，失效处方事件发送mq消息 RecomStatusJudgeMqMsg:{}", mqMsg);
    }

    /**
     * 同步处方待审核信息
     *
     * @param recom
     * @throws BusinessException
     */
    public void syncRecomAudit(MedicationRecom recom, DrMedicationRecomInfo recomInfo, Boolean noNeedAudit, String msgId, Boolean isAutoRequire) throws BusinessException {

        //发送其他处方实例(全部发送完再发送消息)
        String parentSn = sendOtherPreInstanceAuditMsg(recom, recomInfo);

        if (!BooleanUtil.isTrue(noNeedAudit)) {
            //新收入模式-联合处方价格计算
            chineseMedicinePrescriptionService.calculationChineseSkuPrice(parentSn);

            recomUtil.updateAmrRelationPreSendState(recom.getSerialNumber(), recom.getPatientId());
        }

        Long recommendId = recom.getId();
        // 自动审核(默认通过)
        RecomAuditLog auditLog = recomAuditLogDao.findByRecomId(recommendId);
        log.info("中医处方自动审核异步发送recommendId:{}, auditLog:{}", recommendId, auditLog);
        Date now = DateUtil.getCurrentDate();
        auditLog.setStatus(RecomAuditLog.AUDIT_STATUS_PASS);
        auditLog.setChangedAt(now);
        auditLog.setAuditTime(now);
        // 自动药师电子签名
        RecomEsignPharmacist pharmacistUser = this.esignAutoForPharmacist(recommendId, recom.getAgencyId(), recom.getRecomType());
        if (pharmacistUser != null) {
            log.info("中医处方自动审核药师,pharmacistUser:{}", JSONObject.toJSONString(pharmacistUser));
            auditLog.setPharmacistName(pharmacistUser.getName());
            auditLog.setPharmacistId(pharmacistUser.getPharmacistId());
            auditLog.setChangedBy(pharmacistUser.getName());
            medicationRecomInfoDao.updateRecomInfoPharmacist(recommendId, pharmacistUser.getName());
        }

        if (PatientUtils.checkPatientIdExist(recom.getPatientId())) {
//            recomNotBuyRemind(recommendId);
            addToCart(recom);
            recomAuditLogDao.update(auditLog);
            recomUseNumAccumulation(recom);
            validateAndSendSuggestJoinGroupSystemMsg(recom);
        }

        MsgVO msgVO = null;

        // 联合处方不发送消息(一个父处方下多个处方实例)
        if (!BooleanUtil.isTrue(noNeedAudit) && PatientUtils.checkPatientIdExist(recom.getPatientId())) {
            msgVO = sendChinesePreInstanceImMessage(recom, recomInfo, false, msgId, isAutoRequire);
            //联合开方只保存一条病历
            List<DrMedicationRecomDiagnosis> diagnosis = recomDiagnosisService.listByPresIdAndType(recom.getId(), PrescriptionConstant.PRES_ONLINE);
            recomCreaterService.relationMedicalRecord(recom, diagnosis);
            //注册ai场景
            aiAgentUtil.savePreWaitBuyAiScene(recom.getUcPatientId(), recom.getUcDoctorId(), parentSn);
        }

        log.info("中药审核结束 recomId:{},commonResponse:{}", recommendId, JSONUtil.toJsonStr(msgVO));

        if (ObjectUtil.isNotNull(msgVO) && ObjectUtil.equal(msgVO.getMsgType(), MsgTypeEnum.PRESCRIPTION_INSTANCE.getBusinessType())) {
            //记录日志
            logService.pushMedicationRecomLog(recom);
        }

        //处方实例关联表发送状态修改
        Pair<PrescriptionInstanceRelation, PrescriptionInstanceRelation> instanceRelationPair = instanceRelationService.updateSendStateByInstanceSn(recom.getSerialNumber());

        // 开启医患的全病程周期
        recomCreaterService.startDiseaseCourseCycle(recom, instanceRelationPair);

        // 有效扫码审核
        sendEffectiveScanAuditMQ(recom);

        // 新五项数据有效扫描判定
        sendNewDataEffectiveScanMQ(recom);
    }

    public void addToCart(MedicationRecom recom) throws BusinessException {
        log.info("发送处方添加购物车,recomId:{}", recom.getId());
        //设置诊费
        try {
            setTreatmentServiceFeeSettingLog(recom);
        } catch (Exception e) {
            log.error("添加购物车异常", e);
        }
        Long doctorId = recom.getDoctorId();
        Long patientId = recom.getPatientId();
        Long recomId = recom.getId();
        //添加到购物车
        AddCartRecomVO addCartRecomVO = new AddCartRecomVO();
        addCartRecomVO.setId(recomId);
        addCartRecomVO.setDoctorId(doctorId);
        addCartRecomVO.setPatientId(patientId);
        addCartRecomVO.setAgencyId(recom.getAgencyId());
        PrescriptionInstanceRelation prescriptionInstanceRelation = instanceRelationService.queryByInstanceId(recomId);
        if (null != prescriptionInstanceRelation && 1 == prescriptionInstanceRelation.getInstanceBusinessType()) {
            recom.setRecomType(AddCartRecomVO.AGREEMENT_PRESCRIPTION);
        }
        if (Objects.equals(AddCartRecomVO.CHINESE_TYPE, recom.getRecomType()) || Objects.equals(AddCartRecomVO.AGREEMENT_PRESCRIPTION, recom.getRecomType())) {
            if (null != prescriptionInstanceRelation && 1 == prescriptionInstanceRelation.getInstanceBusinessType()) {
                addCartRecomVO.setType(AddCartRecomVO.AGREEMENT_PRESCRIPTION);
                mallPrescriptionHandler.sendAddCartMsg(recom, AddCartRecomVO.AGREEMENT_PRESCRIPTION);
            } else {
                addCartRecomVO.setType(recom.getRecomType());
                mallPrescriptionHandler.sendAddCartMsg(recom, recom.getRecomType());
            }
            // 中药房 添加中药到购物车改为使用商城接口
            log.info("-------------添加中药处方到购物车--------------------recomId:{}, patientId:{}", recomId, patientId);
        } else if (Objects.equals(AddCartRecomVO.WEST_TYPE, recom.getRecomType())) {
            mallPrescriptionHandler.sendAddCartMsg(recom, recom.getRecomType());
            log.info("----西药处方添加到商城购物车----recomId:{}, patientId:{}", recom.getId(), recom.getPatientId());
        }
    }

    /**
     * 同步添加购物车
     *
     * @param recom
     * @throws BusinessException
     */
    public void addToCartSync(MedicationRecom recom) throws BusinessException {
        log.info("发送处方添加购物车,recomId:{}", recom.getId());
        //设置诊费
        try {
            setTreatmentServiceFeeSettingLog(recom);
        } catch (Exception e) {
            log.error("添加购物车异常", e);
        }
        Long doctorId = recom.getDoctorId();
        Long patientId = recom.getPatientId();
        Long recomId = recom.getId();
        //添加到购物车
        AddCartRecomVO addCartRecomVO = new AddCartRecomVO();
        addCartRecomVO.setId(recomId);
        addCartRecomVO.setDoctorId(doctorId);
        addCartRecomVO.setPatientId(patientId);
        addCartRecomVO.setAgencyId(recom.getAgencyId());
        PrescriptionInstanceRelation prescriptionInstanceRelation = instanceRelationService.queryByInstanceId(recomId);
        if (null != prescriptionInstanceRelation && 1 == prescriptionInstanceRelation.getInstanceBusinessType()) {
            recom.setRecomType(AddCartRecomVO.AGREEMENT_PRESCRIPTION);
        }
        if (Objects.equals(AddCartRecomVO.CHINESE_TYPE, recom.getRecomType()) || Objects.equals(AddCartRecomVO.AGREEMENT_PRESCRIPTION, recom.getRecomType())) {
            if (null != prescriptionInstanceRelation && 1 == prescriptionInstanceRelation.getInstanceBusinessType()) {
                addCartRecomVO.setType(AddCartRecomVO.AGREEMENT_PRESCRIPTION);
                mallPrescriptionHandler.sendAddCartSync(recom, AddCartRecomVO.AGREEMENT_PRESCRIPTION);
            } else {
                addCartRecomVO.setType(recom.getRecomType());
                mallPrescriptionHandler.sendAddCartSync(recom, recom.getRecomType());
            }
            // 中药房 添加中药到购物车改为使用商城接口
            log.info("-------------添加中药处方到购物车--------------------recomId:{}, patientId:{}", recomId, patientId);
        } else if (Objects.equals(AddCartRecomVO.WEST_TYPE, recom.getRecomType())) {
            mallPrescriptionHandler.sendAddCartSync(recom, recom.getRecomType());
            log.info("----西药处方添加到商城购物车----recomId:{}, patientId:{}", recom.getId(), recom.getPatientId());
        }
    }


    public void setTreatmentServiceFeeSettingLog(MedicationRecom recom) {
        Assert.isTrue(Objects.nonNull(recom) && Objects.nonNull(recom.getId()), () -> new com.drstrong.health.common.exception.BusinessException("处方实例不得为空"));
        TreatmentServiceFeeSettingLogRequest request = new TreatmentServiceFeeSettingLogRequest();
        request.setRecommendId(recom.getId());
        List<TreatmentServiceFeeSettingLogResponse> feeSettingLogResponseList = cureFeignPlus.queryTreatmentServiceFeeSettingLogs(request);
        if (CollectionUtils.isEmpty(feeSettingLogResponseList) || Objects.isNull(feeSettingLogResponseList.get(0))) {
            return;
        }
        TreatmentServiceFeeSettingLogResponse response = feeSettingLogResponseList.get(0);
        VirtualGoodsDTO virtualGoodsDTO = new VirtualGoodsDTO();
        virtualGoodsDTO.setSkuId(response.getSkuId());
        virtualGoodsDTO.setSkuCode(response.getSkuCode());
        virtualGoodsDTO.setQuantity(Math.toIntExact(response.getSettingValue()));
        virtualGoodsDTO.setProductType(ProductTypeEnum.VIRTUAL_GOODS.getCode());
        recom.setVirtualGoodsDTO(virtualGoodsDTO);
    }

    /**
     * 中药处方消息
     *
     * @param recom
     * @param pharmacistAudit
     * @return
     */
    @Deprecated
    public MsgVO chineseRecomImMessage(MedicationRecom recom, DrMedicationRecomInfo recomInfo, boolean pharmacistAudit) {
        log.info("发送中药IM消息卡片,pharmacistAudit:{}, recomId:{}", pharmacistAudit, recom.getId());
        //处方实例关联信息，协定方不推送药品、同时会有中西医诊断
        PrescriptionInstanceInfoVO info = instanceRelationService.queryInstanceInfoByInstanceId(recom.getId());
        //诊断信息
        String diagnosis = joinDiagnosisNames(info.getChineseDiagnosis());
        String westernDiagnosis = joinDiagnosisNames(info.getWesternDiagnosis());
        //中药药品信息
        List<RecommandDrugChineseItem> chineseItems = new ArrayList<>();
        if (ObjectUtil.isNotNull(info)) {
            if (ObjectUtil.notEqual(info.getPrescriptionBusinessType(), PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
                List<MedicineDetail> medicineDetails = JSONObject.parseArray(recom.getMedicineDetail(), MedicineDetail.class);
                medicineDetails.forEach(r -> {
                    RecommandDrugChineseItem recommandDrugChineseItem = new RecommandDrugChineseItem();
                    recommandDrugChineseItem.setId(r.getId());
                    recommandDrugChineseItem.setName(r.getName());
                    recommandDrugChineseItem.setGram(r.getDecoctionGram());
                    recommandDrugChineseItem.setPrice(r.getPrice());
                    chineseItems.add(recommandDrugChineseItem);
                });
            }
        }
        //构建中药消息体
        CustomMessagePatientDoctorDTO messagePatientDoctorDTO = new CustomMessagePatientDoctorDTO();
        messagePatientDoctorDTO.setChatType((ChartTypeEnum.CHAT_GROUPS.getValue()));
        messagePatientDoctorDTO.setFrom(recom.getUcDoctorId().toString());
        messagePatientDoctorDTO.setFromType(UserTypeEnum.DOCTOR);
        messagePatientDoctorDTO.setPatientId(recom.getUcPatientId());
        messagePatientDoctorDTO.setDoctorId(recom.getUcDoctorId());
        String chineseItemsJson = JSONArray.parseArray(JSON.toJSONString(chineseItems)).toString();
        if (pharmacistAudit) {
            messagePatientDoctorDTO.setMsgType(MsgTypeEnum.CHINESE_RECOMMEND_WAIT_AUTID.getBusinessType());
        } else {
            messagePatientDoctorDTO.setMsgType(MsgTypeEnum.CHINESE_RECOMMEND.getBusinessType());
        }
        Map<Integer, String> chineseDefaultImageMap = productBussinessRemoteApi.getDictByType(DictTypeEnum.CHINESE_SHOW_IMAGE_DICT.getCode()).getData().stream().collect(Collectors.toMap(s -> Integer.valueOf(s.getDictCode()), DictDTO -> DictDTO.getDictValue()));
        List<String> agreementPulvisPrescriptionSnList = productBussinessRemoteApi.getAgreementPulvisPrescriptionSnList().getData();
        RecommandDrugChinese recommandDrugChinese = RecommandDrugChinese.builder()
                .recommandId(recom.getId())
                .requireId(recom.getRequireId())
                .recommandStatus(pharmacistAudit ? DrMedicationRecomInfo.CHECKING_STATUS_IN : DrMedicationRecomInfo.CHECKING_STATUS_PASS)
                .showPublicFee(recomInfo.getShowPublicFee())
                .items(chineseItemsJson)
                .summation(recom.getSummation())
                .taboo(recom.getTaboo())
                .usage(recom.getUsageDosage())
                .advice(recom.getAdvice())
                .prescriptionAmount(String.valueOf(NumberUtil.toBigDecimal(recom.getPrescriptionAmount()).divide(NumberUtil.toBigDecimal(100))))
                .invalid(recom.getInvalid())
                .diagnosis(diagnosis)
                .westernDiagnosis(westernDiagnosis)
                .prescriptionBusinessType(ObjectUtil.isNotNull(info) ? info.getPrescriptionBusinessType() : null)
                .relationPrescriptionName(ObjectUtil.isNotNull(info) ? info.getPrescriptionName() : StrUtil.EMPTY)
                .patientName(recomInfo.getPatientName())
                .patientGender(recomInfo.getPatientGender())
                .patientAge(recomInfo.getPatientAge())
                .buyFlag(0)
                .patientAgeUnit(recomInfo.getPatientAgeUnit())
                .build();
        if (CollectionUtils.isNotEmpty(agreementPulvisPrescriptionSnList) && ObjectUtil.isNotNull(info) && agreementPulvisPrescriptionSnList.contains(info.getPrescriptionSn())) {
            recommandDrugChinese.setChineseDefaultImage(chineseDefaultImageMap.get(3));
        } else {
            recommandDrugChinese.setChineseDefaultImage(chineseDefaultImageMap.get(recom.getDosageType()));
        }

        if (!pharmacistAudit) {
            // 中药处方或者协定方审核通过 处理新增复诊预约卡片消息
            this.doSaveReserveInfoAndBuildRecommendDrugChinese(recom, recommandDrugChinese);

            // 发送mq处理处方开方埋点
            recomUtil.sendRecommendEventTrace(recom.getId());

            // 处理用药周期相关  @Since 2025-3-17 心身临观
            handleOnlineMedicationCyclePlan(recom, info.getPrescriptionBusinessType());

            // 补充诊疗记录工单 自动完成条件：上传补充诊疗记录、开方
            log.info("补充诊疗记录工单 自动完成条件：上传补充诊疗记录、开方 recom={}", recom);
            this.handleSendSupplementMedicalRecordInvalidEventMqMsg(recom);
        }

        String jsonStr = JSONObject.toJSONString(recommandDrugChinese);
        Map paramMap = JSONObject.parseObject(jsonStr);
        messagePatientDoctorDTO.setData(paramMap);
        log.info("IM消息发送中药处方,param:{}", JSONObject.toJSONString(messagePatientDoctorDTO));
        CommonResponse<MsgVO> response = imServiceApi.sendCustomMessageWithPatientDoctor(messagePatientDoctorDTO);
        MsgVO msgVO = response.getData();
        msgVO.setMsgType(messagePatientDoctorDTO.getMsgType());
        if (!pharmacistAudit && recommandDrugChinese.getReserveState() != null) {
            // 当为审核通过的场景时，且为待患者确认时  发送待患者确认系统消息
            if (CureReserveConstant.RESERVE_STATE_PATIENT.equals(recommandDrugChinese.getReserveState())) {
                sendCustomMessagePatientToConfirm(recom);
            }
        }
        return msgVO;
    }

    public void sendCustomMessagePatientToConfirm(MedicationRecom recom) {
        try {
            log.info("sendCustomMessagePatientToConfirm 发送系统消息 等待患者确认复诊日期 recomId={}", recom.getId());
            System50Msg system50Msg = new System50Msg();
            system50Msg.setToPatient(ConfigUtil.getString("msg.reversed-patient-to-confirm.patient"));
            system50Msg.setToDoctor(ConfigUtil.getString("msg.reversed-patient-to-confirm.doctor"));
            system50Msg.setToBd(ConfigUtil.getString("msg.reversed-patient-to-confirm.bd"));
            system50Msg.setToDa(ConfigUtil.getString("msg.reversed-patient-to-confirm.da"));
            system50Msg.setExt(recom.getId().toString());
//            imMessageHandler.sendMessageWithDoctorIdAndPatientId(null, null, recom.getUcDoctorId(), recom.getUcPatientId()
//                    , MsgTypeEnum.RESERVED_PATIENT_TO_CONFIRM.getBusinessType(), system50Msg);
            //获取群成员
            PatientGroupChatIdDTO patientGroupChatIdByGroupType = imMessageHandler.getPatientGroupChatIdByGroupType(recom.getUcPatientId(), recom.getUcDoctorId(), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
            if (Objects.isNull(patientGroupChatIdByGroupType) || StringUtils.isEmpty(patientGroupChatIdByGroupType.getGroupId())) {
                log.error("sendCustomMessagePatientToConfirm-groupId不存在");
                return;
            }
            //获取三方群
            String groupId = patientGroupChatIdByGroupType.getGroupId();
            List<String> groupMember = getGroupMember(groupId);
            if (CollectionUtil.isEmpty(groupMember)) {
                log.error("sendCustomMessagePatientToConfirm-groupMember不存在");
                return;
            }
            //发送定向消息-医生不可见
            imMessageHandler.sendDirectedMessage(builidDirectedMessageDto(system50Msg, groupId, groupMember));
        } catch (Exception e) {
            log.error("sendCustomMessagePatientToConfirm 发送系统消息 等待患者确认复诊日期异常 recomId={}", recom.getId(), e);
        }

    }

    private DirectedMessageDTO builidDirectedMessageDto(System50Msg system50Msg, String groupId, List<String> groupMember) {
        DirectedMessageDTO directedMessageDTO = new DirectedMessageDTO();
        directedMessageDTO.setFrom("admin");
        Map<String, Object> dataMap = BeanUtil.beanToMap(system50Msg);
        Map<String, Object> settingBodyMap = buildSettingBodyMap();
        dataMap.putAll(settingBodyMap);
        directedMessageDTO.setData(dataMap);
        directedMessageDTO.setMsgType(MsgTypeEnum.RESERVED_PATIENT_TO_CONFIRM.getBusinessType());
        directedMessageDTO.setTo(groupId);
        directedMessageDTO.setUsers(groupMember);
        directedMessageDTO.setImVisibleSetting(recommendCommonConfig.getGeneratePrescriptionVisibleSetting());
        directedMessageDTO.setImRedDotReminderSetting(recommendCommonConfig.getGeneratePrescriptionRedDotReminderSetting());
        return directedMessageDTO;
    }

    public List<String> getGroupMember(String groupId) {
        GroupMemberVO groupMembers = imMessageHandler.getGroupMembers(groupId);
        if (Objects.isNull(groupMembers)) {
            throw new com.drstrong.health.common.exception.BusinessException("获取群成员异常");
        }
        List<String> users = new ArrayList<>();
        GroupMemberInfoVO patientInfo = groupMembers.getPatientInfo();
        GroupMemberInfoVO assistantInfo = groupMembers.getAssistantInfo();
        List<GroupMemberInfoVO> doctorAssistantInfos = groupMembers.getDoctorAssistantInfos();
        if (Objects.nonNull(patientInfo)) {
            users.add(patientInfo.getUserId());
        }
        if (Objects.nonNull(assistantInfo)) {
            users.add(assistantInfo.getUserId());
        }
        if (CollectionUtil.isNotEmpty(doctorAssistantInfos)) {
            doctorAssistantInfos.forEach(doctorAssistant -> {
                users.add(doctorAssistant.getUserId());
            });
        }
        return users;
    }

    private String joinDiagnosisNames(List<DiagnosisVO> diagnosisList) {
        return CollUtil.isNotEmpty(diagnosisList) ?
                StringUtils.join(diagnosisList.stream().map(DiagnosisVO::getName).collect(Collectors.toList()), ",") : StrUtil.EMPTY;
    }

    public void addRecomAudit(MedicationRecom recom, DrMedicationRecomInfo recomInfo) throws BusinessException {
        CrmRecomSettingVO settingVO = recomSettingFunc.getSetting();
        RecomAuditLog auditLog = new RecomAuditLog();
        Date now = DateUtil.getCurrentDate();
        auditLog.setRecomId(recom.getId());
        auditLog.setSerialNumber(recom.getSerialNumber());
        auditLog.setStatus(RecomAuditLog.AUDIT_STATUS_PENDING);
        auditLog.setAuditType(settingVO.getAudit());
        auditLog.setDoctorId(recomInfo.getDoctorId());
        auditLog.setDoctorName(recomInfo.getDoctorName());
        auditLog.setPatientId(recomInfo.getPatientId());
        auditLog.setPatientName(recomInfo.getPatientName());
        auditLog.setCreatedAt(now);
        auditLog.setAuditTime(now);
        auditLog.setCreatedBy("system");
        recomAuditLogDao.save(auditLog);
    }

    //推荐方、常用方使用次数，审核通过累加
    public void recomUseNumAccumulation(MedicationRecom recom) {
        //处方数量+1
        Integer source = recom.getPrescriptionSource();
        log.info("--------------进行处方数量加一---------------------");
        if (source != null && (source == MedicationRecom.RECOM_SOURCE_RECOMMEND || source == MedicationRecom.RECOM_SOURCE_MAX_SUGGEST_REGISTER)) {
            //推荐方数量加一,新增字段, 前期先加非空判断
            if (recom.getRecomSource() == MedicationRecom.RECOM_SOURCE_COMMON) {
                //来源是推荐方，入口是常用方，常用方开具次数+1
                drCommonPrescriptionMapper.addFrequency(recom.getPrescriptionId());
                log.info("常用方{}数量+1", recom.getOriginRecom());
            } else if (recom.getOriginRecom() != null) {
                prescriptionRecommendMapper.addFrequency(recom.getOriginRecom());
                log.info("推荐方{}数量+1", recom.getOriginRecom());
            }
        } else if (source != null && source == MedicationRecom.RECOM_SOURCE_COMMON) {
            //常用方数量加一,新增字段, 前期先加非空判断
            if (recom.getOriginRecom() != null && Objects.equals(MedicationRecom.RECOM_TYPE_WESTERN, recom.getRecomType())) {
                drCommonPrescriptionMapper.addFrequency(recom.getOriginRecom());
                log.info("西药常用方recomId:{},getOriginRecom:{}数量+1", recom.getOriginRecom());
            } else if (recom.getOriginRecom() != null && Objects.equals(MedicationRecom.RECOM_TYPE_CHINESE, recom.getRecomType())) {
                drCommonPrescriptionMapper.addChineseFrequency(recom.getOriginRecom());
                log.info("中药常用方recomId:{},getOriginRecom:{}数量+1", recom.getId(), recom.getOriginRecom());
            }
        }
    }

    /**
     * 记录快照信息
     *
     * @param category 业务类型：1 处方 2 订单 3 线下处方开方时快照  4 线下处方结算时  5 线上处方结算时
     * @param doctorId
     * @param orderSn
     * @param orderId
     */
    public void pushRecomDept(Integer category, Long doctorId, String orderSn, Long orderId) {
        // 记录处方快照  category 业务类型：1 处方 2 订单 3 线下处方开方时快照  4 线下处方结算时  5 线上处方结算时
        String message = "{ \"category\":" + category +
                " , \"doctorId\": " + doctorId +
                " , \"orderSn\": \"" + orderSn +
                " \", \"orderId\": " + orderId +
                "}";
        b2cFeignClient.pushRecomDept(message);
    }

    public static String getDrSignContractNo(Long doctorId, Long recomId) {
        return SIGN_FILENAME_PRE + "-" + Constants.USER_TYPE_DR + "_" + doctorId + "_" + recomId;
    }

    public void recomSignWarningMsg(Long doctorId, Long recomId) {
        //mq 20分钟后重试补签
        ConsultMqMsg consultMqMsg = ConsultMqMsg.builder().recomId(recomId).build();
        mqMessageHandler.sendDelyMsg(recomSignRetry, null, MqDelayLevelEnum._20_MINUTE.getDelayLevel(), consultMqMsg);
        String warnContent = MessageFormat.format(env + "环境：处方电子签名异常,处方id={0}, 处方三方合同编码={1}", String.valueOf(recomId), getDrSignContractNo(doctorId, recomId));
        QiWeiMessageUtil.send(Collections.emptyList(), warnContent);
    }

    //系统处理相关工单
    public void handelWorkOrder(MedicationRecom recom, Integer workOrderType) {
        HandleWorkOrderMqMsg workOrderMqMsg = HandleWorkOrderMqMsg.builder()
                .recomId(recom.getId())
                .recomType(recom.getRecomType())
                .serialNumber(recom.getSerialNumber())
                .patientId(recom.getPatientId())
                .ucPatientId(recom.getUcPatientId())
                .ucDoctorId(recom.getUcDoctorId())
                .doctorId(recom.getDoctorId())
                .ucDoctorId(recom.getUcDoctorId())
                .workOrderType(workOrderType)
                .build();
        mqMessageHandler.sendMsg(handleWorkOrderTopic, handleWorkOrderTag, workOrderMqMsg);
    }

    /**
     * @title 复诊预约优化二期
     * @description 如果是西药处方，发送MQ
     * @author liping
     * @create 2023/9/9
     * @version 1.0
     * @param[1] recom
     */
    public void validateAndSendSuggestJoinGroupSystemMsg(MedicationRecom recom) {
        log.info("开方发送复诊预约mq,serialNumber:{}", recom.getSerialNumber());
        if (Objects.equals(recom.getRecomType(), RecomTypeEnum.RECOM_TYPE_WESTERN.getValue())) {
            SuggestJoinGroupMqMsg suggestJoinGroupMqMsg = SuggestJoinGroupMqMsg.builder()
                    .recomId(recom.getId())
                    .ucDoctorId(recom.getUcDoctorId())
                    .ucPatientId(recom.getUcPatientId())
                    .build();
            mqMessageHandler.sendSelfDefineDelayMsg(validateAndSendSuggestJoinGroupMsgTopic, null, validateAndSendSuggestJoinGroupMsgDelaySeconds, suggestJoinGroupMqMsg);
        }
    }


    public void sendEffectivenessCompleteMqMsg(List<PatientMedicationSchedule> scheduleList) {
        try {
            log.info("sendEffectivenessCompleteMqMsg :{}", JSONObject.toJSONString(scheduleList));
            if (CollectionUtil.isEmpty(scheduleList)) {
                return;
            }
            for (PatientMedicationSchedule schedule : scheduleList) {
                EffectivenessCompleteMqMsg mqMsg = new EffectivenessCompleteMqMsg();
                mqMsg.setPatientMedicationScheduleId(String.valueOf(schedule.getId()));
                mqMsg.setRecommendSerialNumber(schedule.getSerialNumber());
                mqMsg.setPrescriptionId(schedule.getPrescriptionId());
                mqMsg.setUcDoctorId(schedule.getUcDoctorId());
                mqMsg.setDoctorId(schedule.getDoctorId());
                mqMsg.setUcPatientId(schedule.getUcPatientId());
                mqMsg.setPatientId(schedule.getPatientId());
                mqMessageHandler.sendMsg(workOrderEventTopic, effectivenessCompleteTag, mqMsg);
            }
        } catch (Exception e) {
            log.error("sendEffectivenessCompleteMqMsg error:{}", e.getMessage());
        }
    }

    public void sendEffectivenessInvalidMqMsg(List<PatientMedicationSchedule> scheduleList) {
        try {
            log.info("sendEffectivenessInvalidMqMsg :{}", JSONObject.toJSONString(scheduleList));
            if (CollectionUtil.isEmpty(scheduleList)) {
                return;
            }
            for (PatientMedicationSchedule schedule : scheduleList) {
                if (!Arrays.asList(PrescriptionTypeEnum.CHINESE_PRESCRIPTION_TYPE.getCode(), PrescriptionTypeEnum.WESTERN_PRESCRIPTION_TYPE.getCode()).contains(schedule.getPrescriptionType())) {
                    continue;
                }
                EffectivenessInvalidMqMsg mqMsg = new EffectivenessInvalidMqMsg();
                mqMsg.setPatientMedicationScheduleId(String.valueOf(schedule.getId()));
                mqMsg.setRecommendSerialNumber(schedule.getSerialNumber());
                mqMsg.setPrescriptionId(schedule.getPrescriptionId());
                mqMsg.setUcDoctorId(schedule.getUcDoctorId());
                mqMsg.setDoctorId(schedule.getDoctorId());
                mqMsg.setUcPatientId(schedule.getUcPatientId());
                mqMsg.setPatientId(schedule.getPatientId());
                mqMessageHandler.sendMsg(workOrderEventTopic, effectivenessInvalidTag, mqMsg);
            }
        } catch (Exception e) {
            log.error("sendEffectivenessInvalidMqMsg error:{}", e.getMessage());
        }
    }


    public void addPlanEndTimeForRecommend(AddPlanEndTimeForRecommendRequest request) {
        Assert.isTrue(
                CollectionUtils.isNotEmpty(request.getRecommendSerialNumberList())
                        &&
                        Objects.nonNull(request.getPlanEndDate()), () -> new com.drstrong.health.common.exception.BusinessException("参数异常")
        );
        Assert.isTrue(
                checkPlanEndTimeForRecommend(request).getSuccess(), () -> new com.drstrong.health.common.exception.BusinessException("当前已经存在复诊提醒时间了")
        );
        LambdaQueryWrapper<MedicationRecom> queryWrapper = new LambdaQueryWrapper<MedicationRecom>();
        queryWrapper
                .in(Objects.nonNull(request.getRecommendSerialNumberList()), MedicationRecom::getSerialNumber, request.getRecommendSerialNumberList())
                .orderByDesc(MedicationRecom::getId);
        List<MedicationRecom> medicationRecomList = medicationRecomService.list(queryWrapper);
        if (CollectionUtils.isEmpty(medicationRecomList)) return;
        for (MedicationRecom medicationRecom : medicationRecomList) {
            addPlanEndTimeForRecommend(request, medicationRecom);
            medicationRecom.setPlanEndDate(request.getPlanEndDate());
        }
        sendRecommendPlanEndTimeMsg(medicationRecomList.get(0));
    }

    public CheckPlanEndTimeForRecommendResponse checkPlanEndTimeForRecommend(AddPlanEndTimeForRecommendRequest request) {
        Assert.isTrue(
                CollectionUtils.isNotEmpty(request.getRecommendSerialNumberList())
        );
        LambdaQueryWrapper<MedicationRecom> queryWrapper = new LambdaQueryWrapper<MedicationRecom>();
        queryWrapper
                .in(Objects.nonNull(request.getRecommendSerialNumberList()), MedicationRecom::getSerialNumber, request.getRecommendSerialNumberList())
                .orderByDesc(MedicationRecom::getId);
        List<MedicationRecom> medicationRecomList = medicationRecomService.list(queryWrapper);
        if (CollectionUtils.isEmpty(medicationRecomList))
            return new CheckPlanEndTimeForRecommendResponse(Boolean.FALSE, "找不到处方");
        for (MedicationRecom medicationRecom : medicationRecomList) {
            if (Objects.nonNull(medicationRecom.getPlanEndDate())) {
                return new CheckPlanEndTimeForRecommendResponse(Boolean.FALSE, "已设置");
            }
            LambdaQueryWrapper<PatientMedicationSchedule> patientMedicationScheduleLambdaQueryWrapper = new LambdaQueryWrapper<PatientMedicationSchedule>();
            patientMedicationScheduleLambdaQueryWrapper
                    .eq(Objects.nonNull(medicationRecom.getSerialNumber()), PatientMedicationSchedule::getSerialNumber, medicationRecom.getSerialNumber())
                    .orderByDesc(PatientMedicationSchedule::getId).last("LIMIT 1");
            PatientMedicationSchedule patientMedicationSchedule = patientMedicationScheduleMapper.selectOne(patientMedicationScheduleLambdaQueryWrapper);
            if (Objects.nonNull(patientMedicationSchedule)) {
                return new CheckPlanEndTimeForRecommendResponse(Boolean.FALSE, "药品已签收，无法手动修改");
            }
        }
        return new CheckPlanEndTimeForRecommendResponse(Boolean.TRUE, "");
    }

    public void addPlanEndTimeForRecommend(AddPlanEndTimeForRecommendRequest request, MedicationRecom medicationRecom) {
        if (Objects.isNull(request)) return;
        Assert.isTrue(
                CollectionUtils.isNotEmpty(request.getRecommendSerialNumberList())
                        &&
                        Objects.nonNull(request.getPlanEndDate()), () -> new com.drstrong.health.common.exception.BusinessException("参数异常")
        );
        LambdaUpdateWrapper<MedicationRecom> lambdaUpdateWrapper = new LambdaUpdateWrapper<MedicationRecom>();
        lambdaUpdateWrapper.set(MedicationRecom::getPlanEndDate, request.getPlanEndDate())
                .in(Objects.nonNull(request.getRecommendSerialNumberList()), MedicationRecom::getSerialNumber, request.getRecommendSerialNumberList());
        medicationRecomService.update(lambdaUpdateWrapper);
        log.info("设置处方  复诊时间成功！！request:{}", request);
    }

    public PatientGroupChatIdDTO getGroupInfoV2(Long ucPatientId, Long ucDoctorId) {
        CommonResponse<PatientGroupChatIdDTO> response = imServiceApi.getPatientGroupChatId(ucPatientId, ucDoctorId);
        if (response.isSuccess() && response.getData() != null) {
            return response.getData();
        } else {
            return null;
        }
    }

    private void sendRecommendPlanEndTimeMsg(MedicationRecom recom) {
        log.info("发送IM消息 复诊时间成功！！request:{}", recom);
        try {
            String groupId;
            PatientGroupChatIdDTO dto = getGroupInfoV2(recom.getUcDoctorId(), recom.getUcPatientId());
            if (Objects.nonNull(dto)) {
                groupId = dto.getGroupId();
            } else {
                log.info("未查询到群信息：ucDoctorId:{}, ucPatientId:{}", recom.getUcDoctorId(), recom.getUcPatientId());
                return;
            }
            // 发送系统消息
            Map<String, Object> map = new HashMap<>();
            map.put("recommendSerialNumber", recom.getSerialNumber());
            map.put("recommendId", recom.getId());
            map.put("planEndDate", LocalDateTimeUtil.format(recom.getPlanEndDate(), NORM_DATETIME_FORMATTER));
            map.put("planEndDateForDA", LocalDateTimeUtil.format(recom.getPlanEndDate(), NORM_DATE_FORMATTER));
            log.info("发送IM消息，医生设置处方复诊提醒，消息内容={}", map);
            CommonResponse<MsgVO> systemMsgResponse = imServiceApi.sendCustomMessageToGroupByAdmin(groupId, String.valueOf(MsgTypeEnum.RECOMMEND_PLAN_END_TIME_DISEASE.getBusinessType()), map);
            log.info("发送IM消息，医生设置处方复诊提醒，结果={}", systemMsgResponse);
        } catch (Exception e) {
            log.error("发送系统消息异常", e);
        }
    }

    private Integer getMedicationCycle(MedicationRecom medicationRecom) {
        // 获取用药周期
        PresActivityInfoBO presInfo = medicationRecomService.getOnlinePresInfo(medicationRecom.getId());
        return Objects.nonNull(presInfo) && Objects.nonNull(presInfo.getMedicationCycle()) ? presInfo.getMedicationCycle() : 0;
    }

    private Integer getMedicationCycle(List<MedicationRecom> medicationRecomList) {
        Set<Integer> integerSet = new HashSet<>();
        for (MedicationRecom medicationRecom : medicationRecomList) {
            integerSet.add(getMedicationCycle(medicationRecom));
        }
        return integerSet.stream()
                .max(Integer::compareTo)
                .orElse(0);
    }

    public void preSaveReserveInfo(MedicationRecom recom, RevisitRemindInfoBO revisitRemindInfoBO, Long advanceMedicalRecordId, Integer advanceMedicalType) {
        try {
            if (ObjectUtil.isNull(recom) || !PatientUtils.checkPatientIdExist(recom.getPatientId())) {
                log.warn("患者信息不存在,不生成复诊预约,recomId:{}", recom.getId());
                return;
            }
            // 处理复诊预约相关信息  预保存时需要做幂等性处理  一个处方ID只保存一条数据
            log.info("preSaveReserveInfo recomId={}, revisitRemindInfoBO={}, 处方开具（未审核通过），开始处理复诊预约相关内容", recom.getId(), revisitRemindInfoBO);
            if (checkIsNotGenerateReserveWhiteList(recom.getUcDoctorId())) {
                log.info("preSaveReserveInfo ucDoctorId={}, 医生在白名单内，不生成预约单信息", recom.getUcDoctorId());
                return;
            }

            //预约线下加入陪诊列表
            addOfflineAccompany(recom, revisitRemindInfoBO, advanceMedicalRecordId);

            //若为无需复诊则关闭智能体
            if (revisitRemindInfoBO.getNotNeedReserve() != null && revisitRemindInfoBO.getNotNeedReserve()) {
                //无需复诊直接关闭智能体
                aiHandler.doHandleCloseIntelligentUnconfirmedFollowup(recom.getUcDoctorId(), recom.getUcPatientId());
            }

            if (revisitRemindInfoBO == null || revisitRemindInfoBO.getRevisitType() == null
                    || revisitRemindInfoBO.getReserveDate() == null || revisitRemindInfoBO.getReserveDateDetail() == null) {
                log.info("preSaveReserveInfo recomId={}, revisitRemindInfoBO={}, 未上传完整的复诊预约相关参数, 无需生成复诊预约记录", recom.getId(), revisitRemindInfoBO);
                return;
            }
            // 预处理生成复诊预约记录  加上删除状态标识
            CureReserveInfoRequest request = buildCureReserveInfoRequest(recom, revisitRemindInfoBO, advanceMedicalRecordId, advanceMedicalType);
            cureFeignPlus.saveReserve(request);

        } catch (Exception e) {
            log.error("preSaveReserveInfo recomId={}, revisitRemindInfoBO={}, 处方开具（未审核通过）,处理异常", recom.getId(), revisitRemindInfoBO, e);
        }

    }

    /**
     * 不存在待患者确认的预约单则结束智能体
     *
     * @param ucDoctorId
     * @param ucPatientId
     */
    private void dealCloseAiFollowupDateUnConfirm(Long ucDoctorId, Long ucPatientId) {
        CureReserveInfoResponse cureReserveInfoResponse = cureFeignPlus.selectCureRecently(ucPatientId, ucDoctorId);
        if (Objects.isNull(cureReserveInfoResponse)) {
            return;
        }
        if (Objects.equals(cureReserveInfoResponse.getReserveState(), CureReserveConstant.RESERVE_STATE_PATIENT)) {
            log.info("存在待患者确认预约单,不关闭智能体");
            return;
        }
        aiHandler.doHandleCloseIntelligentUnconfirmedFollowup(ucDoctorId, ucPatientId);
    }

    private void addOfflineAccompany(MedicationRecom recom, RevisitRemindInfoBO revisitRemindInfoBO, Long advanceMedicalRecordId) {
        try {
            //开具预病历表示不需要患者确认，直接加入陪诊列表，否则需要在患者确认后加入
            if (Objects.nonNull(revisitRemindInfoBO)) {
                BdAccompanySaveReq bdAccompanySaveReq = new BdAccompanySaveReq();
                bdAccompanySaveReq.setDoctorId(recom.getDoctorId());
                bdAccompanySaveReq.setVisitTime(revisitRemindInfoBO.getReserveDate());
                bdAccompanySaveReq.setPatientUcUserId(recom.getUcPatientId());
                bdAccompanySaveReq.setOperator(recom.getUcDoctorId());
                bdAccompanySaveReq.setRevisitType(revisitRemindInfoBO.getRevisitType());
                bdAccompanySaveReq.setReserveState(Objects.isNull(advanceMedicalRecordId) ? CureReserveConstant.RESERVE_STATE_PATIENT : CureReserveConstant.RESERVE_STATE_TO_CONSULT);
                bdAccompanySaveReq.setNotNeedReserve(revisitRemindInfoBO.getNotNeedReserve());
                assistantFeignPlus.confirmVisitDateAddBdAccompany(bdAccompanySaveReq);
            }
        } catch (Exception e) {
            log.error("预约线下加入陪诊列表失败", e);
        }
    }

    private CureReserveInfoRequest buildCureReserveInfoRequest(MedicationRecom recom, RevisitRemindInfoBO revisitRemindInfoBO, Long advanceMedicalRecordId, Integer advanceMedicalType) {

        if (recom.getUcPatientId() == null) {
            Patient baseInfo = patientFeignClientPlus.getPatient(recom.getPatientId());
            recom.setUcPatientId(baseInfo != null ? baseInfo.getUcUserId() : null);
        }

        PatientProfileCommonVO commonVO = recomUtil.selectAndGetPatientProfileCommonVO(recom.getUcPatientId(),
                recom.getPatientProfileId(), null);

        return new CureReserveInfoRequest()
                .setPatientProfileId(commonVO != null ? commonVO.getPatientProfileId() : null)
                .setModifyReserveDateFlag(revisitRemindInfoBO.getModifyReserveDateFlag() == null ? -1 : revisitRemindInfoBO.getModifyReserveDateFlag())
                .setReserveEntry(revisitRemindInfoBO.getReserveEntry() == null ? ReserveEntryEnum.RESERVE_ENTRY_ADD_PRESCRIPTION.getValue() : revisitRemindInfoBO.getReserveEntry())
                .setRevisitType(revisitRemindInfoBO.getRevisitType())
                .setBusinessSourceType(CureReserveConstant.SOURCE_TYPE_ONLINE_PRES)
                .setBusinessSourceId(recom.getId().toString())
                .setDoctorConfirmType(CureReserveConstant.CONFIRM_TYPE_AGREE)
                //预病历开具的直接为患者已同意并且状态为待就诊
                .setPatientConfirmType((Objects.isNull(advanceMedicalRecordId)
                        || ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.MEDICATION_RECOMMENDATION.getValue(), advanceMedicalType)
                        || ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.SCALE_CENTER_ADVANCE_MEDICAL_RECORD.getValue(), advanceMedicalType))
                        ? CureReserveConstant.CONFIRM_TYPE_TODO : CureReserveConstant.CONFIRM_TYPE_AGREE)
                .setReserveDateDetail(revisitRemindInfoBO.getReserveDateDetail())
                .setPatientId(recom.getPatientId())
                .setUcPatientId(recom.getUcPatientId())
                .setReserveType(CureReserveConstant.RESERVE_TYPE_APPOINTMENT)
                .setHelpType(CureReserveConstant.HELP_TYPE_NONE)
                .setBusinessId(recom.getId())
                .setReserveDate(DateUtil.mergeReverseDate(revisitRemindInfoBO.getReserveDate(), revisitRemindInfoBO.getReserveDateDetail()))
                .setDoctorId(recom.getDoctorId())
                .setUcDoctorId(recom.getUcDoctorId())
                // 用药建议 / 量表测评预病历都需要患者确认复诊预约单
                .setReserveState((Objects.isNull(advanceMedicalRecordId)
                        || ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.MEDICATION_RECOMMENDATION.getValue(), advanceMedicalType)
                        || ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.SCALE_CENTER_ADVANCE_MEDICAL_RECORD.getValue(), advanceMedicalType))
                        ? CureReserveConstant.RESERVE_STATE_PATIENT : CureReserveConstant.RESERVE_STATE_TO_CONSULT)
                .setFailReasonType(0)
                .setCreatedBy(recom.getUcDoctorId())
                .setIsDeleted(YesNoEnum.YES.getValue())
                .setCreatedAccountType(AccountTypeEnum.DOCTOR.getValue())
                .setIsRemindFlag(YesNoEnum.NO.getValue());
    }


    @Deprecated
    public void doSaveReserveInfoAndBuildRecommendDrug(MedicationRecom recom, RecommandDrug recommendDrug) {
        try {
            // 处理复诊预约相关信息
            log.info("doSaveReserveInfoAndBuildRecommandDrug recomId={}, 西药处方开具（审核通过），开始处理复诊预约相关内容", recom.getId());
            // 先将之前预保存的记录修改为真正的保存成功，并返回复诊预约信息   根据复诊预约信息处理发送的卡片
            CureReserveInfoResponse reserveInfo = this.saveReserveInfo(recom.getUcDoctorId(), recom.getUcPatientId(), recom.getId(), recom);

            if (reserveInfo == null) {
                log.info("saveReserveInfo recomId={}, 未查询到复诊预约相关信息, 保持原逻辑发送无复诊信息的处方审核通过卡片", recom.getId());
                return;
            }

            // 卡片消息新增字段处理
            recommendDrug.setReserveId(reserveInfo.getReserveId());
            recommendDrug.setRevisitType(reserveInfo.getRevisitType());
            recommendDrug.setReserveState(reserveInfo.getReserveState());
            recommendDrug.setDoctorConfirmType(reserveInfo.getDoctorConfirmType());
            recommendDrug.setPatientConfirmType(reserveInfo.getPatientConfirmType());
            recommendDrug.setReserveDate(DateUtil.mergeReverseDate(reserveInfo.getReserveDate(), reserveInfo.getReserveDateDetail()));
            recommendDrug.setReserveDateStr(formatDate(reserveInfo.getReserveDate()));
            recommendDrug.setReserveDateDetail(reserveInfo.getReserveDateDetail());
        } catch (Exception e) {
            log.error("doSaveReserveInfoAndBuildRecommandDrug recomId={}, revisitRemindInfoBO={}, 处方开具（审核通过）,处理异常", recom.getId(), e);
        }
    }

    public void doSaveReserveInfoAndBuildPreInstanceMsg(MedicationRecom recom, PrescriptionInstanceMessage instanceMessage) {
        try {
            // 处理复诊预约相关信息
            log.info("doSaveReserveInfoAndBuildRecommandDrug recomId={}, 西药处方开具（审核通过），开始处理复诊预约相关内容", recom.getId());
            // 先将之前预保存的记录修改为真正的保存成功，并返回复诊预约信息   根据复诊预约信息处理发送的卡片
            CureReserveInfoResponse reserveInfo = this.saveReserveInfo(recom.getUcDoctorId(), recom.getUcPatientId(), recom.getId(), recom);
            if (reserveInfo == null) {
                log.info("saveReserveInfo recomId={}, 未查询到复诊预约相关信息, 保持原逻辑发送无复诊信息的处方审核通过卡片", recom.getId());
                return;
            }
            // 卡片消息新增字段处理
            instanceMessage.setReserveId(reserveInfo.getReserveId());
            instanceMessage.setRevisitType(reserveInfo.getRevisitType());
            instanceMessage.setReserveState(reserveInfo.getReserveState());
            instanceMessage.setDoctorConfirmType(reserveInfo.getDoctorConfirmType());
            instanceMessage.setPatientConfirmType(reserveInfo.getPatientConfirmType());
            Date reverseDate = DateUtil.mergeReverseDate(reserveInfo.getReserveDate(), reserveInfo.getReserveDateDetail());
            String reserveDateStr = DateUtil.parseDateToString(reverseDate, DateUtil.DATE_TIME_FORMAT);
            instanceMessage.setReserveDate(StrUtil.isEmpty(reserveDateStr) ? StrUtil.EMPTY : reserveDateStr);
            instanceMessage.setReserveDateStr(ObjectUtil.isNotNull(reserveInfo.getReserveDate()) ? formatDate(reserveInfo.getReserveDate()) : StrUtil.EMPTY);
            instanceMessage.setReserveDateDetail(reserveInfo.getReserveDateDetail());
        } catch (Exception e) {
            log.error("doSaveReserveInfoAndBuildRecommandDrug recomId={}, revisitRemindInfoBO={}, 处方开具（审核通过）,处理异常", recom.getId(), e);
        }
    }

    private String formatDate(Date reserveDate) {
        return DateUtil.formatDate(reserveDate, "yyyy-MM-dd");
    }


    private void doSaveReserveInfoAndBuildRecommendDrugChinese(MedicationRecom recom, RecommandDrugChinese recommandDrugChinese) {
        try {
            // 处理复诊预约相关信息
            log.info("doSaveReserveInfoAndBuildRecommendDrugChinese recomId={}, 中药处方开具（审核通过），开始处理复诊预约相关内容", recom.getId());
            // 先将之前预保存的记录修改为真正的保存成功，并返回复诊预约信息   根据复诊预约信息处理发送的卡片
            CureReserveInfoResponse reserveInfo = this.saveReserveInfo(recom.getUcDoctorId(), recom.getUcPatientId(), recom.getId(), recom);

            if (reserveInfo == null) {
                log.info("saveReserveInfo recomId={}, 未查询到复诊预约相关信息, 保持原逻辑发送无复诊信息的处方审核通过卡片", recom.getId());
                return;
            }
            // 卡片消息新增字段处理
            recommandDrugChinese.setReserveId(reserveInfo.getReserveId());
            recommandDrugChinese.setRevisitType(reserveInfo.getRevisitType());
            recommandDrugChinese.setReserveState(reserveInfo.getReserveState());
            recommandDrugChinese.setDoctorConfirmType(reserveInfo.getDoctorConfirmType());
            recommandDrugChinese.setPatientConfirmType(reserveInfo.getPatientConfirmType());
            recommandDrugChinese.setReserveDate(DateUtil.mergeReverseDate(reserveInfo.getReserveDate(), reserveInfo.getReserveDateDetail()));
            recommandDrugChinese.setReserveDateStr(formatDate(reserveInfo.getReserveDate()));
            recommandDrugChinese.setReserveDateDetail(reserveInfo.getReserveDateDetail());
        } catch (Exception e) {
            log.error("doSaveReserveInfoAndBuildRecommendDrugChinese recomId={}, revisitRemindInfoBO={}, 中药处方开具（审核通过）,处理异常", recom.getId(), e);
        }
    }

    private void doSaveReserveInfoAndBuildChinesePreInstanceMessage(MedicationRecom recom, PrescriptionInstanceMessage instanceMessage) {
        try {
            // 处理复诊预约相关信息
            log.info("doSaveReserveInfoAndBuildRecommendDrugChinese recomId={}, 中药处方开具（审核通过），开始处理复诊预约相关内容", recom.getId());
            // 先将之前预保存的记录修改为真正的保存成功，并返回复诊预约信息   根据复诊预约信息处理发送的卡片
            CureReserveInfoResponse reserveInfo = this.saveReserveInfo(recom.getUcDoctorId(), recom.getUcPatientId(), recom.getId(), recom);

            if (reserveInfo == null) {
                log.info("saveReserveInfo recomId={}, 未查询到复诊预约相关信息, 保持原逻辑发送无复诊信息的处方审核通过卡片", recom.getId());
                return;
            }
            // 卡片消息新增字段处理
            instanceMessage.setReserveId(reserveInfo.getReserveId());
            instanceMessage.setRevisitType(reserveInfo.getRevisitType());
            instanceMessage.setReserveState(reserveInfo.getReserveState());
            instanceMessage.setDoctorConfirmType(reserveInfo.getDoctorConfirmType());
            instanceMessage.setPatientConfirmType(reserveInfo.getPatientConfirmType());
            Date reverseDate = DateUtil.mergeReverseDate(reserveInfo.getReserveDate(), reserveInfo.getReserveDateDetail());
            instanceMessage.setReserveDate(DateUtil.parseDateToString(reverseDate, DateUtil.DATE_TIME_FORMAT));
            instanceMessage.setReserveDateStr(formatDate(reserveInfo.getReserveDate()));
            instanceMessage.setReserveDateDetail(reserveInfo.getReserveDateDetail());
        } catch (Exception e) {
            log.error("doSaveReserveInfoAndBuildRecommendDrugChinese recomId={}, revisitRemindInfoBO={}, 中药处方开具（审核通过）,处理异常", recom.getId(), e);
        }
    }

    private CureReserveInfoResponse saveReserveInfo(Long ucDoctorId, Long ucPatientId, Long businessId, MedicationRecom recom) {
        if (checkIsNotGenerateReserveWhiteList(ucDoctorId)) {
            log.info("saveReserveInfo ucDoctorId={}, 医生在白名单内，不生成预约单信息", ucDoctorId);
            return null;
        }

        CureReserveInfoRequest req = new CureReserveInfoRequest();
        req.setUcDoctorId(ucDoctorId).setUcPatientId(ucPatientId).setBusinessId(businessId)
                .setReserveEntry(ReserveEntryEnum.RESERVE_ENTRY_ADD_PRESCRIPTION.getValue())
                .setBusinessSourceId(businessId.toString()).setBusinessSourceType(CureReserveConstant.SOURCE_TYPE_ONLINE_PRES)
                .setRecom(BeanUtil.toBean(recom, MedicationRecommendDTO.class));

        return cureFeignPlus.confirmSaveReserve(req);
    }

    public boolean checkReserveParam(RevisitRemindInfoBO revisitRemindInfo) {
        if (revisitRemindInfo == null) {
            return true;
        }
        boolean checkDate = revisitRemindInfo.getReserveDate() != null && revisitRemindInfo.getReserveDate().before(cn.hutool.core.date.DateUtil.beginOfDay(new Date()));

        boolean checkDetail = revisitRemindInfo.getReserveDateDetail() != null && (revisitRemindInfo.getReserveDateDetail() > 2 || revisitRemindInfo.getReserveDateDetail() < 1);

        boolean checkType = revisitRemindInfo.getRevisitType() != null && (revisitRemindInfo.getRevisitType() > 2 || revisitRemindInfo.getRevisitType() < 1);

        if (checkDate || checkDetail || checkType) {
            log.error("复诊日期必须大于等于今天 或者 日期具体时间格式有误 或者 复诊类型格式有误");
            return false;
        }
        return true;
    }

    public void handleSendSupplementMedicalRecordInvalidEventMqMsg(MedicationRecom recom) {
        log.info("发送MQ失效补充诊疗记录工单, recomId:{}", recom.getId());
        try {
            SupplementMedicalRecordInvalidMqMsg msg = new SupplementMedicalRecordInvalidMqMsg();
            msg.setUcPatientId(recom.getUcPatientId());
            msg.setPatientId(recom.getPatientId());
            msg.setUcDoctorId(recom.getUcDoctorId());
            msg.setDoctorId(recom.getDoctorId());
            msg.setPatientDiseaseId(recom.getId().toString());
            msg.setReason(WorkOrderConstant.AutoCompleteReason.SUPPLEMENT_DOCTOR_SEND_RECOM);
            mqMessageHandler.sendMsg(workOrderEventTopic, supplementMedicalRecordInvalidEventTag, msg);
        } catch (Exception e) {
            log.error("发送MQ失效补充诊疗记录工单");
        }
    }

    public void sendNewDataEffectiveScanMQ(MedicationRecom recom) {
        ScanCodeRewardMqMsg msg = new ScanCodeRewardMqMsg();
        msg.setBusinessId(String.valueOf(recom.getId()));
        msg.setBusinessType(EffectiveScanConstant.TRIGGER_TYPE_RECOM);
        log.info("开方绑定有效扫码:sendNewDataEffectiveScanMQ:{}", JSONUtil.toJsonStr(recom));
        mqMessageHandler.sendDelyMsg(newFiveDataScanCodeRewardTopic, null, MqDelayLevelEnum._30_SECOND.getDelayLevel(), msg);
    }

    public void sendEffectiveScanAuditMQ(MedicationRecom recom) {
        EffectiveScanAuditMqMsg msg = new EffectiveScanAuditMqMsg();
        BeanUtils.copyProperties(recom, msg);
        msg.setAuditPersonType(EffectiveScanConstant.SYSTEM_AUDIT);
        msg.setTriggerType(EffectiveScanConstant.TRIGGER_TYPE_RECOM);
        msg.setRecomId(recom.getId());
        msg.setDiagnosis(recom.getDiagnosis());
        msg.setTriggerDate(new Date());
        msg.setBusinessCreateDate(recom.getCreatedAt());
        msg.setUploadType(AccountTypeEnum.DOCTOR.getValue());
        msg.setNotNeedReserve(YesNoEnum.isYes(recom.getNotNeedReserve()));
        mqMessageHandler.sendSelfDefineDelayMsg(auditEffectiveScanTopic, null, scanAuditDelaySeconds, msg);
    }

    /**
     * 处理续方时核销预约单
     *
     * @param recom
     */
    public void sendReserveCheckingMq(MedicationRecom recom) {
        log.info("处理续方时核销预约单开始 sendReserveCheckingMq,recomId:[{}]", recom.getId());
        if (recom.getRecomSource() < 5 || recom.getRecomSource() > 7) {
            log.info("非续方不需要发送核销单mq");
            return;
        }
        ConsultCureWriteOffMqMsg request = new ConsultCureWriteOffMqMsg();
        request.setUcPatientId(recom.getPatientId());
        request.setUcDoctorId(recom.getDoctorId());
        request.setSourceBusinessId(recom.getId().toString());
        request.setRole(AccountTypeEnum.DOCTOR.getValue());
        request.setUcUserId(recom.getUcDoctorId());
        if (recom.getRecomSource() == 7) {
            request.setRole(AccountTypeEnum.PATIENT.getValue());
            request.setUcUserId(recom.getUcPatientId());
        }
        request.setSourceBusinessType(ConsultCureWriteOffConstant.SOURCE_BUSINESS_TYPE_XUFANG);
        request.setCancelReserveDate(cn.hutool.core.date.DateUtil.format(new Date(), "yyyy-MM-dd"));
        mqMessageHandler.sendMsg(writeOffReserveTopic, null, request);

        log.info("处理续方时核销预约单结束 sendReserveCheckingMq,cancelCureReserveRequest:[{}]", request);
    }

    /**
     * 开具处方不生成复诊预约单医生白名单校验
     */
    public boolean checkIsNotGenerateReserveWhiteList(Long ucDoctorId) {
        return strConvertToSet(notGenerateReserveWhiteList).contains(ucDoctorId);
    }

    private Set<Long> strConvertToSet(String ucDoctorIds) {
        Set<Long> ucDoctorIdSet = new HashSet<>();
        if (StringUtils.isNotEmpty(ucDoctorIds)) {
            ucDoctorIdSet = Arrays.stream(ucDoctorIds.split(",")).map(Long::parseLong).collect(Collectors.toSet());
        }
        return ucDoctorIdSet;
    }

    public void effectiveScanCodeWorkOrderCheck(MedicationRecom recom) {
        log.info("处理续方时判断生成复诊核销工单开始 effectiveScanCodeWorkOrderCheck，recomId:[{}]", recom.getId());
        if (recom.getRecomSource() < 5 || recom.getRecomSource() > 7) {
            log.info("非续方不需要发送判断生成复诊核销工单mq");
            return;
        }
        EffectiveScanCodeCreateCheckMqMsg msg = new EffectiveScanCodeCreateCheckMqMsg();
        msg.setBusinessSource(WorkOrderConstant.BUSINESS_SOURCE_XUFANG);
        if (recom.getRecomSource() == 6) {
            msg.setBusinessCreateAccountType(AccountTypeEnum.DOCTOR.getValue());
        } else if (recom.getRecomSource() == 7) {
            msg.setBusinessCreateAccountType(AccountTypeEnum.PATIENT.getValue());
        }
        msg.setUcDoctorId(recom.getUcDoctorId());
        msg.setUcPatientId(recom.getUcPatientId());
        mqMessageHandler.sendMsg(effectiveScanCodeTopic, null, msg);
    }

    public MsgVO sendChinesePreInstanceImMessage(MedicationRecom recom, DrMedicationRecomInfo recomInfo, boolean pharmacistAudit, String msgId, Boolean isAutoRequire) {
        log.info("发送中药处方实例IM消息卡片,pharmacistAudit:{}, recomId:{}", pharmacistAudit, recom.getId());

        //处方实例关联信息，协定方不推送药品、同时会有中西医诊断
        PrescriptionInstanceInfoVO info = instanceRelationService.queryInstanceInfoByInstanceId(recom.getId());
        if (Objects.isNull(info)) {
            log.error("处方实例查询为空,recomId:{}", recom.getId());
        }

        PrescriptionInstanceMessage prescriptionInstanceMessage = buildChinesePreInstanceMsg(recom, info, recomInfo);

        //构建中药消息体
        CustomMessagePatientDoctorDTO messagePatientDoctorDTO = new CustomMessagePatientDoctorDTO();
        messagePatientDoctorDTO.setChatType((ChartTypeEnum.CHAT_GROUPS.getValue()));
        messagePatientDoctorDTO.setFrom(recom.getUcDoctorId().toString());
        messagePatientDoctorDTO.setFromType(UserTypeEnum.DOCTOR);
        messagePatientDoctorDTO.setPatientId(recom.getUcPatientId());
        messagePatientDoctorDTO.setDoctorId(recom.getUcDoctorId());

        if (pharmacistAudit) {
            messagePatientDoctorDTO.setMsgType(MsgTypeEnum.PRESCRIPTION_INSTANCE_WAIT_AUDIT.getBusinessType());
        } else {
            List<PrescriptionInstanceRelation> childInstance = instanceRelationService.queryOtherSonInstanceBySn(recom.getSerialNumber());
            messagePatientDoctorDTO.setMsgType(MsgTypeEnum.PRESCRIPTION_INSTANCE.getBusinessType());
            AmrRelationPrescription amrRelationPrescription = amrRelationPrescriptionService.getByInstanceSn(childInstance.iterator().next().getParentSn());
            if (ObjectUtil.isNotNull(amrRelationPrescription)) {
                prescriptionInstanceMessage.setAdvanceMedicalRecordId(amrRelationPrescription.getAdvanceMedicalRecordId());
                prescriptionInstanceMessage.setConfirmRevisitContent(advanceMedicalRecordProperties.getAdvanceMedicalRecordCardContent());
            } else {
                prescriptionInstanceMessage.setConfirmRevisitContent(advanceMedicalRecordProperties.getPrescriptionCardContent());
            }
        }

        if (!pharmacistAudit) {
            // 中药处方或者协定方审核通过 处理新增复诊预约卡片消息
            this.doSaveReserveInfoAndBuildChinesePreInstanceMessage(recom, prescriptionInstanceMessage);

            // 发送mq处理处方开方埋点
            recomUtil.sendRecommendEventTrace(recom.getId());

            // 处理用药周期相关  @Since 2025-3-17 心身临观
            handleOnlineMedicationCyclePlan(recom, info.getPrescriptionBusinessType());

            // 补充诊疗记录工单 自动完成条件：上传补充诊疗记录、开方
            log.info("补充诊疗记录工单 自动完成条件：上传补充诊疗记录、开方 recom={}", recom);
            this.handleSendSupplementMedicalRecordInvalidEventMqMsg(recom);

            // 处理续方时核销预约单
            this.sendReserveCheckingMq(recom);
        }

//        messagePatientDoctorDTO.setData(BeanUtil.beanToMap(prescriptionInstanceMessage, false, false));
//        log.info("IM消息发送中药处方,param:{}", JSONObject.toJSONString(messagePatientDoctorDTO));
//        CommonResponse<MsgVO> response = imServiceApi.sendCustomMessageWithPatientDoctor(messagePatientDoctorDTO);

        //自动续方不发送im消息
        MsgVO msgVO = null;
        if (Objects.isNull(isAutoRequire) || !isAutoRequire) {
            String groupId = StrUtil.EMPTY;
            Map<String, Object> dataMap = BeanUtil.beanToMap(prescriptionInstanceMessage, false, false);
            messagePatientDoctorDTO.setData(dataMap);
            //兼容性处理
            if (StrUtil.isNotEmpty(msgId)) {
                //改为定向给患者
                GroupBaseInfoVO groupBaseInfoVO = imRemotePlus.getGroupBaseInfoByBusinessInfo(prescriptionInstanceMessage.getUcDoctorId(), StrUtil.toString(prescriptionInstanceMessage.getUcPatientId()), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
                groupId = groupBaseInfoVO.getGroupId();
                log.info("联合处方审核通过定向消息体：messagePatientDoctorDTO:{}", JSONUtil.toJsonStr(prescriptionInstanceMessage));
                msgVO = imMessageHandler.sendDirectedMessage(builidPreAuditDirectedMessageDto(prescriptionInstanceMessage, groupBaseInfoVO.getGroupId(), Collections.singletonList(UserUtil.getEmUserId(prescriptionInstanceMessage.getUcPatientId(), UserTypeEnum.PATIENT))));
                log.info("联合处方审核通过定向消息返回结果：msgVO:{}", JSONUtil.toJsonStr(msgVO));
            } else {
                //走老逻辑
                log.info("联合处方实例IM消息体：messagePatientDoctorDTO:{}", JSONUtil.toJsonStr(prescriptionInstanceMessage));
                CommonResponse<MsgVO> commonResponse = imServiceApi.sendCustomMessageWithPatientDoctor(messagePatientDoctorDTO);
                log.info("联合处方实例IM消息返回结果：commonResponse:{}", JSONUtil.toJsonStr(commonResponse));
                msgVO = commonResponse.getData();
            }

            if (!pharmacistAudit) {
                //修改审核通过消息体
                recomUtil.updatePreAuditMsgByMsgId(msgId, groupId, prescriptionInstanceMessage);
            }
            log.info("IM消息发送中药处方结束,result:{}", JSONUtil.toJsonStr(msgVO));
            msgVO.setMsgType(messagePatientDoctorDTO.getMsgType());
            if (!pharmacistAudit && prescriptionInstanceMessage.getReserveState() != null) {
                // 当为审核通过的场景时，且为待患者确认时  发送待患者确认系统消息
                if (CureReserveConstant.RESERVE_STATE_PATIENT.equals(prescriptionInstanceMessage.getReserveState())) {
                    sendCustomMessagePatientToConfirm(recom);
                }
            }
        } else {
            // 生成患者待支付待办 + 3天失效MQ
            patientBacklogHandler.sendCreatePrescriptionUnpaidBacklogMq(prescriptionInstanceMessage.getUcPatientId(), prescriptionInstanceMessage.getUcDoctorId(), prescriptionInstanceMessage.getParentInstanceSn());
        }
        return msgVO;
    }

    private PrescriptionInstanceMessage buildChinesePreInstanceMsg(MedicationRecom recom, PrescriptionInstanceInfoVO info, DrMedicationRecomInfo recomInfo) {
        List<PrescriptionInstanceRelation> relationList = instanceRelationService.queryOtherSonInstanceBySn(recom.getSerialNumber());
        if (CollUtil.isEmpty(relationList)) {
            log.error("处方实例关联为空,recomId:{}", recom.getId());
        }
        Map<Long, PrescriptionInstanceRelation> relationMap = Optional.ofNullable(relationList)
                .orElse(Collections.emptyList()).stream()
                .collect(toMap(PrescriptionInstanceRelation::getInstanceId, Function.identity()));

        PrescriptionInstanceRelation prescriptionInstanceRelation = relationList.stream().findFirst().get();
        Set<String> instanceSns = relationList.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(Collectors.toSet());
        List<MedicationRecom> medicationRecoms = drMedicationRecomService.getBySerialNumbers(instanceSns);

        PrescriptionInstanceMessage prescriptionInstanceMessage = new PrescriptionInstanceMessage();
        prescriptionInstanceMessage.setUcPatientId(recom.getUcPatientId());
        prescriptionInstanceMessage.setUcDoctorId(recom.getUcDoctorId());
        prescriptionInstanceMessage.setParentInstanceSn(prescriptionInstanceRelation.getParentSn());
        prescriptionInstanceMessage.setInvalid(0);
        prescriptionInstanceMessage.setSummation(recom.getSummation());
        prescriptionInstanceMessage.setUsage(recom.getUsageDosage());
        prescriptionInstanceMessage.setTaboo(recom.getTaboo());
        prescriptionInstanceMessage.setAdvice(recom.getAdvice());
        prescriptionInstanceMessage.setPatientName(recomInfo.getPatientName());
        prescriptionInstanceMessage.setPatientGender(recomInfo.getPatientGender());
        prescriptionInstanceMessage.setPatientAge(recomInfo.getPatientAge());
        prescriptionInstanceMessage.setPatientAgeUnit(recomInfo.getPatientAgeUnit());

        //诊断信息
        List<DiagnosisVO> chineseDiagnosis = info.getChineseDiagnosis();
        List<DiagnosisVO> westernDiagnosis = info.getWesternDiagnosis();
        prescriptionInstanceMessage.setChineseDiagnosis(Optional.ofNullable(chineseDiagnosis)
                .orElse(Collections.emptyList()).stream()
                .filter(ci -> ObjectUtil.equal(ci.getDiagnosisType(), DiagnosisConstant.CHINESE_DIAGNOSIS))
                .collect(Collectors.toList()));
        prescriptionInstanceMessage.setWesternDiagnosis(Optional.ofNullable(westernDiagnosis)
                .orElse(Collections.emptyList()).stream()
                .filter(ci -> ObjectUtil.equal(ci.getDiagnosisType(), DiagnosisConstant.DIAGNOSIS))
                .collect(Collectors.toList()));

        //中药药品信息
        List<PrescriptionInstanceMessage.PrescriptionInstanceSku> chineseMedicationItems = new ArrayList<>();
        if (CollUtil.isNotEmpty(medicationRecoms)) {
            List<String> preNames = Lists.newArrayListWithCapacity(medicationRecoms.size());
            List<PrescriptionInstanceMessage.ChildPrescriptionInstanceInfo> childPrescriptionInstanceInfos = Lists.newArrayListWithCapacity(medicationRecoms.size());
            for (MedicationRecom medicationRecom : medicationRecoms) {
                PrescriptionInstanceRelation preRelation = relationMap.get(medicationRecom.getId());
                if (ObjectUtil.equal(preRelation.getInstanceType(), com.drstrong.health.common.enums.PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue()) && ObjectUtil.notEqual(preRelation.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
                    List<MedicineDetail> medicineDetails = JSONObject.parseArray(recom.getMedicineDetail(), MedicineDetail.class);
                    medicineDetails.forEach(r -> {
                        chineseMedicationItems.add(PrescriptionInstanceMessage.PrescriptionInstanceSku.builder()
                                .skuId(r.getId()).skuName(r.getName()).skuNum(r.getDecoctionGram()).build());
                    });
                } else if (ObjectUtil.equal(preRelation.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
                    preNames.add(medicationRecom.getRecomName());
                }
                PrescriptionInstanceMessage.ChildPrescriptionInstanceInfo prescriptionInstanceInfo = PrescriptionInstanceMessage.ChildPrescriptionInstanceInfo.builder().recommendId(medicationRecom.getId())
                        .recomType(medicationRecom.getRecomType()).serialNumber(medicationRecom.getSerialNumber())
                        .sourceType(preRelation.getInstanceBusinessType()).build();
                childPrescriptionInstanceInfos.add(prescriptionInstanceInfo);
            }
            prescriptionInstanceMessage.setChineseMedicationItems(chineseMedicationItems);
            prescriptionInstanceMessage.setPrescriptionNames(preNames);
            prescriptionInstanceMessage.setChildPrescriptionInstanceInfos(childPrescriptionInstanceInfos);
        }

        //存在健康辅助方，增加健康辅助方药品信息
        List<PrescriptionInstanceRelation> healthPreInstances = relationList.stream().filter(ci -> ObjectUtil.equal(ci.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(healthPreInstances)) {
            Set<Long> productInstanceIds = healthPreInstances.stream().map(PrescriptionInstanceRelation::getInstanceId).collect(Collectors.toSet());
            List<PrescriptionInstanceMessage.PrescriptionInstanceSku> healthProducts = drHealthPrescriptionDetailDao.getHealthPrescriptionDetailList(productInstanceIds)
                    .stream()
                    .map(d -> PrescriptionInstanceMessage.PrescriptionInstanceSku.builder().skuId(d.getSkuId()).skuName(d.getSkuName()).build())
                    .collect(Collectors.toList());
            prescriptionInstanceMessage.setHealthProducts(healthProducts);
        }

        Map<Integer, String> chineseDefaultImageMap = productBussinessRemoteApi.getDictByType(DictTypeEnum.CHINESE_SHOW_IMAGE_DICT.getCode()).getData().stream().collect(Collectors.toMap(s -> Integer.valueOf(s.getDictCode()), DictDTO -> DictDTO.getDictValue()));
        List<String> agreementPulvisPrescriptionSnList = productBussinessRemoteApi.getAgreementPulvisPrescriptionSnList().getData();
        if (CollectionUtils.isNotEmpty(agreementPulvisPrescriptionSnList) && ObjectUtil.isNotNull(info) && agreementPulvisPrescriptionSnList.contains(info.getPrescriptionSn())) {
            prescriptionInstanceMessage.setChineseDefaultImage(chineseDefaultImageMap.get(3));
        } else {
            prescriptionInstanceMessage.setChineseDefaultImage(chineseDefaultImageMap.get(recom.getDosageType()));
        }

        return prescriptionInstanceMessage;
    }

    private String sendOtherPreInstanceAuditMsg(MedicationRecom recom, DrMedicationRecomInfo recomInfo) throws BusinessException {
        PrescriptionInstanceRelation instanceRelation = instanceRelationService.queryByInstanceSn(recom.getSerialNumber());
        String parentSn = instanceRelation.getParentSn();
        // Redis查询执行中医和健康辅助方的逻辑
        if (StrUtil.isEmpty(parentSn)) {
            log.error("处方实例父编号为空, instanceId:{}", recom.getId());
            return StrUtil.EMPTY;
        }
        String agreementParamKey = RedisKeyGenerator.genCombinationPrescriptionAgreementParam(parentSn);
        String healthProductParamKey = RedisKeyGenerator.genCombinationPrescriptionHealthProductParam(parentSn);

        String healthProductParam = null;
        try {

            if (RedisUtils.existsKey(agreementParamKey)) {
                //发送协定方
                List<String> chineseParamStrs = RedisUtil.listOps().lrange(agreementParamKey, 0, -1);
                if (CollUtil.isNotEmpty(chineseParamStrs)) {
                    RedisUtils.delete(agreementParamKey);
                    for (String chineseParamStr : chineseParamStrs) {
                        log.info("保存发送处方实例关联协定方,parentSn:{}, instanceId:{}", parentSn, recom.getId());
                        ChineseMedicinePrescriptionAddVO addVO = JSONUtil.toBean(chineseParamStr, ChineseMedicinePrescriptionAddVO.class);
                        chineseMedicinePrescriptionService.saveProtocolPrescription(addVO);
                    }
                }
            }

            if (RedisUtils.existsKey(healthProductParamKey)) {
                //发送健康用品
                healthProductParam = (String) RedisUtils.get(healthProductParamKey);
                if (StrUtil.isNotEmpty(healthProductParam)) {
                    RedisUtils.delete(healthProductParamKey);
                    log.info("保存发送处方实例关联健康辅助方,parentSn:{}, instanceId:{}", parentSn, recom.getId());
                    List<SkuInfo> healthProducts = JSONUtil.toList(healthProductParam, SkuInfo.class);
                    HealthPrescriptionParam healthPrescriptionParam = buildHealthPrescriptionParam(healthProducts, recom, recomInfo, parentSn);
                    healthPrescriptionService.saveByMall(healthPrescriptionParam);
                }
            }
        } catch (Exception e) {
            log.error("联合处方发送失败", e);
        }
        return parentSn;
    }

    private HealthPrescriptionParam buildHealthPrescriptionParam(List<SkuInfo> healthProducts, MedicationRecom recom, DrMedicationRecomInfo recomInfo, String parentSn) {
        HealthPrescriptionParam prescriptionParam = new HealthPrescriptionParam();
        prescriptionParam.setDoctorId(recom.getDoctorId());
        prescriptionParam.setPatientId(recom.getPatientId());
        prescriptionParam.setPatientName(recomInfo.getPatientName());
        prescriptionParam.setPatientAge(recomInfo.getPatientAge());
        prescriptionParam.setPatientAgeUnit(recomInfo.getPatientAgeUnit());
        prescriptionParam.setPatientGender(recomInfo.getPatientGender());
        prescriptionParam.setItems(healthProducts);
        prescriptionParam.setParentSn(parentSn);
        prescriptionParam.setSessionId(recom.getSessionId());
        return prescriptionParam;
    }

    public void sendHealthRecommendEventTrace(List<Long> healthPrescriptionIds) {
        // 新增开方埋点 发送mq异步处理  发送延时消息  保证埋点的时候能查询到数据  延时10s
        RecommendTraceMqMsg message = new RecommendTraceMqMsg().setRecommendIds(healthPrescriptionIds)
                .setRecommendEventType(EventTraceConstant.RECOMMEND_TRACE_TYPE_NEW)
                .setRecommendType(EventTraceConstant.BUSINESS_TYPE_HEALTH_PRESCRIPTION);
        mqMessageHandler.sendSelfDefineDelayMsg(recommendTraceTopic, null, healthPrescriptionEventTraceDelaySeconds, message);
        log.info("发送健康处方开方埋点消息成功, message:{}", message);
    }

    public void sendRecommendEventTrace(Long recommendId) {
        // 新增开方埋点 发送mq异步处理  发送延时消息  保证埋点的时候能查询到数据
        RecommendTraceMqMsg message = new RecommendTraceMqMsg().setRecommendId(recommendId)
                .setRecommendEventType(EventTraceConstant.RECOMMEND_TRACE_TYPE_NEW)
                .setRecommendType(EventTraceConstant.BUSINESS_TYPE_RECOMMEND);
        mqMessageHandler.sendSelfDefineDelayMsg(recommendTraceTopic, null, healthRecommendEventTraceDelaySeconds, message);
        log.info("发送处方开方埋点消息成功, message:{}", message);
    }

    public void sendInvalidHealthRecommendEventTrace(List<Long> healthPrescriptionIds) {
        // 新增作废健康辅助方埋点 发送mq异步处理  发送延时消息  保证埋点的时候能查询到数据  延时10s
        RecommendTraceMqMsg message = new RecommendTraceMqMsg().setRecommendIds(healthPrescriptionIds)
                .setRecommendEventType(EventTraceConstant.RECOMMEND_TRACE_TYPE_INVALID)
                .setRecommendType(EventTraceConstant.BUSINESS_TYPE_HEALTH_PRESCRIPTION);
        mqMessageHandler.sendMsg(recommendTraceTopic, null, message);
        log.info("发送作废健康辅助方埋点消息成功, message:{}", message);
    }

    public void sendInvalidRecommendEventTrace(Long recommendId) {
        // 新增作废开方埋点 发送mq异步处理  发送延时消息  保证埋点的时候能查询到数据
        RecommendTraceMqMsg message = new RecommendTraceMqMsg().setRecommendId(recommendId)
                .setRecommendEventType(EventTraceConstant.RECOMMEND_TRACE_TYPE_INVALID)
                .setRecommendType(EventTraceConstant.BUSINESS_TYPE_RECOMMEND);
        mqMessageHandler.sendMsg(recommendTraceTopic, null, message);
        log.info("发送作废开方埋点消息成功, message:{}", message);
    }

    public void sendNewEffectivenessCompleteMqMsg(List<PatientMedicationSchedule> scheduleListNeedCompleteWorKOrder) {
        try {
            log.info("新疗效判定工单自动完成事件 sendNewEffectivenessCompleteMqMsg :{}", JSONObject.toJSONString(scheduleListNeedCompleteWorKOrder));
            if (CollectionUtil.isEmpty(scheduleListNeedCompleteWorKOrder)) {
                return;
            }

            for (PatientMedicationSchedule effectiveness : scheduleListNeedCompleteWorKOrder) {
                EffectivenessCompleteMqMsg mqMsg = new EffectivenessCompleteMqMsg();
                mqMsg.setPrescriptionId(effectiveness.getPrescriptionId());
                mqMsg.setUcDoctorId(effectiveness.getUcDoctorId());
                mqMsg.setUcPatientId(effectiveness.getUcPatientId());
                mqMessageHandler.sendMsg(newEffectivenessCompleteTopic, null, mqMsg);
            }
        } catch (Exception e) {
            log.error("新疗效判定工单自动完成事件 sendNewEffectivenessCompleteMqMsg error:{}", e.getMessage());
        }

    }

    public Map<String, List<CommonPolicyInfoResponse>> getNewPolicyInfo(Set<String> codes, Long ucDoctorId, Integer platFormPolicyFlag) {
        Map<String, List<CommonPolicyInfoResponse>> policyInfoMap = new HashMap<>();
        DoctorPolicyInfoBySkuCodesRequest doctorPolicyInfoBySkuCodesRequest = new DoctorPolicyInfoBySkuCodesRequest();
        try {
            doctorPolicyInfoBySkuCodesRequest.setSkuCodeList(new ArrayList<>(codes)).setUcDoctorId(ucDoctorId);
            if (platFormPolicyFlag != null) {
                doctorPolicyInfoBySkuCodesRequest.setPlatFormPolicyFlag(platFormPolicyFlag);
            }
            log.info("调用新查询政策接口 入参 doctorPolicyInfoBySkuCodesRequest={}", doctorPolicyInfoBySkuCodesRequest);
            List<CommonPolicyInfoResponse> policyInfos = financeFeignPlus.getDoctorPolicyBySkuCodeListAndUcDoctorId(doctorPolicyInfoBySkuCodesRequest);
            // policyInfos 根据skuCode 分组
            policyInfoMap = policyInfos.stream().collect(Collectors.groupingBy(CommonPolicyInfoResponse::getSkuCode));
        } catch (Exception e) {
            log.error("获取医生政策信息失败,param:{},e:{}", JSONUtil.toJsonStr(doctorPolicyInfoBySkuCodesRequest), e);
        }
        return policyInfoMap;
    }


    public Map<Long, List<CommonPolicyInfoResponse>> getOldPolicyToNewPolicyMap(List<PrescriptionInstanceMedicationPolicy> toHandlePolicyList) {
        Set<Long> oldPolicyIds = toHandlePolicyList.stream().map(PrescriptionInstanceMedicationPolicy::getPolicyId).filter(policyId -> policyId != 0L).collect(Collectors.toSet());
        if (CollectionUtil.isEmpty(oldPolicyIds)) {
            return Maps.newHashMap();
        }
        log.info("调用新查询政策接口 入参 getNewPolicyByOriginalPolicyIds={}", oldPolicyIds);
        List<CommonPolicyInfoResponse> policyInfos = financeFeignPlus.getNewPolicyByOriginalPolicyIds(oldPolicyIds);
        if (CollectionUtil.isEmpty(policyInfos)) {
            return Maps.newHashMap();
        }
        // policyInfos 根据 originalPolicyId 分组
        return policyInfos.stream().collect(Collectors.groupingBy(CommonPolicyInfoResponse::getOriginalPolicyId));
    }

    public String getPolicyValueInfo(List<CommonPolicyInfoResponse> policyValueInfos) {
        try {
            if (CollectionUtil.isEmpty(policyValueInfos)) {
                return null;
            }
            Map<Integer, List<Long>> policyOwnerMap = new HashMap<>();
            List<Long> policyOwnerIds = policyValueInfos.stream().map(i -> Long.valueOf(i.getPolicyInfoOwnerId())).collect(Collectors.toList());
            policyOwnerMap.put(PolicyOwnerTypeEnum.DOCTOR.getCode(), policyOwnerIds);
            return JSONUtil.toJsonStr(policyOwnerMap);
        } catch (Exception e) {
            log.info("获取政策信息失败", e);
        }
        return null;
    }

    public String getPolicyExtendInfo(DoctorVO doctorVO) {
        try {
            // 设置医生科室和医院信息
            if (doctorVO == null) {
                return null;
            }

            /**
             * 构造 政策扩展信息  示例：
             * {
             * "departmentId":123,
             * "hospitalId":567
             * }
             */
            Map<String, Integer> policyExtendInfo = new HashMap<>();
            policyExtendInfo.put("departmentId", doctorVO.getDepartmentId());
            policyExtendInfo.put("hospitalId", doctorVO.getHospitalId());
            return JSONUtil.toJsonStr(policyExtendInfo);
        } catch (Exception e) {
            log.error("获取政策扩展信息失败", e);
            return null;
        }

    }

    public String getPolicyExtendInfo(Long doctorId) {
        try {
            // 设置医生科室和医院信息
            List<DoctorInfoVO> doctorResult = doctorFacadePlus.getDoctorInfoByIds(Sets.newHashSet(doctorId));
            log.info("获取医生科室医院信息：doctorId={}, doctorResult:{}", doctorId, doctorResult);
            if (CollectionUtil.isEmpty(doctorResult)) {
                return null;
            }

            /**
             * 构造 政策扩展信息  示例：
             * {
             * "departmentId":123,
             * "hospitalId":567
             * }
             */
            Map<String, Integer> policyExtendInfo = new HashMap<>();
            policyExtendInfo.put("departmentId", doctorResult.get(0).getDepartmentId());
            policyExtendInfo.put("hospitalId", doctorResult.get(0).getHospitalId());
            return JSONUtil.toJsonStr(policyExtendInfo);
        } catch (Exception e) {
            log.error("获取政策扩展信息失败", e);
            return null;
        }

    }

    public String getSimpleLog(Object result) {
        String resultLog = result != null ? result.toString() : "null";
        if (resultLog.length() > longestLogLength) {
            resultLog = resultLog.substring(0, longestLogLength) + "...[truncated]";
        }
        return resultLog;
    }

    /**
     * 新增校验是否维护政策逻辑 @Since 2025-2-11 新收入模式
     * 平台协定方（标记为平台、医生）会读取平台类型政策，去除校验
     * 合作协定方（标记为合作）必须配置平台单品政策，上架时校验平台单品政策，如没有平台单品政策，则无法上架
     *
     * @param prescription
     * @return
     */
    public boolean checkPolicyExist(PrescriptionEntity prescription) {
        log.info("校验政策是否存在 checkPolicyExist prescription:{}", prescription);
        // 首先过滤出 policyType 未维护的  直接返回校验失败
        if (prescription.getPolicyType() == null || prescription.getPolicyType() == 0) {
            log.info("政策类型policyType未维护 checkPolicyExist noPolicyTypePrescriptions:{}", prescription);
            return false;
        }

        // 平台协定方直接返回 true
        if (!PolicySkuTypeEnum.isXdfCooperationType(prescription.getPolicyType())) {
            return true;
        }

        // 过滤出合作协定方 查询合作协定方的平台单品政策是否存在
        SkuCodePolicyDetailResponse response = financeFeignPlus.skuCodePolicyDetail(prescription.getPrescriptionSn());
        if (response == null || CollectionUtil.isEmpty(response.getPlatformSkuCodePolicyInfo())) {
            log.info("未查询到平台单品政策 checkPolicyExist prescriptionSn:{}, response={}", prescription.getPrescriptionSn(), response);
            return false;
        }
        return true;
    }

    /**
     * 保存线上处方的用药周期计划表
     *
     * @param recom
     */
    public void handleOnlineMedicationCyclePlan(MedicationRecom recom) {
        try {
            if (BooleanUtil.isTrue(recom.getPatientReceive())) {
                log.info("患者认领治疗方案生成用药周期处理,recomId:{}", recom.getId());
                if (ObjectUtil.isNull(recom)) {
                    return;
                }
                List<MedicationRecom> medicationRecoms = medicationRecomService.queryOtherSonInstanceBySn(recom.getSerialNumber());
                if (CollUtil.isEmpty(medicationRecoms)) {
                    return;
                }
                medicationRecoms.forEach(r -> medicationCyclePlanService.handleOnlineMedicationCyclePlanPrescription(r));
            } else {
                // 处理线上处方用药周期计划表-开方阶段
                medicationCyclePlanService.handleOnlineMedicationCyclePlanPrescription(recom);
            }
        } catch (Exception e) {
            log.error("handleOnlineMedicationCyclePlan 线上处理处方周期计划失败", e);
        }
    }


    public void handleOnlineMedicationCyclePlan(MedicationRecom recom, Integer prescriptionBusinessType) {
        boolean isProtocolPrescription = PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue().equals(prescriptionBusinessType);
        log.info("handleMedicationCyclePlan info.getPrescriptionBusinessType()={}, 是否协定方={}, 处方id={}, 处方编号={}", prescriptionBusinessType, isProtocolPrescription, recom.getId(), recom.getSerialNumber());
        if (isProtocolPrescription) {
            recomUtil.handleOnlineMedicationCyclePlan(recom);
        }
    }

    /**
     * 保存线下处方的用药周期计划表
     *
     * @param offline
     * @param presOfflineSubmitDTO
     */
    public void handleOfflineMedicationCyclePlan(DrMedicationRecomOffline offline, PresOfflineSubmitDTO presOfflineSubmitDTO) {
        try {
            // 处理线上处方用药周期计划表-开方 + 签收
            medicationCyclePlanService.handleOfflineMedicationCyclePlanPrescriptionAndSign(offline, presOfflineSubmitDTO);
        } catch (Exception e) {
            log.error("handleOfflineMedicationCyclePlan 线下处理处方周期计划失败", e);
        }
    }

    public PendingProcessingAmrVO updateAdvanceMedicalRecordState(PrescriptionInstanceRelation prescriptionInstanceRelation) {
        log.info("修改预病历发送状态,instanceSn:{}", prescriptionInstanceRelation.getInstanceSn());
        if (ObjectUtil.isNull(prescriptionInstanceRelation)) {
            log.error("修改预病关联治疗方案状态,治疗方案不存在");
            return null;
        }
        String prescriptionSn = StrUtil.isEmpty(prescriptionInstanceRelation.getParentSn()) ? prescriptionInstanceRelation.getInstanceSn() : prescriptionInstanceRelation.getParentSn();
        String lockKey = RedisKeyGenerator.genUpdateAmrRelationPrescriptionStateLock(prescriptionSn);
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(lockKey, prescriptionSn);
        if (absent == null || !absent) {
            return null;
        }
        redisTemplate.expire(lockKey, 1, TimeUnit.HOURS);
        AmrRelationPrescription amrRelationPrescription = amrRelationPrescriptionService.getByInstanceSn(prescriptionSn);
        if (ObjectUtil.isNull(amrRelationPrescription)) {
            log.error("修改预病关联治疗方案状态,关联关系不存在,prescriptionSn:{}", prescriptionSn);
            return null;
        }
        if (ObjectUtil.equals(amrRelationPrescription.getSendState(), AdvanceMedicalRecordConstant.ARM_ALREADY_SEND_STATE)) {
            return null;
        }
        PendingProcessingAmrVO amrVO = null;
        try {
            amrVO = advanceMedicalRecordService.updateAdvanceMedicalRecordStateById(amrRelationPrescription.getAdvanceMedicalRecordId(), AdvanceMedicalRecordStateEnum.CONFIRMED.getValue());
            // 查陪诊记录
            AdvanceMedicalRecord advanceMedicalRecord = advanceMedicalRecordService.getById(amrRelationPrescription.getAdvanceMedicalRecordId());
            Long accompanyPatientsRecordId = advanceMedicalRecord.getAccompanyPatientsRecordId();
            BdAccompanyQueryRes bdAccompanyQueryRes = assistantFeignPlus.queryBdAccompanyByIdV2(accompanyPatientsRecordId);
            if (ObjectUtil.isNotEmpty(bdAccompanyQueryRes)) {
                recommendMqService.sendSms(bdAccompanyQueryRes.getPhone(), advanceMedicalRecord.getUcDoctorId(), prescriptionSn);
            }
        } catch (Exception e) {
            log.error("发送处方更新预病历状态异常", e);
        } finally {
            if (Boolean.TRUE.equals(redisTemplate.hasKey(lockKey))) {
                redisTemplate.delete(lockKey);
            }
        }
        return amrVO;
    }

    /**
     * 修改预病历关联处方状态，发送短信
     *
     * @param serialNumber
     * @param patientId
     */
    public void updateAmrRelationPreSendState(String serialNumber, Long patientId) {
        if (StrUtil.isEmpty(serialNumber)) {
            log.error("修改预病历关联状态子处方实例编号为空");
            return;
        }
        AmrRelationPrescription amrRelationPrescription = amrRelationPrescriptionMapper.getBySerialNumber(serialNumber);
        if (ObjectUtil.isNull(amrRelationPrescription)) {
            log.info("子处方未关联预病历,serialNumber:{}", serialNumber);
            return;
        }
        if (ObjectUtil.equals(amrRelationPrescription.getSendState(), AdvanceMedicalRecordConstant.ARM_ALREADY_SEND_STATE)) {
            return;
        }
        amrRelationPrescription.setSendState(AdvanceMedicalRecordConstant.ARM_ALREADY_SEND_STATE);
        amrRelationPrescription.setChangedAt(LocalDateTime.now());
        if (PatientUtils.checkPatientIdExist(patientId)) {
            amrRelationPrescription.setReceiveState(1);
        }
        amrRelationPrescriptionService.updateById(amrRelationPrescription);
        // 查陪诊记录
        AdvanceMedicalRecord advanceMedicalRecord = advanceMedicalRecordService.getById(amrRelationPrescription.getAdvanceMedicalRecordId());
        if (ObjectUtil.isNotNull(advanceMedicalRecord)) {
            log.error("查询预病历详情失败, advanceMedicalRecordId:{}", amrRelationPrescription.getAdvanceMedicalRecordId());
            return;
        }
        if (ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.WESTERN_MEDICINE.getValue(), advanceMedicalRecord.getMedicalRecordType())
                || ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.CHINESE_MEDICINE.getValue(), advanceMedicalRecord.getMedicalRecordType())) {
            Long accompanyPatientsRecordId = advanceMedicalRecord.getAccompanyPatientsRecordId();
            BdAccompanyQueryRes bdAccompanyQueryRes = assistantFeignPlus.queryBdAccompanyByIdV2(accompanyPatientsRecordId);
            if (ObjectUtil.isNotNull(bdAccompanyQueryRes)) {
                recommendMqService.sendSms(bdAccompanyQueryRes.getPhone(), advanceMedicalRecord.getUcDoctorId(), amrRelationPrescription.getPrescriptionSn());
            }
        } else if (ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.SCALE_CENTER_ADVANCE_MEDICAL_RECORD.getValue(), advanceMedicalRecord.getMedicalRecordType())) {
            Long scaleResultId = advanceMedicalRecord.getScaleResultId();
            // 通过量表测评结果ID查询量表结果记录，获取对应就诊人信息
            List<ScaleCenterResultVO> scaleCenterResultVOList = ucUserFacadePlus.queryScaleCenterResultByResultIds(Collections.singletonList(scaleResultId));
            if (CollectionUtil.isEmpty(scaleCenterResultVOList)) {
                return;
            }
            ScaleCenterResultVO scaleCenterResultVO = scaleCenterResultVOList.get(0);
            // 就诊人ID
            Long writingProfileId = scaleCenterResultVO.getWritingProfileId();
            PatientProfileListCommonDTO dto = new PatientProfileListCommonDTO();
            dto.setPatientProfileIds(Collections.singletonList(writingProfileId));
            dto.setProfileStatus(0);
            List<PatientProfileCommonVO> patientProfileCommonVOList = patientFeignClientPlus.listPatientProfileCommonBatch(dto);
            if (CollectionUtil.isEmpty(patientProfileCommonVOList)) {
                return;
            }
            PatientProfileCommonVO patientProfileCommonVO = patientProfileCommonVOList.get(0);
            if (StrUtil.isNotEmpty(patientProfileCommonVO.getPhone())) {
                recommendMqService.sendSms(patientProfileCommonVO.getPhone(), advanceMedicalRecord.getUcDoctorId(), amrRelationPrescription.getPrescriptionSn());
            }
        }
    }

    /**
     * 以医生身份发起问诊
     *
     * @param groupId
     * @param ucDoctorId
     * @param doctorName
     * @param ucPatientId
     */
    public SimpleCureConsultVO doctorStartConsult(String groupId, Long ucDoctorId, String doctorName, Long ucPatientId) {
        String consultKey = RedisKeyGenerator.genConsultKey(ucDoctorId, ucPatientId);
        String sessionId = RedisUtils.hget(consultKey, ConsultConstant.CONSULT_ID_KEY);
        if (StrUtil.isNotEmpty(sessionId)) {
            log.warn("医患已存在问诊,ucDoctorId:{},ucPatientId:{},sessionId:{}", ucDoctorId, ucPatientId, sessionId);
            return SimpleCureConsultVO.builder().consultId(Long.valueOf(sessionId)).build();
        }
        CureConsultDTO cureConsultDTO = new CureConsultDTO();
        cureConsultDTO.setConsultType(0);
        if (StrUtil.isEmpty(groupId)) {
            groupId = imMessageHandler.getGroupIdByOwnerAndPatientId(ucDoctorId, ucPatientId);
        }
        cureConsultDTO.setGroupId(groupId);
        cureConsultDTO.setDoctorId(StrUtil.toString(ucDoctorId));
        cureConsultDTO.setDoctorName(doctorName);
        cureConsultDTO.setPatientId(UserUtil.getEmUserId(ucPatientId, UserTypeEnum.PATIENT));
        return cureFeignPlus.startConsult(cureConsultDTO);
    }

    /**
     * 判断当前联合处方是治疗方案还是用药建议
     */
    public Integer checkUnionPrescriptionInnerType(String prescriptionSn) {
        if (StrUtil.isEmpty(prescriptionSn)) {
            return UnionPrescriptionInnerEnum.TREATMENT_PLAN.getCode();
        }
        AmrRelationPrescription amrRelationPrescription = amrRelationPrescriptionService.getByInstanceSn(prescriptionSn);
        if (ObjectUtil.isEmpty(amrRelationPrescription)) {
            return UnionPrescriptionInnerEnum.TREATMENT_PLAN.getCode();
        }
        AdvanceMedicalRecord advanceMedicalRecord = advanceMedicalRecordService.getById(amrRelationPrescription.getAdvanceMedicalRecordId());
        if (ObjectUtil.isEmpty(advanceMedicalRecord)
                || ObjectUtil.notEqual(AdvanceMedicalRecordTypeEnum.MEDICATION_RECOMMENDATION.getValue(), advanceMedicalRecord.getMedicalRecordType())
                || ObjectUtil.equals(AdvanceMedicalRecordInformationStateEnum.COMPLETED.getValue(), advanceMedicalRecord.getInformationState())) {
            return UnionPrescriptionInnerEnum.TREATMENT_PLAN.getCode();
        }
        return UnionPrescriptionInnerEnum.MEDICATION_RECOMMENDATION.getCode();
    }

    /**
     * 批量判断联合处方类型（治疗方案/用药建议）
     */
    public Map<String, Integer> queryUnionPrescriptionInnerType(Set<String> parentSnList) {
        if (CollectionUtil.isEmpty(parentSnList)) {
            return Maps.newHashMap();
        }
        // 1. 初始化结果Map，默认全部为治疗方案
        Map<String, Integer> resultMap = parentSnList.stream().collect(Collectors.toMap(sn -> sn, sn -> UnionPrescriptionInnerEnum.TREATMENT_PLAN.getCode()));
        if (ObjectUtil.isEmpty(resultMap)) {
            return resultMap;
        }
        // 2. 批量查询处方关联记录
        List<AmrRelationPrescription> amrRelationPrescriptionList = amrRelationPrescriptionService.getListByInstanceSnList(new ArrayList<>(parentSnList));
        if (CollectionUtil.isEmpty(amrRelationPrescriptionList)) {
            // 无关联记录直接返回默认方案
            return resultMap;
        }
        // 3. 准备批量查询参数
        Set<Long> amrIds = new HashSet<>();
        // 处方sn->关联对象映射
        Map<String, AmrRelationPrescription> snRelationMap = new HashMap<>();
        for (AmrRelationPrescription amrRelationPrescription : amrRelationPrescriptionList) {
            String sn = amrRelationPrescription.getPrescriptionSn();
            snRelationMap.put(sn, amrRelationPrescription);
            amrIds.add(amrRelationPrescription.getAdvanceMedicalRecordId());
        }
        // 4. 批量查询预问诊记录
        Map<Long, AdvanceMedicalRecord> amrMap = advanceMedicalRecordService.listByIds(amrIds).stream().collect(Collectors.toMap(AdvanceMedicalRecord::getId, Function.identity()));
        // 5. 核心判断逻辑
        for (String sn : parentSnList) {
            AmrRelationPrescription relation = snRelationMap.get(sn);
            if (ObjectUtil.isNull(relation)) {
                // 保持默认治疗方案
                continue;
            }
            AdvanceMedicalRecord amr = amrMap.get(relation.getAdvanceMedicalRecordId());
            // 查询不到数据 || 不等于用药建议 || 已完善信息
            if (ObjectUtil.isNull(amr) || ObjectUtil.notEqual(AdvanceMedicalRecordTypeEnum.MEDICATION_RECOMMENDATION.getValue(), amr.getMedicalRecordType())
                    || ObjectUtil.equals(AdvanceMedicalRecordInformationStateEnum.COMPLETED.getValue(), amr.getInformationState())) {
                // 保持默认治疗方案
                continue;
            }
            // 用药建议
            resultMap.put(sn, UnionPrescriptionInnerEnum.MEDICATION_RECOMMENDATION.getCode());
        }
        return resultMap;
    }

    public Map<String, Integer> queryUnionPrescriptionInnerTypeV2(Set<String> parentSnList) {
        if (CollectionUtil.isEmpty(parentSnList)) {
            return Maps.newHashMap();
        }
        // 1. 初始化结果Map，默认全部为治疗方案
        Map<String, Integer> resultMap = parentSnList.stream().collect(Collectors.toMap(sn -> sn, sn -> UnionPrescriptionInnerEnum.TREATMENT_PLAN.getCode()));
        if (ObjectUtil.isEmpty(resultMap)) {
            return resultMap;
        }
        // 2. 批量查询处方关联记录
        List<AmrRelationPrescription> amrRelationPrescriptionList = amrRelationPrescriptionService.getListByInstanceSnList(new ArrayList<>(parentSnList));
        if (CollectionUtil.isEmpty(amrRelationPrescriptionList)) {
            // 无关联记录直接返回默认方案
            return resultMap;
        }
        // 3. 准备批量查询参数
        Set<Long> amrIds = new HashSet<>();
        // 处方sn->关联对象映射
        Map<String, AmrRelationPrescription> snRelationMap = new HashMap<>();
        for (AmrRelationPrescription amrRelationPrescription : amrRelationPrescriptionList) {
            String sn = amrRelationPrescription.getPrescriptionSn();
            snRelationMap.put(sn, amrRelationPrescription);
            amrIds.add(amrRelationPrescription.getAdvanceMedicalRecordId());
        }
        log.info("批量查询处方关联记录：{}", amrIds);
        // 4. 批量查询预问诊记录
        Map<Long, AdvanceMedicalRecord> amrMap = advanceMedicalRecordService.listByIds(amrIds).stream().collect(Collectors.toMap(AdvanceMedicalRecord::getId, Function.identity()));
        // 5. 核心判断逻辑
        for (String sn : parentSnList) {
            AmrRelationPrescription relation = snRelationMap.get(sn);
            if (ObjectUtil.isNull(relation)) {
                // 保持默认治疗方案
                continue;
            }
            AdvanceMedicalRecord amr = amrMap.get(relation.getAdvanceMedicalRecordId());
            // 查询不到数据 || 不等于用药建议 || 已完善信息
            if (ObjectUtil.isNull(amr) || ObjectUtil.notEqual(AdvanceMedicalRecordTypeEnum.MEDICATION_RECOMMENDATION.getValue(), amr.getMedicalRecordType())) {
                // 保持默认治疗方案
                continue;
            }
            // 用药建议
            resultMap.put(sn, UnionPrescriptionInnerEnum.MEDICATION_RECOMMENDATION.getCode());
        }
        return resultMap;
    }

    public List<AmrRelationAndAdvanceRecordVO> queryAmrRelationAndAdvanceRecordVOList(Set<String> parentSnList) {
        if (CollUtil.isEmpty(parentSnList)) {
            return Lists.newArrayList();
        }
        List<AmrRelationPrescription> amrRelationPrescriptionList = amrRelationPrescriptionService.getListByInstanceSnList(new ArrayList<>(parentSnList));
        if (CollUtil.isEmpty(amrRelationPrescriptionList)) {
            return Lists.newArrayList();
        }
        List<Long> advIds = amrRelationPrescriptionList.stream().map(AmrRelationPrescription::getAdvanceMedicalRecordId).collect(Collectors.toList());
        log.info("批量查询预问诊记录：{}", advIds);
        List<AdvanceMedicalRecord> advanceMedicalRecords = advanceMedicalRecordService.listByIds(advIds);
        Map<Long, AdvanceMedicalRecord> advanceMedicalRecordMap = advanceMedicalRecords.stream().collect(toMap(AdvanceMedicalRecord::getId, e -> e, (e1, e2) -> e1));

        return amrRelationPrescriptionList.stream()
                .map(e -> {
                    AmrRelationAndAdvanceRecordVO amrRelationAndAdvanceRecordVO = new AmrRelationAndAdvanceRecordVO();
                    amrRelationAndAdvanceRecordVO.setAmrId(e.getId());
                    amrRelationAndAdvanceRecordVO.setAdvanceMedicalRecordId(e.getAdvanceMedicalRecordId());
                    amrRelationAndAdvanceRecordVO.setPrescriptionSn(e.getPrescriptionSn());
                    amrRelationAndAdvanceRecordVO.setSendState(e.getSendState());
                    amrRelationAndAdvanceRecordVO.setReceiveState(e.getReceiveState());
                    amrRelationAndAdvanceRecordVO.setDoctorId(e.getDoctorId());
                    amrRelationAndAdvanceRecordVO.setUcDoctorId(e.getUcDoctorId());
                    amrRelationAndAdvanceRecordVO.setPatientId(e.getPatientId());
                    amrRelationAndAdvanceRecordVO.setUcPatientId(e.getUcPatientId());
                    amrRelationAndAdvanceRecordVO.setShareType(e.getShareType());
                    amrRelationAndAdvanceRecordVO.setSharePhone(e.getSharePhone());
                    AdvanceMedicalRecord advanceMedicalRecord = advanceMedicalRecordMap.get(e.getAdvanceMedicalRecordId());
                    if (advanceMedicalRecord != null) {
                        amrRelationAndAdvanceRecordVO.setAccompanyPatientsRecordId(advanceMedicalRecord.getAccompanyPatientsRecordId());
                        amrRelationAndAdvanceRecordVO.setMedicalRecordtype(advanceMedicalRecord.getMedicalRecordType());
                        amrRelationAndAdvanceRecordVO.setRecordState(advanceMedicalRecord.getRecordState());
                        amrRelationAndAdvanceRecordVO.setInformationState(advanceMedicalRecord.getInformationState());
                    }
                    return amrRelationAndAdvanceRecordVO;
                }).collect(Collectors.toList());
    }

    /**
     * 用药建议——处理复诊预约（从预保存 -> 实际保存）
     *
     * @param recom
     */
    public void doSaveReserveInfoForMedicationAdvice(MedicationRecom recom) {
        try {
            // 处理复诊预约相关信息
            log.info("doSaveReserveInfoForMedicationAdvice recomId={}, 西药处方开具（审核通过），开始处理复诊预约相关内容", recom.getId());
            // 先将之前预保存的记录修改为真正的保存成功，并返回复诊预约信息   根据复诊预约信息处理发送的卡片
            CureReserveInfoResponse reserveInfo = this.saveReserveInfo(recom.getUcDoctorId(), recom.getUcPatientId(), recom.getId(), recom);
            if (reserveInfo == null) {
                log.info("saveReserveInfo recomId={}, 未查询到复诊预约相关信息, 保持原逻辑发送无复诊信息的处方审核通过卡片", recom.getId());
            }
        } catch (Exception e) {
            log.error("doSaveReserveInfoForMedicationAdvice recomId={}, revisitRemindInfoBO={}, 处方开具（审核通过）,处理异常", recom.getId(), e);
        }
    }

    /**
     * 获取下一个预病历
     *
     * @param advanceMedicalRecordId
     * @return
     */
    public PendingProcessingAmrVO getNextAdvanceMedicalRecord(Long advanceMedicalRecordId) {
        log.info("获取下一个待处理预病历,advanceMedicalRecordId:{}", advanceMedicalRecordId);
        if (ObjectUtil.isNull(advanceMedicalRecordId)) {
            return null;
        }
        PendingProcessingAmrVO amrVO = new PendingProcessingAmrVO();
        amrVO.setAdvanceMedicalRecordId(advanceMedicalRecordId);
        BacklogVO nextBackLogInfo = doctorAssistantRemotePlus.getNextBackLogInfo(BacklogBusinessTypeEnum.PRE_PRESCRIPTION_WAIT_AUDIT.getValue(), advanceMedicalRecordId);
        if (ObjectUtil.isNotNull(nextBackLogInfo)) {
            AdvanceMedicalRecord nextAdvanceMedicalRecord = advanceMedicalRecordService.getById(nextBackLogInfo.getBusinessId());
            amrVO.setNextAdvanceMedicalRecordId(Optional.ofNullable(nextAdvanceMedicalRecord).map(AdvanceMedicalRecord::getId).orElse(null));
            amrVO.setMedicalRecordType(Optional.ofNullable(nextAdvanceMedicalRecord).map(AdvanceMedicalRecord::getMedicalRecordType).orElse(null));
        }
        return amrVO;
    }

    public void updateInstanceServicePolicyForAdvance(Object vo, String parentInstanceSn) {
        log.info("用药建议优先保存金额数据，后续审核重新计算，入参vo:{}", vo);
        if (vo instanceof RecomParamVO) {
            updatePolicyLogic((RecomParamVO) vo, parentInstanceSn);
        } else if (vo instanceof ChineseMedicinePrescriptionAddVO) {
            updatePolicyLogic((ChineseMedicinePrescriptionAddVO) vo, parentInstanceSn);
        }
    }

    private void updatePolicyLogic(RecomParamVO vo, String parentInstanceSn) {
        processFeeLogic(
                vo.getAdvanceMedicalRecordType(),
                vo.getDrugFee(),
                vo.getPolicyPreferentialFee(),
                vo.getFinalServicePackageFee(),
                parentInstanceSn
        );
    }

    private void updatePolicyLogic(ChineseMedicinePrescriptionAddVO vo, String parentInstanceSn) {
        processFeeLogic(
                vo.getAdvanceMedicalRecordType(),
                vo.getDrugFee(),
                vo.getPolicyPreferentialFee(),
                vo.getFinalServicePackageFee(),
                parentInstanceSn
        );
    }

    public void processFeeLogic(Integer advanceMedicalRecordType, BigDecimal drugFee, BigDecimal policyPreferentialFee,
                                BigDecimal finalServicePackageFee, String parentInstanceSn) {
        log.info("用药建议优先保存金额数据，后续审核重新计算，drugFee:{}, policyPreferentialFee:{}, finalServicePackageFee:{}, parentInstanceSn:{}", drugFee, policyPreferentialFee, finalServicePackageFee, parentInstanceSn);
        if (ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.MEDICATION_RECOMMENDATION.getValue(), advanceMedicalRecordType)) {
            // 提前计算常用值和转换结果
            final boolean hasDrugFee = ObjectUtil.isNotNull(drugFee);
            final boolean hasPreferentialFee = ObjectUtil.isNotNull(policyPreferentialFee);
            final boolean hasPackageFee = ObjectUtil.isNotNull(finalServicePackageFee);

            BigDecimal drugFeeFen = hasDrugFee ? NumberUtil.toBigDecimal(BigDecimalUtil.Y2F(drugFee)) : BigDecimal.ZERO;
            BigDecimal preferentialFeeFen = hasPreferentialFee ? NumberUtil.toBigDecimal(BigDecimalUtil.Y2F(policyPreferentialFee)) : BigDecimal.ZERO;
            BigDecimal packageFeeFen = hasPackageFee ? NumberUtil.toBigDecimal(BigDecimalUtil.Y2F(finalServicePackageFee)) : BigDecimal.ZERO;

            // 计算中间结果
            BigDecimal policyFeeFen = null;
            if (hasPackageFee && hasPreferentialFee) {
                policyFeeFen = packageFeeFen.subtract(preferentialFeeFen);
            }

            BigDecimal treatmentPlanFeeFen = null;
            if (hasDrugFee && hasPackageFee && hasPreferentialFee) {
                treatmentPlanFeeFen = drugFeeFen.add(policyFeeFen);
            }

            LambdaUpdateWrapper<PrescriptionInstanceServicePolicyEntity> wrapper = new LambdaUpdateWrapper<>();
            wrapper.eq(PrescriptionInstanceServicePolicyEntity::getInstanceSn, parentInstanceSn)
                    .eq(PrescriptionInstanceServicePolicyEntity::getDelFlag, DelFlagEnum.NO.getValue());
            if (hasDrugFee) {
                wrapper.set(PrescriptionInstanceServicePolicyEntity::getMedicineFee, drugFeeFen);
            }
            if (hasPreferentialFee) {
                wrapper.set(PrescriptionInstanceServicePolicyEntity::getServiceRoundOffFee, preferentialFeeFen);
            }
            if (hasPackageFee) {
                wrapper.set(PrescriptionInstanceServicePolicyEntity::getServicePackageFee, packageFeeFen);
            }
            if (policyFeeFen != null) {
                wrapper.set(PrescriptionInstanceServicePolicyEntity::getPolicyFee, policyFeeFen);
            }
            if (treatmentPlanFeeFen != null) {
                wrapper.set(PrescriptionInstanceServicePolicyEntity::getTreatmentPlanFee, treatmentPlanFeeFen);
            }
            instanceServicePolicyService.update(wrapper);
        }
    }

    public void tryRecomSignRetry(Long recomId, Long delaySeconds) {
        log.info("处方签名异常重试,recomId:{}", recomId);
        ConsultMqMsg consultMqMsg = ConsultMqMsg.builder().recomId(recomId).build();
        mqMessageHandler.sendSelfDefineDelayMsg(recomSignRetry, null, delaySeconds, consultMqMsg);
    }

    public void sendMedicationRecommendationEsign(String prescriptionSn, Long advanceMedicationRecordId) {
        log.info("发送MQ处理用药建议处方签署业务，prescriptionSn:{}, advanceMedicationRecordId:{}", prescriptionSn, advanceMedicationRecordId);
        MedicationRecommendationEsignMqMsg medicationRecommendationEsignMqMsg = MedicationRecommendationEsignMqMsg.builder()
                .medicationRecommendationId(advanceMedicationRecordId)
                .parentInstanceSn(prescriptionSn)
                .build();
        mqMessageHandler.sendMsg(mqTopicConfig.getMedicationRecommendationEsignTopic(), mqTopicConfig.getMedicationRecommendationEsignTag(), medicationRecommendationEsignMqMsg);
    }

    /**
     * 获取客服电话（五要素的）
     * @return
     */
    public String getMobilePhone() {
        return patientFacadePlus.getMobile();
    }

    /**
     * 为了客户端展示
     */
    public Map<String, Object> buildSettingBodyMap() {
        return ImMsgUtil.loadMultipleSettings(
                org.apache.commons.lang3.tuple.Pair.of(ImMsgConstant.BODY_VISIBLE_SETTING, recommendCommonConfig.getGeneratePrescriptionVisibleSetting()),
                org.apache.commons.lang3.tuple.Pair.of(ImMsgConstant.BODY_RED_DOT_REMINDER_SETTING, recommendCommonConfig.getGeneratePrescriptionRedDotReminderSetting())
        );
    }

    /**
     * 构建额外配置（为了入库）
     */
    public Map<String, Object> buildSettingExtMap() {
        Map<String, Object> extMap = new HashMap<>();
        extMap.put(ImMsgConstant.EXT_VISIBLE_SETTING, recommendCommonConfig.getGeneratePrescriptionVisibleSetting());
        extMap.put(ImMsgConstant.EXT_RED_DOT_REMINDER_SETTING, recommendCommonConfig.getGeneratePrescriptionRedDotReminderSetting());
        return extMap;
    }

    public void updatePreAuditMsgByMsgId(String msgId, String groupId, PrescriptionInstanceMessage prescriptionInstanceMessage) {
        log.info("发送处方审核通过定向消息,msgId:{}, groupId:{}", msgId, groupId);
        if (StrUtil.isEmpty(msgId)) {
            log.error("修改处方审核消息id不能为空");
            return;
        }
        ImPreAuditMsgDTO imPreAuditMsgDTO = ImPreAuditMsgDTO.builder()
                .childPrescriptionInstanceInfos(JSONUtil.toList(prescriptionInstanceMessage.getChildPrescriptionInstanceInfos(), ImPreAuditMsgDTO.ChildPrescriptionInstanceInfo.class))
                .auditStatus(1).msgId(Long.valueOf(msgId)).reserveId(prescriptionInstanceMessage.getReserveId()).build();
        imRemotePlus.updatePreAuditMsgByMsgId(imPreAuditMsgDTO);
        //发送透传
        CmdMessageDTO cmdMessageDTO = new CmdMessageDTO();
        cmdMessageDTO.setChatType("chatgroups");
        cmdMessageDTO.setTo(groupId);
        cmdMessageDTO.setAction(MsgTypeEnum.CMD_UPDATE_PRESCRIPTION_AUDIT_STATUS.getBusinessType());
        Map<String, Object> data = new HashMap<>();
        data.put("auditStatus", "1");
        data.put("msgId", msgId);
        data.put("reserveId", prescriptionInstanceMessage.getReserveId());
        cmdMessageDTO.setData(data);
        MsgVO msgVO = imRemotePlus.sendCmdMessage(cmdMessageDTO);
        log.info("发送透传修改处方im审核消息成功,sourceMSgId:{}, cmdMsgId:{}", msgId, msgVO.getMsgId());

        // 生成患者待支付待办 + 3天失效MQ
        patientBacklogHandler.sendCreatePrescriptionUnpaidBacklogMq(prescriptionInstanceMessage.getUcPatientId(), prescriptionInstanceMessage.getUcDoctorId(), prescriptionInstanceMessage.getParentInstanceSn());

    }

    private DirectedMessageDTO builidPreAuditDirectedMessageDto(PrescriptionInstanceMessage prescriptionInstanceMessage, String groupId, List<String> groupMember) {
        DirectedMessageDTO directedMessageDTO = new DirectedMessageDTO();
        directedMessageDTO.setFrom(UserUtil.getEmUserId(prescriptionInstanceMessage.getUcDoctorId(), UserTypeEnum.DOCTOR));
        Map<String, Object> dataMap = BeanUtil.beanToMap(prescriptionInstanceMessage, false, false);
        Map<String, Object> settingBodyMap = recomUtil.buildSettingBodyMap();
        dataMap.putAll(settingBodyMap);
        directedMessageDTO.setData(dataMap);
        directedMessageDTO.setMsgType(MsgTypeEnum.PRESCRIPTION_INSTANCE.getBusinessType());
        directedMessageDTO.setTo(groupId);
        directedMessageDTO.setUsers(groupMember);
        directedMessageDTO.setImVisibleSetting(recommendCommonConfig.getGeneratePrescriptionVisibleSetting());
        directedMessageDTO.setImRedDotReminderSetting(recommendCommonConfig.getGeneratePrescriptionRedDotReminderSetting());
        return directedMessageDTO;
    }

    public Long getPatientProfileId(Long ucDoctorId, Long patientId, Long ucPatientId) {
        log.info("开处方 获取就诊人信息, ucDoctorId:{}, patientId:{}, ucPatientId={}", ucDoctorId, patientId, ucPatientId);
        if ((patientId == null || patientId <= 0) && (ucPatientId == null || ucPatientId <= 0)) {
            log.warn("Invalid patientId and ucPatientId 患者id为空, 快速返回0 查询就诊人失败 ucDoctorId={}, patientId: {}, ucPatientId: {}", ucDoctorId, patientId, ucPatientId);
            return 0L;
        }

        PatientProfileCommonVO profileInfo = patientFeignClientPlus.getBusinessPatientProfileInfo(new PatientProfileBusinessDTO()
                .setSortType(PatientProfileBusinessDTO.SORT_TYPE_ALL).setUcDoctorId(ucDoctorId)
                .setUcPatientId(ucPatientId).setPatientId(patientId));
        if (profileInfo != null && profileInfo.getPatientProfileId() != null) {
            return profileInfo.getPatientProfileId();
        }
        return 0L;
    }

    public void doHandlePatientProfileId(MedicationRecom medicationRecom, PrescriptionInstanceRelation parentInstanceRelation) {
        if (medicationRecom.getPatientProfileId() == null || medicationRecom.getPatientProfileId() <= 0) {
            medicationRecom.setPatientProfileId(this.getPatientProfileId(medicationRecom.getUcDoctorId(), medicationRecom.getPatientId(), medicationRecom.getUcPatientId()));
        }
        parentInstanceRelation.setPatientProfileId(medicationRecom.getPatientProfileId());
    }

    public void doHandlePatientProfileIdAndVo(MedicationRecom medicationRecom, PrescriptionInstanceRelation instanceRelation, ChineseMedicinePrescriptionAddVO vo) {
        if (medicationRecom.getPatientProfileId() == null || medicationRecom.getPatientProfileId() <= 0) {
            if (vo.getPatientProfileId() == null || vo.getPatientProfileId() <= 0) {
                vo.setPatientProfileId(this.getPatientProfileId(medicationRecom.getUcDoctorId(), medicationRecom.getPatientId(), medicationRecom.getUcPatientId()));
            }
            medicationRecom.setPatientProfileId(vo.getPatientProfileId());
        }
        instanceRelation.setPatientProfileId(medicationRecom.getPatientProfileId());
    }


    public void doHandlePatientProfileIdAndVo(MedicationRecom medicationRecom, PrescriptionInstanceRelation instanceRelation, RecomParamVO vo) {
        if (medicationRecom.getPatientProfileId() == null || medicationRecom.getPatientProfileId() <= 0) {
            if (vo.getPatientProfileId() == null || vo.getPatientProfileId() <= 0) {
                vo.setPatientProfileId(this.getPatientProfileId(medicationRecom.getUcDoctorId(), medicationRecom.getPatientId(), medicationRecom.getUcPatientId()));
            }
            medicationRecom.setPatientProfileId(vo.getPatientProfileId());
        }
        instanceRelation.setPatientProfileId(medicationRecom.getPatientProfileId());
    }

    public void doHandlePatientProfileId(DrHealthPrescription prescription, PrescriptionInstanceRelation instanceRelation) {
        if (prescription.getPatientProfileId() == null || prescription.getPatientProfileId() == 0) {
            prescription.setPatientProfileId(this.getPatientProfileId(prescription.getUcDoctorId(), prescription.getPatientId(), prescription.getUcPatientId()));
        }
        instanceRelation.setPatientProfileId(prescription.getPatientProfileId());
    }

    public void doHandlePatientProfileId(AddInstanceRelationDTO dto, PrescriptionInstanceRelation relation) {
        Long patientProfileId = this.getPatientProfileId(dto.getUcDoctorId(), dto.getPatientId(), dto.getUcPatientId());
        relation.setPatientProfileId(patientProfileId);
    }

    public void checkAndSetPatientProfileId(HealthPrescriptionParam param, Long ucDoctorId, Long patientId, Long ucPatientId) {
        if (param.getPatientProfileId() == null || param.getPatientProfileId() <= 0) {
            param.setPatientProfileId(this.getPatientProfileId(ucDoctorId, patientId, ucPatientId));
        }
    }

    public void checkAndSetPatientProfileId(RecomParamVO vo, Long ucDoctorId, Long patientId, Long ucPatientId) {
        if (vo.getPatientProfileId() == null || vo.getPatientProfileId() <= 0) {
            vo.setPatientProfileId(this.getPatientProfileId(ucDoctorId, patientId, ucPatientId));
        }
    }

    public void checkAndSetPatientProfileId(ChineseMedicinePrescriptionAddVO addVO) {
        if (addVO.getPatientProfileId() == null || addVO.getPatientProfileId() <= 0) {
            addVO.setPatientProfileId(this.getPatientProfileId(addVO.getUcDoctorId(), addVO.getPatientId(), addVO.getUcPatientId()));
        }
    }

    public void checkAndSetPatientProfileId(HealthPrescriptionParam param, DrHealthPrescription prescription, Long ucDoctorId, Long patientId, Long ucPatientId) {
        if (prescription.getPatientProfileId() == null || prescription.getPatientProfileId() <= 0) {
            if (param.getPatientProfileId() == null || param.getPatientProfileId() <= 0) {
                param.setPatientProfileId(this.getPatientProfileId(ucDoctorId, patientId, ucPatientId));
            }
            prescription.setPatientProfileId(param.getPatientProfileId());
        }
    }

    public void checkAndSetPatientProfileId(ChineseMedicinePrescriptionAddVO vo, Long ucDoctorId, Long patientId, Long ucPatientId) {
        if (vo.getPatientProfileId() == null || vo.getPatientProfileId() <= 0) {
            vo.setPatientProfileId(this.getPatientProfileId(ucDoctorId, patientId, ucPatientId));
        }
    }

    public void checkAndSetPatientProfileId(DrHealthPrescription prescription, Long ucDoctorId, Long patientId, Long ucPatientId, HealthPrescriptionParam param) {
        if (prescription.getPatientProfileId() == null || prescription.getPatientProfileId() <= 0) {
            if (param.getPatientProfileId() == null || param.getPatientProfileId() <= 0) {
                param.setPatientProfileId(this.getPatientProfileId(ucDoctorId, patientId, ucPatientId));
            }
            prescription.setPatientProfileId(param.getPatientProfileId());
        }
    }

    public void checkAndSetPatientProfileId(ChineseMedicinePrescriptionAddVO vo, MedicationRecom recom, Long ucDoctorId, Long patientId, Long ucPatientId) {
        if (recom.getPatientProfileId() == null || recom.getPatientProfileId() <= 0) {
            if (vo.getPatientProfileId() == null || vo.getPatientProfileId() <= 0) {
                vo.setPatientProfileId(this.getPatientProfileId(ucDoctorId, patientId, ucPatientId));
            }
            recom.setPatientProfileId(vo.getPatientProfileId());
        }
    }

    public void checkAndSetPatientProfileId(MedicationRecom recom, Long ucDoctorId, Long patientId, Long ucPatientId, RecomParamVO vo) {
        if (recom.getPatientProfileId() == null || recom.getPatientProfileId() <= 0) {
            if (vo.getPatientProfileId() == null || vo.getPatientProfileId() <= 0) {
                vo.setPatientProfileId(this.getPatientProfileId(ucDoctorId, patientId, ucPatientId));
            }
            recom.setPatientProfileId(vo.getPatientProfileId());
        }
    }

    public PatientProfileCommonVO selectAndGetPatientProfileCommonVO(Long ucPatientId, Long patientProfileId, List<Long> ucPatientIds) {
        log.info("selectAndGetPatientProfileCommonVO ucPatientId: {}, patientProfileId: {}, ucPatientIds: {}", ucPatientId, patientProfileId, ucPatientIds);
        List<PatientProfileCommonVO> patientProfileCommonVOS = listPatientProfileCommonBatch(ucPatientId, ucPatientIds);
        return getPatientProfileCommonVO(ucPatientId, patientProfileId, patientProfileCommonVOS);
    }


    public List<PatientProfileCommonVO> listPatientProfileCommonBatch(Long ucPatientId, List<Long> ucPatientIds) {
        if (ucPatientIds == null) {
            ucPatientIds = new ArrayList<>();
        }
        ucPatientIds.add(ucPatientId);
        ucPatientIds = ucPatientIds.stream().filter(i -> i != null && i > 0).distinct().collect(Collectors.toList());
        if (CollectionUtil.isEmpty(ucPatientIds)) {
            log.error("listPatientProfileCommonBatch ucPatientIds is empty 患者id为空");
            return Collections.emptyList();
        }

        PatientProfileListCommonDTO patientProfileListCommonDTO = new PatientProfileListCommonDTO().setUcPatientIds(ucPatientIds);
        return patientFeignClientPlus.listPatientProfileCommonBatch(patientProfileListCommonDTO);
    }

    public PatientProfileCommonVO getPatientProfileCommonVO(Long ucPatientId, Long patientProfileId, List<PatientProfileCommonVO> profileCommonVOS) {
        if (CollectionUtil.isEmpty(profileCommonVOS)) {
            return null;
        }
        PatientProfileCommonVO vo = profileCommonVOS.stream().filter(t -> t.getPatientProfileId().equals(patientProfileId)).findAny().orElse(null);
        if (vo == null) {
            vo = profileCommonVOS.stream().filter(t -> t.getUcPatientId().equals(ucPatientId))
                    .filter(t -> t.getRelation().equals(PatientProfileRelationTypeEnum.SELF.getCode())).findAny().orElse(null);
        }
        return vo;
    }

    public boolean checkEffectPatientProfile(Long patientProfileId, List<PatientProfileCommonVO> profileCommonVOS) {
        if (patientProfileId == null || patientProfileId <= 0) {
            // 没传时 默认校验成功
            return true;
        }
        boolean result = profileCommonVOS.stream().anyMatch(vo -> patientProfileId.equals(vo.getPatientProfileId()));
        if (!result) {
            log.error("checkEffectPatientProfile patientProfileId:{} not exist", patientProfileId);
        }
        return result;
    }

    public void commonFillPatientProfileVO(List<HealthPrescriptionProductVO> healthPrescriptionProductVoList) {
        if (CollectionUtil.isEmpty(healthPrescriptionProductVoList)) {
            return;
        }

        List<HealthPrescriptionProductVO> toFillData = healthPrescriptionProductVoList.stream().filter(i -> i.getPatientProfileCommonVO() == null).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(toFillData)) {
            List<Long> ucPatientIds = toFillData.stream().map(HealthPrescriptionProductVO::getUcPatientId).distinct().collect(Collectors.toList());
            List<PatientProfileCommonVO> profileCommonVOS = listPatientProfileCommonBatch(null, ucPatientIds);
            toFillData.forEach(vo -> vo.setPatientProfileCommonVO(getPatientProfileCommonVO(vo.getUcPatientId(), vo.getPatientProfileId(), profileCommonVOS)));
        }
    }

    public List<Long> getSearchPatientProfileIds(ListRecommendByParamDTO listRecommendByParamDTO) {
        log.info("getSearchPatientProfileIds listRecommendByParamDTO: {}", listRecommendByParamDTO);
        if (listRecommendByParamDTO == null || StrUtil.isBlank(listRecommendByParamDTO.getPatientProfileSearchKey())) {
            return Collections.emptyList();
        }
        Set<Long> ucPatientIds = listRecommendByParamDTO.getUcPatientIds();
        Set<Long> ucDoctorIds = listRecommendByParamDTO.getUcDoctorIds();
        if (CollectionUtil.isEmpty(ucDoctorIds)) {
            ucDoctorIds = new HashSet<>();
        }
        if (CollectionUtil.isNotEmpty(listRecommendByParamDTO.getDoctorIds())) {
            List<DoctorVO> doctorVOS = doctorFacadePlus.selectDoctorByIds(new ArrayList<>(listRecommendByParamDTO.getDoctorIds()));
            if (CollectionUtil.isNotEmpty(doctorVOS)) {
                ucDoctorIds.addAll(doctorVOS.stream().map(DoctorVO::getUcUserId).collect(Collectors.toSet()));
            }
        }
        return patientFeignClientPlus.searchPatientProfileIds(new PatientProfileSearchDTO()
                .setUcPatientIds(new ArrayList<>(ucPatientIds)).setUcDoctorIds(new ArrayList<>(ucDoctorIds))
                .setPatientProfileSearchKey(listRecommendByParamDTO.getPatientProfileSearchKey()));
    }

    public List<Long> getSearchPatientProfileIds(String patientProfileSearchKey, Long ucDoctorId, Long ucPatientId) {
        log.info("getSearchPatientProfileIds patientProfileSearchKey: {}, ucDoctorId={}, ucPatientId={}", patientProfileSearchKey, ucDoctorId, ucPatientId);
        if (StrUtil.isBlank(patientProfileSearchKey)) {
            return Collections.emptyList();
        }
        return patientFeignClientPlus.searchPatientProfileIds(new PatientProfileSearchDTO()
                .setUcPatientId(ucPatientId).setUcDoctorId(ucDoctorId)
                .setPatientProfileSearchKey(patientProfileSearchKey));
    }

    public PatientProfileCommonVO getBusinessPatientProfileInfo(Long patientId) {
        Long ucDoctorId = 0L;
        if (AccountTypeEnum.isDoctor(UserUtil.getRole())) {
            ucDoctorId = UserUtil.getUserId();

        }

        return patientFeignClientPlus.getBusinessPatientProfileInfo(new PatientProfileBusinessDTO()
                .setPatientId(patientId).setUcDoctorId(ucDoctorId).setSortType(PatientProfileBusinessDTO.SORT_TYPE_ALL));
    }

    public PatientProfileCommonVO getBusinessPatientProfileInfoSortDefault(Long ucPatientId, Long ucDoctorId) {

        try {
            log.info("getBusinessPatientProfileInfo ucPatientId: {}, ucDoctorId: {}", ucPatientId, ucDoctorId);
            if  (ucPatientId == null && ucDoctorId == null) {
                return new PatientProfileCommonVO();
            }
            PatientProfileBusinessDTO dto = new  PatientProfileBusinessDTO();
            dto.setUcDoctorId(ucDoctorId).setUcPatientId(ucPatientId).setSortType(PatientProfileBusinessDTO.SORT_TYPE_DEFAULT);

            PatientProfileCommonVO info = patientFeignClientPlus.getBusinessPatientProfileInfo(dto);
            log.info("getBusinessPatientProfileInfo info: {}", info);
            return info;
        } catch (Exception e) {
            log.error("getBusinessPatientProfileInfo error: {}", e.getMessage());
        }
        return new PatientProfileCommonVO();
    }



    /**
     * 校验patientProfileId 和 ucPatientId 匹配 并且 patientProfileId 状态正常 未被禁用
     *
     * @param ucPatientId
     * @param patientProfileId
     * @return
     */
    public boolean checkPatientProfileIdEffect(Long ucPatientId, Long patientProfileId) {
        List<PatientProfileCommonVO> patientProfileCommonVOS = this.listPatientProfileCommonBatch(ucPatientId, null);
        if (CollectionUtil.isNotEmpty(patientProfileCommonVOS)) {
            // 兼容处理 未处理的数据 不校验  稳定后不需要这段代码
            if (patientProfileId == null || patientProfileId <= 0) {
                return true;
            }
            List<PatientProfileCommonVO> profileVOS = patientProfileCommonVOS.stream()
                    .filter(i -> i != null && i.getPatientProfileId() != null)
                    .filter(i -> Objects.equals(i.getPatientProfileId(), patientProfileId))
                    .filter(i -> i.getProfileStatus() == 0)
                    .collect(Collectors.toList());
            return CollectionUtil.isNotEmpty(profileVOS);
        }

        // 当没数据时 暂时不报错  让业务先继续
        log.error("异常就诊人数据 checkPatientProfileIdEffect ucPatientId:{} not exist, patientProfileId={}", ucPatientId, patientProfileId);
        return true;
    }

//    public boolean checkPatientProfileIdEffect(String parentInstanceSn) {
//        if (StrUtil.isEmpty(parentInstanceSn)) {
//            // 为空说明不是医生续方
//            return true;
//        }
//        // 医生续方时  查询父处方信息  校验就诊人是否被删除
//        PrescriptionInstanceRelation parentInstanceRelation = instanceRelationService.queryByInstanceSn(parentInstanceSn);
//        if (parentInstanceRelation != null) {
//            return this.checkPatientProfileIdEffect(parentInstanceRelation.getUcPatientId(), parentInstanceRelation.getPatientProfileId());
//        }
//        return true;
//    }

    /**
     * 返回 -1 说明校验有问题
     * 返回 0 说明不需要校验  或者校验无问题
     * 返回 > 0 返回有效的就诊人id
     * @param parentInstanceSn
     * @return
     */
    public Long getEffectPatientProfileId(String parentInstanceSn) {
        // 为空说明不是医生续方  不需要校验
        if (StrUtil.isNotEmpty(parentInstanceSn)) {
            // 医生续方时  查询父处方信息  校验就诊人是否被删除
            PrescriptionInstanceRelation parentInstanceRelation = instanceRelationService.queryByInstanceSn(parentInstanceSn);
            if (parentInstanceRelation != null) {
                if (parentInstanceRelation.getPatientProfileId() != null && parentInstanceRelation.getPatientProfileId() > 0) {
                    return parentInstanceRelation.getPatientProfileId();
                }
                // 兜底方案 取本人
                PatientProfileCommonVO vo = selectAndGetPatientProfileCommonVO(parentInstanceRelation.getUcPatientId(), 0L, null);
                if (vo != null) {
                    log.info("医生续方时, 取被续方的就诊人id, 由于数据处理, 此处兼容处理成本人就诊人 parentInstanceSn={}, patientProfileId={}", parentInstanceRelation, vo.getPatientProfileId());
                    return vo.getPatientProfileId();
                }
            }
        }
        return 0L;
    }

    public void doHandleCloseIntelligent(Long ucDoctorId, Long ucPatientId, List<String> sceneCodeList) {
        log.info("处理AI智能处方关闭,ucDoctorId:{},ucPatientId:{}, sceneCodeList={}", ucDoctorId, ucPatientId, sceneCodeList);
        if (ucDoctorId == null || ucPatientId == null || ucDoctorId <= 0 || ucPatientId <= 0) {
            log.info("AI智能处方关闭 医患信息不完整, 无法处理关闭智能体, 直接结束");
            return;
        }
        if (CollectionUtil.isEmpty(sceneCodeList)) {
            log.info("AI智能处方关闭 关闭场景参数不完整, 无法处理关闭智能体, 直接结束");
            return;
        }

        AiSceneRequest aiSceneRequest = AiSceneRequest.builder().doctorUserId(ucDoctorId).patientUserId(ucPatientId)
                .sceneCodes(sceneCodeList).openState(YesNoEnum.YES.getValue()).build();
        Boolean sceneClose = aiAssistantFeignPlus.aiSceneClose(aiSceneRequest);
        log.info("处理AI智能处方关闭, 结果: {}, ucDoctorId:{},ucPatientId:{}, sceneCodeList={}", sceneClose, ucDoctorId, ucPatientId, sceneCodeList);
    }

    public void doHandleCloseIntelligentFollowup(Long ucDoctorId, Long ucPatientId) {
        List<String> sceneCodeList = Arrays.asList(AiSceneCodeWorkOrderTypeEnum.FOLLOWUP_TRACK_ISSUANCE.getName(), AiSceneCodeWorkOrderTypeEnum.FOLLOWUP_REMINDER_ISSUANCE.getName());
        doHandleCloseIntelligent(ucDoctorId, ucPatientId, sceneCodeList);
    }

    public void doHandleCloseIntelligentSupplementMedicalRecord(Long ucDoctorId, Long ucPatientId) {
        List<String> sceneCodeList = Arrays.asList(AiSceneCodeWorkOrderTypeEnum.SUPPLEMENT_MEDICAL_RECORD_ISSUANCE.getName());
        doHandleCloseIntelligent(ucDoctorId, ucPatientId, sceneCodeList);
    }
}
