package com.naiterui.ehp.bs.recommend.service.prescription.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.enums.PrescriptionRelationBusinessTypeEnum;
import com.drstrong.health.common.enums.PrescriptionTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.request.prescription.DeleteUnionUseDrugReq;
import com.drstrong.health.common.request.prescription.RepairUnionUseDrugReq;
import com.drstrong.health.common.vo.prescription.*;
import com.drstrong.health.product.model.dto.product.MedicineDetailInfoVO;
import com.drstrong.health.product.model.dto.product.PackageDetailResponse;
import com.drstrong.health.product.model.enums.AirProductTypeEnum;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.product.model.request.product.MedicineDetailReq;
import com.drstrong.health.product.model.request.product.PackageDetailReq;
import com.drstrong.health.product.model.request.product.RecommendSkuInfo;
import com.drstrong.health.user.enums.AgencyEnum;
import com.naiterui.ehp.bs.recommend.bean.PrescriptionUnionUseDrug;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionBusinessRelation;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionDraftEntity;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionEntity;
import com.naiterui.ehp.bs.recommend.mall.MallServicePlus;
import com.naiterui.ehp.bs.recommend.mapper.prescription.PrescriptionUnionUseDrugMapper;
import com.naiterui.ehp.bs.recommend.service.IPrescriptionRecommendService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionBusinessRelationService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionDraftService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionUnionUseDrugService;
import com.naiterui.ehp.bs.recommend.vo.recom.Sku;
import com.naiterui.ehp.bs.recommend.vo.recom.res.RecommendPrescriptionVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

/**
 * @Author Zan
 * @Create 2024/12/19 10:16
 * @ClassName: PrescriptionUnionUseDrugServiceImpl
 */
@Service
@Slf4j
public class PrescriptionUnionUseDrugServiceImpl extends ServiceImpl<PrescriptionUnionUseDrugMapper, PrescriptionUnionUseDrug> implements IPrescriptionUnionUseDrugService {

    private static final String[] chineseNumbers = {"一", "二", "三", "四", "五", "六", "七", "八", "九", "十"};

    @Resource
    private IPrescriptionBusinessRelationService prescriptionBusinessRelationService;

    @Resource
    private IPrescriptionService prescriptionService;

    @Resource
    private IPrescriptionRecommendService prescriptionRecommendService;

    @Resource
    private MallServicePlus mallServicePlus;

    @Resource
    private IPrescriptionBusinessRelationService businessRelationService;

    @Resource
    private IPrescriptionDraftService prescriptionDraftService;

