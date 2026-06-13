package com.naiterui.ehp.bs.recommend.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.constant.PrescriptionConstant;
import com.drstrong.health.common.dto.recommend.PrescriptionEffectivenessDTO;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.PrescriptionEffectivenessSourceEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.PrescriptionEffectivenessRequest;
import com.drstrong.health.common.request.prescription.DetermineEffectivenessReq;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.recom.PrescriptionEffectivenessSimpleVO;
import com.drstrong.health.followup.remote.api.FollowupServiceApi;
import com.drstrong.health.followup.remote.domain.vo.FollowUpPlansSimpleVO;
import com.drstrong.health.product.model.dto.product.MedicineDetailInfoVO;
import com.drstrong.health.product.model.request.product.MedicineDetailReq;
import com.drstrong.health.product.model.request.product.RecommendSkuInfo;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.naiterui.ehp.bp.domain.activity.ActivityRecord;
import com.naiterui.ehp.bp.domain.medicationPlan.PatientMedicationSchedule;
import com.naiterui.ehp.bp.support.utils.AssertUtils;
import com.naiterui.ehp.bs.recommend.bean.DrMedicationRecomDiagnosis;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecomDetail;
import com.naiterui.ehp.bs.recommend.bean.PrescriptionEffectiveness;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.controller.response.DeterminingSerialNumberResponse;
import com.naiterui.ehp.bs.recommend.dto.DetermineEffectivenessDTO;
import com.naiterui.ehp.bs.recommend.dto.FollowupDetermineEffectivenessDTO;
import com.naiterui.ehp.bs.recommend.dto.InitDetermineEffectivenessDTO;
import com.naiterui.ehp.bs.recommend.dto.SystemDetermineDTO;
import com.naiterui.ehp.bs.recommend.enums.PresCureStatusEnum;
import com.naiterui.ehp.bs.recommend.enums.RecommendBuyMedicineStatusDisplayEnum;
import com.naiterui.ehp.bs.recommend.enums.RecommendBuyMedicineStatusEnum;
import com.naiterui.ehp.bs.recommend.mall.MallServicePlus;
import com.naiterui.ehp.bs.recommend.mapper.PrescriptionEffectivenessMapper;
import com.naiterui.ehp.bs.recommend.service.*;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceRelationService;
import com.naiterui.ehp.bs.recommend.util.PropertyValueConstants;
import com.naiterui.ehp.bs.recommend.util.RecomBizUtil;
import com.naiterui.ehp.bs.recommend.util.RecomUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.time.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 处方有效性统计表 服务实现类
 * </p>
 *
 * @author xushaohua
 * @since 2023-09-05
 */
@Slf4j
@Service
public class PrescriptionEffectivenessServiceImpl extends ServiceImpl<PrescriptionEffectivenessMapper, PrescriptionEffectiveness> implements IPrescriptionEffectivenessService {

    @Autowired
    private RecomUtil recomUtil;

    @Autowired
    private IDrMedicationRecomService drMedicationRecomService;

    @Autowired
    private IPatientMedicationScheduleService patientMedicationScheduleService;

    @Autowired
    private UcUserFacade ucUserFacade;

    @Autowired
    private IDrMedicationRecomDiagnosisService drMedicationRecomDiagnosisService;

    @Autowired
    private IDrMedicationRecomDetailService drMedicationRecomDetailService;


    @Autowired
    private FollowupServiceApi followupServiceApi;

    @Autowired
    private ILogService logService;

    @Autowired
    private IActivityRecordService activityService;

    @Resource
    private MallServicePlus mallServicePlus;

    @Resource
    private IPrescriptionEffectivenessExtraService prescriptionEffectivenessExtraService;

    /**
     * 系统判定有效率时,用药计划结束后7天
     */
    @Value(value = "${recom.effectiveness.schedule.delayDays}")
    private Integer scheduleDelayDays;

    /**
     * 根据处方笺编号查询需要同时一起判定的所有处方
     *
     * @param serialNumber
     * @return
     */
    @Override
    public List<String> checkAndGetDetermineSerialNumbers(String serialNumber) {
        List<PatientMedicationSchedule> schedules = new ArrayList<>();
        List<MedicationRecom> recoms = checkAndGetDetermineSchedulesAndRecoms(serialNumber, schedules);
        return recoms.stream().map(MedicationRecom::getSerialNumber).collect(Collectors.toList());
    }

    /**
     * 判定处方
     *
     * @param dto
     * @return
     */
    @Override
    @Transactional
    public CommonResponse<Void> determineOrUpdateEffectiveness(DetermineEffectivenessDTO dto) {
        // 处理判定
        if (dto.getOperationType() == 0) {
            commonDetermineEffectiveness(dto.getSerialNumber(), dto.getOriginalSource(), UserUtil.getUserId(),
                    UserUtil.getRole(), dto.getDetermineResult(), "");
            return CommonResponse.success();
        }
        // 处理修改  校验状态为人工已判定才能修改
        PrescriptionEffectiveness effectiveness = this.getBySerialNumber(dto.getSerialNumber());
        AssertUtils.notTrue(effectiveness == null || PresCureStatusEnum.WAIT_ASSERT.getCode().equals(effectiveness.getFinalResult()), "处方未判定， 无法修改");
        AssertUtils.notTrue(!PresCureStatusEnum.WAIT_ASSERT.getCode().equals(effectiveness.getSystemResult()), "系统已判定，无法修改");

        // 开始处理修改
        commonUpdateEffectiveness(effectiveness, dto.getDetermineResult(), UserUtil.getUserId(), UserUtil.getRole(), "");

        try {
            //有效率扩展修改判定
            prescriptionEffectivenessExtraService.updateEffectivenessExtra(dto, UserUtil.getUserId(), UserUtil.getRole());
        } catch (Exception e) {
            log.info("determineOrUpdateEffectiveness 保存扩展判定信息失败, serialNumber={}", dto.getSerialNumber(), e);
        }
        return CommonResponse.success();
    }

    @Override
    public CommonResponse<Void> determineEffectiveness(DetermineEffectivenessReq req) {
        AssertUtils.notTrue(Objects.isNull(req.getDetermineResult()), "未选择判定结果");
        AssertUtils.notTrue(Objects.isNull(req.getOriginalSource()), "判定来源不能为空");
        AssertUtils.notTrue(Objects.isNull(req.getRecomId()), "处方id不能为空");
        AssertUtils.notTrue(StrUtil.isEmpty(req.getSerialNumber()), "处方笺编号不能为空");
        req.setUcUserId(Objects.isNull(req.getUcUserId()) ? UserUtil.getUserId() : req.getUcUserId());
        req.setRoleType(Objects.isNull(req.getRoleType()) ? UserUtil.getRole() : req.getRoleType());
        PrescriptionEffectiveness oldPrescriptionEffectiveness = this.getBySerialNumber(req.getSerialNumber());
        if (oldPrescriptionEffectiveness != null && !PresCureStatusEnum.WAIT_ASSERT.getCode().equals(oldPrescriptionEffectiveness.getFinalResult())) {
            log.info("determineEffectiveness 该处方已判定,不能重复判定, serialNumber={}", req.getSerialNumber());
            return CommonResponse.success();
        }
        commonDetermineEffectiveness(req.getSerialNumber(), req.getOriginalSource(), req.getUcUserId(), req.getRoleType(), req.getDetermineResult(), "");
        return CommonResponse.success();
    }


