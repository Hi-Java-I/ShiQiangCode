package com.naiterui.ehp.bs.recommend.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.dto.RequireMedicationCycleDTO;
import com.drstrong.health.common.dto.medicationcycle.MedicationCycleInfoDTO;
import com.drstrong.health.common.dto.medicationcycle.MedicationCycleQueryDTO;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.enums.PrescriptionBusinessTypeEnum;
import com.drstrong.health.common.enums.PrescriptionTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.request.QueryPatientBacklogReq;
import com.drstrong.health.common.mq.ValidCaseRecordGenerate;
import com.drstrong.health.common.request.prescription.MedicationCyclePlanOfflineReq;
import com.drstrong.health.common.request.prescription.MedicationCyclePlanOnlineReq;
import com.drstrong.health.common.response.doctorassistant.PatientBacklogVO;
import com.drstrong.health.common.vo.activityGroup.ValidCaseSkuConfig;
import com.drstrong.health.order.model.entity.OmsOrderSkuIncentivePolicyDO;
import com.google.common.collect.Lists;
import com.drstrong.health.common.request.prescription.MedicationCyclePlanReq;
import com.drstrong.health.product.model.dto.medicine.ProductDetailInfoDTO;
import com.drstrong.health.product.remote.model.request.sku.QueryAgencySkuRequest;
import com.naiterui.ehp.bs.recommend.bean.*;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionEntity;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceMedicationPolicy;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.config.MqTopicConfig;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRecomDetailDao;
import com.naiterui.ehp.bs.recommend.dto.InitValidCaseRecordDTO;
import com.naiterui.ehp.bs.recommend.dto.MedicationCyclePlanDTO;
import com.naiterui.ehp.bs.recommend.dto.PresOfflineSubmitDTO;
import com.naiterui.ehp.bs.recommend.dto.XuFangRemindBacklogDTO;
import com.naiterui.ehp.bs.recommend.handler.CommonSurveyHandler;
import com.naiterui.ehp.bs.recommend.handler.PatientBacklogHandler;
import com.naiterui.ehp.bs.recommend.handler.MqMessageHandler;
import com.naiterui.ehp.bs.recommend.mall.MallServicePlus;
import com.naiterui.ehp.bs.recommend.mapper.MedicationCyclePlanMapper;
import com.naiterui.ehp.bs.recommend.remote.plus.OrderRemotePlus;
import com.naiterui.ehp.bs.recommend.remote.plus.PatientFacadePlus;
import com.naiterui.ehp.bs.recommend.service.*;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceMedicationPolicyService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceRelationService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionService;
import com.naiterui.ehp.bs.recommend.util.RecomBizUtil;
import com.naiterui.ehp.bs.recommend.util.RedisUtils;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Usage;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import java.util.List;
import java.util.Objects;

/**
 * 药品用药周期计划 Service 实现类
 */
@Slf4j
@Service
public class IMedicationCyclePlanServiceImpl extends ServiceImpl<MedicationCyclePlanMapper, MedicationCyclePlan> implements IMedicationCyclePlanService {

    /**
     * 默认时间：2000-01-01 00:00:00
     */
    public static final Date DEFAULT_DATETIME = createDefaultDate();

    public static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static Date createDefaultDate() {
        Calendar calendar = Calendar.getInstance();
        calendar.clear(); // 清除所有字段，避免时区等影响
        calendar.set(2000, Calendar.JANUARY, 1, 0, 0, 0);
        return calendar.getTime();
    }

    @Resource
    private IDrMedicationRecomService drMedicationRecomService;

    @Resource
    private IMedicationRecomDetailDao medicationRecomDetailDao;

    @Resource
    private IPrescriptionInstanceRelationService instanceRelationService;

    @Resource
    private MallServicePlus mallServicePlus;

    @Resource
    private CommonSurveyHandler commonSurveyHandler;

    @Resource
    private IPrescriptionService prescriptionService;

    @Resource
    private IDrMedicationRecomOfflineService medicationRecomOfflineService;

    @Resource
    private IDoctorPatientValidCaseRecordService doctorPatientValidCaseRecordService;

    @Resource
    private IPrescriptionInstanceMedicationPolicyService medicationPolicyService;

    @Resource
    private OrderRemotePlus orderRemotePlus;

    @Resource
    private MedicationCyclePlanMapper medicationCyclePlanMapper;

    @Resource
    private PatientFacadePlus patientFacadePlus;

    @Resource
    private PatientBacklogHandler patientBacklogHandler;

    @Resource
    private IMedicationRequireService medicationRequireService;

    @Autowired
    private MqMessageHandler mqMessageHandler;

    @Resource
    private MqTopicConfig mqTopicConfig;

    @Value("${recommend.valid.record.generate:60}")
    private Integer validRecordGenerateDelaySeconds;

    @Override
    public void handleOfflineMedicationCyclePlanPrescriptionAndSign(DrMedicationRecomOffline offline, PresOfflineSubmitDTO presOfflineSubmitDTO) {
        // 处理线下处方用药周期计划-开方
        List<MedicationCyclePlan> medicationCyclePlans = handleOfflineMedicationCyclePlanPrescription(offline, presOfflineSubmitDTO);

        // 处理签收
        handleOfflineMedicationCyclePlanSign(medicationCyclePlans);
    }

    @Override
    public List<MedicationCyclePlan> getMedicationCycleByConditon(List<Long> ucPatientId, List<Long> ucDoctorId, List<String> skuCodes, List<String> skuNames, Integer medicationCycleStatus, Integer prescriptionOnline, Date startDate, Date endDate) {
        if (Objects.isNull(ucPatientId) && Objects.isNull(ucDoctorId)) {
            return Lists.newArrayList();
        }
        log.info("查询用药周期逻辑ucPatientId:{} ucDoctorId:{} skuCodes:{} skuNames：{} medicationCycleStatus:{} prescriptionOnline:{} startDate：{} endDate：{}", ucPatientId, ucDoctorId, skuCodes, skuNames, medicationCycleStatus, prescriptionOnline, startDate, endDate);
        LambdaQueryWrapper<MedicationCyclePlan> queryWrapper = Wrappers.<MedicationCyclePlan>lambdaQuery()
                .in(CollectionUtil.isNotEmpty(skuCodes), MedicationCyclePlan::getSkuCode, skuCodes)
                .in(CollectionUtil.isNotEmpty(skuNames), MedicationCyclePlan::getSkuName, skuNames)
                .in(MedicationCyclePlan::getUcPatientId, ucPatientId)
                .in(MedicationCyclePlan::getUcDoctorId, ucDoctorId)
                .eq(Objects.nonNull(medicationCycleStatus), MedicationCyclePlan::getMedicationCycleStatus, medicationCycleStatus)
                .eq(Objects.nonNull(prescriptionOnline), MedicationCyclePlan::getPrescriptionOnline, prescriptionOnline)
                .between(Objects.nonNull(startDate) && Objects.nonNull(endDate), MedicationCyclePlan::getMedicationStartTime, startDate, endDate)
                .eq(MedicationCyclePlan::getDelFlag, DelFlagEnum.NO.getValue());
        return this.list(queryWrapper);
    }

    @Override
    public void handleOnlineMedicationCyclePlanPrescription(MedicationRecom recom) {
        log.info("handleMedicationCyclePlan online 开始处理线上处方周期计划-开方阶段 recomId={}", recom == null ? null : recom.getId());
        if (recom == null || recom.getId() == null) {
            log.error("handleMedicationCyclePlan online 线上处方周期计划-开方阶段 处理失败，recomId={}", recom == null ? null : recom.getId());
            return;
        }

        // 防重复提交
        String key = RedisKeyGenerator.genMedicationCyclePlanOnline(recom.getId());
        boolean existsKey = RedisUtils.existsKey(key);
        if (existsKey) {
            log.info("handleMedicationCyclePlan online 线上处方周期计划-开方阶段 处理失败，正在处理中，无需重复提交处理，recomId={}", recom.getId());
            return;
        }
        RedisUtils.set(key, "1");
        RedisUtils.opsExpire(key, 10);

        // 查询判断是否是协定方
        PrescriptionInstanceRelation instanceRelation = instanceRelationService.queryByInstanceSn(recom.getSerialNumber());
        if (instanceRelation == null) {
            log.error("handleMedicationCyclePlan online 线上处方周期计划-开方阶段 处理失败，未查询到处方实例关系表数据，recomId={}", recom.getId());
            return;
        }

        boolean isProtocolPrescription = PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue().equals(instanceRelation.getInstanceBusinessType());
        List<MedicationRecomDetail> details = new ArrayList<>();
        if (!isProtocolPrescription) {
            if (ObjectUtil.equals(instanceRelation.getInstanceType(), PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue())) {
                //中药不处理
                log.error("handleMedicationCyclePlan online 线上处方周期计划-开方阶段中药不处理，recomId={}", recom.getId());
                return;
            }
            // 不是协定方则是西药  需要查询全部处方药品详情
            details = medicationRecomDetailDao.getDetailsByRecomId(recom.getId());
            if (CollectionUtils.isEmpty(details)) {
                log.error("handleMedicationCyclePlan online 线上处方周期计划-开方阶段 处理失败，未查询到处方药品详情，recomId={}", recom.getId());
                return;
            }
        }

        // 开始构建数据 保存药品用药周期计划表
        List<MedicationCyclePlan> medicationCyclePlans = buildOnlineMedicationCyclePlans(recom, details, instanceRelation);
        if (CollectionUtils.isNotEmpty(medicationCyclePlans)) {
            // 最后再校验是否有重复数据
            List<String> serialNumbers = medicationCyclePlans.stream().map(MedicationCyclePlan::getSerialNumber).distinct().collect(Collectors.toList());
            if (this.countMedicationCyclePlanBySerialNumber(serialNumbers) > 0) {
                log.info("handleMedicationCyclePlan online 线上处方周期计划-开方阶段 处理失败，校验重复保存 已存在药品用药周期计划数据 serialNumbers={}", serialNumbers);
                return;
            }

            this.saveBatch(medicationCyclePlans);
            log.info("handleMedicationCyclePlan online 线上处方周期计划-开方阶段 处理成功，recomId={}", recom.getId());
        }
    }

