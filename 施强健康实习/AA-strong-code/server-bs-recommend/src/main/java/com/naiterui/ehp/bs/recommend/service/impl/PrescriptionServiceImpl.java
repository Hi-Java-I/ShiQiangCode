package com.naiterui.ehp.bs.recommend.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.lang.Pair;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.ancun.netsign.model.ApiRespBody;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.constant.HealthLogConstant;
import com.drstrong.health.common.constant.PrescriptionConstant;
import com.drstrong.health.common.dto.ApplicationRecordDTO;
import com.drstrong.health.common.dto.RequireMedicationCycleDTO;
import com.drstrong.health.common.dto.cure.CureReserveDTO;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.log.HealthLog;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.prescription.MergeRecomListRequest;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.common.request.prescription.QuerySimpleByInstanceIdRequest;
import com.drstrong.health.common.response.bd.PatientPrescriptionInfoVO;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.response.prescription.ReasonablePharmacyResponse;
import com.drstrong.health.common.vo.MedicineDetailVO;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.common.vo.prescription.PrescriptionSkuVO;
import com.drstrong.health.common.vo.prescription.UnitePrescriptionDetailVO;
import com.drstrong.health.common.vo.recom.MergeRecomListResultVO;
import com.drstrong.health.common.vo.recom.PrescriptionEffectivenessSimpleVO;
import com.drstrong.health.common.vo.recom.QueryEffectiveRecommendVO;
import com.drstrong.health.followup.remote.api.FollowupServiceApi;
import com.drstrong.health.followup.remote.domain.dto.FollowUpCheckNewDTO;
import com.drstrong.health.followup.remote.domain.dto.FollowupPlanBySerialNumsDTO;
import com.drstrong.health.followup.remote.domain.vo.CheckNewFollowUpCard;
import com.drstrong.health.followup.remote.domain.vo.FollowupPlanBySerialNumsVO;
import com.drstrong.health.order.constants.enums.DelFlagEnum;
import com.drstrong.health.order.constants.enums.PrescriptionTypeEnum;
import com.drstrong.health.order.model.dto.OrderInfoDTO;
import com.drstrong.health.order.model.dto.OrderItemDTO;
import com.drstrong.health.order.model.vo.OrderPrescriptionInstanceVO;
import com.drstrong.health.order.model.vo.OrderReceiptedVO;
import com.drstrong.health.order.model.vo.OrderStatusVO;
import com.drstrong.health.order.remote.api.order.OrderRemoteApi;
import com.drstrong.health.order.utils.NumberUtils;
import com.drstrong.health.postsale.model.remote.order.PostsaleOrderInfoDTO;
import com.drstrong.health.postsale.model.response.PostsaleDetailResponse;
import com.drstrong.health.postsale.old.domain.vo.OrderInfoVO;
import com.drstrong.health.postsale.old.domain.vo.PostSaleRelatedVO;
import com.drstrong.health.product.model.dto.medicine.MedicineConflictDTO;
import com.drstrong.health.product.model.dto.medicine.MedicineReasonableWhiteListDTO;
import com.drstrong.health.product.model.dto.medicine.ProductDetailInfoDTO;
import com.drstrong.health.product.model.dto.product.MedicineDetailInfoVO;
import com.drstrong.health.product.model.dto.product.PackageDetailResponse;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.product.model.request.medicine.QueryMedicineConflictRequest;
import com.drstrong.health.product.model.request.medicine.QueryMedicineReasonableWhiteListRequest;
import com.drstrong.health.product.model.request.product.MedicineDetailReq;
import com.drstrong.health.product.model.request.product.PackageDetailReq;
import com.drstrong.health.product.model.request.product.RecommendSkuInfo;
import com.drstrong.health.product.model.request.product.RecommendSkuRequest;
import com.drstrong.health.product.remote.api.product.ProductBussinessRemoteApi;
import com.drstrong.health.product.remote.model.request.sku.QueryAgencySkuRequest;
import com.drstrong.health.user.api.DaDoctorAssistantFacade;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.BusinessUserIdDTO;
import com.drstrong.health.user.dto.UserInfoDTO;
import com.drstrong.health.user.vo.UcUserIdVO;
import com.drstrong.health.user.vo.UserInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.b2c.RecommendSkuBO;
import com.naiterui.ehp.bp.bo.b2c.mall.SkuLabelInfoVO;
import com.naiterui.ehp.bp.bo.doctor.RecomDoctorBO;
import com.naiterui.ehp.bp.bo.doctor.RecomPatientBO;
import com.naiterui.ehp.bp.bo.doctor.RecomPatientBO.AgeUnitEunm;
import com.naiterui.ehp.bp.bo.doctor.RecomUserInfoBO;
import com.naiterui.ehp.bp.bo.emr.MedicalRecordBO;
import com.naiterui.ehp.bp.bo.recommend.PrescriptionSimpleInstanceBO;
import com.naiterui.ehp.bp.bo.recommend.param.ListRecommendByParamDTO;
import com.naiterui.ehp.bp.constants.AgencyNewContant;
import com.naiterui.ehp.bp.domain.activity.ActivityRecord;
import com.naiterui.ehp.bp.domain.medicine.ChineseMedicine;
import com.naiterui.ehp.bp.domain.record.RecordAgency;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.utils.AssertUtils;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bp.utils.encypt.AESUtil;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bp.utils.thread.ThreadPoolUtil;
import com.naiterui.ehp.bs.recommend.bean.*;
import com.naiterui.ehp.bs.recommend.bean.prescription.ChinesePrescriptionInfoEntity;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionEntity;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceMedicationPolicy;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.bo.RecomSignExceptionBO;
import com.naiterui.ehp.bs.recommend.config.HealthMallConfig;
import com.naiterui.ehp.bs.recommend.constant.DiagnosisConstant;
import com.naiterui.ehp.bs.recommend.controller.request.QueryRecommendDetailRequest;
import com.naiterui.ehp.bs.recommend.dao.*;
import com.naiterui.ehp.bs.recommend.dto.*;
import com.naiterui.ehp.bs.recommend.enums.PresCureStatusEnum;
import com.naiterui.ehp.bs.recommend.enums.PrescriptionStatusEnum;
import com.naiterui.ehp.bs.recommend.enums.RecommendBuyMedicineStatusEnum;
import com.naiterui.ehp.bs.recommend.exception.BusinessExceptionEnum;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.handler.MqMessageHandler;
import com.naiterui.ehp.bs.recommend.mall.MallOrderRemoteServicePlus;
import com.naiterui.ehp.bs.recommend.mall.MallPostsaleRemoteServicePlus;
import com.naiterui.ehp.bs.recommend.mall.MallServicePlus;
import com.naiterui.ehp.bs.recommend.mapper.*;
import com.naiterui.ehp.bs.recommend.mapper.prescription.PrescriptionInstanceRelationMapper;
import com.naiterui.ehp.bs.recommend.remote.*;
import com.naiterui.ehp.bs.recommend.remote.plus.*;
import com.naiterui.ehp.bs.recommend.service.*;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceMedicationPolicyService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceRelationService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceServicePolicyService;
import com.naiterui.ehp.bs.recommend.service.prescription.impl.IChinesePrescriptionInfoServiceImpl;
import com.naiterui.ehp.bs.recommend.service.properties.AdvanceMedicalRecordProperties;
import com.naiterui.ehp.bs.recommend.service.properties.NewIncomeModeProperties;
import com.naiterui.ehp.bs.recommend.service.strategy.ChinesePrescriptionPriceContext;
import com.naiterui.ehp.bs.recommend.service.strategy.IChinesePrescriptionPriceStrategy;
import com.naiterui.ehp.bs.recommend.util.*;
import com.naiterui.ehp.bs.recommend.vo.*;
import com.naiterui.ehp.bs.recommend.vo.activity.ClinicalObservationInfoVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.MedicineDetail;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Summation;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Usage;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.DiagnosisVO;
import com.naiterui.ehp.bs.recommend.vo.health.HealthPrescriptionProductVO;
import com.naiterui.ehp.bs.recommend.vo.health.HealthPrescriptionVO;
import com.naiterui.ehp.bs.recommend.vo.mall.MallPrescriptionCartVO;
import com.naiterui.ehp.bs.recommend.vo.mall.MallPrescriptionDetailVO;
import com.naiterui.ehp.bs.recommend.vo.mall.MallPrescriptionVO;
import com.naiterui.ehp.bs.recommend.vo.mall.RecommendDetailVO;
import com.naiterui.ehp.bs.recommend.vo.param.RecomItemParamVO;
import com.naiterui.ehp.bs.recommend.vo.param.RecomParamVO;
import com.naiterui.ehp.bs.recommend.vo.prescription.*;
import com.naiterui.ehp.bs.recommend.vo.prescription.activity.ActivityInfoVO;
import com.naiterui.ehp.bs.recommend.vo.recom.OnlinePrescriptionVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.drstrong.health.common.enums.RecomTypeEnum.RECOM_TYPE_CHINESE;
import static com.drstrong.health.common.enums.RecomTypeEnum.RECOM_TYPE_WESTERN;
import static java.util.stream.Collectors.*;

@Slf4j
@Service
public class PrescriptionServiceImpl implements IPrescriptionService {
    private static final String UNITED_RECOMMEND_START = "L";
    private static final String HEALTH_RECOMMEND_START = "H";
    private static final String R_RECOMMEND_START = "R";
    private static final Integer DEFAULT_COUNT = 0;

    private static final String RECOMMEND_PRESCRIPTION_START = "T";

    private static final Logger LOGGER = LoggerFactory.getLogger(PrescriptionServiceImpl.class);
    @Autowired
    private IMedicationRequireDao medicationRequireDao;
    @Resource
    private MedicationRequireMapper medicationRequireMapper;
    @Autowired
    private IRemoter remoter;
    @Autowired
    private IMedicationRecomDao medicationRecomDao;
    @Autowired
    private IMedicationRecomDetailDao medicationRecomDetailDao;
    @Autowired
    private IMedicationRecomInfoDao medicationRecomInfoDao;
    @Autowired
    private IRecomCreaterService recomCreaterService;

    @Autowired
    private ICmsRecordAgencyDao iCmsRecordAgencyDao;

    @Autowired
    private MedicationRecomMapper medicationRecomMapper;
    @Resource
    private PrescriptionInstanceRelationMapper prescriptionInstanceRelationMapper;
    @Autowired
    private ChineseMedicineMapper chineseMedicineMapper;

    @Autowired
    private MedicationRecomDetailMapper medicationRecomDetailMapper;

    @Autowired
    private IB2cFeignClient ib2cFeignClient;

    @Autowired
    private IEmrFeignClient emrFeignClient;

    @Autowired
    private UcUserFacade ucUserFacade;

    @Autowired
    private IB2cFeignClient b2cFeignClient;

    @Autowired
    private IRecomAuditLogDao recomAuditLogDao;

    @Autowired
    private MedicationRecomMapper medicationRecomMapperl;

    @Autowired
    private IActivityRecordService activityService;

    @Autowired
    private ActivityRecordMapper activityRecordMapper;

    @Autowired
    private FollowupServiceApi followupServiceApi;

    @Autowired
    private IDoctorFeignClient doctorFeignClient;

    @Autowired
    private IMedicationRecomDiagnosisDao recomDiagnosisDao;

    @Autowired
    private MallServicePlus mallServicePlus;

    @Autowired
    private IRecomEsignPharmacistDao recomEsginPharmacistDao;

    @Autowired
    private IRecomAuditService recomAuditService;

    @Resource
    MallOrderRemoteServicePlus mallOrderRemoteServicePlus;

    @Resource
    MallPostsaleRemoteServicePlus mallPostsaleRemoteServicePlus;

    @Autowired
    private CmsRecordAgencyImpl cmsRecordAgencyImpl;

    @Autowired
    private OrderRemoteApi orderRemoteApi;

    @Autowired
    private IMedicationRequireService medicationRequireService;

    @Autowired
    private DaDoctorAssistantFacade daDoctorAssistantFacade;

    @Autowired
    private ChinesePrescriptionPriceContext chinesePrescriptionPriceContext;

    @Autowired
    private IPrescriptionEffectivenessService prescriptionEffectivenessService;

    @Autowired
    private com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionService prescriptionService;

    @Autowired
    private IChinesePrescriptionInfoServiceImpl chinesePrescriptionInfoService;

    @Autowired
    private IPrescriptionInstanceRelationService prescriptionInstanceRelationService;

    @Resource
    private IDrHealthPrescriptionDetailDao drHealthPrescriptionDetailDao;

    @Resource
    private IDrMedicationRecomDetailService drMedicationRecomDetailService;

    @Resource
    private IPrescriptionInstanceServicePolicyService prescriptionInstanceServicePolicyService;

    @Autowired
    private IHealthPrescriptionService healthPrescriptionService;

    @Autowired
    private ProductBussinessRemoteApi productBussinessRemoteApi;

    @Resource
    private HealthMallConfig healthMallConfig;

    @Resource
    HealthPrescriptionMapper healthPrescriptionMapper;

    @Resource
    private OrderRemoteService orderRemoteService;

    @Resource
    private IDrMedicationRecomDiagnosisService diagnosisService;

    @Autowired
    private IFollowFeignClient followFeignClient;

    @Resource
    IPrescriptionInstanceMedicationPolicyService prescriptionInstanceMedicationPolicyService;

    @Resource
    IPrescriptionRecommendService prescriptionRecommendService;

    @Resource
    IDrHealthPrescriptionDetailDao healthPrescriptionDetailDao;

    @Resource
    private IPrescriptionInstanceRelationService instanceRelationService;

    @Resource
    private NewIncomeModeProperties newIncomeModeProperties;

    @Resource
    IRecomService recomService;

    @Resource
    private CureConsultFeignClient cureConsultFeignClient;

    @Resource
    private IDrMedicationRecomService drMedicationRecomService;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private IRecommPrescriptionDao recommPrescriptionDao;

    @Resource
    private IESignAcSignService eSignAcSignService;

    @Resource
    private RecomUtil recomUtil;

    @Resource
    private AdvanceMedicalRecordProperties advanceMedicalRecordProperties;

    @Resource
    private DrMedicationRecomMapper drMedicationRecomMapper;

    @Resource
    private ProductFeignPlus productFeignPlus;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Autowired
    private PatientFacade patientFacade;

    @Resource
    private OrderRemotePlus orderRemotePlus;

    @Resource
    private IMedicationCyclePlanService medicationCyclePlanService;

    @Resource
    private PatientFacadePlus patientFacadePlus;

    @Autowired
    private IMedicationRequireDetailDao medicationRequireDetailDao;

    @Resource
    private IDrMedicationRecomService medicationRecomService;

    @Resource
    private com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionService  prescriptionServiceV2;

    private ExecutorService rxQueryExecutor = new ThreadPoolExecutor(
            4,
            8,
            60, TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(1000),
            new ThreadFactory() {
                private final AtomicInteger threadCount = new AtomicInteger(1);

                @Override
                public Thread newThread(Runnable r) {
                    Thread thread = new Thread(r);
                    thread.setName("rx-query-" + threadCount.getAndIncrement());
                    thread.setDaemon(true);
                    return thread;
                }
            },
            new ThreadPoolExecutor.CallerRunsPolicy()
    );

    @Resource
    private MedicineReasonableWhiteListPlus medicineReasonableWhiteListPlus;

    @Resource
    private MedicineConflictPlus medicineConflictPlus;

    @Resource
    private ILogService logService;

    @Value(value = "${bs.recommend.patient.prescription.detail.logo.url:https://file.drstrong.cn/frontend/drug/promotion/prescriptionLogo.png}")
    private String patientPrescriptionLogoUrl;

    @Value(value = "${bs.recommend.reasonable.type:1,2,3,4,5}")
    private String reasonableType;



    // 处方笺药师默认文案
    private static final String PRESCRIPTION_PHARMACISTNAME = ConfigUtil.getString("prescription.pharmacistname");
    //医院章地址
    private static final String IMG_URL = ConfigUtil.getString("img.url");
    //回调地址
    private static final String SIGN_RESULT_NOTIFY_URL = ConfigUtil.getString("esign.sign.result.notify.url");
    private static final String STATIC_BASE_PATH = ConfigUtil.getString("sys.static.resources.base.path");

    private static final String PRESCRIPTION_POSTFIX = "处方笺";
    public static final String SIGNATURE_POSTFIX = "专用章";
    //协定方
    private static final Integer PROTOCOL_PRESCRIPTION = 1;

    private String[] weekDays = {"", "周一", "周二", "周三", "周四", "周五", "周六", "周日"};

    @Override
    public PrescriptionVO getPrescription(Long doctorId, Long patientId) throws BusinessException {
        PrescriptionVO prescriptionVO = new PrescriptionVO();
        prescriptionVO.setPatientId(patientId);

        // 推药次数(用药+申请)
        long recomCount = this.medicationRecomDao.getRecomCount(doctorId, patientId);
        // 推荐过用药/申请单，才获取患者昵称，否则不获取患者昵称
        boolean fetchNickname = recomCount > 0;
        // 用户信息
        RecomUserInfoBO userInfo = this.remoter.getUserInfo(doctorId, patientId, fetchNickname);
        //获取处方笺抬头
        Integer agencyId = cmsRecordAgencyImpl.getDoctorAgencyId(doctorId);
        RecordAgency recordAgency = iCmsRecordAgencyDao.selectRecordAgencyById(agencyId);
        prescriptionVO.setTitle(recordAgency.getName() + PRESCRIPTION_POSTFIX);

        RecomDoctorBO doctor = userInfo.getDoctor();
        RecomPatientBO patient = userInfo.getPatient();
        if (doctor == null || patient == null) {
            LOGGER.info("医生或患者信息不存在");
            throw new BusinessException(ExceptionCodes.USER_NOT_EXIST);
        }
        prescriptionVO.setDoctorName(doctor.getName());
        //所有科室只显示一级科室——【医生端V3.4.0-by gongbaoqiang】
        String departmemntName = this.recomCreaterService.getDepartmentName(userInfo, null);
        prescriptionVO.setDepartmentName(departmemntName);

        Integer status = patient.getStatus();
        if (status == 1) {
            String patientName = patient.getName();
            prescriptionVO.setPatientName(patientName == null ? "" : patientName);
            prescriptionVO.setPatientAge(patient.getPreciseAge());
            prescriptionVO.setPatientAgeUnit(patient.getPreciseAgeUnit());
            prescriptionVO.setPatientGender(patient.getGender());
        } else {
            //未认证患者：先取西医最新病历信息，取不到再取中医最新病历信息
            // 获取西医最新病例信息
            MedicalRecordBO westernRecord = emrFeignClient.getMedicalRecord(doctorId, patientId, 0);
            if (westernRecord != null && westernRecord.getId() != null) {
                prescriptionVO.setPatientName(westernRecord.getName());
                prescriptionVO.setPatientAge(westernRecord.getAge());
                prescriptionVO.setPatientAgeUnit(westernRecord.getAgeUnit());
                prescriptionVO.setPatientGender(westernRecord.getGender());
            } else {
                // 获取中医最新病例信息
                MedicalRecordBO chineseRecord = emrFeignClient.getMedicalRecord(doctorId, patientId, 1);
                if (chineseRecord != null && chineseRecord.getId() != null) {
                    prescriptionVO.setPatientName(chineseRecord.getName());
                    prescriptionVO.setPatientAge(chineseRecord.getAge());
                    prescriptionVO.setPatientAgeUnit(chineseRecord.getAgeUnit());
                    prescriptionVO.setPatientGender(chineseRecord.getGender());
                }
            }
        }

        // 默认的处方单编号格式
        prescriptionVO.setSerialNumber(SerialNumberUtil.getRecomDefaultNum(doctor.getDepartmentId()));
        prescriptionVO.setRecomTime(System.currentTimeMillis());
        // 处方有效期描述
        prescriptionVO.setExpireDesc(ConfigUtil.getString("prescription.expire.desc"));
        // 药师描述
        prescriptionVO.setPharmacistName(PRESCRIPTION_PHARMACISTNAME);
        return prescriptionVO;
    }


    @Override
    public PrescriptionVO getPrescriptionByUserCenter(Long doctorId, Long patientId) throws BusinessException {
        PrescriptionVO prescriptionVO = new PrescriptionVO();
        prescriptionVO.setPatientId(patientId);
        UcUserIdVO data = ucUserFacade.businessId2ucId(BusinessUserIdDTO.builder().patientId(patientId).doctorId(doctorId).build()).getData();
        if (data == null) {
            throw new BusinessException(ExceptionCodes.UC_ID_ERROE, "获取用户中心id失败");
        }

        Long ucPatientId = data.getUcPatientId();
        Long ucDoctorId = data.getUcDoctorId();
        prescriptionVO.setUcDoctorId(ucDoctorId);
        prescriptionVO.setUcPatientId(ucPatientId);

        // 推药次数(用药+申请)
        long recomCount = this.medicationRecomDao.getRecomCount(doctorId, patientId);
        // 推荐过用药/申请单，才获取患者昵称，否则不获取患者昵称
        boolean fetchNickname = recomCount > 0;
        // 用户信息
        RecomUserInfoBO userInfo = this.remoter.getUserInfo(doctorId, patientId, fetchNickname);
        //获取处方笺抬头
        Integer agencyId = userInfo.getPatient().getAgencyId();
        RecordAgency recordAgency = iCmsRecordAgencyDao.selectRecordAgencyById(agencyId);
        prescriptionVO.setTitle(recordAgency.getName() + PRESCRIPTION_POSTFIX);

        RecomDoctorBO doctor = userInfo.getDoctor();
        RecomPatientBO patient = userInfo.getPatient();
        if (doctor == null || patient == null) {
            LOGGER.info("医生或患者信息不存在");
            throw new BusinessException(ExceptionCodes.USER_NOT_EXIST);
        }
        prescriptionVO.setDoctorName(doctor.getName());
        //所有科室只显示一级科室——【医生端V3.4.0-by gongbaoqiang】
        String departmemntName = this.recomCreaterService.getDepartmentName(userInfo, null);
        prescriptionVO.setDepartmentName(departmemntName);

        Integer status = patient.getStatus();
        if (status == 1) {
            String patientName = patient.getName();
            prescriptionVO.setPatientName(patientName == null ? "" : patientName);
            prescriptionVO.setPatientAge(patient.getPreciseAge());
            prescriptionVO.setPatientAgeUnit(patient.getPreciseAgeUnit());
            prescriptionVO.setPatientGender(patient.getGender());
        } else {
            //未认证患者：先取西医最新病历信息，取不到再取中医最新病历信息
            // 获取西医最新病例信息
            MedicalRecordBO westernRecord = emrFeignClient.getMedicalRecord(doctorId, patientId, 0);
            if (westernRecord != null && westernRecord.getId() != null) {
                prescriptionVO.setPatientName(westernRecord.getName());
                prescriptionVO.setPatientAge(westernRecord.getAge());
                prescriptionVO.setPatientAgeUnit(westernRecord.getAgeUnit());
                prescriptionVO.setPatientGender(westernRecord.getGender());
            } else {
                // 获取中医最新病例信息
                MedicalRecordBO chineseRecord = emrFeignClient.getMedicalRecord(doctorId, patientId, 1);
                if (chineseRecord != null && chineseRecord.getId() != null) {
                    prescriptionVO.setPatientName(chineseRecord.getName());
                    prescriptionVO.setPatientAge(chineseRecord.getAge());
                    prescriptionVO.setPatientAgeUnit(chineseRecord.getAgeUnit());
                    prescriptionVO.setPatientGender(chineseRecord.getGender());
                }
            }
        }

        // 默认的处方单编号格式
        prescriptionVO.setSerialNumber(SerialNumberUtil.getRecomDefaultNum(doctor.getDepartmentId()));
        prescriptionVO.setRecomTime(System.currentTimeMillis());
        // 处方有效期描述
        prescriptionVO.setExpireDesc(ConfigUtil.getString("prescription.expire.desc"));
        // 药师描述
        prescriptionVO.setPharmacistName(PRESCRIPTION_PHARMACISTNAME);
        return prescriptionVO;
    }


    @Override
    public PrescriptionDetailVO getPrescriptionDetailForDoctor(Long doctorId, Long patientId, Long recommendId, Boolean showExpire, String _v)
            throws BusinessException {
        PrescriptionDetailVO prescriptionDetailVO = new PrescriptionDetailVO();
        boolean showHosUrl = false;
        try {
            String replace = _v.replace(".", "");
            int i = Integer.parseInt(replace);
            //v2.0.1版本之上才返回，医院url
            showHosUrl = i > 200;
        } catch (Exception e) {
            LOGGER.error("getPrescriptionDetailForDoctor判断版本号出错_v：{}, e：{}", _v, e);
        }
        this.getPrescriptionDetail(prescriptionDetailVO, doctorId, patientId, recommendId, false, showHosUrl);
        this.formatPrice(prescriptionDetailVO);

        // 处理有效率相关返回值
        handleEffectivenessDetail(prescriptionDetailVO);

        // 协定方：不展示药材内容，仅展示协定方名称+数量+用药周期
        if (isProtocolPrescription(recommendId)) {
            setChinesePrescriptionInfo(prescriptionDetailVO, recommendId);
        }
        // 设置联合处方标识
        QuerySimpleByInstanceIdRequest querySimpleByInstanceIdRequest = QuerySimpleByInstanceIdRequest.builder().prescriptionInstanceIdList(Lists.newArrayList(recommendId)).build();
        List<PrescriptionSimpleInstanceBO> prescriptionSimpleInstanceBOList = instanceRelationService.queryAllSimpleByInstanceId(querySimpleByInstanceIdRequest);
        String parentInstanceSn = CollectionUtil.isNotEmpty(prescriptionSimpleInstanceBOList) ? prescriptionSimpleInstanceBOList.get(0).getParentSn() : null;
        if (StrUtil.isNotBlank(parentInstanceSn) && parentInstanceSn.startsWith(PropertyValueConstants.UNITE_PRESCRIPTION_SN_PRE)) {
            prescriptionDetailVO.setParentInstanceSn(parentInstanceSn);
        }

/*        if (ObjectUtil.equals(UserUtil.getRole(), AccountTypeEnum.DOCTOR.getValue())) {
            //医生端app更新后不展示价格
            if (newIncomeModeProperties.checkNewIncomeModeVersion()) {
                prescriptionDetailVO.setPrescriptionAmount(null);
                prescriptionDetailVO.setTotalPrice(null);
            }
        } else if (ObjectUtil.equals(UserUtil.getRole(), AccountTypeEnum.PATIENT.getValue())) {
            prescriptionDetailVO.setPrescriptionAmount(null);
            prescriptionDetailVO.setTotalPrice(null);
        }*/

        // 处理就诊人
        prescriptionDetailVO.setPatientProfileCommonVO(recomUtil.selectAndGetPatientProfileCommonVO(prescriptionDetailVO.getUcPatientId(), prescriptionDetailVO.getPatientProfileId(), null));

        return prescriptionDetailVO.updateRecommendStatus();
    }

    private void handleEffectivenessDetail(PrescriptionDetailVO prescriptionDetailVO) {
        Map<String, PrescriptionEffectivenessSimpleVO> map = prescriptionEffectivenessService.batchGetEffectivenessResult(Sets.newHashSet(prescriptionDetailVO.getSerialNumber()));
        PrescriptionEffectivenessSimpleVO simpleVO = map.get(prescriptionDetailVO.getSerialNumber());
        if (simpleVO != null) {
            prescriptionDetailVO.setEffectivenessResult(simpleVO.getEffectivenessResult());
            prescriptionDetailVO.setDetermineTime(simpleVO.getDetermineTime());
            prescriptionDetailVO.setDetermineName(simpleVO.getDetermineName());
            prescriptionDetailVO.setDetermineType(PrescriptionEffectivenessSimpleVO.SYSTEM_DETERMINE.equals(prescriptionDetailVO.getDetermineName()) ? 0 : 1);
        }
    }

    /**
     * 修改医生端显示金额为分
     *
     * @param prescriptionDetailVO
     */
    private void formatPrice(PrescriptionDetailVO prescriptionDetailVO) {
        if (CollUtil.isEmpty(prescriptionDetailVO.getItems())) {
            return;
        }
        prescriptionDetailVO.getItems().stream().forEach(e -> {
            e.setSalePrice(new BigDecimal(e.getSalePrice()).multiply(new BigDecimal(100)).toString());
        });
    }

    @Override
    public PatientPrescriptionVO getPrescriptionDetailForPatient(Long doctorId, Long patientId, Long recommendId) throws BusinessException {
        PrescriptionDetailVO prescriptionDetailVO = new PatientPrescriptionVO();

        // 患者端接口不传doctorId
        this.getPrescriptionDetail(prescriptionDetailVO, doctorId, patientId, recommendId, true, true);
        PatientPrescriptionVO patientPrescriptionVO = (PatientPrescriptionVO) prescriptionDetailVO;

        // 查询医生付费状态
        Integer status = doctorFeignClient.checkIfNeedCharge(patientPrescriptionVO.getDoctorId(), patientId);
        patientPrescriptionVO.setChargeStatus(status);
        return patientPrescriptionVO;
    }

    @Override
    public PatientPrescriptionVO getPrescriptionDetailForPatientByUserCenter(Long doctorId, Long patientId, Long recommendId) throws BusinessException {
        PrescriptionDetailVO prescriptionDetailVO = new PatientPrescriptionVO();
        this.getPrescriptionDetail(prescriptionDetailVO, doctorId, patientId, recommendId, true, true);
        PatientPrescriptionVO patientPrescriptionVO = (PatientPrescriptionVO) prescriptionDetailVO;
        return patientPrescriptionVO;
    }

    @Override
    public PrescriptionDetailVO getPrescriptionDetailByIdOrNumber(Long prescriptionId, String serialNumber) throws BusinessException {
        MedicationRecom prescription = null;
        if (ObjectUtil.isNotNull(prescriptionId)) {
            prescription = this.medicationRecomDao.getMedicationRecomById(prescriptionId);
        } else if (StrUtil.isNotBlank(serialNumber)) {
            prescription = this.medicationRecomDao.getRecomBySerial(serialNumber);
        }
        AssertUtils.notNull(prescription, "处方不存在");
        prescriptionId = prescription.getId();

        PrescriptionDetailVO prescriptionDetailVO = new PatientPrescriptionVO();
        this.getPrescriptionDetail(prescriptionDetailVO, null, null, prescriptionId, true, true);
        // 兼容新商城的业务逻辑
        buildMallOrderInfo(prescriptionDetailVO, prescription);
        this.getPrescriptionDetail(prescriptionDetailVO, null, null, prescriptionId, true, true);
        /** 2022-3-30 临观需求 **/
        setOnlineActivityInfo(prescriptionId, prescriptionDetailVO);
        /** 患者全病程管理增加处方判定信息 **/
        setPresAssertCureInfo(prescriptionDetailVO);

        /** 2023-9-11 有效率判定需求 **/
        handleEffectivenessDetail(prescriptionDetailVO);

        // 增加对协定方订单的处理
        if (isProtocolPrescription(prescriptionId)) {
            // 添加协定方药品信息
            setChinesePrescriptionInfo(prescriptionDetailVO, prescriptionId);
            // 隐藏协定方数量、药材单价、单药材总价
            if (prescriptionDetailVO.getPostSaleVOS() != null) {
                prescriptionDetailVO.getPostSaleVOS().forEach(postSaleVO -> {
                    postSaleVO.setQuantity(null);
                    postSaleVO.setReturnQuantity(null);
                });
            }
        }
        return prescriptionDetailVO;
    }

    /**
     * 添加协定方药品信息
     *
     * @param prescriptionDetailVO
     * @param recommendId
     */
    private void setChinesePrescriptionInfo(PrescriptionDetailVO prescriptionDetailVO, Long recommendId) {
        MedicationRecom medicationRecom = this.medicationRecomDao.getMedicationRecomById(recommendId);
        if (medicationRecom == null) {
            LOGGER.error("推荐单不存在：{}", recommendId);
            throw new BusinessException(ExceptionCodes.RECOM_NOT_EXIST);
        }
        Long instanceId = medicationRecom.getId();
        List<String> prescriptionSns = prescriptionInstanceRelationMapper.getPrescriptionSnsByInstanceId(instanceId);
        if (prescriptionSns.isEmpty()) {
            LOGGER.error("无关联处方:{}", instanceId);
            throw new com.drstrong.health.product.model.response.result.BusinessException("无关联处方");
        }
        List<ChinesePrescriptionVO> infos = new ArrayList<>(prescriptionSns.size());
        for (String prescriptionSn : prescriptionSns) {
            ChinesePrescriptionVO prescriptionVO = new ChinesePrescriptionVO();
            PrescriptionEntity prescriptionEntity = prescriptionService.queryByPrescriptionSn(prescriptionSn);
            com.drstrong.health.common.vo.prescription.PrescriptionVO vo = BeanUtil.copyProperties(prescriptionEntity, com.drstrong.health.common.vo.prescription.PrescriptionVO.class);
            prescriptionVO.setPrescriptionSn(vo.getPrescriptionSn());
            prescriptionVO.setPrescriptionName(vo.getPrescriptionName());
            prescriptionVO.setUsageDosage(vo.getUsageDosage());

            ChinesePrescriptionInfoEntity chinesePrescriptionInfo = chinesePrescriptionInfoService.queryByPrescriptionSn(prescriptionSn);
            prescriptionVO.setPrice(BigDecimalUtil.F2Y(chinesePrescriptionInfo.getPrice()));
            prescriptionVO.setDosageType(chinesePrescriptionInfo.getDosageType());
            prescriptionVO.setPrescriptionTabooInfo(chinesePrescriptionInfo.getPrescriptionTabooInfo());
            infos.add(prescriptionVO);
        }
        prescriptionDetailVO.setChinesePrescriptions(infos);
    }

    /**
     * 判断是否为协定方
     *
     * @param recommendId
     */
    @Override
    public boolean isProtocolPrescription(Long recommendId) {
        if (recommendId == null) {
            log.error("recommendId不能为null:{}", recommendId);
            return false;
        }
        PrescriptionInstanceRelation prescriptionInstanceRelation = prescriptionInstanceRelationService.queryByInstanceId(recommendId);
        if (prescriptionInstanceRelation == null) {
            log.info("处方实例关联不存在：{}", recommendId);
            return false;
        }
        String prescriptionSn = prescriptionInstanceRelation.getPrescriptionSn();
        if (StrUtil.isEmpty(prescriptionSn)) {
            log.info("处方实例未关联处方,recommendId:{}", recommendId);
            return false;
        }
        PrescriptionEntity prescription = prescriptionService.queryByPrescriptionSn(prescriptionSn);
        if (ObjectUtil.isNull(prescription)) {
            log.warn("处方信息为空,prescriptionSn:{}", prescriptionSn);
            return false;
        }
        return Objects.equals(prescription.getPrescriptionBusinessType(), PROTOCOL_PRESCRIPTION);
    }

    @Override
    public List<Long> getRecomByOrderSn(String orderSn) {
        List<Long> recomIds = new ArrayList<>();
        Result<List<OrderItemDTO>> allOrderItemBySubOrderSn = orderRemoteApi.getAllOrderItemBySubOrderSn(orderSn);
        if (allOrderItemBySubOrderSn.isSuccess()) {
            List<OrderItemDTO> orderItems = allOrderItemBySubOrderSn.getData();
            for (OrderItemDTO orderItem : orderItems) {
                // 不取健康辅助方的
                if (orderItem.getBusinessType() != null && orderItem.getBusinessType() != 3) {
                    recomIds.add(orderItem.getBusinessId());
                }
            }
        }
        log.info("getRecomByOrderSn orderSn={}, recomIds={},allOrderItemBySubOrderSn={}", orderSn, recomIds, allOrderItemBySubOrderSn);
        return recomIds;
    }

