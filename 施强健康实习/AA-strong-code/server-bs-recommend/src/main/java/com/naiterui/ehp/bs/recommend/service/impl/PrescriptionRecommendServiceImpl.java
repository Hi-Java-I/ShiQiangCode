package com.naiterui.ehp.bs.recommend.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.constant.PrescriptionConstant;
import com.drstrong.health.common.constant.PrescriptionRecommendConstant;
import com.drstrong.health.common.dto.prescription.PrescriptionRecomUsageBO;
import com.drstrong.health.common.dto.recommend.PrescriptionEffectivenessDTO;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.model.PageRequestDTO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.mq.im.UpdateRecommendInfoMsg;
import com.drstrong.health.common.mq.workOrder.business.PrescriptionRecomDeniedCompleteMqMsg;
import com.drstrong.health.common.request.QueryrPrescriptionListReq;
import com.drstrong.health.common.request.prescription.PrescriptionBusinessRelationRequest;
import com.drstrong.health.common.request.prescription.PrescriptionDiagnosesRequest;
import com.drstrong.health.common.request.prescription.QueryPrescriptionRequest;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.EffectiveRateVO;
import com.drstrong.health.common.vo.prescription.*;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.drstrong.health.common.vo.recom.QueryEffectiveRecommendVO;
import com.drstrong.health.common.vo.team.DoctorTeamRecommendResponse;
import com.drstrong.health.common.vo.team.DoctorTeamSkuInfoResponse;
import com.drstrong.health.common.web.RequestContextHolderUtil;
import com.drstrong.health.message.mq.enums.NoticeTypeEnum;
import com.drstrong.health.message.mq.request.NoticePushMqRequest;
import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import com.drstrong.health.order.model.dto.OrderInfoDTO;
import com.drstrong.health.order.model.old.prescription.MallPrescriptionDTO;
import com.drstrong.health.order.model.request.recommend.RecommendStateRequest;
import com.drstrong.health.product.model.dto.product.MedicineDetailInfoVO;
import com.drstrong.health.product.model.dto.product.PackageDetailVO;
import com.drstrong.health.product.model.enums.DelFlagEnum;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.product.model.request.product.MedicineDetailReq;
import com.drstrong.health.product.model.request.product.PmsStoreSkuDiagnosisQueryRequest;
import com.drstrong.health.product.model.request.product.RecommendSkuInfo;
import com.drstrong.health.product.model.request.product.RecommendSkuRequest;
import com.drstrong.health.product.model.request.sku.SaveOrUpdatePrescriptionRecommendPolicyRequest;
import com.drstrong.health.product.model.response.product.PmsStoreSkuDiagnosisResponse;
import com.drstrong.health.product.model.response.product.ProductSkuInfoVO;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.incentive.IncentiveManageRemoteApi;
import com.drstrong.health.product.remote.api.product.ProductBussinessRemoteApi;
import com.drstrong.health.third.party.enums.LetaoBusinessCodeEnum;
import com.drstrong.health.third.party.model.letao.request.MessageSendBatchRequest;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.BusinessUserIdDTO;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.drstrong.health.user.vo.UcUserIdVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.b2c.ProductSkuBO;
import com.naiterui.ehp.bp.bo.b2c.RecommendSkuBO;
import com.naiterui.ehp.bp.bo.b2c.mall.SkuLabelInfoVO;
import com.naiterui.ehp.bp.bo.recommend.PrescriptionSimpleInstanceBO;
import com.naiterui.ehp.bp.bo.recommend.chinese.MedicineDetailBO;
import com.naiterui.ehp.bp.bo.recommend.param.ListRecommendByParamDTO;
import com.naiterui.ehp.bp.constants.*;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bp.domain.PrescriptionsStatistic;
import com.naiterui.ehp.bp.domain.activity.ActivityRecordBaseInfoVO;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.utils.AssertUtils;
import com.naiterui.ehp.bp.utils.biz.VersionUtil;
import com.naiterui.ehp.bs.recommend.bean.*;
import com.naiterui.ehp.bs.recommend.bean.mongo.AssistDrugRemind;
import com.naiterui.ehp.bs.recommend.bean.prescription.*;
import com.naiterui.ehp.bs.recommend.bo.MatchRecommendSkuBO;
import com.naiterui.ehp.bs.recommend.bo.PatientBO;
import com.naiterui.ehp.bs.recommend.bo.RecordHospitalBO;
import com.naiterui.ehp.bs.recommend.config.HealthMallConfig;
import com.naiterui.ehp.bs.recommend.config.MqTopicConfig;
import com.naiterui.ehp.bs.recommend.config.RecommendCommonConfig;
import com.naiterui.ehp.bs.recommend.constant.DiagnosisConstant;
import com.naiterui.ehp.bs.recommend.controller.request.ImportPrescriptionRequest;
import com.naiterui.ehp.bs.recommend.dao.*;
import com.naiterui.ehp.bs.recommend.dto.ChineseMedicationDTO;
import com.naiterui.ehp.bs.recommend.dto.DoctorUseNumDTO;
import com.naiterui.ehp.bs.recommend.dto.prescription.*;
import com.naiterui.ehp.bs.recommend.enums.RecommendBuyMedicineStatusEnum;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.handler.MqMessageHandler;
import com.naiterui.ehp.bs.recommend.handler.PrescriptionRecommendHandler;
import com.naiterui.ehp.bs.recommend.mall.MallOrderRemoteServicePlus;
import com.naiterui.ehp.bs.recommend.mall.MallServicePlus;
import com.naiterui.ehp.bs.recommend.mapper.*;
import com.naiterui.ehp.bs.recommend.mapper.prescription.PrescriptionInstanceRelationMapper;
import com.naiterui.ehp.bs.recommend.mapper.prescription.PrescriptionMapper;
import com.naiterui.ehp.bs.recommend.remote.IB2cFeignClient;
import com.naiterui.ehp.bs.recommend.remote.ICmsFeignClient;
import com.naiterui.ehp.bs.recommend.remote.IDoctorFeignClient;
import com.naiterui.ehp.bs.recommend.remote.IPatientFeignClient;
import com.naiterui.ehp.bs.recommend.remote.plus.*;
import com.naiterui.ehp.bs.recommend.repository.mongo.IAssistDrugRemindRepository;
import com.naiterui.ehp.bs.recommend.service.*;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionService;
import com.naiterui.ehp.bs.recommend.service.prescription.*;
import com.naiterui.ehp.bs.recommend.util.*;
import com.naiterui.ehp.bs.recommend.vo.*;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Summation;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Usage;
import com.naiterui.ehp.bs.recommend.vo.chinese.res.ChineseDiagnosisVO;
import com.naiterui.ehp.bs.recommend.vo.dto.PrescriptionRecomDTO;
import com.naiterui.ehp.bs.recommend.vo.dto.RecordHospitalDTO;
import com.naiterui.ehp.bs.recommend.vo.mall.MallPrescriptionDetailVO;
import com.naiterui.ehp.bs.recommend.vo.mall.MallPrescriptionVO;
import com.naiterui.ehp.bs.recommend.vo.prescription.DrPrescriptionRecommendVO;
import com.naiterui.ehp.bs.recommend.vo.prescription.PrescriptionItemVO;
import com.naiterui.ehp.bs.recommend.vo.recom.MedicineDetail;
import com.naiterui.ehp.bs.recommend.vo.recom.Sku;
import com.naiterui.ehp.bs.recommend.vo.recom.SkuAmountVO;
import com.naiterui.ehp.bs.recommend.vo.recom.req.MedicationRecommendDTO;
import com.naiterui.ehp.bs.recommend.vo.recom.req.PrescriptionRecommendPageQueryVO;
import com.naiterui.ehp.bs.recommend.vo.recom.req.PrescriptionRecommendSumQueryVO;
import com.naiterui.ehp.bs.recommend.vo.recom.res.PrescriptionVO;
import com.naiterui.ehp.bs.recommend.vo.recom.res.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.stream.Collectors.groupingBy;

@Slf4j
@Service
public class PrescriptionRecommendServiceImpl extends ServiceImpl<PrescriptionRecommendMapper, PrescriptionRecomEntity> implements IPrescriptionRecommendService {

    @Autowired
    private PrescriptionRecommendMapper prescriptionRecommendMapper;
    @Autowired
    private IPatientFeignClient patientFeignClient;
    @Autowired
    private IB2cFeignClient b2cFeignClient;
    @Autowired
    private IMedicationRecomDiagnosisDao medicationRecomDiagnosisDao;
    @Autowired
    private IMedicationRecomDetailDao medicationRecomDetailDao;
    @Autowired
    private IDrCommonPrescriptionDao drCommonPrescriptionDao;
    @Autowired
    private IChineseCustomPrescriptionDao chineseCustomPrescriptionDao;
    @Autowired
    private PatientMapper patientMapper;
    @Autowired
    private UcUserFacade ucUserFacade;
    @Autowired
    private IDoctorFeignClient doctorFeignClient;

    @Resource
    private PmsStoreSkuDiagnosisRemoteApiPlus pmsStoreSkuDiagnosisRemoteApiPlus;

    @Autowired
    private IPrescriptionsStatisticService prescriptionsStatisticService;

    @Autowired
    private ProductBussinessRemoteApi productBussinessRemoteApi;

    @Autowired
    private IPrescriptionRecomDiagnosisService prescriptionRecomDiagnosisService;

    @Autowired
    private IChineseDiagnosisDao chineseDiagnosisDao;

    @Value("${strong.storage.config.domain}")
    private String domain;

    @Autowired
    private IActivityTemplateService activityTemplateService;

    @Autowired
    private IAssistDrugRemindRepository assistDrugRemindRepository;

    @Autowired
    private MedicationRecomMapper medicationRecomMapper;

    @Autowired
    private IDrMedicationRecomOfflineService medicationRecomOfflineService;

    @Autowired
    private MedicationRecomDetailMapper medicationRecomDetailMapper;

    @Autowired
    private CmsRecordAgencyImpl cmsRecordAgency;

    @Autowired
    private MallServicePlus mallServicePlus;

    @Autowired
    private MallOrderRemoteServicePlus mallOrderRemoteServicePlus;

    @Autowired
    private IActivityRecordService activityRecordService;

    @Resource
    IDrDiagnosisService drDiagnosisService;

    @Autowired
    private DrMedicationRecomMapper drMedicationRecomMapper;
    @Resource
    private ICmsFeignClient cmsFeignClient;

    @Resource
    private  IDrMedicationRecomDetailService drMedicationRecomDetailService;

    @Resource
    private PatientFacadePlus patientFacadePlus;

    private final int GET_BY_IDS_MALL_LIMIT = 200;

    @Resource
    private IPrescriptionService prescriptionService;

    @Resource
    private IChinesePrescriptionInfoService chinesePrescriptionInfoService;

    @Value(value = "${bs.recommend.suggestWestern.switchFlag}")
    private Integer switchFlag;

    @Resource
    private PrescriptionInstanceRelationMapper prescriptionInstanceRelationMapper;

    @Resource
    private ImportPrescriptionManage importPrescriptionManage;

    @Resource
    private IPrescriptionInstanceRelationService prescriptionInstanceRelationService;

    @Resource
    private HealthMallConfig healthMallConfig;

    @Resource
    private CmsRecordAgencyImpl cmsRecordAgencyImpl;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    @Resource
    private PrescriptionRecommendHandler prescriptionRecommendHandler;

    @Resource
    private IPrescriptionRecomDetailService prescriptionRecomDetailService;

    @Resource
    private IPrescriptionBusinessRelationService prescriptionBusinessRelationService;

    @Autowired
    private IPrescriptionRecomAuditService prescriptionRecomAuditService;

    @Resource
    private LeTaoRemoteApiPlus leTaoRemoteApiPlus;

    @Resource
    private LeTaoUserFacadePlus leTaoUserFacadePlus;

    @Resource
    private UcUserFacadePlus ucUserFacadePlus;

    @Resource
    private PrescriptionMapper prescriptionMapper;

    @Resource
    private MqMessageHandler mqMessageHandler;

    @Resource
    IncentiveManageRemoteApi incentiveManageRemoteApi;

    @Resource
    private IDrHealthPrescriptionDetailDao drHealthPrescriptionDetailDao;

    @Resource
    private IPrescriptionInstanceServicePolicyService prescriptionInstanceServicePolicyService;

    @Resource
    private AdsHuihuiEffectResultStatService adsHuihuiEffectResultStatService;

    @Autowired
    private IPrescriptionInstanceMedicationPolicyService prescriptionInstanceMedicationPolicyService;

    @Autowired
    private RecomUtil recomUtil;

    @Autowired
    private HealthPrescriptionMapper healthPrescriptionMapper;

    @Resource
    private MqTopicConfig mqTopicConfig;

    @Resource
    private RecommendCommonConfig recommendCommonConfig;

    @Value("${bs.recommend.rocketmq.topic.work-order-event-topic}")
    private String workOrderEventTopic;

    @Value("${bs.recommend.rocketmq.tag.tagId_prescription_recom_denied_complete}")
    private String tagIdPrescriptionRecomDeniedComplete;

    @Value("${doctor.xidDingFang.version:4.0.0}")
    private String doctorXdfVersion;

    @Value("${check.version:4.1.0}")
    private String checkVersion;
    @Autowired
    private RecommendedMedicineServiceImpl recommendedMedicineServiceImpl;

    @Value("#{'${recommended.diagnosis.special.list:}'.split(',')}")
    private List<String> recommendedDiagnosisSpecialList;

    @Value("#{'${recommended.syndrome.special.list:}'.split(',')}")
    private List<String> recommendedSyndromeSpecialList;

    @Value("${effective.rate.version:4.7.5}")
    private String effectiveRateVersion;

    @Autowired
    private IPatientFeignClientPlus patientFeignClientPlus;

    @Override
    public PrescriptionRecommendSumVO westernSumList(PrescriptionRecommendSumQueryVO queryVO) {
        PrescriptionRecommendSumVO prescriptionRecommendSumVO = new PrescriptionRecommendSumVO();
        Long patientId = queryVO.getPatientId();
        Long doctorId = queryVO.getDoctorId();
        List<Diagnosis> diagnoses = queryVO.getDiagnoses();
        List<Long> diagnosisIdList = null;
        if (CollectionUtils.isNotEmpty(diagnoses)) {
            diagnosisIdList = diagnoses.stream().map(Diagnosis::getId).collect(Collectors.toList());
        }
        PatientBO patient = patientFeignClientPlus.getBaseInfo(patientId);
        Integer agencyId = patient.getAgencyId();
        List<Integer> agencyIdList = new ArrayList<>();
        agencyIdList.add(AgencyContant.ALL_AGENCY);
        agencyIdList.add(agencyId);
        //处方推荐列表
        List<RecommendPrescriptionVO> recommendPrescriptions = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(diagnosisIdList)) {
            // 领导要求改成按金额排序，所以改成内存中计算金额在排序
            recommendPrescriptions = prescriptionRecommendMapper.getPrescriptionRecomIdNoPageList(diagnosisIdList, agencyIdList,
                    ChineseConstant.WESTERN, diagnosisIdList.size());
            if (CollectionUtils.isNotEmpty(recommendPrescriptions)) {
                generateRecommentPrescriptions(recommendPrescriptions, getDoctorAgencyId(doctorId), 0, 10, Boolean.TRUE);
            }
        }
        prescriptionRecommendSumVO.setRecommendPrescriptions(recommendPrescriptions);
        //历史处方列表
        List<MedicationRecom> historyRecoms = prescriptionRecommendMapper.getHistoryRecomByDoctorIdAndPatientId(ChineseConstant.WESTERN, doctorId, patientId, 0, 10);
        List<HistoryPrescriptionVO> historyPrescriptions = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(historyRecoms)) {
            generateHistoryPrescriptions(historyRecoms, historyPrescriptions);
        }
        prescriptionRecommendSumVO.setHistoryPrescriptions(historyPrescriptions);
        //常用处方列表
        List<CommonPrescriptionVO> commonPrescriptionList;
        if (CollectionUtils.isEmpty(diagnosisIdList)) {
            commonPrescriptionList = prescriptionRecommendMapper.getCommonPrescriptionByDoctorId(doctorId, 0, 10, null);
        } else {
            commonPrescriptionList = prescriptionRecommendMapper.getCommonPrescriptionIdList(
                    diagnosisIdList, doctorId, 0, 10, diagnosisIdList.size(), null);
        }
        if (CollectionUtils.isNotEmpty(commonPrescriptionList)) {
            generateCommonPrescriptionList(commonPrescriptionList, doctorId);
        }
        prescriptionRecommendSumVO.setCommonPrescriptions(commonPrescriptionList);
        return prescriptionRecommendSumVO;
    }

    @Override
    public void fillEffectivenessForRecommendPrescriptionVO(List<RecommendPrescriptionVO> recommendPrescriptions){
        if (CollectionUtils.isEmpty(recommendPrescriptions)){
            return;
        }
        // 优先根据 prescriptionSn 匹配
        Set<String> prescriptionSnList = recommendPrescriptions.stream().map(RecommendPrescriptionVO::getPrescriptionSn).collect(Collectors.toSet());
        if (CollectionUtil.isNotEmpty(prescriptionSnList)) {
            List<PrescriptionEffectivenessDTO> prescriptionEffectivenessDTOS = cmsFeignClient.getPrescriptionEffectivenessRateByPrescriptionSn(prescriptionSnList);
            Map<String, PrescriptionEffectivenessDTO> prescriptionEffectivenessDTOMap = Optional.ofNullable(prescriptionEffectivenessDTOS).orElse(Collections.emptyList())
                    .stream().collect(Collectors.toMap(PrescriptionEffectivenessDTO::getPrescriptionSn, dto -> dto, (v1, v2) -> v1));
            for (RecommendPrescriptionVO recommendPrescriptionVO : recommendPrescriptions) {
                PrescriptionEffectivenessDTO dto = prescriptionEffectivenessDTOMap.get(recommendPrescriptionVO.getPrescriptionSn());
                if (Objects.isNull(dto)) {
                    recommendPrescriptionVO.setEffectiveRate("");
                    recommendPrescriptionVO.setEffectiveRateFlag(false);
                } else {
                    recommendPrescriptionVO.setEffectiveRate(dto.getEffectiveRate());
                    recommendPrescriptionVO.setEffectiveRateFlag(dto.isEffectiveRateFlag());
                }
            }
        } else {
            // 不推荐使用id查询，会出现冲突的问题，这里只是为了兼容老的
            Set<Long> idSet = recommendPrescriptions.stream().map(RecommendPrescriptionVO::getId).collect(Collectors.toSet());
            List<PrescriptionEffectivenessDTO>  prescriptionEffectivenessDTOS = cmsFeignClient.selectPrescriptionEffectivenessDTORateByPrescriptionRecomId(idSet);
            Map<Long,PrescriptionEffectivenessDTO> prescriptionEffectivenessDTOMap = Optional.ofNullable(prescriptionEffectivenessDTOS).orElse(Collections.emptyList()).stream()
                    .collect(Collectors.toMap(PrescriptionEffectivenessDTO::getPrescriptionRecomId, dto -> dto, (v1, v2) -> v1));
            for (RecommendPrescriptionVO recommendPrescriptionVO : recommendPrescriptions){
                PrescriptionEffectivenessDTO dto = prescriptionEffectivenessDTOMap.get(recommendPrescriptionVO.getId());
                if (Objects.isNull(dto)){
                    recommendPrescriptionVO.setEffectiveRate("");
                    recommendPrescriptionVO.setEffectiveRateFlag(false);
                } else {
                    recommendPrescriptionVO.setEffectiveRate(dto.getEffectiveRate());
                    recommendPrescriptionVO.setEffectiveRateFlag(dto.isEffectiveRateFlag());
                }
            }
        }
    }

    public void fillEffectivenessForPrescriptionVO(List<PrescriptionVO> recommendPrescriptions){
        if (CollectionUtils.isEmpty(recommendPrescriptions)){
            return;
        }
        Set<Long> idSet = recommendPrescriptions.stream().map(PrescriptionVO::getId).collect(Collectors.toSet());
        List<PrescriptionEffectivenessDTO>  prescriptionEffectivenessDTOS = cmsFeignClient.selectPrescriptionEffectivenessDTORateByPrescriptionRecomId(idSet);
        Map<Long,PrescriptionEffectivenessDTO> prescriptionEffectivenessDTOMap = Optional.ofNullable(prescriptionEffectivenessDTOS).orElse(Collections.emptyList()).stream()
                .collect(Collectors.toMap(PrescriptionEffectivenessDTO::getPrescriptionRecomId,i->i));
        for (PrescriptionVO recommendPrescriptionVO : recommendPrescriptions){
            PrescriptionEffectivenessDTO dto = prescriptionEffectivenessDTOMap.get(recommendPrescriptionVO.getId());
            if (Objects.isNull(dto)){
                recommendPrescriptionVO.setEffectiveRate("");
                recommendPrescriptionVO.setEffectiveRateFlag(false);
            }
            recommendPrescriptionVO.setEffectiveRate(dto.getEffectiveRate());
            recommendPrescriptionVO.setEffectiveRateFlag(dto.isEffectiveRateFlag());
        }
    }


    @Override
    public PrescriptionRecommendSumVO westernSumListPatientMerge(PrescriptionRecommendSumQueryVO queryVO) throws BusinessException {
        PrescriptionRecommendSumVO prescriptionRecommendSumVO = new PrescriptionRecommendSumVO();
        Long patientId = queryVO.getPatientId();
        Long doctorId = queryVO.getDoctorId();

        log.info("根据patientId:{}获取用户中心id", patientId);
        UcUserIdVO data = ucUserFacade.businessId2ucId(BusinessUserIdDTO.builder().patientId(patientId).build()).getData();
        Long ucPatientId = data.getUcPatientId();
        if (Objects.isNull(ucPatientId)){
            log.info("获取ucPatientId为空，patientId：{}", patientId);
            throw new BusinessException(ExceptionCodes.PATIENT_ERROR);
        }
        List<Diagnosis> diagnoses = queryVO.getDiagnoses();
        if (CollUtil.isNotEmpty(diagnoses)) {
            diagnoses = Collections.singletonList(queryVO.getDiagnoses().get(0));
        }
        List<Long> diagnosisIdList = null;
        if (CollectionUtils.isNotEmpty(diagnoses)) {
            // 升级了最新的icd10诊断，由于之前是按照id查询，现在需要按照新老版本的id查询一起进行查询
            Set<String> allDiagnosesList = diagnoses.stream().map(Diagnosis::getName).collect(Collectors.toSet());
            if (CollectionUtils.isNotEmpty(allDiagnosesList)) {
                List<DrStandardDiagnosis> standardDiagnosisList = drDiagnosisService.queryAllByName(allDiagnosesList);
                diagnosisIdList = standardDiagnosisList.stream().map(DrStandardDiagnosis::getId).collect(Collectors.toList());
            }
        }
        // 获取医生互联网医院id
        Integer agencyId = getDoctorAgencyId(doctorId);
        List<Integer> agencyIdList = new ArrayList<>();
        agencyIdList.add(AgencyContant.ALL_AGENCY);
        agencyIdList.add(agencyId);
        //处方推荐列表
        List<RecommendPrescriptionVO> recommendPrescriptions = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(diagnosisIdList)) {
            // 领导要求改成按金额排序，所以改成内存中计算金额在排序
            recommendPrescriptions = prescriptionRecommendMapper.getPrescriptionRecomIdNoPageList(diagnosisIdList, agencyIdList,
                    ChineseConstant.WESTERN, diagnosisIdList.size());
            if (CollectionUtils.isNotEmpty(recommendPrescriptions)) {
                generateRecommentPrescriptions(recommendPrescriptions, agencyId, 0, 10, Boolean.TRUE);
            }
        }
        prescriptionRecommendSumVO.setRecommendPrescriptions(recommendPrescriptions);
        //历史处方列表
        List<MedicationRecom> historyRecoms = prescriptionRecommendMapper.getHistoryRecomByDoctorIdAndUcPatientId(ChineseConstant.WESTERN, doctorId, ucPatientId, 0, 10);
        List<HistoryPrescriptionVO> historyPrescriptions = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(historyRecoms)) {
            generateHistoryPrescriptions(historyRecoms, historyPrescriptions);
        }
        prescriptionRecommendSumVO.setHistoryPrescriptions(historyPrescriptions);
        //常用处方列表
        List<CommonPrescriptionVO> commonPrescriptionList;
        if (CollectionUtils.isEmpty(diagnosisIdList)) {
            commonPrescriptionList = prescriptionRecommendMapper.getCommonPrescriptionByDoctorId(doctorId, 0, 10, null);
        } else {
            commonPrescriptionList = prescriptionRecommendMapper.getCommonPrescriptionIdList(
                    diagnosisIdList, doctorId, 0, 10, diagnosisIdList.size(), null);
        }
        if (CollectionUtils.isNotEmpty(commonPrescriptionList)) {
            generateCommonPrescriptionList(commonPrescriptionList, doctorId);
        }
        prescriptionRecommendSumVO.setCommonPrescriptions(commonPrescriptionList);
        this.fillEffectivenessForRecommendPrescriptionVO(prescriptionRecommendSumVO.getRecommendPrescriptions());
        return prescriptionRecommendSumVO;
    }

    private Integer getDoctorAgencyId(Long doctorId) {
        RecordHospitalBO recordHospital = doctorFeignClient.getRecordHospitalByDoctor(doctorId);
        return Optional.ofNullable(recordHospital)
                .map(RecordHospitalBO::getId)
                .map(Long::intValue)
                .orElse(AgencyContant.TONGLU_AGENCY);
    }

    @Override
    public ChinesePrescriptionSumVO chineseSumList(PrescriptionRecommendSumQueryVO queryVO) {
        ChinesePrescriptionSumVO sumVO = new ChinesePrescriptionSumVO();
        Long patientId = queryVO.getPatientId();
        Long doctorId = queryVO.getDoctorId();
        List<Diagnosis> diagnoses = queryVO.getDiagnoses();
        List<Long> diagnosisIdList = null;
        if (CollectionUtils.isNotEmpty(diagnoses)) {
            diagnosisIdList = diagnoses.stream().map(Diagnosis::getId).collect(Collectors.toList());
        }
        //处方推荐列表
        List<ChinesePrescriptionVO> recommendPrescriptions = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(diagnosisIdList)) {
            recommendPrescriptions = prescriptionRecommendMapper.getChinesePrescriptionRecomIdList(diagnosisIdList,
                    0, 10, ChineseConstant.CHINESE, diagnosisIdList.size(),null);
            if (CollectionUtils.isNotEmpty(recommendPrescriptions)) {
                generateChineseRecommendPrescriptions(recommendPrescriptions);
            }
        }
        sumVO.setRecommendPrescriptions(recommendPrescriptions);
        //历史处方列表
        List<MedicationRecom> historyRecoms = prescriptionRecommendMapper.getHistoryRecomByDoctorIdAndPatientId(ChineseConstant.CHINESE, doctorId, patientId, 0, 10);
        List<ChineseHistoryPrescriptionVO> historyPrescriptions = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(historyRecoms)) {
            generateChineseHistoryRecoms(historyRecoms, historyPrescriptions);
        }
        sumVO.setHistoryPrescriptions(historyPrescriptions);
        //常用方处方列表
        List<ChinesePrescriptionVO> commonPrescriptionList;
        if (CollectionUtils.isNotEmpty(diagnosisIdList)) {
            commonPrescriptionList = prescriptionRecommendMapper
                    .getChineseCommonPrescriptionIdList(diagnosisIdList, doctorId, 0, 10, diagnosisIdList.size(), null);
        } else {
            commonPrescriptionList = prescriptionRecommendMapper
                    .getChineseCommonPrescriptionIdListWithoutDiagnosisIdList(doctorId, 0, 10, null);
        }
        if (CollectionUtils.isNotEmpty(commonPrescriptionList)) {
            generateChineseCommonPrescriptionList(commonPrescriptionList);
        }
        sumVO.setCommonPrescriptions(commonPrescriptionList);
        return sumVO;
    }

    @Override
    public ChinesePrescriptionSumVO chineseSumListPatientMerge(PrescriptionRecommendSumQueryVO queryVO) throws BusinessException {
        ChinesePrescriptionSumVO sumVO = new ChinesePrescriptionSumVO();
        Long patientId = queryVO.getPatientId();
        Long doctorId = queryVO.getDoctorId();

        log.info("根据patientId:{}获取用户中心id", patientId);
        UcUserIdVO data = ucUserFacade.businessId2ucId(BusinessUserIdDTO.builder().patientId(patientId).build()).getData();
        Long ucPatientId = data.getUcPatientId();
        if (Objects.isNull(ucPatientId)){
            log.info("获取ucPatientId为空，patientId：{}", patientId);
            throw new BusinessException(ExceptionCodes.PATIENT_ERROR);
        }
        log.info("根据 doctorId:{} 获取备案医院", doctorId);
        RecordHospitalDTO recordHospital = null;
        try {
            recordHospital = doctorFeignClient.newGetRecordHospitalByDoctor(doctorId);
        } catch (com.naiterui.ehp.bp.support.exception.BusinessException e) {
            log.info("根据 doctorId:{} 获取备案医院", doctorId);
            e.printStackTrace();
        }
        List<Diagnosis> diagnoses = queryVO.getDiagnoses();
        List<Long> diagnosisIdList = null;
        if (CollectionUtils.isNotEmpty(diagnoses)) {
            diagnosisIdList = diagnoses.stream().map(Diagnosis::getId).collect(Collectors.toList());
        }
        //处方推荐列表
        List<ChinesePrescriptionVO> recommendPrescriptions = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(diagnosisIdList)) {
            recommendPrescriptions = prescriptionRecommendMapper.getAllChinesePrescriptionRecomIdList(diagnosisIdList,
                    0, 10, ChineseConstant.CHINESE, recordHospital != null? recordHospital.getId():null);
            if (CollectionUtils.isNotEmpty(recommendPrescriptions)) {
                generateChineseRecommendPrescriptions(recommendPrescriptions);
            }
        }
        sumVO.setRecommendPrescriptions(recommendPrescriptions);
        //历史处方列表
        Integer doctorAgencyId = cmsRecordAgency.getDoctorAgencyId(doctorId);
        List<MedicationRecom> historyRecoms = prescriptionRecommendMapper.getHistoryRecomByDoctorIdAndUcPatientIdAndAgencyId(ChineseConstant.CHINESE, doctorId, ucPatientId, doctorAgencyId,0, 10);
        List<ChineseHistoryPrescriptionVO> historyPrescriptions = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(historyRecoms)) {
            generateChineseHistoryRecoms(historyRecoms, historyPrescriptions);
        }
        sumVO.setHistoryPrescriptions(historyPrescriptions);
        //常用方处方列表
        List<ChinesePrescriptionVO> commonPrescriptionList;
        if (CollectionUtils.isNotEmpty(diagnosisIdList)) {
            commonPrescriptionList = prescriptionRecommendMapper
                    .getChineseCommonPrescriptionIdList(diagnosisIdList, doctorId, 0, 10, diagnosisIdList.size(), null);
        } else {
            commonPrescriptionList = prescriptionRecommendMapper
                    .getChineseCommonPrescriptionIdListWithoutDiagnosisIdList(doctorId, 0, 10, null);
        }
        if (CollectionUtils.isNotEmpty(commonPrescriptionList)) {
            generateChineseCommonPrescriptionList(commonPrescriptionList);
        }
        sumVO.setCommonPrescriptions(commonPrescriptionList);
        return sumVO;
    }

    @Override
    public PageVO<ChineseHistoryPrescriptionVO> chinesePageList(PrescriptionRecommendPageQueryVO queryVO) {
        List<ChineseHistoryPrescriptionVO> voList = new ArrayList<>();
        Long doctorId = queryVO.getDoctorId();
        Long patientId = queryVO.getPatientId();
        List<Diagnosis> diagnoses = queryVO.getDiagnoses();
        List<Long> diagnosisIdList = null;
        if (CollectionUtils.isNotEmpty(diagnoses)) {
            diagnosisIdList = diagnoses.stream().map(Diagnosis::getId).collect(Collectors.toList());
        }
        Integer type = queryVO.getType();
        Integer pageNo = queryVO.getPageNo();
        Integer pageSize = queryVO.getPageSize();
        Integer pageStart = pageSize * (pageNo - 1);
        Integer totalCount = 0;
        if (type == 1) {
            if (CollectionUtils.isNotEmpty(diagnosisIdList)) {
                List<ChinesePrescriptionVO> recommendPrescriptions = prescriptionRecommendMapper.getChinesePrescriptionRecomIdList(
                        diagnosisIdList, pageStart, pageSize, ChineseConstant.CHINESE, diagnosisIdList.size(),null);
                if (CollectionUtils.isNotEmpty(recommendPrescriptions)) {
                    generateChineseRecommendPrescriptions(recommendPrescriptions);
                    for (ChinesePrescriptionVO recommendPrescription : recommendPrescriptions) {
                        ChineseHistoryPrescriptionVO vo = new ChineseHistoryPrescriptionVO();
                        BeanUtils.copyProperties(recommendPrescription, vo);
                        voList.add(vo);
                    }
                    totalCount = prescriptionRecommendMapper.getChinesePrescriptionRecomIdCount(diagnosisIdList, ChineseConstant.CHINESE, diagnosisIdList.size());
                }
            }
        } else if (type == 2) {
            List<MedicationRecom> historyRecoms = prescriptionRecommendMapper.getHistoryRecomByDoctorIdAndPatientId(
                    ChineseConstant.CHINESE, doctorId, patientId, pageStart, pageSize);
            List<ChineseHistoryPrescriptionVO> historyPrescriptions = new ArrayList<>();
            if (CollectionUtils.isNotEmpty(historyRecoms)) {
                generateChineseHistoryRecoms(historyRecoms, historyPrescriptions);
                voList = historyPrescriptions;
                totalCount = prescriptionRecommendMapper.getHistoryRecomCountByDoctorIdAndPatientId(ChineseConstant.CHINESE, doctorId, patientId);
            }
        } else {
            List<ChinesePrescriptionVO> commonPrescriptionList;
            if (CollectionUtils.isEmpty(diagnosisIdList)) {
                commonPrescriptionList = prescriptionRecommendMapper
                        .getChineseCommonPrescriptionIdListWithoutDiagnosisIdList(doctorId, pageStart, pageSize, queryVO.getCommonKeyWord());
            } else {
                commonPrescriptionList = prescriptionRecommendMapper
                        .getChineseCommonPrescriptionIdList(diagnosisIdList, doctorId, pageStart, pageSize, diagnosisIdList.size(), queryVO.getCommonKeyWord());
            }
            if (CollectionUtils.isNotEmpty(commonPrescriptionList)) {
                generateChineseCommonPrescriptionList(commonPrescriptionList);
                for (ChinesePrescriptionVO recommendPrescription : commonPrescriptionList) {
                    ChineseHistoryPrescriptionVO vo = new ChineseHistoryPrescriptionVO();
                    BeanUtils.copyProperties(recommendPrescription, vo);
                    voList.add(vo);
                }
                totalCount = prescriptionRecommendMapper.getChineseCommonPrescriptionIdCount(doctorId);
            }
        }
        return PageVO.newBuilder().pageNo(pageNo).pageSize(pageSize).totalCount(totalCount).result(voList).build();
    }

    @Override
    public PageVO<ChineseHistoryPrescriptionVO> chinesePageListPatientMerge(PrescriptionRecommendPageQueryVO queryVO) throws BusinessException {
        List<ChineseHistoryPrescriptionVO> voList = new ArrayList<>();
        Long doctorId = queryVO.getDoctorId();
        Long patientId = queryVO.getPatientId();

        log.info("根据patientId:{}获取用户中心id", patientId);
        UcUserIdVO data = ucUserFacade.businessId2ucId(BusinessUserIdDTO.builder().patientId(patientId).build()).getData();
        Long ucPatientId = data.getUcPatientId();
        if (Objects.isNull(ucPatientId)){
            log.info("获取ucPatientId为空，patientId：{}", patientId);
            throw new BusinessException(ExceptionCodes.PATIENT_ERROR);
        }
        log.info("根据 doctorId:{} 获取备案医院", doctorId);
        RecordHospitalDTO recordHospital = null;
        try {
            recordHospital = doctorFeignClient.newGetRecordHospitalByDoctor(doctorId);
        } catch (com.naiterui.ehp.bp.support.exception.BusinessException e) {
            log.info("根据 doctorId:{} 获取备案医院", doctorId);
            e.printStackTrace();
        }
        List<Diagnosis> diagnoses = queryVO.getDiagnoses();
        List<Long> diagnosisIdList = null;
        if (CollectionUtils.isNotEmpty(diagnoses)) {
            diagnosisIdList = diagnoses.stream().map(Diagnosis::getId).collect(Collectors.toList());
        }
        Integer type = queryVO.getType();
        Integer pageNo = queryVO.getPageNo();
        Integer pageSize = queryVO.getPageSize();
        Integer pageStart = pageSize * (pageNo - 1);
        Integer totalCount = 0;
        if (type == 1) {
            if (CollectionUtils.isNotEmpty(diagnosisIdList)) {
                List<ChinesePrescriptionVO> recommendPrescriptions = prescriptionRecommendMapper.getAllChinesePrescriptionRecomIdList(
                        diagnosisIdList, pageStart, pageSize, ChineseConstant.CHINESE,recordHospital != null? recordHospital.getId():null);
                if (CollectionUtils.isNotEmpty(recommendPrescriptions)) {
                    generateChineseRecommendPrescriptions(recommendPrescriptions);
                    for (ChinesePrescriptionVO recommendPrescription : recommendPrescriptions) {
                        ChineseHistoryPrescriptionVO vo = new ChineseHistoryPrescriptionVO();
                        BeanUtils.copyProperties(recommendPrescription, vo);
                        voList.add(vo);
                    }
                    totalCount = prescriptionRecommendMapper.getChinesePrescriptionRecomIdCount(diagnosisIdList, ChineseConstant.CHINESE, diagnosisIdList.size());
                }
            }
        } else if (type == 2) {
            List<MedicationRecom> historyRecoms = prescriptionRecommendMapper.getHistoryRecomByDoctorIdAndUcPatientId(
                    ChineseConstant.CHINESE, doctorId, ucPatientId, pageStart, pageSize);
            List<ChineseHistoryPrescriptionVO> historyPrescriptions = new ArrayList<>();
            if (CollectionUtils.isNotEmpty(historyRecoms)) {
                generateChineseHistoryRecoms(historyRecoms, historyPrescriptions);
                voList = historyPrescriptions;
                totalCount = prescriptionRecommendMapper.getHistoryRecomCountByDoctorIdAndUcPatientId(ChineseConstant.CHINESE, doctorId, ucPatientId);
            }
        } else {
            List<ChinesePrescriptionVO> commonPrescriptionList;
            if (CollectionUtils.isEmpty(diagnosisIdList)) {
                commonPrescriptionList = prescriptionRecommendMapper
                        .getChineseCommonPrescriptionIdListWithoutDiagnosisIdList(doctorId, pageStart, pageSize, queryVO.getCommonKeyWord());
            } else {
                commonPrescriptionList = prescriptionRecommendMapper
                        .getChineseCommonPrescriptionIdList(diagnosisIdList, doctorId, pageStart, pageSize, diagnosisIdList.size(), queryVO.getCommonKeyWord());
            }
            if (CollectionUtils.isNotEmpty(commonPrescriptionList)) {
                generateChineseCommonPrescriptionList(commonPrescriptionList);
                for (ChinesePrescriptionVO recommendPrescription : commonPrescriptionList) {
                    ChineseHistoryPrescriptionVO vo = new ChineseHistoryPrescriptionVO();
                    BeanUtils.copyProperties(recommendPrescription, vo);
                    voList.add(vo);
                }
                totalCount = prescriptionRecommendMapper.getChineseCommonPrescriptionIdCount(doctorId);
            }
        }
        return PageVO.newBuilder().pageNo(pageNo).pageSize(pageSize).totalCount(totalCount).result(voList).build();
    }


    @Override
    public ChinesePrescriptionDetailVO chineseDetail(Long id, Integer type, Long doctorId, Long patientId) {
        ChinesePrescriptionDetailVO chinesePrescriptionDetailVO = new ChinesePrescriptionDetailVO();
        List<MedicineDetail> medicineDetailList = new ArrayList<>();
        Summation summation = new Summation();
        Usage usage;
        if (type == 1) {
            PrescriptionRecomDTO prescriptionRecom = prescriptionRecommendMapper.getPrescriptionRecomById(id, ChineseConstant.CHINESE);
            if (prescriptionRecom == null) {
                return chinesePrescriptionDetailVO;
            }
            BeanUtils.copyProperties(prescriptionRecom, chinesePrescriptionDetailVO);
            chinesePrescriptionDetailVO.setAdvice("");
            chinesePrescriptionDetailVO.setTaboo(prescriptionRecom.getPrescriptionTaboo());
            chinesePrescriptionDetailVO.setRecommendReason(prescriptionRecom.getRecomReason());
            chinesePrescriptionDetailVO.setOriginRecom(id);
            List<PrescriptionRecomDiagnosis> recomDiagnoses = prescriptionRecommendMapper.getDiagnosesByRecomId(id);
            List<Diagnosis> diagnoses = generateDiagnoses(recomDiagnoses, DiagnosisConstant.CHINESE_DIAGNOSIS);
            chinesePrescriptionDetailVO.setDiagnoses(diagnoses);
            List<PrescriptionRecomDetail> details = prescriptionRecommendMapper.getDetailsByRecomId(id);
            List<Long> medicineIds = details.stream().map(PrescriptionRecomDetail::getMedicineId).collect(Collectors.toList());
            List<MedicineDetailBO> medicineDetails = new ArrayList<>();
            if (medicineIds.size()<GET_BY_IDS_MALL_LIMIT){
                medicineDetails  = b2cFeignClient.getByIdsMall(medicineIds, null, UserUtil.getUserId());
            }else {
                int limit = (medicineIds.size()+GET_BY_IDS_MALL_LIMIT -1)/GET_BY_IDS_MALL_LIMIT;
                List<List<Long>> splitList = Stream.iterate(0, n -> n + 1).limit(limit).parallel()
                        .map(a -> medicineIds.stream().skip(a * GET_BY_IDS_MALL_LIMIT).limit(GET_BY_IDS_MALL_LIMIT).parallel()
                                .collect(Collectors.toList())).collect(Collectors.toList());
                for (List<Long> i : splitList){
                    List<MedicineDetailBO> subList = b2cFeignClient.getByIdsMall(i, null, UserUtil.getUserId());
                    if (CollectionUtils.isNotEmpty(subList)) medicineDetails.addAll(subList);
                }
            }
            Map<Long, MedicineDetailBO> medicineDetailMap = new HashMap<Long, MedicineDetailBO>();
            if (CollectionUtils.isNotEmpty(medicineDetails)) {
                medicineDetailMap = medicineDetails.stream().collect(Collectors.toMap(MedicineDetailBO::getId, m -> m));
            }
            BigDecimal totalAmt = BigDecimal.ZERO;
            Integer num = 0;
            BigDecimal grams = BigDecimal.ZERO;
            for (PrescriptionRecomDetail prescriptionRecomDetail : details) {
                MedicineDetail medicineDetail = new MedicineDetail();
                Long medicineId = prescriptionRecomDetail.getMedicineId();
                medicineDetail.setId(medicineId);
                MedicineDetailBO medicineDetailBO = medicineDetailMap.get(medicineId);
                if(Objects.isNull(medicineDetailBO)){
                    continue;
                }
                medicineDetail.setName(medicineDetailBO.getName());
                medicineDetail.setDecoctionGram(prescriptionRecomDetail.getMedicineGrams());
                medicineDetail.setGramPrice(medicineDetailBO.getGramPrice());
                BigDecimal price = medicineDetailBO.getGramPrice().multiply(prescriptionRecomDetail.getMedicineGrams()).setScale(2, BigDecimal.ROUND_HALF_UP);
                medicineDetail.setPrice(price);
                medicineDetailList.add(medicineDetail);
                totalAmt = totalAmt.add(price);
                num++;
                grams = grams.add(prescriptionRecomDetail.getMedicineGrams());
            }
            summation.setNum(num);
            summation.setGrams(grams);
            summation.setPrices(totalAmt);
            usage = JSONObject.parseObject(prescriptionRecom.getUsageDosage(), Usage.class);
        } else if (type == 2) {
            UcUserIdVO data = ucUserFacade.businessId2ucId(BusinessUserIdDTO.builder().patientId(patientId).build()).getData();
            Long ucPatientId = data.getUcPatientId();
            MedicationRecom medicationRecom = prescriptionRecommendMapper.getHistoryRecomByDoctorIdAndUcPatientIdAndId(ChineseConstant.CHINESE, doctorId, ucPatientId, id);
            if (medicationRecom == null) {
                return chinesePrescriptionDetailVO;
            }
            BeanUtils.copyProperties(medicationRecom, chinesePrescriptionDetailVO);
            String recomName = medicationRecom.getRecomName();
            if (recomName == null) {
                recomName = "";
            }
            chinesePrescriptionDetailVO.setName(recomName);
            chinesePrescriptionDetailVO.setOriginRecom(medicationRecom.getOriginRecom());
            chinesePrescriptionDetailVO.setPrescriptionId(medicationRecom.getId());
            List<DrMedicationRecomDiagnosis> recomDiagnoses = medicationRecomDiagnosisDao.getRecomDiagnosisByRecomIdAsc(id);
            List<Diagnosis> diagnoses = generateHistoryDiagnoses(recomDiagnoses);
            chinesePrescriptionDetailVO.setDiagnoses(diagnoses);
            List<MedicationRecomDetail> details = medicationRecomDetailDao.findByRecommendId(id);

            //中药房 转换商城药材信息
            // 药材名称、每克价格 调用商城 根据id及互联网医院id查询
            // 克数取处方详情
            getHistoryMallChineseMedication(details, medicationRecom.getAgencyId());

            for (MedicationRecomDetail recomDetail : details) {
                MedicineDetail detail = new MedicineDetail();
                Long skuId = recomDetail.getSkuId();
                detail.setId(skuId);
                detail.setName(recomDetail.getName());
                detail.setDecoctionGram(BigDecimalUtil.F2Y(Long.valueOf(recomDetail.getQuantity())));
                detail.setGramPrice(BigDecimalUtil.F2Y(Long.valueOf(recomDetail.getSalePrice())));
                detail.setPrice(detail.getDecoctionGram().multiply(detail.getGramPrice()).setScale(2, BigDecimal.ROUND_HALF_UP));
                medicineDetailList.add(detail);
            }
            //重新计算小计
            summation = JSONObject.parseObject(medicationRecom.getSummation(), Summation.class);
            summation = getSummation(medicineDetailList, summation);
            usage = JSONObject.parseObject(medicationRecom.getUsageDosage(), Usage.class);
        } else {
            ChineseCustomPrescription prescription = chineseCustomPrescriptionDao.get(id);
            if (prescription == null || prescription.getInvalid() == DelConstant.DEL) {
                return chinesePrescriptionDetailVO;
            }
            BeanUtils.copyProperties(prescription, chinesePrescriptionDetailVO);
            List<Diagnosis> diagnoses =  JSONObject.parseArray(prescription.getDiagnosis(), Diagnosis.class);
            chinesePrescriptionDetailVO.setDiagnoses(diagnoses);
            chinesePrescriptionDetailVO.setOriginRecom(id);
            medicineDetailList = JSONObject.parseArray(prescription.getMedicineDetail(), MedicineDetail.class);
            //中药房 转换商城药材信息
            getCustomMallChineseMedication(medicineDetailList, doctorId);
            //重新计算小计
            summation = JSONObject.parseObject(prescription.getSummation(), Summation.class);
            summation = getSummation(medicineDetailList, summation);
            usage = JSONObject.parseObject(prescription.getUsageDosage(), Usage.class);
        }
        chinesePrescriptionDetailVO.setMedicineDetails(medicineDetailList);
        chinesePrescriptionDetailVO.setSummation(summation);
        chinesePrescriptionDetailVO.setUsage(usage);
        if(Objects.isNull(chinesePrescriptionDetailVO.getDosageType())){
            chinesePrescriptionDetailVO.setDosageType(DosageType.GRAIN);
        }
        chinesePrescriptionDetailVO.setPrescriptionAmount(summation.getPrices().multiply(BigDecimal.valueOf(usage.getPostsNum())).setScale(2, BigDecimal.ROUND_HALF_UP));
        if (chinesePrescriptionDetailVO.getRecommendReason() == null) {
            chinesePrescriptionDetailVO.setRecommendReason("");
        }
        if (chinesePrescriptionDetailVO.getAdvice() == null) {
            chinesePrescriptionDetailVO.setAdvice("");
        }
        if (chinesePrescriptionDetailVO.getTaboo() == null) {
            chinesePrescriptionDetailVO.setTaboo("");
        }
        generateGb21Diagnoses(chinesePrescriptionDetailVO.getDiagnoses());
        return chinesePrescriptionDetailVO;
    }

    /**
     * 历史处方转换商城药材
     * @param details
     * @param agencyId
     */
    public void getHistoryMallChineseMedication(List<MedicationRecomDetail> details, Integer agencyId){
        //对接商城获取药材信息
        List<Long> skuIds = details.stream().map(MedicationRecomDetail::getSkuId).collect(Collectors.toList());
        List<ChineseMedicationDTO> medicationDTOList = mallServicePlus.getChineseMedicationByIds(skuIds, agencyId);
        Map<Long, ChineseMedicationDTO> medicationDTOMap = medicationDTOList.stream().collect(Collectors.toMap(ChineseMedicationDTO::getId, t -> t));
        details.forEach(medicationRecomDetail -> {
            ChineseMedicationDTO medicationDTO = medicationDTOMap.get(medicationRecomDetail.getSkuId());
            /*
             * 如果从mall_product服务获取到了最新的sku信息，则使用最新的名称和价格进行覆盖
             * 如果没有从mall_product服务获取到sku信息，可能是sku已经被删除，这里不修改直接返回，保障页面能正常显示，然后客户端会进行sku的上下架校验，在上下架校验接口中在报错提示给用户
             */
            if (Objects.nonNull(medicationDTO)) {
                medicationRecomDetail.setName(medicationDTO.getName());
                //价格转换
                medicationRecomDetail.setSalePrice(BigDecimalUtil.Y2F(medicationDTO.getGramPrice()).intValue());
            } else {
                log.warn("未从商城中查询到最新的中药材信息，可能已经被删除，药材id为：{}", medicationRecomDetail.getSkuId());
            }
        });
    }

    /**
     * 常用方转换商城药材
     * @param medicineDetailList
     * @param doctorId
     */
    public void getCustomMallChineseMedication(List<MedicineDetail> medicineDetailList, Long doctorId){
        //对接商城获取药材信息
        RecordHospitalBO recordHospitalByDoctor = doctorFeignClient.getRecordHospitalByDoctor(doctorId);
        List<Long> skuIds = medicineDetailList.stream().map(MedicineDetail::getId).collect(Collectors.toList());
        List<ChineseMedicationDTO> medicationDTOList = mallServicePlus.getChineseMedicationByIds(skuIds, recordHospitalByDoctor.getId().intValue());
        Map<Long, ChineseMedicationDTO> medicationDTOMap = medicationDTOList.stream().collect(Collectors.toMap(ChineseMedicationDTO::getId, t -> t));
        medicineDetailList.forEach(medicationRecomDetail -> {
            ChineseMedicationDTO medicationDTO = medicationDTOMap.get(medicationRecomDetail.getId());
            if (Objects.isNull(medicationDTO)) {
                log.warn("未从商城中查询到最新的中药材信息，可能已经被删除，药材id为：{}", medicationRecomDetail.getId());
                return;
            }
            medicationRecomDetail.setName(medicationDTO.getName());
            //价格转换
            medicationRecomDetail.setGramPrice(medicationDTO.getGramPrice());
            medicationRecomDetail.setPrice(medicationRecomDetail.getDecoctionGram().multiply(medicationRecomDetail.getGramPrice()).setScale(2, BigDecimal.ROUND_HALF_UP));
        });
    }


    /**
     * 重新计算小计
     * @param medicineDetailList
     * @param summation
     * @return
     */
    public Summation getSummation(List<MedicineDetail> medicineDetailList, Summation summation){
        BigDecimal prices = BigDecimal.ZERO;
        for (MedicineDetail medicineDetail : medicineDetailList) {
            prices = prices.add(medicineDetail.getPrice());
        }
        summation.setPrices(prices);
        return summation;
    }

    private void generateChineseCommonPrescriptionList(List<ChinesePrescriptionVO> commonPrescriptionList) {
        List<Long> idList = commonPrescriptionList.stream().map(ChinesePrescriptionVO::getId).collect(Collectors.toList());
        List<ChineseCustomPrescriptionDiagnosis> chineseCustomPrescriptionDiagnosisList = prescriptionRecommendMapper.getChineseCustomPrescriptionDiagnosesByIdList(idList);
        Map<Long, List<ChineseCustomPrescriptionDiagnosis>> commonPrescriptionDiagnosesMap = chineseCustomPrescriptionDiagnosisList.stream()
                .collect(Collectors.groupingBy(ChineseCustomPrescriptionDiagnosis::getPrescriptionId));
        for (ChinesePrescriptionVO commonPrescriptionVO : commonPrescriptionList) {
            Long id = commonPrescriptionVO.getId();
            //设置诊断
            List<ChineseCustomPrescriptionDiagnosis> commonPrescriptionDiagnoses = commonPrescriptionDiagnosesMap.get(id);
            List<Diagnosis> diagnosisList = new ArrayList<>();
            if (CollectionUtils.isNotEmpty(commonPrescriptionDiagnoses)) {
                for (ChineseCustomPrescriptionDiagnosis recomDiagnosis : commonPrescriptionDiagnoses) {
                    Diagnosis diagnosis = new Diagnosis();
                    diagnosis.setId(recomDiagnosis.getDiagnosisId());
                    diagnosis.setName(recomDiagnosis.getDiagnosisName());
                    diagnosisList.add(diagnosis);
                }
            }
            commonPrescriptionVO.setDiagnoses(diagnosisList);
            //设置处方药品详情和总金额
            BigDecimal totalAmt = BigDecimal.ZERO;
            List<MedicineDetail> medicineDetails =
                    JSONObject.parseArray(commonPrescriptionVO.getTotalAmount(), MedicineDetail.class);
            for (MedicineDetail recomDetail : medicineDetails) {
                totalAmt = totalAmt.add(recomDetail.getPrice());
            }
            commonPrescriptionVO.setTotalAmount(totalAmt.toString());
            commonPrescriptionVO.setMedicineDetails(medicineDetails);
        }
    }

    private void generateChineseHistoryRecoms(List<MedicationRecom> historyRecoms, List<ChineseHistoryPrescriptionVO> historyPrescriptions) {
        List<Long> idList = historyRecoms.stream().map(MedicationRecom::getId).collect(Collectors.toList());
        List<DrMedicationRecomDiagnosis> recomDiagnoses = medicationRecomDiagnosisDao.findByRecommendIdIn(idList);
        Map<Long, List<DrMedicationRecomDiagnosis>> recomDiagnosesMap = recomDiagnoses.stream().collect(Collectors.groupingBy(DrMedicationRecomDiagnosis::getRecommendId));
        List<MedicationRecomDetail> details = medicationRecomDetailDao.getDetailsByRecomIds(new HashSet<>(idList));
        Map<Long, List<MedicationRecomDetail>> detailMap = details.stream().collect(Collectors.groupingBy(MedicationRecomDetail::getRecommendId));
        for (MedicationRecom historyRecom : historyRecoms) {
            ChineseHistoryPrescriptionVO historyPrescriptionVO = new ChineseHistoryPrescriptionVO();
            Long id = historyRecom.getId();
            historyPrescriptionVO.setId(id);
            String recomName = historyRecom.getRecomName();
            if (recomName == null) {
                recomName = "";
            }
            historyPrescriptionVO.setName(recomName);
            historyPrescriptionVO.setOriginRecom(historyRecom.getOriginRecom());
            historyPrescriptionVO.setTimeDate(DateTimeUtil.getDateTimeStr(historyRecom.getCreatedAt()));
            //设置诊断
            List<DrMedicationRecomDiagnosis> recomDiagnosisList = recomDiagnosesMap.get(id);
            List<Diagnosis> diagnosisList = generateHistoryDiagnoses(recomDiagnosisList);
            historyPrescriptionVO.setDiagnoses(diagnosisList);
            //设置处方药品详情和总金额
            List<MedicationRecomDetail> medicationRecomDetails = detailMap.get(id);
            List<MedicineDetail> medicineDetails = new ArrayList<>();
            BigDecimal totalAmt = BigDecimal.ZERO;
            for (MedicationRecomDetail recomDetail : medicationRecomDetails) {
                MedicineDetail detail = new MedicineDetail();
                Long skuId = recomDetail.getSkuId();
                detail.setId(skuId);
                detail.setName(recomDetail.getName());
                detail.setDecoctionGram(BigDecimalUtil.F2Y(Long.valueOf(recomDetail.getQuantity())));
                detail.setGramPrice(BigDecimalUtil.F2Y(Long.valueOf(recomDetail.getSalePrice())));
                detail.setPrice(detail.getDecoctionGram().multiply(detail.getGramPrice()).setScale(2, BigDecimal.ROUND_HALF_UP));
                medicineDetails.add(detail);
                totalAmt = totalAmt.add(detail.getPrice());
            }
            historyPrescriptionVO.setTotalAmount(totalAmt.toString());
            historyPrescriptionVO.setMedicineDetails(medicineDetails);
            historyPrescriptions.add(historyPrescriptionVO);
        }
    }

    private void generateChineseRecommendPrescriptions(List<ChinesePrescriptionVO> recommendPrescriptions) {
        List<Long> idList = recommendPrescriptions.stream().map(ChinesePrescriptionVO::getId).collect(Collectors.toList());
        List<PrescriptionRecomDTO> prescriptionRecomList = prescriptionRecommendMapper.getPrescriptionRecomListByIdList(idList);
        Map<Long, PrescriptionRecomDTO> prescriptionRecomMap = prescriptionRecomList.stream().collect(Collectors.toMap(PrescriptionRecomDTO::getId, t->t));
        List<PrescriptionRecomDiagnosis> prescriptionRecomDiagnoses = prescriptionRecommendMapper.getDiagnosesByRecomIdList(idList);
        Map<Long, List<PrescriptionRecomDiagnosis>> prescriptionRecomDiagnosesMap = prescriptionRecomDiagnoses.stream()
                .collect(Collectors.groupingBy(PrescriptionRecomDiagnosis::getPrescriptionRecomId));
        List<PrescriptionRecomDetail> prescriptionRecomDetails = prescriptionRecommendMapper.getDetailsByRecomIdList(idList);
        Map<Long, List<PrescriptionRecomDetail>> prescriptionRecomDetailsMap = prescriptionRecomDetails.stream()
                .collect(Collectors.groupingBy(PrescriptionRecomDetail::getPrescriptionRecomId));
        List<Long> medicineIds = prescriptionRecomDetails.stream().map(PrescriptionRecomDetail::getMedicineId).distinct().collect(Collectors.toList());
        List<MedicineDetailBO> medicineDetails = new ArrayList<>();
        if (medicineIds.size()<GET_BY_IDS_MALL_LIMIT){
            medicineDetails  = b2cFeignClient.getByIdsMall(medicineIds, null, UserUtil.getUserId());
        }else {
            int limit = (medicineIds.size()+GET_BY_IDS_MALL_LIMIT -1)/GET_BY_IDS_MALL_LIMIT;
            List<List<Long>> splitList = Stream.iterate(0, n -> n + 1).limit(limit).parallel()
                    .map(a -> medicineIds.stream().skip(a * GET_BY_IDS_MALL_LIMIT).limit(GET_BY_IDS_MALL_LIMIT).parallel()
                            .collect(Collectors.toList())).collect(Collectors.toList());
            for (List<Long> i : splitList){
                List<MedicineDetailBO> subList = b2cFeignClient.getByIdsMall(i, null, UserUtil.getUserId());
                if (CollectionUtils.isNotEmpty(subList)) medicineDetails.addAll(subList);
            }
        }
        // 远程接口存在对 idList 个数的长度限制，这里需要分批查询
        if(CollectionUtils.isEmpty(medicineDetails)){
            log.error("未查询到药材信息 id:{}", medicineIds);
            return;
        }
        Map<Long, MedicineDetailBO> medicineDetailMap = medicineDetails.stream().collect(Collectors.toMap(MedicineDetailBO::getId, m -> m));

        // 先根据prescriptionRecomMap去除不合法的处方
        try {
            recommendPrescriptions.removeIf(x -> null == prescriptionRecomMap.get(x.getId()));
        } catch (Exception e) {
            log.error("去除不合法的处方失败", e);
        }
        for (ChinesePrescriptionVO recommendPrescription : recommendPrescriptions) {
            //推荐处方名称
            Long id = recommendPrescription.getId();
            if (null != prescriptionRecomMap.get(id)) {
                recommendPrescription.setName(prescriptionRecomMap.get(id).getName());
                //来源
                recommendPrescription.setPrescriptionSource(prescriptionRecomMap.get(id).getSource());
                //来源备注
                recommendPrescription.setSourceRemark(prescriptionRecomMap.get(id).getSourceRemark());
                //医生名称
                recommendPrescription.setDoctorName(prescriptionRecomMap.get(id).getDoctorName());
                //医院名称
                recommendPrescription.setHospitalName(prescriptionRecomMap.get(id).getHospitalName());
                //职级
                recommendPrescription.setTitle(prescriptionRecomMap.get(id).getTitle());
                //使用次数
                recommendPrescription.setFrequency(prescriptionRecomMap.get(id).getFrequency());
                //推荐处方诊断
                List<PrescriptionRecomDiagnosis> recomDiagnoses = prescriptionRecomDiagnosesMap.get(id);
                List<Diagnosis> diagnosisList = generateDiagnoses(recomDiagnoses, DiagnosisConstant.CHINESE_DIAGNOSIS);
                recommendPrescription.setDiagnoses(diagnosisList);
                //推荐处方药品详情和总金额
                List<PrescriptionRecomDetail> prescriptionRecomDetailList = prescriptionRecomDetailsMap.get(id);
                List<MedicineDetail> medicineDetailList = new ArrayList<>();
                BigDecimal totalAmt = BigDecimal.ZERO;
                for (PrescriptionRecomDetail prescriptionRecomDetail : prescriptionRecomDetailList) {
                    MedicineDetail medicineDetail = new MedicineDetail();
                    Long medicineId = prescriptionRecomDetail.getMedicineId();
                    medicineDetail.setId(medicineId);
                    MedicineDetailBO medicineDetailBO = medicineDetailMap.get(medicineId);
                    if(Objects.isNull(medicineDetailBO)){
                        continue;
                    }
                    medicineDetail.setName(medicineDetailBO.getName());
                    medicineDetail.setDecoctionGram(prescriptionRecomDetail.getMedicineGrams());
                    medicineDetail.setGramPrice(medicineDetailBO.getGramPrice());
                    BigDecimal price = medicineDetailBO.getGramPrice().multiply(prescriptionRecomDetail.getMedicineGrams()).setScale(2, BigDecimal.ROUND_HALF_UP);
                    medicineDetail.setPrice(price);
                    medicineDetailList.add(medicineDetail);
                    totalAmt = totalAmt.add(price);
                }
                recommendPrescription.setTotalAmount(totalAmt.toString());
                recommendPrescription.setMedicineDetails(medicineDetailList);
            }
        }
    }

    private void generateCommonPrescriptionList(List<CommonPrescriptionVO> commonPrescriptionList, Long doctorId) {
        List<Long> idList = commonPrescriptionList.stream().map(CommonPrescriptionVO::getId).collect(Collectors.toList());
        List<DrCommonPrescriptionDiagnosis> commonPrescriptionDiagnoses = prescriptionRecommendMapper.getCommonPrescriptionDiagnosesByIdList(idList);
        Map<Long, List<DrCommonPrescriptionDiagnosis>> commonPrescriptionDiagnosesMap = commonPrescriptionDiagnoses.stream()
                .collect(Collectors.groupingBy(DrCommonPrescriptionDiagnosis::getPrescriptionId));
        List<DrCommonPrescriptionDetail> commonPrescriptionDetails = prescriptionRecommendMapper.getCommonPrescriptionDetailsByIdList(idList);
        Set<Long> skuIds = commonPrescriptionDetails.stream().map(DrCommonPrescriptionDetail::getSkuId).collect(Collectors.toSet());
        Map<Long, List<DrCommonPrescriptionDetail>> commonPrescriptionDetailsMap = commonPrescriptionDetails.stream()
                .collect(Collectors.groupingBy(DrCommonPrescriptionDetail::getPrescriptionId));
        Map<Long, ProductSkuBO> skuMap = Maps.newHashMap();
        Map<String, ProductSkuInfoVO> productSkuInfoVOMap= Maps.newHashMap();
        if (healthMallConfig.getRecommendAddToMallCart()) {
            Integer agencyId = cmsRecordAgencyImpl.getDoctorAgencyId(doctorId);
            List<RecommendSkuInfo> recommendSkuInfoList = Lists.newArrayList();
            for (DrCommonPrescriptionDetail detail : commonPrescriptionDetails) {
                recommendSkuInfoList.add(RecommendSkuInfo.builder()
                        .skuId(detail.getSkuId())
                        .quantity(detail.getQuantity())
                        .build());
            }
            RecommendSkuRequest recommendSkuRequest = RecommendSkuRequest.builder()
                    .agencyId(agencyId)
                    .recommendSkuInfoList(recommendSkuInfoList)
                    .enableCompatibleOld(Boolean.TRUE)
                    .build();
            productSkuInfoVOMap.putAll(productBussinessRemoteApi.getProductSkuInfo(recommendSkuRequest).getData().stream().collect(Collectors.toMap(ProductSkuInfoVO::joinSkuIdAndQuantity, Function.identity())));
        } else {
            skuMap = b2cFeignClient.getSkuMap(skuIds);
        }
        for (CommonPrescriptionVO commonPrescriptionVO : commonPrescriptionList) {
            Long id = commonPrescriptionVO.getId();
            //设置诊断
            List<DrCommonPrescriptionDiagnosis> drCommonPrescriptionDiagnoses = commonPrescriptionDiagnosesMap.get(id);
            List<Diagnosis> diagnosisList = new ArrayList<>();
            for (DrCommonPrescriptionDiagnosis recomDiagnosis : drCommonPrescriptionDiagnoses) {
                Diagnosis diagnosis = new Diagnosis();
                diagnosis.setId(recomDiagnosis.getDiagnosisId());
                diagnosis.setName(recomDiagnosis.getDiagnosisName());
                diagnosisList.add(diagnosis);
            }
            commonPrescriptionVO.setDiagnoses(diagnosisList);
            //设置处方药品详情和总金额
            List<DrCommonPrescriptionDetail> medicationRecomDetails = commonPrescriptionDetailsMap.get(id);
            List<Sku> skus = new ArrayList<>();
            Integer totalAmt = 0;
            for (DrCommonPrescriptionDetail recomDetail : medicationRecomDetails) {
                Sku sku = new Sku();
                Long skuId = recomDetail.getSkuId();
                sku.setSkuId(skuId);
                sku.setName(recomDetail.getName());
                ProductSkuBO skuBO = null;
                if (healthMallConfig.getRecommendAddToMallCart()) {
                    ProductSkuInfoVO productSkuInfoVO = productSkuInfoVOMap.get(String.join(StrUtil.DASHED, recomDetail.getSkuId().toString(), String.valueOf(recomDetail.getQuantity())));
                    if (ObjectUtil.isNotNull(productSkuInfoVO)) {
                        skuBO = productSkuInfoVO.getProductSkuBO();
                    }
                } else {
                    skuBO = skuMap.get(skuId);
                }
                if (ObjectUtil.isNull(skuBO)) {
                    continue;
                }
                sku.setMedicineAttributeId(skuBO.getDefaultFlag());
                sku.setQuantity(recomDetail.getQuantity());
                sku.setSkuLabelInfoVOList(skuBO.getSkuLabelInfoVOList());
                skus.add(sku);
                totalAmt += Integer.valueOf(skuBO.getSalePrice()) * recomDetail.getQuantity();
            }
            commonPrescriptionVO.setTotalAmount(BigDecimalUtil.F2Y(Long.valueOf(totalAmt)).toString());
            commonPrescriptionVO.setSkus(skus);
        }
    }

    private void generateHistoryPrescriptions(List<MedicationRecom> historyRecoms, List<HistoryPrescriptionVO> historyPrescriptions) {
        List<Long> idList = historyRecoms.stream().map(MedicationRecom::getId).collect(Collectors.toList());
        List<DrMedicationRecomDiagnosis> recomDiagnoses = medicationRecomDiagnosisDao.findByRecommendIdIn(idList);
        Map<Long, List<DrMedicationRecomDiagnosis>> recomDiagnosesMap = recomDiagnoses.stream().collect(Collectors.groupingBy(DrMedicationRecomDiagnosis::getRecommendId));
        List<MedicationRecomDetail> details = medicationRecomDetailDao.getDetailsByRecomIds(new HashSet<>(idList));
        Set<Long> skuIds = details.stream().map(MedicationRecomDetail::getSkuId).collect(Collectors.toSet());
        Map<Long, ProductSkuBO> skuMap = Maps.newHashMap();
        Map<String, ProductSkuInfoVO> productSkuInfoVOMap= Maps.newHashMap();
        if (healthMallConfig.getRecommendAddToMallCart()) {
            List<RecommendSkuInfo> recommendSkuInfoList = Lists.newArrayList();
            for (MedicationRecomDetail detail : details) {
                recommendSkuInfoList.add(RecommendSkuInfo.builder()
                        .skuId(detail.getSkuId())
                        .quantity(detail.getQuantity())
                        .build());
            }
            RecommendSkuRequest recommendSkuRequest = RecommendSkuRequest.builder()
                    .enableCompatibleOld(Boolean.TRUE)
                    .recommendSkuInfoList(recommendSkuInfoList)
                    .build();
            productSkuInfoVOMap.putAll(productBussinessRemoteApi.getProductSkuInfo(recommendSkuRequest).getData().stream().collect(Collectors.toMap(ProductSkuInfoVO::joinSkuIdAndQuantity, Function.identity())));
        } else {
            skuMap = b2cFeignClient.getSkuMap(skuIds);
        }
        Map<Long, List<MedicationRecomDetail>> recomDetailsMap = details.stream().collect(Collectors.groupingBy(MedicationRecomDetail::getRecommendId));
        for (MedicationRecom historyRecom : historyRecoms) {
            HistoryPrescriptionVO historyPrescriptionVO = new HistoryPrescriptionVO();
            Long id = historyRecom.getId();
            historyPrescriptionVO.setId(id);
            historyPrescriptionVO.setName("");
            historyPrescriptionVO.setOriginRecom(historyRecom.getOriginRecom());
            historyPrescriptionVO.setTimeDate(DateTimeUtil.getDateTimeStr(historyRecom.getCreatedAt()));
            //设置诊断
            List<DrMedicationRecomDiagnosis> recomDiagnosisList = recomDiagnosesMap.get(id);
            List<Diagnosis> diagnosisList = generateHistoryDiagnoses(recomDiagnosisList);
            historyPrescriptionVO.setDiagnoses(diagnosisList);
            //设置处方药品详情和总金额
            List<MedicationRecomDetail> medicationRecomDetails = recomDetailsMap.get(id);
            List<Sku> skus = new ArrayList<>();
            Integer totalAmt = 0;
            for (MedicationRecomDetail recomDetail : medicationRecomDetails) {
                Sku sku = new Sku();
                Long skuId = recomDetail.getSkuId();
                sku.setSkuId(skuId);
                ProductSkuBO skuBO = null;
                if (healthMallConfig.getRecommendAddToMallCart()) {
                    ProductSkuInfoVO productSkuInfoVO = productSkuInfoVOMap.get(String.join(StrUtil.DASHED, recomDetail.getSkuId().toString(), String.valueOf(recomDetail.getQuantity())));
                    skuBO = productSkuInfoVO.getProductSkuBO();
                } else {
                    skuBO = skuMap.get(skuId);
                }
                sku.setName(skuBO.getName());
                sku.setMedicineAttributeId(skuBO.getDefaultFlag());
                sku.setQuantity(recomDetail.getQuantity());
                if (healthMallConfig.getRecommendAddToMallCart()) {
                    sku.setSkuLabelInfoVOList(skuBO.getSkuLabelInfoVOList());
                }
                skus.add(sku);
                totalAmt += Integer.valueOf(skuBO.getSalePrice()) * recomDetail.getQuantity();
            }
            historyPrescriptionVO.setTotalAmount(BigDecimalUtil.F2Y(Long.valueOf(totalAmt)).toString());
            historyPrescriptionVO.setSkus(skus);
            historyPrescriptions.add(historyPrescriptionVO);
        }
    }

    @Override
    public List<RecommendPrescriptionVO> generateRecommentPrescriptions(List<RecommendPrescriptionVO> recommendPrescriptions, Integer agencyId, Integer pageStart, Integer pageSize, boolean sort) {
        handleFillPrescription(recommendPrescriptions, agencyId);
        // 十月诊疗优化改根据后台配置顺序来
        Collections.sort(recommendPrescriptions, Comparator.comparing(RecommendPrescriptionVO::getSuggestWeight, Comparator.nullsFirst(Integer::compareTo)).reversed());
        if (sort) {
            // 十月诊疗优化改根据后台配置顺序来
            Collections.sort(recommendPrescriptions, Comparator.comparing(RecommendPrescriptionVO::getSuggestWeight, Comparator.nullsFirst(Integer::compareTo)).reversed());
        }
        return ListUtil.page(pageStart, pageSize, recommendPrescriptions);
    }

    public List<RecommendPrescriptionVO> generateRecommentPrescriptionsV3(List<RecommendPrescriptionVO> recommendPrescriptions, Integer agencyId, DoctorVO doctorVO) {
        handleFillPrescriptionV3(recommendPrescriptions, agencyId, doctorVO);
        return recommendPrescriptions;
    }

    private void handleFillPrescription(List<RecommendPrescriptionVO> recommendPrescriptions, Integer agencyId) {
        List<Long> idList = recommendPrescriptions.stream().map(RecommendPrescriptionVO::getId).collect(Collectors.toList());
        List<PrescriptionRecomDTO> prescriptionRecomList = prescriptionRecommendMapper.getPrescriptionRecomListByIdList(idList);
        Map<Long, PrescriptionRecomDTO> prescriptionRecomMap = prescriptionRecomList.stream().collect(Collectors.toMap(PrescriptionRecomDTO::getId, t->t));
        List<PrescriptionRecomDiagnosis> prescriptionRecomDiagnoses = prescriptionRecommendMapper.getDiagnosesByRecomIdList(idList);
        Map<Long, List<PrescriptionRecomDiagnosis>> prescriptionRecomDiagnosesMap = prescriptionRecomDiagnoses.stream()
                .collect(Collectors.groupingBy(PrescriptionRecomDiagnosis::getPrescriptionRecomId));
        List<PrescriptionRecomDetail> prescriptionRecomDetails = prescriptionRecommendMapper.getDetailsByRecomIdList(idList);
        Map<Long, ProductSkuBO> skuMap = Maps.newHashMap();
        Map<String, ProductSkuInfoVO> productSkuInfoVOMap= Maps.newHashMap();
        if (healthMallConfig.getRecommendAddToMallCart()) {
            List<RecommendSkuInfo> recommendSkuInfoList = Lists.newArrayList();
            for (PrescriptionRecomDetail detail : prescriptionRecomDetails) {
                recommendSkuInfoList.add(RecommendSkuInfo.builder()
                        .skuId(detail.getMedicineId())
                        .quantity(detail.getMedicineNum())
                        .build());
            }
            RecommendSkuRequest recommendSkuRequest = RecommendSkuRequest.builder()
                    .agencyId(agencyId)
                    .enableCompatibleOld(Boolean.TRUE)
                    .recommendSkuInfoList(recommendSkuInfoList)
                    .build();
            productSkuInfoVOMap.putAll(productBussinessRemoteApi.getProductSkuInfo(recommendSkuRequest).getData().stream().collect(Collectors.toMap(ProductSkuInfoVO::joinSkuIdAndQuantity, Function.identity())));
        } else {
            Set<Long> skuIds = prescriptionRecomDetails.stream().map(PrescriptionRecomDetail::getMedicineId).collect(Collectors.toSet());
            skuMap = b2cFeignClient.getSkuMap(skuIds);
        }
        Map<Long, List<PrescriptionRecomDetail>> prescriptionRecomDetailsMap = prescriptionRecomDetails.stream()
                .collect(Collectors.groupingBy(PrescriptionRecomDetail::getPrescriptionRecomId));

        // 先根据prescriptionRecomMap去除不合法的处方
        try {
            recommendPrescriptions.removeIf(x -> null == prescriptionRecomMap.get(x.getId()));
        } catch (Exception e) {
            log.error("去除不合法的处方失败", e);
        }
        Set<Long> idSet = recommendPrescriptions.stream().map(RecommendPrescriptionVO::getId).collect(Collectors.toSet());


        Map<Long, Integer> activityLabel = MapUtil.newHashMap();
        Map<Long, ActivityRecordBaseInfoVO> activityInfoMap = MapUtil.newHashMap();
        if(CollUtil.isNotEmpty(idSet)){
            //查询活动标签
            activityLabel = activityTemplateService.getActivityLabel(idSet);
            //查询活动信息
            activityInfoMap = activityRecordService.getActivityRecordMapByRecomIdSet(idSet);
        }

        for (RecommendPrescriptionVO recommendPrescription : recommendPrescriptions) {
            //推荐处方名称
            Long id = recommendPrescription.getId();
            PrescriptionRecomDTO recomDTO = prescriptionRecomMap.get(id);
            if (null != recomDTO) {
                recommendPrescription.setName(recomDTO.getName());
                //来源
                recommendPrescription.setPrescriptionSource(recomDTO.getSource());
                //来源备注
                recommendPrescription.setSourceRemark(recomDTO.getSourceRemark());
                //医生名称
                recommendPrescription.setDoctorName(recomDTO.getDoctorName());
                //医院名称
                recommendPrescription.setHospitalName(recomDTO.getHospitalName());

                recommendPrescription.setSuggestWeight(recomDTO.getSuggestWeight());
                //职级
                recommendPrescription.setTitle(recomDTO.getTitle());
                //使用次数 = 配置的基础次数 + 实际的使用次数
                recommendPrescription.setFrequency(recomDTO.getFrequency() + recomDTO.getBaseFrequencyNum());
                //推荐处方诊断
                List<PrescriptionRecomDiagnosis> recomDiagnoses = prescriptionRecomDiagnosesMap.get(id);
                List<Diagnosis> diagnosisList = generateDiagnoses(recomDiagnoses, DiagnosisConstant.DIAGNOSIS);
                List<Diagnosis> chineseDiagnosisList = generateDiagnoses(recomDiagnoses, DiagnosisConstant.CHINESE_DIAGNOSIS);
                recommendPrescription.setDiagnoses(diagnosisList);
                if(CollUtil.isNotEmpty(chineseDiagnosisList)){
                    recommendPrescription.setChineseDiagnoses(BeanUtil.copyToList(chineseDiagnosisList, ChineseDiagnosisVO.class));
                }
                //推荐处方药品详情和总金额
                List<PrescriptionRecomDetail> prescriptionRecomDetailList = prescriptionRecomDetailsMap.get(id);
                List<Sku> skus = new ArrayList<>();
                Integer totalAmt = 0;
                if (CollUtil.isNotEmpty(prescriptionRecomDetailList)) {
                    for (PrescriptionRecomDetail prescriptionRecomDetail : prescriptionRecomDetailList) {
                        Sku sku = new Sku();
                        Long skuId = prescriptionRecomDetail.getMedicineId();
                        sku.setSkuId(skuId);
                        ProductSkuBO skuBO = null;
                        if (healthMallConfig.getRecommendAddToMallCart()) {
                            ProductSkuInfoVO productSkuInfoVO = productSkuInfoVOMap.get(String.join(StrUtil.DASHED, prescriptionRecomDetail.getMedicineId().toString(), String.valueOf(prescriptionRecomDetail.getMedicineNum())));
                            if (Objects.nonNull(productSkuInfoVO)) {
                                skuBO = productSkuInfoVO.getProductSkuBO();
                            }
                        } else {
                            skuBO = skuMap.get(skuId);
                        }
                        if (Objects.nonNull(skuBO)) {
                            sku.setName(skuBO.getName());
                            sku.setMedicineAttributeId(skuBO.getDefaultFlag());
                            sku.setQuantity(prescriptionRecomDetail.getMedicineNum());
                            if (healthMallConfig.getRecommendAddToMallCart()) {
                                sku.setSkuLabelInfoVOList(skuBO.getSkuLabelInfoVOList());
                            }
                            skus.add(sku);
                            totalAmt += Integer.valueOf(skuBO.getSalePrice()) * prescriptionRecomDetail.getMedicineNum();
                        }
                    }
                }
                recommendPrescription.setTotalAmt(totalAmt);
                recommendPrescription.setTotalAmount(BigDecimalUtil.F2Y(Long.valueOf(totalAmt)).toString());
                recommendPrescription.setSkus(skus);
                recommendPrescription.setActivityLabel(activityLabel.get(id));
                recommendPrescription.setActivityRecordBaseInfoVo(activityInfoMap.get(id));
            }
        }
    }

    private void handleFillPrescriptionV3(List<RecommendPrescriptionVO> recommendPrescriptions, Integer agencyId, DoctorVO doctorVO) {
        List<Long> idList = recommendPrescriptions.stream().map(RecommendPrescriptionVO::getId).collect(Collectors.toList());
        List<PrescriptionRecomDTO> prescriptionRecomList = prescriptionRecommendMapper.getPrescriptionRecomListByIdListAndDoctorId(idList, doctorVO.getId());
        Map<Long, PrescriptionRecomDTO> prescriptionRecomMap = prescriptionRecomList.stream().collect(Collectors.toMap(PrescriptionRecomDTO::getId, t->t));
        List<PrescriptionRecomDiagnosis> prescriptionRecomDiagnoses = prescriptionRecommendMapper.getDiagnosesByRecomIdList(idList);
        Map<Long, List<PrescriptionRecomDiagnosis>> prescriptionRecomDiagnosesMap = prescriptionRecomDiagnoses.stream()
                .collect(Collectors.groupingBy(PrescriptionRecomDiagnosis::getPrescriptionRecomId));
        List<PrescriptionRecomDetail> prescriptionRecomDetails = prescriptionRecommendMapper.getDetailsByRecomIdList(idList);
        Map<Long, ProductSkuBO> skuMap = Maps.newHashMap();
        Map<String, ProductSkuInfoVO> productSkuInfoVOMap= Maps.newHashMap();
        if (healthMallConfig.getRecommendAddToMallCart()) {
            List<RecommendSkuInfo> recommendSkuInfoList = Lists.newArrayList();
            for (PrescriptionRecomDetail detail : prescriptionRecomDetails) {
                recommendSkuInfoList.add(RecommendSkuInfo.builder()
                        .skuId(detail.getMedicineId())
                        .quantity(detail.getMedicineNum())
                        .build());
            }
            RecommendSkuRequest recommendSkuRequest = RecommendSkuRequest.builder()
                    .agencyId(agencyId)
                    .enableCompatibleOld(Boolean.TRUE)
                    .recommendSkuInfoList(recommendSkuInfoList)
                    .build();
            productSkuInfoVOMap.putAll(productBussinessRemoteApi.getProductSkuInfo(recommendSkuRequest).getData().stream().collect(Collectors.toMap(ProductSkuInfoVO::joinSkuIdAndQuantity, Function.identity())));
        } else {
            Set<Long> skuIds = prescriptionRecomDetails.stream().map(PrescriptionRecomDetail::getMedicineId).collect(Collectors.toSet());
            skuMap = b2cFeignClient.getSkuMap(skuIds);
        }
        Map<Long, List<PrescriptionRecomDetail>> prescriptionRecomDetailsMap = prescriptionRecomDetails.stream()
                .collect(Collectors.groupingBy(PrescriptionRecomDetail::getPrescriptionRecomId));

        // 先根据prescriptionRecomMap去除不合法的处方
        try {
            recommendPrescriptions.removeIf(x -> null == prescriptionRecomMap.get(x.getId()));
        } catch (Exception e) {
            log.error("去除不合法的处方失败", e);
        }
        Set<Long> idSet = recommendPrescriptions.stream().map(RecommendPrescriptionVO::getId).collect(Collectors.toSet());
        Map<Long, Integer> activityLabel = MapUtil.newHashMap();
        Map<Long, ActivityRecordBaseInfoVO> activityInfoMap = MapUtil.newHashMap();
        if(CollUtil.isNotEmpty(idSet)){
            //查询活动标签
            activityLabel = activityTemplateService.getActivityLabel(idSet);
            //查询活动信息
            activityInfoMap = activityRecordService.getActivityRecordMapByRecomIdSet(idSet);
        }

        for (RecommendPrescriptionVO recommendPrescription : recommendPrescriptions) {
            //推荐处方名称
            Long id = recommendPrescription.getId();
            PrescriptionRecomDTO recomDTO = prescriptionRecomMap.get(id);
            if (null != recomDTO) {
                recommendPrescription.setName(recomDTO.getName());
                //来源
                recommendPrescription.setPrescriptionSource(recomDTO.getSource());
                //来源备注
                recommendPrescription.setSourceRemark(recomDTO.getSourceRemark());
                //医生名称
                recommendPrescription.setDoctorName(recomDTO.getDoctorName());
                //医院名称
                recommendPrescription.setHospitalName(recomDTO.getHospitalName());

                recommendPrescription.setSuggestWeight(recomDTO.getSuggestWeight());
                //职级
                recommendPrescription.setTitle(recomDTO.getTitle());
                //使用次数 = 配置的基础次数 + 实际的使用次数
                recommendPrescription.setFrequency(recomDTO.getFrequency() + recomDTO.getBaseFrequencyNum());
                //推荐处方诊断
                List<PrescriptionRecomDiagnosis> recomDiagnoses = prescriptionRecomDiagnosesMap.get(id);
                List<Diagnosis> diagnosisList = generateDiagnoses(recomDiagnoses, DiagnosisConstant.DIAGNOSIS);
                List<Diagnosis> chineseDiagnosisList = generateDiagnoses(recomDiagnoses, DiagnosisConstant.CHINESE_DIAGNOSIS);
                recommendPrescription.setDiagnoses(diagnosisList);
                if(CollUtil.isNotEmpty(chineseDiagnosisList)){
                    recommendPrescription.setChineseDiagnoses(BeanUtil.copyToList(chineseDiagnosisList, ChineseDiagnosisVO.class));
                }
                //推荐处方药品详情和总金额
                List<PrescriptionRecomDetail> prescriptionRecomDetailList = prescriptionRecomDetailsMap.get(id);
                List<Sku> skus = new ArrayList<>();
                Integer totalAmt = 0;
                if (CollUtil.isNotEmpty(prescriptionRecomDetailList)) {
                    for (PrescriptionRecomDetail prescriptionRecomDetail : prescriptionRecomDetailList) {
                        Sku sku = new Sku();
                        Long skuId = prescriptionRecomDetail.getMedicineId();
                        sku.setSkuId(skuId);
                        ProductSkuBO skuBO = null;
                        if (healthMallConfig.getRecommendAddToMallCart()) {
                            ProductSkuInfoVO productSkuInfoVO = productSkuInfoVOMap.get(String.join(StrUtil.DASHED, prescriptionRecomDetail.getMedicineId().toString(), String.valueOf(prescriptionRecomDetail.getMedicineNum())));
                            if (Objects.nonNull(productSkuInfoVO)) {
                                skuBO = productSkuInfoVO.getProductSkuBO();
                            }
                        } else {
                            skuBO = skuMap.get(skuId);
                        }
                        if (Objects.nonNull(skuBO)) {
                            sku.setName(skuBO.getName());
                            sku.setMedicineAttributeId(skuBO.getDefaultFlag());
                            sku.setQuantity(prescriptionRecomDetail.getMedicineNum());
                            if (healthMallConfig.getRecommendAddToMallCart()) {
                                sku.setSkuLabelInfoVOList(skuBO.getSkuLabelInfoVOList());
                            }
                            skus.add(sku);
                            totalAmt += Integer.valueOf(skuBO.getSalePrice()) * prescriptionRecomDetail.getMedicineNum();
                        }
                    }
                }
                recommendPrescription.setTotalAmt(totalAmt);
                recommendPrescription.setTotalAmount(BigDecimalUtil.F2Y(Long.valueOf(totalAmt)).toString());
                recommendPrescription.setSkus(skus);
                recommendPrescription.setActivityLabel(activityLabel.get(id));
                recommendPrescription.setActivityRecordBaseInfoVo(activityInfoMap.get(id));
            }
        }
    }

    private List<RecommendPrescriptionVO> subList(List<RecommendPrescriptionVO> recommendPrescriptions, Integer pageStart, Integer pageSize){
        Integer pageEnd = pageStart + pageSize;
        if(pageEnd >= recommendPrescriptions.size()){
            pageEnd = recommendPrescriptions.size();
        }
        if(pageStart > recommendPrescriptions.size()){
            return Collections.EMPTY_LIST;
        }
        recommendPrescriptions = recommendPrescriptions.subList(pageStart, pageEnd);
        return recommendPrescriptions;
    }

    public static void main(String[] args) {
        List<String> stringList = new ArrayList<>();
        stringList.add("1");
        stringList.add("2");
        stringList.add("3");
        stringList.add("4");
        stringList.add("5");
        Integer pageStart = 3;
        Integer pageSize = 0;
        Integer pageEnd = pageStart + pageSize;
        if(pageEnd >= stringList.size()){
            pageEnd = stringList.size();
        }
        stringList = stringList.subList(pageStart, pageEnd);
        System.out.println(stringList);
    }

    @Override
    public PageVO<PrescriptionVO> westernPageList(PrescriptionRecommendPageQueryVO queryVO) {
        List<PrescriptionVO> voList = new ArrayList<>();
        Long doctorId = queryVO.getDoctorId();
        Long patientId = queryVO.getPatientId();
        List<Diagnosis> diagnoses = queryVO.getDiagnoses();
        List<Long> diagnosisIdList = null;
        if (CollectionUtils.isNotEmpty(diagnoses)) {
            diagnosisIdList = diagnoses.stream().map(Diagnosis::getId).collect(Collectors.toList());
        }
        Integer type = queryVO.getType();
        List<Integer> agencyIdList = new ArrayList<>();

        if (patientId != null && ObjectUtil.notEqual(0L, patientId)) {
            PatientBO patient = patientFeignClientPlus.getBaseInfo(patientId);
            Integer agencyId = patient.getAgencyId();
            agencyIdList.add(agencyId);
        } else {
            // 没有患者ID时取医生的互联网医院
            Long userId = UserUtil.getUserId();
            DoctorVO doctorVO = doctorFacadePlus.selectSingleByUcUserId(userId);
            agencyIdList.add(doctorVO.getAgencyId());
        }
        agencyIdList.add(AgencyContant.ALL_AGENCY);
        Integer pageNo = queryVO.getPageNo();
        Integer pageSize = queryVO.getPageSize();
        Integer pageStart = pageSize * (pageNo - 1);
        Integer totalCount = 0;
        if (type == 1) {
            if (CollectionUtils.isNotEmpty(diagnosisIdList)) {
                List<RecommendPrescriptionVO> recommendPrescriptions = prescriptionRecommendMapper.getPrescriptionRecomIdList(
                        diagnosisIdList, agencyIdList, pageStart, pageSize, ChineseConstant.WESTERN, diagnosisIdList.size());
                if (CollectionUtils.isNotEmpty(recommendPrescriptions)) {
                    generateRecommentPrescriptions(recommendPrescriptions, getDoctorAgencyId(doctorId), pageStart, pageSize, Boolean.TRUE);
                    for (RecommendPrescriptionVO recommendPrescription : recommendPrescriptions) {
                        PrescriptionVO vo = new PrescriptionVO();
                        BeanUtils.copyProperties(recommendPrescription, vo);
                        voList.add(vo);
                    }
                    totalCount = prescriptionRecommendMapper.getPrescriptionRecomIdCount(diagnosisIdList, agencyIdList, ChineseConstant.WESTERN);
                }
            }
        } else if (type == 2) {
            //历史处方列表
            Integer doctorAgencyId = cmsRecordAgency.getDoctorAgencyId(doctorId);
            List<MedicationRecom> historyRecoms = prescriptionRecommendMapper.getHistoryRecomByDoctorIdAndUcPatientIdAndAgencyId(ChineseConstant.WESTERN, doctorId, patientId, doctorAgencyId, pageStart, pageSize);
            if (CollectionUtils.isNotEmpty(historyRecoms)) {
                List<HistoryPrescriptionVO> historyPrescriptions = new ArrayList<>();
                generateHistoryPrescriptions(historyRecoms, historyPrescriptions);
                for (HistoryPrescriptionVO historyPrescription : historyPrescriptions) {
                    PrescriptionVO vo = new PrescriptionVO();
                    BeanUtils.copyProperties(historyPrescription, vo);
                    voList.add(vo);
                }
                totalCount = prescriptionRecommendMapper.getHistoryRecomCountByDoctorIdAndPatientId(ChineseConstant.WESTERN, doctorId, patientId);
            }
        } else {
            List<CommonPrescriptionVO> commonPrescriptionList;
            if (CollectionUtils.isEmpty(diagnosisIdList)) {
                commonPrescriptionList = prescriptionRecommendMapper.getCommonPrescriptionByDoctorId(doctorId, pageStart, pageSize, queryVO.getCommonKeyWord());
            } else {
                commonPrescriptionList = prescriptionRecommendMapper.getCommonPrescriptionIdList(
                        diagnosisIdList, doctorId, pageStart, pageSize, diagnosisIdList.size(), queryVO.getCommonKeyWord());
            }
            log.info("-------------------commonPrescriptionList:"+commonPrescriptionList.toString());
            if (CollectionUtils.isNotEmpty(commonPrescriptionList)) {
                generateCommonPrescriptionList(commonPrescriptionList, doctorId);
                for (CommonPrescriptionVO commonPrescriptionVO : commonPrescriptionList) {
                    PrescriptionVO vo = new PrescriptionVO();
                    BeanUtils.copyProperties(commonPrescriptionVO, vo);
                    voList.add(vo);
                }
                totalCount = prescriptionRecommendMapper.getCommonPrescriptionIdCount(doctorId);
            }
        }
        return PageVO.newBuilder().pageNo(pageNo).pageSize(pageSize).totalCount(totalCount).result(voList).build();
    }

    @Override
    public PageVO<PrescriptionVO> westernPageListPatientMerge(PrescriptionRecommendPageQueryVO queryVO) throws BusinessException{
        List<PrescriptionVO> voList = new ArrayList<>();
        Long doctorId = queryVO.getDoctorId();
        Long patientId = queryVO.getPatientId();

        log.info("根据patientId:{}获取用户中心id", patientId);
        UcUserIdVO data = ucUserFacade.businessId2ucId(BusinessUserIdDTO.builder().patientId(patientId).build()).getData();
        Long ucPatientId = data.getUcPatientId();
        if (Objects.isNull(ucPatientId)){
            log.info("获取ucPatientId为空，patientId：{}", patientId);
            throw new BusinessException(ExceptionCodes.PATIENT_ERROR);
        }

        List<Diagnosis> diagnoses = queryVO.getDiagnoses();

        // 推荐处方二期:推荐处方只推荐主诊断，后面诊断顺序变化
        if (queryVO.getType() == 1) {
            log.info("==============触发推荐处方逻辑====================");
            diagnoses = Collections.singletonList(diagnoses.get(0));
            log.info("触发推荐处方逻辑：{}", diagnoses);
        }


        List<Long> diagnosisIdList = null;
        if (CollectionUtils.isNotEmpty(diagnoses)) {
            // 升级了最新的icd10诊断，由于之前是按照id查询，现在需要按照新老版本的id查询一起进行查询
            Set<String> allDiagnosesList = diagnoses.stream().map(Diagnosis::getName).collect(Collectors.toSet());
            if (CollectionUtils.isNotEmpty(allDiagnosesList)) {
                List<DrStandardDiagnosis> standardDiagnosisList = drDiagnosisService.queryAllByName(allDiagnosesList);
                diagnosisIdList = standardDiagnosisList.stream().map(DrStandardDiagnosis::getId).collect(Collectors.toList());
            }
        }
        Integer type = queryVO.getType();
        List<Integer> agencyIdList = new ArrayList<>();
        Integer agencyId = getDoctorAgencyId(doctorId);
        agencyIdList.add(AgencyContant.ALL_AGENCY);
        agencyIdList.add(agencyId);
        Integer pageNo = queryVO.getPageNo();
        Integer pageSize = queryVO.getPageSize();
        Integer pageStart = pageSize * (pageNo - 1);
        Integer totalCount = 0;
        if (type == 1) {
            if (CollectionUtils.isNotEmpty(diagnosisIdList)) {
//                /*
//                 * FIXME 这个分页查询语句有问题，同一查询参数返回的顺序不是固定的，导致页面展示的顺序也不固定。。
//                 *  请见bug：https://zentao.drstrong.cn/pro/bug-view-19262.html
//                 *  由于迭代中测试发现较晚，且代码也是很早的老代码，线上又无人反馈该问题，和产品讨论后决定放在之后的优化中
//                 */ 十月优化产品要求：全部去掉之前的规则按照后台配置的推荐顺序来
//                List<RecommendPrescriptionVO> recommendPrescriptions = prescriptionRecommendMapper.getPrescriptionRecomIdList(
//                        diagnosisIdList, agencyIdList, pageStart, pageSize, ChineseConstant.WESTERN, diagnosisIdList.size());
                List<RecommendPrescriptionVO> recommendPrescriptions = prescriptionRecommendMapper.getSuggestWesternPrescriptionRecom(diagnosisIdList, agencyIdList, ChineseConstant.WESTERN,null);
                if (CollectionUtils.isNotEmpty(recommendPrescriptions)) {
                    Set<Long> idSet = recommendPrescriptions.stream().map(RecommendPrescriptionVO::getId).collect(Collectors.toSet());
                    //查询活动标签
                    Map<Long, Integer> activityLabel = activityTemplateService.getActivityLabel(idSet);
                    //查询活动信息
                    Map<Long, ActivityRecordBaseInfoVO> activityInfoMap = activityRecordService.getActivityRecordMapByRecomIdSet(idSet);
                    generateRecommentPrescriptions(recommendPrescriptions, agencyId, pageStart, pageSize, Boolean.TRUE);
                    for (RecommendPrescriptionVO recommendPrescription : recommendPrescriptions) {
                        PrescriptionVO vo = new PrescriptionVO();
                        BeanUtils.copyProperties(recommendPrescription, vo);
                        vo.setActivityLabel(activityLabel.get(recommendPrescription.getId()));
                        vo.setActivityRecordBaseInfoVo(activityInfoMap.get(recommendPrescription.getId()));
                        voList.add(vo);
                    }
                    totalCount = prescriptionRecommendMapper.getPrescriptionRecomIdCount(diagnosisIdList, agencyIdList, ChineseConstant.WESTERN);
                }
            }
        } else if (type == 2) {
            List<MedicationRecom> historyRecoms = prescriptionRecommendMapper.getHistoryRecomByDoctorIdAndUcPatientId(ChineseConstant.WESTERN, doctorId, ucPatientId, pageStart, pageSize);
            if (CollectionUtils.isNotEmpty(historyRecoms)) {
                List<HistoryPrescriptionVO> historyPrescriptions = new ArrayList<>();
                generateHistoryPrescriptions(historyRecoms, historyPrescriptions);
                for (HistoryPrescriptionVO historyPrescription : historyPrescriptions) {
                    PrescriptionVO vo = new PrescriptionVO();
                    BeanUtils.copyProperties(historyPrescription, vo);
                    voList.add(vo);
                }
                totalCount = prescriptionRecommendMapper.getHistoryRecomCountByDoctorIdAndUcPatientId(ChineseConstant.WESTERN, doctorId, ucPatientId);
            }
        } else {
            List<CommonPrescriptionVO> commonPrescriptionList;
            if (CollectionUtils.isEmpty(diagnosisIdList)) {
                commonPrescriptionList = prescriptionRecommendMapper.getCommonPrescriptionByDoctorId(doctorId, pageStart, pageSize, null);
            } else {
                commonPrescriptionList = prescriptionRecommendMapper.getCommonPrescriptionIdList(
                        diagnosisIdList, doctorId, pageStart, pageSize, diagnosisIdList.size(), null);
            }
            log.info("-------------------commonPrescriptionList:"+commonPrescriptionList.toString());
            if (CollectionUtils.isNotEmpty(commonPrescriptionList)) {
                generateCommonPrescriptionList(commonPrescriptionList, doctorId);
                for (CommonPrescriptionVO commonPrescriptionVO : commonPrescriptionList) {
                    PrescriptionVO vo = new PrescriptionVO();
                    BeanUtils.copyProperties(commonPrescriptionVO, vo);
                    voList.add(vo);
                }
                totalCount = prescriptionRecommendMapper.getCommonPrescriptionIdCount(doctorId);
            }
        }
        fillEffectivenessForPrescriptionVO(voList);
        return PageVO.newBuilder().pageNo(pageNo).pageSize(pageSize).totalCount(totalCount).result(voList).build();
    }

    private List<DiagnosisVO> buildDiagnosisVOList(List<PrescriptionRecomDiagnosis> prescriptionDiagnosisEntityList, Integer diagnosisType) {
        if (CollectionUtils.isEmpty(prescriptionDiagnosisEntityList)) {
            return Lists.newArrayList();
        }
        return prescriptionDiagnosisEntityList.stream().filter(s -> diagnosisType.equals(s.getRecomType())).map(s -> {
            return DiagnosisVO.builder()
                    .id(s.getDiagnosisId())
                    .name(s.getDiagnosisName())
                    .build();
        }).collect(Collectors.toList());
    }

    @Override
    public RecommendPrescriptionDetailVO westernDetail(Long id, Integer type, Long doctorId, Long patientId) {
        RecommendPrescriptionDetailVO recommendPrescriptionDetailVO = new RecommendPrescriptionDetailVO();
        //药品明细
        List<DrCommonPrescriptionDetailVO> skus = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        Integer agencyId = null;
        if (PatientUtils.checkPatientIdExist(patientId)) {
            agencyId = patientMapper.getPatientAgencyId(patientId);
        } else {
            DoctorVO doctorVO = doctorFacadePlus.selectSingleByUcUserId(UserUtil.getUserId());
            agencyId = doctorVO.getAgencyId();
        }
        if (type == 1) {
            PrescriptionRecomDTO prescriptionRecom = prescriptionRecommendMapper.getPrescriptionRecomById(id, ChineseConstant.WESTERN);
            BeanUtils.copyProperties(prescriptionRecom, recommendPrescriptionDetailVO);

            // 查询设置有效率 处理推荐处方有效率
            recommendPrescriptionDetailVO.setEffectiveRate(prescriptionRecommendHandler.getEffectivenessByPrescriptionSn(prescriptionRecom.getPrescriptionSn()));

            // 查询设置医生使用次数 处理推荐处方医生使用次数
            recommendPrescriptionDetailVO.setDoctorUseNum(prescriptionRecommendHandler.getDoctorUseNum(prescriptionRecom.getId(), prescriptionRecom.getDoctorUseNum()));

            // 查询设置使用次数 处方开具数 处理推荐处方处方开具数
            recommendPrescriptionDetailVO.setFrequency(prescriptionRecom.getFrequency() + prescriptionRecom.getBaseFrequencyNum());

            // 查询患者服用记录
            if (patientId != null) {
                PageResult<RecommendPrescriptionVO> result = getSuggestWesternServiceRecord(new PageRequestDTO(), id, patientId);
                recommendPrescriptionDetailVO.setCompletedCourse(null != result ? result.getTotalCount() + "" : "0");
            }

            List<PrescriptionRecomDiagnosis> recomDiagnoses = prescriptionRecommendMapper.getDiagnosesByRecomId(id);
            //诊断中西医拆分
            List<Diagnosis> diagnoses = generateDiagnoses(recomDiagnoses, DiagnosisConstant.DIAGNOSIS);
            List<Diagnosis> chineseDiagnosisList = generateDiagnoses(recomDiagnoses, DiagnosisConstant.CHINESE_DIAGNOSIS);
            recommendPrescriptionDetailVO.setDiagnoses(diagnoses);
            if (CollUtil.isNotEmpty(chineseDiagnosisList)) {
                recommendPrescriptionDetailVO.setChineseDiagnoses(BeanUtil.copyToList(chineseDiagnosisList, ChineseDiagnosisVO.class));
            }
            recommendPrescriptionDetailVO.setOriginRecom(id);
            //设置推荐图片照片
            if (StringUtils.isNotEmpty(prescriptionRecom.getImageUrl())) {
                List<String> urls = new ArrayList<>();
                List<String> list = Arrays.asList(prescriptionRecom.getImageUrl().split(","));
                for (String url : list) {
                    urls.add(domain + url);
                }
                recommendPrescriptionDetailVO.setImageUrl(urls);
            }
            List<PrescriptionRecomDetailEntity> details = prescriptionRecomDetailService.getByPrescriptionRecomId(prescriptionRecom.getId());
            Set<Long> skuIds = details.stream().map(PrescriptionRecomDetailEntity::getMedicineId).collect(Collectors.toSet());
            List<RecommendSkuInfo> recommendSkuInfoList = Lists.newArrayList();
            for (PrescriptionRecomDetailEntity detail : details) {
                recommendSkuInfoList.add(RecommendSkuInfo.builder()
                        .skuId(detail.getMedicineId())
                        .quantity(detail.getMedicineNum())
                        .build());
            }
            RecommendSkuRequest recommendSkuRequest = RecommendSkuRequest.builder()
                    .enableCompatibleOld(Boolean.TRUE)
                    .agencyId(agencyId)
                    .recommendSkuInfoList(recommendSkuInfoList)
                    .build();
            Map<Long, RecommendSkuBO> recommendSkuMap = productBussinessRemoteApi.getRecommendSkuMap(recommendSkuRequest).getData();
            //关联协定方
            String prescriptionSn = prescriptionRecom.getPrescriptionSn();
            Map<String, List<PrescriptionSimpleVO>> prescriptionSimpleVOMap = prescriptionService.queryPrescriptionRelation(CollUtil.newHashSet(prescriptionSn));
            List<PrescriptionSimpleVO> simpleVOS = prescriptionSimpleVOMap.get(prescriptionSn);
            recommendPrescriptionDetailVO.setRelationPrescriptionList(simpleVOS);
            for (PrescriptionRecomDetailEntity detail : details) {
                DrCommonPrescriptionDetailVO vo = new DrCommonPrescriptionDetailVO();
                Long skuId = detail.getMedicineId();
                vo.setId(detail.getId());
                vo.setSkuId(skuId);
                vo.setQuantity(detail.getMedicineNum());
                vo.setDrugCycle(detail.getMedicineCycle());
                vo.setDrugCycleUnit(detail.getMedicineCycleUnit());
                RecommendSkuBO recommendSkuBO = recommendSkuMap.get(skuId);
                StringBuilder sb = generateUsageDosageStr(recommendSkuBO, detail.getMedicineCycle(), detail.getMedicineCycleUnit());
                vo.setUsages(sb.toString());
                vo.setBackup("");
                vo.setSkuCode(recommendSkuBO.getSkuCode());
                vo.setPid(recommendSkuBO.getPid());
                vo.setName(recommendSkuBO.getName());
                vo.setCommonName(recommendSkuBO.getCommonName());
                vo.setRecomName(recommendSkuBO.getRecomName());
                vo.setDosageCycle(recommendSkuBO.getDosageCycle());
                vo.setDosageCycleUnit(recommendSkuBO.getDosageCycleUnit());
                vo.setDosageCount(recommendSkuBO.getDosageCount());
                vo.setEachDosageCount(recommendSkuBO.getEachDosageCount());
                vo.setEachDoseUnit(recommendSkuBO.getEachDoseUnit());
                vo.setUsageMethod(recommendSkuBO.getUsageMethod());
                vo.setUsageTime(recommendSkuBO.getUsageTime());
                vo.setQuantityUnit(recommendSkuBO.getQuantityUnit());
                vo.setSpec(recommendSkuBO.getSpec());
                vo.setUsage(recommendSkuBO.getUsage());
                vo.setSalePrice(recommendSkuBO.getSalePrice());
                vo.setDosageStr(recommendSkuBO.getDosageStr());
                vo.setContainUsageDetail(recommendSkuBO.isContainUsageDetail());
                vo.setStatus(recommendSkuBO.getStatus());
                vo.setMedicineAttributeId(recommendSkuBO.getMedicineAttributeId());
                vo.setImageUrlList(recommendSkuBO.getImageUrlList());
                vo.setSkuPackageInfoVO(recommendSkuBO.getSkuPackageInfoVO());
                vo.setSkuLabelInfoVOList(recommendSkuBO.getSkuLabelInfoVOList());

                if (StrUtil.isNotEmpty(detail.getUsagesJson())) {
                    // 用法用量的赋值 取推荐处方详情中的值
                    PrescriptionRecomUsageBO usagesEntity = JSONUtil.toBean(detail.getUsagesJson(), PrescriptionRecomUsageBO.class);
                    vo.setUsages(usagesEntity.getUsages());
                    vo.setDosageCycle(Double.parseDouble(usagesEntity.getDosageCycle()));
                    vo.setDosageCycleUnit(usagesEntity.getDosageCycleUnit());
                    vo.setDosageCount(usagesEntity.getDosageCount());
                    vo.setEachDosageCount(usagesEntity.getEachDosageCount());
                    vo.setEachDoseUnit(usagesEntity.getEachDoseUnit());
                    vo.setUsageMethod(usagesEntity.getUsageMethod());
                    vo.setUsageTime(usagesEntity.getUsageTime());
                    vo.setQuantityUnit(usagesEntity.getQuantityUnit());
                }

                skus.add(vo);
                totalAmount = totalAmount.add(new BigDecimal(recommendSkuBO.getSalePrice())
                        .multiply(BigDecimal.valueOf(detail.getMedicineNum()))
                        .setScale(2, BigDecimal.ROUND_HALF_UP));
            }
            if (CollUtil.isNotEmpty(simpleVOS)) {
                totalAmount = totalAmount.add(simpleVOS.stream()
                        .map(item -> {
                            BigDecimal price = item.getPrice();
                            BigDecimal quantity = item.getNum() != null && item.getNum().compareTo(0) > 0 ? NumberUtil.toBigDecimal(item.getNum()) : BigDecimal.ONE;
                            return price.multiply(quantity);
                        }).reduce(BigDecimal.ZERO, BigDecimal::add));
            }
        } else if (type == 2) {
            Boolean oldVersion = VersionComparator.checkOldVersion(doctorXdfVersion);
            if (Boolean.TRUE.equals(oldVersion)) {
                UcUserIdVO data = ucUserFacade.businessId2ucId(BusinessUserIdDTO.builder().patientId(patientId).build()).getData();
                Long ucPatientId = data.getUcPatientId();
                MedicationRecom medicationRecom = prescriptionRecommendMapper.getHistoryRecomByDoctorIdAndUcPatientIdAndId(ChineseConstant.WESTERN, doctorId, ucPatientId, id);
                if (medicationRecom == null) {
                    return recommendPrescriptionDetailVO;
                }
                totalAmount = setOldData(id, recommendPrescriptionDetailVO, skus, totalAmount, agencyId, medicationRecom);
            } else {
                totalAmount = getHistoryRecommendPrescriptionDetailVO(recommendPrescriptionDetailVO, skus, id, agencyId, totalAmount);
            }
        } else if (type == 4) {
            //套餐
            PackageDetailVO packageDetailVO = productBussinessRemoteApi.getPackageDetailVO(id).getData();
            if (Objects.isNull(packageDetailVO)) {
                throw new BusinessException(ExceptionCodes.PARAM_ERROR, "套餐已下架或不存在");
            }
            recommendPrescriptionDetailVO.setId(packageDetailVO.getId());
            recommendPrescriptionDetailVO.setPrescriptionSn(packageDetailVO.getPackageCode());
            recommendPrescriptionDetailVO.setName(packageDetailVO.getPackageName());
            recommendPrescriptionDetailVO.setTotalAmount(BigDecimalUtil.F2Y(packageDetailVO.getPackagePrice()));
            RecommendSkuBO recommendSkuBO = packageDetailVO.getRecommendSkuBO();
            if (Objects.nonNull(recommendSkuBO)) {
                //用法用量
                String usages = generateUsageDosageStr(recommendSkuBO, Optional.of(recommendSkuBO.getMedicineCycle()).orElse(null).doubleValue(), recommendSkuBO.getMedicineCycleUnit()).toString();
                DrCommonPrescriptionDetailVO vo = new DrCommonPrescriptionDetailVO();
                vo.setSkuId(recommendSkuBO.getSkuId());
                vo.setQuantity(packageDetailVO.getSkuCount());
                vo.setUsages(usages);
                vo.setBackup("");
                vo.setSkuCode(recommendSkuBO.getSkuCode());
                vo.setPid(recommendSkuBO.getPid());
                vo.setName(recommendSkuBO.getName());
                vo.setCommonName(recommendSkuBO.getCommonName());
                vo.setRecomName(recommendSkuBO.getRecomName());
                vo.setDrugCycle(Optional.of(recommendSkuBO.getMedicineCycle()).orElse(null).doubleValue());
                vo.setDrugCycleUnit(recommendSkuBO.getMedicineCycleUnit());
                vo.setDosageCycle(recommendSkuBO.getDosageCycle());
                vo.setDosageCycleUnit(recommendSkuBO.getDosageCycleUnit());
                vo.setDosageCount(recommendSkuBO.getDosageCount());
                vo.setEachDosageCount(recommendSkuBO.getEachDosageCount());
                vo.setEachDoseUnit(recommendSkuBO.getEachDoseUnit());
                vo.setUsageMethod(recommendSkuBO.getUsageMethod());
                vo.setUsageTime(recommendSkuBO.getUsageTime());
                vo.setQuantityUnit(recommendSkuBO.getQuantityUnit());
                vo.setSpec(recommendSkuBO.getSpec());
                vo.setUsage(recommendSkuBO.getUsage());
                vo.setSalePrice(recommendSkuBO.getSalePrice());
                vo.setDosageStr(recommendSkuBO.getDosageStr());
                vo.setContainUsageDetail(recommendSkuBO.isContainUsageDetail());
                vo.setStatus(recommendSkuBO.getStatus());
                vo.setImageUrlList(recommendSkuBO.getImageUrlList());
                vo.setMedicineAttributeId(recommendSkuBO.getMedicineAttributeId());
                vo.setSkuPackageInfoVO(recommendSkuBO.getSkuPackageInfoVO());
                vo.setSkuLabelInfoVOList(recommendSkuBO.getSkuLabelInfoVOList());
                skus.add(vo);
            }
            recommendPrescriptionDetailVO.setSkus(skus);
        } else {
            DrCommonPrescription commonPrescription = prescriptionRecommendMapper.getCommonPrescriptionByDoctorIdAndId(doctorId, id);
            if (commonPrescription == null) {
                return recommendPrescriptionDetailVO;
            }
            BeanUtils.copyProperties(commonPrescription, recommendPrescriptionDetailVO);
            List<Diagnosis> diagnoses = new ArrayList<>();
            List<DrCommonPrescriptionDiagnosis> commonPrescriptionDiagnosisList = drCommonPrescriptionDao.getCommonPrescriptionDiagnosisList(id);
            for (DrCommonPrescriptionDiagnosis commonPrescriptionDiagnosis : commonPrescriptionDiagnosisList) {
                Diagnosis diagnosis = new Diagnosis();
                diagnosis.setId(commonPrescriptionDiagnosis.getDiagnosisId());
                diagnosis.setName(commonPrescriptionDiagnosis.getDiagnosisName());
                diagnoses.add(diagnosis);
            }
            recommendPrescriptionDetailVO.setDiagnoses(diagnoses);
            recommendPrescriptionDetailVO.setOriginRecom(id);
            List<DrCommonPrescriptionDetail> details = drCommonPrescriptionDao.getCommonPrescriptionDetailList(id);
            Set<Long> skuIds = details.stream().map(DrCommonPrescriptionDetail::getSkuId).collect(Collectors.toSet());
            List<RecommendSkuInfo> recommendSkuInfoList = Lists.newArrayList();
            for (DrCommonPrescriptionDetail detail : details) {
                recommendSkuInfoList.add(RecommendSkuInfo.builder()
                        .skuId(detail.getSkuId())
                        .quantity(detail.getQuantity())
                        .build());
            }
            RecommendSkuRequest recommendSkuRequest = RecommendSkuRequest.builder()
                    .enableCompatibleOld(Boolean.TRUE)
                    .agencyId(agencyId)
                    .recommendSkuInfoList(recommendSkuInfoList)
                    .build();
            Map<Long, RecommendSkuBO> recommendSkuMap = productBussinessRemoteApi.getRecommendSkuMap(recommendSkuRequest).getData();
            for (DrCommonPrescriptionDetail detail : details) {
                DrCommonPrescriptionDetailVO vo = new DrCommonPrescriptionDetailVO();
                vo.setId(detail.getId());
                Long skuId = detail.getSkuId();
                vo.setSkuId(skuId);
                vo.setQuantity(detail.getQuantity());
                vo.setDrugCycle(detail.getDrugCycle());
                vo.setDrugCycleUnit(detail.getDrugCycleUnit());
                RecommendSkuBO recommendSkuBO = recommendSkuMap.get(skuId);
                vo.setSkuCode(recommendSkuBO.getSkuCode());
                vo.setUsages(detail.getUsages());
                vo.setBackup(detail.getBackup());
                vo.setPid(detail.getPid());
                vo.setName(detail.getName());
                vo.setCommonName(detail.getCommonName());
                vo.setRecomName(recommendSkuBO.getRecomName());
                vo.setDosageCycle(detail.getDosageCycle());
                vo.setDosageCycleUnit(detail.getDosageCycleUnit());
                vo.setDosageCount(detail.getDosageCount());
                vo.setEachDosageCount(detail.getEachDosageCount());
                vo.setEachDoseUnit(detail.getEachDoseUnit());
                vo.setUsageMethod(detail.getUsageMethod());
                vo.setUsageTime(detail.getUsageTime());
                vo.setQuantityUnit(detail.getQuantityUnit());
                vo.setSpec(recommendSkuBO.getSpec());
                vo.setUsage(recommendSkuBO.getUsage());
                vo.setSalePrice(recommendSkuBO.getSalePrice());
                vo.setDosageStr(recommendSkuBO.getDosageStr());
                vo.setContainUsageDetail(recommendSkuBO.isContainUsageDetail());
                vo.setStatus(recommendSkuBO.getStatus());
                vo.setImageUrlList(recommendSkuBO.getImageUrlList());
                vo.setMedicineAttributeId(recommendSkuBO.getMedicineAttributeId());
                vo.setSkuPackageInfoVO(recommendSkuBO.getSkuPackageInfoVO());
                vo.setSkuLabelInfoVOList(recommendSkuBO.getSkuLabelInfoVOList());
                skus.add(vo);
                totalAmount = totalAmount.add(new BigDecimal(recommendSkuBO.getSalePrice())
                        .multiply(BigDecimal.valueOf(detail.getQuantity()))
                        .setScale(2, BigDecimal.ROUND_HALF_UP));
            }
        }
        recommendPrescriptionDetailVO.setSkus(skus);
        List<DrCommonPrescriptionDetailVO> voSkus = recommendPrescriptionDetailVO.getSkus();
        //置空 用药周期0
        if (CollectionUtils.isNotEmpty(voSkus)) {
            for (DrCommonPrescriptionDetailVO drCommonPrescriptionDetailVO : voSkus) {
                if (drCommonPrescriptionDetailVO.getDrugCycle() != null && drCommonPrescriptionDetailVO.getDrugCycle() == 0) {
                    drCommonPrescriptionDetailVO.setDrugCycle(null);
                    drCommonPrescriptionDetailVO.setDrugCycleUnit(null);
                }
                if (StrUtil.isBlank(drCommonPrescriptionDetailVO.getUsages())) {
                    // 历史的VO中，存在好几个用法用量的值，导致客户端取值逻辑不一样，，，，后端暂时兼容一下
                    drCommonPrescriptionDetailVO.setUsages(drCommonPrescriptionDetailVO.getUsage());
                }
            }
            recommendPrescriptionDetailVO.setSkus(voSkus);
        }
        recommendPrescriptionDetailVO.setTotalAmount(totalAmount);
        if (recommendPrescriptionDetailVO.getPrescriptionTaboo() == null) {
            recommendPrescriptionDetailVO.setPrescriptionTaboo("");
        }
        if (recommendPrescriptionDetailVO.getRecomReason() == null) {
            recommendPrescriptionDetailVO.setRecomReason("");
        }
        if (recommendPrescriptionDetailVO.getRemark() == null) {
            recommendPrescriptionDetailVO.setRemark("");
        }
        return recommendPrescriptionDetailVO;
    }

    private BigDecimal setOldData(Long id, RecommendPrescriptionDetailVO recommendPrescriptionDetailVO, List<DrCommonPrescriptionDetailVO> skus, BigDecimal totalAmount, Integer agencyId, MedicationRecom medicationRecom) {
        recommendPrescriptionDetailVO.setId(medicationRecom.getId());
        recommendPrescriptionDetailVO.setName("");
        recommendPrescriptionDetailVO.setOriginRecom(medicationRecom.getOriginRecom());
        recommendPrescriptionDetailVO.setPrescriptionId(medicationRecom.getId());
        List<DrMedicationRecomDiagnosis> recomDiagnoses = medicationRecomDiagnosisDao.getRecomDiagnosisByRecomIdAsc(id);
        List<Diagnosis> diagnoses = generateHistoryDiagnoses(recomDiagnoses);
        recommendPrescriptionDetailVO.setDiagnoses(diagnoses);
        List<MedicationRecomDetail> details = medicationRecomDetailDao.findByRecommendId(id);
        List<RecommendSkuInfo> recommendSkuInfoList = Lists.newArrayList();
        for (MedicationRecomDetail detail : details) {
            recommendSkuInfoList.add(RecommendSkuInfo.builder()
                    .skuId(detail.getSkuId())
                    .quantity(detail.getQuantity())
                    .build());
        }
        RecommendSkuRequest recommendSkuRequest = RecommendSkuRequest.builder()
                .enableCompatibleOld(Boolean.TRUE)
                .agencyId(agencyId)
                .recommendSkuInfoList(recommendSkuInfoList)
                .build();
        Map<Long, RecommendSkuBO> recommendSkuMap = productBussinessRemoteApi.getRecommendSkuMap(recommendSkuRequest).getData();
        log.info("获取处方返回的sku数据:{}", JSONObject.toJSONString(recommendSkuMap));
        for (MedicationRecomDetail detail : details) {
            DrCommonPrescriptionDetailVO vo = new DrCommonPrescriptionDetailVO();
            Long skuId = detail.getSkuId();
            vo.setId(detail.getId());
            vo.setSkuId(skuId);
            vo.setQuantity(detail.getQuantity());
            vo.setDrugCycle(detail.getDrugCycle());
            vo.setDrugCycleUnit(detail.getDrugCycleUnit());
            RecommendSkuBO recommendSkuBO = recommendSkuMap.get(skuId);
            vo.setUsages(detail.getUsages());
            vo.setBackup(detail.getBakup());
            vo.setPid(detail.getPid());
            vo.setName(detail.getName());
            vo.setCommonName(detail.getCommonName());
            vo.setRecomName(detail.getRecomName());
            vo.setDosageCycle(detail.getDosageCycle());
            vo.setDosageCycleUnit(detail.getDosageCycleUnit());
            vo.setDosageCount(detail.getDosageCount());
            vo.setEachDosageCount(detail.getEachDosageCount());
            vo.setEachDoseUnit(detail.getEachDoseUnit());
            vo.setUsageMethod(detail.getUsageMethod());
            vo.setUsageTime(detail.getUsageTime());
            vo.setQuantityUnit(detail.getQuantityUnit());
            vo.setSpec(recommendSkuBO.getSpec());
            vo.setUsage(recommendSkuBO.getUsage());
            vo.setSalePrice(recommendSkuBO.getSalePrice());
            vo.setDosageStr(recommendSkuBO.getDosageStr());
            vo.setContainUsageDetail(recommendSkuBO.isContainUsageDetail());
            vo.setStatus(recommendSkuBO.getStatus());
            vo.setMedicineAttributeId(recommendSkuBO.getMedicineAttributeId());
            vo.setUsageFullName(detail.getUsageFullName());
            skus.add(vo);
            totalAmount = totalAmount.add(new BigDecimal(recommendSkuBO.getSalePrice())
                    .multiply(BigDecimal.valueOf(detail.getQuantity()))
                    .setScale(2, BigDecimal.ROUND_HALF_UP));
        }
        return totalAmount;
    }

    public BigDecimal getHistoryRecommendPrescriptionDetailVO(RecommendPrescriptionDetailVO recommendPrescriptionDetailVO,List<DrCommonPrescriptionDetailVO> skus,Long id,Integer agencyId,BigDecimal totalAmount){
        // 查询父级
        LambdaQueryWrapper<PrescriptionInstanceRelation> fatherQuery = new LambdaQueryWrapper<PrescriptionInstanceRelation>()
                .eq(PrescriptionInstanceRelation::getDelFlag,0)
                .eq(PrescriptionInstanceRelation::getId,id);
        PrescriptionInstanceRelation father = prescriptionInstanceRelationMapper.selectOne(fatherQuery);
        Assert.isTrue(Objects.nonNull(father),()->new com.drstrong.health.common.exception.BusinessException("查询历史处方错误"));

        recommendPrescriptionDetailVO.setId(id);
        recommendPrescriptionDetailVO.setName("");
        recommendPrescriptionDetailVO.setInstanceNum(father.getInstanceNum());

        recommendPrescriptionDetailVO.setPrescriptionId(id);
        recommendPrescriptionDetailVO.setPrescriptionSn(father.getPrescriptionSn());


        // 查询子集
        LambdaQueryWrapper<PrescriptionInstanceRelation> sonQuery = new LambdaQueryWrapper<PrescriptionInstanceRelation>()
                .eq(PrescriptionInstanceRelation::getDelFlag,0)
                .in(PrescriptionInstanceRelation::getParentSn,father.getInstanceSn());
        List<PrescriptionInstanceRelation> sonList = prescriptionInstanceRelationMapper.selectList(sonQuery);
        // 获取关联协定方
        List<PrescriptionInstanceRelation> marge = new ArrayList<>();
        marge.addAll(sonList);
        marge.add(father);

        // 获取老的实例表,现在的逻辑应该叫扩展表
        LambdaQueryWrapper<MedicationRecom> medicationRecomLambdaQueryWrapper = new LambdaQueryWrapper<MedicationRecom>()
                .in(MedicationRecom::getId,Optional.ofNullable(marge).orElse(Collections.emptyList()).stream().map(PrescriptionInstanceRelation::getInstanceId).collect(Collectors.toSet()));
        List<MedicationRecom> medicationRecomList = medicationRecomMapper.selectList(medicationRecomLambdaQueryWrapper);
        recommendPrescriptionDetailVO.setOriginRecom(CollectionUtils.isNotEmpty(medicationRecomList)?medicationRecomList.get(0).getOriginRecom():null);
        //诊断中西医拆分
        List<Diagnosis>  diagnoses = CollectionUtils.isEmpty(medicationRecomList)?Collections.emptyList(): medicationRecomMapper.selectDiagnosisByRecommendIdListReturnRecommendId(medicationRecomList.stream().map(MedicationRecom::getId).collect(Collectors.toList()));
        diagnoses = diagnoses.stream()
                .collect(Collectors.toMap(Diagnosis::getId, Function.identity(), (existing, replacement) -> existing))
                .values()
                .stream()
                .collect(Collectors.toList());
        recommendPrescriptionDetailVO.setDiagnoses(diagnoses.stream().filter(i->Objects.equals(i.getDiagnosisType(),1)).collect(Collectors.toList()));
        List<Diagnosis>  chineseDiagnosisList = diagnoses.stream().filter(i->Objects.equals(i.getDiagnosisType(),2)).collect(Collectors.toList());
        if(CollUtil.isNotEmpty(chineseDiagnosisList)){
            recommendPrescriptionDetailVO.setChineseDiagnoses(BeanUtil.copyToList(chineseDiagnosisList, ChineseDiagnosisVO.class));
        }
        Map<String, List<PrescriptionSimpleVO>> prescriptionSimpleVOMap = prescriptionService.queryPrescriptionRelation(CollUtil.newHashSet(father.getPrescriptionSn()));
        recommendPrescriptionDetailVO.setRelationPrescriptionList(
                prescriptionSimpleVOMap.values().stream()
                        .flatMap(List::stream)
                        .collect(Collectors.toList())
        );

        // --------------------------------------------来自于老逻辑--------------------------------------------
        // 西药数据获取
        List<MedicationRecomDetail> details = medicationRecomDetailDao.getDetailsByRecomIds(
                marge.stream()
                        .filter(i->Objects.equals(i.getInstanceType(), PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue()))
                        .map(PrescriptionInstanceRelation::getInstanceId).collect(Collectors.toSet())
        );
        Map<String,PrescriptionRecomDetail> prescriptionRecomDetailMap = new HashMap<>();
        Set<String> snSet = marge.stream().filter(i->Objects.equals(i.getInstanceBusinessType(),PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue())).map(PrescriptionInstanceRelation::getPrescriptionSn).collect(Collectors.toSet());
        if (CollectionUtils.isNotEmpty(snSet)){
            // 药品SKU+推荐方SN,药品SKU+推荐方关联详情
            List<PrescriptionRecomDetail> prescriptionRecomDetails = prescriptionRecommendMapper.getDetailsByRecomSnList(snSet);
            prescriptionRecomDetailMap = Optional.ofNullable(prescriptionRecomDetails).orElse(Collections.emptyList())
                    .stream().collect(Collectors.toMap(detail -> detail.getMedicineId()+detail.getPrescriptionSn(), i->i,(k1, k2)->k2));
        }
        Set<Long> skuIds = details.stream().map(MedicationRecomDetail::getSkuId).collect(Collectors.toSet());
        List<RecommendSkuInfo> recommendSkuInfoList = Lists.newArrayList();
        for (MedicationRecomDetail detail : details) {
            recommendSkuInfoList.add(RecommendSkuInfo.builder()
                    .skuId(detail.getSkuId())
                    .quantity(detail.getQuantity())
                    .build());
        }
        RecommendSkuRequest recommendSkuRequest = RecommendSkuRequest.builder()
                .enableCompatibleOld(Boolean.TRUE)
                .agencyId(agencyId)
                .recommendSkuInfoList(recommendSkuInfoList)
                .build();
        Map<Long, RecommendSkuBO> recommendSkuMap = productBussinessRemoteApi.getRecommendSkuMap(recommendSkuRequest).getData();
        for (MedicationRecomDetail detail : details) {
            DrCommonPrescriptionDetailVO vo = new DrCommonPrescriptionDetailVO();
            Long skuId = detail.getSkuId();
            vo.setId(detail.getId());
            vo.setSkuId(skuId);
            PrescriptionRecomDetail prescriptionRecomDetail = prescriptionRecomDetailMap.get(detail.getSkuId()+father.getPrescriptionSn());
            vo.setQuantity(Objects.nonNull(prescriptionRecomDetail)?prescriptionRecomDetail.getMedicineNum():detail.getQuantity());
            vo.setDrugCycle(detail.getDrugCycle());
            vo.setDrugCycleUnit(detail.getDrugCycleUnit());
            RecommendSkuBO recommendSkuBO = recommendSkuMap.get(skuId);
            vo.setUsages(detail.getUsages());
            vo.setBackup(detail.getBakup());
            vo.setPid(detail.getPid());
            vo.setName(detail.getName());
            vo.setCommonName(detail.getCommonName());
            vo.setRecomName(detail.getRecomName());
            vo.setDosageCycle(detail.getDosageCycle());
            vo.setDosageCycleUnit(detail.getDosageCycleUnit());
            vo.setDosageCount(detail.getDosageCount());
            vo.setEachDosageCount(detail.getEachDosageCount());
            vo.setEachDoseUnit(detail.getEachDoseUnit());
            vo.setUsageMethod(detail.getUsageMethod());
            vo.setUsageTime(detail.getUsageTime());
            vo.setQuantityUnit(detail.getQuantityUnit());
            vo.setSpec(recommendSkuBO.getSpec());
            vo.setUsage(recommendSkuBO.getUsage());
            vo.setSalePrice(recommendSkuBO.getSalePrice());
            vo.setDosageStr(recommendSkuBO.getDosageStr());
            vo.setContainUsageDetail(recommendSkuBO.isContainUsageDetail());
            vo.setStatus(recommendSkuBO.getStatus());
            vo.setMedicineAttributeId(recommendSkuBO.getMedicineAttributeId());
            vo.setImageUrlList(recommendSkuBO.getImageUrlList());
            vo.setUsageFullName(detail.getUsageFullName());
            vo.setSkuPackageInfoVO(recommendSkuBO.getSkuPackageInfoVO());
            vo.setSkuLabelInfoVOList(recommendSkuBO.getSkuLabelInfoVOList());
            skus.add(vo);
        }
        // 计算总金额
        for (DrCommonPrescriptionDetailVO vo : Optional.ofNullable(recommendPrescriptionDetailVO.getSkus()).orElse(Collections.emptyList())) {
            totalAmount = totalAmount.add(new BigDecimal(vo.getSalePrice())
                    .multiply(BigDecimal.valueOf(vo.getQuantity()))
                    .setScale(2, RoundingMode.HALF_UP));
        }
        for (PrescriptionSimpleVO vo : Optional.ofNullable(recommendPrescriptionDetailVO.getRelationPrescriptionList()).orElse(Collections.emptyList())) {
            totalAmount = totalAmount.add(vo.getPrice()
                    .multiply(BigDecimal.valueOf(vo.getNum()))
                    .setScale(2, RoundingMode.HALF_UP));
        }
        return totalAmount;

        // --------------------------------------------来自于老逻辑--------------------------------------------
    }

    private List<Diagnosis> generateHistoryDiagnoses(List<DrMedicationRecomDiagnosis> recomDiagnoses) {
        List<Diagnosis> diagnoses = new ArrayList<>();
        if(CollectionUtils.isEmpty(recomDiagnoses)){
            return diagnoses;
        }
        for (DrMedicationRecomDiagnosis d : recomDiagnoses) {
            Diagnosis diagnosis = new Diagnosis();
            diagnosis.setId(d.getDiagnosisId());
            diagnosis.setName(d.getName());
            diagnosis.setRemark(d.getRemark());
            diagnoses.add(diagnosis);
        }
        return diagnoses;
    }

    private StringBuilder generateUsageDosageStr(RecommendSkuBO recommendSkuBO, Double medicineCycle, String medicineCycleUnit) {
        StringBuilder sb = new StringBuilder();
        if (recommendSkuBO.getDosageCycleUnit() == null
                || recommendSkuBO.getDosageCycle() == null
                || recommendSkuBO.getDosageCount() == null
                || recommendSkuBO.getEachDosageCount() == null
                || recommendSkuBO.getEachDoseUnit() == null
                || recommendSkuBO.getUsageTime() == null
                || recommendSkuBO.getUsageMethod() == null) {
            return sb;
        }
        //用法用量拼接
        if (StrUtil.isNotBlank(recommendSkuBO.getUsages())) {
            sb.append(recommendSkuBO.getUsages());
        } else {
            if ("需要时".equals(recommendSkuBO.getDosageCycleUnit()) || "必要时".equals(recommendSkuBO.getDosageCycleUnit())) {
                sb.append(recommendSkuBO.getDosageCycleUnit());
            } else {
                if (!Constants.CYCLE_UNIT_TWO_DAY.equals(recommendSkuBO.getDosageCycleUnit())) {
                    sb.append(Constants.CYCLE_PREFIX);
                }
                if (!"1d".equals(recommendSkuBO.getDosageCycle())) {
                    sb.append(RecomBizUtil.subZeroAndDot(recommendSkuBO.getDosageCycle().toString()));
                }
                sb.append(recommendSkuBO.getDosageCycleUnit());
                sb.append(recommendSkuBO.getDosageCount());
                sb.append(Constants.DOSAGE_COUNT_SUFFIX);
            }
        }
        sb.append("，");
        sb.append("每次" + recommendSkuBO.getEachDosageCount() + recommendSkuBO.getEachDoseUnit() + "，");
        sb.append(recommendSkuBO.getUsageTime() + recommendSkuBO.getUsageMethod() + "，");
        if (Objects.nonNull(medicineCycle) && CharSequenceUtil.isNotEmpty(medicineCycleUnit)) {
            sb.append("疗程" + RecomBizUtil.subZeroAndDot(medicineCycle.toString()) + medicineCycleUnit);
        }
        return sb;
    }

    private List<Diagnosis> generateDiagnoses(List<PrescriptionRecomDiagnosis> recomDiagnoses, Integer diagnosisType) {
        return recomDiagnoses.stream()
                .filter(recomDiagnosis -> recomDiagnosis != null && Objects.equals(diagnosisType, recomDiagnosis.getRecomType()))
                .map(recomDiagnosis -> {
                    Diagnosis diagnosis = new Diagnosis();
                    diagnosis.setId(recomDiagnosis.getDiagnosisId());
                    diagnosis.setName(recomDiagnosis.getDiagnosisName());
                    return diagnosis;
                }).collect(Collectors.toList());
    }

    private void generateGb21Diagnoses(List<Diagnosis> diagnoses) {
        //诊断增加gb21DiagnosisName字段
        if(CollectionUtils.isNotEmpty(diagnoses)){
            Set<Long> diagnosesIds = diagnoses.stream().map(Diagnosis::getId).collect(Collectors.toSet());
            List<ChineseDiagnosis> chineseDiagnoses = chineseDiagnosisDao.findByIds(diagnosesIds);
            Map<Long,ChineseDiagnosis> chineseDiagnosisMap = chineseDiagnoses.stream().collect(Collectors.toMap(ChineseDiagnosis::getId, c -> c));
            diagnoses.forEach(s -> {
                s.setGb21DiagnosisName(chineseDiagnosisMap.get(s.getId()).getGb21Name());
            });
        }
    }

    @Override
    public List<MedicationSkuVO> intelligentRecommend(MedicationRecommendDTO medicationRecommendDTO) {
        log.info("开始智能推荐药品：intelligentRecommend args:{}", medicationRecommendDTO);
        long begin = System.currentTimeMillis();
        List<MedicationSkuVO> vos = new ArrayList<>();
        if (CollectionUtils.isEmpty(medicationRecommendDTO.getDiagnosisIds())) {
            log.info("诊断为空，返回空，智能推荐药品结束, 耗时：{}ms", (System.currentTimeMillis() - begin));
            return vos;
        }
        if (!CollectionUtils.isEmpty(medicationRecommendDTO.getSkuIds())
                && medicationRecommendDTO.getSkuIds().size() >= CommonConstant.MAX_SKU_NUM) {
            log.info("智能推荐药品结束, 耗时：{}ms, skuId.size>=5, 不继续推荐", (System.currentTimeMillis() - begin));
            return vos;
        }
        // 查询患者归属
        Integer agencyId = patientMapper.getPatientAgencyId(medicationRecommendDTO.getPatientId());
        log.info("患者agencyId={}", agencyId);

        // 根据诊断查询对应的推荐处方
        List<Long> recomIds = prescriptionRecomDiagnosisService
                .getRecomIdByDiagnosisIds(medicationRecommendDTO.getDiagnosisIds(), agencyId);
        if (CollectionUtils.isEmpty(recomIds)) {
            log.info("根据诊断及患者归属地未查询到推荐处方模板");
            return vos;
        }

        // 过滤完全不包含选中药品的处方  获取所有skuIds  过滤参数中已选中的药品
        Set<Long> skuIds = filterNotContainRecomIdsAndGetSkus(recomIds, medicationRecommendDTO.getSkuIds(), agencyId);

        // 筛选出前4个skuIds
        vos = filterTop4SkuIds(skuIds, agencyId);
        log.info("智能推荐药品结束, 耗时：{}ms, intelligentRecommend 出参：{}", (System.currentTimeMillis() - begin), vos);
        return vos;
    }

    @Override
    public List<Long> getAllEffectiveSkuIdsByAgencyId(Integer agencyId) {
        return agencyId == null ? new ArrayList<>()
                : prescriptionRecommendMapper.getAllEffectiveSkuIdsByAgencyId(agencyId);
    }

    @Override
    public List<SkuAmountVO> getAllSkuAmount(Set<Long> skuIds) {
        if (CollectionUtils.isEmpty(skuIds)) {
            return new ArrayList<>();
        }
        return prescriptionRecommendMapper.getAllSkuAmount(skuIds);
    }

    /**
     * 患者用药计划查询
     *
     * @param prescriptionType 处方类型:1西药处方，2中药处方，3线下处方
     * @param ucPatientId      患者id
     * @param ucDoctorId       医生id
     * @author liuqiuyi
     * @date 2022/6/16 19:24
     */
    @Override
    public MedicationPlanVO medicationPlan(Integer prescriptionType, Long ucPatientId, Long ucDoctorId, Long patientProfileId) {
        switch (prescriptionType) {
            case 1:
                return getWesternMedicinePlanVO(ucPatientId, ucDoctorId, patientProfileId);
            case 2:
                return getChineseMedicinePlanVO(ucPatientId, ucDoctorId, patientProfileId);
            case 3:
                return getOfflineMedicinePlanVO(ucPatientId, ucDoctorId, patientProfileId);
            default:
        }
        return new MedicationPlanVO();
    }

    /**
     * 获取线下处方的用药计划
     */
    private MedicationPlanVO getOfflineMedicinePlanVO(Long ucPatientId, Long ucDoctorId, Long patientProfileId) {
        MedicationPlanVO planVO = new MedicationPlanVO();
        // 1.获取最后一次线下处方
        DrMedicationRecomOffline medicationRecomOffline = medicationRecomOfflineService.getLastRecomByUcId(ucPatientId, ucDoctorId, patientProfileId);
        if (Objects.isNull(medicationRecomOffline)) {
            log.info("未获取到线下处方信息，ucPatientId={},ucDoctorId={}", ucPatientId, ucDoctorId);
            return planVO;
        }
        Long recommId = medicationRecomOffline.getId();
        // 2.获取处方详情
        List<MedicationRecomDetail> medicationRecomDetailList = medicationRecomDetailDao.findByRecommendIdAndPrescriptionType(recommId, 1);
        if (CollectionUtils.isEmpty(medicationRecomDetailList)) {
            log.info("根据处方id未获取到线下处方信息，recommId={}", recommId);
            return planVO;
        }
        // 获取处方药品
        List<MedicationPlanVO.OfflineMedicine> offlineMedicineDetails = medicationRecomDetailList.stream()
                .map(medicationRecomDetail -> new MedicationPlanVO.OfflineMedicine(medicationRecomDetail.getName())).collect(Collectors.toList());
        // 3.组装返回值
        planVO.setOfflineMedicineDetails(offlineMedicineDetails);
        planVO.setMedicineCycle(medicationRecomOffline.getMedicineCycle());
        planVO.setRecomId(recommId);
        if (Objects.nonNull(medicationRecomOffline.getPurchaseTime())) {
            Date purchaseTime = medicationRecomOffline.getPurchaseTime();
            planVO.setStartDate(purchaseTime);
            planVO.setEndDate(DateUtils.addDays(purchaseTime, medicationRecomOffline.getMedicineCycle()));
        }

        planVO.setUcPatientId(medicationRecomOffline.getUcPatientId());
        planVO.setPatientProfileId(medicationRecomOffline.getPatientProfileId());
        planVO.setPatientProfileCommonVO(recomUtil.selectAndGetPatientProfileCommonVO(medicationRecomOffline.getUcPatientId(), medicationRecomOffline.getPatientProfileId(), null));
        return planVO;
    }

    /**
     * 获取中药处方的用药计划
     */
    private MedicationPlanVO getChineseMedicinePlanVO(Long ucPatientId, Long ucDoctorId, Long patientProfileId){
        MedicationPlanVO planVO = new MedicationPlanVO();
        // 1.查询最后一次的中药用药推荐
        List<Integer> statusList = RecommendBuyMedicineStatusEnum.getStatusListByCode(RecommendBuyMedicineStatusEnum.BUY.getCode());
        MedicationRecom medicationRecom = medicationRecomMapper.getLastMedicationByUcDoctorIdAndUcPatientId(MedicationRecom.RECOM_TYPE_CHINESE, ucDoctorId, ucPatientId, statusList, patientProfileId);
        if (Objects.isNull(medicationRecom)) {
            log.info("根据医生id和患者id未找到最新的用药推荐！！请求参数为:ucPatientId={},ucDoctorId={}", ucPatientId, ucDoctorId);
            return planVO;
        }
        Long recomId = medicationRecom.getId();

        // 3.组装中药相关信息
        List<MedicineDetail> medicineDetails = JSONObject.parseArray(medicationRecom.getMedicineDetail(), MedicineDetail.class);
        Usage usage = JSONObject.parseObject(medicationRecom.getUsageDosage(), Usage.class);
        MedicationPlanVO.ChineseMedicineInfo chineseMedicineInfo = new MedicationPlanVO.ChineseMedicineInfo();
        chineseMedicineInfo.setDosageType(medicationRecom.getDosageType());
        chineseMedicineInfo.setMedicineDetailList(medicineDetails);
        if (Objects.nonNull(usage)) {
            chineseMedicineInfo.setMode(usage.getMode());
            chineseMedicineInfo.setPostsNum(usage.getPostsNum());
            chineseMedicineInfo.setTakeMode(usage.getTakeMode());
            chineseMedicineInfo.setTakeTime(usage.getTakeTime());
            chineseMedicineInfo.setCycle(usage.getCycle());
            chineseMedicineInfo.setCycleUnit(usage.getCycleUnit());
        }
        chineseMedicineInfo.setTaboo(medicationRecom.getTaboo());
        chineseMedicineInfo.setAdvice(medicationRecom.getAdvice());
        // 4.设置返回值
        planVO.setMedicineCycle(medicationRecom.getPostsNum());
        planVO.setRecomId(recomId);

        // 根据订单的完成时间设置中药的用药开始时间和结束时间
        Date completedTime = getChineseRecomOrderCompletedTime(recomId);
        if (Objects.nonNull(completedTime)) {
            // 用药开始时间，从签收第二天算起
            Date startDate = DateUtils.addDays(completedTime, 1);
            planVO.setStartDate(startDate);
            planVO.setEndDate(DateUtils.addDays(startDate, medicationRecom.getPostsNum()));
        }
        //中医协定方处理
        PrescriptionInstanceRelation relation = prescriptionInstanceRelationService.queryByInstanceId(recomId);
        if (ObjectUtil.isNotNull(relation) && ObjectUtil.equals(relation.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
            planVO.setInstanceBusinessType(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue());
            chineseMedicineInfo.setMedicineDetailList(Collections.EMPTY_LIST);
            planVO.setPrescriptionName(medicationRecom.getRecomName());
        }
        planVO.setChineseMedicineInfo(chineseMedicineInfo);

        planVO.setUcPatientId(medicationRecom.getUcPatientId());
        planVO.setPatientProfileId(medicationRecom.getPatientProfileId());
        planVO.setPatientProfileCommonVO(recomUtil.selectAndGetPatientProfileCommonVO(medicationRecom.getUcPatientId(), medicationRecom.getPatientProfileId(), null));
        return planVO;
    }

    /**
     * 获取中药处方的订单完成时间，如果有订单完成时间，表示已经签收，否者表示未签收。
     * 中药订单改造后，中药订单不在使用ehp.e_order表，而是mall_order.oms_order
     * 由于数据暂未迁移，所以查询中药订单需要查两次，新的没有再查旧的。
     *
     * @param recomId
     * @return {@link Date}
     */
    private Date getChineseRecomOrderCompletedTime(Long recomId){
        // 获取新中药处方订单信息
        // 根据处方id,调用商城的远程接口获取订单信息,这个接口正常只会有一个返回值
        List<OrderInfoDTO> orderInfoDtoList = mallOrderRemoteServicePlus.getOrderByPrescriptionId(recomId, MedicationRecom.RECOM_TYPE_CHINESE);
        if (CollectionUtils.isNotEmpty(orderInfoDtoList)) {
            OrderInfoDTO orderInfoDTO = orderInfoDtoList.get(0);
            if (OrderStatusEnum.FINISHED_SUB_FINISHED.getCode().equals(orderInfoDTO.getOrderSubStatusCode())) {
                return orderInfoDTO.getCompletedTime();
            }
            return null;
        }
        // 获取旧中药处方已签收订单信息
        OrderChineseRecomInfoVO chineseRecomInfo = b2cFeignClient.getOrderChineseRecomInfo(recomId);
        if (chineseRecomInfo != null) {
            return chineseRecomInfo.getCompletedTime();
        }
        return null;
    }

    /**
     * 获取西药处方用药计划
     */
    private MedicationPlanVO getWesternMedicinePlanVO(Long ucPatientId, Long ucDoctorId, Long patientProfileId){
        MedicationPlanVO medicationPlanVO = new MedicationPlanVO();

        //1.查询审核通过的已购买西药处方
        List<Integer> statusList = RecommendBuyMedicineStatusEnum.getStatusListByCode(RecommendBuyMedicineStatusEnum.BUY.getCode());
        MedicationRecom medicationRecom = medicationRecomMapper.getLastMedicationByUcDoctorIdAndUcPatientId(MedicationRecom.RECOM_TYPE_WESTERN, ucDoctorId, ucPatientId, statusList, patientProfileId);
        log.info("审核通过的已购买西药处方：{}", medicationRecom);
        if(Objects.isNull(medicationRecom)){
            log.info("该医生该患者无审核通过的已购买西药处方！！，ucPatientId:{}, ucDoctorId:{}", ucPatientId, ucDoctorId);
            return medicationPlanVO;
        }
        Long recomId = medicationRecom.getId();

        // 2.查询最新的用药提醒，获取处方id
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");
        AssistDrugRemind assistDrugRemind = Optional.ofNullable(assistDrugRemindRepository.findFirstByUcPatientIdAndUcDoctorIdAndRecomId(ucPatientId, ucDoctorId, recomId, sort))
                .orElse(new AssistDrugRemind());
        log.info("审核通过的已购买西药处方最新的用药提醒信息，请求参数为:ucPatientId={},ucDoctorId={},recomId={}", ucPatientId, ucDoctorId, recomId);

        // 3.根据处方id查询处方详情
        List<MedicationRecomDetail> medicationRecomDetailList = this.medicationRecomDetailDao.getDetailsByRecomId(recomId);
        //最大用药周期
        Integer maxDuration = medicationRecomDetailList.stream()
                .map(x -> RecomBizUtil.getDrugCycle(x.getDrugCycle(), x.getDrugCycleUnit()).intValue())
                .reduce(Integer::max).orElse(null);
        if (CollectionUtils.isEmpty(medicationRecomDetailList)) {
            log.info("根据处方id未查询到处方详情，请检查数据！！，处方id为：{}", recomId);
            return medicationPlanVO;
        }

        //4.处方药品统计
        // 查询患者归属
        Integer agencyId = patientMapper.getPatientAgencyId(medicationRecom.getPatientId());
        log.info("患者agencyId={}", agencyId);
        List<Long> skuIdList = medicationRecomDetailList.stream().map(MedicationRecomDetail::getSkuId).collect(Collectors.toList());
        // 处方特效药信息
        List<PrescriptionsStatistic> prescriptionsStatisticList = prescriptionsStatisticService
                .list(Wrappers.<PrescriptionsStatistic>lambdaQuery()
                        .in(PrescriptionsStatistic::getSkuId, skuIdList)
                        .eq(PrescriptionsStatistic::getAgencyId, agencyId));
        Map<Long, PrescriptionsStatistic> prescriptionsStatisticMap = prescriptionsStatisticList.stream().collect(Collectors.toMap(PrescriptionsStatistic::getSkuId, x -> x, (v1, v2) -> v2));
        log.info("处方特效药信息：{}", prescriptionsStatisticMap);

        // 5.组装返回值
        Map<Long, List<SkuLabelInfoVO>> skuLabelInfoVOMap = Maps.newHashMap();
        if (healthMallConfig.getRecommendAddToMallCart()) {
            skuLabelInfoVOMap.putAll(productBussinessRemoteApi.getSkuLabelInfo(skuIdList.stream().collect(Collectors.toSet()), Boolean.TRUE, agencyId.longValue()).getData());
        }
        List<PrescriptionItemVO> prescriptionItemVOList = PrescriptionItemVO.buildByMedicationRecomDetailList(medicationRecomDetailList, prescriptionsStatisticMap, skuLabelInfoVOMap);
        medicationPlanVO.setRecomId(recomId);
        //用药周期
        medicationPlanVO.setMedicineCycle(maxDuration);
        final Double duration = assistDrugRemind.getDuration();
        if (Objects.nonNull(duration)) {
            medicationPlanVO.setMedicineCycle(duration.intValue());
        }
        medicationPlanVO.setStartDate(assistDrugRemind.getStartAt());
        medicationPlanVO.setEndDate(assistDrugRemind.getDueAt());
        medicationPlanVO.setPrescriptionItemList(prescriptionItemVOList);
        medicationPlanVO.setTaboo(medicationRecom.getTaboo());
        medicationPlanVO.setAdvice(medicationRecom.getAdvice());
        medicationPlanVO.setUcPatientId(medicationRecom.getUcPatientId());
        medicationPlanVO.setPatientProfileId(medicationRecom.getPatientProfileId());
        medicationPlanVO.setPatientProfileCommonVO(recomUtil.selectAndGetPatientProfileCommonVO(medicationRecom.getUcPatientId(), medicationRecom.getPatientProfileId(), null));
        return medicationPlanVO;
    }

    private List<MedicationSkuVO> filterTop4SkuIds(Set<Long> skuIds, Integer agencyId) {
        List<PrescriptionsStatistic> finalSkus = new ArrayList<>();
        List<MedicationSkuVO> vos = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(skuIds)) {
            // 查询排名统计信息
            List<PrescriptionsStatistic> statistics = prescriptionsStatisticService
                    .list(Wrappers.<PrescriptionsStatistic>lambdaQuery()
                            .in(PrescriptionsStatistic::getSkuId, skuIds)
                            .eq(PrescriptionsStatistic::getAgencyId, agencyId));

            // 按排名排序 取前4
            finalSkus = statistics.stream()
                    .sorted(Comparator.comparing(PrescriptionsStatistic::getSort))
                    .collect(Collectors.toList());

            if (finalSkus.size() > CommonConstant.RECOMMEND_DRUG_NUM) {
                finalSkus = finalSkus.subList(0, CommonConstant.RECOMMEND_DRUG_NUM);
            }
        }
        // 拼接返回参数
        for (PrescriptionsStatistic sku : finalSkus) {
            MedicationSkuVO vo = new MedicationSkuVO()
                    .setSkuId(sku.getSkuId()).setName(sku.getSkuName())
                    .setSalePriceValue(sku.getPrice()).setIcon(sku.getSkuImage())
                    .setSpecialMedication(sku.getSpecialMedication() != 1)
                    .setSalePrice(new BigDecimal(sku.getPrice()).divide(new BigDecimal(100)))
                    .setMedicineAttributeId(sku.getSpecialMedication()).setSpec(sku.getSpec())
                    .setRecommendFlag(sku.getRecommendFlag()).setProductId(sku.getProductId())
                    .setQuantity(sku.getStock()).setCompany(sku.getCompany())
                    .setUsage(sku.getUsageDosage()).setRx(sku.getNmpaType()).setStatus(1);
            vos.add(vo);
        }
        return vos;
    }

    private Set<Long> filterNotContainRecomIdsAndGetSkus(List<Long> recomIds, List<Long> skuIds, Integer agencyId) {
        Set<Long> skuIdSet = new HashSet<>();
        // 查询出所有模板下的药品列表
        List<PrescriptionRecomDetail> details = prescriptionRecommendMapper.getAllDetailsByRecomIdList(recomIds);
        if (CollectionUtils.isEmpty(details)) {
            return skuIdSet;
        }
        // skus不为空时，过滤掉该模板的所有药品  同时过滤选中的药品
        List<PrescriptionRecomDetail> filterDetails = new ArrayList<>();
        // 标记一种状态：推荐处方中的所有值都在RP区，即过滤选中商品前有值 过滤后没有值  此时不要将过滤的加回来
        boolean flag = false;
        int size = 0;
        if (CollectionUtils.isNotEmpty(skuIds)) {
            // 根据recomId分组
            Map<Long, List<PrescriptionRecomDetail>> recomIdToDetailsMap = details.stream()
                    .collect(Collectors.groupingBy(PrescriptionRecomDetail::getPrescriptionRecomId));
            for (Map.Entry<Long, List<PrescriptionRecomDetail>> entry : recomIdToDetailsMap.entrySet()) {
                List<PrescriptionRecomDetail> value = entry.getValue();
                boolean b = value.stream().anyMatch(i -> skuIds.contains(i.getMedicineId()));
                if (!b) {
                    // 不包含时，过滤掉该模板的药品
                    details.removeAll(value);
                    // 添加到过滤的list 后续如果过滤完没有还得加回来
                    filterDetails.addAll(value);
                }
            }
            size = details.size();
            // 同时过滤选中的药品
            details = details.stream().filter(i -> !skuIds.contains(i.getMedicineId())).collect(Collectors.toList());

        }
        // 过滤掉无效药品并去重得到最终sku   当为作废状态，或者中药，或者无效,或者药房归属不对时排除掉
        skuIdSet = filterNotEffective(details, agencyId);
        // 标记一种状态：推荐处方中的所有值都在RP区，即过滤选中商品前有值 过滤后没有值   此时不要将过滤的加回来
        flag = size > 0 && skuIdSet.size() == 0;

        // 当推荐筛选后为空时， 把过滤掉的都加回来再处理  当flag=true时不用将过滤的加回来
        if (CollectionUtils.isEmpty(skuIdSet) && !CollectionUtils.isEmpty(filterDetails) && !flag) {
            // 过滤无效药品
            skuIdSet = filterNotEffective(filterDetails, agencyId);
        }
        return skuIdSet;
    }

    private Set<Long> filterNotEffective(List<PrescriptionRecomDetail> details, Integer agencyId) {
        return details.stream()
                .filter(i -> PrescriptionRecomContant.NORMAL_PRESCRIPTION.equals(i.getInvalid())
                        && PrescriptionRecomContant.RECOM_TYPE_WESTERN.equals(i.getRecomType())
                        && PrescriptionRecomContant.EFFECTIVE_PRESCRIPTION.equals(i.getEffective())
                        && (AgencyContant.ALL_AGENCY.equals(i.getAgencyId()) || i.getAgencyId().equals(agencyId)))
                .map(PrescriptionRecomDetail::getMedicineId).collect(Collectors.toSet());
    }


    @Override
    public List<MallPrescriptionDTO> getChinesePrescriptionByIds(Set<Long> ids) {
        if(CollectionUtils.isEmpty(ids)){
            return Lists.newArrayList();
        }
        List<MallPrescriptionVO> mallPrescriptionVOList = medicationRecomMapper.getMallRecomByRecomIds(ids);

        fillExtraInfo(mallPrescriptionVOList, ids);

        if(CollectionUtils.isEmpty(mallPrescriptionVOList)){
            return Lists.newArrayList();
        }
        List<MallPrescriptionDTO> mallChinesePrescriptionDTOList = BeanUtil.copyToList(mallPrescriptionVOList, MallPrescriptionDTO.class);
        List<MallPrescriptionDetailVO> mallPrescriptionDetailList = medicationRecomDetailMapper.getMallRecomDetailVOsByRecomIds(ids);
        List<MallPrescriptionDTO.MallChinesePrescriptionMedicationDTO> medicationDTOList = BeanUtil.copyToList(mallPrescriptionDetailList, MallPrescriptionDTO.MallChinesePrescriptionMedicationDTO.class);
        //转为 map
        Map<Long, List<MallPrescriptionDTO.MallChinesePrescriptionMedicationDTO>> medicationMap = medicationDTOList.stream().collect(Collectors.groupingBy(MallPrescriptionDTO.MallChinesePrescriptionMedicationDTO::getPrescriptionId));
        mallChinesePrescriptionDTOList.forEach(mallPrescriptionDTO -> {
            if (mallPrescriptionDTO.getRecomType() == MallPrescriptionDTO.CHINESE_PRESCRIPTION_TYPE) {
                List<MallPrescriptionDTO.MallChinesePrescriptionMedicationDTO> mallChinesePrescriptionMedicationDTOList = medicationMap.get(mallPrescriptionDTO.getPrescriptionId());
                //中药详情 单位转为毫克，便于商城计算价格
                mallChinesePrescriptionMedicationDTOList.forEach(mallChinesePrescriptionMedicationDTO -> {
                    mallChinesePrescriptionMedicationDTO.setQuantity(mallChinesePrescriptionMedicationDTO.getQuantity() * 10);
                });
                mallPrescriptionDTO.setMedicationList(mallChinesePrescriptionMedicationDTOList);
            } else if (mallPrescriptionDTO.getRecomType() == MallPrescriptionDTO.WESTERN_PRESCRIPTION_TYPE) {
                List<MallPrescriptionDTO.MallChinesePrescriptionMedicationDTO> mallChinesePrescriptionMedicationDTOList = medicationMap.get(mallPrescriptionDTO.getPrescriptionId());
                List<MallPrescriptionDTO.MallPrescriptionSkuDTO> mallPrescriptionSkuDTOList = Lists.newArrayList();
                for (MallPrescriptionDTO.MallChinesePrescriptionMedicationDTO mallChinesePrescriptionMedicationDTO : mallChinesePrescriptionMedicationDTOList) {
                    MallPrescriptionDTO.MallPrescriptionSkuDTO mallPrescriptionSkuDTO = new MallPrescriptionDTO.MallPrescriptionSkuDTO();
                    mallPrescriptionSkuDTO.setPrescriptionId(mallChinesePrescriptionMedicationDTO.getPrescriptionId());
                    mallPrescriptionSkuDTO.setSkuId(mallChinesePrescriptionMedicationDTO.getMedicineId());
                    mallPrescriptionSkuDTO.setName(mallChinesePrescriptionMedicationDTO.getName());
                    mallPrescriptionSkuDTO.setSalePrice(mallChinesePrescriptionMedicationDTO.getSalePrice());
                    mallPrescriptionSkuDTO.setQuantity(mallChinesePrescriptionMedicationDTO.getQuantity());
                    mallPrescriptionSkuDTOList.add(mallPrescriptionSkuDTO);
                }
                mallPrescriptionDTO.setSkuList(mallPrescriptionSkuDTOList);
            }
        });
        return mallChinesePrescriptionDTOList;
    }

    private void fillExtraInfo(List<MallPrescriptionVO> mallPrescriptionVOList, Set<Long> recomIds) {
        Map<Long, PrescriptionSimpleInstanceBO> prescriptionSimpleInstanceBOMap = prescriptionInstanceRelationService.querySimpleByInstanceId(new ArrayList<>(recomIds));
        if (CollUtil.isNotEmpty(mallPrescriptionVOList) && MapUtil.isNotEmpty(prescriptionSimpleInstanceBOMap)) {
            List<String> prescriptionSnList = prescriptionSimpleInstanceBOMap.values().stream().map(PrescriptionSimpleInstanceBO::getPrescriptionSn).collect(Collectors.toList());
            List<ChinesePrescriptionInfoEntity> chinesePrescriptionInfoEntityList = chinesePrescriptionInfoService.queryByPrescriptionSnList(prescriptionSnList);
            Map<String, ChinesePrescriptionInfoEntity> chinesePrescriptionInfoEntityMap = chinesePrescriptionInfoEntityList.stream().collect(Collectors.toMap(ChinesePrescriptionInfoEntity::getPrescriptionSn, Function.identity()));
            mallPrescriptionVOList.forEach(mallPrescriptionVO -> {
                PrescriptionSimpleInstanceBO prescriptionSimpleInstanceBO = prescriptionSimpleInstanceBOMap.get(mallPrescriptionVO.getPrescriptionId());
                if (null != prescriptionSimpleInstanceBO) {
                    mallPrescriptionVO.setBusinessType(Optional.of(prescriptionSimpleInstanceBO).map(PrescriptionSimpleInstanceBO::getInstanceBusinessType).orElse(0));
                    mallPrescriptionVO.setPrescriptionName(Optional.of(prescriptionSimpleInstanceBO).map(PrescriptionSimpleInstanceBO::getPrescriptionName).orElse(CharSequenceUtil.EMPTY));
                    mallPrescriptionVO.setPrescriptionSn(Optional.of(prescriptionSimpleInstanceBO).map(PrescriptionSimpleInstanceBO::getPrescriptionSn).orElse(CharSequenceUtil.EMPTY));
                    mallPrescriptionVO.setAgreementPrice(Objects.nonNull(chinesePrescriptionInfoEntityMap.get(prescriptionSimpleInstanceBO.getPrescriptionSn())) ? chinesePrescriptionInfoEntityMap.get(prescriptionSimpleInstanceBO.getPrescriptionSn()).getPrice() : 0L);
                }
            });
        }
    }

    @Override
    public List<MallPrescriptionDTO> getWesternPrescriptionByIds(Set<Long> ids) {
        if(CollectionUtils.isEmpty(ids)){
            return Lists.newArrayList();
        }
        List<MallPrescriptionVO> mallPrescriptionVOList = medicationRecomMapper.getMallRecomByRecomIds(ids);

        if(CollectionUtils.isEmpty(mallPrescriptionVOList)){
            log.info("未查询到处方id：{}", ids);
            return Lists.newArrayList();
        }
        List<MallPrescriptionDTO> mallPrescriptionDTOList = BeanUtil.copyToList(mallPrescriptionVOList, MallPrescriptionDTO.class);
        List<MallPrescriptionDetailVO> mallPrescriptionDetailList = medicationRecomDetailMapper.getMallRecomDetailVOsByRecomIds(ids);
        List<MallPrescriptionDTO.MallPrescriptionSkuDTO> skuDTOList = BeanUtil.copyToList(mallPrescriptionDetailList, MallPrescriptionDTO.MallPrescriptionSkuDTO.class);
        //转为 map
        Map<Long, List<MallPrescriptionDTO.MallPrescriptionSkuDTO>> skuMap = skuDTOList.stream().collect(Collectors.groupingBy(MallPrescriptionDTO.MallPrescriptionSkuDTO::getPrescriptionId));
        mallPrescriptionDTOList.forEach(mallPrescriptionDTO -> {
            mallPrescriptionDTO.setSkuList(skuMap.get(mallPrescriptionDTO.getPrescriptionId()));
        });
        return mallPrescriptionDTOList;
    }


    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updatePrescription(Set<Long> ids, Integer status) {
        log.info("更新处方状态 ids：{}， status：{}", ids, status);
        if(CollectionUtils.isEmpty(ids)){
            log.error("处方ID为空");
        }
        List<Integer> collect = Arrays.stream(RecommendBuyMedicineStatusEnum.values()).collect(Collectors.toSet()).stream().map(RecommendBuyMedicineStatusEnum::getCode).collect(Collectors.toList());
        if (!collect.contains(status)){
            throw new BusinessException(-1, "处方状态异常！禁止更新");
        }
        medicationRecomMapper.updatePrescriptionStatus(ids, status);
        if (ObjectUtil.equals(status, 1)) {
            //更新协定方实例购买状态
            prescriptionInstanceRelationService.updateBuyStateByInstanceIdList(ids);
        }
        //如果是协定方取消订单，检查协定方模板是否修改，重新更新价格
        if (ObjectUtil.equals(status, 0)) {
            try {
                prescriptionInstanceRelationService.updatePrescriptionInstanceByInstanceIds(ids);
            } catch (Exception e) {
                log.error("协定方取消订单重新更新实例信息异常e:{}", e);
            }
        }
    }

    @Override
    @Deprecated
    public RecommendPrescriptionVO getSuggestWestern(PrescriptionRecommendSumQueryVO queryVO) {
        List<RecommendPrescriptionVO> suggestWesternList = getSuggestWesternList(queryVO, false);
        if (CollUtil.isNotEmpty(suggestWesternList)) {
            return suggestWesternList.stream().max(Comparator.comparingInt(RecommendPrescriptionVO::getSuggestWeight)).orElse(new RecommendPrescriptionVO());
        } else {
            return null;
        }
    }

    @Override
    @Deprecated
    public List<RecommendPrescriptionVO> getSuggestWesternList(PrescriptionRecommendSumQueryVO queryVO, boolean isMainDiagnosis) {
        if (Objects.equals(switchFlag, YesNoEnum.NO.getValue())) {
            return Lists.newArrayList();
        }
        List<Diagnosis> diagnoses = queryVO.getDiagnoses();
        if (CollUtil.isNotEmpty(diagnoses) && isMainDiagnosis) {
            diagnoses = Collections.singletonList(queryVO.getDiagnoses().get(0));
        }

        List<Long> diagnosisIdList = new ArrayList<>(diagnoses.size());
        if (CollectionUtils.isNotEmpty(diagnoses)) {
            for (Diagnosis diagnosis : diagnoses) {
                BeanValidatorUtil.check(diagnosis);
            }
            // 升级了最新的icd10诊断，由于之前是按照id查询，现在需要按照新老版本的id查询一起进行查询
            Set<String> allDiagnosesList = diagnoses.stream().map(Diagnosis::getName).collect(Collectors.toSet());
            if (CollectionUtils.isNotEmpty(allDiagnosesList)) {
                List<DrStandardDiagnosis> standardDiagnosisList = drDiagnosisService.queryAllByName(allDiagnosesList);
                diagnosisIdList = standardDiagnosisList.stream().map(DrStandardDiagnosis::getId).collect(Collectors.toList());
            }
        }
        if (CollectionUtils.isEmpty(diagnosisIdList)) {
            return Lists.newArrayList();
        }

        List<Integer> agencyIdList = new ArrayList<>();
        agencyIdList.add(AgencyContant.ALL_AGENCY);
        // 获取医生互联网医院id
        Integer agencyId = getDoctorAgencyId(queryVO.getDoctorId());
        agencyIdList.add(agencyId);

        List<RecommendPrescriptionVO> voList = prescriptionRecommendMapper.getSuggestWesternPrescriptionRecom(diagnosisIdList, agencyIdList, ChineseConstant.WESTERN,null);
        if (CollectionUtils.isEmpty(voList)) {
            return Lists.newArrayList();
        }

        generateRecommentPrescriptions(voList, agencyId, 0, 10,Boolean.TRUE);
        if (CollectionUtils.isEmpty(voList)) {
            return Lists.newArrayList();
        }

        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        CompletableFuture<String> fillCompletedCourseFuture = CompletableFuture.supplyAsync(() -> {
            RequestContextHolder.setRequestAttributes(requestAttributes);
            return fillCompletedCourse(voList, queryVO.getPatientId());
        });

        fillDoctorUseNum(voList);
        fillEffectivenessForRecommendPrescriptionVO(voList);
        fillCompletedCourseFuture.join();
        return this.sortBySuggestWeightWithRecommendPrescriptionVO(voList);
    }

    /**
     * 推荐处方使用校验
     *
     * @param prescriptionSn
     */
    @Override
    public void checkUsePrescription(String prescriptionSn) {
        if (StrUtil.isEmpty(prescriptionSn)) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "推荐处方已失效,请重新选择");
        }
        PrescriptionRecom pr = prescriptionRecommendMapper.getPrescriptionRecomByPrescriptionSn(prescriptionSn);
        if (ObjectUtil.isNull(pr)) {
            throw new BusinessException(BaseExceptionCodes.FAILED, "推荐处方不存在");
        }
        if (ObjectUtil.equals(pr.getInvalid(), 1)) {
            checkPrescriptionRecomAssociation(pr);
            throw new BusinessException(BaseExceptionCodes.FAILED, "推荐处方已下架,请重新开方");
        }
        if (ObjectUtil.equals(pr.getEffective(), 0)) {
            checkPrescriptionRecomAssociation(pr);
            throw new BusinessException(BaseExceptionCodes.FAILED, "推荐处方已失效,请重新开方");
        }
    }

    private void checkPrescriptionRecomAssociation(PrescriptionRecom pr) {
        String version = RequestContextHolderUtil.getRequest().getHeader("_v");
        if (StrUtil.isNotEmpty(pr.getAssociatedBusinessId()) && VersionUtil.compareVersion(checkVersion, version) <= 0) {
            PrescriptionRecom prescriptionRecom = prescriptionRecommendMapper.getPresRecomInfoById(Long.valueOf(pr.getAssociatedBusinessId()));
            if (prescriptionRecom != null && ObjectUtil.equals(prescriptionRecom.getInvalid(), 0) && ObjectUtil.equals(prescriptionRecom.getEffective(), 1)) {
                throw new BusinessException(-20240306, pr.getAssociatedBusinessId());
            }
        }
    }

    /**
     * 获取推荐处方详情消息
     *
     * @param prescriptionSn
     * @return
     */
    @Override
    public PrescriptionRecommendedDetailVO recommendedPrescriptionDetail(String prescriptionSn, Long patientId, PrescriptionBusinessRelation.UsageDosage usageDosage) {
        PrescriptionRecomEntity prescriptionRecomEntity = prescriptionRecommendMapper.selectOne(new LambdaQueryWrapper<PrescriptionRecomEntity>().eq(PrescriptionRecomEntity::getPrescriptionSn, prescriptionSn));
        if (ObjectUtil.isNull(prescriptionRecomEntity)) {
            log.warn("推荐处方不存在,prescriptionSn:{}", prescriptionSn);
            return null;
        }
        if (ObjectUtil.notEqual(prescriptionRecomEntity.getEffective(), PrescriptionEfficientStatusEnum.EFFECTIVE.getValue())) {
            log.warn("推荐处方已失效,prescriptionSn:{}", prescriptionSn);
            return null;
        }
        if (ObjectUtil.notEqual(prescriptionRecomEntity.getInvalid(), 0)) {
            log.warn("推荐处方已作废,prescriptionSn:{}", prescriptionSn);
            return null;
        }
        //诊断信息
        List<PrescriptionRecomDiagnosis> diagnosisList = prescriptionRecommendMapper.getDiagnosesByRecomId(prescriptionRecomEntity.getId());
        //推荐处方明细
        List<PrescriptionRecomDetailEntity> recomDetailEntityList = prescriptionRecomDetailService.getByPrescriptionRecomId(prescriptionRecomEntity.getId());
        List<PrescriptionRecommendedDetailVO.RecommendedDetailVO> recommendedDetailVOList = Lists.newArrayList();
        Long price = 0L;
        if (CollectionUtils.isNotEmpty(recomDetailEntityList)) {
            MedicineDetailReq req = MedicineDetailReq.builder()
                    .recommendSkuInfoList(recomDetailEntityList.stream().map(s -> RecommendSkuInfo.builder().skuCode(s.getMedicineCode()).build()).collect(Collectors.toList()))
                    .needQueryUsage(Boolean.TRUE)
                    .allowQueryLabelInfo(Boolean.TRUE)
                    .enableCompatibleOld(Boolean.TRUE)
                    .agencyId(prescriptionRecomEntity.getAgencyId().longValue())
                    .build();
            List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(req);
            Map<String, List<MedicineDetailInfoVO>> skuCodeDetailInfoMap = medicineDetailInfoVOS.stream().collect(Collectors.groupingBy(MedicineDetailInfoVO::getSkuCode));
            Map<String, List<MedicineDetailInfoVO>> oldSkuCodeDetailInfoMap = medicineDetailInfoVOS.stream().collect(Collectors.groupingBy(MedicineDetailInfoVO::getOldSkuCode));
            if (CollectionUtils.isNotEmpty(medicineDetailInfoVOS)) {
                for (PrescriptionRecomDetailEntity prescriptionRecomDetail : recomDetailEntityList) {
                    List<MedicineDetailInfoVO> detailInfoVO = skuCodeDetailInfoMap.get(prescriptionRecomDetail.getMedicineCode());
                    if (CollectionUtils.isEmpty(detailInfoVO)) {
                        detailInfoVO = oldSkuCodeDetailInfoMap.get(prescriptionRecomDetail.getMedicineCode());
                    }
                    if (CollectionUtils.isEmpty(detailInfoVO)) {
                        continue;
                    }
                    MedicineDetailInfoVO medicineDetailInfoVO = detailInfoVO.iterator().next();
                    PrescriptionRecommendedDetailVO.RecommendedDetailVO recommendedDetailVO = PrescriptionRecommendedDetailVO.RecommendedDetailVO.builder()
                            .skuId(medicineDetailInfoVO.getSkuId())
                            .skuCode(medicineDetailInfoVO.getSkuCode())
                            .skuName(medicineDetailInfoVO.getSkuName())
                            .quantity(prescriptionRecomDetail.getMedicineNum())
                            .price(BigDecimalUtil.F2Y(medicineDetailInfoVO.getPrice()))
                            .imageUrl(medicineDetailInfoVO.getImageUrl())
                            .productType(medicineDetailInfoVO.getSkuType())
                            .usageDetailVO(Objects.nonNull(medicineDetailInfoVO.getUsageDetailVO()) ? BeanUtil.copyProperties(medicineDetailInfoVO.getUsageDetailVO(), MedicineUsageDetailVO.class) : null)
                            .skuLabelInfoVOList(CollectionUtils.isNotEmpty(medicineDetailInfoVO.getSkuLabelInfoVOList()) ? BeanUtil.copyToList(medicineDetailInfoVO.getSkuLabelInfoVOList(), com.drstrong.health.common.vo.prescription.SkuLabelInfoVO.class) : null)
                            .build();
                    PrescriptionRecomUsageBO usagesEntity = null;
                    if (StrUtil.isNotEmpty(prescriptionRecomDetail.getUsagesJson())) {
                        usagesEntity = JSONUtil.toBean(prescriptionRecomDetail.getUsagesJson(), PrescriptionRecomUsageBO.class);
                        usagesEntity.getUsages().replace("每1日", "每日");
                    }
                    if (Objects.nonNull(usagesEntity) && Objects.nonNull(recommendedDetailVO.getUsageDetailVO())) {
                        recommendedDetailVO.getUsageDetailVO().setEachDosageCount(usagesEntity.getEachDosageCount());
                        recommendedDetailVO.getUsageDetailVO().setEachDoseUnit(usagesEntity.getEachDoseUnit());
                        recommendedDetailVO.getUsageDetailVO().setUsageTime(usagesEntity.getUsageTime());
                        recommendedDetailVO.getUsageDetailVO().setUsageMethod(usagesEntity.getUsageMethod());
                        recommendedDetailVO.getUsageDetailVO().setDosageCycle(new BigDecimal(usagesEntity.getDosageCycle()).intValue());
                        recommendedDetailVO.getUsageDetailVO().setDosageCycleUnit(usagesEntity.getDosageCycleUnit());
                        recommendedDetailVO.getUsageDetailVO().setMedicationCycle(new BigDecimal(usagesEntity.getDrugCycle()).intValue());
                        recommendedDetailVO.getUsageDetailVO().setMedicationCycleUnit(usagesEntity.getDrugCycleUnit());
                        recommendedDetailVO.getUsageDetailVO().setPackingUnit(usagesEntity.getQuantityUnit());
                        recommendedDetailVO.getUsageDetailVO().setPackingUnitLimit(usagesEntity.getEachDoseUnit());
                    }
                    recommendedDetailVO.setUsageInfo(Objects.nonNull(usagesEntity) ? usagesEntity.getUsages() : recommendedMedicineServiceImpl.getUsageInfo(recommendedDetailVO.getUsageDetailVO(), usageDosage, null));
                    recommendedDetailVOList.add(recommendedDetailVO);
                    price += medicineDetailInfoVO.getPrice() * prescriptionRecomDetail.getMedicineNum();
                }
            }
        }
        //推荐处方有效率
        EffectiveRateVO effectiveRateVO = null;
        try {
            effectiveRateVO = adsHuihuiEffectResultStatService.selectRecommendEffectiveRate(prescriptionSn, recommendedDetailVOList, Lists.newArrayList());
        } catch (Exception e) {
            log.error("获取药品有效率失败", e);
        }
        PrescriptionRecommendedDetailVO recommendedDetailVO = PrescriptionRecommendedDetailVO.builder()
                .businessName(prescriptionRecomEntity.getName())
                .businessCode(prescriptionRecomEntity.getPrescriptionSn())
                .prescriptionBusinessType(PrescriptionRelationBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue())
                .price(BigDecimalUtil.F2Y(price))
                .totalPrice(BigDecimalUtil.F2Y(price))
                .agencyId(prescriptionRecomEntity.getAgencyId())
                .sourceType(prescriptionRecomEntity.getPrescriptionSource())
                .chineseDiagnoses(buildDiagnosisVOList(diagnosisList, DiagnosisConstant.CHINESE_DIAGNOSIS))
                .westernDiagnoses(buildDiagnosisVOList(diagnosisList, DiagnosisConstant.DIAGNOSIS))
                .recommendedDetailVOList(recommendedDetailVOList)
                .frequency(prescriptionRecomEntity.getFrequency() + prescriptionRecomEntity.getBaseFrequencyNum())
                .doctorUseNum(prescriptionRecommendHandler.getDoctorUseNum(prescriptionRecomEntity.getId(), prescriptionRecomEntity.getDoctorUseNum()))
                .effectiveRate(prescriptionRecommendHandler.getEffectivenessByPrescriptionSn(prescriptionSn))
                .recomReason(prescriptionRecomEntity.getRecomReason())
                .singleTreatmentDays(prescriptionRecomEntity.getSingleTreatmentDays())
                .suggestionCycleStr(RecommendPrescriptionUtils.getSuggestionCycleStr(prescriptionRecomEntity.getSuggestionCycleBegin(), prescriptionRecomEntity.getSuggestionCycleEnd()))
                .invalid(prescriptionRecomEntity.getInvalid())
                .diagnosisSpecialType((recommendedDiagnosisSpecialList.contains(prescriptionRecomEntity.getPrescriptionSn())) ? 1 : 0)
                .syndromeSpecialType((recommendedSyndromeSpecialList.contains(prescriptionRecomEntity.getPrescriptionSn())) ? 1 : 0)
                .effectiveRateVO(effectiveRateVO)
                .build();
        //医生信息
        if (Objects.nonNull(prescriptionRecomEntity.getDoctorId()) && prescriptionRecomEntity.getDoctorId() != 0) {
            DoctorVO doctorVO = doctorFacadePlus.selectByDoctorId(prescriptionRecomEntity.getDoctorId());
            if (Objects.nonNull(doctorVO)) {
                recommendedDetailVO.setDoctorName(doctorVO.getName());
                recommendedDetailVO.setTitle(doctorVO.getAcademicTitle());
                recommendedDetailVO.setHospitalName(doctorVO.getHospitalName());
            }
        }
        //查询患者服用记录
        if (Objects.nonNull(patientId) && ObjectUtil.notEqual(0L, patientId)) {
            PageResult<RecommendPrescriptionVO> result = getSuggestWesternServiceRecord(new PageRequestDTO(), prescriptionRecomEntity.getId(), patientId);
            recommendedDetailVO.setCompletedCourse(Objects.nonNull(result) ? String.valueOf(result.getTotalCount()) : "0");
        }
        // 特殊配置，不然走老逻辑
        if (!recommendCommonConfig.getRecommendMedicationDiagnosisVisibleSetting()) {
            // 诊断不带入
            recommendedDetailVO.setDiagnosisSpecialType(1);
        }
        if (!recommendCommonConfig.getRecommendMedicationChineseDiagnosisVisibleSetting()) {
            // 证型不带入
            recommendedDetailVO.setSyndromeSpecialType(1);
        }
        return recommendedDetailVO;
    }

    /**
     * 批量获取推荐处方详情消息
     *
     * @return 处方详情列表
     */
    @Override
    public List<PrescriptionRecommendedDetailVO> recommendedPrescriptionDetailList(List<String> prescriptionSnList) {
        if (CollectionUtils.isEmpty(prescriptionSnList)) {
            return Lists.newArrayList();
        }

        // 批量查询推荐处方实体
        List<PrescriptionRecomEntity> prescriptionRecomEntities = prescriptionRecommendMapper.selectList(
                new LambdaQueryWrapper<PrescriptionRecomEntity>().in(PrescriptionRecomEntity::getPrescriptionSn, prescriptionSnList));

        if (CollectionUtils.isEmpty(prescriptionRecomEntities)) {
            log.warn("未找到任何推荐处方, prescriptionSns: {}", prescriptionSnList);
            return Lists.newArrayList();
        }

        // 过滤有效且未作废的处方
        Map<String, PrescriptionRecomEntity> validPrescriptionMap = prescriptionRecomEntities.stream()
                .filter(entity -> PrescriptionEfficientStatusEnum.EFFECTIVE.getValue().equals(entity.getEffective()))
                .filter(entity -> ObjectUtil.equal(entity.getInvalid(), PrescriptionRecomContant.NORMAL_PRESCRIPTION))
                .collect(Collectors.toMap(PrescriptionRecomEntity::getPrescriptionSn, Function.identity()));

        List<Long> recomIds = validPrescriptionMap.values().stream().map(PrescriptionRecomEntity::getId).collect(Collectors.toList());

        // 批量查询诊断信息
        Map<Long, List<PrescriptionRecomDiagnosis>> diagnosisMap = Maps.newHashMap();
        if (CollectionUtils.isNotEmpty(recomIds)) {
            diagnosisMap = prescriptionRecommendMapper.getDiagnosesByRecomIdList(recomIds).stream().collect(Collectors.groupingBy(PrescriptionRecomDiagnosis::getPrescriptionRecomId));
        }

        // 批量查询处方明细
        Map<Long, List<PrescriptionRecomDetailEntity>> recomDetailMap = prescriptionRecomDetailService.getByPrescriptionRecomIds(recomIds).stream()
                .collect(Collectors.groupingBy(PrescriptionRecomDetailEntity::getPrescriptionRecomId));

        // 收集所有药品编码
        Set<String> medicineCodes = recomDetailMap.values().stream()
                .flatMap(List::stream)
                .map(PrescriptionRecomDetailEntity::getMedicineCode)
                .collect(Collectors.toSet());

        // 批量查询药品详情
        Map<String, MedicineDetailInfoVO> medicineDetailMap = Maps.newHashMap();
        if (CollectionUtils.isNotEmpty(medicineCodes)) {
            MedicineDetailReq req = MedicineDetailReq.builder()
                    .recommendSkuInfoList(medicineCodes.stream().map(code -> RecommendSkuInfo.builder().skuCode(code).build()).collect(Collectors.toList()))
                    .needQueryUsage(Boolean.TRUE)
                    .allowQueryLabelInfo(Boolean.TRUE)
                    .enableCompatibleOld(Boolean.TRUE)
                    .agencyId(validPrescriptionMap.values().iterator().next().getAgencyId().longValue())
                    .build();
            List<MedicineDetailInfoVO> medicineDetailInfoVOList = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(req);
            medicineDetailMap = medicineDetailInfoVOList.stream()
                    .collect(Collectors.toMap(vo -> vo.getSkuCode() != null ? vo.getSkuCode() : vo.getOldSkuCode(), Function.identity(), (v1, v2) -> v1));
        }

        // 构建结果列表
        List<PrescriptionRecommendedDetailVO> result = new ArrayList<>();
        for (String prescriptionSn : prescriptionSnList) {
            PrescriptionRecomEntity entity = validPrescriptionMap.get(prescriptionSn);
            if (entity == null) {
                continue; // 跳过无效处方
            }

            List<PrescriptionRecomDiagnosis> diagnosisList = diagnosisMap.getOrDefault(entity.getId(), Collections.emptyList());
            List<PrescriptionRecomDetailEntity> detailEntities = recomDetailMap.getOrDefault(entity.getId(), Collections.emptyList());

            List<PrescriptionRecommendedDetailVO.RecommendedDetailVO> recommendedDetailVOList = new ArrayList<>();
            long price = 0L;

            for (PrescriptionRecomDetailEntity detail : detailEntities) {
                MedicineDetailInfoVO medicineDetail = medicineDetailMap.get(detail.getMedicineCode());
                if (ObjectUtil.isNull(medicineDetail)) {
                    continue;
                }

                PrescriptionRecommendedDetailVO.RecommendedDetailVO detailVO = buildRecommendedDetailVO(detail, medicineDetail);
                recommendedDetailVOList.add(detailVO);
                price += medicineDetail.getPrice() * detail.getMedicineNum();
            }

            // 构建处方详情对象
            PrescriptionRecommendedDetailVO detailVO = buildPrescriptionRecommendedDetailVO(entity, diagnosisList, recommendedDetailVOList, price);
            result.add(detailVO);
        }

        return result;
    }

    private PrescriptionRecommendedDetailVO.RecommendedDetailVO buildRecommendedDetailVO(PrescriptionRecomDetailEntity detail, MedicineDetailInfoVO medicineDetail) {
        PrescriptionRecommendedDetailVO.RecommendedDetailVO detailVO = PrescriptionRecommendedDetailVO.RecommendedDetailVO.builder()
                .skuId(medicineDetail.getSkuId())
                .skuCode(medicineDetail.getSkuCode())
                .skuName(medicineDetail.getSkuName())
                .quantity(detail.getMedicineNum())
                .price(BigDecimalUtil.F2Y(medicineDetail.getPrice()))
                .imageUrl(medicineDetail.getImageUrl())
                .productType(medicineDetail.getSkuType())
                .usageDetailVO(BeanUtil.copyProperties(medicineDetail.getUsageDetailVO(), MedicineUsageDetailVO.class))
                .skuLabelInfoVOList(BeanUtil.copyToList(medicineDetail.getSkuLabelInfoVOList(), com.drstrong.health.common.vo.prescription.SkuLabelInfoVO.class))
                .build();

        // 处理用法用量信息
        PrescriptionRecomUsageBO usagesEntity = null;
        if (StrUtil.isNotEmpty(detail.getUsagesJson())) {
            usagesEntity = JSONUtil.toBean(detail.getUsagesJson(), PrescriptionRecomUsageBO.class);
            usagesEntity.getUsages().replace("每1日", "每日");
        }
        if (usagesEntity != null && detailVO.getUsageDetailVO() != null) {
            detailVO.getUsageDetailVO().setEachDosageCount(usagesEntity.getEachDosageCount());
            detailVO.getUsageDetailVO().setEachDoseUnit(usagesEntity.getEachDoseUnit());
            detailVO.getUsageDetailVO().setUsageTime(usagesEntity.getUsageTime());
            detailVO.getUsageDetailVO().setUsageMethod(usagesEntity.getUsageMethod());
            detailVO.getUsageDetailVO().setDosageCycle(new BigDecimal(usagesEntity.getDosageCycle()).intValue());
            detailVO.getUsageDetailVO().setDosageCycleUnit(usagesEntity.getDosageCycleUnit());
            detailVO.getUsageDetailVO().setMedicationCycle(new BigDecimal(usagesEntity.getDrugCycle()).intValue());
            detailVO.getUsageDetailVO().setMedicationCycleUnit(usagesEntity.getDrugCycleUnit());
            detailVO.getUsageDetailVO().setPackingUnit(usagesEntity.getQuantityUnit());
            detailVO.getUsageDetailVO().setPackingUnitLimit(usagesEntity.getEachDoseUnit());
        }
        detailVO.setUsageInfo(usagesEntity != null ? usagesEntity.getUsages() : recommendedMedicineServiceImpl.getUsageInfo(detailVO.getUsageDetailVO(), null, null));
        return detailVO;
    }

    private PrescriptionRecommendedDetailVO buildPrescriptionRecommendedDetailVO(PrescriptionRecomEntity prescriptionRecomEntity, List<PrescriptionRecomDiagnosis> diagnosisList,
                                                                                 List<PrescriptionRecommendedDetailVO.RecommendedDetailVO> recommendedDetailVOList, long price) {
        return PrescriptionRecommendedDetailVO.builder()
                .businessName(prescriptionRecomEntity.getName())
                .businessCode(prescriptionRecomEntity.getPrescriptionSn())
                .prescriptionBusinessType(PrescriptionRelationBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue())
                .price(BigDecimalUtil.F2Y(price))
                .totalPrice(BigDecimalUtil.F2Y(price))
                .agencyId(prescriptionRecomEntity.getAgencyId())
                .sourceType(prescriptionRecomEntity.getPrescriptionSource())
                .chineseDiagnoses(buildDiagnosisVOList(diagnosisList, DiagnosisConstant.CHINESE_DIAGNOSIS))
                .westernDiagnoses(buildDiagnosisVOList(diagnosisList, DiagnosisConstant.DIAGNOSIS))
                .recommendedDetailVOList(recommendedDetailVOList)
                .frequency(prescriptionRecomEntity.getFrequency() + prescriptionRecomEntity.getBaseFrequencyNum())
                .doctorUseNum(prescriptionRecommendHandler.getDoctorUseNum(prescriptionRecomEntity.getId(), prescriptionRecomEntity.getDoctorUseNum()))
                .effectiveRate(prescriptionRecommendHandler.getEffectivenessByPrescriptionSn(prescriptionRecomEntity.getPrescriptionSn()))
                .recomReason(prescriptionRecomEntity.getRecomReason())
                .singleTreatmentDays(prescriptionRecomEntity.getSingleTreatmentDays())
                .suggestionCycleStr(RecommendPrescriptionUtils.getSuggestionCycleStr(prescriptionRecomEntity.getSuggestionCycleBegin(), prescriptionRecomEntity.getSuggestionCycleEnd()))
                .invalid(prescriptionRecomEntity.getInvalid())
                .diagnosisSpecialType((recommendedDiagnosisSpecialList.contains(prescriptionRecomEntity.getPrescriptionSn())) ? 1 : 0)
                .syndromeSpecialType((recommendedSyndromeSpecialList.contains(prescriptionRecomEntity.getPrescriptionSn())) ? 1 : 0)
//                .effectiveRateVO(effectiveRateVO)
                .build();
    }

    /**
     * 用法用量拼接
     *
     * @param medicineUsageDetailVO
     * @return
     */
    private String getUsageInfo(MedicineUsageDetailVO medicineUsageDetailVO, Double medicineCycle, String medicineCycleUnit) {
        if (Objects.isNull(medicineUsageDetailVO)) {
            return CharSequenceUtil.EMPTY;
        }
        StringBuilder str = new StringBuilder();
        if (medicineUsageDetailVO.getDosageCycleUnit().equals("需要时") || medicineUsageDetailVO.getDosageCycleUnit().equals("必要时")) {
            str.append(medicineUsageDetailVO.getDosageCycleUnit());
        } else {
            if (medicineUsageDetailVO.getDosageCycleUnit().equals("隔日")) {
                str.append(medicineUsageDetailVO.getDosageCycleUnit()).append(medicineUsageDetailVO.getDosageCycle()).append("次");
            } else {
                str.append("每");
                if (medicineUsageDetailVO.getDosageCycle() == 1) {
                    str.append(medicineUsageDetailVO.getDosageCycleUnit()).append(medicineUsageDetailVO.getDosageCount()).append("次");
                } else {
                    str.append(medicineUsageDetailVO.getDosageCycle()).append(medicineUsageDetailVO.getDosageCycleUnit()).append(medicineUsageDetailVO.getDosageCount()).append("次");
                }
            }
        }
        str.append(",").append("每次").append(medicineUsageDetailVO.getEachDosageCount()).append(medicineUsageDetailVO.getEachDoseUnit()).append(",").append(medicineUsageDetailVO.getUsageTime()).append(medicineUsageDetailVO.getUsageMethod());
        str.append(",").append("疗程").append(medicineCycle.intValue()).append(medicineCycleUnit);
        return str.toString();
    }

    /**
     * 推荐处方列表搜索
     *
     * @param queryrPrescriptionListReq
     * @return 只查询平台推荐处方和医生自荐的
     */
    @Override
    public List<PrescriptionRecommendedVO> recommendedList(QueryrPrescriptionListReq queryrPrescriptionListReq) {
        List<RecommendPrescriptionVO> recommendPrescriptionVOS = prescriptionRecommendMapper.recommendedList(queryrPrescriptionListReq);
        return toRecommendPrescriptionVO(queryrPrescriptionListReq, recommendPrescriptionVOS);
    }

    private List<PrescriptionRecommendedVO> toRecommendPrescriptionVO(QueryrPrescriptionListReq queryrPrescriptionListReq, List<RecommendPrescriptionVO> recommendPrescriptionVOList) {
        if (CollectionUtils.isEmpty(recommendPrescriptionVOList)) {
            return Lists.newArrayList();
        }
        List<Long> prescriptionIdList = recommendPrescriptionVOList.stream().map(RecommendPrescriptionVO::getId).collect(Collectors.toList());
        List<PrescriptionRecomDetail> prescriptionRecomDetails = prescriptionRecommendMapper.getDetailsByRecomIdList(prescriptionIdList);
        List<PrescriptionRecommendedVO> result = Lists.newArrayList();
        Map<String, ProductSkuInfoVO> productSkuInfoVOMap = Maps.newHashMap();
        Map<Long, List<PrescriptionRecomDetail>> prescriptionRecomDetailsMap = Maps.newHashMap();
        if (CollectionUtils.isNotEmpty(prescriptionRecomDetails)) {
            prescriptionRecomDetailsMap.putAll(prescriptionRecomDetails.stream().collect(Collectors.groupingBy(PrescriptionRecomDetail::getPrescriptionRecomId)));
            List<RecommendSkuInfo> recommendSkuInfoList = Lists.newArrayList();
            for (PrescriptionRecomDetail detail : prescriptionRecomDetails) {
                recommendSkuInfoList.add(RecommendSkuInfo.builder()
                        .skuId(detail.getMedicineId())
                        .quantity(detail.getMedicineNum())
                        .build());
            }
            RecommendSkuRequest recommendSkuRequest = RecommendSkuRequest.builder()
                    .agencyId(queryrPrescriptionListReq.getAgencyId())
                    .enableCompatibleOld(Boolean.TRUE)
                    .recommendSkuInfoList(recommendSkuInfoList)
                    .build();
            productSkuInfoVOMap.putAll(productBussinessRemoteApi.getProductSkuInfo(recommendSkuRequest).getData().stream().collect(Collectors.toMap(ProductSkuInfoVO::joinSkuIdAndQuantity, Function.identity())));
        }
        String version = ObjectUtil.isNotEmpty(RequestContextHolderUtil.getRequest()) ? RequestContextHolderUtil.getRequest().getHeader("_v") : "";
        Long ucDoctorId = queryrPrescriptionListReq.getUcDoctorId();
        // 为了CMS端的排序预览
        ServletRequestAttributes attributes = RequestContextHolderUtil.getRequestAttributes();
        boolean CMSFlag = false;
        if (attributes != null) {
            Object attribute = attributes.getAttribute("CMS-COMBINATION", RequestAttributes.SCOPE_REQUEST);
            if (attribute != null) {
                CMSFlag = (boolean) attribute;
            }
        }
        for (RecommendPrescriptionVO recommendPrescriptionVO : recommendPrescriptionVOList) {
            List<PrescriptionRecomDetail> recomDetailList = prescriptionRecomDetailsMap.get(recommendPrescriptionVO.getId());
            List<PrescriptionRecommendedVO.RecommendedDetailVO> recommendedDetailVOList = Lists.newArrayList();
            Long totalAmt = 0L;
            if (CollectionUtils.isNotEmpty(recomDetailList)) {
                for (PrescriptionRecomDetail prescriptionRecomDetail : recomDetailList) {
                    ProductSkuInfoVO productSkuInfoVO = productSkuInfoVOMap.get(String.join(StrUtil.DASHED, prescriptionRecomDetail.getMedicineId().toString(), String.valueOf(prescriptionRecomDetail.getMedicineNum())));
                    if (Objects.nonNull(productSkuInfoVO) && Objects.nonNull(productSkuInfoVO.getProductSkuBO())) {
                        ProductSkuBO productSkuBO = productSkuInfoVO.getProductSkuBO();
                        PrescriptionRecommendedVO.RecommendedDetailVO recommendedDetailVO = PrescriptionRecommendedVO.RecommendedDetailVO.builder()
                                .skuId(productSkuBO.getSkuId())
                                .skuCode(productSkuBO.getSkuCode())
                                .skuName(productSkuBO.getName())
                                .skuLabelInfoVOList(CollectionUtils.isNotEmpty(productSkuBO.getSkuLabelInfoVOList()) ? BeanUtil.copyToList(productSkuBO.getSkuLabelInfoVOList(), com.drstrong.health.common.vo.prescription.SkuLabelInfoVO.class) : null)
                                .quantity(prescriptionRecomDetail.getMedicineNum())
                                .build();
                        totalAmt += productSkuBO.getStoreLatestPrice() * prescriptionRecomDetail.getMedicineNum();
                        recommendedDetailVOList.add(recommendedDetailVO);
                    }
                }
            }
            PrescriptionRecommendedVO prescriptionRecommendedVO = PrescriptionRecommendedVO.builder()
                    .id(recommendPrescriptionVO.getId())
                    .businessName(recommendPrescriptionVO.getName())
                    .businessCode(recommendPrescriptionVO.getPrescriptionSn())
                    .prescriptionBusinessType(RecommendPrescriptionBussinessTypeEnum.RECOMMENDED_PRESCRIPTION.getType())
                    .suggestWeight(recommendPrescriptionVO.getSuggestWeight())
                    .recommendedDetailVOList(recommendedDetailVOList)
                    .price(BigDecimalUtil.F2Y(totalAmt))
                    .totalPrice(BigDecimalUtil.F2Y(totalAmt))
                    .medicalCycle(Objects.nonNull(recommendPrescriptionVO.getSingleTreatmentDays()) ? recommendPrescriptionVO.getSingleTreatmentDays().intValue() + "天" : CharSequenceUtil.EMPTY)
                    .build();
            Integer currentRoleId = queryrPrescriptionListReq.getCurrentRoleId();
            if (PrescriptionSourceTypeEnum.PLATFORM.getValue().toString().equals(recommendPrescriptionVO.getPrescriptionSource())) {
                prescriptionRecommendedVO.setPrescriptionBusinessSubType(RecommendPrescriptionBussinessTypeEnum.RECOMMENDED_PRESCRIPTION_PLATFORM.getType());
                // 20250618 预病历版本号兼容逻辑 （医生端接口给BD端用）
                if (ObjectUtil.equals(AccountTypeEnum.ASSISTANT.getValue(), currentRoleId)) {
                    if (CollectionUtil.isNotEmpty(recommendPrescriptionVO.getSelfRecommendDoctorUcId()) && recommendPrescriptionVO.getSelfRecommendDoctorUcId().contains(ucDoctorId.intValue())) {
                        // 新版本, 关联
                        prescriptionRecommendedVO.setPrescriptionSortType(RecommendPrescriptionSortTypeEnum.RECOMMEND_PRESCRIPTION_PLATFORM_AND_DOCTOR.getType());
                    } else {
                        // 未关联
                        prescriptionRecommendedVO.setPrescriptionSortType(RecommendPrescriptionSortTypeEnum.RECOMMEND_PRESCRIPTION_PLATFORM.getType());
                    }
                } else {
                    if (!CMSFlag && StrUtil.isBlank(version) || (StrUtil.isNotBlank(version) && VersionUtil.compareVersion(effectiveRateVersion, version) >= 0)) {
                        // version 当前版本号小于等于 effectiveRateVersion设置的版本号(低版本走老服务)
                        prescriptionRecommendedVO.setPrescriptionSortType(RecommendPrescriptionSortTypeEnum.OTHERS.getType());
                    } else if (CollectionUtil.isNotEmpty(recommendPrescriptionVO.getSelfRecommendDoctorUcId()) && recommendPrescriptionVO.getSelfRecommendDoctorUcId().contains(ucDoctorId.intValue())) {
                        // 新版本, 关联
                        prescriptionRecommendedVO.setPrescriptionSortType(RecommendPrescriptionSortTypeEnum.RECOMMEND_PRESCRIPTION_PLATFORM_AND_DOCTOR.getType());
                    } else {
                        // 未关联
                        prescriptionRecommendedVO.setPrescriptionSortType(RecommendPrescriptionSortTypeEnum.RECOMMEND_PRESCRIPTION_PLATFORM.getType());
                    }
                }
            } else if (PrescriptionSourceTypeEnum.DOCTOR.getValue().toString().equals(recommendPrescriptionVO.getPrescriptionSource())) {
                prescriptionRecommendedVO.setPrescriptionBusinessSubType(RecommendPrescriptionBussinessTypeEnum.RECOMMENDED_PRESCRIPTION_DOCTOR.getType());
                prescriptionRecommendedVO.setPrescriptionSortType(RecommendPrescriptionSortTypeEnum.RECOMMENDED_PRESCRIPTION_DOCTOR.getType());
            }
            prescriptionRecommendedVO.setPrice(BigDecimalUtil.F2Y(totalAmt));
            prescriptionRecommendedVO.setTotalPrice(prescriptionRecommendedVO.getPrice());
            prescriptionRecommendedVO.setDiagnosesVOList(buildDiagnosisVO(recommendPrescriptionVO.getDiagnoses()));
            result.add(prescriptionRecommendedVO);
        }
        Map<Long, PrescriptionRecommendedVO> recommendedVOMap = result.stream().collect(Collectors.toMap(PrescriptionRecommendedVO::getId, v -> v, (v1, v2) -> v1));
        //有效率治愈率
        Map<String, EffectiveRateVO> effectiveRateVOMap = new HashMap<>();
        try {
            Map<String, List<String>> prescriptionSkuMap = new HashMap<>();
            for (PrescriptionRecommendedVO prescriptionRecommendedVO : result) {
                PrescriptionRecommendedVO prescriptionRecommendedVO1 = recommendedVOMap.get(prescriptionRecommendedVO.getId());
                if (CollectionUtil.isNotEmpty(prescriptionRecommendedVO1.getRecommendedDetailVOList())) {
                    List<String> skuCodes = prescriptionRecommendedVO1.getRecommendedDetailVOList().stream()
                            .filter(c -> !ProductTypeEnum.HEALTH.getCode().equals(c.getProductType()))
                            .map(PrescriptionRecommendedVO.RecommendedDetailVO::getSkuCode)
                            .collect(Collectors.toList());
                    if (CollectionUtil.isNotEmpty(skuCodes)) {
                        prescriptionSkuMap.put(prescriptionRecommendedVO1.getBusinessCode(), skuCodes);
                    }
                }
            }
            effectiveRateVOMap = adsHuihuiEffectResultStatService.selectBatchDiagnosisToRecommendEffectiveRate(prescriptionSkuMap, queryrPrescriptionListReq.getDiagnosisVOList());
        } catch (Exception e) {
            log.error("查询推荐方有效率失败", e);
        }
        for (PrescriptionRecommendedVO vo : result) {
            vo.setEffectiveRateVO(effectiveRateVOMap.get(vo.getBusinessCode()));
        }
        return result;
    }

    private List<DiagnosisVO> buildDiagnosisVO(List<Diagnosis> diagnosisList) {
        if (CollectionUtil.isEmpty(diagnosisList)) {
            return Lists.newArrayList();
        }
        return diagnosisList.stream().filter(d -> ObjectUtil.equals(DiagnosisVO.DIAGNOSIS, d.getDiagnosisType()))
                .map(d -> {
                    DiagnosisVO vo = new DiagnosisVO();
                    vo.setId(d.getId());
                    vo.setName(StringUtils.defaultString(d.getName()));
                    vo.setDiagnosisType(DiagnosisVO.DIAGNOSIS);
                    return vo;
                }).collect(Collectors.toList());
    }

    @Override
    public List<RecommendPrescriptionVO> getSuggestWesternLisV2(PrescriptionRecommendSumQueryVO queryVO, boolean isMainDiagnosis) {
        if (Objects.equals(switchFlag, YesNoEnum.NO.getValue())) {
            return Lists.newArrayList();
        }
        List<Diagnosis> diagnoses = queryVO.getDiagnoses();

        List<Long> diagnosisIdList = new ArrayList<>(diagnoses.size());
        if (CollectionUtils.isNotEmpty(diagnoses)) {
            for (Diagnosis diagnosis : diagnoses) {
                BeanValidatorUtil.check(diagnosis);
            }
            // 升级了最新的icd10诊断，由于之前是按照id查询，现在需要按照新老版本的id查询一起进行查询
            Set<String> allDiagnosesList = diagnoses.stream().filter(i->Objects.equals(i.getDiagnosisType(),1)).map(Diagnosis::getName).collect(Collectors.toSet());
            List<DrStandardDiagnosis> standardDiagnosisList = Lists.newArrayList();
            if (CollectionUtils.isNotEmpty(allDiagnosesList)) {
                standardDiagnosisList = drDiagnosisService.queryAllByName(allDiagnosesList);

            }
            Map<String, List<DrStandardDiagnosis>> nameMap = standardDiagnosisList.stream().filter(x -> CharSequenceUtil.isNotEmpty(x.getName())).collect(Collectors.groupingBy(DrStandardDiagnosis::getName));
            Map<String, List<Diagnosis>> nameParamMap = diagnoses.stream().filter(x -> CharSequenceUtil.isNotEmpty(x.getName()) &&Objects.equals(x.getDiagnosisType(),1)).collect(Collectors.groupingBy(Diagnosis::getName));
            diagnoses.forEach(x -> {
                if (null != x && CharSequenceUtil.isNotEmpty(x.getName())) {
                    if (MapUtil.isNotEmpty(nameMap) && CollUtil.isNotEmpty(allDiagnosesList)) {
                        diagnosisIdList.addAll(nameMap.getOrDefault(x.getName(), Lists.newArrayList()).stream().map(DrStandardDiagnosis::getId).collect(Collectors.toList()));
                    }

                    if (MapUtil.isNotEmpty(nameParamMap)) {
                        diagnosisIdList.addAll(nameParamMap.getOrDefault(x.getName(), Lists.newArrayList()).stream().map(Diagnosis::getId).collect(Collectors.toList()));
                    }
                }
            });
            diagnosisIdList.addAll(diagnoses.stream().filter(i -> Objects.equals(i.getDiagnosisType(), DiagnosisConstant.CHINESE_DIAGNOSIS)).map(Diagnosis::getId).collect(Collectors.toList()));
        }
        if (CollectionUtils.isEmpty(diagnosisIdList)) {
            return Lists.newArrayList();
        }

        List<Integer> agencyIdList = new ArrayList<>();
        agencyIdList.add(AgencyContant.ALL_AGENCY);
        // 获取医生互联网医院id
        DoctorVO doctorVO = doctorFacadePlus.selectSingleByUcUserId(queryVO.getUcDoctorId());
        Integer agencyId = doctorVO.getAgencyId();
        agencyIdList.add(agencyId);
//
//        Integer agencyId = getDoctorAgencyId(queryVO.getDoctorId());
//        agencyIdList.add(agencyId);

        List<RecommendPrescriptionVO> voList = prescriptionRecommendMapper.getSuggestWesternPrescriptionRecomV2(diagnosisIdList, agencyIdList,1);
        if (CollectionUtils.isEmpty(voList)) {
            return Lists.newArrayList();
        }

        generateRecommentPrescriptions(voList, agencyId, 0, 20, false);
        if (CollectionUtils.isEmpty(voList)) {
            return Lists.newArrayList();
        }

        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        CompletableFuture<String> fillCompletedCourseFuture = CompletableFuture.supplyAsync(() -> {
            RequestContextHolder.setRequestAttributes(requestAttributes);
            return fillCompletedCourseV2(voList, queryVO.getPatientId());
        });

        fillDoctorUseNum(voList);
        fillEffectivenessForRecommendPrescriptionVO(voList);
        fillOwner(voList, queryVO.getUcDoctorId());
        fillCompletedCourseFuture.join();
        return voList;
    }

    @Override
    public DiagnosticDrugsVO diagnosticDrugsCategory(DiagnosticDrugsCategoryRequest diagnosisList) {
        Ensure.that(diagnosisList).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        List<Integer> diagnoses = diagnosisList.getDiagnoses();
        if (CollUtil.isEmpty(diagnoses)) {
            return null;
        }

        Long userId = UserUtil.getUserId();
        Integer agencyId = doctorFeignClient.getDoctorAgencyIdByUcDoctorId(userId);

        PmsStoreSkuDiagnosisQueryRequest pmsStoreSkuDiagnosisQueryRequest = new PmsStoreSkuDiagnosisQueryRequest();
        pmsStoreSkuDiagnosisQueryRequest.setAgencyId(agencyId);
        pmsStoreSkuDiagnosisQueryRequest.setDiagnosisList(diagnoses);
        List<PmsStoreSkuDiagnosisResponse> result = pmsStoreSkuDiagnosisRemoteApiPlus.getByAgencyIdAndDiagnosisList(pmsStoreSkuDiagnosisQueryRequest);

        DiagnosticDrugsVO diagnosticDrugsVO = new DiagnosticDrugsVO();
        if (CollUtil.isNotEmpty(result)) {
            diagnosticDrugsVO.setDiagnosticDrugsFlag(true);
            diagnosticDrugsVO.setDiagnosticDrugsTagFlag(true);
        }

        List<PrescriptionDiagnosesRequest> diagnosesRequest = Lists.newArrayListWithCapacity(diagnoses.size());
        List<Integer> diagnosesId = diagnoses;
        diagnosesId.forEach(d -> {
            PrescriptionDiagnosesRequest request = new PrescriptionDiagnosesRequest();
            request.setDiagnosisId(Long.valueOf(d));
            request.setDiagnosisType(DiagnosisConstant.DIAGNOSIS);
            diagnosesRequest.add(request);
        });
        QueryPrescriptionRequest prescriptionRequest = QueryPrescriptionRequest.builder()
                .prescriptionBusinessType(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())
                .prescriptionType(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue())
                .agencyId(agencyId).diagnoses(diagnosesRequest).build();
        Integer count = prescriptionService.queryPrescriptionCount(prescriptionRequest);
        if (count > 0) {
            diagnosticDrugsVO.setDiagnosticDrugsFlag(Boolean.TRUE);
            diagnosticDrugsVO.setProtocolPrescriptionFlag(Boolean.TRUE);
        }
        return diagnosticDrugsVO;
    }

    private List<RecommendPrescriptionVO> sortBySuggestWeightWithRecommendPrescriptionVO(List<RecommendPrescriptionVO> voList) {
        return voList.stream().sorted(Comparator.comparing(RecommendPrescriptionVO::getSuggestWeight, Comparator.nullsFirst(Integer::compareTo)).reversed()).collect(Collectors.toList());
    }

    @Override
    public String fillCompletedCourse(List<RecommendPrescriptionVO> voList, Long patientId) {
        String patientName = CharSequenceUtil.EMPTY;
        List<PatientVO> patientVOS = patientFacadePlus.selectByPatientIds(Collections.singletonList(patientId));
        if (CollUtil.isNotEmpty(patientVOS)) {
            patientName = patientVOS.stream().map(PatientVO::getName).filter(CharSequenceUtil::isNotEmpty).findFirst().orElse(CharSequenceUtil.EMPTY);
        }


        for (int i = voList.size() - 1; i >= 0; i--) {
            RecommendPrescriptionVO prescriptionVO = voList.get(i);
            PageResult<RecommendPrescriptionVO> result = getSuggestWesternServiceRecord(new PageRequestDTO(), prescriptionVO.getId(), patientId);
            prescriptionVO.setCompletedCourse(null != result ? result.getTotalCount() : 0);
            prescriptionVO.setPatientName(patientName);
        }
        return CharSequenceUtil.EMPTY;
    }


    @Override
    public String fillCompletedCourseV2(List<RecommendPrescriptionVO> voList, Long patientId) {
        if (patientId == null) {
            return CharSequenceUtil.EMPTY;
        }
        String patientName = CharSequenceUtil.EMPTY;
        List<PatientVO> patientVOS = patientFacadePlus.selectByPatientIds(Collections.singletonList(patientId));
        if (CollUtil.isNotEmpty(patientVOS)) {
            patientName = patientVOS.stream().map(PatientVO::getName).filter(CharSequenceUtil::isNotEmpty).findFirst().orElse(CharSequenceUtil.EMPTY);
        }

        List<Long> ucPatientIds = patientFacadePlus.selectUcIdsByPatientIds(Collections.singletonList(patientId));
        if (CollectionUtils.isEmpty(ucPatientIds)){
            log.info("获取患者信息失败 patientId:{}",patientId);
            return CharSequenceUtil.EMPTY;
        }

        List<String> prescriptionSnList = Optional.ofNullable(voList).orElse(Collections.emptyList()).stream().map(RecommendPrescriptionVO::getPrescriptionSn)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(prescriptionSnList)) return CharSequenceUtil.EMPTY;
        ImportPrescriptionRequest request = new ImportPrescriptionRequest();
        request.setUcPatientId(ucPatientIds.get(0));
        request.setBuyState(InstanceBuyStateEnum.ALL_PURCHASE.getValue());
        request.setPrescriptionSnList(prescriptionSnList);
        request.setPageSize(-1);
        IPage<PrescriptionVO> historyPage = importPrescriptionManage.historyPage(request);
        Map<String,List<PrescriptionVO>> snPrescriptionVOMap = Optional.ofNullable(historyPage.getRecords()).orElse(Collections.emptyList())
                .stream().collect(Collectors.groupingBy(PrescriptionVO::getPrescriptionSn));

        for (RecommendPrescriptionVO prescriptionVO : voList) {
            List<PrescriptionVO> prescriptionVOList = snPrescriptionVOMap.get(prescriptionVO.getPrescriptionSn());
            prescriptionVO.setCompletedCourse(null != prescriptionVOList ? prescriptionVOList.size() : 0);
            prescriptionVO.setPatientName(patientName);
        }
        return CharSequenceUtil.EMPTY;
    }

    @Override
    public PageResult<RecommendPrescriptionVO> getSuggestWesternServiceRecord(PageRequestDTO paramVo, Long recommendId, Long patientId) {
        List<Long> ucPatientIds = patientFacadePlus.selectUcIdsByPatientIds(Arrays.asList(patientId));
        if (CollectionUtils.isEmpty(ucPatientIds)){
            log.info("获取患者信息失败 patientId:{}",patientId);
            return new PageResult<>(Collections.emptyList(), 0, paramVo.getPageSize(), paramVo.getPageNo());
        }
        Page<MedicationRecom> objectPage = new Page<>(paramVo.getPageNo(), paramVo.getPageSize());
        Long ucUserId = 0L;
        try {
            ucUserId = UserUtil.getUserId();
        } catch (Exception e) {
            log.error("请求头获取用户中心ID异常", e);
        }
        log.info("invoke getSuggestWesternServiceRecord ucUserId :{}",ucUserId);
        IPage<MedicationRecom> medicationRecomIPage  =  drMedicationRecomMapper.selectByUcPatientIdAndOriginRecom(objectPage,recommendId,ucPatientIds,MedicationRecom.STATUS_BUY_SET,MedicationRecom.REFUND_STATUS_NO_LIST,ucUserId);
        if (CollectionUtils.isEmpty(medicationRecomIPage.getRecords())){
            log.info("未查询到处方");
            return new PageResult<>(Collections.emptyList(), 0, paramVo.getPageSize(), paramVo.getPageNo());
        }
        List<MedicationRecom> medicationRecomList = medicationRecomIPage.getRecords();
        List<MedicationRecomDetail> details = drMedicationRecomDetailService.getMedicationDetailByPresIdAndType(medicationRecomList.stream().map(MedicationRecom::getId).collect(Collectors.toList()), PrescriptionConstant.PRES_ONLINE);
        Map<Long, List<MedicationRecomDetail>> mapDetails = details.stream().collect(Collectors.groupingBy(MedicationRecomDetail::getRecommendId));
        List<RecommendPrescriptionVO> recommendPrescriptionVOList = new ArrayList<>();
        long count = objectPage.getTotal() - ((objectPage.getCurrent()-1) * objectPage.getSize());
        for (MedicationRecom medicationRecom : medicationRecomList){
            RecommendPrescriptionVO recommendPrescriptionVO = new RecommendPrescriptionVO();
            recommendPrescriptionVO.setDiagnosesStr(medicationRecom.getDiagnosis());
            recommendPrescriptionVO.setTreatmentTitle("第"+ count-- +"个疗程");
            recommendPrescriptionVO.setRecomDate(medicationRecom.getCreatedAt());
            recommendPrescriptionVO.setId(medicationRecom.getId());
            List<MedicationRecomDetail> medicationRecomDetails = mapDetails.get(medicationRecom.getId());
            List<Sku> skus = new ArrayList<>();
            for (MedicationRecomDetail medicationRecomDetail : Optional.ofNullable(medicationRecomDetails).orElse(new ArrayList<>())){
                Sku sku = new Sku();
                sku.setSkuId(medicationRecomDetail.getSkuId());
                sku.setName(medicationRecomDetail.getName());
                sku.setQuantity(medicationRecomDetail.getQuantity());
                skus.add(sku);
            }

            recommendPrescriptionVO.setSkus(skus);
            recommendPrescriptionVOList.add(recommendPrescriptionVO);
        }
        return new PageResult<>(recommendPrescriptionVOList, (int)medicationRecomIPage.getTotal(), paramVo.getPageSize(), paramVo.getPageNo());
    }



    @Override
    public PageResult<RecommendPrescriptionVO> getSuggestWesternServiceRecordV2(PageRequestDTO paramVo, String prescriptionSn, Long patientId) {
        List<Long> ucPatientIds = patientFacadePlus.selectUcIdsByPatientIds(Collections.singletonList(patientId));
        if (CollectionUtils.isEmpty(ucPatientIds)){
            log.info("获取患者信息失败 patientId:{}",patientId);
            return new PageResult<>(Collections.emptyList(), 0, paramVo.getPageSize(), paramVo.getPageNo());
        }
        Long ucUserId = UserUtil.getUserId();
        log.info("invoke getSuggestWesternServiceRecord ucUserId :{}",ucUserId);

        ImportPrescriptionRequest request = new ImportPrescriptionRequest();
        request.setUcPatientId(ucPatientIds.get(0));
        request.setBuyState(InstanceBuyStateEnum.ALL_PURCHASE.getValue());
        request.setPrescriptionSn(prescriptionSn);
        request.setPageSize(paramVo.getPageSize());
        request.setPageNo(paramVo.getPageNo());
        IPage<PrescriptionVO>  historyPage = importPrescriptionManage.historyPage(request);

        List<RecommendPrescriptionVO> recommendPrescriptionVOList = new ArrayList<>();
        long count = historyPage.getTotal() - ((paramVo.getPageNo()-1) * historyPage.getSize());
        for (PrescriptionVO medicationRecom : Optional.ofNullable(historyPage.getRecords()).orElse(Collections.emptyList())){
            RecommendPrescriptionVO recommendPrescriptionVO = new RecommendPrescriptionVO();
            recommendPrescriptionVO.setDiagnoses(medicationRecom.getDiagnoses());
            recommendPrescriptionVO.setChineseDiagnoses(medicationRecom.getChineseDiagnosis());
            recommendPrescriptionVO.setTreatmentTitle("第"+ count-- +"个疗程");
            recommendPrescriptionVO.setRecomDate(Date.from( medicationRecom.getCreatedAt().atZone(ZoneId.systemDefault()).toInstant()));
            recommendPrescriptionVO.setId(medicationRecom.getId());
            recommendPrescriptionVO.setSkus(medicationRecom.getSkus());
            recommendPrescriptionVO.setRelationPrescriptionList(medicationRecom.getRelationPrescriptionList());
            recommendPrescriptionVO.setWesternInstanceId(medicationRecom.getWesternInstanceId());
            recommendPrescriptionVO.setWesternInstanceSn(medicationRecom.getWesternInstanceSn());
            recommendPrescriptionVOList.add(recommendPrescriptionVO);
        }
        return new PageResult<>(recommendPrescriptionVOList, (int)historyPage.getTotal(), paramVo.getPageSize(), paramVo.getPageNo());
    }

    @Override
    public void fillDoctorUseNum(List<RecommendPrescriptionVO> recommendPrescriptions) {
        if (CollUtil.isEmpty(recommendPrescriptions)) {
            return;
        }

        List<Long> ids = recommendPrescriptions.stream().map(RecommendPrescriptionVO::getId).collect(Collectors.toList());
        List<DoctorUseNumDTO> presUseNumByIds = drMedicationRecomMapper.getPresUseNumByIds(ids);

        if (CollUtil.isEmpty(presUseNumByIds)) {
            return;
        }

        Map<Long, Integer> doctorUseMap = presUseNumByIds.stream().collect(Collectors.toMap(DoctorUseNumDTO::getPrescriptionId, DoctorUseNumDTO::getDoctorUseNumber, (v1, v2) -> v1));
        if (MapUtil.isNotEmpty(doctorUseMap)) {
            recommendPrescriptions.forEach(x -> x.setDoctorUseNum(doctorUseMap.getOrDefault(x.getId(), 0) + Optional.of(x).map(RecommendPrescriptionVO::getDoctorUseNum).orElse(0)));
        }
    }

    @Override
    public List<PrescriptionRecom> selectListIdList(List<Long> idList) {
        return prescriptionRecommendMapper.selectListIdList(idList);
    }

    @Override
    public List<PrescriptionRecomDetail> getDetailsByRecomId(Long recomId) {
        return prescriptionRecommendMapper.getDetailsByRecomId(recomId);
    }

    @Override
    @Transactional
    public void addDoctorPrescriptionRecom(DrPrescriptionRecommendDTO drPrescriptionRecommendDTO) {

        // 校验备案状态
        DoctorVO doctorVO = checkDoctorStatus(drPrescriptionRecommendDTO);

        // 参数校验 :诊断校验  药品校验  推荐处方名
        checkAddDoctorPrescriptionRecomParam(drPrescriptionRecommendDTO);

        // 保存推荐处方及诊断和药品表
        String prescriptionSn = savePrescriptionRecomAndDiagnosisAndMedicine(drPrescriptionRecommendDTO);

        // 处理机器审核推荐处方
        boolean result = systemAuditPrescriptionRecom(drPrescriptionRecommendDTO);

        // 处理新增有效率
        prescriptionRecommendHandler.saveOrUpdateEffectiveRate(drPrescriptionRecommendDTO.getPrescriptionRecom().getId(),
                drPrescriptionRecommendDTO.getPrescriptionRecom().getPrescriptionSn());

        // 记录操作日志
        prescriptionRecommendHandler.addOperationLog(PrescriptionRecommendConstant.OPERATE_TYPE_INSERT,
                drPrescriptionRecommendDTO.getPrescriptionRecom().getId().toString(), "",
                drPrescriptionRecommendDTO.getUserName() + "{" + drPrescriptionRecommendDTO.getDoctorId() + "}");

        if (result) {
            // 审核通过，状态变更  才记录系统审核日志
            prescriptionRecommendHandler.addOperationLog(PrescriptionRecommendConstant.OPERATE_TYPE_AUDIT,
                    drPrescriptionRecommendDTO.getPrescriptionRecom().getId().toString(), "审核通过",
                    PrescriptionRecommendConstant.AUDIT_NAME_SYSTEM
            );
        }
        // 保存推荐处方的默认政策信息
        savePrescriptionRecommendPolicy(prescriptionSn, drPrescriptionRecommendDTO.getAgencyId(), doctorVO);
    }

    private void savePrescriptionRecommendPolicy(String prescriptionSn, Integer agencyId, DoctorVO doctorVO) {
        SaveOrUpdatePrescriptionRecommendPolicyRequest recommendPolicyRequest = SaveOrUpdatePrescriptionRecommendPolicyRequest.builder()
                .agencyId(Long.valueOf(agencyId))
                .skuCode(prescriptionSn)
                .build();
        recommendPolicyRequest.setOperatorId(doctorVO.getUcUserId());
        recommendPolicyRequest.setOperatorName(doctorVO.getName());
        ResultVO<Void> voidResultVO = incentiveManageRemoteApi.saveOrUpdatePrescriptionRecommendPolicy(recommendPolicyRequest);
        if (Objects.isNull(voidResultVO) || !voidResultVO.isSuccess()) {
            log.error("保存推荐处方的默认政策信息失败，参数为：{}，响应值为：{}", JSONUtil.toJsonStr(recommendPolicyRequest), JSONUtil.toJsonStr(voidResultVO));
        }
    }

    @Override
    @Transactional
    public void updateDoctorPrescriptionRecom(DrPrescriptionRecommendDTO drPrescriptionRecommendDTO) {

        // 校验备案状态
        checkDoctorStatus(drPrescriptionRecommendDTO);

        // 查询推荐处方
        PrescriptionRecomEntity prescriptionRecom = checkUpdatePrescriptionRecom(drPrescriptionRecommendDTO);

        Boolean systemFlag = null;
        switch (PrescriptionRecomStatusEnum.getByValue(prescriptionRecom.getAuditStatus())) {
            case PASS:
                // 处理审核状态为通过：仅支持修改非药品外的其他数据。保存后状态为审核通过  不需要走自动审核
                doPass(drPrescriptionRecommendDTO, prescriptionRecom);
                break;
            case REFUSE:
            case TO_AUDIT:
                // 处理审核状态为待审核和不通过：可以修改所有值，走新增校验逻辑，更新后  走自动审核流程
                systemFlag = doNotPass(drPrescriptionRecommendDTO, prescriptionRecom);
                break;
            default:
                throw new BusinessException(-1, "审核状态异常");
        }

        // 记录操作日志
        prescriptionRecommendHandler.addOperationLog(PrescriptionRecommendConstant.OPERATE_TYPE_UPDATE,
                drPrescriptionRecommendDTO.getPrescriptionRecom().getId().toString(), "",
                drPrescriptionRecommendDTO.getUserName() + "{" + drPrescriptionRecommendDTO.getDoctorId() + "}");

        if (systemFlag != null && systemFlag) {
            prescriptionRecommendHandler.addOperationLog(PrescriptionRecommendConstant.OPERATE_TYPE_AUDIT,
                    drPrescriptionRecommendDTO.getPrescriptionRecom().getId().toString(), "审核通过",
                    PrescriptionRecommendConstant.AUDIT_NAME_SYSTEM
            );
        }
    }

    private boolean doNotPass(DrPrescriptionRecommendDTO dto, PrescriptionRecomEntity prescriptionRecom) {

        // 参数校验 :诊断校验  药品校验  推荐处方名
        Date now = new Date();
        checkAddDoctorPrescriptionRecomParam(dto);

        // 保存修改记录  参考CMS逻辑： com.naiterui.ehp.bs.cms.modules.recommend.service.impl.PrescriptionRecomServiceImpl#recordModifyHistory
        prescriptionRecommendHandler.recordModifyHistory(prescriptionRecom);

        // 更新推荐处方主表记录
        updatePrescriptionRecom(dto, prescriptionRecom, now);

        // 删除3张子表更新前的数据 根据prescriptionRecomId物理删除两张子表  根据 prescriptionSn 删除关联关系表
        prescriptionRecomDetailService.logicRemoveByPrescriptionRecomId(prescriptionRecom.getId(), now, dto.getUcDoctorId());
        prescriptionRecomDiagnosisService.logicRemoveByPrescriptionRecomId(prescriptionRecom.getId(), now, dto.getUcDoctorId());
        prescriptionBusinessRelationService.logicRemoveByPrescriptionSn(prescriptionRecom.getPrescriptionSn(), now, dto.getUcDoctorId());

        // 保存三个子表新数据 推荐处方诊断、药品、协定方关联关系
        saveDiagnosisAndDetailAndRelation(dto);

        // 处理机器审核推荐处方
        return systemAuditPrescriptionRecom(dto);
    }

    private void doPass(DrPrescriptionRecommendDTO dto, PrescriptionRecomEntity prescriptionRecom) {

        // 参数校验 :诊断校验  药品校验  推荐处方名
        Date now = new Date();
        checkDoctorPrescriptionRecomUnChange(dto, prescriptionRecom);

        // 保存修改记录
        prescriptionRecommendHandler.recordModifyHistory(prescriptionRecom);

        // 更新推荐处方主表记录
        updatePrescriptionRecom(dto, prescriptionRecom, now);

        // 如果修改了诊断 则先删除  再新增保存诊断表
        if (!compareDiagnosisModify(dto, prescriptionRecom)) {
            log.info("/doctor/update 如果修改了诊断 则先删除  再新增保存诊断表 compareDiagnosisModify dto={}, prescriptionRecom={}", dto, prescriptionRecom);
            prescriptionRecomDiagnosisService.removeByPrescriptionRecomId(prescriptionRecom.getId());
            savePrescriptionRecomDiagnosis(dto, now, prescriptionRecom);
        }
    }

    private boolean compareDiagnosisModify(DrPrescriptionRecommendDTO dto, PrescriptionRecomEntity prescriptionRecom) {
        List<PrescriptionRecomDiagnosisEntity> diagnosis = prescriptionRecomDiagnosisService.getByPrescriptionRecomId(prescriptionRecom.getId());
        Set<Long> diagnosisSet = diagnosis.stream().map(PrescriptionRecomDiagnosisEntity::getDiagnosisId).collect(Collectors.toSet());
        List<DiagnosisSimpleInfo> dtoDiagnoses = dto.getDiagnoses() == null ? new ArrayList<>() : dto.getDiagnoses();
        Set<Long> dtoDiagnosesSet = dtoDiagnoses.stream().map(DiagnosisSimpleInfo::getDiagnosisId).collect(Collectors.toSet());
        return CollectionUtil.isEqualList(diagnosisSet, dtoDiagnosesSet);
    }

    private void checkDoctorPrescriptionRecomUnChange(DrPrescriptionRecommendDTO dto, PrescriptionRecomEntity prescriptionRecom) {

        // 查询子表  分别一一对比不能修改
        // 西药中成药
        List<PrescriptionRecomDetailEntity> details = prescriptionRecomDetailService.getByPrescriptionRecomId(prescriptionRecom.getId());
        Set<Long> codeDetailSet = details.stream().map(PrescriptionRecomDetailEntity::getMedicineId).collect(Collectors.toSet());
        List<WesterMedicineSimpleInfo> medicines = dto.getMedicines() == null ? new ArrayList<>() : dto.getMedicines();
        Set<Long> dtoDetailsSet = medicines.stream().map(WesterMedicineSimpleInfo::getMedicineId).collect(Collectors.toSet());
        AssertUtils.notTrue(!CollectionUtil.isEqualList(codeDetailSet, dtoDetailsSet), "审核通过不允许修改药品");

        // 协定方
        List<PrescriptionBusinessRelation> relations = prescriptionBusinessRelationService.getByPrescriptionSn(prescriptionRecom.getPrescriptionSn());
        Set<String> relationsCodeSet = relations.stream().map(PrescriptionBusinessRelation::getRelationBusinessCode).collect(Collectors.toSet());
        List<PrescriptionBusinessRelationRequest> dtoRelations = dto.getPrescriptionBusinessRelationRequests() == null ? new ArrayList<>() : dto.getPrescriptionBusinessRelationRequests();
        Set<String> dtoRelationSet = dtoRelations.stream().map(PrescriptionBusinessRelationRequest::getRelationBusinessCode).collect(Collectors.toSet());
        AssertUtils.notTrue(!CollectionUtil.isEqualList(relationsCodeSet, dtoRelationSet), "审核通过不允许修改协定方");
    }

    private void updatePrescriptionRecom(DrPrescriptionRecommendDTO dto, PrescriptionRecomEntity prescriptionRecom, Date now) {
        LambdaUpdateWrapper<PrescriptionRecomEntity> updateWrapper = Wrappers.<PrescriptionRecomEntity>lambdaUpdate()
                .eq(PrescriptionRecomEntity::getId, prescriptionRecom.getId())
                .set(PrescriptionRecomEntity::getName, dto.getName())
                .set(PrescriptionRecomEntity::getRecomReason, dto.getRecomReason())
                .set(PrescriptionRecomEntity::getChangedAt, now)
                .set(PrescriptionRecomEntity::getChangedBy, dto.getUserName())
                .set(PrescriptionRecomEntity::getVersion, prescriptionRecom.getVersion() + 1)
                .set(PrescriptionRecomEntity::getSuggestionCycleBegin, dto.getSuggestionCycleBegin())
                .set(PrescriptionRecomEntity::getSuggestionCycleEnd, dto.getSuggestionCycleEnd())
                .set(PrescriptionRecomEntity::getTreatmentCourse, dto.getTreatmentCourse() == null ? StrUtil.EMPTY : dto.getTreatmentCourse())
                .set(PrescriptionRecomEntity::getSingleTreatmentDays, dto.getSingleTreatmentDays())
                .set(PrescriptionRecomEntity::getUsageDosage, generateUsageDosage(dto.getMedicines()))
                .set(CollectionUtil.isNotEmpty(dto.getMedicineTypeInfo()), PrescriptionRecomEntity::getMedicineTypeInfo, JSONUtil.toJsonStr(dto.getMedicineTypeInfo()))
                .set(CollectionUtil.isNotEmpty(dto.getSelfRecommendDoctorInfo()), PrescriptionRecomEntity::getSelfRecommendDoctorInfo, JSONUtil.toJsonStr(dto.getSelfRecommendDoctorInfo()));
        this.update(updateWrapper);
        dto.setPrescriptionRecom(prescriptionRecom);
    }

    private PrescriptionRecomEntity checkUpdatePrescriptionRecom(DrPrescriptionRecommendDTO drPrescriptionRecommendDTO) {
        AssertUtils.notNull(drPrescriptionRecommendDTO.getPrescriptionRecommendId(), "ID不能为空");
        PrescriptionRecomEntity prescriptionRecom = this.getById(drPrescriptionRecommendDTO.getPrescriptionRecommendId());
        AssertUtils.notNull(prescriptionRecom, "未查询到该推荐处方");
        AssertUtils.notTrue(!prescriptionRecom.getDoctorId().equals(drPrescriptionRecommendDTO.getDoctorId()), "您无编辑权限，无法编辑");
        AssertUtils.notTrue(!prescriptionRecom.getAgencyId().equals(drPrescriptionRecommendDTO.getAgencyId()), "互联网医院变更不能操作该推荐处方");
        AssertUtils.notTrue(prescriptionRecom.getAuditStatus().equals(PrescriptionRecomStatusEnum.TO_AUDIT.getVale()), "待审核状态不允许编辑");
        return prescriptionRecom;
    }

    private void doNotifySendMessage(DrPrescriptionRecommendDTO dto) {
        Long ucDoctorId = dto.getUcDoctorId();
        PrescriptionRecomEntity prescriptionRecom = dto.getPrescriptionRecom();
        if (ObjectUtil.isNull(ucDoctorId) && StrUtil.isEmpty(prescriptionRecom.getName())) {
            log.error("参数为空推送系统通知失败,preId:{}", prescriptionRecom.getId());
            return;
        }

        DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(ucDoctorId);
        if (ObjectUtil.isNull(doctorVO) || Objects.isNull(doctorVO.getUcUserId())) {
            log.info("医生不存在,ucDoctorId:{}", ucDoctorId);
            return;
        }
        List<NoticePushMqRequest> pushRequest = Collections.singletonList(buildNoticePushMqRequest(ucDoctorId, prescriptionRecom.getName()));
        //医生系统通知
        doctorFacadePlus.batchSendDoctorNotice(pushRequest);

        BsUserInfoVO bsUserInfoVO = ucUserFacadePlus.selectBDByOldDoctorId(doctorVO.getId());
        if (ObjectUtil.isNotNull(bsUserInfoVO)) {
            //发送乐桃消息
            String erpId = bsUserInfoVO.getErpId();
            Map<String, Long> letaoUserIdMap = leTaoUserFacadePlus.mapUserIdsByStaffList(Collections.singletonList(erpId));
            if (ObjectUtil.isNotNull(letaoUserIdMap.get(erpId))) {
                MessageSendBatchRequest sendBatchRequest = buildMessageSendBatchRequest(doctorVO, prescriptionRecom.getName(), letaoUserIdMap.get(erpId));
                leTaoRemoteApiPlus.sendBatch(sendBatchRequest);
            }
        }
        //审核通过完成工单
        completePrescriptionRecomDenied(prescriptionRecom, doctorVO.getUcUserId(), "审核通过");
    }

    private String savePrescriptionRecomAndDiagnosisAndMedicine(DrPrescriptionRecommendDTO dto) {

        // 保存主表
        String prescriptionSn = savePrescriptionRecom(dto);

        // 保存子表
        saveDiagnosisAndDetailAndRelation(dto);

        return prescriptionSn;
    }

    private void saveDiagnosisAndDetailAndRelation(DrPrescriptionRecommendDTO dto) {

        Date now = new Date();
        PrescriptionRecomEntity prescriptionRecom = dto.getPrescriptionRecom();
        // 保存诊断详情表
        savePrescriptionRecomDiagnosis(dto, now, prescriptionRecom);

        // 保存药品详情表
        savePrescriptionRecomDetail(dto, now, prescriptionRecom);

        // 保存协定方关联
        savePrescriptionBusinessRelation(dto, now, prescriptionRecom);
    }

    private void savePrescriptionBusinessRelation(DrPrescriptionRecommendDTO dto, Date now, PrescriptionRecomEntity prescriptionRecom) {
        if (CollectionUtil.isEmpty(dto.getPrescriptionBusinessRelationRequests())) {
            log.info("doctorPrescriptionRecom savePrescriptionBusinessRelation prescription is empty, 协定方为空不需要保存");
            return;
        }
        List<PrescriptionBusinessRelation> relations = new ArrayList<>();
        for (PrescriptionBusinessRelationRequest request : dto.getPrescriptionBusinessRelationRequests()) {
            PrescriptionBusinessRelation relation = BeanMapper.map(request, PrescriptionBusinessRelation.class);
            relation.setBusinessCode(prescriptionRecom.getPrescriptionSn());
            relation.setRelationBusinessCode(request.getRelationBusinessCode());
            relation.setBusinessType(PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue());
            relation.setRelationBusinessType(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue());
            relation.setCreatedBy(dto.getUserId());
            relation.setChangedBy(dto.getUserId());
            relation.setCreatedAt(DateUtil.toLocalDateTime(now));
            relation.setChangedAt(DateUtil.toLocalDateTime(now));
            relation.setDelFlag(false);
            relations.add(relation);
        }
        prescriptionBusinessRelationService.saveBatch(relations);
    }

    private void savePrescriptionRecomDetail(DrPrescriptionRecommendDTO dto, Date now, PrescriptionRecomEntity prescriptionRecom) {
        if (CollectionUtil.isEmpty(dto.getMedicines())) {
            log.info("doctorPrescriptionRecom savePrescriptionRecomDetail medicines is empty, 西药为空不需要保存");
            return;
        }
        List<PrescriptionRecomDetailEntity> details = new ArrayList<>();
        for (WesterMedicineSimpleInfo medicine : dto.getMedicines()) {
            PrescriptionRecomDetailEntity detail = new PrescriptionRecomDetailEntity();
            detail.setRecomType(ChineseConstant.WESTERN);
            detail.setAgencyId(dto.getAgencyId());
            detail.setPrescriptionRecomId(prescriptionRecom.getId());
            detail.setMedicineId(medicine.getMedicineId());
            detail.setMedicineCode(medicine.getMedicineCode());
            detail.setMedicineName(medicine.getMedicineName());
            detail.setMedicineNum(medicine.getMedicineNum());
            detail.setMedicineCycle(medicine.getMedicineCycle());
            detail.setMedicineCycleUnit(medicine.getMedicineCycleUnit());
            detail.setMedicineGrams(BigDecimal.ZERO);
            detail.setCreatedBy(dto.getUserName());
            detail.setChangedBy(dto.getUserName());
            detail.setUsagesJson(medicine.getUsagesJson());
            detail.setCreatedAt(now);
            detail.setChangedAt(now);
            detail.setVersion(0);
            detail.setInvalid(0);
            detail.setEffective(1);
            details.add(detail);
        }
        prescriptionRecomDetailService.saveBatch(details);
    }

    private void savePrescriptionRecomDiagnosis(DrPrescriptionRecommendDTO dto, Date now, PrescriptionRecomEntity prescriptionRecom) {
        List<PrescriptionRecomDiagnosisEntity> diagnosisList = new ArrayList<>();
        log.info("/doctor/update savePrescriptionRecomDiagnosis diagnoses={}, westernDiagnoses={}, chineseDiagnoses={}", dto.getDiagnoses(), dto.getWesternDiagnoses(), dto.getChineseDiagnoses());
        for (DiagnosisSimpleInfo diagnosis : dto.getDiagnoses()) {
            PrescriptionRecomDiagnosisEntity prescriptionRecomDiagnosis = new PrescriptionRecomDiagnosisEntity();
            prescriptionRecomDiagnosis.setRecomType(diagnosis.getRecomType());
            prescriptionRecomDiagnosis.setAgencyId(dto.getAgencyId());
            prescriptionRecomDiagnosis.setPrescriptionRecomId(prescriptionRecom.getId());
            prescriptionRecomDiagnosis.setDiagnosisId(diagnosis.getDiagnosisId());
            prescriptionRecomDiagnosis.setDiagnosisName(diagnosis.getDiagnosisName());
            prescriptionRecomDiagnosis.setCreatedBy(dto.getUserName());
            prescriptionRecomDiagnosis.setChangedBy(dto.getUserName());
            prescriptionRecomDiagnosis.setCreatedAt(now);
            prescriptionRecomDiagnosis.setChangedAt(now);
            prescriptionRecomDiagnosis.setVersion(0);
            prescriptionRecomDiagnosis.setInvalid(0);
            diagnosisList.add(prescriptionRecomDiagnosis);
        }
        prescriptionRecomDiagnosisService.saveBatch(diagnosisList);
    }

    private String savePrescriptionRecom(DrPrescriptionRecommendDTO dto) {

        Date now = new Date();
        String prescriptionSn = prescriptionRecommendHandler.generateCombinedProductCode();
        PrescriptionRecomEntity prescriptionRecom = new PrescriptionRecomEntity();
        prescriptionRecom.setAuditStatus(PrescriptionRecomStatusEnum.TO_AUDIT.getVale());
        prescriptionRecom.setName(dto.getName());
        prescriptionRecom.setRecomType(ChineseConstant.WESTERN);
        prescriptionRecom.setAgencyId(dto.getAgencyId());
        prescriptionRecom.setPrescriptionTaboo(StrUtil.EMPTY);
        prescriptionRecom.setRecomReason(dto.getRecomReason());
        prescriptionRecom.setCreatedAt(now);
        prescriptionRecom.setCreatedBy(dto.getUserName());
        prescriptionRecom.setChangedAt(now);
        prescriptionRecom.setChangedBy(dto.getUserName());
        prescriptionRecom.setVersion(0);
        prescriptionRecom.setInvalid(PrescriptionRecommendConstant.STATUS_INVALID);
        prescriptionRecom.setEffective(1);
        prescriptionRecom.setPrescriptionSource(2);
        prescriptionRecom.setDoctorId(dto.getDoctorId());
        prescriptionRecom.setSourceRemark(StrUtil.EMPTY);
        prescriptionRecom.setFrequency(0);
        prescriptionRecom.setBaseFrequencyNum(0);
        prescriptionRecom.setImageUrl(StrUtil.EMPTY);
        prescriptionRecom.setSuggestWeight(dto.getSuggestWeight());
        prescriptionRecom.setDoctorUseNum(0);
        prescriptionRecom.setSuggestionCycleBegin(dto.getSuggestionCycleBegin());
        prescriptionRecom.setSuggestionCycleEnd(0);
        prescriptionRecom.setTreatmentCourse(dto.getTreatmentCourse() == null ? StrUtil.EMPTY : dto.getTreatmentCourse());
        prescriptionRecom.setSingleTreatmentDays(dto.getSingleTreatmentDays());
        prescriptionRecom.setRecommendReference(JSONUtil.toJsonStr(new ArrayList<>()));
        prescriptionRecom.setUsed(0);
        prescriptionRecom.setDelFlag(0);
        prescriptionRecom.setAssociatedBusinessId(StrUtil.EMPTY);
        prescriptionRecom.setPrescriptionSn(prescriptionSn);
        prescriptionRecom.setUsageDosage(generateUsageDosage(dto.getMedicines()));
        prescriptionRecom.setMedicineTypeInfo(JSONUtil.toJsonStr(dto.getMedicineTypeInfo()));
        prescriptionRecom.setSelfRecommendDoctorInfo(JSONUtil.toJsonStr(dto.getSelfRecommendDoctorInfo()));
        this.save(prescriptionRecom);
        dto.setPrescriptionRecom(prescriptionRecom);
        return prescriptionSn;
    }

    private String generateUsageDosage(List<WesterMedicineSimpleInfo> medicines) {
        StringBuilder sb = new StringBuilder();
        for (WesterMedicineSimpleInfo medicine : medicines) {
            if (sb.length() > 0) {
                sb.append("\n");
            }
            PrescriptionRecomUsageBO usagesEntity = JSONUtil.toBean(medicine.getUsagesJson(), PrescriptionRecomUsageBO.class);
            if (usagesEntity != null) {
                sb.append(usagesEntity.getUsages());
            }
        }
        return sb.toString();
    }

    private boolean systemAuditPrescriptionRecom(DrPrescriptionRecommendDTO dto) {

        PrescriptionRecomAuditEntity audit = this.getDefaultSystemPrescriptionRecomAudit();
        boolean auditResult = prescriptionRecommendHandler.systemAuditPrescriptionRecom(dto, audit);

        // 保存审核记录表
        PrescriptionRecomEntity prescriptionRecom = savePrescriptionRecomAudit(dto, audit);

        if (auditResult) {
            // 如果审核通过了  则更新状态
            Date now = new Date();
            this.update(Wrappers.<PrescriptionRecomEntity>lambdaUpdate()
                    .eq(PrescriptionRecomEntity::getId, prescriptionRecom.getId())
                    .set(PrescriptionRecomEntity::getInvalid, PrescriptionRecommendConstant.STATUS_NORMAL)
                    .set(PrescriptionRecomEntity::getFirstUseTime, now)
                    .set(PrescriptionRecomEntity::getLastUseTime, now)
                    .set(PrescriptionRecomEntity::getAuditStatus, PrescriptionRecomStatusEnum.PASS.getVale()));
            log.info("系统审核通过 更新状态为审核通过 systemAuditPrescriptionRecom auditResult={}", audit);

            // 处理审核后的发送消息及工单：审核成功通知医生和BD，审核失败通知BD
            ThreadUtil.execAsync(() -> doNotifySendMessage(dto));
        } else {
            // 审核不通过  且不为待审核状态时 则更新为待审核
            if (!prescriptionRecom.getAuditStatus().equals(PrescriptionRecomStatusEnum.TO_AUDIT.getVale())) {
                this.update(Wrappers.<PrescriptionRecomEntity>lambdaUpdate()
                        .eq(PrescriptionRecomEntity::getId, prescriptionRecom.getId())
                        .eq(PrescriptionRecomEntity::getInvalid, PrescriptionRecommendConstant.STATUS_INVALID)
                        .set(PrescriptionRecomEntity::getAuditStatus, PrescriptionRecomStatusEnum.TO_AUDIT.getVale()));
                log.info("系统审核不通过 且状态不是待审核，更新状态为待审核 systemAuditPrescriptionRecom auditResult={}", audit);
                completePrescriptionRecomDenied(prescriptionRecom, dto.getUcDoctorId(), PrescriptionRecomStatusEnum.TO_AUDIT.getDesc());
            }
        }
        return auditResult;
    }

    private PrescriptionRecomEntity savePrescriptionRecomAudit(DrPrescriptionRecommendDTO dto, PrescriptionRecomAuditEntity audit) {
        PrescriptionRecomEntity prescriptionRecom = dto.getPrescriptionRecom();
        audit.setPrescriptionId(prescriptionRecom.getId())
                .setPrescriptionSn(prescriptionRecom.getPrescriptionSn())
                .setDoctorId(prescriptionRecom.getDoctorId())
                .setUcDoctorId(dto.getUcDoctorId())
                .setBeforeAuditStatus(prescriptionRecom.getAuditStatus())
                .setCreatedBy(dto.getUcDoctorId().toString())
                .setChangedBy(dto.getUcDoctorId().toString());

        log.info("系统审核结果 systemAuditPrescriptionRecom auditResult={}", audit);
        audit.setRemark("");
        prescriptionRecomAuditService.save(audit);
        return prescriptionRecom;
    }

    private PrescriptionRecomAuditEntity getDefaultSystemPrescriptionRecomAudit() {
        return new PrescriptionRecomAuditEntity()
                .setPrescriptionType(PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue())
                .setAuditType(PrescriptionRecommendConstant.AUDIT_TYPE_SYSTEM)
                .setAuditRole(PrescriptionRecommendConstant.AUDIT_ROLE_SYSTEM)
                .setAuditName(PrescriptionRecommendConstant.AUDIT_NAME_SYSTEM)
                .setAuditUserId(PrescriptionRecommendConstant.AUDIT_USER_ID_SYSTEM);
    }

    private DoctorVO checkDoctorStatus(DrPrescriptionRecommendDTO drPrescriptionRecommendDTO) {
        Long userId = UserUtil.getUserId();
        DoctorVO doctorVO = doctorFacadePlus.selectSingleByUcUserId(userId);
        AssertUtils.notTrue(doctorVO.getUcUserId() == null, "查询医生信息失败");
        AssertUtils.notTrue(!doctorVO.getId().equals(drPrescriptionRecommendDTO.getDoctorId()), "医生信息异常");
        AssertUtils.notTrue(doctorVO.getRecordStatus() != 2, "医生备案状态未通过");

        drPrescriptionRecommendDTO.setAgencyId(doctorVO.getAgencyId());
        drPrescriptionRecommendDTO.setUcDoctorId(doctorVO.getUcUserId());
        drPrescriptionRecommendDTO.setPrescriptionSource(2);
        drPrescriptionRecommendDTO.setUserName(doctorVO.getName());
        drPrescriptionRecommendDTO.setUserId(doctorVO.getUcUserId());
        drPrescriptionRecommendDTO.setRole(AccountTypeEnum.DOCTOR.getValue());

        List<DiagnosisSimpleInfo> diagnoses = drPrescriptionRecommendDTO.getDiagnoses();
        if (CollectionUtil.isNotEmpty(drPrescriptionRecommendDTO.getWesternDiagnoses())) {
            diagnoses.addAll(drPrescriptionRecommendDTO.getWesternDiagnoses());
        }
        if (CollectionUtil.isNotEmpty(drPrescriptionRecommendDTO.getChineseDiagnoses())) {
            diagnoses.addAll(drPrescriptionRecommendDTO.getChineseDiagnoses());
        }

        return doctorVO;
    }

    /**
     * 参数校验
     * 诊断校验：
     * 必填至少1个，最多10个
     * 包含协定方时必须包含中医证型
     *
     * 药品校验：
     * 西药/中成药/不超过5个
     * 协定方不超过5个
     * 药品都上架状态
     * 药品都有用法用量
     *
     * 推荐处方名：
     * 不重复
     *
     * 校验新特药总价 > 400：查询新特药商品总价
     */
    private void checkAddDoctorPrescriptionRecomParam(DrPrescriptionRecommendDTO dto) {

        // 校验诊断
        List<DiagnosisSimpleInfo> diagnoses = dto.getDiagnoses();
        prescriptionRecommendHandler.checkDiagnoses(dto.getDiagnoses());

        // 校验协定方 不让传
        AssertUtils.notTrue(CollectionUtil.isNotEmpty(dto.getPrescriptionBusinessRelationRequests()), "暂不支持传协定方");


        // 校验药品 校验新特药总价 > 400
        prescriptionRecommendHandler.checkMedicine(dto.getMedicines(), dto.getPrescriptionBusinessRelationRequests(), diagnoses, dto);

        // 校验处方名称重复
        prescriptionRecommendHandler.checkPrescriptionRecommendNameRepeat(dto.getName(), dto.getPrescriptionRecommendId());

        // 药品组合查重
        prescriptionRecommendHandler.checkPrescriptionRecommendMedicineRepeat(dto);

    }

    @Override
    public DrPrescriptionRecommendVO doctorPrescriptionRecomDetail(Long prescriptionRecommendId) {

        // 校验备案状态
        Long userId = UserUtil.getUserId();
        DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(userId);
        AssertUtils.notTrue(doctorVO.getUcUserId() == null, "查询医生信息失败");

        PrescriptionRecomEntity prescriptionRecom = this.getById(prescriptionRecommendId);
        AssertUtils.notNull(prescriptionRecom, "未查询到该推荐处方");
        String selfRecommendDoctorInfoStr = prescriptionRecom.getSelfRecommendDoctorInfo();
        List<Long> selfRecommendDoctorInfo = StrUtil.isEmpty(selfRecommendDoctorInfoStr) ? new ArrayList<>() : JSONUtil.toList(selfRecommendDoctorInfoStr, Long.class);
        AssertUtils.notTrue(!prescriptionRecom.getDoctorId().equals(doctorVO.getId())
                && (CollectionUtil.isEmpty(selfRecommendDoctorInfo) || !selfRecommendDoctorInfo.contains(userId)), "暂无权限");

        DrPrescriptionRecommendVO recommendVO = prescriptionRecommendHandler.transPrescriptionRecomToDrPrescriptionRecommendVO(prescriptionRecom);
//        // 查询协定方详情
//        String prescriptionSn = prescriptionRecom.getPrescriptionSn();
//        Map<String, List<PrescriptionSimpleVO>> prescriptionSimpleVOMap = prescriptionService.queryPrescriptionRelation(CollUtil.newHashSet(prescriptionSn));
//        List<PrescriptionSimpleVO> simpleVOS = prescriptionSimpleVOMap.get(prescriptionSn);

        return recommendVO;
    }

    @Override
    public PageVO<DrPrescriptionRecommendVO> doctorPrescriptionRecomList(DrPrescriptionRecommendListDTO dto) {

        // 查询 来源为医生&是当前账号  关联推荐医生中有该医生ID的推荐处方
        Long userId = UserUtil.getUserId();
        DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(userId);
        AssertUtils.notTrue(doctorVO.getUcUserId() == null, "查询医生信息失败");
        dto.setDoctorId(doctorVO.getId());
        dto.setUcDoctorId(userId);
        dto.setAgencyId(doctorVO.getAgencyId());

        // 搜索医生自己的 或者 关联推荐医生中有该医生ID的推荐处方 按照推荐处方最新的更新时间从新到旧排列
        Page<PrescriptionRecomEntity> pageParam = new Page<>(dto.getPageNo(), dto.getPageSize());
        IPage<PrescriptionRecomEntity> page = this.baseMapper.getPrescriptionRecomListByDTO(pageParam, dto);

        if (CollectionUtil.isEmpty(page.getRecords())) {
            return PageVO.newBuilder().pageNo(dto.getPageNo()).pageSize(dto.getPageSize()).totalCount((int)page.getTotal()).result(new ArrayList<>()).build();
        }
        List<DrPrescriptionRecommendVO> vos = prescriptionRecommendHandler.transPrescriptionRecomToDrPrescriptionRecommendVOBatch(page.getRecords());
        return PageVO.newBuilder().pageNo(dto.getPageNo()).pageSize(dto.getPageSize()).totalCount((int)page.getTotal()).result(vos).build();
    }

    @Override
    public PageVO<DrPrescriptionRecommendVO> platformPrescriptionRecomList(DrPrescriptionRecommendListDTO dto) {
        Long userId = UserUtil.getUserId();
        DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(userId);
        AssertUtils.notTrue(doctorVO.getUcUserId() == null, "查询医生信息失败");
        dto.setDoctorId(doctorVO.getId());
        dto.setUcDoctorId(userId);
        dto.setAgencyId(doctorVO.getAgencyId());
        Page<PrescriptionRecomEntity> pageParam = new Page<>(dto.getPageNo(), dto.getPageSize());
        IPage<PrescriptionRecomEntity> page = this.baseMapper.platformPrescriptionRecomList(pageParam, dto);
        if (CollectionUtil.isEmpty(page.getRecords())) {
            return PageVO.newBuilder().pageNo(dto.getPageNo()).pageSize(dto.getPageSize()).totalCount((int)page.getTotal()).result(new ArrayList<>()).build();
        }
        List<DrPrescriptionRecommendVO> vos = prescriptionRecommendHandler.transPrescriptionRecomToDrPrescriptionRecommendVOBatch(page.getRecords());
        return PageVO.newBuilder().pageNo(dto.getPageNo()).pageSize(dto.getPageSize()).totalCount((int)page.getTotal()).result(vos).build();
    }

    /**
     * 搜索医生推荐处方带分类
     *
     * @param drPrescriptionRecommendListDTO
     * @return
     */
    @Override
    public PageVO<com.drstrong.health.common.vo.prescription.DrPrescriptionRecommendVO> doctorPrescriptionRecomListV2(com.drstrong.health.common.dto.prescription.DrPrescriptionRecommendListDTO drPrescriptionRecommendListDTO, Integer source) {
        Long userId = drPrescriptionRecommendListDTO.getUcDoctorId();
        DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(userId);
        AssertUtils.notTrue(doctorVO.getUcUserId() == null, "查询医生信息失败");
        drPrescriptionRecommendListDTO.setDoctorId(doctorVO.getId());
        drPrescriptionRecommendListDTO.setUcDoctorId(userId);
        drPrescriptionRecommendListDTO.setAgencyId(doctorVO.getAgencyId());
        // 搜索医生自己的 或者 关联推荐医生中有该医生ID的推荐处方 按照推荐处方最新的更新时间从新到旧排列
        Page<PrescriptionRecomEntity> pageParam = new Page<>(drPrescriptionRecommendListDTO.getPageNo(), drPrescriptionRecommendListDTO.getPageSize());
        IPage<PrescriptionRecomEntity> page;
        if (source == 0) {
            //平台推荐
            page = this.baseMapper.getPrescriptionRecomListByDTOV2(pageParam, drPrescriptionRecommendListDTO);
        } else {
            //我的
            DrPrescriptionRecommendListDTO dto = new DrPrescriptionRecommendListDTO();
            BeanUtil.copyProperties(drPrescriptionRecommendListDTO,dto);
            page = this.baseMapper.getPrescriptionRecomListByDTO(pageParam, dto);
        }
        if (CollectionUtil.isEmpty(page.getRecords())) {
            return PageVO.newBuilder().pageNo(drPrescriptionRecommendListDTO.getPageNo()).pageSize(drPrescriptionRecommendListDTO.getPageSize()).totalCount((int)page.getTotal()).result(new ArrayList<>()).build();
        }
        List<DrPrescriptionRecommendVO> vos = prescriptionRecommendHandler.transPrescriptionRecomToDrPrescriptionRecommendVOBatch(page.getRecords());
        return PageVO.newBuilder().pageNo(drPrescriptionRecommendListDTO.getPageNo()).pageSize(drPrescriptionRecommendListDTO.getPageSize()).totalCount((int)page.getTotal()).result(vos).build();
    }

    /**
     * 医生端推荐处方联想词简略列表
     *
     * @param drPrescriptionRecommendListDTO
     * @return
     */
    @Override
    public PageVO<com.drstrong.health.common.vo.prescription.DrPrescriptionRecommendVO> singlePrescriptionRecomList(com.drstrong.health.common.dto.prescription.DrPrescriptionRecommendListDTO drPrescriptionRecommendListDTO) {
        Long userId = drPrescriptionRecommendListDTO.getUcDoctorId();
        DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(userId);
        AssertUtils.notTrue(doctorVO.getUcUserId() == null, "查询医生信息失败");
        drPrescriptionRecommendListDTO.setDoctorId(doctorVO.getId());
        drPrescriptionRecommendListDTO.setUcDoctorId(userId);
        drPrescriptionRecommendListDTO.setAgencyId(doctorVO.getAgencyId());
        // 搜索医生自己的 或者 关联推荐医生中有该医生ID的推荐处方 按照推荐处方最新的更新时间从新到旧排列
        Page<PrescriptionRecomEntity> pageParam = new Page<>(drPrescriptionRecommendListDTO.getPageNo(), drPrescriptionRecommendListDTO.getPageSize());
        IPage<PrescriptionRecomEntity> page= this.baseMapper.getPrescriptionRecomListByDTOV2(pageParam, drPrescriptionRecommendListDTO);
        if (CollectionUtil.isEmpty(page.getRecords())) {
            return PageVO.newBuilder().pageNo(drPrescriptionRecommendListDTO.getPageNo()).pageSize(drPrescriptionRecommendListDTO.getPageSize()).totalCount((int)page.getTotal()).result(new ArrayList<>()).build();
        }
        return PageVO.newBuilder().pageNo(drPrescriptionRecommendListDTO.getPageNo()).pageSize(drPrescriptionRecommendListDTO.getPageSize()).totalCount((int)page.getTotal()).result(page.getRecords()).build();
    }

    @Override
    public void deleteDoctorPrescriptionRecom(DrPrescriptionRecommendDeleteDTO drPrescriptionRecommendDeleteDTO) {

        // 校验备案状态
        Date now = new Date();
        Long userId = UserUtil.getUserId();
        DoctorVO doctorVO = doctorFacadePlus.selectByUcDoctorId(userId);
        AssertUtils.notTrue(doctorVO.getUcUserId() == null, "查询医生信息失败");

        PrescriptionRecomEntity prescriptionRecom = this.getById(drPrescriptionRecommendDeleteDTO.getPrescriptionRecommendId());
        AssertUtils.notNull(prescriptionRecom, "未查询到该推荐处方");
        String selfRecommendDoctorInfoStr = prescriptionRecom.getSelfRecommendDoctorInfo();
        List<Long> selfRecommendDoctorInfo = StrUtil.isEmpty(selfRecommendDoctorInfoStr) ? new ArrayList<>() : JSONUtil.toList(selfRecommendDoctorInfoStr, Long.class);
        AssertUtils.notTrue(!prescriptionRecom.getDoctorId().equals(doctorVO.getId()) && (CollectionUtil.isEmpty(selfRecommendDoctorInfo)
                || !selfRecommendDoctorInfo.contains(userId)), "您无删除权限，无法删除");


        String operateAction = "";
        if (!prescriptionRecom.getDoctorId().equals(doctorVO.getId())) {
            AssertUtils.notTrue(CollectionUtil.isEmpty(selfRecommendDoctorInfo) || !selfRecommendDoctorInfo.contains(userId), "您无删除权限，无法删除");
            // 处理删除关联关系
            selfRecommendDoctorInfo.remove(userId);
            this.update(Wrappers.<PrescriptionRecomEntity>lambdaUpdate()
                    .eq(PrescriptionRecomEntity::getId, prescriptionRecom.getId())
                    .set(PrescriptionRecomEntity::getSelfRecommendDoctorInfo, JSONUtil.toJsonStr(selfRecommendDoctorInfo))
                    .set(PrescriptionRecomEntity::getChangedBy, doctorVO.getName())
                    .set(PrescriptionRecomEntity::getChangedAt, now));
            operateAction = "删除关联自荐医生";
        } else {
            // 处理删除医生自己的推荐处方
            // 删除主表
            this.removeByPrescriptionRecomId(drPrescriptionRecommendDeleteDTO.getPrescriptionRecommendId(), now, doctorVO.getName());
            // 根据prescriptionRecomId逻辑删除两张子表  根据 prescriptionSn 删除关联关系表
            prescriptionRecomDetailService.logicRemoveByPrescriptionRecomId(prescriptionRecom.getId(), now, userId);
            prescriptionRecomDiagnosisService.logicRemoveByPrescriptionRecomId(prescriptionRecom.getId(), now, userId);
            prescriptionBusinessRelationService.logicRemoveByPrescriptionSn(prescriptionRecom.getPrescriptionSn(), now, userId);
            operateAction = "删除医生推荐处方";
        }
        // 记录操作日志
        prescriptionRecommendHandler.addOperationLog(PrescriptionRecommendConstant.OPERATE_TYPE_DELETE,
                prescriptionRecom.getId().toString(), operateAction, doctorVO.getName() + "{" + doctorVO.getId() + "}");

        //完成处方审核未通过工单
        completePrescriptionRecomDenied(prescriptionRecom, userId, DelFlagEnum.IS_DELETED.getValue());
    }

    @Override
    public void removeByPrescriptionRecomId(Long drPrescriptionRecommendId, Date now, String changedBy) {
        this.update(Wrappers.<PrescriptionRecomEntity>lambdaUpdate()
                .set(PrescriptionRecomEntity::getDelFlag, 1)
                .set(PrescriptionRecomEntity::getChangedBy, changedBy)
                .set(PrescriptionRecomEntity::getChangedAt, now)
                .eq(PrescriptionRecomEntity::getId, drPrescriptionRecommendId)
                .set(PrescriptionRecomEntity::getChangedBy, changedBy));
    }

    @Override
    public void updateAuditStatusByPrescriptionSn(String prescriptionSn, Integer auditStatus, String changedBy) {
        log.info("修改推荐处方审核状态，prescriptionSn:{},auditStatus:{},changedBy:{}", prescriptionSn, auditStatus, changedBy);
        this.update(Wrappers.<PrescriptionRecomEntity>lambdaUpdate()
                .set(PrescriptionRecomEntity::getAuditStatus, auditStatus)
                .set(PrescriptionRecomEntity::getChangedAt, DateUtil.now())
                .set(PrescriptionRecomEntity::getChangedBy, changedBy)
                .eq(PrescriptionRecomEntity::getPrescriptionSn, prescriptionSn));
    }

    @Override
    public Map<Long, BigDecimal> getPrescriptionPriceByPreIds(List<Long> preIds) {
        //推荐处方总金额
        if(CollUtil.isEmpty(preIds)){
            return MapUtil.empty();
        }
        List<PrescriptionRecom> prescriptionRecoms = prescriptionRecommendMapper.selectListIdList(preIds);
        if(CollUtil.isEmpty(prescriptionRecoms)){
            return MapUtil.empty();
        }
        Map<Long, BigDecimal> priceResult = MapUtil.newHashMap(preIds.size());
        Map<Integer, List<PrescriptionRecom>> agencyPrescriptionRecomMap = prescriptionRecoms.stream()
                .collect(Collectors.groupingBy(PrescriptionRecom::getAgencyId));

        List<PrescriptionRecomDetail> prescriptionRecomDetails = prescriptionRecommendMapper.getDetailsByRecomIdList(preIds);

        Map<Long, List<PrescriptionRecomDetail>> prescriptionRecomDetailsMap = prescriptionRecomDetails.stream()
                .collect(Collectors.groupingBy(PrescriptionRecomDetail::getPrescriptionRecomId));

        Map<Long, ProductSkuBO> skuMap = Maps.newHashMap();
        Map<String, ProductSkuInfoVO> productSkuInfoVOMap= Maps.newHashMap();
        if (healthMallConfig.getRecommendAddToMallCart()) {
            agencyPrescriptionRecomMap.forEach((agencyId, preList) -> {
                List<Long> prescriptionRecomIds = preList.stream().map(PrescriptionRecom::getId).collect(Collectors.toList());

                List<PrescriptionRecomDetail> recomDetails = new ArrayList<>();
                for (Long prescriptionRecomId : prescriptionRecomIds) {
                    List<PrescriptionRecomDetail> recomDetailList = prescriptionRecomDetailsMap.get(prescriptionRecomId);
                    if(CollUtil.isNotEmpty(recomDetailList)){
                        recomDetails.addAll(recomDetailList);
                    }
                }

                List<RecommendSkuInfo> recommendSkuInfoList = Lists.newArrayList();
                for (PrescriptionRecomDetail detail : recomDetails) {
                    recommendSkuInfoList.add(RecommendSkuInfo.builder()
                            .skuId(detail.getMedicineId())
                            .quantity(detail.getMedicineNum())
                            .build());
                }
                RecommendSkuRequest recommendSkuRequest = RecommendSkuRequest.builder()
                        .agencyId(agencyId)
                        .enableCompatibleOld(Boolean.TRUE)
                        .recommendSkuInfoList(recommendSkuInfoList)
                        .build();
                productSkuInfoVOMap.putAll(productBussinessRemoteApi.getProductSkuInfo(recommendSkuRequest).getData().stream().collect(Collectors.toMap(ProductSkuInfoVO::joinSkuIdAndQuantity, Function.identity())));
            });
        } else {
            Set<Long> skuIds = prescriptionRecomDetails.stream().map(PrescriptionRecomDetail::getMedicineId).collect(Collectors.toSet());
            skuMap = b2cFeignClient.getSkuMap(skuIds);
        }

        for (Long preId : preIds) {
            List<PrescriptionRecomDetail> prescriptionRecomDetailList = prescriptionRecomDetailsMap.get(preId);
            List<Sku> skus = new ArrayList<>();
            BigDecimal totalAmt = BigDecimal.ZERO;
            if (CollUtil.isNotEmpty(prescriptionRecomDetailList)) {
                for (PrescriptionRecomDetail prescriptionRecomDetail : prescriptionRecomDetailList) {
                    Sku sku = new Sku();
                    Long skuId = prescriptionRecomDetail.getMedicineId();
                    sku.setSkuId(skuId);
                    ProductSkuBO skuBO = null;
                    if (healthMallConfig.getRecommendAddToMallCart()) {
                        ProductSkuInfoVO productSkuInfoVO = productSkuInfoVOMap.get(String.join(StrUtil.DASHED, prescriptionRecomDetail.getMedicineId().toString(), String.valueOf(prescriptionRecomDetail.getMedicineNum())));
                        if (Objects.nonNull(productSkuInfoVO)) {
                            skuBO = productSkuInfoVO.getProductSkuBO();
                        }
                    } else {
                        skuBO = skuMap.get(skuId);
                    }
                    if (Objects.nonNull(skuBO)) {
                        sku.setName(skuBO.getName());
                        sku.setMedicineAttributeId(skuBO.getDefaultFlag());
                        sku.setQuantity(prescriptionRecomDetail.getMedicineNum());
                        if (healthMallConfig.getRecommendAddToMallCart()) {
                            sku.setSkuLabelInfoVOList(skuBO.getSkuLabelInfoVOList());
                        }
                        skus.add(sku);
                        totalAmt = totalAmt.add(calculateTotalAmt(skuBO.getSalePrice(), prescriptionRecomDetail.getMedicineNum()));
                    }
                }
            }
            priceResult.put(preId, totalAmt);
        }

        // 加上关联协定方价格
        addXdfPrice(prescriptionRecoms, priceResult);
        return priceResult;
    }

    /**
     * 开西/中成药页推荐处方逻辑：（自荐2+平台2+推广1）
     * 1、推荐范围：该诊断下关联的推荐处方和协定方，自荐2+平台2+推广1
     * （1）自荐协定方：当前医生的产权协定方；原“自研”标识改成“自荐”；
     * （2）自荐推荐处方：A、医生自己推荐的处方，来源标识为“医生”；B、关联来源为“医生”的推荐处方；
     * （3）自荐关联协定方：关联推荐医生为当前医生的合作协定方；
     * （4）平台推荐处方：医学部和采购部结合平台常用诊断下的新特药组成的推荐处方，来源标识为“平台”；
     * （5）平台协定方：来源为“平台”的协定方；
     * （6）推广协定方：来源为“合作”的协定方；
     *
     * 2、排序
     * （1）优先推荐医生自荐协定方和自荐推荐处方，按照上架时间由近及远依次排序；再取自建关联协定方，按照上架时间由近及远依次排序；取2个；
     * （2）其次是医学部配置的平台推荐处方和平台协定方：按照排序值由高到低依次排序，平台推荐处方和平台协定方排序值结合比对；若平台推荐处方有关联当前自荐医生，则自荐医生的平台推荐处方优先展示在最前面；取2个；
     * （3）最后是推广协定方：根据合作协定方有效率（自定义/实际值）和开具数（自定义+实际值）各50%权重算出的合计值由高到低依次排序，取合计值最高的协定方；后续会考虑商务合作的推荐处方；取1个；
     * eg：男性前列腺炎下诊断下有两个合作协定方：（待定）
     * 减压宁神方：有效率90%（后台设置有效率取自定义）*0.5+开具数539（自定义400+实际139）*0.5=314.5
     * 前列解通方：有效率88%（后台设置有效率取实际）*0.5+开具数410（自定义210+实际200）*0.5=249
     * （4）去重：推广位的合作协定方若与自荐协定方重复，则取下一排序值的合作协定方；
     * （5）候补：推荐位按照自荐2+平台2+推广1模式组成，若自荐方不足2个，或者推广方不足1个，则增加平台推荐处方和协定方个数，最多5个；
     *
     * 3、交互调整：
     * （1）根据不同类型推荐处方展示对应的标识，分别为“自荐”、“平台”、“推广”；
     * （2）推荐处方展示处方名称/协定方名称，方子金额和用药周期；
     * （3）点击下拉箭头，展开方子更多内容；可收起；协定方展示功效，推荐处方展示药品组成；
     * （4）点击详情，进入到推荐处方/协定方详情页；
     * （5）点击更多，进入到导入处方-推荐处方列表页；
     * @param queryVO
     * @return
     */
    @Override
    public List<RecommendPrescriptionVO> selectNewRecomRecommendPrescriptionVO(PrescriptionRecommendSumQueryVO queryVO) {
        if (Objects.equals(switchFlag, YesNoEnum.NO.getValue())) {
            return Lists.newArrayList();
        }
        // 诊断的转化 目前不需要转化
        // List<Long> diagnosisIdList = prescriptionRecommendHandler.transToDiagnosisIdList(queryVO);
        List<Long> diagnosisIdList = queryVO.getDiagnoses().stream().map(Diagnosis::getId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(diagnosisIdList)) {
            log.info("诊断转化后为空，返回空");
            return Lists.newArrayList();
        }
        List<Integer> agencyIdList = new ArrayList<>();
        agencyIdList.add(AgencyContant.ALL_AGENCY);
        // 获取医生互联网医院id
        DoctorVO doctorVO = doctorFacadePlus.selectSingleByUcUserId(queryVO.getUcDoctorId());
        Integer agencyId = doctorVO.getAgencyId();
        agencyIdList.add(agencyId);

        /**
         * 开西/中成药页推荐处方逻辑：（自荐2+平台2+推广1）
         * 1、推荐范围：该诊断下关联的推荐处方和协定方，自荐2+平台2+推广1
         * （1）自荐协定方：当前医生的产权协定方；原“自研”标识改成“自荐”；
         * （2）自荐推荐处方：A、医生自己推荐的处方，来源标识为“医生”；B、关联来源为“医生”的推荐处方；
         * （3）自荐关联协定方：关联推荐医生为当前医生的合作协定方；
         * （4）平台推荐处方：医学部和采购部结合平台常用诊断下的新特药组成的推荐处方，来源标识为“平台”；
         * （5）平台协定方：来源为“平台”的协定方；
         * （6）推广协定方：来源为“合作”的协定方；
         */
        // 查询 推荐处方表 prescription_recom的数据  条件：1 未删除 互联网医院 状态有效 西药推荐处方 2 关联诊断 3 类型为平台  或者（类型为医生 且doctorId或者self_recommend_doctor_info中包含该医生）
        List<RecommendPrescriptionVO> prescriptionRecoms = prescriptionRecommendMapper.getSuggestWesternPrescriptionRecomV3(diagnosisIdList, agencyIdList, doctorVO.getId(), doctorVO.getUcUserId());

        // 查询协定方表 prescription 条件：1 关联诊断 2 互联网医院 中药 3 关联诊断
//        List<RecommendPrescriptionVO> prescriptions = prescriptionMapper.queryRecommendProtocolPrescription(diagnosisIdList, agencyIdList, doctorVO.getUserId());
         List<RecommendPrescriptionVO> prescriptions = prescriptionMapper.queryRecommendProtocolPrescriptionV3(diagnosisIdList, agencyIdList);

        // 分类：自荐   平台   推广
        List<RecommendPrescriptionVO> resultVO = new ArrayList<>();
        List<RecommendPrescriptionVO> selfRecommendation = new ArrayList<>();
        List<RecommendPrescriptionVO> platForm = new ArrayList<>();
        List<RecommendPrescriptionVO> promotion = new ArrayList<>();

        // 按类型分组 并初始化诊断和类型排序参数
        groupingPrescriptionRecomAndInitDiagnosisSort(doctorVO, prescriptionRecoms, prescriptions, selfRecommendation, platForm, promotion, diagnosisIdList);

        /**
         * 总结：
         * 自荐排序优先级：诊断>类型>最新上架时间
         * 平台排序优先级：诊断>类型>排序值
         * 推广排序优先级：诊断>开具数>有效率
         2、排序
         （1）优先推荐医生自荐协定方和自荐推荐处方，按照上架时间由近及远依次排序；再取自建关联协定方，按照上架时间由近及远依次排序；取2个；
         （2）其次是医学部配置的平台推荐处方和平台协定方：按照排序值由高到低依次排序，平台推荐处方和平台协定方排序值结合比对；若平台推荐处方有关联当前自荐医生，则自荐医生的平台推荐处方优先展示在最前面；取2个；
         （3）最后是推广协定方：根据合作协定方有效率（自定义/实际值）和开具数（自定义+实际值）各50%权重算出的合计值由高到低依次排序，取合计值最高的协定方；后续会考虑商务合作的推荐处方；取1个；
         eg：男性前列腺炎下诊断下有两个合作协定方：（待定）
         减压宁神方：有效率90%（后台设置有效率取自定义）*0.5+开具数539（自定义400+实际139）*0.5=314.5
         前列解通方：有效率88%（后台设置有效率取实际）*0.5+开具数410（自定义210+实际200）*0.5=249
         （4）去重：推广位的合作协定方若与自荐协定方重复，则取下一排序值的合作协定方；
         （5）候补：推荐位按照自荐2+平台2+推广1模式组成，若自荐方不足2个，或者推广方不足1个，则增加平台推荐处方和协定方个数，最多5个；
         */

        Integer selfRecommendationNum = queryVO.getSelfRecommendationNum();
        Integer platformNum = queryVO.getPlatformNum();
        Integer promotionNum = queryVO.getPromotionNum();

        if (selfRecommendationNum > 0) {
            // 自荐类型 排序
            if (CollectionUtil.isNotEmpty(selfRecommendation)) {
                selfRecommendation = selfRecommendation.stream()
                        .sorted(Comparator.comparingInt(RecommendPrescriptionVO::getDiagnosisSort)    // 按诊断
                                .thenComparing(Comparator.comparingInt(RecommendPrescriptionVO::getSortType)) // 按sortType升序排序
                                .thenComparing(RecommendPrescriptionVO::getLastUseTime, Comparator.reverseOrder())) // 然后按lastUseTime降序排序
                        .collect(Collectors.toList());
            }
            // 多了就减少 少了后面候补
            if (selfRecommendation.size() > selfRecommendationNum) {
                selfRecommendation = selfRecommendation.subList(0, selfRecommendationNum);
            }
        } else {
            selfRecommendation.clear();
        }


        // 平台类型排序
        if (CollectionUtil.isNotEmpty(platForm)) {
            platForm = platForm.stream()
                    .sorted(Comparator.comparingInt(RecommendPrescriptionVO::getDiagnosisSort)    // 按诊断排序
                            .thenComparing(RecommendPrescriptionVO::getSortType) // 然后按sortType升序
                            .thenComparing(RecommendPrescriptionVO::getSuggestWeight, Comparator.reverseOrder())) // 然后按排序值suggestWeight降序排序
                    .collect(Collectors.toList());
        }

        // 去重  去掉自荐中的数据
        if (CollectionUtil.isNotEmpty(promotion)) {
            if (CollectionUtil.isNotEmpty(selfRecommendation)) {
                Set<Long> selfRecommendationIds = selfRecommendation.stream().map(RecommendPrescriptionVO::getId).collect(Collectors.toSet());
                promotion = promotion.stream().filter(i -> !selfRecommendationIds.contains(i.getId())).collect(Collectors.toList());
            }
        }

        if (promotionNum > 0) {
            // 推广协定方排序
            if (CollectionUtil.isNotEmpty(promotion)) {
                //有效率赋值 再排序
                setEffectiveInfo(doctorVO, promotion);

                promotion = promotion.stream()
                        .sorted(Comparator.comparing(RecommendPrescriptionVO::getDiagnosisSort)
                                .thenComparing(RecommendPrescriptionVO::getFrequency, Comparator.reverseOrder())
                                .thenComparing(RecommendPrescriptionVO::getEffectiveRate,
                                        Comparator.nullsLast(Comparator.comparing((String s) -> {
                                            if (StrUtil.isEmpty(s)) {
                                                return 0;
                                            }
                                            String percentage = s.replaceAll("%", "");
                                            return -1 * Integer.parseInt(percentage);
                                        }))))
                        .collect(Collectors.toList());
            }

            // 取值
            if (CollectionUtil.isNotEmpty(promotion)) {
                if (promotion.size() >= promotionNum) {
                    promotion = promotion.subList(0, promotionNum);
                }
            }
        } else {
            promotion.clear();
        }

        // 处理候补
        int finalPlatFormSize = selfRecommendationNum + platformNum + promotionNum - selfRecommendation.size() - promotion.size();
        if (platForm.size() >= finalPlatFormSize) {
            platForm = platForm.subList(0, finalPlatFormSize);
        }

        if (CollectionUtil.isNotEmpty(selfRecommendation)) {
            selfRecommendation.stream().forEach(i -> i.setRecomLabel("自荐"));
            resultVO.addAll(selfRecommendation);
        }
        if (CollectionUtil.isNotEmpty(platForm)) {
            platForm.stream().forEach(i -> i.setRecomLabel("平台"));
            resultVO.addAll(platForm);
        }
        if (CollectionUtil.isNotEmpty(promotion)) {
            promotion.stream().forEach(i -> i.setRecomLabel("推广"));
            resultVO.addAll(promotion);
        }

        List<RecommendPrescriptionVO> westerVOS = resultVO.stream().filter(i -> i.getPrescriptionBusinessType() == 4).collect(Collectors.toList());
        List<RecommendPrescriptionVO> prescriptionVOS = resultVO.stream().filter(i -> i.getPrescriptionBusinessType() == 1).collect(Collectors.toList());

        // 补充其他信息
        if (CollectionUtils.isNotEmpty(westerVOS)) {
            generateRecommentPrescriptionsV3(westerVOS, agencyId, doctorVO);
            RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
            CompletableFuture<String> fillCompletedCourseFuture = CompletableFuture.supplyAsync(() -> {
                RequestContextHolder.setRequestAttributes(requestAttributes);
                return fillCompletedCourseV2(westerVOS, queryVO.getPatientId());
            });

            fillDoctorUseNum(westerVOS);
            fillEffectivenessForRecommendPrescriptionVO(westerVOS);
            fillOwner(westerVOS, queryVO.getUcDoctorId());
            fillCompletedCourseFuture.join();

            // 补充协定方信息
            Set<String> codeSet = westerVOS.stream().map(RecommendPrescriptionVO::getPrescriptionSn).collect(Collectors.toSet());
            //推荐处方关联的协定方
            Map<String, List<PrescriptionSimpleVO>> prescriptionSimpleVOMap = prescriptionService.queryPrescriptionRelation(codeSet);
            westerVOS.forEach(s -> {
                List<PrescriptionSimpleVO> vos = prescriptionSimpleVOMap.getOrDefault(s.getPrescriptionSn(), Collections.emptyList());
                s.setRelationPrescriptionList(vos);
                //推荐处方金额 元
                BigDecimal price = NumberUtil.toBigDecimal(s.getTotalAmount());
                //关联协定方总金额 单个金额*关联数量
                BigDecimal xdfPrice = vos.stream().map(prescription -> prescription.getPrice().multiply(BigDecimal.valueOf(prescription.getNum()))).reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal total = NumberUtil.add(price, xdfPrice);
                s.setTotalAmount(NumberUtil.toStr(total));
                s.setTotalAmt(BigDecimalUtil.Y2F(total).intValue());
            });
        }

        if (CollUtil.isNotEmpty(prescriptionVOS)) {
            //有效率赋值
            setEffectiveInfo(doctorVO, prescriptionVOS);
        }

        // 设置 owner
        resultVO.forEach(r -> {
            if (PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue().equals(r.getPrescriptionBusinessType())) {
                r.setOwner(CollUtil.isNotEmpty(r.getSelfRecommendDoctorUcId()) && r.getSelfRecommendDoctorUcId().contains(doctorVO.getUcUserId().intValue()) ? 1 : 0);
            } else {
                r.setOwner(ObjectUtil.defaultIfNull(r.getOwner(), 0));
            }
            r.setSelfRecommendDoctorUcId(Collections.emptyList());
        });
        return resultVO;
    }

    private void setEffectiveInfo(DoctorVO doctorVO, List<RecommendPrescriptionVO> prescriptionVOS) {
        Set<String> prescriptionSnList = prescriptionVOS.stream().map(RecommendPrescriptionVO::getPrescriptionSn).collect(Collectors.toSet());
        Map<String, PrescriptionEffectivenessDTO> effectivenessMap = getEffectivenessMap(prescriptionSnList);
        prescriptionVOS.forEach(p -> {
            PrescriptionEffectivenessDTO effectivenessDTO = effectivenessMap.get(p.getPrescriptionSn());
            if (ObjectUtil.isNull(effectivenessDTO)) {
                p.setEffectiveRate(StrUtil.EMPTY);
                p.setEffectiveRateFlag(false);
            }
            p.setEffectiveRate(effectivenessDTO.getEffectiveRate());
            p.setEffectiveRateFlag(effectivenessDTO.isEffectiveRateFlag());
            p.setTotalAmount(String.valueOf(BigDecimalUtil.F2Y(p.getPrice())));
            if (ObjectUtil.equals(p.getSourceType(), PrescriptionSourceTypeEnum.COOPERATION.getValue())) {
                p.setOwner(ObjectUtil.equals(doctorVO.getUcUserId(), p.getSourceUcId()) ? 1 : 0);
            }
        });
    }

    @Override
    public PrescriptionRecomVO getPrescriptionRecomById(Long prescriptionRecomId) {
        PrescriptionRecomEntity prescriptionRecomEntity = this.getById(prescriptionRecomId);
        if (ObjectUtil.isNotNull(prescriptionRecomEntity)) {
            return BeanUtil.toBean(prescriptionRecomEntity, PrescriptionRecomVO.class);
        }
        return null;
    }

    private void groupingPrescriptionRecomAndInitDiagnosisSort(DoctorVO doctorVO, List<RecommendPrescriptionVO> prescriptionRecoms, List<RecommendPrescriptionVO> prescriptions,
                                                               List<RecommendPrescriptionVO> selfRecommendation, List<RecommendPrescriptionVO> platForm,
                                                               List<RecommendPrescriptionVO> promotion, List<Long> diagnosisIdList) {
        // 推荐处方类型: 1 自荐协定方 2 自荐推荐处方 3 自荐关联协定方 4 平台推荐处方 5 平台推荐协定方
        for (RecommendPrescriptionVO recommendPrescriptionVO : prescriptionRecoms) {
            recommendPrescriptionVO.initDiagnosisSort(diagnosisIdList);
            // 平台： 添加平台推荐处方
            if (recommendPrescriptionVO.getPrescriptionSource().equals(PrescriptionRecommendConstant.PRESCRIPTION_SOURCE_PLATFORM + "")) {
                recommendPrescriptionVO.setSortType(5);
                if (CollectionUtil.isNotEmpty(recommendPrescriptionVO.getSelfRecommendDoctorUcId())
                        && recommendPrescriptionVO.getSelfRecommendDoctorUcId().contains(doctorVO.getUcUserId().intValue())) {
                    recommendPrescriptionVO.setSortType(4);
                }
                platForm.add(recommendPrescriptionVO);
            }
            // 自荐： 添加自荐推荐处方
            if (recommendPrescriptionVO.getPrescriptionSource().equals(PrescriptionRecommendConstant.PRESCRIPTION_SOURCE_DOCTOR + "")) {
                recommendPrescriptionVO.setSortType(2);
                selfRecommendation.add(recommendPrescriptionVO);
            }
        }
        for (RecommendPrescriptionVO recommendPrescriptionVO : prescriptions) {
            recommendPrescriptionVO.initDiagnosisSort(diagnosisIdList);
            // 平台： 添加平台协定方
            if (recommendPrescriptionVO.getSourceType().equals(PrescriptionRecommendConstant.PRESCRIPTION_SOURCE_PLATFORM)) {
                recommendPrescriptionVO.setSortType(5);
                if (CollectionUtil.isNotEmpty(recommendPrescriptionVO.getSelfRecommendDoctorUcId())
                        && recommendPrescriptionVO.getSelfRecommendDoctorUcId().contains(doctorVO.getUcUserId().intValue())) {
                    recommendPrescriptionVO.setSortType(4);
                }
                platForm.add(recommendPrescriptionVO);
            }
            ;
            // 推广： 添加推广协定方
            if (recommendPrescriptionVO.getSourceType() == 3) {
                promotion.add(recommendPrescriptionVO);
            }
            ;
            // 自荐： 自荐协定方 当前医生的产权协定方 （是否需要合作类型？）
            if (doctorVO.getUcUserId().equals(recommendPrescriptionVO.getSourceUcId()) && recommendPrescriptionVO.getSourceType() == 3) {
                recommendPrescriptionVO.setSortType(2);
                selfRecommendation.add(recommendPrescriptionVO);
            } else {
                // 自荐： 自荐关联协定方 类型为合作
                List<Integer> selfRecommendDoctorInfo = recommendPrescriptionVO.getSelfRecommendDoctorUcId();
                if (recommendPrescriptionVO.getSourceType() == 3 && CollUtil.isNotEmpty(selfRecommendDoctorInfo)
                        && selfRecommendDoctorInfo.contains(doctorVO.getUcUserId().intValue())) {
                    recommendPrescriptionVO.setSortType(3);
                    selfRecommendation.add(recommendPrescriptionVO);
                }
            }
        }
    }

    private Map<String, PrescriptionEffectivenessDTO> getEffectivenessMap(Set<String> prescriptionSnList) {
        List<PrescriptionEffectivenessDTO> prescriptionEffectivenessDTOS = cmsFeignClient.getPrescriptionEffectivenessRateByPrescriptionSn(prescriptionSnList);
        Map<String, PrescriptionEffectivenessDTO> prescriptionEffectivenessDTOMap = Optional.ofNullable(prescriptionEffectivenessDTOS).orElse(Collections.emptyList()).stream()
                .collect(Collectors.toMap(PrescriptionEffectivenessDTO::getPrescriptionSn, i -> i));
        return prescriptionEffectivenessDTOMap;
    }

    @Override
    public List<RecommendPrescriptionVO> getPrescriptionRecommendedByPrescriptionSns(List<String> prescriptionSns) {
        if (CollUtil.isEmpty(prescriptionSns)) {
            return Collections.emptyList();
        }
        return prescriptionRecommendMapper.getPrescriptionRecommendedByPrescriptionSns(prescriptionSns);
    }

    @Override
    public List<RecommendPrescriptionVO> getAllMatchPrescriptionRecommendBySku(List<MatchRecommendSkuBO> matchRecommendSkus) {
        if (CollUtil.isEmpty(matchRecommendSkus)) {
            return Collections.emptyList();
        }
        return prescriptionRecommendMapper.getAllMatchPrescriptionRecommendBySku(matchRecommendSkus);
    }

    @Override
    public List<RecommendPrescriptionVO> getMatchPrescriptionRecommendByDrugType(List<MatchRecommendSkuBO> matchRecommendSkus, Long doctorId) {
        if (CollUtil.isEmpty(matchRecommendSkus)) {
            return Collections.emptyList();
        }
        List<RecommendPrescriptionVO> matchPrescriptionRecommendByDrugType = prescriptionRecommendMapper.getMatchPrescriptionRecommendByDrugType(matchRecommendSkus);
        if (CollUtil.isNotEmpty(matchPrescriptionRecommendByDrugType)) {
            // 过滤掉其他医生自荐处方
            matchPrescriptionRecommendByDrugType = matchPrescriptionRecommendByDrugType.stream()
                    .filter(recommendation -> !(Integer.parseInt(recommendation.getPrescriptionSource()) == 2 && ObjectUtil.notEqual(recommendation.getDoctorId(), doctorId)))
                    .collect(Collectors.toList());
        }
        return matchPrescriptionRecommendByDrugType;
    }

    private void fillOwner(List<RecommendPrescriptionVO> recommendPrescriptions, Long ucDoctorId){
        if (CollUtil.isEmpty(recommendPrescriptions) || ObjectUtil.isNull(ucDoctorId)) {
            return;
        }
        recommendPrescriptions.forEach(r -> r.setOwner(CollUtil.isNotEmpty(r.getSelfRecommendDoctorUcId()) && r.getSelfRecommendDoctorUcId().contains(ucDoctorId.intValue()) ? 1 : 0));
    }

    private NoticePushMqRequest buildNoticePushMqRequest(Long ucDoctorId, String prescriptionName) {
        //医生系统通知参数构建
        NoticePushMqRequest request = new NoticePushMqRequest();
        String content = String.format(PrescriptionRecommendConstant.PRESCRIPTION_RECOM_AUDIT_PASS_NOTICE, prescriptionName);
        request.setNoticeDetailSource(NoticeTypeEnum.NOTICETYPE_SYSTEM.getSource());
        request.setNoticeTypeId(NoticeTypeEnum.NOTICETYPE_SYSTEM.getCode());
        request.setUcUserIdList(Collections.singletonList(ucDoctorId));
        request.setAccountType(AccountTypeEnum.DOCTOR.getValue());
        request.setNoticeDetailTitle(content);
        request.setNoticeDetailClientType(AccountTypeEnum.DOCTOR.getValue());
        request.setNoticeDetailSendTime(cn.hutool.core.date.DateUtil.date());
        return request;
    }

    private MessageSendBatchRequest buildMessageSendBatchRequest(DoctorVO doctorVO, String prescriptionName, Long receiverUserId) {
        MessageSendBatchRequest sendBatchRequest = new MessageSendBatchRequest();
        sendBatchRequest.setContent(String.format(PrescriptionRecommendConstant.DOCTOR_RECOM_PRESCRIPTION_LISTING_CONTENT, doctorVO.getHospitalName(), doctorVO.getName(), prescriptionName));
        sendBatchRequest.setTitle(PrescriptionRecommendConstant.RECOM_PRESCRIPTION_LISTING_NOTIFICATION_TITLE);
        sendBatchRequest.setOperatorId(0L);
        sendBatchRequest.setReceiverUserIds(Collections.singletonList(receiverUserId));
        sendBatchRequest.setMsgBizCode(LetaoBusinessCodeEnum.PRESCRIPTION.getValue());
        return sendBatchRequest;
    }

    private void addXdfPrice(List<PrescriptionRecom> prescriptionRecoms, Map<Long, BigDecimal> priceResult) {
        if (CollUtil.isEmpty(prescriptionRecoms) || MapUtil.isEmpty(priceResult)) {
            return;
        }

        Set<String> codeSet = prescriptionRecoms.stream().filter(Objects::nonNull)
                .map(PrescriptionRecom::getPrescriptionSn).filter(Objects::nonNull).collect(Collectors.toSet());

        if (codeSet.isEmpty()) {
            return;
        }

        Map<String, List<PrescriptionSimpleVO>> prescriptionSimpleVOMap = prescriptionService.queryPrescriptionRelation(codeSet);

        for (PrescriptionRecom prescriptionRecom : prescriptionRecoms) {
            if (StrUtil.isEmpty(prescriptionRecom.getPrescriptionSn())) {
                log.error("推荐处方编码为空,preId:{}", prescriptionRecom.getId());
                continue;
            }

            // 关联协定方总金额 单个金额*关联数量
            List<PrescriptionSimpleVO> vos = prescriptionSimpleVOMap.getOrDefault(prescriptionRecom.getPrescriptionSn(), Collections.emptyList());

            BigDecimal xdfPrice = vos.stream().filter(Objects::nonNull)
                    .map(prescription -> {
                        if (prescription.getPrice() == null || prescription.getNum() == null) {
                            return BigDecimal.ZERO;
                        }
                        return prescription.getPrice().multiply(BigDecimal.valueOf(prescription.getNum()));
                    }).reduce(BigDecimal.ZERO, BigDecimal::add);
            priceResult.put(prescriptionRecom.getId(), NumberUtil.add(priceResult.getOrDefault(prescriptionRecom.getId(), BigDecimal.ZERO), xdfPrice));
        }
    }


    private BigDecimal calculateTotalAmt(String salePrice, int quantity) {
        return NumberUtil.mul(new BigDecimal(salePrice), BigDecimal.valueOf(quantity)).divide(BigDecimal.valueOf(100));
    }

    private void completePrescriptionRecomDenied(PrescriptionRecomEntity prescriptionRecom, Long ucDoctorId, String changeDesc) {
        log.info("发送MQ完成推荐处方审核未通过工单,prescriptionRecom:{},ucDoctorId:{}, changeDesc:{}", JSONUtil.toJsonStr(prescriptionRecom), ucDoctorId, changeDesc);
        String prescriptionSn = prescriptionRecom.getPrescriptionSn();
        if (ObjectUtil.isNull(prescriptionRecom)) {
            log.info("推荐处方不存在:{}", prescriptionSn);
            return;
        }

        try {
            PrescriptionRecomDeniedCompleteMqMsg msg = new PrescriptionRecomDeniedCompleteMqMsg();
            msg.setProcessTitle(String.format(PrescriptionRecommendConstant.RECOM_PRESCRIPTION_STATUS_CHANGE, changeDesc));
            msg.setPrescriptionRecomSn(prescriptionSn);
            msg.setUcDoctorId(ucDoctorId);
            mqMessageHandler.sendMsg(workOrderEventTopic, tagIdPrescriptionRecomDeniedComplete, msg);
        } catch (Exception e) {
            log.error("发送MQ完成推荐处方审核未通过工单,prescriptionSn:{}", prescriptionSn, e);
        }
    }

    /**
     * 处理历史数据  补充usageJson字段
     * @param usageJsonInit
     * @return
     */
    @Override
    public Integer cmsUsageJsonInit(UsageJsonInit usageJsonInit) {

        return prescriptionRecommendHandler.cmsUsageJsonInit(usageJsonInit);
    }

    @Override
    public String transPlatformToDoctor(TransPlatformToDoctorInit transPlatformToDoctorInit) {

        return prescriptionRecommendHandler.transPlatformToDoctor(transPlatformToDoctorInit);
    }

    @Override
    public List<MedicationRecomVO> medicationRecomByInstanceSnList(Set<String> allInstanceSn, ListRecommendByParamDTO listRecommendByParamDTO) {
        if (CollectionUtils.isEmpty(allInstanceSn)) {
            return Lists.newArrayList();
        }
        return medicationRecomMapper.medicationRecomByInstanceSnList(allInstanceSn, listRecommendByParamDTO);
    }
    @Override
    public List<ApplicationRecordVO> medicationRecomList(Set<String> allInstanceSn) {
        if (CollectionUtils.isEmpty(allInstanceSn)) {
            return Lists.newArrayList();
        }
        return medicationRecomMapper.medicationRecomList(allInstanceSn);
    }
    @Override
    public List<ApplicationRecordVO> listMedicationRecomByInstanceSn(String allInstanceSn) {
        if (StringUtils.isBlank(allInstanceSn)) {
            return Lists.newArrayList();
        }
        return medicationRecomMapper.listMedicationRecomByInstanceSn(allInstanceSn);
    }

    @Override
    public List<MedicationRecomVO> unitedHealthRecomByInstanceSnList(Set<String> allInstanceSn, ListRecommendByParamDTO listRecommendByParamDTO) {
        if (CollectionUtils.isEmpty(allInstanceSn)) {
            return Lists.newArrayList();
        }
        return medicationRecomMapper.unitedHealthRecomByInstanceSnList(allInstanceSn, listRecommendByParamDTO);
    }

    @Override
    public List<PrescriptionRecomEntity> selectListByPrescriptionSns(List<String> prescriptionSn) {
        if (CollUtil.isEmpty(prescriptionSn)) {
            return Collections.emptyList();
        }
        return this.list(Wrappers.<PrescriptionRecomEntity>lambdaQuery().in(PrescriptionRecomEntity::getPrescriptionSn, prescriptionSn));
    }

    @Override
    public List<MedicationRecomDetail> listSkuName(Set<Long> recommendIds) {
        if (CollectionUtil.isEmpty(recommendIds)) {
            return Lists.newArrayList();
        }
        return medicationRecomDetailMapper.listSkuName(recommendIds);
    }


    @Override
    public List<PrescriptionRecommendedDetailVO> getRecommendedPrice(List<String> prescriptionSn) {
        if(CollectionUtils.isEmpty(prescriptionSn)){
            return new ArrayList<>();
        }
        List<PrescriptionRecommendedDetailVO> result = new ArrayList<>();
        List<PrescriptionRecomEntity> prescriptionRecomEntities = prescriptionRecommendMapper.selectList(new LambdaQueryWrapper<PrescriptionRecomEntity>().in(PrescriptionRecomEntity::getPrescriptionSn, prescriptionSn));
        List<Long> collect = prescriptionRecomEntities.stream().map(p -> p.getId()).collect(Collectors.toList());
        //诊断信息
        List<PrescriptionRecomDiagnosis> diagnosisList = prescriptionRecommendMapper.getDiagnosesByRecomIdList(collect);
        //推荐处方明细
        List<PrescriptionRecomDetailEntity> recomDetailEntityList = prescriptionRecomDetailService.getByPrescriptionRecomIds(collect);
        //把diagnosisList按照recomId分组
        Map<Long, List<PrescriptionRecomDiagnosis>> diagnosisMap = diagnosisList.stream().collect(Collectors.groupingBy(PrescriptionRecomDiagnosis::getPrescriptionRecomId));
        Map<Long, List<PrescriptionRecomDetailEntity>> recomDetailEntityMap = recomDetailEntityList.stream().collect(Collectors.groupingBy(PrescriptionRecomDetailEntity::getPrescriptionRecomId));
        for (PrescriptionRecomEntity prescriptionRecomEntity : prescriptionRecomEntities) {

            if (Objects.isNull(prescriptionRecomEntity)) {
                log.warn("推荐处方不存在,prescriptionSn:{}", prescriptionSn);
                continue;
            }
            if (ObjectUtil.notEqual(prescriptionRecomEntity.getEffective(), PrescriptionEfficientStatusEnum.EFFECTIVE.getValue())) {
                log.warn("推荐处方已失效,prescriptionSn:{}", prescriptionSn);
                continue;
            }
            if (ObjectUtil.notEqual(prescriptionRecomEntity.getInvalid(), 0)) {
                log.warn("推荐处方已作废,prescriptionSn:{}", prescriptionSn);
               continue;
            }

            Long price = 0L;
            if (CollectionUtils.isNotEmpty(recomDetailEntityMap.get(prescriptionRecomEntity.getId()))) {
                MedicineDetailReq req = MedicineDetailReq.builder()
                        .recommendSkuInfoList(recomDetailEntityMap.get(prescriptionRecomEntity.getId()).stream().map(s -> RecommendSkuInfo.builder().skuCode(s.getMedicineCode()).build()).collect(Collectors.toList()))
                        .needQueryUsage(Boolean.TRUE)
                        .allowQueryLabelInfo(Boolean.TRUE)
                        .enableCompatibleOld(Boolean.TRUE)
                        .agencyId(prescriptionRecomEntity.getAgencyId().longValue())
                        .build();
                List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(req);
                Map<String, List<MedicineDetailInfoVO>> skuCodeDetailInfoMap = medicineDetailInfoVOS.stream().collect(Collectors.groupingBy(MedicineDetailInfoVO::getSkuCode));
                Map<String, List<MedicineDetailInfoVO>> oldSkuCodeDetailInfoMap = medicineDetailInfoVOS.stream().collect(Collectors.groupingBy(MedicineDetailInfoVO::getOldSkuCode));
                if (CollectionUtils.isNotEmpty(medicineDetailInfoVOS)) {
                    for (PrescriptionRecomDetailEntity prescriptionRecomDetail : recomDetailEntityMap.get(prescriptionRecomEntity.getId())) {
                        List<MedicineDetailInfoVO> detailInfoVO = skuCodeDetailInfoMap.get(prescriptionRecomDetail.getMedicineCode());
                        if (CollectionUtils.isEmpty(detailInfoVO)) {
                            detailInfoVO = oldSkuCodeDetailInfoMap.get(prescriptionRecomDetail.getMedicineCode());
                        }
                        if (CollectionUtils.isEmpty(detailInfoVO)) {
                            continue;
                        }
                        MedicineDetailInfoVO medicineDetailInfoVO = detailInfoVO.iterator().next();
                        price += medicineDetailInfoVO.getPrice() * prescriptionRecomDetail.getMedicineNum();
                    }
                }
            }
            PrescriptionRecommendedDetailVO recommendedDetailVO = PrescriptionRecommendedDetailVO.builder()
                    .businessName(prescriptionRecomEntity.getName())
                    .businessCode(prescriptionRecomEntity.getPrescriptionSn())
                    .prescriptionBusinessType(PrescriptionRelationBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue())
                    .price(BigDecimalUtil.F2Y(price))
                    .totalPrice(BigDecimalUtil.F2Y(price))
                    .agencyId(prescriptionRecomEntity.getAgencyId())
                    .sourceType(prescriptionRecomEntity.getPrescriptionSource())
                    .chineseDiagnoses(buildDiagnosisVOList(diagnosisMap.get(prescriptionRecomEntity.getId()), DiagnosisConstant.CHINESE_DIAGNOSIS))
                    .westernDiagnoses(buildDiagnosisVOList(diagnosisMap.get(prescriptionRecomEntity.getId()), DiagnosisConstant.DIAGNOSIS))
                    .frequency(prescriptionRecomEntity.getFrequency() + prescriptionRecomEntity.getBaseFrequencyNum())
                    .doctorUseNum(prescriptionRecommendHandler.getDoctorUseNum(prescriptionRecomEntity.getId(), prescriptionRecomEntity.getDoctorUseNum()))
                    .effectiveRate(prescriptionRecommendHandler.getEffectivenessByPrescriptionSn(prescriptionRecomEntity.getPrescriptionSn()))
                    .recomReason(prescriptionRecomEntity.getRecomReason())
                    .singleTreatmentDays(prescriptionRecomEntity.getSingleTreatmentDays())
                    .suggestionCycleStr(RecommendPrescriptionUtils.getSuggestionCycleStr(prescriptionRecomEntity.getSuggestionCycleBegin(), prescriptionRecomEntity.getSuggestionCycleEnd()))
                    .invalid(prescriptionRecomEntity.getInvalid())
                    .build();
            result.add(recommendedDetailVO);
        }

        return result;
    }

    @Override
    public PrescriptionRecommendedDetailVO queryRecommendPrescriptionDetailBySn(String prescriptionSn) {
        PrescriptionRecomEntity prescriptionRecomEntity = prescriptionRecommendMapper.selectOne(new LambdaQueryWrapper<PrescriptionRecomEntity>().eq(PrescriptionRecomEntity::getPrescriptionSn, prescriptionSn));
        //诊断信息
        List<PrescriptionRecomDiagnosis> diagnosisList = prescriptionRecommendMapper.getDiagnosesByRecomId(prescriptionRecomEntity.getId());
        //推荐处方明细
        List<PrescriptionRecomDetailEntity> recomDetailEntityList = prescriptionRecomDetailService.getByPrescriptionRecomId(prescriptionRecomEntity.getId());
        List<PrescriptionRecommendedDetailVO.RecommendedDetailVO> recommendedDetailVOList = Lists.newArrayList();
        Long price = 0L;
        if (CollectionUtils.isNotEmpty(recomDetailEntityList)) {
            MedicineDetailReq req = MedicineDetailReq.builder()
                    .recommendSkuInfoList(recomDetailEntityList.stream().map(s -> RecommendSkuInfo.builder().skuCode(s.getMedicineCode()).build()).collect(Collectors.toList()))
                    .needQueryUsage(Boolean.TRUE)
                    .allowQueryLabelInfo(Boolean.TRUE)
                    .enableCompatibleOld(Boolean.TRUE)
                    .agencyId(prescriptionRecomEntity.getAgencyId().longValue())
                    .build();
            List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(req);
            Map<String, List<MedicineDetailInfoVO>> skuCodeDetailInfoMap = medicineDetailInfoVOS.stream().collect(Collectors.groupingBy(MedicineDetailInfoVO::getSkuCode));
            Map<String, List<MedicineDetailInfoVO>> oldSkuCodeDetailInfoMap = medicineDetailInfoVOS.stream().collect(Collectors.groupingBy(MedicineDetailInfoVO::getOldSkuCode));
            if (CollectionUtils.isNotEmpty(medicineDetailInfoVOS)) {
                for (PrescriptionRecomDetailEntity prescriptionRecomDetail : recomDetailEntityList) {
                    List<MedicineDetailInfoVO> detailInfoVO = skuCodeDetailInfoMap.get(prescriptionRecomDetail.getMedicineCode());
                    if (CollectionUtils.isEmpty(detailInfoVO)) {
                        detailInfoVO = oldSkuCodeDetailInfoMap.get(prescriptionRecomDetail.getMedicineCode());
                    }
                    if (CollectionUtils.isEmpty(detailInfoVO)) {
                        continue;
                    }
                    MedicineDetailInfoVO medicineDetailInfoVO = detailInfoVO.iterator().next();
                    PrescriptionRecommendedDetailVO.RecommendedDetailVO recommendedDetailVO = PrescriptionRecommendedDetailVO.RecommendedDetailVO.builder()
                            .skuId(medicineDetailInfoVO.getSkuId())
                            .skuCode(medicineDetailInfoVO.getSkuCode())
                            .skuName(medicineDetailInfoVO.getSkuName())
                            .quantity(prescriptionRecomDetail.getMedicineNum())
                            .price(BigDecimalUtil.F2Y(medicineDetailInfoVO.getPrice()))
                            .imageUrl(medicineDetailInfoVO.getImageUrl())
                            .productType(medicineDetailInfoVO.getSkuType())
                            .usageDetailVO(Objects.nonNull(medicineDetailInfoVO.getUsageDetailVO()) ? BeanUtil.copyProperties(medicineDetailInfoVO.getUsageDetailVO(), MedicineUsageDetailVO.class) : null)
                            .skuLabelInfoVOList(CollectionUtils.isNotEmpty(medicineDetailInfoVO.getSkuLabelInfoVOList()) ? BeanUtil.copyToList(medicineDetailInfoVO.getSkuLabelInfoVOList(), com.drstrong.health.common.vo.prescription.SkuLabelInfoVO.class) : null)
                            .build();
                    PrescriptionRecomUsageBO usagesEntity = null;
                    if (StrUtil.isNotEmpty(prescriptionRecomDetail.getUsagesJson())) {
                        usagesEntity = JSONUtil.toBean(prescriptionRecomDetail.getUsagesJson(), PrescriptionRecomUsageBO.class);
                        usagesEntity.getUsages().replace("每1日", "每日");
                    }
                    if (Objects.nonNull(usagesEntity) && Objects.nonNull(recommendedDetailVO.getUsageDetailVO())) {
                        recommendedDetailVO.getUsageDetailVO().setEachDosageCount(usagesEntity.getEachDosageCount());
                        recommendedDetailVO.getUsageDetailVO().setEachDoseUnit(usagesEntity.getEachDoseUnit());
                        recommendedDetailVO.getUsageDetailVO().setUsageTime(usagesEntity.getUsageTime());
                        recommendedDetailVO.getUsageDetailVO().setUsageMethod(usagesEntity.getUsageMethod());
                        recommendedDetailVO.getUsageDetailVO().setDosageCycle(new BigDecimal(usagesEntity.getDosageCycle()).intValue());
                        recommendedDetailVO.getUsageDetailVO().setDosageCycleUnit(usagesEntity.getDosageCycleUnit());
                        recommendedDetailVO.getUsageDetailVO().setMedicationCycle(new BigDecimal(usagesEntity.getDrugCycle()).intValue());
                        recommendedDetailVO.getUsageDetailVO().setMedicationCycleUnit(usagesEntity.getDrugCycleUnit());
                        recommendedDetailVO.getUsageDetailVO().setPackingUnit(usagesEntity.getQuantityUnit());
                        recommendedDetailVO.getUsageDetailVO().setPackingUnitLimit(usagesEntity.getEachDoseUnit());
                    }
                    recommendedDetailVOList.add(recommendedDetailVO);
                    price += medicineDetailInfoVO.getPrice() * prescriptionRecomDetail.getMedicineNum();
                }
            }
        }
        return PrescriptionRecommendedDetailVO.builder()
                .businessName(prescriptionRecomEntity.getName())
                .businessCode(prescriptionRecomEntity.getPrescriptionSn())
                .prescriptionBusinessType(PrescriptionRelationBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue())
                .price(BigDecimalUtil.F2Y(price))
                .totalPrice(BigDecimalUtil.F2Y(price))
                .agencyId(prescriptionRecomEntity.getAgencyId())
                .sourceType(prescriptionRecomEntity.getPrescriptionSource())
                .chineseDiagnoses(buildDiagnosisVOList(diagnosisList, DiagnosisConstant.CHINESE_DIAGNOSIS))
                .westernDiagnoses(buildDiagnosisVOList(diagnosisList, DiagnosisConstant.DIAGNOSIS))
                .recommendedDetailVOList(recommendedDetailVOList)
                .frequency(prescriptionRecomEntity.getFrequency() + prescriptionRecomEntity.getBaseFrequencyNum())
                .recomReason(prescriptionRecomEntity.getRecomReason())
                .singleTreatmentDays(prescriptionRecomEntity.getSingleTreatmentDays())
                .suggestionCycleStr(RecommendPrescriptionUtils.getSuggestionCycleStr(prescriptionRecomEntity.getSuggestionCycleBegin(), prescriptionRecomEntity.getSuggestionCycleEnd()))
                .invalid(prescriptionRecomEntity.getInvalid())
                .delFlag(prescriptionRecomEntity.getDelFlag())
                .build();
    }

    @Override
    public List<DoctorTeamRecommendResponse> parentPrescriptionRecomList(List<String> parentSnList) {
        if (CollectionUtils.isEmpty(parentSnList)) {
            return Collections.emptyList();
        }

        // 1. 查询数据
        List<PrescriptionInstanceRelation> relationDetails = prescriptionInstanceRelationService.queryPrescriptionByParentSn(parentSnList);
        List<PrescriptionInstanceRelation> parentRelations = prescriptionInstanceRelationService.queryByInstanceSns(parentSnList);
        if (CollectionUtils.isEmpty(relationDetails)) {
            return Collections.emptyList();
        }
        Map<String, PrescriptionInstanceMedicationPolicy> xdfMedicationPolicyMap = new HashMap<>();
        Set<String> xdfSerialNumbers = relationDetails.stream().filter(relation -> relation.getInstanceBusinessType() == 1).map(PrescriptionInstanceRelation::getInstanceSn).collect(Collectors.toSet());
        if (CollectionUtils.isNotEmpty(xdfSerialNumbers)) {
            List<PrescriptionInstanceMedicationPolicy> xdfPolicyList = prescriptionInstanceMedicationPolicyService.getPolicyListByInstanceSnList(xdfSerialNumbers);
            if (CollectionUtil.isNotEmpty(xdfPolicyList)) {
                xdfMedicationPolicyMap = xdfPolicyList.stream().filter(Objects::nonNull).filter(p -> p.getInstanceSn() != null)
                        .collect(Collectors.toMap(PrescriptionInstanceMedicationPolicy::getInstanceSn, Function.identity(), (existing, replacement) -> existing));
            }
        }

        Map<String, List<PrescriptionInstanceRelation>> parentRelationMap = parentRelations.stream()
                .collect(Collectors.groupingBy(PrescriptionInstanceRelation::getInstanceSn));

        // 2. 分类映射
        Map<String, List<PrescriptionInstanceRelation>> recomMap = filterRelationMap(relationDetails, false);
        Map<String, List<PrescriptionInstanceRelation>> healthMap = filterRelationMap(relationDetails, true);

        // 3. 查询价格信息
        Map<String, PrescriptionInstanceServicePolicyEntity> instanceServiceMap = prescriptionInstanceServicePolicyService.getByInstanceSnList(parentSnList)
                .stream().collect(Collectors.toMap(PrescriptionInstanceServicePolicyEntity::getInstanceSn, Function.identity(), (a, b) -> a));

        // 4. 查询药品详情
        Map<Long, List<MedicationRecomDetail>> instanceIdToRecommendMap = fetchRecomDetailMap(recomMap);
        Map<Long, List<DrHealthPrescriptionDetail>> instanceIdToHealthMap = fetchHealthDetailMap(healthMap);

        // 5. 构建响应
        return buildFinalResponse(parentSnList, recomMap, healthMap, parentRelationMap, instanceServiceMap, instanceIdToRecommendMap, instanceIdToHealthMap, xdfMedicationPolicyMap);
    }

    private List<DoctorTeamRecommendResponse> buildFinalResponse(List<String> parentSnList, Map<String, List<PrescriptionInstanceRelation>> recomMap,
                                                                 Map<String, List<PrescriptionInstanceRelation>> healthMap,
                                                                 Map<String, List<PrescriptionInstanceRelation>> parentRelationMap,
                                                                 Map<String, PrescriptionInstanceServicePolicyEntity> instanceServiceMap,
                                                                 Map<Long, List<MedicationRecomDetail>> instanceIdToRecommendMap,
                                                                 Map<Long, List<DrHealthPrescriptionDetail>> instanceIdToHealthMap,
                                                                 Map<String, PrescriptionInstanceMedicationPolicy> xdfMedicationPolicyMap) {
        List<DoctorTeamRecommendResponse> responses = new ArrayList<>();
        for (String parentSn : parentSnList) {
            if (!recomMap.containsKey(parentSn) && !healthMap.containsKey(parentSn)) {
                log.error("未找到联合处方信息 parentSn:{}", parentSn);
                continue;
            }
            DoctorTeamRecommendResponse response = buildRecommendResponse(parentSn, parentRelationMap.get(parentSn), instanceServiceMap.get(parentSn));

            // 设置药品详情
            appendRecomDetails(response.getSkuInfoList(), recomMap.get(parentSn), instanceIdToRecommendMap, xdfMedicationPolicyMap);
            appendHealthDetails(response.getSkuInfoList(), healthMap.get(parentSn), instanceIdToHealthMap);

            responses.add(response);
        }
        return responses;
    }

    private Map<String, List<PrescriptionInstanceRelation>> filterRelationMap(List<PrescriptionInstanceRelation> relations, boolean isHealth) {
        return relations.stream()
                .filter(item -> isHealth == PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue().equals(item.getInstanceBusinessType()))
                .collect(Collectors.groupingBy(PrescriptionInstanceRelation::getParentSn));
    }

    private Map<Long, List<MedicationRecomDetail>> fetchRecomDetailMap(Map<String, List<PrescriptionInstanceRelation>> recomMap) {
        Set<Long> ids = recomMap.values().stream().flatMap(List::stream).map(PrescriptionInstanceRelation::getInstanceId).collect(Collectors.toSet());
        List<MedicationRecomDetail> details = drMedicationRecomDetailService.getMedicationDetailByPresIdAndType(ids, PrescriptionConstant.PRES_ONLINE);
        return details.stream().collect(Collectors.groupingBy(MedicationRecomDetail::getRecommendId));
    }

    private Map<Long, List<DrHealthPrescriptionDetail>> fetchHealthDetailMap(Map<String, List<PrescriptionInstanceRelation>> healthMap) {
        Set<Long> ids = healthMap.values().stream().flatMap(List::stream).map(PrescriptionInstanceRelation::getInstanceId).collect(Collectors.toSet());
        List<DrHealthPrescriptionDetail> details = drHealthPrescriptionDetailDao.getHealthPrescriptionDetailList(ids);
        return details.stream().collect(Collectors.groupingBy(DrHealthPrescriptionDetail::getPrescriptionId));
    }

    private DoctorTeamRecommendResponse buildRecommendResponse(String parentSn, List<PrescriptionInstanceRelation> parentRelations, PrescriptionInstanceServicePolicyEntity servicePolicyEntity) {
        DoctorTeamRecommendResponse response = new DoctorTeamRecommendResponse().setParentSn(parentSn);
        response.setSkuTotalPrice(servicePolicyEntity != null ? BigDecimalUtil.F2Y(servicePolicyEntity.getTreatmentPlanFee()) : BigDecimal.ZERO).setSkuInfoList(new ArrayList<>());

        if (CollectionUtil.isNotEmpty(parentRelations)) {
            PrescriptionInstanceRelation relation = parentRelations.get(0);
            response.setUcDoctorId(relation.getUcDoctorId())
                    .setDoctorId(relation.getDoctorId())
                    .setUcPatientId(relation.getUcPatientId())
                    .setRecommendTime( com.drstrong.health.common.utils.DateUtils.localDateTimeToDate(relation.getCreatedAt()))
                    .setPostsaleState(relation.getPostsaleState())
                    .setBuyState(relation.getBuyState());
        }
        return response;
    }

    private void appendRecomDetails(List<DoctorTeamSkuInfoResponse> skuList, List<PrescriptionInstanceRelation> relations,
                                    Map<Long, List<MedicationRecomDetail>> detailMap, Map<String, PrescriptionInstanceMedicationPolicy> xdfMedicationPolicyMap) {
        if (CollectionUtil.isEmpty(relations)) {
            return;
        }
        for (PrescriptionInstanceRelation relation : relations) {
            // 如果是协定方 需要特殊处理
            if (relation.getInstanceBusinessType() == 1 && xdfMedicationPolicyMap.get(relation.getInstanceSn()) != null) {
                PrescriptionInstanceMedicationPolicy medicationPolicy = xdfMedicationPolicyMap.get(relation.getInstanceSn());
                PrescriptionInstanceMedicationPolicy.SaleFeeInfo saleFeeInfo = medicationPolicy.getSaleFeeInfo();
                // log.info("特殊处理协定方展示药品明细 instanceSn={}, medicationPolicy:{}", relation.getInstanceSn(), medicationPolicy);
                skuList.add(new DoctorTeamSkuInfoResponse()
                        .setInstanceId(relation.getInstanceId())
                        .setInstanceSn(relation.getInstanceSn())
                        .setSkuId(medicationPolicy.getSkuId())
                        .setSkuName(medicationPolicy.getSkuName())
                        .setSkuNum(medicationPolicy.getQuantity().intValue())
                        .setSkuPrice(saleFeeInfo != null ? saleFeeInfo.getStoreFinalPrice().intValue() : null));
                continue;
            }

            List<MedicationRecomDetail> details = detailMap.get(relation.getInstanceId());
            if (CollectionUtil.isEmpty(details)) {
                continue;
            }
            for (MedicationRecomDetail detail : details) {
                skuList.add(new DoctorTeamSkuInfoResponse()
                        .setInstanceId(relation.getInstanceId())
                        .setInstanceSn(relation.getInstanceSn())
                        .setSkuId(detail.getSkuId())
                        .setSkuName(detail.getName())
                        .setSkuNum(detail.getQuantity())
                        .setSkuPrice(detail.getSalePrice()));
            }
        }
    }

    private void appendHealthDetails(List<DoctorTeamSkuInfoResponse> skuList, List<PrescriptionInstanceRelation> relations, Map<Long, List<DrHealthPrescriptionDetail>> detailMap) {
        if (CollectionUtil.isEmpty(relations)) {
            return;
        }
        for (PrescriptionInstanceRelation relation : relations) {
            List<DrHealthPrescriptionDetail> details = detailMap.get(relation.getInstanceId());
            if (CollectionUtil.isEmpty(details)) {
                continue;
            }
            for (DrHealthPrescriptionDetail detail : details) {
                skuList.add(new DoctorTeamSkuInfoResponse()
                        .setInstanceId(relation.getInstanceId())
                        .setInstanceSn(relation.getInstanceSn())
                        .setSkuId(detail.getSkuId())
                        .setSkuName(detail.getSkuName())
                        .setSkuNum(detail.getQuantity())
                        .setSkuPrice(detail.getSalePrice()));
            }
        }
    }

    /**
     * 处方状态变更，包括父处方状态变更
     *
     * @param recommendStateRequest
     * @author liuqiuyi
     * @date 2025/8/11 15:09
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<String> updateRecommendStatus(RecommendStateRequest recommendStateRequest) {
        log.info("处理处方状态变更 recommendStateRequest={}", JSONUtil.toJsonStr(recommendStateRequest));
        RecommendBuyMedicineStatusEnum.checkCode(recommendStateRequest.getRecommendStatus());
        // 1.处理中西药处方
        if (CollectionUtils.isNotEmpty(recommendStateRequest.getRecommendIds())) {
            medicationRecomMapper.updatePrescriptionStatus(recommendStateRequest.getRecommendIds(), recommendStateRequest.getRecommendStatus());
            // 老逻辑-如果是协定方取消订单，检查协定方模板是否修改，重新更新价格
            if (ObjectUtil.equals(recommendStateRequest.getRecommendStatus(), 0)) {
                try {
                    prescriptionInstanceRelationService.updatePrescriptionInstanceByInstanceIds(recommendStateRequest.getRecommendIds());
                } catch (Exception e) {
                    log.error("协定方取消订单重新更新实例信息异常e:", e);
                }
            }
        }
        // 2.处理健康处方
        if (CollectionUtils.isNotEmpty(recommendStateRequest.getHealthRecommendIds())) {
            healthPrescriptionMapper.update(recommendStateRequest.getHealthRecommendIds(), recommendStateRequest.getRecommendStatus());
        }
        // 3.处理关联表的子处方和父处方的状态
        return prescriptionInstanceRelationService.updateStateByRecommendParam(recommendStateRequest);
    }

    /**
     * 获取有效的父处方
     *
     * @author liuqiuyi
     * @date 2025/8/21 20:51
     */
    @Override
    public List<QueryEffectiveRecommendVO> queryRecommendBaseInfoByParentSn(ListRecommendByParamDTO listRecommendByParamDTO) {
        return medicationRecomMapper.queryRecommendBaseInfoByParentSn(listRecommendByParamDTO);
    }

    /**
     * 更新待审核处方信息
     *
     * @author liuqiuyi
     * @date 2025/8/23 14:34
     */
    @Override
    public void updateWaitAuditRecommendMsgInfo(List<String> parentSnList, RecommendStateRequest recommendStateRequest) {
        if (CollectionUtil.isEmpty(parentSnList) || ObjectUtil.notEqual(recommendStateRequest.getRecommendStatus(), PrescriptionStatusEnum.ALL_BUY.getCode())) {
            return;
        }
        List<PrescriptionInstanceRelation> prescriptionInstanceRelationList = prescriptionInstanceRelationService.queryByInstanceSns(parentSnList);
        prescriptionInstanceRelationList.forEach(prescriptionInstanceRelation -> {
            UpdateRecommendInfoMsg updateRecommendInfoMsg = UpdateRecommendInfoMsg.builder()
                    .parentInstanceSn(prescriptionInstanceRelation.getInstanceSn())
                    .ucDoctorId(prescriptionInstanceRelation.getUcDoctorId())
                    .ucPatientId(prescriptionInstanceRelation.getUcPatientId())
                    .status(PrescriptionStatusEnum.ALL_BUY.getCode())
                    .build();
            mqMessageHandler.sendMsg(mqTopicConfig.getImUpdateWaitAuditRecommendTopic(), null, updateRecommendInfoMsg);
            log.info("修改处方im待审核消息中的购买状态updateRecommendInfoMsg={}", JSONUtil.toJsonStr(updateRecommendInfoMsg));
        });
    }

    /**
     * 获取待审核处方作废信息
     *
     * @param parentSn
     * @param invalid
     * @author liuqiuyi
     * @date 2025/8/23 14:37
     */
    @Override
    public void updateWaitAuditRecommendMsgInfo(String parentSn, Integer invalid) {
        PrescriptionInstanceRelation prescriptionInstanceRelation = prescriptionInstanceRelationService.queryByInstanceSn(parentSn);
        if (Objects.isNull(prescriptionInstanceRelation)) {
            return;
        }
        UpdateRecommendInfoMsg updateRecommendInfoMsg = UpdateRecommendInfoMsg.builder()
                .parentInstanceSn(parentSn)
                .ucDoctorId(prescriptionInstanceRelation.getUcDoctorId())
                .ucPatientId(prescriptionInstanceRelation.getUcPatientId())
                .invalid(invalid)
                .build();
        mqMessageHandler.sendMsg(mqTopicConfig.getImUpdateWaitAuditRecommendTopic(), null, updateRecommendInfoMsg);
        log.info("修改处方im待审核消息中的作废状态updateRecommendInfoMsg={}", JSONUtil.toJsonStr(updateRecommendInfoMsg));
    }
}
