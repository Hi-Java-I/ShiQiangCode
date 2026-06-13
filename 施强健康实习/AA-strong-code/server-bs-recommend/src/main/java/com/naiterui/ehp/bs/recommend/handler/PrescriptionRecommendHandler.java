package com.naiterui.ehp.bs.recommend.handler;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.constant.PrescriptionRecommendConstant;
import com.drstrong.health.common.dto.prescription.PrescriptionRecomUsageBO;
import com.drstrong.health.common.dto.recommend.PrescriptionEffectivenessDTO;
import com.drstrong.health.common.enums.PrescriptionRecomStatusEnum;
import com.drstrong.health.common.request.prescription.AddPrescriptionOperationLogRequest;
import com.drstrong.health.common.request.prescription.PrescriptionBusinessRelationRequest;
import com.drstrong.health.common.request.prescription.SaveOrUpdateEffectiveRateRequest;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.vo.prescription.PrescriptionSimpleVO;
import com.drstrong.health.product.model.dto.product.GenerateCombinedProductCodeDTO;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.product.model.enums.UpOffEnum;
import com.drstrong.health.product.model.request.product.RecommendSkuInfo;
import com.drstrong.health.product.model.request.product.RecommendSkuRequest;
import com.drstrong.health.product.model.response.sku.SkuBaseDetailInfoResponse;
import com.drstrong.health.product.remote.api.product.ProductBussinessRemoteApi;
import com.drstrong.health.product.remote.model.request.sku.QueryAgencySkuRequest;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bp.bo.b2c.RecommendSkuBO;
import com.naiterui.ehp.bp.constants.ChineseConstant;
import com.naiterui.ehp.bp.support.utils.AssertUtils;
import com.naiterui.ehp.bs.recommend.bean.DrStandardDiagnosis;
import com.naiterui.ehp.bs.recommend.bean.prescription.*;
import com.naiterui.ehp.bs.recommend.constant.DiagnosisConstant;
import com.naiterui.ehp.bs.recommend.dto.prescription.*;
import com.naiterui.ehp.bs.recommend.mapper.DrMedicationRecomMapper;
import com.naiterui.ehp.bs.recommend.mapper.PrescriptionRecommendMapper;
import com.naiterui.ehp.bs.recommend.remote.ICmsFeignClient;
import com.naiterui.ehp.bs.recommend.remote.plus.DoctorFacadePlus;
import com.naiterui.ehp.bs.recommend.remote.plus.ProductFeignPlus;
import com.naiterui.ehp.bs.recommend.remote.plus.ProductRemotePlus;
import com.naiterui.ehp.bs.recommend.service.IDrDiagnosisService;
import com.naiterui.ehp.bs.recommend.service.IPrescriptionRecomDiagnosisService;
import com.naiterui.ehp.bs.recommend.service.IPrescriptionRecommendService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionBusinessRelationService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionRecomDetailService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionService;
import com.naiterui.ehp.bs.recommend.util.BeanValidatorUtil;
import com.naiterui.ehp.bs.recommend.util.BigDecimalUtil;
import com.naiterui.ehp.bs.recommend.util.Constants;
import com.naiterui.ehp.bs.recommend.util.RecomBizUtil;
import com.naiterui.ehp.bs.recommend.vo.DrCommonPrescriptionDetailVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import com.naiterui.ehp.bs.recommend.vo.prescription.DrPrescriptionRecommendVO;
import com.naiterui.ehp.bs.recommend.vo.recom.req.PrescriptionRecommendSumQueryVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.transaction.Transactional;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
public class PrescriptionRecommendHandler {

    @Value("${recommend.prescription.newSpecialty.minPrice:40000}")
    private Integer DEFAULT_NEW_SPECIAL_MIN_PRICE;

    @Value("${recommend.prescription.newSpecialty.maxPrice:60000}")
    private Integer DEFAULT_NEW_SPECIAL_MAX_PRICE;

    @Autowired
    private PrescriptionRecommendMapper prescriptionRecomMapper;

    @Resource
    private ProductRemotePlus productRemotePlus;

    @Resource
    private ProductFeignPlus productFeignPlus;

    @Resource
    private IPrescriptionRecommendService prescriptionRecommendService;

    @Resource
    private IPrescriptionRecomDetailService prescriptionRecomDetailService;

    @Resource
    private IPrescriptionBusinessRelationService prescriptionBusinessRelationService;

    @Autowired
    private IPrescriptionRecomDiagnosisService prescriptionRecomDiagnosisService;

    @Resource
    private IPrescriptionService prescriptionService;

    @Autowired
    private ProductBussinessRemoteApi productBussinessRemoteApi;

    @Autowired
    private ICmsFeignClient cmsFeignClient;

    @Autowired
    private DrMedicationRecomMapper drMedicationRecomMapper;

    @Resource
    IDrDiagnosisService drDiagnosisService;

    @Resource
    private DoctorFacadePlus doctorFacadePlus;

    /**
     *
     * @param operateType
     * @param businessId
     * @param operateAction  审核通过。{备注}  审核不通过。{备注}
     * @param createdBy  批量操作均需要进行相关操作日志记录，如果是医生操作，则操作账号记录医生姓名{医生ID}
     */
    public void addOperationLog(Integer operateType, String businessId, String operateAction, String createdBy) {
        try {
            AddPrescriptionOperationLogRequest request = new AddPrescriptionOperationLogRequest();
            request.setBusinessId(businessId)
                    .setBusinessType(1)
                    .setOperateType(operateType)
                    .setOperateAction(operateAction)
                    .setCreatedBy(createdBy);
            log.info("addOperationLog 开始记录操作日志request={}", request);
            cmsFeignClient.addOperationLog(request);
            log.info("addOperationLog 完成记录操作日志request={}", request);
        } catch (Exception e) {
            log.error("addOperationLog 添加推荐处方操作日志异常", e);
        }
    }

    public void checkDiagnoses(List<DiagnosisSimpleInfo> diagnoses) {

        List<DiagnosisSimpleInfo> westernDiagnoses = diagnoses.stream().filter(i -> Objects.equals(i.getRecomType(), ChineseConstant.WESTERN)).collect(Collectors.toList());
        List<DiagnosisSimpleInfo> chineseDiagnoses = diagnoses.stream().filter(i -> Objects.equals(i.getRecomType(), ChineseConstant.CHINESE)).collect(Collectors.toList());

        // 校验中医诊断
        checkDiagnoses(chineseDiagnoses, ChineseConstant.CHINESE);

        // 校验西医诊断
        checkDiagnoses(westernDiagnoses, ChineseConstant.WESTERN);

    }

    private void checkDiagnoses(List<DiagnosisSimpleInfo> diagnoses, Integer chinese) {
        List<Long> ids = diagnoses.stream().map(DiagnosisSimpleInfo::getDiagnosisId).distinct().collect(Collectors.toList());
        AssertUtils.notTrue(ids.size() < diagnoses.size(), "诊断ID重复");
        if (CollectionUtils.isEmpty(ids)) {
            return;
        }
        List<DiagnosisSimpleInfo> diagnosisList = null;
        if (ChineseConstant.CHINESE.equals(chinese)) {
            diagnosisList = prescriptionRecomMapper.selectChineseDiagnosesByIds(ids);
        } else {
            diagnosisList = prescriptionRecomMapper.selectWesternDiagnosesByIds(ids);
        }
        diagnosisList = diagnosisList.stream().filter(Objects::nonNull).collect(Collectors.toList());
        AssertUtils.notTrue(diagnosisList.size() < diagnoses.size(), "诊断不存在");
        Map<Long, String> diagnosisMap = diagnosisList.stream().collect(Collectors.toMap(DiagnosisSimpleInfo::getDiagnosisId, DiagnosisSimpleInfo::getDiagnosisName));
        for (DiagnosisSimpleInfo diagnosis : diagnoses) {
            AssertUtils.notTrue(!diagnosis.getDiagnosisName().equals(diagnosisMap.get(diagnosis.getDiagnosisId())), "诊断名称不正确");
        }
    }

    public void checkMedicine(List<WesterMedicineSimpleInfo> medicines, List<PrescriptionBusinessRelationRequest> chineseMedicine,
                              List<DiagnosisSimpleInfo> diagnoses, DrPrescriptionRecommendDTO dto) {

        AssertUtils.notTrue(CollectionUtils.isEmpty(medicines) && CollectionUtils.isEmpty(chineseMedicine), "药品和协定方信息不能为空");
        // 不允许推荐处方中只包含协定方，否则提示：推荐处方不能只包含协定方
        AssertUtils.notTrue(CollectionUtils.isEmpty(medicines), "推荐处方不能只包含协定方");
        AssertUtils.notTrue(CollectionUtils.isEmpty(medicines) && medicines.size() > 5, "西药或中成药不超过5个");
        AssertUtils.notTrue(CollectionUtils.isNotEmpty(chineseMedicine) && chineseMedicine.size() > 5, "协定方不超过5个");

        // 若包含协定方，则推荐中医证型为必填项，否则提示：推荐中医证型不能为空
        AssertUtils.notTrue(CollectionUtils.isNotEmpty(chineseMedicine) && diagnoses.stream().noneMatch(i -> i.getRecomType() == 2), "推荐中医证型不能为空");

        // 药品类型 jsonArray 中/西成药[1] 中药[3]
        Set<Integer> medicineTypeInfoSet = new HashSet<>();
        medicineTypeInfoSet.add(1);
        if (CollectionUtil.isNotEmpty(chineseMedicine)) {
            medicineTypeInfoSet.add(3);
            for (PrescriptionBusinessRelationRequest request : chineseMedicine) {
                AssertUtils.notNull(request.getRelationBusinessCode(), "关联业务编码不能为空");
                AssertUtils.notNull(request.getRelationNum(), "关联数量 不能为空");
            }
        }

        // 校验新特药总价
        List<SkuBaseDetailInfoResponse> skuInfos = this.querySkuBaseDetailInfoBySkuIds(medicines, dto.getAgencyId());
        AssertUtils.notTrue(skuInfos.size() != medicines.size(), "未查询到药品信息");
        Map<Long, SkuBaseDetailInfoResponse> oldMap = skuInfos.stream().filter(i -> i.getOldSkuId() != 0).collect(Collectors.toMap(SkuBaseDetailInfoResponse::getOldSkuId, i -> i));
        Map<Long, SkuBaseDetailInfoResponse> newMap = skuInfos.stream().filter(i -> i.getSkuId() != 0).collect(Collectors.toMap(SkuBaseDetailInfoResponse::getSkuId, i -> i));
        SkuBaseDetailInfoResponse skuInfo = null;
        for (WesterMedicineSimpleInfo medicine : medicines) {
            if (newMap.get(medicine.getMedicineId()) != null) {
                skuInfo = newMap.get(medicine.getMedicineId());
            } else {
                skuInfo = oldMap.get(medicine.getMedicineId());
            }
            AssertUtils.notTrue(skuInfo == null, "未查询到对应sku信息：" + medicine.getMedicineId());
            AssertUtils.notTrue(!skuInfo.getSkuStatus().equals(UpOffEnum.UP.getCode()), "存在未上架药品, skuCode=" + skuInfo.getSkuCode());

            // 不管之前传的是新的skuId还是老的skuId，最终都存新的skuId 和 code
            medicine.setMedicineId(skuInfo.getSkuId());
            medicine.setMedicineCode(skuInfo.getSkuCode());
            medicine.setMedicineName(skuInfo.getSkuName());
            // 校验用法用量
            checkUsagesJson(medicine.getUsagesJson());
        }
        BigDecimal newSpecialtyTotalPrice = this.getNewSpecialtyTotalPrice(skuInfos);
        AssertUtils.notTrue(newSpecialtyTotalPrice.compareTo(new BigDecimal(DEFAULT_NEW_SPECIAL_MIN_PRICE)) <= 0, "推荐处方的药品价格不符合标准");

        dto.setMedicineTypeInfo(new ArrayList<>(medicineTypeInfoSet));
        dto.setNewSpecialtyTotalPrice(newSpecialtyTotalPrice);
        dto.setSkuInfos(skuInfos);
    }

