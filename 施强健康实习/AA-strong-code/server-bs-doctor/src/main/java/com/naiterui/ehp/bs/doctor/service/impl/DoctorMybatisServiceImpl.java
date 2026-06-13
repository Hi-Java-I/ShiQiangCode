package com.naiterui.ehp.bs.doctor.service.impl;


import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bs.doctor.constants.StringConstants;
import com.naiterui.ehp.bs.doctor.domain.DrOutpatientInfo;
import com.naiterui.ehp.bs.doctor.mapper.DoctorMapper;
import com.naiterui.ehp.bs.doctor.service.DrOutpatientInfoService;
import com.naiterui.ehp.bs.doctor.service.IDoctorMybatisService;
import com.naiterui.ehp.bs.doctor.utils.PropertyValueConstants;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;


/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/3/17
 */
@Service
@Slf4j
public class DoctorMybatisServiceImpl extends ServiceImpl<DoctorMapper, Doctor> implements IDoctorMybatisService {

    @Autowired
    private DoctorMapper doctorMapper;

    @Autowired
    private DrOutpatientInfoService drOutpatientInfoService;

    @Override
    public List<Doctor> selectList(Collection<Long> doctorIds) {
        if (CollectionUtils.isEmpty(doctorIds)) {
            return null;
        }
        return doctorMapper.selectList(Wrappers.<Doctor>lambdaQuery().in(Doctor::getUcUserId, doctorIds));
    }

    @Override
    public Map<Long, Doctor> selectMap(Set<Long> doctorIds) {
        List<Doctor> doctors = this.selectList(doctorIds);
        if (CollectionUtils.isEmpty(doctors)) {
            return null;
        }
        return doctors.stream().collect(Collectors.toMap(Doctor::getId, t -> t, (t1, t2) -> t1));
    }

    @Override
    public List<Doctor> selectListByHospitalIds(Collection<Long> hospitalIds) {
        if (CollectionUtils.isEmpty(hospitalIds)) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<Doctor> queryWrapper = Wrappers.<Doctor>lambdaQuery()
                .in(Doctor::getHospitalId, hospitalIds)
                .eq(Doctor::getAccountStatus, PropertyValueConstants.DOCTOR_ACCOUNT_STATUS_OK)
                .eq(Doctor::getIsCancel, StringConstants.ZERO_INTEGER);
        return doctorMapper.selectList(queryWrapper);
    }

    @Override
    public Map<Long, List<Doctor>> groupDoctorListByHospitalIds(Collection<Long> hospitalIds) {
        if (CollectionUtils.isEmpty(hospitalIds)) {
            return new HashMap<>();
        }
        // 处理第一职业医院的数据
        Map<Long, List<Doctor>> doctorMap = this.selectListByHospitalIds(hospitalIds).stream().collect(Collectors.groupingBy(i -> i.getHospitalId().longValue()));

        // 处理坐诊机构的数据
        List<DrOutpatientInfo> drOutpatientInfos = drOutpatientInfoService.listByHospitalIds(hospitalIds);
        log.info("同步HIS 查询坐诊机构数据 listByHospitalIds outpatientDoctorIds={}", drOutpatientInfos.stream().map(DrOutpatientInfo::getDoctorId).collect(Collectors.toSet()));
        if (CollectionUtils.isEmpty(drOutpatientInfos)) {
            return doctorMap;
        }
        List<Long> doctorIds = drOutpatientInfos.stream().map(DrOutpatientInfo::getDoctorId).distinct().collect(Collectors.toList());
        List<Doctor> outpatientDoctorInfos = doctorMapper.selectByIds(doctorIds);
        for (Long hospitalId : hospitalIds) {
            List<Doctor> doctors = doctorMap.getOrDefault(hospitalId, new ArrayList<>());
            List<Long> outpatientDoctorIds = drOutpatientInfos.stream().filter(i -> Objects.equals(i.getHospitalId(), hospitalId)).map(DrOutpatientInfo::getDoctorId).distinct().collect(Collectors.toList());
            List<Doctor> outpatientDoctorInfo = outpatientDoctorInfos.stream().filter(i -> outpatientDoctorIds.contains(i.getId())).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(outpatientDoctorInfo)) {
                doctors.addAll(outpatientDoctorInfo);
                // doctors 去重
                doctors = new ArrayList<>(doctors.stream().collect(Collectors.toMap(Doctor::getId, t -> t, (t1, t2) -> t1)).values());
            }
            doctorMap.put(hospitalId, doctors);
        }
        return doctorMap;
    }
}
