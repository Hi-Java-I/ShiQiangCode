package com.naiterui.ehp.bs.recommend.service.strategy.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.enums.EventRecordSkuSourceTypeEnum;
import com.drstrong.health.common.enums.RpMatchTypeEnum;
import com.drstrong.health.common.request.prescription.RpMatchRecommendRequest;
import com.drstrong.health.common.request.prescription.RpMedicationInfoReq;
import com.drstrong.health.product.model.dto.product.MedicineDetailInfoVO;
import com.drstrong.health.product.model.dto.product.PackageDetailResponse;
import com.drstrong.health.product.model.dto.stock.SkuCanStockDTO;
import com.drstrong.health.product.model.request.product.MedicineDetailReq;
import com.drstrong.health.product.model.request.product.PackageDetailReq;
import com.drstrong.health.product.model.request.product.RecommendSkuInfo;
import com.drstrong.health.product.model.request.sku.QueryPrescriptionRecommendPolicyResponse;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.recommend.bo.MatchRecommendSkuBO;
import com.naiterui.ehp.bs.recommend.mall.MallServicePlus;
import com.naiterui.ehp.bs.recommend.remote.plus.ProductFeignPlus;
import com.naiterui.ehp.bs.recommend.service.IPrescriptionRecommendService;
import com.naiterui.ehp.bs.recommend.service.strategy.DrugMatchRecommendStrategy;
import com.naiterui.ehp.bs.recommend.util.BigDecimalUtil;
import com.naiterui.ehp.bs.recommend.vo.recom.Sku;
import com.naiterui.ehp.bs.recommend.vo.recom.res.RecommendPrescriptionVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toMap;


/**
 * 推荐处方匹配
 */
@Slf4j
@Service
public class RecommendPrescriptionMatchStrategy extends DrugMatchRecommendStrategy {

    @Resource
    private IPrescriptionRecommendService prescriptionRecommendService;

    @Resource
    private MallServicePlus mallServicePlus;

    @Resource
    private ProductFeignPlus productFeignPlus;


    @Override
    public RpMatchTypeEnum getMatchType() {
        return RpMatchTypeEnum.RECOMMENDED_PRESCRIPTION;
    }

    /**
     * 匹配规则，药品种类一致，数量大于等于，多个取最优(价格最优、提成最优)
     *
     * @param rpMatchRecommendRequest
     * @return
     */

