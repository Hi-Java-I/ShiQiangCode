package com.drstrong.health.cure.service.cure.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.ConsultFeeConfigServiceTypeEnum;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.enums.cure.ConsultFeeConfigStatusEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.RedisKeyGenerator;
import com.drstrong.health.cure.dto.cure.ConsultFeeConfigSaveDTO;
import com.drstrong.health.cure.entity.cure.ConsultFeeConfigEntity;
import com.drstrong.health.cure.mapper.cure.ConsultFeeConfigMapper;
import com.drstrong.health.cure.request.cure.SaveOrUpdatePatientConsultFeeRequest;
import com.drstrong.health.cure.request.cure.UpdateGlobalConsultFeeRequest;
import com.drstrong.health.cure.service.cure.ConsultFeeConfigService;
import com.drstrong.health.cure.vo.consult.SimpleConsultChargeVO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author liuqiuyi
 * @date 2025/10/29 15:28
 */
@Slf4j
@Service
public class ConsultFeeConfigServiceImpl extends ServiceImpl<ConsultFeeConfigMapper, ConsultFeeConfigEntity> implements ConsultFeeConfigService {
    @Autowired
    RedisTemplate<String, String> redisTemplate;

    @Value("${doctor.default.consult.fee.max:5}")
    private Integer doctorDefaultConsultFeeMax;

    @Value("${doctor.default.consult.fee.phone.max:5}")
    private Integer doctorDefaultPhoneConsultFeeMax;

    @Value("${doctor.default.consult.fee.video.max:5}")
    private Integer doctorDefaultVideoConsultFeeMax;

