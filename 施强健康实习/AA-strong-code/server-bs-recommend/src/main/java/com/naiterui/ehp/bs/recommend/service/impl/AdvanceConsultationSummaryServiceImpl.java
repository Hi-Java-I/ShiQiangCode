package com.naiterui.ehp.bs.recommend.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.AdvanceConsultationSummaryMedicationStatusEnum;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.enums.PrescriptionBusinessTypeEnum;
import com.drstrong.health.common.enums.PrescriptionTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.vo.AdvanceConsultationSummaryVO;
import com.drstrong.health.order.model.dto.OrderInfoDTO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.naiterui.ehp.bp.bo.recommend.chinese.UsageBO;
import com.naiterui.ehp.bs.recommend.bean.AdvanceConsultationSummary;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceMedicationPolicy;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.constant.AdvanceMedicalRecordConstant;
import com.naiterui.ehp.bs.recommend.dto.AdvanceConsultationSummaryDTO;
import com.naiterui.ehp.bs.recommend.remote.plus.OrderRemoteService;
import com.naiterui.ehp.bs.recommend.remote.plus.PatientFacadePlus;
import com.naiterui.ehp.bs.recommend.service.IAdvanceConsultationSummaryService;
import com.naiterui.ehp.bs.recommend.mapper.AdvanceConsultationSummaryMapper;
import com.naiterui.ehp.bs.recommend.service.IDrMedicationRecomService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceMedicationPolicyService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceRelationService;
import com.naiterui.ehp.bs.recommend.util.RecomBizUtil;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Usage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
* @author Zan421
* @description 针对表【advance_consultation_summary(预问诊小结)】的数据库操作Service实现
* @createDate 2025-04-30 16:32:26
*/
@Service
@Slf4j
public class AdvanceConsultationSummaryServiceImpl extends ServiceImpl<AdvanceConsultationSummaryMapper, AdvanceConsultationSummary> implements IAdvanceConsultationSummaryService {

    @Resource
    private PatientFacadePlus patientFacadePlus;

    @Resource
    private IPrescriptionInstanceRelationService prescriptionInstanceRelationService;

    @Resource
    private IPrescriptionInstanceMedicationPolicyService prescriptionInstanceMedicationPolicyService;

    @Resource
    private OrderRemoteService orderRemoteService;

    @Resource
    private IDrMedicationRecomService drMedicationRecomService;

    @Value("#{'${bd.advance-consultation-summary.medication-supplement-describe:症状未改善,症状有好转,症状已治愈,用药有不良反应,症状有加重趋势}'.split(',')}")
    private List<String> medicationSupplementDescribeList;

    @Value("${bd.advance-consultation-summary.chinese-prescription.medication-situation:中药处方}")
    private String chinesePrescriptionMedicationSituationStr;