    @Override
    public List<MedicationCyclePlan> handleOfflineMedicationCyclePlanPrescription(DrMedicationRecomOffline offline, PresOfflineSubmitDTO presOfflineSubmitDTO) {
        log.info("handleMedicationCyclePlan offline 开始处理线下处方周期计划-开方阶段 offlineSerialNum={}", offline == null ? null : offline.getSerialNumber());
        if (offline == null || StrUtil.isEmpty(offline.getSerialNumber())) {
            log.error("handleMedicationCyclePlan offline 线下处方周期计划-开方阶段 处理失败，offlineSerialNum={}", offline == null ? null : offline.getSerialNumber());
            return new ArrayList<>();
        }
        // 开始构建数据 保存药品用药周期计划表
        List<MedicationCyclePlan> medicationCyclePlans = buildOfflineMedicationCyclePlans(offline, presOfflineSubmitDTO);
        if (CollectionUtils.isNotEmpty(medicationCyclePlans)) {
            this.saveBatch(medicationCyclePlans);
            log.info("handleMedicationCyclePlan offline 线下处方周期计划-开方阶段 处理成功，offlineSerialNum={}", offline.getSerialNumber());
        }
        return medicationCyclePlans;
    }


    @Override
    @Transactional
    public void handleOnlineMedicationCyclePlanSign(List<MedicationCyclePlanReq> medicationCyclePlanReqs) {
        log.info("handleMedicationCyclePlan online 开始处理线上处方周期计划-签收阶段 param:{}", medicationCyclePlanReqs);

        // 处理线上药品签收逻辑  更新签收时间、用药开始/结束/最终时间、是否生效状态字段
        handleOnlineSignUpdateBatch(medicationCyclePlanReqs);

        // 处理签收后的逻辑
        try {
            commonSurveyHandler.handlePreSendAfterSignOnline(medicationCyclePlanReqs);
        } catch (Exception e) {
            log.error("onlineSignMedicationCyclePlan handlePreSendAfterSignOnline 线上药品签收后处理预发送失败", e);
        }
    }

    @Override
    public void handleOfflineMedicationCyclePlanSign(List<MedicationCyclePlan> medicationCyclePlans) {
        log.info("handleMedicationCyclePlan offline 开始处理线下处方周期计划-签收阶段 medicationCyclePlans={}", medicationCyclePlans);
        if (CollectionUtils.isEmpty(medicationCyclePlans)) {
            return;
        }

        // 重新查询最新的数据（前面可能更新了数据 未必是通过实体类更新的方式）
        List<Long> medicationCyclePlanIds = medicationCyclePlans.stream().map(MedicationCyclePlan::getId).collect(Collectors.toList());
        List<MedicationCyclePlan> latestMedicationCyclePlans = this.listByIds(medicationCyclePlanIds);
        if (CollectionUtils.isEmpty(latestMedicationCyclePlans)) {
            log.error("handleOfflineMedicationCyclePlanSign 线下处方周期计划-签收阶段 处理失败，未查询到处方药品周期计划，medicationCyclePlanIds={}", medicationCyclePlanIds);
            return;
        }

        // 处理更新 更新签收时间、用药开始/结束/最终时间、是否生效状态字段
        handleOfflineSignUpdate(latestMedicationCyclePlans);
    }

    @Override
    @Transactional
    public void handleOnlineMedicationCyclePlanPostSale(List<MedicationCyclePlanReq> medicationCyclePlanReqs) {
        log.info("handleMedicationCyclePlan online 开始处理线上处方周期计划-售后阶段 param:{}", medicationCyclePlanReqs);

        // 根据recommendId分组处理
        Map<Long, List<MedicationCyclePlanReq>> recommendIdMap = medicationCyclePlanReqs.stream().collect(Collectors.groupingBy(MedicationCyclePlanReq::getRecommendId));

        List<Long> recommendIds = new ArrayList<>(recommendIdMap.keySet());
        List<MedicationRecom> medicationRecoms = drMedicationRecomService.getMedicationRecomInfos(recommendIds);
        if (CollectionUtils.isEmpty(medicationRecoms)) {
            log.error("handleMedicationCyclePlan online 线上处方周期计划-售后阶段 处理失败，未查询到处方信息，recommendIds={}", recommendIds);
            return;
        }
        if (medicationRecoms.size() != recommendIds.size()) {
            recommendIds.removeAll(medicationRecoms.stream().map(MedicationRecom::getId).collect(Collectors.toList()));
            log.error("handleMedicationCyclePlan online 线上处方周期计划-售后阶段 处理失败，存在未查询到的处方，recommendIds={}", recommendIds);
            return;
        }

        Map<String, MedicationRecom> recommendMap = medicationRecoms.stream().collect(Collectors.toMap(MedicationRecom::getSerialNumber, v -> v, (v1, v2) -> v1));
        List<String> serialNumbers = medicationRecoms.stream().map(MedicationRecom::getSerialNumber).distinct().collect(Collectors.toList());

        // 查询处方实例关联表
        List<PrescriptionInstanceRelation> instanceRelations = instanceRelationService.queryByInstanceSns(serialNumbers);
        Map<String, PrescriptionInstanceRelation> instanceRelationMap = instanceRelations.stream().collect(Collectors.toMap(PrescriptionInstanceRelation::getInstanceSn, v -> v, (v1, v2) -> v1));

        // 按serialNumber分组处理
        for (String serialNumber : recommendMap.keySet()) {
            MedicationRecom medicationRecom = recommendMap.get(serialNumber);
            List<MedicationCyclePlanReq> reqs = recommendIdMap.get(medicationRecom.getId());
            //  赋值skuCode 及协定方编号 后续处理签收更新需要用到
            reqs.forEach(req -> {
                req.setUcDoctorId(medicationRecom.getUcDoctorId());
                req.setUcPatientId(medicationRecom.getUcPatientId());
                if (req.getAgreementPrescriptionType().equals(YesNoEnum.YES.getValue())) {
                    // 如果是协定方  则 赋值 skuCode 及协定方编号
                    PrescriptionInstanceRelation instanceRelation = instanceRelationMap.get(serialNumber);
                    req.setPrescriptionSn(instanceRelation.getPrescriptionSn());
                    req.setSkuCode(instanceRelation.getPrescriptionSn());
                }
            });
            handleOnlinePostSaleUpdate(reqs, medicationRecom);
        }

    }

    @Override
    public void handleOfflineMedicationCyclePlanPostSale(DrMedicationRecomOffline offline) {
        log.info("handleMedicationCyclePlan offline 开始处理线下处方周期计划-售后阶段 offlineSerialNum={}", offline == null ? null : offline.getSerialNumber());
        // 无线下用药计划退款
    }

    @Override
    public List<MedicationCycleInfoDTO> queryMedicationCycleByConditonList(MedicationCycleQueryDTO medicationCycleQueryDTO) {
        if (Objects.isNull(medicationCycleQueryDTO.getUcPatientId()) && Objects.isNull(medicationCycleQueryDTO.getUcDoctorId())) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<MedicationCyclePlan> queryWrapper = Wrappers.<MedicationCyclePlan>lambdaQuery()
                .in(CollectionUtil.isNotEmpty(medicationCycleQueryDTO.getSkuCodes()), MedicationCyclePlan::getSkuCode, medicationCycleQueryDTO.getSkuCodes())
                .in(CollectionUtil.isNotEmpty(medicationCycleQueryDTO.getSkuNames()), MedicationCyclePlan::getSkuName, medicationCycleQueryDTO.getSkuNames())
                .in(MedicationCyclePlan::getUcPatientId, medicationCycleQueryDTO.getUcPatientId())
                .in(MedicationCyclePlan::getUcDoctorId, medicationCycleQueryDTO.getUcDoctorId())
                .eq(Objects.nonNull(medicationCycleQueryDTO.getMedicationCycleStatus()), MedicationCyclePlan::getMedicationCycleStatus, medicationCycleQueryDTO.getMedicationCycleStatus())
                .eq(Objects.nonNull(medicationCycleQueryDTO.getPrescriptionOnline()), MedicationCyclePlan::getPrescriptionOnline, medicationCycleQueryDTO.getPrescriptionOnline())
                .between(Objects.nonNull(medicationCycleQueryDTO.getJoinTime()) && Objects.nonNull(medicationCycleQueryDTO.getProjectEndTime()), MedicationCyclePlan::getCreatedAt, medicationCycleQueryDTO.getJoinTime(), medicationCycleQueryDTO.getProjectEndTime())
                .eq(MedicationCyclePlan::getDelFlag, DelFlagEnum.NO.getValue());
        return BeanUtil.copyToList(this.list(queryWrapper), MedicationCycleInfoDTO.class);
    }

    @Override
    public int countMedicationCyclePlanBySerialNumber(List<String> serialNumbers) {
        return this.count(Wrappers.<MedicationCyclePlan>lambdaQuery().in(MedicationCyclePlan::getSerialNumber, serialNumbers));
    }

