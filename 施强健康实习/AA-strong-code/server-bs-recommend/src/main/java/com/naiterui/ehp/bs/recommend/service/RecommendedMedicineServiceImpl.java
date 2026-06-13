package com.naiterui.ehp.bs.recommend.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.enums.PrescriptionBusinessTypeEnum;
import com.drstrong.health.common.enums.PrescriptionRelationBusinessTypeEnum;
import com.drstrong.health.common.enums.RecomTypeEnum;
import com.drstrong.health.common.enums.RecommendPrescriptionBussinessTypeEnum;
import com.drstrong.health.common.request.QueryrPrescriptionListReq;
import com.drstrong.health.common.vo.prescription.MedicineUsageDetailVO;
import com.drstrong.health.common.vo.prescription.PrescriptionRecommendedDetailVO;
import com.drstrong.health.common.vo.prescription.PrescriptionRecommendedVO;
import com.drstrong.health.common.web.RequestContextHolderUtil;
import com.drstrong.health.product.enums.ActivityStatusEnum;
import com.drstrong.health.product.model.dto.product.MedicineDetailInfoVO;
import com.drstrong.health.product.model.dto.product.PackageDetailResponse;
import com.drstrong.health.product.model.dto.product.RecommendedPackageVO;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.product.model.enums.UpOffEnum;
import com.drstrong.health.product.model.request.product.*;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.biz.VersionUtil;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionBusinessRelation;
import com.naiterui.ehp.bs.recommend.controller.request.ImportPrescriptionRequest;
import com.naiterui.ehp.bs.recommend.mall.MallServicePlus;
import com.naiterui.ehp.bs.recommend.remote.IDoctorFeignClient;
import com.naiterui.ehp.bs.recommend.util.BigDecimalUtil;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import com.naiterui.ehp.bs.recommend.vo.recom.Sku;
import com.naiterui.ehp.bs.recommend.vo.recom.req.PrescriptionRecommendSumQueryVO;
import com.naiterui.ehp.bs.recommend.vo.recom.res.PrescriptionVO;
import com.naiterui.ehp.bs.recommend.vo.recom.res.RecommendPrescriptionVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author huangpeng
 * @description 推荐套餐服务实现类
 * @since 2024/7/24
 */
@Service
@Slf4j
public class RecommendedMedicineServiceImpl implements RecommendedMedicineService {

    @Resource
    private IDoctorFeignClient doctorFeignClient;

    @Resource
    private MallServicePlus mallServicePlus;

    @Value("${recommended.package.version.check:4.3.8}")
    private String recommendedPackageVersionCheck;

    /**
     * 版本检查(客户端版本过低搜索不出推荐套餐)
     *
     * @return
     */
    @Override
    public Boolean checkVesion() {
        String version = RequestContextHolderUtil.getRequest().getHeader("_v");
        return VersionUtil.compareVersion(recommendedPackageVersionCheck, version) <= 0;
    }

