package com.naiterui.ehp.bs.recommend.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.drstrong.health.common.request.QueryEffectiveRateReq;
import com.drstrong.health.common.vo.EffectiveRateVO;
import com.drstrong.health.common.vo.prescription.PrescriptionRecommendedDetailVO;
import com.drstrong.health.common.vo.prescription.PrescriptionVO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.recommend.bo.EffectiveRateQueryBO;
import com.naiterui.ehp.bs.recommend.config.BigDataClickHouseConfig;
import com.naiterui.ehp.bs.recommend.constant.DBName;
import com.naiterui.ehp.bs.recommend.dto.EffectiveBusinessDTO;
import com.naiterui.ehp.bs.recommend.dto.EffectiveResultDTO;
import com.naiterui.ehp.bs.recommend.mapper.ck.AdsHuihuiEffectResultStatMapper;
import com.naiterui.ehp.bs.recommend.service.AdsHuihuiEffectResultStatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
@DS(DBName.CLICKHOUSE)
public class AdsHuihuiEffectResultStatServiceImpl implements AdsHuihuiEffectResultStatService {

    @Resource
    private AdsHuihuiEffectResultStatMapper adsHuihuiEffectResultStatMapper;

    @Resource
    private BigDataClickHouseConfig bigDataClickHouseConfig;

    @Value("${recommend.effective.type:2}")
    private Integer recommendEffectiveRateQueryType;

    @Value("#{${recommend.effective.default:{defaultValidRate:'0.75',defaultCureRate:'0.45',defaultValidRateLeft:'0.60',defaultValidRateRight:'0.80',defaultValidRateMultiple:'0.20',defaultCureRateLeft:'0.40',defaultCureRateRight:'0.60',defaultCureRateMultiple:'0.20'}}}")
    private Map<String, String> defaultEffectiveRateMap;


