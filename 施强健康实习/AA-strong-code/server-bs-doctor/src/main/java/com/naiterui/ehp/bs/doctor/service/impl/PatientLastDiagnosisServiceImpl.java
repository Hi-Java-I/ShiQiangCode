package com.naiterui.ehp.bs.doctor.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.google.common.collect.Lists;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bs.doctor.domain.PatientLastDiagnosisEntity;
import com.naiterui.ehp.bs.doctor.mapper.PatientLastDiagnosisMapper;
import com.naiterui.ehp.bs.doctor.service.PatientLastDiagnosisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 患者的最新诊断信息
 *
 * @author liuqiuyi
 * @date 2025/7/3 17:52
 */
@Slf4j
@Service
public class PatientLastDiagnosisServiceImpl extends ServiceImpl<PatientLastDiagnosisMapper, PatientLastDiagnosisEntity> implements PatientLastDiagnosisService {
    private static final String PATIENT_LAST_DIAGNOSIS_STR = "naiterui-dr|intelligent_label_*_diagnosis";

    private static final String DOCTOR_PATIENT_LAST_DIAGNOSIS_STR = "naiterui-dr|intelligent_label_%s_diagnosis";

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 写入诊断
     *
     * @param doctorId
     * @param patientId
     * @param diagnosisList
     * @author liuqiuyi
     * @date 2025/7/3 17:58
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void putDiagnosis(Long doctorId, Long patientId, List<String> diagnosisList) {
        if (Objects.isNull(doctorId) || Objects.isNull(patientId) || CollectionUtil.isEmpty(diagnosisList)) {
            log.warn("写入诊断时参数为空,doctorId:{},patientId:{},diagnosisList:{}", doctorId, patientId, JSONUtil.toJsonStr(diagnosisList));
            return;
        }
        // 删除旧数据,插入新数据
        lambdaUpdate().set(PatientLastDiagnosisEntity::getDelFlag, DelFlagEnum.YES.getValue())
                .set(PatientLastDiagnosisEntity::getChangedBy, doctorId)
                .set(PatientLastDiagnosisEntity::getChangedAt, new Date())
                .eq(PatientLastDiagnosisEntity::getDoctorId, doctorId)
                .eq(PatientLastDiagnosisEntity::getPatientId, patientId)
                .eq(PatientLastDiagnosisEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .update();
        PatientLastDiagnosisEntity lastDiagnosisEntity = PatientLastDiagnosisEntity.builder()
                .doctorId(doctorId)
                .patientId(patientId)
                .diagnosisJson(JSONUtil.toJsonStr(diagnosisList))
                .createdBy(doctorId)
                .createdAt(new Date())
                .changedBy(doctorId)
                .changedAt(new Date())
                .build();
        save(lastDiagnosisEntity);
    }

    /**
     * 根据医生Id和患者Id查询诊断信息
     *
     * @param doctorId
     * @param patientIds
     * @author liuqiuyi
     * @date 2025/7/3 19:23
     */
    @Override
    public List<PatientLastDiagnosisEntity> queryDiagnosisByDoctorIdAndPatientIds(Long doctorId, List<Long> patientIds) {
        if (Objects.isNull(doctorId) || CollectionUtil.isEmpty(patientIds)) {
            log.warn("获取诊断时参数为空,doctorId:{},patientIds:{}", doctorId, JSONUtil.toJsonStr(patientIds));
            return Lists.newArrayList();
        }
        return lambdaQuery().eq(PatientLastDiagnosisEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(PatientLastDiagnosisEntity::getDoctorId, doctorId)
                .in(PatientLastDiagnosisEntity::getPatientId, patientIds)
                .list();
    }

    /**
     * 根据医生Id和患者Id查询诊断信息,转成map
     *
     * @param doctorId
     * @param patientIds
     * @author liuqiuyi
     * @date 2025/7/3 19:23
     */
    @Override
    public Map<Long, PatientLastDiagnosisEntity> queryDiagnosisByDoctorIdAndPatientIdsToMap(Long doctorId, List<Long> patientIds) {
        return queryDiagnosisByDoctorIdAndPatientIds(doctorId, patientIds)
                .stream().collect(Collectors.toMap(PatientLastDiagnosisEntity::getPatientId, dto -> dto, (v1, v2) -> v2));
    }

    /**
     * 根据医生Id和患者Id查询诊断信息,只返回诊断信息,转成map
     *
     * @param doctorId
     * @param patientIds
     * @author liuqiuyi
     * @date 2025/7/3 19:23
     */
    @Override
    public Map<Long, List<String>> queryByDoctorIdAndPatientIdsToDiagnosisMap(Long doctorId, List<Long> patientIds) {
        return queryDiagnosisByDoctorIdAndPatientIds(doctorId, patientIds)
                .stream().collect(Collectors.toMap(PatientLastDiagnosisEntity::getPatientId, dto -> JSONUtil.toList(dto.getDiagnosisJson(), String.class), (v1, v2) -> v2));
    }

    /**
     * 数据修复接口，从redis中获取内容，存储到数据库中
     *
     * @author liuqiuyi
     * @date 2025/7/3 19:49
     */
    @Override
    @Deprecated
    public void diagnosisRedisInfoToSaveDb(Long doctorId, Integer setExpire) {
        if (Objects.nonNull(doctorId)) {
            String patientLastDiagnosisKey = String.format(DOCTOR_PATIENT_LAST_DIAGNOSIS_STR, doctorId);
            doGetRedisInfoToSaveDb(patientLastDiagnosisKey, setExpire);
        } else {
            // 1.通过scan获取符合条件的key
            List<String> patientLastDiagnosisKeyList = scanKeys(PATIENT_LAST_DIAGNOSIS_STR, 2000);
            if (CollectionUtil.isEmpty(patientLastDiagnosisKeyList)) {
                log.info("医患最后一次诊断key获取为空，不处理");
                return;
            }
            // 2.循环处理每一个key
            for (String patientLastDiagnosisKey : patientLastDiagnosisKeyList) {
                doGetRedisInfoToSaveDb(patientLastDiagnosisKey, setExpire);
            }
            log.info("医患最后一次诊断同步到DB全部完成，共处理了：{} 条数据", patientLastDiagnosisKeyList.size());
        }
    }

    private void doGetRedisInfoToSaveDb(String patientLastDiagnosisKey, Integer setExpire) {
        try {
            // 获取医生Id
            Long doctorId = Long.valueOf(patientLastDiagnosisKey.split("_")[2]);
            Map<String, Object> patientIdDiagnosisListMap = RedisUtil.hashOps().hgetAllObject(patientLastDiagnosisKey);

            List<PatientLastDiagnosisEntity> doctorPatientDiagnosisList = Lists.newArrayListWithCapacity(patientIdDiagnosisListMap.size());
            patientIdDiagnosisListMap.forEach((patientIdStr, diagnosisListObj) -> {
                PatientLastDiagnosisEntity lastDiagnosisEntity = PatientLastDiagnosisEntity.builder()
                        .doctorId(doctorId)
                        .patientId(Long.valueOf(patientIdStr))
                        .diagnosisJson(JSONUtil.toJsonStr(diagnosisListObj))
                        .createdBy(doctorId)
                        .createdAt(new Date())
                        .changedBy(doctorId)
                        .changedAt(new Date())
                        .build();
                doctorPatientDiagnosisList.add(lastDiagnosisEntity);
            });
            saveBatch(doctorPatientDiagnosisList);
            // 设置1小时有效期
            if (Objects.equals(setExpire, 1)) {
                redisTemplate.expire(patientLastDiagnosisKey, 3600 + RandomUtil.randomInt(1, 30), TimeUnit.SECONDS);
            }
            log.info("医患最后一次诊断同步DB完成，参数为：{}", patientLastDiagnosisKey);
        } catch (Exception e) {
            log.error("医患最后一次诊断数据修复失败，参数为：{}", patientLastDiagnosisKey, e);
        }
    }


    public List<String> scanKeys(String pattern, int count) {
        return redisTemplate.execute((RedisCallback<List<String>>) connection -> {
            List<String> keys = new ArrayList<>();
            Cursor<byte[]> cursor = connection.scan(ScanOptions.scanOptions()
                    .match(pattern)
                    .count(count)
                    .build());

            while (cursor.hasNext()) {
                keys.add(new String(cursor.next()));
            }

            try {
                cursor.close();
            } catch (Exception e) {
                // 处理关闭异常
                log.error("redis执行scanKeys失败，参数为：{}", pattern, e);
            }

            return keys;
        });
    }
}