    /**
     * 获取推荐药品明细
     *
     * @param businessType
     * @return
     */
    @Override
    public PrescriptionRecommendedDetailVO recommendedPrescriptionDetail(Integer businessType, String prescriptionSn, Integer quantity, PrescriptionBusinessRelation.UsageDosage usageDosage) {
        if (businessType.equals(PrescriptionRelationBusinessTypeEnum.PACKAGE.getValue())) {
            List<PackageDetailResponse> packageDetailInfoList = mallServicePlus.getPackageDetailInfoList(PackageDetailReq.builder().allowQueryLabelInfo(Boolean.FALSE).packageCodeList(Lists.newArrayList(prescriptionSn)).build());
            if (CollectionUtil.isEmpty(packageDetailInfoList)) {
                log.warn("活动套餐不存在,prescriptionSn:{}", prescriptionSn);
                return null;
            }
            PackageDetailResponse packageDetailResponse = packageDetailInfoList.iterator().next();
            if (!ActivityStatusEnum.UNDER_WAY.getCode().equals(packageDetailResponse.getStatus())) {
                log.warn("活动套餐已下架,prescriptionSn:{}", prescriptionSn);
                return null;
            }
            PackageDetailResponse.PackageSkuInfo packageSkuInfo = packageDetailResponse.getPackageSkuInfo();
            MedicineDetailReq req = MedicineDetailReq.builder()
                    .recommendSkuInfoList(Lists.newArrayList(RecommendSkuInfo.builder().skuCode(packageSkuInfo.getSkuCode()).build()))
                    .needQueryUsage(Boolean.TRUE)
                    .allowQueryLabelInfo(Boolean.TRUE)
                    .build();
            List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(req);
            List<PrescriptionRecommendedDetailVO.RecommendedDetailVO> recommendedDetailVOList = Lists.newArrayList();
            if (CollectionUtil.isNotEmpty(medicineDetailInfoVOS)) {
                MedicineDetailInfoVO detailInfoVO = medicineDetailInfoVOS.iterator().next();
                MedicineUsageDetailVO medicineUsageDetailVO = Objects.nonNull(detailInfoVO.getUsageDetailVO()) ? BeanUtil.copyProperties(detailInfoVO.getUsageDetailVO(), MedicineUsageDetailVO.class) : null;
                if (Objects.nonNull(usageDosage) && Objects.nonNull(medicineUsageDetailVO)) {
                    medicineUsageDetailVO.setMedicationCycle(usageDosage.getCycle().intValue());
                    medicineUsageDetailVO.setMedicationCycleUnit(usageDosage.getCycleUnit());
                }
                PrescriptionRecommendedDetailVO.RecommendedDetailVO recommendedDetailVO = PrescriptionRecommendedDetailVO.RecommendedDetailVO.builder()
                        .skuId(detailInfoVO.getSkuId())
                        .skuCode(detailInfoVO.getSkuCode())
                        .skuName(detailInfoVO.getSkuName())
                        .quantity(packageSkuInfo.getAmount())
                        .price(BigDecimalUtil.F2Y(packageSkuInfo.getPreferentialPrice()))
                        .productType(detailInfoVO.getSkuType())
                        .usageDetailVO(Objects.nonNull(detailInfoVO.getUsageDetailVO()) ? BeanUtil.copyProperties(detailInfoVO.getUsageDetailVO(), MedicineUsageDetailVO.class) : null)
                        .skuLabelInfoVOList(CollectionUtils.isNotEmpty(detailInfoVO.getSkuLabelInfoVOList()) ? BeanUtil.copyToList(detailInfoVO.getSkuLabelInfoVOList(), com.drstrong.health.common.vo.prescription.SkuLabelInfoVO.class) : null)
                        .usageInfo(getUsageInfo(medicineUsageDetailVO, usageDosage, packageSkuInfo.getAmount()))
                        .imageUrl(detailInfoVO.getImageUrl())
                        .build();
                if (ObjectUtil.isNotEmpty(recommendedDetailVO.getUsageDetailVO()) && ObjectUtil.isNotEmpty(recommendedDetailVO.getUsageDetailVO().getMedicationCycle())) {
                    recommendedDetailVO.getUsageDetailVO().setMedicationCycle(recommendedDetailVO.getUsageDetailVO().getMedicationCycle() * packageSkuInfo.getAmount());
                }
                recommendedDetailVOList.add(recommendedDetailVO);
            }
            return PrescriptionRecommendedDetailVO.builder()
                    .businessName(packageDetailResponse.getPackageName())
                    .businessCode(packageDetailResponse.getPackageCode())
                    .prescriptionBusinessType(PrescriptionRelationBusinessTypeEnum.PACKAGE.getValue())
                    .price(BigDecimalUtil.F2Y(packageDetailResponse.getPackagePrice()))
                    .totalPrice(BigDecimalUtil.F2Y(packageDetailResponse.getPackagePrice()))
                    .recommendedDetailVOList(recommendedDetailVOList)
                    .agencyId(packageDetailResponse.getPackageSkuInfo().getAgencyId().intValue())
                    .build();
        }
        if (businessType.equals(PrescriptionRelationBusinessTypeEnum.HEALTH_PRODUCTS.getValue()) || businessType.equals(PrescriptionRelationBusinessTypeEnum.SINGLE_DRUG.getValue())) {
            MedicineDetailReq req = MedicineDetailReq.builder()
                    .recommendSkuInfoList(Lists.newArrayList(RecommendSkuInfo.builder().skuCode(prescriptionSn).build()))
                    .needQueryUsage(Boolean.TRUE)
                    .allowQueryLabelInfo(Boolean.TRUE)
                    .build();
            List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(req);
            List<PrescriptionRecommendedDetailVO.RecommendedDetailVO> recommendedDetailVOList = Lists.newArrayList();
            MedicineDetailInfoVO detailInfoVO = null;
            if (CollectionUtil.isNotEmpty(medicineDetailInfoVOS)) {
                detailInfoVO = medicineDetailInfoVOS.iterator().next();
                MedicineUsageDetailVO medicineUsageDetailVO = Objects.nonNull(detailInfoVO.getUsageDetailVO()) ? BeanUtil.copyProperties(detailInfoVO.getUsageDetailVO(), MedicineUsageDetailVO.class) : null;
                if (Objects.nonNull(usageDosage) && Objects.nonNull(medicineUsageDetailVO)) {
                    medicineUsageDetailVO.setMedicationCycle(usageDosage.getCycle().intValue());
                    medicineUsageDetailVO.setMedicationCycleUnit(usageDosage.getCycleUnit());
                }
                PrescriptionRecommendedDetailVO.RecommendedDetailVO recommendedDetailVO = PrescriptionRecommendedDetailVO.RecommendedDetailVO.builder()
                        .skuId(detailInfoVO.getSkuId())
                        .skuCode(detailInfoVO.getSkuCode())
                        .skuName(detailInfoVO.getSkuName())
                        .price(BigDecimalUtil.F2Y(detailInfoVO.getPrice()))
                        .productType(detailInfoVO.getSkuType())
                        .usageDetailVO(medicineUsageDetailVO)
                        .skuLabelInfoVOList(CollectionUtils.isNotEmpty(detailInfoVO.getSkuLabelInfoVOList()) ? BeanUtil.copyToList(detailInfoVO.getSkuLabelInfoVOList(), com.drstrong.health.common.vo.prescription.SkuLabelInfoVO.class) : null)
                        .usageInfo(getUsageInfo(medicineUsageDetailVO, usageDosage, quantity))
                        .imageUrl(detailInfoVO.getImageUrl())
                        .build();
                recommendedDetailVOList.add(recommendedDetailVO);
            }
            if (Objects.nonNull(detailInfoVO)) {
                return PrescriptionRecommendedDetailVO.builder()
                        .businessName(detailInfoVO.getSkuName())
                        .businessCode(detailInfoVO.getSkuCode())
                        .prescriptionBusinessType(businessType)
                        .price(BigDecimalUtil.F2Y(detailInfoVO.getPrice()))
                        .totalPrice(BigDecimalUtil.F2Y(detailInfoVO.getPrice() * quantity))
                        .recommendedDetailVOList(recommendedDetailVOList)
                        .agencyId(detailInfoVO.getAgencyId().intValue())
                        .recommendedAmount(quantity)
                        .build();
            }
        }
        return null;
    }

