package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.dynamic.datasource.toolkit.DynamicDataSourceContextHolder;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.cycle.enums.DiseaseCourseCycleBusinessTypeEnum;
import com.drstrong.health.assistant.cycle.msg.StartDiseaseCourseCycleMqMsg;
import com.drstrong.health.assistant.cycle.msg.StopDiseaseCourseCycleMqMsg;
import com.drstrong.health.assistant.dao.DiseaseCourseCycleDao;
import com.drstrong.health.assistant.dto.trace.DiseaseCourseCycleEventDto;
import com.drstrong.health.assistant.entity.DiseaseCourseCycleEntity;
import com.drstrong.health.assistant.enums.CycleStatusEnum;
import com.drstrong.health.assistant.service.DiseaseCourseCycleService;
import com.drstrong.health.assistant.service.eventtrace.DiseaseCourseCycleTraceFactory;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.RedisKeyGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * 全病程周期 service
 *
 * @author liuqiuyi
 * @date 2024/11/12 15:16
 */
@Service
@Slf4j
@DS("ehp")
public class DiseaseCourseCycleServiceImpl extends ServiceImpl<DiseaseCourseCycleDao, DiseaseCourseCycleEntity> implements DiseaseCourseCycleService {
    private static final LocalDateTime DEFAULT_DATE_TIME = LocalDateTimeUtil.parse("1970-01-01 08:00:00", "yyyy-MM-dd HH:mm:ss");

    @Resource
    RedisTemplate<String, Object> redisTemplate;

    @Resource
    DiseaseCourseCycleTraceFactory diseaseCourseCycleTraceFactory;

