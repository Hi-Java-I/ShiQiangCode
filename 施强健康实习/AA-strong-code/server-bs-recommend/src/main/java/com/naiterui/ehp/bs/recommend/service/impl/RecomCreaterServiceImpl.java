package com.naiterui.ehp.bs.recommend.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.lang.Pair;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.assistant.cycle.enums.DiseaseCourseCycleBusinessTypeEnum;
import com.drstrong.health.assistant.cycle.msg.CyclePrescriptionInfoMsg;
import com.drstrong.health.assistant.cycle.msg.StartDiseaseCourseCycleMqMsg;
import com.drstrong.health.common.constant.ConsultConstant;
import com.drstrong.health.common.constant.CureReserveConstant;
import com.drstrong.health.common.constant.PrescriptionConstant;
import com.drstrong.health.common.constant.WorkOrderConstant;
import com.drstrong.health.common.dto.prescription.AddInstanceRelationDTO;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.im.PrescriptionInstanceMessage;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.mq.DealRecomRelationMqMsg;
import com.drstrong.health.common.mq.VirtualCombinationMqMsg;
import com.drstrong.health.common.mq.patient.UpdatePatientBaseInfoMqMsg;
import com.drstrong.health.common.request.bd.BdUserRemarkUpdateRequest;
import com.drstrong.health.common.request.prescription.PrescriptionInstancePushReq;
import com.drstrong.health.common.request.prescription.TreatmentPlanPriceRequest;
import com.drstrong.health.common.response.bd.BdAccompanyQueryRes;
import com.drstrong.health.common.response.prescription.TreatmentPlanPriceResponse;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.utils.JsonUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.PendingProcessingAmrVO;
import com.drstrong.health.common.vo.bd.BdAccompanyExtInfoVO;
import com.drstrong.health.common.vo.prescription.PrescriptionInstanceInfoVO;
import com.drstrong.health.common.vo.prescription.PrescriptionSkuVO;
import com.drstrong.health.common.vo.prescription.PrescriptionVO;
import com.drstrong.health.common.vo.prescription.UsageDosageVO;
import com.drstrong.health.common.web.RequestContextHolderUtil;
import com.drstrong.health.finance.model.response.policy.CommonPolicyInfoResponse;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.CustomMessagePatientDoctorDTO;
import com.drstrong.health.imapi.domain.dto.DirectedMessageDTO;
import com.drstrong.health.imapi.domain.vo.GroupBaseInfoVO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.product.enums.UseStateEnum;
import com.drstrong.health.product.model.dto.medicine.ProductDetailInfoDTO;
import com.drstrong.health.product.model.dto.product.GenerateCombinedProductCodeDTO;
import com.drstrong.health.product.model.dto.product.PackageDetailResponse;
import com.drstrong.health.product.model.dto.product.RecommendedPackageVO;
import com.drstrong.health.product.model.dto.sku.RecommendSkuInfoVO;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.product.model.request.incentive.QuerySkuPolicyIdRequest;
import com.drstrong.health.product.model.request.product.ActivityPackageListReq;
import com.drstrong.health.product.model.request.product.PackageDetailReq;
import com.drstrong.health.product.model.request.product.RecommendSkuInfo;
import com.drstrong.health.product.model.request.product.RecommendSkuRequest;
import com.drstrong.health.product.model.response.chinese.ChineseSkuInfoVO;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.model.response.servicePackage.ServicePackageDetailVO;
import com.drstrong.health.product.model.response.sku.SkuBaseDetailInfoResponse;
import com.drstrong.health.product.remote.api.product.ProductBussinessRemoteApi;
import com.drstrong.health.product.remote.model.request.sku.QueryAgencySkuRequest;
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
import com.naiterui.ehp.bp.bo.b2c.ProductBoxBO;
import com.naiterui.ehp.bp.bo.b2c.ProductSkuBO;
import com.naiterui.ehp.bp.bo.b2c.SkuStatusBO;
import com.naiterui.ehp.bp.bo.doctor.RecomDoctorBO;
import com.naiterui.ehp.bp.bo.doctor.RecomPatientBO;
import com.naiterui.ehp.bp.bo.doctor.RecomPatientBO.AgeUnitEunm;
import com.naiterui.ehp.bp.bo.doctor.RecomUserInfoBO;
import com.naiterui.ehp.bp.bo.emr.DrRecordIdBO;
import com.naiterui.ehp.bp.bo.emr.MedicalRecordBO;
import com.naiterui.ehp.bp.bo.emr.MedicalRecordDoctorBO;
import com.naiterui.ehp.bp.bo.emr.MedicalRecordRecomBO;
import com.naiterui.ehp.bp.bo.emr.params.DiagnosisRecomBO;
import com.naiterui.ehp.bp.bo.emr.params.DrCaseParams;
import com.naiterui.ehp.bp.bo.im.DoctorsMedicalRecordBO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomBO;
import com.naiterui.ehp.bp.bo.recommend.drug.DrAddDrugsBO;
import com.naiterui.ehp.bp.bo.recommend.drug.DrDeleteDrugsBO;
import com.naiterui.ehp.bp.bo.recommend.drug.DrUpdateDrugsBO;
import com.naiterui.ehp.bp.constants.*;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.biz.NameUtils;
import com.naiterui.ehp.bp.utils.encypt.AESUtil;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bp.utils.thread.ThreadPoolUtil;
import com.naiterui.ehp.bs.recommend.bean.*;
import com.naiterui.ehp.bs.recommend.bean.combination.CombinationPrescriptionEntity;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionEntity;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceMedicationPolicy;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionRecomEntity;
import com.naiterui.ehp.bs.recommend.bo.*;
import com.naiterui.ehp.bs.recommend.config.HealthMallConfig;
import com.naiterui.ehp.bs.recommend.config.MqTopicConfig;
import com.naiterui.ehp.bs.recommend.config.RecommendCommonConfig;
import com.naiterui.ehp.bs.recommend.constant.AdvanceMedicalRecordConstant;
import com.naiterui.ehp.bs.recommend.constant.CommonSymbolConstant;
import com.naiterui.ehp.bs.recommend.constant.DiagnosisConstant;
import com.naiterui.ehp.bs.recommend.controller.v2.vo.OnlineCaseDetailVO;
import com.naiterui.ehp.bs.recommend.dao.*;
import com.naiterui.ehp.bs.recommend.dto.prescription.UnionPrescriptionInfoDTO;
import com.naiterui.ehp.bs.recommend.exception.BusinessExceptionEnum;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.func.RecomSettingFunc;
import com.naiterui.ehp.bs.recommend.handler.BacklogHandler;
import com.naiterui.ehp.bs.recommend.handler.ImMessageHandler;
import com.naiterui.ehp.bs.recommend.handler.MqMessageHandler;
import com.naiterui.ehp.bs.recommend.handler.PatientBacklogHandler;
import com.naiterui.ehp.bs.recommend.mall.MallServicePlus;
import com.naiterui.ehp.bs.recommend.mapper.*;
import com.naiterui.ehp.bs.recommend.remote.*;
import com.naiterui.ehp.bs.recommend.remote.plus.*;
import com.naiterui.ehp.bs.recommend.service.*;
import com.naiterui.ehp.bs.recommend.service.combination.ICombinationPrescriptionService;
import com.naiterui.ehp.bs.recommend.service.diagnosis.DiagnosisManageService;
import com.naiterui.ehp.bs.recommend.service.prescription.*;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionService;
import com.naiterui.ehp.bs.recommend.service.properties.AdvanceMedicalRecordProperties;
import com.naiterui.ehp.bs.recommend.service.properties.NewIncomeModeProperties;
import com.naiterui.ehp.bs.recommend.service.properties.PreAuditMsgProperties;
import com.naiterui.ehp.bs.recommend.service.properties.RecommendConfigProperties;
import com.naiterui.ehp.bs.recommend.util.*;
import com.naiterui.ehp.bs.recommend.util.SMSUtil.Template;
import com.naiterui.ehp.bs.recommend.vo.*;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseMedicinePrescriptionAddVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseMedicinePrescriptionVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseMedicineSaveVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.MedicineDetail;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Summation;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Usage;
import com.naiterui.ehp.bs.recommend.vo.combination.SaveVirtualCombinationVO;
import com.naiterui.ehp.bs.recommend.vo.crm.CrmRecomSettingVO;
import com.naiterui.ehp.bs.recommend.vo.crm.RecomSyncParamVO;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.DiagnosisVO;
import com.naiterui.ehp.bs.recommend.vo.dto.*;
import com.naiterui.ehp.bs.recommend.vo.health.HealthPrescriptionParam;
import com.naiterui.ehp.bs.recommend.vo.health.HealthPrescriptionResultVO;
import com.naiterui.ehp.bs.recommend.vo.health.SkuInfo;
import com.naiterui.ehp.bs.recommend.vo.param.RecomItemParamVO;
import com.naiterui.ehp.bs.recommend.vo.param.RecomParamVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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
import java.util.stream.Stream;

import static java.util.stream.Collectors.toMap;

/**
 * 推荐单生成器
 *
 * @author guoyongxiang
 * @since 2.9.0
 */
@Slf4j
@Service
public class RecomCreaterServiceImpl implements IRecomCreaterService {

    private static Logger LOGGER = LoggerFactory.getLogger(RecomCreaterServiceImpl.class);

    /**
     * 推药有效期配置
     */
    public static final long MEDICATION_RECOM_EXPIRATION = ConfigUtil.getInt("prescription.expire.max") * 60 * 1000L;
    private static final String STATIC_BASE_PATH = ConfigUtil.getString("sys.static.resources.base.path");
    private static final String PREC_BASE_PATH_PREFIX = ConfigUtil.getString("tuijian.generate.prescription.path");// ODC处方图片路径前缀

    @Value("${recommend.protocol.robot.url}")
    private String protocolRobotUrl;

    @Value("${spring.profiles.active}")
    private String env;
    @Resource
    private RedisTemplate<String, Object> redisTemplate;
    @Autowired
    private IRemoter remoter;
    @Autowired
    private RecomSettingFunc recomSettingFunc;
    @Autowired
    private IMedicationRecomDao medicationRecomDao;
    @Autowired
    private IMedicationRecomDetailDao medicationRecomDetailDao;
    @Autowired
    private IMedicationRecomDiagnosisDao medicationRecomDiagnosisDao;
    @Autowired
    private IMedicationRecomInfoDao medicationRecomInfoDao;
    @Autowired
    private IDrDiagnosisService drDiagnosisService;
    @Autowired
    private IDrStandardDiagnosisDao standardDiagnosisDao;
    @Autowired
    private IRecomAuditLogDao recomAuditLogDao;
    @Autowired
    private PrescriptionFileService prescriptionFileService;
    @Autowired
    private IRecommPrescriptionDao recommPrescriptionDao;
    @Autowired
    private IESignAcSignService eSignAcSignService;
    @Autowired
    private IRecomEsignPharmacistDao recomEsignPharmacistDao;
    @Autowired
    private IRecomAuditService recomAuditService;
    @Autowired
    private IBuyNoticeService buyNoticeService;
    @Autowired
    private IMedicationRequireService medicationRequireService;
    @Autowired
    private IBsUserDoctorDao iBsUserDoctorDao;
    @Autowired
    private IB2cFeignClient b2cFeignClient;
    @Autowired
    private MedicationRecomDetailMapper medicationRecomDetailMapper;
    @Autowired
    private UcUserFacade ucUserFacade;
    @Autowired
    private ImServiceApi imServiceApi;
    @Autowired
    private PrescriptionRecommendMapper prescriptionRecommendMapper;
    @Resource
    private IPrescriptionRecommendService prescriptionRecommendService;
    @Autowired
    private DrCommonPrescriptionMapper drCommonPrescriptionMapper;
    @Autowired
    private DrModifyPrescriptionRecomLogMapper drModifyPrescriptionRecomLogMapper;
    @Autowired
    private IDoctorFeignClient doctorFeignClient;
    @Autowired
    private IRecomCreaterService recomCreaterService;
    @Autowired
    private IDrHistoryDiagnosisService historyDiagnosisService;
    @Autowired
    private IEmrFeignClient emrFeignClient;
    @Autowired
    private RecomUtil recomUtil;
    @Autowired
    private TransactionUtil transactionUtil;

    @Autowired
    private IDrCommonPrescriptionDao drCommonPrescriptionDao;

    @Autowired
    private IActivityPresRelationService activityPresRelationService;

    @Autowired
    private IActivityTemplateService activityTemplateService;

    @Autowired
    private ILogService logService;

    @Autowired
    private CmsRecordAgencyImpl cmsRecordAgencyImpl;

    @Autowired
    private BacklogHandler backlogHandler;

    @Autowired
    private CureConsultFeignClient cureConsultFeignClient;

    @Resource
    private IAdAssistantFeignClient adAssistantFeignClient;

    @Resource
    private DiagnosisManageService diagnosisManageService;

    @Autowired
    private ProductBussinessRemoteApi productBussinessRemoteApi;

    @Autowired
    private HealthMallConfig healthMallConfig;

    @Resource
    private IPrescriptionInstanceRelationService instanceRelationService;

    @Resource
    private PrescriptionRecomDetailMapper prescriptionRecomDetailMapper;

    @Resource
    private IChineseMedicinePrescriptionService chineseMedicinePrescriptionService;

    @Resource
    private IPrescriptionBusinessRelationService businessRelationService;

    @Resource
    private ProductFeignPlus productFeignPlus;

    @Resource
    MallServicePlus mallServicePlus;

    @Resource
    private ProductRemotePlus productRemotePlus;

    @Resource
    private IHealthPrescriptionService healthPrescriptionService;

    @Resource
    private IDrMedicationRecomService drMedicationRecomService;

    @Autowired
    private IDrHealthPrescriptionDetailDao drHealthPrescriptionDetailDao;

    @Resource
    private IPrescriptionService prescriptionService;

    @Resource
    private IDrMedicationRecomDiagnosisService medicationRecomDiagnosisService;

    @Resource
    private IPrescriptionInstanceMedicationPolicyService medicationPolicyService;

    @Resource
    private IDrMedicationRecomDetailService drMedicationRecomDetailService;

    @Resource
    private ICombinationPrescriptionService combinationPrescriptionService;

    @Resource
    private RecommendConfigProperties recommendConfigProperties;
    @Autowired
    private DoctorFacadePlus doctorFacadePlus;

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Resource
    MqTopicConfig mqTopicConfig;

    @Resource
    private IPrescriptionInstanceServicePolicyService instanceServicePolicyService;

    @Resource
    private NewIncomeModeProperties newIncomeModeProperties;

    @Resource
    private AssistantFeignPlus assistantFeignPlus;

    @Resource
    private IAdvanceMedicalRecordService advanceMedicalRecordService;

    @Resource
    private AdvanceMedicalRecordMapper advanceMedicalRecordMapper;

    @Resource
    private PatientFacadePlus patientFacadePlus;

    @Resource
    private UcUserFacadePlus ucUserFacadePlus;

    @Resource
    private IAmrRelationPrescriptionService amrRelationPrescriptionService;

    @Resource
    private AdvanceMedicalRecordProperties advanceMedicalRecordProperties;

    @Resource
    private ImRemotePlus imRemotePlus;

    @Resource
    private ImMessageHandler imMessageHandler;

    @Resource
    private RecommendCommonConfig recommendCommonConfig;

    @Resource
    private PreAuditMsgProperties preAuditMsgProperties;

    @Resource
    private PatientBacklogHandler patientBacklogHandler;

    @Resource
    private AiAgentUtil aiAgentUtil;