    public void checkUsagesJson(String usagesJson) {
        PrescriptionRecomUsageBO vo = JSONUtil.toBean(usagesJson, PrescriptionRecomUsageBO.class);
        AssertUtils.notTrue(!vo.checkEmpty(), "用法用量数据必须完整");
    }

    private BigDecimal getNewSpecialtyTotalPrice(List<SkuBaseDetailInfoResponse> skuInfos) {
        BigDecimal newSpecialtyTotalPrice = new BigDecimal(0);
        for (SkuBaseDetailInfoResponse skuInfo : skuInfos) {
            if (skuInfo.getNewSpecialtyOneDrugs()) {
                newSpecialtyTotalPrice = newSpecialtyTotalPrice.add(Optional.ofNullable(skuInfo).map(SkuBaseDetailInfoResponse::getNewestTotalPrice).orElse(BigDecimal.ZERO));
            }
        }
        return newSpecialtyTotalPrice;
    }

    private BigDecimal getTotalPriceBySkuInfos(List<SkuBaseDetailInfoResponse> skuInfos) {
        BigDecimal totalPrice = new BigDecimal(0);
        for (SkuBaseDetailInfoResponse skuInfo : skuInfos) {
            totalPrice = totalPrice.add(Optional.ofNullable(skuInfo).map(SkuBaseDetailInfoResponse::getNewestTotalPrice).orElse(BigDecimal.ZERO));
        }
        return totalPrice;
    }

    public List<SkuBaseDetailInfoResponse> querySkuBaseDetailInfoBySkuIds(List<WesterMedicineSimpleInfo> medicines, Integer agencyId) {
        List<QueryAgencySkuRequest> queryAgencySkuRequestList = getQueryAgencySkuRequests(medicines, (long) agencyId);
        return productRemotePlus.querySkuBaseDetailInfoBySkuCodes(queryAgencySkuRequestList);
    }

    private List<QueryAgencySkuRequest> getQueryAgencySkuRequests(List<WesterMedicineSimpleInfo> medicines, long agencyId) {
        List<QueryAgencySkuRequest> queryAgencySkuRequestList = new ArrayList<>();
        for (WesterMedicineSimpleInfo medicine : medicines) {
            QueryAgencySkuRequest queryAgencySkuRequest = new QueryAgencySkuRequest();
            queryAgencySkuRequest.setSkuId(medicine.getMedicineId());
            queryAgencySkuRequest.setAgencyId(agencyId);
            queryAgencySkuRequest.setRecommendType(1);
            queryAgencySkuRequest.setQuantity(medicine.getMedicineNum());
            queryAgencySkuRequestList.add(queryAgencySkuRequest);
        }
        return queryAgencySkuRequestList;
    }

    public List<SkuBaseDetailInfoResponse> querySkuBaseDetailInfoBySkuCodes(List<WesterMedicineSimpleInfo> medicines) {
        List<QueryAgencySkuRequest> queryAgencySkuRequestList = new ArrayList<>();
        for (WesterMedicineSimpleInfo medicine : medicines) {
            QueryAgencySkuRequest queryAgencySkuRequest = new QueryAgencySkuRequest();
            queryAgencySkuRequest.setSkuCode(medicine.getMedicineCode());
            queryAgencySkuRequest.setQuantity(medicine.getMedicineNum());
            queryAgencySkuRequestList.add(queryAgencySkuRequest);
        }
        return productRemotePlus.querySkuBaseDetailInfoBySkuCodes(queryAgencySkuRequestList);
    }

    public List<SkuBaseDetailInfoResponse> querySkuBaseDetailInfoBySkuCodesDetail(List<PrescriptionRecomDetailEntity> details) {
        List<QueryAgencySkuRequest> queryAgencySkuRequestList = new ArrayList<>();
        for (PrescriptionRecomDetailEntity detail : details) {
            QueryAgencySkuRequest queryAgencySkuRequest = new QueryAgencySkuRequest();
            queryAgencySkuRequest.setSkuCode(detail.getMedicineCode());
            queryAgencySkuRequest.setQuantity(detail.getMedicineNum());
            queryAgencySkuRequestList.add(queryAgencySkuRequest);
        }
        return productRemotePlus.querySkuBaseDetailInfoBySkuCodes(queryAgencySkuRequestList);
    }

    public BigDecimal queryPrescriptionTotalPrice(List<WesterMedicineSimpleInfo> medicines, List<PrescriptionSimpleVO> prescriptionSimpleVOS, Integer agencyId) {
        // 查询西药价格
        List<SkuBaseDetailInfoResponse> skuInfos = querySkuBaseDetailInfoBySkuIds(medicines, agencyId);
        BigDecimal totalPrice = this.getTotalPriceBySkuInfos(skuInfos);

        // 查询协定方价格
        BigDecimal prescriptionRelationTotal = this.getTotalPriceByPrescriptionSimpleVO(prescriptionSimpleVOS);
        BigDecimal finalPrice = BigDecimalUtil.F2Y(totalPrice).add(prescriptionRelationTotal);
        log.info("queryPrescriptionTotalPrice 查询价格：西药价格={},协定方价格={},finalPrice={}, prescriptionSimpleVOS={}, skuInfos={}",
                totalPrice, prescriptionRelationTotal, finalPrice, prescriptionSimpleVOS, skuInfos);
        return finalPrice;
    }

    public BigDecimal queryPrescriptionTotalPriceWithoutQuery(BigDecimal westernTotalPrice, List<PrescriptionSimpleVO> prescriptionSimpleVOS) {
        // 西药价格直接传入 即 westernTotalPrice

        // 查询协定方价格
        BigDecimal prescriptionRelationTotal = this.getTotalPriceByPrescriptionSimpleVO(prescriptionSimpleVOS);
        BigDecimal finalPrice = BigDecimalUtil.F2Y(westernTotalPrice).add(prescriptionRelationTotal);
        log.info("queryPrescriptionTotalPriceWithoutQuery 查询价格：西药价格={},协定方价格={},finalPrice={}", westernTotalPrice, prescriptionRelationTotal, finalPrice);
        return finalPrice;
    }

//    public BigDecimal queryPrescriptionTotalPriceWithoutQuery(List<PrescriptionSimpleVO> prescriptionSimpleVOS, List<SkuBaseDetailInfoResponse> skuInfos) {
//        // 查询西药价格
//        BigDecimal totalPrice = this.getTotalPriceBySkuInfos(skuInfos);
//
//        // 查询协定方价格
//        BigDecimal prescriptionRelationTotal = this.getTotalPriceByPrescriptionSimpleVO(prescriptionSimpleVOS);
//        BigDecimal finalPrice = BigDecimalUtil.F2Y(totalPrice).add(prescriptionRelationTotal);
//        log.info("/doctor/update queryPrescriptionTotalPrice 查询价格：西药价格={},协定方价格={},finalPrice={}, prescriptionSimpleVOS={}, skuInfos={}",
//                totalPrice, prescriptionRelationTotal, finalPrice, prescriptionSimpleVOS, skuInfos);
//        return finalPrice;
//    }

    public void checkPrescriptionRecommendNameRepeat(String prescriptionRecommendName, Long prescriptionRecommendId) {
        Integer count = prescriptionRecomMapper.selectCount(Wrappers.<PrescriptionRecomEntity>lambdaQuery()
                .ne(prescriptionRecommendId != null, PrescriptionRecomEntity::getId, prescriptionRecommendId)
                .eq(PrescriptionRecomEntity::getName, prescriptionRecommendName));
        AssertUtils.notTrue(count > 0, "推荐处方名不能重复");
    }

    public String generateCombinedProductCode() {
        GenerateCombinedProductCodeDTO codeDTO = GenerateCombinedProductCodeDTO.builder()
                .code(ProductTypeEnum.PRESCRIPTION_RECOMMEND.getCode()).date(DateUtil.getCurrentDate()).build();
        List<GenerateCombinedProductCodeDTO> productCodeDTOS = productFeignPlus.generateCombinedProductCode(Collections.singletonList(codeDTO));
        return productCodeDTOS.stream().findFirst().get().getSn();
    }

    public void recordModifyHistory(PrescriptionRecomEntity prescriptionRecom) {
        // com.naiterui.ehp.bs.cms.modules.recommend.service.impl.PrescriptionRecomServiceImpl#recordModifyHistory
        // 2024/5/29 xsh  不需要处理了

    }

