package com.naiterui.ehp.bs.recommend.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.dto.recommend.SkuInfo;
import com.drstrong.health.common.dto.recommend.UnionPrescriptionInfoDTO;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.mq.DealRecomRelationMqMsg;
import com.drstrong.health.common.mq.VirtualCombinationMqMsg;
import com.drstrong.health.common.request.prescription.RecommendationModifiedReq;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.vo.recom.RecomItemParamVO;
import com.drstrong.health.product.model.dto.product.GenerateCombinedProductCodeDTO;
import com.drstrong.health.product.model.dto.product.MedicineDetailInfoVO;
import com.drstrong.health.product.model.enums.DelFlagEnum;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.product.model.request.product.MedicineDetailReq;
import com.drstrong.health.product.model.request.product.RecommendSkuInfo;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.recommend.bean.PrescriptionRecommendationRelation;
import com.naiterui.ehp.bs.recommend.bean.combination.CombinationPrescriptionVirtualEntity;
import com.naiterui.ehp.bs.recommend.dto.CombinationPrescriptionInfoDTO;
import com.naiterui.ehp.bs.recommend.mapper.PrescriptionRecommendationRelationMapper;
import com.naiterui.ehp.bs.recommend.remote.plus.ProductFeignPlus;
import com.naiterui.ehp.bs.recommend.service.IPrescriptionRecommendationRelationService;
import com.naiterui.ehp.bs.recommend.service.combination.ICombinationPrescriptionService;
import com.naiterui.ehp.bs.recommend.service.combination.ICombinationPrescriptionVirtualService;
import com.naiterui.ehp.bs.recommend.util.PropertyValueConstants;
import com.naiterui.ehp.bs.recommend.util.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Slf4j
public class PrescriptionRecommendationRelationServiceImpl extends ServiceImpl<PrescriptionRecommendationRelationMapper, PrescriptionRecommendationRelation> implements IPrescriptionRecommendationRelationService {

    @Resource
    private ICombinationPrescriptionService combinationPrescriptionService;

    @Resource
    private ProductFeignPlus productFeignPlus;

