package com.naiterui.ehp.bs.doctor.service.impl;


import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bs.doctor.mapper.PatientMapper;
import com.naiterui.ehp.bs.doctor.service.IPatientMybatisService;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/3/17
 */
@Service
public class PatientMybatisServiceImpl extends ServiceImpl<PatientMapper, Patient> implements IPatientMybatisService {

    @Autowired
    private PatientMapper patientMapper;

    @Override
    public List<Patient> selectList(Collection<Long> patientIds) {
        if (CollectionUtils.isEmpty(patientIds)) {
            return null;
        }
        return patientMapper.selectList(Wrappers.<Patient>lambdaQuery().in(Patient::getId, patientIds));
    }

    @Override
    public Map<Long, Patient> selectMap(Collection<Long> patientIds) {
        List<Patient> patients = this.selectList(patientIds);
        if (CollectionUtils.isEmpty(patients)) {
            return null;
        }
        return patients.stream().collect(Collectors.toMap(Patient::getId, t -> t, (t1, t2) -> t1));
    }
}