    @Override
    public void saveAdvanceConsultationSummary(AdvanceConsultationSummaryDTO advanceConsultationSummaryDTO) {
        log.info("保存预问诊小结入参：advanceConsultationSummaryDTO:{}", advanceConsultationSummaryDTO);
        if (ObjectUtil.isNull(advanceConsultationSummaryDTO)) {
            log.error("预问诊小结入参为空");
            throw new BusinessException("预问诊小结入参为空");
        }
        if (ObjectUtil.isNull(advanceConsultationSummaryDTO.getRequiredFillIn()) || !advanceConsultationSummaryDTO.getRequiredFillIn()) {
            // 为空 = false 即无需填写 || !false
            log.info("该预问诊小结无需填写，advanceConsultationSummaryDTO:{}", advanceConsultationSummaryDTO);
            return;
        }
        // 需要填写
        if (ObjectUtil.isNull(advanceConsultationSummaryDTO.getAdvanceMedicalRecordId())) {
            log.error("关联预病历ID不能为空，advanceConsultationSummaryDTO:{}", advanceConsultationSummaryDTO);
            throw new BusinessException("关联预病历ID不能为空");
        }
        if (ObjectUtil.isNull(advanceConsultationSummaryDTO.getMedicationStatus())) {
            log.error("用药状态不能为空，advanceConsultationSummaryDTO:{}", advanceConsultationSummaryDTO);
            throw new BusinessException("用药状态不能为空");
        }
        if (StrUtil.isNotEmpty(advanceConsultationSummaryDTO.getMedicationSupplementDescribe()) && advanceConsultationSummaryDTO.getMedicationSupplementDescribe().length() > AdvanceMedicalRecordConstant.MEDICATION_SUPPLEMENT_DESCRIBE_MAX_LENGTH) {
            log.error("用药说明限制200字，advanceConsultationSummaryDTO:{}", advanceConsultationSummaryDTO);
            throw new BusinessException("用药说明限制200字");
        }
        AdvanceConsultationSummary advanceConsultationSummary = queryAdvanceConsultationSummary(advanceConsultationSummaryDTO.getAdvanceMedicalRecordId());
        if (ObjectUtil.isNotNull(advanceConsultationSummary)) {
            log.error("当前预病历已有预问诊小结，错误数据 advanceConsultationSummaryDTO:{}", advanceConsultationSummaryDTO);
            throw new BusinessException("当前预病历已有预问诊小结，错误数据");
        }
        advanceConsultationSummary = new AdvanceConsultationSummary();
        advanceConsultationSummary.setAdvanceMedicalRecordId(advanceConsultationSummaryDTO.getAdvanceMedicalRecordId());
        advanceConsultationSummary.setMedicationStatus(advanceConsultationSummaryDTO.getMedicationStatus());
        advanceConsultationSummary.setMedicationSituation(advanceConsultationSummaryDTO.getMedicationSituation());
        advanceConsultationSummary.setMedicationSupplementDescribe(advanceConsultationSummaryDTO.getMedicationSupplementDescribe());
        advanceConsultationSummary.setCreatedBy(advanceConsultationSummaryDTO.getUcBdId());
        this.save(advanceConsultationSummary);
    }

    @Override
    public AdvanceConsultationSummary queryAdvanceConsultationSummary(Long advanceMedicalRecordId) {
        log.info("获取预问诊小结详情入参 advanceMedicalRecordId:{}", advanceMedicalRecordId);
        if (ObjectUtil.isNull(advanceMedicalRecordId)) {
            log.info("该预病历没有预问诊小结内容 advanceMedicalRecordId:{}", advanceMedicalRecordId);
            return null;
        }
        LambdaQueryWrapper<AdvanceConsultationSummary> wrapper = Wrappers.<AdvanceConsultationSummary>lambdaQuery()
                .eq(AdvanceConsultationSummary::getAdvanceMedicalRecordId, advanceMedicalRecordId)
                .eq(AdvanceConsultationSummary::getDelFlag, DelFlagEnum.NO.getValue());
        return this.getOne(wrapper);
    }