    @Resource
    private ICombinationPrescriptionVirtualService combinationPrescriptionVirtualService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void dealRecomRelation(DealRecomRelationMqMsg dealRecomRelationMqMsg) {
        List<String> recomTemplateSnList = dealRecomRelationMqMsg.getRecomTemplateSnList();
        if (CollUtil.isEmpty(recomTemplateSnList)) {
            log.warn("dealRecomRelation 推荐方模板编号列表为空");
            return;
        }
        //过滤掉R开头的推荐处方模板编号
        recomTemplateSnList = recomTemplateSnList.stream().filter(i -> !i.startsWith(ProductTypeEnum.PRESCRIPTION_RECOMMEND.getMark())).collect(Collectors.toList());
        if (CollUtil.isEmpty(recomTemplateSnList)) {
            log.warn("dealRecomRelation 推荐方模板编号列表为空");
            return;
        }
        //西药列表
        List<RecomItemParamVO> westernMedicines = dealRecomRelationMqMsg.getWesternMedicines();
        //健康用品列表
        List<SkuInfo> healthProducts = dealRecomRelationMqMsg.getHealthProducts();
        //协定方列表
        List<UnionPrescriptionInfoDTO> protocolPrescriptions = dealRecomRelationMqMsg.getProtocolPrescriptions();
        if (CollUtil.isEmpty(westernMedicines) && CollUtil.isEmpty(healthProducts) && CollUtil.isEmpty(protocolPrescriptions)) {
            log.warn("dealRecomRelation 西药药品列表、健康用品列表、协定方列表为空");
            return;
        }


        String parentInstanceSn = dealRecomRelationMqMsg.getParentInstanceSn();
        if (StrUtil.isBlank(parentInstanceSn)) {
            log.warn("dealRecomRelation 处方父编号为空");
            return;
        }
        List<String> virtualSnList = recomTemplateSnList.stream().filter(i -> i.startsWith(ProductTypeEnum.VIRTUAL_COMBINATION_PRESCRIPTION.getMark())).collect(Collectors.toList());
        Map<String, CombinationPrescriptionVirtualEntity> virtualEntityMap = combinationPrescriptionVirtualService.queryVirtualCombinationMapBySnList(virtualSnList);
        // 转换上一次治疗方案SN为推荐方SN
        List<String> modifiedList = recomTemplateSnList.stream()
                .flatMap(s -> {
                    if (s.startsWith(PropertyValueConstants.UNITE_PRESCRIPTION_SN_PRE)) {
                        String treatmentAndCombinationSnRedisKey = RedisKeyGenerator.getSaveTreatmentAndCombinationSn(s);
                        String associationCombinationSn = RedisUtils.getString(treatmentAndCombinationSnRedisKey);
                        return (ObjectUtil.isNotNull(associationCombinationSn)) ? Stream.of(associationCombinationSn) : Stream.empty();
                    } else if (s.startsWith(PropertyValueConstants.VIRTUAL_COMBINATION_PRESCRIPTION_SN_PRE)) {
                        if (MapUtil.isNotEmpty(virtualEntityMap)) {
                            CombinationPrescriptionVirtualEntity combinationPrescriptionVirtualEntity = virtualEntityMap.get(s);
                            return (ObjectUtil.isNotNull(combinationPrescriptionVirtualEntity) ? Stream.of(combinationPrescriptionVirtualEntity.getCombinationSn()) : Stream.empty());
                        } else {
                            return Stream.empty();
                        }
                    } else {
                        return Stream.of(s);
                    }
                })
                .collect(Collectors.toList());
        recomTemplateSnList.clear();
        recomTemplateSnList.addAll(modifiedList);

        //查询推荐方和推荐方详情
        List<CombinationPrescriptionInfoDTO> combinationPrescriptionEntityList = combinationPrescriptionService.queryCombinationAndDetail(recomTemplateSnList);
        if (CollUtil.isEmpty(combinationPrescriptionEntityList)) {
            log.warn("dealRecomRelation 推荐方不存在");
            return;
        }
        //父处方和推荐方关联数据的匹配结果存入数据库
        List<PrescriptionRecommendationRelation> relations = new ArrayList<>();
        for (String s : recomTemplateSnList) {
            PrescriptionRecommendationRelation relation = new PrescriptionRecommendationRelation();
            relation.setParentSn(parentInstanceSn);
            relation.setRecommendationSn(s);
            PrescriptionRecommendationRelation.PrescriptionRecommendationRelationSnapshot snapshot = BeanUtil.copyProperties(dealRecomRelationMqMsg, PrescriptionRecommendationRelation.PrescriptionRecommendationRelationSnapshot.class);
            relation.setSnapshotJson(snapshot);
            relations.add(relation);
        }
        this.saveBatch(relations);
    }

