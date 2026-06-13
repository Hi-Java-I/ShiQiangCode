package com.naiterui.ehp.bs.recommend.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.assistant.enums.ReserveStateEnum;
import com.drstrong.health.common.constant.ConsultConstant;
import com.drstrong.health.common.constant.EventIdConstant;
import com.drstrong.health.common.dto.cure.CureHealthPreQueryDTO;
import com.drstrong.health.common.dto.cure.CureReserveHealthPreDTO;
import com.drstrong.health.common.dto.prescription.HealthPrescirptUnCureDTO;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.ConsultMqMsg;
import com.drstrong.health.common.mq.DoctorAssistantMqMsg;
import com.drstrong.health.common.mq.PrescriptionActionEventTraceMqMsg;
import com.drstrong.health.common.mq.PrescriptionActionEventTraceMqMsg.ExtraInfo;
import com.drstrong.health.common.mq.patient.UpdatePatientBaseInfoMqMsg;
import com.drstrong.health.common.request.RequireFeeRequest;
import com.drstrong.health.common.request.TreatmentServiceFeeSettingLogRequest;
import com.drstrong.health.common.request.prescription.QuerySimpleByInstanceIdRequest;
import com.drstrong.health.common.request.prescription.TreatmentPlanPriceRequest;
import com.drstrong.health.common.response.TreatmentServiceFeeSettingLogResponse;
import com.drstrong.health.common.response.prescription.PrescriptionInstanceRelationResponse;
import com.drstrong.health.common.response.prescription.TreatmentPlanPriceResponse;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.common.vo.cure.CureConsultVO;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.common.vo.prescription.SkuLabelInfoVO;
import com.drstrong.health.finance.model.response.policy.CommonPolicyInfoResponse;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.CustomMessagePatientDoctorDTO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.order.constants.enums.PrescriptionTypeEnum;
import com.drstrong.health.order.model.dto.OrderInfoDTO;
import com.drstrong.health.order.model.old.prescription.MallPrescriptionDTO;
import com.drstrong.health.order.model.vo.OrderStatusVO;
import com.drstrong.health.postsale.constants.PostsaleStatusEnum;
import com.drstrong.health.postsale.old.domain.vo.OrderInfoVO;
import com.drstrong.health.postsale.old.domain.vo.PostSaleRelatedVO;
import com.drstrong.health.product.enums.UseStateEnum;
import com.drstrong.health.product.model.dto.product.MedicineDetailInfoVO;
import com.drstrong.health.product.model.dto.product.PackageDetailResponse;
import com.drstrong.health.product.model.dto.sku.RecommendSkuInfoVO;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.product.model.request.incentive.QuerySkuPolicyIdRequest;
import com.drstrong.health.product.model.request.product.MedicineDetailReq;
import com.drstrong.health.product.model.request.product.PackageDetailReq;
import com.drstrong.health.product.model.request.product.RecommendSkuInfo;
import com.drstrong.health.product.model.request.product.RecommendSkuRequest;
import com.drstrong.health.product.model.response.product.ProductSkuInfoVO;
import com.drstrong.health.product.model.response.servicePackage.ServicePackageDetailVO;
import com.drstrong.health.product.remote.api.product.ProductBussinessRemoteApi;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.BusinessUserIdDTO;
import com.drstrong.health.user.vo.UcUserIdVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.b2c.ProductInventoryBO;
import com.naiterui.ehp.bp.bo.b2c.ProductSkuBO;
import com.naiterui.ehp.bp.bo.b2c.SkuStatusBO;
import com.naiterui.ehp.bp.bo.doctor.RecomDoctorBO;
import com.naiterui.ehp.bp.bo.doctor.RecomPatientBO;
import com.naiterui.ehp.bp.bo.doctor.RecomUserInfoBO;
import com.naiterui.ehp.bp.bo.emr.MedicalRecordBO;
import com.naiterui.ehp.bp.bo.im.HealthPresciptionSendBO;
import com.naiterui.ehp.bp.bo.im.HealthPresciptionSendItem;
import com.naiterui.ehp.bp.bo.recommend.PrescriptionSimpleInstanceBO;
import com.naiterui.ehp.bp.constants.AgencyContant;
import com.naiterui.ehp.bp.constants.AgencyNewContant;
import com.naiterui.ehp.bp.constants.CommonConstant;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.bean.*;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceMedicationPolicy;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.bo.AddPreServicePolicyBO;
import com.naiterui.ehp.bs.recommend.config.HealthMallConfig;
import com.naiterui.ehp.bs.recommend.config.MqTopicConfig;
import com.naiterui.ehp.bs.recommend.constant.NumberConstant;
import com.naiterui.ehp.bs.recommend.constant.PrescriptionConstant;
import com.naiterui.ehp.bs.recommend.constant.PrescriptionEventRecordConstant;
import com.naiterui.ehp.bs.recommend.controller.v2.vo.BuildHealthPrescriptionParam;
import com.naiterui.ehp.bs.recommend.controller.v2.vo.HealthMallConstant;
import com.naiterui.ehp.bs.recommend.controller.v2.vo.HealthSendVO;
import com.naiterui.ehp.bs.recommend.dao.IBsUserDoctorDao;
import com.naiterui.ehp.bs.recommend.dao.IDrHealthPrescriptionDao;
import com.naiterui.ehp.bs.recommend.dao.IDrHealthPrescriptionDetailDao;
import com.naiterui.ehp.bs.recommend.dto.MallPrescriptionBaseInfoDTO;
import com.naiterui.ehp.bs.recommend.dto.MedicationRequireInfoDTO;
import com.naiterui.ehp.bs.recommend.dto.PrescriptionDTO;
import com.naiterui.ehp.bs.recommend.enums.RecommendBuyMedicineStatusEnum;
import com.naiterui.ehp.bs.recommend.exception.BusinessExceptionEnum;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.handler.MallPrescriptionHandler;
import com.naiterui.ehp.bs.recommend.handler.MqMessageHandler;
import com.naiterui.ehp.bs.recommend.handler.PatientBacklogHandler;
import com.naiterui.ehp.bs.recommend.mall.MallOrderRemoteServicePlus;
import com.naiterui.ehp.bs.recommend.mall.MallServicePlus;
import com.naiterui.ehp.bs.recommend.mapper.HealthPrescriptionMapper;
import com.naiterui.ehp.bs.recommend.remote.*;
import com.naiterui.ehp.bs.recommend.remote.plus.*;
import com.naiterui.ehp.bs.recommend.service.*;
import com.naiterui.ehp.bs.recommend.service.facade.PrescriptionInstanceRelationFacade;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceMedicationPolicyService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceRelationService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceServicePolicyService;
import com.naiterui.ehp.bs.recommend.service.properties.NewIncomeModeProperties;
import com.naiterui.ehp.bs.recommend.util.*;
import com.naiterui.ehp.bs.recommend.vo.AddCartDetailVO;
import com.naiterui.ehp.bs.recommend.vo.AddCartRecomVO;
import com.naiterui.ehp.bs.recommend.vo.RecomOrderStatusVO;
import com.naiterui.ehp.bs.recommend.vo.dto.IMSendResultDTO;
import com.naiterui.ehp.bs.recommend.vo.health.*;
import com.naiterui.ehp.bs.recommend.vo.param.RecommendCureParamVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.stream.Collectors.*;

@Slf4j
@Service
public class HealthPrescriptionServiceImpl implements IHealthPrescriptionService {

    @Autowired
    private IDoctorFeignClient doctorFeignClient;
    @Autowired
    private IB2cFeignClient b2cFeignClient;
    @Autowired
    private IEmrFeignClient emrFeignClient;
    @Autowired
    private ImFeignClient imFeignClient;

    @Resource
    PatientFacadePlus patientFacadePlus;

    @Autowired
    private MqMessageHandler mqMessageHandler;
    @Autowired
    private IDrHealthPrescriptionDao drHealthPrescriptionDao;
    @Autowired
    private IDrHealthPrescriptionDetailDao drHealthPrescriptionDetailDao;
    @Autowired
    private IBsUserDoctorDao bsUserDoctorDao;
    @Autowired
    private HealthPrescriptionMapper healthPrescriptionMapper;
    @Autowired
    private UcUserFacade ucUserFacade;
    @Autowired
    private ImServiceApi imServiceApi;
    @Autowired
    private CmsRecordAgencyImpl cmsRecordAgencyImpl;
    @Autowired
    private ProductBussinessRemoteApi productBussinessRemoteApi;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Resource
    private MallServicePlus mallServicePlus;

    @Autowired
    private ILogService logService;

    @Resource
    private NewIncomeModeProperties newIncomeModeProperties;

    private final String[] AGENCY_NAME = new String[]{"", "海南施强互联网医院", "桐庐施强互联网医院"};

    @Value(value = "${bs.recommend.rocketmq.topic.doctor-assisant-work-order-topic}")
    private String daWorkOrderTopic;

    @Value(value = "${health.prescription.expire.config:72}")
    private Integer healthPrescriptionExpireConfig;

    @Value(value = "${bs.recommend.patient.prescription.detail.logo.url:https://file.drstrong.cn/frontend/drug/promotion/prescriptionLogo.png}")
    private String prescriptionLogoUrl;

    @Autowired
    private ICmsFeignClient cmsFeignClient;

    @Resource
    private OrderRemoteService orderRemoteService;

    @Resource
    HealthMallConfig healthMallConfig;

    @Autowired
    private MallPrescriptionHandler mallPrescriptionHandler;

    @Resource
    IPrescriptionService prescriptionService;

    @Resource
    MallOrderRemoteServicePlus mallOrderRemoteServicePlus;

    @Resource
    private IPrescriptionInstanceMedicationPolicyService prescriptionInstanceMedicationPolicyService;

    @Resource
    private IPrescriptionInstanceRelationService instanceRelationService;

    @Resource
    IRecomAuditService recomAuditService;

    @Autowired
    private RecomUtil recomUtil;

    @Resource
    IMedicationRequireService medicationRequireService;

    @Resource
    IActivityTemplateService activityTemplateService;

    @Resource
    private MqTopicConfig mqTopicConfig;

    @Value("${prescription.action.delay.seconds:3}")
    private Long healthPrescriptionActionDelaySeconds;

    @Resource
    private IPrescriptionInstanceServicePolicyService instanceServicePolicyService;

    @Resource
    private CureFeignPlus cureFeignPlus;

    @Resource
    private PrescriptionInstanceRelationFacade prescriptionInstanceRelationFacade;

    @Resource
    private IAmrRelationPrescriptionService amrRelationPrescriptionService;

    @Resource
    private AiAgentUtil aiAgentUtil;

    @Resource
    private PatientBacklogHandler patientBacklogHandler;
    @Resource
    private EmrFeignPlus emrFeignPlus;
    @Resource
    private CureConsultFeignClient cureConsultFeignClient;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Override
    public HealthPrescriptionDetailVO init(Long doctorId, Long patientId) throws BusinessException {
        RecomUserInfoBO userInfo = doctorFeignClient.getDoctorAndPatientInfo(doctorId, ObjectUtil.isNotNull(patientId) && NumberUtil.equals(0, patientId) ? null : patientId, CommonConstant.FETCH_PT_NICKNAME_TRUE);
        RecomDoctorBO doctorInfo = userInfo.getDoctor();
        RecomPatientBO patientInfo = userInfo.getPatient();
        if (doctorInfo == null || doctorInfo == null) {
            throw new BusinessException(ExceptionCodes.USER_NOT_EXIST);
        }

        HealthPrescriptionDetailVO vo = new HealthPrescriptionDetailVO();
        vo.setDoctorId(doctorId);
        vo.setPatientId(patientId);
        vo.setDoctorName(doctorInfo.getName());
        // 默认的辅助方编号格式
        vo.setSerialNumber(SerialNumberUtil.getHealthPrescriptionDefaultNum(doctorInfo.getDepartmentId()));
        vo.setCreatedAt(new Date());

        //填充问诊诊费信息，根据配置项针对指定医生来设值，包含续方时问诊费/诊疗费逻辑
        buildRequireFee(vo, doctorId, patientId);

        // 获取患者信息：优先级为 实名认证信息 > 西医最新病历信息 > 中医最新病历信息
        if (Integer.valueOf(Patient.REAL_STATUS_SUCCESS).equals(patientInfo.getStatus()) || Integer.valueOf(Patient.REAL_STATUS_SUCCESS).equals(patientInfo.getInformationStatus())) {
            //患者实名认证信息
            vo.setPatientName(patientInfo.getName());
            vo.setPatientAge(patientInfo.getPreciseAge());
            vo.setPatientAgeUnit(patientInfo.getPreciseAgeUnit());
            vo.setPatientGender(patientInfo.getGender());

            fillPatientProfileInfo(patientId, vo);
            return vo;
        }
        // 获取西医最新病例信息
        MedicalRecordBO westernRecord = emrFeignClient.getMedicalRecord(doctorId, patientId, 0);
        if (westernRecord != null && westernRecord.getId() != null) {
            vo.setPatientName(westernRecord.getName());
            vo.setPatientAge(westernRecord.getAge());
            vo.setPatientAgeUnit(westernRecord.getAgeUnit());
            vo.setPatientGender(westernRecord.getGender());

            fillPatientProfileInfo(patientId, vo);
            return vo;
        }
        // 获取中医最新病例信息
        MedicalRecordBO chineseRecord = emrFeignClient.getMedicalRecord(doctorId, patientId, 1);
        if (chineseRecord != null && chineseRecord.getId() != null) {
            vo.setPatientName(chineseRecord.getName());
            vo.setPatientAge(chineseRecord.getAge());
            vo.setPatientAgeUnit(chineseRecord.getAgeUnit());
            vo.setPatientGender(chineseRecord.getGender());

            fillPatientProfileInfo(patientId, vo);
            return vo;
        }
        // 如果患者name不为空，也直接使用
        if (StrUtil.isNotBlank(patientInfo.getName()) && !patientInfo.getName().startsWith("患者")) {
            // 3.如果没认证过，name有值时，直接取
            vo.setPatientName(patientInfo.getName());
            vo.setPatientAge(patientInfo.getAge());
            vo.setPatientAgeUnit(patientInfo.getPreciseAgeUnit());
            vo.setPatientGender(patientInfo.getGender());
        }

        fillPatientProfileInfo(patientId, vo);
        return vo;
    }

    private void fillPatientProfileInfo(Long patientId, HealthPrescriptionDetailVO vo) {
        PatientProfileCommonVO profileInfo = recomUtil.getBusinessPatientProfileInfo(patientId);
        vo.setUcPatientId(profileInfo.getUcPatientId());
        vo.setPatientProfileId(profileInfo.getPatientProfileId());
        vo.setPatientProfileCommonVO(profileInfo);
    }

    private void buildRequireFee(HealthPrescriptionDetailVO vo, Long doctorId, Long patientId) {
        DoctorVO doctorVO = doctorFacadePlus.selectByDoctorId(doctorId);
        PatientVO patientVO = patientFacadePlus.selectById(patientId);
        RequireFeeRequest requireFeeRequest = new RequireFeeRequest();
        requireFeeRequest.setUcDoctorId(doctorVO.getUcUserId());
        requireFeeRequest.setUcPatientId(patientVO.getUcUserId());
        //正常开方
        requireFeeRequest.setScene(0);
        log.info("[健康用品]当前医生需要按照特定业务流程获取问诊费和诊疗费，调用的参数为:{}", JSONUtil.toJsonStr(requireFeeRequest));
        TreatmentServiceFeeSettingLogResponse fee = medicationRequireService.getFee(requireFeeRequest);
        vo.setTreatmentServiceFeeSettingLogResponse(fee);
    }

    @Override
    public HealthPrescriptionDetailVO initByUserCenter(Long doctorId, Long patientId) throws BusinessException {
        RecomUserInfoBO userInfo = doctorFeignClient.getDoctorAndPatientInfo(doctorId, ObjectUtil.isNotNull(patientId) && NumberUtil.equals(0, patientId) ? null : patientId, CommonConstant.FETCH_PT_NICKNAME_TRUE);
        RecomDoctorBO doctorInfo = userInfo.getDoctor();
        RecomPatientBO patientInfo = userInfo.getPatient();
        UcUserIdVO data = ucUserFacade.businessId2ucId(BusinessUserIdDTO.builder().doctorId(doctorId).patientId(patientId).build()).getData();
        if (data == null) {
            throw new BusinessException(ExceptionCodes.UC_ID_ERROE, "获取用户中心id失败");
        }
        Long ucPatientId = data.getUcPatientId();
        Long ucDoctorId = data.getUcDoctorId();
        if (doctorInfo == null || doctorInfo == null) {
            throw new BusinessException(ExceptionCodes.USER_NOT_EXIST);
        }

        HealthPrescriptionDetailVO vo = new HealthPrescriptionDetailVO();
        vo.setDoctorId(doctorId);
        vo.setPatientId(patientId);
        vo.setDoctorName(doctorInfo.getName());
        // 默认的辅助方编号格式
        vo.setSerialNumber(SerialNumberUtil.getHealthPrescriptionDefaultNum(doctorInfo.getDepartmentId()));
        vo.setCreatedAt(new Date());

        //用户中心id
        vo.setUcDoctorId(ucDoctorId);
        vo.setUcPatientId(ucPatientId);


        // 获取患者信息：优先级为 实名认证信息 > 西医最新病历信息 > 中医最新病历信息
        if (Integer.valueOf(Patient.REAL_STATUS_SUCCESS).equals(patientInfo.getStatus())) {
            //患者实名认证信息
            vo.setPatientName(patientInfo.getName());
            vo.setPatientAge(patientInfo.getPreciseAge());
            vo.setPatientAgeUnit(patientInfo.getPreciseAgeUnit());
            vo.setPatientGender(patientInfo.getGender());
            return vo;
        }
        // 获取西医最新病例信息
        MedicalRecordBO westernRecord = emrFeignClient.getMedicalRecord(doctorId, patientId, 0);
        if (westernRecord != null && westernRecord.getId() != null) {
            vo.setPatientName(westernRecord.getName());
            vo.setPatientAge(westernRecord.getAge());
            vo.setPatientAgeUnit(westernRecord.getAgeUnit());
            vo.setPatientGender(westernRecord.getGender());
            return vo;
        }
        // 获取中医最新病例信息
        MedicalRecordBO chineseRecord = emrFeignClient.getMedicalRecord(doctorId, patientId, 1);
        if (chineseRecord != null && chineseRecord.getId() != null) {
            vo.setPatientName(chineseRecord.getName());
            vo.setPatientAge(chineseRecord.getAge());
            vo.setPatientAgeUnit(chineseRecord.getAgeUnit());
            vo.setPatientGender(chineseRecord.getGender());
            return vo;
        }
        return vo;
    }