    @Override
    public boolean systemDetermining(Long recomId) {
        log.info("systemDetermining 开始处理系统判定 recomId={}", recomId);
        MedicationRecom recom = drMedicationRecomService.getById(recomId);
        if (recom == null) {
            log.error("systemDetermining 开始处理系统判定，未查询到该处方, recomId={}", recomId);
            return false;
        }
        log.info("systemDetermining 开始处理系统判定, recomId={}, serialNumber={}", recomId, recom.getSerialNumber());
        if (!recom.getStatus().equals(RecommendBuyMedicineStatusEnum.ALL_BUY.getCode())) {
            log.error("systemDetermining, 处方未全部购买, recomId={}, serialNumber={}, buyStatus={}", recomId, recom.getSerialNumber(), recom.getStatus());
            return false;
        }
        if (recom.getRefundStatus() == 3 || recom.getRefundStatus() == 2) {
            log.error("systemDetermining, 处方已售后退款, recomId={}, serialNumber={},refundStatus={}", recomId, recom.getSerialNumber(), recom.getRefundStatus());
            return false;
        }

        // 获取被判定的处方
        SystemDetermineDTO determineDTO = new SystemDetermineDTO().setDetermineByMedicationRecom(recom);
        getDeterminedRecom(determineDTO);
        if (determineDTO.getDeterminedMedicationRecom() == null) {
            log.info("systemDetermining 系统判定未找到可以判定的处方, serialNumber={}", recom.getSerialNumber());
            return false;
        }

        // 开始判定  校验如果已进行系统判定  则直接结束
        PrescriptionEffectiveness effectiveness = this.getBySerialNumber(determineDTO.getDeterminedMedicationRecom().getSerialNumber());
        if (effectiveness != null && effectiveness.getSystemResult() > 0) {
            log.info("systemDetermining 系统判定找到可以判定的处方, 系统已判定无需再次判定, serialNumber={}", recom.getSerialNumber());
            return false;
        }

        // 开始判定  1、查询需要同时处理的处方  新增和修改  数据库层面已加唯一索引保证唯一  此处不需要加锁
        // 查询用药计划周期表, 和被判定处方同一天的数据，最后过滤掉已退款的处方 和已判定的处方 一起进行判定  不可能为空
        PatientMedicationSchedule schedule = determineDTO.getSchedule();
        List<PatientMedicationSchedule> scheduleList = patientMedicationScheduleService.listByRecomCreatTime(schedule.getRecomCreatedAt(), schedule.getUcDoctorId(), schedule.getUcPatientId());
        Set<String> sameDaySerialNumbers = scheduleList.stream().map(PatientMedicationSchedule::getSerialNumber).collect(Collectors.toSet());

        // 查询系统已判定的处方 并过滤掉系统已判定的数据
        List<PrescriptionEffectiveness> determinedEffectivenessList = this.list(Wrappers.<PrescriptionEffectiveness>lambdaQuery()
                // .gt(PrescriptionEffectiveness::getSystemResult, 0)
                .in(PrescriptionEffectiveness::getSerialNumber, sameDaySerialNumbers));
        Set<String> determinedSerialNumbers = determinedEffectivenessList.stream()
                .filter(i -> (i.getSystemResult() > 0 || i.getManualResult() > 0))
                .map(PrescriptionEffectiveness::getSerialNumber).collect(Collectors.toSet());
        if (CollectionUtil.isNotEmpty(determinedSerialNumbers)) {
            sameDaySerialNumbers.removeAll(determinedSerialNumbers);
        }

        // 查询已退款的处方  并过滤掉该数据 得到最后需要一起判定的数据 finalRecoms
        if (CollectionUtil.isEmpty(sameDaySerialNumbers)) {
            log.info("systemDetermining 系统判定  sameDaySerialNumbers is empty, 该处方已判定无需再次判定, determinedSerialNumbers={},determinedBySerialNumber={}", determinedSerialNumbers, recom.getSerialNumber());
            return false;
        }
        List<MedicationRecom> medicationRecoms = drMedicationRecomService.getBySerialNumbers(sameDaySerialNumbers);
        List<MedicationRecom> finalRecoms = medicationRecoms.stream().filter(i -> i.getRefundStatus() != 2 && i.getRefundStatus() != 3).collect(Collectors.toList());
        determineDTO.setScheduleList(scheduleList).setFinalDetermineMedicationRecoms(finalRecoms).setPrescriptionEffectivenessList(determinedEffectivenessList);
        doSystemDeterminingSave(determineDTO);
        //有效率1.0
        try {
            for (MedicationRecom finalRecom : finalRecoms) {
                log.info("保存/更新扩展判定信息 serialNumber:{}", finalRecom.getSerialNumber());
                prescriptionEffectivenessExtraService.saveOrUpdateEffectivenessExtra(finalRecom.getSerialNumber(), PresCureStatusEnum.CURE_VALID.getCode(), 0L, AccountTypeEnum.SYSTEM.getValue());
            }
        } catch (Exception e) {
            log.error("doSystemDeterminingExtraSave 保存扩展判定信息失败, finalRecoms={}", finalRecoms, e);
        }
        return true;
    }

    @Override
    public DeterminingSerialNumberResponse getDetermineSerialNumbersByFollowupId(Long followupPlanId) {
        // 查询随访相关信息
        CommonResponse<FollowUpPlansSimpleVO> response = followupServiceApi.getFollowupPlanById(followupPlanId);
        AssertUtils.notTrue(!response.isSuccess() || response.getData() == null, "查询随访计划信息失败");
        FollowUpPlansSimpleVO plansSimpleVO = response.getData();
        List<String> determinedSerialNumbers = new ArrayList<>();
        List<String> finalSerialNumbers = new ArrayList<>();
        DeterminingSerialNumberResponse vo = new DeterminingSerialNumberResponse()
                .setFollowupId(followupPlanId)
                .setSerialNumber(plansSimpleVO.getSerialNumber())
                .setFollowupRelationSerialNumbers(plansSimpleVO.getRelevancyPrescriptions())
                .setDeterminedSerialNumbers(determinedSerialNumbers)
                .setFinalDeterminedSerialNumbers(finalSerialNumbers);

        List<String> tempSerialNumbers = new ArrayList<>();
        tempSerialNumbers.add(plansSimpleVO.getSerialNumber());
        if (CollectionUtil.isNotEmpty(plansSimpleVO.getRelevancyPrescriptions())) {
            tempSerialNumbers.addAll(plansSimpleVO.getRelevancyPrescriptions());
        }
        // 过滤不符合条件的serialNumber  先过滤线下的
        Set<String> onlineSerialNumbers = tempSerialNumbers.stream().filter(i -> i.startsWith("R")).collect(Collectors.toSet());
        if (CollectionUtil.isEmpty(onlineSerialNumbers)) {
            return vo;
        }

        // 查询用药计划和线上处方  并筛选符合条件的可以判定的处方
        List<MedicationRecom> medicationRecoms = drMedicationRecomService.getBySerialNumbers(onlineSerialNumbers);
        List<PatientMedicationSchedule> schedules = patientMedicationScheduleService.getBySerialNumbers(onlineSerialNumbers);
        List<PrescriptionEffectiveness> effectivenessList = this.getBySerialNumbers(onlineSerialNumbers);
        Map<String, MedicationRecom> recomMap = medicationRecoms.stream().collect(Collectors.toMap(MedicationRecom::getSerialNumber, i -> i));
        Map<String, PatientMedicationSchedule> scheduleMap = schedules.stream().collect(Collectors.toMap(PatientMedicationSchedule::getSerialNumber, i -> i));
        Map<String, PrescriptionEffectiveness> effectivenessMap = effectivenessList.stream().collect(Collectors.toMap(PrescriptionEffectiveness::getSerialNumber, i -> i));
        for (String onlineSerialNumber : onlineSerialNumbers) {
            if (checkPrescriptionCanBeDetermined(recomMap.get(onlineSerialNumber), scheduleMap.get(onlineSerialNumber), effectivenessMap.get(onlineSerialNumber))) {
                determinedSerialNumbers.add(onlineSerialNumber);
                // 查询同一天开具的处方一起判定
                List<MedicationRecom> recomList = getFinalToDeterminedMedicationRecoms(new ArrayList<>(), scheduleMap.get(onlineSerialNumber));
                if (CollectionUtil.isNotEmpty(recomList)) {
                    finalSerialNumbers.addAll(recomList.stream().map(MedicationRecom::getSerialNumber).collect(Collectors.toList()));
                }
            }
        }
        return vo;
    }

    @Override
    public void determineEffectivenessByFollowupId(FollowupDetermineEffectivenessDTO dto) {
        DeterminingSerialNumberResponse response = getDetermineSerialNumbersByFollowupId(dto.getFollowupPlanId());
        log.info("getDetermineSerialNumbersByFollowupId response={}", response);
        AssertUtils.notTrue(CollectionUtil.isEmpty(response.getFinalDeterminedSerialNumbers()), "未查询到需要判定的处方");

        Set<String> finalSerialNumberSet = new HashSet<>(response.getFinalDeterminedSerialNumbers());
        List<MedicationRecom> medicationRecoms = drMedicationRecomService.getBySerialNumbers(finalSerialNumberSet);
        List<PatientMedicationSchedule> schedules = patientMedicationScheduleService.getBySerialNumbers(finalSerialNumberSet);

        this.batchSavePrescriptionEffectiveness(dto.getOriginalSource(), UserUtil.getUserId(), UserUtil.getRole()
                , dto.getDetermineResult(), medicationRecoms, schedules, "");
        log.info("determineEffectivenessByFollowupId 全部判定完成 finalDeterminedSerialNumbers={}", response.getFinalDeterminedSerialNumbers());
    }

    @Override
    public boolean removePrescriptionEffectiveness(String serialNumber) {
        boolean removeResult = false;
        if (StrUtil.isNotEmpty(serialNumber)) {
            removeResult = this.remove(Wrappers.<PrescriptionEffectiveness>lambdaQuery().eq(PrescriptionEffectiveness::getSerialNumber, serialNumber));
        }
        log.info("开始处理删除判定记录：serialNumber={}, 删除结果 removeResult={}", serialNumber, removeResult);
        return removeResult;
    }