    private void setOnlineActivityInfo(Long prescriptionId, PrescriptionDetailVO prescriptionDetailVO) {
        ActivityRecord activityRecord = activityService.getActivityByPresIdAndType(prescriptionId, PrescriptionConstant.PRES_ONLINE);
        if (activityRecord != null) {
            // 查询医助姓名
            Set<Long> set = new HashSet<>();
            set.add(activityRecord.getAssertAccountBy());
            set.add(activityRecord.getAssertCureBy());
            set.remove(0L);
            UserInfoVO usersInfo = null;
            if (set.size() > 0) {
                Result<UserInfoVO> result = ucUserFacade.id2User(new UserInfoDTO(null, null, null, set));
                usersInfo = result.getData();
            }

            // 设置返回活动记录信息
            ActivityInfoVO activityInfoVO = new ActivityInfoVO();
            activityInfoVO.setAccountStatus(activityRecord.getAccountStatus());
            activityInfoVO.setCureStatus(activityRecord.getCureStatus());
            activityInfoVO.setActivityTemplateId(activityRecord.getActivityTemplateId());
            activityInfoVO.setActivityTemplateName(activityRecord.getActivityTemplateName());

            // 当为默认值时 设置为null， 即不设置值
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date defaultDate = null;
            try {
                defaultDate = sdf.parse("2000-01-01 00:00:00");
            } catch (ParseException ignored) {
            }
            if (activityRecord.getAssertCureTime().after(defaultDate)) {
                activityInfoVO.setAssertCureTime(activityRecord.getAssertCureTime());
            }
            if (activityRecord.getAssertAccountTime().after(defaultDate)) {
                activityInfoVO.setAssertAccountTime(activityRecord.getAssertAccountTime());
            }
            activityInfoVO.setAssertCureBy(activityRecord.getAssertCureBy());
            activityInfoVO.setAssertAccountBy(activityRecord.getAssertAccountBy());
            activityInfoVO.setRecommendTemplateName(activityRecord.getActivityTemplateName());
            activityInfoVO.setRecommendTemplateId(activityRecord.getPrescriptionId());

            // 设置医助姓名
            if (usersInfo != null && usersInfo.getDoctorAssistantMap() != null) {
                activityInfoVO.setAssertCureName(usersInfo.getDoctorAssistantMap().get(activityRecord.getAssertCureBy()));
                activityInfoVO.setAssertAccountName(usersInfo.getDoctorAssistantMap().get(activityRecord.getAssertAccountBy()));
            }

            prescriptionDetailVO.setActivityInfoVO(activityInfoVO);
            prescriptionDetailVO.setDaPlanId(activityRecord.getDaPlanId());
        }

        // 设置关联随访ID
        List<String> serialNums = Collections.singletonList(prescriptionDetailVO.getSerialNumber());
        FollowupPlanBySerialNumsDTO dto = new FollowupPlanBySerialNumsDTO().setSerialNumbers(serialNums);
        CommonResponse<List<FollowupPlanBySerialNumsVO>> commonResponse = followupServiceApi.getPlanIdsBySerialNumbers(dto);
        log.info("调用随访服务根据处方笺编号查询随访计划ID，入参dto={}, response={}", dto, commonResponse);
        if (commonResponse.isSuccess() && CollectionUtil.isNotEmpty(commonResponse.getData())
                && CollectionUtil.isNotEmpty(commonResponse.getData().get(0).getFollowupPlanIds())) {
            prescriptionDetailVO.setFollowupPlanIds(commonResponse.getData().get(0).getFollowupPlanIds());
            prescriptionDetailVO.setDaPlanId(commonResponse.getData().get(0).getFollowupPlanIds().get(0));
        }
    }