    /**
     * cms根据诊断id查询有效率
     *
     * @param queryEffectiveRateReq
     * @return
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public List<EffectiveRateVO> selectDiagnosisEffectiveRate(QueryEffectiveRateReq queryEffectiveRateReq) {
        log.info("查询诊断有效率入参 queryEffectiveRateReq:{}", queryEffectiveRateReq);
        if (ObjectUtil.isNull(queryEffectiveRateReq) ||
                CollUtil.isEmpty(queryEffectiveRateReq.getDiagnosisVOs()) ||
                CollUtil.isEmpty(queryEffectiveRateReq.getBusinessTypeAndCodes())) {
            return Lists.newArrayList();
        }
        List<EffectiveResultDTO> defaultList = new ArrayList<>();
        queryEffectiveRateReq.getDiagnosisVOs().forEach(diagnosisVO -> {
            EffectiveResultDTO effectiveResultDTO = new EffectiveResultDTO();
            effectiveResultDTO.setDiagnosisId(diagnosisVO.getId());
            effectiveResultDTO.setDiagnosisType(diagnosisVO.getDiagnosisType());
            effectiveResultDTO.setDiagnosisName(diagnosisVO.getName());
            effectiveResultDTO.setCureRate(null);
            effectiveResultDTO.setValidRate(null);
            defaultList.add(effectiveResultDTO);
        });
        List<DiagnosisVO> diagnosisVOs = queryEffectiveRateReq.getDiagnosisVOs();
        List<String> allMedicineCodes = Lists.newArrayList();
        List<QueryEffectiveRateReq.BusinessTypeAndCode> businessTypeAndCodes = queryEffectiveRateReq.getBusinessTypeAndCodes();
        for (QueryEffectiveRateReq.BusinessTypeAndCode medicineCodes : businessTypeAndCodes) {
            allMedicineCodes.add(medicineCodes.getBusinessCode());
        }
        diagnosisVOs.forEach(diagnosisVO -> {
            List<Map<String, Object>> tuples = new ArrayList<>();
            for (String medicineCode : allMedicineCodes) {
                Map<String, Object> tuple = new HashMap<>();
                tuple.put("businessType", diagnosisVO.getDiagnosisType() == 1 ? 4 : 5);
                tuple.put("businessCode", diagnosisVO.getId() + "_" + medicineCode);
                tuples.add(tuple);
            }
            List<EffectiveResultDTO> effectiveResultForDiagnosis = adsHuihuiEffectResultStatMapper.calculateDiagnosisEffectiveRateV2(bigDataClickHouseConfig.getDwFiveItemDataLibrary(), tuples);
            if (CollUtil.isEmpty(effectiveResultForDiagnosis)){
                return;
            }
            BigDecimal validRateSum = new BigDecimal("0");
            BigDecimal cureRateSum = new BigDecimal("0");
            for (EffectiveResultDTO e : effectiveResultForDiagnosis) {
                validRateSum = validRateSum.add(e.getValidRate());
                cureRateSum = cureRateSum.add(e.getCureRate());
                for (EffectiveResultDTO ee : defaultList) {
                    //诊断
                    if (e.getBusinessType() == 4
                            && ee.getDiagnosisType() == 1
                            && Objects.equals(String.valueOf(ee.getDiagnosisId()), e.getBusinessCode().split("_")[0])) {
                        ee.setValidRate(validRateSum.divide(new BigDecimal(effectiveResultForDiagnosis.size()), 2, RoundingMode.HALF_UP));
                        ee.setCureRate(cureRateSum.divide(new BigDecimal(effectiveResultForDiagnosis.size()), 2, RoundingMode.HALF_UP));
                    }
                    //证型
                    if (e.getBusinessType() == 5
                            && ee.getDiagnosisType() == 2
                            && Objects.equals(String.valueOf(ee.getDiagnosisId()), e.getBusinessCode().split("_")[0])) {
                        ee.setValidRate(validRateSum.divide(new BigDecimal(effectiveResultForDiagnosis.size()), 2, RoundingMode.HALF_UP));
                        ee.setCureRate(cureRateSum.divide(new BigDecimal(effectiveResultForDiagnosis.size()), 2, RoundingMode.HALF_UP));
                    }
                }
            }
        });
        log.info("查询诊断有效率出参 defaultList:{}", defaultList);
        return BeanUtil.copyToList(defaultList, EffectiveRateVO.class);
    }

    @Override
    public List<EffectiveRateVO> selectCombinationEffectiveRate(List<String> combinationSns) {
        log.info("查询组合方有效率入参 combinationSns:{}", combinationSns);
        if (CollUtil.isEmpty(combinationSns)) {
            return Lists.newArrayList();
        }
        List<EffectiveResultDTO> defaultList = new ArrayList<>();
        combinationSns.forEach(combinationSn -> {
            EffectiveResultDTO effectiveResultDTO = new EffectiveResultDTO();
            effectiveResultDTO.setBusinessCode(combinationSn);
            effectiveResultDTO.setCureRate(null);
            effectiveResultDTO.setValidRate(null);
            defaultList.add(effectiveResultDTO);
        });

        List<EffectiveResultDTO> effectiveResults = adsHuihuiEffectResultStatMapper.combinationEffectiveResults(bigDataClickHouseConfig.getDwFiveItemDataLibrary(), combinationSns);

        Map<String, EffectiveResultDTO> map = effectiveResults.stream().collect(Collectors.toMap(EffectiveResultDTO::getBusinessCode, c -> c, (v1, v2) -> v1));
        defaultList.forEach(e -> {
            e.setValidRate(map.get(e.getBusinessCode()).getValidRate());
            e.setCureRate(map.get(e.getBusinessCode()).getCureRate());
        });
        log.info("查询组合方有效率出参 defaultList:{}", defaultList);
        return BeanUtil.copyToList(defaultList, EffectiveRateVO.class);
    }

    @Override
    public List<EffectiveRateVO> selectDiagnosisToMedicineEffectEffectiveRate(List<DiagnosisVO> diagnosisVOs, List<String> skuCodes) {
        return null;
    }

    @Override
    public List<EffectiveRateVO> selectParentSnEffectiveRate(List<String> parentSn) {
        return null;
    }

    /**
     * cms根据药品编码查询全平台有效
     *
     * @param skuCodes
     * @return
     */
    @Override
    // 开启新的事务，避免受外部事务影响
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public List<EffectiveRateVO> selectMedicineEffectiveRate(List<String> skuCodes) {
        log.info("查询药品有效率入参 skuCodes:{}", skuCodes);
        if (CollUtil.isEmpty(skuCodes)) {
            return Lists.newArrayList();
        }
        List<EffectiveResultDTO> effectiveResultDTOS = new ArrayList<>();
        skuCodes.forEach(skuCode -> {
            EffectiveResultDTO effectiveResultDTO = new EffectiveResultDTO();
            effectiveResultDTO.setBusinessCode(skuCode);
            effectiveResultDTO.setValidRate(null);
            effectiveResultDTO.setCureRate(null);
            effectiveResultDTOS.add(effectiveResultDTO);
        });

        List<EffectiveResultDTO> effectiveResults = adsHuihuiEffectResultStatMapper.calculateMedicineEffectiveRate(bigDataClickHouseConfig.getDwFiveItemDataLibrary(), skuCodes);

        Map<String, EffectiveResultDTO> effectiveResultDTOMap = effectiveResults.stream().collect(Collectors.toMap(EffectiveResultDTO::getBusinessCode, e -> e, (v1, v2) -> v1));
        effectiveResultDTOS.forEach(effectiveResultDTO -> {
            if (effectiveResultDTOMap.containsKey(effectiveResultDTO.getBusinessCode())) {
                effectiveResultDTO.setValidRate(effectiveResultDTOMap.get(effectiveResultDTO.getBusinessCode()).getValidRate());
                effectiveResultDTO.setCureRate(effectiveResultDTOMap.get(effectiveResultDTO.getBusinessCode()).getCureRate());
            }
        });
        return BeanUtil.copyToList(effectiveResultDTOS, EffectiveRateVO.class);
    }