    public List<WesterMedicineSimpleInfo> transPrescriptionRecomDetailToWesterMedicine(List<PrescriptionRecomDetailEntity> details) {
        if (CollectionUtil.isEmpty(details)) {
            return new ArrayList<>();
        }
        // return BeanMapper.mapList(details, PrescriptionRecomDetailEntity.class, WesterMedicineSimpleInfo.class);
        List<WesterMedicineSimpleInfo> simpleInfos = new ArrayList<>();
        for (PrescriptionRecomDetailEntity detail : details) {
            WesterMedicineSimpleInfo simpleInfo = BeanMapper.map(detail, WesterMedicineSimpleInfo.class);
            simpleInfos.add(simpleInfo);
        }
        return simpleInfos;
    }

    public List<DrCommonPrescriptionDetailVO> transPrescriptionRecomDetailToDrCommonPrescriptionDetailVO(List<PrescriptionRecomDetailEntity> details, Integer agencyId) {
        if (CollectionUtil.isEmpty(details)) {
            return new ArrayList<>();
        }
//        List<SkuBaseDetailInfoResponse> skuInfos = this.querySkuBaseDetailInfoBySkuCodesDetail(details);
//        Map<Long, SkuBaseDetailInfoResponse> newMap = skuInfos.stream().filter(i -> i.getSkuId() != 0).collect(Collectors.toMap(SkuBaseDetailInfoResponse::getSkuId, i -> i));

        Map<Long, RecommendSkuBO> recommendSkuMap = this.getRecommendSkuMap(details, agencyId);

        List<DrCommonPrescriptionDetailVO> detailVOS = new ArrayList<>();
        for (PrescriptionRecomDetailEntity detail : details) {
            DrCommonPrescriptionDetailVO detailVO = new DrCommonPrescriptionDetailVO();
            Long skuId = detail.getMedicineId();
            detailVO.setId(detail.getId());
            detailVO.setSkuId(skuId);
            detailVO.setQuantity(detail.getMedicineNum());
            detailVO.setDrugCycle(detail.getMedicineCycle());
            detailVO.setDrugCycleUnit(detail.getMedicineCycleUnit());
            RecommendSkuBO recommendSkuBO = recommendSkuMap.get(skuId);
            if (recommendSkuBO != null) {
                detailVO.setBackup("");
                detailVO.setSkuId(recommendSkuBO.getSkuId());
                detailVO.setSkuCode(recommendSkuBO.getSkuCode());
                detailVO.setPid(recommendSkuBO.getPid());
                detailVO.setName(recommendSkuBO.getName());
                detailVO.setCommonName(recommendSkuBO.getCommonName());
                detailVO.setRecomName(recommendSkuBO.getRecomName());
                detailVO.setDosageCycle(recommendSkuBO.getDosageCycle());
                detailVO.setDosageCycleUnit(recommendSkuBO.getDosageCycleUnit());
                detailVO.setDosageCount(recommendSkuBO.getDosageCount());
                detailVO.setEachDosageCount(recommendSkuBO.getEachDosageCount());
                detailVO.setEachDoseUnit(recommendSkuBO.getEachDoseUnit());
                detailVO.setUsageMethod(recommendSkuBO.getUsageMethod());
                detailVO.setUsageTime(recommendSkuBO.getUsageTime());
                detailVO.setQuantityUnit(recommendSkuBO.getQuantityUnit());
                detailVO.setSpec(recommendSkuBO.getSpec());
                detailVO.setUsage(recommendSkuBO.getUsage());
                detailVO.setSalePrice(recommendSkuBO.getSalePrice());
                detailVO.setDosageStr(recommendSkuBO.getDosageStr());
                detailVO.setContainUsageDetail(recommendSkuBO.isContainUsageDetail());
                detailVO.setStatus(recommendSkuBO.getStatus());
                detailVO.setMedicineAttributeId(recommendSkuBO.getMedicineAttributeId());
                detailVO.setImageUrlList(recommendSkuBO.getImageUrlList());
                detailVO.setSkuPackageInfoVO(recommendSkuBO.getSkuPackageInfoVO());
                detailVO.setSkuLabelInfoVOList(recommendSkuBO.getSkuLabelInfoVOList());
            }

            if (StrUtil.isNotEmpty(detail.getUsagesJson())) {
                PrescriptionRecomUsageBO usagesEntity = JSONUtil.toBean(detail.getUsagesJson(), PrescriptionRecomUsageBO.class);
                // 用法用量的赋值 取推荐处方详情中的值
                if (usagesEntity != null) {
                    detailVO.setUsages(usagesEntity.getUsages());
                    if (usagesEntity.getDosageCycle() != null) {
                        detailVO.setDosageCycle(Double.parseDouble(usagesEntity.getDosageCycle()));
                    }
                    detailVO.setDosageCount(usagesEntity.getDosageCount());
                    detailVO.setEachDosageCount(usagesEntity.getEachDosageCount());
                    detailVO.setEachDoseUnit(usagesEntity.getEachDoseUnit());
                    detailVO.setUsageMethod(usagesEntity.getUsageMethod());
                    detailVO.setUsageTime(usagesEntity.getUsageTime());
                    detailVO.setQuantityUnit(usagesEntity.getQuantityUnit());
                }
//                PrescriptionRecomUsageBO vo = JSONUtil.toBean(detail.getUsagesJson(), PrescriptionRecomUsageBO.class);
//                // 调用复制非空属性的方法
//                copyNonNullProperties(vo, detailVO);
            }
            StringBuilder sb = generateUsageDosageStr(detailVO, detail.getMedicineCycle(), detail.getMedicineCycleUnit());
            detailVO.setUsages(sb.toString());
            detailVOS.add(detailVO);
        }
        return detailVOS;
    }

    /**
     * 创建一个方法来复制非空属性
     *
     * @param source
     * @param target
     */
    public void copyNonNullProperties(Object source, Object target) {
        Class<?> sourceClass = source.getClass();
        Class<?> targetClass = target.getClass();

        for (Field field : sourceClass.getDeclaredFields()) {
            field.setAccessible(true);
            try {
                Object value = field.get(source);
                if (value != null) {
                    String fieldName = field.getName();
                    Field targetField = targetClass.getDeclaredField(fieldName);
                    targetField.setAccessible(true);
                    targetField.set(target, value);
                }
            } catch (IllegalAccessException | NoSuchFieldException e) {
                e.printStackTrace();
            }
        }
    }

    private StringBuilder generateUsageDosageStr(DrCommonPrescriptionDetailVO recommendSkuBO, Double medicineCycle, String medicineCycleUnit) {
        //用法用量拼接
        StringBuilder sb = new StringBuilder();
        if (StrUtil.isNotEmpty(recommendSkuBO.getUsages())) {
            sb.append(recommendSkuBO.getUsages());
            return sb;
        } else {
            if (!Constants.CYCLE_UNIT_TWO_DAY.equals(recommendSkuBO.getDosageCycleUnit())) {
                sb.append(Constants.CYCLE_PREFIX);
            }
            if (!"1d".equals(recommendSkuBO.getDosageCycle())) {
                sb.append(RecomBizUtil.subZeroAndDot(recommendSkuBO.getDosageCycle() == null ? "" : recommendSkuBO.getDosageCycle().toString()));
            }
            sb.append(recommendSkuBO.getDosageCycleUnit());
            sb.append(recommendSkuBO.getDosageCount());
            sb.append(Constants.DOSAGE_COUNT_SUFFIX);
        }
        sb.append("，");
        sb.append("每次" + recommendSkuBO.getEachDosageCount() + recommendSkuBO.getEachDoseUnit() + "，");
        sb.append(recommendSkuBO.getUsageTime() + recommendSkuBO.getUsageMethod() + "，");
        sb.append("疗程" + RecomBizUtil.subZeroAndDot(medicineCycle.toString()) + medicineCycleUnit);
        return sb;
    }

    private Map<Long, RecommendSkuBO> getRecommendSkuMap(List<PrescriptionRecomDetailEntity> details, Integer agencyId) {
        // Set<Long> skuIds = details.stream().map(PrescriptionRecomDetailEntity::getMedicineId).collect(Collectors.toSet());
        Map<Long, RecommendSkuBO> recommendSkuMap = Maps.newHashMap();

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
        recommendSkuMap = productBussinessRemoteApi.getRecommendSkuMap(recommendSkuRequest).getData();
        return recommendSkuMap;
    }

    public List<PrescriptionBusinessRelationRequest> transRelationToRelationRequest(List<PrescriptionBusinessRelation> relations) {
        if (CollectionUtil.isEmpty(relations)) {
            return new ArrayList<>();
        }
        List<PrescriptionBusinessRelationRequest> vos = new ArrayList<>();
        for (PrescriptionBusinessRelation relation : relations) {
            PrescriptionBusinessRelationRequest vo = BeanMapper.map(relation, PrescriptionBusinessRelationRequest.class);
            vos.add(vo);
        }
        return vos;
    }

    public List<DiagnosisSimpleInfo> transPrescriptionRecomDiagnosisToDiagnosisSimpleInfo(List<PrescriptionRecomDiagnosisEntity> diagnosis) {
        if (CollectionUtil.isEmpty(diagnosis)) {
            return new ArrayList<>();
        }
        List<DiagnosisSimpleInfo> vos = new ArrayList<>();
        for (PrescriptionRecomDiagnosisEntity diagnosisEntity : diagnosis) {
            DiagnosisSimpleInfo vo = BeanMapper.map(diagnosisEntity, DiagnosisSimpleInfo.class);
            vos.add(vo);
        }
        return vos;
    }