    @Override
    public String initMedicationCycleDataAndValidCaseRecord(InitValidCaseRecordDTO dto) {
        String result = "";
        // 获取配置的药品skuCode
        List<ValidCaseSkuConfig> configList = doctorPatientValidCaseRecordService.parseMindBodyValidCaseConfig();
        List<String> configSkuCodeList = configList.stream().map(ValidCaseSkuConfig::getSkuCode).distinct().collect(Collectors.toList());
        if (CollectionUtils.isEmpty(configSkuCodeList)) {
            result = "initMedicationCycleDataAndValidCaseRecord 未获取到配置skuCode 直接结束";
            log.info(result);
            return result;
        }

        // 查询包含这些药品所有用药周期数据
        List<MedicationCyclePlan> medicationCyclePlans = this.list(Wrappers.<MedicationCyclePlan>lambdaQuery()
                .in(MedicationCyclePlan::getSkuCode, configSkuCodeList)
                .ge(dto.getMinDate() != null, MedicationCyclePlan::getMedicationStartTime, dto.getMinDate())
                .in(CollectionUtil.isNotEmpty(dto.getSerialNumbers()), MedicationCyclePlan::getSerialNumber, dto.getSerialNumbers())
                .in(CollectionUtil.isNotEmpty(dto.getUcDoctorIds()), MedicationCyclePlan::getUcDoctorId, dto.getUcDoctorIds())
                .in(CollectionUtil.isNotEmpty(dto.getUcPatientIds()), MedicationCyclePlan::getUcPatientId, dto.getUcPatientIds())
                .eq(MedicationCyclePlan::getPrescriptionOnline, MedicationCyclePlan.ONLINE));
        log.info("initMedicationCycleDataAndValidCaseRecord 查询包含这些药品所有用药周期数据 medicationCyclePlans.size={}", medicationCyclePlans.size());

        if (CollectionUtils.isEmpty(medicationCyclePlans)) {
            result = "initMedicationCycleData 未查询到配置skuCode的用药周期 直接结束";
            log.info(result);
            return result;
        }

        if (dto.getHandleRepairMedicationCycleFlag() > 0) {
            // 查询处方实例关联表
            List<String> serialNumbers = medicationCyclePlans.stream().map(MedicationCyclePlan::getSerialNumber).distinct().collect(Collectors.toList());
            List<PrescriptionInstanceRelation> instanceRelations = instanceRelationService.queryByInstanceSns(serialNumbers);
            Map<String, PrescriptionInstanceRelation> instanceRelationMap = instanceRelations.stream().collect(Collectors.toMap(PrescriptionInstanceRelation::getInstanceSn, instance -> instance));

            // 查询订单政策信息
            List<OmsOrderSkuIncentivePolicyDO> orderPolicies = orderRemotePlus.listPolicyByInstanceSns(new HashSet<>(serialNumbers));
            Map<String, List<OmsOrderSkuIncentivePolicyDO>> orderPolicyMap = orderPolicies.stream().collect(Collectors.groupingBy(OmsOrderSkuIncentivePolicyDO::getOrderSn));

            // 查询处方政策信息
            List<PrescriptionInstanceMedicationPolicy> medicationPolicies = medicationPolicyService.list(Wrappers.<PrescriptionInstanceMedicationPolicy>lambdaQuery()
                    .in(PrescriptionInstanceMedicationPolicy::getInstanceSn, serialNumbers).eq(PrescriptionInstanceMedicationPolicy::getDelFlag, DelFlagEnum.NO.getValue()));
            Map<String, List<PrescriptionInstanceMedicationPolicy>> recomPolicyMap = medicationPolicies.stream().collect(Collectors.groupingBy(PrescriptionInstanceMedicationPolicy::getInstanceSn));

            // 组装更新信息
            fillMedicationCycleInfos(medicationCyclePlans, instanceRelationMap, configList, recomPolicyMap, orderPolicyMap);
            List<MedicationCyclePlan> updateMedicationCyclePlans = medicationCyclePlans.stream().filter(medicationCyclePlan -> StrUtil.isNotEmpty(medicationCyclePlan.getRemark())).collect(Collectors.toList());

            // 更新基础数据
            if (CollectionUtil.isNotEmpty(updateMedicationCyclePlans)) {
                if (dto.getUpdateFlag() > 0) {
                    this.updateBatchById(updateMedicationCyclePlans);
                }
            }
            result = "initMedicationCycleData 批量更新基础数据数量: " + updateMedicationCyclePlans.size() + ", updateFlag = " + dto.getUpdateFlag();
        }
        log.info(result);

        // 处理有效病例
        if (dto.getHandleValidCaseRecordFlag() > 0) {
            String validCaseResult = doctorPatientValidCaseRecordService.initValidCaseRecord(configList, medicationCyclePlans, dto.getUpdateFlag());
            result = result + ", validCaseResult: " + validCaseResult;

        }
        return result;
    }

    @Override
    public void delayHandleValidCaseRecord(MedicationCyclePlanDTO request) {

        if (request == null || !request.isSuccess() || CollectionUtil.isEmpty(request.getSkuCodeList())) {
            log.info("handleValidCaseRecord 处理有效病例判定不生成 request={} 无有效更新数据, 不处理", request);
            return;
        }

        ValidCaseRecordGenerate validCaseRecordGenerate = BeanUtil.copyProperties(request, ValidCaseRecordGenerate.class);
        mqMessageHandler.sendSelfDefineDelayMsg(mqTopicConfig.getValidRecordGenerateTopic(), null, validRecordGenerateDelaySeconds, validCaseRecordGenerate);
    }

    private void fillMedicationCycleInfos(List<MedicationCyclePlan> medicationCyclePlans, Map<String, PrescriptionInstanceRelation> instanceRelationMap, List<ValidCaseSkuConfig> configList, Map<String, List<PrescriptionInstanceMedicationPolicy>> recomPolicyMap, Map<String, List<OmsOrderSkuIncentivePolicyDO>> orderPolicyMap) {
        for (MedicationCyclePlan medicationCyclePlan : medicationCyclePlans) {
            // 补充更新 valid_case_cycle_status 字段
            if (medicationCyclePlan.getValidCaseCycleStatus() <= 0) {
                PrescriptionInstanceRelation instanceRelation = instanceRelationMap.get(medicationCyclePlan.getSerialNumber());
                if (instanceRelation != null) {
                    medicationCyclePlan.setValidCaseCycleStatus(instanceRelation.getBuyState() == 0 ? 0 : 1);
                    medicationCyclePlan.setRemark("已初始化");
                }
            }
            // 补充基本药品信息
            if (medicationCyclePlan.getSingleCycleDays().compareTo(BigDecimal.ZERO) <= 0) {
                ValidCaseSkuConfig config = getMindBodyValidCaseConfigBySkuCode(configList, medicationCyclePlan.getSkuCode());
                medicationCyclePlan.setSingleCycleDays(config.getDefaultCycleDays());
                medicationCyclePlan.setRemark("已初始化");
            }
            // 补充药品数量
            if (medicationCyclePlan.getSkuNum().compareTo(BigDecimal.ZERO) <= 0) {
                List<PrescriptionInstanceMedicationPolicy> policies = recomPolicyMap.get(medicationCyclePlan.getSerialNumber());
                List<PrescriptionInstanceMedicationPolicy> policy = policies.stream().filter(item -> item.getSkuCode().equals(medicationCyclePlan.getSkuCode())).collect(Collectors.toList());
                if (CollectionUtil.isNotEmpty(policy)) {
                    medicationCyclePlan.setSkuNum(new BigDecimal(policy.get(0).getSkuNum()));
                    medicationCyclePlan.setRemark("已初始化");
                }
            }
            // 补充售后信息
            if (medicationCyclePlan.getReturnPrice().compareTo(BigDecimal.ZERO) <= 0) {
                List<OmsOrderSkuIncentivePolicyDO> policyDOS = orderPolicyMap.get(medicationCyclePlan.getSerialNumber());
                if (CollectionUtil.isNotEmpty(policyDOS)) {
                    List<OmsOrderSkuIncentivePolicyDO> policyDO = policyDOS.stream().filter(item -> item.getSkuCode().equals(item.getSkuCode())).collect(Collectors.toList());
                    if (CollectionUtil.isNotEmpty(policyDO)) {
                        OmsOrderSkuIncentivePolicyDO req = policyDO.get(0);
                        medicationCyclePlan.setRemark("已初始化");
                        medicationCyclePlan.setPayAmount(new BigDecimal(req.getPayAmount()));
                        medicationCyclePlan.setReturnPrice(new BigDecimal(req.getReturnPrice()));
                        if (req.getReturnPrice() > 0 && req.getPayAmount() > 0) {
                            medicationCyclePlan.setRefundRate(medicationCyclePlan.getPayAmount().divide(medicationCyclePlan.getReturnPrice(), 2, RoundingMode.HALF_UP));
                        }
                    }
                }
            }
        }
    }

    @Override
    public void handlePreSendAfterInGroupOffline(MedicationCyclePlanOfflineReq req) {
        log.info("handlePreSendAfterInGroupOffline handleMedicationCyclePlan offline 开始处理线下处方入组成功后预生成0 2 4阶段推送量表 req:{}", req);
        // 先查询线下处方
        DrMedicationRecomOffline offline = handleFindDrMedicationRecomOffline(req);
        if (offline == null) {
            log.error("handleMedicationCyclePlan handleFindOfflineMedicationCyclePlan 线下处方不存在:{}", JSONObject.toJSONString(req));
            return;
        }

        // 处理签收后的逻辑
        try {
            log.info("handleMedicationCyclePlan offline 处理签收后的逻辑 0 2 4 阶段推送量表 ucDoctorId={}, ucPatientId={}", offline.getUcDoctorId(), offline.getUcPatientId());
            commonSurveyHandler.handlePreSendAfterSignOffline(offline.getUcDoctorId(), offline.getUcPatientId());
        } catch (Exception e) {
            log.error("onlineSignMedicationCyclePlan handlePreSendAfterSignOnline 线上药品签收后处理预发送失败", e);
        }
    }

    public void handleOnlineSignUpdateBatch(List<MedicationCyclePlanReq> medicationCyclePlanReqs) {
        // 根据recommendId分组处理
        Map<Long, List<MedicationCyclePlanReq>> recommendIdMap = medicationCyclePlanReqs.stream().collect(Collectors.groupingBy(MedicationCyclePlanReq::getRecommendId));

        List<Long> recommendIds = new ArrayList<>(recommendIdMap.keySet());
        List<MedicationRecom> medicationRecoms = drMedicationRecomService.getMedicationRecomInfos(recommendIds);
        if (CollectionUtils.isEmpty(medicationRecoms)) {
            log.error("handleMedicationCyclePlan online 线上处方周期计划-开方阶段 处理失败，未查询到处方信息，recommendIds={}", recommendIds);
            return;
        }
        if (medicationRecoms.size() != recommendIds.size()) {
            recommendIds.removeAll(medicationRecoms.stream().map(MedicationRecom::getId).collect(Collectors.toList()));
            log.error("handleMedicationCyclePlan online 线上处方周期计划-开方阶段 处理失败，存在未查询到的处方，recommendIds={}", recommendIds);
            return;
        }

        Map<String, MedicationRecom> recommendMap = medicationRecoms.stream().collect(Collectors.toMap(MedicationRecom::getSerialNumber, v -> v, (v1, v2) -> v1));
        List<String> serialNumbers = medicationRecoms.stream().map(MedicationRecom::getSerialNumber).distinct().collect(Collectors.toList());

        // 查询处方实例关联表
        List<PrescriptionInstanceRelation> instanceRelations = instanceRelationService.queryByInstanceSns(serialNumbers);
        Map<String, PrescriptionInstanceRelation> instanceRelationMap = instanceRelations.stream().collect(Collectors.toMap(PrescriptionInstanceRelation::getInstanceSn, v -> v, (v1, v2) -> v1));

        // 按serialNumber分组处理
        for (String serialNumber : recommendMap.keySet()) {
            MedicationRecom medicationRecom = recommendMap.get(serialNumber);
            List<MedicationCyclePlanReq> reqs = recommendIdMap.get(medicationRecom.getId());
            // 1. 赋值skuCode 及协定方编号 后续处理签收更新需要用到    2. 赋值 医患信息 后续处理签收后的发送需要用到
            reqs.forEach(req -> {
                req.setUcDoctorId(medicationRecom.getUcDoctorId());
                req.setUcPatientId(medicationRecom.getUcPatientId());
                if (req.getAgreementPrescriptionType().equals(YesNoEnum.YES.getValue())) {
                    // 如果是协定方  则 赋值 skuCode 及协定方编号
                    PrescriptionInstanceRelation instanceRelation = instanceRelationMap.get(serialNumber);
                    req.setPrescriptionSn(instanceRelation.getPrescriptionSn());
                    req.setSkuCode(instanceRelation.getPrescriptionSn());
                }
            });
            handleOnlineSignUpdate(reqs, medicationRecom);
        }
    }

