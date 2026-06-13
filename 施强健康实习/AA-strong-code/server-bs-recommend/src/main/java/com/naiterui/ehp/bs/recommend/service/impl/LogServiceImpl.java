package com.naiterui.ehp.bs.recommend.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.drstrong.health.common.constant.HealthLogConstant;
import com.drstrong.health.common.dto.prescription.ProtocolPrescriptionDTO;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.log.HealthLog;
import com.drstrong.health.common.log.LogContentDTO;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.BaseMessage;
import com.drstrong.health.common.response.prescription.ReasonablePharmacyResponse;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.utils.IdWorker;
import com.drstrong.health.common.vo.prescription.ChinesePrescriptionInfoVO;
import com.drstrong.health.common.vo.prescription.PrescriptionVO;
import com.drstrong.health.common.vo.prescription.UsageDosageVO;
import com.drstrong.health.user.api.DoctorFacade;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.naiterui.ehp.bs.recommend.bean.DrHealthPrescription;
import com.naiterui.ehp.bs.recommend.bean.DrMedicationRecomDiagnosis;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.bean.PrescriptionEffectiveness;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.constant.DiagnosisConstant;
import com.naiterui.ehp.bs.recommend.constant.PrescriptionConstant;
import com.naiterui.ehp.bs.recommend.dao.IMedicationRecomDiagnosisDao;
import com.naiterui.ehp.bs.recommend.dto.DetermineEffectivenessLogDTO;
import com.naiterui.ehp.bs.recommend.handler.MqMessageHandler;
import com.naiterui.ehp.bs.recommend.remote.plus.UcUserFacadePlus;
import com.naiterui.ehp.bs.recommend.service.IHealthPrescriptionService;
import com.naiterui.ehp.bs.recommend.service.ILogService;
import com.naiterui.ehp.bs.recommend.service.IPrescriptionService;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionInstanceRelationService;
import com.naiterui.ehp.bs.recommend.vo.health.HealthPrescriptionProductVO;
import com.naiterui.ehp.bs.recommend.vo.param.RecomParamVO;
import com.naiterui.ehp.bs.recommend.vo.recom.OnlinePrescriptionVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author zws
 * 操作日志
 */
@Service
@Slf4j
public class LogServiceImpl implements ILogService {

    @Autowired
    private UcUserFacade ucUserFacade;

    @Autowired
    private PatientFacade patientFacade;

    @Autowired
    private DoctorFacade doctorFacade;

    @Autowired
    private IHealthPrescriptionService healthPrescriptionService;

    @Autowired
    private IPrescriptionService prescriptionService;

    @Resource
    private IPrescriptionInstanceRelationService instanceRelationService;

    @Resource
    private IMedicationRecomDiagnosisDao diagnosisDao;

    @Resource
    private com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionService mainPrescriptionService;

    @Resource
    private UcUserFacadePlus ucUserFacadePlus;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    MqMessageHandler mqMessageHandler;

    @Resource
    private IPrescriptionInstanceRelationService prescriptionInstanceRelationService;

    @Value("${rocketmq.health.log.topic}")
    private String logTopic;

    @Value("${rocketmq.health.log.archives.tag}")
    private String logTag;