    private void doSystemDeterminingSave(SystemDetermineDTO determineDTO) {
        List<MedicationRecom> finalRecoms = determineDTO.getFinalDetermineMedicationRecoms();
        List<PatientMedicationSchedule> scheduleList = determineDTO.getScheduleList();
        List<String> finalSerialNumbers = finalRecoms.stream().map(MedicationRecom::getSerialNumber).collect(Collectors.toList());
        List<PrescriptionEffectiveness> effectivenessList = determineDTO.getPrescriptionEffectivenessList();
        Map<String, PrescriptionEffectiveness> effectivenessMap = effectivenessList.stream()
                .collect(Collectors.toMap(PrescriptionEffectiveness::getSerialNumber, i -> i));
        log.info("systemDetermining 系统判定找到可以判定的处方 determineBySerialNumber={}, 最终需要判定的serialNumbers={}"
                , determineDTO.getDetermineByMedicationRecom().getSerialNumber(), finalSerialNumbers);

        Map<String, PatientMedicationSchedule> serialNumberToScheduleMap = scheduleList.stream()
                .collect(Collectors.toMap(PatientMedicationSchedule::getSerialNumber, i -> i));
        Date now = new Date();
        List<PatientMedicationSchedule> scheduleListNeedCompleteWorKOrder = new ArrayList<>();
        List<PrescriptionEffectiveness> prescriptionEffectivenessList = new ArrayList<>();
        List<PrescriptionEffectiveness> modifiedEffectivenessList = new ArrayList<>();
        for (MedicationRecom finalRecom : finalRecoms) {
            PatientMedicationSchedule schedule = serialNumberToScheduleMap.get(finalRecom.getSerialNumber());
            if (schedule == null) {
                log.error("systemDetermining 未查询到处方用药计划：serialNumber={}", finalRecom.getSerialNumber());
                continue;
            }
            PrescriptionEffectiveness effectiveness = effectivenessMap.get(finalRecom.getSerialNumber());
            // 处理系统判定新增
            if (effectiveness == null) {
                PrescriptionEffectiveness prescriptionEffectiveness = new PrescriptionEffectiveness()
                        .setPrescriptionId(finalRecom.getId())
                        .setSerialNumber(finalRecom.getSerialNumber())
                        .setPrescriptionType(finalRecom.getRecomType())
                        .setPrescriptionRecomId((finalRecom.getPrescriptionSource() != null && finalRecom.getPrescriptionSource() == 1) ? finalRecom.getOriginRecom() : new Long(0L))
                        .setPrescriptionRecomModified(finalRecom.getIsModify())
                        .setMedicationScheduleId(schedule.getId())
                        .setUcPatientId(finalRecom.getUcPatientId())
                        .setUcDoctorId(finalRecom.getUcDoctorId())
                        .setMedicationCycle(schedule.getMedicationCycle())
                        .setFinalResult(PresCureStatusEnum.CURE_VALID.getCode())
                        // 判定人ID和类型，系统时 都为0
                        .setDeterminedId(0L)
                        .setDeterminedType(0)
                        // 修改人ID和类型初始值为判定人
                        .setModifierId(0L)
                        .setModifierType(0)
                        .setModifiedTime(now)
                        .setOriginalSource(determineDTO.getOriginalSource())
                        .setRecomCreatedAt(finalRecom.getCreatedAt())
                        .setDetermineBySerialNumber(determineDTO.getDetermineByMedicationRecom().getSerialNumber())
                        .setSystemResult(PresCureStatusEnum.CURE_VALID.getCode());
                scheduleListNeedCompleteWorKOrder.add(schedule);
                prescriptionEffectivenessList.add(prescriptionEffectiveness);
                continue;
            }
            // 处理系统修改
            effectiveness.setFinalResult(PresCureStatusEnum.CURE_VALID.getCode())
                    .setSystemResult(PresCureStatusEnum.CURE_VALID.getCode())
                    .setDetermineBySerialNumber(determineDTO.getDetermineByMedicationRecom().getSerialNumber())
                    .setModifierId(0L).setModifierType(0).setModifiedTime(now);
            modifiedEffectivenessList.add(effectiveness);
        }
        if (CollectionUtil.isNotEmpty(prescriptionEffectivenessList)) {
            this.saveBatch(prescriptionEffectivenessList);
        }
        if (CollectionUtil.isNotEmpty(modifiedEffectivenessList)) {
            this.updateBatchById(modifiedEffectivenessList);
        }
        log.info("doSystemDeterminingSave 批量保存有效率判定{}，批量修改有效率判定{}", prescriptionEffectivenessList, modifiedEffectivenessList);
        // 发送mq处理工单完成事件
        recomUtil.sendNewEffectivenessCompleteMqMsg(scheduleListNeedCompleteWorKOrder);

        // 保存判定日志
        try {
            logService.batchSavePrescriptionEffectivenessLog(0, prescriptionEffectivenessList, 0L, "系统", AccountTypeEnum.SYSTEM.getValue());
        } catch (Exception e) {
            log.info("batchSavePrescriptionEffectivenessLog 保存判定日志失败：{}", prescriptionEffectivenessList, e);
        }
    }

    private void getDeterminedRecom(SystemDetermineDTO systemDetermineDTO) {
        // 先初步获取可能被判定的处方  续方时直接取被续方处方   非续方时 根据医患Id、处方类型、查询开具100天内的系统未判定的所有已购处方，且售后状态未退款
        MedicationRecom recom = systemDetermineDTO.getDetermineByMedicationRecom();
        List<MedicationRecom> preliminaryRecoms = getPreliminaryRecoms(systemDetermineDTO);
        if (CollectionUtil.isEmpty(preliminaryRecoms)) {
            log.info("systemDetermining, preliminaryRecoms is empty, 初步获取可能被判定的处方为空，直接结束 serialNumber={}", recom.getSerialNumber());
            return;
        }

        // 按创建时间排序， 然后循环筛选，当找出第一个符合条件的处方时直接跳出循环   进一步筛选条件：用药周期、诊断包含
        preliminaryRecoms.sort(Comparator.comparing(MedicationRecom::getCreatedAt).reversed());
        List<Long> recommendIds = preliminaryRecoms.stream().map(MedicationRecom::getId).collect(Collectors.toList());
        // 查询数据时需要把判定依据的处方一起加上
        recommendIds.add(systemDetermineDTO.getDetermineByMedicationRecom().getId());
        Set<String> serialNumbers = preliminaryRecoms.stream().map(MedicationRecom::getSerialNumber).collect(Collectors.toSet());
        List<PatientMedicationSchedule> schedules = patientMedicationScheduleService.getBySerialNumbers(serialNumbers);
        Map<String, PatientMedicationSchedule> scheduleMap = schedules.stream().collect(Collectors.toMap(PatientMedicationSchedule::getSerialNumber, i -> i));
        log.info("systemDetermining, 购买处方编号={}, 初步获取可能被判定的处方 recommendIds={},serialNumbers={}", recom.getSerialNumber(), recommendIds, serialNumbers);

        // 批量查询诊断和药品详情  用于后续的判断  西药才需要查询药品详情
        List<DrMedicationRecomDiagnosis> diagnosisList = drMedicationRecomDiagnosisService.listByPresIdsAndType(recommendIds, PrescriptionConstant.PRES_ONLINE);
        Map<Long, List<DrMedicationRecomDiagnosis>> diagnosisMap = diagnosisList.stream().collect(Collectors.groupingBy(DrMedicationRecomDiagnosis::getRecommendId));
        Map<Long, List<MedicationRecomDetail>> detailMap = new HashMap<>();
        if (recom.getRecomType() == MedicationRecom.RECOM_TYPE_WESTERN) {
            List<MedicationRecomDetail> detailList = drMedicationRecomDetailService.getMedicationDetailByPresIdAndType(recommendIds, PrescriptionConstant.PRES_ONLINE);
            if (CollectionUtil.isNotEmpty(detailList)) {
                detailMap = detailList.stream().collect(Collectors.groupingBy(MedicationRecomDetail::getRecommendId));
            }
        }

        // 开始层层过滤筛选，选出一个即可
        for (MedicationRecom medicationRecom : preliminaryRecoms) {
            PatientMedicationSchedule schedule = scheduleMap.get(medicationRecom.getSerialNumber());
            if (schedule == null) {
                log.info("systemDetermining, 无用药计划, 购买处方编号={}, 筛选被判定处方编号={}", recom.getSerialNumber(), medicationRecom.getSerialNumber());
                continue;
            }
            // 有用药计划时, 判断当前购买处方开具时间是否在被判定处方的用药开始到结束后7天内
            Date minTime = schedule.getBeginTime();
            Date maxTime = DateUtil.addDays(schedule.getEndTime(), scheduleDelayDays);
            Date createdAt = recom.getCreatedAt();
            if (createdAt.before(minTime) || createdAt.after(maxTime)) {
                log.info("systemDetermining, 购买处方开具时间不在被判定处方的用药开始到结束后7天内, 购买处方编号={}, 筛选被判定处方编号={}", recom.getSerialNumber(), medicationRecom.getSerialNumber());
                continue;
            }
            // 判定诊断是否全包含
            List<DrMedicationRecomDiagnosis> currentDiagnosis = diagnosisMap.get(recom.getId());
            List<DrMedicationRecomDiagnosis> determinedDiagnosis = diagnosisMap.get(medicationRecom.getId());
            if (CollectionUtil.isEmpty(currentDiagnosis) || CollectionUtil.isEmpty(determinedDiagnosis)) {
                log.error("数据异常，未查询到当前购买处方诊断信息, 购买处方编号={},筛选被判定处方编号={}", recom.getSerialNumber(), medicationRecom.getSerialNumber());
                continue;
            }
            Set<Long> currentDiagnosisIds = currentDiagnosis.stream().map(DrMedicationRecomDiagnosis::getDiagnosisId).collect(Collectors.toSet());
            Set<Long> determinedDiagnosisIds = determinedDiagnosis.stream().map(DrMedicationRecomDiagnosis::getDiagnosisId).collect(Collectors.toSet());
            if (!currentDiagnosisIds.containsAll(determinedDiagnosisIds)) {
                log.info("systemDetermining, 购买处方诊断未全包含被判定处方, 购买处方编号={}, 筛选被判定处方编号={}", recom.getSerialNumber(), medicationRecom.getSerialNumber());
                continue;
            }

            // 判定药品是否全包含
            if (recom.getRecomType() == MedicationRecom.RECOM_TYPE_WESTERN) {
                List<MedicationRecomDetail> currentDetails = detailMap.get(recom.getId());
                List<MedicationRecomDetail> determineDetails = detailMap.get(medicationRecom.getId());
                if (CollectionUtil.isEmpty(currentDetails) || CollectionUtil.isEmpty(determineDetails)) {
                    log.error("数据异常，未查询到当前购买处方药品信息, 购买处方编号={},筛选被判定处方编号={}", recom.getSerialNumber(), medicationRecom.getSerialNumber());
                    continue;
                }
                Set<Long> currentSkuIds = currentDetails.stream().map(MedicationRecomDetail::getSkuId).collect(Collectors.toSet());
                Set<Long> determinedSkuIds = determineDetails.stream().map(MedicationRecomDetail::getSkuId).collect(Collectors.toSet());
                handleOldSkuIdsToNewSkuIds(currentSkuIds, recom.getAgencyId());
                handleOldSkuIdsToNewSkuIds(determinedSkuIds, medicationRecom.getAgencyId());
                if (!currentSkuIds.containsAll(determinedSkuIds)) {
                    log.info("systemDetermining, 西药购买处方药品未全包含被判定处方, 购买处方编号={}, 筛选被判定处方编号={}", recom.getSerialNumber(), medicationRecom.getSerialNumber());
                    continue;
                }
            }

            // 满足所有条件, 找到了被判定的处方  直接跳出循环
            log.info("systemDetermining, 购买处方编号={}, 最终过滤后finalMedicationRecomSerialNumber={}", recom.getSerialNumber(), medicationRecom.getId());
            systemDetermineDTO.setDeterminedMedicationRecom(medicationRecom).setSchedule(schedule);
            return;
        }
        log.info("systemDetermining, 购买处方编号={}，最终过滤后finalMedicationRecomId is empty", recom.getSerialNumber());
    }

