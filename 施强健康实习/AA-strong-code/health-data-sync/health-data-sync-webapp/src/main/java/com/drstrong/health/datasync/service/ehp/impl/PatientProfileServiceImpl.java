package com.drstrong.health.datasync.service.ehp.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.StopWatch;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.pinyin.PinyinUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.datasync.dao.mongodb.ehp.EhpEmrMongoRepository;
import com.drstrong.health.datasync.dao.mongodb.ehp.EhpImMongoRepository;
import com.drstrong.health.datasync.dao.mongodb.ehp.EhpMongoRepository;
import com.drstrong.health.datasync.dao.mybatis.ehp.CmsCityMapper;
import com.drstrong.health.datasync.dao.mybatis.ehp.PatientMapper;
import com.drstrong.health.datasync.dao.mybatis.ehp.PatientProfileMapper;
import com.drstrong.health.datasync.model.dto.InitPatientProfileBusinessDTO;
import com.drstrong.health.datasync.model.dto.InitPatientProfileSelfDTO;
import com.drstrong.health.datasync.model.dto.SaveOrUpdateProfileSelfDTO;
import com.drstrong.health.datasync.model.ehp.entity.CmsCity;
import com.drstrong.health.datasync.model.ehp.entity.Patient;
import com.drstrong.health.datasync.model.ehp.entity.PatientProfile;
import com.drstrong.health.datasync.model.vo.PatientProfileBusinessVO;
import com.drstrong.health.datasync.model.vo.PatientProfileSelfInitVO;
import com.drstrong.health.datasync.service.ehp.IPatientProfileService;
import com.drstrong.health.datasync.utils.RedisKeyUtils;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
public class PatientProfileServiceImpl extends ServiceImpl<PatientProfileMapper, PatientProfile> implements IPatientProfileService {

    @Autowired
    private PatientMapper patientMapper;

    @Autowired
    private CmsCityMapper cmsCityMapper;

    @Autowired
    private EhpEmrMongoRepository ehpEmrMongoRepository;

    @Autowired
    private EhpImMongoRepository ehpImMongoRepository;

    @Autowired
    private EhpMongoRepository ehpMongoRepository;

    @Value("${init.patientProfile.lock.minutes:2}")
    private int patientProfileLockMinutes;

    @Value("${business.patientProfile.lock.minutes:10}")
    private int patientProfileBusinessLockMinutes;

    @Value("${init.patientProfile.batch.size:1000}")
    private int patientProfileBatchSize;

    @Value("${init.patientProfile.batch.size:1000}")
    private int processPatientBatchSize;

    // 配置的延迟时间
    @Value("${init.business.table.delay.ms:200}")
    private int businessTableProcessDelay;

    @Value("${init.business.table.batch.size:1000}")
    private int businessTableBatchSize;

    @Value("${init.business.handle.batch.size:200000}")
    private int businessHandleBatchSize;

    @Value("${init.patientProfile.permission:initPatientProfilePermission}")
    private String initPatientProfilePermission;

    /**
     * 配置接口过期时间： 2025-11-19 00:00:00
     */
    @Value("${init.patientProfile.expire:1763481600000}")
    private Long expireTime;

    @Value("${init.patientProfile.stop.switch:0}")
    private Integer stopSwitch;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 用于存储已处理的用户ID，避免重复查询
     */
    private final Set<Long> processedUserIds = ConcurrentHashMap.newKeySet();

    /**
     * 城市信息缓存
     */
    private Map<Integer, CmsCity> cmsCityMap = Maps.newConcurrentMap();

    /**
     * 业务表与字段的映射关系
     */
    private static final Map<String, String> TABLE_FIELD_MAPPING = new HashMap<>();
    private static final List<String> EHP_TABLES = Arrays.asList("cure_consult", "prescription_instance_relation",
            "dr_medication_recom", "dr_health_prescription", "dr_medication_require",
            "dr_medication_recom_offline", "cure_reserve_information", "checklist",
            "dr_survey_send", "activity_project_scale_record", "dr_patient_remarkname", "remark_info", "follow_up_plan_card",
            "patient_backlog", "cure_re_consult_remind", "follow_up_plan", "medication_cycle_plan");

    private static final List<String> MONGODB_EMR_TABLES = Arrays.asList("patient_disease");

    private static final List<String> MONGODB_EHP_TABLES = Arrays.asList("assistDrugRemind");

    private static final List<String> MONGODB_IM_TABLES = Arrays.asList("im_chat_summary");

    static {
        //17张表
        TABLE_FIELD_MAPPING.put("cure_consult", "patient_id");
        TABLE_FIELD_MAPPING.put("prescription_instance_relation", "uc_patient_id");
        TABLE_FIELD_MAPPING.put("dr_medication_recom", "uc_patient_id");
        // TODO: 添加其他业务表对应的字段映射关系
        TABLE_FIELD_MAPPING.put("dr_health_prescription", "uc_patient_id");
        TABLE_FIELD_MAPPING.put("dr_medication_require", "uc_patient_id");
        TABLE_FIELD_MAPPING.put("dr_medication_recom_offline", "uc_patient_id");
        TABLE_FIELD_MAPPING.put("cure_reserve_information", "uc_patient_id");
        TABLE_FIELD_MAPPING.put("checklist", "uc_patient_id");
        TABLE_FIELD_MAPPING.put("dr_survey_send", "uc_patient_id");
        TABLE_FIELD_MAPPING.put("dr_patient_remarkname", "uc_patient_id");
        TABLE_FIELD_MAPPING.put("follow_up_plan_card", "uc_patient_id");
        TABLE_FIELD_MAPPING.put("patient_backlog", "uc_owner_id");
        TABLE_FIELD_MAPPING.put("cure_re_consult_remind", "uc_patient_id");
        TABLE_FIELD_MAPPING.put("follow_up_plan", "uc_patient_id");
        TABLE_FIELD_MAPPING.put("medication_cycle_plan", "uc_patient_id");
//        需要注意的特殊表：
//        activity_project_scale_record 表需要通过 JOIN patient p ON a.patient_id = p.id 来获取 p.uc_user_id，这种关联查询需要特殊处理
//        remark_info 表需要添加额外的条件 be_remark_person_type = 1，且映射字段为 be_remark_uc_user_id，也需要特殊处理
        TABLE_FIELD_MAPPING.put("activity_project_scale_record", "patient_id");
        TABLE_FIELD_MAPPING.put("remark_info", "be_remark_uc_user_id");
        //mongodb的表
        TABLE_FIELD_MAPPING.put("patient_disease", "ucPatientId");
        TABLE_FIELD_MAPPING.put("assistDrugRemind", "ucPatientId");
//        TABLE_FIELD_MAPPING.put("im_chat_summary", "ucPatientId");

    }

    /**
     * 分布式锁续期线程
     */
    private Thread lockRenewalThread;

    private volatile boolean isRunning = false;

    @Override
    public PatientProfileSelfInitVO initPatientProfileSelfSave(InitPatientProfileSelfDTO dto) {
        log.info("initPatientProfileSelf 处理初始化就诊人开始 dto={}", dto);
        PatientProfileSelfInitVO vo = new PatientProfileSelfInitVO();
        vo.setHandleType(dto.getHandleType()).setUpdateFlag(dto.getUpdateFlag()).setPatientProfileBatchSize(dto.getPatientProfileBatchSize());
        if (!initPatientProfilePermission.equals(dto.getPermission())) {
            vo.getFailDetails().add("initPatientProfileSelf 无权限, 请检查权限配置, permission=" + dto.getPermission());
            return vo;
        }

        vo.setToUpdateCount(patientMapper.countUsersWithoutProfile());
        vo.setUpdatedCount(baseMapper.countExistingUserIds());
        if (dto.getHandleType() == 0) {
            return vo;
        }

        if (System.currentTimeMillis() > expireTime) {
            log.info("initPatientProfileSelf 接口已过期, 请检查配置, expireTime={}", expireTime);
            return vo;
        }

        // 获取分布式锁，防止并发执行
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(RedisKeyUtils.INIT_LOCK_KEY, "1", patientProfileLockMinutes, TimeUnit.MINUTES);
        if (absent == null || !absent) {
            vo.getFailDetails().add("initPatientProfileSelf 已有初始化任务处理, 请等待处理完成后再处理, redisKey=" + RedisKeyUtils.INIT_LOCK_KEY);
            return vo;
        }

        // 启动锁续期线程
        startLockRenewal();

        try {
            log.info("开始执行就诊人初始化任务");
            StopWatch stopWatch = new StopWatch();
            stopWatch.start();

            // 预加载已存在的就诊人数据
            if (dto.getPreloadFlag() > 0) {
                preloadExistingProfiles();
            }

            // 预加载城市信息
            preloadExistCityInfo();

            // 处理指定用户或所有用户
            if (dto.getHandleType() == 1) {
                if (!CollectionUtil.isEmpty(dto.getUcUserIds())) {
                    processSpecificUsers(dto.getUcUserIds(), vo);
                } else {
                    processAllUsers(vo);
                }
            } else if (dto.getHandleType() == 2) {
                // 处理保存或更新  全量更新
                processAllSaveOrUpdate(vo, dto.getMaxPatientId());
            }

            stopWatch.stop();
            log.info("就诊人初始化任务完成, 耗时:{}ms, 处理结果：vo={}", stopWatch.getTotalTimeMillis(), vo);

            return vo;
        } catch (Exception e) {
            log.error("初始化任务异常", e);
            return vo;
        } finally {
            // 停止锁续期线程
            stopLockRenewal();

            // 释放锁
            if (Boolean.TRUE.equals(redisTemplate.hasKey(RedisKeyUtils.INIT_LOCK_KEY))) {
                redisTemplate.delete(RedisKeyUtils.INIT_LOCK_KEY);
            }

            // 清空已处理用户缓存
            processedUserIds.clear();
        }
    }

