package com.naiterui.ehp.bs.recommend.service.prescription.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionRecomDetailEntity;
import com.naiterui.ehp.bs.recommend.mapper.PrescriptionRecomDetailMapper;
import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionRecomDetailService;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class PrescriptionRecomDetailServiceImpl extends ServiceImpl<PrescriptionRecomDetailMapper, PrescriptionRecomDetailEntity> implements IPrescriptionRecomDetailService {

    @Override
    public boolean removeByPrescriptionRecomId(Long prescriptionRecomId) {
        return this.remove(Wrappers.<PrescriptionRecomDetailEntity>lambdaQuery()
                .eq(PrescriptionRecomDetailEntity::getPrescriptionRecomId, prescriptionRecomId));
    }

    @Override
    public List<PrescriptionRecomDetailEntity> getByPrescriptionRecomId(Long prescriptionRecomId) {
        return this.list(Wrappers.<PrescriptionRecomDetailEntity>lambdaQuery()
                .eq(PrescriptionRecomDetailEntity::getPrescriptionRecomId, prescriptionRecomId));
    }

    @Override
    public List<PrescriptionRecomDetailEntity> getByPrescriptionRecomIds(Collection<Long> prescriptionRecomIds) {
        return this.list(Wrappers.<PrescriptionRecomDetailEntity>lambdaQuery()
                .in(PrescriptionRecomDetailEntity::getPrescriptionRecomId, prescriptionRecomIds));
    }

    @Override
    public void logicRemoveByPrescriptionRecomId(Long prescriptionRecomId, Date now, Long ucDoctorId) {
        this.update(Wrappers.<PrescriptionRecomDetailEntity>lambdaUpdate()
                .eq(PrescriptionRecomDetailEntity::getPrescriptionRecomId, prescriptionRecomId)
                .set(PrescriptionRecomDetailEntity::getDeleteFlag, 1)
                .set(PrescriptionRecomDetailEntity::getChangedAt, now)
                .set(PrescriptionRecomDetailEntity::getChangedBy, ucDoctorId));
    }

    @Override
    public List<PrescriptionRecomDetailEntity> getAllMatchPrescriptionRecomDetails(Set<Long> medicineIds, Long doctorId) {
        if (CollectionUtil.isEmpty(medicineIds)) {
            return new ArrayList<>();
        }
        return this.baseMapper.getAllMatchPrescriptionRecomDetails(new ArrayList<>(medicineIds), medicineIds.size(), doctorId);
    }

    @Override
    public List<PrescriptionRecomDetailEntity> getMatchMedicinePrescriptionRecomDetails(Set<Long> medicineIds) {
        if (CollectionUtil.isEmpty(medicineIds)) {
            return new ArrayList<>();
        }
        return this.baseMapper.getMatchMedicinePrescriptionRecomDetails(new ArrayList<>(medicineIds), medicineIds.size());
    }
}