    private void handleOldSkuIdsToNewSkuIds(Set<Long> skuIds, Integer agencyId) {
        List<RecommendSkuInfo> recommendSkuInfoList = new ArrayList<>();
        for (Long skuId : skuIds) {
            RecommendSkuInfo recommendSkuInfo = RecommendSkuInfo.builder().skuId(skuId).quantity(1).build();
            recommendSkuInfoList.add(recommendSkuInfo);
        }
        List<MedicineDetailInfoVO> medicineDetailInfoVOS = mallServicePlus.querySkuBaseDetailInfoBySkuCodes(MedicineDetailReq.builder().agencyId(Long.valueOf(agencyId))
                .enableCompatibleOld(Boolean.TRUE)
                .recommendSkuInfoList(recommendSkuInfoList).build());
        if (CollectionUtil.isNotEmpty(medicineDetailInfoVOS)) {
            Set<Long> newSkuIds = medicineDetailInfoVOS.stream().map(MedicineDetailInfoVO::getSkuId).collect(Collectors.toSet());
            Set<Long> oldSkuIds = medicineDetailInfoVOS.stream().map(MedicineDetailInfoVO::getOldSkuId).collect(Collectors.toSet());
            skuIds.addAll(newSkuIds);
            skuIds.addAll(oldSkuIds);
            skuIds.remove(0L);
            skuIds.remove(null);
        }

    }

    private List<MedicationRecom> getPreliminaryRecoms(SystemDetermineDTO systemDetermineDTO) {
        MedicationRecom recom = systemDetermineDTO.getDetermineByMedicationRecom();
        // 续方情况： 当 prescription_id > 0 , prescription_id, recom_source in(5,6,7)  就是被续方的ID
        if (recom.getPrescriptionId() != null && recom.getPrescriptionId() > 0 && recom.getRecomSource() < 8 && recom.getRecomSource() > 4) {
            MedicationRecom medicationRecom = drMedicationRecomService.getById(recom.getPrescriptionId());
            systemDetermineDTO.setOriginalSource(PrescriptionEffectivenessSourceEnum.SYSTEM_REQUIRED.getValue());
            return Collections.singletonList(medicationRecom);
        }
        systemDetermineDTO.setOriginalSource(PrescriptionEffectivenessSourceEnum.SYSTEM_NOT_REQUIRED.getValue());
        // 非续方情况：根据医患Id、处方类型、查询开具100天内的系统未判定的所有已购处方，且售后状态未退款
        Date createdAt = recom.getCreatedAt();
        Date _100DaysBefore = DateUtils.addDays(createdAt, -100);
        return drMedicationRecomService.list(Wrappers.<MedicationRecom>lambdaQuery()
                .eq(MedicationRecom::getPatientId, recom.getPatientId())
                .eq(MedicationRecom::getDoctorId, recom.getDoctorId())
                .eq(MedicationRecom::getRecomType, recom.getRecomType())
                .eq(MedicationRecom::getStatus, RecommendBuyMedicineStatusEnum.ALL_BUY.getCode())
                .notIn(MedicationRecom::getRefundStatus, Arrays.asList(2, 3))
                .between(MedicationRecom::getCreatedAt, _100DaysBefore, createdAt)
        );
    }

    public void commonUpdateEffectiveness(PrescriptionEffectiveness originalEffectiveness, Integer determineResult, Long userId,
                                          Integer role, String determineBySerialNumber) {
        originalEffectiveness.setModifiedTime(new Date())
                .setFinalResult(determineResult)
                .setModifierId(userId)
                .setModifierType(role);
        if (AccountTypeEnum.SYSTEM.getValue().equals(role)) {
            // 系统修改时：
            originalEffectiveness.setSystemResult(determineResult)
                    .setDetermineBySerialNumber(determineBySerialNumber);
        } else {
            // 人工修改时：
            originalEffectiveness.setManualResult(determineResult);
        }
        // 乐观锁更新
        boolean updateResult = this.update(originalEffectiveness, Wrappers.<PrescriptionEffectiveness>lambdaUpdate()
                .eq(PrescriptionEffectiveness::getId, originalEffectiveness.getId()));
        AssertUtils.notTrue(!updateResult, "更新状态失败");

        // 保存判定日志
        try {
            logService.batchSavePrescriptionEffectivenessLog(1, Collections.singletonList(originalEffectiveness), userId
                    , role == 0 ? "系统" : userId.toString(), role);
        } catch (Exception e) {
            log.info("batchSavePrescriptionEffectivenessLog 保存判定日志失败：{}", Collections.singletonList(originalEffectiveness), e);
        }
    }

    /**
     * 公共判定处方的方法
     *
     * @param serialNumber
     * @param originalSource
     * @param userId
     * @param role
     * @param determineResult
     * @param determineBySerialNumber
     */
    public void commonDetermineEffectiveness(String serialNumber, Integer originalSource, Long userId, Integer role,
                                             Integer determineResult, String determineBySerialNumber) {
        List<PatientMedicationSchedule> schedules = new ArrayList<>();
        List<MedicationRecom> recoms = checkAndGetDetermineSchedulesAndRecoms(serialNumber, schedules);
        this.batchSavePrescriptionEffectiveness(originalSource, userId, role, determineResult, recoms, schedules, determineBySerialNumber);
        log.info("保存/更新扩展判定结果 serialNumber:{},originalSource:{},determineResult:{},determineBySerialNumber:{}", serialNumber, originalSource, determineResult, determineBySerialNumber);
        // 保存/更新扩展判定信息
        prescriptionEffectivenessExtraService.saveOrUpdateEffectivenessExtra(serialNumber, determineResult, userId, role);
    }

    private List<MedicationRecom> checkAndGetDetermineSchedulesAndRecoms(String serialNumber, List<PatientMedicationSchedule> schedules) {
        // 查询当前处方是否可被判定
        PatientMedicationSchedule schedule = checkPrescriptionCanBeDetermined(serialNumber);

        // 校验该处方是否已被判定
        PrescriptionEffectiveness oldPrescriptionEffectiveness = this.getBySerialNumber(serialNumber);
        AssertUtils.notTrue(oldPrescriptionEffectiveness != null
                && !PresCureStatusEnum.WAIT_ASSERT.getCode().equals(oldPrescriptionEffectiveness.getFinalResult()), "该处方已判定");

        // 查询其他可被一起判定的数据
        return getFinalToDeterminedMedicationRecoms(schedules, schedule);
    }

    private List<MedicationRecom> getFinalToDeterminedMedicationRecoms(List<PatientMedicationSchedule> schedules, PatientMedicationSchedule schedule) {
        // 查询用药计划周期表, 和被判定处方同一天的数据，最后过滤掉已退款的处方 和已判定的处方 一起进行判定  不可能为空
        List<PatientMedicationSchedule> list = patientMedicationScheduleService.listByRecomCreatTime(schedule.getRecomCreatedAt(), schedule.getUcDoctorId(), schedule.getUcPatientId());
        schedules.addAll(list);
        Set<String> sameDaySerialNumbers = list.stream().map(PatientMedicationSchedule::getSerialNumber).collect(Collectors.toSet());
        log.info("当前处方符合判定条件且未被判定，serialNumber={},查询同一天开具的处方结果：sameDaySerialNumbers={}", schedule.getSerialNumber(), sameDaySerialNumbers);

        // 查询已判定的处方
        List<PrescriptionEffectiveness> determinedEffectivenessList = this.list(Wrappers.<PrescriptionEffectiveness>lambdaQuery()
                .gt(PrescriptionEffectiveness::getFinalResult, 0)
                .in(PrescriptionEffectiveness::getSerialNumber, sameDaySerialNumbers));
        Set<String> determinedSerialNumbers = determinedEffectivenessList.stream().map(PrescriptionEffectiveness::getSerialNumber).collect(Collectors.toSet());

        if (CollectionUtil.isNotEmpty(determinedSerialNumbers)) {
            sameDaySerialNumbers.removeAll(determinedSerialNumbers);
        }
        if (CollectionUtil.isEmpty(sameDaySerialNumbers)) {
            return new ArrayList<>();
        }
        List<MedicationRecom> medicationRecoms = drMedicationRecomService.getBySerialNumbers(sameDaySerialNumbers);
        List<MedicationRecom> collect = medicationRecoms.stream().filter(i -> i.getRefundStatus() != 2 && i.getRefundStatus() != 3).collect(Collectors.toList());
        List<String> finalSerialNumbers = collect.stream().map(MedicationRecom::getSerialNumber).collect(Collectors.toList());
        log.info("serialNumber={}, 查询已判定的处方determinedSerialNumbers={}, 过滤已售后的处方后 finalSerialNumbers={}", schedule.getSerialNumber(), determinedSerialNumbers, finalSerialNumbers);
        return collect;
    }