    /**
     * 销售端推荐方有效率计算
     *
     * @param prescriptionSn
     * @param recommendedDetailVOS
     * @param prescriptionVOList
     * @return
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public EffectiveRateVO selectRecommendEffectiveRate(String prescriptionSn, List<PrescriptionRecommendedDetailVO.RecommendedDetailVO> recommendedDetailVOS, List<PrescriptionVO> prescriptionVOList) {
        //有效率1.0 查询处方时初期采用2模式
        log.info("查询处方有效率入参 prescriptionSn:{},recommendedDetailVOS:{},prescriptionVOList:{}", prescriptionSn, recommendedDetailVOS, prescriptionVOList);
        if (recommendEffectiveRateQueryType.equals(1)) {
            List<EffectiveRateVO> effectiveRateVOS = selectMedicineEffectiveRate(Lists.newArrayList(prescriptionSn));
            if (CollUtil.isEmpty(effectiveRateVOS)) {
                return getDefaultEffectiveRateVO(prescriptionSn);
            }
            return effectiveRateVOS.get(0);
        } else if (recommendEffectiveRateQueryType.equals(2)) {
            //获取推荐方药品和协定方
            List<String> skuCodes = recommendedDetailVOS.stream().filter(s -> !s.getProductType().equals(ProductTypeEnum.HEALTH.getCode())).map(PrescriptionRecommendedDetailVO.RecommendedDetailVO::getSkuCode).collect(Collectors.toList());
            List<String> prescriptionSns = prescriptionVOList.stream().map(PrescriptionVO::getPrescriptionSn).collect(Collectors.toList());
            List<String> allSkuCodes = new ArrayList<>();
            allSkuCodes.addAll(skuCodes);
            allSkuCodes.addAll(prescriptionSns);
            List<EffectiveRateVO> effectiveRateVOS = selectMedicineEffectiveRate(allSkuCodes);
            if (CollUtil.isEmpty(effectiveRateVOS)) {
                return getDefaultEffectiveRateVO(prescriptionSn);
            }
            EffectiveResultDTO effectiveResultDTO = new EffectiveResultDTO();
            //计算推荐方有效率
            BigDecimal validRateSum = new BigDecimal("0");
            BigDecimal cureRateSum = new BigDecimal("0");
            //数量计算
            int count = 0;
            for (EffectiveRateVO e : effectiveRateVOS) {
                if (Objects.isNull(e.getValidRate()) || Objects.isNull(e.getCureRate())) {
                    continue;
                }
                validRateSum = validRateSum.add(e.getValidRate());
                cureRateSum = cureRateSum.add(e.getCureRate());
                count++;
            }
            if (count == 0) {
                return getDefaultEffectiveRateVO(prescriptionSn);
            }
            effectiveResultDTO.setBusinessCode(prescriptionSn);
            effectiveResultDTO.setValidRate(validRateSum.divide(new BigDecimal(count), 2, RoundingMode.HALF_UP));
            effectiveResultDTO.setCureRate(cureRateSum.divide(new BigDecimal(count), 2, RoundingMode.HALF_UP));
            return BeanUtil.copyProperties(effectiveResultDTO, EffectiveRateVO.class);
        }
        return new EffectiveRateVO();
    }

    /**
     * 患者端有效率计算（计算推荐方的，不是推荐方不展示）
     *
     * @param prescriptionSn
     * @param skuCodes
     * @param diagnosisVOS
     * @return
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public EffectiveRateVO selectDiagnosisToRecommendEffectiveRate(String prescriptionSn,
                                                                   List<String> skuCodes,
                                                                   List<DiagnosisVO> diagnosisVOS) {
        log.info("根据诊断查询有效率入参 prescriptionSn:{},prescriptionDetailVOList:{}", prescriptionSn, skuCodes);
        if (CollUtil.isEmpty(skuCodes) || CollUtil.isEmpty(diagnosisVOS)) {
            log.info("selectDiagnosisToRecommendEffectiveRate 入参为空");
            return new EffectiveRateVO();
        }
        if (recommendEffectiveRateQueryType.equals(1)) {
            List<EffectiveRateVO> effectiveRateVOS = selectMedicineEffectiveRate(Lists.newArrayList(prescriptionSn));
            if (CollUtil.isEmpty(effectiveRateVOS)) {
                return getDefaultEffectiveRateVO(prescriptionSn);
            }
            return effectiveRateVOS.get(0);
        } else if (recommendEffectiveRateQueryType.equals(2)) {
            Map<String, List<String>> prescriptionSkuMap = new HashMap<>();
            prescriptionSkuMap.put(prescriptionSn, skuCodes);
            Map<String, EffectiveRateVO> stringEffectiveRateVOMap = selectBatchDiagnosisToRecommendEffectiveRate(prescriptionSkuMap, diagnosisVOS);
            return stringEffectiveRateVOMap.get(prescriptionSn);
        }
        return getDefaultEffectiveRateVO(prescriptionSn);
    }

    /**
     * 医生端推荐方根据首个诊断有效率计算
     *
     * @param prescriptionSkuMap
     * @param diagnosisVOList
     * @return
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Map<String, EffectiveRateVO> selectBatchDiagnosisToRecommendEffectiveRate(Map<String, List<String>> prescriptionSkuMap, List<DiagnosisVO> diagnosisVOList) {
        log.info("批量查询有效率入参 prescriptionSkuMap:{}", prescriptionSkuMap);
        Map<String, EffectiveRateVO> resultMap = new HashMap<>();
        if (CollUtil.isEmpty(prescriptionSkuMap) || CollUtil.isEmpty(diagnosisVOList)) {
            log.info("批量查询有效率入参为空，直接返回");
            return resultMap;
        }

        if (recommendEffectiveRateQueryType.equals(1)) {
            List<EffectiveRateVO> effectiveRateVOS = selectMedicineEffectiveRate(new ArrayList<>(prescriptionSkuMap.keySet()));
            if (CollUtil.isNotEmpty(effectiveRateVOS)) {
                for (EffectiveRateVO rateVO : effectiveRateVOS) {
                    resultMap.put(rateVO.getBusinessCode(), rateVO);
                }
            }
        } else if (recommendEffectiveRateQueryType.equals(2)) {
            DiagnosisVO diagnosisVO = diagnosisVOList.get(0);
            Integer diagnosisType = diagnosisVO.getDiagnosisType();
            Long diagnosisId = diagnosisVO.getId();
            // 参数预处理：收集所有(businessType, businessCode)对，并记录每个处方对应的业务编码
            List<Integer> allBusinessTypes = new ArrayList<>();
            List<String> allBusinessCodes = new ArrayList<>();
            Map<String, List<String>> prescriptionToBusinessCodes = new HashMap<>();
            prescriptionSkuMap.forEach((prescriptionKey, skuCodes) -> {
                List<String> businessCodes = new ArrayList<>();
                skuCodes.forEach(skuCode -> {
                    int businessType = (diagnosisType == 1) ? 4 : 5;  // 确定业务类型
                    String businessCode = diagnosisId + "_" + skuCode;
                    allBusinessTypes.add(businessType);
                    allBusinessCodes.add(businessCode);
                    businessCodes.add(businessCode);
                });
                prescriptionToBusinessCodes.put(prescriptionKey, businessCodes);
            });
            // 批量查询（单次数据库交互）
            EffectiveBusinessDTO queryParam = new EffectiveBusinessDTO();
            queryParam.setBusinessTypes(allBusinessTypes);
            queryParam.setBusinessCodes(allBusinessCodes);
            List<EffectiveResultDTO> batchResults = adsHuihuiEffectResultStatMapper.calculateDiagnosisToMedicineEffectiveRate(
                    bigDataClickHouseConfig.getDwFiveItemDataLibrary(), queryParam);

            // 构建结果映射：businessCode -> EffectiveResultDTO
            Map<String, EffectiveResultDTO> resultDtoMap = batchResults.stream()
                    .collect(Collectors.toMap(EffectiveResultDTO::getBusinessCode, Function.identity()));

            // 计算每个处方的平均有效率
            prescriptionSkuMap.forEach((prescriptionKey, skuCodes) -> {
                List<String> businessCodes = prescriptionToBusinessCodes.get(prescriptionKey);
                List<EffectiveResultDTO> validResults = businessCodes.stream()
                        .map(resultDtoMap::get)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList());

                if (CollUtil.isEmpty(validResults)) {
                    resultMap.put(prescriptionKey, getDefaultEffectiveRateVO(prescriptionKey));
                } else {
                    EffectiveResultDTO rateVO = new EffectiveResultDTO();
                    rateVO.setBusinessCode(prescriptionKey);

                    BigDecimal avgValidRate = validResults.stream()
                            .map(EffectiveResultDTO::getValidRate)
                            .reduce(BigDecimal.ZERO, BigDecimal::add)
                            .divide(new BigDecimal(validResults.size()), 2, RoundingMode.HALF_UP);

                    BigDecimal avgCureRate = validResults.stream()
                            .map(EffectiveResultDTO::getCureRate)
                            .reduce(BigDecimal.ZERO, BigDecimal::add)
                            .divide(new BigDecimal(validResults.size()), 2, RoundingMode.HALF_UP);

                    rateVO.setValidRate(avgValidRate);
                    rateVO.setCureRate(avgCureRate);
                    resultMap.put(prescriptionKey, BeanUtil.copyProperties(rateVO, EffectiveRateVO.class));
                }
            });
        }
        return resultMap;
    }

    private EffectiveRateVO getDefaultEffectiveRateVO(String prescriptionSn) {
        EffectiveResultDTO effectiveResultDTO = new EffectiveResultDTO();
        effectiveResultDTO.setBusinessCode(prescriptionSn);
        effectiveResultDTO.setValidRate(null);
        effectiveResultDTO.setCureRate(null);
        return BeanUtil.copyProperties(effectiveResultDTO, EffectiveRateVO.class);
    }
}