    /**
     * 将老接口中controller层的逻辑都放在service中，便于后续复用
     *
     * @param doctorId
     * @param vo
     * @author liuqiuyi
     * @date 2025/11/19 12:03
     */
    @Override
    public RecomVO safeSaveRecom(Long doctorId, RecomParamVO vo) throws BusinessException {
        LOGGER.info("[recom]保存处方单start. doctorId:{}, patientId:{}, vo: {} ", doctorId, vo.getPatientId(), JSONObject.toJSONString(vo));
        long start = System.currentTimeMillis();

        Long ucDoctorId = vo.getUcDoctorId();
        DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(ucDoctorId);
        vo.setUcDoctorId(ucDoctorId);
        vo.setDoctorId(doctorVO.getId());
        vo.setDoctorName(doctorVO.getName());
        // 医生续方时 都会传 parentInstanceSn  取续方的就诊人id开方
        vo.setPatientProfileId(recomUtil.getEffectPatientProfileId(vo.getParentInstanceSn()));

        // 处理就诊人
        recomUtil.checkAndSetPatientProfileId(vo, ucDoctorId, vo.getPatientId(), vo.getUcPatientId());

        // 升级了最新的ICD-10西医诊断之后，需要根据名称替换一下原有的诊断id
        recomCreaterService.replaceWesternDiagnosisIdOrThrowError(vo.getDiagnosisInfoList());
        //重复续方校验
        if (StrUtil.isNotEmpty(vo.getParentInstanceSn()) || Objects.nonNull(vo.getRequireId())) {
            String key = String.format("consultIdForXuFang:%s:%s", ucDoctorId, vo.getUcPatientId());
            Object obj = redisTemplate.opsForValue().get(key);
            if (Objects.nonNull(obj)) {
                throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_EXITS);
            }
        }
        RecomEsignDTO recomEsignDTO = new RecomEsignDTO();
        RecomVO recomVO = this.recomCreaterService.saveRecom(doctorVO.getId(), vo, recomEsignDTO, vo.getUcDoctorId());
        CombinationPrescriptionBO combinationPrescription = recomVO.getCombinationPrescription();
        log.info("西药处方开具信息包含联合处方:{}", JSONObject.toJSONString(combinationPrescription));
        if (ObjectUtil.isNull(combinationPrescription) || (ObjectUtil.isNotNull(combinationPrescription) && StrUtil.isEmpty(recomVO.getESignLink()) && ObjectUtil.equals(combinationPrescription.getPrescriptionFlowType(), 1))) {
            String eSignLink = this.recomCreaterService.eSignLink(recomEsignDTO);
            recomVO.setESignLink(eSignLink);
        }
        LOGGER.info("[recom]保存处方单end. cost:{}", System.currentTimeMillis() - start);
        return recomVO;
    }

    /**
     * @param doctorId
     * @param vo
     * @return
     * @throws BusinessException
     * @Author guoyongxiang
     * @Date 2017年8月2日
     * @since 1.0.0
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public RecomVO saveRecom(Long doctorId, RecomParamVO vo, RecomEsignDTO recomEsignDTO, Long ucUserId) throws BusinessException {

        RecomUserInfoBO userInfo = null;

        //预病历校验
        checkAdvanceMedicalRecord(vo, recomEsignDTO);

        //v2.18新增医生是否停用校验
        try {
            userInfo = this.remoter.getUserInfo(doctorId, vo.getPatientId());
        } catch (BusinessException e) {
            throw new BusinessException(ExceptionCodes.DOCTOR_ENABLE);
        }

        // 获取医生信息
        RecomDoctorBO doctorInfo = userInfo.getDoctor();

        String parentInstanceSn = StrUtil.isNotEmpty(vo.getUnpackPrescriptionParenSn())
                ? vo.getUnpackPrescriptionParenSn() : SerialNumberUtil.genRecomNumber(PropertyValueConstants.UNITE_PRESCRIPTION_SN_PRE, doctorInfo.getDepartmentId());

        //缓存开方参数
        savePrescriptionParamCache(parentInstanceSn, vo);

        //父处方关联推荐方
        combinationPrescriptionDeal(vo, parentInstanceSn);

        // 保存虚拟推荐方（关联推荐方、关联治疗方案）
        List<SaveVirtualCombinationVO> saveVirtualCombinationVOList = virtualCombinationPrescriptionDeal(vo);

        // 处方新药费价格校验
        verifyMedicineFee(vo, ucUserId);

        //获取下一个预病历
        PendingProcessingAmrVO amrVO = recomUtil.getNextAdvanceMedicalRecord(vo.getAdvanceMedicalRecordId());

        //单健康用品逻辑，不校验复诊日期、诊断、用药周期
        boolean isHealth = saveHealthPrescription(vo, recomEsignDTO);
        if (BooleanUtil.isTrue(isHealth)) {
            List<HealthPrescriptionResultVO> healthPrescriptions = recomEsignDTO.getHealthPrescriptions();
            HealthPrescriptionResultVO healthPrescriptionResultVO = healthPrescriptions.stream().findFirst().orElse(new HealthPrescriptionResultVO());
            if (Objects.nonNull(vo.getRequireId()) && vo.getRequireId() > 0) {
                try {
                    //更新求药申请状态为已续方
                    medicationRequireService.handleRequireV2(vo.getRequireId(), MedicationRequire.APPLY_STATUS_REPEAT, vo.getAutoRequire(), healthPrescriptionResultVO.getParentSn());
                } catch (BusinessException e) {
                    LOGGER.error("更新续方申请状态异常：msg={}", e.getMessage());
                }
                // 续方成功，关闭医生的续方待办
                backlogHandler.closePatientApplyXuFangBacklog(vo.getRequireId());

                try {
                    log.info("医生点击已开方 完成续方工单 requireId:{}", vo.getRequireId());
                    adAssistantFeignClient.completeWorkerOrderByRequireMedicationId(vo.getRequireId());
                } catch (Exception e) {
                    log.error("医生点击已开方 完成续方工单失败 requireId:{} e:", vo.getRequireId(), e);
                }
            }
            return RecomVO.builder().authorizeSign(1).recomId(healthPrescriptionResultVO.getId())
                    .parentInstanceSn(healthPrescriptionResultVO.getParentSn())
                    .pendingProcessingAmrVO(amrVO)
                    .combinationPrescription(CombinationPrescriptionBO.builder()
                    .prescriptionBusinessType(PrescriptionBusinessTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())
                    .parentInstanceSn(healthPrescriptionResultVO.getParentSn()).build())
                    .associateVirtualCombinationList(saveVirtualCombinationVOList)
                    .build();

        }

        //复诊日期校验
        if (!recomUtil.checkReserveParam(vo.getRevisitRemindInfo())) {
            throw new BusinessException(BusinessExceptionEnum.RESERVE_DATE_EXCEPTION.getCode(), BusinessExceptionEnum.RESERVE_DATE_EXCEPTION.getValue());
        }
        BusinessUserIdDTO businessUserIdDTO = BusinessUserIdDTO.builder().doctorId(doctorId).build();
        if (PatientUtils.checkPatientIdExist(vo.getPatientId())) {
            businessUserIdDTO.setPatientId(vo.getPatientId());
        }
        UcUserIdVO data = ucUserFacade.businessId2ucId(businessUserIdDTO).getData();
        if (data == null) {
            throw new BusinessException(ExceptionCodes.UC_ID_ERROE, "获取用户中心id失败");
        }
        vo.setUcDoctorId(data.getUcDoctorId());
        if (ObjectUtil.isNull(vo.getAdvanceMedicalRecordId())) {
            vo.setUcPatientId(data.getUcPatientId());
        }

        //推荐信息校验
        this.verifyParams(doctorId, vo);

        Integer doctorAgencyId = cmsRecordAgencyImpl.getDoctorAgencyId(doctorId);

        // 医生推药条件校验
        verifyRecomLimit(doctorInfo);

        /**
         * 药品库存及状态校验
         */
        checkProductStatus(vo.getItems(), doctorAgencyId, doctorInfo);
        checkHealthProductStatus(vo.getHealthProducts(), doctorInfo, doctorAgencyId);
        //校验推荐处方(旧联合用药逻辑)
        CombinationPrescriptionBO combinationPrescriptionBO = checkCombinationPrescription(vo, parentInstanceSn, doctorInfo);

        if (ObjectUtil.isNotNull(combinationPrescriptionBO) && ObjectUtil.equals(combinationPrescriptionBO.getPrescriptionFlowType(), ChineseConstant.CHINESE)) {
            return RecomVO.builder()
                    .recomId(combinationPrescriptionBO.getRecommendId())
                    .changedRemarkName(false)
                    .parentInstanceSn(combinationPrescriptionBO.getParentInstanceSn())
                    .recordId(null)
                    .authorizeSign(combinationPrescriptionBO.getAuthorizeSign())
                    .eSignLink(combinationPrescriptionBO.getESignLink())
                    .combinationPrescription(combinationPrescriptionBO)
                    .pendingProcessingAmrVO(amrVO)
                    .associateVirtualCombinationList(saveVirtualCombinationVOList)
                    .build();
        }

        /**
         * 增加固化商品价格和商品名称
         */
        this.syncNewestPrice(vo, doctorAgencyId);

        // 保存推荐单记录
        MedicationRecom recom = this.saveRecomHandle(doctorId, vo, doctorInfo.getDepartmentId(), doctorAgencyId);

        // 保存处方信息
        RecomInfoDTO recomInfoDTO = this.saveRecomInfoHandle(recom.getId(), vo, userInfo);

        //保存处方父实例和子实例
        saveParentInstanceAndChildInstance(doctorInfo, recom, parentInstanceSn, vo);

        // 保存处方维表信息,增加了父处方编号
        Map<String, Object> pushRecomDeptMap = Maps.newHashMapWithExpectedSize(8);
        pushRecomDeptMap.put("category", 1);
        pushRecomDeptMap.put("doctorId", recom.getDoctorId());
        // 以前字段的命名真混乱啊,这期不好改.....
        pushRecomDeptMap.put("orderSn", recom.getSerialNumber());
        pushRecomDeptMap.put("orderId", recom.getId());
        pushRecomDeptMap.put("parentInstanceSn", parentInstanceSn);
        String message = JSONUtil.toJsonStr(pushRecomDeptMap);
        b2cFeignClient.pushRecomDept(message);
        log.info("保存处方维表信息,参数为:{}", message);

        // 保存药品政策关联关系
        batchSaveMedicationPolicy(vo, recom);

        // 推荐id放到病历中,并保存病历信息为暂存
        String recordId = null;
        DrCaseParams params = vo.getCaseParams();
        if (params != null) {
            params.setRecommendId(recom.getId());
            params.setPatientProfileId(recom.getPatientProfileId());
            try {
                DrRecordIdBO recordIdBO = emrFeignClient.saveDrCase(params);
                recordId = recordIdBO.getRecordId();
            } catch (Exception e) {
                LOGGER.warn("保存病历错误");
                throw new BusinessException(ExceptionCodes.FAILED);
            }
        }

        Integer authorizeSign = userInfo.getDoctor().getAuthorizeSign();

        recomEsignDTO.setRecom(recom);
        recomEsignDTO.setUserInfoBO(userInfo);
        recomEsignDTO.setMedicationRecomInfo(recomInfoDTO.getRecomInfo());
        recomEsignDTO.setItemParamVO(vo.getItems());
        recomEsignDTO.setAuthorizeSign(authorizeSign);
        recomEsignDTO.setParentInstanceSn(parentInstanceSn);
        recomUtil.cacheTreatmentServiceFeeSettingLogAddRequest(vo.getRecommendCureParamVO(), recom.getId(), parentInstanceSn, recom.getSerialNumber(), recom.getUcPatientId(), recom.getUcDoctorId(), RecomTypeEnum.RECOM_TYPE_WESTERN.getValue());
        if (Objects.nonNull(vo.getAddPlanEndTimeForRecommendRequest()) && Objects.nonNull(vo.getAddPlanEndTimeForRecommendRequest().getPlanEndDate())) {
            // 设置就不推送直接保存
            vo.getAddPlanEndTimeForRecommendRequest().setRecommendSerialNumberList(Collections.singletonList(recom.getSerialNumber()));
            recomUtil.addPlanEndTimeForRecommend(vo.getAddPlanEndTimeForRecommendRequest(), recom);
        }

        recomUtil.newDARecommendAndCompleteRequireMedicationWorkOrder(recom);
        recomUtil.newBDRecommendAndCompleteRequireMedicationWorkOrder(recom);

        // 西药处方发送：处理预保存复诊预约单
        recomUtil.preSaveReserveInfo(recom, vo.getRevisitRemindInfo(), vo.getAdvanceMedicalRecordId(), vo.getAdvanceMedicalRecordType());

        // 如果是医患首次开方的场景，更新患者的基础信息
        firstPrescriptionUpdateBaseInfo(vo.getPatientId(), vo, parentInstanceSn);

        return RecomVO.builder()
                .recomId(recom.getId())
                .changedRemarkName(false)
                .recordId(recordId)
                .authorizeSign(authorizeSign)
                .combinationPrescription(combinationPrescriptionBO)
                .parentInstanceSn(parentInstanceSn)
                .pendingProcessingAmrVO(ObjectUtil.equals(authorizeSign, PropertyValueConstants.YES_AUTHORIZATION_SIGN) ? amrVO : null)
                .associateVirtualCombinationList(saveVirtualCombinationVOList)
                .build();
    }

    private List<SaveVirtualCombinationVO> virtualCombinationPrescriptionDeal(RecomParamVO vo) {
        List<SaveVirtualCombinationVO> voList = new ArrayList<>();
        try {
            log.info("保存虚拟推荐方，入参vo:{}", JSONObject.toJSONString(vo));
            if (CollectionUtil.isEmpty(vo.getRecomTemplateSnList())) {
                return null;
            }
            // 获取所有符合条件的父实例号
            List<String> parentInstanceSnList = vo.getRecomTemplateSnList().stream()
                    .filter(s -> s.startsWith(PropertyValueConstants.UNITE_PRESCRIPTION_SN_PRE))
                    .collect(Collectors.toList());
            if (CollectionUtil.isEmpty(parentInstanceSnList)) {
                return null;
            }
            // 批量生成虚拟编码请求
            List<GenerateCombinedProductCodeDTO> codeRequests = parentInstanceSnList.stream()
                    .map(sn -> GenerateCombinedProductCodeDTO.builder()
                            .code(ProductTypeEnum.VIRTUAL_COMBINATION_PRESCRIPTION.getCode())
                            .date(DateUtil.getCurrentDate())
                            .build())
                    .collect(Collectors.toList());
            // 批量生成虚拟编码
            List<GenerateCombinedProductCodeDTO> codeResults = productFeignPlus.generateCombinedProductCode(codeRequests);
            // 验证生成的编码数量
            if (CollectionUtil.isEmpty(codeResults) || codeResults.size() != parentInstanceSnList.size()) {
                log.error("虚拟推荐方生成数量不匹配，请求数量:{}，返回数量:{}", parentInstanceSnList.size(), codeResults == null ? 0 : codeResults.size());
                return null;
            }
            // 遍历所有父实例号
            for (int i = 0; i < parentInstanceSnList.size(); i++) {
                String parentSn = parentInstanceSnList.get(i);
                String virtualSn = codeResults.get(i).getSn();

                if (StrUtil.isEmpty(virtualSn)) {
                    log.error("虚拟推荐方生成为空，父实例号:{}", parentSn);
                    continue;
                }

                // 查询redis对应的推荐方SN
                String treatmentAndCombinationSnRedisKey = RedisKeyGenerator.getSaveTreatmentAndCombinationSn(parentSn);
                String combinationSn = RedisUtils.getString(treatmentAndCombinationSnRedisKey);

                SaveVirtualCombinationVO virtualCombinationVO = SaveVirtualCombinationVO.builder()
                        .parentInstanceSn(parentSn)
                        .combinationSn(combinationSn)
                        .virtualCombinationSn(virtualSn)
                        .build();

                voList.add(virtualCombinationVO);

                // 构建MQ消息
                VirtualCombinationMqMsg mqMsg = VirtualCombinationMqMsg.builder()
                        .virtualCombinationSn(virtualSn)
                        .parentInstanceSn(parentSn)
                        .build();

                try {
                    // 发送MQ消息
                    mqMessageHandler.sendMsg(mqTopicConfig.getSaveVirtualCombinationTopic(), mqTopicConfig.getSaveVirtualCombinationTag(), mqMsg);
                } catch (Exception e) {
                    log.error("发送MQ消息失败，父实例号:{}，虚拟编码:{}", parentSn, virtualSn, e);
                }
            }
        } catch (Exception e) {
            log.error("虚拟推荐方处理失败，recomTemplateSnList:{}", vo.getRecomTemplateSnList(), e);
        }
        return voList;
    }

    /**
     * 如果是医患首次开方的场景，更新患者的基础信息
     *
     * @author liuqiuyi
     * @date 2025/8/18 13:49
     */
    private void firstPrescriptionUpdateBaseInfo(Long patientId, RecomParamVO vo, String parentInstanceSn) {
        // 1.如果患者已经实名认证，或者name字段不为空，不进行同步
        PatientVO patient = patientFacadePlus.selectById(patientId);
        if (ObjectUtil.isNull(patient) || Objects.equals(patient.getStatus(), Patient.REAL_STATUS_SUCCESS)) {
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
            updatePatientBaseInfoMqMsg = UpdatePatientBaseInfoMqMsg.builder()
                    .patientProfileId(vo.getPatientProfileId())
                    .patientName(vo.getPatientName())
                    .patientId(vo.getPatientId())
                    .ucPatientId(vo.getUcPatientId())
                    .age(vo.getPatientAge())
                    .gender(vo.getPatientGender().toString())
                    .businessId(parentInstanceSn)
                    .build();
            mqMessageHandler.sendMsg(mqTopicConfig.getRecommendUpdatePatientBaseInfoTopic(), mqTopicConfig.getRecommendUpdatePatientBaseInfoTag(), updatePatientBaseInfoMqMsg);
            log.info("发送更新患者基础信息异步mq，参数为：{}", JSONObject.toJSONString(updatePatientBaseInfoMqMsg));
        } catch (Exception e) {
            log.info("患者首次开方更新患者基础信息失败，参数为：{}", JSONObject.toJSONString(updatePatientBaseInfoMqMsg), e);
        }
    }

    private void combinationPrescriptionDeal(RecomParamVO vo, String parentInstanceSn) {
        //发送异步mq判断推荐方是否修改并保存推荐方关联表
        log.info("sendMqRecomRelation vo:{},parentInstanceSn:{}", JSONObject.toJSONString(vo), parentInstanceSn);
        if (CollectionUtil.isNotEmpty(vo.getRecomTemplateSnList())) {
            DealRecomRelationMqMsg recomRelationMqMsg = DealRecomRelationMqMsg.builder()
                    .recomTemplateSnList(vo.getRecomTemplateSnList())
                    //取item中汇总后完整的中西药品
                    .westernMedicines(BeanUtil.copyToList(vo.getItems(), com.drstrong.health.common.vo.recom.RecomItemParamVO.class))
                    .protocolPrescriptions(BeanUtil.copyToList(vo.getAgreementPres(), com.drstrong.health.common.dto.recommend.UnionPrescriptionInfoDTO.class))
                    .healthProducts(BeanUtil.copyToList(vo.getHealthProducts(), com.drstrong.health.common.dto.recommend.SkuInfo.class))
                    .parentInstanceSn(parentInstanceSn)
                    .build();
            mqMessageHandler.sendMsg(mqTopicConfig.getPrescriptionRecommendationRelationTopic(), mqTopicConfig.getPrescriptionRecommendationRelationTag(), recomRelationMqMsg);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String eSignLink(RecomEsignDTO recomEsignDTO) {
        // 保存处方文件&预签署
        String eSignLink = "";
        // 用药建议得在完善信息后操作签署文件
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
            eSignLink = this.savePrescriptionFile(recomEsignDTO.getUserInfoBO(), recomEsignDTO.getRecom(), recomEsignDTO.getMedicationRecomInfo(), recomEsignDTO.getItemParamVO());
        }
        if (Objects.equals(PropertyValueConstants.YES_AUTHORIZATION_SIGN, recomEsignDTO.getAuthorizeSign()) || recomEsignDTO.getRecom().getDoctorId() == 1003893L) {
            sendWesternImMessage(recomEsignDTO);
        }
        return eSignLink;
    }

    /**
     * 处方商品库存校验
     *
     * @param items
     * @param agencyId
     * @throws BusinessException
     */
    private void checkProductStatus(List<RecomItemParamVO> items, Integer agencyId, RecomDoctorBO doctorInfo) throws BusinessException {
        if (CollectionUtils.isEmpty(items)) {
            return;
        }
        List<RecommendSkuInfo> recommendSkuInfoList = Lists.newArrayList();
        for (RecomItemParamVO item : items) {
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
                .enableCompatibleOld(Boolean.TRUE)
                .build();
        List<RecommendSkuInfoVO> recommendSkuInfoVOList = productBussinessRemoteApi.checkProductStatus(recommendSkuRequest).getData();
        for (RecommendSkuInfoVO recommendSkuInfoVO : recommendSkuInfoVOList) {
            if (RecommendSkuInfoVO.INVENTORY_SHORTED_YES.equals(recommendSkuInfoVO.getInventoryStatus())) {
                throw new BusinessException(ExceptionCodes.INSUFFICIENT_DRUG_INVENTORY, recommendSkuInfoVO.getSkuName() + "库存不足,请更换药品");
            }
        }

        /**
         * sku处于下架/禁售/屏蔽状态
         */
        List<RecommendSkuInfoVO> errorSkuList = recommendSkuInfoVOList.stream().filter(i -> i.getSkuStatus() == SkuStatusBO.STATUS_NORMAL
                || i.getSaleStatus().equals(RecommendSkuInfoVO.BAN_ON_SALE_YES)).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(errorSkuList) || items.size() != recommendSkuInfoVOList.size()) {
            LOGGER.error("存在已下架或失效药品：{}", errorSkuList);
            throw new BusinessException(ExceptionCodes.INSUFFICIENT_DRUG_INVENTORY, "药品已下架,请更换药品");
        }
    }

    private void checkHealthProductStatus(List<SkuInfo> items, RecomDoctorBO doctorInfo, Integer agencyId) throws BusinessException {
        if (CollUtil.isEmpty(items)) {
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
                throw new BusinessException(ExceptionCodes.INSUFFICIENT_DRUG_INVENTORY, recommendSkuInfoVO.getSkuName() + "库存不足,请更换药品");
            }
        }

        /**
         * sku处于下架/禁售/屏蔽状态
         */
        List<RecommendSkuInfoVO> errorSkuList = recommendSkuInfoVOList.stream().filter(i -> i.getSkuStatus() == SkuStatusBO.STATUS_NORMAL
                || i.getSaleStatus().equals(RecommendSkuInfoVO.BAN_ON_SALE_YES)).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(errorSkuList) || items.size() != recommendSkuInfoVOList.size()) {
            log.error("存在已下架或失效药品:{}", errorSkuList);
            throw new BusinessException(ExceptionCodes.INSUFFICIENT_DRUG_INVENTORY, "药品已下架,请更换药品");
        }
    }

    /**
     * 同步最新sku价格
     */
    private void syncNewestPrice(RecomParamVO vo, Integer agencyId) throws BusinessException {
        if (Objects.isNull(vo) || CollectionUtil.isEmpty(vo.getItems())) {
            return;
        }

        LOGGER.info("start invoke syncNewestInfo,param={};", JSONObject.toJSON(vo));
        Map<Long, Integer> skuInfo = vo.getItems().stream().collect(toMap(RecomItemParamVO::getSkuId, RecomItemParamVO::getQuantity));
        List<MedicationBoxVO> medicationBoxVOList = getProductList(skuInfo, agencyId);
        Map<Long, MedicationBoxVO> map = medicationBoxVOList.stream().collect(toMap(MedicationBoxVO::getSkuId, s -> s));
        //设置药品价格到推荐详情
        vo.getItems().stream().forEach(s -> {
            MedicationBoxVO boxVO = map.get(s.getSkuId());
            if (boxVO != null) {
                s.setSalePrice(boxVO.getSalePrice());
                s.setProductName(boxVO.getName());
                s.setCommonName(boxVO.getCommonName());
                s.setRecomName(boxVO.getRecomName());
                s.setActivityType(Objects.nonNull(boxVO.getSkuPackageCode()) ? 1 : 0);
                s.setSkuPackageCode(Objects.nonNull(boxVO.getSkuPackageCode()) ? boxVO.getSkuPackageCode() : StrUtil.EMPTY);
            }
        });
    }

    /**
     * 供应链四期新增 - 代替getMedicationList
     *
     * @param skuInfo
     * @return
     */
    @Override
    public List<MedicationBoxVO> getProductList(Map<Long, Integer> skuInfo, Integer agencyId) {
        List<RecommendSkuInfo> recommendSkuInfoList = Lists.newArrayList();
        for (Long skuID : skuInfo.keySet()) {
            Integer quantity = skuInfo.get(skuID);
            recommendSkuInfoList.add(RecommendSkuInfo.builder()
                    .skuId(skuID)
                    .quantity(quantity)
                    .build());
        }
        RecommendSkuRequest recommendSkuRequest = RecommendSkuRequest.builder()
                .agencyId(agencyId)
                .enableCompatibleOld(Boolean.TRUE)
                .recommendSkuInfoList(recommendSkuInfoList)
                .build();
        ResultVO<List<ProductBoxBO>> resultVO = productBussinessRemoteApi.getProductList(recommendSkuRequest);
        if (Objects.isNull(resultVO) || CollectionUtil.isEmpty(resultVO.getData())) {
            throw new BusinessException(ExceptionCodes.FAILED);
        }
        List<MedicationBoxVO> retList = Lists.newArrayList();
        for (ProductBoxBO productBox : resultVO.getData()) {
            MedicationBoxVO medicationBoxVO = new MedicationBoxVO();
            BeanUtils.copyProperties(productBox, medicationBoxVO);
            medicationBoxVO.setPrescribed(productBox.isPrescribed());
            medicationBoxVO.setDrugType(productBox.getDrugType());
            medicationBoxVO.setMedicineAttributeId(productBox.getMedicineAttributeId());
            medicationBoxVO.setIsRecommend(productBox.getRecommendFlag());
            if (Objects.nonNull(productBox.getSkuPackageInfoVO())) {
                medicationBoxVO.setSkuPackageCode(productBox.getSkuPackageInfoVO().getPackageCode());
            }
            medicationBoxVO.setSkuLabelInfoVOList(productBox.getSkuLabelInfoVOList());
            medicationBoxVO.setImageUrlList(productBox.getImageUrlList());
            List<SkuVO> skus = new ArrayList<>();
            for (ProductSkuBO skuBO : productBox.getSkus()) {
                SkuVO skuVO = new SkuVO();
                skuVO.setName(skuBO.getName());
                skuVO.setSkuId(skuBO.getSkuId());
                skuVO.setSalePrice(skuBO.getSalePrice());
                skuVO.setIsDefault(skuBO.getDefaultFlag());
                skus.add(skuVO);
            }
            medicationBoxVO.setSkus(skus);
            // 是否诊所医生
            medicationBoxVO.setModifyFlag(false);
            // 是否已调价
            medicationBoxVO.setModified(productBox.isModified());
            // 市场积分
            medicationBoxVO.setMarketPoint(productBox.getMarketPoint());
            retList.add(medicationBoxVO);
        }
        return retList;
    }

    /**
     * 待删除 todo
     *
     * @param skuIds
     * @return
     */
    @Override
    public List<MedicationBoxVO> getMedicationList(List<Long> skuIds) {
        List<ProductBoxBO> productBoxes = b2cFeignClient.productList(StringUtils.join(skuIds, ","));
        List<MedicationBoxVO> retList = new ArrayList<>();
        for (ProductBoxBO productBox : productBoxes) {
            MedicationBoxVO vo = new MedicationBoxVO();
            BeanUtils.copyProperties(productBox, vo);
            vo.setPrescribed(productBox.isPrescribed());
            vo.setDrugType(productBox.getDrugType());
            vo.setMedicineAttributeId(productBox.getMedicineAttributeId());
            vo.setIsRecommend(productBox.getRecommendFlag());
            List<SkuVO> skus = new ArrayList<>();
            for (ProductSkuBO skuBO : productBox.getSkus()) {
                SkuVO skuVO = new SkuVO();
                skuVO.setName(skuBO.getName());
                skuVO.setSkuId(skuBO.getSkuId());
                skuVO.setSalePrice(skuBO.getSalePrice());
                skuVO.setIsDefault(skuBO.getDefaultFlag());
                skus.add(skuVO);
            }
            vo.setSkus(skus);
            // 是否诊所医生
            vo.setModifyFlag(false);
            // 是否已调价
            vo.setModified(productBox.isModified());
            // 市场积分
            vo.setMarketPoint(productBox.getMarketPoint());
            retList.add(vo);
        }
        return retList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RecomResultVO saveRecomConfirm(Long doctorId, Long recomId, Boolean force, String recordId, String uniqueId) throws BusinessException {


        long start = System.currentTimeMillis();
        // 查询推荐数据
        MedicationRecom recom = medicationRecomDao.get(recomId);
        if (recom == null) {
            LOGGER.warn("[recom]推荐不存在recomId:{}, doctorId:{}", recomId, doctorId);
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_EXITS);
        }

        // 获取医生患者信息(手机),同时校验医生是否账号停用
        RecomUserInfoBO userInfo = null;
        try {
            userInfo = remoter.getUserInfo(doctorId, recom.getPatientId());
        } catch (BusinessException e) {
            throw new BusinessException(ExceptionCodes.DOCTOR_ENABLE);
        }

        // 查询推荐药品详情列表
        List<MedicationRecomDetail> detail = medicationRecomDetailDao.findByRecommendId(recomId);

        // 查询推荐处方信息
        DrMedicationRecomInfo recomInfo = medicationRecomInfoDao.getRecomInfoByRecomId(recomId);

        LOGGER.info("[recom cost]推荐表信息查询 recomId:{}, cost:{}", recomId, System.currentTimeMillis() - start);

        start = System.currentTimeMillis();

        LOGGER.info("[recom cost]查询医生信息 recomId:{}, cost:{}", recomId, System.currentTimeMillis() - start);

        // 业务逻辑状态校验
        verifyRecomConfirmInfo(recomId, doctorId, recom.getPatientId(), recom.getForceRecom(), force, recomInfo, userInfo);
        recom.setForceRecom(MedicationRecom.FORCE_RECOM_STATUS_SEND);

        if (force != null && force) {
            // 不电子签名-需要签名医生-签名失败，强制推荐
            medicationRecomInfoDao.updateDoctorSignStatus(recom.getId(), DrMedicationRecomInfo.DOCTOR_SIGN_STATUS_FAIL, null);

            recom.setForceRecom(MedicationRecom.FORCE_RECOM_STATUS_FORCE_SEND);
        }

        IMSendResultDTO recomSendDTO = sendRecomMessage(recom, detail, recomInfo, recordId);
        //返回vo
        RecomResultVO recomRecordVO = new RecomResultVO();
        //一键续方的处方不开启会话
        if (recom.getRequireId() == null || recom.getRequireId() == 0L) {
            LOGGER.info("处方没有required");
            start = System.currentTimeMillis();
            // 向IM发送推药消息
            LOGGER.info("[recom cost]发送IM消息 recomId:{}, cost:{}", recomId, System.currentTimeMillis() - start);

            // 更新会话表推药标识
            remoter.updateConsultSessionRecomFlag(recomSendDTO.getConsultSessionId());
            recom.setChangedAt(new Date());
            recom.setSessionId(recomSendDTO.getConsultSessionId());
            medicationRecomDao.update(recom);
            recomRecordVO = new RecomResultVO(recomSendDTO.getSessionId(), recomSendDTO.getMessageId(), recomSendDTO.getSendTime(), recomSendDTO.getBeginTime(),
                    recomInfo.getCheckingStatus(), recomSendDTO.getNewSessionFlag(), recomSendDTO.getConsultPayType(),
                    recomSendDTO.getConsultSourceType());
        } else {
            LOGGER.info("处方有required:", recom.getRequireId());
            //如果系统审核，直接推送消息到患者 v2.18改为不管是不是系统审核都发送
            recomRecordVO = new RecomResultVO(recomSendDTO.getSessionId(), recomSendDTO.getMessageId(), recomSendDTO.getSendTime(), recomSendDTO.getBeginTime(),
                    recomInfo.getCheckingStatus(), recomSendDTO.getNewSessionFlag(), recomSendDTO.getConsultPayType(),
                    recomSendDTO.getConsultSourceType());
            //recomMessageService.sendPtMessage(doctorId, recomInfo.getPatientId(), recomId, detail);
            try {
                //更新求药申请状态为已续方
                medicationRequireService.handleRequire(recom.getRequireId(), MedicationRequire.APPLY_STATUS_REPEAT, null);
            } catch (BusinessException e) {
                LOGGER.error("更新续方申请状态异常：msg={}", e.getMessage());
            }

        }

        start = System.currentTimeMillis();
        // 重置推药提醒
        rePurchaseRemindReset(recom.getPatientId());
        LOGGER.info("[recom cost]重置购药提醒 recomId:{}, cost:{}", recomId, System.currentTimeMillis() - start);
        // 获取诊断信息
        List<DrMedicationRecomDiagnosis> diagnosisByRecomId = medicationRecomDiagnosisDao.getRecomDiagnosisByRecomId(recomId);
        List<String> diagnosis = diagnosisByRecomId.stream().map(DrMedicationRecomDiagnosis::getName).collect(Collectors.toList());
        PatientIntelligentLabelUtil.putDiagnosis(doctorId, recom.getPatientId(), diagnosis);

        // 保存操作日志
        // recomAuditOperationLogService.addLog(recom.getId(), recomInfo.getDoctorName(), RecomAuditOperationLog.TYPE_SEND);

        CrmRecomSettingVO settingVO = recomSettingFunc.getSetting();
        // 同步处方待审核数据
        recomAudit(recom, recomInfo, settingVO.getAudit());

        //处方数量+1
        Integer source = recom.getRecomSource();
        LOGGER.info("--------------进行处方数量加一---------------------");
        if (source != null && (source == MedicationRecom.RECOM_SOURCE_RECOMMEND || source == MedicationRecom.RECOM_SOURCE_MAX_SUGGEST_REGISTER)) {
            //推荐方数量加一,新增字段, 前期先加非空判断
            if (recom.getPrescriptionId() != null) {
                prescriptionRecommendMapper.addFrequency(recom.getPrescriptionId());
                LOGGER.info("推荐方{}数量+1", recom.getPrescriptionId());
            }
        } else if (source != null && source == MedicationRecom.RECOM_SOURCE_COMMON) {
            //常用方数量加一,新增字段, 前期先加非空判断
            if (recom.getPrescriptionId() != null) {
                drCommonPrescriptionMapper.addFrequency(recom.getPrescriptionId());
                LOGGER.info("常用方{}数量+1", recom.getPrescriptionId());
            }
        }

        LOGGER.info("[微信续方数据]:{}", JSON.toJSONString(recomRecordVO));
        return recomRecordVO;
    }

    private void addToCart(Long recomId, Long doctorId, Long patientId, Integer agencyId) throws BusinessException {
        //添加到购物车
        AddCartRecomVO addCartRecomVO = new AddCartRecomVO();
        addCartRecomVO.setId(recomId);
        addCartRecomVO.setDoctorId(doctorId);
        addCartRecomVO.setPatientId(patientId);
        addCartRecomVO.setAgencyId(agencyId);
        addCartRecomVO.setType(AddCartRecomVO.WEST_TYPE);
        List<MedicationRecomDetailVO> medicationRecomDetailVOs = medicationRecomDetailMapper.getMedicationRecomDetailVOs(recomId);
        List<AddCartDetailVO> details = new ArrayList<>();
        medicationRecomDetailVOs.forEach(medicationRecomDetailVO -> {
            AddCartDetailVO addCartDetailVO = new AddCartDetailVO();
            addCartDetailVO.setSkuId(medicationRecomDetailVO.getSkuId());
            addCartDetailVO.setQuantity(medicationRecomDetailVO.getQuantity());
            details.add(addCartDetailVO);
        });
        addCartRecomVO.setDetails(details);
        LOGGER.info("-------------添加西药处方到购物车--------------------recomId:{}, patientId:{}", recomId, patientId);
        b2cFeignClient.addCart(addCartRecomVO);
    }

    /**
     * 保存推荐单主记录
     *
     * @param doctorId
     * @param vo
     * @param departmentId
     * @return
     * @throws BusinessException
     * @Author guoyongxiang
     * @Date 2017年8月1日
     * @since 2.9.0
     */

    private MedicationRecom saveRecomHandle(Long doctorId, RecomParamVO vo, Integer departmentId, Integer agencyId) throws BusinessException {
        // ***********************创建推荐主单记录***********************
        // 校验推荐单外部ext_id是否重复
        MedicationRecom recom = this.medicationRecomDao.getMedicationRecomByExtId(doctorId, vo.getPatientId(), vo.getTimestamp() + "");
        if (recom != null) {
            LOGGER.warn("[recom]推荐单外部推荐号已存在,extId=" + vo.getTimestamp() + ",doctorId=" + doctorId + ",patientId=" + vo.getPatientId() + ",extId="
                    + vo.getTimestamp());
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_ALREADY_EXISTS);
        } else {
            String diagnosis = StringUtils.join(vo.getDiagnosis(), ",");
            String recomName = vo.getRecomName();
            if (StrUtil.isEmpty(recomName)) {
                recomName = StrUtil.EMPTY;
            }
            Integer recomSource = vo.getRecomSource();
            if (recomSource == null) {
                recomSource = 0;
            }
            recom = new MedicationRecom(doctorId, vo.getPatientId(), vo.getTimestamp() + "", MEDICATION_RECOM_EXPIRATION,
                    MedicationRecom.RECOM_TYPE_MANNUL, ObjectUtil.isNotNull(vo.getRequireId()) ? vo.getRequireId() : 0L, MedicationRecom.FORCE_RECOM_STATUS_NOT_SEND, diagnosis,
                    MedicationRecom.RECOM_TYPE_WESTERN, agencyId, recomName, recomSource);
            recom.setRefundStatus(RefundStatusEnum.NO_REFUND.getCode());
        }

        //设置处方ID(推荐方, 常用方)
        recom.setPrescriptionId(vo.getPrescriptionId() != null && vo.getPrescriptionId() > 0 ? vo.getPrescriptionId() : vo.getOriginRecom());
        //设置最初来源ID
        recom.setOriginRecom(vo.getOriginRecom());

        Integer recomSource = Optional.ofNullable(vo.getRecomSource()).orElse(0);
        //设置处方来源
        if (recomSource <= MedicationRecom.RECOM_SOURCE_COMMON || recomSource == MedicationRecom.RECOM_SOURCE_NEW) {
            recom.setPrescriptionSource(recomSource);
            //历史处方/续方开具
        } else if (vo.getPrescriptionId() != null) {
            MedicationRecom medicationRecom = medicationRecomDao.getMedicationRecomById(vo.getPrescriptionId());
            if (ObjectUtil.isNotNull(medicationRecom)) {
                recom.setPrescriptionSource(medicationRecom.getPrescriptionSource());
                recom.setOriginRecom(medicationRecom.getOriginRecom() == null ? vo.getPrescriptionId() : medicationRecom.getOriginRecom());
            }
        }
        recom.setRecomSource(recomSource);
        if (Objects.equals(vo.getIsRegister(), MedicationRecom.IS_REGISTER)) {
            recom.setRecomSource(MedicationRecom.RECOM_SOURCE_REGISTER);
        }

        //【2.2.1常用方来源为推荐方】
        if (recomSource == MedicationRecom.RECOM_SOURCE_COMMON) {
            DrCommonPrescription drCommonPrescription = drCommonPrescriptionDao.getCommonPrescription(vo.getOriginRecom());
            if (drCommonPrescription.getPrescriptionId() != 0L) {
                recom.setPrescriptionSource(MedicationRecom.RECOM_SOURCE_RECOMMEND);
                recom.setOriginRecom(drCommonPrescription.getPrescriptionId());
            }
        }
        //【复诊预约优化二期 选用权重值最大的西药处方，来源为推荐方】
        if (recomSource == MedicationRecom.RECOM_SOURCE_MAX_SUGGEST_REGISTER) {
            recom.setPrescriptionSource(MedicationRecom.RECOM_SOURCE_RECOMMEND);
        }
        // 设置推荐单编号
        recom.setSerialNumber(SerialNumberUtil.genRecomNumber(PropertyValueConstants.MEDICATION_RECOM_SERIAL_PRE, departmentId));

        // 设置推荐类型
        if (vo.getRequireId() > 0L) {
            recom.setType(MedicationRecom.RECOM_TYPE_REQUIRE);
        }
        //设置病历数据收集状态
        recom.setCollectStatus(MedicationRecom.COLLECT_STATUS_AGREE);
        recom.setRefundAmount(0L);
        recom.setRefundStatus((byte) 0);
        //增加推荐来源记录医生端V3.4.0-新增——by gongbaoqiang 2018-10-16
        recom.setStatus(CommonConstant.DOCTOR_RECOM_STATUS_NOT_BUY);
        recom.setVisiable(Constants.STATUS_NO.byteValue());
        //设置安全用药发送标记医生端 V3.4.0-新增——by wanglin 2018-10-22
        recom.setSafeStatus(MedicationRecom.SAFE_STATUS_DEFAULT);
        recom.setInvalid(MedicationRecom.INVALID_DEFAULT);
        recom.setIsModify(Constants.RECOM_MODIFY_IGNORE);
        recom.setMainComplaint(StringUtils.isEmpty(vo.getMainComplaint()) ? "" : vo.getMainComplaint());

        // 查询医生绑定的代表
        try {
            recom.setBusinessId(iBsUserDoctorDao.getBussinessIdByDoctorId(doctorId));
        } catch (Exception e) {
            LOGGER.error("处方增加代表信息出错：" + e);
        }


        //********************************保存处方获取用户中心id********************************************
        recom.setUcPatientId(ObjectUtil.isNull(vo.getUcPatientId()) ? 0L : vo.getUcPatientId());
        recom.setUcDoctorId(vo.getUcDoctorId());
        recom.setPharmacyRemark("");
        if (recom.getPrescriptionSource() == null) {
            recom.setPrescriptionSource(0);
        }
        recom.setAdvice(vo.getAdvice());
        recom.setTaboo(vo.getTaboo());
        recom.setRemark(vo.getRemark());
        RevisitRemindInfoBO bo = vo.getRevisitRemindInfo();
        if (bo != null) {
            recom.setNotNeedReserve(Boolean.TRUE.equals(bo.getNotNeedReserve()) ? YesNoEnum.YES.getValue() : YesNoEnum.NO.getValue());
        }

        // 处理就诊人
        recomUtil.checkAndSetPatientProfileId(recom, recom.getUcDoctorId(), recom.getPatientId(), recom.getUcPatientId(), vo);

        // 获取当前问诊ID
        if (ObjectUtil.notEqual(AdvanceMedicalRecordTypeEnum.MEDICATION_RECOMMENDATION.getValue(), vo.getAdvanceMedicalRecordType())) {
            //recomUtil.getAndNewConsultId(recom.getSessionId(), recom, vo);
            recomUtil.getAndNewConsultIdV2(recom.getSessionId(), recom, vo);
        }

        this.medicationRecomDao.save(recom);
        // ***********************创建处方实例药品详情***********************
        for (RecomItemParamVO item : vo.getItems()) {
            MedicationRecomDetail detail = new MedicationRecomDetail(recom.getId(), item.getProductId(), item.getSkuId(), item.getProductName(),
                    item.getCommonName(), item.getRecomName(), item.getQuantity(), item.getUsage().replaceAll("，", ","), item.getBackup(),
                    item.getDosageCycle(), item.getDosageCycleUnit(), item.getDosageCount(), item.getEachDosageCount(),
                    item.getEachDoseUnit(), item.getDrugCycle(), item.getDrugCycleUnit(), item.getQuantityUnit(), item.getUsageMethod(),
                    item.getUsageTime(), item.getSkuPackageCode(), item.getActivityType(), StringUtils.isBlank(item.getUsageFullName()) ? "" : item.getUsageFullName());
            detail.setSalePrice(new BigDecimal(item.getSalePrice()).intValue());
            this.medicationRecomDetailDao.save(detail);
        }

        // ***********************保存处方实例诊断记录***********************
        savePreInstanceDiagnosis(doctorId, vo, recom);

        //开方关闭补充诊疗记录智能体
        recomUtil.doHandleCloseIntelligentSupplementMedicalRecord(recom.getUcDoctorId(), recom.getUcPatientId());
        return recom;
    }

    private void savePreInstanceDiagnosis(Long doctorId, RecomParamVO vo, MedicationRecom recom) {
        List<DiagnosisVO> diagnosisList = this.drDiagnosisService.updateCommonDiagnosis(doctorId, vo.getDiagnosis());
        //移除不同名诊断   老逻辑，不明白干啥用的
        List<DiagnosisRecomVO> diagnosisInfoList = vo.getDiagnosisInfoList();
        List<DiagnosisRecomVO> newDiagnosisInfoList = new ArrayList<>();
        for (DiagnosisVO diagnosisVO : diagnosisList) {
            //判空兼容老版本
            if (CollectionUtils.isNotEmpty(diagnosisInfoList)) {
                for (DiagnosisRecomVO diagnosisRecomVO : diagnosisInfoList) {
                    if (diagnosisVO.getName().equals(diagnosisRecomVO.getDiagnosisName())) {
                        newDiagnosisInfoList.add(diagnosisRecomVO);
                    }
                }
            }
        }

        List<AddRecomDiagnosisBO> diagnosisBOS = new ArrayList<>();

        for (int i = 0; i < diagnosisList.size(); i++) {
            DiagnosisVO diagnosis = diagnosisList.get(i);
            DiagnosisRecomVO diagnosisRecomVO = new DiagnosisRecomVO();
            if (CollectionUtils.isNotEmpty(newDiagnosisInfoList)) {
                diagnosisRecomVO = newDiagnosisInfoList.get(i);
            }
            diagnosisBOS.add(buildRecomDiagnosisBO(recom.getId(), new DiagnosisVO(diagnosis.getId(), diagnosis.getName(), diagnosis.getType(), diagnosisRecomVO.getRemark()), DiagnosisConstant.DIAGNOSIS));
        }

        // 新增中医诊断
        Optional.ofNullable(vo.getChineseDiagnosis())
                .ifPresent(chineseDiagnosis -> chineseDiagnosis.forEach(cd ->
                        diagnosisBOS.add(buildRecomDiagnosisBO(recom.getId(), new DiagnosisVO(cd.getId(), cd.getName(), null, cd.getRemark()), DiagnosisConstant.CHINESE_DIAGNOSIS))
                ));

        // 新增西医诊断
        Optional.ofNullable(vo.getWesternDiagnosis())
                .ifPresent(westernDiagnosis -> westernDiagnosis.forEach(wd ->
                        diagnosisBOS.add(buildRecomDiagnosisBO(recom.getId(), new DiagnosisVO(wd.getId(), wd.getName(), null, wd.getRemark()), DiagnosisConstant.DIAGNOSIS))
                ));

        if (CollUtil.isEmpty(diagnosisBOS)) {
            log.error("保存处方实例诊断为空,recomId:{}, vo:{}", recom.getId(), JSONUtil.toJsonStr(vo));
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "诊断不能为空");
        }
        // 设置首诊断
        List<AddRecomDiagnosisBO> diagnosis = setFirstDiagnosis(diagnosisBOS, vo.getWesternDiagnosis());

        // 去重：根据类型和ID去除相同的诊断
        Set<String> uniqueDiagnosisSet = new HashSet<>();
        List<AddRecomDiagnosisBO> uniqueDiagnosisBOS = diagnosis.stream()
                .filter(bo -> uniqueDiagnosisSet.add(bo.getType() + "_" + bo.getDiagnosisId()))
                .collect(Collectors.toList());
        medicationRecomDiagnosisService.batchSaveRecommendDiagnosis(uniqueDiagnosisBOS);
        LOGGER.info("[recom cost]保存处方实例诊断关系 recomId:{}", recom.getId());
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

    private List<AddRecomDiagnosisBO> setFirstDiagnosis(List<AddRecomDiagnosisBO> diagnosisBOS, List<Diagnosis> westernDiagnosis) {
        try {
            if (CollUtil.isEmpty(westernDiagnosis)) {
                return diagnosisBOS;
            }
            // 取一个填写的诊断
            Diagnosis diagnosis = westernDiagnosis.get(0);
            // 首先把符合条件的诊断找出来并放到前面
            List<AddRecomDiagnosisBO> result = diagnosisBOS.stream()
                    .filter(i -> Objects.equals(i.getName(), diagnosis.getName()) && Objects.equals(i.getDiagnosisType(), DiagnosisConstant.DIAGNOSIS))
                    .collect(Collectors.toList());

            // 然后把其余的用户添加到后面
            result.addAll(diagnosisBOS.stream()
                    .filter(i -> !Objects.equals(i.getName(), diagnosis.getName()) || Objects.equals(i.getDiagnosisType(), DiagnosisConstant.CHINESE_DIAGNOSIS))
                    .collect(Collectors.toList()));
            return result;
        } catch (Exception e) {
            LOGGER.error("设置首诊异常:{}", e.getMessage());
            return diagnosisBOS;
        }
    }

    /**
     * 保存处方信息
     *
     * @param recomId
     * @param vo
     * @return
     * @throws BusinessException
     * @Author guoyongxiang
     * @Date 2017年8月1日
     * @since 2.9.0
     */
    private RecomInfoDTO saveRecomInfoHandle(Long recomId, RecomParamVO vo, RecomUserInfoBO userInfo) throws BusinessException {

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

        //【用户中心id】
        recomInfo.setUcDoctorId(vo.getUcDoctorId());
        recomInfo.setUcPatientId(Optional.ofNullable(vo.getUcPatientId()).orElse(0L));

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
        recomInfo.setSendType(userInfo.getDoctor().getAuthorizeSign());

        //获取备案医院
//        RecordHospitalDTO recordHospital = this.remoter.getRecordHospitalById(userInfo.getDoctor().getRecordHospitalId());
        RecordHospitalDTO recordHospital = doctorFeignClient.getRecordHospitalById(userInfo.getDoctor().getRecordHospitalId());
        String recordHospitalName = recordHospital.getName() == null ? "" : recordHospital.getName();
        //获取该医生的一级科室（自定义除外）
        String departmentName = this.getDepartmentName(userInfo, recordHospital);
        recomInfo.setDepartmentName(departmentName == null ? "" : departmentName);
        //设置科室和医院信息，生成处方图片使用
        userInfo.getDoctor().setDepartmentName(departmentName);
        userInfo.getDoctor().setHospitalName(recordHospitalName);

        //药师签名状态不能为空
        recomInfo.setPharmacistSignStatus(DrMedicationRecomInfo.PHARMACIST_SIGN_STATUS_UNDO);
        // 未备案或ODC处方图生成失败(处方单所有商品均为非药品)
        recomInfo.setDoctorSignStatus(DrMedicationRecomInfo.DOCTOR_SIGN_STATUS_UNDO);

        // 获取CRM审核开关设置
        this.settingCrmConfig(recomInfo, userInfo.getDoctor().getRecordStatus());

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
        this.medicationRecomInfoDao.save(recomInfo);

        return RecomInfoDTO.builder().recomInfo(recomInfo).build();
    }


    private void saveParentInstanceAndChildInstance(RecomDoctorBO doctorBO, MedicationRecom medicationRecom, String parentInstanceSn, RecomParamVO vo) {
        List<PrescriptionInstanceRelation> relationList = new ArrayList<>();

        PrescriptionInstanceRelation prescriptionInstanceRelation = instanceRelationService.queryByInstanceSn(parentInstanceSn);
        if (Objects.isNull(prescriptionInstanceRelation)) {
            // 创建父实例关联对象
            PrescriptionInstanceRelation parentInstanceRelation = createParentInstanceRelation(doctorBO, medicationRecom, parentInstanceSn, vo);
            relationList.add(parentInstanceRelation);

            //保存预病历-治疗方案关联关系
            saveAmrRelationPrescription(vo, parentInstanceSn);
        }

        // 添加处方实例关联
        List<PrescriptionInstanceRelation> childRelation = buildChildInstance(parentInstanceSn, medicationRecom, vo);
        if (CollectionUtils.isNotEmpty(childRelation)) {
            relationList.addAll(childRelation);
        }
        log.info("保存西药处方父实和子实例关联关系,relationList:{}", JSONUtil.toJsonStr(relationList));
        instanceRelationService.saveBatch(relationList);

        //保存联合处方政策费用信息
        AddPreServicePolicyBO addPreServicePolicyBO = AddPreServicePolicyBO.builder().servicePackageCode(vo.getServicePackageCode())
                .doctorSelfSetFee(BigDecimal.ZERO).servicePackageFee(vo.getServicePackageFee()).parentInstanceSn(parentInstanceSn).currentRoleId(vo.getCurrentRoleId()).build();
        instanceServicePolicyService.savePrescriptionInstanceServicePolicy(addPreServicePolicyBO);
        // 用药建议优先保存金额数据，后续审核重新计算，以免查看详情计算未结束导致价格为0
        recomUtil.updateInstanceServicePolicyForAdvance(vo, parentInstanceSn);
    }

    private List<PrescriptionInstanceRelation> buildChildInstance(String parentInstanceSn, MedicationRecom medicationRecom, RecomParamVO vo) {
        List<PrescriptionInstanceRelation> relationList = new ArrayList<>();
        // 添加处方实例关联
        if (ObjectUtil.isNotEmpty(medicationRecom)) {
            PrescriptionInstanceRelation recomInstance = createInstanceRelation(medicationRecom.getId(), medicationRecom.getSerialNumber(), PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue(), PrescriptionBusinessTypeEnum.ORDINARY.getValue(), parentInstanceSn,
                    medicationRecom.getDoctorId(), medicationRecom.getUcDoctorId(), medicationRecom.getPatientId(), medicationRecom.getUcPatientId(), medicationRecom.getAgencyId(), vo.getPrescriptionNum());

            // 处理就诊人
//            recomUtil.doHandlePatientProfileId(medicationRecom, recomInstance);
            recomUtil.doHandlePatientProfileIdAndVo(medicationRecom, recomInstance, vo);

            String prescriptionSn = vo.getPrescriptionSn();
            if (StrUtil.isNotEmpty(prescriptionSn)) {
                recomInstance.setPrescriptionSn(prescriptionSn);
            }
            relationList.add(recomInstance);
        }
        return relationList;
    }

    private PrescriptionInstanceRelation createParentInstanceRelation(RecomDoctorBO doctorBO, MedicationRecom medicationRecom, String parentInstanceSn, RecomParamVO vo) {
        PrescriptionInstanceRelation parentInstanceRelation = new PrescriptionInstanceRelation();

        // 处理就诊人
//        recomUtil.doHandlePatientProfileId(medicationRecom, parentInstanceRelation);
        recomUtil.doHandlePatientProfileIdAndVo(medicationRecom, parentInstanceRelation, vo);

        parentInstanceRelation.setInstanceSn(StrUtil.isNotEmpty(parentInstanceSn) ? parentInstanceSn : SerialNumberUtil.genRecomNumber(PropertyValueConstants.UNITE_PRESCRIPTION_SN_PRE, doctorBO.getDepartmentId()));
        String prescriptionSn = vo.getPrescriptionSn();
        Integer prescriptionNum = Optional.ofNullable(vo.getPrescriptionNum()).orElse(1);
        Integer instanceType = PrescriptionTypeEnum.UNITE_PARENT_PRESCRIPTION.getValue();
        Integer instanceBusinessType = PrescriptionBusinessTypeEnum.ORDINARY.getValue();
        if (StrUtil.isNotEmpty(parentInstanceSn) && parentInstanceSn.startsWith(PropertyValueConstants.RECOMMEND_PRESCRIPTION_SN_PRE)) {
            instanceType = PrescriptionTypeEnum.RECOMMENDED_PRESCRIPTION.getValue();
            instanceBusinessType = PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue();
            parentInstanceRelation.setPrescriptionSn(prescriptionSn);
        }
        parentInstanceRelation.setInstanceType(instanceType);
        parentInstanceRelation.setInstanceBusinessType(instanceBusinessType);
        parentInstanceRelation.setAgencyId(medicationRecom.getAgencyId());
        setInstanceRelationAttributes(parentInstanceRelation, medicationRecom.getDoctorId(), medicationRecom.getUcDoctorId(), medicationRecom.getPatientId(), medicationRecom.getUcPatientId(), StrUtil.EMPTY, prescriptionNum);
        return parentInstanceRelation;
    }

    private PrescriptionInstanceRelation createInstanceRelation(Long instanceId, String instanceSn, int instanceType, int instanceBusinessType,
                                                                String parentSn, Long doctorId, Long ucDoctorId, Long patientId, Long ucPatientId,
                                                                Integer agencyId, Integer prescriptionNum) {
        PrescriptionInstanceRelation instanceRelation = new PrescriptionInstanceRelation();
        instanceRelation.setInstanceId(instanceId);
        instanceRelation.setInstanceSn(instanceSn);
        instanceRelation.setInstanceType(instanceType);
        instanceRelation.setInstanceBusinessType(instanceBusinessType);
        instanceRelation.setAgencyId(agencyId);
        setInstanceRelationAttributes(instanceRelation, doctorId, ucDoctorId, patientId, ucPatientId, parentSn, prescriptionNum);
        return instanceRelation;
    }

    private void setInstanceRelationAttributes(PrescriptionInstanceRelation instanceRelation, Long doctorId, Long ucDoctorId, Long patientId, Long ucPatientId, String parentSn, Integer prescriptionNum) {
        instanceRelation.setDoctorId(doctorId);
        instanceRelation.setUcDoctorId(ucDoctorId);
        instanceRelation.setPatientId(patientId);
        instanceRelation.setUcPatientId(ucPatientId);
        instanceRelation.setParentSn(parentSn);
        instanceRelation.setModifyState(0);
        instanceRelation.setDoctorTeamId(0L);
        instanceRelation.setSendState(0);
        instanceRelation.setInstanceNum(ObjectUtil.isNotNull(prescriptionNum) && prescriptionNum > 0 ? prescriptionNum : 1);
    }


    private void verifyParams(Long doctorId, RecomParamVO vo) throws BusinessException {

        List<SkuInfo> healthProducts = vo.getHealthProducts();

        if (vo == null) {
            LOGGER.warn("[recom]推荐单参数对象为空");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        } else if (doctorId == null || vo.getTimestamp() == null || vo.getType() == null || CollUtil.isEmpty(vo.getDiagnosis())) {
            LOGGER.warn("[recom]推荐单必要参数为空doctorId={}, patientId={}, extId={}, type:{}", doctorId, vo.getPatientId(), vo.getTimestamp(), vo.getType());
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_MUST_PARAMS_NULL);
        } else {
            if (CollUtil.isEmpty(vo.getItems()) && CollUtil.isEmpty(vo.getRecommendPres()) && CollUtil.isEmpty(vo.getAgreementPres()) && CollUtil.isEmpty(healthProducts)) {
                LOGGER.warn("[recom]推荐单商品列表为空");
                throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_ITEMS_NULL);
            }
            if (CollUtil.isNotEmpty(vo.getItems())) {
                for (RecomItemParamVO item : vo.getItems()) {
                    if (item.getProductId() == null || item.getSkuId() == null || item.getQuantity() < 1) {
                        LOGGER.warn("[recom]推荐单商品信息缺失或不合法,pid:{}, skuId:{}, quantity:{}, productName:{}", item.getProductId(), item.getSkuId(),
                                item.getQuantity(), item.getProductName());
                        throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_ITEMS_VALID);
                    }

                    // 如果是新版本，需要校验用法用量详情
                    if ((item.isContainUsageDetail() && StringUtils.isBlank(item.getUsageFullName())) && (item.getDosageCycle() == null || StringUtils.isEmpty(item.getDosageCount())
                            || StringUtils.isEmpty(item.getDosageCycleUnit()))) {
                        // 新版用法用量校验.每(几)(日)(几)次必填
                        LOGGER.warn("[recom]推荐单商品信息缺失用法用量详情,dosageCycle: {}, dosageCount:{}, dosageCycleUnit:{}, productName:{}, usages:{} ",
                                item.getDosageCycle(), item.getDosageCount(), item.getDosageCycleUnit(), item.getProductName(), item.getUsage());
                        throw new BusinessException(ExceptionCodes.RECOM_USAGE_UNCOMPLETE_ERROR);
                    }
                    if (item.getDrugCycle() == null || StringUtils.isBlank(item.getDrugCycleUnit())) {
                        LOGGER.warn("[recom]推荐单商品信息缺失用药周期, productName:{}, drugCycle:{}, drugCycleUnit:{} ",
                                item.getProductName(), item.getDrugCycle(), item.getDrugCycleUnit());
                        throw new BusinessException(ExceptionCodes.RECOM_USAGE_UNCOMPLETE_ERROR);
                    }
                }
            }
        }

        if (ObjectUtil.notEqual(AdvanceMedicalRecordTypeEnum.MEDICATION_RECOMMENDATION.getValue(), vo.getAdvanceMedicalRecordType())) {
            // 校验患者姓名、年龄
            String patientName = vo.getPatientName();
            if (!LimitValueConfig.validateLimit(LimitValueConfig.PATIENT_NAME, patientName)) {
                LOGGER.warn("患者姓名长度不符合规定,patientName : {}", patientName);
                throw new BusinessException(ExceptionCodes.INVALID_CONTENT_LENGTH);
            }

            if (patientName != null) {
                LOGGER.debug("患者姓名原始输入: patientName:{}", patientName);
                // 将中文标点符号替换为英文标点符号 from V2.9.2
                patientName = NameUtils.replaceChinesePunctuation(patientName);

                if (!patientName.trim().matches(NameUtils.VALIDATE_REGEX_NAME)) {
                    LOGGER.warn("患者姓名包含特殊字符: patientName:{}", patientName);
                    throw new BusinessException(ExceptionCodes.EMOJI_ERROR);
                }
                vo.setPatientName(patientName);
            }

            Integer patientAge = vo.getPatientAge();
            LimitConfigVO patientAgeConfig = LimitValueConfig.getLimitConfig(LimitValueConfig.PATIENT_AGE);
            // 1-200岁
            if (patientAge == null || patientAge < patientAgeConfig.getMin() || patientAge > patientAgeConfig.getMax()) {
                LOGGER.warn("年龄不合理！ age:{}", patientAge);
                throw new BusinessException(ExceptionCodes.REMARK_AGE_INPUT_INVALID);
            }
            // 校验输入的年龄单位，允许的值（空，周，个月，岁）
            String ageUnit = vo.getPatientAgeUnit();
            if (StringUtils.isNotBlank(ageUnit) && AgeUnitEunm.val(ageUnit) == null) {
                LOGGER.warn("年龄单位不合法！ patientAgeUnit:{}", ageUnit);
                throw new BusinessException(ExceptionCodes.RECOM_AGE_INPUT_INVALID);
            }
        }

        // 校验推荐类型，如果推荐类型不为普通推荐则求药ID必传
        if (vo.getType().equals(MedicationRecom.RECOM_TYPE_REQUIRE)) {
            if (vo.getRequireId() == null || vo.getRequireId() < 1) {
                LOGGER.warn("[recom]回复求药推荐,求药ID无效, requireId=" + vo.getRequireId());
                throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_REQUIREID_VALID);
            }
        } else {
            vo.setType(MedicationRecom.RECOM_TYPE_MANNUL);
            vo.setRequireId(0L);
        }
        //验证处方中是否含有非标准诊断
        verifyRecomDiagnosis(vo.getDiagnosis());

        //校验协定方
        verifyAgreementPre(vo.getAgreementPres(), vo.getUcDoctorId());

        //校验健康用品
        if (CollUtil.isNotEmpty(healthProducts)) {
            if (ObjectUtil.isNull(doctorId)) {
                throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_MUST_PARAMS_NULL);
            }
            for (SkuInfo item : healthProducts) {
                if (item.getProductId() == null || item.getSkuId() == null || item.getQuantity() < 1) {
                    throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_ITEMS_VALID);
                }
                if (item.getStoreId() == null) {
                    throw new BusinessException(ExceptionCodes.HEALTH_STORE_ID_MISS);
                }
                if (!healthMallConfig.getRecommendAddToMallCart()) {
                    // 22.12.16限购需求逻辑
                    String errorMsg = b2cFeignClient.checkLimitOrderWithDoctorIds(vo.getUcPatientId(), vo.getUcDoctorId(), item.getSkuId(), AccountTypeEnum.DOCTOR.getValue(), item.getQuantity());
                    if (CharSequenceUtil.isNotEmpty(errorMsg)) {
                        throw new BusinessException(ExceptionCodes.LIMIT_INSUFFICIENT_DRUG_INVENTORY, errorMsg);
                    }
                }
            }
            if (org.springframework.util.StringUtils.hasText(vo.getPatientName())) {
                if (vo.getPatientAge() == null || vo.getPatientAgeUnit() == null || vo.getPatientGender() == null) {
                    throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_MUST_PARAMS_NULL);
                }
            }
        }
    }

    /**
     * 查询西药sku信息
     *
     * @author liuqiuyi
     * @date 2024/4/1 21:21
     */
    private List<ProductDetailInfoDTO> queryDetailList(Long prId) {
        List<QueryAgencySkuRequest> queryAgencySkuRequestList = prescriptionRecomDetailMapper.getRecomDetailByRecomIdList(Lists.newArrayList(prId)).stream()
                .map(prescriptionRecomDetailInfoVO -> QueryAgencySkuRequest.builder()
                        .skuId(prescriptionRecomDetailInfoVO.getMedicineId())
                        .agencyId(prescriptionRecomDetailInfoVO.getAgencyId())
                        .recommendType(ChineseConstant.WESTERN)
                        .build()).collect(Collectors.toList());
        // 查询最新的sku信息
        return mallServicePlus.queryProductDetailsByAgencySku(queryAgencySkuRequestList);
    }

    private CombinationPrescriptionBO checkRecommendPrescription(Long doctorId, RecomParamVO vo) {
        //校验推荐处方
        if (ObjectUtil.isNull(vo.getPrescriptionBusinessType())
                || ObjectUtil.notEqual(PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue(), vo.getPrescriptionBusinessType())
                || StringUtils.isEmpty(vo.getPrescriptionSn())
        ) {
            return null;
        }
        PrescriptionRecom pr = prescriptionRecommendMapper.getPrescriptionRecomByPrescriptionSn(vo.getPrescriptionSn());
        if (ObjectUtil.isNull(pr) || ObjectUtil.equals(pr.getEffective(), 0) || ObjectUtil.equals(pr.getInvalid(), 1)) {
            throw new BusinessException(ExceptionCodes.DATA_ERR, "推荐处方已下架");
        }
        String prescriptionSn = pr.getPrescriptionSn();
        vo.setRecomName(pr.getName());
        vo.setPrescriptionTemplateId(pr.getId());
        log.info("西药入口推荐处方开具入参param:{}", vo);
        List<ProductDetailInfoDTO> detailList = queryDetailList(pr.getId());

        RecomUserInfoBO userInfo = this.remoter.getUserInfo(doctorId, null);
        RecomDoctorBO doctor = userInfo.getDoctor();
        if (ObjectUtil.isNull(userInfo) || ObjectUtil.isNull(doctor)) {
            throw new BusinessException(ExceptionCodes.DOCTORID_NOT_EXITS, "医生信息为空");
        }

        //获取签名授权
        Integer authorizeSign = userInfo.getDoctor().getAuthorizeSign();

        //查询关联协定方list
        List<RelationPrescriptionBO> prescriptionBOList = businessRelationService.queryRecommendPrescriptionRelationPrescription(prescriptionSn);

        //推荐处方药品或者关联协定方必须有其一
        boolean noSkuDetail = CollUtil.isEmpty(detailList);
        if (noSkuDetail && CollUtil.isEmpty(prescriptionBOList)) {
            throw new BusinessException(ExceptionCodes.DATA_ERR, "推荐处方药品不能为空");
        }

        if (CollUtil.isNotEmpty(prescriptionBOList)) {
            for (RelationPrescriptionBO bo : prescriptionBOList) {
                // 1.状态校验
                validateRelationStatus(bo.getEfficientStatus(), bo.getUseState());

                // 2.关联协定方药品校验、库存校验
                validatePrescriptionSkuList(vo.getUcDoctorId(), bo.getPrescriptionName(), bo.getRelationNum(), vo.getPrescriptionNum(), bo.getPrescriptionSkuList());
            }
        }

        Integer doctorAgencyId = cmsRecordAgencyImpl.getDoctorAgencyId(doctorId);
        //先保存推荐处方虚拟父实例
        AddInstanceRelationDTO relationDTO = AddInstanceRelationDTO.builder()
                .instanceType(PrescriptionTypeEnum.UNITE_PARENT_PRESCRIPTION.getValue())
                .instanceBusinessType(PrescriptionBusinessTypeEnum.ORDINARY.getValue())
                .prescriptionSn(prescriptionSn)
                .doctorId(doctor.getId())
                .ucDoctorId(vo.getUcDoctorId())
                .patientId(vo.getPatientId())
                .ucPatientId(vo.getUcPatientId())
                .departmentId(doctor.getDepartmentId())
                .instanceNum(vo.getPrescriptionNum())
                .agencyId(doctorAgencyId)
                .build();
        String recommendInstanceSn = instanceRelationService.savePrescriptionParentInstance(relationDTO);

        CombinationPrescriptionBO combinationPrescriptionBO = CombinationPrescriptionBO
                .builder()
                .prescriptionSn(prescriptionSn)
                .prescriptionType(vo.getPrescriptionType())
                .prescriptionBusinessType(vo.getPrescriptionBusinessType())
                .recommendInstanceSn(recommendInstanceSn)
                .authorizeSign(authorizeSign)
                .prescriptionFlowType(ChineseConstant.WESTERN)
                .build();
        vo.setCombinationPrescription(combinationPrescriptionBO);

        //目前推荐处方不关联协定方，都会返回
        if (CollUtil.isEmpty(prescriptionBOList)) {
            return combinationPrescriptionBO;
        }

        //===========================================以下逻辑数据维护层面上应该不会走到，产品让暂时保留======================================================//

        List<String> relationPrescriptionSnList = Lists.newArrayListWithCapacity(prescriptionBOList.size());
        List<String> paramKeys = Lists.newArrayListWithCapacity(prescriptionBOList.size());
        ChineseMedicinePrescriptionAddVO firstChineseAddVO = null;
        Long timestamp = vo.getTimestamp();

        //发送中药协定方参数放入缓存，内部调用开方从缓存获取入参，暂时没有推荐方关联联合用药
        for (int i = 0; i < prescriptionBOList.size(); i++) {
            RelationPrescriptionBO prescriptionBO = prescriptionBOList.get(i);
            boolean first = noSkuDetail && ObjectUtil.equals(i, 0);
            timestamp += 10;
            ChineseMedicinePrescriptionAddVO chineseAddVO = westernParamToChineseParam(timestamp, first, prescriptionBO, doctorId, vo);
            chineseAddVO.setCombinationPrescription(combinationPrescriptionBO);
            chineseAddVO.setRevisitRemindInfo(vo.getRevisitRemindInfo());
            if (first) {
                firstChineseAddVO = chineseAddVO;
            }
            String key = RedisKeyGenerator.genCombinationPrescriptionParam(prescriptionSn, recommendInstanceSn, prescriptionBO.getPrescriptionSn());
            //参数放入缓存
            String chineseAddVOJsonStr = JSONUtil.toJsonStr(chineseAddVO);
            RedisUtils.set(key, chineseAddVOJsonStr, 24 * 60 * 60);
            log.info("发送西药推荐方，关联协定方入参放入缓存key:{},value:{}", key, chineseAddVOJsonStr);
            relationPrescriptionSnList.add(prescriptionBO.getPrescriptionSn());
            paramKeys.add(key);
        }

        if (noSkuDetail && ObjectUtil.isNotNull(firstChineseAddVO)) {
            log.info("推荐处方不存在药品，走发送协定方逻辑firstChineseAddVO:{}", firstChineseAddVO);
            firstChineseAddVO.setCombinationPrescription(combinationPrescriptionBO);
            //如果是免签，直接走中药保存发送，否则返回签名链接再调发送接口
            firstChineseAddVO.setCombinationSend(Boolean.FALSE);
            firstChineseAddVO.setExternalCombinationSend(Boolean.TRUE);
            //不存在西药，只关联协定方，直接调协定方发送接口
            RecomVO recomVO = chineseMedicinePrescriptionService.saveProtocolPrescription(firstChineseAddVO);
            //删除第一个缓存的中药开方参数
            combinationPrescriptionBO.setESignLink(recomVO.getESignLink());
            combinationPrescriptionBO.setPrescriptionFlowType(ChineseConstant.CHINESE);
            combinationPrescriptionBO.setRecommendId(recomVO.getRecomId());
            String key = RedisKeyGenerator.genCombinationPrescriptionParam(prescriptionSn, recommendInstanceSn, firstChineseAddVO.getPrescriptionSn());
            paramKeys.remove(key);
            Boolean deleteKey = redisTemplate.delete(key);
            log.info("推荐处方不存在药品发送协定方删除缓存,key:{},deleteKey:{}", key, deleteKey);
        }

        combinationPrescriptionBO.setParamKeys(paramKeys);
        combinationPrescriptionBO.setRelationPrescriptionSnList(relationPrescriptionSnList);
        return combinationPrescriptionBO;
    }


    /**
     * 阳光化收入结算处理联合处方
     *
     * @param vo
     * @return
     */
    private CombinationPrescriptionBO checkCombinationPrescription(RecomParamVO vo, String parentInstanceSn, RecomDoctorBO doctorInfo) {

        if (StrUtil.isNotEmpty(vo.getUnpackPrescriptionParenSn())) {
            return null;
        }
        //推荐处方、协定方、西药、健康用品 (阳光化收入)
        List<RecomItemParamVO> items = vo.getItems();
        List<UnionPrescriptionInfoDTO> recommendPres = vo.getRecommendPres();
        List<UnionPrescriptionInfoDTO> agreementPres = vo.getAgreementPres();
        List<SkuInfo> healthProducts = vo.getHealthProducts();
        //开方时间戳
        Long timestamp = vo.getTimestamp();
        List<RecomItemParamVO> westernMedicines = vo.getWesternMedicines();
        if (CollUtil.isEmpty(agreementPres) && CollUtil.isEmpty(recommendPres) && CollUtil.isEmpty(healthProducts)) {
            log.info("联合开方不存在推荐处方和协定方");
            return null;
        }

        if (CollUtil.isNotEmpty(recommendPres)) {
            List<String> preSns = recommendPres.stream().map(UnionPrescriptionInfoDTO::getPrescriptionSn).collect(Collectors.toList());
            List<PrescriptionRecomEntity> prescriptionRecomEntities = prescriptionRecommendService.selectListByPrescriptionSns(preSns);
            for (PrescriptionRecomEntity pr : prescriptionRecomEntities) {
                if (ObjectUtil.equals(pr.getEffective(), 0) || ObjectUtil.equals(pr.getInvalid(), 1) || ObjectUtil.equal(pr.getDelFlag(), DelFlagEnum.YES.getValue())) {
                    throw new BusinessException(ExceptionCodes.DATA_ERR, "推荐处方已下架");
                }
            }

            List<UnionPrescriptionInfoDTO> recommendPresCopy = new ArrayList<>(recommendPres);
            Boolean unpackPrescription = Boolean.FALSE;

            // 获取 westernSkuIdSet，使用 Optional 简化逻辑
            Set<Long> westernSkuIdSet = Optional.ofNullable(westernMedicines)
                    .orElse(Collections.emptyList()).stream().map(RecomItemParamVO::getSkuId)
                    .filter(Objects::nonNull).collect(Collectors.toSet());

            // 第一步：构建 skuId -> List<UnionPrescriptionInfoDTO>
            Map<Long, Set<UnionPrescriptionInfoDTO>> skuIdToPresMap = recommendPresCopy.stream()
                    .flatMap(pres -> pres.getItems().stream()
                            .filter(item -> item.getSkuId() != null)
                            .map(item -> new AbstractMap.SimpleEntry<>(item.getSkuId(), pres)))
                    .collect(Collectors.groupingBy(
                            Map.Entry::getKey,
                            Collectors.mapping(Map.Entry::getValue, Collectors.toSet())
                    ));

            // 第二步：获取任一 skuId 出现在多个处方中的处方（重复 sku）
            Set<UnionPrescriptionInfoDTO> duplicateSkuPresSet = skuIdToPresMap.values().stream()
                    .filter(set -> set.size() > 1).flatMap(Set::stream).collect(Collectors.toSet());
            // 判断是否有重复 SKU 的处方
            if ((CollUtil.isNotEmpty(duplicateSkuPresSet) || recommendPresCopy.stream()
                    .flatMap(pres -> pres.getItems().stream())
                    .anyMatch(item -> westernSkuIdSet.contains(item.getSkuId())))) {
                unpackPrescription = Boolean.TRUE;
            }

            if (BooleanUtil.isTrue(unpackPrescription)) {
                String recomPreParamKey = RedisKeyGenerator.genCombinationPrescriptionRecomPrescriptionParam(parentInstanceSn);
                for (int i = 0; i < recommendPresCopy.size(); i++) {
                    UnionPrescriptionInfoDTO recommendPre = recommendPresCopy.get(i);
                    BigDecimal recomNum = NumberUtil.toBigDecimal(recommendPre.getNum());
                    if (CollUtil.isEmpty(westernMedicines) && NumberUtil.equals(i + 1, recommendPresCopy.size())) {
                        List<RecomItemParamVO> itemParamVOS = BeanUtil.copyToList(recommendPre.getItems(), RecomItemParamVO.class);
                        for (RecomItemParamVO itemParamVO : itemParamVOS) {
                            itemParamVO.setQuantity(NumberUtil.mul(itemParamVO.getQuantity(), recomNum).intValue());
                            itemParamVO.setDrugCycle(NumberUtil.mul(itemParamVO.getDosageCycle(), recomNum).doubleValue());
                            String usage = itemParamVO.getUsage();
                            if (StrUtil.isNotEmpty(usage) && itemParamVO.getDrugCycle() != null) {
                                String updatedUsage = usage.replaceAll("(?<=周期)\\d+", String.valueOf(itemParamVO.getDrugCycle().intValue()));
                                itemParamVO.setUsage(updatedUsage);
                            }
                        }
                        vo.setItems(itemParamVOS);
                        break;
                    }
                    List<RecomItemParamVO> recommendPreItems = recommendPre.getItems();
                    //推荐处方拆方
                    RecomParamVO recomParamVO = BeanUtil.copyProperties(vo, RecomParamVO.class);
                    recomParamVO.setUnpackPrescriptionParenSn(parentInstanceSn);
                    recomParamVO.setHealthProducts(Lists.newArrayList());
                    recomParamVO.setAgreementPres(Lists.newArrayList());
                    recomParamVO.setWesternMedicines(Lists.newArrayList());
                    recomParamVO.setRecomTemplateSnList(Lists.newArrayList());
                    recomParamVO.setRecommendCureParamVO(null);
                    recomParamVO.setAddPlanEndTimeForRecommendRequest(null);
                    List<RecomItemParamVO> itemParamVOS = BeanUtil.copyToList(recommendPreItems, RecomItemParamVO.class);
                    for (RecomItemParamVO itemParamVO : itemParamVOS) {
                        itemParamVO.setDrugCycle(NumberUtil.mul(itemParamVO.getDrugCycle(), recomNum).doubleValue());
                        itemParamVO.setQuantity(NumberUtil.mul(itemParamVO.getQuantity(), recomNum).intValue());
                        String usage = itemParamVO.getUsage();
                        if (StrUtil.isNotEmpty(usage) && itemParamVO.getDrugCycle() != null) {
                            String updatedUsage = usage.replaceAll("(?<=周期)\\d+", String.valueOf(itemParamVO.getDrugCycle().intValue()));
                            itemParamVO.setUsage(updatedUsage);
                        }
                    }
                    recomParamVO.setRecommendPres(Collections.singletonList(recommendPre));
                    recomParamVO.setItems(itemParamVOS);
                    timestamp += 10;
                    recomParamVO.setTimestamp(timestamp);

                    // 删除相同 prescriptionSn 的推荐处方
                    vo.getRecommendPres().removeIf(pres -> StrUtil.equals(pres.getPrescriptionSn(), recommendPre.getPrescriptionSn()));

                    // 构建一个 Map<skuId, quantity> 方便查找
                    Map<Long, Integer> recommendItemMap = recommendPreItems.stream()
                            .collect(toMap(
                                    RecomItemParamVO::getSkuId,
                                    item -> NumberUtil.mul(item.getQuantity(), recomNum).intValue(),
                                    Integer::sum // 万一重复 skuId，数量累加
                            ));

                    // 处理 sourceItem
                    Iterator<RecomItemParamVO> iterator = vo.getItems().iterator();
                    while (iterator.hasNext()) {
                        RecomItemParamVO item = iterator.next();
                        Long skuId = item.getSkuId();
                        Integer subtractQty = recommendItemMap.get(skuId);
                        if (subtractQty != null) {
                            int originalQty = item.getQuantity();
                            if (originalQty == subtractQty) {
                                iterator.remove(); // 删除整项
                                if (CollUtil.isNotEmpty(westernMedicines)) {
                                    westernMedicines.removeIf(wm -> skuId.equals(wm.getSkuId()));
                                }
                            } else {
                                item.setQuantity(originalQty - subtractQty); // 减去数量
                            }
                        }
                    }
                    RedisUtil.listOps().lpush(recomPreParamKey, JSONUtil.toJsonStr(recomParamVO));
                    RedisUtils.opsExpire(recomPreParamKey, 24 * 60 * 60);
                    log.info("推荐套餐拆方缓存key:{},value:{}", recomPreParamKey, JSONUtil.toJsonStr(recomParamVO));
                }
                //处理单药品用法用量
                if (CollUtil.isNotEmpty(westernMedicines)) {
                    Map<Long, RecomItemParamVO> drugCycleMap = westernMedicines.stream()
                            .collect(toMap(RecomItemParamVO::getSkuId, Function.identity(), (a, b) -> a));
                    vo.getItems().forEach(item -> {
                        RecomItemParamVO recomItemParamVO = drugCycleMap.get(item.getSkuId());
                        if (recomItemParamVO != null) {
                            item.setDrugCycle(recomItemParamVO.getDrugCycle());
                            item.setUsage(recomItemParamVO.getUsage());
                        }
                    });
                }
            }
            log.info("拆方修改后vo参数：{}", JSONUtil.toJsonStr(vo));
        }

        Map<String, PrescriptionVO> agreementPreMap = new HashMap<>();
        if (CollUtil.isNotEmpty(agreementPres)) {
            Map<String, UnionPrescriptionInfoDTO> prescriptionInfoMap = agreementPres.stream().collect(toMap(UnionPrescriptionInfoDTO::getPrescriptionSn, Function.identity()));
            List<String> xdfCodes = agreementPres.stream().map(UnionPrescriptionInfoDTO::getPrescriptionSn).collect(Collectors.toList());
            List<PrescriptionVO> prescriptionVOS = prescriptionService.queryPrescriptionInfoByPrescriptionSns(xdfCodes);
            agreementPreMap = prescriptionVOS.stream().collect(toMap(PrescriptionVO::getPrescriptionSn, Function.identity()));
            for (PrescriptionVO pvo : prescriptionVOS) {
                // 1.状态校验
                validateRelationStatus(pvo.getEfficientStatus(), pvo.getUseState());

                // 2.关联协定方药品校验、库存校验
                validatePrescriptionSkuList(vo.getUcDoctorId(), pvo.getPrescriptionName(), 1, prescriptionInfoMap.get(pvo.getPrescriptionSn()).getNum(), pvo.getPrescriptionSkuList());
            }
        }
        boolean noWesternSku = CollUtil.isEmpty(items) && CollUtil.isEmpty(recommendPres) && CollUtil.isNotEmpty(agreementPres);

        CombinationPrescriptionBO combinationPrescriptionBO = CombinationPrescriptionBO
                .builder()
                .prescriptionType(vo.getPrescriptionType())
                .prescriptionBusinessType(vo.getPrescriptionBusinessType())
                .recommendInstanceSn(null)
                .authorizeSign(doctorInfo.getAuthorizeSign())
                .prescriptionFlowType(ChineseConstant.WESTERN)
                .build();
        vo.setCombinationPrescription(combinationPrescriptionBO);

        ChineseMedicinePrescriptionAddVO firstChineseAddVO = null;
        List<String> relationPrescriptionSnList = Lists.newArrayListWithCapacity(agreementPres.size());
        String key = RedisKeyGenerator.genCombinationPrescriptionAgreementParam(parentInstanceSn);

        //发送中药协定方参数放入缓存，内部调用开方从缓存获取入参
        for (int i = 0; i < agreementPres.size(); i++) {

            timestamp += 10;
            boolean first = noWesternSku && ObjectUtil.equals(i, 0);

            UnionPrescriptionInfoDTO unionPrescriptionInfo = agreementPres.get(i);
            PrescriptionVO prescriptionVO = agreementPreMap.get(unionPrescriptionInfo.getPrescriptionSn());

            ChineseMedicinePrescriptionAddVO chineseAddVO = buildChinesePreParam(timestamp, first, prescriptionVO, unionPrescriptionInfo, vo);
            chineseAddVO.setCombinationPrescription(combinationPrescriptionBO);
            chineseAddVO.setRevisitRemindInfo(vo.getRevisitRemindInfo());
            chineseAddVO.setParentInstanceSn(parentInstanceSn);
            if (first) {
                firstChineseAddVO = chineseAddVO;
            }
            //参数放入缓存
            String chineseAddVOJsonStr = JSONUtil.toJsonStr(chineseAddVO);
            RedisUtil.listOps().lpush(key, chineseAddVOJsonStr);
            relationPrescriptionSnList.add(prescriptionVO.getPrescriptionSn());
            log.info("发送西药推荐方，关联协定方入参放入缓存key:{},value:{}", key, chineseAddVOJsonStr);
        }
        //默认一天过期
        RedisUtils.opsExpire(key, 24 * 60 * 60);

        if (CollUtil.isNotEmpty(healthProducts)) {
            //缓存健康用品参数
            String healthProductsKey = RedisKeyGenerator.genCombinationPrescriptionHealthProductParam(parentInstanceSn);
            //参数放入缓存
            String healthProductsParamStr = JSONUtil.toJsonStr(healthProducts);
            RedisUtils.set(healthProductsKey, healthProductsParamStr, 24 * 60 * 60);
        }

        if (noWesternSku && ObjectUtil.isNotNull(firstChineseAddVO)) {
            log.info("推荐处方不存在药品，走发送协定方逻辑firstChineseAddVO:{}", JSONUtil.toJsonStr(firstChineseAddVO));
            firstChineseAddVO.setCombinationPrescription(combinationPrescriptionBO);
            //如果是免签，直接走中药保存发送，否则返回签名链接再调发送接口
            firstChineseAddVO.setCombinationSend(Boolean.FALSE);
            firstChineseAddVO.setExternalCombinationSend(Boolean.TRUE);
            firstChineseAddVO.setAutoRequire(vo.getAutoRequire());
            firstChineseAddVO.setSystemAutoPrescription(vo.getSystemAutoPrescription());
            //不存在西药，只关联协定方，直接调协定方发送接口
            RecomVO recomVO = chineseMedicinePrescriptionService.saveProtocolPrescription(firstChineseAddVO);
            //删除第一个缓存的中药开方参数
            combinationPrescriptionBO.setESignLink(recomVO.getESignLink());
            combinationPrescriptionBO.setPrescriptionFlowType(ChineseConstant.CHINESE);
            combinationPrescriptionBO.setRecommendId(recomVO.getRecomId());
            combinationPrescriptionBO.setParentInstanceSn(recomVO.getParentInstanceSn());
            redisTemplate.opsForList().rightPop(key);
            log.info("推荐处方不存在药品发送协定方删除缓存,key:{}", key);
        }
        combinationPrescriptionBO.setRelationPrescriptionSnList(relationPrescriptionSnList);
        return combinationPrescriptionBO;
    }


    private void validateRelationStatus(Integer efficientStatus, Integer useState) {
        if (ObjectUtil.equals(efficientStatus, PrescriptionEfficientStatusEnum.INVALID.getValue())) {
            throw new BusinessException(ExceptionCodes.DATA_ERR, "存在无效协定方");
        }
        if (ObjectUtil.equals(useState, 0)) {
            throw new BusinessException(ExceptionCodes.DATA_ERR, "协定方已下架，请重新开方");
        }
    }

    private void validatePrescriptionSkuList(Long ucDoctorId, String prescriptionName, Integer relationNum, Integer prescriptionNum, List<PrescriptionSkuVO> prescriptionSkuList) {
        if (CollUtil.isEmpty(prescriptionSkuList)) {
            throw new BusinessException(ExceptionCodes.DATA_ERR, "协定方药品不能为空");
        }
        List<PrescriptionSkuVO> skuVOList = prescriptionSkuList.stream().filter(s -> ObjectUtil.equals(s.getSkuState(), 0)).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(skuVOList)) {
            throw new BusinessException(ExceptionCodes.DATA_ERR, "协定方存在下架药品");
        }
        Set<String> skuCodeSet = prescriptionSkuList.stream().map(PrescriptionSkuVO::getSkuCode).collect(Collectors.toSet());
        List<ChineseSkuInfoVO> chineseSkuInfoVOS = productFeignPlus.listBySkuCode(skuCodeSet);
        Map<String, ChineseSkuInfoVO> skuDetailEntityMap = chineseSkuInfoVOS.stream().collect(toMap(ChineseSkuInfoVO::getSkuCode, s -> s));
        List<MedicineDetail> medicineDetails = new ArrayList<>();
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
        //总帖数 关联数 * 开方数
        int postsNum = NumberUtil.mul(relationNum, prescriptionNum).intValue();
        String checkStockIsOkResult = checkStockIsOk(medicineDetails, ucDoctorId, postsNum);
        if (StrUtil.isNotBlank(checkStockIsOkResult)) {
            String noStockErrorMsg = String.format("【%s】无库存", prescriptionName);
            String warnContent = String.format("【%s】环境：【%s】 协定方存在库存不足的药材, 不能开具处方！ 药材名称为：【%s】", env, prescriptionName, JSONUtil.toJsonStr(checkStockIsOkResult));
            warnContent = warnContent.replace(" 库存不足", "");
            log.error("协定方：{}, 协定方存在库存不足的药材，不能开具处方！药材名称为：{}", prescriptionName, JSONUtil.toJsonStr(checkStockIsOkResult));
            QiWeiMessageUtil.sendWithUrl(Collections.emptyList(), warnContent, protocolRobotUrl);
            throw new BusinessException(BusinessExceptionEnum.MEDICINE_IS_OFF.getCode(), noStockErrorMsg);
        }
    }

    /**
     * 判断药材是否库存不足
     */
    private String checkStockIsOk(List<MedicineDetail> medicineDetails, Long ucDoctorId, Integer postsNum) {
        if (CollUtil.isEmpty(medicineDetails)) {
            return StrUtil.EMPTY;
        }
        List<ChineseMedicineSaveVO> chineseMedicineSaveVOList = Lists.newArrayListWithCapacity(medicineDetails.size());
        medicineDetails.forEach(medicineDetail -> {
            BigDecimal mgGram = BigDecimalUtil.g2mgAsBigDecimal(medicineDetail.getDecoctionGram());
            // 转换为毫克后，乘以贴数，得到最终需要的克数值
            BigDecimal sumGram = mgGram.multiply(new BigDecimal(postsNum));
            chineseMedicineSaveVOList.add(new ChineseMedicineSaveVO(medicineDetail.getId(), sumGram));
        });
        Set<Long> noStockMedicineIdList = chineseMedicinePrescriptionService.checkStockIsOk(chineseMedicineSaveVOList, ucDoctorId);
        // 循环判断并获取药材名称
        Set<String> noStockMedicineNameList = Sets.newHashSetWithExpectedSize(noStockMedicineIdList.size());
        medicineDetails.forEach(medicineDetail -> {
            if (!noStockMedicineIdList.contains(medicineDetail.getId())) {
                return;
            }
            noStockMedicineNameList.add(medicineDetail.getName());
        });
        return CollectionUtil.isEmpty(noStockMedicineNameList) ? null : String.join("，", noStockMedicineNameList) + " 库存不足";
    }

    //西药处方参数转中药协定方参数
    @Deprecated
    private ChineseMedicinePrescriptionAddVO westernParamToChineseParam(Long timestamp, boolean first, RelationPrescriptionBO prescription, Long doctorId, RecomParamVO vo) {
        ChineseMedicinePrescriptionAddVO chineseAddVO = new ChineseMedicinePrescriptionAddVO();
        chineseAddVO.setDoctorId(doctorId);
        chineseAddVO.setName(vo.getRecomName());
        chineseAddVO.setDiagnoses(vo.getChineseDiagnosis());
        chineseAddVO.setWesternDiagnoses(vo.getWesternDiagnosis());
        chineseAddVO.setRecomSource(MedicationRecom.RECOM_SOURCE_RECOMMEND);
        //推荐处方id
        chineseAddVO.setPrescriptionId(prescription.getRecommendPrescriptionId());
        //用药周期 处方数量 * 关联处方数量 * 周期
        UsageDosageVO usageDosage = prescription.getUsageDosage();
        BigDecimal totalCycle = NumberUtil.mul(usageDosage.getCycle(), prescription.getRelationNum(), vo.getPrescriptionNum());
        usageDosage.setCycle(NumberUtil.toDouble(totalCycle));
        Usage usage = BeanUtil.copyProperties(usageDosage, Usage.class);
        usage.setPostsNum(NumberUtil.mul(vo.getPrescriptionNum(), prescription.getRelationNum()).intValue());
        usage.setMode(usageDosage.getUsageMethod());
        usage.setTakeMode(String.format("%s,%s%s", usageDosage.getMedicationFrequency(), usageDosage.getUseQuantityStr(), usageDosage.getUseQuantityUnit()));
        usage.setTakeTime(usageDosage.getUsageTime());
        chineseAddVO.setUsage(usage);
        chineseAddVO.setTaboo(Optional.ofNullable(prescription.getTaboo())
                .map(tabooList -> StringUtils.join(tabooList, ","))
                .orElse(StringUtils.EMPTY));
        chineseAddVO.setConsultReminder(0);
        chineseAddVO.setPatientId(vo.getPatientId());
        chineseAddVO.setPatientName(vo.getPatientName());
        chineseAddVO.setPatientAge(vo.getPatientAge());
        chineseAddVO.setPatientAgeUnit(vo.getPatientAgeUnit());
        chineseAddVO.setPatientGender(vo.getPatientGender());
        //用于生成处方编号的时间戳，相同无法创建
        chineseAddVO.setTimestamp(timestamp);
        chineseAddVO.setIsRegister(vo.getIsRegister());
        chineseAddVO.setUcDoctorId(vo.getUcDoctorId());
        chineseAddVO.setUcPatientId(vo.getUcPatientId());
        chineseAddVO.setMainComplaint(vo.getMainComplaint());
        chineseAddVO.setPrescriptionName(prescription.getPrescriptionName());
        chineseAddVO.setPrescriptionSn(prescription.getPrescriptionSn());
        chineseAddVO.setRemark(vo.getRemark());
        chineseAddVO.setPrescriptionBusinessType(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue());
        chineseAddVO.setConsultId(vo.getConsultId());
        chineseAddVO.setPrescriptionNum(vo.getPrescriptionNum());
        chineseAddVO.setDosageType(prescription.getDosageType());
        chineseAddVO.setRecomSource(vo.getRecomSource());
        //诊疗服务费挂在一个处方下，有西药处方默认西药处方，无则默认第一个中药处方
        if (first) {
            chineseAddVO.setRecommendCureParamVO(vo.getRecommendCureParamVO());
            chineseAddVO.setAddPlanEndTimeForRecommendRequest(vo.getAddPlanEndTimeForRecommendRequest());
        }
        chineseAddVO.setCombinationSend(Boolean.TRUE);
        return chineseAddVO;
    }

    private ChineseMedicinePrescriptionAddVO buildChinesePreParam(Long timestamp, boolean first, PrescriptionVO prescriptionVO, UnionPrescriptionInfoDTO unionPrescription, RecomParamVO vo) {
        ChineseMedicinePrescriptionAddVO chineseAddVO = new ChineseMedicinePrescriptionAddVO();
        chineseAddVO.setDoctorId(vo.getDoctorId());
        chineseAddVO.setName(vo.getRecomName());
        chineseAddVO.setDiagnoses(vo.getChineseDiagnosis());
        chineseAddVO.setWesternDiagnoses(vo.getWesternDiagnosis());
        Usage usage = unionPrescription.getUsage();
        usage.setPostsNum(unionPrescription.getNum());
        chineseAddVO.setUsage(usage);
        String taboo = unionPrescription.getTaboo();
        if (StrUtil.isEmpty(taboo)) {
            taboo = Optional.ofNullable(prescriptionVO.getTaboo())
                    .map(tabooList -> StringUtils.join(tabooList, StrUtil.COMMA))
                    .orElse(StringUtils.EMPTY);
        }
        chineseAddVO.setTaboo(taboo);
        chineseAddVO.setAdvice(unionPrescription.getAdvice());
        chineseAddVO.setPharmacyRemark(unionPrescription.getPharmacyRemark());
        chineseAddVO.setConsultReminder(0);
        chineseAddVO.setPatientId(vo.getPatientId());
        chineseAddVO.setPatientName(vo.getPatientName());
        chineseAddVO.setPatientAge(vo.getPatientAge());
        chineseAddVO.setPatientAgeUnit(vo.getPatientAgeUnit());
        chineseAddVO.setPatientGender(vo.getPatientGender());
        //用于生成处方编号的时间戳，相同无法创建
        chineseAddVO.setTimestamp(timestamp);
        chineseAddVO.setIsRegister(vo.getIsRegister());
        chineseAddVO.setUcDoctorId(vo.getUcDoctorId());
        chineseAddVO.setUcPatientId(vo.getUcPatientId());
        chineseAddVO.setMainComplaint(vo.getMainComplaint());
        chineseAddVO.setPrescriptionName(prescriptionVO.getPrescriptionName());
        chineseAddVO.setPrescriptionSn(prescriptionVO.getPrescriptionSn());
        chineseAddVO.setRemark(vo.getRemark());
        chineseAddVO.setPrescriptionBusinessType(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue());
        chineseAddVO.setConsultId(vo.getConsultId());
        chineseAddVO.setPrescriptionNum(unionPrescription.getNum());
        chineseAddVO.setDosageType(prescriptionVO.getDosageType());
        chineseAddVO.setNoNeedAudit(Boolean.TRUE);
        chineseAddVO.setRequireId(vo.getRequireId());
        chineseAddVO.setRecomSource(vo.getRecomSource());
        //诊疗服务费挂在一个处方下，有西药处方默认西药处方，无则默认第一个中药处方
        if (first) {
            chineseAddVO.setRecommendCureParamVO(vo.getRecommendCureParamVO());
            chineseAddVO.setAddPlanEndTimeForRecommendRequest(vo.getAddPlanEndTimeForRecommendRequest());
            chineseAddVO.setNoNeedAudit(Boolean.FALSE);
        }
        chineseAddVO.setCombinationSend(Boolean.TRUE);
        chineseAddVO.setFinalServicePackageCode(vo.getServicePackageCode());
        chineseAddVO.setFinalServicePackageFee(vo.getServicePackageFee());
        chineseAddVO.setServicePackageCode(vo.getServicePackageCode());
        chineseAddVO.setServicePackageFee(vo.getServicePackageFee());
        chineseAddVO.setDrugFee(vo.getDrugFee());

        chineseAddVO.setAdvanceMedicalRecordId(vo.getAdvanceMedicalRecordId());
        chineseAddVO.setAdvanceMedicalRecordType(vo.getAdvanceMedicalRecordType());
        chineseAddVO.setPatientAccountExists(vo.getPatientAccountExists());
        chineseAddVO.setPolicyPreferentialFee(vo.getPolicyPreferentialFee());
        chineseAddVO.setCurrentRoleId(vo.getCurrentRoleId());
        return chineseAddVO;
    }

    /**
     * 诊断医生检测是否包含非标准诊断
     *
     * @throws BusinessException
     */
    private void verifyRecomDiagnosis(List<String> diagnosis) throws BusinessException {
        List<DrStandardDiagnosis> drStandardDiagnosisList = standardDiagnosisDao.findByNames(diagnosis);
        if (CollectionUtils.isEmpty(drStandardDiagnosisList)) {
            LOGGER.warn("[recom]诊断医生含有非标准诊断");
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_EXIST_CUSTOMER);
        }
        if (diagnosis.size() != drStandardDiagnosisList.size()) {
            LOGGER.warn("[recom]诊断医生含有非标准诊断");
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_EXIST_CUSTOMER);
        }
    }

    /**
     * 校验协定方
     *
     * @throws BusinessException
     */
    private void verifyAgreementPre(List<UnionPrescriptionInfoDTO> agreementPres, Long ucDoctorId) throws BusinessException {
        if (CollUtil.isEmpty(agreementPres)) {
            return;
        }
        Map<String, UnionPrescriptionInfoDTO> preInfos = agreementPres.stream().collect(toMap(UnionPrescriptionInfoDTO::getPrescriptionSn, i -> i));
        List<PrescriptionEntity> prescriptionEntities = prescriptionService.selectBySnList(preInfos.keySet());
        if (CollUtil.isEmpty(prescriptionEntities)) {
            throw new BusinessException(ExceptionCodes.DATA_ERR, "协定方不存在");
        }

        for (PrescriptionEntity pre : prescriptionEntities) {
            // 1.状态校验
            validateRelationStatus(pre.getEfficientStatus(), pre.getUseState());

            // 2.关联协定方药品校验、库存校验
            List<PrescriptionSkuVO> prescriptionSkuVO = prescriptionService.getPrescriptionSkuVO(pre.getPrescriptionSn());
            validatePrescriptionSkuList(ucDoctorId, pre.getPrescriptionName(), 1, preInfos.get(pre.getPrescriptionSn()).getNum(), prescriptionSkuVO);
        }
    }

    /**
     * 推药条件校验
     *
     * @param doctorInfo
     * @throws BusinessException
     * @Author guoyongxiang
     * @Date 2017年8月1日
     * @since 2.9.0
     */
    private void verifyRecomLimit(RecomDoctorBO doctorInfo) throws BusinessException {
        if (doctorInfo == null) {
            LOGGER.warn("[recom]医生信息不存在");
            throw new BusinessException(ExceptionCodes.DOCTOR_NOT_EXIST);
        }

        // 认证状态校验
        if (doctorInfo.getDoctorStatus() != PropertyValueConstants.DOCTOR_AUTH_STATUS_SUCCESS) {
            LOGGER.warn("[recom]推荐单未认证医生已达到试用次数doctorId={}", doctorInfo.getId());
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_MEDIC_TRIAL_LIMIT);
        }

        // 备案未通过禁止推药
        if (PropertyValueConstants.DOCTOR_RECORD_STATUS_SUCCESS != doctorInfo.getRecordStatus()) {
            LOGGER.warn("[recom]需要完成备案才可推药 doctorId:{}", doctorInfo.getId());
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_MUST_RECORD);
        }

    }

    /**
     * 设置CRM审核配置本地化设置
     * RecomCreaterServiceImpl.settingCrmConfig()
     *
     * @param recomInfo
     * @param recordStatus
     * @Author guoyongxiang
     * @Date 2017年8月3日
     * @since 2.9.0
     */
    private void settingCrmConfig(DrMedicationRecomInfo recomInfo, Integer recordStatus) {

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

    /**
     * 推荐用药发送逻辑校验
     * RecomCreaterServiceImpl.verifyRecomConfirmInfo()
     *
     * @param recomId
     * @param doctorId
     * @param patientId
     * @param forceRecom
     * @param force
     * @param recomInfo
     * @param userInfo
     * @throws BusinessException
     * @Author guoyongxiang
     * @Date 2017年8月4日
     * @since 2.9.0
     */
    private void verifyRecomConfirmInfo(Long recomId, Long doctorId, Long patientId, Integer forceRecom, Boolean force,
                                        DrMedicationRecomInfo recomInfo, RecomUserInfoBO userInfo) throws BusinessException {
        if (recomInfo == null) {
            LOGGER.warn("[recom]推荐处方信息不存在recomId:{}, doctorId:{}", recomId, doctorId);
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_EXITS);
        }

        if (forceRecom != MedicationRecom.FORCE_RECOM_STATUS_NOT_SEND) {
            LOGGER.warn("[recom]推荐处方单重复发送recomId:{}, doctorId:{}", recomId, doctorId);
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_ALREADY_SEND);
        }

        // 客户端强制 发送且医生电子签名状态不为 需要签名待签名，则状态异常
        if (force && recomInfo.getDoctorSignStatus() != DrMedicationRecomInfo.DOCTOR_SIGN_STATUS_UNDO) {
            LOGGER.warn("[recom]推荐处方强制发送状态异常recomId:{}, doctorId:{}, force:{}, doctorSignStatus:{}", recomId, doctorId, force,
                    recomInfo.getDoctorSignStatus());
            throw new BusinessException(ExceptionCodes.ILLEGAL_REQUEST);
        }

        if (userInfo == null || userInfo.getDoctor() == null) {
            LOGGER.warn("[recom]推荐单对应用户不存在recomId:{}, doctorId:{}, patientId:{}", recomId, doctorId, patientId);
            throw new BusinessException(ExceptionCodes.USER_NOT_EXIST);
        }
    }

    /**
     * 同步处方待审核信息-老版2.2.7之前流程
     *
     * @param recom
     * @param recomInfo
     * @throws BusinessException
     */
    private void recomAudit(MedicationRecom recom, DrMedicationRecomInfo recomInfo, Integer audit) throws BusinessException {
        // 药师预签署
        // 自动审核(默认通过)
        if (CrmRecomSettingVO.AUDIT_TYPE_AUTO.equals(audit)) {
            RecomAuditLog auditLog = recomAuditLogDao.findByRecomId(recom.getId());
            auditLog.setStatus(RecomAuditLog.AUDIT_STATUS_PASS);
            auditLog.setChangedAt(new Date());
            auditLog.setAuditTime(new Date());
            // 自动药师电子签名
            RecomEsignPharmacist pharmacistUser = this.esignAutoForPharmacist(recom.getId(), recom.getAgencyId(), recom.getRecomType());
            if (pharmacistUser != null) {
                auditLog.setPharmacistName(pharmacistUser.getName());
                auditLog.setPharmacistId(pharmacistUser.getPharmacistId());
                auditLog.setChangedBy(pharmacistUser.getName());

                /*
                 *  处理confirm覆盖医生签名结果问题
                 *  原因：签名机构异步回调，此处使用原生sql更新，避免状态回滚
                 *  建议：使用队列处理三方异步逻辑
                 */
                medicationRecomInfoDao.updateRecomInfoPharmacist(recomInfo.getRecommendId(), pharmacistUser.getName());
            }
            recomAuditLogDao.update(auditLog);
            recomUtil.recomUseNumAccumulation(recom);
        }
        if (CrmRecomSettingVO.AUDIT_TYPE_AUTO.equals(audit)) {
            // 设置未购提醒
            this.buyNoticeService.unbuyNotice(recom.getId(), 1);
        }
    }

    /**
     * 异步处方待审核信息-新版药师审核调用
     *
     * @param recom
     * @param recomInfo
     * @throws BusinessException
     */
    @Deprecated
    public void syncRecomAudit(MedicationRecom recom, DrMedicationRecomInfo recomInfo, List<MedicationRecomDetail> recomDetail) throws BusinessException {
        RecomAuditLog auditLog = recomAuditLogDao.findByRecomId(recom.getId());
        log.info("处方异步审核发送 auditLog：{}", JSONObject.toJSONString(auditLog));
        auditLog.setStatus(RecomAuditLog.AUDIT_STATUS_PASS);
        auditLog.setChangedAt(new Date());
        auditLog.setAuditTime(new Date());
        // 自动药师电子签名
        RecomEsignPharmacist pharmacistUser = this.esignAutoForPharmacist(recom.getId(), recom.getAgencyId(), recom.getRecomType());
        if (pharmacistUser != null) {
            auditLog.setPharmacistName(pharmacistUser.getName());
            auditLog.setPharmacistId(pharmacistUser.getPharmacistId());
            auditLog.setChangedBy(pharmacistUser.getName());
            /*
             *  处理confirm覆盖医生签名结果问题
             *  原因：签名机构异步回调，此处使用原生sql更新，避免状态回滚
             *  建议：使用队列处理三方异步逻辑
             */
            medicationRecomInfoDao.updateRecomInfoPharmacist(recomInfo.getRecommendId(), pharmacistUser.getName());
        }
        recomAuditLogDao.update(auditLog);
        recomUtil.recomNotBuyRemind(recom.getId());
        recomUtil.addToCart(recom);
        recomUtil.recomUseNumAccumulation(recom);
        recomUtil.validateAndSendSuggestJoinGroupSystemMsg(recom);
        MsgVO msgVO = recomImMessage(recom, recomDetail, recomInfo, false);
        // 设置未购提醒
        this.buyNoticeService.unbuyNotice(recom.getId(), 1);

        // 有效扫码审核
        recomUtil.sendEffectiveScanAuditMQ(recom);

        //处方实例关联表发送状态修改
        instanceRelationService.updateSendStateByInstanceId(recom.getId());

        //记录日志
        logService.pushMedicationRecomLog(recom);

        // 新五项数据有效扫描判定
        recomUtil.sendNewDataEffectiveScanMQ(recom);
    }

    /**
     * 处方实例审核通过消息发送
     *
     * @param recom
     * @param recomInfo
     * @throws BusinessException
     */
    public void syncPreInstanceAuditPassMsg(MedicationRecom recom, DrMedicationRecomInfo recomInfo, List<DrMedicationRecomDiagnosis> diagnosis, Boolean unpackPrescription, Boolean pdBinding, String messageId, Boolean isAutoRequire) throws BusinessException {
        String parentSn = StrUtil.EMPTY;
        if (BooleanUtil.isFalse(unpackPrescription)) {
            //其他处方实例全部推送完之后才执行下面的
            parentSn = sendOtherPreInstanceAuditMsgNew(recom, recomInfo, isAutoRequire);
            //计算价格
            instanceServicePolicyService.calculationTreatmentPlanPrice(parentSn, Boolean.FALSE);

            recomUtil.updateAmrRelationPreSendState(recom.getSerialNumber(), recom.getPatientId());
        }
        RecomAuditLog auditLog = recomAuditLogDao.findByRecomId(recom.getId());
        log.info("处方异步审核发送,auditLog：{},serialNumber:{}", JSONObject.toJSONString(auditLog), recom.getSerialNumber());

        auditLog.setStatus(RecomAuditLog.AUDIT_STATUS_PASS);
        auditLog.setChangedAt(new Date());
        auditLog.setAuditTime(new Date());
        // 自动药师电子签名
        RecomEsignPharmacist pharmacistUser = this.esignAutoForPharmacist(recom.getId(), recom.getAgencyId(), recom.getRecomType());
        if (pharmacistUser != null) {
            auditLog.setPharmacistName(pharmacistUser.getName());
            auditLog.setPharmacistId(pharmacistUser.getPharmacistId());
            auditLog.setChangedBy(pharmacistUser.getName());
            medicationRecomInfoDao.updateRecomInfoPharmacist(recom.getId(), pharmacistUser.getName());
        }
        recomAuditLogDao.update(auditLog);

        if (PatientUtils.checkPatientIdExist(recom.getPatientId())) {
            //老版本待购工单暂不生成
//            recomUtil.recomNotBuyRemind(recom.getId());
            recomUtil.addToCart(recom);
            recomUtil.validateAndSendSuggestJoinGroupSystemMsg(recom);
            // 设置未购提醒(应该用不上了)
//            this.buyNoticeService.unbuyNotice(recom.getId(), 1);
        }
        recomUtil.recomUseNumAccumulation(recom);

        if (BooleanUtil.isFalse(unpackPrescription) && BooleanUtil.isTrue(pdBinding)) {
            sendWesternPreInstanceImMsg(recom, recomInfo, Boolean.FALSE, messageId, isAutoRequire);
            logService.pushMedicationRecomLog(recom);
            //注册ai场景
            aiAgentUtil.savePreWaitBuyAiScene(recom.getUcPatientId(), recom.getUcDoctorId(), parentSn);
        }

        //处方实例关联表发送状态修改
        Pair<PrescriptionInstanceRelation, PrescriptionInstanceRelation> instanceRelationPair = instanceRelationService.updateSendStateByInstanceSn(recom.getSerialNumber());

        if (PatientUtils.checkPatientIdExist(recom.getPatientId())) {
            //【健康档案】新增每个处方关联生成一条病历
            relationMedicalRecord(recom, diagnosis);
            // 开启医患的全病程周期
            startDiseaseCourseCycle(recom, instanceRelationPair);
            // 有效扫码审核
            recomUtil.sendEffectiveScanAuditMQ(recom);
            // 新五项数据有效扫描判定
            recomUtil.sendNewDataEffectiveScanMQ(recom);
        }
    }

    @Override
    public void startDiseaseCourseCycle(MedicationRecom recom, Pair<PrescriptionInstanceRelation, PrescriptionInstanceRelation> instanceRelationPair) {
        // 1.组装处方信息
        CyclePrescriptionInfoMsg cyclePrescriptionInfoMsg;
        Date businessTime;
        if (ObjectUtil.isNull(instanceRelationPair) || ObjectUtil.isNull(instanceRelationPair.getKey())) {
            // 不存在父处方实例的情况下,使用子处方信息
            cyclePrescriptionInfoMsg = CyclePrescriptionInfoMsg.builder()
                    .recommendId(recom.getId())
                    .serialNumber(recom.getSerialNumber())
                    .prescriptionTypeId(recom.getRecomType())
                    .build();
            businessTime = recom.getCreatedAt();
        } else {
            // 使用父处方信息
            PrescriptionInstanceRelation parentInstanceRelation = instanceRelationPair.getKey();
            // 判断缓存中是否存在,同一个父处方下的子实例不用循环发送
            boolean existsKey = RedisUtil.keyOps().existsKey(RedisKeyGenerator.getStartDiseaseCourseCycleKey(parentInstanceRelation.getInstanceSn()));
            if (existsKey) {
                log.warn("同一个父处方实例,不需要重复开启全病程周期,不处理,当前的父处方实例为:{}", parentInstanceRelation.getInstanceSn());
                return;
            }
            cyclePrescriptionInfoMsg = CyclePrescriptionInfoMsg.builder()
                    .recommendId(parentInstanceRelation.getId())
                    .serialNumber(parentInstanceRelation.getInstanceSn())
                    .prescriptionTypeId(PrescriptionTypeEnum.UNITE_PARENT_PRESCRIPTION.getValue())
                    .build();
            businessTime = com.drstrong.health.common.utils.DateUtils.localDateTimeToDate(parentInstanceRelation.getCreatedAt());
        }
        // 2.查询当前时间医生绑定的bd
        Long bdId = iBsUserDoctorDao.getBussinessIdByDoctorId(recom.getDoctorId());
        // 3.组装参数,发送 MQ
        StartDiseaseCourseCycleMqMsg startDiseaseCourseCycleMqMsg = StartDiseaseCourseCycleMqMsg.builder()
                .ucPatientId(recom.getUcPatientId())
                .patientId(recom.getPatientId())
                .ucDoctorId(recom.getUcDoctorId())
                .doctorId(recom.getDoctorId())
                .bdId(bdId)
                .businessTime(businessTime)
                .businessType(DiseaseCourseCycleBusinessTypeEnum.ADD_PRESCRIPTION.getCode())
                .cyclePrescriptionInfoMsg(cyclePrescriptionInfoMsg)
                .build();
        mqMessageHandler.sendMsg(mqTopicConfig.getStartDiseaseCourseCycleTopic(), null, startDiseaseCourseCycleMqMsg);
        // 4.缓存父处方编号,尽量避免每个子处方实例重复发送 MQ
        if (Objects.equals(PrescriptionTypeEnum.UNITE_PARENT_PRESCRIPTION.getValue(), cyclePrescriptionInfoMsg.getPrescriptionTypeId())) {
            String startDiseaseCourseCycleKey = RedisKeyGenerator.getStartDiseaseCourseCycleKey(cyclePrescriptionInfoMsg.getSerialNumber());
            RedisUtil.valueOps().set(startDiseaseCourseCycleKey, "1");
            RedisUtil.keyOps().expire(startDiseaseCourseCycleKey, 120);
            log.info("父处方实例编号已经缓存,key为:{}", startDiseaseCourseCycleKey);
        }
        log.info("开启医患的全病程周期,请求的参数为:{}", JSONUtil.toJsonStr(startDiseaseCourseCycleMqMsg));
    }

    public RecomEsignPharmacist esignAutoForPharmacist(Long recomId, Integer agencyId, Integer recomType) {
        RecomEsignPharmacist pharmacistUser = null;

        // 药师电子签名
        List<RecomEsignPharmacist> pharmacistUsers =
                recomEsignPharmacistDao.findAllPharmacistOrderByIdDescLimit(RecomEsignPharmacist.STATUS_NORMAL,
                        RecomEsignPharmacist.TYPE_AUTO_AUDIT_USER, agencyId, recomType, 10);
        if (pharmacistUsers != null && !pharmacistUsers.isEmpty()) {
            // 最后10名药师中随机
            int index = (int) (Math.random() * pharmacistUsers.size());
            pharmacistUser = pharmacistUsers.get(index);
            String signPwd = AESUtil.decrypt(RecomEsignPharmacistServiceImpl.PHARMACIST_SIGN_PASS_SECRET + pharmacistUser.getSalt(),
                    pharmacistUser.getEncodePassword());
            RecomEsignPharmacist finalPharmacistUser = pharmacistUser;
            LOGGER.warn("随机药师签名,recomId:{}, pharmacistUser:{}", JSONUtil.toJsonStr(pharmacistUser), recomId);
            ThreadPoolUtil.execute(() -> {
                try {
                    Thread.sleep(5000);
                    recomAuditService.pharmacistSign(recomId, finalPharmacistUser, signPwd);
                } catch (BusinessException e) {
                    LOGGER.warn("自动药师电子签名失败 recomId:{}, msg:{}", recomId, e.getMessage());
                } catch (Exception e) {
                    LOGGER.warn("自动药师电子签名异常 recomId:{}", recomId, e);
                }
            });
        }
        return pharmacistUser;
    }

    /**
     * 处方信息同步CRM
     * RecomCreaterServiceImpl.syncRecomToCrm()
     *
     * @param crmSync
     * @throws BusinessException
     * @throws Exception
     * @Author guoyongxiang
     * @Date 2017年8月4日
     * @since 2.9.0
     */
    @Override
    public void syncRecomToCrm(final RecomSyncParamVO crmSync) {

        // ThreadPoolUtil.execute(() -> RecomCreaterServiceImpl.this.remoter.crmRecomSync(crmSync));
    }

    /**
     * 发送推荐消息
     * RecomCreaterServiceImpl.sendRecomMessage()
     *
     * @param recom
     * @param recomDetail
     * @param recomInfo
     * @return
     * @throws BusinessException
     * @Author guoyongxiang
     * @Date 2017年8月4日
     * @since 2.9.0
     */

    private IMSendResultDTO sendRecomMessage(MedicationRecom recom, List<MedicationRecomDetail> recomDetail, DrMedicationRecomInfo recomInfo,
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

        List<IMRecomSendItemDTO> recomSendItem = new ArrayList<>();
        for (MedicationRecomDetail detail : recomDetail) {
            recomSendItem.add(new IMRecomSendItemDTO(detail.getPid(), detail.getSkuId(), detail.getName(), detail.getQuantity(), detail.getUsages(),
                    detail.getBakup()));
        }
        recomSend.setItems(recomSendItem);
        // 查询病历
//        MedicalRecordDoctorBO mrdBO = this.remoter.getDrCaseByRecomId(recom.getId());
        MedicalRecordDoctorBO mrdBO = emrFeignClient.getDrCaseByRecomId(recom.getId());
        // 判断是否有病历-2.19需求
        if (mrdBO != null) {
            if (!StringUtils.isEmpty(recordId) && recordId.equals(mrdBO.getRecordId())) {
                DoctorsMedicalRecordBO doctorsMedicalRecord = new DoctorsMedicalRecordBO();
                // 构建病历消息
                this.buildRecordMessage(doctorsMedicalRecord, mrdBO);
                recomSend.setDoctorsMedicalRecord(doctorsMedicalRecord);
            } else {
                LOGGER.warn("病历id为空或者病历对象和病历id不对应,recordId:{},boRecordId:{},recomId:{}", recordId, mrdBO.getRecordId(), recom.getId());
                throw new BusinessException(ExceptionCodes.PARAM_ERROR);
            }
        }
        IMSendResultDTO result = this.remoter.sendRecomMessage(recomSend);
        // 发送完处方后，通知同步处方数据
        //this.remoter.notifySyncRecom(recom.getDoctorId(), recom.getId());

        if (sendToPatient) {
            if (mrdBO != null) {// 有病历
                // 更新病历状态-2.19需求
                try {
//                    this.remoter.updateRecord(recordId);
                    emrFeignClient.updateDrCase(recordId);
                } catch (Exception e) {
                    LOGGER.info("更新病历状态异常,message:{}", e.getMessage());
                    throw new BusinessException(ExceptionCodes.FAILED);
                }
            } else {// 没有病历
                // 异步请求保存诊疗记录 modified by guoping since 2.18 原先同步到搜索服务改为同步到病例服务
                MedicalRecordBO medicalRecordBO = this.buildSyncMedicalRecordBO(recomInfo, recom);
//                this.remoter.addPrescriptionRecord(medicalRecordBO);
                emrFeignClient.addMedicalRecord(medicalRecordBO);
            }
            /*
             * 向患者发送短信提醒
             */
            RecomUserInfoBO userDto = this.remoter.getUserInfo(recom.getDoctorId(), recom.getPatientId(), false);
            if (recom.getType() == MedicationRecom.RECOM_TYPE_REQUIRE && userDto.getPatient().getPhone() != null) {
                SMSUtil.asyncSendSMS(userDto.getPatient().getPhone(), Template.RECOMMEND_REMIND_TO_PATIENT_TEMPLATE,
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
    public MedicalRecordBO buildSyncMedicalRecordBO(DrMedicationRecomInfo recomInfo, MedicationRecom recom) {
        MedicalRecordBO medicalRecordBO = new MedicalRecordBO();
        medicalRecordBO.setDoctorId(recomInfo.getDoctorId());
        medicalRecordBO.setDoctorName(recomInfo.getDoctorName());
        medicalRecordBO.setDepartment(recomInfo.getDepartmentName());
        medicalRecordBO.setHospitalId(recomInfo.getRecordHospitalId());
        medicalRecordBO.setHospitalName(recomInfo.getHospitalName());
        medicalRecordBO.setPatientId(recomInfo.getPatientId());
        medicalRecordBO.setName(recomInfo.getPatientName());
        medicalRecordBO.setGender(recomInfo.getPatientGender());
        medicalRecordBO.setAge(recomInfo.getPatientAge());
        medicalRecordBO.setAgeUnit(recomInfo.getPatientAgeUnit());
        medicalRecordBO.setCaseType(MedicalRecordBO.CASETYPE_RECOM);
        medicalRecordBO.setRelation(MedicalRecordBO.RELATION_ONESELF);
        medicalRecordBO.setCreateAt(new Date());
        medicalRecordBO.setCreateBy("doctor:" + recomInfo.getDoctorId());
        MedicalRecordRecomBO medicalRecordRecomBO = new MedicalRecordRecomBO();
        medicalRecordRecomBO.setRecommendId(recomInfo.getRecommendId());
        medicalRecordRecomBO.setInvalid(recom.getInvalid());
        medicalRecordBO.setRecordRecom(medicalRecordRecomBO);
        if (Objects.nonNull(recom.getUcDoctorId()) && Objects.nonNull(recom.getUcDoctorId())) {
            medicalRecordBO.setUcPatientId(recom.getUcPatientId());
            medicalRecordBO.setUcDoctorId(recom.getUcDoctorId());
        }

        // 处理就诊人
        medicalRecordBO.setPatientProfileId(recom.getPatientProfileId());
        return medicalRecordBO;
    }

    /**
     * 获取医生科室信息，处方相关科室只显示一级科室
     *
     * @param userInfo       医生信息
     * @param recordHospital 医生备案医院信息
     * @return
     * @throws BusinessException
     * @Author gongbaoqiang
     * @Date 2018年10月16日
     * @Version 3.4.0
     */
    @Override
    public String getDepartmentName(RecomUserInfoBO userInfo, RecordHospitalDTO recordHospital) throws BusinessException {
        String departmentName = "";
        //其他医生显示科室为：一级科室 ——医生端V3.4.0需求变动-2018-10-16
        String parentDepartmentName = userInfo.getDoctor().getParentDepartmentName();
        if (StringUtils.isNotBlank(parentDepartmentName)) {
            departmentName = parentDepartmentName;
        }
        return departmentName;
    }

    /**
     * 重置复购提醒
     * RecomCreaterServiceImpl.rePurchaseRemindReset()
     *
     * @param patientId
     * @Author guoyongxiang
     * @Date 2017年8月5日
     * @since 2.9.0
     */
    private void rePurchaseRemindReset(Long patientId) {
        try {
            if (!PatientUtils.checkPatientIdExist(patientId)) {
                return;
            }
            doctorFeignClient.updateSendCycle(patientId);
        } catch (BusinessException e) {
            //e.printStackTrace();
            LOGGER.warn("[recom]通知复购提醒失败patientId:{}", patientId, e);
        }
    }

    /**
     * 处方中的患者信息和诊断存入病历中
     * RecomCreaterServiceImpl.recomToDrCaseParams()
     *
     * @param vo
     * @param params
     * @throws BusinessException
     * @Author lichaopi
     * @Date 2018年6月27日
     * @since 1.0.0
     */
    private void recomToDrCaseParams(Long doctorId, RecomParamVO vo, DrCaseParams params) throws BusinessException {
        params.setDoctorId(doctorId);
        params.setPatientId(vo.getPatientId());
        params.setPatientName(vo.getPatientName());
        params.setAge(vo.getPatientAge());
        params.setAgeUnit(vo.getPatientAgeUnit());
        params.setPatientGender(vo.getPatientGender());
        //用户中心id：
        params.setUcDoctorId(vo.getUcDoctorId());
        params.setUcPatientId(vo.getUcPatientId());

        // 转换一下，因为保存推荐时会删除掉
        if (vo.getDiagnosis() != null) {
            List<String> diagnosisList = new ArrayList<>();
            for (String str : vo.getDiagnosis()) {
                diagnosisList.add(str);
            }
            params.setDiagnosisList(diagnosisList);
        }

        // 智能处方优化，如果最新的诊断信息不为空，转换后设置到 params 中，调用 emr 服务时需要用到
        if (CollectionUtils.isNotEmpty(vo.getDiagnosisInfoList())) {
            List<DiagnosisRecomBO> diagnosisInfoList = Lists.newArrayListWithCapacity(vo.getDiagnosisInfoList().size());

            vo.getDiagnosisInfoList().forEach(info -> {
                DiagnosisRecomBO recomBO = new DiagnosisRecomBO();
                recomBO.setDiagnosisName(info.getDiagnosisName());
                recomBO.setRemark(info.getRemark());
                diagnosisInfoList.add(recomBO);
            });
            params.setDiagnosisInfoList(diagnosisInfoList);
        }
    }

    /**
     * 构建病历消息内容
     * RecomCreaterServiceImpl.buildRecordMessage()
     *
     * @param messageBO
     * @param bo
     * @Author lichaopi
     * @Date 2018年6月28日
     * @since 1.0.0
     */
    @Override
    public void buildRecordMessage(DoctorsMedicalRecordBO messageBO, MedicalRecordDoctorBO bo) {
        messageBO.setMedicalRecordId(bo.getRecordId());// 病历id
        messageBO.setDoctorId(bo.getDoctorId());
        messageBO.setPatientId(bo.getPatientId());
        messageBO.setDoctorName(bo.getDoctorName());// 医生姓名
        messageBO.setDoctorTitle(bo.getTitle());// 职称
        messageBO.setDoctorHospital(bo.getHospitalName());// 医院姓名
        messageBO.setPatientName(bo.getPatientName());// 患者姓名
        messageBO.setPatientGender(bo.getGenderName());// 性别
        messageBO.setAge(bo.getAge() + bo.getAgeUnit());// 年龄
        messageBO.setMainComplaint(bo.getMainComplaint());// 主诉
        messageBO.setDiagnosis(bo.getDiagnosis());// 诊断
        messageBO.setDoctorsSummary(bo.getPatientOrder());// 医生端的医嘱内容
        messageBO.setPatientsMedicalRecordId(bo.getPtRecordId());// 发送患者的病历id
        messageBO.setDisplayType(bo.getDisplayType());// 病历消息类型
    }

    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRES_NEW)
    public String savePrescriptionFile(RecomUserInfoBO userInfo, MedicationRecom recom, DrMedicationRecomInfo info,
                                       List<RecomItemParamVO> details) {
        String eSginLink = "";
        String filePath = "";
        try {
            filePath = this.generatePrescriptionFile(userInfo, recom, info, details);

            // 调用爱签加盖
            eSignAcSignService.handleOrgSign(recom, filePath);

            this.savePrescriptionFile(recom.getSerialNumber(), filePath, recom.getId(), RecommPrescription.TYPE_UNSIGN);
        } catch (Exception e) {
            LOGGER.error("电子签名-生成处方文件失败 doctorId:{}, patientId:{}, recomId:{}", info.getDoctorId(), info.getPatientId(), info.getRecommendId(), e);
        }

        try {
            if (!StringUtils.isBlank(filePath) && info.getDoctorSignStatus() == DrMedicationRecomInfo.DOCTOR_SIGN_STATUS_UNDO) {
                LOGGER.info("电子签名-需要签名处方,发起预签署 recomId:{}", recom.getId());
                // 调用电子签名厂商获取签名页链接
                eSginLink = eSignAcSignService.preSign(userInfo.getDoctor().getId(), recom.getId(),
                        STATIC_BASE_PATH + filePath, userInfo.getDoctor().getAuthorizeSign(), recom.getAgencyId());
            }
        } catch (Exception e) {
            LOGGER.error("电子签名-发起预签署失败 doctorId:{}, patientId:{}, recomId:{}", info.getDoctorId(), info.getPatientId(), info.getRecommendId(), e);
        }
        return eSginLink;
    }

    /**
     * 保存处方文件
     *
     * @param name
     * @param path
     * @param recomId
     * @param type
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void savePrescriptionFile(String name, String path, Long recomId, Integer type) {
        RecommPrescription recommPrescription = new RecommPrescription();
        recommPrescription.setPrescriptionPhotoName(name);
        recommPrescription.setRecommendId(recomId);
        recommPrescription.setPrescriptionPhotoUrl(path);
        recommPrescription.setType(type);
        recommPrescription.setCreatedAt(new Date());
        recommPrescriptionDao.save(recommPrescription);
    }

    @Override
    public RecommPrescription getByRecomIdAndType(Long recomId, Integer type) {
        return recommPrescriptionDao.findByRecomIdAndType(recomId, type);
    }

    /**
     * 生成处方文件
     *
     * @param recom
     * @param info
     * @param details
     * @return
     * @throws IOException
     * @throws DocumentException
     */

    private String generatePrescriptionFile(RecomUserInfoBO userInfo, MedicationRecom recom, DrMedicationRecomInfo info,
                                            List<RecomItemParamVO> details) throws IOException, DocumentException {
        // 文件名： {医生ID}_{患者ID}_{处方编号}.png
        String fileName = recom.getDoctorId() + "_" + recom.getPatientId() + "_" + recom.getSerialNumber() + ".pdf";
        // 文件路径： {basePath}/{医生Id}/{患者Id}_{处方编号}/
        String filePath =
                PREC_BASE_PATH_PREFIX + "/" + recom.getDoctorId() + "/" + recom.getPatientId() + "_" + recom.getSerialNumber() + "/" + fileName;

        // 组装处方对象
        PrescriptionFileService.PrescriptionInfo prescriptionInfo = new PrescriptionFileService.PrescriptionInfo();
        Integer agencyId = recom.getAgencyId();
        prescriptionInfo.setHospitalName(AgencyNewContant.getNameByCode(agencyId, recom.getCreatedAt()));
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
        List<PrescriptionFileService.PrescriptionSku> skus =
                details.stream()
                        .map(d -> PrescriptionFileService.PrescriptionSku.builder()
                                .name(d.getRecomName())
                                .quantity(d.getQuantity())
                                .useges(d.getUsage())
                                .backup(d.getBackup())
                                .build())
                        .collect(Collectors.toList());
        prescriptionInfo.setSkus(skus);
        prescriptionInfo.setRemark(StrUtil.isNotEmpty(recom.getRemark()) ? recom.getRemark() : "无");
        prescriptionInfo.setRecomType(recom.getRecomType());
        // 智能处方优化迭代，诊断信息拼接备注字段
        String diagnosisStr = buildDiagnosisStr(recom.getId());
        if (StringUtils.isNotBlank(diagnosisStr)) {
            prescriptionInfo.setDiagnosis(diagnosisStr);
        }
        prescriptionInfo.setTaboo(recom.getTaboo());
        prescriptionInfo.setAdvice(recom.getAdvice());
        prescriptionInfo.setExhortation();
        PrescriptionInstanceRelation prescriptionInstanceRelation = instanceRelationService.queryByInstanceSn(recom.getSerialNumber());
        if (ObjectUtil.isNotNull(prescriptionInstanceRelation)) {
            prescriptionInfo.setShowPrice(!instanceServicePolicyService.existServicePolicyByInstanceSn(prescriptionInstanceRelation.getParentSn()));
        }
        this.prescriptionFileService.generatePDF(STATIC_BASE_PATH + filePath, prescriptionInfo, agencyId, BigDecimal.ZERO);
        return filePath;
    }

    public String buildDiagnosisStr(Long recommendId) {
        List<DrMedicationRecomDiagnosis> diagnosisList = medicationRecomDiagnosisDao.getRecomByRecomId(recommendId);
        if (CollectionUtils.isEmpty(diagnosisList)) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        diagnosisList.forEach(recomDiagnosis -> {
            sb.append(recomDiagnosis.getName());
            if (StringUtils.isNotBlank(recomDiagnosis.getRemark())) {
                sb.append(CommonSymbolConstant.CHINESE_LEFT_PARENTHESIS).append(recomDiagnosis.getRemark()).append(CommonSymbolConstant.CHINESE_RIGHT_PARENTHESES);
            }
            sb.append(CommonSymbolConstant.ENGLISH_COMMA);
        });
        String diagnosisStr = sb.toString();
        if (StringUtils.isNotBlank(diagnosisStr)) {
            // 去除最后一个逗号
            return diagnosisStr.substring(0, diagnosisStr.length() - 1);
        } else {
            return null;
        }
    }

    @Override
    public MedicationRecomBO getRecomVO(Long recomId) {
        MedicationRecom recom = this.medicationRecomDao.get(recomId);
        MedicationRecomBO recomVO = new MedicationRecomBO();
        if (null != recom) {
            BeanUtils.copyProperties(recom, recomVO);
            DrMedicationRecomInfo recomInfo = this.medicationRecomInfoDao.getRecomInfoByRecomId(recomId);
            if (recomInfo != null) {
                recomVO.setDoctorName(recomInfo.getDoctorName());
            }
        }
        return recomVO;
    }


    /**
     * 最新西药开方【bookmark】
     *
     * @param doctorId
     * @param recomId
     * @param force
     * @param consultId
     * @return
     * @throws BusinessException
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @Deprecated
    public RecomResultVO saveRecomConfirmIm(Long doctorId, Long recomId, Boolean force, Long consultId) throws BusinessException {
        Date now = DateUtil.getCurrentDate();
        long start = System.currentTimeMillis();
        // 查询推荐数据
        MedicationRecom recom = medicationRecomDao.get(recomId);

        if (recom == null) {
            LOGGER.warn("[recom]推荐不存在recomId:{}, doctorId:{}", recomId, doctorId);
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_EXITS);
        }

        consultId = Objects.nonNull(recom.getSessionId()) ? recom.getSessionId() : consultId;
        recom.setSessionId(consultId);
        // TODO jys 需要关注
        // 如果是续方，需关联问诊id
        Integer recomSource = recom.getRecomSource();
        if (recomSource != null && (recomSource == 6 || recomSource == 7)) {
            // 发起免费问诊
            Long consultIdForXuFang = cureConsultFeignClient.getConsultIdForXuFangV2(recom.getUcDoctorId(), recom.getUcPatientId(), recom.getRecomSource(), recom.getPatientProfileId());
            log.info("getConsultId consultIdForXuFang:{}", consultIdForXuFang);
            recom.setSessionId(consultIdForXuFang);
            consultId = consultIdForXuFang;
            medicationRecomDao.update(recom);
        }
        Assert.isTrue(Objects.nonNull(recom.getSessionId()) && recom.getSessionId() != 0, () -> new com.drstrong.health.common.exception.BusinessException("获取问诊信息失败"));
        try {
            log.info("医生续方成功 完成续方工单 recom:{}", recom);
            adAssistantFeignClient.completeWorkerOrderByRequireMedicationId(recom.getRequireId());
        } catch (Exception e) {
            log.error("医生续方成功 完成续方工单失败 recom:{} e:{}", recom, e.toString());
        }

        // 获取医生患者信息(手机)
        RecomUserInfoBO userInfo = remoter.getUserInfo(doctorId, recom.getPatientId());
        // 查询推荐药品详情列表
        List<MedicationRecomDetail> detail = medicationRecomDetailDao.findByRecommendId(recomId);
        // 查询推荐处方信息
        DrMedicationRecomInfo recomInfo = medicationRecomInfoDao.getRecomInfoByRecomId(recomId);
        // 获取诊断信息
        List<DrMedicationRecomDiagnosis> diagnosisByRecomId = medicationRecomDiagnosisDao.getRecomDiagnosisByRecomId(recomId);
        //发送处方前校验是否发送电子病历
        try {
            recomUtil.sendRecord(recom, recomInfo, diagnosisByRecomId);
        } catch (Exception e) {
            LOGGER.warn("自动发送发送电子病历异常", recomId, e);
        }

        //增加审核信息
        recomUtil.addRecomAudit(recom, recomInfo);

        LOGGER.info("[recom cost]推荐表信息查询 recomId:{}, cost:{}", recomId, System.currentTimeMillis() - start);

        start = System.currentTimeMillis();

        LOGGER.info("[recom cost]查询医生信息 recomId:{}, cost:{}", recomId, System.currentTimeMillis() - start);

        // 业务逻辑状态校验
        verifyRecomConfirmInfo(recomId, doctorId, recom.getPatientId(), recom.getForceRecom(), force, recomInfo, userInfo);
        recom.setForceRecom(MedicationRecom.FORCE_RECOM_STATUS_SEND);

        if (force) {
            // 不电子签名-需要签名医生-签名失败，强制推荐
            medicationRecomInfoDao.updateDoctorSignStatus(recom.getId(), DrMedicationRecomInfo.DOCTOR_SIGN_STATUS_UNDO, null);
            recom.setForceRecom(MedicationRecom.FORCE_RECOM_STATUS_FORCE_SEND);
            recomUtil.recomSignWarningMsg(doctorId, recomId);
        }
        //返回vo
        RecomResultVO recomRecordVO = new RecomResultVO();
        String messageId = "";

        // 处理推荐处方修改
        handleRecommendModify(recom, detail, diagnosisByRecomId);
        dealPackageActivity(recom, detail, diagnosisByRecomId);
        // 设置处方过期时间
        int randomCheckTime = (int) (Math.random() * 100 % 20) + 10;
        recom.setExpireAt(new Date(now.getTime() + MEDICATION_RECOM_EXPIRATION + randomCheckTime * 1000));

        CrmRecomSettingVO settingVO = recomSettingFunc.getSetting();
        messageId = sendRecomImMessage(recom, detail, recomInfo, null, Boolean.FALSE);
        //新版发送逻辑，新增审核消息类型 随机10s-30s审核
        if (CrmRecomSettingVO.AUDIT_TYPE_AUTO.equals(settingVO.getAudit())) {

            ThreadPoolUtil.schedule(() -> {
                transactionUtil.transactWithoutResult(s -> {
                    try {
                        log.info("异步发送西药处方im消息:{}", recom);
                        syncRecomAudit(recom, recomInfo, detail);
                        //免发送关联协定方
                        instanceRelationService.combinationPrescriptionSend(recomId);
                    } catch (BusinessException e) {
                        e.printStackTrace();
                    }
                });
            }, randomCheckTime, TimeUnit.SECONDS);
        }
        recomRecordVO.setMessageId(messageId);
        //一键续方的处方不开启会话
        if (recom.getRequireId() == null || recom.getRequireId() == 0L) {
            start = System.currentTimeMillis();
            // 向IM发送推药消息
            LOGGER.info("[recom cost]发送IM消息 recomId:{}, cost:{}", recomId, System.currentTimeMillis() - start);
            // 更新会话表推药标识
            recom.setChangedAt(now);
            recom.setSessionId(Objects.isNull(consultId) ? 0L : consultId);
            medicationRecomDao.update(recom);
        } else {
            try {
                //更新求药申请状态为已续方
                medicationRequireService.handleRequire(recom.getRequireId(), MedicationRequire.APPLY_STATUS_REPEAT, null);
            } catch (BusinessException e) {
                LOGGER.error("更新续方申请状态异常：msg={}", e.getMessage());
            }

            // 续方成功，关闭医生的续方待办
            backlogHandler.closePatientApplyXuFangBacklog(recom.getRequireId());
        }
        start = System.currentTimeMillis();
        // 重置推药提醒
        rePurchaseRemindReset(recom.getPatientId());
        LOGGER.info("[recom cost]重置购药提醒 recomId:{}, cost:{}", recomId, System.currentTimeMillis() - start);

        List<String> diagnosis = diagnosisByRecomId.stream().map(DrMedicationRecomDiagnosis::getName).collect(Collectors.toList());
        PatientIntelligentLabelUtil.putDiagnosis(doctorId, recom.getPatientId(), diagnosis);

        LOGGER.info("[微信续方数据]:{}", JSON.toJSONString(recomRecordVO));

        // 2.2.1 保存诊断历史记录
        historyDiagnosisService.saveDrHistoryDiagnosis(doctorId, recomInfo.getUcDoctorId()
                , diagnosisByRecomId, MedicationRecom.RECOM_TYPE_WESTERN, recom.getSerialNumber());

        //【健康档案】新增每个处方关联生成一条病历
        relationCase(recom, detail, diagnosisByRecomId);
        recomUtil.saveTreatmentServiceFeeSettingLogAddRequest(recomId, consultId);
        return recomRecordVO;
    }


    public Long getAndNewConsultId(Long consultId, MedicationRecom recom) {
        Integer recomSource = recom.getRecomSource();
        if (recomSource != null && (recomSource == 6 || recomSource == 7)) {
            // 发起免费问诊
            Long consultIdForXuFang = cureConsultFeignClient.getConsultIdForXuFangV2(recom.getUcDoctorId(), recom.getUcPatientId(), recom.getRecomSource(), recom.getPatientProfileId());
            log.info("getConsultId consultIdForXuFang:{}", consultIdForXuFang);
            recom.setSessionId(consultIdForXuFang);
            consultId = consultIdForXuFang;
            medicationRecomDao.update(recom);
        }
        return consultId;
    }

    private void handleRecommendModify(MedicationRecom recom, List<MedicationRecomDetail> detail, List<DrMedicationRecomDiagnosis> drMedicationRecomDiagnosisList) {
        if (ObjectUtil.isNull(recom)) {
            return;
        }
        if (ObjectUtil.notEqual(recom.getPrescriptionSource(), MedicationRecom.RECOM_SOURCE_RECOMMEND)) {
            log.info("处方实例非推荐处方,recomId:{}", recom.getId());
            return;
        }
        PrescriptionInstanceRelation instanceRelation = instanceRelationService.queryByInstanceId(recom.getId());
        if (ObjectUtil.isNull(instanceRelation)) {
            log.warn("发送处方处方实例不存在,recomId:{}", recom.getId());
            return;
        }
        if (ObjectUtil.notEqual(instanceRelation.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue())) {
            log.info("处方实例非推荐处方,instanceRelation:{}", instanceRelation.getInstanceId());
            return;
        }
        PrescriptionRecom prescriptionRecom = prescriptionRecommendMapper.getPrescriptionRecomByPrescriptionSn(instanceRelation.getPrescriptionSn());
        if (ObjectUtil.isNull(prescriptionRecom)) {
            log.warn("推荐处方模板不存在,instanceId:{}", instanceRelation.getInstanceId());
            return;
        }
        recom.setOriginRecom(prescriptionRecom.getId());
        if (checkDrIfModifyPrescriptionRecom(detail, recom)) {
            recom.setIsModify(Constants.RECOM_MODIFY_YES);
        } else {
            recom.setIsModify(Constants.RECOM_MODIFY_NO);
            Long activityTemplateId = activityTemplateService.getActivityTemplateId(recom.getOriginRecom(), 0, drMedicationRecomDiagnosisList.stream().sorted(Comparator.comparing(DrMedicationRecomDiagnosis::getId).reversed()).map(DrMedicationRecomDiagnosis::getDiagnosisId).collect(Collectors.toList()));
            LOGGER.info("推荐方未修改,活动模板id:{}", activityTemplateId);
            if (activityTemplateId != 0) {
                buildActivityPresRelation(recom, activityTemplateId);
            }
        }
    }

    /**
     * 判断处方包含的套餐是否关联了临观活动,为真则向活动处方关联表插入数据
     */
    private void dealPackageActivity(MedicationRecom recom, List<MedicationRecomDetail> detail, List<DrMedicationRecomDiagnosis> drMedicationRecomDiagnosisList) {
        Long activityTemplateId = null;
        List<MedicationRecomDetail> recomPackageDetails = detail.stream().sorted(Comparator.comparing(MedicationRecomDetail::getId).reversed()).filter(s -> s.getActivityType() == 1).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(recomPackageDetails)) {
            return;
        }
        ActivityPackageListReq req = new ActivityPackageListReq();
        req.setPackageCodes(Lists.newArrayList(recomPackageDetails.iterator().next().getActivityCode()));
        List<RecommendedPackageVO> recommendedPackageVOList = productBussinessRemoteApi.getActivityPackageList(req).getData();
        if (CollectionUtils.isNotEmpty(recommendedPackageVOList)) {
            activityTemplateId = activityTemplateService.getActivityTemplateId(recommendedPackageVOList.iterator().next().getId(), 1, drMedicationRecomDiagnosisList.stream().sorted(Comparator.comparing(DrMedicationRecomDiagnosis::getId).reversed()).map(DrMedicationRecomDiagnosis::getDiagnosisId).collect(Collectors.toList()));
        }
        if (Objects.nonNull(activityTemplateId)) {
            buildActivityPresRelation(recom, activityTemplateId);
        }
    }

    /**
     * IM处方消息V2
     *
     * @param recom
     * @param recomDetail
     * @param recomInfo
     * @param recordId
     * @return
     * @throws BusinessException
     */
    private String sendRecomImMessage(MedicationRecom recom, List<MedicationRecomDetail> recomDetail, DrMedicationRecomInfo recomInfo, String recordId, Boolean isAutoRequire) throws BusinessException {

        String msgId = StrUtil.EMPTY;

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
        List<IMRecomSendItemDTO> recomSendItem = new ArrayList<>();
        for (MedicationRecomDetail detail : recomDetail) {
            recomSendItem.add(new IMRecomSendItemDTO(detail.getPid(), detail.getSkuId(), detail.getName(), detail.getQuantity(), detail.getUsages(),
                    detail.getBakup()));
        }
        recomSend.setItems(recomSendItem);

        // 查询病历
        MedicalRecordDoctorBO mrdBO = emrFeignClient.getDrCaseByRecomId(recom.getId());
        // 判断是否有病历-2.19需求
        if (mrdBO != null) {
            if (!StringUtils.isEmpty(recordId) && recordId.equals(mrdBO.getRecordId())) {
                DoctorsMedicalRecordBO doctorsMedicalRecord = new DoctorsMedicalRecordBO();
                // 构建病历消息
                this.buildRecordMessage(doctorsMedicalRecord, mrdBO);
                recomSend.setDoctorsMedicalRecord(doctorsMedicalRecord);
            } else {
                LOGGER.warn("病历id为空或者病历对象和病历id不对应,recordId:{},boRecordId:{},recomId:{}", recordId, mrdBO.getRecordId(), recom.getId());
                throw new BusinessException(ExceptionCodes.PARAM_ERROR);
            }
        }

        MsgVO msgVO = null;
        //自动续方不发送im消息
        if (Objects.isNull(isAutoRequire) || !isAutoRequire) {
            msgVO = instanceRelationService.sendWesternPreInstanceInReviewImMsg(recom, recomInfo);
        }
        msgId = Optional.ofNullable(msgVO).map(MsgVO::getMsgId).orElse(StrUtil.EMPTY);
        if (sendToPatient) {
            if (mrdBO != null) {// 有病历
                // 更新病历状态-2.19需求
                try {
                    emrFeignClient.updateDrCase(recordId);
                } catch (Exception e) {
                    LOGGER.info("更新病历状态异常,message:{}", e.getMessage());
                    throw new BusinessException(ExceptionCodes.FAILED);
                }
            } else {// 没有病历
                // 异步请求保存诊疗记录 modified by guoping since 2.18 原先同步到搜索服务改为同步到病例服务
                MedicalRecordBO medicalRecordBO = this.buildSyncMedicalRecordBO(recomInfo, recom);
                emrFeignClient.addMedicalRecord(medicalRecordBO);
            }
            /*
             * 向患者发送短信提醒
             */
            RecomUserInfoBO userDto = this.remoter.getUserInfo(recom.getDoctorId(), recom.getPatientId(), false);
            if (recom.getType() == MedicationRecom.RECOM_TYPE_REQUIRE && userDto.getPatient().getPhone() != null) {
                SMSUtil.asyncSendSMS(userDto.getPatient().getPhone(), Template.RECOMMEND_REMIND_TO_PATIENT_TEMPLATE,
                        userDto.getDoctor().getHospitalName(), userDto.getDoctor().getDepartmentName(), userDto.getDoctor().getName());
            }
        }
        return msgId;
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

        //没有新增和删除药品，只增加了药品数量时，不记录修改操作
        boolean modify = true;
        if (addDrugsList.isEmpty() && deleteDrugsList.isEmpty() && !updateDrugsList.isEmpty()) {
            modify = updateDrugsList.stream().filter(s -> s.getUpdateQuantity() < s.getQuantity()).collect(Collectors.toList()).isEmpty() ? false : true;
        }
        if (!addDrugsList.isEmpty()) {
            log.setAddDrugs(JSONArray.parseArray(JSON.toJSONString(addDrugsList)).toString());
        }
        if (!deleteDrugsList.isEmpty()) {
            log.setDeleteDrugs(JSONArray.parseArray(JSON.toJSONString(deleteDrugsList)).toString());
        }
        if (!updateDrugsList.isEmpty()) {
            log.setUpdateDrugs(JSONArray.parseArray(JSON.toJSONString(updateDrugsList)).toString());
        }
        // 推荐处方二期修改：新增药品类型不算作修改处方
        if ((deleteDrugsList.size() > 0 || updateDrugsList.size() > 0) && modify) {
            Integer result = drModifyPrescriptionRecomLogMapper.insert(log);
            return result > 0;
        }
        return false;
    }


    @Deprecated
    public MsgVO recomImMessage(MedicationRecom recom, List<MedicationRecomDetail> recomDetail, DrMedicationRecomInfo recomInfo, boolean pharmacistAudit) {
        // 获取诊断信息  （智能处方优化迭代，增加了诊断备注信息）
        List<DrMedicationRecomDiagnosis> recomDiagnosisList = medicationRecomDiagnosisDao.getRecomDiagnosisByRecomId(recom.getId());
        List<String> diagnosisNames = Lists.newArrayListWithCapacity(recomDiagnosisList.size());
        List<DiagnosisRecomBO> diagnosisInfoList = Lists.newArrayListWithCapacity(recomDiagnosisList.size());
        recomDiagnosisList.forEach(recomDiagnosis -> {
            diagnosisNames.add(recomDiagnosis.getName());
            DiagnosisRecomBO recomBO = new DiagnosisRecomBO();
            recomBO.setDiagnosisName(recomDiagnosis.getName());
            recomBO.setRemark(recomDiagnosis.getRemark());
            diagnosisInfoList.add(recomBO);
        });
        //西药药品信息
        List<RecommandDrugItem> items = new ArrayList<>();
        recomDetail.forEach(r -> {
            RecommandDrugItem recommandDrugItem = new RecommandDrugItem();
            recommandDrugItem.setProductId(r.getPid());
            recommandDrugItem.setSkuId(r.getSkuId());
            recommandDrugItem.setProductName(r.getName());
            recommandDrugItem.setQuantity(r.getQuantity());
            recommandDrugItem.setUsage(r.getUsages());
            recommandDrugItem.setBakup(r.getBakup());
            items.add(recommandDrugItem);
        });
        CustomMessagePatientDoctorDTO messagePatientDoctorDTO = new CustomMessagePatientDoctorDTO();
        messagePatientDoctorDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        messagePatientDoctorDTO.setFrom(String.valueOf(recom.getUcDoctorId()));
        messagePatientDoctorDTO.setFromType(UserTypeEnum.DOCTOR);
        messagePatientDoctorDTO.setPatientId(recom.getUcPatientId());
        messagePatientDoctorDTO.setDoctorId(recom.getUcDoctorId());
        String itemsJson = JSONArray.parseArray(JSON.toJSONString(items)).toString();
        // 模仿 items 字段的写法，客户端统一的解析方式
        String diagnosisInfoListJson = JSONArray.parseArray(JSON.toJSONString(diagnosisInfoList)).toString();
        if (pharmacistAudit) {
            messagePatientDoctorDTO.setMsgType(MsgTypeEnum.WESTERN_RECOMMEND_WAIT_AUDIT.getBusinessType());
        } else {
            messagePatientDoctorDTO.setMsgType(MsgTypeEnum.WESTERN_RECOMMEND.getBusinessType());
        }
        Integer instanceBusinessType = 0;
        try {
            PrescriptionInstanceRelation instanceRelation = instanceRelationService.queryByInstanceId(recom.getId());
            if (ObjectUtil.isNotNull(instanceRelation)) {
                instanceBusinessType = instanceRelation.getInstanceBusinessType();
            }
        } catch (Exception e) {
            log.info("发送西药处方im消息卡片查询实例关联关系异常,e:{}", e);
        }
        RecommandDrug recommandDrug = RecommandDrug.builder()
                .recommandId(recom.getId())
                .requireId(recom.getRequireId())
                .recommandStatus(pharmacistAudit ? DrMedicationRecomInfo.CHECKING_STATUS_IN : DrMedicationRecomInfo.CHECKING_STATUS_PASS)
                .showPublicFee(recomInfo.getShowPublicFee())
                .items(itemsJson)
                .invalid(recom.getInvalid())
                .diagnosis(StringUtils.join(diagnosisNames, ","))
                .diagnosisInfoList(diagnosisInfoListJson)
                .patientName(recomInfo.getPatientName())
                .patientAge(recomInfo.getPatientAge())
                .patientAgeUnit(recomInfo.getPatientAgeUnit())
                .patientGender(recomInfo.getPatientGender())
                .buyFlag(0)
                .prescriptionBusinessType(instanceBusinessType)
                .build();

        if (!pharmacistAudit) {
            // 西药处方审核通过 处理新增复诊预约卡片消息
            recomUtil.doSaveReserveInfoAndBuildRecommendDrug(recom, recommandDrug);

            // 发送mq处理处方开方埋点
            recomUtil.sendRecommendEventTrace(recom.getId());

            // 处理用药周期相关  @Since 2025-3-17 心身临观
            recomUtil.handleOnlineMedicationCyclePlan(recom);

            // 补充诊疗记录工单 自动完成条件：上传补充诊疗记录、开方
            LOGGER.info("补充诊疗记录工单 自动完成条件：上传补充诊疗记录、开方 recom={}", recom);
            recomUtil.handleSendSupplementMedicalRecordInvalidEventMqMsg(recom);

            // 处理续方时判断生成复诊核销工单
            recomUtil.effectiveScanCodeWorkOrderCheck(recom);
        }

        String jsonStr = JSONObject.toJSONString(recommandDrug);
        Map paramMap = JSONObject.parseObject(jsonStr);
        messagePatientDoctorDTO.setData(paramMap);
        LOGGER.info("处方消息IM消息体：messagePatientDoctorDTO:{}", messagePatientDoctorDTO.toString());
        CommonResponse<MsgVO> commonResponse = imServiceApi.sendCustomMessageWithPatientDoctor(messagePatientDoctorDTO);
        LOGGER.info("处方消息IM消息返回结果：commonResponse:{}", commonResponse.toString());
        MsgVO msgVO = commonResponse.getData();
        msgVO.setMsgType(messagePatientDoctorDTO.getMsgType());

        if (!pharmacistAudit && recommandDrug.getReserveState() != null) {
            // 发送待患者确认系统消息： 当为待患者确认时才发送
            if (CureReserveConstant.RESERVE_STATE_PATIENT.equals(recommandDrug.getReserveState())) {
                recomUtil.sendCustomMessagePatientToConfirm(recom);
            }
        }
        return msgVO;
    }

    public void sendWesternImMessage(RecomEsignDTO recomEsignDTO) {
        MedicationRecom recom = recomEsignDTO.getRecom();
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
                PrescriptionInstancePushReq pushReq = PrescriptionInstancePushReq.builder()
                        .consultId(consultId)
                        .recomId(recom.getId())
                        .force(Boolean.FALSE)
                        .ucDoctorId(recom.getUcDoctorId())
                        .doctorId(recom.getDoctorId())
                        .build();
                recomCreaterService.saveWesternMedicineConfirmPush(pushReq);
            } catch (Exception e) {
                LOGGER.warn("免签开方异常 recomId:{}, e:", recom.getId(), e);
            } finally {
                RequestContextHolder.resetRequestAttributes();
            }
        });
    }

    private void buildActivityPresRelation(MedicationRecom recom, Long activityTemplateId) {
        // 保存处方活动关联表信息
        ActivityPresRelation relation = new ActivityPresRelation();
        relation.setActivityFlag(1).setDaModifyFlag(0).setPrescriptionType(PrescriptionConstant.PRES_ONLINE)
                .setPrescriptionId(recom.getId()).setSerialNumber(recom.getSerialNumber())
                .setActivityTemplateId(activityTemplateId).setCreatedBy(recom.getUcDoctorId());
        activityPresRelationService.save(relation);
    }


    /**
     * 关联生成一条病历
     *
     * @param recom
     * @param detail
     * @param diagnosisByRecomId
     */
    @Override
    public void relationCase(MedicationRecom recom, List<MedicationRecomDetail> detail, List<DrMedicationRecomDiagnosis> diagnosisByRecomId) {
        //是否协定方
        Boolean isXdf = Boolean.FALSE;
        DrMedicationRecomInfo recomInfo = medicationRecomInfoDao.getRecomInfoByRecomId(recom.getId());

        //互联网医院名称
        String hospitalName = Objects.equals(recom.getAgencyId(), AgencyContant.TONGLU_AGENCY) ? AgencyContant.TONGLU_AGENCY_NAME : AgencyContant.HAINAN_AGENCY_NAME;

        if (ObjectUtil.equals(recom.getRecomType(), MedicationRecom.RECOM_TYPE_CHINESE)) {
            //处方实例信息，协定方不保存药品信息
            PrescriptionInstanceInfoVO info = instanceRelationService.queryInstanceInfoByInstanceId(recom.getId());
            isXdf = ObjectUtil.isNotNull(info.getPrescriptionBusinessType()) && ObjectUtil.equals(info.getPrescriptionBusinessType(), PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue());
        }

        //诊断名称
        String diagnosisName = diagnosisByRecomId.stream().map(DrMedicationRecomDiagnosis::getName).collect(Collectors.joining("；"));

        //诊断列表
        List<DiagnosisRecomVO> diagnosisList = diagnosisByRecomId.stream().map(drMedicationRecomDiagnosis -> DiagnosisRecomVO.builder()
                .diagnosisName(drMedicationRecomDiagnosis.getName())
                .diagnosisId(drMedicationRecomDiagnosis.getDiagnosisId())
                .diagnosisType(drMedicationRecomDiagnosis.getDiagnosisType())
                .remark(drMedicationRecomDiagnosis.getRemark())
                .build()
        ).collect(Collectors.toList());


        //药品名称、处方信息 根据处方类型分别处理
        OnlineCaseDetailVO caseDetailVO = OnlineCaseDetailVO.builder()
                .agencyId(recom.getAgencyId())
                .doctorId(recomInfo.getDoctorId())
                .ucDoctorId(recomInfo.getUcDoctorId())
                .doctorName(recomInfo.getDoctorName())
                .department(recomInfo.getDepartmentName())
                .hospitalName(hospitalName)
                .patientId(recomInfo.getPatientId())
                .ucPatientId(recomInfo.getUcPatientId())
                .name(recomInfo.getPatientName())
                .gender(recomInfo.getPatientGender())
                .age(recomInfo.getPatientAge().toString())
                .ageUnit(recomInfo.getPatientAgeUnit())
                .diagnosisInfoList(diagnosisList)
                .diagnosisNames(diagnosisName)
                .mainComplaint(recom.getMainComplaint())
                .chineseMedicine(recom.getRecomType() == MedicationRecom.RECOM_TYPE_WESTERN ? 0 : 1)
                .prescriptionId(recom.getId())
                .prescriptionNumber(recom.getSerialNumber())
                .sessionId(recom.getSessionId())
                .instanceBusinessType(isXdf ? PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue() : 0)
                .prescriptionName(recom.getRecomName())
                .remark(recom.getRemark())
                .taboo(recom.getTaboo())
                .advice(recom.getAdvice())
                .instanceNum(recom.getPostsNum())
                .patientProfileId(recom.getPatientProfileId())
//                .prescriptionDrug(prescriptionDrug)
//                .chineseMedicineInfo()
//                .westernMedicineList()
                .build();
        //处方药品
        caseDetailVO.setPrescriptionDrug(isXdf ? StrUtil.EMPTY : detail.stream().map(MedicationRecomDetail::getName).collect(Collectors.joining(",")));
        if (recom.getRecomType() == MedicationRecom.RECOM_TYPE_WESTERN) {
            //西药处方信息
            List<OnlineCaseDetailVO.WesternMedicine> westernMedicineList = detail.stream().map(medicationRecomDetail -> OnlineCaseDetailVO.WesternMedicine.builder()
                    .medicationName(medicationRecomDetail.getName())
                    .quantity(medicationRecomDetail.getQuantity())
                    .usages(medicationRecomDetail.getUsages())
                    .dosageCycle(Objects.nonNull(medicationRecomDetail.getDosageCycle()) ? medicationRecomDetail.getDosageCycle().intValue() : null)
                    .dosageCycleUnit(Objects.nonNull(medicationRecomDetail.getDosageCycleUnit()) ? medicationRecomDetail.getDosageCycleUnit() : null)
                    .bakup(medicationRecomDetail.getBakup())
                    .price(medicationRecomDetail.getSalePrice())
                    .skuId(medicationRecomDetail.getSkuId())
                    .build()
            ).collect(Collectors.toList());
            caseDetailVO.setWesternMedicineList(westernMedicineList);
        } else {
            //中药处方信息

            //中药处方药材列表
            List<OnlineCaseDetailVO.ChineseMedicineDetail> chineseMedicineDetailList = isXdf ? Collections.emptyList() : detail.stream().map(medicationRecomDetail -> OnlineCaseDetailVO.ChineseMedicineDetail.builder()
                    .skuId(medicationRecomDetail.getSkuId())
                    .name(medicationRecomDetail.getName())
                    .gram(medicationRecomDetail.getQuantity())
                    .price(medicationRecomDetail.getSalePrice())
                    .build()).collect(Collectors.toList());

            //小结
            OnlineCaseDetailVO.Summation caseSummation = new OnlineCaseDetailVO.Summation();
            if (StrUtil.isNotEmpty(recom.getSummation())) {
                Summation summation = JSON.parseObject(recom.getSummation(), Summation.class);
                caseSummation = OnlineCaseDetailVO.Summation.builder()
                        .grams(summation.getGrams().toString())
                        .num(summation.getNum())
                        .prices(summation.getPrices().toString())
                        .build();
            }


            Usage usage = JSONObject.parseObject(recom.getUsageDosage(), Usage.class);
            //用法用量字符串拼接
            String usageDosage = usage.getMode() + usage.getUsageMethodRemark() + "，" + usage.getTakeMode() + "，" + usage.getTakeTime() + usage.getUsageTimeRemark();

            OnlineCaseDetailVO.ChineseMedicine.Usage caseUsage = OnlineCaseDetailVO.ChineseMedicine.Usage.builder().build();
            BeanUtil.copyProperties(usage, caseUsage);


            //中药处方信息
            OnlineCaseDetailVO.ChineseMedicine chineseMedicine = OnlineCaseDetailVO.ChineseMedicine.builder()
                    .dosageType(recom.getDosageType())
                    .medicineDetail(chineseMedicineDetailList)
                    .postsNum(recom.getPostsNum())
                    .usageDosage(usageDosage)
                    .usage(caseUsage)
                    .taboo(recom.getTaboo())
                    .advice(recom.getAdvice())
                    //TODO 中药处方优化新增字段
                    .pharmacyRemark("")
                    .advice(recom.getAdvice())
                    .summation(caseSummation)
                    .build();

            caseDetailVO.setChineseMedicineInfo(chineseMedicine);
        }
        //调用 EMR 生成病历信息
        LOGGER.info("发处方调用EMR，生成病历 caseDetailVO:{}", JSONObject.toJSONString(caseDetailVO));
        try {
            emrFeignClient.saveRelationCase(caseDetailVO);
        } catch (Exception e) {
            LOGGER.info("发处方调用EMR，生成病历 ERROR caseDetailVO:{}, errorMessage:{}", caseDetailVO, e.getMessage());
        }
        //完成患者建档工单
        recomUtil.handelWorkOrder(recom, WorkOrderConstant.WORK_ORDER_TYPE_REGISTER_BUILD);
    }


    /**
     * 升级了最新的ICD-10西医诊断之后，需要根据名称替换一下原有的诊断id..如果不能完全替换，则抛出错误
     *
     * @param diagnosisInfoList
     * @author liuqiuyi
     * @date 2023/5/18 20:32
     */
    @Override
    public void replaceWesternDiagnosisIdOrThrowError(List<DiagnosisRecomVO> diagnosisInfoList) {
        if (CollectionUtil.isEmpty(diagnosisInfoList)) {
            return;
        }
        // 原有的逻辑中，对象里面只传了诊断名称，没有id。。。
        Set<String> diagnosisNames = diagnosisInfoList.stream().map(DiagnosisRecomVO::getDiagnosisName).collect(Collectors.toSet());
        // 1.查询传入的诊断是否都是最新的 ICD-10,都是最新的不做处理
        Set<String> latestWesternDiagnosis = diagnosisManageService.queryLatestWesternDiagnosisByNames(diagnosisNames);
        // 2.比对一下，看是否能完全替换为最新的ICD-10
        Set<String> notIcd10DiagnosisNameList = diagnosisInfoList.stream()
                .filter(diagnosisRecomVO -> !latestWesternDiagnosis.contains(diagnosisRecomVO.getDiagnosisName()))
                .map(DiagnosisRecomVO::getDiagnosisName)
                .collect(Collectors.toSet());
        // 3.如果有不是ICD-10的诊断，且无法替换，报错
        if (CollectionUtil.isNotEmpty(notIcd10DiagnosisNameList)) {
            String errorMsg = String.join("；", notIcd10DiagnosisNameList) + " 与icd-10无法匹配成功，请重新选择";
            throw new BusinessException(ExceptionCodes.OLD_DIAGNOSIS_CODE, errorMsg);
        }
    }

    @Override
    public RecomResultVO saveWesternMedicineConfirmPush(PrescriptionInstancePushReq pushReq) throws BusinessException {
        log.info("saveWesternMedicineConfirmPush,param:{}", JSONUtil.toJsonStr(pushReq));
        long start = System.currentTimeMillis();
        Date now = DateUtil.getCurrentDate();
        Long recomId = pushReq.getRecomId();
        Long consultId = pushReq.getConsultId();
        Boolean force = pushReq.getForce();
        String preInstanceParentSn = pushReq.getPreInstanceParentSn();
        if (StrUtil.isNotEmpty(preInstanceParentSn)) {
            List<PrescriptionInstanceRelation> instanceRelations = instanceRelationService.listByParentSn(preInstanceParentSn);
            if (CollUtil.isEmpty(instanceRelations)) {
                log.error("处方实例关联不存在,param:{}", JSONUtil.toJsonStr(pushReq));
                throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_EXITS);
            }
            List<PrescriptionInstanceRelation> relations = instanceRelations.stream().filter(i -> ObjectUtil.equal(i.getInstanceType(), PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue())).collect(Collectors.toList());
            if (CollUtil.isEmpty(relations)) {
                //全中药走中药发送逻辑
                log.info("联合处方发送中药，param:{}", JSONUtil.toJsonStr(pushReq));
                ChineseMedicinePrescriptionVO confirmVO = new ChineseMedicinePrescriptionVO();
                confirmVO.setDoctorId(pushReq.getDoctorId());
                confirmVO.setRecomId(recomId);
                confirmVO.setConsultId(consultId);
                confirmVO.setForce(Boolean.FALSE);
                return chineseMedicinePrescriptionService.saveRecomConfirmIm(confirmVO);
            }
        }

        // 查询推荐数据
        MedicationRecom recom = medicationRecomDao.get(recomId);
        if (recom == null) {
            LOGGER.warn("[recom]推荐不存在recomId:{}", recomId);
            throw new BusinessException(ExceptionCodes.DOCTOR_RECOM_EXITS);
        }

        Long doctorId = recom.getDoctorId();
        consultId = Objects.nonNull(recom.getSessionId()) ? recom.getSessionId() : consultId;
        recom.setSessionId(consultId);

        // 如果是续方，需关联问诊id
        Integer recomSource = recom.getRecomSource();
        if (Objects.isNull(pushReq.getConsultId()) && Objects.isNull(recom.getSessionId()) && recomSource != null && (recomSource == 6 || recomSource == 7)) {
            // 发起免费问诊
            Long consultIdForXuFang = cureConsultFeignClient.getConsultIdForXuFangV2(recom.getUcDoctorId(), recom.getUcPatientId(), recom.getRecomSource(), recom.getPatientProfileId());
            log.info("getConsultId consultIdForXuFang:{}", consultIdForXuFang);
            recom.setSessionId(consultIdForXuFang);
            consultId = consultIdForXuFang;
            medicationRecomDao.update(recom);
        }