    @Override
    public void pushMedicationRecomLog(MedicationRecom medicationRecom) {
        log.info("处方发送记录日志,recomId:{}", medicationRecom.getId());
        PrescriptionInstanceRelation prescriptionInstanceRelation = prescriptionInstanceRelationService.queryByInstanceSn(medicationRecom.getSerialNumber());
        if (Objects.isNull(prescriptionInstanceRelation)) {
            return;
        }
        String lockKey = "RECOM_LOG" + prescriptionInstanceRelation.getInstanceSn().toString();
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(lockKey, "1");
        try {
            if (absent == null || !absent) {
                return;
            }
            redisTemplate.expire(lockKey, 5, TimeUnit.SECONDS);
            if (!cacheParentPrescription(prescriptionInstanceRelation)) {
                log.info("处方日志已发送,parentSn:{}", prescriptionInstanceRelation.getInstanceSn());
                return;
            }
            redisTemplate.opsForValue().set("PARENT_PRESCRIPTION_LOG:" + prescriptionInstanceRelation.getInstanceSn(), prescriptionInstanceRelation.getInstanceSn());
            String businessId = StrUtil.toString(medicationRecom.getId());
            String serialNumber = medicationRecom.getSerialNumber();
            PrescriptionInstanceRelation instanceRelation = instanceRelationService.queryByInstanceSn(serialNumber);
            if (ObjectUtil.isNotNull(instanceRelation)) {
                businessId = instanceRelation.getParentSn();
            }
            //1.统一为存储为ucId
            final Long patientId = medicationRecom.getPatientId();
            if (Objects.isNull(medicationRecom.getUcPatientId()) && Objects.nonNull(patientId)) {
                Result<PatientVO> patientVoResult = patientFacade.selectById(patientId);
                Ensure.that(patientVoResult.isSuccess() && Objects.nonNull(patientVoResult.getData()))
                        .isTrue().orThrowBusinessException("处方操作日志失败，查询用户失败");
                medicationRecom.setUcPatientId(patientVoResult.getData().getUcUserId());
            }
            final Long doctorId = medicationRecom.getDoctorId();
            DoctorVO doctorVo = null;
            if (Objects.isNull(medicationRecom.getUcDoctorId()) && Objects.nonNull(doctorId)) {
                Result<DoctorVO> doctorVoResult = doctorFacade.selectById(doctorId);
                doctorVo = doctorVoResult.getData();
                medicationRecom.setUcDoctorId(doctorVo.getUcUserId());
            }
            doctorVo = Optional.ofNullable(doctorVo).orElse(new DoctorVO());

            //线上处方快照
            Long id = medicationRecom.getId();
            List<Long> idList = Collections.singletonList(id);
            List<OnlinePrescriptionVO> onlinePrescriptionListByRecommendIdList = prescriptionService.getOnlinePrescriptionListByRecommendIdList(idList);
            log.info("线上处方快照:{}", onlinePrescriptionListByRecommendIdList);
            OnlinePrescriptionVO onlinePrescriptionVO = onlinePrescriptionListByRecommendIdList.stream().findFirst().orElse(null);
            List<DrMedicationRecomDiagnosis> diagnosis = diagnosisDao.getRecomDiagnosisByRecomId(id);

            Integer logType = HealthArchivesOperateTypeEnum.UNION_PRESCRIPTION_INSTANCE.getLogType();

            Integer instanceBusinessType = null;
            LogContentDTO logContentDTO = LogContentDTO.builder()
                    .ucDoctorId(medicationRecom.getUcDoctorId())
                    .logType(logType)
                    .operation(HealthLogConstant.ACTION_ISSUE + HealthLogConstant.CONTENT_PRESCRIPTION)
                    .operationType(HealthArchivesActionTypeEnum.ISSUE.getActionType())
                    .recommendType(medicationRecom.getRecomType())
                    .mainComplaint(medicationRecom.getMainComplaint())
                    .diagnosisName(medicationRecom.getDiagnosis())
                    .snapshot(JSON.toJSONString(onlinePrescriptionVO))
                    .chineseDiagnosisName(distinguishDiagnosis(diagnosis, DiagnosisConstant.CHINESE_DIAGNOSIS))
                    .westernDiagnosisName(distinguishDiagnosis(diagnosis, DiagnosisConstant.DIAGNOSIS))
                    .build();
            if (ObjectUtil.isNotNull(instanceBusinessType)) {
                logContentDTO.setInstanceBusinessType(instanceBusinessType);
            }

            HealthLog build = HealthLog.builder()
                    .source(HealthLogConstant.HEALTH_ARCHIVES)
                    .tag(logTag)
                    .businessId(businessId)
                    .objectId(medicationRecom.getUcPatientId().toString())
                    .createdById(medicationRecom.getUcDoctorId().toString())
                    .createdBy(doctorVo.getName())
                    .createdAt(new Date())
                    .uploaderType(AccountTypeEnum.DOCTOR.getValue())
                    .contentMaps(JSON.parseObject(JSON.toJSONString(logContentDTO), new TypeReference<Map<String, String>>() {
                    })).build();
            BaseMessage msg = HealthLog.getLogBaseMqMsgInstance(build);
            log.info("发送处方操作日志，日志存储，发送mq内容:{}", msg);
            mqMessageHandler.sendMsg(logTopic, logTag, msg);
        } catch (Exception e) {
            log.error("保存发送处方日志记录异常recomId:{}", medicationRecom.getId(), e);
        } finally {
            if (Boolean.TRUE.equals(redisTemplate.hasKey(lockKey))) {
                redisTemplate.delete(lockKey);
            }
        }
    }