    private void processAllSaveOrUpdate(PatientProfileSelfInitVO vo, Long maxPatientId) {
        List<Long> toInitUserIds = patientMapper.selectUcPatientIdByMaxPatientId(maxPatientId);

        Integer batchSize = getBatchSize(vo);
        vo.setToUpdateCountFilter(toInitUserIds.size());
        vo.setHandleFailCount(vo.getToUpdateCountFilter());
        vo.setHandleSuccessCount(0);
        vo.setCalculatedHandleTimes((int) Math.ceil((double) vo.getToUpdateCountFilter() / batchSize));
        vo.setActualHandleTimes(0);
        log.info("开始批量处理saveOrUpdate：vo = {}", vo);
        for (int i = 0; i < toInitUserIds.size(); i += batchSize) {
            log.info("表 {} 分批处理中，处理进度 {} / {}, vo={}", vo.getTableName(), vo.getActualHandleTimes(), vo.getCalculatedHandleTimes(), vo);
            if (stopSwitch > 0) {
                vo.setEndType(PatientProfileSelfInitVO.BREAK_TYPE_STOP);
                break;
            }
            int end = Math.min(i + batchSize, toInitUserIds.size());
            List<Long> batchUserIds = toInitUserIds.subList(i, end);
            int processed = processUserIdsSaveOrUpdateBatch(batchUserIds, vo);
            vo.setHandleSuccessCount(vo.getHandleSuccessCount() + processed);
            vo.setHandleFailCount(vo.getHandleFailCount() - processed);
            vo.setActualHandleTimes(vo.getActualHandleTimes() + 1);
        }
    }

    @Override
    public PatientProfileSelfInitVO saveOrUpdatePatientProfileSelf(SaveOrUpdateProfileSelfDTO dto) {
        log.info("saveOrUpdatePatientProfileSelf 开始处理就诊人数据, ucPatientIds数量={}",
                dto.getUcPatientIds() != null ? dto.getUcPatientIds().size() : 0);

        PatientProfileSelfInitVO vo = new PatientProfileSelfInitVO();
        vo.setHandleType(PatientProfileSelfInitVO.HANDLE_TYPE_HANDLE);
        if (dto.getUcPatientIdType() > 0) {
            // 从缓存中获取要处理的数据
            Set<Object> members = redisTemplate.opsForSet().members(RedisKeyUtils.TO_SAVE_OR_UPDATE_UC_PATIENT_IDS);
            if (members == null || members.isEmpty()) {
                vo.getFailDetails().add("saveOrUpdatePatientProfileSelf 缓存中获取数据为空 redisKey=" + RedisKeyUtils.TO_SAVE_OR_UPDATE_UC_PATIENT_IDS);
                return vo;
            }
            vo.setToUpdateCount((long) members.size());
            log.info("saveOrUpdatePatientProfileSelf 缓存中获取数据数量={}", members.size());
            Set<Long> ucPatientIds = members.stream().map(Object::toString).map(Long::parseLong).collect(Collectors.toSet());
            dto.setUcPatientIds(new ArrayList<>(ucPatientIds));
        }

        if (CollectionUtil.isEmpty(dto.getUcPatientIds())) {
            vo.getFailDetails().add("saveOrUpdatePatientProfileSelf ucPatientIds为空");
            return vo;
        }

        if (!initPatientProfilePermission.equals(dto.getPermission())) {
            vo.getFailDetails().add("saveOrUpdatePatientProfileSelf 无权限, 请检查权限配置, permission=" + dto.getPermission());
            return vo;
        }

        if (dto.getBusinessType() == SaveOrUpdateProfileSelfDTO.BUSINESS_TYPE_COUNT) {
            vo.setHandleType(PatientProfileSelfInitVO.HANDLE_TYPE_QUERY);
            vo.setToUpdateCount((long) dto.getUcPatientIds().size());
            return vo;
        }

        if (dto.getBusinessType() == SaveOrUpdateProfileSelfDTO.BUSINESS_TYPE_DATA) {
            vo.setToUpdateCount((long) dto.getUcPatientIds().size());
            vo.setDataInfo(dto.getUcPatientIds());
            return vo;
        }

        if (System.currentTimeMillis() > expireTime) {
            vo.getFailDetails().add("saveOrUpdatePatientProfileSelf 接口已过期, 请检查配置, expireTime=" + expireTime);
            return vo;
        }

        // 获取分布式锁，防止并发执行
        String lockKey = RedisKeyUtils.SAVEORUPDATE_LOCK_KEY;
        if (dto.getLockFlag() > 0) {
            Boolean absent = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", patientProfileLockMinutes, TimeUnit.MINUTES);
            if (absent == null || !absent) {
                vo.getFailDetails().add("saveOrUpdatePatientProfileSelf 当前有任务正在处理中");
                return vo;
            }
        }

        try {
            // 预加载城市信息（如果还没有加载）
            if (cmsCityMap.isEmpty()) {
                preloadExistCityInfo();
            }
            // 批量处理患者数据
            ProcessResult result = processPatientBatch(dto.getUcPatientIds(), vo);
            log.info("saveOrUpdatePatientProfileSelf 处理完成, 成功:{}, 失败:{}, 失败数据列表:{}, 详情原因: {}",
                    result.successCount.get(), result.errorCount.get(), result.errorUcPatientIds, result.errorDetails);
            vo.setHandleSuccessCount(result.successCount.get());
            vo.setHandleFailCount(result.errorCount.get());
            return vo;

        } catch (Exception e) {
            log.error("saveOrUpdatePatientProfileSelf 处理异常", e);
            vo.getFailDetails().add("saveOrUpdatePatientProfileSelf 处理异常 e=" + e.getMessage());
            return vo;
        } finally {
            // 释放锁
            if (dto.getLockFlag() > 0) {
                if (Boolean.TRUE.equals(redisTemplate.hasKey(lockKey))) {
                    redisTemplate.delete(lockKey);
                }
            }
        }
    }

    @Override
    public Integer saveOrUpdatePatientProfileSelfClearCache() {
        // 从缓存中获取要处理的数据
        if (Boolean.FALSE.equals(redisTemplate.hasKey(RedisKeyUtils.TO_SAVE_OR_UPDATE_UC_PATIENT_IDS))) {
            return 0;
        }
        Set<Object> members = redisTemplate.opsForSet().members(RedisKeyUtils.TO_SAVE_OR_UPDATE_UC_PATIENT_IDS);
        redisTemplate.delete(RedisKeyUtils.TO_SAVE_OR_UPDATE_UC_PATIENT_IDS);
        return CollectionUtil.isEmpty(members) ? 0 : members.size();
    }

    /**
     * 批量处理患者数据
     */
    private ProcessResult processPatientBatch(List<Long> ucPatientIds, PatientProfileSelfInitVO vo) {
        //去重
        ucPatientIds = ucPatientIds.stream().distinct().collect(Collectors.toList());
        ProcessResult result = new ProcessResult();

        // 分批处理，避免一次性处理过多数据
        int batchSize = Math.min(patientProfileBatchSize, processPatientBatchSize); // 使用较小的批次大小
        for (int i = 0; i < ucPatientIds.size(); i += batchSize) {
            log.info("表 patient_profile 分批处理中，处理进度 {} / {},", i, batchSize);
            if (stopSwitch > 0) {
                vo.setEndType(PatientProfileSelfInitVO.BREAK_TYPE_STOP);
                break;
            }
            int endIndex = Math.min(i + batchSize, ucPatientIds.size());
            List<Long> batch = ucPatientIds.subList(i, endIndex);

            // 批量处理一批患者数据
            try {
                ProcessResult batchResult = processSinglePatientBatch(batch);
                result.successCount.addAndGet(batchResult.successCount.get());
                result.errorCount.addAndGet(batchResult.errorCount.get());
                result.errorDetails.addAll(batchResult.errorDetails);
                result.errorUcPatientIds.addAll(batchResult.errorUcPatientIds);
            } catch (Exception e) {
                log.error("处理患者批次异常", e);
                // 记录错误信息
                batch.forEach(ucPatientId -> {
                    result.errorCount.incrementAndGet();
                    result.errorDetails.add(String.format("患者ID %d 处理异常: %s", ucPatientId, e.getMessage()));
                });
            }
        }

        return result;
    }