    /**
     * 保存或者更新医患图文咨询费 - 加锁
     *
     * @param consultFeeConfigSaveDto
     * @author liuqiuyi
     * @date 2025/10/29 15:27
     */
    @Override
    public Long saveOrUpdateFeeConfigAsLock(ConsultFeeConfigSaveDTO consultFeeConfigSaveDto) {
        // 1. 生成Redis锁键
        String redisKey = RedisKeyGenerator.buildConsultFeeConfigCacheKey(consultFeeConfigSaveDto.getUcDoctorId(), consultFeeConfigSaveDto.getUcPatientId());
        // 2. 用当前线程ID作为锁的value（唯一标识当前线程的锁）
        String lockValue = String.valueOf(Thread.currentThread().getId());
        // 3. 尝试获取锁（setIfAbsent：原子性操作，不存在则设置，返回true）
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, lockValue, 10, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.error("当前正在并发处理中，请稍后再试, redisKey={}", redisKey);
            throw new BusinessException("操作频繁，请稍后重试");
        }
        try {
            // 4. 执行核心业务逻辑
            return SpringUtil.getBean(ConsultFeeConfigService.class).saveOrUpdateFeeConfig(consultFeeConfigSaveDto);
        } finally {
            // 5. 释放锁前，先校验锁的value是否为当前线程ID（避免误删其他线程的锁）
            String currentLockValue = redisTemplate.opsForValue().get(redisKey);
            if (lockValue.equals(currentLockValue)) {
                redisTemplate.delete(redisKey);
                log.info("释放锁成功, redisKey={}, 线程ID={}", redisKey, lockValue);
            } else {
                // 校验失败（锁已过期或被其他线程获取），不做操作
                log.warn("无需释放锁（锁已过期或被其他线程持有）, redisKey={}, 当前线程ID={}", redisKey, lockValue);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveOrUpdateFeeConfig(ConsultFeeConfigSaveDTO consultFeeConfigSaveDto) {
        log.info("保存或者更新医患图文咨询费入参：{}", JSONUtil.toJsonStr(consultFeeConfigSaveDto));
        List<ConsultFeeConfigEntity> consultFeeConfigEntityList = listByUcIdAndStatus(consultFeeConfigSaveDto.getUcDoctorId(), consultFeeConfigSaveDto.getUcPatientId(), null, ConsultFeeConfigServiceTypeEnum.GRAPHIC_CONSULTATION.getValue());
        // 1.新增场景，医生默认图文咨询配置不能超过5个
        if (ObjectUtil.isNull(consultFeeConfigSaveDto.getConsultFeeConfigId())
                && ObjectUtil.equal(consultFeeConfigSaveDto.getUcPatientId(), 0L)
                && consultFeeConfigEntityList.size() >= doctorDefaultConsultFeeMax) {
            throw new BusinessException("医生默认图文咨询配置超过设定的最大值");
        }
        // 2.校验是否存在配置完全相同的数据
        consultFeeConfigEntityList.stream()
                .filter(entity -> ObjectUtil.equal(consultFeeConfigSaveDto.getCharge(), entity.getCharge())
                        && ObjectUtil.equal(consultFeeConfigSaveDto.getTimes(), entity.getTimes())
                        && ObjectUtil.equal(consultFeeConfigSaveDto.getDuration(), entity.getDuration())
                        && ObjectUtil.notEqual(consultFeeConfigSaveDto.getConsultFeeConfigId(), entity.getId()))
                .findFirst()
                .ifPresent(entity -> {
                    throw new BusinessException("当前医患已存在相同的配置");
                });

        ConsultFeeConfigEntity consultFeeConfigEntity = ConsultFeeConfigEntity.builder()
                .ucDoctorId(consultFeeConfigSaveDto.getUcDoctorId())
                .ucPatientId(consultFeeConfigSaveDto.getUcPatientId())
                .charge(consultFeeConfigSaveDto.getCharge())
                .times(consultFeeConfigSaveDto.getTimes())
                .duration(consultFeeConfigSaveDto.getDuration())
                .configStatus(consultFeeConfigSaveDto.getConfigStatus())
                .serviceType(consultFeeConfigSaveDto.getServiceType())
                .build();
        // 3.保存或者更新
        if (consultFeeConfigSaveDto.getConsultFeeConfigId() != null) {
            consultFeeConfigEntity.setId(consultFeeConfigSaveDto.getConsultFeeConfigId())
                    .setChangedBy(consultFeeConfigSaveDto.getOperatorId())
                    .setChangedAt(LocalDateTime.now());
            updateById(consultFeeConfigEntity);
        } else {
            consultFeeConfigEntity.setCreatedBy(consultFeeConfigSaveDto.getOperatorId())
                    .setCreatedAt(LocalDateTime.now());
            save(consultFeeConfigEntity);
        }
        return consultFeeConfigEntity.getId();
    }

    /**
     * 根据医患获取配置
     *
     * @author liuqiuyi
     * @date 2025/10/29 14:19
     */
    @Override
    public List<ConsultFeeConfigEntity> listByUcIdAndStatus(Long ucDoctorId, Long ucPatientId, Integer configStatus, Integer serviceType) {
        return lambdaQuery()
                .eq(ucDoctorId != null, ConsultFeeConfigEntity::getUcDoctorId, ucDoctorId)
                .eq(ucPatientId != null, ConsultFeeConfigEntity::getUcPatientId, ucPatientId)
                .eq(configStatus != null, ConsultFeeConfigEntity::getConfigStatus, configStatus)
                .eq(serviceType != null, ConsultFeeConfigEntity::getServiceType, serviceType)
                .eq(ConsultFeeConfigEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(ConsultFeeConfigEntity::getId)
                .list();
    }

    /**
     * 根据所有的字段查询咨询费用配置
     *
     * @param consultFeeConfigEntity
     * @author liuqiuyi
     * @date 2025/11/1 14:15
     */
    @Override
    public ConsultFeeConfigEntity queryByAllFields(ConsultFeeConfigEntity consultFeeConfigEntity) {
        return lambdaQuery()
                .eq(ConsultFeeConfigEntity::getUcDoctorId, consultFeeConfigEntity.getUcDoctorId())
                .eq(ConsultFeeConfigEntity::getUcPatientId, consultFeeConfigEntity.getUcPatientId())
                .eq(ConsultFeeConfigEntity::getCharge, consultFeeConfigEntity.getCharge())
                .eq(ConsultFeeConfigEntity::getTimes, consultFeeConfigEntity.getTimes())
                .eq(ConsultFeeConfigEntity::getDuration, consultFeeConfigEntity.getDuration())
                .eq(ConsultFeeConfigEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .last("limit 1")
                .one();
    }

    /**
     * 根据医生ID和患者id集合查询咨询费用配置
     *
     * @param ucDoctorId
     * @param ucPatientIds
     * @param configStatus
     * @author liuqiuyi
     * @date 2025/10/30 15:39
     */
    @Override
    public List<ConsultFeeConfigEntity> listByUcIdAndStatus(Long ucDoctorId, Set<Long> ucPatientIds, Integer configStatus, Integer serviceType) {
        return lambdaQuery()
                .eq(ConsultFeeConfigEntity::getUcDoctorId, ucDoctorId)
                .in(CollectionUtil.isNotEmpty(ucPatientIds), ConsultFeeConfigEntity::getUcPatientId, ucPatientIds)
                .eq(configStatus != null, ConsultFeeConfigEntity::getConfigStatus, configStatus)
                .eq(serviceType != null, ConsultFeeConfigEntity::getServiceType, serviceType)
                .eq(ConsultFeeConfigEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(ConsultFeeConfigEntity::getId)
                .list();
    }

    /**
     * 根据医生ID和患者id集合查询咨询费用配置
     *
     * @param ucDoctorIds
     * @param ucPatientId
     * @param configStatus
     * @author liuqiuyi
     * @date 2025/10/31 10:08
     */
    @Override
    public List<ConsultFeeConfigEntity> listByUcIdAndStatus(Set<Long> ucDoctorIds, Long ucPatientId, Integer configStatus, Integer serviceType) {
        return lambdaQuery()
                .eq(ConsultFeeConfigEntity::getUcPatientId, ucPatientId)
                .in(CollectionUtil.isNotEmpty(ucDoctorIds), ConsultFeeConfigEntity::getUcDoctorId, ucDoctorIds)
                .eq(configStatus != null, ConsultFeeConfigEntity::getConfigStatus, configStatus)
                .eq(serviceType != null, ConsultFeeConfigEntity::getServiceType, serviceType)
                .eq(ConsultFeeConfigEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .orderByDesc(ConsultFeeConfigEntity::getId)
                .list();
    }

    /**
     * 获取全局图文默认配置
     *
     * @return 全局默认配置
     */
    @Override
    public ConsultFeeConfigEntity getGlobalDefault() {
        return lambdaQuery()
                .eq(ConsultFeeConfigEntity::getUcDoctorId, 0)
                .eq(ConsultFeeConfigEntity::getUcPatientId, 0)
                .eq(ConsultFeeConfigEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(ConsultFeeConfigEntity::getServiceType, ConsultFeeConfigServiceTypeEnum.GRAPHIC_CONSULTATION.getValue())
                .eq(ConsultFeeConfigEntity::getConfigStatus, ConsultFeeConfigStatusEnum.ENABLED.getCode())
                .orderByDesc(ConsultFeeConfigEntity::getId)
                .one();
    }


    /**
     * 更新医生全局图文咨询费的启用状态
     *
     * @param updateGlobalConsultFeeRequest
     * @author liuqiuyi
     * @date 2025/10/29 21:13
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateConfigStatus(UpdateGlobalConsultFeeRequest updateGlobalConsultFeeRequest) {
        lambdaUpdate().eq(ConsultFeeConfigEntity::getId, updateGlobalConsultFeeRequest.getConsultFeeConfigId())
                .eq(ConsultFeeConfigEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .set(ConsultFeeConfigEntity::getConfigStatus, updateGlobalConsultFeeRequest.getConfigStatus())
                .set(ConsultFeeConfigEntity::getChangedBy, updateGlobalConsultFeeRequest.getOperatorId())
                .set(ConsultFeeConfigEntity::getChangedAt, LocalDateTime.now())
                .update();
    }

    /**
     * 删除医生图文咨询费
     *
     * @param updateGlobalConsultFeeRequest
     * @author liuqiuyi
     * @date 2025/10/29 21:29
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteConsultFeeById(UpdateGlobalConsultFeeRequest updateGlobalConsultFeeRequest) {
        lambdaUpdate().eq(ConsultFeeConfigEntity::getId, updateGlobalConsultFeeRequest.getConsultFeeConfigId())
                .eq(ConsultFeeConfigEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .set(ConsultFeeConfigEntity::getDelFlag, DelFlagEnum.YES.getValue())
                .set(ConsultFeeConfigEntity::getChangedBy, updateGlobalConsultFeeRequest.getOperatorId())
                .set(ConsultFeeConfigEntity::getChangedAt, LocalDateTime.now())
                .update();
    }

    /**
     * 删除医生图文咨询费【批量】
     *
     * @param saveOrUpdatePatientConsultFeeRequest
     * @author liuqiuyi
     * @date 2025/11/1 10:32
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteConsultFeeByIdList(SaveOrUpdatePatientConsultFeeRequest saveOrUpdatePatientConsultFeeRequest) {
        lambdaUpdate().in(ConsultFeeConfigEntity::getId, saveOrUpdatePatientConsultFeeRequest.getConsultFeeConfigIdList())
                .eq(ConsultFeeConfigEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .set(ConsultFeeConfigEntity::getDelFlag, DelFlagEnum.YES.getValue())
                .set(ConsultFeeConfigEntity::getChangedBy, saveOrUpdatePatientConsultFeeRequest.getOperatorId())
                .set(ConsultFeeConfigEntity::getChangedAt, LocalDateTime.now())
                .update();
    }

    @Override
    public SimpleConsultChargeVO getDoctorFeeByUcId(Long ucDoctorId, Long ucPatientId) {
        Long price = 0L;
        List<ConsultFeeConfigEntity> feeConfigEntities = this.baseMapper.selectList(new LambdaQueryWrapper<ConsultFeeConfigEntity>()
                .eq(ConsultFeeConfigEntity::getUcDoctorId, ucDoctorId)
                .eq(ConsultFeeConfigEntity::getUcPatientId, ucPatientId)
                .eq(ConsultFeeConfigEntity::getConfigStatus, ConsultFeeConfigStatusEnum.ENABLED.getCode())
                .eq(ConsultFeeConfigEntity::getDelFlag, DelFlagEnum.NO.getValue()));
        if (CollectionUtil.isNotEmpty(feeConfigEntities)) {
            price = feeConfigEntities.iterator().next().getCharge();
        }
        feeConfigEntities = this.baseMapper.selectList(new LambdaQueryWrapper<ConsultFeeConfigEntity>()
                .eq(ConsultFeeConfigEntity::getUcDoctorId, ucDoctorId)
                .eq(ConsultFeeConfigEntity::getConfigStatus, ConsultFeeConfigStatusEnum.ENABLED.getCode())
                .eq(ConsultFeeConfigEntity::getDelFlag, DelFlagEnum.NO.getValue()));
        if (CollectionUtil.isNotEmpty(feeConfigEntities)) {
            price = feeConfigEntities.iterator().next().getCharge();
        }
        return SimpleConsultChargeVO.builder()
                .doctorId(ucDoctorId)
                .patientId(ucPatientId)
                .charge(price.intValue())
                .build();
    }

    /**
     * 批量保存患者的图文咨询费（加锁）
     *
     * @param saveOrUpdatePatientConsultFeeRequest
     * @author liuqiuyi
     * @date 2025/11/4 15:08
     */
    @Override
    public List<Long> listSavePatientConsultFeeAsLock(SaveOrUpdatePatientConsultFeeRequest saveOrUpdatePatientConsultFeeRequest) {
        // 1. 生成Redis锁键
        String redisKey = RedisKeyGenerator.buildConsultFeeConfigCacheKey(saveOrUpdatePatientConsultFeeRequest.getUcDoctorId(), null);
        // 2. 用当前线程ID作为锁的value（唯一标识当前线程的锁）
        String lockValue = String.valueOf(Thread.currentThread().getId());
        // 3. 尝试获取锁（setIfAbsent：原子性操作，不存在则设置，返回true）
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, lockValue, 10, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.error("当前正在并发处理中，请稍后再试, redisKey={}", redisKey);
            throw new BusinessException("操作频繁，请稍后重试");
        }
        try {
            // 4. 执行核心业务逻辑
            return SpringUtil.getBean(ConsultFeeConfigService.class).listSavePatientConsultFee(saveOrUpdatePatientConsultFeeRequest);
        } finally {
            // 5. 释放锁前，先校验锁的value是否为当前线程ID（避免误删其他线程的锁）
            String currentLockValue = redisTemplate.opsForValue().get(redisKey);
            if (lockValue.equals(currentLockValue)) {
                redisTemplate.delete(redisKey);
                log.info("释放锁成功, redisKey={}, 线程ID={}", redisKey, lockValue);
            } else {
                // 校验失败（锁已过期或被其他线程获取），不做操作
                log.warn("无需释放锁（锁已过期或被其他线程持有）, redisKey={}, 当前线程ID={}", redisKey, lockValue);
            }
        }
    }

    /**
     * 批量保存患者的图文咨询费
     *
     * @param saveOrUpdatePatientConsultFeeRequest
     * @author liuqiuyi
     * @date 2025/11/4 15:08
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<Long> listSavePatientConsultFee(SaveOrUpdatePatientConsultFeeRequest saveOrUpdatePatientConsultFeeRequest) {
        log.info("批量保存医患图文咨询费信息，参数为：{}", JSONUtil.toJsonStr(saveOrUpdatePatientConsultFeeRequest));
        List<ConsultFeeConfigEntity> consultFeeConfigEntityList = Lists.newArrayListWithCapacity(saveOrUpdatePatientConsultFeeRequest.getUcPatientIdList().size());
        for (Long ucPatientId : saveOrUpdatePatientConsultFeeRequest.getUcPatientIdList()) {
            ConsultFeeConfigEntity consultFeeConfigEntity = ConsultFeeConfigEntity.builder()
                    .ucDoctorId(saveOrUpdatePatientConsultFeeRequest.getUcDoctorId())
                    .ucPatientId(ucPatientId)
                    .charge(saveOrUpdatePatientConsultFeeRequest.getCharge())
                    .times(saveOrUpdatePatientConsultFeeRequest.getTimes())
                    .duration(saveOrUpdatePatientConsultFeeRequest.getDuration())
                    .configStatus(ConsultFeeConfigStatusEnum.ENABLED.getCode())
                    .createdBy(saveOrUpdatePatientConsultFeeRequest.getOperatorId())
                    .changedBy(saveOrUpdatePatientConsultFeeRequest.getOperatorId())
                    .serviceType(saveOrUpdatePatientConsultFeeRequest.getServiceType())
                    .build();
            consultFeeConfigEntityList.add(consultFeeConfigEntity);
        }
        if (CollectionUtil.isNotEmpty(consultFeeConfigEntityList)) {
            baseMapper.batchInsertConsultFeeConfig(consultFeeConfigEntityList);
        }
        return consultFeeConfigEntityList.stream().map(ConsultFeeConfigEntity::getId).collect(Collectors.toList());
    }

    /**
     * 批量保存患者的图文咨询费（加锁）
     *
     * @param saveOrUpdatePatientConsultFeeRequest
     * @author liuqiuyi
     * @date 2025/11/4 15:08
     */
    @Override
    public List<Long> listUpdatePatientConsultFeeAsLock(SaveOrUpdatePatientConsultFeeRequest saveOrUpdatePatientConsultFeeRequest) {
        // 1. 生成Redis锁键
        String redisKey = RedisKeyGenerator.buildConsultFeeConfigCacheKey(saveOrUpdatePatientConsultFeeRequest.getUcDoctorId(), null);
        // 2. 用当前线程ID作为锁的value（唯一标识当前线程的锁）
        String lockValue = String.valueOf(Thread.currentThread().getId());
        // 3. 尝试获取锁（setIfAbsent：原子性操作，不存在则设置，返回true）
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, lockValue, 10, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.error("当前正在并发处理中，请稍后再试, redisKey={}", redisKey);
            throw new BusinessException("操作频繁，请稍后重试");
        }
        try {
            // 4. 执行核心业务逻辑
            return SpringUtil.getBean(ConsultFeeConfigService.class).listUpdatePatientConsultFee(saveOrUpdatePatientConsultFeeRequest);
        } finally {
            // 5. 释放锁前，先校验锁的value是否为当前线程ID（避免误删其他线程的锁）
            String currentLockValue = redisTemplate.opsForValue().get(redisKey);
            if (lockValue.equals(currentLockValue)) {
                redisTemplate.delete(redisKey);
                log.info("释放锁成功, redisKey={}, 线程ID={}", redisKey, lockValue);
            } else {
                // 校验失败（锁已过期或被其他线程获取），不做操作
                log.warn("无需释放锁（锁已过期或被其他线程持有）, redisKey={}, 当前线程ID={}", redisKey, lockValue);
            }
        }
    }

    /**
     * 批量更新患者的图文咨询费
     *
     * @param saveOrUpdatePatientConsultFeeRequest
     * @author liuqiuyi
     * @date 2025/11/4 15:08
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<Long> listUpdatePatientConsultFee(SaveOrUpdatePatientConsultFeeRequest saveOrUpdatePatientConsultFeeRequest) {
        log.info("批量更新医患图文咨询费信息，参数为：{}", JSONUtil.toJsonStr(saveOrUpdatePatientConsultFeeRequest));
        baseMapper.batchUpdateConsultFeeConfigByIds(saveOrUpdatePatientConsultFeeRequest);
        return CollectionUtil.newArrayList(saveOrUpdatePatientConsultFeeRequest.getConsultFeeConfigIdList());
    }

    /**
     *  保存或者更新医患 电话 和 视频 咨询费
     *
     * @param consultFeeConfigSaveDto
     * @return {@link Long }
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveOrUpdatePublicFeeConfig(ConsultFeeConfigSaveDTO consultFeeConfigSaveDto) {
        log.info("保存或者更新医患{}费入参：{}", ConsultFeeConfigServiceTypeEnum.getServiceTypeName(consultFeeConfigSaveDto.getServiceType()),JSONUtil.toJsonStr(consultFeeConfigSaveDto));
        List<ConsultFeeConfigEntity> consultFeeConfigEntityList = listByUcIdAndStatus(consultFeeConfigSaveDto.getUcDoctorId(), consultFeeConfigSaveDto.getUcPatientId(), null, consultFeeConfigSaveDto.getServiceType());
        // 1.新增场景，医生默认图文咨询配置不能超过5个
        if (ObjectUtil.isNull(consultFeeConfigSaveDto.getConsultFeeConfigId())
                && ObjectUtil.equal(consultFeeConfigSaveDto.getUcPatientId(), 0L)
                && consultFeeConfigEntityList.size() >= getDoctorDefaultConsultFeeMax(consultFeeConfigSaveDto.getServiceType())) {
            throw new BusinessException("医生默认"+ConsultFeeConfigServiceTypeEnum.getServiceTypeName(consultFeeConfigSaveDto.getServiceType())+"配置超过设定的最大值");
        }
        // 2.校验是否存在配置完全相同的数据
        consultFeeConfigEntityList.stream()
                .filter(entity -> ObjectUtil.equal(consultFeeConfigSaveDto.getCharge(), entity.getCharge())
                        && ObjectUtil.equal(consultFeeConfigSaveDto.getTimes(), entity.getTimes())
                        && ObjectUtil.equal(consultFeeConfigSaveDto.getDuration(), entity.getDuration())
                        && ObjectUtil.notEqual(consultFeeConfigSaveDto.getConsultFeeConfigId(), entity.getId())
                        && ObjectUtil.equal(consultFeeConfigSaveDto.getServiceType(), entity.getServiceType())
                )
                .findFirst()
                .ifPresent(entity -> {
                    throw new BusinessException("当前医患已存在相同的配置");
                });

        ConsultFeeConfigEntity consultFeeConfigEntity = ConsultFeeConfigEntity.builder()
                .ucDoctorId(consultFeeConfigSaveDto.getUcDoctorId())
                .ucPatientId(consultFeeConfigSaveDto.getUcPatientId())
                .charge(consultFeeConfigSaveDto.getCharge())
                .times(consultFeeConfigSaveDto.getTimes())
                .duration(consultFeeConfigSaveDto.getDuration())
                .configStatus(consultFeeConfigSaveDto.getConfigStatus())
                .serviceType(consultFeeConfigSaveDto.getServiceType())
                .build();
        // 3.保存或者更新
        if (consultFeeConfigSaveDto.getConsultFeeConfigId() != null) {
            consultFeeConfigEntity.setId(consultFeeConfigSaveDto.getConsultFeeConfigId())
                    .setChangedBy(consultFeeConfigSaveDto.getOperatorId())
                    .setChangedAt(LocalDateTime.now());
            updateById(consultFeeConfigEntity);
        } else {
            consultFeeConfigEntity.setCreatedBy(consultFeeConfigSaveDto.getOperatorId())
                    .setCreatedAt(LocalDateTime.now());
            save(consultFeeConfigEntity);
        }
        return consultFeeConfigEntity.getId();
    }

    private Integer getDoctorDefaultConsultFeeMax(Integer serviceType) {
        for (ConsultFeeConfigServiceTypeEnum value : ConsultFeeConfigServiceTypeEnum.values()) {
            if (value.getValue().equals(serviceType)) {
                if (value.equals(ConsultFeeConfigServiceTypeEnum.PHONE_CONSULTATION)) {
                    return doctorDefaultPhoneConsultFeeMax;
                }else if (value.equals(ConsultFeeConfigServiceTypeEnum.VIDEO_CONSULTATION)) {
                    return doctorDefaultVideoConsultFeeMax;
                }
            }
        }
        return 5;
    }



    /**
     *  保存或者更新医患 电话 和 视频 咨询费 - 加锁
     *
     * @param consultFeeConfigSaveDto
     * @return {@link Long }
     */
    @Override
    public Long saveOrUpdatePublicFeeConfigAsLock(ConsultFeeConfigSaveDTO consultFeeConfigSaveDto) {
        // 1. 生成Redis锁键
        String redisKey = RedisKeyGenerator.buildConsultFeeConfigCacheKey(consultFeeConfigSaveDto.getUcDoctorId(), consultFeeConfigSaveDto.getUcPatientId());
        // 2. 用当前线程ID作为锁的value（唯一标识当前线程的锁）
        String lockValue = String.valueOf(Thread.currentThread().getId());
        // 3. 尝试获取锁（setIfAbsent：原子性操作，不存在则设置，返回true）
        Boolean absent = redisTemplate.opsForValue().setIfAbsent(redisKey, lockValue, 10, TimeUnit.SECONDS);
        if (absent == null || !absent) {
            log.error("当前正在并发处理中，请稍后再试, redisKey={}", redisKey);
            throw new BusinessException("操作频繁，请稍后重试");
        }
        try {
            // 4. 执行核心业务逻辑
            return SpringUtil.getBean(ConsultFeeConfigService.class).saveOrUpdatePublicFeeConfig(consultFeeConfigSaveDto);
        } finally {
            // 5. 释放锁前，先校验锁的value是否为当前线程ID（避免误删其他线程的锁）
            String currentLockValue = redisTemplate.opsForValue().get(redisKey);
            if (lockValue.equals(currentLockValue)) {
                redisTemplate.delete(redisKey);
                log.info("释放锁成功, redisKey={}, 线程ID={}", redisKey, lockValue);
            } else {
                // 校验失败（锁已过期或被其他线程获取），不做操作
                log.warn("无需释放锁（锁已过期或被其他线程持有）, redisKey={}, 当前线程ID={}", redisKey, lockValue);
            }
        }
    }
}
