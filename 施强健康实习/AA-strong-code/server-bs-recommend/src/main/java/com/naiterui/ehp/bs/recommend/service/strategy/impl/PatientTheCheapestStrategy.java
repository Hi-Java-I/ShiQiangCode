package com.naiterui.ehp.bs.recommend.service.strategy.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.enums.MatchRecommendBestEnum;
import com.drstrong.health.common.enums.PrescriptionTypeEnum;
import com.drstrong.health.common.enums.RpMatchTypeEnum;
import com.drstrong.health.product.model.dto.product.PackageDetailResponse;
import com.drstrong.health.product.model.request.product.PackageDetailReq;
import com.drstrong.health.product.model.response.sku.SkuBaseDetailInfoResponse;
import com.drstrong.health.product.remote.model.request.sku.QueryAgencySkuRequest;
import com.naiterui.ehp.bs.recommend.mall.MallServicePlus;
import com.naiterui.ehp.bs.recommend.service.IPrescriptionRecommendService;
import com.naiterui.ehp.bs.recommend.service.strategy.BestResultRecommendStrategy;
import com.naiterui.ehp.bs.recommend.vo.recom.res.RecommendPrescriptionVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 患者价格最优推荐
 */
@Slf4j
@Service
public class PatientTheCheapestStrategy extends BestResultRecommendStrategy {

    @Resource
    private MallServicePlus mallServicePlus;

    @Resource
    private IPrescriptionRecommendService prescriptionRecommendService;

    @Override
    public MatchRecommendBestEnum getMatchRecommendBest() {
        return MatchRecommendBestEnum.PATIENT_THE_CHEAPEST;
    }

    @Override
    public String getBestResultRecommend(Integer type, List<String> codes, Integer num) {

        if (CollUtil.isEmpty(codes)) {
            return StrUtil.EMPTY;
        }

        if (codes.size() == 1) {
            return codes.get(0);
        }

        if (ObjectUtil.equal(type, RpMatchTypeEnum.PACKAGE.getType())) {
            return getBestPackageResult(codes);
        } else if (ObjectUtil.equal(type, RpMatchTypeEnum.RECOMMENDED_PRESCRIPTION.getType())) {
            return getBestPrescriptionResult(codes, num);
        }
        return StrUtil.EMPTY;
    }


    private String getBestPackageResult(List<String> codes) {
        List<PackageDetailResponse> packageDetailInfoList = mallServicePlus.getPackageDetailInfoList(
                PackageDetailReq.builder().packageCodeList(codes).allowQueryLabelInfo(Boolean.FALSE).build());
        if (CollUtil.isEmpty(packageDetailInfoList)) {
            return StrUtil.EMPTY;
        }

        // 根据优惠价格选择最小的包裹代码
        return packageDetailInfoList.stream()
                .filter(packageDetail -> packageDetail.getPackageSkuInfo() != null)
                .min(Comparator.comparingLong(pkg -> pkg.getPackageSkuInfo().getPreferentialPrice()))
                .map(PackageDetailResponse::getPackageCode)
                .orElse(StrUtil.EMPTY);
    }

    private String getBestPrescriptionResult(List<String> codes, Integer num) {
        // 获取处方推荐列表
        List<RecommendPrescriptionVO> prescriptionRecommends = prescriptionRecommendService.getPrescriptionRecommendedByPrescriptionSns(codes);

        if (CollUtil.isEmpty(prescriptionRecommends)) {
            return StrUtil.EMPTY;
        }

        // 查询药品详情并构建 SKU 信息的 Map
        List<QueryAgencySkuRequest> queryAgencySkuRequestList = prescriptionRecommends.stream()
                .flatMap(prescription -> prescription.getSkus().stream()
                        .map(sku -> QueryAgencySkuRequest.builder()
                                .agencyId(Long.valueOf(prescription.getAgencyId()))
                                .skuId(sku.getSkuId()).quantity(1)
                                .recommendType(PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue())
                                .build()))
                .collect(Collectors.toList());

        List<SkuBaseDetailInfoResponse> baseDetailInfos = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(queryAgencySkuRequestList);
        Map<String, SkuBaseDetailInfoResponse> baseDetailInfosMap = Stream.concat(
                baseDetailInfos.stream().collect(Collectors.toMap(item -> item.getSkuCode(), item -> item, (k1, k2) -> k1)).entrySet().stream(),
                baseDetailInfos.stream().collect(Collectors.toMap(item -> item.getOldSkuCode(), item -> item, (k1, k2) -> k1)).entrySet().stream()
        ).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (v1, v2) -> v1));

        // 计算每个处方的总价格
        prescriptionRecommends.forEach(prescription -> {
            Long totalPrice = prescription.getSkus().stream()
                    .mapToLong(sku -> {
                        SkuBaseDetailInfoResponse detailInfo = baseDetailInfosMap.get(sku.getSkuCode());
                        return ObjectUtil.isNotNull(detailInfo)
                                ? NumberUtil.mul(sku.getQuantity(), num, detailInfo.getPrice()).setScale(0, RoundingMode.DOWN).longValue() : 0L;
                    }).sum();
            prescription.setPrice(totalPrice);
        });

        // 返回最小价格的推荐处方
        return prescriptionRecommends.stream()
                .min(Comparator.comparingLong(RecommendPrescriptionVO::getPrice))
                .map(RecommendPrescriptionVO::getPrescriptionSn)
                .orElse(StrUtil.EMPTY);
    }
}