    public DrPrescriptionRecommendVO transPrescriptionRecomToDrPrescriptionRecommendVO(PrescriptionRecomEntity prescriptionRecom) {
        DrPrescriptionRecommendVO recommendVO = BeanMapper.map(prescriptionRecom, DrPrescriptionRecommendVO.class);
        recommendVO.setPrescriptionRecommendId(prescriptionRecom.getId());

        List<PrescriptionRecomDetailEntity> details = prescriptionRecomDetailService.getByPrescriptionRecomId(prescriptionRecom.getId());
        List<PrescriptionBusinessRelation> relations = prescriptionBusinessRelationService.getByPrescriptionSn(prescriptionRecom.getPrescriptionSn());
        List<PrescriptionRecomDiagnosisEntity> diagnosis = prescriptionRecomDiagnosisService.getByPrescriptionRecomId(prescriptionRecom.getId());

        // 查询组装诊断信息
        List<DiagnosisSimpleInfo> diagnosisSimpleInfos = this.transPrescriptionRecomDiagnosisToDiagnosisSimpleInfo(diagnosis);
        // recommendVO.setDiagnoses(diagnosisSimpleInfos);
        List<DiagnosisSimpleInfo> westernDiagnoses = diagnosisSimpleInfos.stream().filter(i -> Objects.equals(i.getRecomType(), ChineseConstant.WESTERN)).collect(Collectors.toList());
        List<DiagnosisSimpleInfo> chineseDiagnoses = diagnosisSimpleInfos.stream().filter(i -> Objects.equals(i.getRecomType(), ChineseConstant.CHINESE)).collect(Collectors.toList());
        recommendVO.setChineseDiagnoses(chineseDiagnoses);
        recommendVO.setWesternDiagnoses(westernDiagnoses);

        // 查询组装药品信息
        List<WesterMedicineSimpleInfo> medicines = this.transPrescriptionRecomDetailToWesterMedicine(details);
        // recommendVO.setMedicines(medicines);
        List<DrCommonPrescriptionDetailVO> skuInfos = this.transPrescriptionRecomDetailToDrCommonPrescriptionDetailVO(details, prescriptionRecom.getAgencyId());
        recommendVO.setSkus(skuInfos);

        // 查询组装协定方信息
        List<PrescriptionBusinessRelationRequest> relationRequests = this.transRelationToRelationRequest(relations);
        recommendVO.setPrescriptionBusinessRelationRequests(relationRequests);

        // 查询协定方详情
        String prescriptionSn = prescriptionRecom.getPrescriptionSn();
        Map<String, List<PrescriptionSimpleVO>> prescriptionSimpleVOMap = prescriptionService.queryPrescriptionRelation(CollUtil.newHashSet(prescriptionSn));
        List<PrescriptionSimpleVO> simpleVOS = prescriptionSimpleVOMap.get(prescriptionSn);
        recommendVO.setRelationPrescriptionList(simpleVOS);

        // 查询计算总价格
        BigDecimal totalPrice = this.queryPrescriptionTotalPrice(medicines, simpleVOS, prescriptionRecom.getAgencyId());
        recommendVO.setTotalPrice(totalPrice);

        return recommendVO;
    }

    public List<DrPrescriptionRecommendVO> transPrescriptionRecomToDrPrescriptionRecommendVOBatch(List<PrescriptionRecomEntity> records) {

        // 批量查询
        long begin = System.currentTimeMillis();
        List<Long> prescriptionRecomIds = records.stream().map(PrescriptionRecomEntity::getId).collect(Collectors.toList());
        Set<String> prescriptionSns = records.stream().map(PrescriptionRecomEntity::getPrescriptionSn).collect(Collectors.toSet());
        List<PrescriptionRecomDetailEntity> detailsAll = prescriptionRecomDetailService.getByPrescriptionRecomIds(prescriptionRecomIds);
        List<PrescriptionBusinessRelation> relationsAll = prescriptionBusinessRelationService.getByPrescriptionSns(prescriptionSns);
        List<PrescriptionRecomDiagnosisEntity> diagnosisAll = prescriptionRecomDiagnosisService.getByPrescriptionRecomIds(prescriptionRecomIds);
        Map<String, List<PrescriptionSimpleVO>> prescriptionSimpleVOMap = prescriptionService.queryPrescriptionRelation(prescriptionSns);
        Map<Long, List<PrescriptionRecomDetailEntity>> detailMap = detailsAll.stream().collect(Collectors.groupingBy(PrescriptionRecomDetailEntity::getPrescriptionRecomId));
        Map<Long, List<PrescriptionRecomDiagnosisEntity>> diagnosisMap = diagnosisAll.stream().collect(Collectors.groupingBy(PrescriptionRecomDiagnosisEntity::getPrescriptionRecomId));
        Map<String, List<PrescriptionBusinessRelation>> relationsMap = relationsAll.stream().collect(Collectors.groupingBy(PrescriptionBusinessRelation::getBusinessCode));
        long selectCost = System.currentTimeMillis() - begin;

        // 批量查询西药价格
        long priceBegin = System.currentTimeMillis();
        Map<Long, BigDecimal> prescriptionRecomPriceMap = this.batchQueryPrescriptionTotalPrice(records, detailMap);
        long priceCost = System.currentTimeMillis() - priceBegin;

        // 开始分组拼接信息
        List<DrPrescriptionRecommendVO> vos = new ArrayList<>();
        for (PrescriptionRecomEntity record : records) {
            List<PrescriptionRecomDetailEntity> details = detailMap.get(record.getId());
            List<PrescriptionRecomDiagnosisEntity> diagnosis = diagnosisMap.get(record.getId());
            List<PrescriptionBusinessRelation> relations = relationsMap.get(record.getPrescriptionSn());
            List<PrescriptionSimpleVO> prescriptionSimpleVOS = prescriptionSimpleVOMap.get(record.getPrescriptionSn());
            DrPrescriptionRecommendVO vo = transPrescriptionRecomToDrPrescriptionRecommendVOWithoutQuery(record, details, diagnosis, relations, prescriptionSimpleVOS, prescriptionRecomPriceMap);
            vos.add(vo);
        }
        long totalCost = System.currentTimeMillis() - begin;
        log.info("医生推荐处方列表 查询详情 累计耗时：{}ms, 批量查询价格耗时：{}ms, 查询基本信息耗时：{}ms, records.size={}"
                , totalCost, priceCost, selectCost, records.size());
        return vos;
    }

    private Map<Long, BigDecimal> batchQueryPrescriptionTotalPrice(List<PrescriptionRecomEntity> records, Map<Long, List<PrescriptionRecomDetailEntity>> detailMap) {
        // 远程调用查询
        Map<Long, List<QueryAgencySkuRequest>> batchQueryAgencySkuRequestListMap = Maps.newHashMap();
        for (PrescriptionRecomEntity record : records) {
            List<PrescriptionRecomDetailEntity> details = detailMap.get(record.getId());
            List<WesterMedicineSimpleInfo> medicines = this.transPrescriptionRecomDetailToWesterMedicine(details);
            List<QueryAgencySkuRequest> queryAgencySkuRequests = getQueryAgencySkuRequests(medicines, (long) record.getAgencyId());
            batchQueryAgencySkuRequestListMap.put(record.getId(), queryAgencySkuRequests);
        }
        Map<Long, List<SkuBaseDetailInfoResponse>> resultMap = productRemotePlus.batchQuerySkuBaseDetailInfoBySkuCodes(batchQueryAgencySkuRequestListMap);

        Map<Long, BigDecimal> skuInfos = Maps.newHashMap();
        for (Long prescriptionRecommendId : resultMap.keySet()) {
            List<SkuBaseDetailInfoResponse> skuInfo = resultMap.get(prescriptionRecommendId);
            BigDecimal totalPrice = this.getTotalPriceBySkuInfos(skuInfo);
            skuInfos.put(prescriptionRecommendId, totalPrice);
        }
        return skuInfos;
    }

    private DrPrescriptionRecommendVO transPrescriptionRecomToDrPrescriptionRecommendVOWithoutQuery(PrescriptionRecomEntity prescriptionRecom,
                                                                                                    List<PrescriptionRecomDetailEntity> details,
                                                                                                    List<PrescriptionRecomDiagnosisEntity> diagnosis,
                                                                                                    List<PrescriptionBusinessRelation>relations,
                                                                                                    List<PrescriptionSimpleVO> prescriptionSimpleVO,
                                                                                                    Map<Long, BigDecimal> prescriptionRecomPriceMap) {
        DrPrescriptionRecommendVO recommendVO = BeanMapper.map(prescriptionRecom, DrPrescriptionRecommendVO.class);
        recommendVO.setPrescriptionRecommendId(prescriptionRecom.getId());

        // 查询组装诊断信息
        List<DiagnosisSimpleInfo> diagnosisSimpleInfos = this.transPrescriptionRecomDiagnosisToDiagnosisSimpleInfo(diagnosis);
        List<DiagnosisSimpleInfo> westernDiagnoses = diagnosisSimpleInfos.stream().filter(i -> Objects.equals(i.getRecomType(), ChineseConstant.WESTERN)).collect(Collectors.toList());
        List<DiagnosisSimpleInfo> chineseDiagnoses = diagnosisSimpleInfos.stream().filter(i -> Objects.equals(i.getRecomType(), ChineseConstant.CHINESE)).collect(Collectors.toList());
        recommendVO.setChineseDiagnoses(chineseDiagnoses);
        recommendVO.setWesternDiagnoses(westernDiagnoses);

        // 设置组装药品信息
        List<DrCommonPrescriptionDetailVO> skuInfos = this.transPrescriptionRecomDetailToDrCommonPrescriptionDetailVO(details, prescriptionRecom.getAgencyId());
        recommendVO.setSkus(skuInfos);

        // 设置组装协定方信息
        List<PrescriptionBusinessRelationRequest> relationRequests = this.transRelationToRelationRequest(relations);
        recommendVO.setPrescriptionBusinessRelationRequests(relationRequests);

        // 设置协定方详情
        recommendVO.setRelationPrescriptionList(prescriptionSimpleVO);

        // 计算总价格
        BigDecimal totalPrice = this.queryPrescriptionTotalPriceWithoutQuery(prescriptionRecomPriceMap.get(prescriptionRecom.getId()), prescriptionSimpleVO);
        recommendVO.setTotalPrice(totalPrice);

        return recommendVO;
    }

    public BigDecimal getTotalPriceByPrescriptionSimpleVO(List<PrescriptionSimpleVO> simpleVOS) {
        BigDecimal totalAmount = new BigDecimal(0);
        if (CollectionUtil.isEmpty(simpleVOS)) {
            return totalAmount;
        }
        totalAmount = totalAmount.add(simpleVOS.stream()
                .map(item -> {
                    BigDecimal price = item.getPrice();
                    BigDecimal quantity = item.getNum() != null && item.getNum().compareTo(0) > 0 ? NumberUtil.toBigDecimal(item.getNum()) : BigDecimal.ONE;
                    return price.multiply(quantity);
                }).reduce(BigDecimal.ZERO, BigDecimal::add));
        return totalAmount;
    }