    private void handleOnlineSignUpdate(List<MedicationCyclePlanReq> reqs, MedicationRecom medicationRecom) {
        if (CollectionUtils.isEmpty(reqs) || medicationRecom == null) {
            return;
        }

        // 先查询出涉及到的用药周期数据
        List<String> skuCodeList = reqs.stream().map(MedicationCyclePlanReq::getSkuCode).collect(Collectors.toList());
        List<MedicationCyclePlan> cyclePlans = getByRecomAndSkuCodeList(medicationRecom, skuCodeList);
        if (CollectionUtils.isEmpty(cyclePlans)) {
            log.info("handleMedicationCyclePlan online 线上处方周期计划-签收阶段 处理失败，未查询到相关周期数据，recommendId={}", medicationRecom.getId());
            return;
        }

        // 1. 处理重复处理  根据有效状态过滤
        cyclePlans = cyclePlans.stream().filter(cyclePlan -> cyclePlan.getMedicationCycleStatus() != MedicationCyclePlan.STATUS_EFFECTIVE).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(cyclePlans)) {
            List<Long> repeatCyclePlanIds = cyclePlans.stream().map(MedicationCyclePlan::getId).collect(Collectors.toList());
            log.info("handleMedicationCyclePlan online 线上处方周期计划-签收阶段 已处理 不需要重复处理 repeatCyclePlanIds={}", repeatCyclePlanIds);
            return;
        }