    private Map<String, Integer> getPrescriptionNumMap(Map<String, List<CombinationPrescriptionInfoDTO>> map,
                                                       List<RecomItemParamVO> westernMedicines,
                                                       List<SkuInfo> healthProducts,
                                                       List<UnionPrescriptionInfoDTO> protocolPrescriptions) {
        Map<String, Integer> numResults = new HashMap<>();
        //开多个推荐方的时候，需要将计算完之后的数量减去，避免重复计算到其他推荐方
        List<RecomItemParamVO> westernMedicinesTemp = new ArrayList<>(westernMedicines);
        List<SkuInfo> healthProductsTemp = new ArrayList<>(healthProducts);
        List<UnionPrescriptionInfoDTO> protocolPrescriptionsTemp = new ArrayList<>(protocolPrescriptions);
        for (Map.Entry<String, List<CombinationPrescriptionInfoDTO>> entry : map.entrySet()) {
            String templateId = entry.getKey();
            List<CombinationPrescriptionInfoDTO> templateMedicines = entry.getValue();

            // 提取模板中的西药、健康用品和协定方药品（如果存在）
            List<CombinationPrescriptionInfoDTO> templateWestern = templateMedicines.stream()
                    .filter(item -> (ProductTypeEnum.MEDICINE.getCode().equals(item.getMedicationType()) || ProductTypeEnum.CHINESE_PATENT.getCode().equals(item.getMedicationType())))
                    .collect(Collectors.toList());

            List<CombinationPrescriptionInfoDTO> templateHealthProducts = templateMedicines.stream()
                    .filter(item -> ProductTypeEnum.HEALTH.getCode().equals(item.getMedicationType()))
                    .collect(Collectors.toList());

            List<CombinationPrescriptionInfoDTO> templateProtocol = templateMedicines.stream()
                    .filter(item -> ProductTypeEnum.AGREEMENT_COMBINATION.getCode().equals(item.getMedicationType()))
                    .collect(Collectors.toList());

            // 计算每个推荐方的开具数量
            int recommendedCount = calculateRecommendedCount(templateWestern,
                    westernMedicinesTemp,
                    templateHealthProducts,
                    healthProductsTemp,
                    templateProtocol,
                    protocolPrescriptionsTemp);

            log.info("dealRecomRelation templateId:{},recommendedCount:{}", templateId, recommendedCount);
            // 将计算结果存入Map
            numResults.put(templateId, recommendedCount);

        }
        return numResults;
    }

    private int calculateRecommendedCount(List<CombinationPrescriptionInfoDTO> templateWestern,
                                          List<RecomItemParamVO> westernMedicinesTemp,
                                          List<CombinationPrescriptionInfoDTO> templateHealthProducts,
                                          List<SkuInfo> healthProductsTemp,
                                          List<CombinationPrescriptionInfoDTO> templateProtocol,
                                          List<UnionPrescriptionInfoDTO> protocolPrescriptionsTemp) {
        int minCount = Integer.MAX_VALUE;

        // 计算西药的倍数
        for (CombinationPrescriptionInfoDTO westernMedicine : templateWestern) {
            int requiredCount = westernMedicine.getMedicineNum();
            String skuCode = westernMedicine.getMedicineCode();

            // 获取剩余药品数量
            int availableCount = westernMedicinesTemp.stream()
                    .filter(item -> item.getMedicineCode().equals(skuCode))
                    .mapToInt(RecomItemParamVO::getQuantity)
                    .sum();

            int multiples = availableCount / requiredCount;
            minCount = Math.min(minCount, multiples);

            // 更新剩余数量
            for (RecomItemParamVO item : westernMedicinesTemp) {
                if (item.getMedicineCode().equals(skuCode)) {
                    int remaining = item.getQuantity() - (multiples * requiredCount);
                    // 防止数量为负
                    item.setQuantity(Math.max(remaining, 0));
                }
            }
        }

        // 计算健康用品的倍数
        for (CombinationPrescriptionInfoDTO healthProduct : templateHealthProducts) {
            int requiredCount = healthProduct.getMedicineNum();
            String skuCode = healthProduct.getMedicineCode();

            // 获取剩余药品数量
            int availableCount = healthProductsTemp.stream()
                    .filter(item -> item.getSkuCode().equals(skuCode))
                    .mapToInt(SkuInfo::getQuantity)
                    .sum();

            int multiples = availableCount / requiredCount;
            minCount = Math.min(minCount, multiples);

            // 更新剩余数量
            for (SkuInfo item : healthProductsTemp) {
                if (item.getSkuCode().equals(skuCode)) {
                    int remaining = item.getQuantity() - (multiples * requiredCount);
                    // 防止数量为负
                    item.setQuantity(Math.max(remaining, 0));
                }
            }
        }

        // 计算协定方的倍数
        for (CombinationPrescriptionInfoDTO protocol : templateProtocol) {
            int requiredCount = protocol.getMedicineNum();
            String skuCode = protocol.getMedicineCode();

            // 获取剩余药品数量
            int availableCount = protocolPrescriptionsTemp.stream()
                    .filter(item -> item.getPrescriptionSn().equals(skuCode))
                    .mapToInt(UnionPrescriptionInfoDTO::getNum)
                    .sum();

            int multiples = availableCount / requiredCount;
            minCount = Math.min(minCount, multiples);

            // 更新剩余数量
            for (UnionPrescriptionInfoDTO item : protocolPrescriptionsTemp) {
                if (item.getPrescriptionSn().equals(skuCode)) {
                    int remaining = item.getNum() - (multiples * requiredCount);
                    // 防止数量为负
                    item.setNum(Math.max(remaining, 0));
                }
            }
        }

        // 如果任一类不满足倍数条件，推荐方数量为1
        if (minCount == Integer.MAX_VALUE) {
            return 1;
        }
        // 返回推荐方的数量
        return minCount;
    }

