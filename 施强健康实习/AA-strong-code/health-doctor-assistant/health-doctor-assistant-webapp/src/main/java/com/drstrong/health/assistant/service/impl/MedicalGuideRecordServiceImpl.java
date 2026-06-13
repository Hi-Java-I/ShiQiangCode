package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.dao.MedicalGuideRecordMapper;
import com.drstrong.health.assistant.entity.MedicalGuideRecordEntity;
import com.drstrong.health.assistant.enums.GuideUserSourceTypeEnum;
import com.drstrong.health.assistant.model.dto.SaveMedicalGuideRecordDTO;
import com.drstrong.health.assistant.service.IMedicalGuideRecordService;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.user.enums.UcUserSourceEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * @author huangpeng
 * @description MedicalGuideRecordServiceImpl
 * @since 2024/11/26
 */
@Slf4j
@Service
public class MedicalGuideRecordServiceImpl extends ServiceImpl<MedicalGuideRecordMapper, MedicalGuideRecordEntity> implements IMedicalGuideRecordService {

    /**
     * 保存患者导诊咨询记录
     *
     * @param saveMedicalGuideRecordDTO
     */
    @Override
    public void insert(SaveMedicalGuideRecordDTO saveMedicalGuideRecordDTO) {
        log.info("invoke MedicalGuideRecordServiceImpl.insert saveMedicalGuideRecordDTO:{}", JSON.toJSONString(saveMedicalGuideRecordDTO));
        if (Objects.isNull(saveMedicalGuideRecordDTO) || Objects.isNull(saveMedicalGuideRecordDTO.getGroupId()) || Objects.isNull(saveMedicalGuideRecordDTO.getUcPatientId())) {
            return;
        }
        MedicalGuideRecordEntity entity = baseMapper.selectOne(new LambdaQueryWrapper<MedicalGuideRecordEntity>().eq(MedicalGuideRecordEntity::getUcPatientId, saveMedicalGuideRecordDTO.getUcPatientId()).eq(MedicalGuideRecordEntity::getDelFlag, DelFlagEnum.NO.getValue()));
        if (Objects.nonNull(entity)) {
            return;
        }
        Integer userSource = GuideUserSourceTypeEnum.OTHERS.getCode();
        if (UcUserSourceEnum.COOPERATIVE_HOSPITAL.getValue().equals(saveMedicalGuideRecordDTO.getUserSource())
                || UcUserSourceEnum.COOPERATIVE_DEPARTMENT.getValue().equals(saveMedicalGuideRecordDTO.getUserSource())
                || UcUserSourceEnum.COOPERATIVE_COMMUNITY.getValue().equals(saveMedicalGuideRecordDTO.getUserSource())
                || UcUserSourceEnum.COOPERATIVE_DOCTOR.getValue().equals(saveMedicalGuideRecordDTO.getUserSource())
                || UcUserSourceEnum.COOPERATIVE_CUSTOMIZE.getValue().equals(saveMedicalGuideRecordDTO.getUserSource())) {
            userSource = GuideUserSourceTypeEnum.PARTNER_HOSPITAL.getCode();
        } else if (UcUserSourceEnum.SELF_REGISTRATION.getValue().equals(saveMedicalGuideRecordDTO.getUserSource())) {
            userSource = GuideUserSourceTypeEnum.SELF_SEARCH.getCode();
        } else if (UcUserSourceEnum.PRODUCT_LOGISTICS_QR_CODE.getValue().equals(saveMedicalGuideRecordDTO.getUserSource())) {
            userSource = GuideUserSourceTypeEnum.PRODUCT_LOGISTICS_QR_CODE.getCode();
        }
        LocalDateTime now = LocalDateTime.now();
        MedicalGuideRecordEntity medicalGuideRecordEntity = MedicalGuideRecordEntity.builder()
                .groupId(saveMedicalGuideRecordDTO.getGroupId())
                .ucPatientId(saveMedicalGuideRecordDTO.getUcPatientId())
                .userSource(userSource)
                .createdAt(now)
                .createdBy(saveMedicalGuideRecordDTO.getUcPatientId())
                .changedAt(now)
                .changedBy(saveMedicalGuideRecordDTO.getUcPatientId())
                .build();
        this.baseMapper.insert(medicalGuideRecordEntity);
    }