//        Assert.isTrue(Objects.nonNull(recom.getSessionId()) && recom.getSessionId() != 0, () -> new com.drstrong.health.common.exception.BusinessException("获取问诊信息失败"));
        try {
            log.info("医生续方成功 完成续方工单 recom:{}", recom);
            adAssistantFeignClient.completeWorkerOrderByRequireMedicationId(recom.getRequireId());
        } catch (Exception e) {
            log.error("医生续方成功 完成续方工单失败 recom:{} e:{}", recom, e.toString());
        }

        // 获取医生患者信息(手机)
        RecomUserInfoBO userInfo = remoter.getUserInfo(doctorId, recom.getPatientId());
        // 查询推荐药品详情列表
        List<MedicationRecomDetail> detail = medicationRecomDetailDao.findByRecommendId(recomId);
        // 查询推荐处方信息
        DrMedicationRecomInfo recomInfo = medicationRecomInfoDao.getRecomInfoByRecomId(recomId);
        // 获取诊断信息
        List<DrMedicationRecomDiagnosis> diagnosisByRecomId = medicationRecomDiagnosisDao.getRecomDiagnosisByRecomId(recomId);
        //所有子处方
        List<PrescriptionInstanceRelation> instanceRelations = instanceRelationService.queryOtherSonInstanceBySn(recom.getSerialNumber());
        //发送处方前校验是否发送电子病历
        try {
            recomUtil.sendRecord(recom, recomInfo, diagnosisByRecomId);
        } catch (Exception e) {
            LOGGER.warn("自动发送发送电子病历异常,recomId:{}", recomId, e);
        }

        //增加审核信息
        recomUtil.addRecomAudit(recom, recomInfo);

        LOGGER.info("[recom cost]推荐表信息查询 recomId:{}, cost:{}", recomId, System.currentTimeMillis() - start);

        start = System.currentTimeMillis();

        LOGGER.info("[recom cost]查询医生信息 recomId:{}, cost:{}", recomId, System.currentTimeMillis() - start);

        // 业务逻辑状态校验
        verifyRecomConfirmInfo(recomId, doctorId, recom.getPatientId(), recom.getForceRecom(), force, recomInfo, userInfo);
        recom.setForceRecom(MedicationRecom.FORCE_RECOM_STATUS_SEND);

        if (force) {
            // 不电子签名-需要签名医生-签名失败，强制推荐
            medicationRecomInfoDao.updateDoctorSignStatus(recom.getId(), DrMedicationRecomInfo.DOCTOR_SIGN_STATUS_UNDO, null);
            recom.setForceRecom(MedicationRecom.FORCE_RECOM_STATUS_FORCE_SEND);
        }
        //返回vo
        RecomResultVO recomRecordVO = new RecomResultVO();
        String messageId = StrUtil.EMPTY;

        // 处理推荐处方修改
