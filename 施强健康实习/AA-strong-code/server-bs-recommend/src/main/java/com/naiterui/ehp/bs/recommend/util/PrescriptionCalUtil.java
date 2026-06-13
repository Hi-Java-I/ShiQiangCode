package com.naiterui.ehp.bs.recommend.util;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import com.drstrong.health.common.request.prescription.TreatmentPlanPriceRequest;
import com.drstrong.health.order.utils.NumberUtils;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.naiterui.ehp.bs.recommend.dto.prescription.UnionPrescriptionInfoDTO;
import com.naiterui.ehp.bs.recommend.vo.health.SkuInfo;
import com.naiterui.ehp.bs.recommend.vo.param.RecomItemParamVO;
import com.naiterui.ehp.bs.recommend.vo.param.RecomParamVO;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class PrescriptionCalUtil {

    private PrescriptionCalUtil() {}

    static BigDecimal thousand = new BigDecimal("1000");

    static BigDecimal oneFenPrice = new BigDecimal("0.01");


    /**
     * 计算中药处方价格
     * @param price    每克药价 （分）
     * @param quantity 每帖毫克数
     * @param postsNum 帖数
     * @return 处方总价 （分）
     */
    public static BigDecimal calChinesePrice(BigDecimal price, Integer quantity, Integer postsNum){
        //每贴价格若小于分，则取1分钱
        BigDecimal onePostsPrice = NumberUtils.bigDecimalMultiply(price, quantity);

        //单位 分*1000
        onePostsPrice = NumberUtils.compareBigDecimal(onePostsPrice, thousand) ? thousand : onePostsPrice;

        //return 分
        return NumberUtils.bigDecimalDivide(NumberUtils.bigDecimalMultiply(onePostsPrice, postsNum), thousand, 0);
    }


    /**
     * 价格小于1分时 取1分
     * @param price
     */
    public static BigDecimal handleOneFenPrice(BigDecimal price){
        return NumberUtils.compareBigDecimal(price, oneFenPrice) ? oneFenPrice : price;
    }


    public static List<TreatmentPlanPriceRequest.RpMedicationInfo> constructMedicationInfos(RecomParamVO vo) {
        List<TreatmentPlanPriceRequest.RpMedicationInfo> medicationInfos = new ArrayList<>();
        List<UnionPrescriptionInfoDTO> recommendPres = vo.getRecommendPres();
        //推荐处方
        addMedicationInfos(recommendPres, ProductTypeEnum.PRESCRIPTION_RECOMMEND.getCode(), medicationInfos);
        //健康用品
        addMedicationInfos(vo.getHealthProducts(), ProductTypeEnum.HEALTH.getCode(), medicationInfos);
        //协定方
        addMedicationInfos(vo.getAgreementPres(), ProductTypeEnum.AGREEMENT_COMBINATION.getCode(), medicationInfos);

        List<RecomItemParamVO> items = vo.getItems();
        if (CollUtil.isEmpty(items)) {
            return medicationInfos;
        }

        if (CollUtil.isEmpty(recommendPres)) {
            addMedicationInfos(items, ProductTypeEnum.MEDICINE.getCode(), medicationInfos);
        } else {
            // 统计每个 skuId 被推荐消耗的总数量
            Map<Long, BigDecimal> skuIdToConsumed = new HashMap<>();
            for (UnionPrescriptionInfoDTO recommendPre : recommendPres) {
                Integer num = recommendPre.getNum();
                for (RecomItemParamVO itemParamVO : recommendPre.getItems()) {
                    Long skuId = itemParamVO.getSkuId();
                    BigDecimal quantity = NumberUtil.toBigDecimal(itemParamVO.getQuantity());
                    BigDecimal totalConsume = NumberUtil.mul(quantity, num);
                    skuIdToConsumed.merge(skuId, totalConsume, NumberUtil::add);
                }
            }
            List<RecomItemParamVO> itemParamVOS = BeanUtil.copyToList(items, RecomItemParamVO.class);
            // 遍历原始 items，扣减已推荐数量
            for (RecomItemParamVO item : itemParamVOS) {
                BigDecimal consumed = skuIdToConsumed.getOrDefault(item.getSkuId(), BigDecimal.ZERO);
                BigDecimal remaining = NumberUtil.sub(item.getQuantity(), consumed);
                item.setQuantity(remaining.max(BigDecimal.ZERO).intValue());
            }

            // 过滤剩余数量 > 0 的项
            List<RecomItemParamVO> remainingItems = itemParamVOS.stream()
                    .filter(i -> i.getQuantity() > 0).collect(Collectors.toList());
            addMedicationInfos(remainingItems, ProductTypeEnum.MEDICINE.getCode(), medicationInfos);
        }
        return medicationInfos;
    }

    public static void addMedicationInfos(List<?> products, Integer productType, List<TreatmentPlanPriceRequest.RpMedicationInfo> medicationInfos) {
        if (CollUtil.isNotEmpty(products)) {
            for (Object product : products) {
                TreatmentPlanPriceRequest.RpMedicationInfo build = null;
                if (product instanceof SkuInfo) {
                    SkuInfo healthProduct = (SkuInfo) product;
                    build = TreatmentPlanPriceRequest.RpMedicationInfo.builder()
                            .rpSkuId(healthProduct.getSkuId())
                            .rpNum(NumberUtil.toBigDecimal(healthProduct.getQuantity()))
                            .rpType(productType)
                            .build();
                } else if (product instanceof RecomItemParamVO) {
                    RecomItemParamVO item = (RecomItemParamVO) product;
                    build = TreatmentPlanPriceRequest.RpMedicationInfo.builder()
                            .rpSkuId(item.getSkuId())
                            .rpNum(NumberUtil.toBigDecimal(item.getQuantity()))
                            .rpType(productType)
                            .build();
                } else if (product instanceof UnionPrescriptionInfoDTO) {
                    UnionPrescriptionInfoDTO agreementPre = (UnionPrescriptionInfoDTO) product;
                    build = TreatmentPlanPriceRequest.RpMedicationInfo.builder()
                            .rpCode(agreementPre.getPrescriptionSn())
                            .rpNum(NumberUtil.toBigDecimal(agreementPre.getNum()))
                            .rpType(productType)
                            .build();
                }
                if (build != null) {
                    medicationInfos.add(build);
                }
            }
        }
    }


}