    /**
     * 用法用量拼接
     *
     * @param medicineUsageEntity
     * @return
     */
    @Override
    public String getUsageInfo(MedicineUsageDetailVO medicineUsageEntity, PrescriptionBusinessRelation.UsageDosage usageDosage, Integer count) {
        if (Objects.isNull(medicineUsageEntity)) {
            return CharSequenceUtil.EMPTY;
        }
        if (Objects.nonNull(count)) {
            medicineUsageEntity.setMedicationCycle(medicineUsageEntity.getMedicationCycle() * count);
        }
        StringBuilder str = new StringBuilder();
        if (medicineUsageEntity.getDosageCycleUnit().equals("需要时") || medicineUsageEntity.getDosageCycleUnit().equals("必要时")) {
            str.append(medicineUsageEntity.getDosageCycleUnit());
        } else {
            if (medicineUsageEntity.getDosageCycleUnit().equals("隔日")) {
                str.append(medicineUsageEntity.getDosageCycleUnit()).append(medicineUsageEntity.getDosageCount()).append("次");
            } else {
                str.append("每");
                if (medicineUsageEntity.getDosageCycle() == 1) {
                    str.append(medicineUsageEntity.getDosageCycleUnit()).append(medicineUsageEntity.getDosageCount()).append("次");
                } else {
                    str.append(medicineUsageEntity.getDosageCycle()).append(medicineUsageEntity.getDosageCycleUnit()).append(medicineUsageEntity.getDosageCount()).append("次");
                }
            }
        }
        str.append("，").append("每次").append(medicineUsageEntity.getEachDosageCount()).append(medicineUsageEntity.getEachDoseUnit()).append("，").append(medicineUsageEntity.getUsageTime()).append(medicineUsageEntity.getUsageMethod());
        if (Objects.nonNull(usageDosage)) {
            str.append("，").append("疗程").append(usageDosage.getCycle().intValue()).append(usageDosage.getCycleUnit());
        }
        if (Objects.isNull(usageDosage) && medicineUsageEntity.getMedicationCycle() > 0) {
            str.append("，").append("疗程").append(medicineUsageEntity.getMedicationCycle()).append("天");
        }
        return str.toString();
    }