    private void batchSavePrescriptionEffectiveness(Integer originalSource, Long userId, Integer role, Integer determineResult,
                                                    List<MedicationRecom> recoms, List<PatientMedicationSchedule> schedules, String determineBySerialNumber) {
        if (CollectionUtil.isEmpty(recoms)) {
            log.info("处方为空，直接返回");
            return;
        }
        Map<String, PatientMedicationSchedule> serialNumberToScheduleMap = schedules.stream().collect(Collectors.toMap(PatientMedicationSchedule::getSerialNumber, i -> i));
        List<PrescriptionEffectiveness> prescriptionEffectivenessList = new ArrayList<>();
        List<PatientMedicationSchedule> scheduleListNeedCompleteWorKOrder = new ArrayList<>();
        Date now = new Date();
        for (MedicationRecom recom : recoms) {
            PatientMedicationSchedule schedule = serialNumberToScheduleMap.get(recom.getSerialNumber());
            AssertUtils.notTrue(schedule == null, "未查询到处方用药计划：serialNumber=" + recom.getSerialNumber());

            PrescriptionEffectiveness prescriptionEffectiveness = new PrescriptionEffectiveness()
                    .setPrescriptionId(recom.getId())
                    .setSerialNumber(recom.getSerialNumber())
                    .setPrescriptionType(recom.getRecomType())
                    .setPrescriptionRecomId((recom.getPrescriptionSource() != null && recom.getPrescriptionSource() == 1) ? recom.getOriginRecom() : new Long(0L))
                    .setPrescriptionRecomModified(recom.getIsModify())
                    .setMedicationScheduleId(schedule.getId())
                    .setUcPatientId(recom.getUcPatientId())
                    .setUcDoctorId(recom.getUcDoctorId())
                    .setMedicationCycle(schedule.getMedicationCycle())
                    .setFinalResult(determineResult)
                    // 判定人ID和类型，系统时 都为0
                    .setDeterminedId(userId)
                    .setDeterminedType(role)
                    // 修改人ID和类型初始值为判定人
                    .setModifierId(userId)
                    .setModifierType(role)
                    .setModifiedTime(now)
                    .setOriginalSource(originalSource)
                    .setRecomCreatedAt(recom.getCreatedAt());
            if (AccountTypeEnum.SYSTEM.getValue().equals(role)) {
                // 系统判定
                prescriptionEffectiveness.setDetermineBySerialNumber(determineBySerialNumber).setSystemResult(determineResult);
            } else {
                // 人工判定
                prescriptionEffectiveness.setManualResult(determineResult);
            }
            scheduleListNeedCompleteWorKOrder.add(schedule);
            prescriptionEffectivenessList.add(prescriptionEffectiveness);
        }
        this.saveBatch(prescriptionEffectivenessList);

        // 发送mq处理工单完成事件
        recomUtil.sendEffectivenessCompleteMqMsg(scheduleListNeedCompleteWorKOrder);

        // 保存判定日志
        try {
            logService.batchSavePrescriptionEffectivenessLog(0, prescriptionEffectivenessList, userId, userId.toString(), role);
        } catch (Exception e) {
            log.info("batchSavePrescriptionEffectivenessLog 保存判定日志失败：{}", prescriptionEffectivenessList, e);
        }
    }


    private PatientMedicationSchedule checkPrescriptionCanBeDetermined(String serialNumber) {
        AssertUtils.notTrue(StrUtil.isEmpty(serialNumber), "处方笺编号不能为空");
        AssertUtils.notTrue(!serialNumber.startsWith(PropertyValueConstants.MEDICATION_RECOM_SERIAL_PRE), "非线上处方不符合被判定条件");
        MedicationRecom medicationRecom = drMedicationRecomService.getOnlinePresInfoBySerialNumber(serialNumber);
        // 未查到该处方、状态不是全部购买、 售后  返回false    refundStatus  2：部分退款，3 全部退款
        AssertUtils.notTrue(medicationRecom == null, "处方不存在：" + serialNumber);
        AssertUtils.notTrue(!RecommendBuyMedicineStatusDisplayEnum.ALL_BUY.getCode().equals(medicationRecom.getStatus()), "处方状态不是全部购买，无法判定");
        AssertUtils.notTrue(medicationRecom.getRefundStatus() == 2 || medicationRecom.getRefundStatus() == 3, "处方已退款，无法判定");
        // 有用药计划
        PatientMedicationSchedule schedule = patientMedicationScheduleService.getBySerialNumber(serialNumber);
        AssertUtils.notTrue(schedule == null, "未找到处方用药计划，无法判定");
        return schedule;
    }

    @Override
    public PrescriptionEffectiveness getBySerialNumber(String serialNumber) {
        if (StrUtil.isEmpty(serialNumber)) {
            return null;
        }
        return this.getOne(Wrappers.<PrescriptionEffectiveness>lambdaQuery()
                .eq(PrescriptionEffectiveness::getSerialNumber, serialNumber)
                .eq(PrescriptionEffectiveness::getDeleteFlag, Boolean.FALSE)
                .orderByDesc(PrescriptionEffectiveness::getId).last("limit 1"));
    }

    @Override
    public List<PrescriptionEffectiveness> getBySerialNumbers(Set<String> serialNumbers) {
        List<PrescriptionEffectiveness> effectivenessList = new ArrayList<>();
        serialNumbers.remove(StrUtil.EMPTY);
        if (CollectionUtil.isEmpty(serialNumbers)) {
            return effectivenessList;
        }

        List<PrescriptionEffectiveness> list = this.list(Wrappers.<PrescriptionEffectiveness>lambdaQuery()
                .in(PrescriptionEffectiveness::getSerialNumber, serialNumbers)
                .orderByDesc(PrescriptionEffectiveness::getSerialNumber));

        // 重复时  移除该元素
        Set<String> duplicateRemovalSet = new HashSet<>();
        list.removeIf(schedule -> !duplicateRemovalSet.add(schedule.getSerialNumber()));
        return list;
    }

    /**
     * 校验是否能被判定：1、线上处方、已购状态、未退款、有用药计划、未被判定
     *
     * @param medicationRecom
     * @param schedule
     * @return
     */
    public boolean checkPrescriptionCanBeDetermined(MedicationRecom medicationRecom, PatientMedicationSchedule schedule, PrescriptionEffectiveness effectiveness) {
        // 未查到该处方、 没有用药计划、 状态不是全部购买、 售后退款或部分退款都返回false    refundStatus  2：部分退款，3 全部退款
        if (medicationRecom == null || schedule == null || !RecommendBuyMedicineStatusDisplayEnum.ALL_BUY.getCode().equals(medicationRecom.getStatus())
                || medicationRecom.getRefundStatus() == 2 || medicationRecom.getRefundStatus() == 3 || (effectiveness != null
                && !PresCureStatusEnum.WAIT_ASSERT.getCode().equals(effectiveness.getFinalResult()))) {
            return false;
        }
        return true;
    }

    @Override
    public List<PrescriptionEffectivenessDTO> selectPrescriptionEffectivenessDTOByFollowUpPlanIdList(List<Long> followUpPlanIdList) {
        if (CollectionUtil.isEmpty(followUpPlanIdList)) {
            return Collections.emptyList();
        }
        return this.baseMapper.selectPrescriptionEffectivenessDTOByFollowUpPlanIdList(followUpPlanIdList);
    }

    @Override
    public List<PrescriptionEffectivenessDTO> selectPrescriptionEffectivenessDTOByPrescriptionEffectivenessRequest(PrescriptionEffectivenessRequest request) {
        List<PrescriptionEffectiveness> prescriptionEffectivenessList = this.list(new LambdaQueryWrapper<PrescriptionEffectiveness>()
                .eq(PrescriptionEffectiveness::getDeleteFlag, Boolean.FALSE)

                .eq(Objects.nonNull(request.getRecommendSerialNumber()), PrescriptionEffectiveness::getSerialNumber, request.getRecommendSerialNumber())
                .in(Objects.nonNull(request.getRecommendSerialNumberList()), PrescriptionEffectiveness::getSerialNumber, request.getRecommendSerialNumberList())

                .eq(Objects.nonNull(request.getMedicationScheduleId()), PrescriptionEffectiveness::getMedicationScheduleId, request.getMedicationScheduleId())
                .in(Objects.nonNull(request.getMedicationScheduleIdList()), PrescriptionEffectiveness::getMedicationScheduleId, request.getMedicationScheduleIdList())

                .in(Objects.nonNull(request.getFinalResultList()), PrescriptionEffectiveness::getPrescriptionType, request.getFinalResultList())
        );
        return BeanUtil.copyToList(Optional.ofNullable(prescriptionEffectivenessList).orElse(new ArrayList<>()), PrescriptionEffectivenessDTO.class);
    }

    @Override
    public Map<String, PrescriptionEffectivenessSimpleVO> batchGetEffectivenessResult(Set<String> serialNumbers) {
        Map<String, PrescriptionEffectivenessSimpleVO> serialNumberEffectivenessMap = new HashMap<>();

        // 先处理查询到了判定记录的处方
        Set<String> emptyDetermineSerialNumbers = handleEffectivenessSerialNumbers(serialNumberEffectivenessMap, serialNumbers);

        // 再处理未查询到判定记录的处方
        handleEmptyDetermineSerialNumbers(serialNumberEffectivenessMap, emptyDetermineSerialNumbers);
        return serialNumberEffectivenessMap;
    }

