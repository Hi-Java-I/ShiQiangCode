package com.naiterui.ehp.bs.recommend.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionRecomDiagnosisEntity;
import com.naiterui.ehp.bs.recommend.mapper.PrescriptionRecomDiagnosisMapper;
import com.naiterui.ehp.bs.recommend.service.IPrescriptionRecomDiagnosisService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class PrescriptionRecomDiagnosisServiceImpl extends ServiceImpl<PrescriptionRecomDiagnosisMapper, PrescriptionRecomDiagnosisEntity> implements IPrescriptionRecomDiagnosisService {

    @Autowired
    private PrescriptionRecomDiagnosisMapper prescriptionRecomDiagnosisMapper;

    @Override
    public List<Long> getRecomIdByDiagnosisIds(List<Long> diagnosisIds, Integer agencyId) {
        if (CollectionUtils.isEmpty(diagnosisIds)) {
            return new ArrayList<>();
        }
        return prescriptionRecomDiagnosisMapper.getRecomIdByDiagnosisIds(diagnosisIds, agencyId);
    }

    @Override
    public boolean removeByPrescriptionRecomId(Long prescriptionRecomId) {
        return this.remove(Wrappers.<PrescriptionRecomDiagnosisEntity>lambdaQuery()
                .eq(PrescriptionRecomDiagnosisEntity::getPrescriptionRecomId, prescriptionRecomId));
    }

    @Override
    public void logicRemoveByPrescriptionRecomId(Long prescriptionRecomId, Date now, Long ucDoctorId) {
        this.update(Wrappers.<PrescriptionRecomDiagnosisEntity>lambdaUpdate()
                .eq(PrescriptionRecomDiagnosisEntity::getPrescriptionRecomId, prescriptionRecomId)
                .set(PrescriptionRecomDiagnosisEntity::getDeleteFlag, 1)
                .set(PrescriptionRecomDiagnosisEntity::getChangedAt, now)
                .set(PrescriptionRecomDiagnosisEntity::getChangedBy, ucDoctorId));
    }

    @Override
    public List<PrescriptionRecomDiagnosisEntity> getByPrescriptionRecomId(Long prescriptionRecomId) {
        return this.list(Wrappers.<PrescriptionRecomDiagnosisEntity>lambdaQuery()
                .eq(PrescriptionRecomDiagnosisEntity::getPrescriptionRecomId, prescriptionRecomId));
    }

    @Override
    public List<PrescriptionRecomDiagnosisEntity> getByPrescriptionRecomIds(Collection<Long> prescriptionRecomIds) {
        return this.list(Wrappers.<PrescriptionRecomDiagnosisEntity>lambdaQuery()
                .in(PrescriptionRecomDiagnosisEntity::getPrescriptionRecomId, prescriptionRecomIds));
    }
}