    /**
     * 校验推荐药品状态
     *
     * @param businessType
     * @param prescriptionSn
     */
    @Override
    public void checkUsePrescription(Integer businessType, String prescriptionSn) {
        if (businessType.equals(PrescriptionRelationBusinessTypeEnum.PACKAGE.getValue())) {
            PackageDetailReq req = new PackageDetailReq();
            req.setPackageCodeList(Lists.newArrayList(prescriptionSn));
            List<PackageDetailResponse> packageDetailResponses = mallServicePlus.getPackageDetailInfoList(req);
            if (CollectionUtil.isEmpty(packageDetailResponses)) {
                throw new BusinessException(BaseExceptionCodes.FAILED, "活动套餐已下架");
            }
            if (!ActivityStatusEnum.UNDER_WAY.getCode().equals(packageDetailResponses.iterator().next().getStatus())) {
                throw new BusinessException(BaseExceptionCodes.FAILED, "活动套餐已下架");
            }
        } else if (businessType.equals(PrescriptionRelationBusinessTypeEnum.SINGLE_DRUG.getValue()) || businessType.equals(PrescriptionRelationBusinessTypeEnum.HEALTH_PRODUCTS.getValue())) {
            MedicineDetailReq req = MedicineDetailReq.builder()
                    .recommendSkuInfoList(Lists.newArrayList(RecommendSkuInfo.builder().skuCode(prescriptionSn).build()))
                    .build();
            List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(req);
            if (CollectionUtil.isEmpty(medicineDetailInfoVOS)) {
                throw new BusinessException(BaseExceptionCodes.FAILED, "商品已下架");
            }
            if (UpOffEnum.DOWN.getCode().equals(medicineDetailInfoVOS.iterator().next().getSkuStatus())) {
                throw new BusinessException(BaseExceptionCodes.FAILED, "商品已下架");
            }
        }
    }

