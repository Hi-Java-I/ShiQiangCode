package com.naiterui.ehp.bs.recommend.vo;

import com.naiterui.ehp.bs.recommend.bean.DrHealthPrescription;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import lombok.Data;

import java.util.Optional;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2024/9/11
 */
@Data
public class RecommendInfoVO {

    private DrHealthPrescription drHealthPrescription;

    private MedicationRecom medicationRecom;

    private PrescriptionInstanceRelation prescriptionInstanceRelation;


    public Long getDoctorId(){
       return Optional.ofNullable(medicationRecom).map(MedicationRecom::getDoctorId).orElse(Optional.ofNullable(drHealthPrescription).map(DrHealthPrescription::getDoctorId).orElse(0L));
    }
    public Long getUcDoctorId(){
       return Optional.ofNullable(medicationRecom).map(MedicationRecom::getUcDoctorId).orElse(Optional.ofNullable(drHealthPrescription).map(DrHealthPrescription::getUcDoctorId).orElse(0L));
    }
    public Long getUcPatientId(){
       return Optional.ofNullable(medicationRecom).map(MedicationRecom::getUcPatientId).orElse(Optional.ofNullable(drHealthPrescription).map(DrHealthPrescription::getUcPatientId).orElse(0L));
    }

}
