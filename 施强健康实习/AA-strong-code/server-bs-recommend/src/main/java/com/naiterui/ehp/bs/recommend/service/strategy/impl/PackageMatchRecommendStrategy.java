package com.naiterui.ehp.bs.recommend.service.strategy.impl;

import cn.hutool.core.collection.CollectionUtil;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.enums.PrescriptionTypeEnum;
import com.drstrong.health.common.enums.RpMatchTypeEnum;
import com.drstrong.health.common.request.prescription.RpMatchRecommendRequest;
import com.drstrong.health.common.request.prescription.RpMedicationInfoReq;
import com.drstrong.health.common.vo.prescription.UnionDrugDetailVO;
import com.drstrong.health.product.model.dto.medicine.ProductDetailInfoDTO;
import com.drstrong.health.product.model.dto.product.MedicineDetailInfoVO;
import com.drstrong.health.product.model.dto.product.PackageDetailResponse;
import com.drstrong.health.product.model.dto.product.PackageInfoVO;
import com.drstrong.health.product.model.dto.stock.SkuCanStockDTO;
import com.drstrong.health.product.model.entity.activty.ActivityPackageInfoEntity;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.product.model.request.product.MedicineDetailReq;
import com.drstrong.health.product.model.request.product.PackageDetailReq;
import com.drstrong.health.product.model.request.product.RecommendSkuInfo;
import com.drstrong.health.product.model.response.sku.SkuBaseDetailInfoResponse;
import com.drstrong.health.product.remote.model.request.sku.QueryAgencySkuRequest;
import com.drstrong.health.product.util.BigDecimalUtil;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.constants.AgencyContant;
import com.naiterui.ehp.bs.recommend.handler.DrugMatchRecommendPipeLineHandler;
import com.naiterui.ehp.bs.recommend.mall.MallServicePlus;
import com.naiterui.ehp.bs.recommend.service.IPrescriptionRecommendService;
import com.naiterui.ehp.bs.recommend.service.strategy.DrugMatchRecommendStrategy;
import com.naiterui.ehp.bs.recommend.vo.recom.Sku;
import com.naiterui.ehp.bs.recommend.vo.recom.res.RecommendPrescriptionVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toMap;


/**
 * 套餐匹配推荐
 */
@Slf4j
@Service
public class PackageMatchRecommendStrategy extends DrugMatchRecommendStrategy {

    @Resource
    private IPrescriptionRecommendService prescriptionRecommendService;

    @Resource
    private DrugMatchRecommendPipeLineHandler drugMatchRecommendPipeLineHandler;

    @Resource
    private MallServicePlus mallServicePlus;

    @Override
    public RpMatchTypeEnum getMatchType() {
        return RpMatchTypeEnum.PACKAGE;
    }

    /**
     * 套餐匹配规则：数量大于等于套餐内商品数量，同类sku套餐多个取最优(价格最优、医生提成最优)
     *
     * @param rpMatchRecommendRequest
     * @return
     */