    /**
     * 获取推荐药品详情信息
     *
     * @param relationBusinessMap
     * @return
     */
    @Override
    public void getRecommendMedicineList(Map<String, List<PrescriptionRecommendedVO>> recommendRelationMap, Map<Integer, List<PrescriptionBusinessRelation>> relationBusinessMap) {
        if (CollectionUtil.isEmpty(relationBusinessMap)) {
            return;
        }
        if (Objects.nonNull(relationBusinessMap.get(PrescriptionRelationBusinessTypeEnum.PACKAGE.getValue()))) {
            PackageDetailReq req = new PackageDetailReq();
            List<PrescriptionBusinessRelation> prescriptionBusinessRelationList = relationBusinessMap.get(PrescriptionRelationBusinessTypeEnum.PACKAGE.getValue());
            req.setPackageCodeList(prescriptionBusinessRelationList.stream().map(PrescriptionBusinessRelation::getRelationBusinessCode).distinct().collect(Collectors.toList()));
            List<PackageDetailResponse> packageDetailResponses = mallServicePlus.getPackageDetailInfoList(req);
            Map<String, PackageDetailResponse> packageDetailResponseMap = packageDetailResponses.stream().collect(Collectors.toMap(PackageDetailResponse::getPackageCode, Function.identity()));
            for (PrescriptionBusinessRelation prescriptionBusinessRelation : prescriptionBusinessRelationList) {
                PackageDetailResponse packageDetail = packageDetailResponseMap.get(prescriptionBusinessRelation.getRelationBusinessCode());
                if (Objects.isNull(packageDetail) && ObjectUtil.notEqual(ActivityStatusEnum.UNDER_WAY.getCode(), packageDetail.getPackagePrice())) {
                    log.warn("推荐套餐不存在或已下架");
                    continue;
                }
                List<PrescriptionRecommendedVO.RecommendedDetailVO> recommendedDetailVOList = Lists.newArrayList();
                PackageDetailResponse.PackageSkuInfo packageSkuInfo = packageDetail.getPackageSkuInfo();
                if (Objects.nonNull(packageSkuInfo)) {
                    PrescriptionRecommendedVO.RecommendedDetailVO recommendedDetailVO = PrescriptionRecommendedVO.RecommendedDetailVO.builder()
                            .skuId(packageSkuInfo.getSkuId())
                            .skuName(packageSkuInfo.getSkuName())
                            .skuCode(packageSkuInfo.getSkuCode())
                            .productType(packageSkuInfo.getSkuType())
                            .quantity(packageSkuInfo.getAmount())
                            .build();
                    recommendedDetailVOList.add(recommendedDetailVO);
                }
                PrescriptionRecommendedVO prescriptionRecommendedVO = PrescriptionRecommendedVO.builder()
                        .associatedId(prescriptionBusinessRelation.getId())
                        .businessCode(packageDetail.getPackageCode())
                        .businessName(packageDetail.getPackageName())
                        .prescriptionBusinessType(RecommendPrescriptionBussinessTypeEnum.RECOMMEND_PACKAGE.getType())
                        .prescriptionBusinessSubType(RecommendPrescriptionBussinessTypeEnum.RECOMMEND_PACKAGE.getType())
                        .recommendedAmount(prescriptionBusinessRelation.getRelationNum())
                        .price(BigDecimalUtil.F2Y(packageDetail.getPackagePrice()))
                        .totalPrice(BigDecimalUtil.F2Y(packageDetail.getPackagePrice() * prescriptionBusinessRelation.getRelationNum()))
                        .recommendedDetailVOList(recommendedDetailVOList)
                        .build();
                List<PrescriptionRecommendedVO> prescriptionRecommendedVOList = recommendRelationMap.getOrDefault(prescriptionBusinessRelation.getBusinessCode(), Lists.newArrayList());
                prescriptionRecommendedVOList.add(prescriptionRecommendedVO);
                recommendRelationMap.put(prescriptionBusinessRelation.getBusinessCode(), prescriptionRecommendedVOList);
            }
        }
        if (Objects.nonNull(relationBusinessMap.get(PrescriptionRelationBusinessTypeEnum.HEALTH_PRODUCTS.getValue())) || Objects.nonNull(relationBusinessMap.get(PrescriptionRelationBusinessTypeEnum.SINGLE_DRUG.getValue()))) {
            List<PrescriptionBusinessRelation> prescriptionBusinessRelationList = Optional.ofNullable(relationBusinessMap.get(PrescriptionRelationBusinessTypeEnum.HEALTH_PRODUCTS.getValue())).orElse(Lists.newArrayList());
            if (Objects.nonNull(relationBusinessMap.get(PrescriptionRelationBusinessTypeEnum.SINGLE_DRUG.getValue()))) {
                prescriptionBusinessRelationList.addAll(relationBusinessMap.get(PrescriptionRelationBusinessTypeEnum.SINGLE_DRUG.getValue()));
            }
            MedicineDetailReq req = MedicineDetailReq.builder()
                    .recommendSkuInfoList(prescriptionBusinessRelationList.stream().map(s -> {
                        return RecommendSkuInfo.builder()
                                .skuCode(s.getRelationBusinessCode()).build();
                    }).distinct().collect(Collectors.toList()))
                    .build();
            List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(req);
            Map<String, MedicineDetailInfoVO> medicineDetailInfoVOMap = medicineDetailInfoVOS.stream().collect(Collectors.toMap(MedicineDetailInfoVO::getSkuCode, Function.identity()));
            for (PrescriptionBusinessRelation prescriptionBusinessRelation : prescriptionBusinessRelationList) {
                MedicineDetailInfoVO medicineDetailInfoVO = medicineDetailInfoVOMap.get(prescriptionBusinessRelation.getRelationBusinessCode());
                if (Objects.isNull(medicineDetailInfoVO) || ObjectUtil.notEqual(UpOffEnum.UP.getCode(), medicineDetailInfoVO.getSkuStatus())) {
                    log.warn("推荐药品不存在或已下架");
                    continue;
                }
                List<PrescriptionRecommendedVO.RecommendedDetailVO> recommendedDetailVOList = Lists.newArrayList(PrescriptionRecommendedVO.RecommendedDetailVO.builder()
                        .skuId(medicineDetailInfoVO.getSkuId())
                        .skuName(medicineDetailInfoVO.getSkuName())
                        .skuCode(medicineDetailInfoVO.getSkuCode())
                        .productType(medicineDetailInfoVO.getSkuType())
                        .build());
                Boolean healthFlag = ProductTypeEnum.HEALTH.getCode().equals(medicineDetailInfoVO.getSkuType());
                PrescriptionRecommendedVO prescriptionRecommendedVO = PrescriptionRecommendedVO.builder()
                        .associatedId(prescriptionBusinessRelation.getId())
                        .businessCode(medicineDetailInfoVO.getSkuCode())
                        .businessName(medicineDetailInfoVO.getSkuName())
                        .prescriptionBusinessType(healthFlag ? RecommendPrescriptionBussinessTypeEnum.HEALTH_PRODUCTS.getType() : RecommendPrescriptionBussinessTypeEnum.SINGLE_DRUG.getType())
                        .prescriptionBusinessSubType(healthFlag ? RecommendPrescriptionBussinessTypeEnum.HEALTH_PRODUCTS.getType() : RecommendPrescriptionBussinessTypeEnum.SINGLE_DRUG.getType())
                        .recommendedAmount(prescriptionBusinessRelation.getRelationNum())
                        .price(BigDecimalUtil.F2Y(medicineDetailInfoVO.getPrice()))
                        .totalPrice(BigDecimalUtil.F2Y(medicineDetailInfoVO.getPrice() * prescriptionBusinessRelation.getRelationNum()))
                        .recommendedDetailVOList(recommendedDetailVOList)
                        .build();
                List<PrescriptionRecommendedVO> prescriptionRecommendedVOList = recommendRelationMap.getOrDefault(prescriptionBusinessRelation.getBusinessCode(), Lists.newArrayList());
                prescriptionRecommendedVOList.add(prescriptionRecommendedVO);
                recommendRelationMap.put(prescriptionBusinessRelation.getBusinessCode(), prescriptionRecommendedVOList);
            }
        }
    }

