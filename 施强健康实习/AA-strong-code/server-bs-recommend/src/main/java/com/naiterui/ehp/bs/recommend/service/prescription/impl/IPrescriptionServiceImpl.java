package com.naiterui.ehp.bs.recommend.service.prescription.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.lang.Pair;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.*;
import cn.hutool.json.JSONUtil;
import cn.strong.common.base.Result;
import cn.strong.erp.query.model.StaffInfoVo;
import cn.strong.erp.query.model.StaffVo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.PageVO;
import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.constant.SessionConstants;
import com.drstrong.health.common.dto.DoctorCooperationStatusDTO;
import com.drstrong.health.common.dto.cure.CureReserveDTO;
import com.drstrong.health.common.dto.prescription.CommonDiagnosisDTO;
import com.drstrong.health.common.dto.prescription.PrescriptionSkuDTO;
import com.drstrong.health.common.dto.prescription.ProtocolPrescriptionDTO;
import com.drstrong.health.common.dto.prescription.UsageDosageDTO;
import com.drstrong.health.common.dto.recommend.PrescriptionEffectivenessDTO;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.request.QueryHabitualMedicationReq;
import com.drstrong.health.common.request.QueryrPrescriptionListReq;
import com.drstrong.health.common.request.TreatmentServiceFeeSettingLogRequest;
import com.drstrong.health.common.request.prescription.*;
import com.drstrong.health.common.response.TreatmentServiceFeeSettingLogResponse;
import com.drstrong.health.common.response.bd.BdAccompanyQueryRes;
import com.drstrong.health.common.response.patient.LastPatientInfoVo;
import com.drstrong.health.common.response.prescription.*;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.common.utils.MobileUtil;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.*;
import com.drstrong.health.common.vo.cure.CureReserveDateVO;
import com.drstrong.health.common.vo.cure.RecentPrescriptionRequireCheckVO;
import com.drstrong.health.common.vo.mall.MedicationDefaultUsageVO;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.common.vo.prescription.*;
import com.drstrong.health.common.vo.recom.ChineseUsageDosageVO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.drstrong.health.common.vo.recom.ImportChinesePrescriptionInfoVO;
import com.drstrong.health.common.vo.recom.ProtocolPrescriptionVO;
import com.drstrong.health.common.web.RequestContextHolderUtil;
import com.drstrong.health.finance.model.enums.policy.PolicySkuTypeEnum;
import com.drstrong.health.order.constants.enums.CartProductTypeEnum;
import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import com.drstrong.health.order.model.request.AgreementOrderReq;
import com.drstrong.health.order.model.request.cart.CartInfoRequest;
import com.drstrong.health.order.model.response.cart.CartInfoResponse;
import com.drstrong.health.order.model.response.order.AgreementDeliveryInfoVO;
import com.drstrong.health.order.model.vo.OrderCartItemVO;
import com.drstrong.health.order.model.vo.OrderPrescriptionInstanceVO;
import com.drstrong.health.order.model.vo.OrderStatusVO;
import com.drstrong.health.order.remote.api.order.OrderRemoteApi;
import com.drstrong.health.product.enums.ActivityStatusEnum;
import com.drstrong.health.product.model.dto.medicine.ProductDetailInfoDTO;
import com.drstrong.health.product.model.dto.product.GenerateCombinedProductCodeDTO;
import com.drstrong.health.product.model.dto.product.MedicineDetailInfoVO;
import com.drstrong.health.product.model.dto.product.PackageDetailResponse;
import com.drstrong.health.product.model.dto.sku.RecommendSkuInfoVO;
import com.drstrong.health.product.model.dto.stock.SkuCanStockDTO;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.product.model.enums.UpOffEnum;
import com.drstrong.health.product.model.request.chinese.QueryChineseSkuRequest;
import com.drstrong.health.product.model.request.product.MedicineDetailReq;
import com.drstrong.health.product.model.request.product.PackageDetailReq;
import com.drstrong.health.product.model.request.product.RecommendSkuInfo;
import com.drstrong.health.product.model.request.product.RecommendSkuRequest;
import com.drstrong.health.product.model.response.category.v4.FrontCategoryVO;
import com.drstrong.health.product.model.response.chinese.ChineseSkuInfoVO;
import com.drstrong.health.product.model.response.incentive.SkuOwnershipVO;
import com.drstrong.health.product.model.response.incentive.SkuPolicyDetailVO;
import com.drstrong.health.product.model.response.medicine.UsageDetailVO;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.model.response.sku.SkuBaseDetailInfoResponse;
import com.drstrong.health.product.remote.api.category.CategoryFacade;
import com.drstrong.health.product.remote.api.chinese.ChineseMedicineRemoteApi;
import com.drstrong.health.product.remote.api.incentive.IncentiveManageRemoteApi;
import com.drstrong.health.product.remote.api.product.ProductBussinessRemoteApi;
import com.drstrong.health.product.remote.model.SkuChineseAgencyDTO;
import com.drstrong.health.product.remote.model.request.incentive.QueryAgreementSkuPolicyRequest;
import com.drstrong.health.product.remote.model.request.sku.QueryAgencySkuRequest;
import com.drstrong.health.user.api.LeTaoUserFacade;
import com.drstrong.health.user.dto.response.UcScanRecordResponse;
import com.drstrong.health.user.enums.UcUserSourceEnum;
import com.drstrong.health.user.vo.BsUserDoctorVO;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.doctor.DoctotIdInfoVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.naiterui.ehp.bp.bo.b2c.SkuStatusBO;
import com.naiterui.ehp.bp.bo.medication.MedicationDefaultUsageBO;
import com.naiterui.ehp.bp.constants.AgencyContant;
import com.naiterui.ehp.bp.constants.AgencyNewContant;
import com.naiterui.ehp.bp.constants.MedicationPlanConstant;
import com.naiterui.ehp.bp.constants.PrescriptionRecomContant;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.security.HeaderConstant;
import com.naiterui.ehp.bp.support.utils.AssertUtils;
import com.naiterui.ehp.bp.utils.biz.VersionUtil;
import com.naiterui.ehp.bs.recommend.bean.*;
import com.naiterui.ehp.bs.recommend.bean.combination.CombinationPrescriptionEntity;
import com.naiterui.ehp.bs.recommend.bean.prescription.*;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionBusinessRelation.UsageDosage;
import com.naiterui.ehp.bs.recommend.bo.RevisitRemindInfoBO;
import com.naiterui.ehp.bs.recommend.bo.TreatmentPlanSimpleInfoBO;
import com.naiterui.ehp.bs.recommend.bo.UpdateZbProductCodeBO;
import com.naiterui.ehp.bs.recommend.config.RecommendCommonConfig;
import com.naiterui.ehp.bs.recommend.constant.AdvanceMedicalRecordConstant;
import com.naiterui.ehp.bs.recommend.constant.DiagnosisConstant;
import com.naiterui.ehp.bs.recommend.constant.PrescriptionConstant;
import com.naiterui.ehp.bs.recommend.controller.response.PrescriptionParentInfoResponse;
import com.naiterui.ehp.bs.recommend.controller.v2.util.PatientUtil;
import com.naiterui.ehp.bs.recommend.dao.IDrHealthPrescriptionDetailDao;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRecomDao;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRecomInfoDao;
import com.naiterui.ehp.bs.recommend.dao.IMessagePushHistoryDao;
import com.naiterui.ehp.bs.recommend.dto.ChinesePrescriptionDetailDTO;
import com.naiterui.ehp.bs.recommend.dto.DealCategoryDTO;
import com.naiterui.ehp.bs.recommend.dto.MedicationRequireInfoDTO;
import com.naiterui.ehp.bs.recommend.dto.RequireMedicineStockDTO;
import com.naiterui.ehp.bs.recommend.enums.PrescriptionStatusEnum;
import com.naiterui.ehp.bs.recommend.enums.RecommendBuyMedicineStatusDisplayEnum;
import com.naiterui.ehp.bs.recommend.exception.BusinessExceptionEnum;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.handler.*;
import com.naiterui.ehp.bs.recommend.mall.MallServicePlus;
import com.naiterui.ehp.bs.recommend.mapper.*;
import com.naiterui.ehp.bs.recommend.mapper.prescription.ChinesePrescriptionInfoMapper;
import com.naiterui.ehp.bs.recommend.mapper.prescription.PrescriptionBusinessRelationMapper;
import com.naiterui.ehp.bs.recommend.mapper.prescription.PrescriptionInstanceRelationMapper;
import com.naiterui.ehp.bs.recommend.mapper.prescription.PrescriptionMapper;
import com.naiterui.ehp.bs.recommend.remote.CureConsultFeignClient;
import com.naiterui.ehp.bs.recommend.remote.IAdAssistantFeignClient;
import com.naiterui.ehp.bs.recommend.remote.ICmsFeignClient;
import com.naiterui.ehp.bs.recommend.remote.IStaffFeignClient;
import com.naiterui.ehp.bs.recommend.remote.plus.*;
import com.naiterui.ehp.bs.recommend.service.*;
import com.naiterui.ehp.bs.recommend.service.combination.ICombinationPrescriptionService;
import com.naiterui.ehp.bs.recommend.service.impl.CmsRecordAgencyImpl;
import com.naiterui.ehp.bs.recommend.service.prescription.*;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionService;
import com.naiterui.ehp.bs.recommend.service.strategy.ChinesePrescriptionPriceContext;
import com.naiterui.ehp.bs.recommend.service.strategy.IChinesePrescriptionPriceStrategy;
import com.naiterui.ehp.bs.recommend.util.BigDecimalUtil;
import com.naiterui.ehp.bs.recommend.util.DateTimeUtil;
import com.naiterui.ehp.bs.recommend.util.PageUtil;
import com.naiterui.ehp.bs.recommend.util.RecomUtil;
import com.naiterui.ehp.bs.recommend.vo.ApplicationRecordVO;
import com.naiterui.ehp.bs.recommend.vo.PatientInfoAndRevisitInfo;
import com.naiterui.ehp.bs.recommend.vo.PrescriptionSimpleInfo;
import com.naiterui.ehp.bs.recommend.vo.activity.PrescriptionRecomDetailInfoVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseMedicinePrescriptionAddVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Usage;
import com.naiterui.ehp.bs.recommend.vo.param.RecomParamVO;
import com.naiterui.ehp.bs.recommend.vo.param.RecommendCureParamVO;
import com.naiterui.ehp.bs.recommend.vo.recom.Sku;
import com.naiterui.ehp.bs.recommend.vo.recom.req.PrescriptionRecommendSumQueryVO;
import com.naiterui.ehp.bs.recommend.vo.recom.res.RecommendPrescriptionVO;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ss.usermodel.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.stream.Collectors.*;

/**
 * <p>
 * 处方主表 服务实现类
 * </p>
 *
 * @author zhangzhenwu
 * @since 2023-12-12
 */

@Slf4j
@Service("prescriptionEntityService")
public class IPrescriptionServiceImpl extends ServiceImpl<PrescriptionMapper, PrescriptionEntity> implements IPrescriptionService {

    private static final String UNITED_RECOMMEND_START = "L";

    private static final String HEALTH_RECOMMEND_START = "H";

    private static final String RECOMMEND_PRESCRIPTION_START = "T";

    @Resource
    private IPrescriptionDiagnosisService diagnosisService;

    @Resource
    private IPrescriptionSkuDetailService medicineDetailService;

    @Resource
    private IChinesePrescriptionInfoService chinesePrescriptionInfoService;

    @Resource
    private IPrescriptionRecommendService prescriptionRecommendService;

    @Resource
    private IPrescriptionBusinessRelationService businessRelationService;

    @Resource
    private ProductFeignPlus productFeignPlus;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Resource
    private ProductRemotePlus productRemotePlus;

    @Resource
    private IChineseCustomPrescriptionService chineseCustomPrescriptionService;

    @Resource
    private IDrMedicationRecomService drMedicationRecomService;

    @Resource
    private ICmsFeignClient cmsFeignClient;

    @Resource
    private IPrescriptionService prescriptionService;

    @Resource
    private com.naiterui.ehp.bs.recommend.service.IPrescriptionService prescriptionServiceV2;

    @Resource
    private PrescriptionRecommendMapper prescriptionRecommendMapper;

    @Resource
    private CmsRecordAgencyImpl cmsRecordAgencyImpl;

    @Resource
    private IncentiveManageRemoteApi incentiveManageRemoteApi;

    @Resource
    private LeTaoReportMsgHandler leTaoReportMsgHandler;

    @Resource
    private IStaffFeignClient iStaffFeignClient;

    @Resource
    private ILogService logService;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private UcUserFacadePlus ucUserFacadePlus;

    @Resource
    private RedisIncreNumHandler redisIncreNumHandler;

    @Resource
    private LeTaoUserFacade leTaoUserFacade;

    @Resource
    private IPrescriptionInstanceRelationService prescriptionInstanceRelationService;

    @Resource
    private MallServicePlus mallServicePlus;

    @Resource
    private IMessagePushHistoryDao pushHistoryDao;

    @Resource
    private IPrescriptionSkuDetailService prescriptionSkuDetailService;

    @Resource
    private OrderRemoteService orderRemoteService;

    @Resource
    private OrderRemotePlus orderRemotePlus;

    @Resource
    private IAdAssistantFeignClient adAssistantFeignClient;

    @Resource
    private SessionFacadePlus sessionFacadePlus;

    @Resource
    private RecommendedMedicineService recommendedMedicineService;

    @Resource
    private PrescriptionBusinessRelationMapper prescriptionBusinessRelationMapper;

    @Resource
    private PrescriptionInstanceRelationMapper prescriptionInstanceRelationMapper;

    @Resource
    private DrugMatchRecommendPipeLineHandler drugMatchRecommendPipeLineHandler;

    @Resource
    private PrescriptionRecommendHandler prescriptionRecommendHandler;

    @Resource
    private ChinesePrescriptionInfoMapper chinesePrescriptionInfoMapper;

    @Resource
    private MedicationRecomMapper medicationRecomMapper;

    @Resource
    private IDrMedicationRecomDetailService drMedicationRecomDetailService;

    @Resource
    private IMedicationRecomDao medicationRecomDao;

    @Resource
    private ChinesePrescriptionPriceContext chinesePrescriptionPriceContext;

    @Resource
    private ChineseMedicineRemoteApi chineseRemoteApi;

    @Resource
    private CureConsultFeignClient cureConsultFeignClient;

    @Resource
    private IPrescriptionInstanceMedicationPolicyService prescriptionInstanceMedicationPolicyService;

    @Resource
    private DrMedicationRecomDiagnosisMapper drMedicationRecomDiagnosisMapper;

    @Resource
    private HealthPrescriptionMapper healthPrescriptionMapper;

    @Resource
    private IDrHealthPrescriptionDetailDao drHealthPrescriptionDetailDao;

    @Resource
    private PrescriptionMapper prescriptionMapper;

    @Resource
    private PrescriptionRecomDetailMapper prescriptionRecomDetailMapper;

    @Resource
    private IRecomAuditService recomAuditService;

    @Resource
    private IMedicationRecomInfoDao medicationRecomInfoDao;

    @Resource
    private IMedicationRequireService medicationRequireService;

    @Resource
    private IPrescriptionDraftService prescriptionDraftService;

    @Resource
    private PrescriptionOperationLogService prescriptionOperationLogService;

    @Resource
    private IPrescriptionUnionUseDrugService prescriptionUnionUseDrugService;

    @Resource
    private ICombinationPrescriptionService combinationPrescriptionService;

    @Resource
    private AdsHuihuiEffectResultStatService adsHuihuiEffectResultStatService;

    @Resource
    private IPrescriptionInstanceServicePolicyService prescriptionInstanceServicePolicyService;

    @Resource
    private IPrescriptionInstanceServicePolicyService instanceServicePolicyService;

    @Resource
    private IPrescriptionRecommendationRelationService prescriptionRecommendationRelationService;

    @Resource
    private IAmrRelationPrescriptionService amrRelationPrescriptionService;

    @Resource
    private IAdvanceMedicalRecordService advanceMedicalRecordService;

    @Resource
    private PatientFacadePlus patientFacadePlus;

    @Resource
    private CureFeignPlus cureFeignPlus;

    @Resource
    private PatientBacklogHandler patientBacklogHandler;

    @Resource
    private AssistantFeignPlus assistantFeignPlus;

    @Resource
    MedicationRecomDetailMapper medicationRecomDetailMapper;

    @Autowired
    private IChineseMedicinePrescriptionService chineseMedicinePrescriptionService;

    @Autowired
    private ProductBussinessRemoteApi productBussinessRemoteApi;

    @Resource
    private ImRemotePlus imRemotePlus;

    @Value(value = "${bs.recommend.suggestWestern.switchFlag}")
    private Integer switchFlag;

    @Value(value = "${presription.number.autoIncrement.value}")
    private Long presriptionNumberAutoIncrementValue;

    @Value("${prescription.used.ban.JobName}")
    public String prescriptionUsedBanJobName;

    @Value("${aggreement.start.making.weight:2000}")
    private String aggreementStartMakingWeight;

    @Value("${recommend.prescription.selfRecommendationNum:2}")
    private Integer SELF_RECOMMENDATION_NUM;

    @Value("${recommend.prescription.platformNum:2}")
    private Integer PLATFORM_NUM;

    @Value("${recommend.prescription.promotionNum:1}")
    private Integer PROMOTION_NUM;

    @Value("${recommend.prescription.selfRecommendationNumImport:4}")
    private Integer SELF_RECOMMENDATION_NUM_IMPORT;

    @Value("${recommend.prescription.platformNumImport:4}")
    private Integer PLATFORM_NUM_IMPORT;

    @Value("${recommend.prescription.promotionNumImport:2}")
    private Integer PROMOTION_NUM_IMPORT;

    @Value("${aggreement.dispensing.granules.icon}")
    private String aggreementDispensingGranulesIcon;

    @Value("${aggreement.pills.icon}")
    private String aggreementPillsIcon;

    @Value("${aggreement.pulvis.icon}")
    private String aggreementPulvisIcon;

    @Value("${check.version:4.1.0}")
    private String checkVersion;

    @Value("${usage.default.medicationCycle:30}")
    private Integer usageDefaultMedicationCycle;

    @Value("${page.query.prescription.sort.config}")
    private String pageQueryPrescriptionSortConfig;

    @Value("#{'${recommended.diagnosis.special.list:}'.split(',')}")
    private List<String> recommendedDiagnosisSpecialList;

    @Value("#{'${recommended.syndrome.special.list:}'.split(',')}")
    private List<String> recommendedSyndromeSpecialList;

    @Value("#{'${protocol.diagnosis.special.list:}'.split(',')}")
    private List<String> protocolDiagnosisSpecialList;

    @Value("#{'${protocol.syndrome.special.list:}'.split(',')}")
    private List<String> protocolSyndromeSpecialList;

    @Value("${recommend.smart.prescription.new.version:5.2.1}")
    private String smartPrescriptionNewVersion;

    @Resource
    private CategoryFacade categoryFacade;

    private static final String CHECK_MESSAGE = "该协定方中以下药材存在异常，请确认是否继续操作该协定方状态为使用：";

    @Value("${recommend.diagnosis.limit:1000}")
    private Integer diagnosisLimit;

    @Value("${recommend.chinese.diagnosis.limit:1000}")
    private Integer chineseDiagnosisLimit;
    @Autowired
    private OrderRemoteApi orderRemoteApi;

    @Autowired
    private RecomUtil recomUtil;

    @Resource
    RecommendCommonConfig recommendCommonConfig;

    @Resource
    private DrMedicationRecomMapper drMedicationRecomMapper;

    @Resource
    IHealthPrescriptionService healthPrescriptionService;

    private static final String SMART_PRESCRIPTION_HAS_CREATE = "用药建议已生成，请尽快将用药建议发送给患者。";

    private static final String SMART_PRESCRIPTION_HAS_SEND = "用药建议已发送给患者，请提醒患者尽快支付。";

    /**
     * 协定方编辑校验
     * 编辑后需重新进入审核流程的字段包括:中医证型、协定方名称、医生、剂型、 药材名称/饮片剂量、协定方价格、功效、适用人群、用法用量、使用禁忌、用药说明
     *
     * @param dto
     * @return
     */
    private Boolean checkUpdatePrescription(ProtocolPrescriptionDTO dto) {
        String prescriptionSn = dto.getPrescriptionSn();
        if (StrUtil.isBlank(prescriptionSn)) {
            return Boolean.TRUE;
        }
        PrescriptionVO prescriptionVO = queryPrescriptionDetailInfo(prescriptionSn, Boolean.FALSE);
        if (Objects.isNull(prescriptionVO)) {
            return Boolean.TRUE;
        }
        Map<Integer, List<CommonDiagnosisDTO>> commonDiagnosisDTOMap = Optional.ofNullable(dto.getDiagnosisList()).orElse(Lists.newArrayList()).stream().collect(groupingBy(CommonDiagnosisDTO::getDiagnosisType));
        if (commonDiagnosisDTOMap.getOrDefault(2, Lists.newArrayList()).size() != Optional.ofNullable(prescriptionVO.getChineseDiagnosisList()).orElse(Lists.newArrayList()).size() ||
                !commonDiagnosisDTOMap.getOrDefault(2, Lists.newArrayList()).stream().map(CommonDiagnosisDTO::getDiagnosisId).collect(toList()).stream().allMatch(s -> Optional.ofNullable(prescriptionVO.getChineseDiagnosisList()).orElse(Lists.newArrayList()).stream().map(PrescriptionDiagnosisVO::getDiagnosisId).collect(toList()).contains(s))) {
            return Boolean.TRUE;
        }
        if (ObjectUtil.notEqual(dto.getPrescriptionName(), prescriptionVO.getPrescriptionName())) {
            return Boolean.TRUE;
        }
        if (ObjectUtil.notEqual(dto.getDosageType(), prescriptionVO.getChinesePrescriptionInfo().getDosageType())) {
            return Boolean.TRUE;
        }
        if (ObjectUtil.notEqual(dto.getSourceUcId(), prescriptionVO.getSourceUcId())) {
            return Boolean.TRUE;
        }
        Map<String, PrescriptionSkuDTO> afterSkuMap = dto.getSkuList().stream().collect(toMap(PrescriptionSkuDTO::getSkuCode, Function.identity()));
        List<PrescriptionSkuVO> beforeSkuList = prescriptionVO.getPrescriptionSkuList();
        if (beforeSkuList.size() != dto.getSkuList().size()) {
            return Boolean.TRUE;
        }
        for (PrescriptionSkuVO prescriptionSkuVO : beforeSkuList) {
            PrescriptionSkuDTO prescriptionSkuDTO = afterSkuMap.get(prescriptionSkuVO.getSkuCode());
            if (Objects.isNull(prescriptionSkuDTO) || prescriptionSkuDTO.getSkuNum().intValue() != prescriptionSkuVO.getSkuNum().intValue()) {
                return Boolean.TRUE;
            }
        }
        if (ObjectUtil.notEqual(dto.getPrice(), prescriptionVO.getChinesePrescriptionInfo().getPrice())) {
            return Boolean.TRUE;
        }
        if (ObjectUtil.notEqual(dto.getEfficacy(), prescriptionVO.getChinesePrescriptionInfo().getEfficacy())) {
            return Boolean.TRUE;
        }
        if (ObjectUtil.notEqual(dto.getIndications(), prescriptionVO.getChinesePrescriptionInfo().getIndications())) {
            return Boolean.TRUE;
        }
        UsageDosageDTO usageDosage = dto.getUsageDosage();
        UsageDosageVO usageDosageVO = prescriptionVO.getUsageDosage();
        if (ObjectUtil.notEqual(usageDosage.getMedicationFrequency(), usageDosageVO.getMedicationFrequency()) ||
                ObjectUtil.notEqual(usageDosage.getFrequencyValue(), usageDosageVO.getFrequencyValue()) ||
                ObjectUtil.notEqual(usageDosage.getUseQuantity(), usageDosageVO.getUseQuantity()) ||
                ObjectUtil.notEqual(usageDosage.getUseQuantityStr(), usageDosageVO.getUseQuantityStr()) ||
                ObjectUtil.notEqual(usageDosage.getUseQuantityUnit(), usageDosageVO.getUseQuantityUnit()) ||
                ObjectUtil.notEqual(usageDosage.getCycle(), usageDosageVO.getCycle()) ||
                ObjectUtil.notEqual(usageDosage.getCycleUnit(), usageDosageVO.getCycleUnit()) ||
                ObjectUtil.notEqual(usageDosage.getSpecValue(), usageDosageVO.getSpecValue()) ||
                ObjectUtil.notEqual(usageDosage.getSpecUnit(), usageDosageVO.getSpecUnit()) ||
                ObjectUtil.notEqual(usageDosage.getUsageMethod(), usageDosageVO.getUsageMethod()) ||
                ObjectUtil.notEqual(usageDosage.getUsageTime(), usageDosageVO.getUsageTime())) {
            return Boolean.TRUE;
        }
        if (dto.getPrescriptionTabooInfo().size() != prescriptionVO.getChinesePrescriptionInfo().getPrescriptionTabooInfo().size() || !dto.getPrescriptionTabooInfo().stream().allMatch(s -> prescriptionVO.getChinesePrescriptionInfo().getPrescriptionTabooInfo().contains(s))) {
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    private String[] weekDays = {"", "周一", "周二", "周三", "周四", "周五", "周六", "周日"};

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String saveOrUpdateProtocolPrescription(ProtocolPrescriptionDTO dto) {
        log.info("协定方保存更新param:{}", JSONObject.toJSONString(dto));
        //校验参数
        checkProtocolPrescriptionParam(dto);
        PrescriptionDraftEntity prescriptionDraftEntity = prescriptionDraftService.getLastByprescriptionSn(dto.getPrescriptionSn());
        if (ObjectUtil.equals(PrescriptionSourceTypeEnum.COOPERATION.getValue(), dto.getSourceType()) && checkUpdatePrescription(dto)) {
            //合作协定方进入审核流程
            return prescriptionDraftService.saveProtocolDraft(dto, Boolean.TRUE);
        } else if (ObjectUtil.equals(PrescriptionSourceTypeEnum.COOPERATION.getValue(), dto.getSourceType()) && StrUtil.isNotEmpty(dto.getPrescriptionSn()) && Objects.nonNull(prescriptionDraftEntity)) {
            //合作协定方、更新操作、无线上记录  无需进入审核流程,直接更新快照
            if (ObjectUtil.notEqual(prescriptionDraftEntity.getAuditStatus(), PrescriptionAuditStatusEnum.DOCTOR_AUDIT_PASS.getValue())) {
                saveOrUpdatePrescription(dto);
                return prescriptionDraftService.saveProtocolDraft(dto, Boolean.FALSE);
            }
            if (Objects.nonNull(this.queryByPrescriptionSn(dto.getPrescriptionSn()))) {
                return saveOrUpdatePrescription(dto);
            }
        }
        //更新线上协定方
        return saveOrUpdatePrescription(dto);
    }

    private String saveOrUpdatePrescription(ProtocolPrescriptionDTO dto) {
        String prescriptionSn = dto.getPrescriptionSn();
        boolean updateFlag = StrUtil.isNotEmpty(prescriptionSn);
        if (updateFlag) {
            PrescriptionEntity prescriptionEntity = buildUpdatePrescriptionEntity(dto);
            LambdaUpdateWrapper updateWrapper = buildUpdateWrapper(prescriptionSn);
            this.update(prescriptionEntity, updateWrapper);
        } else {
            PrescriptionEntity prescriptionEntity = saveProtocolPrescription(dto);
            prescriptionSn = prescriptionEntity.getPrescriptionSn();
            this.save(prescriptionEntity);
        }
        //保存、修改中药处方扩展信息
        chinesePrescriptionInfoService.saveOrUpdateChineseProtocolPrescriptionInfo(dto);
        //保存处方诊断
        diagnosisService.batchSavePrescriptionDiagnosis(prescriptionSn, dto.getDiagnosisList());
        //保存处方药品
        medicineDetailService.batchSavePrescriptionMedicine(prescriptionSn, dto.getSkuList());
        //协定方价格变更日志
        logService.pushPrescriptionPriceChangeLog(dto);
        //更新协定方有效率
        cmsFeignClient.updateEffectiveRate(prescriptionSn, !updateFlag);
        try {
            if (updateFlag) {
                //编辑需要同步修改未购买且未过有效期的处方实例
                prescriptionInstanceRelationService.updatePrescriptionInstanceByPrescriptionSn(prescriptionSn);
            }
        } catch (Exception e) {
            log.info("处方实例修改失败e:{}", e);
        }
        prescriptionOperationLogService.asyncAddOperationLog(prescriptionSn, dto.getOperatorUcName(), updateFlag ? OperateLogTypeEnum.UPDATE.getCode() : OperateLogTypeEnum.INSERT.getCode(), JSON.toJSONString(queryPrescriptionDetailInfo(prescriptionSn, Boolean.TRUE)));
        return prescriptionSn;
    }

    private List<CommonDiagnosisDTO> filterCommonDiagnosis(ProtocolPrescriptionDTO dto, int diagnosis) {
        return dto.getDiagnosisList().stream().filter(d -> ObjectUtil.equals(d.getDiagnosisType(), diagnosis)).collect(Collectors.toList());
    }

    private void checkProtocolPrescriptionParam(ProtocolPrescriptionDTO dto) {
        String prescriptionSn = dto.getPrescriptionSn();
        List<CommonDiagnosisDTO> westernMedicineDiagnosisList = filterCommonDiagnosis(dto, DiagnosisConstant.DIAGNOSIS);
        if (CollUtil.size(westernMedicineDiagnosisList) > diagnosisLimit) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "西医诊断数量不能超过" + diagnosisLimit + "个");
        }
        List<CommonDiagnosisDTO> chineseMedicineDiagnosisList = filterCommonDiagnosis(dto, DiagnosisConstant.CHINESE_DIAGNOSIS);
        if (CollUtil.size(chineseMedicineDiagnosisList) > chineseDiagnosisLimit) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "中医证型数量不能超过" + chineseDiagnosisLimit + "个");
        }
        if (PrescriptionSourceTypeEnum.COOPERATION.getValue().equals(dto.getSourceType()) && ObjectUtil.isNull(dto.getSourceUcId())) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "合作协定方产权人信息不能为空");
        }
        if (StrUtil.isEmpty(dto.getPrescriptionName())) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "协定方名称不能为空");
        }
        if (ArrayUtil.isEmpty(dto.getDiagnosisList())) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "诊断不能为空");
        }
        if (dto.getPrescriptionName().length() > 20) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "协定方名称不能超过20个");
        }
        if (StrUtil.isEmpty(dto.getEfficacy())) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "功效不能为空");
        }
        // 适用人群必填，不能为空
        if (StrUtil.isEmpty(dto.getIndications())) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "适用人群不能为空");
        }
        // 适用人群小于500字
        if (dto.getIndications().length() > 500) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "适用人群字段不能超过500字");
        }
        Integer count = checkNameAndCycleRepeat(dto);
        if (count > 0) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "协定方名称、周期重复");
        }
        // 方号参数的判断（重复性校验）
        if (Objects.equals(dto.getSourceType(), 1) || Objects.equals(dto.getSourceType(), 2)) {
            // 方号不为空字符串
            if (StrUtil.isEmpty(dto.getPrescriptionNumber())) {
                throw new BusinessException(BaseExceptionCodes.FAILED, "协定方方号不能为空");
            }
            // 来源是 平台/医生，需要对方号做重复性判断，注意，不能算上他自己（不然更新会报错）
            Integer prescriptionNumberCount = checkPrescriptionNumberRepeat(prescriptionSn, dto.getPrescriptionNumber());
            if (prescriptionNumberCount > 0) {
                throw new BusinessException(BaseExceptionCodes.FAILED, "协定方方号不能重复");
            }
        }
        if (StrUtil.isEmpty(prescriptionSn)) {
            return;
        }
        PrescriptionEntity prescription = queryByPrescriptionSn(prescriptionSn);
        if (ObjectUtil.isNull(prescription)) {
            PrescriptionDraftEntity prescriptionDraftEntity = prescriptionDraftService.getLastByprescriptionSn(prescriptionSn);
            if (Objects.nonNull(prescriptionDraftEntity)) {
                prescription = BeanUtil.copyProperties(prescriptionDraftEntity, PrescriptionEntity.class);
            }
        }
        if (ObjectUtil.isNull(prescription)) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "处方不存在");
        }
        Integer firstUse = prescription.getFirstUse();
        if (ObjectUtil.equals(firstUse, 1)) {
            if (ObjectUtil.notEqual(dto.getAgencyId(), prescription.getAgencyId())) {
                throw new BusinessException(BaseExceptionCodes.FAILED, "互联网医院不能修改");
            }
            if (ObjectUtil.notEqual(prescription.getSourceType(), dto.getSourceType())) {
                throw new BusinessException(BaseExceptionCodes.FAILED, "来源不能修改");
            }
            if (ObjectUtil.equals(prescription.getSourceType(), PrescriptionSourceTypeEnum.COOPERATION.getValue())) {
                if (ObjectUtil.notEqual(dto.getSourceType(), PrescriptionSourceTypeEnum.COOPERATION.getValue()) ||
                        ObjectUtil.notEqual(dto.getSourceUcId(), dto.getSourceUcId())) {
                    throw new BusinessException(BaseExceptionCodes.FAILED, "合作人不能修改");
                }
            }
        }

        if (ObjectUtil.equals(prescription.getPrescriptionBusinessType(), PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
            //使用过的协定方不能编辑互联网医院、药品、政策信息
            if (ObjectUtil.notEqual(firstUse, 1)) {
                return;
            }
        }
    }

    private Integer checkPrescriptionNumberRepeat(String prescriptionsSn, String prescriptionNumber) {
        LambdaQueryWrapper<PrescriptionEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PrescriptionEntity::getPrescriptionNumber, prescriptionNumber);
        wrapper.eq(PrescriptionEntity::getDelFlag, DelFlagEnum.NO.getValue());
        wrapper.ne(StrUtil.isNotBlank(prescriptionsSn), PrescriptionEntity::getPrescriptionSn, prescriptionsSn);
        LambdaQueryWrapper<PrescriptionDraftEntity> queryWrapper = new LambdaQueryWrapper<PrescriptionDraftEntity>()
                .ne(PrescriptionDraftEntity::getAuditStatus, PrescriptionAuditStatusEnum.DOCTOR_AUDIT_PASS.getValue())
                .eq(PrescriptionDraftEntity::getPrescriptionNumber, prescriptionNumber)
                .ne(StrUtil.isNotBlank(prescriptionsSn), PrescriptionDraftEntity::getPrescriptionSn, prescriptionsSn)
                .eq(PrescriptionDraftEntity::getDelFlag, DelFlagEnum.NO.getValue());
        return this.count(wrapper) + prescriptionDraftService.count(queryWrapper);
    }

    @Override
    public PrescriptionEntity saveProtocolPrescription(ProtocolPrescriptionDTO dto) {
        PrescriptionEntity prescriptionEntity = BeanUtil.copyProperties(dto, PrescriptionEntity.class);
        prescriptionEntity.setSelfRecommendDoctorInfo(dto.getSelfRecommendDoctorInfoIds());
        String prescriptionSn;
        GenerateCombinedProductCodeDTO codeDTO = GenerateCombinedProductCodeDTO.builder()
                .code(ProductTypeEnum.AGREEMENT_COMBINATION.getCode()).date(DateUtil.getCurrentDate()).build();
        List<GenerateCombinedProductCodeDTO> productCodeDTOS = productFeignPlus.generateCombinedProductCode(Arrays.asList(codeDTO));
        prescriptionSn = productCodeDTOS.stream().findFirst().get().getSn();
        //设置方号 - 来源是平台/医生就已经存入了(BeanUtil.copyProperties)，只有合作是需要自动生成的
        if (Objects.equals(prescriptionEntity.getSourceType(), 3)) {
            prescriptionEntity.setPrescriptionNumber(redisIncreNumHandler.getIncrePrescriptionNumber().toString());
        }
        prescriptionEntity.setPrescriptionSn(prescriptionSn);
        prescriptionEntity.setPrescriptionType(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue());
        prescriptionEntity.setPrescriptionBusinessType(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue());
        //默认有效，药品上下架状态维护有效无效
        prescriptionEntity.setEfficientStatus(1);
        prescriptionEntity.setCreatedBy(dto.getOperatorUcId());
        prescriptionEntity.setPolicyType(PrescriptionSourceTypeEnum.COOPERATION.getValue().equals(dto.getSourceType()) ?
                PolicySkuTypeEnum.XDF_COOPERATION_HAS_POLICY.getCode() : PolicySkuTypeEnum.XDF_PLATFORM_HAS_POLICY.getCode());
        //存在下架sku 处方无效
        Set<String> skuCodeSet = dto.getSkuList().stream().map(PrescriptionSkuDTO::getSkuCode).collect(Collectors.toSet());
        if (existDownSku(skuCodeSet)) {
            prescriptionEntity.setEfficientStatus(PrescriptionEfficientStatusEnum.INVALID.getValue());
        }
        dto.setPrescriptionSn(prescriptionSn);
        if (CollUtil.isNotEmpty(dto.getPrescriptionCategory())) {
            //保存前端分类
            List<Long> ids = dto.getPrescriptionCategory().stream().map(com.drstrong.health.common.vo.FrontCategoryVO::getId).collect(toList());
            prescriptionEntity.setFrontCategoryInfo(ids);
        }
        return prescriptionEntity;
    }

    private void buildPrescriptionNumber(PrescriptionEntity prescriptionEntity) {
        // 来源是合作 - 所有的包括已删除的协定方（注意，来源必须得是3才行）
        LambdaQueryWrapper<PrescriptionEntity> wrapper = new LambdaQueryWrapper<PrescriptionEntity>()
                .eq(PrescriptionEntity::getSourceType, 3)
                .orderByDesc(PrescriptionEntity::getId).last(" limit 1");
        PrescriptionEntity entity = this.getOne(wrapper);
        Matcher matcher = Pattern.compile("\\d+").matcher(entity.getPrescriptionNumber());
        if (!matcher.matches() || Long.valueOf(entity.getPrescriptionNumber()) < presriptionNumberAutoIncrementValue) {
            //非数字
            prescriptionEntity.setPrescriptionNumber(presriptionNumberAutoIncrementValue.toString());
        } else {
            Long PrescriptionNumber = Long.valueOf(entity.getPrescriptionNumber()) + 1;
            prescriptionEntity.setPrescriptionNumber(PrescriptionNumber.toString());
        }
    }

    public void checkPrescriptionNumber(String prescriptionSn, ProtocolPrescriptionDTO dto) {
        PrescriptionEntity prescriptionEntity = queryByPrescriptionSn(prescriptionSn);
        if (Objects.isNull(prescriptionEntity)) {
            PrescriptionDraftEntity prescriptionDraftEntity = prescriptionDraftService.getLastByprescriptionSn(prescriptionSn);
            if (Objects.nonNull(prescriptionDraftEntity)) {
                prescriptionEntity = BeanUtil.copyProperties(prescriptionDraftEntity, PrescriptionEntity.class);
            }
        }
        if (ObjectUtil.notEqual(dto.getPrescriptionNumber(), prescriptionEntity.getPrescriptionNumber())) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "协定方方号不能变更");
        }
    }

    @Override
    public PrescriptionEntity buildUpdatePrescriptionEntity(ProtocolPrescriptionDTO dto) {
        String prescriptionSn = dto.getPrescriptionSn();
        checkPrescriptionNumber(prescriptionSn, dto);
        if (StrUtil.isEmpty(prescriptionSn)) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "处方编码不能为空");
        }
        PrescriptionEntity prescriptionEntity = BeanUtil.copyProperties(dto, PrescriptionEntity.class);
        prescriptionEntity.setSelfRecommendDoctorInfo(dto.getSelfRecommendDoctorInfoIds());
        if (ObjectUtil.notEqual(PrescriptionSourceTypeEnum.DOCTOR.getValue(), dto.getSourceType()) && ObjectUtil.notEqual(PrescriptionSourceTypeEnum.COOPERATION.getValue(), dto.getSourceType())) {
            prescriptionEntity.setSourceUcId(0L);
        }
        prescriptionEntity.setChangedBy(dto.getOperatorUcId());
        prescriptionEntity.setChangedAt(LocalDateTimeUtil.now());
        //存在下架sku 处方无效
        Set<String> skuCodeSet = dto.getSkuList().stream().map(PrescriptionSkuDTO::getSkuCode).collect(Collectors.toSet());
        if (existDownSku(skuCodeSet)) {
            prescriptionEntity.setEfficientStatus(PrescriptionEfficientStatusEnum.INVALID.getValue());
        }
        prescriptionEntity.setPolicyType(PrescriptionSourceTypeEnum.COOPERATION.getValue().equals(dto.getSourceType()) ?
                PolicySkuTypeEnum.XDF_COOPERATION_HAS_POLICY.getCode() : PolicySkuTypeEnum.XDF_PLATFORM_HAS_POLICY.getCode());
        prescriptionEntity.setPrescriptionType(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue());
        prescriptionEntity.setPrescriptionBusinessType(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue());
        if (CollUtil.isNotEmpty(dto.getPrescriptionCategory())) {
            //保存前端分类
            List<Long> ids = dto.getPrescriptionCategory().stream().map(com.drstrong.health.common.vo.FrontCategoryVO::getId).collect(toList());
            prescriptionEntity.setFrontCategoryInfo(ids);
        }
        //修改处方主体信息
        return prescriptionEntity;
    }

    @Override
    public PrescriptionEntity queryByPrescriptionSn(String prescriptionSn) {
        if (StrUtil.isEmpty(prescriptionSn)) {
            return null;
        }
        LambdaQueryWrapper<PrescriptionEntity> queryWrapper = buildQueryWrapper(
                QueryPrescriptionRequest.builder().prescriptionSn(prescriptionSn).build()
        );
        return this.getOne(queryWrapper);
    }

    private LambdaQueryWrapper<PrescriptionEntity> buildQueryWrapper(QueryPrescriptionRequest request) {
        LambdaQueryWrapper<PrescriptionEntity> queryWrapper = Wrappers.<PrescriptionEntity>lambdaQuery()
                .eq(PrescriptionEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(ObjectUtil.isNotNull(request.getPrescriptionType()), PrescriptionEntity::getPrescriptionType, request.getPrescriptionType())
                .eq(ObjectUtil.isNotNull(request.getPrescriptionBusinessType()), PrescriptionEntity::getPrescriptionBusinessType, request.getPrescriptionBusinessType())
                .eq(StrUtil.isNotEmpty(request.getPrescriptionSn()), PrescriptionEntity::getPrescriptionSn, request.getPrescriptionSn())
                .eq(StrUtil.isNotEmpty(request.getPrescriptionNumber()), PrescriptionEntity::getPrescriptionNumber, request.getPrescriptionNumber())
                .eq(StrUtil.isNotEmpty(request.getPrescriptionName()), PrescriptionEntity::getPrescriptionName, request.getPrescriptionName());
        return queryWrapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delByPrescriptionSn(ProtocolPrescriptionDTO dto) {
        String prescriptionSn = dto.getPrescriptionSn();
        AssertUtils.notTrue(StrUtil.isEmpty(prescriptionSn), "处方编号不能为空");
        log.info("处方删除prescriptionSn:{}", prescriptionSn);
        PrescriptionEntity prescriptionEntity = queryByPrescriptionSn(prescriptionSn);
        if (Objects.nonNull(prescriptionEntity)) {
            LambdaUpdateWrapper<PrescriptionEntity> updateWrapper = buildUpdateWrapper(prescriptionSn);
            updateWrapper.set(PrescriptionEntity::getDelFlag, DelFlagEnum.YES.getValue())
                    .set(ObjectUtil.isNotNull(dto.getOperatorUcId()), PrescriptionEntity::getChangedBy, dto.getOperatorUcId());
            //操作日志
            prescriptionOperationLogService.asyncAddOperationLog(prescriptionSn, dto.getOperatorUcName(), OperateLogTypeEnum.DELETE.getCode(), JSON.toJSONString(prescriptionService.queryPrescriptionDetailInfo(prescriptionSn, Boolean.TRUE)));
            //删除处方主体
            this.update(updateWrapper);
            //删除处方扩展信息
            chinesePrescriptionInfoService.delByPrescriptionSn(prescriptionSn);
            //删除处方诊断
            diagnosisService.delPrescriptionDiagnosisBySn(prescriptionSn);
            //删除处方药品
            medicineDetailService.delPrescriptionMedicineBySn(prescriptionSn);
        }
        //失效BD工单/待办/医生待办
        prescriptionDraftService.invalidWorkOrderAndBackLog(prescriptionSn);
        //删除协定方快照信息
        prescriptionDraftService.delByPrescriptionSn(dto);
    }

    @Override
    public PageResult<PrescriptionVO> queryPage(QueryPrescriptionRequest request) {
        Integer queryAuditStatus = request.getAuditStatus();
        List<PrescriptionVO> prescriptionVOList = Lists.newArrayList();
        if (Objects.isNull(queryAuditStatus) || (Objects.nonNull(queryAuditStatus) && ObjectUtil.equals(PrescriptionAuditStatusEnum.DOCTOR_AUDIT_PASS.getValue(), queryAuditStatus))) {
            request.setPrescriptionType(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue());
            request.setPrescriptionBusinessType(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue());
            prescriptionVOList.addAll(this.baseMapper.queryList(request));
        }
        //协定方快照信息
        List<PrescriptionVO> prescriptionVODraftList = Lists.newArrayList();
        if (Objects.isNull(queryAuditStatus) || ObjectUtil.notEqual(PrescriptionAuditStatusEnum.DOCTOR_AUDIT_PASS.getValue(), queryAuditStatus)) {
            request.setAuditStatus(PrescriptionAuditStatusEnum.DOCTOR_AUDIT_PASS.getValue());
            prescriptionVODraftList.addAll(prescriptionDraftService.queryList(request));
            if (Objects.nonNull(queryAuditStatus) && CollectionUtils.isNotEmpty(prescriptionVODraftList)) {
                List<PrescriptionVO> draftList = Lists.newArrayList();
                for (PrescriptionVO prescriptionVO : prescriptionVODraftList) {
                    if (ObjectUtil.equals(PrescriptionAuditStatusEnum.WAIT_AUDIT.getValue(), queryAuditStatus) && (prescriptionVO.getAuditStatus().equals(PrescriptionAuditStatusEnum.WAIT_AUDIT.getValue()) || prescriptionVO.getAuditStatus().equals(PrescriptionAuditStatusEnum.DOCTOR_AUDIT_NOT_PASS.getValue()))) {
                        draftList.add(prescriptionVO);
                    } else if (ObjectUtil.equals(prescriptionVO.getAuditStatus(), queryAuditStatus)) {
                        draftList.add(prescriptionVO);
                    }
                }
                prescriptionVODraftList = draftList;
            }
        }
        List<String> prescriptionDraftSnList = prescriptionVODraftList.stream().map(PrescriptionVO::getPrescriptionSn).collect(toList());
        Map<String, PrescriptionVO> prescriptionDraftMap = prescriptionVODraftList.stream().collect(toMap(PrescriptionVO::getPrescriptionSn, dto -> dto, (v1, v2) -> v1));
        if (CollectionUtil.isNotEmpty(prescriptionVODraftList)) {
            Map<String, PrescriptionEntity> prescriptionVOMap = this.selectBySnList(prescriptionDraftSnList).stream().collect(toMap(PrescriptionEntity::getPrescriptionSn, Function.identity()));
            for (PrescriptionVO prescriptionVO : prescriptionVODraftList) {
                PrescriptionEntity entity = prescriptionVOMap.get(prescriptionVO.getPrescriptionSn());
                if (Objects.isNull(entity)) {
                    continue;
                }
                prescriptionVO.setUseState(entity.getUseState());
            }
        }
        if (CollectionUtil.isNotEmpty(prescriptionVOList)) {
            Map<String, PrescriptionDraftEntity> draftEntityMap = prescriptionDraftService.list(new LambdaQueryWrapper<PrescriptionDraftEntity>()
                            .ne(PrescriptionDraftEntity::getAuditStatus, PrescriptionAuditStatusEnum.DOCTOR_AUDIT_PASS.getValue())
                            .in(PrescriptionDraftEntity::getPrescriptionSn, prescriptionVOList.stream().map(PrescriptionVO::getPrescriptionSn).collect(toList()))
                            .eq(PrescriptionDraftEntity::getDelFlag, DelFlagEnum.NO.getValue())).stream()
                    .collect(groupingBy(PrescriptionDraftEntity::getPrescriptionSn, reducing((a, b) -> a.getId() > b.getId() ? a : b)))
                    .entrySet().stream()
                    .collect(toMap(Map.Entry::getKey, entry -> entry.getValue().orElse(null)));
            List<PrescriptionVO> voList = Lists.newArrayList();
            for (PrescriptionVO prescriptionVO : prescriptionVOList) {
                if (prescriptionDraftSnList.contains(prescriptionVO.getPrescriptionSn())) {
                    //存在快照数据且查出快照数据 + 查出主表数据 -> 展示快照数据
                    prescriptionDraftMap.get(prescriptionVO.getPrescriptionSn()).setBussinessSn(null);
                } else if (Objects.nonNull(draftEntityMap.get(prescriptionVO.getPrescriptionSn())) && !prescriptionDraftSnList.contains(prescriptionVO.getPrescriptionSn())) {
                    //存在快照数据但未查出快照数据 + 查出主表数据 -> 不展示数据
                    continue;
                } else {
                    prescriptionVO.setAuditStatus(PrescriptionAuditStatusEnum.DOCTOR_AUDIT_PASS.getValue());
                    voList.add(prescriptionVO);
                }
            }
            prescriptionVOList = voList;
        }
        prescriptionVOList.addAll(prescriptionVODraftList);
        prescriptionVOList = prescriptionVOList.stream().sorted(Comparator.comparing(PrescriptionVO::getCreatedAt).reversed()).collect(toList());
        if (request.getPageSize() == -1) {
            prescriptionValueConvert(prescriptionVOList);
            return new PageResult<>(prescriptionVOList, (int) prescriptionVOList.size(), (int) request.getPageSize(), (int) request.getPageNo());
        }
        Page<PrescriptionVO> page = PageUtil.newPage(prescriptionVOList, PageVO.newBuilder().pageNo(request.getPageNo()).pageSize(request.getPageSize()).build());
        List<PrescriptionVO> records = page.getRecords();
        //中医、诊断关联信息填充
        prescriptionValueConvert(records);
        return new PageResult<>(records, (int) page.getTotal(), (int) page.getSize(), (int) page.getCurrent());
    }

    private List<StaffVo> getErpBaseInfoList(List<String> staffSnList) {
        if (CollectionUtils.isEmpty(staffSnList)) {
            return Lists.newArrayList();
        }
        List<StaffVo> result = Lists.newArrayList();
        List<List<String>> listList = Lists.partition(staffSnList, 100);
        for (List<String> strings : listList) {
            result.addAll(iStaffFeignClient.baseInfoList(strings).getData());
        }
        return result;
    }

    private void prescriptionValueConvert(List<PrescriptionVO> prescriptionVOList) {
        if (CollUtil.isEmpty(prescriptionVOList)) {
            return;
        }
        List<String> prescriptionSnList = Lists.newArrayList();
        for (PrescriptionVO prescriptionVO : prescriptionVOList) {
            if (StrUtil.isNotBlank(prescriptionVO.getBussinessSn())) {
                //快照版本
                prescriptionSnList.add(prescriptionVO.getBussinessSn());
            } else {
                //线上版本
                prescriptionSnList.add(prescriptionVO.getPrescriptionSn());
            }
        }
        List<Long> ucDoctorIds = prescriptionVOList.stream().filter(s -> PrescriptionSourceTypeEnum.COOPERATION.getValue().equals(s.getSourceType()) && Objects.nonNull(s.getSourceUcId())).map(PrescriptionVO::getSourceUcId).distinct().collect(toList());
        Map<Long, BsUserInfoVO> bsUserInfoVOMap = Maps.newHashMap();
        Map<String, StaffVo> staffVoMap = Maps.newHashMap();
        if (CollectionUtils.isNotEmpty(ucDoctorIds)) {
            List<BsUserInfoVO> bsUserInfoVOS = ucUserFacadePlus.selectBDByUcDoctorIds(ucDoctorIds);
            if (CollectionUtils.isNotEmpty(bsUserInfoVOS)) {
                bsUserInfoVOMap.putAll(bsUserInfoVOS.stream().collect(toMap(BsUserInfoVO::getUcDoctorId, v1 -> v1, (v1, v2) -> v1)));
                List<StaffVo> staffVoList = getErpBaseInfoList(bsUserInfoVOS.stream().map(BsUserInfoVO::getErpId).distinct().collect(toList()));
                staffVoMap.putAll(staffVoList.stream().collect(toMap(StaffVo::getStaffSn, v1 -> v1, (v1, v2) -> v1)));
            }
        }
        CompletableFuture<Map<String, List<UnionDrugDetailVO.SkuInfoVO>>> mapCompletableFuture = CompletableFuture.supplyAsync(() -> getUnionDrugList(prescriptionVOList));
        List<ChinesePrescriptionInfoEntity> entityList = chinesePrescriptionInfoService.queryByPrescriptionSnList(prescriptionSnList);
        List<ChinesePrescriptionInfoVO> infoVOS = BeanUtil.copyToList(entityList, ChinesePrescriptionInfoVO.class);
        Map<String, ChinesePrescriptionInfoVO> prescriptionInfoVOMap = infoVOS.stream().collect(Collectors.toMap(ChinesePrescriptionInfoVO::getPrescriptionSn, v -> v, (v1, v2) -> v1));
        Map<String, List<PrescriptionDiagnosisEntity>> diagnosisMap = diagnosisService.queryDiagnosisMap(prescriptionSnList);
        List<QueryAgreementSkuPolicyRequest> policyRequests = Lists.newArrayListWithCapacity(prescriptionVOList.size());
        Map<String, List<PrescriptionSkuDetailEntity>> skuDetailEntityMap = prescriptionSkuDetailService.queryByPrescriptionSnList(prescriptionSnList).stream().collect(Collectors.groupingBy(PrescriptionSkuDetailEntity::getPrescriptionSn));
        List<Long> doctorIds = prescriptionVOList.stream().map(PrescriptionVO::getSourceUcId).collect(toList());
        Map<Long, DoctorVO> doctorVOMap = doctorFacadePlus.selectMapByUcDoctorIds(doctorIds);
        List<PrescriptionEntity> prescriptionEntities = this.selectBySnList(prescriptionSnList);
        Map<String, PrescriptionEntity> prescriptionEntityMap = prescriptionEntities.stream().collect(toMap(PrescriptionEntity::getPrescriptionSn, v -> v, (v1, v2) -> v1));
        List<String> associatedBusinessIdList = prescriptionVOList.stream().map(PrescriptionVO::getAssociatedBusinessId).filter(ObjectUtil::isNotNull).distinct().collect(toList());
        List<PrescriptionEntity> prescriptionAssociatedList = this.queryByPrescriptionSnList(associatedBusinessIdList);
        Map<String, PrescriptionEntity> prescriptionAssociatedMap = prescriptionAssociatedList.stream().collect(toMap(PrescriptionEntity::getPrescriptionSn, dto -> dto, (v1, v2) -> v1));
        prescriptionVOList.forEach(p -> {
            if (PrescriptionSourceTypeEnum.COOPERATION.getValue().equals(p.getSourceType()) && Objects.nonNull(p.getSourceUcId())) {
                BsUserInfoVO bsUserInfoVO = bsUserInfoVOMap.get(p.getSourceUcId());
                p.setBdName(Objects.nonNull(bsUserInfoVO) ? bsUserInfoVO.getUserName() : CharSequenceUtil.EMPTY);
                if (Objects.nonNull(bsUserInfoVO)) {
                    StaffVo staffVo = staffVoMap.get(bsUserInfoVO.getErpId());
                    if (Objects.nonNull(staffVo)) {
                        p.setDptName(staffVo.getDptName());
                        p.setMajorAreaName(staffVo.getMajorAreaName());
                    }
                }
            }
            String prescriptionSn = p.getPrescriptionSn();
            policyRequests.add(QueryAgreementSkuPolicyRequest.builder()
                    .skuCode(prescriptionSn).agencyId(Long.valueOf(p.getAgencyId())).build());
            //中医处方扩展信息
            ChinesePrescriptionInfoVO chinesePrescriptionInfoVO = prescriptionInfoVOMap.get(prescriptionSn);
            if (Objects.isNull(chinesePrescriptionInfoVO) && StrUtil.isNotEmpty(p.getBussinessSn())) {
                chinesePrescriptionInfoVO = prescriptionInfoVOMap.get(p.getBussinessSn());
            }
            p.setChinesePrescriptionInfo(chinesePrescriptionInfoVO);
            List<PrescriptionDiagnosisEntity> diagnosisEntities = diagnosisMap.get(prescriptionSn);
            if (CollUtil.isEmpty(diagnosisEntities) && StrUtil.isNotEmpty(p.getBussinessSn())) {
                diagnosisEntities = diagnosisMap.get(p.getBussinessSn());
            }
            if (CollUtil.isNotEmpty(diagnosisEntities)) {
                //诊断信息
                p.setPrescriptionDiagnosisList(BeanUtil.copyToList(diagnosisEntities, PrescriptionDiagnosisVO.class));
            }
            DoctorVO doctorVO = doctorVOMap.get(p.getSourceUcId());
            prescriptionValueConvert(p, doctorVO);
            if (Objects.nonNull(p.getAgencyId())) {
                p.setAgencyIdDesc(AgencyNewContant.getNameByCode(p.getAgencyId(), Date.from(p.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant())));
            }
            //协定方明细信息
            List<PrescriptionSkuDetailEntity> skuDetailEntityList = skuDetailEntityMap.get(prescriptionSn);
            if (CollUtil.isEmpty(skuDetailEntityList) && StrUtil.isNotEmpty(p.getBussinessSn())) {
                skuDetailEntityList = skuDetailEntityMap.get(p.getBussinessSn());
            }
            if (CollUtil.isNotEmpty(skuDetailEntityList)) {
                List<PrescriptionSkuVO> prescriptionSkuList = Lists.newArrayList();
                for (PrescriptionSkuDetailEntity prescriptionSkuDetailEntity : skuDetailEntityList) {
                    PrescriptionSkuVO prescriptionSkuVO = new PrescriptionSkuVO();
                    prescriptionSkuVO.setPrescriptionSn(prescriptionSn);
                    prescriptionSkuVO.setSkuCode(prescriptionSkuDetailEntity.getSkuCode());
                    prescriptionSkuVO.setSkuName(prescriptionSkuDetailEntity.getSkuName());
                    prescriptionSkuVO.setSkuType(prescriptionSkuDetailEntity.getSkuType());
                    prescriptionSkuVO.setSkuNum(prescriptionSkuDetailEntity.getSkuNum());
                    prescriptionSkuList.add(prescriptionSkuVO);
                }
                p.setPrescriptionSkuList(prescriptionSkuList);
            }
            //关联处方
            if (ObjectUtil.isNotNull(prescriptionAssociatedMap) && StrUtil.isNotEmpty(p.getAssociatedBusinessId())) {
                PrescriptionEntity prescriptionEntity = prescriptionAssociatedMap.get(p.getAssociatedBusinessId());
                p.setAssociationDetailVo(prescriptionEntity == null ? new AssociationDetailVo() : new AssociationDetailVo(prescriptionEntity.getId(), prescriptionEntity.getPrescriptionName(), prescriptionEntity.getPrescriptionSn(), prescriptionEntity.getUsageDosage().getCycle(), prescriptionEntity.getUsageDosage().getCycleUnit()));
            }
            p.setFrequency(Optional.ofNullable(p.getChinesePrescriptionInfo()).map(c -> c.getBaseFrequencyNum()).orElse(0) + Optional.ofNullable(p.getFrequency()).orElse(0));
        });
        //政策信息查询
        Map<String, Boolean> policyMap = productFeignPlus.skuHasPolicy(policyRequests);
        Map<String, List<UnionDrugDetailVO.SkuInfoVO>> unionDrugMap = mapCompletableFuture.join();
        // 判断是否要自动生成推荐方（默认true），如果说库里已经有了自动生成的数据，改成false
        List<String> prescriptionNameList = prescriptionVOList.stream().map(PrescriptionVO::getPrescriptionName).collect(Collectors.toList());
        Map<String, CombinationPrescriptionEntity> combinationPrescriptionEntityMap = Maps.newHashMap();
        if (CollUtil.isNotEmpty(prescriptionNameList)) {
            combinationPrescriptionEntityMap = combinationPrescriptionService.list(Wrappers.<CombinationPrescriptionEntity>lambdaQuery()
                            .in(CombinationPrescriptionEntity::getCombinationPrescriptionName, prescriptionNameList)).stream()
                    .filter(c -> ObjectUtil.equals(c.getBuildStatus(), BuildStatusEnum.AUTOMATIC_OPERATION.getValue()))
                    .collect(toMap(CombinationPrescriptionEntity::getCombinationPrescriptionName, c -> c, (v1, v2) -> v1));
        }
        for (PrescriptionVO p : prescriptionVOList) {
            p.setContainPolicy(policyMap.get(p.getPrescriptionSn()));
            CombinationPrescriptionEntity combinationPrescriptionEntity = combinationPrescriptionEntityMap.get(p.getPrescriptionName());
            if (ObjectUtil.isNotEmpty(combinationPrescriptionEntity)) {
                p.setAutomaticGenerateFlag(Boolean.FALSE);
            }
            List<UnionDrugDetailVO.SkuInfoVO> skuInfoVOS = unionDrugMap.get(p.getPrescriptionSn());
            if (CollUtil.isNotEmpty(skuInfoVOS)) {
                p.setRelationUnionDrugList(skuInfoVOS);
            }
            PrescriptionEntity prescriptionEntity = prescriptionEntityMap.get(p.getPrescriptionSn());
            if (ObjectUtil.isNotEmpty(prescriptionEntity)) {
                p.setSelfRecommendDoctorIds(prescriptionEntity.getSelfRecommendDoctorInfo());
            }
        }
    }

    private Map<String, List<UnionDrugDetailVO.SkuInfoVO>> getUnionDrugList(List<PrescriptionVO> prescriptionVOList) {
        List<String> prescriptionSnList = prescriptionVOList.stream().filter(p -> ObjectUtil.equal(p.getRelationUnionDrug(), 1)).map(PrescriptionVO::getPrescriptionSn).collect(Collectors.toList());
        if (CollUtil.isEmpty(prescriptionSnList)) {
            return MapUtil.empty();
        }
        Map<String, List<UnionDrugDetailVO.SkuInfoVO>> result = new HashMap<>();

        //当前协定方list所有联合用药关联关系
        List<PrescriptionBusinessRelation> relationList = prescriptionBusinessRelationMapper.getByBusinessCodesAndRelationBusinessTypes(prescriptionSnList, PrescriptionConstant.PRESCRIPTION_UNION_USE_DRUG_TYPE);
        //按类型分组一次查询同类型所有
        Map<Integer, List<PrescriptionBusinessRelation>> relationMap = relationList.stream().collect(Collectors.groupingBy(PrescriptionBusinessRelation::getRelationBusinessType));

        //按组遍历
        relationMap.forEach((k, businessRelations) -> {

            //当前联合用药类型的所有code编码
            Set<String> codes = businessRelations.stream().map(PrescriptionBusinessRelation::getRelationBusinessCode).collect(Collectors.toSet());

            //药品编码->（处方编码->关联关系）
            Map<String, Map<String, PrescriptionBusinessRelation>> businessRelationMap = businessRelations.stream()
                    .collect(Collectors.groupingBy(PrescriptionBusinessRelation::getRelationBusinessCode, Collectors.toMap(PrescriptionBusinessRelation::getBusinessCode, Function.identity(), (r1, r2) -> r2)));

            if (ObjectUtil.equal(k, PrescriptionRelationBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue())) {
                List<RecommendPrescriptionVO> prescriptionRecommendedByPrescriptionSns = prescriptionRecommendService.getPrescriptionRecommendedByPrescriptionSns(new ArrayList<>(codes));
                if (CollUtil.isEmpty(prescriptionRecommendedByPrescriptionSns)) {
                    return;
                }
                for (RecommendPrescriptionVO prescriptionRecommendedVO : prescriptionRecommendedByPrescriptionSns) {
                    //处方sn->关联关系
                    Map<String, PrescriptionBusinessRelation> prescriptionMap = businessRelationMap.get(prescriptionRecommendedVO.getPrescriptionSn());
                    if (MapUtil.isEmpty(prescriptionMap)) {
                        continue;
                    }
                    List<Sku> prescriptionRecommendedVOSkus = prescriptionRecommendedVO.getSkus();

                    //计算每个处方关联的推荐方的药品数量
                    prescriptionMap.forEach((prescriptionSn, relation) -> {
                        List<UnionDrugDetailVO.SkuInfoVO> skuInfoVOS = result.get(prescriptionSn);
                        if (CollUtil.isEmpty(skuInfoVOS)) {
                            skuInfoVOS = new ArrayList<>();
                        }
                        for (Sku sku : prescriptionRecommendedVOSkus) {
                            Integer quantity = ObjectUtil.defaultIfNull(sku.getQuantity(), 1);
                            Integer relationNum = ObjectUtil.defaultIfNull(relation.getRelationNum(), 1);
                            int finalQuantity = Math.max(quantity * relationNum, 1);
                            skuInfoVOS.add(UnionDrugDetailVO.SkuInfoVO.builder().skuCode(sku.getSkuCode()).skuName(sku.getName()).quantity(finalQuantity).build());
                        }
                        result.put(prescriptionSn, skuInfoVOS);
                    });
                }
            } else if (ObjectUtil.equal(k, PrescriptionRelationBusinessTypeEnum.HEALTH_PRODUCTS.getValue()) || ObjectUtil.equal(k, PrescriptionRelationBusinessTypeEnum.SINGLE_DRUG.getValue())) {
                List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(MedicineDetailReq.builder().recommendSkuInfoList(buildRecommendSkuInfoList(new ArrayList<>(codes))).build());
                if (CollUtil.isEmpty(medicineDetailInfoVOS)) {
                    return;
                }
                for (MedicineDetailInfoVO detailInfoVO : medicineDetailInfoVOS) {
                    Map<String, PrescriptionBusinessRelation> businessMap = businessRelationMap.get(detailInfoVO.getSkuCode());
                    if (MapUtil.isEmpty(businessMap)) {
                        continue;
                    }
                    businessMap.forEach((prescriptionSn, v) -> {
                        List<UnionDrugDetailVO.SkuInfoVO> skuInfoVOS = result.get(prescriptionSn);
                        if (CollUtil.isEmpty(skuInfoVOS)) {
                            skuInfoVOS = new ArrayList<>();
                        }
                        skuInfoVOS.add(UnionDrugDetailVO.SkuInfoVO.builder().skuCode(detailInfoVO.getSkuCode()).skuName(detailInfoVO.getSkuName()).quantity(v.getRelationNum()).build());
                        result.put(prescriptionSn, skuInfoVOS);
                    });
                }
            } else if (ObjectUtil.equal(k, PrescriptionRelationBusinessTypeEnum.PACKAGE.getValue())) {
                List<PackageDetailResponse> packageDetailInfoList = mallServicePlus.getPackageDetailInfoList(PackageDetailReq.builder().allowQueryLabelInfo(Boolean.FALSE).packageCodeList(new ArrayList<>(codes)).build());
                if (CollUtil.isEmpty(packageDetailInfoList)) {
                    return;
                }
                for (PackageDetailResponse packageDetailResponse : packageDetailInfoList) {
                    Map<String, PrescriptionBusinessRelation> businessMap = businessRelationMap.get(packageDetailResponse.getPackageCode());
                    if (MapUtil.isEmpty(businessMap)) {
                        continue;
                    }
                    //套餐商品信息
                    PackageDetailResponse.PackageSkuInfo packageSkuInfo = packageDetailResponse.getPackageSkuInfo();
                    businessMap.forEach((prescriptionSn, v) -> {
                        List<UnionDrugDetailVO.SkuInfoVO> skuInfoVOS = result.get(prescriptionSn);
                        if (CollUtil.isEmpty(skuInfoVOS)) {
                            skuInfoVOS = new ArrayList<>();
                        }
                        Integer quantity = ObjectUtil.defaultIfNull(packageSkuInfo.getAmount(), 1);
                        Integer relationNum = ObjectUtil.defaultIfNull(v.getRelationNum(), 1);
                        int finalQuantity = Math.max(quantity * relationNum, 1);
                        skuInfoVOS.add(UnionDrugDetailVO.SkuInfoVO.builder().skuCode(packageSkuInfo.getSkuCode()).skuName(packageSkuInfo.getSkuName()).quantity(finalQuantity).build());
                        result.put(prescriptionSn, skuInfoVOS);
                    });
                }
            }
        });

        // 创建一个新的Map来存储结果
        Map<String, List<UnionDrugDetailVO.SkuInfoVO>> resultMap = new HashMap<>();

        result.forEach((key, value) -> {
            // 使用一个Map来跟踪每个skuCode对应的SkuInfoVO
            Map<String, UnionDrugDetailVO.SkuInfoVO> skuCodeToSkuInfo = new HashMap<>();

            for (UnionDrugDetailVO.SkuInfoVO skuInfo : value) {
                String skuCode = skuInfo.getSkuCode();
                if (skuCodeToSkuInfo.containsKey(skuCode)) {
                    // 如果已经存在，增加数量
                    UnionDrugDetailVO.SkuInfoVO existingSkuInfo = skuCodeToSkuInfo.get(skuCode);
                    existingSkuInfo.setQuantity(existingSkuInfo.getQuantity() + skuInfo.getQuantity());
                } else {
                    // 否则，添加新的SkuInfoVO
                    skuCodeToSkuInfo.put(skuCode, skuInfo);
                }
            }

            // 将处理后的数据放入结果Map中
            List<UnionDrugDetailVO.SkuInfoVO> resultList = new ArrayList<>(skuCodeToSkuInfo.values());
            resultMap.put(key, resultList);
        });
        return result;
    }

    @Override
    public List<PrescriptionEntity> selectBySnList(Collection<String> snCollection) {
        if (CollectionUtils.isEmpty(snCollection)) {
            return Collections.emptyList();
        }
        LambdaUpdateWrapper<PrescriptionEntity> lambdaUpdateWrapper = new LambdaUpdateWrapper<PrescriptionEntity>();
        lambdaUpdateWrapper.in(PrescriptionEntity::getPrescriptionSn, snCollection)
                .eq(PrescriptionEntity::getDelFlag, DelFlagEnum.NO.getValue());
        return list(lambdaUpdateWrapper);
    }

    @Override
    public PrescriptionVO queryPrescriptionDetailInfo(String prescriptionSn, Boolean querySnapshotFlag) {
        PrescriptionDraftEntity prescriptionDraftEntity = prescriptionDraftService.getLastByprescriptionSn(prescriptionSn);
        PrescriptionEntity prescriptionEntity = null;
        if (querySnapshotFlag && Objects.nonNull(prescriptionDraftEntity) && ObjectUtil.notEqual(prescriptionDraftEntity.getAuditStatus(), PrescriptionAuditStatusEnum.DOCTOR_AUDIT_PASS.getValue())) {
            //快照信息
            prescriptionEntity = BeanUtil.copyProperties(prescriptionDraftEntity, PrescriptionEntity.class);
            prescriptionSn = prescriptionDraftEntity.getBussinessSn();
        } else {
            prescriptionEntity = queryByPrescriptionSn(prescriptionSn);
        }
        if (ObjectUtil.isNull(prescriptionEntity)) {
            return null;
        }
        PrescriptionVO vo = BeanUtil.copyProperties(prescriptionEntity, PrescriptionVO.class);
        if (CollUtil.isNotEmpty(prescriptionEntity.getFrontCategoryInfo())) {
            List<Long> frontCategoryInfo = prescriptionEntity.getFrontCategoryInfo();
            ResultVO<List<FrontCategoryVO>> categoryListByIds = categoryFacade.getCategoryListByIds(frontCategoryInfo);
            List<com.drstrong.health.common.vo.FrontCategoryVO> categoryList = Optional.ofNullable(categoryListByIds)
                    .map(ResultVO::getData)
                    .orElse(Collections.emptyList())
                    .stream()
                    .map(c -> {
                        com.drstrong.health.common.vo.FrontCategoryVO frontCategoryVO = new com.drstrong.health.common.vo.FrontCategoryVO();
                        BeanUtil.copyProperties(c, frontCategoryVO);
                        return frontCategoryVO;
                    })
                    .collect(toList());
            vo.setPrescriptionCategory(categoryList);
        }
        //填充字段信息
        prescriptionValueConvert(vo);
        //处方扩展信息
        ChinesePrescriptionInfoEntity prescriptionInfo = chinesePrescriptionInfoService.queryByPrescriptionSn(prescriptionSn);
        if (ObjectUtil.isNotNull(prescriptionInfo)) {
            ChinesePrescriptionInfoVO chinesePrescriptionInfoVO = BeanUtil.copyProperties(prescriptionInfo, ChinesePrescriptionInfoVO.class);
            chinesePrescriptionInfoVO.setPrice(BigDecimalUtil.F2Y(prescriptionInfo.getPrice()));
            vo.setChinesePrescriptionInfo(chinesePrescriptionInfoVO);
        }
        //处方诊断信息
        List<PrescriptionDiagnosisEntity> diagnosisEntities = diagnosisService.queryByPrescriptionSn(prescriptionSn);
        List<PrescriptionDiagnosisVO> prescriptionDiagnosis = BeanUtil.copyToList(diagnosisEntities, PrescriptionDiagnosisVO.class);
        vo.setPrescriptionDiagnosisList(prescriptionDiagnosis);
        vo.setWesternDiagnosisList(filterDiagnosis(prescriptionDiagnosis, DiagnosisConstant.DIAGNOSIS));
        vo.setChineseDiagnosisList(filterDiagnosis(prescriptionDiagnosis, DiagnosisConstant.CHINESE_DIAGNOSIS));
        //处方药品信息
        List<PrescriptionSkuVO> skuVOList = getPrescriptionSkuVO(prescriptionSn);
        vo.setPrescriptionSkuList(skuVOList);
        if (Objects.nonNull(vo.getChinesePrescriptionInfo())) {
            if (DosageTypeEnum.DISPENSING_GRANULES.getType().equals(vo.getChinesePrescriptionInfo().getDosageType())) {
                vo.setIconInfo(aggreementDispensingGranulesIcon);
            } else if (DosageTypeEnum.PILLS.getType().equals(vo.getChinesePrescriptionInfo().getDosageType())) {
                vo.setIconInfo(aggreementPillsIcon);
            } else if (DosageTypeEnum.PULVIS.getType().equals(vo.getChinesePrescriptionInfo().getDosageType())) {
                vo.setIconInfo(aggreementPulvisIcon);
            }
        }
        vo.setSelfRecommendDoctorIds(prescriptionEntity.getSelfRecommendDoctorInfo());
        if (PrescriptionSourceTypeEnum.COOPERATION.getValue().equals(vo.getSourceType())) {
            //当审核状态首次为审核通过后，医生ID不允许再修改
            vo.setCanEditSourceUcId(Objects.isNull(queryByPrescriptionSn(prescriptionSn)));
            //科室合作标识
            vo.setRelationDoctor(CollectionUtils.isNotEmpty(vo.getSelfRecommendDoctorIds()) && !vo.getSelfRecommendDoctorIds().contains(vo.getSourceUcId()) ? 1 : 0);
        }
        return vo;
    }

    @Override
    public void updateEfficientStatusBySku(String prescriptionSn) {
        List<PrescriptionSkuDetailEntity> skuDetailList = medicineDetailService.queryByPrescriptionSn(prescriptionSn);
        if (CollUtil.isEmpty(skuDetailList)) {
            return;
        }
        Set<String> skuCodeSet = skuDetailList.stream().map(PrescriptionSkuDetailEntity::getSkuCode).collect(Collectors.toSet());
        if (existDownSku(skuCodeSet)) {
            LambdaUpdateWrapper<PrescriptionEntity> updateWrapper = buildUpdateWrapper(prescriptionSn);
            updateWrapper.set(PrescriptionEntity::getEfficientStatus, PrescriptionEfficientStatusEnum.INVALID.getValue());
            this.update(updateWrapper);
        }
    }

    /**
     * 获取协定方发货信息
     *
     * @param prescriptionSnList 协定方编码列表
     * @return
     */
    @Override
    public Map<String, AgreementDeliveryInfoVO> getAgreementDeliveryInfo(Set<String> prescriptionSnList) {
        Map<String, AgreementDeliveryInfoVO> result = Maps.newHashMap();
        if (CollectionUtils.isEmpty(prescriptionSnList)) {
            return result;
        }
        List<PrescriptionEntity> prescriptionEntityList = this.baseMapper.selectList(new LambdaQueryWrapper<PrescriptionEntity>().in(PrescriptionEntity::getPrescriptionSn, prescriptionSnList));
        Map<String, List<PrescriptionSkuDetailEntity>> prescriptionSkuDetailMap = prescriptionSkuDetailService.queryByPrescriptionSnList(prescriptionEntityList.stream().map(PrescriptionEntity::getPrescriptionSn).collect(Collectors.toList()))
                .stream().collect(Collectors.groupingBy(PrescriptionSkuDetailEntity::getPrescriptionSn));
        List<AgreementOrderReq.AgreementInfo> agreementInfoList = Lists.newArrayList();
        for (PrescriptionEntity prescriptionEntity : prescriptionEntityList) {
            if (Objects.isNull(prescriptionSkuDetailMap.get(prescriptionEntity.getPrescriptionSn()))) {
                continue;
            }
            BigDecimal quantity = prescriptionSkuDetailMap.get(prescriptionEntity.getPrescriptionSn()).stream().map(PrescriptionSkuDetailEntity::getSkuNum).reduce(BigDecimal.ZERO, BigDecimal::add);
            AgreementOrderReq.AgreementInfo agreementInfo = AgreementOrderReq.AgreementInfo.builder()
                    .prescriptionSn(prescriptionEntity.getPrescriptionSn())
                    .sourceType(prescriptionEntity.getSourceType())
                    .agreementStartMakingQuantity(BigDecimal.valueOf(Long.parseLong(aggreementStartMakingWeight)).divide(quantity, 0, RoundingMode.CEILING).intValue())
                    .build();
            agreementInfoList.add(agreementInfo);
        }
        List<AgreementSaleVO> agreementSaleVOList = adAssistantFeignClient.getAgreementSaleInfo(AgreementSaleReq.builder().prescriptionSnList(prescriptionSnList.stream().collect(Collectors.toList())).build());
        Map<String, Integer> agreementSaleVOMap = agreementSaleVOList.stream().collect(Collectors.toMap(AgreementSaleVO::getPrescriptionSn, AgreementSaleVO::getSevenDaySales));
        AgreementOrderReq agreementOrderReq = AgreementOrderReq.builder()
                .agreementInfoList(agreementInfoList)
                .build();
        Map<String, AgreementDeliveryInfoVO> agreementDeliveryInfoVOMap = orderRemoteService.getAgreementDeliveryInfo(agreementOrderReq).stream()
                .map(s -> {
                    s.setSevenDaySales(agreementSaleVOMap.getOrDefault(s.getPrescriptionSn(), 0));
                    return s;
                }).collect(Collectors.toMap(AgreementDeliveryInfoVO::getPrescriptionSn, Function.identity()));
        log.info("invoke getAgreementDeliveryInfo prescriptionSnList:{},agreementDeliveryInfoVOMap:{}", JSON.toJSONString(prescriptionSnList), JSON.toJSONString(agreementDeliveryInfoVOMap));
        return agreementDeliveryInfoVOMap;
    }

    @Override
    public Map<String, AgreementDeliveryInfoVO> getOnlyDeliveryMsg(Set<String> prescriptionSnList) {
        log.info("批量获取协定方发货信息Map, prescriptionSnList:{}", prescriptionSnList);
        Map<String, AgreementDeliveryInfoVO> result = Maps.newHashMap();
        if (CollectionUtils.isEmpty(prescriptionSnList)) {
            return result;
        }
        List<PrescriptionEntity> prescriptionEntityList = this.baseMapper.selectList(new LambdaQueryWrapper<PrescriptionEntity>().in(PrescriptionEntity::getPrescriptionSn, prescriptionSnList));
        Map<String, List<PrescriptionSkuDetailEntity>> prescriptionSkuDetailMap = prescriptionSkuDetailService.queryByPrescriptionSnList(prescriptionEntityList.stream().map(PrescriptionEntity::getPrescriptionSn).collect(Collectors.toList()))
                .stream().collect(Collectors.groupingBy(PrescriptionSkuDetailEntity::getPrescriptionSn));
        List<AgreementOrderReq.AgreementInfo> agreementInfoList = Lists.newArrayList();
        for (PrescriptionEntity prescriptionEntity : prescriptionEntityList) {
            if (Objects.isNull(prescriptionSkuDetailMap.get(prescriptionEntity.getPrescriptionSn()))) {
                continue;
            }
            BigDecimal quantity = prescriptionSkuDetailMap.get(prescriptionEntity.getPrescriptionSn()).stream().map(PrescriptionSkuDetailEntity::getSkuNum).reduce(BigDecimal.ZERO, BigDecimal::add);
            AgreementOrderReq.AgreementInfo agreementInfo = AgreementOrderReq.AgreementInfo.builder()
                    .prescriptionSn(prescriptionEntity.getPrescriptionSn())
                    .sourceType(prescriptionEntity.getSourceType())
                    .agreementStartMakingQuantity(BigDecimal.valueOf(Long.parseLong(aggreementStartMakingWeight)).divide(quantity, 0, RoundingMode.CEILING).intValue())
                    .build();
            agreementInfoList.add(agreementInfo);
        }
        AgreementOrderReq agreementOrderReq = AgreementOrderReq.builder()
                .agreementInfoList(agreementInfoList)
                .build();
        Map<String, AgreementDeliveryInfoVO> agreementDeliveryInfoVOMap = orderRemoteService.getOnlyDeliveryMsg(agreementOrderReq).stream()
                .collect(Collectors.toMap(AgreementDeliveryInfoVO::getPrescriptionSn, Function.identity()));
        return agreementDeliveryInfoVOMap;
    }

    /**
     * 根据处方编号查询协定方发货信息
     *
     * @param prescriptionSn
     * @return
     */
    @Override
    public PrescriptionDeliveryInfoVO getPrescriptionDeliveryInfoVO(String prescriptionSn, String serialNumber) {
        if (StrUtil.isEmpty(prescriptionSn) && StrUtil.isEmpty(serialNumber)) {
            return null;
        }
        PrescriptionEntity prescriptionEntity = null;
        if (StrUtil.isNotEmpty(prescriptionSn)) {
            prescriptionEntity = queryByPrescriptionSn(prescriptionSn);
        } else if (StrUtil.isNotEmpty(serialNumber)) {
            PrescriptionInstanceRelation prescriptionInstanceRelation = prescriptionInstanceRelationService.queryByInstanceSn(serialNumber);
            if (Objects.nonNull(prescriptionInstanceRelation)) {
                prescriptionEntity = queryByPrescriptionSn(prescriptionInstanceRelation.getPrescriptionSn());
                prescriptionSn = prescriptionEntity.getPrescriptionSn();
            }
        }
        if (Objects.isNull(prescriptionEntity)) {
            return null;
        }
        Map<String, List<PrescriptionSkuDetailEntity>> prescriptionSkuDetailMap = prescriptionSkuDetailService.queryByPrescriptionSnList(Lists.newArrayList(prescriptionEntity.getPrescriptionSn()))
                .stream().collect(Collectors.groupingBy(PrescriptionSkuDetailEntity::getPrescriptionSn));
        BigDecimal quantity = prescriptionSkuDetailMap.get(prescriptionEntity.getPrescriptionSn()).stream().map(PrescriptionSkuDetailEntity::getSkuNum).reduce(BigDecimal.ZERO, BigDecimal::add);
        List<AgreementOrderReq.AgreementInfo> agreementInfoList = Lists.newArrayList();
        AgreementOrderReq.AgreementInfo agreementInfo = AgreementOrderReq.AgreementInfo.builder()
                .prescriptionSn(prescriptionEntity.getPrescriptionSn())
                .sourceType(prescriptionEntity.getSourceType())
                .agreementStartMakingQuantity(BigDecimal.valueOf(Long.parseLong(aggreementStartMakingWeight)).divide(quantity, 0, RoundingMode.CEILING).intValue())
                .build();
        agreementInfoList.add(agreementInfo);
        AgreementOrderReq agreementOrderReq = AgreementOrderReq.builder()
                .agreementInfoList(agreementInfoList)
                .build();
        PrescriptionDeliveryInfoVO prescriptionDeliveryInfoVO = PrescriptionDeliveryInfoVO.builder()
                .sourceType(prescriptionEntity.getSourceType())
                .build();
        Map<String, AgreementDeliveryInfoVO> agreementDeliveryInfoVOMap = orderRemoteService.getAgreementDeliveryInfo(agreementOrderReq).stream().collect(Collectors.toMap(AgreementDeliveryInfoVO::getPrescriptionSn, Function.identity()));
        if (CollectionUtil.isNotEmpty(agreementDeliveryInfoVOMap)) {
            AgreementDeliveryInfoVO agreementDeliveryInfoVO = agreementDeliveryInfoVOMap.get(prescriptionSn);
            if (Objects.nonNull(agreementDeliveryInfoVO)) {
                prescriptionDeliveryInfoVO.setDeliveryPromptMessage(agreementDeliveryInfoVO.getDeliveryMsg());
                prescriptionDeliveryInfoVO.setThisBatchOrderCountInfo(agreementDeliveryInfoVO.getThisBatchOrderCount());
                prescriptionDeliveryInfoVO.setAgreementStartMakingQuantity(agreementDeliveryInfoVO.getAgreementStartMakingQuantity());
            }
        }
        return prescriptionDeliveryInfoVO;
    }

    /**
     * 获取协定方的成分信息
     *
     * @param prescriptionSn
     * @return
     */
    @Override
    public List<AgreementIngredientInfoVO> getAgreementIngredientInfo(String prescriptionSn) {

        try {
            Long userId = UserUtil.getUserId();
        } catch (Exception e) {
            log.warn("getAgreementIngredientInfo未获取到请求头信息, prescriptionSn:{}", prescriptionSn);
            return Collections.emptyList();
        }

        if (StrUtil.isEmpty(prescriptionSn)) {
            return null;
        }
        PrescriptionEntity prescriptionEntity = queryByPrescriptionSn(prescriptionSn);
        List<PrescriptionSkuDetailEntity> skuDetailEntityList = prescriptionSkuDetailService.queryByPrescriptionSn(prescriptionEntity.getPrescriptionSn());
        List<PrescriptionSkuDetailEntity> visibleSkuDetailList = skuDetailEntityList.stream().filter(s -> s.getVisibleFlag() == 1).sorted(Comparator.comparing(PrescriptionSkuDetailEntity::getId)).collect(Collectors.toList());
        if (prescriptionEntity.getSourceType().equals(PrescriptionSourceTypeEnum.PLATFORM.getValue())) {
            //平台协定方
            if (ObjectUtil.isNotNull(prescriptionEntity.getVisibleRole()) && prescriptionEntity.getVisibleRole().contains(UserUtil.getRole().longValue()) && CollectionUtils.isNotEmpty(visibleSkuDetailList)) {
                return visibleSkuDetailList.stream().map(s -> AgreementIngredientInfoVO.builder().medicineName(s.getSkuName()).medicineNum(null).build()).collect(Collectors.toList());
            }
        } else if (prescriptionEntity.getSourceType().equals(PrescriptionSourceTypeEnum.COOPERATION.getValue())) {
            if (prescriptionEntity.getSourceUcId().equals(UserUtil.getUserId()) && AccountTypeEnum.isDoctor(UserUtil.getRole())) {
                if (prescriptionEntity.getOneselfVisibleFlag() == 1) {
                    //本人(药材+克数)
                    return skuDetailEntityList.stream().map(s -> AgreementIngredientInfoVO.builder().medicineName(s.getSkuName()).medicineNum(s.getSkuNum().intValue()).build()).collect(Collectors.toList());
                }
            } else if (ObjectUtil.isNotNull(prescriptionEntity.getVisibleRole()) && prescriptionEntity.getVisibleRole().contains(UserUtil.getRole().longValue()) && CollectionUtils.isNotEmpty(visibleSkuDetailList)) {
                return visibleSkuDetailList.stream().map(s -> AgreementIngredientInfoVO.builder().medicineName(s.getSkuName()).medicineNum(null).build()).collect(Collectors.toList());
            }
        }
        return null;
    }

    @Override
    public Map<String, List<AgreementIngredientInfoVO>> getAgreementIngredientInfoByMap(List<String> prescriptionSnList, Long ucDoctorId, Integer currentRoleId) {
        log.info("批量获取协定方成分信息Map, prescriptionSnList:{}", prescriptionSnList);
        Map<String, List<AgreementIngredientInfoVO>> map = new HashMap<>();
        try {
            if (ObjectUtil.isNull(ucDoctorId) || ObjectUtil.isNull(currentRoleId)) {
                ucDoctorId = UserUtil.getUserId();
                currentRoleId = UserUtil.getRole();
            }
        } catch (Exception e) {
            log.warn("getAgreementIngredientInfo未获取到请求头信息, prescriptionSnList:{}", prescriptionSnList);
            return Maps.newHashMap();
        }

        if (CollectionUtil.isEmpty(prescriptionSnList)) {
            return map;
        }

        List<PrescriptionEntity> prescriptionEntities = queryByPrescriptionSnList(prescriptionSnList);
        Map<String, List<PrescriptionSkuDetailEntity>> prescriptionSkuDetailByMap = prescriptionSkuDetailService.queryByPrescriptionSnByMap(prescriptionSnList);
        for (PrescriptionEntity prescriptionEntity : prescriptionEntities) {
            List<PrescriptionSkuDetailEntity> skuDetailEntityList = prescriptionSkuDetailByMap.get(prescriptionEntity.getPrescriptionSn());
            List<PrescriptionSkuDetailEntity> visibleSkuDetailList = skuDetailEntityList.stream().filter(s -> s.getVisibleFlag() == 1).sorted(Comparator.comparing(PrescriptionSkuDetailEntity::getId)).collect(Collectors.toList());
            if (prescriptionEntity.getSourceType().equals(PrescriptionSourceTypeEnum.PLATFORM.getValue())) {
                //平台协定方
                if (ObjectUtil.isNotNull(prescriptionEntity.getVisibleRole()) && prescriptionEntity.getVisibleRole().contains(currentRoleId.longValue()) && CollectionUtils.isNotEmpty(visibleSkuDetailList)) {
                    map.put(prescriptionEntity.getPrescriptionSn(), visibleSkuDetailList.stream().map(s -> AgreementIngredientInfoVO.builder().medicineName(s.getSkuName()).medicineNum(null).build()).collect(Collectors.toList()));
                }
            } else if (prescriptionEntity.getSourceType().equals(PrescriptionSourceTypeEnum.COOPERATION.getValue())) {
                if (prescriptionEntity.getSourceUcId().equals(ucDoctorId) && AccountTypeEnum.isDoctor(currentRoleId)) {
                    if (prescriptionEntity.getOneselfVisibleFlag() == 1) {
                        //本人(药材+克数)
                        map.put(prescriptionEntity.getPrescriptionSn(), skuDetailEntityList.stream().map(s -> AgreementIngredientInfoVO.builder().medicineName(s.getSkuName()).medicineNum(s.getSkuNum().intValue()).build()).collect(Collectors.toList()));
                    }
                } else if (ObjectUtil.isNotNull(prescriptionEntity.getVisibleRole()) && prescriptionEntity.getVisibleRole().contains(currentRoleId.longValue()) && CollectionUtils.isNotEmpty(visibleSkuDetailList)) {
                    map.put(prescriptionEntity.getPrescriptionSn(), visibleSkuDetailList.stream().map(s -> AgreementIngredientInfoVO.builder().medicineName(s.getSkuName()).medicineNum(null).build()).collect(Collectors.toList()));
                }
            }
        }
        return map;
    }

    public List<PrescriptionEntity> queryByPrescriptionSnList(List<String> prescriptionSnList) {
        if (CollectionUtil.isEmpty(prescriptionSnList)) {
            return null;
        }
        LambdaQueryWrapper<PrescriptionEntity> queryWrapper = Wrappers.<PrescriptionEntity>lambdaQuery()
                .eq(PrescriptionEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .in(PrescriptionEntity::getPrescriptionSn, prescriptionSnList);
        return this.list(queryWrapper);
    }

    /**
     * todo 后期待优化
     *
     * @param request
     * @return
     */
    @Override
    public List<PrescriptionSimpleVO> queryProtocolPrescriptionList(QueryPrescriptionRequest request) {
        Long ucUserId = UserUtil.getUserId();
        if (AccountTypeEnum.DOCTOR.getValue().equals(UserUtil.getRole())) {
            DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(ucUserId);
            request.setAgencyId(doctorVO.getAgencyId());
            request.setSourceUcId(ucUserId);
        }
        request.setPrescriptionType(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue());
        request.setPrescriptionBusinessType(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue());
        List<PrescriptionSimpleVO> records = this.baseMapper.queryProtocolPrescriptionList(request);
        List<PrescriptionSimpleVO> result = Lists.newArrayList();
        if (CollUtil.isEmpty(records)) {
            return Lists.newArrayList();
        }
        Set<String> prescriptionSnList = records.stream().map(PrescriptionSimpleVO::getPrescriptionSn).collect(Collectors.toSet());
        Map<String, PrescriptionEffectivenessDTO> effectivenessMap = getEffectivenessMap(prescriptionSnList);
        //协定方发货信息
        Map<String, AgreementDeliveryInfoVO> agreementDeliveryInfoMap = this.getAgreementDeliveryInfo(prescriptionSnList);
        return records.stream().map(r -> {
            //协定方用法用量兼容中药用法用量字段
            UsageDosageVO usageDosage = r.getUsageDosage();
            ChineseUsageDosageVO chineseUsageDosageVO = BeanUtil.copyProperties(usageDosage, ChineseUsageDosageVO.class);
            chineseUsageDosageVO.setTakeMode(usageDosage.getUsageMethod());
            chineseUsageDosageVO.setTakeTime(usageDosage.getUsageTime());
            chineseUsageDosageVO.setUsageDosage(JSON.toJSONString(usageDosage));
            r.setChineseUsageDosage(chineseUsageDosageVO);
            if (ObjectUtil.isNotNull(r.getPrice())) {
                r.setPrice(BigDecimalUtil.F2Y(r.getPrice()));
            }
            //有效率赋值
            PrescriptionEffectivenessDTO effectivenessDTO = effectivenessMap.get(r.getPrescriptionSn());
            if (ObjectUtil.isNull(effectivenessDTO)) {
                r.setEffectiveRate("");
                r.setEffectiveRateFlag(false);
            } else {
                r.setEffectiveRate(effectivenessDTO.getEffectiveRate());
                r.setEffectiveRateFlag(effectivenessDTO.isEffectiveRateFlag());
            }
            if (ObjectUtil.equals(r.getSourceType(), PrescriptionSourceTypeEnum.COOPERATION.getValue())) {
                r.setOwner(ObjectUtil.equals(ucUserId, r.getSourceUcId()) ? 1 : 0);
            }
            r.setDosageTypeStr(DosageTypeEnum.getNameByType(r.getDosageType()));
            r.setFrequency(Optional.ofNullable(r.getBaseFrequencyNum()).orElse(0) + Optional.ofNullable(r.getFrequency()).orElse(0));
            AgreementDeliveryInfoVO agreementDeliveryInfoVO = agreementDeliveryInfoMap.get(r.getPrescriptionSn());
            if (Objects.nonNull(agreementDeliveryInfoVO)) {
                r.setDeliveryPromptMessage(agreementDeliveryInfoVO.getDeliveryMsg());
                r.setAgreementStartMakingQuantity(agreementDeliveryInfoVO.getAgreementStartMakingQuantity());
                r.setThisBatchOrderCountInfo(agreementDeliveryInfoVO.getThisBatchOrderCount());
            }
            if (r.getOwner() == 0 && CollectionUtil.isNotEmpty(r.getSelfRecommendDoctorUcId()) && r.getSelfRecommendDoctorUcId().contains(ucUserId.intValue())) {
                //标记为科室协定方
                r.setRelationDoctor(1);
            }
            return r;
        }).collect(Collectors.toList());
    }


    @Override
    public List<PrescriptionVO> doctorPrescriptionList(long ucDoctorId) {
        List<PrescriptionVO> result = new ArrayList<>();
        List<String> prescriptionSnList = baseMapper.queryBySourceTypeAndSourceUcId(PrescriptionSourceTypeEnum.COOPERATION.getValue(), ucDoctorId);
        prescriptionSnList.forEach(prescriptionSn -> {
            PrescriptionVO vo = this.queryPrescriptionDetailInfo(prescriptionSn, Boolean.FALSE);
            vo.setPrescriptionSkuList(Collections.emptyList());
            result.add(vo);
        });
        return result;
    }

    @Override
    public DaPrescriptionDetailVO doctorPrescriptionDetail(long ucDoctorId) {
        DaPrescriptionDetailVO daPrescriptionDetailVO = new DaPrescriptionDetailVO();
        List<String> prescriptionSnList = baseMapper.queryBySourceTypeAndSourceUcId(PrescriptionSourceTypeEnum.COOPERATION.getValue(), ucDoctorId);
        daPrescriptionDetailVO.setPrescriptionNumber(prescriptionSnList.size());
        return daPrescriptionDetailVO;
    }

    /**
     * 【医生端】协定方列表分页查询接口
     *
     * @param request
     * @return
     */
    @Override
    public PageResult<QueryPagePrescriptionVO> pageQuery(QueryPrescriptionReq request) {
        log.info("invoke pageQuery param:{}", JSONObject.toJSONString(request));
        DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(request.getUcDoctorId());
        request.setAgencyId(doctorVO.getAgencyId());
        List<Integer> sortConfig = Lists.newArrayList(pageQueryPrescriptionSortConfig.split(StrUtil.COMMA)).stream().map(Integer::valueOf).collect(toList());
        PageResult<QueryPagePrescriptionVO> pageResult = new PageResult<>(Lists.newArrayList(), (int) 0L, request.getPageSize(), request.getPageNo());
        if (CollectionUtil.isEmpty(sortConfig)) {
            return pageResult;
        }
        // 合作协定方白名单,任何医生都可以展示
        request.setCooperationXdfSnWhitelist(recommendCommonConfig.getCooperationXdfSnWhitelist());
        List<QueryPagePrescriptionVO> records = this.baseMapper.queryPrescription(request);
        if (CollectionUtil.isEmpty(records)) {
            return pageResult;
        }
        //协定方发货信息
        Set<String> prescriptionSnList = records.stream().map(QueryPagePrescriptionVO::getPrescriptionSn).collect(Collectors.toSet());
        //有效率
        Map<String, PrescriptionEffectivenessDTO> effectivenessMap = getEffectivenessMap(prescriptionSnList);
        Map<String, AgreementDeliveryInfoVO> agreementDeliveryInfoMap = this.getAgreementDeliveryInfo(prescriptionSnList);
        for (QueryPagePrescriptionVO record : records) {
            if (ObjectUtil.equals(PrescriptionSourceTypeEnum.COOPERATION.getValue(), record.getSourceType()) && ObjectUtil.equals(request.getUcDoctorId(), record.getSourceUcId())) {
                //自研
                record.setPrescriptionBusinessType(RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_SELF_COOPERATION.getType());
            } else if (ObjectUtil.equals(PrescriptionSourceTypeEnum.COOPERATION.getValue(), record.getSourceType()) && record.getSelfRecommendDoctorUcId().contains(request.getUcDoctorId().intValue())) {
                //科室
                record.setPrescriptionBusinessType(RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_DEPARTMENT_COOPERATION.getType());
            } else if (ObjectUtil.equals(PrescriptionSourceTypeEnum.PLATFORM.getValue(), record.getSourceType())) {
                //平台
                record.setPrescriptionBusinessType(RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_PLATFORM.getType());
            } else if (ObjectUtil.equals(PrescriptionSourceTypeEnum.COOPERATION.getValue(), record.getSourceType()) && recommendCommonConfig.checkContainXdfSn(record.getPrescriptionSn())) {
                // 全局可见的合作协定方，业务上没有具体的定义，只是一个额外的配置项
                record.setPrescriptionBusinessType(-1);
            }
            record.setPrice(BigDecimalUtil.F2Y(record.getPrice()));
            record.setDosageTypeStr(DosageTypeEnum.getNameByType(record.getDosageType()));
            record.setFrequency(Optional.ofNullable(record.getBaseFrequencyNum()).orElse(0) + Optional.ofNullable(record.getFrequency()).orElse(0));
            AgreementDeliveryInfoVO agreementDeliveryInfoVO = agreementDeliveryInfoMap.get(record.getPrescriptionSn());
            if (Objects.nonNull(record.getUsageDosage())) {
                record.setMedicalCycle(String.format("%s%s", record.getUsageDosage().getCycle().intValue(), record.getUsageDosage().getCycleUnit()));
            }
            if (Objects.nonNull(agreementDeliveryInfoVO)) {
                record.setDeliveryPromptMessage(agreementDeliveryInfoVO.getDeliveryMsg());
                record.setAgreementStartMakingQuantity(agreementDeliveryInfoVO.getAgreementStartMakingQuantity());
                record.setThisBatchOrderCountInfo(agreementDeliveryInfoVO.getThisBatchOrderCount());
            }
            PrescriptionEffectivenessDTO effectivenessDTO = effectivenessMap.get(record.getPrescriptionSn());
            record.setEffectiveRate(Objects.nonNull(effectivenessDTO) ? effectivenessDTO.getEffectiveRate() : CharSequenceUtil.EMPTY);
            record.setEffectiveRateFlag(Objects.nonNull(effectivenessDTO) ? effectivenessDTO.isEffectiveRateFlag() : Boolean.FALSE);

            UsageDosageVO usageDosage = record.getUsageDosage();
            ChineseUsageDosageVO chineseUsageDosageVO = BeanUtil.copyProperties(usageDosage, ChineseUsageDosageVO.class);
            chineseUsageDosageVO.setTakeMode(usageDosage.getUsageMethod());
            chineseUsageDosageVO.setTakeTime(usageDosage.getUsageTime());
            chineseUsageDosageVO.setUsageDosage(JSON.toJSONString(usageDosage));
            record.setChineseUsageDosage(chineseUsageDosageVO);
        }
        //常用药打标
        Map<String, Boolean> map = doctorFacadePlus.getMedicationAddedBoolNewByDoctor(doctorVO.getId());
        records.forEach(p -> {
            p.setBoxTag((null != map.get(p.getPrescriptionSn()) && map.get(p.getPrescriptionSn())) ? 1 : 0);
        });
        //自定义排序
        List<QueryPagePrescriptionVO> prescriptionVOS = sortQueryPagePrescriptionVOList(sortConfig, records);
        // 手动分页返回
        Page<QueryPagePrescriptionVO> page = PageUtil.newPage(prescriptionVOS, request);
        return new PageResult<>(page.getRecords(), (int) page.getTotal(), (int) page.getSize(), (int) page.getCurrent());
    }

    /**
     * 聚合搜索查询协定方
     *
     * @param request
     * @return
     */
    @Override
    public PageResult<QueryPagePrescriptionVO> pageQueryV2(QueryPrescriptionReq request) {
        log.info("invoke pageQueryV2 param:{}", JSONObject.toJSONString(request));
        DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(request.getUcDoctorId());
        request.setUcDoctorId(doctorVO.getUcUserId());
        request.setAgencyId(doctorVO.getAgencyId());
        List<Integer> sortConfig = Lists.newArrayList(pageQueryPrescriptionSortConfig.split(StrUtil.COMMA)).stream().map(Integer::valueOf).collect(toList());
        PageResult<QueryPagePrescriptionVO> pageResult = new PageResult<>(Lists.newArrayList(), (int) 0L, request.getPageSize(), request.getPageNo());
        if (CollectionUtil.isEmpty(sortConfig)) {
            return pageResult;
        }
        // 合作协定方白名单,任何医生都可以展示
        request.setCooperationXdfSnWhitelist(recommendCommonConfig.getCooperationXdfSnWhitelist());
        List<QueryPagePrescriptionVO> records = this.baseMapper.queryPrescriptionV2(request);
        if (CollectionUtil.isEmpty(records)) {
            return pageResult;
        }
        //协定方发货信息
        Set<String> prescriptionSnList = records.stream().map(QueryPagePrescriptionVO::getPrescriptionSn).collect(Collectors.toSet());
        //有效率
        Map<String, PrescriptionEffectivenessDTO> effectivenessMap = getEffectivenessMap(prescriptionSnList);
        Map<String, AgreementDeliveryInfoVO> agreementDeliveryInfoMap = this.getAgreementDeliveryInfo(prescriptionSnList);
        for (QueryPagePrescriptionVO record : records) {
            if (ObjectUtil.equals(PrescriptionSourceTypeEnum.COOPERATION.getValue(), record.getSourceType()) && ObjectUtil.equals(request.getUcDoctorId(), record.getSourceUcId())) {
                //自研
                record.setPrescriptionBusinessType(RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_SELF_COOPERATION.getType());
            } else if (ObjectUtil.equals(PrescriptionSourceTypeEnum.COOPERATION.getValue(), record.getSourceType()) && record.getSelfRecommendDoctorUcId().contains(request.getUcDoctorId().intValue())) {
                //科室
                record.setPrescriptionBusinessType(RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_DEPARTMENT_COOPERATION.getType());
            } else if (ObjectUtil.equals(PrescriptionSourceTypeEnum.PLATFORM.getValue(), record.getSourceType())) {
                //平台
                record.setPrescriptionBusinessType(RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_PLATFORM.getType());
            } else if (ObjectUtil.equals(PrescriptionSourceTypeEnum.COOPERATION.getValue(), record.getSourceType()) && recommendCommonConfig.checkContainXdfSn(record.getPrescriptionSn())) {
                // 全局可见的合作协定方，业务上没有具体的定义，只是一个额外的配置项
                record.setPrescriptionBusinessType(-1);
            }
            record.setPrice(BigDecimalUtil.F2Y(record.getPrice()));
            record.setDosageTypeStr(DosageTypeEnum.getNameByType(record.getDosageType()));
            record.setFrequency(Optional.ofNullable(record.getBaseFrequencyNum()).orElse(0) + Optional.ofNullable(record.getFrequency()).orElse(0));
            AgreementDeliveryInfoVO agreementDeliveryInfoVO = agreementDeliveryInfoMap.get(record.getPrescriptionSn());
            if (Objects.nonNull(record.getUsageDosage())) {
                record.setMedicalCycle(String.format("%s%s", record.getUsageDosage().getCycle().intValue(), record.getUsageDosage().getCycleUnit()));
            }
            if (Objects.nonNull(agreementDeliveryInfoVO)) {
                record.setDeliveryPromptMessage(agreementDeliveryInfoVO.getDeliveryMsg());
                record.setAgreementStartMakingQuantity(agreementDeliveryInfoVO.getAgreementStartMakingQuantity());
                record.setThisBatchOrderCountInfo(agreementDeliveryInfoVO.getThisBatchOrderCount());
            }
            PrescriptionEffectivenessDTO effectivenessDTO = effectivenessMap.get(record.getPrescriptionSn());
            record.setEffectiveRate(Objects.nonNull(effectivenessDTO) ? effectivenessDTO.getEffectiveRate() : CharSequenceUtil.EMPTY);
            record.setEffectiveRateFlag(Objects.nonNull(effectivenessDTO) ? effectivenessDTO.isEffectiveRateFlag() : Boolean.FALSE);

            UsageDosageVO usageDosage = record.getUsageDosage();
            ChineseUsageDosageVO chineseUsageDosageVO = BeanUtil.copyProperties(usageDosage, ChineseUsageDosageVO.class);
            chineseUsageDosageVO.setTakeMode(usageDosage.getUsageMethod());
            chineseUsageDosageVO.setTakeTime(usageDosage.getUsageTime());
            chineseUsageDosageVO.setUsageDosage(JSON.toJSONString(usageDosage));
            record.setChineseUsageDosage(chineseUsageDosageVO);
        }
        //自定义排序
        List<QueryPagePrescriptionVO> prescriptionVOS = sortQueryPagePrescriptionVOList(sortConfig, records);
        // 手动分页返回
        Page<QueryPagePrescriptionVO> page = PageUtil.newPage(prescriptionVOS, request);
        return new PageResult<>(page.getRecords(), (int) page.getTotal(), (int) page.getSize(), (int) page.getCurrent());
    }

    @Override
    public PageResult<QueryPagePrescriptionVO> simpleAggPageQuery(QueryPrescriptionReq request) {
        log.info("invoke simpleAggPageQuery param:{}", JSONObject.toJSONString(request));
        List<Integer> sortConfig = Lists.newArrayList(pageQueryPrescriptionSortConfig.split(StrUtil.COMMA)).stream().map(Integer::valueOf).collect(toList());
        PageResult<QueryPagePrescriptionVO> pageResult = new PageResult<>(Lists.newArrayList(), (int) 0L, request.getPageSize(), request.getPageNo());
        if (CollectionUtil.isEmpty(sortConfig)) {
            return pageResult;
        }
        List<QueryPagePrescriptionVO> records = this.baseMapper.simpleQueryPrescription(request);
        if (CollectionUtil.isEmpty(records)) {
            return pageResult;
        }
        for (QueryPagePrescriptionVO record : records) {
//            if (ObjectUtil.equals(PrescriptionSourceTypeEnum.COOPERATION.getValue(), record.getSourceType()) && ObjectUtil.equals(request.getUcDoctorId(), record.getSourceUcId())) {
//                //自研
//                record.setPrescriptionBusinessType(RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_SELF_COOPERATION.getType());
//            } else if (ObjectUtil.equals(PrescriptionSourceTypeEnum.COOPERATION.getValue(), record.getSourceType()) && record.getSelfRecommendDoctorUcId().contains(request.getUcDoctorId().intValue())) {
//                //科室
//                record.setPrescriptionBusinessType(RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_DEPARTMENT_COOPERATION.getType());
//            } else if (ObjectUtil.equals(PrescriptionSourceTypeEnum.PLATFORM.getValue(), record.getSourceType())) {
//                //平台
//                record.setPrescriptionBusinessType(RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_PLATFORM.getType());
//            }
            record.setPrice(BigDecimalUtil.F2Y(record.getPrice()));
            record.setDosageTypeStr(DosageTypeEnum.getNameByType(record.getDosageType()));
            record.setFrequency(Optional.ofNullable(record.getBaseFrequencyNum()).orElse(0) + Optional.ofNullable(record.getFrequency()).orElse(0));
            if (Objects.nonNull(record.getUsageDosage())) {
                record.setMedicalCycle(String.format("%s%s", record.getUsageDosage().getCycle().intValue(), record.getUsageDosage().getCycleUnit()));
            }

            UsageDosageVO usageDosage = record.getUsageDosage();
            if (usageDosage != null) {
                ChineseUsageDosageVO chineseUsageDosageVO = BeanUtil.copyProperties(usageDosage, ChineseUsageDosageVO.class);
                chineseUsageDosageVO.setTakeMode(usageDosage.getUsageMethod());
                chineseUsageDosageVO.setTakeTime(usageDosage.getUsageTime());
                chineseUsageDosageVO.setUsageDosage(JSON.toJSONString(usageDosage));
                record.setChineseUsageDosage(chineseUsageDosageVO);
            }
        }
        //自定义排序
//        List<QueryPagePrescriptionVO> prescriptionVOS = sortQueryPagePrescriptionVOList(sortConfig, records);
        Page<QueryPagePrescriptionVO> page = PageUtil.newPage(records, request);
        return new PageResult<>(page.getRecords(), (int) page.getTotal(), (int) page.getSize(), (int) page.getCurrent());
    }

    /**
     * 通过查询prescription表，获取到对应的信息
     *
     * @param queryHabitualMedicationReq skuCodeList 这里指代协定方编码，也就是 prescriptioin_sn
     *                                   agencyId
     *                                   keyStr
     * @return
     */
    @Override
    public List<ProtocolPrescriptionVO> queryAgreementForHabitualMedication(QueryHabitualMedicationReq queryHabitualMedicationReq) {
        List<ProtocolPrescriptionVO> protocolPrescriptionVOList = this.selectListBySnLikeKey(queryHabitualMedicationReq.getSkuCodeList(), queryHabitualMedicationReq.getAgencyId(), queryHabitualMedicationReq.getKeyStr());
        if (CollectionUtil.isEmpty(protocolPrescriptionVOList)) {
            return Collections.emptyList();
        }
        //协定方发货信息
        Set<String> prescriptionSnList = protocolPrescriptionVOList.stream().map(ProtocolPrescriptionVO::getPrescriptionSn).collect(Collectors.toSet());
        //有效率
        Map<String, PrescriptionEffectivenessDTO> effectivenessMap = getEffectivenessMap(prescriptionSnList);
        Map<String, AgreementDeliveryInfoVO> agreementDeliveryInfoMap = this.getAgreementDeliveryInfo(prescriptionSnList);
        for (ProtocolPrescriptionVO protocolPrescriptionVO : protocolPrescriptionVOList) {
            if (ObjectUtil.equals(PrescriptionSourceTypeEnum.COOPERATION.getValue(), protocolPrescriptionVO.getSourceType()) && ObjectUtil.equals(queryHabitualMedicationReq.getUcDoctorId(), protocolPrescriptionVO.getSourceUcId())) {
                //自研
                protocolPrescriptionVO.setPrescriptionBusinessType(RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_SELF_COOPERATION.getType());
            } else if (ObjectUtil.equals(PrescriptionSourceTypeEnum.COOPERATION.getValue(), protocolPrescriptionVO.getSourceType()) && Objects.nonNull(queryHabitualMedicationReq.getUcDoctorId()) && protocolPrescriptionVO.getSelfRecommendDoctorUcId().contains(queryHabitualMedicationReq.getUcDoctorId().intValue())) {
                //科室
                protocolPrescriptionVO.setPrescriptionBusinessType(RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_DEPARTMENT_COOPERATION.getType());
            } else if (ObjectUtil.equals(PrescriptionSourceTypeEnum.PLATFORM.getValue(), protocolPrescriptionVO.getSourceType())) {
                //平台
                protocolPrescriptionVO.setPrescriptionBusinessType(RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_PLATFORM.getType());
            } else if (ObjectUtil.equals(PrescriptionSourceTypeEnum.COOPERATION.getValue(), protocolPrescriptionVO.getSourceType()) && recommendCommonConfig.checkContainXdfSn(protocolPrescriptionVO.getPrescriptionSn())) {
                // 全局可见的合作协定方，业务上没有具体的定义，只是一个额外的配置项，展示的时候要按照平台展示
                protocolPrescriptionVO.setPrescriptionBusinessType(RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_PLATFORM.getType());
            }
            protocolPrescriptionVO.setPrice(BigDecimalUtil.F2Y(protocolPrescriptionVO.getPrice()));
            protocolPrescriptionVO.setDosageTypeStr(DosageTypeEnum.getNameByType(protocolPrescriptionVO.getDosageType()));
            protocolPrescriptionVO.setFrequency(Optional.ofNullable(protocolPrescriptionVO.getBaseFrequencyNum()).orElse(0) + Optional.ofNullable(protocolPrescriptionVO.getFrequency()).orElse(0));
            AgreementDeliveryInfoVO agreementDeliveryInfoVO = agreementDeliveryInfoMap.get(protocolPrescriptionVO.getPrescriptionSn());
            if (Objects.nonNull(protocolPrescriptionVO.getUsageDosage())) {
                protocolPrescriptionVO.setMedicalCycle(String.format("%s%s", protocolPrescriptionVO.getUsageDosage().getCycle().intValue(), protocolPrescriptionVO.getUsageDosage().getCycleUnit()));
            }
            if (Objects.nonNull(agreementDeliveryInfoVO)) {
                protocolPrescriptionVO.setDeliveryPromptMessage(agreementDeliveryInfoVO.getDeliveryMsg());
                protocolPrescriptionVO.setAgreementStartMakingQuantity(agreementDeliveryInfoVO.getAgreementStartMakingQuantity());
                protocolPrescriptionVO.setThisBatchOrderCountInfo(agreementDeliveryInfoVO.getThisBatchOrderCount());
            }
            PrescriptionEffectivenessDTO effectivenessDTO = effectivenessMap.get(protocolPrescriptionVO.getPrescriptionSn());
            protocolPrescriptionVO.setEffectiveRate(Objects.nonNull(effectivenessDTO) ? effectivenessDTO.getEffectiveRate() : CharSequenceUtil.EMPTY);
            protocolPrescriptionVO.setEffectiveRateFlag(Objects.nonNull(effectivenessDTO) ? effectivenessDTO.isEffectiveRateFlag() : Boolean.FALSE);

            UsageDosageVO usageDosage = protocolPrescriptionVO.getUsageDosage();
            ChineseUsageDosageVO chineseUsageDosageVO = BeanUtil.copyProperties(usageDosage, ChineseUsageDosageVO.class);
            chineseUsageDosageVO.setTakeMode(usageDosage.getUsageMethod());
            chineseUsageDosageVO.setTakeTime(usageDosage.getUsageTime());
            chineseUsageDosageVO.setUsageDosage(JSON.toJSONString(usageDosage));
            protocolPrescriptionVO.setChineseUsageDosage(chineseUsageDosageVO);
        }
        return protocolPrescriptionVOList;
    }

    /**
     * 根据协定方编码、关键字key进行搜索协定方
     *
     * @param skuCodeList
     * @param agencyId
     * @param keyStr
     * @return
     */
    @Override
    public List<ProtocolPrescriptionVO> selectListBySnLikeKey(List<String> skuCodeList, Integer agencyId, String keyStr) {
        if (CollectionUtils.isEmpty(skuCodeList) || ObjectUtil.isEmpty(agencyId)) {
            log.info("协定方查询请求参数有误selectListBySnLikeKey, skuCodeList:{}, agencyId:{}, keyStr:{}", skuCodeList, agencyId, keyStr);
            return Collections.emptyList();
        }
        return this.baseMapper.selectListBySnLikeKey(skuCodeList, agencyId, keyStr);
    }

    @Override
    public Boolean isExistBySn(String prescriptionSn) {
        LambdaQueryWrapper<PrescriptionEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PrescriptionEntity::getPrescriptionSn, prescriptionSn);
        wrapper.eq(PrescriptionEntity::getDelFlag, DelFlagEnum.NO.getValue());
        List<PrescriptionEntity> list = this.list(wrapper);
        return !CollectionUtil.isEmpty(list);
    }

    private List<QueryPagePrescriptionVO> sortQueryPagePrescriptionVOList(List<Integer> sortConfigList, List<QueryPagePrescriptionVO> queryPagePrescriptionVOS) {
        Map<Integer, List<QueryPagePrescriptionVO>> prescriptionMap = queryPagePrescriptionVOS.stream().collect(groupingBy(QueryPagePrescriptionVO::getPrescriptionBusinessType));
        List<QueryPagePrescriptionVO> result = Lists.newArrayList();
        for (Integer sortType : sortConfigList) {
            List<QueryPagePrescriptionVO> prescriptionVOS = prescriptionMap.get(sortType);
            if (CollectionUtil.isEmpty(prescriptionVOS)) {
                continue;
            }
            result.addAll(prescriptionVOS.stream().sorted(Comparator.comparing(QueryPagePrescriptionVO::getSuggestWeight).reversed().thenComparing(Comparator.comparing(QueryPagePrescriptionVO::getCreateTime).reversed())).collect(toList()));
        }
        if (!prescriptionMap.containsKey(-1) || CollectionUtil.isEmpty(prescriptionMap.get(-1))) {
            return result;
        }
        // 拼接特殊处理的合作协定方,协定方业务类型设置为13，仅在展示上按照平台协定方处理
        List<QueryPagePrescriptionVO> cooperationXdfSnWhitelist = prescriptionMap.get(-1).stream()
                .peek(queryPagePrescriptionVO -> queryPagePrescriptionVO.setPrescriptionBusinessType(RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_PLATFORM.getType()))
                .sorted(Comparator.comparing(QueryPagePrescriptionVO::getSuggestWeight).reversed().thenComparing(Comparator.comparing(QueryPagePrescriptionVO::getCreateTime).reversed())).collect(toList());
        result.addAll(cooperationXdfSnWhitelist);
        return result;
    }

    @Override
    public PageResult<PrescriptionSimpleVO> queryProtocolPrescriptionPage(QueryPrescriptionRequest request) {
        Long ucUserId = UserUtil.getUserId();
        Integer role = UserUtil.getRole();
        if (AccountTypeEnum.DOCTOR.getValue().equals(role)) {
            DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(ucUserId);
            request.setAgencyId(doctorVO.getAgencyId());
            request.setSourceUcId(ucUserId);
        }
        log.info("医生端协定方分页列表请求参数param:{}", JSONObject.toJSONString(request));
        request.setPrescriptionType(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue());
        request.setPrescriptionBusinessType(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue());
        Map<Long, DoctotIdInfoVO> doctotIdInfoVOMap = Maps.newHashMap();
        List<DoctotIdInfoVO> doctotIdInfoVOS = Lists.newArrayList();
        if (request.getQueryWithinPermissions() && AccountTypeEnum.isAssistant(UserUtil.getRole())) {
            BsUserInfoVO bsUserInfoVO = ucUserFacadePlus.selectBdByUcUserId(UserUtil.getUserId());
            if (Objects.isNull(bsUserInfoVO)) {
                return new PageResult<>(Lists.newArrayList(), 0, request.getPageNo(), request.getPageSize());
            }
            List<String> erpIdList = Lists.newArrayList();
            //先查询数据权限
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            String token = attributes.getRequest().getHeader("token");
            List<Long> dataAuthority = sessionFacadePlus.getDataAuthority(AccountTypeEnum.ASSISTANT.getValue(), SessionConstants.DATA_PERMISSIONS, token);
            log.info("invoke checkQueryWithinPermissions getDataAuthority,dataAuthority:{}", JSON.toJSONString(dataAuthority));
            if (CollectionUtils.isNotEmpty(dataAuthority)) {
                List<StaffInfoVo> allStaffInfoByDptList = iStaffFeignClient.getAllStaffInfoByDptList(dataAuthority.stream().collect(Collectors.toSet())).getData();
                if (CollectionUtils.isNotEmpty(allStaffInfoByDptList)) {
                    List<String> erpIdS = allStaffInfoByDptList.stream().map(StaffInfoVo::getStaffSn).collect(Collectors.toList());
                    erpIdList.addAll(erpIdS);
                }
                Result<List<StaffVo>> staffVoResult = iStaffFeignClient.baseInfoList(Lists.newArrayList(bsUserInfoVO.getErpId()));
                if (Objects.nonNull(staffVoResult) && CollectionUtils.isNotEmpty(staffVoResult.getData())) {
                    erpIdList.addAll(staffVoResult.getData().stream().map(StaffVo::getStaffSn).collect(Collectors.toList()));
                }
            } else {
                //再查询管辖权限
                Result<List<StaffVo>> subordinateStaff = iStaffFeignClient.subordinateStaff(bsUserInfoVO.getErpId());
                if (Objects.nonNull(subordinateStaff) && CollectionUtils.isNotEmpty(subordinateStaff.getData())) {
                    erpIdList.addAll(subordinateStaff.getData().stream().map(StaffVo::getStaffSn).collect(Collectors.toList()));
                }
                erpIdList.addAll(ucUserFacadePlus.baseInfoList(Lists.newArrayList(bsUserInfoVO.getErpId())).stream().map(StaffVo::getStaffSn).collect(Collectors.toList()));
            }
            log.info("invoke checkQueryWithinPermissions,erpIdList:{}", JSON.toJSONString(erpIdList));
            if (CollectionUtils.isEmpty(erpIdList)) {
                return new PageResult<>(Lists.newArrayList(), 0, request.getPageNo(), request.getPageSize());
            }
            doctotIdInfoVOS.addAll(ucUserFacadePlus.selectDoctorUcIdByBD(erpIdList));
            log.info("invoke checkQueryWithinPermissions selectDoctorIdByBD,ucDoctorIdList:{}", doctotIdInfoVOS);
            if (CollectionUtils.isEmpty(doctotIdInfoVOS)) {
                return new PageResult<>(Lists.newArrayList(), 0, request.getPageNo(), request.getPageSize());
            }
            doctotIdInfoVOMap = doctotIdInfoVOS.stream().collect(Collectors.toMap(DoctotIdInfoVO::getDoctorUcId, dto -> dto, (v1, v2) -> v1));
            log.info("invoke checkQueryWithinPermissions,doctotIdInfoVOMap:{}", JSON.toJSONString(doctotIdInfoVOMap));
            //只查询BD管辖范围内的BD医生所属的合作协定方
            request.setUcDoctorIdList(doctotIdInfoVOMap.keySet().stream().collect(Collectors.toList()));
        }
        List<PrescriptionSimpleVO> records = this.baseMapper.queryProtocolPrescriptionList(request);
        if (CollectionUtils.isNotEmpty(records)) {
            for (PrescriptionSimpleVO record : records) {
                if (ObjectUtil.equals(record.getSourceType(), PrescriptionSourceTypeEnum.COOPERATION.getValue())) {
                    record.setOwner(ObjectUtil.equals(ucUserId, record.getSourceUcId()) ? 1 : 0);
                }
                if (record.getOwner() == 0 && CollectionUtil.isNotEmpty(record.getSelfRecommendDoctorUcId()) && record.getSelfRecommendDoctorUcId().contains(ucUserId.intValue())) {
                    //标记为科室协定方
                    record.setRelationDoctor(1);
                }
            }
            //整体排序
            records = sortPrescriptionSimpleVO(records, request.getQueryType());
        }
        Page<PrescriptionSimpleVO> pageResult = PageUtil.newPage(records, request);
        List<PrescriptionSimpleVO> resultRecords = pageResult.getRecords();
        List<PrescriptionSimpleVO> result = Lists.newArrayList();
        if (CollUtil.isNotEmpty(resultRecords)) {
            Set<String> prescriptionSnList = resultRecords.stream().map(PrescriptionSimpleVO::getPrescriptionSn).collect(Collectors.toSet());
            Map<String, PrescriptionEffectivenessDTO> effectivenessMap = getEffectivenessMap(prescriptionSnList);
            //协定方发货信息
            Map<String, AgreementDeliveryInfoVO> agreementDeliveryInfoMap = this.getAgreementDeliveryInfo(prescriptionSnList);
            //BD信息
            List<Long> doctorIDs = resultRecords.stream().map(PrescriptionSimpleVO::getSourceUcId).collect(Collectors.toList());
            List<DoctotIdInfoVO> infoVOS = doctotIdInfoVOS.stream().filter(s -> doctorIDs.contains(s.getDoctorUcId())).collect(Collectors.toList());
            log.info("======infoVOS ============{}", JSON.toJSONString(infoVOS));
            Map<String, StaffVo> staffVoMap = ucUserFacadePlus.baseInfoList(infoVOS.stream().map(DoctotIdInfoVO::getErpId).collect(Collectors.toList()))
                    .stream().collect(Collectors.toMap(StaffVo::getStaffSn, dto -> dto, (v1, v2) -> v1));
            for (PrescriptionSimpleVO r : resultRecords) {
                //协定方用法用量兼容中药用法用量字段
                UsageDosageVO usageDosage = r.getUsageDosage();
                ChineseUsageDosageVO chineseUsageDosageVO = BeanUtil.copyProperties(usageDosage, ChineseUsageDosageVO.class);
                chineseUsageDosageVO.setTakeMode(usageDosage.getUsageMethod());
                chineseUsageDosageVO.setTakeTime(usageDosage.getUsageTime());
                chineseUsageDosageVO.setUsageDosage(JSON.toJSONString(usageDosage));
                r.setChineseUsageDosage(chineseUsageDosageVO);
                if (ObjectUtil.isNotNull(r.getPrice())) {
                    r.setPrice(BigDecimalUtil.F2Y(r.getPrice()));
                }
                //有效率赋值
                PrescriptionEffectivenessDTO effectivenessDTO = effectivenessMap.get(r.getPrescriptionSn());
                if (ObjectUtil.isNull(effectivenessDTO)) {
                    r.setEffectiveRate("");
                    r.setEffectiveRateFlag(false);
                } else {
                    r.setEffectiveRate(effectivenessDTO.getEffectiveRate());
                    r.setEffectiveRateFlag(effectivenessDTO.isEffectiveRateFlag());
                }
                r.setFrequency(Optional.ofNullable(r.getBaseFrequencyNum()).orElse(0) + Optional.ofNullable(r.getFrequency()).orElse(0));
                //剂量类型
                r.setDosageTypeStr(DosageTypeEnum.getNameByType(r.getDosageType()));
                AgreementDeliveryInfoVO agreementDeliveryInfoVO = agreementDeliveryInfoMap.get(r.getPrescriptionSn());
                if (Objects.nonNull(agreementDeliveryInfoVO)) {
                    r.setDeliveryPromptMessage(agreementDeliveryInfoVO.getDeliveryMsg());
                    r.setAgreementStartMakingQuantity(agreementDeliveryInfoVO.getAgreementStartMakingQuantity());
                    r.setThisBatchOrderCountInfo(agreementDeliveryInfoVO.getThisBatchOrderCount());
                    r.setSevenDaySales(agreementDeliveryInfoVO.getSevenDaySales());
                    if (r.getSourceType() == 3) {
                        //关联了科室医生ID且医生ID不等于产权人ID --->科室合作协定方
                        r.setRelationDoctor(CollectionUtils.isNotEmpty(r.getSelfRecommendDoctorUcId()) && !r.getSelfRecommendDoctorUcId().contains(r.getSourceUcId()) ? 1 : 0);
                    }
                    if (request.getQueryWithinPermissions() && AccountTypeEnum.isAssistant(role)) {
                        DoctotIdInfoVO doctotIdInfoVO = doctotIdInfoVOMap.get(r.getSourceUcId());
                        if (Objects.nonNull(doctotIdInfoVO)) {
                            r.setDoctorInfo(DesensitizedUtil.chineseName(doctotIdInfoVO.getDoctorName()) + "(" + "ID：" + doctotIdInfoVO.getDoctorId() + ")");
                            StaffVo staffVo = staffVoMap.get(doctotIdInfoVO.getErpId());
                            if (Objects.nonNull(staffVo)) {
                                Result<cn.strong.erp.query.model.DepartmentVo> departmentVoResult = iStaffFeignClient.recursiveParentDepartment(staffVo.getDptId());
                                cn.strong.erp.query.model.DepartmentVo data = departmentVoResult.getData();
                                if (Objects.isNull(data)) {
                                    continue;
                                } else {
                                    String departName = getDepartName(data, data.getDptName());
                                    if (!departName.contains("商务中心") && !departName.contains("宣广中心")) {
                                        continue;
                                    }
                                    r.setBelongingToBDInfo(doctotIdInfoVO.getBsUserName() + "(" + departName.replace("宣广中心-宣传推广", "") + ")");
                                }
                            }
                        }
                    }
                }
                result.add(r);
            }
            //BD端协定方列表处理
            if (AccountTypeEnum.ASSISTANT.getValue().equals(role)) {
                handleBdPrescriptionList(result, new ArrayList<>(prescriptionSnList), ucUserId);
            }
        }
        return new PageResult<>(result, (int) pageResult.getTotal(), (int) pageResult.getSize(), (int) pageResult.getCurrent());
    }

    /**
     * 协定方列表排序[针对于对症药品列表和协定方列表]
     * 规则: 自研、科室、平台
     *
     * @param prescriptionSimpleVOList
     * @return
     */
    private List<PrescriptionSimpleVO> sortPrescriptionSimpleVO(List<PrescriptionSimpleVO> prescriptionSimpleVOList, Integer queryType) {
        List<PrescriptionSimpleVO> result = Lists.newArrayList();
        //自研合作协定方
        List<PrescriptionSimpleVO> ownerCooperationPrescriptionVOList = prescriptionSimpleVOList.stream().filter(s -> PrescriptionSourceTypeEnum.COOPERATION.getValue().equals(s.getSourceType()) && s.getOwner() == 1).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(ownerCooperationPrescriptionVOList)) {
            //相同按照【首次使用时间】【主键ID】 倒序
            result.addAll(ownerCooperationPrescriptionVOList.stream().sorted(Comparator.comparing(PrescriptionSimpleVO::getFirstUseTime).reversed().thenComparing(Comparator.comparing(PrescriptionSimpleVO::getId).reversed())).collect(Collectors.toList()));
        }
        //科室合作协定方
        List<PrescriptionSimpleVO> relationDoctorPrescriptionVOList = prescriptionSimpleVOList.stream().filter(s -> PrescriptionSourceTypeEnum.COOPERATION.getValue().equals(s.getSourceType()) && s.getRelationDoctor() == 1).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(relationDoctorPrescriptionVOList)) {
            //相同按照【推荐权重】【主键ID】 倒序
            result.addAll(relationDoctorPrescriptionVOList.stream().sorted(Comparator.comparing(PrescriptionSimpleVO::getSuggestWeight).reversed().thenComparing(Comparator.comparing(PrescriptionSimpleVO::getId).reversed())).collect(Collectors.toList()));
        }
        //平台协定方
        result.addAll(prescriptionSimpleVOList.stream().filter(s -> PrescriptionSourceTypeEnum.PLATFORM.getValue().equals(s.getSourceType())).sorted(Comparator.comparing(PrescriptionSimpleVO::getSuggestWeight).reversed().thenComparing(Comparator.comparing(PrescriptionSimpleVO::getId).reversed())).collect(Collectors.toList()));
        if (queryType == 1) {
            //非自研合作协定方
            List<PrescriptionSimpleVO> notOwnerCooperationPrescriptionVOList = prescriptionSimpleVOList.stream().filter(s -> PrescriptionSourceTypeEnum.COOPERATION.getValue().equals(s.getSourceType()) && s.getOwner() == 0 && s.getRelationDoctor() == 0).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(notOwnerCooperationPrescriptionVOList)) {
                result.addAll(notOwnerCooperationPrescriptionVOList.stream().sorted(Comparator.comparing(PrescriptionSimpleVO::getSuggestWeight).reversed().thenComparing(Comparator.comparing(PrescriptionSimpleVO::getId).reversed())).collect(Collectors.toList()));
            }
        }
        return result;
    }

    /**
     * 递归树部门
     */
    private String getDepartName(cn.strong.erp.query.model.DepartmentVo data, String dptName) {
        if (org.springframework.util.CollectionUtils.isEmpty(data.getChild())) {
            return dptName;
        }
        return this.getDepartName(data.getChild().get(0), dptName + "-" + data.getChild().get(0).getDptName());
    }

    /**
     * 推荐药品模版校验
     *
     * @param prescriptionSn 协定方编码
     */
    @Override
    public void checkUsePrescription(String prescriptionSn) {
        if (StrUtil.isEmpty(prescriptionSn)) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "协定方已失效,请重新选择");
        }
        PrescriptionVO prescriptionVO = prescriptionService.queryPrescriptionDetailInfo(prescriptionSn, Boolean.FALSE);
        if (ObjectUtil.isNull(prescriptionVO)) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "协定方不存在");
        }
        if (ObjectUtil.equals(prescriptionVO.getEfficientStatus(), PrescriptionEfficientStatusEnum.INVALID.getValue())) {
            checkPrescriptionAssociation(prescriptionVO);
            throw new BusinessException(BaseExceptionCodes.FAILED, "协定方无效");
        }
        if (ObjectUtil.equals(prescriptionVO.getUseState(), PrescriptionUseStateEnum.NOT_USED.getCode())) {
            checkPrescriptionAssociation(prescriptionVO);
            throw new BusinessException(BaseExceptionCodes.FAILED, "协定方已下架");
        }
        //协定方联合用药判断
        List<PrescriptionBusinessRelation> prescriptionBusinessRelationList = businessRelationService.getPrescriptionBusinessRelationList(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue(), Sets.newHashSet(prescriptionSn));
        if (CollectionUtil.isNotEmpty(prescriptionBusinessRelationList)) {
            Map<Integer, List<PrescriptionBusinessRelation>> prescriptionBusinessMap = prescriptionBusinessRelationList.stream().collect(Collectors.groupingBy(PrescriptionBusinessRelation::getRelationBusinessType));
            if (Objects.nonNull(prescriptionBusinessMap.get(PrescriptionRelationBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue()))) {
                List<PrescriptionBusinessRelation> prescriptionBusinessRelations = prescriptionBusinessMap.get(PrescriptionRelationBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue());
                for (PrescriptionBusinessRelation prescriptionBusinessRelation : prescriptionBusinessRelations) {
                    prescriptionRecommendService.checkUsePrescription(prescriptionBusinessRelation.getRelationBusinessCode());
                }
            }
            if (Objects.nonNull(prescriptionBusinessMap.get(PrescriptionRelationBusinessTypeEnum.PACKAGE.getValue()))) {
                List<PrescriptionBusinessRelation> prescriptionBusinessRelations = prescriptionBusinessMap.get(PrescriptionRelationBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue());
                PackageDetailReq req = new PackageDetailReq();
                req.setPackageCodeList(prescriptionBusinessRelations.stream().map(PrescriptionBusinessRelation::getRelationBusinessCode).distinct().collect(Collectors.toList()));
                List<PackageDetailResponse> packageDetailResponses = mallServicePlus.getPackageDetailInfoList(req);
                if (prescriptionBusinessRelations.size() != packageDetailResponses.size()) {
                    throw new BusinessException(BaseExceptionCodes.FAILED, "活动套餐已下架");
                }
                if (CollectionUtil.isNotEmpty(packageDetailResponses.stream().filter(s -> !ActivityStatusEnum.UNDER_WAY.getCode().equals(s.getStatus())).collect(Collectors.toList()))) {
                    throw new BusinessException(BaseExceptionCodes.FAILED, "活动套餐已下架");
                }
            }
            HashSet<String> skuCodes = Sets.newHashSet();
            if (Objects.nonNull(prescriptionBusinessMap.get(PrescriptionRelationBusinessTypeEnum.HEALTH_PRODUCTS.getValue()))) {
                skuCodes.addAll(prescriptionBusinessMap.get(PrescriptionRelationBusinessTypeEnum.HEALTH_PRODUCTS.getValue()).stream().map(PrescriptionBusinessRelation::getRelationBusinessCode).collect(Collectors.toSet()));
            }
            if (Objects.nonNull(prescriptionBusinessMap.get(PrescriptionRelationBusinessTypeEnum.SINGLE_DRUG.getValue()))) {
                skuCodes.addAll(prescriptionBusinessMap.get(PrescriptionRelationBusinessTypeEnum.SINGLE_DRUG.getValue()).stream().map(PrescriptionBusinessRelation::getRelationBusinessCode).collect(Collectors.toSet()));
            }
            if (CollectionUtil.isNotEmpty(skuCodes)) {
                MedicineDetailReq req = MedicineDetailReq.builder()
                        .recommendSkuInfoList(skuCodes.stream().map(s -> RecommendSkuInfo.builder().skuCode(s).build()).collect(Collectors.toList()))
                        .build();
                List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(req);
                if (medicineDetailInfoVOS.size() != skuCodes.size()) {
                    throw new BusinessException(BaseExceptionCodes.FAILED, "商品已下架");
                }
                if (CollectionUtil.isNotEmpty(medicineDetailInfoVOS.stream().filter(s -> UpOffEnum.DOWN.getCode().equals(s.getSkuStatus())).collect(Collectors.toList()))) {
                    throw new BusinessException(BaseExceptionCodes.FAILED, "商品已下架");
                }
            }
        }
    }

    private void checkPrescriptionAssociation(PrescriptionVO prescriptionVO) {
        String version = RequestContextHolderUtil.getRequest().getHeader("_v");
        if (StrUtil.isNotEmpty(prescriptionVO.getAssociatedBusinessId()) && VersionUtil.compareVersion(checkVersion, version) <= 0) {
            PrescriptionVO prescriptionDetailInfo = prescriptionService.queryPrescriptionDetailInfo(prescriptionVO.getAssociatedBusinessId(), Boolean.FALSE);
            if (prescriptionDetailInfo != null && ObjectUtil.equals(prescriptionDetailInfo.getEfficientStatus(), PrescriptionEfficientStatusEnum.EFFECTIVE.getValue()) && ObjectUtil.equals(prescriptionDetailInfo.getUseState(), PrescriptionUseStateEnum.USED.getCode())) {
                throw new BusinessException(-20240306, prescriptionVO.getAssociatedBusinessId());
            }
        }
    }

    @Value("${recommended.prescription.detail.version.check:4.7.2}")
    private String recommendedPrescriptionDetailVersionCheck;

    /**
     * 获取协定方详情消息
     *
     * @param prescriptionSn
     * @return
     */
    @Override
    public PrescriptionRecommendedDetailVO recommendedPrescriptionDetail(String prescriptionSn, Boolean queryUniteMedicineFlag, Long ucDoctorId, Long associatedId) {
        if (ObjectUtil.isNull(ucDoctorId)) {
            ucDoctorId = UserUtil.getUserId();
        }
        PrescriptionEntity prescriptionEntity = queryByPrescriptionSn(prescriptionSn);
        if (ObjectUtil.isNull(prescriptionEntity)) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "协定方不存在");
        }
        if (ObjectUtil.notEqual(prescriptionEntity.getEfficientStatus(), PrescriptionEfficientStatusEnum.EFFECTIVE.getValue()) || ObjectUtil.notEqual(prescriptionEntity.getUseState(), PrescriptionUseStateEnum.USED.getCode())) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "协定方已下架");
        }
        //协定方拓展信息
        ChinesePrescriptionInfoEntity chinesePrescriptionInfoEntity = chinesePrescriptionInfoMapper.selectOne(new LambdaQueryWrapper<ChinesePrescriptionInfoEntity>()
                .eq(ChinesePrescriptionInfoEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(ChinesePrescriptionInfoEntity::getPrescriptionSn, prescriptionSn));
        String version = RequestContextHolderUtil.getRequest().getHeader("_v");
        if (Objects.isNull(associatedId) && StrUtil.isNotEmpty(version) && VersionUtil.compareVersion(recommendedPrescriptionDetailVersionCheck, version) >= 0) {
            //版本号小于等于 recommendedPrescriptionDetailVersionCheck
            List<PrescriptionUnionUseDrug> unionUseDrugList = prescriptionUnionUseDrugService.selectListByBusinessCodes(Lists.newArrayList(prescriptionSn));
            if (CollectionUtils.isNotEmpty(unionUseDrugList)) {
                associatedId = unionUseDrugList.iterator().next().getId();
            }
        }
        //用法用量
        PrescriptionEntity.UsageDosage usageDosage = prescriptionEntity.getUsageDosage();
        ChineseUsageDosageVO chineseUsageDosageVO = BeanUtil.copyProperties(usageDosage, ChineseUsageDosageVO.class);
        chineseUsageDosageVO.setMode(usageDosage.getUsageMethod());
        chineseUsageDosageVO.setTakeTime(usageDosage.getUsageTime());
        //协定方发货信息
        Map<String, AgreementDeliveryInfoVO> agreementDeliveryInfoMap = this.getAgreementDeliveryInfo(Sets.newHashSet(prescriptionSn));
        //诊断信息
        List<PrescriptionDiagnosisEntity> diagnosisEntities = diagnosisService.queryByPrescriptionSn(prescriptionSn);
        //联合用药信息
        List<PrescriptionRecommendedDetailVO> relationPrescriptionRecommendedVOList = Lists.newArrayList();
        BigDecimal uniteMedicinePrice = BigDecimal.ZERO;
        //医生信息
        DoctorVO doctorVO = new DoctorVO();
        if (ObjectUtil.equals(prescriptionEntity.getSourceType(), PrescriptionSourceTypeEnum.DOCTOR.getValue())) {
            doctorVO = doctorFacadePlus.selectByUcDoctorId(prescriptionEntity.getSourceUcId());
        }
        if (Objects.nonNull(associatedId)) {
            PrescriptionUnionUseDrug prescriptionUnionUseDrug = prescriptionUnionUseDrugService.getById(associatedId);
            if (Objects.nonNull(prescriptionUnionUseDrug)) {
                List<Long> relationIds = Arrays.asList(prescriptionUnionUseDrug.getBusinessRelationId().split(StrUtil.COMMA)).stream().map(Long::valueOf).collect(toList());
                List<PrescriptionBusinessRelation> prescriptionBusinessRelationList = businessRelationService.list(new LambdaQueryWrapper<PrescriptionBusinessRelation>().in(PrescriptionBusinessRelation::getId, relationIds).eq(PrescriptionBusinessRelation::getDelFlag, DelFlagEnum.NO.getValue()));
                if (CollectionUtils.isNotEmpty(prescriptionBusinessRelationList)) {
                    for (PrescriptionBusinessRelation prescriptionBusinessRelation : prescriptionBusinessRelationList) {
                        PrescriptionRecommendedDetailVO prescriptionRecommendedDetailVO = null;
                        if (prescriptionBusinessRelation.getRelationBusinessType().equals(PrescriptionRelationBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue())) {
                            prescriptionRecommendedDetailVO = prescriptionRecommendService.recommendedPrescriptionDetail(prescriptionBusinessRelation.getRelationBusinessCode(), null, prescriptionBusinessRelation.getUsageDosage());
                        } else {
                            prescriptionRecommendedDetailVO = recommendedMedicineService.recommendedPrescriptionDetail(prescriptionBusinessRelation.getRelationBusinessType(), prescriptionBusinessRelation.getRelationBusinessCode(), prescriptionBusinessRelation.getRelationNum(), prescriptionBusinessRelation.getUsageDosage());
                        }
                        if (Objects.isNull(prescriptionRecommendedDetailVO)) {
                            continue;
                        }
                        prescriptionRecommendedDetailVO.setRecommendedAmount(prescriptionBusinessRelation.getRelationNum());
                        prescriptionRecommendedDetailVO.setTotalPrice(prescriptionRecommendedDetailVO.getPrice().multiply(BigDecimal.valueOf(prescriptionRecommendedDetailVO.getRecommendedAmount())));
                        relationPrescriptionRecommendedVOList.add(prescriptionRecommendedDetailVO);
                        uniteMedicinePrice = uniteMedicinePrice.add(prescriptionRecommendedDetailVO.getTotalPrice());
                    }
                }
            }
        }
        EffectiveRateVO effectiveRateVO = null;
        try {
            effectiveRateVO = adsHuihuiEffectResultStatService.selectMedicineEffectiveRate(Lists.newArrayList(prescriptionEntity.getPrescriptionSn())).stream().findFirst().orElse(null);
        } catch (Exception e) {
            log.error("获取协定方有效率失败", e);
        }
        PrescriptionRecommendedDetailVO recommendedDetailVO = PrescriptionRecommendedDetailVO.builder()
                .businessName(prescriptionEntity.getPrescriptionName())
                .businessCode(prescriptionEntity.getPrescriptionSn())
                .prescriptionBusinessType(PrescriptionRelationBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())
                .associatedId(associatedId)
                .price(BigDecimalUtil.F2Y(chinesePrescriptionInfoEntity.getPrice()))
                .totalPrice(BigDecimalUtil.F2Y(chinesePrescriptionInfoEntity.getPrice()))
                .agencyId(prescriptionEntity.getAgencyId())
                .sourceType(prescriptionEntity.getSourceType())
                .chineseDiagnoses(buildDiagnosisVOList(diagnosisEntities, DiagnosisConstant.CHINESE_DIAGNOSIS))
                .westernDiagnoses(buildDiagnosisVOList(diagnosisEntities, DiagnosisConstant.DIAGNOSIS))
                .usageDosage(chineseUsageDosageVO)
                .dosageTypeStr(DosageTypeEnum.getNameByType(chinesePrescriptionInfoEntity.getDosageType()))
                .taboo(chinesePrescriptionInfoEntity.getPrescriptionTabooInfo())
                .frequency(prescriptionEntity.getFrequency() + chinesePrescriptionInfoEntity.getBaseFrequencyNum())
                .doctorUseNum(prescriptionRecommendHandler.getDoctorUseNumProtocol(prescriptionSn, chinesePrescriptionInfoEntity.getDoctorUseNum()))
                .effectiveRate(prescriptionRecommendHandler.getEffectivenessByPrescriptionSn(prescriptionSn))
                .recomReason(chinesePrescriptionInfoEntity.getRecomReason())
                .sourceRemark(chinesePrescriptionInfoEntity.getSourceRemark())
                .efficacy(chinesePrescriptionInfoEntity.getEfficacy())
                .visibleMyself(prescriptionEntity.getOneselfVisibleFlag() == 1 && prescriptionEntity.getSourceUcId().equals(ucDoctorId))
                .bibliography(CollectionUtils.isNotEmpty(chinesePrescriptionInfoEntity.getBibliography()) ? BeanUtil.copyToList(chinesePrescriptionInfoEntity.getBibliography(), BibliographyVO.class) : Lists.newArrayList())
                .ingredientInfo(getAgreementIngredientInfo(prescriptionSn))
                .indications(Optional.ofNullable(chinesePrescriptionInfoEntity).map(ChinesePrescriptionInfoEntity::getIndications).orElse(StrUtil.EMPTY))
                .relationPrescriptionRecommendedVOList(relationPrescriptionRecommendedVOList)
                .doctorName(doctorVO.getName())
                .title(doctorVO.getAcademicTitle())
                .hospitalName(doctorVO.getHospitalName())
                .diagnosisSpecialType((protocolDiagnosisSpecialList.contains(prescriptionEntity.getPrescriptionSn())) ? 1 : 0)
                .syndromeSpecialType((protocolSyndromeSpecialList.contains(prescriptionEntity.getPrescriptionSn())) ? 1 : 0)
                .effectiveRateVO(effectiveRateVO)
                .build();
        recommendedDetailVO.setTotalPrice(recommendedDetailVO.getTotalPrice().add(uniteMedicinePrice));
        if (PrescriptionSourceTypeEnum.COOPERATION.getValue().equals(prescriptionEntity.getSourceType())) {
            if (ucDoctorId.equals(prescriptionEntity.getSourceUcId())) {
                //医生自研合作协定方
                recommendedDetailVO.setPrescriptionBusinessSubType(RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_SELF_COOPERATION.getType());
            } else if (prescriptionEntity.getSelfRecommendDoctorInfo().contains(ucDoctorId.intValue())) {
                //医生科室合作协定方
                recommendedDetailVO.setPrescriptionBusinessSubType(RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_DEPARTMENT_COOPERATION.getType());
            }
        } else if (PrescriptionSourceTypeEnum.PLATFORM.getValue().equals(prescriptionEntity.getSourceType())) {
            //平台协定方
            recommendedDetailVO.setPrescriptionBusinessSubType(RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_PLATFORM.getType());
        }
        AgreementDeliveryInfoVO agreementDeliveryInfoVO = agreementDeliveryInfoMap.get(prescriptionSn);
        if (Objects.nonNull(agreementDeliveryInfoVO)) {
            recommendedDetailVO.setDeliveryPromptMessage(agreementDeliveryInfoVO.getDeliveryMsg());
            recommendedDetailVO.setThisBatchOrderCountInfo(agreementDeliveryInfoVO.getThisBatchOrderCount());
            recommendedDetailVO.setAgreementStartMakingQuantity(agreementDeliveryInfoVO.getAgreementStartMakingQuantity());
        }
        if (DosageTypeEnum.DISPENSING_GRANULES.getType().equals(chinesePrescriptionInfoEntity.getDosageType())) {
            recommendedDetailVO.setIconInfo(aggreementDispensingGranulesIcon);
        } else if (DosageTypeEnum.PILLS.getType().equals(chinesePrescriptionInfoEntity.getDosageType())) {
            recommendedDetailVO.setIconInfo(aggreementPillsIcon);
        } else if (DosageTypeEnum.PULVIS.getType().equals(chinesePrescriptionInfoEntity.getDosageType())) {
            recommendedDetailVO.setIconInfo(aggreementPulvisIcon);
        }
        return recommendedDetailVO;
    }

    /**
     * 获取协定方推荐列表信息
     *
     * @param queryrPrescriptionListReq
     * @param getRelationFlag           是否查询协定方关联药品
     * @return
     */
    @Override
    public List<PrescriptionRecommendedVO> recommendedList(QueryrPrescriptionListReq queryrPrescriptionListReq, Boolean getRelationFlag) {
        List<ProtocolPrescriptionDTO> protocolPrescriptionDTOList = this.baseMapper.recommendedList(queryrPrescriptionListReq);
        return toPrescriptionRecommendedVO(queryrPrescriptionListReq, protocolPrescriptionDTOList, getRelationFlag);
    }

    public List<PrescriptionRecommendedVO> toPrescriptionRecommendedVO(QueryrPrescriptionListReq queryrPrescriptionListReq, List<ProtocolPrescriptionDTO> protocolPrescriptionDTOList, Boolean getRelationFlag) {
        if (CollectionUtil.isEmpty(protocolPrescriptionDTOList)) {
            return Lists.newArrayList();
        }
        Set<String> prescriptionSnList = protocolPrescriptionDTOList.stream().map(ProtocolPrescriptionDTO::getPrescriptionSn).collect(Collectors.toSet());
        //关联药品信息
        List<PrescriptionBusinessRelation> prescriptionBusinessRelationList = businessRelationService.getPrescriptionBusinessRelationList(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue(), prescriptionSnList);
        //关联药品分组信息
        Map<String, List<PrescriptionUnionUseDrug>> prescriptionUnionInfoMap = prescriptionUnionUseDrugService.selectListByBusinessCodes(Lists.newArrayList(prescriptionSnList)).stream().collect(groupingBy(PrescriptionUnionUseDrug::getBusinessCode));
        Map<String, List<PrescriptionRecommendedVO>> recommendRelationMap = Maps.newHashMap();
        if (getRelationFlag && CollectionUtils.isNotEmpty(prescriptionBusinessRelationList)) {
            //协定方关联的药品信息
            Map<Integer, List<PrescriptionBusinessRelation>> relationBusinessTypeMap = prescriptionBusinessRelationList.stream().collect(Collectors.groupingBy(PrescriptionBusinessRelation::getRelationBusinessType));
            Map<String, List<PrescriptionBusinessRelation>> relationBusinessMap = prescriptionBusinessRelationList.stream().collect(Collectors.groupingBy(PrescriptionBusinessRelation::getBusinessCode));
            if (Objects.nonNull(relationBusinessTypeMap.get(PrescriptionRelationBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue()))) {
                //关联的推荐处方
                QueryrPrescriptionListReq req = QueryrPrescriptionListReq.builder()
                        .ucDoctorId(queryrPrescriptionListReq.getUcDoctorId())
                        .agencyId(queryrPrescriptionListReq.getAgencyId())
                        .prescriptionSnList(relationBusinessTypeMap.get(PrescriptionRelationBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue()).stream().map(PrescriptionBusinessRelation::getRelationBusinessCode).distinct().collect(Collectors.toList()))
                        .build();
                Map<String, PrescriptionRecommendedVO> prescriptionRecommendedVOMap = prescriptionRecommendService.recommendedList(req).stream().collect(toMap(PrescriptionRecommendedVO::getBusinessCode, Function.identity()));
                relationBusinessMap.forEach((prescription, relationList) -> {
                    List<PrescriptionRecommendedVO> recommendedVOList = Lists.newArrayList();
                    for (PrescriptionBusinessRelation prescriptionBusinessRelation : relationList) {
                        if (!PrescriptionRelationBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue().equals(prescriptionBusinessRelation.getRelationBusinessType())) {
                            continue;
                        }
                        PrescriptionRecommendedVO prescriptionRecommendedVO = prescriptionRecommendedVOMap.get(prescriptionBusinessRelation.getRelationBusinessCode());
                        if (Objects.isNull(prescriptionRecommendedVO)) {
                            continue;
                        }
                        PrescriptionRecommendedVO vo = BeanUtil.copyProperties(prescriptionRecommendedVO, PrescriptionRecommendedVO.class);
                        vo.setAssociatedId(prescriptionBusinessRelation.getId());
                        vo.setRecommendedAmount(prescriptionBusinessRelation.getRelationNum());
                        vo.setTotalPrice(vo.getPrice().multiply(BigDecimal.valueOf(prescriptionBusinessRelation.getRelationNum())));
                        recommendedVOList.add(vo);
                    }
                    recommendRelationMap.put(prescription, recommendedVOList);
                });
            }
            //推荐套餐、单药品(西药+健康)
            recommendedMedicineService.getRecommendMedicineList(recommendRelationMap, relationBusinessTypeMap);
        }
        //协定方发货信息
        Map<String, AgreementDeliveryInfoVO> agreementDeliveryInfoMap = this.getAgreementDeliveryInfo(prescriptionSnList);
        List<PrescriptionRecommendedVO> result = Lists.newArrayList();
        for (ProtocolPrescriptionDTO protocolPrescriptionDTO : protocolPrescriptionDTOList) {
            PrescriptionRecommendedVO prescriptionRecommendedVO = PrescriptionRecommendedVO.builder()
                    .id(protocolPrescriptionDTO.getId())
                    .businessCode(protocolPrescriptionDTO.getPrescriptionSn())
                    .businessName(protocolPrescriptionDTO.getPrescriptionName())
                    .prescriptionBusinessType(RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION.getType())
                    .suggestWeight(protocolPrescriptionDTO.getSuggestWeight())
                    .relationPrescriptionRecommendedVOList(Lists.newArrayList())
                    .build();
            if (Objects.nonNull(protocolPrescriptionDTO.getUsageDosage())) {
                prescriptionRecommendedVO.setMedicalCycle(String.format("%s%s", protocolPrescriptionDTO.getUsageDosage().getCycle().intValue(), protocolPrescriptionDTO.getUsageDosage().getCycleUnit()));
            }
            AgreementDeliveryInfoVO agreementDeliveryInfoVO = agreementDeliveryInfoMap.get(protocolPrescriptionDTO.getPrescriptionSn());
            if (Objects.nonNull(agreementDeliveryInfoVO)) {
                prescriptionRecommendedVO.setDeliveryPromptMessage(agreementDeliveryInfoVO.getDeliveryMsg());
                prescriptionRecommendedVO.setThisBatchOrderCountInfo(agreementDeliveryInfoVO.getThisBatchOrderCount());
                prescriptionRecommendedVO.setAgreementStartMakingQuantity(agreementDeliveryInfoVO.getAgreementStartMakingQuantity());
            }
            //关联药品信息
            List<PrescriptionRecommendedVO> prescriptionRecommendedVOS = recommendRelationMap.get(prescriptionRecommendedVO.getBusinessCode());
            if (PrescriptionSourceTypeEnum.COOPERATION.getValue().equals(protocolPrescriptionDTO.getSourceType())) {
                if (queryrPrescriptionListReq.getUcDoctorId().equals(protocolPrescriptionDTO.getSourceUcId())) {
                    //医生自研合作协定方
                    prescriptionRecommendedVO.setPrescriptionBusinessSubType(RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_SELF_COOPERATION.getType());
                    prescriptionRecommendedVO.setPrescriptionSortType(RecommendPrescriptionSortTypeEnum.PROTOCOL_PRESCRIPTION_SELF_COOPERATION.getType());
                } else if (protocolPrescriptionDTO.getSelfRecommendDoctorInfoIds().contains(queryrPrescriptionListReq.getUcDoctorId().intValue())) {
                    //医生科室合作协定方
                    prescriptionRecommendedVO.setPrescriptionBusinessSubType(RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_DEPARTMENT_COOPERATION.getType());
                    prescriptionRecommendedVO.setPrescriptionSortType(RecommendPrescriptionSortTypeEnum.PROTOCOL_PRESCRIPTION_DEPARTMENT_COOPERATION.getType());
                }
            } else if (PrescriptionSourceTypeEnum.PLATFORM.getValue().equals(protocolPrescriptionDTO.getSourceType())) {
                //平台协定方
                prescriptionRecommendedVO.setPrescriptionBusinessSubType(RecommendPrescriptionBussinessTypeEnum.PROTOCOL_PRESCRIPTION_PLATFORM.getType());
                prescriptionRecommendedVO.setPrescriptionSortType(RecommendPrescriptionSortTypeEnum.OTHERS.getType());
            }
            prescriptionRecommendedVO.setPrice(BigDecimalUtil.F2Y(protocolPrescriptionDTO.getPrice()));
            prescriptionRecommendedVO.setTotalPrice(BigDecimalUtil.F2Y(protocolPrescriptionDTO.getPrice()));
            if (CollectionUtil.isNotEmpty(prescriptionRecommendedVOS)) {
                List<PrescriptionUnionUseDrug> prescriptionUnionUseDrugList = prescriptionUnionInfoMap.get(protocolPrescriptionDTO.getPrescriptionSn());
                if (CollectionUtils.isNotEmpty(prescriptionUnionUseDrugList)) {
                    for (PrescriptionUnionUseDrug prescriptionUnionUseDrug : prescriptionUnionUseDrugList) {
                        PrescriptionRecommendedVO prescriptionVO = BeanUtil.copyProperties(prescriptionRecommendedVO, PrescriptionRecommendedVO.class);
                        prescriptionVO.setProtocolSortNumber(prescriptionUnionUseDrug.getSortNumber());
                        prescriptionVO.setAssociatedId(prescriptionUnionUseDrug.getId());
                        List<String> businessRelationIds = Arrays.asList(prescriptionUnionUseDrug.getBusinessRelationId().split(StrUtil.COMMA));
                        List<PrescriptionRecommendedVO> recommendedVOS = prescriptionRecommendedVOS.stream().filter(s -> Objects.nonNull(s.getAssociatedId()) && businessRelationIds.contains(s.getAssociatedId().toString())).collect(toList());
                        BigDecimal price = BigDecimalUtil.F2Y(protocolPrescriptionDTO.getPrice()).add(recommendedVOS.stream().map(PrescriptionRecommendedVO::getTotalPrice).reduce(BigDecimal::add).orElse(BigDecimal.ZERO));
                        prescriptionVO.setRelationPrescriptionRecommendedVOList(recommendedVOS);
                        prescriptionVO.setPrice(price);
                        prescriptionVO.setTotalPrice(price);
                        if (PrescriptionSourceTypeEnum.COOPERATION.getValue().equals(protocolPrescriptionDTO.getSourceType())) {
                            if (queryrPrescriptionListReq.getUcDoctorId().equals(protocolPrescriptionDTO.getSourceUcId())) {
                                prescriptionVO.setPrescriptionSortType(RecommendPrescriptionSortTypeEnum.PROTOCOL_PRESCRIPTION_SC_AND_RECOMMENDED_PRESCRIPTION_P.getType());
                            } else if (protocolPrescriptionDTO.getSelfRecommendDoctorInfoIds().contains(queryrPrescriptionListReq.getUcDoctorId().intValue())) {
                                prescriptionVO.setPrescriptionSortType(RecommendPrescriptionSortTypeEnum.PROTOCOL_PRESCRIPTION_DC_AND_RECOMMENDED_PRESCRIPTION_P.getType());
                            }
                        } else if (PrescriptionSourceTypeEnum.PLATFORM.getValue().equals(protocolPrescriptionDTO.getSourceType())) {
                            prescriptionVO.setPrescriptionSortType(RecommendPrescriptionSortTypeEnum.PROTOCOL_PRESCRIPTION_P_AND_OTHER.getType());
                        }
                        result.add(prescriptionVO);
                    }
                }
                if (PrescriptionSourceTypeEnum.COOPERATION.getValue().equals(protocolPrescriptionDTO.getSourceType())) {
                    prescriptionRecommendedVO.setProtocolSortNumber(prescriptionUnionUseDrugList.size() + 1);
                    if (queryrPrescriptionListReq.getUcDoctorId().equals(protocolPrescriptionDTO.getSourceUcId())) {
                        prescriptionRecommendedVO.setPrescriptionSortType(RecommendPrescriptionSortTypeEnum.PROTOCOL_PRESCRIPTION_SC_AND_RECOMMENDED_PRESCRIPTION_P.getType());
                    } else if (protocolPrescriptionDTO.getSelfRecommendDoctorInfoIds().contains(queryrPrescriptionListReq.getUcDoctorId().intValue())) {
                        prescriptionRecommendedVO.setPrescriptionSortType(RecommendPrescriptionSortTypeEnum.PROTOCOL_PRESCRIPTION_DC_AND_RECOMMENDED_PRESCRIPTION_P.getType());
                    }
                }
            }
            result.add(prescriptionRecommendedVO);
        }
        return result;
    }

    @Override
    public List<RecommendPrescriptionVO> recommendPrescriptionList(PrescriptionRecommendSumQueryVO queryVO) {
        if (Objects.equals(switchFlag, YesNoEnum.NO.getValue())) {
            return Collections.emptyList();
        }
        Long ucDoctorId = UserUtil.getUserId();
        queryVO.setUcDoctorId(ucDoctorId);
        /**
         * 异步查询 推荐处方、协定方、推荐套餐
         */
        CompletableFuture<List<RecommendPrescriptionVO>> suggestWesternListFuture = CompletableFuture.supplyAsync(() -> prescriptionRecommendService.getSuggestWesternLisV2(queryVO, Boolean.TRUE));
        CompletableFuture<List<RecommendPrescriptionVO>> protocolListFuture = CompletableFuture.supplyAsync(() -> queryRecommendProtocolPrescription(queryVO.getDiagnoses(), queryVO.getDoctorId(), ucDoctorId));
        List<RecommendPrescriptionVO> recommendedPackageList = Lists.newArrayList();
        if (recommendedMedicineService.checkVesion()) {
            CompletableFuture<List<RecommendPrescriptionVO>> recommendedPackageFuture = CompletableFuture.supplyAsync(() -> recommendedMedicineService.getRecommendPackageList(queryVO));
            recommendedPackageList.addAll(recommendedPackageFuture.join());
        }
        List<RecommendPrescriptionVO> protocolList = protocolListFuture.join();
        List<RecommendPrescriptionVO> suggestWesternList = suggestWesternListFuture.join();

        if (CollUtil.isNotEmpty(suggestWesternList)) {
            Set<String> codeSet = suggestWesternList.stream().map(RecommendPrescriptionVO::getPrescriptionSn).collect(Collectors.toSet());
            //推荐处方关联的协定方
            Map<String, List<PrescriptionSimpleVO>> prescriptionSimpleVOMap = this.queryPrescriptionRelation(codeSet);
            suggestWesternList.forEach(s -> {
                List<PrescriptionSimpleVO> vos = prescriptionSimpleVOMap.getOrDefault(s.getPrescriptionSn(), Collections.emptyList());
                s.setRelationPrescriptionList(vos);
                //推荐处方金额 元
                BigDecimal price = NumberUtil.toBigDecimal(s.getTotalAmount());
                //关联协定方总金额 单个金额*关联数量
                BigDecimal xdfPrice = vos.stream().map(prescription -> prescription.getPrice().multiply(BigDecimal.valueOf(prescription.getNum()))).reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal total = NumberUtil.add(price, xdfPrice);
                s.setTotalAmount(NumberUtil.toStr(total));
                s.setTotalAmt(BigDecimalUtil.Y2F(total).intValue());
                if (CollUtil.isNotEmpty(s.getSelfRecommendDoctorUcId()) && s.getSelfRecommendDoctorUcId().contains(ucDoctorId.intValue())) {
                    //推荐处方绑定了自荐医生
                    s.setRelationDoctor(1);
                }
            });
        }
        return sortRecommendPrescriptionVOS(protocolList, suggestWesternList, recommendedPackageList);
    }

    /**
     * 推荐列表最新排序规则：
     * 1. 存在自研协定方：自研协定方优先（相同则按照 首次使用时间、创建时间 排序） -- 跟权重值无关
     * 2. 科室合作协定方：在自研协定方的后面（相同按照权重排序 排序）
     * 3. 剩下的 平台协定方、推荐处方、套餐：权重大的优先
     * - 若存在推荐处方绑定了自荐医生：则该推荐处方位于 整个推荐处方列表前面
     *
     * @param prescriptionVOList          协定方【自研合作协定方、平台协定方、科室合作自研协定方】
     * @param recommendPrescriptionVOList 推荐处方
     * @param recommendedPackageList      推荐套餐
     * @return
     */
    private List<RecommendPrescriptionVO> sortRecommendPrescriptionVOS(List<RecommendPrescriptionVO> prescriptionVOList, List<RecommendPrescriptionVO> recommendPrescriptionVOList, List<RecommendPrescriptionVO> recommendedPackageList) {
        List<RecommendPrescriptionVO> result = Lists.newArrayList();
        List<RecommendPrescriptionVO> platformPrescriptionVOList = Lists.newArrayList();
        if (CollectionUtil.isNotEmpty(prescriptionVOList)) {
            //自研合作协定方
            List<RecommendPrescriptionVO> ownerCooperationPrescriptionVOList = prescriptionVOList.stream().filter(s -> PrescriptionSourceTypeEnum.COOPERATION.getValue().equals(s.getSourceType()) && s.getOwner() == 1).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(ownerCooperationPrescriptionVOList)) {
                //相同按照【首次使用时间】【主键ID】 倒序
                result.addAll(ownerCooperationPrescriptionVOList.stream().sorted(Comparator.comparing(RecommendPrescriptionVO::getFirstUseTime).reversed().thenComparing(Comparator.comparing(RecommendPrescriptionVO::getId).reversed())).collect(Collectors.toList()));
            }
            //科室合作协定方
            List<RecommendPrescriptionVO> relationDoctorPrescriptionVOList = prescriptionVOList.stream().filter(s -> PrescriptionSourceTypeEnum.COOPERATION.getValue().equals(s.getSourceType()) && s.getRelationDoctor() == 1).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(relationDoctorPrescriptionVOList)) {
                //相同按照【推荐权重】【主键ID】 倒序
                result.addAll(relationDoctorPrescriptionVOList.stream().sorted(Comparator.comparing(RecommendPrescriptionVO::getSuggestWeight).reversed().thenComparing(Comparator.comparing(RecommendPrescriptionVO::getId).reversed())).collect(Collectors.toList()));
            }
            //平台协定方
            platformPrescriptionVOList.addAll(prescriptionVOList.stream().filter(s -> PrescriptionSourceTypeEnum.PLATFORM.getValue().equals(s.getSourceType())).collect(Collectors.toList()));
        }
        List<RecommendPrescriptionVO> prescriptionVOS = Stream.of(platformPrescriptionVOList, recommendPrescriptionVOList, recommendedPackageList).filter(list -> CollectionUtil.isNotEmpty(list)).flatMap(List::stream).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(prescriptionVOS)) {
            return result;
        }
        Collections.sort(prescriptionVOS, (o1, o2) -> {
            // 如果两个对象都是推荐处方
            if (PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue().equals(o1.getPrescriptionBusinessType())
                    && PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue().equals(o2.getPrescriptionBusinessType())) {
                // 按 RelationDoctor 排序
                if (!Objects.equals(o1.getRelationDoctor(), o2.getRelationDoctor())) {
                    return o2.getRelationDoctor().compareTo(o1.getRelationDoctor());
                }
                // 按 SuggestWeight 排序
                if (!Objects.equals(o1.getSuggestWeight(), o2.getSuggestWeight())) {
                    return o2.getSuggestWeight().compareTo(o1.getSuggestWeight());
                }
                // 按 Id 排序
                return o2.getId().compareTo(o1.getId());
            }
            // 如果两个对象 SuggestWeight 相等时，套餐优先
            if (Objects.equals(o1.getSuggestWeight(), o2.getSuggestWeight())) {
                // 处理推荐处方和套餐的情况
                if (PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue().equals(o1.getPrescriptionBusinessType())
                        && PrescriptionBusinessTypeEnum.RECOMMENDED_PACKAGE.getValue().equals(o2.getPrescriptionBusinessType())) {
                    return 1; // 推荐处方排在套餐之后
                }
                if (PrescriptionBusinessTypeEnum.RECOMMENDED_PACKAGE.getValue().equals(o1.getPrescriptionBusinessType())
                        && PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue().equals(o2.getPrescriptionBusinessType())) {
                    return -1; // 套餐排在推荐处方之前
                }
                // 如果两者都是套餐或者都是推荐处方，按 Id 排序
                return o2.getId().compareTo(o1.getId());
            }

            // 对于其他情况，先按 SuggestWeight 排序，再按 Id 排序
            int weightComparison = o2.getSuggestWeight().compareTo(o1.getSuggestWeight());
            if (weightComparison != 0) {
                return weightComparison;
            }
            return o2.getId().compareTo(o1.getId());
        });
        result.addAll(prescriptionVOS);
        return result;
    }

    @Override
    public List<RecommendPrescriptionVO> recommendPrescriptionListNew(PrescriptionRecommendSumQueryVO queryVO) {
        if (Objects.equals(switchFlag, YesNoEnum.NO.getValue())) {
            return Collections.emptyList();
        }
        Long ucDoctorId = UserUtil.getUserId();
        queryVO.setUcDoctorId(ucDoctorId);

        return prescriptionRecommendService.selectNewRecomRecommendPrescriptionVO(queryVO);
    }

    @Override
    public PrescriptionVO prescriptionDetailInfo(QueryPrescriptionRequest request) {
        Long ucUserId = UserUtil.getUserId();
        Integer role = UserUtil.getRole();
        String prescriptionSn = request.getPrescriptionSn();
        PrescriptionVO vo = this.queryPrescriptionDetailInfo(prescriptionSn, Boolean.FALSE);
        //各端禁止展示协定方药品
        vo.setPrescriptionSkuList(Collections.emptyList());
        //BD端调用处理
        if (AccountTypeEnum.ASSISTANT.getValue().equals(role) || AccountTypeEnum.DOCTOR_ASSISTANT.getValue().equals(role)) {
            BsUserInfoVO bsUserInfo = ucUserFacadePlus.selectBdByUcUserId(ucUserId);
            if (ObjectUtil.isNull(bsUserInfo)) {
                return vo;
            }
            String key = RedisKeyGenerator.genBdPriceChangeRemindKey(bsUserInfo.getErpId(), vo.getPrescriptionSn(), null);
            vo.setPriceChangeRemindBd(redisTemplate.hasKey(key));
            //有效率赋值
            Map<String, PrescriptionEffectivenessDTO> effectivenessMap = getEffectivenessMap(Sets.newHashSet(vo.getPrescriptionSn()));
            PrescriptionEffectivenessDTO effectivenessDTO = effectivenessMap.get(prescriptionSn);
            if (ObjectUtil.isNull(effectivenessDTO)) {
                vo.setEffectiveRate(StrUtil.EMPTY);
                vo.setEffectiveRateFlag(false);
            } else {
                vo.setEffectiveRate(effectivenessDTO.getEffectiveRate());
                vo.setEffectiveRateFlag(effectivenessDTO.isEffectiveRateFlag());
            }
            //发货制作批次信息和成分信息
            AgreementDeliveryInfoVO agreementDeliveryInfoVO = getAgreementDeliveryInfo(Sets.newHashSet(prescriptionSn)).get(prescriptionSn);
            if (Objects.nonNull(agreementDeliveryInfoVO)) {
                vo.setDeliveryPromptMessage(agreementDeliveryInfoVO.getDeliveryMsg());
                vo.setAgreementStartMakingQuantity(agreementDeliveryInfoVO.getAgreementStartMakingQuantity());
                vo.setThisBatchOrderCountInfo(agreementDeliveryInfoVO.getThisBatchOrderCount());
            }
            vo.setIngredientInfo(Optional.ofNullable(getAgreementIngredientInfo(prescriptionSn)).orElse(Collections.emptyList()));
            vo.setImageInfo(productFeignPlus.getChinesefDefaultImage(vo.getChinesePrescriptionInfo().getDosageType()));
            if (Objects.nonNull(vo.getChinesePrescriptionInfo()) && Objects.nonNull(vo.getChinesePrescriptionInfo().getDosageType())) {
                //剂量类型
                vo.getChinesePrescriptionInfo().setDosageTypeStr(DosageTypeEnum.getNameByType(vo.getChinesePrescriptionInfo().getDosageType()));
            }
            if (PrescriptionSourceTypeEnum.COOPERATION.getValue().equals(vo.getSourceType())) {
                vo.setRelationDoctor(CollectionUtils.isNotEmpty(vo.getSelfRecommendDoctorIds()) && !vo.getSelfRecommendDoctorIds().contains(vo.getSourceUcId()) ? 1 : 0);
            }
        }
        return vo;
    }

    @Override
    public Map<String, List<PrescriptionSimpleVO>> queryPrescriptionRelation(Set<String> prescriptionSnSet) {
        if (CollUtil.isEmpty(prescriptionSnSet)) {
            return MapUtil.empty();
        }
        PrescriptionBusinessRelationRequest relationRequest = new PrescriptionBusinessRelationRequest();
        relationRequest.setBusinessType(PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue());
        relationRequest.setRelationBusinessType(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue());
        relationRequest.setBusinessCodeSet(prescriptionSnSet);
        List<PrescriptionBusinessRelationResponse> responseList = businessRelationService.selectByPrescriptionBusinessRelationRequest(relationRequest);
        if (CollUtil.isEmpty(responseList)) {
            return MapUtil.empty();
        }
        Map<String, List<PrescriptionBusinessRelationResponse>> relationMap = responseList.stream().collect(Collectors.groupingBy(PrescriptionBusinessRelationResponse::getBusinessCode));
        Map<String, List<PrescriptionSimpleVO>> simpleVoMap = MapUtil.newHashMap();

        LambdaQueryWrapper<ChinesePrescriptionInfoEntity> queryWrapper = Wrappers.<ChinesePrescriptionInfoEntity>lambdaQuery()
                .in(ChinesePrescriptionInfoEntity::getPrescriptionSn, responseList.stream().map(PrescriptionBusinessRelationResponse::getRelationBusinessCode).collect(Collectors.toList()));
        List<ChinesePrescriptionInfoEntity> prescriptionInfoEntities = chinesePrescriptionInfoService.list(queryWrapper);
        Map<String, ChinesePrescriptionInfoEntity> prescriptionInfoVOMap = prescriptionInfoEntities.stream().collect(Collectors.toMap(ChinesePrescriptionInfoEntity::getPrescriptionSn, v -> v, (v1, v2) -> v1));
        //协定方发货信息
        Map<String, AgreementDeliveryInfoVO> agreementDeliveryInfoMap = this.getAgreementDeliveryInfo(responseList.stream().map(PrescriptionBusinessRelationResponse::getRelationBusinessCode).collect(Collectors.toSet()));
        for (String prescriptionSn : prescriptionSnSet) {
            List<PrescriptionBusinessRelationResponse> relationList = relationMap.getOrDefault(prescriptionSn, Collections.emptyList());
            if (CollUtil.isEmpty(relationList)) {
                continue;
            }
            List<PrescriptionSimpleVO> simpleVOS = relationList.stream().map(r -> {
                return buildPrescriptionSimpleVO(r, prescriptionInfoVOMap.getOrDefault(r.getRelationBusinessCode(), new ChinesePrescriptionInfoEntity()), agreementDeliveryInfoMap.get(r.getRelationBusinessCode()));
            }).filter(Objects::nonNull).collect(Collectors.toList());
            simpleVoMap.put(prescriptionSn, simpleVOS);
        }
        return simpleVoMap;
    }

    @Override
    public ImportChinesePrescriptionInfoVO importChinesePrescriptionInfo(ImportPrescriptionRequest request) {
        switch (request.getSearchType()) {
            case 1:
                //查协定方
                return searchProtocolPrescription(request);
            case 2:
                //历史处方
                return drMedicationRecomService.getHistoryPrescriptionInfo(request.getSerialNumber());
            case 3:
                //常用方
                return chineseCustomPrescriptionService.getCustomPrescriptionInfo(request.getCommonPrescriptionId());
            default:
                return new ImportChinesePrescriptionInfoVO();
        }
    }

    @Override
    public List<PrescriptionSkuVO> getPrescriptionSkuVO(String prescriptionSn) {
        List<PrescriptionSkuDetailEntity> medicineDetailList = medicineDetailService.queryByPrescriptionSn(prescriptionSn);
        List<PrescriptionSkuVO> PrescriptionSkuVOS = BeanUtil.copyToList(medicineDetailList, PrescriptionSkuVO.class);
        Set<String> skuCodeList = PrescriptionSkuVOS.stream().filter(m -> ObjectUtil.equals(m.getSkuType(), 2))
                .map(PrescriptionSkuVO::getSkuCode)
                .collect(Collectors.toSet());
        //药品上下架状态
        List<ChineseSkuInfoVO> chineseSkuInfoVOS = productFeignPlus.listBySkuCode(skuCodeList);
        if (CollUtil.isNotEmpty(chineseSkuInfoVOS)) {
            chineseSkuInfoVOS.forEach(s -> {
                PrescriptionSkuVOS.forEach(m -> {
                    if (ObjectUtil.equals(s.getSkuCode(), m.getSkuCode())) {
                        m.setSkuState(s.getSkuState());
                    }
                });
            });
        }
        return PrescriptionSkuVOS;
    }

    @Override
    public void addPrescriptionFrequency(String prescriptionSn) {
        LambdaUpdateWrapper<PrescriptionEntity> updateWrapper = new LambdaUpdateWrapper<PrescriptionEntity>();
        updateWrapper.eq(PrescriptionEntity::getPrescriptionSn, prescriptionSn).setSql("`frequency` = `frequency` + 1");
        update(null, updateWrapper);
    }

    @Override
    public Integer queryPrescriptionCount(QueryPrescriptionRequest request) {
        return this.baseMapper.queryPrescriptionCount(request);
    }

    @Override
    public void updateUseStateByPrescriptionSn(ProtocolPrescriptionDTO dto) {
        String prescriptionSn = dto.getPrescriptionSn();
        //校验可否使用
        PrescriptionEntity prescriptionEntity = checkUpdateUseState(dto);
        Boolean isFirstUse = ObjectUtil.equals(prescriptionEntity.getFirstUse(), 0) && ObjectUtil.equals(dto.getUseState(), PrescriptionUseStateEnum.USED.getCode());
        LambdaUpdateWrapper<PrescriptionEntity> updateWrapper = buildUpdateWrapper(prescriptionSn);
        updateWrapper.set(PrescriptionEntity::getUseState, dto.getUseState())
                .set(isFirstUse, PrescriptionEntity::getFirstUse, PrescriptionUseStateEnum.USED.getCode())
                .set(isFirstUse, PrescriptionEntity::getFirstUseTime, DateUtil.getCurrentDate())
                // 使用时更新最新上架时间
                .set(dto.getUseState() == 1, PrescriptionEntity::getLastUseTime, DateUtil.getCurrentDate())
                .set(ObjectUtil.isNotNull(dto.getOperatorUcId()), PrescriptionEntity::getChangedBy, dto.getOperatorUcId());
        this.update(updateWrapper);
        updateEfficientStatusBySku(prescriptionSn);
        // 更新医生合作状态
        updateByDoctorCooperationStatusDTO(dto.getPrescriptionSn());
        //首次使用消息通知
        pushMessage(prescriptionEntity, isFirstUse);
        //首次使用协定方价格变更日志
        dto.setIsFirstUse(isFirstUse);
        logService.pushPrescriptionPriceChangeLog(dto);
    }

    @Override
    public Boolean checkAutomaticGenerateCombination(String prescriptionSn, Long operatorUcId, String operatorName) {
        // 查询协定方
        if (StrUtil.isEmpty(prescriptionSn)) {
            log.info("校验是否自动生成推荐方入参为空");
            return Boolean.FALSE;
        }
        PrescriptionEntity prescriptionEntity = this.queryByPrescriptionSn(prescriptionSn);
        if (ObjectUtil.isEmpty(prescriptionEntity)) {
            log.info("校验是否自动生成推荐方，查询该协定方为空");
            return Boolean.FALSE;
        }
        List<CombinationPrescriptionEntity> list = combinationPrescriptionService.list(Wrappers.<CombinationPrescriptionEntity>lambdaQuery()
                .eq(CombinationPrescriptionEntity::getCombinationPrescriptionName, prescriptionEntity.getPrescriptionName()));
        if (CollUtil.isEmpty(list)) {
            // 生成
            combinationPrescriptionService.insertCombinationFromProtocolPrescriptionList(Collections.singletonList(prescriptionSn), operatorUcId, operatorName);
            return Boolean.TRUE;
        }
        // 名字重复（手动添加的）那也不能生成了
        return Boolean.FALSE;
    }

    /**
     * 首次使用消息通知
     *
     * @param prescriptionEntity
     * @param isFirstUse
     */
    private void pushMessage(PrescriptionEntity prescriptionEntity, Boolean isFirstUse) {
        if (!isFirstUse) {
            return;
        }
        try {
            SkuPolicyDetailVO skuPolicyDetailVO = incentiveManageRemoteApi.queryAgreementSkuPolicy(prescriptionEntity.getPrescriptionSn(), prescriptionEntity.getAgencyId().longValue(), null).getData();
            if (Objects.isNull(skuPolicyDetailVO) || Objects.isNull(skuPolicyDetailVO.getSkuOwnershipVO()) || CollectionUtil.isEmpty(skuPolicyDetailVO.getSkuOwnershipVO().getDoctorInfoList())) {
                log.warn("prescriptionEntity doctor info is null,skuPolicyDetailVO:{}", JSONObject.toJSONString(skuPolicyDetailVO));
                return;
            }
            for (SkuOwnershipVO.DoctorInfo doctorInfo : skuPolicyDetailVO.getSkuOwnershipVO().getDoctorInfoList()) {
                MessagePushHistory message = new MessagePushHistory();
                message.setDoctorId(doctorInfo.getDoctorId());
                message.setContent(String.format("协定方《%s》已上架！请前往问诊-开具处方-协定方进行使用。", prescriptionEntity.getPrescriptionName()));
                message.setTitle("协定方上架提醒");
                message.setIsRead(YesNoEnum.NO.getValue());
                message.setCreatedAt(DateUtil.getCurrentDate());
                message.setType(MessagePushHistory.DINAMIC_INFO);
                pushHistoryDao.save(message);
                log.info("push message to :{},message:{}", doctorInfo.getDoctorId(), JSONObject.toJSONString(message));
                //发送协定方所属医生绑定BD的乐淘消息通知
                BsUserInfoVO bsUserInfoVO = ucUserFacadePlus.selectBDByOldDoctorId(doctorInfo.getDoctorId());
                if (Objects.isNull(bsUserInfoVO)) {
                    log.warn("{}所属的BD信息为空", doctorInfo.getDoctorId());
                    continue;
                }
                Map<String, Long> leTaoUserIdMap = leTaoUserFacade.mapUserIdsByStaffList(Lists.newArrayList(bsUserInfoVO.getErpId())).getData();
                if (Objects.isNull(leTaoUserIdMap) || Objects.isNull(leTaoUserIdMap.get(bsUserInfoVO.getErpId()))) {
                    log.warn("{}所属的乐桃信息为空", bsUserInfoVO.getErpId());
                    continue;
                }
                leTaoReportMsgHandler.sendPrescriptionUpMsg(1, prescriptionEntity.getPrescriptionName(), leTaoUserIdMap.get(bsUserInfoVO.getErpId()));
            }
        } catch (Exception e) {
            log.error("pushMessage error,prescriptionEntity:{}", JSONObject.toJSONString(prescriptionEntity), e);
        }
    }

    @Override
    public void prescriptionLeTaoMsgPushJob() {
        List<PrescriptionVO> prescriptionVOS = this.baseMapper.queryFirstUsedPrescription();
        if (CollectionUtil.isEmpty(prescriptionVOS)) {
            log.warn("invoke prescriptionLeTaoMsgPushJob prescriptionVOS empty");
            return;
        }
        log.info("invoke prescriptionLeTaoMsgPushJob prescriptionVOS:{}", JSONObject.toJSONString(prescriptionVOS));
        Map<String, List<String>> result = Maps.newHashMap();
        List<String> prescriptionUsedBanJobNameList = Arrays.asList(prescriptionUsedBanJobName.split(StrUtil.COMMA));
        for (PrescriptionVO prescriptionVO : prescriptionVOS) {
            SkuPolicyDetailVO skuPolicyDetailVO = incentiveManageRemoteApi.queryAgreementSkuPolicy(prescriptionVO.getPrescriptionSn(), prescriptionVO.getAgencyId().longValue(), null).getData();
            if (Objects.isNull(skuPolicyDetailVO) || Objects.isNull(skuPolicyDetailVO.getSkuOwnershipVO()) || CollectionUtil.isEmpty(skuPolicyDetailVO.getSkuOwnershipVO().getDoctorInfoList())) {
                log.warn("prescriptionEntity doctor info is null,skuPolicyDetailVO:{}", JSONObject.toJSONString(skuPolicyDetailVO));
                return;
            }
            for (SkuOwnershipVO.DoctorInfo doctorInfo : skuPolicyDetailVO.getSkuOwnershipVO().getDoctorInfoList()) {
                BsUserInfoVO bsUserInfoVO = ucUserFacadePlus.selectBDByOldDoctorId(doctorInfo.getDoctorId());
                if (Objects.isNull(bsUserInfoVO)) {
                    continue;
                }
                List<StaffVo> staffVoList = iStaffFeignClient.getAllLeaderByStaffNew(bsUserInfoVO.getErpId()).getData();
                log.info("iStaffFeignClient.getAllLeaderByStaffNew,staffVoList:{}", JSONObject.toJSONString(staffVoList));
                if (CollectionUtil.isEmpty(staffVoList)) {
                    return;
                }
                List<String> staffSnList = staffVoList.stream().filter(s -> !bsUserInfoVO.getErpId().equals(s.getStaffSn()) && !prescriptionUsedBanJobNameList.contains(s.getJobName()))
                        .map(StaffVo::getStaffSn).collect(Collectors.toList());
                for (String staffSn : staffSnList) {
                    List<String> prescriptionNames = result.getOrDefault(staffSn, Lists.newArrayList());
                    prescriptionNames.add(prescriptionVO.getPrescriptionName());
                    result.put(staffSn, prescriptionNames);
                }
            }
        }
        if (CollectionUtil.isEmpty(result)) {
            return;
        }
        log.info("invoke prescriptionLeTaoMsgPushJob result:{}", JSONObject.toJSONString(result));
        Map<String, Long> leTaoUserIdMap = leTaoUserFacade.mapUserIdsByStaffList(result.keySet().stream().collect(Collectors.toList())).getData();
        result.forEach((erpId, prescriptionNameList) -> {
            if (Objects.nonNull(leTaoUserIdMap) && Objects.nonNull(leTaoUserIdMap.get(erpId))) {
                leTaoReportMsgHandler.sendPrescriptionUpMsg(2, String.join("<br/>", prescriptionNameList), leTaoUserIdMap.get(erpId));
            }
        });
    }

    @Override
    public ProtocolPrescriptionCheckVO checkBeforeUpdateUseStateByPrescriptionSn(ProtocolPrescriptionDTO dto) {
        ProtocolPrescriptionCheckVO vo = new ProtocolPrescriptionCheckVO();
        vo.setResult(true);
        vo.setMessage(CHECK_MESSAGE);
        String prescriptionSn = dto.getPrescriptionSn();
        //校验可否使用
        PrescriptionEntity prescriptionEntity = checkUpdateUseState(dto);

        // 新增校验是否维护政策逻辑 @Since 2025-2-11 新收入模式
        if (!recomUtil.checkPolicyExist(prescriptionEntity)) {
            log.warn("政策尚未维护 请先维护协定方政策 checkBeforeUpdateUseStateByPrescriptionSn,policy is null,prescriptionSn:{}", prescriptionSn);
            vo.setResult(false);
            vo.setMessage("政策尚未维护 请先维护协定方政策");
            return vo;
        }

        List<PrescriptionSkuDetailEntity> skuDetailList = medicineDetailService.queryByPrescriptionSn(prescriptionSn);
        if (CollUtil.isEmpty(skuDetailList)) {
            return vo;
        }
        // 校验上下架
        Set<String> skuCodeSet = skuDetailList.stream().map(PrescriptionSkuDetailEntity::getSkuCode).collect(Collectors.toSet());
        List<ChineseSkuInfoVO> chineseSkuInfoVOS = getChineseSkuInfoVOS(skuCodeSet);
        List<ChineseSkuInfoVO> downSku = getDownSkuInfo(chineseSkuInfoVOS);
        vo.setShelfOffMessage(getShelfOffMessage(downSku));
        Map<String, Long> skuInfoVOMap = chineseSkuInfoVOS.stream().collect(Collectors.toMap(ChineseSkuInfoVO::getSkuCode, ChineseSkuInfoVO::getMedicineId));

        Set<String> downSkuCodeSet = downSku.stream().map(ChineseSkuInfoVO::getSkuCode).collect(Collectors.toSet());
        log.info("checkBeforeUpdateUseStateByPrescriptionSn findDownSku={}", downSku);

        // 校验库存
        List<PrescriptionSkuDetailEntity> skuDetailEntityList = new ArrayList<>();
        for (PrescriptionSkuDetailEntity skuDetailEntity : skuDetailList) {
            if (downSkuCodeSet.contains(skuDetailEntity.getSkuCode())) {
                // 去除已下架的查库存
                log.info("checkBeforeUpdateUseStateByPrescriptionSn 去除下架信息:{}", skuDetailEntity.getSkuCode());
                continue;
            }
            if (skuInfoVOMap.get(skuDetailEntity.getSkuCode()) == null) {
                // 异常数据，未查询到信息的
                log.error("checkBeforeUpdateUseStateByPrescriptionSn 未找到medicineId:{}", skuDetailEntity.getSkuCode());
                continue;
            }
            skuDetailEntityList.add(skuDetailEntity);
        }
        Set<String> stockLackNames = this.checkStockIsOk(skuDetailEntityList, (long) prescriptionEntity.getAgencyId(), skuInfoVOMap);
        vo.setStockLackMessage(getStockLackMessage(stockLackNames));
        if (StrUtil.isNotEmpty(vo.getStockLackMessage()) || StrUtil.isNotEmpty(vo.getShelfOffMessage())) {
            vo.setResult(false);
        }
        if (vo.getResult()) {
            vo.setMessage(null);
        }
        return vo;
    }

    private String getStockLackMessage(Set<String> stockLackNames) {
        if (CollectionUtil.isEmpty(stockLackNames)) {
            return null;
        }
        StringBuilder sb = new StringBuilder().append("库存不足：");
        for (String skuName : stockLackNames) {
            sb.append(skuName).append("、");
        }
        return sb.toString().substring(0, sb.length() - 1);
    }

    private String getShelfOffMessage(List<ChineseSkuInfoVO> downSku) {
        if (CollectionUtil.isEmpty(downSku)) {
            return null;
        }
        StringBuilder sb = new StringBuilder().append("已下架：");
        for (ChineseSkuInfoVO chineseSkuInfoVO : downSku) {
            sb.append(chineseSkuInfoVO.getSkuName()).append("、");
        }
        return sb.toString().substring(0, sb.length() - 1);
    }

    /**
     * 进行开方前的库存校验
     * <p> 请自行将单位转换为 毫克 </>
     *
     * @param skuDetailEntities 药材id和克数
     * @param skuInfoVOMap
     * @return 库存不足的药材
     * @author liuqiuyi
     * @date 2022/12/20 16:19
     */
    public Set<String> checkStockIsOk(List<PrescriptionSkuDetailEntity> skuDetailEntities, Long agencyId, Map<String, Long> skuInfoVOMap) {
        if (CollectionUtil.isEmpty(skuDetailEntities)) {
            return Sets.newHashSet();
        }
        // 1.获取医生所属的互联网医院id
        Long storeId = mallServicePlus.getStoreIdByAgencyId(agencyId);
        // 2.获取店铺默认的配送优先级
        List<Long> storeDefaultDeliveryList = mallServicePlus.getStoreDefaultDelivery(storeId);
        // 3.获取店铺下sku所属供应商的库存
        Set<Long> medicineIdList = skuDetailEntities.stream().map(i -> skuInfoVOMap.get(i.getSkuCode())).collect(Collectors.toSet());
        Set<String> medicineNameList = skuDetailEntities.stream().map(PrescriptionSkuDetailEntity::getSkuName).collect(Collectors.toSet());
        Map<Long, Map<Long, BigDecimal>> supplierIdMedicineIdStockNumMap = mallServicePlus.queryStoreSku(storeId, medicineIdList, storeDefaultDeliveryList);
        if (CollectionUtil.isEmpty(supplierIdMedicineIdStockNumMap)) {
            log.info("药材未找到符合要求的供应商，店铺id：{}，药材id为：{}，店铺的默认配送供应商为：{}", storeId, medicineIdList, storeDefaultDeliveryList);
            return medicineNameList;
        }
        // 4.循环筛选出没有库存的
        Set<Long> noStockMedicineIdList = Sets.newHashSet();
        Set<String> noStockSkuNameList = Sets.newHashSet();
        Iterator<Map.Entry<Long, Map<Long, BigDecimal>>> entryIterator = supplierIdMedicineIdStockNumMap.entrySet().iterator();
        while (entryIterator.hasNext()) {
            Map.Entry<Long, Map<Long, BigDecimal>> entry = entryIterator.next();

            Map<Long, BigDecimal> medicineIdStockNumMap = entry.getValue();
            skuDetailEntities.forEach(skuDetailEntity -> {
                // 如果供应商下没有这个药材的库存信息，或者需要的库存大于实际库存
                Long medicineId = skuInfoVOMap.get(skuDetailEntity.getSkuCode());
                if (!medicineIdStockNumMap.containsKey(medicineId) || NumberUtil.isGreater(skuDetailEntity.getSkuNum().multiply(new BigDecimal(1000)), medicineIdStockNumMap.get(medicineId))) {
                    log.info("需要开具的药材库存不足。开具的药材信息：{}，供应商id为：{}，供应商库存信息为：{}", JSON.toJSONString(skuDetailEntity), entry.getKey(), JSON.toJSONString(medicineIdStockNumMap));
                    noStockMedicineIdList.add(medicineId);
                    noStockSkuNameList.add(skuDetailEntity.getSkuName());
                }
            });
            // 如果每次循环完成后，没有库存不满足的，则不需要进行下一次轮询
            if (CollectionUtil.isEmpty(noStockMedicineIdList)) {
                return noStockSkuNameList;
            }
            // 如果存在下一次轮询，则清除本次轮询判断的结果
            if (entryIterator.hasNext()) {
                noStockMedicineIdList.clear();
            }
        }
        return noStockSkuNameList;
    }

    /**
     * 更新医生合作状态
     *
     * @param prescriptionSn
     */
    public void updateByDoctorCooperationStatusDTO(String prescriptionSn) {
        PrescriptionEntity p = this.getOne(new LambdaQueryWrapper<PrescriptionEntity>().eq(PrescriptionEntity::getPrescriptionSn, prescriptionSn).last("LIMIT 1"));
        if (!Objects.equals(p.getUseState(), 1)) return;
        QueryAgreementSkuPolicyRequest queryAgreementSkuPolicyRequest = QueryAgreementSkuPolicyRequest.builder()
                .skuCode(prescriptionSn).agencyId(Long.valueOf(p.getAgencyId())).build();
        List<QueryAgreementSkuPolicyRequest> policyRequests = Collections.singletonList(queryAgreementSkuPolicyRequest);
        //政策信息查询
        List<SkuPolicyDetailVO> skuPolicyDetailVOS = productFeignPlus.listAgreementSkuPolicy(policyRequests);
        Map<String, SkuPolicyDetailVO> stringSkuPolicyDetailVOMap = Optional.ofNullable(skuPolicyDetailVOS).orElse(Collections.emptyList())
                .stream().collect(Collectors.toMap(SkuPolicyDetailVO::getSkuCode, i -> i, (k1, k2) -> k1));
        SkuPolicyDetailVO skuPolicyDetailVO = stringSkuPolicyDetailVOMap.get(prescriptionSn);
        if (Objects.isNull(skuPolicyDetailVO) || Objects.isNull(skuPolicyDetailVO.getSkuOwnershipVO()) || CollectionUtils.isEmpty(skuPolicyDetailVO.getSkuOwnershipVO().getDoctorInfoList())) {
            return;
        }
        DoctorCooperationStatusDTO doctorCooperationStatusDTO = new DoctorCooperationStatusDTO();
        doctorCooperationStatusDTO.setUcDoctorId(skuPolicyDetailVO.getSkuOwnershipVO().getDoctorInfoList().get(0).getUcDoctorId());
        String message = doctorFacadePlus.updateByDoctorCooperationStatusDTO(doctorCooperationStatusDTO);
        if (StringUtil.isNotEmpty(message)) {
            throw new com.drstrong.health.common.exception.BusinessException(message);
        }
    }

    @Override
    public void updateSourceUcIdByPrescriptionSn(ProtocolPrescriptionDTO dto) {
        String prescriptionSn = dto.getPrescriptionSn();
        PrescriptionDraftEntity prescriptionDraftEntity = prescriptionDraftService.getLastByprescriptionSn(prescriptionSn);
        Long sourceUcId = null;
        if (Objects.nonNull(prescriptionDraftEntity) && ObjectUtil.notEqual(prescriptionDraftEntity.getAuditStatus(), PrescriptionAuditStatusEnum.DOCTOR_AUDIT_PASS.getValue())) {
            //快照信息
            sourceUcId = prescriptionDraftEntity.getSourceUcId();
        } else {
            PrescriptionEntity prescriptionEntity = queryByPrescriptionSn(prescriptionSn);
            sourceUcId = prescriptionEntity.getSourceUcId();
        }
        if (ObjectUtil.hasEmpty(prescriptionSn, sourceUcId)) {
            log.warn("修改处方来源人ucId参数不能为空prescriptionSn:{}, sourceUcId:{}", prescriptionSn, sourceUcId);
            return;
        }
        LambdaUpdateWrapper<PrescriptionEntity> updateWrapper = buildUpdateWrapper(prescriptionSn);
        updateWrapper.eq(PrescriptionEntity::getSourceType, PrescriptionSourceTypeEnum.COOPERATION.getValue())
                .set(PrescriptionEntity::getSourceUcId, sourceUcId)
                .set(ObjectUtil.isNotNull(dto.getOperatorUcId()), PrescriptionEntity::getChangedBy, dto.getOperatorUcId());
        this.update(updateWrapper);
    }

    @Override
    public void association(String prescriptionSn, String associationId) {
        if (StrUtil.isNotEmpty(associationId)) {
            PrescriptionVO prescriptionDetailInfo = prescriptionService.queryPrescriptionDetailInfo(associationId, Boolean.FALSE);
            if (ObjectUtil.equals(prescriptionDetailInfo.getEfficientStatus(), PrescriptionEfficientStatusEnum.INVALID.getValue()) && ObjectUtil.equals(prescriptionDetailInfo.getUseState(), PrescriptionUseStateEnum.NOT_USED.getCode())) {
                throw new BusinessException(BaseExceptionCodes.FAILED, "所关联的协定方未使用或已无效");
            }
        }
        PrescriptionEntity prescriptionEntity = queryByPrescriptionSn(prescriptionSn);
        if (Objects.nonNull(prescriptionEntity)) {
            baseMapper.associationById(prescriptionEntity.getId(), associationId);
        } else {
            PrescriptionDraftEntity prescriptionDraftEntity = prescriptionDraftService.getLastByprescriptionSn(prescriptionSn);
            prescriptionDraftService.associationById(prescriptionDraftEntity.getId(), associationId);
        }
    }

    @Override
    public String updateZbProductCode(MultipartFile file) throws IOException, InvalidFormatException {
        if (file == null) {
            log.error("updateZbProductCode file is null");
            return "updateZbProductCode file is null";
        }

        // 读取文件到workbook,并关闭文件流
        log.info("updateZbProductCode start read file ...");
        InputStream is = file.getInputStream();
        Workbook wb = WorkbookFactory.create(is);
        is.close();

        // 解析workbook内容为实体
        log.info("updateZbProductCode parse file to list ...");
        List<UpdateZbProductCodeBO> list = this.parseToList(wb);

        // 处理更新
        String message = handleUpdateZbProductCode(list);
        log.info("updateZbProductCode message={}", message);
        return message;
    }

    private String handleUpdateZbProductCode(List<UpdateZbProductCodeBO> list) {
        String message = "";
        if (CollectionUtil.isEmpty(list)) {
            return null;
        }

        StringBuilder notFoundMessage = new StringBuilder();
        StringBuilder unMatchMessage = new StringBuilder();
        Set<Long> idSet = list.stream().map(UpdateZbProductCodeBO::getId).collect(Collectors.toSet());
        AssertUtils.notTrue(idSet.size() != list.size(), "存在重复ID, 请检查文件内容");
        List<PrescriptionEntity> prescriptionEntities = this.listByIds(idSet);
        List<PrescriptionEntity> updatePrescriptionEntities = new ArrayList<>();
        Map<Long, PrescriptionEntity> map = prescriptionEntities.stream().collect(Collectors.toMap(PrescriptionEntity::getId, Function.identity()));
        for (UpdateZbProductCodeBO updateZbProductCodeBO : list) {
            PrescriptionEntity prescriptionEntity = map.get(updateZbProductCodeBO.getId());
            // 过滤掉未查询到的数据
            if (prescriptionEntity == null) {
                notFoundMessage.append(updateZbProductCodeBO.getId()).append("、");
                continue;
            }
            // 过滤掉不匹配的数据
            if (!updateZbProductCodeBO.getName().equals(prescriptionEntity.getPrescriptionName())) {
                unMatchMessage.append(updateZbProductCodeBO.getId()).append("、");
                continue;
            }
            prescriptionEntity.setZbProductCode(updateZbProductCodeBO.getCode()).setChangedAt(LocalDateTime.now());
            updatePrescriptionEntities.add(prescriptionEntity);
        }
        if (CollectionUtils.isNotEmpty(updatePrescriptionEntities)) {
            this.updateBatchById(updatePrescriptionEntities);
        }
        log.info("开始批量更新中宝成品编码字段,size={}", updatePrescriptionEntities.size());
        if (notFoundMessage.length() > 1) {
            notFoundMessage.append("以上这些ID未查询到 ");
        }
        if (unMatchMessage.length() > 1) {
            unMatchMessage.append("以上这些ID协定方名称不匹配 ");
        }
        log.info("已成功更新数量：{}, notFoundMessage = {}, unMatchMessage = {}", updatePrescriptionEntities.size(), notFoundMessage, unMatchMessage);
        return "已成功更新数量：" + updatePrescriptionEntities.size() + "," + notFoundMessage.toString() + unMatchMessage.toString();
    }

    private List<UpdateZbProductCodeBO> parseToList(Workbook wb) {
        Sheet sheet = wb.getSheetAt(0);
        // 获取文件的总行数(长度)
        int rowLength = sheet.getLastRowNum();

        List<UpdateZbProductCodeBO> list = new ArrayList<>();
        // 迭代文件，读取文件内容
        for (int rowNum = 1; rowNum <= rowLength; rowNum++) {
            Row row = sheet.getRow(rowNum);
            Cell nameCell = row.getCell(1);
            if (nameCell == null || StrUtil.isEmpty(row.getCell(1).getStringCellValue())) {
                break;
            }
            Cell codeCell = row.getCell(2);
            Cell idCell = row.getCell(0);
            long id = (long) idCell.getNumericCellValue();
            // String id = idCell.getStringCellValue();
            String name = nameCell.getStringCellValue();
            String code = codeCell.getStringCellValue();
            log.info("id = {},name={},code={}", id, name, code);
            if (StrUtil.isNotEmpty(name) && StrUtil.isNotEmpty(code)) {
                list.add(new UpdateZbProductCodeBO(id, name, code));
            }
        }
        return list;
    }

    @Override
    public List<AgreementPrescriptionResponse> queryByAgreementRequest(QueryAgreementRequest queryAgreementRequest) {
        Ensure.that(queryAgreementRequest).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        return getBaseMapper().queryByAgreementRequest(queryAgreementRequest);
    }

    @Override
    public Map<String, String> batchQueryXdfName(List<String> prescriptionSnList) {
        if (CollUtil.isEmpty(prescriptionSnList)) {
            return MapUtil.empty();
        }
        List<PrescriptionEntity> prescriptionEntityList = this.list(Wrappers.<PrescriptionEntity>lambdaQuery()
                .in(PrescriptionEntity::getPrescriptionSn, prescriptionSnList)
                .select(PrescriptionEntity::getPrescriptionSn, PrescriptionEntity::getPrescriptionName));
        if (CollUtil.isNotEmpty(prescriptionEntityList)) {
            return prescriptionEntityList.stream().collect(Collectors.toMap(PrescriptionEntity::getPrescriptionSn, PrescriptionEntity::getPrescriptionName, (v1, v2) -> v1));
        }
        return MapUtil.empty();
    }

    @Override
    public Map<String, String> batchQueryXdfImage(List<String> prescriptionSnList) {
        if (CollUtil.isEmpty(prescriptionSnList)) {
            return MapUtil.empty();
        }
        Map<String, String> result = Maps.newHashMap();
        List<ChinesePrescriptionInfoEntity> chinesePrescriptionInfoEntityList = chinesePrescriptionInfoMapper.selectList(new LambdaQueryWrapper<ChinesePrescriptionInfoEntity>().in(ChinesePrescriptionInfoEntity::getPrescriptionSn, prescriptionSnList));
        Map<Integer, String> chinesefDefaultImage = productFeignPlus.getChinesefDefaultImage();
        for (ChinesePrescriptionInfoEntity chinesePrescriptionInfoEntity : chinesePrescriptionInfoEntityList) {
            result.put(chinesePrescriptionInfoEntity.getPrescriptionSn(), chinesefDefaultImage.get(chinesePrescriptionInfoEntity.getDosageType()));
        }
        return result;
    }

    private PrescriptionEntity checkUpdateUseState(ProtocolPrescriptionDTO dto) {
        String prescriptionSn = dto.getPrescriptionSn();
        log.info("修改处方使用状态,prescriptionSn:{},useState:{}", prescriptionSn, dto.getUseState());
        com.naiterui.ehp.bp.support.utils.AssertUtils.notTrue(StrUtil.isEmpty(prescriptionSn), "处方编号不能为空");
        PrescriptionUseStateEnum.getByCode(dto.getUseState());
        PrescriptionEntity prescriptionEntity = queryByPrescriptionSn(prescriptionSn);
        if (Objects.isNull(prescriptionEntity)) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "协定方未审核通过，无法使用");
        }
        com.naiterui.ehp.bp.support.utils.AssertUtils.notNull(prescriptionEntity, "处方不存在");
        if (ObjectUtil.equals(dto.getUseState(), PrescriptionUseStateEnum.USED.getCode())) {
            if (ObjectUtil.equals(prescriptionEntity.getEfficientStatus(), PrescriptionEfficientStatusEnum.INVALID.getValue())) {
                throw new BusinessException(BaseExceptionCodes.FAILED, "协定方已失效，无法使用");
            }
        }
        //合作类型的协定方没有政策维护不允许使用
//        if (ObjectUtil.equals(prescriptionEntity.getSourceType(), PrescriptionSourceTypeEnum.COOPERATION.getValue()) &&
//                ObjectUtil.equals(PrescriptionUseStateEnum.USED.getCode(), dto.getUseState())) {
//            SkuPolicyDetailVO skuPolicyDetailVO = productFeignPlus.queryAgreementSkuPolicy(prescriptionSn, Long.valueOf(prescriptionEntity.getAgencyId()));
//            if (ObjectUtil.isNull(skuPolicyDetailVO) || ObjectUtil.isNull(skuPolicyDetailVO.getSkuOwnershipVO())) {
//                throw new BusinessException(BaseExceptionCodes.FAILED, "没有政策维护不可使用");
//            }
//        }
        // 新增校验是否维护政策逻辑 @Since 2025-2-11 新收入模式
        if (!recomUtil.checkPolicyExist(prescriptionEntity)) {
            log.error("政策尚未维护 请先维护协定方政策 checkBeforeUpdateUseStateByPrescriptionSn,policy is null,prescriptionSn:{}", prescriptionSn);
            throw new BusinessException(BaseExceptionCodes.FAILED, "没有政策维护不可使用");
        }
        return prescriptionEntity;
    }

    private List<DiagnosisVO> buildDiagnosisVOList(List<PrescriptionDiagnosisEntity> prescriptionDiagnosisEntityList, Integer diagnosisType) {
        if (CollectionUtils.isEmpty(prescriptionDiagnosisEntityList)) {
            return Lists.newArrayList();
        }
        return prescriptionDiagnosisEntityList.stream().filter(s -> diagnosisType.equals(s.getDiagnosisType())).map(s -> {
            return DiagnosisVO.builder()
                    .id(s.getDiagnosisId())
                    .name(s.getDiagnosisName())
                    .build();
        }).collect(Collectors.toList());
    }

    private ImportChinesePrescriptionInfoVO searchProtocolPrescription(ImportPrescriptionRequest request) {
        ImportChinesePrescriptionInfoVO vo = new ImportChinesePrescriptionInfoVO();
        PrescriptionVO prescriptionVO = this.queryPrescriptionDetailInfo(request.getPrescriptionSn(), Boolean.FALSE);
        if (ObjectUtil.isNull(prescriptionVO)) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "协定方不存在");
        }
        if (ObjectUtil.notEqual(prescriptionVO.getEfficientStatus(), PrescriptionEfficientStatusEnum.EFFECTIVE.getValue())) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "协定方已下架");
        }
        if (ObjectUtil.notEqual(prescriptionVO.getUseState(), PrescriptionUseStateEnum.USED.getCode())) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "协定方已下架");
        }
        UsageDosageVO usageDosage = prescriptionVO.getUsageDosage();
        ChinesePrescriptionInfoVO chinesePrescriptionInfo = prescriptionVO.getChinesePrescriptionInfo();
        ChineseUsageDosageVO chineseUsageDosageVO = BeanUtil.copyProperties(usageDosage, ChineseUsageDosageVO.class);
        chineseUsageDosageVO.setMode(usageDosage.getUsageMethod());
        chineseUsageDosageVO.setTakeTime(usageDosage.getUsageTime());
        DoctorVO doctorVO = new DoctorVO();
        if (ObjectUtil.equals(prescriptionVO.getSourceType(), PrescriptionSourceTypeEnum.DOCTOR.getValue())) {
            doctorVO = doctorFacadePlus.selectByUcDoctorId(prescriptionVO.getSourceUcId());
        }
        AgreementDeliveryInfoVO agreementDeliveryInfoVO = Optional.ofNullable(this.getAgreementDeliveryInfo(Sets.newHashSet(prescriptionVO.getPrescriptionSn()))).orElse(Maps.newHashMap()).get(prescriptionVO.getPrescriptionSn());
        vo = ImportChinesePrescriptionInfoVO.builder()
                .prescriptionId(prescriptionVO.getId())
                .prescriptionSn(prescriptionVO.getPrescriptionSn())
                .prescriptionName(prescriptionVO.getPrescriptionName())
                .dosageType(chinesePrescriptionInfo.getDosageType())
                .dosageTypeStr(DosageTypeEnum.getNameByType(chinesePrescriptionInfo.getDosageType()))
                .usageDosage(chineseUsageDosageVO)
                .prescriptionAmount(chinesePrescriptionInfo.getPrice())
                .taboo(chinesePrescriptionInfo.getPrescriptionTabooInfo())
                .recommendReason(chinesePrescriptionInfo.getRecomReason())
                .sourceRemark(chinesePrescriptionInfo.getSourceRemark())
                .prescriptionType(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue())
                .prescriptionBusinessType(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())
                .agencyId(prescriptionVO.getAgencyId())
                .sourceType(prescriptionVO.getSourceType())
                .efficientStatus(prescriptionVO.getEfficientStatus())
                .frequency(prescriptionVO.getFrequency())
                .efficacy(Optional.ofNullable(chinesePrescriptionInfo).map(ChinesePrescriptionInfoVO::getEfficacy).orElse(StrUtil.EMPTY))
                .indications(Optional.ofNullable(chinesePrescriptionInfo).map(ChinesePrescriptionInfoVO::getIndications).orElse(StrUtil.EMPTY))
                .diagnoses(buildImportChinesePrescriptionDiagnosis(prescriptionVO.getPrescriptionDiagnosisList(), DiagnosisConstant.CHINESE_DIAGNOSIS))
                .westernDiagnoses(buildImportChinesePrescriptionDiagnosis(prescriptionVO.getPrescriptionDiagnosisList(), DiagnosisConstant.DIAGNOSIS))
                .bibliography(Optional.ofNullable(chinesePrescriptionInfo).map(ChinesePrescriptionInfoVO::getBibliography).orElse(Collections.emptyList()))
                .doctorName(Optional.ofNullable(doctorVO).map(DoctorVO::getName).orElse(StrUtil.EMPTY))
                .title(doctorVO.getAcademicTitle())
                .hospitalName(doctorVO.getHospitalName())
                .visibleMyself(prescriptionVO.getOneselfVisibleFlag() == 1 && AccountTypeEnum.DOCTOR.getValue().equals(request.getRoleId()) && prescriptionVO.getSourceUcId().equals(request.getUcDoctorId()))
                .ingredientInfo(Optional.ofNullable(getAgreementIngredientInfo(prescriptionVO.getPrescriptionSn())).orElse(Collections.emptyList()))
                .diagnosisSpecialType((protocolDiagnosisSpecialList.contains(prescriptionVO.getPrescriptionSn())) ? 1 : 0)
                .syndromeSpecialType((protocolSyndromeSpecialList.contains(prescriptionVO.getPrescriptionSn())) ? 1 : 0)
                .build();
        if (Objects.nonNull(agreementDeliveryInfoVO)) {
            vo.setDeliveryPromptMessage(agreementDeliveryInfoVO.getDeliveryMsg());
            vo.setAgreementStartMakingQuantity(agreementDeliveryInfoVO.getAgreementStartMakingQuantity());
            vo.setThisBatchOrderCountInfo(agreementDeliveryInfoVO.getThisBatchOrderCount());
        }

        // 处理协定方处方开具数
        ChinesePrescriptionInfoEntity prescriptionInfo = chinesePrescriptionInfoService.queryByPrescriptionSn(request.getPrescriptionSn());
        if (prescriptionInfo != null && prescriptionInfo.getBaseFrequencyNum() != null) {
            vo.setFrequency(vo.getFrequency() + prescriptionInfo.getBaseFrequencyNum());
        }

        // 处理协定方有效率
        vo.setEffectiveRate(prescriptionRecommendHandler.getEffectivenessByPrescriptionSn(request.getPrescriptionSn()));

        // 处理协定方医生开具数
        vo.setDoctorUseNum(prescriptionRecommendHandler.getDoctorUseNumProtocol(request.getPrescriptionSn(), prescriptionInfo.getDoctorUseNum()));

        if (DosageTypeEnum.DISPENSING_GRANULES.getType().equals(vo.getDosageType())) {
            vo.setIconInfo(aggreementDispensingGranulesIcon);
        } else if (DosageTypeEnum.PILLS.getType().equals(vo.getDosageType())) {
            vo.setIconInfo(aggreementPillsIcon);
        } else if (DosageTypeEnum.PULVIS.getType().equals(vo.getDosageType())) {
            vo.setIconInfo(aggreementPulvisIcon);
        }
        return vo;
    }

    private List<DiagnosisVO> buildImportChinesePrescriptionDiagnosis(List<PrescriptionDiagnosisVO> prescriptionDiagnosisVOS, Integer diagnosisType) {
        if (ObjectUtil.isNull(diagnosisType) || CollUtil.isEmpty(prescriptionDiagnosisVOS)) {
            return Collections.emptyList();
        }
        List<DiagnosisVO> collect = prescriptionDiagnosisVOS.stream().filter(d -> ObjectUtil.equals(diagnosisType, d.getDiagnosisType()))
                .map(d -> {
                    return DiagnosisVO.builder().id(d.getDiagnosisId()).name(d.getDiagnosisName()).diagnosisType(d.getDiagnosisType()).build();
                }).collect(Collectors.toList());
        return collect;
    }

    private PrescriptionSimpleVO buildPrescriptionSimpleVO(PrescriptionBusinessRelationResponse relationResponse, ChinesePrescriptionInfoEntity prescriptionInfo, AgreementDeliveryInfoVO agreementDeliveryInfo) {
        if (prescriptionInfo == null || StringUtil.isEmpty(prescriptionInfo.getPrescriptionSn())) {
            return null;
        }

        PrescriptionSimpleVO simpleVO = new PrescriptionSimpleVO();
        simpleVO.setPrescriptionSn(relationResponse.getPrescriptionSn());
        simpleVO.setPrescriptionName(relationResponse.getPrescriptionName());
        simpleVO.setRelationBusinessCode(relationResponse.getRelationBusinessCode());
        simpleVO.setNum(relationResponse.getRelationNum());
        simpleVO.setPrice(BigDecimalUtil.F2Y(Optional.ofNullable(prescriptionInfo).map(ChinesePrescriptionInfoEntity::getPrice).orElse(0L)));
        //剂量类型
        simpleVO.setDosageTypeStr(simpleVO.getDosageTypeStr());
        if (Objects.nonNull(agreementDeliveryInfo)) {
            simpleVO.setDeliveryPromptMessage(agreementDeliveryInfo.getDeliveryMsg());
            simpleVO.setAgreementStartMakingQuantity(agreementDeliveryInfo.getAgreementStartMakingQuantity());
            simpleVO.setThisBatchOrderCountInfo(agreementDeliveryInfo.getThisBatchOrderCount());
        }
        if (null != prescriptionInfo) {
            PrescriptionEntity prescriptionEntity = prescriptionService.queryByPrescriptionSn(prescriptionInfo.getPrescriptionSn());
            if (ObjectUtil.isNull(prescriptionEntity)) {
                return null;
            }
            PrescriptionEntity.UsageDosage usageDosage = prescriptionEntity.getUsageDosage();
            if (null != usageDosage) {
                ChineseUsageDosageVO chineseUsageDosageVO = BeanUtil.copyProperties(usageDosage, ChineseUsageDosageVO.class);
                chineseUsageDosageVO.setMode(usageDosage.getUsageMethod());
                chineseUsageDosageVO.setTakeTime(usageDosage.getUsageTime());
                simpleVO.setChineseUsageDosage(chineseUsageDosageVO);
                simpleVO.setUsageDosage(BeanUtil.copyProperties(usageDosage, UsageDosageVO.class));
            }
        }
        return simpleVO;
    }

    /**
     * 根据诊断查询协定方模版信息
     *
     * @return: 返回的仅仅为自研的合作协定方和平台协定方
     */
    private List<RecommendPrescriptionVO> queryRecommendProtocolPrescription(List<Diagnosis> diagnoses, Long doctorId, Long ucDoctorId) {
        if (CollUtil.isEmpty(diagnoses)) {
            return Collections.emptyList();
        }
        List<Long> diagnosisIdList = diagnoses.stream().map(Diagnosis::getId).collect(Collectors.toList());
        List<Integer> agencyIdList = new ArrayList<>();
        // 获取医生互联网医院id
        Integer doctorAgencyId = cmsRecordAgencyImpl.getDoctorAgencyId(doctorId);
        agencyIdList.add(doctorAgencyId);
        List<RecommendPrescriptionVO> prescriptionVOList = this.baseMapper.queryRecommendProtocolPrescription(diagnosisIdList, agencyIdList, ucDoctorId);
        if (CollUtil.isNotEmpty(prescriptionVOList)) {
            //有效率赋值
            Set<String> prescriptionSnList = prescriptionVOList.stream().map(RecommendPrescriptionVO::getPrescriptionSn).collect(Collectors.toSet());
            //协定方发货信息
            Map<String, AgreementDeliveryInfoVO> agreementDeliveryInfoMap = this.getAgreementDeliveryInfo(prescriptionSnList);
            Map<String, PrescriptionEffectivenessDTO> effectivenessMap = getEffectivenessMap(prescriptionSnList);
            prescriptionVOList.forEach(p -> {
                AgreementDeliveryInfoVO agreementDeliveryInfoVO = agreementDeliveryInfoMap.get(p.getPrescriptionSn());
                if (Objects.nonNull(agreementDeliveryInfoVO)) {
                    p.setDeliveryPromptMessage(agreementDeliveryInfoVO.getDeliveryMsg());
                    p.setAgreementStartMakingQuantity(agreementDeliveryInfoVO.getAgreementStartMakingQuantity());
                    p.setThisBatchOrderCountInfo(agreementDeliveryInfoVO.getThisBatchOrderCount());
                }
                PrescriptionEffectivenessDTO effectivenessDTO = effectivenessMap.get(p.getPrescriptionSn());
                if (ObjectUtil.isNull(effectivenessDTO)) {
                    p.setEffectiveRate(StrUtil.EMPTY);
                    p.setEffectiveRateFlag(false);
                } else {
                    p.setEffectiveRate(effectivenessDTO.getEffectiveRate());
                    p.setEffectiveRateFlag(effectivenessDTO.isEffectiveRateFlag());
                }
                p.setTotalAmount(String.valueOf(BigDecimalUtil.F2Y(p.getPrice())));
                if (ObjectUtil.equals(p.getSourceType(), PrescriptionSourceTypeEnum.COOPERATION.getValue())) {
                    p.setOwner(ObjectUtil.equals(ucDoctorId, p.getSourceUcId()) ? 1 : 0);
                }
                if (p.getOwner() == 0 && CollectionUtil.isNotEmpty(p.getSelfRecommendDoctorUcId()) && p.getSelfRecommendDoctorUcId().contains(ucDoctorId.intValue())) {
                    //科室合作协定方
                    p.setRelationDoctor(1);
                }
            });
        }
        return prescriptionVOList;
    }

    private Map<String, PrescriptionEffectivenessDTO> getEffectivenessMap(Set<String> prescriptionSnList) {
        List<PrescriptionEffectivenessDTO> prescriptionEffectivenessDTOS = cmsFeignClient.getPrescriptionEffectivenessRateByPrescriptionSn(prescriptionSnList);
        Map<String, PrescriptionEffectivenessDTO> prescriptionEffectivenessDTOMap = Optional.ofNullable(prescriptionEffectivenessDTOS).orElse(Collections.emptyList()).stream()
                .collect(Collectors.toMap(PrescriptionEffectivenessDTO::getPrescriptionSn, i -> i));
        return prescriptionEffectivenessDTOMap;
    }

    private List<ChineseSkuInfoVO> getChineseSkuInfoVOS(Set<String> skuCodeSet) {
        List<ChineseSkuInfoVO> vos = new ArrayList<>();
        log.info("checkBeforeUpdateUseStateByPrescriptionSn getChineseSkuInfoVOS 查询协定方存在下架sku,param:{}", JSONArray.toJSONString(skuCodeSet));
        if (CollUtil.isEmpty(skuCodeSet)) {
            return vos;
        }
        QueryChineseSkuRequest request = new QueryChineseSkuRequest();
        request.setSkuCodeList(skuCodeSet);
        return productFeignPlus.listBySkuCode(skuCodeSet);
    }

    private List<ChineseSkuInfoVO> getDownSkuInfo(List<ChineseSkuInfoVO> chineseSkuInfoVOS) {
        List<ChineseSkuInfoVO> vos = new ArrayList<>();
        if (CollUtil.isEmpty(chineseSkuInfoVOS)) {
            return vos;
        }
        //sku中是否存在下架药品
        for (ChineseSkuInfoVO chineseSkuInfoVO : chineseSkuInfoVOS) {
            if (chineseSkuInfoVO.getSkuState() == 0) {
                vos.add(chineseSkuInfoVO);
            }
        }
        return vos;
    }

    private boolean existDownSku(Set<String> skuCodeSet) {
        log.info("协定方是否存在下架sku校验,param:{}", JSONArray.toJSONString(skuCodeSet));
        if (CollUtil.isEmpty(skuCodeSet)) {
            return false;
        }
        QueryChineseSkuRequest request = new QueryChineseSkuRequest();
        request.setSkuCodeList(skuCodeSet);
        List<ChineseSkuInfoVO> chineseSkuInfoVOS = productFeignPlus.listBySkuCode(skuCodeSet);
        if (CollUtil.isEmpty(chineseSkuInfoVOS)) {
            return false;
        }
        //sku中是否存在下架药品
        return chineseSkuInfoVOS.stream().anyMatch(chineseSkuInfoVO -> chineseSkuInfoVO.getSkuState() == 0);
    }

    public Integer checkNameAndCycleRepeat(ProtocolPrescriptionDTO dto) {
        LambdaQueryWrapper<PrescriptionEntity> queryWrapper = buildQueryWrapper(
                QueryPrescriptionRequest.builder()
                        .prescriptionType(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue())
                        .prescriptionBusinessType(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())
                        .prescriptionName(dto.getPrescriptionName())
                        .build()
        );
        //相同用药周期的协定方名称不能重复
        queryWrapper.apply("JSON_EXTRACT(usage_dosage, '$.cycle') = {0}", dto.getUsageDosage().getCycle());
        LambdaQueryWrapper<PrescriptionDraftEntity> wrapper = new LambdaQueryWrapper<PrescriptionDraftEntity>()
                .ne(PrescriptionDraftEntity::getAuditStatus, PrescriptionAuditStatusEnum.DOCTOR_AUDIT_PASS.getValue())
                .eq(PrescriptionDraftEntity::getPrescriptionType, PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue())
                .eq(PrescriptionDraftEntity::getPrescriptionBusinessType, PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())
                .eq(PrescriptionDraftEntity::getPrescriptionName, dto.getPrescriptionName())
                .eq(PrescriptionDraftEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .apply("JSON_EXTRACT(usage_dosage, '$.cycle') = {0}", dto.getUsageDosage().getCycle());
        if (StrUtil.isNotEmpty(dto.getPrescriptionSn())) {
            queryWrapper.ne(PrescriptionEntity::getPrescriptionSn, dto.getPrescriptionSn());
            wrapper.ne(PrescriptionDraftEntity::getPrescriptionSn, dto.getPrescriptionSn());
        }
        return this.count(queryWrapper) + prescriptionDraftService.count(wrapper);
    }

    private void prescriptionValueConvert(PrescriptionVO vo) {
        if (ObjectUtil.isNotNull(vo.getAgencyId())) {
            vo.setAgencyIdDesc(AgencyNewContant.getNameByCode(vo.getAgencyId(), new Date()));
        }
        if (ObjectUtil.isNotNull(vo.getSourceType())) {
            vo.setSourceTypeDesc(PrescriptionSourceTypeEnum.getNameByCode(vo.getSourceType()));
        }
        if (ObjectUtil.equals(PrescriptionSourceTypeEnum.DOCTOR.getValue(), vo.getSourceType())
                && ObjectUtil.isNotNull(vo.getSourceUcId())
        ) {
            DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(vo.getSourceUcId());
            if (ObjectUtil.isNotNull(doctorVO)) {
                vo.setDoctorName(doctorVO.getName());
            }
        }
    }

    private void prescriptionValueConvert(PrescriptionVO vo, DoctorVO doctorVO) {
        if (ObjectUtil.isNotNull(vo.getAgencyId())) {
            vo.setAgencyIdDesc(AgencyNewContant.getNameByCode(vo.getAgencyId(), new Date()));
        }
        if (ObjectUtil.isNotNull(vo.getSourceType())) {
            vo.setSourceTypeDesc(PrescriptionSourceTypeEnum.getNameByCode(vo.getSourceType()));
        }
        if (ObjectUtil.equals(PrescriptionSourceTypeEnum.DOCTOR.getValue(), vo.getSourceType()) && ObjectUtil.isNotNull(vo.getSourceUcId())) {
            if (ObjectUtil.isNotNull(doctorVO)) {
                vo.setDoctorName(doctorVO.getName());
            }
        }
        if (ObjectUtil.isNotNull(vo.getAgencyId())) {
            vo.setAgencyIdDesc(AgencyNewContant.getNameByCode(vo.getAgencyId(), Date.from(vo.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant())));
        }
    }

    private LambdaUpdateWrapper<PrescriptionEntity> buildUpdateWrapper(String prescriptionSn) {
        LambdaUpdateWrapper<PrescriptionEntity> updateWrapper = Wrappers.<PrescriptionEntity>lambdaUpdate()
                .eq(PrescriptionEntity::getPrescriptionSn, prescriptionSn)
                .eq(PrescriptionEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .set(PrescriptionEntity::getChangedAt, LocalDateTimeUtil.now());
        return updateWrapper;
    }

    @Override
    public Boolean checkAgreementName(String name) {
        if (StrUtil.isBlank(name)) {
            return Boolean.FALSE;
        }
        LambdaQueryWrapper<PrescriptionEntity> queryWrapper = new LambdaQueryWrapper<PrescriptionEntity>()
                .eq(PrescriptionEntity::getPrescriptionName, name)
                .eq(PrescriptionEntity::getDelFlag, DelFlagEnum.NO.getValue());
        PrescriptionEntity prescriptionEntity = this.getOne(queryWrapper);
        return Objects.isNull(prescriptionEntity);
    }

    @Override
    public UnionDrugOperationResultVO saveOrUpdateUnionUseDrug(UnionUseDrugReq req) {

        UnionDrugOperationResultVO resultVO = UnionDrugOperationResultVO.builder().result(Boolean.TRUE).build();

        String prescriptionSn = req.getPrescriptionSn();
        List<String> prescriptionSns = req.getPrescriptionSns();
        List<UnionDrugCommonReq> unionUseDrugList = req.getUnionUseDrugList();
        Long unionUseDrugId = req.getUnionUseDrugId(); // 联合用药列表ID

        //校验
        checkRelationUnionDrug(prescriptionSn, prescriptionSns, unionUseDrugList);

        //药品重复校验
        Set<String> repeatSkuName = checkRepeatUnionDrug(unionUseDrugList);
        if (CollUtil.isNotEmpty(repeatSkuName)) {
            return UnionDrugOperationResultVO.builder().result(Boolean.FALSE).repeatSkuName(repeatSkuName).build();
        }

        //单个修改保存联合用药操作
        if (StrUtil.isNotEmpty(prescriptionSn)) {
            PrescriptionEntity prescriptionEntity = queryByPrescriptionSn(prescriptionSn);
            if (Objects.isNull(prescriptionEntity)) {
                PrescriptionDraftEntity prescriptionDraftEntity = prescriptionDraftService.getLastByprescriptionSn(prescriptionSn);
                prescriptionEntity = BeanUtil.copyProperties(prescriptionDraftEntity, PrescriptionEntity.class);
            }
            if (Objects.isNull(prescriptionEntity)) {
                throw new BusinessException(BaseExceptionCodes.FAILED, "协定方不存在");
            }
            //批量删除关联（如果是添加药品，说明unionUseDrugId为空，那么就不能删除以前的，如果是更新，就得获取到联合用药列表的ID去查对应的联合用药再删除）
            if (ObjectUtil.isNotEmpty(unionUseDrugId)) {
                //修改药品
                PrescriptionUnionUseDrug prescriptionUnionUseDrug = prescriptionUnionUseDrugService.getById(unionUseDrugId);
                List<String> prescriptionRelationIds = Arrays.stream(prescriptionUnionUseDrug.getBusinessRelationId().split(",")).collect(toList());
                List<Long> ids = prescriptionRelationIds.stream().map(Long::parseLong).collect(Collectors.toList());
                businessRelationService.delByIds(ids);
            }

            List<PrescriptionBusinessRelation> businessRelations = buildUnionRelation(prescriptionSn, unionUseDrugList);

            businessRelationService.saveBatch(businessRelations); // 每次的ID不同
            // 需要修改或者保存联合用药的记录（先去查，没有就是保存，不然就是修改）
            prescriptionUnionUseDrugService.delByUnionUseDrugId(unionUseDrugId, Collections.singletonList(prescriptionSn), businessRelations);

            return resultVO;
        }

        //批量保存联合用药操作
        if (CollUtil.isNotEmpty(prescriptionSns)) {
            List<PrescriptionBusinessRelation> businessRelations = new ArrayList<>();
            for (String sn : prescriptionSns) {
                // 现在联合用药可以有多个，所以去掉存在判断
                List<PrescriptionBusinessRelation> unionRelationList = buildUnionRelation(sn, unionUseDrugList);
                if (CollectionUtil.isNotEmpty(unionRelationList)) {
                    businessRelations.addAll(unionRelationList);
                }
            }
            if (CollUtil.isNotEmpty(businessRelations)) {
                businessRelationService.saveBatch(businessRelations);
                prescriptionUnionUseDrugService.delByUnionUseDrugId(unionUseDrugId, prescriptionSns, businessRelations);
            }
        }
        return resultVO;
    }

    private void checkRelationUnionDrug(String prescriptionSn, List<String> prescriptionSns, List<UnionDrugCommonReq> unionUseDrugList) {
        if (StrUtil.isEmpty(prescriptionSn) && CollUtil.isEmpty(prescriptionSns)) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "协定方编码不能为空");
        }

        if (CollUtil.isEmpty(unionUseDrugList)) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "联合用药不能为空");
        }

        Map<Integer, List<UnionDrugCommonReq>> listMap = unionUseDrugList.stream().collect(Collectors.groupingBy(UnionDrugCommonReq::getUnionDrugType));
        listMap.values().forEach(list -> {
            boolean hasDuplicate = list.stream().map(UnionDrugCommonReq::getUnionDrugCode)
                    .anyMatch(skuCode -> list.stream().filter(item -> !item.getUnionDrugCode().equals(skuCode)).count() < list.size() - 1);
            if (hasDuplicate) {
                throw new BusinessException(BaseExceptionCodes.FAILED, "同类型联合用药不能重复关联");
            }
        });

        //套餐药品无用药周期校验
        List<UnionDrugCommonReq> drugCommonReqs = unionUseDrugList.stream().filter(u -> ObjectUtil.equal(u.getUnionDrugType(), PrescriptionRelationBusinessTypeEnum.PACKAGE.getValue())).collect(toList());
        if (CollUtil.isEmpty(drugCommonReqs)) {
            return;
        }
        List<String> packageCodes = drugCommonReqs.stream().map(UnionDrugCommonReq::getUnionDrugCode).collect(toList());
        PackageDetailReq packageDetailReq = PackageDetailReq.builder().packageCodeList(packageCodes).needQueryUsage(Boolean.TRUE).build();
        List<PackageDetailResponse> packageDetailInfoList = mallServicePlus.getPackageDetailInfoList(packageDetailReq);
        for (PackageDetailResponse packageDetailResponse : packageDetailInfoList) {
            PackageDetailResponse.PackageSkuInfo packageSkuInfo = packageDetailResponse.getPackageSkuInfo();
            if (ObjectUtil.isNull(packageSkuInfo)) {
                log.error("套餐未查询到sku,packageDetailResponse:{}", JSONUtil.toJsonStr(packageDetailResponse));
                continue;
            }
            UsageDetailVO usageDetailVO = packageSkuInfo.getUsageDetailVO();
            if (ObjectUtil.isNull(usageDetailVO) || ObjectUtil.isNull(usageDetailVO.getMedicationCycle())) {
                throw new BusinessException(BaseExceptionCodes.FAILED, "药品周期未维护");
            }
        }
    }

    private Set<String> checkRepeatUnionDrug(List<UnionDrugCommonReq> unionUseDrugList) {

        if (CollUtil.isEmpty(unionUseDrugList)) {
            return new HashSet<>();
        }

        Map<String, String> skuMap = new HashMap<>();
        Set<String> repeatSkuSet = new HashSet<>();
        Map<Integer, List<UnionDrugCommonReq>> unionDrugMap = unionUseDrugList.stream().collect(Collectors.groupingBy(UnionDrugCommonReq::getUnionDrugType));
        unionDrugMap.forEach((key, value) -> {
            List<String> codes = value.stream().map(UnionDrugCommonReq::getUnionDrugCode).collect(Collectors.toList());
            if (ObjectUtil.equal(key, PrescriptionRelationBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue())) {
                List<RecommendPrescriptionVO> prescriptionRecommendeds = prescriptionRecommendMapper.getPrescriptionRecommendedByPrescriptionSns(codes);
                prescriptionRecommendeds.forEach(p -> {
                    List<Sku> skus = p.getSkus();
                    List<String> skuCodes = skus.stream().map(Sku::getSkuCode).collect(Collectors.toList());
                    List<MedicineDetailInfoVO> medicineDetailInfoVOS = new ArrayList<>();
                    if (ObjectUtil.equal(p.getAgencyId(), AgencyContant.HAINAN_AGENCY)) {
                        medicineDetailInfoVOS.addAll(mallServicePlus.querySkuBaseDetailInfoBySkuCodes(MedicineDetailReq.builder().enableCompatibleOld(Boolean.TRUE).agencyId(Long.valueOf(AgencyContant.HAINAN_AGENCY)).recommendSkuInfoList(buildRecommendSkuInfoList(skuCodes)).build()));
                    } else if (ObjectUtil.equal(p.getAgencyId(), AgencyContant.TONGLU_AGENCY)) {
                        medicineDetailInfoVOS.addAll(mallServicePlus.querySkuBaseDetailInfoBySkuCodes(MedicineDetailReq.builder().enableCompatibleOld(Boolean.TRUE).agencyId(Long.valueOf(AgencyContant.TONGLU_AGENCY)).recommendSkuInfoList(buildRecommendSkuInfoList(skuCodes)).build()));
                    }
                    medicineDetailInfoVOS.forEach(m -> {
                        checkRepeatSkuName(skuMap, repeatSkuSet, m.getSkuCode(), m.getSkuName());
                    });
                });
            } else if (ObjectUtil.equal(key, PrescriptionRelationBusinessTypeEnum.PACKAGE.getValue())) {
                List<PackageDetailResponse> packageDetailInfoList = mallServicePlus.getPackageDetailInfoList(PackageDetailReq.builder().allowQueryLabelInfo(Boolean.FALSE).packageCodeList(codes).build());
                packageDetailInfoList.forEach(p -> {
                    PackageDetailResponse.PackageSkuInfo packageSkuInfo = p.getPackageSkuInfo();
                    checkRepeatSkuName(skuMap, repeatSkuSet, packageSkuInfo.getSkuCode(), packageSkuInfo.getSkuName());
                });
            } else if (ObjectUtil.equal(key, PrescriptionRelationBusinessTypeEnum.HEALTH_PRODUCTS.getValue()) || ObjectUtil.equal(key, PrescriptionRelationBusinessTypeEnum.SINGLE_DRUG.getValue())) {
                List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(MedicineDetailReq.builder().recommendSkuInfoList(buildRecommendSkuInfoList(codes)).build());
                medicineDetailInfoVOS.forEach(m -> {
                    checkRepeatSkuName(skuMap, repeatSkuSet, m.getSkuCode(), m.getSkuName());
                });
            }
        });

        return repeatSkuSet;
    }

    @Override
    public List<PrescriptionUnionDrugVO> getUnionUseDrugDetail(String prescriptionSn) {
        List<PrescriptionBusinessRelation> relationList = prescriptionBusinessRelationMapper.getByBusinessCodesAndRelationBusinessTypes(Collections.singletonList(prescriptionSn), PrescriptionConstant.PRESCRIPTION_UNION_USE_DRUG_TYPE);
        if (CollUtil.isEmpty(relationList)) {
            return Collections.emptyList();
        }
        List<PrescriptionUnionDrugVO> vos = Lists.newArrayListWithCapacity(PrescriptionConstant.PRESCRIPTION_UNION_USE_DRUG_TYPE.size());
        Map<Integer, List<PrescriptionBusinessRelation>> relationMap = relationList.stream().collect(Collectors.groupingBy(PrescriptionBusinessRelation::getRelationBusinessType));
        relationMap.forEach((k, businessRelations) -> {
            List<UnionDrugDetailVO> detailVOList = new ArrayList<>();
            List<String> codes = businessRelations.stream().map(PrescriptionBusinessRelation::getRelationBusinessCode).collect(Collectors.toList());
            Map<String, PrescriptionBusinessRelation> businessRelationMap = businessRelations.stream().collect(toMap(PrescriptionBusinessRelation::getRelationBusinessCode, Function.identity(), (r1, r2) -> r2));
            if (ObjectUtil.equal(k, PrescriptionRelationBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue())) {
                List<RecommendPrescriptionVO> prescriptionRecommendedVOS = prescriptionRecommendService.getPrescriptionRecommendedByPrescriptionSns(codes);
                if (CollUtil.isNotEmpty(prescriptionRecommendedVOS)) {
                    for (RecommendPrescriptionVO recommendedVO : prescriptionRecommendedVOS) {
                        String stateDesc = getUnionDrugStateDesc(k, recommendedVO.getInvalid(), ObjectUtil.equal(recommendedVO.getEffective(), PrescriptionRecomContant.UNEFFECTIVE_PRESCRIPTION));
                        UnionDrugDetailVO drugDetailVO = buildUnionDrugDetailVO(recommendedVO.getPrescriptionSn(), recommendedVO.getName(),
                                businessRelationMap.get(recommendedVO.getPrescriptionSn()).getRelationNum(), k, stateDesc);
                        List<Sku> skus = recommendedVO.getSkus();
                        List<UnionDrugDetailVO.SkuInfoVO> skuInfoVOList = new ArrayList<>();
                        for (Sku sku : skus) {
                            UnionDrugDetailVO.SkuInfoVO skuInfoVO = new UnionDrugDetailVO.SkuInfoVO();
                            skuInfoVO.setSkuId(sku.getSkuId());
                            skuInfoVO.setSkuCode(sku.getSkuCode());
                            skuInfoVO.setSkuName(sku.getName());
                            skuInfoVO.setQuantity(sku.getQuantity());
                            skuInfoVOList.add(skuInfoVO);
                        }
                        drugDetailVO.setSkuInfoVOList(skuInfoVOList);
                        detailVOList.add(drugDetailVO);
                    }
                }
            } else if (ObjectUtil.equal(k, PrescriptionRelationBusinessTypeEnum.HEALTH_PRODUCTS.getValue()) || ObjectUtil.equal(k, PrescriptionRelationBusinessTypeEnum.SINGLE_DRUG.getValue())) {
                List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(MedicineDetailReq.builder().needQueryStock(Boolean.TRUE).needQueryUsage(Boolean.TRUE).recommendSkuInfoList(buildRecommendSkuInfoList(codes)).build());
                if (CollUtil.isNotEmpty(medicineDetailInfoVOS)) {
                    for (MedicineDetailInfoVO detailInfoVO : medicineDetailInfoVOS) {
                        String stateDesc = getUnionDrugStateDesc(k, detailInfoVO.getSkuStatus(), CollUtil.isEmpty(detailInfoVO.getSkuCanStockDTOList()));
                        if (ObjectUtil.equal(detailInfoVO.getSkuStatus(), UpOffEnum.DOWN.getCode())) {
                            stateDesc = PrescriptionConstant.REMOVE_FROM_SHELVES_DESC;
                        } else if (CollUtil.isEmpty(detailInfoVO.getSkuCanStockDTOList())) {
                            stateDesc = PrescriptionConstant.INSUFFICIENT_INVENTORY_DESC;
                        }

                        PrescriptionBusinessRelation prescriptionBusinessRelation = businessRelationMap.getOrDefault(detailInfoVO.getSkuCode(), new PrescriptionBusinessRelation());
                        UnionDrugDetailVO drugDetailVO = buildUnionDrugDetailVO(detailInfoVO.getSkuCode(), detailInfoVO.getSkuName(),
                                prescriptionBusinessRelation.getRelationNum(), k, stateDesc);

                        if (ObjectUtil.equal(k, PrescriptionRelationBusinessTypeEnum.SINGLE_DRUG.getValue())) {
                            drugDetailVO.setUsageInfo(detailInfoVO.getUsageInfo());
                            UsageDosage usageDosage = prescriptionBusinessRelation.getUsageDosage();
                            if (ObjectUtil.isNotNull(usageDosage)) {
                                drugDetailVO.setUsageDosage(BeanUtil.copyProperties(usageDosage, UsageDosageVO.class));
                            }
                        }
                        detailVOList.add(drugDetailVO);
                    }
                }
            } else if (ObjectUtil.equal(k, PrescriptionRelationBusinessTypeEnum.PACKAGE.getValue())) {
                List<PackageDetailResponse> packageDetailInfoList = mallServicePlus.getPackageDetailInfoList(PackageDetailReq.builder().needQueryStock(Boolean.TRUE).allowQueryLabelInfo(Boolean.FALSE).packageCodeList(codes).build());
                if (CollUtil.isNotEmpty(packageDetailInfoList)) {
                    for (PackageDetailResponse packageDetailResponse : packageDetailInfoList) {
                        PackageDetailResponse.PackageSkuInfo packageSkuInfo = packageDetailResponse.getPackageSkuInfo();
                        List<MedicationDefaultUsageBO> medicineDefaultUsage = mallServicePlus.getMedicineDefaultUsage(CollUtil.newHashSet(packageSkuInfo.getSkuId()));

                        String stateDesc = getUnionDrugStateDesc(k, packageDetailResponse.getStatus(), CollUtil.isEmpty(packageSkuInfo.getSkuCanStockDTOList()));
                        UnionDrugDetailVO drugDetailVO = buildUnionDrugDetailVO(packageDetailResponse.getPackageCode(), packageDetailResponse.getPackageName(),
                                businessRelationMap.get(packageDetailResponse.getPackageCode()).getRelationNum(), k, stateDesc);
                        MedicationDefaultUsageBO medicationDefaultUsageBO = new MedicationDefaultUsageBO();
                        if (CollUtil.isNotEmpty(medicineDefaultUsage)) {
                            medicationDefaultUsageBO = medicineDefaultUsage.stream().findFirst().get();
                        }
                        List<UnionDrugDetailVO.SkuInfoVO> skuInfoVOS = Collections.singletonList(UnionDrugDetailVO.SkuInfoVO.builder()
                                .skuName(packageSkuInfo.getSkuName()).medicationDefaultUsageVO(BeanUtil.toBean(medicationDefaultUsageBO, MedicationDefaultUsageVO.class)).skuCode(packageSkuInfo.getSkuCode()).quantity(packageSkuInfo.getAmount()).build());

                        drugDetailVO.setSkuInfoVOList(skuInfoVOS);
                        detailVOList.add(drugDetailVO);
                    }
                }
            }
            vos.add(PrescriptionUnionDrugVO.builder()
                    .unionType(k)
                    .drugDetailList(detailVOList)
                    .unionTypeDesc(PrescriptionRelationBusinessTypeEnum.getDescByVale(k))
                    .build()
            );
        });
        return vos;
    }


    private String getUnionDrugStateDesc(Integer unionDrugType, Integer state, Boolean noStock) {
        String stateDesc = StrUtil.EMPTY;
        if (ObjectUtil.equal(unionDrugType, PrescriptionRelationBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue())) {
            if (ObjectUtil.equal(state, MedicationPlanConstant.INVALID)) {
                stateDesc = PrescriptionConstant.NOT_USED;
            } else if (noStock) {
                stateDesc = PrescriptionConstant.INVALID_DESC;
            }
        } else if (ObjectUtil.equal(unionDrugType, PrescriptionRelationBusinessTypeEnum.SINGLE_DRUG.getValue()) || ObjectUtil.equal(unionDrugType, PrescriptionRelationBusinessTypeEnum.HEALTH_PRODUCTS.getValue())) {
            if (ObjectUtil.equal(state, UpOffEnum.DOWN.getCode())) {
                stateDesc = PrescriptionConstant.REMOVE_FROM_SHELVES_DESC;
            } else if (noStock) {
                stateDesc = PrescriptionConstant.INSUFFICIENT_INVENTORY_DESC;
            }
        } else if (ObjectUtil.equal(unionDrugType, PrescriptionRelationBusinessTypeEnum.PACKAGE.getValue())) {
            if (ObjectUtil.equal(state, ActivityStatusEnum.ALREADY_ENDED.getCode())) {
                stateDesc = PrescriptionConstant.PACKAGE_ENDED_DESC;
            } else if (noStock) {
                stateDesc = PrescriptionConstant.INSUFFICIENT_INVENTORY_DESC;
            }
        }
        return stateDesc;
    }

    private UnionDrugDetailVO buildUnionDrugDetailVO(String code, String name, Integer num, Integer type, String stateDesc) {
        UnionDrugDetailVO drugDetailVO = new UnionDrugDetailVO();
        drugDetailVO.setUnionDrugCode(code);
        drugDetailVO.setUnionDrugName(name);
        drugDetailVO.setUnionDrugNum(num);
        drugDetailVO.setUnionDrugType(type);
        drugDetailVO.setStateDesc(stateDesc);
        return drugDetailVO;
    }

    private void checkRepeatSkuName(Map<String, String> skuMap, Set<String> repeatSkuName, String skuCode, String skuName) {
        String name = skuMap.get(skuCode);
        if (StrUtil.isEmpty(name)) {
            skuMap.put(skuCode, skuName);
        } else {
            repeatSkuName.add(skuName);
        }
    }

    private List<RecommendSkuInfo> buildRecommendSkuInfoList(List<String> codes) {
        if (CollectionUtil.isEmpty(codes)) {
            return Collections.emptyList();
        }
        return codes.stream()
                .map(s -> RecommendSkuInfo.builder().skuCode(s).build())
                .collect(Collectors.toList());
    }

    private List<RecommendSkuInfo> buildRecommendSkuInfoListBySkuIds(List<Long> skuIds) {
        if (CollectionUtil.isEmpty(skuIds)) {
            return Collections.emptyList();
        }
        return skuIds.stream()
                .map(s -> RecommendSkuInfo.builder().skuId(s).build())
                .collect(Collectors.toList());
    }


    @Override
    public void batchDelUnionUseDrug(List<String> prescriptionSns) {
        // 找出所有的联合用药列表记录
        List<PrescriptionUnionUseDrug> list = prescriptionUnionUseDrugService.selectListByBusinessCodes(prescriptionSns);
        // 将其删除，并且对应的子联合用药记录一起删除（逻辑删除）
        List<Long> removeRelationIds = new ArrayList<>();
        List<String> businessRelationIds = list.stream().map(PrescriptionUnionUseDrug::getBusinessRelationId).collect(toList());
        List<Long> removeIds = list.stream().map(PrescriptionUnionUseDrug::getId).collect(toList());
        prescriptionUnionUseDrugService.delByIds(removeIds);
        businessRelationIds.forEach(businessRelationIdStr -> {
            List<String> relationIdStr = Arrays.stream(businessRelationIdStr.split(",")).collect(toList());
            removeRelationIds.addAll(relationIdStr.stream().map(Long::parseLong).collect(toList()));
        });
        businessRelationService.delByIds(removeRelationIds);
    }

    @Override
    public BatchOperationPrescriptionResponse batchUpdateUseState(BatchOperationPrescriptionRequest request) throws BusinessException {
        log.info("批量操作协定方上下架param:{}", JSONUtil.toJsonStr(request));
        List<String> prescriptionSnList = request.getPrescriptionSnList();
        if (CollUtil.isEmpty(prescriptionSnList)) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "协定方编码不能为空");
        }
        Integer useState = request.getUseState();
        if (ObjectUtil.isNull(useState)) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "协定方使用状态不能为空");
        }

        BatchOperationPrescriptionResponse response = new BatchOperationPrescriptionResponse(prescriptionSnList.size(), 0);
        List<OperationPrescriptionFailResponse> failResponses = new ArrayList<>();

        List<PrescriptionEntity> prescriptionList = selectBySnList(prescriptionSnList);
        if (CollUtil.isEmpty(prescriptionList)) {
            return response;
        }

        List<QueryAgreementSkuPolicyRequest> policyRequests = Lists.newArrayListWithCapacity(prescriptionList.size());
        prescriptionList.forEach(p -> {
            if (ObjectUtil.equals(p.getSourceType(), PrescriptionSourceTypeEnum.COOPERATION.getValue())
                    || ObjectUtil.equals(p.getSourceType(), PrescriptionSourceTypeEnum.PLATFORM.getValue())
                    || ObjectUtil.equals(p.getSourceType(), PrescriptionSourceTypeEnum.DOCTOR.getValue())) {
                policyRequests.add(QueryAgreementSkuPolicyRequest.builder()
                        .skuCode(p.getPrescriptionSn()).agencyId(Long.valueOf(p.getAgencyId())).build());
            }
        });

        Map<String, SkuPolicyDetailVO> policyDetailVOMap = Optional.ofNullable(productFeignPlus.listAgreementSkuPolicy(policyRequests))
                .orElse(Collections.emptyList()).stream().collect(Collectors.toMap(SkuPolicyDetailVO::getSkuCode, dto -> dto, (v1, v2) -> v1));

        Map<String, PrescriptionEntity> prescriptionEntityMap = new HashMap<>();
        Map<String, Boolean> firstUseMap = new HashMap<>();

        // 校验上下架状态以及库存
        List<PrescriptionSkuDetailEntity> skuDetailList = medicineDetailService.queryByPrescriptionSnList(prescriptionSnList);
        Map<String, List<PrescriptionSkuDetailEntity>> preSkuMap = skuDetailList.stream().collect(Collectors.groupingBy(PrescriptionSkuDetailEntity::getPrescriptionSn));

        Set<String> skuCodeSet = skuDetailList.stream().map(PrescriptionSkuDetailEntity::getSkuCode).collect(Collectors.toSet());
        List<ChineseSkuInfoVO> chineseSkuInfoVOS = getChineseSkuInfoVOS(skuCodeSet);
        List<ChineseSkuInfoVO> downSku = getDownSkuInfo(chineseSkuInfoVOS);
        Map<String, ChineseSkuInfoVO> downSkuMap = downSku.stream().collect(toMap(ChineseSkuInfoVO::getSkuCode, c -> c));
        Set<String> downSkuCodeSet = downSku.stream().map(ChineseSkuInfoVO::getSkuCode).collect(Collectors.toSet());
        Map<String, Long> skuInfoVOMap = chineseSkuInfoVOS.stream().collect(Collectors.toMap(ChineseSkuInfoVO::getSkuCode, ChineseSkuInfoVO::getMedicineId));


        for (PrescriptionEntity prescriptionEntity : prescriptionList) {
            String prescriptionSn = prescriptionEntity.getPrescriptionSn();

            //失效协定方不允许使用
            if (checkPrescriptionInvalid(useState, prescriptionEntity, failResponses)) {
                log.info("存在已失效协定方,prescriptionSn:{}", prescriptionSn);
                continue;
            }

            //合作类型的协定方没有政策维护不允许使用
            if (checkPrescriptionNoPolicy(useState, prescriptionEntity, policyDetailVOMap, failResponses)) {
                log.info("存在无政策合作协定方,prescriptionSn:{}", prescriptionSn);
                continue;
            }

            //药品下架的单独操作使用
            if (ObjectUtil.equals(PrescriptionUseStateEnum.USED.getCode(), useState) && checkPrescriptionSkuDown(preSkuMap.get(prescriptionSn), downSkuMap, prescriptionEntity, failResponses)) {
                log.info("存在下架药品,prescriptionSn:{}", prescriptionSn);
                continue;
            }

            //药品库存不足的单独操作使用
            if (ObjectUtil.equals(PrescriptionUseStateEnum.USED.getCode(), useState) && checkPrescriptionSkuOutOfStock(preSkuMap, prescriptionEntity, downSkuCodeSet, skuInfoVOMap, failResponses)) {
                log.info("存在库存不足药品,prescriptionSn:{}", prescriptionSn);
                continue;
            }

            buildUpdatePrescriptionData(prescriptionEntity, useState, firstUseMap, prescriptionEntityMap, request.getOperatorUserId());
        }
        response.setFailInfoList(failResponses);

        Collection<PrescriptionEntity> values = prescriptionEntityMap.values();
        if (CollUtil.isEmpty(values)) {
            return response;
        }

        boolean updateResult = this.updateBatchById(values);

        if (!BooleanUtil.isTrue(updateResult)) {
            return response;
        }
        prescriptionEntityMap.forEach((sn, prescriptionEntity) -> {
            Boolean isFirstUse = firstUseMap.get(sn);
            // 更新医生合作状态
            updateByDoctorCooperationStatusDTO(sn);
            //首次使用消息通知
            pushMessage(prescriptionEntity, isFirstUse);
            if (isFirstUse) {
                //首次使用协定方价格变更日志
                ProtocolPrescriptionDTO dto = new ProtocolPrescriptionDTO();
                dto.setIsFirstUse(isFirstUse);
                dto.setPrescriptionSn(sn);
                logService.pushPrescriptionPriceChangeLog(dto);
            }
        });
        response.setSuccessCnt(values.size());

        return response;
    }

    @Override
    public Boolean verifyPhoneFormat(String phone) {
        if (StrUtil.isEmpty(phone)) {
            return Boolean.FALSE;
        }
        return MobileUtil.isMobileNum(phone);
    }

    @Override
    public List<RecommendPrescriptionVO> recommendPrescriptionListImportNew(PrescriptionRecommendSumQueryVO queryVO) {
        queryVO.setPlatformNum(PLATFORM_NUM_IMPORT).setSelfRecommendationNum(SELF_RECOMMENDATION_NUM_IMPORT).setPromotionNum(PROMOTION_NUM_IMPORT);
        return recommendPrescriptionListNew(queryVO);
    }

    @Override
    public List<RecommendPrescriptionVO> recommendPrescriptionListV2(PrescriptionRecommendSumQueryVO queryVO) {
        queryVO.setPlatformNum(PLATFORM_NUM).setSelfRecommendationNum(SELF_RECOMMENDATION_NUM).setPromotionNum(PROMOTION_NUM);
        return recommendPrescriptionListNew(queryVO);
    }

    @Override
    public RpMatchResultResponse drugMatchRecommend(RpMatchRecommendRequest rpMatchRecommendRequest) {
        Long ucDoctorId = rpMatchRecommendRequest.getUcDoctorId();
        if (ObjectUtil.isNull(ucDoctorId)) {
            ucDoctorId = UserUtil.getUserId();
            rpMatchRecommendRequest.setUcDoctorId(ucDoctorId);
        }
        Long doctorId = PatientUtil.getDoctorIdByUcDoctorId(ucDoctorId);
        rpMatchRecommendRequest.setDoctorId(doctorId);
        log.info("药品匹配参数,param:{}", JSONUtil.toJsonStr(rpMatchRecommendRequest));

        //匹配前药品处理
        matchBeforeHandleSku(rpMatchRecommendRequest);

        //药品匹配
        drugMatchRecommendPipeLineHandler.matchExecute(rpMatchRecommendRequest);

        RpMatchResultResponse rpMatchResultResponse = BeanUtil.copyProperties(rpMatchRecommendRequest, RpMatchResultResponse.class);

        //价格汇总
        calculateMatchDrugPrice(rpMatchResultResponse);

        //新收入模式价格计算
        queryTreatmentPlanPrice(rpMatchResultResponse, rpMatchRecommendRequest.getNewIncomeMode());

        return rpMatchResultResponse;
    }

    private void matchBeforeHandleSku(RpMatchRecommendRequest rpMatchRecommendRequest) {

        //处理skuId
        handleSkuIdConverSkuCode(rpMatchRecommendRequest);

        //处理推荐处方中药品
        handleRecommendPrescriptionSku(rpMatchRecommendRequest);

        //处理套餐中不符合套餐的sku(客户端不知道当前套餐是否还符合，需要服务端判断不符合按照单药品推荐逻辑走)
        handleNotCompliantPackageSkuCode(rpMatchRecommendRequest);
    }

    private void handleNotCompliantPackageSkuCode(RpMatchRecommendRequest rpMatchRecommendRequest) {
        if (ObjectUtil.isNull(rpMatchRecommendRequest) || CollUtil.isEmpty(rpMatchRecommendRequest.getRpMedicationInfos())) {
            return;
        }
        List<RpMedicationInfoReq> rpMedicationInfos = rpMatchRecommendRequest.getRpMedicationInfos();
        List<RpMedicationInfoReq> packages = rpMedicationInfos.stream().filter(r -> ObjectUtil.equal(r.getRpType(), RpMatchTypeEnum.PACKAGE.getType())).collect(Collectors.toList());
        if (CollUtil.isEmpty(packages)) {
            return;
        }
        PackageDetailReq packageDetailReq = PackageDetailReq.builder().allowQueryLabelInfo(Boolean.FALSE).needQueryStock(Boolean.FALSE)
                .packageCodeList(packages.stream().map(RpMedicationInfoReq::getRpCode)
                        .collect(Collectors.toList())).build();
        List<PackageDetailResponse> packageDetailInfoList = mallServicePlus.getPackageDetailInfoList(packageDetailReq);
        if (CollUtil.isEmpty(packageDetailInfoList)) {
            log.error("未查询到套餐信息,param:{}", JSONUtil.toJsonStr(packageDetailReq));
            return;
        }
        Map<String, PackageDetailResponse> packageMap = packageDetailInfoList.stream().collect(toMap(PackageDetailResponse::getPackageCode, Function.identity()));
        for (RpMedicationInfoReq infoReq : packages) {
            PackageDetailResponse packageDetailResponse = packageMap.get(infoReq.getRpCode());
            if (ObjectUtil.isEmpty(packageDetailResponse)) {
                log.warn("未查询到套餐,packageCode:{}", infoReq.getRpCode());
                continue;
            }
            PackageDetailResponse.PackageSkuInfo packageSkuInfo = packageDetailResponse.getPackageSkuInfo();
            RpMedicationInfoReq.IncludingSku includingSku = infoReq.getIncludingSkuList().get(0);
            //套餐药品原数量
            Integer amount = packageSkuInfo.getAmount();
            Integer skuNum = includingSku.getSkuNum();
            //不符合套餐数量，或者套餐不是进行中转换为单药品
            if (skuNum < amount || ObjectUtil.notEqual(packageDetailResponse.getStatus(), 1)) {
                Integer rpType = RpMatchTypeEnum.SINGLE_DRUG.getType();
                if (ProductTypeEnum.checkIsHealthProduct(includingSku.getSkuCode()) || (ObjectUtil.isNotNull(includingSku.getProductType()) && ObjectUtil.equal(includingSku.getProductType(), ProductTypeEnum.HEALTH.getCode()))) {
                    rpType = RpMatchTypeEnum.HEALTH_PRODUCTS.getType();
                }
                infoReq.setRpType(rpType);
                infoReq.setRpCode(packageSkuInfo.getSkuCode());
                infoReq.setRpSkuId(packageSkuInfo.getSkuId());
                infoReq.setRpName(packageSkuInfo.getSkuName());
                infoReq.setRpNum(skuNum);
                infoReq.setIncludingSkuList(Collections.emptyList());
            }
        }
    }

    private void handleSkuIdConverSkuCode(RpMatchRecommendRequest rpMatchRecommendRequest) {
        // 处理skuId转skuCode（客户端导入处方获取不到skuCode）
        List<RpMedicationInfoReq> rpMedicationInfos = rpMatchRecommendRequest.getRpMedicationInfos();

        // 使用Optional处理潜在的null值
        if (CollUtil.isNotEmpty(rpMedicationInfos)) {
            List<RpMedicationInfoReq> infoReqs = rpMedicationInfos.stream()
                    .filter(rp -> (ObjectUtil.equal(RpMatchTypeEnum.SINGLE_DRUG.getType(), rp.getRpType()) || ObjectUtil.equal(RpMatchTypeEnum.HEALTH_PRODUCTS.getType(), rp.getRpType()))
                            && StrUtil.isEmpty(rp.getRpCode())
                            && ObjectUtil.isNotNull(rp.getRpSkuId()))
                    .collect(Collectors.toList());

            if (CollUtil.isEmpty(infoReqs)) {
                return;
            }

            DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(rpMatchRecommendRequest.getUcDoctorId());
            Integer agencyId = Optional.ofNullable(doctorVO).map(DoctorVO::getAgencyId).orElse(AgencyContant.TONGLU_AGENCY);

            List<Long> skuIds = infoReqs.stream().map(RpMedicationInfoReq::getRpSkuId).collect(Collectors.toList());

            List<QueryAgencySkuRequest> queryAgencySkuRequestList = skuIds.stream()
                    .map(skuId -> QueryAgencySkuRequest.builder().skuId(skuId)
                            .recommendType(PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue())
                            .agencyId(Long.valueOf(agencyId)).build()).collect(Collectors.toList());

            List<ProductDetailInfoDTO> productDetailInfoDTOS = mallServicePlus.queryProductDetailsByAgencySku(queryAgencySkuRequestList);

            // 使用Optional处理潜在的null值
            Map<Long, ProductDetailInfoDTO> detailInfoDTOMap = productDetailInfoDTOS.stream()
                    .collect(Collectors.toMap(ProductDetailInfoDTO::getSkuId, Function.identity()));

            rpMedicationInfos.forEach(rp -> {
                if ((ObjectUtil.equal(RpMatchTypeEnum.SINGLE_DRUG.getType(), rp.getRpType()) || ObjectUtil.equal(RpMatchTypeEnum.HEALTH_PRODUCTS.getType(), rp.getRpType()))
                        && StrUtil.isEmpty(rp.getRpCode())
                        && ObjectUtil.isNotNull(rp.getRpSkuId())) {
                    Optional.ofNullable(detailInfoDTOMap.get(rp.getRpSkuId())).map(ProductDetailInfoDTO::getSkuCode).ifPresent(rp::setRpCode);
                }
            });
        }
    }

    private void handleRecommendPrescriptionSku(RpMatchRecommendRequest rpMatchRecommendRequest) {

        List<RpMedicationInfoReq> rpMedicationInfos = rpMatchRecommendRequest.getRpMedicationInfos();
        if (CollUtil.isEmpty(rpMedicationInfos)) {
            return;
        }

        List<RpMedicationInfoReq> infoReqs = rpMedicationInfos.stream().filter(r -> ObjectUtil.equal(RpMatchTypeEnum.RECOMMENDED_PRESCRIPTION.getType(), r.getRpType())).collect(Collectors.toList());
        if (CollUtil.isEmpty(infoReqs)) {
            return;
        }

        List<String> preCodes = infoReqs.stream().map(RpMedicationInfoReq::getRpCode).collect(Collectors.toList());


    }


    private void handleOtherSingleSku(RpMatchResultResponse rpMatchResultResponse) {

        List<RpMatchResultResponse.RpMedicationInfo> rpMedicationInfos = rpMatchResultResponse.getRpMedicationInfos();
        if (CollectionUtil.isEmpty(rpMedicationInfos)) {
            return;
        }

        List<String> skuCode = Lists.newArrayListWithCapacity(rpMedicationInfos.size());
        for (RpMatchResultResponse.RpMedicationInfo r : rpMedicationInfos) {
            if (ObjectUtil.equal(r.getRpType(), RpMatchTypeEnum.SINGLE_DRUG.getType()) || ObjectUtil.equal(r.getRpType(), RpMatchTypeEnum.HEALTH_PRODUCTS.getType())) {
                skuCode.add(r.getRpCode());
            } else if (ObjectUtil.equal(r.getRpType(), RpMatchTypeEnum.PACKAGE.getType())) {
                List<RpMatchResultResponse.RpMedicationInfo.IncludingSku> includingSkuList = r.getIncludingSkuList();
                skuCode.add(includingSkuList.stream().findFirst().get().getSkuCode());
            }
        }

        if (CollectionUtil.isEmpty(skuCode)) {
            return;
        }
        List<MedicineDetailInfoVO> medicineDetailInfos = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(MedicineDetailReq.builder().needQueryStock(Boolean.TRUE).recommendSkuInfoList(buildRecommendSkuInfoList(skuCode)).build());
        Map<String, MedicineDetailInfoVO> medicineDetailInfosMap = medicineDetailInfos.stream().collect(toMap(MedicineDetailInfoVO::getSkuCode, Function.identity()));

        rpMedicationInfos.forEach(rpMedicationInfo -> {
            if (ObjectUtil.equal(rpMedicationInfo.getRpType(), RpMatchTypeEnum.HEALTH_PRODUCTS.getType())
                    || ObjectUtil.equal(rpMedicationInfo.getRpType(), RpMatchTypeEnum.SINGLE_DRUG.getType())
            ) {
                MedicineDetailInfoVO detailInfoVO = medicineDetailInfosMap.get(rpMedicationInfo.getRpCode());
                long stockQuantity = Optional.ofNullable(detailInfoVO)
                        .map(MedicineDetailInfoVO::getSkuCanStockDTOList)
                        .orElse(Collections.emptyList()).stream()
                        .mapToLong(SkuCanStockDTO::getAvailableQuantity).sum();

                BigDecimal price = BigDecimalUtil.F2Y(Optional.ofNullable(detailInfoVO)
                        .map(MedicineDetailInfoVO::getPrice)
                        .map(NumberUtil::toBigDecimal)
                        .orElse(BigDecimal.ZERO));

                RpMatchResultResponse.RpMedicationInfo.IncludingSku includingSku = RpMatchResultResponse.RpMedicationInfo.IncludingSku
                        .builder().skuCode(rpMedicationInfo.getRpCode()).skuId(detailInfoVO.getSkuId())
                        .skuNum(rpMedicationInfo.getRpNum()).skuName(detailInfoVO.getSkuName())
                        .skuState(detailInfoVO.getSkuStatus()).skuPrice(price).stockQuantity(stockQuantity).build();
                rpMedicationInfo.setIncludingSkuList(Collections.singletonList(includingSku));
            } else if (ObjectUtil.equal(rpMedicationInfo.getRpType(), RpMatchTypeEnum.PACKAGE.getType())) {
                List<RpMatchResultResponse.RpMedicationInfo.IncludingSku> includingSkuList = rpMedicationInfo.getIncludingSkuList();
                includingSkuList.forEach(s -> {
                    MedicineDetailInfoVO detailInfoVO = medicineDetailInfosMap.get(s.getSkuCode());
                    long stockQuantity = Optional.ofNullable(detailInfoVO)
                            .map(MedicineDetailInfoVO::getSkuCanStockDTOList)
                            .orElse(Collections.emptyList()).stream()
                            .mapToLong(SkuCanStockDTO::getAvailableQuantity).sum();
                    s.setStockQuantity(stockQuantity);
                    rpMedicationInfo.setStockQuantity(stockQuantity);
                });
            }
        });
    }

    private List<PrescriptionDiagnosisVO> filterDiagnosis(List<PrescriptionDiagnosisVO> diagnosisList, int diagnosisType) {
        return diagnosisList.stream().filter(d -> ObjectUtil.equals(d.getDiagnosisType(), diagnosisType)).collect(Collectors.toList());
    }

    private void handleBdPrescriptionList(List<PrescriptionSimpleVO> voList, List<String> prescriptionSnList, Long ucUserId) {
        Map<String, List<PrescriptionDiagnosisEntity>> diagnosisMap = diagnosisService.queryDiagnosisMap(prescriptionSnList);
        BsUserInfoVO bsUserInfo = ucUserFacadePlus.selectBdByUcUserId(ucUserId);
        voList.forEach(r -> {
            String prescriptionSn = r.getPrescriptionSn();
            List<PrescriptionDiagnosisEntity> diagnosisEntities = diagnosisMap.get(prescriptionSn);
            if (CollUtil.isNotEmpty(diagnosisEntities)) {
                //诊断信息
                r.setDiagnosisList(BeanUtil.copyToList(diagnosisEntities, PrescriptionDiagnosisVO.class));
            }
            if (ObjectUtil.isNotNull(bsUserInfo)) {
                String key = RedisKeyGenerator.genBdPriceChangeRemindKey(bsUserInfo.getErpId(), prescriptionSn, null);
                r.setPriceChangeRemindBd(redisTemplate.hasKey(key));
            }
        });
    }

    private Boolean checkPrescriptionSkuDown(List<PrescriptionSkuDetailEntity> skuDetailEntities, Map<String, ChineseSkuInfoVO> downSkuMap, PrescriptionEntity prescriptionEntity, List<OperationPrescriptionFailResponse> failResponses) {
        if (CollUtil.isEmpty(skuDetailEntities)) {
            return Boolean.FALSE;
        }
        StringBuilder downSkuSb = new StringBuilder();
        for (PrescriptionSkuDetailEntity skuDetailEntity : skuDetailEntities) {
            ChineseSkuInfoVO chineseSkuInfoVO = downSkuMap.get(skuDetailEntity.getSkuCode());
            if (ObjectUtil.isNotNull(chineseSkuInfoVO)) {
                downSkuSb.append(chineseSkuInfoVO.getSkuName()).append("、");
            }
        }
        if (StrUtil.isNotEmpty(downSkuSb)) {
            String downSku = downSkuSb.substring(0, downSkuSb.length() - 1);
            failResponses.add(buildOperationFailResponse(prescriptionEntity.getId(), prescriptionEntity.getPrescriptionSn(), prescriptionEntity.getPrescriptionName(), String.format(PrescriptionConstant.PRESCRIPTION_SKU_DOWN_MSG, downSku)));
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    private Boolean checkPrescriptionNoPolicy(Integer useState, PrescriptionEntity prescriptionEntity, Map<String, SkuPolicyDetailVO> policyDetailVOMap, List<OperationPrescriptionFailResponse> failResponses) {
        // 新增校验是否维护政策逻辑 @Since 2025-2-11 新收入模式
        if (!recomUtil.checkPolicyExist(prescriptionEntity)) {
            log.error("政策尚未维护 请先维护协定方政策 checkBeforeUpdateUseStateByPrescriptionSn,policy is null,prescriptionSn:{}", prescriptionEntity.getPrescriptionSn());
            failResponses.add(buildOperationFailResponse(prescriptionEntity.getId(), prescriptionEntity.getPrescriptionSn(), prescriptionEntity.getPrescriptionName(), PrescriptionConstant.PRESCRIPTION_NO_POLICY_MSG));
            return Boolean.TRUE;
        }

//        if ((ObjectUtil.equals(prescriptionEntity.getSourceType(), PrescriptionSourceTypeEnum.PLATFORM.getValue()) || ObjectUtil.equals(prescriptionEntity.getSourceType(), PrescriptionSourceTypeEnum.COOPERATION.getValue())) &&
//                ObjectUtil.equals(PrescriptionUseStateEnum.USED.getCode(), useState)) {
//            SkuPolicyDetailVO skuPolicyDetailVO = policyDetailVOMap.get(prescriptionEntity.getPrescriptionSn());
//            if (ObjectUtil.isNull(skuPolicyDetailVO) || ObjectUtil.isNull(skuPolicyDetailVO.getSkuOwnershipVO())) {
//                failResponses.add(buildOperationFailResponse(prescriptionEntity.getId(), prescriptionEntity.getPrescriptionSn(), prescriptionEntity.getPrescriptionName(), PrescriptionConstant.PRESCRIPTION_NO_POLICY_MSG));
//                return Boolean.TRUE;
//            }
//
//        }
        return Boolean.FALSE;
    }

    private Boolean checkPrescriptionInvalid(Integer useState, PrescriptionEntity prescriptionEntity, List<OperationPrescriptionFailResponse> failResponses) {
        if (ObjectUtil.equals(useState, PrescriptionUseStateEnum.USED.getCode()) &&
                ObjectUtil.equals(prescriptionEntity.getEfficientStatus(), PrescriptionEfficientStatusEnum.INVALID.getValue())) {
            failResponses.add(buildOperationFailResponse(prescriptionEntity.getId(), prescriptionEntity.getPrescriptionSn(), prescriptionEntity.getPrescriptionName(), PrescriptionConstant.PRESCRIPTION_INVALID_MSG));
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    private Boolean checkPrescriptionSkuOutOfStock(Map<String, List<PrescriptionSkuDetailEntity>> preSkuMap,
                                                   PrescriptionEntity prescriptionEntity,
                                                   Set<String> downSkuCodeSet,
                                                   Map<String, Long> skuInfoVOMap,
                                                   List<OperationPrescriptionFailResponse> failResponses) {
        List<PrescriptionSkuDetailEntity> skuDetailEntities = preSkuMap.get(prescriptionEntity.getPrescriptionSn());
        if (CollUtil.isEmpty(skuDetailEntities)) {
            return Boolean.FALSE;
        }
        // 校验库存
        List<PrescriptionSkuDetailEntity> skuDetailEntityList = new ArrayList<>();
        for (PrescriptionSkuDetailEntity skuDetailEntity : skuDetailEntities) {
            if (downSkuCodeSet.contains(skuDetailEntity.getSkuCode())) {
                // 去除已下架的查库存
                log.info("checkPrescriptionSkuOutOfStock 去除下架信息:{}", skuDetailEntity.getSkuCode());
                continue;
            }
            if (skuInfoVOMap.get(skuDetailEntity.getSkuCode()) == null) {
                // 异常数据，未查询到信息的
                log.error("checkPrescriptionSkuOutOfStock 未找到medicineId:{}", skuDetailEntity.getSkuCode());
                continue;
            }
            skuDetailEntityList.add(skuDetailEntity);
        }

        Set<String> stockLackNames = this.checkStockIsOk(skuDetailEntities, (long) prescriptionEntity.getAgencyId(), skuInfoVOMap);
        if (CollUtil.isNotEmpty(stockLackNames)) {
            failResponses.add(buildOperationFailResponse(prescriptionEntity.getId(), prescriptionEntity.getPrescriptionSn(), prescriptionEntity.getPrescriptionName(), String.format(PrescriptionConstant.PRESCRIPTION_SKU_DOWN_MSG, StringUtils.join(stockLackNames, ","))));
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    private void buildUpdatePrescriptionData(PrescriptionEntity prescriptionEntity, Integer useState,
                                             Map<String, Boolean> firstUseMap, Map<String, PrescriptionEntity> prescriptionEntityMap, Long operatorUserId) {
        Boolean isFirstUse = ObjectUtil.equals(prescriptionEntity.getFirstUse(), 0) && ObjectUtil.equals(useState, PrescriptionUseStateEnum.USED.getCode());
        Date currentDate = DateUtil.getCurrentDate();
        prescriptionEntity.setUseState(useState);
        // 使用时更新最新上架时间
        if (useState == 1) {
            prescriptionEntity.setLastUseTime(currentDate);
        }
        if (isFirstUse) {
            prescriptionEntity.setFirstUse(PrescriptionUseStateEnum.USED.getCode());
            prescriptionEntity.setFirstUseTime(currentDate);
        }
        if (ObjectUtil.equals(useState, PrescriptionUseStateEnum.USED.getCode())) {
            prescriptionEntity.setLastUseTime(currentDate);
        }
        prescriptionEntity.setChangedBy(operatorUserId);
        prescriptionEntity.setChangedAt(LocalDateTime.now());

        prescriptionEntityMap.put(prescriptionEntity.getPrescriptionSn(), prescriptionEntity);
        firstUseMap.put(prescriptionEntity.getPrescriptionSn(), isFirstUse);
    }

    private OperationPrescriptionFailResponse buildOperationFailResponse(Long id, String prescriptionSn, String prescriptionName, String failReason) {
        return new OperationPrescriptionFailResponse(id, prescriptionSn, prescriptionName, failReason);
    }

    private List<PrescriptionBusinessRelation> buildUnionRelation(String prescriptionSn, List<UnionDrugCommonReq> unionUseDrugList) {
        if (CollUtil.isEmpty(unionUseDrugList)) {
            return Collections.emptyList();
        }
        List<PrescriptionBusinessRelation> businessRelations = Lists.newArrayListWithCapacity(unionUseDrugList.size());
        for (UnionDrugCommonReq unionDrugCommonReq : unionUseDrugList) {
            PrescriptionBusinessRelation br = new PrescriptionBusinessRelation();
            br.setBusinessType(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue());
            br.setBusinessCode(prescriptionSn);
            br.setRelationBusinessType(unionDrugCommonReq.getUnionDrugType());
            br.setRelationBusinessCode(unionDrugCommonReq.getUnionDrugCode());
            br.setRelationNum(unionDrugCommonReq.getUnionDrugNum());
            if (ObjectUtil.isNotNull(unionDrugCommonReq.getUsageDosage())) {
                UsageDosage usageDosage = BeanUtil.copyProperties(unionDrugCommonReq.getUsageDosage(), UsageDosage.class);
                br.setUsageDosage(usageDosage);
            }
            businessRelations.add(br);
        }
        return businessRelations;
    }

    private void calculateMatchDrugPrice(RpMatchResultResponse rpMatchResultResponse) {

        log.info("rp药品匹配推荐返回值,response:{}", JSONUtil.toJsonStr(rpMatchResultResponse));

        List<RpMatchResultResponse.RpMedicationInfo> rpMedicationInfos = rpMatchResultResponse.getRpMedicationInfos();
        if (CollUtil.isEmpty(rpMedicationInfos)) {
            return;
        }

        List<RpMatchResultResponse.RpMedicationInfo> recommendPresList = rpMedicationInfos.stream().filter(r -> ObjectUtil.equal(r.getRpType(), RpMatchTypeEnum.RECOMMENDED_PRESCRIPTION.getType())).collect(Collectors.toList());
        Map<String, RecommendPrescriptionVO> prescriptionVOMap = MapUtil.newHashMap(recommendPresList.size());
        if (CollUtil.isNotEmpty(recommendPresList)) {
            List<String> prescriptionSns = recommendPresList.stream().map(RpMatchResultResponse.RpMedicationInfo::getRpCode).collect(Collectors.toList());
            List<RecommendPrescriptionVO> prescriptionRecommends = prescriptionRecommendService.getPrescriptionRecommendedByPrescriptionSns(prescriptionSns);
            prescriptionVOMap = prescriptionRecommends.stream().collect(toMap(RecommendPrescriptionVO::getPrescriptionSn, Function.identity()));
        }

        Map<String, Integer> skuNumMap = new HashMap<>();
        List<QueryAgencySkuRequest> queryAgencySkuRequestList = new ArrayList<>();
        for (RpMatchResultResponse.RpMedicationInfo rp : rpMedicationInfos) {
            if (ObjectUtil.equal(rp.getRpType(), RpMatchTypeEnum.RECOMMENDED_PRESCRIPTION.getType())) {
                RecommendPrescriptionVO recommendPrescriptionVO = prescriptionVOMap.get(rp.getRpCode());
                if (ObjectUtil.isNull(recommendPrescriptionVO)) {
                    log.warn("计算价格总金额未查询到推荐处方,prescriptionSn:{}", rp.getRpCode());
                    continue;
                }
                Integer agencyId = recommendPrescriptionVO.getAgencyId();
                List<Sku> skus = recommendPrescriptionVO.getSkus();
                List<RpMatchResultResponse.RpMedicationInfo.IncludingSku> includingSkus = Lists.newArrayListWithCapacity(skus.size());
                for (Sku sku : skus) {
                    QueryAgencySkuRequest skuRequest = new QueryAgencySkuRequest();
                    skuRequest.setSkuId(sku.getSkuId());
                    skuRequest.setAgencyId(Long.valueOf(agencyId));
                    skuRequest.setQuantity(rp.getRpNum() * sku.getQuantity());
                    skuRequest.setRecommendType(PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue());
                    queryAgencySkuRequestList.add(skuRequest);
                    skuNumMap.merge(sku.getSkuCode(), rp.getRpNum() * sku.getQuantity(), Integer::sum);
                }
            } else if (ObjectUtil.equal(rp.getRpType(), RpMatchTypeEnum.SINGLE_DRUG.getType()) || ObjectUtil.equal(rp.getRpType(), RpMatchTypeEnum.HEALTH_PRODUCTS.getType())) {
                QueryAgencySkuRequest queryAgencySkuRequest = QueryAgencySkuRequest.builder()
                        .skuCode(rp.getRpCode()).quantity(rp.getRpNum()).build();
                if (ObjectUtil.equal(rp.getRpType(), RpMatchTypeEnum.SINGLE_DRUG.getType())) {
                    queryAgencySkuRequest.setRecommendType(PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue());
                } else {
                    queryAgencySkuRequest.setRecommendType(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue());
                }
                queryAgencySkuRequestList.add(queryAgencySkuRequest);
                skuNumMap.merge(rp.getRpCode(), rp.getRpNum(), Integer::sum);
            } else if (ObjectUtil.equal(rp.getRpType(), RpMatchTypeEnum.PACKAGE.getType())) {
                List<RpMatchResultResponse.RpMedicationInfo.IncludingSku> includingSkuList = rp.getIncludingSkuList();
                if (CollUtil.isNotEmpty(includingSkuList)) {
                    RpMatchResultResponse.RpMedicationInfo.IncludingSku includingSku = includingSkuList.stream().findFirst().get();
                    QueryAgencySkuRequest queryAgencySkuRequest = QueryAgencySkuRequest.builder()
                            .skuCode(includingSku.getSkuCode()).quantity(includingSku.getSkuNum())
                            .recommendType(PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue())
                            .build();
                    queryAgencySkuRequestList.add(queryAgencySkuRequest);
                    skuNumMap.merge(includingSku.getSkuCode(), includingSku.getSkuNum(), Integer::sum);
                }
            }
        }

        //推荐处方药品
        handleRecommendPrescriptionSku(prescriptionVOMap, rpMedicationInfos, rpMatchResultResponse.getUcDoctorId());

        BigDecimal totalPrice = BigDecimal.ZERO;
        List<ProductDetailInfoDTO> productDetailInfoDTOS = Lists.newArrayList();
        if (CollUtil.isNotEmpty(queryAgencySkuRequestList)) {
            productDetailInfoDTOS = mallServicePlus.queryProductDetailsByAgencySku(queryAgencySkuRequestList);
            Map<String, ProductDetailInfoDTO> productDetailInfoMap = Stream.of(
                    productDetailInfoDTOS.stream().collect(Collectors.toMap(ProductDetailInfoDTO::getSkuCode, detail -> detail, (v1, v2) -> v1)),
                    productDetailInfoDTOS.stream().collect(Collectors.toMap(ProductDetailInfoDTO::getOldSkuCode, detail -> detail, (v1, v2) -> v1))
            ).flatMap(map -> map.entrySet().stream()).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (v1, v2) -> v1));

            for (RpMatchResultResponse.RpMedicationInfo rp : rpMedicationInfos) {
                ProductDetailInfoDTO dto = null;
                List<RpMatchResultResponse.RpMedicationInfo.IncludingSku> includingSkuList = rp.getIncludingSkuList();
                if (ObjectUtil.equal(rp.getRpType(), RpMatchTypeEnum.PACKAGE.getType())) {

                    // 如果套餐不包含 SKU，记录错误日志并跳过
                    if (CollUtil.isEmpty(includingSkuList)) {
                        log.error("套餐未包含SKU, packageCode:{}", rp.getRpCode());
                        continue;
                    }
                    // 获取第一个 SKU，并匹配到产品详情
                    Optional<RpMatchResultResponse.RpMedicationInfo.IncludingSku> optionalSku = includingSkuList.stream().findFirst();
                    if (!optionalSku.isPresent()) {
                        log.error("未找到 SKU, packageCode:{}", rp.getRpCode());
                        continue;
                    }
                    RpMatchResultResponse.RpMedicationInfo.IncludingSku includingSku = optionalSku.get();
                    dto = productDetailInfoMap.get(includingSku.getSkuCode());
                    // 如果 DTO 不存在，继续下一个循环
                    if (dto == null) {
                        log.warn("未找到产品详情, skuCode:{}", includingSku.getSkuCode());
                        continue;
                    }
                    // 计算套餐总价
                    totalPrice = totalPrice.add(dto.calculateSkuTotalPriceAsPackageCode(includingSku.getSkuNum(), rp.getRpCode()));
                } else if (ObjectUtil.equal(rp.getRpType(), RpMatchTypeEnum.RECOMMENDED_PRESCRIPTION.getType())) {
                    if (CollUtil.isEmpty(includingSkuList)) {
                        log.error("推荐处方未包含SKU, packageCode:{}", rp.getRpCode());
                        continue;
                    }
                    Integer rpNum = Optional.ofNullable(rp.getRpNum()).orElse(1);
                    for (RpMatchResultResponse.RpMedicationInfo.IncludingSku includingSku : includingSkuList) {
                        dto = productDetailInfoMap.get(includingSku.getSkuCode());
                        BigDecimal quantity = NumberUtil.mul(includingSku.getSkuNum(), rpNum);
                        totalPrice = totalPrice.add(dto.calculateOriginalSkuTotalPrice(quantity.intValue()));
                    }
                } else {
                    dto = productDetailInfoMap.get(rp.getRpCode());
                    // 如果 DTO 不存在，继续下一个循环
                    if (dto == null) {
                        log.warn("未找到产品详情, skuCode:{}", rp.getRpCode());
                        continue;
                    }
                    totalPrice = totalPrice.add(dto.calculateOriginalSkuTotalPrice(rp.getRpNum()));
                }
            }
            totalPrice = BigDecimalUtil.F2Y(totalPrice);
        }

        //处理协定方价格
        List<RpMatchResultResponse.RpMedicationInfo> xdfList = rpMedicationInfos.stream().filter(r -> ObjectUtil.equal(r.getRpType(), RpMatchTypeEnum.XD_PRESCRIPTION.getType())).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(xdfList)) {
            List<String> collect = xdfList.stream().map(RpMatchResultResponse.RpMedicationInfo::getRpCode).collect(Collectors.toList());
            List<PrescriptionSimpleVO> prescriptionSimpleVOS = prescriptionMapper.queryPrescriptionPriceBySnList(collect);
            if (CollUtil.isNotEmpty(prescriptionSimpleVOS)) {
                Map<String, PrescriptionSimpleVO> infoExtendVOMap = prescriptionSimpleVOS.stream().collect(toMap(PrescriptionSimpleVO::getPrescriptionSn, Function.identity()));
                for (RpMatchResultResponse.RpMedicationInfo rpMedicationInfo : xdfList) {
                    PrescriptionSimpleVO prescriptionSimpleVO = infoExtendVOMap.get(rpMedicationInfo.getRpCode());
                    BigDecimal price = BigDecimalUtil.F2Y(NumberUtil.mul(prescriptionSimpleVO.getPrice(), rpMedicationInfo.getRpNum()));
                    rpMedicationInfo.setPrice(price);
                    rpMedicationInfo.setRpName(prescriptionSimpleVO.getPrescriptionName());
                    rpMedicationInfo.setRpState(prescriptionSimpleVO.getUseState());
                    totalPrice = NumberUtil.add(totalPrice, price);
                }
            }
        }

        rpMatchResultResponse.setTotalPrice(totalPrice);

        //其余单药品单价、库存、上下架状态处理
        handleOtherSingleSku(rpMatchResultResponse);

        //默认用法用量
        handleSkuDefaultUsage(rpMatchResultResponse, productDetailInfoDTOS);
    }

    private void handleSkuDefaultUsage(RpMatchResultResponse rpMatchResultResponse, List<ProductDetailInfoDTO> productDetailInfoDTOS) {

        List<RpMatchResultResponse.RpMedicationInfo> rpMedicationInfos = rpMatchResultResponse.getRpMedicationInfos();

        // 如果药品信息或者商品详情为空，直接返回
        if (CollUtil.isEmpty(rpMedicationInfos) || CollUtil.isEmpty(productDetailInfoDTOS)) {
            return;
        }

        // 过滤协定方
        rpMedicationInfos = rpMedicationInfos.stream().filter(rp -> !RpMatchTypeEnum.XD_PRESCRIPTION.getType().equals(rp.getRpType())).collect(Collectors.toList());

        if (CollUtil.isEmpty(rpMedicationInfos)) {
            return;
        }

        List<MedicationDefaultUsageVO> voList = new ArrayList<>(productDetailInfoDTOS.size());

        Map<Long, ProductDetailInfoDTO> detailInfoDTOMap = Stream.concat(
                productDetailInfoDTOS.stream().collect(Collectors.toMap(item -> item.getSkuId(), item -> item, (k1, k2) -> k1)).entrySet().stream(),
                productDetailInfoDTOS.stream().collect(Collectors.toMap(item -> item.getOldSkuId(), item -> item, (k1, k2) -> k1)).entrySet().stream()
        ).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (v1, v2) -> v1));
        Set<Long> skuIds = productDetailInfoDTOS.stream().map(ProductDetailInfoDTO::getSkuId).collect(Collectors.toSet());
        List<MedicationDefaultUsageBO> medicineDefaultUsage = mallServicePlus.getMedicineDefaultUsage(skuIds);
        if (CollUtil.isEmpty(medicineDefaultUsage)) {
            return;
        }

        // 提取rpMedicationInfos中的所有SkuId
        Set<Long> rpSkusIds = rpMedicationInfos.stream()
                .flatMap(rp -> rp.getIncludingSkuList().stream().map(RpMatchResultResponse.RpMedicationInfo.IncludingSku::getSkuId))
                .collect(Collectors.toSet());

        for (MedicationDefaultUsageBO bo : medicineDefaultUsage) {
            if (ObjectUtil.isEmpty(bo.getDosageCount()) && ObjectUtil.isNull(bo.getMedicationCycle())) {
                log.info("skuId:{},无默认用法用量", bo.getSkuId());
                continue;
            }
            MedicationDefaultUsageVO vo = BeanUtil.copyProperties(bo, MedicationDefaultUsageVO.class);
            vo.setMedicationCycle(Objects.equals(bo.getMedicationCycle(), 0) ? usageDefaultMedicationCycle : bo.getMedicationCycle());

            // 根据DosageCycleUnit的值进行判断和设置
            switch (bo.getDosageCycleUnit()) {
                case "需要时":
                case "必要时":
                    vo.setDosageStr(bo.getDosageCycleUnit());
                    break;
                case "隔日":
                    vo.setDosageCycle(1d);
                    break;
                default:
                    break;
            }

            // 如果rpSkusIds中不包含当前skuId，尝试使用oldSkuId
            if (!rpSkusIds.contains(vo.getSkuId())) {
                ProductDetailInfoDTO productDetailInfoDTO = detailInfoDTOMap.getOrDefault(vo.getSkuId(), null);
                if (productDetailInfoDTO != null) {
                    vo.setSkuId(productDetailInfoDTO.getOldSkuId());
                }
            }
            voList.add(vo);
        }

        // 设置默认的用药信息
        rpMatchResultResponse.setMedicationDefaultUsages(voList);
    }

    private void handleRecommendPrescriptionSku(Map<String, RecommendPrescriptionVO> prescriptionVOMap, List<RpMatchResultResponse.RpMedicationInfo> rpMedicationInfos, Long ucDoctorId) {

        // 判断空参数
        if (CollUtil.isEmpty(rpMedicationInfos) || CollUtil.isEmpty(rpMedicationInfos.stream().filter(r -> ObjectUtil.equal(r.getRpType(), RpMatchTypeEnum.RECOMMENDED_PRESCRIPTION.getType())).collect(Collectors.toList()))) {
            log.info("处理推荐处方关联药品信息参数为空,param:{}", JSONUtil.toJsonStr(rpMedicationInfos));
            return;
        }

        // 获取所有 SKU Code 列表
        List<Long> skuIds = prescriptionVOMap.values().stream()
                .flatMap(p -> p.getSkus().stream().map(Sku::getSkuId))
                .collect(Collectors.toList());

        Long agencyId = mallServicePlus.getStoreIdByDoctorId(ucDoctorId);
        // 查询药品详情信息并转为 Map
        List<MedicineDetailInfoVO> medicineDetailInfos = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(
                MedicineDetailReq.builder().needQueryStock(Boolean.TRUE)
                        .recommendSkuInfoList(buildRecommendSkuInfoListBySkuIds(skuIds))
                        .needQueryStock(Boolean.TRUE)
                        .enableCompatibleOld(Boolean.TRUE)
                        .agencyId(agencyId)
                        .build()
        );

        Map<String, MedicineDetailInfoVO> medicineDetailInfosMap = Stream.concat(
                medicineDetailInfos.stream().collect(Collectors.toMap(item -> item.getSkuCode(), item -> item, (k1, k2) -> k1)).entrySet().stream(),
                medicineDetailInfos.stream().collect(Collectors.toMap(item -> item.getOldSkuCode(), item -> item, (k1, k2) -> k1)).entrySet().stream()
        ).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (v1, v2) -> v1));

        // 处理每个 RpMedicationInfo
        rpMedicationInfos.stream()
                // 过滤非推荐处方类型
                .filter(info -> ObjectUtil.equals(RpMatchTypeEnum.RECOMMENDED_PRESCRIPTION.getType(), info.getRpType()))
                // 过滤已有 SKU 列表的
                .filter(info -> CollUtil.isEmpty(info.getIncludingSkuList()))
                // 处理每个 rpMedicationInfo
                .forEach(info -> {
                    RecommendPrescriptionVO recommendPrescriptionVO = prescriptionVOMap.get(info.getRpCode());
                    if (ObjectUtil.isNull(recommendPrescriptionVO)) {
                        return;
                    }
                    info.setRpState(recommendPrescriptionVO.getInvalid());
                    info.setRpName(recommendPrescriptionVO.getName());
                    // 构建 IncludingSku 列表
                    List<RpMatchResultResponse.RpMedicationInfo.IncludingSku> includingSkuList = recommendPrescriptionVO.getSkus().stream()
                            .map(sku -> {
                                MedicineDetailInfoVO detailInfoVO = medicineDetailInfosMap.get(sku.getSkuCode());
                                long stock = Optional.ofNullable(detailInfoVO)
                                        .map(MedicineDetailInfoVO::getSkuCanStockDTOList)
                                        .orElse(Collections.emptyList())
                                        .stream()
                                        .mapToLong(SkuCanStockDTO::getAvailableQuantity)
                                        .sum();

                                return RpMatchResultResponse.RpMedicationInfo.IncludingSku.builder()
                                        .skuId(sku.getSkuId()).skuCode(Optional.ofNullable(detailInfoVO).map(MedicineDetailInfoVO::getSkuCode).orElse(sku.getSkuCode())).skuNum(sku.getQuantity())
                                        .skuPrice(BigDecimalUtil.F2Y(Optional.ofNullable(detailInfoVO).map(MedicineDetailInfoVO::getPrice).orElse(0L)))
                                        .skuState(Optional.ofNullable(detailInfoVO).map(MedicineDetailInfoVO::getSkuStatus).orElse(0))
                                        .stockQuantity(stock)
                                        .skuName(Optional.ofNullable(detailInfoVO).map(MedicineDetailInfoVO::getSkuName).orElse(""))
                                        .productType(Optional.ofNullable(detailInfoVO).map(MedicineDetailInfoVO::getSkuType).orElse(ProductTypeEnum.MEDICINE.getCode()))
                                        .build();
                            }).collect(Collectors.toList());
                    info.setIncludingSkuList(includingSkuList);
                });
    }

    /**
     * 设置患者端购物车ID
     *
     * @param unitePrescriptionDetailVO
     */
    private void setCartItemId(UnitePrescriptionDetailVO unitePrescriptionDetailVO) {
        //兼容从mq过来没有角色信息
        Integer role = null;
        try {
            role = UserUtil.getRole();
        } catch (Exception e) {
        }
        if (Objects.isNull(role) || !role.equals(AccountTypeEnum.PATIENT.getValue())) {
            return;
        }
        List<MallPrescriptionReq> mallPrescriptionReqList = Lists.newArrayList();
        if (Objects.nonNull(unitePrescriptionDetailVO.getHealthPrescriptionDetailVO())) {
            mallPrescriptionReqList.add(MallPrescriptionReq.builder()
                    .prescriptionIdList(Lists.newArrayList(unitePrescriptionDetailVO.getHealthPrescriptionDetailVO().getRecommendId()))
                    .prescriptionType(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())
                    .build());
        }
        if (CollectionUtil.isNotEmpty(unitePrescriptionDetailVO.getPrescriptionDetailVOList())) {
            for (UnitePrescriptionDetailVO.PrescriptionDetailVO detailVO : unitePrescriptionDetailVO.getPrescriptionDetailVOList()) {
                if (Objects.equals(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue(), detailVO.getPrescriptionType()) && detailVO.getPrescriptionBusinessType() == 1) {
                    mallPrescriptionReqList.add(MallPrescriptionReq.builder()
                            .prescriptionIdList(Lists.newArrayList(detailVO.getRecommendId()))
                            .prescriptionType(com.drstrong.health.order.constants.enums.PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode())
                            .build());
                } else {
                    mallPrescriptionReqList.add(MallPrescriptionReq.builder()
                            .prescriptionIdList(Lists.newArrayList(detailVO.getRecommendId()))
                            .prescriptionType(detailVO.getPrescriptionType())
                            .build());
                }
            }
        }
        unitePrescriptionDetailVO.setCartItemIdList(orderRemoteApi.getCartItemIdList(mallPrescriptionReqList).getData());
    }

    @Override
    public UnitePrescriptionDetailVO uniteMedicationDetail(String prescriptionSn, Integer recommendType, Long instanceId) {
        // 如果处方笺编号不是L开头，说明是历史数据进行查询（有些历史数据中的数据没有处方类型，所以只能根据处方笺编号判断）
        if (ObjectUtil.isNotNull(recommendType) && ObjectUtil.isNotNull(instanceId) && ObjectUtil.equals(recommendType, PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())) {
            PrescriptionInstanceRelation prescriptionInstanceRelation = prescriptionInstanceRelationService.queryByInstanceIdAndInstanceType(instanceId, recommendType);
            if (ObjectUtil.isNotNull(prescriptionInstanceRelation)) {
                prescriptionSn = prescriptionInstanceRelation.getParentSn();
            }
        }
        if (StrUtil.isNotBlank(prescriptionSn) && !prescriptionSn.startsWith(UNITED_RECOMMEND_START)) {
            if (prescriptionSn.startsWith(HEALTH_RECOMMEND_START)) {
                DrHealthPrescription healthPrescription = healthPrescriptionMapper.getByPrescriptionNote(prescriptionSn);
                if (Objects.isNull(healthPrescription)) {
                    log.error("未获取到对应的处方实例,参数为:{}", prescriptionSn);
                    return null;
                }
                recommendType = MedicationRecom.RECOM_TYPE_HEALTH;
                instanceId = healthPrescription.getId();
            } else {
                if (prescriptionSn.startsWith(RECOMMEND_PRESCRIPTION_START)) {
                    List<PrescriptionInstanceRelation> instanceRelations = prescriptionInstanceRelationService.listByParentSn(prescriptionSn);
                    if (CollUtil.isEmpty(instanceRelations)) {
                        log.error("处方实例为空,prescriptionSn:{}", prescriptionSn);
                        return null;
                    }
                    PrescriptionInstanceRelation prescriptionInstanceRelation = instanceRelations.stream().findFirst().get();
                    prescriptionSn = prescriptionInstanceRelation.getInstanceSn();
                }
                MedicationRecom medicationRecom = drMedicationRecomService.getOnlinePresInfoBySerialNumber(prescriptionSn);
                if (Objects.isNull(medicationRecom)) {
                    log.error("未获取到对应的处方实例,参数为:{}", prescriptionSn);
                    return null;
                }
                recommendType = medicationRecom.getRecomType();
                instanceId = medicationRecom.getId();
            }
            prescriptionSn = null;
        }
        // 参数校验
        if (StrUtil.isBlank(prescriptionSn)) {
            Assert.isTrue(Objects.nonNull(recommendType) && Objects.nonNull(instanceId), () -> new BusinessException(ExceptionCodes.PARAM_ERROR));
        }
        // 2.获取联合处方的关联详情
        List<PrescriptionInstanceRelation> prescriptionInstanceRelationList = getInstanceRelations(prescriptionSn, recommendType, instanceId);
        // 3.处方明细信息 + 处方价格信息
        Pair<Long, List<UnitePrescriptionDetailVO.PrescriptionDetailVO>> prescriptionDetailVOListPair = buildPrescriptionDetailVOList(prescriptionSn, prescriptionInstanceRelationList, instanceId);
        Long totalPrice = prescriptionDetailVOListPair.getKey();
        List<UnitePrescriptionDetailVO.PrescriptionDetailVO> prescriptionDetailVOList = prescriptionDetailVOListPair.getValue();
        if (CollUtil.isEmpty(prescriptionDetailVOList)) {
            log.error("根据入参未获取到任何处方实例信息,请求的入参为:prescriptionSn:{},recommendType:{},instanceId:{}", prescriptionSn, recommendType, instanceId);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "未获取到处方信息");
        }

        // 4.组装诊断信息
        Set<Long> instanceIdList = prescriptionInstanceRelationList.stream()
                .filter(s -> s.getInstanceType().equals(PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue()) || s.getInstanceType().equals(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue()))
                .map(PrescriptionInstanceRelation::getInstanceId)
                .collect(Collectors.toSet());
        Map<Integer, Set<DiagnosisVO>> diagnosisVOSMap = new HashMap<>();
        List<DiagnosisVO> diagnosisVOS = Lists.newArrayList();
        if (CollectionUtil.isNotEmpty(instanceIdList)) {
            diagnosisVOS = medicationRecomMapper.listDiagnosisListByRecomIds(instanceIdList);
            diagnosisVOSMap = diagnosisVOS.stream().collect(Collectors.groupingBy(DiagnosisVO::getDiagnosisType, toSet()));
        }
        // 5.组装最终的结果
        UnitePrescriptionDetailVO prescriptionDetailVO = UnitePrescriptionDetailVO.builder()
                .prescriptionDetailVOList(prescriptionDetailVOList.stream().filter(s -> !s.getPrescriptionType().equals(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())).sorted(Comparator.comparing(UnitePrescriptionDetailVO.PrescriptionDetailVO::getPrescriptionType)).collect(Collectors.toList()))
                .healthPrescriptionDetailVO(prescriptionDetailVOList.stream().filter(s -> s.getPrescriptionType().equals(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())).findFirst().orElse(null))
                .westernDiagnoses(diagnosisVOSMap.get(DiagnosisConstant.DIAGNOSIS))
                .chineseDiagnoses(diagnosisVOSMap.get(DiagnosisConstant.CHINESE_DIAGNOSIS))
                .medicineAmount(BigDecimalUtil.F2Y(totalPrice))
                .parentSn(prescriptionSn)
                .build();
        mergeMedication(prescriptionDetailVO.getPrescriptionDetailVOList());
        return prescriptionDetailVO;
    }

    @Override
    public ApplicationRecordVO mapToApplicationRecordVO(UnitePrescriptionDetailVO vo) {
        ApplicationRecordVO result = new ApplicationRecordVO();
        result.setChineseMedicine(Boolean.FALSE);
        // 1. 西医诊断名称
        Set<DiagnosisVO> westernDiagnoses = vo.getWesternDiagnoses();
        if (westernDiagnoses != null) {
            List<String> westernDiagnosisNames = westernDiagnoses.stream().map(DiagnosisVO::getName).filter(Objects::nonNull).collect(Collectors.toList());
            result.setWesternDiagnosis(westernDiagnosisNames);
        } else {
            result.setWesternDiagnosis(Collections.emptyList());
        }

        // 2. 中医诊断名称
        Set<DiagnosisVO> chineseDiagnoses = vo.getChineseDiagnoses();
        if (chineseDiagnoses != null) {
            List<String> chineseDiagnosisNames = chineseDiagnoses.stream().map(DiagnosisVO::getName).filter(Objects::nonNull).collect(Collectors.toList());
            result.setChineseDiagnosis(chineseDiagnosisNames);
        } else {
            result.setChineseDiagnosis(Collections.emptyList());
        }


        // 3. 合并中西处方和健康辅助方的药品skuName和quantity
        List<ApplicationRecordVO.MedicineItem> medicineItems = new ArrayList<>();

        // 中西处方药品
        List<UnitePrescriptionDetailVO.PrescriptionDetailVO> detailVOList = vo.getPrescriptionDetailVOList();
        if (detailVOList != null) {
            for (UnitePrescriptionDetailVO.PrescriptionDetailVO detailVO : detailVOList) {
                List<UnitePrescriptionDetailVO.MedicineDetailVO> medicineDetailVOList = detailVO.getMedicineDetailVOList();
                if (medicineDetailVOList != null) {
                    for (UnitePrescriptionDetailVO.MedicineDetailVO md : medicineDetailVOList) {
                        if (md.getSkuName() != null && md.getQuantity() != null) {
                            ApplicationRecordVO.MedicineItem item = new ApplicationRecordVO.MedicineItem();
                            item.setSkuName(md.getSkuName());
                            item.setQuantity(md.getQuantity().intValue());
                            medicineItems.add(item);
                        }
                    }
                }
            }
        }

        // 健康辅助方药品
        UnitePrescriptionDetailVO.PrescriptionDetailVO healthDetail = vo.getHealthPrescriptionDetailVO();
        if (healthDetail != null && healthDetail.getMedicineDetailVOList() != null) {
            for (UnitePrescriptionDetailVO.MedicineDetailVO md : healthDetail.getMedicineDetailVOList()) {
                if (md.getSkuName() != null && md.getQuantity() != null) {
                    ApplicationRecordVO.MedicineItem item = new ApplicationRecordVO.MedicineItem();
                    item.setSkuName(md.getSkuName());
                    item.setQuantity(md.getQuantity().intValue());
                    medicineItems.add(item);
                }
            }
        }

        result.setSkuNameList(medicineItems);

        //中医证型情况
        if (vo.getPrescriptionDetailVOList().size() == 1 && vo.getChineseDiagnoses() != null && vo.getChineseDiagnoses().stream().anyMatch(d -> Objects.equals(d.getDiagnosisType(), DiagnosisVO.CHINESE_DIAGNOSIS))) {
            List<ApplicationRecordVO.MedicineItem> medicineItem = new ArrayList<>();
            ApplicationRecordVO.MedicineItem item = new ApplicationRecordVO.MedicineItem();
            item.setSkuName("中药处方");
            item.setQuantity(0);
            medicineItem.add(item);
            result.setSkuNameList(medicineItem);
            result.setChineseMedicine(Boolean.TRUE);
        }
        return result;
    }

    private Integer determineFlag(String prescriptionSn, Integer recommendType, Long instanceId, UnitePrescriptionDetailVO prescriptionDetailVO) {
        //健康辅助方
        if (prescriptionSn == null && recommendType != null && instanceId != null) {
            return 2;
        }
        //中/西情况
        if (prescriptionSn != null && recommendType == null && instanceId == null) {
            // 如果父编号不为空，还需要判断一下是否仅有健康辅助方，如果是不能申请续方
            if (CollectionUtil.isEmpty(prescriptionDetailVO.getPrescriptionDetailVOList()) && Objects.nonNull(prescriptionDetailVO.getHealthPrescriptionDetailVO())) {
                return 2;
            } else {
                return 1;
            }
        }
        return 0;
    }

    @Override
    public void repairUnpaidBacklogInfo(Long ucUserId, List<String> parentSnList) {
        log.info("start invoke repaireUnpaidBacklogInfo,ucUserId:{},parentSnList:{}", ucUserId, parentSnList);
        List<PrescriptionInstanceRelation> parentPrescriptionInstanceRelations = Lists.newArrayList();
        if (CollectionUtil.isNotEmpty(parentSnList)) {
            parentPrescriptionInstanceRelations.addAll(prescriptionInstanceRelationService.queryByInstanceSns(parentSnList));
        } else {
            //获取未下单购物车信息
            List<OrderCartItemVO> orderCartItemVOList = orderRemoteApi.getNotBuyCartItemInfo(ucUserId).getData();
            if (CollectionUtil.isNotEmpty(orderCartItemVOList)) {
                List<Long> healthInstanceIds = orderCartItemVOList.stream().filter(s -> s.getBusinessType().equals(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())).map(OrderCartItemVO::getBusinessId).collect(toList());
                List<Long> westernInstanceIds = orderCartItemVOList.stream().filter(s -> !s.getBusinessType().equals(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())).map(OrderCartItemVO::getBusinessId).collect(toList());
                if (CollectionUtil.isNotEmpty(westernInstanceIds)) {
                    westernInstanceIds = drMedicationRecomService.list(new LambdaQueryWrapper<MedicationRecom>().in(MedicationRecom::getId, westernInstanceIds).eq(MedicationRecom::getInvalid, 0))
                            .stream().map(MedicationRecom::getId).collect(toList());
                    if (CollectionUtil.isNotEmpty(westernInstanceIds)) {
                        List<String> parentSns = prescriptionInstanceRelationService.getBaseMapper().selectList(new LambdaQueryWrapper<PrescriptionInstanceRelation>()
                                .in(PrescriptionInstanceRelation::getInstanceId, westernInstanceIds)
                                .ne(PrescriptionInstanceRelation::getInstanceBusinessType, PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())
                                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue())).stream().map(PrescriptionInstanceRelation::getParentSn).distinct().collect(Collectors.toList());
                        if (CollectionUtil.isNotEmpty(parentSns)) {
                            parentPrescriptionInstanceRelations.addAll(prescriptionInstanceRelationService.queryByInstanceSns(parentSns));
                        }
                    }
                }
                if (CollectionUtil.isNotEmpty(healthInstanceIds)) {
                    healthInstanceIds = healthPrescriptionMapper.selectList(new LambdaQueryWrapper<DrHealthPrescription>().in(DrHealthPrescription::getId, healthInstanceIds).eq(DrHealthPrescription::getInvalid, 0))
                            .stream().map(DrHealthPrescription::getId).collect(toList());
                    if (CollectionUtil.isNotEmpty(healthInstanceIds)) {
                        List<String> parentSns = prescriptionInstanceRelationService.getBaseMapper().selectList(new LambdaQueryWrapper<PrescriptionInstanceRelation>()
                                .in(PrescriptionInstanceRelation::getInstanceId, healthInstanceIds)
                                .eq(PrescriptionInstanceRelation::getInstanceBusinessType, PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())
                                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue())).stream().map(PrescriptionInstanceRelation::getParentSn).distinct().collect(Collectors.toList());
                        if (CollectionUtil.isNotEmpty(parentSns)) {
                            parentPrescriptionInstanceRelations.addAll(prescriptionInstanceRelationService.queryByInstanceSns(parentSns));
                        }
                    }
                }
            }
        }
        if (CollectionUtil.isNotEmpty(parentPrescriptionInstanceRelations)) {
            for (PrescriptionInstanceRelation parentPrescriptionInstanceRelation : parentPrescriptionInstanceRelations) {
                //生成处方待支付待办
                patientBacklogHandler.sendHandlePatientBacklogDelayMq(PatientBacklogBusinessTypeEnum.PRESCRIPTION_UNPAID.getValue(),
                        PatientBacklogOperationEnum.CREATE_PRESCRIPTION_UNPAID.getValue(), parentPrescriptionInstanceRelation.getUcPatientId(),
                        null, null, null, parentPrescriptionInstanceRelation.getInstanceSn(), null, 0L, 0);
                //发送失效处方待支付待办MQ
                long delaySeconds = (parentPrescriptionInstanceRelation.getCreatedAt().plusDays(3).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli() - System.currentTimeMillis()) / 1000;
                patientBacklogHandler.sendCompleteOrInvalidPatientBacklogDelayMq(PatientBacklogBusinessTypeEnum.PRESCRIPTION_UNPAID.getValue(),
                        PatientBacklogOperationEnum.EXPIRE_PRESCRIPTION_UNPAID.getValue(), parentPrescriptionInstanceRelation.getInstanceSn(), delaySeconds);
            }
        }
        log.info("end invoke repaireUnpaidBacklogInfo");
    }

    @Override
    public List<PrescriptionUnpaidBacklogVO.UnpaidPrescriptionDetail> getUnitePrescriptionDetail(List<String> prescriptionSnList) {
        if (CollectionUtil.isEmpty(prescriptionSnList)) {
            return Lists.newArrayList();
        }
        List<PrescriptionInstanceRelation> prescriptionInstanceRelationList = prescriptionInstanceRelationService.queryPrescriptionByParentSn(prescriptionSnList);
        if (CollectionUtil.isEmpty(prescriptionInstanceRelationList)) {
            return Lists.newArrayList();
        }
        Map<String, List<PrescriptionInstanceRelation>> prescriptionInstanceRelationMap = prescriptionInstanceRelationList.stream().collect(groupingBy(PrescriptionInstanceRelation::getParentSn));
        Set<String> instanceSnList = prescriptionInstanceRelationList.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(toSet());
        List<PrescriptionInstanceMedicationPolicy> medicationPolicyList = prescriptionInstanceMedicationPolicyService.getPolicyListByInstanceSnList(instanceSnList);
        if (CollectionUtil.isEmpty(medicationPolicyList)) {
            return Lists.newArrayList();
        }
        //医生信息
        List<DoctorVO> doctorVOList = doctorFacadePlus.selectByDoctorIdList(prescriptionInstanceRelationList.stream().map(PrescriptionInstanceRelation::getDoctorId).distinct().collect(toList()));
        Map<Long, DoctorVO> doctorVOMap = Optional.ofNullable(doctorVOList).orElse(Lists.newArrayList()).stream().collect(toMap(DoctorVO::getId, Function.identity()));
        //患者信息
        List<PatientVO> patientVOS = patientFacadePlus.selectByUcUserIds(prescriptionInstanceRelationList.stream().map(PrescriptionInstanceRelation::getUcPatientId).distinct().collect(toList()));
        Map<Long, PatientVO> patientVOMap = Optional.ofNullable(patientVOS).orElse(Lists.newArrayList()).stream().collect(toMap(PatientVO::getUcUserId, Function.identity()));
        //药品图片
        Map<String, String> skuImageInfo = Maps.newHashMap();
        Set<String> skuCodeList = medicationPolicyList.stream().filter(s -> !s.getBusinessType().equals(MedicationPolicyBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())).map(PrescriptionInstanceMedicationPolicy::getSkuCode).collect(Collectors.toSet());
        if (CollectionUtil.isNotEmpty(skuCodeList)) {
            skuImageInfo.putAll(productRemotePlus.getSkuImageInfo(skuCodeList));
        }
        List<String> xdfSkuCodeList = medicationPolicyList.stream().filter(s -> s.getBusinessType().equals(MedicationPolicyBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())).map(PrescriptionInstanceMedicationPolicy::getSkuCode).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(xdfSkuCodeList)) {
            skuImageInfo.putAll(batchQueryXdfImage(xdfSkuCodeList));
        }
        List<AmrRelationPrescription> amrRelationPrescriptionList = amrRelationPrescriptionService.getListByInstanceSnList(prescriptionSnList);
        Map<String, AmrRelationPrescription> amrRelationPrescriptionMap = amrRelationPrescriptionList.stream().collect(toMap(AmrRelationPrescription::getPrescriptionSn, Function.identity()));
        Map<Long, AdvanceMedicalRecord> advanceMedicalRecordMap =Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(amrRelationPrescriptionList)) {
            advanceMedicalRecordMap.putAll(advanceMedicalRecordService.listByIds(amrRelationPrescriptionList.stream().map(AmrRelationPrescription::getAdvanceMedicalRecordId).collect(toSet())).stream().collect(toMap(AdvanceMedicalRecord::getId, Function.identity())));
        }
        List<MallPrescriptionReq> mallPrescriptionReqList = Lists.newArrayList();
        prescriptionInstanceRelationList.stream().collect(groupingBy(PrescriptionInstanceRelation::getInstanceType)).forEach((k, v) -> {
            if (k.equals(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue())) {
                v.stream().collect(groupingBy(s -> s.getInstanceBusinessType() == 1)).forEach((k1, v1) -> {
                    if (k1) {
                        mallPrescriptionReqList.add(MallPrescriptionReq.builder()
                                .prescriptionIdList(v1.stream().map(PrescriptionInstanceRelation::getInstanceId).collect(toList()))
                                .prescriptionType(com.drstrong.health.order.constants.enums.PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode())
                                .build());
                    } else {
                        mallPrescriptionReqList.add(MallPrescriptionReq.builder()
                                .prescriptionIdList(v1.stream().map(PrescriptionInstanceRelation::getInstanceId).collect(toList()))
                                .prescriptionType(com.drstrong.health.order.constants.enums.PrescriptionTypeEnum.CHINESE_PRESCRIPTION_TYPE.getCode())
                                .build());
                    }
                });
            } else {
                mallPrescriptionReqList.add(MallPrescriptionReq.builder()
                        .prescriptionIdList(v.stream().map(PrescriptionInstanceRelation::getInstanceId).collect(toList()))
                        .prescriptionType(k)
                        .build());
            }
        });
        Map<String, OrderCartItemVO> orderCartItemVOMap = orderRemoteApi.getCartItemInfo(mallPrescriptionReqList).getData().stream().collect(toMap(s -> s.getBusinessId().toString() + StrUtil.C_COLON + s.getBusinessType().toString(), Function.identity()));
        String chineseImage = productFeignPlus.getChinesefDefaultImage(DosageTypeEnum.DISPENSING_GRANULES.getType());
        List<PrescriptionUnpaidBacklogVO.UnpaidPrescriptionDetail> details = prescriptionSnList.stream().map(prescriptionSn -> {
            List<PrescriptionInstanceRelation> instanceRelations = prescriptionInstanceRelationMap.get(prescriptionSn);
            List<Long> cartItemIds = Lists.newArrayList();
            Boolean waitPay = Boolean.FALSE;
            for (PrescriptionInstanceRelation instanceRelation : instanceRelations) {
                if (instanceRelation.getInstanceType().equals(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue()) && instanceRelation.getInstanceBusinessType() == 1) {
                    instanceRelation.setInstanceType(com.drstrong.health.order.constants.enums.PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode());
                }
                OrderCartItemVO orderCartItemVO = orderCartItemVOMap.get(instanceRelation.getInstanceId().toString() + StrUtil.C_COLON + instanceRelation.getInstanceType().toString());
                if (Objects.nonNull(orderCartItemVO)) {
                    waitPay = ObjectUtil.equal(orderCartItemVO.getDelFlag(), DelFlagEnum.YES.getValue());
                    cartItemIds.add(orderCartItemVO.getId());
                }
            }
            //非普通中药
            Set<String> chineseInstances = instanceRelations.stream().filter(s -> s.getInstanceType().equals(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue()) && s.getInstanceBusinessType() == 0).map(PrescriptionInstanceRelation::getInstanceSn).collect(toSet());
            Set<String> instances = instanceRelations.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(toSet());
            List<PrescriptionUnpaidBacklogVO.MedicineDetailVO> medicineDetailVOS = medicationPolicyList.stream().filter(s -> instances.contains(s.getInstanceSn()) && !chineseInstances.contains(s.getInstanceSn())).map(s -> {
                TreatmentPlanInfoVO.SaleFeeInfo saleFeeInfo = BeanUtil.copyProperties(s.getSaleFeeInfo(), TreatmentPlanInfoVO.SaleFeeInfo.class);
                return PrescriptionUnpaidBacklogVO.MedicineDetailVO.builder()
                        .skuId(s.getSkuId())
                        .skuCode(s.getSkuCode())
                        .skuName(s.getSkuName())
                        .quantity(BigDecimal.valueOf(s.getSkuNum()))
                        .image(skuImageInfo.get(s.getSkuCode()))
                        .salePrice(BigDecimalUtil.F2Y(saleFeeInfo.getStoreFinalPrice().longValue()))
                        .build();
            }).collect(toList());
            //普通中药
            medicationPolicyList.stream().filter(s -> chineseInstances.contains(s.getInstanceSn())).collect(groupingBy(PrescriptionInstanceMedicationPolicy::getInstanceSn)).forEach((k, v) -> {
                AtomicReference<Long> salePrice = new AtomicReference<>(0L);
                v.stream().forEach(s -> {
                    TreatmentPlanInfoVO.SaleFeeInfo saleFeeInfo = BeanUtil.copyProperties(s.getSaleFeeInfo(), TreatmentPlanInfoVO.SaleFeeInfo.class);
                    salePrice.updateAndGet(v1 -> v1 + saleFeeInfo.getMedicineFee().longValue() + saleFeeInfo.getPolicyFee().longValue() + saleFeeInfo.getDoctorSelfSetFee().longValue() + saleFeeInfo.getServiceRoundOffFee().longValue() - saleFeeInfo.getPolicyPreferentialFee().longValue());
                });
                medicineDetailVOS.add(PrescriptionUnpaidBacklogVO.MedicineDetailVO.builder()
                        .skuName("中药处方")
                        .image(chineseImage)
                        .salePrice(BigDecimalUtil.F2Y(salePrice.get()))
                        .build());
            });
            PrescriptionUnpaidBacklogVO.UnpaidPrescriptionDetail unpaidPrescriptionDetail = PrescriptionUnpaidBacklogVO.UnpaidPrescriptionDetail.builder()
                    .ucPatientId(instanceRelations.iterator().next().getUcPatientId())
                    .patientProfileId(instanceRelations.iterator().next().getPatientProfileId())
                    .serialNumber(prescriptionSn)
                    .ucDoctorId(instanceRelations.iterator().next().getUcDoctorId())
                    .doctorName(doctorVOMap.getOrDefault(instanceRelations.iterator().next().getDoctorId(), new DoctorVO()).getName())
                    .patientName(Objects.nonNull(patientVOMap.get(instanceRelations.iterator().next().getUcPatientId())) ? patientVOMap.get(instanceRelations.iterator().next().getUcPatientId()).getName() : CharSequenceUtil.EMPTY)
                    .cartItemIdList(cartItemIds)
                    .medicineDetailVOList(medicineDetailVOS)
                    .waitPay(waitPay)
                    .createTime(instanceRelations.iterator().next().getCreatedAt())
                    .build();
            AmrRelationPrescription amrRelationPrescription = amrRelationPrescriptionMap.get(prescriptionSn);
            if (Objects.nonNull(amrRelationPrescription) && ObjectUtil.equals(1, amrRelationPrescription.getReceiveState())) {
                AdvanceMedicalRecord advanceMedicalRecord = advanceMedicalRecordMap.get(amrRelationPrescription.getAdvanceMedicalRecordId());
                if (Objects.nonNull(advanceMedicalRecord) && ObjectUtil.equals(3, advanceMedicalRecord.getMedicalRecordType()) && advanceMedicalRecord.getInformationState() == 0) {
                    unpaidPrescriptionDetail.setWaitPerfectFlag(Boolean.TRUE);
                    unpaidPrescriptionDetail.setPatientName(null);
                }
            }
            return unpaidPrescriptionDetail;
        }).collect(toList());

        // 处理就诊人  列表
        List<Long> ucPatientIds = details.stream().map(PrescriptionUnpaidBacklogVO.UnpaidPrescriptionDetail::getUcPatientId).distinct().collect(toList());
        List<PatientProfileCommonVO> profileCommonVOS = recomUtil.listPatientProfileCommonBatch(null, ucPatientIds);
        details.forEach(s -> s.setPatientProfileCommonVO(recomUtil.getPatientProfileCommonVO(s.getUcPatientId(), s.getPatientProfileId(), profileCommonVOS)));

        return details;
    }

    @Override
    public List<XufangRemindBacklogVO> getXufangRemindPrescriptionInfo(List<String> prescriptionSnList) {
        if (CollectionUtil.isEmpty(prescriptionSnList)) {
            return Lists.newArrayList();
        }
        List<PrescriptionInstanceRelation> prescriptionInstanceRelationList = prescriptionInstanceRelationService.queryPrescriptionByParentSn(prescriptionSnList);
        if (CollectionUtil.isEmpty(prescriptionInstanceRelationList)) {
            return Lists.newArrayList();
        }
        Map<String, List<PrescriptionInstanceRelation>> prescriptionInstanceRelationMap = prescriptionInstanceRelationList.stream().collect(groupingBy(PrescriptionInstanceRelation::getParentSn));
        Set<String> instanceSnList = prescriptionInstanceRelationList.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(toSet());

        List<PrescriptionInstanceMedicationPolicy> medicationPolicyList = prescriptionInstanceMedicationPolicyService.getPolicyListByInstanceSnList(instanceSnList);
        if (CollectionUtil.isEmpty(medicationPolicyList)) {
            return Lists.newArrayList();
        }
        //诊断信息
        Map<Long, List<DrMedicationRecomDiagnosis>> drMedicationRecomDiagnosisMap = Maps.newHashMap();
        Set<Long> nonHealthRelationIds = prescriptionInstanceRelationList.stream().filter(s -> !PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue().equals(s.getInstanceType())).map(PrescriptionInstanceRelation::getInstanceId).collect(Collectors.toSet());
        if (CollectionUtil.isNotEmpty(nonHealthRelationIds)) {
            drMedicationRecomDiagnosisMap.putAll(drMedicationRecomDiagnosisMapper.selectList(new LambdaQueryWrapper<DrMedicationRecomDiagnosis>().in(DrMedicationRecomDiagnosis::getRecommendId, nonHealthRelationIds))
                    .stream().collect(Collectors.groupingBy(DrMedicationRecomDiagnosis::getRecommendId)));
        }
        return prescriptionSnList.stream().map(prescriptionSn -> {
            List<PrescriptionInstanceRelation> instanceRelations = prescriptionInstanceRelationMap.get(prescriptionSn);
            Boolean singleHealthPrescriptionFlag = instanceRelations.size() == 1 && instanceRelations.iterator().next().getInstanceBusinessType().equals(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue());
            Set<String> chineseInstances = instanceRelations.stream().filter(s -> s.getInstanceType().equals(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue()) && s.getInstanceBusinessType() == 0).map(PrescriptionInstanceRelation::getInstanceSn).collect(toSet());
            Set<Long> instanceIds = instanceRelations.stream().map(PrescriptionInstanceRelation::getInstanceId).collect(toSet());
            List<XufangRemindBacklogVO.MedicineDetailVO> medicineDetailVOS = medicationPolicyList.stream().filter(s -> instanceIds.contains(s.getInstanceId()) && !chineseInstances.contains(s.getInstanceSn())).map(s -> {
                return XufangRemindBacklogVO.MedicineDetailVO.builder()
                        .skuCode(s.getSkuCode())
                        .skuName(s.getSkuName())
                        .quantity(BigDecimal.valueOf(s.getSkuNum()))
                        .build();
            }).collect(toList());
            //普通中药
            medicationPolicyList.stream().filter(s -> chineseInstances.contains(s.getInstanceSn())).collect(groupingBy(PrescriptionInstanceMedicationPolicy::getInstanceSn)).forEach((k, v) -> {
                medicineDetailVOS.add(XufangRemindBacklogVO.MedicineDetailVO.builder()
                        .skuName("中药处方")
                        .build());
            });
            Set<DiagnosisVO> westernDiagnoses = Sets.newHashSet();
            Set<DiagnosisVO> chineseDiagnoses = Sets.newHashSet();
            instanceIds.forEach(s -> {
                List<DrMedicationRecomDiagnosis> drMedicationRecomDiagnoses = drMedicationRecomDiagnosisMap.get(s);
                if (Objects.nonNull(drMedicationRecomDiagnoses)) {
                    for (DrMedicationRecomDiagnosis drMedicationRecomDiagnosis : drMedicationRecomDiagnoses) {
                        DiagnosisVO diagnosisVO = DiagnosisVO.builder()
                                .id(drMedicationRecomDiagnosis.getDiagnosisId())
                                .diagnosisType(drMedicationRecomDiagnosis.getDiagnosisType())
                                .name(drMedicationRecomDiagnosis.getName())
                                .build();
                        if (drMedicationRecomDiagnosis.getDiagnosisType().equals(DiagnosisConstant.DIAGNOSIS)) {
                            westernDiagnoses.add(diagnosisVO);
                        } else {
                            chineseDiagnoses.add(diagnosisVO);
                        }
                    }
                }
            });
            return XufangRemindBacklogVO.builder()
                    .westernDiagnoses(westernDiagnoses)
                    .chineseDiagnoses(chineseDiagnoses)
                    .serialNumber(prescriptionSn)
                    .singleHealthPrescriptionFlag(singleHealthPrescriptionFlag)
                    .medicineDetailVOList(medicineDetailVOS)
                    .skuNameList(medicineDetailVOS.stream().map(XufangRemindBacklogVO.MedicineDetailVO::getSkuName).collect(toList()))
                    .createdAt(instanceRelations.iterator().next().getCreatedAt())
                    .showButtons(Lists.newArrayList(1))
                    .build();
        }).collect(toList());
    }

    @Override
    public List<EfficacyFollowupBacklogVO> getEfficacyFollowupPrescriptionInfo(List<String> serialNumberList) {
        if (CollectionUtil.isEmpty(serialNumberList)) {
            return Lists.newArrayList();
        }
        List<PrescriptionInstanceRelation> prescriptionInstanceRelations = prescriptionInstanceRelationService.queryByInstanceSns(serialNumberList);
        Map<String, List<PrescriptionInstanceRelation>> relationMap =Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(prescriptionInstanceRelations)) {
            List<PrescriptionInstanceRelation> noNormalprescriptionInstanceRelations = prescriptionInstanceRelations.stream().filter(s -> StrUtil.isEmpty(s.getParentSn()) || !s.getParentSn().startsWith("L")).collect(toList());
            if (CollectionUtil.isNotEmpty(noNormalprescriptionInstanceRelations)) {
                relationMap.putAll(noNormalprescriptionInstanceRelations.stream().collect(groupingBy(PrescriptionInstanceRelation::getInstanceSn)));
            }
            prescriptionInstanceRelations = prescriptionInstanceRelationService.queryPrescriptionByParentSn(prescriptionInstanceRelations.stream().map(PrescriptionInstanceRelation::getParentSn).collect(Collectors.toList()));
        }
        relationMap.putAll(prescriptionInstanceRelations.stream().collect(groupingBy(PrescriptionInstanceRelation::getParentSn)));
        List<PrescriptionInstanceMedicationPolicy> medicationPolicyList = prescriptionInstanceMedicationPolicyService.getPolicyListByInstanceSnList(prescriptionInstanceRelations.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(toSet()));
        if (CollectionUtil.isEmpty(prescriptionInstanceRelations) || CollectionUtil.isEmpty(medicationPolicyList)) {
            return Lists.newArrayList();
        }
        Map<String, PrescriptionInstanceRelation> prescriptionInstanceRelationMap = prescriptionInstanceRelations.stream().collect(toMap(PrescriptionInstanceRelation::getInstanceSn, Function.identity()));
        Map<String, List<PrescriptionInstanceMedicationPolicy>> medicationPolicyMap = medicationPolicyList.stream().collect(groupingBy(PrescriptionInstanceMedicationPolicy::getInstanceSn));
        //药品图片
        Map<String, String> skuImageInfo = Maps.newHashMap();
        Set<String> skuCodeList = medicationPolicyList.stream().filter(s -> !s.getBusinessType().equals(MedicationPolicyBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())).map(PrescriptionInstanceMedicationPolicy::getSkuCode).collect(Collectors.toSet());
        if (CollectionUtil.isNotEmpty(skuCodeList)) {
            skuImageInfo.putAll(productRemotePlus.getSkuImageInfo(skuCodeList));
        }
        List<String> xdfSkuCodeList = medicationPolicyList.stream().filter(s -> s.getBusinessType().equals(MedicationPolicyBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())).map(PrescriptionInstanceMedicationPolicy::getSkuCode).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(xdfSkuCodeList)) {
            skuImageInfo.putAll(batchQueryXdfImage(xdfSkuCodeList));
        }
        //普通中药
        String image = productFeignPlus.getChinesefDefaultImage(DosageTypeEnum.DISPENSING_GRANULES.getType());
        return serialNumberList.stream().map(s -> {
            List<EfficacyFollowupBacklogVO.MedicineDetailVO> medicineDetailVOS = Lists.newArrayList();
            PrescriptionInstanceRelation relation = prescriptionInstanceRelationMap.get(s);
            List<PrescriptionInstanceRelation> relations = relationMap.getOrDefault(relation.getParentSn(), Lists.newArrayList());
            for (PrescriptionInstanceRelation prescriptionInstanceRelation : relations) {
                if (prescriptionInstanceRelation.getInstanceType().equals(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue()) && prescriptionInstanceRelation.getInstanceBusinessType() == 0) {
                    medicineDetailVOS.add(EfficacyFollowupBacklogVO.MedicineDetailVO.builder()
                            .skuName("中药处方")
                            .image(image)
                            .build());
                } else {
                    medicineDetailVOS.addAll(medicationPolicyMap.getOrDefault(prescriptionInstanceRelation.getInstanceSn(), Lists.newArrayList()).stream().map(sku -> {
                        return EfficacyFollowupBacklogVO.MedicineDetailVO.builder()
                                .skuCode(sku.getSkuCode())
                                .skuName(sku.getSkuName())
                                .quantity(BigDecimal.valueOf(sku.getSkuNum()))
                                .image(skuImageInfo.get(sku.getSkuCode()))
                                .build();
                    }).collect(toList()));
                }
            }
            return EfficacyFollowupBacklogVO.builder()
                    .serialNumbers(s)
                    .medicineDetailVOList(medicineDetailVOS)
                    .createTime(relation.getCreatedAt())
                    .build();
        }).collect(toList());
    }

    @Override
    public PageResult<PatientPrescriptionVO> getPatientPrescriptionInfoV2(Long doctorUcId, String patientProfileSearchKey, Integer pageNo, Integer pageSize, Long patientUcId) {

        List<Long> patientProfileIds = null;
        if (!StringUtils.isBlank(patientProfileSearchKey)) {
            // 处理就诊人 将搜索结果赋值到listRecommendByParamDTO  查询
            patientProfileIds = recomUtil.getSearchPatientProfileIds(patientProfileSearchKey, doctorUcId, patientUcId);
            if (CollectionUtil.isEmpty(patientProfileIds)) {
                return new PageResult<>(Lists.newArrayList(), 0, pageSize, pageSize);
            }
        }

        Page<PrescriptionInstanceRelation> page = new Page<>(pageNo, pageSize);
        IPage<PrescriptionInstanceRelation> relationIPage = prescriptionBusinessRelationMapper.pageQueryPatientPrescription(page, doctorUcId, patientUcId, patientProfileIds);
        List<PrescriptionInstanceRelation> records = relationIPage.getRecords();
        if (CollectionUtil.isEmpty(records)) {
            return new PageResult<>(Lists.newArrayList(), 0, pageSize, pageSize);
        }
        Set<String> parentSnList = records.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(Collectors.toSet());
        List<PrescriptionInstanceRelation> prescriptionInstanceRelations = Lists.newArrayList(prescriptionInstanceRelationService.listByParentSn(parentSnList));
        Map<String, List<PrescriptionInstanceRelation>> prescriptionInstanceRelationMap = prescriptionInstanceRelations.stream().collect(groupingBy(PrescriptionInstanceRelation::getParentSn));
        List<PrescriptionInstanceRelation> healthInstanceRelations = prescriptionInstanceRelations.stream().filter(s -> s.getInstanceType().equals(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())).collect(toList());
        List<PrescriptionInstanceRelation> westernInstanceRelations = prescriptionInstanceRelations.stream().filter(s -> !s.getInstanceType().equals(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())).collect(toList());
        Map<Long, DrHealthPrescription> drHealthPrescriptionMap = Maps.newHashMap();
        Map<Long, MedicationRecom> medicationRecomMap = Maps.newHashMap();
        Map<Long, DrMedicationRecomInfo> drMedicationRecomInfoMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(healthInstanceRelations)) {
            drHealthPrescriptionMap.putAll(healthPrescriptionMapper.selectBatchIds(healthInstanceRelations.stream().map(PrescriptionInstanceRelation::getInstanceId).collect(toSet()))
                    .stream().collect(toMap(DrHealthPrescription::getId, Function.identity())));
        }
        if (CollectionUtil.isNotEmpty(westernInstanceRelations)) {
            medicationRecomMap.putAll(drMedicationRecomService.listByIds(westernInstanceRelations.stream().map(PrescriptionInstanceRelation::getInstanceId).collect(toSet()))
                    .stream().collect(toMap(MedicationRecom::getId, Function.identity())));
            drMedicationRecomInfoMap.putAll(medicationRecomInfoDao.getRecomInfoByRecomIds(westernInstanceRelations.stream().map(PrescriptionInstanceRelation::getInstanceId).collect(toSet()))
                    .stream().collect(toMap(DrMedicationRecomInfo::getRecommendId, Function.identity())));
        }
        List<AmrRelationPrescription> amrRelationPrescriptionList = amrRelationPrescriptionService.getListByInstanceSnList(Lists.newArrayList(parentSnList));
        Map<String, AmrRelationPrescription> amrRelationPrescriptionMap = Maps.newHashMap();
        Map<Long, AdvanceMedicalRecord> advanceMedicalRecordMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(amrRelationPrescriptionList)) {
            amrRelationPrescriptionMap.putAll(amrRelationPrescriptionList.stream().collect(toMap(AmrRelationPrescription::getPrescriptionSn, Function.identity())));
            advanceMedicalRecordMap.putAll(advanceMedicalRecordService.listByIds(amrRelationPrescriptionList.stream().filter(s -> s.getAdvanceMedicalRecordId() != 0).map(AmrRelationPrescription::getAdvanceMedicalRecordId).collect(toList()))
                    .stream().collect(toMap(AdvanceMedicalRecord::getId, Function.identity())));
        }
        List<PatientPrescriptionVO> patientPrescriptionVOList = records.stream().map(s -> {
            List<PrescriptionInstanceRelation> relations = prescriptionInstanceRelationMap.get(s.getInstanceSn());
            Integer type = 1;
            AmrRelationPrescription amrRelationPrescription = amrRelationPrescriptionMap.get(s.getInstanceSn());
            AdvanceMedicalRecord advanceMedicalRecord = null;
            if (Objects.nonNull(amrRelationPrescription)) {
                advanceMedicalRecord = advanceMedicalRecordMap.get(amrRelationPrescription.getAdvanceMedicalRecordId());
                if (advanceMedicalRecord.getMedicalRecordType().equals(AdvanceMedicalRecordTypeEnum.MEDICATION_RECOMMENDATION.getValue()) && advanceMedicalRecord.getInformationState() == 0) {
                    type = 2;
                }
            }
            String patientName = CharSequenceUtil.EMPTY;
            Integer patientGender = null;
            Integer patientAge = null;
            if (Objects.isNull(amrRelationPrescription) || Objects.isNull(advanceMedicalRecord) || advanceMedicalRecord.getInformationState() == 1) {
                if (relations.iterator().next().getInstanceType().equals(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())) {
                    DrHealthPrescription healthPrescription = drHealthPrescriptionMap.get(relations.iterator().next().getInstanceId());
                    patientName = healthPrescription.getPatientName();
                    patientGender = healthPrescription.getPatientGender();
                    patientAge = healthPrescription.getPatientAge();
                } else if (!relations.iterator().next().getInstanceType().equals(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())) {
                    MedicationRecom medicationRecom = medicationRecomMap.get(relations.iterator().next().getInstanceId());
                    DrMedicationRecomInfo drMedicationRecomInfo = drMedicationRecomInfoMap.get(medicationRecom.getId());
                    if (Objects.nonNull(drMedicationRecomInfo)) {
                        patientName = drMedicationRecomInfo.getPatientName();
                        patientGender = drMedicationRecomInfo.getPatientGender();
                        patientAge = drMedicationRecomInfo.getPatientAge();
                    }
                }
            }
            Integer status = 4;
            if (s.getBuyState() > 0) {
                status = 3;
            } else {
                if (relations.iterator().next().getInstanceType().equals(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())) {
                    DrHealthPrescription healthPrescription = drHealthPrescriptionMap.get(relations.iterator().next().getInstanceId());
                    if (Objects.nonNull(healthPrescription) && healthPrescription.getInvalid() == 1) {
                        status = 1;
                    } else if (Objects.nonNull(healthPrescription) && healthPrescription.getExpireAt().before(new Date())) {
                        status = 2;
                    }
                } else if (!relations.iterator().next().getInstanceType().equals(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())) {
                    MedicationRecom medicationRecom = medicationRecomMap.get(relations.iterator().next().getInstanceId());
                    if (Objects.nonNull(medicationRecom) && medicationRecom.getInvalid() == 1) {
                        status = 1;
                    } else if (Objects.nonNull(medicationRecom) && medicationRecom.getExpireAt().before(new Date())) {
                        status = 2;
                    }
                } else {
                    status = 4;
                }
            }
            return PatientPrescriptionVO.builder()
                    .serialNumber(s.getInstanceSn())
                    .patientProfileId(s.getPatientProfileId())
                    .type(type)
                    .status(status)
                    .ucPatientId(s.getUcPatientId())
                    .ucDoctorId(s.getUcDoctorId())
                    .patientName(patientName)
                    .patientGender(patientGender)
                    .patientAge(patientAge)
                    .createTime(s.getCreatedAt())
                    .build();
        }).collect(toList());


        // 处理就诊人
        List<Long> ucPatientIds = patientPrescriptionVOList.stream().map(PatientPrescriptionVO::getUcPatientId).distinct().collect(toList());
        List<PatientProfileCommonVO> profileCommonVOS = recomUtil.listPatientProfileCommonBatch(null, ucPatientIds);
        patientPrescriptionVOList.forEach(s -> s.setPatientProfileCommonVO(recomUtil.getPatientProfileCommonVO(s.getUcPatientId(), s.getPatientProfileId(), profileCommonVOS)));
        return new PageResult<>(patientPrescriptionVOList, (int) relationIPage.getTotal(), (int) relationIPage.getSize(), (int) relationIPage.getCurrent());
    }

    @Override
    public PageResult<PatientPrescriptionVO> getPatientPrescriptionInfo(Long doctorUcId, Integer pageNo, Integer pageSize, Long patientUcId) {
        return getPatientPrescriptionInfoV2(doctorUcId, null, pageNo, pageSize, patientUcId);
    }

    @Override
    public List<PrescriptionSimpleInfo> getRecentPrescriptionInfo(Long doctorUcId, Long patientUcId) {
        List<PrescriptionInstanceRelation> prescriptionInstanceRelations = prescriptionInstanceRelationService.list(new LambdaQueryWrapper<PrescriptionInstanceRelation>()
                .eq(PrescriptionInstanceRelation::getUcDoctorId, doctorUcId)
                .eq(PrescriptionInstanceRelation::getUcPatientId, patientUcId)
                .isNotNull(PrescriptionInstanceRelation::getParentSn)
                .ne(PrescriptionInstanceRelation::getParentSn, CharSequenceUtil.EMPTY)
                .gt(PrescriptionInstanceRelation::getCreatedAt, LocalDateTime.now().minusDays(3))
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(PrescriptionInstanceRelation::getId));
        if (CollUtil.isEmpty(prescriptionInstanceRelations)) {
            return Lists.newArrayList();
        }
        List<String> recomSns = prescriptionInstanceRelations.stream().filter(s -> !s.getInstanceType().equals(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())).map(PrescriptionInstanceRelation::getInstanceSn).collect(toList());
        List<String> healthRecomSns = prescriptionInstanceRelations.stream().filter(s -> s.getInstanceType().equals(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())).map(PrescriptionInstanceRelation::getInstanceSn).collect(toList());
        if (CollUtil.isNotEmpty(recomSns)) {
            recomSns = drMedicationRecomService.list(new LambdaQueryWrapper<MedicationRecom>().in(MedicationRecom::getSerialNumber, recomSns)
                    .gt(MedicationRecom::getExpireAt, LocalDateTime.now())
                    .eq(MedicationRecom::getInvalid, 0)).stream().map(MedicationRecom::getSerialNumber).collect(toList());
        }
        if (CollUtil.isNotEmpty(healthRecomSns)) {
            healthRecomSns = healthPrescriptionMapper.selectList(new LambdaQueryWrapper<DrHealthPrescription>().in(DrHealthPrescription::getSerialNumber, healthRecomSns)
                    .eq(DrHealthPrescription::getInvalid, 0)
                    .gt(DrHealthPrescription::getExpireAt, LocalDateTime.now())).stream().map(DrHealthPrescription::getSerialNumber).collect(toList());
        }
        List<UnitePrescriptionDetailVO> unitePrescriptionDetailVOList = Lists.newArrayList();
        List<String> finalRecomSns = recomSns;
        List<String> finalHealthRecomSns = healthRecomSns;
        prescriptionInstanceRelations.stream().collect(groupingBy(PrescriptionInstanceRelation::getParentSn)).forEach((k, v) -> {
            AtomicReference<Boolean> flag = new AtomicReference<>(Boolean.TRUE);
            v.forEach(s -> {
                flag.set(finalRecomSns.contains(s.getInstanceSn()) || finalHealthRecomSns.contains(s.getInstanceSn()));
            });
            if (flag.get()) {
                unitePrescriptionDetailVOList.add(unitePrescriptionDetail(k, null, null));
            }
        });
/*        if (CollectionUtil.isNotEmpty(prescriptionInstanceRelations)) {
            Set<String> parentSns = prescriptionInstanceRelations.stream().map(PrescriptionInstanceRelation::getParentSn).collect(toSet());
            parentSns.forEach(s -> unitePrescriptionDetailVOList.add(unitePrescriptionDetail(s, null, null)));
        }
        if (prescriptionInstanceRelations.size() < 3) {
            List<MedicationRecom> medicationRecoms = drMedicationRecomService.list(new LambdaQueryWrapper<MedicationRecom>().eq(MedicationRecom::getUcPatientId, patientUcId)
                    .eq(MedicationRecom::getUcPatientId, doctorUcId)
                    .orderByDesc(MedicationRecom::getId)
                    .last("limit " + (3 - unitePrescriptionDetailVOList.size())));
            if (CollectionUtil.isNotEmpty(medicationRecoms)) {
                medicationRecoms.forEach(s -> unitePrescriptionDetailVOList.add(unitePrescriptionDetail(null, PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue(), s.getId())));
            }
        }*/
        List<PrescriptionSimpleInfo> result = Lists.newArrayList();
        for (UnitePrescriptionDetailVO unitePrescriptionDetailVO : unitePrescriptionDetailVOList) {
            List<PrescriptionSimpleInfo.MedicineDetailVO> medicineDetailVOList = Lists.newArrayList();
            if (CollectionUtil.isNotEmpty(unitePrescriptionDetailVO.getPrescriptionDetailVOList())) {
                for (UnitePrescriptionDetailVO.PrescriptionDetailVO detailVO : unitePrescriptionDetailVO.getPrescriptionDetailVOList()) {
                    // 获取处方类型
                    Integer prescriptionType = detailVO.getPrescriptionType();

                    if (CollectionUtil.isNotEmpty(detailVO.getMedicineDetailVOList())) {
                        for (UnitePrescriptionDetailVO.MedicineDetailVO medicineDetailVO : detailVO.getMedicineDetailVOList()) {
                            PrescriptionSimpleInfo.MedicineDetailVO copyProperties = BeanUtil.copyProperties(medicineDetailVO, PrescriptionSimpleInfo.MedicineDetailVO.class);
                            // 如果是中药或者协定方
                            if (Objects.equals(MedicationRecom.RECOM_TYPE_CHINESE, prescriptionType)) {
                                copyProperties.setDosageTypeStr(detailVO.getDosageTypeStr());
                                copyProperties.setDosageType(detailVO.getDosageType());
                            }
                            medicineDetailVOList.add(copyProperties);
                        }
                    }
                }
            }
            if (Objects.nonNull(unitePrescriptionDetailVO.getHealthPrescriptionDetailVO())) {
                if (CollectionUtil.isNotEmpty(unitePrescriptionDetailVO.getHealthPrescriptionDetailVO().getMedicineDetailVOList())) {
                    for (UnitePrescriptionDetailVO.MedicineDetailVO medicineDetailVO : unitePrescriptionDetailVO.getHealthPrescriptionDetailVO().getMedicineDetailVOList()) {
                        medicineDetailVOList.add(BeanUtil.copyProperties(medicineDetailVO, PrescriptionSimpleInfo.MedicineDetailVO.class));
                    }
                }
            }
            PrescriptionSimpleInfo simpleInfo = PrescriptionSimpleInfo.builder()
                    .serialNumber(unitePrescriptionDetailVO.getSerialNumber())
                    .chineseDiagnoses(BeanUtil.copyToList(unitePrescriptionDetailVO.getChineseDiagnoses(), PrescriptionSimpleInfo.DiagnosisVO.class))
                    .westernDiagnoses(BeanUtil.copyToList(unitePrescriptionDetailVO.getWesternDiagnoses(), PrescriptionSimpleInfo.DiagnosisVO.class))
                    .medicineDetailVOS(medicineDetailVOList)
                    .revisitTime(Optional.ofNullable(unitePrescriptionDetailVO.getRevisitInfoVO()).map(UnitePrescriptionDetailVO.RevisitInfoVO::getRevisitTime).orElse(null))
                    .revisitType(Optional.ofNullable(unitePrescriptionDetailVO.getRevisitInfoVO()).map(UnitePrescriptionDetailVO.RevisitInfoVO::getRevisitType).orElse(null))
                    .createTime(unitePrescriptionDetailVO.getCreateTime())
                    .status(unitePrescriptionDetailVO.getStatus())
                    .invalidFlag(unitePrescriptionDetailVO.getInvalid() > 0)
                    .expireFlag(unitePrescriptionDetailVO.getExpireStatus() > 0)
                    .build();
            result.add(simpleInfo);
        }
        result = result.stream().sorted(Comparator.comparing(PrescriptionSimpleInfo::getCreateTime).reversed()).collect(toList());
        return result;
    }

    @Override
    public PrescriptionSimpleInfo getRecentOnePrescriptionInfo(Long doctorUcId, Long patientUcId) {
        MedicationRecom recomOne = drMedicationRecomService.getOne(
                new LambdaQueryWrapper<MedicationRecom>()
                        .eq(MedicationRecom::getInvalid, 0)
                        .eq(MedicationRecom::getUcDoctorId, doctorUcId)
                        .eq(MedicationRecom::getUcPatientId, patientUcId)
                        .orderByDesc(MedicationRecom::getId)
                        .last("limit 1")
        );

        DrHealthPrescription healthOne = healthPrescriptionMapper.selectOne(
                new LambdaQueryWrapper<DrHealthPrescription>()
                        .eq(DrHealthPrescription::getInvalid, 0)
                        .eq(DrHealthPrescription::getStatus, 1)
                        .eq(DrHealthPrescription::getUcDoctorId, doctorUcId)
                        .eq(DrHealthPrescription::getUcPatientId, patientUcId)
                        .orderByDesc(DrHealthPrescription::getId)
                        .last("limit 1")
        );

        //对比recomOne和healthOne 选出最新的
        String instanceSn = getNoExpireAndInvalidNewInstanceSn(recomOne, healthOne);
        if (StrUtil.isBlank(instanceSn)) {
            return null;
        }
        PrescriptionInstanceRelation sonInstance = prescriptionInstanceRelationService.queryByInstanceSn(instanceSn);
        if (sonInstance == null){
            return null;
        }
        List<PrescriptionInstanceRelation> prescriptionInstanceRelations = prescriptionInstanceRelationService.listByParentSn(sonInstance.getParentSn());
        List<String> recomSns = prescriptionInstanceRelations.stream().filter(s -> !s.getInstanceType().equals(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())).map(PrescriptionInstanceRelation::getInstanceSn).collect(toList());
        List<String> healthRecomSns = prescriptionInstanceRelations.stream().filter(s -> s.getInstanceType().equals(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())).map(PrescriptionInstanceRelation::getInstanceSn).collect(toList());
        List<UnitePrescriptionDetailVO> unitePrescriptionDetailVOList = Lists.newArrayList();
        List<String> finalRecomSns = recomSns;
        List<String> finalHealthRecomSns = healthRecomSns;
        prescriptionInstanceRelations.stream().collect(groupingBy(PrescriptionInstanceRelation::getParentSn)).forEach((k, v) -> {
            AtomicReference<Boolean> flag = new AtomicReference<>(Boolean.TRUE);
            v.forEach(s -> {
                flag.set(finalRecomSns.contains(s.getInstanceSn()) || finalHealthRecomSns.contains(s.getInstanceSn()));
            });
            if (flag.get()) {
                unitePrescriptionDetailVOList.add(unitePrescriptionDetail(k, null, null));
            }
        });
        List<PrescriptionSimpleInfo> result = Lists.newArrayList();
        for (UnitePrescriptionDetailVO unitePrescriptionDetailVO : unitePrescriptionDetailVOList) {
            List<PrescriptionSimpleInfo.MedicineDetailVO> medicineDetailVOList = Lists.newArrayList();
            if (CollectionUtil.isNotEmpty(unitePrescriptionDetailVO.getPrescriptionDetailVOList())) {
                for (UnitePrescriptionDetailVO.PrescriptionDetailVO detailVO : unitePrescriptionDetailVO.getPrescriptionDetailVOList()) {
                    // 获取处方类型
                    Integer prescriptionType = detailVO.getPrescriptionType();

                    if (CollectionUtil.isNotEmpty(detailVO.getMedicineDetailVOList())) {
                        for (UnitePrescriptionDetailVO.MedicineDetailVO medicineDetailVO : detailVO.getMedicineDetailVOList()) {
                            PrescriptionSimpleInfo.MedicineDetailVO copyProperties = BeanUtil.copyProperties(medicineDetailVO, PrescriptionSimpleInfo.MedicineDetailVO.class);
                            // 如果是中药或者协定方
                            if (Objects.equals(MedicationRecom.RECOM_TYPE_CHINESE, prescriptionType)) {
                                copyProperties.setDosageTypeStr(detailVO.getDosageTypeStr());
                                copyProperties.setDosageType(detailVO.getDosageType());
                            }
                            medicineDetailVOList.add(copyProperties);
                        }
                    }
                }
            }
            if (Objects.nonNull(unitePrescriptionDetailVO.getHealthPrescriptionDetailVO())) {
                if (CollectionUtil.isNotEmpty(unitePrescriptionDetailVO.getHealthPrescriptionDetailVO().getMedicineDetailVOList())) {
                    for (UnitePrescriptionDetailVO.MedicineDetailVO medicineDetailVO : unitePrescriptionDetailVO.getHealthPrescriptionDetailVO().getMedicineDetailVOList()) {
                        medicineDetailVOList.add(BeanUtil.copyProperties(medicineDetailVO, PrescriptionSimpleInfo.MedicineDetailVO.class));
                    }
                }
            }
            PrescriptionSimpleInfo simpleInfo = PrescriptionSimpleInfo.builder()
                    .serialNumber(unitePrescriptionDetailVO.getSerialNumber())
                    .chineseDiagnoses(BeanUtil.copyToList(unitePrescriptionDetailVO.getChineseDiagnoses(), PrescriptionSimpleInfo.DiagnosisVO.class))
                    .westernDiagnoses(BeanUtil.copyToList(unitePrescriptionDetailVO.getWesternDiagnoses(), PrescriptionSimpleInfo.DiagnosisVO.class))
                    .medicineDetailVOS(medicineDetailVOList)
                    .revisitTime(Optional.ofNullable(unitePrescriptionDetailVO.getRevisitInfoVO()).map(UnitePrescriptionDetailVO.RevisitInfoVO::getRevisitTime).orElse(null))
                    .revisitType(Optional.ofNullable(unitePrescriptionDetailVO.getRevisitInfoVO()).map(UnitePrescriptionDetailVO.RevisitInfoVO::getRevisitType).orElse(null))
                    .createTime(unitePrescriptionDetailVO.getCreateTime())
                    .status(unitePrescriptionDetailVO.getStatus())
                    .invalidFlag(unitePrescriptionDetailVO.getInvalid() > 0)
                    .expireFlag(unitePrescriptionDetailVO.getExpireStatus() > 0)
                    .build();
            result.add(simpleInfo);
        }
        result = result.stream().sorted(Comparator.comparing(PrescriptionSimpleInfo::getCreateTime).reversed()).collect(toList());
        return result.stream().findFirst().orElse(null);
    }

    private String getNoExpireAndInvalidNewInstanceSn(MedicationRecom recomOne, DrHealthPrescription healthOne) {
        if (recomOne == null && healthOne == null) {
            return null;
        } else if (recomOne == null) {
            return healthOne.getSerialNumber();
        } else if (healthOne == null) {
            return recomOne.getSerialNumber();
        } else {
            // 两个都不为null，比较创建时间，选择最新的
            Date recomCreatedAt = recomOne.getCreatedAt();
            Date healthCreatedAt = healthOne.getCreatedAt();

            if (recomCreatedAt.after(healthCreatedAt)) {
                return recomOne.getSerialNumber();
            } else {
                return healthOne.getSerialNumber();
            }
        }
    }

    public PrescriptionSimpleInfo getRecentPurchasedPrescriptionWithinHalfYear(Long doctorUcId, Long patientUcPatientId) {

        LocalDateTime halfYearAgo = LocalDateTime.now().minusMonths(6);

        // 需要的购买状态
        List<Integer> purchaseStates = Arrays.asList(
                InstanceBuyStateEnum.ALL_PURCHASE.getValue(),
                InstanceBuyStateEnum.PARTIAL_PURCHASE.getValue()
        );

        // 直接查列表，再取第一条（按ID倒序即最近）
        List<PrescriptionInstanceRelation> list = prescriptionInstanceRelationService.list(new LambdaQueryWrapper<PrescriptionInstanceRelation>()
                        .select(
                                PrescriptionInstanceRelation::getParentSn,
                                PrescriptionInstanceRelation::getBuyState,
                                PrescriptionInstanceRelation::getCreatedAt
                        )
                        .eq(PrescriptionInstanceRelation::getUcDoctorId, doctorUcId)
                        .eq(PrescriptionInstanceRelation::getUcPatientId, patientUcPatientId)
                        .in(PrescriptionInstanceRelation::getBuyState, purchaseStates)
                        .ge(PrescriptionInstanceRelation::getCreatedAt, halfYearAgo)
                        .isNotNull(PrescriptionInstanceRelation::getParentSn)
                        .ne(PrescriptionInstanceRelation::getParentSn, "")
                        .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue())
                        .orderByDesc(PrescriptionInstanceRelation::getId)
        );

        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        PrescriptionInstanceRelation r = list.get(0);

        PrescriptionSimpleInfo info = new PrescriptionSimpleInfo();
        info.setSerialNumber(r.getParentSn());
        info.setStatus(r.getBuyState());
        info.setCreateTime(r.getCreatedAt());
        return info;
    }

    public PrescriptionSimpleInfo getRecentPrescription(Long ucDoctorId, Long ucPatientId) {
        PrescriptionParentInfoResponse recomInfo = prescriptionInstanceRelationMapper.findLatestRecomParentByUcIds(ucDoctorId, ucPatientId);

        PrescriptionParentInfoResponse healthInfo = prescriptionInstanceRelationMapper.findLatestHealthParentByUcIds(ucDoctorId, ucPatientId);

        if (recomInfo == null && healthInfo == null) {
            return null;
        }

        if (recomInfo == null) {
            return buildPrescriptionSimpleInfo(healthInfo);
        }
        if (healthInfo == null) {
            return buildPrescriptionSimpleInfo(recomInfo);
        }

        if (Objects.equals(recomInfo.getParentSn(), healthInfo.getParentSn())) {
            return buildPrescriptionSimpleInfo(recomInfo);
        }

        PrescriptionParentInfoResponse finalInfo = recomInfo.getPirCreatedAt().isAfter(healthInfo.getPirCreatedAt()) ? recomInfo : healthInfo;

        return buildPrescriptionSimpleInfo(finalInfo);
    }

    private PrescriptionSimpleInfo buildPrescriptionSimpleInfo(PrescriptionParentInfoResponse info) {
        return PrescriptionSimpleInfo.builder()
                .serialNumber(info.getParentSn())
                .createTime(info.getPirCreatedAt())
                .build();
    }


    @Override
    public RecentPrescriptionRequireCheckVO checkRecentPrescriptionRequireFlag(Long doctorUcId, Long patientUcId) {

        // 查近半年最近一次购买的处方
        PrescriptionSimpleInfo recent = getRecentPurchasedPrescriptionWithinHalfYear(doctorUcId, patientUcId);
        PrescriptionSimpleInfo recentPrescription = getRecentPrescription(doctorUcId, patientUcId);
        if (recent == null && recentPrescription==null) {
            // 没查到
            return buildResult(null,null,false,false);
        }
        if (recent == null) {
            return buildResult(null, recentPrescription.getSerialNumber(),false,true);
        }
        if (recentPrescription==null) {
            return buildResult(recent.getSerialNumber(),null,true,false);
        }

        // 查到最近一次购买的处方
        return buildResult(recent.getSerialNumber(), recentPrescription.getSerialNumber(),true,true);
    }




    private RecentPrescriptionRequireCheckVO buildResult(String parentSerialNumber, String prescriptionSn,Boolean hasRequire,Boolean hasRequirePrescriptionSn) {
        log.info("查询最近一次购买处方，满足条件的父处方parentSn:{}",parentSerialNumber);
        log.info("查询最近一次处方，满足条件的父处方parentSn:{}",prescriptionSn);
        return RecentPrescriptionRequireCheckVO.builder()
                .parentSerialNumber(parentSerialNumber)
                .prescriptionSn(prescriptionSn)
                .hasRequire(hasRequire)
                .hasRequirePrescriptionSn(hasRequirePrescriptionSn)
                .build();
    }

    /**
     * 查看联合处方详情,如果是新的联合处方数据,传prescriptionSn,历史处方数据传recommendType和instanceId
     *
     * @author liuqiuyi
     * @date 2024/9/5 14:47
     */
    @Override
    public UnitePrescriptionDetailVO unitePrescriptionDetail(String prescriptionSn, Integer recommendType, Long instanceId) {
        if (StrUtil.isEmpty(prescriptionSn) && (recommendType == null || recommendType == 0) && instanceId != null) {
            // 兼容处理预约单过来的情况, 查询dr_medication 表
            MedicationRecom medicationRecom = drMedicationRecomService.getById(instanceId);
            if (medicationRecom != null) {
                prescriptionSn = medicationRecom.getSerialNumber();
            }
        }

        // 如果处方笺编号不是L开头，说明是历史数据进行查询（有些历史数据中的数据没有处方类型，所以只能根据处方笺编号判断）
        if (ObjectUtil.isNotNull(recommendType) && ObjectUtil.isNotNull(instanceId) && ObjectUtil.equals(recommendType, PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())) {
            PrescriptionInstanceRelation prescriptionInstanceRelation = prescriptionInstanceRelationService.queryByInstanceIdAndInstanceType(instanceId, recommendType);
            if (ObjectUtil.isNotNull(prescriptionInstanceRelation)) {
                prescriptionSn = prescriptionInstanceRelation.getParentSn();
            }
        }

        Long patientProfileId = 0L;
        Long ucPatientId = 0L;
        if (StrUtil.isNotBlank(prescriptionSn) && !prescriptionSn.startsWith(UNITED_RECOMMEND_START)) {
            if (prescriptionSn.startsWith(HEALTH_RECOMMEND_START)) {
                DrHealthPrescription healthPrescription = healthPrescriptionMapper.getByPrescriptionNote(prescriptionSn);
                if (Objects.isNull(healthPrescription)) {
                    log.error("未获取到对应的处方实例,参数为:{}", prescriptionSn);
                    return null;
                }
                recommendType = MedicationRecom.RECOM_TYPE_HEALTH;
                instanceId = healthPrescription.getId();
                patientProfileId = healthPrescription.getPatientProfileId();
                ucPatientId = healthPrescription.getUcPatientId();
            } else {
                if (prescriptionSn.startsWith(RECOMMEND_PRESCRIPTION_START)) {
                    List<PrescriptionInstanceRelation> instanceRelations = prescriptionInstanceRelationService.listByParentSn(prescriptionSn);
                    if (CollUtil.isEmpty(instanceRelations)) {
                        log.error("处方实例为空,prescriptionSn:{}", prescriptionSn);
                        return null;
                    }
                    PrescriptionInstanceRelation prescriptionInstanceRelation = instanceRelations.stream().findFirst().get();
                    prescriptionSn = prescriptionInstanceRelation.getInstanceSn();
                }
                MedicationRecom medicationRecom = drMedicationRecomService.getOnlinePresInfoBySerialNumber(prescriptionSn);
                if (Objects.isNull(medicationRecom)) {
                    log.error("未获取到对应的处方实例,参数为:{}", prescriptionSn);
                    return null;
                }
                recommendType = medicationRecom.getRecomType();
                instanceId = medicationRecom.getId();
                patientProfileId = medicationRecom.getPatientProfileId();
                ucPatientId = medicationRecom.getUcPatientId();
            }
            prescriptionSn = null;
        }
        // 参数校验
        if (StrUtil.isBlank(prescriptionSn)) {
            Assert.isTrue(Objects.nonNull(recommendType) && Objects.nonNull(instanceId), () -> new BusinessException(ExceptionCodes.PARAM_ERROR));
        }
        // 2.获取联合处方的关联详情
        List<PrescriptionInstanceRelation> prescriptionInstanceRelationList = getInstanceRelations(prescriptionSn, recommendType, instanceId);

        if (CollectionUtil.isNotEmpty(prescriptionInstanceRelationList)) {
            if (patientProfileId == null || patientProfileId <= 0) {
                patientProfileId = prescriptionInstanceRelationList.get(0).getPatientProfileId();
            }
            if (ucPatientId == null || ucPatientId <= 0) {
                ucPatientId = prescriptionInstanceRelationList.get(0).getUcPatientId();
            }
        }

        // 判断是不是用药建议详情
        Integer unionPrescriptionInnerType = recomUtil.checkUnionPrescriptionInnerType(prescriptionSn);
        AmrRelationPrescription amrRelationPrescription = amrRelationPrescriptionService.getByInstanceSn(prescriptionSn);
        AdvanceMedicalRecord advanceMedicalRecord = null;
        if (ObjectUtil.isNotNull(amrRelationPrescription)) {
            advanceMedicalRecord = advanceMedicalRecordService.getById(amrRelationPrescription.getAdvanceMedicalRecordId());
        }
        // 3.处方明细信息 + 处方价格信息
        Pair<Long, List<UnitePrescriptionDetailVO.PrescriptionDetailVO>> prescriptionDetailVOListPair = new Pair<>(0L, Lists.newArrayList());
        // 如果父处方还没有审核完毕，并且是用药建议，那么就取用药建议的值
        PrescriptionInstanceRelation parentInstanceRelation = prescriptionInstanceRelationService.queryByInstanceSn(prescriptionSn);
        if (ObjectUtil.isNotNull(parentInstanceRelation) && ObjectUtil.notEqual(PrescriptionConstant.YES_SEND_STATE, parentInstanceRelation.getSendState())
                && ObjectUtil.equals(UnionPrescriptionInnerEnum.MEDICATION_RECOMMENDATION.getCode(), unionPrescriptionInnerType)) {
            if (ObjectUtil.isNotNull(advanceMedicalRecord)) {
                String prescriptionParam = advanceMedicalRecord.getPrescriptionParam();
                RecomParamVO recomParamVO = JSONUtil.toBean(prescriptionParam, RecomParamVO.class);
                List<AdvanceMedicalRecordDetailVO.MedicineDetailVO> medicineDetailVOList = advanceMedicalRecordService.getMedicalDetailVOForAdvice(recomParamVO);
                prescriptionDetailVOListPair = buildPrescriptionDetailVOList(medicineDetailVOList, parentInstanceRelation);
            }
        } else {
            prescriptionDetailVOListPair = buildPrescriptionDetailVOList(prescriptionSn, prescriptionInstanceRelationList, instanceId);
        }
        // 3.处方明细信息 + 处方价格信息
        Long totalPrice = prescriptionDetailVOListPair.getKey();
        List<UnitePrescriptionDetailVO.PrescriptionDetailVO> prescriptionDetailVOList = prescriptionDetailVOListPair.getValue();
        if (CollUtil.isEmpty(prescriptionDetailVOList)) {
            log.error("根据入参未获取到任何处方实例信息,请求的入参为:prescriptionSn:{},recommendType:{},instanceId:{}", prescriptionSn, recommendType, instanceId);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "未获取到处方信息");
        }
        // 4.组装诊断信息
        Set<Long> instanceIdList = prescriptionInstanceRelationList.stream()
                .filter(s -> s.getInstanceType().equals(PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue()) || s.getInstanceType().equals(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue()))
                .map(PrescriptionInstanceRelation::getInstanceId)
                .collect(Collectors.toSet());
        Map<Integer, Set<DiagnosisVO>> diagnosisVOSMap = new HashMap<>();
        List<DiagnosisVO> diagnosisVOS = Lists.newArrayList();
        if (CollectionUtil.isNotEmpty(instanceIdList)) {
            diagnosisVOS = medicationRecomMapper.listDiagnosisListByRecomIds(instanceIdList);
            diagnosisVOSMap = diagnosisVOS.stream().collect(Collectors.groupingBy(DiagnosisVO::getDiagnosisType, toSet()));
        }
        // 5.组装最终的结果
        UnitePrescriptionDetailVO prescriptionDetailVO = UnitePrescriptionDetailVO.builder()

                // 处理就诊人
                .patientProfileId(patientProfileId)
                .patientProfileCommonVO(recomUtil.selectAndGetPatientProfileCommonVO(ucPatientId, patientProfileId, null))

                .prescriptionDetailVOList(prescriptionDetailVOList.stream().filter(s -> !s.getPrescriptionType().equals(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())).sorted(Comparator.comparing(UnitePrescriptionDetailVO.PrescriptionDetailVO::getPrescriptionType)).collect(Collectors.toList()))
                .healthPrescriptionDetailVO(prescriptionDetailVOList.stream().filter(s -> s.getPrescriptionType().equals(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())).findFirst().orElse(null))
                .westernDiagnoses(diagnosisVOSMap.get(DiagnosisConstant.DIAGNOSIS))
                .chineseDiagnoses(diagnosisVOSMap.get(DiagnosisConstant.CHINESE_DIAGNOSIS))
                .medicineAmount(BigDecimalUtil.F2Y(totalPrice))
                .requireApplyProcessStatus(RequireApplyProcessEnum.UN_SUBMIT.getCode())
                .build();
        if (ObjectUtil.isNotNull(amrRelationPrescription)) {
            prescriptionDetailVO.setSendMessageFlag(amrRelationPrescription.getSendMessage());
        }
        mergeMedication(prescriptionDetailVO.getPrescriptionDetailVOList());
        //有效率查询
        List<UnitePrescriptionDetailVO.MedicineDetailVO> medicineDetailVOList = new ArrayList<>();
        for (UnitePrescriptionDetailVO.PrescriptionDetailVO p : prescriptionDetailVOList) {
            medicineDetailVOList.addAll(p.getMedicineDetailVOList());
        }
        EffectiveRateVO effectiveRateVO = null;
        try {
            //找无修改的推荐处方
            effectiveRateVO = getEffectiveRateVO(prescriptionSn, diagnosisVOSMap, medicineDetailVOList, effectiveRateVO);
        } catch (Exception e) {
            log.error("患者端有效率查询异常:", e);
        }
        prescriptionDetailVO.setEffectiveRateVO(effectiveRateVO);
        // 设置处方类型
        if (StrUtil.isNotBlank(prescriptionSn)) {
            prescriptionDetailVO.setSerialNumber(prescriptionSn);
            prescriptionDetailVO.setPrescriptionType(PrescriptionTypeEnum.UNITE_PARENT_PRESCRIPTION.getValue());
            if (CollUtil.isNotEmpty(prescriptionDetailVO.getPrescriptionDetailVOList())) {
                UnitePrescriptionDetailVO.PrescriptionDetailVO detailVO = prescriptionDetailVO.getPrescriptionDetailVOList().get(0);
                prescriptionDetailVO.setRemark(detailVO.getRemark());
                prescriptionDetailVO.setMainComplaint(detailVO.getMainComplaint());
            }
        } else {
            if (CollectionUtil.isNotEmpty(prescriptionDetailVO.getPrescriptionDetailVOList())) {
                UnitePrescriptionDetailVO.PrescriptionDetailVO detailVO = prescriptionDetailVO.getPrescriptionDetailVOList().get(0);
                prescriptionDetailVO.setSerialNumber(detailVO.getSerialNumber());
                prescriptionDetailVO.setPrescriptionType(detailVO.getPrescriptionType());
                prescriptionDetailVO.setRecommendId(detailVO.getRecommendId());
            } else if (Objects.nonNull(prescriptionDetailVO.getHealthPrescriptionDetailVO())) {
                UnitePrescriptionDetailVO.PrescriptionDetailVO detailVO = prescriptionDetailVO.getHealthPrescriptionDetailVO();
                prescriptionDetailVO.setSerialNumber(detailVO.getSerialNumber());
                prescriptionDetailVO.setPrescriptionType(detailVO.getPrescriptionType());
                prescriptionDetailVO.setRecommendId(detailVO.getRecommendId());
            }
        }
        // 5.处方医患信息
        buildDoctorAndPatientInfo(prescriptionDetailVO);
        // 6.复诊信息
        // 判断是不是用药建议详情
        prescriptionDetailVO.setUnionPrescriptionInnerType(unionPrescriptionInnerType);
        // 统一获取处方关系对象（无论哪种类型都需要）
        // 6.1 计算异常认领状态 (核心逻辑) 默认可以查看
        int abnormalClaim = 0;
        if (ObjectUtil.isNotNull(amrRelationPrescription)) {
            // 已被认领(receiveState=1) 且 当前用户不是认领用户 → 不可查看(1)
            if (ObjectUtil.equals(1, amrRelationPrescription.getReceiveState()) &&
                    (StrUtil.isNotEmpty(RequestContextHolderUtil.getRequest().getHeader(GlobalConstant.USER_ID_HEADER)) && !ObjectUtil.equals(UserUtil.getUserId(), amrRelationPrescription.getUcPatientId()))) {
                abnormalClaim = 1;
            }
        }
        prescriptionDetailVO.setAbnormalClaim(abnormalClaim);
        if (ObjectUtil.equals(UnionPrescriptionInnerEnum.MEDICATION_RECOMMENDATION.getCode(), unionPrescriptionInnerType)) {
            // 复诊信息从用药建议中取（没有患者ID，不会有复诊信息）
            if (ObjectUtil.isNotNull(advanceMedicalRecord)) {
                String prescriptionParam = advanceMedicalRecord.getPrescriptionParam();
                RecomParamVO recomParamVO = JSONUtil.toBean(prescriptionParam, RecomParamVO.class);
                AdvanceMedicalRecordDetailVO.RevisitInfoVO revisitInfoVO = BeanUtil.copyProperties(recomParamVO.getRevisitRemindInfo(), AdvanceMedicalRecordDetailVO.RevisitInfoVO.class);
                prescriptionDetailVO.setRevisitInfoVO(buildRevisitInfoVO(revisitInfoVO));
                prescriptionDetailVO.setAdvanceMedicalRecordId(amrRelationPrescription.getAdvanceMedicalRecordId());
            }
        } else if (ObjectUtil.isNotNull(advanceMedicalRecord) && ObjectUtil.notEqual(AdvanceMedicalRecordTypeEnum.MEDICATION_RECOMMENDATION, advanceMedicalRecord.getMedicalRecordType())
                && ObjectUtil.isNotNull(amrRelationPrescription) && ObjectUtil.equals(0, amrRelationPrescription.getReceiveState())) {
            String prescriptionParam = advanceMedicalRecord.getPrescriptionParam();
            RevisitRemindInfoBO revisitRemindInfoBO = null;
            if (ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.WESTERN_MEDICINE.getValue(), advanceMedicalRecord.getMedicalRecordType())) {
                RecomParamVO recomParamVO = JSONUtil.toBean(prescriptionParam, RecomParamVO.class);
                revisitRemindInfoBO = ObjectUtil.isNotEmpty(recomParamVO.getNewRevisitRemindInfo()) ? recomParamVO.getNewRevisitRemindInfo() : recomParamVO.getRevisitRemindInfo();
            } else if (ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.CHINESE_MEDICINE.getValue(), advanceMedicalRecord.getMedicalRecordType())) {
                ChineseMedicinePrescriptionAddVO cmpVOTemp = JSONUtil.toBean(prescriptionParam, ChineseMedicinePrescriptionAddVO.class);
                revisitRemindInfoBO = ObjectUtil.isNotEmpty(cmpVOTemp.getNewRevisitRemindInfo()) ? cmpVOTemp.getNewRevisitRemindInfo() : cmpVOTemp.getRevisitRemindInfo();
            }
            if (ObjectUtil.isNotNull(revisitRemindInfoBO)) {
                AdvanceMedicalRecordDetailVO.RevisitInfoVO revisitInfoVO = BeanUtil.copyProperties(revisitRemindInfoBO, AdvanceMedicalRecordDetailVO.RevisitInfoVO.class);
                prescriptionDetailVO.setRevisitInfoVO(buildRevisitInfoVO(revisitInfoVO));
            }
        } else {
            CureReserveDTO cureReserveDTO = null;
            if (PrescriptionTypeEnum.UNITE_PARENT_PRESCRIPTION.getValue().equals(prescriptionDetailVO.getPrescriptionType())) {
                List<String> recommendIdList = prescriptionDetailVO.getPrescriptionDetailVOList().stream().map(s -> s.getRecommendId().toString()).collect(toList());
                if (CollectionUtils.isNotEmpty(recommendIdList)) {
                    List<CureReserveDTO> cureReserveDTOS = cureConsultFeignClient.getCureReserveByBusinessTypeAndIds(2, recommendIdList).getData();
                    if (CollectionUtils.isNotEmpty(cureReserveDTOS)) {
                        cureReserveDTO = cureReserveDTOS.iterator().next();
                    }
                }
            } else {
                cureReserveDTO = cureConsultFeignClient.getCureReserveByBusinessTypeAndId(2, instanceId.toString()).getData();
            }
            if (Objects.nonNull(cureReserveDTO) && Objects.nonNull(cureReserveDTO.getCureReserveId())) {
                convertRevisitInfoVO(cureReserveDTO, prescriptionDetailVO);
            }
        }
        // 7.诊疗服务费查询
        TreatmentServiceFeeSettingLogRequest request = new TreatmentServiceFeeSettingLogRequest();
        if (PrescriptionTypeEnum.UNITE_PARENT_PRESCRIPTION.getValue().equals(prescriptionDetailVO.getPrescriptionType())) {
            request.setRecommendSnList(prescriptionDetailVOList.stream().map(UnitePrescriptionDetailVO.PrescriptionDetailVO::getSerialNumber).collect(toList()));
        } else {
            request.setRecommendSnList(Lists.newArrayList(prescriptionDetailVOList.iterator().next().getSerialNumber()));
        }
        if (ObjectUtil.equals(UnionPrescriptionInnerEnum.MEDICATION_RECOMMENDATION.getCode(), unionPrescriptionInnerType)) {
            // 用药建议 + 未认领（展示诊疗费用）
            String prescriptionParam = advanceMedicalRecord.getPrescriptionParam();
            RecomParamVO recomParamVO = JSONUtil.toBean(prescriptionParam, RecomParamVO.class);
            if (ObjectUtil.isNotEmpty(recomParamVO.getRecommendCureParamVO())) {
                RecommendCureParamVO recommendCureParamVO = recomParamVO.getRecommendCureParamVO();
                prescriptionDetailVO.setCureServiceAmount(recommendCureParamVO.getPayAmountYuan());
            }
        } else {
            List<TreatmentServiceFeeSettingLogResponse> treatmentServiceFeeList = cureConsultFeignClient.queryTreatmentServiceFeeSettingLogs(request).getData();
            if (CollectionUtils.isNotEmpty(treatmentServiceFeeList)) {
                prescriptionDetailVO.setCureServiceAmount(BigDecimalUtil.F2Y(treatmentServiceFeeList.iterator().next().getPayAmount()));
            }
        }
        if (StrUtil.isNotEmpty(RequestContextHolderUtil.getRequest().getHeader(GlobalConstant.ROLE_HEADER)) && AccountTypeEnum.isAssistant(UserUtil.getRole())) {
            if (CollectionUtils.isNotEmpty(prescriptionDetailVO.getPrescriptionDetailVOList())) {
                List<OrderStatusVO> orderStatusVOS = orderRemoteService.getOrderInfoByRecomId(Sets.newHashSet(prescriptionDetailVO.getPrescriptionDetailVOList().iterator().next().getRecommendId()), PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue());
                if (CollectionUtils.isNotEmpty(orderStatusVOS) && OrderStatusEnum.WAIT_PAYMENT.getCode() <= orderStatusVOS.iterator().next().getStatus() && orderStatusVOS.iterator().next().getStatus() != OrderStatusEnum.CANCELED.getCode()) {
                    prescriptionDetailVO.setBuyTime(LocalDateTimeUtil.of(orderStatusVOS.iterator().next().getPaymentAt()));
                }
            } else {
                List<OrderStatusVO> orderStatusVOS = orderRemoteService.getOrderInfoByRecomId(Sets.newHashSet(prescriptionDetailVO.getHealthPrescriptionDetailVO().getRecommendId()), PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue());
                if (CollectionUtils.isNotEmpty(orderStatusVOS) && OrderStatusEnum.WAIT_PAYMENT.getCode() <= orderStatusVOS.iterator().next().getStatus()) {
                    prescriptionDetailVO.setBuyTime(LocalDateTimeUtil.of(orderStatusVOS.iterator().next().getPaymentAt()));
                }
            }
        }
        prescriptionDetailVO.setSummationAmount(prescriptionDetailVO.getMedicineAmount().add(prescriptionDetailVO.getCureServiceAmount()));
        // 8.续方信息设值
        buildRequireInfo(prescriptionDetailVO);
        //区分是哪种详情
        Integer showflag = determineFlag(prescriptionSn, recommendType, instanceId, prescriptionDetailVO);
        //如果是健康辅助方，则走老逻辑是否展示
        if (showflag == 2 && prescriptionDetailVO.getShowRequireButton() == 1) {
            prescriptionDetailVO.setShowReapplyButton(1);
        }
        //如果是中/西情况，则走可无限续
        if (showflag == 1) {
            prescriptionDetailVO.setShowReapplyButton(1);
        }
        setCartItemId(prescriptionDetailVO);
        // 9. 设置药费、诊后病程服务费
        setTreatmentPlanFee(prescriptionDetailVO);
        DoctorVO doctorVO = getDoctorVO(prescriptionInstanceRelationList);
        //10.按钮展示
        setButtonShow(prescriptionDetailVO);
        //11.新增医生科室信息
        setDoctorDeptInfo(prescriptionDetailVO, doctorVO);
        //12.设置库存不足标识
        setStockOutFlag(prescriptionDetailVO, doctorVO);
        //13.设置购买订单号
        setOrderNo(prescriptionDetailVO);
        //14.设置原处方信息
        setOriginalPrescriptionInfo(prescriptionDetailVO);
        //15.BD端用药建议相关逻辑
        setBDSmartPrescriptionInfo(prescriptionDetailVO);
        return prescriptionDetailVO;
    }

    private void setBDSmartPrescriptionInfo(UnitePrescriptionDetailVO prescriptionDetailVO) {
        if ((!Objects.equals(prescriptionDetailVO.getInvalid(), 1) || !Objects.equals(prescriptionDetailVO.getExpireStatus(), 1))
                && StrUtil.isNotEmpty(RequestContextHolderUtil.getRequest().getHeader(GlobalConstant.ROLE_HEADER))
                && AccountTypeEnum.isAssistant(UserUtil.getRole())) {

            List<BsUserDoctorVO> bsUserDoctorVOS = assistantFeignPlus.queryBDBindDoctor(UserUtil.getUserId());
            Map<Long, BsUserDoctorVO> bindDoctorMap = bsUserDoctorVOS.stream().collect(toMap(BsUserDoctorVO::getDoctorId, e -> e, (k1, k2) -> k1));
            if (!bindDoctorMap.containsKey(prescriptionDetailVO.getDoctorId())) {
                log.info("当前BD未绑定该医生:{}", prescriptionDetailVO.getDoctorId());
                return;
            }

            //患者有号码也可打电话
            PatientVO patientVO = null;
            if (prescriptionDetailVO.getPatientId() > 0) {
                patientVO = patientFacadePlus.selectById(prescriptionDetailVO.getPatientId());
                if (patientVO != null && StrUtil.isNotBlank(patientVO.getPhone())) {
                    prescriptionDetailVO.setShowCallButton(true);
                    prescriptionDetailVO.setSharePhone(patientVO.getPhone());
                }
            }

            //用药建议
            if (UnionPrescriptionInnerEnum.MEDICATION_RECOMMENDATION.getCode().equals(prescriptionDetailVO.getUnionPrescriptionInnerType())) {
                List<AmrRelationAndAdvanceRecordVO> amrRelationAndAdvanceRecordVOS = recomUtil.queryAmrRelationAndAdvanceRecordVOList(Sets.newHashSet(prescriptionDetailVO.getSerialNumber()));
                Map<String, AmrRelationAndAdvanceRecordVO> amrMap = amrRelationAndAdvanceRecordVOS.stream().collect(toMap(AmrRelationAndAdvanceRecordVO::getPrescriptionSn, v -> v, (k1, k2) -> k1));
                AmrRelationAndAdvanceRecordVO vo = amrMap.get(prescriptionDetailVO.getSerialNumber());
                if (Objects.nonNull(vo)) {
                    if (StrUtil.isNotEmpty(vo.getSharePhone())) {
                        prescriptionDetailVO.setShowCallButton(true);
                        prescriptionDetailVO.setSharePhone(vo.getSharePhone());
                    }
                    if (Objects.nonNull(vo.getShareType())) {
                        if (vo.getShareType() == 3) {
                            //判断患者是否扫码
                            UcScanRecordResponse ucScanRecordResponse = ucUserFacadePlus.queryLastSmartScan(prescriptionDetailVO.getSerialNumber(), Lists.newArrayList(UcUserSourceEnum.PATIENT_MEDICATION_ADVICE_DETAIL_CODE.getValue()));
                            //分享按钮展示
                            prescriptionDetailVO.setShowShareButton(Objects.nonNull(ucScanRecordResponse) ? 1 : 0);
                            //文案展示
                            prescriptionDetailVO.setSmartPrescriptionMsg(Objects.nonNull(ucScanRecordResponse) ? SMART_PRESCRIPTION_HAS_SEND : SMART_PRESCRIPTION_HAS_CREATE);
                        } else {
                            //分享按钮展示
                            prescriptionDetailVO.setShowShareButton(vo.getShareType() > 0 ? 1 : 0);
                            //文案展示
                            prescriptionDetailVO.setSmartPrescriptionMsg(vo.getShareType() > 0 ? SMART_PRESCRIPTION_HAS_SEND : SMART_PRESCRIPTION_HAS_CREATE);
                        }


                    }

                }
            }

            if (Objects.nonNull(patientVO)) {
                //存在患者信息则展示私聊按钮
                prescriptionDetailVO.setShowPrivateChatButton(true);
            }


        }
    }

    private void setOriginalPrescriptionInfo(UnitePrescriptionDetailVO prescriptionDetailVO) {
        MedicationRequire originRequire = medicationRequireService.getOriginRequire(prescriptionDetailVO.getSerialNumber());
        if (Objects.nonNull(originRequire)){
            prescriptionDetailVO.setOriginInstanceSn(originRequire.getParentInstanceSn());
        }
    }

    private void setOrderNo(UnitePrescriptionDetailVO prescriptionDetailVO) {
        if (Objects.nonNull(prescriptionDetailVO) && prescriptionDetailVO.getStatus() == 2) {
            //设置支付过期时间
            List<OrderPrescriptionInstanceVO> instanceVOS = orderRemotePlus.listOrderPrescriptionByInstanceSns(Lists.newArrayList(prescriptionDetailVO.getSerialNumber()));
            Map<String, OrderPrescriptionInstanceVO> instanceMap = instanceVOS.stream().collect(Collectors.toMap(OrderPrescriptionInstanceVO::getInstanceSn, v -> v,(k1, k2) -> k1));
            OrderPrescriptionInstanceVO orderPrescriptionInstanceVO = instanceMap.get(prescriptionDetailVO.getSerialNumber());
            if (Objects.nonNull(orderPrescriptionInstanceVO)) {
                LocalDateTime createdAt = orderPrescriptionInstanceVO.getCreatedAt();
                //创建时间加一个小时为过期时间并转成Date
                Date expireDate = Date.from(createdAt.plusHours(1).atZone(ZoneId.systemDefault()).toInstant());
                prescriptionDetailVO.setPayExpireTime(expireDate);
                prescriptionDetailVO.setCombineOrderSn(orderPrescriptionInstanceVO.getCombineOrderSn());
            }
        }

    }

    private DoctorVO getDoctorVO(List<PrescriptionInstanceRelation> prescriptionInstanceRelationList) {
        if (CollUtil.isNotEmpty(prescriptionInstanceRelationList)){
            Long doctorId = prescriptionInstanceRelationList.stream().findFirst().map(PrescriptionInstanceRelation::getDoctorId).orElse(0L);
            return doctorFacadePlus.selectByDoctorId(doctorId);
        }
        return new DoctorVO();
    }

    private void setStockOutFlag(UnitePrescriptionDetailVO prescriptionDetailVO, DoctorVO doctorVO) {
        Integer doctorAgencyId = cmsRecordAgencyImpl.getDoctorAgencyId(doctorVO.getId());
        //西药
        List<RecommendSkuInfo> westernSkuInfos = Optional.ofNullable(prescriptionDetailVO)
                .map(UnitePrescriptionDetailVO::getPrescriptionDetailVOList)
                .orElse(Lists.newArrayList())
                .stream()
                .filter(x -> PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue().equals(x.getPrescriptionType()))
                .map(UnitePrescriptionDetailVO.PrescriptionDetailVO::getMedicineDetailVOList)
                .flatMap(Collection::stream)
                .map(m -> {
                    RecommendSkuInfo skuInfo = new RecommendSkuInfo();
                    skuInfo.setSkuId(m.getSkuId());
                    skuInfo.setQuantity(m.getQuantity().intValue());
                    return skuInfo;
                }).collect(toList());

        if (CollUtil.isNotEmpty(westernSkuInfos)) {
            markWesternInsufficient(prescriptionDetailVO, doctorVO, doctorAgencyId, westernSkuInfos);
        }

        //健康用品
        List<RecommendSkuInfo> healthSkuInfos = Optional.ofNullable(prescriptionDetailVO)
                .map(UnitePrescriptionDetailVO::getHealthPrescriptionDetailVO)
                .map(UnitePrescriptionDetailVO.PrescriptionDetailVO::getMedicineDetailVOList)
                .orElse(Lists.newArrayList())
                .stream()
                .map(m -> {
                    RecommendSkuInfo skuInfo = new RecommendSkuInfo();
                    skuInfo.setSkuId(m.getSkuId());
                    skuInfo.setQuantity(m.getQuantity().intValue());
                    return skuInfo;
                }).collect(toList());

        if (CollUtil.isNotEmpty(healthSkuInfos)) {
            markHealthInsufficient(prescriptionDetailVO, doctorVO, doctorAgencyId, healthSkuInfos);
        }

        //中药
        Optional.ofNullable(prescriptionDetailVO)
                .map(UnitePrescriptionDetailVO::getPrescriptionDetailVOList)
                .orElse(Lists.newArrayList())
                .stream()
                .filter(x -> PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue().equals(x.getPrescriptionType()) && x.getPrescriptionBusinessType() == 0)
                .findFirst()
                .ifPresent(p -> {
                    MedicationRecom medicationRecom = medicationRecomDao.get(p.getRecommendId());
                    List<MedicationRecomDetail> medicationDetail = drMedicationRecomDetailService.getMedicationDetailByPresIdAndType(Lists.newArrayList(p.getRecommendId()), 0);
                    List<RequireMedicineStockDTO> chineseSku = medicationDetail.stream()
                            .map(m -> {
                                // 转换为毫克后，乘以贴数，得到最终需要的克数值
                                BigDecimal mgGram = new BigDecimal(m.getQuantity()).multiply(new BigDecimal(10));
                                BigDecimal sumGram = mgGram.multiply(new BigDecimal(medicationRecom.getPostsNum()));
                                RequireMedicineStockDTO requireMedicineStockDTO = new RequireMedicineStockDTO();
                                requireMedicineStockDTO.setSkuId(m.getSkuId());
                                requireMedicineStockDTO.setQuantity(sumGram);
                                requireMedicineStockDTO.setDoctorId(doctorVO.getId());
                                requireMedicineStockDTO.setUcDoctorId(doctorVO.getUcUserId());
                                return requireMedicineStockDTO;
                            })
                            .collect(toList());
                    List<RequireMedicineStockDTO> chineseStockNotEnoughList = medicationRequireService.getChineseStockNotEnoughListV2(chineseSku, doctorAgencyId);
                    Set<Long> noStockMedicineIdList = chineseStockNotEnoughList.stream().map(RequireMedicineStockDTO::getSkuId).collect(toSet());
                    prescriptionDetailVO.getPrescriptionDetailVOList().forEach(pre -> {
                        pre.getMedicineDetailVOList().forEach(med -> {
                            if (noStockMedicineIdList.contains(med.getSkuId())) {
                                med.setInsufficient(Boolean.TRUE);
                            }
                        });
                    });
                });
    }

    private void markWesternInsufficient(UnitePrescriptionDetailVO prescriptionDetailVO, DoctorVO doctorVO, Integer doctorAgencyId, List<RecommendSkuInfo> healthSkuInfos) {
        List<RecommendSkuInfoVO> recommendSkuInfoVOS = checkProductStock(doctorVO, doctorAgencyId, healthSkuInfos);
        List<Long> noStockMedicineIdList = recommendSkuInfoVOS.stream()
                .map(RecommendSkuInfoVO::getId).collect(toList());
        Optional.ofNullable(prescriptionDetailVO)
                .map(UnitePrescriptionDetailVO::getPrescriptionDetailVOList)
                .orElse(Lists.newArrayList())
                .forEach(pre -> {
                    pre.getMedicineDetailVOList().forEach(med -> {
                        if (noStockMedicineIdList.contains(med.getSkuId())) {
                            med.setInsufficient(Boolean.TRUE);
                        }
                    });
                });
    }

    private void markHealthInsufficient(UnitePrescriptionDetailVO prescriptionDetailVO, DoctorVO doctorVO, Integer doctorAgencyId, List<RecommendSkuInfo> healthSkuInfos) {
        List<RecommendSkuInfoVO> recommendSkuInfoVOS = checkProductStock(doctorVO, doctorAgencyId, healthSkuInfos);
        List<Long> noStockMedicineIdList = recommendSkuInfoVOS.stream()
                .map(RecommendSkuInfoVO::getId).collect(toList());
        Optional.ofNullable(prescriptionDetailVO)
                .map(UnitePrescriptionDetailVO::getHealthPrescriptionDetailVO)
                .map(UnitePrescriptionDetailVO.PrescriptionDetailVO::getMedicineDetailVOList)
                .orElse(Lists.newArrayList())
                .forEach(med -> {
                    if (noStockMedicineIdList.contains(med.getSkuId())) {
                        med.setInsufficient(Boolean.TRUE);
                    }
                });
    }

    private List<RecommendSkuInfoVO> checkProductStock(DoctorVO doctorVO, Integer doctorAgencyId, List<RecommendSkuInfo> items) {
        RecommendSkuRequest recommendSkuRequest = RecommendSkuRequest.builder()
                .agencyId(doctorAgencyId)
                .hospitalId(doctorVO.getHospitalId())
                .cityId(doctorVO.getCityId())
                .doctorId(doctorVO.getId())
                .recommendSkuInfoList(items)
                .enableCompatibleOld(Boolean.TRUE)
                .build();
        List<RecommendSkuInfoVO> skuCodes = new ArrayList<>();
        List<RecommendSkuInfoVO> recommendSkuInfoVOList = productBussinessRemoteApi.checkProductStatus(recommendSkuRequest).getData();
        for (RecommendSkuInfoVO recommendSkuInfoVO : recommendSkuInfoVOList) {
            if (RecommendSkuInfoVO.INVENTORY_SHORTED_YES.equals(recommendSkuInfoVO.getInventoryStatus())) {
                skuCodes.add(recommendSkuInfoVO);
            }
        }

        if (CollUtil.isNotEmpty(skuCodes)){
            return skuCodes;
        }

        /**
         * sku处于下架/禁售/屏蔽状态
         */
        List<RecommendSkuInfoVO> errorSkuList = recommendSkuInfoVOList.stream().filter(i -> i.getSkuStatus() == SkuStatusBO.STATUS_NORMAL
                || i.getSaleStatus().equals(RecommendSkuInfoVO.BAN_ON_SALE_YES)).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(errorSkuList) || items.size() != recommendSkuInfoVOList.size()) {
            log.error("存在已下架或失效药品:{}", errorSkuList);
            skuCodes.addAll(errorSkuList);
        }
        return skuCodes;
    }

    private void setDoctorDeptInfo(UnitePrescriptionDetailVO prescriptionDetailVO, DoctorVO doctorVO) {
        prescriptionDetailVO.setDoctorId(doctorVO.getId());
        prescriptionDetailVO.setDepartmentId(doctorVO.getDepartmentId());
        prescriptionDetailVO.setDepartmentName(doctorVO.getDepartmentName());
        prescriptionDetailVO.setUcDoctorId(doctorVO.getUcUserId());
    }

    private void setButtonShow(UnitePrescriptionDetailVO p) {
        Set<Integer> buttons = new HashSet<>();
        if ((Objects.nonNull(p.getShowReapplyButton()) && p.getShowReapplyButton() == 1) && (Objects.nonNull(p.getUnionPrescriptionInnerType()) && p.getUnionPrescriptionInnerType() == 1) && p.getStatus() != 2) {
            //续方终态检查
            Map<String, Boolean> checked = medicationRequireService.checkHasInProgressRequire(Lists.newArrayList(p.getSerialNumber()));
            if (!checked.get(p.getSerialNumber())) {
                buttons.add(PatientMyRecomButtonsEnum.APPLY_AGAIN.getCode());
            }
        }
        if (Objects.nonNull(p.getInvalid()) && p.getInvalid() != 1) {
            if (Objects.nonNull(p.getExpireStatus()) && p.getExpireStatus() == 0) {
                if (Objects.nonNull(p.getStatus()) && p.getStatus() == 0) {
                    buttons.add(PatientMyRecomButtonsEnum.BUY_NOW.getCode());
                    buttons.remove(PatientMyRecomButtonsEnum.APPLY_AGAIN.getCode());
                }
                if (Objects.nonNull(p.getStatus()) && p.getStatus() == 2) {
                    buttons.add(PatientMyRecomButtonsEnum.GO_TO_PAY.getCode());
                }
            }
        }

        //未购买过期不展示申请续方按钮
        if ((Objects.nonNull(p.getExpireStatus()) && p.getExpireStatus() == 1) && (Objects.nonNull(p.getStatus()) && p.getStatus() == 0)) {
            buttons.remove(PatientMyRecomButtonsEnum.APPLY_AGAIN.getCode());
        }
        //已作废/已过期处方不展示按钮
        if ((Objects.nonNull(p.getInvalid()) && p.getInvalid() == 1)) {
            buttons.clear();
        }

        p.setShowButtons(new ArrayList<>(buttons));
    }

    /**
     * 转换复诊日期
     *
     * @param cureReserveDTO
     * @param prescriptionDetailVO
     */
    private void convertRevisitInfoVO(CureReserveDTO cureReserveDTO, UnitePrescriptionDetailVO prescriptionDetailVO) {
        // 自定义日期格式，包括年、月、日和上午/下午
        String revisitTime = cureReserveDTO.getReserveDate().format(DateTimeFormatter.ofPattern("yyyy年M月d日", Locale.CHINA));
        // 获取周几的中文表示
        int dayOfWeek = cureReserveDTO.getReserveDate().getDayOfWeek().getValue(); // 1=周一, 2=周二, ..., 7=周日
        String weekDay = weekDays[dayOfWeek]; // 获取对应的中文表示
        revisitTime += " " + weekDay + " " + cureReserveDTO.getReserveDate().format(DateTimeFormatter.ofPattern("a", Locale.CHINA)); // 添加周几和上午/下午
        UnitePrescriptionDetailVO.RevisitInfoVO revisitInfoVO = UnitePrescriptionDetailVO.RevisitInfoVO.builder()
                .reserveId(cureReserveDTO.getCureReserveId())
                .reserveState(cureReserveDTO.getReserveState())
                .revisitTime(revisitTime)
                .revisitType(cureReserveDTO.getRevisitType()).build();
        prescriptionDetailVO.setRevisitInfoVO(revisitInfoVO);
    }

    /**
     * 转换复诊日期
     *
     * @param revisitInfoVO
     * @return
     */
    private UnitePrescriptionDetailVO.RevisitInfoVO buildRevisitInfoVO(AdvanceMedicalRecordDetailVO.RevisitInfoVO revisitInfoVO) {
        if (ObjectUtil.isNull(revisitInfoVO)) {
            return null;
        }
        // 无需复诊
        if (revisitInfoVO.getNotNeedReserve()) {
            return null;
        }
        String revisitTime = "";
        Date reserveDate = revisitInfoVO.getReserveDate();
        if (ObjectUtil.isNotEmpty(reserveDate)) {
            try {
                // 日期格式化（线程不安全，但方法内局部使用无问题）
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy年M月d日", Locale.CHINA);
                revisitTime = dateFormat.format(reserveDate);
                // 添加星期信息
                SimpleDateFormat weekFormat = new SimpleDateFormat("E", Locale.CHINA);
                String weekDay = weekFormat.format(reserveDate);
                // 添加上午/下午信息
                SimpleDateFormat amPmFormat = new SimpleDateFormat("a", Locale.CHINA);
                String amPm = amPmFormat.format(reserveDate);
                revisitTime += " " + weekDay + " " + amPm;
                return UnitePrescriptionDetailVO.RevisitInfoVO.builder()
                        .revisitTime(revisitTime)
                        .revisitType(revisitInfoVO.getRevisitType())
                        .build();
            } catch (Exception e) {
                log.error("治疗方案详情日期格式解析错误，reserveDate:{}", reserveDate);
            }
        }
        return null;
    }

    /**
     * 处方药品合并
     *
     * @param prescriptionDetailVOList
     */
    private void mergeMedication(List<UnitePrescriptionDetailVO.PrescriptionDetailVO> prescriptionDetailVOList) {
        if (CollectionUtils.isEmpty(prescriptionDetailVOList) || StrUtil.isEmpty(RequestContextHolderUtil.getRequest().getHeader("_r")) || AccountTypeEnum.isDoctorAssistant(UserUtil.getRole())) {
            return;
        }
        prescriptionDetailVOList = prescriptionDetailVOList.stream().filter(s -> Objects.equals(s.getPrescriptionType(), PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue())).collect(toList());
        if (CollectionUtils.isEmpty(prescriptionDetailVOList)) {
            return;
        }
        List<UnitePrescriptionDetailVO.MedicineDetailVO> medicineDetailVOS = Lists.newArrayList();
        Map<String, List<UnitePrescriptionDetailVO.MedicineDetailVO>> medicineDetailVOMap = prescriptionDetailVOList.stream().flatMap(sa -> sa.getMedicineDetailVOList().stream()).collect(groupingBy(UnitePrescriptionDetailVO.MedicineDetailVO::getSkuCode));
        medicineDetailVOMap.forEach((skuCode, medicineDetailVOList) -> {
            if (medicineDetailVOList.size() > 1) {
                BigDecimal totalQuantity = medicineDetailVOList.stream().map(UnitePrescriptionDetailVO.MedicineDetailVO::getQuantity).reduce(BigDecimal.ZERO, BigDecimal::add);
                Double totalDrugCycle = medicineDetailVOList.stream().map(UnitePrescriptionDetailVO.MedicineDetailVO::getDrugCycle).reduce(0d, Double::sum);
                UnitePrescriptionDetailVO.MedicineDetailVO medicineDetailVO = medicineDetailVOList.iterator().next();
                if (medicineDetailVO.getUsageStr().contains("周期") || medicineDetailVO.getUsageStr().contains("疗程")) {
                    int lastIndex = medicineDetailVO.getUsageStr().lastIndexOf("，");
                    if (lastIndex != -1) {
                        medicineDetailVO.setUsageStr(medicineDetailVO.getUsageStr().substring(0, lastIndex) + "，疗程" + totalDrugCycle.intValue() + medicineDetailVO.getDrugCycleUnit());
                    }
                }
                medicineDetailVO.setQuantity(totalQuantity);
                medicineDetailVO.setDrugCycle(totalDrugCycle);
                medicineDetailVOS.add(medicineDetailVO);
            } else {
                medicineDetailVOS.addAll(medicineDetailVOList);
            }
        });
        prescriptionDetailVOList.forEach(s -> s.setMedicineDetailVOList(Lists.newArrayList()));
        prescriptionDetailVOList.iterator().next().setMedicineDetailVOList(medicineDetailVOS);
    }

    private EffectiveRateVO getEffectiveRateVO(String prescriptionSn, Map<Integer, Set<DiagnosisVO>> diagnosisVOS, List<UnitePrescriptionDetailVO.MedicineDetailVO> medicineDetailVOList, EffectiveRateVO effectiveRateVO) {
        log.info("getEffectiveRateVO prescriptionSn:{},diagnosisVOS:{},medicineDetailVOList:{}", prescriptionSn, diagnosisVOS, medicineDetailVOList);
        List<PrescriptionRecommendationRelation> noModifiedRecommendation = prescriptionRecommendationRelationService.findRecommendationByParentSnV2(prescriptionSn);
        //全部未修改
        if (CollUtil.isNotEmpty(noModifiedRecommendation)) {
            List<DiagnosisVO> diagnosisVOList = new ArrayList<>();
            diagnosisVOS.forEach((k, v) -> {
                diagnosisVOList.addAll(v);
            });
            List<String> skuCodes = medicineDetailVOList.stream()
                    .map(UnitePrescriptionDetailVO.MedicineDetailVO::getSkuCode)
                    .collect(Collectors.toList());
            Map<String, List<String>> prescriptionSkuMap = new HashMap<>();
            prescriptionSkuMap.put(prescriptionSn, skuCodes);
            Map<String, EffectiveRateVO> map = adsHuihuiEffectResultStatService.selectBatchDiagnosisToRecommendEffectiveRate(prescriptionSkuMap, diagnosisVOList);
            if (CollUtil.isNotEmpty(map)) {
                effectiveRateVO = map.get(prescriptionSn);
            }
        }
        return effectiveRateVO;
    }

    /**
     * 设置续方信息
     */
    private void buildRequireInfo(UnitePrescriptionDetailVO prescriptionDetailVO) {
        // 联合处方中只有健康用品时不能续方，其余都可以续方
        List<UnitePrescriptionDetailVO.PrescriptionDetailVO> prescriptionDetailVOList = prescriptionDetailVO.getPrescriptionDetailVOList();
        boolean allHealthPre = CollUtil.isNotEmpty(prescriptionDetailVOList) && prescriptionDetailVOList.stream()
                .allMatch(relation -> ObjectUtil.equal(relation.getPrescriptionType(), PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue()));
        //授权续方需求变动，健康辅助方可续方
        prescriptionDetailVO.setShowRequireButton(1);
        List<MedicationRequireInfoDTO> medicationRequireInfoDTOList = null;
        if (Objects.equals(PrescriptionTypeEnum.UNITE_PARENT_PRESCRIPTION.getValue(), prescriptionDetailVO.getPrescriptionType())) {
            medicationRequireInfoDTOList = medicationRequireService.listMedicationRequireInfoByIdOrSnList(null, Sets.newHashSet(prescriptionDetailVO.getSerialNumber()));
        } else {
            medicationRequireInfoDTOList = medicationRequireService.listMedicationRequireInfoByIdOrSnList(Sets.newHashSet(prescriptionDetailVO.getRecommendId()), null);
        }
        if (CollUtil.isEmpty(medicationRequireInfoDTOList)) {
            return;
        }
        MedicationRequireInfoDTO medicationRequireInfoDTO = medicationRequireInfoDTOList.get(0);
        prescriptionDetailVO.setRequire(medicationRequireInfoDTO.getRequire());
        prescriptionDetailVO.setRequireButton(medicationRequireInfoDTO.getRequireButton());
        prescriptionDetailVO.setFailReason(medicationRequireInfoDTO.getFailReason());
        prescriptionDetailVO.setApplyStatus(medicationRequireInfoDTO.getApplyStatus());
    }

    private void buildDoctorAndPatientInfo(UnitePrescriptionDetailVO prescriptionDetailVO) {
        // 存在中西药处方，参照之前的写法，从dr_medication_recom_info中取
        if (CollUtil.isNotEmpty(prescriptionDetailVO.getPrescriptionDetailVOList())) {
            Long recommendId = prescriptionDetailVO.getPrescriptionDetailVOList().get(0).getRecommendId();
            DrMedicationRecomInfo medicationRecomInfo = Optional.ofNullable(medicationRecomInfoDao.getRecomInfoByRecomId(recommendId)).orElse(new DrMedicationRecomInfo());
            prescriptionDetailVO.setDoctorName(medicationRecomInfo.getDoctorName());
            prescriptionDetailVO.setPatientId(medicationRecomInfo.getPatientId());
            prescriptionDetailVO.setPatientName(medicationRecomInfo.getPatientName());
            prescriptionDetailVO.setPatientGender(medicationRecomInfo.getPatientGender());
            prescriptionDetailVO.setPatientAge(medicationRecomInfo.getPatientAge());
            prescriptionDetailVO.setUcDoctorId(medicationRecomInfo.getUcDoctorId());
        } else if (ObjectUtil.isNotNull(prescriptionDetailVO.getHealthPrescriptionDetailVO())) {
            UnitePrescriptionDetailVO.PrescriptionDetailVO healthPrescriptionDetailVO = prescriptionDetailVO.getHealthPrescriptionDetailVO();
            // 仅存在健康辅助方的场景，从健康辅助方主表查询
            DrHealthPrescription healthPrescription = healthPrescriptionMapper.findById(healthPrescriptionDetailVO.getRecommendId());
            prescriptionDetailVO.setDoctorName(healthPrescription.getDoctorName());
            prescriptionDetailVO.setPatientId(healthPrescription.getPatientId());
            prescriptionDetailVO.setPatientName(healthPrescription.getPatientName());
            prescriptionDetailVO.setPatientGender(healthPrescription.getPatientGender());
            prescriptionDetailVO.setPatientAge(healthPrescription.getPatientAge());
            prescriptionDetailVO.setUcDoctorId(healthPrescription.getUcDoctorId());
        }
    }

    private List<PrescriptionInstanceRelation> getInstanceRelations(String prescriptionSn, Integer recommendType, Long instanceId) {
        List<PrescriptionInstanceRelation> instanceRelations = prescriptionInstanceRelationService.queryByParentInstanceSn(prescriptionSn);
        PrescriptionInstanceRelation prescriptionInstanceRelation = prescriptionInstanceRelationService.queryByInstanceIdAndInstanceType(instanceId, recommendType);
        if (ObjectUtil.isNotNull(prescriptionInstanceRelation)) {
            instanceRelations.add(prescriptionInstanceRelation);
        }
        return instanceRelations;
    }

    /**
     * 抽取了原有的方法
     */
    private Pair<Long, List<UnitePrescriptionDetailVO.PrescriptionDetailVO>> buildPrescriptionDetailVOList(String prescriptionSn, List<PrescriptionInstanceRelation> prescriptionInstanceRelationList, Long instanceId) {
        // 初始化总价格
        Long totalPrice = 0L;
        List<UnitePrescriptionDetailVO.PrescriptionDetailVO> prescriptionDetailVOList = Lists.newArrayList();
        if (StrUtil.isBlank(prescriptionSn)) {
            //兼容老的处方详情信息
            return getPrescriptionDetailVO(prescriptionDetailVOList, prescriptionInstanceRelationList, totalPrice, instanceId);
        }
        // 按照处方类型分组
        Map<Integer, List<PrescriptionInstanceRelation>> instanceRelationsMap = prescriptionInstanceRelationList.stream().collect(Collectors.groupingBy(PrescriptionInstanceRelation::getInstanceType));
        Set<String> instanceSnList = prescriptionInstanceRelationList.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(Collectors.toSet());
        // 查询处方实例详情
        Map<String, MedicationRecom> medicationRecomMap = drMedicationRecomService.getBySerialNumbers(instanceSnList).stream().collect(toMap(MedicationRecom::getSerialNumber, Function.identity()));
        Map<String, DrHealthPrescription> healthPrescriptionMap = healthPrescriptionService.getBySerialNumbers(instanceSnList).stream().collect(toMap(DrHealthPrescription::getSerialNumber, Function.identity()));
        // 查询处方政策详情
        List<PrescriptionInstanceMedicationPolicy> medicationPolicyList = prescriptionInstanceMedicationPolicyService.getPolicyListByInstanceSnList(instanceSnList);
        // 组装各类型的数据
        Map<Integer, List<PrescriptionInstanceMedicationPolicy>> businessTypemAndMdicationPolicyMap = medicationPolicyList.stream().collect(Collectors.groupingBy(PrescriptionInstanceMedicationPolicy::getBusinessType));
        if (Objects.nonNull(instanceRelationsMap.get(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue()))) {
            //包含中药子处方实例(会存在多个的情况)
            List<PrescriptionInstanceRelation> chinesePrescriptionInstanceRelationList = instanceRelationsMap.get(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue());
            for (PrescriptionInstanceRelation chinesePrescriptionInstanceRelation : chinesePrescriptionInstanceRelationList) {
                List<UnitePrescriptionDetailVO.MedicineDetailVO> medicineDetailVOList = Lists.newArrayList();
                MedicationRecom medicationRecom = medicationRecomMap.get(chinesePrescriptionInstanceRelation.getInstanceSn());
                if (PrescriptionRelationBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue().equals(chinesePrescriptionInstanceRelation.getInstanceBusinessType())) {
                    //协定方
                    List<PrescriptionInstanceMedicationPolicy> protocolMedicationPolicyList = businessTypemAndMdicationPolicyMap.get(MedicationPolicyBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue());
                    Map<String, List<PrescriptionInstanceMedicationPolicy>> medicationPolicyMap = protocolMedicationPolicyList.stream()
                            .filter(prescriptionInstanceMedicationPolicy -> ObjectUtil.equals(prescriptionInstanceMedicationPolicy.getInstanceId(), chinesePrescriptionInstanceRelation.getInstanceId()))
                            .collect(Collectors.groupingBy(PrescriptionInstanceMedicationPolicy::getBusinessCode));
                    Map<String, PrescriptionEntity> prescriptionEntityMap = this.baseMapper.selectList(new LambdaQueryWrapper<PrescriptionEntity>().in(PrescriptionEntity::getPrescriptionSn, medicationPolicyMap.keySet())).stream().collect(toMap(PrescriptionEntity::getPrescriptionSn, dto -> dto, (v1, v2) -> v1));
                    Map<String, ChinesePrescriptionInfoEntity> chinesePrescriptionInfoEntityMap = chinesePrescriptionInfoMapper.selectList(new LambdaQueryWrapper<ChinesePrescriptionInfoEntity>().in(ChinesePrescriptionInfoEntity::getPrescriptionSn, medicationPolicyMap.keySet())
                            .eq(ChinesePrescriptionInfoEntity::getDelFlag, DelFlagEnum.NO.getValue())).stream().collect(toMap(ChinesePrescriptionInfoEntity::getPrescriptionSn, dto -> dto, (v1, v2) -> v1));
                    AtomicReference<Long> finalTotalPrice = new AtomicReference<>(0L);
                    Usage usage = JSONObject.parseObject(medicationRecom.getUsageDosage(), Usage.class);
                    prescriptionEntityMap.forEach((sn, prescriptionEntity) -> {
                        if (CollectionUtil.isNotEmpty(medicationPolicyMap.get(sn))) {
                            Integer quantity = medicationPolicyMap.get(sn).iterator().next().getQuantity().intValue();
                            ChinesePrescriptionInfoEntity chinesePrescriptionInfoEntity = chinesePrescriptionInfoEntityMap.get(sn);
                            UnitePrescriptionDetailVO.MedicineDetailVO medicineDetailVO = UnitePrescriptionDetailVO.MedicineDetailVO.builder()
                                    .salePrice(BigDecimalUtil.F2Y(chinesePrescriptionInfoEntity.getPrice()))
                                    .skuCode(prescriptionEntity.getPrescriptionSn())
                                    .skuName(prescriptionEntity.getPrescriptionName())
                                    .quantity(BigDecimal.valueOf(quantity))
                                    .build();
                            if (usage.getUseQuantity() < 0) {
                                medicineDetailVO.setUsageStr(usage.getTakeMode() + "，" + usage.getTakeTime() + usage.getUsageTimeRemark() +
                                        "，" + usage.getMode() + usage.getUsageMethodRemark() +
                                        "，疗程" + usage.getCycle().intValue() + usage.getCycleUnit());
                            } else {
                                medicineDetailVO.setUsageStr(usage.getMedicationFrequency() + usage.getMedicationFrequencyRemark() +
                                        "，每次" + usage.getUseQuantity().intValue() + usage.getUseQuantityUnit() + usage.getUseQuantityUnitRemark() +
                                        "，" + usage.getTakeTime() + usage.getUsageTimeRemark() +
                                        "，" + usage.getMode() + usage.getUsageMethodRemark()
                                        + "，疗程" + usage.getCycle().intValue() + usage.getCycleUnit());
                            }
                            medicineDetailVOList.add(medicineDetailVO);
                            finalTotalPrice.set(finalTotalPrice.get() + chinesePrescriptionInfoEntity.getPrice() * quantity);
                        }
                    });
                    totalPrice += finalTotalPrice.get();
                } else {
                    //中药
                    Map<Long, List<MedicationRecomDetail>> medicationRecomDetailMap = drMedicationRecomDetailService.getSpuNamesByPresIdAndType(Lists.newArrayList(chinesePrescriptionInstanceRelation.getInstanceId()), com.drstrong.health.common.constant.PrescriptionConstant.PRES_ONLINE).stream().collect(Collectors.groupingBy(MedicationRecomDetail::getRecommendId));
                    if (CollectionUtils.isNotEmpty(medicationRecomDetailMap.get(chinesePrescriptionInstanceRelation.getInstanceId()))) {
                        List<MedicationRecomDetail> medicationRecomDetailList = medicationRecomDetailMap.get(chinesePrescriptionInstanceRelation.getInstanceId());
                        Map<Long, SkuChineseAgencyDTO> chineseAgencyDTOMap = Maps.newHashMap();
                        if (StrUtil.isNotEmpty(RequestContextHolderUtil.getRequest().getHeader(GlobalConstant.ROLE_HEADER)) && AccountTypeEnum.isDoctorAssistant(UserUtil.getRole())) {
                            List<SkuChineseAgencyDTO> skuChineseAgencyDTOList = chineseRemoteApi.listSkuChineseAgencyDTO(UpOffEnum.UP.getCode(), medicationRecomDetailList.stream().map(MedicationRecomDetail::getSkuId).collect(toList())).getData();
                            chineseAgencyDTOMap.putAll(Optional.ofNullable(skuChineseAgencyDTOList).orElse(Lists.newArrayList()).stream().filter(s -> s.getAgencyId().equals(medicationRecom.getAgencyId().longValue())).collect(toMap(SkuChineseAgencyDTO::getOldMedicineId, dto -> dto, (v1, v2) -> v1)));
                        }
                        medicineDetailVOList.addAll(medicationRecomDetailList.stream().map(s -> UnitePrescriptionDetailVO.MedicineDetailVO.builder().skuId(s.getSkuId())
                                .skuCode(chineseAgencyDTOMap.getOrDefault(s.getSkuId(), new SkuChineseAgencyDTO()).getSkuCode())
                                .skuName(s.getName()).backup(s.getBakup())
                                //.quantity(BigDecimal.valueOf(s.getQuantity()).divide(BigDecimal.valueOf(100).setScale(3, RoundingMode.HALF_DOWN)).intValue())
                                .quantity(BigDecimal.valueOf(s.getQuantity()).divide(BigDecimal.valueOf(100).setScale(2, RoundingMode.HALF_DOWN)))
                                .build()).collect(Collectors.toList()));
                    }
                    IChinesePrescriptionPriceStrategy stateStrategy = chinesePrescriptionPriceContext.getStateStrategy(PrescriptionStatusEnum.getDescriptionByCode(medicationRecom.getStatus()));
                    ChinesePrescriptionDetailDTO chinesePrescriptionDetailDTO = stateStrategy.buildChinesePrescriptionPrice(medicationRecom);
                    totalPrice += BigDecimalUtil.Y2F(chinesePrescriptionDetailDTO.getPrescriptionAmount());
                }
                Usage usage = JSONObject.parseObject(medicationRecom.getUsageDosage(), Usage.class);
                UnitePrescriptionDetailVO.PrescriptionDetailVO prescriptionDetailVO = UnitePrescriptionDetailVO.PrescriptionDetailVO.builder()
                        .recommendId(chinesePrescriptionInstanceRelation.getInstanceId())
                        .serialNumber(chinesePrescriptionInstanceRelation.getInstanceSn())
                        .prescriptionType(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue())
                        .prescriptionBusinessType(chinesePrescriptionInstanceRelation.getInstanceBusinessType())
                        .medicineDetailVOList(medicineDetailVOList)
                        .status(medicationRecom.getStatus())
                        .invalid(medicationRecom.getInvalid())
                        .invalidAt(medicationRecom.getInvalidAt())
                        .expireAt(medicationRecom.getExpireAt())
                        .createdAt(medicationRecom.getCreatedAt())
                        .doctorId(medicationRecom.getDoctorId())
                        .patientId(medicationRecom.getPatientId())
                        .ucPatientId(medicationRecom.getUcPatientId())
                        .ucDoctorId(medicationRecom.getUcDoctorId())
                        .dosageType(medicationRecom.getDosageType())
                        .dosageTypeStr(DosageTypeEnum.getNameByType(medicationRecom.getDosageType()))
                        .remark(medicationRecom.getRemark())
                        .pharmacyRemark(medicationRecom.getPharmacyRemark())
                        .medicalCycle(Objects.nonNull(usage) ? usage.getCycle() + usage.getCycleUnit() : CharSequenceUtil.EMPTY)
                        .usageStr(Objects.nonNull(usage) ? usage.getMode() + usage.getUsageMethodRemark() + "，" + usage.getTakeMode() + "，" + usage.getTakeTime() + usage.getUsageTimeRemark() : CharSequenceUtil.EMPTY)
                        .mainComplaint(medicationRecom.getMainComplaint())
                        .advice(medicationRecom.getAdvice())
                        .taboo(medicationRecom.getTaboo())
                        .build();
                prescriptionDetailVOList.add(prescriptionDetailVO);
            }
        }
        if (Objects.nonNull(instanceRelationsMap.get(PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue()))) {
            //包含西药子处方实例
            List<PrescriptionInstanceRelation> prescriptionInstanceRelations = instanceRelationsMap.get(PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue());
            Map<Long, List<MedicationRecomDetail>> medicationRecomDetailMap = drMedicationRecomDetailService.getSpuNamesByPresIdAndType(prescriptionInstanceRelations.stream().map(PrescriptionInstanceRelation::getInstanceId).collect(toList()), com.drstrong.health.common.constant.PrescriptionConstant.PRES_ONLINE).stream().collect(Collectors.groupingBy(MedicationRecomDetail::getRecommendId));
            for (PrescriptionInstanceRelation westernPrescriptionInstanceRelation : prescriptionInstanceRelations) {
                Map<Long, MedicationRecomDetail> recomDetailMap = medicationRecomDetailMap.get(westernPrescriptionInstanceRelation.getInstanceId()).stream().collect(toMap(MedicationRecomDetail::getSkuId, Function.identity()));
                List<PrescriptionInstanceMedicationPolicy> skuMedicationPolicyList = Lists.newArrayList();
                if (CollectionUtils.isNotEmpty(businessTypemAndMdicationPolicyMap.get(MedicationPolicyBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue()))) {
                    skuMedicationPolicyList.addAll(businessTypemAndMdicationPolicyMap.get(MedicationPolicyBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue()));
                }
                if (CollectionUtils.isNotEmpty(businessTypemAndMdicationPolicyMap.get(MedicationPolicyBusinessTypeEnum.SINGLE_DRUG.getValue()))) {
                    skuMedicationPolicyList.addAll(businessTypemAndMdicationPolicyMap.get(MedicationPolicyBusinessTypeEnum.SINGLE_DRUG.getValue()));
                }
                skuMedicationPolicyList = skuMedicationPolicyList.stream().filter(s -> s.getInstanceSn().equals(westernPrescriptionInstanceRelation.getInstanceSn())).collect(toList());
                List<UnitePrescriptionDetailVO.MedicineDetailVO> medicineDetailVOList = Lists.newArrayList();
                if (CollectionUtil.isNotEmpty(skuMedicationPolicyList)) {
                    List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(MedicineDetailReq.builder()
                            .recommendSkuInfoList(skuMedicationPolicyList.stream().map(s -> RecommendSkuInfo.builder().skuCode(s.getSkuCode()).build()).distinct().collect(Collectors.toList()))
                            .allowQueryLabelInfo(Boolean.TRUE)
                            .build());
                    Map<String, MedicineDetailInfoVO> medicineDetailInfoVOMap = medicineDetailInfoVOS.stream().collect(toMap(MedicineDetailInfoVO::getSkuCode, Function.identity()));
                    Map<String, List<PrescriptionInstanceMedicationPolicy>> medicationPolicyMap = skuMedicationPolicyList.stream().collect(Collectors.groupingBy(PrescriptionInstanceMedicationPolicy::getSkuCode));
                    AtomicReference<Long> finalTotalPrice = new AtomicReference<>(0L);
                    medicationPolicyMap.forEach((skuCode, medicationPolicys) -> {
                        MedicineDetailInfoVO medicineDetailInfoVO = medicineDetailInfoVOMap.get(skuCode);
                        if (Objects.nonNull(medicineDetailInfoVO)) {
                            Integer quantity = medicationPolicys.stream().mapToInt(PrescriptionInstanceMedicationPolicy::getSkuNum).sum();
                            Optional<MedicationRecomDetail> optionalDetail = Optional.of(medicationPolicys)
                                    .flatMap(policys -> policys.stream().findFirst())
                                    .flatMap(policy -> {
                                        List<MedicationRecomDetail> recomDetails = medicationRecomDetailMap.get(policy.getInstanceId());
                                        if (CollUtil.isEmpty(recomDetails)) {
                                            return Optional.empty();
                                        }
                                        return recomDetails.stream()
                                                .filter(d -> ObjectUtil.equals(policy.getSkuId(), d.getSkuId()))
                                                .findFirst();
                                    });

                            if (!BooleanUtil.isTrue(optionalDetail.isPresent())) {
                                log.error("联合处方详情查询异常,skuCode:{}", skuCode);
                            }
                            MedicationRecomDetail medicationRecomDetail = optionalDetail.orElse(new MedicationRecomDetail());
                            if (StrUtil.isNotEmpty(medicationRecomDetail.getUsages()) && medicationRecomDetail.getUsages().contains("每1日")) {
                                medicationRecomDetail.setUsages(medicationRecomDetail.getUsages().replace("每1日", "每日"));
                            }
                            medicineDetailVOList.add(UnitePrescriptionDetailVO.MedicineDetailVO.builder()
                                    .skuId(medicineDetailInfoVO.getSkuId())
                                    .skuCode(medicineDetailInfoVO.getSkuCode())
                                    .skuName(medicineDetailInfoVO.getSkuName())
                                    .quantity(BigDecimal.valueOf(quantity))
                                    .usageStr(StrUtil.isNotEmpty(medicationRecomDetail.getUsages()) ? medicationRecomDetail.getUsages().replace(",", "，") : CharSequenceUtil.EMPTY)
                                    .drugCycle(medicationRecomDetail.getDrugCycle())
                                    .drugCycleUnit(medicationRecomDetail.getDrugCycleUnit())
                                    .salePrice(BigDecimalUtil.F2Y(medicineDetailInfoVO.getPrice()))
                                    .skuLabelInfoVOList(CollectionUtils.isNotEmpty(medicineDetailInfoVO.getSkuLabelInfoVOList()) ? BeanUtil.copyToList(medicineDetailInfoVO.getSkuLabelInfoVOList(), SkuLabelInfoVO.class) : Lists.newArrayList())
                                    .build());
                            finalTotalPrice.set(finalTotalPrice.get() + medicineDetailInfoVO.getPrice() * quantity);
                        }
                    });
                    totalPrice += finalTotalPrice.get();
                }
                List<PrescriptionInstanceMedicationPolicy> packageSkuMedicationPolicyList = Lists.newArrayList();
                // 套餐信息
                if (CollectionUtils.isNotEmpty(businessTypemAndMdicationPolicyMap.get(MedicationPolicyBusinessTypeEnum.PACKAGE.getValue()))) {
                    packageSkuMedicationPolicyList.addAll(businessTypemAndMdicationPolicyMap.get(MedicationPolicyBusinessTypeEnum.PACKAGE.getValue()).stream().filter(s -> westernPrescriptionInstanceRelation.getInstanceSn().equals(s.getInstanceSn()) && PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue().equals(s.getInstanceType())).collect(toList()));
                }
                if (CollectionUtils.isNotEmpty(packageSkuMedicationPolicyList)) {
                    PackageDetailReq req = PackageDetailReq.builder()
                            .packageCodeList(packageSkuMedicationPolicyList.stream().map(PrescriptionInstanceMedicationPolicy::getBusinessCode).distinct().collect(Collectors.toList()))
                            .needQueryUsage(Boolean.TRUE)
                            .allowQueryLabelInfo(Boolean.TRUE)
                            .build();
                    Map<String, PackageDetailResponse> packageDetailResponseMap = mallServicePlus.getPackageDetailInfoList(req).stream().collect(toMap(PackageDetailResponse::getPackageCode, dto -> dto, (v1, v2) -> v1));
                    AtomicReference<Long> finalTotalPrice = new AtomicReference<>(0L);
                    for (PrescriptionInstanceMedicationPolicy prescriptionInstanceMedicationPolicy : packageSkuMedicationPolicyList) {
                        MedicationRecomDetail medicationRecomDetail = recomDetailMap.get(prescriptionInstanceMedicationPolicy.getSkuId());
                        PackageDetailResponse packageDetailResponse = packageDetailResponseMap.get(prescriptionInstanceMedicationPolicy.getBusinessCode());
                        PackageDetailResponse.PackageSkuInfo packageSkuInfo = packageDetailResponse.getPackageSkuInfo();
                        Integer quantity = prescriptionInstanceMedicationPolicy.getSkuNum();
                        if (Objects.nonNull(medicationRecomDetail.getUsages()) && medicationRecomDetail.getUsages().contains("每1日")) {
                            medicationRecomDetail.setUsages(medicationRecomDetail.getUsages().replace("每1日", "每日"));
                        }
                        medicineDetailVOList.add(UnitePrescriptionDetailVO.MedicineDetailVO.builder()
                                .skuCode(packageSkuInfo.getSkuCode())
                                .skuName(packageSkuInfo.getSkuName())
                                .quantity(BigDecimal.valueOf(quantity))
                                .usageStr(medicationRecomDetail.getUsages().replace(",", "，"))
                                .drugCycle(medicationRecomDetail.getDrugCycle())
                                .drugCycleUnit(medicationRecomDetail.getDrugCycleUnit())
                                .salePrice(BigDecimalUtil.F2Y(packageSkuInfo.getPreferentialPrice()))
                                .skuLabelInfoVOList(CollectionUtils.isNotEmpty(packageSkuInfo.getSkuLabelInfoVOList()) ? BeanUtil.copyToList(packageSkuInfo.getSkuLabelInfoVOList(), SkuLabelInfoVO.class) : Lists.newArrayList())
                                .build());
                        Long amount = packageDetailResponse.getPackagePrice() * (quantity / packageSkuInfo.getAmount());
                        int count = quantity % packageSkuInfo.getAmount();
                        if (count != 0) {
                            amount += count * packageSkuInfo.getPreferentialPrice();
                        }
                        finalTotalPrice.set(finalTotalPrice.get() + amount);
                    }
                    totalPrice += finalTotalPrice.get();
                }
                MedicationRecom medicationRecom = medicationRecomMap.get(westernPrescriptionInstanceRelation.getInstanceSn());
                UnitePrescriptionDetailVO.PrescriptionDetailVO prescriptionDetailVO = UnitePrescriptionDetailVO.PrescriptionDetailVO.builder()
                        .recommendId(westernPrescriptionInstanceRelation.getInstanceId())
                        .serialNumber(westernPrescriptionInstanceRelation.getInstanceSn())
                        .prescriptionType(PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue())
                        .medicineDetailVOList(medicineDetailVOList)
                        .status(medicationRecom.getStatus())
                        .invalid(medicationRecom.getInvalid())
                        .invalidAt(medicationRecom.getInvalidAt())
                        .expireAt(medicationRecom.getExpireAt())
                        .createdAt(medicationRecom.getCreatedAt())
                        .doctorId(medicationRecom.getDoctorId())
                        .patientId(medicationRecom.getPatientId())
                        .ucPatientId(medicationRecom.getUcPatientId())
                        .ucDoctorId(medicationRecom.getUcDoctorId())
                        .remark(medicationRecom.getRemark())
                        .pharmacyRemark(medicationRecom.getPharmacyRemark())
                        .mainComplaint(medicationRecom.getMainComplaint())
                        .advice(medicationRecom.getAdvice())
                        .build();
                prescriptionDetailVOList.add(prescriptionDetailVO);
            }
        }
        // 设置处方的审核信息
        Set<Long> recommendIds = prescriptionDetailVOList.stream().map(UnitePrescriptionDetailVO.PrescriptionDetailVO::getRecommendId).collect(Collectors.toSet());
        Map<Long, Integer> recommendIdStatusMap = recomAuditService.listRecomAuditLogByRecommendIds(recommendIds)
                .stream().collect(toMap(RecomAuditLog::getRecomId, RecomAuditLog::getStatus, (v1, v2) -> v1));
        prescriptionDetailVOList.forEach(prescriptionDetailVO -> prescriptionDetailVO.setAuditStatus(recommendIdStatusMap.get(prescriptionDetailVO.getRecommendId())));
        //包含健康辅助方子处方实例
        if (Objects.nonNull(instanceRelationsMap.get(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue()))) {
            List<PrescriptionInstanceMedicationPolicy> medicationPolicies = businessTypemAndMdicationPolicyMap.getOrDefault(MedicationPolicyBusinessTypeEnum.HEALTH_PRODUCTS.getValue(), Lists.newArrayList());
            medicationPolicies.addAll(businessTypemAndMdicationPolicyMap.getOrDefault(MedicationPolicyBusinessTypeEnum.PACKAGE.getValue(), Lists.newArrayList()));
            if (CollectionUtils.isNotEmpty(medicationPolicies)) {
                MedicineDetailReq req = MedicineDetailReq.builder()
                        .recommendSkuInfoList(medicationPolicies.stream().map(s -> RecommendSkuInfo.builder().skuCode(s.getSkuCode()).build()).collect(Collectors.toList()))
                        .allowQueryLabelInfo(Boolean.TRUE)
                        .build();
                List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(req);
                Map<String, MedicineDetailInfoVO> medicineDetailInfoVOMap = medicineDetailInfoVOS.stream().collect(toMap(MedicineDetailInfoVO::getSkuCode, Function.identity()));
                PrescriptionInstanceRelation healthPrescriptionInstanceRelation = instanceRelationsMap.get(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue()).iterator().next();
                List<UnitePrescriptionDetailVO.MedicineDetailVO> medicineDetailVOList = Lists.newArrayList();
                Map<String, List<PrescriptionInstanceMedicationPolicy>> medicationPolicyMap = medicationPolicies.stream().collect(Collectors.groupingBy(PrescriptionInstanceMedicationPolicy::getBusinessCode));
                AtomicReference<Long> finalTotalPrice = new AtomicReference<>(0L);
                medicationPolicyMap.forEach((skuCode, medicationPolicys) -> {
                    MedicineDetailInfoVO medicineDetailInfoVO = medicineDetailInfoVOMap.get(skuCode);
                    if (Objects.nonNull(medicineDetailInfoVO)) {
                        Integer quantity = medicationPolicys.stream().mapToInt(PrescriptionInstanceMedicationPolicy::getSkuNum).sum();
                        medicineDetailVOList.add(UnitePrescriptionDetailVO.MedicineDetailVO.builder()
                                .skuId(medicineDetailInfoVO.getSkuId())
                                .skuCode(medicineDetailInfoVO.getSkuCode())
                                .skuName(medicineDetailInfoVO.getSkuName())
                                .salePrice(BigDecimalUtil.F2Y(medicineDetailInfoVO.getPrice()))
                                .quantity(BigDecimal.valueOf(quantity))
                                .skuLabelInfoVOList(CollectionUtils.isNotEmpty(medicineDetailInfoVO.getSkuLabelInfoVOList()) ? BeanUtil.copyToList(medicineDetailInfoVO.getSkuLabelInfoVOList(), SkuLabelInfoVO.class) : Lists.newArrayList())
                                .build());
                        finalTotalPrice.set(finalTotalPrice.get() + medicineDetailInfoVO.getPrice() * quantity);
                    }
                });
                List<PrescriptionInstanceMedicationPolicy> packageSkuMedicationPolicyList = Lists.newArrayList();
                // 套餐信息
                if (CollectionUtils.isNotEmpty(businessTypemAndMdicationPolicyMap.get(MedicationPolicyBusinessTypeEnum.PACKAGE.getValue()))) {
                    packageSkuMedicationPolicyList.addAll(businessTypemAndMdicationPolicyMap.get(MedicationPolicyBusinessTypeEnum.PACKAGE.getValue()).stream().filter(s -> PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue().equals(s.getInstanceType())).collect(toList()));
                }
                if (CollectionUtils.isNotEmpty(packageSkuMedicationPolicyList)) {
                    PackageDetailReq packageDetailReq = PackageDetailReq.builder()
                            .packageCodeList(packageSkuMedicationPolicyList.stream().map(PrescriptionInstanceMedicationPolicy::getBusinessCode).distinct().collect(Collectors.toList()))
                            .needQueryUsage(Boolean.TRUE)
                            .allowQueryLabelInfo(Boolean.TRUE)
                            .build();
                    Map<String, PackageDetailResponse> packageDetailResponseMap = mallServicePlus.getPackageDetailInfoList(packageDetailReq).stream().collect(toMap(PackageDetailResponse::getPackageCode, dto -> dto, (v1, v2) -> v1));
                    for (PrescriptionInstanceMedicationPolicy prescriptionInstanceMedicationPolicy : packageSkuMedicationPolicyList) {
                        PackageDetailResponse packageDetailResponse = packageDetailResponseMap.get(prescriptionInstanceMedicationPolicy.getBusinessCode());
                        PackageDetailResponse.PackageSkuInfo packageSkuInfo = packageDetailResponse.getPackageSkuInfo();
                        Integer quantity = prescriptionInstanceMedicationPolicy.getSkuNum();
                        medicineDetailVOList.add(UnitePrescriptionDetailVO.MedicineDetailVO.builder()
                                .skuCode(packageSkuInfo.getSkuCode())
                                .skuName(packageSkuInfo.getSkuName())
                                .quantity(BigDecimal.valueOf(quantity))
                                .usageStr(packageSkuInfo.getUsageInfo())
                                .drugCycle(Objects.nonNull(packageSkuInfo.getUsageDetailVO()) ? packageSkuInfo.getUsageDetailVO().getMedicationCycle().doubleValue() : null)
                                .drugCycleUnit(Objects.nonNull(packageSkuInfo.getUsageDetailVO()) ? packageSkuInfo.getUsageDetailVO().getMedicationCycleUnit() : null)
                                .salePrice(BigDecimalUtil.F2Y(packageSkuInfo.getPreferentialPrice()))
                                .skuLabelInfoVOList(CollectionUtils.isNotEmpty(packageSkuInfo.getSkuLabelInfoVOList()) ? BeanUtil.copyToList(packageSkuInfo.getSkuLabelInfoVOList(), SkuLabelInfoVO.class) : Lists.newArrayList())
                                .build());
                        Long amount = packageDetailResponse.getPackagePrice() * (quantity / packageSkuInfo.getAmount());
                        int count = quantity % packageSkuInfo.getAmount();
                        if (count != 0) {
                            amount += count * packageSkuInfo.getPreferentialPrice();
                        }
                        finalTotalPrice.set(finalTotalPrice.get() + amount);
                    }
                }
                totalPrice += finalTotalPrice.get();
                DrHealthPrescription drHealthPrescription = healthPrescriptionMap.get(healthPrescriptionInstanceRelation.getInstanceSn());
                UnitePrescriptionDetailVO.PrescriptionDetailVO prescriptionDetailVO = UnitePrescriptionDetailVO.PrescriptionDetailVO.builder()
                        .recommendId(healthPrescriptionInstanceRelation.getInstanceId())
                        .serialNumber(healthPrescriptionInstanceRelation.getInstanceSn())
                        .prescriptionType(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())
                        .medicineDetailVOList(medicineDetailVOList)
                        .status(drHealthPrescription.getStatus())
                        .invalid(drHealthPrescription.getInvalid())
                        .invalidAt(drHealthPrescription.getInvalidAt())
                        .expireAt(drHealthPrescription.getExpireAt())
                        .createdAt(drHealthPrescription.getCreatedAt())
                        .doctorId(drHealthPrescription.getDoctorId())
                        .patientId(drHealthPrescription.getPatientId())
                        .ucPatientId(drHealthPrescription.getUcPatientId())
                        .ucDoctorId(drHealthPrescription.getUcDoctorId())
                        .build();
                prescriptionDetailVOList.add(prescriptionDetailVO);
            }
        }
        return Pair.of(totalPrice, prescriptionDetailVOList);
    }

    private Pair<Long, List<UnitePrescriptionDetailVO.PrescriptionDetailVO>> buildPrescriptionDetailVOList(List<AdvanceMedicalRecordDetailVO.MedicineDetailVO> medicineDetailVOList, PrescriptionInstanceRelation parentInstanceRelation) {
        Long totalPrice = 0L;
        List<UnitePrescriptionDetailVO.PrescriptionDetailVO> prescriptionDetailVOList = Lists.newArrayList();
        List<UnitePrescriptionDetailVO.MedicineDetailVO> westernDetailVO = Lists.newArrayList();
        List<UnitePrescriptionDetailVO.MedicineDetailVO> agreementDetailVO = Lists.newArrayList();
        List<UnitePrescriptionDetailVO.MedicineDetailVO> healthDetailVO = Lists.newArrayList();
        AtomicReference<Long> finalTotalPrice = new AtomicReference<>(0L);
        medicineDetailVOList.forEach(medicineDetailVO -> {
            if (ObjectUtil.equals(ProductTypeEnum.MEDICINE.getCode(), medicineDetailVO.getSkuType())) {
                // 西药处方
                westernDetailVO.add(BeanUtil.copyProperties(medicineDetailVO, UnitePrescriptionDetailVO.MedicineDetailVO.class));
            } else if (ObjectUtil.equals(ProductTypeEnum.AGREEMENT_COMBINATION.getCode(), medicineDetailVO.getSkuType())) {
                // 中药协定方
                agreementDetailVO.add(BeanUtil.copyProperties(medicineDetailVO, UnitePrescriptionDetailVO.MedicineDetailVO.class));
            } else if (ObjectUtil.equals(ProductTypeEnum.HEALTH.getCode(), medicineDetailVO.getSkuType())) {
                // 健康辅助方
                healthDetailVO.add(BeanUtil.copyProperties(medicineDetailVO, UnitePrescriptionDetailVO.MedicineDetailVO.class));
            }

            finalTotalPrice.set(finalTotalPrice.get() + BigDecimalUtil.Y2F(medicineDetailVO.getSalePrice().multiply(medicineDetailVO.getQuantity())));
        });
        totalPrice += finalTotalPrice.get();
        if (CollectionUtil.isNotEmpty(westernDetailVO)) {
            UnitePrescriptionDetailVO.PrescriptionDetailVO westernPrescriptionDetailVO = new UnitePrescriptionDetailVO.PrescriptionDetailVO();
            westernPrescriptionDetailVO.setPrescriptionType(PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue());
            westernPrescriptionDetailVO.setPrescriptionBusinessType(0);
            westernPrescriptionDetailVO.setMedicineDetailVOList(westernDetailVO);
            westernPrescriptionDetailVO.setCreatedAt(Date.from(parentInstanceRelation.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant()));
            prescriptionDetailVOList.add(westernPrescriptionDetailVO);
        }

        if (CollectionUtil.isNotEmpty(agreementDetailVO)) {
            UnitePrescriptionDetailVO.PrescriptionDetailVO agreementPrescriptionDetailVO = new UnitePrescriptionDetailVO.PrescriptionDetailVO();
            agreementPrescriptionDetailVO.setPrescriptionType(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue());
            agreementPrescriptionDetailVO.setPrescriptionBusinessType(1);
            agreementPrescriptionDetailVO.setMedicineDetailVOList(agreementDetailVO);
            agreementPrescriptionDetailVO.setCreatedAt(Date.from(parentInstanceRelation.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant()));
            prescriptionDetailVOList.add(agreementPrescriptionDetailVO);
        }

        if (CollectionUtil.isNotEmpty(healthDetailVO)) {
            UnitePrescriptionDetailVO.PrescriptionDetailVO healthPrescriptionDetailVO = new UnitePrescriptionDetailVO.PrescriptionDetailVO();
            healthPrescriptionDetailVO.setPrescriptionType(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue());
            healthPrescriptionDetailVO.setPrescriptionBusinessType(3);
            healthPrescriptionDetailVO.setMedicineDetailVOList(healthDetailVO);
            healthPrescriptionDetailVO.setCreatedAt(Date.from(parentInstanceRelation.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant()));
            prescriptionDetailVOList.add(healthPrescriptionDetailVO);
        }

        return Pair.of(totalPrice, prescriptionDetailVOList);
    }


    /**
     * 兼容老的处方详情信息
     *
     * @param prescriptionDetailVOList
     * @param totalPrice
     */
    private Pair<Long, List<UnitePrescriptionDetailVO.PrescriptionDetailVO>> getPrescriptionDetailVO(List<UnitePrescriptionDetailVO.PrescriptionDetailVO> prescriptionDetailVOList, List<PrescriptionInstanceRelation> prescriptionInstanceRelationList, Long totalPrice, Long instanceId) {
        Integer agencyId = 0;
        UnitePrescriptionDetailVO.PrescriptionDetailVO prescriptionDetailVO = null;
        // 历史处方关联表中,中西药处方是有值的
        if (CollUtil.isNotEmpty(prescriptionInstanceRelationList)) {
            PrescriptionInstanceRelation prescriptionInstanceRelation = prescriptionInstanceRelationList.get(0);
            MedicationRecom medicationRecom = medicationRecomDao.getRecomBySerial(prescriptionInstanceRelation.getInstanceSn());
            Usage usage = new Usage();
            if (Objects.nonNull(medicationRecom)){
                agencyId = medicationRecom.getAgencyId();
                usage = JSONObject.parseObject(medicationRecom.getUsageDosage(), Usage.class);
            }
            if (PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue().equals(prescriptionInstanceRelation.getInstanceType()) && PrescriptionRelationBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue().equals(prescriptionInstanceRelation.getInstanceBusinessType()) && Objects.nonNull(prescriptionInstanceRelation.getPrescriptionSn())) {
                //协定方
                PrescriptionEntity prescriptionEntity = this.baseMapper.selectOne(new LambdaQueryWrapper<PrescriptionEntity>().eq(PrescriptionEntity::getPrescriptionSn, prescriptionInstanceRelation.getPrescriptionSn()));
                ChinesePrescriptionInfoEntity chinesePrescriptionInfoEntity = chinesePrescriptionInfoMapper.selectOne(new LambdaQueryWrapper<ChinesePrescriptionInfoEntity>()
                        .eq(ChinesePrescriptionInfoEntity::getPrescriptionSn, prescriptionInstanceRelation.getPrescriptionSn())
                        .eq(ChinesePrescriptionInfoEntity::getDelFlag, DelFlagEnum.NO.getValue()));
                UnitePrescriptionDetailVO.MedicineDetailVO medicineDetailVO = UnitePrescriptionDetailVO.MedicineDetailVO.builder()
                        .salePrice(BigDecimalUtil.F2Y(chinesePrescriptionInfoEntity.getPrice()))
                        .skuCode(prescriptionEntity.getPrescriptionSn())
                        .skuName(prescriptionEntity.getPrescriptionName())
                        .quantity(BigDecimal.valueOf(prescriptionInstanceRelation.getInstanceNum()))
                        .build();
                if (usage.getUseQuantity() < 0) {
                    medicineDetailVO.setUsageStr(usage.getTakeMode() + "，" + usage.getTakeTime() + usage.getUsageTimeRemark() +
                            "，" + usage.getMode() + usage.getUsageMethodRemark() +
                            "，疗程" + usage.getCycle().intValue() + usage.getCycleUnit());
                } else {
                    medicineDetailVO.setUsageStr(usage.getMedicationFrequency() + usage.getMedicationFrequencyRemark() +
                            "，每次" + usage.getUseQuantity().intValue() + usage.getUseQuantityUnit() + usage.getUseQuantityUnitRemark() +
                            "，" + usage.getTakeTime() + usage.getUsageTimeRemark() + "，" +
                            usage.getMode() + usage.getUsageMethodRemark() +
                            "，疗程" + usage.getCycle().intValue() + usage.getCycleUnit());
                }
                prescriptionDetailVO = UnitePrescriptionDetailVO.PrescriptionDetailVO.builder()
                        .recommendId(prescriptionInstanceRelation.getInstanceId())
                        .serialNumber(prescriptionInstanceRelation.getInstanceSn())
                        .prescriptionType(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue())
                        .prescriptionBusinessType(PrescriptionRelationBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())
                        .status(medicationRecom.getStatus())
                        .invalid(medicationRecom.getInvalid())
                        .invalidAt(medicationRecom.getInvalidAt())
                        .expireAt(medicationRecom.getExpireAt())
                        .createdAt(medicationRecom.getCreatedAt())
                        .doctorId(medicationRecom.getDoctorId())
                        .patientId(medicationRecom.getPatientId())
                        .ucPatientId(medicationRecom.getUcPatientId())
                        .ucDoctorId(medicationRecom.getUcDoctorId())
                        .dosageTypeStr(DosageTypeEnum.getNameByType(medicationRecom.getDosageType()))
                        .remark(medicationRecom.getRemark())
                        .pharmacyRemark(medicationRecom.getPharmacyRemark())
                        .medicalCycle(Objects.nonNull(usage) ? usage.getCycle() + usage.getCycleUnit() : CharSequenceUtil.EMPTY)
                        .mainComplaint(medicationRecom.getMainComplaint())
                        .advice(medicationRecom.getAdvice())
                        .medicineDetailVOList(Lists.newArrayList(medicineDetailVO)).build();
                totalPrice += medicationRecom.getPrescriptionAmount();
            } else if (PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue().equals(prescriptionInstanceRelation.getInstanceType())) {
                //中药
                Map<Long, List<MedicationRecomDetail>> medicationRecomDetailMap = drMedicationRecomDetailService.getSpuNamesByPresIdAndType(Lists.newArrayList(medicationRecom.getId()), com.drstrong.health.common.constant.PrescriptionConstant.PRES_ONLINE).stream().collect(Collectors.groupingBy(MedicationRecomDetail::getRecommendId));
                List<MedicationRecomDetail> medicationRecomDetailList = medicationRecomDetailMap.get(prescriptionInstanceRelation.getInstanceId());
                if (CollectionUtils.isNotEmpty(medicationRecomDetailList)) {
                    prescriptionDetailVO = UnitePrescriptionDetailVO.PrescriptionDetailVO.builder()
                            .recommendId(prescriptionInstanceRelation.getInstanceId())
                            .serialNumber(prescriptionInstanceRelation.getInstanceSn())
                            .prescriptionType(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue())
                            .prescriptionBusinessType(0)
                            .medicineDetailVOList(medicationRecomDetailList.stream().map(s -> UnitePrescriptionDetailVO.MedicineDetailVO.builder().skuId(s.getSkuId()).skuName(s.getName())
                                    .quantity(BigDecimal.valueOf(s.getQuantity()).divide(BigDecimal.valueOf(100).setScale(2, RoundingMode.HALF_DOWN))).build()).collect(Collectors.toList()))
                            .status(medicationRecom.getStatus())
                            .invalid(medicationRecom.getInvalid())
                            .invalidAt(medicationRecom.getInvalidAt())
                            .expireAt(medicationRecom.getExpireAt())
                            .createdAt(medicationRecom.getCreatedAt())
                            .doctorId(medicationRecom.getDoctorId())
                            .patientId(medicationRecom.getPatientId())
                            .ucPatientId(medicationRecom.getUcPatientId())
                            .ucDoctorId(medicationRecom.getUcDoctorId())
                            .dosageTypeStr(DosageTypeEnum.getNameByType(medicationRecom.getDosageType()))
                            .remark(medicationRecom.getRemark())
                            .pharmacyRemark(medicationRecom.getPharmacyRemark())
                            .mainComplaint(medicationRecom.getMainComplaint())
                            .advice(medicationRecom.getAdvice())
                            .medicalCycle(Objects.nonNull(usage) ? usage.getCycle() + usage.getCycleUnit() : CharSequenceUtil.EMPTY)
                            .build();
                }
                IChinesePrescriptionPriceStrategy stateStrategy = chinesePrescriptionPriceContext.getStateStrategy(PrescriptionStatusEnum.getDescriptionByCode(medicationRecom.getStatus()));
                ChinesePrescriptionDetailDTO chinesePrescriptionDetailDTO = stateStrategy.buildChinesePrescriptionPrice(medicationRecom);
                totalPrice += BigDecimalUtil.Y2F(chinesePrescriptionDetailDTO.getPrescriptionAmount());
            } else if (PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue().equals(prescriptionInstanceRelation.getInstanceType())) {
                //西药
                Map<Long, List<MedicationRecomDetail>> medicationRecomDetailMap = drMedicationRecomDetailService.getSpuNamesByPresIdAndType(Lists.newArrayList(medicationRecom.getId()), com.drstrong.health.common.constant.PrescriptionConstant.PRES_ONLINE).stream().collect(Collectors.groupingBy(MedicationRecomDetail::getRecommendId));
                List<MedicationRecomDetail> medicationRecomDetailList = medicationRecomDetailMap.get(prescriptionInstanceRelation.getInstanceId());
                if (CollectionUtils.isNotEmpty(medicationRecomDetailList)) {
                    List<UnitePrescriptionDetailVO.MedicineDetailVO> medicineDetailVOList = Lists.newArrayList();
                    Map<Boolean, List<MedicationRecomDetail>> detailMap = medicationRecomDetailList.stream().collect(groupingBy(s -> StrUtil.isNotEmpty(s.getActivityCode())));
                    List<MedicationRecomDetail> packageDetails = detailMap.get(Boolean.TRUE);
                    List<MedicationRecomDetail> skuDetails = detailMap.get(Boolean.FALSE);
                    if (CollectionUtil.isNotEmpty(packageDetails)) {
                        PackageDetailReq req = PackageDetailReq.builder()
                                .packageCodeList(packageDetails.stream().map(MedicationRecomDetail::getActivityCode).distinct().collect(Collectors.toList()))
                                .allowQueryLabelInfo(Boolean.TRUE)
                                .build();
                        Map<String, PackageDetailResponse> packageDetailResponseMap = mallServicePlus.getPackageDetailInfoList(req).stream().collect(toMap(PackageDetailResponse::getPackageCode, dto -> dto, (v1, v2) -> v1));
                        AtomicReference<Long> finalTotalPrice = new AtomicReference<>(0L);
                        for (MedicationRecomDetail medicationRecomDetail : packageDetails) {
                            PackageDetailResponse packageDetailResponse = packageDetailResponseMap.get(medicationRecomDetail.getActivityCode());
                            PackageDetailResponse.PackageSkuInfo packageSkuInfo = packageDetailResponse.getPackageSkuInfo();
                            Integer quantity = medicationRecomDetail.getQuantity();
                            if (medicationRecomDetail.getUsages().contains("每1日")) {
                                medicationRecomDetail.setUsages(medicationRecomDetail.getUsages().replace("每1日", "每日"));
                            }
                            medicineDetailVOList.add(UnitePrescriptionDetailVO.MedicineDetailVO.builder()
                                    .skuCode(packageSkuInfo.getSkuCode())
                                    .skuName(packageSkuInfo.getSkuName())
                                    .quantity(BigDecimal.valueOf(quantity))
                                    .backup(medicationRecomDetail.getBakup())
                                    .usageStr(medicationRecomDetail.getUsages().replace(",", "，"))
                                    .salePrice(BigDecimalUtil.F2Y(packageSkuInfo.getPreferentialPrice()))
                                    .skuLabelInfoVOList(CollectionUtils.isNotEmpty(packageSkuInfo.getSkuLabelInfoVOList()) ? BeanUtil.copyToList(packageSkuInfo.getSkuLabelInfoVOList(), SkuLabelInfoVO.class) : Lists.newArrayList())
                                    .build());
                            Long amount = packageDetailResponse.getPackagePrice() * (quantity / packageSkuInfo.getAmount());
                            int count = quantity % packageSkuInfo.getAmount();
                            if (count != 0) {
                                amount += count * packageSkuInfo.getPreferentialPrice();
                            }
                            finalTotalPrice.set(finalTotalPrice.get() + amount);
                        }
                        totalPrice += finalTotalPrice.get();
                    }
                    if (CollectionUtil.isNotEmpty(skuDetails)) {
                        List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(MedicineDetailReq.builder()
                                .recommendSkuInfoList(skuDetails.stream().map(s -> RecommendSkuInfo.builder().skuId(s.getSkuId()).build()).collect(Collectors.toList()))
                                .agencyId(Long.valueOf(agencyId))
                                .allowQueryLabelInfo(Boolean.TRUE)
                                .enableCompatibleOld(Boolean.TRUE)
                                .build());
                        Map<Long, List<MedicineDetailInfoVO>> skuIdAndMedicineDetailInfoVOMap = medicineDetailInfoVOS.stream().collect(groupingBy(MedicineDetailInfoVO::getSkuId));
                        Map<Long, List<MedicineDetailInfoVO>> oldSkuIdAndMedicineDetailInfoVOMap = medicineDetailInfoVOS.stream().collect(groupingBy(MedicineDetailInfoVO::getOldSkuId));
                        AtomicReference<Long> finalTotalPrice = new AtomicReference<>(0L);
                        for (MedicationRecomDetail medicationRecomDetail : skuDetails) {
                            List<MedicineDetailInfoVO> infoVOS = skuIdAndMedicineDetailInfoVOMap.get(medicationRecomDetail.getSkuId());
                            if (CollectionUtils.isEmpty(infoVOS)) {
                                infoVOS = oldSkuIdAndMedicineDetailInfoVOMap.get(medicationRecomDetail.getSkuId());
                            }
                            if (CollectionUtils.isEmpty(infoVOS)) {
                                log.warn("未获取到sku的信息，处方中的skuId为：{}", medicationRecomDetail.getSkuId());
                                continue;
                            }
                            MedicineDetailInfoVO medicineDetailInfoVO = infoVOS.iterator().next();
                            UnitePrescriptionDetailVO.MedicineDetailVO medicineDetailVO = UnitePrescriptionDetailVO.MedicineDetailVO.builder().skuId(medicineDetailInfoVO.getSkuId())
                                    .skuCode(medicineDetailInfoVO.getSkuCode())
                                    .skuName(medicineDetailInfoVO.getSkuName())
                                    .quantity(BigDecimal.valueOf(medicationRecomDetail.getQuantity()))
                                    .salePrice(BigDecimalUtil.F2Y(medicineDetailInfoVO.getPrice()))
                                    .usageStr(medicationRecomDetail.getUsages())
                                    .backup(medicationRecomDetail.getBakup())
                                    .usageStr(medicationRecomDetail.getUsages())
                                    .skuLabelInfoVOList(CollectionUtils.isNotEmpty(medicineDetailInfoVO.getSkuLabelInfoVOList()) ? BeanUtil.copyToList(medicineDetailInfoVO.getSkuLabelInfoVOList(), SkuLabelInfoVO.class) : Lists.newArrayList())
                                    .build();
                            medicineDetailVOList.add(medicineDetailVO);
                            finalTotalPrice.set(finalTotalPrice.get() + medicineDetailInfoVO.getPrice() * medicationRecomDetail.getQuantity());
                        }
                        totalPrice += finalTotalPrice.get();
                    }
                    prescriptionDetailVO = UnitePrescriptionDetailVO.PrescriptionDetailVO.builder()
                            .recommendId(prescriptionInstanceRelation.getInstanceId())
                            .serialNumber(prescriptionInstanceRelation.getInstanceSn())
                            .prescriptionType(PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue())
                            .medicineDetailVOList(medicineDetailVOList)
                            .status(medicationRecom.getStatus())
                            .invalid(medicationRecom.getInvalid())
                            .invalidAt(medicationRecom.getInvalidAt())
                            .expireAt(medicationRecom.getExpireAt())
                            .createdAt(medicationRecom.getCreatedAt())
                            .doctorId(medicationRecom.getDoctorId())
                            .patientId(medicationRecom.getPatientId())
                            .ucPatientId(medicationRecom.getUcPatientId())
                            .ucDoctorId(medicationRecom.getUcDoctorId())
                            .remark(medicationRecom.getRemark())
                            .pharmacyRemark(medicationRecom.getPharmacyRemark())
                            .mainComplaint(medicationRecom.getMainComplaint())
                            .advice(medicationRecom.getAdvice())
                            .build();
                }
            }
        } else {
            //健康辅助方
            DrHealthPrescription healthPrescription = healthPrescriptionMapper.selectOne(new LambdaQueryWrapper<DrHealthPrescription>().eq(DrHealthPrescription::getId, instanceId));
            agencyId = healthPrescription.getAgencyId();
            List<DrHealthPrescriptionDetail> prescriptionDetails = drHealthPrescriptionDetailDao.findByPrescriptionId(healthPrescription.getId());
            Map<Boolean, List<DrHealthPrescriptionDetail>> detailMap = prescriptionDetails.stream().collect(groupingBy(s -> StrUtil.isNotEmpty(s.getActivityCode())));
            List<DrHealthPrescriptionDetail> packageDetails = detailMap.get(Boolean.TRUE);
            List<DrHealthPrescriptionDetail> skuDetails = detailMap.get(Boolean.FALSE);
            List<UnitePrescriptionDetailVO.MedicineDetailVO> medicineDetailVOList = Lists.newArrayList();
            if (CollectionUtils.isNotEmpty(packageDetails)) {
                PackageDetailReq req = PackageDetailReq.builder()
                        .packageCodeList(packageDetails.stream().map(DrHealthPrescriptionDetail::getActivityCode).distinct().collect(Collectors.toList()))
                        .needQueryUsage(Boolean.TRUE)
                        .allowQueryLabelInfo(Boolean.TRUE)
                        .build();
                Map<String, PackageDetailResponse> packageDetailResponseMap = mallServicePlus.getPackageDetailInfoList(req).stream().collect(toMap(PackageDetailResponse::getPackageCode, dto -> dto, (v1, v2) -> v1));
                AtomicReference<Long> finalTotalPrice = new AtomicReference<>(0L);
                for (DrHealthPrescriptionDetail medicationRecomDetail : packageDetails) {
                    PackageDetailResponse packageDetailResponse = packageDetailResponseMap.get(medicationRecomDetail.getActivityCode());
                    PackageDetailResponse.PackageSkuInfo packageSkuInfo = packageDetailResponse.getPackageSkuInfo();
                    Integer quantity = medicationRecomDetail.getQuantity();
                    medicineDetailVOList.add(UnitePrescriptionDetailVO.MedicineDetailVO.builder()
                            .skuCode(packageSkuInfo.getSkuCode())
                            .skuName(packageSkuInfo.getSkuName())
                            .quantity(BigDecimal.valueOf(quantity))
                            .usageStr(packageSkuInfo.getUsageInfo())
                            .salePrice(BigDecimalUtil.F2Y(packageSkuInfo.getPreferentialPrice()))
                            .skuLabelInfoVOList(CollectionUtils.isNotEmpty(packageSkuInfo.getSkuLabelInfoVOList()) ? BeanUtil.copyToList(packageSkuInfo.getSkuLabelInfoVOList(), SkuLabelInfoVO.class) : Lists.newArrayList())
                            .build());
                    Long amount = packageDetailResponse.getPackagePrice() * (quantity / packageSkuInfo.getAmount());
                    int count = quantity % packageSkuInfo.getAmount();
                    if (count != 0) {
                        amount += count * packageSkuInfo.getPreferentialPrice();
                    }
                    finalTotalPrice.set(finalTotalPrice.get() + amount);
                }
                totalPrice += finalTotalPrice.get();
            }
            if (CollectionUtils.isNotEmpty(skuDetails)) {
                List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(MedicineDetailReq.builder()
                        .agencyId(Long.valueOf(healthPrescription.getAgencyId()))
                        .recommendSkuInfoList(prescriptionDetails.stream().map(s -> RecommendSkuInfo.builder().skuId(s.getSkuId()).build()).collect(Collectors.toList()))
                        .allowQueryLabelInfo(Boolean.TRUE)
                        .enableCompatibleOld(Boolean.TRUE)
                        .build());
                Map<Long, List<MedicineDetailInfoVO>> skuIdAndMedicineDetailInfoVOMap = medicineDetailInfoVOS.stream().collect(groupingBy(MedicineDetailInfoVO::getSkuId));
                Map<Long, List<MedicineDetailInfoVO>> oldSkuIdAndMedicineDetailInfoVOMap = medicineDetailInfoVOS.stream().collect(groupingBy(MedicineDetailInfoVO::getOldSkuId));
                AtomicReference<Long> finalTotalPrice = new AtomicReference<>(0L);
                for (DrHealthPrescriptionDetail prescriptionDetail : prescriptionDetails) {
                    List<MedicineDetailInfoVO> detailInfoVOS = skuIdAndMedicineDetailInfoVOMap.get(prescriptionDetail.getSkuId());
                    if (CollectionUtil.isEmpty(detailInfoVOS)) {
                        detailInfoVOS = oldSkuIdAndMedicineDetailInfoVOMap.get(prescriptionDetail.getSkuId());
                    }
                    if (CollectionUtil.isEmpty(detailInfoVOS)) {
                        continue;
                    }
                    MedicineDetailInfoVO medicineDetailInfoVO = detailInfoVOS.iterator().next();
                    UnitePrescriptionDetailVO.MedicineDetailVO medicineDetailVO = UnitePrescriptionDetailVO.MedicineDetailVO.builder().skuId(medicineDetailInfoVO.getSkuId())
                            .skuCode(medicineDetailInfoVO.getSkuCode())
                            .skuName(medicineDetailInfoVO.getSkuName())
                            .quantity(BigDecimal.valueOf(prescriptionDetail.getQuantity()))
                            .salePrice(BigDecimalUtil.F2Y(medicineDetailInfoVO.getPrice()))
                            .skuLabelInfoVOList(CollectionUtils.isNotEmpty(medicineDetailInfoVO.getSkuLabelInfoVOList()) ? BeanUtil.copyToList(medicineDetailInfoVO.getSkuLabelInfoVOList(), SkuLabelInfoVO.class) : Lists.newArrayList())
                            .build();
                    medicineDetailVOList.add(medicineDetailVO);
                    finalTotalPrice.set(finalTotalPrice.get() + medicineDetailInfoVO.getPrice() * prescriptionDetail.getQuantity());
                }
                totalPrice += finalTotalPrice.get();
            }
            prescriptionDetailVO = UnitePrescriptionDetailVO.PrescriptionDetailVO.builder()
                    .recommendId(healthPrescription.getId())
                    .serialNumber(healthPrescription.getSerialNumber())
                    .prescriptionType(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())
                    .medicineDetailVOList(medicineDetailVOList)
                    .status(healthPrescription.getStatus())
                    .invalid(healthPrescription.getInvalid())
                    .invalidAt(healthPrescription.getInvalidAt())
                    .expireAt(healthPrescription.getExpireAt())
                    .createdAt(healthPrescription.getCreatedAt())
                    .doctorId(healthPrescription.getDoctorId())
                    .patientId(healthPrescription.getPatientId())
                    .ucPatientId(healthPrescription.getUcPatientId())
                    .ucDoctorId(healthPrescription.getUcDoctorId())
                    .build();
        }
        if (Objects.isNull(prescriptionDetailVO)) {
            return Pair.of(totalPrice, null);
        }
        // 获取处方的审核信息
        if (ObjectUtil.notEqual(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue(), prescriptionDetailVO.getPrescriptionType())) {
            Map<Long, Integer> recommendIdAuditLogMap = recomAuditService.listRecomAuditLogByRecommendIds(Sets.newHashSet(prescriptionDetailVO.getRecommendId()))
                    .stream().collect(toMap(RecomAuditLog::getRecomId, RecomAuditLog::getStatus, (v1, v2) -> v1));
            prescriptionDetailVO.setAuditStatus(recommendIdAuditLogMap.get(prescriptionDetailVO.getRecommendId()));
        }
        prescriptionDetailVOList.add(prescriptionDetailVO);
        return Pair.of(totalPrice, prescriptionDetailVOList);
    }

    /**
     * 联合处方校验(健康辅助方排除)
     *
     * @param prescriptionInstanceRelationList
     * @return
     */
    private Boolean checkUnitePrescription(List<PrescriptionInstanceRelation> prescriptionInstanceRelationList) {
        List<PrescriptionInstanceRelation> instanceRelations = prescriptionInstanceRelationList.stream()
                .filter(s -> StrUtil.isNotBlank(s.getParentSn()))
                .filter(s -> !PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue().equals(s.getInstanceBusinessType())).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(instanceRelations)) {
            return Boolean.TRUE;
        }
        AtomicReference<Boolean> flag = new AtomicReference<>(Boolean.TRUE);
        Map<String, List<PrescriptionInstanceRelation>> map = instanceRelations.stream().collect(Collectors.groupingBy(PrescriptionInstanceRelation::getParentSn));
        Map<String, List<PrescriptionInstanceRelation>> parentSnAndPrescriptionInstanceRelationMap = prescriptionInstanceRelationService.queryPrescriptionByParentSn(instanceRelations.stream().map(PrescriptionInstanceRelation::getParentSn).distinct().collect(Collectors.toList()))
                .stream().filter(s -> !PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue().equals(s.getInstanceBusinessType())).collect(Collectors.groupingBy(PrescriptionInstanceRelation::getParentSn));
        parentSnAndPrescriptionInstanceRelationMap.forEach((parentSn, prescriptionInstanceRelationSnList) -> {
            List<PrescriptionInstanceRelation> prescriptionInstanceRelations = map.getOrDefault(parentSn, Lists.newArrayList());
            flag.set(prescriptionInstanceRelations.size() == prescriptionInstanceRelationSnList.size());
        });
        return flag.get();
    }

    /**
     * 联合处方过滤
     *
     * @param prescriptionInstanceRelationList
     * @return
     */
    private List<PrescriptionInstanceRelation> filterTreatmentPlan(List<PrescriptionInstanceRelation> prescriptionInstanceRelationList) {
        log.info("联合处方过滤入参 prescriptionInstanceRelationList:{}", prescriptionInstanceRelationList);
        List<PrescriptionInstanceRelation> instanceRelations = prescriptionInstanceRelationList.stream()
                .filter(s -> StrUtil.isNotBlank(s.getParentSn())).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(instanceRelations)) {
            return Lists.newArrayList();
        }
        List<PrescriptionInstanceRelation> result = Lists.newArrayList();
        Map<String, List<PrescriptionInstanceRelation>> map = instanceRelations.stream().collect(Collectors.groupingBy(PrescriptionInstanceRelation::getParentSn));
        Map<String, List<PrescriptionInstanceRelation>> parentSnAndPrescriptionInstanceRelationMap = prescriptionInstanceRelationService.queryPrescriptionByParentSn(instanceRelations.stream().map(PrescriptionInstanceRelation::getParentSn).distinct().collect(Collectors.toList()))
                .stream().collect(Collectors.groupingBy(PrescriptionInstanceRelation::getParentSn));
        parentSnAndPrescriptionInstanceRelationMap.forEach((parentSn, prescriptionInstanceRelationSnList) -> {
            List<PrescriptionInstanceRelation> prescriptionInstanceRelations = map.getOrDefault(parentSn, Lists.newArrayList());
            if (prescriptionInstanceRelations.size() == prescriptionInstanceRelationSnList.size()) {
                result.addAll(prescriptionInstanceRelations);
            } else {
                log.warn("prescriptionInstanceRelations.size != prescriptionInstanceRelationSnList.size");
            }
        });
        return result;
    }

    /**
     * 订单服务获取治疗方案详情信息
     *
     * @param mallPrescriptionReqList
     * @return
     */
    public MallPrescriptionResponse getTreatmentPlanInfo(List<MallPrescriptionReq> mallPrescriptionReqList, Long ucDoctorId) {
        log.info("start invoke getTreatmentPlanInfo pparam:{}", JSON.toJSONString(mallPrescriptionReqList));
        if (CollectionUtils.isEmpty(mallPrescriptionReqList)) {
            return new MallPrescriptionResponse();
        }
        //子处方实例信息
        List<PrescriptionInstanceRelation> prescriptionInstanceRelationList = Lists.newArrayList();
        Set<Long> westernPrescriptionIdList = mallPrescriptionReqList.stream().filter(s -> PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue().equals(s.getPrescriptionType()) || com.drstrong.health.order.constants.enums.PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode().equals(s.getPrescriptionType()) || PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue().equals(s.getPrescriptionType())).flatMap(s -> s.getPrescriptionIdList().stream()).collect(Collectors.toSet());
        Set<Long> healthPrescriptionIdList = mallPrescriptionReqList.stream().filter(s -> PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue().equals(s.getPrescriptionType())).flatMap(s -> s.getPrescriptionIdList().stream()).collect(Collectors.toSet());
        Map<String, MedicationRecom> medicationRecomMap = Maps.newHashMap();
        Map<Long, List<MedicationRecomDetail>> medicationRecomDetailMap = Maps.newHashMap();
        if (CollectionUtils.isNotEmpty(westernPrescriptionIdList)) {
            List<PrescriptionInstanceRelation> instanceRelations = prescriptionInstanceRelationService.queryByInstanceIdsAndInstanceTypes(westernPrescriptionIdList, Sets.newHashSet(PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue(), PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue()), ucDoctorId);
            prescriptionInstanceRelationList.addAll(instanceRelations);
            medicationRecomMap.putAll(medicationRecomDao.getMedicationRecomByIds(westernPrescriptionIdList).stream().collect(toMap(MedicationRecom::getSerialNumber, Function.identity())));
            medicationRecomDetailMap.putAll(drMedicationRecomDetailService.getSpuNamesByPresIdAndType(instanceRelations.stream().map(PrescriptionInstanceRelation::getInstanceId).collect(Collectors.toList()), com.drstrong.health.common.constant.PrescriptionConstant.PRES_ONLINE).stream().collect(Collectors.groupingBy(MedicationRecomDetail::getRecommendId)));
        }
        Map<String, DrHealthPrescription> drHealthPrescriptionMap = Maps.newHashMap();
        if (CollectionUtils.isNotEmpty(healthPrescriptionIdList)) {
            List<PrescriptionInstanceRelation> instanceRelations = prescriptionInstanceRelationService.queryByInstanceIdsAndInstanceTypes(healthPrescriptionIdList, Sets.newHashSet(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue()), ucDoctorId);
            prescriptionInstanceRelationList.addAll(instanceRelations);
            drHealthPrescriptionMap.putAll(healthPrescriptionMapper.selectList(new LambdaQueryWrapper<DrHealthPrescription>().in(DrHealthPrescription::getId, healthPrescriptionIdList)).stream().collect(toMap(DrHealthPrescription::getSerialNumber, Function.identity())));
        }
        //联合处方校验
        prescriptionInstanceRelationList = filterTreatmentPlan(prescriptionInstanceRelationList);
        if (CollectionUtil.isEmpty(prescriptionInstanceRelationList)) {
            return MallPrescriptionResponse.builder().build();
        }
        Set<String> instanceSnList = prescriptionInstanceRelationList.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(Collectors.toSet());
        //治疗方案处方明细政策
        Map<String, List<PrescriptionInstanceRelation>> instanceRelationMap = prescriptionInstanceRelationList.stream().collect(groupingBy(PrescriptionInstanceRelation::getParentSn));
        Map<String, List<PrescriptionInstanceMedicationPolicy>> instanceMedicationPolicyMap = prescriptionInstanceMedicationPolicyService.getPolicyListByInstanceSnList(instanceSnList).stream().collect(groupingBy(PrescriptionInstanceMedicationPolicy::getInstanceSn));
        List<PrescriptionInstanceRelation> parentInstanceList = prescriptionInstanceRelationService.queryByInstanceSns(Lists.newArrayList(instanceRelationMap.keySet()));
        //治疗方案政策费用信息
        Map<String, PrescriptionInstanceServicePolicyEntity> prescriptionInstanceServicePolicyEntityMap = prescriptionInstanceServicePolicyService.getByInstanceSnList(parentInstanceList.stream()
                .map(PrescriptionInstanceRelation::getInstanceSn).collect(toList())).stream().collect(toMap(PrescriptionInstanceServicePolicyEntity::getInstanceSn, Function.identity()));
        //医生姓名
        List<DoctorVO> doctorVOList = doctorFacadePlus.selectByDoctorIdList(parentInstanceList.stream().map(PrescriptionInstanceRelation::getDoctorId).distinct().collect(toList()));
        Map<Long, DoctorVO> doctorVOMap = Optional.ofNullable(doctorVOList).orElse(Lists.newArrayList()).stream().collect(toMap(DoctorVO::getId, Function.identity()));
        //问诊费信息
        TreatmentServiceFeeSettingLogRequest request = new TreatmentServiceFeeSettingLogRequest();
        request.setRecommendSnList(Lists.newArrayList(instanceSnList));
        List<TreatmentServiceFeeSettingLogResponse> treatmentServiceFeeList = cureConsultFeignClient.queryTreatmentServiceFeeSettingLogs(request).getData();
        Map<String, TreatmentServiceFeeSettingLogResponse> feeSettingLogResponseMap = Optional.ofNullable(treatmentServiceFeeList).orElse(Lists.newArrayList()).stream().collect(toMap(TreatmentServiceFeeSettingLogResponse::getRecommendSn, Function.identity()));
        List<TreatmentPlanInfoVO> treatmentPlanInfoVOList = Lists.newArrayList();
        for (PrescriptionInstanceRelation prescriptionInstanceRelation : parentInstanceList) {
            Long consultationFee = 0L;
            PrescriptionInstanceServicePolicyEntity prescriptionInstanceServicePolicyEntity = prescriptionInstanceServicePolicyEntityMap.get(prescriptionInstanceRelation.getInstanceSn());
            List<PrescriptionInstanceRelation> instanceRelationList = instanceRelationMap.get(prescriptionInstanceRelation.getInstanceSn());
            List<TreatmentPlanInfoVO.PrescriptionDetailVO> prescriptionDetailList = Lists.newArrayList();
            for (PrescriptionInstanceRelation instanceRelation : instanceRelationList) {
                List<PrescriptionInstanceMedicationPolicy> instanceMedicationPolicyList = instanceMedicationPolicyMap.get(instanceRelation.getInstanceSn());
                if (CollectionUtil.isEmpty(instanceMedicationPolicyList)) {
                    log.warn("invoke getTreatmentPlanInfo instanceMedicationPolicyList is empty,instanceSn:{}", instanceRelation.getInstanceSn());
                    continue;
                }
                //子处方维度信息
                if (Objects.nonNull(feeSettingLogResponseMap.get(instanceRelation.getInstanceSn()))) {
                    consultationFee += feeSettingLogResponseMap.get(instanceRelation.getInstanceSn()).getPayAmount();
                }
                TreatmentPlanInfoVO.PrescriptionDetailVO prescriptionDetailVO = TreatmentPlanInfoVO.PrescriptionDetailVO.builder()
                        .prescriptionId(instanceRelation.getInstanceId())
                        .serialNumber(instanceRelation.getInstanceSn())
                        .prescriptionType(instanceRelation.getInstanceType())
                        .build();
                if (ObjectUtil.equals(instanceRelation.getInstanceType(), PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())) {
                    DrHealthPrescription healthPrescription = drHealthPrescriptionMap.get(instanceRelation.getInstanceSn());
                    prescriptionDetailVO.setInvalidFlag(Objects.nonNull(healthPrescription.getInvalid()) && healthPrescription.getInvalid() == 1);
                    prescriptionDetailVO.setExpireFlag(healthPrescription.getExpireAt().getTime() <= System.currentTimeMillis());
                    prescriptionDetailVO.setBuyFlag(healthPrescription.getStatus() > 0);
                } else {
                    MedicationRecom medicationRecom = medicationRecomMap.get(instanceRelation.getInstanceSn());
                    prescriptionDetailVO.setDosageType(medicationRecom.getDosageType());
                    prescriptionDetailVO.setInvalidFlag(Objects.nonNull(medicationRecom.getInvalid()) && medicationRecom.getInvalid() == 1);
                    prescriptionDetailVO.setExpireFlag(medicationRecom.getExpireAt().getTime() <= System.currentTimeMillis());
                    prescriptionDetailVO.setBuyFlag(medicationRecom.getStatus() > 0);
                }
                List<TreatmentPlanInfoVO.PrescriptionRecommendInfoVO> prescriptionRecommendInfoList = Lists.newArrayList();
                Integer postsNum = instanceRelation.getInstanceNum();
                if (ObjectUtil.equals(instanceRelation.getInstanceType(), PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue()) && instanceRelation.getInstanceBusinessType() == 0) {
                    //普通中药方
                    List<TreatmentPlanInfoVO.MedicineDetailVO> medicineDetailVOList = instanceMedicationPolicyList.stream().map(s -> {
                        TreatmentPlanInfoVO.SaleFeeInfo saleFeeInfo = BeanUtil.copyProperties(s.getSaleFeeInfo(), TreatmentPlanInfoVO.SaleFeeInfo.class);
                        return TreatmentPlanInfoVO.MedicineDetailVO.builder()
                                .skuId(s.getSkuId())
                                .skuCode(s.getSkuCode())
                                .skuNum(postsNum * s.getSkuNum())
                                .policyId(s.getPolicyId())
                                .policyValueInfo(s.getPolicyValueInfo())
                                .policyExtendInfo(s.getPolicyExtendInfo())
                                .saleFeeInfo(saleFeeInfo)
                                .build();
                    }).collect(toList());
                    TreatmentPlanInfoVO.PrescriptionRecommendInfoVO prescriptionRecommendInfoVO = TreatmentPlanInfoVO.PrescriptionRecommendInfoVO.builder()
                            .prescriptionBusinessType(0)
                            .quantity(BigDecimal.valueOf(postsNum))
                            .medicineDetailVOList(medicineDetailVOList)
                            .build();
                    prescriptionRecommendInfoList.add(prescriptionRecommendInfoVO);
                } else if (ObjectUtil.equals(instanceRelation.getInstanceType(), PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue()) && instanceRelation.getInstanceBusinessType() == 1) {
                    //协定方
                    prescriptionDetailVO.setPrescriptionType(com.drstrong.health.order.constants.enums.PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode());
                    List<MedicationRecomDetail> medicationRecomDetailList = medicationRecomDetailMap.get(instanceRelation.getInstanceId());
                    List<TreatmentPlanInfoVO.MedicineDetailVO> medicineDetailVOList = medicationRecomDetailList.stream().map(s -> {
                        return TreatmentPlanInfoVO.MedicineDetailVO.builder()
                                .skuId(s.getSkuId())
                                .skuNum(postsNum * s.getQuantity() * 10)
                                .build();
                    }).collect(Collectors.toList());
                    PrescriptionInstanceMedicationPolicy medicationPolicy = instanceMedicationPolicyList.iterator().next();
                    TreatmentPlanInfoVO.SaleFeeInfo saleFeeInfo = BeanUtil.copyProperties(medicationPolicy.getSaleFeeInfo(), TreatmentPlanInfoVO.SaleFeeInfo.class);
                    TreatmentPlanInfoVO.PrescriptionRecommendInfoVO prescriptionRecommendInfoVO = TreatmentPlanInfoVO.PrescriptionRecommendInfoVO.builder()
                            .prescriptionBusinessType(0)
                            .businessCode(medicationPolicy.getBusinessCode())
                            .businessName(medicationPolicy.getSkuName())
                            .quantity(BigDecimal.valueOf(postsNum))
                            .medicineDetailVOList(medicineDetailVOList)
                            .policyId(medicationPolicy.getPolicyId())
                            .policyValueInfo(medicationPolicy.getPolicyValueInfo())
                            .policyExtendInfo(medicationPolicy.getPolicyExtendInfo())
                            .saleFeeInfo(saleFeeInfo)
                            .build();
                    prescriptionRecommendInfoList.add(prescriptionRecommendInfoVO);
                } else {
                    //西药处方 + 健康辅助方
                    instanceMedicationPolicyList.stream().collect(groupingBy(PrescriptionInstanceMedicationPolicy::getBusinessCode)).forEach((businessCode, policys) -> {
                        List<TreatmentPlanInfoVO.MedicineDetailVO> medicineDetailVOList = policys.stream().map(s -> {
                            TreatmentPlanInfoVO.SaleFeeInfo saleFeeInfo = BeanUtil.copyProperties(s.getSaleFeeInfo(), TreatmentPlanInfoVO.SaleFeeInfo.class);
                            return TreatmentPlanInfoVO.MedicineDetailVO.builder()
                                    .skuId(s.getSkuId())
                                    .skuCode(s.getSkuCode())
                                    .skuNum(s.getSkuNum())
                                    .policyId(s.getPolicyId())
                                    .policyValueInfo(s.getPolicyValueInfo())
                                    .policyExtendInfo(s.getPolicyExtendInfo())
                                    .saleFeeInfo(saleFeeInfo)
                                    .build();
                        }).collect(toList());
                        TreatmentPlanInfoVO.PrescriptionRecommendInfoVO prescriptionRecommendInfoVO = TreatmentPlanInfoVO.PrescriptionRecommendInfoVO.builder()
                                .prescriptionBusinessType(policys.iterator().next().getBusinessType())
                                .businessCode(businessCode)
                                .quantity(policys.iterator().next().getQuantity())
                                .medicineDetailVOList(medicineDetailVOList)
                                .build();
                        prescriptionRecommendInfoList.add(prescriptionRecommendInfoVO);
                    });
                }
                prescriptionDetailVO.setPrescriptionRecommendInfoList(prescriptionRecommendInfoList);
                prescriptionDetailList.add(prescriptionDetailVO);
            }
            //治疗方案维度信息
            TreatmentPlanInfoVO treatmentPlanInfoVO = TreatmentPlanInfoVO.builder()
                    .serialNumber(prescriptionInstanceRelation.getInstanceSn())
                    .doctorId(prescriptionInstanceRelation.getDoctorId())
                    .ucDoctorId(prescriptionInstanceRelation.getUcDoctorId())
                    .patientId(prescriptionInstanceRelation.getPatientId())
                    .doctorName(Objects.nonNull(doctorVOMap.get(prescriptionInstanceRelation.getDoctorId())) ? doctorVOMap.get(prescriptionInstanceRelation.getDoctorId()).getName() : CharSequenceUtil.EMPTY)
                    .ucPatientId(prescriptionInstanceRelation.getUcPatientId())
                    .agencyId(prescriptionInstanceRelation.getAgencyId())
                    .servicePackageCode(prescriptionInstanceServicePolicyEntity.getServicePackageCode())
                    .servicePackageFee(prescriptionInstanceServicePolicyEntity.getServicePackageFee().setScale(0, RoundingMode.HALF_UP).longValue())
                    .medicineFee(prescriptionInstanceServicePolicyEntity.getMedicineFee().setScale(0, RoundingMode.HALF_UP).longValue())
                    .policyFee(prescriptionInstanceServicePolicyEntity.getPolicyFee().setScale(0, RoundingMode.HALF_UP).longValue())
                    .serviceRoundOffFee(prescriptionInstanceServicePolicyEntity.getServiceRoundOffFee().setScale(0, RoundingMode.HALF_UP).longValue())
                    .doctorSelfSetFee(prescriptionInstanceServicePolicyEntity.getDoctorSelfSetFee().setScale(0, RoundingMode.HALF_UP).longValue())
                    .treatmentPlanFee(prescriptionInstanceServicePolicyEntity.getTreatmentPlanFee().setScale(0, RoundingMode.HALF_UP).longValue())
                    .consultationFee(consultationFee)
                    .prescriptionDetailList(prescriptionDetailList)
                    .createTime(prescriptionInstanceRelation.getCreatedAt())
                    .build();
            treatmentPlanInfoVOList.add(treatmentPlanInfoVO);
        }
        buildTreatmentPlanExpireTime(treatmentPlanInfoVOList, instanceRelationMap);
        return MallPrescriptionResponse.builder()
                .treatmentPlanInfoVOList(treatmentPlanInfoVOList)
                .uniteFlag(Boolean.TRUE)
                .build();
    }

    /**
     * 订单服务获取处方商品详情信息(兼容老架构)
     *
     * @param mallPrescriptionReqList
     * @param checkUnitePrescription
     * @return
     */
    @Override
    public MallPrescriptionResponse getPrescriptionDetailInfo(List<MallPrescriptionReq> mallPrescriptionReqList, boolean checkUnitePrescription) {
        if (CollectionUtils.isEmpty(mallPrescriptionReqList)) {
            return new MallPrescriptionResponse();
        }
        Map<String, MedicationRecom> medicationRecomMap = Maps.newHashMap();
        List<PrescriptionInstanceRelation> prescriptionInstanceRelationList = Lists.newArrayList();
        Map<Long, List<MedicationRecomDetail>> medicationRecomDetailMap = Maps.newHashMap();
        Set<Long> westernPrescriptionIdList = mallPrescriptionReqList.stream().filter(s -> PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue().equals(s.getPrescriptionType()) || com.drstrong.health.order.constants.enums.PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode().equals(s.getPrescriptionType()) || PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue().equals(s.getPrescriptionType())).flatMap(s -> s.getPrescriptionIdList().stream()).collect(Collectors.toSet());
        Set<Long> healthPrescriptionIdList = mallPrescriptionReqList.stream().filter(s -> PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue().equals(s.getPrescriptionType())).flatMap(s -> s.getPrescriptionIdList().stream()).collect(Collectors.toSet());
        if (CollectionUtils.isNotEmpty(westernPrescriptionIdList)) {
            List<PrescriptionInstanceRelation> instanceRelations = prescriptionInstanceRelationService.list(new LambdaQueryWrapper<PrescriptionInstanceRelation>().in(PrescriptionInstanceRelation::getInstanceId, westernPrescriptionIdList)
                    .in(PrescriptionInstanceRelation::getInstanceType, Lists.newArrayList(PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue(), PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue())));
            prescriptionInstanceRelationList.addAll(instanceRelations);
            medicationRecomMap.putAll(medicationRecomDao.getMedicationRecomByIds(westernPrescriptionIdList).stream().collect(toMap(MedicationRecom::getSerialNumber, Function.identity())));
            medicationRecomDetailMap.putAll(drMedicationRecomDetailService.getSpuNamesByPresIdAndType(instanceRelations.stream().map(PrescriptionInstanceRelation::getInstanceId).collect(Collectors.toList()), com.drstrong.health.common.constant.PrescriptionConstant.PRES_ONLINE).stream().collect(Collectors.groupingBy(MedicationRecomDetail::getRecommendId)));
        }
        List<DrHealthPrescription> drHealthPrescriptionList = Lists.newArrayList();
        Map<Long, List<DrHealthPrescriptionDetail>> healthPrescriptionDetailMap = Maps.newHashMap();
        if (CollectionUtils.isNotEmpty(healthPrescriptionIdList)) {
            drHealthPrescriptionList.addAll(healthPrescriptionMapper.selectList(new LambdaQueryWrapper<DrHealthPrescription>().in(DrHealthPrescription::getId, healthPrescriptionIdList)));
            healthPrescriptionDetailMap.putAll(drHealthPrescriptionDetailDao.getHealthPrescriptionDetailList(healthPrescriptionIdList).stream().collect(Collectors.groupingBy(DrHealthPrescriptionDetail::getPrescriptionId)));
        }
        //联合处方校验
        if (checkUnitePrescription && !checkUnitePrescription(prescriptionInstanceRelationList)) {
            return MallPrescriptionResponse.builder().uniteFlag(Boolean.FALSE).build();
        }
        Set<String> instanceSnList = prescriptionInstanceRelationList.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(Collectors.toSet());
        if (CollectionUtils.isNotEmpty(drHealthPrescriptionList)) {
            instanceSnList.addAll(drHealthPrescriptionList.stream().map(DrHealthPrescription::getSerialNumber).collect(Collectors.toSet()));
        }
        List<PrescriptionInstanceMedicationPolicy> policyListByInstanceSnList = prescriptionInstanceMedicationPolicyService.getPolicyListByInstanceSnList(instanceSnList);
        Map<String, List<PrescriptionInstanceMedicationPolicy>> medicationPolicyMap = policyListByInstanceSnList.stream().collect(Collectors.groupingBy(PrescriptionInstanceMedicationPolicy::getInstanceSn));
        List<MallPrescriptionInfoVO> mallPrescriptionVOList = Lists.newArrayList();
        //协定方价格
        Set<String> prescriptionList = prescriptionInstanceRelationList.stream().filter(s -> PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue().equals(s.getInstanceType()) && s.getInstanceBusinessType() == 1).map(PrescriptionInstanceRelation::getPrescriptionSn).collect(Collectors.toSet());
        Map<String, ChinesePrescriptionInfoEntity> prescriptionInfoEntityMap = Maps.newHashMap();
        Map<String, PrescriptionEntity> prescriptionEntityMap = Maps.newHashMap();
        if (CollectionUtils.isNotEmpty(prescriptionList)) {
            prescriptionEntityMap.putAll(prescriptionMapper.selectList(new LambdaQueryWrapper<PrescriptionEntity>().in(PrescriptionEntity::getPrescriptionSn, prescriptionList)).stream().collect(toMap(PrescriptionEntity::getPrescriptionSn, Function.identity())));
            prescriptionInfoEntityMap.putAll(chinesePrescriptionInfoMapper.selectList(new LambdaQueryWrapper<ChinesePrescriptionInfoEntity>()
                            .in(ChinesePrescriptionInfoEntity::getPrescriptionSn, prescriptionList)
                            .eq(ChinesePrescriptionInfoEntity::getDelFlag, DelFlagEnum.NO.getValue())).stream()
                    .collect(toMap(ChinesePrescriptionInfoEntity::getPrescriptionSn, dto -> dto, (v1, v2) -> v1)));
        }
        //健康辅助方处方 商品详情
        if (CollectionUtils.isNotEmpty(drHealthPrescriptionList)) {
            for (DrHealthPrescription healthPrescription : drHealthPrescriptionList) {
                MallPrescriptionInfoVO mallPrescriptionInfoVO = MallPrescriptionInfoVO.builder()
                        .prescriptionId(healthPrescription.getId())
                        .serialNumber(healthPrescription.getSerialNumber())
                        .agencyId(healthPrescription.getAgencyId())
                        .prescriptionType(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())
                        .invalidFlag(Objects.nonNull(healthPrescription.getInvalid()) && healthPrescription.getInvalid() == 1)
                        .expireFlag(healthPrescription.getExpireAt().getTime() <= System.currentTimeMillis())
                        .buyFlag(healthPrescription.getStatus() > 0)
                        .doctorId(healthPrescription.getDoctorId())
                        .ucDoctorId(healthPrescription.getUcDoctorId())
                        .patientId(healthPrescription.getPatientId())
                        .ucPatientId(healthPrescription.getUcPatientId())
                        .build();
                //健康辅助方
                List<MallPrescriptionInfoVO.PrescriptionDetailVO> prescriptionDetailVOList = Lists.newArrayList();
                Map<Long, Integer> skuIdAndQuantityMap = Maps.newHashMap();
                //处方包含政策信息
                List<PrescriptionInstanceMedicationPolicy> medicationPolicyList = medicationPolicyMap.getOrDefault(healthPrescription.getSerialNumber(), Lists.newArrayList());
                Map<String, List<PrescriptionInstanceMedicationPolicy>> policyMap = medicationPolicyList.stream().collect(Collectors.groupingBy(PrescriptionInstanceMedicationPolicy::getBusinessCode));
                if (CollectionUtil.isNotEmpty(policyMap)) {
                    policyMap.forEach((businessCode, policyList) -> {
                        List<MallPrescriptionInfoVO.MedicineDetailVO> medicineDetailVOList = policyList.stream().map(s -> {
                            Integer quantity = skuIdAndQuantityMap.getOrDefault(s.getSkuId(), 0);
                            skuIdAndQuantityMap.put(s.getSkuId(), quantity + s.getSkuNum());
                            return MallPrescriptionInfoVO.MedicineDetailVO.builder()
                                    .skuId(s.getSkuId())
                                    .skuCode(s.getSkuCode())
                                    .skuNum(s.getSkuNum())
                                    .policyId(s.getPolicyId())
                                    .policyValueInfo(s.getPolicyValueInfo())
                                    .policyExtendInfo(s.getPolicyExtendInfo())
                                    .build();
                        }).collect(Collectors.toList());
                        PrescriptionInstanceMedicationPolicy instanceMedicationPolicy = policyList.iterator().next();
                        MallPrescriptionInfoVO.PrescriptionDetailVO prescriptionDetailVO = MallPrescriptionInfoVO.PrescriptionDetailVO.builder()
                                .prescriptionBusinessType(instanceMedicationPolicy.getBusinessType())
                                .businessCode(businessCode)
                                .quantity(instanceMedicationPolicy.getQuantity())
                                .policyFlag(CollectionUtils.isEmpty(policyList.stream().filter(s -> s.getPolicyId() == 0).collect(Collectors.toList())))
                                .medicineDetailVOList(medicineDetailVOList)
                                .build();
                        prescriptionDetailVOList.add(prescriptionDetailVO);
                    });
                }
                List<DrHealthPrescriptionDetail> drHealthPrescriptionDetails = healthPrescriptionDetailMap.get(healthPrescription.getId());
                for (DrHealthPrescriptionDetail medicationRecomDetail : drHealthPrescriptionDetails) {
                    Integer quantity = skuIdAndQuantityMap.getOrDefault(medicationRecomDetail.getSkuId().longValue(), 0);
                    if (quantity != medicationRecomDetail.getQuantity()) {
                        //处方商品无政策
                        MallPrescriptionInfoVO.PrescriptionDetailVO prescriptionDetailVO = MallPrescriptionInfoVO.PrescriptionDetailVO.builder()
                                .prescriptionBusinessType(PrescriptionRelationBusinessTypeEnum.HEALTH_PRODUCTS.getValue())
                                .medicineDetailVOList(Lists.newArrayList(MallPrescriptionInfoVO.MedicineDetailVO.builder()
                                        .skuId(medicationRecomDetail.getSkuId())
                                        .skuNum(medicationRecomDetail.getQuantity() - quantity)
                                        .build()))
                                .build();
                        prescriptionDetailVOList.add(prescriptionDetailVO);
                    }
                }
                mallPrescriptionInfoVO.setPrescriptionDetailVOList(prescriptionDetailVOList);
                mallPrescriptionVOList.add(mallPrescriptionInfoVO);
            }
        }
        //中药处方/协定方/西药/健康辅助方处方 商品详情
        if (CollectionUtils.isNotEmpty(prescriptionInstanceRelationList)) {
            for (PrescriptionInstanceRelation prescriptionInstanceRelation : prescriptionInstanceRelationList) {
                MedicationRecom medicationRecom = medicationRecomMap.get(prescriptionInstanceRelation.getInstanceSn());
                MallPrescriptionInfoVO mallPrescriptionInfoVO = MallPrescriptionInfoVO.builder()
                        .prescriptionId(medicationRecom.getId())
                        .serialNumber(medicationRecom.getSerialNumber())
                        .agencyId(medicationRecom.getAgencyId())
                        .dosageType(medicationRecom.getDosageType())
                        .prescriptionType(prescriptionInstanceRelation.getInstanceType())
                        .invalidFlag(Objects.nonNull(medicationRecom.getInvalid()) && medicationRecom.getInvalid() == 1)
                        .expireFlag(medicationRecom.getExpireAt().getTime() <= System.currentTimeMillis())
                        .buyFlag(medicationRecom.getStatus() > 0)
                        .doctorId(medicationRecom.getDoctorId())
                        .ucDoctorId(medicationRecom.getUcDoctorId())
                        .patientId(medicationRecom.getPatientId())
                        .ucPatientId(medicationRecom.getUcPatientId())
                        .build();
                //处方详情明细
                List<MedicationRecomDetail> medicationRecomDetailList = medicationRecomDetailMap.get(prescriptionInstanceRelation.getInstanceId());
                //处方包含政策信息
                List<PrescriptionInstanceMedicationPolicy> medicationPolicyList = medicationPolicyMap.getOrDefault(prescriptionInstanceRelation.getInstanceSn(), Lists.newArrayList());
                if (PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue().equals(prescriptionInstanceRelation.getInstanceType()) && prescriptionInstanceRelation.getInstanceBusinessType().equals(0)) {
                    //中药处方
                    Integer postsNum = medicationRecom.getPostsNum();
                    List<MallPrescriptionInfoVO.MedicineDetailVO> medicineDetailVOList = medicationRecomDetailMap.get(medicationRecom.getId()).stream().map(s -> MallPrescriptionInfoVO.MedicineDetailVO.builder().skuId(s.getSkuId()).skuNum(postsNum * s.getQuantity() * 10).build()).collect(Collectors.toList());
                    if (CollectionUtil.isNotEmpty(medicationPolicyList)) {
                        Map<Long, PrescriptionInstanceMedicationPolicy> skuIdMap = medicationPolicyList.stream().collect(toMap(PrescriptionInstanceMedicationPolicy::getSkuId, i -> i));
                        medicineDetailVOList.forEach(s -> {
                            s.setSkuCode(skuIdMap.get(s.getSkuId()) == null ? null : skuIdMap.get(s.getSkuId()).getSkuCode());
                            s.setPolicyId(skuIdMap.get(s.getSkuId()) == null ? null : skuIdMap.get(s.getSkuId()).getPolicyId());
                            s.setPolicyValueInfo(skuIdMap.get(s.getSkuId()) == null ? null : skuIdMap.get(s.getSkuId()).getPolicyValueInfo());
                            s.setPolicyExtendInfo(skuIdMap.get(s.getSkuId()) == null ? null : skuIdMap.get(s.getSkuId()).getPolicyExtendInfo());
                        });
                    }

                    mallPrescriptionInfoVO.setPrescriptionDetailVOList(Lists.newArrayList(MallPrescriptionInfoVO.PrescriptionDetailVO.builder()
                            .medicineDetailVOList(medicineDetailVOList)
                            .build()));
                } else if (PrescriptionRelationBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue().equals(prescriptionInstanceRelation.getInstanceBusinessType())) {
                    //当前处方为协定方
                    Boolean policyFlag = Boolean.FALSE;
                    Integer postsNum = medicationRecom.getPostsNum();
                    PrescriptionInstanceMedicationPolicy medicationPolicy = null;
                    if (CollectionUtil.isNotEmpty(medicationRecomDetailList) && CollectionUtil.isNotEmpty(medicationPolicyList) && medicationPolicyList.iterator().next().getBusinessType().equals(PrescriptionRelationBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
                        policyFlag = Boolean.TRUE;
                        medicationPolicy = medicationPolicyList.iterator().next();
                    }
                    Long policyId = Objects.nonNull(medicationPolicy) ? medicationPolicy.getPolicyId() : null;
                    String policyValueInfo = Objects.nonNull(medicationPolicy) ? medicationPolicy.getPolicyValueInfo() : null;
                    String policyExtendInfo = Objects.nonNull(medicationPolicy) ? medicationPolicy.getPolicyExtendInfo() : null;
                    PrescriptionEntity prescriptionEntity = prescriptionEntityMap.get(prescriptionInstanceRelation.getPrescriptionSn());
                    ChinesePrescriptionInfoEntity chinesePrescriptionInfoEntity = prescriptionInfoEntityMap.get(prescriptionInstanceRelation.getPrescriptionSn());
                    List<MallPrescriptionInfoVO.MedicineDetailVO> medicineDetailVOList = medicationRecomDetailList.stream().map(s -> MallPrescriptionInfoVO.MedicineDetailVO.builder().skuId(s.getSkuId()).skuNum(postsNum * s.getQuantity() * 10).build()).collect(Collectors.toList());
                    mallPrescriptionInfoVO.setPrescriptionType(com.drstrong.health.order.constants.enums.PrescriptionTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode());
                    mallPrescriptionInfoVO.setPrescriptionDetailVOList(Lists.newArrayList(MallPrescriptionInfoVO.PrescriptionDetailVO.builder()
                            .prescriptionBusinessType(PrescriptionRelationBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())
                            .businessCode(prescriptionInstanceRelation.getPrescriptionSn())
                            .policyFlag(policyFlag)
                            .businessName(prescriptionEntity.getPrescriptionName())
                            .agreementPrice(chinesePrescriptionInfoEntity.getPrice())
                            .quantity(BigDecimal.valueOf(postsNum))
                            .policyId(policyId)
                            .policyValueInfo(policyValueInfo)
                            .policyExtendInfo(policyExtendInfo)
                            .medicineDetailVOList(medicineDetailVOList)
                            .build()));
                } else if (PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue().equals(prescriptionInstanceRelation.getInstanceType())) {
                    //西药处方
                    List<MallPrescriptionInfoVO.PrescriptionDetailVO> prescriptionDetailVOList = Lists.newArrayList();
                    Map<Long, Integer> skuIdAndQuantityMap = Maps.newHashMap();
                    Map<String, List<PrescriptionInstanceMedicationPolicy>> policyMap = medicationPolicyList.stream().collect(Collectors.groupingBy(PrescriptionInstanceMedicationPolicy::getBusinessCode));
                    if (CollectionUtil.isNotEmpty(policyMap)) {
                        policyMap.forEach((businessCode, policyList) -> {
                            List<MallPrescriptionInfoVO.MedicineDetailVO> medicineDetailVOList = policyList.stream().map(s -> {
                                Integer quantity = skuIdAndQuantityMap.getOrDefault(s.getSkuId(), 0);
                                skuIdAndQuantityMap.put(s.getSkuId(), quantity + s.getSkuNum());
                                return MallPrescriptionInfoVO.MedicineDetailVO.builder()
                                        .skuId(s.getSkuId())
                                        .skuCode(s.getSkuCode())
                                        .skuNum(s.getSkuNum())
                                        .policyId(s.getPolicyId())
                                        .policyValueInfo(s.getPolicyValueInfo())
                                        .policyExtendInfo(s.getPolicyExtendInfo())
                                        .build();
                            }).collect(Collectors.toList());
                            MallPrescriptionInfoVO.PrescriptionDetailVO prescriptionDetailVO = MallPrescriptionInfoVO.PrescriptionDetailVO.builder()
                                    .prescriptionBusinessType(policyList.iterator().next().getBusinessType())
                                    .businessCode(businessCode)
                                    .quantity(policyList.iterator().next().getQuantity())
                                    .policyFlag(CollectionUtils.isEmpty(policyList.stream().filter(s -> s.getPolicyId() == 0).collect(Collectors.toList())))
                                    .medicineDetailVOList(medicineDetailVOList)
                                    .build();
                            prescriptionDetailVOList.add(prescriptionDetailVO);
                        });
                    }
                    for (MedicationRecomDetail medicationRecomDetail : medicationRecomDetailList) {
                        Integer quantity = skuIdAndQuantityMap.getOrDefault(medicationRecomDetail.getSkuId().longValue(), 0);
                        if (!quantity.equals(medicationRecomDetail.getQuantity())) {
                            //处方商品无政策
                            MallPrescriptionInfoVO.PrescriptionDetailVO prescriptionDetailVO = MallPrescriptionInfoVO.PrescriptionDetailVO.builder()
                                    .prescriptionBusinessType(PrescriptionRelationBusinessTypeEnum.SINGLE_DRUG.getValue())
                                    .medicineDetailVOList(Lists.newArrayList(MallPrescriptionInfoVO.MedicineDetailVO.builder()
                                            .skuId(medicationRecomDetail.getSkuId())
                                            .skuNum(medicationRecomDetail.getQuantity() - quantity)
                                            .build()))
                                    .build();
                            prescriptionDetailVOList.add(prescriptionDetailVO);
                        }
                    }
                    mallPrescriptionInfoVO.setPrescriptionDetailVOList(prescriptionDetailVOList);
                }
                mallPrescriptionVOList.add(mallPrescriptionInfoVO);
            }
        }
        return MallPrescriptionResponse.builder()
                .uniteFlag(Boolean.TRUE)
                .mallPrescriptionInfoVOList(mallPrescriptionVOList)
                .build();
    }

    @Override
    public List<PrescriptionRecommendedVO> joinRecommendPrescriptionList(PrescriptionRecommendedReq recommendedReq) {
        List<String> recommendPreCodes = recommendedReq.getRecommendPreCodes();
        if (CollUtil.isEmpty(recommendPreCodes)) {
            return Collections.emptyList();
        }

        //查推荐处方
        List<RecommendPrescriptionVO> prescriptionVOS = prescriptionRecommendService.getPrescriptionRecommendedByPrescriptionSns(recommendPreCodes);
        if (CollUtil.isEmpty(prescriptionVOS)) {
            return Collections.emptyList();
        }
        List<PrescriptionRecommendedVO> vo = Lists.newArrayListWithCapacity(prescriptionVOS.size());

        //查药品
        List<Long> ids = prescriptionVOS.stream().map(RecommendPrescriptionVO::getId).collect(Collectors.toList());
        List<PrescriptionRecomDetailInfoVO> details = prescriptionRecomDetailMapper.getRecomDetailInfoByPrescriptionRecomIdList(ids);
        Map<Long, List<PrescriptionRecomDetailInfoVO>> detailsMap = details.stream().collect(Collectors.groupingBy(PrescriptionRecomDetailInfoVO::getPrescriptionRecomId));
        List<QueryAgencySkuRequest> skuRequests = Lists.newArrayListWithCapacity(details.size());
        for (RecommendPrescriptionVO prescriptionVO : prescriptionVOS) {
            List<PrescriptionRecomDetailInfoVO> infoVos = detailsMap.get(prescriptionVO.getId());
            if (CollectionUtil.isEmpty(infoVos)) {
                continue;
            }
            for (PrescriptionRecomDetailInfoVO infoVo : infoVos) {
                skuRequests.add(QueryAgencySkuRequest.builder()
                        .agencyId(Long.valueOf(prescriptionVO.getAgencyId()))
                        .skuId(infoVo.getMedicineId())
                        .quantity(1)
                        .recommendType(PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue())
                        .build());
            }
        }
        List<SkuBaseDetailInfoResponse> skuBaseDetailInfoResponses = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(skuRequests);

        Map<String, SkuBaseDetailInfoResponse> skuMap = Stream.concat(
                skuBaseDetailInfoResponses.stream().collect(Collectors.toMap(
                        item -> item.getAgencyId() + StrUtil.UNDERLINE + item.getSkuId(),
                        item -> item, (k1, k2) -> k1)).entrySet().stream(),
                skuBaseDetailInfoResponses.stream().collect(Collectors.toMap(
                        item -> item.getAgencyId() + StrUtil.UNDERLINE + item.getOldSkuId(),
                        item -> item, (k1, k2) -> k1)).entrySet().stream()
        ).collect(Collectors.toMap(
                Map.Entry::getKey,
                Map.Entry::getValue,
                (v1, v2) -> v1
        ));

        for (RecommendPrescriptionVO prescriptionVO : prescriptionVOS) {
            BigDecimal totalPrice = BigDecimal.ZERO;
            List<PrescriptionRecomDetailInfoVO> detailInfoVOS = detailsMap.get(prescriptionVO.getId());
            if (CollUtil.isEmpty(detailInfoVOS)) {
                log.error("推荐处方不存在sku,prescriptionSn:{}", prescriptionVO.getPrescriptionSn());
                continue;
            }
            List<PrescriptionRecommendedVO.RecommendedDetailVO> recommendedDetailVOS = Lists.newArrayListWithCapacity(detailInfoVOS.size());
            for (PrescriptionRecomDetailInfoVO sku : detailInfoVOS) {
                String skuKey = prescriptionVO.getAgencyId() + StrUtil.UNDERLINE + sku.getMedicineId();
                SkuBaseDetailInfoResponse infoResponse = skuMap.get(skuKey);
                Integer medicineNum = sku.getMedicineNum();
                recommendedDetailVOS.add(PrescriptionRecommendedVO.RecommendedDetailVO.builder()
                        .skuCode(sku.getMedicineCode())
                        .skuName(sku.getMedicineName())
                        .quantity(medicineNum)
                        .skuId(sku.getMedicineId())
                        .build());
                BigDecimal mul = NumberUtil.mul(medicineNum, infoResponse.getPrice());
                totalPrice = NumberUtil.add(totalPrice, mul);
            }
            // 找出最大的用药周期（以天为单位）
            PrescriptionRecomDetailInfoVO maxMedicineCycleVO = detailInfoVOS.stream()
                    .max(Comparator.comparing(IPrescriptionServiceImpl::medicineCycleConvertToDays))
                    .orElse(null);
            PrescriptionRecommendedVO recommendedVO = PrescriptionRecommendedVO
                    .builder()
                    .businessCode(prescriptionVO.getPrescriptionSn())
                    .businessName(prescriptionVO.getName())
                    .totalPrice(BigDecimalUtil.F2Y(totalPrice))
                    .recommendedDetailVOList(recommendedDetailVOS)
                    .medicalCycle(medicineCycleConvertToDays(maxMedicineCycleVO) + "天")
                    .suggestWeight(prescriptionVO.getSuggestWeight())
                    .build();
            vo.add(recommendedVO);
        }
        //需要根据药品种类和数量去重,药品完全一样的按照排序值取第一个
        return joinRecommendPreDuplicateRemoval(vo);
    }

    private List<PrescriptionRecommendedVO> joinRecommendPreDuplicateRemoval(List<PrescriptionRecommendedVO> vo) {
        if (CollUtil.isEmpty(vo)) {
            return Collections.emptyList();
        }
        List<PrescriptionRecommendedVO> uniqueList = new ArrayList<>(vo.stream()
                .collect(Collectors.toMap(
                        // 使用skuId和quantity组成的Map作为key
                        business -> business.getRecommendedDetailVOList().stream()
                                .collect(Collectors.toMap(detail -> detail.getSkuCode(), detail -> detail.getQuantity())),
                        // 使用Business对象作为值
                        business -> business,
                        // 如果key冲突，取suggestWeight较大的对象，若为空则默认1.0
                        (existing, replacement) -> Optional.ofNullable(existing.getSuggestWeight()).orElse(1) >
                                Optional.ofNullable(replacement.getSuggestWeight()).orElse(1) ? existing : replacement
                )).values());
        return uniqueList;
    }

    @Override
    public List<PrescriptionVO> queryPrescriptionInfoByPrescriptionSns(List<String> prescriptionSns) {
        if (CollUtil.isEmpty(prescriptionSns)) {
            return Collections.emptyList();
        }
        return this.baseMapper.queryPrescriptionInfoByPrescriptionSns(prescriptionSns);
    }

    // 将用药周期转换为天数
    private static double medicineCycleConvertToDays(PrescriptionRecomDetailInfoVO vo) {
        double cycle = vo.getMedicineCycle();
        String unit = vo.getMedicineCycleUnit();
        switch (unit) {
            case "周":
                return cycle * 7;
            case "月":
                return cycle * 30;
            case "天":
            default:
                return cycle;
        }
    }

    @Override
    @Transactional
    public Map<Long, List<Long>> dealCategory(DealCategoryDTO dto) {
        log.info("dealCategory :{}", JSONObject.toJSONString(dto));
        if (CollectionUtil.isEmpty(dto.getMap())) {
            return new HashMap<>();
        }
        Map<Long, List<Long>> idListToCategoryIdMap = new HashMap<>();
        // 遍历map，将idList和categoryId添加到idListToCategoryIdMap中
        dto.getMap().forEach((categoryId, idList) -> {
            idList.forEach(id -> {
                if (idListToCategoryIdMap.containsKey(id)) {
                    idListToCategoryIdMap.get(id).add(categoryId);
                } else {
                    idListToCategoryIdMap.put(id, Lists.newArrayList(categoryId));
                }
            });
        });
        //数据填写错误时传入-1，清空指定id数据
        idListToCategoryIdMap.forEach((id, categoryIdList) -> {
            if (categoryIdList.contains(-1L)) {
                idListToCategoryIdMap.put(id, Collections.emptyList());
            }
        });
        // 批量更新
        if (0 == dto.getType()) {
            idListToCategoryIdMap.forEach((id, categoryIdList) -> {
                prescriptionRecommendMapper.batchUpdateCategoryById(categoryIdList, id);
            });
        } else if (1 == dto.getType()) {
            idListToCategoryIdMap.forEach((id, categoryIdList) -> {
                prescriptionMapper.batchUpdateCategoryById(categoryIdList, id);
            });
        }
        return idListToCategoryIdMap;
    }

    @Override
    public List<PrescriptionUnionDrugVO> getUnionUseDrugDetailV2(Long unionUseDrugId) {
        List<PrescriptionUnionDrugVO> list = new ArrayList<>();
        // 通过列表ID查找到所有的处方SN
        if (Objects.isNull(unionUseDrugId)) {
            log.error("传入的列表ID有误, unionUseDrugId:{}", unionUseDrugId);
            return list;
        }
        PrescriptionUnionUseDrug prescriptionUnionUseDrug = prescriptionUnionUseDrugService.getById(unionUseDrugId);
        if (Objects.nonNull(prescriptionUnionUseDrug)) {
            List<String> relationIdStr = Arrays.stream(prescriptionUnionUseDrug.getBusinessRelationId().split(",")).collect(toList());
            List<Long> relationIds = relationIdStr.stream().map(Long::parseLong).collect(toList());
            List<PrescriptionBusinessRelation> relationList = prescriptionBusinessRelationMapper.listBusinessRelationByIds(relationIds);
            if (CollUtil.isEmpty(relationList)) {
                return Collections.emptyList();
            }
            Map<Integer, List<PrescriptionBusinessRelation>> relationMap = relationList.stream().collect(Collectors.groupingBy(PrescriptionBusinessRelation::getRelationBusinessType));
            relationMap.forEach((k, businessRelations) -> {
                List<UnionDrugDetailVO> detailVOList = new ArrayList<>();
                List<String> codes = businessRelations.stream().map(PrescriptionBusinessRelation::getRelationBusinessCode).collect(Collectors.toList());
                Map<String, PrescriptionBusinessRelation> businessRelationMap = businessRelations.stream().collect(toMap(PrescriptionBusinessRelation::getRelationBusinessCode, Function.identity(), (r1, r2) -> r2));
                if (ObjectUtil.equal(k, PrescriptionRelationBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue())) {
                    List<RecommendPrescriptionVO> prescriptionRecommendedVOS = prescriptionRecommendService.getPrescriptionRecommendedByPrescriptionSns(codes);
                    if (CollUtil.isNotEmpty(prescriptionRecommendedVOS)) {
                        for (RecommendPrescriptionVO recommendedVO : prescriptionRecommendedVOS) {
                            String stateDesc = getUnionDrugStateDesc(k, recommendedVO.getInvalid(), ObjectUtil.equal(recommendedVO.getEffective(), PrescriptionRecomContant.UNEFFECTIVE_PRESCRIPTION));
                            UnionDrugDetailVO drugDetailVO = buildUnionDrugDetailVO(recommendedVO.getPrescriptionSn(), recommendedVO.getName(),
                                    businessRelationMap.get(recommendedVO.getPrescriptionSn()).getRelationNum(), k, stateDesc);
                            List<Sku> skus = recommendedVO.getSkus();
                            List<UnionDrugDetailVO.SkuInfoVO> skuInfoVOList = new ArrayList<>();
                            for (Sku sku : skus) {
                                UnionDrugDetailVO.SkuInfoVO skuInfoVO = new UnionDrugDetailVO.SkuInfoVO();
                                skuInfoVO.setSkuId(sku.getSkuId());
                                skuInfoVO.setSkuCode(sku.getSkuCode());
                                skuInfoVO.setSkuName(sku.getName());
                                skuInfoVO.setQuantity(sku.getQuantity());
                                skuInfoVOList.add(skuInfoVO);
                            }
                            drugDetailVO.setSkuInfoVOList(skuInfoVOList);
                            detailVOList.add(drugDetailVO);
                        }
                    }
                } else if (ObjectUtil.equal(k, PrescriptionRelationBusinessTypeEnum.HEALTH_PRODUCTS.getValue()) || ObjectUtil.equal(k, PrescriptionRelationBusinessTypeEnum.SINGLE_DRUG.getValue())) {
                    List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(MedicineDetailReq.builder().needQueryStock(Boolean.TRUE).needQueryUsage(Boolean.TRUE).recommendSkuInfoList(buildRecommendSkuInfoList(codes)).build());
                    if (CollUtil.isNotEmpty(medicineDetailInfoVOS)) {
                        for (MedicineDetailInfoVO detailInfoVO : medicineDetailInfoVOS) {
                            String stateDesc = getUnionDrugStateDesc(k, detailInfoVO.getSkuStatus(), CollUtil.isEmpty(detailInfoVO.getSkuCanStockDTOList()));
                            if (ObjectUtil.equal(detailInfoVO.getSkuStatus(), UpOffEnum.DOWN.getCode())) {
                                stateDesc = PrescriptionConstant.REMOVE_FROM_SHELVES_DESC;
                            } else if (CollUtil.isEmpty(detailInfoVO.getSkuCanStockDTOList())) {
                                stateDesc = PrescriptionConstant.INSUFFICIENT_INVENTORY_DESC;
                            }

                            PrescriptionBusinessRelation prescriptionBusinessRelation = businessRelationMap.getOrDefault(detailInfoVO.getSkuCode(), new PrescriptionBusinessRelation());
                            UnionDrugDetailVO drugDetailVO = buildUnionDrugDetailVO(detailInfoVO.getSkuCode(), detailInfoVO.getSkuName(),
                                    prescriptionBusinessRelation.getRelationNum(), k, stateDesc);

                            if (ObjectUtil.equal(k, PrescriptionRelationBusinessTypeEnum.SINGLE_DRUG.getValue())) {
                                drugDetailVO.setUsageInfo(detailInfoVO.getUsageInfo());
                                UsageDosage usageDosage = prescriptionBusinessRelation.getUsageDosage();
                                if (ObjectUtil.isNotNull(usageDosage)) {
                                    drugDetailVO.setUsageDosage(BeanUtil.copyProperties(usageDosage, UsageDosageVO.class));
                                }
                            }
                            detailVOList.add(drugDetailVO);
                        }
                    }
                } else if (ObjectUtil.equal(k, PrescriptionRelationBusinessTypeEnum.PACKAGE.getValue())) {
                    List<PackageDetailResponse> packageDetailInfoList = mallServicePlus.getPackageDetailInfoList(PackageDetailReq.builder().needQueryStock(Boolean.TRUE).allowQueryLabelInfo(Boolean.FALSE).packageCodeList(codes).build());
                    if (CollUtil.isNotEmpty(packageDetailInfoList)) {
                        for (PackageDetailResponse packageDetailResponse : packageDetailInfoList) {
                            PackageDetailResponse.PackageSkuInfo packageSkuInfo = packageDetailResponse.getPackageSkuInfo();
                            List<MedicationDefaultUsageBO> medicineDefaultUsage = mallServicePlus.getMedicineDefaultUsage(CollUtil.newHashSet(packageSkuInfo.getSkuId()));

                            String stateDesc = getUnionDrugStateDesc(k, packageDetailResponse.getStatus(), CollUtil.isEmpty(packageSkuInfo.getSkuCanStockDTOList()));
                            UnionDrugDetailVO drugDetailVO = buildUnionDrugDetailVO(packageDetailResponse.getPackageCode(), packageDetailResponse.getPackageName(),
                                    businessRelationMap.get(packageDetailResponse.getPackageCode()).getRelationNum(), k, stateDesc);
                            MedicationDefaultUsageBO medicationDefaultUsageBO = new MedicationDefaultUsageBO();
                            if (CollUtil.isNotEmpty(medicineDefaultUsage)) {
                                medicationDefaultUsageBO = medicineDefaultUsage.stream().findFirst().get();
                            }
                            List<UnionDrugDetailVO.SkuInfoVO> skuInfoVOS = Collections.singletonList(UnionDrugDetailVO.SkuInfoVO.builder()
                                    .skuName(packageSkuInfo.getSkuName()).medicationDefaultUsageVO(BeanUtil.toBean(medicationDefaultUsageBO, MedicationDefaultUsageVO.class)).skuCode(packageSkuInfo.getSkuCode()).quantity(packageSkuInfo.getAmount()).build());

                            drugDetailVO.setSkuInfoVOList(skuInfoVOS);
                            detailVOList.add(drugDetailVO);
                        }
                    }
                }
                list.add(PrescriptionUnionDrugVO.builder()
                        .unionType(k)
                        .drugDetailList(detailVOList)
                        .unionTypeDesc(PrescriptionRelationBusinessTypeEnum.getDescByVale(k))
                        .build()
                );
            });
        }
        return list;
    }

    @Override
    public Map<String, PrescriptionVO> queryPrescriptionInfoMap(List<String> prescriptionSns) {
        log.info("批量获取协定方Map, prescriptionSns:{}", prescriptionSns);
        if (CollUtil.isEmpty(prescriptionSns)) {
            return Maps.newHashMap();
        }
        QueryPrescriptionRequest request = new QueryPrescriptionRequest();
        request.setPrescriptionSnList(prescriptionSns);
        request.setPageSize(-1);
        PageResult<PrescriptionVO> pageResult = this.queryPage(request);
        if (pageResult.getList().isEmpty()) {
            return Maps.newHashMap();
        }
        List<PrescriptionVO> list = pageResult.getList();
        return list.stream().collect(Collectors.toMap(PrescriptionVO::getPrescriptionSn, v -> v, (v1, v2) -> v1));
    }

    @Override
    public Map<String, PrescriptionVO> queryAgreementPrescriptionVOMap(List<String> prescriptionSnList) {
        log.info("批量获取协定方Map, prescriptionSns:{}", prescriptionSnList);
        if (CollUtil.isEmpty(prescriptionSnList)) {
            return Maps.newHashMap();
        }
        List<PrescriptionVO> prescriptionVOList = this.baseMapper.queryPrescriptionVOBySnList(prescriptionSnList);
        Map<String, ChinesePrescriptionInfoVO> chinesePrescriptionInfoVOMap = chinesePrescriptionInfoService.queryChinesePrescriptionVOMapByPrescriptionSnList(prescriptionSnList);
        prescriptionVOList.forEach(p -> {
            ChinesePrescriptionInfoVO chinesePrescriptionInfoVO = chinesePrescriptionInfoVOMap.get(p.getPrescriptionSn());
            if (ObjectUtil.isNotEmpty(chinesePrescriptionInfoVO)) {
                p.setChinesePrescriptionInfo(chinesePrescriptionInfoVO);
            }
        });
        return prescriptionVOList.stream().collect(Collectors.toMap(PrescriptionVO::getPrescriptionSn, v -> v, (v1, v2) -> v1));
    }

    @Override
    public Map<String, Long> queryPrescriptionPriceBySns(Set<String> prescriptionSns) {
        if (CollUtil.isEmpty(prescriptionSns)) {
            return MapUtil.empty();
        }
        LambdaQueryWrapper<ChinesePrescriptionInfoEntity> queryWrapper = Wrappers.<ChinesePrescriptionInfoEntity>lambdaQuery()
                .in(ChinesePrescriptionInfoEntity::getPrescriptionSn, prescriptionSns)
                .eq(ChinesePrescriptionInfoEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .select(ChinesePrescriptionInfoEntity::getId, ChinesePrescriptionInfoEntity::getPrescriptionSn, ChinesePrescriptionInfoEntity::getPrice);
        List<ChinesePrescriptionInfoEntity> prescriptionInfoEntityList = chinesePrescriptionInfoService.list(queryWrapper);
        if (CollUtil.isNotEmpty(prescriptionInfoEntityList)) {
            return prescriptionInfoEntityList.stream()
                    .collect(Collectors.toMap(
                            ChinesePrescriptionInfoEntity::getPrescriptionSn,
                            ChinesePrescriptionInfoEntity::getPrice, (k1, k2) -> k2));
        }
        return MapUtil.empty();
    }

    private void queryTreatmentPlanPrice(RpMatchResultResponse rpMatchResultResponse, Boolean newIncomeMode) {
        if (!BooleanUtil.isTrue(newIncomeMode)) {
            return;
        }

        List<RpMatchResultResponse.RpMedicationInfo> rpMedicationInfos = rpMatchResultResponse.getRpMedicationInfos();
        if (CollUtil.isEmpty(rpMedicationInfos)) {
            return;
        }

        TreatmentPlanPriceRequest request = new TreatmentPlanPriceRequest();
        List<TreatmentPlanPriceRequest.RpMedicationInfo> medicationInfos = new ArrayList<>();
        for (RpMatchResultResponse.RpMedicationInfo rpMedicationInfo : rpMedicationInfos) {
            TreatmentPlanPriceRequest.RpMedicationInfo medicationInfo = new TreatmentPlanPriceRequest.RpMedicationInfo();
            if (ObjectUtil.equals(rpMedicationInfo.getRpType(), RpMatchTypeEnum.XD_PRESCRIPTION.getType())) {
                medicationInfo.setRpType(ProductTypeEnum.AGREEMENT_COMBINATION.getCode());
                medicationInfo.setRpCode(rpMedicationInfo.getRpCode());
                medicationInfo.setRpNum(NumberUtil.toBigDecimal(rpMedicationInfo.getRpNum()));
                medicationInfos.add(medicationInfo);
            } else if (ObjectUtil.equals(rpMedicationInfo.getRpType(), RpMatchTypeEnum.SINGLE_DRUG.getType()) || ObjectUtil.equals(rpMedicationInfo.getRpType(), RpMatchTypeEnum.HEALTH_PRODUCTS.getType())) {
                List<RpMatchResultResponse.RpMedicationInfo.IncludingSku> includingSkuList = rpMedicationInfo.getIncludingSkuList();
                RpMatchResultResponse.RpMedicationInfo.IncludingSku includingSku = includingSkuList.stream().findFirst().get();
                if (ObjectUtil.equals(rpMedicationInfo.getRpType(), RpMatchTypeEnum.SINGLE_DRUG.getType())) {
                    medicationInfo.setRpType(ProductTypeEnum.MEDICINE.getCode());
                } else {
                    medicationInfo.setRpType(ProductTypeEnum.HEALTH.getCode());
                }
                medicationInfo.setRpSkuId(includingSku.getSkuId());
                medicationInfo.setRpCode(includingSku.getSkuCode());
                medicationInfo.setRpNum(NumberUtil.toBigDecimal(includingSku.getSkuNum()));
                medicationInfos.add(medicationInfo);
            } else if (ObjectUtil.equals(rpMedicationInfo.getRpType(), RpMatchTypeEnum.PACKAGE.getType())) {
                List<RpMatchResultResponse.RpMedicationInfo.IncludingSku> includingSkuList = rpMedicationInfo.getIncludingSkuList();
                for (RpMatchResultResponse.RpMedicationInfo.IncludingSku includingSku : includingSkuList) {
                    TreatmentPlanPriceRequest.RpMedicationInfo info = new TreatmentPlanPriceRequest.RpMedicationInfo();
                    info.setRpType(includingSku.getProductType());
                    info.setRpCode(includingSku.getSkuCode());
                    info.setRpSkuId(includingSku.getSkuId());
                    info.setRpNum(NumberUtil.toBigDecimal(includingSku.getSkuNum()));
                    medicationInfos.add(info);
                }
            } else if (ObjectUtil.equals(rpMedicationInfo.getRpType(), RpMatchTypeEnum.RECOMMENDED_PRESCRIPTION.getType())) {
                TreatmentPlanPriceRequest.RpMedicationInfo info = new TreatmentPlanPriceRequest.RpMedicationInfo();
                info.setRpType(ProductTypeEnum.PRESCRIPTION_RECOMMEND.getCode());
                info.setRpCode(rpMedicationInfo.getRpCode());
                info.setRpNum(NumberUtil.toBigDecimal(rpMedicationInfo.getRpNum()));
                medicationInfos.add(info);
            }
        }
        request.setMedicationInfos(medicationInfos);
        request.setUcDoctorId(rpMatchResultResponse.getUcDoctorId());
        TreatmentPlanPriceResponse response = instanceServicePolicyService.queryTreatmentPlanPrice(request);
        if (ObjectUtil.isNotNull(response)) {
            rpMatchResultResponse.setDrugFee(response.getDrugFee());
            rpMatchResultResponse.setServicePackageCode(response.getServicePackageCode());
            rpMatchResultResponse.setCourseDiseaseServiceFee(response.getCourseDiseaseServiceFee());
            rpMatchResultResponse.setPolicyFee(response.getPolicyFee());
            rpMatchResultResponse.setPolicyPreferentialFee(response.getPolicyPreferentialFee());
        }
    }

    private void setTreatmentPlanFee(UnitePrescriptionDetailVO prescriptionDetailVO) {
        PrescriptionInstanceServicePolicyEntity prescriptionInstanceServicePolicyEntity = prescriptionInstanceServicePolicyService.queryByInstanceSn(prescriptionDetailVO.getSerialNumber());
        if (ObjectUtil.isNotNull(prescriptionInstanceServicePolicyEntity)) {
            //治疗方案 - 新药费、政策费用、服务取整、医生自设、政策优惠
            prescriptionDetailVO.setMedicineFee(BigDecimalUtil.F2Y(prescriptionInstanceServicePolicyEntity.getMedicineFee()).setScale(2, RoundingMode.HALF_UP));
            prescriptionDetailVO.setPolicyFee(BigDecimalUtil.F2Y(prescriptionInstanceServicePolicyEntity.getPolicyFee()).setScale(2, RoundingMode.HALF_UP));
            prescriptionDetailVO.setServiceRoundOffFee(BigDecimalUtil.F2Y(prescriptionInstanceServicePolicyEntity.getServiceRoundOffFee()).setScale(2, RoundingMode.HALF_UP));
            prescriptionDetailVO.setDoctorSelfSetFee(BigDecimalUtil.F2Y(prescriptionInstanceServicePolicyEntity.getDoctorSelfSetFee()).setScale(2, RoundingMode.HALF_UP));
            prescriptionDetailVO.setPolicyPreferentialFee(prescriptionDetailVO.getServiceRoundOffFee().setScale(2, RoundingMode.HALF_UP));
            //治疗方案 - 诊后病程服务费(优惠前): policyFee + serviceRoundOffFee + doctorSelfSetFee
            prescriptionDetailVO.setPostServiceFee(BigDecimalUtil.F2Y(prescriptionInstanceServicePolicyEntity.getServicePackageFee()).setScale(2, RoundingMode.HALF_UP));
            //治疗方案 - 诊后病程服务费(优惠后): policyFee + serviceRoundOffFee + doctorSelfSetFee - policyPreferentialFee
            prescriptionDetailVO.setPreferentialPostServiceFee(BigDecimalUtil.F2Y(NumberUtil.add(prescriptionInstanceServicePolicyEntity.getPolicyFee(), prescriptionInstanceServicePolicyEntity.getDoctorSelfSetFee())));
            List<PackageServiceEquityInfoVO> packageServiceEquityInfoVOS = Optional.ofNullable(prescriptionInstanceServicePolicyEntity.getServicePackageDetail())
                    .map(servicePackageDetail -> BeanUtil.copyToList(servicePackageDetail, PackageServiceEquityInfoVO.class))
                    .orElse(Lists.newArrayList())
                    .stream()
                    .sorted(Comparator.comparing(
                                    PackageServiceEquityInfoVO::getSortNumber,
                                    Comparator.nullsFirst(Comparator.naturalOrder()))  // 按照 sortNumber 排序，null 时按 getId 排序
                            .thenComparing(PackageServiceEquityInfoVO::getId)  // 当 sortNumber 为 null 时，按 getId 正序排序
                    ).collect(Collectors.toList());
            prescriptionDetailVO.setEquityInfoList(packageServiceEquityInfoVOS);
            //治疗方案合计费用: 问诊费 + 药费
            prescriptionDetailVO.setSummationAmount(NumberUtil.add(BigDecimalUtil.F2Y(prescriptionInstanceServicePolicyEntity.getTreatmentPlanFee()), prescriptionDetailVO.getCureServiceAmount()).setScale(2, RoundingMode.HALF_UP));
            //治疗方案总费用
            prescriptionDetailVO.setMedicineAmount(BigDecimalUtil.F2Y(prescriptionInstanceServicePolicyEntity.getTreatmentPlanFee()).setScale(2, RoundingMode.HALF_UP));
            prescriptionDetailVO.setTreatmentPlanFee(BigDecimalUtil.F2Y(prescriptionInstanceServicePolicyEntity.getTreatmentPlanFee()).setScale(2, RoundingMode.HALF_UP));
        } else {
            prescriptionDetailVO.setMedicineFee(prescriptionDetailVO.getMedicineAmount().setScale(2, RoundingMode.HALF_UP));
            prescriptionDetailVO.setPostServiceFee(BigDecimal.ZERO);
        }
    }

    @Override
    public List<PrescriptionEntity> vagueQueryPrescriptionByKeyStr(String searchKey) {
        if (StrUtil.isEmpty(searchKey)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<PrescriptionEntity> wrapper = Wrappers.<PrescriptionEntity>lambdaQuery()
                .like(PrescriptionEntity::getPrescriptionName, searchKey)
                .eq(PrescriptionEntity::getDelFlag, DelFlagEnum.NO.getValue());
        return this.list(wrapper);
    }

    @Override
    public PatientInfoAndRevisitInfo getPatientInfoAndRevisitInfo(String prescriptionSn) {
        PatientInfoAndRevisitInfo patientInfoAndRevisitInfo = new PatientInfoAndRevisitInfo();
        patientInfoAndRevisitInfo.setFollowUpDisplay(Boolean.TRUE);
        patientInfoAndRevisitInfo.setNotNeedReserve(Boolean.FALSE);
        if (StrUtil.isEmpty(prescriptionSn)) {
            return null;
        }
        // 复诊信息从用药建议中取（没有患者ID，不会有复诊信息）
        AmrRelationPrescription amrRelationPrescription = amrRelationPrescriptionService.getByInstanceSn(prescriptionSn);
        if (ObjectUtil.isEmpty(amrRelationPrescription)) {
            return null;
        }
        Long ucPatientId = amrRelationPrescription.getUcPatientId();
        PatientVO patientVO = patientFacadePlus.selectByUcUserId(ucPatientId);
        // 实名认证返回
        if (ObjectUtil.isNotEmpty(patientVO) && (ObjectUtil.equals(PatientStatusEnum.YES.getValue(), patientVO.getStatus()) || ObjectUtil.equals(PatientStatusEnum.YES.getValue(), patientVO.getInformationStatus()))) {
            patientInfoAndRevisitInfo.setPatientName(patientVO.getName());
            patientInfoAndRevisitInfo.setPatientGender(patientVO.getGender());
            patientInfoAndRevisitInfo.setPatientAge(patientVO.getAge());
        }
        AdvanceMedicalRecord advanceMedicalRecord = advanceMedicalRecordService.getById(amrRelationPrescription.getAdvanceMedicalRecordId());
        if (ObjectUtil.isEmpty(advanceMedicalRecord)) {
            return null;
        }
        Long ucDoctorId = advanceMedicalRecord.getUcDoctorId();
        DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(ucDoctorId);
        if (ObjectUtil.isNotEmpty(doctorVO)) {
            patientInfoAndRevisitInfo.setUcDoctorId(ucDoctorId);
            patientInfoAndRevisitInfo.setDoctorName(doctorVO.getName());
        }
        String prescriptionParam = advanceMedicalRecord.getPrescriptionParam();
        RecomParamVO recomParamVO = JSONUtil.toBean(prescriptionParam, RecomParamVO.class);
        AdvanceMedicalRecordDetailVO.RevisitInfoVO revisitInfoVO = BeanUtil.copyProperties(recomParamVO.getRevisitRemindInfo(), AdvanceMedicalRecordDetailVO.RevisitInfoVO.class);
        patientInfoAndRevisitInfo.setReserveDate(cn.hutool.core.date.DateUtil.toLocalDateTime(revisitInfoVO.getReserveDate()));
        patientInfoAndRevisitInfo.setRevisitType(revisitInfoVO.getRevisitType());
        patientInfoAndRevisitInfo.setReserveDateDetail(revisitInfoVO.getReserveDateDetail());
        patientInfoAndRevisitInfo.setNotNeedReserve(revisitInfoVO.getNotNeedReserve());
        String formattedDate = DateUtil.formatDate(revisitInfoVO.getReserveDate(), "yyyy-MM-dd");
        CureReserveDateVO cureReserveDateVO = cureFeignPlus.queryLimitAndDefaultDate(formattedDate);
        patientInfoAndRevisitInfo.setLimitCureDate(ObjectUtil.isNotEmpty(cureReserveDateVO) ? cn.hutool.core.date.DateUtil.toLocalDateTime(cureReserveDateVO.getLimitCureDate()) : null);
        // 判断是否是单健康辅助方
        if (CollectionUtil.isNotEmpty(recomParamVO.getHealthProducts()) && CollectionUtil.isEmpty(recomParamVO.getAgreementPres())
                && CollectionUtil.isEmpty(recomParamVO.getRecommendPres()) && CollectionUtil.isEmpty(recomParamVO.getWesternMedicines())) {
            patientInfoAndRevisitInfo.setFollowUpDisplay(Boolean.FALSE);
        }
        return patientInfoAndRevisitInfo;
    }


    @Override
    public com.drstrong.health.common.model.Result<UniteStatusVO> unitePrescriptionDetailCheck(String prescriptionSn, Integer source, Long ucUserId) {
        log.info("统一处方详情校验: {}---{}", prescriptionSn, source);
        UniteStatusVO uniteStatusVO = UniteStatusVO.builder()
                .code(0)
                .msg("成功")
                .unionPrescriptionInnerType(UnionPrescriptionInnerEnum.TREATMENT_PLAN.getCode())
                .build();
        try {
            //来源判断，特定来源才校验
            UcUserSourceEnum sourceEnum = UcUserSourceEnum.getByValue(source);
            if (sourceEnum == null) {
                log.warn("未知来源类型: {}", source);
                return com.drstrong.health.common.model.Result.success(uniteStatusVO);
            }
            switch (sourceEnum) {
                case WECHAT_BD_PAYMENT_DOCTOR_CODE:
                case BD_PAYMENT_LINK:
                    //查询预病历
                    BdAccompanyQueryRes bdAccompanyInfo = assistantFeignPlus.getBdAccompanyByPrescriptionSn(prescriptionSn);
                    if (Objects.nonNull(bdAccompanyInfo)) {
                        if (bdAccompanyInfo.getPatientUcUserId() != 0L && !ucUserId.equals(bdAccompanyInfo.getPatientUcUserId())) {
                            uniteStatusVO.setCode(BusinessExceptionEnum.NONE_TREATMENT_PLAN_PERMISSION.getCode());
                            uniteStatusVO.setMsg(BusinessExceptionEnum.NONE_TREATMENT_PLAN_PERMISSION.getValue());
                            return com.drstrong.health.common.model.Result.success(uniteStatusVO);
                        }
                    }

                    List<CartInfoRequest.BusinessInfo> businessInfos = new ArrayList<>();
                    //根据父处方获取全部子处方
                    List<PrescriptionInstanceRelation> childInstanceRelations = prescriptionInstanceRelationService.queryByParentInstanceSn(prescriptionSn);
                    if (CollectionUtil.isNotEmpty(childInstanceRelations)) {
                        businessInfos = childInstanceRelations.stream().map(c -> {
                            CartInfoRequest.BusinessInfo businessInfo = new CartInfoRequest.BusinessInfo();
                            businessInfo.setBusinessId(c.getInstanceId());
                            if (c.getInstanceBusinessType() == 1 && c.getInstanceType() == 2) {
                                //协定方
                                businessInfo.setBusinessType(CartProductTypeEnum.AGREEMENT_PRESCRIPTION.getCode());
                            } else {
                                //西药、中药、健康药品
                                businessInfo.setBusinessType(c.getInstanceType());
                            }
                            return businessInfo;
                        }).collect(toList());
                    }
                    List<CartInfoResponse> cartInfo = orderRemoteService.getCartInfo(CartInfoRequest.builder().userId(ucUserId).businessInfoList(businessInfos).build());
                    if (cartInfo.size() != (childInstanceRelations.size())) {
                        uniteStatusVO.setCode(BusinessExceptionEnum.MEDICATION_ADVICE_HAS_NOT_BEEN_APPROVED.getCode());
                        uniteStatusVO.setMsg("尚未添加至购物车\n请稍后再试");
                        return com.drstrong.health.common.model.Result.success(uniteStatusVO);
                    }
                    break;
                case PATIENT_MEDICATION_ADVICE_DETAIL_CODE:
                case PATIENT_MEDICATION_ADVICE_LINK:
                case PATIENT_MEDICATION_ADVICE_WEIXIN_SHARE:
                    uniteStatusVO.setUnionPrescriptionInnerType(UnionPrescriptionInnerEnum.MEDICATION_RECOMMENDATION.getCode());
                    // 查询父处方(判断是否审核完毕)
                    PrescriptionInstanceRelation parentInstanceRelation = prescriptionInstanceRelationService.queryByInstanceSn(prescriptionSn);
                    // 校验父处方状态，是否审核完毕
                    if (ObjectUtil.notEqual(PrescriptionConstant.YES_SEND_STATE, parentInstanceRelation.getSendState())) {
                        uniteStatusVO.setCode(BusinessExceptionEnum.MEDICATION_ADVICE_HAS_NOT_BEEN_APPROVED.getCode());
                        uniteStatusVO.setMsg(BusinessExceptionEnum.MEDICATION_ADVICE_HAS_NOT_BEEN_APPROVED.getValue());
                        return com.drstrong.health.common.model.Result.success(uniteStatusVO);
                    }
                    // 查询治疗方案
                    UnitePrescriptionDetailVO unitePrescriptionDetailVO = this.unitePrescriptionDetail(prescriptionSn, null, null);
                    if (ObjectUtil.isNotNull(unitePrescriptionDetailVO)) {
                        // 说明作废
                        if (ObjectUtil.equals(1, unitePrescriptionDetailVO.getInvalid())) {
                            uniteStatusVO.setCode(BusinessExceptionEnum.MEDICATION_ADVICE_HAS_BEEN_CANCELED.getCode());
                            uniteStatusVO.setMsg(BusinessExceptionEnum.MEDICATION_ADVICE_HAS_BEEN_CANCELED.getValue());
                            uniteStatusVO.setDefaultImageUrl(AdvanceMedicalRecordConstant.MEDICATION_ADVICE_HAS_BEEN_CANCELED_DEFAULT_IMAGE_URL);
                            return com.drstrong.health.common.model.Result.success(uniteStatusVO);
                        }
                        // 说明失效
                        if (ObjectUtil.equals(1, unitePrescriptionDetailVO.getExpireStatus())) {
                            uniteStatusVO.setCode(BusinessExceptionEnum.MEDICATION_ADVICE_HAS_BEEN_EFFECTIVENESS.getCode());
                            uniteStatusVO.setMsg(BusinessExceptionEnum.MEDICATION_ADVICE_HAS_BEEN_EFFECTIVENESS.getValue());
                            uniteStatusVO.setDefaultImageUrl(AdvanceMedicalRecordConstant.MEDICATION_ADVICE_HAS_BEEN_CANCELED_DEFAULT_IMAGE_URL);
                            return com.drstrong.health.common.model.Result.success(uniteStatusVO);
                        }
                        // 已被认领
                        if (ObjectUtil.equals(1, unitePrescriptionDetailVO.getAbnormalClaim())) {
                            uniteStatusVO.setCode(BusinessExceptionEnum.MEDICATION_ADVICE_HAS_BEEN_CLAIMED.getCode());
                            uniteStatusVO.setMsg(BusinessExceptionEnum.MEDICATION_ADVICE_HAS_BEEN_CLAIMED.getValue());
                            uniteStatusVO.setDefaultImageUrl(AdvanceMedicalRecordConstant.MEDICATION_ADVICE_HAS_BEEN_CLAIMED_DEFAULT_IMAGE_URL);
                            return com.drstrong.health.common.model.Result.success(uniteStatusVO);
                        }
                    }
                    break;
                default:
                    return com.drstrong.health.common.model.Result.success(uniteStatusVO);
            }
        } catch (Exception e) {
            log.error("统一处方详情校验异常: ", e);
            //不阻塞业务，返回成功
            return com.drstrong.health.common.model.Result.success(uniteStatusVO);
        }
        return com.drstrong.health.common.model.Result.success(uniteStatusVO);
    }

    private void buildTreatmentPlanExpireTime(List<TreatmentPlanInfoVO> treatmentPlanInfoVOList, Map<String, List<PrescriptionInstanceRelation>> instanceRelationMap) {
        if (CollUtil.isEmpty(treatmentPlanInfoVOList) || MapUtil.isEmpty(instanceRelationMap)) {
            return;
        }
        try {
            // 提取 instanceSn 列表
            List<String> serialNumbers = instanceRelationMap.values().stream()
                    .filter(CollUtil::isNotEmpty)
                    .map(list -> list.get(0).getInstanceSn())
                    .collect(Collectors.toList());

            if (CollUtil.isEmpty(serialNumbers)) {
                return;
            }
            Map<String, TreatmentPlanSimpleInfoBO> treatmentPlanInfoMap = drMedicationRecomMapper.getTreatmentPlanSimpleInfoBO(serialNumbers)
                    .stream()
                    .collect(Collectors.toMap(
                            TreatmentPlanSimpleInfoBO::getParentSn,
                            Function.identity(),
                            (v1, v2) -> v1
                    ));
            treatmentPlanInfoVOList.forEach(vo -> {
                TreatmentPlanSimpleInfoBO info = treatmentPlanInfoMap.get(vo.getSerialNumber());
                if (info != null) {
                    vo.setPatientName(info.getPatientName());
                    vo.setExpireAt(info.getExpireAt());
                }
            });
        } catch (Exception e) {
            log.error("获取购物车治疗方案过期时间异常", e);
        }
    }

    @Override
    public LastPatientInfoVo recommendLastPatientInfo(Long ucDoctorId, Long ucPatientId) {
        Assert.notNull(ucDoctorId, "医生ID不能为空");
        Assert.notNull(ucPatientId, "患者ID不能为空");
        // 1.查询医患最后一次的处方患者信息
        LastPatientInfoVo lastRecommendPatientInfoVo = medicationRecomDetailMapper.selectLatestRecomByDoctorAndPatient(ucDoctorId, ucPatientId);
        // 2.查询医患最后一次健康辅助方患者信息
        LastPatientInfoVo lastHealthPatientInfoVo = healthPrescriptionMapper.selectLatestPrescription(ucDoctorId, ucPatientId);
        // 3.获取最后一次患者信息
        if (Objects.isNull(lastRecommendPatientInfoVo) && Objects.isNull(lastHealthPatientInfoVo)) {
            return null;
        }
        if (Objects.isNull(lastRecommendPatientInfoVo)) {
            return lastHealthPatientInfoVo;
        }
        if (Objects.isNull(lastHealthPatientInfoVo)) {
            return lastRecommendPatientInfoVo;
        }
        return lastRecommendPatientInfoVo.getRecommendCreateTime().compareTo(lastHealthPatientInfoVo.getRecommendCreateTime()) > 0 ? lastRecommendPatientInfoVo : lastHealthPatientInfoVo;
    }

    @Override
    public UnitePrescriptionDetailVO unitePrescriptionServiceFee(String prescriptionSn) {
        UnitePrescriptionDetailVO prescriptionDetailVO = new UnitePrescriptionDetailVO();
        prescriptionDetailVO.setSerialNumber(prescriptionSn);
        // 查询服务费
        setTreatmentPlanFee(prescriptionDetailVO);
        return prescriptionDetailVO;
    }

    /**
     * 获取医生处方记录数量
     * @param doctorPrescriptionRecordReq
     * @return
     * @throws ParseException
     */
    @Override
    public DoctorPrescriptionRecordQuantityVO getDoctorPrescriptionRecordQuantity(DoctorPrescriptionRecordReq doctorPrescriptionRecordReq) throws ParseException {
        log.info("start invoke getDoctorCureRecordQuantity,doctorCureRecordReq:{}", JSONObject.toJSONString(doctorPrescriptionRecordReq));
        LocalDateTime startTime = null;
        LocalDateTime endTime = null;
        if (StrUtil.isNotEmpty(doctorPrescriptionRecordReq.getStartTime()) && StrUtil.isNotEmpty(doctorPrescriptionRecordReq.getEndTime())) {
            startTime = cn.hutool.core.date.DateUtil.beginOfDay(new SimpleDateFormat(DateUtils.YYYY_MM_DD).parse(doctorPrescriptionRecordReq.getStartTime())).toLocalDateTime();
            endTime = cn.hutool.core.date.DateUtil.endOfDay(new SimpleDateFormat(DateUtils.YYYY_MM_DD).parse(doctorPrescriptionRecordReq.getEndTime())).toLocalDateTime();
        }
        if (Objects.nonNull(doctorPrescriptionRecordReq.getDateType())) {
            org.apache.commons.lang3.tuple.Pair<LocalDateTime, LocalDateTime> dateTimeScopePair = DateTimeUtil.getDateTimeScope(doctorPrescriptionRecordReq.getDateType());
            startTime = dateTimeScopePair.getLeft();
            endTime = dateTimeScopePair.getRight();
        }
        Long ucDoctorId = UserUtil.getUserId();
        PrescriptionInstanceRelation westernInstanceRelation = prescriptionInstanceRelationService.getBaseMapper().selectOne(new LambdaQueryWrapper<PrescriptionInstanceRelation>()
                .eq(PrescriptionInstanceRelation::getUcDoctorId, ucDoctorId)
                .eq(PrescriptionInstanceRelation::getSendState, 1)
                .ne(PrescriptionInstanceRelation::getInstanceType, 3)
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue())
                .ne(PrescriptionInstanceRelation::getParentSn, CharSequenceUtil.EMPTY)
                .like(PrescriptionInstanceRelation::getParentSn, "L%")
                .ne(PrescriptionInstanceRelation::getInstanceId, -1L)
                .orderByAsc(PrescriptionInstanceRelation::getId)
                .last("limit 1"));
        if (Objects.isNull(westernInstanceRelation)) {
            westernInstanceRelation = new PrescriptionInstanceRelation();
            westernInstanceRelation.setInstanceId(Long.MAX_VALUE);
        }
        PrescriptionInstanceRelation healthInstanceRelation = prescriptionInstanceRelationService.getBaseMapper().selectOne(new LambdaQueryWrapper<PrescriptionInstanceRelation>()
                .eq(PrescriptionInstanceRelation::getUcDoctorId, ucDoctorId)
                .eq(PrescriptionInstanceRelation::getSendState, 1)
                .eq(PrescriptionInstanceRelation::getInstanceType, 3)
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue())
                .ne(PrescriptionInstanceRelation::getParentSn, CharSequenceUtil.EMPTY)
                .like(PrescriptionInstanceRelation::getParentSn, "L%")
                .ne(PrescriptionInstanceRelation::getInstanceId, -1L)
                .orderByAsc(PrescriptionInstanceRelation::getId)
                .last("limit 1"));
        if (Objects.isNull(healthInstanceRelation)) {
            healthInstanceRelation = new PrescriptionInstanceRelation();
            healthInstanceRelation.setInstanceId(Long.MAX_VALUE);
        }
        //1.获取已购买的处方数量
        Integer buyQuantity = prescriptionInstanceRelationService.getBaseMapper().selectCount(new LambdaQueryWrapper<PrescriptionInstanceRelation>()
                .eq(PrescriptionInstanceRelation::getUcDoctorId, ucDoctorId)
                .eq(PrescriptionInstanceRelation::getSendState, 1)
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(PrescriptionInstanceRelation::getInstanceId, -1L)
                .eq(PrescriptionInstanceRelation::getBuyState, 2)
                .between(PrescriptionInstanceRelation::getCreatedAt, startTime, endTime));
        buyQuantity += drMedicationRecomMapper.selectCount(new LambdaQueryWrapper<MedicationRecom>()
                .eq(MedicationRecom::getUcDoctorId, ucDoctorId)
                .lt(Objects.nonNull(westernInstanceRelation), MedicationRecom::getId, westernInstanceRelation.getInstanceId())
                .eq(MedicationRecom::getStatus, 1)
                .between(MedicationRecom::getCreatedAt, startTime, endTime));
        buyQuantity += healthPrescriptionMapper.selectCount(new LambdaQueryWrapper<DrHealthPrescription>()
                .eq(DrHealthPrescription::getUcDoctorId, ucDoctorId)
                .lt(Objects.nonNull(healthInstanceRelation), DrHealthPrescription::getId, healthInstanceRelation.getInstanceId())
                .eq(DrHealthPrescription::getStatus, 1)
                .between(DrHealthPrescription::getCreatedAt, startTime, endTime));
        //3.获取未购买的处方数量 created_at >= now() + 3 days && 未作废 && 未购买
        List<String> notBuySerialNumberList = drMedicationRecomMapper.selectList(new LambdaQueryWrapper<MedicationRecom>()
                .eq(MedicationRecom::getUcDoctorId, ucDoctorId)
                .ge(MedicationRecom::getCreatedAt, LocalDateTime.now().minusDays(3))
                .eq(MedicationRecom::getInvalid, 0)
                .ne(MedicationRecom::getStatus, 1)
                .between(MedicationRecom::getCreatedAt, startTime, endTime).select(MedicationRecom::getSerialNumber)).stream().map(MedicationRecom::getSerialNumber).collect(toList());
        notBuySerialNumberList.addAll(healthPrescriptionMapper.selectList(new LambdaQueryWrapper<DrHealthPrescription>()
                .eq(DrHealthPrescription::getUcDoctorId, ucDoctorId)
                .ge(DrHealthPrescription::getCreatedAt, LocalDateTime.now().minusDays(3))
                .eq(DrHealthPrescription::getInvalid, 0)
                .ne(DrHealthPrescription::getStatus, 1)
                .between(DrHealthPrescription::getCreatedAt, startTime, endTime).select(DrHealthPrescription::getSerialNumber)).stream().map(DrHealthPrescription::getSerialNumber).collect(toList()));
        Integer notBuyQuantity = 0;
        if (CollectionUtil.isNotEmpty(notBuySerialNumberList)) {
            notBuyQuantity += prescriptionInstanceRelationService.getBaseMapper().selectList(new LambdaQueryWrapper<PrescriptionInstanceRelation>()
                    .in(PrescriptionInstanceRelation::getInstanceSn, notBuySerialNumberList)
                    .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue())
                    .eq(PrescriptionInstanceRelation::getSendState, 1)
                    .groupBy(PrescriptionInstanceRelation::getParentSn)).size();
        }
        //4.获取已失效的处方数量 expire_at <= now() && 未购买
        List<String> alreadyExpireSerialNumberList = drMedicationRecomMapper.selectList(new LambdaQueryWrapper<MedicationRecom>()
                .eq(MedicationRecom::getUcDoctorId, ucDoctorId)
                .ge(Objects.nonNull(westernInstanceRelation), MedicationRecom::getId, westernInstanceRelation.getInstanceId())
                .le(MedicationRecom::getExpireAt, LocalDateTime.now())
                .ne(MedicationRecom::getStatus, 1)
                .between(MedicationRecom::getCreatedAt, startTime, endTime).select(MedicationRecom::getSerialNumber)).stream().map(MedicationRecom::getSerialNumber).collect(toList());
        alreadyExpireSerialNumberList.addAll(healthPrescriptionMapper.selectList(new LambdaQueryWrapper<DrHealthPrescription>()
                .eq(DrHealthPrescription::getUcDoctorId, ucDoctorId)
                .ge(Objects.nonNull(healthInstanceRelation), DrHealthPrescription::getId, healthInstanceRelation.getInstanceId())
                .le(DrHealthPrescription::getExpireAt, LocalDateTime.now())
                .ne(DrHealthPrescription::getStatus, 1)
                .between(DrHealthPrescription::getCreatedAt, startTime, endTime).select(DrHealthPrescription::getSerialNumber)).stream().map(DrHealthPrescription::getSerialNumber).collect(toList()));
        Integer alreadyExpireQuantity = 0;
        if (CollectionUtil.isNotEmpty(alreadyExpireSerialNumberList)) {
            alreadyExpireQuantity += prescriptionInstanceRelationService.getBaseMapper().selectList(new LambdaQueryWrapper<PrescriptionInstanceRelation>()
                    .in(PrescriptionInstanceRelation::getInstanceSn, alreadyExpireSerialNumberList)
                    .eq(PrescriptionInstanceRelation::getSendState, 1)
                    .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue())
                    .groupBy(PrescriptionInstanceRelation::getParentSn)).size();
        }
        alreadyExpireQuantity += drMedicationRecomMapper.selectCount(new LambdaQueryWrapper<MedicationRecom>()
                .eq(MedicationRecom::getUcDoctorId, ucDoctorId)
                .lt(Objects.nonNull(westernInstanceRelation), MedicationRecom::getId, westernInstanceRelation.getInstanceId())
                .ne(MedicationRecom::getStatus, 1)
                .le(MedicationRecom::getExpireAt, LocalDateTime.now())
                .between(MedicationRecom::getCreatedAt, startTime, endTime));
        alreadyExpireQuantity += healthPrescriptionMapper.selectCount(new LambdaQueryWrapper<DrHealthPrescription>()
                .eq(DrHealthPrescription::getUcDoctorId, ucDoctorId)
                .lt(Objects.nonNull(healthInstanceRelation), DrHealthPrescription::getId, healthInstanceRelation.getInstanceId())
                .ne(DrHealthPrescription::getStatus, 1)
                .le(DrHealthPrescription::getExpireAt, LocalDateTime.now())
                .between(DrHealthPrescription::getCreatedAt, startTime, endTime));

        //未失效且未购买但已作废
        List<String> alreadyInvalidSerialNumberList = drMedicationRecomMapper.selectList(new LambdaQueryWrapper<MedicationRecom>()
                .eq(MedicationRecom::getUcDoctorId, ucDoctorId)
                .ge(Objects.nonNull(westernInstanceRelation), MedicationRecom::getId, westernInstanceRelation.getInstanceId())
                .ge(MedicationRecom::getExpireAt, LocalDateTime.now())
                .eq(MedicationRecom::getInvalid, 1)
                .ne(MedicationRecom::getStatus, 1)
                .between(MedicationRecom::getCreatedAt, startTime, endTime).select(MedicationRecom::getSerialNumber)).stream().map(MedicationRecom::getSerialNumber).collect(toList());
        alreadyInvalidSerialNumberList.addAll(healthPrescriptionMapper.selectList(new LambdaQueryWrapper<DrHealthPrescription>()
                .eq(DrHealthPrescription::getUcDoctorId, ucDoctorId)
                .ge(Objects.nonNull(healthInstanceRelation), DrHealthPrescription::getId, healthInstanceRelation.getInstanceId())
                .ge(DrHealthPrescription::getExpireAt, LocalDateTime.now())
                .eq(DrHealthPrescription::getInvalid, 1)
                .ne(DrHealthPrescription::getStatus, 1)
                .between(DrHealthPrescription::getCreatedAt, startTime, endTime).select(DrHealthPrescription::getSerialNumber)).stream().map(DrHealthPrescription::getSerialNumber).collect(toList()));
        if (CollectionUtil.isNotEmpty(alreadyInvalidSerialNumberList)) {
            alreadyExpireQuantity += prescriptionInstanceRelationService.getBaseMapper().selectList(new LambdaQueryWrapper<PrescriptionInstanceRelation>()
                    .in(PrescriptionInstanceRelation::getInstanceSn, alreadyInvalidSerialNumberList)
                    .eq(PrescriptionInstanceRelation::getSendState, 1)
                    .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue())
                    .groupBy(PrescriptionInstanceRelation::getParentSn)).size();
        }

        //智能处方已购买
        List<PrescriptionInstanceRelation> hasBuyInstanceRelations = prescriptionInstanceRelationService.getBaseMapper().selectList(new LambdaQueryWrapper<PrescriptionInstanceRelation>()
                .eq(PrescriptionInstanceRelation::getUcDoctorId, ucDoctorId)
                .eq(PrescriptionInstanceRelation::getSendState, 1)
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(PrescriptionInstanceRelation::getInstanceId, -1L)
                .eq(PrescriptionInstanceRelation::getBuyState, 2)
                .between(PrescriptionInstanceRelation::getCreatedAt, startTime, endTime));
        Set<String> hasBuyInstanceRelationParentSns = hasBuyInstanceRelations.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(toSet());
        Map<String, Integer> hasBuyMap = recomUtil.queryUnionPrescriptionInnerTypeV2(hasBuyInstanceRelationParentSns);
        Integer smartBuyQuantity = hasBuyMap.entrySet().stream().filter(entry -> entry.getValue().equals(UnionPrescriptionInnerEnum.MEDICATION_RECOMMENDATION.getCode())).map(Map.Entry::getKey).collect(toSet()).size();

        Integer smartNoBuyQuantity = 0;
        if (CollUtil.isNotEmpty(notBuySerialNumberList)) {
            //智能处方未购买
            List<PrescriptionInstanceRelation> noBuyInstanceRelations = prescriptionInstanceRelationService.getBaseMapper().selectList(new LambdaQueryWrapper<PrescriptionInstanceRelation>()
                    .in(PrescriptionInstanceRelation::getInstanceSn, notBuySerialNumberList)
                    .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue())
                    .eq(PrescriptionInstanceRelation::getSendState, 1)
                    .groupBy(PrescriptionInstanceRelation::getParentSn));
            Set<String> noBuyInstanceRelationParentSns = noBuyInstanceRelations.stream().map(PrescriptionInstanceRelation::getParentSn).collect(toSet());
            Map<String, Integer> noBuyMap = recomUtil.queryUnionPrescriptionInnerTypeV2(noBuyInstanceRelationParentSns);
            smartNoBuyQuantity = noBuyMap.entrySet().stream().filter(entry -> entry.getValue().equals(UnionPrescriptionInnerEnum.MEDICATION_RECOMMENDATION.getCode())).map(Map.Entry::getKey).collect(toSet()).size();
        }

        //智能处方已失效
        //已失效子处方合并
        List<String> invalidSerialNumberList = new ArrayList<>();
        invalidSerialNumberList.addAll(alreadyInvalidSerialNumberList);
        invalidSerialNumberList.addAll(alreadyExpireSerialNumberList);
        Integer smartInvalidQuantity = 0;
        if (CollUtil.isNotEmpty(invalidSerialNumberList)) {
            List<PrescriptionInstanceRelation> invalidInstanceRelations = prescriptionInstanceRelationService.getBaseMapper().selectList(new LambdaQueryWrapper<PrescriptionInstanceRelation>()
                    .in(PrescriptionInstanceRelation::getInstanceSn, invalidSerialNumberList)
                    .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue())
                    .eq(PrescriptionInstanceRelation::getSendState, 1)
                    .groupBy(PrescriptionInstanceRelation::getParentSn));
            Set<String> invalidInstanceRelationParentSns = invalidInstanceRelations.stream().map(PrescriptionInstanceRelation::getParentSn).collect(toSet());
            Map<String, Integer> invalidMap = recomUtil.queryUnionPrescriptionInnerTypeV2(invalidInstanceRelationParentSns);
            smartInvalidQuantity = invalidMap.entrySet().stream().filter(entry -> entry.getValue().equals(UnionPrescriptionInnerEnum.MEDICATION_RECOMMENDATION.getCode())).map(Map.Entry::getKey).collect(toSet()).size();
        }


        //根据处方笺编号获取父处方后判断过滤智能处方计算数量  需要兼容老版本
        if (Objects.nonNull(doctorPrescriptionRecordReq.getPrescriptionType()) && doctorPrescriptionRecordReq.getPrescriptionType() == 1) {
            //智能处方
            return buildResultVO(
                    smartBuyQuantity + smartNoBuyQuantity + smartInvalidQuantity,
                    smartBuyQuantity, smartNoBuyQuantity, smartInvalidQuantity
            );

        } else if (Objects.nonNull(doctorPrescriptionRecordReq.getPrescriptionType()) && doctorPrescriptionRecordReq.getPrescriptionType() == 2) {
            //其他处方=全部处方-智能处方
            Integer otherBuyQuantity = buyQuantity - smartBuyQuantity;
            Integer otherNoBuyQuantity = notBuyQuantity - smartNoBuyQuantity;
            Integer otherInvalidQuantity = alreadyExpireQuantity - smartInvalidQuantity;
            return buildResultVO(
                    otherBuyQuantity + otherNoBuyQuantity + otherInvalidQuantity,
                    otherBuyQuantity, otherNoBuyQuantity, otherInvalidQuantity
            );
        }
        //全部处方
        //5.获取已作废的处方数量 invalid == 1
        return buildResultVO(
                buyQuantity + notBuyQuantity + alreadyExpireQuantity,
                buyQuantity, notBuyQuantity, alreadyExpireQuantity
        );
    }

    private DoctorPrescriptionRecordQuantityVO buildResultVO(int all, int bought, int notBought, int expired) {
        List<DoctorPrescriptionRecordQuantityVO.PrescriptionRecordQuantityDetailVO> list = Arrays.asList(
                buildDetailVO(0, "全部", all),
                buildDetailVO(1, "已购买", bought),
                buildDetailVO(3, "未购买", notBought),
                buildDetailVO(4, "已失效", expired)
        );
        return DoctorPrescriptionRecordQuantityVO.builder().prescriptionRecordQuantityDetailVOList(list).build();
    }

    private DoctorPrescriptionRecordQuantityVO.PrescriptionRecordQuantityDetailVO buildDetailVO(int status, String statusStr, int quantity) {
        return DoctorPrescriptionRecordQuantityVO.PrescriptionRecordQuantityDetailVO.builder()
                .status(status).statusStr(statusStr).quantity(quantity).build();
    }

    /**
     * 条件分页获取医生开方记录信息(治疗方案 or 子处方)
     *
     * @param doctorPrescriptionRecordReq
     * @return
     * @throws ParseException
     */
    @Override
    public PageResult<DoctorPrescriptionRecordInfoVO> pageQueryDoctorPrescriptionRecord(DoctorPrescriptionRecordReq doctorPrescriptionRecordReq) throws ParseException {
        log.info("start invoke pageQueryDoctorPrescriptionRecord,doctorCureRecordReq:{}", JSONObject.toJSONString(doctorPrescriptionRecordReq));
        LocalDateTime startTime = null;
        LocalDateTime endTime = null;
        Integer status = doctorPrescriptionRecordReq.getStatus();
        if (StrUtil.isNotEmpty(doctorPrescriptionRecordReq.getStartTime()) && StrUtil.isNotEmpty(doctorPrescriptionRecordReq.getEndTime())) {
            startTime = cn.hutool.core.date.DateUtil.beginOfDay(new SimpleDateFormat(DateUtils.YYYY_MM_DD).parse(doctorPrescriptionRecordReq.getStartTime())).toLocalDateTime();
            endTime = cn.hutool.core.date.DateUtil.endOfDay(new SimpleDateFormat(DateUtils.YYYY_MM_DD).parse(doctorPrescriptionRecordReq.getEndTime())).toLocalDateTime();
        }
        if (Objects.nonNull(doctorPrescriptionRecordReq.getDateType())) {
            org.apache.commons.lang3.tuple.Pair<LocalDateTime, LocalDateTime> dateTimeScopePair = DateTimeUtil.getDateTimeScope(doctorPrescriptionRecordReq.getDateType());
            startTime = dateTimeScopePair.getLeft();
            endTime = dateTimeScopePair.getRight();
        }
        Long ucDoctorId = UserUtil.getUserId();

        // 处理就诊人 搜索
        List<Long> patientProfileIds = recomUtil.getSearchPatientProfileIds(doctorPrescriptionRecordReq.getPatientProfileSearchKey(), ucDoctorId, null);
        if (StrUtil.isNotEmpty(doctorPrescriptionRecordReq.getPatientProfileSearchKey()) && CollectionUtil.isEmpty(patientProfileIds)) {
            // 搜索不到就诊人  直接返回
            return new PageResult<>(Lists.newArrayList(), 0, doctorPrescriptionRecordReq.getPageNo(), doctorPrescriptionRecordReq.getPageSize());
        }

        PrescriptionInstanceRelation westernInstanceRelation = prescriptionInstanceRelationService.getBaseMapper().selectOne(new LambdaQueryWrapper<PrescriptionInstanceRelation>()
                .eq(PrescriptionInstanceRelation::getUcDoctorId, ucDoctorId)
                .in(PrescriptionInstanceRelation::getInstanceType, Lists.newArrayList(PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue(), PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue()))
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(PrescriptionInstanceRelation::getSendState, 1)
                //.ne(PrescriptionInstanceRelation::getParentSn, CharSequenceUtil.EMPTY)
                .like(PrescriptionInstanceRelation::getParentSn, "L%")
                .in(CollectionUtils.isNotEmpty(patientProfileIds), PrescriptionInstanceRelation::getPatientProfileId, patientProfileIds)
                .ne(PrescriptionInstanceRelation::getParentSn, CharSequenceUtil.EMPTY)
                .ne(PrescriptionInstanceRelation::getInstanceId, -1L)
                .orderByAsc(PrescriptionInstanceRelation::getId)
                .last("limit 1"));
        if (Objects.isNull(westernInstanceRelation)) {
            westernInstanceRelation = new PrescriptionInstanceRelation();
            westernInstanceRelation.setInstanceId(Long.MAX_VALUE);
        }
        PrescriptionInstanceRelation healthInstanceRelation = prescriptionInstanceRelationService.getBaseMapper().selectOne(new LambdaQueryWrapper<PrescriptionInstanceRelation>()
                .eq(PrescriptionInstanceRelation::getUcDoctorId, ucDoctorId)
                .eq(PrescriptionInstanceRelation::getInstanceType, PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())
                .in(CollectionUtils.isNotEmpty(patientProfileIds), PrescriptionInstanceRelation::getPatientProfileId, patientProfileIds)
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(PrescriptionInstanceRelation::getSendState, 1)
                //.ne(PrescriptionInstanceRelation::getParentSn, CharSequenceUtil.EMPTY)
                .like(PrescriptionInstanceRelation::getParentSn, "L%")
                .ne(PrescriptionInstanceRelation::getInstanceId, -1L)
                .orderByAsc(PrescriptionInstanceRelation::getId)
                .last(" limit 1"));
        if (Objects.isNull(healthInstanceRelation)) {
            healthInstanceRelation = new PrescriptionInstanceRelation();
            healthInstanceRelation.setInstanceId(Long.MAX_VALUE);
        }
        //全部处方
        List<MedicationRecom> medicationRecomList = drMedicationRecomMapper.queryDoctorPrescriptionRecord(ucDoctorId, doctorPrescriptionRecordReq.getSearchKey(), startTime, endTime, patientProfileIds);
        Map<String, MedicationRecom> medicationRecomMap = medicationRecomList.stream().collect(toMap(MedicationRecom::getSerialNumber, dto -> dto, (v1, v2) -> v1));
        List<DrHealthPrescription> healthPrescriptionList = healthPrescriptionMapper.queryDoctorPrescriptionRecord(ucDoctorId, doctorPrescriptionRecordReq.getSearchKey(), startTime, endTime, patientProfileIds);
        Map<String, DrHealthPrescription> healthPrescriptionMap = healthPrescriptionList.stream().collect(toMap(DrHealthPrescription::getSerialNumber, dto -> dto, (v1, v2) -> v1));
        PrescriptionInstanceRelation finalWesternInstanceRelation = westernInstanceRelation;
        List<String> instanceSnList = medicationRecomList.stream().filter(s -> s.getId() >= finalWesternInstanceRelation.getInstanceId()).map(MedicationRecom::getSerialNumber).collect(toList());
        List<DoctorPrescriptionRecordInfoVO> doctorPrescriptionRecordInfoVOList = medicationRecomList.stream().filter(s -> s.getId() < finalWesternInstanceRelation.getInstanceId()).map(s -> {
            //状态过滤 0-全部,1-已购买,2-已售后,3-未购买,4-已失效,5-已作废
            Integer recomStatus = 0;
            if (s.getInvalid() == 1) {
                recomStatus = 5;
            } else if (s.getStatus() == 1 && s.getRefundStatus() == 0) {
                recomStatus = 1;
            } else if (s.getRefundStatus() > 0) {
                recomStatus = 2;
            } else if (s.getExpireAt().getTime() < System.currentTimeMillis()) {
                recomStatus = 4;
            } else {
                recomStatus = 3;
            }
            return DoctorPrescriptionRecordInfoVO.builder()
                    .status(recomStatus)
                    .serialNumber(s.getSerialNumber())
                    .unitedPrescriptionFlag(Boolean.FALSE)
                    .createTime(cn.hutool.core.date.DateUtil.toLocalDateTime(s.getCreatedAt()))
                    .patientId(s.getPatientId())
                    .patientUcId(s.getUcPatientId())
                    .ucPatientId(s.getUcPatientId())
                    .patientProfileId(s.getPatientProfileId())
                    .build();
        }).collect(toList());
        PrescriptionInstanceRelation finalHealthInstanceRelation = healthInstanceRelation;
        instanceSnList.addAll(healthPrescriptionList.stream().filter(s -> s.getId() >= finalHealthInstanceRelation.getInstanceId()).map(DrHealthPrescription::getSerialNumber).collect(toList()));
        doctorPrescriptionRecordInfoVOList.addAll(healthPrescriptionList.stream().filter(s -> s.getId() < finalHealthInstanceRelation.getInstanceId()).map(s -> {
            //状态过滤
            Integer recomStatus = 0;
            if (s.getInvalid() == 1) {
                recomStatus = 5;
            } else if (s.getStatus() == 1) {
                recomStatus = 1;
            } else if (s.getExpireAt().getTime() < System.currentTimeMillis()) {
                recomStatus = 4;
            } else {
                recomStatus = 3;
            }
            return DoctorPrescriptionRecordInfoVO.builder()
                    .ucPatientId(s.getUcPatientId())
                    .patientProfileId(s.getPatientProfileId())
                    .status(recomStatus)
                    .serialNumber(s.getSerialNumber())
                    .unitedPrescriptionFlag(Boolean.FALSE)
                    .createTime(cn.hutool.core.date.DateUtil.toLocalDateTime(s.getCreatedAt()))
                    .healthPrescriptionFlag(Boolean.TRUE)
                    .patientId(s.getPatientId())
                    .patientUcId(s.getUcPatientId())
                    .ucPatientId(s.getUcPatientId())
                    .patientProfileId(s.getPatientProfileId())
                    .build();
        }).collect(toList()));
        if(CollectionUtil.isNotEmpty(instanceSnList)) {
            Map<String, List<PrescriptionInstanceRelation>> parentInstanceRelationMap = prescriptionInstanceRelationService.getBaseMapper().selectList(new LambdaQueryWrapper<PrescriptionInstanceRelation>()
                    .in(PrescriptionInstanceRelation::getInstanceSn, instanceSnList)
                    .eq(PrescriptionInstanceRelation::getSendState, 1)
                    .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue())).stream().collect(groupingBy(PrescriptionInstanceRelation::getParentSn));
            AtomicReference<Date> expireAt = new AtomicReference<>();
            AtomicReference<Integer> invalid = new AtomicReference<>();
            List<DoctorPrescriptionRecordInfoVO> finalDoctorPrescriptionRecordInfoVOList = doctorPrescriptionRecordInfoVOList;
            parentInstanceRelationMap.forEach((k, v) -> {
                PrescriptionInstanceRelation prescriptionInstanceRelation = v.iterator().next();
                if (Objects.equals(prescriptionInstanceRelation.getInstanceType(), PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())) {
                    DrHealthPrescription healthPrescription = healthPrescriptionMap.get(prescriptionInstanceRelation.getInstanceSn());
                    expireAt.set(healthPrescription.getExpireAt());
                    invalid.set(healthPrescription.getInvalid());
                } else {
                    MedicationRecom medicationRecom = medicationRecomMap.get(prescriptionInstanceRelation.getInstanceSn());
                    expireAt.set(medicationRecom.getExpireAt());
                    invalid.set(medicationRecom.getInvalid());
                }
                Integer recomStatus = 0;
                if (invalid.get() == 1) {
                    recomStatus = 5;
                } else if (Objects.equals(prescriptionInstanceRelation.getBuyState(), InstanceBuyStateEnum.ALL_PURCHASE.getValue()) && prescriptionInstanceRelation.getPostsaleState() == 0) {
                    recomStatus = 1;
                } else if (prescriptionInstanceRelation.getPostsaleState() > 0) {
                    recomStatus = 2;
                } else if (expireAt.get().getTime() < System.currentTimeMillis()) {
                    recomStatus = 4;
                } else {
                    recomStatus = 3;
                }
                finalDoctorPrescriptionRecordInfoVOList.add(DoctorPrescriptionRecordInfoVO.builder()
                        .status(recomStatus)
                        .serialNumber(prescriptionInstanceRelation.getParentSn())
                        .unitedPrescriptionFlag(Boolean.TRUE)
                        .createTime(prescriptionInstanceRelation.getCreatedAt())
                        .patientId(prescriptionInstanceRelation.getPatientId())
                        .patientUcId(prescriptionInstanceRelation.getUcPatientId())
                        .ucPatientId(prescriptionInstanceRelation.getUcPatientId())
                        .patientProfileId(prescriptionInstanceRelation.getPatientProfileId())
                        .build());
            });
        }
        if (CollectionUtil.isEmpty(doctorPrescriptionRecordInfoVOList)) {
            log.info("未获取到处方信息，ucDoctorId:{},入参为：{}", ucDoctorId, JSONObject.toJSONString(doctorPrescriptionRecordReq));
            return new PageResult<>(Lists.newArrayList(), doctorPrescriptionRecordInfoVOList.size(), doctorPrescriptionRecordReq.getPageNo(), doctorPrescriptionRecordReq.getPageSize());
        }
        //排序
        doctorPrescriptionRecordInfoVOList = Objects.equals(status, 0) ? doctorPrescriptionRecordInfoVOList.stream().sorted(Comparator.comparing(DoctorPrescriptionRecordInfoVO::getCreateTime).reversed()).collect(toList()) :
                doctorPrescriptionRecordInfoVOList.stream().filter(s -> {
                    if (Objects.equals(status, 1)) {
                        return s.getStatus() == 1 || s.getStatus() == 2;
                    } else if (Objects.equals(status, 3)) {
                        return s.getStatus() == 3;
                    } else {
                        return s.getStatus() == 4 || s.getStatus() == 5;
                    }
                }).sorted(Comparator.comparing(DoctorPrescriptionRecordInfoVO::getCreateTime).reversed()).collect(toList());
        //智能处方过滤
        Set<String> allParentSns = doctorPrescriptionRecordInfoVOList.stream().map(DoctorPrescriptionRecordInfoVO::getSerialNumber).collect(toSet());
        log.info("智能处方过滤入参:{}", JSONObject.toJSONString(allParentSns));
        List<AmrRelationAndAdvanceRecordVO> amrRelationAndAdvanceRecordVOS = recomUtil.queryAmrRelationAndAdvanceRecordVOList(allParentSns);
        amrRelationAndAdvanceRecordVOS = amrRelationAndAdvanceRecordVOS.stream()
                .filter(a -> Objects.nonNull(a.getMedicalRecordtype()) && ObjectUtil.equal(AdvanceMedicalRecordTypeEnum.MEDICATION_RECOMMENDATION.getValue(), a.getMedicalRecordtype()))
                .collect(toList());
        List<String> recommendationParentSns = amrRelationAndAdvanceRecordVOS.stream().map(AmrRelationAndAdvanceRecordVO::getPrescriptionSn).collect(toList());
        doctorPrescriptionRecordInfoVOList.forEach(d -> {
            if (recommendationParentSns.contains(d.getSerialNumber())) {
                d.setSmartPrescriptionFlag(Boolean.TRUE);
            }
        });

        if (Objects.nonNull(doctorPrescriptionRecordReq.getPrescriptionType()) && Objects.equals(doctorPrescriptionRecordReq.getPrescriptionType(), 1)) {
            //智能处方
            doctorPrescriptionRecordInfoVOList = doctorPrescriptionRecordInfoVOList.stream().filter(s -> recommendationParentSns.contains(s.getSerialNumber())).collect(toList());

        } else if (Objects.nonNull(doctorPrescriptionRecordReq.getPrescriptionType()) && Objects.equals(doctorPrescriptionRecordReq.getPrescriptionType(), 2)) {
            //其他处方
            doctorPrescriptionRecordInfoVOList = doctorPrescriptionRecordInfoVOList.stream().filter(s -> !recommendationParentSns.contains(s.getSerialNumber())).collect(toList());

        }
        //全部处方

        //内存分页
        int start = (doctorPrescriptionRecordReq.getPageNo() - 1) * doctorPrescriptionRecordReq.getPageSize() > doctorPrescriptionRecordInfoVOList.size() ? doctorPrescriptionRecordInfoVOList.size() : (doctorPrescriptionRecordReq.getPageNo() - 1) * doctorPrescriptionRecordReq.getPageSize();
        int end = doctorPrescriptionRecordReq.getPageNo() * doctorPrescriptionRecordReq.getPageSize() > doctorPrescriptionRecordInfoVOList.size() ? doctorPrescriptionRecordInfoVOList.size() : doctorPrescriptionRecordReq.getPageNo() * doctorPrescriptionRecordReq.getPageSize();
        List<DoctorPrescriptionRecordInfoVO> result = doctorPrescriptionRecordInfoVOList.subList(start, end);
        if (CollectionUtil.isEmpty(result)) {
            return new PageResult<>(Lists.newArrayList(), doctorPrescriptionRecordInfoVOList.size(), doctorPrescriptionRecordReq.getPageNo(), doctorPrescriptionRecordReq.getPageSize());
        }
        log.info("invoke pageQueryDoctorPrescriptionRecord, patientProfileIds ={}, result:{}", patientProfileIds, JSONObject.toJSONString(result));
        //信息组装
        Map<Long, PatientVO> patientVOMap = patientFacadePlus.selectByPatientIds(result.stream().filter(s -> Objects.nonNull(s.getPatientUcId()) && s.getPatientUcId() > 0).map(DoctorPrescriptionRecordInfoVO::getPatientId).distinct().collect(toList())).stream().collect(toMap(PatientVO::getUcUserId, Function.identity()));
        Map<Boolean, List<DoctorPrescriptionRecordInfoVO>> unitePrescriptionResultMap = result.stream().collect(groupingBy(DoctorPrescriptionRecordInfoVO::getUnitedPrescriptionFlag));
        List<String> uniteSerialNumberList = unitePrescriptionResultMap.getOrDefault(Boolean.TRUE, Lists.newArrayList()).stream().map(DoctorPrescriptionRecordInfoVO::getSerialNumber).collect(toList());
        Map<String, PrescriptionInstanceServicePolicyEntity> servicePolicyEntityMap = Maps.newHashMap();
        Map<String, List<PrescriptionInstanceRelation>> uniteRelationMap = Maps.newHashMap();
        Map<String, List<PrescriptionInstanceMedicationPolicy>> medicationPolicyMap = Maps.newHashMap();

        List<Long> noHealthPrescriptionId = Lists.newArrayList();
        List<Long> healthPrescriptionId = Lists.newArrayList();
        if (CollectionUtil.isNotEmpty(uniteSerialNumberList)) {
            servicePolicyEntityMap.putAll(prescriptionInstanceServicePolicyService.getByInstanceSnList(uniteSerialNumberList).stream().collect(toMap(PrescriptionInstanceServicePolicyEntity::getInstanceSn, Function.identity())));
            List<PrescriptionInstanceRelation> prescriptionInstanceRelations = prescriptionInstanceRelationService.queryPrescriptionByParentSn(uniteSerialNumberList);
            noHealthPrescriptionId.addAll(prescriptionInstanceRelations.stream().filter(s -> !s.getInstanceType().equals(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())).map(PrescriptionInstanceRelation::getInstanceId).collect(toList()));
            healthPrescriptionId.addAll(prescriptionInstanceRelations.stream().filter(s -> s.getInstanceType().equals(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())).map(PrescriptionInstanceRelation::getInstanceId).collect(toList()));
            uniteRelationMap.putAll(prescriptionInstanceRelations.stream().collect(groupingBy(PrescriptionInstanceRelation::getParentSn)));
            medicationPolicyMap.putAll(prescriptionInstanceMedicationPolicyService.getPolicyListByInstanceSnList(prescriptionInstanceRelations.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(toSet())).stream().collect(groupingBy(PrescriptionInstanceMedicationPolicy::getInstanceSn)));
        }
        Map<Boolean, List<DoctorPrescriptionRecordInfoVO>> singlePrescriptionResultMap = unitePrescriptionResultMap.getOrDefault(Boolean.FALSE, Lists.newArrayList()).stream().collect(groupingBy(DoctorPrescriptionRecordInfoVO::getHealthPrescriptionFlag));
        Map<Long, List<MedicationRecomDetail>> medicationRecomDetailMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(singlePrescriptionResultMap)) {
            List<MedicationRecom> singleMedicationRecomList = drMedicationRecomService.getBySerialNumbers(singlePrescriptionResultMap.getOrDefault(Boolean.FALSE, Lists.newArrayList()).stream().map(DoctorPrescriptionRecordInfoVO::getSerialNumber).collect(toSet()));
            if (CollectionUtil.isNotEmpty(singleMedicationRecomList)) {
                noHealthPrescriptionId.addAll(singleMedicationRecomList.stream().map(MedicationRecom::getId).collect(toList()));
            }
            List<DrHealthPrescription> singelHealthPrescriptionList = healthPrescriptionService.getBySerialNumbers(singlePrescriptionResultMap.getOrDefault(Boolean.TRUE, Lists.newArrayList()).stream().map(DoctorPrescriptionRecordInfoVO::getSerialNumber).collect(toSet()));
            if (CollectionUtil.isNotEmpty(singelHealthPrescriptionList)) {
                healthPrescriptionId.addAll(singelHealthPrescriptionList.stream().map(DrHealthPrescription::getId).collect(toList()));
            }
        }
        Map<Long, List<DrHealthPrescriptionDetail>> healthDetailMap = Maps.newHashMap();
        Map<Long, List<OrderStatusVO>> noHealthOrderStatusVOMap = Maps.newHashMap();
        Map<Long, List<OrderStatusVO>> healthOrderStatusVOMap = Maps.newHashMap();
        if (CollectionUtil.isNotEmpty(noHealthPrescriptionId)) {
            List<OrderStatusVO> orderStatusVOS = orderRemoteService.getOrderInfoByRecomId(Sets.newHashSet(noHealthPrescriptionId), PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue());
            noHealthOrderStatusVOMap.putAll(Optional.ofNullable(orderStatusVOS).orElse(Lists.newArrayList()).stream().collect(groupingBy(OrderStatusVO::getRecomId)));
            medicationRecomDetailMap.putAll(drMedicationRecomDetailService.getSpuNamesByPresIdAndType(noHealthPrescriptionId, com.drstrong.health.common.constant.PrescriptionConstant.PRES_ONLINE).stream().collect(Collectors.groupingBy(MedicationRecomDetail::getRecommendId)));
        }
        if (CollectionUtil.isNotEmpty(healthPrescriptionId)) {
            List<OrderStatusVO> orderStatusVOS = orderRemoteService.getOrderInfoByRecomId(Sets.newHashSet(healthPrescriptionId), PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue());
            healthOrderStatusVOMap.putAll(Optional.ofNullable(orderStatusVOS).orElse(Lists.newArrayList()).stream().collect(groupingBy(OrderStatusVO::getRecomId)));
            healthDetailMap.putAll(drHealthPrescriptionDetailDao.getHealthDetails(Sets.newHashSet(healthPrescriptionId)));
        }
        for (DoctorPrescriptionRecordInfoVO doctorPrescriptionRecordInfoVO : result) {
            List<DoctorPrescriptionRecordInfoVO.MedicineDetailVO> medicineDetailVOList = Lists.newArrayList();
            List<Long> orderIdList = Lists.newArrayList();
            if (doctorPrescriptionRecordInfoVO.getUnitedPrescriptionFlag()) {
                PrescriptionInstanceServicePolicyEntity prescriptionInstanceServicePolicyEntity = servicePolicyEntityMap.get(doctorPrescriptionRecordInfoVO.getSerialNumber());
                doctorPrescriptionRecordInfoVO.setPrice(BigDecimalUtil.F2Y(Optional.ofNullable(prescriptionInstanceServicePolicyEntity).map(PrescriptionInstanceServicePolicyEntity::getTreatmentPlanFee).orElse(BigDecimal.ZERO)));
                List<PrescriptionInstanceRelation> prescriptionInstanceRelations = uniteRelationMap.get(doctorPrescriptionRecordInfoVO.getSerialNumber());
                for (PrescriptionInstanceRelation prescriptionInstanceRelation : prescriptionInstanceRelations) {
                    if (prescriptionInstanceRelation.getInstanceType().equals(PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())) {
                        List<OrderStatusVO> orderStatusVOList = healthOrderStatusVOMap.get(prescriptionInstanceRelation.getInstanceId());
                        if (CollUtil.isNotEmpty(orderStatusVOList)) {
                            orderIdList.addAll(orderStatusVOList.stream().map(OrderStatusVO::getOrderId).collect(toList()));
                        }
                    } else {
                        List<OrderStatusVO> orderStatusVOList = noHealthOrderStatusVOMap.get(prescriptionInstanceRelation.getInstanceId());
                        if (CollUtil.isNotEmpty(orderStatusVOList)) {
                            orderIdList.addAll(orderStatusVOList.stream().map(OrderStatusVO::getOrderId).collect(toList()));
                        }
                    }
                    medicineDetailVOList.addAll(medicationPolicyMap.getOrDefault(prescriptionInstanceRelation.getInstanceSn(), Lists.newArrayList()).stream().map(s -> {
                        return DoctorPrescriptionRecordInfoVO.MedicineDetailVO.builder()
                                .skuId(s.getSkuId())
                                .skuCode(s.getSkuCode())
                                .chineseSkuFlag(prescriptionInstanceRelation.getInstanceType().equals(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue()) && prescriptionInstanceRelation.getInstanceBusinessType() == 0)
                                .skuName(s.getSkuName())
                                .quantity(BigDecimal.valueOf(s.getSkuNum()))
                                .build();
                    }).collect(toList()));
                }
            } else {
                if (doctorPrescriptionRecordInfoVO.getHealthPrescriptionFlag()) {
                    DrHealthPrescription healthPrescription = healthPrescriptionMap.get(doctorPrescriptionRecordInfoVO.getSerialNumber());
                    medicineDetailVOList.addAll(healthDetailMap.get(healthPrescription.getId()).stream().map(s -> {
                        return DoctorPrescriptionRecordInfoVO.MedicineDetailVO.builder()
                                .skuId(s.getSkuId())
                                .skuName(s.getSkuName())
                                .quantity(BigDecimal.valueOf(s.getQuantity()))
                                .build();
                    }).collect(toList()));
                    doctorPrescriptionRecordInfoVO.setPrice(BigDecimalUtil.F2Y(healthPrescription.getTotalPrice().longValue()));
                    List<OrderStatusVO> orderStatusVOList = healthOrderStatusVOMap.get(healthPrescription.getId());
                    if (CollUtil.isNotEmpty(orderStatusVOList)) {
                        orderIdList.addAll(orderStatusVOList.stream().map(OrderStatusVO::getOrderId).collect(toList()));
                    }
                } else {
                    MedicationRecom medicationRecom = medicationRecomMap.get(doctorPrescriptionRecordInfoVO.getSerialNumber());
                    if (Objects.nonNull(medicationRecom.getPrescriptionAmount()) && medicationRecom.getPrescriptionAmount() != 0) {
                        doctorPrescriptionRecordInfoVO.setPrice(BigDecimalUtil.F2Y(medicationRecom.getPrescriptionAmount()));
                    } else {
                        doctorPrescriptionRecordInfoVO.setPrice(BigDecimalUtil.F2Y((long) medicationRecomDetailMap.get(medicationRecom.getId()).stream().mapToInt(MedicationRecomDetail::getSalePrice).sum()));
                    }
                    medicineDetailVOList.addAll(medicationRecomDetailMap.get(medicationRecom.getId()).stream().map(s -> {
                        return DoctorPrescriptionRecordInfoVO.MedicineDetailVO.builder()
                                .skuId(s.getSkuId())
                                .skuName(s.getName())
                                .chineseSkuFlag(medicationRecom.getRecomType() == 2)
                                .quantity(BigDecimal.valueOf(s.getQuantity()))
                                .build();
                    }).collect(toList()));
                    List<OrderStatusVO> orderStatusVOList = noHealthOrderStatusVOMap.get(medicationRecom.getId());
                    if (CollUtil.isNotEmpty(orderStatusVOList)) {
                        orderIdList.addAll(orderStatusVOList.stream().map(OrderStatusVO::getOrderId).collect(toList()));
                    }
                }
            }
            doctorPrescriptionRecordInfoVO.setOrderIdList(orderIdList);
            doctorPrescriptionRecordInfoVO.setMedicineDetailVOList(medicineDetailVOList);
            PatientVO patientVO = patientVOMap.get(doctorPrescriptionRecordInfoVO.getPatientUcId());
            if (Objects.nonNull(patientVO)) {
                doctorPrescriptionRecordInfoVO.setPatientName(StrUtil.isNotBlank(patientVO.getName()) ? patientVO.getName() : patientVO.getNickName());
                doctorPrescriptionRecordInfoVO.setPatientAge(patientVO.getAge());
                doctorPrescriptionRecordInfoVO.setPatientGender(patientVO.getGender());
                doctorPrescriptionRecordInfoVO.setPatientHeadUrl(patientVO.getHeadUrl());
            }
        }
        Map<String, AmrRelationAndAdvanceRecordVO> amrMap = amrRelationAndAdvanceRecordVOS.stream()
                .collect(Collectors.toMap(
                        AmrRelationAndAdvanceRecordVO::getPrescriptionSn,
                        Function.identity(),
                        (e1, e2) -> e1
                ));

        String version = StrUtil.isNotEmpty(RequestContextHolderUtil.getRequest().getHeader(HeaderConstant.HEADER_VERSION)) ? RequestContextHolderUtil.getRequest().getHeader(HeaderConstant.HEADER_VERSION) : "0.0.0";
        result.forEach(r -> {
            if (r.getSmartPrescriptionFlag() != null && r.getSmartPrescriptionFlag()) {
                AmrRelationAndAdvanceRecordVO vo = amrMap.get(r.getSerialNumber());
                if (vo != null) {
                    // 智能处方未认领状态更新
                    if (vo.getReceiveState() == 0 && r.getStatus() == 3) {
                        //版本兼容，小于5.2.1的还是展示3
                        if (!VersionUtil.compareVerName(version, smartPrescriptionNewVersion)) {
                            r.setStatus(6);
                        }
                    }

                    // 患者信息处理
                    if (vo.getInformationState() == 0) {
                        r.setPatientName(null);
                        r.setPatientAge(null);
                        r.setPatientGender(null);
                        r.setPatientHeadUrl(null);
                    }

                    // 分享信息处理
                    r.setShareType(vo.getShareType());
                    String description = ShareMedicationRecommendationTypeEnum.getDescriptionByCode(vo.getShareType());

                    if (ShareMedicationRecommendationTypeEnum.MESSAGE.getCode().equals(vo.getShareType())) {
                        r.setSharePhone(vo.getSharePhone());
                        r.setShareStr("最近分享：" + description + "（" + "手机号 " + vo.getSharePhone() + "）");
                    } else {
                        r.setShareStr(StrUtil.isEmpty(description) ? null : "最近分享：" + description);
                    }
                }
            }
        });

        // 处理就诊人  列表
        List<Long> ucPatientIds = result.stream().map(DoctorPrescriptionRecordInfoVO::getUcPatientId).distinct().collect(toList());
        List<PatientProfileCommonVO> profileCommonVOS = recomUtil.listPatientProfileCommonBatch(null, ucPatientIds);
        result.forEach(s -> {
            PatientProfileCommonVO commonVO = recomUtil.getPatientProfileCommonVO(s.getPatientUcId(), s.getPatientProfileId(), profileCommonVOS);
            PatientProfileCommonVO vo = BeanUtil.copyProperties(commonVO, PatientProfileCommonVO.class);
            s.setPatientProfileCommonVO(vo);
            if (s.getPatientName() == null) {
                // 信息未完善时候  不能展示患者姓名  需要特殊处理
                PatientProfileCommonVO patientProfileCommonVO = s.getPatientProfileCommonVO();
                if (patientProfileCommonVO != null) {
                    patientProfileCommonVO.setRemark(patientProfileCommonVO.getPatientProfileName());
                    patientProfileCommonVO.setPatientProfileName(null).setAge(null).setGender(null);
                }
            }
        });

        return new PageResult<>(result, doctorPrescriptionRecordInfoVOList.size(), doctorPrescriptionRecordReq.getPageNo(), doctorPrescriptionRecordReq.getPageSize());
    }
}