    @Value("${unionUse.batch.max.size:250}")
    private Integer unionMaxSize;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer repairUnionUseDrugForPrescription(RepairUnionUseDrugReq req) {
        log.info("修复历史数据（协定方联合用药）开始~~~");
        List<PrescriptionUnionUseDrug> newRepairList = new ArrayList<>();
        // 对于参数做校验，如果没有传入的话，是对所有的进行修复
        List<PrescriptionUnionUseDrug> oldRepairList = this.list(); // 老数据需要排除，不能在修复了
        List<String> oldCodeList = oldRepairList.stream().map(PrescriptionUnionUseDrug::getBusinessCode).collect(Collectors.toList());
        LambdaQueryWrapper<PrescriptionBusinessRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(CollectionUtil.isNotEmpty(req.getPrescriptionSnList()), PrescriptionBusinessRelation::getBusinessCode, req.getPrescriptionSnList());
        wrapper.eq(Objects.nonNull(req.getBusinessType()), PrescriptionBusinessRelation::getBusinessType, req.getBusinessType());
        wrapper.notIn(CollectionUtil.isNotEmpty(oldCodeList), PrescriptionBusinessRelation::getBusinessCode, oldCodeList);
        wrapper.eq(PrescriptionBusinessRelation::getDelFlag, DelFlagEnum.NO.getValue());
        // 查询关联记录（对于处方编号）
        List<PrescriptionBusinessRelation> list = prescriptionBusinessRelationService.list(wrapper);
        // 进行Map转化(以businessType和businessCode作为key，List<PrescriptionUnionUseDrug>作为value)
        Map<String, List<PrescriptionBusinessRelation>> map = list.stream()
                .collect(Collectors.groupingBy(item -> item.getBusinessType() + "_" + item.getBusinessCode()));
        map.forEach((key, value) -> {
            String[] keyStr = key.split("_");
            String businessType = keyStr[0];
            String businessCode = keyStr[1];
            // 查找协定方信息
            PrescriptionEntity prescriptionEntity = prescriptionService.queryByPrescriptionSn(businessCode);
            if (Objects.nonNull(prescriptionEntity)) {
                // 有效的处方才能有联合用药
                PrescriptionUnionUseDrug prescriptionUnionUseDrug = new PrescriptionUnionUseDrug();
                prescriptionUnionUseDrug.setBusinessType(Integer.valueOf(businessType));
                prescriptionUnionUseDrug.setBusinessCode(businessCode);
                // 这里要组装一下
                List<Long> businessCodeList = value.stream().map(PrescriptionBusinessRelation::getId).collect(Collectors.toList());
                // 将ID列表转化为逗号分隔的字符串
                String businessRelationIds = businessCodeList.stream()
                        .map(String::valueOf)  // 将Long类型转换为String
                        .collect(Collectors.joining(","));  // 用逗号连接
                prescriptionUnionUseDrug.setBusinessRelationId(businessRelationIds); // 逗号隔开
                prescriptionUnionUseDrug.setBusinessRelationName("联合用药一");
                prescriptionUnionUseDrug.setSortNumber(1);
                prescriptionUnionUseDrug.setSourceType(prescriptionEntity.getSourceType());
                prescriptionUnionUseDrug.setSourceUcId(prescriptionEntity.getSourceUcId());
                prescriptionUnionUseDrug.setAgencyId(prescriptionEntity.getAgencyId());
                newRepairList.add(prescriptionUnionUseDrug);
            }
        });
        // 批量保存修复后的记录（假设有保存操作）
        if (!newRepairList.isEmpty()) {
            this.saveBatch(newRepairList);  // 保存修复后的数据，假设使用saveBatch方法
        }
        return newRepairList.size();
    }