    @Override
    public AdvanceConsultationSummaryVO queryLastTreatmentPlanForAdvanceConsultationSummary(Long ucDoctorId, Long ucPatientId) {
        // 初始化返回结果（未服用状态）
        AdvanceConsultationSummaryVO advanceConsultationSummaryVO = AdvanceConsultationSummaryVO.builder()
                .medicationSupplementDescribe(medicationSupplementDescribeList)
                .build();
        log.info("根据最近一次的治疗方案，填充预问诊小结，ucDoctorId:{},ucPatientId:{}", ucDoctorId, ucPatientId);
        if (ObjectUtil.isNull(ucDoctorId)) {
            log.error("根据最近一次的治疗方案，填充预问诊小结，医生用户中心ID为null");
            return null;
        }
        if (ObjectUtil.isNull(ucPatientId) || ObjectUtil.equals(0L, ucPatientId)) {
            log.info("根据最近一次的治疗方案，填充预问诊小结，该患者尚未注册，请先让患者进行注册，ucDoctorId:{},ucPatientId:{}", ucDoctorId, ucPatientId);
            return advanceConsultationSummaryVO;
        }
        // 查询该患者信息
        List<PatientVO> patientVOList = patientFacadePlus.selectByUcUserIds(Collections.singletonList(ucPatientId));
        if (CollectionUtil.isEmpty(patientVOList)) {
            log.error("根据最近一次的治疗方案，填充预问诊小结，查询不到该患者信息，ucPatientId:{}", ucPatientId);
            return null;
        }
        // 患者已注册，查询最近一次治疗方案(父处方)
        PrescriptionInstanceRelation parentPrescriptionInstanceRelation = prescriptionInstanceRelationService.queryParentInstanceByUcDoctorIdAndUcPatientId(ucDoctorId, ucPatientId);
        if (ObjectUtil.isEmpty(parentPrescriptionInstanceRelation)) {
            log.info("根据最近一次的治疗方案，填充预问诊小结，治疗方案为空 ucDoctorId:{},ucPatientId:{}", ucDoctorId, ucPatientId);
            // 没有治疗方案，手动填写
            return advanceConsultationSummaryVO;
        }
        log.info("查询最近一次治疗方案(父处方) parentSn:{}", parentPrescriptionInstanceRelation.getInstanceSn());
        advanceConsultationSummaryVO.setMedicationStatus(AdvanceConsultationSummaryMedicationStatusEnum.NOT_TAKEN.getValue());
        List<String> medicationSituation;
        double minDrugCycle;
        List<Double> drugCycleList = new ArrayList<>();
        String parentInstanceSn = parentPrescriptionInstanceRelation.getInstanceSn();
        // 查询父处方下的所有子处方，获取对应的instanceId
        List<PrescriptionInstanceRelation> prescriptionInstanceRelations = prescriptionInstanceRelationService.listByParentSn(parentInstanceSn);
        Set<String> instanceSnList = prescriptionInstanceRelations.stream().map(PrescriptionInstanceRelation::getInstanceSn).collect(Collectors.toSet());
        // 判断是否是中药处方（不能有instance_type = 2 and instance_business_type = 0）
        boolean chinesePrescriptionFlag = prescriptionInstanceRelations.stream().anyMatch(p -> ObjectUtil.equals(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue(), p.getInstanceType())
                && ObjectUtil.equals(PrescriptionBusinessTypeEnum.ORDINARY.getValue(), p.getInstanceBusinessType()));
        // 判断西药处方中是否包含协定方（单独查, instance_type = 2 and instance_business_type = 1）
        Set<String> prescriptionInstanceSnSet = prescriptionInstanceRelations.stream().filter(p -> ObjectUtil.equals(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue(), p.getInstanceType())
                && ObjectUtil.equals(PrescriptionBusinessTypeEnum.PROTOCOL_PRESCRIPTION.getValue(), p.getInstanceBusinessType())).map(PrescriptionInstanceRelation::getInstanceSn).collect(Collectors.toSet());
        if (chinesePrescriptionFlag) {
            // 中药处方，用药周期取贴数 , 且用药清单显示中药处方
            medicationSituation = Collections.singletonList(chinesePrescriptionMedicationSituationStr);
            Set<String> chineseInstanceSnList = prescriptionInstanceRelations.stream().filter(p -> ObjectUtil.equals(PrescriptionTypeEnum.CHINESE_MEDICINE_PRESCRIPTION.getValue(), p.getInstanceType())
                            && ObjectUtil.equals(PrescriptionBusinessTypeEnum.ORDINARY.getValue(), p.getInstanceBusinessType()))
                    .map(PrescriptionInstanceRelation::getInstanceSn).collect(Collectors.toSet());
            List<MedicationRecom> medicationRecomList = drMedicationRecomService.getBySerialNumbers(chineseInstanceSnList);
            List<UsageBO> usageBOList = medicationRecomList.stream().map(m -> JSONObject.parseObject(m.getUsageDosage(), UsageBO.class)).collect(Collectors.toList());
            drugCycleList.addAll(usageBOList.stream().map(UsageBO::getPostsNum).filter(ObjectUtil::isNotNull).map(Double::new).collect(Collectors.toList()));
            log.info("中药处方的用药周期 usageBOList:{}", usageBOList);
        } else {
            if (!prescriptionInstanceSnSet.isEmpty()) {
                // 西药处方有协定方
                List<MedicationRecom> medicationRecomList = drMedicationRecomService.getBySerialNumbers(prescriptionInstanceSnSet);
                List<Usage> usageList = medicationRecomList.stream().map(m -> JSONObject.parseObject(m.getUsageDosage(), Usage.class)).collect(Collectors.toList());
                drugCycleList.addAll(usageList.stream().filter(u -> ObjectUtil.isNotNull(u.getCycle()) && ObjectUtil.isNotNull(u.getCycleUnit()))
                        .map(u -> RecomBizUtil.getDrugCycle(u.getCycle(), u.getCycleUnit())).collect(Collectors.toList()));
            }
            // 查询对应药品信息
            log.info("最近一次治疗方案，查询对应的药品信息 instanceSnList:{}", instanceSnList);
            List<PrescriptionInstanceMedicationPolicy> policyListByInstanceSnList = prescriptionInstanceMedicationPolicyService.getPolicyListByInstanceSnList(instanceSnList);
            // 用药清单
            medicationSituation = policyListByInstanceSnList.stream().map(PrescriptionInstanceMedicationPolicy::getSkuName).distinct().collect(Collectors.toList());
            // 用药状态（取用药周期最短的，进行处理）
            List<PrescriptionInstanceMedicationPolicy.UsageDosageInfo> usageDosageInfoList = policyListByInstanceSnList.stream().map(PrescriptionInstanceMedicationPolicy::getUsageDosageInfo).filter(ObjectUtil::isNotNull).collect(Collectors.toList());
            drugCycleList.addAll(usageDosageInfoList.stream().filter(info -> ObjectUtil.isNotNull(info.getDrugCycle()) && ObjectUtil.isNotNull(info.getDrugCycleUnit()))
                    .map(info -> RecomBizUtil.getDrugCycle(info.getDrugCycle(), info.getDrugCycleUnit())).collect(Collectors.toList()));
            log.info("西药处方的用药周期 usageDosageInfoList:{}", usageDosageInfoList);
        }
        minDrugCycle = drugCycleList.stream().min(Double::compareTo).orElse(-1D);
        advanceConsultationSummaryVO.setMedicationSituation(medicationSituation);
        if (-1 == minDrugCycle) {
            return advanceConsultationSummaryVO;
        }
        // 查询上个治疗方案未购买或者无签收时间
        List<OrderInfoDTO> orderInfoDTOList = orderRemoteService.getOrderByInstanceSnList(instanceSnList);
        if (CollectionUtil.isEmpty(orderInfoDTOList)) {
            return advanceConsultationSummaryVO;
        }
        Date minReceiverTime = orderInfoDTOList.stream().map(OrderInfoDTO::getReceiverTime).filter(ObjectUtil::isNotNull).min(Date::compareTo).orElse(null);
        Integer medicationStatusByLastTreatmentPlan = getMedicationStatusByLastTreatmentPlan(minReceiverTime, minDrugCycle);
        advanceConsultationSummaryVO.setMedicationStatus(medicationStatusByLastTreatmentPlan);
        return advanceConsultationSummaryVO;
    }