    /**
     * 根据诊断获取推荐套餐/健康药品信息
     *
     * @param queryrPrescriptionListReq
     * @return
     */
    @Override
    public List<PrescriptionRecommendedVO> getRecommendMedicineList(QueryrPrescriptionListReq queryrPrescriptionListReq) {
        RecommendedMedicineReq recommendedMedicineReq = RecommendedMedicineReq.builder()
                .agencyId(queryrPrescriptionListReq.getAgencyId())
                .diagnosisIdList(queryrPrescriptionListReq.getDiagnosisIdList())
                .build();
        return mallServicePlus.getRecommendedMedicineList(recommendedMedicineReq);
    }

    /**
     * 导入推荐处方的推荐套餐列表查询
     *
     * @param importPrescriptionRequest
     * @return
     */
    @Override
    public List<PrescriptionVO> getRecommendPackageList(ImportPrescriptionRequest importPrescriptionRequest) {
        if (!checkVesion()) {
            return Lists.newArrayList();
        }
        Set<Long> diagnosisIdList = Optional.ofNullable(importPrescriptionRequest.getDiagnoses()).orElse(Lists.newArrayList()).stream().map(Diagnosis::getId).collect(Collectors.toSet());
        Integer agencyId = doctorFeignClient.getDoctorAgencyIdByUcDoctorId(importPrescriptionRequest.getUcDoctorId());
        List<RecommendedPackageVO> recommendedPackageVOList = getRecommendedPackageVO(diagnosisIdList, agencyId);
        if (CollectionUtil.isEmpty(recommendedPackageVOList)) {
            return Lists.newArrayList();
        }
        return recommendedPackageVOList.stream().map(s -> convertToPrescriptionVO(s)).collect(Collectors.toList());
    }