    private Set<String> handleEffectivenessSerialNumbers(Map<String, PrescriptionEffectivenessSimpleVO> serialNumberEffectivenessMap, Set<String> serialNumbers) {

        // 先查询出所有的有判定结果的处方  再排除已判定的，查询未判定的是否符合判定条件：是则未判定  否则不展示
        List<PrescriptionEffectiveness> effectivenessList = this.getBySerialNumbers(serialNumbers);
        Map<String, PrescriptionEffectiveness> effectivenessMap = effectivenessList.stream()
                .collect(Collectors.toMap(PrescriptionEffectiveness::getSerialNumber, i -> i));

        Set<String> emptyDetermineSerialNumbers = new HashSet<>();
        for (String serialNumber : serialNumbers) {
            PrescriptionEffectiveness effectiveness = effectivenessMap.get(serialNumber);
            if (effectiveness == null) {
                // 未找到判定结果, 需要进一步确认是否符合判定条件
                emptyDetermineSerialNumbers.add(serialNumber);
                continue;
            }
            PrescriptionEffectivenessSimpleVO simpleVO = new PrescriptionEffectivenessSimpleVO()
                    .setSerialNumber(serialNumber)
                    .setEffectivenessResult(effectiveness.getFinalResult())
                    // 判定按钮：0-不展示  1-展示 判定结果为0时 展示判定按钮
                    .setDetermineFlag(PresCureStatusEnum.WAIT_ASSERT.getCode().equals(effectiveness.getFinalResult())
                            ? PrescriptionEffectivenessSimpleVO.BUTTON_SHOW : PrescriptionEffectivenessSimpleVO.BUTTON_HIDE)
                    // 修改按钮：0-不展示  1-展示 判定结果不为0 且非系统判定（即 finalResult != 0 && systemResult = 0）时  才展示修改按钮
                    .setDetermineUpdateFlag((!PresCureStatusEnum.WAIT_ASSERT.getCode().equals(effectiveness.getFinalResult())
                            && PresCureStatusEnum.WAIT_ASSERT.getCode().equals(effectiveness.getSystemResult()))
                            ? PrescriptionEffectivenessSimpleVO.BUTTON_SHOW : PrescriptionEffectivenessSimpleVO.BUTTON_HIDE);
            // 当有判定结果时，才补充判定时间和判定人信息
            if (simpleVO.getEffectivenessResult() > 0) {
                // 判定时间：取判定时间，如果有修改取修改时间
                simpleVO.setDetermineTime(effectiveness.getModifiedTime());
                // 判定人：系统/健管-姓名/BD-姓名
                setEffectivenessDetermineName(simpleVO, effectiveness);
            }
            serialNumberEffectivenessMap.put(serialNumber, simpleVO);
        }
        return emptyDetermineSerialNumbers;
    }

    private void handleEmptyDetermineSerialNumbers(Map<String, PrescriptionEffectivenessSimpleVO> serialNumberEffectivenessMap,
                                                   Set<String> emptyDetermineSerialNumbers) {
        if (CollectionUtil.isEmpty(emptyDetermineSerialNumbers)) {
            return;
        }
        // 批量处理未判定的处方  看是否符合被判定的条件
        List<MedicationRecom> recoms = drMedicationRecomService.getBySerialNumbers(emptyDetermineSerialNumbers);
        List<PatientMedicationSchedule> schedules = patientMedicationScheduleService.getBySerialNumbers(emptyDetermineSerialNumbers);
        Map<String, MedicationRecom> recomMap = recoms.stream().collect(Collectors.toMap(MedicationRecom::getSerialNumber, i -> i));
        Map<String, PatientMedicationSchedule> scheduleMap = schedules.stream().collect(Collectors.toMap(PatientMedicationSchedule::getSerialNumber, i -> i));
        for (String serialNumber : emptyDetermineSerialNumbers) {
            PrescriptionEffectivenessSimpleVO simpleVO = new PrescriptionEffectivenessSimpleVO()
                    .setSerialNumber(serialNumber)
                    .setDetermineUpdateFlag(PrescriptionEffectivenessSimpleVO.BUTTON_HIDE)
                    .setDetermineFlag(PrescriptionEffectivenessSimpleVO.BUTTON_SHOW)
                    .setEffectivenessResult(PresCureStatusEnum.WAIT_ASSERT.getCode());
            // 如果不符合判定条件 判定状态-1 不展示
            if (!checkPrescriptionCanBeDetermined(recomMap.get(serialNumber), scheduleMap.get(serialNumber), null)) {
                simpleVO.setEffectivenessResult(PrescriptionEffectivenessSimpleVO.STATUS_HIDE);
                simpleVO.setDetermineFlag(PrescriptionEffectivenessSimpleVO.BUTTON_HIDE);
            }
            serialNumberEffectivenessMap.put(serialNumber, simpleVO);
        }
    }

    private void setEffectivenessDetermineName(PrescriptionEffectivenessSimpleVO simpleVO, PrescriptionEffectiveness effectiveness) {
        // 处理系统判定
        if (effectiveness.getSystemResult() > 0) {
            simpleVO.setDetermineName(PrescriptionEffectivenessSimpleVO.SYSTEM_DETERMINE);
            return;
        }
        // 处理人工判定  修改人ID为 0 时  为异常数据
        if (effectiveness.getModifierId() <= 0) {
            log.error("数据异常，未记录修改人ID, effectiveness={}", effectiveness);
            return;
        }
        Result<BsUserInfoVO> result = ucUserFacade.selectByUcUserId(effectiveness.getModifierId());
        if (!result.isSuccess() || result.getData() == null) {
            log.error("未查询到该用户,modifiedId={}, effectiveness={}", effectiveness.getModifierId(), effectiveness);
            return;
        }
        String userName = result.getData().getUserName();
        AccountTypeEnum account = AccountTypeEnum.getByValue(effectiveness.getModifierType());
        switch (account) {
            case ASSISTANT:
                simpleVO.setDetermineName("BD-" + userName);
                break;
            case DOCTOR_ASSISTANT:
                simpleVO.setDetermineName("健管-" + userName);
                break;
            default:
                log.error("目前只支持BD和健管判定");
        }
    }


    /**
     * 处理历史数据
     * 1.先查询所有续方的数据
     * 2.根据这些处方查询对应的历史处方
     * 3.判定历史处方是否符合判定条件
     * 4.开始判定这些处方
     *
     * @param dto
     * @return
     */
    @Override
    public int initSystemPrescriptionEffectiveness(InitDetermineEffectivenessDTO dto) {
        if (dto.isHandleMerge()) {
            log.info("initSystemPrescriptionEffectiveness 开始处理合并有效率数据, params={}", dto);
            List<ActivityRecord> activityRecordList = activityService.list(Wrappers.<ActivityRecord>lambdaQuery().gt(ActivityRecord::getCureStatus, 1));
            Set<String> serialNumbers = activityRecordList.stream().map(ActivityRecord::getSerialNumber).collect(Collectors.toSet());
            List<PrescriptionEffectiveness> handledEffectivenessList = this.getBySerialNumbers(serialNumbers);
            Set<String> handledSerialNumbers = handledEffectivenessList.stream().map(PrescriptionEffectiveness::getSerialNumber).collect(Collectors.toSet());
            List<ActivityRecord> toHandleRecords = activityRecordList.stream().filter(i -> !handledSerialNumbers.contains(i.getSerialNumber())).collect(Collectors.toList());
            Set<Long> allRecomIds = toHandleRecords.stream().map(ActivityRecord::getRecommendId).collect(Collectors.toSet());
            log.info("查询出历史已判定数据量：{},其中已被判定数={}, 最终需要合并数={}", activityRecordList.size(), handledEffectivenessList.size(), toHandleRecords.size());

            List<MedicationRecom> determinedRecoms = drMedicationRecomService.listByIds(allRecomIds);
            List<MedicationRecomDetail> detailList = drMedicationRecomDetailService.getMedicationDetailByPresIdAndType(allRecomIds, PrescriptionConstant.PRES_ONLINE);
            List<PatientMedicationSchedule> schedules = patientMedicationScheduleService.getByPrescriptionId(allRecomIds);
            Map<Long, MedicationRecom> determinedRecomsMap = determinedRecoms.stream().collect(Collectors.toMap(MedicationRecom::getId, i -> i));
            Map<Long, List<MedicationRecomDetail>> detailMap = detailList.stream().collect(Collectors.groupingBy(MedicationRecomDetail::getRecommendId));
            Map<String, PatientMedicationSchedule> scheduleMap = schedules.stream().collect(Collectors.toMap(PatientMedicationSchedule::getSerialNumber, i -> i));

            List<PrescriptionEffectiveness> effectivenessList = new ArrayList<>();
            for (ActivityRecord toHandleRecord : toHandleRecords) {
                MedicationRecom determinedRecom = determinedRecomsMap.get(toHandleRecord.getRecommendId());
                Integer medicationCycle = getMaxMedicineCycle(detailMap.get(toHandleRecord.getRecommendId()), determinedRecom);
                PatientMedicationSchedule schedule = scheduleMap.get(determinedRecom.getSerialNumber());
                PrescriptionEffectiveness effectiveness = new PrescriptionEffectiveness()
                        .setPrescriptionId(determinedRecom.getId())
                        .setSerialNumber(determinedRecom.getSerialNumber())
                        .setPrescriptionType(determinedRecom.getRecomType())
                        .setPrescriptionRecomId((determinedRecom.getPrescriptionSource() != null && determinedRecom.getPrescriptionSource() == 1) ? determinedRecom.getOriginRecom() : new Long(0L))
                        .setPrescriptionRecomModified(determinedRecom.getIsModify())
                        .setMedicationScheduleId(schedule == null ? 0L : schedule.getId())
                        .setUcPatientId(determinedRecom.getUcPatientId())
                        .setUcDoctorId(determinedRecom.getUcDoctorId())
                        .setMedicationCycle(schedule == null ? medicationCycle : schedule.getMedicationCycle())
                        .setFinalResult(toHandleRecord.getCureStatus())
                        .setManualResult(toHandleRecord.getCureStatus())
                        .setDeterminedId(toHandleRecord.getAssertCureBy())
                        .setCreatedAt(toHandleRecord.getAssertCureTime())
                        .setDeterminedType(AccountTypeEnum.DOCTOR_ASSISTANT.getValue())
                        // 修改人ID和类型初始值为判定人
                        .setModifierId(0L)
                        .setModifierType(0)
                        .setModifiedTime(toHandleRecord.getAssertCureTime())
                        .setOriginalSource(6)
                        .setRecomCreatedAt(determinedRecom.getCreatedAt());

                effectivenessList.add(effectiveness);
            }
            if (CollectionUtil.isNotEmpty(effectivenessList)) {
                if (dto.isHandleFlag()) {
                    // 不记录日志
                    this.saveBatch(effectivenessList);
                    log.info("initSystemPrescriptionEffectiveness 结束处理合并历史数据数量={}", effectivenessList.size());
                    return effectivenessList.size();
                }
            }
            log.info("initSystemPrescriptionEffectiveness 结束检查处理合并历史数据数量={}, 实际处理数据 0", effectivenessList.size());
            return 0;
        }

        log.info("initSystemPrescriptionEffectiveness 开始处理历史数据, params={}", dto);
        long begin = System.currentTimeMillis();
        // 1.查询续方的数据
        List<MedicationRecom> recoms = drMedicationRecomService.list(Wrappers.<MedicationRecom>lambdaQuery()
                .gt(MedicationRecom::getPrescriptionId, 0)
                .in(MedicationRecom::getRecomSource, Arrays.asList(5, 6, 7))
                .in(MedicationRecom::getStatus, Arrays.asList(1, 2, 3))
                .notIn(MedicationRecom::getRefundStatus, Arrays.asList(2, 3))
                .gt(dto.getCreatedAtBeginTime() != null, MedicationRecom::getCreatedAt, dto.getCreatedAtBeginTime())
                .lt(dto.getCreatedAtEndTime() != null, MedicationRecom::getCreatedAt, dto.getCreatedAtEndTime())
                .in(CollectionUtil.isNotEmpty(dto.getSerialNumbers()), MedicationRecom::getSerialNumber, dto.getSerialNumbers()));
        log.info("initSystemPrescriptionEffectiveness begin 查询到总数据量={},开始处理", recoms.size());

        // 如果数量较大  则批量处理
        int totalHandleNumber = 0;
        int totalHandleRecoms = 0;
        // 大于2000时候批量处理
        List<MedicationRecom> tempRecomList = new ArrayList<>();
        for (int i = 0; i < recoms.size(); i++) {
            // 当 tempRecomList.size >= batchHandleCount 时开始批量处理
            tempRecomList.add(recoms.get(i));
            if (i == (recoms.size() - 1) || tempRecomList.size() >= dto.getBatchHandleCount()) {
                // 开始处理
                int handleNumber = handleSystemPrescriptionEffectiveness(dto.isHandleFlag(), tempRecomList);

                // 总数 +1  处理完后 clear
                totalHandleRecoms += tempRecomList.size();
                totalHandleNumber += handleNumber;
                tempRecomList.clear();
                log.info("initSystemPrescriptionEffectiveness 处理历史数据, 已处理处理数={}, 批量保存有效率判定数={} 耗时：{}s, params={}"
                        , totalHandleRecoms, totalHandleNumber, (System.currentTimeMillis() - begin) / 1000, dto);
            }
        }
        log.info("initSystemPrescriptionEffectiveness 结束处理历史数据, 总处理处方数={}, 批量保存有效率判定数={} 耗时：{}s, params={}"
                , totalHandleRecoms, totalHandleNumber, (System.currentTimeMillis() - begin) / 1000, dto);
        return totalHandleNumber;
    }