    @Override
    public PrescriptionUnionUseDrugVO unionUseDrugList(String prescriptionCode) {
        PrescriptionUnionUseDrugVO prescriptionUnionUseDrugVO = new PrescriptionUnionUseDrugVO();
        PrescriptionEntity prescriptionEntity = prescriptionService.queryByPrescriptionSn(prescriptionCode);
        PrescriptionDraftEntity prescriptionDraftEntity = prescriptionDraftService.getLastByprescriptionSn(prescriptionCode);
        if (Objects.nonNull(prescriptionEntity)) {
            prescriptionUnionUseDrugVO.setAgencyId(prescriptionEntity.getAgencyId());
        } else if (Objects.nonNull(prescriptionDraftEntity)) {
            prescriptionUnionUseDrugVO.setAgencyId(prescriptionDraftEntity.getAgencyId());
        } else {
            log.info("协定方无法找到, prescriptionCode:{}", prescriptionCode);
            prescriptionUnionUseDrugVO.setAgencyId(AgencyEnum.TONGLU.getCode());
            return prescriptionUnionUseDrugVO;
        }
        LambdaQueryWrapper<PrescriptionUnionUseDrug> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StrUtil.isNotEmpty(prescriptionCode), PrescriptionUnionUseDrug::getBusinessCode, prescriptionCode);
        wrapper.orderByAsc(PrescriptionUnionUseDrug::getSortNumber);
        List<PrescriptionUnionUseDrug> list = this.list(wrapper);
        // 拿到所有联合用药的列表
        if (CollectionUtil.isEmpty(list)) {
            return prescriptionUnionUseDrugVO;
        }
        prescriptionUnionUseDrugVO.setAgencyId(list.get(0).getAgencyId());
        List<UnionUseDrugVO> unionUseDrugVOList = new ArrayList<>();
        for (PrescriptionUnionUseDrug item : list) {
            // 通过对应的联合用药记录ID去查
            UnionUseDrugVO unionUseDrugVO = new UnionUseDrugVO();
            unionUseDrugVO.setId(item.getId());
            unionUseDrugVO.setUnionUseDrugName(item.getBusinessRelationName());
            String[] ids = item.getBusinessRelationId().split(",");
            // 通过ids去查对应的联合用药
            LambdaQueryWrapper<PrescriptionBusinessRelation> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.in(PrescriptionBusinessRelation::getId, Arrays.asList(ids));
            lambdaQueryWrapper.eq(PrescriptionBusinessRelation::getDelFlag, DelFlagEnum.NO.getValue());
            List<PrescriptionBusinessRelation> relationList = prescriptionBusinessRelationService.list(lambdaQueryWrapper);
            if (CollUtil.isEmpty(relationList)) {
                return prescriptionUnionUseDrugVO;
            }
            Map<Integer, List<PrescriptionBusinessRelation>> relationMap = relationList.stream().collect(Collectors.groupingBy(PrescriptionBusinessRelation::getRelationBusinessType));
            List<UnionDrugDetailVO.SkuInfoVO> skuInfoVOList = new ArrayList<>();
            CompletableFuture<Map<String, List<UnionDrugDetailVO.SkuInfoVO>>> mapCompletableFuture = CompletableFuture.supplyAsync(() -> getSkuInfoVOMap(relationMap));
            Map<String, List<UnionDrugDetailVO.SkuInfoVO>> resultMap = mapCompletableFuture.join();
            relationList.forEach(relation -> {
                List<UnionDrugDetailVO.SkuInfoVO> skuInfoVOS = resultMap.get(relation.getBusinessCode());
                if (CollUtil.isNotEmpty(skuInfoVOS)) {
                    skuInfoVOList.addAll(skuInfoVOS);
                }
            });
            unionUseDrugVO.setSkuInfoVOList(skuInfoVOList.stream().distinct().collect(Collectors.toList()));
            unionUseDrugVOList.add(unionUseDrugVO);
        }
        prescriptionUnionUseDrugVO.setUnionUseDrugVOList(unionUseDrugVOList);
        return prescriptionUnionUseDrugVO;
    }

    private Map<String, List<UnionDrugDetailVO.SkuInfoVO>> getSkuInfoVOMap(Map<Integer, List<PrescriptionBusinessRelation>> relationMap) {
        log.info("getSkuInfoVOMap 查询药品信息数量 relationMap.size:{}", relationMap.values().size());
        Map<String, List<UnionDrugDetailVO.SkuInfoVO>> result = new HashMap<>();
        //按组遍历
        relationMap.forEach((k, businessRelations) -> {

            //当前联合用药类型的所有code编码
            Set<String> codes = businessRelations.stream().map(PrescriptionBusinessRelation::getRelationBusinessCode).collect(Collectors.toSet());

            //药品编码->（处方编码->关联关系）
            Map<String, Map<String, PrescriptionBusinessRelation>> businessRelationMap = businessRelations.stream()
                    .collect(Collectors.groupingBy(PrescriptionBusinessRelation::getRelationBusinessCode, Collectors.toMap(PrescriptionBusinessRelation::getBusinessCode, Function.identity(), (r1, r2) -> r2)));

            if (ObjectUtil.equal(k, PrescriptionRelationBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue())) {
                List<RecommendPrescriptionVO> prescriptionRecommendedByPrescriptionSns = prescriptionRecommendService.getPrescriptionRecommendedByPrescriptionSns(new ArrayList<>(codes));
                if (CollUtil.isEmpty(prescriptionRecommendedByPrescriptionSns)) {
                    return;
                }
                for (RecommendPrescriptionVO prescriptionRecommendedVO : prescriptionRecommendedByPrescriptionSns) {
                    //处方sn->关联关系
                    Map<String, PrescriptionBusinessRelation> prescriptionMap = businessRelationMap.get(prescriptionRecommendedVO.getPrescriptionSn());
                    if (MapUtil.isEmpty(prescriptionMap)) {
                        continue;
                    }
                    List<Sku> prescriptionRecommendedVOSkus = prescriptionRecommendedVO.getSkus();

                    //计算每个处方关联的推荐方的药品数量
                    prescriptionMap.forEach((prescriptionSn, relation) -> {
                        List<UnionDrugDetailVO.SkuInfoVO> skuInfoVOS = result.get(prescriptionSn);
                        if (CollUtil.isEmpty(skuInfoVOS)) {
                            skuInfoVOS = new ArrayList<>();
                        }
                        for (Sku sku : prescriptionRecommendedVOSkus) {
                            Integer quantity = ObjectUtil.defaultIfNull(sku.getQuantity(), 1);
                            Integer relationNum = ObjectUtil.defaultIfNull(relation.getRelationNum(), 1);
                            int finalQuantity = Math.max(quantity * relationNum, 1);
                            skuInfoVOS.add(UnionDrugDetailVO.SkuInfoVO.builder().skuCode(sku.getSkuCode()).skuName(sku.getName()).quantity(finalQuantity).build());
                        }
                        result.put(prescriptionSn, skuInfoVOS);
                    });
                }
            } else if (ObjectUtil.equal(k, PrescriptionRelationBusinessTypeEnum.HEALTH_PRODUCTS.getValue()) || ObjectUtil.equal(k, PrescriptionRelationBusinessTypeEnum.SINGLE_DRUG.getValue())) {
                List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(MedicineDetailReq.builder().recommendSkuInfoList(buildRecommendSkuInfoList(new ArrayList<>(codes))).build());
                if (CollUtil.isEmpty(medicineDetailInfoVOS)) {
                    return;
                }
                for (MedicineDetailInfoVO detailInfoVO : medicineDetailInfoVOS) {
                    Map<String, PrescriptionBusinessRelation> businessMap = businessRelationMap.get(detailInfoVO.getSkuCode());
                    if (MapUtil.isEmpty(businessMap)) {
                        continue;
                    }
                    businessMap.forEach((prescriptionSn, v) -> {
                        List<UnionDrugDetailVO.SkuInfoVO> skuInfoVOS = result.get(prescriptionSn);
                        if (CollUtil.isEmpty(skuInfoVOS)) {
                            skuInfoVOS = new ArrayList<>();
                        }
                        skuInfoVOS.add(UnionDrugDetailVO.SkuInfoVO.builder().skuCode(detailInfoVO.getSkuCode()).skuName(detailInfoVO.getSkuName()).quantity(v.getRelationNum()).build());
                        result.put(prescriptionSn, skuInfoVOS);
                    });
                }
            } else if (ObjectUtil.equal(k, PrescriptionRelationBusinessTypeEnum.PACKAGE.getValue())) {
                List<PackageDetailResponse> packageDetailInfoList = mallServicePlus.getPackageDetailInfoList(PackageDetailReq.builder().allowQueryLabelInfo(Boolean.FALSE).packageCodeList(new ArrayList<>(codes)).build());
                if (CollUtil.isEmpty(packageDetailInfoList)) {
                    return;
                }
                for (PackageDetailResponse packageDetailResponse : packageDetailInfoList) {
                    Map<String, PrescriptionBusinessRelation> businessMap = businessRelationMap.get(packageDetailResponse.getPackageCode());
                    if (MapUtil.isEmpty(businessMap)) {
                        continue;
                    }
                    //套餐商品信息
                    PackageDetailResponse.PackageSkuInfo packageSkuInfo = packageDetailResponse.getPackageSkuInfo();
                    businessMap.forEach((prescriptionSn, v) -> {
                        List<UnionDrugDetailVO.SkuInfoVO> skuInfoVOS = result.get(prescriptionSn);
                        if (CollUtil.isEmpty(skuInfoVOS)) {
                            skuInfoVOS = new ArrayList<>();
                        }
                        Integer quantity = ObjectUtil.defaultIfNull(packageSkuInfo.getAmount(), 1);
                        Integer relationNum = ObjectUtil.defaultIfNull(v.getRelationNum(), 1);
                        int finalQuantity = Math.max(quantity * relationNum, 1);
                        skuInfoVOS.add(UnionDrugDetailVO.SkuInfoVO.builder().skuCode(packageSkuInfo.getSkuCode()).skuName(packageSkuInfo.getSkuName()).quantity(finalQuantity).build());
                        result.put(prescriptionSn, skuInfoVOS);
                    });
                }
            }
        });

        // 创建一个新的Map来存储结果
        Map<String, List<UnionDrugDetailVO.SkuInfoVO>> resultMap = new HashMap<>();

        result.forEach((key, value) -> {
            // 使用一个Map来跟踪每个skuCode对应的SkuInfoVO
            Map<String, UnionDrugDetailVO.SkuInfoVO> skuCodeToSkuInfo = new HashMap<>();

            for (UnionDrugDetailVO.SkuInfoVO skuInfo : value) {
                String skuCode = skuInfo.getSkuCode();
                if (skuCodeToSkuInfo.containsKey(skuCode)) {
                    // 如果已经存在，增加数量
                    UnionDrugDetailVO.SkuInfoVO existingSkuInfo = skuCodeToSkuInfo.get(skuCode);
                    existingSkuInfo.setQuantity(existingSkuInfo.getQuantity() + skuInfo.getQuantity());
                } else {
                    // 否则，添加新的SkuInfoVO
                    skuCodeToSkuInfo.put(skuCode, skuInfo);
                }
            }

            // 将处理后的数据放入结果Map中
            List<UnionDrugDetailVO.SkuInfoVO> resultList = new ArrayList<>(skuCodeToSkuInfo.values());
            resultMap.put(key, resultList);
        });

        return resultMap;
    }

    private List<RecommendSkuInfo> buildRecommendSkuInfoList(List<String> codes) {
        if (CollectionUtil.isEmpty(codes)) {
            return Collections.emptyList();
        }
        return codes.stream()
                .map(s -> RecommendSkuInfo.builder().skuCode(s).build())
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, List<UnionUseDrugVO>> unionUseDrugMap(List<String> prescriptionSns) {
        log.info("unionUseDrugMap 查询联合用药Map, prescriptionSns : {}", JSONObject.toJSONString(prescriptionSns));
        // 初始化返回结果
        Map<String, List<UnionUseDrugVO>> resultMap = new HashMap<>();
        if (CollectionUtil.isEmpty(prescriptionSns)) {
            return resultMap;
        }
        // 批量查询 PrescriptionUnionUseDrug 按 prescriptionSn 分组
        List<PrescriptionUnionUseDrug> unionUseDrugs = this.list(new LambdaQueryWrapper<PrescriptionUnionUseDrug>()
                        .in(CollUtil.isNotEmpty(prescriptionSns), PrescriptionUnionUseDrug::getBusinessCode, prescriptionSns)
                        .orderByAsc(PrescriptionUnionUseDrug::getSortNumber));
        if (CollectionUtil.isEmpty(unionUseDrugs)) {
            return resultMap;
        }
        Map<String, List<PrescriptionUnionUseDrug>> unionUseDrugGrouped = unionUseDrugs.stream().collect(Collectors.groupingBy(PrescriptionUnionUseDrug::getBusinessCode));

        // 提取所有 relationIds，并批量查询关联关系
        List<String> allRelationIds = unionUseDrugs.stream()
                .map(PrescriptionUnionUseDrug::getBusinessRelationId)
                .flatMap(ids -> Arrays.stream(ids.split(",")))
                .distinct()
                .collect(Collectors.toList());
        Map<Long, PrescriptionBusinessRelation> relationMapById = prescriptionBusinessRelationService.list(
                new LambdaQueryWrapper<PrescriptionBusinessRelation>()
                        .in(PrescriptionBusinessRelation::getId, allRelationIds)
                        .eq(PrescriptionBusinessRelation::getDelFlag, DelFlagEnum.NO.getValue())
        ).stream().collect(Collectors.toMap(PrescriptionBusinessRelation::getId, Function.identity()));

        Map<Integer, List<PrescriptionBusinessRelation>> relationGroupedByType =
                relationMapById.values().stream().collect(Collectors.groupingBy(PrescriptionBusinessRelation::getRelationBusinessType));

        // 批量查询所有 SKU 信息
        Map<String, List<UnionDrugDetailVO.SkuInfoVO>> skuInfoVOMap = getSkuInfoVOMap(relationGroupedByType);

        // 获取推荐处方List
        List<String> codes = relationMapById.values().stream().filter(p -> ObjectUtil.equals(p.getRelationBusinessType(), PrescriptionRelationBusinessTypeEnum.RECOMMENDED_PRESCRIPTION.getValue())).map(PrescriptionBusinessRelation::getRelationBusinessCode).collect(toList());
        List<RecommendPrescriptionVO> prescriptionRecommendedByPrescriptionSns = prescriptionRecommendService.getPrescriptionRecommendedByPrescriptionSns(new ArrayList<>(codes));
        Map<String, List<String>> recommendPrescriptionMap = prescriptionRecommendedByPrescriptionSns.stream()
                .flatMap(prescriptionRecommendedByPrescriptionSn ->
                        prescriptionRecommendedByPrescriptionSn.getSkus().stream()
                                .map(sku -> new AbstractMap.SimpleEntry<>(prescriptionRecommendedByPrescriptionSn.getPrescriptionSn(), sku.getSkuCode()))
                )
                .collect(Collectors.groupingBy(
                        AbstractMap.SimpleEntry::getKey,
                        Collectors.mapping(AbstractMap.SimpleEntry::getValue, Collectors.toList())
                ));
        log.info("查询推荐处方对应的Sku信息，recommendPrescriptionMap:{}", recommendPrescriptionMap);
        List<String> packageCodes = relationMapById.values().stream().filter(p -> ObjectUtil.equals(p.getRelationBusinessType(), PrescriptionRelationBusinessTypeEnum.PACKAGE.getValue())).map(PrescriptionBusinessRelation::getRelationBusinessCode).collect(toList());
        List<PackageDetailResponse> packageDetailInfoList = mallServicePlus.getPackageDetailInfoList(PackageDetailReq.builder().allowQueryLabelInfo(Boolean.FALSE).packageCodeList(new ArrayList<>(packageCodes)).build());
        Map<String, String> packageDetailInfoMap = packageDetailInfoList.stream()
                .collect(Collectors.toMap(
                        PackageDetailResponse::getPackageCode,  // 使用 PackageDetailResponse 获取 packageCode
                        packageDetailResponse -> packageDetailResponse.getPackageSkuInfo().getSkuCode(), // 从 PackageSkuInfo 获取 skuCode
                        (v1, v2) -> v1                         // 如果有重复的 packageCode，保留第一个
                ));
        log.info("查询套餐对应的Sku信息，packageDetailInfoMap:{}", packageDetailInfoMap);
        prescriptionSns.parallelStream().forEach(prescriptionSn -> {
            List<PrescriptionUnionUseDrug> prescriptionUnionUseDrugs = unionUseDrugGrouped.get(prescriptionSn);
            if (CollectionUtil.isEmpty(prescriptionUnionUseDrugs)) {
                return;
            }
            List<UnionUseDrugVO> unionUseDrugVOList = new ArrayList<>();
            for (PrescriptionUnionUseDrug unionUseDrug : prescriptionUnionUseDrugs) {
                UnionUseDrugVO unionUseDrugVO = new UnionUseDrugVO();
                unionUseDrugVO.setId(unionUseDrug.getId());
                unionUseDrugVO.setUnionUseDrugName(unionUseDrug.getBusinessRelationName());
                // 获取当前联合用药的关联关系
                String[] relationIds = unionUseDrug.getBusinessRelationId().split(",");
                List<PrescriptionBusinessRelation> currentRelations = Arrays.stream(relationIds)
                        .map(Long::valueOf)
                        .map(relationMapById::get)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList());

                if (CollUtil.isEmpty(currentRelations)) {
                    continue;
                }
                // 按关联关系提取 SKU 信息
                List<UnionDrugDetailVO.SkuInfoVO> skuInfoVOList = new ArrayList<>();
                List<String> filterSkuCode = new ArrayList<>();
                currentRelations.forEach(relation -> {
                    List<UnionDrugDetailVO.SkuInfoVO> skuInfos = skuInfoVOMap.get(relation.getBusinessCode());
                    List<String> recommendPrescriptionList = recommendPrescriptionMap.get(relation.getRelationBusinessCode());
                    // 推荐处方 -> skuCode
                    if (CollectionUtil.isNotEmpty(recommendPrescriptionList)) {
                        filterSkuCode.addAll(skuInfos.stream().map(UnionDrugDetailVO.SkuInfoVO::getSkuCode).filter(recommendPrescriptionList::contains).collect(toList()));
                    }
                    // 套餐 -> skuCode
                    String packageCode = packageDetailInfoMap.get(relation.getRelationBusinessCode());
                    if (StrUtil.isNotEmpty(packageCode)) {
                        filterSkuCode.addAll(skuInfos.stream().map(UnionDrugDetailVO.SkuInfoVO::getSkuCode).filter(skuCode -> ObjectUtil.equals(packageCode, skuCode)).collect(toList()));
                    }
                    // 过滤一下(重新赋值数量)
                    if (CollUtil.isNotEmpty(skuInfos)) {
                        skuInfos.forEach(skuInfoVO -> {
                            if (ObjectUtil.equals(skuInfoVO.getSkuCode(), relation.getRelationBusinessCode()) || filterSkuCode.contains(skuInfoVO.getSkuCode())) {
                                UnionDrugDetailVO.SkuInfoVO skuInfoVO1 = UnionDrugDetailVO.SkuInfoVO.builder()
                                        .skuCode(skuInfoVO.getSkuCode())
                                        .skuName(skuInfoVO.getSkuName())
                                        .quantity(relation.getRelationNum())
                                        .build();
                                skuInfoVOList.add(skuInfoVO1);
                            }
                        });
                    }
                });
                unionUseDrugVO.setSkuInfoVOList(skuInfoVOList.stream().distinct().collect(Collectors.toList()));
                unionUseDrugVOList.add(unionUseDrugVO);
            }
            resultMap.put(prescriptionSn, unionUseDrugVOList);
        });
        return resultMap;
    }

    /**
     * 先删除联合用药，再插入
     * @param unionUseDrugId
     * @param businessRelations
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delByUnionUseDrugId(Long unionUseDrugId, List<String> prescriptionSns, List<PrescriptionBusinessRelation> businessRelations) {
        List<PrescriptionUnionUseDrug> list = new ArrayList<>();
        if (ObjectUtil.isEmpty(unionUseDrugId)) {
            log.info("新增联合用药，prescriptionSns:{}", prescriptionSns);
            // 说明是空，新增联合用药
            for (String prescriptionSn : prescriptionSns) {
                PrescriptionEntity prescriptionEntity = prescriptionService.queryByPrescriptionSn(prescriptionSn);
                if (Objects.isNull(prescriptionEntity)) {
                    PrescriptionDraftEntity prescriptionDraftEntity = prescriptionDraftService.getLastByprescriptionSn(prescriptionSn);
                    prescriptionEntity = BeanUtil.copyProperties(prescriptionDraftEntity, PrescriptionEntity.class);
                }
                if (Objects.nonNull(prescriptionEntity)) {
                    PrescriptionUnionUseDrug prescriptionUnionUseDrug = new PrescriptionUnionUseDrug();
                    prescriptionUnionUseDrug.setBusinessType(prescriptionEntity.getPrescriptionBusinessType());
                    prescriptionUnionUseDrug.setBusinessCode(prescriptionSn);
                    // 组装一下ID
                    List<Long> ids = businessRelations.stream()
                            .filter(p -> StrUtil.equals(p.getBusinessCode(), prescriptionSn))
                            .map(PrescriptionBusinessRelation::getId)
                            .collect(Collectors.toList());
                    prescriptionUnionUseDrug.setBusinessRelationId(ids.stream().map(String::valueOf).collect(Collectors.joining(",")));
                    // 通过处方编号去查联合用药记录表
                    LambdaQueryWrapper<PrescriptionUnionUseDrug> wrapper = new LambdaQueryWrapper<>();
                    wrapper.eq(PrescriptionUnionUseDrug::getBusinessCode, prescriptionSn);
                    wrapper.eq(PrescriptionUnionUseDrug::getDelFlag, DelFlagEnum.NO.getValue());
                    wrapper.orderByDesc(PrescriptionUnionUseDrug::getSortNumber);
                    wrapper.last("limit 1");
                    PrescriptionUnionUseDrug lastPrescriptionUnionUseDrug = this.getOne(wrapper);
                    String businessRelationName;
                    Integer sortNumber = null;
                    if (Objects.nonNull(lastPrescriptionUnionUseDrug)) {
                        String lastName = lastPrescriptionUnionUseDrug.getBusinessRelationName();
                        // 提取中文数字部分
                        String lastNum = lastName.replace("联合用药", "");
                        if (StrUtil.equals("十", lastName)) {
                            // 说明超出范围
                            throw new BusinessException("最多只能有10种联合用药，请删除一种后再添加！");
                        }
                        // 定义中文数字
                        int lastIndex = Arrays.asList(chineseNumbers).indexOf(lastNum);
                        // 如果找到并且不是“十”，则递增
                        int newIndex = lastIndex + 1;
                        businessRelationName = "联合用药" + chineseNumbers[newIndex];
                        sortNumber = lastPrescriptionUnionUseDrug.getSortNumber() + 1;
                    } else {
                        // 如果没有记录，初始为“联合用药一”
                        businessRelationName = "联合用药一";
                        sortNumber = 1;
                    }
                    prescriptionUnionUseDrug.setBusinessRelationName(businessRelationName);
                    prescriptionUnionUseDrug.setSortNumber(sortNumber);
                    prescriptionUnionUseDrug.setSourceType(prescriptionEntity.getSourceType());
                    prescriptionUnionUseDrug.setSourceUcId(prescriptionEntity.getSourceUcId());
                    prescriptionUnionUseDrug.setAgencyId(prescriptionEntity.getAgencyId());
                    list.add(prescriptionUnionUseDrug);
                }
            }
            if (CollectionUtil.isNotEmpty(list)) {
                this.saveBatch(list);
            }
        } else {
            log.info("修改联合用药，prescriptionSns:{}", prescriptionSns);
            for (String prescriptionSn : prescriptionSns) { // 目前都只会有一条修改的时候
                // 唯一变的只有关联的Ids，其他都不会变
                PrescriptionUnionUseDrug prescriptionUnionUseDrug = this.getById(unionUseDrugId);
                // 组装一下ID
                // 得在循环里面去save关联（因为批量要不一致的关联ID，不能是一样的）
                List<Long> ids = businessRelations.stream()
                        .filter(p -> StrUtil.equals(p.getBusinessCode(), prescriptionSn))
                        .map(PrescriptionBusinessRelation::getId)
                        .collect(Collectors.toList());
                prescriptionUnionUseDrug.setBusinessRelationId(ids.stream().map(String::valueOf).collect(Collectors.joining(",")));
                list.add(prescriptionUnionUseDrug);
            }
            if (CollectionUtil.isNotEmpty(list)) {
                this.updateBatchById(list);
            }
        }
    }

    @Override
    public List<PrescriptionUnionUseDrug> selectListByBusinessCodes(List<String> prescriptionSns) {
        if (CollectionUtil.isEmpty(prescriptionSns)) {
            log.error("当前处方List入参为空，无法批量解除");
            return Collections.emptyList();
        }
        LambdaQueryWrapper<PrescriptionUnionUseDrug> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(PrescriptionUnionUseDrug::getBusinessCode, prescriptionSns);
        wrapper.eq(PrescriptionUnionUseDrug::getDelFlag, DelFlagEnum.NO.getValue());
        return this.list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delByIds(List<Long> removeIds) {
        LambdaUpdateWrapper<PrescriptionUnionUseDrug> wrapper = new LambdaUpdateWrapper<>();
        wrapper.set(PrescriptionUnionUseDrug::getDelFlag, DelFlagEnum.YES.getValue());
        wrapper.in(PrescriptionUnionUseDrug::getId, removeIds);
        wrapper.eq(PrescriptionUnionUseDrug::getDelFlag, DelFlagEnum.NO.getValue());
        this.update(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUnionUseDrug(DeleteUnionUseDrugReq req) {
        // 找出所有的联合用药列表记录
        if (Objects.isNull(req)) {
            return;
        }
        List<PrescriptionUnionUseDrug> list = this.listByIds(req.getUnionUseDrugIds());
        if (CollectionUtil.isEmpty(list)) {
            return;
        }
        // 将其删除，并且对应的子联合用药记录一起删除（逻辑删除）
        List<Long> removeRelationIds = new ArrayList<>();
        List<String> businessRelationIds = list.stream().map(PrescriptionUnionUseDrug::getBusinessRelationId).collect(toList());
        List<Long> removeIds = list.stream().map(PrescriptionUnionUseDrug::getId).collect(toList());
        this.delByIds(removeIds);
        // 还要修改之后的记录的排序跟名称（重置）
        LambdaQueryWrapper<PrescriptionUnionUseDrug> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PrescriptionUnionUseDrug::getBusinessCode, list.get(0).getBusinessCode());
        wrapper.orderByAsc(PrescriptionUnionUseDrug::getSortNumber);
        List<PrescriptionUnionUseDrug> prescriptionUnionUseDrugs = this.list(wrapper);
        if (CollectionUtil.isNotEmpty(prescriptionUnionUseDrugs)) {
            // 顺序遍历，修改名称和排序
            int sortNumber = 0;
            for (PrescriptionUnionUseDrug prescriptionUnionUseDrug : prescriptionUnionUseDrugs) {
                prescriptionUnionUseDrug.setBusinessRelationName("联合用药" + chineseNumbers[sortNumber++]);
                prescriptionUnionUseDrug.setSortNumber(sortNumber);
            }
            // 更新
            this.updateBatchById(prescriptionUnionUseDrugs);
        }
        businessRelationIds.forEach(businessRelationIdStr -> {
            List<String> relationIdStr = Arrays.stream(businessRelationIdStr.split(",")).collect(toList());
            removeRelationIds.addAll(relationIdStr.stream().map(Long::parseLong).collect(toList()));
        });
        businessRelationService.delByIds(removeRelationIds);
    }
}
