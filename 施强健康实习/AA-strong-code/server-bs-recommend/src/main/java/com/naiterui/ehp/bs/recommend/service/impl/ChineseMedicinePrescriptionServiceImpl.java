package com.naiterui.ehp.bs.recommend.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.text.StrPool;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.constant.ConsultConstant;
import com.drstrong.health.common.constant.HealthLogConstant;
import com.drstrong.health.common.constant.PrescriptionConstant;
import com.drstrong.health.common.constant.PrescriptionRecommendConstant;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.log.HealthLog;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.common.mq.patient.UpdatePatientBaseInfoMqMsg;
import com.drstrong.health.common.request.prescription.QuerySimpleByInstanceIdRequest;
import com.drstrong.health.common.request.prescription.TreatmentPlanPriceRequest;
import com.drstrong.health.common.response.bd.BdAccompanyQueryRes;
import com.drstrong.health.common.response.prescription.TreatmentPlanPriceResponse;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.common.utils.JsonUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.PendingProcessingAmrVO;
import com.drstrong.health.common.vo.prescription.ChinesePrescriptionInfoVO;
import com.drstrong.health.common.vo.prescription.PrescriptionSkuVO;
import com.drstrong.health.common.vo.prescription.PrescriptionVO;
import com.drstrong.health.common.vo.prescription.UsageDosageVO;
import com.drstrong.health.common.web.RequestContextHolderUtil;
import com.drstrong.health.finance.model.response.policy.CommonPolicyInfoResponse;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.order.utils.NumberUtils;
import com.drstrong.health.product.enums.UseStateEnum;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.product.model.request.chinese.QueryChineseSkuRequest;
import com.drstrong.health.product.model.request.incentive.QuerySkuPolicyIdRequest;
import com.drstrong.health.product.model.response.chinese.ChineseSkuInfoExtendVO;
import com.drstrong.health.product.model.response.chinese.ChineseSkuInfoVO;
import com.drstrong.health.product.model.response.product.ProductInfoVO;
import com.drstrong.health.product.model.response.servicePackage.ServicePackageDetailVO;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.BusinessUserIdDTO;
import com.drstrong.health.user.dto.PatientPersonalDoctorDTO;
import com.drstrong.health.user.dto.request.BindDoctorRequest;
import com.drstrong.health.user.enums.UcUserSourceEnum;
import com.drstrong.health.user.vo.UcUserIdVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.itextpdf.text.DocumentException;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.common.redis.annotation.CacheLock;
import com.naiterui.common.redis.annotation.LockedComplexObject;
import com.naiterui.common.repository.page.Page;
import com.naiterui.ehp.bp.bo.doctor.RecomDoctorBO;
import com.naiterui.ehp.bp.bo.doctor.RecomPatientBO;
import com.naiterui.ehp.bp.bo.doctor.RecomUserInfoBO;
import com.naiterui.ehp.bp.bo.emr.MedicalRecordBO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomBO;
import com.naiterui.ehp.bp.bo.recommend.PrescriptionSimpleInstanceBO;
import com.naiterui.ehp.bp.bo.recommend.chinese.MedicineDetailBO;
import com.naiterui.ehp.bp.bo.recommend.drug.DrAddDrugsBO;
import com.naiterui.ehp.bp.bo.recommend.drug.DrDeleteDrugsBO;
import com.naiterui.ehp.bp.bo.recommend.drug.DrUpdateDrugsBO;
import com.naiterui.ehp.bp.constants.AgencyNewContant;
import com.naiterui.ehp.bp.constants.ChineseConstant;
import com.naiterui.ehp.bp.constants.CommonConstant;
import com.naiterui.ehp.bp.constants.RefundStatusEnum;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bp.utils.thread.ThreadPoolUtil;
import com.naiterui.ehp.bs.recommend.bean.*;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceMedicationPolicy;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.bo.AddPreServicePolicyBO;
import com.naiterui.ehp.bs.recommend.bo.AddRecomDiagnosisBO;
import com.naiterui.ehp.bs.recommend.bo.RevisitRemindInfoBO;
import com.naiterui.ehp.bs.recommend.bo.SavePrescriptionParamCacheBO;
import com.naiterui.ehp.bs.recommend.config.MqTopicConfig;
import com.naiterui.ehp.bs.recommend.constant.DiagnosisConstant;
import com.naiterui.ehp.bs.recommend.constant.LockConstant;
import com.naiterui.ehp.bs.recommend.constant.NumberConstant;
import com.naiterui.ehp.bs.recommend.dao.*;
import com.naiterui.ehp.bs.recommend.dto.ChinesePrescriptionDetailDTO;
import com.naiterui.ehp.bs.recommend.dto.StockQueryResult;
import com.naiterui.ehp.bs.recommend.enums.PrescriptionStatusEnum;
import com.naiterui.ehp.bs.recommend.exception.BusinessExceptionEnum;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.func.RecomSettingFunc;
import com.naiterui.ehp.bs.recommend.handler.BacklogHandler;
import com.naiterui.ehp.bs.recommend.handler.MqMessageHandler;
import com.naiterui.ehp.bs.recommend.mall.MallServicePlus;
import com.naiterui.ehp.bs.recommend.mapper.*;
import com.naiterui.ehp.bs.recommend.remote.*;
import com.naiterui.ehp.bs.recommend.remote.plus.*;
import com.naiterui.ehp.bs.recommend.service.*;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceMedicationPolicyService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceRelationService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceServicePolicyService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionService;
import com.naiterui.ehp.bs.recommend.service.properties.NewIncomeModeProperties;
import com.naiterui.ehp.bs.recommend.service.properties.PreAuditMsgProperties;
import com.naiterui.ehp.bs.recommend.service.properties.RecommendConfigProperties;
import com.naiterui.ehp.bs.recommend.service.strategy.ChinesePrescriptionPriceContext;
import com.naiterui.ehp.bs.recommend.service.strategy.IChinesePrescriptionPriceStrategy;
import com.naiterui.ehp.bs.recommend.util.*;
import com.naiterui.ehp.bs.recommend.vo.AddCartRecomVO;
import com.naiterui.ehp.bs.recommend.vo.DiagnosisRecomVO;
import com.naiterui.ehp.bs.recommend.vo.RecomResultVO;
import com.naiterui.ehp.bs.recommend.vo.RecomVO;
import com.naiterui.ehp.bs.recommend.vo.activity.ClinicalObservationInfoVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseMedicinePrescriptionAddVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseMedicinePrescriptionVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseMedicineSaveCheckRequest;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseMedicineSaveVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.MedicineDetail;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Summation;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Usage;
import com.naiterui.ehp.bs.recommend.vo.chinese.res.ChineseMedicinePrescriptionDetailVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.res.ChineseMedicineSaveCheckResultVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.res.PharmacyRemarkVO;
import com.naiterui.ehp.bs.recommend.vo.crm.CrmRecomSettingVO;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.DiagnosisVO;
import com.naiterui.ehp.bs.recommend.vo.dto.*;
import com.naiterui.ehp.bs.recommend.vo.param.RecomParamVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.management.ThreadDumpEndpoint;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationAdapter;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

import javax.annotation.Resource;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toMap;

//import com.drstrong.health.user.api.UcUserFacade;
//import com.drstrong.health.user.dto.BusinessUserIdDTO;
//import com.drstrong.health.user.vo.UcUserIdVO;

@Slf4j
@Service
public class ChineseMedicinePrescriptionServiceImpl implements IChineseMedicinePrescriptionService {

    private static final Integer pageSize = 1000;
    private static final String PREC_BASE_PATH_PREFIX = ConfigUtil.getString("tuijian.generate.prescription.path");// ODC处方图片路径前缀
    private static final String STATIC_BASE_PATH = ConfigUtil.getString("sys.static.resources.base.path");
    private static final Integer CHINESE_MEDICATION_VALID_STATUS = 1;
    private static final Integer CHINESE_MEDICATION_INVALID_STATUS = 0;

    @Value("${recommend.protocol.robot.url}")
    private String protocolRobotUrl;

    @Value("${spring.profiles.active}")
    private String env;

    @Autowired
    private IDoctorFeignClient doctorFeignClient;
    @Autowired
    private IEmrFeignClient emrFeignClient;
    @Autowired
    private IRemoter remoter;
    @Autowired
    private IChineseDiagnosisDao chineseDiagnosisDao;
    @Autowired
    private IMedicationRecomDao medicationRecomDao;
    @Autowired
    private IMedicationRecomDiagnosisDao medicationRecomDiagnosisDao;
    @Resource
    private IDrMedicationRecomDiagnosisService recomDiagnosisService;
    @Autowired
    private IChineseDiagnosisService chineseDiagnosisService;
    @Autowired
    private IRecomCreaterService recomCreaterService;
    @Autowired
    private RecomUtil recomUtil;
    @Autowired
    private IMedicationRecomInfoDao medicationRecomInfoDao;
    @Autowired
    private PrescriptionFileService prescriptionFileService;
    @Autowired
    private IESignAcSignService eSignAcSignService;
    @Autowired
    private IBsUserDoctorDao iBsUserDoctorDao;
    @Autowired
    private IChineseMedicineConflictService chineseMedicineConflictService;
    @Autowired
    private IMedicationRecomDetailDao medicationRecomDetailDao;
    @Autowired
    private MedicationRecomMapper medicationRecomMapper;
    @Autowired
    private IB2cFeignClient ib2cFeignClient;
    @Autowired
    private PrescriptionRecommendMapper prescriptionRecommendMapper;
    @Autowired
    private DrCommonPrescriptionMapper drCommonPrescriptionMapper;
    @Autowired
    private ActivityRecordMapper activityRecordMapper;
    @Autowired
    private IB2cFeignClient b2cFeignClient;
    @Autowired
    private UcUserFacade ucUserFacade;
    @Autowired
    private MqMessageHandler mqMessageHandler;
    @Value(value = "${bs.recommend.rocketmq.topic.prescription-23h-no-buy-delay-msg}")
    private String recom23hNoBuyTopic;
    @Autowired
    private DrModifyPrescriptionRecomLogMapper drModifyPrescriptionRecomLogMapper;
    @Autowired
    private IDrHistoryDiagnosisService historyDiagnosisService;
    @Autowired
    private IChineseMedicinePrescriptionService chineseMedicinePrescriptionService;

    @Autowired
    private TransactionUtil transactionUtil;
    @Autowired
    private RecomSettingFunc recomSettingFunc;
    @Autowired
    private MedicationRecomMapper medicationRecomMapperl;
    @Autowired
    private CmsRecordAgencyImpl cmsRecordAgency;

    @Autowired
    private MallServicePlus mallServicePlus;

    @Autowired
    private IRecomAuditLogDao recomAuditLogDao;

    @Resource
    private RedisTemplate<String, String> redisTemplate;

    /**
     * 推药有效期配置
     */
    public static final long MEDICATION_RECOM_EXPIRATION = ConfigUtil.getInt("prescription.expire.max") * 60 * 1000L;

    @Autowired
    private ChinesePrescriptionPriceContext chinesePrescriptionPriceContext;

    @Resource
    IPrescriptionInstanceMedicationPolicyService prescriptionInstanceMedicationPolicyService;

    @Resource
    private PrescriptionBlackListMapper prescriptionBlackListMapper;

    @Resource
    private IPrescriptionService prescriptionService;

    @Resource
    MqTopicConfig mqTopicConfig;

    @Resource
    private IPrescriptionInstanceRelationService instanceRelationService;

    @Resource
    private ProductFeignPlus productFeignPlus;

    @Resource
    private RecommendConfigProperties recommendConfigProperties;

    @Resource
    private IPrescriptionInstanceMedicationPolicyService medicationPolicyService;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Resource
    private IMedicationRequireService medicationRequireService;

    @Resource
    private BacklogHandler backlogHandler;

    @Resource
    private IPrescriptionInstanceServicePolicyService instanceServicePolicyService;

    @Resource
    private NewIncomeModeProperties newIncomeModeProperties;

    @Resource
    private ProductRemotePlus productRemotePlus;

    @Resource
    private IAdvanceMedicalRecordService advanceMedicalRecordService;

    @Resource
    private AdvanceMedicalRecordMapper advanceMedicalRecordMapper;

    @Resource
    private AssistantFeignPlus assistantFeignPlus;

    @Resource
    private PatientFacadePlus patientFacadePlus;

    @Resource
    private UcUserFacadePlus ucUserFacadePlus;

    @Resource
    private IAmrRelationPrescriptionService amrRelationPrescriptionService;

    @Resource
    private CureConsultFeignClient cureConsultFeignClient;

    @Resource
    private PreAuditMsgProperties preAuditMsgProperties;

    @Value(value = "${check.chinese.medicine.statement.version}")
    private String checkChineseMedicineStatementVersion;

    @Value(value = "${bs.recommend.patient.prescription.detail.logo.url:https://file.drstrong.cn/frontend/drug/promotion/prescriptionLogo.png}")
    private String prescriptionLogoUrl;

    @Value(value = "${reasonable.pharmacy.protocol.prescription.switch:false}")
    private Boolean reasonablePharmacyProtocolPrescriptionSwitch;

    private static final String USE_MEDICINE_STATEMENT = "本人已确认处方安全，愿意承担此次用药风险";
    @Autowired
    private ThreadDumpEndpoint threadDumpEndpoint;

    /**
     * 开方前的业务检查
     *
     * @param addVO 请求入参
     * @author liuqiuyi
     * @date 2022/12/9 10:56
     */
    @Override
    public void checkAddMedicineParam(ChineseMedicinePrescriptionAddVO addVO, String version) {
        // 判断医嘱字段长度是否符合要求
        if (StringUtils.isNotBlank(addVO.getAdvice()) && addVO.getAdvice().trim().length() > NumberConstant.FIFTY) {
            throw new BusinessException(BusinessExceptionEnum.CHAR_LENGTH_EXCEED.getCode(), "医嘱不能超过50个字符");
        }
        // 判断药房备注是否超范围，抛出异常code交由客户端进行提示
        if (StringUtils.isNotBlank(addVO.getPharmacyRemark()) && addVO.getPharmacyRemark().trim().length() > NumberConstant.ONE_HUNDRED) {
            throw new BusinessException(BusinessExceptionEnum.CHAR_LENGTH_EXCEED.getCode(), "药房备注不能超过100个字符");
        }
        buildUcId(addVO, addVO.getDoctorId(), addVO.getPatientId());
        // 2.获取按照倍数开具的中药材信息
        String dosageCheckResult = getDosageCheckResult(addVO);
        if (StrUtil.isNotBlank(dosageCheckResult)) {
            log.error("存在未按照倍数开具的药材信息，不能开具处方！错误信息为：{}", dosageCheckResult);
            // 客户端要求返回固定的异常码
            throw new BusinessException(BusinessExceptionEnum.MEDICINE_IS_OFF.getCode(), dosageCheckResult);
        }
        // 3.判断库存是否充足
        String checkStockIsOkResult = checkStockIsOk(addVO);
        if (StrUtil.isNotBlank(checkStockIsOkResult)) {
            log.error("存在库存不足的药材，不能开具处方！药材名称为：{}", JSONUtil.toJsonStr(checkStockIsOkResult));
            // 客户端要求返回固定的异常码
            throw new BusinessException(BusinessExceptionEnum.MEDICINE_IS_OFF.getCode(), checkStockIsOkResult);
        }
        // 4.获取版本号并判断
        int paramVersion = StrUtil.isNotBlank(version) ? NumberUtil.parseInt(version.replaceAll("\\.", "")) : 0;
        int configVersion = NumberUtil.parseInt(checkChineseMedicineStatementVersion.replaceAll("\\.", ""));
        if (paramVersion < configVersion) {
            return;
        }
        addVO.setChineseMedicineConflictFlag(Boolean.FALSE);
        // 5.判断是否存在相反药材或超过最大剂量,满足任意一个,则需要校验医生声明
        Boolean hasConflict = chineseMedicineConflictService.chineseMedicineConflict(addVO.getMedicineDetails());
        Boolean hasMaxDosage = checkHasMaxDosage(addVO);
        if (hasConflict || hasMaxDosage) {
//            String paramStr = StrUtil.emptyToDefault(addVO.getUseMedicineStatement(), CharSequenceUtil.EMPTY).trim().replace(StrPool.COMMA, "，");
//            Assert.isTrue(StrUtil.equals(paramStr, USE_MEDICINE_STATEMENT), "用药声明为空或内容不正确!");
//            addVO.setNeedSaveUseMedicineStatement(Boolean.TRUE);
        }
        // 新药费价格校验
        verifyMedicineFee(ProductTypeEnum.CHINESE.getCode(), addVO);
    }

    /**
     * 判断是否超过最大剂量
     */
    private Boolean checkHasMaxDosage(ChineseMedicinePrescriptionAddVO addVO) {
        Set<Long> medicineIds = addVO.getMedicineDetails().stream().map(MedicineDetail::getId).collect(Collectors.toSet());
        Map<Long, BigDecimal> medicineIdMaxDosageMap = mallServicePlus.queryMaxDosageByMedicineId(medicineIds);
        MedicineDetail errorMedicineDetail = addVO.getMedicineDetails().stream()
                .filter(medicineDetail -> medicineIdMaxDosageMap.containsKey(medicineDetail.getId())
                        && NumberUtil.isGreater(medicineDetail.getDecoctionGram(), medicineIdMaxDosageMap.get(medicineDetail.getId())))
                .findFirst().orElse(null);
        return Objects.nonNull(errorMedicineDetail);
    }

    /**
     * 判断药材是否库存不足
     */
    private String checkStockIsOk(ChineseMedicinePrescriptionAddVO addVO) {
        List<ChineseMedicineSaveVO> chineseMedicineSaveVOList = Lists.newArrayListWithCapacity(addVO.getMedicineDetails().size());
        addVO.getMedicineDetails().forEach(medicineDetail -> {
            BigDecimal mgGram = BigDecimalUtil.g2mgAsBigDecimal(medicineDetail.getDecoctionGram());
            // 转换为毫克后，乘以贴数，得到最终需要的克数值
            BigDecimal sumGram = mgGram.multiply(new BigDecimal(addVO.getUsage().getPostsNum()));
            chineseMedicineSaveVOList.add(new ChineseMedicineSaveVO(medicineDetail.getId(), sumGram));
        });
        Set<Long> noStockMedicineIdList = checkStockIsOk(chineseMedicineSaveVOList, addVO.getUcDoctorId());
        // 循环判断并获取药材名称
        Set<String> noStockMedicineNameList = Sets.newHashSetWithExpectedSize(noStockMedicineIdList.size());
        addVO.getMedicineDetails().forEach(medicineDetail -> {
            if (!noStockMedicineIdList.contains(medicineDetail.getId())) {
                return;
            }
            noStockMedicineNameList.add(medicineDetail.getName());
        });
        return CollectionUtil.isEmpty(noStockMedicineNameList) ? null : String.join("，", noStockMedicineNameList) + " 库存不足";
    }