    @Override
    public boolean checkDetermineEffectiveness(Long followupPlanId) {
        DeterminingSerialNumberResponse response = getDetermineSerialNumbersByFollowupId(followupPlanId);
        log.info("getDetermineSerialNumbersByFollowupId response={}", response);
        if (CollectionUtil.isEmpty(response.getFinalDeterminedSerialNumbers())) {
            log.info("根据随访ID判定其关联的所有处方，不存在");
            return false;
        }
        return true;
    }

    @Override
    public Boolean checkPrescriptionEffectiveness(Long recomId) {
        log.info("checkPrescriptionEffectiveness 开始处理系统判定 recomId={}", recomId);
        MedicationRecom recom = drMedicationRecomService.getById(recomId);
        if (recom == null) {
            log.error("checkPrescriptionEffectiveness 开始处理系统判定，未查询到该处方, recomId={}", recomId);
            return false;
        }
        log.info("checkPrescriptionEffectiveness 开始处理系统判定, recomId={}, serialNumber={}", recomId, recom.getSerialNumber());
        if (!recom.getStatus().equals(RecommendBuyMedicineStatusEnum.ALL_BUY.getCode())) {
            log.error("chackPrescriptionEffectiveness, 处方未全部购买, recomId={}, serialNumber={}, buyStatus={}", recomId, recom.getSerialNumber(), recom.getStatus());
            return false;
        }
        if (recom.getRefundStatus() == 3 || recom.getRefundStatus() == 2) {
            log.error("checkPrescriptionEffectiveness, 处方已售后退款, recomId={}, serialNumber={},refundStatus={}", recomId, recom.getSerialNumber(), recom.getRefundStatus());
            return false;
        }
        // 开始判定  校验如果已进行系统判定  则直接结束
        PrescriptionEffectiveness effectiveness = this.getBySerialNumber(recom.getSerialNumber());
        if (effectiveness != null) {
            log.info("checkPrescriptionEffectiveness 已判定无需再次判定, serialNumber={}", recom.getSerialNumber());
            return false;
        }
        return true;
    }

