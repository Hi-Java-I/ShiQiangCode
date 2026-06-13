package com.drstrong.health.datasync.service.disease;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drstrong.health.assistant.cycle.enums.DiseaseCourseCycleBusinessTypeEnum;
import com.drstrong.health.assistant.cycle.msg.CyclePrescriptionInfoMsg;
import com.drstrong.health.assistant.cycle.msg.MedicalRecordsInfoMsg;
import com.drstrong.health.assistant.cycle.msg.StartDiseaseCourseCycleMqMsg;
import com.drstrong.health.assistant.enums.CycleStatusEnum;
import com.drstrong.health.common.dto.emr.PatientDiseaseDTO;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.datasync.dao.mybatis.ehp.DiseaseCourseCycleMapper;
import com.drstrong.health.datasync.dao.mybatis.ehp.DrMedicationRecomMapper;
import com.drstrong.health.datasync.model.dto.DiseaseCourseCycleEventDto;
import com.drstrong.health.datasync.model.ehp.entity.DiseaseCourseCycleEntity;
import com.drstrong.health.datasync.model.ehp.entity.DrMedicationRecomDto;
import com.drstrong.health.datasync.model.ehp.entity.EffectiveScanDto;
import com.drstrong.health.datasync.model.requests.DiseaseCourseCycleInitRequest;
import com.drstrong.health.datasync.service.disease.factory.DiseaseCourseCycleTraceFactory;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author liuqiuyi
 * @date 2024/11/19 15:53
 */
@Slf4j
@Service
public class DiseaseCourseCycleService {

    private static final LocalDateTime DEFAULT_DATE_TIME = LocalDateTimeUtil.parse("1970-01-01 08:00:00", "yyyy-MM-dd HH:mm:ss");

    @Resource
    DrMedicationRecomMapper drMedicationRecomMapper;

    @Autowired
    @Qualifier("mongoEmrTemplate")
    private MongoTemplate mongoEmrTemplate;

    @Resource
    DiseaseCourseCycleMapper diseaseCourseCycleMapper;

    @Resource
    DiseaseCourseCycleTraceFactory diseaseCourseCycleTraceFactory;

    /**
     * 医患全病程数据初始化
     *
     * @param diseaseCourseCycleInitRequest
     * @author liuqiuyi
     * @date 2024/11/19 10:28
     */
    public void diseaseCourseCycleInit(DiseaseCourseCycleInitRequest diseaseCourseCycleInitRequest) {
        log.info("开始初始化全病程周期的数据，参数为：{}", JSONUtil.toJsonStr(diseaseCourseCycleInitRequest));
        // 1.获取需要开启全病程周期的医患数据
        List<StartDiseaseCourseCycleMqMsg> startDiseaseCourseCycleMqMsgList = queryRecommendInfoByDate(diseaseCourseCycleInitRequest);
        if (CollectionUtil.isEmpty(startDiseaseCourseCycleMqMsgList)) {
            log.warn("未找到需要开启全病程周期的医患信息，不处理");
            return;
        }
        // 2.循环开启医患全病程周期
        DiseaseCourseCycleService diseaseCourseCycleService = SpringUtil.getBean(DiseaseCourseCycleService.class);
        startDiseaseCourseCycleMqMsgList.forEach(startDiseaseCourseCycleMqMsg -> {
            // 2.1 查询业务发生时间点，医生绑定的BD信息
            Long bdId = drMedicationRecomMapper.getBusinessIdByDoctorIdAndCreatedAt(startDiseaseCourseCycleMqMsg.getDoctorId(), LocalDateTimeUtil.of(startDiseaseCourseCycleMqMsg.getBusinessTime()));
            if (Objects.isNull(bdId)) {
                log.warn("未查询到指定时间医生绑定的BD信息，医生id为：{}，查询时间为：{}", startDiseaseCourseCycleMqMsg.getUcDoctorId(), startDiseaseCourseCycleMqMsg.getBusinessTime());
            }
            startDiseaseCourseCycleMqMsg.setBdId(bdId);
            // 2.3 开启医患全病程周期
            Long startCycleId = diseaseCourseCycleService.startCycle(startDiseaseCourseCycleMqMsg);
            if (Objects.nonNull(startCycleId)) {
                log.info("当前医患的全病程周期已经开启完成，周期id为：{},业务来源为：{}", startCycleId, startDiseaseCourseCycleMqMsg.getBusinessSourceId());
            }
        });
        log.info("已完成全病程周期的数据初始化，请求的参数为：{}，共处理了 {} 条数据", JSONUtil.toJsonStr(diseaseCourseCycleInitRequest), startDiseaseCourseCycleMqMsgList.size());
    }