    /**
     * 计算用药状态
     *
     * @param medicationStartDate 用药开始日期（可能为null）
     * @param minDrugCycle 最小用药周期天数（必须>=0）
     * @return 用药状态描述
     */
    private Integer getMedicationStatusByLastTreatmentPlan(Date medicationStartDate, Double minDrugCycle) {
        log.info("计算用药状态入参 medicationStartDate:{}, minDrugCycle：{}", medicationStartDate, minDrugCycle);
        // 处理未开始用药的情况
        if (medicationStartDate == null) {
            return AdvanceConsultationSummaryMedicationStatusEnum.NOT_TAKEN.getValue();
        }
        // 转换日期类型（时区使用系统默认）
        LocalDate startDate = medicationStartDate.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
        LocalDate currentDate = LocalDate.now();
        log.info("转换日期类型，startDate:{}, currentDate:{}", startDate, currentDate);
        // 计算已用天数（可能为负数）
        long daysUsed = ChronoUnit.DAYS.between(startDate, currentDate);
        // 计算剩余天数
        double daysRemaining = minDrugCycle - daysUsed;
        // 判断状态逻辑
        if (daysRemaining <= 0) {
            return AdvanceConsultationSummaryMedicationStatusEnum.TREATMENT_HAS_ENDED.getValue();
        } else if (daysRemaining <= 3) {
            return AdvanceConsultationSummaryMedicationStatusEnum.TREATMENT_IS_ABOUT_TO_END.getValue();
        } else {
            return AdvanceConsultationSummaryMedicationStatusEnum.IN_USE.getValue();
        }
    }
}