    private static void verifyParams(Long doctorId, Long patientId, List<SkuInfo> items, HealthPrescriptionParam param) throws BusinessException {
        if (doctorId == null) {
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_MUST_PARAMS_NULL);
        }
        if (CollectionUtils.isEmpty(items)) {
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_ITEMS_NULL);
        }
        for (SkuInfo item : items) {
            if (item.getProductId() == null || item.getSkuId() == null || item.getQuantity() < 1) {
                throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_ITEMS_VALID);
            }
        }
        if (StringUtils.hasText(param.getPatientName())) {
            if (param.getPatientAge() == null || param.getPatientAgeUnit() == null || param.getPatientGender() == null) {
                throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_MUST_PARAMS_NULL);
            }
        }
    }

    private static void verifyDoctor(RecomDoctorBO doctorInfo) throws BusinessException {
        if (doctorInfo == null) {
            throw new BusinessException(ExceptionCodes.DOCTOR_NOT_EXIST);
        }
        // 认证状态校验
        if (doctorInfo.getDoctorStatus() != PropertyValueConstants.DOCTOR_AUTH_STATUS_SUCCESS) {
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_MEDIC_TRIAL_LIMIT);
        }
        // 备案未通过禁止推药
        if (PropertyValueConstants.DOCTOR_RECORD_STATUS_SUCCESS != doctorInfo.getRecordStatus()) {
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_MUST_RECORD);
        }
    }

    private static void setPatientInfo(HealthPrescriptionParam param, RecomPatientBO patientInfo, DrHealthPrescription prescription) {
        if (StringUtils.hasText(param.getPatientName())) {
            prescription.setPatientName(param.getPatientName());
            prescription.setPatientAge(param.getPatientAge());
            prescription.setPatientAgeUnit(param.getPatientAgeUnit());
            prescription.setPatientGender(param.getPatientGender());
        } else {
            prescription.setPatientName(ObjectUtil.isEmpty(patientInfo) ? "" : patientInfo.getName());
            prescription.setPatientAge(ObjectUtil.isEmpty(patientInfo) || ObjectUtil.isNull(patientInfo.getAge()) ? 0 : patientInfo.getAge());
            prescription.setPatientAgeUnit(ObjectUtil.isEmpty(patientInfo) || StrUtil.isEmpty(patientInfo.getPreciseAgeUnit()) ? "岁" : patientInfo.getPreciseAgeUnit());
            prescription.setPatientGender(ObjectUtil.isEmpty(patientInfo) || ObjectUtil.isNull(patientInfo.getGender()) ? 2 : patientInfo.getGender());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DrHealthPrescription save(HealthPrescriptionParam param) throws BusinessException {
        Assert.notNull(param, "HealthPrescriptionParam must not be null.");
        Long doctorId = param.getDoctorId();
        Long patientId = param.getPatientId();
        List<SkuInfo> items = param.getItems();
        //校验参数
        verifyParams(doctorId, patientId, items, param);

        RecomUserInfoBO userInfo = doctorFeignClient.getDoctorAndPatientInfo(doctorId, patientId, CommonConstant.FETCH_PT_NICKNAME_TRUE);
        RecomDoctorBO doctorInfo = userInfo.getDoctor();
        //校验医生
        verifyDoctor(doctorInfo);

        //校验库存
        RecomPatientBO patientInfo = userInfo.getPatient();
        Integer agencyId = patientInfo.getAgencyId();
        //健康用品查询库存默认为桐庐
        if (healthMallConfig.getRecommendAddToMallCart()) {
            checkInventory(items, AgencyContant.TONGLU_AGENCY, doctorInfo);
        } else {
            checkInventory(items, AgencyContant.TONGLU_AGENCY);
        }

        //获取sku最新的售价
        Set<Long> skuIds = items.stream().map(SkuInfo::getSkuId).collect(Collectors.toSet());
        Map<Long, ProductSkuBO> skuMap = b2cFeignClient.getSkuMap(skuIds);
        items.forEach(item -> {
            ProductSkuBO skuBO = skuMap.get(item.getSkuId());
            if (skuBO != null) {
                try {
                    //设置sku最新价格
                    item.setSalePrice(Integer.parseInt(skuBO.getSalePrice()));
                } catch (NumberFormatException e) {
                    log.warn("sku最新价格设置失败：skuId={}, error={}", item.getSkuId(), e.getMessage());
                }
            }
        });

        //生成序列号
        String serialNumber = SerialNumberUtil.genRecomNumber(PropertyValueConstants.MEDICATION_HEALTH_SERIAL_PRE,
                doctorInfo.getDepartmentId());
        //计算总金额
        int totalPrice = items.stream().mapToInt(item -> item.getSalePrice() * item.getQuantity()).sum();
        DrHealthPrescription prescription = DrHealthPrescription.builder()
                .serialNumber(serialNumber)
                .doctorId(doctorId).doctorName(doctorInfo.getName())
                .patientId(patientId)
                .recomName(param.getRecomName()).agencyId(agencyId)
                .totalPrice(totalPrice)
                .status(CommonConstant.DOCTOR_RECOM_STATUS_NOT_BUY)
                .build();
        setPatientInfo(param, patientInfo, prescription);
        prescription.setCreatedAt(new Date());
        prescription.setChangedAt(prescription.getCreatedAt());

        //保存健康辅助方
        prescription.setBusinessId(bsUserDoctorDao.getBussinessIdByDoctorId(doctorId));
        drHealthPrescriptionDao.save(prescription);
        //保存辅助方详情
        for (SkuInfo item : items) {
            DrHealthPrescriptionDetail detail = new DrHealthPrescriptionDetail();
            BeanUtils.copyProperties(item, detail);
            detail.setPrescriptionId(prescription.getId());
            detail.setCreatedAt(new Date());
            detail.setChangedAt(detail.getCreatedAt());
            drHealthPrescriptionDetailDao.save(detail);
        }

        //推送健康辅助方im消息
        IMSendResultDTO sendResult = sendPrescription(prescription, items);
        prescription.setSessionId(sendResult.getConsultSessionId());
        drHealthPrescriptionDao.save(prescription);

        addToCart(prescription, items);

        HealthPrescriptionResultVO result = new HealthPrescriptionResultVO();
        BeanUtils.copyProperties(prescription, result);
        result.setResultVO(sendResult);
        return result;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public DrHealthPrescription saveByUserCenter(HealthPrescriptionParam param) throws BusinessException {
        Assert.notNull(param, "HealthPrescriptionParam must not be null.");
        Long doctorId = param.getDoctorId();
        Long patientId = param.getPatientId();

        UcUserIdVO data = ucUserFacade.businessId2ucId(BusinessUserIdDTO.builder().doctorId(doctorId).patientId(patientId).build()).getData();
        if (Objects.isNull(data) || Objects.isNull(data.getUcPatientId()) || Objects.isNull(data.getUcDoctorId())) {
            throw new BusinessException(ExceptionCodes.UC_ID_ERROE, "获取用户中心id失败");
        }
        Long ucPatientId = data.getUcPatientId();
        Long ucDoctorId = data.getUcDoctorId();

        List<SkuInfo> items = param.getItems();
        //校验参数
        verifyParams(doctorId, patientId, items, param);

        //获取问诊Id
        String consultKey = RedisKeyGenerator.genConsultKey(ucDoctorId, ucPatientId);
        String sessionId = RedisUtils.hget(consultKey, ConsultConstant.CONSULT_ID_KEY);
        Long consultId = null;
        if (org.apache.commons.lang3.StringUtils.isNotEmpty(sessionId)) {
            consultId = Long.valueOf(sessionId);
        }

        RecomUserInfoBO userInfo = doctorFeignClient.getDoctorAndPatientInfo(doctorId, patientId, CommonConstant.FETCH_PT_NICKNAME_TRUE);
        RecomDoctorBO doctorInfo = userInfo.getDoctor();
        //校验医生
        verifyDoctor(doctorInfo);

        //校验库存
        RecomPatientBO patientInfo = userInfo.getPatient();
        Integer agencyId = patientInfo.getAgencyId();
        //健康用品查询库存默认为桐庐
        if (healthMallConfig.getRecommendAddToMallCart()) {
            checkInventory(items, AgencyContant.TONGLU_AGENCY, doctorInfo);
        } else {
            checkInventory(items, AgencyContant.TONGLU_AGENCY);
        }

        //获取sku最新的售价
        Set<Long> skuIds = items.stream().map(SkuInfo::getSkuId).collect(Collectors.toSet());
        Map<Long, ProductSkuBO> skuMap = b2cFeignClient.getSkuMap(skuIds);
        items.forEach(item -> {
            ProductSkuBO skuBO = skuMap.get(item.getSkuId());
            if (skuBO != null) {
                try {
                    //设置sku最新价格
                    item.setSalePrice(Integer.parseInt(skuBO.getSalePrice()));
                } catch (NumberFormatException e) {
                    log.warn("sku最新价格设置失败：skuId={}, error={}", item.getSkuId(), e.getMessage());
                }
            }
        });

        //生成序列号
        String serialNumber = SerialNumberUtil.genRecomNumber(PropertyValueConstants.MEDICATION_HEALTH_SERIAL_PRE,
                doctorInfo.getDepartmentId());
        //计算总金额
        int totalPrice = items.stream().mapToInt(item -> item.getSalePrice() * item.getQuantity()).sum();
        DrHealthPrescription prescription = DrHealthPrescription.builder()
                .serialNumber(serialNumber)
                .doctorId(doctorId).doctorName(doctorInfo.getName())
                .patientId(patientId)
                .recomName(param.getRecomName()).agencyId(agencyId)
                .totalPrice(totalPrice)
                .status(CommonConstant.DOCTOR_RECOM_STATUS_NOT_BUY)

                //用户中心id赋值
                .ucPatientId(ucPatientId)
                .ucDoctorId(ucDoctorId)
                .sessionId(consultId)
                .build();
        setPatientInfo(param, patientInfo, prescription);
        prescription.setCreatedAt(new Date());
        prescription.setChangedAt(prescription.getCreatedAt());

        //保存健康辅助方
        prescription.setBusinessId(bsUserDoctorDao.getBussinessIdByDoctorId(doctorId));
        //设置默认值
        prescription.setProductType(0);

        // 处理就诊人
        recomUtil.checkAndSetPatientProfileId(prescription, ucDoctorId, patientId, ucPatientId, param);

        drHealthPrescriptionDao.save(prescription);
        //保存辅助方详情
        for (SkuInfo item : items) {
            DrHealthPrescriptionDetail detail = new DrHealthPrescriptionDetail();
            BeanUtils.copyProperties(item, detail);
            detail.setPrescriptionId(prescription.getId());
            detail.setCreatedAt(new Date());
            detail.setChangedAt(detail.getCreatedAt());
            //设置默认值
            detail.setStoreId(0L);
            drHealthPrescriptionDetailDao.save(detail);
        }

        //推送健康辅助方im消息


//		IMSendResultDTO sendResult = sendPrescription(prescription, items);
//		prescription.setSessionId(sendResult.getConsultSessionId());
        drHealthPrescriptionDao.save(prescription);
        ConsultMqMsg consultMqMsg = ConsultMqMsg.builder()
                .recomType(AddCartRecomVO.HEALTH_TYPE)
                .recomId(prescription.getId()).build();
        mqMessageHandler.sendDelyMsg(daWorkOrderTopic, "tagId_patient_payment_delay",
                MqDelayLevelEnum._30_MINUTE.getDelayLevel(), consultMqMsg);
        addToCart(prescription, items);

        // 【用户中心】改为环信IM消息
        MsgVO msgVO = sendPrescriptionByUserCenter(prescription, items, param, StrUtil.EMPTY);
        HealthPrescriptionResultVO result = new HealthPrescriptionResultVO();
        BeanUtils.copyProperties(prescription, result);
        IMSendResultDTO imSendResultDTO = new IMSendResultDTO();
        imSendResultDTO.setMessageId(msgVO.getMsgId());
        result.setResultVO(imSendResultDTO);
        return result;
    }

    private void addToCart(DrHealthPrescription prescription, List<SkuInfo> items) throws BusinessException {
        AddCartRecomVO vo = new AddCartRecomVO();
        vo.setId(prescription.getId());
        vo.setDoctorId(prescription.getDoctorId());
        vo.setPatientId(prescription.getPatientId());
        vo.setAgencyId(prescription.getAgencyId());
        vo.setType(AddCartRecomVO.HEALTH_TYPE);
        List<AddCartDetailVO> details = new ArrayList<>();
        items.forEach(item -> {
            AddCartDetailVO detail = new AddCartDetailVO();
            detail.setSkuId(item.getSkuId());
            detail.setQuantity(item.getQuantity());
            details.add(detail);
        });
        vo.setDetails(details);
        log.info("添加健康辅助方至购物车：prescriptionId={}", prescription.getId());
        b2cFeignClient.addCart(vo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<HealthPrescriptionResultVO> saveByMall(HealthPrescriptionParam param) throws BusinessException {
        log.info("保存健康辅助方param:{}", JSONUtil.toJsonStr(param));
        List<HealthPrescriptionResultVO> resultList = new ArrayList<>();
        Assert.notNull(param, "HealthPrescriptionParam must not be null.");
        Long doctorId = param.getDoctorId();
        Long patientId = param.getPatientId();
        UcUserIdVO data = ucUserFacade.businessId2ucId(BusinessUserIdDTO.builder().doctorId(doctorId).patientId(PatientUtils.checkPatientIdExist(patientId) ? patientId : null).build()).getData();
        if (Objects.isNull(data) || Objects.isNull(data.getUcDoctorId()) || (NumberUtil.isGreater(NumberUtil.toBigDecimal(param.getPatientId()), BigDecimal.ZERO) && Objects.isNull(data.getUcPatientId()))) {
            throw new BusinessException(ExceptionCodes.UC_ID_ERROE, "获取用户中心id失败");
        }
        //可能为空或者0
        Long ucPatientId = data.getUcPatientId();
        Long ucDoctorId = data.getUcDoctorId();
        if (ObjectUtil.isNull(param.getUcDoctorId())) {
            param.setUcDoctorId(ucDoctorId);
        }

        // 处理就诊人
        recomUtil.checkAndSetPatientProfileId(param, ucDoctorId, patientId, ucPatientId);

        List<SkuInfo> items = param.getItems();
        //校验参数
        verifyParams(doctorId, patientId, items, param);

        //校验店铺id
        for (SkuInfo item : items) {
            if (item.getStoreId() == null) {
                throw new BusinessException(ExceptionCodes.HEALTH_STORE_ID_MISS);
            }
        }
        Integer doctorAgencyId = cmsRecordAgencyImpl.getDoctorAgencyId(doctorId);

        RecomUserInfoBO userInfo = doctorFeignClient.getDoctorAndPatientInfo(doctorId, ObjectUtil.isNotNull(patientId) && NumberUtil.equals(0, patientId) ? null : patientId, CommonConstant.FETCH_PT_NICKNAME_TRUE);
        RecomDoctorBO doctorInfo = userInfo.getDoctor();
        //校验医生
        verifyDoctor(doctorInfo);

        //校验药费
        verifyMedicineFee(param, Long.valueOf(doctorAgencyId));

        //校验自营商品与三方商品库存
        RecomPatientBO patientInfo = userInfo.getPatient();
        //健康用品查询库存默认为桐庐
        checkProductStatus(items, doctorInfo, doctorAgencyId);
        Long totalPrice = setNewestPrice(items, doctorAgencyId, param.getIsUnion());
        //自营与三方商品list
        Map<Boolean, List<SkuInfo>> skuInfosMap = items.stream().collect(Collectors.partitioningBy(skuInfo -> Objects.equals(skuInfo.getStoreId(), HealthMallConstant.SELF_STOREID)));
        //构建参数对象
        BuildHealthPrescriptionParam healthPrescriptionParam = new BuildHealthPrescriptionParam()
                .setResultList(resultList)
                .setParam(param)
                .setDoctorInfo(doctorInfo)
                .setPatientInfo(patientInfo)
                //健康辅助方归属地写死桐庐
                .setPatientId(patientId)
                .setDoctorId(doctorId)
                .setUcPatientId(ucPatientId)
                .setUcDoctorId(ucDoctorId)
                .setTotalPrice(totalPrice);

        healthPrescriptionParam.setAgencyId(b2cFeignClient.queryGspIsEnable(doctorAgencyId) ? doctorAgencyId : AgencyContant.TONGLU_AGENCY);
        String parentSn = null;
        if (CollectionUtils.isNotEmpty(skuInfosMap.get(Boolean.TRUE)) && CollectionUtils.isNotEmpty(skuInfosMap.get(Boolean.FALSE))) {
            //既有自营又有三方做拆方处理
            //自营
            healthPrescriptionParam.setItems(skuInfosMap.get(Boolean.TRUE));
            parentSn = buildHealthPrescription(healthPrescriptionParam);
            //三方
            healthPrescriptionParam.setItems(skuInfosMap.get(Boolean.FALSE));
            parentSn = buildHealthPrescription(healthPrescriptionParam);
        } else {
            //所选商品均为自营或三方
            healthPrescriptionParam.setItems(items);
            parentSn = buildHealthPrescription(healthPrescriptionParam);
        }

        // 发送mq处理健康辅助方开方埋点
        List<Long> healthPrescriptionIds = resultList.stream().map(HealthPrescriptionResultVO::getId).collect(Collectors.toList());
        recomUtil.sendHealthRecommendEventTrace(healthPrescriptionIds);
        // 如果是医患首次开方的场景，更新患者的基础信息
        firstPrescriptionUpdateBaseInfo(patientId, healthPrescriptionParam, parentSn);
        return resultList;
    }

    /**
     * 如果是医患首次开方的场景，更新患者的基础信息
     *
     * @author liuqiuyi
     * @date 2025/8/18 13:49
     */
    private void firstPrescriptionUpdateBaseInfo(Long patientId, BuildHealthPrescriptionParam healthPrescriptionParam, String parentInstanceSn) {
        // 1.如果患者已经实名认证，或者name字段不为空，不进行同步
        PatientVO patient = patientFacadePlus.selectById(patientId);
        if (ObjectUtil.isNull(patient) || Objects.equals(patient.getStatus(), Patient.REAL_STATUS_SUCCESS) || Objects.equals(patient.getInformationStatus(), Patient.REAL_STATUS_SUCCESS)) {
            log.info("患者已经实名认证，或者name字段不为空，不进行患者基础信息同步,患者信息为：{}，联合处方编号为：{}", JSONUtil.toJsonStr(patient), parentInstanceSn);
            return;
        }
        if (StrUtil.isNotBlank(patient.getName())) {
            log.info("患者name字段不为空，不进行患者基础信息同步,患者信息为：{}，联合处方编号为：{}", JSONUtil.toJsonStr(patient), parentInstanceSn);
            return;
        }
        // 2.异步更新患者基础信息
        UpdatePatientBaseInfoMqMsg updatePatientBaseInfoMqMsg = null;
        try {
            HealthPrescriptionParam healthParam = healthPrescriptionParam.getParam();

            updatePatientBaseInfoMqMsg = UpdatePatientBaseInfoMqMsg.builder()
                    .patientProfileId(healthPrescriptionParam.getPatientProfileId())
                    .patientName(healthParam.getPatientName())
                    .patientId(healthParam.getPatientId())
                    .ucPatientId(healthPrescriptionParam.getUcPatientId())
                    .age(healthParam.getPatientAge())
                    .gender(healthParam.getPatientGender().toString())
                    .businessId(parentInstanceSn)
                    .build();
            mqMessageHandler.sendMsg(mqTopicConfig.getRecommendUpdatePatientBaseInfoTopic(), mqTopicConfig.getRecommendUpdatePatientBaseInfoTag(), updatePatientBaseInfoMqMsg);
            log.info("发送更新患者基础信息异步mq，参数为：{}", JSONObject.toJSONString(updatePatientBaseInfoMqMsg));
        } catch (Exception e) {
            log.info("患者首次开方更新患者基础信息失败，参数为：{}", JSONObject.toJSONString(updatePatientBaseInfoMqMsg), e);
        }
    }

    private String buildHealthPrescription(BuildHealthPrescriptionParam healthParam) throws BusinessException {
        List<HealthPrescriptionResultVO> resultList = healthParam.getResultList();
        HealthPrescriptionParam param = healthParam.getParam();
        List<SkuInfo> items = healthParam.getItems();
        RecomDoctorBO doctorInfo = healthParam.getDoctorInfo();
        RecomPatientBO patientInfo = healthParam.getPatientInfo();
        Integer agencyId = healthParam.getAgencyId();
        Long patientId = healthParam.getPatientId();
        Long doctorId = healthParam.getDoctorId();
        Long ucDoctorId = healthParam.getUcDoctorId();
        Long ucPatientId = healthParam.getUcPatientId();
        RecommendCureParamVO recommendCureParamVO = param.getRecommendCureParamVO();

        //生成序列号
        String serialNumber = SerialNumberUtil.genRecomNumber(PropertyValueConstants.MEDICATION_HEALTH_SERIAL_PRE, doctorInfo.getDepartmentId());
        DrHealthPrescription prescription = DrHealthPrescription.builder()
                .serialNumber(serialNumber)
                .doctorId(doctorId).doctorName(doctorInfo.getName())
                .patientId(ObjectUtil.isNull(patientId) ? 0L : patientId)
                .recomName(param.getRecomName()).agencyId(agencyId)
                .totalPrice(healthParam.getTotalPrice().intValue())
                .status(CommonConstant.DOCTOR_RECOM_STATUS_NOT_BUY)
                //用户中心id赋值
                .ucPatientId(ObjectUtil.isNull(ucPatientId) ? 0L : ucPatientId)
                .ucDoctorId(ucDoctorId)
                .build();
        setPatientInfo(param, patientInfo, prescription);
        prescription.setCreatedAt(new Date());
        prescription.setChangedAt(prescription.getCreatedAt());
        //设置辅助方类型
        if (Objects.equals(HealthMallConstant.SELF_STOREID, items.get(0).getStoreId())) {
            prescription.setProductType(HealthMallConstant.SELF_PRODUCT_TYPE);
        } else {
            prescription.setProductType(HealthMallConstant.THIRD_PRODUCT_TYPE);
        }
        //保存健康辅助方
        prescription.setBusinessId(bsUserDoctorDao.getBussinessIdByDoctorId(doctorId));

        // 处理就诊人
        recomUtil.checkAndSetPatientProfileId(param, prescription, ucDoctorId, patientId, ucPatientId);
        healthParam.setPatientProfileId(param.getPatientProfileId());

        Long consultId = null;
        Boolean pdBinding = NumberUtil.isGreater(NumberUtil.toBigDecimal(prescription.getUcPatientId()), BigDecimal.ZERO);
        if (BooleanUtil.isTrue(pdBinding)) {
            //获取问诊Id
/*            String consultKey = RedisKeyGenerator.genConsultKey(ucDoctorId, ucPatientId);
            String sessionId = RedisUtils.hget(consultKey, ConsultConstant.CONSULT_ID_KEY);
            if (StrUtil.isNotEmpty(sessionId)) {
                consultId = Long.valueOf(sessionId);
            } else {
                consultId = healthParam.getParam().getSessionId();
            }*/
            String key = String.format("consultIdForXuFang:%s:%s", ucDoctorId, ucPatientId);
            String consultIdStr = redisTemplate.opsForValue().get(key);
            if (StrUtil.isBlank(consultIdStr)) {
                consultId = cureConsultFeignClient.getConsultIdForXuFangV2(ucDoctorId, ucPatientId, ConsultSourceEnum.NEW_PRESCRIPTION.getValue(), param.getPatientProfileId());
                cn.hutool.core.lang.Assert.isTrue(consultId != null, () -> new com.drstrong.health.common.exception.BusinessException("发起问诊失败"));
                log.info("getAndNewConsultIdV2 consultIdForXuFang:{}", consultId);
                redisTemplate.opsForValue().set(key, consultId.toString(), 3, TimeUnit.MINUTES);
            } else {
                consultId = Long.valueOf(consultIdStr);
            }
            prescription.setSessionId(consultId);
        }

        prescription.setExpireAt(DateUtil.offsetHour(DateUtil.date(), healthPrescriptionExpireConfig));
        prescription.setInvalid(0);

        drHealthPrescriptionDao.save(prescription);

        ConsultMqMsg consultMqMsg = ConsultMqMsg.builder().recomType(AddCartRecomVO.HEALTH_TYPE).recomId(prescription.getId()).build();
        mqMessageHandler.sendDelyMsg(daWorkOrderTopic, "tagId_patient_payment_delay", MqDelayLevelEnum._30_MINUTE.getDelayLevel(), consultMqMsg);
        List<PrescriptionInstanceMedicationPolicy> medicationPolicies = Lists.newArrayListWithCapacity(items.size());
        //保存辅助方详情
        QuerySkuPolicyIdRequest request = new QuerySkuPolicyIdRequest();
        Set<String> codes = new HashSet<>(items.size());
        for (SkuInfo item : items) {
            DrHealthPrescriptionDetail detail = new DrHealthPrescriptionDetail();
            BeanUtils.copyProperties(item, detail);
            detail.setPrescriptionId(prescription.getId());
            detail.setCreatedAt(new Date());
            detail.setChangedAt(detail.getCreatedAt());
            drHealthPrescriptionDetailDao.save(detail);
            if (StrUtil.isNotEmpty(item.getActivityCode())) {
                codes.add(item.getActivityCode());
            } else {
                codes.add(item.getSkuCode());
            }
        }

        //保存联合处方关联以及联合处方政费用信息
        String parentSn = saveHealthPrescriptionRelation(prescription, agencyId, doctorInfo.getDepartmentId(), param);

        request.setCodeList(codes);
        Map<String, Long> skuPolicyIdMap = mallServicePlus.getSkuPolicyId(request);
        Map<String, List<CommonPolicyInfoResponse>> newPolicyInfoMap = recomUtil.getNewPolicyInfo(codes, ucDoctorId, null);
        items.forEach(item -> {
            //商品政策
            PrescriptionInstanceMedicationPolicy policy = buildPrescriptionInstanceMedicationPolicy(prescription, item, skuPolicyIdMap, newPolicyInfoMap);
            medicationPolicies.add(policy);
        });

        if (ObjectUtil.isNotNull(recommendCureParamVO)) {
            recommendCureParamVO.setConsultId(consultId);
            recomUtil.cacheTreatmentServiceFeeSettingLogAddRequest(param.getRecommendCureParamVO(), prescription.getId(), parentSn, prescription.getSerialNumber(), prescription.getUcPatientId(), prescription.getUcDoctorId(), PrescriptionBusinessTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue());
            recomUtil.saveTreatmentServiceFeeSettingLogAddRequest(prescription.getId(), consultId);
        }

        //保存政策关联
        prescriptionInstanceMedicationPolicyService.batchSaveMedicationPolicy(medicationPolicies);

        if (BooleanUtil.isTrue(pdBinding)) {
            //添加购物车处理
            mallPrescriptionHandler.sendHealthCartMsg(prescription);
        }

        String msgId = StrUtil.EMPTY;
        if (StrUtil.isEmpty(param.getParentSn()) && StrUtil.isNotEmpty(parentSn)) {
            //联合处方价格计算
            instanceServicePolicyService.calculationTreatmentPlanPrice(parentSn, Boolean.FALSE);
            param.setParentPreSn(parentSn);
            //自动续方不发送im消息
            if (BooleanUtil.isTrue(pdBinding) && (Objects.isNull(param.getAutoRequire()) || !param.getAutoRequire())) {
                MsgVO msgVO = sendPrescriptionByUserCenter(prescription, items, param, parentSn);
                msgId = msgVO.getMsgId();
                aiAgentUtil.savePreWaitBuyAiScene(prescription.getUcPatientId(), prescription.getUcDoctorId(), parentSn);
            }
        }
        if (ObjectUtil.equals(param.getHealthPreEntrance(), PrescriptionEventRecordConstant.SINGLE_HEALTH_PRE_ENTRANCE) && BooleanUtil.isTrue(pdBinding)) {
            sendHealthPrescriptionEventRecordMq(parentSn, prescription, items);
        }
        HealthPrescriptionResultVO result = new HealthPrescriptionResultVO();
        BeanUtils.copyProperties(prescription, result);
        IMSendResultDTO imSendResultDTO = new IMSendResultDTO();
        imSendResultDTO.setMessageId(msgId);
        result.setResultVO(imSendResultDTO);
        result.setParentSn(parentSn);
        resultList.add(result);
        //健康辅助方开具日志
        try {
            if (StrUtil.isEmpty(param.getParentSn()) && BooleanUtil.isTrue(pdBinding)) {
                logService.pushHealthPrescriptionLog(prescription);
            }
        } catch (Exception e) {
            log.info("开具健康辅助方日志失败：{}", prescription, e);
        }
        return parentSn;
    }

    private IMSendResultDTO sendPrescription(DrHealthPrescription prescription, List<SkuInfo> items) {
        HealthPresciptionSendBO sendBO = HealthPresciptionSendBO.builder()
                .prescriptionId(prescription.getId()).doctorId(prescription.getDoctorId())
                .patientId(prescription.getPatientId()).totalPrice(prescription.getTotalPrice())
                .build();
        try {
            List<HealthPresciptionSendItem> sendItems = new ArrayList<>();
            items.forEach(item -> {
                HealthPresciptionSendItem sendItem = new HealthPresciptionSendItem();
                BeanUtils.copyProperties(item, sendItem);
                sendItems.add(sendItem);
            });
            sendBO.setItems(sendItems);
            return imFeignClient.sendHealthPrescription(sendBO);
        } catch (Throwable e) {
            log.error("健康辅助方消息推送失败：error={}, sendBO={}", e.getMessage(), JSON.toJSONString(sendBO));
            return new IMSendResultDTO();
        }
    }


    private MsgVO sendPrescriptionByUserCenter(DrHealthPrescription prescription, List<SkuInfo> items, HealthPrescriptionParam param, String parentSn) {
        HealthSendVO sendVO = HealthSendVO.builder()
                .prescriptionId(prescription.getId()).doctorId(prescription.getDoctorId())
                .patientId(prescription.getPatientId()).totalPrice(prescription.getTotalPrice())
                .invalid(0)
                .buyFlag(0)
                .expireAt(com.drstrong.health.common.utils.DateUtil.parseDateToString(prescription.getExpireAt(), com.drstrong.health.common.utils.DateUtil.DATE_TIME_FORMAT))
                .expireStatus(-1)
                .patientName(param.getPatientName())
                .patientAge(param.getPatientAge())
                .patientAgeUnit(param.getPatientAgeUnit())
                .patientGender(param.getPatientGender())
                .parentInstanceSn(parentSn)
                .build();

        List<HealthPresciptionSendItem> sendItems = new ArrayList<>();
        items.forEach(item -> {
            HealthPresciptionSendItem sendItem = new HealthPresciptionSendItem();
            BeanUtils.copyProperties(item, sendItem);
            sendItems.add(sendItem);
        });

        String itemString = JSONArray.parseArray(JSON.toJSONString(sendItems)).toString();
        sendVO.setItems(itemString);

        CustomMessagePatientDoctorDTO patientDoctorDTO = new CustomMessagePatientDoctorDTO();
        patientDoctorDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        patientDoctorDTO.setFrom(String.valueOf(prescription.getUcDoctorId()));
        patientDoctorDTO.setFromType(UserTypeEnum.DOCTOR);
        patientDoctorDTO.setPatientId(prescription.getUcPatientId());
        patientDoctorDTO.setDoctorId(prescription.getUcDoctorId());
        patientDoctorDTO.setMsgType(MsgTypeEnum.HEALTH_RECOMMEND.getBusinessType());
        String jsonString = JSONObject.toJSONString(sendVO);
        // 添加上IM消息配置
        Map<String, Object> map = JSONObject.parseObject(jsonString, Map.class);
        Map<String, Object> settingBodyMap = recomUtil.buildSettingBodyMap();
        map.putAll(settingBodyMap);
        patientDoctorDTO.setData(map);
        patientDoctorDTO.setExtension(recomUtil.buildSettingExtMap());

        log.info("调用im发送健康辅助方：from:{}, to:{}", patientDoctorDTO.getFrom(), patientDoctorDTO.getPatientId());
        CommonResponse<MsgVO> commonResponse = imServiceApi.sendCustomMessageAndExtWithPatientDoctor(patientDoctorDTO);
        log.info("im发送健康辅助方response：code:{}, msg:{}", commonResponse.getCode(), commonResponse.getMsg());

        // 生成患者待支付待办 + 3天失效MQ
        patientBacklogHandler.sendCreatePrescriptionUnpaidBacklogMq(prescription.getUcPatientId(), prescription.getUcDoctorId(), parentSn);

        return commonResponse.getData();
    }

    /**
     * 供应链四期新增
     *
     * @param items
     * @param agencyId
     * @param doctorInfo
     * @throws BusinessException
     */
    private void checkInventory(List<SkuInfo> items, Integer agencyId, RecomDoctorBO doctorInfo) throws BusinessException {
        List<RecommendSkuInfo> recommendSkuInfoList = Lists.newArrayList();
        for (SkuInfo item : items) {
            recommendSkuInfoList.add(RecommendSkuInfo.builder()
                    .skuId(item.getSkuId())
                    .quantity(item.getQuantity())
                    .build());
        }
        DoctorVO doctorVO = doctorFacadePlus.selectByDoctorId(doctorInfo.getId());
        RecommendSkuRequest recommendSkuRequest = RecommendSkuRequest.builder()
                .agencyId(agencyId)
                .hospitalId(Optional.ofNullable(doctorVO).map(DoctorVO::getHospitalId).orElse(null))
                .cityId(doctorInfo.getCityId())
                .doctorId(doctorInfo.getId())
                .recommendSkuInfoList(recommendSkuInfoList)
                .build();
        List<RecommendSkuInfoVO> recommendSkuInfoVOList = productBussinessRemoteApi.checkProductStatus(recommendSkuRequest).getData();
        StringBuilder sb = new StringBuilder();
        for (RecommendSkuInfoVO recommendSkuInfoVO : recommendSkuInfoVOList) {
            if (RecommendSkuInfoVO.INVENTORY_SHORTED_YES.equals(recommendSkuInfoVO.getInventoryStatus())) {
                sb.append(recommendSkuInfoVO.getSkuName() + "药库存不足,请重新编辑药品数量");
            }
        }
        if (sb.length() > 0) {
            log.error("药品库存不足,detail:{}", sb.substring(0, sb.length() - 1));
            throw new BusinessException(ExceptionCodes.INSUFFICIENT_DRUG_INVENTORY, sb.substring(0, sb.length() - 1));
        }
    }

    @Deprecated
    private void checkInventory(List<SkuInfo> items, Integer agencyId) throws BusinessException {
        List<Map<String, Object>> paramList = new ArrayList<>();
        Map<Long, String> skuMap = new HashMap<>();
        for (SkuInfo item : items) {
            Map<String, Object> map = new HashMap<>();
            map.put("skuId", item.getSkuId().toString());
            map.put("num", item.getQuantity());
            map.put("agencyId", agencyId);
            paramList.add(map);
            skuMap.put(item.getSkuId(), item.getSkuName());
        }
        String goods = JSON.toJSONString(paramList);
        List<ProductInventoryBO> inventoryBOS = b2cFeignClient.inventory(goods, agencyId);
        StringBuilder sb = new StringBuilder();
        if (CollectionUtils.isNotEmpty(inventoryBOS)) {
            for (ProductInventoryBO bo : inventoryBOS) {
                if (ProductInventoryBO.SHORTED_YES.equals(bo.getShorted())) {
                    sb.append(skuMap.get(bo.getSkuId()) + " 库存不足，请重新编辑数量，");
                }
            }
        }
        if (sb.length() > 0) {
            throw new BusinessException(ExceptionCodes.INSUFFICIENT_DRUG_INVENTORY, sb.substring(0, sb.length() - 1));
        }
    }

    /**
     * 健康药品库存状态校验
     *
     * @param items
     * @param agencyId
     * @throws BusinessException
     */
    private void checkProductStatus(List<SkuInfo> items, RecomDoctorBO doctorInfo, Integer agencyId) throws BusinessException {
        if (CollectionUtils.isEmpty(items)) {
            return;
        }
        List<RecommendSkuInfo> recommendSkuInfoList = Lists.newArrayList();
        for (SkuInfo skuInfo : items) {
            recommendSkuInfoList.add(RecommendSkuInfo.builder()
                    .skuId(skuInfo.getSkuId())
                    .quantity(skuInfo.getQuantity())
                    .build());
        }
        DoctorVO doctorVO = doctorFacadePlus.selectByDoctorId(doctorInfo.getId());
        RecommendSkuRequest recommendSkuRequest = RecommendSkuRequest.builder()
                .agencyId(agencyId)
                .hospitalId(Optional.ofNullable(doctorVO).map(DoctorVO::getHospitalId).orElse(null))
                .cityId(doctorInfo.getCityId())
                .doctorId(doctorInfo.getId())
                .recommendSkuInfoList(recommendSkuInfoList)
                .build();
        List<RecommendSkuInfoVO> recommendSkuInfoVOList = productBussinessRemoteApi.checkProductStatus(recommendSkuRequest).getData();
        StringBuilder sb = new StringBuilder();
        for (RecommendSkuInfoVO recommendSkuInfoVO : recommendSkuInfoVOList) {
            if (RecommendSkuInfoVO.INVENTORY_SHORTED_YES.equals(recommendSkuInfoVO.getInventoryStatus())) {
                sb.append(recommendSkuInfoVO.getSkuName() + "药库存不足,请重新编辑药品数量");
            }
        }
        if (sb.length() > 0) {
            log.error("药品库存不足,detail:{}", sb.substring(0, sb.length() - 1));
            throw new BusinessException(ExceptionCodes.INSUFFICIENT_DRUG_INVENTORY, "库存不足,请更换药品");
        }

        /**
         * sku处于下架/禁售/屏蔽状态
         */
        List<RecommendSkuInfoVO> errorSkuList = recommendSkuInfoVOList.stream().filter(i -> i.getSkuStatus() == SkuStatusBO.STATUS_NORMAL
                || i.getSaleStatus().equals(RecommendSkuInfoVO.BAN_ON_SALE_YES)).collect(Collectors.toList());
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(errorSkuList) || items.size() != recommendSkuInfoVOList.size()) {
            log.error("存在已下架或失效药品:{}", errorSkuList);
            throw new BusinessException(ExceptionCodes.INSUFFICIENT_DRUG_INVENTORY, "药品已下架,请更换药品");
        }
    }

    /**
     * 获取健康药品最新的售价
     * isUnion = True 联合处方开具而来,无需套餐匹配
     *
     * @param items
     */
    private Long setNewestPrice(List<SkuInfo> items, Integer agencyId, Boolean isUnion) {
        if (CollectionUtils.isEmpty(items)) {
            return 0L;
        }
        Long totalPrice = 0L;
        if (Objects.nonNull(isUnion) && isUnion) {
            Map<Boolean, List<SkuInfo>> itemMap = items.stream().collect(groupingBy(s -> StrUtil.isNotEmpty(s.getActivityCode())));
            List<SkuInfo> skuInfos = itemMap.get(Boolean.TRUE);
            List<SkuInfo> packageSkuInfos = itemMap.get(Boolean.FALSE);
            if (CollectionUtil.isNotEmpty(skuInfos)) {
                MedicineDetailReq medicineDetailReq = MedicineDetailReq.builder()
                        .recommendSkuInfoList(skuInfos.stream().map(s -> RecommendSkuInfo.builder().skuId(s.getSkuId()).build()).collect(Collectors.toList()))
                        .enableCompatibleOld(Boolean.TRUE)
                        .agencyId(agencyId.longValue())
                        .build();
                List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(medicineDetailReq);
                Map<Long, MedicineDetailInfoVO> detailInfoMap = Stream.of(
                        medicineDetailInfoVOS.stream().collect(Collectors.toMap(MedicineDetailInfoVO::getSkuId, detail -> detail, (v1, v2) -> v1)),
                        medicineDetailInfoVOS.stream().collect(Collectors.toMap(MedicineDetailInfoVO::getOldSkuId, detail -> detail, (v1, v2) -> v1))
                ).flatMap(map -> map.entrySet().stream()).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (v1, v2) -> v1));
                for (SkuInfo item : skuInfos) {
                    MedicineDetailInfoVO medicineDetailInfoVO = detailInfoMap.get(item.getSkuId());
                    item.setSalePrice(medicineDetailInfoVO.getPrice().intValue());
                    item.setSkuCode(medicineDetailInfoVO.getSkuCode());
                    item.setActivityType(0);
                    item.setActivityCode(CharSequenceUtil.EMPTY);
                    totalPrice += medicineDetailInfoVO.getPrice() * item.getQuantity();
                }
            }
            if (CollectionUtil.isNotEmpty(packageSkuInfos)) {
                PackageDetailReq packageDetailReq = PackageDetailReq.builder()
                        .packageCodeList(packageSkuInfos.stream().map(SkuInfo::getActivityCode).collect(Collectors.toList()))
                        .build();
                List<PackageDetailResponse> packageDetailInfoList = mallServicePlus.getPackageDetailInfoList(packageDetailReq);
                Map<String, PackageDetailResponse> packageDetailResponseMap = packageDetailInfoList.stream().collect(toMap(PackageDetailResponse::getPackageCode, Function.identity()));
                for (SkuInfo item : packageSkuInfos) {
                    PackageDetailResponse packageDetailResponse = packageDetailResponseMap.get(item.getActivityCode());
                    if (Objects.isNull(packageDetailResponse)) {
                        continue;
                    }
                    PackageDetailResponse.PackageSkuInfo packageSkuInfo = packageDetailResponse.getPackageSkuInfo();
                    item.setSkuCode(packageSkuInfo.getSkuCode());
                    item.setSalePrice(packageSkuInfo.getPreferentialPrice().intValue());
                    item.setActivityCode(item.getActivityCode());
                    item.setActivitySkuQuantity(packageSkuInfo.getAmount());
                    item.setActivityType(1);
                    Long amount = packageDetailResponse.getPackagePrice() * (item.getQuantity() / packageSkuInfo.getAmount());
                    int count = item.getQuantity() % packageSkuInfo.getAmount();
                    if (count != 0) {
                        amount += count * packageSkuInfo.getPreferentialPrice();
                    }
                    totalPrice += amount;
                }
            }
        } else {
            List<RecommendSkuInfo> recommendSkuInfoList = Lists.newArrayList();
            for (SkuInfo item : items) {
                recommendSkuInfoList.add(RecommendSkuInfo.builder()
                        .skuId(item.getSkuId())
                        .quantity(item.getQuantity())
                        .build());
            }
            RecommendSkuRequest recommendSkuRequest = RecommendSkuRequest.builder()
                    .agencyId(agencyId)
                    .enableCompatibleOld(Boolean.FALSE)
                    .recommendSkuInfoList(recommendSkuInfoList)
                    .build();
            Map<String, ProductSkuInfoVO> productSkuInfoVOMap = productBussinessRemoteApi.getProductSkuInfo(recommendSkuRequest).getData().stream().collect(Collectors.toMap(ProductSkuInfoVO::joinSkuIdAndQuantity, Function.identity()));
            log.info("invoke getProductSkuInfo productSkuInfoVOMap:{}", JSON.toJSONString(productSkuInfoVOMap));
            for (SkuInfo item : items) {
                ProductSkuInfoVO productSkuInfoVO = productSkuInfoVOMap.get(String.join(StrUtil.DASHED, item.getSkuId().toString(), String.valueOf(item.getQuantity())));
                ProductSkuBO productSkuBO = productSkuInfoVO.getProductSkuBO();
                if (Objects.nonNull(productSkuBO)) {
                    BigDecimal salePrice = new BigDecimal(productSkuBO.getSalePrice());
                    item.setSalePrice(salePrice.intValue());
                    item.setActivityType(0);
                    item.setSkuCode(productSkuBO.getSkuCode());
                    item.setActivityCode(CharSequenceUtil.EMPTY);
                    if (StrUtil.isNotEmpty(productSkuBO.getActivityCode())) {
                        item.setActivityCode(productSkuBO.getActivityCode());
                        item.setActivitySkuQuantity(productSkuBO.getActivitySkuQuantity());
                        item.setActivityType(1);
                        Long packagePrice = new BigDecimal(productSkuBO.getPackagePrice()).longValue();
                        Long amount = packagePrice * (item.getQuantity() / productSkuBO.getActivitySkuQuantity());
                        int count = item.getQuantity() % productSkuBO.getActivitySkuQuantity();
                        if (count != 0) {
                            amount += count * salePrice.intValue();
                        }
                        totalPrice += amount;
                    } else {
                        totalPrice += salePrice.intValue() * item.getQuantity();
                    }
                }
            }
        }
        return totalPrice;
    }

    @Override
    public HealthPrescriptionDetailVO getDetail(Long prescriptionId) throws BusinessException {
        DrHealthPrescription prescription = drHealthPrescriptionDao.get(prescriptionId);
        if (prescription == null) {
            throw new BusinessException(BaseExceptionCodes.RECOM_NOT_EXIST, "健康辅助方不存在,id=" + prescriptionId);
        }
        List<DrHealthPrescriptionDetail> items = drHealthPrescriptionDetailDao.findByPrescriptionId(prescriptionId);
        HealthPrescriptionDetailVO detail = new HealthPrescriptionDetailVO();
        BeanUtils.copyProperties(prescription, detail);
        detail.setAgencyId(AgencyNewContant.getNameByCode(prescription.getAgencyId(), detail.getCreatedAt()));
        //获取sku信息
        MedicineDetailReq medicineDetailReq = MedicineDetailReq.builder()
                .recommendSkuInfoList(items.stream().map(s -> RecommendSkuInfo.builder().skuId(s.getSkuId()).build()).collect(Collectors.toList()))
                .enableCompatibleOld(Boolean.TRUE)
                .allowQueryLabelInfo(Boolean.TRUE)
                .agencyId(prescription.getAgencyId().longValue())
                .build();
        List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(medicineDetailReq);
        Map<Long, List<MedicineDetailInfoVO>> skuIdAndMedicineDetailInfoVOMap = medicineDetailInfoVOS.stream().collect(groupingBy(MedicineDetailInfoVO::getSkuId));
        Map<Long, List<MedicineDetailInfoVO>> oldSkuIdAndMedicineDetailInfoVOMap = medicineDetailInfoVOS.stream().collect(groupingBy(MedicineDetailInfoVO::getOldSkuId));
        List<SkuInfo> skuItems = Lists.newArrayList();
        for (DrHealthPrescriptionDetail item : items) {
            List<MedicineDetailInfoVO> infoVOS = skuIdAndMedicineDetailInfoVOMap.get(item.getSkuId());
            if (CollectionUtil.isEmpty(infoVOS)) {
                infoVOS = oldSkuIdAndMedicineDetailInfoVOMap.get(item.getSkuId());
            }
            if (CollectionUtil.isEmpty(infoVOS)) {
                continue;
            }
            MedicineDetailInfoVO detailInfoVO = infoVOS.iterator().next();
            SkuInfo skuItem = BeanUtil.copyProperties(item, SkuInfo.class);
            skuItem.setSpuCode(detailInfoVO.getSkuCode());
            skuItem.setSalePrice(detailInfoVO.getPrice().intValue());
            skuItem.setHealthPrice(new BigDecimal(detailInfoVO.getPrice().intValue()).divide(new BigDecimal(100)));
            skuItem.setSkuLabelInfoVOList(BeanUtil.copyToList(detailInfoVO.getSkuLabelInfoVOList(), SkuLabelInfoVO.class));
            skuItems.add(skuItem);
        }
        //计算最新总金额
        int totalPrice = skuItems.stream().filter(s -> StrUtil.isBlank(s.getActivityCode())).mapToInt(item -> item.getSalePrice() * item.getQuantity()).sum();
        List<SkuInfo> packageSkuInfoList = skuItems.stream().filter(s -> StrUtil.isNotBlank(s.getActivityCode())).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(packageSkuInfoList)) {
            PackageDetailReq req = PackageDetailReq.builder()
                    .packageCodeList(packageSkuInfoList.stream().map(SkuInfo::getActivityCode).distinct().collect(Collectors.toList()))
                    .needQueryUsage(Boolean.TRUE)
                    .allowQueryLabelInfo(Boolean.TRUE)
                    .build();
            Map<String, PackageDetailResponse> packageDetailResponseMap = mallServicePlus.getPackageDetailInfoList(req).stream().collect(toMap(PackageDetailResponse::getPackageCode, dto -> dto, (v1, v2) -> v1));
            AtomicReference<Long> finalTotalPrice = new AtomicReference<>(0L);
            for (SkuInfo skuInfo : packageSkuInfoList) {
                PackageDetailResponse packageDetailResponse = packageDetailResponseMap.get(skuInfo.getActivityCode());
                PackageDetailResponse.PackageSkuInfo packageSkuInfo = packageDetailResponse.getPackageSkuInfo();
                Integer quantity = skuInfo.getQuantity();
                Long amount = packageDetailResponse.getPackagePrice() * (quantity / packageSkuInfo.getAmount());
                int count = quantity % packageSkuInfo.getAmount();
                if (count != 0) {
                    amount += count * packageSkuInfo.getPreferentialPrice();
                }
                finalTotalPrice.set(finalTotalPrice.get() + amount);
            }
            totalPrice += finalTotalPrice.get();
        }
        detail.setTotalPrice(totalPrice);
        detail.setPrescriptionAmount(new BigDecimal(totalPrice).divide(new BigDecimal(100)));
        detail.setSkuItems(skuItems);
        // 售后信息
        List<OrderInfoDTO> orderInfoDtoList = mallOrderRemoteServicePlus.getOrderByPrescriptionId(prescription.getId(), 3);
        List<OrderInfoVO> orderInfoVOList = prescriptionService.buildOrderInfoVOList(orderInfoDtoList, prescription.getId(), 3);
        detail.setOrderInfoVOS(orderInfoVOList);
        List<PostSaleRelatedVO> postSaleRelatedVOList = prescriptionService.buildPostSaleRelatedVOList(orderInfoVOList, orderInfoDtoList, prescription.getId(), 3);
        detail.setPostSaleVOS(postSaleRelatedVOList);
        // 判断健康辅助方是否为联合处方，并且设置审核通过的标识
        buildParentSnAndAuditStatus(detail, prescriptionId);
        if (ObjectUtil.equal(detail.getStatus(), 1)) {
            detail.setExpireAt(null);
        }

/*        if (ObjectUtil.equals(UserUtil.getRole(), AccountTypeEnum.DOCTOR.getValue())) {
            //医生端app更新后不展示价格
            if (newIncomeModeProperties.checkNewIncomeModeVersion()) {
                detail.setPrescriptionAmount(null);
                detail.setTotalPrice(null);
            }
        } else if (ObjectUtil.equals(UserUtil.getRole(), AccountTypeEnum.PATIENT.getValue())) {
            detail.setPrescriptionAmount(null);
            detail.setTotalPrice(null);
        }*/
        detail.setLogoPath(prescriptionLogoUrl);

        // 处理就诊人
        detail.setPatientProfileId(prescription.getPatientProfileId());
        detail.setPatientProfileCommonVO(recomUtil.selectAndGetPatientProfileCommonVO(prescription.getUcPatientId(), prescription.getPatientProfileId(), null));

        return detail;
    }

    /**
     * 判断健康辅助方是否为联合处方，并且设置审核通过的标识
     */
    private void buildParentSnAndAuditStatus(HealthPrescriptionDetailVO detail, Long prescriptionId) {
        // 查询是否联合处方
        QuerySimpleByInstanceIdRequest querySimpleByInstanceIdRequest = QuerySimpleByInstanceIdRequest.builder().healthInstanceIdList(Lists.newArrayList(prescriptionId)).build();
        List<PrescriptionSimpleInstanceBO> prescriptionSimpleInstanceBOList = instanceRelationService.queryAllSimpleByInstanceId(querySimpleByInstanceIdRequest);
        String parentInstanceSn = CollectionUtil.isNotEmpty(prescriptionSimpleInstanceBOList) ? prescriptionSimpleInstanceBOList.get(0).getParentSn() : null;
        detail.setParentInstanceSn(parentInstanceSn);
        if (Objects.equals(Boolean.FALSE, detail.getHasParentInstanceSn())) {
            return;
        }
        // 查询联合处方的审核状态 如果仅有健康用品，默认审核通过，否则必须所有处方实例全部审核通过
        Set<Long> recommendIds = instanceRelationService.queryByParentInstanceSn(detail.getParentInstanceSn()).stream()
                .filter(prescriptionInstanceRelation -> ObjectUtil.notEqual(MedicationRecom.RECOM_TYPE_HEALTH, prescriptionInstanceRelation.getInstanceType()))
                .map(PrescriptionInstanceRelation::getInstanceId).collect(Collectors.toSet());
        if (CollUtil.isEmpty(recommendIds)) {
            detail.setAuditStatus(1);
            return;
        }
        boolean allMatch = recomAuditService.listRecomAuditLogByRecommendIds(recommendIds).stream().allMatch(recomAuditLog -> Objects.equals(1, recomAuditLog.getStatus()));
        detail.setAuditStatus(allMatch ? 1 : 0);
        // 设置续方按钮是否展示，如果包含西药，或者多个协定方，都可以续方，其余不让续方
        List<PrescriptionInstanceRelation> prescriptionInstanceRelationList = instanceRelationService.queryByParentInstanceSn(parentInstanceSn);
        Map<Integer, List<PrescriptionInstanceRelation>> recommendTypeInstanceBOListMap = prescriptionInstanceRelationList.stream().collect(groupingBy(PrescriptionInstanceRelation::getInstanceType));
        boolean hasWestern = recommendTypeInstanceBOListMap.containsKey(MedicationRecom.RECOM_TYPE_WESTERN);
        List<PrescriptionInstanceRelation> prescriptionDetailVOList = recommendTypeInstanceBOListMap.getOrDefault(MedicationRecom.RECOM_TYPE_CHINESE, Lists.newArrayList()).stream()
                .filter(detailVO -> ObjectUtil.equal(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue(), detailVO.getInstanceBusinessType())).collect(toList());
        boolean showRequireButtonFlag = hasWestern || prescriptionDetailVOList.size() > 1;
        detail.setShowRequireButton(showRequireButtonFlag ? 1 : 0);

        // 查询审核信息
        List<MedicationRequireInfoDTO> medicationRequireInfoDTOList = medicationRequireService.listMedicationRequireInfoByIdOrSnList(null, Sets.newHashSet(detail.getParentInstanceSn()));
        if (CollUtil.isEmpty(medicationRequireInfoDTOList)) {
            return;
        }
        MedicationRequireInfoDTO medicationRequireInfoDTO = medicationRequireInfoDTOList.get(0);
        detail.setRequire(medicationRequireInfoDTO.getRequire());
        detail.setRequireButton(medicationRequireInfoDTO.getRequireButton());
        detail.setFailReason(medicationRequireInfoDTO.getFailReason());
        detail.setApplyStatus(medicationRequireInfoDTO.getApplyStatus());

    }

    @Override
    public List<HealthPrescriptionVO> getHealthPrescriptionList(Set<Long> ids) {
        List<HealthPrescriptionVO> healthPrescriptionVOS = healthPrescriptionMapper.getList(ids);
        if (!CollectionUtils.isEmpty(healthPrescriptionVOS)) {
            List<HealthRecomDetailVO> details = healthPrescriptionMapper.getDetails(ids);
            Map<Long, List<HealthRecomDetailVO>> detailMap = details.stream().collect(Collectors.groupingBy(HealthRecomDetailVO::getPrescriptionId));
            healthPrescriptionVOS.forEach(healthPrescriptionVO -> {
                List<HealthRecomDetailVO> detailVOs = detailMap.get(healthPrescriptionVO.getPrescriptionId());
                // 设置价格
                detailVOs.forEach(healthRecomDetailVO -> healthRecomDetailVO.setSalePriceF2Y(BigDecimalUtil.F2Y(Long.valueOf(healthRecomDetailVO.getSalePrice()))));
                healthPrescriptionVO.setDetailVOS(detailVOs);
            });
        }
        return healthPrescriptionVOS;
    }

    @Override
    public List<HealthPrescriptionVO> getEffectiveHealthPrescriptionList(Set<Long> ids, boolean queryPolicyFlag) {
        List<HealthPrescriptionVO> healthPrescriptionVOS = healthPrescriptionMapper.getEffectiveHealthPrescriptionList(ids);
        if (!CollectionUtils.isEmpty(healthPrescriptionVOS)) {
            List<HealthRecomDetailVO> details = healthPrescriptionMapper.getDetails(ids);
            Map<Long, List<HealthRecomDetailVO>> detailMap = details.stream().collect(Collectors.groupingBy(HealthRecomDetailVO::getPrescriptionId));
            healthPrescriptionVOS.forEach(healthPrescriptionVO -> {
                List<HealthRecomDetailVO> detailVOs = detailMap.get(healthPrescriptionVO.getPrescriptionId());
                // 设置价格
                detailVOs.forEach(healthRecomDetailVO -> healthRecomDetailVO.setSalePriceF2Y(BigDecimalUtil.F2Y(Long.valueOf(healthRecomDetailVO.getSalePrice()))));
                healthPrescriptionVO.setDetailVOS(detailVOs);
            });
        }
        if (queryPolicyFlag) {
            buildRecommendPolicyInfo(healthPrescriptionVOS);
        }
        return healthPrescriptionVOS;
    }

    private void buildRecommendPolicyInfo(List<HealthPrescriptionVO> healthPrescriptionVOS) {
        // 1.查询健康辅助方sku明细
        Set<String> prescriptionSnList = healthPrescriptionVOS.stream().map(HealthPrescriptionVO::getSerialNumber).collect(Collectors.toSet());
        // 2.获取处方中满足套餐的skuId
        Map<String, Map<Long, String>> recommendSnSkuIdPackageCodeMap = prescriptionInstanceMedicationPolicyService.getPolicyListByInstanceSnList(prescriptionSnList).stream()
                .filter(prescriptionInstanceMedicationPolicy -> Objects.equals(6, prescriptionInstanceMedicationPolicy.getBusinessType()))
                .collect(groupingBy(PrescriptionInstanceMedicationPolicy::getInstanceSn, toMap(PrescriptionInstanceMedicationPolicy::getSkuId, PrescriptionInstanceMedicationPolicy::getBusinessCode, (v1, v2) -> v1)));
        // 3.设值
        healthPrescriptionVOS.forEach(mallPrescriptionCartVO -> {
            if (!recommendSnSkuIdPackageCodeMap.containsKey(mallPrescriptionCartVO.getSerialNumber())) {
                return;
            }
            Map<Long, String> skuIdPackageCodeMap = recommendSnSkuIdPackageCodeMap.get(mallPrescriptionCartVO.getSerialNumber());
            mallPrescriptionCartVO.getDetailVOS().forEach(mallPrescriptionVO -> {
                // 获取处方中的 skuId 和套餐编码
                mallPrescriptionVO.setActivityPackageCode(skuIdPackageCodeMap.get(mallPrescriptionVO.getSkuId()));
            });
        });
    }

    @Override
    public List<MallPrescriptionDTO> getMallHealthPrescriptionList(Set<Long> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return Lists.newArrayList();
        }
        List<HealthPrescriptionVO> healthPrescriptionVOS = healthPrescriptionMapper.getList(ids);
        if (CollectionUtils.isEmpty(healthPrescriptionVOS)) {
            return Lists.newArrayList();
        }
        List<MallPrescriptionDTO> mallPrescriptionDTOList = BeanUtil.copyToList(healthPrescriptionVOS, MallPrescriptionDTO.class);
        if (!CollectionUtils.isEmpty(mallPrescriptionDTOList)) {
            List<HealthRecomDetailVO> details = healthPrescriptionMapper.getDetails(ids);
            Map<Long, List<HealthRecomDetailVO>> detailMap = details.stream().collect(Collectors.groupingBy(HealthRecomDetailVO::getPrescriptionId));
            mallPrescriptionDTOList.forEach(mallPrescriptionDTO -> {
                mallPrescriptionDTO.setRecomType(MallPrescriptionDTO.HEALTH_PRESCRIPTION_TYPE);
                List<HealthRecomDetailVO> detailVOs = detailMap.get(mallPrescriptionDTO.getPrescriptionId());
                List<MallPrescriptionDTO.MallPrescriptionSkuDTO> mallPrescriptionSkuDTOList = BeanUtil.copyToList(detailVOs, MallPrescriptionDTO.MallPrescriptionSkuDTO.class);
                mallPrescriptionDTO.setSkuList(mallPrescriptionSkuDTOList);
            });
        }
        return mallPrescriptionDTOList;
    }

    @Override
    public List<DrHealthPrescriptionDetail> getHealthPrescriptionDetail(Long id) {
        return drHealthPrescriptionDetailDao.findByPrescriptionId(id);
    }

    @Override
    public PageVO<HealthPrescriptionProductVO> getMyHealthPrescription(Long patientId, Boolean isBought, Integer pageNum, Integer pageSize) {
        List<HealthPrescriptionProductVO> result = new ArrayList<>();
        Page<Long> pageParam = new Page<>(pageNum, pageSize);
        IPage<Long> idPages = healthPrescriptionMapper.getMyHealthPrescriptionId(pageParam, patientId, isBought);
        if (CollectionUtils.isEmpty(idPages.getRecords())) {
            return PageVO.newBuilder()
                    .pageNo((int) idPages.getPages())
                    .pageSize((int) idPages.getSize())
                    .totalCount((int) idPages.getTotal())
                    .result(result)
                    .build();
        }
        List<HealthPrescriptionProductVO> myHealthPrescription = healthPrescriptionMapper.getMyHealthPrescription(idPages.getRecords());
        recomUtil.commonFillPatientProfileVO(myHealthPrescription);
        result = this.dealProductNameList(myHealthPrescription);
        return PageVO.newBuilder()
                .pageNo((int) idPages.getPages())
                .pageSize((int) idPages.getSize())
                .totalCount((int) idPages.getTotal())
                .result(result)
                .build();
    }


    @Override
    public PageVO<HealthPrescriptionProductVO> getMyHealthPrescriptionByUserCenter(Long patientId, Integer isBought, Integer pageNum, Integer pageSize) {
        List<HealthPrescriptionProductVO> result = new ArrayList<>();
        Page<Long> pageParam = new Page<>(pageNum, pageSize);
        IPage<Long> idPages = healthPrescriptionMapper.getMyHealthPrescriptionIdByUserCenter(pageParam, patientId, isBought);
        if (CollectionUtils.isEmpty(idPages.getRecords())) {
            return PageVO.newBuilder()
                    .pageNo((int) idPages.getCurrent())
                    .pageSize((int) idPages.getSize())
                    .totalCount((int) idPages.getTotal())
                    .result(result)
                    .build();
        }
        List<HealthPrescriptionProductVO> myHealthPrescription = healthPrescriptionMapper.getMyHealthPrescription(idPages.getRecords());
        recomUtil.commonFillPatientProfileVO(myHealthPrescription);
        result = dealProductNameList(myHealthPrescription);

        // 判断健康辅助方是否为联合处方，并且设置审核通过的标识
        buildParentSnAndAuditStatus(result, idPages.getRecords());

        return PageVO.newBuilder()
                .pageNo((int) idPages.getCurrent())
                .pageSize((int) idPages.getSize())
                .totalCount((int) idPages.getTotal())
                .result(result)
                .build();
    }

    /**
     * 获取健康辅助方列表不分页
     *
     * @param ucPatientId
     * @param isBought
     * @return
     */
    @Override
    public List<HealthPrescriptionProductVO> getMyHealthPrescriptionByUserCenterList(Long ucPatientId, Integer isBought, Long ucDoctorId) {
        List<HealthPrescriptionProductVO> result = new ArrayList<>();
        List<Long> idList = healthPrescriptionMapper.getMyHealthPrescriptionIdByUserCenterList(ucPatientId, isBought, ucDoctorId);
        if (CollectionUtils.isEmpty(idList)) {
            return Lists.newArrayList();
        }
        List<HealthPrescriptionProductVO> myHealthPrescription = healthPrescriptionMapper.getMyHealthPrescription(idList);
        recomUtil.commonFillPatientProfileVO(myHealthPrescription);
        result = dealProductNameList(myHealthPrescription);

        // 判断健康辅助方是否为联合处方，并且设置审核通过的标识
        buildParentSnAndAuditStatus(result, idList);
        return result;
    }

    private void buildParentSnAndAuditStatus(List<HealthPrescriptionProductVO> result, List<Long> prescriptionIds) {
        // 1.查询联合处方的信息
        QuerySimpleByInstanceIdRequest querySimpleByInstanceIdRequest = QuerySimpleByInstanceIdRequest.builder().healthInstanceIdList(prescriptionIds).build();
        List<PrescriptionSimpleInstanceBO> prescriptionSimpleInstanceBOList = instanceRelationService.queryAllSimpleByInstanceId(querySimpleByInstanceIdRequest);
        Map<Long, String> instanceIdParentSnMap = prescriptionSimpleInstanceBOList.stream()
                .collect(toMap(PrescriptionSimpleInstanceBO::getInstanceId, PrescriptionSimpleInstanceBO::getParentSn, (v1, v2) -> v1));
        // 2.查询联合处方关联的所有处方实例，健康辅助方除外
        Map<String, Set<Long>> parentSnInstanceIdListMap = instanceRelationService.listByParentSn(Sets.newHashSet(instanceIdParentSnMap.values())).stream()
                .filter(prescriptionInstanceRelation -> ObjectUtil.notEqual(MedicationRecom.RECOM_TYPE_HEALTH, prescriptionInstanceRelation.getInstanceType()))
                .collect(Collectors.groupingBy(PrescriptionInstanceRelation::getParentSn, Collectors.mapping(PrescriptionInstanceRelation::getInstanceId, Collectors.toSet())));
        // 3.查询中西药处方的审核信息
        Set<Long> allRecommendIds = parentSnInstanceIdListMap.values().stream().flatMap(Collection::stream).collect(Collectors.toSet());
        Map<Long, Integer> recommendIdStatusMap = recomAuditService.listRecomAuditLogByRecommendIds(allRecommendIds).stream()
                .collect(toMap(RecomAuditLog::getRecomId, RecomAuditLog::getStatus, (v1, v2) -> v1));
        // 4.组装数据
        result.forEach(healthPrescriptionProductVO -> {
            healthPrescriptionProductVO.setRecomType(MedicationRecom.RECOM_TYPE_HEALTH);
            healthPrescriptionProductVO.setParentInstanceSn(instanceIdParentSnMap.get(healthPrescriptionProductVO.getId()));
            if (ObjectUtil.notEqual(Boolean.TRUE, healthPrescriptionProductVO.getHasParentInstanceSn())) {
                return;
            }
            // 联合处方，判断关联的中西药处方的审核状态
            if (!parentSnInstanceIdListMap.containsKey(healthPrescriptionProductVO.getParentInstanceSn())) {
                healthPrescriptionProductVO.setAuditStatus(1);
                return;
            }
            boolean allMatch = parentSnInstanceIdListMap.get(healthPrescriptionProductVO.getParentInstanceSn()).stream().allMatch(instanceId -> ObjectUtil.equals(1, recommendIdStatusMap.get(instanceId)));
            healthPrescriptionProductVO.setAuditStatus(allMatch ? 1 : 0);
        });
        // 5.设置联合处方时，健康辅助方的续方标识
        Set<String> parentInstanceSnList = result.stream().filter(HealthPrescriptionProductVO::getHasParentInstanceSn).map(HealthPrescriptionProductVO::getParentInstanceSn).collect(Collectors.toSet());
        Map<String, MedicationRequireInfoDTO> parentSnInfoMap = medicationRequireService.listMedicationRequireInfoByIdOrSnList(null, parentInstanceSnList).stream().collect(toMap(MedicationRequireInfoDTO::getParentInstanceSn, dto -> dto, (v1, v2) -> v1));
        result.forEach(healthPrescriptionProductVO -> {
            if (!healthPrescriptionProductVO.getHasParentInstanceSn()) {
                return;
            }
            // 设置续方按钮是否展示，如果包含西药，或者多个协定方，都可以续方，其余不让续方
            List<PrescriptionInstanceRelation> prescriptionInstanceRelationList = instanceRelationService.queryByParentInstanceSn(healthPrescriptionProductVO.getParentInstanceSn());
            Map<Integer, List<PrescriptionInstanceRelation>> recommendTypeInstanceBOListMap = prescriptionInstanceRelationList.stream().collect(groupingBy(PrescriptionInstanceRelation::getInstanceType));
            boolean hasWestern = recommendTypeInstanceBOListMap.containsKey(MedicationRecom.RECOM_TYPE_WESTERN);
            List<PrescriptionInstanceRelation> prescriptionDetailVOList = recommendTypeInstanceBOListMap.getOrDefault(MedicationRecom.RECOM_TYPE_CHINESE, Lists.newArrayList()).stream()
                    .filter(detailVO -> ObjectUtil.equal(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue(), detailVO.getInstanceBusinessType())).collect(toList());
            boolean showRequireButtonFlag = hasWestern || prescriptionDetailVOList.size() > 1;
            healthPrescriptionProductVO.setShowRequireButton(showRequireButtonFlag ? 1 : 0);
            healthPrescriptionProductVO.setShowReapplyButton(showRequireButtonFlag ? 1 : 0);
            // 设置续方信息
            MedicationRequireInfoDTO medicationRequireInfoDTO = parentSnInfoMap.get(healthPrescriptionProductVO.getParentInstanceSn());
            if (ObjectUtil.isNull(medicationRequireInfoDTO)) {
                return;
            }
            healthPrescriptionProductVO.setRequire(medicationRequireInfoDTO.getRequire());
            healthPrescriptionProductVO.setRequireButton(medicationRequireInfoDTO.getRequireButton());
            healthPrescriptionProductVO.setFailReason(medicationRequireInfoDTO.getFailReason());
            healthPrescriptionProductVO.setApplyStatus(medicationRequireInfoDTO.getApplyStatus());
            //续方申请记录不为空，要展示申请记录
            healthPrescriptionProductVO.setWhetherShow(Boolean.TRUE);

        });
        // 6.查询治疗方案or用药建议
        Map<String, Integer> unionPrescriptionInnerTypeMap = recomUtil.queryUnionPrescriptionInnerType(parentInstanceSnList);
        if (ObjectUtil.isNotEmpty(unionPrescriptionInnerTypeMap)) {
            result.forEach(healthPrescriptionProductVO -> {
                healthPrescriptionProductVO.setUnionPrescriptionInnerType(unionPrescriptionInnerTypeMap.get(healthPrescriptionProductVO.getParentInstanceSn()));
            });
        }
    }


    @Override
    public PageVO<HealthPrescriptionProductVO> getMyHealthPrescription(Long patientId, Integer isBought, Integer pageNum, Integer pageSize) {
        List<HealthPrescriptionProductVO> result = new ArrayList<>();
        Page<Long> pageParam = new Page<>(pageNum, pageSize);
        IPage<Long> idPages = healthPrescriptionMapper.getHealthPrescriptionId(pageParam, patientId, isBought);
        if (CollectionUtils.isEmpty(idPages.getRecords())) {
            return PageVO.newBuilder()
                    .pageNo((int) idPages.getCurrent())
                    .pageSize((int) idPages.getSize())
                    .totalCount((int) idPages.getTotal())
                    .result(result)
                    .build();
        }
        List<HealthPrescriptionProductVO> myHealthPrescription = healthPrescriptionMapper.getMyHealthPrescription(idPages.getRecords());

        List<Long> collect = myHealthPrescription.stream().map(HealthPrescriptionProductVO::getUcPatientId).distinct().collect(toList());

        List<PatientProfileCommonVO> patientProfileCommonVOS = recomUtil.listPatientProfileCommonBatch(null, collect);


        recomUtil.commonFillPatientProfileVO(myHealthPrescription);
        result = dealProductNameList(myHealthPrescription);

        result.stream().forEach(vo -> {
            vo.setPatientProfileCommonVO(recomUtil.getPatientProfileCommonVO(vo.getUcPatientId(), vo.getPatientProfileId(), patientProfileCommonVOS));
        });

        return PageVO.newBuilder()
                .pageNo((int) idPages.getCurrent())
                .pageSize((int) idPages.getSize())
                .totalCount((int) idPages.getTotal())
                .result(result)
                .build();
    }

    @Override
    public PageVO<HealthPrescriptionProductVO> getMyHealthPrescriptionByUserCenterV2(Long ucPatientId, Boolean isBought, Integer pageNum, Integer pageSize) {
        List<HealthPrescriptionProductVO> result = new ArrayList<>();
        Page<Long> pageParam = new Page<>(pageNum, pageSize);
        IPage<HealthPrescriptionProductVO> myHealthPrescription = healthPrescriptionMapper.getMyHealthPrescriptionByPage(pageParam, ucPatientId, isBought);
        if (CollectionUtils.isEmpty(myHealthPrescription.getRecords())) {
            return PageVO.newBuilder()
                    .pageNo((int) myHealthPrescription.getPages())
                    .pageSize((int) myHealthPrescription.getSize())
                    .totalCount((int) myHealthPrescription.getTotal())
                    .result(result)
                    .build();
        }
        Map<Long, List<HealthPrescriptionProductVO>> collectById = Optional.ofNullable(myHealthPrescription.getRecords())
                .orElse(new ArrayList<>())
                .stream()
                .collect(Collectors.groupingBy(HealthPrescriptionProductVO::getId));
        for (Map.Entry<Long, List<HealthPrescriptionProductVO>> entry : collectById.entrySet()) {
            List<HealthPrescriptionProductVO> healthPrescriptionProductVOList = entry.getValue();
            Set<String> productNames = new HashSet<>();
            HealthPrescriptionProductVO healthPrescriptionProductVO = healthPrescriptionProductVOList.get(0);
            for (HealthPrescriptionProductVO vo : healthPrescriptionProductVOList) {
                productNames.add(vo.getCommonName());
            }
            healthPrescriptionProductVO.setProductNames(new ArrayList<>(productNames));
            result.add(healthPrescriptionProductVO);
        }

        List<HealthPrescriptionProductVO> collect = result.stream().sorted(Comparator.comparing(HealthPrescriptionProductVO::getCreatedAt).reversed()).collect(Collectors.toList());

        return PageVO.newBuilder()
                .pageNo((int) myHealthPrescription.getPages())
                .pageSize((int) myHealthPrescription.getSize())
                .totalCount((int) myHealthPrescription.getTotal())
                .result(collect)
                .build();
    }


    @Override
    public void deleteHealthPrescription(Long recomId) {
        DrHealthPrescription drHealthPrescription = drHealthPrescriptionDao.get(recomId);
        drHealthPrescription.setStatus(5);
        drHealthPrescription.setChangedAt(new Date());
        drHealthPrescriptionDao.update(drHealthPrescription);
    }

    @Override
    public void updateHealthPrescription(List<Long> ids, Integer status) {
        log.info("更新辅助方状态 ,当删除状态时发送失效工单：{}", status);
        if (5 == status) {
            for (Long id : ids) {
                try {
                    DrHealthPrescription recomVO = drHealthPrescriptionDao.getHealthRecomById(id);
                    DoctorAssistantMqMsg workOrderMqMsg = DoctorAssistantMqMsg.builder().eventId(EventIdConstant.TIME_OUT_RECOM_NOT_BUY)
                            .businessId(recomVO.getSerialNumber()).build();
                    workOrderMqMsg.setDoctorId(recomVO.getDoctorId());
                    workOrderMqMsg.setPatientId(recomVO.getPatientId());
                    mqMessageHandler.sendDelyMsg(daWorkOrderTopic, "tagId_work_order_expire", 0, workOrderMqMsg);
                } catch (Exception e) {
                    log.error("生成作废工单异常：" + e.getMessage());
                }
            }
        }
        healthPrescriptionMapper.update(ids, status);

        if (ObjectUtil.equals(status, 1)) {
            //联合处方购买状态修改
            updateUnionPrescriptionBuyState(ids);
        }
    }


    @Override
    public void updateHealthPrescriptionPrice(Long skuId, Integer price) {
        List<Long> longs = healthPrescriptionMapper.selectNoPayList(skuId);
        if (!CollectionUtils.isEmpty(longs)) {
            healthPrescriptionMapper.updatePrice(longs, price);
        }
        return;
    }

    @Override
    public List<HealthPrescriptionInfoVO> getInfo(Set<Long> prescriptionIds) {
        List<HealthPrescriptionInfoVO> healthPrescriptionVOS = new ArrayList<>();
        List<DrHealthPrescription> drHealthPrescriptions = healthPrescriptionMapper.selectBatchIds(prescriptionIds);
        if (CollectionUtils.isNotEmpty(drHealthPrescriptions)) {
            drHealthPrescriptions.forEach(drHealthPrescription -> {
                HealthPrescriptionInfoVO healthPrescriptionVO = new HealthPrescriptionInfoVO();
                BeanUtils.copyProperties(drHealthPrescription, healthPrescriptionVO);
                healthPrescriptionVO.setPrescriptionId(drHealthPrescription.getId());
                healthPrescriptionVOS.add(healthPrescriptionVO);
            });
        }
        return healthPrescriptionVOS;
    }

    @Override
    public HealthPrescriptionDetailVO getDetailByNote(String serialNumber) throws BusinessException {
        DrHealthPrescription prescription = this.healthPrescriptionMapper.getByPrescriptionNote(serialNumber);
        AssertUtils.notNull(prescription, "处方不存在");
        return getDetail(prescription.getId());
    }

    public List<HealthPrescriptionProductVO> dealProductNameList(List<HealthPrescriptionProductVO> myHealthPrescription) {
        List<HealthPrescriptionProductVO> result = new ArrayList<>();
        //将健康辅助方按处方id分组
        Map<Long, List<HealthPrescriptionProductVO>> collectById = Optional.ofNullable(myHealthPrescription)
                .orElse(new ArrayList<>())
                .stream()
                .collect(Collectors.groupingBy(HealthPrescriptionProductVO::getId));
        //将同一个处方id的List全部药品名称放入List中第一个，并加入最终的健康辅助方集合
        for (Map.Entry<Long, List<HealthPrescriptionProductVO>> entry : collectById.entrySet()) {
            List<HealthPrescriptionProductVO> healthPrescriptionProductVOList = entry.getValue();
            HealthPrescriptionProductVO healthPrescriptionProductVO = healthPrescriptionProductVOList.get(0);
            Set<String> productNames = new HashSet<>();
            for (HealthPrescriptionProductVO vo : healthPrescriptionProductVOList) {
                productNames.add(vo.getCommonName());
            }
            healthPrescriptionProductVO.setProductNames(new ArrayList<>(productNames));
            result.add(healthPrescriptionProductVO);
        }
        List<HealthPrescriptionProductVO> collect = result.stream().sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt())).collect(Collectors.toList());
        collect.forEach(i -> {
            if (Objects.nonNull(i.getAgencyId())) {
                i.setAgencyName(AgencyNewContant.getNameByCode(i.getAgencyId(), i.getCreatedAt()));
            }
        });
        return collect;
    }

    @Override
    public PageVO<HealthPrescriptionProductVO> getHealthPrescriptionListByPatientAndDoctor(PrescriptionDTO prescriptionDTO, PageParamVO pageParamVO) {
        AssertUtils.notNull(prescriptionDTO, ResultStatus.PARAM_ERROR.getMessage());
        AssertUtils.notNull(pageParamVO, ResultStatus.PARAM_ERROR.getMessage());
        //获取健康辅助方
        Page<Long> pageParam = new Page<>(pageParamVO.getPage(), pageParamVO.getNum());
        List<Integer> recommendStatusList = RecommendBuyMedicineStatusEnum.getStatusListByCode(prescriptionDTO.getRecomStatus());
        IPage<HealthPrescriptionProductVO> healthPrescriptionPage = healthPrescriptionMapper.getListByPatientAndDoctorAndRecommendStatus(pageParam, prescriptionDTO, recommendStatusList);
        List<HealthPrescriptionProductVO> myHealthPrescription = healthPrescriptionPage.getRecords();
        if (CollUtil.isEmpty(myHealthPrescription)) {
            return PageVO.newBuilder()
                    .pageNo(pageParamVO.getPage())
                    .pageSize(pageParamVO.getNum())
                    .totalCount((int) healthPrescriptionPage.getTotal())
                    .result(Lists.newArrayList())
                    .build();
        }

        List<Long> prescriptionIds = Lists.newArrayListWithCapacity(myHealthPrescription.size());
        myHealthPrescription.forEach(i -> {
            if (Objects.nonNull(i.getAgencyId())) {
                i.setAgencyName(AgencyNewContant.getNameByCode(i.getAgencyId(), i.getCreatedAt()));
            }
            prescriptionIds.add(i.getId());
            // 设置commonName字段，因为老客户端代码中取值逻辑不一样，所以后端临时兼容一下，取productNames字段的首位
            i.setCommonName(CollectionUtil.getFirst(i.getProductNames()));
        });

        // 设置健康辅助方的售后状态和订单id
        settingHealthPrescriptionPostSaleStatusAndOrderId(myHealthPrescription);

        // 设置联合处方标识
        buildSetParentSnAndAuditStatus(myHealthPrescription, prescriptionIds);

        // 设置临观标识
        buildActivityFlag(myHealthPrescription);

        // 处理就诊人  列表
        List<Long> ucPatientIds = myHealthPrescription.stream().map(HealthPrescriptionProductVO::getUcPatientId).distinct().collect(toList());
        List<PatientProfileCommonVO> profileCommonVOS = recomUtil.listPatientProfileCommonBatch(null, ucPatientIds);
        myHealthPrescription.forEach(s -> s.setPatientProfileCommonVO(recomUtil.getPatientProfileCommonVO(s.getUcPatientId(), s.getPatientProfileId(), profileCommonVOS)));

        return PageVO.newBuilder()
                .pageNo(pageParamVO.getPage())
                .pageSize(pageParamVO.getNum())
                .totalCount((int) healthPrescriptionPage.getTotal())
                .result(myHealthPrescription)
                .build();
    }

    private void buildActivityFlag(List<HealthPrescriptionProductVO> myHealthPrescription) {
        Set<String> serialNumberList = myHealthPrescription.stream().map(HealthPrescriptionProductVO::getSerialNumber).collect(toSet());
        Map<String, Integer> serialNumberActivityFlagMap = activityTemplateService.listActivityIdBySerialNumber(serialNumberList);
        myHealthPrescription.forEach(healthPrescriptionProductVO -> healthPrescriptionProductVO.setActivityFlag(serialNumberActivityFlagMap.getOrDefault(healthPrescriptionProductVO.getSerialNumber(), 0)));
    }

    private void buildSetParentSnAndAuditStatus(List<HealthPrescriptionProductVO> myHealthPrescription, List<Long> prescriptionIds) {
        // 1.查询联合处方的信息
        QuerySimpleByInstanceIdRequest querySimpleByInstanceIdRequest = QuerySimpleByInstanceIdRequest.builder().healthInstanceIdList(prescriptionIds).build();
        Map<Long, String> instanceIdParentSnMap = instanceRelationService.queryAllSimpleByInstanceId(querySimpleByInstanceIdRequest).stream()
                .collect(toMap(PrescriptionSimpleInstanceBO::getInstanceId, PrescriptionSimpleInstanceBO::getParentSn, (v1, v2) -> v1));
        // 2.组装数据
        myHealthPrescription.forEach(healthPrescriptionProductVO -> {
            healthPrescriptionProductVO.setRecomType(MedicationRecom.RECOM_TYPE_HEALTH);
            healthPrescriptionProductVO.setParentInstanceSn(instanceIdParentSnMap.get(healthPrescriptionProductVO.getId()));
        });
    }

    @Override
    public List<HealthPrescriptionProductVO> getHealthPrescriptionListByIdList(List<Long> idList) {
        List<HealthPrescriptionProductVO> healthPrescriptionProductVoList = new ArrayList<>();
        if (CollUtil.isNotEmpty(idList)) {
            healthPrescriptionProductVoList = healthPrescriptionMapper.getListByIdList(idList);
            recomUtil.commonFillPatientProfileVO(healthPrescriptionProductVoList);
            //处理健康辅方药品
            healthPrescriptionProductVoList = this.dealProductNameList(healthPrescriptionProductVoList);
            // 设置健康辅助方的售后状态和订单id
            settingHealthPrescriptionPostSaleStatusAndOrderId(healthPrescriptionProductVoList);
        }
        return healthPrescriptionProductVoList;
    }

    private void settingHealthPrescriptionPostSaleStatusAndOrderId(List<HealthPrescriptionProductVO> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        List<Long> ids = list.stream().map(HealthPrescriptionProductVO::getId).distinct().collect(Collectors.toList());
        // 获取健康辅助方订单信息
        Map<Long, Integer> postSaleStatusMap;
        List<RecomOrderStatusVO> healthOrderInfoList;
        if (healthMallConfig.getRecommendAddToMallCart()) {
            List<OrderStatusVO> orderStatusVOList = orderRemoteService.getOrderInfoByRecomId(Sets.newHashSet(ids), PrescriptionTypeEnum.HEALTH_TYPE.getCode());
            healthOrderInfoList = cn.hutool.core.bean.BeanUtil.copyToList(orderStatusVOList, RecomOrderStatusVO.class);
            postSaleStatusMap = orderRemoteService.getHealthPrescriptionPostSaleStatusInfo(ids);
        } else {
            healthOrderInfoList = this.b2cFeignClient.healthOrderStatusAll(Sets.newHashSet(ids));
            postSaleStatusMap = cmsFeignClient.getHealthPrescriptionPostSaleStatusInfo(ids);
        }
        Map<Long, List<RecomOrderStatusVO>> recomIdOrderIdMap = Maps.newHashMap();
        if (!CollectionUtils.isEmpty(healthOrderInfoList)) {
            recomIdOrderIdMap = healthOrderInfoList.stream().filter(recomOrderStatusVO -> Objects.nonNull(recomOrderStatusVO.getOrderId()))
                    .collect(Collectors.groupingBy(RecomOrderStatusVO::getRecomId));
        }
        for (HealthPrescriptionProductVO vo : list) {
            Long healthPrescriptionId = vo.getId();
            // 1、设置是否退款，是否发生售后
            if (postSaleStatusMap != null) {
                Integer postSaleStatus = postSaleStatusMap.get(healthPrescriptionId);
                // 是否售后，大于0不等于3
                if (Objects.nonNull(postSaleStatus) && postSaleStatus > 0 && !Objects.equals(postSaleStatus, PostsaleStatusEnum.CANCELLED.getCode())) {
                    vo.setRefundStatus(YesNoEnum.YES.getValue());
                }

                // 是否退款,2 4 5
                boolean haveRefunded = Objects.nonNull(postSaleStatus) && (Objects.equals(postSaleStatus, PostsaleStatusEnum.RECEIVED_REFUND.getCode())
                        || Objects.equals(postSaleStatus, PostsaleStatusEnum.NO_RECEIVED_REFUND.getCode()));
                if (haveRefunded) {
                    vo.setHaveRefunded(YesNoEnum.YES.getValue());
                }
            }

            // 2、设置订单id
            if (recomIdOrderIdMap != null) {
                List<Long> orderIds = recomIdOrderIdMap.getOrDefault(healthPrescriptionId, Lists.newArrayList()).stream().map(RecomOrderStatusVO::getOrderId).collect(Collectors.toList());
                vo.setOrderIdList(orderIds);
            }
        }
    }

    @Override
    public DrHealthPrescription getLastHealthPrescriptionByDoctorPatientId(Long doctorId, Long patientId) {
        return healthPrescriptionMapper.getLastHealthPrescriptionByDoctorPatientId(doctorId, patientId);
    }

    @Override
    public List<DrHealthPrescription> getLastHealthPrescriptionByDoctorPatientId(Long doctorId, Long patientId, Integer num) {
        return healthPrescriptionMapper.getLastHealthPrescriptionByDoctorPatientIdAndNum(doctorId, patientId, num);
    }

    @Override
    public List<DrHealthPrescription> getLastHealthPrescriptionByDoctorPatientIdAndPatientProfileId(Long doctorId, Long patientId, Integer num, Long patientProfileId) {
        return healthPrescriptionMapper.getLastHealthPrescriptionByDoctorPatientIdAndNumAndPatientProfileId(doctorId, patientId, num, patientProfileId);
    }

    @Override
    public HealthPrescriptionDetaiNewlVO getNewDetail(Long prescriptionId) {
        HealthPrescriptionDetailVO detail = getDetail(prescriptionId);
        return new HealthPrescriptionDetaiNewlVO(detail.getOrderInfoVOS(), detail.getPostSaleVOS());
    }

    private String saveHealthPrescriptionRelation(DrHealthPrescription prescription, Integer agencyId, Integer departmentId, HealthPrescriptionParam param) {
        String parentSn = param.getParentSn();
        log.info("保存健康辅助方关联关系,serialNumber:{}，parentSn:{}", prescription.getSerialNumber(), parentSn);
        Long teamId = doctorFacadePlus.getTeamIdByDoctorId(prescription.getDoctorId());
        List<PrescriptionInstanceRelation> instanceRelations = new ArrayList<>();
        if (StrUtil.isEmpty(parentSn)) {
            parentSn = SerialNumberUtil.genRecomNumber(PropertyValueConstants.UNITE_PRESCRIPTION_SN_PRE, departmentId);
            PrescriptionInstanceRelation parentInstanceRelation = buildInstanceRelation(Boolean.TRUE, prescription, parentSn, agencyId, teamId, param.getAdvanceMedicalRecordId());

            instanceRelations.add(parentInstanceRelation);
            //保存联合处方政策费用
            AddPreServicePolicyBO addPreServicePolicyBO = AddPreServicePolicyBO.builder().parentInstanceSn(parentSn)
                    .servicePackageCode(param.getServicePackageCode()).servicePackageFee(param.getServicePackageFee())
                    .doctorSelfSetFee(BigDecimal.ZERO).build();
            instanceServicePolicyService.savePrescriptionInstanceServicePolicy(addPreServicePolicyBO);
        }
        log.info("保存健康辅助方实例关联关系,instanceRelations:{}", JSONUtil.toJsonStr(instanceRelations));
        PrescriptionInstanceRelation childInstanceRelation = buildInstanceRelation(Boolean.FALSE, prescription, parentSn, agencyId, teamId, param.getAdvanceMedicalRecordId());
        instanceRelations.add(childInstanceRelation);
        instanceRelationService.saveBatch(instanceRelations);
        saveAmrRelationPrescription(prescription, param.getAdvanceMedicalRecordId(), parentSn);
        return parentSn;
    }

    private PrescriptionInstanceMedicationPolicy buildPrescriptionInstanceMedicationPolicy(DrHealthPrescription prescription, SkuInfo item,
                                                                                           Map<String, Long> policyMap,
                                                                                           Map<String, List<CommonPolicyInfoResponse>> newPolicyInfoMap) {
        PrescriptionInstanceMedicationPolicy policy = new PrescriptionInstanceMedicationPolicy();
        policy.setInstanceId(prescription.getId());
        policy.setInstanceType(com.drstrong.health.common.enums.PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue());
        policy.setInstanceSn(prescription.getSerialNumber());
        policy.setSkuId(item.getSkuId());
        policy.setSkuCode(item.getSkuCode());
        policy.setSkuName(item.getSkuName());
        policy.setSkuNum(item.getQuantity());
        if (StrUtil.isNotEmpty(item.getActivityCode())) {
            policy.setBusinessType(MedicationPolicyBusinessTypeEnum.PACKAGE.getValue());
            policy.setBusinessCode(item.getActivityCode());
            policy.setQuantity(BigDecimal.valueOf(item.getQuantity()).divide(BigDecimal.valueOf(item.getActivitySkuQuantity()), 4, BigDecimal.ROUND_HALF_UP));
            policy.setPolicyId(policyMap.getOrDefault(item.getActivityCode(), 0L));
            policy.setPolicyValueInfo(recomUtil.getPolicyValueInfo(newPolicyInfoMap.get(item.getActivityCode())));
            // 设置 PolicyExtendInfo
            policy.setPolicyExtendInfo(recomUtil.getPolicyExtendInfo(prescription.getDoctorId()));
        } else {
            policy.setBusinessType(MedicationPolicyBusinessTypeEnum.HEALTH_PRODUCTS.getValue());
            policy.setBusinessCode(item.getSkuCode());
            policy.setQuantity(NumberUtil.toBigDecimal(item.getQuantity()));
            policy.setPolicyId(policyMap.getOrDefault(item.getSkuCode(), 0L));
            policy.setPolicyValueInfo(recomUtil.getPolicyValueInfo(newPolicyInfoMap.get(item.getSkuCode())));
            // 设置 PolicyExtendInfo
            policy.setPolicyExtendInfo(recomUtil.getPolicyExtendInfo(prescription.getDoctorId()));
        }
        return policy;
    }

    @Override
    public Map<String, List<DrHealthPrescriptionDetail>> getRecomDetailsByInstanceSn(Set<String> instanceSnList) {
        if (CollUtil.isEmpty(instanceSnList)) {
            return Maps.newHashMap();
        }
        // 1.根据处方编号查询处方id
        List<DrHealthPrescription> drHealthPrescriptionList = healthPrescriptionMapper.listBySerialNumber(instanceSnList);
        if (CollUtil.isEmpty(drHealthPrescriptionList)) {
            log.info("根据健康辅助方编号未获取到主表信息,参数为:{}", JSONUtil.toJsonStr(instanceSnList));
            return Maps.newHashMap();
        }
        // 2.查询详情表
        Map<Long, DrHealthPrescription> idMedicationRecomMap = drHealthPrescriptionList.stream().collect(Collectors.toMap(DrHealthPrescription::getId, dto -> dto, (v1, v2) -> v1));
        Map<Long, List<DrHealthPrescriptionDetail>> idDetailListMap = drHealthPrescriptionDetailDao.getHealthPrescriptionDetailList(idMedicationRecomMap.keySet()).stream().collect(groupingBy(DrHealthPrescriptionDetail::getPrescriptionId));
        // 3.组装返回值
        Map<String, List<DrHealthPrescriptionDetail>> resultMap = Maps.newHashMapWithExpectedSize(idMedicationRecomMap.size());
        idDetailListMap.forEach((recommendId, medicationRecomDetails) -> {
            if (!idMedicationRecomMap.containsKey(recommendId)) {
                return;
            }
            DrHealthPrescription medicationRecom = idMedicationRecomMap.get(recommendId);
            resultMap.put(medicationRecom.getSerialNumber(), medicationRecomDetails);
        });
        return resultMap;
    }

    @Override
    public List<DrHealthPrescription> queryBySnOrIds(Set<Long> ids, Set<String> recommendSnList) {
        List<DrHealthPrescription> healthPrescriptionList = Lists.newArrayList();
        if (CollectionUtil.isNotEmpty(ids)) {
            healthPrescriptionList.addAll(healthPrescriptionMapper.listByIds(ids));
        }
        if (CollectionUtil.isNotEmpty(recommendSnList)) {
            healthPrescriptionList.addAll(healthPrescriptionMapper.listBySerialNumber(recommendSnList));
        }
        return healthPrescriptionList;
    }

    @Override
    public void initHealthPrescriptionData(HealthPrescriptionParam param) {
        log.info("初始化健康辅助方数据参数,param:{}", JSONUtil.toJsonStr(param));
        LambdaQueryWrapper<DrHealthPrescription> hpQueryWrapper = Wrappers.<DrHealthPrescription>lambdaQuery()
                .eq(ObjectUtil.isNotNull(param.getDoctorId()), DrHealthPrescription::getDoctorId, param.getDoctorId())
                .eq(ObjectUtil.isNotNull(param.getPatientId()), DrHealthPrescription::getPatientId, param.getPatientId())
                .in(CollUtil.isNotEmpty(param.getSerialNumbers()), DrHealthPrescription::getSerialNumber, param.getSerialNumbers());
        List<DrHealthPrescription> allHealthPrescription = healthPrescriptionMapper.selectList(hpQueryWrapper);
        if (CollUtil.isEmpty(allHealthPrescription)) {
            return;
        }

        Set<String> hpIds = allHealthPrescription.stream().map(DrHealthPrescription::getSerialNumber).collect(toSet());

        LambdaQueryWrapper<PrescriptionInstanceRelation> queryWrapper = Wrappers.<PrescriptionInstanceRelation>lambdaQuery()
                .in(PrescriptionInstanceRelation::getInstanceSn, hpIds);
        List<PrescriptionInstanceRelation> relations = instanceRelationService.list(queryWrapper);
        if (CollUtil.isNotEmpty(relations)) {
            Set<String> existIds = relations.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(toSet());
            allHealthPrescription = allHealthPrescription.stream().filter(p -> !existIds.contains(p.getSerialNumber())).collect(toList());
        }
        //需要初始化的数据
        if (CollUtil.isEmpty(allHealthPrescription)) {
            return;
        }
        log.info("需要处理数据条数,size:{}", allHealthPrescription.size());

        Map<Long, List<DrHealthPrescription>> doctorPreMap = allHealthPrescription.stream().collect(Collectors.groupingBy(DrHealthPrescription::getDoctorId));
        Set<Long> doctorIds = doctorPreMap.keySet();
        List<DoctorVO> doctorVOS = doctorFacadePlus.selectByDoctorIdList(CollUtil.newArrayList(doctorIds));
        Map<Long, DoctorVO> doctorVOMap = Optional.of(doctorVOS).orElse(Collections.emptyList())
                .stream().collect(Collectors.toMap(DoctorVO::getId, i -> i, (k1, k2) -> k2));

        for (Map.Entry<Long, List<DrHealthPrescription>> entry : doctorPreMap.entrySet()) {
            Long doctorId = entry.getKey();
            List<DrHealthPrescription> prescriptions = entry.getValue();
            Long teamId = doctorFacadePlus.getTeamIdByDoctorId(doctorId);
            DoctorVO doctorVO = doctorVOMap.get(doctorId);
            List<PrescriptionInstanceRelation> instanceRelations = Lists.newArrayListWithCapacity(prescriptions.size() * 2);
            for (DrHealthPrescription prescription : prescriptions) {
                String parentSn = SerialNumberUtil.genRecomNumber(PropertyValueConstants.UNITE_PRESCRIPTION_SN_PRE, doctorVO.getDepartmentId());
                PrescriptionInstanceRelation parent = buildInstanceRelation(Boolean.TRUE, prescription, parentSn, prescription.getAgencyId(), teamId, 0L);
                PrescriptionInstanceRelation child = buildInstanceRelation(Boolean.FALSE, prescription, parentSn, prescription.getAgencyId(), teamId, 0L);
                instanceRelations.add(parent);
                instanceRelations.add(child);
            }
            instanceRelationService.saveBatch(instanceRelations, instanceRelations.size());
        }
    }

    @Override
    public List<HealthPrescriptionDetailVO> queryHealthPrescripByIds(List<Long> idList) {
        if (CollectionUtil.isEmpty(idList)) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<DrHealthPrescription> queryWrapper = Wrappers.<DrHealthPrescription>lambdaQuery()
                .eq(DrHealthPrescription::getInvalid, MedicationRecom.INVALID_DEFAULT)
                .in(DrHealthPrescription::getId, idList);
        List<DrHealthPrescription> drHealthPrescriptions = healthPrescriptionMapper.selectList(queryWrapper);
        return BeanUtil.copyToList(drHealthPrescriptions, HealthPrescriptionDetailVO.class);
    }

    @Override
    public List<HealthPrescriptionDetailVO> getByDateListUcDoctorIdAndUcPatientId(Long ucPatientId, Long ucDoctorId, List<String> dateList) {
        if (Objects.isNull(ucPatientId) || Objects.isNull(ucDoctorId) || CollectionUtil.isEmpty(dateList)) {
            return Collections.emptyList();
        }
        return healthPrescriptionMapper.getByDateListUcDoctorIdAndUcPatientId(ucPatientId, ucDoctorId, dateList);
    }

    @Override
    public List<HealthPrescriptMaxInfoVO> selectOnlyHealthSetCancelCure(Date startDate, Date endDate) {
        return healthPrescriptionMapper.selectOnlyHealthSetCancelCure(startDate, endDate);
    }

    @Override
    public List<HealthPrescirptUnCureDTO> selectOnlyHealthSetCancelCure(LocalDateTime localDateTime) {
        //最后一条健康辅助方
        Date startDate = DateTimeUtil.getLocalDateDayStartConvertToDate(localDateTime.toLocalDate());
        Date endDate = DateTimeUtil.getLocalDateDayEndConvertToDate(localDateTime.toLocalDate());
        List<HealthPrescriptMaxInfoVO> drHealthPrescriptionList = selectOnlyHealthSetCancelCure(startDate, endDate);
        //获取单开的健康辅助方   单开-prescription_instance_relation 父类编码下只有一条健康辅助方的为单开健康辅助方
        List<HealthPrescriptMaxInfoVO> healthPreList = getOnlyHealthPrescription(drHealthPrescriptionList);
        if (CollectionUtil.isEmpty(healthPreList)) {
            return Collections.emptyList();
        }
        //查询是否存在复诊日（0,3,5）
        List<CureReserveHealthPreDTO> cureReserveHealthPreDTOS = getCureReserveHealthPreDTOS(startDate, endDate, healthPreList);
        if (CollectionUtil.isEmpty(cureReserveHealthPreDTOS)) {
            return BeanUtil.copyToList(healthPreList, HealthPrescirptUnCureDTO.class);
        }
        //比对-无复诊日的返回
        List<String> doctorPatientKey = cureReserveHealthPreDTOS.stream().map(cure -> cure.getUcDoctorId() + StrUtil.DASHED + cure.getUcPatientId()).collect(Collectors.toList());
        List<HealthPrescriptMaxInfoVO> result = healthPreList.stream().filter(healthPre -> !doctorPatientKey.contains(healthPre.getUcDoctorId() + StrUtil.DASHED + healthPre.getUcPatientId())).collect(Collectors.toList());
        return BeanUtil.copyToList(result, HealthPrescirptUnCureDTO.class);
    }

    @Override
    public HealthPrescirptUnCureDTO selectHealthRecommendRecently(Long ucPatientId, Long ucDoctorId) {
        //获取最后一条
        DrHealthPrescription drHealthPrescription = getLastHealthPrescripByUcDoctIdUcPatientId(ucDoctorId, ucPatientId);
        if (Objects.isNull(drHealthPrescription)) {
            return null;
        }
        //是否单开
        HealthPrescriptMaxInfoVO healthPrescriptMaxInfoVO = new HealthPrescriptMaxInfoVO();
        BeanUtils.copyProperties(drHealthPrescription, healthPrescriptMaxInfoVO);
        List<HealthPrescriptMaxInfoVO> onlyHealthPrescription = getOnlyHealthPrescription(Collections.singletonList(healthPrescriptMaxInfoVO));
        if (CollectionUtil.isEmpty(onlyHealthPrescription)) {
            return null;
        }
        HealthPrescirptUnCureDTO healthPrescirptUnCureDTO = new HealthPrescirptUnCureDTO();
        BeanUtils.copyProperties(onlyHealthPrescription.get(0), healthPrescirptUnCureDTO);
        //查询是否存在复诊日
        List<CureReserveHealthPreDTO> cureReserveHealthPreDTOS = getCureReserveHealthPreDTOS(null, null, onlyHealthPrescription);
        healthPrescirptUnCureDTO.setNoCureReserve(CollectionUtil.isNotEmpty(cureReserveHealthPreDTOS) ? NumberConstant.ZERO_INTEGER : NumberConstant.ONE_INTEGER);
        return healthPrescirptUnCureDTO;
    }

    @Override
    public DrHealthPrescription getLastHealthPrescripByUcDoctIdUcPatientId(Long ucDoctorId, Long ucPatientId) {
        LambdaQueryWrapper<DrHealthPrescription> queryWrapper = Wrappers.<DrHealthPrescription>lambdaQuery()
                .eq(DrHealthPrescription::getInvalid, MedicationRecom.INVALID_DEFAULT)
                .eq(DrHealthPrescription::getUcPatientId, ucPatientId)
                .eq(DrHealthPrescription::getUcDoctorId, ucDoctorId)
                .orderByDesc(DrHealthPrescription::getCreatedAt)
                .last("limit 1");
        return healthPrescriptionMapper.selectOne(queryWrapper);
    }

    @Override
    public List<MallPrescriptionBaseInfoDTO> getPrescriptionList(List<String> serialNumbers) {
        if (CollectionUtil.isEmpty(serialNumbers)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<DrHealthPrescription> queryWrapper = Wrappers.<DrHealthPrescription>lambdaQuery()
                .eq(DrHealthPrescription::getInvalid, MedicationRecom.INVALID_DEFAULT)
                .in(DrHealthPrescription::getSerialNumber, serialNumbers);
        List<DrHealthPrescription> drHealthPrescriptions = healthPrescriptionMapper.selectList(queryWrapper);
        return BeanUtil.copyToList(drHealthPrescriptions, MallPrescriptionBaseInfoDTO.class);
    }


    private List<CureReserveHealthPreDTO> getCureReserveHealthPreDTOS(Date startDate, Date endDate, List<HealthPrescriptMaxInfoVO> healthPreList) {
        List<Long> ucDoctorIds = healthPreList.stream().map(HealthPrescriptMaxInfoVO::getUcDoctorId).collect(Collectors.toList());
        List<Long> ucPatientIds = healthPreList.stream().map(HealthPrescriptMaxInfoVO::getUcPatientId).collect(Collectors.toList());
        CureHealthPreQueryDTO cureHealthPreQueryDTO = new CureHealthPreQueryDTO();
        cureHealthPreQueryDTO.setStartDate(startDate);
        cureHealthPreQueryDTO.setEndDate(endDate);
        cureHealthPreQueryDTO.setUcDoctorId(ucDoctorIds);
        cureHealthPreQueryDTO.setUcPatientId(ucPatientIds);
        cureHealthPreQueryDTO.setReserveStateList(Arrays.asList(ReserveStateEnum.TO_BE_CONTACTED.getValue(), ReserveStateEnum.TO_CONSULT.getValue(), ReserveStateEnum.MODIFY.getValue()));
        List<CureReserveHealthPreDTO> cureReserveHealthPreDTOS = cureFeignPlus.selectCureReserveList(cureHealthPreQueryDTO);
        return cureReserveHealthPreDTOS;
    }

    private List<HealthPrescriptMaxInfoVO> getOnlyHealthPrescription(List<HealthPrescriptMaxInfoVO> drHealthPrescriptionList) {
        if (CollectionUtil.isEmpty(drHealthPrescriptionList)) {
            return Collections.emptyList();
        }
        List<Long> idList = drHealthPrescriptionList.stream().map(HealthPrescriptMaxInfoVO::getId).collect(Collectors.toList());
        //根据处方获取父类编码
        List<String> partentSnList = prescriptionInstanceRelationFacade.queryParentSnByinstanceIdList(idList);
        //根据父编码获取处方列表
        List<PrescriptionInstanceRelationResponse> prescripInstanceRelList = prescriptionInstanceRelationFacade.listByParentSn(new HashSet<>(partentSnList));
        if (CollectionUtil.isEmpty(prescripInstanceRelList)) {
            return Collections.emptyList();
        }
        Map<String, List<PrescriptionInstanceRelationResponse>> parentSnMap = prescripInstanceRelList.stream().collect(Collectors.groupingBy(PrescriptionInstanceRelationResponse::getParentSn));
        Set<Long> instanceIdSet = parentSnMap.keySet().stream().map(parentSn -> {
            List<PrescriptionInstanceRelationResponse> list = parentSnMap.get(parentSn);
            if (NumberConstant.ONE_INTEGER.equals(list.size())) {
                return list.get(0).getInstanceId();
            }
            return null;
        }).collect(Collectors.toSet());
        //过滤null
        Set<Long> nonNullInstIdSet = instanceIdSet.stream().filter(Objects::nonNull).collect(Collectors.toSet());
        return drHealthPrescriptionList.stream().filter(healthPre -> nonNullInstIdSet.contains(healthPre.getId())).collect(Collectors.toList());
    }


    private void updateUnionPrescriptionBuyState(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            log.warn("健康辅助方id为空");
            return;
        }
        try {
            for (Long id : ids) {
                DrHealthPrescription healthPrescription = drHealthPrescriptionDao.getHealthRecomById(id);
                if (ObjectUtil.isNull(healthPrescription)) {
                    log.error("未查询到健康辅助方,id:{}", id);
                    continue;
                }
                PrescriptionInstanceRelation instanceRelation = instanceRelationService.queryByInstanceSn(healthPrescription.getSerialNumber());
                if (ObjectUtil.isNull(instanceRelation)) {
                    log.info("非联合处方健康用品,id:{}", id);
                    continue;
                }
                instanceRelationService.updateBuyStateByInstanceSn(healthPrescription.getSerialNumber());
                //关闭处方待购AI场景
                aiAgentUtil.aiPreWaitBuySceneClose(instanceRelation.getUcPatientId(), instanceRelation.getUcDoctorId(), instanceRelation.getParentSn());
            }
        } catch (Exception e) {
            log.error("联合处方购买状态修改异常,ids:{}", ids, e);
        }
    }

    private PrescriptionInstanceRelation buildInstanceRelation(Boolean father, DrHealthPrescription prescription, String parentInstanceSn, Integer agencyId, Long teamId, Long advanceMedicalRecordId) {
        PrescriptionInstanceRelation instanceRelation = new PrescriptionInstanceRelation();

        // 处理就诊人
        recomUtil.doHandlePatientProfileId(prescription, instanceRelation);

        if (BooleanUtil.isTrue(father)) {
            instanceRelation.setInstanceSn(parentInstanceSn);
            instanceRelation.setInstanceType(com.drstrong.health.common.enums.PrescriptionTypeEnum.UNITE_PARENT_PRESCRIPTION.getValue());
            instanceRelation.setInstanceBusinessType(PrescriptionBusinessTypeEnum.ORDINARY.getValue());
        } else {
            instanceRelation.setInstanceId(prescription.getId());
            instanceRelation.setInstanceSn(prescription.getSerialNumber());
            instanceRelation.setInstanceType(com.drstrong.health.common.enums.PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue());
            instanceRelation.setInstanceBusinessType(PrescriptionBusinessTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue());
            instanceRelation.setParentSn(parentInstanceSn);
        }
        Integer status = prescription.getStatus();
        if (NumberUtil.equals(status, 1)) {
            status = InstanceBuyStateEnum.ALL_PURCHASE.getValue();
        } else if (NumberUtil.equals(status, 3)) {
            status = InstanceBuyStateEnum.PARTIAL_PURCHASE.getValue();
        } else {
            status = InstanceBuyStateEnum.UN_PURCHASED.getValue();
        }
        instanceRelation.setBuyState(status);
        instanceRelation.setDoctorId(prescription.getDoctorId());
        instanceRelation.setUcDoctorId(prescription.getUcDoctorId());
        instanceRelation.setPatientId(prescription.getPatientId());
        instanceRelation.setUcPatientId(prescription.getUcPatientId());
        instanceRelation.setAgencyId(agencyId);
        instanceRelation.setSendState(PrescriptionConstant.YES_SEND_STATE);
        instanceRelation.setInstanceNum(1);
        instanceRelation.setDoctorTeamId(teamId);
        return instanceRelation;
    }

    public void setTreatmentServiceFeeSettingLogResponse(HealthPrescriptionDetailVO vo, Long doctorId, Long patientId) {
        BusinessUserIdDTO userIdDTO = BusinessUserIdDTO.builder().doctorId(doctorId).patientId(patientId).build();
        Result<UcUserIdVO> result = ucUserFacade.businessId2ucId(userIdDTO);
        if (!result.isSuccess() || ObjectUtil.isNull(result.getData())) {
            log.error("医患用户中心id转换异常,doctorId:{}, patientId:{}", doctorId, patientId);
            return;
        }
        UcUserIdVO data = result.getData();
        CureConsultVO cureConsultVO = cureFeignPlus.selectCureByUcPatientIdUcDoctorId(data.getUcPatientId(), data.getUcDoctorId(), 1);
        if (Objects.isNull(cureConsultVO) || Objects.isNull(cureConsultVO.getConsultId())) {
            TreatmentServiceFeeSettingLogResponse response = new TreatmentServiceFeeSettingLogResponse();
            response.setFeeStatus(TreatmentServiceFeeSettingLogResponse.FEE_STATUS_NO_SET);
            vo.setTreatmentServiceFeeSettingLogResponse(response);
            return;
        }
        TreatmentServiceFeeSettingLogRequest request = new TreatmentServiceFeeSettingLogRequest();
        request.setConsultId(cureConsultVO.getConsultId());
        TreatmentServiceFeeSettingLogResponse response = cureFeignPlus.selectByCureId(request);
        vo.setTreatmentServiceFeeSettingLogResponse(response);
    }

    private void verifyMedicineFee(HealthPrescriptionParam param, Long doctorAgencyId) throws BusinessException {
        BigDecimal drugFee = param.getDrugFee();
        if (StrUtil.isNotEmpty(param.getParentPreSn()) || StrUtil.isNotEmpty(param.getParentSn())) {
            return;
        }
        List<SkuInfo> items = param.getItems();
        TreatmentPlanPriceRequest request = new TreatmentPlanPriceRequest();
        List<TreatmentPlanPriceRequest.RpMedicationInfo> medicationInfos = Lists.newArrayListWithCapacity(items.size());
        for (SkuInfo item : items) {
            TreatmentPlanPriceRequest.RpMedicationInfo rpMedicationInfo = TreatmentPlanPriceRequest.RpMedicationInfo
                    .builder().rpSkuId(item.getSkuId()).rpType(ProductTypeEnum.HEALTH.getCode())
                    .rpNum(NumberUtil.toBigDecimal(item.getQuantity())).build();
            medicationInfos.add(rpMedicationInfo);
        }
        request.setMedicationInfos(medicationInfos);
        request.setUcDoctorId(param.getUcDoctorId());
        TreatmentPlanPriceResponse response = instanceServicePolicyService.queryTreatmentPlanPrice(request);
        BigDecimal actualDrugFee = response.getDrugFee();
        if (ObjectUtil.isNull(drugFee) || NumberUtil.isLessOrEqual(drugFee, BigDecimal.ZERO)) {
            drugFee = actualDrugFee;
        }
        if (!NumberUtil.equals(actualDrugFee, drugFee)) {
            log.error("开健康辅助方价格校验异常,入参药费:{},计算药费:{}", drugFee, actualDrugFee);
            throw new BusinessException(BusinessExceptionEnum.PRESCRIPTION_PRICE_CHANGE.getCode(), BusinessExceptionEnum.PRESCRIPTION_PRICE_CHANGE.getValue());
        }

        BigDecimal policyFee = response.getPolicyFee();
        ServicePackageDetailVO matchServicePackageDetail = mallServicePlus.matchServicePackage(doctorAgencyId, policyFee);
        String matchServicePackageCode = Optional.ofNullable(matchServicePackageDetail).map(ServicePackageDetailVO::getServicePackageCode).orElse(StrUtil.EMPTY);
        if (ObjectUtil.isNull(matchServicePackageDetail) || ObjectUtil.equals(matchServicePackageDetail.getUseState(), UseStateEnum.OUT_OF_SERVICE.getCode())) {
            log.warn("开方匹配服务包不存在,matchServicePackageCode:{}", matchServicePackageCode);
            throw new BusinessException(BusinessExceptionEnum.PRESCRIPTION_PRICE_CHANGE.getCode(),
                    BusinessExceptionEnum.PRESCRIPTION_PRICE_CHANGE.getValue());
        }
        param.setServicePackageCode(matchServicePackageCode);
        param.setServicePackageFee(matchServicePackageDetail.getPrice());
    }

    private void sendHealthPrescriptionEventRecordMq(String parentSn, DrHealthPrescription prescription, List<SkuInfo> items) {
        try {
            //发送医生开方行为埋点
            PrescriptionActionEventTraceMqMsg prescriptionActionEventTraceMqMsg = new PrescriptionActionEventTraceMqMsg();
            prescriptionActionEventTraceMqMsg.setUserActionBusinessCode(parentSn);
            prescriptionActionEventTraceMqMsg.setUcDoctorId(prescription.getUcDoctorId());
            prescriptionActionEventTraceMqMsg.setDoctorId(prescription.getDoctorId());
            prescriptionActionEventTraceMqMsg.setUcPatientId(prescription.getUcPatientId());
            prescriptionActionEventTraceMqMsg.setPatientId(prescription.getPatientId());
            prescriptionActionEventTraceMqMsg.setUserActionList(Lists.newArrayList());
            ExtraInfo extraInfo = new ExtraInfo();
            List<PrescriptionActionEventTraceMqMsg.SkuInfo> skuSourceList = Lists.newArrayListWithCapacity(items.size());
            items.forEach(s -> {
                PrescriptionActionEventTraceMqMsg.SkuInfo skuInfo = new PrescriptionActionEventTraceMqMsg.SkuInfo();
                skuInfo.setSkuId(s.getSkuId());
                skuInfo.setSkuCode(s.getSkuCode());
                skuInfo.setSkuName(s.getSkuName());
                skuInfo.setSkuNum(NumberUtil.toBigDecimal(s.getQuantity()));
                skuInfo.setProductType(ProductTypeEnum.HEALTH.getCode());
                skuInfo.setSourceType(EventRecordSkuSourceTypeEnum.MANUALLY_ADD.getCode());
                skuInfo.setSourceCode(s.getSkuCode());
                skuSourceList.add(skuInfo);
            });
            extraInfo.setSkuSourceList(skuSourceList);
            extraInfo.setContainRecommend(PrescriptionEventRecordConstant.NO_CONTAIN_RECOMMEND);
            extraInfo.setRecommendModify(PrescriptionEventRecordConstant.DEFAULT_MODIFY);
            extraInfo.setSystemRecommend(PrescriptionEventRecordConstant.NO_SYSTEM_RECOMMEND);
            extraInfo.setSelectRecommend(PrescriptionEventRecordConstant.NO_SELECT_RECOMMEND);
            extraInfo.setPreCreateAt(prescription.getCreatedAt());
            prescriptionActionEventTraceMqMsg.setExtraInfo(extraInfo);
            log.info("医生开健康方行为埋点发送延时mq,param:{}", JSONUtil.toJsonStr(prescriptionActionEventTraceMqMsg));
            mqMessageHandler.sendSelfDefineDelayMsg(mqTopicConfig.getPrescriptionActionTraceTopic(), null, healthPrescriptionActionDelaySeconds, prescriptionActionEventTraceMqMsg);
        } catch (Exception e) {
            log.error("健康辅助方开方行为埋点异常", e);
        }
    }

    private void saveAmrRelationPrescription(DrHealthPrescription healthPrescription, Long advanceMedicalRecordId, String parentSn) {
        log.info("保存健康辅助方预病历关联关系,healthId:{}, advanceMedicalRecordId:{}, parentSn:{}", healthPrescription.getId(), advanceMedicalRecordId, parentSn);
        if (ObjectUtil.isNull(advanceMedicalRecordId) || StrUtil.isEmpty(parentSn)) {
            return;
        }
        AmrRelationPrescription amrRelationPrescription = new AmrRelationPrescription();
        amrRelationPrescription.setAdvanceMedicalRecordId(advanceMedicalRecordId);
        amrRelationPrescription.setPrescriptionSn(parentSn);
        amrRelationPrescription.setDoctorId(healthPrescription.getDoctorId());
        amrRelationPrescription.setUcDoctorId(healthPrescription.getUcDoctorId());
        if (ObjectUtil.isNotNull(healthPrescription.getUcPatientId())) {
            amrRelationPrescription.setPatientId(healthPrescription.getPatientId());
            amrRelationPrescription.setUcPatientId(healthPrescription.getUcPatientId());
        }
        amrRelationPrescriptionService.saveAmrRelationPrescription(amrRelationPrescription);
    }

    @Override
    public List<DrHealthPrescription> getBySerialNumbers(Set<String> serialNumbers) {
        if (CollUtil.isEmpty(serialNumbers)) {
            return Lists.newArrayList();
        }
        log.info("根据serialNumbers查询健康辅助方处方,serialNumbers:{}", serialNumbers);
        return healthPrescriptionMapper.listBySerialNumber(serialNumbers);
    }

    @Override
    public List<DrHealthPrescription> listByIds(Set<Long> healthSerialNumbers) {
        if (CollUtil.isEmpty(healthSerialNumbers)) {
            return Lists.newArrayList();
        }
        return healthPrescriptionMapper.listByIds(healthSerialNumbers);
    }
}

