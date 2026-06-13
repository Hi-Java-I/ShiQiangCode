package com.naiterui.ehp.bs.recommend.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName MedicationDiagnosisDTO
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/12 12:00
 */
@Data
public class MedicationDiagnosisDTO implements Serializable {
    private static final long serialVersionUID = 202503121202523523L;

    private List<String> instanceSns;
}