//        handleRecommendModify(recom, detail);
        List<PrescriptionInstanceRelation> relations = Optional.ofNullable(instanceRelations)
                .orElse(Collections.emptyList()).stream()
                .filter(i -> PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue().equals(i.getInstanceType()))
                .collect(Collectors.toList());

        CrmRecomSettingVO settingVO = recomSettingFunc.getSetting();

        Boolean pdBinding = NumberUtil.isGreater(NumberUtil.toBigDecimal(recom.getUcPatientId()), BigDecimal.ZERO);

        // 处方过期时间设置
        int randomCheckTime = recommendConfigProperties.getRecomAuditTime();
        recom.setExpireAt(cn.hutool.core.date.DateUtil.offsetSecond(now, newIncomeModeProperties.getPrescriptionNewExpireTimeSecond() + randomCheckTime));

        //医患绑定关系
        if (NumberUtil.equals(relations.size(), 1) && NumberUtil.isGreater(NumberUtil.toBigDecimal(recom.getUcPatientId()), BigDecimal.ZERO)) {
            messageId = sendRecomImMessage(recom, detail, recomInfo, null, pushReq.getAutoRequire());
        }

        if (CrmRecomSettingVO.AUDIT_TYPE_AUTO.equals(settingVO.getAudit())) {
            if (relations.size() > 1) {
                //子处方
                syncPreInstanceAuditPassMsg(recom, recomInfo, diagnosisByRecomId, Boolean.TRUE, pdBinding, messageId, pushReq.getAutoRequire());
            } else {
                String msgId = messageId;
                //首个西药处方
                ThreadPoolUtil.schedule(() -> {
                    transactionUtil.transactWithoutResult(s -> {
                        try {
                            log.info("异步发送西药处方im消息:{}", recom);
                            syncPreInstanceAuditPassMsg(recom, recomInfo, diagnosisByRecomId, Boolean.FALSE, pdBinding, msgId, pushReq.getAutoRequire());
                        } catch (BusinessException e) {
                            log.error("处方异步审核通过业务异常,msg:{}", e.getMessage());
                        }
                    });
                }, randomCheckTime, TimeUnit.SECONDS);
            }
        }
        recomRecordVO.setMessageId(messageId);
        //一键续方的处方不开启会话
        if (recom.getRequireId() == null || recom.getRequireId() == 0L) {
            recom.setChangedAt(now);
            recom.setSessionId(Objects.isNull(consultId) ? 0L : consultId);
            medicationRecomDao.update(recom);
        } else {
            try {
                String parentSn = Optional.ofNullable(instanceRelations)
                        .map(i -> i.stream().findFirst().orElse(new PrescriptionInstanceRelation()))
                        .map(PrescriptionInstanceRelation::getParentSn)
                        .orElse(StrUtil.EMPTY);
                //更新求药申请状态为已续方
                medicationRequireService.handleRequireV2(recom.getRequireId(), MedicationRequire.APPLY_STATUS_REPEAT, pushReq.getAutoRequire(), parentSn);
            } catch (BusinessException e) {
                LOGGER.error("更新续方申请状态异常：msg={}", e.getMessage());
            }

            // 续方成功，关闭医生的续方待办
            backlogHandler.closePatientApplyXuFangBacklog(recom.getRequireId());
        }
        start = System.currentTimeMillis();
        // 重置推药提醒
        rePurchaseRemindReset(recom.getPatientId());
        LOGGER.info("[recom cost]重置购药提醒 recomId:{}, cost:{}", recomId, System.currentTimeMillis() - start);

        List<String> diagnosis = diagnosisByRecomId.stream().map(DrMedicationRecomDiagnosis::getName).collect(Collectors.toList());
        PatientIntelligentLabelUtil.putDiagnosis(doctorId, recom.getPatientId(), diagnosis);

        LOGGER.info("[微信续方数据]:{}", JSON.toJSONString(recomRecordVO));

        // 2.2.1 保存诊断历史记录
        historyDiagnosisService.saveDrHistoryDiagnosis(doctorId, recomInfo.getUcDoctorId()
                , diagnosisByRecomId, MedicationRecom.RECOM_TYPE_WESTERN, recom.getSerialNumber());

        recomUtil.saveTreatmentServiceFeeSettingLogAddRequest(recomId, consultId);
        if (CollUtil.isNotEmpty(pushReq.getRecomTemplateSnList())) {
            try {
                // 推荐方使用次数+1
                LambdaUpdateWrapper<CombinationPrescriptionEntity> wrapper = Wrappers.<CombinationPrescriptionEntity>lambdaUpdate()
                        .setSql("frequency = frequency + 1")
                        .in(CombinationPrescriptionEntity::getCombinationSn, pushReq.getRecomTemplateSnList());
                combinationPrescriptionService.update(wrapper);
            } catch (Exception e) {
                log.error("saveWesternMedicineConfirmPush 推荐方选用次数执行失败 ", e);
            }
        }
        // 更新预病历状态
        PendingProcessingAmrVO pendingProcessingAmrVO = updateAdvanceMedicalRecordState(instanceRelations.iterator().next());
        recomRecordVO.setPendingProcessingAmrVO(pendingProcessingAmrVO);
        return recomRecordVO;
    }


    @Override
    public MsgVO sendWesternPreInstanceImMsg(MedicationRecom recom, DrMedicationRecomInfo recomInfo, boolean pharmacistAudit, String msgId, Boolean isAutoRequire) {
        if (ObjectUtil.isNull(recom) || !PatientUtils.checkPatientIdExist(recom.getPatientId())) {
            return null;
        }
        CustomMessagePatientDoctorDTO messagePatientDoctorDTO = new CustomMessagePatientDoctorDTO();
        messagePatientDoctorDTO.setChatType(ChartTypeEnum.CHAT_GROUPS.getValue());
        messagePatientDoctorDTO.setFrom(String.valueOf(recom.getUcDoctorId()));
        messagePatientDoctorDTO.setFromType(UserTypeEnum.DOCTOR);
        messagePatientDoctorDTO.setPatientId(recom.getUcPatientId());
        messagePatientDoctorDTO.setDoctorId(recom.getUcDoctorId());
        PrescriptionInstanceMessage prescriptionInstanceMessage = new PrescriptionInstanceMessage();
        AmrRelationPrescription amrRelationPrescription = null;
        if (pharmacistAudit) {
            //审核中不需要消息体
            messagePatientDoctorDTO.setMsgType(MsgTypeEnum.PRESCRIPTION_INSTANCE_WAIT_AUDIT.getBusinessType());
        } else {
            //本次处方所有子实例关联关系，可能存在健康方
            List<PrescriptionInstanceRelation> childInstance = instanceRelationService.queryOtherSonInstanceBySn(recom.getSerialNumber());

            List<Long> instanceIds = childInstance.stream().filter(i -> ObjectUtil.notEqual(i.getInstanceType(), PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())).map(PrescriptionInstanceRelation::getInstanceId).collect(Collectors.toList());
            List<MedicationRecom> medicationRecoms = drMedicationRecomService.getMedicationRecomInfos(instanceIds);

            //一定会存在西药处方，中药有自己的发送逻辑
            MedicationRecom medicationRecom = medicationRecoms.iterator().next();
            Long ucDoctorId = medicationRecom.getUcDoctorId();
            Long ucPatientId = medicationRecom.getUcPatientId();
            prescriptionInstanceMessage.setUcPatientId(ucPatientId);
            prescriptionInstanceMessage.setUcDoctorId(ucDoctorId);
            prescriptionInstanceMessage.setParentInstanceSn(childInstance.get(0).getParentSn());
            prescriptionInstanceMessage.setInvalid(0);
            prescriptionInstanceMessage.setPatientName(recomInfo.getPatientName());
            prescriptionInstanceMessage.setPatientGender(recomInfo.getPatientGender());
            prescriptionInstanceMessage.setPatientAge(recomInfo.getPatientAge());
            prescriptionInstanceMessage.setPatientAgeUnit(recomInfo.getPatientAgeUnit());

            // 获取诊断信息（智能处方优化迭代，增加了诊断备注信息），多个实例联合处方诊断也是一样，取其中一个实例诊断就行
            List<DrMedicationRecomDiagnosis> recomDiagnosisList = medicationRecomDiagnosisDao.getRecomDiagnosisByRecomId(medicationRecom.getId());

            List<com.drstrong.health.common.vo.recom.DiagnosisVO> diagnosisInfoList = recomDiagnosisList.stream()
                    .map(d -> {
                        return com.drstrong.health.common.vo.recom.DiagnosisVO.builder()
                                .id(d.getDiagnosisId())
                                .name(d.getName())
                                .remark(d.getRemark())
                                .diagnosisType(d.getDiagnosisType()).build();
                    }).collect(Collectors.toList());

            prescriptionInstanceMessage.setChineseDiagnosis(diagnosisInfoList.stream()
                    .filter(d -> ObjectUtil.equal(d.getDiagnosisType(), DiagnosisConstant.CHINESE_DIAGNOSIS))
                    .collect(Collectors.toList()));

            prescriptionInstanceMessage.setWesternDiagnosis(diagnosisInfoList.stream()
                    .filter(d -> ObjectUtil.equal(d.getDiagnosisType(), DiagnosisConstant.DIAGNOSIS))
                    .collect(Collectors.toList()));

            List<PrescriptionInstanceMessage.PrescriptionInstanceSku> skuList = new ArrayList<>();
            List<PrescriptionInstanceMessage.PrescriptionInstanceSku> chineseSkuList = new ArrayList<>();

            List<PrescriptionInstanceRelation> xdfList = Optional.of(childInstance)
                    .orElse(Collections.emptyList()).stream()
                    .filter(ci -> ObjectUtil.equal(ci.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue()))
                    .collect(Collectors.toList());

            Map<Long, PrescriptionInstanceRelation> xdfMap = Optional.of(xdfList)
                    .orElse(Collections.emptyList()).stream()
                    .collect(toMap(PrescriptionInstanceRelation::getInstanceId, Function.identity()));

            //所有实例药品
            Map<Long, List<MedicationRecomDetail>> recomDetailMap = medicationRecomDetailDao.getRecomDetails(Sets.newHashSet(instanceIds));
            for (MedicationRecom mr : medicationRecoms) {
                PrescriptionInstanceRelation prescriptionInstanceRelation = xdfMap.get(mr.getId());
                if (ObjectUtil.isNotNull(prescriptionInstanceRelation)) {
                    //协定方实例不处理药品信息，返回药方名
                    continue;
                }
                List<MedicationRecomDetail> medicationRecomDetails = recomDetailMap.get(mr.getId());
                for (MedicationRecomDetail mrd : medicationRecomDetails) {
                    PrescriptionInstanceMessage.PrescriptionInstanceSku sku = PrescriptionInstanceMessage.PrescriptionInstanceSku.builder().skuId(mrd.getSkuId()).skuName(mrd.getName()).build();
                    if (ObjectUtil.equal(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue(), mr.getRecomType())) {
                        chineseSkuList.add(sku);
                    } else {
                        skuList.add(sku);
                    }
                }
            }
            prescriptionInstanceMessage.setSkuList(skuList);
            prescriptionInstanceMessage.setChineseMedicationItems(chineseSkuList);
            List<PrescriptionInstanceMessage.ChildPrescriptionInstanceInfo> childInfos = Lists.newArrayListWithCapacity(medicationRecoms.size());

            childInstance.forEach(r -> {
                PrescriptionInstanceMessage.ChildPrescriptionInstanceInfo childInfo = PrescriptionInstanceMessage.ChildPrescriptionInstanceInfo
                        .builder()
                        .recommendId(r.getInstanceId())
                        .recomType(r.getInstanceType())
                        .serialNumber(r.getInstanceSn())
                        .sourceType(r.getInstanceBusinessType())
                        .build();
                childInfos.add(childInfo);
            });

            prescriptionInstanceMessage.setChildPrescriptionInstanceInfos(childInfos);

            //实例如果是协定方只取名称，不返回中药sku
            if (CollUtil.isNotEmpty(xdfList)) {
                Map<Long, MedicationRecom> recomMap = Optional.of(medicationRecoms)
                        .orElse(Collections.emptyList()).stream().collect(toMap(MedicationRecom::getId, Function.identity()));

                // 使用 Stream API 来简化集合操作
                List<String> names = xdfList.stream()
                        .map(xdf -> recomMap.getOrDefault(xdf.getInstanceId(), new MedicationRecom()).getRecomName()).collect(Collectors.toList());
                prescriptionInstanceMessage.setPrescriptionNames(names);
            }

            //存在健康辅助方，增加健康辅助方药品信息
            List<PrescriptionInstanceRelation> healthPreInstances = childInstance.stream().filter(ci -> ObjectUtil.equal(ci.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue()))
                    .collect(Collectors.toList());
            if (CollUtil.isNotEmpty(healthPreInstances)) {
                Set<Long> productInstanceIds = healthPreInstances.stream().map(PrescriptionInstanceRelation::getInstanceId).collect(Collectors.toSet());
                List<PrescriptionInstanceMessage.PrescriptionInstanceSku> healthProducts = drHealthPrescriptionDetailDao.getHealthPrescriptionDetailList(productInstanceIds)
                        .stream()
                        .map(d -> PrescriptionInstanceMessage.PrescriptionInstanceSku.builder().skuId(d.getSkuId()).skuName(d.getSkuName()).build())
                        .collect(Collectors.toList());
                prescriptionInstanceMessage.setHealthProducts(healthProducts);
            }
            amrRelationPrescription = amrRelationPrescriptionService.getByInstanceSn(childInstance.get(0).getParentSn());
            if (ObjectUtil.isNotNull(amrRelationPrescription)) {
                prescriptionInstanceMessage.setAdvanceMedicalRecordId(amrRelationPrescription.getAdvanceMedicalRecordId());
                prescriptionInstanceMessage.setConfirmRevisitContent(advanceMedicalRecordProperties.getAdvanceMedicalRecordCardContent());
            } else {
                prescriptionInstanceMessage.setConfirmRevisitContent(advanceMedicalRecordProperties.getPrescriptionCardContent());
            }
            messagePatientDoctorDTO.setMsgType(MsgTypeEnum.PRESCRIPTION_INSTANCE.getBusinessType());
        }

        if (!pharmacistAudit) {
            // 西药处方审核通过 处理新增复诊预约卡片消息
            recomUtil.doSaveReserveInfoAndBuildPreInstanceMsg(recom, prescriptionInstanceMessage);

            // 发送mq处理处方开方埋点
            recomUtil.sendRecommendEventTrace(recom.getId());

            // 处理用药周期相关  @Since 2025-3-17 心身临观
            recomUtil.handleOnlineMedicationCyclePlan(recom);

            // 补充诊疗记录工单 自动完成条件：上传补充诊疗记录、开方
            LOGGER.info("补充诊疗记录工单 自动完成条件：上传补充诊疗记录、开方 recom={}", recom);
            recomUtil.handleSendSupplementMedicalRecordInvalidEventMqMsg(recom);

            //预病历不执行业务
            if (ObjectUtil.isNull(amrRelationPrescription)) {
                // 处理续方时核销预约单
                recomUtil.sendReserveCheckingMq(recom);

                // 处理续方时判断生成复诊核销工单
                recomUtil.effectiveScanCodeWorkOrderCheck(recom);
            }
        }
        //自动续方不发送卡片消息
        MsgVO msgVO = null;
        if (Objects.isNull(isAutoRequire) || !isAutoRequire){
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

            if (!pharmacistAudit && StrUtil.isNotEmpty(msgId) && StrUtil.isNotEmpty(groupId)) {
                //修改审核通过消息体
                recomUtil.updatePreAuditMsgByMsgId(msgId, groupId, prescriptionInstanceMessage);
            }
            if (!pharmacistAudit && prescriptionInstanceMessage.getReserveState() != null) {
                // 发送待患者确认系统消息： 当为待患者确认时才发送
                if (CureReserveConstant.RESERVE_STATE_PATIENT.equals(prescriptionInstanceMessage.getReserveState())) {
                    recomUtil.sendCustomMessagePatientToConfirm(recom);
                }
            }
        } else {
            // 生成患者待支付待办 + 3天失效MQ
            patientBacklogHandler.sendCreatePrescriptionUnpaidBacklogMq(prescriptionInstanceMessage.getUcPatientId(), prescriptionInstanceMessage.getUcDoctorId(), prescriptionInstanceMessage.getParentInstanceSn());
        }
        return msgVO;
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

    private HealthPrescriptionParam buildOnlyHealthPrescriptionParam(RecomParamVO vo) {
        HealthPrescriptionParam prescriptionParam = new HealthPrescriptionParam();
        prescriptionParam.setDoctorId(vo.getDoctorId());
        prescriptionParam.setPatientId(vo.getPatientId());
        prescriptionParam.setPatientName(vo.getPatientName());
        prescriptionParam.setPatientAge(vo.getPatientAge());
        prescriptionParam.setPatientAgeUnit(vo.getPatientAgeUnit());
        prescriptionParam.setPatientGender(vo.getPatientGender());
        prescriptionParam.setItems(vo.getHealthProducts());
        prescriptionParam.setSessionId(vo.getConsultId());
        prescriptionParam.setDrugFee(vo.getDrugFee());
        prescriptionParam.setServicePackageFee(vo.getServicePackageFee());
        prescriptionParam.setServicePackageCode(vo.getServicePackageCode());
        prescriptionParam.setRecommendCureParamVO(vo.getRecommendCureParamVO());

        prescriptionParam.setAdvanceMedicalRecordId(vo.getAdvanceMedicalRecordId());
        prescriptionParam.setPatientAccountExists(vo.getPatientAccountExists());
        prescriptionParam.setUcDoctorId(vo.getUcDoctorId());
        prescriptionParam.setAutoRequire(vo.getAutoRequire());
        return prescriptionParam;
    }

    private void batchSaveMedicationPolicy(RecomParamVO vo, MedicationRecom recom) {
        log.info("联合开方记录药品政策param:{}, recomId:{}", JSONUtil.toJsonStr(vo), recom.getId());
        List<RecomItemParamVO> voItems = vo.getItems();
        if (CollUtil.isEmpty(voItems)) {
            log.error("保存处方实例药品政策信息药品为空,recomId:{}", recom.getId());
            return;
        }

        List<PrescriptionInstanceMedicationPolicy> policyList = new ArrayList<>();
        Map<Long, Integer> recommendPreSkuCountMap = MapUtil.newHashMap(voItems.size());
        List<QueryAgencySkuRequest> skuRequests = Lists.newArrayListWithCapacity(voItems.size());
        Map<Long, String> packageInfo = new HashMap<>();

        //sku信息查询
        for (RecomItemParamVO item : voItems) {
            QueryAgencySkuRequest skuRequest = new QueryAgencySkuRequest();
            skuRequest.setSkuId(item.getSkuId());
            skuRequest.setAgencyId(Long.valueOf(recom.getAgencyId()));
            skuRequest.setRecommendType(PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue());
            skuRequests.add(skuRequest);
        }
        List<SkuBaseDetailInfoResponse> detailInfo = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(skuRequests);
        Map<Long, SkuBaseDetailInfoResponse> detailInfoMap = Stream.of(
                detailInfo.stream().collect(toMap(SkuBaseDetailInfoResponse::getSkuId, detail -> detail, (v1, v2) -> v1)),
                detailInfo.stream().collect(toMap(SkuBaseDetailInfoResponse::getOldSkuId, detail -> detail, (v1, v2) -> v1))
        ).flatMap(map -> map.entrySet().stream()).collect(toMap(Map.Entry::getKey, Map.Entry::getValue, (v1, v2) -> v1));

        //政策查询
        QuerySkuPolicyIdRequest request = new QuerySkuPolicyIdRequest();
        Set<String> codes = Stream.concat(
                Optional.ofNullable(vo.getRecommendPres()).orElse(Collections.emptyList())
                        .stream().map(UnionPrescriptionInfoDTO::getPrescriptionSn),
                Optional.ofNullable(vo.getWesternMedicines()).orElse(Collections.emptyList())
                        .stream().map(item -> {
                            if (StrUtil.isNotEmpty(item.getSkuPackageCode())) {
                                return item.getSkuPackageCode();
                            } else {
                                return detailInfoMap.get(item.getSkuId()).getSkuCode();
                            }
                        })
        ).collect(Collectors.toSet());

        request.setCodeList(codes);
        Map<String, Long> skuPolicyIdMap = mallServicePlus.getSkuPolicyId(request);
        Map<String, List<CommonPolicyInfoResponse>> policyInfoMap = recomUtil.getNewPolicyInfo(codes, recom.getUcDoctorId(), null);

        // 处理推荐处方的药品项
        if (CollUtil.isNotEmpty(vo.getRecommendPres())) {
            for (UnionPrescriptionInfoDTO recommendPre : vo.getRecommendPres()) {
                List<RecomItemParamVO> items = recommendPre.getItems();
                if (CollUtil.isEmpty(items)) {
                    continue;
                }
                for (RecomItemParamVO item : items) {
                    int quantity = item.getQuantity() * recommendPre.getNum();
                    recommendPreSkuCountMap.merge(item.getSkuId(), quantity, Integer::sum);
                    SkuBaseDetailInfoResponse sku = detailInfoMap.get(item.getSkuId());
                    policyList.add(createMedicationPolicy(recom, item, sku.getSkuCode(), quantity, NumberUtil.toBigDecimal(recommendPre.getNum()),
                            MedicationPolicyBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue(), recommendPre.getPrescriptionSn(),
                            skuPolicyIdMap.getOrDefault(recommendPre.getPrescriptionSn(), 0L), policyInfoMap.get(recommendPre.getPrescriptionSn())));
                }
            }
        }

        Map<String, PackageDetailResponse> packageDetailResponseMap = Maps.newHashMap();
        List<RecomItemParamVO> items = new ArrayList<>();
        Map<Long, RecomItemParamVO> westernMedicinesMap = new HashMap<>();

        // 处理其他药品项
        if (CollUtil.isNotEmpty(vo.getWesternMedicines())) {
            packageInfo = vo.getWesternMedicines().stream().filter(s -> StrUtil.isNotEmpty(s.getSkuPackageCode())).collect(toMap(RecomItemParamVO::getSkuId, RecomItemParamVO::getSkuPackageCode));
            items = vo.getWesternMedicines();
            westernMedicinesMap = vo.getWesternMedicines().stream().collect(toMap(RecomItemParamVO::getSkuId, item -> item, (k1, k2) -> k1));
        } else {
            items = vo.getItems();
        }

        if (CollectionUtil.isNotEmpty(packageInfo)) {
            packageDetailResponseMap.putAll(mallServicePlus.getPackageDetailInfoList(PackageDetailReq.builder().packageCodeList(packageInfo.values().stream().collect(Collectors.toList())).build()).stream().collect(toMap(PackageDetailResponse::getPackageCode, Function.identity())));
        }

        for (RecomItemParamVO item : items) {
            RecomItemParamVO recomItemParamVO = westernMedicinesMap.get(item.getSkuId());
            int remainingQuantity = 0;
            if (ObjectUtil.isNotNull(recomItemParamVO)) {
                remainingQuantity = recomItemParamVO.getQuantity();
            } else {
                int quantityUsed = recommendPreSkuCountMap.getOrDefault(item.getSkuId(), 0);
                remainingQuantity = item.getQuantity() - quantityUsed;
            }
            if (remainingQuantity <= 0) {
                log.info("开方不存在单药品,item:{}", JSONUtil.toJsonStr(item));
                continue;
            }
            SkuBaseDetailInfoResponse sku = detailInfoMap.get(item.getSkuId());
            PrescriptionInstanceMedicationPolicy medicationPolicy = null;
            String skuPackageCode = packageInfo.get(item.getSkuId());
            if (StrUtil.isNotEmpty(skuPackageCode)) {
                PackageDetailResponse packageDetailResponse = packageDetailResponseMap.get(skuPackageCode);
                if (Objects.nonNull(packageDetailResponse)) {
                    medicationPolicy = createMedicationPolicy(recom, item, sku.getSkuCode(), remainingQuantity, BigDecimal.valueOf(remainingQuantity).divide(BigDecimal.valueOf(packageDetailResponse.getPackageSkuInfo().getAmount()), 4, BigDecimal.ROUND_HALF_UP),
                            MedicationPolicyBusinessTypeEnum.PACKAGE.getValue(), skuPackageCode, skuPolicyIdMap.getOrDefault(skuPackageCode, 0L), policyInfoMap.get(skuPackageCode));
                }
            } else {
                medicationPolicy = createMedicationPolicy(recom, item, sku.getSkuCode(), remainingQuantity, NumberUtil.toBigDecimal(remainingQuantity),
                        MedicationPolicyBusinessTypeEnum.SINGLE_DRUG.getValue(), sku.getSkuCode(), skuPolicyIdMap.getOrDefault(sku.getSkuCode(), 0L), policyInfoMap.get(sku.getSkuCode()));
            }
            policyList.add(medicationPolicy);
        }
        medicationPolicyService.batchSaveMedicationPolicy(policyList);
        log.info("药品政策关联保存成功,param:{}", JSONUtil.toJsonStr(policyList));
    }

    private PrescriptionInstanceMedicationPolicy createMedicationPolicy(MedicationRecom recom, RecomItemParamVO item,
                                                                        String skuCode, int skuNum, BigDecimal quantity, int businessType, String businessCode, Long policyId, List<CommonPolicyInfoResponse> policyValueInfos) {
        PrescriptionInstanceMedicationPolicy medicationPolicy = new PrescriptionInstanceMedicationPolicy();
        medicationPolicy.setInstanceType(PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue());
        medicationPolicy.setInstanceId(recom.getId());
        medicationPolicy.setInstanceSn(recom.getSerialNumber());
        medicationPolicy.setSkuId(item.getSkuId());
        medicationPolicy.setSkuCode(skuCode);
        medicationPolicy.setSkuName(item.getProductName());
        medicationPolicy.setSkuNum(skuNum);
        medicationPolicy.setQuantity(ObjectUtil.equals(businessType, MedicationPolicyBusinessTypeEnum.SINGLE_DRUG.getValue()) ? BigDecimal.valueOf(skuNum) : quantity);
        medicationPolicy.setBusinessType(businessType);
        medicationPolicy.setBusinessCode(businessCode);
        PrescriptionInstanceMedicationPolicy.UsageDosageInfo usageDosageInfo = BeanUtil.copyProperties(item, PrescriptionInstanceMedicationPolicy.UsageDosageInfo.class);
        medicationPolicy.setUsageDosageInfo(usageDosageInfo);
        medicationPolicy.setPolicyId(policyId);

        // 设置新版政策valueInfo
        medicationPolicy.setPolicyValueInfo(recomUtil.getPolicyValueInfo(policyValueInfos));
        // 设置 PolicyExtendInfo
        medicationPolicy.setPolicyExtendInfo(recomUtil.getPolicyExtendInfo(recom.getDoctorId()));
        return medicationPolicy;
    }

    @Override
    public void relationMedicalRecord(MedicationRecom recom, List<DrMedicationRecomDiagnosis> diagnosis) {
        try {
            if (ObjectUtil.isNull(recom)) {
                log.error("保存病历处方实例不存在");
                return;
            }
            if (CollUtil.isEmpty(diagnosis)) {
                diagnosis = medicationRecomDiagnosisDao.getRecomDiagnosisByRecomId(recom.getId());
            }
            //所有子实例关联关系
            List<PrescriptionInstanceRelation> relationList = instanceRelationService.queryOtherSonInstanceBySn(recom.getSerialNumber());
            if (CollUtil.isNotEmpty(relationList)) {
                relationList = relationList.stream().filter(r -> ObjectUtil.notEqual(r.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())).collect(Collectors.toList());
            }

            Map<String, PrescriptionInstanceRelation> relationMap = relationList.stream().collect(toMap(PrescriptionInstanceRelation::getInstanceSn, r -> r, (v1, v2) -> v1));
            List<Long> recomIds = relationList.stream().map(PrescriptionInstanceRelation::getInstanceId).collect(Collectors.toList());

            //所有子实例
            List<MedicationRecom> medicationRecoms = drMedicationRecomService.getMedicationRecomInfos(recomIds);

            //所有子实例药品
            List<MedicationRecomDetail> recomDetails = drMedicationRecomDetailService.getSpuNamesByPresIdAndType(recomIds, PrescriptionConstant.PRES_ONLINE);
            Map<Long, List<MedicationRecomDetail>> recomDetailsMap = recomDetails.stream().collect(Collectors.groupingBy(MedicationRecomDetail::getRecommendId));
            DrMedicationRecomInfo recomInfo = medicationRecomInfoDao.getRecomInfoByRecomId(recom.getId());

            //互联网医院名称
            String hospitalName = Objects.equals(recom.getAgencyId(), AgencyContant.TONGLU_AGENCY) ? AgencyContant.TONGLU_AGENCY_NAME : AgencyContant.HAINAN_AGENCY_NAME;

            //诊断名称
            String diagnosisName = diagnosis.stream().map(DrMedicationRecomDiagnosis::getName).collect(Collectors.joining("；"));

            //诊断列表
            List<DiagnosisRecomVO> diagnosisList = new ArrayList<>(diagnosis.stream()
                    .filter(Objects::nonNull)
                    .collect(toMap(
                            drMedicationRecomDiagnosis -> {
                                Long diagnosisId = drMedicationRecomDiagnosis.getDiagnosisId() != null ? drMedicationRecomDiagnosis.getDiagnosisId() : 0L;
                                Integer diagnosisType = drMedicationRecomDiagnosis.getDiagnosisType() != null ? drMedicationRecomDiagnosis.getDiagnosisType() : 0;
                                return diagnosisId + StrUtil.C_UNDERLINE + diagnosisType;
                            },
                            drMedicationRecomDiagnosis -> DiagnosisRecomVO.builder()
                                    .diagnosisName(Optional.ofNullable(drMedicationRecomDiagnosis.getName()).orElse(StrUtil.EMPTY))
                                    .diagnosisId(drMedicationRecomDiagnosis.getDiagnosisId())
                                    .diagnosisType(drMedicationRecomDiagnosis.getDiagnosisType())
                                    .remark(Optional.ofNullable(drMedicationRecomDiagnosis.getRemark()).orElse(StrUtil.EMPTY))
                                    .build(), (existing, replacement) -> existing, LinkedHashMap::new)).values());

            //药品名称、处方信息 根据处方类型分别处理
            OnlineCaseDetailVO caseDetailVO = OnlineCaseDetailVO.builder()
                    .agencyId(recom.getAgencyId()).doctorId(recomInfo.getDoctorId())
                    .ucDoctorId(recomInfo.getUcDoctorId()).doctorName(recomInfo.getDoctorName())
                    .department(recomInfo.getDepartmentName()).hospitalName(hospitalName)
                    .patientId(recomInfo.getPatientId()).ucPatientId(recomInfo.getUcPatientId())
                    .name(recomInfo.getPatientName()).gender(recomInfo.getPatientGender())
                    .age(recomInfo.getPatientAge().toString()).ageUnit(recomInfo.getPatientAgeUnit())
                    .diagnosisInfoList(diagnosisList).diagnosisNames(diagnosisName)
                    .mainComplaint(recom.getMainComplaint()).chineseMedicine(recom.getRecomType() == MedicationRecom.RECOM_TYPE_WESTERN ? 0 : 1)
                    .prescriptionId(recom.getId()).prescriptionNumber(recom.getSerialNumber())
                    .sessionId(recom.getSessionId()).instanceBusinessType(PrescriptionBusinessTypeEnum.ORDINARY.getValue())
                    .prescriptionName(recom.getRecomName()).remark(recom.getRemark()).taboo(recom.getTaboo())
                    .advice(recom.getAdvice()).instanceNum(recom.getPostsNum()).unionPreParentSn(relationList.stream().findFirst().get().getParentSn())
                    .patientProfileId(recom.getPatientProfileId())
                    .build();

            String prescriptionDrug = StrUtil.EMPTY;
            List<OnlineCaseDetailVO.WesternMedicine> westernMedicineList = new ArrayList<>();
            List<OnlineCaseDetailVO.ChineseMedicine> protocolPrescriptionInfos = new ArrayList<>();

            for (MedicationRecom medicationRecom : medicationRecoms) {
                List<MedicationRecomDetail> medicationRecomDetails = recomDetailsMap.get(medicationRecom.getId());
                PrescriptionInstanceRelation instanceRelation = relationMap.get(medicationRecom.getSerialNumber());
                if (ObjectUtil.notEqual(instanceRelation.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
                    for (MedicationRecomDetail medicationRecomDetail : medicationRecomDetails) {
                        prescriptionDrug = StrUtil.isEmpty(prescriptionDrug) ? medicationRecomDetail.getName() : prescriptionDrug + StrUtil.COMMA + medicationRecomDetail.getName();
                    }
                } else {
                    prescriptionDrug = StrUtil.isEmpty(prescriptionDrug) ? medicationRecom.getRecomName() : prescriptionDrug + StrUtil.COMMA + medicationRecom.getRecomName();
                }
                if (medicationRecom.getRecomType() == MedicationRecom.RECOM_TYPE_WESTERN) {
                    //西药处方信息
                    westernMedicineList.addAll(medicationRecomDetails.stream().map(medicationRecomDetail -> OnlineCaseDetailVO.WesternMedicine.builder()
                            .medicationName(medicationRecomDetail.getName()).quantity(medicationRecomDetail.getQuantity())
                            .usages(medicationRecomDetail.getUsages())
                            .dosageCycle(Objects.nonNull(medicationRecomDetail.getDosageCycle()) ? medicationRecomDetail.getDosageCycle().intValue() : null)
                            .dosageCycleUnit(Objects.nonNull(medicationRecomDetail.getDosageCycleUnit()) ? medicationRecomDetail.getDosageCycleUnit() : null)
                            .bakup(medicationRecomDetail.getBakup()).price(medicationRecomDetail.getSalePrice())
                            .skuId(medicationRecomDetail.getSkuId()).build()
                    ).collect(Collectors.toList()));
                } else if (ObjectUtil.equal(instanceRelation.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
                    //小结
                    OnlineCaseDetailVO.Summation caseSummation = new OnlineCaseDetailVO.Summation();
                    if (StrUtil.isNotEmpty(medicationRecom.getSummation())) {
                        Summation summation = JSON.parseObject(medicationRecom.getSummation(), Summation.class);
                        caseSummation = OnlineCaseDetailVO.Summation.builder()
                                .grams(summation.getGrams().toString()).num(summation.getNum())
                                .prices(summation.getPrices().toString()).build();
                    }

                    Usage usage = JSONObject.parseObject(medicationRecom.getUsageDosage(), Usage.class);
                    //用法用量字符串拼接
                    String usageDosage = usage.getMode() + usage.getUsageMethodRemark() + (StrUtil.isNotEmpty(usage.getTakeMode()) ? "，" + usage.getTakeMode() : "") + "，" + usage.getTakeTime() + usage.getUsageTimeRemark();
                    OnlineCaseDetailVO.ChineseMedicine.Usage caseUsage = OnlineCaseDetailVO.ChineseMedicine.Usage.builder().build();
                    BeanUtil.copyProperties(usage, caseUsage);

                    //中药处方信息
                    OnlineCaseDetailVO.ChineseMedicine chineseMedicine = OnlineCaseDetailVO.ChineseMedicine.builder()
                            .prescriptionName(medicationRecom.getRecomName()).prescriptionSn(instanceRelation.getPrescriptionSn())
                            .recommendId(medicationRecom.getId()).serialNumber(medicationRecom.getSerialNumber())
                            .dosageType(medicationRecom.getDosageType())
                            .medicineDetail(null).postsNum(medicationRecom.getPostsNum())
                            .usageDosage(usageDosage).usage(caseUsage)
                            .taboo(medicationRecom.getTaboo()).advice(medicationRecom.getAdvice())
                            .pharmacyRemark(medicationRecom.getPharmacyRemark()).advice(medicationRecom.getAdvice())
                            .summation(caseSummation).build();
                    protocolPrescriptionInfos.add(chineseMedicine);
                } else if (medicationRecom.getRecomType() == MedicationRecom.RECOM_TYPE_CHINESE) {
                    List<OnlineCaseDetailVO.ChineseMedicineDetail> chineseMedicineDetailList = medicationRecomDetails.stream().map(medicationRecomDetail -> OnlineCaseDetailVO.ChineseMedicineDetail.builder()
                            .skuId(medicationRecomDetail.getSkuId())
                            .name(medicationRecomDetail.getName())
                            .gram(medicationRecomDetail.getQuantity())
                            .price(medicationRecomDetail.getSalePrice())
                            .build()).collect(Collectors.toList());
                    //小结
                    OnlineCaseDetailVO.Summation caseSummation = new OnlineCaseDetailVO.Summation();
                    if (StrUtil.isNotEmpty(medicationRecom.getSummation())) {
                        Summation summation = JSON.parseObject(medicationRecom.getSummation(), Summation.class);
                        caseSummation = OnlineCaseDetailVO.Summation.builder()
                                .grams(summation.getGrams().toString()).num(summation.getNum())
                                .prices(summation.getPrices().toString()).build();
                    }

                    Usage usage = JSONObject.parseObject(medicationRecom.getUsageDosage(), Usage.class);
                    //用法用量字符串拼接
                    String usageDosage = usage.getMode() + "，" + usage.getTakeMode() + "，" + usage.getTakeTime();
                    OnlineCaseDetailVO.ChineseMedicine.Usage caseUsage = OnlineCaseDetailVO.ChineseMedicine.Usage.builder().build();
                    BeanUtil.copyProperties(usage, caseUsage);

                    //中药处方信息
                    OnlineCaseDetailVO.ChineseMedicine chineseMedicine = OnlineCaseDetailVO.ChineseMedicine.builder()
                            .dosageType(medicationRecom.getDosageType()).medicineDetail(chineseMedicineDetailList)
                            .postsNum(medicationRecom.getPostsNum()).usageDosage(usageDosage)
                            .usage(caseUsage).taboo(medicationRecom.getTaboo())
                            .advice(medicationRecom.getAdvice()).advice(medicationRecom.getAdvice())
                            .pharmacyRemark(medicationRecom.getPharmacyRemark())
                            .summation(caseSummation).build();
                    caseDetailVO.setChineseMedicineInfo(chineseMedicine);
                }
            }
            //处方药品
            caseDetailVO.setPrescriptionDrug(prescriptionDrug);
            //西药信息
            caseDetailVO.setWesternMedicineList(westernMedicineList);
            //协定方信息
            caseDetailVO.setProtocolPrescriptionInfos(protocolPrescriptionInfos);

            List<OnlineCaseDetailVO.ChildPrescriptionInstanceInfo> childPrescriptionInstanceInfos = Lists.newArrayListWithCapacity(medicationRecoms.size());

            for (MedicationRecom medicationRecom : medicationRecoms) {
                PrescriptionInstanceRelation prescriptionInstanceRelation = relationMap.get(medicationRecom.getSerialNumber());
                OnlineCaseDetailVO.ChildPrescriptionInstanceInfo build = OnlineCaseDetailVO.ChildPrescriptionInstanceInfo
                        .builder()
                        .recomType(medicationRecom.getRecomType())
                        .recommendId(medicationRecom.getId())
                        .serialNumber(medicationRecom.getSerialNumber())
                        .sourceType(prescriptionInstanceRelation.getInstanceBusinessType())
                        .build();
                childPrescriptionInstanceInfos.add(build);
            }
            //处方子实例信息
            caseDetailVO.setPrescriptionInstanceInfos(childPrescriptionInstanceInfos);

            //调用 EMR 生成病历信息
            log.info("发处方调用EMR，生成病历 caseDetailVO:{}", JSONObject.toJSONString(caseDetailVO));
            emrFeignClient.saveRelationCase(caseDetailVO);
        } catch (Exception e) {
            log.error("发处方调用EMR，生成病历ERROR", e);
        }
        //完成患者建档工单
        recomUtil.handelWorkOrder(recom, WorkOrderConstant.WORK_ORDER_TYPE_REGISTER_BUILD);
    }

    private boolean saveHealthPrescription(RecomParamVO vo, RecomEsignDTO recomEsignDTO) {
        List<RecomItemParamVO> items = vo.getItems();
        List<UnionPrescriptionInfoDTO> agreementPres = vo.getAgreementPres();
        List<UnionPrescriptionInfoDTO> recommendPres = vo.getRecommendPres();
        List<SkuInfo> healthProducts = vo.getHealthProducts();
        //仅存在健康用品，走健康用品发送逻辑
        if (CollUtil.isEmpty(items) && CollUtil.isEmpty(agreementPres) && CollUtil.isEmpty(recommendPres) && CollUtil.isNotEmpty(healthProducts)) {
            HealthPrescriptionParam healthPrescriptionParam = buildOnlyHealthPrescriptionParam(vo);
            List<HealthPrescriptionResultVO> vos = healthPrescriptionService.saveByMall(healthPrescriptionParam);
            recomEsignDTO.setHealthPrescriptions(vos);

            //完成待办
            HealthPrescriptionResultVO healthPrescriptionResultVO = vos.stream().findFirst().orElse(new HealthPrescriptionResultVO());
            PrescriptionInstanceRelation prescriptionInstanceRelation = instanceRelationService.queryByInstanceSn(healthPrescriptionResultVO.getParentSn());
            updateAdvanceMedicalRecordState(prescriptionInstanceRelation);
            //修改预病历关联治疗方案状态
            recomUtil.updateAmrRelationPreSendState(healthPrescriptionResultVO.getSerialNumber(), healthPrescriptionResultVO.getPatientId());
            return Boolean.TRUE;
        }
        return Boolean.FALSE;
    }

    private String sendOtherPreInstanceAuditMsgNew(MedicationRecom recom, DrMedicationRecomInfo recomInfo, Boolean isAutoRequire) throws BusinessException {
        PrescriptionInstanceRelation instanceRelation = instanceRelationService.queryByInstanceSn(recom.getSerialNumber());
        String parentSn = instanceRelation.getParentSn();
        // Redis查询执行中医和健康辅助方的逻辑
        if (StrUtil.isEmpty(parentSn)) {
            log.error("处方实例父编号为空, instanceId:{}", recom.getId());
            return StrUtil.EMPTY;
        }

        String key = RedisKeyGenerator.genPrescriptionSkuPriceCalculationKey(parentSn);
        if (Boolean.FALSE.equals(redisTemplate.hasKey(key))) {
            RedisUtils.set(key, parentSn, 6 * 60 * 60);
        }

        String recomPrescriptionParamKey = RedisKeyGenerator.genCombinationPrescriptionRecomPrescriptionParam(parentSn);
        String agreementParamKey = RedisKeyGenerator.genCombinationPrescriptionAgreementParam(parentSn);
        String healthProductParamKey = RedisKeyGenerator.genCombinationPrescriptionHealthProductParam(parentSn);
        String healthProductParam = null;

        try {
            if (RedisUtils.existsKey(recomPrescriptionParamKey)) {
                List<String> westernParamStrs = RedisUtil.listOps().lrange(recomPrescriptionParamKey, 0, -1);
                RedisUtils.delete(recomPrescriptionParamKey);
                for (String westernParamStr : westernParamStrs) {
                    RecomParamVO recomParamVO = JSONUtil.toBean(westernParamStr, RecomParamVO.class);
                    RecomEsignDTO recomEsignDTO = new RecomEsignDTO();
                    log.info("西药拆方保存处方参数,recomParamVO:{}", JSONUtil.toJsonStr(recomParamVO));
                    RecomVO recomVO = recomCreaterService.saveRecom(instanceRelation.getDoctorId(), recomParamVO, recomEsignDTO, recom.getUcDoctorId());
                    log.info("西药拆方保存处方返回参数,recomVO:{}", JSONUtil.toJsonStr(recomVO));
                    recomEsignDTO.setAuthorizeSign(PropertyValueConstants.YES_AUTHORIZATION_SIGN);
                    TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronizationAdapter() {
                        @Override
                        public void afterCommit() {
                            recomCreaterService.eSignLink(recomEsignDTO);
                        }
                    });
                }
            }
            if (RedisUtils.existsKey(agreementParamKey)) {
                List<String> chineseParamStrs = RedisUtil.listOps().lrange(agreementParamKey, 0, -1);
                if (CollUtil.isNotEmpty(chineseParamStrs)) {
                    RedisUtils.delete(agreementParamKey);
                    for (String chineseParamStr : chineseParamStrs) {
                        log.info("保存发送处方实例关联协定方,parentSn:{}, instanceId:{}", parentSn, recom.getId());
                        ChineseMedicinePrescriptionAddVO addVO = JSONUtil.toBean(chineseParamStr, ChineseMedicinePrescriptionAddVO.class);
                        addVO.setAutoRequire(isAutoRequire);
                        chineseMedicinePrescriptionService.saveProtocolPrescription(addVO);
                    }
                }
            }
            if (RedisUtils.existsKey(healthProductParamKey)) {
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

    private void verifyMedicineFee(RecomParamVO vo, Long ucUserId) throws BusinessException {
        BigDecimal drugFee = vo.getDrugFee();
        // 20250618 预病历版本号兼容逻辑 （医生端接口给BD端用）
        if (ObjectUtil.notEqual(AccountTypeEnum.ASSISTANT.getValue(), vo.getCurrentRoleId())) {
            if (StrUtil.isNotEmpty(vo.getUnpackPrescriptionParenSn())) {
                return;
            }
        }
        TreatmentPlanPriceRequest request = TreatmentPlanPriceRequest.builder()
                .ucPatientId(vo.getUcPatientId())
                .ucDoctorId(vo.getUcDoctorId())
                .medicationInfos(PrescriptionCalUtil.constructMedicationInfos(vo))
                .build();
        TreatmentPlanPriceResponse response = instanceServicePolicyService.queryTreatmentPlanPrice(request);
        BigDecimal actualDrugFee = response.getDrugFee();
        if (ObjectUtil.isNull(drugFee) || NumberUtil.isLessOrEqual(drugFee, BigDecimal.ZERO)) {
            drugFee = actualDrugFee;
        }
        BigDecimal policyFee = response.getPolicyFee();
        if (!NumberUtil.equals(drugFee, actualDrugFee)) {
            log.error("开方价格校验异常,入参新药费:{},计算新药费:{}", drugFee, actualDrugFee);
            throw new BusinessException(BusinessExceptionEnum.PRESCRIPTION_PRICE_CHANGE.getCode(),
                    BusinessExceptionEnum.PRESCRIPTION_PRICE_CHANGE.getValue());
        }

        ServicePackageDetailVO matchServicePackageDetail = mallServicePlus.matchServicePackage(mallServicePlus.getDoctorAgencyId(ucUserId), policyFee);
        log.info("药品价格校验匹配服务包,response:{}", JSONUtil.toJsonStr(matchServicePackageDetail));
        String matchServicePackageCode = Optional.ofNullable(matchServicePackageDetail).map(ServicePackageDetailVO::getServicePackageCode).orElse(StrUtil.EMPTY);
        if (ObjectUtil.isNull(matchServicePackageDetail) || ObjectUtil.equals(matchServicePackageDetail.getUseState(), UseStateEnum.OUT_OF_SERVICE.getCode())) {
            log.warn("开方匹配服务包不存在,matchServicePackageCode:{}", matchServicePackageCode);
            throw new BusinessException(BusinessExceptionEnum.PRESCRIPTION_PRICE_CHANGE.getCode(),
                    BusinessExceptionEnum.PRESCRIPTION_PRICE_CHANGE.getValue());
        }
        vo.setServicePackageCode(matchServicePackageCode);
        vo.setServicePackageFee(matchServicePackageDetail.getPrice());
    }

    private void checkAdvanceMedicalRecord(RecomParamVO recomParamVO, RecomEsignDTO recomEsignDTO) {
        // 参数校验
        if (ObjectUtil.isNull(recomParamVO) || ObjectUtil.isNull(recomParamVO.getAdvanceMedicalRecordId()) || StrUtil.isNotEmpty(recomParamVO.getUnpackPrescriptionParenSn())) {
            return;
        }
        // 根据预病历ID查询预病历记录
        Long advanceMedicalRecordId = recomParamVO.getAdvanceMedicalRecordId();
        AdvanceMedicalRecord advanceMedicalRecord = advanceMedicalRecordService.getById(advanceMedicalRecordId);
        if (ObjectUtil.isNotEmpty(advanceMedicalRecord)) {
            recomParamVO.setAdvanceMedicalRecordType(advanceMedicalRecord.getMedicalRecordType());
            // 为文件签署进行类型的区分
            recomEsignDTO.setAdvanceMedicalRecordId(advanceMedicalRecordId);
            recomEsignDTO.setAdvanceMedicalRecordType(advanceMedicalRecord.getMedicalRecordType());
        }
        if (ObjectUtil.isNull(advanceMedicalRecord)) {
            log.error("预病历信息不存在 advanceMedicalRecordId:{}", advanceMedicalRecordId);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "预病历不存在");
        }
        if (ObjectUtil.notEqual(advanceMedicalRecord.getRecordState(), AdvanceMedicalRecordStateEnum.TO_BE_CONFIRMED.getValue())) {
            log.error("预病历已处理 advanceMedicalRecordId:{}", advanceMedicalRecordId);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "预病历已处理");
        }
        // 处理各个类型不同的逻辑
        if (ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.WESTERN_MEDICINE.getValue(), advanceMedicalRecord.getMedicalRecordType())) {
            // 西药处理逻辑
            RecomParamVO recomParamVOTemp = JSONUtil.toBean(advanceMedicalRecord.getPrescriptionParam(), RecomParamVO.class);
            recomParamVOTemp.setNewRevisitRemindInfo(recomParamVO.getRevisitRemindInfo());
            advanceMedicalRecord.setPrescriptionParam(JSONUtil.toJsonStr(recomParamVOTemp));
            advanceMedicalRecordService.updateById(advanceMedicalRecord);
            // 处理预病历其他业务
            dealAdvanceMedicalRecord(recomParamVO, advanceMedicalRecord);
        } else if (ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.CHINESE_MEDICINE.getValue(), advanceMedicalRecord.getMedicalRecordType())) {
            // 中药处理逻辑
            ChineseMedicinePrescriptionAddVO cmpVOTemp = JSONUtil.toBean(advanceMedicalRecord.getPrescriptionParam(), ChineseMedicinePrescriptionAddVO.class);
            cmpVOTemp.setNewRevisitRemindInfo(recomParamVO.getRevisitRemindInfo());
            advanceMedicalRecord.setPrescriptionParam(JSONUtil.toJsonStr(cmpVOTemp));
            advanceMedicalRecordService.updateById(advanceMedicalRecord);
            // 处理预病历其他业务
            dealAdvanceMedicalRecord(recomParamVO, advanceMedicalRecord);
        } else if (ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.MEDICATION_RECOMMENDATION.getValue(), advanceMedicalRecord.getMedicalRecordType())) {
            // 用药建议相关逻辑
            recomParamVO.setPatientAccountExists(Boolean.FALSE);
            // 初始化一些默认值(用药建议没有患者名称，年龄，性别)
            recomParamVO.setPatientName("");
            recomParamVO.setPatientAge(0);
            recomParamVO.setPatientGender(PatientBO.GENDER_UNKNOWN);
        } else if (ObjectUtil.equals(AdvanceMedicalRecordTypeEnum.SCALE_CENTER_ADVANCE_MEDICAL_RECORD.getValue(), advanceMedicalRecord.getMedicalRecordType())) {
            // 量表测评预病历相关处理逻辑
            recomParamVO.setPatientAccountExists(Boolean.TRUE);
            // 赋值医生修改后最新的复诊信息
            RecomParamVO recomParamVOTemp = JSONUtil.toBean(advanceMedicalRecord.getPrescriptionParam(), RecomParamVO.class);
            recomParamVOTemp.setNewRevisitRemindInfo(recomParamVO.getRevisitRemindInfo());
            advanceMedicalRecord.setPrescriptionParam(JSONUtil.toJsonStr(recomParamVOTemp));
            advanceMedicalRecordService.updateById(advanceMedicalRecord);
            // 赋值一些默认值（ucPatientId，问诊ID）
            recomParamVO.setUcPatientId(recomParamVOTemp.getUcPatientId());
            Long consultId = cureConsultFeignClient.getConsultIdForXuFangV2(recomParamVO.getUcDoctorId(), recomParamVO.getUcPatientId(), ConsultSourceEnum.ADVANCE_MEDICAL_RECORD.getValue(), recomParamVO.getPatientProfileId());
            recomParamVO.setConsultId(consultId);
            log.info("医生处理量表测评预病历发起免费问诊id:{}", consultId);
        }
    }

    /**
     * 处理预病历其他业务
     */
    private void dealAdvanceMedicalRecord(RecomParamVO recomParamVO, AdvanceMedicalRecord advanceMedicalRecord) {
        Long accompanyPatientsRecordId = advanceMedicalRecord.getAccompanyPatientsRecordId();
        BdAccompanyQueryRes bdAccompanyQueryRes = assistantFeignPlus.queryBdAccompanyByIdV2(accompanyPatientsRecordId);
        if (ObjectUtil.isNull(bdAccompanyQueryRes)) {
            log.error("陪诊信息不存在,accompanyPatientsRecordId:{}", accompanyPatientsRecordId);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "陪诊信息不存在");
        }

        Long patientUcUserId = bdAccompanyQueryRes.getPatientUcUserId();
        if (ObjectUtil.isNotNull(bdAccompanyQueryRes.getPatientUcUserId()) && !NumberUtil.equals(bdAccompanyQueryRes.getPatientUcUserId(), 0)) {
            PatientVO patientVO = patientFacadePlus.selectByUcUserId(bdAccompanyQueryRes.getPatientUcUserId());
            if (ObjectUtil.isNotNull(patientVO)) {
                recomParamVO.setPatientAccountExists(Boolean.TRUE);
                recomParamVO.setUcPatientId(patientVO.getUcUserId());
                recomParamVO.setPatientId(patientVO.getId());
                PatientPersonalDoctorDTO patientPersonalDoctorDTO = ucUserFacadePlus.selectDoctorPatientBinding(patientVO.getUcUserId(), recomParamVO.getUcDoctorId());
                if (ObjectUtil.isNull(patientPersonalDoctorDTO) || ObjectUtil.notEqual(patientPersonalDoctorDTO.getRelationFlag(), 0)) {
                    BindDoctorRequest bindDoctorRequest = new BindDoctorRequest();
                    bindDoctorRequest.setUcDoctorId(recomParamVO.getUcDoctorId());
                    bindDoctorRequest.setUcPatientId(patientVO.getUcUserId());
                    bindDoctorRequest.setBindSource(UcUserSourceEnum.ADVANCE_MEDICAL_RECORD_SOURCE.getValue());
                    //创建医患绑定关系、三方群(返回医患群聊ID)
                    String groupId = patientFacadePlus.bindDoctorWithSource(bindDoctorRequest);
                    log.info("预病例处理医患绑定,groupId:{}", groupId);
                    //首次绑定医患同步备注信息
                    syncRemarkInfoFromRecom(bdAccompanyQueryRes, patientVO);
                }

                // 处理就诊人
                if (recomParamVO.getPatientProfileId() == null || recomParamVO.getPatientProfileId() <= 0) {
                    Long patientProfileId = recomUtil.getPatientProfileId(recomParamVO.getUcDoctorId(), recomParamVO.getPatientId(), recomParamVO.getUcPatientId());
                    recomParamVO.setPatientProfileId(patientProfileId);
                }
                Long consultId = cureConsultFeignClient.getConsultIdForXuFangV2(recomParamVO.getUcDoctorId(), patientVO.getUcUserId(), ConsultSourceEnum.ADVANCE_MEDICAL_RECORD.getValue(), recomParamVO.getPatientProfileId());
                recomParamVO.setConsultId(consultId);
                log.info("医生处理预病历发起免费问诊id:{}", consultId);
            }
        } else {
            recomParamVO.setPatientAccountExists(Boolean.FALSE);
        }
    }

    private void syncRemarkInfoFromRecom(BdAccompanyQueryRes bdAccompanyQueryRes, PatientVO patientVO) {
        List<BdAccompanyExtInfoVO> bdAccompanyExtInfoVOList = bdAccompanyQueryRes.getBdAccompanyExtInfoVOList();
        if (CollUtil.isNotEmpty(bdAccompanyExtInfoVOList)) {
            List<BdAccompanyExtInfoVO> accompanyExtInfoVOList = bdAccompanyExtInfoVOList.stream()
                    .filter(x -> x.getExtInfoType().equals(BdAccompanyExtInfoTypeEnum.SYNERGY_REMARK.getType()))
                    .peek(x -> {
                        BdUserRemarkUpdateRequest synergyRemark = x.getSynergyRemark();
                        synergyRemark.setBeRemarkUserId(patientVO.getUcUserId());
                        synergyRemark.setBeRemarkId(patientVO.getId());
                        x.setSynergyRemark(synergyRemark);
                    }).collect(Collectors.toList());
            ucUserFacadePlus.syncRemarkFromRecom(accompanyExtInfoVOList);
        }
    }

    private PendingProcessingAmrVO updateAdvanceMedicalRecordState(PrescriptionInstanceRelation prescriptionInstanceRelation) {
        log.info("修改预病历发送状态,instanceSn:{}, parentSn:{}", prescriptionInstanceRelation.getInstanceSn(), prescriptionInstanceRelation.getParentSn());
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
        PendingProcessingAmrVO armVo = null;
        try {
            armVo = advanceMedicalRecordService.updateAdvanceMedicalRecordStateById(amrRelationPrescription.getAdvanceMedicalRecordId(), AdvanceMedicalRecordStateEnum.CONFIRMED.getValue());
        } catch (Exception e) {
            log.error("发送处方更新预病历状态异常", e);
        } finally {
            if (Boolean.TRUE.equals(redisTemplate.hasKey(lockKey))) {
                redisTemplate.delete(lockKey);
            }
        }
        return armVo;
    }


    private void saveAmrRelationPrescription(RecomParamVO vo, String parentSn) {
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

    private void savePrescriptionParamCache(String parentSn, RecomParamVO recomParamVO) {
        log.info("保存西药联合处方开方参数,parentSn{}", parentSn);
        if (Boolean.TRUE.equals(redisTemplate.hasKey(parentSn))) {
            log.warn("已存在开方参数,parentSn:{}", redisTemplate.opsForValue().get(parentSn));
            return;
        }
        SavePrescriptionParamCacheBO prescriptionParamCacheBO = SavePrescriptionParamCacheBO.builder().recomParamVO(recomParamVO)
                .recommendType(PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue()).build();
        redisTemplate.opsForValue().set(String.format(com.naiterui.ehp.bs.recommend.constant.PrescriptionConstant.PRESCRIPTION_PARAM_AUDIT_CACHE_KEY, parentSn), JsonUtils.toJSONString(prescriptionParamCacheBO), 3, TimeUnit.DAYS);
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
}