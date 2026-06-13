package com.naiterui.ehp.bs.recommend.service.prescription;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionRecomDetailEntity;

import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Set;

public interface IPrescriptionRecomDetailService extends IService<PrescriptionRecomDetailEntity> {

    boolean removeByPrescriptionRecomId(Long prescriptionRecomId);

    List<PrescriptionRecomDetailEntity> getByPrescriptionRecomId(Long prescriptionRecomId);

    List<PrescriptionRecomDetailEntity> getByPrescriptionRecomIds(Collection<Long> prescriptionRecomIds);

    void logicRemoveByPrescriptionRecomId(Long prescriptionRecomId, Date now, Long ucDoctorId);

    List<PrescriptionRecomDetailEntity> getAllMatchPrescriptionRecomDetails(Set<Long> medicines, Long doctorId);

    List<PrescriptionRecomDetailEntity> getMatchMedicinePrescriptionRecomDetails(Set<Long> medicineIds);
}
