package com.naiterui.ehp.bs.recommend.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.drstrong.health.common.constant.PrescriptionConstant;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.naiterui.ehp.bp.domain.activity.ActivityRecord;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.bean.*;
import com.naiterui.ehp.bs.recommend.bean.mongo.AssistDrugRemind;
import com.naiterui.ehp.bs.recommend.bo.RelationPrescriptionBO;
import com.naiterui.ehp.bs.recommend.controller.v2.vo.LastRecomServiceVO;
import com.naiterui.ehp.bs.recommend.controller.v2.vo.ProtocolPrescriptionDTO;
import com.naiterui.ehp.bs.recommend.controller.v2.vo.SendRecommendCheckRequest;
import com.naiterui.ehp.bs.recommend.enums.OutRecommendTypeEnum;
import com.naiterui.ehp.bs.recommend.enums.RecommendBuyMedicineStatusDisplayEnum;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.mapper.PrescriptionRecommendMapper;
import com.naiterui.ehp.bs.recommend.remote.IEmrFeignClient;
import com.naiterui.ehp.bs.recommend.repository.mongo.IAssistDrugRemindRepository;
import com.naiterui.ehp.bs.recommend.service.*;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionBusinessRelationService;
import com.naiterui.ehp.bs.recommend.util.PrescriptionActivityFlagUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class PrescriptionV2ServiceImpl implements IPrescriptionV2Service {

    private static final Logger LOGGER = LoggerFactory.getLogger(PrescriptionV2ServiceImpl.class);

    @Autowired
    private IHealthPrescriptionService healthPrescriptionService;

    @Autowired
    private IDrMedicationRecomService drMedicationRecomService;

    @Autowired
    private IDrMedicationRecomOfflineService drMedicationRecomOfflineService;

    @Autowired
    private PatientFacade patientFacade;

    @Autowired
    private DoctorFacade doctorFacade;

    @Autowired
    private IActivityRecordService activityService;

    @Autowired
    private IActivityPresRelationService activityPresRelationService;

    @Autowired
    private IAssistDrugRemindRepository iAssistDrugRemindRepository;

    @Autowired
    private IEmrFeignClient emrFeignClient;

    @Resource
    private IPrescriptionRecommendService prescriptionRecommendService;

    @Resource
    private IPrescriptionBusinessRelationService prescriptionBusinessRelationService;

    @Override
    public Integer getIsDrugArchiveByDoctorPatientId(Long doctorId, Long patientId) {
        /*List<AssistDrugRemind> drugRemindList = iAssistDrugRemindRepository.findAllByDoctorIdAndPatientId(doctorId, patientId);
        if (CollectionUtils.isEmpty(drugRemindList)) {
            return YesNoEnum.NO.getValue();
        }
        for (AssistDrugRemind assistDrugRemind : drugRemindList) {
            if (assistDrugRemind.getDueAt() != null) {
                return YesNoEnum.YES.getValue();
            }
        }
        return YesNoEnum.NO.getValue();*/

        // 判断患者的线上处方是否建档，不再去查询是否有用药到期时间。
        // 新逻辑：该医生是否给患者发送过审核通过的处方
        MedicationRecom medicationRecom = drMedicationRecomService.getLastPassedMedicationRecomByDoctorPatientId(doctorId, patientId);
        if (Objects.nonNull(medicationRecom)) {
            return YesNoEnum.YES.getValue();
        }
        return YesNoEnum.NO.getValue();
    }

    @Override
    public Map<String, Long> batchGetDoctorPatientArchiveMapByDoctorIdAndPatientIds(Long doctorId, Set<Long> patientIds) {
        if (doctorId == null || CollectionUtils.isEmpty(patientIds)) {
            log.warn("batchGetDoctorPatientArchiveMapByDoctorIdAndPatientIds 参数为空, doctorId={}, patientIds={}", doctorId, patientIds);
            return new HashMap<>();
        }

        // 获取线上处方医患是否建档
        Map<String, Long> onlineArchiveMap = batchGetIsRecomArchiveByDoctorIdAndPatientIds(doctorId, patientIds);

        // 获取线下病历医患是否建档
        Map<String, Long> offlineArchiveMap = emrFeignClient.batchGetIsPatientDiseaseArchiveByDoctorIdAndPatientIds(doctorId, patientIds);

        // 线上处方或线下病历其中有一个建档就算是建档了
        if (Objects.nonNull(offlineArchiveMap)) {
            onlineArchiveMap.putAll(offlineArchiveMap);
        }
        return onlineArchiveMap;
    }

    @Override
    public Integer getDoctorPatientArchiveByUcId(Long ucDoctorId, Long ucPatientId) {
        if (ucDoctorId == null || ucPatientId == null) {
            log.warn("batchGetDoctorPatientArchiveByUcId 参数为空 , ucDoctorId={},ucPatientId={}", ucDoctorId, ucPatientId);
            return YesNoEnum.YES.getValue();
        }
        // 获取线上处方医患是否建档
        MedicationRecom medicationRecom = drMedicationRecomService.getLastMedicationRecomByUcDoctorPatientId(ucDoctorId, ucPatientId);
        if (Objects.nonNull(medicationRecom)){
            log.info("线上处方已建档 , ucDoctorId={},ucPatientId={}", ucDoctorId, ucPatientId);
            return YesNoEnum.YES.getValue();
        }
        //线上处方未建档则判断病历是否建档
        Integer archive = emrFeignClient.getIsPatientDiseaseArchiveByUcDoctorPatientId(ucDoctorId, ucPatientId);
        log.info("线上病历建档结果：{},ucDoctorId={},ucPatientId={}", archive, ucDoctorId, ucPatientId);
        return archive;
    }

    private String generateDoctorIdPatientIdKey(MedicationRecom medicationRecom){
        return String.format("%s_%s", medicationRecom.getDoctorId(), medicationRecom.getPatientId());
    }

    private Map<String, Long> batchGetIsRecomArchiveByDoctorIdAndPatientIds(Long doctorId, Set<Long> patientIds){
        List<MedicationRecom> medicationRecoms = drMedicationRecomService.batchGetPassedMedicationRecomByDoctorIdAndPatientIds(doctorId, patientIds);
        if (CollectionUtils.isEmpty(medicationRecoms)) {
            return new HashMap<>();
        }
        return medicationRecoms.stream().collect(Collectors.groupingBy(this::generateDoctorIdPatientIdKey, Collectors.counting()));
    }
    @Override
    public LastRecomServiceVO getDoctorPatientLastRecomService(Long doctorId, Long patientId) {
        List<LastRecomServiceVO> voList = new ArrayList<>();

        // 获取医患姓名
        Result<DoctorVO> doctorVOResult = doctorFacade.selectById(doctorId);
        String doctorName = Optional.ofNullable(doctorVOResult).map(Result::getData).map(DoctorVO::getName).orElse("");
        String patientName = getPatientNameByPatientId(patientId);

        // 获取最新的线下处方,并且该线下处方必须是销售可见的
        DrMedicationRecomOffline medicationRecomOffline = drMedicationRecomOfflineService.getLastRecomByDoctorPatientId(doctorId, patientId);
        buildLastRecomServiceVOListWithDrMedicationRecomOffline(medicationRecomOffline, voList, doctorName, patientName);

        // 获取最新的处方，包括西中医处方
        MedicationRecom medicationRecom = drMedicationRecomService.getLastPassedMedicationRecomByDoctorPatientId(doctorId, patientId);
        buildLastRecomServiceVOListWithMedicationRecom(medicationRecom, voList, doctorName, patientName);

        // 获取最新的健康辅助方
        DrHealthPrescription healthPrescription = healthPrescriptionService.getLastHealthPrescriptionByDoctorPatientId(doctorId, patientId);
        buildLastRecomServiceVOListWithDrHealthPrescription(healthPrescription, voList);

        if (CollectionUtils.isEmpty(voList)) {
            return null;
        }
        // 新中取新，获取以上最新的【线下处方/线上处方/健康辅助方】中最新的一个
        List<LastRecomServiceVO> collect = voList.stream().sorted(Comparator.comparing(LastRecomServiceVO::getCreatedAt).reversed()).collect(Collectors.toList());
        return collect.get(0);
    }

    @Override
    public List<Long> getPatientIdArchiveListByDoctorId(Long doctorId) {
        // 根据医生id获取建档的线上患者id
        List<Long> onlinePatientIdArchiveList = drMedicationRecomService.getOnlinePatientIdArchiveListByDoctorId(doctorId);
        log.info("线上患者建档id：{}", onlinePatientIdArchiveList);
        //根据医生id获取建档的线下患者id
        List<Long> offlinePatientIdArchiveList = drMedicationRecomOfflineService.getOfflinePatientIdArchiveListByDoctorId(doctorId);
        log.info("线下患者建档id：{}", offlinePatientIdArchiveList);
        List<Long> patientIdArchiveList = new ArrayList<>();
        patientIdArchiveList.addAll(onlinePatientIdArchiveList);
        patientIdArchiveList.addAll(offlinePatientIdArchiveList);
        return patientIdArchiveList;
    }

    @Override
    public Integer getIsDrugArchiveByUcDoctorPatientId(Long ucDoctorId, Long ucPatientId) {
        // 判断患者的线上处方是否建档，不再去查询是否有用药到期时间。
        // 新逻辑：该医生是否给患者发送过审核通过的处方
        MedicationRecom medicationRecom = drMedicationRecomService.getLastPassedMedicationRecomByUcDoctorPatientId(ucDoctorId, ucPatientId);
        if (Objects.nonNull(medicationRecom)) {
            return YesNoEnum.YES.getValue();
        }
        return YesNoEnum.NO.getValue();
    }

    @Override
    public Integer getIsDrugArchiveByUcDoctorPatientIdBusinessTime(Long ucDoctorId, Long ucPatientId, Long businessTimeTimeStamp) {
        // 业务时间到现在该医生是否给患者发送过审核通过的处方
        MedicationRecom medicationRecom = drMedicationRecomService.getLastPassedMedicationRecomByUcDoctorPatientIdBusinessTime(ucDoctorId, ucPatientId, new Date(businessTimeTimeStamp));
        if (Objects.nonNull(medicationRecom)) {
            return YesNoEnum.YES.getValue();
        }
        return YesNoEnum.NO.getValue();
    }

    @Override
    public void check(SendRecommendCheckRequest request) {
        Ensure.that(request).isNotNull().orThrowBusinessException("参数异常");
        Long recommendId = request.getRecommendId();
        List<PrescriptionRecom> prescriptionRecoms = prescriptionRecommendService.selectListIdList(Collections.singletonList(recommendId));

        if (CollUtil.isEmpty(prescriptionRecoms)) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR, "推荐处方不存在");
        }

        PrescriptionRecom prescriptionRecom = prescriptionRecoms.get(0);

        List<PrescriptionRecomDetail> detailsByRecomId = prescriptionRecommendService.getDetailsByRecomId(recommendId);

        // 西药集合
        if (CollUtil.isNotEmpty(detailsByRecomId)) {
            String codeInDb = detailsByRecomId.stream().sorted(Comparator.comparing(PrescriptionRecomDetail::getMedicineId)).map(x -> String.format("%s-%s-%s-%s", x.getMedicineId(), x.getMedicineNum(), x.getMedicineCycle(), x.getMedicineCycleUnit())).collect(Collectors.joining(";"));
            String westCode = request.getWestCode();
            log.info("codeInDb:{}, westCode:{}", codeInDb, westCode);
            if (!codeInDb.equalsIgnoreCase(westCode)) {
                throw new BusinessException(20240327, "推荐处方已更新，请重新确认处方信息");
            }
        }

        // 协定方集合
        List<RelationPrescriptionBO> relationPrescriptionBOS = prescriptionBusinessRelationService.queryRecommendPrescriptionRelationPrescription(prescriptionRecom.getPrescriptionSn());
        if (CollUtil.isNotEmpty(relationPrescriptionBOS)) {
            String codeInDb = relationPrescriptionBOS.stream().sorted(Comparator.comparing(RelationPrescriptionBO::getPrescriptionSn)).map(x -> String.format("%s-%s", x.getPrescriptionSn(), x.getRelationNum())).collect(Collectors.joining(";"));
            if (!codeInDb.equalsIgnoreCase(request.getProtocolCode())) {
                throw new BusinessException(20240327, "推荐处方已更新，请重新确认处方信息");
            }
        }
    }

    private String getPatientNameByPatientId(Long patientId){
        Result<PatientVO> patientVOResult = patientFacade.selectById(patientId);
        if (patientVOResult == null || !patientVOResult.isSuccess()) {
            return "";
        }
        PatientVO patientVO = patientVOResult.getData();
        if (patientVO == null) {
            return "";
        }
        return StringUtils.isEmpty(patientVO.getName()) ? patientVO.getNickName() : patientVO.getName();
    }
    private void buildLastRecomServiceVOListWithDrMedicationRecomOffline(DrMedicationRecomOffline entity,
                                                                         List<LastRecomServiceVO> voList,
                                                                         String doctorName,
                                                                         String patientName) {
        if (entity == null) {
            return;
        }
        LastRecomServiceVO vo = new LastRecomServiceVO();
        BeanUtils.copyProperties(entity, vo);
        vo.setId(entity.getId());
        vo.setType(OutRecommendTypeEnum.OFFLINE.getValue());
        vo.setDoctorName(doctorName);
        vo.setPatientName(patientName);

        // 线下处方不展示临观标志
        vo.setActivityFlagDesc(StringUtils.EMPTY);

        voList.add(vo);
    }

    private void buildLastRecomServiceVOListWithMedicationRecom(MedicationRecom entity,
                                                                List<LastRecomServiceVO> voList,
                                                                String doctorName,
                                                                String patientName) {
        if (entity == null) {
            return;
        }
        LastRecomServiceVO vo = new LastRecomServiceVO();
        BeanUtils.copyProperties(entity, vo);
        vo.setId(entity.getId());
        if (Objects.equals(MedicationRecom.RECOM_TYPE_WESTERN, entity.getRecomType())) {
            vo.setType(OutRecommendTypeEnum.WESTERN.getValue());
        }else {
            vo.setType(OutRecommendTypeEnum.CHINESE.getValue());
        }
        vo.setDoctorName(doctorName);
        vo.setPatientName(patientName);

        //已购、未购状态
        vo.setBuyStatus(RecommendBuyMedicineStatusDisplayEnum.getDisplayCodeByCodeAndExpireDate(entity.getStatus(), entity.getExpireAt()));
        //售后状态
        vo.setPostsaleStatus(entity.getRefundStatus().intValue() > 0 ? YesNoEnum.YES.getValue() : YesNoEnum.NO.getValue());

        //临观标志
        Integer prescriptionSource = entity.getPrescriptionSource();
        Integer modifyFlag = entity.getIsModify();
        vo.setModify(modifyFlag);
        vo.setPrescriptionSource(prescriptionSource);
        // 查询是否为临观
        ActivityPresRelation activityPresRelation = activityPresRelationService.getRelationByPresIdAndType(entity.getId(), PrescriptionConstant.PRES_ONLINE);
        Integer activityFlag = Objects.isNull(activityPresRelation) ? null : activityPresRelation.getActivityFlag();
        // 查询临观处方的活动记录
        ActivityRecord activityRecord = activityService.getActivityBySerialNumber(entity.getSerialNumber());
        Integer cureStatus = Objects.isNull(activityRecord) ? null : activityRecord.getCureStatus();
        Integer accountStatus = Objects.isNull(activityRecord) ? null : activityRecord.getAccountStatus();
        vo.setActivityFlagDesc(PrescriptionActivityFlagUtil.getActivityFlagDescForOnlineRecom(activityFlag, prescriptionSource, modifyFlag, cureStatus, accountStatus));
        if (activityRecord != null) {
            vo.setAccountStatus(accountStatus);
            vo.setCureStatus(cureStatus);
        }

        voList.add(vo);
    }

    private void buildLastRecomServiceVOListWithDrHealthPrescription(DrHealthPrescription entity, List<LastRecomServiceVO> voList){
        if (entity == null) {
            return;
        }
        LastRecomServiceVO vo = new LastRecomServiceVO();
        BeanUtils.copyProperties(entity, vo);
        vo.setId(entity.getId());
        vo.setType(OutRecommendTypeEnum.HEALTH.getValue());
        // 设置已购、未购状态
        vo.setBuyStatus(RecommendBuyMedicineStatusDisplayEnum.getDisplayCodeByCode(entity.getStatus()));
        voList.add(vo);
    }
}