        // 更新签收时间、用药开始/结束/最终时间、是否生效状态字段 暂时这样处理  后续优化处理合并逻辑
        Date now = new Date();
        cyclePlans.forEach(medicationCyclePlan -> {
            // 设置签收时间、有效状态和周期
            medicationCyclePlan.setSigningTime(now);
            medicationCyclePlan.setMedicationCycleStatus(MedicationCyclePlan.STATUS_EFFECTIVE);
            medicationCyclePlan.setValidCaseCycleStatus(MedicationCyclePlan.STATUS_EFFECTIVE);
            medicationCyclePlan.setChangedAt(now);
            commonSetMedicationDateInfo(medicationCyclePlan, null, null);
        });
        this.updateBatchById(cyclePlans);

    }


    private List<MedicationCyclePlan> getByRecomAndSkuCodeList(MedicationRecom medicationRecom, List<String> skuCodeList) {
        return this.list(Wrappers.<MedicationCyclePlan>lambdaQuery()
                .eq(MedicationCyclePlan::getSerialNumber, medicationRecom.getSerialNumber())
                .eq(MedicationCyclePlan::getUcDoctorId, medicationRecom.getUcDoctorId())
                .eq(MedicationCyclePlan::getUcPatientId, medicationRecom.getUcPatientId())
                .in(MedicationCyclePlan::getSkuCode, skuCodeList));
    }


    private void commonSetMedicationDateInfo(MedicationCyclePlan medicationCyclePlan, Date signDate, Integer needNextDay) {
        // 默认需要第二天作为开始时间  （合并用药周期时 不需要第二天 传0）
        if (needNextDay == null) {
            needNextDay = MedicationCyclePlan.NEED_NEXT_DAY;
        }
        // 优先取传入的参数  其次取签收时间（设置有的话） 最后取当前时间
        if (signDate == null) {
            signDate = medicationCyclePlan.getSigningTime().after(DEFAULT_DATETIME) ? medicationCyclePlan.getSigningTime() : new Date();
        }

        Date beginDate = signDate;
        if (needNextDay > 0) {
            beginDate = getNextDayStart(signDate);
        }

        // 用药结束时间的计算  结束时间不算售后  最终结束时间算上售后（此处售后一般都是0）
        Date endDate = getFinalCalculatedDateExact(beginDate, medicationCyclePlan.getCycleDays(), new BigDecimal(0));
        Date finalMedicationEndDate = getFinalCalculatedDateExact(beginDate, medicationCyclePlan.getCycleDays(), medicationCyclePlan.getPostsaleCycleDays());

        medicationCyclePlan.setMedicationStartTime(beginDate);
        medicationCyclePlan.setMedicationEndTime(endDate);
        medicationCyclePlan.setFinalMedicationEndDate(finalMedicationEndDate);
    }


    private void handleOnlinePostSaleUpdate(List<MedicationCyclePlanReq> reqs, MedicationRecom medicationRecom) {
        if (CollectionUtils.isEmpty(reqs) || medicationRecom == null) {
            return;
        }

        // 先查询出涉及到的用药周期数据
        List<String> skuCodeList = reqs.stream().map(MedicationCyclePlanReq::getSkuCode).collect(Collectors.toList());
        List<MedicationCyclePlan> cyclePlans = getByRecomAndSkuCodeList(medicationRecom, skuCodeList);

        if (CollectionUtils.isEmpty(cyclePlans)) {
            log.info("handleMedicationCyclePlan online 线上处方周期计划-售后阶段 处理失败，未查询到相关周期数据，recommendId={}", medicationRecom.getId());
            return;
        }

        // 发起售后更新最终用药结束时间、售后单号、售后用药天数 （取消售后暂时不处理）

        // reqs 根据 skuCode 分组成一对一的map
        Map<String, MedicationCyclePlanReq> reqsMap = reqs.stream().collect(Collectors.toMap(MedicationCyclePlanReq::getSkuCode, v -> v, (v1, v2) -> v1));

        Date now = new Date();
        for (MedicationCyclePlan medicationCyclePlan : cyclePlans) {

            MedicationCyclePlanReq req = reqsMap.get(medicationCyclePlan.getSkuCode());
            BigDecimal originNum = req.getOriginNum();
            BigDecimal refundNum = req.getRefundNum();
            BigDecimal cycleDays = medicationCyclePlan.getCycleDays();
            Date beginDate = medicationCyclePlan.getMedicationStartTime();
            // 按 postsaleCycleDays =（refundNum / originNum ） * cycleDays
            BigDecimal postsaleCycleDays = refundNum.divide(originNum, 2, RoundingMode.HALF_UP).multiply(cycleDays);
            Date endDate = getFinalCalculatedDateExact(beginDate, cycleDays, postsaleCycleDays);

            medicationCyclePlan.setFinalMedicationEndDate(endDate);
            medicationCyclePlan.setPostsaleSn(req.getPostSaleSn());
            medicationCyclePlan.setPostsaleCycleDays(postsaleCycleDays);
            medicationCyclePlan.setChangedAt(now);

            // 更新药品售后字段
            if (req.getReturnPrice() != null && req.getReturnPrice().compareTo(BigDecimal.ZERO) > 0
                    && req.getPayAmount() != null && req.getPayAmount().compareTo(BigDecimal.ZERO) > 0) {
                medicationCyclePlan.setReturnPrice(req.getReturnPrice()).setPayAmount(req.getPayAmount())
                        .setRefundRate(req.getPayAmount().divide(req.getReturnPrice(), 2, RoundingMode.HALF_UP));
            }
        }
        this.updateBatchById(cyclePlans);
    }


    private Date getFinalCalculatedDateExact(Date beginDate, BigDecimal cycleDays, BigDecimal postsaleCycleDays) {
        //  cycleDays - postsaleCycleDays 得到距离开始时间的天数，  beginDate + 天数 = 最终用药结束时间
        if (beginDate == null || cycleDays == null || postsaleCycleDays == null) {
            throw new IllegalArgumentException("参数不能为空");
        }

        // 计算总的用药天数 (cycleDays - postsaleCycleDays)
        BigDecimal totalDays = cycleDays.subtract(postsaleCycleDays);

        // 拆分整数部分和小数部分
        int wholeDays = totalDays.intValue(); // 整数天数
        BigDecimal fractionalPart = totalDays.remainder(BigDecimal.ONE); // 小数部分

        // 计算小时和分钟
        int hoursToAdd = fractionalPart.multiply(BigDecimal.valueOf(24)).intValue(); // 小数部分转小时
        int minutesToAdd = fractionalPart.multiply(BigDecimal.valueOf(1440)).remainder(BigDecimal.valueOf(60)).intValue(); // 小数部分转分钟

        // 使用 Calendar 计算最终用药结束时间
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(beginDate);
        calendar.add(Calendar.DAY_OF_MONTH, wholeDays); // 加整数天
        calendar.add(Calendar.HOUR_OF_DAY, hoursToAdd); // 加小时
        calendar.add(Calendar.MINUTE, minutesToAdd); // 加分钟

        return calendar.getTime();
    }

    private DrMedicationRecomOffline handleFindDrMedicationRecomOffline(MedicationCyclePlanOfflineReq req) {
        if (req == null || (StrUtil.isEmpty(req.getSerialNumber()) && StrUtil.isEmpty(req.getPatientDiseaseId()))) {
            log.error("handleMedicationCyclePlan handleFindDrMedicationRecomOffline 参数异常:{}", JSONObject.toJSONString(req));
            return null;
        }

        // 根据 serialNumber 或者 patientDiseaseId 查询出最新的一条数据
        List<DrMedicationRecomOffline> list = medicationRecomOfflineService.list(Wrappers.<DrMedicationRecomOffline>lambdaQuery()
                .eq(StrUtil.isNotEmpty(req.getSerialNumber()), DrMedicationRecomOffline::getSerialNumber, req.getSerialNumber())
                .eq(StrUtil.isNotEmpty(req.getPatientDiseaseId()), DrMedicationRecomOffline::getOfflineCaseId, req.getPatientDiseaseId())
                .last("limit 1")
                .orderByDesc(DrMedicationRecomOffline::getId));

        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        return list.get(0);
    }

    private void handleOfflineSignUpdate(List<MedicationCyclePlan> latestMedicationCyclePlans) {
        if (CollectionUtils.isEmpty(latestMedicationCyclePlans)) {
            return;
        }

        // 更新签收时间 和 状态即可
        Date now = new Date();
        latestMedicationCyclePlans.forEach(medicationCyclePlan -> medicationCyclePlan.setSigningTime(now)
                .setMedicationCycleStatus(MedicationCyclePlan.STATUS_EFFECTIVE).setValidCaseCycleStatus(MedicationCyclePlan.STATUS_EFFECTIVE).setChangedAt(now));
        this.updateBatchById(latestMedicationCyclePlans);
        log.info("handleMedicationCyclePlan offline 线下处方周期计划-签收阶段 处理成功，offlineSerialNum={}", latestMedicationCyclePlans.get(0).getSerialNumber());
    }


    private List<MedicationCyclePlan> buildOfflineMedicationCyclePlans(DrMedicationRecomOffline offline, PresOfflineSubmitDTO presOfflineSubmitDTO) {
        List<MedicationCyclePlan> medicationCyclePlans = new ArrayList<>();
        if (presOfflineSubmitDTO == null || offline == null || CollectionUtil.isEmpty(presOfflineSubmitDTO.getMedicationNames())) {
            log.error("handleMedicationCyclePlan offline 线下处方周期计划-开方阶段处理失败，药品为空");
            return medicationCyclePlans;
        }

        List<String> medicationNames = presOfflineSubmitDTO.getMedicationNames();
        List<Long> skuIdList = presOfflineSubmitDTO.getSkuIdList();
        List<String> skuCodeList = presOfflineSubmitDTO.getSkuCodeList();
        for (int i = 0; i < medicationNames.size(); i++) {
            String medicationName = medicationNames.get(i);
            MedicationCyclePlan medicationCyclePlan = buildDefaultEmptyMedicationCyclePlan();
            medicationCyclePlan.setPatientProfileId(offline.getPatientProfileId());

            medicationCyclePlan.setPrescriptionOnline(MedicationCyclePlan.OFFLINE);
            medicationCyclePlan.setSkuName(medicationName);
            medicationCyclePlan.setUcPatientId(offline.getUcPatientId());
            medicationCyclePlan.setUcDoctorId(offline.getUcDoctorId());
            medicationCyclePlan.setSerialNumber(offline.getSerialNumber());
            medicationCyclePlan.setCreatedBy(offline.getUcDoctorId());
            medicationCyclePlan.setChangedBy(offline.getUcDoctorId());
            medicationCyclePlan.setCreatedAt(offline.getCreatedAt());
            medicationCyclePlan.setChangedAt(offline.getChangedAt());
            medicationCyclePlan.setCycleDays(BigDecimal.valueOf(presOfflineSubmitDTO.getMedicineCycle()));

            // 此处比较特殊 需要先设置开始结束时间 因为后面可能取不到  后续签收只需要更新签收时间和状态即可
            medicationCyclePlan.setMedicationStartTime(presOfflineSubmitDTO.getBeginTime());
            medicationCyclePlan.setMedicationEndTime(presOfflineSubmitDTO.getEndTime());
            medicationCyclePlan.setFinalMedicationEndDate(presOfflineSubmitDTO.getEndTime());

            if (skuIdList != null && skuIdList.size() > i) {
                medicationCyclePlan.setSkuId(skuIdList.get(i));
            }
            if (skuCodeList != null && skuCodeList.size() > i) {
                medicationCyclePlan.setSkuCode(skuCodeList.get(i));
            }
            medicationCyclePlans.add(medicationCyclePlan);
        }

        log.info("handleMedicationCyclePlan offline 线下处方周期计划-开方阶段数据构建完成 medicationCyclePlans={}", medicationCyclePlans);
        return medicationCyclePlans;
    }

    private List<MedicationCyclePlan> buildOnlineMedicationCyclePlans(MedicationRecom recom, List<MedicationRecomDetail> details, PrescriptionInstanceRelation instanceRelation) {
        List<MedicationCyclePlan> medicationCyclePlans = new ArrayList<>();
        if (recom == null || instanceRelation == null) {
            log.error("handleMedicationCyclePlan online 线上处方周期计划-开方阶段处理失败，处方为空 recom={}, instanceRelation={}", recom, instanceRelation);
            return medicationCyclePlans;
        }
        boolean isProtocolPrescription = PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue().equals(instanceRelation.getInstanceBusinessType());
        if (CollectionUtils.isEmpty(details) && !isProtocolPrescription) {
            log.error("handleMedicationCyclePlan online 线上处方周期计划-开方阶段处理失败，药品为空");
            return medicationCyclePlans;
        }
        // 如果是协定方 需要查询协定方信息
        PrescriptionEntity prescriptionEntity = null;
        if (isProtocolPrescription) {
            prescriptionEntity = prescriptionService.queryByPrescriptionSn(instanceRelation.getPrescriptionSn());
            if (prescriptionEntity == null) {
                log.error("handleMedicationCyclePlan online 线上处方周期计划-开方阶段处理失败，协定方信息为空");
                return medicationCyclePlans;
            }
        }

        if (!isProtocolPrescription) {
            // 处理非协定方类型   先处理skuId转skuCode
            Map<Long, ProductDetailInfoDTO> detailInfoDTOMap = getSkuCodeBySkuIds(details, recom);
            if (CollectionUtil.isEmpty(detailInfoDTOMap)) {
                detailInfoDTOMap = new HashMap<>();
            }

            for (MedicationRecomDetail detail : details) {

                MedicationCyclePlan medicationCyclePlan = buildRecomMedicationCyclePlan(recom);
                medicationCyclePlan.setPrescriptionOnline(MedicationCyclePlan.ONLINE);
                medicationCyclePlan.setSkuId(detail.getSkuId());
                medicationCyclePlan.setSkuCode(detailInfoDTOMap.get(detail.getSkuId()) == null ? null : detailInfoDTOMap.get(detail.getSkuId()).getSkuCode());
                medicationCyclePlan.setSkuName(detail.getName());
                medicationCyclePlan.setUsageDosage(detail.getUsageFullName());
                // 用药周期统一转化为天
                medicationCyclePlan.setCycleDays(BigDecimal.valueOf(RecomBizUtil.getDrugCycle(detail.getDrugCycle(), detail.getDrugCycleUnit())));
                medicationCyclePlans.add(medicationCyclePlan);
            }
        } else {
            // 处理协定方类型

            Usage usage = JSONObject.parseObject(recom.getUsageDosage(), Usage.class);
            if (usage == null) {
                log.error("handleMedicationCyclePlan buildOnlineMedicationCyclePlans 线上处方周期计划-开方阶段处理失败，协定方用法用量Usage为空 未查询到用药周期");
                return medicationCyclePlans;
            }

            MedicationCyclePlan medicationCyclePlan = buildRecomMedicationCyclePlan(recom);
            medicationCyclePlan.setPrescriptionOnline(MedicationCyclePlan.ONLINE);
            medicationCyclePlan.setSkuCode(instanceRelation.getPrescriptionSn());
            medicationCyclePlan.setSkuName(prescriptionEntity.getPrescriptionName());
            medicationCyclePlan.setCycleDays(BigDecimal.valueOf(usage.getCycle()));

            medicationCyclePlans.add(medicationCyclePlan);
        }
        log.info("handleMedicationCyclePlan online 线上处方周期计划-开方阶段数据构建完成 medicationCyclePlans={}", medicationCyclePlans);
        return medicationCyclePlans;
    }

    private MedicationCyclePlan buildDefaultEmptyMedicationCyclePlan() {
        MedicationCyclePlan medicationCyclePlan = new MedicationCyclePlan();
        medicationCyclePlan.setUcPatientId(null);
        medicationCyclePlan.setUcDoctorId(null);
        medicationCyclePlan.setSkuId(null);
        medicationCyclePlan.setSkuCode(null);
        medicationCyclePlan.setSkuName(null);
        medicationCyclePlan.setPrescriptionOnline(null);
        medicationCyclePlan.setSerialNumber(null);
//        medicationCyclePlan.setObservationGroupId(null);
        medicationCyclePlan.setMedicationCycleStatus(MedicationCyclePlan.STATUS_INVALID);
        medicationCyclePlan.setValidCaseCycleStatus(MedicationCyclePlan.STATUS_INVALID);
//        medicationCyclePlan.setJoinGroupMedication(0);
        medicationCyclePlan.setUsageDosage(null);
        medicationCyclePlan.setSigningTime(null);
        medicationCyclePlan.setMedicationStartTime(null);
        medicationCyclePlan.setMedicationEndTime(null);
        medicationCyclePlan.setFinalMedicationEndDate(null);
        medicationCyclePlan.setCycleDays(new BigDecimal(0));
        medicationCyclePlan.setPostsaleCycleDays(new BigDecimal(0));
        medicationCyclePlan.setPostsaleSn(null);
        medicationCyclePlan.setRemark(null);
        medicationCyclePlan.setCreatedBy(null);
        medicationCyclePlan.setChangedBy(null);
        medicationCyclePlan.setCreatedAt(null);
        medicationCyclePlan.setChangedAt(null);
        medicationCyclePlan.setDelFlag(false);

        return medicationCyclePlan;
    }

    private MedicationCyclePlan buildRecomMedicationCyclePlan(MedicationRecom recom) {
        MedicationCyclePlan medicationCyclePlan = buildDefaultEmptyMedicationCyclePlan();
        medicationCyclePlan.setUcPatientId(recom.getUcPatientId());
        medicationCyclePlan.setUcDoctorId(recom.getUcDoctorId());
        medicationCyclePlan.setSerialNumber(recom.getSerialNumber());
        medicationCyclePlan.setCreatedBy(recom.getUcDoctorId());
        medicationCyclePlan.setChangedBy(recom.getUcDoctorId());
        medicationCyclePlan.setCreatedAt(recom.getCreatedAt());
        medicationCyclePlan.setChangedAt(recom.getChangedAt());
        medicationCyclePlan.setPatientProfileId(recom.getPatientProfileId());

        medicationCyclePlan.setPatientProfileId(recom.getPatientProfileId());
        return medicationCyclePlan;
    }

    private Map<Long, ProductDetailInfoDTO> getSkuCodeBySkuIds(List<MedicationRecomDetail> details, MedicationRecom recom) {

        Integer agencyId = recom.getAgencyId();

        List<Long> skuIds = details.stream().map(MedicationRecomDetail::getSkuId).collect(Collectors.toList());

        List<QueryAgencySkuRequest> queryAgencySkuRequestList = skuIds.stream()
                .map(skuId -> QueryAgencySkuRequest.builder().skuId(skuId)
                        .recommendType(PrescriptionTypeEnum.WESTERN_MEDICINE_PRESCRIPTION.getValue())
                        .agencyId(Long.valueOf(agencyId)).build()).collect(Collectors.toList());

        List<ProductDetailInfoDTO> productDetailInfoDTOS = mallServicePlus.queryProductDetailsByAgencySku(queryAgencySkuRequestList);

        // 使用Optional处理潜在的null值
        Map<Long, ProductDetailInfoDTO> detailInfoMap = productDetailInfoDTOS.stream()
                .collect(Collectors.toMap(ProductDetailInfoDTO::getSkuId, Function.identity()));
        log.info("handleMedicationCyclePlan getSkuCodeBySkuIds 处理skuId转skuCode完成:{}", JSONUtil.toJsonStr(detailInfoMap));
        return detailInfoMap;
    }

    /**
     * 获取指定日期的下一天 00:00:00
     *
     * @param date 指定日期
     * @return 下一天的开始时间（00:00:00）
     */
    public static Date getNextDayStart(Date date) {
        if (date == null) {
            date = new Date();
        }

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);

        // 加一天
        calendar.add(Calendar.DAY_OF_MONTH, 1);

        // 设置小时、分钟、秒、毫秒为 0
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        return calendar.getTime();
    }

    public Date addDays(Date date, int n) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DAY_OF_MONTH, n);
        return calendar.getTime();
    }


    private void handleOutGroupCyclePlanUpdate(List<MedicationCyclePlan> outGroupCyclePlans) {
        log.info("handleMedicationCyclePlan online 线上处方周期计划-签收阶段 处理非入组用药周期 outGroupCyclePlans={}", outGroupCyclePlans);
        if (CollectionUtils.isEmpty(outGroupCyclePlans)) {
            return;
        }
        outGroupCyclePlans.forEach(medicationCyclePlan -> {
            // 设置有效状态和周期
            commonSetMedicationDateInfo(medicationCyclePlan, null, null);
            medicationCyclePlan.setMedicationCycleStatus(MedicationCyclePlan.STATUS_EFFECTIVE);
            medicationCyclePlan.setValidCaseCycleStatus(MedicationCyclePlan.STATUS_EFFECTIVE);
        });
    }

    private Date getFinalMedicationEndDateNotExact(Date beginDate, BigDecimal cycleDays, BigDecimal postsaleCycleDays) {
        //  cycleDays - postsaleCycleDays 得到距离开始时间的天数，  beginDate + 天数 = 最终用药结束时间
        if (beginDate == null || cycleDays == null || postsaleCycleDays == null) {
            throw new IllegalArgumentException("参数不能为空");
        }

        // 计算用药天数（cycleDays - postsaleCycleDays）
        BigDecimal totalDays = cycleDays.subtract(postsaleCycleDays);

        // 向下取整，避免小数带来的时间偏移
        int daysToAdd = totalDays.setScale(0, BigDecimal.ROUND_DOWN).intValue();

        // 使用 Calendar 计算最终用药结束时间
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(beginDate);
        calendar.add(Calendar.DAY_OF_MONTH, daysToAdd);

        return calendar.getTime();
    }

    private List<MedicationCyclePlan> handleFindOfflineMedicationCyclePlan(MedicationCyclePlanOfflineReq req) {

        // 先查询线下处方
        DrMedicationRecomOffline offline = handleFindDrMedicationRecomOffline(req);
        if (offline == null) {
            log.error("handleMedicationCyclePlan handleFindOfflineMedicationCyclePlan 线下处方不存在:{}", JSONObject.toJSONString(req));
            return null;
        }

        // 查询线下处方药品周期计划
        return this.list(Wrappers.<MedicationCyclePlan>lambdaQuery().eq(MedicationCyclePlan::getSerialNumber, offline.getSerialNumber()));
    }

    /**
     * 补充完善未判定的入组信息
     *
     * @param cyclePlans
     * @param ucDoctorId
     * @param ucPatientId
     * @param online
     */