    public void checkPrescriptionRecommendMedicineRepeat(DrPrescriptionRecommendDTO dto) {
        // 方案1： 查询药品种类匹配且匹配当前医生的所有推荐处方
//        List<WesterMedicineSimpleInfo> medicines = dto.getMedicines();
//        Set<Long> medicineIds = medicines.stream().map(WesterMedicineSimpleInfo::getMedicineId).collect(Collectors.toSet());
//        List<PrescriptionRecomDetailEntity> detailEntities = prescriptionRecomDetailService.getAllMatchPrescriptionRecomDetails(medicineIds, dto.getDoctorId());
//        if (CollectionUtil.isEmpty(detailEntities)) {
//            // 如果没有查询到  说明没有重复
//            return;
//        }
//        // 处理药品数量完全匹配 先按推荐处方ID分组
//        Map<Long, List<PrescriptionRecomDetailEntity>> map = detailEntities.stream().collect(Collectors.groupingBy(PrescriptionRecomDetailEntity::getPrescriptionRecomId));
//        for (Long prescriptionRecommendId : map.keySet()) {
//            List<PrescriptionRecomDetailEntity> recomDetailEntities = map.get(prescriptionRecommendId);
//
//            if (areListsIdentical(recomDetailEntities, dto.getMedicines())) {
//                PrescriptionRecomEntity recomEntity = prescriptionRecommendService.getById(prescriptionRecommendId);
//                AssertUtils.notTrue(recomEntity != null, "已有相同推荐处方，处方名为：" + recomEntity.getName());
//            }
//        }


        //  方案2：
        // 校验药品完全重合  药品组合查重范围是审核状态为审核通过的推荐处方&没有删除的推荐处方  类型为医生类型
        List<PrescriptionRecomEntity> existList = prescriptionRecommendService.list(Wrappers.<PrescriptionRecomEntity>lambdaQuery()
                .ne(dto.getPrescriptionRecommendId() != null, PrescriptionRecomEntity::getId, dto.getPrescriptionRecommendId())
                .eq(PrescriptionRecomEntity::getDoctorId, dto.getDoctorId())
                // .eq(PrescriptionRecomEntity::getAuditStatus, PrescriptionRecomStatusEnum.PASS.getVale())
                .eq(PrescriptionRecomEntity::getPrescriptionSource, PrescriptionRecommendConstant.PRESCRIPTION_SOURCE_DOCTOR)
                .select(PrescriptionRecomEntity::getId, PrescriptionRecomEntity::getPrescriptionSn, PrescriptionRecomEntity::getName));

        // 未查询到存量时不可能重复  直接返回
        if (CollectionUtil.isEmpty(existList)) {
            return;
        }

        // 先判断协定方是否相同
        Set<Long> sameProtocolExistIds = new HashSet<>();

        // 获取参数中的协定方  拼接协定方编号_数量  作为key进行比对
        Set<String> protocolPrescriptionSnList = getPrescriptionSnList(dto.getPrescriptionBusinessRelationRequests());

        // 先查询协定方  判断协定方一模一样  入参中的协定方idSet = protocolPrescriptionSnList, 和查询出的进行对比 找出完全相同的
        Map<String, List<PrescriptionBusinessRelation>> relationMap = getPrescriptionSnToProtocolRelationsMap(existList);

        // 遍历查询到的数据 一个个对比
        for (PrescriptionRecomEntity prescriptionRecomEntity : existList) {
            Set<String> existProtocolSet = new HashSet<>();
            List<PrescriptionBusinessRelation> relation = relationMap.get(prescriptionRecomEntity.getPrescriptionSn());
            if (CollectionUtil.isNotEmpty(relation)) {
                existProtocolSet = relation.stream().map(i -> i.getRelationBusinessCode() + "_" + i.getRelationNum()).collect(Collectors.toSet());
            }
            if (CollUtil.isEqualList(existProtocolSet, protocolPrescriptionSnList)) {
                sameProtocolExistIds.add(prescriptionRecomEntity.getId());
            }
        }

        if (CollectionUtil.isNotEmpty(existList) && CollectionUtil.isNotEmpty(sameProtocolExistIds)) {
            List<Long> existIds = existList.stream().map(PrescriptionRecomEntity::getId).collect(Collectors.toList());
            List<PrescriptionRecomDetailEntity> detailEntities = prescriptionRecomDetailService.list(Wrappers.<PrescriptionRecomDetailEntity>lambdaQuery()
                    .in(PrescriptionRecomDetailEntity::getPrescriptionRecomId, existIds)
                    .eq(PrescriptionRecomDetailEntity::getDeleteFlag, 0));
            if (CollectionUtil.isNotEmpty(detailEntities)) {
                Map<Long, List<PrescriptionRecomDetailEntity>> map = detailEntities.stream().collect(Collectors.groupingBy(PrescriptionRecomDetailEntity::getPrescriptionRecomId));
                for (Long prescriptionRecommendId : map.keySet()) {
                    // 协定方相同的才进行下一步对比
                    if (!sameProtocolExistIds.contains(prescriptionRecommendId)) {
                        continue;
                    }

                    List<PrescriptionRecomDetailEntity> recomDetailEntities = map.get(prescriptionRecommendId);
                    if (areListsIdentical(recomDetailEntities, dto.getMedicines())) {
                        List<PrescriptionRecomEntity> recomEntities = existList.stream().filter(i -> i.getId().equals(prescriptionRecommendId)).collect(Collectors.toList());
                        if (CollectionUtil.isNotEmpty(recomEntities)) {
                            AssertUtils.notTrue(true, "已有相同推荐处方，处方名为：" + recomEntities.get(0).getName());
                        }
                    }
                }
            }
        }

    }

    /**
     * 获取传入的关联协定方编号
     * @param relationRequests
     * @return
     */
    private Set<String> getPrescriptionSnList(List<PrescriptionBusinessRelationRequest> relationRequests) {
        if (CollectionUtil.isEmpty(relationRequests)) {
            return new HashSet<>();
        }
        return relationRequests.stream().map(i -> i.getRelationBusinessCode() + "_" + i.getRelationNum()).collect(Collectors.toSet());
    }

    public static boolean areListsIdentical(List<PrescriptionRecomDetailEntity> recomDetailEntities, List<WesterMedicineSimpleInfo> medicines) {
        Set<CompositeKey> recomSet = recomDetailEntities.stream()
                .map(entity -> new CompositeKey(entity.getMedicineId(), entity.getMedicineNum()))
                .collect(Collectors.toSet());

        Set<CompositeKey> medicineSet = medicines.stream()
                .map(info -> new CompositeKey(info.getMedicineId(), info.getMedicineNum()))
                .collect(Collectors.toSet());

        // 检查两个集合是否相等
        return recomSet.equals(medicineSet);
    }

    public boolean systemAuditPrescriptionRecom(DrPrescriptionRecommendDTO dto, PrescriptionRecomAuditEntity audit) {

        // 1. 查询判断新特药总价是否符合  符合直接返回匹配成功 不需要计算包含关系
        if (newSpecialtyTotalPriceMatch(dto.getNewSpecialtyTotalPrice(), dto.getSkuInfos(), audit)) {
            return true;
        }

        // 2. 处理包含药品的逻辑    获取到所有包含匹配该药品列表的推荐处方药品  取医生类型的审核通过的未删除的   筛选出来后开始判断数量问题（数量问题数据库中不好处理） 还要判断协定方相同
        List<WesterMedicineSimpleInfo> medicines = dto.getMedicines();
        Set<Long> medicineIds = medicines.stream().map(WesterMedicineSimpleInfo::getMedicineId).collect(Collectors.toSet());
        List<PrescriptionRecomDetailEntity> detailEntities = prescriptionRecomDetailService.getMatchMedicinePrescriptionRecomDetails(medicineIds);

        return containAllMedicine(detailEntities, medicines, audit, dto.getPrescriptionBusinessRelationRequests());
    }

    private boolean newSpecialtyTotalPriceMatch(BigDecimal newSpecialtyTotalPrice, List<SkuBaseDetailInfoResponse> skuInfos, PrescriptionRecomAuditEntity audit) {
        if (newSpecialtyTotalPrice == null) {
            log.info("systemAuditPrescriptionRecom newSpecialtyTotalPriceMatch newSpecialtyTotalPrice is null, 新特药价格总计为空，匹配失败, newSpecialtyTotalPrice={}, skuInfos={}", newSpecialtyTotalPrice, skuInfos);
            audit.setAuditStatus(PrescriptionRecomStatusEnum.REFUSE.getVale());
            audit.setRemark("新特药总价为空 总价匹配失败 ");
            return false;
        }
        // 新特药总价大于设定值 默认600元  即60000分  返回匹配成功 并记录匹配过程
        if (newSpecialtyTotalPrice.compareTo(new BigDecimal(DEFAULT_NEW_SPECIAL_MAX_PRICE)) > 0) {
            log.info("systemAuditPrescriptionRecom  price match success 价格匹配成功 newSpecialtyTotalPrice={}, " +
                    "DEFAULT_NEW_SPECIAL_MAX_PRICE={},skuInfos={}", newSpecialtyTotalPrice, DEFAULT_NEW_SPECIAL_MAX_PRICE, skuInfos);
            audit.setAuditStatus(PrescriptionRecomStatusEnum.PASS.getVale());
            audit.setRemark("新特药总价匹配成功，newSpecialtyTotalPrice=" + newSpecialtyTotalPrice + ", 匹配值=" + DEFAULT_NEW_SPECIAL_MAX_PRICE);
            return true;
        }
        log.info("systemAuditPrescriptionRecom  price match fail 价格匹配失败 newSpecialtyTotalPrice={}, " +
                "DEFAULT_NEW_SPECIAL_MAX_PRICE={},skuInfos={}", newSpecialtyTotalPrice, DEFAULT_NEW_SPECIAL_MAX_PRICE, skuInfos);
        audit.setAuditStatus(PrescriptionRecomStatusEnum.REFUSE.getVale());
        audit.setRemark("新特药总价匹配失败，newSpecialtyTotalPrice=" + newSpecialtyTotalPrice + ", 匹配值=" + DEFAULT_NEW_SPECIAL_MAX_PRICE);
        return false;
    }