    /**
     * 查询医患有效的全病程周期
     *
     * @param ucPatientId
     * @param ucDoctorId
     * @author liuqiuyi
     * @date 2024/11/13 11:01
     */
    @Override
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
        return baseMapper.selectOne(lambdaQueryWrapper);
    }

    @Override
    public Long startCycleAsLock(StartDiseaseCourseCycleMqMsg startDiseaseCourseCycleMqMsg, String lockKey) {
        String redisLockKey = RedisKeyGenerator.disposeDiseaseCourseCycleLock(lockKey);
        Boolean lockResult = redisTemplate.opsForValue().setIfAbsent(redisLockKey, "1", 12, TimeUnit.SECONDS);
        if (ObjectUtil.notEqual(Boolean.TRUE, lockResult)) {
            log.warn("当前医患的全病程周期正在处理中,不能同时操作,当前的医患id为:{}", lockKey);
            throw new BusinessException("当前医患的全病程周期正在处理中,不能同时操作");
        }
        try {
            return SpringUtil.getBean(DiseaseCourseCycleService.class).startCycle(startDiseaseCourseCycleMqMsg);
        } finally {
            redisTemplate.delete(redisLockKey);
        }
    }

    /**
     * 开始全病程周期
     *
     * @param startDiseaseCourseCycleMqMsg 开启全病程周期参数
     * @author liuqiuyi
     * @date 2024/11/13 15:19
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long startCycle(StartDiseaseCourseCycleMqMsg startDiseaseCourseCycleMqMsg) {
        // 1.查询是否已经存在全病程周期,如果已存在且属于同一天,不处理
        DiseaseCourseCycleEntity oldDiseaseCourseCycleEntity = queryEffectiveCycle(startDiseaseCourseCycleMqMsg.getUcPatientId(), startDiseaseCourseCycleMqMsg.getUcDoctorId());
        if (ObjectUtil.isNotNull(oldDiseaseCourseCycleEntity)) {
            // 如果业务发生时间，在当前正在进行中的全病程周期之前，不处理
            if (startDiseaseCourseCycleMqMsg.getBusinessTime().before(oldDiseaseCourseCycleEntity.getCycleStartTime())) {
                log.error("当前业务触发节点在进心中的全病程周期之前，不处理，已有的全病程周期id为：{}", oldDiseaseCourseCycleEntity.getId());
                return null;
            }
            if (DateUtil.isSameDay(oldDiseaseCourseCycleEntity.getCycleStartTime(), startDiseaseCourseCycleMqMsg.getBusinessTime())) {
                log.info("当前医患已存在正在进行中的全病程周期,不处理,进行中的全病程周期为:{}", oldDiseaseCourseCycleEntity.getId());
                return null;
            }
        }

        // 2.开启全病程周期,并关闭之前的全病程周期
        StopDiseaseCourseCycleMqMsg stopDiseaseCourseCycleMqMsg = null;
        if (Objects.nonNull(oldDiseaseCourseCycleEntity)) {
            stopDiseaseCourseCycleMqMsg = StopDiseaseCourseCycleMqMsg.builder()
                    .ucDoctorId(startDiseaseCourseCycleMqMsg.getUcDoctorId())
                    .ucPatientId(startDiseaseCourseCycleMqMsg.getUcPatientId())
                    .businessTime(startDiseaseCourseCycleMqMsg.getBusinessTime())
                    .businessType(DiseaseCourseCycleBusinessTypeEnum.START_NEW_CYCLE_STOP_OLD.getCode())
                    .build();
            stopCycle(stopDiseaseCourseCycleMqMsg);
        }
        DiseaseCourseCycleEntity diseaseCourseCycle = DiseaseCourseCycleEntity.builder()
                .ucPatientId(startDiseaseCourseCycleMqMsg.getUcPatientId())
                .ucDoctorId(startDiseaseCourseCycleMqMsg.getUcDoctorId())
                .patientId(startDiseaseCourseCycleMqMsg.getPatientId())
                .doctorId(startDiseaseCourseCycleMqMsg.getDoctorId())
                .bdId(startDiseaseCourseCycleMqMsg.getBdId())
                .cycleStatus(CycleStatusEnum.IN_PROGRESS.getCode())
                .cycleStartTime(startDiseaseCourseCycleMqMsg.getBusinessTime())
                .createdBy(startDiseaseCourseCycleMqMsg.getUcPatientId())
                .build();
        baseMapper.insert(diseaseCourseCycle);
        // 4.写入埋点
        sendStartDiseaseCourseCycleEvent(startDiseaseCourseCycleMqMsg
                , Objects.nonNull(oldDiseaseCourseCycleEntity) ? oldDiseaseCourseCycleEntity.getId() : null
                , diseaseCourseCycle.getId());
        if (Objects.nonNull(stopDiseaseCourseCycleMqMsg)) {
            sendStopDiseaseCourseCycleEvent(stopDiseaseCourseCycleMqMsg, oldDiseaseCourseCycleEntity.getId(), diseaseCourseCycle.getId());
        }
        return diseaseCourseCycle.getId();
    }

    /**
     * [加锁] 失效全病程周期
     *
     * @param stopDiseaseCourseCycleMqMsg 关闭全病程周期参数
     * @param lockKey
     * @author liuqiuyi
     * @date 2024/11/13 15:19
     */
    @Override
    public void stopCycleAsLock(StopDiseaseCourseCycleMqMsg stopDiseaseCourseCycleMqMsg, String lockKey) {
        String redisLockKey = RedisKeyGenerator.disposeDiseaseCourseCycleLock(lockKey);
        Boolean lockResult = redisTemplate.opsForValue().setIfAbsent(redisLockKey, "1", 11, TimeUnit.SECONDS);
        if (ObjectUtil.notEqual(Boolean.TRUE, lockResult)) {
            log.warn("当前医患的全病程周期正在处理中,不能同时操作,当前的医患id为:{}", lockKey);
            throw new BusinessException("当前医患的全病程周期正在处理中,不能同时操作");
        }
        try {
            SpringUtil.getBean(DiseaseCourseCycleService.class).stopCycle(stopDiseaseCourseCycleMqMsg);
        } finally {
            redisTemplate.delete(redisLockKey);
        }
    }

    /**
     * 失效全病程周期
     *
     * @param stopDiseaseCourseCycleMqMsg 失效周期
     * @author liuqiuyi
     * @date 2024/11/13 15:19
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void stopCycle(StopDiseaseCourseCycleMqMsg stopDiseaseCourseCycleMqMsg) {
        // 1.查询是否存在生效中的全病程周期
        DiseaseCourseCycleEntity diseaseCourseCycleEntity = queryEffectiveCycle(stopDiseaseCourseCycleMqMsg.getUcPatientId(), stopDiseaseCourseCycleMqMsg.getUcDoctorId());
        if (ObjectUtil.isNull(diseaseCourseCycleEntity)) {
            log.error("未找到需要关闭的全病程周期,不处理");
            return;
        }
        // 2.更新状态
        boolean update = lambdaUpdate()
                .eq(DiseaseCourseCycleEntity::getId, diseaseCourseCycleEntity.getId())
                .eq(DiseaseCourseCycleEntity::getDelFlag, 0)
                .set(DiseaseCourseCycleEntity::getCycleEndTime, stopDiseaseCourseCycleMqMsg.getBusinessTime())
                .set(DiseaseCourseCycleEntity::getCycleStatus, CycleStatusEnum.COMPLETED.getCode())
                .set(DiseaseCourseCycleEntity::getChangedBy, stopDiseaseCourseCycleMqMsg.getUcPatientId())
                .update();
        Assert.isTrue(update, () -> new BusinessException("更新全病程周期状态失败"));
        // 3.写入埋点
        if (ObjectUtil.notEqual(DiseaseCourseCycleBusinessTypeEnum.START_NEW_CYCLE_STOP_OLD.getCode(), stopDiseaseCourseCycleMqMsg.getBusinessType())) {
            sendStopDiseaseCourseCycleEvent(stopDiseaseCourseCycleMqMsg, diseaseCourseCycleEntity.getId(), null);
        }
    }

    /**
     * 开启全病程周期接入埋点
     *
     * @author liuqiuyi
     * @date 2024/11/18 17:43
     */
    private void sendStartDiseaseCourseCycleEvent(StartDiseaseCourseCycleMqMsg startDiseaseCourseCycleMqMsg, Long oldDiseaseCourseCycleId, Long newDiseaseCourseCycleId) {
        DiseaseCourseCycleEventDto diseaseCourseCycleEventDto = DiseaseCourseCycleEventDto.builder()
                .ucDoctorId(startDiseaseCourseCycleMqMsg.getUcDoctorId())
                .ucPatientId(startDiseaseCourseCycleMqMsg.getUcPatientId())
                .diseaseCourseCycleId(newDiseaseCourseCycleId)
                .businessSourceId(startDiseaseCourseCycleMqMsg.getBusinessSourceId())
                .courseCycleBusinessTypeEnum(Objects.nonNull(oldDiseaseCourseCycleId) ? DiseaseCourseCycleBusinessTypeEnum.START_NEW_CYCLE_STOP_OLD : DiseaseCourseCycleBusinessTypeEnum.START_NEW_CYCLE)
                .businessTime(LocalDateTimeUtil.of(startDiseaseCourseCycleMqMsg.getBusinessTime()))
                .build();
        String cycleBusinessDetailInfo = JSONUtil.createObj()
                .set("oldDiseaseCourseCycleId", oldDiseaseCourseCycleId)
                .set("newDiseaseCourseCycleId", newDiseaseCourseCycleId)
                .set("businessSourceParam", startDiseaseCourseCycleMqMsg)
                .toString();
        diseaseCourseCycleEventDto.setCycleBusinessDetailInfo(cycleBusinessDetailInfo);
        diseaseCourseCycleTraceFactory.sendEvent(diseaseCourseCycleEventDto);
    }

    /**
     * 关闭全病程周期接入埋点
     *
     * @author liuqiuyi
     * @date 2024/11/18 17:44
     */
    private void sendStopDiseaseCourseCycleEvent(StopDiseaseCourseCycleMqMsg stopDiseaseCourseCycleMqMsg, Long oldDiseaseCourseCycleId, Long newDiseaseCourseCycleId) {
        Long businessSourceId = Objects.nonNull(stopDiseaseCourseCycleMqMsg.getCureReserveInfoMsg()) ?
                stopDiseaseCourseCycleMqMsg.getCureReserveInfoMsg().getCureReserveOrderIdList().get(0) : newDiseaseCourseCycleId;

        DiseaseCourseCycleEventDto diseaseCourseCycleEventDto = DiseaseCourseCycleEventDto.builder()
                .ucDoctorId(stopDiseaseCourseCycleMqMsg.getUcDoctorId())
                .ucPatientId(stopDiseaseCourseCycleMqMsg.getUcPatientId())
                .diseaseCourseCycleId(oldDiseaseCourseCycleId)
                .businessSourceId(String.valueOf(businessSourceId))
                .courseCycleBusinessTypeEnum(DiseaseCourseCycleBusinessTypeEnum.fromCode(stopDiseaseCourseCycleMqMsg.getBusinessType()))
                .businessTime(LocalDateTimeUtil.of(stopDiseaseCourseCycleMqMsg.getBusinessTime()))
                .build();

        String cycleBusinessDetailInfo = JSONUtil.createObj()
                .set("oldDiseaseCourseCycleId", oldDiseaseCourseCycleId)
                .set("newDiseaseCourseCycleId", newDiseaseCourseCycleId)
                .set("businessSourceParam", stopDiseaseCourseCycleMqMsg)
                .toString();
        diseaseCourseCycleEventDto.setCycleBusinessDetailInfo(cycleBusinessDetailInfo);
        diseaseCourseCycleTraceFactory.sendEvent(diseaseCourseCycleEventDto);
    }

    @Override
    public DiseaseCourseCycleEntity queryLastClosedLoopCycle(Long ucDoctorId, Long ucPatientId) {
        log.info("查询医患全病程周期记录,ucDoctorId:{}, ucPatientId:{}", ucDoctorId, ucPatientId);
        if (Objects.isNull(ucDoctorId) || Objects.isNull(ucPatientId)) {
            throw new BusinessException("参数不能为空");
        }
        LambdaQueryWrapper<DiseaseCourseCycleEntity> lambdaQueryWrapper = new LambdaQueryWrapper<DiseaseCourseCycleEntity>().eq(DiseaseCourseCycleEntity::getDelFlag, 0)
                .eq(DiseaseCourseCycleEntity::getUcPatientId, ucPatientId)
                .eq(DiseaseCourseCycleEntity::getUcDoctorId, ucDoctorId)
                .eq(DiseaseCourseCycleEntity::getCycleStatus, CycleStatusEnum.COMPLETED.getCode())
                .orderByDesc(DiseaseCourseCycleEntity::getId)
                .last("limit 1");
        return baseMapper.selectOne(lambdaQueryWrapper);
    }

    /**
     * 查询指定时间的全病程周期
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @param specifyTime
     * @author liuqiuyi
     * @date 2024/11/21 16:09
     */
    @Override
    public DiseaseCourseCycleEntity querySpecifyTimeCycle(Long ucDoctorId, Long ucPatientId, LocalDateTime specifyTime) {
        // 1.先查询指定节点，状态是结束的周期
        LambdaQueryWrapper<DiseaseCourseCycleEntity> queryWrapper = new LambdaQueryWrapper<DiseaseCourseCycleEntity>()
                .eq(DiseaseCourseCycleEntity::getUcDoctorId, ucDoctorId)
                .eq(DiseaseCourseCycleEntity::getUcPatientId, ucPatientId)
                .eq(DiseaseCourseCycleEntity::getDelFlag, 0)
                .eq(DiseaseCourseCycleEntity::getCycleStatus, CycleStatusEnum.COMPLETED.getCode())
                .le(DiseaseCourseCycleEntity::getCycleStartTime, specifyTime)
                .ge(DiseaseCourseCycleEntity::getCycleEndTime, specifyTime);
        List<DiseaseCourseCycleEntity> diseaseCourseCycleEntityList = baseMapper.selectList(queryWrapper);
        if (CollectionUtil.isEmpty(diseaseCourseCycleEntityList)) {
            // 2.查询指定节点，状态是进行中的周期
            LambdaQueryWrapper<DiseaseCourseCycleEntity> lambdaQueryWrapper = new LambdaQueryWrapper<DiseaseCourseCycleEntity>()
                    .eq(DiseaseCourseCycleEntity::getUcDoctorId, ucDoctorId)
                    .eq(DiseaseCourseCycleEntity::getUcPatientId, ucPatientId)
                    .eq(DiseaseCourseCycleEntity::getDelFlag, 0)
                    .eq(DiseaseCourseCycleEntity::getCycleStatus, CycleStatusEnum.IN_PROGRESS.getCode())
                    .le(DiseaseCourseCycleEntity::getCycleStartTime, specifyTime)
                    .eq(DiseaseCourseCycleEntity::getCycleEndTime, DEFAULT_DATE_TIME);
            try {
                DynamicDataSourceContextHolder.push("ehp");
                diseaseCourseCycleEntityList = baseMapper.selectList(lambdaQueryWrapper);
            } finally {
                DynamicDataSourceContextHolder.clear();
            }
        }
        return CollectionUtil.isEmpty(diseaseCourseCycleEntityList) ? null : diseaseCourseCycleEntityList.get(0);
    }

    @Override
    public List<DiseaseCourseCycleEntity> queryCourseCycleByCycleTime(LocalDateTime startTime, LocalDateTime endTime) {
        LambdaQueryWrapper<DiseaseCourseCycleEntity> queryWrapper = new LambdaQueryWrapper<DiseaseCourseCycleEntity>()
                .eq(DiseaseCourseCycleEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .and(wrapper -> wrapper.between(DiseaseCourseCycleEntity::getCycleStartTime, startTime, endTime)
                     .or().between(DiseaseCourseCycleEntity::getCycleEndTime, startTime, endTime));
        return this.list(queryWrapper);
    }

    /**
     * 根据ID查询全病程周期记录
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @return
     */
    @Override
    public List<DiseaseCourseCycleEntity> queryCourseCycleById(Long ucDoctorId, Long ucPatientId) {
        Assert.notNull(ucDoctorId, () -> new BusinessException("ucDoctorId不能为空"));
        Assert.notNull(ucPatientId, () -> new BusinessException("ucPatientId不能为空"));
        LambdaQueryWrapper<DiseaseCourseCycleEntity> queryWrapper = new LambdaQueryWrapper<DiseaseCourseCycleEntity>()
                .eq(DiseaseCourseCycleEntity::getUcDoctorId, ucDoctorId)
                .eq(DiseaseCourseCycleEntity::getUcPatientId, ucPatientId)
                .eq(DiseaseCourseCycleEntity::getDelFlag, 0);
        return baseMapper.selectList(queryWrapper);
    }
}
