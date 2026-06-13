package com.naiterui.ehp.bs.doctor.service.cooperation.hospital.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.DepartmentConfigureBO;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.HospitalConfigureBO;
import com.naiterui.ehp.bs.doctor.dao.cooperation.hospital.CooperationHospitalConfigDao;
import com.naiterui.ehp.bs.doctor.dao.cooperation.hospital.CooperationHospitalConfigureDao;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalConfigDO;
import com.naiterui.ehp.bs.doctor.domain.cooperation.hospital.CooperationHospitalConfigureDO;
import com.naiterui.ehp.bs.doctor.enums.ConfigStatusEnum;
import com.naiterui.ehp.bs.doctor.enums.ConfigTypeEnum;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalConfigService;
import com.naiterui.ehp.bs.doctor.service.cooperation.hospital.CooperationHospitalConfigureService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * @author lsx
 * @date 2024/03/19 14:48
 */
@Slf4j
@Service
public class CooperationHospitalConfigServiceImpl extends ServiceImpl<CooperationHospitalConfigDao, CooperationHospitalConfigDO> implements CooperationHospitalConfigService {


    @Override
    public void saveBatchConfig(List<CooperationHospitalConfigDO> cooperationHospitalConfigDOS) {
        this.saveBatch(cooperationHospitalConfigDOS);
    }

    @Override
    public List<CooperationHospitalConfigDO> getHospitalConfigListByDepartment(List<Long> departmentIdList, Integer configType) {
        LambdaQueryWrapper<CooperationHospitalConfigDO> queryWrapper = new LambdaQueryWrapper<>();
        if(CollectionUtil.isNotEmpty(departmentIdList)) {
            queryWrapper.in(CooperationHospitalConfigDO::getPromotionDepartmentId, departmentIdList);
        }
        queryWrapper.eq(CooperationHospitalConfigDO::getConfigType, configType);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<CooperationHospitalConfigDO> getHospitalConfigList(List<Long> configIdList, Integer configType) {
        LambdaQueryWrapper<CooperationHospitalConfigDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(CooperationHospitalConfigDO::getId,configIdList);
        if(Objects.nonNull(configType)) {
            queryWrapper.eq(CooperationHospitalConfigDO::getConfigType, configType);
        }
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public List<CooperationHospitalConfigDO> findByDoctorId(Long doctorId) {
        LambdaQueryWrapper<CooperationHospitalConfigDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CooperationHospitalConfigDO::getDoctorId,doctorId);
        return baseMapper.selectList(queryWrapper);
    }

    @Override
    public void saveConfig(CooperationHospitalConfigDO cooperationHospitalConfigDO) {
        this.save(cooperationHospitalConfigDO);
    }

    @Override
    public CooperationHospitalConfigDO findById(Long id) {
        return this.getById(id);
    }

    @Override
    public void updateConfig(CooperationHospitalConfigDO cooperationHospitalConfigDO) {
        this.updateById(cooperationHospitalConfigDO);
    }

    @Override
    public CooperationHospitalConfigDO getByRealHospitalIdNotContainPersonalConfig(Long realHospitalId) {
        LambdaQueryWrapper<CooperationHospitalConfigDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CooperationHospitalConfigDO::getRealHospitalId,realHospitalId)
                .ne(CooperationHospitalConfigDO::getConfigType, ConfigTypeEnum.TYPE_DOCTOR.getCode());
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public CooperationHospitalConfigDO getByHospitalIdNotContainPersonalConfig(Long hospitalId) {
        LambdaQueryWrapper<CooperationHospitalConfigDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CooperationHospitalConfigDO::getHospitalId,hospitalId)
                .ne(CooperationHospitalConfigDO::getConfigType, ConfigTypeEnum.TYPE_DOCTOR.getCode());
        return baseMapper.selectOne(queryWrapper);
    }

    @Override
    public List<CooperationHospitalConfigDO> getCooperationHospitalConfigDOList(Long hospitalId){
        LambdaQueryWrapper<CooperationHospitalConfigDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CooperationHospitalConfigDO::getHospitalId,hospitalId);
        return baseMapper.selectList(queryWrapper);
    }


    @Override
    public void updateCompleteStatus(Long id) {
        LambdaUpdateWrapper<CooperationHospitalConfigDO> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(CooperationHospitalConfigDO::getId,id)
                .set(CooperationHospitalConfigDO::getChangedAt, LocalDateTime.now())
                .set(CooperationHospitalConfigDO::getCompleteStatus, ConfigStatusEnum.CONFIG_FINISH.getCode());
        this.update(updateWrapper);
    }

    @Override
    public List<Long> getCooperationHospitalConfigByDoctorId(Long doctorId) {
        return baseMapper.getCooperationHospitalConfigByDoctorId(doctorId);
    }
}