    @Override
    public void savePatientBindDoctor(Long ucPatientId, Long ucDoctorId) {
        if (Objects.isNull(ucPatientId) || Objects.isNull(ucDoctorId)) {
            return;
        }
        LambdaUpdateWrapper<MedicalGuideRecordEntity> lambdaUpdateWrapper = new LambdaUpdateWrapper<MedicalGuideRecordEntity>()
                .eq(MedicalGuideRecordEntity::getUcPatientId, ucPatientId)
                .eq(MedicalGuideRecordEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .set(MedicalGuideRecordEntity::getUcDoctorId, ucDoctorId)
                .set(MedicalGuideRecordEntity::getChangedAt, LocalDateTime.now());
        update(lambdaUpdateWrapper);
    }

    @Override
    public MedicalGuideRecordEntity getByUcPatientId(Long ucPatientId) {
        if (Objects.isNull(ucPatientId)) {
            return null;
        }
        return this.baseMapper.selectOne(new LambdaQueryWrapper<MedicalGuideRecordEntity>()
                .eq(MedicalGuideRecordEntity::getUcPatientId, ucPatientId).
                eq(MedicalGuideRecordEntity::getDelFlag, DelFlagEnum.NO.getValue()));
    }

    @Override
    public List<MedicalGuideRecordEntity> getByUcPatientIds(List<Long> ucPatientIds) {
        if (CollectionUtil.isEmpty(ucPatientIds)) {
            return Lists.newArrayList();
        }
        return this.baseMapper.selectList(new LambdaQueryWrapper<MedicalGuideRecordEntity>()
                .in(MedicalGuideRecordEntity::getUcPatientId, ucPatientIds).
                eq(MedicalGuideRecordEntity::getDelFlag, DelFlagEnum.NO.getValue()));
    }

    @Override
    public List<MedicalGuideRecordEntity> getByWorkOrderIds(List<Long> workOrderIds) {
        if (CollectionUtil.isEmpty(workOrderIds)) {
            return Lists.newArrayList();
        }
        return this.baseMapper.selectList(new LambdaQueryWrapper<MedicalGuideRecordEntity>()
                .in(MedicalGuideRecordEntity::getWorkOrderId, workOrderIds).
                eq(MedicalGuideRecordEntity::getDelFlag, DelFlagEnum.NO.getValue()));
    }

    @Override
    public MedicalGuideRecordEntity getByUcPatientIdAndUcDoctorId(Long ucPatientId, Long ucDoctorId) {
        if (Objects.isNull(ucPatientId) || Objects.isNull(ucDoctorId)) {
            return null;
        }
        return this.baseMapper.selectOne(new LambdaQueryWrapper<MedicalGuideRecordEntity>()
                .eq(MedicalGuideRecordEntity::getUcPatientId, ucPatientId)
                .eq(MedicalGuideRecordEntity::getUcDoctorId, ucDoctorId)
                .eq(MedicalGuideRecordEntity::getDelFlag, DelFlagEnum.NO.getValue()));
    }

    @Override
    public MedicalGuideRecordEntity getByWorkOrderId(Long workOrderId) {
        if (Objects.isNull(workOrderId)) {
            return null;
        }
        return this.baseMapper.selectOne(new LambdaQueryWrapper<MedicalGuideRecordEntity>()
                .eq(MedicalGuideRecordEntity::getWorkOrderId, workOrderId).
                eq(MedicalGuideRecordEntity::getDelFlag, DelFlagEnum.NO.getValue()));
    }

    @Override
    public MedicalGuideRecordEntity getByGroupId(String groupId) {
        if (StrUtil.isEmpty(groupId)) {
            return null;
        }
        return this.baseMapper.selectOne(new LambdaQueryWrapper<MedicalGuideRecordEntity>()
                .eq(MedicalGuideRecordEntity::getGroupId, groupId).
                eq(MedicalGuideRecordEntity::getDelFlag, DelFlagEnum.NO.getValue()));
    }

    @Override
    public void updateGuideInformFlag(Long workOrderId) {
        if (Objects.isNull(workOrderId)) {
            return;
        }
        LambdaUpdateWrapper<MedicalGuideRecordEntity> updateWrapper = new LambdaUpdateWrapper<MedicalGuideRecordEntity>()
                .eq(MedicalGuideRecordEntity::getWorkOrderId, workOrderId)
                .eq(MedicalGuideRecordEntity::getDelFlag, DelFlagEnum.NO.getValue()).eq(MedicalGuideRecordEntity::getInformFlag, 0)
                .set(MedicalGuideRecordEntity::getInformFlag, 1);
        update(updateWrapper);
    }
}
