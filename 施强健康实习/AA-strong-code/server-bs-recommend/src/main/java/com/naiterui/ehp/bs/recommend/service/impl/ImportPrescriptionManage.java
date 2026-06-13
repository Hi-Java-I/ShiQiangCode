package com.naiterui.ehp.bs.recommend.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.constant.PrescriptionConstant;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.prescription.PrescriptionBusinessRelationRequest;
import com.drstrong.health.common.request.prescription.PrescriptionDiagnosesRequest;
import com.drstrong.health.common.request.prescription.PrescriptionRecommendedReq;
import com.drstrong.health.common.request.prescription.QueryPrescriptionRequest;
import com.drstrong.health.common.response.prescription.PrescriptionBusinessRelationResponse;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.combination.CombinationMedicationVO;
import com.drstrong.health.common.vo.cure.CureConsultPatientDateVO;
import com.drstrong.health.common.vo.mall.MedicationDefaultUsageVO;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.common.vo.prescription.*;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.drstrong.health.common.vo.recom.MedicineDetailVO;
import com.drstrong.health.common.vo.recom.SummationVO;
import com.drstrong.health.common.web.RequestContextHolderUtil;
import com.drstrong.health.eventtrace.model.event.content.PrescriptionActionEventContent;
import com.drstrong.health.eventtrace.model.event.response.BusinessEventRecordResponse;
import com.drstrong.health.order.model.response.order.AgreementDeliveryInfoVO;
import com.drstrong.health.product.model.dto.product.MedicineDetailInfoVO;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.product.model.request.product.MedicineDetailReq;
import com.drstrong.health.product.model.request.product.RecommendSkuInfo;
import com.drstrong.health.product.model.request.product.RecommendSkuRequest;
import com.drstrong.health.product.model.response.incentive.SkuOwnershipVO;
import com.drstrong.health.product.model.response.incentive.SkuPolicyDetailVO;
import com.drstrong.health.product.model.response.product.ProductSkuInfoVO;
import com.drstrong.health.product.model.response.sku.SkuBaseDetailInfoResponse;
import com.drstrong.health.product.remote.api.product.ProductBussinessRemoteApi;
import com.drstrong.health.product.remote.model.request.incentive.QueryAgreementSkuPolicyRequest;
import com.drstrong.health.product.remote.model.request.sku.QueryAgencySkuRequest;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.b2c.ProductSkuBO;
import com.naiterui.ehp.bp.bo.b2c.mall.SkuLabelInfoVO;
import com.naiterui.ehp.bp.bo.medication.MedicationDefaultUsageBO;
import com.naiterui.ehp.bp.constants.AgencyContant;
import com.naiterui.ehp.bp.constants.PrescriptionRecomContant;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.biz.VersionUtil;
import com.naiterui.ehp.bs.recommend.bean.*;
import com.naiterui.ehp.bs.recommend.bean.combination.CombinationPrescriptionVirtualEntity;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionEntity;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceMedicationPolicy;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionRecomEntity;
import com.naiterui.ehp.bs.recommend.bo.RecordHospitalBO;
import com.naiterui.ehp.bs.recommend.config.HealthMallConfig;
import com.naiterui.ehp.bs.recommend.constant.DiagnosisConstant;
import com.naiterui.ehp.bs.recommend.controller.request.HistoryPrescriptionInfoRequest;
import com.naiterui.ehp.bs.recommend.controller.request.ImportPrescriptionRequest;
import com.naiterui.ehp.bs.recommend.dao.IDrHealthPrescriptionDetailDao;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRecomDetailDao;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRecomInfoDao;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.mall.MallServicePlus;
import com.naiterui.ehp.bs.recommend.mapper.HealthPrescriptionMapper;
import com.naiterui.ehp.bs.recommend.mapper.MedicationRecomMapper;
import com.naiterui.ehp.bs.recommend.mapper.PrescriptionRecommendMapper;
import com.naiterui.ehp.bs.recommend.mapper.prescription.PrescriptionInstanceRelationMapper;
import com.naiterui.ehp.bs.recommend.remote.IB2cFeignClient;
import com.naiterui.ehp.bs.recommend.remote.IDoctorFeignClient;
import com.naiterui.ehp.bs.recommend.remote.plus.CureFeignPlus;
import com.naiterui.ehp.bs.recommend.remote.plus.PatientFacadePlus;
import com.naiterui.ehp.bs.recommend.remote.plus.ProductFeignPlus;
import com.naiterui.ehp.bs.recommend.service.*;
import com.naiterui.ehp.bs.recommend.service.combination.ICombinationPrescriptionService;
import com.naiterui.ehp.bs.recommend.service.combination.ICombinationPrescriptionV2Service;
import com.naiterui.ehp.bs.recommend.service.combination.ICombinationPrescriptionVirtualService;
import com.naiterui.ehp.bs.recommend.service.eventTrace.EventTraceService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionBusinessRelationService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceMedicationPolicyService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceRelationService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionService;
import com.naiterui.ehp.bs.recommend.service.properties.PrescriptionEventRecordProperties;
import com.naiterui.ehp.bs.recommend.util.BigDecimalUtil;
import com.naiterui.ehp.bs.recommend.util.PageUtil;
import com.naiterui.ehp.bs.recommend.util.PropertyValueConstants;
import com.naiterui.ehp.bs.recommend.util.RecomUtil;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Usage;
import com.naiterui.ehp.bs.recommend.vo.chinese.res.ChineseDiagnosisVO;
import com.naiterui.ehp.bs.recommend.vo.health.HealthPrescriptionDetailVO;
import com.naiterui.ehp.bs.recommend.vo.recom.MedicineDetail;
import com.naiterui.ehp.bs.recommend.vo.recom.Sku;
import com.naiterui.ehp.bs.recommend.vo.recom.req.PrescriptionRecommendPageQueryVO;
import com.naiterui.ehp.bs.recommend.vo.recom.req.PrescriptionRecommendSumQueryVO;
import com.naiterui.ehp.bs.recommend.vo.recom.res.ChineseHistoryPrescriptionVO;
import com.naiterui.ehp.bs.recommend.vo.recom.res.PrescriptionVO;
import com.naiterui.ehp.bs.recommend.vo.recom.res.RecommendPrescriptionVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toMap;

@Slf4j
@Service
public class ImportPrescriptionManage {

    @Resource
    private IPrescriptionBusinessRelationService businessRelationService;
    @Resource
    private PrescriptionInstanceRelationMapper prescriptionInstanceRelationMapper;

    @Autowired
    private MedicationRecomMapper medicationRecomMapper;

    @Autowired
    private IPrescriptionService prescriptionService;

    @Autowired
    private PrescriptionRecommendMapper prescriptionRecommendMapper;

    @Autowired
    private IMedicationRecomDetailDao medicationRecomDetailDao;

    @Autowired
    private IB2cFeignClient b2cFeignClient;

    @Autowired
    private IDoctorFeignClient doctorFeignClient;

    @Resource
    private IPrescriptionRecommendService prescriptionRecommendService;

    @Resource
    private ProductFeignPlus productFeignPlus;

    @Resource
    private HealthMallConfig healthMallConfig;

    @Resource
    private ProductBussinessRemoteApi productBussinessRemoteApi;

    @Autowired
    private CmsRecordAgencyImpl cmsRecordAgencyImpl;

    @Resource
    private RecommendedMedicineService recommendedMedicineService;

    @Resource
    private IDrMedicationRecomDiagnosisService recomDiagnosisService;

    @Resource
    private IDrMedicationRecomDetailService recomDetailService;

    @Resource
    private IDrHealthPrescriptionDetailDao prescriptionDetailDao;

    @Resource
    private RecommendedPrescriptionService recommendedPrescriptionService;

    @Resource
    private MallServicePlus mallServicePlus;

    @Resource
    private PatientFacadePlus patientFacadePlus;

    @Resource
    private IPrescriptionInstanceRelationService instanceRelationService;

    @Resource
    private IPrescriptionInstanceMedicationPolicyService medicationPolicyService;

    @Resource
    private IDrMedicationRecomService medicationRecomService;

    @Resource
    private IMedicationRecomInfoDao medicationRecomInfoDao;

    @Resource
    private IPrescriptionService mainPrescriptionService;

    @Resource
    private ICombinationPrescriptionService combinationPrescriptionService;

    @Resource
    private ICombinationPrescriptionV2Service combinationPrescriptionV2Service;

    @Resource
    private EventTraceService eventTraceService;

    @Resource
    private PrescriptionEventRecordProperties eventRecordProperties;

    @Resource
    private CureFeignPlus cureFeignPlus;

    @Resource
    private HealthPrescriptionMapper healthPrescriptionMapper;

    @Resource
    private IHealthPrescriptionService healthPrescriptionService;

    @Resource
    private ICombinationPrescriptionVirtualService combinationPrescriptionVirtualService;

    @Autowired
    private RecomUtil recomUtil;

    @Value("${aggreement.dispensing.granules.icon}")
    private String aggreementDispensingGranulesIcon;

    @Value("${aggreement.pills.icon}")
    private String aggreementPillsIcon;

    @Value("${aggreement.pulvis.icon}")
    private String aggreementPulvisIcon;

    @Value("${usage.default.medicationCycle:30}")
    private Integer usageDefaultMedicationCycle;

    @Value("${effective.rate.version:4.7.5}")
    private String effectiveRateVersion;

    public IPage<PrescriptionVO> historyPage(ImportPrescriptionRequest request) {
        // 查询顶层处方实例表
        IPage<PrescriptionVO> page = new Page<PrescriptionVO>(request.getPageNo(), request.getPageSize());
        IPage<PrescriptionVO> fatherPage = prescriptionInstanceRelationMapper.selectByImportPrescriptionRequest(request, page);
        List<PrescriptionVO> fatherList = fatherPage.getRecords();
        if (CollectionUtils.isEmpty(fatherList)) {
            return page;
        } else {
            //处理新的联合处方结构，转为老的处方实例结构
            for (int i = 0; i < fatherList.size(); i++) {
                PrescriptionVO prescriptionVO = fatherList.get(i);
                String instanceSn = prescriptionVO.getInstanceSn();
                if (instanceSn.startsWith(PropertyValueConstants.UNITE_PRESCRIPTION_SN_PRE)) {
                    PrescriptionVO preInstance = prescriptionInstanceRelationMapper.selectHistoryPrescriptionInfoByParentSn(instanceSn);
                    // 替换 list 中的元素
                    fatherList.set(i, preInstance);
                }
            }
        }
        //查询子集
        request.setParentSn(fatherList.stream().filter(i -> Objects.equals(i.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue())).map(PrescriptionVO::getInstanceSn).collect(Collectors.toList()));
        setInfo(request, fatherList);
        return page;
    }