    public Map<String, Boolean> getPrescriptionMatchResults(
            Map<String, List<CombinationPrescriptionInfoDTO>> map,
            List<RecomItemParamVO> westernMedicines,
            List<SkuInfo> healthProducts,
            List<UnionPrescriptionInfoDTO> protocolPrescriptions) {

        Map<String, Boolean> matchResults = new HashMap<>();

        // 遍历推荐方模板
        for (Map.Entry<String, List<CombinationPrescriptionInfoDTO>> entry : map.entrySet()) {
            String templateId = entry.getKey();
            List<CombinationPrescriptionInfoDTO> templateMedicines = entry.getValue();

            // 提取模板中的西药、健康用品和协定方药品（如果存在）
            List<CombinationPrescriptionInfoDTO> templateWestern = templateMedicines.stream().filter(item -> (ProductTypeEnum.MEDICINE.getCode().equals(item.getMedicationType()) || ProductTypeEnum.CHINESE_PATENT.getCode().equals(item.getMedicationType()))).collect(Collectors.toList());

            List<CombinationPrescriptionInfoDTO> templateHealthProducts = templateMedicines.stream().filter(item -> ProductTypeEnum.HEALTH.getCode().equals(item.getMedicationType())).collect(Collectors.toList());

            List<CombinationPrescriptionInfoDTO> templateProtocol = templateMedicines.stream().filter(item -> ProductTypeEnum.AGREEMENT_COMBINATION.getCode().equals(item.getMedicationType())).collect(Collectors.toList());

            // 比较逻辑，逐一检查是否匹配
            boolean westernMatch = isListMatch(westernMedicines, templateWestern, RecomItemParamVO::getMedicineCode, RecomItemParamVO::getQuantity);

            boolean healthMatch = isListMatch(healthProducts, templateHealthProducts, SkuInfo::getMedicineCode, SkuInfo::getQuantity);

            boolean protocolMatch = isListMatch(protocolPrescriptions, templateProtocol, UnionPrescriptionInfoDTO::getPrescriptionSn, UnionPrescriptionInfoDTO::getNum);

            log.info("匹配结果templateId:{}, westernMatch:{}, healthMatch:{}, protocolMatch:{}", templateId, westernMatch, healthMatch, protocolMatch);
            // 判断当前模板是否完全匹配
            boolean isMatched = westernMatch && healthMatch && protocolMatch;

            // 存入匹配结果
            matchResults.put(templateId, isMatched);
        }

        return matchResults;
    }

    // 工具方法：比较两组药品列表是否完全一致（按 code 和 num 比较）
    private <T, U> boolean isListMatch(List<T> doctorList, List<U> templateList, Function<T, String> doctorCodeExtractor, Function<T, Integer> doctorNumExtractor) {
        // 如果模板中没有该类药品，则医生开方列表必须为空
        if (templateList == null || templateList.isEmpty()) {
            return doctorList == null || doctorList.isEmpty();
        }
        // 提取医生开的药品种类
        Set<String> doctorCodes = doctorList.stream().map(doctorCodeExtractor).collect(Collectors.toSet());

        // 提取模板中的药品种类
        Set<String> templateCodes = templateList.stream().map(templateItem -> ((CombinationPrescriptionInfoDTO) templateItem).getMedicineCode()).collect(Collectors.toSet());

        // 判断药品种类是否完全相同
        return doctorCodes.equals(templateCodes);
    }