    /**
     * 开方页面的推荐套餐列表查询
     *
     * @param prescriptionRecommendSumQueryVO
     * @return
     */
    @Override
    public List<RecommendPrescriptionVO> getRecommendPackageList(PrescriptionRecommendSumQueryVO prescriptionRecommendSumQueryVO) {
        Set<Long> diagnosisIdList = Optional.ofNullable(prescriptionRecommendSumQueryVO.getDiagnoses()).orElse(Lists.newArrayList()).stream().map(Diagnosis::getId).collect(Collectors.toSet());
        Integer agencyId = doctorFeignClient.getDoctorAgencyIdByUcDoctorId(prescriptionRecommendSumQueryVO.getUcDoctorId());
        List<RecommendedPackageVO> recommendedPackageVOList = getRecommendedPackageVO(diagnosisIdList, agencyId);
        if (CollectionUtil.isEmpty(recommendedPackageVOList)) {
            return Lists.newArrayList();
        }
        return recommendedPackageVOList.stream().map(s -> convertToRecommendPrescriptionVO(s)).collect(Collectors.toList());
    }

    private RecommendPrescriptionVO convertToRecommendPrescriptionVO(RecommendedPackageVO recommendedPackageVO) {
        RecommendPrescriptionVO recommendPrescriptionVO = new RecommendPrescriptionVO();
        recommendPrescriptionVO.setId(recommendedPackageVO.getId());//套餐ID
        recommendPrescriptionVO.setName(recommendedPackageVO.getPackageName());//套餐名称
        recommendPrescriptionVO.setPrescriptionSn(recommendedPackageVO.getPackageCode());//套餐编码
        recommendPrescriptionVO.setPrescriptionBusinessType(PrescriptionBusinessTypeEnum.RECOMMENDED_PACKAGE.getValue());//标识为推荐套餐
        recommendPrescriptionVO.setSuggestWeight(recommendedPackageVO.getSuggestWeight());//推荐权重
        recommendPrescriptionVO.setTotalAmount(BigDecimalUtil.F2Y(recommendedPackageVO.getPackagePrice()).toString());//单个套餐价格(单位:元)
        recommendPrescriptionVO.setTotalAmt(recommendedPackageVO.getPackagePrice().intValue());//单个套餐价格(单位:分)
        List<Sku> skus = Lists.newArrayList();
        for (RecommendedPackageVO.PackageSkuInfoVO packageSkuInfoVO : recommendedPackageVO.getSkuInfoVOList()) {
            Sku sku = new Sku();
            sku.setSkuId(packageSkuInfoVO.getSkuId());
            sku.setSkuCode(packageSkuInfoVO.getSkuCode());
            sku.setName(packageSkuInfoVO.getSkuName());
            sku.setQuantity(packageSkuInfoVO.getAmount());
            skus.add(sku);
        }
        recommendPrescriptionVO.setSkus(skus);//套餐商品明细
        return recommendPrescriptionVO;
    }