    @Override
    public void pushHealthPrescriptionLog(DrHealthPrescription prescription) {
        //1.统一为存储为ucId
        final Long patientId = prescription.getPatientId();
        if (Objects.isNull(prescription.getUcPatientId()) && Objects.nonNull(patientId)) {
            Result<PatientVO> patientVoResult = patientFacade.selectById(patientId);
            Ensure.that(patientVoResult.isSuccess() && Objects.nonNull(patientVoResult.getData()))
                    .isTrue().orThrowBusinessException("健康辅助方操作日志失败，查询用户失败");
            prescription.setUcPatientId(patientVoResult.getData().getUcUserId());
        }
        final Long doctorId = prescription.getDoctorId();
        DoctorVO doctorVo = null;
        if (Objects.isNull(prescription.getUcDoctorId()) && Objects.nonNull(doctorId)) {
            Result<DoctorVO> doctorVoResult = doctorFacade.selectById(doctorId);
            doctorVo = doctorVoResult.getData();
            prescription.setUcDoctorId(doctorVo.getUcUserId());
        }
        doctorVo = Optional.ofNullable(doctorVo).orElse(new DoctorVO());

        //健康辅助方快照
        Long id = prescription.getId();
        List<Long> idList = Collections.singletonList(id);
        List<HealthPrescriptionProductVO> healthPrescriptionListByIdList = healthPrescriptionService.getHealthPrescriptionListByIdList(idList);
        log.info("健康辅助方快照:{}", healthPrescriptionListByIdList);
        HealthPrescriptionProductVO healthPrescriptionProductVO = healthPrescriptionListByIdList.stream().findFirst().orElse(null);

        LogContentDTO logContentDTO = LogContentDTO.builder()
                .ucDoctorId(prescription.getUcDoctorId())
                .logType(HealthArchivesOperateTypeEnum.HEALTH_PRESCRIPTION.getLogType())
                .operation(HealthLogConstant.ACTION_ISSUE + HealthLogConstant.CONTENT_HEALTH_PRESCRIPTION)
                .operationType(HealthArchivesActionTypeEnum.ISSUE.getActionType())
                .snapshot(JSON.toJSONString(healthPrescriptionProductVO))
                .build();

        HealthLog build = HealthLog.builder()
                .source(HealthLogConstant.HEALTH_ARCHIVES)
                .tag(logTag)
                .businessId(prescription.getId().toString())
                .objectId(prescription.getUcPatientId().toString())
                .createdById(prescription.getUcDoctorId().toString())
                .createdBy(doctorVo.getName())
                .createdAt(new Date())
                .uploaderType(AccountTypeEnum.DOCTOR.getValue())
                .contentMaps(JSON.parseObject(JSON.toJSONString(logContentDTO), new TypeReference<Map<String, String>>() {
                }))
                .build();
        BaseMessage msg = HealthLog.getLogBaseMqMsgInstance(build);
        log.info("发送健康辅助方操作日志，日志存储，发送mq内容:{}", msg);
        mqMessageHandler.sendMsg(logTopic, logTag, msg);
    }