    private void dealMedicineCode(List<RecomItemParamVO> westernMedicines, List<SkuInfo> healthProducts) {
        List<Long> westernMedicinesSkuIds = westernMedicines.stream().map(RecomItemParamVO::getSkuId).collect(Collectors.toList());
        List<Long> healthProductsSkuIds = healthProducts.stream().map(SkuInfo::getSkuId).collect(Collectors.toList());
        List<MedicineDetailInfoVO> medicineDetailInfoVOS = productFeignPlus.queryMedicineDetailInfoVOList(setQueryParams(westernMedicinesSkuIds, healthProductsSkuIds));
        // 将 medicineDetailInfoVOS 转换成 Map
        Map<Long, String> skuIdToSkuCodeMap = medicineDetailInfoVOS.stream().collect(Collectors.toMap(MedicineDetailInfoVO::getSkuId, MedicineDetailInfoVO::getSkuCode));

        // 遍历 westernMedicines 并设置 medicineCode
        westernMedicines.forEach(westernMedicine -> westernMedicine.setMedicineCode(skuIdToSkuCodeMap.get(westernMedicine.getSkuId())));

        // 遍历 healthProducts 并设置 medicineCode
        healthProducts.forEach(healthProduct -> healthProduct.setSkuCode(skuIdToSkuCodeMap.get(healthProduct.getSkuId())));
    }

    /**
     * 设置查询参数
     *
     * @param westernMedicinesSkuIds
     * @param healthProductsSkuIds
     * @return
     */
    private MedicineDetailReq setQueryParams(List<Long> westernMedicinesSkuIds, List<Long> healthProductsSkuIds) {
        List<RecommendSkuInfo> westernMedicinesSkuInfos = westernMedicinesSkuIds.stream().map(skuId -> {
            RecommendSkuInfo recommendSkuInfo = new RecommendSkuInfo();
            recommendSkuInfo.setSkuId(skuId);
//            recommendSkuInfo.setSkuType(ProductTypeEnum.MEDICINE.getCode());
            return recommendSkuInfo;
        }).collect(Collectors.toList());
        List<RecommendSkuInfo> healthProductsSkuInfos = healthProductsSkuIds.stream().map(skuId -> {
            RecommendSkuInfo recommendSkuInfo = new RecommendSkuInfo();
            recommendSkuInfo.setSkuId(skuId);
//            recommendSkuInfo.setSkuType(ProductTypeEnum.HEALTH.getCode());
            return recommendSkuInfo;
        }).collect(Collectors.toList());
        westernMedicinesSkuInfos.addAll(healthProductsSkuInfos);
        MedicineDetailReq req = new MedicineDetailReq();
        req.setRecommendSkuInfoList(westernMedicinesSkuInfos);
        return req;
    }

    @Override
    public List<PrescriptionRecommendationRelation> findNoModifiedRecommendation(String parentSn) {
        if (StrUtil.isBlank(parentSn)) {
            return Lists.newArrayList();
        }
        List<PrescriptionRecommendationRelation> list = this.baseMapper.selectListByParentSn(parentSn);
        //未修改数大于0就需要计算推荐方有效率
        return list.stream()
                .filter(relation -> relation.getSnapshotJson() != null)
                .filter(relation -> relation.getSnapshotJson().getNotModifiedQuantity() != null)
                .filter(relation -> relation.getSnapshotJson().getNotModifiedQuantity() > 0)
                .collect(Collectors.toList());
    }