    private boolean containAllMedicine(List<PrescriptionRecomDetailEntity> detailEntities, List<WesterMedicineSimpleInfo> medicines,
                                       PrescriptionRecomAuditEntity audit, List<PrescriptionBusinessRelationRequest> protocolRelations) {
        if (CollectionUtil.isEmpty(medicines)) {
            // 如果被匹配的药品为空 匹配失败
            log.info("systemAuditPrescriptionRecom  medicine match false 匹配的药品为空不成功");
            audit.setAuditStatus(PrescriptionRecomStatusEnum.REFUSE.getVale());
            audit.setRemark((StrUtil.isEmpty(audit.getRemark()) ? "" : audit.getRemark()) + " 被匹配的药品为空 药品包含逻辑匹配失败");
            return false;
        }
        if (CollectionUtil.isEmpty(detailEntities)) {
            // 如果为空 说明没有药品种类包含的数据 匹配失败
            log.info("systemAuditPrescriptionRecom  medicine match fail 查询匹配药品为空 药品包含匹配不成功");
            audit.setAuditStatus(PrescriptionRecomStatusEnum.REFUSE.getVale());
            audit.setRemark((StrUtil.isEmpty(audit.getRemark()) ? "" : audit.getRemark()) + " 查询匹配药品为空 药品包含逻辑匹配失败");
            return false;
        }
        // 判断数量是否都大于
        Map<Long, List<PrescriptionRecomDetailEntity>> prescriptionRecomIdToDetailMap = detailEntities.stream()
                .collect(Collectors.groupingBy(PrescriptionRecomDetailEntity::getPrescriptionRecomId));
        // 处理每个匹配的推荐处方
        Set<Long> matchSuccessRecomIds = new HashSet<>();
        for (Long prescriptionRecommendId : prescriptionRecomIdToDetailMap.keySet()) {
            matchAndGetSuccessRecomIds(medicines, prescriptionRecomIdToDetailMap, matchSuccessRecomIds, prescriptionRecommendId);
        }
        // 药品及数量匹配成功后开始下一轮匹配  此时匹配到一个就结束
        if (CollectionUtil.isNotEmpty(matchSuccessRecomIds)) {
            // 获取参数中的协定方  拼接协定方编号_数量  作为key进行比对  先查询协定方  判断协定方一模一样  入参中的协定方idSet = protocolPrescriptionSnList, 和查询出的进行对比 找出完全相同的   只查部分字段
            Set<String> protocolPrescriptionSnList = getPrescriptionSnList(protocolRelations);
            List<PrescriptionRecomEntity> existList = prescriptionRecommendService.list(Wrappers.<PrescriptionRecomEntity>lambdaQuery()
                    .in(PrescriptionRecomEntity::getId, matchSuccessRecomIds)
                    .select(PrescriptionRecomEntity::getId, PrescriptionRecomEntity::getPrescriptionSn, PrescriptionRecomEntity::getName));
            Map<String, List<PrescriptionBusinessRelation>> relationMap = getPrescriptionSnToProtocolRelationsMap(existList);
            // 遍历查询到的数据 一个个对比
            for (PrescriptionRecomEntity prescriptionRecomEntity : existList) {
                Set<String> existProtocolSet = new HashSet<>();
                List<PrescriptionBusinessRelation> relation = relationMap.get(prescriptionRecomEntity.getPrescriptionSn());
                if (CollectionUtil.isNotEmpty(relation)) {
                    existProtocolSet = relation.stream().map(i -> i.getRelationBusinessCode() + "_" + i.getRelationNum()).collect(Collectors.toSet());
                }
                if (CollUtil.isEqualList(existProtocolSet, protocolPrescriptionSnList)) {
                    // 匹配到一个成功的即可  返回成功  记录日志
                    log.info("systemAuditPrescriptionRecom  medicine match success 药品包含匹配成功 匹配推荐处方ID prescriptionRecommendId={}", prescriptionRecomEntity.getId());
                    audit.setAuditStatus(PrescriptionRecomStatusEnum.PASS.getVale());
                    audit.setRemark((StrUtil.isEmpty(audit.getRemark()) ? "" : audit.getRemark()) + " 药品包含逻辑匹配成功, 匹配的推荐处方ID=" + prescriptionRecomEntity.getId());
                    return true;
                }
            }
        }
        log.info("systemAuditPrescriptionRecom  medicine match fail 药品数量匹配失败 药品包含匹配不成功 匹配推荐处方数量={}, 匹配推荐处方ID={}",
                prescriptionRecomIdToDetailMap.size(), prescriptionRecomIdToDetailMap.keySet());
        audit.setAuditStatus(PrescriptionRecomStatusEnum.REFUSE.getVale());
        audit.setRemark((StrUtil.isEmpty(audit.getRemark()) ? "" : audit.getRemark()) + " 数量匹配失败 药品包含逻辑匹配失败, 匹配推荐处方数量=" + prescriptionRecomIdToDetailMap.size());
        return false;
    }

    private void matchAndGetSuccessRecomIds(List<WesterMedicineSimpleInfo> medicines, Map<Long, List<PrescriptionRecomDetailEntity>> prescriptionRecomIdToDetailMap, Set<Long> matchSuccessRecomIds, Long prescriptionRecommendId) {
        List<PrescriptionRecomDetailEntity> recomDetailEntities = prescriptionRecomIdToDetailMap.get(prescriptionRecommendId);
//        Map<Long, List<PrescriptionRecomDetailEntity>> medicineIdToDetailMap = recomDetailEntities.stream()
//                .collect(Collectors.groupingBy(PrescriptionRecomDetailEntity::getMedicineId));

        Map<Long, List<WesterMedicineSimpleInfo>> medicineIdMap = medicines.stream()
                .collect(Collectors.groupingBy(WesterMedicineSimpleInfo::getMedicineId));

        boolean matchFlag = true;
        // 开始匹配每个药品的数量
        for (PrescriptionRecomDetailEntity detailEntity : recomDetailEntities) {
            List<WesterMedicineSimpleInfo> simpleInfos = medicineIdMap.get(detailEntity.getMedicineId());
            if (CollectionUtil.isEmpty(simpleInfos)) {
                // 没有数据  直接失败
                matchFlag = false;
                break;
            }
            if (detailEntity.getMedicineNum() > simpleInfos.get(0).getMedicineNum()) {
                // 传入的药品小于存量数据  也匹配失败
                matchFlag = false;
                break;
            }
        }
//        for (WesterMedicineSimpleInfo medicine : medicines) {
//            List<PrescriptionRecomDetailEntity> detail = medicineIdToDetailMap.get(medicine.getMedicineId());
//            if (CollectionUtil.isEmpty(detail)) {
//                // 没有数据  直接失败
//                matchFlag = false;
//                break;
//            }
//            if (medicine.getMedicineNum() < detail.get(0).getMedicineNum()) {
//                // 传入的药品小于存量数据  也匹配失败
//                matchFlag = false;
//                break;
//            }
//        }
        if (matchFlag) {
            // 记录西药匹配成功的ID，用于接下来下一轮协定方的匹配
            matchSuccessRecomIds.add(prescriptionRecommendId);
        }
    }

    private Map<String, List<PrescriptionBusinessRelation>> getPrescriptionSnToProtocolRelationsMap(List<PrescriptionRecomEntity> existList) {
        List<String> prescriptionSnList = existList.stream().map(PrescriptionRecomEntity::getPrescriptionSn).collect(Collectors.toList());
        List<PrescriptionBusinessRelation> relations = prescriptionBusinessRelationService.listByPrescriptionSnList(prescriptionSnList);
        return relations.stream().collect(Collectors.groupingBy(PrescriptionBusinessRelation::getBusinessCode));
    }


    /**
     * 根据推荐处方笺编号查询有效率
     * @param prescriptionSn
     * @return
     */
    public String getEffectivenessByPrescriptionSn(String prescriptionSn) {
        if (StrUtil.isEmpty(prescriptionSn)) {
            return "";
        }
        Set<String> prescriptionSnList = new HashSet<>();
        prescriptionSnList.add(prescriptionSn);
        List<PrescriptionEffectivenessDTO> prescriptionEffectivenessDTOS = cmsFeignClient.getPrescriptionEffectivenessRateByPrescriptionSn(prescriptionSnList);
        Map<String, PrescriptionEffectivenessDTO> prescriptionEffectivenessDTOMap = Optional.ofNullable(prescriptionEffectivenessDTOS).orElse(Collections.emptyList())
                .stream().collect(Collectors.toMap(PrescriptionEffectivenessDTO::getPrescriptionSn, dto -> dto, (v1, v2) -> v1));

        PrescriptionEffectivenessDTO dto = prescriptionEffectivenessDTOMap.get(prescriptionSn);
        return Objects.isNull(dto) ? "" : dto.getEffectiveRate();
    }

    public Integer getDoctorUseNum(Long prescriptionRecomId, Integer baseDoctorUseNum) {
        // 等于查询开具的处方数+基数
        Integer selectNum = 0;
        if (prescriptionRecomId != null) {
            selectNum = drMedicationRecomMapper.getPresRecomDoctorUseNumById(prescriptionRecomId);
            if (selectNum == null) {
                selectNum = 0;
            }
        }
        if (baseDoctorUseNum == null) {
            baseDoctorUseNum = 0;
        }
        return baseDoctorUseNum + selectNum;
    }


    public Integer getDoctorUseNumProtocol(String prescriptionSn, Integer baseDoctorUseNum) {
        // 等于查询开具的处方数+基数
        Integer selectNum = 0;
        if (StrUtil.isNotEmpty(prescriptionSn)) {
            selectNum = drMedicationRecomMapper.getDoctorUseNumProtocolByPrescriptionSn(prescriptionSn);
        }
        if (baseDoctorUseNum == null) {
            baseDoctorUseNum = 0;
        }
        return baseDoctorUseNum + selectNum;
    }