    /**
     * 处理结果封装类
     */
    private static class ProcessResult {
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger errorCount = new AtomicInteger(0);
        List<String> errorDetails = new ArrayList<>();
        List<Long> errorUcPatientIds = new ArrayList<>();
    }

    /**
     * 批量处理患者数据
     */
    private ProcessResult processSinglePatientBatch(List<Long> ucPatientIds) {
        ProcessResult result = new ProcessResult();

        // 批量查询患者数据
        List<Patient> patients = patientMapper.selectByUcUserIds(ucPatientIds);
        if (CollectionUtil.isEmpty(patients)) {
            log.warn("未找到对应患者信息, ucPatientIds={}", ucPatientIds);
            result.errorCount.addAndGet(ucPatientIds.size());
            ucPatientIds.forEach(id -> result.errorDetails.add(String.format("患者ID %d 未找到", id)));
            result.errorUcPatientIds.addAll(ucPatientIds);
            return result;
        }

        // 按用户ID分组
        Map<Long, List<Patient>> userPatientsMap = patients.stream()
                .collect(Collectors.groupingBy(Patient::getUcUserId));

        // 批量处理，生成就诊人数据  更新就诊人数据
        List<PatientProfile> profilesToSave = new ArrayList<>();
        List<PatientProfile> profilesToUpdate = new ArrayList<>();

        // 在循环开始前，批量查询所有相关的就诊人记录
        List<PatientProfile> existingProfiles = this.list(Wrappers.<PatientProfile>lambdaQuery()
                .in(PatientProfile::getUcPatientId, ucPatientIds)
                .eq(PatientProfile::getRelation, 0) // 本人关系
                .eq(PatientProfile::getDelFlag, 0));

        // 转换为Map便于后续查找
        Map<Long, PatientProfile> existingProfileMap = existingProfiles.stream()
                .collect(Collectors.toMap(PatientProfile::getUcPatientId, Function.identity()));

        // 处理每个患者
        ucPatientIds.forEach(ucPatientId -> doHandleSingleUcPatientIdSaveOrUpdate(ucPatientId, userPatientsMap, result, existingProfileMap, profilesToUpdate, profilesToSave));

        // 批量保存
        batchSaveOrUpdatePatientProfiles(profilesToSave, result, profilesToUpdate);
        return result;
    }

    private void batchSaveOrUpdatePatientProfiles(List<PatientProfile> profilesToSave, ProcessResult result, List<PatientProfile> profilesToUpdate) {
        if (CollectionUtil.isNotEmpty(profilesToSave)) {
            try {
                this.saveBatch(profilesToSave);
                log.info("批量保存就诊人成功, count={}, profilesToSaveId={}", profilesToSave.size(), profilesToSave.get(0).getId());
            } catch (Exception e) {
                log.error("批量保存就诊人失败", e);
                result.errorCount.addAndGet(profilesToSave.size());
                result.errorDetails.addAll(profilesToSave.stream().map(profile -> String.format("患者ID %d 保存异常: %s", profile.getUcPatientId(), e.getMessage())).collect(Collectors.toList()));
                result.errorUcPatientIds.addAll(profilesToSave.stream().map(PatientProfile::getUcPatientId).collect(Collectors.toList()));
            }
        }

        // 批量更新
        if (CollectionUtil.isNotEmpty(profilesToUpdate)) {
            try {
                this.updateBatchById(profilesToUpdate);
                log.info("批量更新就诊人成功, count={}, profilesToUpdateId={}", profilesToUpdate.size(), profilesToUpdate.get(0).getId());
            } catch (Exception e) {
                log.error("批量更新就诊人失败", e);
                result.errorCount.addAndGet(profilesToUpdate.size());
                result.errorDetails.addAll(profilesToUpdate.stream().map(profile -> String.format("患者ID %d 更新异常: %s", profile.getUcPatientId(), e.getMessage())).collect(Collectors.toList()));
                result.errorUcPatientIds.addAll(profilesToUpdate.stream().map(PatientProfile::getUcPatientId).collect(Collectors.toList()));
            }
        }
    }

    private void doHandleSingleUcPatientIdSaveOrUpdate(Long ucPatientId, Map<Long, List<Patient>> userPatientsMap, ProcessResult result,
                                                       Map<Long, PatientProfile> existingProfileMap, List<PatientProfile> profilesToUpdate, List<PatientProfile> profilesToSave) {
        try {
            List<Patient> userPatients = userPatientsMap.get(ucPatientId);
            if (CollectionUtil.isEmpty(userPatients)) {
                log.warn("未找到对应患者信息, ucPatientId={}", ucPatientId);
                result.errorCount.incrementAndGet();
                result.errorDetails.add(String.format("患者ID %d 未找到", ucPatientId));
                result.errorUcPatientIds.add(ucPatientId);
                return;
            }
            // 选择合适的patient记录
            Patient patient = selectProperPatient(userPatients);
            if (patient == null) {
                log.warn("未找到合适的患者信息, ucPatientId={}", ucPatientId);
                result.errorCount.incrementAndGet();
                result.errorDetails.add(String.format("患者ID %d 未找到合适记录", ucPatientId));
                result.errorUcPatientIds.add(ucPatientId);
                return;
            }
            // 在循环内部，通过Map获取已存在的就诊人记录
            PatientProfile existingProfile = existingProfileMap.get(ucPatientId);
            // 创建或更新就诊人信息
            if (existingProfile != null) {
                // 更新现有记录
                PatientProfile updatedProfile = updateSelfProfile(existingProfile, patient);
                profilesToUpdate.add(updatedProfile);
            } else {
                // 创建新记录
                PatientProfile newProfile = createSelfProfile(patient);
                profilesToSave.add(newProfile);
            }

            result.successCount.incrementAndGet();
        } catch (Exception e) {
            log.error("处理单个患者异常, ucPatientId=" + ucPatientId, e);
            result.errorCount.incrementAndGet();
            result.errorDetails.add(String.format("患者ID %d 处理异常: %s", ucPatientId, e.getMessage()));
            result.errorUcPatientIds.add(ucPatientId);
        }
    }

    @Override
    public String initPatientProfileBusiness(InitPatientProfileBusinessDTO dto) {

        // TODO  处理业务表的数据更新   多个数据业务表的情况
        //先处理单一数据源的场景，之后再考虑多数据源的场景
        //数据处理-所有涉及的业务数据就诊人id处理：将现有业务数据中新增的就诊人id设置为患者ucId对应的关系为“本人”的就诊人id
        log.info("initPatientProfileBusiness 处理初始化业务表就诊人字段开始");

        // 获取需要处理的表名列表
        List<String> tableNamesToProcess;
        if (!CollectionUtil.isEmpty(dto.getTableNames())) {
            tableNamesToProcess = dto.getTableNames();
        } else {
            // 初始化全业务表
            tableNamesToProcess = new ArrayList<>(TABLE_FIELD_MAPPING.keySet());
        }
        // 锁粒度到表，为每个表获取分布式锁，防止并发执行
        Map<String, String> tableLockKeys = new HashMap<>();
        Map<String, Boolean> lockStatus = new HashMap<>();
        try {
            // 获取所有表的锁
            for (String tableName : tableNamesToProcess) {
                // 检查表是否在映射关系中
                if (!TABLE_FIELD_MAPPING.containsKey(tableName)) {
                    log.warn("未找到业务表 {} 的字段映射关系，跳过处理", tableName);
                    continue;
                }
                String tableLockKey = RedisKeyUtils.INIT_LOCK_KEY_BUSINESS + ":" + tableName;
                Boolean absent = redisTemplate.opsForValue().setIfAbsent(
                        tableLockKey, "1", patientProfileLockMinutes, TimeUnit.MINUTES);

                tableLockKeys.put(tableName, tableLockKey);
                lockStatus.put(tableName, absent);

                if (absent == null || !absent) {
                    log.warn("业务表 {} 正有初始化任务处理中，请等待处理完成后再处理", tableName);
                }
            }
            // 收集成功获取锁的表
            List<String> lockedTableNames = tableNamesToProcess.stream()
                    .filter(tableName -> {
                        Boolean status = lockStatus.get(tableName);
                        return status != null && status && TABLE_FIELD_MAPPING.containsKey(tableName);
                    })
                    .collect(Collectors.toList());

            if (CollectionUtil.isEmpty(lockedTableNames)) {
                log.warn("没有成功获取任何表的锁，可能所有表都在处理中");
                return "processing";
            }
            log.info("成功获取锁的表: {}", lockedTableNames);
            Integer processedCount = 0;
            try {
                log.info("开始执行初始化业务表就诊人字段任务");
                StopWatch stopWatch = new StopWatch();
                stopWatch.start();
                // 处理成功获取锁的表
                processedCount = processBusinessTables(lockedTableNames);
                stopWatch.stop();
                log.info("初始化业务表就诊人字段任务完成，共处理{}条数据，耗时:{}ms", processedCount, stopWatch.getTotalTimeMillis());
                return String.format("success:%d", processedCount);
            } catch (Exception e) {
                log.error("初始化业务表就诊人字段任务异常", e);
                return "error";
            }
        } finally {
            // 释放所有获得的锁
            tableLockKeys.forEach((tableName, lockKey) -> {
                if (Boolean.TRUE.equals(redisTemplate.hasKey(lockKey))) {
                    redisTemplate.delete(lockKey);
                    log.debug("释放表 {} 的锁成功", tableName);
                }
            });
        }
    }