    /**
     * 查询需要开启全病程周期的医患
     *
     * @author liuqiuyi
     * @date 2024/11/19 11:57
     */
    private List<StartDiseaseCourseCycleMqMsg> queryRecommendInfoByDate(DiseaseCourseCycleInitRequest diseaseCourseCycleInitRequest) {
        // 1.根据指定的日期，查询中西药处方信息
        List<DrMedicationRecomDto> medicationRecomDtoList = drMedicationRecomMapper.selectMedicationRecomByDateRange(diseaseCourseCycleInitRequest.getStartTime(), diseaseCourseCycleInitRequest.getEndTime(),
                diseaseCourseCycleInitRequest.getUcDoctorId(), diseaseCourseCycleInitRequest.getUcPatientId());
        // 2.根据指定的日期，查询补充诊疗记录的信息
        List<PatientDiseaseDTO> patientDiseaseDTOList = queryPatientDiseaseDtoList(diseaseCourseCycleInitRequest);
        // 3.按照医患去重，如果同一天且有冲突，取当天首次的一个业务行为
        Map<String, StartDiseaseCourseCycleMqMsg> uniqueKeyBusinessTimeMap = Maps.newHashMapWithExpectedSize(medicationRecomDtoList.size());
        medicationRecomDtoList.forEach(drMedicationRecomDto -> {
            String uniqueKey = buildUniqueKey(drMedicationRecomDto.getUcDoctorId(), drMedicationRecomDto.getUcPatientId(), drMedicationRecomDto.getCreatedAt());
            if (!uniqueKeyBusinessTimeMap.containsKey(uniqueKey)) {
                StartDiseaseCourseCycleMqMsg startDiseaseCourseCycleMqMsg = buildStartDiseaseCourseCycleMqMsg(drMedicationRecomDto);
                uniqueKeyBusinessTimeMap.put(uniqueKey, startDiseaseCourseCycleMqMsg);
                return;
            }
            // 同一天的需要取当天首次的业务行为
            Date businessTime = uniqueKeyBusinessTimeMap.get(uniqueKey).getBusinessTime();
            Date recommendCreateTime = drMedicationRecomDto.getCreatedAt();
            if (recommendCreateTime.before(businessTime)) {
                StartDiseaseCourseCycleMqMsg startDiseaseCourseCycleMqMsg = buildStartDiseaseCourseCycleMqMsg(drMedicationRecomDto);
                uniqueKeyBusinessTimeMap.put(uniqueKey, startDiseaseCourseCycleMqMsg);
            }
        });

        patientDiseaseDTOList.forEach(patientDiseaseDTO -> {
            String uniqueKey = buildUniqueKey(patientDiseaseDTO.getUcDoctorId(), patientDiseaseDTO.getUcPatientId(), patientDiseaseDTO.getCreateAt());
            if (!uniqueKeyBusinessTimeMap.containsKey(uniqueKey)) {
                StartDiseaseCourseCycleMqMsg startDiseaseCourseCycleMqMsg = buildStartDiseaseCourseCycleMqMsg(patientDiseaseDTO);
                uniqueKeyBusinessTimeMap.put(uniqueKey, startDiseaseCourseCycleMqMsg);
                return;
            }
            Date businessTime = uniqueKeyBusinessTimeMap.get(uniqueKey).getBusinessTime();
            Date patientDiseaseTime = patientDiseaseDTO.getCreateAt();
            // 同一天的需要取当天首次的业务行为
            if (patientDiseaseTime.before(businessTime)) {
                StartDiseaseCourseCycleMqMsg startDiseaseCourseCycleMqMsg = buildStartDiseaseCourseCycleMqMsg(patientDiseaseDTO);
                uniqueKeyBusinessTimeMap.put(uniqueKey, startDiseaseCourseCycleMqMsg);
            }
        });
        // 按照业务发生时间正序
        return uniqueKeyBusinessTimeMap.values().stream().sorted(Comparator.comparing(StartDiseaseCourseCycleMqMsg::getBusinessTime)).collect(Collectors.toList());
    }

