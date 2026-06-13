package com.naiterui.ehp.bs.recommend.dto.prescription;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.recommend.bean.DrHealthPrescriptionDetail;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecomDetail;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * @author liuqiuyi
 * @date 2024/9/14 15:17
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class RecomDetailDTO implements Serializable {

    private Map<String, MedicationRecom> instanceSnRecomMap;

    private Map<String, List<MedicationRecomDetail>> instanceSnRecomDetailMap;

    private Map<String, List<DrHealthPrescriptionDetail>> instanceSnHealthDetailMap;
}