    private void getPrescriptionDetail(PrescriptionDetailVO prescriptionDetail, Long doctorId, Long patientId, Long recommendId, boolean fromPatient, boolean showHosUrl)
            throws BusinessException {
        /*
         *  推荐单主信息
         */
        MedicationRecom medicationRecom = this.medicationRecomDao.getMedicationRecomById(recommendId);
        RecomAuditLog recomAuditLog = this.recomAuditLogDao.findByRecomId(recommendId);
        if (medicationRecom == null) {
            LOGGER.info("推荐单不存在：{}", recommendId);
            throw new BusinessException(ExceptionCodes.RECOM_NOT_EXIST);
        }

        // 赋值就诊人及患者
        if (prescriptionDetail.getPatientProfileId() == null || prescriptionDetail.getPatientProfileId() == 0) {
            prescriptionDetail.setPatientProfileId(medicationRecom.getPatientProfileId());
        }
        if (prescriptionDetail.getUcPatientId() == null || prescriptionDetail.getUcPatientId() == 0) {
            prescriptionDetail.setUcPatientId(medicationRecom.getUcPatientId());
        }
        if (prescriptionDetail.getPatientProfileCommonVO() == null) {
            prescriptionDetail.setPatientProfileCommonVO(recomUtil.selectAndGetPatientProfileCommonVO(prescriptionDetail.getUcPatientId(), prescriptionDetail.getPatientProfileId(), null));
        }

        if (Objects.nonNull(recomAuditLog)) {
            prescriptionDetail.setAuditStatus(recomAuditLog.getStatus());
        }
        //临观显示、治疗状态、结算状态
        this.fillPrescriptionDetailVO(prescriptionDetail, medicationRecom);

        Integer agency = medicationRecom.getAgencyId();
        // 患者端不传医生ID，由推荐记录赋值
        if (fromPatient) {
            // 查询该推荐单的申请购药时间是否小于3个小时，小于3小时不能再次申请购药
            Date lastRequireDate = medicationRecom.getLastRequireAt();
            if (lastRequireDate == null) {
                ((PatientPrescriptionVO) prescriptionDetail).setCanRequire(Constants.STATUS_YES);
            } else {
                Date twoHourAfter = DateUtil.addMinutes(lastRequireDate, ConfigUtil.getInt("prescription.requier.interval"));
                Date now = new Date();
                if (now.after(twoHourAfter)) {
                    ((PatientPrescriptionVO) prescriptionDetail).setCanRequire(Constants.STATUS_YES);
                } else {
                    ((PatientPrescriptionVO) prescriptionDetail).setCanRequire(Constants.STATUS_NO);
                }
            }
            doctorId = medicationRecom.getDoctorId();
            patientId = patientId == null ? medicationRecom.getPatientId() : patientId;
        }

        // 推荐单编号
        prescriptionDetail.setSerialNumber(medicationRecom.getSerialNumber());
        // 推荐时间
        prescriptionDetail.setRecomTime(medicationRecom.getCreatedAt().getTime());
        // 诊断
        prescriptionDetail.setDiagnosis(medicationRecom.getDiagnosis());
        prescriptionDetail.setRecommendId(recommendId);
        //2022-06-14 中药处方优化-患者小程序中药处方添加主诉
        prescriptionDetail.setMainComplaint(medicationRecom.getMainComplaint() == null ? "" : medicationRecom.getMainComplaint());
        // 是否已购,新加了状态，需要判断如果为0，则可购买，其他情况为未购
        Integer buyStatus = Constants.RecomStatusEunm.NOT_BUY.getCode();
        if (medicationRecom.getStatus() != null && medicationRecom.getStatus() != Constants.RecomStatusEunm.NOT_BUY.getCode() && medicationRecom.getStatus() != Constants.RecomStatusEunm.ALREADY_ORDER.getCode()) {
            buyStatus = Constants.RecomStatusEunm.ALREADY_BUY.getCode();
        }
        prescriptionDetail.setBuy(buyStatus);
        // 是否已过期,历史数据以实际的为准
        Date expireAt = medicationRecom.getExpireAt();
        int expireStatus = Constants.STATUS_NO;
        if (expireAt != null && expireAt.before(new Date())) {
            expireStatus = Constants.STATUS_YES;
        }
        prescriptionDetail.setExpire(expireStatus);
        // 如果是已购买 或者 已过期，则不可再次购买——原失效逻辑
        if (buyStatus == Constants.RecomStatusEunm.ALREADY_BUY.getCode() || expireStatus == Constants.STATUS_YES) {
            prescriptionDetail.setCanBuy(Constants.STATUS_NO);
        } else {
            prescriptionDetail.setCanBuy(Constants.STATUS_YES);
        }

        //设置诊断及备注信息
        List<Long> longs = Arrays.asList(recommendId);
        List<DiagnosisRecomVO> vos = this.medicationRecomMapperl.getDiagnosisInfo(longs);
        prescriptionDetail.setDiagnosisInfoList(vos);
        prescriptionDetail.setChieseDiagnosisInfoList(Optional.ofNullable(prescriptionDetail.getDiagnosisInfoList()).orElse(Collections.emptyList()).stream().filter(i -> Objects.equals(i.getDiagnosisType(), RECOM_TYPE_CHINESE.getValue())).collect(Collectors.toList()));
        prescriptionDetail.setWesternDiagnosisInfoList(Optional.ofNullable(prescriptionDetail.getDiagnosisInfoList()).orElse(Collections.emptyList()).stream().filter(i -> Objects.equals(i.getDiagnosisType(), RECOM_TYPE_WESTERN.getValue())).collect(Collectors.toList()));

        //返回作废状态和作废时间，医生端V3.4.0——by gongbaoqiang
        prescriptionDetail.setInvalid(medicationRecom.getInvalid());
        if (medicationRecom.getInvalidAt() != null) {
            prescriptionDetail.setInvalidTime(medicationRecom.getInvalidAt());
        }
        Integer showInvalidBtn = Constants.SHOW_INVALID_BTN_YES;
        //设置作废按钮是否显示：已成单（后）、已失效、已作废均不显示
        if (buyStatus != Constants.RecomStatusEunm.NOT_BUY.getCode()) {
            showInvalidBtn = Constants.SHOW_INVALID_BTN_NO;
        } else if (expireStatus == Constants.STATUS_YES) {
            showInvalidBtn = Constants.SHOW_INVALID_BTN_NO;
        } else if (medicationRecom.getInvalid() != null && medicationRecom.getInvalid() == MedicationRecom.INVALID_YES) {
            showInvalidBtn = Constants.SHOW_INVALID_BTN_NO;
        }
        prescriptionDetail.setShowInvalidBtn(showInvalidBtn);
        prescriptionDetail.setDoctorId(doctorId);
        if (MedicationRecom.RECOM_TYPE_CHINESE == medicationRecom.getRecomType()) {
            List<MedicineDetail> medicineDetails = JSONObject.parseArray(medicationRecom.getMedicineDetail(), MedicineDetail.class);
            //药品信息
            if (CollectionUtils.isEmpty(medicineDetails)) {
                LOGGER.info("推荐单商品列表为空：{}", recommendId);
                throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_ITEMS_NULL);
            }
            prescriptionDetail.setMedicineDetails(medicineDetails);
            prescriptionDetail.setDosageType(DosageTypeEnum.getNameByType(medicationRecom.getDosageType()));
            //小计
            prescriptionDetail.setSummation(JSONObject.parseObject(medicationRecom.getSummation(), Summation.class));

            //处理中药价格
            IChinesePrescriptionPriceStrategy stateStrategy = chinesePrescriptionPriceContext.getStateStrategy(PrescriptionStatusEnum.getDescriptionByCode(medicationRecom.getStatus()));
            ChinesePrescriptionDetailDTO chinesePrescriptionDetailDTO = stateStrategy.buildChinesePrescriptionPrice(medicationRecom);
            prescriptionDetail.setMedicineDetails(chinesePrescriptionDetailDTO.getMedicineDetails());
            prescriptionDetail.setSummation(chinesePrescriptionDetailDTO.getSummation());

            //贴数
            prescriptionDetail.setPostsNum(medicationRecom.getPostsNum());
            //处理处方价格
            BigDecimal prescriptionAmount = chinesePrescriptionDetailDTO.getPrescriptionAmount();

            //中药处方价格加上医生自设服务费
            List<PrescriptionInstanceMedicationPolicy> medicationPolicies = prescriptionInstanceMedicationPolicyService.getPolicyListByInstanceSnList(Sets.newHashSet(medicationRecom.getSerialNumber()));
            if (CollectionUtil.isNotEmpty(medicationPolicies)) {
                BigDecimal doctorSelfSetFee = BigDecimal.ZERO;
                for (PrescriptionInstanceMedicationPolicy medicationPolicy : medicationPolicies) {
                    if (Objects.nonNull(medicationPolicy.getSaleFeeInfo()) && Objects.nonNull(medicationPolicy.getSaleFeeInfo().getDoctorSelfSetFee())) {
                        doctorSelfSetFee = doctorSelfSetFee.add(medicationPolicy.getSaleFeeInfo().getDoctorSelfSetFee());
                    }
                }
                prescriptionAmount = prescriptionAmount.add(BigDecimalUtil.F2Y(doctorSelfSetFee));
            }

            if (!NumberUtils.compareBigDecimal(prescriptionAmount, new BigDecimal("0.00"))) {
                prescriptionDetail.setPrescriptionAmount(prescriptionAmount);
            } else {
                prescriptionDetail.setPrescriptionAmount(BigDecimalUtil.F2Y(medicationRecom.getPrescriptionAmount()));
            }
            //用法用量
            prescriptionDetail.setUsage(JSONObject.parseObject(medicationRecom.getUsageDosage(), Usage.class));

            //中医协定方特殊处理
            PrescriptionInstanceRelation relation = prescriptionInstanceRelationService.queryByInstanceId(recommendId);
            if (ObjectUtil.isNotNull(relation) && ObjectUtil.equals(relation.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
                List<DrMedicationRecomDiagnosis> recomDiagnosisList = diagnosisService.listByPresIdsAndType(Arrays.asList(recommendId), PrescriptionConstant.PRES_ONLINE);
                prescriptionDetail.setMedicineDetails(Collections.EMPTY_LIST);
                prescriptionDetail.setInstanceBusinessType(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue());
                prescriptionDetail.setChineseDiagnosis(distinguishDiagnoses(recomDiagnosisList, DiagnosisConstant.CHINESE_DIAGNOSIS));
                prescriptionDetail.setWesternDiagnosis(distinguishDiagnoses(recomDiagnosisList, DiagnosisConstant.DIAGNOSIS));
                prescriptionDetail.setPrescriptionAmount(BigDecimalUtil.F2Y(medicationRecom.getPrescriptionAmount()));
                //小计
                prescriptionDetail.setSummation(JSONObject.parseObject(medicationRecom.getSummation(), Summation.class));
            }
        } else {
            List<MedicationRecomDetail> medicationRecomDetail = this.medicationRecomDetailDao.getDetailsByRecomId(recommendId);
            if (CollectionUtil.isEmpty(medicationRecomDetail)) {
                LOGGER.info("推荐单商品列表为空：{}", recommendId);
                throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_ITEMS_NULL);
            }
            // 获取药品价格列表
            List<PrescriptionItemVO> items = new ArrayList<>();
            List<RecommendSkuInfo> recommendSkuInfoList = Lists.newArrayList();
            for (MedicationRecomDetail detail : medicationRecomDetail) {
                recommendSkuInfoList.add(RecommendSkuInfo.builder()
                        .skuId(detail.getSkuId())
                        .quantity(detail.getQuantity())
                        .build());
            }
            RecommendSkuRequest recommendSkuRequest = RecommendSkuRequest.builder()
                    .agencyId(agency)
                    .recommendSkuInfoList(recommendSkuInfoList)
                    .enableCompatibleOld(Boolean.TRUE)
                    .build();
            Map<Long, RecommendSkuBO> recommendSkuMap = productBussinessRemoteApi.getRecommendSkuMap(recommendSkuRequest).getData();
            this.copyRecomDetail(medicationRecomDetail, items, recommendSkuMap);
            for (PrescriptionItemVO e : items) {
                e.setSalesAmont(new BigDecimal(e.getSalePrice()).multiply(new BigDecimal(e.getQuantity())));
                RecommendSkuBO recommendSkuBO = Optional.ofNullable(recommendSkuMap.get(e.getSkuId())).orElse(new RecommendSkuBO());
                e.setSpuCode(recommendSkuBO.getSpecCode());
                e.setSkuCode(recommendSkuBO.getSkuCode());
                e.setSpec(recommendSkuBO.getSpec());
            }
            prescriptionDetail.setItems(items);
            prescriptionDetail.setPrescriptionAmount(readStrAsBigDecimal(prescriptionDetail.getTotalPrice()));
        }
        /*
         *  推荐单处方信息
         */
        DrMedicationRecomInfo recomInfo = this.medicationRecomInfoDao.getRecomInfoByRecomId(recommendId);
        prescriptionDetail.setCreatedAt(medicationRecom.getCreatedAt());
        //互联网医院Id
        Integer agencyId = medicationRecom.getAgencyId();
        prescriptionDetail.setAgencyId(AgencyNewContant.getNameByCode(agencyId, medicationRecom.getCreatedAt()));
        // 历史处方
        if (recomInfo == null) {
            this.handleOldPrescription(doctorId, patientId, prescriptionDetail, agencyId, showHosUrl);
        } else {
            // 新处方
            this.handleNewPrescription(recomInfo, prescriptionDetail, agencyId, showHosUrl);
        }
        // 患者端过期提醒方案
        if (fromPatient) {
            String desc;
            if (buyStatus == Constants.RecomStatusEunm.ALREADY_BUY.getCode() && expireStatus == Constants.STATUS_NO) {
                //已经购买过的处方且处方未过期，点击按钮“重新申请购买”时 的提示信息
                desc = ConfigUtil.getString("prescription.patient.buy.desc");
            } else {
                // 重新购买已经过期的处方，初次点击按钮“重新申请购买”时 或 已经购买过的处方且处方过期 提示信息
                desc = ConfigUtil.getString("prescription.expire.patient.desc");
            }
            prescriptionDetail.setExpireDesc(desc);
        }
        prescriptionDetail.setStatus(medicationRecom.getStatus());
        //来源未推荐方的时候，设置推荐Id
        if (medicationRecom.getPrescriptionSource() != null) {
            if (1 == medicationRecom.getRecomSource() || MedicationRecom.RECOM_SOURCE_RECOMMEND == medicationRecom.getPrescriptionSource()) {
                prescriptionDetail.setPrescriptionId(medicationRecom.getOriginRecom());
            }
        }
        buildRecomDiagnosis(prescriptionDetail, recommendId);
        prescriptionDetail.setRecomType(medicationRecom.getRecomType());
        //备注
        prescriptionDetail.setRemark(medicationRecom.getRemark());
        //服用禁忌
        prescriptionDetail.setTaboo(medicationRecom.getTaboo());
        //医嘱
        prescriptionDetail.setAdvice(medicationRecom.getAdvice());
        prescriptionDetail.setPrescriptionName(medicationRecom.getRecomName());
        prescriptionDetail.setPharmacyRemark(medicationRecom.getPharmacyRemark());
        // 设置联合处方标识
        QuerySimpleByInstanceIdRequest querySimpleByInstanceIdRequest = QuerySimpleByInstanceIdRequest.builder().prescriptionInstanceIdList(Lists.newArrayList(recommendId)).build();
        List<PrescriptionSimpleInstanceBO> prescriptionSimpleInstanceBOList = instanceRelationService.queryAllSimpleByInstanceId(querySimpleByInstanceIdRequest);
        String parentInstanceSn = CollectionUtil.isNotEmpty(prescriptionSimpleInstanceBOList) ? prescriptionSimpleInstanceBOList.get(0).getParentSn() : null;
        if (StrUtil.isNotBlank(parentInstanceSn) && parentInstanceSn.startsWith(PropertyValueConstants.UNITE_PRESCRIPTION_SN_PRE)) {
            prescriptionDetail.setParentInstanceSn(parentInstanceSn);
        }
        // 设置处方的续方申请信息
        buildRequireInfo(prescriptionDetail, recommendId);
        if (prescriptionDetail.getHasParentInstanceSn()) {
            //联合处方中只有健康用品时不能续方，其余都可以续方
            List<PrescriptionInstanceRelation> prescriptionInstanceRelations = instanceRelationService.queryByParentInstanceSn(prescriptionDetail.getParentInstanceSn());
            boolean allHealthPre = CollUtil.isNotEmpty(prescriptionInstanceRelations) && prescriptionInstanceRelations.stream()
                    .allMatch(relation -> ObjectUtil.equal(relation.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue()));
            prescriptionDetail.setShowRequireButton(allHealthPre ? 0 : 1);
        } else {
            prescriptionDetail.setShowRequireButton(1);
        }
        // 设置施强健康logo
        prescriptionDetail.setLogoPath(patientPrescriptionLogoUrl);
    }

    private void buildRequireInfo(PrescriptionDetailVO prescriptionDetail, Long recommendId) {
        List<MedicationRequireInfoDTO> medicationRequireInfoDTOList = null;
        if (prescriptionDetail.getHasParentInstanceSn()) {
            medicationRequireInfoDTOList = medicationRequireService.listMedicationRequireInfoByIdOrSnList(null, Sets.newHashSet(prescriptionDetail.getParentInstanceSn()));
        } else {
            medicationRequireInfoDTOList = medicationRequireService.listMedicationRequireInfoByIdOrSnList(Sets.newHashSet(recommendId), null);
        }
        if (CollUtil.isEmpty(medicationRequireInfoDTOList)) {
            return;
        }
        MedicationRequireInfoDTO medicationRequireInfoDTO = medicationRequireInfoDTOList.get(0);
        prescriptionDetail.setRequire(medicationRequireInfoDTO.getRequire());
        prescriptionDetail.setRequireButton(medicationRequireInfoDTO.getRequireButton());
        prescriptionDetail.setFailReason(medicationRequireInfoDTO.getFailReason());
        prescriptionDetail.setApplyStatus(medicationRequireInfoDTO.getApplyStatus());
    }

    /**
     * 线上处方详情填充
     * 临观显示、治疗状态、结算状态
     * new
     */
    private void fillPrescriptionDetailVO(PrescriptionDetailVO prescriptionDetail, MedicationRecom medicationRecom) {
        ClinicalObservationInfoVO clinicalObservationInfoVO = Optional.ofNullable(activityRecordMapper.getClinicalObservationInfoVOByRecommendId(medicationRecom.getId()))
                .orElse(new ClinicalObservationInfoVO());
        prescriptionDetail.setActivityFlag(clinicalObservationInfoVO.getActivityFlag())
                .setCureStatus(clinicalObservationInfoVO.getCureStatus())
                .setAccountStatus(clinicalObservationInfoVO.getAccountStatus())
        ;
        //临观增加观察量表和观察检查单
        if (YesNoEnum.isYes(prescriptionDetail.getActivityFlag())) {
            //线下量表数量
            Integer surveyCount = doctorFeignClient.getSurveyCount(medicationRecom.getId(), YesNoEnum.YES.getValue());
            log.info("活动处方量表数量：{}", surveyCount);
            prescriptionDetail.setObserveScale(surveyCount > 0 ? 1 : 0)
                    .setObserveCheckList(emrFeignClient.getCheckListIfUpload(medicationRecom.getSerialNumber()));
        }
    }

    private void buildRecomDiagnosis(PrescriptionDetailVO prescriptionDetail, Long recommendId) {
        List<DrMedicationRecomDiagnosis> recomDiagnoses = recomDiagnosisDao.getRecomDiagnosisByRecomId(recommendId);
        if (CollectionUtils.isNotEmpty(recomDiagnoses)) {
            List<DiagnosisVO> list = new ArrayList<>();
            recomDiagnoses.forEach(s -> {
                DiagnosisVO vo = new DiagnosisVO();
                vo.setId(s.getDiagnosisId());
                vo.setName(s.getName());
                list.add(vo);
            });
            prescriptionDetail.setDiagnosisVOList(list);
        }
    }

    public BigDecimal readStrAsBigDecimal(String str) {
        if (StrUtil.isEmpty(str)) {
            return BigDecimal.ZERO;
        }
        DecimalFormat format = new DecimalFormat();
        format.setParseBigDecimal(true);
        ParsePosition position = new ParsePosition(0);
        BigDecimal parse = (BigDecimal) format.parse(str, position);

        if (str.length() == position.getIndex()) {
            return parse;
        }
        return BigDecimal.ZERO;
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
    private void handleOldPrescription(Long doctorId, Long patientId, PrescriptionDetailVO prescriptionDetail, Integer agencyId, boolean showHosUrl) throws BusinessException {
        RecomUserInfoBO userInfo = this.remoter.getUserInfo(doctorId, patientId);
        if (agencyId == null) {
            agencyId = userInfo.getPatient().getAgencyId();
        }

        // 抬头统一显示
        prescriptionDetail.setTitle(AgencyNewContant.getTongLuAgencyName(prescriptionDetail.getCreatedAt()) + PRESCRIPTION_POSTFIX);
        if (showHosUrl) {
            prescriptionDetail.setHospitalSealUrl(IMG_URL + AgencyNewContant.getTongLuPrescriptionHistoryUrl(prescriptionDetail.getCreatedAt()));
        }
        if (AgencyNewContant.HAINAN_AGENCY.equals(agencyId)) {
            prescriptionDetail.setTitle(AgencyNewContant.getHainanAgencyName(prescriptionDetail.getCreatedAt()) + PRESCRIPTION_POSTFIX);
            if (showHosUrl) {
                prescriptionDetail.setHospitalSealUrl(IMG_URL + AgencyNewContant.getHainanPrescriptionHistoryUrl(prescriptionDetail.getCreatedAt()));
            }
        }

        RecomDoctorBO doctor = userInfo.getDoctor();
        RecomPatientBO patient = userInfo.getPatient();
        if (doctor == null || patient == null) {
            LOGGER.info("医生或患者信息不存在。doctorId={}, patientId={}", doctorId, patientId);
            throw new BusinessException(ExceptionCodes.USER_NOT_EXIST);
        }

        /*
         * 由医生服务提供信息
         */
        prescriptionDetail.setDoctorName(doctor.getName());
        prescriptionDetail.setDepartmentName(doctor.getDepartmentName());

        String patientName = patient.getName();
        prescriptionDetail.setPatientName(patientName == null ? "" : patientName);
        prescriptionDetail.setPatientAge(patient.getAge());
        if (patient.getAge() != null && patient.getAge() != 0) {
            prescriptionDetail.setPatientAgeUnit(AgeUnitEunm.YEAR.getUnit());
        }
        prescriptionDetail.setPatientGender(patient.getGender());

        // 处方有效期不显示
        prescriptionDetail.setExpireDesc("");
        // 慢性病描述不显示
        prescriptionDetail.setChronicDisease("");
        // 药师不显示
        prescriptionDetail.setPharmacistName("");
        // 签章不显示
        prescriptionDetail.setShowDoctorSignature(PrescriptionDetailVO.SHOW_SIGNATURE_FALSE);
        prescriptionDetail.setShowPharmacistSignature(PrescriptionDetailVO.SHOW_SIGNATURE_FALSE);

        //返回核对发药人为空
        prescriptionDetail.setCheckMedicationName("");
        // 处理处方价格
        this.handlePrescriptionPrice(prescriptionDetail, agencyId);
    }

    /**
     * 新处方显示处理
     *
     * @param
     * @param recomInfo          推荐单处方信息
     * @param prescriptionDetail 返回VO
     * @throws BusinessException
     * @Description
     * @author wangchuan
     * @Date 2017年7月28日
     * @since V2.9.0
     */
    private void handleNewPrescription(DrMedicationRecomInfo recomInfo, PrescriptionDetailVO prescriptionDetail, Integer agencyId, boolean showHosUrl) throws BusinessException {
        //默认桐庐签章
        if (showHosUrl) {
            prescriptionDetail.setHospitalSealUrl(IMG_URL + AgencyNewContant.getTongLuPrescriptionHistoryUrl(prescriptionDetail.getCreatedAt()));
        }
        //互联网医院签章，图片
        if (AgencyNewContant.HAINAN_AGENCY.equals(agencyId)) {
            prescriptionDetail.setTitle(AgencyNewContant.getHainanAgencyName(prescriptionDetail.getCreatedAt()) + PRESCRIPTION_POSTFIX);
            if (showHosUrl) {
                prescriptionDetail.setHospitalSealUrl(IMG_URL + AgencyNewContant.getHainanPrescriptionHistoryUrl(prescriptionDetail.getCreatedAt()));
            }
        } else if (AgencyNewContant.TONGLU_AGENCY.equals(agencyId)) {
            prescriptionDetail.setTitle(AgencyNewContant.getTongLuAgencyName(prescriptionDetail.getCreatedAt()) + PRESCRIPTION_POSTFIX);
        }

        /*
         * 由医生服务提供信息
         */
        prescriptionDetail.setDoctorName(recomInfo.getDoctorName());
        prescriptionDetail.setDepartmentName(recomInfo.getDepartmentName());
        prescriptionDetail.setPatientName(recomInfo.getPatientName());
        prescriptionDetail.setPatientAge(recomInfo.getPatientAge());
        String ageUnit = AgeUnitEunm.YEAR.getUnit();// 默认年龄单位为岁
        if (StringUtils.isNotEmpty(recomInfo.getPatientAgeUnit())) {
            ageUnit = recomInfo.getPatientAgeUnit();
        }
        prescriptionDetail.setPatientAgeUnit(ageUnit);
        prescriptionDetail.setPatientGender(recomInfo.getPatientGender());

        // 处方有效期
        prescriptionDetail.setExpireDesc(ConfigUtil.getString("prescription.expire.desc"));
        // 慢性病描述
        prescriptionDetail.setChronicDisease(recomInfo.getTips());

        // 药师姓名
        String pharmacistName = "";
        if (StringUtils.isEmpty(recomInfo.getPharmacistName())) {
            RecomAuditLog recomAuditLog = recomAuditLogDao.findByRecomId(recomInfo.getRecommendId());
            pharmacistName = Objects.isNull(recomAuditLog) || StringUtils.isEmpty(recomAuditLog.getPharmacistName()) ? "system" : recomAuditLog.getPharmacistName();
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
        // 是否显示药师签章
        prescriptionDetail.setShowPharmacistSignature(PrescriptionDetailVO.SHOW_SIGNATURE_TRUE);
        //返回核对发药数据
        prescriptionDetail.setCheckMedicationName(recomInfo.getCheckMedicationName() == null ? "" : recomInfo
                .getCheckMedicationName());
        if (AgencyNewContant.HAINAN_AGENCY.equals(agencyId)) {
            // 签章名称信息
            prescriptionDetail.setSignatureContent(AgencyNewContant.getHainanAgencyName(prescriptionDetail.getCreatedAt()) + SIGNATURE_POSTFIX);
        } else if (AgencyNewContant.TONGLU_AGENCY.equals(agencyId)) {
            prescriptionDetail.setSignatureContent(AgencyNewContant.getTongLuAgencyName(prescriptionDetail.getCreatedAt()) + SIGNATURE_POSTFIX);
        }
        this.handlePrescriptionPrice(prescriptionDetail, agencyId);
    }

    /**
     * 推荐单中商品列表属性复制
     *
     * @param source
     * @param target
     * @param recommendSkuMap
     * @Description
     * @author wangchuan
     * @Date 2017年7月28日
     * @since V2.9.0
     */
    private void copyRecomDetail(List<MedicationRecomDetail> source, List<PrescriptionItemVO> target, Map<Long, RecommendSkuBO> recommendSkuMap) {
        for (MedicationRecomDetail detail : source) {
            PrescriptionItemVO item = new PrescriptionItemVO();
            item.setPid(detail.getPid());
            item.setSkuId(detail.getSkuId());
            //默认取合规化名称，兼容老数据无合规化名称——医生端V3.4.1新增- by gongbaoqiang 2018-11-08
            item.setSkuName(detail.getName());
            item.setName(detail.getRecomName() == null ? detail.getName() : detail.getRecomName());
            item.setCommonName(detail.getCommonName());
            item.setQuantity(detail.getQuantity());
            item.setUsages(detail.getUsages());
            // 字段名不一致，历史遗留问题
            item.setBackup(detail.getBakup());
            // 设置用法用量明细
            item.setDosageCycle(detail.getDosageCycle());
            item.setDosageCycleUnit(detail.getDosageCycleUnit());
            item.setDosageCount(detail.getDosageCount());
            item.setEachDosageCount(detail.getEachDosageCount());
            item.setEachDoseUnit(detail.getEachDoseUnit());
            item.setDrugCycle(detail.getDrugCycle());
            item.setDrugCycleUnit(detail.getDrugCycleUnit());
            item.setQuantityUnit(detail.getQuantityUnit());
            item.setUsageMethod(detail.getUsageMethod());
            item.setUsageTime(detail.getUsageTime());
            boolean containUsageDetail = false;
            if (detail.getUsageTime() != null && detail.getDosageCount() != null) {
                containUsageDetail = true;
            }
            item.setContainUsageDetail(containUsageDetail);
            //用法用量拼接
            StringBuilder sb = new StringBuilder();
            if (!Constants.CYCLE_UNIT_TWO_DAY.equals(detail.getDosageCycleUnit())) {
                sb.append(Constants.CYCLE_PREFIX);
            }
            if (null != detail.getDosageCycle() && !detail.getDosageCycle().equals(1d)) {
                sb.append(RecomBizUtil.subZeroAndDot(detail.getDosageCycle().toString()));
            }
            RecommendSkuBO recommendSkuBO = recommendSkuMap.get(detail.getSkuId());
            if (Objects.nonNull(recommendSkuBO)) {
                item.setUsage(recommendSkuBO.getUsage());
                item.setSalePrice(recommendSkuBO.getSalePrice());
                item.setSkuLabelInfoVOList(recommendSkuBO.getSkuLabelInfoVOList());
                item.setImageUrlList(recommendSkuBO.getImageUrlList());
            }
            item.setActivityCode(detail.getActivityCode());
            target.add(item);
        }
    }

    /**
     * 处理处方价格
     *
     * @param prescriptionDetail
     * @throws BusinessException
     */
    private void handlePrescriptionPrice(PrescriptionDetailVO prescriptionDetail, Integer agencyId) throws BusinessException {
        List<PrescriptionItemVO> itemVOList = prescriptionDetail.getItems();
        if (CollectionUtils.isNotEmpty(itemVOList)) {
            int totalPrice = 0;
            List<PrescriptionInstanceMedicationPolicy> packagePolicyList = prescriptionInstanceMedicationPolicyService.getPolicyListByInstanceSnList(Sets.newHashSet(prescriptionDetail.getSerialNumber())).stream().filter(s -> PrescriptionRelationBusinessTypeEnum.PACKAGE.getValue().equals(s.getBusinessType())).collect(Collectors.toList());
            List<Long> skuIds = Lists.newArrayList();
            if (CollectionUtil.isNotEmpty(packagePolicyList)) {
                PackageDetailReq req = PackageDetailReq.builder()
                        .packageCodeList(packagePolicyList.stream().map(PrescriptionInstanceMedicationPolicy::getBusinessCode).collect(Collectors.toList()))
                        .needQueryUsage(Boolean.TRUE)
                        .allowQueryLabelInfo(Boolean.TRUE)
                        .build();
                Map<Long, PrescriptionInstanceMedicationPolicy> policyMap = packagePolicyList.stream().collect(toMap(PrescriptionInstanceMedicationPolicy::getSkuId, Function.identity()));
                Map<String, PackageDetailResponse> packageDetailResponseMap = mallServicePlus.getPackageDetailInfoList(req).stream().collect(toMap(s -> s.getPackageSkuInfo().getSkuCode(), dto -> dto, (v1, v2) -> v1));
                AtomicReference<Long> finalTotalPrice = new AtomicReference<>(0L);
                for (PrescriptionItemVO prescriptionItemVO : itemVOList) {
                    PrescriptionInstanceMedicationPolicy policy = policyMap.get(prescriptionItemVO.getSkuId());
                    if (Objects.isNull(policy)) {
                        continue;
                    }
                    PackageDetailResponse packageDetailResponse = packageDetailResponseMap.get(policy.getSkuCode());
                    if (Objects.isNull(packageDetailResponse)) {
                        continue;
                    }
                    PackageDetailResponse.PackageSkuInfo packageSkuInfo = packageDetailResponse.getPackageSkuInfo();
                    Integer quantity = prescriptionItemVO.getQuantity();
                    Long amount = packageDetailResponse.getPackagePrice() * (quantity / packageSkuInfo.getAmount());
                    int count = quantity % packageSkuInfo.getAmount();
                    if (count != 0) {
                        amount += count * packageSkuInfo.getPreferentialPrice();
                    }
                    skuIds.add(prescriptionItemVO.getSkuId());
                    prescriptionItemVO.setSalePrice(BigDecimalUtil.F2Y(packageSkuInfo.getPreferentialPrice()).toString());
                    finalTotalPrice.set(finalTotalPrice.get() + amount);
                }
                totalPrice += finalTotalPrice.get();
            } else {
                List<PrescriptionItemVO> packageSkuInfoList = itemVOList.stream().filter(s -> StrUtil.isNotBlank(s.getActivityCode())).collect(Collectors.toList());
                if (CollectionUtil.isNotEmpty(packagePolicyList)) {
                    PackageDetailReq req = PackageDetailReq.builder()
                            .packageCodeList(packageSkuInfoList.stream().map(PrescriptionItemVO::getActivityCode).collect(Collectors.toList()))
                            .needQueryUsage(Boolean.TRUE)
                            .allowQueryLabelInfo(Boolean.TRUE)
                            .build();
                    Map<String, PackageDetailResponse> packageDetailResponseMap = mallServicePlus.getPackageDetailInfoList(req).stream().collect(toMap(s -> s.getPackageSkuInfo().getSkuCode(), dto -> dto, (v1, v2) -> v1));
                    AtomicReference<Long> finalTotalPrice = new AtomicReference<>(0L);
                    for (PrescriptionItemVO skuInfo : packageSkuInfoList) {
                        PackageDetailResponse packageDetailResponse = packageDetailResponseMap.get(skuInfo.getActivityCode());
                        PackageDetailResponse.PackageSkuInfo packageSkuInfo = packageDetailResponse.getPackageSkuInfo();
                        Integer quantity = skuInfo.getQuantity();
                        Long amount = packageDetailResponse.getPackagePrice() * (quantity / packageSkuInfo.getAmount());
                        int count = quantity % packageSkuInfo.getAmount();
                        if (count != 0) {
                            amount += count * packageSkuInfo.getPreferentialPrice();
                        }
                        skuIds.add(skuInfo.getSkuId());
                        skuInfo.setSalePrice(BigDecimalUtil.F2Y(packageSkuInfo.getPreferentialPrice()).toString());
                        finalTotalPrice.set(finalTotalPrice.get() + amount);
                    }
                    totalPrice += finalTotalPrice.get();
                }
            }
            List<PrescriptionItemVO> skuItemVOS = itemVOList.stream().filter(s -> !skuIds.contains(s.getSkuId())).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(skuItemVOS)) {
                List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(MedicineDetailReq.builder()
                        .agencyId(Long.valueOf(agencyId))
                        .recommendSkuInfoList(skuItemVOS.stream().map(s -> RecommendSkuInfo.builder().skuId(s.getSkuId()).build()).collect(Collectors.toList()))
                        .enableCompatibleOld(Boolean.TRUE)
                        .build());
                Map<Long, List<MedicineDetailInfoVO>> skuIdAndMedicineDetailInfoVOMap = medicineDetailInfoVOS.stream().collect(groupingBy(MedicineDetailInfoVO::getSkuId));
                Map<Long, List<MedicineDetailInfoVO>> oldSkuIdAndMedicineDetailInfoVOMap = medicineDetailInfoVOS.stream().collect(groupingBy(MedicineDetailInfoVO::getOldSkuId));
                for (PrescriptionItemVO skuItemVO : skuItemVOS) {
                    List<MedicineDetailInfoVO> detailInfoVOS = skuIdAndMedicineDetailInfoVOMap.get(skuItemVO.getSkuId());
                    if (CollectionUtil.isEmpty(detailInfoVOS)) {
                        detailInfoVOS = oldSkuIdAndMedicineDetailInfoVOMap.get(skuItemVO.getSkuId());
                    }
                    if (CollectionUtil.isEmpty(detailInfoVOS)) {
                        continue;
                    }
                    totalPrice += detailInfoVOS.iterator().next().getPrice() * skuItemVO.getQuantity();
                }
            }
            prescriptionDetail.setTotalPrice(BigDecimalUtil.F2Y((long) totalPrice).toString());
            prescriptionDetail.setPrescriptionAmount(BigDecimalUtil.F2Y((long) totalPrice));
        }
    }

    @Override
    public PageVO<MedicationRecomVO> getListByPatient(Long patientId, Integer page, Integer num, Integer queryType) {
        int start = (page - 1) * num;
        List<MedicationRecomVO> list = medicationRecomMapper.getMedicationRecomByPatient(patientId, start, num, queryType);
        int count = medicationRecomMapper.getMedicationRecomByPatientCount(patientId, queryType);
        assignmentDoctorNameAndDrug(list);
        getOrderInfo(list);
        //已购买处方tab按订单生成时间展示
        if (Objects.equals(Constants.RecomStatusEunm.ALREADY_BUY.getCode(), queryType) && list.size() > 0) {
            List<MedicationRecomVO> medicationRecomVOS = new ArrayList<>();
            List<Long> longs = list.stream()
                    .map(MedicationRecomVO::getRecomOrderStatusVO)
                    .sorted(Comparator.comparing(RecomOrderVO::getCreatedAt).reversed())
                    .map(RecomOrderVO::getRecomId)
                    .collect(Collectors.toList());
            longs.forEach(l -> {
                list.forEach(s -> {
                    if (Objects.equals(l, s.getId())) {
                        medicationRecomVOS.add(s);
                    }
                });
            });
            return PageVO.newBuilder().totalCount(count).pageSize(num).pageNo(page).result(medicationRecomVOS).build();
        }
        return PageVO.newBuilder().totalCount(count).pageSize(num).pageNo(page).result(list).build();
    }

    @Override
    public PageVO<MedicationRecomVO> getListByPatientUserCenter(ListRecommendByParamDTO listRecommendByParamDTO) {
        int page = listRecommendByParamDTO.getPage();
        int num = listRecommendByParamDTO.getNum();
        int start = (page - 1) * num;

        // 处理就诊人 搜索
        List<Long> patientProfileIds = recomUtil.getSearchPatientProfileIds(listRecommendByParamDTO);
        listRecommendByParamDTO.setPatientProfileIds(patientProfileIds);
        if (StrUtil.isNotEmpty(listRecommendByParamDTO.getPatientProfileSearchKey()) && CollectionUtil.isEmpty(patientProfileIds)) {
            // 搜索不到就诊人  直接返回
            log.info("搜索不到就诊人  直接返回 patientProfileSearchKey={}", listRecommendByParamDTO.getPatientProfileSearchKey());
            return PageVO.newBuilder().totalCount(0).pageSize(num).pageNo(page).result(new ArrayList<>()).build();
        }

        // 1.增加了联合处方的查询逻辑
        Pair<Integer, List<MedicationRecomVO>> pageListPair = pageQueryParentInstanceRelation(start, num, listRecommendByParamDTO);
        int parentInstanceCount = pageListPair.getKey();
        List<MedicationRecomVO> parentInstanceMedicationRecomVOList = pageListPair.getValue();
        // 2.查询非联合处方的
        Pair<Integer, List<MedicationRecomVO>> pageQueryNoParentInstanceRelationPair = pageQueryNoParentInstanceRelation(listRecommendByParamDTO, start, num);
        Integer count = pageQueryNoParentInstanceRelationPair.getKey();
        List<MedicationRecomVO> list = pageQueryNoParentInstanceRelationPair.getValue();
        buildPatientUserCenterResponse(list);
        // 3.整合数据返回
        parentInstanceMedicationRecomVOList.addAll(list);
        parentInstanceMedicationRecomVOList.sort(Comparator.comparing(MedicationRecomVO::getCreatedAt).reversed());
        parentInstanceMedicationRecomVOList = parentInstanceMedicationRecomVOList.stream().skip(0).limit(num).collect(Collectors.toList());
        // 4.设置续方信息
        buildRequireInfo(parentInstanceMedicationRecomVOList);
        // 5.设置业务类型
        buildPolicyBusinessCodeList(parentInstanceMedicationRecomVOList);
        // 6.查询治疗方案or用药建议
        buildUnionPrescriptionInnerTypeByMedicationRecomVO(parentInstanceMedicationRecomVOList);

        // 处理就诊人  列表
        List<Long> ucPatientIds = parentInstanceMedicationRecomVOList.stream().map(MedicationRecomVO::getUcPatientId).distinct().collect(toList());
        List<PatientProfileCommonVO> profileCommonVOS = recomUtil.listPatientProfileCommonBatch(null, ucPatientIds);
        parentInstanceMedicationRecomVOList.forEach(s -> s.setPatientProfileCommonVO(recomUtil.getPatientProfileCommonVO(s.getUcPatientId(), s.getPatientProfileId(), profileCommonVOS)));

        return PageVO.newBuilder().totalCount(parentInstanceCount + count).pageSize(num).pageNo(page).result(parentInstanceMedicationRecomVOList).build();
    }

    @Override
    public List<MedicationRecomVO> getListByPatientUserCenterList(ListRecommendByParamDTO listRecommendByParamDTO) {
        // 1.增加了联合处方的查询逻辑
        List<MedicationRecomVO> parentInstanceMedicationRecomVOList = listQueryParentInstanceRelation(listRecommendByParamDTO);
        // 2.查询非联合处方的
        List<MedicationRecomVO> listQueryNoParentInstanceRelationPair = listQueryNoParentInstanceRelation(listRecommendByParamDTO);
        buildPatientUserCenterResponse(listQueryNoParentInstanceRelationPair);
        // 3.整合数据返回
        parentInstanceMedicationRecomVOList.addAll(listQueryNoParentInstanceRelationPair);
        parentInstanceMedicationRecomVOList.sort(Comparator.comparing(MedicationRecomVO::getCreatedAt).reversed());
        // 4.设置续方信息
        buildRequireInfo(parentInstanceMedicationRecomVOList);
        // 5.设置业务类型
        buildPolicyBusinessCodeList(parentInstanceMedicationRecomVOList);
        // 6.查询治疗方案or用药建议
        buildUnionPrescriptionInnerTypeByMedicationRecomVO(parentInstanceMedicationRecomVOList);
        return parentInstanceMedicationRecomVOList;
    }

    private void buildUnionPrescriptionInnerTypeByMedicationRecomVO(List<MedicationRecomVO> parentInstanceMedicationRecomVOList) {
        Set<String> parentSnList = parentInstanceMedicationRecomVOList.stream().map(MedicationRecomVO::getParentSn).filter(ObjectUtil::isNotNull).collect(toSet());
        if (CollectionUtil.isEmpty(parentSnList)) {
            return;
        }
        Map<String, Integer> unionPrescriptionInnerTypeMap = recomUtil.queryUnionPrescriptionInnerType(parentSnList);
        if (ObjectUtil.isNotEmpty(unionPrescriptionInnerTypeMap)) {
            parentInstanceMedicationRecomVOList.forEach(recomVO -> {
                recomVO.setUnionPrescriptionInnerType(unionPrescriptionInnerTypeMap.get(recomVO.getParentSn()));
            });
        }
    }

    @Override
    public PageVO<ApplicationRecordVO> getListApplicationRecord(ApplicationRecordDTO applicationRecordDTO) {
        int page = applicationRecordDTO.getPage();
        int num = applicationRecordDTO.getNum();
        int start = (page - 1) * num;
        applicationRecordDTO.setStart(start);
        // 直接查分页数据和总数
        Pair<Integer, List<ApplicationRecordVO>> pageListPair = pageQueryApplicationRecord(applicationRecordDTO);
        List<ApplicationRecordVO> value = pageListPair.getValue();
        PatientVO patientVO = patientFacadePlus.selectByUcUserId(applicationRecordDTO.getUcPatientIds().stream().findFirst().orElse(0L));
        value.forEach(item -> {
            item.setPatientName(Objects.isNull(item.getPatientName()) ? patientVO.getRealName() : item.getPatientName());
            item.setPatientId(Objects.isNull(item.getPatientId()) ? patientVO.getId() : item.getPatientId());
            item.setPatientAge(Objects.isNull(item.getPatientAge()) ? patientVO.getAge() : item.getPatientAge());
            item.setPatientGender(Objects.isNull(item.getPatientGender()) ? patientVO.getGender() : item.getPatientGender());
            item.setPatientHeadUrl(patientVO.getHeadUrl());
        });
        return PageVO.newBuilder().totalCount(pageListPair.getKey()).pageSize(num).pageNo(page).result(value).build();
    }


    private Pair<Integer, List<MedicationRecomVO>> pageQueryNoParentInstanceRelation(ListRecommendByParamDTO listRecommendByParamDTO, int start, int num) {
        // 1.查询符合条件的处方id
        List<Long> recommendIds = medicationRecomMapper.getRecomIdsByParam(listRecommendByParamDTO, start, num);
        if (CollectionUtil.isEmpty(recommendIds)) {
            return new Pair<>(0, Lists.newArrayList());
        }
        // 2.查询需要的数据
        List<MedicationRecomVO> medicationRecomVOList = medicationRecomMapper.getRecomDetailByIds(recommendIds);
        int count = 0;
        if (ObjectUtil.notEqual(Boolean.TRUE, listRecommendByParamDTO.getIgnoreTotalCount())) {
            count = medicationRecomMapper.getMedicationRecomByPatientCountUserCenter(listRecommendByParamDTO);
        }
        return new Pair<>(count, medicationRecomVOList);
    }

    private List<MedicationRecomVO> listQueryNoParentInstanceRelation(ListRecommendByParamDTO listRecommendByParamDTO) {
        // 1.查询符合条件的处方id
        List<Long> recommendIds = medicationRecomMapper.getRecomIdsByParamList(listRecommendByParamDTO);
        if (CollectionUtil.isEmpty(recommendIds)) {
            return Lists.newArrayList();
        }
        // 2.查询需要的数据
        List<MedicationRecomVO> medicationRecomVOList = medicationRecomMapper.getRecomDetailByIds(recommendIds);

        // 处理就诊人  列表
        List<MedicationRecomVO> toFillData = medicationRecomVOList.stream().filter(i -> i.getPatientProfileCommonVO() == null).collect(toList());
        if (CollectionUtil.isNotEmpty(toFillData)) {
            List<Long> ucPatientIds = toFillData.stream().map(MedicationRecomVO::getUcPatientId).distinct().collect(toList());
            List<PatientProfileCommonVO> profileCommonVOS = recomUtil.listPatientProfileCommonBatch(null, ucPatientIds);
            toFillData.forEach(s -> s.setPatientProfileCommonVO(recomUtil.getPatientProfileCommonVO(s.getUcPatientId(), s.getPatientProfileId(), profileCommonVOS)));
        }

        return medicationRecomVOList;
    }

    private void buildPolicyBusinessCodeList(List<MedicationRecomVO> parentInstanceMedicationRecomVOList) {
        Set<String> hasParentSnInstanceSnList = Sets.newHashSet();
        List<String> instanceSnList = Lists.newArrayList();
        parentInstanceMedicationRecomVOList.forEach(recomVO -> {
            if (StrUtil.isNotBlank(recomVO.getParentSn())) {
                hasParentSnInstanceSnList.addAll(recomVO.getInstanceSnList());
            } else {
                instanceSnList.add(recomVO.getSerialNumber());
            }
        });
        Map<String, Set<Integer>> instanceSnBusinessTypeListMap = prescriptionInstanceMedicationPolicyService.getPolicyListByInstanceSnList(hasParentSnInstanceSnList).stream()
                .collect(groupingBy(PrescriptionInstanceMedicationPolicy::getInstanceSn, mapping(PrescriptionInstanceMedicationPolicy::getBusinessType, toSet())));
        Set<String> oldInstanceSnBusinessTypeListMap = instanceRelationService.queryByInstanceSns(instanceSnList).stream()
                .filter(prescriptionInstanceRelation -> StrUtil.isNotBlank(prescriptionInstanceRelation.getParentSn()) && prescriptionInstanceRelation.getParentSn().startsWith(PropertyValueConstants.RECOMMEND_PRESCRIPTION_SN_PRE))
                .map(PrescriptionInstanceRelation::getInstanceSn)
                .collect(toSet());
        parentInstanceMedicationRecomVOList.forEach(recomVO -> {
            if (StrUtil.isNotBlank(recomVO.getParentSn())) {
                Set<Integer> policyBusinessCodeList = recomVO.getInstanceSnList().stream().map(instanceSnBusinessTypeListMap::get)
                        .filter(Objects::nonNull)
                        .flatMap(Collection::stream).collect(toSet());
                recomVO.setPolicyBusinessCodeList(policyBusinessCodeList);
            } else {
                if (oldInstanceSnBusinessTypeListMap.contains(recomVO.getSerialNumber())) {
                    recomVO.setPolicyBusinessCodeList(Sets.newHashSet(PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue()));
                }
            }
        });
    }

    private void buildRequireInfo(List<MedicationRecomVO> parentInstanceMedicationRecomVOList) {
        Set<Long> recommendIds = Sets.newHashSet();
        Set<String> parentInstanceSnList = Sets.newHashSet();
        parentInstanceMedicationRecomVOList.forEach(recomVO -> {
            if (recomVO.getHasParentInstanceSn()) {
                parentInstanceSnList.add(recomVO.getParentSn());
            } else {
                recommendIds.add(recomVO.getId());
            }
        });
        // 查询续方信息
        List<MedicationRequireInfoDTO> medicationRequireInfoDTOList = medicationRequireService.listMedicationRequireInfoByIdOrSnList(recommendIds, parentInstanceSnList);
        Map<Long, MedicationRequireInfoDTO> recommendIdRequireInfoMap = Maps.newHashMap();
        Map<String, MedicationRequireInfoDTO> parentInstanceSnRequireInfoMap = Maps.newHashMap();
        medicationRequireInfoDTOList.forEach(medicationRequireInfoDTO -> {
            if (Objects.nonNull(medicationRequireInfoDTO.getRecommendId())) {
                recommendIdRequireInfoMap.put(medicationRequireInfoDTO.getRecommendId(), medicationRequireInfoDTO);
            }
            if (StrUtil.isNotBlank(medicationRequireInfoDTO.getParentInstanceSn())) {
                parentInstanceSnRequireInfoMap.put(medicationRequireInfoDTO.getParentInstanceSn(), medicationRequireInfoDTO);
            }
        });
        // 设置续方信息
        parentInstanceMedicationRecomVOList.forEach(recomVO -> {
            MedicationRequireInfoDTO medicationRequireInfoDTO;
            if (recomVO.getHasParentInstanceSn()) {
                medicationRequireInfoDTO = parentInstanceSnRequireInfoMap.get(recomVO.getParentSn());
            } else {
                medicationRequireInfoDTO = recommendIdRequireInfoMap.get(recomVO.getId());
            }
            if (ObjectUtil.isNull(medicationRequireInfoDTO)) {
                return;
            }
            recomVO.setRequire(medicationRequireInfoDTO.getRequire());
            recomVO.setRequireButton(medicationRequireInfoDTO.getRequireButton());
            recomVO.setFailReason(medicationRequireInfoDTO.getFailReason());
            recomVO.setApplyStatus(medicationRequireInfoDTO.getApplyStatus());
            if (medicationRequireInfoDTO.getRequire() != null && Integer.valueOf(1).equals(recomVO.getShowReapplyButton())) {
                recomVO.setWhetherShow(Boolean.TRUE);
            }
        });
    }


    private void buildPatientUserCenterResponse(List<MedicationRecomVO> list) {
        // 1、设置处方药品信息
        Set<Long> recommendIds = Sets.newHashSet();
        Set<Long> healthIds = Sets.newHashSet();
        Set<String> prescriptionSnList = Sets.newHashSet();
        for (MedicationRecomVO medicationRecomVO : list) {
            if (Objects.equals(medicationRecomVO.getRecomType(), MedicationRecom.RECOM_TYPE_WESTERN)) {
                medicationRecomVO.setShowRequireButton(1);
                recommendIds.add(medicationRecomVO.getId());
            } else if (Objects.equals(medicationRecomVO.getRecomType(), MedicationRecom.RECOM_TYPE_HEALTH)) {
                medicationRecomVO.setShowRequireButton(1);
                healthIds.add(medicationRecomVO.getId());
            } else if (Objects.equals(medicationRecomVO.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
                prescriptionSnList.add(medicationRecomVO.getPrescriptionSn());
            }
        }
        Map<Long, List<MedicationRecomDetail>> recommendIdRecomDetailListMap = prescriptionRecommendService.listSkuName(recommendIds).stream().collect(groupingBy(MedicationRecomDetail::getRecommendId));
        Map<Long, List<DrHealthPrescriptionDetail>> recommendIdHealthDetailListMap = healthPrescriptionDetailDao.getHealthPrescriptionDetailList(healthIds).stream().collect(groupingBy(DrHealthPrescriptionDetail::getPrescriptionId));
        Map<String, String> prescriptionSnNameMap = prescriptionService.selectBySnList(prescriptionSnList).stream().collect(toMap(PrescriptionEntity::getPrescriptionSn, PrescriptionEntity::getPrescriptionName, (v1, v2) -> v1));
        list.forEach(recomVO -> {
            Integer expire = Objects.nonNull(recomVO.getExpireAt()) && recomVO.getExpireAt().before(new Date()) ? Constants.STATUS_YES : Constants.STATUS_NO;
            recomVO.setExpire(expire);
            Set<String> skuNameList = Sets.newHashSet();
            if (Objects.equals(recomVO.getRecomType(), MedicationRecom.RECOM_TYPE_WESTERN)) {
                skuNameList = recommendIdRecomDetailListMap.getOrDefault(recomVO.getId(), Lists.newArrayList()).stream().map(MedicationRecomDetail::getName).collect(Collectors.toSet());
            } else if (Objects.equals(recomVO.getRecomType(), MedicationRecom.RECOM_TYPE_HEALTH)) {
                skuNameList = recommendIdHealthDetailListMap.getOrDefault(recomVO.getId(), Lists.newArrayList()).stream().map(DrHealthPrescriptionDetail::getSkuName).collect(Collectors.toSet());
            } else if (Objects.equals(recomVO.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
                skuNameList.add(prescriptionSnNameMap.getOrDefault(recomVO.getPrescriptionSn(), ""));
            }
            recomVO.setSkuNameList(skuNameList);
        });
        // 3.设置订单信息
        getOrderInfo(list);
        // 4.处理诊断
        handleDiagnosis(Optional.of(list)
                .orElseGet(Collections::emptyList)  // 如果 list 为 null，则返回空列表
                .stream()
                .filter(r -> r != null && ObjectUtil.notEqual(r.getRecomType(), MedicationRecom.RECOM_TYPE_HEALTH))
                .collect(toList()));
    }


    private Pair<Integer, List<MedicationRecomVO>> pageQueryParentInstanceRelation(Integer start, Integer num, ListRecommendByParamDTO listRecommendByParamDTO) {
        // 1.联合处方编号查询
        List<String> parentInstanceRelationList = prescriptionInstanceRelationService.listParentInstanceRelation(listRecommendByParamDTO);
        // 2.查询所有联合处方对应的子处方信息
        Map<String, Set<String>> parentSnInstanceSnListMap = prescriptionInstanceRelationService.queryPrescriptionByParentSn(parentInstanceRelationList).stream()
                .collect(groupingBy(PrescriptionInstanceRelation::getParentSn, Collectors.mapping(PrescriptionInstanceRelation::getInstanceSn, Collectors.toSet())));
        Set<String> allInstanceSn = parentSnInstanceSnListMap.values().stream().flatMap(Collection::stream).collect(Collectors.toSet());
        List<MedicationRecomVO> medicationRecomVoList = prescriptionRecommendService.medicationRecomByInstanceSnList(allInstanceSn, listRecommendByParamDTO);
        List<MedicationRecomVO> healthRecomRecomVoList = prescriptionRecommendService.unitedHealthRecomByInstanceSnList(allInstanceSn, listRecommendByParamDTO);
        medicationRecomVoList.addAll(healthRecomRecomVoList);
        if (CollectionUtil.isEmpty(medicationRecomVoList)) {
            log.info("未获取到该用户符合条件的处方实例信息，不处理，请求的参数为：getListByPatientUserCenterDto：{}", JSONUtil.toJsonStr(listRecommendByParamDTO));
            return Pair.of(0, Lists.newArrayList());
        }
        // 3.组装之前的参数
        buildPatientUserCenterResponse(medicationRecomVoList);
        // 4.组合联合处方的返回值
        Map<String, MedicationRecomVO> instanceSnRecomVoMap = medicationRecomVoList.stream().collect(toMap(MedicationRecomVO::getSerialNumber, dto -> dto, (v1, v2) -> v1));
        List<MedicationRecomVO> medicationRecomVOResultList = Lists.newArrayListWithCapacity(parentSnInstanceSnListMap.size());

        for (Map.Entry<String, Set<String>> stringSetEntry : parentSnInstanceSnListMap.entrySet()) {
            String parentSn = stringSetEntry.getKey();
            Set<String> instanceSnList = stringSetEntry.getValue();
            List<MedicationRecomVO> medicationRecomVOList = instanceSnList.stream().map(instanceSnRecomVoMap::get).filter(Objects::nonNull).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(medicationRecomVOList)) {
                continue;
            }
            // 当前查询条件下联合处方仅有健康辅助方满足要求，不返回（因为这个接口只用于处方查询，健康辅助方不走这个）
            if (medicationRecomVOList.stream().allMatch(recomVO -> Objects.equals(recomVO.getRecomType(), MedicationRecom.RECOM_TYPE_HEALTH))) {
                continue;
            }
            // 排序，把健康辅助方放在最后
            medicationRecomVOList.sort(Comparator.comparing(MedicationRecomVO::getRecomType, Comparator.nullsLast(Integer::compareTo)));
            // 设置父处方
            MedicationRecomVO medicationRecomVO = BeanUtil.copyProperties(medicationRecomVOList.get(0), MedicationRecomVO.class);
            if(parentSn!=null){
                medicationRecomVO.setShowReapplyButton(1);
            }
            medicationRecomVO.setParentSn(parentSn);
            medicationRecomVO.setInstanceSnList(instanceSnList);
            // 整合父处方的详情（诊断、药品）
            List<String> chineseDiagnosis = Lists.newArrayList();
            List<String> westernDiagnosis = Lists.newArrayList();
            Set<String> skuNameList = Sets.newHashSet();
            medicationRecomVOList.forEach(recommendVo -> {
                chineseDiagnosis.addAll(CollectionUtil.defaultIfEmpty(recommendVo.getChineseDiagnosis(), Lists.newArrayList()));
                westernDiagnosis.addAll(CollectionUtil.defaultIfEmpty(recommendVo.getWesternDiagnosis(), Lists.newArrayList()));
                skuNameList.addAll(CollectionUtil.defaultIfEmpty(recommendVo.getSkuNameList(), Sets.newHashSet()));
            });
            medicationRecomVO.setChineseDiagnosis(CollectionUtil.distinct(chineseDiagnosis));
            medicationRecomVO.setWesternDiagnosis(CollectionUtil.distinct(westernDiagnosis));
            medicationRecomVO.setSkuNameList(skuNameList);
            // 审核状态
            boolean anyMatch = medicationRecomVOList.stream().filter(recomVO -> ObjectUtil.notEqual(MedicationRecom.RECOM_TYPE_HEALTH, recomVO.getRecomType()))
                    .anyMatch(recomVO -> Objects.equals(1, recomVO.getAuditStatus()));
            medicationRecomVO.setAuditStatus(anyMatch ? 1 : 2);
            // 联合处方中只有健康用品时不能续方，其余都可以续方
            medicationRecomVO.setShowRequireButton(1);
            medicationRecomVOResultList.add(medicationRecomVO);
        }
        // 5.设置分页参数
        medicationRecomVOResultList.sort(Comparator.comparing(MedicationRecomVO::getCreatedAt).reversed());
        int total = medicationRecomVOResultList.size();
        medicationRecomVOResultList = medicationRecomVOResultList.stream().skip(start).limit(num).collect(Collectors.toList());
        return Pair.of(total, medicationRecomVOResultList);
    }

    private List<MedicationRecomVO> listQueryParentInstanceRelation(ListRecommendByParamDTO listRecommendByParamDTO) {
        // 1.联合处方编号查询
        List<String> parentInstanceRelationList = prescriptionInstanceRelationService.listParentInstanceRelation(listRecommendByParamDTO);
        // 2.查询所有联合处方对应的子处方信息
        Map<String, Set<String>> parentSnInstanceSnListMap = prescriptionInstanceRelationService.queryPrescriptionByParentSn(parentInstanceRelationList).stream()
                .collect(groupingBy(PrescriptionInstanceRelation::getParentSn, Collectors.mapping(PrescriptionInstanceRelation::getInstanceSn, Collectors.toSet())));
        Set<String> allInstanceSn = parentSnInstanceSnListMap.values().stream().flatMap(Collection::stream).collect(Collectors.toSet());
        List<MedicationRecomVO> medicationRecomVoList = prescriptionRecommendService.medicationRecomByInstanceSnList(allInstanceSn, listRecommendByParamDTO);
        List<MedicationRecomVO> healthRecomRecomVoList = prescriptionRecommendService.unitedHealthRecomByInstanceSnList(allInstanceSn, listRecommendByParamDTO);
        medicationRecomVoList.addAll(healthRecomRecomVoList);
        if (CollectionUtil.isEmpty(medicationRecomVoList)) {
            log.info("listQueryParentInstanceRelation 未获取到该用户符合条件的处方实例信息，不处理，请求的参数为：getListByPatientUserCenterDto：{}", JSONUtil.toJsonStr(listRecommendByParamDTO));
            return Lists.newArrayList();
        }
        // 3.组装之前的参数
        buildPatientUserCenterResponse(medicationRecomVoList);
        // 4.组合联合处方的返回值
        Map<String, MedicationRecomVO> instanceSnRecomVoMap = medicationRecomVoList.stream().collect(toMap(MedicationRecomVO::getSerialNumber, dto -> dto, (v1, v2) -> v1));
        List<MedicationRecomVO> medicationRecomVOResultList = Lists.newArrayListWithCapacity(parentSnInstanceSnListMap.size());

        for (Map.Entry<String, Set<String>> stringSetEntry : parentSnInstanceSnListMap.entrySet()) {
            String parentSn = stringSetEntry.getKey();
            Set<String> instanceSnList = stringSetEntry.getValue();
            List<MedicationRecomVO> medicationRecomVOList = instanceSnList.stream().map(instanceSnRecomVoMap::get).filter(Objects::nonNull).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(medicationRecomVOList)) {
                continue;
            }
            // 当前查询条件下联合处方仅有健康辅助方满足要求，不返回（因为这个接口只用于处方查询，健康辅助方不走这个）
            if (medicationRecomVOList.stream().allMatch(recomVO -> Objects.equals(recomVO.getRecomType(), MedicationRecom.RECOM_TYPE_HEALTH))) {
                continue;
            }
            // 排序，把健康辅助方放在最后
            medicationRecomVOList.sort(Comparator.comparing(MedicationRecomVO::getRecomType, Comparator.nullsLast(Integer::compareTo)));
            // 设置父处方
            MedicationRecomVO medicationRecomVO = BeanUtil.copyProperties(medicationRecomVOList.get(0), MedicationRecomVO.class);
            if(parentSn!=null){
                medicationRecomVO.setShowReapplyButton(1);
            }
            medicationRecomVO.setParentSn(parentSn);
            medicationRecomVO.setInstanceSnList(instanceSnList);
            // 整合父处方的详情（诊断、药品）
            List<String> chineseDiagnosis = Lists.newArrayList();
            List<String> westernDiagnosis = Lists.newArrayList();
            Set<String> skuNameList = Sets.newHashSet();
            medicationRecomVOList.forEach(recommendVo -> {
                chineseDiagnosis.addAll(CollectionUtil.defaultIfEmpty(recommendVo.getChineseDiagnosis(), Lists.newArrayList()));
                westernDiagnosis.addAll(CollectionUtil.defaultIfEmpty(recommendVo.getWesternDiagnosis(), Lists.newArrayList()));
                skuNameList.addAll(CollectionUtil.defaultIfEmpty(recommendVo.getSkuNameList(), Sets.newHashSet()));
            });
            medicationRecomVO.setChineseDiagnosis(CollectionUtil.distinct(chineseDiagnosis));
            medicationRecomVO.setWesternDiagnosis(CollectionUtil.distinct(westernDiagnosis));
            medicationRecomVO.setSkuNameList(skuNameList);
            // 审核状态
            boolean anyMatch = medicationRecomVOList.stream().filter(recomVO -> ObjectUtil.notEqual(MedicationRecom.RECOM_TYPE_HEALTH, recomVO.getRecomType()))
                    .anyMatch(recomVO -> Objects.equals(1, recomVO.getAuditStatus()));
            medicationRecomVO.setAuditStatus(anyMatch ? 1 : 2);
            // 联合处方中只有健康用品时不能续方，其余都可以续方
            medicationRecomVO.setShowRequireButton(1);
            medicationRecomVOResultList.add(medicationRecomVO);
        }
        medicationRecomVOResultList.sort(Comparator.comparing(MedicationRecomVO::getCreatedAt).reversed());

        List<MedicationRecomVO> toFillData = medicationRecomVOResultList.stream().filter(i -> i.getPatientProfileCommonVO() == null).collect(toList());
        if (CollectionUtil.isNotEmpty(toFillData)) {
            List<PatientProfileCommonVO> commons = recomUtil.listPatientProfileCommonBatch(null, toFillData.stream().map(MedicationRecomVO::getUcPatientId).collect(toList()));
            toFillData.stream().forEach(i -> {
                i.setPatientProfileCommonVO(recomUtil.getPatientProfileCommonVO(i.getUcPatientId(), i.getPatientProfileId(), commons));
            });
        }
        return medicationRecomVOResultList;
    }

    private Pair<Integer, List<ApplicationRecordVO>> buildEmptyResult(String logMsg, Object... params) {
        log.info(logMsg, params);
        ApplicationRecordVO emptyRecord = new ApplicationRecordVO();
        emptyRecord.setEmpty(Boolean.TRUE);
        return Pair.of(0, Collections.singletonList(emptyRecord));
    }


    private Pair<Integer, List<ApplicationRecordVO>> pageQueryApplicationRecord(ApplicationRecordDTO applicationRecordDTO) {
        // 兼容老数据，并获取联合用药和诊断
        UnitePrescriptionDetailVO unitePrescriptionDetailVO = prescriptionService.uniteMedicationDetail(applicationRecordDTO.getParentSn(), applicationRecordDTO.getRecommendType(), applicationRecordDTO.getInstanceId());
        // 查询分页数据带总数
        Pair<Integer, List<MedicationRequire>> requirePage = medicationRequireService.pageMedicationRequireByParentInstanceSnList(unitePrescriptionDetailVO.getParentSn(), applicationRecordDTO.getStart(), applicationRecordDTO.getNum());

        List<MedicationRequire> requireList = requirePage.getValue();

        if (CollectionUtil.isEmpty(requireList)) {
            return buildEmptyResult("未找到MedicationRequire记录，parentSn: {}", applicationRecordDTO.getParentSn());
        }
        //获取数据
        ApplicationRecordVO applicationRecordVO = prescriptionService.mapToApplicationRecordVO(unitePrescriptionDetailVO);

        //构建结果
        Map<Long, ApplicationRecordVO> idToRecordMap = buildIdToRecordMap(requireList);
        supplementDiagnosisAndSkuInfo(applicationRecordVO, requireList, idToRecordMap);

        //返回分页数据
        List<ApplicationRecordVO> resultList = requireList.stream().map(req -> idToRecordMap.get(req.getId())).collect(Collectors.toList());

        //是否仅健康辅助方
        dealSingleHealthPrescriptionFlag(requireList, resultList);

        //处理提醒文案
        dealReminderMsg(requireList, resultList);

        //患者信息取处方中的
        dealPatientInfo(resultList);

        return Pair.of(resultList.size(), resultList);
    }

    private void dealPatientInfo(List<ApplicationRecordVO> resultList) {
        Set<String> parentSns = resultList.stream().map(ApplicationRecordVO::getInstanceSn).collect(toSet());
        List<PrescriptionInstanceRelation> instanceRelations = prescriptionInstanceRelationService.listByParentSn(parentSns);

        if (!containsOnlyHealthAid(instanceRelations)) {
            instanceRelations = instanceRelations.stream()
                    .filter(v -> !Objects.equals(v.getInstanceBusinessType(), com.drstrong.health.common.enums.PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue()))
                    .collect(toList());
        }

        Map<String, PrescriptionInstanceRelation> instanceRelationMap = instanceRelations.stream().collect(toMap(PrescriptionInstanceRelation::getParentSn, v -> v, (v1, v2) -> v2));

        Map<String, String> serialNumberMap = instanceRelations.stream().collect(toMap(PrescriptionInstanceRelation::getParentSn, PrescriptionInstanceRelation::getInstanceSn, (v1, v2) -> v2));
        List<String> otherSn = new ArrayList<>();
        List<String> healthSn = new ArrayList<>();
        resultList.forEach(p -> {
            if (Objects.equals(p.getSingleHealthPrescriptionFlag(), Boolean.TRUE)) {
                healthSn.add(instanceRelationMap.get(p.getInstanceSn()).getInstanceSn());
            } else {
                otherSn.add(instanceRelationMap.get(p.getInstanceSn()).getInstanceSn());
            }
        });
        //获取处方上的患者信息
        Map<String, DrMedicationRecomInfo> recomInfoMap = new HashMap<>();
        Map<String, DrHealthPrescription> healthInfoMap = new HashMap<>();

        if (CollUtil.isNotEmpty(otherSn)) {
            List<MedicationRecom> medicationRecomInfos = medicationRecomService.getBySerialNumbers(new HashSet<>(otherSn));
            Map<Long, String> idToSerialNumber = medicationRecomInfos.stream().collect(toMap(MedicationRecom::getId, MedicationRecom::getSerialNumber, (k1, k2) -> k1));
            Set<Long> ids = medicationRecomInfos.stream().map(MedicationRecom::getId).collect(toSet());
            List<DrMedicationRecomInfo> recomInfoByRecomIds = medicationRecomInfoDao.getRecomInfoByRecomIds(ids);
            recomInfoByRecomIds.forEach(v -> {
                recomInfoMap.put(idToSerialNumber.get(v.getRecommendId()), v);
            });
        }

        if (CollUtil.isNotEmpty(healthSn)) {
            List<DrHealthPrescription> healthPrescriptionInfos = healthPrescriptionService.getBySerialNumbers(new HashSet<>(healthSn));
            healthInfoMap = healthPrescriptionInfos.stream().collect(toMap(DrHealthPrescription::getSerialNumber, v -> v, (k1, k2) -> k1));
        }

        Map<String, DrHealthPrescription> finalHealthInfoMap = healthInfoMap;
        resultList.forEach(v -> {
            if (Objects.nonNull(recomInfoMap.get(serialNumberMap.get(v.getInstanceSn())))){
                v.setPatientName(recomInfoMap.get(serialNumberMap.get(v.getInstanceSn())).getPatientName());
                v.setPatientId(recomInfoMap.get(serialNumberMap.get(v.getInstanceSn())).getPatientId());
                v.setPatientAge(recomInfoMap.get(serialNumberMap.get(v.getInstanceSn())).getPatientAge());
                v.setPatientGender(recomInfoMap.get(serialNumberMap.get(v.getInstanceSn())).getPatientGender());
            }else if (Objects.nonNull(finalHealthInfoMap.get(serialNumberMap.get(v.getInstanceSn())))){
                v.setPatientId(finalHealthInfoMap.get(serialNumberMap.get(v.getInstanceSn())).getPatientId());
                v.setPatientName(finalHealthInfoMap.get(serialNumberMap.get(v.getInstanceSn())).getPatientName());
                v.setPatientAge(finalHealthInfoMap.get(serialNumberMap.get(v.getInstanceSn())).getPatientAge());
                v.setPatientGender(finalHealthInfoMap.get(serialNumberMap.get(v.getInstanceSn())).getPatientGender());
            }
        });
    }

    private void dealSingleHealthPrescriptionFlag(List<MedicationRequire> requireList, List<ApplicationRecordVO> resultList) {
        List<Long> requireIds = requireList.stream().map(MedicationRequire::getId).collect(toList());
        List<MedicationRequireDetail> requireDetails = medicationRequireDetailDao.findByRequireIdIn(requireIds);
        Map<Long, List<MedicationRequireDetail>> requireDetailMap = requireDetails.stream().collect(groupingBy(MedicationRequireDetail::getRequireId));
        for (ApplicationRecordVO s : resultList) {
            List<MedicationRequireDetail> medicationRequireDetails = requireDetailMap.get(s.getRequireId());
            if (CollUtil.isEmpty(medicationRequireDetails)) {
                continue;
            }
            s.setSingleHealthPrescriptionFlag(medicationRequireDetails.stream().allMatch(detail -> ProductTypeEnum.HEALTH.getCode().equals(detail.getProductType())));
        }
    }

    private void dealReminderMsg(List<MedicationRequire> medicationRequires, List<ApplicationRecordVO> resultList) {
        if (CollUtil.isEmpty(resultList)) {
            return;
        }
        String instanceSn = resultList.stream().findFirst().orElse(new ApplicationRecordVO()).getInstanceSn();
        Map<String, Boolean> checked = medicationRequireService.checkHasInProgressRequire(Lists.newArrayList(instanceSn));
        resultList.forEach(result -> {
            Set<Integer> buttons = new HashSet<>();
            Integer applySubStatus = result.getApplySubStatus();
            Integer applyStatus = result.getApplyStatus();
            MedicationRequireApplySubStatusEnum statusEnum = MedicationRequireApplySubStatusEnum.byValue(applySubStatus);
            switch(statusEnum){
                case MANUAL_WAIT:
                case AUTO_FAIL_STOCK_NOT_ENOUGH:
                    if (MedicationRequireApplyStatusEnum.DEFAULT.getValue().equals(applyStatus)) {
                        result.setReminderCode(RequireReminderEnum.REQUIRE_APPLY_SUBMIT.getCode());
                    } else if (MedicationRequireApplyStatusEnum.ALREADY_RENEWED.getValue().equals(applyStatus)) {
                        result.setReminderCode(RequireReminderEnum.PRESCRIPTION_ISSUED_HISTORY.getCode());
                    } else if (MedicationRequireApplyStatusEnum.PAUSE.getValue().equals(applyStatus)) {
                        result.setReminderCode(RequireReminderEnum.PAUSE_MEDICINE.getCode());
                    } else if (MedicationRequireApplyStatusEnum.LOSE_EFFICACY.getValue().equals(applyStatus)) {
                        result.setReminderCode(RequireReminderEnum.REQUIRE_EXPIRE.getCode());
                    } else if (MedicationRequireApplyStatusEnum.BD_OTHER_PRESCRIBE.getValue().equals(applyStatus)) {
                        result.setReminderCode(RequireReminderEnum.DOCTOR_OPEN_PRESCRIPTION.getCode());
                    } else if (MedicationRequireApplyStatusEnum.BD_CANCEL_PRESCRIBE.getValue().equals(applyStatus)) {
                        result.setReminderCode(RequireReminderEnum.NO_REQUIRE.getCode());
                    }
                    break;
                case COMMUNICATING:
                    result.setReminderCode(RequireReminderEnum.DOCTOR_COMMUNICATING.getCode());
                    break;
                case COMMUNICATING_FINISH:
                case BD_OTHER_PRESCRIBE:
                    result.setReminderCode(RequireReminderEnum.DOCTOR_OPEN_PRESCRIPTION.getCode());
                    break;
                case BD_CANCEL_PRESCRIBE:
                    result.setReminderCode(RequireReminderEnum.NO_REQUIRE.getCode());
                    break;
                case PAUSE:
                    result.setReminderCode(RequireReminderEnum.PAUSE_MEDICINE.getCode());
                    break;
                case EXPIRED:
                    result.setReminderCode(RequireReminderEnum.REQUIRE_EXPIRE.getCode());
                    if (!checked.get(instanceSn)) {
                        buttons.add(PatientMyRecomButtonsEnum.APPLY_AGAIN.getCode());
                    }
                    break;
                default:
                    // 其他状态不处理
                    break;
            }
            result.setShowButtons(buttons);
        });

        //issuedRequires 特殊处理 医生已开具处方的续方
        List<MedicationRequire> issuedRequires = medicationRequires.stream()
                .filter(v -> MedicationRequireApplySubStatusEnum.MANUAL_SUCCESS.getValue().equals(v.getApplySubStatus()) || MedicationRequireApplySubStatusEnum.AUTO_SUCCESS.getValue().equals(v.getApplySubStatus()))
                .collect(toList());


        if (CollUtil.isNotEmpty(issuedRequires)){
            Long ucPatientId = UserUtil.getUserId();
            //获取未购买列表
            MergeRecomListRequest mergeRecomListRequest = new MergeRecomListRequest();
            mergeRecomListRequest.setUcPatientId(ucPatientId);
            mergeRecomListRequest.setRecomStatus(0);
            mergeRecomListRequest.setQueryAll(Boolean.TRUE);
            List<MergeRecomListResultVO> noBuyMergeList = getMergeRecomList(mergeRecomListRequest);
            Set<String> noBuyParentSns = noBuyMergeList.stream().map(MergeRecomListResultVO::getParentSn).collect(toSet());
            List<PrescriptionInstanceRelation> noBuyInstanceRelations = prescriptionInstanceRelationService.listByParentSn(noBuyParentSns);
            Map<String, PrescriptionInstanceRelation> noBuyInstanceRelationsMap = noBuyInstanceRelations.stream().collect(toMap(PrescriptionInstanceRelation::getParentSn, v -> v, (v1, v2) -> v2));

            issuedRequires.forEach(require -> {
                PrescriptionInstanceRelation prescriptionInstanceRelation = noBuyInstanceRelationsMap.get(require.getNewParentInstanceSn());
                if (Objects.isNull(prescriptionInstanceRelation)) {
                    //未购买中未找到，说明已购
                    resultList.forEach(r -> {
                        if (Objects.nonNull(r.getNewInstanceSn()) && r.getNewInstanceSn().equals(require.getNewParentInstanceSn())) {
                            r.setReminderCode(r.getSingleHealthPrescriptionFlag() ? RequireReminderEnum.HEALTH_PRESCRIPTION_ISSUED_HISTORY.getCode() : RequireReminderEnum.PRESCRIPTION_ISSUED_HISTORY.getCode());
                            r.setShowButtons(Sets.newHashSet());
                        }
                    });
                    return;
                }
                if (prescriptionInstanceRelation.getSendState() == 1) {
                    //已发送
                    resultList.forEach(r -> {
                        if (Objects.nonNull(r.getNewInstanceSn()) && r.getNewInstanceSn().equals(require.getNewParentInstanceSn())) {
                            r.setReminderCode(r.getSingleHealthPrescriptionFlag() ? RequireReminderEnum.HEALTH_PRESCRIPTION_ISSUED.getCode() : RequireReminderEnum.PRESCRIPTION_ISSUED.getCode());
                            r.setShowButtons(Sets.newHashSet(PatientMyRecomButtonsEnum.BUY_NOW.getCode()));
                        }
                    });
                } else {
                    //未发送
                    resultList.forEach(r -> {
                        if (Objects.nonNull(r.getNewInstanceSn()) && r.getNewInstanceSn().equals(require.getNewParentInstanceSn())) {
                            r.setReminderCode(RequireReminderEnum.REQUIRE_APPLY_SUBMIT.getCode());
                            r.setShowButtons(Sets.newHashSet());
                        }
                    });
                }
            });

        }

    }


    private void supplementDiagnosisAndSkuInfo(ApplicationRecordVO medicationRecomVoList, List<MedicationRequire> requireList, Map<Long, ApplicationRecordVO> idToRecordMap) {
        idToRecordMap.values().forEach(record -> {
            record.setWesternDiagnosis(medicationRecomVoList.getWesternDiagnosis());
            record.setChineseDiagnosis(medicationRecomVoList.getChineseDiagnosis());
            record.setSkuNameList(medicationRecomVoList.getSkuNameList());
            record.setChineseMedicine(medicationRecomVoList.getChineseMedicine());
        });

    }

    private Map<Long, ApplicationRecordVO> buildIdToRecordMap(List<MedicationRequire> requireList) {
        return requireList.stream().collect(Collectors.toMap(MedicationRequire::getId,
                require -> {
                    ApplicationRecordVO vo = new ApplicationRecordVO();
                    vo.setInstanceSn(require.getParentInstanceSn());
                    vo.setApplyResult(MedicationRequireApplyStatusEnum.getDescriptionByValue(require.getApplyStatus()));
                    vo.setImageStatus(MedicationRequireApplyStatusEnum.getStatusByValue(require.getApplyStatus()));
                    vo.setCreatedAt(require.getCreatedAt());
                    if (require.getApplyStatus().equals(MedicationRequireApplyStatusEnum.PAUSE.getValue())) {
                        vo.setRemark(require.getRemark());
                    }
                    vo.setApplyTime(require.getCreatedAt());
                    vo.setApplySubStatus(require.getApplySubStatus());
                    vo.setApplyStatus(require.getApplyStatus());
                    vo.setNewInstanceSn(require.getNewParentInstanceSn());
                    vo.setRequireId(require.getId());
                    return vo;
                }));
    }


    private void handleDiagnosis(List<MedicationRecomVO> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        List<Long> recomIds = list.stream().map(MedicationRecomVO::getId).collect(Collectors.toList());
        if (CollUtil.isEmpty(recomIds)) {
            return;
        }
        List<DrMedicationRecomDiagnosis> recomDiagnosisList = diagnosisService.listByPresIdsAndType(recomIds, PrescriptionConstant.PRES_ONLINE);
        Map<Long, List<DrMedicationRecomDiagnosis>> diagnosisMap = recomDiagnosisList.stream().collect(Collectors.groupingBy(DrMedicationRecomDiagnosis::getRecommendId));
        list.forEach(r -> {
            List<DrMedicationRecomDiagnosis> diagnoses = diagnosisMap.get(r.getId());
            if (CollectionUtil.isNotEmpty(diagnoses)) {
                r.setChineseDiagnosis(distinguishDiagnoses(diagnoses, DiagnosisConstant.CHINESE_DIAGNOSIS));
                r.setWesternDiagnosis(distinguishDiagnoses(diagnoses, DiagnosisConstant.DIAGNOSIS));
            }
        });
    }

    private void westernDiagnosis(List<ApplicationRecordVO> list) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        List<Long> recomIds = list.stream().map(ApplicationRecordVO::getId).collect(Collectors.toList());
        if (CollUtil.isEmpty(recomIds)) {
            return;
        }
        List<DrMedicationRecomDiagnosis> recomDiagnosisList = diagnosisService.listByPresIdsAndType(recomIds, PrescriptionConstant.PRES_ONLINE);
        Map<Long, List<DrMedicationRecomDiagnosis>> diagnosisMap = recomDiagnosisList.stream().collect(Collectors.groupingBy(DrMedicationRecomDiagnosis::getRecommendId));
        list.forEach(r -> {
            List<DrMedicationRecomDiagnosis> diagnoses = diagnosisMap.get(r.getId());
            if (CollectionUtil.isNotEmpty(diagnoses)) {
                r.setChineseDiagnosis(distinguishDiagnoses(diagnoses, DiagnosisConstant.CHINESE_DIAGNOSIS));
                r.setWesternDiagnosis(distinguishDiagnoses(diagnoses, DiagnosisConstant.DIAGNOSIS));
            }
        });
    }

    private List<String> distinguishDiagnoses(List<DrMedicationRecomDiagnosis> diagnosisList, Integer diagnosisType) {
        if (CollUtil.isEmpty(diagnosisList)) {
            return Collections.EMPTY_LIST;
        }
        return diagnosisList.stream().filter(d -> ObjectUtil.equals(d.getDiagnosisType(), diagnosisType))
                .map(DrMedicationRecomDiagnosis::getName)
                .collect(Collectors.toList());
    }

    @Override
    public PageVO<MedicationRecomVO> getListByPatientDoctorAssistant(Long ucPatientId, Integer page, Integer num, Integer queryType) {
        int start = (page - 1) * num;
        List<MedicationRecomVO> list = medicationRecomMapper.getMedicationRecomByDoctorAssistant(ucPatientId, start, num, queryType);
        int count = medicationRecomMapper.getMedicationRecomByPatientCountDoctorAssistant(ucPatientId, queryType);
        Map<String, PrescriptionInstanceRelation> prescriptionInstanceRelationMap = prescriptionInstanceRelationService.queryByInstanceSns(list.stream().map(MedicationRecomVO::getSerialNumber).collect(Collectors.toList())).stream().collect(toMap(PrescriptionInstanceRelation::getInstanceSn, Function.identity()));
        list.forEach(s -> s.setParentSn(Objects.nonNull(prescriptionInstanceRelationMap.get(s.getSerialNumber())) ? prescriptionInstanceRelationMap.get(s.getSerialNumber()).getParentSn() : CharSequenceUtil.EMPTY));
        assignmentDoctorNameAndDrug(list);
        getOrderInfo(list);

        /** 2022-3-30 临观需求 **/
        setOnlineActivitiesInfo(list);

        /** 2023-9-11 有效率判定需求 **/
        handleEffectivenessDaList(list);

        /** 2024-6-20 新疗效跟踪需求 **/
        checkNewFollowUp(list);

        // 处理就诊人  列表
        List<Long> ucPatientIds = list.stream().map(MedicationRecomVO::getUcPatientId).distinct().collect(toList());
        List<PatientProfileCommonVO> profileCommonVOS = recomUtil.listPatientProfileCommonBatch(null, ucPatientIds);
        list.forEach(s -> s.setPatientProfileCommonVO(recomUtil.getPatientProfileCommonVO(s.getUcPatientId(), s.getPatientProfileId(), profileCommonVOS)));

        return PageVO.newBuilder().totalCount(count).pageSize(num).pageNo(page).result(list).build();
    }

    @Override
    public PageVO<UnitePrescriptionVO> getPtUnitePrescriptionList(Long userId, PageParamVO pageParamVO) {
        IPage<com.naiterui.ehp.bs.recommend.vo.recom.res.PrescriptionVO> page = new Page<com.naiterui.ehp.bs.recommend.vo.recom.res.PrescriptionVO>(pageParamVO.getPage(), pageParamVO.getNum());
        IPage<UnitePrescriptionVO> ipage = prescriptionInstanceRelationMapper.pageQueryUnitePrescription(userId, page);
        List<UnitePrescriptionVO> records = ipage.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return PageVO.newBuilder().totalCount(0).pageSize(pageParamVO.getNum()).pageNo(pageParamVO.getPage()).result(Lists.newArrayList()).build();
        }
        Set<String> parentSerialNumberList = records.stream().map(UnitePrescriptionVO::getParentSerialNumber).collect(Collectors.toSet());
        List<PrescriptionInstanceRelation> prescriptionInstanceRelations = prescriptionInstanceRelationService.listByParentSn(parentSerialNumberList);
        //诊断信息
        Map<Long, List<DrMedicationRecomDiagnosis>> recomDiagnosisMap = diagnosisService.listByPresIdsAndType(prescriptionInstanceRelations.stream().map(PrescriptionInstanceRelation::getInstanceId).collect(Collectors.toSet()), PrescriptionConstant.PRES_ONLINE).stream().collect(Collectors.groupingBy(DrMedicationRecomDiagnosis::getRecommendId));
        //复诊信息
        Map<String, List<PrescriptionInstanceRelation>> instanceRelationMap = prescriptionInstanceRelationService.listByParentSn(parentSerialNumberList).stream().collect(groupingBy(PrescriptionInstanceRelation::getParentSn));
        List<CureReserveDTO> cureReserveDTOS = cureConsultFeignClient.getCureReserveByBusinessTypeAndIds(2, prescriptionInstanceRelations.stream().map(s -> s.getInstanceId().toString()).collect(Collectors.toList())).getData();
        Map<Long, CureReserveDTO> cureReserveDTOMap = Optional.ofNullable(cureReserveDTOS).orElse(Lists.newArrayList()).stream().collect(toMap(cureReserveDTO -> Long.valueOf(cureReserveDTO.getBusinessSourceId()), dto -> dto, (v1, v2) -> v1));
        for (UnitePrescriptionVO record : records) {
            PrescriptionInstanceRelation instanceRelation = instanceRelationMap.get(record.getParentSerialNumber()).iterator().next();
            record.setWesternDiagnosis(CollectionUtils.isNotEmpty(recomDiagnosisMap.get(instanceRelation.getInstanceId())) ? recomDiagnosisMap.get(instanceRelation.getInstanceId()).stream().map(s -> s.getName()).distinct().collect(Collectors.toList()) : Lists.newArrayList());
            List<PrescriptionInstanceRelation> relationList = instanceRelationMap.get(record.getParentSerialNumber());
            if (CollectionUtils.isNotEmpty(relationList)) {
                record.setPrescriptionTypeList(relationList.stream().map(s -> PrescriptionTypeEnum.getByCode(s.getInstanceType()).getName()).distinct().collect(Collectors.toList()));
                for (PrescriptionInstanceRelation relation : relationList) {
                    CureReserveDTO cureReserveDTO = cureReserveDTOMap.get(relation.getInstanceId());
                    if (Objects.nonNull(cureReserveDTO)) {
                        // 自定义日期格式，包括年、月、日和上午/下午
                        String revisitTime = cureReserveDTO.getReserveDate().format(DateTimeFormatter.ofPattern("yyyy年M月d日", Locale.CHINA));
                        // 获取周几的中文表示
                        int dayOfWeek = cureReserveDTO.getReserveDate().getDayOfWeek().getValue(); // 1=周一, 2=周二, ..., 7=周日
                        String weekDay = weekDays[dayOfWeek]; // 获取对应的中文表示
                        revisitTime += " " + weekDay + " " + cureReserveDTO.getReserveDate().format(DateTimeFormatter.ofPattern("a", Locale.CHINA)); // 添加周几和上午/下午
                        record.setRevisitTime(revisitTime);
                        record.setRevisitType(cureReserveDTO.getRevisitType());
                        break;
                    }
                }
            }
        }
        // 区分治疗方案 or 用药建议
        buildUnionPrescriptionInnerTypeByUnitePrescriptionVO(records);
        // 设置处方状态等字段
        buildRecommendStatusInfo(records);

        // 处理就诊人  列表
        List<Long> ucPatientIds = records.stream().map(UnitePrescriptionVO::getUcPatientId).distinct().collect(toList());
        List<PatientProfileCommonVO> profileCommonVOS = recomUtil.listPatientProfileCommonBatch(null, ucPatientIds);
        records.forEach(s -> s.setPatientProfileCommonVO(recomUtil.getPatientProfileCommonVO(s.getUcPatientId(), s.getPatientProfileId(), profileCommonVOS)));

        return PageVO.newBuilder().totalCount((int) ipage.getTotal()).pageSize(pageParamVO.getNum()).pageNo(pageParamVO.getPage()).result(records).build();
    }

    /**
     * 设置处方状态等字段
     *
     * @author liuqiuyi
     * @date 2025/8/25 10:24
     */
    private void buildRecommendStatusInfo(List<UnitePrescriptionVO> records) {
        if (CollUtil.isEmpty(records)) {
            return;
        }
        List<String> parentSnList = records.stream().map(UnitePrescriptionVO::getParentSerialNumber).distinct().collect(toList());
        ListRecommendByParamDTO listRecommendByParamDTO = ListRecommendByParamDTO.builder().parentSns(parentSnList).build();
        // 查询联合处方的状态等字段信息,转成 map ,由于父子处方现在都是一起购买和作废,所以这里取哪个子处方信息都可以
        Map<String, QueryEffectiveRecommendVO> parantSnRecommendBaseInfoMap = prescriptionRecommendService.queryRecommendBaseInfoByParentSn(listRecommendByParamDTO).stream().collect(toMap(QueryEffectiveRecommendVO::getParentSn, dto -> dto, (v1, v2) -> v1));
        records.forEach(unitePrescriptionVO -> {
            QueryEffectiveRecommendVO queryEffectiveRecommendVO = parantSnRecommendBaseInfoMap.getOrDefault(unitePrescriptionVO.getParentSerialNumber(), new QueryEffectiveRecommendVO());
            unitePrescriptionVO.setRecommendStatus(queryEffectiveRecommendVO.getStatus());
            unitePrescriptionVO.setRecommendExpireAt(queryEffectiveRecommendVO.getExpireAt());
            unitePrescriptionVO.setRecommendInvalid(queryEffectiveRecommendVO.getInvalid());
            unitePrescriptionVO.setExpireStatus(queryEffectiveRecommendVO.getExpireAt().after(new Date()) ? 0 : 1);
        });
    }

    private void buildUnionPrescriptionInnerTypeByUnitePrescriptionVO(List<UnitePrescriptionVO> parentInstanceUnitePrescriptionVOList) {
        Set<String> parentSnList = parentInstanceUnitePrescriptionVOList.stream().map(UnitePrescriptionVO::getParentSerialNumber).filter(ObjectUtil::isNotNull).collect(toSet());
        if (CollectionUtil.isEmpty(parentSnList)) {
            return;
        }
        Map<String, Integer> unionPrescriptionInnerTypeMap = recomUtil.queryUnionPrescriptionInnerType(parentSnList);
        if (ObjectUtil.isNotEmpty(unionPrescriptionInnerTypeMap)) {
            parentInstanceUnitePrescriptionVOList.forEach(recomVO -> {
                recomVO.setUnionPrescriptionInnerType(unionPrescriptionInnerTypeMap.get(recomVO.getParentSerialNumber()));
            });
        }
    }

    /**
     * 查询新老疗效跟踪
     */
    public void checkNewFollowUp(List<MedicationRecomVO> list) {
        if (CollUtil.isNotEmpty(list)) {
            list.forEach(pres -> {
                FollowUpCheckNewDTO followUpCheckNewDTO = new FollowUpCheckNewDTO();
                followUpCheckNewDTO.setSerialNumber(pres.getSerialNumber());
                CommonResponse<CheckNewFollowUpCard> checkNewFollowUp = followFeignClient.checkNewFollowUp(followUpCheckNewDTO);
                if (checkNewFollowUp.isSuccess() && Objects.nonNull(checkNewFollowUp.getData())) {
                    pres.setIfNew(Objects.isNull(checkNewFollowUp.getData().getIfNew()) ? null : checkNewFollowUp.getData().getIfNew());
                    pres.setMedicationScheduleId(Objects.isNull(checkNewFollowUp.getData().getMedicationScheduleId()) ? null : checkNewFollowUp.getData().getMedicationScheduleId());
                }

            });
        }
    }


    private void handleEffectivenessDaList(List<MedicationRecomVO> list) {
        if (CollectionUtil.isEmpty(list)) {
            return;
        }
        Set<String> serialNumbers = list.stream().map(MedicationRecomVO::getSerialNumber).collect(Collectors.toSet());
        Map<String, PrescriptionEffectivenessSimpleVO> map = prescriptionEffectivenessService.batchGetEffectivenessResult(serialNumbers);
        for (MedicationRecomVO medicationRecomVO : list) {
            PrescriptionEffectivenessSimpleVO effectivenessSimpleVO = map.get(medicationRecomVO.getSerialNumber());
            if (effectivenessSimpleVO != null) {
                medicationRecomVO.setEffectivenessResult(effectivenessSimpleVO.getEffectivenessResult());
                medicationRecomVO.setDetermineTime(effectivenessSimpleVO.getDetermineTime());
                medicationRecomVO.setDetermineName(effectivenessSimpleVO.getDetermineName());
            }

        }
    }

    /**
     * 设置临观相关字段
     *
     * @param list
     */
    private void setOnlineActivitiesInfo(List<MedicationRecomVO> list) {
        List<Long> presIds = list.stream().map(MedicationRecomVO::getId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(presIds)) {
            return;
        }
        // 设置关联随访ID
        List<String> serialNums = list.stream().filter(i -> StrUtil.isNotEmpty(i.getSerialNumber()))
                .map(MedicationRecomVO::getSerialNumber).collect(Collectors.toList());
        FollowupPlanBySerialNumsDTO dto = new FollowupPlanBySerialNumsDTO().setSerialNumbers(serialNums);
        CommonResponse<List<FollowupPlanBySerialNumsVO>> commonResponse = followupServiceApi.getPlanIdsBySerialNumbers(dto);
        log.info("调用随访服务根据处方笺编号查询随访计划ID，入参dto={}, response={}", dto, commonResponse);
        if (commonResponse.isSuccess() && CollectionUtil.isNotEmpty(commonResponse.getData())) {
            Map<String, FollowupPlanBySerialNumsVO> numsVOMap = commonResponse.getData().stream().collect(toMap(FollowupPlanBySerialNumsVO::getSerialNumber, j -> j));
            for (MedicationRecomVO medicationRecomVO : list) {
                if (numsVOMap.get(medicationRecomVO.getSerialNumber()) != null
                        && CollectionUtil.isNotEmpty(numsVOMap.get(medicationRecomVO.getSerialNumber()).getFollowupPlanIds())) {
                    medicationRecomVO.setFollowupPlanIds(numsVOMap.get(medicationRecomVO.getSerialNumber()).getFollowupPlanIds());
                    medicationRecomVO.setDaPlanId(numsVOMap.get(medicationRecomVO.getSerialNumber()).getFollowupPlanIds().get(0));
                }
            }
        }
        // 设置临观活动名称
        List<ActivityRecord> activities = activityService.listByPresIdsAndType(presIds, PrescriptionConstant.PRES_ONLINE);
        if (CollectionUtils.isNotEmpty(activities)) {
            // 不为空时取出临观模板名称和随访计划id字段
            Map<Long, ActivityRecord> activityMap = activities.stream().collect(toMap(ActivityRecord::getRecommendId, i -> i));
            for (MedicationRecomVO medicationRecomVO : list) {
                ActivityRecord activityRecord = activityMap.get(medicationRecomVO.getId());
                if (activityRecord != null) {
                    // 临观 查询随访计划id
                    medicationRecomVO.setActivityTemplateName(activityRecord.getActivityTemplateName());
                }
            }
        }
    }

    @Override
    public List<MedicationRecomVO> getListByPatientAndStatus(Long patientId, Integer status) {
        List<MedicationRecomVO> list = medicationRecomMapper.getMedicationRecomByPatientAndStatus(patientId, status);
        assignmentDoctorNameAndDrug(list);
        return list;
    }

    @Override
    public List<MedicationRecomVO> getToPayList(Long patientId, Integer status) {
        List<MedicationRecomVO> list = medicationRecomMapper.getMedicationRecomByPatientAndStatus(patientId, status);
        assignmentDoctorNameAndDrug(list);
        //获取待支付处方订单信息
        return getOrderInfoByCreatedAt(list);
    }

    @Override
    public DoctorCartRecomVO getNoPayList(Long patientId) throws BusinessException {
        DoctorCartRecomVO doctorCartRecomVO = new DoctorCartRecomVO();
        return doctorCartRecomVO;
    }

    @Override
    public PageVO<MedicationRecomVO> getNoPayList(Long patientId, Integer page, Integer num) {
        Page<MedicationRecomVO> objectPage = new Page<>(page, num);
        IPage<MedicationRecomVO> list = medicationRecomMapper.getNoPayList(objectPage, patientId);
        int count = medicationRecomMapper.getMedicationRecomUnpaidCount(patientId);
        assignmentDoctorNameAndDrug(list.getRecords());
        //获取待支付处方订单信息
        return PageVO.newBuilder().totalCount(count).pageSize(num).pageNo(page).result(list.getRecords()).build();
    }

    @Override
    public PageVO<DoctorRecomVO> getNoPayListRmCart(Long patientId, Integer page, Integer num) {
        List<DoctorRecomVO> doctorRecomVOs = new ArrayList<>();
        Page<MedicationRecomVO> objectPage = new Page<>(page, num);
        IPage<MedicationRecomVO> pageList = medicationRecomMapper.getNoPayList(objectPage, patientId);
        List<MedicationRecomVO> list = pageList.getRecords();
        if (CollectionUtils.isNotEmpty(list)) {
            //添加购物车
            LOGGER.info("-----------未购买且未失效处方添加购物车-----------------");
            List<MedicationRecomVO> medicationRecomVOS = list.stream().filter(
                    medicationRecomVo -> medicationRecomVo.getExpireAt().after(new Date())
            ).collect(Collectors.toList());
            LOGGER.info("-----------添加到购物车处方-----------------", medicationRecomVOS);
            ib2cFeignClient.addRecomCarts(medicationRecomVOS);
            //按医生分组
            Map<Long, List<MedicationRecomVO>> collect = list.stream().collect(Collectors.groupingBy(MedicationRecomVO::getDoctorId));
            List<Map.Entry<Long, List<MedicationRecomVO>>> entries = sortedDoctorMap(collect);
            entries.forEach(longListEntry -> {
                List<MedicationRecomVO> value = longListEntry.getValue();
                assignmentDoctorNameAndDrug(value);
                MedicationRecomVO medicationRecomVO = value.get(0);
                if (StringUtils.isNotEmpty(medicationRecomVO.getDoctorName())) {
                    DoctorRecomVO doctorRecomVO = new DoctorRecomVO();
                    doctorRecomVO.setDoctorId(longListEntry.getKey());
                    doctorRecomVO.setDoctorName(medicationRecomVO.getDoctorName());
                    doctorRecomVO.setRecomList(value);
                    doctorRecomVOs.add(doctorRecomVO);
                }
            });
        }
        return PageVO.newBuilder().totalCount((int) pageList.getTotal()).pageSize(num).pageNo(page).result(list).build();
    }


    @Override
    public PageVO<MedicationRecomVO> getPayList(Long patientId, Integer page, Integer num) {
        Page<MedicationRecomVO> objectPage = new Page<>(page, num);
        IPage<MedicationRecomVO> list = medicationRecomMapper.getMedicationRecomPay(objectPage, patientId);
        assignmentDoctorNameAndDrug(list.getRecords());
        //获取待支付处方订单信息
        return PageVO.newBuilder().totalCount((int) list.getTotal()).pageSize(num).pageNo(page).result(list.getRecords()).build();
    }

    /**
     * 医生姓名及药品信息赋值
     *
     * @param list
     * @return
     */
    public List<MedicationRecomVO> assignmentDoctorNameAndDrug(List<MedicationRecomVO> list) {
        if (CollectionUtils.isNotEmpty(list)) {
            list.forEach(medicationRecomVO -> {
                Long id = medicationRecomVO.getId();
                Integer recomType = medicationRecomVO.getRecomType();
                if (recomType == MedicationRecom.RECOM_TYPE_WESTERN) { //西药处方
                    List<String> drugs = medicationRecomDetailMapper.getDrug(id);
                    if (CollectionUtils.isNotEmpty(drugs)) {
                        medicationRecomVO.setDrug(StringUtils.join(drugs.toArray(), ","));
                    }
                } else if (recomType == MedicationRecom.RECOM_TYPE_CHINESE) { //中药处方
                    //小计
                    Summation summation = JSONObject.parseObject(medicationRecomVO.getSummation(), Summation.class);
//                    medicationRecomVO.setMedicinalNum(medicationRecomDetailMapper.getCount(id));
                    //数量
                    medicationRecomVO.setMedicinalNum(summation.getNum());
                    //价格
                    medicationRecomVO.setPrices(summation.getPrices());
                    Integer prescriptionAmount = medicationRecomVO.getPrescriptionAmount();
                    if (prescriptionAmount != null) {
                        medicationRecomVO.setPrescriptionAmountF2Y(BigDecimalUtil.F2Y(Long.valueOf(prescriptionAmount)));
                    }
                }
                Date expireAt = medicationRecomVO.getExpireAt();
                int expire = Constants.STATUS_NO;
                if (expireAt != null && expireAt.before(new Date())) {
                    expire = Constants.STATUS_YES;
                }
                medicationRecomVO.setExpire(expire);
                if (medicationRecomVO.getPatientName() == null) {
                    //医生姓名赋值
                    RecomUserInfoBO userInfo = null;
                    try {
                        userInfo = this.remoter.getUserInfo(medicationRecomVO.getDoctorId(), medicationRecomVO.getPatientId());
                    } catch (BusinessException e) {
                        e.printStackTrace();
                    }
                    if (userInfo != null) {
                        medicationRecomVO.setDoctorName(userInfo.getDoctor().getName());
                        medicationRecomVO.setPatientName(userInfo.getPatient().getName());
                    }
                }

                // 设置处方的续方申请信息
                MedicationRequireInfoDTO medicationRequireInfoDTO = medicationRequireService.getMedicationRequireInfoDTOByRecommendId(medicationRecomVO.getId());
                medicationRecomVO.setRequire(medicationRequireInfoDTO.getRequire());
                medicationRecomVO.setRequireButton(medicationRequireInfoDTO.getRequireButton());
                medicationRecomVO.setFailReason(medicationRequireInfoDTO.getFailReason());
                medicationRecomVO.setApplyStatus(medicationRequireInfoDTO.getApplyStatus());

                //医院名称赋值
                medicationRecomVO.setAgencyName(AgencyNewContant.getNameByCode(medicationRecomVO.getAgencyId().intValue(), medicationRecomVO.getCreatedAt()));
            });

            List<Long> recomList = list.stream().map(e -> e.getId()).collect(Collectors.toList());
            //获取诊断及备注
            List<DiagnosisRecomVO> recomVOS = this.medicationRecomMapperl.getDiagnosisInfo(recomList);
            //设置相同处方的诊断及备注
            for (MedicationRecomVO record : list) {
                List<DiagnosisRecomVO> recomVOList = new ArrayList<>();
                for (DiagnosisRecomVO diagnosisRecomVO : recomVOS) {
                    if (record.getId().equals(diagnosisRecomVO.getRecommendId())) {
                        recomVOList.add(diagnosisRecomVO);
                    }
                }
                record.setDiagnosisInfoList(recomVOList);
            }
        }
        return list;
    }


    public List<MallPrescriptionVO> assignmentMallDoctorNameAndDrug(List<MallPrescriptionVO> list) {
        if (CollectionUtils.isNotEmpty(list)) {
            list.forEach(mallRecomVO -> {
                Long id = mallRecomVO.getPrescriptionId();
                Integer recomType = mallRecomVO.getRecomType();
//                if (recomType == MedicationRecom.RECOM_TYPE_WESTERN){ //西药处方
//                    List<String> drugs = medicationRecomDetailMapper.getDrug(id);
//                    if (CollectionUtils.isNotEmpty(drugs)){
//                        medicationRecomVO.setDrug(StringUtils.join(drugs.toArray(), ","));
//                    }
//                }else
                if (recomType == MedicationRecom.RECOM_TYPE_CHINESE) { //中药处方
                    //小计
                    Summation summation = JSONObject.parseObject(mallRecomVO.getSummation(), Summation.class);
//                    medicationRecomVO.setMedicinalNum(medicationRecomDetailMapper.getCount(id));

                    //重新计算小计、处方总金额
                    handlePrice(summation, mallRecomVO);
                    //数量
                    mallRecomVO.setMedicinalNum(summation.getNum());
                    //每贴价格
                    mallRecomVO.setPrices(summation.getPrices());

                }
                //医生姓名赋值
                RecomUserInfoBO userInfo = null;
                try {
                    userInfo = this.remoter.getUserInfo(mallRecomVO.getDoctorId(), mallRecomVO.getPatientId());
                } catch (BusinessException e) {
                    e.printStackTrace();
                }
                if (userInfo != null) {
                    mallRecomVO.setDoctorName(userInfo.getDoctor().getName());
                }
            });
        }
        return list;
    }


    private void handlePrice(Summation summation, MallPrescriptionVO mallRecomVO) {
        if (CollectionUtils.isEmpty(mallRecomVO.getPrescriptionDetailList()) || Objects.isNull(summation)) {
            log.warn("中药处方详情或小计为空 处方id：{}", mallRecomVO.getPrescriptionId());
            return;
        }
        BigDecimal prices = BigDecimal.ZERO;
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (MallPrescriptionDetailVO prescriptionDetailVO : mallRecomVO.getPrescriptionDetailList()) {
            prices = prices.add(prescriptionDetailVO.getSalePriceF2Y());

            totalAmount = totalAmount.add(PrescriptionCalUtil.calChinesePrice(new BigDecimal(prescriptionDetailVO.getSalePrice().toString()), prescriptionDetailVO.getQuantityMilliGram(), mallRecomVO.getPostsNum()));
        }
        summation.setPrices(PrescriptionCalUtil.handleOneFenPrice(prices));
        //总金额
        mallRecomVO.setPrescriptionAmount(totalAmount.intValue());
        mallRecomVO.setPrescriptionAmountF2Y(BigDecimalUtil.F2Y(totalAmount));
    }

    /**
     * 获取待支付处方订单信息
     *
     * @param list
     * @return
     */
    public List<MedicationRecomVO> getOrderInfo(List<MedicationRecomVO> list) {
        if (CollectionUtils.isNotEmpty(list)) {
            Set<Long> recomIds = list.stream().map(MedicationRecomVO::getId).collect(Collectors.toSet());
            List<RecomOrderVO> recomOrders;
            if (healthMallConfig.getRecommendAddToMallCart()) {
                List<OrderStatusVO> orderStatusVOS = orderRemoteService.getOrderInfoByRecomId(recomIds, PrescriptionTypeEnum.WESTERN_PRESCRIPTION_TYPE.getCode());
                recomOrders = BeanUtil.copyToList(orderStatusVOS, RecomOrderVO.class);
            } else {
                recomOrders = ib2cFeignClient.recomOrders(recomIds);
            }
            if (CollectionUtils.isNotEmpty(recomOrders)) {
                Map<Long, List<RecomOrderVO>> recommendIdOrderVoListMap = recomOrders.stream().collect(groupingBy(RecomOrderVO::getRecomId));
                list.forEach(medicationRecomVO -> medicationRecomVO.setRecomOrderList(recommendIdOrderVoListMap.get(medicationRecomVO.getId())));
                /**
                 * 下面的是老代码，但是这块是有问题的：
                 * 1、原有b2c的老代码中，没有区分中西药，都是从 b2c获取的
                 * 2、西药存在拆单的场景，会出现一个处方对应多笔订单，以前的返回值无法满足
                 * 这里只保证代码不要报错，以后的逻辑中不要使用
                 */
                list.forEach(medicationRecomVO -> {
                    List<RecomOrderVO> recomOrderVoList = recommendIdOrderVoListMap.get(medicationRecomVO.getId());
                    medicationRecomVO.setRecomOrderStatusVO(CollectionUtil.isEmpty(recomOrderVoList) ? null : recomOrderVoList.get(0));
                    medicationRecomVO.setRecomOrderList(recomOrderVoList);
                });
            }
        }
        return list;
    }

    /**
     * 获取待支付处方订单信息
     *
     * @param list
     * @return
     */
    public List<MedicationRecomVO> getOrderInfoByCreatedAt(List<MedicationRecomVO> list) {
        if (CollectionUtils.isNotEmpty(list)) {
            Set<Long> recomIds = list.stream().map(MedicationRecomVO::getId).collect(Collectors.toSet());
            //List<RecomOrderVO> recomOrders = ib2cFeignClient.recomOrders(recomIds);
            List<RecomOrderVO> recomOrders;
            if (healthMallConfig.getRecommendAddToMallCart()) {
                List<OrderStatusVO> orderStatusVOS = orderRemoteService.getOrderInfoByRecomId(recomIds, PrescriptionTypeEnum.WESTERN_PRESCRIPTION_TYPE.getCode());
                recomOrders = BeanUtil.copyToList(orderStatusVOS, RecomOrderVO.class);
            } else {
                recomOrders = ib2cFeignClient.recomOrders(recomIds);
            }
            if (CollectionUtils.isNotEmpty(recomOrders)) {
                Map<Long, RecomOrderVO> collect = recomOrders.stream().collect(toMap(RecomOrderVO::getRecomId, Function.identity()));
                list.forEach(medicationRecomVO -> {
                    medicationRecomVO.setRecomOrderStatusVO(collect.get(medicationRecomVO.getId()));
                });
            }
        }

        if (CollectionUtils.isNotEmpty(list) && list.size() > 1) {
            //按订单创建时间倒序排序
            Collections.sort(list, new Comparator<MedicationRecomVO>() {
                @Override
                public int compare(MedicationRecomVO o1, MedicationRecomVO o2) {
                    RecomOrderVO o1RecomOrderVO = o1.getRecomOrderStatusVO();
                    RecomOrderVO o2RecomOrderVO = o2.getRecomOrderStatusVO();
                    boolean after = o1RecomOrderVO.getCreatedAt().after(o2RecomOrderVO.getCreatedAt());
                    if (after) {
                        return -1;
                    } else {
                        return 1;
                    }
                }
            });
        }
        return list;
    }

    /**
     * 医生 map 根据 value 创建时间排序
     *
     * @param map
     */
    public List<Map.Entry<Long, List<MedicationRecomVO>>> sortedDoctorMap(Map<Long, List<MedicationRecomVO>> map) {
        List<Map.Entry<Long, List<MedicationRecomVO>>> list = new ArrayList<>(map.entrySet());
        if (map.size() <= 1) {
            return list;
        }
        Collections.sort(list, new Comparator<Map.Entry<Long, List<MedicationRecomVO>>>() {
            @Override
            public int compare(Map.Entry<Long, List<MedicationRecomVO>> o1, Map.Entry<Long, List<MedicationRecomVO>> o2) {
                List<MedicationRecomVO> o1Value = o1.getValue();
                List<MedicationRecomVO> o2Value = o2.getValue();
                boolean after = o1Value.get(0).getCreatedAt().after(o2Value.get(0).getCreatedAt());
                if (after) {
                    return -1;
                } else {
                    return 1;
                }
            }
        });
        return list;
    }

    @Override
    public List<DoctorRecomVO> groupByDoctor(Set<Long> recomIds) {
        //仅查询未过期处方
        List<MedicationRecomVO> list = medicationRecomMapper.getMedicationByRecomIds(recomIds);
        List<DoctorRecomVO> doctorRecomVOs = new ArrayList();
        //按医生分组
        Map<Long, List<MedicationRecomVO>> collect = list.stream().collect(Collectors.groupingBy(MedicationRecomVO::getDoctorId));
        List<Map.Entry<Long, List<MedicationRecomVO>>> entries = sortedDoctorMap(collect);
        entries.forEach(longListEntry -> {
            List<MedicationRecomVO> value = longListEntry.getValue();
            assignmentDoctorNameAndDrug(value);
            Set<Long> recommendIds = value.stream().map(MedicationRecomVO::getId).collect(Collectors.toSet());

            //当前医生开的所有的药品
            List<MedicationRecomDetailVO> recomDetailByRecomIds = getRecomDetailByRecomIds(recommendIds);

            recomDetailF2Y(recomDetailByRecomIds);

            //转为 map  recomId-List<MedicationDetial>
            Map<Long, List<MedicationRecomDetailVO>> map = recomDetailByRecomIds.stream().collect(Collectors.groupingBy(MedicationRecomDetailVO::getRecommendId));
            //处方 药品detail 赋值
            value.stream().forEach(medicationRecomVO -> {
                medicationRecomVO.setRecomDetailVOList(map.get(medicationRecomVO.getId()));
            });
            MedicationRecomVO medicationRecomVO = value.get(0);
            if (StringUtils.isNotEmpty(medicationRecomVO.getDoctorName())) {
                DoctorRecomVO doctorRecomVO = new DoctorRecomVO();
                doctorRecomVO.setDoctorId(longListEntry.getKey());
                doctorRecomVO.setDoctorName(medicationRecomVO.getDoctorName());
                doctorRecomVO.setRecomList(value);
                doctorRecomVOs.add(doctorRecomVO);
            }
        });
        return doctorRecomVOs;
    }

    /**
     * 查询中西药处方的信息，用于商城购物车查询
     * <p/> 之前中药迁移坤鹏写的老方法，没有改动，仅增加了 needQueryLatestPrice 入参
     *
     * @param needQueryLatestPrice 是否需要查询最新的价格，原有入口中需要查询。供应链四期后不需要查询，价格统一由价格中心计算
     * @author liuqiuyi
     * @date 2023/8/26 11:41
     */
    @Override
    public List<MallPrescriptionCartVO> mallGroupByDoctor(Set<Long> prescriptionIds, boolean needQueryLatestPrice) {
        //仅查询未过期处方
        List<MallPrescriptionVO> list = medicationRecomMapper.getMallEffectiveRecomByRecomIds(prescriptionIds);

        if (CollectionUtils.isEmpty(list)) {
            LOGGER.info("商城查询购物车处方信息，处方已全部失效recomIds:{}", prescriptionIds);
            return new ArrayList<>();
        }
        List<MallPrescriptionCartVO> mallPrescriptionCartVOS = new ArrayList();
        //按医生分组
        Map<Long, List<MallPrescriptionVO>> collect = list.stream().collect(Collectors.groupingBy(MallPrescriptionVO::getUcDoctorId));

        HashMap<Long, List<MallPrescriptionVO>> sortedMap = new LinkedHashMap<>();

        collect.entrySet()
                .stream()
                .sorted((p1, p2) -> p2.getValue().get(0).getCreatedAt().compareTo(p1.getValue().get(0).getCreatedAt()))
                .collect(Collectors.toList()).forEach(ele -> sortedMap.put(ele.getKey(), ele.getValue()));

        List<Map.Entry<Long, List<MallPrescriptionVO>>> entries = new ArrayList(sortedMap.entrySet());

        List<MallPrescriptionDetailVO> mallPrescriptionDetailVOList = medicationRecomDetailMapper.getMallRecomDetailVOsByRecomIds(prescriptionIds);
        if (CollectionUtils.isEmpty(mallPrescriptionDetailVOList)) {
            LOGGER.error("商城查询购物车处方信息，未查询到处方详情 recomIds:{}", prescriptionIds);
            return new ArrayList<>();
        }

        List<MallPrescriptionDetailVO> chineseList = mallPrescriptionDetailVOList.stream().filter(mallPrescriptionDetailVO -> mallPrescriptionDetailVO.getRecomType() == MedicationRecom.RECOM_TYPE_CHINESE).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(chineseList) && needQueryLatestPrice) {
            //重新获取最新处方价格, 根据互联网医院获取药材最新价格
            mallServicePlus.getPrice(chineseList);
        }

        //分转元
        mallPrescriptionDetailVOList.stream().forEach(mallPrescriptionDetailVO -> {
            mallPrescriptionDetailVO.setSalePriceF2Y(BigDecimalUtil.F2Y(Long.valueOf(mallPrescriptionDetailVO.getSalePrice())));
        });
        //转为 map  recomId-List<MedicationDetial>
        Map<Long, List<MallPrescriptionDetailVO>> detailMap = mallPrescriptionDetailVOList.stream().collect(Collectors.groupingBy(MallPrescriptionDetailVO::getPrescriptionId));

        entries.forEach(longListEntry -> {
            List<MallPrescriptionVO> value = longListEntry.getValue();
            //处方 药品detail 赋值
            value.stream().forEach(mallRecomVO -> {
                mallRecomVO.setPrescriptionDetailList(detailMap.get(mallRecomVO.getPrescriptionId()));
            });
            assignmentMallDoctorNameAndDrug(value);
            MallPrescriptionVO mallRecomVO = value.get(0);
            if (StringUtils.isNotEmpty(mallRecomVO.getDoctorName())) {
                MallPrescriptionCartVO mallPrescriptionCartVO = MallPrescriptionCartVO.builder().ucDoctorId(longListEntry.getKey())
                        .doctorName(mallRecomVO.getDoctorName())
                        .mallPrescriptionVOs(value).build();
                mallPrescriptionCartVOS.add(mallPrescriptionCartVO);
            }
        });
        // 查询处方中的sku是否有套餐政策
        if (Objects.equals(Boolean.FALSE, needQueryLatestPrice)) {
            buildRecommendPolicyInfo(mallPrescriptionCartVOS);
        }
        return mallPrescriptionCartVOS;
    }

    private void buildRecommendPolicyInfo(List<MallPrescriptionCartVO> mallPrescriptionCartVOS) {
        // 1.查询西药 sku 的明细
        Set<String> prescriptionSnList = mallPrescriptionCartVOS.stream().flatMap(mallPrescriptionCartVO -> mallPrescriptionCartVO.getMallPrescriptionVOs().stream())
                .filter(mallPrescriptionVO -> Objects.equals(MedicationRecom.RECOM_TYPE_WESTERN, mallPrescriptionVO.getRecomType()))
                .map(MallPrescriptionVO::getSerialNumber).collect(Collectors.toSet());
        // 2.获取处方中满足套餐的skuId
        Map<String, Map<Long, String>> recommendSnSkuIdPackageCodeMap = prescriptionInstanceMedicationPolicyService.getPolicyListByInstanceSnList(prescriptionSnList).stream()
                .filter(prescriptionInstanceMedicationPolicy -> Objects.equals(6, prescriptionInstanceMedicationPolicy.getBusinessType()))
                .collect(groupingBy(PrescriptionInstanceMedicationPolicy::getInstanceSn, toMap(PrescriptionInstanceMedicationPolicy::getSkuId, PrescriptionInstanceMedicationPolicy::getBusinessCode, (v1, v2) -> v1)));
        // 3.设值
        mallPrescriptionCartVOS.forEach(mallPrescriptionCartVO -> {
            mallPrescriptionCartVO.getMallPrescriptionVOs().forEach(mallPrescriptionVO -> {
                if (ObjectUtil.notEqual(MedicationRecom.RECOM_TYPE_WESTERN, mallPrescriptionVO.getRecomType())) {
                    return;
                }
                if (!recommendSnSkuIdPackageCodeMap.containsKey(mallPrescriptionVO.getSerialNumber())) {
                    return;
                }
                // 获取处方中的 skuId 和套餐编码
                Map<Long, String> skuIdPackageCodeMap = recommendSnSkuIdPackageCodeMap.get(mallPrescriptionVO.getSerialNumber());
                mallPrescriptionVO.getPrescriptionDetailList().forEach(mallPrescriptionDetailVO -> {
                    mallPrescriptionDetailVO.setActivityPackageCode(skuIdPackageCodeMap.get(mallPrescriptionDetailVO.getSkuId()));
                });
            });
        });
    }

    public List<MedicationRecomDetailVO> getRecomDetailByRecomIds(Set<Long> recomIds) {
        return medicationRecomDetailMapper.getMedicationRecomDetailVOsByRecomIds(recomIds);
    }

    //分转换为元
    public void recomDetailF2Y(List<MedicationRecomDetailVO> list) {
        if (CollectionUtils.isNotEmpty(list)) {
            list.stream().forEach(medicationRecomDetailVO -> {
                medicationRecomDetailVO.setSalePriceF2Y(BigDecimalUtil.F2Y(Long.valueOf(medicationRecomDetailVO.getSalePrice())));
            });
        }
    }


    @Override
    public void updateRecomDetailPrice(Long skuId, Integer price) {
        //获取所有需要更新价格处方id
        List<Long> recomIds = medicationRecomDetailMapper.selectNoPayRecomDeail(skuId);
        if (CollectionUtils.isNotEmpty(recomIds)) {
            medicationRecomDetailMapper.updatePriceRecomDeailBySkuId(recomIds, price, skuId);
        }
    }

    @Override
    public void recoverRecomStatus() {
        List<Long> recomIds = medicationRecomDetailMapper.getRecomId();
        List<OrderStatusVO> orderStatusVOs = orderRemoteService.getOrderInfoByRecomId(recomIds.stream().collect(Collectors.toSet()), PrescriptionTypeEnum.WESTERN_PRESCRIPTION_TYPE.getCode());
        medicationRecomDetailMapper.recoverRecomStatus(orderStatusVOs.stream().map(OrderStatusVO::getRecomId).collect(Collectors.toList()));
    }

    /**
     * 该方法和
     * com.naiterui.ehp.bs.recommend.service.impl.PrescriptionServiceImpl#getPrescriptionDetailByIdOrNumber(java.lang.Long, java.lang.String)
     * 功能完全重复,目前已经兼容处理,这个接口作废
     *
     * @author liuqiuyi
     * @date 2022/12/2 14:31
     */
    @Override
    @Deprecated
    public PrescriptionDetailVO getPrescriptionDetailByNote(String serialNumber) throws BusinessException {
        MedicationRecom prescription = this.medicationRecomDao.getRecomBySerial(serialNumber);
        AssertUtils.notNull(prescription, "处方不存在");
        return getPrescriptionDetailByIdOrNumber(prescription.getId(), serialNumber);
    }

    @Override
    public List<OrderInfoVO> buildOrderInfoVOList(List<OrderInfoDTO> orderInfoDtoList, Long recommendId, Integer recommendType) {
        // 1.根据处方 id,调用商城的远程接口获取订单信息,这个接口正常只会有一个返回值
        if (CollectionUtil.isEmpty(orderInfoDtoList)) {
            orderInfoDtoList = mallOrderRemoteServicePlus.getOrderByPrescriptionId(recommendId, recommendType);
        }
        if (CollectionUtils.isEmpty(orderInfoDtoList)) {
            LOGGER.info("根据处方id未获取到订单信息,处方id为:{}，处方类型为：{}", recommendId, recommendType);
            return Lists.newArrayList();
        }
        // 2.更新订单信息
        List<OrderInfoVO> orderInfoVoList = Lists.newArrayListWithCapacity(orderInfoDtoList.size());
        orderInfoDtoList.forEach(orderInfoDTO -> {
            OrderInfoVO orderInfoVO = new OrderInfoVO();
            BeanUtils.copyProperties(orderInfoDTO, orderInfoVO);
            // 获取邮费
            orderInfoVO.setFreight(BigDecimalUtil.F2Y(orderInfoDTO.getFreight()));
            // 获取商品原始价格
            orderInfoVO.setTotalAmount(BigDecimalUtil.F2Y(orderInfoDTO.getTotalAmount()));
//            orderInfoVO.setTotalAmount(Objects.isNull(orderInfoDTO.getOriginalTotalAmount()) || orderInfoDTO.getOriginalTotalAmount().longValue() == 0L ? BigDecimalUtil.F2Y(orderInfoDTO.getTotalAmount()) : BigDecimalUtil.F2Y(orderInfoDTO.getOriginalTotalAmount()));
            // 获取优惠价
            //orderInfoVO.setCouponPay(BigDecimalUtil.F2Y(orderInfoDTO.getOriginalTotalAmount().subtract(orderInfoDTO.getTotalAmount())));
            if (Objects.nonNull(orderInfoDTO.getOriginalTotalAmount()) && orderInfoDTO.getOriginalTotalAmount().longValue() > 0L) {
                orderInfoVO.setCouponPay(BigDecimalUtil.F2Y(orderInfoDTO.getOriginalTotalAmount().subtract(orderInfoDTO.getTotalAmount())));
            }
            // 获取实付价格
            orderInfoVO.setRealPay(BigDecimalUtil.F2Y(orderInfoDTO.getRealPay()));

            orderInfoVoList.add(orderInfoVO);
        });
        return orderInfoVoList;
    }

    @Override
    public List<PostSaleRelatedVO> buildPostSaleRelatedVOList(List<OrderInfoVO> orderInfoVOList, List<OrderInfoDTO> orderInfoDtoList, Long recommendId, Integer recommendType) {
        if (CollectionUtil.isEmpty(orderInfoDtoList)) {
            orderInfoDtoList = mallOrderRemoteServicePlus.getOrderByPrescriptionId(recommendId, recommendType);
        }
        Set<String> orderSnList = orderInfoDtoList.stream().map(OrderInfoDTO::getOrderSn).collect(Collectors.toSet());
        List<PostsaleOrderInfoDTO> postsaleOrderInfoByOrderSnList = mallPostsaleRemoteServicePlus.getPostsaleOrderInfoByOrderSnList(orderSnList);
        if (CollectionUtils.isEmpty(postsaleOrderInfoByOrderSnList)) {
            log.info("根据订单编号获取售后信息为空，订单编号为：{}", JSONUtil.toJsonStr(orderSnList));
            orderInfoVOList.forEach(s -> s.setSalesPay(null));
            return Lists.newArrayList();
        }
        List<PostSaleRelatedVO> postSaleRelatedVoList = Lists.newArrayListWithCapacity(postsaleOrderInfoByOrderSnList.size());
        Map<String, PostsaleDetailResponse> orderSnReturnAtMap = Maps.newHashMapWithExpectedSize(postsaleOrderInfoByOrderSnList.size());
        for (PostsaleOrderInfoDTO postsaleOrderInfoDTO : postsaleOrderInfoByOrderSnList) {
            // 查询售后单详情,正常只会有一个未取消的售后单,所以循环查询问题不大
            PostsaleDetailResponse postsaleDetailResponse = mallPostsaleRemoteServicePlus.getDetailByPostsaleSn(postsaleOrderInfoDTO.getPostsaleSn());
            if (Objects.isNull(postsaleDetailResponse)) {
                LOGGER.info("获取售后单信息结果为空,参数为:{}", postsaleOrderInfoDTO.getPostsaleSn());
                continue;
            }
            postsaleDetailResponse.getPostSaleItems().forEach(postSaleItem -> {
                PostSaleRelatedVO postSaleRelatedVO = new PostSaleRelatedVO();
                BeanUtils.copyProperties(postSaleItem, postSaleRelatedVO);
                postSaleRelatedVO.setSalesSn(postsaleOrderInfoDTO.getPostsaleSn());
                postSaleRelatedVO.setOrderSn(postsaleOrderInfoDTO.getOrderSn());
                postSaleRelatedVO.setSkuNumber(postSaleItem.getSkuCode());
                postSaleRelatedVO.setSkuName(postSaleItem.getSkuName());
                if (Objects.equals(recommendType, MedicationRecom.RECOM_TYPE_CHINESE)) {
                    // 转换为 克
                    postSaleRelatedVO.setQuantity(BigDecimalUtil.mg2g(postSaleItem.getBuyQuantity()));
                    postSaleRelatedVO.setReturnQuantity(BigDecimalUtil.mg2g(postSaleItem.getReturnQuantity()));
                    postSaleRelatedVO.setFreight(BigDecimalUtil.F2Y(postsaleOrderInfoDTO.getFreightReal()));
                    postSaleRelatedVO.setRefundFreight(BigDecimalUtil.F2Y(postsaleOrderInfoDTO.getFreightReturn()));
                } else {
                    postSaleRelatedVO.setQuantity(postSaleItem.getBuyQuantity());
                    postSaleRelatedVO.setReturnQuantity(postSaleItem.getReturnQuantity());
                    postSaleRelatedVO.setFreight(BigDecimalUtil.F2Y(postsaleOrderInfoDTO.getFreightReal()));
                    postSaleRelatedVO.setRefundFreight(BigDecimalUtil.F2Y(postsaleOrderInfoDTO.getFreightReturn()));
                }
                postSaleRelatedVO.setRealPay(postSaleItem.getRealAmount());
                postSaleRelatedVO.setShouldRefund(postSaleItem.getReturnShould());
                postSaleRelatedVO.setReturnPrice(postSaleItem.getReturnPrice());
                postSaleRelatedVO.setSalesSelection(postsaleDetailResponse.getStartReasonId().intValue());
                postSaleRelatedVO.setSalesReason(postsaleDetailResponse.getStartReason());

                postSaleRelatedVoList.add(postSaleRelatedVO);
                orderSnReturnAtMap.put(postSaleRelatedVO.getOrderSn(), postsaleDetailResponse);
            });
        }
        // 3.组装售后信息
        orderInfoVOList.forEach(orderInfoVO -> {
            PostsaleDetailResponse postsaleDetailResponse = orderSnReturnAtMap.get(orderInfoVO.getOrderSn());
            if (Objects.isNull(postsaleDetailResponse)) {
                orderInfoVO.setSalesPay(null);
                return;
            }
            BigDecimal freightReturn = Objects.isNull(postsaleDetailResponse.getFreightReturn()) ? new BigDecimal("0") : postsaleDetailResponse.getFreightReturn();
            orderInfoVO.setSalesPay(freightReturn.add(postsaleDetailResponse.getReturnPrice()));
            if (Objects.nonNull(postsaleDetailResponse.getRefundAt())) {
                orderInfoVO.setRefundAt(cn.hutool.core.date.DateUtil.date(postsaleDetailResponse.getRefundAt()));
            }
            BigDecimal shouldRefund = postsaleDetailResponse.getPostSaleItems().stream().map(PostsaleDetailResponse.PostSaleItem::getReturnShould).reduce(BigDecimal.ZERO, BigDecimal::add);
            orderInfoVO.setShouldRefund(shouldRefund.add(postsaleDetailResponse.getFreightShould()));
        });
        return postSaleRelatedVoList;
    }

    /**
     * 兼容新商城的业务逻辑
     */
    private void buildMallOrderInfo(PrescriptionDetailVO prescriptionDetailVO, MedicationRecom prescription) {
        // 如果处方状态已购买（或者部分购买）,并且订单信息查询不到的情况下,才进行兼容
//        if (!RECOMMEND_STATUS.contains(prescription.getStatus())) {
//            return;
//        }
        List<OrderInfoDTO> orderInfoDtoList = mallOrderRemoteServicePlus.getOrderByPrescriptionId(prescription.getId(), prescription.getRecomType());
        List<OrderInfoVO> orderInfoVOList = buildOrderInfoVOList(orderInfoDtoList, prescription.getId(), prescription.getRecomType());
        prescriptionDetailVO.setOrderInfoVOS(orderInfoVOList);
        // 获取售后信息
        List<PostSaleRelatedVO> postSaleRelatedVOList = buildPostSaleRelatedVOList(orderInfoVOList, orderInfoDtoList, prescription.getId(), prescription.getRecomType());
        // 4.判断是否要更新售后信息
        if (CollectionUtils.isNotEmpty(prescriptionDetailVO.getPostSaleVOS())) {
            return;
        }
        prescriptionDetailVO.setPostSaleVOS(postSaleRelatedVOList);
    }

    /**
     * 根据处方id获取患者信息
     *
     * @param recommendId 处方id
     * @return 患者信息
     * @author liuqiuyi
     * @date 2022/6/1 10:53
     */
    @Override
    public PrescriptionVO getPrescriptionByRecommendId(Long recommendId) {
        if (Objects.isNull(recommendId)) {
            LOGGER.error("根据处方id查询患者信息，参数为null ！！");
            return null;
        }
        DrMedicationRecomInfo medicationRecomInfo = medicationRecomInfoDao.getRecomInfoByRecomId(recommendId);
        if (Objects.isNull(medicationRecomInfo)) {
            LOGGER.info("根据处方id未获取到处方详细信息，处方id为：{}", recommendId);
            return null;
        }
        PrescriptionVO prescriptionVO = new PrescriptionVO();
        prescriptionVO.setPatientId(medicationRecomInfo.getPatientId());
        prescriptionVO.setUcPatientId(medicationRecomInfo.getUcPatientId());
        prescriptionVO.setPatientName(medicationRecomInfo.getPatientName());
        prescriptionVO.setPatientAge(medicationRecomInfo.getPatientAge());
        prescriptionVO.setPatientAgeUnit(medicationRecomInfo.getPatientAgeUnit());
        prescriptionVO.setPatientGender(medicationRecomInfo.getPatientGender());
        return prescriptionVO;
    }

    @Override
    public PageVO<OnlinePrescriptionVO> getOnlinePrescriptionList(PrescriptionDTO prescriptionDTO, PageParamVO pageParamVO) {
        Ensure.that(prescriptionDTO != null && prescriptionDTO.getUcPatientId() != null && pageParamVO != null)
                .isTrue().orThrowBusinessException(BusinessExceptionEnum.NONE_PARAMETER.getValue());
        //校验参数
        prescriptionDTO.checkUserAndUserType();

        //查询线上处方，已包含中药
        Page<OnlinePrescriptionVO> page = new Page<>(pageParamVO.getPage(), pageParamVO.getNum());
        List<Integer> statusList = RecommendBuyMedicineStatusEnum.getStatusListByCode(prescriptionDTO.getRecomStatus());
        IPage<OnlinePrescriptionVO> onlinePrescriptionVOIPage = medicationRecomMapper.getOnlinePrescriptionPageList(page, prescriptionDTO, statusList);
        List<OnlinePrescriptionVO> onlinePrescriptionVOList = onlinePrescriptionVOIPage.getRecords();
        //处理姓名及药品信息赋值
        if (CollectionUtils.isNotEmpty(onlinePrescriptionVOList)) {
            //设置处方药品信息
            Set<Long> recommendIdSet = onlinePrescriptionVOList.stream().map(OnlinePrescriptionVO::getId).collect(Collectors.toSet());
            List<MedicationRecomDetailVO> medicationRecomDetailVOList = medicationRecomDetailMapper.getMedicationRecomDetailVOsByRecomIds(recommendIdSet);
            OnlinePrescriptionVO.fillBatchMedication(onlinePrescriptionVOList, medicationRecomDetailVOList);
        }

        // 填充处方的orderId
        fillOrderIdForOnlineRecom(onlinePrescriptionVOList);

        // 设置判定信息
        handleEffectivenessList(onlinePrescriptionVOList);
        return PageVO.newBuilder().totalCount((int) onlinePrescriptionVOIPage.getTotal())
                .pageSize(pageParamVO.getNum())
                .pageNo(pageParamVO.getPage())
                .result(onlinePrescriptionVOList).build();
    }

    private void handleEffectivenessList(List<OnlinePrescriptionVO> onlinePrescriptionVOList) {
        if (CollectionUtil.isEmpty(onlinePrescriptionVOList)) {
            return;
        }
        Set<String> serialNumbers = onlinePrescriptionVOList.stream().map(OnlinePrescriptionVO::getSerialNumber).collect(Collectors.toSet());
        Map<String, PrescriptionEffectivenessSimpleVO> map = prescriptionEffectivenessService.batchGetEffectivenessResult(serialNumbers);
        for (OnlinePrescriptionVO onlinePrescriptionVO : onlinePrescriptionVOList) {
            PrescriptionEffectivenessSimpleVO effectivenessSimpleVO = map.get(onlinePrescriptionVO.getSerialNumber());
            if (effectivenessSimpleVO != null) {
                onlinePrescriptionVO.setEffectivenessResult(effectivenessSimpleVO.getEffectivenessResult())
                        .setDetermineFlag(effectivenessSimpleVO.getDetermineFlag())
                        .setDetermineUpdateFlag(effectivenessSimpleVO.getDetermineUpdateFlag());
            }

        }
    }

    @Override
    public List<OnlinePrescriptionVO> getOnlinePrescriptionListByRecommendIdList(List<Long> recommendIdList) {
        List<OnlinePrescriptionVO> onlinePrescriptionVOList = new ArrayList<>();
        if (CollUtil.isNotEmpty(recommendIdList)) {
            onlinePrescriptionVOList = medicationRecomMapper.getOnlinePrescriptionList(recommendIdList);
            //处理姓名及药品信息赋值
            if (CollectionUtils.isNotEmpty(onlinePrescriptionVOList)) {
                //设置处方药品信息
                Set<Long> recommendIdSet = onlinePrescriptionVOList.stream().map(OnlinePrescriptionVO::getId).collect(Collectors.toSet());
                List<MedicationRecomDetailVO> medicationRecomDetailVOList = medicationRecomDetailMapper.getMedicationRecomDetailVOsByRecomIds(recommendIdSet);
                OnlinePrescriptionVO.fillBatchMedication(onlinePrescriptionVOList, medicationRecomDetailVOList);
            }

            // 填充处方的orderId
            fillOrderIdForOnlineRecom(onlinePrescriptionVOList);
        }
        return onlinePrescriptionVOList;
    }

    /**
     * 填充线上处方的orderId
     *
     * @param resultList
     */
    private void fillOrderIdForOnlineRecom(List<OnlinePrescriptionVO> resultList) {
        if (CollectionUtils.isEmpty(resultList)) {
            return;
        }
        Set<Long> recomIds = resultList.stream().map(OnlinePrescriptionVO::getId).collect(Collectors.toSet());
        List<RecomOrderStatusVO> recomOrderStatusVOList;
        if (healthMallConfig.getRecommendAddToMallCart()) {
            List<OrderStatusVO> orderStatusVOList = orderRemoteService.getOrderInfoByRecomId(recomIds, PrescriptionTypeEnum.WESTERN_PRESCRIPTION_TYPE.getCode());
            recomOrderStatusVOList = BeanUtil.copyToList(orderStatusVOList, RecomOrderStatusVO.class);
        } else {
            recomOrderStatusVOList = this.b2cFeignClient.recomOrderStatusAll(recomIds);
        }
        if (CollectionUtils.isEmpty(recomOrderStatusVOList)) {
            return;
        }
        Map<Long, List<RecomOrderStatusVO>> recomIdOrderIdMap = recomOrderStatusVOList.stream().collect(Collectors.groupingBy(RecomOrderStatusVO::getRecomId));
        if (resultList.size() != recomOrderStatusVOList.size()) {
            // 查询新的中药房订单信息，中药房项目后，新开的中药订单信息不存在e_order表里了，改成了商城服务的oms_order表
            List<Long> chineseRecomIds = resultList.stream()
                    .filter(vo -> Objects.equals(MedicationRecom.RECOM_TYPE_CHINESE, vo.getRecomType()))
                    .map(OnlinePrescriptionVO::getId).distinct().collect(Collectors.toList());
            List<OrderInfoDTO> orderInfoDTOS = orderRemoteApi.getOrderByPrescriptionIds(chineseRecomIds, MedicationRecom.RECOM_TYPE_CHINESE);
            if (CollectionUtils.isNotEmpty(orderInfoDTOS)) {
                Map<Long, List<OrderInfoDTO>> orderInfoDTOMap = orderInfoDTOS.stream().collect(Collectors.groupingBy(OrderInfoDTO::getPrescriptionId));
                orderInfoDTOMap.forEach((prescriptionId, orderInfoDTOList) -> {
                    List<RecomOrderStatusVO> orderStatusVOList = Lists.newArrayList();
                    for (OrderInfoDTO orderInfoDTO : orderInfoDTOList) {
                        RecomOrderStatusVO orderStatusVO = RecomOrderStatusVO.builder()
                                .recomId(orderInfoDTO.getPrescriptionId())
                                .orderId(orderInfoDTO.getOrderId())
                                .build();
                        orderStatusVOList.add(orderStatusVO);
                    }
                    recomIdOrderIdMap.put(prescriptionId, orderStatusVOList);
                });
            }
        }

        for (OnlinePrescriptionVO vo : resultList) {
            List<Long> orderIds = recomIdOrderIdMap.getOrDefault(vo.getId(), Lists.newArrayList()).stream().map(RecomOrderStatusVO::getOrderId).collect(Collectors.toList());

            // 协定方不展示药品
            if (ObjectUtil.isNotNull(vo.getInstanceBusinessType()) && ObjectUtil.equals(vo.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
                vo.setMedicineDetail(StrUtil.EMPTY);
            }
            vo.setOrderIdList(orderIds);
        }
    }


    @Override
    public List<ChineseMedicationDTO> getChineseMedication(List<Long> skuIds) {
        if (CollectionUtils.isEmpty(skuIds)) {
            return null;
        }
        List<ChineseMedicine> chineseMedicines = chineseMedicineMapper.getMedicineCodeByIds(skuIds);
        if (CollectionUtils.isEmpty(chineseMedicines)) {
            LOGGER.info("根据 skuIds未获取到药材详细信息，skuIds为：{}", skuIds);
            return null;
        }
        return BeanUtil.copyToList(chineseMedicines, ChineseMedicationDTO.class);
    }


    @Override
    public List<MallPrescriptionBaseInfoDTO> getPrescriptionBaseInfo(List<String> serialNumbers) {
        if (CollectionUtils.isEmpty(serialNumbers)) {
            return null;
        }
//        return medicationRecomMapperl.getMallPrescriptionBaseInfo(ids);
        return medicationRecomMapperl.getMallPrescriptionBaseInfoBySn(serialNumbers);
    }

    /**
     * 根据处方id或者编号，查询基本信息
     *
     * @param queryRecommendBaseRequest
     * @author liuqiuyi
     * @date 2023/10/25 9:36
     */
    @Override
    public List<MallPrescriptionBaseInfoDTO> queryRecommendBaseInfo(QueryRecommendDetailRequest queryRecommendBaseRequest) {
        List<MallPrescriptionBaseInfoDTO> prescriptionBaseInfoResultList = Lists.newArrayList();
        // 1.根据条件查询中西药处方
        if (CollectionUtil.isNotEmpty(queryRecommendBaseRequest.getPrescriptionIds()) || CollectionUtil.isNotEmpty(queryRecommendBaseRequest.getSerialNumbers())) {
            LambdaQueryWrapper<MedicationRecom> queryWrapper = Wrappers.<MedicationRecom>lambdaQuery()
                    .in(CollectionUtil.isNotEmpty(queryRecommendBaseRequest.getSerialNumbers()), MedicationRecom::getSerialNumber, queryRecommendBaseRequest.getSerialNumbers())
                    .in(CollectionUtil.isNotEmpty(queryRecommendBaseRequest.getPrescriptionIds()), MedicationRecom::getId, queryRecommendBaseRequest.getPrescriptionIds())
                    .select(MedicationRecom::getId, MedicationRecom::getDoctorId, MedicationRecom::getPatientId, MedicationRecom::getUcDoctorId,
                            MedicationRecom::getUcPatientId, MedicationRecom::getSerialNumber, MedicationRecom::getRecomType, MedicationRecom::getAgencyId,
                            MedicationRecom::getExpireAt);
            List<MedicationRecom> medicationRecomList = medicationRecomMapperl.selectList(queryWrapper);
            // 组装数据
            List<MallPrescriptionBaseInfoDTO> mallPrescriptionBaseInfoList = medicationRecomList.stream().map(medicationRecom -> {
                MallPrescriptionBaseInfoDTO mallPrescriptionBaseInfoDTO = BeanUtil.copyProperties(medicationRecom, MallPrescriptionBaseInfoDTO.class);
                mallPrescriptionBaseInfoDTO.setPrescriptionId(medicationRecom.getId());
                mallPrescriptionBaseInfoDTO.setType(medicationRecom.getRecomType());
                return mallPrescriptionBaseInfoDTO;
            }).collect(Collectors.toList());
            prescriptionBaseInfoResultList.addAll(mallPrescriptionBaseInfoList);
        }
        // 2.根据条件健康辅助方
        if (CollectionUtil.isNotEmpty(queryRecommendBaseRequest.getHealthPrescriptionIds()) || CollectionUtil.isNotEmpty(queryRecommendBaseRequest.getHealthSerialNumbers())) {
            LambdaQueryWrapper<DrHealthPrescription> queryWrapper = Wrappers.<DrHealthPrescription>lambdaQuery()
                    .in(CollectionUtil.isNotEmpty(queryRecommendBaseRequest.getHealthSerialNumbers()), DrHealthPrescription::getSerialNumber, queryRecommendBaseRequest.getHealthSerialNumbers())
                    .in(CollectionUtil.isNotEmpty(queryRecommendBaseRequest.getHealthPrescriptionIds()), DrHealthPrescription::getId, queryRecommendBaseRequest.getHealthPrescriptionIds())
                    .select(DrHealthPrescription::getId, DrHealthPrescription::getDoctorId, DrHealthPrescription::getPatientId, DrHealthPrescription::getUcDoctorId,
                            DrHealthPrescription::getUcPatientId, DrHealthPrescription::getSerialNumber, DrHealthPrescription::getAgencyId);
            List<DrHealthPrescription> healthRecomList = healthPrescriptionMapper.selectList(queryWrapper);
            // 组装数据
            List<MallPrescriptionBaseInfoDTO> mallPrescriptionBaseInfoList = healthRecomList.stream().map(medicationRecom -> {
                MallPrescriptionBaseInfoDTO mallPrescriptionBaseInfoDTO = BeanUtil.copyProperties(medicationRecom, MallPrescriptionBaseInfoDTO.class);
                mallPrescriptionBaseInfoDTO.setPrescriptionId(medicationRecom.getId());
                mallPrescriptionBaseInfoDTO.setType(MedicationRecom.RECOM_TYPE_SYSTEM);
                return mallPrescriptionBaseInfoDTO;
            }).collect(Collectors.toList());
            prescriptionBaseInfoResultList.addAll(mallPrescriptionBaseInfoList);
        }
        return prescriptionBaseInfoResultList;
    }

    /**
     * 查询处方的详情
     * <p/> 包含 中西药处方、健康辅助方
     *
     * @author liuqiuyi
     * @date 2023/8/25 17:44
     */
    @Override
    public RecommendDetailVO queryRecommendDetailByIds(QueryRecommendDetailRequest queryRecommendDetailRequest) {
        log.info("根据处方ID查询处方详情，请求参数为：{}", JSONUtil.toJsonStr(queryRecommendDetailRequest));
        RecommendDetailVO recommendDetailVO = new RecommendDetailVO();
        if (CollectionUtil.isNotEmpty(queryRecommendDetailRequest.getPrescriptionIds())) {
            // 查询中西药处方详情
            List<MallPrescriptionCartVO> prescriptionCartVOList = mallGroupByDoctor(queryRecommendDetailRequest.getPrescriptionIds(), false);
            recommendDetailVO.setPrescriptionVOList(prescriptionCartVOList);
        }
        if (CollectionUtil.isNotEmpty(queryRecommendDetailRequest.getHealthPrescriptionIds())) {
            // 查询健康辅助方处方详情
            List<HealthPrescriptionVO> healthPrescriptionList = healthPrescriptionService.getEffectiveHealthPrescriptionList(queryRecommendDetailRequest.getHealthPrescriptionIds(), true);
            // 按照id倒序
            healthPrescriptionList.sort(Comparator.comparing(HealthPrescriptionVO::getPrescriptionId).reversed());
            recommendDetailVO.setHealthPrescriptionVOList(healthPrescriptionList);
        }
        return recommendDetailVO;
    }

    @Override
    public void recomSignRetry() throws BusinessException {
        List<RecomSignExceptionBO> signExceptionRecomList = medicationRecomMapper.getSignExceptionRecom(null);
        List<RecomEsignPharmacist> pharmacistList = recomEsginPharmacistDao.findAllPharmacist();
        Map<Long, RecomEsignPharmacist> pharmacistMap = pharmacistList.stream().collect(toMap(RecomEsignPharmacist::getPharmacistId, r -> r));
        signExceptionRecomList.forEach(r -> {
            String contractNo = getDrRecomRetryContractNo(r.getDoctorId(), r.getId());
            //未查询到医师合同，创建新合同并签名
            LOGGER.warn("处方id:{},创建新合同无感知签署,contractNo:{}", r.getId(), contractNo);
            try {
                RecomSignAcsignUtil.createContract(contractNo, 30, STATIC_BASE_PATH + r.getRecomFilePath(), null, SIGN_RESULT_NOTIFY_URL);
                RecomSignAcsignUtil.addSigner(r.getDoctorName(), r.getIdCard(), RecomSignAcsignUtil.SIGN_MODE_MOBILE, contractNo, PropertyValueConstants.YES_AUTHORIZATION_SIGN);
                //药师签名
                if (null != r.getPharmacistId()) {
                    RecomEsignPharmacist pharmacistUser = pharmacistMap.get(r.getPharmacistId());
                    String signPwd = AESUtil.decrypt(RecomEsignPharmacistServiceImpl.PHARMACIST_SIGN_PASS_SECRET + pharmacistUser.getSalt(),
                            pharmacistUser.getEncodePassword());
                    ThreadPoolUtil.execute(() -> {
                        try {
                            Thread.sleep(5000);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                        recomAuditService.pharmacistSign(r.getId(), pharmacistUser, signPwd);
                    });
                }
            } catch (BusinessException e) {
                LOGGER.error("处方id:{},contractNo:{},签名重试异常", r.getId(), contractNo);
            }
        });
    }

    @Override
    public void mqRecomSignRetry(Long recomId) throws BusinessException {
        List<RecomSignExceptionBO> signExceptionRecomList = medicationRecomMapper.getSignExceptionRecom(recomId);
        List<RecomEsignPharmacist> pharmacistList = recomEsginPharmacistDao.findAllPharmacist();
        Map<Long, RecomEsignPharmacist> pharmacistMap = pharmacistList.stream().collect(toMap(RecomEsignPharmacist::getPharmacistId, r -> r));
        signExceptionRecomList.forEach(r -> {
            String contractNo = getDrRecomRetryContractNo(r.getDoctorId(), r.getId());
            //未查询到医师合同，创建新合同并签名
            LOGGER.warn("处方id:{},创建新合同无感知签署,contractNo:{}", r.getId(), contractNo);
            RecomSignAcsignUtil.createContract(contractNo, 30, STATIC_BASE_PATH + r.getRecomFilePath(), null, SIGN_RESULT_NOTIFY_URL);
            RecomSignAcsignUtil.addSigner(r.getDoctorName(), r.getIdCard(), RecomSignAcsignUtil.SIGN_MODE_MOBILE, contractNo, PropertyValueConstants.YES_AUTHORIZATION_SIGN);
            //药师签名
            if (null != r.getPharmacistId()) {
                RecomEsignPharmacist pharmacistUser = pharmacistMap.get(r.getPharmacistId());
                String signPwd = AESUtil.decrypt(RecomEsignPharmacistServiceImpl.PHARMACIST_SIGN_PASS_SECRET + pharmacistUser.getSalt(),
                        pharmacistUser.getEncodePassword());
                ThreadPoolUtil.execute(() -> {
                    try {
                        Thread.sleep(5000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    recomAuditService.pharmacistSign(r.getId(), pharmacistUser, signPwd);
                });
            }
        });
    }

    public String getDrRecomRetryContractNo(Long doctorId, Long recomId) {
        return RecomUtil.getDrSignContractNo(doctorId, recomId) + "_" + DateUtil.getCurrentTimeMillis();
    }

    private void setPresAssertCureInfo(PrescriptionDetailVO prescriptionDetailVO) {
        if (CollectionUtils.isNotEmpty(prescriptionDetailVO.getItems())) {
            prescriptionDetailVO.getItems().forEach(m -> {
                if (StringUtils.isNotEmpty(m.getUsages())) {
                    String[] usagesSplit = m.getUsages().split(",");
                    m.setUsages(StringUtils.join(Arrays.copyOf(usagesSplit, 3), ","));
                }
            });
        }
        //处方治疗状态
        ActivityRecord record = activityService.getOne(Wrappers.<ActivityRecord>lambdaQuery().eq(ActivityRecord::getSerialNumber, prescriptionDetailVO.getSerialNumber()).eq(ActivityRecord::getPrescriptionActivityType, PrescriptionConstant.NO_PRES_ACTIVITY));
        prescriptionDetailVO.setCureStatus(PresCureStatusEnum.WAIT_ASSERT.getCode());
        if (null != record) {
            Result<DaDoctorAssistantVO> result = daDoctorAssistantFacade.selectByUcUserId(record.getAssertCureBy());
            prescriptionDetailVO.setCureStatus(record.getCureStatus());
            prescriptionDetailVO.setAssertCureName(Optional.ofNullable(result.getData()).map(DaDoctorAssistantVO::getRealName).orElse(StringUtils.EMPTY));
            prescriptionDetailVO.setAssertCureTime(record.getAssertCureTime());
        }
    }

    /**
     * 医生端 - 患者信息 - 处方记录 - 线上处方
     *
     * @param prescriptionDTO
     * @param pageParamVO
     * @author liuqiuyi
     * @date 2024/9/12 20:38
     */
    @Override
    public PageVO<RecomLiteVO> v2GetOnlinePrescriptionList(PrescriptionDTO prescriptionDTO, PageParamVO pageParamVO) {
        String ucPatientIdStr = prescriptionDTO.getUcPatientIdString().substring(1);
        ListRecommendByParamDTO listRecommendByParamDTO = ListRecommendByParamDTO.builder()
                .ucDoctorIds(Sets.newHashSet(prescriptionDTO.getUcDoctorId()))
                .ucPatientIds(Sets.newHashSet(Long.valueOf(ucPatientIdStr)))
                .auditStatus(prescriptionDTO.getAuditStatus())
                .recomStatusList(RecommendBuyMedicineStatusEnum.getStatusListByCode(prescriptionDTO.getRecomStatus()))
                .build();
        listRecommendByParamDTO.setPage(pageParamVO.getPage());
        listRecommendByParamDTO.setNum(pageParamVO.getNum());
        listRecommendByParamDTO.setPatientProfileSearchKey(prescriptionDTO.getPatientProfileSearchKey());
        return recomService.doctorRecommendList(listRecommendByParamDTO);
    }

    @Override
    public void repairNoBuyMedicinePolicy(String prescriptionSn) {
        List<PrescriptionInstanceRelation> prescriptionInstanceRelations = Lists.newArrayList();
        if (StrUtil.isNotEmpty(prescriptionSn)) {
            PrescriptionInstanceRelation prescriptionInstanceRelation = prescriptionInstanceRelationService.queryByInstanceSn(prescriptionSn);
            if (Objects.nonNull(prescriptionInstanceRelation) && prescriptionInstanceRelation.getBuyState() == 0) {
                prescriptionInstanceRelations.add(prescriptionInstanceRelation);
            }
        } else {
            //修复三天内未购的治疗方案
            prescriptionInstanceRelations.addAll(prescriptionInstanceRelationService.list(new LambdaQueryWrapper<PrescriptionInstanceRelation>()
                    .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                    .eq(PrescriptionInstanceRelation::getInstanceId, -1L)
                    .eq(PrescriptionInstanceRelation::getBuyState, 0)
                    .eq(PrescriptionInstanceRelation::getSendState, 1)
                    .gt(PrescriptionInstanceRelation::getCreatedAt, LocalDateTime.now().minusDays(3))));
        }
        if (CollectionUtils.isEmpty(prescriptionInstanceRelations)) {
            log.warn("invoke repairNoBuyMedicinePolicy prescriptionInstanceRelations isEmpty");
            return;
        }
        //政策费用修复
        log.info("待修复的联合处方:{},数量:{}个", prescriptionInstanceRelations.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(toList()), prescriptionInstanceRelations.size());
        for (PrescriptionInstanceRelation prescriptionInstanceRelation : prescriptionInstanceRelations) {
            prescriptionInstanceServicePolicyService.calculationTreatmentPlanPrice(prescriptionInstanceRelation.getInstanceSn(), Boolean.TRUE);
        }
    }

    @Override
    public void newRecomSignRetry(Long recomId) throws BusinessException {
        if (ObjectUtil.isNull(recomId)) {
            log.error("处方实例id为空");
            return;
        }
        MedicationRecom medicationRecom = drMedicationRecomService.getMedicationRecomInfo(recomId);
        if (ObjectUtil.isNull(medicationRecom)) {
            log.error("处方实例不存在,recomId:{}", recomId);
            return;
        }
        RecomAuditLog recomAuditLog = recomAuditLogDao.findByRecomId(recomId);
        if (ObjectUtil.isNull(recomAuditLog)) {
            log.error("审核记录不存在,recomId:{}", recomId);
            return;
        }
        DrMedicationRecomInfo medicationRecomInfo = medicationRecomInfoDao.getRecomInfoByRecomId(recomId);
        if (ObjectUtil.isNull(medicationRecomInfo)) {
            return;
        }
        if (ObjectUtil.notEqual(medicationRecomInfo.getDoctorSignStatus(), DrMedicationRecomInfo.DOCTOR_SIGN_STATUS_DONE)) {
            RecommPrescription recommPrescription = recommPrescriptionDao.findByRecomIdAndType(recomId, 2);
            if (ObjectUtil.isNull(recommPrescription)) {
                RecomSignExceptionBO recomSignExceptionBO = medicationRecomMapper.getSignExceptionRecomByRecomId(recomId);
                String contractNo = getDrRecomRetryContractNo(medicationRecomInfo.getDoctorId(), recomId);
                ApiRespBody apiRespBody = RecomSignAcsignUtil.createContract(contractNo, 90, STATIC_BASE_PATH + recomSignExceptionBO.getRecomFilePath(), null, SIGN_RESULT_NOTIFY_URL);
                if (!RecomSignAcsignUtil.isSuccess(apiRespBody)) {
                    log.error("医生签名重试异常,recomId:{}, apiRespBody:{}", recomId, JSONUtil.toJsonStr(apiRespBody));
                    return;
                }
                //医生免签
                RecomSignAcsignUtil.addSigner(recomSignExceptionBO.getDoctorName(), recomSignExceptionBO.getIdCard(), RecomSignAcsignUtil.SIGN_MODE_MOBILE, contractNo, PropertyValueConstants.YES_AUTHORIZATION_SIGN);
                //发送延时mq处理药师签章
                if (cn.hutool.core.date.DateUtil.between(medicationRecom.getCreatedAt(), com.drstrong.health.common.utils.DateUtil.getCurrentDate(), DateUnit.HOUR) <= advanceMedicalRecordProperties.getRecommendAsignHandleHour()) {
                    //发送延时mq
                    recomUtil.tryRecomSignRetry(recomId, advanceMedicalRecordProperties.getPharmacistAsignDelaySeconds());
                }
            }
        }

        List<RecomEsignPharmacist> pharmacistList = recomEsginPharmacistDao.findAllPharmacist();
        Map<Long, RecomEsignPharmacist> pharmacistMap = pharmacistList.stream().collect(toMap(RecomEsignPharmacist::getPharmacistId, r -> r));

        if (ObjectUtil.notEqual(medicationRecomInfo.getPharmacistSignStatus(), DrMedicationRecomInfo.PHARMACIST_SIGN_STATUS_DONE)) {
            RecommPrescription recommPrescription = recommPrescriptionDao.findByRecomIdAndType(recomId, 3);
            if (ObjectUtil.isNull(recommPrescription)) {
                Long pharmacistId = null;
                if (ObjectUtil.isNotNull(recomAuditLog.getPharmacistId())) {
                    pharmacistId = recomAuditLog.getPharmacistId();
                } else {
                    Integer recomType = medicationRecom.getRecomType();
                    List<RecomEsignPharmacist> esignPharmacists = pharmacistList.stream().filter(p -> ObjectUtil.equals(p.getPharmacistType(), recomType)).collect(toList());
                    int index = (int) (Math.random() * esignPharmacists.size());
                    RecomEsignPharmacist recomEsignPharmacist = esignPharmacists.get(index);
                    pharmacistId = recomEsignPharmacist.getPharmacistId();
                    recomAuditLog.setPharmacistId(pharmacistId);
                    recomAuditLog.setPharmacistName(recomEsignPharmacist.getName());
                    recomAuditLog.setChangedAt(com.drstrong.health.common.utils.DateUtil.getCurrentDate());
                    recomAuditLogDao.update(recomAuditLog);
                }
                RecomEsignPharmacist pharmacistUser = pharmacistMap.get(pharmacistId);
                String signPwd = AESUtil.decrypt(RecomEsignPharmacistServiceImpl.PHARMACIST_SIGN_PASS_SECRET + pharmacistUser.getSalt(),
                        pharmacistUser.getEncodePassword());
                //药师签名合同编号
                eSignAcSignService.getPharmacistSignContractNo(pharmacistUser.getPharmacistId(), recomId);
                //药师预签署
                eSignAcSignService.preSignForPharmacist(recomId, medicationRecomInfo.getDoctorId(), pharmacistUser.getPharmacistId(), pharmacistUser.getIdCard(), pharmacistUser.getName());
                //药师签名
                this.eSignAcSignService.signForPharmacist(recomId, pharmacistUser.getPharmacistId(), pharmacistUser.getIdCard(), pharmacistUser.getName(), signPwd);
            }
        }
    }

    @Override
    public List<PatientPrescriptionInfoVO> getPreListByParentSns(Set<String> parentSns) {
        if (CollUtil.isEmpty(parentSns)) {
            return Collections.emptyList();
        }

        // 1. 查询子关系
        List<PrescriptionInstanceRelation> childRelations = instanceRelationService.listByParentSn(parentSns);
        if (CollUtil.isEmpty(childRelations)) {
            return Collections.emptyList();
        }

        // 2. 按 parentSn 分组
        Map<String, List<PrescriptionInstanceRelation>> relationsMap = childRelations.stream()
                .collect(Collectors.groupingBy(PrescriptionInstanceRelation::getParentSn));

        // 3. 分离主处方和健康辅助处方
        List<String> recomIds = new ArrayList<>();
        List<String> preSerialNumbers = new ArrayList<>();
        List<String> healthSerialNumbers = new ArrayList<>();
        childRelations.forEach(r -> {
            if (PrescriptionTypeEnum.HEALTH_TYPE.getCode().equals(r.getInstanceType()))
                healthSerialNumbers.add(r.getInstanceSn());
            else { recomIds.add(StrUtil.toString(r.getInstanceId())); preSerialNumbers.add(r.getInstanceSn()); }
        });

        PrescriptionInstanceRelation instanceRelation = childRelations.get(0);
        Long ucDoctorId = instanceRelation.getUcDoctorId();
        DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(ucDoctorId);
        Long doctorAgencyId = mallServicePlus.getDoctorAgencyId(ucDoctorId);

        // 4. 批量查询数据
        Map<String, MedicationRecom> recomMap = preSerialNumbers.isEmpty() ? Collections.emptyMap() :
                drMedicationRecomService.getBySerialNumbers(new HashSet<>(preSerialNumbers)).stream()
                        .collect(Collectors.toMap(MedicationRecom::getSerialNumber, Function.identity()));

        Map<String, MallPrescriptionBaseInfoDTO> baseInfoDTOMap = healthSerialNumbers.isEmpty() ? Collections.emptyMap() :
                healthPrescriptionService.getPrescriptionList(healthSerialNumbers).stream()
                        .collect(Collectors.toMap(MallPrescriptionBaseInfoDTO::getSerialNumber, Function.identity()));

        String patientName = StrUtil.EMPTY;
        if (CollUtil.isEmpty(preSerialNumbers) && CollUtil.isNotEmpty(healthSerialNumbers)) {
            patientName = Optional.of(baseInfoDTOMap)
                    .map(Map::values)
                    .filter(CollUtil::isNotEmpty)
                    .map(Collection::stream)
                    .flatMap(Stream::findFirst)
                    .map(MallPrescriptionBaseInfoDTO::getPatientName)
                    .orElse(StrUtil.EMPTY);
        } else {
            DrMedicationRecomInfo recomInfo = medicationRecomInfoDao.getRecomInfoByRecomId(instanceRelation.getInstanceId());
            patientName = Optional.ofNullable(recomInfo)
                    .map(DrMedicationRecomInfo::getPatientName)
                    .orElse(StrUtil.EMPTY);
        }

        // 5. 构建 VO 列表
        List<PatientPrescriptionInfoVO> vos = relationsMap.entrySet().stream()
                .map(entry -> buildPatientPrescriptionInfoVO(
                        entry.getKey(), entry.getValue(),
                        doctorAgencyId, recomMap, baseInfoDTOMap
                )).collect(toList());
        String finalPatientName = patientName;

        List<CureReserveDTO> cureReserveDTOS = cureConsultFeignClient.getCureReserveByBusinessTypeAndIds(SourceBusinessTypeEnum.ONLINE_PRESCRIPTION.getCode(), recomIds).getData();
        Map<Long, CureReserveDTO> cureReserveDTOMap = Optional.ofNullable(cureReserveDTOS).orElse(Lists.newArrayList()).stream().collect(toMap(cureReserveDTO -> Long.valueOf(cureReserveDTO.getBusinessSourceId()), dto -> dto, (v1, v2) -> v1));
        CollUtil.emptyIfNull(vos).forEach(p -> {
            p.setPatientName(finalPatientName);
            p.setDoctorName(Optional.ofNullable(doctorVO).map(DoctorVO::getName).orElse(StrUtil.EMPTY));
            CureReserveDTO cureReserveDTO = CollUtil.emptyIfNull(relationsMap.get(p.getParentSn()))
                    .stream()
                    .map(PrescriptionInstanceRelation::getInstanceId)
                    .map(cureReserveDTOMap::get).filter(Objects::nonNull)
                    .findFirst().orElse(null);
            convertRevisitInfoVO(cureReserveDTO, p);
        });
        return vos.stream()
                .sorted(Comparator
                        .comparing((PatientPrescriptionInfoVO o) -> Objects.equals(o.getInvalid(), 1))  // invalid=1 放后面
                        .thenComparing(PatientPrescriptionInfoVO::getCreateTime, Comparator.reverseOrder()) // createTime 倒序
                ).collect(Collectors.toList());

    }

    @Override
    public List<ReasonablePharmacyResponse> checkReasonable(Long doctorId, RecomParamVO vo) {
        log.info("合理用药校验，doctorId:{}, vo:{}", doctorId, vo);
        checkReasonableParam(vo);
        List<RecomItemParamVO> medicine = vo.getItems();
        List<QueryAgencySkuRequest> query = medicine.stream().map(item ->
                QueryAgencySkuRequest.builder()
                        .skuCode(item.getSkuCode())
                        .recommendType(PrescriptionTypeEnum.WESTERN_PRESCRIPTION_TYPE.getCode())
                        .build()
        ).collect(toList());
        List<ProductDetailInfoDTO> productDetailInfoDTOS = mallServicePlus.queryProductDetailsByAgencySku(query);
        Map<String, ProductDetailInfoDTO> productDetailMap = productDetailInfoDTOS.stream()
                .collect(toMap(item -> Optional.ofNullable(item.getMedicineCode()).map(medicineCode -> medicineCode.split("-")[0]).orElse(StrUtil.EMPTY), Function.identity(), (k1, k2) -> k1));
        //根据查询到的药品信息获取对应的药品编码
        List<String> medicineCodeList = productDetailInfoDTOS.stream()
                .map(ProductDetailInfoDTO::getMedicineCode)
                .map(item -> Optional.ofNullable(item).map(medicineCode -> medicineCode.split("-")[0]).orElse(StrUtil.EMPTY))
                .filter(StrUtil::isNotEmpty)
                .collect(toList());
        //查询药品白名单
        QueryMedicineReasonableWhiteListRequest queryMedicineReasonableWhiteListRequest = new QueryMedicineReasonableWhiteListRequest();
        queryMedicineReasonableWhiteListRequest.setMedicineCodeList(medicineCodeList);
        List<MedicineReasonableWhiteListDTO> medicineReasonableWhiteList = medicineReasonableWhiteListPlus.getMedicineReasonableWhiteList(queryMedicineReasonableWhiteListRequest);
        List<String> whiteMedicineList = medicineReasonableWhiteList.stream().map(MedicineReasonableWhiteListDTO::getMedicineCode).collect(toList());
        medicineCodeList.removeIf(whiteMedicineList::contains);
        // 排除白名单的药品
        if (CollUtil.isEmpty(medicineCodeList)) {
            log.info("药品都归属于白名单，不进行用药校验");
            return Collections.emptyList();
        }
        // 查询药品用药禁忌
        QueryMedicineConflictRequest queryMedicineConflictRequest = new QueryMedicineConflictRequest();
        queryMedicineConflictRequest.setMedicineCodeList(medicineCodeList);
        List<MedicineConflictDTO> medicineConflictList = medicineConflictPlus.getMedicineConflictList(queryMedicineConflictRequest);
        if (CollUtil.isEmpty(medicineConflictList)) {
            log.info("没有查询到药品用药禁忌");
            return Collections.emptyList();
        }
        List<ReasonablePharmacyResponse> ageConflict = checkReasonableAge(vo, medicineCodeList, medicineConflictList);
        List<ReasonablePharmacyResponse> sexConflict = checkReasonableSex(vo, medicineCodeList, medicineConflictList);
        List<ReasonablePharmacyResponse> compatibilityConflict = checkReasonableCompatibility(vo, medicineCodeList, medicineConflictList);
        log.info("用药冲突校验结果，ageConflict:{}, sexConflict:{}, compatibilityConflict:{}", ageConflict, sexConflict, compatibilityConflict);
        List<ReasonablePharmacyResponse> result = new ArrayList<>();
        result.addAll(ageConflict);
        result.addAll(sexConflict);
        result.addAll(compatibilityConflict);
        //填充主药品的sku info
        result.forEach(item -> Optional.ofNullable(productDetailMap.get(item.getMedicineCode()))
                .ifPresent(product -> {
                    item.setSkuCode(product.getSkuCode());
                    item.setSkuId(product.getSkuId());
                    item.setSkuName(product.getSkuName());
                }));
        //填充冲突药品的sku info
        result.stream().flatMap(item -> item.getWesternMedicineConflictList().stream())
                .forEach(item -> Optional.ofNullable(productDetailMap.get(item.getMedicineCode()))
                        .ifPresent(product -> {
                            item.setSkuCode(product.getSkuCode());
                            item.setSkuId(product.getSkuId());
                            item.setSkuName(product.getSkuName());
                        }));
        if (CollUtil.isNotEmpty(result)) {
            logService.saveReasonablePharmacyLog(vo, result);
        }
        return result;
    }


    private List<ReasonablePharmacyResponse> checkReasonableCompatibility(RecomParamVO vo, List<String> medicineCodeList, List<MedicineConflictDTO> medicineConflictList) {
        List<String> reasonableTypes = Arrays.asList(reasonableType.split(","));
        Boolean checkCompatibility = reasonableTypes.contains(WesternMedicineConflictTypeEnum.COMPATIBILITY_CONFLICT.getType().toString());
        if (!checkCompatibility) {
            return Collections.emptyList();
        }
        List<MedicineConflictDTO> compatibilityConflict = medicineConflictList.stream()
                .filter(medicineConflict -> WesternMedicineConflictTypeEnum.COMPATIBILITY_CONFLICT.getType().equals(medicineConflict.getMedicineConflictType()))
                .collect(toList());
        if (CollUtil.isEmpty(compatibilityConflict)) {
            return Collections.emptyList();
        }
        return compatibilityConflict.stream().map(item -> {
            List<MedicineConflictDTO.MedicineCompatibility> medicineCompatibilities = JSON.parseArray(item.getMedicineConflictJson(), MedicineConflictDTO.MedicineCompatibility.class);
            List<ReasonablePharmacyResponse.WesternMedicineConflict> conflictList = medicineCompatibilities.stream()
                    .filter(medicineCompatibility -> medicineCodeList.contains(medicineCompatibility.getMedicineCode()))
                    .map(medicineCompatibility -> {
                        ReasonablePharmacyResponse.WesternMedicineConflict westernMedicineConflict = new ReasonablePharmacyResponse.WesternMedicineConflict();
                        westernMedicineConflict.setConflictType(item.getMedicineConflictType());
                        westernMedicineConflict.setMedicineCode(medicineCompatibility.getMedicineCode());
                        return westernMedicineConflict;
                    }).collect(toList());
            if (CollUtil.isNotEmpty(conflictList)) {
                ReasonablePharmacyResponse reasonablePharmacyResponse = new ReasonablePharmacyResponse();
                reasonablePharmacyResponse.setMedicineCode(item.getMedicineCode());
                reasonablePharmacyResponse.setWesternMedicineConflictList(conflictList);
                return reasonablePharmacyResponse;
            }
            return null;
        }).filter(Objects::nonNull).collect(toList());
    }

    private List<ReasonablePharmacyResponse> checkReasonableSex(RecomParamVO vo, List<String> medicineCodeList, List<MedicineConflictDTO> medicineConflictList) {
        if (Objects.isNull(vo.getPatientGender())) {
            return Collections.emptyList();
        }
        List<String> reasonableTypes = Arrays.asList(reasonableType.split(","));
        Boolean checkMale = reasonableTypes.contains(WesternMedicineConflictTypeEnum.MALE_CONFLICT.getType().toString());
        Boolean checkFemale = reasonableTypes.contains(WesternMedicineConflictTypeEnum.FEMALE_CONFLICT.getType().toString());
        if (!checkMale && !checkFemale) {
            return Collections.emptyList();
        }
        List<MedicineConflictDTO> sexConflict = new ArrayList<>();
        if (checkMale) {
            List<MedicineConflictDTO> maleConflict = medicineConflictList.stream()
                    .filter(medicineConflictDTO -> WesternMedicineConflictTypeEnum.MALE_CONFLICT.getType().equals(medicineConflictDTO.getMedicineConflictType()))
                    .collect(toList());
            sexConflict.addAll(maleConflict);
        }
        if (checkFemale) {
            List<MedicineConflictDTO> femaleConflict = medicineConflictList.stream()
                    .filter(medicineConflictDTO -> WesternMedicineConflictTypeEnum.FEMALE_CONFLICT.getType().equals(medicineConflictDTO.getMedicineConflictType()))
                    .collect(toList());
            sexConflict.addAll(femaleConflict);
        }
        if (CollUtil.isEmpty(sexConflict)) {
            return Collections.emptyList();
        }
        return sexConflict.stream().map(item -> {
            MedicineConflictDTO.MedicineSexConflict medicineSexConflict = JSON.parseObject(item.getMedicineConflictJson(), MedicineConflictDTO.MedicineSexConflict.class);
            Boolean conflictFlag = false;
            switch (medicineSexConflict.getExpression()) {
                case "eq":
                    conflictFlag = medicineSexConflict.getSex().equals(vo.getPatientGender());
                    break;
                case "neq":
                    conflictFlag = !medicineSexConflict.getSex().equals(vo.getPatientGender());
                    break;
                default:
                    break;
            }
            if (conflictFlag) {
                ReasonablePharmacyResponse reasonablePharmacyResponse = new ReasonablePharmacyResponse();
                reasonablePharmacyResponse.setMedicineCode(item.getMedicineCode());
                ReasonablePharmacyResponse.WesternMedicineConflict westernMedicineConflict = new ReasonablePharmacyResponse.WesternMedicineConflict();
                westernMedicineConflict.setConflictType(item.getMedicineConflictType());
                westernMedicineConflict.setMedicineCode(item.getMedicineCode());
                reasonablePharmacyResponse.setWesternMedicineConflictList(Lists.newArrayList(westernMedicineConflict));
                return reasonablePharmacyResponse;
            }
            return null;
        }).filter(Objects::nonNull).collect(Collectors.toList());
    }

    private List<ReasonablePharmacyResponse> checkReasonableAge(RecomParamVO vo, List<String> medicineCodeList, List<MedicineConflictDTO> medicineConflictList) {
        if (Objects.isNull(vo.getPatientAge())) {
            return Collections.emptyList();
        }
        List<String> reasonableTypes = Arrays.asList(reasonableType.split(","));
        Boolean checkChildren = reasonableTypes.contains(WesternMedicineConflictTypeEnum.CHILDREN_CONFLICT.getType().toString());
        Boolean checkOld = reasonableTypes.contains(WesternMedicineConflictTypeEnum.OLD_CONFLICT.getType().toString());
        if (!checkChildren && !checkOld) {
            return Collections.emptyList();
        }
        List<MedicineConflictDTO> ageConflict = new ArrayList<>();
        if (checkChildren) {
            List<MedicineConflictDTO> childConflict = medicineConflictList.stream()
                    .filter(medicineConflict -> WesternMedicineConflictTypeEnum.CHILDREN_CONFLICT.getType().equals(medicineConflict.getMedicineConflictType()))
                    .collect(toList());
            ageConflict.addAll(childConflict);
        }
        if (checkOld) {
            List<MedicineConflictDTO> oldConflict = medicineConflictList.stream()
                    .filter(medicineConflict -> WesternMedicineConflictTypeEnum.OLD_CONFLICT.getType().equals(medicineConflict.getMedicineConflictType()))
                    .collect(toList());
            ageConflict.addAll(oldConflict);
        }
        if (CollUtil.isEmpty(ageConflict)) {
            return Collections.emptyList();
        }
        return ageConflict.stream().map(item -> {
            MedicineConflictDTO.MedicineAgeConflict medicineAgeConflict = JSON.parseObject(item.getMedicineConflictJson(), MedicineConflictDTO.MedicineAgeConflict.class);
            Boolean conflictFlag = false;
            switch (medicineAgeConflict.getExpression()) {
                case "eq":
                    conflictFlag = medicineAgeConflict.getAge().equals(vo.getPatientAge());
                    break;
                case "gt":
                    conflictFlag = vo.getPatientAge().compareTo(medicineAgeConflict.getAge()) > 0;
                    break;
                case "lt":
                    conflictFlag = vo.getPatientAge().compareTo(medicineAgeConflict.getAge()) < 0;
                    break;
                default:
                    break;
            }
            if (conflictFlag) {
                ReasonablePharmacyResponse reasonablePharmacyResponse = new ReasonablePharmacyResponse();
                reasonablePharmacyResponse.setMedicineCode(item.getMedicineCode());
                ReasonablePharmacyResponse.WesternMedicineConflict westernMedicineConflict = new ReasonablePharmacyResponse.WesternMedicineConflict();
                westernMedicineConflict.setConflictType(item.getMedicineConflictType());
                westernMedicineConflict.setMedicineCode(item.getMedicineCode());
                reasonablePharmacyResponse.setWesternMedicineConflictList(Lists.newArrayList(westernMedicineConflict));
                return reasonablePharmacyResponse;
            }
            return null;
        }).filter(Objects::nonNull).collect(Collectors.toList());
    }

    private void checkReasonableParam(RecomParamVO vo) {
//        AssertUtils.notNull(vo.getPatientId(), "患者id不能为空");
//        AssertUtils.notNull(vo.getPatientName(), "患者名不能为空");
//        AssertUtils.notNull(vo.getPatientAge(), "患者年龄不能为空");
//        AssertUtils.notNull(vo.getPatientGender(), "患者性别不能为空");
        AssertUtils.isTrue(CollUtil.isNotEmpty(vo.getItems()), "药品信息不能为空");
    }

    // 抽离核心构建逻辑，提升可读性
    private PatientPrescriptionInfoVO buildPatientPrescriptionInfoVO(
            String parentSn,
            List<PrescriptionInstanceRelation> relations,
            Long agencyId,
            Map<String, MedicationRecom> recomMap,
            Map<String, MallPrescriptionBaseInfoDTO> baseInfoDTOMap) {

        // 优先选择非健康辅助处方，若无则取第一个
        PrescriptionInstanceRelation selectedRelation = relations.stream()
                .filter(r -> !PrescriptionTypeEnum.HEALTH_TYPE.getCode().equals(r.getInstanceType()))
                .findFirst()
                .orElse(relations.get(0)); // 安全兜底，relations 非空

        PatientPrescriptionInfoVO vo = new PatientPrescriptionInfoVO();
        vo.setParentSn(parentSn);
        vo.setPatientId(selectedRelation.getPatientId());
        vo.setUcPatientId(selectedRelation.getUcPatientId());
        vo.setDoctorId(selectedRelation.getDoctorId());
        vo.setUcDoctorId(selectedRelation.getUcDoctorId());
        vo.setBuyState(selectedRelation.getBuyState());
        vo.setCreateTime(cn.hutool.core.date.DateUtil.date(selectedRelation.getCreatedAt()));
        if(relations.size() == 1 && ObjectUtil.equals(selectedRelation.getInstanceType(), com.drstrong.health.common.enums.PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue())
                && ObjectUtil.equals(selectedRelation.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.ORDINARY.getValue())){
            vo.setPrescriptionType(com.drstrong.health.common.enums.PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue());
        } else {
            vo.setPrescriptionType(com.drstrong.health.common.enums.PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue());
        }
        // 设置诊断信息
        setDiagnosisInfo(vo, selectedRelation);

        // 设置药品信息
        vo.setMedicineInfoVOList(getMedicineInfoVO(selectedRelation, agencyId));

        vo.setPrescriptionTypeList(relations.stream().map(s -> PrescriptionTypeEnum.getByCode(s.getInstanceType()).getName()).distinct().collect(Collectors.toList()));

        // 设置过期状态和失效状态
        setExpireAndInvalidStatus(vo, selectedRelation, recomMap, baseInfoDTOMap);

        return vo;
    }

    private void setDiagnosisInfo(PatientPrescriptionInfoVO vo, PrescriptionInstanceRelation relation) {
        Integer instanceType = relation.getInstanceType();
        if (PrescriptionTypeEnum.HEALTH_TYPE.getCode().equals(instanceType)) {
            vo.setDiagnosisInfoVOList(Collections.emptyList());
            return;
        }
        List<DrMedicationRecomDiagnosis> diagnoses = diagnosisService.listByPresIdAndType(relation.getInstanceId(), PrescriptionConstant.PRES_ONLINE);
        List<PatientPrescriptionInfoVO.DiagnosisInfoVO> diagnosisVOs = diagnoses.stream()
                .map(d -> PatientPrescriptionInfoVO.DiagnosisInfoVO.builder()
                        .diagnosisId(d.getDiagnosisId())
                        .diagnosisName(d.getName())
                        .diagnosisType(d.getDiagnosisType())
                        .build())
                .collect(Collectors.toList());
        vo.setDiagnosisInfoVOList(diagnosisVOs);
    }

    private void setExpireAndInvalidStatus(PatientPrescriptionInfoVO vo,
                                           PrescriptionInstanceRelation relation,
                                           Map<String, MedicationRecom> recomMap,
                                           Map<String, MallPrescriptionBaseInfoDTO> baseInfoDTOMap) {

        String instanceSn = relation.getInstanceSn();
        Integer instanceType = relation.getInstanceType();

        Date expireAt = null;
        boolean isExpired = false;

        if (!PrescriptionTypeEnum.HEALTH_TYPE.getCode().equals(instanceType)) {
            MedicationRecom recom = recomMap.get(instanceSn);
            if (recom != null) {
                expireAt = recom.getExpireAt();
                isExpired = isDateBeforeNow(expireAt);
                vo.setInvalid(recom.getInvalid());
            }
        } else {
            MallPrescriptionBaseInfoDTO baseInfo = baseInfoDTOMap.get(instanceSn);
            if (baseInfo != null) {
                expireAt = baseInfo.getExpireAt();
                isExpired = isDateBeforeNow(expireAt);
            }
        }
        vo.setExpireAt(expireAt);
        vo.setExpireStatus(isExpired ? 1 : Constants.STATUS_NO);
        Integer buyState = vo.getBuyState();
        if (ObjectUtil.equals(buyState, 2)) {
            vo.setBuyState(1);
        } else if (ObjectUtil.equals(buyState, 1)) {
            vo.setBuyState(3);
        }
    }

    // 判断时间是否早于当前时间（已过期）
    private boolean isDateBeforeNow(Date date) {
        if (date == null) return false;
        return cn.hutool.core.date.DateUtil.date(date).isBefore(DateUtil.getCurrentDate());
    }


    private List<PatientPrescriptionInfoVO.MedicineInfoVO> getMedicineInfoVO(PrescriptionInstanceRelation selectedRelation,  Long agencyId) {
        List<PrescriptionSkuVO> medicineInfoByParentSn = drMedicationRecomMapper.getMedicineInfoByParentSn(selectedRelation.getParentSn());
        boolean keepOneDecimal = ObjectUtil.equals(selectedRelation.getInstanceType(),
                com.drstrong.health.common.enums.PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue())
                && ObjectUtil.equals(selectedRelation.getInstanceBusinessType(),
                PrescriptionBusinessTypeEnum.ORDINARY.getValue());

        Set<Long> skuIds = medicineInfoByParentSn.stream().map(PrescriptionSkuVO::getSkuId).collect(toSet());
        Map<Long, List<SkuLabelInfoVO>> skuLabelInfoMap = productFeignPlus.getSkuLabelInfo(skuIds, Boolean.TRUE, agencyId);

        return Optional.ofNullable(medicineInfoByParentSn)
                .orElse(Collections.emptyList())
                .stream()
                .map(vo -> {
                    BigDecimal quantity = vo.getSkuNum();
                    if (quantity != null) {
                        if (keepOneDecimal) {
                            // 保留一位小数（四舍五入）
                            quantity = quantity.setScale(1, RoundingMode.HALF_UP);
                        } else {
                            // 不保留小数，直接取整
                            quantity = quantity.setScale(0, RoundingMode.DOWN);
                        }
                    }
                    return PatientPrescriptionInfoVO.MedicineInfoVO.builder()
                            .quantity(quantity)
                            .skuName(vo.getSkuName())
                            .skuLabelInfoList(BeanUtil.copyToList(skuLabelInfoMap.get(vo.getSkuId()), com.drstrong.health.common.vo.prescription.SkuLabelInfoVO.class))
                            .build();
                }).collect(Collectors.toList());
    }

    private void buildPatientAndDoctorName(List<PatientPrescriptionInfoVO> vos, String patientName, DoctorVO doctorVO){
        vos.forEach(p -> {
            p.setPatientName(patientName);
            p.setDoctorName(doctorVO.getName());
        });
    }

    private void convertRevisitInfoVO(CureReserveDTO cureReserveDTO, PatientPrescriptionInfoVO patientPrescriptionInfoVO) {
        if (ObjectUtil.hasNull(cureReserveDTO, patientPrescriptionInfoVO)) {
            return;
        }
        // 自定义日期格式，包括年、月、日和上午/下午
        String revisitTime = cureReserveDTO.getReserveDate().format(DateTimeFormatter.ofPattern("yyyy年M月d日", Locale.CHINA));
        // 获取周几的中文表示
        int dayOfWeek = cureReserveDTO.getReserveDate().getDayOfWeek().getValue(); // 1=周一, 2=周二, ..., 7=周日
        String weekDay = weekDays[dayOfWeek]; // 获取对应的中文表示
        revisitTime += " " + weekDay + " " + cureReserveDTO.getReserveDate().format(DateTimeFormatter.ofPattern("a", Locale.CHINA)); // 添加周几和上午/下午
        PatientPrescriptionInfoVO.RevisitInfoVO revisitInfoVO = PatientPrescriptionInfoVO.RevisitInfoVO.builder()
                .revisitType(cureReserveDTO.getRevisitType())
                .revisitTime(revisitTime)
                .build();
        patientPrescriptionInfoVO.setRevisitInfoVO(revisitInfoVO);
    }


    @Override
    public PageVO<MergeRecomListResultVO> mergeRecomPage(MergeRecomListRequest mergeRecomListRequest) {
        log.info("mergeRecomList param:mergeRecomListRequest={}", JSONUtil.toJsonStr(mergeRecomListRequest));
        List<Long> searchPatientProfileIds = recomUtil.getSearchPatientProfileIds(mergeRecomListRequest.getPatientProfileSearchKey(),
                mergeRecomListRequest.getUcDoctorId(), mergeRecomListRequest.getUcPatientId());
        mergeRecomListRequest.setPatientProfileIds(searchPatientProfileIds);
        if (StrUtil.isNotEmpty(mergeRecomListRequest.getPatientProfileSearchKey()) && CollUtil.isEmpty(searchPatientProfileIds)) {
            return PageVO.newBuilder()
                    .pageNo(mergeRecomListRequest.getPageNo())
                    .pageSize(mergeRecomListRequest.getPageSize())
                    .totalCount(0)
                    .result(Collections.emptyList())
                    .build();
        }
        if (Objects.nonNull(mergeRecomListRequest.getListType()) && mergeRecomListRequest.getListType() == 1) {
            //续方提醒处理逻辑
            return requireRemindDeal(mergeRecomListRequest);
        } else {
            List<MergeRecomListResultVO> allList = new ArrayList<>();
            MergeRecomListRequest queryAllRequest = BeanUtil.copyProperties(mergeRecomListRequest, MergeRecomListRequest.class);
            queryAllRequest.setQueryAll(Boolean.TRUE);
            queryAllRequest.setRecomStatus(null);
            List<MergeRecomListResultVO> allMergeList = getMergeRecomList(queryAllRequest);

            if (CollectionUtil.isNotEmpty(searchPatientProfileIds)) {
                allMergeList = allMergeList.stream().filter(item ->searchPatientProfileIds.contains(item.getPatientProfileCommonVO().getPatientProfileId())).collect(toList());
            }

            //过滤掉2025-05-01之前的单健康辅助方的数据
            allMergeList = allMergeList.stream().filter(item -> {
                Date createTime = item.getCreatedAt();
                return Objects.isNull(item.getSingleHealthPrescriptionFlag()) || !item.getSingleHealthPrescriptionFlag() || (item.getSingleHealthPrescriptionFlag() && createTime != null && createTime.after(cn.hutool.core.date.DateUtil.parse("2025-05-01")));
            }).collect(Collectors.toList());


            int initialCapacity = (int) (allMergeList.size() * 0.75);
            List<MergeRecomListResultVO> buyMergeList = new ArrayList<>(initialCapacity);
            List<MergeRecomListResultVO> invalidMergeList = new ArrayList<>(initialCapacity);
            List<MergeRecomListResultVO> noBuyMergeList = new ArrayList<>(initialCapacity);

            for (MergeRecomListResultVO item : allMergeList) {
                Integer status = item.getStatus();
                Integer invalid = item.getInvalid();
                Integer expire = item.getExpire();
                Integer sendState = item.getSendState();

                if (Objects.nonNull(sendState) && sendState == 1) {
                    if (status == 1 || status == 3) {
                        buyMergeList.add(item);
                    } else if (status == 0 && (invalid == 1 || expire == 1)) {
                        invalidMergeList.add(item);
                    } else if ((status == 0 || status == 2) && invalid == 0 && expire == 0) {
                        noBuyMergeList.add(item);
                    }
                }
            }

            if (Objects.nonNull(mergeRecomListRequest.getSource()) && mergeRecomListRequest.getSource() == 1) {
                allList.addAll(requireRemindDealList(mergeRecomListRequest, allMergeList));
                allList.addAll(noBuyMergeList);
                allList.addAll(buyMergeList);
                //去除parentSn重复的数据
                deduplication(allList);
            } else {
                if (Objects.isNull(mergeRecomListRequest.getRecomStatus()) || mergeRecomListRequest.getRecomStatus() == 1) {
                    allList.addAll(requireRemindDealList(mergeRecomListRequest, allMergeList));
                }

                allList.addAll(getListByStatus(mergeRecomListRequest, allMergeList, noBuyMergeList, buyMergeList, invalidMergeList));
                //去除parentSn重复的数据
                deduplication(allList);
            }

            if (CollUtil.isEmpty(allList)) {
                return PageVO.newBuilder()
                        .pageNo(mergeRecomListRequest.getPageNo())
                        .pageSize(mergeRecomListRequest.getPageSize())
                        .totalCount(0)
                        .result(new ArrayList<>())
                        .build();
            }
            //正在进行中的续方申请排在前面（按照续方申请时间从近到远） 后面的按照开方时间排序
            sortRequireCreateThenCreate(allList);

            List<MergeRecomListResultVO> page = allList.stream().skip((long) (mergeRecomListRequest.getPageNo() - 1) * mergeRecomListRequest.getPageSize()).limit(mergeRecomListRequest.getPageSize()).collect(toList());
            List<MergeRecomListResultVO> requireRemindPages = page.stream().filter(a -> Objects.nonNull(a.getRequireReminderListFlag()) && a.getRequireReminderListFlag() == 1).collect(toList());
            List<MergeRecomListResultVO> noRequireRemindPages = page.stream().filter(a -> Objects.isNull(a.getRequireReminderListFlag()) || a.getRequireReminderListFlag() == 0).collect(toList());
            requireRemindPageDeal(requireRemindPages);
            myRecomPageDeal(noRequireRemindPages);
            List<MergeRecomListResultVO> allPage = new ArrayList<>();
            allPage.addAll(requireRemindPages);
            allPage.addAll(noRequireRemindPages);
            //重新排序
            sortRequireCreateThenCreate(allPage);


            return PageVO.newBuilder()
                    .pageNo(mergeRecomListRequest.getPageNo())
                    .pageSize(mergeRecomListRequest.getPageSize())
                    .totalCount(allList.size())
                    .result(allPage)
                    .build();
        }
    }

    private static void deduplication(List<MergeRecomListResultVO> allList) {
        Set<String> seenParentSn = new HashSet<>();
        List<MergeRecomListResultVO> uniqueList = new ArrayList<>();

        for (MergeRecomListResultVO item : allList) {
            String currentParentSn = item.getParentSn();
            if (currentParentSn != null) {
                if (seenParentSn.add(currentParentSn)) {
                    uniqueList.add(item);
                }
            } else {
                uniqueList.add(item);
            }
        }
        allList.clear();
        allList.addAll(uniqueList);
    }

    private List<MergeRecomListResultVO> getListByStatus(MergeRecomListRequest mergeRecomListRequest,
                                                         List<MergeRecomListResultVO> allMergeList,
                                                         List<MergeRecomListResultVO> noBuyMergeList,
                                                         List<MergeRecomListResultVO> buyMergeList,
                                                         List<MergeRecomListResultVO> invalidMergeList) {
        if (Objects.isNull(mergeRecomListRequest.getRecomStatus())) {
            return allMergeList.stream().filter(item -> Objects.nonNull(item.getSendState()) && item.getSendState() == 1).collect(toList());
        } else if (mergeRecomListRequest.getRecomStatus() == 0) {
            return noBuyMergeList;
        } else if (mergeRecomListRequest.getRecomStatus() == 1) {
            return buyMergeList;
        } else if (mergeRecomListRequest.getRecomStatus() == 2) {
           return invalidMergeList;
        }
        return Lists.newArrayList();
    }

    private void sortRequireCreateThenCreate(List<MergeRecomListResultVO> allList) {
        // 1. 分离"进行中"和"非进行中"的数据
        List<MergeRecomListResultVO> inProgressList = new ArrayList<>();
        List<MergeRecomListResultVO> otherList = new ArrayList<>();

        for (MergeRecomListResultVO item : allList) {
            if (item.getReminderCode() != null &&
                    (Objects.equals(item.getReminderCode(), RequireReminderEnum.REQUIRE_APPLY_SUBMIT.getCode()) || Objects.equals(item.getReminderCode(), RequireReminderEnum.DOCTOR_COMMUNICATING.getCode()))) {
                inProgressList.add(item);
            } else {
                otherList.add(item);
            }
        }

        // 2. 分别排序
        // 进行中的按续方申请时间降序
        sortByTimeDesc(inProgressList, MergeRecomListResultVO::getMedicationRequireCreateAt);

        // 非进行中的按开方时间降序
        sortByTimeDesc(otherList, MergeRecomListResultVO::getCreatedAt);

        // 3. 合并结果：进行中的在前，非进行中的在后
        allList.clear();
        allList.addAll(inProgressList);
        allList.addAll(otherList);
    }

    public static <T> void sortByTimeDesc(List<T> list, Function<T, Date> createTimeExtractor) {
        if (list == null || list.isEmpty()) {
            return;
        }

        list.sort((o1, o2) -> {
            Date createTime1 = createTimeExtractor.apply(o1);
            Date createTime2 = createTimeExtractor.apply(o2);

            // 处理null值：有值的日期优先于null值
            if (createTime1 == null && createTime2 == null) {
                return 0;
            }
            if (createTime1 == null) {
                return 1;
            }
            if (createTime2 == null) {
                return -1;
            }

            // 降序排序：时间越新的越靠前
            return createTime2.compareTo(createTime1);
        });
    }

    private List<MergeRecomListResultVO> getMergeRecomList(MergeRecomListRequest mergeRecomListRequest) {

        CompletableFuture<List<MergeRecomListResultVO>> rxFuture = CompletableFuture.supplyAsync(() -> {
            //我的处方列表
            ListRecommendByParamDTO listRecommendByParamDTO = ListRecommendByParamDTO.builder().ucPatientIds(Sets.newHashSet(mergeRecomListRequest.getUcPatientId())).build();
            listRecommendByParamDTO.setPatientProfileSearchKey(mergeRecomListRequest.getPatientProfileSearchKey());
            listRecommendByParamDTO.setPage(mergeRecomListRequest.getPageNo());
            listRecommendByParamDTO.setNum(mergeRecomListRequest.getPageSize());
            listRecommendByParamDTO.setQueryType(mergeRecomListRequest.getRecomStatus());
            listRecommendByParamDTO.setQueryAll(mergeRecomListRequest.getQueryAll());
            if (Objects.nonNull(mergeRecomListRequest.getUcDoctorId())){
                listRecommendByParamDTO.setUcDoctorIds(Sets.newHashSet(mergeRecomListRequest.getUcDoctorId()));
            }
            List<MedicationRecomVO> myRecomList = getListByPatientUserCenterList(listRecommendByParamDTO);
            return BeanUtil.copyToList(myRecomList, MergeRecomListResultVO.class);
        }, rxQueryExecutor).exceptionally(ex -> {
            log.error("处方任务执行异常", ex);
            return Lists.newArrayList();
        });

        CompletableFuture<List<MergeRecomListResultVO>> healthFuture = CompletableFuture.supplyAsync(() -> {
            //健康辅助方列表
            List<HealthPrescriptionProductVO> myHealthRecomList = healthPrescriptionService.getMyHealthPrescriptionByUserCenterList(mergeRecomListRequest.getUcPatientId(), mergeRecomListRequest.getRecomStatus(), mergeRecomListRequest.getUcDoctorId());
            return myHealthRecomList.stream().map(h -> {
                MergeRecomListResultVO mergeRecomListResultVO = new MergeRecomListResultVO();
                BeanUtil.copyProperties(h, mergeRecomListResultVO);
                mergeRecomListResultVO.setParentSn(h.getParentInstanceSn());
                if (mergeRecomListResultVO.getPatientProfileCommonVO() == null) {
                    mergeRecomListResultVO.setPatientProfileCommonVO(h.getPatientProfileCommonVO());
                }
                mergeRecomListResultVO.setSkuNameList(new HashSet<>(h.getProductNames()));
                mergeRecomListResultVO.setSingleHealthPrescriptionFlag(Boolean.TRUE);
                mergeRecomListResultVO.setExpire(h.getExpireStatus());
                mergeRecomListResultVO.setShowReapplyButton(1);
                mergeRecomListResultVO.setSendState(1);
                return mergeRecomListResultVO;
            }).collect(toList());
        }, rxQueryExecutor).exceptionally(ex -> {
            log.error("健康辅助方任务执行异常", ex);
            return Lists.newArrayList();
        });

        // 2. 合并结果
        return rxFuture.thenCombine(healthFuture, this::mergeResults)
                .exceptionally(ex -> {
                    log.error("结果合并异常", ex);
                    return Lists.newArrayList();
                })
                .join();
    }

    private List<MergeRecomListResultVO> mergeResults(List<MergeRecomListResultVO> rxList,
                                                      List<MergeRecomListResultVO> healthList) {
        //合并健康辅助方
        Set<String> recomParentSnSet = rxList.stream()
                .map(MergeRecomListResultVO::getParentSn)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        List<MergeRecomListResultVO> filteredHealthList = healthList.stream()
                .filter(vo -> !recomParentSnSet.contains(vo.getParentSn()))
                .collect(Collectors.toList());
        List<MergeRecomListResultVO> mergeList = new ArrayList<>();
        mergeList.addAll(rxList);
        mergeList.addAll(filteredHealthList);
        return mergeList;
    }

    private PageVO<MergeRecomListResultVO> requireRemindDeal(MergeRecomListRequest mergeRecomListRequest) {

//        //获取已购买列表
//        mergeRecomListRequest.setRecomStatus(1);
//        List<MergeRecomListResultVO> buyMergeList = getMergeRecomList(mergeRecomListRequest);
//
//        //获取失效列表
//        mergeRecomListRequest.setRecomStatus(2);
//        List<MergeRecomListResultVO> invalidMergeList = getMergeRecomList(mergeRecomListRequest);
//
//        //获取未购买列表
//        mergeRecomListRequest.setRecomStatus(0);
//        mergeRecomListRequest.setQueryAll(Boolean.TRUE);
//        List<MergeRecomListResultVO> noBuyMergeList = getMergeRecomList(mergeRecomListRequest);

        mergeRecomListRequest.setQueryAll(Boolean.TRUE);
        mergeRecomListRequest.setRecomStatus(null);
        List<MergeRecomListResultVO> allMergeList = getMergeRecomList(mergeRecomListRequest);

        List<MergeRecomListResultVO> vos = requireRemindDealList(mergeRecomListRequest, allMergeList);

        //3、续方列表排序
        List<MergeRecomListResultVO> sortVos = sortMergeRecomListResultVO(vos);
        List<MergeRecomListResultVO> page = sortVos.stream().skip((long) (mergeRecomListRequest.getPageNo() - 1) * mergeRecomListRequest.getPageSize()).limit(mergeRecomListRequest.getPageSize()).collect(toList());

        requireRemindPageDeal(page);

        if (CollectionUtil.isNotEmpty(mergeRecomListRequest.getPatientProfileIds())) {
            page = page.stream().filter(item ->mergeRecomListRequest.getPatientProfileIds().contains(item.getPatientProfileCommonVO().getPatientProfileId())).collect(toList());
        }

        return PageVO.newBuilder()
                .pageNo(mergeRecomListRequest.getPageNo())
                .pageSize(mergeRecomListRequest.getPageSize())
                .totalCount(sortVos.size())
                .result(page)
                .build();
    }

    private void requireRemindPageDeal(List<MergeRecomListResultVO> page) {
        PatientVO patientVO = patientFacadePlus.selectByUcUserId(UserUtil.getUserId());
        setPatientInfo(page, patientVO);
        List<String> newParentSns = page.stream().filter(m -> m.getStatus() == 2).map(MergeRecomListResultVO::getParentSn).collect(toList());

        //设置支付过期时间
        List<OrderPrescriptionInstanceVO> instanceVOS = orderRemotePlus.listOrderPrescriptionByInstanceSns(newParentSns);
        Map<String, OrderPrescriptionInstanceVO> instanceMap = instanceVOS.stream().collect(Collectors.toMap(OrderPrescriptionInstanceVO::getInstanceSn, v -> v,(k1, k2) -> k1));

        page.forEach(v -> {
            OrderPrescriptionInstanceVO orderPrescriptionInstanceVO = instanceMap.get(v.getParentSn());
            if (Objects.nonNull(orderPrescriptionInstanceVO)) {
                LocalDateTime createdAt = orderPrescriptionInstanceVO.getCreatedAt();
                //创建时间加一个小时为过期时间并转成Date
                Date expireDate = Date.from(createdAt.plusHours(1).atZone(ZoneId.systemDefault()).toInstant());
                v.setPayExpireTime(expireDate);
                v.setCombineOrderSn(orderPrescriptionInstanceVO.getCombineOrderSn());
            }
        });
    }

    private List<MergeRecomListResultVO> requireRemindDealList(MergeRecomListRequest mergeRecomListRequest, List<MergeRecomListResultVO> allMergeList) {
//        mergeRecomListRequest.setQueryAll(Boolean.TRUE);
//        mergeRecomListRequest.setRecomStatus(null);
//        List<MergeRecomListResultVO> allMergeList = getMergeRecomList(mergeRecomListRequest);
        //过滤掉parentSn为空的
        allMergeList = allMergeList.stream().filter(a -> a.getParentSn() != null).collect(toList());
        List<MergeRecomListResultVO> buyMergeList = allMergeList.stream().filter(a -> a.getStatus() == 1 || a.getStatus() == 3).collect(toList());
        List<MergeRecomListResultVO> invalidMergeList = allMergeList.stream().filter(a -> a.getStatus() == 0 && (a.getInvalid() == 1 || a.getExpire() == 1)).collect(toList());
        List<MergeRecomListResultVO> noBuyMergeList = allMergeList.stream().filter(a -> (a.getStatus() == 0 || a.getStatus() == 2) && a.getInvalid() == 0 && a.getExpire() == 0).collect(toList());

        List<MergeRecomListResultVO> mergeList = new ArrayList<>();
        mergeList.addAll(buyMergeList);
        mergeList.addAll(noBuyMergeList);
        mergeList.addAll(invalidMergeList);
        List<String> parentSnss = mergeList.stream().map(MergeRecomListResultVO::getParentSn).filter(ObjectUtil::isNotNull).collect(toList());
        Map<String, Boolean> checked = medicationRequireService.checkHasInProgressRequire(parentSnss);

        Set<String> mergeParentSns = mergeList.stream().map(MergeRecomListResultVO::getParentSn).collect(toSet());
        Set<String> noBuyParentSns = noBuyMergeList.stream().map(MergeRecomListResultVO::getParentSn).collect(toSet());
        Set<String> buyParentSns = buyMergeList.stream().map(MergeRecomListResultVO::getParentSn).collect(toSet());


        List<PrescriptionInstanceRelation> mergeInstanceRelations = prescriptionInstanceRelationService.listByParentSn(mergeParentSns);

        List<PrescriptionInstanceRelation> noBuyInstanceRelations = new ArrayList<>();
        List<PrescriptionInstanceRelation> buyInstanceRelations = new ArrayList<>();
        mergeInstanceRelations.forEach(m -> {
            if (noBuyParentSns.contains(m.getParentSn())) {
                noBuyInstanceRelations.add(m);
            }
            if (buyParentSns.contains(m.getParentSn())) {
                buyInstanceRelations.add(m);
            }
        });

        Map<String, PrescriptionInstanceRelation> noBuyInstanceRelationsMap = noBuyInstanceRelations.stream().collect(toMap(PrescriptionInstanceRelation::getParentSn, v -> v, (v1, v2) -> v2));

        List<MergeRecomListResultVO> vos = new ArrayList<>();

        List<MedicationRequire> medicationRequires = new ArrayList<>();
        if (CollUtil.isNotEmpty(parentSnss)) {
            medicationRequires = medicationRequireMapper.listMedicationRequireByParentInstanceSnList(Sets.newHashSet(parentSnss));
        }

        log.info("requireRemindDeal medicationRequires:{}", JSONObject.toJSONString(medicationRequires));

        //待处理续方
        List<MedicationRequire> waitRequires = medicationRequires.stream()
                .filter(v -> (MedicationRequireApplyStatusEnum.DEFAULT.getValue().equals(v.getApplyStatus()) && (MedicationRequireApplySubStatusEnum.MANUAL_WAIT.getValue().equals(v.getApplySubStatus()) || MedicationRequireApplySubStatusEnum.AUTO_FAIL_STOCK_NOT_ENOUGH.getValue().equals(v.getApplySubStatus()))))
                .collect(toList());

        //沟通中续方
        List<MedicationRequire> communicatingRequires = medicationRequires.stream()
                .filter(v -> (MedicationRequireApplySubStatusEnum.COMMUNICATING.getValue().equals(v.getApplySubStatus())))
                .collect(toList());

        //医生已开具处方的续方
        List<MedicationRequire> issuedRequires = medicationRequires.stream()
                .filter(v -> MedicationRequireApplySubStatusEnum.MANUAL_SUCCESS.getValue().equals(v.getApplySubStatus()) || MedicationRequireApplySubStatusEnum.AUTO_SUCCESS.getValue().equals(v.getApplySubStatus()))
                .collect(toList());

        waitRequires.forEach(require -> {
            buyMergeList.stream()
                    .filter(v -> v.getParentSn().equals(require.getParentInstanceSn()))
                    .findFirst()
                    .ifPresent(v -> {
                        v.setRequireId(require.getId());
                        v.setOriginalPrescriptionFlag(Boolean.FALSE);
                        v.setOriginInstanceSn(require.getParentInstanceSn());
                        v.setApplySubStatus(require.getApplySubStatus());
                        v.setReminderCode(RequireReminderEnum.REQUIRE_APPLY_SUBMIT.getCode());
                        v.setShowButtons(Lists.newArrayList());
                        v.setMedicationRequireCreateAt(require.getCreatedAt());
                        vos.add(v);
                    });
        });

        communicatingRequires.forEach(require -> {
            buyMergeList.stream()
                    .filter(v -> v.getParentSn().equals(require.getParentInstanceSn()))
                    .findFirst()
                    .ifPresent(v -> {
                        v.setRequireId(require.getId());
                        v.setOriginalPrescriptionFlag(Boolean.FALSE);
                        v.setOriginInstanceSn(require.getParentInstanceSn());
                        v.setApplySubStatus(require.getApplySubStatus());
                        v.setReminderCode(RequireReminderEnum.DOCTOR_COMMUNICATING.getCode());
                        v.setShowButtons(Lists.newArrayList());
                        v.setMedicationRequireCreateAt(require.getCreatedAt());
                        vos.add(v);
                    });
        });
        //查询未发送且超时的处方是否续方
        Set<String> sendFailParentSns = mergeInstanceRelations.stream().filter(i -> i.getSendState() == 0 && i.getCreatedAt().isBefore(LocalDateTime.now().plusHours(-1))).map(PrescriptionInstanceRelation::getParentSn).collect(Collectors.toSet());
        List<MedicationRequire> sendFailRequires = medicationRequireDao.listMedicationRequireByParentInstanceSnList(sendFailParentSns);
        Map<String, MedicationRequire> sendFailRequiresMap = sendFailRequires.stream().collect(toMap(MedicationRequire::getParentInstanceSn, v -> v, (v1, v2) -> v2));

        issuedRequires.forEach(require -> {
            noBuyMergeList.stream()
                    .filter(v -> v.getParentSn().equals(require.getNewParentInstanceSn()))
                    .findFirst()
                    .ifPresent(v -> {
                        v.setRequireId(require.getId());
                        v.setOriginInstanceSn(require.getParentInstanceSn());
                        v.setApplySubStatus(require.getApplySubStatus());
                        v.setMedicationRequireCreateAt(require.getCreatedAt());
                        PrescriptionInstanceRelation prescriptionInstanceRelation = noBuyInstanceRelationsMap.get(v.getParentSn());
                        if (prescriptionInstanceRelation.getSendState() == 1) {
                            v.setOriginalPrescriptionFlag(Boolean.TRUE);
                            //已发送
                            v.setReminderCode((Objects.nonNull(v.getSingleHealthPrescriptionFlag()) && v.getSingleHealthPrescriptionFlag()) ? RequireReminderEnum.HEALTH_PRESCRIPTION_ISSUED.getCode() : RequireReminderEnum.PRESCRIPTION_ISSUED.getCode());
                            v.setShowButtons(Lists.newArrayList(PatientMyRecomButtonsEnum.BUY_NOW.getCode()));
                            vos.add(v);
                        } else {
                            v.setOriginalPrescriptionFlag(Boolean.FALSE);
                            //未发送
                            v.setReminderCode(RequireReminderEnum.REQUIRE_APPLY_SUBMIT.getCode());
                            List<Integer> buttons = Lists.newArrayList();
                            if (sendFailParentSns.contains(v.getParentSn())){
                                buttons.add(PatientMyRecomButtonsEnum.APPLY_AGAIN.getCode());
                            }
                            v.setShowButtons(buttons);
                            if (Objects.isNull(sendFailRequiresMap.get(v.getParentSn()))) {
                                vos.add(v);
                            }
                        }
                    });
        });

        //处理用药周期，中药用药周期，健康用品用药周期，首次签收为健康用品的用药周期
        dealMedicationCycle(mergeRecomListRequest, mergeInstanceRelations, buyMergeList, checked, vos, medicationRequires);
        vos.forEach(v -> {
            //续方提醒列表数据标识
            v.setRequireReminderListFlag(1);
        });
        return vos;
    }

    /**
     * 续方提醒列表排序
     *
     * @author liuqiuyi
     * @date 2025/9/9 17:43
     */
    private List<MergeRecomListResultVO> sortMergeRecomListResultVO(List<MergeRecomListResultVO> vos) {
        // 存在续方申请时间
        List<MergeRecomListResultVO> hasMedicationRequireCreateAtList = Lists.newArrayList();
        // 存在用药周期时间
        List<MergeRecomListResultVO> hasMedicationEndTimeList = Lists.newArrayList();
        // 存在开方时间
        List<MergeRecomListResultVO> hasRecommendTimeList = Lists.newArrayList();

        vos.forEach(mergeRecomListResultVO -> {
            if (Objects.nonNull(mergeRecomListResultVO.getMedicationRequireCreateAt())) {
                hasMedicationRequireCreateAtList.add(mergeRecomListResultVO);
            } else if (Objects.nonNull(mergeRecomListResultVO.getMedicationEndTime())) {
                hasMedicationEndTimeList.add(mergeRecomListResultVO);
            } else if (Objects.nonNull(mergeRecomListResultVO.getCreatedAt())) {
                hasRecommendTimeList.add(mergeRecomListResultVO);
            }
        });
        // 先按照申请时间倒序，在按照用药周期剩余时间倒序，用药周期相同按照开方时间倒序，没有用药周期，按照开方时间倒序
        hasMedicationRequireCreateAtList.sort(Comparator.comparing(MergeRecomListResultVO::getMedicationRequireCreateAt).reversed());
        hasMedicationEndTimeList.sort(Comparator.comparing(MergeRecomListResultVO::getMedicationEndTime).thenComparing(MergeRecomListResultVO::getCreatedAt).reversed());
        hasRecommendTimeList.sort(Comparator.comparing(MergeRecomListResultVO::getCreatedAt).reversed());
        // 整合返回
        hasMedicationRequireCreateAtList.addAll(hasMedicationEndTimeList);
        hasMedicationRequireCreateAtList.addAll(hasRecommendTimeList);
        return hasMedicationRequireCreateAtList;
    }


    private void dealMedicationCycle(MergeRecomListRequest mergeRecomListRequest,
                                     List<PrescriptionInstanceRelation> mergeInstanceRelations,
                                     List<MergeRecomListResultVO> buyMergeList,
                                     Map<String, Boolean> checked,
                                     List<MergeRecomListResultVO> vos,
                                     List<MedicationRequire> medicationRequires) {
        Set<String> hadRequiresParentSns = medicationRequires.stream().map(MedicationRequire::getParentInstanceSn).collect(toSet());
        //小于等于3天，结束后七天的用药周期列表
        List<RequireMedicationCycleDTO> medicationCyclePlans = medicationCyclePlanService.getRequireMedicationCyclePlan(mergeRecomListRequest.getUcPatientId(), mergeRecomListRequest.getUcDoctorId());
        Map<String, RequireMedicationCycleDTO> medicationCycleDTOMap = medicationCyclePlans.stream().collect(toMap(RequireMedicationCycleDTO::getParentSn, v -> v, (k1, k2) -> k1));
        //联合处方且用药周期在期限内
        Set<String> parentSns = medicationCyclePlans.stream().map(RequireMedicationCycleDTO::getParentSn).collect(toSet());
        /*==================联合处方包含健康用品，如果健康用品先签收，则立即展示在列表中==================*/
        Map<String, List<PrescriptionInstanceRelation>> allMergeInstanceRelationsMap = mergeInstanceRelations.stream().collect(groupingBy(PrescriptionInstanceRelation::getParentSn));
        List<PrescriptionInstanceRelation> mixedHealthRelations = allMergeInstanceRelationsMap.values().stream()
                .filter(relations -> {
                    // 条件1: 分组必须包含健康用品
                    boolean hasHealthAid = relations.stream()
                            .anyMatch(relation ->
                                    com.drstrong.health.common.enums.PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue().equals(relation.getInstanceType())
                            );

                    // 条件2: 分组不能只包含健康用品（即必须包含其他类型）
                    boolean notOnlyHealth = !containsOnlyHealthAid(relations);

                    return hasHealthAid && notOnlyHealth;
                })
                .flatMap(List::stream)
                .collect(Collectors.toList());
        List<String> containHealthParentSns = mixedHealthRelations.stream().filter(m -> Objects.equals(m.getBuyState(), 2) && Objects.equals(m.getInstanceType(), com.drstrong.health.common.enums.PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())).map(PrescriptionInstanceRelation::getParentSn).collect(toList());
        List<PrescriptionInstanceRelation> containHealthInstanceRelations = mixedHealthRelations.stream().filter(m -> containHealthParentSns.contains(m.getParentSn())).collect(toList());
        List<String> containHealthSerialNumbers = containHealthInstanceRelations.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(toList());
        List<OrderReceiptedVO> containHealthReceipteds = orderRemoteService.listReceiptedByInstanceSns(containHealthSerialNumbers);
        Map<String, String> containHealthSerialNumberToParentSnMap = containHealthInstanceRelations.stream().collect(toMap(PrescriptionInstanceRelation::getInstanceSn, PrescriptionInstanceRelation::getParentSn, (k1, k2) -> k1));
        containHealthReceipteds.forEach(v -> {
            v.setParentInstanceSn(containHealthSerialNumberToParentSnMap.get(v.getInstanceSn()));
        });
        Map<String, List<OrderReceiptedVO>> containHealthReceiptedMap = containHealthReceipteds.stream().collect(groupingBy(OrderReceiptedVO::getParentInstanceSn));
        Map<String, OrderReceiptedVO> containHealthReceiptedVOMap = dealContainHealthReceiverTime(containHealthReceiptedMap);
        Set<String> containHealthAdvanceParentSns = containHealthReceiptedVOMap.keySet();

        //过滤掉健康用品的首先签收的
        parentSns.remove(containHealthAdvanceParentSns);

        /*==================单中药，实时查询用药周期==================*/
        Set<String> singleChineseParentSns = new HashSet<>();
        List<PrescriptionInstanceRelation> singleChineseInstances = mergeInstanceRelations.stream()
                .filter(m -> Objects.equals(m.getBuyState(), 2))
                .filter(m -> Objects.equals(m.getInstanceType(), 2) && Objects.equals(m.getInstanceBusinessType(), 0))
                .collect(toList());
        //父转子map
        Map<String, String> singleParentToSerialNumberMap = singleChineseInstances.stream().collect(toMap(PrescriptionInstanceRelation::getParentSn, PrescriptionInstanceRelation::getInstanceSn, (v1, v2) -> v1));
        Map<String, List<PrescriptionInstanceRelation>> singleChineseParentMap = singleChineseInstances.stream().collect(groupingBy(PrescriptionInstanceRelation::getParentSn));
        List<String> chineseInstanceSns = singleChineseInstances.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(toList());
        List<OrderReceiptedVO> singleChineseReceiptedVO = orderRemoteService.listReceiptedByInstanceSns(chineseInstanceSns);
        List<String> singleChineseReceiptedSerialNumbers = singleChineseReceiptedVO.stream().map(OrderReceiptedVO::getInstanceSn).collect(toList());
        Map<String, OrderReceiptedVO> singleChineseSerialNumberToReceiptMap = singleChineseReceiptedVO.stream().collect(toMap(OrderReceiptedVO::getInstanceSn, v -> v, (v1, v2) -> v1));

        singleChineseParentMap.forEach((k, v) -> {
            Set<String> sns = v.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(toSet());
            singleChineseReceiptedVO.forEach(s -> {
                if (sns.contains(s.getInstanceSn())) {
                    singleChineseParentSns.add(k);
                }
            });
        });
        //获取中药贴数
        List<MedicationRecom> singleChineseMedicationRecomList = medicationRecomService.getOnlinePresInfoBySerialNumberList(new HashSet<>(singleChineseReceiptedSerialNumbers));
        Map<String, MedicationRecom> serialNumberToRecomMap = singleChineseMedicationRecomList.stream().collect(toMap(MedicationRecom::getSerialNumber, v -> v, (v1, v2) -> v1));

        /*=================单健康用品，无用药周期，按照签收时间，签收后立即展示在列表中，一直展示==================*/
        Map<String, List<PrescriptionInstanceRelation>> mergeInstanceRelationsMap = mergeInstanceRelations.stream().filter(m -> Objects.equals(m.getBuyState(), 2)).collect(groupingBy(PrescriptionInstanceRelation::getParentSn));
        List<PrescriptionInstanceRelation> healthAidInstances = new ArrayList<>();
        mergeInstanceRelationsMap.forEach((k, v) -> {
            if (containsOnlyHealthAid(v)){
                healthAidInstances.addAll(v);
            }
        });
        Map<String, String> singleHealthSerialNumberToParentSnMap = healthAidInstances.stream().collect(toMap(PrescriptionInstanceRelation::getInstanceSn, PrescriptionInstanceRelation::getParentSn, (v1, v2) -> v1));
        //单健康用品已购买
        List<String> instanceSns = healthAidInstances.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(toList());
        //已签收的子处方
        List<OrderReceiptedVO> orderReceiptedVOs = orderRemoteService.listReceiptedByInstanceSns(instanceSns);
        orderReceiptedVOs.forEach(o -> {
            o.setParentInstanceSn(singleHealthSerialNumberToParentSnMap.get(o.getInstanceSn()));
        });
        Map<String, OrderReceiptedVO> orderReceiptedVOMap = orderReceiptedVOs.stream().collect(toMap(OrderReceiptedVO::getParentInstanceSn, v -> v, (v1, v2) -> v2));
        Set<String> singleHealthPatentSns = orderReceiptedVOMap.keySet();

        //过滤掉已经续方的
        parentSns.removeAll(hadRequiresParentSns);
        singleChineseParentSns.removeAll(hadRequiresParentSns);
        singleHealthPatentSns.removeAll(hadRequiresParentSns);
        containHealthAdvanceParentSns.removeAll(hadRequiresParentSns);

        buyMergeList.forEach(v -> {
            if (parentSns.contains(v.getParentSn())) {
                //如果周期结束时间大于当前时间 展示药品即将服完，请及时续方
                //如果周期结束时间小于当前时间 显示药品已服完，请及时续方
                Date medicationEndTime = medicationCycleDTOMap.get(v.getParentSn()).getMedicationEndTime();
                DateTime endTime = cn.hutool.core.date.DateUtil.beginOfDay(medicationEndTime);
                DateTime nowTime = cn.hutool.core.date.DateUtil.beginOfDay(new Date());
                if (endTime.isAfter(nowTime)) {
                    v.setReminderCode(RequireReminderEnum.MEDICINE_SOON_TO_EXPIRE.getCode());
                } else {
                    v.setReminderCode(RequireReminderEnum.REQUIRE_REMINDER.getCode());
                }
                v.setMedicationEndTime(medicationEndTime);
                v.setOriginalPrescriptionFlag(Boolean.TRUE);
                v.setShowButtons(Lists.newArrayList());
                if (!checked.get(v.getParentSn())) {
                    //续方终态检查
                    v.setShowButtons(Lists.newArrayList(PatientMyRecomButtonsEnum.APPLY_AGAIN.getCode()));
                }
                vos.add(v);
            }
            //单中药在medication_cycle_plan表中无数据，需要实时查询
            if (singleChineseParentSns.contains(v.getParentSn())){
                //中药签收时间+贴数要在-7天到3天之内
                String serialNumber = singleParentToSerialNumberMap.get(v.getParentSn());
                OrderReceiptedVO receiptedVO = singleChineseSerialNumberToReceiptMap.get(serialNumber);
                Date receiverTime = receiptedVO.getReceiverTime();
                MedicationRecom medicationRecom = serialNumberToRecomMap.get(serialNumber);
                if (Objects.isNull(medicationRecom)) {
                    log.warn("单中药续方提醒处方为空,serialNumber:{}", serialNumber);
                    return;
                }
                Date medicationEndTime = cn.hutool.core.date.DateUtil.offsetDay(receiverTime, medicationRecom.getPostsNum());
                //如果用药周期结束时间减当前时间大于-7显示显示药品已服完，请及时续方
                //如果用药周期结束时间减当前时间小于3展示药品即将服完，请及时续方
                Date currentTime = new Date();
                long diffMillis = medicationEndTime.getTime() - currentTime.getTime();
                long diffDays = diffMillis / (24 * 60 * 60 * 1000);
                if (diffDays >= -7 && diffDays < 0) {
                    v.setReminderCode(RequireReminderEnum.REQUIRE_REMINDER.getCode());
                }
                if (diffDays >= 0 && diffDays < 3) {
                    v.setReminderCode(RequireReminderEnum.MEDICINE_SOON_TO_EXPIRE.getCode());
                }
                v.setMedicationEndTime(medicationEndTime);
                v.setOriginalPrescriptionFlag(Boolean.TRUE);
                v.setShowButtons(Lists.newArrayList());
                if (!checked.get(v.getParentSn())) {
                    //续方终态检查
                    v.setShowButtons(Lists.newArrayList(PatientMyRecomButtonsEnum.APPLY_AGAIN.getCode()));
                }
                vos.add(v);
            }
            //单健康用品已签收立即展示在列表中
            if (singleHealthPatentSns.contains(v.getParentSn())) {
                v.setReminderCode(RequireReminderEnum.REQUIRE_REMINDER.getCode());
                v.setReminderMsg("");
                v.setOriginalPrescriptionFlag(Boolean.TRUE);
                v.setShowButtons(Lists.newArrayList());
                if (!checked.get(v.getParentSn())) {
                    //续方终态检查
                    v.setShowButtons(Lists.newArrayList(PatientMyRecomButtonsEnum.APPLY_AGAIN.getCode()));
                }
                vos.add(v);
            }
            //联合处方包含健康用品且健康用品首先签收的
            if (containHealthAdvanceParentSns.contains(v.getParentSn())) {
                v.setReminderCode(RequireReminderEnum.REQUIRE_REMINDER.getCode());
                v.setReminderMsg("");
                v.setOriginalPrescriptionFlag(Boolean.TRUE);
                v.setShowButtons(Lists.newArrayList());
                if (!checked.get(v.getParentSn())) {
                    //续方终态检查
                    v.setShowButtons(Lists.newArrayList(PatientMyRecomButtonsEnum.APPLY_AGAIN.getCode()));
                }
                vos.add(v);
            }
        });
    }

    private Map<String, OrderReceiptedVO> dealContainHealthReceiverTime(Map<String, List<OrderReceiptedVO>> containHealthReceiptedMap) {
        Map<String, OrderReceiptedVO> containHealthReceiptedVOMap = new HashMap<>();
        for (Map.Entry<String, List<OrderReceiptedVO>> entry : containHealthReceiptedMap.entrySet()) {
            String parentSn = entry.getKey();
            List<OrderReceiptedVO> voList = entry.getValue();

            // 分组：H开头 vs 非H开头
            List<OrderReceiptedVO> hList = new ArrayList<>();
            List<OrderReceiptedVO> otherList = new ArrayList<>();

            for (OrderReceiptedVO vo : voList) {
                if (vo.getInstanceSn() != null && vo.getInstanceSn().startsWith("H")) {
                    hList.add(vo);
                } else {
                    otherList.add(vo);
                }
            }

            // 仅当两组均非空时比较
            if (!hList.isEmpty() && !otherList.isEmpty()) {
                // 获取H开头的最早收货时间
                Date minHTime = hList.stream()
                        .map(OrderReceiptedVO::getReceiverTime)
                        .filter(Objects::nonNull)
                        .min(Date::compareTo)
                        .orElse(null);

                // 获取非H开头的最早收货时间
                Date minOtherTime = otherList.stream()
                        .map(OrderReceiptedVO::getReceiverTime)
                        .filter(Objects::nonNull)
                        .min(Date::compareTo)
                        .orElse(null);

                // 时间有效性检查与比较
                if (minHTime != null && minOtherTime != null && minHTime.before(minOtherTime)) {
                    containHealthReceiptedVOMap.put(parentSn, hList.stream().min(Comparator.comparing(OrderReceiptedVO::getReceiverTime)).get());
                }
            }

            if (!hList.isEmpty() && otherList.isEmpty()) {
                containHealthReceiptedVOMap.put(parentSn, hList.stream().min(Comparator.comparing(OrderReceiptedVO::getReceiverTime)).get());
            }
        }
        return containHealthReceiptedVOMap;
    }

    public Boolean containsOnlyHealthAid(List<PrescriptionInstanceRelation> prescriptionInstanceRelations) {

        if (CollUtil.isEmpty(prescriptionInstanceRelations)) {
            return false;
        }

        return prescriptionInstanceRelations.isEmpty() ||
                prescriptionInstanceRelations.stream()
                        .filter(Objects::nonNull)
                        .allMatch(relation ->
                                com.drstrong.health.common.enums.PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue().equals(relation.getInstanceType())
                        );
    }

    private void setPatientInfo(List<MergeRecomListResultVO> page, PatientVO patientVO) {
        List<String> otherSn = new ArrayList<>();
        List<String> healthSn = new ArrayList<>();
        page.forEach(p->{
            if (Objects.equals(p.getSingleHealthPrescriptionFlag(), Boolean.TRUE)){
                healthSn.add(p.getSerialNumber());
            }else {
                otherSn.add(p.getSerialNumber());
            }
        });
        //获取处方上的患者信息
        Map<String, DrMedicationRecomInfo> recomInfoMap = new HashMap<>();
        Map<String, DrHealthPrescription> healthInfoMap = new HashMap<>();

        if (CollUtil.isNotEmpty(otherSn)) {
            List<MedicationRecom> medicationRecomInfos = medicationRecomService.getBySerialNumbers(new HashSet<>(otherSn));
            Map<Long, String> idToSerialNumber = medicationRecomInfos.stream().collect(toMap(MedicationRecom::getId, MedicationRecom::getSerialNumber, (k1, k2) -> k1));
            Set<Long> ids = medicationRecomInfos.stream().map(MedicationRecom::getId).collect(toSet());
            List<DrMedicationRecomInfo> recomInfoByRecomIds = medicationRecomInfoDao.getRecomInfoByRecomIds(ids);
            recomInfoByRecomIds.forEach(v -> {
                recomInfoMap.put(idToSerialNumber.get(v.getRecommendId()), v);
            });
        }

        if (CollUtil.isNotEmpty(healthSn)){
            List<DrHealthPrescription> healthPrescriptionInfos = healthPrescriptionService.getBySerialNumbers(new HashSet<>(healthSn));
            healthInfoMap = healthPrescriptionInfos.stream().collect(toMap(DrHealthPrescription::getSerialNumber, v -> v, (k1, k2) -> k1));
        }

        Map<String, DrHealthPrescription> finalHealthInfoMap = healthInfoMap;
        page.forEach(v -> {
            if (Objects.nonNull(recomInfoMap.get(v.getSerialNumber()))){
                v.setPatientName(recomInfoMap.get(v.getSerialNumber()).getPatientName());
                v.setPatientId(recomInfoMap.get(v.getSerialNumber()).getPatientId());
                v.setPatientAge(recomInfoMap.get(v.getSerialNumber()).getPatientAge());
                v.setPatientGender(recomInfoMap.get(v.getSerialNumber()).getPatientGender());
            }else if (Objects.nonNull(finalHealthInfoMap.get(v.getSerialNumber()))){
                v.setPatientId(finalHealthInfoMap.get(v.getSerialNumber()).getPatientId());
                v.setPatientName(finalHealthInfoMap.get(v.getSerialNumber()).getPatientName());
                v.setPatientAge(finalHealthInfoMap.get(v.getSerialNumber()).getPatientAge());
                v.setPatientGender(finalHealthInfoMap.get(v.getSerialNumber()).getPatientGender());
            }
            v.setPatientHeadUrl(patientVO.getHeadUrl());
        });
    }

    private void myRecomPageDeal(List<MergeRecomListResultVO> mergeList) {
        Long ucPatientId = UserUtil.getUserId();
        Result<PatientVO> patientVOResult = patientFacade.selectByUcUserId(ucPatientId);
        PatientVO patientVO = Optional.ofNullable(patientVOResult).map(Result::getData).orElseThrow(() -> new BusinessException(ExceptionCodes.FAILED, "患者不存在"));
        mergeList.sort(Comparator.comparing(MergeRecomListResultVO::getCreatedAt).reversed());
        List<String> parentSn = mergeList.stream().map(MergeRecomListResultVO::getParentSn).collect(toList());
        List<OrderPrescriptionInstanceVO> instanceVOS = orderRemotePlus.listOrderPrescriptionByInstanceSns(parentSn);
        Map<String, OrderPrescriptionInstanceVO> instanceMap = instanceVOS.stream().collect(Collectors.toMap(OrderPrescriptionInstanceVO::getInstanceSn, v -> v,(k1, k2) -> k1));
        //按钮展示逻辑
        //分页
        List<Long> doctorIds = mergeList.stream().map(MergeRecomListResultVO::getDoctorId).collect(toList());
        List<DoctorVO> doctorVOS = doctorFacadePlus.selectByDoctorIdList(doctorIds);
        Map<Long, Long> doctorMap = doctorVOS.stream().collect(toMap(DoctorVO::getId, DoctorVO::getUcUserId, (k1, k2) -> k1));
        List<Long> ucDoctorIds = doctorVOS.stream().map(DoctorVO::getUcUserId).collect(toList());
        //续方终态检查
        Map<String, Boolean> checked = medicationRequireService.checkHasInProgressRequire(parentSn);
        Map<Long, Boolean> noPayRecomCheckMap = checkHasNoPayRecom(ucPatientId, ucDoctorIds);
        mergeList.forEach(m -> {
            Set<Integer> buttons = new HashSet<>();
            if (Objects.nonNull(m.getShowReapplyButton()) && m.getShowReapplyButton() == 1 && (Objects.nonNull(m.getUnionPrescriptionInnerType()) && m.getUnionPrescriptionInnerType() == 1) && m.getStatus() != 2) {
                if (!checked.get(m.getParentSn())) {
                    buttons.add(PatientMyRecomButtonsEnum.APPLY_AGAIN.getCode());
                }
            }
            if (Objects.nonNull(m.getInvalid()) && m.getInvalid() != 1) {
                if (Objects.nonNull(m.getWhetherShow()) && m.getWhetherShow()) {
                    buttons.add(PatientMyRecomButtonsEnum.RENEWAL_APPLY_RECORD.getCode());
                }
                if (Objects.nonNull(m.getExpire()) && m.getExpire() == 0) {
                    if (Objects.nonNull(m.getStatus()) && m.getStatus() == 0) {
                        buttons.add(PatientMyRecomButtonsEnum.BUY_NOW.getCode());
                        buttons.remove(PatientMyRecomButtonsEnum.APPLY_AGAIN.getCode());
                        buttons.remove(PatientMyRecomButtonsEnum.RENEWAL_APPLY_RECORD.getCode());
                    }
                    if (Objects.nonNull(m.getStatus()) && m.getStatus() == 2) {
                        buttons.add(PatientMyRecomButtonsEnum.GO_TO_PAY.getCode());
                        OrderPrescriptionInstanceVO orderPrescriptionInstanceVO = instanceMap.get(m.getParentSn());
                        if (Objects.nonNull(orderPrescriptionInstanceVO)) {
                            LocalDateTime createdAt = orderPrescriptionInstanceVO.getCreatedAt();
                            //创建时间加一个小时为过期时间并转成Date
                            Date expireDate = Date.from(createdAt.plusHours(1).atZone(ZoneId.systemDefault()).toInstant());
                            m.setPayExpireTime(expireDate);
                            m.setCombineOrderSn(orderPrescriptionInstanceVO.getCombineOrderSn());
                        }
                    }
                }

            }
            //未购买过期不展示申请续方按钮
            if ((Objects.nonNull(m.getExpire()) && m.getExpire() == 1) && (Objects.nonNull(m.getStatus()) && m.getStatus() == 0)) {
                buttons.remove(PatientMyRecomButtonsEnum.APPLY_AGAIN.getCode());
            }
            //已作废处方不展示按钮
            if ((Objects.nonNull(m.getInvalid()) && m.getInvalid() == 1)) {
                buttons.clear();
            }
            m.setShowButtons(new ArrayList<>(buttons));
            m.setHasUnPay(noPayRecomCheckMap.get(doctorMap.get(m.getDoctorId())));
        });
        setPatientInfo(mergeList, patientVO);
    }

    private List<MergeRecomListResultVO> myRecomListDeal(MergeRecomListRequest mergeRecomListRequest, List<MergeRecomListResultVO> mergeList) {
        Result<PatientVO> patientVOResult = patientFacade.selectByUcUserId(mergeRecomListRequest.getUcPatientId());
        PatientVO patientVO = Optional.ofNullable(patientVOResult).map(Result::getData).orElseThrow(() -> new BusinessException(ExceptionCodes.FAILED, "患者不存在"));
        mergeList.sort(Comparator.comparing(MergeRecomListResultVO::getCreatedAt).reversed());
        List<String> parentSn = mergeList.stream().map(MergeRecomListResultVO::getParentSn).collect(toList());
        List<OrderPrescriptionInstanceVO> instanceVOS = orderRemotePlus.listOrderPrescriptionByInstanceSns(parentSn);
        Map<String, OrderPrescriptionInstanceVO> instanceMap = instanceVOS.stream().collect(Collectors.toMap(OrderPrescriptionInstanceVO::getInstanceSn, v -> v,(k1, k2) -> k1));
        //按钮展示逻辑
        //分页
        List<MergeRecomListResultVO> page = mergeList.stream().skip((long) (mergeRecomListRequest.getPageNo() - 1) * mergeRecomListRequest.getPageSize()).limit(mergeRecomListRequest.getPageSize()).collect(toList());
        List<Long> doctorIds = page.stream().map(MergeRecomListResultVO::getDoctorId).collect(toList());
        List<DoctorVO> doctorVOS = doctorFacadePlus.selectByDoctorIdList(doctorIds);
        Map<Long, Long> doctorMap = doctorVOS.stream().collect(toMap(DoctorVO::getId, DoctorVO::getUcUserId, (k1, k2) -> k1));
        List<Long> ucDoctorIds = doctorVOS.stream().map(DoctorVO::getUcUserId).collect(toList());
        //续方终态检查
        Map<String, Boolean> checked = medicationRequireService.checkHasInProgressRequire(parentSn);
        Map<Long, Boolean> noPayRecomCheckMap = checkHasNoPayRecom(mergeRecomListRequest.getUcPatientId(), ucDoctorIds);
        page.forEach(m -> {
            Set<Integer> buttons = new HashSet<>();
            if (Objects.nonNull(m.getShowReapplyButton()) && m.getShowReapplyButton() == 1 && (Objects.nonNull(m.getUnionPrescriptionInnerType()) && m.getUnionPrescriptionInnerType() == 1) && m.getStatus() != 2) {
                if (!checked.get(m.getParentSn())) {
                    buttons.add(PatientMyRecomButtonsEnum.APPLY_AGAIN.getCode());
                }
            }
            if (Objects.nonNull(m.getInvalid()) && m.getInvalid() != 1) {
                if (Objects.nonNull(m.getWhetherShow()) && m.getWhetherShow()) {
                    buttons.add(PatientMyRecomButtonsEnum.RENEWAL_APPLY_RECORD.getCode());
                }
                if (Objects.nonNull(m.getExpire()) && m.getExpire() == 0) {
                    if (Objects.nonNull(m.getStatus()) && m.getStatus() == 0) {
                        buttons.add(PatientMyRecomButtonsEnum.BUY_NOW.getCode());
                        buttons.remove(PatientMyRecomButtonsEnum.APPLY_AGAIN.getCode());
                        buttons.remove(PatientMyRecomButtonsEnum.RENEWAL_APPLY_RECORD.getCode());
                    }
                    if (Objects.nonNull(m.getStatus()) && m.getStatus() == 2) {
                        buttons.add(PatientMyRecomButtonsEnum.GO_TO_PAY.getCode());
                        OrderPrescriptionInstanceVO orderPrescriptionInstanceVO = instanceMap.get(m.getParentSn());
                        if (Objects.nonNull(orderPrescriptionInstanceVO)) {
                            LocalDateTime createdAt = orderPrescriptionInstanceVO.getCreatedAt();
                            //创建时间加一个小时为过期时间并转成Date
                            Date expireDate = Date.from(createdAt.plusHours(1).atZone(ZoneId.systemDefault()).toInstant());
                            m.setPayExpireTime(expireDate);
                            m.setCombineOrderSn(orderPrescriptionInstanceVO.getCombineOrderSn());
                        }
                    }
                }

            }
            //已作废处方不展示按钮
            if (Objects.nonNull(m.getInvalid()) && m.getInvalid() == 1) {
                buttons.clear();
            }
            m.setShowButtons(new ArrayList<>(buttons));
            m.setHasUnPay(noPayRecomCheckMap.get(doctorMap.get(m.getDoctorId())));
        });
        setPatientInfo(page, patientVO);
        return page;
    }

    /**
     * 问诊列表查询处方信息
     *
     * @param listRecommendByParamDTO
     * @author liuqiuyi
     * @date 2025/8/21 20:17
     */
    @Override
    public List<QueryEffectiveRecommendVO> queryRecommendByIds(ListRecommendByParamDTO listRecommendByParamDTO) {
        log.info("根据条件查询处方基本信息的参数为：{}", JSONUtil.toJsonStr(listRecommendByParamDTO));
        // 1.查询有效的未购处方
        List<QueryEffectiveRecommendVO> medicationRecomVOList = prescriptionRecommendService.queryRecommendBaseInfoByParentSn(listRecommendByParamDTO);
        // 2.查询已购处方，可以直接从关联表中获取
        List<PrescriptionInstanceRelation> prescriptionInstanceRelations = prescriptionInstanceRelationService.lambdaQuery()
                .eq(PrescriptionInstanceRelation::getDelFlag, com.drstrong.health.common.enums.DelFlagEnum.NO.getValue())
                .in(CollectionUtil.isNotEmpty(listRecommendByParamDTO.getUcDoctorIds()), PrescriptionInstanceRelation::getUcDoctorId, listRecommendByParamDTO.getUcDoctorIds())
                .in(CollectionUtil.isNotEmpty(listRecommendByParamDTO.getUcPatientIds()), PrescriptionInstanceRelation::getUcPatientId, listRecommendByParamDTO.getUcPatientIds())
                .eq(PrescriptionInstanceRelation::getBuyState, 2)
                .ne(PrescriptionInstanceRelation::getParentSn, "")
                .ge(StrUtil.isNotBlank(listRecommendByParamDTO.getCreateAtStart()), PrescriptionInstanceRelation::getCreatedAt, listRecommendByParamDTO.getCreateAtStart())
                .le(StrUtil.isNotBlank(listRecommendByParamDTO.getCreateAtEnd()), PrescriptionInstanceRelation::getCreatedAt, listRecommendByParamDTO.getCreateAtEnd())
                .orderByDesc(PrescriptionInstanceRelation::getId)
                .list();

        List<QueryEffectiveRecommendVO> queryEffectiveNoPayVOList = prescriptionInstanceRelations.stream().map(prescriptionInstanceRelation -> QueryEffectiveRecommendVO.builder()
                .parentSn(prescriptionInstanceRelation.getParentSn())
                .serialNumber(prescriptionInstanceRelation.getInstanceSn())
                .ucDoctorId(prescriptionInstanceRelation.getUcDoctorId())
                .ucPatientId(prescriptionInstanceRelation.getUcPatientId())
                .createdAt(DateUtils.localDateTimeToDate(prescriptionInstanceRelation.getCreatedAt()))
                .recomType(prescriptionInstanceRelation.getInstanceType())
                .status(com.drstrong.health.common.enums.PrescriptionStatusEnum.ALL_BUY.getCode())
                .build()).collect(toList());

        queryEffectiveNoPayVOList.addAll(medicationRecomVOList);
        return queryEffectiveNoPayVOList;
    }

    @Override
    public Map<Long, Boolean> checkHasNoPayRecom(Long ucPatientId, List<Long> ucDoctorIdList) {
        log.info("开始检查联合处方是否存在未购处方, ucPatientId:{},ucDoctorIds:{}", ucPatientId, ucDoctorIdList);
        if (ucDoctorIdList.isEmpty() || ucPatientId == null) {
            return Maps.newHashMap();
        }
        Map<Long, Boolean> checked = Maps.newHashMap();
        ucDoctorIdList.forEach(ucDoctorId -> checked.put(ucDoctorId, false));
        //过期和失效的不算要从子处方中获取
        LambdaQueryWrapper<PrescriptionInstanceRelation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PrescriptionInstanceRelation::getUcPatientId, ucPatientId)
                .in(PrescriptionInstanceRelation::getBuyState, InstanceBuyStateEnum.UN_PURCHASED.getValue(), InstanceBuyStateEnum.HAS_ORDER_NO_PAY.getValue())
                .in(PrescriptionInstanceRelation::getUcDoctorId, ucDoctorIdList)
                .gt(PrescriptionInstanceRelation::getInstanceId, 0L)
                .eq(PrescriptionInstanceRelation::getSendState, 1L)
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.UN_DELETED.getValue());
        List<PrescriptionInstanceRelation> noBuy = prescriptionInstanceRelationService.list(queryWrapper);

        //健康用品
        List<String> healthProductsSns = noBuy.stream()
                .filter(n -> Objects.equals(n.getInstanceType(), com.drstrong.health.common.enums.PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue()))
                .map(PrescriptionInstanceRelation::getInstanceSn)
                .collect(toList());
        //其他处方
        List<String> otherProductsSns = noBuy.stream()
                .filter(n -> !Objects.equals(n.getInstanceType(), com.drstrong.health.common.enums.PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue()))
                .map(PrescriptionInstanceRelation::getInstanceSn)
                .collect(toList());

        if (CollUtil.isNotEmpty(healthProductsSns)) {
            List<DrHealthPrescription> healthPrescriptions = healthPrescriptionMapper.listBySerialNumberNotBuyNotExpiredAndNotInvalid(healthProductsSns);
            Map<Long, List<DrHealthPrescription>> map = healthPrescriptions.stream().collect(groupingBy(DrHealthPrescription::getUcDoctorId));
            map.forEach((ucDoctorId, list) -> {
                if (CollUtil.isNotEmpty(list)) {
                    checked.put(ucDoctorId, true);
                }
            });
        }

        if (CollUtil.isNotEmpty(otherProductsSns)) {
            List<MedicationRecom> otherPrescriptions = drMedicationRecomMapper.listBySerialNumberNotBuyNotExpiredAndNotInvalid(otherProductsSns);
            Map<Long, List<MedicationRecom>> map = otherPrescriptions.stream().collect(groupingBy(MedicationRecom::getUcDoctorId));
            map.forEach((ucDoctorId, list) -> {
                if (CollUtil.isNotEmpty(list)) {
                    checked.put(ucDoctorId, true);
                }
            });
        }
        return checked;
    }

    @Override
    public Map<String, List<MedicineDetailVO>> getTreatmentPlanGoodsInfo(List<String> instanceSnList) {
        log.info("开始获取 treatmentPlanGoodsInfo, instanceSnList:{}", instanceSnList);
        if (CollUtil.isEmpty(instanceSnList)) {
            return Maps.newHashMap();
        }

        Set<String> noHealthSnList = instanceSnList.stream().filter(s -> s.startsWith("R")).collect(toSet());
        Set<String> healthSnList = instanceSnList.stream().filter(s -> s.startsWith("H")).collect(toSet());
        List<String> instanceSns = instanceSnList.stream().filter(s -> !noHealthSnList.contains(s) && !healthSnList.contains(s)).collect(toList());
        List<MedicineDetailVO> result = new ArrayList<>();
        if (CollUtil.isNotEmpty(instanceSns)) {
            List<PrescriptionInstanceRelation> prescriptionInstanceRelations = prescriptionInstanceRelationService.listByParentSn(new HashSet<>(instanceSns));
            List<Long> healthPrescriptionId = new ArrayList<>();
            List<Long> noHealthPrescriptionId = new ArrayList<>();
            //协定方
            List<String> prescriptionSn = new ArrayList<>();

            //中西药
            List<PrescriptionInstanceRelation> noHealthList = prescriptionInstanceRelations.stream()
                    .filter(s ->
                            !s.getInstanceType().equals(com.drstrong.health.common.enums.PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())
                                    && !(s.getInstanceType().equals(com.drstrong.health.common.enums.PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue()) && s.getInstanceBusinessType() == 1)
                    ).collect(toList());
            noHealthList.forEach(s -> noHealthPrescriptionId.add(s.getInstanceId()));

            //协定方
            List<PrescriptionInstanceRelation> prescriptionList = prescriptionInstanceRelations.stream()
                    .filter(s -> s.getInstanceType().equals(com.drstrong.health.common.enums.PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue()) && s.getInstanceBusinessType() == 1)
                    .collect(toList());
            prescriptionList.forEach(s -> prescriptionSn.add(s.getPrescriptionSn()));

            //健康用品
            List<PrescriptionInstanceRelation> healthList = prescriptionInstanceRelations.stream().filter(s -> s.getInstanceType().equals(com.drstrong.health.common.enums.PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())).collect(toList());
            healthList.forEach(s -> healthPrescriptionId.add(s.getInstanceId()));

            List<MedicationRecom> medicationRecoms = new ArrayList<>();
            if (CollUtil.isNotEmpty(noHealthPrescriptionId)) {
                medicationRecoms = medicationRecomService.listByIds(noHealthPrescriptionId);
            }
            Map<Long, MedicationRecom> recomMap = medicationRecoms.stream().collect(toMap(MedicationRecom::getId, s -> s, (a, b) -> a));
            Map<Long, List<MedicationRecomDetail>> noHealthMap = drMedicationRecomDetailService.getSpuNamesByPresIdAndType(noHealthPrescriptionId, PrescriptionConstant.PRES_ONLINE).stream().collect(groupingBy(MedicationRecomDetail::getRecommendId));
            Map<Long, List<DrHealthPrescriptionDetail>> healthMap = drHealthPrescriptionDetailDao.getHealthDetails(Sets.newHashSet(healthPrescriptionId));
            List<PrescriptionEntity> prescriptionEntities = prescriptionServiceV2.selectBySnList(prescriptionSn);
            Map<String, PrescriptionEntity> prescriptionMap = prescriptionEntities.stream().collect(toMap(PrescriptionEntity::getPrescriptionSn, s -> s, (a, b) -> a));
            Map<Long, String> noHealthIdToSnMap = noHealthList.stream().collect(toMap(PrescriptionInstanceRelation::getInstanceId, PrescriptionInstanceRelation::getParentSn));
            Map<Long, String> healthIdToSnMap = healthList.stream().collect(toMap(PrescriptionInstanceRelation::getInstanceId, PrescriptionInstanceRelation::getParentSn));
            Map<Long, PrescriptionInstanceRelation> prescriptionInstanceRelationMap = prescriptionList.stream().collect(toMap(PrescriptionInstanceRelation::getInstanceId, e -> e, (a, b) -> a));

            noHealthMap.forEach((k, v) -> {
                v.forEach(s -> {
                    MedicationRecom medicationRecom = recomMap.get(k);

                    MedicineDetailVO medicineDetailVO = new MedicineDetailVO();
                    if (Objects.nonNull(medicationRecom)) {
                        medicineDetailVO.setChineseSkuFlag(Objects.equals(medicationRecom.getRecomType(), 2));
                    }
                    medicineDetailVO.setSkuId(s.getSkuId());
                    medicineDetailVO.setSkuName(s.getName());
                    medicineDetailVO.setQuantity(new BigDecimal(s.getQuantity()));
                    medicineDetailVO.setParentSn(noHealthIdToSnMap.get(k));
                    result.add(medicineDetailVO);
                });
            });
            prescriptionInstanceRelationMap.forEach((k, v) -> {
                MedicineDetailVO medicineDetailVO = new MedicineDetailVO();
                medicineDetailVO.setSkuCode(v.getPrescriptionSn());
                PrescriptionEntity prescriptionEntity = prescriptionMap.get(v.getPrescriptionSn());
                medicineDetailVO.setSkuName(Objects.nonNull(prescriptionEntity) ? prescriptionEntity.getPrescriptionName() : null);
                medicineDetailVO.setQuantity(new BigDecimal(v.getInstanceNum()));
                medicineDetailVO.setAgreementFlag(true);
                medicineDetailVO.setParentSn(v.getParentSn());
                result.add(medicineDetailVO);
            });
            healthMap.forEach((k, v) -> {
                v.forEach(s -> {
                    MedicineDetailVO medicineDetailVO = new MedicineDetailVO();
                    medicineDetailVO.setSkuId(s.getSkuId());
                    medicineDetailVO.setSkuName(s.getSkuName());
                    medicineDetailVO.setQuantity(new BigDecimal(s.getQuantity()));
                    medicineDetailVO.setParentSn(healthIdToSnMap.get(k));
                    result.add(medicineDetailVO);
                });
            });
        }

        if (CollUtil.isNotEmpty(healthSnList)) {
            List<DrHealthPrescription> healthPrescriptions = healthPrescriptionService.getBySerialNumbers(healthSnList);
            Map<String, DrHealthPrescription> drHealthPrescriptionMap = healthPrescriptions.stream().collect(toMap(DrHealthPrescription::getSerialNumber, e -> e, (a, b) -> a));
            Set<Long> healthIds = healthPrescriptions.stream().map(DrHealthPrescription::getId).collect(toSet());
            Map<Long, List<DrHealthPrescriptionDetail>> healthDetailMap = drHealthPrescriptionDetailDao.getHealthDetails(healthIds);
            healthSnList.forEach(h -> {
                DrHealthPrescription drHealthPrescription = drHealthPrescriptionMap.get(h);
                List<DrHealthPrescriptionDetail> details = healthDetailMap.get(drHealthPrescription.getId());
                details.forEach(s -> {
                    MedicineDetailVO medicineDetailVO = new MedicineDetailVO();
                    medicineDetailVO.setSkuId(s.getSkuId());
                    medicineDetailVO.setSkuName(s.getSkuName());
                    medicineDetailVO.setQuantity(new BigDecimal(s.getQuantity()));
                    medicineDetailVO.setParentSn(h);
                    result.add(medicineDetailVO);
                });
            });
        }

        if (CollUtil.isNotEmpty(noHealthSnList)) {
            List<MedicationRecom> medicationRecoms = medicationRecomService.getBySerialNumbers(noHealthSnList);
            Map<String, MedicationRecom> medicationRecomMap = medicationRecoms.stream().collect(toMap(MedicationRecom::getSerialNumber, e -> e, (a, b) -> a));
            List<Long> noHealthIds = medicationRecoms.stream().map(MedicationRecom::getId).collect(toList());
            Map<Long, List<MedicationRecomDetail>> noHealthDetailMap = drMedicationRecomDetailService.getSpuNamesByPresIdAndType(noHealthIds, PrescriptionConstant.PRES_ONLINE).stream().collect(groupingBy(MedicationRecomDetail::getRecommendId));
            noHealthSnList.forEach(h -> {
                MedicationRecom medicationRecom = medicationRecomMap.get(h);
                List<MedicationRecomDetail> details = noHealthDetailMap.get(medicationRecom.getId());
                details.forEach(s -> {
                    MedicineDetailVO medicineDetailVO = new MedicineDetailVO();
                    if (Objects.nonNull(medicationRecom)) {
                        medicineDetailVO.setChineseSkuFlag(Objects.equals(medicationRecom.getRecomType(), 2));
                    }
                    medicineDetailVO.setSkuId(s.getSkuId());
                    medicineDetailVO.setSkuName(s.getName());
                    medicineDetailVO.setQuantity(new BigDecimal(s.getQuantity()));
                    medicineDetailVO.setParentSn(h);
                    result.add(medicineDetailVO);
                });
            });
        }

        return result.stream().collect(groupingBy(MedicineDetailVO::getParentSn));
    }
}