    @Override
    public List<PrescriptionRecommendationRelation> findRecommendationByParentSn(String parentSn) {
        if (StrUtil.isBlank(parentSn)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<PrescriptionRecommendationRelation> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(PrescriptionRecommendationRelation::getParentSn, parentSn)
                .eq(PrescriptionRecommendationRelation::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .groupBy(PrescriptionRecommendationRelation::getRecommendationSn);;
        return this.list(queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateModified(RecommendationModifiedReq req) {
        log.info("updateModified req:{}", JSONObject.toJSONString(req));
        if (Objects.isNull(req) || StrUtil.isBlank(req.getParentSn()) || Objects.isNull(req.getRecommendationModifiedInfoMap()) || req.getRecommendationModifiedInfoMap().isEmpty()) {
            log.info("updateModified 参数异常:{}", JSONObject.toJSONString(req));
            return;
        }
        Map<String, RecommendationModifiedReq.RecommendationModifiedInfo> recommendationModifiedInfoMap = req.getRecommendationModifiedInfoMap();
        List<String> recommendationSnList = new ArrayList<>(recommendationModifiedInfoMap.keySet());
        List<PrescriptionRecommendationRelation> prescriptionRecommendationRelations = this.baseMapper.selectListByParentSnAndRecommendationSns(req.getParentSn(), recommendationSnList);
        for (PrescriptionRecommendationRelation r : prescriptionRecommendationRelations) {
            String recommendationSn = r.getRecommendationSn();
            RecommendationModifiedReq.RecommendationModifiedInfo recommendationModifiedInfo = recommendationModifiedInfoMap.get(recommendationSn);
            PrescriptionRecommendationRelation.PrescriptionRecommendationRelationSnapshot snapshotJson = r.getSnapshotJson();
            snapshotJson.setNotModifiedQuantity(recommendationModifiedInfo.getNotModifiedQuantity());
            snapshotJson.setModifiedQuantity(recommendationModifiedInfo.getModifiedQuantity());
            snapshotJson.setTotalQuantity(recommendationModifiedInfo.getTotalQuantity());
            r.setSnapshotJson(snapshotJson);
        }
        this.updateBatchById(prescriptionRecommendationRelations);
    }

    /**
     * 获取组合处方未修改数量（选用数）
     *
     * @param combinationSn
     * @return
     */
    @Override
    public Integer getCombinationPrescriptionNotModifiedCount(String combinationSn) {
        if (StrUtil.isBlank(combinationSn)) {
            return 0;
        }
        List<PrescriptionRecommendationRelation> recommendationRelations = this.baseMapper.recommendationModifiedInfo(combinationSn);
        return recommendationRelations.stream()
                .map(PrescriptionRecommendationRelation::getSnapshotJson)
                .filter(Objects::nonNull)
                .mapToInt(snapshot -> Optional.ofNullable(snapshot.getNotModifiedQuantity()).orElse(0))
                .sum();
    }

    /**
     * 获取组合处方修改数量（修改数）
     *
     * @param combinationSn
     * @return
     */
    @Override
    public Integer getCombinationPrescriptionModifiedCount(String combinationSn) {
        if (StrUtil.isBlank(combinationSn)) {
            return 0;
        }
        List<PrescriptionRecommendationRelation> recommendationRelations = this.baseMapper.recommendationModifiedInfo(combinationSn);
        return recommendationRelations.stream()
                .map(PrescriptionRecommendationRelation::getSnapshotJson)
                .filter(Objects::nonNull)
                .mapToInt(snapshot -> Optional.ofNullable(snapshot.getModifiedQuantity()).orElse(0))
                .sum();
    }

    @Override
    public List<PrescriptionRecommendationRelation> findRecommendationByParentSnV2(String parentSn) {
        if (StrUtil.isBlank(parentSn)) {
            return Lists.newArrayList();
        }
        List<PrescriptionRecommendationRelation> list = this.baseMapper.selectListByParentSn(parentSn);
        if (CollUtil.isEmpty(list)) {
            return Lists.newArrayList();
        }
        //需要找出list中每个已修改数为0，如果list有一个不为0就返回空
        for (PrescriptionRecommendationRelation p : list) {
            if (Objects.nonNull(p.getSnapshotJson())
                    && Objects.nonNull(p.getSnapshotJson().getModifiedQuantity())
                    && p.getSnapshotJson().getModifiedQuantity() > 0){
                return Lists.newArrayList();
            }
        }
        return list;
    }
}