    @Override
    public List<PatientProfileBusinessVO> initPatientProfileBusinessV2(InitPatientProfileBusinessDTO dto) {
        // 获取需要处理的表名列表
        List<String> tableNamesToQuery = getToQueryTableNames(dto);

        // 查询未初始化的数据量 及 已初始化的数据量
        List<PatientProfileBusinessVO> stats = countToUpdateAndUpdated(tableNamesToQuery, dto.getPatientProfileBatchSize());

        if (dto.getSynFlag() > 0) {
            // 3. 异步处理所有表
            List<CompletableFuture<PatientProfileBusinessVO>> futures = stats.stream()
                    .map(this::processTableAsync)
                    .collect(Collectors.toList());

            // 4. 等待所有任务完成并收集结果
            return futures.stream()
                    .map(CompletableFuture::join)
                    .collect(Collectors.toList());
        }

        // 同步处理  可用于调试 debug
        stats.forEach(this::processPatientProfileBusiness);
        return stats;
    }

    /**
     * 异步处理单个表
     */
    private CompletableFuture<PatientProfileBusinessVO> processTableAsync(PatientProfileBusinessVO vo) {

        return CompletableFuture.supplyAsync(() -> processPatientProfileBusiness(vo));
    }

    private PatientProfileBusinessVO processPatientProfileBusiness(PatientProfileBusinessVO vo) {
        vo.setHandleFailCount(vo.getToUpdateCount());
        vo.setHandleSuccessCount(0);
        String tableName = vo.getTableName();
        String lockKey = RedisKeyUtils.UPDATE_BUSINESS_PATIENT_PROFILE_KEY + tableName;

        try {
            // 获取 Redis 分布式锁
            if (!acquireLock(lockKey)) {
                vo.getFailDetails().add("获取分布式锁失败，可能正在被其他进程处理");
                return vo;
            }

            // 执行分批更新
            log.info("开始处理表: {}, 待处理数据量: {}", tableName, vo.getToUpdateCount());
            handleTableBatchUpdate(tableName, vo);
            log.info("表 {} 处理完成: 成功={}, 失败={}", tableName, vo.getHandleSuccessCount(), vo.getHandleFailCount());

        } catch (Exception e) {
            log.error("处理表 {} 时发生异常", tableName, e);
            vo.getFailDetails().add("处理异常: " + e.getMessage());
        } finally {
            // 释放锁
            releaseLock(lockKey);
        }

        return vo;
    }

    private void handleTableBatchUpdate(String tableName, PatientProfileBusinessVO vo) {

        String field = TABLE_FIELD_MAPPING.get(tableName);
        // 如果找不到表对应的字段，则跳过该表
        if (StringUtils.isBlank(field)) {
            return;
        }

        if (!EHP_TABLES.contains(tableName)) {
            // 处理mongo集合
            handleTableBatchUpdateMongo(tableName, field, vo);
            return;
        }
        // 处理mysql表处理
        handleTableBatchUpdateMysql(tableName, field, vo);
    }

    private void handleTableBatchUpdateMysql(String tableName, String field, PatientProfileBusinessVO vo) {
        int batchSize = getBatchSize(vo);
        vo.setCalculatedHandleTimes((int) Math.ceil((double) vo.getToUpdateCount() / batchSize));
        vo.setActualHandleTimes(0);
        Integer maxSelectIds = businessHandleBatchSize;
        List<Long> mysqlIds = new ArrayList<>();
        try {
            log.info("开始分批处理表 {}, 批次大小: {}", tableName, vo.getCalculatedHandleTimes());
            // 分批处理直到处理完所有记录
            while (true) {
                try {
                    // 查询需要处理的数据  如果查询不到就跳出循环
                    if (CollectionUtil.isEmpty(mysqlIds)) {
                        mysqlIds = selectToHandleIds(tableName, maxSelectIds);
                        if (CollectionUtil.isEmpty(mysqlIds)) {
                            endProcessing(tableName, field, vo, PatientProfileBusinessVO.BREAK_TYPE_UPDATE_NONE);
                            log.info("表 {} 处理完成，共处理 {} 条数据", tableName, vo.getHandleSuccessCount());
                            break;
                        }
                    }
                    // 处理数据  将 mysqlIds 分割成即将要处理的数据（batchSize） 和 剩下的数据
                    List<List<Long>> split = CollectionUtil.split(mysqlIds, batchSize);
                    for (List<Long> toUpdateIds : split) {
                        // 执行更新操作 根据ids更新
                        int count = doInitBusinessProfileIdsByIds(tableName, field, toUpdateIds);
                        int updateCount = toUpdateIds.size();
                        // 变量值更新
                        vo.setHandleSuccessCount(vo.getHandleSuccessCount() + updateCount);
                        vo.setActualHandleTimes(vo.getActualHandleTimes() + 1);
                        vo.setHandleFailCount(vo.getHandleFailCount() - updateCount);
                        log.info("表 {} 分批处理中，处理进度 {} / {}, count={}, vo={}", tableName, vo.getActualHandleTimes(), vo.getCalculatedHandleTimes(), count, vo);
                        // 结束条件 避免出现问题时死循环  1 未更新成功时跳出  2 更新总数量超过待处理数量时跳出  3 处理总次数大于应该处理次数时跳出
                        if (endConditionMetBusiness(tableName, vo, updateCount, field)) {
                            return;
                        }
                        // 适当延迟
                        Thread.sleep(businessTableProcessDelay);
                    }
                    mysqlIds.clear();
                } catch (Exception e) {
                    // 变量值更新
                    // 发生异常时继续处理下一批，避免因为个别批次失败导致整个表处理中断
                    vo.setActualHandleTimes(vo.getActualHandleTimes() + 1);
                    log.error("处理表 {} 的批次数据时发生异常，vo: {}", tableName, vo, e);
                    break;
                }
            }
            log.info("表 {} 分批处理完成，处理结果：vo={}", tableName, vo);
        } catch (Exception e) {
            log.error("表 {} 分批处理发生异常", tableName, e);
        }
    }


    private void handleTableBatchUpdateMongo(String tableName, String field, PatientProfileBusinessVO vo) {
        int batchSize = getBatchSize(vo);
        vo.setCalculatedHandleTimes((int) Math.ceil((double) vo.getToUpdateCount() / batchSize));
        vo.setActualHandleTimes(0);
        try {
            log.info("开始分批处理表 {}, 批次大小: {}", tableName, vo.getCalculatedHandleTimes());
            // 分批处理直到处理完所有记录
            while (true) {
                try {
                    // 执行更新操作
                    int updateCount = doInitBusinessProfileIds(tableName, field, batchSize);

                    // 变量值更新
                    vo.setHandleSuccessCount(vo.getHandleSuccessCount() + updateCount);
                    vo.setActualHandleTimes(vo.getActualHandleTimes() + 1);
                    vo.setHandleFailCount(vo.getHandleFailCount() - updateCount);

                    log.info("表 {} 分批处理中，处理进度 {} / {},  vo={}", tableName, vo.getActualHandleTimes(), vo.getCalculatedHandleTimes(), vo);
                    // 结束条件 避免出现问题时死循环  1 未更新成功时跳出  2 更新总数量超过待处理数量时跳出  3 处理总次数大于应该处理次数时跳出
                    if (endConditionMetBusiness(tableName, vo, updateCount, field)) {
                        break;
                    }

                    // 适当延迟
                    Thread.sleep(businessTableProcessDelay);
                } catch (Exception e) {
                    // 变量值更新
                    // 发生异常时继续处理下一批，避免因为个别批次失败导致整个表处理中断
                    vo.setActualHandleTimes(vo.getActualHandleTimes() + 1);
                    log.error("处理表 {} 的批次数据时发生异常，vo: {}", tableName, vo, e);
                    break;
                }
            }
            log.info("表 {} 分批处理完成，处理结果：vo={}", tableName, vo);
        } catch (Exception e) {
            log.error("表 {} 分批处理发生异常", tableName, e);
        }
    }

