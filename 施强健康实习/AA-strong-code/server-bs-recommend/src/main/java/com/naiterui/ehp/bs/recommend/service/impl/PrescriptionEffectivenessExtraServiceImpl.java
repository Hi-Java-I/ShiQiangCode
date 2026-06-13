package com.naiterui.ehp.bs.recommend.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.order.constants.enums.PrescriptionTypeEnum;
import com.drstrong.health.product.model.dto.medicine.ProductDetailInfoDTO;
import com.drstrong.health.product.model.dto.product.MedicineDetailInfoVO;
import com.drstrong.health.product.model.dto.product.MedicinePriceInfoVO;
import com.drstrong.health.product.model.enums.DelFlagEnum;
import com.drstrong.health.product.model.enums.ProductTypeEnum;
import com.drstrong.health.product.model.request.product.MedicineDetailReq;
import com.drstrong.health.product.model.request.product.QueryMedicinePriceReq;
import com.drstrong.health.product.model.request.product.RecommendSkuInfo;
import com.drstrong.health.product.remote.model.request.sku.QueryAgencySkuRequest;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bs.recommend.bean.*;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionSkuDetailEntity;
import com.naiterui.ehp.bs.recommend.bo.DrMedicationRecomInfoBO;
import com.naiterui.ehp.bs.recommend.dto.CombinationPrescriptionInfoDTO;
import com.naiterui.ehp.bs.recommend.dto.DetermineEffectivenessDTO;
import com.naiterui.ehp.bs.recommend.dto.MedicationRecomDetailDTO;
import com.naiterui.ehp.bs.recommend.dto.PrescriptionEffectivenessExtraDTO;
import com.naiterui.ehp.bs.recommend.enums.DecideEnum;
import com.naiterui.ehp.bs.recommend.enums.PresCureStatusEnum;
import com.naiterui.ehp.bs.recommend.mapper.PrescriptionEffectivenessExtraMapper;
import com.naiterui.ehp.bs.recommend.mapper.PrescriptionEffectivenessMapper;
import com.naiterui.ehp.bs.recommend.mapper.prescription.PrescriptionSkuDetailMapper;
import com.naiterui.ehp.bs.recommend.remote.plus.ProductFeignPlus;
import com.naiterui.ehp.bs.recommend.service.*;
import com.naiterui.ehp.bs.recommend.service.combination.ICombinationPrescriptionService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceRelationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class PrescriptionEffectivenessExtraServiceImpl extends ServiceImpl<PrescriptionEffectivenessExtraMapper, PrescriptionEffectivenessExtra> implements IPrescriptionEffectivenessExtraService {

    @Resource
    private IPrescriptionInstanceRelationService prescriptionInstanceRelationService;

    @Resource
    private IPrescriptionRecommendationRelationService prescriptionRecommendationRelationService;

    @Resource
    private IDrMedicationRecomDiagnosisService drMedicationRecomDiagnosisService;

    @Resource
    private IDrMedicationRecomDetailService drMedicationRecomDetailService;

    @Resource
    private ICombinationPrescriptionService combinationPrescriptionService;

    @Resource
    private ProductFeignPlus productFeignPlus;

    @Resource
    private IPrescriptionEffectivenessService prescriptionEffectivenessService;

    @Resource
    private PrescriptionEffectivenessMapper prescriptionEffectivenessMapper;

    @Resource
    private PrescriptionSkuDetailMapper prescriptionSkuDetailMapper;

    @Resource
    private PrescriptionEffectivenessExtraMapper prescriptionEffectivenessExtraMapper;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void removePrescriptionEffectivenessExtra(String serialNumber) {
        log.info("removePrescriptionEffectivenessExtra serialNumber={}", serialNumber);
        PrescriptionInstanceRelation prescriptionInstanceRelation = prescriptionInstanceRelationService.queryByInstanceSn(serialNumber);
        if (Objects.isNull(prescriptionInstanceRelation)) {
            log.error("removePrescriptionEffectivenessExtra 未查询到处方信息, serialNumber={}", serialNumber);
            return;
        }
        this.remove(Wrappers.<PrescriptionEffectivenessExtra>lambdaQuery().eq(PrescriptionEffectivenessExtra::getParentSn, prescriptionInstanceRelation.getParentSn()));
        log.info("removePrescriptionEffectivenessExtra 删除父处方有效性信息成功, serialNumber={}", serialNumber);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveOrUpdateEffectivenessExtra(String serialNumber, Integer determineResult, Long userId, Integer role) {
        if (StrUtil.isEmpty(serialNumber)) {
            log.error("saveOrUpdateEffectivenessExtra serialNumber is null");
            return;
        }
        PrescriptionInstanceRelation prescriptionInstanceRelation = prescriptionInstanceRelationService.queryByInstanceSn(serialNumber);
        if (Objects.isNull(prescriptionInstanceRelation)) {
            log.error("saveOrUpdateEffectivenessExtra 未查询到处方信息, serialNumber={}", serialNumber);
            return;
        }
        LambdaQueryWrapper<PrescriptionEffectivenessExtra> wrapper = new LambdaQueryWrapper<>();
        //历史数据中version的时候父处方sn为instanceSn
        wrapper.eq(PrescriptionEffectivenessExtra::getParentSn, prescriptionInstanceRelation.getVersion() == -1 ? prescriptionInstanceRelation.getInstanceSn() : prescriptionInstanceRelation.getParentSn())
                .eq(PrescriptionEffectivenessExtra::getDeleteFlag, DelFlagEnum.UN_DELETED.getCode());
        int count = this.count(wrapper);
        DetermineEffectivenessDTO dto = new DetermineEffectivenessDTO();
        dto.setSerialNumber(serialNumber);
        dto.setDetermineResult(determineResult);
        if (count <= 0) {
            log.info("saveOrUpdateEffectivenessExtra 未查询到处方有效性信息-执行判定, serialNumber={}", serialNumber);
            saveEffectivenessExtra(dto, userId, role);
            return;
        }
        log.info("saveOrUpdateEffectivenessExtra 查询到处方有效性信息-执行更新, serialNumber={},count:{}", serialNumber, count);
        //更新判定
        updateEffectivenessExtra(dto, userId, role);
    }

    /**
     * 保存处方有效性信息
     *
     * @param dto
     * @param userId
     * @param role
     */
    private void saveEffectivenessExtra(DetermineEffectivenessDTO dto, Long userId, Integer role) {
        saveDetermining(dto.getSerialNumber(), dto.getDetermineResult(), userId, role);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateEffectivenessExtra(DetermineEffectivenessDTO dto, Long userId, Integer role) {
        log.info("updateEffectivenessExtra更新扩展信息 dto:{},userId:{},role:{}", JSONObject.toJSONString(dto), userId, role);
        //获取子处方信息
        PrescriptionInstanceRelation sonPrescriptionInstanceRelation = prescriptionInstanceRelationService.queryByInstanceSn(dto.getSerialNumber());
        if (Objects.isNull(sonPrescriptionInstanceRelation)) {
            log.error("updateEffectivenessExtra 未查询到子处方信息, serialNumber={}", dto.getSerialNumber());
            return;
        }
        String parentSn = sonPrescriptionInstanceRelation.getParentSn();
        List<PrescriptionInstanceRelation> parentInstanceRelations = prescriptionInstanceRelationService.listByParentSn(parentSn);
        LambdaQueryWrapper<PrescriptionEffectivenessExtra> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PrescriptionEffectivenessExtra::getParentSn, parentSn)
                .in(PrescriptionEffectivenessExtra::getSerialNumber, parentInstanceRelations.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(Collectors.toList()))
                .eq(PrescriptionEffectivenessExtra::getDeleteFlag, DelFlagEnum.UN_DELETED.getCode());
        List<PrescriptionEffectivenessExtra> list = this.list(wrapper);
        if (CollUtil.isEmpty(list)) {
            log.info("updateEffectivenessExtra 未查询到处方有效性信息, parentSn={}", parentSn);
            return;
        }
        for (PrescriptionEffectivenessExtra extra : list) {
            if (AccountTypeEnum.SYSTEM.getValue().equals(role)) {
                // 系统修改时：
                extra.setSystemResult(dto.getDetermineResult())
                        .setFinalResult(dto.getDetermineResult());
            } else {
                // 人工修改时：
                extra.setChangedBy(userId)
                        .setManualResult(dto.getDetermineResult())
                        .setFinalResult(dto.getDetermineResult());
            }
        }
        log.info("updateEffectivenessExtra 更新处理完成, parentSn={}, list={}", parentSn, JSONObject.toJSONString(list));
        this.saveOrUpdateBatch(list);
    }

    /**
     * 患者支付成功后，系统自动判断处方有效性并保存 （这里只有保存的逻辑，没有更新且都是直接判定为有效）
     *
     * @param recom
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void doSystemDeterminingExtraSave(MedicationRecom recom) {
        saveDetermining(recom.getSerialNumber(), PresCureStatusEnum.CURE_VALID.getCode(), 0L, AccountTypeEnum.SYSTEM.getValue());
    }

    private void saveDetermining(String serialNumber, Integer determineResult, Long userId, Integer role) {
        log.info("doSystemDeterminingExtraSave serialNumber={}, determineResult={}", serialNumber, determineResult);
        //获取父处方信息
        PrescriptionInstanceRelation sonPrescriptionInstanceRelation = prescriptionInstanceRelationService.queryByInstanceSn(serialNumber);

        log.info("doSystemDeterminingExtraSave sonPrescriptionInstanceRelation:{}", JSONObject.toJSONString(sonPrescriptionInstanceRelation));

        //父处方编号 历史数据中如果version为-1，则parentSn为instanceSn
        String parentSn = sonPrescriptionInstanceRelation.getVersion() == -1 ? sonPrescriptionInstanceRelation.getInstanceSn() : sonPrescriptionInstanceRelation.getParentSn();
        if (StrUtil.isEmpty(parentSn)) {
            log.error("doSystemDeterminingExtraSave 未查询到父处方信息, serialNumber={}", serialNumber);
            return;
        }

        List<String> instanceSns = new ArrayList<>();
        List<PrescriptionInstanceRelation> allSonPrescriptionInstanceRelations = new ArrayList<>();
        if (sonPrescriptionInstanceRelation.getVersion() != -1) {
            //获取父处方信息下的所有子处方信息
            allSonPrescriptionInstanceRelations = prescriptionInstanceRelationService.listByParentSn(parentSn);

            instanceSns = allSonPrescriptionInstanceRelations.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(Collectors.toList());
        } else {
            instanceSns.add(serialNumber);
        }

        log.info("doSystemDeterminingExtraSave 子处方信息 parentSn={}, instanceSns={}", parentSn, JSONObject.toJSONString(instanceSns));
        //获取父处方下的所有子处方的诊断信息
        List<DrMedicationRecomDiagnosis> diagnoses = drMedicationRecomDiagnosisService.listDiagnosisBySerialNumber(instanceSns);

        Map<String, List<DrMedicationRecomInfoBO>> diagnosisMap = drMedicationRecomDiagnosisService.mapDiagnosisBySerialNumbers(instanceSns);

        log.info("doSystemDeterminingExtraSave 子处方下诊断信息 parentSn={}, diagnosesSize={}", parentSn, diagnoses.size());


        //根据子处方信息找到对应处方中的推荐方、协定方、单药品以及相关诊断/证型信息
        //整体逻辑平铺顺序为1、推荐方（组合开方:包括单药品、协定方组合）2、单协定方 3、单西药 4、单中药材
        //药品
        List<PrescriptionEffectivenessExtra> singleMedication = new ArrayList<>();

        //协定方
        List<PrescriptionEffectivenessExtra> singleAgreement = new ArrayList<>();

        //推荐方
        List<PrescriptionEffectivenessExtra> singleRecommendation = new ArrayList<>();

        /**
         * ===========================推荐方平铺===========================
         */
        List<PrescriptionRecommendationRelation> recommendationRelations = prescriptionRecommendationRelationService.findNoModifiedRecommendation(parentSn);
        log.info("doSystemDeterminingExtraSave parentSn={}, recommendationRelationsSize={}", parentSn, recommendationRelations.size());

        //如果关联的父处方有推荐方就执行平铺推荐方逻辑，否则就执行单药品、协定方逻辑
        if (CollUtil.isNotEmpty(recommendationRelations)) {
            log.info("开始推荐方平铺~ parentSn:{},determineResult:{},sonPrescriptionInstanceRelation:{}", parentSn, determineResult, JSONObject.toJSONString(sonPrescriptionInstanceRelation));
            recommendationDeal(parentSn,
                    singleMedication,
                    singleAgreement,
                    singleRecommendation,
                    diagnoses,
                    recommendationRelations,
                    determineResult,
                    userId,
                    role,
                    serialNumber,
                    allSonPrescriptionInstanceRelations);
        }


        /**
         * ===========================协定方平铺===========================
         */
        //协定方
        List<PrescriptionInstanceRelation> protocolPrescription = allSonPrescriptionInstanceRelations.stream()
                .filter(p -> (p.getInstanceType() == 2 && p.getInstanceBusinessType() == 1))
                .collect(Collectors.toList());
        if (CollUtil.isNotEmpty(protocolPrescription)) {
            log.info("开始协定方平铺~ parentSn:{},determineResult:{},singleWesternDrug:{}", parentSn, determineResult, JSONObject.toJSONString(protocolPrescription));
            protocolPrescription.forEach(p -> {
                singleProtocolPrescriptionDeal(parentSn,
                        singleAgreement,
                        singleMedication,
                        diagnosisMap.get(p.getInstanceSn()),
                        p,
                        determineResult,
                        userId,
                        role);
            });
        }

        //因为药品和药材都在同一个detail表中，所以只查一遍
        List<MedicationRecomDetailDTO> medicationRecomDetailDTOS = drMedicationRecomDetailService.listBySerialNumberAndTypes(instanceSns);
        log.info("doSystemDeterminingExtraSave son.getInstanceSn={}, medicationRecomDetailDTOSSize={}", sonPrescriptionInstanceRelation.getInstanceSn(), medicationRecomDetailDTOS.size());


        /**
         * ===========================单中药材平铺===========================
         */
        //单中药品
        List<PrescriptionInstanceRelation> singleChineseDrug = allSonPrescriptionInstanceRelations.stream()
                .filter(p -> (p.getInstanceType() == 2 && p.getInstanceBusinessType() == 0))
                .collect(Collectors.toList());
        if (CollUtil.isNotEmpty(singleChineseDrug)) {
            log.info("开始单中药平铺~ parentSn:{},determineResult:{},singleWesternDrug:{}", parentSn, determineResult, JSONObject.toJSONString(singleChineseDrug));
            singleChineseDrug.forEach(p -> {
                singleChineseDrugDeal(parentSn,
                        singleMedication,
                        diagnosisMap.get(p.getInstanceSn()),
                        medicationRecomDetailDTOS,
                        determineResult,
                        userId,
                        role,
                        p.getInstanceSn());
            });
        }

        /**
         * ===========================单西药平铺===========================
         */
        //单西药
        List<PrescriptionInstanceRelation> singleWesternDrug = allSonPrescriptionInstanceRelations.stream()
                .filter(p -> (p.getInstanceType() == 1 && p.getInstanceBusinessType() == 0))
                .collect(Collectors.toList());

        if (CollUtil.isNotEmpty(singleWesternDrug)) {
            log.info("开始单西药平铺~ parentSn:{},determineResult:{},singleWesternDrug:{}", parentSn, determineResult, JSONObject.toJSONString(singleWesternDrug));
            singleWesternDrug.forEach(p -> {
                singleWesternDrugDeal(parentSn,
                        singleMedication,
                        diagnosisMap.get(p.getInstanceSn()),
                        medicationRecomDetailDTOS,
                        determineResult,
                        userId,
                        role,
                        p.getInstanceSn());
            });
        }


        singleRecommendation.addAll(singleAgreement);
        singleRecommendation.addAll(singleMedication);
        this.saveBatch(singleRecommendation);
    }

    private void recommendationDeal(String parentSn,
                                    List<PrescriptionEffectivenessExtra> singleMedication,
                                    List<PrescriptionEffectivenessExtra> singleAgreement,
                                    List<PrescriptionEffectivenessExtra> singleRecommendation,
                                    List<DrMedicationRecomDiagnosis> diagnoses,
                                    List<PrescriptionRecommendationRelation> recommendationRelations,
                                    Integer determineResult,
                                    Long userId,
                                    Integer role,
                                    String serialNumber,
                                    List<PrescriptionInstanceRelation> allSonPrescriptionInstanceRelations) {
        List<String> recommendSns = recommendationRelations.stream()
                .map(PrescriptionRecommendationRelation::getRecommendationSn)
                .collect(Collectors.toList());
        //获取推荐方模板药品信息
        List<CombinationPrescriptionInfoDTO> combinationPrescriptionInfoDTOS = combinationPrescriptionService.queryCombinationAndDetail(recommendSns);
        Map<String, CombinationPrescriptionInfoDTO> combinationMap = combinationPrescriptionInfoDTOS.stream()
                .collect(Collectors.toMap(CombinationPrescriptionInfoDTO::getCombinationSn, c -> c, (v1, v2) -> v1));

        //有数据，说明存在推荐方且未修改推荐方内容，查询推荐方对应组合药品信息
        recommendationRelations.forEach(recommendation -> {
            LambdaQueryWrapper<PrescriptionEffectivenessExtra> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(PrescriptionEffectivenessExtra::getPrescriptionRecomSn, recommendation.getRecommendationSn())
                    .eq(PrescriptionEffectivenessExtra::getParentSn, parentSn)
                    .eq(PrescriptionEffectivenessExtra::getDeleteFlag, DelFlagEnum.UN_DELETED.getValue());
            //已经存在，则不保存
            int count = this.count(wrapper);
            log.info("推荐方:{}是否存在 count:{}", recommendation.getRecommendationSn(), count);
            if (count > 0) {
                return;
            }
            //1、保存推荐方关联诊断
            diagnoses.forEach(d -> {
                PrescriptionEffectivenessExtra prescriptionEffectivenessExtra = new PrescriptionEffectivenessExtra();
                prescriptionEffectivenessExtra.setSerialNumber(parentSn)
                        .setParentSn(parentSn)
                        .setPrescriptionRecomSn(recommendation.getRecommendationSn())
                        .setDecideType(DecideEnum.RECOMMEND.getCode())
                        .setDiagnosisId(d.getDiagnosisId())
                        .setDiagnosisType(d.getDiagnosisType())
                        .setCreatedBy(userId)
                        .setCreatedBy(userId);
                if (AccountTypeEnum.SYSTEM.getValue().equals(role)) {
                    prescriptionEffectivenessExtra.setSystemResult(determineResult)
                            .setFinalResult(determineResult);
                } else {
                    prescriptionEffectivenessExtra.setManualResult(determineResult)
                            .setFinalResult(determineResult);
                }
                singleRecommendation.add(prescriptionEffectivenessExtra);
            });

            //获取协定方下的药材
            List<String> prescriptionSns = combinationPrescriptionInfoDTOS.stream()
                    .filter(c -> ProductTypeEnum.AGREEMENT_COMBINATION.getCode().equals(c.getMedicationType()))
                    .map(CombinationPrescriptionInfoDTO::getMedicineCode)
                    .collect(Collectors.toList());
            log.info("推荐方下协定方编码 prescriptionSns:{}", prescriptionSns);
            Map<String, List<PrescriptionSkuDetailEntity>> prescriptionMap;
            if (CollUtil.isNotEmpty(prescriptionSns)) {
                LambdaQueryWrapper<PrescriptionSkuDetailEntity> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.in(PrescriptionSkuDetailEntity::getPrescriptionSn, prescriptionSns)
                        .eq(PrescriptionSkuDetailEntity::getSkuType, 2)
                        .eq(PrescriptionSkuDetailEntity::getDelFlag, DelFlagEnum.UN_DELETED.getValue());
                List<PrescriptionSkuDetailEntity> prescriptionSkuDetailEntities = prescriptionSkuDetailMapper.selectList(queryWrapper);
                //协定方药材map
                prescriptionMap = prescriptionSkuDetailEntities.stream().collect(Collectors.groupingBy(PrescriptionSkuDetailEntity::getPrescriptionSn));
            } else {
                prescriptionMap = Maps.newHashMap();
            }
            Map<String, PrescriptionInstanceRelation> prescriptionInstanceRelationMap = allSonPrescriptionInstanceRelations.stream()
                    .filter(a -> StrUtil.isNotBlank(a.getPrescriptionSn()))
                    .collect(Collectors.toMap(PrescriptionInstanceRelation::getPrescriptionSn, e -> e, (v1, v2) -> v1));
            PrescriptionInstanceRelation westernRelation = allSonPrescriptionInstanceRelations.stream()
                    .filter(a -> (a.getInstanceBusinessType() == 0 && a.getInstanceType() == 1))
                    .findFirst().orElse(null);
            //2、保存推荐方组合药品信息关联诊断(推荐方下的协定方和单药品)
            diagnoses.forEach(d -> {
                CombinationPrescriptionInfoDTO combinationPrescriptionInfoDTO = combinationMap.get(recommendation.getRecommendationSn());
                if (Objects.isNull(combinationPrescriptionInfoDTO)) {
                    log.warn("推荐方模板不存在 combinationMap:{}", combinationMap);
                    return;
                }
                if (ProductTypeEnum.AGREEMENT_COMBINATION.getCode().equals(combinationPrescriptionInfoDTO.getMedicationType())) {
                    log.info("开始推荐方下协定方平铺~ parentSn:{},determineResult:{},prescriptionMap:{}", parentSn, determineResult, JSONObject.toJSONString(prescriptionMap));
                    //协定方
                    PrescriptionEffectivenessExtra prescriptionEffectivenessExtra = new PrescriptionEffectivenessExtra();
                    PrescriptionInstanceRelation instanceRelation = prescriptionInstanceRelationMap.get(combinationPrescriptionInfoDTO.getMedicineCode());
                    prescriptionEffectivenessExtra.setSerialNumber(Objects.isNull(instanceRelation) ? serialNumber : instanceRelation.getInstanceSn())
                            .setParentSn(parentSn)
                            .setPrescriptionRecomSn(recommendation.getRecommendationSn())
                            .setPrescriptionSn(combinationPrescriptionInfoDTO.getMedicineCode())
                            .setDecideType(DecideEnum.AGREEMENT.getCode())
                            .setDiagnosisId(d.getDiagnosisId())
                            .setDiagnosisType(d.getDiagnosisType())
                            .setCreatedBy(userId)
                            .setChangedBy(userId);
                    if (AccountTypeEnum.SYSTEM.getValue().equals(role)) {
                        prescriptionEffectivenessExtra.setSystemResult(determineResult)
                                .setFinalResult(determineResult);
                    } else {
                        prescriptionEffectivenessExtra.setManualResult(determineResult)
                                .setFinalResult(determineResult);
                    }
                    singleAgreement.add(prescriptionEffectivenessExtra);
                    //协定方下药药材
                    if (Objects.nonNull(prescriptionMap.get(combinationPrescriptionInfoDTO.getMedicineCode()))) {
                        prescriptionMap.get(combinationPrescriptionInfoDTO.getMedicineCode()).forEach(prescriptionSkuDetailEntity -> {
                            PrescriptionEffectivenessExtra prescriptionEffectivenessExtraSon = new PrescriptionEffectivenessExtra();
                            prescriptionEffectivenessExtraSon.setSerialNumber(Objects.isNull(instanceRelation.getPrescriptionSn()) ? serialNumber : instanceRelation.getInstanceSn())
                                    .setParentSn(parentSn)
                                    .setPrescriptionRecomSn(recommendation.getRecommendationSn())
                                    .setPrescriptionSn(combinationPrescriptionInfoDTO.getMedicineCode())
                                    .setDecideType(DecideEnum.MEDICATION.getCode())
                                    .setMedicationType(2)
                                    .setMedicineCode(prescriptionSkuDetailEntity.getSkuCode())
                                    .setDiagnosisId(d.getDiagnosisId())
                                    .setDiagnosisType(d.getDiagnosisType())
                                    .setCreatedBy(userId)
                                    .setChangedBy(userId);
                            if (AccountTypeEnum.SYSTEM.getValue().equals(role)) {
                                prescriptionEffectivenessExtraSon.setSystemResult(determineResult)
                                        .setFinalResult(determineResult);
                            } else {
                                prescriptionEffectivenessExtraSon.setManualResult(determineResult)
                                        .setFinalResult(determineResult);
                            }
                            singleMedication.add(prescriptionEffectivenessExtraSon);
                        });
                    }
                } else if (ProductTypeEnum.MEDICINE.getCode().equals(combinationPrescriptionInfoDTO.getMedicationType())
                        || ProductTypeEnum.CHINESE_PATENT.getCode().equals(combinationPrescriptionInfoDTO.getMedicationType())) {
                    //单药品
                    log.info("开始推荐方下单药品平铺~ parentSn:{},medicineCode:{}", parentSn, combinationPrescriptionInfoDTO.getMedicineCode());
                    PrescriptionEffectivenessExtra prescriptionEffectivenessExtra = new PrescriptionEffectivenessExtra();
                    prescriptionEffectivenessExtra.setSerialNumber(Objects.isNull(westernRelation) ? serialNumber : westernRelation.getInstanceSn())
                            .setParentSn(parentSn)
                            .setPrescriptionRecomSn(recommendation.getRecommendationSn())
                            .setDecideType(DecideEnum.MEDICATION.getCode())
                            .setMedicationType(1)
                            .setMedicineCode(combinationPrescriptionInfoDTO.getMedicineCode())
                            .setDiagnosisId(d.getDiagnosisId())
                            .setDiagnosisType(d.getDiagnosisType())
                            .setChangedBy(userId)
                            .setCreatedBy(userId);
                    if (AccountTypeEnum.SYSTEM.getValue().equals(role)) {
                        prescriptionEffectivenessExtra.setSystemResult(determineResult)
                                .setFinalResult(determineResult);
                    } else {
                        prescriptionEffectivenessExtra.setManualResult(determineResult)
                                .setFinalResult(determineResult);
                    }
                    singleMedication.add(prescriptionEffectivenessExtra);
                }
            });
        });
    }

    private void singleProtocolPrescriptionDeal(String parentSn,
                                                List<PrescriptionEffectivenessExtra> singleAgreement,
                                                List<PrescriptionEffectivenessExtra> singleMedication,
                                                List<DrMedicationRecomInfoBO> diagnoses,
                                                PrescriptionInstanceRelation son,
                                                Integer determineResult,
                                                Long userId,
                                                Integer role) {
        List<PrescriptionEffectivenessExtra> singleProtocolPrescriptionEffectivenessExtras = new ArrayList<>();
        List<PrescriptionEffectivenessExtra> singleMedicationPrescriptionEffectivenessExtras = new ArrayList<>();
        //获取协定方下的药材
        LambdaQueryWrapper<PrescriptionSkuDetailEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(PrescriptionSkuDetailEntity::getPrescriptionSn, son.getPrescriptionSn())
                .eq(PrescriptionSkuDetailEntity::getSkuType, 2)
                .eq(PrescriptionSkuDetailEntity::getDelFlag, DelFlagEnum.UN_DELETED.getValue());
        List<PrescriptionSkuDetailEntity> prescriptionSkuDetailEntities = prescriptionSkuDetailMapper.selectList(queryWrapper);
        //协定方药材map
        Map<String, List<PrescriptionSkuDetailEntity>> prescriptionMap = prescriptionSkuDetailEntities.stream().collect(Collectors.groupingBy(PrescriptionSkuDetailEntity::getPrescriptionSn));

        diagnoses.forEach(d -> {
            boolean exists = singleAgreement.stream().anyMatch(m -> m.getPrescriptionSn().equals(son.getPrescriptionSn()));
            if (!exists) {
                PrescriptionEffectivenessExtra prescriptionEffectivenessExtra = new PrescriptionEffectivenessExtra();
                prescriptionEffectivenessExtra.setSerialNumber(son.getInstanceSn())
                        .setParentSn(parentSn)
                        .setPrescriptionSn(son.getPrescriptionSn())
                        .setDecideType(DecideEnum.AGREEMENT.getCode())
                        .setDiagnosisType(d.getDiagnosisType())
                        .setDiagnosisId(d.getDiagnosisId())
                        .setCreatedBy(userId)
                        .setChangedBy(userId);
                if (AccountTypeEnum.SYSTEM.getValue().equals(role)) {
                    prescriptionEffectivenessExtra.setSystemResult(determineResult)
                            .setFinalResult(determineResult);
                } else {
                    prescriptionEffectivenessExtra.setManualResult(determineResult)
                            .setFinalResult(determineResult);
                }
                singleProtocolPrescriptionEffectivenessExtras.add(prescriptionEffectivenessExtra);
                //协定方下的药材
                // 获取 prescriptionSn 对应的处方数据
                List<PrescriptionSkuDetailEntity> prescriptionSkuDetailEntityList = prescriptionMap.get(son.getPrescriptionSn());
                log.info("开始单协定方下的药材平铺~ prescriptionSkuDetailEntityList:{},prescriptionSn:{}", JSONObject.toJSONString(prescriptionSkuDetailEntityList), son.getPrescriptionSn());
                if (prescriptionSkuDetailEntityList != null && !prescriptionSkuDetailEntityList.isEmpty()) {
                    // 如果不为空，遍历处理
                    prescriptionSkuDetailEntityList.forEach(m -> {
                        PrescriptionEffectivenessExtra prescriptionEffectivenessExtraSon = new PrescriptionEffectivenessExtra();
                        prescriptionEffectivenessExtraSon.setSerialNumber(son.getInstanceSn())
                                .setParentSn(parentSn)
                                .setPrescriptionSn(son.getPrescriptionSn())
                                .setDecideType(DecideEnum.MEDICATION.getCode())
                                .setMedicationType(m.getSkuType())
                                .setMedicineCode(m.getSkuCode())
                                .setDiagnosisType(d.getDiagnosisType())
                                .setDiagnosisId(d.getDiagnosisId())
                                .setCreatedBy(userId)
                                .setChangedBy(userId);
                        if (AccountTypeEnum.SYSTEM.getValue().equals(role)) {
                            prescriptionEffectivenessExtraSon.setSystemResult(determineResult)
                                    .setFinalResult(determineResult);
                        } else {
                            prescriptionEffectivenessExtraSon.setManualResult(determineResult)
                                    .setFinalResult(determineResult);
                        }
                        singleMedicationPrescriptionEffectivenessExtras.add(prescriptionEffectivenessExtraSon);
                    });
                }
            }
        });
        singleAgreement.addAll(singleProtocolPrescriptionEffectivenessExtras);
        singleMedication.addAll(singleMedicationPrescriptionEffectivenessExtras);
    }

    private void singleChineseDrugDeal(String parentSn,
                                       List<PrescriptionEffectivenessExtra> singleMedication,
                                       List<DrMedicationRecomInfoBO> diagnoses,
                                       List<MedicationRecomDetailDTO> medicationRecomDetailDTOS,
                                       Integer determineResult,
                                       Long userId,
                                       Integer role,
                                       String serialNumber) {
        dealChineseMedicationInfo(medicationRecomDetailDTOS);
        List<PrescriptionEffectivenessExtra> singleProtocolChineseDrugEffectivenessExtras = new ArrayList<>();
        diagnoses.forEach(d -> {
            //判断是否存在相同的药品，不存在就加入
            for (MedicationRecomDetailDTO medicationRecomDetailDTO : medicationRecomDetailDTOS) {
                boolean exists = singleMedication.stream()
                        .anyMatch(m -> m.getMedicineCode().equals(medicationRecomDetailDTO.getMedicineCode()));
                if (!exists) {
                    PrescriptionEffectivenessExtra prescriptionEffectivenessExtra = new PrescriptionEffectivenessExtra();
                    prescriptionEffectivenessExtra.setSerialNumber(serialNumber)
                            .setParentSn(parentSn)
                            .setDecideType(DecideEnum.MEDICATION.getCode())
                            .setMedicationType(2)
                            .setMedicineCode(medicationRecomDetailDTO.getMedicineCode())
                            .setDiagnosisType(d.getDiagnosisType())
                            .setDiagnosisId(d.getDiagnosisId())
                            .setCreatedBy(userId)
                            .setChangedBy(userId);
                    if (AccountTypeEnum.SYSTEM.getValue().equals(role)) {
                        prescriptionEffectivenessExtra.setSystemResult(determineResult)
                                .setFinalResult(determineResult);
                    } else {
                        prescriptionEffectivenessExtra.setManualResult(determineResult)
                                .setFinalResult(determineResult);
                    }
                    singleProtocolChineseDrugEffectivenessExtras.add(prescriptionEffectivenessExtra);
                }
            }

        });
        singleMedication.addAll(singleProtocolChineseDrugEffectivenessExtras);
    }

    private void singleWesternDrugDeal(String parentSn,
                                       List<PrescriptionEffectivenessExtra> singleMedication,
                                       List<DrMedicationRecomInfoBO> diagnoses,
                                       List<MedicationRecomDetailDTO> medicationRecomDetailDTOS,
                                       Integer determineResult,
                                       Long userId,
                                       Integer role,
                                       String serialNumber) {
        dealMedicationInfo(medicationRecomDetailDTOS);
        List<PrescriptionEffectivenessExtra> singleWesternDrugEffectivenessExtras = new ArrayList<>();
        diagnoses.forEach(d -> {
            //判断是否存在相同的药品，不存在就加入
            for (MedicationRecomDetailDTO medicationRecomDetailDTO : medicationRecomDetailDTOS) {
                boolean exists = singleMedication.stream()
                        .anyMatch(m -> m.getMedicineCode().equals(medicationRecomDetailDTO.getMedicineCode()));
                if (!exists) {
                    PrescriptionEffectivenessExtra prescriptionEffectivenessExtra = new PrescriptionEffectivenessExtra();
                    prescriptionEffectivenessExtra.setSerialNumber(serialNumber)
                            .setParentSn(parentSn)
                            .setDecideType(DecideEnum.MEDICATION.getCode())
                            .setMedicationType(1)
                            .setMedicineCode(medicationRecomDetailDTO.getMedicineCode())
                            .setDiagnosisType(d.getDiagnosisType())
                            .setDiagnosisId(d.getDiagnosisId())
                            .setCreatedBy(userId)
                            .setChangedBy(userId);
                    if (AccountTypeEnum.SYSTEM.getValue().equals(role)) {
                        prescriptionEffectivenessExtra.setSystemResult(determineResult)
                                .setFinalResult(determineResult);
                    } else {
                        prescriptionEffectivenessExtra.setManualResult(determineResult)
                                .setFinalResult(determineResult);
                    }
                    singleWesternDrugEffectivenessExtras.add(prescriptionEffectivenessExtra);
                }
            }

        });
        singleMedication.addAll(singleWesternDrugEffectivenessExtras);
    }

    private void dealChineseMedicationInfo(List<MedicationRecomDetailDTO> medicationRecomDetailDTOS) {
        List<Long> skuIds = medicationRecomDetailDTOS.stream().map(MedicationRecomDetailDTO::getSkuId).distinct().collect(Collectors.toList());
//        List<ProductDetailInfoDTO> productDetailInfoDTOS = productFeignPlus.queryProductDetailsByAgencySku(setChineseQueryParam(skuIds));
        List<MedicinePriceInfoVO> medicinePriceInfoVOS = productFeignPlus.queryMedicineDetailInfoVOListV2(setChineseQueryParamV2(skuIds));
        log.info("dealChineseMedicationInfo medicinePriceInfoVOS: {}", JSONObject.toJSONString(medicinePriceInfoVOS));
        // 构建新老 skuId 的映射关系，优先匹配新 skuId
        Map<Long, String> skuIdToSkuCodeMap = medicinePriceInfoVOS.stream()
                // 确保 skuCode 不为空
                .filter(vo -> vo.getSkuCode() != null)
                .collect(Collectors.toMap(
                        // Key 生成逻辑: 如果当前 vo 的 skuId 在目标列表中存在，则用 skuId；否则尝试用 oldSkuId
                        vo -> skuIds.contains(vo.getSkuId()) ? vo.getSkuId() :
                                (vo.getOldSkuId() != null && skuIds.contains(vo.getOldSkuId()) ? vo.getOldSkuId() : null),
                        MedicinePriceInfoVO::getSkuCode,
                        // 处理重复 key（保留第一个出现的值）
                        (existing, replacement) -> existing,
                        // 过滤掉无法匹配新老 ID 的条目
                        () -> new HashMap<>(medicinePriceInfoVOS.size())
                ))
                .entrySet().stream()
                // 移除 key 为 null 的无效条目
                .filter(entry -> entry.getKey() != null)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        log.info("dealChineseMedicationInfo skuIdToSkuCodeMap: {}", JSONObject.toJSONString(skuIdToSkuCodeMap));
        // 遍历 medicationRecomDetailDTOS，直接通过 oldSkuId 获取 skuCode
        medicationRecomDetailDTOS.forEach(medicationRecomDetailDTO -> {
            medicationRecomDetailDTO.setMedicineCode(skuIdToSkuCodeMap.get(medicationRecomDetailDTO.getSkuId()));
            medicationRecomDetailDTO.setName(medicationRecomDetailDTO.getName());
        });
        //过滤掉药品编码为空的数据
        medicationRecomDetailDTOS.removeIf(medicationRecomDetailDTO -> StrUtil.isBlank(medicationRecomDetailDTO.getMedicineCode()));
    }


    /**
     * 处方药品表中只有skuid没有药品编码，需要查询药品编码
     *
     * @param medicationRecomDetailDTOS
     */
    private void dealMedicationInfo(List<MedicationRecomDetailDTO> medicationRecomDetailDTOS) {
        List<Long> skuIds = medicationRecomDetailDTOS.stream().map(MedicationRecomDetailDTO::getSkuId).distinct().collect(Collectors.toList());
//        List<MedicineDetailInfoVO> medicineDetailInfoVOS = productFeignPlus.queryMedicineDetailInfoVOList(setWesternQueryParams(skuIds));
        List<MedicinePriceInfoVO> medicinePriceInfoVOS = productFeignPlus.queryMedicineDetailInfoVOListV2(setWesternQueryParamsV2(skuIds));
        log.info("dealMedicationInfo medicinePriceInfoVOS: {}", JSONObject.toJSONString(medicinePriceInfoVOS));
        // 构建新老 skuId 的映射关系，优先匹配新 skuId
        Map<Long, String> skuIdToSkuCodeMap = medicinePriceInfoVOS.stream()
                .filter(vo -> vo.getSkuCode() != null) // 确保 skuCode 不为空
                .collect(Collectors.toMap(
                        // Key 生成逻辑: 如果当前 vo 的 skuId 在目标列表中存在，则用 skuId；否则尝试用 oldSkuId
                        vo -> skuIds.contains(vo.getSkuId()) ? vo.getSkuId() :
                                (vo.getOldSkuId() != null && skuIds.contains(vo.getOldSkuId()) ? vo.getOldSkuId() : null),
                        MedicinePriceInfoVO::getSkuCode,
                        // 处理重复 key（保留第一个出现的值）
                        (existing, replacement) -> existing,
                        // 过滤掉无法匹配新老 ID 的条目
                        () -> new HashMap<>(medicinePriceInfoVOS.size())
                ))
                .entrySet().stream()
                // 移除 key 为 null 的无效条目
                .filter(entry -> entry.getKey() != null)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        log.info("dealMedicationInfo skuIdToSkuCodeMap: {}", JSONObject.toJSONString(skuIdToSkuCodeMap));
        // 遍历 medicationRecomDetailDTOS，直接通过 skuId 获取 skuCode
        medicationRecomDetailDTOS.forEach(medicationRecomDetailDTO -> {
            medicationRecomDetailDTO.setMedicineCode(skuIdToSkuCodeMap.get(medicationRecomDetailDTO.getSkuId()));
            medicationRecomDetailDTO.setName(skuIdToSkuCodeMap.get(medicationRecomDetailDTO.getSkuId()));
        });
        //过滤掉药品编码为空的数据
        medicationRecomDetailDTOS.removeIf(medicationRecomDetailDTO -> StrUtil.isBlank(medicationRecomDetailDTO.getMedicineCode()));
    }


    public static MedicineDetailReq setWesternQueryParams(List<Long> skuIds) {
        List<RecommendSkuInfo> recommendSkuInfos = skuIds.stream()
                .map(skuId -> {
                    RecommendSkuInfo recommendSkuInfo = new RecommendSkuInfo();
                    recommendSkuInfo.setSkuId(skuId);
//                    recommendSkuInfo.setSkuType(ProductTypeEnum.MEDICINE.getCode());
                    recommendSkuInfo.setQuantity(1);
                    return recommendSkuInfo;
                })
                .collect(Collectors.toList());

        MedicineDetailReq req = new MedicineDetailReq();
        req.setEnableCompatibleOld(true);
        req.setAgencyId(2L);
        req.setRecommendSkuInfoList(recommendSkuInfos);
        return req;
    }
    public static QueryMedicinePriceReq setWesternQueryParamsV2(List<Long> skuIds) {
        QueryMedicinePriceReq queryMedicinePriceReq = new QueryMedicinePriceReq();
        queryMedicinePriceReq.setEnableCompatibleOld(true);
        queryMedicinePriceReq.setAgencyId(2L);
        List<RecommendSkuInfo> recommendSkuInfos = skuIds.stream()
                .map(skuId -> {
                    RecommendSkuInfo recommendSkuInfo = new RecommendSkuInfo();
                    recommendSkuInfo.setSkuId(skuId);
                    recommendSkuInfo.setSkuType(ProductTypeEnum.MEDICINE.getCode());
                    recommendSkuInfo.setQuantity(1);
                    return recommendSkuInfo;
                })
                .collect(Collectors.toList());
        queryMedicinePriceReq.setRecommendSkuInfoList(recommendSkuInfos);
        return queryMedicinePriceReq;
    }

    private static QueryMedicinePriceReq setChineseQueryParamV2(List<Long> skuIds) {
        QueryMedicinePriceReq queryMedicinePriceReq = new QueryMedicinePriceReq();
        queryMedicinePriceReq.setEnableCompatibleOld(true);
        queryMedicinePriceReq.setAgencyId(2L);
        List<RecommendSkuInfo> recommendSkuInfos = skuIds.stream()
                .map(skuId -> {
                    RecommendSkuInfo recommendSkuInfo = new RecommendSkuInfo();
                    recommendSkuInfo.setSkuId(skuId);
                    recommendSkuInfo.setSkuType(ProductTypeEnum.CHINESE.getCode());
                    recommendSkuInfo.setQuantity(1);
                    return recommendSkuInfo;
                })
                .collect(Collectors.toList());
        queryMedicinePriceReq.setRecommendSkuInfoList(recommendSkuInfos);
        return queryMedicinePriceReq;
    }

    public static List<QueryAgencySkuRequest> setChineseQueryParam(List<Long> skuIds) {
        List<QueryAgencySkuRequest> queryAgencySkuRequestList = new ArrayList<>();
        skuIds.forEach(skuId -> {
            QueryAgencySkuRequest queryAgencySkuRequest = new QueryAgencySkuRequest();
            queryAgencySkuRequest.setSkuId(skuId);
            queryAgencySkuRequest.setAgencyId(2L);
            queryAgencySkuRequest.setRecommendType(PrescriptionTypeEnum.CHINESE_PRESCRIPTION_TYPE.getCode());
            queryAgencySkuRequestList.add(queryAgencySkuRequest);
        });
        return queryAgencySkuRequestList;
    }


    @Override
    public void dealHistoryV2(int batchSize) {
        log.info("dealHistoryV2 start");
        List<PrescriptionEffectiveness> dataList = prescriptionEffectivenessMapper.dealHistoryV2CountRangePage(batchSize);
        processData(dataList);
        log.info("dealHistoryV2 end");
    }

    //修复数据
    @Override
    public void repairHistory(int batchSize){
        log.info("repairHistory start");
        List<PrescriptionEffectivenessExtraDTO> dataList = prescriptionEffectivenessExtraMapper.repairHistoryCountRangePage(batchSize);
        dataList.forEach(prescriptionEffectivenessExtraDTO -> {
            prescriptionEffectivenessExtraDTO.setParentSn(prescriptionEffectivenessExtraDTO.getTmpParentSn());
        });
        List<PrescriptionEffectivenessExtra> prescriptionEffectivenessExtraList = BeanUtil.copyToList(dataList, PrescriptionEffectivenessExtra.class);
        SpringUtil.getBean(IPrescriptionEffectivenessExtraService.class).updateBatchById(prescriptionEffectivenessExtraList);
        log.info("repairHistory end");
    }

    /**
     * 分批查询数据
     *
     * @param batchSize 每批数据的数量
     */
    @Override
    public void dealHistory(int batchSize, Long startId, Long endId) {
        LambdaQueryWrapper<PrescriptionEffectiveness> wrapper = new LambdaQueryWrapper<>();
        wrapper.between(PrescriptionEffectiveness::getId, startId, endId)
                .eq(PrescriptionEffectiveness::getDeleteFlag, DelFlagEnum.UN_DELETED.getCode());
        // 获取总记录数
        int totalCount = prescriptionEffectivenessService.count(wrapper);
        // 计算总页数
        int totalPages = (int) Math.ceil((double) totalCount / batchSize);
        for (int pageNum = 1; pageNum <= totalPages; pageNum++) {

            int offset = (pageNum - 1) * batchSize;

            List<PrescriptionEffectiveness> dataList = prescriptionEffectivenessMapper.selectByIdRangePage(startId, endId, offset, batchSize);

            log.info("正在处理第{}页数据, 一共{}页, 总数:{}, 当前页数量:{}", pageNum, totalPages, totalCount, dataList.size());

            processData(dataList);
        }
    }

    /**
     * 处理数据的方法
     *
     * @param dataList 当前页的数据列表
     */
    private void processData(List<PrescriptionEffectiveness> dataList) {
        dealHistoryData(dataList);
    }


    public void dealHistoryData(List<PrescriptionEffectiveness> dataList) {
        if (CollUtil.isEmpty(dataList)) {
            log.info("dealHistoryData param is empty");
            return;
        }
        log.info("dealHistoryData 开始处理历史数据,起始id:{}", dataList.get(0).getId());
        //根据原表获取父处方表
        List<PrescriptionInstanceRelation> prescriptionInstanceRelations = prescriptionInstanceRelationService.queryByInstanceSns(dataList.stream()
                .map(PrescriptionEffectiveness::getSerialNumber)
                .collect(Collectors.toList()));
        //处方笺map
        Map<String, PrescriptionEffectiveness> effectivenessMap = dataList.stream()
                .collect(Collectors.toMap(PrescriptionEffectiveness::getSerialNumber, e -> e));

        //=======================================================
        //另一类是version不为-1，不为-1的就是有父处方编号的,包含了协定方等
        //父处方表新数据
        List<String> parentSns = prescriptionInstanceRelations.stream()
                .filter(p -> p.getVersion() != -1 && StrUtil.isNotBlank(p.getParentSn()))
                .map(PrescriptionInstanceRelation::getParentSn)
                .collect(Collectors.toList());

        //父处方为空的 这里也顺便处理了version为-1的处方笺
        List<PrescriptionInstanceRelation> blankPrescriptionRelations = prescriptionInstanceRelations.stream()
                .filter(p -> StrUtil.isBlank(p.getParentSn()))
                .collect(Collectors.toList());

        log.info("老数据version不为-1处方笺数量:{},父处方为空的数量:{}", parentSns.size(), blankPrescriptionRelations.size());
        if (CollUtil.isNotEmpty(parentSns) || CollUtil.isNotEmpty(blankPrescriptionRelations)) {
            //所有子处方
            List<PrescriptionInstanceRelation> prescriptionInstanceRelationsInstances = prescriptionInstanceRelationService.listByParentSn(new HashSet<>(parentSns));
            //合并
            prescriptionInstanceRelationsInstances.addAll(blankPrescriptionRelations);
            //将子处方区 单药品（中西药）和协定方
            //协定方
            List<PrescriptionEffectivenessExtra> prescriptionEffectivenessExtras = new ArrayList<>();
            List<PrescriptionInstanceRelation> protocolPrescription = prescriptionInstanceRelationsInstances.stream()
                    .filter(p -> (p.getInstanceType() == 2 && p.getInstanceBusinessType() == 1))
                    .collect(Collectors.toList());
            if (CollUtil.isNotEmpty(protocolPrescription)) {
                log.info("===============开始处理协定方===============处理协定方数量:{}", protocolPrescription.size());
                dealBatchProtocolPrescription(effectivenessMap, prescriptionEffectivenessExtras, protocolPrescription);
            }
            //单药品
            List<PrescriptionInstanceRelation> singleChineseAndWesternDrug = prescriptionInstanceRelationsInstances.stream()
                    .filter(p -> (p.getInstanceType() == 2 && p.getInstanceBusinessType() == 0)
                            || (p.getInstanceType() == 2 && p.getInstanceBusinessType() == 4)
                            || (p.getInstanceType() == 1 && p.getInstanceBusinessType() == 0)
                            || (p.getInstanceType() == 1 && p.getInstanceBusinessType() == 2)
                            || (p.getInstanceType() == 1 && p.getInstanceBusinessType() == 4)
                    )
                    .collect(Collectors.toList());
            if (CollUtil.isNotEmpty(singleChineseAndWesternDrug)) {
                log.info("===============开始处理单药品===============处理单药品数量:{}", singleChineseAndWesternDrug.size());
                dealBatchSingleDrug(effectivenessMap, prescriptionEffectivenessExtras, singleChineseAndWesternDrug);
            }
            //批量保存协定方和单药品
            SpringUtil.getBean(IPrescriptionEffectivenessExtraService.class).saveBatch(prescriptionEffectivenessExtras);
        }
        log.info("dealHistory 数据处理完成,结束id:{}", dataList.get(dataList.size() - 1).getId());
    }

    private void dealBatchSingleDrug(Map<String, PrescriptionEffectiveness> effectivenessMap, List<PrescriptionEffectivenessExtra> prescriptionEffectivenessExtras, List<PrescriptionInstanceRelation> singleChineseAndWesternDrug) {
        List<String> singleChineseDrugSerialNumbers = singleChineseAndWesternDrug.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(Collectors.toList());
        Map<String, PrescriptionInstanceRelation> parentRelation = singleChineseAndWesternDrug.stream().collect(Collectors.toMap(PrescriptionInstanceRelation::getInstanceSn, e -> e, (v1, v2) -> v1));
        Map<String, List<DrMedicationRecomInfoBO>> diagnosisMap = drMedicationRecomDiagnosisService.mapDiagnosisBySerialNumbers(singleChineseDrugSerialNumbers);
        Map<String, List<MedicationRecomDetailDTO>> medicationMap = getMedicationMap(singleChineseDrugSerialNumbers);
        log.info("诊断数量:{}===药品数量:{}", diagnosisMap.values().size(), medicationMap.values().size());
        diagnosisMap.forEach((k, v) -> {
            v.forEach(d -> {
                if (CollUtil.isNotEmpty(medicationMap.get(k))) {
                    List<MedicationRecomDetailDTO> medicationRecomDetailDTOS = medicationMap.get(k);
                    medicationRecomDetailDTOS.forEach(m -> {
                        PrescriptionEffectiveness prescriptionEffectiveness = effectivenessMap.get(m.getSerialNumber());
                        if (Objects.nonNull(prescriptionEffectiveness)){
                            PrescriptionEffectivenessExtra extra = new PrescriptionEffectivenessExtra();
                            extra.setParentSn(StrUtil.isBlank(parentRelation.get(k).getParentSn()) ? k : parentRelation.get(k).getParentSn())
                                    .setSerialNumber(m.getSerialNumber())
                                    .setDecideType(DecideEnum.MEDICATION.getCode())
                                    .setMedicationType(m.getRecomType())
                                    .setMedicineCode(m.getMedicineCode())
                                    .setDiagnosisType(d.getDiagnosisType())
                                    .setDiagnosisId(d.getDiagnosisId())
                                    .setManualResult(prescriptionEffectiveness.getManualResult())
                                    .setSystemResult(prescriptionEffectiveness.getSystemResult())
                                    .setFinalResult(prescriptionEffectiveness.getFinalResult());
                            prescriptionEffectivenessExtras.add(extra);
                        }
                    });
                }
            });
        });
    }

    private void dealBatchProtocolPrescription(Map<String, PrescriptionEffectiveness> effectivenessMap, List<PrescriptionEffectivenessExtra> prescriptionEffectivenessExtras, List<PrescriptionInstanceRelation> protocolPrescription) {
        List<String> protocolPrescriptionSerialNumbers = protocolPrescription.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(Collectors.toList());
        Map<String, PrescriptionInstanceRelation> protocolPrescriptionMap = protocolPrescription.stream().collect(Collectors.toMap(PrescriptionInstanceRelation::getInstanceSn, p -> p, (v1, v2) -> v1));
        Map<String, List<DrMedicationRecomInfoBO>> diagnosisMap = drMedicationRecomDiagnosisService.mapDiagnosisBySerialNumbers(protocolPrescriptionSerialNumbers);
        //协定方下药品平铺
        List<String> prescriptionSns = protocolPrescription.stream().map(PrescriptionInstanceRelation::getPrescriptionSn).collect(Collectors.toList());
        LambdaQueryWrapper<PrescriptionSkuDetailEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(PrescriptionSkuDetailEntity::getPrescriptionSn, prescriptionSns)
                .eq(PrescriptionSkuDetailEntity::getSkuType, 2)
                .eq(PrescriptionSkuDetailEntity::getDelFlag, DelFlagEnum.UN_DELETED.getValue());
        List<PrescriptionSkuDetailEntity> prescriptionSkuDetailEntities = prescriptionSkuDetailMapper.selectList(queryWrapper);
        //协定方药材map
        Map<String, List<PrescriptionSkuDetailEntity>> prescriptionMap = prescriptionSkuDetailEntities.stream().collect(Collectors.groupingBy(PrescriptionSkuDetailEntity::getPrescriptionSn));

        log.info("诊断数量:{}===协定方数量:{}", diagnosisMap.values().size(), protocolPrescription.size());
        diagnosisMap.forEach((k, v) -> {
            v.forEach(d -> {
                PrescriptionInstanceRelation protocolInstanceRelation = protocolPrescriptionMap.get(k);
                if (Objects.nonNull(protocolInstanceRelation)) {
                    PrescriptionEffectivenessExtra extra = new PrescriptionEffectivenessExtra();
                    PrescriptionEffectiveness prescriptionEffectiveness = effectivenessMap.get(protocolInstanceRelation.getInstanceSn());
                    if(Objects.nonNull(prescriptionEffectiveness)){
                        extra.setParentSn(StrUtil.isBlank(protocolInstanceRelation.getParentSn()) ? protocolInstanceRelation.getInstanceSn() : protocolInstanceRelation.getParentSn())
                                .setSerialNumber(protocolInstanceRelation.getInstanceSn())
                                .setDecideType(DecideEnum.AGREEMENT.getCode())
                                .setPrescriptionSn(protocolInstanceRelation.getPrescriptionSn())
                                .setDiagnosisType(d.getDiagnosisType())
                                .setDiagnosisId(d.getDiagnosisId())
                                .setManualResult(prescriptionEffectiveness.getManualResult())
                                .setSystemResult(prescriptionEffectiveness.getSystemResult())
                                .setFinalResult(prescriptionEffectiveness.getFinalResult());
                        prescriptionEffectivenessExtras.add(extra);
                        if (CollUtil.isNotEmpty(prescriptionMap.get(protocolInstanceRelation.getPrescriptionSn()))) {
                            prescriptionMap.get(protocolInstanceRelation.getPrescriptionSn()).forEach(p -> {
                                PrescriptionEffectivenessExtra extraDrug = new PrescriptionEffectivenessExtra();
                                extraDrug.setParentSn(StrUtil.isBlank(protocolInstanceRelation.getParentSn()) ? protocolInstanceRelation.getInstanceSn() : protocolInstanceRelation.getParentSn())
                                        .setSerialNumber(protocolInstanceRelation.getInstanceSn())
                                        .setDecideType(DecideEnum.MEDICATION.getCode())
                                        .setPrescriptionSn(protocolInstanceRelation.getPrescriptionSn())
                                        .setMedicationType(p.getSkuType())
                                        .setMedicineCode(p.getSkuCode())
                                        .setDiagnosisType(d.getDiagnosisType())
                                        .setDiagnosisId(d.getDiagnosisId())
                                        .setManualResult(prescriptionEffectiveness.getManualResult())
                                        .setSystemResult(prescriptionEffectiveness.getSystemResult())
                                        .setFinalResult(prescriptionEffectiveness.getFinalResult());
                                prescriptionEffectivenessExtras.add(extraDrug);
                            });
                        }
                    }

                }
            });
        });
    }

    private Map<String, List<MedicationRecomDetailDTO>> getMedicationMap(List<String> serialNumbers) {
        List<MedicationRecomDetailDTO> medicationList = drMedicationRecomDetailService.listBySerialNumberAndTypes(serialNumbers);
        List<MedicationRecomDetailDTO> chineseMedication = medicationList.stream()
                .filter(m -> PrescriptionTypeEnum.CHINESE_PRESCRIPTION_TYPE.getCode().equals(m.getRecomType()))
                .collect(Collectors.toList());
        dealChineseMedicationInfo(chineseMedication);
        List<MedicationRecomDetailDTO> westernMedication = medicationList.stream()
                .filter(m -> PrescriptionTypeEnum.WESTERN_PRESCRIPTION_TYPE.getCode().equals(m.getRecomType()))
                .collect(Collectors.toList());
        dealMedicationInfo(westernMedication);
        westernMedication.addAll(chineseMedication);
        return westernMedication.stream()
                .collect(Collectors.groupingBy(MedicationRecomDetailDTO::getSerialNumber));
    }

    /**
     * 数据补偿接口
     *
     * @param batchSize
     * @param startTime
     * @param endTime
     */
    @Override
    public void dealCompensationData(int batchSize, Date startTime, Date endTime) {
        LambdaQueryWrapper<PrescriptionEffectiveness> wrapper = new LambdaQueryWrapper<>();
        wrapper.between(PrescriptionEffectiveness::getCreatedAt, startTime, endTime)
                .eq(PrescriptionEffectiveness::getDeleteFlag, DelFlagEnum.UN_DELETED.getCode());
        // 获取总记录数
        int totalCount = prescriptionEffectivenessService.count(wrapper);
        // 计算总页数
        int totalPages = (int) Math.ceil((double) totalCount / batchSize);
        for (int pageNum = 1; pageNum <= totalPages; pageNum++) {

            int offset = (pageNum - 1) * batchSize;

            List<PrescriptionEffectiveness> dataList = prescriptionEffectivenessMapper.selectByCreateTimeRangePage(startTime, endTime, offset, batchSize);

            log.info("正在处理第{}页数据, 一共{}页, 总数:{}, 当前页数量:{}", pageNum, totalPages, totalCount, dataList.size());

            //数据补偿
            processCompensationData(dataList);
        }
    }

    private void processCompensationData(List<PrescriptionEffectiveness> dataList) {
        if (CollUtil.isEmpty(dataList)) {
            log.info("processCompensationData dataList is empty!");
            return;
        }
        //数据检查

        Map<String, PrescriptionEffectiveness> serialNumbersMap = dataList.stream()
                .collect(Collectors.toMap(PrescriptionEffectiveness::getSerialNumber, e -> e, (v1, v2) -> v1));

        LambdaQueryWrapper<PrescriptionEffectivenessExtra> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(PrescriptionEffectivenessExtra::getSerialNumber, serialNumbersMap.keySet())
                .eq(PrescriptionEffectivenessExtra::getDeleteFlag, DelFlagEnum.UN_DELETED.getCode());
        List<PrescriptionEffectivenessExtra> extraList = this.list(wrapper);
        Map<String, List<PrescriptionEffectivenessExtra>> extraSerialNumberMap = extraList.stream()
                .collect(Collectors.groupingBy(PrescriptionEffectivenessExtra::getSerialNumber));

        //找出serialNumbersMap存在但是extraSerialNumberMap不存在的key返回list
        List<String> extraSerialNumberList = serialNumbersMap.keySet().stream()
                .filter(s -> !extraSerialNumberMap.containsKey(s))
                .collect(Collectors.toList());

        if (CollUtil.isEmpty(extraSerialNumberList)) {
            log.info("processCompensationData 数据一致 无需补偿~");
            return;
        }

        log.info("processCompensationData 数据不一致 开始补偿~ extraSerialNumberList:{}", JSONObject.toJSONString(extraSerialNumberList));

        extraSerialNumberList.forEach(s -> {
            saveOrUpdateEffectivenessExtra(s, PresCureStatusEnum.CURE_VALID.getCode(), 0L, AccountTypeEnum.SYSTEM.getValue());
        });

        log.info("processCompensationData 数据补偿完成!");

    }
}