    /**
     * 判断是否按照倍数开具
     */
    private String getDosageCheckResult(ChineseMedicinePrescriptionAddVO addVO) {
        // 1.调用远程接口查询倍数限制的药材
        Map<Long, Integer> medicineIdDosageValueMap = mallServicePlus.queryAllDosage(addVO.getUcDoctorId());
        List<String> dosageCheckResultList = Lists.newArrayList();
        // 循环判断
        addVO.getMedicineDetails().forEach(medicineDetail -> {
            if (!medicineIdDosageValueMap.containsKey(medicineDetail.getId())) {
                return;
            }
            Integer dosageValue = medicineIdDosageValueMap.get(medicineDetail.getId());
            BigDecimal[] bigDecimals = medicineDetail.getDecoctionGram().divideAndRemainder(NumberUtil.toBigDecimal(dosageValue));
            if (NumberUtil.equals(bigDecimals[1], BigDecimal.ZERO)) {
                // 余数为 0,表示是按照倍数开具
                return;
            }
            dosageCheckResultList.add(medicineDetail.getName() + " 请按照 " + dosageValue + " 的倍数开具");
        });
        return CollectionUtil.isEmpty(dosageCheckResultList) ? null : String.join(";", dosageCheckResultList);
    }

    private void buildUcId(ChineseMedicinePrescriptionAddVO addVO, Long doctorId, Long patientId) {
        if (Objects.isNull(addVO.getUcDoctorId()) || Objects.isNull(addVO.getUcPatientId())) {
            UcUserIdVO data = ucUserFacade.businessId2ucId(BusinessUserIdDTO.builder().patientId(PatientUtils.checkPatientIdExist(patientId) ? patientId : null).doctorId(doctorId).build()).getData();
            if (data == null) {
                throw new BusinessException(ExceptionCodes.UC_ID_ERROE, "获取用户中心id失败");
            }
            addVO.setUcDoctorId(data.getUcDoctorId());
            addVO.setUcPatientId(ObjectUtil.isNull(data.getUcPatientId()) ? 0L : data.getUcPatientId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @CacheLock(lockedPrefix = LockConstant.ADD_CHINESE_MEDICINE_PRESCRIPTION)
    public ResponseVO<RecomVO> add(@LockedComplexObject(field = "doctorId") ChineseMedicinePrescriptionAddVO addVO, RecomEsignDTO dto) throws BusinessException {
        if (!recomUtil.checkReserveParam(addVO.getRevisitRemindInfo())) {
            throw new BusinessException(BusinessExceptionEnum.RESERVE_DATE_EXCEPTION.getCode(), BusinessExceptionEnum.RESERVE_DATE_EXCEPTION.getValue());
        }
        if (ObjectUtil.notEqual(Boolean.FALSE, addVO.getChineseMedicineConflictFlag())) {
            //药材相冲提示
            List<MedicineDetail> medicineDetails = addVO.getMedicineDetails();
            chineseMedicineConflictService.chineseMedicineConflict(medicineDetails, "请修改处方");
        }

        //校验预病历开方
        checkAdvanceMedicalRecord(addVO, dto);

        Integer prescriptionBusinessType = addVO.getPrescriptionBusinessType();
        Long doctorId = addVO.getDoctorId();
        Long patientId = addVO.getPatientId();

        // 之前的方法,抽取了下
        buildUcId(addVO, doctorId, patientId);

        RecomUserInfoBO userInfo = this.remoter.getUserInfo(doctorId, patientId);

        if (ObjectUtil.isNull(prescriptionBusinessType) || ObjectUtil.equals(prescriptionBusinessType, 0)) {
            VerifyPrescriptionUtil.validatePriceAndSummation(addVO.getMedicineDetails(), addVO.getSummation());
        }
        //校验参数中的患者信息
        if (ObjectUtil.notEqual(AdvanceMedicalRecordTypeEnum.MEDICATION_RECOMMENDATION.getValue(), addVO.getAdvanceMedicalRecordType())) {
            VerifyPrescriptionUtil.verifyParams(addVO);
        }

        //校验医生是否中医
        Boolean ifChinese = doctorFeignClient.ifChinese(doctorId);
        if (ifChinese == null || !ifChinese) {
            //西医可以开中药协定方
            if (ObjectUtil.isNull(prescriptionBusinessType) || ObjectUtil.notEqual(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue(), prescriptionBusinessType)) {
                throw new BusinessException(BusinessExceptionEnum.NOT_CHINESE_DOCTOR.getCode(), BusinessExceptionEnum.NOT_CHINESE_DOCTOR.getValue());
            }
        }

        // 获取医生信息
        RecomDoctorBO doctorInfo = userInfo.getDoctor();
        addVO.setDoctorName(doctorInfo.getName());

        //验证处方中是否含有非标准诊断
        this.verifyRecomDiagnosis(doctorInfo, addVO.getDiagnoses(), BooleanUtil.isTrue(addVO.getCombinationSend()));

        // 推药条件校验
        recomUtil.verifyRecomLimit(doctorInfo);

        // 保存推荐单记录
        MedicationRecom recom = this.saveRecomHandle(doctorId, addVO, doctorInfo.getDepartmentId(), cmsRecordAgency.getDoctorAgencyId(doctorId));

        //recomUtil.checkRecommendCureParam(addVO.getRecommendCureParamVO());

        // 保存处方信息
        RecomInfoDTO recomInfoDTO = this.saveRecomInfoHandle(recom.getId(), addVO, userInfo);

        //保存实例关联关系
        String parentSn = savePreInstanceRelation(recom, addVO, doctorInfo);
        savePrescriptionParamCache(parentSn, addVO);
        // 保存处方维表信息,增加了父处方编号
        Map<String, Object> pushRecomDeptMap = Maps.newHashMapWithExpectedSize(8);
        pushRecomDeptMap.put("category", 1);
        pushRecomDeptMap.put("doctorId", recom.getDoctorId());
        // 以前字段的命名真混乱啊,这期不好改.....
        pushRecomDeptMap.put("orderSn", recom.getSerialNumber());
        pushRecomDeptMap.put("orderId", recom.getId());
        pushRecomDeptMap.put("parentInstanceSn", parentSn);
        String message = JSONUtil.toJsonStr(pushRecomDeptMap);
        b2cFeignClient.pushRecomDept(message);
        log.info("保存处方维表信息,参数为:{}", message);

        //如果是协定方，保存政策关联
        saveMedicationPolicy(addVO.getPrescriptionBusinessType(), recom, addVO);

        Integer authorizeSign = userInfo.getDoctor().getAuthorizeSign();
        dto.setRecom(recom);
        dto.setUserInfoBO(userInfo);
        dto.setMedicationRecomInfo(recomInfoDTO.getRecomInfo());
        dto.setAuthorizeSign(authorizeSign);
        dto.setAddVO(addVO);

        // 推荐id放到病历中,并保存病历信息为暂存
        RecomVO recomVO = RecomVO.builder()
                .recomId(recom.getId())
                .changedRemarkName(false)
                .recordId(null)
                .parentInstanceSn(parentSn)
                .authorizeSign(authorizeSign)
                .build();

        if (ObjectUtil.isNotNull(addVO.getAdvanceMedicalRecordId()) && ObjectUtil.equals(authorizeSign, PropertyValueConstants.YES_AUTHORIZATION_SIGN)) {
            recomVO.setPendingProcessingAmrVO(recomUtil.getNextAdvanceMedicalRecord(addVO.getAdvanceMedicalRecordId()));
        }

        log.info("中药预签署结束返回参数，recomVO：{}，authorizeSign：{}", recomVO, authorizeSign);
        recomUtil.cacheTreatmentServiceFeeSettingLogAddRequest(addVO.getRecommendCureParamVO(), recom.getId(), parentSn, recom.getSerialNumber(), recom.getUcPatientId(), recom.getUcDoctorId(), RecomTypeEnum.RECOM_TYPE_CHINESE.getValue());
        if (Objects.nonNull(addVO.getAddPlanEndTimeForRecommendRequest()) && Objects.nonNull(addVO.getAddPlanEndTimeForRecommendRequest().getPlanEndDate())) {
            // 设置就不推送直接保存
            addVO.getAddPlanEndTimeForRecommendRequest().setRecommendSerialNumberList(Collections.singletonList(recom.getSerialNumber()));
            recomUtil.addPlanEndTimeForRecommend(addVO.getAddPlanEndTimeForRecommendRequest(), recom);
        }
        recomUtil.newDARecommendAndCompleteRequireMedicationWorkOrder(recom);
        recomUtil.newBDRecommendAndCompleteRequireMedicationWorkOrder(recom);

        // 处理用药周期相关  @Since 2025-3-17 心身临观
        if (StrUtil.isNotEmpty(addVO.getParentInstanceSn()) && PatientUtils.checkPatientIdExist(recom.getPatientId())) {
            recomUtil.handleOnlineMedicationCyclePlan(recom, addVO.getPrescriptionBusinessType());
        }
        // 中药处方发送：处理预保存复诊预约单
        recomUtil.preSaveReserveInfo(recom, addVO.getRevisitRemindInfo(), addVO.getAdvanceMedicalRecordId(), addVO.getAdvanceMedicalRecordType());
        // 如果是医患首次开方的场景，更新患者的基础信息
        firstPrescriptionUpdateBaseInfo(patientId, addVO, parentSn);

        //开方关闭补充诊疗记录智能体
        recomUtil.doHandleCloseIntelligentSupplementMedicalRecord(recom.getUcDoctorId(), recom.getUcPatientId());
        return PublicService.returnResponseVO(recomVO);
    }

    /**
     * 如果是医患首次开方的场景，更新患者的基础信息
     *
     * @author liuqiuyi
     * @date 2025/8/18 13:49
     */
    private void firstPrescriptionUpdateBaseInfo(Long patientId, ChineseMedicinePrescriptionAddVO addVO, String parentInstanceSn) {
        // 1.如果患者已经实名认证，或者name字段不为空，不进行同步
        PatientVO patient = patientFacadePlus.selectById(patientId);
        if (ObjectUtil.isNull(patient) || Objects.equals(patient.getStatus(), Patient.REAL_STATUS_SUCCESS) || Objects.equals(patient.getInformationStatus(), Patient.REAL_STATUS_SUCCESS)) {
            log.info("患者已经实名认证，或者已完善信息name字段不为空，不进行患者基础信息同步,患者信息为：{}，联合处方编号为：{}", JSONUtil.toJsonStr(patient), parentInstanceSn);
            return;
        }
        if (StrUtil.isNotBlank(patient.getName())) {
            log.info("患者name字段不为空，不进行患者基础信息同步,患者信息为：{}，联合处方编号为：{}", JSONUtil.toJsonStr(patient), parentInstanceSn);
            return;
        }
        // 2.异步更新患者基础信息
        UpdatePatientBaseInfoMqMsg updatePatientBaseInfoMqMsg = null;
        try {
            updatePatientBaseInfoMqMsg = UpdatePatientBaseInfoMqMsg.builder()
                    .patientProfileId(addVO.getPatientProfileId())
                    .patientName(addVO.getPatientName())
                    .patientId(addVO.getPatientId())
                    .ucPatientId(addVO.getUcPatientId())
                    .age(addVO.getPatientAge())
                    .gender(addVO.getPatientGender().toString())
                    .businessId(parentInstanceSn)
                    .build();
            mqMessageHandler.sendMsg(mqTopicConfig.getRecommendUpdatePatientBaseInfoTopic(), mqTopicConfig.getRecommendUpdatePatientBaseInfoTag(), updatePatientBaseInfoMqMsg);
            log.info("发送更新患者基础信息异步mq，参数为：{}", JSONObject.toJSONString(updatePatientBaseInfoMqMsg));
        } catch (Exception e) {
            log.info("患者首次开方更新患者基础信息失败，参数为：{}", JSONObject.toJSONString(updatePatientBaseInfoMqMsg), e);
        }
    }


    private void saveMedicationPolicy(Integer businessType, MedicationRecom recom, ChineseMedicinePrescriptionAddVO addVO) {
        log.info("中药开方保存药品政策,recomId:{}, param:{}", recom.getId(), JSONUtil.toJsonStr(addVO));
        if (ObjectUtil.notEqual(businessType, PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
            log.info("非协定方不记录药品政策关联表, recomId:{}", recom.getId());

            try {
                handleSaveChinesePolicy(recom, addVO, businessType);
            } catch (Exception e) {
                log.error("保存中药处方政策关联表异常", e);
            }

            return;
        }

        Set<String> codes = Collections.singleton(addVO.getPrescriptionSn());
        QuerySkuPolicyIdRequest request = QuerySkuPolicyIdRequest.builder()
                .codeList(codes).build();
        Map<String, Long> skuPolicyIdMap = mallServicePlus.getSkuPolicyId(request);

        PrescriptionInstanceMedicationPolicy medicationPolicy = new PrescriptionInstanceMedicationPolicy();
        medicationPolicy.setInstanceId(recom.getId());
        medicationPolicy.setInstanceSn(recom.getSerialNumber());
        medicationPolicy.setInstanceType(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue());
        medicationPolicy.setSkuId(0L);
        medicationPolicy.setSkuCode(addVO.getPrescriptionSn());
        medicationPolicy.setSkuName(recom.getRecomName());
        medicationPolicy.setSkuNum(addVO.getPrescriptionNum());
        medicationPolicy.setQuantity(NumberUtil.toBigDecimal(addVO.getPrescriptionNum()));
        medicationPolicy.setBusinessType(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue());
        medicationPolicy.setBusinessCode(addVO.getPrescriptionSn());
        medicationPolicy.setPolicyId(skuPolicyIdMap.get(addVO.getPrescriptionSn()));

        // 查询新政策  设置新版政策valueInfo  设置 PolicyExtendInfo
        Map<String, List<CommonPolicyInfoResponse>> policyInfoMap = recomUtil.getNewPolicyInfo(codes, recom.getUcDoctorId(), null);
        medicationPolicy.setPolicyValueInfo(recomUtil.getPolicyValueInfo(policyInfoMap.get(addVO.getPrescriptionSn())));
        medicationPolicy.setPolicyExtendInfo(recomUtil.getPolicyExtendInfo(recom.getDoctorId()));

        medicationPolicyService.save(medicationPolicy);
    }

    private void handleSaveChinesePolicy(MedicationRecom recom, ChineseMedicinePrescriptionAddVO addVO, Integer businessType) {
        log.info("开始记录中药的政策关联表, recommendId:{}, businessType={}, medicineDetails={}, addVO={}", recom.getId(), businessType, addVO.getMedicineDetails(), addVO);
        //sku信息查询
        QueryChineseSkuRequest queryRequest = new QueryChineseSkuRequest();
        queryRequest.setAgencyId(Long.valueOf(recom.getAgencyId()));
        queryRequest.setMedicineIdList(addVO.getMedicineDetails().stream().map(MedicineDetail::getId).collect(Collectors.toSet()));

        ProductInfoVO productInfoVO = mallServicePlus.queryChineseStoreSku(queryRequest);
        if (Objects.isNull(productInfoVO) || CollectionUtil.isEmpty(productInfoVO.getChineseSkuInfoExtendVOList())) {
            log.error("开始记录中药的政策关联表  queryChineseStoreSku 获取skuCodes失败, queryRequest={}", queryRequest);
            return;
        }
        List<ChineseSkuInfoExtendVO> chineseSkuInfoExtendVOList = productInfoVO.getChineseSkuInfoExtendVOList();
        Map<Long, ChineseSkuInfoExtendVO> skuIdToChineseInfoMap = chineseSkuInfoExtendVOList.stream().collect(toMap(ChineseSkuInfoVO::getMedicineId, Function.identity()));

        Set<String> skuCodes = new HashSet<>();
        for (Long key : skuIdToChineseInfoMap.keySet()) {
            String skuCode = skuIdToChineseInfoMap.get(key).getSkuCode();
            skuCodes.add(skuCode);
        }
        log.info("开始记录中药的政策关联表 skuCodes={}", skuCodes);
        // 查询新政策
        if (CollectionUtil.isEmpty(skuCodes)) {
            log.error("开始记录中药的政策关联表 获取skuCodes失败, skuCodes={}", skuCodes);
            return;
        }
        Map<String, List<CommonPolicyInfoResponse>> policyInfoMap = recomUtil.getNewPolicyInfo(skuCodes, recom.getUcDoctorId(), null);
        if (CollectionUtil.isEmpty(policyInfoMap)) {
            log.error("开始记录中药的政策关联表 获取skuCode 的政策失败");
            return;
        }
        log.info("开始记录中药的政策关联表, codes={}, policyInfoMap:{}", skuCodes, policyInfoMap);
        List<PrescriptionInstanceMedicationPolicy> policyRelations = new ArrayList<>();
        for (MedicineDetail medicineDetail : addVO.getMedicineDetails()) {
            if (skuIdToChineseInfoMap.get(medicineDetail.getId()) == null) {
                log.error("开始记录中药的政策关联表 查询skuCode失败, skuId={}", medicineDetail.getId());
                continue;
            }
            PrescriptionInstanceMedicationPolicy medicationPolicy = new PrescriptionInstanceMedicationPolicy();
            medicationPolicy.setInstanceId(recom.getId());
            medicationPolicy.setInstanceSn(recom.getSerialNumber());
            medicationPolicy.setInstanceType(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue());
            medicationPolicy.setSkuId(medicineDetail.getId());
            medicationPolicy.setSkuCode(skuIdToChineseInfoMap.get(medicineDetail.getId()).getSkuCode());
            medicationPolicy.setSkuName(medicineDetail.getName());


//            medicationPolicy.setSkuNum(1);
//            medicationPolicy.setQuantity(medicineDetail.getDecoctionGram());
//            medicationPolicy.setBusinessType(PrescriptionBusinessTypeEnum.ORDINARY.getValue());
//            medicationPolicy.setBusinessCode(addVO.getPrescriptionSn());
            medicationPolicy.setSkuNum(medicineDetail.getDecoctionMilliGram().intValue());
            medicationPolicy.setQuantity(new BigDecimal(addVO.getUsage().getPostsNum()));
            medicationPolicy.setBusinessType(PrescriptionBusinessTypeEnum.ORDINARY.getValue());
            medicationPolicy.setBusinessCode(skuIdToChineseInfoMap.get(medicineDetail.getId()).getSkuCode());

            medicationPolicy.setPolicyId(0L);
            // 设置新版政策valueInfo
            medicationPolicy.setPolicyValueInfo(recomUtil.getPolicyValueInfo(policyInfoMap.get(medicationPolicy.getSkuCode())));
            // 设置 PolicyExtendInfo
            medicationPolicy.setPolicyExtendInfo(recomUtil.getPolicyExtendInfo(recom.getDoctorId()));
            policyRelations.add(medicationPolicy);
        }
        if (CollectionUtils.isNotEmpty(policyRelations)) {
            medicationPolicyService.saveBatch(policyRelations);
        }
    }

    private String savePreInstanceRelation(MedicationRecom medicationRecom, ChineseMedicinePrescriptionAddVO vo, RecomDoctorBO recomDoctorBO) {
        List<PrescriptionInstanceRelation> relationList = new ArrayList<>();
        String parentInstanceSn = vo.getParentInstanceSn();
        Long doctorId = medicationRecom.getDoctorId();
        Long teamId = doctorFacadePlus.getTeamIdByDoctorId(doctorId);
        if (StrUtil.isEmpty(parentInstanceSn)) {
            // 创建父实例关联对象
            PrescriptionInstanceRelation parentInstanceRelation = createParentInstanceRelation(medicationRecom, recomDoctorBO.getDepartmentId(), parentInstanceSn, vo);
            parentInstanceRelation.setDoctorTeamId(teamId);

            parentInstanceSn = parentInstanceRelation.getInstanceSn();
            relationList.add(parentInstanceRelation);
        } else {
            PrescriptionInstanceRelation prescriptionInstanceRelation = instanceRelationService.queryByInstanceSn(parentInstanceSn);
            if (Objects.isNull(prescriptionInstanceRelation)) {
                PrescriptionInstanceRelation parentInstanceRelation = createParentInstanceRelation(medicationRecom, recomDoctorBO.getDepartmentId(), parentInstanceSn, vo);
                relationList.add(parentInstanceRelation);
            }
        }

        //保存预病历-治疗方案关联关系
        saveAmrRelationPrescription(vo, parentInstanceSn);

        // 添加处方实例关联对象
        PrescriptionInstanceRelation childRelation = buildChildInstance(parentInstanceSn, medicationRecom, vo);
        if (ObjectUtil.isNotNull(childRelation)) {
            childRelation.setDoctorTeamId(teamId);
            relationList.add(childRelation);
        }
        log.info("保存中药处方父实和子实例关联关系,relationList:{}", JSONUtil.toJsonStr(relationList));
        instanceRelationService.saveBatch(relationList);

        //联合处方政策费用信息
        AddPreServicePolicyBO addPreServicePolicyBO = AddPreServicePolicyBO.builder().servicePackageCode(vo.getFinalServicePackageCode())
                .doctorSelfSetFee(NumberUtil.sub(vo.getFinalServicePackageFee(), vo.getServicePackageFee()))
                .servicePackageFee(vo.getFinalServicePackageFee()).parentInstanceSn(parentInstanceSn).build();
        instanceServicePolicyService.savePrescriptionInstanceServicePolicy(addPreServicePolicyBO);
        recomUtil.updateInstanceServicePolicyForAdvance(vo, parentInstanceSn);
        return parentInstanceSn;
    }


    private PrescriptionInstanceRelation createParentInstanceRelation(MedicationRecom medicationRecom, Integer departmentId, String parentInstanceSn, ChineseMedicinePrescriptionAddVO vo) {
        PrescriptionInstanceRelation parentInstanceRelation = new PrescriptionInstanceRelation();
        parentInstanceRelation.setInstanceSn(StrUtil.isNotEmpty(parentInstanceSn) ? parentInstanceSn : SerialNumberUtil.genRecomNumber(PropertyValueConstants.UNITE_PRESCRIPTION_SN_PRE, departmentId));
        parentInstanceRelation.setInstanceType(PrescriptionTypeEnum.UNITE_PARENT_PRESCRIPTION.getValue());
        parentInstanceRelation.setInstanceBusinessType(PrescriptionBusinessTypeEnum.ORDINARY.getValue());
        parentInstanceRelation.setInstanceNum(1);
        parentInstanceRelation.setAgencyId(medicationRecom.getAgencyId());
        setInstanceRelationAttributes(parentInstanceRelation, medicationRecom.getDoctorId(), medicationRecom.getUcDoctorId(), medicationRecom.getPatientId(), medicationRecom.getUcPatientId(), StrUtil.EMPTY);

        // 处理就诊人
//        recomUtil.doHandlePatientProfileId(medicationRecom, parentInstanceRelation);
        recomUtil.doHandlePatientProfileIdAndVo(medicationRecom, parentInstanceRelation, vo);

        parentInstanceRelation.setPatientProfileId(medicationRecom.getPatientProfileId());
        return parentInstanceRelation;
    }

    private PrescriptionInstanceRelation buildChildInstance(String parentInstanceSn, MedicationRecom medicationRecom, ChineseMedicinePrescriptionAddVO vo) {
        if (ObjectUtil.isNotNull(medicationRecom)) {
            PrescriptionInstanceRelation instanceRelation = new PrescriptionInstanceRelation();

            // 处理就诊人
//            recomUtil.doHandlePatientProfileId(medicationRecom, instanceRelation);
            recomUtil.doHandlePatientProfileIdAndVo(medicationRecom, instanceRelation, vo);

            instanceRelation.setInstanceId(medicationRecom.getId());
            instanceRelation.setInstanceSn(medicationRecom.getSerialNumber());
            instanceRelation.setInstanceType(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue());
            instanceRelation.setInstanceBusinessType(vo.getPrescriptionBusinessType());
            instanceRelation.setPrescriptionSn(Optional.ofNullable(vo.getPrescriptionSn()).orElse(StrUtil.EMPTY));
            instanceRelation.setAgencyId(medicationRecom.getAgencyId());
            instanceRelation.setInstanceNum(medicationRecom.getPostsNum());
            setInstanceRelationAttributes(instanceRelation, medicationRecom.getDoctorId(), medicationRecom.getUcDoctorId(),
                    medicationRecom.getPatientId(), medicationRecom.getUcPatientId(), parentInstanceSn);
            return instanceRelation;
        }
        return null;
    }

    private void setInstanceRelationAttributes(PrescriptionInstanceRelation instanceRelation, Long doctorId, Long ucDoctorId, Long patientId, Long ucPatientId, String parentSn) {
        instanceRelation.setDoctorId(doctorId);
        instanceRelation.setUcDoctorId(ucDoctorId);
        instanceRelation.setPatientId(Optional.ofNullable(patientId).orElse(0L));
        instanceRelation.setUcPatientId(Optional.ofNullable(ucPatientId).orElse(0L));
        instanceRelation.setParentSn(parentSn);
        instanceRelation.setModifyState(0);
        instanceRelation.setSendState(0);
    }

    private void handleChineseMedicationRecom(ChineseMedicinePrescriptionAddVO addVO) {
        //协定方药品内部处理
        String prescriptionSn = addVO.getPrescriptionSn();
        if (StrUtil.isEmpty(prescriptionSn)) {
            return;
        }
        if (PrescriptionUtil.checkPrescriptionSn(prescriptionSn, PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
            List<MedicineDetail> medicineDetails = new ArrayList<>();
            PrescriptionVO prescriptionVO = prescriptionService.queryPrescriptionDetailInfo(prescriptionSn, Boolean.FALSE);
            List<PrescriptionSkuVO> prescriptionSkuList = prescriptionVO.getPrescriptionSkuList();
            if (CollUtil.isEmpty(prescriptionSkuList)) {
                log.error("处方开具协定方药品为空!!!");
                throw new BusinessException(ExceptionCodes.FAILED, "协定方药品不能为空");
            }
            Set<String> skuCodeSet = prescriptionSkuList.stream().map(PrescriptionSkuVO::getSkuCode).collect(Collectors.toSet());
            List<ChineseSkuInfoVO> chineseSkuInfoVOS = productFeignPlus.listBySkuCode(skuCodeSet);
            Map<String, ChineseSkuInfoVO> skuDetailEntityMap = chineseSkuInfoVOS.stream().collect(Collectors.toMap(ChineseSkuInfoVO::getSkuCode, s -> s));
            if (CollUtil.isEmpty(chineseSkuInfoVOS)) {
                log.error("开具协定方药品为空!!!");
                throw new BusinessException(ExceptionCodes.FAILED, "协定方药品不能为空");
            }
            prescriptionSkuList.forEach(s -> {
                MedicineDetail medicineDetail = new MedicineDetail();
                ChineseSkuInfoVO chineseSkuInfoVO = skuDetailEntityMap.get(s.getSkuCode());
                medicineDetail.setId(chineseSkuInfoVO.getMedicineId());
                medicineDetail.setName(chineseSkuInfoVO.getSkuName());
                medicineDetail.setDecoctionGram(s.getSkuNum());
                medicineDetail.setDecoctionMilliGram(NumberUtil.mul(s.getSkuNum(), 1000));
                medicineDetail.setGramPrice(BigDecimalUtil.F2Y(chineseSkuInfoVO.getPrice()));
                medicineDetail.setPrice(NumberUtil.mul(medicineDetail.getGramPrice(), medicineDetail.getDecoctionGram()));
                medicineDetails.add(medicineDetail);
            });
            addVO.setMedicineDetails(medicineDetails);
            addVO.setSummation(buildSummation(prescriptionVO));
        }
    }

    private Summation buildSummation(PrescriptionVO prescriptionVO) {
        ChinesePrescriptionInfoVO chinesePrescriptionInfo = prescriptionVO.getChinesePrescriptionInfo();
        List<PrescriptionSkuVO> prescriptionSkuList = prescriptionVO.getPrescriptionSkuList();
        Summation summation = new Summation();
        summation.setNum(prescriptionSkuList.size());
        BigDecimal total = prescriptionSkuList.stream()
                .map(PrescriptionSkuVO::getSkuNum)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        summation.setPrices(chinesePrescriptionInfo.getPrice());
        summation.setGrams(total);
        log.info("协定方小计参数构建summation:{}", summation);
        return summation;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String eSignLink(RecomEsignDTO recomEsignDTO) {
        // 保存处方文件&预签署
        String eSignLink = "";
        eSignLink = this.savePrescriptionFile(recomEsignDTO.getUserInfoBO(), recomEsignDTO.getRecom(), recomEsignDTO.getMedicationRecomInfo(), recomEsignDTO.getAddVO());
        if (recomEsignDTO.getCombinationSend() || Objects.equals(PropertyValueConstants.YES_AUTHORIZATION_SIGN, recomEsignDTO.getAuthorizeSign())) {
            //免签异步发送处方
            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronizationAdapter() {
                        @Override
                        public void afterCommit() {
                            sendChineseImMessage(recomEsignDTO);
                        }
                    }
            );
        }
        return eSignLink;
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRES_NEW)
    public String savePrescriptionFile(RecomUserInfoBO userInfo, MedicationRecom recom, DrMedicationRecomInfo info,
                                       ChineseMedicinePrescriptionAddVO addVO) {
        String eSginLink = "";
        String filePath = "";
        Boolean combinationSend = addVO.getCombinationSend();
        Integer authorizeSign = BooleanUtil.isTrue(combinationSend) ? PropertyValueConstants.YES_AUTHORIZATION_SIGN : userInfo.getDoctor().getAuthorizeSign();
        try {
            filePath = this.generatePrescriptionFile(userInfo, recom, info, addVO);

            // 调用爱签加盖
            eSignAcSignService.handleOrgSign(recom, filePath);

            recomCreaterService.savePrescriptionFile(recom.getSerialNumber(), filePath, recom.getId(), RecommPrescription.TYPE_UNSIGN);
        } catch (Exception e) {
            log.error("电子签名-生成处方文件失败 doctorId:{}, patientId:{}, recomId:{}", info.getDoctorId(), info.getPatientId(), info.getRecommendId(), e);
        }

        try {
            if (!StringUtils.isBlank(filePath) && info.getDoctorSignStatus() == DrMedicationRecomInfo.DOCTOR_SIGN_STATUS_UNDO) {
                log.info("电子签名-需要签名处方,发起预签署 recomId:{}", recom.getId());
                // 调用电子签名厂商获取签名页链接
                eSginLink = eSignAcSignService.preSign(userInfo.getDoctor().getId(), recom.getId(),
                        STATIC_BASE_PATH + filePath, authorizeSign, recom.getAgencyId());
            }
        } catch (Exception e) {
            log.error("电子签名-发起预签署失败 doctorId:{}, patientId:{}, recomId:{}", info.getDoctorId(), info.getPatientId(), info.getRecommendId(), e);
        }
        return eSginLink;
    }

    /**
     * 生成处方文件
     */

    private String generatePrescriptionFile(RecomUserInfoBO userInfo, MedicationRecom recom, DrMedicationRecomInfo info,
                                            ChineseMedicinePrescriptionAddVO addVO) throws IOException, DocumentException {
        // 文件名： {医生ID}_{患者ID}_{处方编号}.png
        String fileName = recom.getDoctorId() + "_" + recom.getPatientId() + "_" + recom.getSerialNumber() + ".pdf";
        // 文件路径： {basePath}/{医生Id}/{患者Id}_{处方编号}/
        String filePath =
                PREC_BASE_PATH_PREFIX + "/" + recom.getDoctorId() + "/" + recom.getPatientId() + "_" + recom.getSerialNumber() + "/" + fileName;

        // 组装处方对象
        PrescriptionFileService.PrescriptionInfo prescriptionInfo = new PrescriptionFileService.PrescriptionInfo();
        Integer agencyId = recom.getAgencyId();
        prescriptionInfo.setHospitalName(AgencyNewContant.getNameByCode(agencyId, recom.getCreatedAt()));
        prescriptionInfo.setRecomType(recom.getRecomType());
        prescriptionInfo.setDoctorName(info.getDoctorName());
        prescriptionInfo.setDepartmentName(info.getDepartmentName());
        prescriptionInfo.setPharmacistName(info.getPharmacistName());
        prescriptionInfo.setDiagnosis(recom.getDiagnosis());
        prescriptionInfo.setSerialNumber(recom.getSerialNumber());
        prescriptionInfo.setCreatedAt(recom.getCreatedAt());
        prescriptionInfo.setPatientName(info.getPatientName());
        prescriptionInfo.setPatientGender(info.getPatientGender());
        prescriptionInfo.setPatientAge(info.getPatientAge());
        prescriptionInfo.setPatientAgeUnit(info.getPatientAgeUnit());
        List<MedicineDetail> medicineDetails = addVO.getMedicineDetails();
        List<PrescriptionFileService.PrescriptionSku> skus =
                medicineDetails.stream()
                        .map(d -> PrescriptionFileService.PrescriptionSku.builder()
                                .name(d.getName())
                                .gram(d.getDecoctionGram())
                                .build())
                        .collect(Collectors.toList());
        prescriptionInfo.setSkus(skus);
        prescriptionInfo.setSummation(addVO.getSummation());
        prescriptionInfo.setUsage(addVO.getUsage());
        prescriptionInfo.setTaboo(addVO.getTaboo());
        prescriptionInfo.setAdvice(addVO.getAdvice());
        prescriptionInfo.setExhortation();
        prescriptionInfo.setBusinessType(addVO.getPrescriptionBusinessType());
        prescriptionInfo.setPrescriptionName(recom.getRecomName());
        prescriptionInfo.setTotalAmount(BigDecimalUtil.F2Y(recom.getPrescriptionAmount()));
        prescriptionInfo.setPrescriptionNum(recom.getPostsNum());
        String chineseDiagnosis = StrUtil.EMPTY;
        String westernDiagnosis = StrUtil.EMPTY;
        if (ObjectUtil.equals(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue(), addVO.getPrescriptionBusinessType())) {
            List<Diagnosis> diagnoses = addVO.getDiagnoses();
            List<Diagnosis> westernDiagnoses = addVO.getWesternDiagnoses();
            if (CollUtil.isNotEmpty(diagnoses)) {
                chineseDiagnosis = diagnoses.stream().map(Diagnosis::getName).collect(Collectors.joining(","));
            }
            if (CollUtil.isNotEmpty(westernDiagnoses)) {
                westernDiagnosis = westernDiagnoses.stream().map(Diagnosis::getName).collect(Collectors.joining(","));
            }
        }
        prescriptionInfo.setChineseDiagnosis(chineseDiagnosis);
        prescriptionInfo.setWesternDiagnosis(westernDiagnosis);
        prescriptionInfo.setRemark(StrUtil.isEmpty(recom.getRemark()) ? "无" : recom.getRemark());
        PrescriptionInstanceRelation prescriptionInstanceRelation = instanceRelationService.queryByInstanceSn(recom.getSerialNumber());
        if (ObjectUtil.isNotNull(prescriptionInstanceRelation)) {
            prescriptionInfo.setShowPrice(!instanceServicePolicyService.existServicePolicyByInstanceSn(prescriptionInstanceRelation.getParentSn()));
        }
        this.prescriptionFileService.generatePDF(STATIC_BASE_PATH + filePath, prescriptionInfo, agencyId, addVO.getPrescriptionFee());
        return filePath;
    }

    /**
     * 保存处方信息
     */
    private RecomInfoDTO saveRecomInfoHandle(Long recomId, ChineseMedicinePrescriptionAddVO vo, RecomUserInfoBO userInfo) throws BusinessException {

        DrMedicationRecomInfo recomInfo = new DrMedicationRecomInfo();
        recomInfo.setRecommendId(recomId);
        recomInfo.setDoctorId(userInfo.getDoctor().getId());
        recomInfo.setPatientId(Optional.of(userInfo).map(RecomUserInfoBO::getPatient).map(RecomPatientBO::getId).orElse(0L));
        recomInfo.setDoctorName(userInfo.getDoctor().getName());

        recomInfo.setHospitalName(userInfo.getDoctor().getHospitalName());
        recomInfo.setRecordHospitalId(userInfo.getDoctor().getRecordHospitalId());

        recomInfo.setPatientName(vo.getPatientName());
        recomInfo.setPatientGender(vo.getPatientGender());
        recomInfo.setPatientAge(vo.getPatientAge());
        recomInfo.setPatientAgeUnit(vo.getPatientAgeUnit());
        recomInfo.setSendType(userInfo.getDoctor().getAuthorizeSign());

        // 根据阳光化标识设置患者端显示的诊金
        int showPublicFee = DrMedicationRecomInfo.PUBLIC_FEE_NOT_DISPLAY;
        int consultFee = 0;
        int visitFee = 0;
        if (userInfo.getDoctor().getPublic()) {
            showPublicFee = DrMedicationRecomInfo.PUBLIC_FEE_DISPLAY;
            int pointToRMBScale = ConfigUtil.getInt("sysArg.pointToRMBScale"); // 积分兑换比例
            consultFee = SystemConfUtil.getConsultationPoint() * pointToRMBScale;
            visitFee = SystemConfUtil.getVisitServicePoint() * pointToRMBScale;
        }
        recomInfo.setShowPublicFee(showPublicFee);
        recomInfo.setConsultFee(consultFee);
        recomInfo.setVisitFee(visitFee);

        Date date = new Date();
        recomInfo.setCreatedAt(date);
        recomInfo.setCreatedBy("recomSystem");
        recomInfo.setChangedAt(date);
        recomInfo.setChangedBy("recomSystem");

        //获取备案医院
//        RecordHospitalDTO recordHospital = this.remoter.getRecordHospitalById(userInfo.getDoctor().getRecordHospitalId());
        RecordHospitalDTO recordHospital = doctorFeignClient.getRecordHospitalById(userInfo.getDoctor().getRecordHospitalId());
        String recordHospitalName = recordHospital.getName() == null ? "" : recordHospital.getName();
        //获取该医生的一级科室（自定义除外）
        String departmentName = recomCreaterService.getDepartmentName(userInfo, recordHospital);
        recomInfo.setDepartmentName(departmentName == null ? "" : departmentName);
        //设置科室和医院信息，生成处方图片使用
        userInfo.getDoctor().setDepartmentName(departmentName);
        userInfo.getDoctor().setHospitalName(recordHospitalName);

        //药师签名状态不能为空
        recomInfo.setPharmacistSignStatus(DrMedicationRecomInfo.PHARMACIST_SIGN_STATUS_UNDO);
        // 未备案或ODC处方图生成失败(处方单所有商品均为非药品)
        recomInfo.setDoctorSignStatus(DrMedicationRecomInfo.DOCTOR_SIGN_STATUS_UNDO);

        // 获取CRM审核开关设置
        recomUtil.settingCrmConfig(recomInfo, userInfo.getDoctor().getRecordStatus());

        // 自动审核,医生需要签名
        if (recomInfo.getDoctorSignTime() != null && recomInfo.getCheckingDelay() > 0
                && DrMedicationRecomInfo.PHARMACIST_SIGN_CONFIG_ON == recomInfo.getPharmacistSignConfig()
                && DrMedicationRecomInfo.CHECKING_STATUS_IN == recomInfo.getCheckingStatus()
                && DrMedicationRecomInfo.AUDIT_TYPE_AUTO == recomInfo.getCheckingConfig()) {
            // 设置处方药师审核时间
            recomInfo.setPharmacistSignTime(DateUtils.addSeconds(recomInfo.getDoctorSignTime(), recomInfo.getCheckingDelay()));
        }

        // 不审核，医生需签名
        if (recomInfo.getDoctorSignTime() != null && recomInfo.getCheckingDelay() <= 0
                && DrMedicationRecomInfo.PHARMACIST_SIGN_CONFIG_ON == recomInfo.getPharmacistSignConfig()
                && DrMedicationRecomInfo.CHECKING_STATUS_DEF == recomInfo.getCheckingStatus()
                && DrMedicationRecomInfo.AUDIT_TYPE_AUTO == recomInfo.getCheckingConfig()) {
            // 设置处方药师审核时间
            recomInfo.setPharmacistSignTime(DateUtils.addSeconds(recomInfo.getDoctorSignTime(), DrMedicationRecomInfo.DEFAULT_PHARMACIST_SIGN_DELAY));
            recomInfo.setPharmacistSignStatus(DrMedicationRecomInfo.PHARMACIST_SIGN_STATUS_UNDO);
        }

        //***********************************【用户中心ID】********************************************
        recomInfo.setUcPatientId(Optional.ofNullable(vo.getUcPatientId()).orElse(0L));
        recomInfo.setUcDoctorId(vo.getUcDoctorId());

        this.medicationRecomInfoDao.save(recomInfo);

        return RecomInfoDTO.builder().recomInfo(recomInfo).build();
    }

    /**
     * 保存推荐单主记录
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public MedicationRecom saveRecomHandle(Long doctorId, ChineseMedicinePrescriptionAddVO vo, Integer departmentId, Integer agencyId) throws BusinessException {

        // ***********************创建推荐主单记录***********************
        // 校验推荐单外部ext_id是否重复
        MedicationRecom recom = this.medicationRecomDao.getMedicationRecomByExtId(doctorId, vo.getPatientId(), vo.getTimestamp() + "");


        if (recom != null) {
            log.warn("[recom]推荐单外部推荐号已存在,extId=" + vo.getTimestamp() + ",doctorId=" + doctorId + ",patientId=" + vo.getPatientId() + ",extId="
                    + vo.getTimestamp());
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_ALREADY_EXISTS);
        } else {
            List<String> diagnosisList = vo.getDiagnoses().stream().map(t -> t.getName()).collect(Collectors.toList());
            List<String> westernDiagnosisList = Optional.ofNullable(vo.getWesternDiagnoses()).orElse(Collections.emptyList()).stream().map(t -> t.getName()).collect(Collectors.toList());
            if (CollUtil.isNotEmpty(westernDiagnosisList)) {
                diagnosisList.addAll(westernDiagnosisList);
            }
            String diagnosis = recomUtil.getDiagnosisStr(diagnosisList);
            //剂量类型：1 配方颗粒  2 丸剂
            Integer dosageType = ObjectUtil.isNull(vo.getDosageType()) || ObjectUtil.equals(vo.getDosageType(), 0) ? DosageTypeEnum.DISPENSING_GRANULES.getType() : vo.getDosageType();
            String medicineDetail = JSONObject.toJSONString(vo.getMedicineDetails());
            String summation = StrUtil.EMPTY;
            if (ObjectUtil.isNotEmpty(vo.getSummation())) {
                summation = JSONObject.toJSONString(vo.getSummation());
            }
            String usageDosage = JSONObject.toJSONString(vo.getUsage());
            String advice = vo.getAdvice() == null ? StrUtil.EMPTY : vo.getAdvice();
            Integer consultReminder = vo.getConsultReminder() == null ? 0 : vo.getConsultReminder();
            //贴数
            Integer postsNum = vo.getUsage().getPostsNum();
//            BigDecimal prescriptionAmount = vo.getSummation().getPrices().multiply(BigDecimal.valueOf(postsNum)).setScale(2, BigDecimal.ROUND_HALF_UP);

            BigDecimal prescriptionAmount = BigDecimal.ZERO;
            List<MedicineDetail> medicineDetails = vo.getMedicineDetails();
            for (MedicineDetail detail : medicineDetails) {
                //转为毫克
                Integer gram = detail.getDecoctionGram().multiply(new BigDecimal("1000")).intValue();
                prescriptionAmount = prescriptionAmount.add(PrescriptionCalUtil.calChinesePrice(BigDecimalUtil.Y2FDecimal(detail.getGramPrice()), gram, postsNum));
            }
            if (ObjectUtil.equals(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue(), vo.getPrescriptionBusinessType())) {
                prescriptionAmount = Optional.ofNullable(vo.getChinesePrescriptionInfoVO()).map(ChinesePrescriptionInfoVO::getPrice).orElse(BigDecimal.ZERO);
                prescriptionAmount = BigDecimalUtil.Y2FDecimal(prescriptionAmount).multiply(NumberUtil.toBigDecimal(postsNum));
            }
            Integer recomSource = vo.getRecomSource();
            if (recomSource == null) {
                recomSource = 0;
            }
            recom = new MedicationRecom(doctorId, Optional.ofNullable(vo.getPatientId()).orElse(0L), vo.getTimestamp() + "", RecomCreaterServiceImpl.MEDICATION_RECOM_EXPIRATION,
                    MedicationRecom.RECOM_TYPE_MANNUL, ObjectUtil.isNotNull(vo.getRequireId()) ? vo.getRequireId() : 0L, MedicationRecom.FORCE_RECOM_STATUS_NOT_SEND, diagnosis,
                    MedicationRecom.RECOM_TYPE_CHINESE, dosageType, medicineDetail, summation, usageDosage, advice, consultReminder, vo.getTaboo(), postsNum,
                    prescriptionAmount.longValue(), prescriptionAmount.intValue(), agencyId, vo.getPrescriptionName(), recomSource);
            recom.setRefundStatus(RefundStatusEnum.NO_REFUND.getCode());
        }
        //设置处方ID(推荐方, 常用方)
        recom.setPrescriptionId(vo.getPrescriptionId() != null && vo.getPrescriptionId() > 0 ? vo.getPrescriptionId() : vo.getOriginRecom());
        //设置最初来源ID
        recom.setOriginRecom(vo.getOriginRecom());
        int recomSource = Optional.ofNullable(vo.getRecomSource()).orElse(0);

        //设置处方来源
        if (recomSource <= MedicationRecom.RECOM_SOURCE_COMMON || recomSource == MedicationRecom.RECOM_SOURCE_NEW) {
            recom.setPrescriptionSource(vo.getRecomSource());
            //历史处方/续方开具
        } else if (vo.getPrescriptionId() != null) {
            MedicationRecom medicationRecom = medicationRecomDao.getMedicationRecomById(vo.getPrescriptionId());
            recom.setPrescriptionSource(medicationRecom.getPrescriptionSource());
            recom.setOriginRecom(medicationRecom.getOriginRecom() == null ? vo.getPrescriptionId() : medicationRecom.getOriginRecom());
            recom.setPatientProfileId(medicationRecom.getPatientProfileId());
        }

        if (Objects.equals(vo.getIsRegister(), MedicationRecom.IS_REGISTER)) {
            recom.setRecomSource(MedicationRecom.RECOM_SOURCE_REGISTER);
        }

        // 设置推荐单编号
        recom.setSerialNumber(SerialNumberUtil.genRecomNumber(PropertyValueConstants.MEDICATION_RECOM_SERIAL_PRE, departmentId));

        //设置病历数据收集状态
        recom.setCollectStatus(MedicationRecom.COLLECT_STATUS_AGREE);
        recom.setRefundAmount(0l);
        //增加推荐来源记录医生端V3.4.0-新增——by gongbaoqiang 2018-10-16
        recom.setStatus(CommonConstant.DOCTOR_RECOM_STATUS_NOT_BUY);
        recom.setVisiable(Constants.STATUS_NO.byteValue());
        //设置安全用药发送标记医生端 V3.4.0-新增——by wanglin 2018-10-22
        recom.setSafeStatus(MedicationRecom.SAFE_STATUS_DEFAULT);
        recom.setInvalid(MedicationRecom.INVALID_DEFAULT);
        recom.setRefundStatus((byte) 0);
        recom.setIsModify(2);
        recom.setMainComplaint(StringUtils.isNotEmpty(vo.getMainComplaint()) ? vo.getMainComplaint() : "");
        recom.setPharmacyRemark(StringUtils.isNotEmpty(vo.getPharmacyRemark()) ? vo.getPharmacyRemark() : "");
        try {
            recom.setBusinessId(iBsUserDoctorDao.getBussinessIdByDoctorId(doctorId));
        } catch (Exception e) {
            log.error("处方增加代表信息出错：" + e);
        }

//        ********************************【用户中心id】*****************************************
        recom.setUcDoctorId(vo.getUcDoctorId());
        recom.setUcPatientId(Optional.ofNullable(vo.getUcPatientId()).orElse(0L));

        if (recom.getPrescriptionSource() == null) {
            recom.setPrescriptionSource(0);
        }
        recom.setSessionId(Optional.ofNullable(vo.getConsultId()).orElse(0L));
        recom.setRemark(vo.getRemark());
        RevisitRemindInfoBO bo = vo.getRevisitRemindInfo();
        if (bo != null) {
            recom.setNotNeedReserve(Boolean.TRUE.equals(bo.getNotNeedReserve()) ? YesNoEnum.YES.getValue() : YesNoEnum.NO.getValue());
        }

        // 处理就诊人
        recomUtil.checkAndSetPatientProfileId(vo, recom, recom.getUcDoctorId(), recom.getPatientId(), recom.getUcPatientId());

        // 获取当前问诊ID
        //recomUtil.getAndNewConsultIdChinese(recom.getSessionId(), recom, vo);
        recomUtil.getAndNewConsultIdChineseV2(recom.getSessionId(), recom, vo);

        this.medicationRecomDao.save(recom);
        // ***********************创建推荐单详情***********************
        List<MedicationRecomDetail> detailList = new ArrayList<>();
        for (MedicineDetail medicineDetail : vo.getMedicineDetails()) {
            MedicationRecomDetail detail = new MedicationRecomDetail(recom.getId(), null, medicineDetail.getId(), medicineDetail.getName(),
                    null, null, BigDecimalUtil.Y2F(medicineDetail.getDecoctionGram()).intValue(), null, null, null, null,
                    null, null, null, null, null,
                    null, null, null, null, null, "");
            detail.setSalePrice(BigDecimalUtil.Y2F(medicineDetail.getGramPrice()).intValue());
            detailList.add(detail);
        }
        medicationRecomMapper.insertDrMedicationRecomDetailBatch(detailList);

        // ***********************批量保存诊断记录***********************
        saveDiagnosisHandle(recom.getId(), vo);
        return recom;
    }

    private void saveDiagnosisHandle(Long recomId, ChineseMedicinePrescriptionAddVO vo) {
        log.info("批量保存中药处方诊断param:{}", vo.getDiagnoses(), vo.getWesternDiagnoses());
        Long doctorId = vo.getDoctorId();
        List<AddRecomDiagnosisBO> diagnosisBOS = new ArrayList<>();
        List<DiagnosisVO> diagnosisList = this.chineseDiagnosisService.updateCommonDiagnosis(doctorId, vo.getDiagnoses());
        //中医处方可以包含西医诊断
        List<Diagnosis> westernDiagnoses = vo.getWesternDiagnoses();
        for (DiagnosisVO diagnosis : diagnosisList) {
            DiagnosisVO diagnosisVO = new DiagnosisVO(diagnosis.getId(), diagnosis.getName(), DiagnosisVO.TYPE_STANDARD);
            AddRecomDiagnosisBO diagnosisBO = buildRecomDiagnosisBO(recomId, diagnosisVO, DiagnosisConstant.CHINESE_DIAGNOSIS);
            diagnosisBOS.add(diagnosisBO);
        }
        if (CollUtil.isNotEmpty(westernDiagnoses)) {
            for (Diagnosis diagnosis : westernDiagnoses) {
                AddRecomDiagnosisBO diagnosisBO = buildRecomDiagnosisBO(recomId, new DiagnosisVO(diagnosis.getId(), diagnosis.getName(), DiagnosisVO.TYPE_STANDARD), DiagnosisConstant.DIAGNOSIS);
                diagnosisBOS.add(diagnosisBO);
            }
        }
        recomDiagnosisService.batchSaveRecommendDiagnosis(diagnosisBOS);
    }

    private AddRecomDiagnosisBO buildRecomDiagnosisBO(Long recomId, DiagnosisVO diagnosis, Integer diagnosisType) {
        return AddRecomDiagnosisBO.builder()
                .recommendId(recomId)
                .diagnosisId(diagnosis.getId())
                .name(diagnosis.getName())
                .type(0)
                .remark(diagnosis.getRemark())
                .prescriptionType(PrescriptionConstant.PRES_ONLINE)
                .diagnosisType(diagnosisType)
                .build();
    }

    /**
     * 诊断医生检测是否包含非标准诊断
     */
    private void verifyRecomDiagnosis(RecomDoctorBO doctorInfo, List<Diagnosis> diagnoses, boolean check) throws BusinessException {
        if (check) {
            //内部联合开方不校验
            return;
        }
        if (doctorInfo == null) {
            log.warn("[recom]医生信息不存在");
            throw new BusinessException(ExceptionCodes.DOCTOR_NOT_EXIST);
        }
        List<String> diagnosis = diagnoses.stream().map(t -> t.getName()).collect(Collectors.toList());
        //转换
        Set<Long> diagnosisIds = diagnoses.stream().map(Diagnosis::getId).collect(Collectors.toSet());
        List<ChineseDiagnosis> chineseDiagnoses = chineseDiagnosisDao.findByIds(diagnosisIds);
        Map<Long, ChineseDiagnosis> map = chineseDiagnoses.stream().collect(toMap(ChineseDiagnosis::getId, c -> c));
        diagnoses.forEach(d -> {
            d.setName(map.get(d.getId()).getGb21Name());
        });
        if (CollectionUtils.isEmpty(chineseDiagnoses)) {
            log.warn("[recom]诊断医生含有非标准诊断");
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_EXIST_CUSTOMER);
        }
        if (diagnosis.size() > chineseDiagnoses.size()) {
            log.warn("[recom]诊断医生含有非标准诊断");
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_EXIST_CUSTOMER);
        }
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    @Deprecated
    public RecomResultVO saveRecomConfirm(Long doctorId, Long recomId, Boolean force) throws BusinessException {
        // 查询推荐数据
        MedicationRecom recom = this.medicationRecomDao.get(recomId);
        if (recom == null) {
            log.warn("[recom]推荐不存在recomId:{}, doctorId:{}", recomId, doctorId);
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_EXITS);
        }
        // 查询推荐处方信息
        DrMedicationRecomInfo recomInfo = this.medicationRecomInfoDao.getRecomInfoByRecomIdWrite(recomId);
        // 获取医生患者信息(手机)
        RecomUserInfoBO userInfo = this.remoter.getUserInfo(doctorId, recom.getPatientId());
        // 业务逻辑状态校验
        recomUtil.verifyRecomConfirmInfo(recomId, doctorId, recom.getPatientId(), recom.getForceRecom(), force, recomInfo, userInfo);
        recom.setForceRecom(MedicationRecom.FORCE_RECOM_STATUS_SEND);
        if (force != null && force) {
            // 不电子签名-需要签名医生-签名失败，强制推荐
            this.medicationRecomInfoDao.updateDoctorSignStatus(recom.getId(), DrMedicationRecomInfo.DOCTOR_SIGN_STATUS_FAIL, null);
            recom.setForceRecom(MedicationRecom.FORCE_RECOM_STATUS_FORCE_SEND);
        }
        // 同步处方待审核数据
        recomUtil.syncRecomAudit(recom, recomInfo, Boolean.FALSE, StrUtil.EMPTY, Boolean.FALSE);

        // 向IM发送推药消息
        IMSendResultDTO recomSendDTO = this.sendRecomMessage(recom, recomInfo, null);

        // 更新会话表推药标识
        this.remoter.updateConsultSessionRecomFlag(recomSendDTO.getConsultSessionId());

        // 重置推药提醒
        recomUtil.rePurchaseRemindReset(recom.getPatientId());

        recom.setChangedAt(new Date());
        recom.setSessionId(recomSendDTO.getConsultSessionId());
        this.medicationRecomDao.update(recom);
        // 获取诊断信息
        List<DrMedicationRecomDiagnosis> diagnosisByRecomId = this.medicationRecomDiagnosisDao.getRecomDiagnosisByRecomId(recomId);
        List<String> diagnosis = diagnosisByRecomId.stream().map(DrMedicationRecomDiagnosis::getName).collect(Collectors.toList());
        PatientIntelligentLabelUtil.putDiagnosis(doctorId, recom.getPatientId(), diagnosis);

        //添加到购物车
        MedicationRecomBO recomVO = recomCreaterService.getRecomVO(recomId);
        AddCartRecomVO addCartRecomVO = new AddCartRecomVO();
        addCartRecomVO.setId(recomId);
        addCartRecomVO.setDoctorId(recomVO.getDoctorId());
        addCartRecomVO.setPatientId(recomVO.getPatientId());
        addCartRecomVO.setAgencyId(userInfo.getPatient().getAgencyId());
        addCartRecomVO.setType(AddCartRecomVO.CHINESE_TYPE);
        log.info("-------------添加中药处方到购物车--------------------recomId:{}, patientId:{}", recomId, recomVO.getPatientId());
        ib2cFeignClient.addCart(addCartRecomVO);

        //处方数量+1
        Integer source = recom.getRecomSource();
        log.info("--------------进行处方数量加一---------------------");
        if (source != null && source == MedicationRecom.RECOM_SOURCE_RECOMMEND) {
            //推荐方数量加一,新增字段, 前期先加非空判断
            if (recom.getPrescriptionId() != null) {
                prescriptionRecommendMapper.addFrequency(recom.getPrescriptionId());
                log.info("推荐方{}数量+1", recom.getPrescriptionId());
            }
        } else if (source != null && source == MedicationRecom.RECOM_SOURCE_COMMON) {
            //常用方数量加一,新增字段, 前期先加非空判断
            if (recom.getPrescriptionId() != null) {
                drCommonPrescriptionMapper.addChineseFrequency(recom.getPrescriptionId());
                log.info("常用方{}数量+1", recom.getPrescriptionId());
            }
        }

        return new RecomResultVO(recomSendDTO.getSessionId(), recomSendDTO.getMessageId(), recomSendDTO.getSendTime(), recomSendDTO.getBeginTime(),
                recomInfo.getCheckingStatus(), recomSendDTO.getNewSessionFlag(), recomSendDTO.getConsultPayType(),
                recomSendDTO.getConsultSourceType());
    }

    private IMSendResultDTO sendRecomMessage(MedicationRecom recom, DrMedicationRecomInfo recomInfo,
                                             String recordId) throws BusinessException {
        // 读取生成推荐单时校验的发送状态，设置是否发送消息到患者
        boolean sendToPatient = false;
        if (DrMedicationRecomInfo.CHECKING_STATUS_DEF == recomInfo.getCheckingStatus()) {
            sendToPatient = true;
        }
        IMRecomSendDTO recomSend = new IMRecomSendDTO();
        recomSend.setRecommendId(recom.getId());
        recomSend.setRequireId(recom.getRequireId());
        recomSend.setDoctorId(recom.getDoctorId());
        recomSend.setPatientId(recom.getPatientId());

        recomSend.setShowPublicFee(recomInfo.getShowPublicFee());
        recomSend.setConsultFee(recomInfo.getConsultFee());
        recomSend.setVisitFee(recomInfo.getVisitFee());
        recomSend.setSend(sendToPatient);
        List<IMChineseRecomSendItemDTO> recomSendItem = new ArrayList<>();
        String medicineDetail = recom.getMedicineDetail();
        List<MedicineDetail> medicineDetails = JSONObject.parseArray(medicineDetail, MedicineDetail.class);
        for (MedicineDetail detail : medicineDetails) {
            recomSendItem.add(new IMChineseRecomSendItemDTO(detail.getId(), detail.getName(), detail.getDecoctionGram(), detail.getPrice()));
        }
        recomSend.setChineseItems(recomSendItem);
        recomSend.setSummation(JSONObject.parseObject(recom.getSummation(), Summation.class));
        recomSend.setUsage(JSONObject.parseObject(recom.getUsageDosage(), Usage.class));
        recomSend.setTaboo(recom.getTaboo());
        recomSend.setAdvice(recom.getAdvice());

        IMSendResultDTO result = this.remoter.sendRecomMessage(recomSend);
        // 发送完处方后，通知同步处方数据
        //this.remoter.notifySyncRecom(recom.getDoctorId(), recom.getId());

        if (sendToPatient) {

            // 异步请求保存诊疗记录 modified by guoping since 2.18 原先同步到搜索服务改为同步到病例服务
            MedicalRecordBO medicalRecordBO = recomCreaterService.buildSyncMedicalRecordBO(recomInfo, recom);
            medicalRecordBO.setChineseMedicine(1);
//            this.remoter.addPrescriptionRecord(medicalRecordBO);
            emrFeignClient.addMedicalRecord(medicalRecordBO);
            /*
             * 向患者发送短信提醒
             */
            RecomUserInfoBO userDto = this.remoter.getUserInfo(recom.getDoctorId(), recom.getPatientId(), false);
            if (recom.getType() == MedicationRecom.RECOM_TYPE_REQUIRE && userDto.getPatient().getPhone() != null) {
                SMSUtil.asyncSendSMS(userDto.getPatient().getPhone(), SMSUtil.Template.RECOMMEND_REMIND_TO_PATIENT_TEMPLATE,
                        userDto.getDoctor().getHospitalName(), userDto.getDoctor().getDepartmentName(), userDto.getDoctor().getName());
            }
        }

        if (DrMedicationRecomInfo.CHECKING_STATUS_IN == recomInfo.getCheckingStatus()
                && DrMedicationRecomInfo.AUDIT_TYPE_AUTO == recomInfo.getCheckingConfig()) {
            // 若审核中，且延时，则添加自动审核
            //this.recomAuditHandler.waitAudit(recom.getId(), recomInfo.getCheckingDelay());
        }
        return result;
    }

    @Override
    public ChineseMedicinePrescriptionDetailVO detail(Long recommendId, boolean fromPatient) throws BusinessException {
        ChineseMedicinePrescriptionDetailVO prescriptionDetail = new ChineseMedicinePrescriptionDetailVO();
        //推荐单主信息
        MedicationRecom medicationRecom = this.medicationRecomDao.getMedicationRecomById(recommendId);
        if (medicationRecom == null) {
            log.info("推荐单不存在：{}", recommendId);
            throw new BusinessException(ExceptionCodes.RECOM_NOT_EXIST);
        }

        // 设置中药处方审核状态
        RecomAuditLog recomAuditLog = this.recomAuditLogDao.findByRecomId(recommendId);
        if (recomAuditLog != null) {
            prescriptionDetail.setAuditStatus(recomAuditLog.getStatus());
        }

        //临观显示、治疗状态、结算状态
        this.fillPrescriptionDetailVO(prescriptionDetail, medicationRecom);

        List<DiagnosisRecomVO> vos = this.medicationRecomMapperl.getChineseDiagnosisList(recommendId);
        prescriptionDetail.setDiagnosisInfoList(vos);
        // 推荐单编号
        prescriptionDetail.setSerialNumber(medicationRecom.getSerialNumber());
        // 推荐时间
        prescriptionDetail.setRecomTime(medicationRecom.getCreatedAt().getTime());
        // 诊断
        prescriptionDetail.setDiagnosis(medicationRecom.getDiagnosis());
        prescriptionDetail.setRecommendId(recommendId);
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

        List<MedicineDetail> medicineDetails = JSONObject.parseArray(medicationRecom.getMedicineDetail(), MedicineDetail.class);
        prescriptionDetail.setMedicineDetails(medicineDetails);
        //推荐单处方信息
        DrMedicationRecomInfo recomInfo = this.medicationRecomInfoDao.getRecomInfoByRecomId(recommendId);
        //互联网医院Id 1海南，2桐庐
        Integer agencyId = medicationRecom.getAgencyId();
        // 历史处方
        if (recomInfo == null) {
            recomUtil.handleOldPrescription(recomInfo.getDoctorId(), recomInfo.getPatientId(), prescriptionDetail, agencyId, Boolean.TRUE);
        }
        // 新处方
        else {
            recomUtil.handleNewPrescription(recomInfo, prescriptionDetail, agencyId, Boolean.TRUE);
        }
        //小计
        prescriptionDetail.setSummation(JSONObject.parseObject(medicationRecom.getSummation(), Summation.class));

        //暂不处理 中药房小 计、处方详情重新获取
//        mallServicePlus.getMallMedicationDetailAndSummation(medicineDetails, prescriptionDetail.getSummation(), null, medicationRecom.getAgencyId());
        //贴数
        prescriptionDetail.setPostsNum(medicationRecom.getPostsNum());

        //处方价格计算优化
        //处理中药价格
        IChinesePrescriptionPriceStrategy stateStrategy = chinesePrescriptionPriceContext.getStateStrategy(PrescriptionStatusEnum.getDescriptionByCode(medicationRecom.getStatus()));
        ChinesePrescriptionDetailDTO chinesePrescriptionDetailDTO = stateStrategy.buildChinesePrescriptionPrice(medicationRecom);
        prescriptionDetail.setMedicineDetails(chinesePrescriptionDetailDTO.getMedicineDetails());
        prescriptionDetail.setSummation(chinesePrescriptionDetailDTO.getSummation());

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
        //服用禁忌
        prescriptionDetail.setTaboo(medicationRecom.getTaboo());
        //医嘱
        prescriptionDetail.setAdvice(medicationRecom.getAdvice());
        //药房备注
        prescriptionDetail.setPharmacyRemark(medicationRecom.getPharmacyRemark());
        prescriptionDetail.setRemark(medicationRecom.getRemark());
        //病症描述
        prescriptionDetail.setMainComplaint(medicationRecom.getMainComplaint());
        //患者id
        prescriptionDetail.setPatientId(medicationRecom.getPatientId());
        prescriptionDetail.setStatus(medicationRecom.getStatus());
        //计量类型
        prescriptionDetail.setDosageType(medicationRecom.getDosageType());
        prescriptionDetail.setPrescriptionName(medicationRecom.getRecomName());
        //剂量类型
        prescriptionDetail.setDosageTypeStr(DosageTypeEnum.getNameByType(prescriptionDetail.getDosageType()));
        PrescriptionInstanceRelation relation = instanceRelationService.queryByInstanceId(medicationRecom.getId());
        if (ObjectUtil.isNotNull(relation) && ObjectUtil.equals(relation.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
            prescriptionDetail.setMedicineDetails(Collections.emptyList());
            prescriptionDetail.setInstanceBusinessType(relation.getInstanceBusinessType());
            List<DiagnosisRecomVO> diagnosisInfoByType = medicationRecomMapperl.getDiagnosisInfoByType(recommendId, DiagnosisConstant.DIAGNOSIS);
            prescriptionDetail.setWesternDiagnosis(diagnosisInfoByType);
            prescriptionDetail.setInstanceNum(relation.getInstanceNum());
            prescriptionDetail.setPrescriptionAmount(BigDecimalUtil.F2Y(medicationRecom.getPrescriptionAmount()));
/*            List<PrescriptionVO> prescriptionVOS = prescriptionService.queryPrescriptionInfoByPrescriptionSns(Lists.newArrayList(relation.getPrescriptionSn()));
            if (CollectionUtil.isNotEmpty(prescriptionVOS)) {
                UsageDosageVO usageDosage = prescriptionVOS.iterator().next().getUsageDosage();
                Usage usage = JSONObject.parseObject(medicationRecom.getUsageDosage(), Usage.class);
                usage.setMode(usage.getMode() + usageDosage.getUsageMethodRemark());
                usage.setTakeTime(usage.getTakeTime() + usageDosage.getUsageTimeRemark());
                usage.setUseQuantityUnit(usage.getUseQuantityUnit() + usageDosage.getUseQuantityUnitRemark());
                usage.setMedicationFrequency(usage.getMedicationFrequency() + usageDosage.getMedicationFrequencyRemark());
                prescriptionDetail.setUsage(usage);
            }*/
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

        // 设置联合处方标识
        QuerySimpleByInstanceIdRequest querySimpleByInstanceIdRequest = QuerySimpleByInstanceIdRequest.builder().prescriptionInstanceIdList(Lists.newArrayList(recommendId)).build();
        List<PrescriptionSimpleInstanceBO> prescriptionSimpleInstanceBOList = instanceRelationService.queryAllSimpleByInstanceId(querySimpleByInstanceIdRequest);
        String parentInstanceSn = CollectionUtil.isNotEmpty(prescriptionSimpleInstanceBOList) ? prescriptionSimpleInstanceBOList.get(0).getParentSn() : null;
        if (StrUtil.isNotBlank(parentInstanceSn) && parentInstanceSn.startsWith(PropertyValueConstants.UNITE_PRESCRIPTION_SN_PRE)) {
            prescriptionDetail.setParentInstanceSn(parentInstanceSn);
        }

/*        if (ObjectUtil.equals(UserUtil.getRole(), AccountTypeEnum.DOCTOR.getValue())) {
            //医生端app更新后不展示价格
            if (newIncomeModeProperties.checkNewIncomeModeVersion()) {
                prescriptionDetail.setPrescriptionAmount(null);
            }
        } else if (ObjectUtil.equals(UserUtil.getRole(), AccountTypeEnum.PATIENT.getValue())) {
            prescriptionDetail.setPrescriptionAmount(null);
        }*/
        prescriptionDetail.setLogoPath(prescriptionLogoUrl);

        // 处理就诊人
        prescriptionDetail.setUcPatientId(medicationRecom.getUcPatientId());
        prescriptionDetail.setPatientProfileId(medicationRecom.getPatientProfileId());
        prescriptionDetail.setPatientProfileCommonVO(recomUtil.selectAndGetPatientProfileCommonVO(medicationRecom.getUcPatientId(), medicationRecom.getPatientProfileId(), null));

        return prescriptionDetail;
    }

    /**
     * 线上处方详情填充
     * 临观显示、治疗状态、结算状态
     * new
     */
    private void fillPrescriptionDetailVO(ChineseMedicinePrescriptionDetailVO prescriptionDetail, MedicationRecom medicationRecom) {
        ClinicalObservationInfoVO clinicalObservationInfoVO = Optional.ofNullable(activityRecordMapper.getClinicalObservationInfoVOByRecommendId(medicationRecom.getId()))
                .orElse(new ClinicalObservationInfoVO());
        prescriptionDetail.setActivityFlag(clinicalObservationInfoVO.getActivityFlag())
                .setCureStatus(clinicalObservationInfoVO.getCureStatus())
                .setAccountStatus(clinicalObservationInfoVO.getAccountStatus());
        //临观增加观察量表和观察检查单
        if (YesNoEnum.isYes(prescriptionDetail.getActivityFlag())) {
            //线下量表数量
            Integer surveyCount = doctorFeignClient.getSurveyCount(medicationRecom.getId(), YesNoEnum.YES.getValue());
            log.info("活动处方量表数量：{}", surveyCount);
            prescriptionDetail.setObserveScale(surveyCount > 0 ? 1 : 0)
                    .setObserveCheckList(emrFeignClient.getCheckListIfUpload(medicationRecom.getSerialNumber()));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void initDetail() {
        Long count = medicationRecomDao.getCountByRecomType(ChineseConstant.CHINESE);
        int size = (int) (count / pageSize);
        if (count % pageSize != 0) {
            size += 1;
        }
        int pageNo = 1;
        for (int i = 0; i < size; i++) {
            Page<MedicationRecom> medicationRecoms = medicationRecomDao.getMedicationRecomByRecomType(pageNo, pageSize, ChineseConstant.CHINESE);
            if (medicationRecoms.getTotalCount() > 0) {
                List<MedicationRecomDetail> detailList = new ArrayList<>();
                List<MedicationRecom> records = medicationRecoms.getResult();
                Set<Long> recomIdSet = records.stream().map(MedicationRecom::getId).collect(Collectors.toSet());
                List<MedicationRecomDetail> details = medicationRecomDetailDao.getDetailsByRecomIds(recomIdSet);
                Map<Long, List<MedicationRecomDetail>> detailMap = details.stream().collect(Collectors.groupingBy(MedicationRecomDetail::getRecommendId));
                for (MedicationRecom record : records) {
                    List<MedicationRecomDetail> medicationRecomDetails = detailMap.get(record.getId());
                    if (CollectionUtils.isEmpty(medicationRecomDetails)) {
                        List<MedicineDetail> medicineDetails = JSONObject.parseArray(record.getMedicineDetail(), MedicineDetail.class);
                        for (MedicineDetail medicineDetail : medicineDetails) {
                            MedicationRecomDetail detail = new MedicationRecomDetail(record.getId(), null, medicineDetail.getId(), medicineDetail.getName(),
                                    null, null, BigDecimalUtil.Y2F(medicineDetail.getDecoctionGram()).intValue(), null, null, null, null,
                                    null, null, null, null, null,
                                    null, null, null, null, null, "");
                            detail.setSalePrice(BigDecimalUtil.Y2F(medicineDetail.getGramPrice()).intValue());
                            detailList.add(detail);
                        }
                    }
                }
                if (CollectionUtils.isNotEmpty(detailList)) {
                    medicationRecomMapper.insertDrMedicationRecomDetailBatch(detailList);
                }
            }
            pageNo += 1;
        }
    }

    //发送中药处方im消息-v2
    private String sendRecomImMessage(MedicationRecom recom, DrMedicationRecomInfo recomInfo, Boolean unionSend) throws BusinessException {
        // 读取生成推荐单时校验的发送状态，设置是否发送消息到患者
        boolean sendToPatient = false;
        if (DrMedicationRecomInfo.CHECKING_STATUS_DEF == recomInfo.getCheckingStatus()) {
            sendToPatient = true;
        }

        MsgVO msgVO = null;
        if (BooleanUtil.isTrue(unionSend)) {
            //聚合开方消息不发送IM
            return StrUtil.EMPTY;
        }

        if (PatientUtils.checkPatientIdExist(recom.getPatientId())) {
            msgVO = instanceRelationService.sendWesternPreInstanceInReviewImMsg(recom, recomInfo);
        }

        if (sendToPatient) {
            // 异步请求保存诊疗记录 modified by guoping since 2.18 原先同步到搜索服务改为同步到病例服务
            MedicalRecordBO medicalRecordBO = recomCreaterService.buildSyncMedicalRecordBO(recomInfo, recom);
            medicalRecordBO.setChineseMedicine(1);
            emrFeignClient.addMedicalRecord(medicalRecordBO);
            /*
             * 向患者发送短信提醒
             */
            RecomUserInfoBO userDto = this.remoter.getUserInfo(recom.getDoctorId(), recom.getPatientId(), false);
            if (recom.getType() == MedicationRecom.RECOM_TYPE_REQUIRE && userDto.getPatient().getPhone() != null) {
                SMSUtil.asyncSendSMS(userDto.getPatient().getPhone(), SMSUtil.Template.RECOMMEND_REMIND_TO_PATIENT_TEMPLATE,
                        userDto.getDoctor().getHospitalName(), userDto.getDoctor().getDepartmentName(), userDto.getDoctor().getName());
            }
        }
        return Optional.ofNullable(msgVO).map(MsgVO::getMsgId).orElse(StrUtil.EMPTY);
    }

    /**
     * 最新中药开方【bookmark】
     *
     * @param param
     * @return
     * @throws BusinessException
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public RecomResultVO saveRecomConfirmIm(ChineseMedicinePrescriptionVO param) throws BusinessException {
        // 查询推荐数据
        MedicationRecom recom = this.medicationRecomDao.get(param.getRecomId());
        log.info("发送中药处方param:{}, recom:{}", param, JSONObject.toJSONString(recom));
        if (recom == null) {
            log.warn("[recom]推荐不存在recomId:{}, doctorId:{}", recom.getId(), recom.getDoctorId());
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_EXITS);
        }

        if (null == param.getConsultId() && recom.getPatientId() > 0) {
            String consultKey = RedisKeyGenerator.genConsultKey(recom.getUcDoctorId(), recom.getUcPatientId());
            String consultId = RedisUtils.hget(consultKey, ConsultConstant.CONSULT_ID_KEY);
            if (null != consultId) {
                param.setConsultId(Long.valueOf(consultId));
            }
        }
        Long recomId = recom.getId();
        Long doctorId = recom.getDoctorId();
        // 查询推荐处方信息
        DrMedicationRecomInfo recomInfo = this.medicationRecomInfoDao.getRecomInfoByRecomIdWrite(recomId);
        // 获取医生患者信息(手机)
        RecomUserInfoBO userInfo = this.remoter.getUserInfo(doctorId, recom.getPatientId());
        // 业务逻辑状态校验
        recomUtil.verifyRecomConfirmInfo(recomId, doctorId, recom.getPatientId(), recom.getForceRecom(), param.getForce(), recomInfo, userInfo);
        log.info("发送中药处方增加审核记录 recomId:{}", recomId);
        recomUtil.addRecomAudit(recom, recomInfo);
        recom.setForceRecom(MedicationRecom.FORCE_RECOM_STATUS_SEND);
        if (param.getForce()) {
            // 不电子签名-需要签名医生-签名失败，强制推荐
            this.medicationRecomInfoDao.updateDoctorSignStatus(recomId, DrMedicationRecomInfo.DOCTOR_SIGN_STATUS_UNDO, null);
            recom.setForceRecom(MedicationRecom.FORCE_RECOM_STATUS_FORCE_SEND);
            recomUtil.recomSignWarningMsg(doctorId, recomId);
        }
        CrmRecomSettingVO settingVO = recomSettingFunc.getSetting();

        Date now = DateUtil.getCurrentDate();
        // 设置处方过期时间
        int randomCheckTime = recommendConfigProperties.getRecomAuditTime();
        recom.setExpireAt(cn.hutool.core.date.DateUtil.offsetSecond(now, newIncomeModeProperties.getPrescriptionNewExpireTimeSecond() + randomCheckTime));

        String messageId;
        if (Objects.isNull(param.getAutoRequire()) || !param.getAutoRequire()) {
            // IM发送处方待审核消息
            messageId = this.sendRecomImMessage(recom, recomInfo, param.getNoNeedAudit());
        } else {
            messageId = StrUtil.EMPTY;
        }


        if (CrmRecomSettingVO.AUDIT_TYPE_AUTO.equals(settingVO.getAudit())) {
            if (BooleanUtil.isTrue(param.getNoNeedAudit())) {
                log.info("关联中药协定方内部调用发送recomId:{}", recomId);
                recomUtil.syncRecomAudit(recom, recomInfo, param.getNoNeedAudit(), messageId, param.getAutoRequire());
            } else {
                //时间短会出现事务问题
                ThreadPoolUtil.schedule(() -> {
                    transactionUtil.transactWithoutResult(s -> {
                        try {
                            //处方实例审核通过消息(联合处方聚合消息，不发送)
                            recomUtil.syncRecomAudit(recom, recomInfo, param.getNoNeedAudit(), messageId, param.getAutoRequire());
                        } catch (BusinessException e) {
                            log.error("异步延时发送中药处方异常,recomId:{}", recomId, e);
                        }
                    });
                }, randomCheckTime, TimeUnit.SECONDS);
            }
        }
        //返回vo
        RecomResultVO recomRecordVO = new RecomResultVO();
        recomRecordVO.setMessageId(messageId);
        recomRecordVO.setSessionId(String.valueOf(param.getConsultId()));

        // 重置推药提醒
        recomUtil.rePurchaseRemindReset(recom.getPatientId());
        recom.setChangedAt(new Date());

        Long consultId = Objects.nonNull(recom.getSessionId()) ? recom.getSessionId() : param.getConsultId();
        recom.setSessionId(consultId);
//        Assert.isTrue(Objects.nonNull(recom.getSessionId()) && recom.getSessionId() != 0, () -> new com.drstrong.health.common.exception.BusinessException("获取问诊信息失败"));

        recom.setRecomType(MedicationRecom.RECOM_TYPE_CHINESE);
        this.medicationRecomDao.update(recom);
        PrescriptionInstanceRelation prescriptionInstanceRelation = instanceRelationService.queryByInstanceSn(recom.getSerialNumber());
        //更新中药续方状态
        updateChineseRequireApplyStatus(recom.getRequireId(), param, prescriptionInstanceRelation.getParentSn());

        // 获取诊断信息
        List<DrMedicationRecomDiagnosis> diagnosisByRecomId = this.medicationRecomDiagnosisDao.getRecomDiagnosisByRecomId(recomId);
        List<String> diagnosis = diagnosisByRecomId.stream().map(DrMedicationRecomDiagnosis::getName).collect(Collectors.toList());
        PatientIntelligentLabelUtil.putDiagnosis(doctorId, recom.getPatientId(), diagnosis);

        // 2.2.1 保存诊断历史记录
        historyDiagnosisService.saveDrHistoryDiagnosis(doctorId, recomInfo.getUcDoctorId()
                , diagnosisByRecomId, MedicationRecom.RECOM_TYPE_CHINESE, recom.getSerialNumber());
        recomUtil.saveTreatmentServiceFeeSettingLogAddRequest(recomId, recom.getSessionId());


        PendingProcessingAmrVO pendingProcessingAmrVO = recomUtil.updateAdvanceMedicalRecordState(prescriptionInstanceRelation);
        recomRecordVO.setPendingProcessingAmrVO(pendingProcessingAmrVO);
        return recomRecordVO;
    }

    /**
     * 校验医生是否修改推荐处方模板
     *
     * @param details
     * @param medicationRecom
     * @return
     */
    public boolean checkDrIfModifyPrescriptionRecom(List<MedicationRecomDetail> details, MedicationRecom medicationRecom) {
        Map<Long, Integer> medicationRecomDetailMap = details.stream().collect(toMap(MedicationRecomDetail::getSkuId, t -> t.getQuantity()));
        List<PrescriptionRecomDetail> prescriptionRecomDetails = prescriptionRecommendMapper.getDetailsByRecomId(medicationRecom.getOriginRecom());
        Map<Long, PrescriptionRecomDetail> prescriptionRecomDetail = prescriptionRecomDetails.stream().collect(toMap(PrescriptionRecomDetail::getMedicineId, t -> t));
        Map<Long, MedicationRecomDetail> medicationRecomDetail = details.stream().collect(toMap(MedicationRecomDetail::getSkuId, t -> t));
        Map<Long, Integer> prescriptionRecomDetailMap = new HashMap<>();
        if (Objects.equals(medicationRecom.getRecomType(), MedicationRecom.RECOM_TYPE_WESTERN)) {
            prescriptionRecomDetailMap = prescriptionRecomDetails.stream().collect(toMap(PrescriptionRecomDetail::getMedicineId, t -> t.getMedicineNum()));
        } else {
            prescriptionRecomDetailMap = prescriptionRecomDetails.stream().collect(toMap(PrescriptionRecomDetail::getMedicineId, t -> t.getMedicineGrams().multiply(BigDecimal.valueOf(100)).intValue()));
        }

        List<DrAddDrugsBO> addDrugsList = new ArrayList<>();
        List<DrDeleteDrugsBO> deleteDrugsList = new ArrayList<>();
        List<DrUpdateDrugsBO> updateDrugsList = new ArrayList<>();
        for (Map.Entry<Long, Integer> mMap : medicationRecomDetailMap.entrySet()) {
            Integer medicationRecomDetailMapValue = mMap.getValue() == null ? 0 : mMap.getValue();
            Integer prescriptionRecomDetailMapValue = prescriptionRecomDetailMap.get(mMap.getKey()) == null ? 0 : prescriptionRecomDetailMap.get(mMap.getKey());
            //推荐模板中不存在的商品，医生自己新增
            if (prescriptionRecomDetailMapValue == 0) {
                DrAddDrugsBO drAddDrugs = new DrAddDrugsBO();
                drAddDrugs.setSkuId(mMap.getKey());
                drAddDrugs.setQuantity(medicationRecomDetailMapValue);
                drAddDrugs.setSkuName(medicationRecomDetail.get(mMap.getKey()).getName());
                addDrugsList.add(drAddDrugs);
            }
            //推荐模板包含，药品数量改变
            if (!medicationRecomDetailMapValue.equals(prescriptionRecomDetailMapValue) && prescriptionRecomDetailMapValue != 0) {
                DrUpdateDrugsBO drUpdateDrugs = new DrUpdateDrugsBO();
                drUpdateDrugs.setSkuId(mMap.getKey());
                drUpdateDrugs.setQuantity(prescriptionRecomDetailMapValue);
                drUpdateDrugs.setUpdateQuantity(medicationRecomDetailMapValue);
                drUpdateDrugs.setSkuName(prescriptionRecomDetail.get(mMap.getKey()).getMedicineName());
                updateDrugsList.add(drUpdateDrugs);
            }
        }
        //推荐处方模板中的药品，在开方中不存在，则被医生删除
        for (Map.Entry<Long, Integer> pMap : prescriptionRecomDetailMap.entrySet()) {
            if (medicationRecomDetailMap.get(pMap.getKey()) == null) {
                DrDeleteDrugsBO drDeleteDrugs = new DrDeleteDrugsBO();
                drDeleteDrugs.setSkuId(pMap.getKey());
                drDeleteDrugs.setQuantity(pMap.getValue());
                drDeleteDrugs.setSkuName(prescriptionRecomDetail.get(pMap.getKey()).getMedicineName());
                deleteDrugsList.add(drDeleteDrugs);
            }
        }
        DrModifyPrescriptionRecomLog log = new DrModifyPrescriptionRecomLog();
        log.setRecomId(medicationRecom.getId());
        log.setPrescriptionRecomId(medicationRecom.getOriginRecom());
        boolean modify = true;
        if (addDrugsList.isEmpty() && deleteDrugsList.isEmpty() && !updateDrugsList.isEmpty()) {
            modify = updateDrugsList.stream().filter(s -> s.getUpdateQuantity() > s.getQuantity()).collect(Collectors.toList()).isEmpty() ? true : false;
        }
        if (addDrugsList.size() > 0) {
            log.setAddDrugs(JSONArray.parseArray(JSON.toJSONString(addDrugsList)).toString());
        }
        if (deleteDrugsList.size() > 0) {
            log.setDeleteDrugs(JSONArray.parseArray(JSON.toJSONString(deleteDrugsList)).toString());
        }
        if (updateDrugsList.size() > 0) {
            log.setUpdateDrugs(JSONArray.parseArray(JSON.toJSONString(updateDrugsList)).toString());
        }
        if ((addDrugsList.size() > 0 || deleteDrugsList.size() > 0 || updateDrugsList.size() > 0) && modify) {
            Integer result = drModifyPrescriptionRecomLogMapper.insert(log);
            return result > 0;
        }
        return false;
    }

    public void sendChineseImMessage(RecomEsignDTO recomEsignDTO) {
        MedicationRecom recom = recomEsignDTO.getRecom();
        Boolean combinationSend = recomEsignDTO.getCombinationSend();
        Boolean externalCombinationSend = recomEsignDTO.getAddVO().getExternalCombinationSend();

        Boolean noNeedAudit = Optional.ofNullable(recomEsignDTO.getAddVO()).map(ChineseMedicinePrescriptionAddVO::getNoNeedAudit).orElse(null);
        RequestAttributes attributes = RequestContextHolderUtil.getRequestAttributes();
        ThreadPoolUtil.execute(() -> {
            try {
                RequestContextHolder.setRequestAttributes(attributes);
                String consultKey = RedisKeyGenerator.genConsultKey(recom.getUcDoctorId(), recom.getUcPatientId());
                String sessionId = RedisUtils.hget(consultKey, ConsultConstant.CONSULT_ID_KEY);
                Long consultId = null;
                if (StringUtils.isNotEmpty(sessionId)) {
                    consultId = Long.valueOf(sessionId);
                }
                ChineseMedicinePrescriptionVO vo = new ChineseMedicinePrescriptionVO();
                vo.setConsultId(consultId);
                vo.setRecomId(recom.getId());
                vo.setDoctorId(recom.getDoctorId());
                vo.setForce(false);
                vo.setMedicationRecom(recom);
                vo.setAuthorizeSign(PropertyValueConstants.YES_AUTHORIZATION_SIGN);
                vo.setCombinationSend(combinationSend);
                vo.setExternalCombinationSend(externalCombinationSend);
                vo.setNoNeedAudit(noNeedAudit);
                vo.setAutoRequire(recomEsignDTO.getAutoRequire());
                chineseMedicinePrescriptionService.saveRecomConfirmIm(vo);
            } catch (Exception e) {
                log.warn("免签开方异常 recomId:{}", recom.getId(), e);
            } finally {
                RequestContextHolder.resetRequestAttributes();
            }
        });
    }

    @Override
    public PharmacyRemarkVO getPharmacyRemark(Long ucDoctorId) throws BusinessException {
        PharmacyRemarkVO vo = new PharmacyRemarkVO();
        if (null == ucDoctorId) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        Integer status = doctorFeignClient.getPharmacyRemarkSwitchStatus(ucDoctorId);
        vo.setSwitchStatus(status);
        MedicationRecom medicationRecom = medicationRecomMapper.selectOne(
                Wrappers.<MedicationRecom>lambdaQuery().eq(MedicationRecom::getUcDoctorId, ucDoctorId)
                        .eq(MedicationRecom::getRecomType, MedicationRecom.RECOM_TYPE_CHINESE)
                        .orderByDesc(MedicationRecom::getId).last("limit 1")
        );
        if (null != medicationRecom) {
            vo.setPharmacyRemark(medicationRecom.getPharmacyRemark());
        }
        return vo;
    }

    @Override
    public Map<Long, Integer> getMedicineValidByIds(List<Long> medicineIds) throws BusinessException {
        if (CollectionUtils.isEmpty(medicineIds)) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        Map<Long, Integer> result = new HashMap<>();
//        List<MedicineDetailBO> medicineDetailBOList = b2cFeignClient.getValidByIds(medicineIds);
        List<MedicineDetailBO> medicineDetailBOList = b2cFeignClient.getValidByIdsMall(medicineIds, null, UserUtil.getUserId());
        List<Long> validIds = !CollectionUtils.isEmpty(medicineDetailBOList) ? medicineDetailBOList.stream().map(MedicineDetailBO::getId).collect(Collectors.toList()) : new ArrayList<>();
        medicineIds.forEach(s -> {
            result.put(s, validIds.contains(s) ? CHINESE_MEDICATION_VALID_STATUS : CHINESE_MEDICATION_INVALID_STATUS);
        });
        return result;
    }

    /**
     * 记录医生用药声明
     *
     * @param addVO 参数
     * @author liuqiuyi
     * @date 2022/12/9 15:52
     */
    @Override
    public void sendUseMedicineStatementMsg(ChineseMedicinePrescriptionAddVO addVO, Long recomId) {
        Map<String, String> contentMaps = new HashMap<>(16);
        contentMaps.put("recomId", recomId.toString());
        contentMaps.put("ucDoctorId", addVO.getUcDoctorId().toString());
        contentMaps.put("doctorId", addVO.getDoctorId().toString());
        contentMaps.put("doctorName", addVO.getDoctorName());
        contentMaps.put("patientId", addVO.getPatientId().toString());
        contentMaps.put("ucPatientId", addVO.getUcPatientId().toString());
        contentMaps.put("patientName", addVO.getPatientName());
        contentMaps.put("useMedicineStatement", addVO.getUseMedicineStatement());
        contentMaps.put("createTime", DateUtil.getCurrentFormatDateTime());

        HealthLog healthLog = HealthLog.builder()
                .source(HealthLogConstant.DOCTOR_USE_MEDICINE_STATEMENT)
                .tag(mqTopicConfig.getTaxLogTag())
                .businessId(recomId.toString())
                .createdBy(addVO.getDoctorName())
                .createdById(addVO.getUcDoctorId().toString())
                .uploaderType(OperateTypeEnum.DOCTOR.getCode())
                .createdAt(new Date())
                .contentMaps(contentMaps)
                .build();
        String content = JSONUtil.toJsonStr(healthLog);

        BaseMessage baseMessage = new BaseMessage();
        baseMessage.setContent(content);
        baseMessage.setMessageId(IdWorker.get32UUID());

        mqMessageHandler.sendMsg(mqTopicConfig.getTaxLogTopic(), mqTopicConfig.getTaxLogTag(), baseMessage);
    }

    /**
     * 中药开方前的数据校验
     *
     * @param medicineSaveCheckRequest 入参
     * @return 校验结果
     * @author liuqiuyi
     * @date 2022/12/19 10:35
     */
    @Override
    public ChineseMedicineSaveCheckResultVO chineseMedicineSaveCheck(ChineseMedicineSaveCheckRequest medicineSaveCheckRequest) {
        Assert.notNull(medicineSaveCheckRequest, () -> new BusinessException(500, "入参不能为空"));
        Assert.notEmpty(medicineSaveCheckRequest.getMedicineGramInfoList(), () -> new BusinessException(500, "开具的药材信息不能为空"));
        log.info("invoke chineseMedicineSaveCheck() param:{}", JSONUtil.toJsonStr(medicineSaveCheckRequest));
        Long ucDoctorId = UserUtil.getUserId();
        List<ChineseMedicineSaveVO> chineseMedicineSaveVOList = medicineSaveCheckRequest.getMedicineGramInfoList();
        Map<Long, BigDecimal> medicineIdGramMap = chineseMedicineSaveVOList.stream().collect(toMap(ChineseMedicineSaveVO::getMedicineId, ChineseMedicineSaveVO::getGram, (v1, v2) -> v1));
        List<Long> medicineIds = Lists.newArrayList(medicineIdGramMap.keySet());
        // 1.获取未下架的药材信息
        List<MedicineDetailBO> medicineDetailBOList = b2cFeignClient.getValidByIdsMall(medicineIds, null, UserUtil.getUserId());
        Set<Long> upMedicineIdList = Optional.ofNullable(medicineDetailBOList).orElse(Lists.newArrayList()).stream().map(MedicineDetailBO::getId).collect(Collectors.toSet());
        // 筛选出已下架的药材id
        Set<Long> downMedicineIdList = medicineIds.stream().filter(id -> !upMedicineIdList.contains(id)).collect(Collectors.toSet());
        // 去除掉已下架药材后，在查询库存不足的情况
        chineseMedicineSaveVOList.removeIf(chineseMedicineSaveVO -> downMedicineIdList.contains(chineseMedicineSaveVO.getMedicineId()));

        // 2.校验库存不足的药材信息
        chineseMedicineSaveVOList.forEach(chineseMedicineSaveVO -> chineseMedicineSaveVO.setGram(BigDecimalUtil.g2mgAsBigDecimal(chineseMedicineSaveVO.getGram())));
        Set<Long> noStockMedicineIdList = checkStockIsOk(chineseMedicineSaveVOList, ucDoctorId);

        // 3.筛选出未按照倍数开具的
        Set<Long> dosageMedicineIdList = Sets.newHashSet();
        // 调用远端接口获取有倍数限制的药材
        Map<Long, Integer> medicineIdDosageValueMap = mallServicePlus.queryAllDosage(UserUtil.getUserId());
        medicineIdGramMap.forEach((medicineId, gram) -> {
            if (!medicineIdDosageValueMap.containsKey(medicineId)) {
                return;
            }
            // 如果药材已经下架，或者没有库存，则不需要进行倍数校验
            if (downMedicineIdList.contains(medicineId) || noStockMedicineIdList.contains(medicineId)) {
                return;
            }
            Integer dosageValue = medicineIdDosageValueMap.get(medicineId);
            BigDecimal[] bigDecimals = gram.divideAndRemainder(NumberUtil.toBigDecimal(dosageValue));
            if (NumberUtil.equals(bigDecimals[1], BigDecimal.ZERO)) {
                // 余数为 0,表示是按照倍数开具
                return;
            }
            dosageMedicineIdList.add(medicineId);
        });
        Set<ChineseMedicineSaveCheckResultVO.ChineseMedicineConflict> chineseMedicineConflictList = chineseMedicineConflictService.chineseMedicineConflictDetail(chineseMedicineSaveVOList);
        return new ChineseMedicineSaveCheckResultVO(downMedicineIdList, dosageMedicineIdList, noStockMedicineIdList, chineseMedicineConflictList);
    }

    /**
     * 进行开方前的库存校验
     * <p> 请自行将单位转换为 毫克 </>
     *
     * @param chineseMedicineSaveVOList 药材id和克数
     * @return 库存不足的药材
     * @author liuqiuyi
     * @date 2022/12/20 16:19
     */
    @Override
    public Set<Long> checkStockIsOk(List<ChineseMedicineSaveVO> chineseMedicineSaveVOList, Long ucDoctorId) {
        if (CollectionUtil.isEmpty(chineseMedicineSaveVOList)) {
            return Sets.newHashSet();
        }
        // 1.获取医生所属的互联网医院id
        Long storeId = mallServicePlus.getStoreIdByDoctorId(ucDoctorId);
        // 2.获取店铺默认的配送优先级
        List<Long> storeDefaultDeliveryList = mallServicePlus.getStoreDefaultDelivery(storeId);
        // 3.获取店铺下sku所属供应商的库存
        Set<Long> medicineIdList = chineseMedicineSaveVOList.stream().map(ChineseMedicineSaveVO::getMedicineId).collect(Collectors.toSet());
        Map<Long, Map<Long, BigDecimal>> supplierIdMedicineIdStockNumMap = mallServicePlus.queryStoreSku(storeId, medicineIdList, storeDefaultDeliveryList);
        if (CollectionUtil.isEmpty(supplierIdMedicineIdStockNumMap)) {
            log.info("药材未找到符合要求的供应商，店铺id：{}，药材id为：{}，店铺的默认配送供应商为：{}", storeId, medicineIdList, storeDefaultDeliveryList);
            return medicineIdList;
        }
        // 4.循环筛选出没有库存的
        Set<Long> noStockMedicineIdList = Sets.newHashSet();
        Iterator<Map.Entry<Long, Map<Long, BigDecimal>>> entryIterator = supplierIdMedicineIdStockNumMap.entrySet().iterator();
        while (entryIterator.hasNext()) {
            Map.Entry<Long, Map<Long, BigDecimal>> entry = entryIterator.next();

            Map<Long, BigDecimal> medicineIdStockNumMap = entry.getValue();
            chineseMedicineSaveVOList.forEach(chineseMedicineSaveVO -> {
                // 如果供应商下没有这个药材的库存信息，或者需要的库存大于实际库存
                if (!medicineIdStockNumMap.containsKey(chineseMedicineSaveVO.getMedicineId()) || NumberUtil.isGreater(chineseMedicineSaveVO.getGram(), medicineIdStockNumMap.get(chineseMedicineSaveVO.getMedicineId()))) {
                    log.info("需要开具的药材库存不足。开具的药材信息：{}，供应商id为：{}，供应商库存信息为：{}", JSON.toJSONString(chineseMedicineSaveVO), entry.getKey(), JSON.toJSONString(medicineIdStockNumMap));
                    noStockMedicineIdList.add(chineseMedicineSaveVO.getMedicineId());
                }
            });
            // 如果每次循环完成后，没有库存不满足的，则不需要进行下一次轮询
            if (CollectionUtil.isEmpty(noStockMedicineIdList)) {
                return noStockMedicineIdList;
            }
            // 如果存在下一次轮询，则清除本次轮询判断的结果
            if (entryIterator.hasNext()) {
                noStockMedicineIdList.clear();
            }
        }
        return noStockMedicineIdList;
    }

    @Override
    public Set<ChineseSkuInfoExtendVO> checkStockIsOkV2(List<ChineseMedicineSaveVO> chineseMedicineSaveVOList, Long ucDoctorId) {
        if (CollectionUtil.isEmpty(chineseMedicineSaveVOList)) {
            return Sets.newHashSet();
        }
        Long storeId = mallServicePlus.getStoreIdByDoctorId(ucDoctorId);
        List<Long> storeDefaultDeliveryList = mallServicePlus.getStoreDefaultDelivery(storeId);
        Set<Long> medicineIdList = chineseMedicineSaveVOList.stream().map(ChineseMedicineSaveVO::getMedicineId).collect(Collectors.toSet());

        // 调用修改后的queryStoreSku，获取StockQueryResult
        StockQueryResult stockQueryResult = mallServicePlus.queryStoreSkuV2(storeId, medicineIdList, storeDefaultDeliveryList);
        ProductInfoVO productInfoVO = stockQueryResult.getProductInfoVO();
        Map<Long, Map<Long, BigDecimal>> supplierIdMedicineIdStockNumMap = stockQueryResult.getFilteredStockMap();

        if (CollectionUtil.isEmpty(supplierIdMedicineIdStockNumMap) || productInfoVO == null) {
            log.info("药材未找到符合要求的供应商v2，店铺id：{}，药材id为：{}，店铺的默认配送供应商为：{}", storeId, medicineIdList, storeDefaultDeliveryList);
            // 返回所有药材的ChineseSkuInfoExtendVO（假设全部不足）
            return Optional.ofNullable(productInfoVO).map(ProductInfoVO::getChineseSkuInfoExtendVOList)
                    .orElse(Lists.newArrayList()).stream()
                    .filter(sku -> medicineIdList.contains(sku.getMedicineId()))
                    .collect(Collectors.toSet());
        }

        // 创建medicineId到ChineseSkuInfoExtendVO的映射，便于查找
        Map<Long, ChineseSkuInfoExtendVO> medicineIdToSkuMap = Optional.ofNullable(productInfoVO.getChineseSkuInfoExtendVOList())
                .orElse(Lists.newArrayList()).stream()
                .collect(Collectors.toMap(ChineseSkuInfoExtendVO::getMedicineId, Function.identity()));

        Set<ChineseSkuInfoExtendVO> noStockSkuList = Sets.newHashSet();
        Iterator<Map.Entry<Long, Map<Long, BigDecimal>>> entryIterator = supplierIdMedicineIdStockNumMap.entrySet().iterator();

        while (entryIterator.hasNext()) {
            Map.Entry<Long, Map<Long, BigDecimal>> entry = entryIterator.next();
            Map<Long, BigDecimal> medicineIdStockNumMap = entry.getValue();
            boolean allSufficient = true;

            for (ChineseMedicineSaveVO chineseMedicineSaveVO : chineseMedicineSaveVOList) {
                Long medicineId = chineseMedicineSaveVO.getMedicineId();
                BigDecimal requiredStock = chineseMedicineSaveVO.getGram();
                BigDecimal actualStock = medicineIdStockNumMap.get(medicineId);

                if (actualStock == null || NumberUtil.isGreater(requiredStock, actualStock)) {
                    // 库存不足，添加对应的ChineseSkuInfoExtendVO
                    ChineseSkuInfoExtendVO sku = medicineIdToSkuMap.get(medicineId);
                    if (sku != null) {
                        noStockSkuList.add(sku);
                    }
                    allSufficient = false;
                }
            }

            if (allSufficient) {
                return Sets.newHashSet();
            }

            if (entryIterator.hasNext()) {
                noStockSkuList.clear();
            }
        }
        return noStockSkuList;
    }

    @Override
    public RecomVO saveProtocolPrescription(ChineseMedicinePrescriptionAddVO dto) throws BusinessException {
        RecomVO vo = new RecomVO();
        log.info("中医协定方处方开具参数：{}", JSONObject.toJSONString(dto));
        //设置校验开关
        dto.setChineseMedicineConflictFlag(reasonablePharmacyProtocolPrescriptionSwitch);

        // 医生续方时 都会传 parentInstanceSn  取续方的就诊人id开方
        dto.setPatientProfileId(recomUtil.getEffectPatientProfileId(dto.getParentInstanceSn()));

        // 处理就诊人
        if (ObjectUtil.isNull(dto.getUcDoctorId())) {
            DoctorVO doctorVO = doctorFacadePlus.selectByDoctorId(dto.getDoctorId());
            dto.setUcDoctorId(doctorVO.getUcUserId());
        }
        recomUtil.checkAndSetPatientProfileId(dto, dto.getUcDoctorId() ==  null ? UserUtil.getUserId() : dto.getUcDoctorId(), dto.getPatientId(), dto.getUcPatientId());

        // 1.开协定方校验
        PrescriptionVO prescriptionVO = checkSaveProtocolPrescription(dto);
        // 2.内部处理协定方药材、小计信息
        handleChineseMedicationRecom(dto);
        //该方法内部和外部都有调用，内部获取不到请求头ucId
        if (ObjectUtil.isNull(dto.getUcDoctorId())) {
            dto.setUcDoctorId(UserUtil.getUserId());
        }

        // 新增上下架校验及企微告警
        handleShelfOff(prescriptionVO);

        // 3.判断库存是否充足
        String checkStockIsOkResult = checkStockIsOk(dto);
        if (StrUtil.isNotBlank(checkStockIsOkResult)) {
            String noStockErrorMsg = String.format("【%s】无库存", dto.getPrescriptionName());
            String warnContent = String.format("【%s】环境：【%s】 协定方存在库存不足的药材, 不能开具处方！ 药材名称为：【%s】", env, dto.getPrescriptionName(), JSONUtil.toJsonStr(checkStockIsOkResult));
            warnContent = warnContent.replace(" 库存不足", "");
            log.error("协定方：{}, 协定方存在库存不足的药材，不能开具处方！药材名称为：{}", dto.getPrescriptionName(), JSONUtil.toJsonStr(checkStockIsOkResult));
            QiWeiMessageUtil.sendWithUrl(Collections.emptyList(), warnContent, protocolRobotUrl);
            // 客户端要求返回固定的异常码
            throw new BusinessException(BusinessExceptionEnum.MEDICINE_IS_OFF.getCode(), noStockErrorMsg);
        }
        RecomEsignDTO recomEsignDTO = new RecomEsignDTO();
        recomEsignDTO.setCombinationSend(dto.getCombinationSend());
        recomEsignDTO.setAutoRequire(dto.getAutoRequire());
        vo = chineseMedicinePrescriptionService.add(dto, recomEsignDTO).getData().get(0);
        // 判断是否需要发送用药声明日志
        if (Objects.equals(Boolean.TRUE, dto.getNeedSaveUseMedicineStatement())) {
            chineseMedicinePrescriptionService.sendUseMedicineStatementMsg(dto, vo.getRecomId());
        }
        // 保存处方文件&预签署
        String eSignLink = "";
        if (ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.MEDICATION_RECOMMENDATION.getValue(), recomEsignDTO.getAdvanceMedicalRecordType())) {
            try {
                // 存到redis，后续完善信息后，取出来进行保存&预签署
                String medicationAdviceSaveSignLinkRedisKey = RedisKeyGenerator.getMedicationAdviceSaveSignLink(recomEsignDTO.getAdvanceMedicalRecordId(), recomEsignDTO.getRecom().getId());
                // 跟用药建议一样的过期时间
                RedisUtil.valueOps().set(medicationAdviceSaveSignLinkRedisKey, JSON.toJSONString(recomEsignDTO), 24 * 60 * 60 * 3);
            } catch (Exception e) {
                log.warn("处方文件信息未正常存入redis， recomEsignDTO:{}, e:", JSON.toJSONString(recomEsignDTO), e);
            }
        } else {
            eSignLink = this.savePrescriptionFile(recomEsignDTO.getUserInfoBO(), recomEsignDTO.getRecom(), recomEsignDTO.getMedicationRecomInfo(), recomEsignDTO.getAddVO());
        }
        //事务提交后执行异步发送处方
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronizationAdapter() {
            @Override
            public void afterCommit() {
                if (BooleanUtil.isTrue(recomEsignDTO.getCombinationSend()) || Objects.equals(PropertyValueConstants.YES_AUTHORIZATION_SIGN, recomEsignDTO.getAuthorizeSign())) {
                    //免签异步发送处方
                    sendChineseImMessage(recomEsignDTO);
                }
            }
        });
        vo.setESignLink(eSignLink);
        return vo;
    }


    private void handleShelfOff(PrescriptionVO prescriptionVO) {
        List<PrescriptionSkuVO> prescriptionSkuList = prescriptionVO.getPrescriptionSkuList();
        log.info("中医协定方处方开具 saveProtocolPrescription handleShelfOff 校验上下架 prescriptionSkuList={}", prescriptionSkuList);

        List<PrescriptionSkuVO> downSkuVOList = prescriptionSkuList.stream().filter(s -> ObjectUtil.equals(s.getSkuState(), 0)).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(downSkuVOList)) {
            StringBuilder sb = new StringBuilder();
            for (PrescriptionSkuVO downSkuVO : downSkuVOList) {
                sb.append(downSkuVO.getSkuName()).append("、");
            }
            String downSkuNames = sb.substring(0, sb.length() - 1);
            String warnContent = String.format("【%s】环境：【%s】 协定方存在下架的药材, 不能开具处方！ 药材名称为：【%s】", env, prescriptionVO.getPrescriptionName(), downSkuNames);
            log.error(warnContent);
            QiWeiMessageUtil.sendWithUrl(Collections.emptyList(), warnContent, protocolRobotUrl);

            throw new BusinessException(ExceptionCodes.DATA_ERR, "协定方存在下架药品");
        }
    }

    private PrescriptionVO checkSaveProtocolPrescription(ChineseMedicinePrescriptionAddVO addVO) {
        Usage usage = addVO.getUsage();
        if (!BooleanUtil.isTrue(addVO.getCombinationSend())) {
            Double cycle = Optional.ofNullable(usage).map(u -> u.getCycle()).orElse(0d);
            if (cycle <= 0 || cycle > 365) {
                throw new BusinessException(-1, "用药周期限365天");
            }
        }
        int blackCount = prescriptionBlackListMapper.getBlackListByDoctorId(addVO.getDoctorId());
        if (blackCount > 0) {
            throw new BusinessException(BusinessExceptionEnum.DOCTOR_IS_PRESCRIPTION_BLACK_LIST.getCode(), BusinessExceptionEnum.DOCTOR_IS_PRESCRIPTION_BLACK_LIST.getValue());
        }
        PrescriptionVO prescription = prescriptionService.queryPrescriptionDetailInfo(addVO.getPrescriptionSn(), Boolean.FALSE);
        if (ObjectUtil.isNull(prescription)) {
            throw new BusinessException(-1, "协定方不存在");
        }
        ChinesePrescriptionInfoVO chinesePrescriptionInfo = prescription.getChinesePrescriptionInfo();
        addVO.setPrescriptionName(prescription.getPrescriptionName());
        addVO.setChinesePrescriptionInfoVO(chinesePrescriptionInfo);
        addVO.setPrescriptionVO(prescription);
        addVO.setPrescriptionBusinessType(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue());
        addVO.setDosageType(chinesePrescriptionInfo.getDosageType());
        if (ObjectUtil.equals(prescription.getEfficientStatus(), PrescriptionEfficientStatusEnum.INVALID.getValue())) {
            throw new BusinessException(-1, "协定方已失效");
        }
        if (ObjectUtil.equals(prescription.getUseState(), PrescriptionUseStateEnum.NOT_USED.getCode())) {
            throw new BusinessException(-1, "协定方已下架");
        }
        List<Diagnosis> diagnoses = addVO.getDiagnoses();
        for (Diagnosis diagnosis : diagnoses) {
            BeanValidatorUtil.check(diagnosis);
        }
        // 新药费价格校验
        verifyMedicineFee(ProductTypeEnum.AGREEMENT_COMBINATION.getCode(), addVO);
        return prescription;
    }

    private void updateChineseRequireApplyStatus(Long requireId, ChineseMedicinePrescriptionVO param, String parentSn) {
        if (ObjectUtil.isNull(requireId) || requireId <= 0) {
            return;
        }
        try {
            //更新求药申请状态为已续方
            medicationRequireService.handleRequireV2(requireId, MedicationRequire.APPLY_STATUS_REPEAT, param.getAutoRequire(), parentSn);
        } catch (Exception e) {
            log.error("更新中药续方申请状态异常,requireId:{}", requireId, e);
        }
        // 续方成功，关闭医生的续方待办
        backlogHandler.closePatientApplyXuFangBacklog(requireId);
    }

    @Override
    public void calculationChineseSkuPrice(String preInstanceParentSn) {
        if (StrUtil.isEmpty(preInstanceParentSn)) {
            log.error("联合处方不存在,serialNumber:{}", preInstanceParentSn);
            return;
        }
        log.info("发送联合处方计算sku价格,param:{}", preInstanceParentSn);
        String key = RedisKeyGenerator.genPrescriptionSkuPriceCalculationKey(preInstanceParentSn);
        if (Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
            log.info("联合处方sku价格已处理,param:{}", preInstanceParentSn);
            return;
        }
        RedisUtils.set(key, preInstanceParentSn, 6 * 60 * 60);
        instanceServicePolicyService.calculationTreatmentPlanPrice(preInstanceParentSn, Boolean.FALSE);
    }

    private void verifyMedicineFee(Integer productType, ChineseMedicinePrescriptionAddVO addVO) {
        BigDecimal drugFee = addVO.getDrugFee();
        String parentInstanceSn = addVO.getParentInstanceSn();
        if (StrUtil.isNotEmpty(parentInstanceSn)) {
            return;
        }
        TreatmentPlanPriceRequest request = new TreatmentPlanPriceRequest();
        List<TreatmentPlanPriceRequest.RpMedicationInfo> medicationInfos = new ArrayList<>();
        if (ObjectUtil.equals(productType, ProductTypeEnum.AGREEMENT_COMBINATION.getCode())) {
            TreatmentPlanPriceRequest.RpMedicationInfo rpMedicationInfo = TreatmentPlanPriceRequest.RpMedicationInfo
                    .builder().rpCode(addVO.getPrescriptionSn()).rpType(ProductTypeEnum.AGREEMENT_COMBINATION.getCode())
                    .rpNum(NumberUtil.toBigDecimal(addVO.getPrescriptionNum())).build();
            medicationInfos.add(rpMedicationInfo);
        } else if (ObjectUtil.equals(productType, ProductTypeEnum.CHINESE.getCode())) {
            List<MedicineDetail> medicineDetails = addVO.getMedicineDetails();
            Integer postsNum = addVO.getUsage().getPostsNum();
            for (MedicineDetail medicineDetail : medicineDetails) {
                TreatmentPlanPriceRequest.RpMedicationInfo rpMedicationInfo = TreatmentPlanPriceRequest.RpMedicationInfo
                        .builder().rpSkuId(medicineDetail.getId()).rpType(ProductTypeEnum.CHINESE.getCode())
                        .rpNum(NumberUtil.mul(medicineDetail.getDecoctionMilliGram(), postsNum)).build();
                medicationInfos.add(rpMedicationInfo);
            }
        }
        request.setMedicationInfos(medicationInfos);
        TreatmentPlanPriceResponse response = instanceServicePolicyService.queryTreatmentPlanPrice(request);
        BigDecimal actualDrugFee = response.getDrugFee();
        if (ObjectUtil.isNull(drugFee) || NumberUtil.isLessOrEqual(drugFee, BigDecimal.ZERO)) {
            drugFee = actualDrugFee;
        }
        BigDecimal policyFee = response.getPolicyFee();
        if (!NumberUtil.equals(actualDrugFee, drugFee)) {
            log.error("开中药处方价格校验异常,入参药费:{},计算药费:{}", drugFee, actualDrugFee);
            throw new BusinessException(BusinessExceptionEnum.PRESCRIPTION_PRICE_CHANGE.getCode(), BusinessExceptionEnum.PRESCRIPTION_PRICE_CHANGE.getValue());
        }

        //政策匹配服务包
        ServicePackageDetailVO matchServicePackageDetail = mallServicePlus.matchServicePackage(mallServicePlus.getDoctorAgencyId(UserUtil.getUserId()), policyFee);
        String matchServicePackageCode = Optional.ofNullable(matchServicePackageDetail).map(ServicePackageDetailVO::getServicePackageCode).orElse(StrUtil.EMPTY);
        if (ObjectUtil.isNull(matchServicePackageDetail) || ObjectUtil.equals(matchServicePackageDetail.getUseState(), UseStateEnum.OUT_OF_SERVICE.getCode())) {
            log.warn("开方匹配服务包不存在,matchServicePackageCode:{}", matchServicePackageCode);
            throw new BusinessException(BusinessExceptionEnum.PRESCRIPTION_PRICE_CHANGE.getCode(),
                    BusinessExceptionEnum.PRESCRIPTION_PRICE_CHANGE.getValue());
        }

        addVO.setServicePackageFee(matchServicePackageDetail.getPrice());
        if (ObjectUtil.equals(productType, ProductTypeEnum.AGREEMENT_COMBINATION.getCode())) {
            addVO.setFinalServicePackageFee(matchServicePackageDetail.getPrice());
            addVO.setServicePackageCode(matchServicePackageDetail.getServicePackageCode());
            addVO.setFinalServicePackageCode(matchServicePackageDetail.getServicePackageCode());
        } else if (ObjectUtil.equals(productType, ProductTypeEnum.CHINESE.getCode())) {
            //服务包校验
            ServicePackageDetailVO finalServicePackageDetail = productRemotePlus.queryPackageDetail(addVO.getFinalServicePackageCode());
            String finalServicePackageCode = Optional.ofNullable(finalServicePackageDetail).map(ServicePackageDetailVO::getServicePackageCode).orElse(StrUtil.EMPTY);
            if (ObjectUtil.isNull(finalServicePackageDetail) || ObjectUtil.equals(finalServicePackageDetail.getUseState(), UseStateEnum.OUT_OF_SERVICE.getCode())) {
                log.warn("开方医生自设服务包不存在,finalServicePackageCode:{}", finalServicePackageCode);
                throw new BusinessException(BusinessExceptionEnum.PRESCRIPTION_PRICE_CHANGE.getCode(),
                        BusinessExceptionEnum.PRESCRIPTION_PRICE_CHANGE.getValue());
            }
            if (NumberUtil.isLess(finalServicePackageDetail.getPrice(), matchServicePackageDetail.getPrice()) && !StrUtil.equals(finalServicePackageCode, matchServicePackageCode)) {
                log.warn("选则服务包code:{}, 匹配服务包code:{}", finalServicePackageCode, matchServicePackageCode);
                throw new BusinessException(ExceptionCodes.PARAM_ERROR, "服务包费用错误");
            }
            addVO.setServicePackageCode(matchServicePackageCode);
            addVO.setFinalServicePackageFee(StrUtil.equals(finalServicePackageCode, matchServicePackageCode) ? matchServicePackageDetail.getPrice() : finalServicePackageDetail.getPrice());
            addVO.setPrescriptionFee(NumberUtil.sub(addVO.getFinalServicePackageFee(), addVO.getServicePackageFee()).add(BigDecimalUtil.F2Y(policyFee)).add(actualDrugFee));
        }
    }

    private void checkAdvanceMedicalRecord(ChineseMedicinePrescriptionAddVO addVO, RecomEsignDTO dto) {
        if (ObjectUtil.isNull(addVO) || ObjectUtil.isNull(addVO.getAdvanceMedicalRecordId())) {
            return;
        }
        Long advanceMedicalRecordId = addVO.getAdvanceMedicalRecordId();
        AdvanceMedicalRecord advanceMedicalRecord = advanceMedicalRecordService.getById(advanceMedicalRecordId);
        if (ObjectUtil.isNotEmpty(advanceMedicalRecord)) {
            addVO.setAdvanceMedicalRecordType(advanceMedicalRecord.getMedicalRecordType());
            dto.setAdvanceMedicalRecordId(advanceMedicalRecordId);
            dto.setAdvanceMedicalRecordType(advanceMedicalRecord.getMedicalRecordType());
        }
        if (StrUtil.isNotEmpty(addVO.getParentInstanceSn())) {
            return;
        }
        if (ObjectUtil.isNull(advanceMedicalRecord)) {
            log.error("预病历信息不存在 advanceMedicalRecordId:{}", advanceMedicalRecordId);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "预病历不存在");
        }
        if (ObjectUtil.notEqual(advanceMedicalRecord.getRecordState(), AdvanceMedicalRecordStateEnum.TO_BE_CONFIRMED.getValue())) {
            log.error("预病已处理 advanceMedicalRecordId:{}", advanceMedicalRecordId);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "预病已处理");
        }
        if (ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.WESTERN_MEDICINE.getValue(), advanceMedicalRecord.getMedicalRecordType())) {
            // 西药处理逻辑
            RecomParamVO recomParamVOTemp = JSONUtil.toBean(advanceMedicalRecord.getPrescriptionParam(), RecomParamVO.class);
            recomParamVOTemp.setNewRevisitRemindInfo(addVO.getRevisitRemindInfo());
            advanceMedicalRecord.setPrescriptionParam(JSONUtil.toJsonStr(recomParamVOTemp));
            advanceMedicalRecordService.updateById(advanceMedicalRecord);
            // 处理预病历其他业务
            dealAdvanceMedicalRecord(addVO, advanceMedicalRecord);
        } else if (ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.CHINESE_MEDICINE.getValue(), advanceMedicalRecord.getMedicalRecordType())) {
            // 中药处理逻辑
            ChineseMedicinePrescriptionAddVO cmpVOTemp = JSONUtil.toBean(advanceMedicalRecord.getPrescriptionParam(), ChineseMedicinePrescriptionAddVO.class);
            cmpVOTemp.setNewRevisitRemindInfo(addVO.getRevisitRemindInfo());
            advanceMedicalRecord.setPrescriptionParam(JSONUtil.toJsonStr(cmpVOTemp));
            advanceMedicalRecordService.updateById(advanceMedicalRecord);
            // 处理预病历其他业务
            dealAdvanceMedicalRecord(addVO, advanceMedicalRecord);
        } else if (ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.MEDICATION_RECOMMENDATION.getValue(), advanceMedicalRecord.getMedicalRecordType())) {
            addVO.setPatientAccountExists(Boolean.FALSE);
        } else if (ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.SCALE_CENTER_ADVANCE_MEDICAL_RECORD.getValue(), advanceMedicalRecord.getMedicalRecordType())) {
            // 量表测评预病历相关处理逻辑
            addVO.setPatientAccountExists(Boolean.TRUE);
            // 赋值医生修改后最新的复诊信息
            RecomParamVO recomParamVOTemp = JSONUtil.toBean(advanceMedicalRecord.getPrescriptionParam(), RecomParamVO.class);
            recomParamVOTemp.setNewRevisitRemindInfo(addVO.getRevisitRemindInfo());
            advanceMedicalRecord.setPrescriptionParam(JSONUtil.toJsonStr(recomParamVOTemp));
            advanceMedicalRecordService.updateById(advanceMedicalRecord);
            // 量表测评预病历（赋值默认值，ucPatientId）
            addVO.setUcPatientId(recomParamVOTemp.getUcPatientId());
        }
    }

    private void dealAdvanceMedicalRecord(ChineseMedicinePrescriptionAddVO addVO, AdvanceMedicalRecord advanceMedicalRecord) {
        Long accompanyPatientsRecordId = advanceMedicalRecord.getAccompanyPatientsRecordId();
        BdAccompanyQueryRes bdAccompanyQueryRes = assistantFeignPlus.queryBdAccompanyById(accompanyPatientsRecordId);
        if (ObjectUtil.isNull(bdAccompanyQueryRes)) {
            log.error("陪诊信息不存在,accompanyPatientsRecordId:{}", accompanyPatientsRecordId);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "陪诊信息不存在");
        }

        if (ObjectUtil.isNotNull(bdAccompanyQueryRes.getPatientUcUserId()) && !NumberUtil.equals(bdAccompanyQueryRes.getPatientUcUserId(), 0)) {
            PatientVO patientVO = patientFacadePlus.selectByUcUserId(bdAccompanyQueryRes.getPatientUcUserId());
            if (ObjectUtil.isNotNull(patientVO)) {
                addVO.setPatientId(patientVO.getId());
                addVO.setUcPatientId(patientVO.getUcUserId());
                addVO.setPatientAccountExists(Boolean.TRUE);
                PatientPersonalDoctorDTO patientPersonalDoctorDTO = ucUserFacadePlus.selectDoctorPatientBinding(patientVO.getUcUserId(), addVO.getUcDoctorId());
                if (ObjectUtil.isNull(patientPersonalDoctorDTO) || ObjectUtil.notEqual(patientPersonalDoctorDTO.getRelationFlag(), 0)) {
                    BindDoctorRequest bindDoctorRequest = new BindDoctorRequest();
                    bindDoctorRequest.setUcDoctorId(addVO.getUcDoctorId());
                    bindDoctorRequest.setUcPatientId(patientVO.getUcUserId());
                    bindDoctorRequest.setBindSource(UcUserSourceEnum.ADVANCE_MEDICAL_RECORD_SOURCE.getValue());
                    //创建医患绑定关系、三方群(返回医患群聊ID)
                    String groupId = patientFacadePlus.bindDoctorWithSource(bindDoctorRequest);
                }

                // 处理就诊人
                if (addVO.getPatientProfileId() == null || addVO.getPatientProfileId() <= 0) {
                    Long patientProfileId = recomUtil.getPatientProfileId(addVO.getUcDoctorId(), addVO.getPatientId(), patientVO.getUcUserId());
                    addVO.setPatientProfileId(patientProfileId);
                }

//                Long consultId = cureConsultFeignClient.getConsultIdForXuFangV2(addVO.getUcDoctorId(), patientVO.getUcUserId(), ConsultSourceEnum.ADVANCE_MEDICAL_RECORD.getValue(), addVO.getPatientProfileId());
//                log.info("医生处理预病历发起免费问诊id:{}", consultId);
/*                Long consultId = cureConsultFeignClient.getConsultIdForXuFang(addVO.getUcDoctorId(), patientVO.getUcUserId(), ConsultSourceEnum.ADVANCE_MEDICAL_RECORD.getValue());
                log.info("医生处理预病历发起免费问诊id:{}", consultId);*/
            } else {
                addVO.setPatientAccountExists(Boolean.FALSE);
            }
        } else {
            addVO.setPatientAccountExists(Boolean.FALSE);
        }
    }

    private void saveAmrRelationPrescription(ChineseMedicinePrescriptionAddVO vo, String parentSn) {
        log.info("中药处方-预病历关联关系,advanceMedicalRecordId:{}, parentSn:{}", vo.getAdvanceMedicalRecordId(), parentSn);
        if (ObjectUtil.isNull(vo.getAdvanceMedicalRecordId()) || StrUtil.isEmpty(parentSn)) {
            return;
        }
        AmrRelationPrescription amrRelationPrescription = new AmrRelationPrescription();
        amrRelationPrescription.setAdvanceMedicalRecordId(vo.getAdvanceMedicalRecordId());
        amrRelationPrescription.setPrescriptionSn(parentSn);
        amrRelationPrescription.setDoctorId(vo.getDoctorId());
        amrRelationPrescription.setUcDoctorId(vo.getUcDoctorId());
        if (ObjectUtil.isNotNull(vo.getUcPatientId())) {
            amrRelationPrescription.setPatientId(vo.getPatientId());
            amrRelationPrescription.setUcPatientId(vo.getUcPatientId());
        }
        amrRelationPrescriptionService.saveAmrRelationPrescription(amrRelationPrescription);
    }

    private void savePrescriptionParamCache(String parentSn, ChineseMedicinePrescriptionAddVO chineseMedicinePrescriptionAddVO) {
        if (Boolean.TRUE.equals(redisTemplate.hasKey(parentSn))) {
            log.warn("已存在开方参数,parentSn:{}", redisTemplate.opsForValue().get(parentSn));
            return;
        }
        log.info("保存中药联合处方开方参数,parentSn{}", parentSn);
        SavePrescriptionParamCacheBO prescriptionParamCacheBO = SavePrescriptionParamCacheBO.builder().chineseMedicinePrescriptionAddVO(chineseMedicinePrescriptionAddVO)
                .recommendType(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue()).build();
        redisTemplate.opsForValue().set(String.format(com.naiterui.ehp.bs.recommend.constant.PrescriptionConstant.PRESCRIPTION_PARAM_AUDIT_CACHE_KEY, parentSn), JsonUtils.toJSONString(prescriptionParamCacheBO), 3, TimeUnit.DAYS);
    }
}