    private boolean endConditionMetBusiness(String tableName, PatientProfileBusinessVO vo, int updateCount, String field) {
        if (stopSwitch > 0) {
            endProcessing(tableName, field, vo, PatientProfileBusinessVO.BREAK_TYPE_STOP);
            return true;
        }

        if (updateCount == 0) {
            endProcessing(tableName, field, vo, PatientProfileBusinessVO.BREAK_TYPE_UPDATE_NONE);
            return true;
        }

        if (vo.getHandleSuccessCount() >= vo.getToUpdateCount()) {
            endProcessing(tableName, field, vo, PatientProfileBusinessVO.BREAK_TYPE_OVER_NUM);
            return true;
        }

        if (vo.getActualHandleTimes() > vo.getCalculatedHandleTimes()) {
            endProcessing(tableName, field, vo, PatientProfileBusinessVO.BREAK_TYPE_OVER_TIMES);
            return true;
        }
        return false;
    }

    private Integer getBatchSize(PatientProfileBusinessVO vo) {
        Integer batchSize = vo.getPatientProfileBatchSize();
        if (batchSize == null || batchSize <= 0) {
            batchSize = patientProfileBatchSize;
        }
        return batchSize;
    }

    private void endProcessing(String tableName, String field, PatientProfileBusinessVO vo, Integer endType) {
        // 说明已处理完成  最后查询一次数据校验
        int finalToUpdateCount = countBusinessTable(tableName, field, true);
        vo.setFinalToUpdateCount(finalToUpdateCount);
        vo.setEndType(endType);
    }

    private int doInitBusinessProfileIds(String tableName, String field, int batchSize) {
        if (EHP_TABLES.contains(tableName)) {
            // 特殊表处理
            if ("activity_project_scale_record".equals(tableName)) {
                return this.baseMapper.initActivityProjectScaleRecordProfileId(batchSize);
            } else if ("remark_info".equals(tableName)) {
                return this.baseMapper.initRemarkInfoProfileId(batchSize);
            } else if ("cure_reserve_information".equals(tableName)) {
                return this.baseMapper.initProfileIdWithoutChangedBy(tableName, field, batchSize);
            } else {
                // 普通表处理
                return this.baseMapper.initPatientProfileBusinessProfileId(tableName, field, batchSize);
            }
        }
        if(MONGODB_EMR_TABLES.contains(tableName)){
            return ehpEmrMongoRepository.processPatientDataBatchV2(tableName, field,batchSize);
        }
        if(MONGODB_EHP_TABLES.contains(tableName)){
            return ehpMongoRepository.processPatientDataBatchV2(tableName, field,batchSize);
        }
        if(MONGODB_IM_TABLES.contains(tableName)){
            return ehpImMongoRepository.processPatientDataBatch(tableName, field,batchSize);
        }
        return 0;
    }

    private int doInitBusinessProfileIdsByIds(String tableName, String field, List<Long> toUpdateIds) {
        if (EHP_TABLES.contains(tableName)) {
            // 特殊表处理
            if ("activity_project_scale_record".equals(tableName)) {
                return this.baseMapper.initActivityProjectScaleRecordProfileIdByIds(toUpdateIds);
            } else if ("cure_reserve_information".equals(tableName)) {
                return this.baseMapper.initProfileIdWithoutChangedByByIds(tableName, field, toUpdateIds);
            } else {
                // 普通表处理
                return this.baseMapper.initPatientProfileBusinessProfileIdByIds(tableName, field, toUpdateIds);
            }
        }
        return 0;
    }

    /**
     * 获取 Redis 分布式锁
     */
    private boolean acquireLock(String lockKey) {
        try {
            Boolean acquired = redisTemplate.opsForValue().setIfAbsent(
                    lockKey, "locked",
                    patientProfileBusinessLockMinutes, TimeUnit.MINUTES);
            return Boolean.TRUE.equals(acquired);
        } catch (Exception e) {
            log.error("获取Redis锁失败: {}", lockKey, e);
            return false;
        }
    }

    /**
     * 释放 Redis 锁
     */
    private void releaseLock(String lockKey) {
        try {
            if (redisTemplate.hasKey(lockKey)) {
                redisTemplate.delete(lockKey);
            }
            log.info("释放Redis锁: {}", lockKey);
        } catch (Exception e) {
            log.error("释放Redis锁失败: {}", lockKey, e);
        }
    }

    @Override
    public List<PatientProfileBusinessVO> queryInitPatientProfileBusinessCount(InitPatientProfileBusinessDTO dto) {

        // 获取需要处理的表名列表
        List<String> tableNamesToQuery = getToQueryTableNames(dto);

        // 查询未初始化的数据量 及 已初始化的数据量
        return countToUpdateAndUpdated(tableNamesToQuery, dto.getPatientProfileBatchSize());
    }

    private List<PatientProfileBusinessVO> countToUpdateAndUpdated(List<String> tableNamesToQuery, Integer patientProfileBatchSize) {
        List<PatientProfileBusinessVO> resultList = new ArrayList<>();
        // 遍历需要处理的表名
        for (String tableName : tableNamesToQuery) {
            PatientProfileBusinessVO vo = new PatientProfileBusinessVO().setTableName(tableName).setHandleType(PatientProfileBusinessVO.HANDLE_TYPE_QUERY);
            resultList.add(vo);
            // 如果找不到表，则跳过该表
            if (!TABLE_FIELD_MAPPING.containsKey(tableName)) {
                vo.getFailDetails().add(String.format("表 %s 未找到，跳过处理", tableName));
                continue;
            }
            // 查询未初始化的数据量
            vo.setUpdatedCount(queryBusinessTableCount(tableName, false));
            vo.setToUpdateCount(queryBusinessTableCount(tableName, true));
            vo.setPatientProfileBatchSize(patientProfileBatchSize);
        }
        log.info("查询待处理和已处理的业务表数据量结果: {}", resultList);
        return resultList;
    }

    private static List<String> getToQueryTableNames(InitPatientProfileBusinessDTO dto) {
        List<String> tableNamesToQuery;
        if (CollectionUtil.isEmpty(dto.getTableNames())) {
            // 当未指定需要查询的业务表时，则查全部已有的业务表
            tableNamesToQuery = new ArrayList<>(TABLE_FIELD_MAPPING.keySet());
            log.info("未指定查询的业务表，将查询所有支持的业务表: {}", tableNamesToQuery);
        } else {
            tableNamesToQuery = dto.getTableNames();
        }
        return tableNamesToQuery;
    }

    /**
     * 查询业务表初始化数据量（封装特殊表处理）
     *
     * @param tableName       表名
     * @param isUninitialized true查询未初始化数据量，false查询已初始化数据量
     * @return 数据量
     */
    private int countBusinessTable(String tableName, String field, boolean isUninitialized) {

        if (EHP_TABLES.contains(tableName)) {
            // 特殊表处理
            if ("remark_info".equals(tableName)) {
                if (isUninitialized) {
                    return this.baseMapper.countUninitializedRemarkInfo();
                } else {
                    return this.baseMapper.countInitializedRemarkInfo();
                }
            } else {
                // 普通表处理
                if (isUninitialized) {
                    return this.baseMapper.countUninitializedBusiness(tableName, field);
                } else {
                    return this.baseMapper.countInitializedBusiness(tableName, field);
                }
            }
        }

        //mongodb的处理
        if (MONGODB_EMR_TABLES.contains(tableName)) {
            if (isUninitialized) {
                return ehpEmrMongoRepository.countUninitializedBusiness(tableName, field);
            } else {
                return ehpEmrMongoRepository.countInitializedBusiness(tableName, field);
            }
        }
        if (MONGODB_EHP_TABLES.contains(tableName)) {
            if (isUninitialized) {
                return ehpMongoRepository.countUninitializedBusiness(tableName, field);
            } else {
                return ehpMongoRepository.countInitializedBusiness(tableName, field);
            }
        }
        if (MONGODB_IM_TABLES.contains(tableName)) {
            if (isUninitialized) {
                return ehpImMongoRepository.countUninitializedBusiness(tableName, field);
            } else {
                return ehpImMongoRepository.countInitializedBusiness(tableName, field);
            }
        }

        return 0;
    }

