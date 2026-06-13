package com.naiterui.ehp.bs.patient.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.mq.patient.UpdatePatientBaseInfoMqMsg;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bs.patient.mapper.PatientMapper;
import com.naiterui.ehp.bs.patient.service.IPatientMybatisService;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
public class PatientMybatisServiceImpl extends ServiceImpl<PatientMapper, Patient> implements IPatientMybatisService {

    @Override
    public boolean saveOrUpdate(Patient entity) {
        entity.setChangedAt(new Date());
        return super.saveOrUpdate(entity);
    }

    @Override
    public boolean updateById(Patient entity) {
        entity.setChangedAt(new Date());
        return super.updateById(entity);
    }

    @Override
    public Patient getPatientByOpenId(String openId) {
        return getBaseMapper().getPatientByOpenId(openId);
    }

    @Override
    public Patient getPatientByUnionId(String unionId) {
        return getBaseMapper().getPatientByUnionId(unionId);
    }

    @Override
    public List<Patient> queryPatientByIds(Set<Long> ucPatientIds) {
        if (CollectionUtil.isEmpty(ucPatientIds)) {
            return Lists.newArrayList();
        }
        return getBaseMapper().queryPatientByIds(ucPatientIds);
    }

    @Override
    public Patient getByPhone(String phoneNum) {
        return getBaseMapper().getByPhone(phoneNum);
    }

    @Override
    public Patient getByPhone(String phoneNum, Integer agencyId) {
        return getBaseMapper().getByPhoneAndAgencyId(phoneNum, agencyId);
    }

    @Override
    public Patient getPatientByUcUserId(Long ucUserId) {
        return getBaseMapper().getPatientByUcUserId(ucUserId);
    }

    @Override
    public Patient getPatientByUcUserIdAndAgencyId(Long ucUserId, Integer code) {
        return getBaseMapper().getPatientByUcUserIdAndAgencyId(ucUserId, code);
    }

    /**
     * 更新患者基础信息
     *
     * @param patient
     * @author liuqiuyi
     * @date 2025/8/18 10:30
     */
    @Override
    public void updateBaseInfoById(Patient patient) {
        if (Objects.isNull(patient)) {
            log.error("更新患者基础信息,参数为空");
            return;
        }
        getBaseMapper().updateBaseInfoById(patient);
    }
}