    /**
     * 1、将子集全部查出
     * 2、子集+父级 合并成一个marge
     * 3、构建Map<父级Sn,List<子集>>
     * 3、通过marge内的信息获取协定方数据 并构建Map
     * 4、通过marge内的信息获处方详情数据 并构建Map
     * 5、遍历父级如存着子级遍历子级
     * 6、循环中构建信息
     *
     * @param request
     * @param fatherList
     */
    private void setInfo(ImportPrescriptionRequest request, List<PrescriptionVO> fatherList) {
        // 获取子集关系表
        request.setPrescriptionSn(null);
        IPage<PrescriptionVO> sonPage = CollectionUtils.isEmpty(request.getParentSn()) ? new Page<>(0, -1) : prescriptionInstanceRelationMapper.selectByImportPrescriptionRequest(request, new Page<>(0, -1));
        List<PrescriptionVO> sonList = sonPage.getRecords();
        Map<String, List<PrescriptionVO>> sonMap = sonList.stream().collect(Collectors.groupingBy(PrescriptionVO::getParentSn));
        List<PrescriptionVO> marge = new ArrayList<>();
        marge.addAll(sonList);
        marge.addAll(fatherList);
        // 协定方数据获取
        List<PrescriptionVO> xdf = marge.stream()
                .filter(i -> Objects.equals(i.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue()))
                .collect(Collectors.toList());
        List<PrescriptionEntity> prescriptionEntityList = CollectionUtils.isNotEmpty(xdf) ? prescriptionService.list(
                new LambdaQueryWrapper<PrescriptionEntity>().in(PrescriptionEntity::getPrescriptionSn, xdf.stream().map(PrescriptionVO::getPrescriptionSn).collect(Collectors.toList()))
                        .eq(PrescriptionEntity::getDelFlag, 0)
        ) : Collections.emptyList();
        Map<String, PrescriptionEntity> prescriptionEntityMap = Optional.of(prescriptionEntityList).orElse(Collections.emptyList())
                .stream().collect(Collectors.toMap(PrescriptionEntity::getPrescriptionSn, i -> i, (k1, k2) -> k2));

        // 西药中药数据获取
        List<MedicationRecomDetail> details = medicationRecomDetailDao.getDetailsByRecomIds(
                marge.stream()
                        .map(PrescriptionVO::getInstanceId).collect(Collectors.toSet())
        );
        Map<Long, List<MedicationRecomDetail>> detailMap = medicationRecomDetailDao.getRecomDetails(
                marge.stream()
                        .map(PrescriptionVO::getInstanceId).collect(Collectors.toSet())
        );

        Map<Long, ProductSkuBO> skuMap = Maps.newHashMap();
        Map<String, ProductSkuInfoVO> productSkuInfoVOMap = Maps.newHashMap();
        if (healthMallConfig.getRecommendAddToMallCart()) {
            Integer agencyId = cmsRecordAgencyImpl.getDoctorAgencyId(request.getDoctorId());
            List<RecommendSkuInfo> recommendSkuInfoList = Lists.newArrayList();
            for (MedicationRecomDetail item : details) {
                recommendSkuInfoList.add(RecommendSkuInfo.builder()
                        .skuId(item.getSkuId())
                        .quantity(item.getQuantity())
                        .build());
            }
            RecommendSkuRequest recommendSkuRequest = RecommendSkuRequest.builder()
                    .enableCompatibleOld(Boolean.TRUE)
                    .agencyId(agencyId)
                    .recommendSkuInfoList(recommendSkuInfoList)
                    .build();
            productSkuInfoVOMap.putAll(productBussinessRemoteApi.getProductSkuInfo(recommendSkuRequest).getData().stream().collect(Collectors.toMap(ProductSkuInfoVO::joinSkuIdAndQuantity, Function.identity())));
        } else {
            Set<Long> skuIds = details.stream().map(MedicationRecomDetail::getSkuId).collect(Collectors.toSet());
            skuMap = b2cFeignClient.getSkuMap(skuIds);
        }

        // 获取问诊信息
        // 获取老的实例表,现在的逻辑应该叫扩展表
        LambdaQueryWrapper<MedicationRecom> medicationRecomLambdaQueryWrapper = new LambdaQueryWrapper<MedicationRecom>()
                .in(MedicationRecom::getId,
                        marge.stream()
                                .map(PrescriptionVO::getInstanceId).collect(Collectors.toSet())
                );
        List<MedicationRecom> medicationRecomList = medicationRecomMapper.selectList(medicationRecomLambdaQueryWrapper);
        //诊断中西医拆分
        List<Diagnosis> diagnoses = CollectionUtils.isEmpty(medicationRecomList) ? Collections.emptyList() : medicationRecomMapper.selectDiagnosisByRecommendIdList(medicationRecomList.stream().map(MedicationRecom::getId).collect(Collectors.toList()));
        Map<Long, List<Diagnosis>> diagnosesRecommendIdMap = diagnoses.stream().collect(Collectors.groupingBy(Diagnosis::getRecommendId));


        // 协定方+推荐方SN,协定方+推荐方关联详情
        Map<String, PrescriptionBusinessRelationResponse> relationResponseMap = new HashMap<>();
        Map<String, PrescriptionRecomDetail> prescriptionRecomDetailMap = new HashMap<>();
        Set<String> snSet = marge.stream().filter(i -> Objects.equals(i.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue())).map(PrescriptionVO::getPrescriptionSn).collect(Collectors.toSet());
        if (CollectionUtils.isNotEmpty(snSet)) {
            PrescriptionBusinessRelationRequest relationRequest = new PrescriptionBusinessRelationRequest();
            relationRequest.setBusinessType(PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue());
            relationRequest.setRelationBusinessType(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue());
            relationRequest.setBusinessCodeSet(snSet);
            List<PrescriptionBusinessRelationResponse> responseList = businessRelationService.selectByPrescriptionBusinessRelationRequest(relationRequest);
            relationResponseMap = Optional.ofNullable(responseList).orElse(Collections.emptyList())
                    .stream().collect(Collectors.toMap(prescriptionBusinessRelationResponse -> prescriptionBusinessRelationResponse.getBusinessCode() + prescriptionBusinessRelationResponse.getRelationBusinessCode(), i -> i, (k1, k2) -> k2));

            // 药品SKU+推荐方SN,药品SKU+推荐方关联详情
            List<PrescriptionRecomDetail> prescriptionRecomDetails = prescriptionRecommendMapper.getDetailsByRecomSnList(snSet);
            prescriptionRecomDetailMap = Optional.ofNullable(prescriptionRecomDetails).orElse(Collections.emptyList())
                    .stream().collect(Collectors.toMap(detail -> detail.getMedicineId() + detail.getPrescriptionSn(), i -> i, (k1, k2) -> k2));
        }
        // 开始设置详情值
        for (PrescriptionVO father : fatherList) {
            if (Objects.equals(father.getInstanceBusinessType(), 4)) {
                List<PrescriptionVO> thisWesternSonList = Objects.isNull(sonMap.get(father.getInstanceSn())) ? Collections.emptyList() : sonMap.get(father.getInstanceSn()).stream().filter(i -> Objects.nonNull(i) && Objects.equals(i.getInstanceType(), 1)).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(thisWesternSonList)) {
                    father.setWesternInstanceId(thisWesternSonList.get(0).getInstanceId());
                    father.setWesternInstanceSn(thisWesternSonList.get(0).getInstanceSn());
                }
            } else {
                father.setWesternInstanceId(father.getInstanceId());
                father.setWesternInstanceSn(father.getInstanceSn());
            }
            father.setRelationPrescriptionList(getPrescriptionVOList(father, sonMap, prescriptionEntityMap, relationResponseMap));
            father.setMedicineDetails(getMedicineDetailList(father, sonMap, detailMap));
            father.setSkus(getSkuList(father, sonMap, detailMap, skuMap, productSkuInfoVOMap, prescriptionRecomDetailMap));
            getWestDiagnoses(father, sonMap, diagnosesRecommendIdMap, father);
            setType(father);
        }

    }

    private static void setType(PrescriptionVO father) {
        father.setRootBusinessType(father.getInstanceBusinessType());
        boolean chinese = false;
        boolean west = false;
        if (CollectionUtils.isNotEmpty(father.getMedicineDetails()) || CollectionUtils.isNotEmpty(father.getRelationPrescriptionList())) {
            chinese = true;
        }
        if (CollectionUtils.isNotEmpty(father.getSkus())) {
            west = true;
        }
        father.setSonBusinessType(chinese && west ? 12 : (chinese ? RecomTypeEnum.RECOM_TYPE_CHINESE.getValue() : RecomTypeEnum.RECOM_TYPE_WESTERN.getValue()));
    }


    public List<MedicineDetail> getMedicineDetailList(PrescriptionVO father, Map<String, List<PrescriptionVO>> sonMap, Map<Long, List<MedicationRecomDetail>> detailMap) {
        List<MedicineDetail> list = new ArrayList<>();
        getMedicineDetail(detailMap, list, father);

        List<PrescriptionVO> sonList = sonMap.get(father.getInstanceSn());
        for (PrescriptionVO prescriptionVO : Optional.ofNullable(sonList).orElse(Collections.emptyList())) {
            getMedicineDetail(detailMap, list, prescriptionVO);
        }
        return list;
    }

    private void getMedicineDetail(Map<Long, List<MedicationRecomDetail>> detailMap, List<MedicineDetail> list, PrescriptionVO prescriptionVO) {
        if (Objects.isNull(prescriptionVO) || !Objects.equals(prescriptionVO.getInstanceType(), PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue()))
            return;
        List<MedicationRecomDetail> chineseDetail = detailMap.get(prescriptionVO.getInstanceId());
        for (MedicationRecomDetail recomDetail : Optional.ofNullable(chineseDetail).orElse(Collections.emptyList())) {
            MedicineDetail detail = new MedicineDetail();
            Long skuId = recomDetail.getSkuId();
            detail.setId(skuId);
            detail.setName(recomDetail.getName());
            detail.setDecoctionGram(BigDecimalUtil.F2Y(Long.valueOf(recomDetail.getQuantity())));
            detail.setGramPrice(BigDecimalUtil.F2Y(Long.valueOf(recomDetail.getSalePrice())));
            detail.setPrice(detail.getDecoctionGram().multiply(detail.getGramPrice()).setScale(2, BigDecimal.ROUND_HALF_UP));
            list.add(detail);
        }
    }

    public List<Sku> getSkuList(PrescriptionVO father, Map<String, List<PrescriptionVO>> sonMap, Map<Long, List<MedicationRecomDetail>> detailMap, Map<Long, ProductSkuBO> skuMap, Map<String, ProductSkuInfoVO> productSkuInfoVOMap, Map<String, PrescriptionRecomDetail> prescriptionRecomDetailMap) {
        List<Sku> list = new ArrayList<>();
        getSku(father, detailMap, skuMap, productSkuInfoVOMap, list, father, prescriptionRecomDetailMap);

        List<PrescriptionVO> sonList = sonMap.get(father.getInstanceSn());
        for (PrescriptionVO prescriptionVO : Optional.ofNullable(sonList).orElse(Collections.emptyList())) {
            getSku(father, detailMap, skuMap, productSkuInfoVOMap, list, prescriptionVO, prescriptionRecomDetailMap);
        }
        return list;
    }

    private void getWestDiagnoses(PrescriptionVO father, Map<String, List<PrescriptionVO>> sonMap, Map<Long, List<Diagnosis>> diagnosesRecommendIdMap, PrescriptionVO prescriptionVO) {
        List<PrescriptionVO> all = new ArrayList<>();
        all.add(father);
        List<PrescriptionVO> sonList = sonMap.getOrDefault(prescriptionVO.getInstanceSn(), Collections.emptyList());
        all.addAll(sonList);
        List<Diagnosis> diagnoses = new ArrayList<>();
        all.stream().forEach(i -> {
            List<Diagnosis> diagnosisList = diagnosesRecommendIdMap.getOrDefault(i.getInstanceId(), Collections.emptyList());
            diagnoses.addAll(diagnosisList);
        });
        List<Diagnosis> uniqueDiagnoses = diagnoses.stream()
                .collect(Collectors.toMap(
                        Diagnosis::getId, // key is the diagnosis ID
                        Function.identity(), // value is the diagnosis object itself
                        (existing, replacement) -> existing // in case of a key collision, keep the existing entry
                ))
                .values() // Get the Collection<Diagnosis> from the values of the map
                .stream() // Stream the values
                .collect(Collectors.toList());

        prescriptionVO.setDiagnoses(uniqueDiagnoses.stream().filter(i -> Objects.equals(i.getDiagnosisType(), 1)).collect(Collectors.toList()));
        List<Diagnosis> chineseDiagnosisList = uniqueDiagnoses.stream().filter(i -> Objects.equals(i.getDiagnosisType(), 2)).collect(Collectors.toList());
        if (CollUtil.isNotEmpty(chineseDiagnosisList)) {
            prescriptionVO.setChineseDiagnosis(BeanUtil.copyToList(chineseDiagnosisList, ChineseDiagnosisVO.class));
        }

    }

    private void getSku(PrescriptionVO father, Map<Long, List<MedicationRecomDetail>> detailMap, Map<Long, ProductSkuBO> skuMap, Map<String, ProductSkuInfoVO> productSkuInfoVOMap, List<Sku> list, PrescriptionVO prescriptionVO, Map<String, PrescriptionRecomDetail> prescriptionRecomDetailMap) {
        if (Objects.isNull(prescriptionVO) || !Objects.equals(prescriptionVO.getInstanceType(), PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue())) {
            return;
        }
        List<MedicationRecomDetail> medicationRecomDetails = detailMap.get(prescriptionVO.getInstanceId());
        for (MedicationRecomDetail recomDetail : Optional.ofNullable(medicationRecomDetails).orElse(Collections.emptyList())) {
            Sku sku = new Sku();
            Long skuId = recomDetail.getSkuId();
            sku.setSkuId(skuId);
            ProductSkuBO skuBO = null;
            if (healthMallConfig.getRecommendAddToMallCart()) {
                ProductSkuInfoVO productSkuInfoVO = productSkuInfoVOMap.get(String.join(StrUtil.DASHED, recomDetail.getSkuId().toString(), String.valueOf(recomDetail.getQuantity())));
                if (Objects.nonNull(productSkuInfoVO)) {
                    skuBO = productSkuInfoVO.getProductSkuBO();
                }
            } else {
                skuBO = skuMap.get(recomDetail.getSkuId());
            }
            sku.setName(Objects.nonNull(skuBO) ? skuBO.getName() : "");
            sku.setMedicineAttributeId(Objects.nonNull(skuBO) ? skuBO.getDefaultFlag() : null);
            sku.setQuantity(recomDetail.getQuantity());
            sku.setRealNum(recomDetail.getQuantity());
            if (healthMallConfig.getRecommendAddToMallCart() && Objects.nonNull(skuBO)) {
                //新架构商品政策信息
                sku.setSkuLabelInfoVOList(skuBO.getSkuLabelInfoVOList());
            }
            list.add(sku);
        }
    }

    private List<PrescriptionSimpleVO> getPrescriptionVOList(PrescriptionVO father, Map<String, List<PrescriptionVO>> sonMap, Map<String, PrescriptionEntity> prescriptionEntityMap, Map<String, PrescriptionBusinessRelationResponse> relationResponseMap) {
        List<PrescriptionSimpleVO> list = new ArrayList<>();
        buildXieDingFang(list, prescriptionEntityMap, father, null);
        List<PrescriptionVO> sonList = sonMap.get(father.getInstanceSn());
        if (CollectionUtils.isEmpty(sonList)) return list;
        for (PrescriptionVO son : sonList) {
            buildXieDingFang(list, prescriptionEntityMap, son, relationResponseMap.get(father.getPrescriptionSn() + son.getPrescriptionSn()));
        }
        return list;
    }

    private void buildXieDingFang(List<PrescriptionSimpleVO> list, Map<String, PrescriptionEntity> prescriptionEntityMap, PrescriptionVO son, PrescriptionBusinessRelationResponse relation) {
        if (Objects.isNull(son) || !Objects.equals(son.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue()))
            return;
        PrescriptionSimpleVO prescriptionVO = new PrescriptionSimpleVO();
        prescriptionVO.setPrescriptionSn(son.getPrescriptionSn());
        prescriptionVO.setPrescriptionName(Objects.nonNull(prescriptionEntityMap.get(prescriptionVO.getPrescriptionSn())) ? prescriptionEntityMap.get(prescriptionVO.getPrescriptionSn()).getPrescriptionName() : "");
        prescriptionVO.setInstanceNum(son.getInstanceNum());
        prescriptionVO.setInstanceId(son.getInstanceId());
        prescriptionVO.setNum(Objects.nonNull(relation) ? relation.getRelationNum() * son.getInstanceNum() : son.getQuantity());
        prescriptionVO.setDosageTypeStr(DosageTypeEnum.getNameByType(prescriptionVO.getDosageType()));
        list.add(prescriptionVO);
    }

    public IPage<PrescriptionVO> recommendPage(@RequestBody ImportPrescriptionRequest request) {
        // feat(模式二、协定方合规化、中药开方优化项目):诊断信息为空则不查询推荐处方
        if (CollectionUtils.isEmpty(request.getDiagnoses())) {
            return new Page<>(request.getPageNo(), request.getPageSize());
        }
        request.setPageSize(request.getPageSize() <= 20 ? 20 : request.getPageSize());
        PrescriptionRecommendSumQueryVO prescriptionRecommendSumQueryVO = new PrescriptionRecommendSumQueryVO();
        prescriptionRecommendSumQueryVO.setDiagnoses(request.getDiagnoses());
        prescriptionRecommendSumQueryVO.setDoctorId(request.getDoctorId());
        prescriptionRecommendSumQueryVO.setPatientId(request.getPatientId());
        request.setUcDoctorId(UserUtil.getUserId());
        prescriptionRecommendSumQueryVO.setUcDoctorId(request.getUcDoctorId());
        List<RecommendPrescriptionVO> prescriptionVOList = prescriptionRecommendService.getSuggestWesternLisV2(prescriptionRecommendSumQueryVO, Boolean.TRUE);
        getXdf(request, prescriptionVOList);

        if (CollUtil.isNotEmpty(prescriptionVOList)) {
            Set<String> codeSet = prescriptionVOList.stream().map(RecommendPrescriptionVO::getPrescriptionSn).collect(Collectors.toSet());
            //推荐处方关联的协定方
            Map<String, List<PrescriptionSimpleVO>> prescriptionSimpleVOMap = prescriptionService.queryPrescriptionRelation(codeSet);
            prescriptionVOList.forEach(s -> {
                List<PrescriptionSimpleVO> vos = prescriptionSimpleVOMap.getOrDefault(s.getPrescriptionSn(), Collections.emptyList());
                s.setRelationPrescriptionList(vos);
                //推荐处方金额 元
                BigDecimal price = NumberUtil.toBigDecimal(s.getTotalAmount());
                //关联协定方总金额 单个金额*关联数量
                BigDecimal xdfPrice = vos.stream().map(prescription -> prescription.getPrice().multiply(BigDecimal.valueOf(prescription.getNum()))).reduce(BigDecimal.ZERO, BigDecimal::add);
                BigDecimal total = NumberUtil.add(price, xdfPrice);
                s.setTotalAmount(NumberUtil.toStr(total));
                s.setTotalAmt(BigDecimalUtil.Y2F(total).intValue());
                if (CollUtil.isNotEmpty(s.getSelfRecommendDoctorUcId()) && s.getSelfRecommendDoctorUcId().contains(UserUtil.getUserId().intValue())) {
                    //推荐处方绑定了自荐医生
                    s.setRelationDoctor(1);
                }
            });
        }

        //推荐处方列表
        List<PrescriptionVO> suggestWesternList = Lists.newArrayList();
        for (RecommendPrescriptionVO prescriptionVO : prescriptionVOList) {
            PrescriptionVO prescriptionResponse = new PrescriptionVO();
            prescriptionResponse.setSkus(prescriptionVO.getSkus());
            prescriptionResponse.setRelationPrescriptionList(prescriptionVO.getRelationPrescriptionList());
            try {
                prescriptionVO.setMedicineTypeInfo(StringUtils.isNotBlank(prescriptionVO.getMedicineTypeInfoStr()) ? JSONArray.parseArray(prescriptionVO.getMedicineTypeInfoStr(), Integer.class) : null);
            } catch (Exception e) {
                log.info("药品类型json转换失败 id:{}", prescriptionVO);
            }
            BeanUtil.copyProperties(prescriptionVO, prescriptionResponse);
            suggestWesternList.add(prescriptionResponse);
            setType(prescriptionResponse);
            prescriptionResponse.setRootBusinessType(PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue());
        }
        //协定方
        List<PrescriptionVO> protocolList = getXdfPage(request);
        //推荐套餐
        List<PrescriptionVO> recommendPackageList = recommendedMedicineService.getRecommendPackageList(request);

        //排序
        List<PrescriptionVO> result = sortPrescriptionVO(protocolList, suggestWesternList, recommendPackageList);
        return PageUtil.newPage(result, request);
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
    private List<PrescriptionVO> sortPrescriptionVO(List<PrescriptionVO> prescriptionVOList, List<PrescriptionVO> recommendPrescriptionVOList, List<PrescriptionVO> recommendedPackageList) {
        log.info("invoke prescriptionVOList:{},recommendPrescriptionVOList:{},recommendedPackageList:{}", JSONArray.toJSONString(prescriptionVOList), JSONArray.toJSONString(recommendPrescriptionVOList), JSONArray.toJSONString(recommendedPackageList));
        List<PrescriptionVO> result = Lists.newArrayList();
        List<PrescriptionVO> platformPrescriptionVOList = Lists.newArrayList();
        if (CollectionUtil.isNotEmpty(prescriptionVOList)) {
            //自研合作协定方
            List<PrescriptionVO> ownerCooperationPrescriptionVOList = prescriptionVOList.stream().filter(s -> PrescriptionSourceTypeEnum.COOPERATION.getValue().equals(s.getSourceType()) && s.getOwner() == 1).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(ownerCooperationPrescriptionVOList)) {
                //相同按照【首次使用时间】【主键ID】 倒序
                result.addAll(ownerCooperationPrescriptionVOList.stream().sorted(Comparator.comparing(PrescriptionVO::getFirstUseTime).reversed().thenComparing(Comparator.comparing(PrescriptionVO::getId).reversed())).collect(Collectors.toList()));
            }
            //科室合作协定方
            List<PrescriptionVO> relationDoctorPrescriptionVOList = prescriptionVOList.stream().filter(s -> PrescriptionSourceTypeEnum.COOPERATION.getValue().equals(s.getSourceType()) && s.getRelationDoctor() == 1).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(relationDoctorPrescriptionVOList)) {
                //相同按照【推荐权重】【主键ID】 倒序
                result.addAll(relationDoctorPrescriptionVOList.stream().sorted(Comparator.comparing(PrescriptionVO::getSuggestWeight).reversed().thenComparing(Comparator.comparing(PrescriptionVO::getId).reversed())).collect(Collectors.toList()));
            }
            //平台协定方
            platformPrescriptionVOList.addAll(prescriptionVOList.stream().filter(s -> PrescriptionSourceTypeEnum.PLATFORM.getValue().equals(s.getSourceType())).collect(Collectors.toList()));
        }
        List<PrescriptionVO> prescriptionVOS = Stream.of(platformPrescriptionVOList, recommendPrescriptionVOList, recommendedPackageList).filter(list -> CollectionUtil.isNotEmpty(list)).flatMap(List::stream).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(prescriptionVOS)) {
            return result;
        }
        log.info("invoke prescriptionVOS:{}", JSONArray.toJSONString(prescriptionVOS));
        Collections.sort(prescriptionVOS, (o1, o2) -> {
            // 如果两个对象都是推荐处方
            if (PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue().equals(o1.getRootBusinessType())
                    && PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue().equals(o2.getRootBusinessType())) {
                // 按 RelationDoctor 排序
/*                if (!Objects.equals(o1.getRelationDoctor(), o2.getRelationDoctor())) {
                    return o2.getRelationDoctor().compareTo(o1.getRelationDoctor());
                }*/
                if (o1.getRelationDoctor() == 0 && o2.getRelationDoctor() == 1) {
                    return 1;
                }
                if (o2.getRelationDoctor() == 0 && o1.getRelationDoctor() == 1) {
                    return 1;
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
                if (PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue().equals(o1.getRootBusinessType())
                        && PrescriptionBusinessTypeEnum.RECOMMENDED_PACKAGE.getValue().equals(o2.getRootBusinessType())) {
                    return 1; // 推荐处方排在套餐之后
                }
                if (PrescriptionBusinessTypeEnum.RECOMMENDED_PACKAGE.getValue().equals(o1.getRootBusinessType())
                        && PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue().equals(o2.getRootBusinessType())) {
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

    public List<PrescriptionVO> getXdfPage(ImportPrescriptionRequest request) {
        QueryPrescriptionRequest queryPrescriptionRequest = new QueryPrescriptionRequest();
        queryPrescriptionRequest.setPageNo(request.getPageNo());
        queryPrescriptionRequest.setPageSize(request.getPageSize());
        List<PrescriptionDiagnosesRequest> diagnoses = new ArrayList<>();
        Optional.ofNullable(request.getDiagnoses()).orElse(Collections.emptyList())
                .forEach(i -> {
                    PrescriptionDiagnosesRequest prescriptionDiagnosesRequest = new PrescriptionDiagnosesRequest();
                    prescriptionDiagnosesRequest.setDiagnosisId(i.getId());
                    prescriptionDiagnosesRequest.setDiagnosisType(i.getDiagnosisType());
                    diagnoses.add(prescriptionDiagnosesRequest);
                });
        queryPrescriptionRequest.setDiagnoses(diagnoses);
        queryPrescriptionRequest.setSourceUcId(request.getUcDoctorId());
        queryPrescriptionRequest.setQueryType(2);//此参数过滤掉非自研协定方
        List<PrescriptionSimpleVO> prescriptionSimpleVOS = prescriptionService.queryProtocolPrescriptionList(queryPrescriptionRequest);
        //推荐处方关联的协定方
        buildPrescriptionSimpleVOOwner(prescriptionSimpleVOS, request.getUcDoctorId());
        return Optional.ofNullable(prescriptionSimpleVOS).orElse(Collections.emptyList()).stream()
                .map(i -> {
                    PrescriptionVO prescriptionVO = new PrescriptionVO();
                    prescriptionVO.setRelationPrescriptionList(Collections.singletonList(i));
                    prescriptionVO.setRootBusinessType(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue());
                    prescriptionVO.setSonBusinessType(RecomTypeEnum.RECOM_TYPE_CHINESE.getValue());
                    prescriptionVO.setFrequency(i.getFrequency());
                    prescriptionVO.setName(i.getPrescriptionName());
                    prescriptionVO.setEffectiveRateFlag(i.getEffectiveRateFlag());
                    prescriptionVO.setEffectiveRate(i.getEffectiveRate());
                    prescriptionVO.setPrescriptionSn(i.getPrescriptionSn());
                    prescriptionVO.setOwner(i.getOwner());
                    prescriptionVO.setFirstUseTime(i.getFirstUseTime());
                    prescriptionVO.setSuggestWeight(i.getSuggestWeight());
                    prescriptionVO.setId(i.getId());
                    prescriptionVO.setUsageDosageStr(i.getChineseUsageDosage().getUsageDosage());
                    prescriptionVO.setDeliveryPromptMessage(i.getDeliveryPromptMessage());
                    prescriptionVO.setThisBatchOrderCountInfo(i.getThisBatchOrderCountInfo());
                    prescriptionVO.setAgreementStartMakingQuantity(i.getAgreementStartMakingQuantity());
                    prescriptionVO.setSelfRecommendDoctorUcId(i.getSelfRecommendDoctorUcId());
                    prescriptionVO.setRelationDoctor(i.getRelationDoctor());
                    prescriptionVO.setSourceType(i.getSourceType());
                    return prescriptionVO;
                }).collect(Collectors.toList());
    }

    public void getXdf(ImportPrescriptionRequest queryVO, List<RecommendPrescriptionVO> recommendPrescriptionVOList) {
        Set<String> codeSet = recommendPrescriptionVOList.stream().map(RecommendPrescriptionVO::getPrescriptionSn).collect(Collectors.toSet());
        //推荐处方关联的协定方
        Map<String, List<PrescriptionSimpleVO>> prescriptionSimpleVOMap = prescriptionService.queryPrescriptionRelation(codeSet);
        List<PrescriptionSimpleVO> allPrescriptionSimpleVO = prescriptionSimpleVOMap.values().stream()
                .flatMap(List::stream)
                .collect(Collectors.toList());
        buildPrescriptionSimpleVOOwner(allPrescriptionSimpleVO, queryVO.getUcDoctorId());
        Map<String, List<PrescriptionSimpleVO>> snPrescriptionSimpleVOMap = allPrescriptionSimpleVO.stream().collect(Collectors.groupingBy(PrescriptionSimpleVO::getPrescriptionSn));

        recommendPrescriptionVOList.forEach(s -> {
            List<PrescriptionSimpleVO> simpleVO = snPrescriptionSimpleVOMap.getOrDefault(s.getPrescriptionSn(), Collections.emptyList());
            s.setRelationPrescriptionList(simpleVO);
        });
    }

    public PageResult<PrescriptionVO> commendPage(@RequestBody ImportPrescriptionRequest request) {
        PrescriptionRecommendPageQueryVO queryVO = new PrescriptionRecommendPageQueryVO();
        queryVO.setDiagnoses(request.getDiagnoses());
        queryVO.setDoctorId(request.getDoctorId());
        queryVO.setPatientId(request.getPatientId());
        queryVO.setPageNo(request.getPageNo());
        queryVO.setPageSize(request.getPageSize());
        queryVO.setType(3);
        queryVO.setCommonKeyWord(request.getCommonKeyWord());
        List<PrescriptionVO> all = new ArrayList<>();

        PageVO<com.naiterui.ehp.bs.recommend.vo.recom.res.PrescriptionVO> pageVO = null;
        PageVO<ChineseHistoryPrescriptionVO> chinesePageList = null;
        if (request.getRecomType() == null || request.getRecomType() == 1) {
            pageVO = prescriptionRecommendService.westernPageList(queryVO);
        }
        if (request.getRecomType() == null || request.getRecomType() == 2) {
            chinesePageList = prescriptionRecommendService.chinesePageList(queryVO);
        }
        if (pageVO != null) {
            all.addAll(
                    Optional.ofNullable(pageVO.getResult()).orElse(Collections.emptyList()).stream().map(i -> {
                        i.setRootBusinessType(PrescriptionBusinessTypeEnum.COMMON_PRESCRIPTION.getValue());
                        i.setSonBusinessType(RecomTypeEnum.RECOM_TYPE_WESTERN.getValue());
                        return i;
                    }).collect(Collectors.toList())
            );
        }
        if (chinesePageList != null) {
            all.addAll(
                    Optional.ofNullable(chinesePageList.getResult()).orElse(Collections.emptyList()).stream().map(i -> {
                        PrescriptionVO prescriptionVO = new PrescriptionVO();
                        BeanUtil.copyProperties(i, prescriptionVO, "diagnoses");
                        prescriptionVO.setChineseDiagnosis(BeanUtil.copyToList(Optional.ofNullable(i.getDiagnoses()).orElse(Collections.emptyList()), ChineseDiagnosisVO.class));
                        prescriptionVO.setRootBusinessType(PrescriptionBusinessTypeEnum.COMMON_PRESCRIPTION.getValue());
                        prescriptionVO.setSonBusinessType(RecomTypeEnum.RECOM_TYPE_CHINESE.getValue());
                        return prescriptionVO;
                    }).collect(Collectors.toList())
            );
        }
        return new PageResult<>(all,
                Math.max(pageVO == null ? 0 : pageVO.getTotalCount(), chinesePageList == null ? 0 : chinesePageList.getTotalCount()),
                Math.max(pageVO == null ? 0 : pageVO.getPageSize(), chinesePageList == null ? 0 : chinesePageList.getNextPage()),
                request.getPageNo()
        );
    }

    private Integer getDoctorAgencyId(Long doctorId) {
        RecordHospitalBO recordHospital = doctorFeignClient.getRecordHospitalByDoctor(doctorId);
        return Optional.ofNullable(recordHospital)
                .map(RecordHospitalBO::getId)
                .map(Long::intValue)
                .orElse(AgencyContant.TONGLU_AGENCY);
    }

    private List<RecommendPrescriptionVO> sortBySuggestWeightWithRecommendPrescriptionVO(List<RecommendPrescriptionVO> voList) {
        return voList.stream().sorted(Comparator.comparing(RecommendPrescriptionVO::getSuggestWeight, Comparator.nullsFirst(Integer::compareTo)).reversed()).collect(Collectors.toList());
    }

    /**
     * @param relationPrescriptionList
     * @param ucDoctorId
     */
    private void buildPrescriptionSimpleVOOwner(List<PrescriptionSimpleVO> relationPrescriptionList, Long ucDoctorId) {
        if (CollectionUtils.isEmpty(relationPrescriptionList)) {
            return;
        }
        List<QueryAgreementSkuPolicyRequest> policyRequests = Lists.newArrayListWithCapacity(relationPrescriptionList.size());
        relationPrescriptionList.forEach(p -> {
            if (ObjectUtil.equals(p.getSourceType(), PrescriptionSourceTypeEnum.COOPERATION.getValue())) {
                policyRequests.add(QueryAgreementSkuPolicyRequest.builder()
                        .skuCode(p.getPrescriptionSn()).agencyId(Long.valueOf(p.getAgencyId())).build());
            }
        });
        //政策信息查询
        List<SkuPolicyDetailVO> skuPolicyDetailVOS = productFeignPlus.listAgreementSkuPolicy(policyRequests);
        Map<String, SkuPolicyDetailVO> stringSkuPolicyDetailVOMap = Optional.ofNullable(skuPolicyDetailVOS).orElse(Collections.emptyList())
                .stream().collect(Collectors.toMap(SkuPolicyDetailVO::getSkuCode, i -> i, (k1, k2) -> k1));
        for (PrescriptionSimpleVO prescriptionSimpleVO : relationPrescriptionList) {
            prescriptionSimpleVO.setOwner(0);
            SkuPolicyDetailVO skuPolicyDetailVO = stringSkuPolicyDetailVOMap.get(prescriptionSimpleVO.getPrescriptionSn());
            if (Objects.isNull(skuPolicyDetailVO) || Objects.isNull(skuPolicyDetailVO.getSkuOwnershipVO()) || CollectionUtils.isEmpty(skuPolicyDetailVO.getSkuOwnershipVO().getDoctorInfoList()))
                continue;
            if (skuPolicyDetailVO.getSkuOwnershipVO().getDoctorInfoList().stream().map(SkuOwnershipVO.DoctorInfo::getUcDoctorId).collect(Collectors.toList()).contains(ucDoctorId)) {
                prescriptionSimpleVO.setOwner(1);
            }
        }
    }

    public PageResult<PrescriptionRecommendedVO> recommendedPage(ImportPrescriptionRequest request) {
        PrescriptionRecommendedReq req = new PrescriptionRecommendedReq();
        req.setDoctorId(request.getDoctorId());
        req.setDiagnosisVOList(BeanUtil.copyToList(request.getDiagnoses(), DiagnosisVO.class));
        req.setUcDoctorId(request.getUcDoctorId());
        Integer currentRoleId = request.getCurrentRoleId();
        req.setCurrentRoleId(currentRoleId);
        IPage<PrescriptionRecommendedVO> page;
        // 20250618 预病历版本号兼容逻辑 （医生端接口给BD端用）
        if (ObjectUtil.equals(AccountTypeEnum.ASSISTANT.getValue(), currentRoleId)) {
            // BD端走新逻辑
            page = combinationPrescriptionV2Service.combinationRecommendedPage(req);
        } else {
            String version = ObjectUtil.isNotEmpty(RequestContextHolderUtil.getRequest()) ? RequestContextHolderUtil.getRequest().getHeader("_v") : "";
            if (StrUtil.isBlank(version) || (StrUtil.isNotBlank(version) && VersionUtil.compareVersion(effectiveRateVersion, version) >= 0)) {
                // version 当前版本号小于等于 effectiveRateVersion设置的版本号(低版本走老服务)
                page = recommendedPrescriptionService.recommendedPage(req);
            } else {
                page = combinationPrescriptionV2Service.combinationRecommendedPage(req);
            }
        }
        return new PageResult<>(page.getRecords(), (int) page.getTotal(), (int) page.getSize(), (int) page.getPages());
    }


    public IPage<HistoryPrescriptionInfoVO> historyPrescriptionPage(ImportPrescriptionRequest request) {
        Long ucDoctorId = UserUtil.getUserId();
        Long doctorAgencyId = mallServicePlus.getDoctorAgencyId(ucDoctorId);
        Long patientId = request.getPatientId();
        if (ObjectUtil.isNotNull(patientId)) {
            List<Long> ucPatientIds = patientFacadePlus.selectUcIdsByPatientIds(Collections.singletonList(patientId));
            request.setUcPatientId(ucPatientIds.get(0));
        }
        request.setUcDoctorId(ucDoctorId);

        // 处理就诊人信息查询 检验和患者匹配（不传时不校验 做好兼容性处理）
        List<PatientProfileCommonVO> profileCommonVOS = recomUtil.listPatientProfileCommonBatch(request.getUcPatientId(), null);
        if (!recomUtil.checkEffectPatientProfile(request.getPatientProfileId(), profileCommonVOS)) {
            AssertUtils.notTrue(true, "就诊人和患者信息不匹配");
        }

        // 查询顶层处方实例表 20250607 优化,将sql拆成两个查询
        List<Long> parentIds = prescriptionInstanceRelationMapper.selectParentIds(request);
        request.setParentIds(parentIds);
        IPage<HistoryPrescriptionInfoVO> page = new Page<>(request.getPageNo(), request.getPageSize());
        IPage<HistoryPrescriptionInfoVO> fatherPage = prescriptionInstanceRelationMapper.selectParentPage(request, page);
        List<HistoryPrescriptionInfoVO> records = fatherPage.getRecords();
        if (CollUtil.isEmpty(records)) {
            return page;
        }

        // 获取所有的关联ID和推荐ID
        List<Long> relationIds = records.stream().map(HistoryPrescriptionInfoVO::getInstanceRelationId).collect(Collectors.toList());
        List<HistoryPrescriptionInfoVO> historyPrescriptionInfos = prescriptionInstanceRelationMapper.selectPreInstanceByParenIds(relationIds);
        List<Long> allRecomIds = historyPrescriptionInfos.stream()
                .flatMap(info -> info.getPrescriptionInstances().stream())
                .map(HistoryPrescriptionInfoVO.PrescriptionInstanceVO::getRecommendId)
                .collect(Collectors.toList());

        historyPrescriptionInfos.forEach(info -> info.setPatientProfileCommonVO(recomUtil.getPatientProfileCommonVO(request.getUcPatientId(), info.getPatientProfileId(), profileCommonVOS)));

        // 获取所有诊断信息和药品信息，并按recommendId分组
        Map<Long, List<DrMedicationRecomDiagnosis>> diagnoseMap = recomDiagnosisService.listByPresIdsAndType(allRecomIds, PrescriptionConstant.PRES_ONLINE)
                .stream().collect(Collectors.groupingBy(DrMedicationRecomDiagnosis::getRecommendId));

        Map<Long, List<MedicationRecomDetail>> medicationDetailMap = recomDetailService.getMedicationDetailByPresIdAndType(allRecomIds, PrescriptionConstant.PRES_ONLINE)
                .stream().collect(Collectors.groupingBy(MedicationRecomDetail::getRecommendId));

        // 处理诊断
        historyPrescriptionInfos.forEach(info -> processDiagnosis(info, diagnoseMap));

        // 组装返回值，处理药品信息
        Map<Long, List<SkuLabelInfoVO>> skuLabelInfoVOMap = productBussinessRemoteApi.getSkuLabelInfo(medicationDetailMap.values().stream()
                .flatMap(List::stream).map(MedicationRecomDetail::getSkuId).collect(Collectors.toSet()), true, doctorAgencyId).getData();

        historyPrescriptionInfos.forEach(info -> processMedications(info, medicationDetailMap, skuLabelInfoVOMap));

        fatherPage.setRecords(historyPrescriptionInfos);

        //合并西药
        for (HistoryPrescriptionInfoVO record : fatherPage.getRecords()) {
            Map<Long, HistoryPrescriptionInfoVO.PrescriptionInstanceSkuVO> skuMap = new HashMap<>();
            HistoryPrescriptionInfoVO.PrescriptionInstanceVO westernMedicineInstance = null;
            for (HistoryPrescriptionInfoVO.PrescriptionInstanceVO instance : record.getPrescriptionInstances()) {
                if (!PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue().equals(instance.getRecomType())) {
                    continue;
                }
                if (westernMedicineInstance == null) {
                    westernMedicineInstance = instance;
                }
                for (HistoryPrescriptionInfoVO.PrescriptionInstanceSkuVO sku : instance.getInstanceSkus()) {
                    skuMap.merge(sku.getSkuId(), sku, (a, b) -> {
                        a.setQuantity(NumberUtil.add(a.getQuantity(), b.getQuantity()));
                        return a;
                    });
                }
                instance.setInstanceSkus(Collections.emptyList());
            }
            // 只设置第一个西药处方的 sku 列表
            if (westernMedicineInstance != null) {
                westernMedicineInstance.setInstanceSkus(new ArrayList<>(skuMap.values()));
            }
        }
        return fatherPage;
    }

    public List<HistoryPrescriptionInfoVO> listByLastCureConsult(ImportPrescriptionRequest request) {
        Long ucDoctorId = UserUtil.getUserId();
        Long doctorAgencyId = mallServicePlus.getDoctorAgencyId(ucDoctorId);
        Long patientId = request.getPatientId();
        if (ObjectUtil.isNotNull(patientId)) {
            List<Long> ucPatientIds = patientFacadePlus.selectUcIdsByPatientIds(Collections.singletonList(patientId));
            request.setUcPatientId(ucPatientIds.get(0));
        }
        request.setUcDoctorId(ucDoctorId);
        if (CollUtil.isEmpty(request.getParentSn())) {
            CureConsultPatientDateVO onlyConsultRecently = cureFeignPlus.getOnlyConsultRecently(request.getUcPatientId(), request.getUcDoctorId());
            if (Objects.isNull(onlyConsultRecently)){
                return Collections.emptyList();
            }
            // 查询处方
            List<MedicationRecom> medicationRecoms = medicationRecomService.getByCureConsult(request.getUcDoctorId(), request.getUcPatientId(), Long.valueOf(onlyConsultRecently.getId()));
            // 查询健康辅助方
            List<HealthPrescriptionDetailVO> healthPrescriptionDetailVOS = healthPrescriptionMapper.getByCureConsult(request.getUcPatientId(), request.getUcDoctorId(), Long.valueOf(onlyConsultRecently.getId()));
            ArrayList<String> allRecomSns = new ArrayList<>();
            if (CollUtil.isNotEmpty(medicationRecoms)){
                List<String> collect = medicationRecoms.stream().map(MedicationRecom::getSerialNumber).collect(Collectors.toList());
                allRecomSns.addAll(collect);
            }
            if (CollUtil.isNotEmpty(healthPrescriptionDetailVOS)){
                List<String> collect = healthPrescriptionDetailVOS.stream().map(HealthPrescriptionDetailVO::getSerialNumber).collect(Collectors.toList());
                allRecomSns.addAll(collect);
            }
            if (CollUtil.isEmpty(allRecomSns)){
                return Collections.emptyList();
            }
            List<String> collect = instanceRelationService.queryByInstanceSns(allRecomSns).stream().map(PrescriptionInstanceRelation::getParentSn).collect(Collectors.toList());
            request.setParentSn(collect);
        }
        List<PrescriptionInstanceRelation> prescriptionInstanceRelations = instanceRelationService.queryByInstanceSns(request.getParentSn());

        if (CollUtil.isEmpty(prescriptionInstanceRelations)) {
            return Collections.emptyList();
        }
        List<HistoryPrescriptionInfoVO> records = prescriptionInstanceRelations.stream().map(i -> {
            HistoryPrescriptionInfoVO historyPrescriptionInfoVO = new HistoryPrescriptionInfoVO();
            historyPrescriptionInfoVO.setInstanceRelationId(i.getId());
            return historyPrescriptionInfoVO;
        }).collect(Collectors.toList());


        // 获取所有的关联ID和推荐ID
        List<Long> relationIds = records.stream().map(HistoryPrescriptionInfoVO::getInstanceRelationId).collect(Collectors.toList());
        List<HistoryPrescriptionInfoVO> historyPrescriptionInfos = prescriptionInstanceRelationMapper.selectPreInstanceByParenIds(relationIds);
        List<Long> allRecomIds = historyPrescriptionInfos.stream()
                .flatMap(info -> info.getPrescriptionInstances().stream())
                .map(HistoryPrescriptionInfoVO.PrescriptionInstanceVO::getRecommendId)
                .collect(Collectors.toList());

        // 获取所有诊断信息和药品信息，并按recommendId分组
        Map<Long, List<DrMedicationRecomDiagnosis>> diagnoseMap = recomDiagnosisService.listByPresIdsAndType(allRecomIds, PrescriptionConstant.PRES_ONLINE)
                .stream().collect(Collectors.groupingBy(DrMedicationRecomDiagnosis::getRecommendId));

        Map<Long, List<MedicationRecomDetail>> medicationDetailMap = recomDetailService.getMedicationDetailByPresIdAndType(allRecomIds, PrescriptionConstant.PRES_ONLINE)
                .stream().collect(Collectors.groupingBy(MedicationRecomDetail::getRecommendId));

        // 处理诊断
        historyPrescriptionInfos.forEach(info -> processDiagnosis(info, diagnoseMap));

        // 组装返回值，处理药品信息
        Map<Long, List<SkuLabelInfoVO>> skuLabelInfoVOMap = productBussinessRemoteApi.getSkuLabelInfo(medicationDetailMap.values().stream()
                .flatMap(List::stream).map(MedicationRecomDetail::getSkuId).collect(Collectors.toSet()), true, doctorAgencyId).getData();

        historyPrescriptionInfos.forEach(info -> processMedications(info, medicationDetailMap, skuLabelInfoVOMap));

        //合并西药
        for (HistoryPrescriptionInfoVO record : historyPrescriptionInfos) {
            Map<Long, HistoryPrescriptionInfoVO.PrescriptionInstanceSkuVO> skuMap = new HashMap<>();
            HistoryPrescriptionInfoVO.PrescriptionInstanceVO westernMedicineInstance = null;
            for (HistoryPrescriptionInfoVO.PrescriptionInstanceVO instance : record.getPrescriptionInstances()) {
                if (!PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue().equals(instance.getRecomType())) {
                    continue;
                }
                if (westernMedicineInstance == null) {
                    westernMedicineInstance = instance;
                }
                for (HistoryPrescriptionInfoVO.PrescriptionInstanceSkuVO sku : instance.getInstanceSkus()) {
                    skuMap.merge(sku.getSkuId(), sku, (a, b) -> {
                        a.setQuantity(NumberUtil.add(a.getQuantity(), b.getQuantity()));
                        return a;
                    });
                }
                instance.setInstanceSkus(Collections.emptyList());
            }
            // 只设置第一个西药处方的 sku 列表
            if (westernMedicineInstance != null) {
                westernMedicineInstance.setInstanceSkus(new ArrayList<>(skuMap.values()));
            }
        }
        // 临时方案，先过滤空的处方
        List<HistoryPrescriptionInfoVO> collect = historyPrescriptionInfos.stream()
                .filter(i -> CollUtil.isNotEmpty(i.getPrescriptionInstances())
                        && (CollUtil.isNotEmpty(i.getPrescriptionInstances().get(0).getInstanceSkus())) || ObjectUtil.equal(i.getPrescriptionInstances().get(0).getSourceType(), PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())).collect(Collectors.toList());

        // 获取患者信息
        setHistoryPrescriptionPatientInfo(collect);

        // 处理用法用量逻辑
        setUsageDosageForHistoryPrescription(collect,medicationDetailMap,allRecomIds);
        return collect;
    }

    private void processDiagnosis(HistoryPrescriptionInfoVO info, Map<Long, List<DrMedicationRecomDiagnosis>> diagnoseMap) {
        List<Long> recomIds = info.getPrescriptionInstances().stream()
                .map(HistoryPrescriptionInfoVO.PrescriptionInstanceVO::getRecommendId)
                .collect(Collectors.toList());

        Map<String, DrMedicationRecomDiagnosis> recomDiagnosisMap = new HashMap<>();
        recomIds.forEach(recomId -> {
            List<DrMedicationRecomDiagnosis> recomDiagnoses = diagnoseMap.getOrDefault(recomId, Collections.emptyList());
            recomDiagnoses.forEach(diagnosis -> recomDiagnosisMap.put(diagnosis.getDiagnosisId() + "_" + diagnosis.getDiagnosisType(), diagnosis));
        });

        List<DiagnosisVO> chineseDiagnosis = new ArrayList<>();
        List<DiagnosisVO> westernDiagnosis = new ArrayList<>();
        recomDiagnosisMap.values().forEach(diagnosis -> {
            DiagnosisVO vo = DiagnosisVO.builder()
                    .id(diagnosis.getDiagnosisId()).name(diagnosis.getName())
                    .remark(diagnosis.getRemark()).diagnosisType(diagnosis.getDiagnosisType()).build();
            if (ObjectUtil.equal(diagnosis.getDiagnosisType(), DiagnosisConstant.DIAGNOSIS)) {
                westernDiagnosis.add(vo);
            } else {
                chineseDiagnosis.add(vo);
            }
        });

        info.setChineseDiagnoses(chineseDiagnosis);
        info.setWesternDiagnoses(westernDiagnosis);
    }

    private void processMedications(HistoryPrescriptionInfoVO info, Map<Long, List<MedicationRecomDetail>> medicationDetailMap, Map<Long, List<SkuLabelInfoVO>> skuLabelInfoVOMap) {
        info.getPrescriptionInstances().forEach(instance -> {
            if (instance.getInstanceNum() <= 0) {
                instance.setInstanceNum(1);
            }

            List<HistoryPrescriptionInfoVO.PrescriptionInstanceSkuVO> instanceSkus = new ArrayList<>();
            if (ObjectUtil.equal(instance.getRecomType(), PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())) {
                List<DrHealthPrescriptionDetail> details = prescriptionDetailDao.findByPrescriptionId(instance.getRecommendId());
                details.forEach(detail -> instanceSkus.add(createSkuVO(detail.getSkuId(), detail.getSkuName(), NumberUtil.toBigDecimal(detail.getQuantity()))));
                return;
            }

            List<MedicationRecomDetail> medicationRecomDetails = medicationDetailMap.getOrDefault(instance.getRecommendId(), Collections.emptyList());
            if (CollUtil.isEmpty(medicationRecomDetails)) {
                return;
            }
            if (ObjectUtil.notEqual(instance.getSourceType(), PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
                medicationRecomDetails.forEach(recomDetail -> {
                    List<SkuLabelInfoVO> skuLabels = Optional.ofNullable(skuLabelInfoVOMap.get(recomDetail.getSkuId())).orElse(Collections.emptyList());
                    if (ObjectUtil.equals(instance.getRecomType(), PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue())) {
                        BigDecimal quantity = BigDecimal.valueOf(recomDetail.getQuantity()).divide(BigDecimal.valueOf(100)).setScale(3, RoundingMode.HALF_DOWN);
                        instanceSkus.add(createSkuVO(recomDetail.getSkuId(), recomDetail.getName(), quantity, skuLabels));
                    } else {
                        instanceSkus.add(createSkuVO(recomDetail.getSkuId(), recomDetail.getName(), NumberUtil.toBigDecimal(recomDetail.getQuantity()), skuLabels));
                    }
                });
            }
            instance.setInstanceSkus(instanceSkus);
        });
    }

    private HistoryPrescriptionInfoVO.PrescriptionInstanceSkuVO createSkuVO(Long skuId, String skuName, BigDecimal quantity) {
        return HistoryPrescriptionInfoVO.PrescriptionInstanceSkuVO.builder()
                .skuId(skuId).skuName(skuName).quantity(quantity).build();
    }

    private HistoryPrescriptionInfoVO.PrescriptionInstanceSkuVO createSkuVO(Long skuId, String skuName, BigDecimal quantity, List<SkuLabelInfoVO> skuLabelInfoVOList) {
        return HistoryPrescriptionInfoVO.PrescriptionInstanceSkuVO.builder()
                .skuId(skuId).skuName(skuName)
                .quantity(quantity)
                .skuLabelInfoVOList(BeanUtil.copyToList(skuLabelInfoVOList, com.drstrong.health.common.vo.prescription.SkuLabelInfoVO.class))
                .build();
    }


    public ImportHistoryPreInfoVO importHistoryPreInfoVO(HistoryPrescriptionInfoRequest request) {

        String parentInstanceSn = request.getParentInstanceSn();
        Long recommendId = request.getInstanceId();

        if (StrUtil.isEmpty(parentInstanceSn) && ObjectUtil.isNull(recommendId)) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "处方实例编号不能为空!");
        }

        ImportHistoryPreInfoVO vo = new ImportHistoryPreInfoVO();
        List<Long> instanceIds = new ArrayList<>();
        List<String> instanceSns = new ArrayList<>();

        //获取子实例id和编号
        if (ObjectUtil.isNotNull(recommendId)) {
            getPrescriptionInstanceRelationsByInstanceId(recommendId, instanceIds, instanceSns);
        } else {
            getPrescriptionInstanceRelationsByParentInstanceSn(parentInstanceSn, instanceIds, instanceSns);
        }

        if (CollUtil.isEmpty(instanceIds) || CollUtil.isEmpty(instanceSns)) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "处方实例不存在!");
        }
        //处方实例相关信息、药品信息
        List<PrescriptionInstanceRelation> instanceRelations = instanceRelationService.queryByInstanceSns(instanceSns);
        List<MedicationRecom> medicationRecomInfos = medicationRecomService.getBySerialNumbers(new HashSet<>(instanceSns));
        List<DrHealthPrescription> healthPrescriptionInfos = healthPrescriptionService.getBySerialNumbers(new HashSet<>(instanceSns));
        AssertUtils.notNull(medicationRecomInfos, "处方实例不存在");

        instanceIds = medicationRecomInfos.stream().map(MedicationRecom::getId).collect(Collectors.toList());
        //诊断信息
        setDiagnosisInfo(vo, instanceIds);

        //患者信息
        setHistoryPatientInfo(vo, medicationRecomInfos, healthPrescriptionInfos);

        Map<String, MedicationRecom> mrMap = medicationRecomInfos.stream().collect(Collectors.toMap(MedicationRecom::getSerialNumber, m -> m, (v1, v2) -> v1));
        List<MedicationRecomDetail> medicationDetail = recomDetailService.getMedicationDetailByPresIdAndType(instanceIds, PrescriptionConstant.PRES_ONLINE);
        Map<Long, List<MedicationRecomDetail>> detailMap = medicationDetail.stream().collect(Collectors.groupingBy(MedicationRecomDetail::getRecommendId));

        Map<Long, MedicationDefaultUsageVO> defaultUsageMap = getMedicinePackageSpecMap(medicationRecomInfos, detailMap);
        //协定方发货信息
        Set<String> protocolPrescriptionSns = instanceRelations.stream().filter(p -> ObjectUtil.equal(p.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())).map(PrescriptionInstanceRelation::getPrescriptionSn).collect(Collectors.toSet());
        Map<String, AgreementDeliveryInfoVO> agreementDeliveryInfoMap = getAgreementDeliveryInfoMap(protocolPrescriptionSns);
        Map<String, PrescriptionEntity> prescriptionEntityMap = prescriptionService.selectBySnList(protocolPrescriptionSns).stream().collect(toMap(PrescriptionEntity::getPrescriptionSn, Function.identity()));

        List<ImportHistoryPreInfoVO.SkuInfoVO> healthProducts = new ArrayList<>();
        List<ImportHistoryPreInfoVO.SkuInfoVO> westernMedicines = new ArrayList<>();
        List<ImportHistoryPreInfoVO.PrescriptionInfoVO> chinesePres = Lists.newArrayListWithCapacity(instanceRelations.size());
        List<ImportHistoryPreInfoVO.PrescriptionInfoVO> agreementPres = Lists.newArrayListWithCapacity(instanceRelations.size());
        List<ImportHistoryPreInfoVO.PrescriptionInfoVO> recommendPres = Lists.newArrayListWithCapacity(instanceRelations.size());

        for (PrescriptionInstanceRelation relation : instanceRelations) {
            if (ObjectUtil.equal(relation.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())) {
                setHealthProduct(healthProducts, request.getUcDoctorId(), relation.getInstanceId());
                continue;
            }

            MedicationRecom medicationRecom = mrMap.get(relation.getInstanceSn());
            Long instanceId = medicationRecom.getId();
            List<MedicationRecomDetail> recomDetails = detailMap.get(instanceId);
            Map<Long, MedicationRecomDetail> rdMap = recomDetails.stream().collect(Collectors.toMap(MedicationRecomDetail::getSkuId, m -> m, (v1, v2) -> v1));
            if (ObjectUtil.equal(medicationRecom.getRecomType(), PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue())) {
                Map<Long, ImportHistoryPreInfoVO.SkuInfoVO> skuInfoVOMap = new HashMap<>();
                Set<Long> skuIds = recomDetails.stream().map(MedicationRecomDetail::getSkuId).collect(Collectors.toSet());
                List<RecommendSkuInfo> recommendSkuInfoList = new ArrayList<>();
                for (Long skuId : skuIds) {
                    RecommendSkuInfo recommendSkuInfo = RecommendSkuInfo.builder().skuId(skuId).quantity(1).build();
                    recommendSkuInfoList.add(recommendSkuInfo);
                }
                List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(MedicineDetailReq.builder().agencyId(Long.valueOf(medicationRecom.getAgencyId()))
                        .enableCompatibleOld(Boolean.TRUE)
                        .allowQueryLabelInfo(Boolean.TRUE)
                        .recommendSkuInfoList(recommendSkuInfoList).build());
                Map<Long, MedicineDetailInfoVO> detailInfoMap = Stream.of(
                        medicineDetailInfoVOS.stream().collect(Collectors.toMap(MedicineDetailInfoVO::getSkuId, detail -> detail, (v1, v2) -> v1)),
                        medicineDetailInfoVOS.stream().collect(Collectors.toMap(MedicineDetailInfoVO::getOldSkuId, detail -> detail, (v1, v2) -> v1))
                ).flatMap(map -> map.entrySet().stream()).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (v1, v2) -> v1));

                //西药，判断是否推荐处方（阳光化收入结算存在一个处方有多个推荐处方的情况）
                List<String> recomPreSns = new ArrayList<>();
                List<PrescriptionInstanceMedicationPolicy> policys = medicationPolicyService.getPolicyByInstanceIdAndType(instanceId, 1);
                if (ObjectUtil.equal(relation.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue())) {
                    //老推荐处方
                    recomPreSns = Collections.singletonList(relation.getPrescriptionSn());
                }
                //推荐处方政策
                Map<String, List<PrescriptionInstanceMedicationPolicy>> recomPlicyMap = new HashMap<>();
                if (CollUtil.isNotEmpty(policys)) {
                    List<PrescriptionInstanceMedicationPolicy> medicationPolicies = policys.stream().filter(p -> ObjectUtil.equal(p.getBusinessType(), PrescriptionTypeEnum.RECOMMENDED_PRESCRIPTION.getValue())).collect(Collectors.toList());
                    if (CollUtil.isNotEmpty(medicationPolicies)) {
                        recomPreSns = medicationPolicies.stream().map(PrescriptionInstanceMedicationPolicy::getBusinessCode).collect(Collectors.toList());
                        recomPlicyMap = medicationPolicies.stream().collect(Collectors.groupingBy(PrescriptionInstanceMedicationPolicy::getBusinessCode));
                    }
                }
                if (CollUtil.isEmpty(policys)) {
                    log.info("导入处方药品政策信息不存在");
                    for (MedicationRecomDetail recomDetail : recomDetails) {
                        MedicineDetailInfoVO medicineDetailInfoVO = detailInfoMap.get(recomDetail.getSkuId());
                        ImportHistoryPreInfoVO.SkuInfoVO skuInfoVO = buildSkuInfoVO(recomDetail, medicineDetailInfoVO, null, defaultUsageMap);
                        westernMedicines.add(skuInfoVO);
                    }
                } else {
                    log.info("导入处方药品政策信息存在,policys:{}", JSONUtil.toJsonStr(policys));
                    //过滤单药品
                    List<PrescriptionInstanceMedicationPolicy> westernPolicy = policys.stream().filter(p -> ObjectUtil.equal(p.getBusinessType(), 6) || ObjectUtil.equal(p.getBusinessType(), 7)).collect(Collectors.toList());
                    if (CollUtil.isNotEmpty(westernPolicy)) {
                        log.info("导入推荐处方存在单药品政策信息:{}", JSONUtil.toJsonStr(westernPolicy));
                        for (PrescriptionInstanceMedicationPolicy medicationPolicy : westernPolicy) {
                            MedicationRecomDetail recomDetail = rdMap.get(medicationPolicy.getSkuId());
                            MedicineDetailInfoVO medicineDetailInfoVO = detailInfoMap.get(recomDetail.getSkuId());
                            ImportHistoryPreInfoVO.SkuInfoVO skuInfoVO = buildSkuInfoVO(recomDetail, medicineDetailInfoVO, medicationPolicy, defaultUsageMap);
                            skuInfoVOMap.put(recomDetail.getSkuId(), skuInfoVO);
                        }
                    }
                    if (CollUtil.isNotEmpty(recomPreSns)) {
                        log.info("导入推荐处方编号:{}", JSONUtil.toJsonStr(recomPreSns));
                        //查找推荐处方是否下架，如果下架，药品按照单药品结构返回
                        List<PrescriptionRecomEntity> prescriptionRecoms = prescriptionRecommendMapper.selectListByPrescriptionSns(recomPreSns);
                        log.info("查询推荐信息:{}", JSONUtil.toJsonStr(prescriptionRecoms));
                        for (PrescriptionRecomEntity pr : prescriptionRecoms) {
                            List<PrescriptionInstanceMedicationPolicy> medicationPolicies = recomPlicyMap.get(pr.getPrescriptionSn());
                            if (ObjectUtil.equal(pr.getDelFlag(), DelFlagEnum.YES.getValue()) || ObjectUtil.equal(pr.getInvalid(), PrescriptionRecomContant.INVALID_PRESCRIPTION) || ObjectUtil.equal(pr.getEffective(), PrescriptionEfficientStatusEnum.INVALID.getValue())) {
                                log.info("推荐处方已下架,prescriptionSn:{}", pr.getPrescriptionSn());
                                //下架或无效，药品按照单药品处理
                                if (CollUtil.isNotEmpty(medicationPolicies)) {
                                    log.info("药品存在政策快照记录,medicationPolicies:{}", JSONUtil.toJsonStr(medicationPolicies));
                                    //药品数量加上
                                    for (PrescriptionInstanceMedicationPolicy medicationPolicy : medicationPolicies) {
                                        ImportHistoryPreInfoVO.SkuInfoVO skuInfoVO = skuInfoVOMap.get(medicationPolicy.getSkuId());
                                        if (ObjectUtil.isNotNull(skuInfoVO)) {
                                            skuInfoVO.setQuantity(NumberUtil.add(skuInfoVO.getQuantity(), medicationPolicy.getSkuNum()));
//                                            skuInfoVO.setQuantity(NumberUtil.toBigDecimal(medicationPolicy.getSkuNum()));
                                        } else {
                                            MedicationRecomDetail recomDetail = rdMap.get(medicationPolicy.getSkuId());
                                            MedicineDetailInfoVO medicineDetailInfoVO = detailInfoMap.get(recomDetail.getSkuId());
                                            skuInfoVO = buildSkuInfoVO(recomDetail, medicineDetailInfoVO, medicationPolicy, defaultUsageMap);
                                            // 如果是下架或者是无效的推荐处方,按照单药品展示,应该要取 sku 的总个数,而不是份数,这里重新对数量设值
                                            skuInfoVO.setQuantity(NumberUtil.toBigDecimal(medicationPolicy.getSkuNum()));
                                        }
                                        skuInfoVOMap.put(skuInfoVO.getSkuId(), skuInfoVO);
                                    }
                                } else {
                                    log.info("药品不存在政策快照记录,prescriptionSn:{}", pr.getPrescriptionSn());
                                    for (MedicationRecomDetail recomDetail : recomDetails) {
                                        MedicineDetailInfoVO medicineDetailInfoVO = detailInfoMap.get(recomDetail.getSkuId());
                                        ImportHistoryPreInfoVO.SkuInfoVO skuInfoVO = buildSkuInfoVO(recomDetail, medicineDetailInfoVO, null, defaultUsageMap);
                                        skuInfoVOMap.put(recomDetail.getSkuId(), skuInfoVO);
                                    }
                                }
                            } else {
                                log.info("推荐处方未下架,prescriptionSn:{}", pr.getPrescriptionSn());
                                ImportHistoryPreInfoVO.PrescriptionInfoVO prescriptionInfoVO = ImportHistoryPreInfoVO.PrescriptionInfoVO
                                        .builder().prescriptionSn(pr.getPrescriptionSn())
                                        .num(CollUtil.isEmpty(medicationPolicies) ? relation.getInstanceNum() : medicationPolicies.stream().findFirst().get().getQuantity().intValue())
                                        .build();
                                List<ImportHistoryPreInfoVO.SkuInfoVO> skuInfos = new ArrayList<>();
                                if (CollUtil.isEmpty(medicationPolicies)) {
                                    log.info("药品不存在政策快照记录,取处方药品表记录,prescriptionSn:{}", pr.getPrescriptionSn());
                                    //按照真实世界研究结构返回
                                    for (MedicationRecomDetail recomDetail : recomDetails) {
                                        MedicineDetailInfoVO medicineDetailInfoVO = detailInfoMap.get(recomDetail.getSkuId());
                                        ImportHistoryPreInfoVO.SkuInfoVO skuInfoVO = buildSkuInfoVO(recomDetail, medicineDetailInfoVO, null, defaultUsageMap);
                                        skuInfos.add(skuInfoVO);
                                    }
                                } else {
                                    log.info("药品存在政策快照记录,取处方药品政策记录,prescriptionSn:{}", pr.getPrescriptionSn());
                                    for (PrescriptionInstanceMedicationPolicy medicationPolicy : medicationPolicies) {
                                        MedicationRecomDetail recomDetail = rdMap.get(medicationPolicy.getSkuId());
                                        MedicineDetailInfoVO medicineDetailInfoVO = detailInfoMap.get(recomDetail.getSkuId());
                                        ImportHistoryPreInfoVO.SkuInfoVO skuInfoVO = buildSkuInfoVO(recomDetail, medicineDetailInfoVO, medicationPolicy, defaultUsageMap);
                                        skuInfos.add(skuInfoVO);
                                    }
                                }
                                prescriptionInfoVO.setSkuInfos(skuInfos);
                                recommendPres.add(prescriptionInfoVO);
                            }
                        }
                    }
                }
                if (CollUtil.isNotEmpty(skuInfoVOMap.values())) {
                    westernMedicines.addAll(skuInfoVOMap.values());
                }
            } else {
                String usageDosage = medicationRecom.getUsageDosage();
                ImportHistoryPreInfoVO.PrescriptionInfoVO prescriptionInfoVO = ImportHistoryPreInfoVO.PrescriptionInfoVO.builder()
                        .prescriptionSn(relation.getPrescriptionSn()).prescriptionName(medicationRecom.getRecomName())
                        .num(medicationRecom.getPostsNum()).pharmacyRemark(medicationRecom.getPharmacyRemark())
                        .taboo(StrUtil.split(medicationRecom.getTaboo(), StrUtil.COMMA)).advice(medicationRecom.getAdvice())
                        .chineseUsage(JSONUtil.toBean(usageDosage, ImportHistoryPreInfoVO.ChineseUsageVO.class))
                        .recommendId(medicationRecom.getId()).serialNumber(medicationRecom.getSerialNumber())
                        .dosageType(medicationRecom.getDosageType()).dosageTypeStr(DosageTypeEnum.getNameByType(medicationRecom.getDosageType()))
                        .build();
                //中药，额外判断是否协定方
                if (ObjectUtil.equal(relation.getInstanceBusinessType(), PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
                    PrescriptionEntity prescriptionEntity = prescriptionEntityMap.get(relation.getPrescriptionSn());
                    if (Objects.nonNull(prescriptionEntity)) {
                        prescriptionInfoVO.getChineseUsage().setMedicationFrequencyRemark(prescriptionEntity.getUsageDosage().getMedicationFrequencyRemark());
                        prescriptionInfoVO.getChineseUsage().setUseQuantityUnitRemark(prescriptionEntity.getUsageDosage().getUseQuantityUnitRemark());
                        prescriptionInfoVO.getChineseUsage().setUsageMethodRemark(prescriptionEntity.getUsageDosage().getUsageMethodRemark());
                        prescriptionInfoVO.getChineseUsage().setUsageTimeRemark(prescriptionEntity.getUsageDosage().getUsageTimeRemark());
                    }
                    if (DosageTypeEnum.DISPENSING_GRANULES.getType().equals(medicationRecom.getDosageType())) {
                        prescriptionInfoVO.setIconInfo(aggreementDispensingGranulesIcon);
                    } else if (DosageTypeEnum.PILLS.getType().equals(medicationRecom.getDosageType())) {
                        prescriptionInfoVO.setIconInfo(aggreementPillsIcon);
                    } else if (DosageTypeEnum.PULVIS.getType().equals(medicationRecom.getDosageType())) {
                        prescriptionInfoVO.setIconInfo(aggreementPulvisIcon);
                    }
                    AgreementDeliveryInfoVO agreementDeliveryInfoVO = agreementDeliveryInfoMap.getOrDefault(relation.getPrescriptionSn(), new AgreementDeliveryInfoVO());
                    prescriptionInfoVO.setAgreementStartMakingQuantity(agreementDeliveryInfoVO.getAgreementStartMakingQuantity());
                    prescriptionInfoVO.setThisBatchOrderCountInfo(agreementDeliveryInfoVO.getThisBatchOrderCount());
                    agreementPres.add(prescriptionInfoVO);
                } else {
                    String summation = medicationRecom.getSummation();
                    prescriptionInfoVO.setSummation(JSONUtil.toBean(summation, SummationVO.class));
                    List<MedicineDetail> medicineDetailList = new ArrayList<>();
                    for (MedicationRecomDetail rd : recomDetails) {
                        MedicineDetail detail = new MedicineDetail();
                        Long skuId = rd.getSkuId();
                        detail.setId(skuId);
                        detail.setName(rd.getName());
                        detail.setDecoctionGram(BigDecimalUtil.F2Y(Long.valueOf(rd.getQuantity())));
                        detail.setGramPrice(BigDecimalUtil.F2Y(Long.valueOf(rd.getSalePrice())));
                        detail.setPrice(detail.getDecoctionGram().multiply(detail.getGramPrice()).setScale(2, BigDecimal.ROUND_HALF_UP));
                        medicineDetailList.add(detail);
                    }
                    prescriptionInfoVO.setMedicineDetails(BeanUtil.copyToList(medicineDetailList, MedicineDetailVO.class));
                    chinesePres.add(prescriptionInfoVO);
                }
            }
        }
        vo.setWesternMedicines(westernMedicines);
        vo.setHealthProducts(healthProducts);
        vo.setRecommendPres(recommendPres);
        vo.setAgreementPres(agreementPres);
        vo.setChineseMedicines(chinesePres);
        MedicationRecom mr = medicationRecomInfos.size() > 1 ? medicationRecomInfos.stream()
                .filter(m -> ObjectUtil.equal(m.getRecomType(), PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue()))
                .findFirst().orElse(medicationRecomInfos.get(0)) : CollUtil.isEmpty(medicationRecomInfos) ? new MedicationRecom() : medicationRecomInfos.get(0);
        vo.setTaboo(StrUtil.split(mr.getTaboo(), StrUtil.COMMA));
        vo.setAdvice(mr.getAdvice());
        vo.setSkuSourceList(getSkuSourceList(parentInstanceSn));
        return vo;
    }

    private void setHistoryPatientInfo(ImportHistoryPreInfoVO vo, List<MedicationRecom> medicationRecomInfos, List<DrHealthPrescription> healthPrescriptionInfos) {
        if (CollUtil.isEmpty(medicationRecomInfos) && CollUtil.isEmpty(healthPrescriptionInfos)) {
            return;
        }
        MedicationRecom medicationRecom = null;
        DrMedicationRecomInfo recomInfo = null;
        if (CollUtil.isNotEmpty(medicationRecomInfos)) {
            medicationRecom = medicationRecomInfos.stream().findFirst().orElse(new MedicationRecom());
            recomInfo = medicationRecomInfoDao.getRecomInfoByRecomId(medicationRecom.getId());
            if (ObjectUtil.isNull(recomInfo)) {
                log.error("处方实例信息为空,recom:{}", JSONUtil.toJsonStr(medicationRecom));
                return;
            }
        }

        DrHealthPrescription healthPrescription = new DrHealthPrescription();
        if (CollUtil.isNotEmpty(healthPrescriptionInfos)) {
            healthPrescription = healthPrescriptionInfos.stream().findFirst().orElse(new DrHealthPrescription());
        }

        vo.setPatientName(Objects.nonNull(recomInfo) ? recomInfo.getPatientName() : healthPrescription.getPatientName());
        vo.setPatientAge(Objects.nonNull(recomInfo) ? recomInfo.getPatientAge() : healthPrescription.getPatientAge());
        vo.setPatientAgeUnit(Objects.nonNull(recomInfo) ? recomInfo.getPatientAgeUnit() : healthPrescription.getPatientAgeUnit());
        vo.setPatientGender(Objects.nonNull(recomInfo) ? recomInfo.getPatientGender() : healthPrescription.getPatientGender());
        vo.setRemark(Objects.nonNull(medicationRecom) ? medicationRecom.getRemark() : StrUtil.EMPTY);
        vo.setMainComplaint(Objects.nonNull(medicationRecom) ? medicationRecom.getMainComplaint() : StrUtil.EMPTY);
    }

    private DiagnosisVO convertToDiagnosis(DrMedicationRecomDiagnosis s) {
        return DiagnosisVO.builder().id(s.getDiagnosisId())
                .name(s.getName()).remark(s.getRemark())
                .diagnosisType(s.getDiagnosisType()).build();
    }

    private void getPrescriptionInstanceRelationsByParentInstanceSn(String parentInstanceSn, List<Long> instanceIds, List<String> instanceSns) {
        PrescriptionInstanceRelation instanceRelation = instanceRelationService.queryByInstanceSn(parentInstanceSn);
        AssertUtils.notNull(instanceRelation, "处方实例不存在！");

        if (StrUtil.isEmpty(instanceRelation.getParentSn()) && instanceRelation.getInstanceId() > 0) {
            MedicationRecom medicationRecomInfo = medicationRecomService.getMedicationRecomInfo(instanceRelation.getInstanceId());
            if (ObjectUtil.isNull(medicationRecomInfo)) {
                log.error("处方实例不存在, parentInstanceSn: {}", parentInstanceSn);
            }
            instanceIds.add(medicationRecomInfo.getId());
            instanceSns.add(medicationRecomInfo.getSerialNumber());
        } else {
            String parentSn = StrUtil.isNotEmpty(instanceRelation.getParentSn()) ? instanceRelation.getParentSn() : instanceRelation.getInstanceSn();
            List<PrescriptionInstanceRelation> prescriptionInstanceRelations = instanceRelationService.listByParentSn(parentSn);
            instanceIds.addAll(prescriptionInstanceRelations.stream().map(PrescriptionInstanceRelation::getInstanceId).collect(Collectors.toList()));
            instanceSns.addAll(prescriptionInstanceRelations.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(Collectors.toList()));
        }
    }

    private void getPrescriptionInstanceRelationsByInstanceId(Long recommendId, List<Long> instanceIds, List<String> instanceSns) {

        LambdaQueryWrapper<PrescriptionInstanceRelation> queryWrapper = Wrappers.<PrescriptionInstanceRelation>lambdaQuery()
                .eq(PrescriptionInstanceRelation::getInstanceId, recommendId)
                .ne(PrescriptionInstanceRelation::getInstanceType, PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue())
                .eq(PrescriptionInstanceRelation::getDelFlag, DelFlagEnum.NO.getValue())
                .last("limit 1");
        PrescriptionInstanceRelation instanceRelation = instanceRelationService.getOne(queryWrapper);
        AssertUtils.notNull(instanceRelation, "处方实例不存在！");

        if (StrUtil.isEmpty(instanceRelation.getParentSn()) && instanceRelation.getInstanceId() > 0) {
            MedicationRecom medicationRecomInfo = medicationRecomService.getMedicationRecomInfo(instanceRelation.getInstanceId());
            if (ObjectUtil.isNull(medicationRecomInfo)) {
                log.error("处方实例不存在, instanceId: {}", recommendId);
            }
            instanceIds.add(medicationRecomInfo.getId());
            instanceSns.add(medicationRecomInfo.getSerialNumber());
        } else {
            String parentSn = StrUtil.isNotEmpty(instanceRelation.getParentSn()) ? instanceRelation.getParentSn() : instanceRelation.getInstanceSn();
            List<PrescriptionInstanceRelation> prescriptionInstanceRelations = instanceRelationService.listByParentSn(parentSn);
            instanceIds.addAll(prescriptionInstanceRelations.stream().map(PrescriptionInstanceRelation::getInstanceId).collect(Collectors.toList()));
            instanceSns.addAll(prescriptionInstanceRelations.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(Collectors.toList()));
        }
    }

    private void setDiagnosisInfo(ImportHistoryPreInfoVO vo, List<Long> instanceIds) {
        List<DrMedicationRecomDiagnosis> recomDiagnoses = recomDiagnosisService.listByPresIdsAndType(instanceIds, PrescriptionConstant.PRES_ONLINE);

        if (CollUtil.isNotEmpty(recomDiagnoses)) {
            recomDiagnoses = recomDiagnoses.stream()
                    .collect(Collectors.toMap(item -> Arrays.asList(item.getDiagnosisId(), item.getDiagnosisId()),
                            item -> item, (existing, replacement) -> existing)).values().stream().collect(Collectors.toList());
        }
        List<DiagnosisVO> westernDiagnoses = filterAndConvertDiagnoses(recomDiagnoses, DiagnosisConstant.DIAGNOSIS);
        List<DiagnosisVO> chineseDiagnoses = filterAndConvertDiagnoses(recomDiagnoses, DiagnosisConstant.CHINESE_DIAGNOSIS);

        vo.setChineseDiagnoses(chineseDiagnoses);
        vo.setWesternDiagnoses(westernDiagnoses);
    }

    private List<DiagnosisVO> filterAndConvertDiagnoses(List<DrMedicationRecomDiagnosis> recomDiagnoses, int diagnosisType) {
        return recomDiagnoses.stream()
                .filter(s -> ObjectUtil.equal(s.getDiagnosisType(), diagnosisType))
                .map(this::convertToDiagnosis)
                .collect(Collectors.toList());
    }

    private ImportHistoryPreInfoVO.UsageVO buildWesternMedicationUsage(MedicationRecomDetail mr) {
        return BeanUtil.copyProperties(mr, ImportHistoryPreInfoVO.UsageVO.class);
    }

    private ImportHistoryPreInfoVO.SkuInfoVO buildSkuInfoVO(MedicationRecomDetail recomDetail, MedicineDetailInfoVO medicineDetailInfoVO, PrescriptionInstanceMedicationPolicy medicationPolicy, Map<Long, MedicationDefaultUsageVO> defaultUsageMap) {
        ImportHistoryPreInfoVO.SkuInfoVO skuInfoVO = ImportHistoryPreInfoVO.SkuInfoVO.builder()
                .skuId(recomDetail.getSkuId()).skuName(recomDetail.getName())
                .packageCode(ObjectUtil.isNotNull(medicationPolicy) && ObjectUtil.equal(medicationPolicy.getBusinessType(), 6) ? medicationPolicy.getBusinessCode() : StrUtil.EMPTY)
                .skuCode(medicineDetailInfoVO.getSkuCode())
                .spec(medicineDetailInfoVO.getPackingSpec())
                .skuLabelInfoVOList(BeanUtil.copyToList(medicineDetailInfoVO.getSkuLabelInfoVOList(), com.drstrong.health.common.vo.prescription.SkuLabelInfoVO.class)).build();
        if (ObjectUtil.isNotNull(medicationPolicy) && ObjectUtil.equal(medicationPolicy.getBusinessType(), PrescriptionBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue())) {
            skuInfoVO.setQuantity(NumberUtil.div(medicationPolicy.getSkuNum(), medicationPolicy.getQuantity()));
        } else if (ObjectUtil.isNotNull(medicationPolicy) && (ObjectUtil.equal(medicationPolicy.getBusinessType(), MedicationPolicyBusinessTypeEnum.PACKAGE.getValue()) || ObjectUtil.equal(medicationPolicy.getBusinessType(), MedicationPolicyBusinessTypeEnum.SINGLE_DRUG.getValue()))) {
            skuInfoVO.setQuantity(NumberUtil.toBigDecimal(medicationPolicy.getSkuNum()));
        } else {
            skuInfoVO.setQuantity(NumberUtil.toBigDecimal(recomDetail.getQuantity()));
        }
        ImportHistoryPreInfoVO.UsageVO usageVO;
        if (ObjectUtil.isNotNull(medicationPolicy)) {
            usageVO = BeanUtil.toBean(medicationPolicy.getUsageDosageInfo(), ImportHistoryPreInfoVO.UsageVO.class);
            usageVO.setUsages(medicationPolicy.getUsageDosageInfo().getUsage());
        } else {
            usageVO = buildWesternMedicationUsage(recomDetail);
        }
        skuInfoVO.setSkuLabelInfoVOList(CollectionUtils.isNotEmpty(medicineDetailInfoVO.getSkuLabelInfoVOList()) ? BeanUtil.copyToList(medicineDetailInfoVO.getSkuLabelInfoVOList(), com.drstrong.health.common.vo.prescription.SkuLabelInfoVO.class) : Lists.newArrayList());
        skuInfoVO.setImageUrl(medicineDetailInfoVO.getImageUrl());
        skuInfoVO.setUsage(usageVO);
        skuInfoVO.setDefaultUsage(defaultUsageMap.get(skuInfoVO.getSkuId()));
        return skuInfoVO;
    }

    private void setHealthProduct(List<ImportHistoryPreInfoVO.SkuInfoVO> healthProducts, Long ucDoctorId, Long instanceId) {
        List<DrHealthPrescriptionDetail> prescriptionDetails = prescriptionDetailDao.findByPrescriptionId(instanceId);

        List<RecommendSkuInfo> recommendSkuInfoList = prescriptionDetails.stream()
                .map(prescriptionDetail -> RecommendSkuInfo.builder().skuId(prescriptionDetail.getSkuId())
                        .quantity(prescriptionDetail.getQuantity()).allowDiscount(Boolean.FALSE)
                        .build()).collect(Collectors.toList());
        MedicineDetailReq medicineDetailReq = MedicineDetailReq.builder()
                .agencyId(mallServicePlus.getDoctorAgencyId(ucDoctorId))
                .recommendSkuInfoList(recommendSkuInfoList)
                .enableCompatibleOld(Boolean.TRUE)
                .allowQueryLabelInfo(Boolean.TRUE)
                .build();

        List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(medicineDetailReq);

        Map<Long, MedicineDetailInfoVO> productDetailMap = Stream.of(
                medicineDetailInfoVOS.stream().collect(Collectors.toMap(MedicineDetailInfoVO::getSkuId, detail -> detail, (v1, v2) -> v1)),
                medicineDetailInfoVOS.stream().collect(Collectors.toMap(MedicineDetailInfoVO::getOldSkuId, detail -> detail, (v1, v2) -> v1))
        ).flatMap(map -> map.entrySet().stream()).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (v1, v2) -> v1));

        for (DrHealthPrescriptionDetail prescriptionDetail : prescriptionDetails) {
            ImportHistoryPreInfoVO.SkuInfoVO skuInfoVO = ImportHistoryPreInfoVO.SkuInfoVO.builder()
                    .skuName(prescriptionDetail.getSkuName()).skuId(prescriptionDetail.getSkuId())
                    .skuCode(productDetailMap.getOrDefault(prescriptionDetail.getSkuId(), new MedicineDetailInfoVO()).getSkuCode())
                    .quantity(NumberUtil.toBigDecimal(prescriptionDetail.getQuantity()))
                    .storeId(prescriptionDetail.getStoreId())
                    .skuLabelInfoVOList(CollectionUtils.isNotEmpty(productDetailMap.getOrDefault(prescriptionDetail.getSkuId(), new MedicineDetailInfoVO()).getSkuLabelInfoVOList()) ? BeanUtil.copyToList(productDetailMap.getOrDefault(prescriptionDetail.getSkuId(), new MedicineDetailInfoVO()).getSkuLabelInfoVOList(), com.drstrong.health.common.vo.prescription.SkuLabelInfoVO.class) : Lists.newArrayList())
                    .imageUrl(productDetailMap.getOrDefault(prescriptionDetail.getSkuId(), new MedicineDetailInfoVO()).getImageUrl())
                    .packageCode(prescriptionDetail.getActivityCode()).build();
            healthProducts.add(skuInfoVO);
        }
    }

    private Map<String, AgreementDeliveryInfoVO> getAgreementDeliveryInfoMap(Set<String> prescriptionSns) {
        if (CollUtil.isEmpty(prescriptionSns)) {
            return MapUtil.empty();
        }
        return prescriptionService.getAgreementDeliveryInfo(prescriptionSns);
    }


    private Map<Long, MedicationDefaultUsageVO> getMedicinePackageSpecMap(List<MedicationRecom> medicationRecomInfos, Map<Long, List<MedicationRecomDetail>> detailMap) {
        if (CollUtil.isEmpty(medicationRecomInfos) || MapUtil.isEmpty(detailMap)) {
            return MapUtil.empty();
        }

        List<MedicationRecomDetail> recomDetails = medicationRecomInfos.stream()
                .filter(info -> ObjectUtil.equal(info.getRecomType(), PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue()))
                .flatMap(info -> detailMap.getOrDefault(info.getId(), Collections.emptyList()).stream())
                .collect(Collectors.toList());

        if (CollUtil.isEmpty(recomDetails)) {
            return MapUtil.empty();
        }
        Map<Long, MedicationRecom> recomMap = medicationRecomInfos.stream().collect(toMap(MedicationRecom::getId, Function.identity()));
        List<QueryAgencySkuRequest> queryAgencySkuRequestList = recomDetails.stream()
                .map(detail -> {
                    QueryAgencySkuRequest request = new QueryAgencySkuRequest();
                    request.setSkuId(detail.getSkuId());
                    request.setRecommendType(PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue());
                    request.setAgencyId(Optional.ofNullable(recomMap.getOrDefault(detail.getRecommendId(), new MedicationRecom()).getAgencyId().longValue()).orElse(Long.valueOf(AgencyContant.TONGLU_AGENCY)));
                    return request;
                }).collect(Collectors.toList());
        List<SkuBaseDetailInfoResponse> skuBaseDetailInfoResponses = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(queryAgencySkuRequestList);
        if (CollUtil.isEmpty(skuBaseDetailInfoResponses)) {
            return MapUtil.empty();
        }

        Map<Long, Long> skuIdMap = skuBaseDetailInfoResponses.stream()
                .collect(Collectors.toMap(SkuBaseDetailInfoResponse::getSkuId, SkuBaseDetailInfoResponse::getOldSkuId, (v1, v2) -> v1));

        List<MedicationDefaultUsageBO> medicineDefaultUsage = mallServicePlus.getMedicineDefaultUsage(skuIdMap.keySet());
        if (CollUtil.isEmpty(medicineDefaultUsage)) {
            return MapUtil.empty();
        }

        Map<Long, MedicationDefaultUsageVO> result = new HashMap<>();
        for (MedicationDefaultUsageBO usageBO : medicineDefaultUsage) {
            MedicationDefaultUsageVO vo = BeanUtil.copyProperties(usageBO, MedicationDefaultUsageVO.class);
            vo.setMedicationCycle(Objects.equals(usageBO.getMedicationCycle(), 0) ? usageDefaultMedicationCycle : usageBO.getMedicationCycle());
            // 根据DosageCycleUnit的值进行判断和设置
            switch (usageBO.getDosageCycleUnit()) {
                case "需要时":
                case "必要时":
                    vo.setDosageStr(usageBO.getDosageCycleUnit());
                    break;
                case "隔日":
                    vo.setDosageCycle(1d);
                    break;
                default:
                    break;
            }
            result.putIfAbsent(usageBO.getSkuId(), vo);
            Long oldSkuId = skuIdMap.get(usageBO.getSkuId());
            if (oldSkuId != null) {
                result.putIfAbsent(oldSkuId, vo);
            }
        }
        return result;
    }

    private List<ImportHistoryPreInfoVO.SkuSource> getSkuSourceList1(String parentInstanceSn) {
        List<ImportHistoryPreInfoVO.SkuSource> skuSourceList = new ArrayList<>();
        try {
            // 查询事件记录并处理空指针
            BusinessEventRecordResponse eventRecordResponse = eventTraceService.queryLastPrescriptionAction(parentInstanceSn);
            String eventContent = eventRecordResponse.getEventContent();
            PrescriptionActionEventContent actionEventContent = JSONUtil.toBean(eventContent, PrescriptionActionEventContent.class);
            PrescriptionActionEventContent.ExtraInfo extraInfo = actionEventContent.getExtraInfo();
            List<PrescriptionActionEventContent.CombinationPre> combinationPres = extraInfo.getCombinationPres();
            List<PrescriptionActionEventContent.SkuInfo> skuInfos = extraInfo.getSkuInfos();
            Map<String, PrescriptionActionEventContent.SkuInfo> skuInfoMap = skuInfos.stream().collect(Collectors.toMap(PrescriptionActionEventContent.SkuInfo::getSkuCode, s -> s, (k1, k2) -> k1));
            if (CollUtil.isEmpty(combinationPres)) {
                for (PrescriptionActionEventContent.SkuInfo skuInfo : skuInfos) {
                    ImportHistoryPreInfoVO.SkuSource skuSource = new ImportHistoryPreInfoVO.SkuSource();
                    skuSource.setSkuId(skuInfo.getSkuId());
                    skuSource.setSkuCode(skuInfo.getSkuCode());
                    skuSource.setSkuName(skuInfo.getSkuName());
                    skuSource.setSkuNum(skuInfo.getSkuNum());
                    skuSource.setProductType(skuInfo.getProductType());
                    skuSource.setSourceType(EventRecordSkuSourceTypeEnum.MANUALLY_ADD.getCode());
                    skuSource.setSourceCode(skuInfo.getSkuCode());
                    skuSourceList.add(skuSource);
                }
            } else {
                for (PrescriptionActionEventContent.CombinationPre combinationPre : combinationPres) {
                    List<PrescriptionActionEventContent.SkuInfo> combinationPreSkus = combinationPre.getRecommendSkuInfos();
                    for (PrescriptionActionEventContent.SkuInfo preSkus : combinationPreSkus) {
                        PrescriptionActionEventContent.SkuInfo skuInfo = skuInfoMap.get(preSkus.getSkuCode());
                        ImportHistoryPreInfoVO.SkuSource skuSource = new ImportHistoryPreInfoVO.SkuSource();
                        skuSource.setSkuId(preSkus.getSkuId());
                        skuSource.setSkuCode(preSkus.getSkuCode());
                        skuSource.setSkuName(preSkus.getSkuName());
                        skuSource.setSkuNum(preSkus.getSkuNum());
                        skuSource.setProductType(preSkus.getProductType());
                        skuSource.setSourceType(combinationPre.getCode().startsWith(ProductTypeEnum.NEW_COMBINATION_PRESCRIPTION.getMark()) ? EventRecordSkuSourceTypeEnum.COMBINATION_PRESCRIPTION.getCode() : EventRecordSkuSourceTypeEnum.RECOMMEND_PRESCRIPTION.getCode());
                        skuSource.setSourceCode(combinationPre.getCode());
                        skuSourceList.add(skuSource);
                        if (ObjectUtil.isNotNull(skuInfo)) {
                            BigDecimal skuNum = skuInfo.getSkuNum();
                            BigDecimal sub = NumberUtil.sub(skuNum, preSkus.getSkuNum());
                            if (NumberUtil.isLessOrEqual(sub, BigDecimal.ZERO)) {
                                skuInfoMap.remove(skuInfo.getSkuCode());
                            } else {
                                skuInfo.setSkuNum(skuNum);
                                skuInfoMap.put(skuInfo.getSkuCode(), skuInfo);
                            }
                        }
                    }
                }
            }
            if (MapUtil.isNotEmpty(skuInfoMap)) {
                skuInfoMap.forEach((k, v) -> {
                    ImportHistoryPreInfoVO.SkuSource skuSource = new ImportHistoryPreInfoVO.SkuSource();
                    skuSource.setSkuId(v.getSkuId());
                    skuSource.setSkuCode(v.getSkuCode());
                    skuSource.setSkuName(v.getSkuName());
                    skuSource.setSkuNum(v.getSkuNum());
                    skuSource.setProductType(v.getProductType());
                    skuSource.setSourceType(EventRecordSkuSourceTypeEnum.MANUALLY_ADD.getCode());
                    skuSource.setSourceCode(v.getSkuCode());
                    skuSourceList.add(skuSource);
                });
            }
        } catch (Exception e) {
            log.error("导入历史处方查询sku来源异常", e);
        }
        return skuSourceList;
    }

    private List<ImportHistoryPreInfoVO.SkuSource> getSkuSourceList(String parentInstanceSn) {
        List<ImportHistoryPreInfoVO.SkuSource> skuSourceList = new ArrayList<>();
        try {
            // 查询事件记录并处理空指针
            BusinessEventRecordResponse eventRecordResponse = eventTraceService.queryLastPrescriptionAction(parentInstanceSn);
            if (ObjectUtil.isNull(eventRecordResponse)) {
                log.error("查询事件记录为空, parentInstanceSn: {}", parentInstanceSn);
                return skuSourceList;
            }

            String eventContent = eventRecordResponse.getEventContent();
            if (StrUtil.isEmpty(eventContent)) {
                log.error("事件内容为空, parentInstanceSn: {}", parentInstanceSn);
                return skuSourceList;
            }

            PrescriptionActionEventContent actionEventContent = JSONUtil.toBean(eventContent, PrescriptionActionEventContent.class);
            if (ObjectUtil.isNull(actionEventContent) || ObjectUtil.isNull(actionEventContent.getExtraInfo())) {
                log.error("解析事件内容为空或ExtraInfo为空, parentInstanceSn: {}", parentInstanceSn);
                return skuSourceList;
            }

            PrescriptionActionEventContent.ExtraInfo extraInfo = actionEventContent.getExtraInfo();
            List<PrescriptionActionEventContent.CombinationPre> combinationPres = extraInfo.getCombinationPres();
            List<PrescriptionActionEventContent.SkuInfo> skuInfos = extraInfo.getSkuInfos();
            List<PrescriptionActionEventContent.SkuInfo> lastSkuSourceList = extraInfo.getSkuSourceList();

            boolean virtualCombinationFlag = false;
            if (CollectionUtil.isNotEmpty(lastSkuSourceList)) {
                virtualCombinationFlag = lastSkuSourceList.stream().anyMatch(s -> ObjectUtil.equals(EventRecordSkuSourceTypeEnum.VIRTUAL_COMBINATION_PRESCRIPTION.getCode(), s.getSourceType()));
            }

            if (virtualCombinationFlag) {
                // 虚拟推荐方逻辑（使用上一次来源）需要判断一下是否关联推荐方已下架/失效，需要转换来源
                List<String> combinationSnList = lastSkuSourceList.stream().filter(s -> ObjectUtil.equals(EventRecordSkuSourceTypeEnum.COMBINATION_PRESCRIPTION.getCode(), s.getSourceType())).map(PrescriptionActionEventContent.SkuInfo::getSourceCode).distinct().collect(Collectors.toList());
                List<String> virtualCombinationSnList = lastSkuSourceList.stream().filter(s -> ObjectUtil.equals(EventRecordSkuSourceTypeEnum.VIRTUAL_COMBINATION_PRESCRIPTION.getCode(), s.getSourceType())).map(PrescriptionActionEventContent.SkuInfo::getSourceCode).distinct().collect(Collectors.toList());
                Map<String, CombinationPrescriptionVirtualEntity> virtualEntityMap = combinationPrescriptionVirtualService.queryVirtualCombinationMapBySnList(virtualCombinationSnList);
                if (MapUtil.isNotEmpty(virtualEntityMap)) {
                    List<String> associationCombinationSnList = virtualEntityMap.values().stream().map(CombinationPrescriptionVirtualEntity::getCombinationSn).distinct().collect(Collectors.toList());
                    combinationSnList.addAll(associationCombinationSnList);
                }
                // 查询所有关联组合处方的药品信息
                Map<String, List<CombinationMedicationVO>> combinationMedicationMap = MapUtil.emptyIfNull(combinationPrescriptionService.getCombinationMedicationMap(combinationSnList));

                // 创建失效推荐方集合
                Set<String> invalidCombinationSnSet = new HashSet<>();

                // 检查每个处方号是否有效
                combinationSnList.forEach(combinationSn -> {
                    List<CombinationMedicationVO> medicationList = combinationMedicationMap.get(combinationSn);
                    if (CollectionUtil.isEmpty(medicationList)) {
                        invalidCombinationSnSet.add(combinationSn);
                    }
                });

                List<PrescriptionActionEventContent.SkuInfo> filteredSkuList = new ArrayList<>();

                // 处理失效处方：将关联的药品来源类型改为1，并且筛选出对应记录
                lastSkuSourceList.forEach(sku -> {
                    Integer sourceType = sku.getSourceType();
                    String sourceCode = sku.getSourceCode();
                    String sourceVirtualCode = sku.getSourceVirtualCode();
                    boolean shouldRemove = false;

                    if (EventRecordSkuSourceTypeEnum.COMBINATION_PRESCRIPTION.getCode().equals(sourceType)) {
                        // 检查是否满足剔除条件
                        if (StrUtil.isNotEmpty(sourceVirtualCode)) {
                            CombinationPrescriptionVirtualEntity virtualEntity = virtualEntityMap.get(sourceVirtualCode);
                            if (virtualEntity != null && ObjectUtil.equals(sourceCode, virtualEntity.getCombinationSn())) {
                                shouldRemove = true;
                            }
                        }
                        // 不满足剔除条件且失效，则转换来源
                        if (!shouldRemove && invalidCombinationSnSet.contains(sourceCode)) {
                            sku.setSourceType(EventRecordSkuSourceTypeEnum.MANUALLY_ADD.getCode());
                            filteredSkuList.add(sku);
                        } else if (!shouldRemove) {
                            filteredSkuList.add(sku);
                        }
                    } else if (EventRecordSkuSourceTypeEnum.VIRTUAL_COMBINATION_PRESCRIPTION.getCode().equals(sourceType)) {
                        // 虚拟处方需要检查其关联的真实处方
                        CombinationPrescriptionVirtualEntity virtualEntity = virtualEntityMap.get(sourceCode);
                        if (ObjectUtil.isNull(virtualEntity) || invalidCombinationSnSet.contains(virtualEntity.getCombinationSn())) {
                            sku.setSourceType(EventRecordSkuSourceTypeEnum.MANUALLY_ADD.getCode());
                        }
                        filteredSkuList.add(sku);
                    } else if (EventRecordSkuSourceTypeEnum.RECOMMEND_PRESCRIPTION.getCode().equals(sourceType)) {
                        // 过滤虚拟推荐方包含的推荐处方的药
                        if (StrUtil.isNotEmpty(sourceVirtualCode)) {
                            // 直接返回，不加入对应的source来源中
                            return;
                        }
                        filteredSkuList.add(sku);
                    } else {
                        filteredSkuList.add(sku);
                    }
                });
                skuSourceList.addAll(generateSkuSources(filteredSkuList));
            } else {
                // 使用Map将skuInfos按skuCode存储
                Map<String, PrescriptionActionEventContent.SkuInfo> skuInfoMap = Optional.ofNullable(skuInfos)
                        .orElse(Collections.emptyList())
                        .stream()
                        .collect(Collectors.toMap(PrescriptionActionEventContent.SkuInfo::getSkuCode, s -> s, (k1, k2) -> k1));

                // 处理组合预药信息
                if (CollUtil.isEmpty(combinationPres)) {
                    skuSourceList.addAll(generateSkuSources(skuInfos, EventRecordSkuSourceTypeEnum.MANUALLY_ADD));
                    skuInfoMap.clear();
                } else {
                    for (PrescriptionActionEventContent.CombinationPre combinationPre : combinationPres) {
                        List<PrescriptionActionEventContent.SkuInfo> combinationPreSkus = combinationPre.getRecommendSkuInfos();
                        List<List<PrescriptionActionEventContent.SkuInfo>> incompleteSkuInfos = combinationPre.getIncompleteSkuInfos();
                        if (CollUtil.isNotEmpty(combinationPreSkus)) {
                            skuSourceList.addAll(generateSkuSourcesFromCombination(combinationPre, skuInfoMap));
                        }
                        if (CollUtil.isNotEmpty(incompleteSkuInfos)) {
                            skuSourceList.addAll(generateSkuSourcesFromIncompleteSkuInfos(combinationPre, skuInfoMap));
                        }
                    }
                }
                // 添加剩余的sku信息
                if (MapUtil.isNotEmpty(skuInfoMap)) {
                    skuSourceList.addAll(generateSkuSources(new ArrayList<>(skuInfoMap.values()), EventRecordSkuSourceTypeEnum.MANUALLY_ADD));
                }
            }
        } catch (Exception e) {
            log.error("导入历史处方查询sku来源异常", e);
        }
        return skuSourceList;
    }

    private List<ImportHistoryPreInfoVO.SkuSource> generateSkuSources(List<PrescriptionActionEventContent.SkuInfo> skuInfos) {
        return Optional.ofNullable(skuInfos)
                .orElse(Collections.emptyList())
                .stream()
                .map(skuInfo -> createSkuSource(skuInfo, skuInfo.getSourceType()))
                .collect(Collectors.toList());
    }

    private List<ImportHistoryPreInfoVO.SkuSource> generateSkuSources(List<PrescriptionActionEventContent.SkuInfo> skuInfos, EventRecordSkuSourceTypeEnum sourceType) {
        return Optional.ofNullable(skuInfos)
                .orElse(Collections.emptyList())
                .stream()
                .map(skuInfo -> createSkuSource(skuInfo, sourceType.getCode()))
                .collect(Collectors.toList());
    }

    private List<ImportHistoryPreInfoVO.SkuSource> generateSkuSourcesFromCombination(PrescriptionActionEventContent.CombinationPre combinationPre,
                                                                                     Map<String, PrescriptionActionEventContent.SkuInfo> skuInfoMap) {

        String code = combinationPre.getCode();
        //如果是推荐处方，去判断是否看推荐处方下架状态
        if (StrUtil.isEmpty(code)) {
            return Lists.newArrayList();
        }
        Boolean isManuallyAdd = Boolean.FALSE;
        List<ImportHistoryPreInfoVO.SkuSource> skuSourceList = new ArrayList<>();
        if (code.startsWith(ProductTypeEnum.PRESCRIPTION_RECOMMEND.getMark()) && BooleanUtil.isFalse(eventRecordProperties.getRecommendPrescriptionEventRecord())) {
            //校验状态
            PrescriptionRecommendedDetailVO detailVO = prescriptionRecommendService.queryRecommendPrescriptionDetailBySn(code);
            if (ObjectUtil.isNull(detailVO) || ObjectUtil.equals(detailVO.getDelFlag(), DelFlagEnum.YES.getValue()) || ObjectUtil.equals(detailVO.getInvalid(), PrescriptionRecomContant.INVALID_PRESCRIPTION)) {
                //全部改为自主添加
                isManuallyAdd = Boolean.TRUE;
            }
        }

        Integer sourceType = code.startsWith(ProductTypeEnum.NEW_COMBINATION_PRESCRIPTION.getMark())
                ? EventRecordSkuSourceTypeEnum.COMBINATION_PRESCRIPTION.getCode()
                : EventRecordSkuSourceTypeEnum.RECOMMEND_PRESCRIPTION.getCode();
        if (isManuallyAdd) {
            //下架的推荐处方药品全部改为手动添加
            sourceType = EventRecordSkuSourceTypeEnum.MANUALLY_ADD.getCode();
        }
        List<PrescriptionActionEventContent.SkuInfo> combinationPreSkus = combinationPre.getRecommendSkuInfos();
        Map<String, CombinationMedicationVO> medicationVOMap = getCombinationMedicationMap(code);
        for (PrescriptionActionEventContent.SkuInfo preSkus : combinationPreSkus) {
            preSkus.setSourceCode(code);
            PrescriptionActionEventContent.SkuInfo skuInfo = skuInfoMap.get(preSkus.getSkuCode());
            if (code.startsWith(ProductTypeEnum.NEW_COMBINATION_PRESCRIPTION.getMark()) && ObjectUtil.isNull(medicationVOMap.get(preSkus.getSkuCode()))) {
                sourceType = EventRecordSkuSourceTypeEnum.MANUALLY_ADD.getCode();
            }
            skuSourceList.add(createSkuSource(preSkus, sourceType));
            if (skuInfo != null) {
                BigDecimal skuNum = skuInfo.getSkuNum();
                BigDecimal surplusNum = NumberUtil.sub(skuNum, preSkus.getSkuNum());
                if (NumberUtil.isLessOrEqual(surplusNum, BigDecimal.ZERO)) {
                    skuInfoMap.remove(skuInfo.getSkuCode());
                } else {
                    skuInfo.setSkuNum(surplusNum);
                    skuInfoMap.put(skuInfo.getSkuCode(), skuInfo);
                }
            }
        }
        return skuSourceList;
    }

    private List<ImportHistoryPreInfoVO.SkuSource> generateSkuSourcesFromIncompleteSkuInfos(PrescriptionActionEventContent.CombinationPre combinationPre,
                                                                                            Map<String, PrescriptionActionEventContent.SkuInfo> skuInfoMap) {

        String code = combinationPre.getCode();
        List<List<PrescriptionActionEventContent.SkuInfo>> incompleteSkuInfos = combinationPre.getIncompleteSkuInfos();
        List<ImportHistoryPreInfoVO.SkuSource> skuSourceList = new ArrayList<>();
        Integer sourceType = code.startsWith(ProductTypeEnum.NEW_COMBINATION_PRESCRIPTION.getMark())
                ? EventRecordSkuSourceTypeEnum.COMBINATION_PRESCRIPTION.getCode()
                : EventRecordSkuSourceTypeEnum.RECOMMEND_PRESCRIPTION.getCode();

        Map<String, CombinationMedicationVO> combinationMedicationMap = getCombinationMedicationMap(code);

        for (List<PrescriptionActionEventContent.SkuInfo> incompleteSkuInfo : incompleteSkuInfos) {
            for (PrescriptionActionEventContent.SkuInfo skuInfo : incompleteSkuInfo) {
                if (code.startsWith(ProductTypeEnum.NEW_COMBINATION_PRESCRIPTION.getMark()) && ObjectUtil.isNull(combinationMedicationMap.get(skuInfo.getSkuCode()))) {
                    sourceType = EventRecordSkuSourceTypeEnum.MANUALLY_ADD.getCode();
                }
                skuInfo.setSourceCode(code);
                PrescriptionActionEventContent.SkuInfo sku = skuInfoMap.get(skuInfo.getSkuCode());
                skuSourceList.add(createSkuSource(skuInfo, sourceType));
                if (sku != null) {
                    BigDecimal skuNum = skuInfo.getSkuNum();
                    BigDecimal surplusNum = NumberUtil.sub(skuNum, skuInfo.getSkuNum());
                    if (NumberUtil.isLessOrEqual(surplusNum, BigDecimal.ZERO)) {
                        skuInfoMap.remove(skuInfo.getSkuCode());
                    } else {
                        skuInfo.setSkuNum(surplusNum);
                        skuInfoMap.put(skuInfo.getSkuCode(), skuInfo);
                    }
                }
            }
        }
        return skuSourceList;
    }

    private ImportHistoryPreInfoVO.SkuSource createSkuSource(PrescriptionActionEventContent.SkuInfo skuInfo, Integer sourceType) {
        ImportHistoryPreInfoVO.SkuSource skuSource = new ImportHistoryPreInfoVO.SkuSource();
        skuSource.setSkuId(skuInfo.getSkuId());
        skuSource.setSkuCode(skuInfo.getSkuCode());
        skuSource.setSkuName(skuInfo.getSkuName());
        skuSource.setSkuNum(skuInfo.getSkuNum());
        skuSource.setProductType(skuInfo.getProductType());
        skuSource.setSourceType(sourceType);
        skuSource.setSourceCode(StrUtil.isNotEmpty(skuInfo.getSourceCode()) ? skuInfo.getSourceCode() : skuInfo.getSkuCode());
        if (StrUtil.isNotEmpty(skuInfo.getBusinessCode())) {
            skuSource.setBusinessCode(skuInfo.getBusinessCode());
        }
        return skuSource;
    }


    private Map<String, CombinationMedicationVO> getCombinationMedicationMap(String code) {
        CombinationPrescriptionDetailVO prescriptionDetailVO = combinationPrescriptionService.queryCombinationPrescriptionDetail(code);
        List<CombinationMedicationVO> medicationList = Optional.ofNullable(prescriptionDetailVO)
                .map(CombinationPrescriptionDetailVO::getCombinationMedicationList)
                .orElse(Collections.emptyList());
        return medicationList.stream()
                .collect(Collectors.toMap(CombinationMedicationVO::getMedicationCode, m -> m, (v1, v2) -> v1));
    }

    private void setHistoryPrescriptionPatientInfo(List<HistoryPrescriptionInfoVO> collect) {
        try {
            if (CollUtil.isEmpty(collect)) {
                return;
            }

            // 1. 提取所有 recommendId 并去重
            Set<Long> allRecomIds = collect.stream()
                    .flatMap(info -> {
                        List<HistoryPrescriptionInfoVO.PrescriptionInstanceVO> instances = info.getPrescriptionInstances();
                        return CollectionUtils.isEmpty(instances) ? Stream.empty() : instances.stream();
                    })
                    .map(HistoryPrescriptionInfoVO.PrescriptionInstanceVO::getRecommendId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());

            if (CollectionUtils.isEmpty(allRecomIds)) {
                return;
            }

            // 2. 查询 recommendId 对应的 DrMedicationRecomInfo 映射
            Map<Long, DrMedicationRecomInfo> recomInfoMap = medicationRecomInfoDao.getRecomInfoMap(allRecomIds);
            if (recomInfoMap.isEmpty()) {
                return;
            }

            // 3. 遍历每条记录，为每个 HistoryPrescriptionInfoVO 填充一次患者信息
            for (HistoryPrescriptionInfoVO historyVO : collect) {
                List<HistoryPrescriptionInfoVO.PrescriptionInstanceVO> instances = historyVO.getPrescriptionInstances();
                if (CollectionUtils.isEmpty(instances)) {
                    continue;
                }

                // 找第一个非 null 的 recommendId 对应的 recomInfo，用来填充患者信息
                for (HistoryPrescriptionInfoVO.PrescriptionInstanceVO instanceVO : instances) {
                    Long recommendId = instanceVO.getRecommendId();
                    if (recommendId == null) {
                        continue;
                    }

                    DrMedicationRecomInfo recomInfo = recomInfoMap.get(recommendId);
                    if (recomInfo == null) {
                        continue;
                    }

                    // 填充外层患者信息，只填充一次后跳出循环
                    if (StrUtil.isNotBlank(recomInfo.getPatientName())) {
                        historyVO.setPatientName(recomInfo.getPatientName());
                    }
                    if (recomInfo.getPatientAge() != null) {
                        historyVO.setPatientAge(recomInfo.getPatientAge());
                    }
                    if (StrUtil.isNotBlank(recomInfo.getPatientAgeUnit())) {
                        historyVO.setPatientAgeUnit(recomInfo.getPatientAgeUnit());
                    }
                    if (recomInfo.getPatientGender() != null) {
                        historyVO.setPatientGender(recomInfo.getPatientGender());
                    }
                    // 找到一个后即可，不再继续
                    break;
                }
            }
        } catch (Exception e) {
            log.error("拼接患者信息失败", e);
        }
    }


    private void setUsageDosageForHistoryPrescription(List<HistoryPrescriptionInfoVO> collect, Map<Long, List<MedicationRecomDetail>> medicationDetailMap, List<Long> allRecomIds) {
        try {
            if (CollectionUtils.isEmpty(collect)) {
                return;
            }
            //中药处方
            List<MedicationRecom> chineseMedList = new ArrayList<>();
            if (CollectionUtils.isNotEmpty(allRecomIds)) {
                chineseMedList.addAll(medicationRecomService.getOnlinePresInfoByTypeAndIdList(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue(), allRecomIds));
            }
            Map<Long, MedicationRecom> chineseMedMap = CollectionUtils.isEmpty(chineseMedList)
                    ? Collections.emptyMap()
                    : chineseMedList.stream()
                    .filter(item -> item.getId() != null)
                    .collect(Collectors.toMap(
                            MedicationRecom::getId,
                            Function.identity(),
                            (a, b) -> a
                    ));

            for (HistoryPrescriptionInfoVO prescriptionInfoVO : collect) {
                List<HistoryPrescriptionInfoVO.PrescriptionInstanceVO> prescriptionInstances = prescriptionInfoVO.getPrescriptionInstances();
                if (CollectionUtils.isEmpty(prescriptionInstances)) {
                    continue;
                }
                for (HistoryPrescriptionInfoVO.PrescriptionInstanceVO instanceVO : prescriptionInstances) {
                    //中药处方，通过dr_medication_recom.usage_dosage
                    if (Objects.equals(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue(), instanceVO.getRecomType())) {
                        setChineseMedicineUsageDosage(prescriptionInfoVO, instanceVO, chineseMedMap);
                    }
                    //西药处方，通过dr_medication_recom_detail
                    if (Objects.equals(PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue(), instanceVO.getRecomType())) {
                        setWesternMedicineUsageDosage(instanceVO, medicationDetailMap);
                    }
                }
            }
        } catch (Exception e) {
            log.error("拼接用法用量失败", e);
        }
    }

    private void setWesternMedicineUsageDosage(HistoryPrescriptionInfoVO.PrescriptionInstanceVO instanceVO, Map<Long, List<MedicationRecomDetail>> medicationDetailMap) {
        if (CollectionUtils.isEmpty(instanceVO.getInstanceSkus())) {
            return;
        }

        List<MedicationRecomDetail> medicationRecomDetails = medicationDetailMap.get(instanceVO.getRecommendId());
        if (CollectionUtils.isEmpty(medicationRecomDetails)) {
            return;
        }

        Map<Long, MedicationRecomDetail> skuIdToDetailMap = medicationRecomDetails.stream()
                .filter(d -> d.getSkuId() != null)
                .collect(Collectors.toMap(MedicationRecomDetail::getSkuId, Function.identity(), (a, b) -> a));

        for (HistoryPrescriptionInfoVO.PrescriptionInstanceSkuVO skuVO : instanceVO.getInstanceSkus()) {
            MedicationRecomDetail detail = skuIdToDetailMap.get(skuVO.getSkuId());
            if (detail != null) {
                skuVO.setUsageDosageStr(detail.getUsages());
            }
        }
    }

    private void setChineseMedicineUsageDosage(HistoryPrescriptionInfoVO prescriptionInfoVO,
                                               HistoryPrescriptionInfoVO.PrescriptionInstanceVO instanceVO,
                                               Map<Long, MedicationRecom> chineseMedMap) {
        Long recommendId = instanceVO.getRecommendId();
        if (recommendId == null) {
            return;
        }

        MedicationRecom medicationRecom = chineseMedMap.get(recommendId);
        if (medicationRecom == null || StringUtils.isBlank(medicationRecom.getUsageDosage())) {
            return;
        }

        String usageDosage = "";
        Integer businessType = instanceVO.getSourceType();

        if (Objects.equals(businessType, PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue())) {
            Usage usageDosageVO = JSONObject.parseObject(medicationRecom.getUsageDosage(), Usage.class);
            usageDosage = String.format("%s；%s,每次%s%s；%s;疗程:%s%s",
                    usageDosageVO.getMode(),
                    usageDosageVO.getMedicationFrequency(),
                    usageDosageVO.getUseQuantity(),
                    usageDosageVO.getUseQuantityUnit(),
                    usageDosageVO.getTakeTime(),
                    usageDosageVO.getCycle(),
                    usageDosageVO.getCycleUnit());
        } else if (Objects.equals(businessType, PrescriptionBusinessTypeEnum.ORDINARY.getValue())) {
            Usage usage = JSONObject.parseObject(medicationRecom.getUsageDosage(), Usage.class);
            usageDosage = usage.getMode() + "，" + usage.getTakeMode() + "，" + usage.getTakeTime();
        }

        List<HistoryPrescriptionInfoVO.PrescriptionInstanceSkuVO> instanceSkus = instanceVO.getInstanceSkus();
        if (CollectionUtils.isNotEmpty(instanceSkus)) {
            for (HistoryPrescriptionInfoVO.PrescriptionInstanceSkuVO skuVO : instanceSkus) {
                skuVO.setUsageDosageStr(usageDosage);
            }
        }else {
            // 空的情况，手动补充一个 SKU 并设置用法用量
            instanceVO.setUsageDosageStr(usageDosage);
        }
    }


}
