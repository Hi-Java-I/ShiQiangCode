package com.naiterui.ehp.bs.patient.dto.bind;

import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.Patient;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName ScanBindingDoctorRecordDTO
 * @Description
 * @Author xuchenkang
 * @Date 2025/5/13 11:54
 */
@Data
public class ScanBindingDoctorRecordDTO implements Serializable {
    private static final long serialVersionUID = 202505131154523523L;

    private Doctor doctor;

    private Patient patient;

    private Integer source;
}