    private List<PatientDiseaseDTO> queryPatientDiseaseDtoList(DiseaseCourseCycleInitRequest diseaseCourseCycleInitRequest) {
        Query query = new Query();
        Criteria criteria = Criteria.where("createAt")
                .gte(DateUtil.parseLocalDateTime(diseaseCourseCycleInitRequest.getStartTime()))
                .lte(DateUtil.parseLocalDateTime(diseaseCourseCycleInitRequest.getEndTime()));
        if (Objects.nonNull(diseaseCourseCycleInitRequest.getUcDoctorId())) {
            criteria.and("ucDoctorId").is(diseaseCourseCycleInitRequest.getUcDoctorId());
        }
        if (Objects.nonNull(diseaseCourseCycleInitRequest.getUcPatientId())) {
            criteria.and("ucPatientId").is(diseaseCourseCycleInitRequest.getUcPatientId());
        }
        query.addCriteria(criteria);
        query.fields().include("ucDoctorId").include("ucPatientId").include("createAt").include("doctorId").include("patientId");
        query.with(Sort.by(Sort.Direction.ASC, "_id"));
        return mongoEmrTemplate.find(query, PatientDiseaseDTO.class, "patient_disease");
    }

    /**
     * 获取唯一key
     * <p/> 医生id + 患者id + 创建时间
     *
     * @author liuqiuyi
     * @date 2024/11/20 16:24
     */
    private String buildUniqueKey(Long ucDoctorId, Long ucPatient, Date createTime) {
        String format = DateUtil.format(createTime, DateUtils.YYYY_MM_DD);
        return ucDoctorId + "_" + ucPatient + "_" + format;
    }

    private StartDiseaseCourseCycleMqMsg buildStartDiseaseCourseCycleMqMsg(PatientDiseaseDTO patientDiseaseDTO) {
        MedicalRecordsInfoMsg medicalRecordsInfoMsg = MedicalRecordsInfoMsg.builder().medicalRecordsId(patientDiseaseDTO.getId()).build();

        return StartDiseaseCourseCycleMqMsg.builder()
                .ucDoctorId(patientDiseaseDTO.getUcDoctorId())
                .doctorId(patientDiseaseDTO.getDoctorId())
                .ucPatientId(patientDiseaseDTO.getUcPatientId())
                .patientId(patientDiseaseDTO.getPatientId())
                .businessType(DiseaseCourseCycleBusinessTypeEnum.START_NEW_CYCLE.getCode())
                .businessTime(DateUtil.beginOfSecond(patientDiseaseDTO.getCreateAt()))
                .medicalRecordsInfoMsg(medicalRecordsInfoMsg)
                .build();
    }

    private StartDiseaseCourseCycleMqMsg buildStartDiseaseCourseCycleMqMsg(DrMedicationRecomDto drMedicationRecomDto) {
        CyclePrescriptionInfoMsg cyclePrescriptionInfoMsg = CyclePrescriptionInfoMsg.builder()
                .recommendId(drMedicationRecomDto.getRecommendId())
                .serialNumber(drMedicationRecomDto.getSerialNumber())
                .prescriptionTypeId(drMedicationRecomDto.getRecomType())
                .build();

        return StartDiseaseCourseCycleMqMsg.builder()
                .ucDoctorId(drMedicationRecomDto.getUcDoctorId())
                .doctorId(drMedicationRecomDto.getDoctorId())
                .ucPatientId(drMedicationRecomDto.getUcPatientId())
                .patientId(drMedicationRecomDto.getPatientId())
                .businessType(DiseaseCourseCycleBusinessTypeEnum.START_NEW_CYCLE.getCode())
                .businessTime((drMedicationRecomDto.getCreatedAt()))
                .cyclePrescriptionInfoMsg(cyclePrescriptionInfoMsg)
                .build();
    }