    public static void main(String[] args) {
        int totalHandleNumber = 0;
        // 大于2000时候批量处理
        List<Integer> recoms = Arrays.asList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20);
        List<Integer> tempRecomList = new ArrayList<>();
        int totalHandleCount = 0;
        for (int i = 0; i < recoms.size(); i++) {
            // 当 tempRecomList.size >= batchHandleCount 时开始批量处理
            tempRecomList.add(recoms.get(i));
            if (i == (recoms.size() - 1) || tempRecomList.size() >= 3) {
                // 开始处理
                System.out.println("处理数量:" + tempRecomList.size() + "处理数据：" + tempRecomList);
                totalHandleCount += tempRecomList.size();
                // 处理完后 clear
                tempRecomList.clear();
                System.out.println("已处理总数量" + totalHandleCount);
            }
        }
        System.out.println("处理结束，总数量" + totalHandleCount);
    }

    private int handleSystemPrescriptionEffectiveness(boolean handleFlag, List<MedicationRecom> recoms) {
        // 2.被续方的处方ID
        Set<Long> originalRecomIds = recoms.stream().map(MedicationRecom::getId).collect(Collectors.toSet());
        Set<Long> requiredRecomIds = recoms.stream().map(MedicationRecom::getPrescriptionId).collect(Collectors.toSet());
        Set<Long> allRecomIds = new HashSet<>(originalRecomIds);
        allRecomIds.addAll(requiredRecomIds);

        // 3.判定历史处方是否符合判定条件
        List<SystemDetermineDTO> determineDTOS = getFinalSystemDetermineDTOS(recoms, allRecomIds);

        // 4.开始判定这些处方
        return batchDetermineEffectiveness(determineDTOS, handleFlag);
    }

    private int batchDetermineEffectiveness(List<SystemDetermineDTO> determineDTOS, boolean handleFlag) {
        log.info("initSystemPrescriptionEffectiveness 开始处理判定 待判定总数量={}", determineDTOS.size());
        if (CollectionUtil.isEmpty(determineDTOS)) {
            log.info("initSystemPrescriptionEffectiveness 待判定总数量为0，不需要处理,直接结束");
            return 0;
        }
        List<MedicationRecom> recoms = determineDTOS.stream().map(SystemDetermineDTO::getDeterminedMedicationRecom).collect(Collectors.toList());
        Set<String> finalSerialNumbers = recoms.stream().map(MedicationRecom::getSerialNumber).collect(Collectors.toSet());

        List<PrescriptionEffectiveness> effectivenessList = this.list(Wrappers.<PrescriptionEffectiveness>lambdaQuery()
                .in(PrescriptionEffectiveness::getSerialNumber, finalSerialNumbers)
                // .gt(PrescriptionEffectiveness::getSystemResult, 0)
                .select(PrescriptionEffectiveness::getId, PrescriptionEffectiveness::getSerialNumber));
        List<String> determinedSerialNumbers = effectivenessList.stream().map(PrescriptionEffectiveness::getSerialNumber).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(determinedSerialNumbers)) {
            finalSerialNumbers.removeAll(determinedSerialNumbers);
        }
        if (CollectionUtil.isEmpty(determineDTOS)) {
            log.info("initSystemPrescriptionEffectiveness 过滤掉被判定处方后，最终待判定总数量为0，不需要处理,直接结束");
            return 0;
        }
        log.info("initSystemPrescriptionEffectiveness 处理判定，其中已被判定数={}, 最终判定数={}", determinedSerialNumbers.size(), finalSerialNumbers.size());
        Date now = new Date();
        List<PrescriptionEffectiveness> prescriptionEffectivenessList = new ArrayList<>();
        for (SystemDetermineDTO determineDTO : determineDTOS) {
            MedicationRecom determinedRecom = determineDTO.getDeterminedMedicationRecom();
            if (!finalSerialNumbers.contains(determinedRecom.getSerialNumber())) {
                continue;
            }
            PatientMedicationSchedule schedule = determineDTO.getSchedule();
            Integer medicationCycle = determineDTO.getMedicationCycle();
            PrescriptionEffectiveness prescriptionEffectiveness = new PrescriptionEffectiveness()
                    .setPrescriptionId(determinedRecom.getId())
                    .setSerialNumber(determinedRecom.getSerialNumber())
                    .setPrescriptionType(determinedRecom.getRecomType())
                    .setPrescriptionRecomId((determinedRecom.getPrescriptionSource() != null && determinedRecom.getPrescriptionSource() == 1) ? determinedRecom.getOriginRecom() : new Long(0L))
                    .setPrescriptionRecomModified(determinedRecom.getIsModify())
                    .setMedicationScheduleId(schedule == null ? 0L : schedule.getId())
                    .setUcPatientId(determinedRecom.getUcPatientId())
                    .setUcDoctorId(determinedRecom.getUcDoctorId())
                    .setMedicationCycle(schedule == null ? medicationCycle : schedule.getMedicationCycle())
                    .setFinalResult(PresCureStatusEnum.CURE_VALID.getCode())
                    // 判定人ID和类型，系统时 都为0
                    .setDeterminedId(0L)
                    .setDeterminedType(0)
                    // 修改人ID和类型初始值为判定人
                    .setModifierId(0L)
                    .setModifierType(0)
                    .setModifiedTime(now)
                    .setOriginalSource(determineDTO.getOriginalSource())
                    .setRecomCreatedAt(determinedRecom.getCreatedAt())
                    .setDetermineBySerialNumber(determineDTO.getDetermineByMedicationRecom().getSerialNumber())
                    .setSystemResult(PresCureStatusEnum.CURE_VALID.getCode());
            prescriptionEffectivenessList.add(prescriptionEffectiveness);
        }
        if (CollectionUtil.isNotEmpty(prescriptionEffectivenessList)) {
            if (handleFlag) {
                this.saveBatch(prescriptionEffectivenessList);
                // 保存判定日志
                try {
                    logService.batchSavePrescriptionEffectivenessLog(0, prescriptionEffectivenessList, 0L, "系统", AccountTypeEnum.SYSTEM.getValue());
                } catch (Exception e) {
                    log.info("batchSavePrescriptionEffectivenessLog 保存判定日志失败：{}", prescriptionEffectivenessList, e);
                }
            }
        }
        log.info("initSystemPrescriptionEffectiveness 批量保存有效率判定, 保存数量{}", prescriptionEffectivenessList.size());
        return prescriptionEffectivenessList.size();
    }

    private List<SystemDetermineDTO> getFinalSystemDetermineDTOS(List<MedicationRecom> recoms, Set<Long> allRecomIds) {
        List<SystemDetermineDTO> finalSystemDetermineDTOS = new ArrayList<>();

        List<MedicationRecom> determinedRecoms = drMedicationRecomService.listByIds(allRecomIds);
        List<DrMedicationRecomDiagnosis> diagnosisList = drMedicationRecomDiagnosisService.listByPresIdsAndType(allRecomIds, PrescriptionConstant.PRES_ONLINE);
        List<MedicationRecomDetail> detailList = drMedicationRecomDetailService.getMedicationDetailByPresIdAndType(allRecomIds, PrescriptionConstant.PRES_ONLINE);
        List<PatientMedicationSchedule> schedules = patientMedicationScheduleService.getByPrescriptionId(allRecomIds);

        Map<Long, MedicationRecom> determinedRecomsMap = determinedRecoms.stream().collect(Collectors.toMap(MedicationRecom::getId, i -> i));
        Map<Long, List<DrMedicationRecomDiagnosis>> diagnosisMap = diagnosisList.stream().collect(Collectors.groupingBy(DrMedicationRecomDiagnosis::getRecommendId));
        Map<Long, List<MedicationRecomDetail>> detailMap = detailList.stream().collect(Collectors.groupingBy(MedicationRecomDetail::getRecommendId));
        Map<String, PatientMedicationSchedule> scheduleMap = schedules.stream().collect(Collectors.toMap(PatientMedicationSchedule::getSerialNumber, i -> i));

        Set<Long> duplicateRemovalSet = new HashSet<>();
        for (MedicationRecom determinedByRecom : recoms) {
            // 判定诊断全包含、药品全包含、用药周期范围内
            MedicationRecom determinedRecom = determinedRecomsMap.get(determinedByRecom.getPrescriptionId());
            if (determinedRecom.getStatus() != 1 || determinedRecom.getRefundStatus() == 2 || determinedRecom.getRefundStatus() == 3) {
                continue;
            }

            // 判断诊断全包含
            if (!checkDiagnosisContain(diagnosisMap, determinedByRecom, determinedRecom)) {
                continue;
            }

            // 判断药品全包含
            if (!checkSkuContain(detailMap, determinedByRecom, determinedRecom)) {
                continue;
            }

            // 判断周期
            Date minTime = null;
            Date maxTime = null;
            Integer maxMedicineCycle = 0;
            Date createdAt = determinedByRecom.getCreatedAt();
            PatientMedicationSchedule schedule = scheduleMap.get(determinedRecom.getSerialNumber());
            if (schedule != null) {
                minTime = schedule.getBeginTime();
                maxTime = DateUtil.addDays(schedule.getEndTime(), scheduleDelayDays);
                maxMedicineCycle = schedule.getMedicationCycle();
            } else {
                // 取不到用药周期的情况下  用药开始时间按处方开具时间来算  用药结束时间按15天签收来算
                minTime = determinedRecom.getCreatedAt();
                maxMedicineCycle = getMaxMedicineCycle(detailMap.get(determinedRecom.getId()), determinedRecom);
                maxTime = DateUtil.addDays(determinedRecom.getCreatedAt(), maxMedicineCycle + 15 + scheduleDelayDays);
            }
            if (createdAt.before(minTime) || createdAt.after(maxTime)) {
                log.info("systemDetermining, 购买处方开具时间不在被判定处方的用药开始到结束后7天内, 购买处方ID={}, 筛选被判定处方ID={}", determinedByRecom.getId(), determinedRecom.getId());
                continue;
            }

            if (!duplicateRemovalSet.add(determinedRecom.getId())) {
                log.info("systemDetermining, 该被判定处方有多个其他购买处方判定, 不重复处理, 购买处方ID={}, 筛选被判定处方ID={}", determinedByRecom.getId(), determinedRecom.getId());
                continue;
            }
            // 经过层层筛选满足了判定条件
            SystemDetermineDTO determineDTO = new SystemDetermineDTO()
                    .setDetermineByMedicationRecom(determinedByRecom)
                    // 此处稍微简化一点  不处理同一天开具的其他处方数据
                    .setDeterminedMedicationRecom(determinedRecom)
                    .setFinalDetermineMedicationRecoms(Collections.singletonList(determinedRecom))
                    .setOriginalSource(PrescriptionEffectivenessSourceEnum.SYSTEM_REQUIRED.getValue())
                    .setPrescriptionEffectivenessList(new ArrayList<>())
                    .setSchedule(schedule)
                    .setMedicationCycle(maxMedicineCycle);
            finalSystemDetermineDTOS.add(determineDTO);
        }
        return finalSystemDetermineDTOS;
    }

    private boolean checkSkuContain(Map<Long, List<MedicationRecomDetail>> detailMap, MedicationRecom determinedByRecom, MedicationRecom determinedRecom) {
        if (determinedByRecom.getRecomType() == MedicationRecom.RECOM_TYPE_WESTERN) {
            // 如果是西药  需要判断是否药品全包含
            List<MedicationRecomDetail> currentDetails = detailMap.get(determinedByRecom.getId());
            List<MedicationRecomDetail> determineDetails = detailMap.get(determinedRecom.getId());
            if (CollectionUtil.isEmpty(currentDetails) || CollectionUtil.isEmpty(determineDetails)) {
                log.error("数据异常，未查询到当前购买处方药品信息, 续方处方ID={},筛选被判定处方ID={}", determinedByRecom.getId(), determinedRecom.getId());
                return false;
            }
            Set<Long> currentSkuIds = currentDetails.stream().map(MedicationRecomDetail::getSkuId).collect(Collectors.toSet());
            Set<Long> determinedSkuIds = determineDetails.stream().map(MedicationRecomDetail::getSkuId).collect(Collectors.toSet());
            if (!currentSkuIds.containsAll(determinedSkuIds)) {
                log.info("systemDetermining, 购买处方药品未全包含被判定处方, 购买处方ID={}, 筛选被判定处方ID={}", determinedByRecom.getId(), determinedRecom.getId());
                return false;
            }
        }
        return true;
    }

    private boolean checkDiagnosisContain(Map<Long, List<DrMedicationRecomDiagnosis>> diagnosisMap, MedicationRecom determinedByRecom, MedicationRecom determinedRecom) {
        List<DrMedicationRecomDiagnosis> currentDiagnosis = diagnosisMap.get(determinedByRecom.getId());
        List<DrMedicationRecomDiagnosis> determinedDiagnosis = diagnosisMap.get(determinedRecom.getId());
        if (CollectionUtil.isEmpty(currentDiagnosis) || CollectionUtil.isEmpty(determinedDiagnosis)) {
            log.error("数据异常，未查询到当前购买处方诊断信息, 续方处方ID={},筛选被判定处方ID={}", determinedByRecom.getId(), determinedRecom.getId());
            return false;
        }
        Set<Long> currentDiagnosisIds = currentDiagnosis.stream().map(DrMedicationRecomDiagnosis::getDiagnosisId).collect(Collectors.toSet());
        Set<Long> determinedDiagnosisIds = determinedDiagnosis.stream().map(DrMedicationRecomDiagnosis::getDiagnosisId).collect(Collectors.toSet());
        if (!currentDiagnosisIds.containsAll(determinedDiagnosisIds)) {
            log.info("systemDetermining, 购买处方诊断未全包含被判定处方, 购买处方ID={}, 筛选被判定处方ID={}", determinedByRecom.getId(), determinedRecom.getId());
            return false;
        }
        return true;
    }

    private Integer getMaxMedicineCycle(List<MedicationRecomDetail> list, MedicationRecom recom) {
        // 中药 直接取贴数  西药取最大的用药周期
        if (recom.getRecomType() == MedicationRecom.RECOM_TYPE_CHINESE) {
            return recom.getPostsNum() == null ? 10 : recom.getPostsNum();
        }
        List<Integer> cycles = new ArrayList<>();
        for (MedicationRecomDetail detail : list) {
            Double drugCycle = detail.getDrugCycle();
            String drugCycleUnit = detail.getDrugCycleUnit();
            Double cycleDouble = RecomBizUtil.getDrugCycle(drugCycle, drugCycleUnit);
            int cycle = cycleDouble.intValue();
            cycles.add(cycle);
        }
        return Collections.max(cycles);
    }
}