    public Integer getDoctorUseNumProtocolByMap(Integer doctorUseNumProtocol, Integer baseDoctorUseNum) {
        // 等于查询开具的处方数+基数
        if (doctorUseNumProtocol == null) {
            doctorUseNumProtocol = 0;
        }
        if (baseDoctorUseNum == null) {
            baseDoctorUseNum = 0;
        }
        return baseDoctorUseNum + doctorUseNumProtocol;
    }

    public List<Long> transToDiagnosisIdList(PrescriptionRecommendSumQueryVO queryVO) {
        List<Diagnosis> diagnoses = queryVO.getDiagnoses();

        List<Long> diagnosisIdList = new ArrayList<>(diagnoses.size());
        if (CollectionUtils.isNotEmpty(diagnoses)) {
            for (Diagnosis diagnosis : diagnoses) {
                BeanValidatorUtil.check(diagnosis);
            }
            // 升级了最新的icd10诊断，由于之前是按照id查询，现在需要按照新老版本的id查询一起进行查询
            Set<String> allDiagnosesList = diagnoses.stream().filter(i-> Objects.equals(i.getDiagnosisType(),1)).map(Diagnosis::getName).collect(Collectors.toSet());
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
        return diagnosisIdList;
    }

    public void saveOrUpdateEffectiveRate(Long prescriptionRecomId, String prescriptionSn) {
        SaveOrUpdateEffectiveRateRequest request = new SaveOrUpdateEffectiveRateRequest();
        request.setPresRecomId(prescriptionRecomId)
                .setPrescriptionSn(prescriptionSn)
                .setEffectiveValueSwitch(0)
                .setEffectiveDoctorShowSwitch(0)
                .setCustomEfficiency(new BigDecimal(0))
                .setPrescriptionBusinessType(PrescriptionRecommendConstant.BUSINESS_TYPE_RECOM);
        cmsFeignClient.saveOrUpdateEffectiveRate(request);
    }

    /**
     * 定义一个复合键类，用于存储medicineId和medicineNum
     */
    private static class CompositeKey {
        private final Long medicineId;
        private final int medicineNum;

        public CompositeKey(Long medicineId, int medicineNum) {
            this.medicineId = medicineId;
            this.medicineNum = medicineNum;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            CompositeKey that = (CompositeKey) o;
            return medicineNum == that.medicineNum && medicineId.equals(that.medicineId);
        }

        @Override
        public int hashCode() {
            return medicineId.hashCode() ^ medicineNum;
        }
    }

    public Integer cmsUsageJsonInit(UsageJsonInit usageJsonInit) {
        log.info("处理推荐处方历史数据开始 入参cmsUsageJsonInit usageJsonInit = {}", usageJsonInit);
        List<Long> prescriptionRecomIds = usageJsonInit.getPrescriptionRecomIds();
        if (CollectionUtil.isEmpty(prescriptionRecomIds)) {
            // 未传参数则查询所有 需要处理的数据
            List<PrescriptionRecomEntity> list = prescriptionRecommendService.list(Wrappers.<PrescriptionRecomEntity>lambdaQuery()
                    .eq(PrescriptionRecomEntity::getPrescriptionSource, 1)
                    .select(PrescriptionRecomEntity::getId));
            prescriptionRecomIds = list.stream().map(PrescriptionRecomEntity::getId).collect(Collectors.toList());
        }

        log.info("处理推荐处方历史数据 cmsUsageJsonInit prescriptionRecomIds.size={}, prescriptionRecomIds={}", prescriptionRecomIds.size(), prescriptionRecomIds);

        List<PrescriptionRecomDetailEntity> recomDetails = prescriptionRecomDetailService.getByPrescriptionRecomIds(prescriptionRecomIds);
        List<PrescriptionRecomDetailEntity> toSupplementDetails = recomDetails.stream().filter(i -> StrUtil.isEmpty(i.getUsagesJson()) && i.getRecomType() == 1).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(toSupplementDetails)) {
            log.info("处理推荐处方历史数据 没有需要处理的数据");
            return 0;
        }
        Set<Long> toSupplementRecomIds = toSupplementDetails.stream().map(PrescriptionRecomDetailEntity::getPrescriptionRecomId).collect(Collectors.toSet());
        log.info("处理推荐处方历史数据 开始处理toSupplementRecomIds.size={}. toSupplementRecomIds={}", toSupplementRecomIds.size(), toSupplementRecomIds);


        // 先按agency分组 分组处理
        Map<Integer, List<PrescriptionRecomDetailEntity>> agencyPrescriptionRecomDetailMap = toSupplementDetails.stream()
                .collect(Collectors.groupingBy(PrescriptionRecomDetailEntity::getAgencyId));

        List<PrescriptionRecomDetailEntity> toUpdateDetails = new ArrayList<>();
        Set<Long> errorDetailIds = new HashSet<>();
        Set<Long> errorPrescriptionRecomIds = new HashSet<>();
        Set<Long> errorMedicineIds = new HashSet<>();
        agencyPrescriptionRecomDetailMap.forEach((agencyId, detailList) -> {
            log.info("处理推荐处方历史数据 开始处理agency={}的数据，detailList.size={}", agencyId, detailList.size());
            List<RecommendSkuInfo> recommendSkuInfoList = Lists.newArrayList();
            for (PrescriptionRecomDetailEntity detail : detailList) {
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

            for (PrescriptionRecomDetailEntity detail : detailList) {
                RecommendSkuBO recommendSkuBO = recommendSkuMap.get(detail.getMedicineId());
                if (recommendSkuBO == null) {
                    log.error("处理推荐处方历史数据 异常数据 detailId={}, medicineId={}", detail.getId(), detail.getMedicineId());
                    errorPrescriptionRecomIds.add(detail.getPrescriptionRecomId());
                    errorDetailIds.add(detail.getId());
                    errorMedicineIds.add(detail.getMedicineId());
                    continue;
                }
                String usagesJson = buildUsagesJsonByRecommendSkuBO(recommendSkuBO, detail);
                if (StrUtil.isEmpty(usagesJson)) {
                    log.error("处理推荐处方历史数据 异常数据 拼接用法用量失败 detailId={}, medicineId={}, recommendSkuBO={}", detail.getId(), detail.getMedicineId(), recommendSkuBO);
                    errorPrescriptionRecomIds.add(detail.getPrescriptionRecomId());
                    errorDetailIds.add(detail.getId());
                    errorMedicineIds.add(detail.getMedicineId());
                    continue;
                }
                detail.setUsagesJson(usagesJson);
                toUpdateDetails.add(detail);
            }
        });

        if (CollectionUtil.isEmpty(toUpdateDetails)) {
            log.info("处理推荐处方历史数据 筛选后没有需要更新的数据 toUpdateDetails.size=0");
            return 0;
        }
        Set<Long> finalUpdatePrescriptionRecomIds = toUpdateDetails.stream().map(PrescriptionRecomDetailEntity::getPrescriptionRecomId).collect(Collectors.toSet());
        log.info("处理推荐处方历史数据 开始更新数据 成功处理推荐处方数={}, 成功更新推荐处方详情数={}, finalUpdatePrescriptionRecomIds={}",finalUpdatePrescriptionRecomIds, toUpdateDetails.size(), finalUpdatePrescriptionRecomIds);
        if (usageJsonInit.getCheckFlag() == 1) {
            log.info("处理推荐处方历史数据 checkFlag =1 暂不处理数据");
        } else {
            log.info("处理推荐处方历史数据 checkFlag = 0 开始处理");
            prescriptionRecomDetailService.updateBatchById(toUpdateDetails);
        }
        log.info("处理推荐处方历史数据 结束更新数据  处理完成, 异常数据 errorPrescriptionRecomIds.size={}, detailId.size={}, errorMedicineIds.size={},errorPrescriptionRecomIds={}, detailIds={}, errorMedicineIds={}",errorPrescriptionRecomIds.size(), errorDetailIds.size(), errorMedicineIds.size(),errorPrescriptionRecomIds, errorDetailIds, errorMedicineIds);

        return finalUpdatePrescriptionRecomIds.size();
    }

    @Transactional
    public String transPlatformToDoctor(TransPlatformToDoctorInit transPlatformToDoctorInit) {
        log.info("处理推荐处方历史数据开始 入参个数={}, 入参 transPlatformToDoctor transPlatformToDoctorInit = {}", transPlatformToDoctorInit.getPrescriptionRecomIds().size(), transPlatformToDoctorInit);

        List<Long> prescriptionRecomIds = transPlatformToDoctorInit.getPrescriptionRecomIds();
        AssertUtils.notTrue(CollectionUtil.isEmpty(prescriptionRecomIds), "处理推荐处方历史数据 传入的参数为空");

        // 校验传入的参数是否符合要求  并最终确认需要处理的推荐处方id列表  校验标准：1. prescription_source 为1 平台类型 2. effective = 1  3. invalid = 0  4. self_recommend_doctor_info.size > 0
        List<PrescriptionRecomEntity> prescriptionRecomEntities = prescriptionRecommendService.listByIds(prescriptionRecomIds);
        AssertUtils.notTrue(CollectionUtil.isEmpty(prescriptionRecomEntities), "处理推荐处方历史数据 传入的推荐处方不存在");
        AssertUtils.notTrue(prescriptionRecomEntities.size() != prescriptionRecomIds.size(), "处理推荐处方历史数据 传入的推荐处方id列表与推荐处方数量不一致");
        for (PrescriptionRecomEntity prescriptionRecomEntity : prescriptionRecomEntities) {
            AssertUtils.notTrue(prescriptionRecomEntity.getPrescriptionSource() != 1, "处理推荐处方历史数据 传入的推荐处方不是平台类型， prescriptionRecomId=" + prescriptionRecomEntity.getId());
            AssertUtils.notTrue(prescriptionRecomEntity.getEffective() != 1, "处理推荐处方历史数据 传入的推荐处方未生效， prescriptionRecomId=" + prescriptionRecomEntity.getId());
            AssertUtils.notTrue(prescriptionRecomEntity.getInvalid() != 0, "处理推荐处方历史数据 传入的推荐处方已作废， prescriptionRecomId=" + prescriptionRecomEntity.getId());
            String selfRecommendDoctorInfoStr = prescriptionRecomEntity.getSelfRecommendDoctorInfo();
            List<Long> selfRecommendDoctorInfo = StrUtil.isEmpty(selfRecommendDoctorInfoStr) ? new ArrayList<>() : JSONUtil.toList(selfRecommendDoctorInfoStr, Long.class);
            AssertUtils.notTrue(CollectionUtil.isEmpty(selfRecommendDoctorInfo), "处理推荐处方历史数据 传入的推荐处方未关联医生， prescriptionRecomId=" + prescriptionRecomEntity.getId());
        }

        // 开始批量处理数据
        // 处理过程：1 查询推荐处方详情  2 查询诊断详情 3 查询关联协定方
        Set<String> prescriptionSns = prescriptionRecomEntities.stream().map(PrescriptionRecomEntity::getPrescriptionSn).collect(Collectors.toSet());
        List<PrescriptionRecomDetailEntity> detailsAll = prescriptionRecomDetailService.getByPrescriptionRecomIds(prescriptionRecomIds);
        List<PrescriptionRecomDiagnosisEntity> diagnosisAll = prescriptionRecomDiagnosisService.getByPrescriptionRecomIds(prescriptionRecomIds);
        List<PrescriptionBusinessRelation> relationsAll = prescriptionBusinessRelationService.getByPrescriptionSns(prescriptionSns);

        Map<Long, List<PrescriptionRecomDetailEntity>> detailMap = detailsAll.stream().collect(Collectors.groupingBy(PrescriptionRecomDetailEntity::getPrescriptionRecomId));
        Map<Long, List<PrescriptionRecomDiagnosisEntity>> diagnosisMap = diagnosisAll.stream().collect(Collectors.groupingBy(PrescriptionRecomDiagnosisEntity::getPrescriptionRecomId));
        Map<String, List<PrescriptionBusinessRelation>> relationsMap = relationsAll.stream().collect(Collectors.groupingBy(PrescriptionBusinessRelation::getBusinessCode));

        // 复制为新的集合
        int count = transPlatformToDoctorInit.getCount() == null ? 5001 : transPlatformToDoctorInit.getCount();
        int successCount = 0;
        for (PrescriptionRecomEntity entity : prescriptionRecomEntities) {
            // 将 JSON List String 转为 List
            List<Long> ucDoctorIds = JSONUtil.toList(entity.getSelfRecommendDoctorInfo(), Long.class);
            List<DoctorVO> doctorVOS = doctorFacadePlus.selectByDoctorUcIdList(ucDoctorIds);
            AssertUtils.notTrue(CollectionUtil.isEmpty(doctorVOS), "查询医生信息失败");
            // 按ucUserId分组 如果有多个 取第一个
            Map<Long, DoctorVO> doctorVOMap = doctorVOS.stream().collect(Collectors.toMap(DoctorVO::getUcUserId, v -> v, (v1, v2) -> v1));

            for (Long ucDoctorId : ucDoctorIds) {
                Long doctorId = doctorVOMap.get(ucDoctorId).getId();
                PrescriptionRecomEntity recom = BeanMapper.map(entity, PrescriptionRecomEntity.class);
                String prescriptionSn = this.generateCombinedProductCode();
                recom.setDoctorId(doctorId);
                recom.setPrescriptionSource(2);
                recom.setSelfRecommendDoctorInfo("[]");
                recom.setName(recom.getName().replaceAll("[0-9]", "") + count++);
                recom.setId(null);
                recom.setPrescriptionSn(prescriptionSn);
                recom.setChangedBy("999998");
                recom.setCreatedBy("999998");
                // 先设置为逻辑删除
                recom.setDelFlag(1);
                prescriptionRecommendService.save(recom);

                // 保存推荐处方详情
                copyAndSaveDetails(detailMap.get(entity.getId()), recom);

                // 保存诊断详情
                copyAndSaveDiagnosises(diagnosisMap.get(entity.getId()), recom);

                // 保存协定方的关联信息  prescriptionSn
                copyAndSaveRelations(relationsAll, relationsMap, entity, prescriptionSn);
                successCount++;
            }
        }

        log.info("处理推荐处方历史数据结束 是否处理 = {}", transPlatformToDoctorInit.getCheckFlag() == 0);
        AssertUtils.notTrue(transPlatformToDoctorInit.getCheckFlag() == 1, "不入库，直接回滚");
        String msg = "处理结果：已处理平台推荐处方数量=" + prescriptionRecomEntities.size() + "，处理成功总数量=" + successCount + "，count=" + count;
        return msg;
    }

    private void copyAndSaveDetails(List<PrescriptionRecomDetailEntity> details, PrescriptionRecomEntity recom) {
        if (CollectionUtil.isNotEmpty(details)) {
            List<PrescriptionRecomDetailEntity> detailNewList = new ArrayList<>();
            for (PrescriptionRecomDetailEntity detail : details) {
                PrescriptionRecomDetailEntity detailNew = BeanMapper.map(detail, PrescriptionRecomDetailEntity.class);
                detailNew.setId(null);
                detailNew.setPrescriptionRecomId(recom.getId());
                detailNew.setChangedBy("999998");
                detailNew.setCreatedBy("999998");
                detailNewList.add(detailNew);
            }
            prescriptionRecomDetailService.saveBatch(detailNewList);
        }
    }

    private void copyAndSaveDiagnosises(List<PrescriptionRecomDiagnosisEntity> diagnosisEntities, PrescriptionRecomEntity recom) {
        if (CollectionUtil.isNotEmpty(diagnosisEntities)) {
            List<PrescriptionRecomDiagnosisEntity> diagnosisNewList = new ArrayList<>();
            for (PrescriptionRecomDiagnosisEntity diagnosis : diagnosisEntities) {
                PrescriptionRecomDiagnosisEntity diagnosisNew = BeanMapper.map(diagnosis, PrescriptionRecomDiagnosisEntity.class);
                diagnosisNew.setId(null);
                diagnosisNew.setPrescriptionRecomId(recom.getId());
                diagnosisNew.setChangedBy("999998");
                diagnosisNew.setCreatedBy("999998");
                diagnosisNewList.add(diagnosisNew);
            }
            prescriptionRecomDiagnosisService.saveBatch(diagnosisNewList);
        }
    }

    private void copyAndSaveRelations(List<PrescriptionBusinessRelation> relationsAll, Map<String, List<PrescriptionBusinessRelation>> relationsMap, PrescriptionRecomEntity entity, String prescriptionSn) {
        if (CollectionUtil.isNotEmpty(relationsAll)) {
            List<PrescriptionBusinessRelation> prescriptionBusinessRelations = relationsMap.get(entity.getPrescriptionSn());
            if (CollectionUtil.isNotEmpty(prescriptionBusinessRelations)) {
                List<PrescriptionBusinessRelation> relations = new ArrayList<>();
                for (PrescriptionBusinessRelation request : prescriptionBusinessRelations) {
                    PrescriptionBusinessRelation relation = BeanMapper.map(request, PrescriptionBusinessRelation.class);
                    relation.setId(null);
                    relation.setBusinessCode(prescriptionSn);
                    relation.setChangedBy(999998L);
                    relation.setCreatedBy(999998L);
                    relations.add(relation);
                }
                prescriptionBusinessRelationService.saveBatch(relations);
            }
        }
    }

    private String buildUsagesJsonByRecommendSkuBO(RecommendSkuBO recommendSkuBO, PrescriptionRecomDetailEntity detail) {

        String usages = generateUsages(recommendSkuBO, detail.getMedicineCycle(), detail.getMedicineCycleUnit());
        if (StrUtil.isEmpty(usages)) {
            return StrUtil.EMPTY;
        }
        PrescriptionRecomUsageBO usagesEntity = new PrescriptionRecomUsageBO()
                .setUsages(usages)
                .setDosageCount(recommendSkuBO.getDosageCount())
                .setDosageCycle(recommendSkuBO.getDosageCycle().toString())
                .setDosageCycleUnit(recommendSkuBO.getDosageCycleUnit())
                .setDrugCycle(detail.getMedicineCycle().toString())
                .setDrugCycleUnit(detail.getMedicineCycleUnit())
                .setEachDosageCount(recommendSkuBO.getEachDosageCount())
                .setQuantityUnit(recommendSkuBO.getQuantityUnit())
                // .setUsageFullName(detail.get)
                .setUsageMethod(recommendSkuBO.getUsageMethod())
                .setUsageTime(recommendSkuBO.getUsageTime())
                .setEachDoseUnit(recommendSkuBO.getEachDoseUnit());
        return JSONUtil.toJsonStr(usagesEntity);
    }

    private String generateUsages(RecommendSkuBO recommendSkuBO, Double medicineCycle, String medicineCycleUnit) {
        //用法用量拼接
        StringBuilder sb = new StringBuilder();
        if (recommendSkuBO.getDosageCycleUnit() == null
                || recommendSkuBO.getDosageCycle() == null
                || recommendSkuBO.getDosageCount() == null
                || recommendSkuBO.getEachDosageCount() == null
                || recommendSkuBO.getEachDoseUnit() == null
                || recommendSkuBO.getUsageTime() == null
                || recommendSkuBO.getUsageMethod() == null) {
            return "";
        }
        if (StrUtil.isNotEmpty(recommendSkuBO.getUsages())) {
            sb.append(recommendSkuBO.getUsages());
            return sb.toString();
        } else {
            if (!"隔日".equals(recommendSkuBO.getDosageCycleUnit())) {
                sb.append("每");
            }
            if (!"1d".equals(recommendSkuBO.getDosageCycle())) {
                sb.append(RecomBizUtil.subZeroAndDot(recommendSkuBO.getDosageCycle().toString()));
            }
            sb.append(recommendSkuBO.getDosageCycleUnit());
            sb.append(recommendSkuBO.getDosageCount());
            sb.append("次");
        }
        sb.append("，");
        sb.append("每次" + recommendSkuBO.getEachDosageCount() + recommendSkuBO.getEachDoseUnit() + "，");
        sb.append(recommendSkuBO.getUsageTime() + recommendSkuBO.getUsageMethod() + "，");
        sb.append("疗程" + RecomBizUtil.subZeroAndDot(medicineCycle.toString()) + medicineCycleUnit);
        return sb.toString();
    }
}