    @Override
    public void pushPrescriptionPriceChangeLog(ProtocolPrescriptionDTO dto) {
        String prescriptionSn = dto.getPrescriptionSn();
        if (StrUtil.isEmpty(prescriptionSn)) {
            return;
        }
        PrescriptionVO prescriptionVO = mainPrescriptionService.queryPrescriptionDetailInfo(prescriptionSn,Boolean.FALSE);
        if (ObjectUtil.isNull(prescriptionVO) || ObjectUtil.isNull(prescriptionVO.getChinesePrescriptionInfo())) {
            return;
        }

        try {
            if (BooleanUtil.isTrue(dto.getPriceChangeUpdate()) || BooleanUtil.isTrue(dto.getIsFirstUse())) {
                UsageDosageVO usageDosage = prescriptionVO.getUsageDosage();
                ChinesePrescriptionInfoVO chinesePrescriptionInfo = prescriptionVO.getChinesePrescriptionInfo();
                Map<String, String> contentMaps = MapUtil.newHashMap(16);
                contentMaps.put("prescriptionSn", prescriptionSn);
                contentMaps.put("changeBeforePrice", BooleanUtil.isTrue(dto.getIsFirstUse()) ? String.valueOf(Optional.ofNullable(chinesePrescriptionInfo.getPrice()).orElse(BigDecimal.ZERO)) : String.valueOf(dto.getBeforePrice()));
                contentMaps.put("changeAfterPrice", BooleanUtil.isTrue(dto.getIsFirstUse()) ? String.valueOf(Optional.ofNullable(chinesePrescriptionInfo.getPrice()).orElse(BigDecimal.ZERO)) : String.valueOf(dto.getPrice()));
                contentMaps.put("cycle", String.valueOf(usageDosage.getCycle()));
                contentMaps.put("cycleUnit", usageDosage.getCycleUnit());
                contentMaps.put("createTime", DateUtil.getCurrentFormatDateTime());
                String objectId = IdWorker.get32UUID();
                HealthLog build = HealthLog.builder()
                        .source(HealthLogConstant.PRESCRIPTION_PRICE_CHANGES)
                        .tag(logTag)
                        .businessId(prescriptionSn)
                        .objectId(objectId)
                        .createdById(String.valueOf(dto.getOperatorUcId()))
                        .createdAt(DateUtil.getCurrentDate())
                        .uploaderType(AccountTypeEnum.CMS.getValue())
                        .contentMaps(contentMaps)
                        .build();
                BaseMessage msg = HealthLog.getLogBaseMqMsgInstance(build);
                log.info("协定方价格变更，日志存储，发送mq内容:{}", msg);
                mqMessageHandler.sendMsg(logTopic, logTag, msg);

                // 价格变更提醒BD,记录缓存
                List<String> erpIdList = ucUserFacadePlus.selectAllEffectiveBdErpId();
                if (CollUtil.isEmpty(erpIdList)) {
                    return;
                }
                cachePriceChange(erpIdList, prescriptionSn, objectId);
            }
        } catch (Exception e) {
            log.error("协定方价格变更日志记录失败,ProtocolPrescriptionDTO:{}", JSONObject.toJSONString(dto), e);
        }
    }

    @Override
    public void batchSavePrescriptionEffectivenessLog(Integer operationType, List<PrescriptionEffectiveness> prescriptionEffectivenessList,
                                                      Long createdById, String createdBy, Integer uploaderType) {
        if (CollectionUtil.isEmpty(prescriptionEffectivenessList)) {
            log.info("prescriptionEffectivenessList 为空");
            return;
        }
        log.info("开始处理保存判定处方操作日志, batchSavePrescriptionEffectivenessLog param={}", prescriptionEffectivenessList);
        Date now = new Date();
        for (PrescriptionEffectiveness prescriptionEffectiveness : prescriptionEffectivenessList) {
            DetermineEffectivenessLogDTO dto = BeanMapper.map(prescriptionEffectiveness, DetermineEffectivenessLogDTO.class);
            dto.setOperationType(operationType);
            HealthLog build = HealthLog.builder()
                    .source(HealthLogConstant.EFFECTIVENESS)
                    .tag(logTag)
                    .businessId(prescriptionEffectiveness.getSerialNumber())
                    .objectId(prescriptionEffectiveness.getId().toString())
                    .createdById(createdById.toString())
                    .createdBy(createdBy)
                    .createdAt(now)
                    .uploaderType(uploaderType)
                    .contentMaps(JSON.parseObject(JSON.toJSONString(dto), new TypeReference<Map<String, String>>() {
                    }))
                    .build();
            BaseMessage msg = HealthLog.getLogBaseMqMsgInstance(build);
            log.info("savePrescriptionEffectivenessLog 发送处方判定操作日志，日志存储，发送mq内容:{}", msg);
            mqMessageHandler.sendMsg(logTopic, logTag, msg);
        }
        log.info("结束处理保存判定处方操作日志, batchSavePrescriptionEffectivenessLog param={}", prescriptionEffectivenessList);
    }