    private PrescriptionVO convertToPrescriptionVO(RecommendedPackageVO recommendedPackageVO) {
        PrescriptionVO prescriptionVO = new PrescriptionVO();
        prescriptionVO.setId(recommendedPackageVO.getId());//套餐ID
        prescriptionVO.setName(recommendedPackageVO.getPackageName());//套餐名称
        prescriptionVO.setPrescriptionSn(recommendedPackageVO.getPackageCode());//套餐编码
        prescriptionVO.setSonBusinessType(RecomTypeEnum.RECOM_TYPE_WESTERN.getValue());
        prescriptionVO.setRootBusinessType(PrescriptionBusinessTypeEnum.RECOMMENDED_PACKAGE.getValue());//标识为推荐套餐
        prescriptionVO.setSuggestWeight(recommendedPackageVO.getSuggestWeight());//推荐权重
        prescriptionVO.setTotalAmount(BigDecimalUtil.F2Y(recommendedPackageVO.getPackagePrice()).toString());//单个套餐价格(单位:元)
        prescriptionVO.setTotalAmt(recommendedPackageVO.getPackagePrice().intValue());//单个套餐价格(单位:分)
        List<Sku> skus = Lists.newArrayList();
        for (RecommendedPackageVO.PackageSkuInfoVO packageSkuInfoVO : recommendedPackageVO.getSkuInfoVOList()) {
            Sku sku = new Sku();
            sku.setSkuId(packageSkuInfoVO.getSkuId());
            sku.setSkuCode(packageSkuInfoVO.getSkuCode());
            sku.setName(packageSkuInfoVO.getSkuName());
            sku.setQuantity(packageSkuInfoVO.getAmount());
            skus.add(sku);
        }
        prescriptionVO.setSkus(skus);//套餐商品明细
        return prescriptionVO;
    }

    /**
     * 调用商品服务根据诊断ID列表查询套餐信息[进行中]
     *
     * @param diagnosisIdList 诊断ID
     * @param agencyId
     * @return
     */
    @Override
    public List<RecommendedPackageVO> getRecommendedPackageVO(Set<Long> diagnosisIdList, Integer agencyId) {
        if (CollectionUtil.isEmpty(diagnosisIdList)) {
            return Lists.newArrayList();
        }
        RecommendedPackageReq req = new RecommendedPackageReq();
        req.setDiagnosisIdList(diagnosisIdList);
        req.setAgencyId(agencyId);
        return mallServicePlus.getRecommendedPackageVOList(req);
    }

}