    public void getMatchRecommendResult(RpMatchRecommendRequest rpMatchRecommendRequest) {

        List<RpMedicationInfoReq> rpMedicationInfos = rpMatchRecommendRequest.getRpMedicationInfos();
        //找出需要参与匹配套餐的药品
        Map<String, Integer> skuNumMap = participateInMatchSkus(rpMatchRecommendRequest);
        if (MapUtil.isEmpty(skuNumMap)) {
            return;
        }

        List<QueryAgencySkuRequest> queryAgencySkuRequestList = skuNumMap.entrySet().stream()
                .map(entry -> QueryAgencySkuRequest.builder().skuCode(entry.getKey())
                        .recommendType(ProductTypeEnum.checkIsHealthProduct(entry.getKey()) ? PrescriptionTypeEnum.HEALTH_AUXILIARY_PRESCRIPTION.getValue() : PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue())
                        .quantity(entry.getValue()).build())
                .collect(Collectors.toList());
        List<ProductDetailInfoDTO> productDetailInfoDTOS = mallServicePlus.queryProductDetailsByAgencySku(queryAgencySkuRequestList);
        if (CollUtil.isEmpty(productDetailInfoDTOS)) {
            log.warn("未查找出sku信息,param:{}", JSONUtil.toJsonStr(queryAgencySkuRequestList));
            return;
        }
        Map<String, ProductDetailInfoDTO> detailInfoDTOMap = productDetailInfoDTOS.stream().collect(toMap(ProductDetailInfoDTO::getSkuCode, detail -> detail, (v1, v2) -> v1));


        for (RpMedicationInfoReq rp : rpMedicationInfos) {
            if (ObjectUtil.equal(rp.getRpType(), RpMatchTypeEnum.PACKAGE.getType())) {
                List<RpMedicationInfoReq.IncludingSku> includingSkuList = rp.getIncludingSkuList();
                if (CollUtil.isEmpty(includingSkuList)) {
                    log.warn("套餐匹配没有关联sku,rpMatchRecommendRequest:{}", JSONUtil.toJsonStr(rpMatchRecommendRequest));
                    continue;
                }
                RpMedicationInfoReq.IncludingSku includingSku = includingSkuList.stream().findFirst().get();
                String skuCode = includingSku.getSkuCode();
                ProductDetailInfoDTO dto = detailInfoDTOMap.get(skuCode);
                ActivityPackageInfoEntity packageInfo = dto.getCurrentFirstPackageInfo(includingSku.getSkuNum());
                if (ObjectUtil.isNull(packageInfo)) {
                    rp.setRpCode(skuCode);
                    rp.setRpName(dto.getSkuName());
                    rp.setRpSkuId(dto.getSkuId());
                    rp.setRpState(dto.getSkuStatus());
                    rp.setRpNum(includingSku.getSkuNum());
                    rp.setRpType(ProductTypeEnum.checkIsHealthProduct(skuCode) ? RpMatchTypeEnum.HEALTH_PRODUCTS.getType() : RpMatchTypeEnum.SINGLE_DRUG.getType());
                    rp.setIncludingSkuList(Collections.emptyList());
                } else {
                    rp.setRpCode(packageInfo.getActivityPackageCode());
                    rp.setRpName(packageInfo.getActivityPackageName());
                    rp.setRpState(packageInfo.getActivityStatus());
                    includingSku.setProductType(packageInfo.getProductType());
                    includingSku.setSkuState(dto.getSkuStatus());
                    rp.setIncludingSkuList(Collections.singletonList(includingSku));
                }
            } else if (ObjectUtil.equal(rp.getRpType(), RpMatchTypeEnum.SINGLE_DRUG.getType()) || ObjectUtil.equal(rp.getRpType(), RpMatchTypeEnum.HEALTH_PRODUCTS.getType())) {
                String skuCode = rp.getRpCode();
                if (ObjectUtil.isNotNull(skuNumMap.get(skuCode))) {
                    ProductDetailInfoDTO dto = detailInfoDTOMap.get(skuCode);
                    updateRpForPackage(rp, dto, rpMatchRecommendRequest);
                }
            }
        }
        rpMatchRecommendRequest.setRpMedicationInfos(rpMedicationInfos);
    }

    /**
     * 参与匹配套餐的单药品code和数量
     *
     * @param rpMatchRecommendRequest
     * @return
     */