    /**
     * 查询业务表初始化数据量（封装特殊表处理）
     *
     * @param tableName       表名
     * @param isUninitialized true查询未初始化数据量，false查询已初始化数据量
     * @return 数据量
     */
    private int queryBusinessTableCount(String tableName, boolean isUninitialized) {
        String field = TABLE_FIELD_MAPPING.get(tableName);


        //mongodb的处理
        if (MONGODB_EMR_TABLES.contains(tableName)) {
            if (isUninitialized) {
                return ehpEmrMongoRepository.countUninitializedBusiness(tableName, field);
            } else {
                return ehpEmrMongoRepository.countInitializedBusiness(tableName, field);
            }
        }
        if (MONGODB_EHP_TABLES.contains(tableName)) {
            if (isUninitialized) {
                return ehpMongoRepository.countUninitializedBusiness(tableName, field);
            } else {
                return ehpMongoRepository.countInitializedBusiness(tableName, field);
            }
        }
        if (MONGODB_IM_TABLES.contains(tableName)) {
            if (isUninitialized) {
                return ehpImMongoRepository.countUninitializedBusiness(tableName, field);
            } else {
                return ehpImMongoRepository.countInitializedBusiness(tableName, field);
            }
        }

        if(EHP_TABLES.contains(tableName)){
            // 特殊表处理
            if ("remark_info".equals(tableName)) {
                if (isUninitialized) {
                    return this.baseMapper.selectUninitializedRemarkInfoCount();
                } else {
                    return this.baseMapper.selectInitializedRemarkInfoCount();
                }
            } else {
                // 普通表处理
                if (isUninitialized) {
                    return this.baseMapper.selectUninitializedBusinessCount(tableName, field);
                } else {
                    return this.baseMapper.selectInitializedBusinessCount(tableName);
                }
            }
        }
        log.info("queryBusinessTableCount 查询表 {} 已初始化业务数据量失败，表不存在，字段: {}", tableName, field);
        return 0;
    }

    private List<Long> selectToHandleIds(String tableName, Integer maxSelectIdSize) {
        String field = TABLE_FIELD_MAPPING.get(tableName);
        if(EHP_TABLES.contains(tableName)){
            // 特殊表处理
            if ("remark_info".equals(tableName)) {
                return this.baseMapper.selectRemarkInfoBusinessIds(tableName, field, maxSelectIdSize);

            } else {
                // 普通表处理
                return this.baseMapper.selectBusinessIds(tableName, field, maxSelectIdSize);

            }
        }
        log.info("queryBusinessTableCount 查询表 {} 已初始化业务数据量失败，表不存在，字段: {}", tableName, field);
        return Collections.emptyList();
    }


    /**
     * 处理业务表的就诊人字段初始化
     *
     * @param tableNames 需要处理的业务表名列表
     * @return 处理的记录数
     */
    private Integer processBusinessTables(List<String> tableNames) {
        AtomicInteger totalCount = new AtomicInteger(0);
        // 使用线程池并行处理各个表
        ExecutorService executorService = Executors.newFixedThreadPool(
                Math.min(tableNames.size(), Runtime.getRuntime().availableProcessors()));

        List<CompletableFuture<Integer>> futures = new ArrayList<>();
        for (String tableName : tableNames) {
            CompletableFuture<Integer> future = CompletableFuture.supplyAsync(() -> {
                try {
                    log.info("开始处理业务表: {}", tableName);

                    String field = TABLE_FIELD_MAPPING.get(tableName);

                    // 如果找不到表对应的字段，则跳过该表
                    if (StringUtils.isBlank(field)) {
                        log.warn("未找到业务表 {} 对应的字段，跳过处理", tableName);
                        return 0;
                    }
                    // 分批处理该表
                    int tableProcessedCount = processTableInBatches(tableName, field);
                    log.info("处理业务表 {} 完成，更新记录数: {}", tableName, tableProcessedCount);
                    return tableProcessedCount;
                } catch (Exception e) {
                    log.error("处理业务表 {} 异常", tableName, e);
                    return 0;
                }
            }, executorService);
            futures.add(future);
        }
        // 等待所有表处理完成
        CompletableFuture<Void> allFutures = CompletableFuture.allOf(
                futures.toArray(new CompletableFuture[0]));
        try {
            allFutures.join();
            // 统计总处理记录数
            for (CompletableFuture<Integer> future : futures) {
                totalCount.addAndGet(future.get());
            }
        } catch (Exception e) {
            log.error("处理业务表过程中发生异常", e);
        } finally {
            executorService.shutdown();
        }
        return totalCount.get();
    }

    /**
     * 分批处理单个表的数据
     *
     * @param tableName 表名
     * @param field     字段名
     * @return 处理的记录数
     */
    private int processTableInBatches(String tableName, String field) {
        int tableProcessedCount = 0;
        int batchSize = businessTableBatchSize; // 每批处理记录数从配置文件获取
        Long lastId = 0L;
        try {
            // 获取表中的最大ID，用于控制分批处理的结束条件
            Long maxId = this.baseMapper.selectMaxIdByTableName(tableName);
            if (maxId == null || maxId <= 0) {
                log.info("表 {} 中没有数据或无法获取最大ID，跳过处理", tableName);
                return 0;
            }
            log.info("开始分批处理表 {}，最大ID: {}, 批次大小: {}", tableName, maxId, batchSize);
            // 分批处理直到处理完所有记录
            while (lastId < maxId) {
                try {
                    // 执行一批更新操作
                    int count = 0;
                    // 特殊表处理
                    if ("activity_project_scale_record".equals(tableName)) {
                        count = this.baseMapper.initActivityProjectScaleRecordBatch(lastId, batchSize);
                    } else if ("remark_info".equals(tableName)) {
                        count = this.baseMapper.initRemarkInfoBatch(lastId, batchSize);
                    } else {
                        // 普通表处理
                        count = this.baseMapper.initPatientProfileBusinessBatch(
                                tableName, field, lastId, batchSize);
                    }
                    tableProcessedCount += count;
                    // 更新lastId为当前批次的最大ID
                    lastId += batchSize;
                    log.info("表 {} 处理进度: 已处理 {} 条记录, 当前ID: {}/{}",
                            tableName, tableProcessedCount, lastId, maxId);
                    // 如果当前批次没有处理任何记录，说明可能已经处理完所有未初始化的记录
                    if (count == 0) {
                        // 检查是否还有未处理的记录
                        int remainingCount = queryBusinessTableCount(tableName, true);
                        if (remainingCount == 0) {
                            log.info("表 {} 中所有记录已处理完成", tableName);
                            break;
                        }
                    }
                    // 做适当延迟
                    Thread.sleep(businessTableProcessDelay);
                } catch (Exception e) {
                    log.error("处理表 {} 的批次数据时发生异常，lastId: {}", tableName, lastId, e);
                    // 发生异常时继续处理下一批，避免因为个别批次失败导致整个表处理中断
                    lastId += batchSize;
                }
            }
            log.info("表 {} 分批处理完成，总共处理 {} 条记录", tableName, tableProcessedCount);
        } catch (Exception e) {
            log.error("获取表 {} 最大ID或处理过程中发生异常", tableName, e);
        }
        return tableProcessedCount;
    }


    private void preloadExistCityInfo() {
        List<CmsCity> cmsCities = cmsCityMapper.selectList(Wrappers.<CmsCity>lambdaQuery().eq(CmsCity::getAvailable, 1).select(CmsCity::getId, CmsCity::getName, CmsCity::getFullName));
        cmsCityMap = cmsCities.stream().collect(Collectors.toMap(CmsCity::getId, Function.identity(), (v1, v2) -> v1));
    }

