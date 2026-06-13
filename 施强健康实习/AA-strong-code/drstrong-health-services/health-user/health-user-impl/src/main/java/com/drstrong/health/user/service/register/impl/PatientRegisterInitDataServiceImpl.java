package com.drstrong.health.user.service.register.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.patient.PatientProfileSaveOrUpdateMqMsg;
import com.drstrong.health.common.mq.patient.PatientSynSimpleEntity;
import com.drstrong.health.user.entity.PatientEntity;
import com.drstrong.health.user.entity.UcUserEntity;
import com.drstrong.health.user.remote.PatientRemotePlus;
import com.drstrong.health.user.service.patient.IPatientService;
import com.drstrong.health.user.service.register.IRegisterInitDataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

@Service
@Slf4j
public class PatientRegisterInitDataServiceImpl implements IRegisterInitDataService {
    @Autowired
    private IPatientService patientService;

    @Resource
    private PatientRemotePlus patientRemotePlus;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> initData(UcUserEntity ucUser) {
        try {
            PatientEntity patientEntity = PatientEntity.initByUcUserAndRegister(ucUser);
            LambdaUpdateWrapper<PatientEntity> wrapper = new LambdaUpdateWrapper<>();
            wrapper.eq(PatientEntity::getUcUserId, patientEntity.getUcUserId());
            wrapper.eq(PatientEntity::getAgencyId, patientEntity.getAgencyId());

            patientService.saveOrUpdate(patientEntity, wrapper);

            // 初始化就诊人数据
            initPatientProfile(patientEntity.getUcUserId());
        } catch (Exception e) {
            log.error("初始化患者数据失败", e);
            return Result.failed("初始化患者数据失败");
        }
        return Result.success();
    }

    private void initPatientProfile(Long ucUserId) {
        PatientEntity patient = patientService.getPatientByUcUserId(ucUserId);
        PatientSynSimpleEntity patientSynSimple = BeanUtil.copyProperties(patient, PatientSynSimpleEntity.class);
        patientSynSimple.setUcUserId(ucUserId);
        PatientProfileSaveOrUpdateMqMsg req = new PatientProfileSaveOrUpdateMqMsg().setUcPatientId(ucUserId).setPatientSynSimple(patientSynSimple);
        patientRemotePlus.initPatientProfile(req);
    }
}