    public DiseaseCourseCycleEntity queryEffectiveCycle(Long ucPatientId, Long ucDoctorId) {
        if (Objects.isNull(ucDoctorId) || Objects.isNull(ucPatientId)) {
            throw new BusinessException("参数不能为空");
        }
        LambdaQueryWrapper<DiseaseCourseCycleEntity> lambdaQueryWrapper = new LambdaQueryWrapper<DiseaseCourseCycleEntity>().eq(DiseaseCourseCycleEntity::getDelFlag, 0)
                .eq(DiseaseCourseCycleEntity::getUcPatientId, ucPatientId)
                .eq(DiseaseCourseCycleEntity::getUcDoctorId, ucDoctorId)
                .eq(DiseaseCourseCycleEntity::getCycleStatus, CycleStatusEnum.IN_PROGRESS.getCode())
                .orderByDesc(DiseaseCourseCycleEntity::getId)
                .last("limit 1");
        return diseaseCourseCycleMapper.selectOne(lambdaQueryWrapper);
    }

    /**
     * 开始全病程周期
     *
     * @param startDiseaseCourseCycleMqMsg 开启全病程周期参数
     * @author liuqiuyi
     * @date 2024/11/13 15:19
     */
    @Transactional(rollbackFor = Exception.class)
    public Long startCycle(StartDiseaseCourseCycleMqMsg startDiseaseCourseCycleMqMsg) {
        // 1.查询是否已经存在全病程周期,如果已存在且属于同一天,不处理
        DiseaseCourseCycleEntity oldDiseaseCourseCycleEntity = queryEffectiveCycle(startDiseaseCourseCycleMqMsg.getUcPatientId(), startDiseaseCourseCycleMqMsg.getUcDoctorId());
        if (ObjectUtil.isNotNull(oldDiseaseCourseCycleEntity)) {
            if (DateUtil.isSameDay(oldDiseaseCourseCycleEntity.getCycleStartTime(), startDiseaseCourseCycleMqMsg.getBusinessTime())) {
                log.warn("当前医患已存在正在进行中的全病程周期,不处理,进行中的全病程周期为:{}", oldDiseaseCourseCycleEntity.getId());
                return null;
            }
            // 关闭老的全病程周期
            oldDiseaseCourseCycleEntity.setCycleEndTime(startDiseaseCourseCycleMqMsg.getBusinessTime())
                    .setCycleStatus(CycleStatusEnum.COMPLETED.getCode())
                    .setChangedBy(startDiseaseCourseCycleMqMsg.getUcPatientId());
            int i = diseaseCourseCycleMapper.updateById(oldDiseaseCourseCycleEntity);
            Assert.isTrue(i > 0, () -> new BusinessException("更新老的全病程周期状态失败"));
        }
        // 2.开启新的全病程周期
        DiseaseCourseCycleEntity diseaseCourseCycle = DiseaseCourseCycleEntity.builder()
                .ucPatientId(startDiseaseCourseCycleMqMsg.getUcPatientId())
                .ucDoctorId(startDiseaseCourseCycleMqMsg.getUcDoctorId())
                .patientId(startDiseaseCourseCycleMqMsg.getPatientId())
                .doctorId(startDiseaseCourseCycleMqMsg.getDoctorId())
                .bdId(startDiseaseCourseCycleMqMsg.getBdId())
                .cycleStatus(CycleStatusEnum.IN_PROGRESS.getCode())
                .cycleStartTime(startDiseaseCourseCycleMqMsg.getBusinessTime())
                .createdAt(startDiseaseCourseCycleMqMsg.getBusinessTime())
                .createdBy(startDiseaseCourseCycleMqMsg.getUcPatientId())
                .build();
        diseaseCourseCycleMapper.insert(diseaseCourseCycle);
        // 3.写入埋点
        sendStartDiseaseCourseCycleEvent(startDiseaseCourseCycleMqMsg, diseaseCourseCycle.getId());
        return diseaseCourseCycle.getId();
    }