    /**
     * 启动锁续期线程
     */
    private void startLockRenewal() {
        isRunning = true;
        lockRenewalThread = new Thread(() -> {
            while (isRunning) {
                try {
                    // 每30秒续期一次
                    Thread.sleep(30000);

                    if (Boolean.TRUE.equals(redisTemplate.hasKey(RedisKeyUtils.INIT_LOCK_KEY))) {
                        redisTemplate.expire(RedisKeyUtils.INIT_LOCK_KEY, patientProfileLockMinutes, TimeUnit.MINUTES);
                        log.debug("分布式锁续期成功");
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    log.warn("锁续期线程被中断");
                    break;
                } catch (Exception e) {
                    log.error("锁续期异常", e);
                }
            }
        }, "Lock-Renewal-Thread");

        lockRenewalThread.setDaemon(true);
        lockRenewalThread.start();
        log.info("锁续期线程已启动");
    }

    /**
     * 停止锁续期线程
     */
    private void stopLockRenewal() {
        isRunning = false;
        if (lockRenewalThread != null && lockRenewalThread.isAlive()) {
            lockRenewalThread.interrupt();
            log.info("锁续期线程已停止");
        }
    }

    /**
     * 预加载已存在的就诊人数据
     */
    private void preloadExistingProfiles() {
        log.info("开始预加载已存在的就诊人数据");
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();

        int offset = 0;
        int batchSize = 5000;

        processedUserIds.clear();
        while (true) {
            try {
                // 分页查询已存在的就诊人用户ID
                List<Long> existingUserIds = this.baseMapper.selectExistingUserIds(offset, batchSize);
                if (CollectionUtil.isEmpty(existingUserIds)) {
                    break;
                }

                // 添加到已处理集合
                processedUserIds.addAll(existingUserIds);
                offset += batchSize;

                log.info("已预加载 {} 条就诊人记录", processedUserIds.size());
            } catch (Exception e) {
                log.error("开始预加载已存在的就诊人数据 出现异常", e);
                break;
            }
        }

        stopWatch.stop();
        log.info("预加载完成，共加载 {} 条就诊人记录，耗时: {}ms",
                processedUserIds.size(), stopWatch.getTotalTimeMillis());
    }

    /**
     * 处理特定用户ID列表
     */
    private void processSpecificUsers(List<Long> ucUserIds, PatientProfileSelfInitVO vo) {
        log.info("开始处理指定用户，数量: {}", ucUserIds.size());

        // 过滤掉已处理的用户
        List<Long> toInitUserIds = ucUserIds.stream()
                .filter(userId -> !processedUserIds.contains(userId))
                .collect(Collectors.toList());

        Integer batchSize = getBatchSize(vo);
        vo.setToUpdateCountFilter(toInitUserIds.size());
        vo.setHandleFailCount(vo.getToUpdateCountFilter());
        vo.setHandleSuccessCount(0);
        vo.setCalculatedHandleTimes((int) Math.ceil((double) vo.getToUpdateCountFilter() / batchSize));
        vo.setActualHandleTimes(0);
        log.info("开始批量处理：vo = {}", vo);
        for (int i = 0; i < toInitUserIds.size(); i += batchSize) {
            log.info("表 {} 分批处理中，处理进度 {} / {}, vo={}", vo.getTableName(), vo.getActualHandleTimes(), vo.getCalculatedHandleTimes(), vo);
            if (stopSwitch > 0) {
                vo.setEndType(PatientProfileSelfInitVO.BREAK_TYPE_STOP);
                break;
            }
            int end = Math.min(i + batchSize, toInitUserIds.size());
            List<Long> batchUserIds = toInitUserIds.subList(i, end);

            int processed = processUserIdsBatch(batchUserIds, vo, false, null);
            vo.setHandleSuccessCount(vo.getHandleSuccessCount() + processed);
            vo.setHandleFailCount(vo.getHandleFailCount() - processed);
            vo.setActualHandleTimes(vo.getActualHandleTimes() + 1);
        }

    }

    /**
     * 处理所有用户
     */
    private void processAllUsers(PatientProfileSelfInitVO vo) {
        log.info("开始处理所有患者数据  vo ={}", vo);

        // 先获取需要处理的总数
        Integer maxSelectCount = businessHandleBatchSize;
        Integer batchSize = getBatchSize(vo);

        vo.setToUpdateCountFilter(vo.getToUpdateCount().intValue());
        vo.setHandleSuccessCount(0);
        vo.setHandleFailCount(vo.getToUpdateCountFilter());
        vo.setCalculatedHandleTimes((int) Math.ceil((double) vo.getToUpdateCountFilter() / batchSize));
        vo.setActualHandleTimes(0);
        List<Long> ucPatientIds = new ArrayList<>();
        // 分批查询和处理
        while (true) {
            try {
                if (CollectionUtil.isEmpty(ucPatientIds)) {
                    ucPatientIds = patientMapper.selectToUpdateUcPatientIds(maxSelectCount);
                    if (CollectionUtil.isEmpty(ucPatientIds)) {
                        endProcessingInitProfileId(vo, PatientProfileSelfInitVO.BREAK_TYPE_UPDATE_NONE);
                        log.info("表 {} 处理完成，共处理 {} 条数据", vo.getTableName(), vo.getHandleSuccessCount());
                        break;
                    }
                }

                // 过滤掉已处理的用户
                // ucPatientIds = ucPatientIds.stream().filter(userId -> userId != null && userId > 0).filter(userId -> !processedUserIds.contains(userId)).distinct().collect(Collectors.toList());

                Map<Long, List<Patient>> userPatientsMap = getUserPatientsMap(ucPatientIds);

                // 处理数据  将 mysqlIds 分割成即将要处理的数据（batchSize） 和 剩下的数据
                List<List<Long>> split = CollectionUtil.split(ucPatientIds, batchSize);

                for (List<Long> userIdsToProcess : split) {
                    long begin = System.currentTimeMillis();
                    // 执行更新操作 根据ids更新   breakFlag = true  出现问题立马报错结束
                    // 根据 userPatientsMap 获取 userIdsToProcess 对应的 Patients
                    int processed = processUserIdsBatch(userIdsToProcess, vo, true, userPatientsMap);
                    int updateCount = userIdsToProcess.size();
                    // 变量值更新
                    vo.setHandleSuccessCount(vo.getHandleSuccessCount() + updateCount);
                    vo.setHandleFailCount(vo.getHandleFailCount() - updateCount);
                    vo.setActualHandleTimes(vo.getActualHandleTimes() + 1);
                    log.info("表 {} 分批处理中，处理进度 {} / {}, count={}, 耗时={}ms, vo={}", vo.getTableName(), vo.getActualHandleTimes(), vo.getCalculatedHandleTimes(), processed, (System.currentTimeMillis() - begin), vo);

                    // 处理结束循环条件
                    if (endConditionMet(vo, userIdsToProcess.size())) {
                        return;
                    }

                    // 适当延迟
                    // Thread.sleep(businessTableProcessDelay);
                }
                ucPatientIds.clear();
                userPatientsMap.clear();
                userPatientsMap = null;
                System.gc();
                printMemory(vo);
            } catch (Exception e) {
                log.error("开始处理所有患者数据 过程中出现异常 ", e);
                break;
            }
        }
    }

    // 内存监控方法
    private void printMemory(PatientProfileSelfInitVO vo) {
        Runtime runtime = Runtime.getRuntime();
        long totalMemory = runtime.totalMemory();
        long freeMemory = runtime.freeMemory();
        long usedMemory = totalMemory - freeMemory;
        long maxMemory = runtime.maxMemory();

        log.info("内存: 已使用={}MB, 空闲={}MB, 总={}MB, 最大={}MB, vo={}",
                usedMemory / 1024 / 1024,
                freeMemory / 1024 / 1024,
                totalMemory / 1024 / 1024,
                maxMemory / 1024 / 1024,
                vo);
    }

    private Map<Long, List<Patient>> getUserPatientsMap(List<Long> ucPatientIds) {
        List<Patient> patients = patientMapper.selectByUcUserIds(ucPatientIds);
        return patients.stream()
                .collect(Collectors.groupingBy(Patient::getUcUserId));
    }

    private Integer getBatchSize(PatientProfileSelfInitVO vo) {
        Integer batchSize = vo.getPatientProfileBatchSize();
        if (batchSize == null || batchSize <= 0) {
            batchSize = patientProfileBatchSize;
        }
        return batchSize;
    }

    private boolean endConditionMet(PatientProfileSelfInitVO vo, int finalToUpdateCount) {

        // 结束条件 避免出现问题时死循环  1 无待处理数据  2 更新总数量超过待处理数量时跳出  3 处理总次数大于应该处理次数时跳出
        if (stopSwitch > 0) {
            endProcessingInitProfileId(vo, PatientProfileSelfInitVO.BREAK_TYPE_STOP);
            return true;
        }

        if (finalToUpdateCount == 0) {
            endProcessingInitProfileId(vo, PatientProfileSelfInitVO.BREAK_TYPE_NONE_TO_UPDATE);
            return true;
        }

        if (vo.getHandleSuccessCount() >= vo.getToUpdateCountFilter()) {
            endProcessingInitProfileId(vo, PatientProfileSelfInitVO.BREAK_TYPE_OVER_NUM);
            return true;
        }

        if (vo.getActualHandleTimes() > vo.getCalculatedHandleTimes()) {
            endProcessingInitProfileId(vo, PatientProfileSelfInitVO.BREAK_TYPE_OVER_TIMES);
            return true;
        }
        return false;
    }

    private void endProcessingInitProfileId(PatientProfileSelfInitVO vo, Integer endType) {
        // 说明已处理完成  最后查询一次数据校验
        vo.setFinalToUpdateCount(patientMapper.countUsersWithoutProfile().intValue());
        vo.setEndType(endType);
    }

    /**
     * 处理一批用户ID
     */
    private int processUserIdsBatch(List<Long> userIds, PatientProfileSelfInitVO vo, boolean breakFlag, Map<Long, List<Patient>> userPatientsMap) {
        userIds = new ArrayList<>(new HashSet<>(userIds));
        if (CollectionUtil.isEmpty(userIds)) {
            return 0;
        }

        // 批量查询患者数据
        if (CollectionUtil.isEmpty(userPatientsMap)) {
            List<Patient> patients = patientMapper.selectByUcUserIds(userIds);
            if (CollectionUtil.isEmpty(patients)) {
                return 0;
            }
            // 按用户ID分组
            userPatientsMap = patients.stream().collect(Collectors.groupingBy(Patient::getUcUserId));
        }

        // 批量处理，生成就诊人数据
        List<PatientProfile> profilesToSave = new ArrayList<>();
        for (Long userId : userIds) {
            List<Patient> userPatients = userPatientsMap.get(userId);
            if (CollectionUtil.isEmpty(userPatients)) {
                continue;
            }

            Patient patient = selectProperPatient(userPatients);
            if (patient == null) {
                continue;
            }

            // 创建就诊人
            PatientProfile profile = createSelfProfile(patient);
            profilesToSave.add(profile);
        }

        // 批量保存
        if (CollectionUtil.isNotEmpty(profilesToSave)) {
            try {
                if (vo.getUpdateFlag() > 0) {
                    long updateTime = System.currentTimeMillis();
                    this.saveBatch(profilesToSave);
                    log.info("表 patient_profile 分批处理中，批量保存就诊人耗时 {} ms, count={}", System.currentTimeMillis() - updateTime, profilesToSave.size());
                }
                // 添加到已处理集合
                List<Long> processedIds = profilesToSave.stream().map(PatientProfile::getId).collect(Collectors.toList());
//                processedUserIds.addAll(processedIds);
                return processedIds.size();
            } catch (Exception e) {
                log.error("批量保存就诊人失败", e);
                if (breakFlag) {
                    throw new BusinessException("批量保存就诊人失败");
                }
                return 0;
            }
        }

        return 0;
    }

    /**
     * 处理一批用户ID
     */
    private int processUserIdsSaveOrUpdateBatch(List<Long> userIds, PatientProfileSelfInitVO vo) {
        userIds = new ArrayList<>(new HashSet<>(userIds));
        if (CollectionUtil.isEmpty(userIds)) {
            return 0;
        }

        // 批量查询患者数据
        List<Patient> patients = patientMapper.selectByUcUserIds(userIds);
        if (CollectionUtil.isEmpty(patients)) {
            return 0;
        }

        // 按用户ID分组
        Map<Long, List<Patient>> userPatientsMap = patients.stream()
                .collect(Collectors.groupingBy(Patient::getUcUserId));

        // 批量处理，生成就诊人数据
        List<PatientProfile> profilesToSave = new ArrayList<>();
        for (Long userId : userIds) {
            List<Patient> userPatients = userPatientsMap.get(userId);
            if (CollectionUtil.isEmpty(userPatients)) {
                continue;
            }

            Patient patient = selectProperPatient(userPatients);
            if (patient == null) {
                continue;
            }

            // 创建就诊人
            PatientProfile profile = createSelfProfile(patient);
            profilesToSave.add(profile);
        }

        // 批量保存
        if (CollectionUtil.isNotEmpty(profilesToSave)) {
            try {
                List<PatientProfile> toUpdate = profilesToSave.stream().filter(i -> processedUserIds.contains(i.getUcPatientId())).collect(Collectors.toList());
                List<PatientProfile> toSave = profilesToSave.stream().filter(i -> !processedUserIds.contains(i.getUcPatientId())).collect(Collectors.toList());
                log.info("开始保存数据：toUpdate.size={}, toUpdate.size={}", toUpdate.size(), toSave.size());

                if (vo.getUpdateFlag() > 0) {
                    if (CollectionUtil.isNotEmpty(toSave)) {
                        try {
                            this.saveBatch(profilesToSave);
                        } catch (Exception e) {
                            List<Long> errorUcPatientIds = profilesToSave.stream().map(PatientProfile::getUcPatientId).collect(Collectors.toList());
                            log.error("批量保存时发生异常，按saveOrUpdate降级处理, profilesToSave.size={}, errorUcPatientIds={}", profilesToSave.size(), errorUcPatientIds, e);
                            this.saveOrUpdateBatch(profilesToSave);
                        }
                    }
                    if (CollectionUtil.isNotEmpty(toUpdate)) {
                        this.updateBatchById(toUpdate);
                    }
                }
                // 添加到已处理集合
                List<Long> processedIds = profilesToSave.stream().map(PatientProfile::getId).collect(Collectors.toList());
                processedUserIds.addAll(processedIds);
                return processedIds.size();
            } catch (Exception e) {
                log.error("批量保存就诊人失败", e);
                return 0;
            }
        }

        return 0;
    }

    /**
     * 选择合适的patient记录
     * 规则：如果有agency_id=2的记录，优先选择；否则选择任意一条
     */
    private Patient selectProperPatient(List<Patient> patients) {
        if (CollectionUtil.isEmpty(patients)) {
            return null;
        }
        if (patients.size() > 1) {
            // patients排序 根据agencyId倒序
            patients.sort(Comparator.comparingInt(Patient::getAgencyId).reversed());
        }
        return patients.get(0);

//        // 优先查找agency_id=2的记录
//        Optional<Patient> agency2Patient = patients.stream()
//                .filter(p -> p.getAgencyId() != null && p.getAgencyId() == 2)
//                .findFirst();
//
//        // 如果没有agency_id=2的记录，返回第一条
//        return agency2Patient.orElseGet(() -> patients.get(0));
    }


    /**
     * 更新本人就诊人信息
     */
    private PatientProfile updateSelfProfile(PatientProfile existingProfile, Patient patient) {
        // 更新基本信息
        existingProfile.setPatientProfileName(patient.getName());
        if (StrUtil.isEmpty(existingProfile.getPatientProfileName())) {
            existingProfile.setPatientProfileName(patient.getNickName());
        }
        existingProfile.setIdCard(patient.getIdCard());
        existingProfile.setGender(patient.getGender() == null ? 2 : patient.getGender());
        existingProfile.setAge(patient.getAge());
        existingProfile.setPhone(patient.getPhone());
        existingProfile.setCityId(patient.getCityId());

        if (patient.getCityId() != null && patient.getCityId() > 0) {
            CmsCity cmsCity = cmsCityMap.get(patient.getCityId());
            if (cmsCity != null) {
                existingProfile.setCityName(cmsCity.getName());
            }
        }

        // 更新拼音字段
        existingProfile.setFirstNamePinyin(generateFirstNamePinyin(existingProfile.getPatientProfileName()));
        existingProfile.setFullNamePinyin(generateFullNamePinyin(existingProfile.getPatientProfileName()));

        // 保持本人关系、默认状态和有效状态
        existingProfile.setRelation(0);
        existingProfile.setDefaultProfile(1);
        existingProfile.setProfileStatus(0);

        return existingProfile;
    }

    /**
     * 创建本人就诊人
     */
    private PatientProfile createSelfProfile(Patient patient) {
        PatientProfile profile = new PatientProfile();

        // 特殊处理就诊人为本人的数据  id手动赋值为ucPatientId
        profile.setId(patient.getUcUserId());

        // 设置基本信息
        profile.setUcPatientId(patient.getUcUserId());
        profile.setPatientProfileName(patient.getName());
        if (StrUtil.isEmpty(profile.getPatientProfileName())) {
            profile.setPatientProfileName(patient.getNickName());
        }
        profile.setIdCard(patient.getIdCard());
        profile.setGender(patient.getGender() == null ? 2 : patient.getGender());
        profile.setAge(patient.getAge());
        profile.setPhone(patient.getPhone());
        profile.setCityId(patient.getCityId());
        if (patient.getCityId() != null && patient.getCityId() > 0) {
            CmsCity cmsCity = cmsCityMap.get(patient.getCityId());
            if (cmsCity != null) {
                profile.setCityName(cmsCity.getName());
            }
        }

        // 设置关系为本人  本人就诊人设为默认  设置状态
        profile.setRelation(0);
        profile.setDefaultProfile(1);
        profile.setProfileStatus(0);

        // 设置操作信息  系统操作
        profile.setCreatedBy(0L);
        profile.setChangedBy(0L);
        profile.setCreatedAt(patient.getCreatedAt());

        // 设置拼音字段
        profile.setFirstNamePinyin(generateFirstNamePinyin(profile.getPatientProfileName()));
        profile.setFullNamePinyin(generateFullNamePinyin(profile.getPatientProfileName()));

        // 不处理地区
        // profile.setRegion(patient.getRegion());
        return profile;
    }

    /**
     * 生成姓名首字母拼音（使用Hutool工具）
     */
    private String generateFirstNamePinyin(String name) {
        if (StringUtils.isBlank(name)) {
            return "";
        }

        try {
            // 使用Hutool获取拼音首字母
            String upperCase = PinyinUtil.getFirstLetter(name, "").toUpperCase();

            // 截取 upperCase 最长 32 个字符
            upperCase = upperCase.substring(0, Math.min(upperCase.length(), 32));
            return upperCase;
        } catch (Exception e) {
            log.warn("生成拼音首字母失败: {}", name, e);
            // 失败时使用简单实现
            return String.valueOf(name.charAt(0)).toUpperCase();
        }
    }

    /**
     * 生成姓名全拼（使用Hutool工具）
     */
    private String generateFullNamePinyin(String name) {
        if (StringUtils.isBlank(name)) {
            return "";
        }

        try {
            // 使用Hutool获取全拼
            String fullName = PinyinUtil.getPinyin(name, "").replaceAll(" ", "");
            // 截取 fullName 最长 128 个字符
            fullName = fullName.substring(0, Math.min(fullName.length(), 128));
            return fullName;
        } catch (Exception e) {
            log.warn("生成全拼失败: {}", name, e);
            // 失败时返回原姓名
            return name;
        }
    }

}