    @Override
    public void getMatchRecommendResult(RpMatchRecommendRequest rpMatchRecommendRequest) {
        log.info("通过药品sku匹配推荐处方,param:{}", JSONUtil.toJsonStr(rpMatchRecommendRequest));

        List<RpMedicationInfoReq> sourceRpMedicationInfos = rpMatchRecommendRequest.getRpMedicationInfos();
        List<RpMedicationInfoReq> allSourceSku = BeanUtil.copyToList(rpMatchRecommendRequest.getRpMedicationInfos(), RpMedicationInfoReq.class);

        //找出需要参与匹配推荐处方的单药品
        List<RpMedicationInfoReq> participateInMatchingDrugs = participateInMatchSkus(rpMatchRecommendRequest);
        if (CollUtil.isEmpty(participateInMatchingDrugs)) {
            return;
        }
        //sku信息查询
        Map<String, Integer> skuCodeMap = participateInMatchingDrugs.stream().collect(Collectors.toMap(RpMedicationInfoReq::getRpCode, item -> item.getRpNum(), Integer::sum));
        List<MedicineDetailInfoVO> medicineDetailInfos = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(MedicineDetailReq.builder().needQueryStock(Boolean.TRUE).recommendSkuInfoList(buildRecommendSkuInfoList(CollUtil.newArrayList(skuCodeMap.keySet()))).build());
        Map<String, MedicineDetailInfoVO> medicineDetailInfosMap = medicineDetailInfos.stream().collect(toMap(MedicineDetailInfoVO::getSkuCode, Function.identity()));

        List<MatchRecommendSkuBO> recommendSkuBOS = Lists.newArrayListWithCapacity(medicineDetailInfos.size());
        for (MedicineDetailInfoVO medicineDetailInfo : medicineDetailInfos) {
            recommendSkuBOS.add(new MatchRecommendSkuBO(medicineDetailInfo.getSkuCode(), medicineDetailInfo.getOldSkuCode(), skuCodeMap.get(medicineDetailInfo.getSkuCode())));
        }

        //符合种类的全部查出，内存中处理数量问题
        List<RecommendPrescriptionVO> prescriptionVOS = prescriptionRecommendService.getMatchPrescriptionRecommendByDrugType(recommendSkuBOS, rpMatchRecommendRequest.getDoctorId());
        if (CollUtil.isNotEmpty(prescriptionVOS)) {
            //优先级1(全匹配规则：种类、数量必须一致)：找出数量完全一致或者药品数量全部为推荐方药品数量的倍数的数据
            RecommendPrescriptionVO recommendPrescriptionVO = allMatchRecommendPrescription(participateInMatchingDrugs, prescriptionVOS);
            if (Objects.nonNull(recommendPrescriptionVO)) {
                //一般不会存在两个一模一样药品的推荐处方
                sourceRpMedicationInfos = sourceRpMedicationInfos.stream().filter(r -> ObjectUtil.notEqual(r.getRpType(), RpMatchTypeEnum.SINGLE_DRUG.getType())).collect(Collectors.toList());
                //已存在的推荐处方合并数量
                for (RpMedicationInfoReq rpInfo : sourceRpMedicationInfos) {
                    if (ObjectUtil.equal(rpInfo.getRpType(), RpMatchTypeEnum.RECOMMENDED_PRESCRIPTION.getType()) && ObjectUtil.equal(rpInfo.getRpCode(), recommendPrescriptionVO.getPrescriptionSn())) {
                        rpInfo.setRpNum(rpInfo.getRpNum() + recommendPrescriptionVO.getMatchMultiple());
                        rpMatchRecommendRequest.setRpMedicationInfos(sourceRpMedicationInfos);
                        // 处理组合方sku
                        List<RpMedicationInfoReq.IncludingSku> includingSkuList = buildIncludingSkuList(recommendPrescriptionVO.getSkus());
                        RpMedicationInfoReq rpMedicationInfoReq = createRpMedicationInfoReq(rpInfo, includingSkuList, recommendPrescriptionVO.getMatchMultiple());
                        // 调用处理方法
                        handleSingleSku(sourceRpMedicationInfos, allSourceSku, rpMedicationInfoReq);
                        return;
                    }
                }

                RpMedicationInfoReq addRp = new RpMedicationInfoReq();
                addRp.setRpType(RpMatchTypeEnum.RECOMMENDED_PRESCRIPTION.getType());
                addRp.setRpCode(recommendPrescriptionVO.getPrescriptionSn());
                addRp.setRpName(recommendPrescriptionVO.getName());
                addRp.setRpNum(recommendPrescriptionVO.getMatchMultiple());
                addRp.setRpState(recommendPrescriptionVO.getInvalid());
                List<RpMedicationInfoReq.IncludingSku> includingSkus = recommendPrescriptionVO.getSkus().stream()
                        .map(sku -> {
                            String skuCode = sku.getSkuCode();
                            MedicineDetailInfoVO medicineDetailInfo = medicineDetailInfosMap.get(skuCode);
                            long sum = Optional.ofNullable(medicineDetailInfo)
                                    .map(MedicineDetailInfoVO::getSkuCanStockDTOList)
                                    .orElse(Collections.emptyList()).stream()
                                    .mapToLong(SkuCanStockDTO::getAvailableQuantity).sum();
                            BigDecimal price = BigDecimalUtil.F2Y(Optional.ofNullable(medicineDetailInfo)
                                    .map(MedicineDetailInfoVO::getPrice)
                                    .map(NumberUtil::toBigDecimal).orElse(BigDecimal.ZERO));
                            return RpMedicationInfoReq.IncludingSku.builder()
                                    .skuId(sku.getSkuId()).skuCode(skuCode).skuName(sku.getName()).skuNum(sku.getQuantity())
                                    .skuState(medicineDetailInfo.getSkuStatus()).productType(medicineDetailInfo.getSkuType()).stockQuantity(sum).skuPrice(price).build();
                        }).collect(Collectors.toList());
                addRp.setIncludingSkuList(includingSkus);
                sourceRpMedicationInfos.add(addRp);
                handleSingleSku(sourceRpMedicationInfos, allSourceSku, addRp);
                rpMatchRecommendRequest.setRpMedicationInfos(sourceRpMedicationInfos);
            } else {
                //(药品种类一致，数量差一):
                List<RecommendPrescriptionVO> prescriptionVos = oneLessMatchRecommendPrescription(participateInMatchingDrugs, prescriptionVOS);
                if (CollUtil.isNotEmpty(prescriptionVos)) {
                    rpMatchRecommendRequest.setExistMatchRecommendPrescriptionSns(prescriptionVos.stream().map(RecommendPrescriptionVO::getPrescriptionSn).collect(Collectors.toList()));
                    rpMatchRecommendRequest.setExistMatchRecommendPrescription(Boolean.TRUE);
                }

                //处理组合方单药品
                Map<String, RpMedicationInfoReq> rpMedicationMap = allSourceSku.stream()
                        .collect(Collectors.toMap(s -> s.getRpType() + "-" + s.getRpCode(), s -> s, (v1, v2) -> v1));
                for (RpMedicationInfoReq infoReq : sourceRpMedicationInfos) {
                    if (ObjectUtil.notEqual(infoReq.getRpType(), RpMatchTypeEnum.SINGLE_DRUG.getType())) {
                        continue;
                    }
                    String key = infoReq.getRpType() + "-" + infoReq.getRpCode();
                    RpMedicationInfoReq rpMedicationInfoReq = rpMedicationMap.get(key);
                    if (ObjectUtil.isNotNull(rpMedicationInfoReq) && !NumberUtil.equals(infoReq.getRpNum(), rpMedicationInfoReq.getRpNum())) {
                        infoReq.setRpNum(rpMedicationInfoReq.getRpNum());
                    }
                }
            }
        } else {
            Map<String, RpMedicationInfoReq> rpMap = allSourceSku.stream()
                    .filter(s -> ObjectUtil.equals(s.getRpType(), RpMatchTypeEnum.SINGLE_DRUG.getType()))
                    .collect(Collectors.toMap(RpMedicationInfoReq::getRpCode, s -> s, (v1, v2) -> v1));
            for (RpMedicationInfoReq infoReq : sourceRpMedicationInfos) {
                if (ObjectUtil.notEqual(infoReq.getRpType(), RpMatchTypeEnum.SINGLE_DRUG.getType())) {
                    continue;
                }
                String rpCode = infoReq.getRpCode();
                RpMedicationInfoReq rpMedicationInfoReq = rpMap.get(rpCode);
                if (ObjectUtil.isNull(rpMedicationInfoReq)) {
                    log.error("单药品不存在,code:{}", infoReq.getRpCode());
                    continue;
                }
                if (!NumberUtil.equals(rpMedicationInfoReq.getRpNum(), infoReq.getRpNum())) {
                    infoReq.setRpNum(rpMedicationInfoReq.getRpNum());
                }
            }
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


    /**
     * 参与匹配推荐处方的单药品
     *
     * @param rpMatchRecommendRequest
     * @return
     */

    private List<RpMedicationInfoReq> participateInMatchSkus(RpMatchRecommendRequest rpMatchRecommendRequest) {
        List<RpMedicationInfoReq> rpMedicationInfos = rpMatchRecommendRequest.getRpMedicationInfos();
        if (CollUtil.isEmpty(rpMedicationInfos)) {
            return Collections.emptyList();
        }

        //筛出推荐处方、套餐和单药品
//        List<RpMedicationInfoReq> recommendPresList = rpMedicationInfos.stream().filter(r -> ObjectUtil.equal(r.getRpType(), RpMatchTypeEnum.RECOMMENDED_PRESCRIPTION.getType())).collect(Collectors.toList());
        List<RpMedicationInfoReq> packages = rpMedicationInfos.stream().filter(r -> ObjectUtil.equal(r.getRpType(), RpMatchTypeEnum.PACKAGE.getType())).collect(Collectors.toList());
        List<RpMedicationInfoReq> singDrugList = rpMedicationInfos.stream().filter(r -> ObjectUtil.equal(r.getRpType(), RpMatchTypeEnum.SINGLE_DRUG.getType())).collect(Collectors.toList());

        //过滤已存在推荐方中的sku，不参与推荐
        if (CollUtil.isNotEmpty(singDrugList)) {
            Iterator<RpMedicationInfoReq> iterator = singDrugList.iterator();
            while (iterator.hasNext()) {
                RpMedicationInfoReq rpMedicationInfoReq = iterator.next();
                List<RpMedicationInfoReq.SkuSource> skuSourceList = rpMedicationInfoReq.getSkuSourceList();
                if (CollUtil.isNotEmpty(skuSourceList)) {
                    List<RpMedicationInfoReq.SkuSource> addSkuList = skuSourceList.stream()
                            .filter(s -> ObjectUtil.equals(s.getSourceType(), EventRecordSkuSourceTypeEnum.MANUALLY_ADD.getCode()))
                            .collect(Collectors.toList());
                    if (CollUtil.isEmpty(addSkuList)) {
                        // 使用 iterator 的 remove 方法来安全删除
                        iterator.remove();
                    } else {
                        // 修改参与匹配推荐处方的 sku 数量
                        RpMedicationInfoReq.SkuSource skuSource = addSkuList.stream().findFirst().get();
                        rpMedicationInfoReq.setRpNum(skuSource.getSkuNum());
                    }
                }
            }
        }

//        if (CollUtil.isNotEmpty(recommendPresList)) {
//
//            //查询推荐处方
//            List<String> prescriptionSns = recommendPresList.stream().map(RpMedicationInfoReq::getRpCode).collect(Collectors.toList());
//            List<RecommendPrescriptionVO> prescriptionRecommends = prescriptionRecommendService.getPrescriptionRecommendedByPrescriptionSns(prescriptionSns);
//
//            //查询推荐处方中的sku
//            List<Sku> skus = prescriptionRecommends.stream().flatMap(vo -> vo.getSkus().stream()).collect(Collectors.toList());
//            List<String> skuCodes = skus.stream().map(Sku::getSkuCode).collect(Collectors.toList());
//            List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(MedicineDetailReq.builder().enableCompatibleOld(Boolean.TRUE).agencyId(Long.valueOf(AgencyContant.HAINAN_AGENCY)).recommendSkuInfoList(buildRecommendSkuInfoList(skuCodes)).build());
//
//
//            //过滤推荐处方的sku
//            if (CollUtil.isNotEmpty(medicineDetailInfoVOS)) {
//                Set<String> medicineSkuCodes = medicineDetailInfoVOS.stream().map(MedicineDetailInfoVO::getSkuCode).collect(Collectors.toSet());
//                singDrugList = singDrugList.stream().filter(r -> !medicineSkuCodes.contains(r.getRpCode())).collect(Collectors.toList());
//            }
//        }

        //过滤已存在套餐中的sku，不参推荐
        if (CollUtil.isNotEmpty(packages)) {

            //查询套餐
            List<String> packageCodes = packages.stream().map(RpMedicationInfoReq::getRpCode).collect(Collectors.toList());
            List<PackageDetailResponse> packageDetailInfoList = mallServicePlus.getPackageDetailInfoList(PackageDetailReq.builder().needQueryStock(Boolean.TRUE).allowQueryLabelInfo(Boolean.FALSE).packageCodeList(packageCodes).build());

            //过滤套餐中的sku
            if (CollUtil.isNotEmpty(packageDetailInfoList)) {
                Set<String> skuCodes = packageDetailInfoList.stream().map(pd -> pd.getPackageSkuInfo().getSkuCode()).collect(Collectors.toSet());
                singDrugList = singDrugList.stream().filter(r -> !skuCodes.contains(r.getRpCode())).collect(Collectors.toList());
            }
        }
        return singDrugList;
    }


    /**
     * 完全匹配只返回一个(种类且数量一致，或者种类一致，数量为倍数)
     *
     * @param singDrugList
     * @param recommendPrescriptionVOList
     * @return
     */
    private RecommendPrescriptionVO allMatchRecommendPrescription(List<RpMedicationInfoReq> singDrugList, List<RecommendPrescriptionVO> recommendPrescriptionVOList) {

        if (CollectionUtil.isEmpty(singDrugList) || CollUtil.isEmpty(recommendPrescriptionVOList)) {
            return null;
        }
        List<RecommendPrescriptionVO> matchedPrescriptions = new ArrayList<>();

        for (RecommendPrescriptionVO prescription : recommendPrescriptionVOList) {
            List<Sku> prescriptionSkus = prescription.getSkus();

            boolean isExactMatch = true;
            boolean isMultipleMatch = true;
            Integer multipleFactor = null;

            for (RpMedicationInfoReq inputDrug : singDrugList) {
                Sku matchedSku = prescriptionSkus.stream()
                        .filter(drug -> drug.getSkuCode().equals(inputDrug.getRpCode()))
                        .findFirst().orElse(null);

                if (matchedSku == null) {
                    isExactMatch = false;
                    isMultipleMatch = false;
                    break; // 如果有任何一个药品没有匹配到，跳过这个处方
                }

                int expectedNum = inputDrug.getRpNum();
                int actualNum = matchedSku.getQuantity();

                // 检查能否整除
                if (expectedNum % actualNum != 0) {
                    isExactMatch = false;
                    isMultipleMatch = false;
                    break;
                }
                int factor = expectedNum / actualNum;
                // 发现数量不相等时标记非完全匹配
                if (factor != 1) {
                    isExactMatch = false;
                }
                // 首次遇到药品：记录倍数因子
                if (multipleFactor == null) {
                    multipleFactor = factor;
                } else if (multipleFactor != factor) {
                    // 后续药品：检查倍数因子一致性
                    isMultipleMatch = false;
                    break;
                }
//                if (actualNum != expectedNum) {
//                    isExactMatch = false; // 数量不完全一致
//                    // 检查倍数关系
//                    if (expectedNum % actualNum != 0) {
//                        isMultipleMatch = false; // 不是倍数关系
//                        break;
//                    } else {
//
//                        if (multipleFactor == null) {
//                            multipleFactor = factor;
//                        } else if (!multipleFactor.equals(factor)) {
//                            isMultipleMatch = false; // 倍数因子不一致
//                            break;
//                        }
//                    }
//                } else {
//                    if (multipleFactor != null) {
//                        isMultipleMatch = false; // 如果有倍数因子，但是当前药品数量一致，则不匹配
//                        break;
//                    }
//                }
            }

            // 如果完全一致或为相同倍数关系，则加入到结果列表中
            if (isExactMatch || isMultipleMatch) {
                prescription.setMatchMultiple(Optional.ofNullable(multipleFactor).orElse(1));
                matchedPrescriptions.add(prescription);
            }
        }

        if (CollectionUtil.isEmpty(matchedPrescriptions)) {
            return null;
        }

        matchedPrescriptions = matchedPrescriptions.stream()
                .sorted(Comparator.comparingInt(RecommendPrescriptionVO::getMatchMultiple).reversed())
                .collect(Collectors.toList());

        if (matchedPrescriptions.size() > 1) {
            //返回医生政策提成最高的
            List<QueryPrescriptionRecommendPolicyResponse> policys = productFeignPlus.queryPrescriptionRecommendPolicy(matchedPrescriptions.stream().map(RecommendPrescriptionVO::getPrescriptionSn).collect(Collectors.toSet()));
            if (CollUtil.isEmpty(policys)) {
                return matchedPrescriptions.stream().findFirst().orElse(null);
            } else {
                Map<String, QueryPrescriptionRecommendPolicyResponse> policyMap = policys.stream().collect(toMap(QueryPrescriptionRecommendPolicyResponse::getSkuCode, dto -> dto, (v1, v2) -> v1));
                return matchedPrescriptions.stream()
                        .max(Comparator.comparing(matchedPrescription -> {
                            QueryPrescriptionRecommendPolicyResponse policy = policyMap.get(matchedPrescription.getPrescriptionSn());
                            return ObjectUtil.isNotNull(policy) ? policy.getPolicyValue().multiply(BigDecimal.valueOf(matchedPrescription.getMatchMultiple())) : BigDecimal.ZERO;
                        })).orElse(null);
            }
        } else {
            return matchedPrescriptions.stream().findFirst().get();
        }
    }

    /**
     * 推荐处方药品种类一致，某类药差一盒
     *
     * @param singDrugList
     * @param recommendPrescriptionVOList
     * @return
     */
    private List<RecommendPrescriptionVO> oneLessMatchRecommendPrescription(List<RpMedicationInfoReq> singDrugList, List<RecommendPrescriptionVO> recommendPrescriptionVOList) {

        if (CollectionUtil.isEmpty(singDrugList) || CollUtil.isEmpty(recommendPrescriptionVOList)) {
            return Collections.emptyList();
        }
        List<RecommendPrescriptionVO> matchedPrescriptions = new ArrayList<>();
        for (RecommendPrescriptionVO prescription : recommendPrescriptionVOList) {
            List<Sku> prescriptionSkus = prescription.getSkus();

            boolean isMatch = true;
            boolean hasToleranceApplied = false;

            for (RpMedicationInfoReq inputDrug : singDrugList) {
                // 在处方中找到匹配的药品
                Sku matchedSku = prescriptionSkus.stream()
                        .filter(drug -> drug.getSkuCode().equals(inputDrug.getRpCode()))
                        .findFirst()
                        .orElse(null);
                if (matchedSku == null) {
                    isMatch = false;
                    break; // 如果有任何一个药品没有匹配到，跳过这个处方
                }
                int expectedNum = inputDrug.getRpNum();
                int actualNum = matchedSku.getQuantity();

                if (actualNum != expectedNum) {
                    if (actualNum - 1 == expectedNum && !hasToleranceApplied) {
                        hasToleranceApplied = true; // 允许一个药品少一盒
                    } else {
                        isMatch = false; // 超出容忍度或出现第二个不匹配项
                        break;
                    }
                }
            }
            if (isMatch) {
                matchedPrescriptions.add(prescription);
            }
        }
        return matchedPrescriptions;
    }


    private void existMatchRecommendPrescription(RpMatchRecommendRequest rpMatchRecommendRequest, String prescriptionSn) {
        rpMatchRecommendRequest.setExistMatchRecommendPrescription(Boolean.TRUE);
        List<String> existMatchPrescriptionSns = rpMatchRecommendRequest.getExistMatchRecommendPrescriptionSns();
        if (CollUtil.isEmpty(existMatchPrescriptionSns)) {
            existMatchPrescriptionSns = new ArrayList<>();
        }
        existMatchPrescriptionSns.add(prescriptionSn);
        rpMatchRecommendRequest.setExistMatchRecommendPrescriptionSns(existMatchPrescriptionSns);
    }

    private void handleSingleSku(List<RpMedicationInfoReq> sourceRpMedicationInfos, List<RpMedicationInfoReq> allSourceSku, RpMedicationInfoReq recommendPreRp) {
        // 参数检查，提前返回避免冗余处理
        if (CollUtil.isEmpty(allSourceSku) || ObjectUtil.isNull(recommendPreRp)) {
            return;
        }

        // 获取符合条件的单品药品
        Map<String, RpMedicationInfoReq> rpMap = allSourceSku.stream()
                .filter(s -> ObjectUtil.equals(s.getRpType(), RpMatchTypeEnum.SINGLE_DRUG.getType()))
                .collect(Collectors.toMap(RpMedicationInfoReq::getRpCode, s -> s, (v1, v2) -> v1));

        // 如果没有符合条件的药品，提前返回
        if (MapUtil.isEmpty(rpMap)) {
            return;
        }

        Map<String, RpMedicationInfoReq> rpMedicationMap = sourceRpMedicationInfos.stream().collect(Collectors.toMap(s -> s.getRpType() + "-" + s.getRpCode(), s -> s, (v1, v2) -> v1));
        rpMap.forEach((k, v) -> {
            RpMedicationInfoReq rpMedicationInfoReq = rpMedicationMap.get(RpMatchTypeEnum.SINGLE_DRUG.getType() + "-" + k);
            List<RpMedicationInfoReq.IncludingSku> includingSkuList = Optional.of(recommendPreRp.getIncludingSkuList()).orElse(Lists.newArrayList()).stream().filter(s -> StrUtil.equals(s.getSkuCode(), k)).collect(Collectors.toList());
            if (ObjectUtil.isNull(rpMedicationInfoReq) && CollUtil.isEmpty(includingSkuList)) {
                sourceRpMedicationInfos.add(v);
            } else {
                if (CollUtil.isEmpty(includingSkuList)) {
                    log.warn("匹配推荐处方中sku为空,code:{}", recommendPreRp.getRpCode());
                    return;
                }
                for (RpMedicationInfoReq.IncludingSku sku : includingSkuList) {
                    BigDecimal rpNum = NumberUtil.toBigDecimal(v.getRpNum());
                    BigDecimal skuNum = NumberUtil.mul(sku.getSkuNum(), recommendPreRp.getRpNum());
                    // 判断推荐数量是否大于Rp药品的数量，如果是则新增Rp信息
                    if (NumberUtil.isGreater(NumberUtil.toBigDecimal(rpNum), skuNum)) {
                        RpMedicationInfoReq singleDrug = new RpMedicationInfoReq();
                        singleDrug.setRpType(RpMatchTypeEnum.SINGLE_DRUG.getType());
                        singleDrug.setRpCode(v.getRpCode());
                        singleDrug.setRpName(v.getRpName());
                        singleDrug.setRpNum(NumberUtil.sub(rpNum, skuNum).intValue());
                        sourceRpMedicationInfos.add(singleDrug);
                    }
                }
            }
        });
    }

    private List<RpMedicationInfoReq.IncludingSku> buildIncludingSkuList(List<Sku> skus) {
        List<RpMedicationInfoReq.IncludingSku> includingSkuList = new ArrayList<>();
        for (Sku sku : skus) {
            RpMedicationInfoReq.IncludingSku includingSku = new RpMedicationInfoReq.IncludingSku();
            includingSku.setSkuId(sku.getSkuId());
            includingSku.setSkuCode(sku.getSkuCode());
            includingSku.setSkuName(sku.getName());
            includingSku.setSkuNum(sku.getQuantity());
            includingSkuList.add(includingSku);
        }
        return includingSkuList;
    }

    private RpMedicationInfoReq createRpMedicationInfoReq(RpMedicationInfoReq rpInfo, List<RpMedicationInfoReq.IncludingSku> includingSkuList, int matchMultiple) {
        RpMedicationInfoReq rpMedicationInfoReq = BeanUtil.copyProperties(rpInfo, RpMedicationInfoReq.class);
        rpMedicationInfoReq.setRpNum(matchMultiple);
        rpMedicationInfoReq.setIncludingSkuList(includingSkuList);
        return rpMedicationInfoReq;
    }

}