    /**
     * 开启全病程周期接入埋点
     *
     * @author liuqiuyi
     * @date 2024/11/18 17:43
     */
    private void sendStartDiseaseCourseCycleEvent(StartDiseaseCourseCycleMqMsg startDiseaseCourseCycleMqMsg, Long newDiseaseCourseCycleId) {
        DiseaseCourseCycleEventDto diseaseCourseCycleEventDto = DiseaseCourseCycleEventDto.builder()
                .ucDoctorId(startDiseaseCourseCycleMqMsg.getUcDoctorId())
                .ucPatientId(startDiseaseCourseCycleMqMsg.getUcPatientId())
                .diseaseCourseCycleId(newDiseaseCourseCycleId)
                .businessSourceId(startDiseaseCourseCycleMqMsg.getBusinessSourceId())
                .courseCycleBusinessTypeEnum(DiseaseCourseCycleBusinessTypeEnum.START_NEW_CYCLE)
                .businessTime(LocalDateTimeUtil.of(startDiseaseCourseCycleMqMsg.getBusinessTime()))
                .build();

        String cycleBusinessDetailInfo = JSONUtil.createObj()
                .set("oldDiseaseCourseCycleId", null)
                .set("newDiseaseCourseCycleId", newDiseaseCourseCycleId)
                .set("businessSourceParam", startDiseaseCourseCycleMqMsg)
                .toString();
        diseaseCourseCycleEventDto.setCycleBusinessDetailInfo(cycleBusinessDetailInfo);
        diseaseCourseCycleTraceFactory.sendEvent(diseaseCourseCycleEventDto);
    }

    /**
     * 历史扫码数据关联全病程id - 数据初始化
     *
     * @author liuqiuyi
     * @date 2024/11/20 20:01
     */
    public void scanHistoryIdInit(Set<Long> effectiveScanIds) {
        log.info("历史扫码数据关联全病程id，请求的入参为：{}", JSONUtil.toJsonStr(effectiveScanIds));
        // 1.处理指定数据
        if (CollectionUtil.isNotEmpty(effectiveScanIds)) {
            List<EffectiveScanDto> effectiveScans = drMedicationRecomMapper.selectEffectiveScansByIds(effectiveScanIds);
            effectiveScans.forEach(this::doEffectiveScanDtoInit);
            log.info("历史扫码数据关联全病程id完成，共处理 {} 条数据", effectiveScans.size());
            return;
        }
        // 2.循环查询扫码数据
        Long minId = 0L;
        long totalNumber = 0L;
        while (true) {
            List<EffectiveScanDto> effectiveScans = drMedicationRecomMapper.selectEffectiveScansByMinId(minId);
            if (effectiveScans.isEmpty()) {
                break;
            }
            // 处理查询结果
            effectiveScans.forEach(this::doEffectiveScanDtoInit);

            totalNumber += effectiveScans.size();
            // 更新minId为当前处理的最大ID
            EffectiveScanDto lastScanDto = CollectionUtil.getLast(effectiveScans);
            minId = lastScanDto.getId();
        }
        log.info("历史扫码数据关联全病程id完成，共处理 {} 条数据", totalNumber);
    }

    private void doEffectiveScanDtoInit(EffectiveScanDto effectiveScanDto) {
        // 1.查询指定扫描时间之后第一个全病程周期
        LambdaQueryWrapper<DiseaseCourseCycleEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(DiseaseCourseCycleEntity::getDelFlag, 0)
                .eq(DiseaseCourseCycleEntity::getUcDoctorId, effectiveScanDto.getUcDoctorId())
                .eq(DiseaseCourseCycleEntity::getUcPatientId, effectiveScanDto.getUcPatientId())
                .ge(DiseaseCourseCycleEntity::getCycleStartTime, effectiveScanDto.getCreatedAt())
                .orderByAsc(DiseaseCourseCycleEntity::getId)
                .last("LIMIT 1")
                .select(DiseaseCourseCycleEntity::getId);
        DiseaseCourseCycleEntity diseaseCourseCycleEntity = diseaseCourseCycleMapper.selectOne(queryWrapper);
        if (Objects.isNull(diseaseCourseCycleEntity)) {
            log.warn("未找到医患在指定时间的全病程周期，不处理，参数为：{}", JSONUtil.toJsonStr(effectiveScanDto));
            return;
        }
        // 2.更新全病程周期id
        Long diseaseCourseCycleId = diseaseCourseCycleEntity.getId();
        int updateSize = drMedicationRecomMapper.updateDiseaseCourseCycleId(diseaseCourseCycleId, effectiveScanDto.getId());
        if (updateSize < 1) {
            log.error("更新全病程周期id到扫码表失败，周期id为：{}，扫码表id为：{}", diseaseCourseCycleId, effectiveScanDto.getId());
        }
    }
}