//    private void supplementJoinGroupInfo(List<MedicationCyclePlan> cyclePlans, Long ucDoctorId, Long ucPatientId, int online) {
//        if (CollectionUtils.isEmpty(cyclePlans)) {
//            return;
//        }
//
//        // 过滤出 未判定入组的用药周期数据
//        List<MedicationCyclePlan> unHandleJoinGroupInfos = cyclePlans.stream().filter(cyclePlan -> cyclePlan.getJoinGroupMedication() == 0).collect(Collectors.toList());
//        if (CollectionUtils.isEmpty(unHandleJoinGroupInfos)) {
//            log.info("handleMedicationCyclePlan online 线上处方周期计划-签收阶段 全都判定过入组状态");
//            return;
//        }
//
//        // 过滤出 unHandleJoinGroupInfos 的 skuCode
//        List<String> skuCodeList = unHandleJoinGroupInfos.stream().map(MedicationCyclePlan::getSkuCode).collect(Collectors.toList());
//
//        // 补充处理未判定入组的用药周期数据  只要有入组的该药品  则判定为入组
//        List<MedicationCyclePlan> joinGroupSkuCodes = this.list(Wrappers.<MedicationCyclePlan>lambdaQuery()
//                .eq(MedicationCyclePlan::getMedicationCycleStatus, online)
//                .eq(MedicationCyclePlan::getUcPatientId, ucPatientId)
//                .eq(MedicationCyclePlan::getUcDoctorId, ucDoctorId)
//                .eq(MedicationCyclePlan::getJoinGroupMedication, MedicationCyclePlan.JOIN_GROUP_IN)
//                .in(MedicationCyclePlan::getSkuCode, skuCodeList)
//                .orderByDesc(MedicationCyclePlan::getId)
//        );
//
//        // 将joinGroupSkuCodes按skuCode分组 并且取第一个元素
//        Map<String, MedicationCyclePlan> joinGroupSkuCodesMap = joinGroupSkuCodes.stream().collect(Collectors.toMap(MedicationCyclePlan::getSkuCode, Function.identity()));
//
//        for (MedicationCyclePlan cyclePlan : unHandleJoinGroupInfos) {
//
//            // 先设置默认 未入组
//            cyclePlan.setJoinGroupMedication(MedicationCyclePlan.JOIN_GROUP_OUT);
//            cyclePlan.setObservationGroupId(0L);
//
//            // 如果有入组的该药品  则判定为入组 并且赋值该活动id
//            MedicationCyclePlan medicationCyclePlan = joinGroupSkuCodesMap.get(cyclePlan.getSkuCode());
//            if (medicationCyclePlan != null) {
//                cyclePlan.setJoinGroupMedication(MedicationCyclePlan.JOIN_GROUP_IN);
//                cyclePlan.setObservationGroupId(medicationCyclePlan.getObservationGroupId());
//            }
//        }
//    }


