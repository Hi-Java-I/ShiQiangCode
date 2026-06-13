package com.naiterui.ehp.bs.recommend.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.naiterui.ehp.bs.recommend.bean.entity.PatientLastDiagnosisEntity;
import com.naiterui.ehp.bs.recommend.mapper.PatientLastDiagnosisMapper;
import com.naiterui.ehp.bs.recommend.service.PatientLastDiagnosisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * 患者的最新诊断信息
 *
 * @author liuqiuyi
 * @date 2025/7/3 17:52
 */
@Slf4j
@Service
public class PatientLastDiagnosisServiceImpl extends ServiceImpl<PatientLastDiagnosisMapper, PatientLastDiagnosisEntity> implements PatientLastDiagnosisService {
    @Autowired
    private RedisTemplate<String, String> stringRedisTemplate;

    /**
     * 写入诊断+锁
     *
     * @param doctorId
     * @param patientId
     * @param diagnosisList
     * @author liuqiuyi
     * @date 2025/8/28 11:11
     */
    @Override
    public void putDiagnosisAsLock(Long doctorId, Long patientId, List<String> diagnosisList) {
        String lockKey = RedisKeyGenerator.putDiagnosisByDoctorIdCacheKey(doctorId);
        String lockValue = Thread.currentThread().getId() + ":" + System.currentTimeMillis();
        try {
            Boolean locked = stringRedisTemplate.opsForValue().setIfAbsent(lockKey, lockValue);
            if (Objects.isNull(locked) || Boolean.FALSE.equals(locked)) {
                log.warn("写入医患最后一次诊断信息，未获取到锁不处理，参数为：doctorId:{}, patientId:{}, diagnosisList:{}", doctorId, patientId, JSONUtil.toJsonStr(diagnosisList));
                return;
            }
            stringRedisTemplate.expire(lockKey, 3, TimeUnit.SECONDS);
            SpringUtil.getBean(PatientLastDiagnosisService.class).putDiagnosis(doctorId, patientId, diagnosisList);
        } catch (Exception e) {
            log.error("写入医患最后一次诊断信息出现异常", e);
        } finally {
            String redisLockValue = stringRedisTemplate.opsForValue().get(lockKey);
            if (lockValue.equals(redisLockValue)) {
                stringRedisTemplate.delete(lockKey);
            }
        }
    }

    /**
     * 写入诊断，独立事务不影响主流程
     *
     * @param doctorId
     * @param patientId
     * @param diagnosisList
     * @author liuqiuyi
     * @date 2025/7/3 17:58
     */
    @Override
    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRES_NEW)
    public void putDiagnosis(Long doctorId, Long patientId, List<String> diagnosisList) {
        log.info("写入医患最后一次诊断信息，参数为：doctorId:{},patientId:{},diagnosisList:{}", doctorId, patientId, JSONUtil.toJsonStr(diagnosisList));
        if (Objects.isNull(doctorId) || Objects.isNull(patientId) || CollectionUtil.isEmpty(diagnosisList)) {
            return;
        }
        try {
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
        } catch (Exception e) {
            log.error("写入医患最后一次诊断信息失败，参数为：doctorId:{},patientId:{},diagnosisList:{}", doctorId, patientId, JSONUtil.toJsonStr(diagnosisList), e);
        }
    }
}