    @Override
    public void saveReasonablePharmacyLog(RecomParamVO vo, List<ReasonablePharmacyResponse> result) {
        Map<String, String> contentMap = new HashMap<>();
        contentMap.put("medicindeConflict",  JSON.toJSONString(result));
        contentMap.put("doctorId", Optional.ofNullable(vo.getDoctorId()).orElse(0L).toString());
        contentMap.put("doctorName", vo.getDoctorName());
        contentMap.put("patientId", Optional.ofNullable(vo.getPatientId()).orElse(0L).toString());
        contentMap.put("patientName", vo.getPatientName());
        contentMap.put("medicineType", "westernMedicine");
        HealthLog healthLog = HealthLog.builder()
                .source(HealthLogConstant.REASONABLE_PHARMACY)
                .tag(logTag)
                .businessId(UUID.randomUUID().toString())
                .objectId(Optional.ofNullable(vo.getPatientId()).orElse(0L).toString())
                .createdById(Optional.ofNullable(vo.getDoctorId()).orElse(0L).toString())
                .createdBy(vo.getDoctorName())
                .createdAt(new Date())
                .uploaderType(AccountTypeEnum.DOCTOR.getValue())
                .contentMaps(contentMap)
                .build();
        BaseMessage msg = HealthLog.getLogBaseMqMsgInstance(healthLog);
        log.info("合理用药操作日志，msg:{}",  msg);
        mqMessageHandler.sendMsg(logTopic, logTag, msg);
    }

    private List<String> distinguishDiagnosis(List<DrMedicationRecomDiagnosis> diagnosis, Integer diagnosisType) {
        if (CollUtil.isEmpty(diagnosis)) {
            return Collections.EMPTY_LIST;
        }
        return diagnosis.stream().filter(d -> ObjectUtil.equals(diagnosisType, d.getDiagnosisType())).map(DrMedicationRecomDiagnosis::getName).collect(Collectors.toList());
    }

    private void cachePriceChange(List<String> erpIdList, String prescriptionSn, String objectId) {
        log.info("处方价格更新放入缓存prescriptionSn:{}, objectId:{}", prescriptionSn, objectId);
        ConcurrentHashMap<String, byte[]> keyValueMap = MapUtil.newConcurrentHashMap(erpIdList.size() * 2);
        erpIdList.parallelStream().forEach(erpId -> {
            String prescriptionPriceChange = RedisKeyGenerator.genBdPriceChangeRemindKey(erpId, prescriptionSn, objectId);
            String hasPriceChange = RedisKeyGenerator.genBdPriceChangeRemindKey(erpId, prescriptionSn, null);
            keyValueMap.put(prescriptionPriceChange, "1".getBytes());
            keyValueMap.put(hasPriceChange, "1".getBytes());
        });
        redisTemplate.executePipelined((RedisCallback<Object>) connection -> {
            connection.openPipeline();
            keyValueMap.forEach((key, value) -> {
                connection.set(key.getBytes(), value);
                // 设置30天过期时间
                connection.expire(key.getBytes(), PrescriptionConstant.PRICE_CHANGE_CACHE_TIME);
            });
            connection.closePipeline();
            return null;
        });
    }

    private Boolean cacheParentPrescription(PrescriptionInstanceRelation prescriptionInstanceRelation) {
        if (Objects.isNull(prescriptionInstanceRelation)) {
            return Boolean.FALSE;
        }
        Object obj = redisTemplate.opsForValue().get("PARENT_PRESCRIPTION_LOG:" + prescriptionInstanceRelation.getInstanceSn());
        return Objects.isNull(obj);
    }
}