//    private void handleInGroupCyclePlanUpdate(List<MedicationCyclePlan> inGroupCyclePlans, Long ucDoctorId, Long ucPatientId, int online) {
//        log.info("handleMedicationCyclePlan online 线上处方周期计划-签收阶段 处理入组用药周期 inGroupCyclePlans={}", inGroupCyclePlans);
//        if (CollectionUtils.isEmpty(inGroupCyclePlans)) {
//            return;
//        }
//        // 查询入组的其他用药周期数据  区分线上线下
//        List<MedicationCyclePlan> selectInGroupCyclePlans = this.list(Wrappers.<MedicationCyclePlan>lambdaQuery()
//                .eq(MedicationCyclePlan::getUcDoctorId, ucDoctorId)
//                .eq(MedicationCyclePlan::getUcPatientId, ucPatientId)
//                .eq(MedicationCyclePlan::getPrescriptionOnline, online)
//                .eq(MedicationCyclePlan::getJoinGroupMedication, MedicationCyclePlan.JOIN_GROUP_IN));
//
//        // 查出的药品不包括本期签收的  因此先合并起来一起处理
//        List<MedicationCyclePlan> allToHandleCyclePlans = new ArrayList<>(inGroupCyclePlans);
//        if (CollectionUtils.isNotEmpty(selectInGroupCyclePlans)) {
//            allToHandleCyclePlans.addAll(selectInGroupCyclePlans);
//        }
//
//        // 所有入组的skuCode去重后 如果数量不相同 说明存在未签收的skuCode  则暂时不处理用药周期及设置有效状态
//        List<MedicationCyclePlan> signedCyclePlans = allToHandleCyclePlans.stream().filter(cyclePlan -> cyclePlan.getSigningTime().after(DEFAULT_DATETIME)).collect(Collectors.toList());
//        Set<String> signedSkuCodeSet = signedCyclePlans.stream().map(MedicationCyclePlan::getSkuCode).collect(Collectors.toSet());
//        Set<String> allSkuCodeSet = allToHandleCyclePlans.stream().map(MedicationCyclePlan::getSkuCode).collect(Collectors.toSet());
//        Set<String> currentSignSkuCodeList = inGroupCyclePlans.stream().map(MedicationCyclePlan::getSkuCode).collect(Collectors.toSet());
//        if (allSkuCodeSet.size() != signedSkuCodeSet.size()) {
//            log.info("handleMedicationCyclePlan online 线上处方周期计划-签收阶段 处理入组用药周期  入组药品未全部签收  不处理  allSkuCodeSet={}, signedSkuCodeSet={}, currentSignSkuCodeList={}", allSkuCodeSet, signedSkuCodeSet, currentSignSkuCodeList);
//            return;
//        }
//
//        // 如果所有skuCode都签收了 才会走到这一步  批量处理 有效状态和用药周期
//        // 设置所有签收药品的有效状态和更新时间
//        Date now = new Date();
//        signedCyclePlans.forEach(medicationCyclePlan -> medicationCyclePlan.setMedicationCycleStatus(MedicationCyclePlan.STATUS_EFFECTIVE).setChangedAt(now));
//
//        // 设置所有签收药品的用药周期 用药周期需要合并  因此先按skuCode分组
//        Map<String, List<MedicationCyclePlan>> signedCyclePlanMap = signedCyclePlans.stream().collect(Collectors.groupingBy(MedicationCyclePlan::getSkuCode));
//
//        for (String skuCode : signedCyclePlanMap.keySet()) {
//            List<MedicationCyclePlan> medicationCyclePlans = signedCyclePlanMap.get(skuCode);
//            if (CollectionUtils.isEmpty(medicationCyclePlans)) {
//                continue;
//            }
//            if (medicationCyclePlans.size() == 1) {
//                // 设置有效状态和周期
//                MedicationCyclePlan medicationCyclePlan = medicationCyclePlans.get(0);
//                commonSetMedicationDateInfo(medicationCyclePlan, null, null);
//                continue;
//            }
//
//            // 处理合并用药周期
//            handleCombinedCyclePlanDate(medicationCyclePlans);
//        }
//
//        // 处理完后直接更新
//        this.updateBatchById(signedCyclePlans);
//    }
//
//    private void handleCombinedCyclePlanDate(List<MedicationCyclePlan> medicationCyclePlans) {
//        // 先按签收时间正序
//        medicationCyclePlans.sort(Comparator.comparing(MedicationCyclePlan::getSigningTime));
//
//        Date lastCyclePlanFinalEndDate = medicationCyclePlans.get(0).getSigningTime();
//        for (MedicationCyclePlan medicationCyclePlan : medicationCyclePlans) {
//
//            // 取当前用药周期表中的签收时间  和 上一个的最终用药结束时间 的较大值  比如 当前签收时间：2025-3-22  上一个结束时间 2025-3-20  则当前用药开始时间就是 2025-3-22 如果上一个结束时间为 2025-4-1 则当前用药开始时间就是 2025-4-1
//            if (lastCyclePlanFinalEndDate.after(medicationCyclePlan.getSigningTime())) {
//                // 上一个的结束时间 如果大于签收时间  则按合并周期处理  用药开始时间不需要+1天
//                commonSetMedicationDateInfo(medicationCyclePlan, lastCyclePlanFinalEndDate, 0);
//            } else {
//                // 上一个的结束时间 如果小于签收时间  则按正常签收处理  用药开始时间为签收时间+1天
//                commonSetMedicationDateInfo(medicationCyclePlan, medicationCyclePlan.getSigningTime(), null);
//            }
//
//            // 更新最后一个用药周期的结束时间
//            lastCyclePlanFinalEndDate = medicationCyclePlan.getFinalMedicationEndDate();
//        }
//    }

//    @Override
//    @Transactional
//    @Deprecated
//    public void handleOfflineMedicationCyclePlanPurchaseAndSign(MedicationCyclePlanOfflineReq req) {
//        log.info("handleMedicationCyclePlan offline 开始处理线下处方周期计划-购买+签收 req={}", req);
//
//        // 1、查询待处理的数据
//        List<MedicationCyclePlan> medicationCyclePlans = handleFindOfflineMedicationCyclePlan(req);
//
//        // 2、处理购买
//        handleOfflineMedicationCyclePlanPurchase(medicationCyclePlans,req);
//
//        // 3、处理签收
//        handleOfflineMedicationCyclePlanSign(medicationCyclePlans);
//
//    }
    @Override
    public MedicationCyclePlanDTO handleOnlineMedicationCyclePlanPurchase(List<MedicationCyclePlanOnlineReq> reqs) {
        MedicationCyclePlanDTO response = new MedicationCyclePlanDTO();
        log.info("handleMedicationCyclePlan online 开始处理线上处方周期计划-购买阶段, reqs={}", reqs);
        List<String> serialNumbers = reqs.stream().map(MedicationCyclePlanOnlineReq::getSerialNumber).distinct().collect(Collectors.toList());
        List<String> skuCodes = reqs.stream().map(MedicationCyclePlanOnlineReq::getSkuCode).distinct().collect(Collectors.toList());
        if (CollectionUtils.isEmpty(serialNumbers) || CollectionUtils.isEmpty(skuCodes)) {
            return response;
        }
        LambdaQueryWrapper<MedicationCyclePlan> queryWrapper = Wrappers.<MedicationCyclePlan>lambdaQuery()
                .in(MedicationCyclePlan::getSerialNumber, serialNumbers)
                .in(MedicationCyclePlan::getSkuCode, skuCodes)
//                .eq(MedicationCyclePlan::getJoinGroupMedication, MedicationCyclePlan.JOIN_GROUP_NONE)
                .eq(MedicationCyclePlan::getDelFlag, DelFlagEnum.NO.getValue());
        List<MedicationCyclePlan> list = this.list(queryWrapper);
        response.setSkuCodeList(skuCodes);
        log.info("获取线上用药周期：{}", list);
        if (CollectionUtils.isEmpty(list)) {
            return response;
        }

        // 处理线上处方购买更新 join_group_medication、observation_group_id 字段
        List<ValidCaseSkuConfig> caseSkuConfigs = doctorPatientValidCaseRecordService.parseMindBodyValidCaseConfig();
        for (MedicationCyclePlanOnlineReq req : reqs) {
            String serialNumber = req.getSerialNumber();
            String skuCode = req.getSkuCode();
//            Integer inGroupFlag = req.getInGroupFlag();
//            Long observationGroupId = req.getObservationGroupId();
            for (MedicationCyclePlan plan : list) {
                if (plan.getSerialNumber().equals(serialNumber) && plan.getSkuCode().equals(skuCode)) {
                    Date now = new Date();
                    plan.setMedicationStartTime(now);
                    BigDecimal cycleDays = plan.getCycleDays();
                    if (cycleDays == null) {
                        cycleDays = BigDecimal.ZERO;
                    }
                    long addMillis = cycleDays.multiply(BigDecimal.valueOf(24 * 60 * 60 * 1000)).longValue(); // 天数转毫秒
                    Date endDate = new Date(now.getTime() + addMillis);
                    plan.setMedicationEndTime(endDate);
                    plan.setFinalMedicationEndDate(endDate);

                    // 购买需要更新状态为有效
                    plan.setValidCaseCycleStatus(MedicationCyclePlan.STATUS_EFFECTIVE);
                    // 处理有效病例用药数据统计 @Since 2025-7-12 项目共性数据展示  只处理配置了的药品
                    ValidCaseSkuConfig config = getMindBodyValidCaseConfigBySkuCode(caseSkuConfigs, skuCode);
                    handleValidCaseRecordInfo(plan, config, serialNumber);
                }
            }
        }
        log.info("handleOnlineMedicationCyclePlanPurchase更新:{}", list);
        this.updateBatchById(list);
        List<String> skuCodeList = list.stream().map(MedicationCyclePlan::getSkuCode).distinct().collect(Collectors.toList());
        List<String> serialNumberList = list.stream().map(MedicationCyclePlan::getSerialNumber).distinct().collect(Collectors.toList());
        response.setUcDoctorId(list.get(0).getUcDoctorId()).setUcPatientId(list.get(0).getUcPatientId()).setSuccess(Boolean.TRUE)
                .setSkuCodeList(skuCodeList).setSerialNumbers(serialNumberList);
        return response;
    }

    private void handleValidCaseRecordInfo(MedicationCyclePlan plan, ValidCaseSkuConfig config, String serialNumber) {
        if (config == null || StrUtil.isEmpty(serialNumber)) {
            return;
        }
        // 查询skuNum
        PrescriptionInstanceMedicationPolicy medicationPolicy = medicationPolicyService.getOne(Wrappers.<PrescriptionInstanceMedicationPolicy>lambdaQuery()
                .eq(PrescriptionInstanceMedicationPolicy::getSkuCode, config.getSkuCode())
                .eq(PrescriptionInstanceMedicationPolicy::getInstanceSn, serialNumber)
                .eq(PrescriptionInstanceMedicationPolicy::getDelFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(PrescriptionInstanceMedicationPolicy::getId).last("limit 1"));
        if (medicationPolicy == null) {
            log.error("未找到此处方的用药政策或数量 设置默认数量1, serialNumber={}, skuCode={}", serialNumber, config.getSkuCode());
        }

        plan.setSingleCycleDays(config.getDefaultCycleDays()).setRefundRate(BigDecimal.ZERO)
                .setSkuNum(medicationPolicy == null ? BigDecimal.ONE : new BigDecimal(medicationPolicy.getSkuNum()));
    }

    public ValidCaseSkuConfig getMindBodyValidCaseConfigBySkuCode(List<ValidCaseSkuConfig> caseSkuConfigs, String skuCode) {
        if (StrUtil.isNotEmpty(skuCode) && CollectionUtil.isNotEmpty(caseSkuConfigs)) {
            List<ValidCaseSkuConfig> configs = caseSkuConfigs.stream().filter(config -> skuCode.equals(config.getSkuCode())).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(configs)) {
                return configs.get(0);
            }
        }
        return null;
    }