    private Map<String, Integer> participateInMatchSkus(RpMatchRecommendRequest rpMatchRecommendRequest) {

        List<RpMedicationInfoReq> rpMedicationInfos = rpMatchRecommendRequest.getRpMedicationInfos();
        if (CollUtil.isEmpty(rpMedicationInfos) || CollUtil.isNotEmpty(rpMatchRecommendRequest.getExistMatchRecommendPrescriptionSns())) {
            return MapUtil.empty();
        }

        Map<String, Integer> recommendMap = MapUtil.newHashMap();

        //筛出推荐处方、套餐和单药品
        List<RpMedicationInfoReq> recommendPresList = rpMedicationInfos.stream().filter(r -> ObjectUtil.equal(r.getRpType(), RpMatchTypeEnum.RECOMMENDED_PRESCRIPTION.getType())).collect(Collectors.toList());
        List<RpMedicationInfoReq> packages = rpMedicationInfos.stream().filter(r -> ObjectUtil.equal(r.getRpType(), RpMatchTypeEnum.PACKAGE.getType())).collect(Collectors.toList());
        List<RpMedicationInfoReq> singDrugList = rpMedicationInfos.stream().filter(r -> ObjectUtil.equal(r.getRpType(), RpMatchTypeEnum.SINGLE_DRUG.getType())).collect(Collectors.toList());
        List<RpMedicationInfoReq> products = rpMedicationInfos.stream().filter(r -> ObjectUtil.equal(r.getRpType(), RpMatchTypeEnum.HEALTH_PRODUCTS.getType())).collect(Collectors.toList());

        //过滤已存在推荐方中的sku，不参与推荐
        if (CollUtil.isNotEmpty(singDrugList) && CollUtil.isNotEmpty(recommendPresList)) {

            //查询推荐处方
            List<String> prescriptionSns = recommendPresList.stream().map(RpMedicationInfoReq::getRpCode).collect(Collectors.toList());
            List<RecommendPrescriptionVO> prescriptionRecommends = prescriptionRecommendService.getPrescriptionRecommendedByPrescriptionSns(prescriptionSns);

            //查询推荐处方中的sku
            List<Sku> skus = prescriptionRecommends.stream().flatMap(vo -> vo.getSkus().stream()).collect(Collectors.toList());
            List<String> skuCodes = skus.stream().map(Sku::getSkuCode).collect(Collectors.toList());
            List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(MedicineDetailReq.builder().enableCompatibleOld(Boolean.TRUE).agencyId(Long.valueOf(AgencyContant.TONGLU_AGENCY)).recommendSkuInfoList(buildRecommendSkuInfoList(skuCodes)).build());

            //过滤推荐处方的sku
            if (CollUtil.isNotEmpty(medicineDetailInfoVOS)) {
                Set<String> medicineSkuCodes = medicineDetailInfoVOS.stream().map(MedicineDetailInfoVO::getSkuCode).collect(Collectors.toSet());
                singDrugList = singDrugList.stream().filter(r -> !medicineSkuCodes.contains(r.getRpCode())).collect(Collectors.toList());
            }
        }

        //套餐中的sku取出
        if (CollUtil.isNotEmpty(packages)) {
            PackageDetailReq packageDetailReq = PackageDetailReq.builder().allowQueryLabelInfo(Boolean.FALSE)
                    .packageCodeList(packages.stream().map(RpMedicationInfoReq::getRpCode).collect(Collectors.toList()))
                    .needQueryStock(Boolean.TRUE).needQueryUsage(Boolean.FALSE).build();
            List<PackageDetailResponse> packageDetailInfoList = mallServicePlus.getPackageDetailInfoList(packageDetailReq);
            Map<String, PackageDetailResponse> packageMap = packageDetailInfoList.stream().collect(toMap(PackageDetailResponse::getPackageCode, detail -> detail, (v1, v2) -> v1));
            packages.forEach(p -> {
                String packageCode = p.getRpCode();
                PackageDetailResponse packageDetailResponse = packageMap.get(packageCode);
                PackageDetailResponse.PackageSkuInfo packageSkuInfo = packageDetailResponse.getPackageSkuInfo();
                String skuCode = packageSkuInfo.getSkuCode();
                List<RpMedicationInfoReq.IncludingSku> includingSkuList = p.getIncludingSkuList();
                if (CollUtil.isNotEmpty(includingSkuList)) {
                    RpMedicationInfoReq.IncludingSku includingSku = includingSkuList.stream().findFirst().get();
                    if (StrUtil.isEmpty(includingSku.getSkuCode())) {
                        includingSku.setSkuCode(skuCode);
                    }
                    recommendMap.merge(includingSku.getSkuCode(), includingSku.getSkuNum(), Integer::sum);
                } else {
                    recommendMap.merge(skuCode, p.getRpNum(), Integer::sum);
                }
            });
        }
        if (CollUtil.isNotEmpty(singDrugList)) {
            singDrugList.forEach(s -> {
                recommendMap.merge(s.getRpCode(), s.getRpNum(), Integer::sum);
            });
        }
        if (CollUtil.isNotEmpty(products)) {
            products.forEach(s -> {
                recommendMap.merge(s.getRpCode(), s.getRpNum(), Integer::sum);
            });
        }
        return recommendMap;
    }


    private List<RecommendSkuInfo> buildRecommendSkuInfoList(List<String> codes) {
        if (CollectionUtil.isEmpty(codes)) {
            return Collections.emptyList();
        }
        return codes.stream()
                .map(s -> RecommendSkuInfo.builder().skuCode(s).build())
                .collect(Collectors.toList());
    }

    private void existMatchPackage(RpMatchRecommendRequest rpMatchRecommendRequest, String packageCode) {
        rpMatchRecommendRequest.setExistMatchPackage(Boolean.TRUE);
        List<String> existMatchPackageCodes = rpMatchRecommendRequest.getExistMatchPackageCodes();
        if (CollectionUtil.isEmpty(existMatchPackageCodes)) {
            existMatchPackageCodes = new ArrayList<>();
        }
        existMatchPackageCodes.add(packageCode);
        rpMatchRecommendRequest.setExistMatchPackageCodes(existMatchPackageCodes);
    }

    private void updateRpForPackage(RpMedicationInfoReq rp, ProductDetailInfoDTO dto, RpMatchRecommendRequest rpMatchRecommendRequest) {
        ActivityPackageInfoEntity packageInfo = dto.getCurrentFirstPackageInfo(rp.getRpNum());
        if (ObjectUtil.isNull(packageInfo)) {
            return;
        }
        rp.setRpType(RpMatchTypeEnum.PACKAGE.getType());
        rp.setRpCode(packageInfo.getActivityPackageCode());
        rp.setRpName(packageInfo.getActivityPackageName());
        rp.setRpSkuId(dto.getSkuId());
        rp.setRpState(packageInfo.getActivityStatus());
        rp.setIncludingSkuList(Collections.singletonList(RpMedicationInfoReq.IncludingSku.builder()
                .skuId(dto.getSkuId()).skuName(dto.getSkuName()).skuNum(rp.getRpNum())
                .skuCode(dto.getSkuCode()).skuPrice(BigDecimalUtil.F2Y(packageInfo.getPrice()))
                .skuState(dto.getSkuStatus()).productType(packageInfo.getProductType())
                .build()));
        existMatchPackage(rpMatchRecommendRequest, packageInfo.getActivityPackageCode());
    }
}