//    @Override
//    public void handleOfflineMedicationCyclePlanPurchase(List<MedicationCyclePlan> medicationCyclePlans, MedicationCyclePlanOfflineReq req) {
//        log.info("handleMedicationCyclePlan offline 开始处理线下处方周期计划-购买阶段 medicationCyclePlans={}", medicationCyclePlans);
//        if (CollectionUtils.isEmpty(medicationCyclePlans)) {
//            return;
//        }
//        // 处理购买更新 join_group_medication、observation_group_id 字段
//        // 循环处理每个药品周期计划
//        List<MedicationCyclePlan> updateList = new ArrayList<>();
//        for (MedicationCyclePlan medicationCyclePlan : medicationCyclePlans) {
//            if (!Objects.equals(medicationCyclePlan.getJoinGroupMedication(), MedicationCyclePlan.JOIN_GROUP_NONE)) {
//                continue;
//            }
//            // 更新临观活动组ID
//            medicationCyclePlan.setObservationGroupId(req.getObservationGroupId());
//
//            // 遍历入组药品名单
//            if (req.getInGroupMedicationNames() != null) {
//                for (String inGroupMedication : req.getInGroupMedicationNames()) {
//                    // 如果药品名称匹配，更新入组药品标志
//                    if (medicationCyclePlan.getSkuName().equals(inGroupMedication)) {
//                        medicationCyclePlan.setJoinGroupMedication(MedicationCyclePlan.JOIN_GROUP_IN);
//                        updateList.add(medicationCyclePlan);
//                        break;
//                    }
//                }
//            }
//
//            // 遍历未入组药品名单
//            if (req.getOutGroupMedicationNames() != null) {
//                for (String outGroupMedication : req.getOutGroupMedicationNames()) {
//                    // 如果药品名称匹配，更新未入组药品标志
//                    if (medicationCyclePlan.getSkuName().equals(outGroupMedication)) {
//                        medicationCyclePlan.setJoinGroupMedication(MedicationCyclePlan.JOIN_GROUP_OUT);
//                        updateList.add(medicationCyclePlan);
//                        break;
//                    }
//                }
//            }
//        }
//        if (CollectionUtils.isNotEmpty(updateList)) {
//            log.info("handleOfflineMedicationCyclePlanPurchase更新表数据:{}", updateList);
//            this.updateBatchById(updateList);
//        }
//    }

//    private void handleOnlineSignUpdate(List<MedicationCyclePlanReq> reqs, MedicationRecom medicationRecom) {
//        if (CollectionUtils.isEmpty(reqs) || medicationRecom == null) {
//            return;
//        }
//
//        // 查询待处理数据
//        List<String> skuCodeList = reqs.stream().map(MedicationCyclePlanReq::getSkuCode).collect(Collectors.toList());
//        List<MedicationCyclePlan> cyclePlans = getByRecomAndSkuCodeList(medicationRecom, skuCodeList);
//
//        if (CollectionUtils.isEmpty(cyclePlans)) {
//            log.info("handleMedicationCyclePlan online 线上处方周期计划-签收阶段 处理失败，未查询到相关周期数据，recommendId={}", medicationRecom.getId());
//            return;
//        }
//
//        // 1. 处理重复处理  根据有效状态过滤
//        cyclePlans = cyclePlans.stream().filter(cyclePlan -> cyclePlan.getMedicationCycleStatus() != MedicationCyclePlan.STATUS_EFFECTIVE).collect(Collectors.toList());
//        if (CollectionUtils.isEmpty(cyclePlans)) {
//            List<Long> repeatCyclePlanIds = cyclePlans.stream().map(MedicationCyclePlan::getId).collect(Collectors.toList());
//            log.info("handleMedicationCyclePlan online 线上处方周期计划-签收阶段 已处理 不需要重复处理 repeatCyclePlanIds={}", repeatCyclePlanIds);
//            return;
//        }
//
//        // 2. 补充入组信息  入组状态需要查询该药品前面是否有入组的药品  如果有则判定入组 并更新组id  没有则判定未入组
//        supplementJoinGroupInfo(cyclePlans, medicationRecom.getUcDoctorId(), medicationRecom.getUcPatientId(), MedicationCyclePlan.ONLINE);
//
//        // 3. 设置签收时间 当前时间
//        Date now = new Date();
//        cyclePlans.forEach(cyclePlan -> cyclePlan.setSigningTime(now).setChangedAt(now));
//
//        // 4. 处理用药周期  入组和非入组 不同逻辑
//        // 4.1 处理非入组用药周期  非入组用药周期之间独立 互不影响  直接按签收时间+1 即用药开始时间
//        List<MedicationCyclePlan> outGroupCyclePlans = cyclePlans.stream().filter(cyclePlan -> cyclePlan.getJoinGroupMedication() != MedicationCyclePlan.JOIN_GROUP_IN).collect(Collectors.toList());
//        handleOutGroupCyclePlanUpdate(outGroupCyclePlans);
//        this.updateBatchById(cyclePlans);
//
//        // 4.2 处理入组用药周期  入组的用药周期之间有影响    需要按照入组时间排序  入组时间相同则按照用药开始时间排序
//        List<MedicationCyclePlan> inGroupCyclePlans = cyclePlans.stream().filter(cyclePlan -> cyclePlan.getJoinGroupMedication() == MedicationCyclePlan.JOIN_GROUP_IN).collect(Collectors.toList());
//        handleInGroupCyclePlanUpdate(inGroupCyclePlans, medicationRecom.getUcDoctorId(), medicationRecom.getUcPatientId(), MedicationCyclePlan.ONLINE);
//
//    }

    /**
     * 生成【续方提醒】患者待办
     * 校验（查询待办是否已经生成）+生成待办
     */
    @Override
    public void createXuFangRemindPatientBacklog(String param) {
        log.info("定时任务——生成【续方提醒】患者待办，param:{}", param);
        // 获取患者治疗方案用药周期小于等于三天的数据
        List<XuFangRemindBacklogDTO> xuFangRemindBacklogDTOList = new ArrayList<>();
        // 西药+中药协定方用药周期
        xuFangRemindBacklogDTOList.addAll(medicationCyclePlanMapper.queryMedicationPeriodLessThanThreeDays(param));
        // 中药用药周期
        xuFangRemindBacklogDTOList.addAll(instanceRelationService.queryMedicationPeriodLessThanThreeDays(param));
        log.info("获取患者治疗方案用药周期小于等于三天的数据，xuFangRemindBacklogDTOList.size() = {}", xuFangRemindBacklogDTOList.size());
        // 判断对应的治疗方案是否是未发起续方申请的dr_medication_require
        List<String> parentInstanceSnList = xuFangRemindBacklogDTOList.stream().map(XuFangRemindBacklogDTO::getParentInstanceSn).collect(Collectors.toList());
        // 患者未发起续方申请的治疗方案SN
        List<String> noRequireInstanceList= medicationRequireService.getNoRequireMedication(parentInstanceSnList);
        List<XuFangRemindBacklogDTO> noXuFangRemindBacklogDTO = xuFangRemindBacklogDTOList.stream().filter(x -> noRequireInstanceList.contains(x.getParentInstanceSn())).collect(Collectors.toList());
        log.info("患者未发起续方申请的数据，noXuFangRemindBacklogDTO.size:{}", noXuFangRemindBacklogDTO.size());
        // 生成待办
        for (XuFangRemindBacklogDTO xuFangRemindBacklogDTO : noXuFangRemindBacklogDTO) {
            patientBacklogHandler.sendCreateXuFangRemindPatientBacklogMq(xuFangRemindBacklogDTO.getUcPatientId(), xuFangRemindBacklogDTO.getParentInstanceSn(), xuFangRemindBacklogDTO.getMaxEndTimeString());
        }
    }

    /**
     * 失效【续方提醒】患者待办
     */
    @Override
    public void invalidXuFangRemindPatientBacklog(String param) {
        log.info("定时任务——失效【续方提醒】患者待办，param:{}", param);
        // 获取患者治疗方案用药周期到期 + 超过7天未续方
        QueryPatientBacklogReq req = QueryPatientBacklogReq.builder()
                .backlogStatus(PatientBackLogStatusEnum.BACKLOG_STATUS_TODO.getValue())
                .backlogBusinessType(PatientBacklogBusinessTypeEnum.XUFANG_REMIND.getValue())
                .build();
        if (StrUtil.isNotEmpty(param)) {
            req.setPatientUcId(Long.valueOf(param));
        }
        List<PatientBacklogVO> patientBacklogVOList = patientFacadePlus.queryPatientBacklogList(req);
        // 查询出超过7天的数据
        List<PatientBacklogVO> invalidPatientBacklogVOList = Lists.newArrayList();
        patientBacklogVOList.forEach(patientBacklogVO -> {
            String maxEndTime = patientBacklogVO.getRemark();
            if (StrUtil.isBlank(maxEndTime)) {
                log.warn("待办ID:{} 的remark字段为空，跳过处理", patientBacklogVO.getId());
                return;
            }
            // 解析预约时间字符串
            LocalDateTime medicationMaxEndTime = LocalDateTime.parse(maxEndTime, FORMATTER);
            LocalDate medicationMaxEndDate = medicationMaxEndTime.toLocalDate();
            // 计算失效时间点（续方后7天 8.22 12:41:12 => 8.23 00:00:00 ~ 8.29 12:41:12 => 8.30 00:00:00） 30 01:30:00
            LocalDateTime invalidTime = medicationMaxEndDate.plusDays(7).atStartOfDay();
            // 判断当前时间是否超过失效时间点
            if (LocalDateTime.now().isAfter(invalidTime) || LocalDateTime.now().isEqual(invalidTime)) {
                // 当前超过7天的续方提醒待办
                invalidPatientBacklogVOList.add(patientBacklogVO);
            }
        });
        log.info("获取患者治疗方案用药周期到期 + 超过7天未续方的数据，invalidPatientBacklogVOList.size() = {}", invalidPatientBacklogVOList.size());
        if (CollectionUtil.isNotEmpty(invalidPatientBacklogVOList)) {
            // 失效续方待办
            for (PatientBacklogVO patientBacklogVO : invalidPatientBacklogVOList) {
                log.info("失效续方待办，backlogId:{}, ucOwnerId:{}, businessId:{}", patientBacklogVO.getId(), patientBacklogVO.getUcOwnerId(), patientBacklogVO.getBusinessId());
                patientBacklogHandler.sendCompleteOrInvalidPatientBacklogMq(PatientBacklogBusinessTypeEnum.XUFANG_REMIND.getValue(),
                        PatientBacklogOperationEnum.EXPIRE_XUFANG_REMIND.getValue(), patientBacklogVO.getBusinessId());
            }
        }
    }


    @Override
    public List<RequireMedicationCycleDTO> getRequireMedicationCyclePlan(Long ucPatientId, Long ucDoctorId) {
        log.info("getRequireMedicationCyclePlan:{}", ucPatientId);
        Ensure.that(ucPatientId).isNotNull().orThrowBusinessException("患者ucId为空");
        List<RequireMedicationCycleDTO> medicationCyclePlans = this.getBaseMapper().getRequireMedicationCyclePlan(ucPatientId, ucDoctorId);
        if (CollectionUtils.isNotEmpty(medicationCyclePlans)) {
            return medicationCyclePlans;
        }
        return Lists.newArrayList();
    }
}